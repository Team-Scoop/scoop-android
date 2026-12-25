package com.hachiware.scoop.data.sticker.datasource

import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.data.sticker.model.SavedStickerModel
import java.time.Instant

/** 서버 연동 전까지 번들 리소스를 보관한 스티커 mock으로 제공하는 로컬 데이터소스. */
internal interface SavedStickerLocalDataSource {
    suspend fun getSavedStickers(): List<SavedStickerModel>
}

internal class DefaultSavedStickerLocalDataSource(
    private val packageName: String,
) : SavedStickerLocalDataSource {
    // TODO: 보관한 스티커 조회 API가 확정되면 이 mock을 원격 데이터 소스로 교체한다.
    //  보관 시각은 아직 명세에 없어 ISO 8601(UTC) 문자열로 가정한다.
    override suspend fun getSavedStickers(): List<SavedStickerModel> = listOf(
        sticker(
            id = 1L,
            name = "크롬 하트",
            mood = "KITSCH",
            savedAt = "2026-12-24T12:40:00Z",
            imageResId = ResourceR.drawable.kitsch_chrome_heart,
        ),
        sticker(
            id = 2L,
            name = "산타 고양이",
            mood = "YEAR_END",
            savedAt = "2026-12-23T03:15:00Z",
            imageResId = ResourceR.drawable.christmas_santa_cat,
        ),
        sticker(
            id = 3L,
            name = "근육 개구리",
            mood = "MEME",
            savedAt = "2026-12-21T09:05:00Z",
            imageResId = ResourceR.drawable.meme_muscular_frog,
        ),
        sticker(
            id = 4L,
            name = "포메라니안",
            mood = "HUMOR",
            savedAt = "2026-12-18T13:30:00Z",
            imageResId = ResourceR.drawable.dog_pomeranian,
        ),
        sticker(
            id = 5L,
            name = "픽셀 공룡",
            mood = "KITSCH",
            savedAt = "2026-12-14T01:20:00Z",
            imageResId = ResourceR.drawable.minecraft_pixel_dino,
        ),
        sticker(
            id = 6L,
            name = "여행 말풍선",
            mood = "TRAVEL",
            savedAt = "2026-12-09T10:55:00Z",
            imageResId = ResourceR.drawable.trip_departure_bubble,
        ),
        sticker(
            id = 7L,
            name = "곰 캐릭터",
            mood = "MINIMAL",
            savedAt = "2026-12-03T06:10:00Z",
            imageResId = ResourceR.drawable.everyday_bear_character,
        ),
        sticker(
            id = 8L,
            name = "해골 x100",
            mood = "HUMOR",
            savedAt = "2026-11-25T14:45:00Z",
            imageResId = ResourceR.drawable.humor_skull_x100,
        ),
        sticker(
            id = 9L,
            name = "체리",
            mood = "KITSCH",
            savedAt = "2026-11-14T02:00:00Z",
            imageResId = ResourceR.drawable.kitsch_chrome_cherries,
        ),
    )

    private fun sticker(
        id: Long,
        name: String,
        mood: String,
        savedAt: String,
        imageResId: Int,
    ): SavedStickerModel =
        SavedStickerModel(
            id = id,
            name = name,
            mood = mood,
            imageUrl = "android.resource://$packageName/$imageResId",
            savedAtMillis = Instant.parse(savedAt).toEpochMilli(),
        )
}
