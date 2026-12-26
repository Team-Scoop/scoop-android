package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.usecase.SaveMyStickerUseCase
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeReducer
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState
import com.hachiware.scoop.feature.intake.impl.contract.Prompt
import com.hachiware.scoop.feature.intake.impl.segmentation.ObjectExtractor
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel(assistedFactory = IntakeViewModel.Factory::class)
internal class IntakeViewModel @AssistedInject constructor(
    @Assisted key: IntakeKey,
    private val objectExtractor: ObjectExtractor,
    private val saveMyStickerUseCase: SaveMyStickerUseCase,
) : BaseViewModel<IntakeUiState, IntakeEvent, IntakeSideEffect>(
    // 사진을 받아 진입하면 선택 버튼이 잠깐 보이지 않도록 불러오는 중으로 시작한다.
    initialState = IntakeUiState(isLoadingImage = key.imageUri != null),
    reducer = IntakeReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: IntakeKey): IntakeViewModel
    }

    init {
        addCloseable(closeable = objectExtractor)
        key.imageUri?.let { imageUri -> loadImage(imageUri = imageUri) }
    }

    fun loadImage(imageUri: String) {
        viewModelScope.launch {
            val image = try {
                objectExtractor.loadImage(imageUri = imageUri)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("IntakeViewModel", "사진을 읽지 못했다.", exception)
                sendEvent(event = IntakeEvent.ImageLoadFailed)
                return@launch
            }
            sendEvent(event = IntakeEvent.ImageLoaded(image = image))
            prepareExtraction(image = image)
        }
    }

    private suspend fun prepareExtraction(image: Bitmap) {
        try {
            objectExtractor.prepare(image = image)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // 객체를 고르면 준비부터 다시 하므로, 실패는 그때 알린다.
            Log.w("IntakeViewModel", "객체 추출을 준비하지 못했다.", exception)
        }
    }

    fun saveSticker(cutout: Cutout) {
        viewModelScope.launch {
            val event = try {
                saveMyStickerUseCase(id = cutout.id, image = cutout.bitmap)
                IntakeEvent.StickerSaved
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("IntakeViewModel", "스티커를 저장하지 못했다.", exception)
                IntakeEvent.SaveFailed
            }
            sendEvent(event = event)
        }
    }

    fun extractObject(image: Bitmap, prompt: Prompt) {
        viewModelScope.launch {
            val event = try {
                val extracted = objectExtractor.extract(image = image, prompt = prompt)
                if (extracted == null) {
                    IntakeEvent.ObjectNotFound
                } else {
                    IntakeEvent.ObjectExtracted(
                        prompt = extracted.prompt,
                        cutout = extracted.cutout,
                        contours = extracted.contours,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("IntakeViewModel", "객체를 추출하지 못했다.", exception)
                IntakeEvent.ExtractionFailed
            }
            sendEvent(event = event)
        }
    }
}
