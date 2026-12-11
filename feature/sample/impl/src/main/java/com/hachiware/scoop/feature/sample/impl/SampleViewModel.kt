package com.hachiware.scoop.feature.sample.impl

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.sample.usecase.GetSampleUseCase
import com.hachiware.scoop.feature.sample.api.SampleKey
import com.hachiware.scoop.feature.sample.impl.contract.SampleEvent
import com.hachiware.scoop.feature.sample.impl.contract.SampleReducer
import com.hachiware.scoop.feature.sample.impl.contract.SampleSideEffect
import com.hachiware.scoop.feature.sample.impl.contract.SampleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.launch

/** 첫 구독 시 샘플 조회를 한 번 요청하고 조회 결과를 이벤트로 전달한다. */
@HiltViewModel(assistedFactory = SampleViewModel.Factory::class)
internal class SampleViewModel @AssistedInject constructor(
    @Assisted key: SampleKey,
    private val getSampleUseCase: GetSampleUseCase,
) : BaseViewModel<SampleUiState, SampleEvent, SampleSideEffect>(
    initialState = SampleUiState(destinationId = key.sampleId),
    reducer = SampleReducer(),
) {

    private var hasRequestedSample = false

    @AssistedFactory
    interface Factory {
        fun create(key: SampleKey): SampleViewModel
    }

    override fun initialize() {
        if (hasRequestedSample) return

        hasRequestedSample = true
        sendEvent(event = SampleEvent.RequestSample)
    }

    fun loadSample() {
        viewModelScope.launch {
            val sample = getSampleUseCase()
            sendEvent(event = SampleEvent.SampleLoaded(id = sample.id))
        }
    }
}
