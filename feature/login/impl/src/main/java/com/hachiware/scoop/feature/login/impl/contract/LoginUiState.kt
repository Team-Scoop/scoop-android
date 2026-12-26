package com.hachiware.scoop.feature.login.impl.contract

import androidx.compose.runtime.Immutable

@Immutable
internal data class LoginUiState(
    val isLoading: Boolean = false,
)
