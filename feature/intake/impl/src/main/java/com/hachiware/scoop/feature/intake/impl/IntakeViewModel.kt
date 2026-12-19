package com.hachiware.scoop.feature.intake.impl

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.intake.impl.contract.ImagePoint
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeReducer
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState
import com.hachiware.scoop.feature.intake.impl.segmentation.ObjectExtractor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/** 내 스티커 가져오기 화면의 상태를 관리한다. */
@HiltViewModel
internal class IntakeViewModel @Inject constructor(
    private val objectExtractor: ObjectExtractor,
) : BaseViewModel<IntakeUiState, IntakeEvent, IntakeSideEffect>(
    initialState = IntakeUiState(),
    reducer = IntakeReducer(),
) {
    init {
        addCloseable(closeable = objectExtractor)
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

    fun extractObject(image: Bitmap, lasso: List<ImagePoint>) {
        viewModelScope.launch {
            val event = try {
                val extracted = objectExtractor.extract(image = image, lasso = lasso)
                if (extracted == null) {
                    IntakeEvent.ObjectNotFound
                } else {
                    IntakeEvent.ObjectExtracted(
                        extracted = extracted.bitmap,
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
