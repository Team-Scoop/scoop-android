package com.hachiware.scoop.feature.sticker.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBrandTopBar
import com.hachiware.scoop.core.designsystem.component.ScoopFoldedCategoryLabel
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.component.scoopCategoryLabelAccentPaletteFor
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.core.ui.transition.BrandTopBarSharedKey
import com.hachiware.scoop.core.ui.transition.navSharedElement
import com.hachiware.scoop.domain.sticker.model.StickerCategory
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategorySectionUiModel
import com.hachiware.scoop.feature.sticker.impl.contract.StickerPreviewUiItem
import com.hachiware.scoop.feature.sticker.impl.contract.StickerUiState

private const val MaxPreviewStickersPerCategory = 8
private val ContentTopPadding = 16.dp
private val HeaderToStickersGap = 16.dp
private val SectionVerticalGap = 48.dp
private val StickerItemSize = 100.dp
private val StickerItemSpacing = 10.dp
private val ArrowTouchPadding = 8.dp

/**
 * 리뉴얼된 스티커 탭 메인 화면.
 * 상단 브랜드 탑바 아래에 depth 1 스티커 카테고리 섹션을 수직 스크롤로 나열하고,
 * 각 섹션 하위에 최대 8개의 100x100dp 스티커 프리뷰를 좌우 스크롤로 표출한다.
 */
@Composable
internal fun StickerScreen(
    uiState: StickerUiState,
    onCategoryArrowClick: (StickerCategory) -> Unit = {},
    onStickerClick: (StickerPreviewUiItem) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            ScoopBrandTopBar(
                onSearchClick = onSearchClick,
                showSearchAction = false,
                modifier = Modifier.navSharedElement(key = BrandTopBarSharedKey),
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding),
            verticalArrangement = Arrangement.spacedBy(space = SectionVerticalGap),
            contentPadding = PaddingValues(
                top = ContentTopPadding,
                bottom = ScoopBottomBarDefaults.ReservedBottomSpace + SectionVerticalGap,
            ),
        ) {
            itemsIndexed(
                items = uiState.categorySections,
                key = { _, section -> section.category.apiValue },
            ) { sectionIndex, section ->
                StickerCategorySection(
                    sectionIndex = sectionIndex,
                    section = section,
                    onArrowClick = { onCategoryArrowClick(section.category) },
                    onStickerClick = onStickerClick,
                )
            }
        }
    }
}

@Composable
private fun StickerCategorySection(
    sectionIndex: Int,
    section: StickerCategorySectionUiModel,
    onArrowClick: () -> Unit,
    onStickerClick: (StickerPreviewUiItem) -> Unit,
) {
    val palette = scoopCategoryLabelAccentPaletteFor(index = sectionIndex)
    val previewStickers = remember(key1 = section.stickers) {
        section.stickers.take(n = MaxPreviewStickersPerCategory)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        StickerCategoryHeaderRow(
            title = section.category.label,
            containerColor = palette.containerColor,
            foldColor = palette.foldColor,
            onArrowClick = onArrowClick,
        )

        VerticalSpacer(height = HeaderToStickersGap)

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = StickerItemSpacing),
            contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
        ) {
            items(
                items = previewStickers,
                key = { sticker -> sticker.id },
            ) { sticker ->
                StickerPreviewTile(
                    sticker = sticker,
                    onClick = { onStickerClick(sticker) },
                )
            }
        }
    }
}

@Composable
private fun StickerCategoryHeaderRow(
    title: String,
    containerColor: androidx.compose.ui.graphics.Color,
    foldColor: androidx.compose.ui.graphics.Color,
    onArrowClick: () -> Unit,
) {
    val arrowInteractionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = ScoopLayout.screenPadding - ArrowTouchPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoopFoldedCategoryLabel(
            text = title,
            containerColor = containerColor,
            foldColor = foldColor,
        )

        Box(
            modifier = Modifier
                .clickable(
                    interactionSource = arrowInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onArrowClick,
                )
                .padding(all = ArrowTouchPadding),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_chevron_right),
                contentDescription = "$title 더보기",
                modifier = Modifier.size(size = ScoopIconSize.size24),
                tint = ScoopColors.textTertiary,
            )
        }
    }
}

@Composable
private fun StickerPreviewTile(
    sticker: StickerPreviewUiItem,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(size = StickerItemSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!sticker.imageUrl.isNullOrBlank()) {
            val imageRequest = remember(key1 = sticker.imageUrl) {
                ImageRequest.Builder(context = context)
                    .data(data = sticker.imageUrl)
                    .crossfade(enable = true)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = sticker.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(id = sticker.imageResId),
                contentDescription = sticker.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
