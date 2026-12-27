package com.hachiware.scoop.feature.home.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.usecase.GetMoodDiscoveryCategoriesUseCase
import com.hachiware.scoop.domain.template.usecase.GetRecommendedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.GetStickerRecommendImagesUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplatesByMoodsUseCase
import com.hachiware.scoop.domain.template.usecase.GetTodayScoopCategoriesUseCase
import com.hachiware.scoop.feature.home.impl.contract.HomeEvent
import com.hachiware.scoop.feature.home.impl.contract.HomeReducer
import com.hachiware.scoop.feature.home.impl.contract.HomeSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 홈 화면의 상태를 관리한다. */
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val getRecommendedTemplatesUseCase: GetRecommendedTemplatesUseCase,
    private val getTemplatesByMoodsUseCase: GetTemplatesByMoodsUseCase,
    private val getTodayScoopCategoriesUseCase: GetTodayScoopCategoriesUseCase,
    private val getMoodDiscoveryCategoriesUseCase: GetMoodDiscoveryCategoriesUseCase,
    private val getStickerRecommendImagesUseCase: GetStickerRecommendImagesUseCase,
) : BaseViewModel<HomeUiState, HomeEvent, HomeSideEffect>(
    initialState = HomeUiState(),
    reducer = HomeReducer(),
) {
    init {
        loadRecommendedTemplates()
        loadTemplatesByMoods()
        loadTodayScoopCategories()
        loadMoodDiscoveryCategories()
        loadStickerRecommendImages()
    }

    fun onMyPageClick() {
        sendEvent(event = HomeEvent.MyPageClicked)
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

    private fun loadRecommendedTemplates() {
        viewModelScope.launch {
            try {
                val templates = getRecommendedTemplatesUseCase(
                    size = GetRecommendedTemplatesUseCase.DefaultSize,
                )
                sendEvent(event = HomeEvent.RecommendedTemplatesLoaded(templates = templates))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 앱이 중단되지 않도록 빈 상태를 유지한다.
            }
        }
    }

    private fun loadTemplatesByMoods() {
        viewModelScope.launch {
            try {
                val groups = getTemplatesByMoodsUseCase(moods = TemplateMood.entries)
                sendEvent(event = HomeEvent.MoodTemplatesLoaded(groups = groups))
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (_: Throwable) {
                // 네트워크 오류 시 앱이 중단되지 않도록 빈 상태를 유지한다.
            }
        }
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
