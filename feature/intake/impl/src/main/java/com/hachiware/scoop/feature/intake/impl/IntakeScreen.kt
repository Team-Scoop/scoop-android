package com.hachiware.scoop.feature.intake.impl

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopTopBar
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState

/** 내 스티커 가져오기 화면을 그린다. */
@Composable
internal fun IntakeScreen(
    uiState: IntakeUiState,
    sendEvent: (IntakeEvent) -> Unit,
) {
    BackHandler { sendEvent(IntakeEvent.BackClicked) }

    Scaffold(
        topBar = {
            ScoopTopBar(
                title = {
                    Text(
                        text = "내 스티커 가져오기",
                        color = ScoopColors.textPrimary,
                        style = ScoopTypography.heading2,
                    )
                },
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        // 이미지 선택, 누끼, 객체 선택 UI가 이 영역에 추가된다.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "가져오기 화면 준비 중",
                color = ScoopColors.textSecondary,
                style = ScoopTypography.body1Regular,
            )
        }
    }
}

@Preview(name = "IntakeScreen")
@Composable
private fun IntakeScreenPreview() {
    IntakeScreen(uiState = IntakeUiState, sendEvent = {})
}
