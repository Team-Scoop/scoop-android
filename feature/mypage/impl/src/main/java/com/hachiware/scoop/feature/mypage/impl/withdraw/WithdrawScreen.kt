package com.hachiware.scoop.feature.mypage.impl.withdraw

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.mypage.impl.component.AccountPopup
import com.hachiware.scoop.feature.mypage.impl.component.MyPageTopBar
import com.hachiware.scoop.feature.mypage.impl.component.WithdrawPrimaryButton

@Composable
internal fun WithdrawScreen(
    isSubmitting: Boolean,
    isConfirmVisible: Boolean,
    onBackClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onCancelClick: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    Scaffold(
        containerColor = ScoopColors.bgBase,
        topBar = { MyPageTopBar(title = "회원 탈퇴", onBackClick = onBackClick) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(bottom = ScoopSpacing.spacing12),
        ) {
            Column(
                modifier = Modifier
                    .weight(weight = 1f)
                    .verticalScroll(state = rememberScrollState())
                    .padding(top = 35.dp, bottom = ScoopSpacing.spacing36),
            ) {
                Text(
                    text = "스쿱을 탈퇴하기 전에\n확인해 주세요",
                    style = ScoopTypography.title2,
                    color = ScoopColors.textPrimary,
                )
                Spacer(modifier = Modifier.height(height = 49.dp))
                WithdrawNotice(
                    title = "스쿱 계정을 복구할 수 없어요",
                    description = "탈퇴 후 같은 카카오 계정으로 가입해도\n이전 계정을 다시 사용할 수 없어요.",
                )
                Spacer(modifier = Modifier.height(height = ScoopLayout.sectionGap))
                WithdrawNotice(
                    title = "카카오 계정은 유지돼요",
                    description = "스쿱에서만 탈퇴해요. 카카오톡은 그대로\n이용할 수 있어요.",
                )
            }
            WithdrawPrimaryButton(text = "계속 이용하기", onClick = onBackClick)
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
            ScoopActionButton(
                text = "탈퇴하기",
                onClick = onWithdrawClick,
                containerColor = ScoopColors.bgBase,
                contentColor = ScoopColors.textSecondary,
                textStyle = ScoopTypography.label1Medium.copy(lineHeight = 22.sp),
            )
        }
    }

    if (isConfirmVisible) {
        AccountPopup(
            isSubmitting = isSubmitting,
            title = "정말 탈퇴할까요?",
            description = "탈퇴하면 스쿱 계정을 복구할 수 없어요.",
            primaryText = "취소",
            onPrimaryClick = onCancelClick,
            secondaryText = "회원 탈퇴",
            onSecondaryClick = onConfirmClick,
            onBackDismiss = onCancelClick,
        )
    }
}

@Composable
private fun WithdrawNotice(title: String, description: String) {
    Text(text = title, style = ScoopTypography.headline2, color = ScoopColors.textPrimary)
    Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing6))
    Text(
        text = description,
        style = ScoopTypography.body2Regular,
        lineHeight = 24.sp,
        color = ScoopColors.textSecondary,
    )
}
