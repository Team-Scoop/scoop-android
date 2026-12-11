package com.hachiware.scoop.data.template.datasource

import com.hachiware.scoop.core.resource.R as ResourceR

/** 서버 연동 전까지 보관함 탭에서 사용할 이미지 리소스를 제공하는 로컬 데이터소스. */
internal interface ArchiveLocalDataSource {
    suspend fun getArchivePreviewImage(): Int
}

internal class DefaultArchiveLocalDataSource : ArchiveLocalDataSource {
    // TODO(resource-owner): core/resource에 yearned_cat.png 추가 후 ResourceR.drawable.yearned_cat으로 교체한다.
    override suspend fun getArchivePreviewImage(): Int = ResourceR.drawable.yearend_cat
}
