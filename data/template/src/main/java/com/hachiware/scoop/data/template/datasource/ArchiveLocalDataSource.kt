package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.template.model.ArchivedTemplateModel
import com.hachiware.scoop.data.template.model.ArchivedTemplateStickerModel
import java.time.Instant

/** 서버 연동 전까지 번들 리소스를 보관한 템플릿 mock으로 제공하는 로컬 데이터소스. */
internal interface ArchiveLocalDataSource {
    suspend fun getArchivedTemplates(): List<ArchivedTemplateModel>
    suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel>
}

internal class DefaultArchiveLocalDataSource(
    private val packageName: String,
) : ArchiveLocalDataSource {
    // TODO: 보관한 템플릿 조회 API가 확정되면 이 mock을 원격 데이터 소스로 교체한다.
    //  보관 시각은 아직 명세에 없어 ISO 8601(UTC) 문자열로 가정한다.
    override suspend fun getArchivedTemplates(): List<ArchivedTemplateModel> = listOf(
        template(
            id = 1L,
            name = "일상 여행 소개집",
            mood = "TRAVEL",
            savedAt = "2026-12-24T09:20:00Z",
            imageResId = ResourceR.drawable.demoday_template_card,
        ),
        template(
            id = 2L,
            name = "크리스마스",
            mood = "YEAR_END",
            savedAt = "2026-12-22T14:05:00Z",
            imageResId = ResourceR.drawable.banner_christmas,
        ),
        template(
            id = 3L,
            name = "새해 복 많이 받으세요 올해도 잘 부탁해",
            mood = "YEAR_END",
            savedAt = "2026-12-20T02:30:00Z",
            imageResId = ResourceR.drawable.banner_newyear,
        ),
        template(
            id = 4L,
            name = "안녕 올해",
            mood = "MINIMAL",
            savedAt = "2026-12-15T11:45:00Z",
            imageResId = ResourceR.drawable.banner_goodbye,
        ),
        template(
            id = 5L,
            name = "연말 고양이",
            mood = "MEME",
            savedAt = "2026-12-08T07:10:00Z",
            imageResId = ResourceR.drawable.yearend_cat,
        ),
        template(
            id = 6L,
            name = "무드 보드",
            mood = "KITSCH",
            savedAt = "2026-11-28T13:00:00Z",
            imageResId = ResourceR.drawable.mood_background,
        ),
    )

    // TODO: 템플릿에 적용된 스티커 목록 조회 API(`GET /api/v1/templates/{id}`)를 연결하면 이 mock을 원격 데이터 소스로 교체한다.
    override suspend fun getArchivedTemplateStickers(templateId: Long): List<ArchivedTemplateStickerModel> =
        when (templateId) {
            1L -> listOf(
                sticker(id = 101L, name = "내돈내산", mood = "TRAVEL", imageResId = ResourceR.drawable.trip_paid_myself),
                sticker(id = 102L, name = "인생맛집", mood = "TRAVEL", imageResId = ResourceR.drawable.trip_restaurant_review),
                sticker(id = 103L, name = "사진", mood = "TRAVEL", imageResId = ResourceR.drawable.trip_photo_memories),
            )

            2L, 3L, 5L -> listOf(
                sticker(id = 104L, name = "고양이", mood = "YEAR_END", imageResId = ResourceR.drawable.holiday_santa_kitten_gift),
                sticker(id = 105L, name = "동그라미", mood = "YEAR_END", imageResId = ResourceR.drawable.holiday_cat_ornament),
            )

            4L -> listOf(
                sticker(id = 106L, name = "사과", mood = "MINIMAL", imageResId = ResourceR.drawable.minimal_1),
                sticker(id = 107L, name = "식빵", mood = "MINIMAL", imageResId = ResourceR.drawable.minimal_2),
                sticker(id = 108L, name = "별모양 쿠키", mood = "MINIMAL", imageResId = ResourceR.drawable.minimal_3),
            )

            else -> listOf(
                sticker(id = 109L, name = "하트", mood = "KITSCH", imageResId = ResourceR.drawable.kitsch_chrome_heart),
                sticker(id = 110L, name = "체리", mood = "KITSCH", imageResId = ResourceR.drawable.kitsch_chrome_cherries),
                sticker(id = 111L, name = "집게", mood = "KITSCH", imageResId = ResourceR.drawable.kitsch_chrome_clip),
            )
        }

    private fun template(
        id: Long,
        name: String,
        mood: String,
        savedAt: String,
        imageResId: Int,
    ): ArchivedTemplateModel =
        ArchivedTemplateModel(
            id = id,
            name = name,
            mood = mood,
            imageUrl = resourceUrl(imageResId = imageResId),
            savedAtMillis = Instant.parse(savedAt).toEpochMilli(),
        )

    private fun sticker(id: Long, name: String, mood: String, imageResId: Int): ArchivedTemplateStickerModel =
        ArchivedTemplateStickerModel(
            id = id,
            name = name,
            mood = mood,
            imageUrl = resourceUrl(imageResId = imageResId),
        )

    private fun resourceUrl(imageResId: Int): String = "android.resource://$packageName/$imageResId"
}
