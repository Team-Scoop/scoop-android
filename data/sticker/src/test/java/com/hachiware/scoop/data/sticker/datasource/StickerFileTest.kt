package com.hachiware.scoop.data.sticker.datasource

import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.file.FileAlreadyExistsException

class StickerFileTest {
    @get:Rule
    val folder = TemporaryFolder()
    private val target: File get() = File(folder.root, "sticker.png")

    @Test
    fun batchDeletionReturnsOnlyFilesThatStillExist() {
        target.writeText(text = "png")
        val blocked = folder.newFolder("blocked.png")
        File(blocked, "child").createNewFile()

        val failed = deleteStickerFiles(ids = setOf("sticker", "missing", "blocked")) { id ->
            File(folder.root, "$id.png")
        }

        assertEquals(setOf(element = "blocked"), failed)
        assertTrue(!target.exists())
    }

    @Test
    fun failedCompressionRemovesPartialFile() {
        assertThrows(IOException::class.java) {
            runBlocking {
                saveStickerFile(
                    target = target,
                    compress = { output ->
                        writeImage(output = output)
                        false
                    },
                ) { error(message = "압축 실패 후 등록을 시도했다.") }
            }
        }
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

    @Test
    fun failedRegistrationRemovesPublishedFile() {
        assertThrows(IOException::class.java) {
            runBlocking {
                saveStickerFile(target = target, compress = ::writeImage) {
                    assertEquals("png", target.readText())
                    throw IOException("목록 등록 실패")
                }
            }
        }
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

    @Test
    fun cancellationDuringCompressionRemovesTempFile() = runBlocking {
        launch {
            saveStickerFile(
                target = target,
                compress = { output ->
                    cancel()
                    writeImage(output = output)
                },
            ) { error(message = "취소 후 등록을 시도했다.") }
        }.join()
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

    @Test
    fun cancellationDuringRegistrationKeepsRegisteredFile() = runBlocking {
        var registered = false
        launch {
            saveStickerFile(target = target, compress = ::writeImage) {
                cancel()
                currentCoroutineContext().ensureActive()
                registered = true
            }
        }.join()
        assertTrue(registered)
        assertEquals("png", target.readText())
        assertEquals(1, folder.root.listFiles()!!.size)
    }

    @Test
    fun duplicateIdDoesNotOverwriteOrDeleteExistingFile() {
        target.writeText(text = "original")
        assertThrows(FileAlreadyExistsException::class.java) {
            runBlocking {
                saveStickerFile(target = target, compress = ::writeImage) {}
            }
        }
        assertEquals("original", target.readText())
        assertEquals(1, folder.root.listFiles()!!.size)
    }

    private fun writeImage(output: OutputStream): Boolean {
        output.write("png".toByteArray())
        return true
    }
}
