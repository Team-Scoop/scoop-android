package com.hachiware.scoop.core.common.mvi

/**
 * 현재 상태와 이벤트를 받아 다음 상태와 수행할 사이드이펙트를 계산한다.
 * 생성된 사이드이펙트는 ViewModel이 전달한다.
 * 구현은 외부 I/O를 수행하지 않는다.
 *
 * @param State 화면 상태
 * @param Event 처리할 이벤트
 * @param SideEffect 화면에 전달할 단발성 효과
 */
fun interface Reducer<State, Event, SideEffect> {
    fun reduce(currentState: State, event: Event): ReducerResult<State, SideEffect>

    /**
     * 사이드이펙트 없이 새 상태를 담은 결과를 생성한다.
     *
     * @param newState 이벤트 처리 후의 상태
     * @return 새 상태를 담은 결과
     */
    fun reducerResult(newState: State): ReducerResult<State, SideEffect> =
        ReducerResult(newState = newState)

    /**
     * 새 상태와 하나의 사이드이펙트를 담은 결과를 생성한다.
     *
     * @param newState 이벤트 처리 후의 상태
     * @param sideEffect 수행할 사이드이펙트
     * @return 새 상태와 하나의 사이드이펙트를 담은 결과
     */
    fun reducerResult(newState: State, sideEffect: SideEffect): ReducerResult<State, SideEffect> =
        ReducerResult(newState = newState, sideEffects = listOf(element = sideEffect))

    /**
     * 새 상태와 여러 사이드이펙트를 담은 결과를 생성한다.
     *
     * @param newState 이벤트 처리 후의 상태
     * @param sideEffects 수행 순서대로 정렬된 사이드이펙트 목록
     * @return 새 상태와 사이드이펙트 목록을 담은 결과
     */
    fun reducerResult(newState: State, sideEffects: List<SideEffect>): ReducerResult<State, SideEffect> =
        ReducerResult(newState = newState, sideEffects = sideEffects)
}

/** 상태만 변경할 때는 [sideEffects]를 생략한다. 효과가 여러 개면 목록 순서로 전달한다. */
data class ReducerResult<State, out SideEffect>(
    val newState: State,
    val sideEffects: List<SideEffect> = emptyList(),
)
