package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabItem
import com.hachiware.scoop.core.designsystem.component.ScoopChipTabRow
import com.hachiware.scoop.core.designsystem.component.ScoopTemplateCard
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.domain.template.model.ArchivedTemplate
import com.hachiware.scoop.domain.template.model.HomeTemplate
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.core.resource.R as ResourceR

private const val TemplateColumnCount = 2

/** `null`은 보관한 템플릿이다. */
private val TemplateTabMoods: List<TemplateMood?> = listOf(element = null) + TemplateMood.entries

private val TemplateTabs: List<ScoopChipTabItem> = TemplateTabMoods.map { mood ->
    if (mood == null) {
        ScoopChipTabItem.Icon(
            iconRes = ResourceR.drawable.ic_bookmark,
            contentDescription = "보관한 템플릿",
        )
    } else {
        ScoopChipTabItem.Label(text = mood.label)
    }
}

/** 보관한 템플릿이나 무드별 템플릿을 고르는 패널. 높이는 [EditStickerPanel]과 같다. */
@Composable
internal fun EditTemplatePanel(
    selectedMood: TemplateMood?,
    savedTemplates: List<ArchivedTemplate>,
    moodTemplates: Map<TemplateMood, List<HomeTemplate>>,
    onMoodClick: (TemplateMood?) -> Unit,
    onTemplateClick: (templateId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gridState = key(selectedMood) { rememberLazyGridState() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = EditPanelMinHeight)
            .fillMaxHeight(fraction = EditPanelHeightFraction)
            .padding(top = ScoopSpacing.spacing24),
    ) {
        ScoopChipTabRow(
            items = TemplateTabs,
            selectedIndex = TemplateTabMoods.indexOf(element = selectedMood),
            onTabClick = { index -> onMoodClick(TemplateTabMoods[index]) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        )
        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))
        LazyVerticalGrid(
            columns = GridCells.Fixed(count = TemplateColumnCount),
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f),
            state = gridState,
            contentPadding = PaddingValues(
                start = ScoopLayout.screenPadding,
                end = ScoopLayout.screenPadding,
                bottom = maxOf(a = navigationBarInset, b = ScoopSpacing.spacing40),
            ),
            horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
            verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing24),
        ) {
            if (selectedMood == null) {
                items(items = savedTemplates, key = { template -> template.id }) { template ->
                    TemplateCard(
                        name = template.name,
                        imageUrl = template.imageUrl,
                        onClick = { onTemplateClick(template.id) },
                    )
                }
            } else {
                items(
                    items = moodTemplates[selectedMood].orEmpty(),
                    key = { template -> template.id },
                ) { template ->
                    TemplateCard(
                        name = template.name,
                        imageUrl = template.templateUrl,
                        onClick = { onTemplateClick(template.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    name: String,
    imageUrl: String,
    onClick: () -> Unit,
) {
    ScoopTemplateCard(name = name, onClick = onClick) {
        // 이름이 글자로 함께 있으므로 이미지는 따로 읽지 않는다.
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape = ScoopShapes.chip)
                .background(color = ScoopColors.bgSurface),
            contentScale = ContentScale.Crop,
        )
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
        selectedMood = null,
        savedTemplates = List(size = 4) { index ->
            ArchivedTemplate(
                id = index.toLong(),
                name = "템플릿 이름",
                mood = "",
                imageUrl = "",
            )
        },
        moodTemplates = emptyMap(),
        onMoodClick = {},
        onTemplateClick = {},
    )
}
