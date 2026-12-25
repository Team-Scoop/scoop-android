package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

private const val TemplateColumnCount = 2
private const val TemplateImageAspectRatio = 152f / 208f
private val CaptionDimHeight = 64.dp

/** 템플릿 탭의 2열 목록. */
@Composable
internal fun ArchiveTemplateGrid(
    templates: List<ArchivedTemplate>,
    isSelectionMode: Boolean,
    selectedKeys: Set<String>,
    onTemplateClick: (String) -> Unit,
    onTemplateLongClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(count = TemplateColumnCount),
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            top = ScoopSpacing.spacing16,
            end = ScoopLayout.screenPadding,
            bottom = ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16,
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing24),
    ) {
        items(items = templates, key = { template -> template.id }) { template ->
            val key = template.id.toString()
            TemplateCard(
                template = template,
                isSelectionMode = isSelectionMode,
                selected = key in selectedKeys,
                onClick = { onTemplateClick(key) },
                onLongClick = { onTemplateLongClick(key) },
            )
        }
    }
}

@Composable
private fun TemplateCard(
    template: ArchivedTemplate,
    isSelectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Column(
        modifier = Modifier.combinedClickable(
            interactionSource = null,
            indication = null,
            role = Role.Button,
            onLongClick = onLongClick,
            onClick = onClick,
        ),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio = TemplateImageAspectRatio)
                .clip(shape = RoundedCornerShape(size = ScoopRadius.radius8))
                .background(color = ScoopColors.bgSurface),
        ) {
            // 이름이 아래에 글자로 있으므로 이미지는 따로 읽지 않는다.
            AsyncImage(
                model = template.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .align(alignment = Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(height = CaptionDimHeight)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ScoopColors.overlayDimLight),
                        ),
                    ),
            )
            // Column 안이라 ColumnScope 확장이 잡히지 않도록 패키지까지 적는다.
            androidx.compose.animation.AnimatedVisibility(
                visible = isSelectionMode,
                modifier = Modifier
                    .align(alignment = Alignment.TopStart)
                    .padding(all = ScoopSpacing.spacing8),
                enter = fadeIn(animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis)),
                exit = fadeOut(animationSpec = tween(durationMillis = ArchiveSelectionFadeMillis)),
            ) {
                ArchiveSelectionIndicator(selected = selected)
            }
        }
        Text(
            text = template.name,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.label2Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
