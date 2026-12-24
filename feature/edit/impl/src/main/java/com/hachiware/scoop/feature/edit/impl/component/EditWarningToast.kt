package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import kotlinx.coroutines.delay
import com.hachiware.scoop.core.resource.R as ResourceR

private const val OverflowWarningTransitionMillis = 300
private const val OverflowWarningHoldMillis = 1_500L

/** 스티커가 저장되는 영역 밖으로 나가 있음을 알리고, 일정 시간이 지나면 닫기를 요청한다. */
@Composable
internal fun EditOverflowWarning(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnDismiss by rememberUpdatedState(newValue = onDismiss)

    LaunchedEffect(key1 = visible) {
        if (visible) {
            delay(timeMillis = OverflowWarningTransitionMillis + OverflowWarningHoldMillis)
            currentOnDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = OverflowWarningTransitionMillis)),
        exit = fadeOut(animationSpec = tween(durationMillis = OverflowWarningTransitionMillis)),
    ) {
        EditWarningToast(message = "사진 밖으로 나온 부분은 저장되지 않아요")
    }
}

/** 편집 화면 상단에 띄우는 경고 토스트. 너비는 내용에 맞춘다. */
@Composable
internal fun EditWarningToast(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(
                color = ScoopColors.overlayDim,
                shape = RoundedCornerShape(size = ScoopRadius.radius8),
            )
            .padding(
                horizontal = ScoopSpacing.spacing16,
                vertical = ScoopSpacing.spacing12,
            ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_triangle_exclamation_fill),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size24),
            tint = ScoopColors.statusError,
        )
        Text(
            text = message,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.label1Medium,
        )
    }
}

@Preview(name = "EditWarningToast", showBackground = true, backgroundColor = 0xFFE9DFD5)
@Composable
private fun EditWarningToastPreview() {
    Box(modifier = Modifier.padding(all = ScoopSpacing.spacing20)) {
        EditWarningToast(message = "사진 밖으로 나온 부분은 저장되지 않아요")
    }
}
