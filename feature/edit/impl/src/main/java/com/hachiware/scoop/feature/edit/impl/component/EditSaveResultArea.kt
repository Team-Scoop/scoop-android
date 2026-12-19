package com.hachiware.scoop.feature.edit.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import com.hachiware.scoop.core.designsystem.component.ScoopToast
import com.hachiware.scoop.core.designsystem.component.ScoopToastAction
import com.hachiware.scoop.core.designsystem.component.ScoopToastType
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.feature.edit.impl.contract.SaveResult
import kotlinx.coroutines.delay

private const val SaveResultTransitionMillis = 300

private const val SaveResultHoldMillis = 1_500L

private const val SaveResultAreaHeightFraction = 0.25f

@Composable
internal fun EditSaveResultArea(
    result: SaveResult?,
    onOpenClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = animateFloatAsState(
        targetValue = if (result != null) 1f else 0f,
        animationSpec = tween(durationMillis = SaveResultTransitionMillis),
        label = "SaveResultProgress",
    )
    val currentOnDismiss by rememberUpdatedState(newValue = onDismiss)

    LaunchedEffect(key1 = result) {
        if (result != null) {
            delay(timeMillis = SaveResultTransitionMillis + SaveResultHoldMillis)
            currentOnDismiss()
        }
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .bottomGradientBlur(heightFraction = SaveResultAreaHeightFraction) { progress.value },
        ) {
            content()
        }
        Box(
            modifier = Modifier.matchParentSize(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            BottomDimGradient(
                heightFraction = SaveResultAreaHeightFraction,
                progress = { progress.value },
            )
            AnimatedContent(
                targetState = result,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = {
                    val spec: FiniteAnimationSpec<IntOffset> =
                        tween(durationMillis = SaveResultTransitionMillis)
                    // 토스트 높이에 아래 여백이 포함되어 있어 화면 밖에서 올라오고 화면 밖으로 내려간다.
                    slideInVertically(animationSpec = spec) { height -> height }
                        .togetherWith(exit = slideOutVertically(animationSpec = spec) { height -> height })
                        .using(sizeTransform = SizeTransform(clip = false))
                },
                contentAlignment = Alignment.BottomCenter,
                label = "SaveResultToast",
            ) { shownResult ->
                if (shownResult == null) {
                    Box(modifier = Modifier.fillMaxWidth())
                } else {
                    SaveResultToast(result = shownResult, onOpenClick = onOpenClick)
                }
            }
        }
    }
}

@Composable
private fun SaveResultToast(
    result: SaveResult,
    onOpenClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val toastModifier = modifier
        .padding(
            start = ScoopLayout.screenPadding,
            end = ScoopLayout.screenPadding,
            bottom = maxOf(
                a = navigationBarInset,
                b = ScoopSpacing.spacing40
            ) + ScoopSpacing.spacing20,
        )
        // 토스트를 누른 탭이 뒤의 버튼으로 넘어가지 않게 막는다.
        .pointerInput(key1 = Unit) { detectTapGestures {} }

    when (result) {
        is SaveResult.Success -> ScoopToast(
            message = "저장했어요",
            modifier = toastModifier,
            type = ScoopToastType.Success,
            action = ScoopToastAction(text = "갤러리 바로가기", onClick = onOpenClick),
        )

        SaveResult.Failure -> ScoopToast(
            message = "저장에 실패했어요",
            modifier = toastModifier,
            type = ScoopToastType.Error,
        )

        SaveResult.ShareFailure -> ScoopToast(
            message = "공유에 실패했어요",
            modifier = toastModifier,
            type = ScoopToastType.Error,
        )
    }
}

@Preview(
    name = "EditSaveResultArea",
    showBackground = true,
    backgroundColor = 0xFF090A0C,
    widthDp = 360,
    heightDp = 640
)
@Composable
private fun EditSaveResultAreaPreview() {
    EditSaveResultArea(
        result = SaveResult.Success(imageUri = ""),
        onOpenClick = {},
        onDismiss = {},
        modifier = Modifier.fillMaxSize(),
        content = {},
    )
}
