package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private val PreviewStickerHeight = 150.dp
private val PreviewStickerHorizontalPadding = 40.dp

/**
 * 고른 스티커를 크게 보여주고 복사하거나 사진에 적용하는 바텀시트.
 *
 * @param name 스티커 이름. 나만의 스티커처럼 이름이 없으면 `null`을 넘겨 숨긴다.
 * @param sticker 스티커 이미지. 넘겨받은 [Modifier]를 적용해 미리보기 영역을 채운다.
 */
@Composable
internal fun ArchiveStickerPreviewSheet(
    name: String?,
    onCopyClick: () -> Unit,
    onUseClick: () -> Unit,
    onDismissRequest: () -> Unit,
    sticker: @Composable (Modifier) -> Unit,
) {
    ArchiveBottomSheet(onDismissRequest = onDismissRequest) {
        StickerPreviewContent(
            name = name,
            onCopyClick = onCopyClick,
            onUseClick = onUseClick,
            sticker = sticker,
        )
    }
}

@Composable
private fun StickerPreviewContent(
    name: String?,
    onCopyClick: () -> Unit,
    onUseClick: () -> Unit,
    sticker: @Composable (Modifier) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScoopLayout.screenPadding)
            .padding(top = ScoopSpacing.spacing12, bottom = ScoopSpacing.spacing16),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = PreviewStickerHeight)
                .padding(horizontal = PreviewStickerHorizontalPadding),
        ) {
            sticker(Modifier.fillMaxSize())
        }

        if (name != null) {
            VerticalSpacer(height = ScoopSpacing.spacing12)
            Text(
                text = name,
                color = ScoopColors.textPrimary,
                style = ScoopTypography.headline2,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        VerticalSpacer(height = ScoopSpacing.spacing48)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(size = ScoopSize.touchMin)
                    .clickable(role = Role.Button, onClick = onCopyClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_copy_fill),
                    contentDescription = "복사",
                    modifier = Modifier.size(size = ScoopIconSize.size24),
                    tint = ScoopColors.textPrimary,
                )
            }
            HorizontalSpacer(width = ScoopSpacing.spacing20)
            ScoopActionButton(
                text = "내 사진으로 꾸미기",
                onClick = onUseClick,
                containerColor = ScoopColors.brandDefault,
                contentColor = ScoopColors.textOnBrand,
                modifier = Modifier.weight(weight = 1f),
                shape = ScoopShapes.chip,
                pressedContainerColor = ScoopColors.brandPressed,
                textStyle = ScoopTypography.headline2,
            )
        }
    }
}

@Preview(name = "ArchiveStickerPreviewSheet", showBackground = true, backgroundColor = 0xFF090A0C)
@Composable
private fun ArchiveStickerPreviewSheetPreview() {
    ArchiveBottomSheetPreviewFrame {
        StickerPreviewContent(
            name = "스티커 이름",
            onCopyClick = {},
            onUseClick = {},
            sticker = { modifier ->
                Image(
                    painter = painterResource(id = ResourceR.drawable.ic_sparkle_fill),
                    contentDescription = null,
                    modifier = modifier,
                )
            },
        )
    }
}
