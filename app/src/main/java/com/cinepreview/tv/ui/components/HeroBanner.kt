package com.cinepreview.tv.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.media3.common.Player
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.player.PreviewVideoSurface
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HeroBanner(
    movie: Movie,
    heroPlayer: Player,
    showHeroVideo: Boolean,
    isHeroVideoReady: Boolean,
    heroProgress: Float,
    isMuted: Boolean,
    hasResumeProgress: Boolean,
    onPlayClick: () -> Unit,
    onInfoClick: () -> Unit,
    onMuteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val videoAlpha by animateFloatAsState(
        targetValue = if (showHeroVideo && isHeroVideoReady) 1f else 0f,
        animationSpec = tween(durationMillis = 550),
        label = "heroVideoAlpha"
    )

    val pulseTransition = rememberInfiniteTransition(label = "previewPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
            .background(CinemaColors.Background)
    ) {
        // Crossfading backdrop artwork (instant fallback before first video frame)
        AnimatedContent(
            targetState = movie,
            transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(420)) },
            label = "heroBackdrop"
        ) { targetMovie ->
            Image(
                painter = painterResource(id = targetMovie.backdropRes),
                contentDescription = targetMovie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Live auto-preview video layer positioned cleanly across the hero canvas
        if (showHeroVideo) {
            PreviewVideoSurface(
                player = heroPlayer,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = videoAlpha }
            )
        }

        // Subtle brand color wash matching the focused movie
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(movie.accentHex).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        radius = 900f
                    )
                )
        )

        // Left-side directional scrim for crisp TV legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to CinemaColors.Background.copy(alpha = 0.96f),
                        0.38f to CinemaColors.Background.copy(alpha = 0.78f),
                        0.68f to CinemaColors.Background.copy(alpha = 0.25f),
                        1.0f to Color.Transparent
                    )
                )
        )

        // Bottom fade merging smoothly into the category rows
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to CinemaColors.Background.copy(alpha = 0.25f),
                        0.55f to Color.Transparent,
                        0.82f to CinemaColors.Background.copy(alpha = 0.78f),
                        1.0f to CinemaColors.Background
                    )
                )
        )

        // Live Preview indicator badge (top right)
        if (showHeroVideo) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 26.dp, end = 36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB30B0E17))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isHeroVideoReady) {
                                CinemaColors.AccentRed.copy(alpha = pulseAlpha)
                            } else {
                                CinemaColors.AccentAmber.copy(alpha = pulseAlpha)
                            }
                        )
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isHeroVideoReady) "LIVE PREVIEW" else "BUFFERING PREVIEW…",
                    color = CinemaColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Foreground movie details & primary D-pad actions
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.62f)
                .padding(start = 24.dp, bottom = 30.dp, end = 16.dp)
        ) {
            AnimatedContent(
                targetState = movie,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "heroCopy"
            ) { current ->
                Column {
                    // Metadata strip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${current.matchScore}% Match",
                            color = CinemaColors.MatchGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${current.year}",
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        MetaBadge(text = current.rating)
                        Text(
                            text = current.durationLabel,
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        MetaBadge(
                            text = current.qualityBadge,
                            borderColor = CinemaColors.AccentAmber.copy(alpha = 0.7f),
                            textColor = CinemaColors.AccentAmber
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = current.title,
                        color = CinemaColors.TextPrimary,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = current.tagline,
                        color = CinemaColors.AccentAmber,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = current.description,
                        color = CinemaColors.TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroActionButton(
                    label = if (hasResumeProgress) "Resume" else "Play",
                    icon = Icons.Rounded.PlayArrow,
                    isPrimary = true,
                    onClick = onPlayClick
                )
                HeroActionButton(
                    label = "More Info",
                    icon = Icons.Rounded.Info,
                    isPrimary = false,
                    onClick = onInfoClick
                )
                if (showHeroVideo) {
                    HeroIconPillButton(
                        icon = if (isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (isMuted) "Unmute Preview" else "Mute Preview",
                        label = if (isMuted) "Sound Off" else "Sound On",
                        onClick = onMuteToggle
                    )
                }
            }
        }

        // Thin live trailer progress line along bottom edge of hero
        if (showHeroVideo && isHeroVideoReady) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(heroProgress.coerceIn(0f, 1f))
                        .background(CinemaColors.AccentRed)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MetaBadge(
    text: String,
    borderColor: Color = Color.White.copy(alpha = 0.35f),
    textColor: Color = CinemaColors.TextSecondary
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, borderColor, RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeroActionButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    val bg = when {
        focused && isPrimary -> CinemaColors.AccentRed
        focused -> Color.White
        isPrimary -> Color.White
        else -> Color(0x881A2234)
    }
    val fg = when {
        focused && isPrimary -> Color.White
        focused -> Color(0xFF080A10)
        isPrimary -> Color(0xFF080A10)
        else -> Color.White
    }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = tween(140),
        label = "heroBtnScale"
    )

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .then(
                if (focused) {
                    Modifier.border(2.dp, Color.White, RoundedCornerShape(10.dp))
                } else if (!isPrimary) {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = fg,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeroIconPillButton(
    icon: ImageVector,
    contentDescription: String,
    label: String,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = tween(140),
        label = "muteBtnScale"
    )

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (focused) Color.White else Color(0x881A2234))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (focused) Color(0xFF080A10) else Color.White,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = if (focused) Color(0xFF080A10) else CinemaColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
