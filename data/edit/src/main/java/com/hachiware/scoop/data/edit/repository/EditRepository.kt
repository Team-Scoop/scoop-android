package com.hachiware.scoop.data.edit.repository

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.datasource.EditImageDataSource
import com.hachiware.scoop.data.edit.datasource.EditLocalDataSource
import com.hachiware.scoop.data.edit.model.EditModel
import com.hachiware.scoop.data.edit.model.toEditModel

/** 데이터소스의 저장 형식과 관계없이 편집 데이터 한 건을 조회하고, 편집 결과 이미지를 저장한다. */
interface EditRepository {
    suspend fun getEdit(): EditModel

    /** [image]를 새 이미지 파일로 저장하고 `content://` URI 문자열을 반환한다. 저장하지 못하면 예외를 던진다. */
    suspend fun saveImage(image: Bitmap): String

    /** [image]를 다른 앱에 넘길 임시 파일로 만들고 `content://` URI 문자열을 반환한다. 만들지 못하면 예외를 던진다. */
    suspend fun createShareImage(image: Bitmap): String
}

/** 로컬 편집 데이터를 저장소의 공통 모델로 변환하고, 이미지 저장은 이미지 데이터소스에 맡긴다. */
internal class DefaultEditRepository(
    private val localDataSource: EditLocalDataSource,
    private val imageDataSource: EditImageDataSource,
) : EditRepository {
    override suspend fun getEdit(): EditModel = localDataSource.getEdit().toEditModel()

    override suspend fun saveImage(image: Bitmap): String = imageDataSource.insertImage(image = image)

    override suspend fun createShareImage(image: Bitmap): String =
        imageDataSource.writeShareImage(image = image)
}
