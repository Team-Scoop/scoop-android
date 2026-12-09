package com.hachiware.scoop.feature.designsystem.spacing

import androidx.compose.ui.unit.Dp

/** 화면 구조에 쓰는 역할 토큰이다. 값은 [ScoopSpacing]을 참조한다. */
object ScoopLayout {
    /** 화면 좌우 여백. 가로 스크롤 목록도 이 위치에서 시작한다. */
    val screenPadding: Dp = ScoopSpacing.spacing20

    /** 같은 묶음 안 카드·요소 사이 (가로, 세로 모두) */
    val cardGap: Dp = ScoopSpacing.spacing12

    /** 새로운 묶음이 시작될 때 (섹션 제목 위) */
    val sectionGap: Dp = ScoopSpacing.spacing24

    /** 카드, 리스트 아이템 안쪽 여백 */
    val cardPadding: Dp = ScoopSpacing.spacing16

    /** 바텀시트, 모달 안쪽 여백 */
    val sheetPadding: Dp = ScoopSpacing.spacing24
}
