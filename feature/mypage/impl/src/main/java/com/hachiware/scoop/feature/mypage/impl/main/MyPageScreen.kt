package com.hachiware.scoop.feature.mypage.impl.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.feature.mypage.impl.component.AccountPopup
import com.hachiware.scoop.feature.mypage.impl.component.MyPageMenuRow
import com.hachiware.scoop.feature.mypage.impl.component.MyPageTopBar

@Composable
internal fun MyPageScreen(
    isSubmitting: Boolean,
    isLogoutVisible: Boolean,
    onBackClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onCancelClick: () -> Unit,
    onConfirmClick: () -> Unit,
    onWithdrawClick: () -> Unit,
) {
    Scaffold(
        containerColor = ScoopColors.bgBase,
        topBar = { MyPageTopBar(title = "마이페이지", onBackClick = onBackClick) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .verticalScroll(state = rememberScrollState())
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(top = ScoopSpacing.spacing24, bottom = 26.dp),
        ) {
            AccountCard()
            Spacer(modifier = Modifier.height(height = ScoopLayout.sectionGap))
            MyPageMenuRow(label = "서비스 이용약관", onClick = onTermsClick)
            MyPageMenuRow(label = "개인정보처리방침", onClick = onPrivacyPolicyClick)
            MyPageMenuRow(label = "오픈소스 라이선스", onClick = onLicenseClick)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = ScoopSpacing.spacing12),
                color = ScoopColors.borderDefault,
            )
            MyPageMenuRow(label = "로그아웃", onClick = onLogoutClick)
            Spacer(modifier = Modifier.weight(weight = 1f))
            Text(
                text = "회원 탈퇴",
                style = ScoopTypography.label1Medium,
                lineHeight = 22.sp,
                color = ScoopColors.textSecondary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onWithdrawClick)
                    .padding(horizontal = ScoopSpacing.spacing8, vertical = 13.dp),
            )
        }
    }

    if (isLogoutVisible) {
        AccountPopup(
            isSubmitting = isSubmitting,
            title = "로그아웃할까요?",
            description = "같은 카카오 계정으로 다시 로그인하면\n보관한 스티커와 템플릿을 쓸 수 있어요.",
            primaryText = "로그아웃",
            onPrimaryClick = onConfirmClick,
            secondaryText = "취소",
            onSecondaryClick = onCancelClick,
            onBackDismiss = onCancelClick,
        )
    }
}

@Composable
private fun AccountCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .background(
                color = ScoopColors.bgSurface,
                shape = RoundedCornerShape(size = ScoopRadius.radius20),
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 14.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_color_logo_kakao),
            contentDescription = null,
            modifier = Modifier
                .size(size = 44.dp)
                .background(color = Color(color = 0xFFFEE500), shape = ScoopShapes.full)
                .padding(all = ScoopSpacing.spacing12),
        )
        Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4)) {
            Text(
                text = "내 정보",
                style = ScoopTypography.label1Medium,
                lineHeight = 22.sp,
                color = ScoopColors.textSecondary,
            )
            Text(text = "카카오톡 연동 중", style = ScoopTypography.headline2, color = ScoopColors.textPrimary)
        }
    }
}
