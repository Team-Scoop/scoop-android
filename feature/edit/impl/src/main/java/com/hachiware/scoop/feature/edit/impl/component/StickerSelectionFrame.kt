package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.shape.ScoopStroke
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R
import com.hachiware.scoop.feature.edit.impl.R as EditR

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

private val HandleSize = ScoopIconSize.size28

/** 프레임이 내용 바깥 한쪽에 두는 여백이다. 핸들 절반과 테두리 안쪽 여백을 더한 값이다. */
internal val StickerFrameInset = HandleSize / 2 + ScoopSpacing.spacing4

/**
 * 스티커를 감싸 선택 테두리와 복제·크기 조절 핸들을 보여준다.
 * 선택 여부가 바뀌어도 스티커 위치가 유지되도록 핸들이 차지할 여백은 항상 확보한다.
 * [handlesVisible]이 false이면 선택 상태라도 테두리만 보여준다.
 */
@Composable
internal fun StickerSelectionFrame(
    selected: Boolean,
    onDuplicateClick: () -> Unit,
    modifier: Modifier = Modifier,
    resizeHandleModifier: Modifier = Modifier,
    handlesVisible: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .padding(all = HandleSize / 2)
                .then(
                    other = if (selected) {
                        Modifier.border(
                            width = ScoopStroke.stroke1,
                            color = ScoopColors.borderInverse
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(all = ScoopSpacing.spacing4),
        ) {
            content()
        }

        if (selected && handlesVisible) {
            StickerHandle(
                iconRes = R.drawable.ic_copy_fill,
                contentDescription = "스티커 복제",
                modifier = Modifier
                    .align(alignment = Alignment.TopStart)
                    .clip(shape = ScoopShapes.full)
                    .clickable(role = Role.Button, onClick = onDuplicateClick),
            )
            StickerHandle(
                iconRes = R.drawable.ic_full,
                contentDescription = "스티커 크기 조절",
                modifier = Modifier
                    .align(alignment = Alignment.BottomEnd)
                    .then(other = resizeHandleModifier),
            )
        }
    }
}

@Composable
private fun StickerHandle(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size = HandleSize)
            .background(color = ScoopColors.bgInverse, shape = ScoopShapes.full),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(size = ScoopIconSize.size16),
            tint = ScoopColors.textOnInverse,
        )
    }
}

@Preview(
    name = "StickerSelectionFrame · Selected / Default",
    showBackground = true,
    backgroundColor = 0xFF232323
)
@Composable
private fun StickerSelectionFramePreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing40),
    ) {
        listOf(true, false).forEach { selected ->
            StickerSelectionFrame(
                selected = selected,
                onDuplicateClick = {},
            ) {
                Box(
                    modifier = Modifier.size(size = 80.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = EditR.drawable.sample_sticker_sparkle),
                        contentDescription = "반짝이 스티커",
                        modifier = Modifier
                            .size(size = 60.dp)
                            .rotate(degrees = 18f),
                    )
                }
            }
        }
    }
}
