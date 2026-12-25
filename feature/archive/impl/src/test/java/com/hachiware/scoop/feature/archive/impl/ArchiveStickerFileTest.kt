package com.hachiware.scoop.feature.archive.impl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ArchiveStickerFileTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun bundledStickerUsesResourceWithoutCacheFile() {
        val source = stickerSource(value = "android.resource://app/123", packageName = "app")
        assertEquals(123, source?.imageResId)
        assertNull(source?.imagePath)
        assertNull(stickerSource(value = "android.resource://other/123", packageName = "app"))
    }

    @Test
    fun onlyReadableNonEmptyFilesAreAccepted() {
        val readable = folder.newFile("readable.png").apply { writeText(text = "png") }
        val empty = folder.newFile("empty.png")
        val deleted = folder.newFile("deleted.png").apply { delete() }

        assertEquals(readable.path, stickerSource(value = readable.path, packageName = "app")?.imagePath)
        assertNull(stickerSource(value = deleted.path, packageName = "app"))
        assertNull(stickerSource(value = empty.path, packageName = "app"))
    }
}
