package com.hachiware.scoop.data.sticker.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

private const val DirectoryName = "my_stickers"
private const val MaxStickerSide = 1024
private const val IdSeparator = ","

/** 저장한 순서를 최근 것부터 [IdSeparator]로 이어 담는다. */
private val StickerIdsKey = stringPreferencesKey(name = "my_sticker_ids")

interface MyStickerLocalDataSource {
    /** 최근에 저장한 것이 앞에 온다. */
    val stickers: Flow<List<MyStickerEntity>>

    suspend fun insert(id: String, image: Bitmap)
}

data class MyStickerEntity(
    val id: String,
    val imagePath: String,
    val width: Int,
    val height: Int,
)

/** 이미지는 앱 전용 저장소의 PNG 파일로, 목록은 Preferences DataStore에 둔다. */
internal class DefaultMyStickerLocalDataSource(
    private val context: Context,
    private val dataStore: DataStore<Preferences>,
) : MyStickerLocalDataSource {
    private val directory: File get() = File(context.filesDir, DirectoryName)

    override val stickers: Flow<List<MyStickerEntity>> = dataStore.data
        .map { preferences -> preferences.stickerIds() }
        .distinctUntilChanged()
        .map { ids -> ids.mapNotNull { id -> readEntity(id = id) } }
        .flowOn(context = Dispatchers.IO)

    override suspend fun insert(id: String, image: Bitmap) {
        withContext(context = Dispatchers.IO) {
            write(id = id, image = image.limitedTo(side = MaxStickerSide))
            // 파일을 다 쓴 뒤에 목록에 올려, 쓰다 만 이미지가 보이지 않게 한다.
            dataStore.edit { preferences ->
                val ids = listOf(element = id) + (preferences.stickerIds() - id)
                preferences[StickerIdsKey] = ids.joinToString(separator = IdSeparator)
            }
        }
    }

    private fun write(id: String, image: Bitmap) {
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("스티커를 둘 폴더를 만들지 못했다.")
        file(id = id).outputStream().use { output ->
            if (!image.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                throw IOException("스티커 이미지를 쓰지 못했다.")
            }
        }
    }

    private fun readEntity(id: String): MyStickerEntity? {
        val path = file(id = id).absolutePath
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        return MyStickerEntity(
            id = id,
            imagePath = path,
            width = options.outWidth,
            height = options.outHeight,
        )
    }

    private fun file(id: String): File = File(directory, "$id.png")

    private fun Preferences.stickerIds(): List<String> =
        this[StickerIdsKey]?.split(IdSeparator)?.filter { it.isNotEmpty() }.orEmpty()

    private fun Bitmap.limitedTo(side: Int): Bitmap {
        val ratio = side.toFloat() / max(a = width, b = height)
        if (ratio >= 1f) return this
        return scale(
            width = (width * ratio).roundToInt().coerceAtLeast(minimumValue = 1),
            height = (height * ratio).roundToInt().coerceAtLeast(minimumValue = 1),
        )
    }
}
