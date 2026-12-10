package com.hachiware.scoop.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR

private val TopBarHeight = 56.dp

/**
 * 상태 바 인셋을 포함해 56dp 높이로 표시되는 공용 상단 바.
 */
@Composable
fun ScoopTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = ScoopColors.bgBase)
            .statusBarsPadding()
            .height(height = TopBarHeight)
            .padding(horizontal = ScoopLayout.screenPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            title()
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            content = actions,
        )
    }
}

/**
 * 탭 첫 화면에서 사용하는 브랜드 로고 + 검색 액션 상단 바.
 */
@Composable
fun ScoopBrandTopBar(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }

    ScoopTopBar(
        title = {
            // TODO(resource-owner): 상단 바 브랜드 워드마크 로고 이미지 추가 시 교체
            Text(
                text = "scoop",
                color = ScoopColors.textPrimary,
                style = ScoopTypography.heading1,
            )
        },
        modifier = modifier,
        actions = {
            Icon(
                painter = painterResource(id = ResourceR.drawable.ic_search),
                contentDescription = "검색",
                modifier = Modifier
                    .size(size = ScoopIconSize.size24)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onSearchClick,
                    ),
                tint = ScoopColors.textPrimary,
            )
        },
    )
}
