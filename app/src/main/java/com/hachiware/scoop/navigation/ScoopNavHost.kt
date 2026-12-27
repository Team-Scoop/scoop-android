package com.hachiware.scoop.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBar
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarDefaults
import com.hachiware.scoop.core.designsystem.component.ScoopBottomBarItem
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.core.ui.transition.LocalSharedTransitionScope
import com.hachiware.scoop.feature.archive.api.ArchiveKey
import com.hachiware.scoop.feature.archive.impl.registerArchiveScreen
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.api.EditKeySticker
import com.hachiware.scoop.feature.edit.api.EditStickerPosition
import com.hachiware.scoop.feature.edit.impl.registerEditScreen
import com.hachiware.scoop.feature.home.api.HomeKey
import com.hachiware.scoop.feature.home.api.HomeTabTemplateDetailKey
import com.hachiware.scoop.feature.home.impl.registerHomeScreen
import com.hachiware.scoop.feature.intake.api.IntakeKey
import com.hachiware.scoop.feature.intake.impl.registerIntakeScreen
import com.hachiware.scoop.feature.login.api.LoginKey
import com.hachiware.scoop.feature.login.impl.registerLoginScreen
import com.hachiware.scoop.feature.mypage.api.MyPageKey
import com.hachiware.scoop.feature.mypage.impl.navigation.registerMyPageGraph
import com.hachiware.scoop.feature.onboarding.api.OnboardingKey
import com.hachiware.scoop.feature.onboarding.impl.registerOnboardingScreen
import com.hachiware.scoop.feature.sample.impl.registerSampleScreen
import com.hachiware.scoop.feature.splash.api.SplashKey
import com.hachiware.scoop.feature.splash.impl.registerSplashScreen
import com.hachiware.scoop.feature.sticker.api.StickerCategoryDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerKey
import com.hachiware.scoop.feature.sticker.api.StickerTabListKey
import com.hachiware.scoop.feature.sticker.api.StickerTabStickerDetailKey
import com.hachiware.scoop.feature.sticker.api.StickerTabTemplateDetailKey
import com.hachiware.scoop.feature.sticker.impl.registerStickerScreen

private val bottomBarItems: List<ScoopBottomBarItem<NavKey>> = listOf(
    ScoopBottomBarItem(
        key = StickerKey,
        label = "스티커",
        iconRes = ResourceR.drawable.ic_sticker_tab,
        selectedIconRes = ResourceR.drawable.ic_sticker_tab_fill,
    ),
    ScoopBottomBarItem(
        key = HomeKey,
        label = "홈",
        iconRes = ResourceR.drawable.ic_home,
        selectedIconRes = ResourceR.drawable.ic_home_fill,
    ),
    ScoopBottomBarItem(
        key = ArchiveKey,
        label = "보관함",
        iconRes = ResourceR.drawable.ic_folder_star,
        selectedIconRes = ResourceR.drawable.ic_folder_star_fill,
    ),
)

private val tabs: List<NavKey> = bottomBarItems.map { item -> item.key }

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
        homeRoute = HomeKey,
        topLevelRoutes = tabs.toSet(),
    )
    // 연달아 눌러도 가져오기 화면은 하나만 연다.
    val openIntake: (String) -> Unit = { imageUri ->
        if (navigationState.currentDestination !is IntakeKey) {
            navigationState.navigate(route = IntakeKey(imageUri = imageUri))
        }
    }
    val entryProvider = entryProvider<NavKey> {
        // 각 피처 모듈(:feature:xxx:impl)이 추가되면 registerXxxScreen() 호출로 교체한다.
        registerSplashScreen(
            onFinished = { navigationState.navigateClearingStart(route = OnboardingKey) },
        )
        registerOnboardingScreen(
            onStartClick = { navigationState.navigateClearingStart(route = LoginKey) },
        )
        registerLoginScreen(
            onLoginSuccess = { navigationState.navigateClearingStart(route = HomeKey) },
        )
        registerMyPageGraph(
            navigate = { key ->
                if (navigationState.currentDestination == MyPageKey) {
                    navigationState.navigate(route = key)
                }
            },
            resetSession = { key -> navigationState.resetSession(route = key) },
            onBackClick = navigationState::goBack,
            onLoginClick = { navigationState.resetSession(route = LoginKey) },
        )
        registerHomeScreen(
            onMyPageClick = {
                if (navigationState.currentDestination == HomeKey) {
                    navigationState.navigate(route = MyPageKey)
                }
            },
            onBottomBarVisibilityChange = { visible ->
                navigationState.setBottomBarVisible(route = HomeKey, visible = visible)
            },
            onBannerClick = { templateId, keyword, templateName, previewImageUrl ->
                navigationState.navigate(
                    route = HomeTabTemplateDetailKey(
                        templateId = templateId,
                        keyword = keyword,
                        templateName = templateName,
                        previewImageUrl = previewImageUrl,
                    ),
                )
            },
            onBackClick = navigationState::goBack,
            onStickerClick = { stickerId, name, imageUrl ->
                navigationState.navigate(
                    route = StickerTabStickerDetailKey(
                        stickerId = stickerId,
                        name = name,
                        imageUrl = imageUrl,
                    ),
                )
            },
            onUseInTemplateClick = { imageUri, stickerUrls ->
                navigationState.navigate(
                    route = EditKey(
                        imageUri = imageUri,
                        stickers = createNonOverlappingRemoteStickers(imageUrls = stickerUrls),
                    ),
                )
            },
            detailMetadata = OverlayInPaneSceneStrategy.overlay(),
        )
        registerStickerScreen(
            onCategoryClick = { categoryApiValue ->
                navigationState.navigate(
                    route = StickerCategoryDetailKey(categoryApiValue = categoryApiValue),
                )
            },
            onBackClick = navigationState::goBack,
            onTemplateClick = { keyword ->
                navigationState.navigate(route = StickerTabTemplateDetailKey(keyword = keyword))
            },
            onStickerClick = { name, imageResId ->
                navigationState.navigate(
                    route = StickerTabStickerDetailKey(
                        name = name,
                        imageResId = imageResId,
                    ),
                )
            },
            onStickerUrlClick = { stickerId, name, imageUrl ->
                navigationState.navigate(
                    route = StickerTabStickerDetailKey(
                        stickerId = stickerId,
                        name = name,
                        imageUrl = imageUrl,
                    ),
                )
            },
            onUseInStickerClick = { imageUri, imageResId ->
                navigationState.navigate(
                    route = EditKey(
                        imageUri = imageUri,
                        stickers = listOf(
                            element = EditKeySticker(
                                imageResId = imageResId,
                                position = EditStickerPosition(x = 0.5f, y = 0.5f),
                            ),
                        ),
                    ),
                )
            },
            onUseInStickerUrlClick = { imageUri, imageUrl ->
                navigationState.navigate(
                    route = EditKey(
                        imageUri = imageUri,
                        stickers = listOf(
                            element = EditKeySticker(
                                imageUrl = imageUrl,
                                position = EditStickerPosition(x = 0.5f, y = 0.5f),
                            ),
                        ),
                    ),
                )
            },
            onUseInTemplateClick = { imageUri, imageResIds ->
                navigationState.navigate(
                    route = EditKey(
                        imageUri = imageUri,
                        stickers = createNonOverlappingStickers(imageResIds = imageResIds),
                    ),
                )
            },
            onStickerImagePicked = openIntake,
            detailMetadata = OverlayInPaneSceneStrategy.overlay(),
        )
        registerArchiveScreen(
            // TODO: 템플릿 스티커 위치 조회 API를 연결하면 템플릿에 배치된 위치 그대로 올린다.
            onUseStickersClick = { imageUri, sources ->
                val positions = createNonOverlappingPositions(count = sources.size)
                navigationState.navigate(
                    route = EditKey(
                        imageUri = imageUri,
                        stickers = sources.mapIndexed { index, source ->
                            EditKeySticker(
                                imageResId = source.imageResId,
                                imagePath = source.imagePath,
                                position = positions[index],
                            )
                        },
                    ),
                )
            },
            onStickerImagePicked = openIntake,
            onBottomBarVisibilityChange = { visible ->
                navigationState.setBottomBarVisible(route = ArchiveKey, visible = visible)
            },
        )
        registerSampleScreen(onClickBack = navigationState::goBack)
        registerEditScreen(
            onBackClick = navigationState::goBack,
            onStickerImagePicked = openIntake,
        )
        registerIntakeScreen(
            onBackClick = navigationState::goBack,
            onStickerSaved = navigationState::goBack,
        )
    }
    val currentDestination = navigationState.currentDestination
    val isBottomBarVisible = navigationState.shouldShowBottomBar || currentDestination is StickerTabListKey
    val entriesByRoot = navigationState.rememberEntriesByRoot(entryProvider = entryProvider)
    val overlaySceneStrategy = remember { OverlayInPaneSceneStrategy<NavKey>() }
    val defaultTransition = remember { defaultTransitionSpec<NavKey>() }
    val defaultPopTransition = remember { defaultPopTransitionSpec<NavKey>() }
    val defaultPredictivePopTransition = remember { defaultPredictivePopTransitionSpec<NavKey>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase),
    ) {
        // 가져오기에서 저장한 객체가 스티커 목록으로 옮겨 가도록 화면 사이의 요소 전환을 허용한다.
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(value = LocalSharedTransitionScope provides this) {
                NavDisplay(
                    entries = navigationState.entriesInUse(entriesByRoot = entriesByRoot),
                    modifier = Modifier.fillMaxSize(),
                    sceneStrategies = listOf(element = overlaySceneStrategy),
                    transitionSpec = {
                        if (currentDestination is EditKey) {
                            fadeIn(animationSpec = tween(durationMillis = 180)) togetherWith ExitTransition.None
                        } else {
                            tabTransitionOrNull(tabs = tabs, entriesByRoot = entriesByRoot) ?: defaultTransition()
                        }
                    },
                    popTransitionSpec = {
                        tabTransitionOrNull(tabs = tabs, entriesByRoot = entriesByRoot) ?: defaultPopTransition()
                    },
                    predictivePopTransitionSpec = { swipeEdge ->
                        tabTransitionOrNull(tabs = tabs, entriesByRoot = entriesByRoot)
                            ?: defaultPredictivePopTransition(swipeEdge)
                    },
                    onBack = navigationState::goBack,
                )
            }
        }

        AnimatedVisibility(
            visible = isBottomBarVisible,
            modifier = Modifier.align(alignment = Alignment.BottomCenter),
            enter = ScoopBottomBarDefaults.EnterTransition,
            exit = ScoopBottomBarDefaults.ExitTransition,
        ) {
            ScoopBottomBar(
                items = bottomBarItems,
                selectedKey = navigationState.activeRootRoute,
                onItemClick = { targetKey ->
                    // 내려가는 동안 눌린 탭은 이미 떠난 화면의 입력이므로 무시한다.
                    if (isBottomBarVisible) navigationState.navigate(route = targetKey)
                },
            )
        }
    }
}

private const val StickerPositionMin = 0.2f
private const val StickerPositionMax = 0.8f

private fun createNonOverlappingStickers(imageResIds: List<Int>): List<EditKeySticker> {
    val positions = createNonOverlappingPositions(count = imageResIds.size)
    return imageResIds.mapIndexed { index, imageResId ->
        EditKeySticker(imageResId = imageResId, position = positions[index])
    }
}

private fun createNonOverlappingRemoteStickers(imageUrls: List<String>): List<EditKeySticker> {
    val positions = createNonOverlappingPositions(count = imageUrls.size)
    return imageUrls.mapIndexed { index, imageUrl ->
        EditKeySticker(imageUrl = imageUrl, position = positions[index])
    }
}

/**
 * 템플릿의 여러 스티커가 ([StickerPositionMin], [StickerPositionMin])~([StickerPositionMax], [StickerPositionMax])
 * 범위 내에서 x, y 좌표가 겹치지 않도록 분산 배치한다.
 */
private fun createNonOverlappingPositions(count: Int): List<EditStickerPosition> {
    if (count == 0) return emptyList()
    if (count == 1) return listOf(element = EditStickerPosition(x = 0.5f, y = 0.5f))

    val span = StickerPositionMax - StickerPositionMin
    val yOrder = (0 until count).filter { index -> index % 2 == 1 } +
        (0 until count).filter { index -> index % 2 == 0 }

    return List(size = count) { index ->
        val x = StickerPositionMin + span * (index.toFloat() / (count - 1))
        val y = StickerPositionMin + span * (yOrder[index].toFloat() / (count - 1))
        EditStickerPosition(x = x, y = y)
    }
}
