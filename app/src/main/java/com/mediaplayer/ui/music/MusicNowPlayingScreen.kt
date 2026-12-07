package com.mediaplayer.ui.music

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mediaplayer.data.MediaItemModel
import com.mediaplayer.playback.MediaPlayerManager
import com.mediaplayer.ui.components.rememberDominantColors
import com.mediaplayer.ui.theme.LocalReducedMotion
import com.mediaplayer.ui.theme.animateExpressiveColorAsState
import com.mediaplayer.ui.theme.expressivePressScale
import com.mediaplayer.ui.theme.reducedMotionFadeTransform
import com.mediaplayer.ui.video.formatTimeMs
import com.mediaplayer.util.AppSettingsManager
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicNowPlayingScreen(
    playerManager: MediaPlayerManager,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
    isPitchBlack: Boolean = false,
) {
    val currentItem by playerManager.currentMediaItem.collectAsState()
    val isPlaying by playerManager.isPlaying.collectAsState()
    val repeatMode by playerManager.repeatMode.collectAsState()
    val shuffleMode by playerManager.shuffleMode.collectAsState()
    val playlist by playerManager.playlist.collectAsState()
    val currentIndex by playerManager.currentIndex.collectAsState()
    val playbackError by playerManager.playbackError.collectAsState()

    var showQueueSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // Dynamic color extraction with Palette + WCAG contrast guard
    val (dominantColor, rawAccentColor, _) = rememberDominantColors(currentItem?.artworkUri)
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val primaryThemeColor = MaterialTheme.colorScheme.primary
    val accentColor = remember(rawAccentColor, isLightTheme, primaryThemeColor) {
        val lum = rawAccentColor.luminance()
        when {
            !isLightTheme && lum < 0.25f -> {
                val lightened = lerp(rawAccentColor, Color.White, 0.45f)
                if (lightened.luminance() >= 0.28f) lightened else primaryThemeColor
            }
            isLightTheme && lum > 0.45f -> {
                val darkened = lerp(rawAccentColor, Color.Black, 0.35f)
                if (darkened.luminance() <= 0.40f) darkened else primaryThemeColor
            }
            else -> rawAccentColor
        }
    }
    val darkContrast = if (isLightTheme) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    val lightContrast = if (isLightTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
    val onAccentColor = if (accentColor.luminance() > 0.45f) darkContrast else lightContrast

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isPitchBlack && !isLightTheme) {
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerLowest,
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            dominantColor.copy(alpha = if (isLightTheme) 0.24f else 0.50f),
                            MaterialTheme.colorScheme.surfaceContainerLow,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                }
            )
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
    ) {
        val haptic = LocalHapticFeedback.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top App Bar: Collapse action & Screen Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                    if (playlist.isNotEmpty()) {
                        Text(
                            text = "Track ${currentIndex + 1} of ${playlist.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = { showQueueSheet = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cool Dynamic Music Thumbnail (Vinyl Record & Modern Cover Art with Smooth Animations)
            CoolMusicThumbnail(
                currentItem = currentItem,
                isPlaying = isPlaying,
                accentColor = accentColor,
                dominantColor = dominantColor,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Metadata: Title, Artist & Album
            val titleText = currentItem?.title?.ifEmpty { "Unknown Track" } ?: "No Track Selected"
            val artistText = currentItem?.artist?.ifEmpty { "Unknown Artist" } ?: "Select a song to play"
            val albumText = currentItem?.album?.ifEmpty { "" }

            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .basicMarquee()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (!albumText.isNullOrEmpty()) "$artistText • $albumText" else artistText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Hi-Fi & Audio Format Badges
            NowPlayingFormatBadges(
                playerManager = playerManager,
                currentItem = currentItem,
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Scrubber
            MusicScrubber(
                playerManager = playerManager,
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Playback Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle Mode
                val shuffleInteraction = remember { MutableInteractionSource() }
                val shuffleTint by animateExpressiveColorAsState(
                    targetValue = if (shuffleMode) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "shuffleTint"
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(
                            if (!shuffleMode) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
                        )
                        playerManager.toggleShuffle()
                    },
                    interactionSource = shuffleInteraction,
                    modifier = Modifier.expressivePressScale(shuffleInteraction, pressedScale = 0.88f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = shuffleTint
                    )
                }

                // Skip Previous
                val prevInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = { playerManager.skipPrevious() },
                    interactionSource = prevInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .expressivePressScale(prevInteraction, pressedScale = 0.88f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Play / Pause FAB (Expressive shape morph + press feedback)
                val isReducedMotion = LocalReducedMotion.current
                val fabInteraction = remember { MutableInteractionSource() }
                val isFabPressed by fabInteraction.collectIsPressedAsState()
                val fabShapeSpec = remember {
                    spring<androidx.compose.ui.unit.Dp>(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                }
                val fabCornerRadius by animateDpAsState(
                    targetValue = when {
                        isReducedMotion -> 36.dp
                        isFabPressed -> 20.dp
                        isPlaying -> 24.dp
                        else -> 36.dp
                    },
                    animationSpec = if (isReducedMotion) snap() else fabShapeSpec,
                    label = "nowPlayingFabCornerRadius"
                )
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .expressivePressScale(
                            interactionSource = fabInteraction,
                            pressedScale = 0.92f
                        )
                        .shadow(
                            elevation = if (isPlaying) 10.dp else 4.dp,
                            shape = RoundedCornerShape(fabCornerRadius),
                            ambientColor = accentColor.copy(alpha = 0.35f),
                            spotColor = accentColor.copy(alpha = 0.45f)
                        )
                        .clip(RoundedCornerShape(fabCornerRadius))
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { playerManager.playPause() },
                        interactionSource = fabInteraction,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val fabFadeIn = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                        val fabFadeOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                        val fabScaleIn = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                        val fabScaleOut = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                if (isReducedMotion) {
                                    reducedMotionFadeTransform()
                                } else {
                                    (fadeIn(fabFadeIn) + scaleIn(initialScale = 0.72f, animationSpec = fabScaleIn))
                                        .togetherWith(
                                            fadeOut(fabFadeOut) + scaleOut(targetScale = 0.72f, animationSpec = fabScaleOut)
                                        )
                                }
                            },
                            label = "nowPlayingFabIcon"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = onAccentColor,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }

                // Skip Next
                val nextInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = { playerManager.skipNext() },
                    interactionSource = nextInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .expressivePressScale(nextInteraction, pressedScale = 0.88f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Repeat Mode
                val repeatInteraction = remember { MutableInteractionSource() }
                val repeatTint by animateExpressiveColorAsState(
                    targetValue = if (repeatMode != Player.REPEAT_MODE_OFF) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "repeatTint"
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        playerManager.toggleRepeat()
                    },
                    interactionSource = repeatInteraction,
                    modifier = Modifier.expressivePressScale(repeatInteraction, pressedScale = 0.88f)
                ) {
                    Icon(
                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = repeatTint
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom Actions: Queue sheet button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val queueInteraction = remember { MutableInteractionSource() }
                TextButton(
                    onClick = { showQueueSheet = true },
                    interactionSource = queueInteraction,
                    modifier = Modifier.expressivePressScale(queueInteraction, pressedScale = 0.95f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Up Next (${playlist.size} tracks)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        if (playbackError != null) {
            AlertDialog(
                onDismissRequest = { playerManager.clearPlaybackError() },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                title = {
                    Text(
                        text = "Playback Error",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = playbackError ?: "Unable to play this audio stream.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            playerManager.clearPlaybackError()
                            playerManager.stop()
                            onCollapse()
                        }
                    ) {
                        Text("OK", color = accentColor, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { playerManager.retry() }) {
                        Text("Retry", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }

        // Up Next Queue Bottom Sheet
        if (showQueueSheet) {
            ModalBottomSheet(
                onDismissRequest = { showQueueSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Up Next Queue (${playlist.size} tracks)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { showQueueSheet = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        itemsIndexed(
                            items = playlist,
                            key = { index, track -> "${index}_${track.id}" },
                            contentType = { _, _ -> "queue_track" }
                        ) { index, track ->
                            val isCurrent = index == currentIndex
                            val rowTitleColor = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            val rowMetaColor = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        playerManager.playMedia(track, playlist)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = rowTitleColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} • ${formatTimeMs(track.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = rowMetaColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isCurrent) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Playing",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicScrubber(
    playerManager: MediaPlayerManager,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settingsManager = remember { AppSettingsManager(context.applicationContext) }
    var showRemainingTime by rememberSaveable { mutableStateOf(settingsManager.musicTimeViewRemaining) }

    val positionMs by playerManager.currentPositionMs.collectAsState()
    val durationMs by playerManager.durationMs.collectAsState()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    }

    val displayedPos = if (isDragging) (dragFraction * durationMs).toLong() else positionMs
    val remainingMs = (durationMs - displayedPos).coerceAtLeast(0L)

    Column(modifier = modifier.fillMaxWidth()) {
        // Timeline Seekbar
        Slider(
            value = currentFraction,
            onValueChange = { frac ->
                if (!isDragging) {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
                isDragging = true
                dragFraction = frac
            },
            onValueChangeFinished = {
                if (durationMs > 0) {
                    haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                    playerManager.seekTo((dragFraction * durationMs).toLong())
                }
                isDragging = false
            },
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Time labels row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        showRemainingTime = !showRemainingTime
                        settingsManager.musicTimeViewRemaining = showRemainingTime
                    }
            ) {
                Text(
                    text = formatTimeMs(displayedPos),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (isDragging) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Scrub: ${formatTimeMs(displayedPos)}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            val timeChipBg by animateExpressiveColorAsState(
                targetValue = if (showRemainingTime) accentColor.copy(alpha = 0.16f) else Color.Transparent,
                label = "musicTimeChipBg"
            )
            val timeChipBorder by animateExpressiveColorAsState(
                targetValue = if (showRemainingTime) accentColor.copy(alpha = 0.4f) else Color.Transparent,
                label = "musicTimeChipBorder"
            )
            val timeChipText by animateExpressiveColorAsState(
                targetValue = if (showRemainingTime) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "musicTimeChipText"
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = timeChipBg,
                border = BorderStroke(1.dp, timeChipBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        showRemainingTime = !showRemainingTime
                        settingsManager.musicTimeViewRemaining = showRemainingTime
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    val durationDisplay = if (showRemainingTime) {
                        "-${formatTimeMs(remainingMs)}"
                    } else {
                        formatTimeMs(durationMs)
                    }
                    Text(
                        text = durationDisplay,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (showRemainingTime) FontWeight.Bold else FontWeight.SemiBold,
                        color = timeChipText
                    )
                }
            }
        }
    }
}

/**
 * Animated 4-bar equalizer indicator that dances to live playback.
 */
@Composable
private fun EqualizerBars(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isReducedMotion = LocalReducedMotion.current
    if (isReducedMotion) {
        Row(
            modifier = modifier.height(18.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val staticLevels = remember { listOf(0.42f, 0.78f, 0.92f, 0.54f) }
            staticLevels.forEach { level ->
                EqualizerBarItem(
                    isPlaying = isPlaying,
                    color = color,
                    scaleProvider = { if (isPlaying) level else 0.22f }
                )
            }
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "eqAnim")
    val s1 by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.89f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "s1"
    )
    val s2 by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 0.33f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "s2"
    )
    val s3 by infiniteTransition.animateFloat(
        initialValue = 0.33f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(430, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "s3"
    )
    val s4 by infiniteTransition.animateFloat(
        initialValue = 0.67f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(610, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "s4"
    )

    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        EqualizerBarItem(isPlaying = isPlaying, color = color, scaleProvider = { s1 })
        EqualizerBarItem(isPlaying = isPlaying, color = color, scaleProvider = { s2 })
        EqualizerBarItem(isPlaying = isPlaying, color = color, scaleProvider = { s3 })
        EqualizerBarItem(isPlaying = isPlaying, color = color, scaleProvider = { s4 })
    }
}

@Composable
private fun EqualizerBarItem(
    isPlaying: Boolean,
    color: Color,
    scaleProvider: () -> Float
) {
    Box(
        modifier = Modifier
            .width(3.dp)
            .height(18.dp)
            .graphicsLayer {
                scaleY = if (isPlaying) scaleProvider() else 0.22f
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
            .clip(RoundedCornerShape(1.5.dp))
            .background(color)
    )
}

/**
 * Cool dynamic music thumbnail offering:
 * 1. Realistic spinning vinyl turntable disc with micro-grooves and reflective sheen.
 * 2. Animated breathing glow halo.
 * 3. Modern full cover art card mode (tap anywhere to toggle between Vinyl & Cover Art).
 * 4. Animated live equalizer badge in the corner.
 */
@Composable
fun CoolMusicThumbnail(
    currentItem: MediaItemModel?,
    isPlaying: Boolean,
    accentColor: Color,
    dominantColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val artUri = currentItem?.artworkUri
    val artworkRequest = remember(artUri, currentItem?.id) {
        artUri?.let { uri ->
            ImageRequest.Builder(appContext)
                .data(uri)
                .size(512, 512)
                .crossfade(true)
                .build()
        }
    }
    val isReducedMotion = LocalReducedMotion.current
    var isVinylMode by rememberSaveable { mutableStateOf(true) }
    var currentRotation by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, isReducedMotion) {
        if (isPlaying && !isReducedMotion) {
            var lastTime = android.os.SystemClock.uptimeMillis()
            while (isActive) {
                withFrameMillis { frameTime ->
                    val delta = (frameTime - lastTime).coerceIn(0L, 100L)
                    lastTime = frameTime
                    currentRotation = (currentRotation + (delta * 0.035f)) % 360f
                }
            }
        }
    }

    val nonBouncyFloatSpec = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }
    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying || isReducedMotion) 1.0f else 0.94f,
        animationSpec = if (isReducedMotion) snap() else nonBouncyFloatSpec,
        label = "artworkScale"
    )
    val thumbInteractionSource = remember { MutableInteractionSource() }
    val thumbHaptic = LocalHapticFeedback.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .sizeIn(maxWidth = 340.dp, maxHeight = 340.dp)
                .aspectRatio(1f)
                .expressivePressScale(
                    interactionSource = thumbInteractionSource,
                    pressedScale = 0.96f
                )
                .graphicsLayer {
                    scaleX = artworkScale
                    scaleY = artworkScale
                }
                .clickable(
                    interactionSource = thumbInteractionSource,
                    indication = null
                ) {
                    thumbHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    isVinylMode = !isVinylMode
                },
            contentAlignment = Alignment.Center
        ) {
            // Ambient Pulsing Glow Halo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accentColor.copy(alpha = if (isPlaying) 0.34f else 0.14f),
                                dominantColor.copy(alpha = 0.20f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            val modeFadeIn = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            val modeFadeOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            AnimatedContent(
                targetState = isVinylMode,
                transitionSpec = {
                    if (isReducedMotion) {
                        reducedMotionFadeTransform()
                    } else {
                        (fadeIn(modeFadeIn) + scaleIn(initialScale = 0.88f, animationSpec = nonBouncyFloatSpec))
                            .togetherWith(
                                fadeOut(modeFadeOut) + scaleOut(targetScale = 0.88f, animationSpec = nonBouncyFloatSpec)
                            )
                    }
                },
                label = "vinylCoverArtTransition"
            ) { vinylMode ->
                if (vinylMode) {
                    VinylDiscArtwork(
                        currentItem = currentItem,
                        artworkRequest = artworkRequest,
                        isPlaying = isPlaying,
                        currentRotationProvider = { currentRotation },
                        accentColor = accentColor,
                        dominantColor = dominantColor
                    )
                } else {
                    CoverArtCard(
                        currentItem = currentItem,
                        artworkRequest = artworkRequest,
                        isPlaying = isPlaying,
                        accentColor = accentColor,
                        dominantColor = dominantColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 32.dp) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaybackStatusBadge(
                    isPlaying = isPlaying,
                    accentColor = accentColor,
                    modifier = Modifier.heightIn(min = 28.dp)
                )
                ThumbnailModeBadge(
                    isVinylMode = isVinylMode,
                    onClick = {
                        thumbHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isVinylMode = !isVinylMode
                    },
                    modifier = Modifier.heightIn(min = 28.dp)
                )
            }
        }
    }
}

@Composable
private fun VinylDiscArtwork(
    currentItem: MediaItemModel?,
    artworkRequest: ImageRequest?,
    isPlaying: Boolean,
    currentRotationProvider: () -> Float,
    accentColor: Color,
    dominantColor: Color
) {
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val discSurface = if (isLightTheme) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surfaceContainerLowest
    val grooveColor = if (isLightTheme) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = if (isPlaying) 24.dp else 10.dp,
                shape = CircleShape,
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = accentColor.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .background(discSurface),
        contentAlignment = Alignment.Center
    ) {
        VinylGroovesCanvas(
            grooveColor = grooveColor,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = currentRotationProvider()
                }
        )

        VinylCenterLabel(
            currentItem = currentItem,
            artworkRequest = artworkRequest,
            currentRotationProvider = currentRotationProvider,
            accentColor = accentColor,
            dominantColor = dominantColor,
            discSurface = discSurface,
            grooveColor = grooveColor
        )
    }
}

@Composable
private fun VinylGroovesCanvas(
    grooveColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f

        for (i in 1..10) {
            val r = maxRadius * (0.50f + i * 0.046f)
            if (r < maxRadius - 6f) {
                drawCircle(
                    color = grooveColor.copy(alpha = if (i % 2 == 0) 0.055f else 0.025f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.3f)
                )
            }
        }

        drawArc(
            brush = Brush.radialGradient(
                listOf(grooveColor.copy(alpha = 0.09f), Color.Transparent),
                center = center,
                radius = maxRadius
            ),
            startAngle = 40f,
            sweepAngle = 45f,
            useCenter = true
        )
        drawArc(
            brush = Brush.radialGradient(
                listOf(grooveColor.copy(alpha = 0.09f), Color.Transparent),
                center = center,
                radius = maxRadius
            ),
            startAngle = 220f,
            sweepAngle = 45f,
            useCenter = true
        )
    }
}

@Composable
private fun VinylCenterLabel(
    currentItem: MediaItemModel?,
    artworkRequest: ImageRequest?,
    currentRotationProvider: () -> Float,
    accentColor: Color,
    dominantColor: Color,
    discSurface: Color,
    grooveColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize(0.48f)
            .clip(CircleShape)
            .border(2.5.dp, accentColor.copy(alpha = 0.7f), CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = currentRotationProvider()
                },
            contentAlignment = Alignment.Center
        ) {
            if (artworkRequest != null) {
                AsyncImage(
                    model = artworkRequest,
                    contentDescription = "Album Art",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.85f),
                                    dominantColor,
                                    discSurface
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = grooveColor,
                            modifier = Modifier.size(28.dp)
                        )
                        val labelText = currentItem?.title?.take(3)?.uppercase() ?: "MP"
                        Text(
                            text = labelText,
                            color = grooveColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(discSurface)
                .border(2.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
        )
    }
}

@Composable
private fun CoverArtCard(
    currentItem: MediaItemModel?,
    artworkRequest: ImageRequest?,
    isPlaying: Boolean,
    accentColor: Color,
    dominantColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = if (isPlaying) 22.dp else 10.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = accentColor.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (artworkRequest != null) {
            AsyncImage(
                model = artworkRequest,
                contentDescription = "Album Artwork",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            CoverArtFallbackPlaceholder(
                title = currentItem?.title ?: "Music Player",
                accentColor = accentColor,
                dominantColor = dominantColor
            )
        }
    }
}

@Composable
private fun CoverArtFallbackPlaceholder(
    title: String,
    accentColor: Color,
    dominantColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        accentColor.copy(alpha = 0.28f),
                        dominantColor.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(2.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(50.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ThumbnailModeBadge(
    isVinylMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isVinylMode) Icons.Rounded.Album else Icons.Rounded.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isVinylMode) "VINYL • TAP TO FLIP" else "COVER ART • TAP TO FLIP",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun PlaybackStatusBadge(
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            EqualizerBars(isPlaying = isPlaying, color = accentColor)
            Text(
                text = if (isPlaying) "PLAYING" else "PAUSED",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

@Composable
private fun NowPlayingFormatBadges(
    playerManager: MediaPlayerManager,
    currentItem: MediaItemModel?,
    accentColor: Color
) {
    val streamInfo by playerManager.audioStreamInfo.collectAsState()

    val effectiveSampleRate = streamInfo?.sampleRateHz?.takeIf { it > 0 }
        ?: currentItem?.sampleRate?.takeIf { it > 0 }
        ?: 44100
    val effectiveChannels = streamInfo?.channelCount?.takeIf { it > 0 }
        ?: currentItem?.channels?.takeIf { it > 0 }
        ?: 2
    val effectiveCodec = streamInfo?.codec?.takeIf { it.isNotBlank() }
        ?: currentItem?.codecBadge?.takeIf { it.isNotBlank() && it != "PCM Audio" }
        ?: currentItem?.mimeType?.substringAfterLast("/")?.removePrefix("x-")?.uppercase()
        ?: "AUDIO"
    val isHiRes = (currentItem?.bitDepth ?: 16) >= 24 ||
        effectiveSampleRate >= 48000 ||
        effectiveCodec.contains("FLAC", ignoreCase = true) ||
        effectiveCodec.contains("ALAC", ignoreCase = true) ||
        effectiveCodec.contains("DSD", ignoreCase = true) ||
        effectiveCodec.contains("Lossless", ignoreCase = true)

    val primaryBadge = if (isHiRes && !effectiveCodec.contains("Opus", ignoreCase = true)) {
        if (effectiveCodec.contains("Hi-Res", ignoreCase = true) || effectiveCodec.contains("Lossless", ignoreCase = true)) {
            effectiveCodec.uppercase()
        } else {
            "HI-RES • ${effectiveCodec.uppercase()}"
        }
    } else {
        effectiveCodec.uppercase()
    }

    val channelLabel = when (effectiveChannels) {
        1 -> "MONO"
        2 -> "STEREO"
        else -> "${effectiveChannels}CH"
    }
    val rateLabel = com.mediaplayer.util.AudioFormatUtils.formatSampleRate(effectiveSampleRate).uppercase()
    val bitrateBps = streamInfo?.bitrateBps ?: 0
    val formatText = if (bitrateBps >= 1000) {
        "$channelLabel • $rateLabel • ${bitrateBps / 1000} KBPS"
    } else {
        "$channelLabel • $rateLabel"
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = primaryBadge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Text(
                text = formatText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

