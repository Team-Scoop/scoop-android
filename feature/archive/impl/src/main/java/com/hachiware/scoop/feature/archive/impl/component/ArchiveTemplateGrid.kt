package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

private const val TemplateColumnCount = 2
private const val TemplateImageAspectRatio = 152f / 208f

/**
 * 템플릿 탭의 2열 목록.
 *
 * @param openTemplateKey 상세를 연 템플릿의 키. 이 카드의 이미지는 상세로 옮겨 간다.
 * @param orderKey 정렬처럼 항목의 순서를 정하는 값. 바뀌면 칸이 움직이지 않고 바로 바뀐다.
 */
@Composable
internal fun SharedTransitionScope.ArchiveTemplateGrid(
    templates: List<ArchivedTemplate>,
    openTemplateKey: String?,
    isSelectionMode: Boolean,
    selectedKeys: Set<String>,
    orderKey: Any,
    onTemplateClick: (String) -> Unit,
    onTemplateLongClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
) {
    val isItemMotionEnabled = rememberItemMotionEnabled(
        state = state,
        orderKey = orderKey,
        itemCount = templates.size,
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(count = TemplateColumnCount),
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(
            start = ScoopLayout.screenPadding,
            end = ScoopLayout.screenPadding,
            bottom = ArchiveDeleteBarReservedSpace + ScoopSpacing.spacing16,
        ),
        horizontalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing16),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing24),
    ) {
        items(items = templates, key = { template -> template.id }) { template ->
            val key = template.id.toString()
            TemplateCard(
                template = template,
                isOpen = key == openTemplateKey,
                isSelectionMode = isSelectionMode,
                selected = key in selectedKeys,
                onClick = { onTemplateClick(key) },
                onLongClick = { onTemplateLongClick(key) },
                modifier = archiveItemMotion(enabled = isItemMotionEnabled),
            )
        }
    }
}

@Composable
private fun SharedTransitionScope.TemplateCard(
    template: ArchivedTemplate,
    isOpen: Boolean,
    isSelectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detailProgress = animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(durationMillis = TemplateDetailTransitionMillis),
        label = "ArchiveTemplateCardDetailProgress",
    )

    Column(
        modifier = modifier
            .combinedClickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .archiveWiggle(enabled = isSelectionMode),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio = TemplateImageAspectRatio),
        ) {
            ArchiveTemplateImage(
                template = template,
                visible = !isOpen,
                detailProgress = { detailProgress.value },
            )
            // Column 안이라 ColumnScope 확장이 잡히지 않도록 패키지까지 적는다.
            androidx.compose.animation.AnimatedVisibility(
                visible = isSelectionMode,
                modifier = Modifier
                    .align(alignment = Alignment.TopStart)
                    .padding(all = ScoopSpacing.spacing8),
                enter = ArchiveSelectionIndicatorEnter,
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
