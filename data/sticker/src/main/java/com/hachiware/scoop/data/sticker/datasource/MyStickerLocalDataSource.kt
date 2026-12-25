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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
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

    /** 목록과 이미지 파일을 함께 지운다. 되돌릴 수 없다. */
    suspend fun delete(ids: Set<String>)
}

data class MyStickerEntity(
    val id: String,
    val imagePath: String,
    val width: Int,
    val height: Int,
    val savedAtMillis: Long,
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
            val sticker = image.limitedTo(side = MaxStickerSide)
            saveStickerFile(
                target = file(id = id),
                compress = { output -> sticker.compress(Bitmap.CompressFormat.PNG, 100, output) },
            ) {
                dataStore.edit { preferences ->
                    val ids = listOf(element = id) + (preferences.stickerIds() - id)
                    preferences[StickerIdsKey] = ids.joinToString(separator = IdSeparator)
                }
            }
        }
    }

    override suspend fun delete(ids: Set<String>) {
        // 화면을 벗어나 취소되어도 목록에서 빠진 파일이 남지 않도록 끝까지 마무리한다.
        withContext(context = NonCancellable + Dispatchers.IO) {
            dataStore.edit { preferences ->
                val remainingIds = preferences.stickerIds() - ids
                preferences[StickerIdsKey] = remainingIds.joinToString(separator = IdSeparator)
            }
            ids.forEach { id -> file(id = id).delete() }
        }
    }

    private fun readEntity(id: String): MyStickerEntity? {
        val file = file(id = id)
        val path = file.absolutePath
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        return MyStickerEntity(
            id = id,
            imagePath = path,
            width = options.outWidth,
            height = options.outHeight,
            // 파일은 저장할 때 한 번만 쓰므로 수정 시각이 곧 저장한 시각이다.
            savedAtMillis = file.lastModified(),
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
