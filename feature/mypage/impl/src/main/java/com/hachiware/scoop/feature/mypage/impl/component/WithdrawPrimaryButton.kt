package com.hachiware.scoop.feature.mypage.impl.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopActionButton
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography

@Composable
internal fun WithdrawPrimaryButton(text: String, onClick: () -> Unit) {
    ScoopActionButton(
        text = text,
        onClick = onClick,
        containerColor = ScoopColors.brandDefault,
        contentColor = ScoopColors.textOnBrand,
        pressedContainerColor = ScoopColors.brandPressed,
        shape = RoundedCornerShape(size = ScoopRadius.radius8),
        textStyle = ScoopTypography.headline2,
    )
}
