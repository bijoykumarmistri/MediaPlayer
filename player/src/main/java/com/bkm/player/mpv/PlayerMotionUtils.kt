package com.bkm.player.mpv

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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.Dp

internal val LocalPlayerReducedMotion = staticCompositionLocalOf { false }

private fun readPlayerReducedMotionSetting(context: Context): Boolean {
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
internal fun rememberPlayerReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember(context) { mutableStateOf(readPlayerReducedMotionSetting(context)) }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = readPlayerReducedMotionSetting(context)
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

internal fun playerReducedMotionFadeIn(): EnterTransition =
    fadeIn(animationSpec = tween(durationMillis = 120))

internal fun playerReducedMotionFadeOut(): ExitTransition =
    fadeOut(animationSpec = tween(durationMillis = 100))

internal fun playerReducedMotionFadeTransform(): ContentTransform =
    playerReducedMotionFadeIn() togetherWith playerReducedMotionFadeOut()

@Composable
internal fun animatePlayerColorAsState(
    targetValue: Color,
    label: String = "playerColor",
): State<Color> {
    val isReducedMotion = LocalPlayerReducedMotion.current
    return animateColorAsState(
        targetValue = targetValue,
        animationSpec = if (isReducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec(),
        label = label,
    )
}

@Composable
internal fun rememberPlayerExpressivePressCornerRadius(
    interactionSource: MutableInteractionSource,
    defaultRadius: Dp,
    pressedRadius: Dp,
    enabled: Boolean = true,
): State<Dp> {
    val isReducedMotion = LocalPlayerReducedMotion.current
    if (!enabled || isReducedMotion) {
        return rememberUpdatedState(defaultRadius)
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    return animateDpAsState(
        targetValue = if (isPressed) pressedRadius else defaultRadius,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "playerExpressivePressCornerRadius",
    )
}

internal fun Modifier.playerExpressivePressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
): Modifier = composed {
    val isReducedMotion = LocalPlayerReducedMotion.current
    if (!enabled || isReducedMotion) return@composed this

    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "playerExpressivePressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
