package com.hachiware.scoop.feature.intake.demo.lab

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabEvent
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabReducer
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabSideEffect
import com.hachiware.scoop.feature.intake.demo.lab.contract.CutoutLabUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.DurationUnit

private const val LogTag = "CutoutLab"

@HiltViewModel
internal class CutoutLabViewModel @Inject constructor(
    private val pipeline: CutoutPipeline,
) : BaseViewModel<CutoutLabUiState, CutoutLabEvent, CutoutLabSideEffect>(
    initialState = CutoutLabUiState(),
    reducer = CutoutLabReducer(),
) {
    private var job: Job? = null

    init {
        addCloseable(closeable = pipeline)
    }

    fun prepareImage(photoId: Int, imageUri: String, method: CutoutMethod) =
        run(failureEvent = CutoutLabEvent.PreparationFailed(photoId = photoId)) {
            val image = pipeline.loadImage(imageUri = imageUri)
            sendEvent(event = CutoutLabEvent.ImageLoaded(photoId = photoId, image = image))
            val preparation = pipeline.prepare(image = image, method = method)
            log(
                title = "준비 ${image.width}x${image.height} 배경=${preparation.backdropKind.label}",
                times = preparation.times,
            )
            sendEvent(
                event = CutoutLabEvent.PreparationFinished(
                    photoId = photoId,
                    preparation = preparation,
                ),
            )
        }

    fun extractObject(photoId: Int, image: Bitmap, prompt: Prompt, options: CutoutOptions) =
        run(failureEvent = CutoutLabEvent.ExtractionFailed(photoId = photoId)) {
            var usedPrompt = prompt
            var result = pipeline.extract(image = image, prompt = prompt, options = options)
            val fallback = prompt.toPaintFallback()
            if (result == null && fallback != null) {
                Log.i(LogTag, "올가미로 찾지 못해 칠하기로 다시 시도")
                usedPrompt = fallback
                result = pipeline.extract(image = image, prompt = fallback, options = options)
            }
            if (result == null) {
                sendEvent(event = CutoutLabEvent.ObjectNotFound(photoId = photoId))
                return@run
            }
            log(
                title = "추출 ${uiState.value.index + 1}번 입력=${usedPrompt::class.simpleName} " +
                        "방식=${result.source.label} 확대=${result.crop != null} " +
                        "일치도=${result.agreement}",
                times = result.times,
            )
            sendEvent(
                event = CutoutLabEvent.ObjectExtracted(
                    photoId = photoId,
                    prompt = usedPrompt,
                    result = result,
                ),
            )
        }

    fun logDragJudgement(judgement: DragJudgement) {
        Log.i(LogTag, "끌기 판정 ${judgement.toText()}")
    }

    /** 사진을 넘기면 필요 없어진 이전 작업은 취소한다. */
    private fun run(failureEvent: CutoutLabEvent, block: suspend () -> Unit) {
        job?.cancel()
        job = viewModelScope.launch {
            try {
                block()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w(LogTag, "작업에 실패했다: $failureEvent", exception)
                sendEvent(event = failureEvent)
            }
        }
    }

    private fun log(title: String, times: List<StageTime>) {
        val stages = times.joinToString { "${it.label} ${it.duration.toMillisText()}" }
        Log.i(LogTag, "$title | 합계 ${times.total().toMillisText()} | $stages")
    }
}

internal fun DragJudgement.toText(): String {
    val name = if (isAmbiguous) "${shape.label}(애매함)" else shape.label
    val ratios = listOf(
        "끝점 간격" to gapRatio,
        "채움" to fillRatio,
        "둥근 정도" to roundness,
    )
    return "$name · " + ratios.joinToString { (label, ratio) ->
        "$label ${(ratio * 100).roundToInt() / 100f}"
    }
}

internal fun List<StageTime>.total(): Duration =
    fold(initial = Duration.ZERO) { sum, stage -> sum + stage.duration }

internal fun Duration.toMillisText(): String =
    toString(unit = DurationUnit.MILLISECONDS, decimals = 0)
