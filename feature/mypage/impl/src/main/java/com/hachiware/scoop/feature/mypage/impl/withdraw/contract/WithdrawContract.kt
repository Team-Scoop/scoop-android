package com.hachiware.scoop.feature.mypage.impl.withdraw.contract

internal data class WithdrawUiState(
    val isConfirmVisible: Boolean = false,
    val isSubmitting: Boolean = false,
)

internal sealed interface WithdrawEvent {
    data object BackClicked : WithdrawEvent
    data object WithdrawFailed : WithdrawEvent
    data object WithdrawSucceeded : WithdrawEvent
    data object WithdrawClicked : WithdrawEvent
    data object CancelClicked : WithdrawEvent
    data object ConfirmClicked : WithdrawEvent
}

internal sealed interface WithdrawSideEffect {
    data object NavigateBack : WithdrawSideEffect
    data object NavigateToWithdrawComplete : WithdrawSideEffect
    data object ShowRetryMessage : WithdrawSideEffect
    data object RequestWithdraw : WithdrawSideEffect
}
