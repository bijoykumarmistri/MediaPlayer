package com.mediaplayer.ui.video

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.StateFlow
import android.content.Context
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mediaplayer.data.MediaItemModel
import com.mediaplayer.ui.components.EmptyStateView
import com.mediaplayer.ui.components.PermissionOnboardingCard
import com.mediaplayer.ui.components.VideoFolderItem
import com.mediaplayer.ui.components.deduplicateLazyKeys
import com.mediaplayer.ui.components.formatFileSize
import com.mediaplayer.ui.components.formatFolderDuration
import com.mediaplayer.ui.components.shareMediaFiles
import com.mediaplayer.ui.theme.LocalReducedMotion
import com.mediaplayer.ui.theme.animateExpressiveColorAsState
import com.mediaplayer.ui.theme.expressivePressScale
import com.mediaplayer.ui.theme.reducedMotionFadeIn
import com.mediaplayer.ui.theme.reducedMotionFadeOut
import com.mediaplayer.ui.theme.reducedMotionFadeTransform
import com.mediaplayer.ui.theme.rememberExpressivePressCornerRadius
import com.mediaplayer.ui.theme.rememberPredictiveBackMaxShiftDp
import com.mediaplayer.ui.theme.rememberPredictiveBackMotion

fun cleanMovieDisplayTitle(rawTitle: String): Pair<String, String?> {
    var clean = rawTitle.replace(Regex("\\.(mp4|mkv|avi|mov|webm|flv|m4v|wmv)$", RegexOption.IGNORE_CASE), "")
    val yearRegex = Regex("[ ._(\\[](19\\d\\d|20\\d\\d)[ ._)\\]]?")
    val match = yearRegex.find(clean)
    val year = match?.groupValues?.getOrNull(1)

    if (match != null) {
        val titlePart = clean.substring(0, match.range.first)
            .replace(".", " ")
            .replace("_", " ")
            .trim()
        if (titlePart.isNotBlank()) {
            return Pair(titlePart, year)
        }
    }

    clean = clean.replace(".", " ").replace("_", " ").trim()
    return Pair(clean, null)
}

@Composable
fun InfoTextRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun FolderListItem(
    folder: VideoFolderItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current,
) {
    val appContext = remember(context) { context.applicationContext }
    val firstVideo = remember(folder.videos) { folder.videos.firstOrNull() }
    val imageRequest = remember(firstVideo?.artworkUri, firstVideo?.id) {
        if (firstVideo?.artworkUri != null) {
            ImageRequest.Builder(appContext)
                .data(firstVideo.artworkUri)
                .size(320, 200)
                .diskCacheKey("vthumb_${firstVideo.id}")
                .memoryCacheKey("vthumb_${firstVideo.id}")
                .crossfade(false)
                .build()
        } else null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val cardCorner by rememberExpressivePressCornerRadius(
        interactionSource = interactionSource,
        defaultRadius = 14.dp,
        pressedRadius = 18.dp
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cardCorner),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .expressivePressScale(interactionSource = interactionSource, pressedScale = 0.97f)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 16:9 Thumbnail Box with Scrim and Badges
            var hasRealArtwork by remember(firstVideo?.artworkUri, firstVideo?.id) { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 70.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                if (!hasRealArtwork) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        onSuccess = { state ->
                            hasRealArtwork = state.result.drawable is android.graphics.drawable.BitmapDrawable
                        },
                        onError = { hasRealArtwork = false },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (hasRealArtwork) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.14f),
                                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.54f)
                                        )
                                    )
                                )
                        )
                    }
                }

                // Duration badge at bottom-right
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = formatFolderDuration(folder.totalDurationMs),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // New items indicator badge
                if (folder.newCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${folder.newCount} NEW",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Right Column: Title, Path, Videos Count Pill
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = folder.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = folder.path,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${folder.videos.size} ${if (folder.videos.size == 1) "Video" else "Videos"}",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun FolderGridItem(
    folder: VideoFolderItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current
) {
    val appContext = remember(context) { context.applicationContext }
    val firstVideo = remember(folder.videos) { folder.videos.firstOrNull() }
    val imageRequest = remember(firstVideo?.artworkUri, firstVideo?.id) {
        if (firstVideo?.artworkUri != null) {
            ImageRequest.Builder(appContext)
                .data(firstVideo.artworkUri)
                .size(360, 220)
                .diskCacheKey("vthumb_${firstVideo.id}")
                .memoryCacheKey("vthumb_${firstVideo.id}")
                .crossfade(false)
                .build()
        } else null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val cardCorner by rememberExpressivePressCornerRadius(
        interactionSource = interactionSource,
        defaultRadius = 16.dp,
        pressedRadius = 22.dp
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cardCorner),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource = interactionSource, pressedScale = 0.97f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // 16:9 Thumbnail Banner
            var hasRealArtwork by remember(firstVideo?.artworkUri, firstVideo?.id) { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                if (!hasRealArtwork) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    )
                }
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        onSuccess = { state ->
                            hasRealArtwork = state.result.drawable is android.graphics.drawable.BitmapDrawable
                        },
                        onError = { hasRealArtwork = false },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (hasRealArtwork) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.20f),
                                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.54f)
                                        )
                                    )
                                )
                        )
                    }
                }

                // Top-Left Folder Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = folder.videos.size.toString(),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Top-Right New Count Badge
                if (folder.newCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${folder.newCount} NEW",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Bottom-Right Duration Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = formatFolderDuration(folder.totalDurationMs),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = folder.name,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = folder.path,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VideoCardItem(
    item: MediaItemModel,
    savedPositionMs: Long,
    isPlayed: Boolean,
    isPlaying: Boolean,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onShowOptions: () -> Unit,
    onDeleteClick: () -> Unit = {},
    onLongClick: () -> Unit = onDeleteClick,
    context: Context = LocalContext.current,
    recentThresholdEpochSec: Long = remember { (System.currentTimeMillis() / 1000L) - (14L * 24L * 3600L) }
) {
    val appContext = remember(context) { context.applicationContext }
    val imageRequest = remember(item.artworkUri, item.id) {
        ImageRequest.Builder(appContext)
            .data(item.artworkUri)
            .size(480, 270)
            .diskCacheKey("vthumb_${item.id}")
            .memoryCacheKey("vthumb_${item.id}")
            .crossfade(false)
            .build()
    }

    val isRecentlyAdded = item.dateAdded > 0 && item.dateAdded >= recentThresholdEpochSec
    val showNewBadge = !isPlayed && savedPositionMs == 0L && (item.isNew || isRecentlyAdded)
    val (cleanTitle, year) = remember(item.title) { cleanMovieDisplayTitle(item.title) }

    val cardInteractionSource = remember { MutableInteractionSource() }
    val cardCorner by rememberExpressivePressCornerRadius(
        interactionSource = cardInteractionSource,
        defaultRadius = 14.dp,
        pressedRadius = 20.dp
    )
    val cardBorderColor by animateExpressiveColorAsState(
        targetValue = if (isSelected || isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        label = "videoCardBorder"
    )
    val cardBgColor by animateExpressiveColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        label = "videoCardBg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource = cardInteractionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(cardCorner))
            .border(
                if (isSelected) 2.dp else 1.dp,
                cardBorderColor,
                RoundedCornerShape(cardCorner)
            )
            .combinedClickable(
                interactionSource = cardInteractionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(cardCorner),
        colors = CardDefaults.cardColors(containerColor = cardBgColor)
    ) {
        Column {
            VideoCardThumbnail(
                item = item,
                imageRequest = imageRequest,
                savedPositionMs = savedPositionMs,
                showNewBadge = showNewBadge,
                isPlaying = isPlaying,
                isSelected = isSelected,
                isSelectionMode = isSelectionMode
            )
            VideoCardBottomBar(
                cleanTitle = cleanTitle,
                year = year,
                durationMs = item.durationMs,
                sizeBytes = item.sizeBytes,
                savedPositionMs = savedPositionMs,
                onShowOptions = onShowOptions
            )
        }
    }
}

@Composable
private fun VideoCardThumbnail(
    item: MediaItemModel,
    imageRequest: ImageRequest,
    savedPositionMs: Long,
    showNewBadge: Boolean,
    isPlaying: Boolean,
    isSelected: Boolean,
    isSelectionMode: Boolean
) {
    val resBadge = remember(item.resolution) {
        when {
            item.resolution.contains("4K", ignoreCase = true) || item.resolution.contains("3840") -> "4K UHD"
            item.resolution.contains("1080", ignoreCase = true) -> "1080p FHD"
            item.resolution.isNotEmpty() -> item.resolution
            else -> "HD"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        if (item.artworkUri != null) {
            AsyncImage(
                model = imageRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Rounded.Movie, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
        }

        val isReducedMotion = LocalReducedMotion.current
        val selectionPopSpec = remember {
            spring<Float>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 3200f
            )
        }
        AnimatedVisibility(
            visible = isSelectionMode,
            enter = if (isReducedMotion) reducedMotionFadeIn() else fadeIn(tween(90)) + scaleIn(initialScale = 0.72f, animationSpec = selectionPopSpec),
            exit = if (isReducedMotion) reducedMotionFadeOut() else fadeOut(tween(90)) + scaleOut(targetScale = 0.72f, animationSpec = selectionPopSpec),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            VideoSelectionCheckbox(isSelected = isSelected)
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(text = resBadge, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }

        if (showNewBadge && !isSelectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = "NEW", color = MaterialTheme.colorScheme.onPrimary, fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = formatTimeMs(item.durationMs),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        if (savedPositionMs > 0 && item.durationMs > 0) {
            val progress = (savedPositionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun VideoCardBottomBar(
    cleanTitle: String,
    year: String?,
    durationMs: Long,
    sizeBytes: Long,
    savedPositionMs: Long,
    onShowOptions: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = cleanTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (year != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "($year)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (savedPositionMs > 0) {
                    "Resume ${formatTimeMs(savedPositionMs)} • ${formatFileSize(sizeBytes)}"
                } else {
                    "${formatFileSize(sizeBytes)} • ${formatTimeMs(durationMs)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (savedPositionMs > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onShowOptions,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun VideoSelectionCheckbox(
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val isReducedMotion = LocalReducedMotion.current
    val bgColor by animateExpressiveColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        label = "videoSelectionBg"
    )
    val borderColor by animateExpressiveColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "videoSelectionBorder"
    )
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val checkScaleSpec = remember {
            spring<Float>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 3200f
            )
        }
        AnimatedVisibility(
            visible = isSelected,
            enter = if (isReducedMotion) reducedMotionFadeIn() else scaleIn(initialScale = 0.5f, animationSpec = checkScaleSpec) + fadeIn(tween(80)),
            exit = if (isReducedMotion) reducedMotionFadeOut() else scaleOut(targetScale = 0.5f, animationSpec = checkScaleSpec) + fadeOut(tween(80))
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun VideoListItem(
    item: MediaItemModel,
    savedPositionMs: Long,
    isPlayed: Boolean,
    isPlaying: Boolean,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onShowOptions: () -> Unit,
    onDeleteClick: () -> Unit = {},
    onLongClick: () -> Unit = onDeleteClick,
    context: Context = LocalContext.current,
    recentThresholdEpochSec: Long = remember { System.currentTimeMillis() / 1000L - 14L * 24L * 3600L }
) {
    val appContext = remember(context) { context.applicationContext }
    val imageRequest = remember(item.artworkUri, item.id) {
        ImageRequest.Builder(appContext)
            .data(item.artworkUri)
            .size(320, 180)
            .diskCacheKey("vthumb_${item.id}")
            .memoryCacheKey("vthumb_${item.id}")
            .crossfade(false)
            .build()
    }

    val isRecentlyAdded = item.dateAdded > 0 && item.dateAdded >= recentThresholdEpochSec
    val showNewBadge = !isPlayed && savedPositionMs == 0L && (item.isNew || isRecentlyAdded)
    val (cleanTitle, year) = remember(item.title) { cleanMovieDisplayTitle(item.title) }

    val rowInteractionSource = remember { MutableInteractionSource() }
    val rowCorner by rememberExpressivePressCornerRadius(
        interactionSource = rowInteractionSource,
        defaultRadius = 14.dp,
        pressedRadius = 18.dp
    )
    val rowBgColor by animateExpressiveColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            isPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        label = "videoListRowBg"
    )
    val rowBorderColor by animateExpressiveColorAsState(
        targetValue = if (isSelected || isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        label = "videoListRowBorder"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource = rowInteractionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(rowCorner))
            .background(rowBgColor)
            .border(
                if (isSelected) 2.dp else 1.dp,
                rowBorderColor,
                RoundedCornerShape(rowCorner)
            )
            .combinedClickable(
                interactionSource = rowInteractionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VideoListThumbnail(
            item = item,
            imageRequest = imageRequest,
            savedPositionMs = savedPositionMs,
            showNewBadge = showNewBadge,
            isSelected = isSelected,
            isSelectionMode = isSelectionMode
        )

        Spacer(modifier = Modifier.width(12.dp))

        VideoListMetadataColumn(
            cleanTitle = cleanTitle,
            year = year,
            resolution = item.resolution,
            durationMs = item.durationMs,
            sizeBytes = item.sizeBytes,
            savedPositionMs = savedPositionMs,
            isPlaying = isPlaying,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onShowOptions,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun VideoListThumbnail(
    item: MediaItemModel,
    imageRequest: ImageRequest,
    savedPositionMs: Long,
    showNewBadge: Boolean,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false
) {
    val isReducedMotion = LocalReducedMotion.current
    Box(
        modifier = Modifier
            .size(100.dp, 60.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (item.artworkUri != null) {
            AsyncImage(
                model = imageRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Rounded.Movie, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(3.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = formatTimeMs(item.durationMs),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        if (showNewBadge && !isSelectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(text = "NEW", color = MaterialTheme.colorScheme.onPrimary, fontSize = 7.sp, fontWeight = FontWeight.Black)
            }
        }

        val selectionPopSpec = remember {
            spring<Float>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 3200f
            )
        }
        AnimatedVisibility(
            visible = isSelectionMode,
            enter = if (isReducedMotion) reducedMotionFadeIn() else fadeIn(tween(90)) + scaleIn(initialScale = 0.72f, animationSpec = selectionPopSpec),
            exit = if (isReducedMotion) reducedMotionFadeOut() else fadeOut(tween(90)) + scaleOut(targetScale = 0.72f, animationSpec = selectionPopSpec),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
        ) {
            VideoSelectionCheckbox(isSelected = isSelected)
        }

        if (savedPositionMs > 0 && item.durationMs > 0) {
            val progress = (savedPositionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun VideoListMetadataColumn(
    cleanTitle: String,
    year: String?,
    resolution: String,
    durationMs: Long,
    sizeBytes: Long,
    savedPositionMs: Long,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val resBadge = remember(resolution) {
        when {
            resolution.contains("4K", ignoreCase = true) || resolution.contains("3840") -> "4K UHD"
            resolution.contains("1080", ignoreCase = true) -> "1080p FHD"
            resolution.isNotEmpty() -> resolution
            else -> "HD"
        }
    }

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = cleanTitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (year != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "($year)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = resBadge,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (savedPositionMs > 0) {
                    "Resume ${formatTimeMs(savedPositionMs)} • ${formatFileSize(sizeBytes)}"
                } else {
                    "${formatFileSize(sizeBytes)} • ${formatTimeMs(durationMs)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (savedPositionMs > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VideoOptionsMenuDialog(
    video: MediaItemModel,
    savedPositionMs: Long,
    onPlay: () -> Unit,
    onPlayFromBeginning: () -> Unit,
    onShowDetails: () -> Unit,
    onRename: () -> Unit = {},
    onShare: () -> Unit,
    onStartSelection: () -> Unit = {},
    onDelete: () -> Unit,
    onMoveToVault: () -> Unit = {},
    onRemoveFromContinueWatching: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (savedPositionMs > 0) {
                    TextButton(
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text("Resume (${formatTimeMs(savedPositionMs)})", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                TextButton(
                    onClick = onPlayFromBeginning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Replay10, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.width(12.dp))
                        Text("Play from Beginning", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                if (savedPositionMs > 0 && onRemoveFromContinueWatching != null) {
                    TextButton(
                        onClick = onRemoveFromContinueWatching,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Text("Remove from Continue Watching", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                TextButton(
                    onClick = onShowDetails,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(12.dp))
                        Text("Video Details", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                TextButton(
                    onClick = onRename,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Rename File", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                TextButton(
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.width(12.dp))
                        Text("Share Video", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                TextButton(
                    onClick = onStartSelection,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Select File", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                TextButton(
                    onClick = onMoveToVault,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(12.dp))
                        Text("Hide in Privacy Vault", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text("Delete from Storage", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun <T> StateFlow<T>.currentSnapshot(): T = value

@Composable
private fun <T> StateFlow<T>.collectAsStateWhenVisible(isObscured: Boolean): State<T> {
    val state = remember(this) { mutableStateOf(currentSnapshot()) }
    LaunchedEffect(this, isObscured) {
        if (!isObscured) {
            collect { state.value = it }
        }
    }
    return state
}

@Composable
fun VideosTabScreen(
    videos: List<MediaItemModel>,
    isGridView: Boolean,
    openedFolder: VideoFolderItem?,
    onOpenFolder: (VideoFolderItem?) -> Unit,
    sortOrder: Int,
    playbackPositionsFlow: StateFlow<Map<Long, Long>>,
    playbackTimestampsFlow: StateFlow<Map<Long, Long>>,
    playedMediaIdsFlow: StateFlow<Set<Long>>,
    isPlayerObscured: Boolean = false,
    currentPlayingId: Long?,
    hasPermission: Boolean,
    onToggleView: () -> Unit,
    onPlayVideo: (MediaItemModel, List<MediaItemModel>, Long?) -> Unit,
    onRequestPermission: () -> Unit,
    onPickFiles: () -> Unit,
    onDeleteVideo: (MediaItemModel) -> Unit = {},
    onRenameVideo: (MediaItemModel) -> Unit = {},
    onMoveToVault: (MediaItemModel) -> Unit = {},
    searchQuery: String = "",
    selectedMediaItems: Set<MediaItemModel> = emptySet(),
    onToggleSelectItem: (MediaItemModel) -> Unit = {},
    onStartSelection: (MediaItemModel) -> Unit = {},
    onRemoveFromContinueWatching: (MediaItemModel) -> Unit = {},
    onClearAllContinueWatching: () -> Unit = {}
) {
    val context = LocalContext.current
    val recentThresholdEpochSec = remember { (System.currentTimeMillis() / 1000L) - (14L * 24L * 3600L) }

    // Freeze library history observation while full-screen/PiP video player covers the tab
    val playbackPositions by playbackPositionsFlow.collectAsStateWhenVisible(isPlayerObscured)
    val playbackTimestamps by playbackTimestampsFlow.collectAsStateWhenVisible(isPlayerObscured)
    val playedMediaIds by playedMediaIdsFlow.collectAsStateWhenVisible(isPlayerObscured)

    var selectedVideoForDetails by remember { mutableStateOf<MediaItemModel?>(null) }
    var selectedVideoForOptions by remember { mutableStateOf<MediaItemModel?>(null) }

    // Predictive back gesture when a folder is opened (yields when multi-selection, player overlay, or tab switch is active)
    val folderBackState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    val folderBackMotion = rememberPredictiveBackMotion(
        state = folderBackState,
        isActive = openedFolder != null
    )
    NavigationBackHandler(
        state = folderBackState,
        isBackEnabled = openedFolder != null && selectedMediaItems.isEmpty() && !isPlayerObscured,
        onBackCompleted = { onOpenFolder(null) }
    )

    val continueWatchingVideos = remember(videos, playbackPositions, playbackTimestamps, searchQuery) {
        if (searchQuery.isNotBlank()) emptyList()
        else videos.asSequence()
            .distinctBy { it.id }
            .mapNotNull { video ->
                val pos = playbackPositions[video.id] ?: 0L
                val isInProgress = pos > 3000L && (video.durationMs <= 0L || pos < (video.durationMs * 0.92).toLong())
                if (isInProgress) {
                    Triple(video, pos, playbackTimestamps[video.id] ?: 0L)
                } else {
                    null
                }
            }.sortedByDescending { it.third }.take(10).toList()
    }

    // Group videos by folder name & path
    val folderItems = remember(videos, searchQuery, playbackPositions, playedMediaIds, recentThresholdEpochSec) {
        val grouped = videos.groupBy { video ->
            val name = video.folderName.ifEmpty { "Videos" }
            val path = video.folderPath.ifEmpty { "/storage/emulated/0" }
            name to path
        }
        grouped.map { (key, vList) ->
            val (name, path) = key
            val totalDuration = vList.sumOf { it.durationMs }
            val newCount = vList.count { v ->
                val pos = playbackPositions[v.id] ?: 0L
                val isPlayed = playedMediaIds.contains(v.id) || pos > 0
                val isRecent = v.dateAdded > 0 && v.dateAdded >= recentThresholdEpochSec
                !isPlayed && pos == 0L && (v.isNew || isRecent)
            }
            VideoFolderItem(
                name = name,
                path = path,
                videos = vList,
                totalDurationMs = totalDuration,
                newCount = newCount
            )
        }.filter { folder ->
            searchQuery.isBlank() ||
                folder.name.contains(searchQuery, ignoreCase = true) ||
                folder.path.contains(searchQuery, ignoreCase = true) ||
                folder.videos.any { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }

    val isReducedMotion = LocalReducedMotion.current
    val maxBackShiftDp = rememberPredictiveBackMaxShiftDp()
    val slideInSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val slideOutSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    val fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    AnimatedContent(
        targetState = openedFolder,
        transitionSpec = {
            if (isReducedMotion) {
                reducedMotionFadeTransform()
            } else if (targetState != null) {
                (slideInHorizontally(slideInSpec) { it / 3 } + fadeIn(fadeInSpec)).togetherWith(
                    slideOutHorizontally(slideOutSpec) { -it / 3 } + fadeOut(fadeOutSpec)
                )
            } else {
                val exitSign = if (folderBackMotion.swipeEdge == NavigationEvent.EDGE_RIGHT) -1 else 1
                (slideInHorizontally(slideInSpec) { -exitSign * (it / 3) } + fadeIn(fadeInSpec)).togetherWith(
                    slideOutHorizontally(slideOutSpec) { exitSign * (it / 3) } + fadeOut(fadeOutSpec)
                )
            }
        },
        label = "FolderNavigationTransition"
    ) { currentFolder ->
        if (currentFolder != null) {
            val backProgress = folderBackMotion.progress
            val folderBackScale = 1f - (backProgress * 0.06f)
            val folderBackCorners = (backProgress * 22f).dp
            val folderShiftDp = when (folderBackMotion.swipeEdge) {
                NavigationEvent.EDGE_LEFT -> backProgress * maxBackShiftDp
                NavigationEvent.EDGE_RIGHT -> -backProgress * maxBackShiftDp
                else -> 0f
            }.dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (!isReducedMotion && backProgress > 0f) {
                            scaleX = folderBackScale
                            scaleY = folderBackScale
                            translationX = folderShiftDp.toPx()
                            if (folderBackCorners > 0.dp) {
                                clip = true
                                shape = RoundedCornerShape(folderBackCorners)
                            }
                        }
                    }
            ) {
                VideosOpenedFolderContent(
                    folder = currentFolder,
                    isGridView = isGridView,
                    sortOrder = sortOrder,
                    playbackPositions = playbackPositions,
                    playedMediaIds = playedMediaIds,
                    currentPlayingId = currentPlayingId,
                    selectedMediaItems = selectedMediaItems,
                    recentThresholdEpochSec = recentThresholdEpochSec,
                    onPlayVideo = onPlayVideo,
                    onPickFiles = onPickFiles,
                    onShowOptions = { selectedVideoForOptions = it },
                    onDeleteVideo = onDeleteVideo,
                    onToggleSelectItem = onToggleSelectItem,
                    onStartSelection = onStartSelection,
                    context = context
                )
            }
        } else {
            VideosHomeContent(
                hasPermission = hasPermission,
                continueWatchingVideos = continueWatchingVideos,
                folderItems = folderItems,
                isGridView = isGridView,
                currentPlayingId = currentPlayingId,
                onRequestPermission = onRequestPermission,
                onPickFiles = onPickFiles,
                onToggleView = onToggleView,
                onOpenFolder = onOpenFolder,
                onPlayVideo = onPlayVideo,
                onLongClickContinueVideo = { selectedVideoForOptions = it },
                onRemoveFromContinueWatching = onRemoveFromContinueWatching,
                onClearAllContinueWatching = onClearAllContinueWatching,
                context = context
            )
        }
    }

    // Video Details Dialog
    if (selectedVideoForDetails != null) {
        val video = selectedVideoForDetails!!
        AlertDialog(
            onDismissRequest = { selectedVideoForDetails = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Video Details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    InfoTextRow("Title", video.title)
                    InfoTextRow("Folder", video.folderName.ifEmpty { "Videos" })
                    InfoTextRow("Resolution", video.resolution.ifEmpty { "HD (1080p)" })
                    InfoTextRow("Duration", formatTimeMs(video.durationMs))
                    InfoTextRow("File Size", formatFileSize(video.sizeBytes))
                    InfoTextRow("Audio", if (video.sampleRate >= 48000) "Hi-Res Audio (${video.sampleRate / 1000} kHz)" else "Standard Audio (44.1 kHz)")
                    InfoTextRow("Location", video.uri.toString())
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedVideoForDetails = null }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    // Hoisted Video Options Dialog (Single instance across entire screen)
    selectedVideoForOptions?.let { video ->
        val pos = playbackPositions[video.id] ?: 0L
        val currentPlaylist = openedFolder?.videos?.let { folderVids ->
            sortVideosList(folderVids, sortOrder)
        } ?: videos
        VideoOptionsMenuDialog(
            video = video,
            savedPositionMs = pos,
            onPlay = {
                selectedVideoForOptions = null
                onPlayVideo(video, currentPlaylist, null)
            },
            onPlayFromBeginning = {
                selectedVideoForOptions = null
                onPlayVideo(video, currentPlaylist, 0L)
            },
            onShowDetails = {
                selectedVideoForOptions = null
                selectedVideoForDetails = video
            },
            onRename = {
                selectedVideoForOptions = null
                onRenameVideo(video)
            },
            onShare = {
                selectedVideoForOptions = null
                shareMediaFiles(context, listOf(video))
            },
            onStartSelection = {
                selectedVideoForOptions = null
                onStartSelection(video)
            },
            onDelete = {
                selectedVideoForOptions = null
                onDeleteVideo(video)
            },
            onMoveToVault = {
                selectedVideoForOptions = null
                onMoveToVault(video)
            },
            onRemoveFromContinueWatching = if (pos > 0) {
                {
                    selectedVideoForOptions = null
                    onRemoveFromContinueWatching(video)
                }
            } else null,
            onDismiss = { selectedVideoForOptions = null }
        )
    }
}

@Composable
private fun VideosOpenedFolderContent(
    folder: VideoFolderItem,
    isGridView: Boolean,
    sortOrder: Int,
    playbackPositions: Map<Long, Long>,
    playedMediaIds: Set<Long>,
    currentPlayingId: Long?,
    selectedMediaItems: Set<MediaItemModel>,
    recentThresholdEpochSec: Long,
    onPlayVideo: (MediaItemModel, List<MediaItemModel>, Long?) -> Unit,
    onPickFiles: () -> Unit,
    onShowOptions: (MediaItemModel) -> Unit,
    onDeleteVideo: (MediaItemModel) -> Unit,
    onToggleSelectItem: (MediaItemModel) -> Unit,
    onStartSelection: (MediaItemModel) -> Unit,
    context: Context
) {
    val sortedFolderVideos = remember(folder.videos, sortOrder) {
        sortVideosList(folder.videos, sortOrder)
    }
    val videoKeys = remember(sortedFolderVideos) {
        deduplicateLazyKeys(sortedFolderVideos) { it.id }
    }
    val isSelectionMode = selectedMediaItems.isNotEmpty()

    val isReducedMotion = LocalReducedMotion.current
    val viewFadeIn = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val viewFadeOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = Pair(sortedFolderVideos.isEmpty(), isGridView),
            transitionSpec = {
                if (isReducedMotion) {
                    reducedMotionFadeTransform()
                } else {
                    fadeIn(viewFadeIn) togetherWith fadeOut(viewFadeOut)
                }
            },
            label = "VideosOpenedFolderContentView"
        ) { (isEmpty, gridMode) ->
            if (isEmpty) {
                EmptyStateView(
                    title = "No videos in this folder",
                    subtitle = "Pick files from storage or choose another folder.",
                    onAction = onPickFiles
                )
            } else if (gridMode) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = sortedFolderVideos,
                        key = { index, _ -> videoKeys[index] },
                        contentType = { _, _ -> "video_grid_card" }
                    ) { _, video ->
                        val pos = playbackPositions[video.id] ?: 0L
                        val isPlayed = playedMediaIds.contains(video.id) || pos > 0
                        val isSelected = selectedMediaItems.contains(video)
                        VideoCardItem(
                            item = video,
                            savedPositionMs = pos,
                            isPlayed = isPlayed,
                            isPlaying = currentPlayingId == video.id,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onClick = {
                                if (isSelectionMode) onToggleSelectItem(video)
                                else onPlayVideo(video, sortedFolderVideos, null)
                            },
                            onShowOptions = { onShowOptions(video) },
                            onDeleteClick = { onDeleteVideo(video) },
                            onLongClick = { onStartSelection(video) },
                            context = context,
                            recentThresholdEpochSec = recentThresholdEpochSec
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = sortedFolderVideos,
                        key = { index, _ -> videoKeys[index] },
                        contentType = { _, _ -> "video_list_card" }
                    ) { _, video ->
                        val pos = playbackPositions[video.id] ?: 0L
                        val isPlayed = playedMediaIds.contains(video.id) || pos > 0
                        val isSelected = selectedMediaItems.contains(video)
                        VideoListItem(
                            item = video,
                            savedPositionMs = pos,
                            isPlayed = isPlayed,
                            isPlaying = currentPlayingId == video.id,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onClick = {
                                if (isSelectionMode) onToggleSelectItem(video)
                                else onPlayVideo(video, sortedFolderVideos, null)
                            },
                            onShowOptions = { onShowOptions(video) },
                            onDeleteClick = { onDeleteVideo(video) },
                            onLongClick = { onStartSelection(video) },
                            context = context,
                            recentThresholdEpochSec = recentThresholdEpochSec
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideosHomeContent(
    hasPermission: Boolean,
    continueWatchingVideos: List<Triple<MediaItemModel, Long, Long>>,
    folderItems: List<VideoFolderItem>,
    isGridView: Boolean,
    currentPlayingId: Long?,
    onRequestPermission: () -> Unit,
    onPickFiles: () -> Unit,
    onToggleView: () -> Unit,
    onOpenFolder: (VideoFolderItem) -> Unit,
    onPlayVideo: (MediaItemModel, List<MediaItemModel>, Long?) -> Unit,
    onLongClickContinueVideo: (MediaItemModel) -> Unit,
    onRemoveFromContinueWatching: (MediaItemModel) -> Unit,
    onClearAllContinueWatching: () -> Unit,
    context: Context
) {
    val isReducedMotion = LocalReducedMotion.current
    val homeFadeIn = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val homeFadeOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isReducedMotion) Modifier
                else Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
            )
    ) {
        AnimatedVisibility(
            visible = !hasPermission,
            enter = if (isReducedMotion) reducedMotionFadeIn() else expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeIn(homeFadeIn),
            exit = if (isReducedMotion) reducedMotionFadeOut() else shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(homeFadeOut)
        ) {
            PermissionOnboardingCard(
                onRequestPermission = onRequestPermission,
                onPickFiles = onPickFiles
            )
        }

        AnimatedVisibility(
            visible = continueWatchingVideos.isNotEmpty(),
            enter = if (isReducedMotion) reducedMotionFadeIn() else expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(homeFadeIn),
            exit = if (isReducedMotion) reducedMotionFadeOut() else shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(homeFadeOut)
        ) {
            ContinueWatchingSection(
                items = continueWatchingVideos,
                currentPlayingId = currentPlayingId,
                onPlayVideo = { video ->
                    val folderName = video.folderName.ifEmpty { "Videos" }
                    val folderPlaylist = folderItems.firstOrNull { it.name == folderName }?.videos ?: listOf(video)
                    onPlayVideo(video, folderPlaylist, null)
                },
                onLongClickVideo = onLongClickContinueVideo,
                onRemoveVideo = onRemoveFromContinueWatching,
                onClearAll = onClearAllContinueWatching
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Folders (${folderItems.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(
                onClick = onToggleView,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = "Toggle Grid/List",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        val folderKeys = remember(folderItems) {
            deduplicateLazyKeys(folderItems) { "${it.path}/${it.name}" }
        }
        AnimatedContent(
            targetState = Pair(folderItems.isEmpty(), isGridView),
            transitionSpec = {
                if (isReducedMotion) {
                    reducedMotionFadeTransform()
                } else {
                    fadeIn(homeFadeIn) togetherWith fadeOut(homeFadeOut)
                }
            },
            label = "VideosHomeFolderView"
        ) { (isEmpty, gridMode) ->
            if (isEmpty) {
                EmptyStateView(
                    title = "No video folders found",
                    subtitle = "Pick files from storage or connect a USB OTG drive to start playing.",
                    onAction = onPickFiles
                )
            } else if (gridMode) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = folderItems,
                        key = { index, _ -> folderKeys[index] },
                        contentType = { _, _ -> "folder_grid_card" }
                    ) { _, folder ->
                        FolderGridItem(
                            folder = folder,
                            onClick = { onOpenFolder(folder) },
                            context = context
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = folderItems,
                        key = { index, _ -> folderKeys[index] },
                        contentType = { _, _ -> "folder_list_card" }
                    ) { _, folder ->
                        FolderListItem(
                            folder = folder,
                            onClick = { onOpenFolder(folder) },
                            context = context
                        )
                    }
                }
            }
        }
    }
}

private fun sortVideosList(videos: List<MediaItemModel>, sortOrder: Int): List<MediaItemModel> {
    return when (sortOrder) {
        1 -> videos.sortedBy { it.title.lowercase() }
        2 -> videos.sortedByDescending { it.sizeBytes }
        3 -> videos.sortedByDescending { it.durationMs }
        else -> videos
    }
}

@Composable
private fun ContinueWatchingSection(
    items: List<Triple<MediaItemModel, Long, Long>>,
    currentPlayingId: Long?,
    onPlayVideo: (MediaItemModel) -> Unit,
    onLongClickVideo: (MediaItemModel) -> Unit,
    onRemoveVideo: (MediaItemModel) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    var showClearAllConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Continue Watching",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            TextButton(
                onClick = { showClearAllConfirmDialog = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Clear All",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showClearAllConfirmDialog) {
            val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
            AlertDialog(
                onDismissRequest = { showClearAllConfirmDialog = false },
                title = { Text("Clear Continue Watching?") },
                text = { Text("Are you sure you want to remove all items from your continue watching history?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.Confirm)
                            showClearAllConfirmDialog = false
                            onClearAll()
                        }
                    ) {
                        Text("Clear", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearAllConfirmDialog = false }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        }

        val cwKeys = remember(items) {
            deduplicateLazyKeys(items) { (video, _, _) -> "cw_${video.id}" }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = items,
                key = { index, _ -> cwKeys[index] },
                contentType = { _, _ -> "continue_watching_card" }
            ) { _, (video, posMs, _) ->
                val isPlaying = currentPlayingId == video.id
                val (cleanTitle, _) = remember(video.title) { cleanMovieDisplayTitle(video.title) }
                val appContext = remember(context) { context.applicationContext }
                val imageRequest = remember(video.artworkUri, video.id) {
                    ImageRequest.Builder(appContext)
                        .data(video.artworkUri)
                        .size(360, 200)
                        .diskCacheKey("vthumb_${video.id}")
                        .memoryCacheKey("vthumb_${video.id}")
                        .crossfade(false)
                        .build()
                }

                val cwInteractionSource = remember { MutableInteractionSource() }
                val cwCorner by rememberExpressivePressCornerRadius(
                    interactionSource = cwInteractionSource,
                    defaultRadius = 14.dp,
                    pressedRadius = 20.dp
                )
                val cwBorderColor by animateExpressiveColorAsState(
                    targetValue = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    label = "cwCardBorder"
                )
                Card(
                    modifier = Modifier
                        .width(168.dp)
                        .expressivePressScale(interactionSource = cwInteractionSource, pressedScale = 0.96f)
                        .clip(RoundedCornerShape(cwCorner))
                        .border(
                            1.dp,
                            cwBorderColor,
                            RoundedCornerShape(cwCorner)
                        )
                        .combinedClickable(
                            interactionSource = cwInteractionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onPlayVideo(video) },
                            onLongClick = { onLongClickVideo(video) }
                        ),
                    shape = RoundedCornerShape(cwCorner),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            if (video.artworkUri != null) {
                                AsyncImage(
                                    model = imageRequest,
                                    contentDescription = cleanTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Movie,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Resume",
                                    tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = { onRemoveVideo(video) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove from Continue Watching",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            if (video.durationMs > posMs) {
                                val remainingMs = (video.durationMs - posMs).coerceAtLeast(0L)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${formatTimeMs(remainingMs)} left",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (video.durationMs > 0) {
                                val progress = (posMs.toFloat() / video.durationMs.toFloat()).coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .align(Alignment.BottomCenter),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Text(
                                text = cleanTitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Resume ${formatTimeMs(posMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
