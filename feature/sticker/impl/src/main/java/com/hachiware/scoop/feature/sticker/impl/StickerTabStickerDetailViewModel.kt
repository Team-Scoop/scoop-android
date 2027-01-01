package com.hachiware.scoop.feature.sticker.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.sticker.usecase.GetStickerSavedUseCase
import com.hachiware.scoop.domain.sticker.usecase.RecordUsageUseCase
import com.hachiware.scoop.domain.sticker.usecase.RemoveSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.SaveStickerUseCase
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailEvent
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailReducer
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailSideEffect
import com.hachiware.scoop.feature.sticker.impl.contract.StickerTabStickerDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** 스티커 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = StickerTabStickerDetailViewModel.Factory::class)
internal class StickerTabStickerDetailViewModel @AssistedInject constructor(
    @Assisted private val key: StickerTabStickerDetailKey,
    private val getStickerSavedUseCase: GetStickerSavedUseCase,
    private val saveStickerUseCase: SaveStickerUseCase,
    private val removeSavedStickersUseCase: RemoveSavedStickersUseCase,
    private val recordUsageUseCase: RecordUsageUseCase,
) : BaseViewModel<StickerTabStickerDetailUiState, StickerTabStickerDetailEvent, StickerTabStickerDetailSideEffect>(
    initialState = StickerTabStickerDetailUiState(
        stickerId = key.stickerId,
        stickerName = key.name,
        imageResId = key.imageResId,
        imageUrl = key.imageUrl,
    ),
    reducer = StickerTabStickerDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: StickerTabStickerDetailKey): StickerTabStickerDetailViewModel
    }

    private var isSaveRequestInFlight: Boolean = false

    init {
        loadStickerSavedState()
    }

    fun onToggleSaveClick() {
        if (key.stickerId <= 0L || isSaveRequestInFlight) return
        val currentlySaved = uiState.value.isSaved
        isSaveRequestInFlight = true
        sendEvent(event = StickerTabStickerDetailEvent.SaveUpdateStarted)

        viewModelScope.launch {
            try {
                if (currentlySaved) {
                    removeSavedStickersUseCase(ids = setOf(element = key.stickerId))
                    sendEvent(
                        event = StickerTabStickerDetailEvent.SaveUpdateSucceeded(isSaved = false),
                    )
                } else {
                    saveStickerUseCase(stickerId = key.stickerId)
                    sendEvent(
                        event = StickerTabStickerDetailEvent.SaveUpdateSucceeded(isSaved = true),
                    )
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                sendEvent(event = StickerTabStickerDetailEvent.SaveUpdateFailed)
            } finally {
                isSaveRequestInFlight = false
            }
        }
    }

    /** 클립보드에 복사하거나 꾸밀 사진을 고르면 사용한 것으로 센다. */
    fun onStickerUsed() {
        // 앱에 담긴 스티커는 서버 ID가 없어 세지 않는다.
        if (key.stickerId <= 0L) return
        viewModelScope.launch { recordUsageUseCase(usage = Usage.CatalogSticker(stickerId = key.stickerId)) }
    }

    private fun loadStickerSavedState() {
        if (key.stickerId <= 0L) return
        viewModelScope.launch {
            try {
                val saved = getStickerSavedUseCase(stickerId = key.stickerId)
                sendEvent(event = StickerTabStickerDetailEvent.SaveStateLoaded(isSaved = saved))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 기본 상태(false)를 유지한다.
            }
        }
    }
}
