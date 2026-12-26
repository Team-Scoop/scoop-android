package com.hachiware.scoop.feature.login.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButtonSize
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.feature.login.impl.contract.LoginUiState

/**
 * 온보딩 이후 진입하는 로그인 시도 화면을 그린다.
 * 중앙에 '로그인하기' 버튼을 배치하고 클릭 이벤트를 상위로 전달한다.
 */
@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    onLoginClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase)
            .systemBarsPadding()
            .padding(horizontal = ScoopLayout.screenPadding),
        contentAlignment = Alignment.Center,
    ) {
        ScoopPrimaryActionButton(
            text = "로그인하기",
            onClick = onLoginClick,
            size = ScoopActionButtonSize.Medium,
            enabled = !uiState.isLoading,
        )
    }
}
