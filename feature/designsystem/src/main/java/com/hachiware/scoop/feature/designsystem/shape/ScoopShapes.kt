package com.hachiware.scoop.feature.designsystem.shape

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape

/**
 * 컴포넌트에 쓰는 Shape 역할 토큰이다. 값은 [ScoopRadius]를 참조한다.
 * 요소 안에 요소를 넣을 때 안쪽 모서리는 `바깥 모서리 - 안쪽 여백`으로 줄인다.
 */
object ScoopShapes {
    /** 카드, 이미지 썸네일 */
    val card: Shape = RoundedCornerShape(size = ScoopRadius.radius16)

    /** 사각형 버튼 */
    val button: Shape = RoundedCornerShape(size = ScoopRadius.radius12)

    /** 사각형 태그, 배지 */
    val chip: Shape = RoundedCornerShape(size = ScoopRadius.radius8)

    /** 바텀시트 위쪽 모서리 */
    val sheet: Shape = RoundedCornerShape(
        topStart = ScoopRadius.radius24,
        topEnd = ScoopRadius.radius24,
    )

    /** 알약형 버튼, 칩, 원형 버튼 */
    val full: Shape = RoundedCornerShape(size = ScoopRadius.radiusPill)
}
