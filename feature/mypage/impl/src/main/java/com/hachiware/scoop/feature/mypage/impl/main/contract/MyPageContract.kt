package com.hachiware.scoop.feature.mypage.impl.main.contract

internal data class MyPageUiState(
    val isLogoutVisible: Boolean = false,
    val isSubmitting: Boolean = false,
)

internal sealed interface MyPageEvent {
    data object BackClicked : MyPageEvent
    data object TermsClicked : MyPageEvent
    data object PrivacyPolicyClicked : MyPageEvent
    data object LicenseClicked : MyPageEvent
    data object WithdrawClicked : MyPageEvent
    data object LogoutFailed : MyPageEvent
    data object LogoutSucceeded : MyPageEvent
    data object LogoutClicked : MyPageEvent
    data object CancelClicked : MyPageEvent
    data object ConfirmClicked : MyPageEvent
}

internal sealed interface MyPageSideEffect {
    data object NavigateBack : MyPageSideEffect
    data object OpenTerms : MyPageSideEffect
    data object OpenPrivacyPolicy : MyPageSideEffect
    data object NavigateToLicense : MyPageSideEffect
    data object NavigateToWithdraw : MyPageSideEffect
    data object NavigateToLogin : MyPageSideEffect
    data object ShowRetryMessage : MyPageSideEffect
    data object RequestLogout : MyPageSideEffect
}
