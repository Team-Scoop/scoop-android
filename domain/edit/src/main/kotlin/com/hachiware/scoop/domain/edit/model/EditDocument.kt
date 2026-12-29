package com.hachiware.scoop.domain.edit.model

import kotlin.math.abs

/**
 * 캔버스 크기가 바뀌어도 같은 자리에 보이도록 비율로 표현한다.
 * [centerX]·[centerY]는 캔버스 너비·높이 대비 중심 위치, [scale]은 캔버스 너비 대비 한 변의 길이다.
 */
data class StickerTransform(
    val centerX: Float,
    val centerY: Float,
    val scale: Float,
    val rotationDegrees: Float,
) {
    /** 템플릿 스티커처럼 이미 [scaleRange]를 벗어난 크기는 갑자기 바뀌지 않도록 지금 크기까지 허용한다. */
    fun transformed(
        panX: Float,
        panY: Float,
        zoom: Float,
        rotationDelta: Float,
        scaleRange: ClosedFloatingPointRange<Float> = MinStickerScale..MaxStickerScale,
    ): StickerTransform = StickerTransform(
        centerX = centerX + panX,
        centerY = centerY + panY,
        scale = (scale * zoom).coerceIn(
            minimumValue = minOf(a = scaleRange.start, b = scale),
            maximumValue = maxOf(a = scaleRange.endInclusive, b = scale),
        ),
        rotationDegrees = (rotationDegrees + rotationDelta) % FullRotation,
    )

    companion object {
        const val MinStickerScale = 0.1f
        const val MaxStickerScale = 3f
        private const val FullRotation = 360f
    }
}

/** 같은 [stickerKey]를 여러 번 놓을 수 있어 [id]로 구분한다. */
data class PlacedSticker(
    val id: Long,
    val stickerKey: String,
    val transform: StickerTransform,
)

/** 아직 놓지 않아 [PlacedSticker.id]가 없는 스티커. */
data class StickerPlacement(
    val stickerKey: String,
    val transform: StickerTransform,
)

/**
 * [stickers]의 순서가 그리는 순서다. 영속화할 수 있도록 원시값만 담는다.
 * 사진은 항상 맨 아래에 있고, [photoTransform]의 배율은 사진 전체가 캔버스에 맞게 들어가는 크기를 1로 한다.
 */
data class EditDocument(
    val stickers: List<PlacedSticker> = emptyList(),
    val nextStickerId: Long = 0L,
    val photoTransform: StickerTransform = InitialPhotoTransform,
) {
    fun addSticker(stickerKey: String): EditDocument {
        val center = CascadeSteps
            .map { step -> CanvasCenter + step * CascadeOffset }
            .minBy { candidate -> stickers.count { sticker -> sticker.transform.isCenteredAt(position = candidate) } }
        return append(
            stickerKey = stickerKey,
            transform = StickerTransform(
                centerX = center,
                centerY = center,
                scale = DefaultStickerScale,
                rotationDegrees = 0f,
            ),
        )
    }

    fun addStickerAt(stickerKey: String, centerX: Float, centerY: Float): EditDocument = append(
        stickerKey = stickerKey,
        transform = StickerTransform(
            centerX = centerX,
            centerY = centerY,
            scale = DefaultStickerScale,
            rotationDegrees = 0f,
        ),
    )

    /** 놓여 있던 스티커를 모두 치우고 [placements]를 순서대로 놓는다. 사진은 그대로 둔다. */
    fun replaceStickers(placements: List<StickerPlacement>): EditDocument =
        placements.fold(initial = copy(stickers = emptyList())) { document, placement ->
            document.append(stickerKey = placement.stickerKey, transform = placement.transform)
        }

    fun duplicateSticker(id: Long): EditDocument {
        val source = stickers.firstOrNull { sticker -> sticker.id == id } ?: return this
        return append(
            stickerKey = source.stickerKey,
            transform = source.transform.copy(
                centerX = source.transform.centerX + CascadeOffset,
                centerY = source.transform.centerY + CascadeOffset,
            ),
        )
    }

    fun updateTransform(id: Long, transform: StickerTransform): EditDocument = copy(
        stickers = stickers.map { sticker ->
            if (sticker.id == id) sticker.copy(transform = transform) else sticker
        },
    )

    fun bringToFront(id: Long): EditDocument {
        val (target, others) = stickers.partition { sticker -> sticker.id == id }
        return copy(stickers = others + target)
    }

    fun removeSticker(id: Long): EditDocument = copy(stickers = stickers.filterNot { sticker -> sticker.id == id })

    fun contains(id: Long): Boolean = stickers.any { sticker -> sticker.id == id }

    private fun StickerTransform.isCenteredAt(position: Float): Boolean =
        abs(x = centerX - position) < CascadeOffset / 2 && abs(x = centerY - position) < CascadeOffset / 2

    private fun append(stickerKey: String, transform: StickerTransform): EditDocument = copy(
        stickers = stickers + PlacedSticker(id = nextStickerId, stickerKey = stickerKey, transform = transform),
        nextStickerId = nextStickerId + 1,
    )

    companion object {
        const val DefaultStickerScale = 0.3f
        private const val CanvasCenter = 0.5f

        /** 스티커가 처음 크기에서 줄고 커질 수 있는 정도와 같다. */
        val PhotoScaleRange = StickerTransform.MinStickerScale / DefaultStickerScale..
            StickerTransform.MaxStickerScale / DefaultStickerScale
        private val InitialPhotoTransform = StickerTransform(
            centerX = CanvasCenter,
            centerY = CanvasCenter,
            scale = 1f,
            rotationDegrees = 0f,
        )

        private const val CascadeOffset = 0.04f
        private const val MaxCascadeStep = 5
        private val CascadeSteps = (0..MaxCascadeStep) + (-MaxCascadeStep..-1)
    }
}

data class EditHistory(
    val past: List<EditDocument> = emptyList(),
    val present: EditDocument = EditDocument(),
    val future: List<EditDocument> = emptyList(),
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()

    fun commit(next: EditDocument): EditHistory {
        if (next == present) return this
        return EditHistory(
            past = (past + present).takeLast(n = MaxPastSize),
            present = next,
            future = emptyList(),
        )
    }

    fun undo(): EditHistory {
        if (!canUndo) return this
        return EditHistory(past = past.dropLast(n = 1), present = past.last(), future = listOf(present) + future)
    }

    fun redo(): EditHistory {
        if (!canRedo) return this
        return EditHistory(past = past + present, present = future.first(), future = future.drop(n = 1))
    }

    companion object {
        const val MaxPastSize = 50
    }
}
