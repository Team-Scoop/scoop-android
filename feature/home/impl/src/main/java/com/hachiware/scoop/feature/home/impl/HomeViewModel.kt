package com.hachiware.scoop.feature.home.impl

import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.feature.home.impl.contract.HomeEvent
import com.hachiware.scoop.feature.home.impl.contract.HomeReducer
import com.hachiware.scoop.feature.home.impl.contract.HomeSideEffect
import com.hachiware.scoop.feature.home.impl.contract.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** 홈 화면의 상태를 관리한다. */
@HiltViewModel
internal class HomeViewModel @Inject constructor() :
    BaseViewModel<HomeUiState, HomeEvent, HomeSideEffect>(
        initialState = HomeUiState(),
        reducer = HomeReducer(),
    )
