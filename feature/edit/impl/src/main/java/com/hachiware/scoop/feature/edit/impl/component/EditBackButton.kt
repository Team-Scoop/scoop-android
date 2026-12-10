package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

/** 편집 화면 상단에서 이전 화면으로 돌아가는 아이콘 버튼이다. 터치 영역은 48dp이다. */
@Composable
internal fun EditBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            tint = ScoopColors.textOnInverse,
        )
    }
}

@Preview(name = "EditBackButton", showBackground = true, backgroundColor = 0xFFF0EEEA)
@Composable
private fun EditBackButtonPreview() {
    EditBackButton(
        onClick = {},
        modifier = Modifier.padding(all = ScoopSpacing.spacing8),
    )
}
