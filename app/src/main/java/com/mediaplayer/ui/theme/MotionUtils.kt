package com.mediaplayer.ui.theme

import android.animation.ValueAnimator
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationEventState

val LocalReducedMotion = staticCompositionLocalOf { false }

private fun readReducedMotionSetting(context: Context): Boolean {
    val animatorScaleZero = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    } catch (_: Exception) {
        false
    }
    return animatorScaleZero || !ValueAnimator.areAnimatorsEnabled()
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember(context) { mutableStateOf(readReducedMotionSetting(context)) }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = readReducedMotionSetting(context)
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        try {
            context.contentResolver.registerContentObserver(uri, false, observer)
        } catch (_: Exception) {
        }
        onDispose {
            try {
                context.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
            }
        }
    }
    return reduced
}

fun reducedMotionFadeIn(): EnterTransition = fadeIn(animationSpec = tween(durationMillis = 120))

fun reducedMotionFadeOut(): ExitTransition = fadeOut(animationSpec = tween(durationMillis = 100))

fun reducedMotionFadeTransform(): ContentTransform =
    reducedMotionFadeIn() togetherWith reducedMotionFadeOut()

@Composable
fun animateExpressiveColorAsState(
    targetValue: Color,
    label: String = "expressiveColor",
): State<Color> {
    val isReducedMotion = LocalReducedMotion.current
    return animateColorAsState(
        targetValue = targetValue,
        animationSpec = if (isReducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec(),
        label = label,
    )
}

fun Modifier.expressivePressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val isReducedMotion = LocalReducedMotion.current
    if (!enabled || isReducedMotion) return@composed this

    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expressivePressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun rememberExpressivePressCornerRadius(
    interactionSource: MutableInteractionSource,
    defaultRadius: Dp,
    pressedRadius: Dp,
    enabled: Boolean = true,
): State<Dp> {
    val isReducedMotion = LocalReducedMotion.current
    if (!enabled || isReducedMotion) {
        return rememberUpdatedState(defaultRadius)
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    return animateDpAsState(
        targetValue = if (isPressed) pressedRadius else defaultRadius,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expressivePressCornerRadius",
    )
}

@Immutable
data class PredictiveBackMotion(
    val progress: Float = 0f,
    val swipeEdge: Int = NavigationEvent.EDGE_NONE,
)

@Composable
fun rememberPredictiveBackMotion(
    state: NavigationEventState<out NavigationEventInfo>,
    isActive: Boolean,
): PredictiveBackMotion {
    val isReducedMotion = LocalReducedMotion.current
    val animatable = remember { Animatable(0f) }
    var lastSwipeEdge by remember { mutableIntStateOf(NavigationEvent.EDGE_NONE) }
    val cancelSpringSpec = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        )
    }

    val transitionState = state.transitionState
    LaunchedEffect(transitionState, isActive, isReducedMotion) {
        if (isReducedMotion) {
            animatable.snapTo(0f)
            return@LaunchedEffect
        }
        when (transitionState) {
            is NavigationEventTransitionState.InProgress -> {
                lastSwipeEdge = transitionState.latestEvent.swipeEdge
                animatable.snapTo(transitionState.latestEvent.progress.coerceIn(0f, 1f))
            }
            is NavigationEventTransitionState.Idle -> {
                if (isActive && animatable.value > 0f) {
                    animatable.animateTo(0f, cancelSpringSpec)
                }
            }
        }
    }

    LaunchedEffect(isActive) {
        if (isActive && transitionState is NavigationEventTransitionState.Idle) {
            animatable.snapTo(0f)
            lastSwipeEdge = NavigationEvent.EDGE_NONE
        }
    }

    if (isReducedMotion) {
        return PredictiveBackMotion(progress = 0f, swipeEdge = NavigationEvent.EDGE_NONE)
    }

    return when (transitionState) {
        is NavigationEventTransitionState.InProgress -> {
            val event = transitionState.latestEvent
            PredictiveBackMotion(
                progress = event.progress.coerceIn(0f, 1f),
                swipeEdge = event.swipeEdge,
            )
        }
        is NavigationEventTransitionState.Idle -> {
            PredictiveBackMotion(
                progress = animatable.value,
                swipeEdge = lastSwipeEdge,
            )
        }
    }
}

@Composable
fun rememberPredictiveBackMaxShiftDp(): Float {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    return remember(windowInfo.containerSize.width, density) {
        val widthDp = with(density) { windowInfo.containerSize.width.toDp() }
        (widthDp.value / 20f).coerceIn(16f, 44f)
    }
}

