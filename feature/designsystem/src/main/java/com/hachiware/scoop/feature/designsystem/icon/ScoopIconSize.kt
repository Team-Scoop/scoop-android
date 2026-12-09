package com.hachiware.scoop.feature.designsystem.icon

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 아이콘 권장 크기 토큰이다. 아이콘 리소스(`ic_*`)는 `:core:resource`에 있다.
 * Normal 아이콘은 `ic_xxx`(기본)와 `ic_xxx_fill`(활성), 굵은 선은 `ic_xxx_thick`이고 색은 tint로 지정한다.
 * Color 아이콘(`ic_color_*`)은 고정 색상이라 tint를 적용하지 않는다.
 */
object ScoopIconSize {
    val size16: Dp = 16.dp
    val size20: Dp = 20.dp
    val size24: Dp = 24.dp
    val size28: Dp = 28.dp
    val size30: Dp = 30.dp
}
