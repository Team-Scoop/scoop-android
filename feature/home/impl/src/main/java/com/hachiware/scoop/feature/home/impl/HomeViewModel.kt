package com.hachiware.scoop.feature.home.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetMoodDiscoveryCategoriesUseCase
import com.hachiware.scoop.domain.template.usecase.GetStickerRecommendImagesUseCase
import com.hachiware.scoop.domain.template.usecase.GetTodayScoopCategoriesUseCase
import com.hachiware.scoop.feature.home.impl.contract.HomeEvent
import com.hachiware.scoop.feature.home.impl.contract.HomeReducer
import com.hachiware.scoop.feature.home.impl.contract.HomeSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 홈 화면의 상태를 관리한다. */
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val getTodayScoopCategoriesUseCase: GetTodayScoopCategoriesUseCase,
    private val getMoodDiscoveryCategoriesUseCase: GetMoodDiscoveryCategoriesUseCase,
    private val getStickerRecommendImagesUseCase: GetStickerRecommendImagesUseCase,
) : BaseViewModel<HomeUiState, HomeEvent, HomeSideEffect>(
    initialState = HomeUiState(),
    reducer = HomeReducer(),
) {
    init {
        loadTodayScoopCategories()
        loadMoodDiscoveryCategories()
        loadStickerRecommendImages()
    }

    fun onMoveToNextSection() {
        sendEvent(event = HomeEvent.MoveToNextSection)
    }

    fun onMoveToPreviousSection() {
        sendEvent(event = HomeEvent.MoveToPreviousSection)
    }

    fun onOpenTemplateSelector() {
        sendEvent(event = HomeEvent.OpenTemplateSelector)
    }

    fun onDismissTemplateSelector() {
        sendEvent(event = HomeEvent.DismissTemplateSelector)
    }

    fun onToggleTemplateSelectorSection(sectionIndex: Int) {
        sendEvent(event = HomeEvent.ToggleTemplateSelectorSection(sectionIndex = sectionIndex))
    }

    fun onConfirmTemplateSelection() {
        sendEvent(event = HomeEvent.ConfirmTemplateSelection)
    }

    private fun loadTodayScoopCategories() {
        viewModelScope.launch {
            val categories = getTodayScoopCategoriesUseCase()
            sendEvent(event = HomeEvent.TodayScoopCategoriesLoaded(categories = categories))
        }
    }

    private fun loadMoodDiscoveryCategories() {
        viewModelScope.launch {
            val categories = getMoodDiscoveryCategoriesUseCase()
            sendEvent(event = HomeEvent.MoodDiscoveryCategoriesLoaded(categories = categories))
        }
    }

    private fun loadStickerRecommendImages() {
        viewModelScope.launch {
            val images = getStickerRecommendImagesUseCase()
            sendEvent(event = HomeEvent.StickerRecommendImagesLoaded(images = images))
        }
    }
}
