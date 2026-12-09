package com.hachiware.scoop.feature.designsystem.typography

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.hachiware.scoop.core.resource.R

/** 앱 기본 글꼴이다. 디자인에서 쓰는 4가지 굵기만 정적 폰트로 번들한다. */
internal val PretendardFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.pretendard_regular, weight = FontWeight.Normal),
    Font(resId = R.font.pretendard_medium, weight = FontWeight.Medium),
    Font(resId = R.font.pretendard_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.pretendard_bold, weight = FontWeight.Bold),
)
