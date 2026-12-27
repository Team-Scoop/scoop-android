package com.hachiware.scoop.core.designsystem.color

import androidx.compose.ui.graphics.Color

/**
 * 화면에서 사용하는 Semantic 색상 토큰이다. 이름 규칙은 `칠하는 곳 + 단계 또는 상태`이다.
 * 같은 Primitive를 여러 역할이 참조해도 된다.
 */
object ScoopColors {
    // Brand
    /** 주요 버튼, 강조 요소 */
    val brandDefault: Color = PrimitiveColor.Blue400

    /** 주요 버튼 누름 상태 */
    val brandPressed: Color = PrimitiveColor.Blue500

    /** Todo - Figma Design System Semantic 미정의 색상 */
    val brandBlue300: Color = PrimitiveColor.Blue300

    /** Todo - Figma Design System Semantic 미정의 색상 */
    val brandLowTemp: Color = PrimitiveColor.Blue50

    // Text
    /** 제목, 본문 */
    val textPrimary: Color = PrimitiveColor.Gray50

    /** 보조 본문 */
    val textSecondary: Color = PrimitiveColor.Gray200

    /** 캡션, 메타 정보, 선택 안 된 칩 글자 */
    val textTertiary: Color = PrimitiveColor.Gray400

    /** 비활성 텍스트 */
    val textDisabled: Color = PrimitiveColor.Gray600

    /** 파란 배경 위 텍스트. 흰 글자는 대비가 2.3:1이라 쓰지 않는다. */
    val textOnBrand: Color = PrimitiveColor.Gray950

    /** 사진 위 텍스트 */
    val textOnPhoto: Color = PrimitiveColor.White

    /** 사진 위에 놓인 비활성 텍스트·아이콘. 배경색과 상관없이 보이도록 회색 대신 반투명 흰색을 쓴다. */
    val textDisabledOnPhoto: Color = PrimitiveColor.White.copy(alpha = 0.5f)

    /** 흰 배경 위 텍스트 */
    val textOnInverse: Color = PrimitiveColor.Gray900

    // Background
    /** 화면 배경 */
    val bgBase: Color = PrimitiveColor.Gray950

    /** 카드, 바텀시트 */
    val bgSurface: Color = PrimitiveColor.Gray900

    /** 카드 위 요소, 팝업 */
    val bgRaised: Color = PrimitiveColor.Gray850

    /** 칩, 입력창, 보조 버튼 */
    val bgFill: Color = PrimitiveColor.Gray800

    /** 어두운 화면 위 흰색 버튼 */
    val bgInverse: Color = PrimitiveColor.White

    /** 어두운 화면 위 연회색 보조 버튼 */
    val bgInverseSecondary: Color = PrimitiveColor.Gray50

    // Border
    /** 구분선, 카드 외곽선 */
    val borderDefault: Color = PrimitiveColor.Gray800

    /** 입력창 외곽선 */
    val borderStrong: Color = PrimitiveColor.Gray600

    /** 흰 배경 요소의 외곽선 */
    val borderInverse: Color = PrimitiveColor.Gray200

    // State
    /** 선택된 칩·카드 배경 */
    val stateSelected: Color = PrimitiveColor.Blue900

    /** 키보드 포커스 외곽선 2px */
    val stateFocus: Color = PrimitiveColor.Blue400

    // Accent
    // 선택된 주제 칩·라벨 배경은 `accent*`, 메모지처럼 접힌 모서리는 `accent*Fold`를 쓴다.
    val accentBlue: Color = PrimitiveColor.Blue400
    val accentBlueFold: Color = PrimitiveColor.Blue200
    val accentPurple: Color = PrimitiveColor.Purple
    val accentPurpleFold: Color = PrimitiveColor.PurpleFold
    val accentPink: Color = PrimitiveColor.Pink
    val accentPinkFold: Color = PrimitiveColor.PinkFold
    val accentOrange: Color = PrimitiveColor.Orange
    val accentOrangeFold: Color = PrimitiveColor.OrangeFold

    /** 선택 안 된 주제 칩 배경. 모든 주제가 공통으로 쓴다. */
    val accentInactive: Color = PrimitiveColor.Gray800

    // Overlay
    /** 모달 뒤 배경 */
    val overlayDim: Color = PrimitiveColor.Black60

    /** 사진 위 가벼운 딤 */
    val overlayDimLight: Color = PrimitiveColor.Black40

    /** 전체 화면 팝업 뒤 강한 딤 */
    val overlayDimStrong: Color = PrimitiveColor.Gray950.copy(alpha = 0.85f)

    /** 파란 하이라이트 배경 */
    val overlayBrand: Color = PrimitiveColor.Blue16

    /** 회색 반투명 레이어 (현재 미사용) */
    val overlayGray: Color = Color(color = 0xFF787878).copy(alpha = 0.3f)

    // Status
    /** 오류 메시지, 경고 */
    val statusError: Color = PrimitiveColor.Red400

    /** 완료, 복사됨 */
    val statusSuccess: Color = PrimitiveColor.Green400
}
