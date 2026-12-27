@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.sticker.remote

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
internal data class StickerResponse(
    @SerialName(value = "id")
    val id: Long,
    @SerialName(value = "name")
    val name: String,
    @SerialName(value = "firstStickerMood")
    val firstStickerMood: String,
    @SerialName(value = "secondStickerMood")
    val secondStickerMood: String,
    @SerialName(value = "stickerUrl")
    val stickerUrl: String,
)

@Serializable
internal data class StickerSaveRequest(
    @SerialName(value = "stickerId")
    val stickerId: Long,
)

@Serializable
internal data class StickerSavedResponse(
    @SerialName(value = "saved")
    val saved: Boolean,
)

/** 스티커 보관함 API. */
internal interface InventoryStickerApi {
    /** [sort]는 보관 시각 기준이며 `LATEST` 또는 `OLDEST`다. */
    @GET(value = "api/v1/inventory/stickers")
    suspend fun getStickers(
        @Query(value = "sort") sort: String,
    ): List<StickerResponse>

    @GET(value = "api/v1/inventory/stickers/{stickerId}")
    suspend fun isStickerSaved(
        @Path(value = "stickerId") stickerId: Long,
    ): StickerSavedResponse

    @POST(value = "api/v1/inventory/stickers")
    suspend fun saveSticker(
        @Body request: StickerSaveRequest,
    )

    /** [ids]는 쉼표로 구분한 스티커 id 목록이다. */
    @DELETE(value = "api/v1/inventory/stickers")
    suspend fun removeStickers(
        @Query(value = "ids", encoded = true) ids: String,
    )
}
