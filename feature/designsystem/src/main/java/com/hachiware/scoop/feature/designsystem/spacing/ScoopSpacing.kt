package com.hachiware.scoop.feature.designsystem.spacing

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 간격 값 자체를 정의하는 Scale 토큰이다. 4의 배수만 사용한다.
 * 화면을 만들 때는 역할 토큰인 [ScoopLayout]을 먼저 사용한다.
 */
object ScoopSpacing {
    /** 아이콘과 텍스트 사이 */
    val spacing4: Dp = 4.dp

    /** 칩 사이, 버튼 아이콘과 라벨 사이 */
    val spacing8: Dp = 8.dp

    /** 같은 묶음 안 요소 사이 */
    val spacing12: Dp = 12.dp

    /** 카드 안쪽 여백 */
    val spacing16: Dp = 16.dp

    /** 화면 좌우 여백 */
    val spacing20: Dp = 20.dp

    /** 섹션 사이, 시트 안쪽 여백 */
    val spacing24: Dp = 24.dp

    /** 큰 묶음 사이 */
    val spacing32: Dp = 32.dp

    /** 화면 하단 여유 공간 */
    val spacing40: Dp = 40.dp
}
