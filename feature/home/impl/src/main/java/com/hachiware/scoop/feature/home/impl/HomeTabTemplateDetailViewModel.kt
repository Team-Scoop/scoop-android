package com.hachiware.scoop.feature.home.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.sticker.usecase.RecordUsageUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateDetailStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateSavedUseCase
import com.hachiware.scoop.domain.template.usecase.RemoveArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.SaveArchivedTemplateUseCase
import com.hachiware.scoop.feature.home.api.HomeTabTemplateDetailKey
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailEvent
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailReducer
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** 홈 탭 템플릿 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = HomeTabTemplateDetailViewModel.Factory::class)
internal class HomeTabTemplateDetailViewModel @AssistedInject constructor(
    @Assisted private val key: HomeTabTemplateDetailKey,
    private val getTemplateDetailStickersUseCase: GetTemplateDetailStickersUseCase,
    private val getTemplateSavedUseCase: GetTemplateSavedUseCase,
    private val saveArchivedTemplateUseCase: SaveArchivedTemplateUseCase,
    private val removeArchivedTemplatesUseCase: RemoveArchivedTemplatesUseCase,
    private val recordUsageUseCase: RecordUsageUseCase,
) : BaseViewModel<HomeTabTemplateDetailUiState, HomeTabTemplateDetailEvent, HomeTabTemplateDetailSideEffect>(
    initialState = HomeTabTemplateDetailUiState(
        templateId = key.templateId,
        templateName = key.templateName,
        previewImageUrl = key.previewImageUrl,
        previewImageResId = key.previewImageResId,
    ),
    reducer = HomeTabTemplateDetailReducer(),
) {
    @AssistedFactory
    interface Factory {
        fun create(key: HomeTabTemplateDetailKey): HomeTabTemplateDetailViewModel
    }

    private var isBookmarkRequestInFlight: Boolean = false

    init {
        loadTemplateDetailStickers()
        loadTemplateSavedState()
    }

    fun onBookmarkClick() {
        if (key.templateId <= 0L || isBookmarkRequestInFlight) return
        val currentlyBookmarked = uiState.value.isBookmarked
        isBookmarkRequestInFlight = true
        sendEvent(event = HomeTabTemplateDetailEvent.BookmarkUpdateStarted)

        viewModelScope.launch {
            try {
                if (currentlyBookmarked) {
                    removeArchivedTemplatesUseCase(ids = setOf(element = key.templateId))
                    sendEvent(
                        event = HomeTabTemplateDetailEvent.BookmarkUpdateSucceeded(
                            isBookmarked = false,
                        ),
                    )
                } else {
                    saveArchivedTemplateUseCase(templateId = key.templateId)
                    sendEvent(
                        event = HomeTabTemplateDetailEvent.BookmarkUpdateSucceeded(
                            isBookmarked = true,
                        ),
                    )
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                sendEvent(event = HomeTabTemplateDetailEvent.BookmarkUpdateFailed)
            } finally {
                isBookmarkRequestInFlight = false
            }
        }
    }

    /** 꾸밀 사진을 고르면 템플릿과 포함된 스티커를 사용한 것으로 센다. */
    fun onTemplateUsed() {
        if (key.templateId <= 0L) return
        val stickerIds = uiState.value.stickers.map { sticker -> sticker.id }.toSet()
        viewModelScope.launch {
            recordUsageUseCase(usage = Usage.Template(templateId = key.templateId, stickerIds = stickerIds))
        }
    }

    private fun loadTemplateDetailStickers() {
        if (key.templateId <= 0L) return
        viewModelScope.launch {
            try {
                val stickers = getTemplateDetailStickersUseCase(templateId = key.templateId)
                sendEvent(event = HomeTabTemplateDetailEvent.StickersLoaded(stickers = stickers))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 앱이 중단되지 않도록 빈 상태를 유지한다.
            }
        }
    }

    private fun loadTemplateSavedState() {
        if (key.templateId <= 0L) return
        viewModelScope.launch {
            try {
                val saved = getTemplateSavedUseCase(templateId = key.templateId)
                sendEvent(event = HomeTabTemplateDetailEvent.BookmarkStateLoaded(isBookmarked = saved))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 기본 상태(false)를 유지한다.
            }
        }
    }
}
