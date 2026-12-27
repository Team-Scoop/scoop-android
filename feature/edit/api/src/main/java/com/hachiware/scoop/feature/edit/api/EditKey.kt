package com.hachiware.scoop.feature.edit.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 키는 백 스택에 직렬화되어 저장되므로 식별자와 가벼운 값만 담는다.
 *
 * TODO: Photo Picker URI는 접근 권한이 임시라 프로세스 복원 뒤에 읽지 못할 수 있다.
 *  저장·공유 단계에서 앱 캐시로 복사한 경로를 전달하는 방식으로 바꾼다.
 *
 * @property stickers 진입할 때 미리 올려 둘 스티커. 뒤에 있는 스티커가 위에 그려진다.
 */
@Serializable
data class EditKey(
    val imageUri: String,
    val stickers: List<EditKeySticker> = emptyList(),
) : NavKey

/**
 * [imageResId], [imagePath], [imageUrl] 중 하나만 지정한다.
 *
 * @property imageResId 앱에 담긴 스티커 리소스.
 * @property imagePath 기기에 저장한 스티커 이미지 파일의 절대 경로.
 * @property imageUrl 서버에서 전달받은 스티커 이미지 URL.
 * @property position 스티커를 놓을 위치. 지정하지 않으면 중앙에 놓고, 중앙이 겹치면 조금씩 비껴 놓는다.
 */
@Serializable
data class EditKeySticker(
    val imageResId: Int? = null,
    val position: EditStickerPosition? = null,
    val imagePath: String? = null,
    val imageUrl: String? = null,
) {
    init {
        val specifiedCount = listOfNotNull(imageResId, imagePath, imageUrl).size
        require(value = specifiedCount == 1) {
            "스티커는 리소스, 파일, URL 중 하나만 지정해야 한다."
        }
    }
}

/**
 * 스티커 중심의 위치. 편집 캔버스의 왼쪽 위가 (0, 0), 오른쪽 아래가 (1, 1)인 비율 좌표다.
 */
@Serializable
data class EditStickerPosition(
    val x: Float,
    val y: Float,
)
