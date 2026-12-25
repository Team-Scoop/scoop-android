package com.hachiware.scoop.feature.archive.impl.contract

/** 보관함 화면의 단발성 부수 효과. */
internal sealed interface ArchiveSideEffect {
    /** 새 스티커를 만들 사진을 고르게 한다. */
    data object LaunchStickerPhotoPicker : ArchiveSideEffect
}
