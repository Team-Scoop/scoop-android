@file:OptIn(InternalSerializationApi::class)

package com.hachiware.scoop.data.template.remote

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
internal data class TemplateSaveRequest(
    @SerialName(value = "templateId")
    val templateId: Long,
)

@Serializable
internal data class TemplateSavedResponse(
    @SerialName(value = "saved")
    val saved: Boolean,
)

/** 템플릿 보관함 API. */
internal interface InventoryTemplateApi {
    /** [sort]는 보관 시각 기준이며 `LATEST` 또는 `OLDEST`다. */
    @GET(value = "api/v1/inventory/templates")
    suspend fun getTemplates(
        @Query(value = "sort") sort: String,
    ): List<TemplateResponse>

    @GET(value = "api/v1/inventory/templates/{templateId}")
    suspend fun isTemplateSaved(
        @Path(value = "templateId") templateId: Long,
    ): TemplateSavedResponse

    @POST(value = "api/v1/inventory/templates")
    suspend fun saveTemplate(
        @Body request: TemplateSaveRequest,
    )

    /** [ids]는 쉼표로 구분한 템플릿 id 목록이다. */
    @DELETE(value = "api/v1/inventory/templates")
    suspend fun removeTemplates(
        @Query(value = "ids", encoded = true) ids: String,
    )
}
