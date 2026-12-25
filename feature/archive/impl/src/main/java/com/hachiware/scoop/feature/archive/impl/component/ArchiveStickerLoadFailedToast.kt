package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.component.ScoopToast
import com.hachiware.scoop.core.designsystem.component.ScoopToastType

/** 꾸미기에 쓸 스티커를 모두 준비하지 못했음을 알리는 토스트. */
@Composable
internal fun ArchiveStickerLoadFailedToast(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { height -> height / 2 },
        exit = fadeOut() + slideOutVertically { height -> height / 2 },
    ) {
        ScoopToast(message = "일부 스티커를 불러오지 못했어요.", type = ScoopToastType.Error)
    }
}

@Preview(name = "ArchiveStickerLoadFailedToast")
@Composable
private fun ArchiveStickerLoadFailedToastPreview() {
    ArchiveStickerLoadFailedToast(visible = true)
}
