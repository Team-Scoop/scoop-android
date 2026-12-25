package com.hachiware.scoop.feature.archive.impl

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ArchiveStickerFileTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun missingAndEmptyFilesAreDropped() {
        val readable = folder.newFile("readable.png").apply { writeText(text = "png") }
        val empty = folder.newFile("empty.png")
        val deleted = folder.newFile("deleted.png").apply { delete() }

        assertEquals(
            listOf(element = readable.path),
            listOf(deleted.path, readable.path, empty.path).readableFilePaths(),
        )
    }
}
