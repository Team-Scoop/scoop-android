package com.hachiware.scoop.feature.archive.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopPrimaryActionButton
import com.hachiware.scoop.core.designsystem.size.ScoopSize
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing

private val DeleteBarBottomPadding = ScoopSpacing.spacing40

/** 삭제 버튼이 마지막 줄을 가리지 않도록 목록 하단에 확보할 공간. 시스템 바 여백은 포함하지 않는다. */
internal val ArchiveDeleteBarReservedSpace: Dp = ScoopSize.buttonMd + DeleteBarBottomPadding

/** 선택 모드에서 바텀 바 자리에 올라오는 삭제 버튼. 선택한 항목이 없으면 비활성으로 바뀌며 내려간다. */
@Composable
internal fun ArchiveDeleteBar(
    visible: Boolean,
    selectedCount: Int,
    actionText: String,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = ScoopBottomBarDefaults.EnterTransition,
        exit = ScoopBottomBarDefaults.ExitTransition,
    ) {
        // 시스템 바 여백까지 함께 움직여야 내려갈 때 화면 밖으로 완전히 사라진다.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = ScoopLayout.screenPadding)
                .padding(top = ScoopSpacing.spacing12, bottom = DeleteBarBottomPadding),
        ) {
            ScoopPrimaryActionButton(
                text = "${selectedCount}개 $actionText",
                onClick = onDeleteClick,
                enabled = selectedCount > 0,
            )
        }
    }
}

@Preview(name = "ArchiveDeleteBar")
@Composable
private fun ArchiveDeleteBarPreview() {
    ArchiveDeleteBar(visible = true, selectedCount = 2, actionText = "삭제하기", onDeleteClick = {})
}
