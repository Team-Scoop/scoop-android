package com.hachiware.scoop.data.sticker.repository

import android.graphics.Bitmap
import com.hachiware.scoop.data.sticker.datasource.MyStickerLocalDataSource
import com.hachiware.scoop.data.sticker.model.MyStickerModel
import com.hachiware.scoop.data.sticker.model.toMyStickerModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MyStickerRepository {
    /** 최근에 저장한 것이 앞에 온다. */
    val stickers: Flow<List<MyStickerModel>>

    suspend fun save(id: String, image: Bitmap)

    /** 영구 삭제하고 지우지 못한 ID를 반환한다. */
    suspend fun delete(ids: Set<String>): Set<String>
}

// TODO: 스티커 API 모듈이 준비되면 원격 데이터 소스를 주입해 저장은 업로드로, 목록과 삭제는 서버 요청으로 바꾼다.
//  지금은 기기에만 저장하므로 앱을 지우면 함께 사라진다.
internal class DefaultMyStickerRepository(
    private val localDataSource: MyStickerLocalDataSource,
) : MyStickerRepository {
    override val stickers: Flow<List<MyStickerModel>> = localDataSource.stickers
        .map { entities -> entities.map { entity -> entity.toMyStickerModel() } }

    override suspend fun save(id: String, image: Bitmap) {
        localDataSource.insert(id = id, image = image)
    }

    override suspend fun delete(ids: Set<String>): Set<String> =
        localDataSource.delete(ids = ids)
}
