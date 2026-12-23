package com.hachiware.scoop.feature.edit.impl.component

/**
 * 순환해서 고른 스티커가, 그때 함께 겹쳐 있던 스티커보다 먼저 터치를 받게 한다.
 * 스티커를 옮겨도 유지하고 선택이 바뀌면 끝낸다.
 */
internal class StickerTouchPriority {
    private var preferredId: Long? = null
    private var overlappedIds = emptyList<Long>()

    fun prefer(id: Long, overlappedIds: List<Long>) {
        preferredId = id
        this.overlappedIds = overlappedIds
    }

    fun onSelectionChange(selectedId: Long?) {
        if (selectedId != preferredId) preferredId = null
    }

    /** [touchedId]가 받은 터치를 대신 받을 스티커이며, 없으면 null이다. */
    fun preferredOver(touchedId: Long, selectedId: Long?): Long? =
        preferredId?.takeIf { id -> id == selectedId && id != touchedId && touchedId in overlappedIds }
}
