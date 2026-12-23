package com.hachiware.scoop.feature.edit.impl.contract

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditReducerOverflowTest {
    private val reducer = EditReducer()

    private fun EditUiState.after(event: EditEvent): EditUiState =
        reducer.reduce(currentState = this, event = event).newState

    @Test
    fun `벗어난 채 끌기를 마치면 경고가 뜨고 시간이 지나면 닫힌다`() {
        val warned = EditUiState().after(event = EditEvent.StickerOverflowed)

        assertTrue(warned.isOverflowWarningVisible)
        assertFalse(warned.after(event = EditEvent.OverflowWarningDismissed).isOverflowWarningVisible)
    }

    @Test
    fun `스티커를 지우거나 되돌리거나 공유로 넘어가면 경고를 닫는다`() {
        val warned = EditUiState(isOverflowWarningVisible = true)

        listOf(
            EditEvent.StickerDeleted(id = 0L),
            EditEvent.UndoClicked,
            EditEvent.RedoClicked,
            EditEvent.NextClicked,
        ).forEach { event ->
            assertFalse("$event", warned.after(event = event).isOverflowWarningVisible)
        }
    }

    @Test
    fun `경고가 떠 있을 때 스티커를 다시 잡아도 유지한다`() {
        val warned = EditUiState(isOverflowWarningVisible = true)

        assertTrue(warned.after(event = EditEvent.StickerGestureStarted(id = 0L)).isOverflowWarningVisible)
    }

    @Test
    fun `한 번 띄운 뒤에는 다시 벗어나도 띄우지 않는다`() {
        val dismissed = EditUiState()
            .after(event = EditEvent.StickerOverflowed)
            .after(event = EditEvent.OverflowWarningDismissed)

        assertFalse(dismissed.after(event = EditEvent.StickerOverflowed).isOverflowWarningVisible)
    }

    @Test
    fun `편집 단계가 아니면 경고를 띄우지 않는다`() {
        val state = EditUiState(mode = EditMode.Sharing).after(event = EditEvent.StickerOverflowed)

        assertFalse(state.isOverflowWarningVisible)
        assertFalse(state.hasShownOverflowWarning)
    }
}
