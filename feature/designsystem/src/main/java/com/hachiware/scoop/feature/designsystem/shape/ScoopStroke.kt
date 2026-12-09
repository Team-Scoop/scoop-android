package com.hachiware.scoop.feature.designsystem.shape

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 선 두께 토큰이다. 선 색은 `ScoopColors.border*` 토큰을 사용한다. */
object ScoopStroke {
    /** 기본 선 */
    val stroke1: Dp = 1.dp

    /** 강조 선 */
    val stroke2: Dp = 2.dp

    /** 구분선, 카드 외곽선 */
    val divider: Dp = stroke1

    /** 선택·포커스 외곽선 */
    val selection: Dp = stroke2
}
