package com.hachiware.scoop.domain.sticker.model

import java.io.Serializable

/** 사용 횟수를 셀 대상. 화면이 다시 만들어지는 동안에도 보관할 수 있게 직렬화를 지원한다. */
sealed interface Usage : Serializable {
    /** 서비스가 제공하는 서버 스티커. */
    data class CatalogSticker(val stickerId: Long) : Usage

    /** 사용자가 직접 만든 스티커. */
    data class MySticker(val stickerId: String) : Usage

    /** 템플릿을 한 번 사용하면 포함된 스티커 [stickerIds]도 종류별로 한 번씩 센다. */
    data class Template(val templateId: Long, val stickerIds: Set<Long>) : Usage
}
