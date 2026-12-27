package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.resource.R as ResourceR

private val TopBarHeight = 56.dp
private val BrandLogoWidth = 80.dp
private val BrandLogoHeight = 16.dp

/**
 * 상태 바 인셋을 포함해 56dp 높이로 표시되는 공용 상단 바.
 */
@Composable
fun ScoopTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopColors.bgBase,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = containerColor)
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
 * 검색 액션이 있는 탭의 브랜드 상단 바.
 */
@Composable
fun ScoopBrandTopBar(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopColors.bgBase,
    showSearchAction: Boolean = true,
) {
    ScoopBrandTopBar(
        actionIcon = ResourceR.drawable.ic_search,
        actionDescription = "검색",
        onActionClick = onSearchClick,
        modifier = modifier,
        containerColor = containerColor,
        showAction = showSearchAction,
    )
}

@Composable
fun ScoopBrandTopBar(
    @DrawableRes actionIcon: Int,
    actionDescription: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopColors.bgBase,
    showAction: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }

    ScoopTopBar(
        title = {
            Image(
                painter = painterResource(id = ResourceR.drawable.scoop_redesign_logo),
                contentDescription = "scoop",
                modifier = Modifier.size(width = BrandLogoWidth, height = BrandLogoHeight),
                contentScale = ContentScale.Fit,
            )
        },
        modifier = modifier,
        containerColor = containerColor,
        actions = {
            if (showAction) {
                Icon(
                    painter = painterResource(id = actionIcon),
                    contentDescription = actionDescription,
                    modifier = Modifier
                        .size(size = ScoopIconSize.size24)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = onActionClick,
                        ),
                    tint = ScoopColors.textPrimary,
                )
            }
        },
    )
}
