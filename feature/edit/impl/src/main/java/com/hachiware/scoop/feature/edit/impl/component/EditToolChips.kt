package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.component.ScoopToolChip
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

@Composable
internal fun TemplateChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopToolChip(
        label = "템플릿",
        iconRes = R.drawable.ic_template_plus,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
internal fun StickerChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopToolChip(
        label = "스티커",
        iconRes = R.drawable.ic_sticker,
        onClick = onClick,
        modifier = modifier,
    )
}

@Preview(name = "EditToolChips", showBackground = true, backgroundColor = 0xFF111111)
@Composable
private fun EditToolChipsPreview() {
    Row(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        TemplateChip(onClick = {})
        StickerChip(onClick = {})
    }
}
