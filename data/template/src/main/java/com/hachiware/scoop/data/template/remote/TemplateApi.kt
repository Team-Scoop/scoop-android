@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.template.remote

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
internal data class TemplateResponse(
    @SerialName(value = "id")
    val id: Long,
    @SerialName(value = "name")
    val name: String,
    @SerialName(value = "templateMood")
    val templateMood: String,
    @SerialName(value = "templateUrl")
    val templateUrl: String,
)

@Serializable
internal data class MoodTemplatesResponse(
    @SerialName(value = "templateMood")
    val templateMood: String,
    @SerialName(value = "templates")
    val templates: List<TemplateResponse>,
)

@Serializable
internal data class TemplateStickerResponse(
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

/** 템플릿 캔버스에 놓인 스티커 하나. [id]는 스티커가 아니라 배치의 id다. */
@Serializable
internal data class TemplateStickerLocationResponse(
    @SerialName(value = "id")
    val id: Long,
    @SerialName(value = "stickerUrl")
    val stickerUrl: String,
    @SerialName(value = "stickerSize")
    val stickerSize: Double,
    @SerialName(value = "locationX")
    val locationX: Double,
    @SerialName(value = "locationY")
    val locationY: Double,
    @SerialName(value = "locationRotate")
    val locationRotate: Double,
)

internal interface TemplateApi {
    @GET(value = "api/v1/templates")
    suspend fun getRecommendedTemplates(
        @Query(value = "size") size: Int,
    ): List<TemplateResponse>

    @GET(value = "api/v1/templates/moods")
    suspend fun getTemplatesByMoods(
        @Query(value = "moods", encoded = true) moods: String,
    ): List<MoodTemplatesResponse>

    @GET(value = "api/v1/templates/{id}")
    suspend fun getTemplateStickers(
        @Path(value = "id") id: Long,
    ): List<TemplateStickerResponse>

    @GET(value = "api/v1/templates/{id}/locations")
    suspend fun getTemplateStickerLocations(
        @Path(value = "id") id: Long,
    ): List<TemplateStickerLocationResponse>
}
