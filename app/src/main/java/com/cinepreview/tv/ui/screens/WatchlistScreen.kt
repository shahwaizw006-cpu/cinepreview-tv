package com.cinepreview.tv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.ui.components.MovieCard
import com.cinepreview.tv.ui.state.AppState
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun WatchlistScreen(
    appState: AppState,
    previewController: PreviewPlayerController,
    onOpenDetail: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val watchlist = appState.watchlistMovies()
    val continueWatching = appState.continueWatchingMovies()
    var activeSlot by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        previewController.stopHero()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 28.dp, end = 32.dp, top = 30.dp, bottom = 20.dp)
    ) {
        Text(
            text = "My Watchlist",
            color = CinemaColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${watchlist.size} saved titles  •  ${continueWatching.size} in progress",
            color = CinemaColors.TextMuted,
            fontSize = 14.sp
        )

        if (continueWatching.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Continue Watching",
                color = CinemaColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 16.dp, top = 6.dp, bottom = 6.dp)
            ) {
                items(continueWatching, key = { "cw_${it.id}" }) { movie ->
                    val slotKey = "wl_cw_${movie.id}"
                    MovieCard(
                        movie = movie,
                        cardSlotKey = slotKey,
                        activeCardSlotKey = activeSlot,
                        cardPlayer = previewController.cardPlayer,
                        inlinePreviewEnabled = appState.settings.mode == PreviewMode.BOTH ||
                            appState.settings.mode == PreviewMode.CARD_ONLY,
                        isCardVideoReady = previewController.isCardVideoReady &&
                            previewController.activeCardMovieId == movie.id,
                        cardPreviewProgress = previewController.cardProgress,
                        watchProgressFraction = appState.watchProgress[movie.id] ?: 0f,
                        width = 236.dp,
                        onFocused = { m, key ->
                            activeSlot = key
                            previewController.requestPreview(
                                movie = m,
                                settings = appState.settings.copy(
                                    mode = if (appState.settings.mode == PreviewMode.OFF) {
                                        PreviewMode.OFF
                                    } else {
                                        PreviewMode.CARD_ONLY
                                    }
                                ),
                                muted = true,
                                allowInlineCard = true
                            )
                        },
                        onClick = onOpenDetail
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "Saved for Later",
            color = CinemaColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        if (watchlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Your watchlist is empty. Open any movie and choose Add to Watchlist.",
                    color = CinemaColors.TextMuted,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp, end = 12.dp)
            ) {
                items(watchlist, key = { "saved_${it.id}" }) { movie ->
                    val slotKey = "wl_saved_${movie.id}"
                    MovieCard(
                        movie = movie,
                        cardSlotKey = slotKey,
                        activeCardSlotKey = activeSlot,
                        cardPlayer = previewController.cardPlayer,
                        inlinePreviewEnabled = appState.settings.mode == PreviewMode.BOTH ||
                            appState.settings.mode == PreviewMode.CARD_ONLY,
                        isCardVideoReady = previewController.isCardVideoReady &&
                            previewController.activeCardMovieId == movie.id,
                        cardPreviewProgress = previewController.cardProgress,
                        watchProgressFraction = appState.watchProgress[movie.id] ?: 0f,
                        width = 260.dp,
                        onFocused = { m, key ->
                            activeSlot = key
                            previewController.requestPreview(
                                movie = m,
                                settings = appState.settings.copy(
                                    mode = if (appState.settings.mode == PreviewMode.OFF) {
                                        PreviewMode.OFF
                                    } else {
                                        PreviewMode.CARD_ONLY
                                    }
                                ),
                                muted = true,
                                allowInlineCard = true
                            )
                        },
                        onClick = onOpenDetail
                    )
                }
            }
        }
    }
}
