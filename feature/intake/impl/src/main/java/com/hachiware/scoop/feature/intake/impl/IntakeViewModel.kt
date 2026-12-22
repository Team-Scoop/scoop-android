package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.usecase.SaveMyStickerUseCase
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.contract.Cutout
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeReducer
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState
import com.hachiware.scoop.feature.intake.impl.segmentation.ObjectExtractor
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** 내 스티커 가져오기 화면의 상태를 관리한다. */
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
            val event = try {
                IntakeEvent.ImageLoaded(image = objectExtractor.loadImage(imageUri = imageUri))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("IntakeViewModel", "사진을 읽지 못했다.", exception)
                IntakeEvent.ImageLoadFailed
            }
            sendEvent(event = event)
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

    fun extractObject(image: Bitmap, lasso: List<ImagePoint>) {
        viewModelScope.launch {
            val event = try {
                val extracted = objectExtractor.extract(image = image, lasso = lasso)
                if (extracted == null) {
                    IntakeEvent.ObjectNotFound
                } else {
                    IntakeEvent.ObjectExtracted(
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
