package com.hachiware.scoop.core.designsystem.shape

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 모서리 둥글기 값 자체를 정의하는 Radius 토큰이다.
 * 컴포넌트에는 역할 토큰인 [ScoopShapes]를 사용한다.
 */
object ScoopRadius {
    val radius8: Dp = 8.dp
    val radius12: Dp = 12.dp
    val radius16: Dp = 16.dp
    val radius20: Dp = 20.dp
    val radius24: Dp = 24.dp
    val radius32: Dp = 32.dp
    val radius40: Dp = 40.dp
    val radius48: Dp = 48.dp

    /** 높이와 상관없이 양 끝이 완전히 둥근 알약 모양 */
    val radiusPill: Dp = 999.dp
}
