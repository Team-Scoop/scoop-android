package com.hachiware.scoop.feature.mypage.impl.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.mypage.api.MyPageKey
import com.hachiware.scoop.feature.mypage.impl.license.OpenSourceLicenseScreen
import com.hachiware.scoop.feature.mypage.impl.main.MyPageRoute
import com.hachiware.scoop.feature.mypage.impl.main.MyPageViewModel
import com.hachiware.scoop.feature.mypage.impl.withdraw.WithdrawRoute
import com.hachiware.scoop.feature.mypage.impl.withdraw.WithdrawViewModel
import com.hachiware.scoop.feature.mypage.impl.withdrawcomplete.WithdrawCompleteScreen
import kotlinx.serialization.Serializable

@Serializable
internal data object OpenSourceLicenseKey : NavKey

@Serializable
internal data object WithdrawKey : NavKey

@Serializable
internal data object WithdrawCompleteKey : NavKey

/**
 * 외부에서는 [MyPageKey]로 진입한다. 내부 목적지도 호스트의 백 스택을 공유한다.
 */
fun EntryProviderScope<NavKey>.registerMyPageGraph(
    navigate: (NavKey) -> Unit,
    resetSession: (NavKey) -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
) {
    entry<WithdrawCompleteKey> {
        WithdrawCompleteScreen(onLoginClick = onLoginClick)
    }
    entry<WithdrawKey> {
        WithdrawRoute(
            viewModel = hiltViewModel<WithdrawViewModel>(),
            onBackClick = onBackClick,
            onWithdrawComplete = { resetSession(WithdrawCompleteKey) },
        )
    }
    entry<OpenSourceLicenseKey> {
        OpenSourceLicenseScreen(onBackClick = onBackClick)
    }
    entry<MyPageKey> {
        MyPageRoute(
            viewModel = hiltViewModel<MyPageViewModel>(),
            onBackClick = onBackClick,
            onLicenseClick = { navigate(OpenSourceLicenseKey) },
            onWithdrawClick = { navigate(WithdrawKey) },
            onLogin = onLoginClick,
        )
    }
}
