package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.component.ScoopPopup
import com.hachiware.scoop.core.designsystem.component.ScoopPopupButton
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.resource.R

@Composable
internal fun EditExitPopup(
    onKeepEditingClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopPopup(
        title = "편집을 중단할까요?",
        primaryButton = ScoopPopupButton(text = "계속 편집하기", onClick = onKeepEditingClick),
        modifier = modifier,
        description = "페이지를 벗어나면 편집 중인 사진이 지워져요.",
        secondaryButton = ScoopPopupButton(text = "나가기", onClick = onExitClick),
    )
}

@Composable
internal fun InstagramNotInstalledPopup(
    onMoveToPlayStoreClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScoopPopup(
        title = "인스타그램이\n설치되어있지 않아요",
        primaryButton = ScoopPopupButton(text = "플레이 스토어 이동", onClick = onMoveToPlayStoreClick),
        modifier = modifier,
        iconRes = R.drawable.ic_circle_exclamation_fill,
        secondaryButton = ScoopPopupButton(text = "나가기", onClick = onExitClick),
    )
}

@Preview(name = "EditPopups", showBackground = true, backgroundColor = 0xFF232323)
@Composable
private fun EditPopupsPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing20),
    ) {
        EditExitPopup(onKeepEditingClick = {}, onExitClick = {})
        InstagramNotInstalledPopup(onMoveToPlayStoreClick = {}, onExitClick = {})
    }
}
