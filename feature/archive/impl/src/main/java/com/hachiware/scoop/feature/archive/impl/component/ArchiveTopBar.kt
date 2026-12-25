package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopTopBar
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

// 다른 탭의 브랜드 상단 바와 같은 크기여야 로고가 제자리에서 사라진다.
private val BrandLogoWidth = 80.dp
private val BrandLogoHeight = 16.dp

/**
 * 보관함 상단 바.
 *
 * [titleProgress]가 0이면 다른 탭과 같은 브랜드 로고와 검색 아이콘을, 1이면 '보관함' 제목과
 * [actionText]를 보여준다. 앞 절반에서 브랜드 요소가 사라지고 뒤 절반에서 제목이 나타난다.
 */
@Composable
internal fun ArchiveTopBar(
    modifier: Modifier = Modifier,
    titleProgress: () -> Float = { 1f },
    actionText: String? = null,
    onActionClick: () -> Unit = {},
) {
    val brandAlpha = { (1f - titleProgress() * 2f).coerceIn(minimumValue = 0f, maximumValue = 1f) }
    val titleAlpha = { (titleProgress() * 2f - 1f).coerceIn(minimumValue = 0f, maximumValue = 1f) }

    ScoopTopBar(
        modifier = modifier,
        title = {
            Box(contentAlignment = Alignment.CenterStart) {
                Image(
                    painter = painterResource(id = ResourceR.drawable.scoop_redesign_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = BrandLogoWidth, height = BrandLogoHeight)
                        .graphicsLayer { alpha = brandAlpha() },
                    contentScale = ContentScale.Fit,
                )
                Text(
                    text = "보관함",
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha() },
                    color = ScoopColors.textPrimary,
                    style = ScoopTypography.heading2,
                )
            }
        },
        actions = {
            Box(contentAlignment = Alignment.CenterEnd) {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier
                        .size(size = ScoopIconSize.size24)
                        .graphicsLayer { alpha = brandAlpha() },
                    tint = ScoopColors.textPrimary,
                )
                // 사라지는 동안에도 글자가 남아 있도록 문구 자체를 전환 대상으로 둔다.
                AnimatedContent(
                    targetState = actionText,
                    transitionSpec = {
                        val spec = tween<Float>(durationMillis = ArchiveSelectionFadeMillis)
                        (fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)) using null
                    },
                    contentAlignment = Alignment.CenterEnd,
                    label = "ArchiveTopBarAction",
                ) { text ->
                    if (text != null) {
                        Text(
                            text = text,
                            modifier = Modifier
                                .graphicsLayer { alpha = titleAlpha() }
                                .clickable(
                                    interactionSource = null,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onActionClick,
                                ),
                            color = ScoopColors.textSecondary,
                            style = ScoopTypography.label1Medium,
                        )
                    }
                }
            }
        },
    )
}

@Preview(name = "ArchiveTopBar")
@Composable
private fun ArchiveTopBarPreview() {
    ArchiveTopBar(actionText = "취소")
}
