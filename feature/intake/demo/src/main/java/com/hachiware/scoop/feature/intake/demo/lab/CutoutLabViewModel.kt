package com.hachiware.scoop.feature.intake.demo.lab

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.DurationUnit

private const val LogTag = "CutoutLab"

internal enum class LabView(val label: String) {
    Coarse(label = "1차 마스크"),
    Final(label = "최종 마스크"),
    Cutout(label = "결과"),
}

internal data class CutoutLabUiState(
    val uris: List<Uri> = emptyList(),
    val index: Int = 0,
    val image: Bitmap? = null,
    val isPreparing: Boolean = false,
    val isExtracting: Boolean = false,
    val preparation: Preparation? = null,
    val prompt: Prompt? = null,
    val result: CutoutResult? = null,
    val options: CutoutOptions = CutoutOptions(),
    /** 마지막으로 끈 선의 판정. 탭했으면 null */
    val dragJudgement: DragJudgement? = null,
    val view: LabView = LabView.Final,
    val message: String? = null,
) {
    val isBusy: Boolean get() = isPreparing || isExtracting
}

/** 실험 화면 전용이라 본 피처의 MVI 계약을 따르지 않고 상태를 직접 바꾼다. */
internal class CutoutLabViewModel(application: Application) : AndroidViewModel(application) {
    private val pipeline = CutoutPipeline(context = application)
    private val _uiState = MutableStateFlow(value = CutoutLabUiState())
    val uiState: StateFlow<CutoutLabUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    init {
        addCloseable(closeable = pipeline)
    }

    fun openImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _uiState.update { it.copy(uris = uris) }
        showImage(index = 0)
    }

    fun showImage(index: Int) {
        val uri = _uiState.value.uris.getOrNull(index = index) ?: return
        _uiState.update {
            it.copy(
                index = index,
                image = null,
                isPreparing = true,
                isExtracting = false,
                preparation = null,
                prompt = null,
                dragJudgement = null,
                result = null,
                message = null,
            )
        }
        run(failureMessage = "사진을 준비하지 못했어요") {
            val image = pipeline.loadImage(uri = uri)
            _uiState.update { it.copy(image = image) }
            val preparation = pipeline.prepare(
                image = image,
                method = _uiState.value.options.method,
            )
            log(
                title = "준비 ${image.width}x${image.height} 배경=${preparation.backdropKind.label}",
                times = preparation.times,
            )
            _uiState.update { it.copy(isPreparing = false, preparation = preparation) }
        }
    }

    fun tap(point: PromptPoint) =
        select(prompt = Prompt.Tap(point = point), dragJudgement = null)

    fun drag(path: DragPath) = select(
        prompt = when (path.judgement.shape) {
            DragShape.Lasso -> Prompt.Lasso(points = path.points)
            DragShape.Paint -> Prompt.Paint(points = path.points)
        },
        dragJudgement = path.judgement,
    )

    private fun select(prompt: Prompt, dragJudgement: DragJudgement?) {
        val state = _uiState.value
        if (state.image == null || state.isBusy) return
        dragJudgement?.let { Log.i(LogTag, "끌기 판정 ${it.toText()}") }
        _uiState.update { it.copy(dragJudgement = dragJudgement) }
        extract(prompt = prompt)
    }

    fun changeOptions(options: CutoutOptions) {
        val state = _uiState.value
        if (state.isBusy) return
        _uiState.update { it.copy(options = options) }
        state.prompt?.let { extract(prompt = it) }
    }

    fun changeView(view: LabView) = _uiState.update { it.copy(view = view) }

    private fun extract(prompt: Prompt) {
        val state = _uiState.value
        val image = state.image ?: return
        _uiState.update {
            it.copy(isExtracting = true, prompt = prompt, result = null, message = null)
        }
        run(failureMessage = "객체를 추출하지 못했어요") {
            var usedPrompt = prompt
            var result = pipeline.extract(image = image, prompt = prompt, options = state.options)
            val fallback = prompt.toPaintFallback()
            if (result == null && fallback != null) {
                Log.i(LogTag, "올가미로 찾지 못해 칠하기로 다시 시도")
                result = pipeline.extract(
                    image = image,
                    prompt = fallback,
                    options = state.options,
                )
                if (result != null) usedPrompt = fallback
            }
            if (result != null) {
                log(
                    title = "추출 ${state.index + 1}번 입력=${usedPrompt::class.simpleName} " +
                        "방식=${result.source.label} 확대=${result.crop != null} " +
                        "일치도=${result.agreement}",
                    times = result.times,
                )
            }
            _uiState.update {
                it.copy(
                    isExtracting = false,
                    prompt = usedPrompt,
                    result = result,
                    message = if (result == null) "객체를 찾지 못했어요" else null,
                )
            }
        }
    }

    /** 이전 작업은 취소해, 사진을 넘긴 뒤에 늦게 온 결과가 표시되지 않게 한다. */
    private fun run(failureMessage: String, block: suspend () -> Unit) {
        job?.cancel()
        job = viewModelScope.launch {
            try {
                block()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w(LogTag, failureMessage, exception)
                _uiState.update {
                    it.copy(isPreparing = false, isExtracting = false, message = failureMessage)
                }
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
        "길이" to lengthRatio,
        "넓이" to areaRatio,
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
