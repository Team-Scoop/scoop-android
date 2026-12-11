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
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.feature.edit.impl.contract.SaveResult
import kotlinx.coroutines.delay

/** 블러와 토스트가 들어오고 나가는 시간이다. */
private const val SaveResultTransitionMillis = 300

/** 토스트가 다 올라온 뒤 머무는 시간이다. */
private const val SaveResultHoldMillis = 1_500L

/** 흐림과 어두운 그라데이션을 까는 화면 아래쪽 비율이다. */
private const val SaveResultAreaHeightFraction = 0.25f

/**
 * [content] 위에 저장·공유 결과를 겹친다. [result]가 있으면 화면 아래쪽을 흐리고 어둡게 하면서 토스트를 아래에서 올리고,
 * 1.5초 동안 보여준 뒤 [onDismiss]를 호출한다. 성공 토스트의 갤러리 바로가기는 [onOpenClick]을 호출한다.
 * 토스트 밖의 입력은 막지 않아 결과가 떠 있어도 화면을 계속 조작할 수 있다.
 */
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
            bottom = maxOf(navigationBarInset, ScoopSpacing.spacing40) + ScoopSpacing.spacing20,
        )
        // 토스트를 누른 탭이 뒤의 버튼으로 넘어가지 않게 막는다.
        .pointerInput(key1 = Unit) { detectTapGestures {} }

    when (result) {
        is SaveResult.Success -> EditToast(
            message = "저장했어요",
            modifier = toastModifier,
            type = EditToastType.Success,
            action = EditToastAction(text = "갤러리 바로가기", onClick = onOpenClick),
        )

        SaveResult.Failure -> EditToast(
            message = "저장에 실패했어요",
            modifier = toastModifier,
            type = EditToastType.Error,
        )

        SaveResult.ShareFailure -> EditToast(
            message = "공유에 실패했어요",
            modifier = toastModifier,
            type = EditToastType.Error,
        )
    }
}

@Preview(
    name = "EditSaveResultArea",
    showBackground = true,
    backgroundColor = 0xFF111111,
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
