package com.hachiware.scoop.core.ui.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.common.mvi.Reducer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * [sendEvent]로 받은 이벤트를 순서대로 처리하고 새 상태를 [uiState]에 반영한다.
 * 화면의 단발성 효과는 한 곳에서 [sideEffect]를 수집해 처리한다.
 */
abstract class BaseViewModel<State, Event, SideEffect>(
    initialState: State,
    reducer: Reducer<State, Event, SideEffect>,
) : ViewModel() {
    private val events = Channel<Event>(capacity = Channel.BUFFERED)
    private val effects = Channel<SideEffect>(capacity = Channel.BUFFERED)
    private val state = MutableStateFlow(value = initialState)

    val uiState: StateFlow<State> = state.asStateFlow()
    val sideEffect: Flow<SideEffect> = effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            for (event in events) {
                val result = reducer.reduce(currentState = state.value, event = event)
                state.value = result.newState
                for (effect in result.sideEffects) effects.send(element = effect)
            }
        }
    }

    fun sendEvent(event: Event) {
        viewModelScope.launch { events.send(element = event) }
    }
}
