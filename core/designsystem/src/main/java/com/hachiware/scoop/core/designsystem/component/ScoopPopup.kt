package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

data class ScoopPopupButton(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
fun ScoopPopup(
    title: String,
    primaryButton: ScoopPopupButton,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    description: String? = null,
    secondaryButton: ScoopPopupButton? = null,
    tertiaryButton: ScoopPopupButton? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = ScoopColors.bgBase,
                shape = RoundedCornerShape(size = ScoopRadius.radius24)
            )
            .padding(all = ScoopSpacing.spacing20),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(size = ScoopIconSize.size28),
                colorFilter = ColorFilter.tint(color = ScoopColors.statusError),
            )
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
        }

        Text(
            text = title,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.heading2,
            textAlign = TextAlign.Center,
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
            Text(
                text = description,
                color = ScoopColors.textSecondary,
                style = ScoopTypography.body2Regular,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))

        Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8)) {
            ScoopPrimaryActionButton(text = primaryButton.text, onClick = primaryButton.onClick)
            if (secondaryButton != null) {
                ScoopActionButton(
                    text = secondaryButton.text,
                    onClick = secondaryButton.onClick,
                    containerColor = ScoopColors.bgFill,
                    contentColor = ScoopColors.textPrimary,
                )
            }
            if (tertiaryButton != null) {
                ScoopActionButton(
                    text = tertiaryButton.text,
                    onClick = tertiaryButton.onClick,
                    containerColor = ScoopColors.bgBase,
                    contentColor = ScoopColors.textSecondary,
                )
            }
        }
    }
}

@Preview(name = "ScoopPopup", showBackground = true, backgroundColor = 0xFF232323)
@Composable
private fun ScoopPopupPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing20),
    ) {
        ScoopPopup(
            title = "팝업 제목",
            description = "팝업 설명",
            primaryButton = ScoopPopupButton(text = "버튼 1", onClick = {}),
            secondaryButton = ScoopPopupButton(text = "버튼 2", onClick = {}),
        )
        ScoopPopup(
            title = "팝업 제목",
            description = "팝업 설명",
            primaryButton = ScoopPopupButton(text = "버튼 1", onClick = {}),
            secondaryButton = ScoopPopupButton(text = "버튼 2", onClick = {}),
            tertiaryButton = ScoopPopupButton(text = "버튼 3", onClick = {}),
        )
    }
}
