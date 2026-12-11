package com.hachiware.scoop.feature.archive.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.template.usecase.GetArchivePreviewImageUseCase
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveReducer
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 보관함 화면의 상태를 관리한다. */
@HiltViewModel
internal class ArchiveViewModel @Inject constructor(
    private val getArchivePreviewImageUseCase: GetArchivePreviewImageUseCase,
) : BaseViewModel<ArchiveUiState, ArchiveEvent, ArchiveSideEffect>(
    initialState = ArchiveUiState(),
    reducer = ArchiveReducer(),
) {
    init {
        loadPreviewImage()
    }

    private fun loadPreviewImage() {
        viewModelScope.launch {
            val imageResId = getArchivePreviewImageUseCase()
            sendEvent(event = ArchiveEvent.PreviewImageLoaded(imageResId = imageResId))
        }
    }
}
