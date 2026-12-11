package com.hachiware.scoop.domain.template.model

import com.hachiware.scoop.data.template.model.TemplateCategoryModel
import com.hachiware.scoop.data.template.model.TemplateStickerModel

/** 템플릿 내 개별 스티커 도메인 모델. */
data class TemplateSticker(
    val name: String,
    val imageResId: Int,
)

/** 템플릿 키워드와 해당 템플릿의 스티커 목록. */
data class TemplateCategory(
    val keyword: String,
    val stickers: List<TemplateSticker>,
)

internal fun TemplateStickerModel.toTemplateSticker(): TemplateSticker = TemplateSticker(
    name = name,
    imageResId = imageResId,
)

internal fun TemplateCategoryModel.toTemplateCategory(): TemplateCategory = TemplateCategory(
    keyword = keyword,
    stickers = stickers.map { sticker -> sticker.toTemplateSticker() },
)
