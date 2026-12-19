package com.hachiware.scoop.feature.intake.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.intake.impl.contract.IntakeEvent
import com.hachiware.scoop.feature.intake.impl.contract.IntakeReducer
import com.hachiware.scoop.feature.intake.impl.contract.IntakeSideEffect
import com.hachiware.scoop.feature.intake.impl.contract.IntakeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** 내 스티커 가져오기 화면의 상태를 관리한다. */
@HiltViewModel
internal class IntakeViewModel @Inject constructor() :
    BaseViewModel<IntakeUiState, IntakeEvent, IntakeSideEffect>(
        initialState = IntakeUiState,
        reducer = IntakeReducer(),
    )
