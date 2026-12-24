package com.hachiware.scoop.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

/** @param contentColor 아이콘 색. 그리기 단계에서 읽으므로 색이 움직여도 리컴포지션이 일어나지 않는다. */
@Composable
fun ScoopBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: ColorProducer = ColorProducer { ScoopColors.textOnPhoto },
) {
    // TODO(resource-owner): ic_chevron_left(왼쪽 꺾쇠 아이콘)가 없어 ic_chevron_right를 반전해 사용 중이다. 전용 아이콘이 추가되면 교체한다.
    Box(
        modifier = modifier
            .size(size = 48.dp)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = "뒤로 가기",
            modifier = Modifier
                .size(size = ScoopIconSize.size24)
                .scale(scaleX = -1f, scaleY = 1f),
            tint = contentColor,
        )
    }
}

@Preview(name = "ScoopBackButton", showBackground = true, backgroundColor = 0xFF525252)
@Composable
private fun ScoopBackButtonPreview() {
    ScoopBackButton(
        onClick = {},
        modifier = Modifier.padding(all = ScoopSpacing.spacing8),
    )
}
