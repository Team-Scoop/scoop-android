package com.hachiware.scoop.feature.edit.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.edit.usecase.GetEditUseCase
import com.hachiware.scoop.feature.edit.impl.contract.EditEvent
import com.hachiware.scoop.feature.edit.impl.contract.EditReducer
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** 처음 한 번 조회를 요청하고 결과를 이벤트로 되돌려 보낸다. */
@HiltViewModel
internal class EditViewModel @Inject constructor(
    private val getEditUseCase: GetEditUseCase,
) : BaseViewModel<EditUiState, EditEvent, EditSideEffect>(
    initialState = EditUiState(),
    reducer = EditReducer(),
) {
    init {
        sendEvent(event = EditEvent.RequestEdit)
    }

    fun loadEdit() {
        viewModelScope.launch {
            val edit = getEditUseCase()
            sendEvent(event = EditEvent.EditLoaded(title = edit.title))
        }
    }

    fun onTitleChanged(title: String) {
        sendEvent(event = EditEvent.TitleChanged(title = title))
    }
}
