package com.hachiware.scoop.data.edit.repository

import android.graphics.Bitmap
import com.hachiware.scoop.data.edit.datasource.EditImageDataSource
import com.hachiware.scoop.data.edit.datasource.EditLocalDataSource
import com.hachiware.scoop.data.edit.model.EditModel
import com.hachiware.scoop.data.edit.model.toEditModel

interface EditRepository {
    suspend fun getEdit(): EditModel

    suspend fun saveImage(image: Bitmap): String

    suspend fun createShareImage(image: Bitmap): String
}

internal class DefaultEditRepository(
    private val localDataSource: EditLocalDataSource,
    private val imageDataSource: EditImageDataSource,
) : EditRepository {
    override suspend fun getEdit(): EditModel = localDataSource.getEdit().toEditModel()

    override suspend fun saveImage(image: Bitmap): String = imageDataSource.insertImage(image = image)

    override suspend fun createShareImage(image: Bitmap): String =
        imageDataSource.writeShareImage(image = image)
}
