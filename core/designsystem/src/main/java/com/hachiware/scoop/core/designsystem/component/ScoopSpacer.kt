package com.hachiware.scoop.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/**
 * [Dp] 값으로 가로 여백을 적용하는 공용 Spacer.
 */
@Composable
fun HorizontalSpacer(
    width: Dp,
    modifier: Modifier = Modifier,
) {
    Spacer(modifier = modifier.width(width = width))
}

/**
 * [Dp] 값으로 세로 여백을 적용하는 공용 Spacer.
 */
@Composable
fun VerticalSpacer(
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Spacer(modifier = modifier.height(height = height))
}
