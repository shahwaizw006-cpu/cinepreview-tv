package com.cinepreview.tv.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.media3.common.Player
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.player.PreviewVideoSurface
import com.cinepreview.tv.ui.theme.CinemaColors

/**
 * 16:9 Android TV movie card with spring focus lift, glowing border,
 * and subtle inline video auto-preview when focused.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MovieCard(
    movie: Movie,
    cardSlotKey: String,
    activeCardSlotKey: String?,
    cardPlayer: Player,
    inlinePreviewEnabled: Boolean,
    isCardVideoReady: Boolean,
    cardPreviewProgress: Float,
    watchProgressFraction: Float = 0f,
    width: Dp = 232.dp,
    onFocused: (Movie, String) -> Unit,
    onClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val showInlineSlot = inlinePreviewEnabled && isFocused && activeCardSlotKey == cardSlotKey

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.09f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardScale"
    )

    // Subtle Ken Burns drift while focused and waiting for first live video frame
    val subtleZoomTransition = rememberInfiniteTransition(label = "cardAmbient")
    val kenBurnsScale by subtleZoomTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isFocused) 1.08f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenBurns"
    )
    val dotAlpha by subtleZoomTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    val videoAlpha by animateFloatAsState(
        targetValue = if (showInlineSlot && isCardVideoReady) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "inlineVideoAlpha"
    )

    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .width(width)
            .aspectRatio(16f / 9f)
            .zIndex(if (isFocused) 10f else 1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (isFocused) {
                    Modifier.shadow(
                        elevation = 20.dp,
                        shape = shape,
                        ambientColor = Color(movie.accentHex),
                        spotColor = Color(movie.accentHex)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(CinemaColors.SurfaceElevated)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
            .onFocusChanged { state ->
                isFocused = state.isFocused
                if (state.isFocused) {
                    onFocused(movie, cardSlotKey)
                }
            }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onClick(movie) }
            )
    ) {
        // Poster / Backdrop image with subtle ambient motion when focused
        Image(
            painter = painterResource(id = movie.backdropRes),
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (isFocused && videoAlpha < 0.99f) kenBurnsScale else 1f
                    scaleX = s
                    scaleY = s
                }
        )

        // Accent tint distinguishing showcase reels sharing base artwork
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(movie.accentHex).copy(alpha = if (movie.id == "galactic-reel" || movie.id == "coastal-bipbop") 0.30f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Subtle inline video preview layer (only mounted inside the single active focused card slot)
        if (showInlineSlot) {
            PreviewVideoSurface(
                player = cardPlayer,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoAlpha }
            )
        }

        // Bottom gradient scrim for readable card title
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.48f to Color.Transparent,
                        1.0f to Color(0xE6080A10)
                    )
                )
        )

        // Quality badge (top left)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xB3080A10))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = movie.qualityBadge,
                color = if (isFocused) CinemaColors.AccentAmber else CinemaColors.TextSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        // Subtle live inline preview indicator badge (top right)
        if (showInlineSlot) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC080A10))
                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCardVideoReady) {
                                CinemaColors.AccentRed.copy(alpha = dotAlpha)
                            } else {
                                CinemaColors.AccentAmber.copy(alpha = dotAlpha)
                            }
                        )
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isCardVideoReady) "PREVIEW" else "LOADING",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }
        }

        // Card title & micro metadata
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = if (watchProgressFraction > 0f || (showInlineSlot && isCardVideoReady)) 10.dp else 8.dp)
        ) {
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isFocused) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${movie.matchScore}%",
                        color = CinemaColors.MatchGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${movie.year} • ${movie.durationLabel}",
                        color = CinemaColors.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Bottom progress bar: shows live preview progress when inline video plays,
        // otherwise shows Continue Watching resume progress if available.
        val barFraction = when {
            showInlineSlot && isCardVideoReady -> cardPreviewProgress
            watchProgressFraction > 0.02f -> watchProgressFraction
            else -> 0f
        }
        if (barFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(barFraction.coerceIn(0f, 1f))
                        .background(
                            if (showInlineSlot && isCardVideoReady) {
                                CinemaColors.AccentAmber
                            } else {
                                CinemaColors.AccentRed
                            }
                        )
                )
            }
        }
    }
}
