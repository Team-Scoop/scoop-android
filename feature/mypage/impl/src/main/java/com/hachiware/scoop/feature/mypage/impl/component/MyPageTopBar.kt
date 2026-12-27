package com.hachiware.scoop.feature.mypage.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R

@Composable
internal fun MyPageTopBar(title: String, onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 56.dp)
            .padding(horizontal = ScoopSpacing.spacing8),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.align(alignment = Alignment.CenterStart)) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_left),
                contentDescription = "뒤로 가기",
                tint = ScoopColors.textPrimary,
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = ScoopSpacing.spacing48),
            style = ScoopTypography.headline1,
            color = ScoopColors.textPrimary,
        )
    }
}
