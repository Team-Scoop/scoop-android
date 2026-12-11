package com.hachiware.scoop.core.designsystem.color

import androidx.compose.ui.graphics.Color

/**
 * 화면에서 사용하는 Semantic 색상 토큰이다. 이름 규칙은 `칠하는 곳 + 단계 또는 상태`이다.
 * 같은 Primitive를 여러 역할이 참조해도 된다.
 */
object ScoopColors {
    // Brand
    /** 주요 버튼, 강조 요소 */
    val brandDefault: Color = PrimitiveColor.Yellow200

    /** 주요 버튼 누름 상태 */
    val brandPressed: Color = PrimitiveColor.Yellow400

    /** Todo - Figma Design System 내 설명 추가 필요 */
    val brandLowTemp: Color = PrimitiveColor.Yellow50

    // Text
    /** 제목, 본문 */
    val textPrimary: Color = PrimitiveColor.Gray50

    /** 보조 본문 */
    val textSecondary: Color = PrimitiveColor.Gray200

    /** 캡션, 메타 정보 */
    val textTertiary: Color = PrimitiveColor.Gray400

    /** 비활성 텍스트 */
    val textDisabled: Color = PrimitiveColor.Gray600

    /** 노란 배경 위 텍스트 */
    val textOnBrand: Color = PrimitiveColor.Gray950

    /** 사진 위 텍스트 */
    val textOnPhoto: Color = PrimitiveColor.White

    /** 흰 배경 위 텍스트 */
    val textOnInverse: Color = PrimitiveColor.Gray900

    // Background
    /** 화면 배경 */
    val bgBase: Color = PrimitiveColor.Gray950

    /** 카드, 바텀시트 */
    val bgSurface: Color = PrimitiveColor.WarmGray850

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
    val stateSelected: Color = PrimitiveColor.Yellow900

    /** 키보드 포커스 외곽선 2px */
    val stateFocus: Color = PrimitiveColor.Yellow400

    // Overlay
    /** 모달 뒤 배경 */
    val overlayDim: Color = PrimitiveColor.Black60

    /** 사진 위 가벼운 딤 */
    val overlayDimLight: Color = PrimitiveColor.Black40

    /** 노란 하이라이트 배경 */
    val overlayBrand: Color = PrimitiveColor.Yellow16

    // Status
    /** 오류 메시지, 경고 */
    val statusError: Color = PrimitiveColor.Red400

    /** 완료, 성공 */
    val statusSuccess: Color = PrimitiveColor.Green400
}
