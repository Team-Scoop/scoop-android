package com.hachiware.scoop.feature.archive.impl.contract

/** 보관함 화면에서 발생하는 사용자 및 데이터 이벤트. */
internal sealed interface ArchiveEvent {
    data class PreviewImageLoaded(val imageResId: Int) : ArchiveEvent
}
