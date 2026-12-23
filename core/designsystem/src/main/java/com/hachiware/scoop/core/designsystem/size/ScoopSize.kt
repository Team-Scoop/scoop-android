package com.hachiware.scoop.core.designsystem.size

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 컨트롤 높이와 터치 영역에 쓰는 역할 토큰이다. */
object ScoopSize {
    /** 주요 버튼, 화면 하단 버튼 */
    val buttonLg: Dp = 56.dp

    /** 보조 버튼, 알약형 버튼, 원형 버튼 */
    val buttonMd: Dp = 48.dp

    /** 작은 버튼, 칩 */
    val buttonSm: Dp = 32.dp

    /** 최소 터치 영역. 보이는 크기가 작아도 확보한다. */
    val touchMin: Dp = 48.dp
}
