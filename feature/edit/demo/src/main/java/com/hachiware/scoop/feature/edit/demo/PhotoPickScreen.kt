package com.hachiware.scoop.feature.edit.demo

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** 데모 앱의 홈 목적지. 편집 피처에는 없는 데모 전용 키다. */
@Serializable
internal data object PhotoPickKey : NavKey

/**
 * 시스템 Photo Picker로 사진 한 장을 고르는 데모 홈 화면.
 * 권한 없이 동작하며, 선택이 끝나면 [onPhotoPicked]로 URI 문자열을 전달한다.
 */
@Composable
internal fun PhotoPickScreen(onPhotoPicked: (String) -> Unit) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { onPhotoPicked(it.toString()) } },
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = {
                photoPicker.launch(
                    input = PickVisualMediaRequest(
                        mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                    ),
                )
            },
        ) {
            Text(text = "사진 선택")
        }
    }
}
