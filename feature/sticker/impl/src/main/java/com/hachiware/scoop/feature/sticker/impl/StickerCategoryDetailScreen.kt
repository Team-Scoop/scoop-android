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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopBackButton
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.component.scoopCategoryLabelAccentPaletteFor
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.sticker.model.StickerSubCategory
import com.hachiware.scoop.feature.sticker.impl.contract.StickerCategoryDetailUiState
import com.hachiware.scoop.feature.sticker.impl.contract.StickerPreviewUiItem

private const val StickerGridColumnCount = 3
private val DetailTopBarHeight = 56.dp
private val TopBarToSubCategoryGap = 20.dp
private val SubCategoryToGridGap = 20.dp
private val GridItemSpacing = 10.dp
private val GridBottomPadding = 60.dp
private val GridToCreateCtaGap = 40.dp
private val CreateCtaTextToButtonGap = 12.dp
private val CreateCtaButtonCornerRadius = 8.dp
private val CreateCtaButtonHorizontalPadding = 46.dp
private val CreateCtaButtonVerticalPadding = 12.dp
private val SubCategoryChipSpacing = 8.dp
private val SubCategoryChipCornerRadius = 6.dp
private val SubCategoryChipFoldSize = 12.dp
private val SubCategoryChipHorizontalPadding = 16.dp
private val SubCategoryChipVerticalPadding = 10.dp

/**
 * 스티커 탭 메인에서 depth 1 카테고리의 우측 화살표를 눌렀을 때 표출되는 카테고리 상세 화면.
 * 상단 뒤로가기 + depth 1 카테고리명, 고정된 depth 2 가로 탭,
 * 그리고 20dp 상단 여백 + 3열 스티커 그리드 + 60dp 하단 여백이 함께 수직 스크롤된다.
 */
@Composable
internal fun StickerCategoryDetailScreen(
    uiState: StickerCategoryDetailUiState,
    onBackClick: () -> Unit,
    onSubCategoryClick: (StickerSubCategory) -> Unit = {},
    onStickerClick: (StickerPreviewUiItem) -> Unit = {},
    onCreateMyStickerClick: () -> Unit = {},
) {
    val accentPalette = scoopCategoryLabelAccentPaletteFor(index = uiState.category.ordinal)

    Scaffold(
        topBar = {
            StickerCategoryDetailTopBar(
                title = uiState.category.label,
                onBackClick = onBackClick,
            )
        },
        containerColor = ScoopColors.bgBase,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgBase)
                .padding(paddingValues = innerPadding),
        ) {
            if (uiState.subCategories.isNotEmpty()) {
                VerticalSpacer(height = TopBarToSubCategoryGap)

                StickerSubCategoryRow(
                    subCategories = uiState.subCategories,
                    selectedSubCategory = uiState.selectedSubCategory,
                    selectedContainerColor = accentPalette.containerColor,
                    selectedFoldColor = accentPalette.foldColor,
                    onSubCategoryClick = onSubCategoryClick,
                )
            }

            if (uiState.stickers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxWidth()
                        .padding(horizontal = ScoopLayout.screenPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CreateMyStickerCtaSection(
                        onClick = onCreateMyStickerClick,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(count = StickerGridColumnCount),
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = ScoopLayout.screenPadding,
                        top = SubCategoryToGridGap,
                        end = ScoopLayout.screenPadding,
                        bottom = GridBottomPadding,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(space = GridItemSpacing),
                    verticalArrangement = Arrangement.spacedBy(space = GridItemSpacing),
                ) {
                    items(
                        items = uiState.stickers,
                        key = { sticker -> sticker.id },
                    ) { sticker ->
                        StickerCategoryGridTile(
                            sticker = sticker,
                            onClick = { onStickerClick(sticker) },
                        )
                    }

                    item(
                        key = "create_my_sticker_cta",
                        span = { GridItemSpan(currentLineSpan = maxLineSpan) },
                    ) {
                        CreateMyStickerCtaSection(
                            onClick = onCreateMyStickerClick,
                            modifier = Modifier.padding(top = GridToCreateCtaGap - GridItemSpacing),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCategoryDetailTopBar(
    title: String,
    onBackClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ScoopColors.bgBase)
            .statusBarsPadding()
            .height(height = DetailTopBarHeight)
            .padding(start = ScoopSpacing.spacing4, end = ScoopLayout.screenPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoopBackButton(
            onClick = onBackClick,
            contentColor = ColorProducer { ScoopColors.textPrimary },
        )

        HorizontalSpacer(width = ScoopSpacing.spacing4)

        Text(
            text = title,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.headline1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StickerSubCategoryRow(
    subCategories: List<StickerSubCategory>,
    selectedSubCategory: StickerSubCategory?,
    selectedContainerColor: Color,
    selectedFoldColor: Color,
    onSubCategoryClick: (StickerSubCategory) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = SubCategoryChipSpacing),
        contentPadding = PaddingValues(horizontal = ScoopLayout.screenPadding),
    ) {
        items(
            items = subCategories,
            key = { subCategory -> subCategory.apiValue },
        ) { subCategory ->
            val isSelected = subCategory == selectedSubCategory
            StickerSubCategoryChip(
                label = subCategory.label,
                selected = isSelected,
                selectedContainerColor = selectedContainerColor,
                selectedFoldColor = selectedFoldColor,
                onClick = { onSubCategoryClick(subCategory) },
            )
        }
    }
}

@Composable
private fun StickerSubCategoryChip(
    label: String,
    selected: Boolean,
    selectedContainerColor: Color,
    selectedFoldColor: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val chipModifier = if (selected) {
        Modifier.drawBehind {
            val width = size.width
            val height = size.height
            val radius = SubCategoryChipCornerRadius.toPx()
                .coerceAtMost(maximumValue = minOf(a = width, b = height) / 2f)
            val fold = SubCategoryChipFoldSize.toPx()
                .coerceAtMost(maximumValue = minOf(a = width, b = height))

            val bodyPath = Path().apply {
                moveTo(x = radius, y = 0f)
                lineTo(x = width - radius, y = 0f)
                arcTo(
                    rect = Rect(
                        left = width - radius * 2f,
                        top = 0f,
                        right = width,
                        bottom = radius * 2f,
                    ),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false,
                )
                lineTo(x = width, y = height - fold)
                lineTo(x = width - fold, y = height)
                lineTo(x = radius, y = height)
                arcTo(
                    rect = Rect(
                        left = 0f,
                        top = height - radius * 2f,
                        right = radius * 2f,
                        bottom = height,
                    ),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false,
                )
                lineTo(x = 0f, y = radius)
                arcTo(
                    rect = Rect(
                        left = 0f,
                        top = 0f,
                        right = radius * 2f,
                        bottom = radius * 2f,
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false,
                )
                close()
            }
            drawPath(path = bodyPath, color = selectedContainerColor)

            val foldPath = Path().apply {
                moveTo(x = width - fold, y = height - fold)
                lineTo(x = width, y = height - fold)
                lineTo(x = width - fold, y = height)
                close()
            }
            drawPath(path = foldPath, color = selectedFoldColor)
        }
    } else {
        Modifier
            .clip(shape = RoundedCornerShape(size = SubCategoryChipCornerRadius))
            .background(color = ScoopColors.bgFill)
    }

    Box(
        modifier = chipModifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(
                horizontal = SubCategoryChipHorizontalPadding,
                vertical = SubCategoryChipVerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) ScoopColors.textOnBrand else ScoopColors.textTertiary,
            style = ScoopTypography.headline2,
            maxLines = 1,
        )
    }
}

@Composable
private fun StickerCategoryGridTile(
    sticker: StickerPreviewUiItem,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ratio = 1f)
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

@Composable
private fun CreateMyStickerCtaSection(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val buttonShape = remember { RoundedCornerShape(size = CreateCtaButtonCornerRadius) }
    val buttonGradient = remember {
        Brush.linearGradient(
            colorStops = arrayOf(
                0f to ScoopColors.accentBlueFold,
                1f to ScoopColors.accentBlue,
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "원하는 스티커가 없다면?",
            color = ScoopColors.textTertiary,
            style = ScoopTypography.body2Medium,
        )

        VerticalSpacer(height = CreateCtaTextToButtonGap)

        Box(
            modifier = Modifier
                .clip(shape = buttonShape)
                .background(brush = buttonGradient)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(
                    horizontal = CreateCtaButtonHorizontalPadding,
                    vertical = CreateCtaButtonVerticalPadding,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "내 사진으로 스티커 만들기",
                color = ScoopColors.textOnBrand,
                style = ScoopTypography.headline2,
            )
        }
    }
}
