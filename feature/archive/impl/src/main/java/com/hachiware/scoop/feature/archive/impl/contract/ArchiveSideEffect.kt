package com.hachiware.scoop.feature.archive.impl.contract

import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder

/** 보관함 화면의 단발성 부수 효과. */
internal sealed interface ArchiveSideEffect {
    /** 새 스티커를 만들 사진을 고르게 한다. */
    data object LaunchStickerPhotoPicker : ArchiveSideEffect

    /** [tab]의 정렬 기준을 기기에 저장한다. */
    data class SaveSortOrder(val tab: ArchiveTab, val sortOrder: ArchiveSortOrder) : ArchiveSideEffect

    /** [deletion]의 실행 취소 시간을 잰다. */
    data class ScheduleRemoval(val deletion: ArchiveDeletion) : ArchiveSideEffect

    /** 더는 실행 취소할 수 없는 [deletion]의 항목을 보관함에서 뺀다. */
    data class RemoveFromArchive(val deletion: ArchiveDeletion) : ArchiveSideEffect

    /** 나만의 스티커 [keys]를 기기에서 영구 삭제한다. */
    data class DeleteMyStickers(val keys: Set<String>) : ArchiveSideEffect

    /** 복사했다는 안내를 잠시 뒤에 내린다. */
    data object ScheduleCopiedToastExpiry : ArchiveSideEffect

    /** 스티커를 준비하지 못했다는 안내를 잠시 뒤에 내린다. */
    data object ScheduleStickerFailureExpiry : ArchiveSideEffect
}
