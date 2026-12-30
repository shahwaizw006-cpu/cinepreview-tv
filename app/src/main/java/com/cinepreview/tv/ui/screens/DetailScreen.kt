package com.cinepreview.tv.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.cinepreview.tv.data.MovieCatalog
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.player.PreviewVideoSurface
import com.cinepreview.tv.ui.components.MovieCard
import com.cinepreview.tv.ui.state.AppState
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailScreen(
    movie: Movie,
    appState: AppState,
    previewController: PreviewPlayerController,
    onBack: () -> Unit,
    onPlay: (Movie, Boolean) -> Unit,
    onSelectRelated: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val related = remember(movie.id) { MovieCatalog.relatedMovies(movie) }
    val inWatchlist = appState.isInWatchlist(movie.id)
    val resumeFraction = appState.watchProgress[movie.id] ?: 0f
    val showBackgroundPreview = appState.settings.mode != PreviewMode.OFF

    var activeRelatedSlot by remember { mutableStateOf<String?>(null) }
    val playRequester = remember { FocusRequester() }

    LaunchedEffect(movie.id, appState.settings, appState.isPreviewMuted) {
        previewController.requestHeroOnlyPreview(
            movie = movie,
            settings = appState.settings,
            muted = appState.isPreviewMuted
        )
    }

    LaunchedEffect(movie.id) {
        runCatching { playRequester.requestFocus() }
    }

    val videoAlpha by animateFloatAsState(
        targetValue = if (showBackgroundPreview &&
            previewController.isHeroVideoReady &&
            previewController.activeHeroMovieId == movie.id
        ) {
            1f
        } else {
            0f
        },
        animationSpec = tween(550),
        label = "detailVideoAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaColors.Background)
    ) {
        Image(
            painter = painterResource(id = movie.backdropRes),
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (showBackgroundPreview) {
            PreviewVideoSurface(
                player = previewController.heroPlayer,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoAlpha }
            )
        }

        // Rich dark cinema gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to CinemaColors.Background.copy(alpha = 0.96f),
                        0.46f to CinemaColors.Background.copy(alpha = 0.84f),
                        0.8f to CinemaColors.Background.copy(alpha = 0.35f),
                        1.0f to CinemaColors.Background.copy(alpha = 0.25f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to CinemaColors.Background.copy(alpha = 0.45f),
                        0.5f to Color.Transparent,
                        0.74f to CinemaColors.Background.copy(alpha = 0.92f),
                        1.0f to CinemaColors.Background
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 28.dp, bottom = 28.dp)
        ) {
            // Top back & audio bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailActionButton(
                    label = "Back",
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    isPrimary = false,
                    onClick = onBack
                )

                if (showBackgroundPreview) {
                    DetailActionButton(
                        label = if (appState.isPreviewMuted) "Unmute Trailer" else "Mute Trailer",
                        icon = if (appState.isPreviewMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        isPrimary = false,
                        onClick = { appState.toggleMute() }
                    )
                }
            }

            Spacer(Modifier.height(34.dp))

            // Primary details block
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .padding(horizontal = 42.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${movie.matchScore}% Match",
                        color = CinemaColors.MatchGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "${movie.year}", color = CinemaColors.TextSecondary, fontSize = 14.sp)
                    Text(text = movie.rating, color = CinemaColors.TextSecondary, fontSize = 14.sp)
                    Text(text = movie.durationLabel, color = CinemaColors.TextSecondary, fontSize = 14.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, CinemaColors.AccentAmber.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = movie.qualityBadge,
                            color = CinemaColors.AccentAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = movie.title,
                    color = CinemaColors.TextPrimary,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = movie.tagline,
                    color = CinemaColors.AccentAmber,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = movie.description,
                    color = CinemaColors.TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    maxLines = 3
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Director: ${movie.director}   •   Cast: ${movie.cast.joinToString(", ")}   •   ${movie.genres.joinToString(" / ")}",
                    color = CinemaColors.TextMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailActionButton(
                        label = if (resumeFraction > 0.02f) "Resume (${(resumeFraction * 100).toInt()}%)" else "Play Movie",
                        icon = Icons.Rounded.PlayArrow,
                        isPrimary = true,
                        onClick = { onPlay(movie, false) },
                        modifier = Modifier.focusRequester(playRequester)
                    )

                    if (resumeFraction > 0.02f) {
                        DetailActionButton(
                            label = "Restart",
                            icon = Icons.Rounded.Replay,
                            isPrimary = false,
                            onClick = { onPlay(movie, true) }
                        )
                    }

                    DetailActionButton(
                        label = if (inWatchlist) "In Watchlist" else "Add to Watchlist",
                        icon = if (inWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        isPrimary = false,
                        onClick = { appState.toggleWatchlist(movie.id) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Related movies strip with optional inline previews
            Text(
                text = "More Like This",
                color = CinemaColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 42.dp, vertical = 10.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 42.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(related, key = { it.id }) { item ->
                    val slotKey = "related_${item.id}"
                    MovieCard(
                        movie = item,
                        cardSlotKey = slotKey,
                        activeCardSlotKey = activeRelatedSlot,
                        cardPlayer = previewController.cardPlayer,
                        inlinePreviewEnabled = appState.settings.mode == PreviewMode.BOTH ||
                            appState.settings.mode == PreviewMode.CARD_ONLY,
                        isCardVideoReady = previewController.isCardVideoReady &&
                            previewController.activeCardMovieId == item.id,
                        cardPreviewProgress = previewController.cardProgress,
                        watchProgressFraction = appState.watchProgress[item.id] ?: 0f,
                        width = 216.dp,
                        onFocused = { m, key ->
                            activeRelatedSlot = key
                            previewController.requestPreview(
                                movie = m,
                                settings = appState.settings,
                                muted = appState.isPreviewMuted,
                                allowInlineCard = true
                            )
                        },
                        onClick = onSelectRelated
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailActionButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = tween(140),
        label = "detailBtnScale"
    )

    val bg = when {
        focused && isPrimary -> CinemaColors.AccentRed
        focused -> Color.White
        isPrimary -> Color.White
        else -> Color(0x99161D2E)
    }
    val fg = when {
        focused && isPrimary -> Color.White
        focused -> Color(0xFF080A10)
        isPrimary -> Color(0xFF080A10)
        else -> Color.White
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = fg,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
