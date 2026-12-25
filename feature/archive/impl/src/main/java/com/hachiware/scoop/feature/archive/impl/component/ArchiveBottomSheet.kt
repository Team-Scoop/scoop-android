package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.shape.ScoopShapes

private val DragHandleWidth = 40.dp
private val DragHandleHeight = 4.dp

/** 보관함의 바텀시트 공통 틀. 바깥 터치, 아래로 끌기, 뒤로가기로 [onDismissRequest]를 호출한다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArchiveBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            // 내용이 짧으므로 중간 높이 없이 다 펼치거나 닫는다.
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        shape = ScoopShapes.sheet,
        containerColor = ScoopColors.bgSurface,
        scrimColor = ScoopColors.overlayDim,
        dragHandle = { ArchiveDragHandle() },
        // 시트는 별도 창이라 시스템 바 아이콘 색을 따로 정한다. 어두운 화면에 맞춰 흰색으로 유지한다.
        properties = ModalBottomSheetProperties(
            isAppearanceLightStatusBars = false,
            isAppearanceLightNavigationBars = false,
        ),
        content = content,
    )
}

/**
 * [ArchiveBottomSheet]의 모양을 창 없이 그리는 프리뷰 전용 틀.
 * `ModalBottomSheet`는 별도 창에 숨겨진 상태로 시작해 프리뷰에 보이지 않는다.
 */
@Composable
internal fun ArchiveBottomSheetPreviewFrame(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ScoopColors.bgSurface, shape = ScoopShapes.sheet),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ArchiveDragHandle()
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchiveDragHandle() {
    BottomSheetDefaults.DragHandle(
        width = DragHandleWidth,
        height = DragHandleHeight,
        color = ScoopColors.textTertiary,
    )
}
