package com.hachiware.scoop.feature.home.impl.contract

import com.hachiware.scoop.core.common.mvi.Reducer
import com.hachiware.scoop.core.common.mvi.ReducerResult

/** 홈 탭 템플릿 상세 화면의 상태 전이를 계산한다. */
internal class HomeTabTemplateDetailReducer :
    Reducer<HomeTabTemplateDetailUiState, HomeTabTemplateDetailEvent, HomeTabTemplateDetailSideEffect> {
    override fun reduce(
        currentState: HomeTabTemplateDetailUiState,
        event: HomeTabTemplateDetailEvent,
    ): ReducerResult<HomeTabTemplateDetailUiState, HomeTabTemplateDetailSideEffect> = when (event) {
        is HomeTabTemplateDetailEvent.StickersLoaded -> ReducerResult(
            newState = currentState.copy(stickers = event.stickers),
        )
        is HomeTabTemplateDetailEvent.StickerClicked -> {
            val nextSelectedIndex = if (currentState.selectedStickerIndex == event.index) {
                null
            } else {
                event.index
            }
            ReducerResult(
                newState = currentState.copy(selectedStickerIndex = nextSelectedIndex),
            )
        }
        HomeTabTemplateDetailEvent.HeartClicked -> reducerResult(
            newState = currentState,
            sideEffect = HomeTabTemplateDetailSideEffect.ShowSaveSnackbar(
                message = "저장했어요(스낵바 테스트)",
            ),
        )
    }
}
