package com.hachiware.scoop.data.sticker.repository

import com.hachiware.scoop.data.sticker.remote.InventoryStickerApi
import com.hachiware.scoop.data.sticker.remote.StickerResponse
import com.hachiware.scoop.data.sticker.remote.StickerSaveRequest
import com.hachiware.scoop.data.sticker.remote.StickerSavedResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedStickerRepositoryTest {
    private val api = FakeInventoryStickerApi()
    private val repository = DefaultSavedStickerRepository(inventoryStickerApi = api)

    @Test
    fun sortDirectionIsRequestedFromServer() = runBlocking {
        repository.getSavedStickers(oldestFirst = false)
        repository.getSavedStickers(oldestFirst = true)

        assertEquals(listOf("LATEST", "OLDEST"), api.requestedSorts)
    }

    @Test
    fun removedIdsAreSentTogetherAndEmptyRequestIsSkipped() = runBlocking {
        repository.removeSavedStickers(ids = setOf(1L, 3L, 7L))
        repository.removeSavedStickers(ids = emptySet())

        assertEquals(listOf(element = "1,3,7"), api.removedIds)
    }

    private class FakeInventoryStickerApi : InventoryStickerApi {
        val requestedSorts = mutableListOf<String>()
        val removedIds = mutableListOf<String>()

        override suspend fun getStickers(sort: String): List<StickerResponse> {
            requestedSorts += sort
            return emptyList()
        }

        override suspend fun isStickerSaved(stickerId: Long) = StickerSavedResponse(saved = false)

        override suspend fun saveSticker(request: StickerSaveRequest) = Unit

        override suspend fun removeStickers(ids: String) {
            removedIds += ids
        }
    }
}
