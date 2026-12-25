package com.hachiware.scoop.data.sticker.datasource

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files

/** 이미 사라진 파일은 삭제된 것으로 보고, 지우지 못한 ID만 반환한다. */
internal fun deleteStickerFiles(ids: Set<String>, file: (String) -> File): Set<String> =
    ids.filterTo(destination = mutableSetOf()) { id ->
        try {
            Files.deleteIfExists(file(id).toPath())
            false
        } catch (_: IOException) {
            true
        }
    }

/** PNG를 완성한 뒤에만 목록에 등록하고, 실패하면 이번에 쓴 파일만 지운다. */
internal suspend fun saveStickerFile(
    target: File,
    compress: (OutputStream) -> Boolean,
    register: suspend () -> Unit,
) {
    val directory = requireNotNull(value = target.parentFile)
    Files.createDirectories(directory.toPath())
    val temp = File.createTempFile("sticker-", ".tmp", directory)
    var uncommitted: File? = temp
    try {
        if (!temp.outputStream().use(block = compress)) {
            throw IOException("스티커 이미지를 쓰지 못했다.")
        }
        currentCoroutineContext().ensureActive()
        // 등록 직후 취소되어 목록에 있는 파일을 지우지 않도록 이동과 등록을 함께 마무리한다.
        withContext(context = NonCancellable) {
            Files.move(temp.toPath(), target.toPath())
            uncommitted = target
            register()
            uncommitted = null
        }
    } finally {
        uncommitted?.let { Files.deleteIfExists(it.toPath()) }
    }
}
