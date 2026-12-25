package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopToast
import com.hachiware.scoop.core.designsystem.component.ScoopToastAction
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing

/** 삭제를 알리고 되돌릴 수 있게 하는 토스트. 바텀 바나 삭제 버튼에 가리지 않는 높이에 뜬다. */
@Composable
internal fun ArchiveDeletedToast(
    visible: Boolean,
    onUndoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { height -> height / 2 },
        exit = fadeOut() + slideOutVertically { height -> height / 2 },
    ) {
        ScoopToast(
            message = "보관함에서 삭제했어요",
            modifier = Modifier
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(bottom = ScoopBottomBarDefaults.ReservedBottomSpace + ScoopSpacing.spacing16)
                // 토스트를 누른 터치가 뒤의 목록으로 넘어가지 않게 막는다.
                .pointerInput(key1 = Unit) { detectTapGestures {} },
            action = ScoopToastAction(text = "실행 취소", onClick = onUndoClick),
        )
    }
}

@Preview(name = "ArchiveDeletedToast")
@Composable
private fun ArchiveDeletedToastPreview() {
    ArchiveDeletedToast(visible = true, onUndoClick = {})
}
