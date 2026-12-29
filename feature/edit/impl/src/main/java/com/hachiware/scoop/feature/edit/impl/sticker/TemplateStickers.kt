package com.hachiware.scoop.feature.edit.impl.sticker

import com.hachiware.scoop.domain.edit.model.ExportSize
import com.hachiware.scoop.domain.edit.model.StickerPlacement
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.template.model.TemplateStickerPlacement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * 크기가 원본 픽셀에 대한 배율이라 이미지를 읽어야 캔버스에서의 크기를 알 수 있다.
 * 일부만 놓인 템플릿이 되지 않도록 하나라도 읽지 못하면 [IOException]을 던진다.
 */
internal suspend fun List<TemplateStickerPlacement>.toStickerPlacements(): List<StickerPlacement> =
    withContext(context = Dispatchers.IO) {
        map { placement ->
            val bitmap = loadRemoteSticker(url = placement.imageUrl)
                ?: throw IOException("템플릿 스티커 이미지를 읽지 못했다.")
            StickerPlacement(
                stickerKey = urlStickerKey(url = placement.imageUrl),
                transform = placement.toStickerTransform(
                    imageWidth = bitmap.width,
                    imageHeight = bitmap.height,
                ),
            )
        }
    }

/** 원본 픽셀은 저장하는 결과물([ExportSize.Story])의 픽셀로 본다. 편집 화면의 배율은 이미지의 긴 변을 기준으로 한다. */
internal fun TemplateStickerPlacement.toStickerTransform(
    imageWidth: Int,
    imageHeight: Int,
): StickerTransform = StickerTransform(
    centerX = centerX,
    centerY = centerY,
    scale = size * maxOf(a = imageWidth, b = imageHeight) / ExportSize.Story.width,
    rotationDegrees = rotationDegrees,
)
