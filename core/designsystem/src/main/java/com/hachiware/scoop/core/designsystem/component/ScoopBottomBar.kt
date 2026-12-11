package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

/**
 * 플로팅 [ScoopBottomBar]의 배치 및 여백 계산에 사용하는 기본 치수.
 */
object ScoopBottomBarDefaults {
    /** 시스템 내비게이션 바 위로 띄우는 하단 여백. */
    val BottomMargin: Dp = ScoopSpacing.spacing16

    /** 기본 폰트 스케일 기준 바 자체의 높이. */
    val BarHeight: Dp = 69.dp

    /** 플로팅 바텀 바가 차지하는 하단 총 여유 공간(바 높이 + 하단 여백). */
    val ReservedBottomSpace: Dp = BarHeight + BottomMargin
}

/**
 * 플로팅 하단 내비게이션 바의 개별 탭 항목 모델.
 *
 * @param key 탭을 식별하는 키.
 * @param label 탭 하단에 표시할 텍스트.
 * @param iconRes 미선택 상태에서 표시할 아이콘 리소스.
 * @param selectedIconRes 선택 상태에서 표시할 아이콘 리소스.
 */
data class ScoopBottomBarItem<T>(
    val key: T,
    val label: String,
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val selectedIconRes: Int,
)

/**
 * 화면 하단에 플로팅 알약 형태로 표시되는 공용 커스텀 Bottom Navigation Bar.
 */
@Composable
fun <T> ScoopBottomBar(
    items: List<ScoopBottomBarItem<T>>,
    selectedKey: T,
    onItemClick: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = ScoopShapes.full,
            )
            .clip(shape = ScoopShapes.full)
            .background(color = ScoopColors.bgFill.copy(alpha = 0.7f))
            .padding(
                horizontal = ScoopSpacing.spacing16
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            ScoopBottomBarTab(
                item = item,
                selected = selected,
                onClick = { onItemClick(item.key) },
            )
        }
    }
}

@Composable
private fun <T> ScoopBottomBarTab(
    item: ScoopBottomBarItem<T>,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) ScoopColors.brandDefault else ScoopColors.textTertiary
    val labelStyle = if (selected) ScoopTypography.caption1Medium else ScoopTypography.caption1Regular
    val iconRes = if (selected) item.selectedIconRes else item.iconRes
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 67.dp)
            .clip(shape = ScoopShapes.full)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(
                horizontal = ScoopSpacing.spacing12,
                vertical = 9.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = item.label,
            modifier = Modifier.size(size = ScoopIconSize.size24),
            tint = contentColor,
        )
        //Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing4))
        Text(
            text = item.label,
            color = contentColor,
            style = labelStyle,
        )
    }
}
