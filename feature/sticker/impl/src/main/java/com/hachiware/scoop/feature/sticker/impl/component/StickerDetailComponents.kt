package com.hachiware.scoop.feature.sticker.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopToast
import com.hachiware.scoop.core.designsystem.component.ScoopToastAction
import com.hachiware.scoop.core.designsystem.component.ScoopToastType
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private val DetailTopBarHeight = 56.dp
private val BottomActionSize = 56.dp
private const val CopyToastTransitionMillis = 250
internal val StickerDetailScreenBottomPadding = 46.dp

/** 상세 오버레이 화면 상단에 선택적 제목과 우측 닫기 아이콘을 배치하는 탑바. */
@Composable
internal fun StickerDetailTopBar(
    onCloseClick: () -> Unit,
    title: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = DetailTopBarHeight)
            .padding(horizontal = ScoopLayout.screenPadding),
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                color = ScoopColors.textPrimary,
                style = ScoopTypography.headline1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(alignment = Alignment.Center)
                    .padding(horizontal = ScoopSpacing.spacing32),
            )
        }

        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_close),
            contentDescription = "닫기",
            modifier = Modifier
                .align(alignment = Alignment.CenterEnd)
                .size(size = ScoopIconSize.size24)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onCloseClick,
                ),
            tint = ScoopColors.textPrimary,
        )
    }
}

/** 상세 오버레이 화면 하단에 선택적 복사 버튼과 '내 사진에 써보기' 버튼을 배치한다. */
@Composable
internal fun StickerDetailBottomActions(
    onUseClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCopyClick: () -> Unit = {},
    showCopyButton: Boolean = true,
) {
    val copyInteractionSource = remember { MutableInteractionSource() }
    val useInteractionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showCopyButton) {
            Box(
                modifier = Modifier
                    .size(size = BottomActionSize)
                    .clip(shape = ScoopShapes.full)
                    .background(color = ScoopColors.bgFill)
                    .clickable(
                        interactionSource = copyInteractionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onCopyClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_copy),
                    contentDescription = "복사",
                    modifier = Modifier.size(size = ScoopIconSize.size24),
                    tint = ScoopColors.textPrimary,
                )
            }

            HorizontalSpacer(width = ScoopSpacing.spacing12)
        }

        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .height(height = BottomActionSize)
                .clip(shape = ScoopShapes.full)
                .background(color = ScoopColors.brandDefault)
                .clickable(
                    interactionSource = useInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onUseClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "내 사진에 써보기",
                color = ScoopColors.textOnBrand,
                style = ScoopTypography.headline2,
            )
        }
    }
}

/** 스티커 복사 완료 시 하단에 슬라이드 인/아웃으로 표시되는 토스트. */
@Composable
internal fun BoxScope.StickerCopyToast(
    visible: Boolean,
    onOpenInstagramClick: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(durationMillis = CopyToastTransitionMillis),
        ) { height -> height },
        exit = slideOutVertically(
            animationSpec = tween(durationMillis = CopyToastTransitionMillis),
        ) { height -> height },
        modifier = Modifier
            .align(alignment = Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(
                start = ScoopLayout.screenPadding,
                end = ScoopLayout.screenPadding,
                bottom = ScoopSpacing.spacing20,
            ),
    ) {
        ScoopToast(
            message = "스티커를 복사했어요",
            type = ScoopToastType.Success,
            action = ScoopToastAction(
                text = "인스타그램 바로가기",
                onClick = onOpenInstagramClick,
            ),
        )
    }
}
