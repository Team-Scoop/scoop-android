package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.PrimitiveColor
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

private val ToastContainerColor = PrimitiveColor.Gray600
private val ToastMinHeight = 56.dp

enum class ScoopToastType(
    @DrawableRes val iconRes: Int,
    val iconTint: Color,
) {
    Success(iconRes = R.drawable.ic_circle_check_fill, iconTint = ScoopColors.statusSuccess),
    Cancel(iconRes = R.drawable.ic_circle_check_fill, iconTint = ScoopColors.statusError),
    Error(iconRes = R.drawable.ic_circle_exclamation_fill, iconTint = ScoopColors.statusError),
}

data class ScoopToastAction(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
fun ScoopToast(
    message: String,
    modifier: Modifier = Modifier,
    type: ScoopToastType = ScoopToastType.Success,
    action: ScoopToastAction? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ToastMinHeight)
            .background(
                color = ToastContainerColor,
                shape = RoundedCornerShape(size = ScoopRadius.radius8)
            )
            .padding(horizontal = ScoopSpacing.spacing12, vertical = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        Image(
            painter = painterResource(id = type.iconRes),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size24),
            colorFilter = ColorFilter.tint(color = type.iconTint),
        )
        Text(
            text = message,
            modifier = Modifier.weight(weight = 1f),
            color = ScoopColors.textOnPhoto,
            style = ScoopTypography.body2Medium,
            overflow = TextOverflow.Ellipsis,
        )
        if (action != null) {
            ToastActionChip(action = action)
        }
    }
}

@Composable
private fun ToastActionChip(action: ScoopToastAction) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .heightIn(min = 32.dp)
            .clip(shape = ScoopShapes.full)
            .background(color = ScoopColors.bgFill)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = action.onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = action.text,
            color = ScoopColors.textOnPhoto,
            style = ScoopTypography.caption1SemiBold,
            maxLines = 1,
        )
    }
}

@Preview(name = "ScoopToast", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ScoopToastPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
    ) {
        ScoopToast(
            message = "저장했어요",
            action = ScoopToastAction(text = "갤러리 바로가기", onClick = {}),
        )
        ScoopToast(
            message = "복사했어요",
            action = ScoopToastAction(text = "인스타그램 바로가기", onClick = {}),
        )
        ScoopToast(message = "저장에 실패했어요", type = ScoopToastType.Error)
        ScoopToast(message = "복사에 실패했어요", type = ScoopToastType.Error)
    }
}
