@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.sticker.remote

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET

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

internal interface StickerApi {
    @GET(value = "api/v1/stickers")
    suspend fun getStickers(): List<StickerResponse>
}
