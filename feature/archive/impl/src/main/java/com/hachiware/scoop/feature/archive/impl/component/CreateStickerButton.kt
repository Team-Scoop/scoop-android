package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private const val GradientSolidStop = 0.6f

/** 나만의 스티커 목록 오른쪽 아래에 띄우는 만들기 버튼. */
@Composable
internal fun CreateStickerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(height = ScoopSize.buttonMd)
            .clip(shape = ScoopShapes.full)
            // Figma의 primary_gra: 왼쪽 위의 옅은 파랑에서 대각선으로 짙어진다.
            .background(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to ScoopColors.accentBlueFold,
                        GradientSolidStop to ScoopColors.brandDefault,
                    ),
                ),
            )
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing12),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_plus),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size16),
            tint = ScoopColors.textOnBrand,
        )
        Text(
            text = "나만의 스티커 만들기",
            color = ScoopColors.textOnBrand,
            style = ScoopTypography.label2SemiBold,
        )
    }
}

@Preview(name = "CreateStickerButton")
@Composable
private fun CreateStickerButtonPreview() {
    CreateStickerButton(onClick = {})
}
