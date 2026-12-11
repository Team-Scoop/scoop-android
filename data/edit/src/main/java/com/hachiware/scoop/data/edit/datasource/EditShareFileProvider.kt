package com.hachiware.scoop.data.edit.datasource

import androidx.core.content.FileProvider

/** 다른 모듈이나 라이브러리의 [FileProvider] 선언과 매니페스트에서 합쳐지지 않도록 따로 둔 이름이다. */
internal class EditShareFileProvider : FileProvider()
