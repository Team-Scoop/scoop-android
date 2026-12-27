package com.hachiware.scoop.data.sticker.remote

import retrofit2.http.GET

internal interface StickerApi {
    @GET(value = "api/v1/stickers")
    suspend fun getStickers(): List<StickerResponse>
}
