package com.hachiware.scoop.feature.edit.impl.component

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
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

private val ToastContainerColor = Color(color = 0xFF454545)

/** 토스트 종류이다. 종류에 따라 아이콘과 색이 정해진다. */
internal enum class EditToastType(
    @DrawableRes val iconRes: Int,
    val iconTint: Color,
) {
    Success(iconRes = R.drawable.ic_circle_check_fill, iconTint = ScoopColors.statusSuccess),
    Error(iconRes = R.drawable.ic_circle_exclamation_fill, iconTint = ScoopColors.statusError),
}

/** 토스트 오른쪽에 붙는 액션 버튼의 글자와 클릭 동작이다. */
internal data class EditToastAction(
    val text: String,
    val onClick: () -> Unit,
)

/**
 * 아이콘과 메시지, 선택적 액션 버튼으로 구성되는 알약형 토스트이다.
 * 최소 높이는 액션이 없으면 48dp, 있으면 56dp이다. 표시 위치와 노출 시간은 띄우는 쪽에서 정한다.
 */
@Composable
internal fun EditToast(
    message: String,
    modifier: Modifier = Modifier,
    type: EditToastType = EditToastType.Success,
    action: EditToastAction? = null,
) {
    val minHeight = if (action != null) 56.dp else 48.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(
                color = ToastContainerColor,
                shape = RoundedCornerShape(size = ScoopRadius.radius16)
            )
            .padding(horizontal = ScoopSpacing.spacing12, vertical = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
    ) {
        Image(
            painter = painterResource(id = type.iconRes),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size20),
            colorFilter = ColorFilter.tint(color = type.iconTint),
        )
        Text(
            text = message,
            modifier = Modifier.weight(weight = 1f),
            color = ScoopColors.textPrimary,
            style = ScoopTypography.body2Regular,
            overflow = TextOverflow.Ellipsis,
        )
        if (action != null) {
            ToastActionChip(action = action)
        }
    }
}

@Composable
private fun ToastActionChip(action: EditToastAction) {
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
            .padding(horizontal = ScoopSpacing.spacing12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = action.text,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.label2Medium,
            maxLines = 1,
        )
    }
}

@Preview(name = "EditToast", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun EditToastPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing12),
    ) {
        EditToast(
            message = "저장했어요",
            action = EditToastAction(text = "갤러리 바로가기", onClick = {}),
        )
        EditToast(
            message = "복사했어요",
            action = EditToastAction(text = "인스타그램 바로가기", onClick = {}),
        )
        EditToast(message = "저장에 실패했어요", type = EditToastType.Error)
        EditToast(message = "복사에 실패했어요", type = EditToastType.Error)
    }
}
