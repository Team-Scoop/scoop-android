package com.hachiware.scoop.core.common.mvi

/** 현재 상태와 이벤트로 다음 상태와 단발성 효과를 계산한다. 구현은 외부 I/O를 수행하지 않는다. */
fun interface Reducer<State, Event, SideEffect> {
    fun reduce(currentState: State, event: Event): ReducerResult<State, SideEffect>
}

/** 상태만 변경할 때는 [sideEffects]를 생략한다. 효과가 여러 개면 목록 순서로 전달한다. */
data class ReducerResult<State, out SideEffect>(
    val newState: State,
    val sideEffects: List<SideEffect> = emptyList(),
)
