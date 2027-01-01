package com.hachiware.scoop.feature.archive.demo

import android.app.Application
import android.content.Context
import androidx.core.net.toUri
import dagger.hilt.android.HiltAndroidApp
import java.io.InputStream
import java.net.URL
import java.net.URLConnection
import java.net.URLStreamHandler

@HiltAndroidApp
class ArchiveDemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 편집 화면은 서버 이미지를 URL로 읽는다. 이미지를 대신하는 앱 리소스 주소도 같은 방법으로 읽게 한다.
        URL.setURLStreamHandlerFactory { protocol ->
            if (protocol == "android.resource") ResourceUrlStreamHandler(context = this) else null
        }
    }
}

private class ResourceUrlStreamHandler(private val context: Context) : URLStreamHandler() {
    override fun openConnection(url: URL): URLConnection = object : URLConnection(url) {
        override fun connect() = Unit

        override fun getInputStream(): InputStream =
            requireNotNull(value = context.contentResolver.openInputStream(url.toString().toUri()))
    }
}
