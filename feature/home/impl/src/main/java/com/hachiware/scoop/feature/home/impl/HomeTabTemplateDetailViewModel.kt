package com.hachiware.scoop.feature.home.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetTemplateImagesUseCase
import com.hachiware.scoop.feature.home.api.HomeTabTemplateDetailKey
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailEvent
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailReducer
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeTabTemplateDetailUiState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch

/** 홈 탭 템플릿 상세 화면의 상태를 관리한다. */
@HiltViewModel(assistedFactory = HomeTabTemplateDetailViewModel.Factory::class)
internal class HomeTabTemplateDetailViewModel @AssistedInject constructor(
    @Assisted private val key: HomeTabTemplateDetailKey,
    private val getTemplateImagesUseCase: GetTemplateImagesUseCase,
) : BaseViewModel<HomeTabTemplateDetailUiState, HomeTabTemplateDetailEvent, HomeTabTemplateDetailSideEffect>(
    initialState = HomeTabTemplateDetailUiState(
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

    init {
        loadTemplateStickers()
    }

    fun onStickerClick(index: Int) {
        sendEvent(event = HomeTabTemplateDetailEvent.StickerClicked(index = index))
    }

    fun onHeartClick() {
        // TODO: 추후 선택된 스티커 또는 템플릿 저장 API / 보관함 저장 로직 연결
        sendEvent(event = HomeTabTemplateDetailEvent.HeartClicked)
    }

    private fun loadTemplateStickers() {
        viewModelScope.launch {
            val stickers = getTemplateImagesUseCase(keyword = key.keyword)
            sendEvent(event = HomeTabTemplateDetailEvent.StickersLoaded(stickers = stickers))
        }
    }
}
