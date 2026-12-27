package com.hachiware.scoop.feature.login.impl

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.HorizontalSpacer
import com.hachiware.scoop.core.designsystem.component.VerticalSpacer
import com.hachiware.scoop.core.designsystem.icon.ScoopIconSize
import com.hachiware.scoop.core.designsystem.shape.ScoopRadius
import com.hachiware.scoop.core.designsystem.spacing.ScoopLayout
import com.hachiware.scoop.core.designsystem.spacing.ScoopSpacing
import com.hachiware.scoop.core.designsystem.typography.ScoopTypography
import com.hachiware.scoop.core.resource.R as ResourceR
import com.hachiware.scoop.feature.login.impl.contract.LoginUiState
import kotlinx.coroutines.flow.collectLatest

private val LogoToTaglineGap = 10.dp
private val KakaoButtonHeight = 52.dp
private val KakaoButtonCornerRadius = 16.dp
private val KakaoIconToTextGap = 15.dp
private val SignUpHintSpace = 56.dp
private val BottomSpacing = 96.dp
private val KakaoContainerColor = Color(color = 0xFFFEE500)
private val LoginRadialGlowColor = Color(color = 0xFF65AEFF)
private const val LoginRadialFillOpacity = 0.13f
private const val LoginRadialCenterStopAlpha = 0.80f
private const val LoginRadialCenterAlpha = LoginRadialFillOpacity * LoginRadialCenterStopAlpha
private const val LoginRadialTiltDegrees = 20f
private const val LoginRadialEllipseScaleX = 0.72f
private const val LoginRadialEllipseScaleY = 1.25f
private const val LoginRadialRadiusFactor = 0.55f
private const val PressColorTransitionMillis = 100
private const val PressedDimAlpha = 0.12f

/**
 * 온보딩 이후 진입하는 로그인 화면을 그린다.
 * 중앙에 스쿱 로고와 소개 문구를 배치하고, 하단에 카카오 로그인 버튼을 제공한다.
 */
@Composable
internal fun LoginScreen(
    uiState: LoginUiState,
    onLoginClick: () -> Unit,
) {
    val tagline = remember {
        buildAnnotatedString {
            withStyle(style = SpanStyle(color = ScoopColors.textPrimary)) {
                append(text = "평범한 일상에, ")
            }
            withStyle(style = SpanStyle(color = ScoopColors.brandBlue300)) {
                append(text = "스티커 한 스쿱")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ScoopColors.bgBase)
            .drawBehind {
                val radius = maxOf(a = size.width, b = size.height) * LoginRadialRadiusFactor
                withTransform(
                    transformBlock = {
                        rotate(degrees = LoginRadialTiltDegrees, pivot = center)
                        scale(
                            scaleX = LoginRadialEllipseScaleX,
                            scaleY = LoginRadialEllipseScaleY,
                            pivot = center,
                        )
                    },
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to LoginRadialGlowColor.copy(alpha = LoginRadialCenterAlpha),
                                1f to LoginRadialGlowColor.copy(alpha = 0f),
                            ),
                            center = center,
                            radius = radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                }
            }
            .systemBarsPadding()
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = ScoopLayout.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 말풍선 높이만큼 위에도 여백을 두어 로고를 중앙에 맞춘다.
        VerticalSpacer(height = SignUpHintSpace)
        Spacer(modifier = Modifier.weight(weight = 1f))
        Image(
            painter = painterResource(id = ResourceR.drawable.scoop_login_logo),
            contentDescription = "scoop",
            contentScale = ContentScale.Fit,
        )
        VerticalSpacer(height = LogoToTaglineGap)
        Text(text = tagline, style = ScoopTypography.headline2)
        Spacer(modifier = Modifier.weight(weight = 1f))

        SignUpHint(modifier = Modifier.align(alignment = Alignment.End))
        KakaoLoginButton(
            onClick = onLoginClick,
            enabled = !uiState.isLoading,
        )

        VerticalSpacer(height = BottomSpacing)
    }
}

@Composable
private fun SignUpHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(end = 15.dp, bottom = 18.dp)) {
        Icon(
            painter = painterResource(id = ResourceR.drawable.ic_triangle_fill),
            contentDescription = null,
            tint = ScoopColors.brandDefault,
            modifier = Modifier
                .align(alignment = Alignment.BottomEnd)
                .padding(end = ScoopSpacing.spacing10)
                .offset(y = 11.dp)
                .size(size = ScoopIconSize.size16)
                .graphicsLayer { rotationZ = 180f },
        )
        Text(
            text = "3초안에 빠른 회원가입!",
            style = ScoopTypography.label2SemiBold.copy(fontSize = 11.sp, letterSpacing = (-0.13).sp),
            color = ScoopColors.textOnBrand,
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0f to ScoopColors.accentBlueFold,
                            0.6f to ScoopColors.brandDefault,
                        ),
                    ),
                    shape = RoundedCornerShape(size = ScoopRadius.radius8),
                )
                .padding(all = ScoopSpacing.spacing10),
        )
    }
}

@Composable
private fun KakaoLoginButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = remember { RoundedCornerShape(size = KakaoButtonCornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()
    val containerColor = if (enabled) {
        KakaoContainerColor
    } else {
        KakaoContainerColor.copy(alpha = 0.6f)
    }
    val pressedContainerColor = remember(key1 = containerColor) {
        Color.Black.copy(alpha = PressedDimAlpha).compositeOver(background = containerColor)
    }
    val backgroundColor = remember(key1 = containerColor) {
        Animatable(initialValue = containerColor)
    }

    LaunchedEffect(key1 = backgroundColor, key2 = pressedContainerColor, key3 = enabled) {
        snapshotFlow { isPressed.value }.collectLatest { pressed ->
            backgroundColor.animateTo(
                targetValue = if (enabled && pressed) pressedContainerColor else containerColor,
                animationSpec = tween(durationMillis = PressColorTransitionMillis),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height = KakaoButtonHeight)
            .clip(shape = shape)
            .drawBehind { drawRect(color = backgroundColor.value) }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = ResourceR.drawable.ic_color_logo_kakao),
                contentDescription = null,
                modifier = Modifier.size(size = ScoopIconSize.size20),
            )

            HorizontalSpacer(width = KakaoIconToTextGap)

            Text(
                text = "카카오로 시작하기",
                color = ScoopColors.textOnBrand,
                style = ScoopTypography.headline2,
            )
        }
    }
}
