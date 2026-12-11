package com.hachiware.scoop.core.ui.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.common.mvi.Reducer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * [sendEvent]로 받은 이벤트를 순서대로 처리하고 [reducer]가 계산한 상태를 [uiState]에 반영한다.
 * [uiState]는 같은 ViewModel에서 구독을 다시 시작해도 마지막 상태를 유지한다.
 *
 * @param State 화면에 표시할 상태
 * @param Event 상태 전이를 요청하는 이벤트
 * @param SideEffect 화면에서 한 번 처리할 효과
 * @param initialState 첫 이벤트를 처리하기 전의 화면 상태
 * @param reducer 현재 상태와 이벤트로 다음 상태와 사이드이펙트를 계산하는 리듀서
 * @param stateInMode 화면 구독 여부에 따라 이벤트 수집을 시작하거나 중단하는 방식
 */
abstract class BaseViewModel<State, Event, SideEffect>(
    initialState: State,
    private val reducer: Reducer<State, Event, SideEffect>,
    stateInMode: StateInMode = StateInMode.WHILE_SUBSCRIBED,
) : ViewModel() {
    private val _event = Channel<Event>(capacity = Channel.BUFFERED)
    private val _sideEffect = Channel<SideEffect>(capacity = Channel.BUFFERED)
    val sideEffect: Flow<SideEffect> = _sideEffect.receiveAsFlow()

    val uiState: StateFlow<State> = _event
        .receiveAsFlow()
        .onStart { initialize() }
        .map(transform = ::reduceState)
        .optionalStateIn(
            scope = viewModelScope,
            initialValue = initialState,
            mode = stateInMode,
        )

    fun sendEvent(event: Event) {
        viewModelScope.launch {
            _event.send(element = event)
        }
    }

    /**
     * 이벤트 수집을 시작할 때 호출한다. [StateInMode.WHILE_SUBSCRIBED]에서는 수집을 재시작할 때마다,
     * [StateInMode.LAZILY]에서는 첫 구독 시 한 번 호출한다.
     */
    protected open fun initialize() {}

    private fun reduceState(event: Event): State {
        val (newState, sideEffects) = reducer.reduce(currentState = uiState.value, event = event)
        sideEffects.forEach(action = ::sendSideEffect)
        return newState
    }

    protected fun sendSideEffect(effect: SideEffect) {
        viewModelScope.launch {
            _sideEffect.send(element = effect)
        }
    }
}

private fun <T> Flow<T>.optionalStateIn(
    scope: CoroutineScope,
    initialValue: T,
    mode: StateInMode,
): StateFlow<T> {
    val started = when (mode) {
        StateInMode.WHILE_SUBSCRIBED -> SharingStarted.WhileSubscribed()
        StateInMode.LAZILY -> SharingStarted.Lazily
    }

    return stateIn(scope = scope, started = started, initialValue = initialValue)
}
