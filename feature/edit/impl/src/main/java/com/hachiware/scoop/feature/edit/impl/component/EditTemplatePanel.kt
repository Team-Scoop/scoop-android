package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopTemplateCard
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

private const val TemplateColumnCount = 2

/** 보관한 템플릿을 고르는 패널. 높이는 [EditStickerPanel]과 같다. */
@Composable
internal fun EditTemplatePanel(
    templates: List<ArchivedTemplate>,
    onTemplateClick: (templateId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = TemplateColumnCount),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = EditPanelMinHeight)
            .fillMaxHeight(fraction = EditPanelHeightFraction),
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            top = ScoopSpacing.spacing24,
            end = ScoopLayout.screenPadding,
            bottom = maxOf(a = navigationBarInset, b = ScoopSpacing.spacing40),
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing24),
    ) {
        items(items = templates, key = { template -> template.id }) { template ->
            ScoopTemplateCard(
                name = template.name,
                onClick = { onTemplateClick(template.id) },
            ) {
                // 이름이 글자로 함께 있으므로 이미지는 따로 읽지 않는다.
                AsyncImage(
                    model = template.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape = ScoopShapes.chip)
                        .background(color = ScoopColors.bgSurface),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}

@Preview(
    name = "EditTemplatePanel",
    showBackground = true,
    backgroundColor = 0xFF090A0C,
    widthDp = 360,
)
@Composable
private fun EditTemplatePanelPreview() {
    EditTemplatePanel(
        templates = List(size = 4) { index ->
            ArchivedTemplate(
                id = index.toLong(),
                name = "템플릿 이름",
                mood = "",
                imageUrl = "",
            )
        },
        onTemplateClick = {},
    )
}
