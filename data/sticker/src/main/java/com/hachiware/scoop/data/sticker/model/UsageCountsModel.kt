package com.hachiware.scoop.data.sticker.model

/**
 * 이 기기에서 스티커와 템플릿을 사용한 횟수. 사용한 적이 없는 ID는 담지 않는다.
 *
 * 카탈로그 스티커와 내 스티커는 ID 체계가 달라 따로 센다.
 *
 * @property catalogStickers 카탈로그 스티커 ID별 횟수. 보관하지 않은 스티커도 세고, 템플릿에 포함되어 사용된 횟수도 더한다.
 * @property myStickers 사용자가 직접 만든 스티커 ID별 횟수.
 * @property templates 템플릿 ID별 횟수.
 */
data class UsageCountsModel(
    val catalogStickers: Map<Long, Int> = emptyMap(),
    val myStickers: Map<String, Int> = emptyMap(),
    val templates: Map<Long, Int> = emptyMap(),
)
