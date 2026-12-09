package com.hachiware.scoop.feature.edit.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState

/** 편집 화면의 본문을 표시한다. */
@Composable
internal fun EditScreen(uiState: EditUiState) {
    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(paddingValues = innerPadding)) {
            Text(text = uiState.title)
        }
    }
}
