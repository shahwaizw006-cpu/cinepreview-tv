package com.cinepreview.tv.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.cinepreview.tv.model.PreviewDelayOption
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.ui.state.AppState
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsScreen(
    appState: AppState,
    previewController: PreviewPlayerController,
    modifier: Modifier = Modifier
) {
    val settings = appState.settings
    var historyClearedMessage by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        previewController.stopAll()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 28.dp, end = 48.dp, top = 30.dp, bottom = 36.dp)
    ) {
        Text(
            text = "Preview & Playback Settings",
            color = CinemaColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tune how automatic trailer previews behave while browsing with your TV remote.",
            color = CinemaColors.TextMuted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(26.dp))

        // Preview Mode
        SectionHeader("Automatic Preview Mode")
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PreviewMode.entries.forEach { mode ->
                SettingsChoiceRow(
                    title = mode.label,
                    subtitle = mode.subtitle,
                    selected = settings.mode == mode,
                    onClick = {
                        appState.updateSettings { it.copy(mode = mode) }
                    }
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        // Autoplay Delay
        SectionHeader("Focus Delay Before Autoplay")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PreviewDelayOption.entries.forEach { option ->
                OptionPill(
                    label = option.label,
                    selected = settings.delay == option,
                    onClick = { appState.updateSettings { it.copy(delay = option) } }
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        // Toggle preferences
        SectionHeader("Audio & Bandwidth")
        Spacer(Modifier.height(10.dp))
        SettingsChoiceRow(
            title = if (settings.startMuted) "Start Previews Muted (Recommended)" else "Start Previews With Sound",
            subtitle = "You can always toggle audio on the Hero Banner using the Sound button or the Menu/Mute remote key.",
            selected = settings.startMuted,
            trailingLabel = if (settings.startMuted) "MUTED" else "AUDIO ON",
            onClick = { appState.updateSettings { it.copy(startMuted = !it.startMuted) } }
        )
        Spacer(Modifier.height(10.dp))
        SettingsChoiceRow(
            title = "Card Preview Data Saver (360p/480p Cap)",
            subtitle = "Limits bitrate on inline card previews so low-power TV boxes stay smooth and avoid decoder stutter.",
            selected = settings.dataSaverCards,
            trailingLabel = if (settings.dataSaverCards) "ON" else "OFF",
            onClick = { appState.updateSettings { it.copy(dataSaverCards = !it.dataSaverCards) } }
        )

        Spacer(Modifier.height(26.dp))

        SectionHeader("Library & History")
        Spacer(Modifier.height(10.dp))
        SettingsChoiceRow(
            title = "Clear Continue Watching History",
            subtitle = if (historyClearedMessage) {
                "Watch progress has been reset."
            } else {
                "Removes saved playback positions across all movies."
            },
            selected = false,
            trailingLabel = if (historyClearedMessage) "CLEARED" else "RESET",
            onClick = {
                appState.clearHistory()
                historyClearedMessage = true
            }
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = CinemaColors.AccentAmber,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsChoiceRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    trailingLabel: String? = null,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    focused -> Color(0xFF222C42)
                    selected -> Color(0x28E50914)
                    else -> CinemaColors.Surface
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Color.White
                    selected -> CinemaColors.AccentRed.copy(alpha = 0.7f)
                    else -> CinemaColors.BorderSubtle
                },
                shape = RoundedCornerShape(14.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CinemaColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = CinemaColors.TextMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
        Spacer(Modifier.width(18.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    when {
                        selected -> CinemaColors.AccentRed
                        focused -> Color.White
                        else -> CinemaColors.SurfaceElevated
                    }
                )
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = trailingLabel ?: if (selected) "ACTIVE" else "SELECT",
                color = when {
                    selected -> Color.White
                    focused -> Color(0xFF080A10)
                    else -> CinemaColors.TextSecondary
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun OptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    focused -> Color.White
                    selected -> CinemaColors.AccentRed
                    else -> CinemaColors.Surface
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Color.White
                    selected -> CinemaColors.AccentRed
                    else -> CinemaColors.BorderSubtle
                },
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            color = when {
                focused -> Color(0xFF080A10)
                selected -> Color.White
                else -> CinemaColors.TextSecondary
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
