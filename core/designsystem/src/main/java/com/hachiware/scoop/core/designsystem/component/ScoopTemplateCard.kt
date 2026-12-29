package com.hachiware.scoop.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

private const val ImageAspectRatio = 152f / 208f

/**
 * 템플릿 이미지 아래에 [name]을 한 줄로 보여 주는 카드. 너비는 [modifier]나 부모가 정한다.
 *
 * @param image 고정 비율 영역에 놓을 이미지. 모서리와 배경은 이미지 쪽에서 그린다.
 */
@Composable
fun ScoopTemplateCard(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    image: @Composable BoxScope.() -> Unit,
) {
    Column(
        modifier = modifier.combinedClickable(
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
                .aspectRatio(ratio = ImageAspectRatio),
            content = image,
        )
        Text(
            text = name,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.label2Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "ScoopTemplateCard", showBackground = true, backgroundColor = 0xFF222427)
@Composable
private fun ScoopTemplateCardPreview() {
    ScoopTemplateCard(
        name = "템플릿 이름",
        onClick = {},
        modifier = Modifier
            .padding(all = ScoopSpacing.spacing20)
            .width(width = 152.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ScoopColors.bgSurface, shape = ScoopShapes.chip),
        )
    }
}
