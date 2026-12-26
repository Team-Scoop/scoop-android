package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.domain.template.model.ArchivedTemplate

/** 목록의 카드 이미지가 상세로 옮겨 가는 시간. 배경 블러와 dim도 이 시간에 맞춘다. */
internal const val TemplateDetailTransitionMillis = 350

private val CaptionDimHeight = 64.dp
private val FoldCornerSize = 36.dp

private val TemplateBoundsTransform = BoundsTransform { _, _ ->
    tween(durationMillis = TemplateDetailTransitionMillis)
}

/**
 * 목록과 상세가 함께 쓰는 템플릿 이미지. 둘 중 [visible]인 쪽으로 위치와 크기가 이어진다.
 *
 * 옮겨 가는 동안에는 도착하는 쪽만 그려지므로, 두 쪽의 서로 다른 장식은 [detailProgress]로 이어 준다.
 *
 * @param detailProgress 0이면 목록의 아래쪽 dim을, 1이면 상세의 접힌 모서리를 그린다.
 */
@Composable
internal fun SharedTransitionScope.ArchiveTemplateImage(
    template: ArchivedTemplate,
    visible: Boolean,
    detailProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // 상세가 큰 이미지를 읽는 동안 목록에서 읽어 둔 이미지를 보여 주도록 캐시 키를 맞춘다.
    val imageRequest = remember(key1 = context, key2 = template.imageUrl) {
        ImageRequest.Builder(context = context)
            .data(data = template.imageUrl)
            .memoryCacheKey(key = template.imageUrl)
            .placeholderMemoryCacheKey(key = template.imageUrl)
            .build()
    }

    // 이름이 글자로 함께 있으므로 이미지는 따로 읽지 않는다.
    AsyncImage(
        model = imageRequest,
        contentDescription = null,
        modifier = modifier
            .sharedElementWithCallerManagedVisibility(
                sharedContentState = rememberSharedContentState(key = "archive-template-${template.id}"),
                visible = visible,
                boundsTransform = TemplateBoundsTransform,
            )
            .fillMaxSize()
            .clip(shape = ScoopShapes.chip)
            .drawWithContent { drawTemplateDecoration(progress = detailProgress()) }
            .background(color = ScoopColors.bgSurface),
        contentScale = ContentScale.Crop,
    )
}

private fun ContentDrawScope.drawTemplateDecoration(progress: Float) {
    val fold = FoldCornerSize.toPx() * progress
    if (fold > 0f) {
        val cutCorner = Path().apply {
            moveTo(x = 0f, y = 0f)
            lineTo(x = size.width, y = 0f)
            lineTo(x = size.width, y = size.height - fold)
            lineTo(x = size.width - fold, y = size.height)
            lineTo(x = 0f, y = size.height)
            close()
        }
        clipPath(path = cutCorner) { this@drawTemplateDecoration.drawContent() }
        val foldedCorner = Path().apply {
            moveTo(x = size.width - fold, y = size.height - fold)
            lineTo(x = size.width, y = size.height - fold)
            lineTo(x = size.width - fold, y = size.height)
            close()
        }
        drawPath(path = foldedCorner, color = ScoopColors.accentBlueFold)
    } else {
        drawContent()
    }

    if (progress < 1f) {
        val dimTop = size.height - CaptionDimHeight.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, ScoopColors.overlayDimLight),
                startY = dimTop,
                endY = size.height,
            ),
            topLeft = Offset(x = 0f, y = dimTop),
            size = Size(width = size.width, height = CaptionDimHeight.toPx()),
            alpha = 1f - progress,
        )
    }
}
