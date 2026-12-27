package com.hachiware.scoop.feature.mypage.impl.withdraw

import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.auth.usecase.WithdrawUseCase
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawEvent
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawReducer
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawSideEffect
import com.hachiware.scoop.feature.mypage.impl.withdraw.contract.WithdrawUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class WithdrawViewModel @Inject constructor(
    private val withdrawUseCase: WithdrawUseCase,
) : BaseViewModel<WithdrawUiState, WithdrawEvent, WithdrawSideEffect>(
    initialState = WithdrawUiState(),
    reducer = WithdrawReducer(),
) {
    fun withdraw() {
        viewModelScope.launch {
            try {
                withdrawUseCase()
                sendEvent(event = WithdrawEvent.WithdrawSucceeded)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                sendEvent(event = WithdrawEvent.WithdrawFailed)
            }
        }
    }
}
