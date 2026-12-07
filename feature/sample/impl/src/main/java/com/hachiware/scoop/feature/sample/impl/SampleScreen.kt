package com.hachiware.scoop.feature.sample.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hachiware.scoop.feature.sample.impl.contract.SampleUiState

/** 목적지로 전달받은 ID와 저장소에서 조회한 ID를 표시한다. */
@Composable
internal fun SampleScreen(uiState: SampleUiState) {
    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(paddingValues = innerPadding)) {
            Text(text = uiState.destinationId)
            val loadedId = uiState.sampleId
            if (loadedId != null) Text(text = loadedId.toString())
        }
    }
}
