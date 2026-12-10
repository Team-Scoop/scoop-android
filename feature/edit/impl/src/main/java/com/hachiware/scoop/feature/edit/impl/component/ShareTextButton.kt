package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

/** 위 버튼과의 간격을 포함한 높이이다. 아이콘과 글자는 아래쪽에 붙인다. */
private val ShareTextButtonHeight = 36.dp

/** 저장·공유 영역 맨 아래의 "공유하기" 텍스트 버튼이다. 배경과 누름 표시가 없다. */
@Composable
internal fun ShareTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = ShareTextButtonHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ScoopSpacing.spacing16),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // TODO(resource-owner): "공유하기" 전용 아이콘이 없어 ic_share_ios를 사용 중이다. 전용 아이콘이 추가되면 교체한다.
            Icon(
                painter = painterResource(id = R.drawable.ic_share_ios),
                contentDescription = null,
                modifier = Modifier.size(size = ScoopIconSize.size16),
                tint = ScoopColors.textTertiary,
            )
            Text(
                text = "공유하기",
                color = ScoopColors.textTertiary,
                style = ScoopTypography.label1Medium,
            )
        }
    }
}

@Preview(name = "ShareTextButton", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun ShareTextButtonPreview() {
    ShareTextButton(onClick = {})
}
