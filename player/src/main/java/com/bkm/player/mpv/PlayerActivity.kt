package com.bkm.player.mpv

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private val PlayerFallbackDarkScheme = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBAC8DB),
    onSecondary = Color(0xFF243140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD6E4F7),
    tertiary = Color(0xFFD6BEE5),
    onTertiary = Color(0xFF3B2948),
    tertiaryContainer = Color(0xFF524060),
    onTertiaryContainer = Color(0xFFF2DAFF),
    background = Color(0xFF101318),
    onBackground = Color(0xFFE1E2E9),
    surface = Color(0xFF101318),
    onSurface = Color(0xFFE1E2E9),
    surfaceVariant = Color(0xFF42474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    surfaceDim = Color(0xFF101318),
    surfaceBright = Color(0xFF36393E),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF272A2F),
    surfaceContainerHighest = Color(0xFF32353A),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF42474E),
)

private val PlayerExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Full-screen immersive host activity for [VideoPlayerScreen].
 * Also accepts an incoming `ACTION_VIEW` video URI when launched from a file manager.
 */
class PlayerActivity : ComponentActivity() {

    private val playerViewModel: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enterImmersiveFullscreen()

        intent?.data?.let { incomingUri ->
            playerViewModel.openDocument(this, incomingUri)
        }

        setContent {
            val context = LocalContext.current
            val pitchBlack = context.getSharedPreferences("app_settings_customization", MODE_PRIVATE)
                .getBoolean("pref_pitch_black_theme", false)
            val baseScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                PlayerFallbackDarkScheme
            }
            val colorScheme = if (pitchBlack) {
                baseScheme.copy(
                    background = Color(0xFF000000),
                    surface = Color(0xFF000000),
                    surfaceDim = Color(0xFF000000),
                    surfaceBright = Color(0xFF14151A),
                    surfaceVariant = Color(0xFF121318),
                    surfaceContainerLowest = Color(0xFF000000),
                    surfaceContainerLow = Color(0xFF060709),
                    surfaceContainer = Color(0xFF0B0C10),
                    surfaceContainerHigh = Color(0xFF121318),
                    surfaceContainerHighest = Color(0xFF1B1C22),
                    outlineVariant = Color(0xFF242630)
                )
            } else {
                baseScheme
            }
            val reducedMotion = rememberPlayerReducedMotion()
            CompositionLocalProvider(LocalPlayerReducedMotion provides reducedMotion) {
                MaterialExpressiveTheme(
                    colorScheme = colorScheme,
                    motionScheme = MotionScheme.standard(),
                    shapes = PlayerExpressiveShapes
                ) {
                    VideoPlayerScreen(viewModel = playerViewModel)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveFullscreen()
        }
    }

    private fun enterImmersiveFullscreen() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }
}
