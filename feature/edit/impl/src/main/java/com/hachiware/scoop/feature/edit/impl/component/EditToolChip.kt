package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

/** 편집 하단 바에서 템플릿을 여는 칩이다. */
@Composable
internal fun TemplateChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditToolChip(
        label = "템플릿",
        iconRes = R.drawable.ic_template_plus,
        onClick = onClick,
        modifier = modifier,
    )
}

/** 편집 하단 바에서 스티커를 여는 칩이다. */
@Composable
internal fun StickerChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditToolChip(
        label = "스티커",
        iconRes = R.drawable.ic_sticker,
        onClick = onClick,
        modifier = modifier,
    )
}

/** 아이콘과 라벨을 가로로 배치한 알약형 칩이다. 높이는 40dp로 고정하고 너비는 내용에 맞춘다. */
@Composable
internal fun EditToolChip(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(height = 40.dp)
            .clip(shape = ScoopShapes.full)
            .background(color = ScoopColors.bgFill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(size = ScoopIconSize.size24),
            tint = ScoopColors.textTertiary,
        )
        Text(
            text = label,
            color = ScoopColors.textTertiary,
            style = ScoopTypography.body2Medium,
        )
    }
}

@Preview(name = "EditToolChip", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun EditToolChipPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        TemplateChip(onClick = {})
        StickerChip(onClick = {})
    }
}
