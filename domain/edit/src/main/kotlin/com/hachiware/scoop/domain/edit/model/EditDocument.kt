package com.hachiware.scoop.domain.edit.model

import kotlin.math.abs

/**
 * 캔버스에 놓인 스티커의 위치·크기·회전이다. 캔버스 크기가 바뀌어도 같은 자리에 보이도록 비율로 표현한다.
 *
 * @property centerX 캔버스 너비 대비 스티커 중심의 가로 위치. 0..1이 캔버스 안이고 벗어나면 캔버스 밖이다.
 * @property centerY 캔버스 높이 대비 스티커 중심의 세로 위치. 범위의 뜻은 [centerX]와 같다.
 * @property scale 캔버스 너비 대비 스티커 한 변의 길이.
 * @property rotationDegrees 시계 방향 회전 각도.
 */
data class StickerTransform(
    val centerX: Float,
    val centerY: Float,
    val scale: Float,
    val rotationDegrees: Float,
) {
    /**
     * 이동·확대·회전한 결과를 반환한다. 크기는 허용 범위 안으로 맞추고, 중심은 캔버스 밖으로도 옮길 수 있다.
     * [panX]·[panY]는 캔버스 너비·높이 대비 이동량, [zoom]은 배율, [rotationDelta]는 더할 각도다.
     */
    fun transformed(
        panX: Float,
        panY: Float,
        zoom: Float,
        rotationDelta: Float,
    ): StickerTransform = StickerTransform(
        centerX = centerX + panX,
        centerY = centerY + panY,
        scale = (scale * zoom).coerceIn(range = MinStickerScale..MaxStickerScale),
        rotationDegrees = (rotationDegrees + rotationDelta) % FullRotation,
    )

    companion object {
        const val MinStickerScale = 0.1f
        const val MaxStickerScale = 3f
        private const val FullRotation = 360f
    }
}

/** 캔버스에 놓인 스티커 한 개다. 같은 [stickerKey]를 여러 번 놓을 수 있어 [id]로 구분한다. */
data class PlacedSticker(
    val id: Long,
    val stickerKey: String,
    val transform: StickerTransform,
)

/**
 * 한 시점의 편집 결과다. [stickers]의 순서가 그리는 순서(뒤에 있을수록 위)다.
 * 영속화할 수 있도록 원시값만 담고, 모든 연산은 새 문서를 반환한다.
 */
data class EditDocument(
    val stickers: List<PlacedSticker> = emptyList(),
    val nextStickerId: Long = 0L,
) {
    /**
     * [stickerKey] 스티커를 기본 크기로 맨 위에 추가한다. 위치는 캔버스 가운데부터 오른쪽 아래로 한 칸씩 가며
     * 비어 있는 첫 자리다. 가운데에서 [MaxCascadeStep]칸을 지나면 왼쪽 위 [MaxCascadeStep]칸 자리에서 이어 간다.
     * 모든 자리가 차 있으면 스티커가 가장 적게 놓인 자리를 같은 순서로 고른다.
     */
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

    /** [id] 스티커를 조금 어긋난 위치에 같은 크기·회전으로 복제해 맨 위에 추가한다. */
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

    /** [id] 스티커의 위치·크기·회전을 [transform]으로 바꾼다. */
    fun updateTransform(id: Long, transform: StickerTransform): EditDocument = copy(
        stickers = stickers.map { sticker ->
            if (sticker.id == id) sticker.copy(transform = transform) else sticker
        },
    )

    /** [id] 스티커를 제거한다. */
    fun removeSticker(id: Long): EditDocument = copy(stickers = stickers.filterNot { sticker -> sticker.id == id })

    fun contains(id: Long): Boolean = stickers.any { sticker -> sticker.id == id }

    /** 중심이 가로·세로 모두 [position]에서 반 칸 안에 있는지 확인한다. */
    private fun StickerTransform.isCenteredAt(position: Float): Boolean =
        abs(x = centerX - position) < CascadeOffset / 2 && abs(x = centerY - position) < CascadeOffset / 2

    private fun append(stickerKey: String, transform: StickerTransform): EditDocument = copy(
        stickers = stickers + PlacedSticker(id = nextStickerId, stickerKey = stickerKey, transform = transform),
        nextStickerId = nextStickerId + 1,
    )

    companion object {
        const val DefaultStickerScale = 0.3f
        private const val CanvasCenter = 0.5f

        /** 추가·복제할 때 한 칸 어긋나는 거리다. */
        private const val CascadeOffset = 0.04f
        private const val MaxCascadeStep = 5
        private val CascadeSteps = (0..MaxCascadeStep) + (-MaxCascadeStep..-1)
    }
}

/**
 * 실행 취소·다시 실행을 위한 편집 기록이다. [present]가 현재 문서이고,
 * [past]는 오래된 것부터, [future]는 가까운 것부터 담는다.
 */
data class EditHistory(
    val past: List<EditDocument> = emptyList(),
    val present: EditDocument = EditDocument(),
    val future: List<EditDocument> = emptyList(),
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()

    /**
     * [next]를 새 현재 문서로 기록한다. 다시 실행할 기록은 버리고 지난 기록은 [MaxPastSize]개까지 남긴다.
     * 바뀐 것이 없으면 기록하지 않는다.
     */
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
