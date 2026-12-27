package com.hachiware.scoop.feature.mypage.impl.main

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hachiware.scoop.feature.mypage.impl.component.openDocument
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageEvent
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageSideEffect
import kotlinx.coroutines.flow.Flow

private const val TermsUrl = "https://depromeet.notion.site/44345b4338b380fcb3fedd4354de7613?source=copy_link"
private const val PrivacyPolicyUrl = "https://depromeet.notion.site/44345b4338b3809bb0b2edc3cb4761fc?source=copy_link"

@Composable
internal fun MyPageRoute(
    viewModel: MyPageViewModel,
    onBackClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onLogin: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSideEffect(
        sideEffect = viewModel.sideEffect,
        onBackClick = onBackClick,
        onLicenseClick = onLicenseClick,
        onWithdrawClick = onWithdrawClick,
        onLogin = onLogin,
        onLogoutRequest = viewModel::logout,
    )
    MyPageScreen(
        isSubmitting = uiState.isSubmitting,
        isLogoutVisible = uiState.isLogoutVisible,
        onBackClick = { viewModel.sendEvent(event = MyPageEvent.BackClicked) },
        onTermsClick = { viewModel.sendEvent(event = MyPageEvent.TermsClicked) },
        onPrivacyPolicyClick = { viewModel.sendEvent(event = MyPageEvent.PrivacyPolicyClicked) },
        onLicenseClick = { viewModel.sendEvent(event = MyPageEvent.LicenseClicked) },
        onWithdrawClick = { viewModel.sendEvent(event = MyPageEvent.WithdrawClicked) },
        onLogoutClick = { viewModel.sendEvent(event = MyPageEvent.LogoutClicked) },
        onCancelClick = { viewModel.sendEvent(event = MyPageEvent.CancelClicked) },
        onConfirmClick = { viewModel.sendEvent(event = MyPageEvent.ConfirmClicked) },
    )
}

@Composable
private fun TrackSideEffect(
    sideEffect: Flow<MyPageSideEffect>,
    onBackClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onLogin: () -> Unit,
    onLogoutRequest: () -> Unit,
) {
    val context = LocalContext.current
    val handleEffect by rememberUpdatedState<(MyPageSideEffect) -> Unit>(
        newValue = { effect ->
            when (effect) {
                MyPageSideEffect.ShowRetryMessage -> {
                    // TODO: 기획 확정 시 계정 요청 실패 문구와 표시 방식을 반영한다.
                    Toast.makeText(context, "잠시 후 다시 시도해 주세요.", Toast.LENGTH_SHORT).show()
                }
                MyPageSideEffect.NavigateBack -> onBackClick()
                MyPageSideEffect.OpenTerms -> openDocument(context = context, url = TermsUrl)
                MyPageSideEffect.OpenPrivacyPolicy -> openDocument(context = context, url = PrivacyPolicyUrl)
                MyPageSideEffect.NavigateToLicense -> onLicenseClick()
                MyPageSideEffect.NavigateToWithdraw -> onWithdrawClick()
                MyPageSideEffect.NavigateToLogin -> onLogin()
                MyPageSideEffect.RequestLogout -> onLogoutRequest()
            }
        },
    )
    LaunchedEffect(key1 = sideEffect) {
        sideEffect.collect { effect -> handleEffect(effect) }
    }
}
