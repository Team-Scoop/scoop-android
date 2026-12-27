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
        HomeTabTemplateDetailEvent.BookmarkClicked -> {
            val nextBookmarked = !currentState.isBookmarked
            if (nextBookmarked) {
                reducerResult(
                    newState = currentState.copy(isBookmarked = true),
                    sideEffect = HomeTabTemplateDetailSideEffect.ShowSaveSnackbar(
                        message = "저장했어요(스낵바 테스트)",
                    ),
                )
            } else {
                reducerResult(
                    newState = currentState.copy(isBookmarked = false),
                )
            }
        }
    }
}
