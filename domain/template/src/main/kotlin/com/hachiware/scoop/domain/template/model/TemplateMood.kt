package com.hachiware.scoop.domain.template.model

/**
 * 템플릿 조회 및 화면 표출에 사용하는 고정 무드 카테고리.
 *
 * @property label 화면에 표출하는 무드 이름.
 * @property apiValue 서버 API 통신에 사용하는 무드 식별 문자열.
 */
enum class TemplateMood(
    val label: String,
    val apiValue: String,
) {
    HUMOR(
        label = "유머",
        apiValue = "HUMOR",
    ),
    YEAR_END(
        label = "연말",
        apiValue = "YEAR_END",
    ),
    TRAVEL(
        label = "여행",
        apiValue = "TRAVEL",
    ),
    MINIMAL(
        label = "미니멀",
        apiValue = "MINIMAL",
    ),
    MEME(
        label = "밈",
        apiValue = "MEME",
    ),
    KITSCH(
        label = "키치",
        apiValue = "KITSCH",
    ),
    ;

    companion object {
        /** 서버에서 내려온 [apiValue]와 일치하는 [TemplateMood]를 찾는다. */
        fun fromApiValue(apiValue: String): TemplateMood? =
            entries.firstOrNull { mood -> mood.apiValue == apiValue }
    }
}
