package com.hachiware.scoop.core.designsystem.typography

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * 화면에서 사용하는 텍스트 스타일 토큰이다. 모든 텍스트는 이 중 하나를 사용한다.
 * 크기와 행간은 Figma의 px 값을 sp로 그대로 옮겼다. 색상은 지정하지 않고 호출부에서 정한다.
 * 표에서 이름이 겹치는 스타일은 이름 끝에 굵기를 붙인다.
 */
object ScoopTypography {
    // 자간: 14px 이상은 -2.5%, 13px 이하는 -1%
    private val letterSpacingDefault: TextUnit = (-0.025).em
    private val letterSpacingSmall: TextUnit = (-0.01).em

    private fun style(
        weight: FontWeight,
        size: TextUnit,
        lineHeight: TextUnit,
        letterSpacing: TextUnit,
    ): TextStyle = TextStyle(
        fontFamily = PretendardFontFamily,
        fontWeight = weight,
        fontSize = size,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing,
    )

    // Title
    /** 화면 대표 제목, 온보딩 */
    val title1: TextStyle = style(
        weight = FontWeight.Bold,
        size = 28.sp,
        lineHeight = 38.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 화면 제목 */
    val title2: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = letterSpacingDefault,
    )

    // Heading
    /** 섹션 제목 */
    val heading1: TextStyle = style(
        weight = FontWeight.Bold,
        size = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 시트·모달 제목 */
    val heading2: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = letterSpacingDefault,
    )

    // Headline
    /** 카드·리스트 그룹 제목 */
    val headline1: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 18.sp,
        lineHeight = 25.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 작은 섹션 제목, 강조 문구, L 버튼 */
    val headline2: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = letterSpacingDefault,
    )

    // Body
    /** 기본 본문, 안내 문구 */
    val body1Regular: TextStyle = style(
        weight = FontWeight.Normal,
        size = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 본문 강조 */
    val body1Medium: TextStyle = style(
        weight = FontWeight.Medium,
        size = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 보조 본문, 카드 설명 */
    val body2Regular: TextStyle = style(
        weight = FontWeight.Normal,
        size = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 보조 본문 강조 */
    val body2Medium: TextStyle = style(
        weight = FontWeight.Medium,
        size = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 팝업 설명, 보조 문구 */
    val body3: TextStyle = style(
        weight = FontWeight.Normal,
        size = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = letterSpacingDefault,
    )

    // Label
    /** 기본 버튼(M), 알약형 버튼 */
    val label1Medium: TextStyle = style(
        weight = FontWeight.Medium,
        size = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 주요 버튼(M) */
    val label1SemiBold: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = letterSpacingDefault,
    )

    /** 칩, 카드 이름, 툴바 라벨, S 버튼 */
    val label2Medium: TextStyle = style(
        weight = FontWeight.Medium,
        size = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = letterSpacingSmall,
    )

    /** 선택된 칩·툴, S 버튼 */
    val label2SemiBold: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = letterSpacingSmall,
    )

    /** 탭 바 이름 */
    val label3: TextStyle = style(
        weight = FontWeight.Medium,
        size = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = letterSpacingSmall,
    )

    // Caption
    /** 보조 설명, 시간·메타 */
    val caption1Regular: TextStyle = style(
        weight = FontWeight.Normal,
        size = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = letterSpacingSmall,
    )

    /** 배지, 강조 캡션 */
    val caption1Medium: TextStyle = style(
        weight = FontWeight.Medium,
        size = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = letterSpacingSmall,
    )

    /** 토스트 바로가기 버튼 */
    val caption1SemiBold: TextStyle = style(
        weight = FontWeight.SemiBold,
        size = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = letterSpacingSmall,
    )
}
