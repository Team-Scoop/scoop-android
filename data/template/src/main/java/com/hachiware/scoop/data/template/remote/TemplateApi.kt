@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.template.remote

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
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

internal interface TemplateApi {
    @GET(value = "api/v1/templates")
    suspend fun getRecommendedTemplates(
        @Query(value = "size") size: Int,
    ): List<TemplateResponse>

    @GET(value = "api/v1/templates/moods")
    suspend fun getTemplatesByMoods(
        @Query(value = "moods", encoded = true) moods: String,
    ): List<MoodTemplatesResponse>
}
