package com.hachiware.scoop.feature.mypage.impl.withdraw

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawEvent
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawSideEffect
import kotlinx.coroutines.flow.Flow

@Composable
internal fun WithdrawRoute(
    viewModel: WithdrawViewModel,
    onBackClick: () -> Unit,
    onWithdrawComplete: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        onBackClick = onBackClick,
        onWithdrawComplete = onWithdrawComplete,
        onWithdrawRequest = viewModel::withdraw,
    )
    WithdrawScreen(
        isSubmitting = uiState.isSubmitting,
        isConfirmVisible = uiState.isConfirmVisible,
        onBackClick = { viewModel.sendEvent(event = WithdrawEvent.BackClicked) },
        onWithdrawClick = { viewModel.sendEvent(event = WithdrawEvent.WithdrawClicked) },
        onCancelClick = { viewModel.sendEvent(event = WithdrawEvent.CancelClicked) },
        onConfirmClick = { viewModel.sendEvent(event = WithdrawEvent.ConfirmClicked) },
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<WithdrawSideEffect>,
    onBackClick: () -> Unit,
    onWithdrawComplete: () -> Unit,
    onWithdrawRequest: () -> Unit,
) {
    val context = LocalContext.current
    val handleEffect by rememberUpdatedState<(WithdrawSideEffect) -> Unit>(
        newValue = { effect ->
            when (effect) {
                WithdrawSideEffect.ShowRetryMessage -> {
                    // TODO: 기획 확정 시 계정 요청 실패 문구와 표시 방식을 반영한다.
                    Toast.makeText(context, "잠시 후 다시 시도해 주세요.", Toast.LENGTH_SHORT).show()
                }
                WithdrawSideEffect.NavigateBack -> onBackClick()
                WithdrawSideEffect.NavigateToWithdrawComplete -> onWithdrawComplete()
                WithdrawSideEffect.RequestWithdraw -> onWithdrawRequest()
            }
        },
    )
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect -> handleEffect(effect) }
    }
}
