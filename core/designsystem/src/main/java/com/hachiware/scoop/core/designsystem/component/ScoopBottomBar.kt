package com.hachiware.scoop.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

private const val SlideMillis = 250

/**
 * 하단 고정 [ScoopBottomBar]의 배치·치수·색상 기본값.
 * 스타일이나 간격 변경 시 이 객체의 토큰만 수정해 일괄 반영할 수 있다.
 */
object ScoopBottomBarDefaults {
    /** 바텀 바 배경색. */
    val ContainerColor: Color = ScoopColors.bgBase

    /** 선택된 탭의 아이콘·텍스트 색상. */
    val SelectedContentColor: Color = Color.White

    /** 미선택 탭의 아이콘·텍스트 색상. */
    val UnselectedContentColor: Color = ScoopColors.textTertiary

    /** 시스템 내비게이션 바 인셋을 제외한 바 자체의 높이. */
    val BarHeight: Dp = 64.dp

    /** 가운데 탭 기준 좌우 탭 사이의 가로 간격. */
    val TabSpacing: Dp = 18.dp

    /** 개별 탭의 최소 가로 너비. */
    val TabMinWidth: Dp = 67.dp

    /** 아이콘과 라벨 사이 세로 간격. */
    val IconLabelSpacing: Dp = ScoopSpacing.spacing4

    /** 스크롤 콘텐츠 하단에 확보할 바텀 바 여유 공간. */
    val ReservedBottomSpace: Dp = BarHeight

    /** 화면 아래에서 올라오는 등장. 바텀 바와 자리를 바꾸는 하단 버튼에도 써서 움직임을 맞춘다. */
    val EnterTransition: EnterTransition = slideInVertically(
        animationSpec = tween(durationMillis = SlideMillis),
        initialOffsetY = { fullHeight -> fullHeight },
    )

    /** 화면 아래로 내려가는 퇴장. 바텀 바와 자리를 바꾸는 하단 버튼에도 써서 움직임을 맞춘다. */
    val ExitTransition: ExitTransition = slideOutVertically(
        animationSpec = tween(durationMillis = SlideMillis),
        targetOffsetY = { fullHeight -> fullHeight },
    )
}

/**
 * 하단 내비게이션 바의 개별 탭 항목 모델.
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
 * 기기 내비게이션 바 바로 위에 가로 전체 폭으로 고정되는 공용 Bottom Navigation Bar.
 *
 * 가운데 탭을 중심으로 좌우 탭을 [tabSpacing] 간격으로 배치하고 남은 좌우 영역은 빈 공간으로 채운다.
 */
@Composable
fun <T> ScoopBottomBar(
    items: List<ScoopBottomBarItem<T>>,
    selectedKey: T,
    onItemClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopBottomBarDefaults.ContainerColor,
    selectedContentColor: Color = ScoopBottomBarDefaults.SelectedContentColor,
    unselectedContentColor: Color = ScoopBottomBarDefaults.UnselectedContentColor,
    tabSpacing: Dp = ScoopBottomBarDefaults.TabSpacing,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = containerColor)
            // 바텀 바의 빈 영역 터치가 뒤 콘텐츠로 통과하지 않도록 차단한다.
            .pointerInput(key1 = Unit) { detectTapGestures {} }
            .navigationBarsPadding()
            .height(height = ScoopBottomBarDefaults.BarHeight),
        horizontalArrangement = Arrangement.spacedBy(
            space = tabSpacing,
            alignment = Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            ScoopBottomBarTab(
                item = item,
                selected = selected,
                selectedContentColor = selectedContentColor,
                unselectedContentColor = unselectedContentColor,
                onClick = { onItemClick(item.key) },
            )
        }
    }
}

@Composable
private fun <T> ScoopBottomBarTab(
    item: ScoopBottomBarItem<T>,
    selected: Boolean,
    selectedContentColor: Color,
    unselectedContentColor: Color,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) selectedContentColor else unselectedContentColor
    val iconRes = if (selected) item.selectedIconRes else item.iconRes
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = ScoopBottomBarDefaults.TabMinWidth)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(
                horizontal = ScoopSpacing.spacing12,
                vertical = ScoopSpacing.spacing8,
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
        Spacer(modifier = Modifier.height(height = ScoopBottomBarDefaults.IconLabelSpacing))
        Text(
            text = item.label,
            color = contentColor,
            style = ScoopTypography.label3,
        )
    }
}
