package com.hachiware.scoop.feature.edit.demo

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.api.EditKeySticker
import com.hachiware.scoop.feature.edit.api.EditStickerPosition
import kotlinx.serialization.Serializable
import com.hachiware.scoop.core.resource.R as ResourceR

@Serializable
internal data object PhotoPickKey : NavKey

private val singleDemoSticker = listOf(
    element = EditKeySticker(imageResId = ResourceR.drawable.chrome_heart),
)

private val cornerDemoStickers = listOf(
    EditKeySticker(
        imageResId = ResourceR.drawable.chrome_heart,
        position = EditStickerPosition(x = 0.2f, y = 0.15f),
    ),
    EditKeySticker(
        imageResId = ResourceR.drawable.chrome_cherries,
        position = EditStickerPosition(x = 0.8f, y = 0.15f),
    ),
    EditKeySticker(
        imageResId = ResourceR.drawable.chrome_binder_clip,
        position = EditStickerPosition(x = 0.2f, y = 0.85f),
    ),
    EditKeySticker(
        imageResId = ResourceR.drawable.minimal_1,
        position = EditStickerPosition(x = 0.8f, y = 0.85f),
    ),
)

@Composable
internal fun PhotoPickScreen(onPhotoPicked: (EditKey) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(
            space = 12.dp,
            alignment = Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PhotoPickButton(
            label = "사진 선택",
            onPhotoPicked = { imageUri -> onPhotoPicked(EditKey(imageUri = imageUri)) },
        )
        PhotoPickButton(
            label = "스티커 1개로 시작",
            onPhotoPicked = { imageUri ->
                onPhotoPicked(EditKey(imageUri = imageUri, stickers = singleDemoSticker))
            },
        )
        PhotoPickButton(
            label = "네 모서리 스티커로 시작",
            onPhotoPicked = { imageUri ->
                onPhotoPicked(EditKey(imageUri = imageUri, stickers = cornerDemoStickers))
            },
        )
    }
}

/** 버튼마다 선택 결과를 따로 받아, 어떤 버튼을 눌렀는지 상태로 기억하지 않는다. */
@Composable
private fun PhotoPickButton(
    label: String,
    onPhotoPicked: (String) -> Unit,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { onPhotoPicked(it.toString()) } },
    )

    Button(
        onClick = {
            photoPicker.launch(
                input = PickVisualMediaRequest(
                    mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
    ) {
        Text(text = label)
    }
}
