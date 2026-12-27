package com.hachiware.scoop.feature.mypage.impl.main

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.auth.usecase.LogoutUseCase
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageEvent
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageReducer
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageSideEffect
import com.hachiware.scoop.feature.mypage.impl.main.contract.MyPageUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class MyPageViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
) : BaseViewModel<MyPageUiState, MyPageEvent, MyPageSideEffect>(
    initialState = MyPageUiState(),
    reducer = MyPageReducer(),
) {
    fun logout() {
        viewModelScope.launch {
            try {
                logoutUseCase()
                sendEvent(event = MyPageEvent.LogoutSucceeded)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                sendEvent(event = MyPageEvent.LogoutFailed)
            }
        }
    }
}
