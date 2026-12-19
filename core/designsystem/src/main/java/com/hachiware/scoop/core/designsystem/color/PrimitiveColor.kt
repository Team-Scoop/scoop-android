package com.hachiware.scoop.core.designsystem.color

import androidx.compose.ui.graphics.Color

/**
 * 색상 값 자체를 정의하는 Primitive 토큰이다. 이름 규칙은 `색 이름 + 단계`이다.
 * 화면에서 직접 참조하지 않고 [ScoopColors]의 Semantic 토큰으로만 사용한다.
 */
internal object PrimitiveColor {
    // Blue (400이 Primary)
    val Blue50 = Color(color = 0xFFF1F8FF)
    val Blue100 = Color(color = 0xFFE1EFFF)
    val Blue200 = Color(color = 0xFFCAE3FF)
    val Blue300 = Color(color = 0xFF98C8FF)
    val Blue400 = Color(color = 0xFF65AEFF)
    val Blue500 = Color(color = 0xFF288DFF)
    val Blue600 = Color(color = 0xFF1570D1)
    val Blue700 = Color(color = 0xFF1157A4)
    val Blue800 = Color(color = 0xFF0C3F78)
    val Blue900 = Color(color = 0xFF07294F)
    val Blue950 = Color(color = 0xFF031833)

    // Gray (Primary 색조를 옅게 섞은 틴티드 그레이)
    val Gray50 = Color(color = 0xFFF5F7F9)
    val Gray100 = Color(color = 0xFFE9EBEE)
    val Gray200 = Color(color = 0xFFD5D8DB)
    val Gray300 = Color(color = 0xFFBBBEC2)
    val Gray400 = Color(color = 0xFF9B9FA3)
    val Gray500 = Color(color = 0xFF7D8185)
    val Gray600 = Color(color = 0xFF606468)
    val Gray700 = Color(color = 0xFF484B4E)
    val Gray800 = Color(color = 0xFF303336)
    val Gray850 = Color(color = 0xFF222427)
    val Gray900 = Color(color = 0xFF191B1D)
    val Gray950 = Color(color = 0xFF090A0C)

    // Accent (주제 보조색. 파랑은 Blue400·Blue200을 사용한다)
    val Purple = Color(color = 0xFFB98FF4)
    val PurpleFold = Color(color = 0xFFDBC1FF)
    val Pink = Color(color = 0xFFE98BB7)
    val PinkFold = Color(color = 0xFFFFDCEC)
    val Orange = Color(color = 0xFFF89443)
    val OrangeFold = Color(color = 0xFFFFE8D6)

    // Base
    val White = Color(color = 0xFFFFFFFF)
    val Black = Color(color = 0xFF000000)

    // Alpha
    val Black40 = Black.copy(alpha = 0.4f)
    val Black60 = Black.copy(alpha = 0.6f)
    val Blue16 = Blue400.copy(alpha = 0.16f)

    // Status
    val Red400 = Color(color = 0xFFFF8A82)
    val Green400 = Color(color = 0xFF54B36C)
}
