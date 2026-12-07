package com.mediaplayer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mediaplayer.ui.theme.LocalReducedMotion
import com.mediaplayer.ui.theme.animateExpressiveColorAsState
import com.mediaplayer.ui.theme.expressivePressScale
import com.mediaplayer.ui.theme.rememberExpressivePressCornerRadius
import com.mediaplayer.util.AppSettingsManager

@Composable
fun VideoCustomizationDialog(
    settingsManager: AppSettingsManager,
    onDismiss: () -> Unit,
    onSettingsChanged: () -> Unit = {},
) {
    var defaultDecoder by remember { mutableStateOf(settingsManager.defaultDecoderMode) }
    var doubleTapSeek by remember { mutableIntStateOf(settingsManager.doubleTapSeekSeconds) }
    var autoResume by remember { mutableStateOf(settingsManager.autoResume) }
    var defaultResize by remember { mutableStateOf(settingsManager.defaultResizeMode) }

    var swipeGestures by remember { mutableStateOf(settingsManager.swipeGesturesEnabled) }
    var fastScrub by remember { mutableStateOf(settingsManager.fastScrubEnabled) }
    var hold2x by remember { mutableStateOf(settingsManager.hold2xSpeedEnabled) }

    var subtitleSize by remember { mutableIntStateOf(settingsManager.subtitleSize) }
    var subtitleColor by remember { mutableStateOf(settingsManager.subtitleColorHex) }

    var hideShortVideos by remember { mutableStateOf(settingsManager.hideShortVideos) }
    var highRefreshRate by remember { mutableStateOf(settingsManager.highRefreshRateEnabled) }
    var themeMode by remember { mutableStateOf(settingsManager.themeMode) }
    var pitchBlackTheme by remember { mutableStateOf(settingsManager.pitchBlackTheme) }
    var autoRotateVideo by remember { mutableStateOf(settingsManager.autoRotateVideo) }
    var autoPlayNextVideo by remember { mutableStateOf(settingsManager.autoPlayNextVideo) }
    var backgroundPlayback by remember { mutableStateOf(settingsManager.backgroundPlayback) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        MaterialExpressiveTheme(
            colorScheme = MaterialTheme.colorScheme,
            motionScheme = MotionScheme.standard(),
            shapes = MaterialTheme.shapes,
            typography = MaterialTheme.typography
        ) {
            Surface(
                modifier = Modifier
                    .safeDrawingPadding()
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.88f)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp)),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    // Header: Minimalist & Clean
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Settings List
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // SECTION 0: APPEARANCE
                        SettingsGroup(title = "APPEARANCE") {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(
                                    text = "Theme Mode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SegmentedBar(
                                    items = listOf("System", "Light", "Dark"),
                                    selectedItem = when (themeMode.uppercase()) {
                                        "LIGHT" -> "Light"
                                        "DARK" -> "Dark"
                                        else -> "System"
                                    },
                                ) { label ->
                                    val pref = label.uppercase()
                                    themeMode = pref
                                    settingsManager.themeMode = pref
                                    onSettingsChanged()
                                }
                            }

                            GroupDivider()

                            SettingsSwitchRow(
                                title = "Pitch Black Theme",
                                subtitle = "Pure OLED black surfaces in dark mode",
                                checked = pitchBlackTheme,
                                onCheckedChange = {
                                    pitchBlackTheme = it
                                    settingsManager.pitchBlackTheme = it
                                    onSettingsChanged()
                                }
                            )
                        }

                    // SECTION 1: PLAYBACK
                    SettingsGroup(title = "PLAYBACK") {
                        // Decoder Selector
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Decoder",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SegmentedBar(
                                items = listOf("HW+", "HW", "SW"),
                                selectedItem = defaultDecoder,
                            ) { mode ->
                                defaultDecoder = mode
                                settingsManager.defaultDecoderMode = mode
                                onSettingsChanged()
                            }
                        }

                        GroupDivider()

                        // Double Tap Seek
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Double-Tap Seek",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SegmentedBar(
                                items = listOf("5s", "10s", "15s", "30s"),
                                selectedItem = "${doubleTapSeek}s",
                            ) { item ->
                                val sec = item.removeSuffix("s").toIntOrNull() ?: 10
                                doubleTapSeek = sec
                                settingsManager.doubleTapSeekSeconds = sec
                                onSettingsChanged()
                            }
                        }

                        GroupDivider()

                        // Auto-Resume Switch
                        SettingsSwitchRow(
                            title = "Resume Playback",
                            subtitle = "Continue from previous position",
                            checked = autoResume,
                            onCheckedChange = {
                                autoResume = it
                                settingsManager.autoResume = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        // Auto-Rotate in Video Player
                        SettingsSwitchRow(
                            title = "Auto-Rotate in Player",
                            subtitle = "Rotate screen with device sensor during video playback",
                            checked = autoRotateVideo,
                            onCheckedChange = {
                                autoRotateVideo = it
                                settingsManager.autoRotateVideo = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        // Auto-Play Next Video
                        SettingsSwitchRow(
                            title = "Auto-Play Next Video",
                            subtitle = "Automatically play the next video in folder when finished",
                            checked = autoPlayNextVideo,
                            onCheckedChange = {
                                autoPlayNextVideo = it
                                settingsManager.autoPlayNextVideo = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        // Background Video Playback
                        SettingsSwitchRow(
                            title = "Background Video Playback",
                            subtitle = "Keep video audio playing when minimized",
                            checked = backgroundPlayback,
                            onCheckedChange = {
                                backgroundPlayback = it
                                settingsManager.backgroundPlayback = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        // Aspect Ratio
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Default Aspect Ratio",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SegmentedBar(
                                items = listOf("Fit", "Fill", "16:9", "4:3", "Stretch"),
                                selectedItem = when (defaultResize) {
                                    "CROP" -> "Fill"
                                    "16:9" -> "16:9"
                                    "4:3" -> "4:3"
                                    "STRETCH" -> "Stretch"
                                    else -> "Fit"
                                },
                            ) { label ->
                                val mode = when (label) {
                                    "Fill" -> "CROP"
                                    "16:9" -> "16:9"
                                    "4:3" -> "4:3"
                                    "Stretch" -> "STRETCH"
                                    else -> "FIT"
                                }
                                defaultResize = mode
                                settingsManager.defaultResizeMode = mode
                                onSettingsChanged()
                            }
                        }
                    }

                    // SECTION 2: GESTURES
                    SettingsGroup(title = "GESTURES") {
                        SettingsSwitchRow(
                            title = "Volume & Brightness",
                            subtitle = "Vertical swipe on screen edges",
                            checked = swipeGestures,
                            onCheckedChange = {
                                swipeGestures = it
                                settingsManager.swipeGesturesEnabled = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        SettingsSwitchRow(
                            title = "Horizontal Scrubbing",
                            subtitle = "Swipe sideways to seek",
                            checked = fastScrub,
                            onCheckedChange = {
                                fastScrub = it
                                settingsManager.fastScrubEnabled = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        SettingsSwitchRow(
                            title = "Hold for 2x Speed",
                            subtitle = "Touch and hold to speed up",
                            checked = hold2x,
                            onCheckedChange = {
                                hold2x = it
                                settingsManager.hold2xSpeedEnabled = it
                                onSettingsChanged()
                            }
                        )
                    }

                    // SECTION 3: SUBTITLES
                    SettingsGroup(title = "SUBTITLES") {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Size",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SegmentedBar(
                                items = listOf("Small", "Normal", "Large", "Huge"),
                                selectedItem = when (subtitleSize) {
                                    36 -> "Small"
                                    60 -> "Large"
                                    72 -> "Huge"
                                    else -> "Normal"
                                },
                            ) { label ->
                                val size = when (label) {
                                    "Small" -> 36
                                    "Large" -> 60
                                    "Huge" -> 72
                                    else -> 48
                                }
                                subtitleSize = size
                                settingsManager.subtitleSize = size
                                onSettingsChanged()
                            }
                        }

                        GroupDivider()

                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "Color",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "#FFFFFF" to ("White" to Color.White),
                                    "#FFFF00" to ("Yellow" to Color(0xFFFFEB3B)),
                                    "#00E5FF" to ("Cyan" to Color(0xFF00E5FF)),
                                    "#00E676" to ("Green" to Color(0xFF00E676))
                                ).forEach { (hex, pair) ->
                                    val (name, color) = pair
                                    val selected = subtitleColor.equals(hex, ignoreCase = true)
                                    val isWhiteColor = hex.equals("#FFFFFF", ignoreCase = true)

                                    val chipBg by animateExpressiveColorAsState(
                                        targetValue = when {
                                            selected && isWhiteColor && !isDark -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            selected -> color.copy(alpha = if (isDark) 0.18f else 0.22f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        label = "subtitleChipBg"
                                    )

                                    val chipBorder by animateExpressiveColorAsState(
                                        targetValue = when {
                                            selected && isWhiteColor && !isDark -> MaterialTheme.colorScheme.primary
                                            selected -> color
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                        label = "subtitleChipBorder"
                                    )

                                    val chipTextColor = MaterialTheme.colorScheme.let { scheme ->
                                        if (selected && isDark) color else scheme.onSurface
                                    }
                                    val chipInteraction = remember { MutableInteractionSource() }
                                    val chipCorner by rememberExpressivePressCornerRadius(
                                        interactionSource = chipInteraction,
                                        defaultRadius = 10.dp,
                                        pressedRadius = 15.dp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .expressivePressScale(chipInteraction, pressedScale = 0.94f)
                                            .clip(RoundedCornerShape(chipCorner))
                                            .background(chipBg)
                                            .border(
                                                1.dp,
                                                chipBorder,
                                                RoundedCornerShape(chipCorner)
                                            )
                                            .clickable(
                                                interactionSource = chipInteraction,
                                                indication = ripple()
                                            ) {
                                                subtitleColor = hex
                                                settingsManager.subtitleColorHex = hex
                                                onSettingsChanged()
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                                    .border(
                                                        1.dp,
                                                        if (isWhiteColor && !isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
                                                        else if (isWhiteColor) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                                        else Color.Transparent,
                                                        CircleShape
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                color = chipTextColor
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Compact Subtitle Preview (Intentional cinema scrim background for video subtitle preview)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.scrim)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                    .padding(vertical = 10.dp, horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val textColor = when (subtitleColor.uppercase()) {
                                    "#FFFF00" -> Color(0xFFFFEB3B)
                                    "#00E5FF" -> Color(0xFF00E5FF)
                                    "#00E676" -> Color(0xFF00E676)
                                    else -> Color.White
                                }
                                Text(
                                    text = "Preview Subtitle Text",
                                    color = textColor,
                                    fontSize = (subtitleSize * 0.32f).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // SECTION 4: LIBRARY & DISPLAY
                    SettingsGroup(title = "LIBRARY & DISPLAY") {
                        SettingsSwitchRow(
                            title = "Hide Short Videos",
                            subtitle = "Exclude clips under 30 seconds",
                            checked = hideShortVideos,
                            onCheckedChange = {
                                hideShortVideos = it
                                settingsManager.hideShortVideos = it
                                onSettingsChanged()
                            }
                        )

                        GroupDivider()

                        SettingsSwitchRow(
                            title = "High Refresh Rate",
                            subtitle = "Optimize smooth display refresh",
                            checked = highRefreshRate,
                            onCheckedChange = {
                                highRefreshRate = it
                                settingsManager.highRefreshRateEnabled = it
                                onSettingsChanged()
                            }
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val performToggle: (Boolean) -> Unit = { newValue ->
        haptic.performHapticFeedback(
            if (newValue) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
        )
        onCheckedChange(newValue)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { performToggle(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = performToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
private fun SegmentedBar(
    items: List<String>,
    selectedItem: String,
    onSelect: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isReducedMotion = LocalReducedMotion.current
    val colorSpec = if (isReducedMotion) snap() else MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        items.forEach { item ->
            val isSelected = item.equals(selectedItem, ignoreCase = true)
            val interactionSource = remember { MutableInteractionSource() }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                animationSpec = colorSpec,
                label = "segmentBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = colorSpec,
                label = "segmentBorder"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .expressivePressScale(interactionSource = interactionSource, pressedScale = 0.96f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .border(
                        1.dp,
                        borderColor,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            }
                            onSelect(item)
                        }
                    )
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
