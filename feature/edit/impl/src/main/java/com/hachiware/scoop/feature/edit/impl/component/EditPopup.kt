package com.hachiware.scoop.feature.edit.impl.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

// TODO: 공통 컴포넌트로 승격할 때 :core:designsystem으로 옮긴다.

/** 팝업 버튼 하나의 글자와 클릭 동작이다. */
internal data class EditPopupButton(
    val text: String,
    val onClick: () -> Unit,
)

/**
 * 버튼 1~3개로 구성되는 적응형 팝업이다. 위에서부터 아이콘, 제목, 설명, 버튼 순서로 쌓고 값이 없는 항목은 그리지 않는다.
 * 버튼은 [primaryButton](노란색), [secondaryButton](회색), [tertiaryButton](배경색과 같은 텍스트 버튼) 순서로 놓는다.
 * 딤 처리와 표시 여부는 팝업을 띄우는 쪽(Dialog 등)에서 정하고, 이 컴포저블은 카드 본체만 그린다.
 */
@Composable
internal fun EditPopup(
    title: String,
    primaryButton: EditPopupButton,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    description: String? = null,
    secondaryButton: EditPopupButton? = null,
    tertiaryButton: EditPopupButton? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = ScoopColors.bgBase,
                shape = RoundedCornerShape(size = ScoopRadius.radius24)
            )
            .padding(all = ScoopSpacing.spacing20),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(size = ScoopIconSize.size28),
                colorFilter = ColorFilter.tint(color = ScoopColors.statusError),
            )
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
        }

        Text(
            text = title,
            color = ScoopColors.textPrimary,
            style = ScoopTypography.heading2,
            textAlign = TextAlign.Center,
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing8))
            Text(
                text = description,
                color = ScoopColors.textSecondary,
                style = ScoopTypography.body2Regular,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(height = ScoopSpacing.spacing20))

        Column(verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing8)) {
            PrimaryActionButton(text = primaryButton.text, onClick = primaryButton.onClick)
            if (secondaryButton != null) {
                EditActionButton(
                    text = secondaryButton.text,
                    onClick = secondaryButton.onClick,
                    containerColor = ScoopColors.bgFill,
                    contentColor = ScoopColors.textPrimary,
                )
            }
            if (tertiaryButton != null) {
                EditActionButton(
                    text = tertiaryButton.text,
                    onClick = tertiaryButton.onClick,
                    containerColor = ScoopColors.bgBase,
                    contentColor = ScoopColors.textSecondary,
                )
            }
        }
    }
}

/** 편집 기록이 있는 상태로 화면을 벗어나려 할 때 보여주는 팝업이다. */
@Composable
internal fun EditExitPopup(
    onKeepEditingClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditPopup(
        title = "편집을 중단할까요?",
        primaryButton = EditPopupButton(text = "계속 편집하기", onClick = onKeepEditingClick),
        modifier = modifier,
        description = "페이지를 벗어나면 편집 중인 사진이 지워져요.",
        secondaryButton = EditPopupButton(text = "나가기", onClick = onExitClick),
    )
}

/** 인스타그램이 설치되어 있지 않을 때 보여주는 팝업이다. */
@Composable
internal fun InstagramNotInstalledPopup(
    onMoveToPlayStoreClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditPopup(
        title = "인스타그램이\n설치되어있지 않아요",
        primaryButton = EditPopupButton(text = "플레이 스토어 이동", onClick = onMoveToPlayStoreClick),
        modifier = modifier,
        iconRes = R.drawable.ic_circle_exclamation_fill,
        secondaryButton = EditPopupButton(text = "나가기", onClick = onExitClick),
    )
}

@Preview(name = "EditPopup", showBackground = true, backgroundColor = 0xFF232323)
@Composable
private fun EditPopupPreview() {
    Column(
        modifier = Modifier.padding(all = ScoopSpacing.spacing20),
        verticalArrangement = Arrangement.spacedBy(space = ScoopSpacing.spacing20),
    ) {
        EditPopup(
            title = "팝업 제목",
            description = "팝업 설명",
            primaryButton = EditPopupButton(text = "버튼 1", onClick = {}),
            secondaryButton = EditPopupButton(text = "버튼 2", onClick = {}),
        )
        EditPopup(
            title = "팝업 제목",
            description = "팝업 설명",
            primaryButton = EditPopupButton(text = "버튼 1", onClick = {}),
            secondaryButton = EditPopupButton(text = "버튼 2", onClick = {}),
            tertiaryButton = EditPopupButton(text = "버튼 3", onClick = {}),
        )
        EditExitPopup(onKeepEditingClick = {}, onExitClick = {})
        InstagramNotInstalledPopup(onMoveToPlayStoreClick = {}, onExitClick = {})
    }
}
