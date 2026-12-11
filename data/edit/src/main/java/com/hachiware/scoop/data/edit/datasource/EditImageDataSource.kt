package com.hachiware.scoop.data.edit.datasource

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/** 완성한 이미지를 기기의 미디어 저장소나 공유용 캐시에 새 파일로 기록한다. */
interface EditImageDataSource {
    /**
     * [image]를 저장하고 그 `content://` URI 문자열을 반환한다. 파일 쓰기와 미디어 저장소 반영까지 끝나야 반환하며,
     * 실패하면 만들던 파일을 지우고 예외를 던진다.
     */
    suspend fun insertImage(image: Bitmap): String

    /**
     * [image]를 갤러리에 보이지 않는 캐시 파일로 쓰고, 다른 앱에 넘길 `content://` URI 문자열을 반환한다.
     * 이전에 공유하려고 만든 파일은 지운다.
     */
    suspend fun writeShareImage(image: Bitmap): String
}

private const val JpegQuality = 90
private const val JpegMimeType = "image/jpeg"
private const val AlbumName = "Scoop"
private const val UniqueSuffixLength = 8

/** `res/xml/edit_share_paths.xml`의 경로와 같아야 한다. */
private const val ShareDirectoryName = "edit_share"

/** 매니페스트에 선언한 [EditShareFileProvider]의 authority에서 앱 ID를 뺀 부분이다. */
private const val ShareAuthoritySuffix = ".edit.share"

/** 저장은 `Pictures/Scoop`에 JPG로 한다. 파일 이름에는 기기 시각과 고유값만 쓴다. */
internal class DefaultEditImageDataSource(
    private val context: Context,
) : EditImageDataSource {
    private val contentResolver = context.contentResolver

    override suspend fun insertImage(image: Bitmap): String = withContext(context = Dispatchers.IO) {
        val uri = insertPendingImage()
        var published = false
        try {
            write(image = image, uri = uri)
            publish(uri = uri)
            published = true
        } finally {
            if (!published) contentResolver.delete(uri, null, null)
        }
        uri.toString()
    }

    override suspend fun writeShareImage(image: Bitmap): String =
        withContext(context = Dispatchers.IO) {
            val directory = File(context.cacheDir, ShareDirectoryName)
            directory.deleteRecursively()
            if (!directory.mkdirs()) throw IOException("공유할 이미지를 둘 폴더를 만들지 못했다.")

            val file = File(directory, newFileName())
            file.outputStream().use { output -> compress(image = image, output = output) }
            FileProvider.getUriForFile(context, context.packageName + ShareAuthoritySuffix, file)
                .toString()
        }

    /** 쓰기가 끝나기 전에는 다른 앱에 보이지 않는 항목을 만든다. */
    private fun insertPendingImage(): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, newFileName())
            put(MediaStore.Images.Media.MIME_TYPE, JpegMimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$AlbumName")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        return contentResolver.insert(collection, values) ?: throw IOException("미디어 저장소에 항목을 만들지 못했다.")
    }

    private fun write(image: Bitmap, uri: Uri) {
        val stream = contentResolver.openOutputStream(uri) ?: throw IOException("저장할 파일을 열지 못했다.")
        stream.use { output -> compress(image = image, output = output) }
    }

    private fun compress(image: Bitmap, output: OutputStream) {
        if (!image.compress(Bitmap.CompressFormat.JPEG, JpegQuality, output)) {
            throw IOException("이미지를 쓰지 못했다.")
        }
    }

    private fun publish(uri: Uri) {
        val values = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
        if (contentResolver.update(uri, values, null, null) == 0) {
            throw IOException("저장한 이미지를 미디어 저장소에 반영하지 못했다.")
        }
    }

    private fun newFileName(): String {
        val time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US))
        val unique = UUID.randomUUID().toString().take(n = UniqueSuffixLength)
        return "${AlbumName}_${time}_$unique.jpg"
    }
}
