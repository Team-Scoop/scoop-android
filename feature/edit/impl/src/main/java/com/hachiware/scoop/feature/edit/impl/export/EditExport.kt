package com.hachiware.scoop.feature.edit.impl.export

import com.hachiware.scoop.domain.edit.model.PlacedSticker
import com.hachiware.scoop.domain.edit.model.StickerTransform

/** 저장하거나 공유할 결과물을 그리는 데 필요한 편집 내용이다. */
internal data class EditExport(
    val imageUri: String,
    val photoTransform: StickerTransform,
    val stickers: List<PlacedSticker>,
    /** 사진이 덮지 않는 곳을 채운다. 아직 읽지 못했으면 null이며, 결과물을 그릴 때 다시 읽는다. */
    val background: PhotoGradient?,
)
