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

        is HomeTabTemplateDetailEvent.BookmarkStateLoaded -> ReducerResult(
            newState = currentState.copy(isBookmarked = event.isBookmarked),
        )

        HomeTabTemplateDetailEvent.BookmarkUpdateStarted -> ReducerResult(
            newState = currentState.copy(isBookmarkUpdating = true),
        )

        is HomeTabTemplateDetailEvent.BookmarkUpdateSucceeded -> reducerResult(
            newState = currentState.copy(
                isBookmarked = event.isBookmarked,
                isBookmarkUpdating = false,
            ),
            sideEffect = HomeTabTemplateDetailSideEffect.ShowBookmarkSnackbar(
                message = if (event.isBookmarked) "템플릿을 저장했어요" else "저장을 취소했어요",
                isSaved = event.isBookmarked,
            ),
        )

        HomeTabTemplateDetailEvent.BookmarkUpdateFailed -> ReducerResult(
            newState = currentState.copy(isBookmarkUpdating = false),
        )
    }
}
