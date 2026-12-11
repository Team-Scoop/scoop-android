package com.hachiware.scoop.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBar
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarItem
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import com.hachiware.scoop.feature.sample.impl.registerSampleScreen
import com.hachiware.scoop.feature.splash.api.SplashKey
import com.hachiware.scoop.feature.splash.impl.registerSplashScreen
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.impl.registerStickerScreen
import kotlinx.serialization.Serializable

// 홈·보관함 피처 모듈이 추가되면 해당 모듈의 NavKey로 교체한다.
@Serializable
internal data object HomeDestination : NavKey

@Serializable
internal data object ArchiveDestination : NavKey

private val bottomBarItems: List<ScoopBottomBarItem<NavKey>> = listOf(
    ScoopBottomBarItem(
        key = HomeDestination,
        label = "홈",
        iconRes = ResourceR.drawable.ic_home,
        selectedIconRes = ResourceR.drawable.ic_home_fill,
    ),
    ScoopBottomBarItem(
        key = StickerKey,
        label = "스티커",
        iconRes = ResourceR.drawable.ic_sticker_tab,
        selectedIconRes = ResourceR.drawable.ic_sticker_tab_fill,
    ),
    ScoopBottomBarItem(
        key = ArchiveDestination,
        label = "보관함",
        iconRes = ResourceR.drawable.ic_folder_star,
        selectedIconRes = ResourceR.drawable.ic_folder_star_fill,
    ),
)

private val topLevelDestinations: Set<NavKey> = bottomBarItems.map { item -> item.key }.toSet()

/**
 * 단일 Activity의 다중 백 스택을 관리하고 각 피처의 화면을 [NavDisplay]에 등록한다.
 *
 * 피처 화면은 상태 바와 하단 시스템 내비게이션 바 뒤까지 그린다.
 * 인셋이 필요한 요소에만 여백을 적용한다. 예를 들어 상단 버튼에는
 * `Modifier.statusBarsPadding()`, 하단 버튼에는 `Modifier.navigationBarsPadding()`을 사용한다.
 *
 * `:feature:sample:api`의 [com.hachiware.scoop.feature.sample.api.SampleKey]는 화면에
 * 전달할 ID를 선언한다. `:feature:sample:impl`의 [registerSampleScreen]은 이 키를
 * 화면과 연결한다. 새 피처도 아래 `entryProvider`에 등록 함수를 추가한다.
 *
 * 다른 화면에서 샘플을 열 때는 그 화면의 선택 콜백에서 호스트가 ID를 전달한다.
 *
 * ```kotlin
 * // import com.hachiware.scoop.feature.sample.api.SampleKey
 * val onSampleSelected: (String) -> Unit = { id -> navigationState.navigate(route = SampleKey(sampleId = id)) }
 * ```
 */
@Composable
internal fun ScoopNavHost() {
    val navigationState = rememberScoopNavigationState(
        startRoute = SplashKey,
        homeRoute = HomeDestination,
        topLevelRoutes = topLevelDestinations,
    )
    val entryProvider = entryProvider<NavKey> {
        // 각 피처 모듈(:feature:xxx:impl)이 추가되면 registerXxxScreen() 호출로 교체한다.
        registerSplashScreen(
            onFinished = { navigationState.navigateClearingStart(route = HomeDestination) },
        )
        entry<HomeDestination> {}
        registerStickerScreen(
            onCategoryClick = { keyword ->
                navigationState.navigate(route = StickerTabListKey(keyword = keyword))
            },
            onBackClick = navigationState::goBack,
            onStickerClick = { name, imageResId ->
                navigationState.navigate(
                    route = StickerTabStickerDetailKey(
                        name = name,
                        imageResId = imageResId,
                    ),
                )
            },
            detailMetadata = DialogSceneStrategy.dialog(
                dialogProperties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false,
                ),
            ),
        )
        entry<ArchiveDestination> {}
        registerSampleScreen(onClickBack = navigationState::goBack)
        registerEditScreen(onBackClick = navigationState::goBack)
    }
    val currentDestination = navigationState.currentDestination
    val isBottomBarVisible = navigationState.shouldShowBottomBar || currentDestination is StickerTabListKey
    val isStickerDetailOverlay = currentDestination is StickerTabStickerDetailKey
    val dialogSceneStrategy = remember { DialogSceneStrategy<NavKey>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    ) {
        NavDisplay(
            entries = navigationState.toEntries(entryProvider = entryProvider),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    other = if (isStickerDetailOverlay) {
                        Modifier.blur(radius = 8.dp)
                    } else {
                        Modifier
                    },
                ),
            sceneStrategies = listOf(element = dialogSceneStrategy),
            onBack = navigationState::goBack,
        )

        if (isBottomBarVisible) {
            ScoopBottomBar(
                items = bottomBarItems,
                selectedKey = navigationState.activeRootRoute,
                onItemClick = { targetKey -> navigationState.navigate(route = targetKey) },
                modifier = Modifier
                    .align(alignment = Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = ScoopBottomBarDefaults.BottomMargin),
            )
        }
    }
}
