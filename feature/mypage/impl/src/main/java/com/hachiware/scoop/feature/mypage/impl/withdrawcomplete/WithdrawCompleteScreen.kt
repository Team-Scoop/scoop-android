package com.hachiware.scoop.feature.mypage.impl.withdrawcomplete

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.feature.mypage.impl.component.WithdrawPrimaryButton

@Composable
internal fun WithdrawCompleteScreen(onLoginClick: () -> Unit) {
    Scaffold(containerColor = ScoopColors.bgBase) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(bottom = ScoopSpacing.spacing20),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(weight = 1f)
                    .verticalScroll(state = rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_circle_check),
                    contentDescription = null,
                    tint = ScoopColors.brandDefault,
                    modifier = Modifier.size(size = 52.dp),
                )
                Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing12))
                Text(
                    text = "회원 탈퇴가 완료됐어요",
                    style = ScoopTypography.heading1,
                    color = ScoopColors.textPrimary,
                )
                Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing12))
                Text(
                    text = "스쿱을 이용해 주셔서 감사해요.",
                    style = ScoopTypography.body2Regular,
                    lineHeight = 24.sp,
                    color = ScoopColors.textSecondary,
                )
            }

            WithdrawPrimaryButton(text = "로그인 화면으로", onClick = onLoginClick)
        }
    }
}

@Preview
@Composable
private fun WithdrawCompletePreview() {
    WithdrawCompleteScreen(onLoginClick = {})
}
