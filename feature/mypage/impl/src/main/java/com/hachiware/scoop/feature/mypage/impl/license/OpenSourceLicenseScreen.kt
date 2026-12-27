package com.hachiware.scoop.feature.mypage.impl.license

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.feature.mypage.impl.component.MyPageMenuRow
import com.hachiware.scoop.feature.mypage.impl.component.MyPageTopBar
import com.hachiware.scoop.feature.mypage.impl.component.openDocument

private const val LicenseUrl = "https://depromeet.notion.site/44345b4338b380d7bac7e7407ae0bc9d?source=copy_link"
private const val ApacheLicense = "Apache License 2.0"

private data class LicenseNotice(val name: String, val license: String = ApacheLicense)

// :app의 releaseRuntimeClasspath 기준. 같은 프로젝트와 라이선스를 사용하는 모듈은 묶어서 표시한다.
private val notices = listOf(
    LicenseNotice(name = "Pretendard", license = "SIL Open Font License 1.1"),
    LicenseNotice(name = "AndroidX · Jetpack Compose · Material 3"),
    LicenseNotice(name = "AndroidX Navigation 3 · Lifecycle · Paging"),
    LicenseNotice(name = "AndroidX DataStore · Room · SQLite · WorkManager"),
    LicenseNotice(name = "Kotlin · Coroutines · Serialization · AtomicFU"),
    LicenseNotice(name = "Compose Multiplatform · JetBrains AndroidX"),
    LicenseNotice(name = "Dagger · Hilt · AndroidX Hilt"),
    LicenseNotice(name = "Retrofit · Kotlin Serialization Converters"),
    LicenseNotice(name = "OkHttp · Logging Interceptor · Okio"),
    LicenseNotice(name = "Coil"),
    LicenseNotice(name = "Lottie Android · Lottie Compose"),
    LicenseNotice(name = "Kakao SDK for Android"),
    LicenseNotice(name = "MediaPipe Tasks · LiteRT"),
    LicenseNotice(name = "Material Components for Android · Accompanist"),
    LicenseNotice(name = "Android Data Transport · Firebase Encoders"),
    LicenseNotice(name = "Guava · FailureAccess · Flogger"),
    LicenseNotice(name = "Javax Inject · Jakarta Inject"),
    LicenseNotice(name = "JetBrains Annotations · JSpecify · JSR 305"),
    LicenseNotice(name = "Error Prone Annotations · J2ObjC Annotations"),
    LicenseNotice(name = "Protobuf Java Lite · DataStore External Protobuf", license = "BSD 3-Clause"),
    LicenseNotice(name = "Checker Compat Qual", license = "MIT License / GPL 2.0 with Classpath Exception"),
    LicenseNotice(name = "Google Play services", license = "Android Software Development Kit License"),
    LicenseNotice(name = "Play AI Delivery · Asset Delivery · Core Common", license = "Play Core SDK Terms of Service"),
)

@Composable
internal fun OpenSourceLicenseScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        containerColor = ScoopColors.bgBase,
        topBar = { MyPageTopBar(title = "오픈소스 라이선스", onBackClick = onBackClick) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding),
            contentPadding = PaddingValues(
                horizontal = ScoopLayout.screenPadding,
                vertical = ScoopSpacing.spacing20,
            ),
        ) {
            items(items = notices, key = { notice -> notice.name }) { notice ->
                Column(
                    modifier = Modifier.padding(vertical = ScoopSpacing.spacing12),
                    verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8),
                ) {
                    Text(text = notice.name, style = ScoopTypography.headline1, color = ScoopColors.textPrimary)
                    Text(
                        text = notice.license,
                        style = ScoopTypography.body2Regular,
                        lineHeight = 24.sp,
                        color = ScoopColors.textSecondary,
                    )
                }
            }
            item {
                MyPageMenuRow(label = "라이선스 원문 보기") {
                    openDocument(context = context, url = LicenseUrl)
                }
            }
        }
    }
}
