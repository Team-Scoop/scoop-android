package com.hachiware.scoop.feature.mypage.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

/**
 * MyPage - [마이페이지·회원 탈퇴] 로그아웃 및 회원 탈퇴 확인 Popup
 */
@Composable
internal fun AccountPopup(
    isSubmitting: Boolean,
    title: String,
    description: String,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    secondaryText: String,
    onSecondaryClick: () -> Unit,
    onBackDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onBackDismiss,
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = ScoopLayout.sheetPadding)
                .fillMaxWidth()
                .background(
                    color = ScoopColors.bgRaised,
                    shape = RoundedCornerShape(size = ScoopRadius.radius24),
                )
                .verticalScroll(state = rememberScrollState())
                .padding(all = ScoopSpacing.spacing20),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = title, style = ScoopTypography.headline1, color = ScoopColors.textPrimary)
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
            Text(
                text = description,
                style = ScoopTypography.body3,
                color = ScoopColors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))
            ScoopActionButton(
                enabled = !isSubmitting,
                text = primaryText,
                onClick = onPrimaryClick,
                containerColor = ScoopColors.brandDefault,
                contentColor = ScoopColors.textOnBrand,
                shape = ScoopShapes.full,
                textStyle = ScoopTypography.label1SemiBold,
            )
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
            ScoopActionButton(
                enabled = !isSubmitting,
                text = secondaryText,
                onClick = onSecondaryClick,
                containerColor = ScoopColors.bgFill,
                contentColor = ScoopColors.textPrimary,
                shape = ScoopShapes.full,
                textStyle = ScoopTypography.label1SemiBold,
            )
        }
    }
}
