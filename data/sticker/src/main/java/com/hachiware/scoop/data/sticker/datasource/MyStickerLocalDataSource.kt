package com.hachiware.scoop.data.sticker.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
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

    /** 목록과 이미지 파일을 함께 지운다. 지우지 못한 ID를 반환한다. */
    suspend fun delete(ids: Set<String>): Set<String>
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

    override suspend fun delete(ids: Set<String>): Set<String> =
        withContext(context = NonCancellable + Dispatchers.IO) {
            var failedIds: Set<String>? = null
            try {
                dataStore.edit { preferences ->
                    val storedIds = preferences.stickerIds()
                    val targets = ids.intersect(other = storedIds)
                    val failed = deleteStickerFiles(ids = targets, file = ::file)
                    failedIds = failed
                    val remainingIds = storedIds - (targets - failed)
                    preferences[StickerIdsKey] = remainingIds.joinToString(separator = IdSeparator)
                }
            } catch (exception: IOException) {
                // 파일을 지운 뒤 목록 저장만 실패했다면 사라진 스티커를 화면에 복구하지 않는다.
                if (failedIds == null) throw exception
                Log.w("MyStickerLocalDataSource", "삭제 후 스티커 목록을 저장하지 못했다.", exception)
            }
            failedIds.orEmpty()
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
