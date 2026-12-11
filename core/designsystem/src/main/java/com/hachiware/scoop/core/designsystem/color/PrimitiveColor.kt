package com.hachiware.scoop.core.designsystem.color

import androidx.compose.ui.graphics.Color

/**
 * 색상 값 자체를 정의하는 Primitive 토큰이다. 이름 규칙은 `색 이름 + 단계`이다.
 * 화면에서 직접 참조하지 않고 [ScoopColors]의 Semantic 토큰으로만 사용한다.
 */
internal object PrimitiveColor {
    // Yellow (200이 Primary)
    val Yellow50 = Color(color = 0xFFFEFCE0)
    val Yellow100 = Color(color = 0xFFFEF8BF)
    val Yellow200 = Color(color = 0xFFFFF59A)
    val Yellow300 = Color(color = 0xFFF1E171)
    val Yellow400 = Color(color = 0xFFE4CB3D)
    val Yellow500 = Color(color = 0xFFCEB004)
    val Yellow600 = Color(color = 0xFFAD8F0E)
    val Yellow700 = Color(color = 0xFF896E17)
    val Yellow800 = Color(color = 0xFF654F17)
    val Yellow900 = Color(color = 0xFF463512)
    val Yellow950 = Color(color = 0xFF2B200B)

    // Gray
    val Gray50 = Color(color = 0xFFF5F5F5)
    val Gray100 = Color(color = 0xFFE8E8E8)
    val Gray200 = Color(color = 0xFFD1D1D1)
    val Gray300 = Color(color = 0xFFB4B4B4)
    val Gray400 = Color(color = 0xFF989898)
    val Gray500 = Color(color = 0xFF7D7D7D)
    val Gray600 = Color(color = 0xFF606060)
    val Gray700 = Color(color = 0xFF454545)
    val Gray800 = Color(color = 0xFF2E2E2E)
    val Gray850 = Color(color = 0xFF232323)
    val Gray900 = Color(color = 0xFF191919)
    val Gray950 = Color(color = 0xFF111111)

    // Warm Gray
    val WarmGray850 = Color(color = 0xFF242421)

    // Base
    val White = Color(color = 0xFFFFFFFF)
    val Black = Color(color = 0xFF000000)

    // Alpha
    val Black40 = Black.copy(alpha = 0.4f)
    val Black60 = Black.copy(alpha = 0.6f)
    val Yellow16 = Yellow200.copy(alpha = 0.16f)

    // Status
    val Red400 = Color(color = 0xFFFF8A82)
    val Green400 = Color(color = 0xFF61CB7C)
}
