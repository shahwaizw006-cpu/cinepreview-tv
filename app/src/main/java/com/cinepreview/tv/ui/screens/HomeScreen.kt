package com.cinepreview.tv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.cinepreview.tv.data.MovieCatalog
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.ui.components.HeroBanner
import com.cinepreview.tv.ui.components.MovieCard
import com.cinepreview.tv.ui.state.AppState
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    appState: AppState,
    previewController: PreviewPlayerController,
    onOpenDetail: (Movie) -> Unit,
    onPlayMovie: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(appState.watchProgress.toMap()) {
        MovieCatalog.buildHomeRows(appState.continueWatchingMovies())
    }

    var focusedMovie by remember { mutableStateOf(MovieCatalog.allMovies.first()) }
    var focusedCardSlotKey by remember { mutableStateOf<String?>(null) }

    val firstCardRequester = remember { FocusRequester() }

    val settings = appState.settings
    val showHeroVideo = settings.mode == PreviewMode.BOTH || settings.mode == PreviewMode.HERO_ONLY
    val showCardVideo = settings.mode == PreviewMode.BOTH || settings.mode == PreviewMode.CARD_ONLY

    // Initial hero preview and live re-trigger whenever user changes settings or mute state
    LaunchedEffect(focusedMovie.id, focusedCardSlotKey, settings, appState.isPreviewMuted) {
        previewController.requestPreview(
            movie = focusedMovie,
            settings = settings,
            muted = appState.isPreviewMuted,
            allowInlineCard = focusedCardSlotKey != null
        )
    }

    // Request initial focus on the very first movie card for instant D-pad browsing
    LaunchedEffect(Unit) {
        runCatching { firstCardRequester.requestFocus() }
    }

    Column(modifier = modifier.fillMaxSize()) {
        HeroBanner(
            movie = focusedMovie,
            heroPlayer = previewController.heroPlayer,
            showHeroVideo = showHeroVideo,
            isHeroVideoReady = previewController.isHeroVideoReady &&
                previewController.activeHeroMovieId == focusedMovie.id,
            heroProgress = previewController.heroProgress,
            isMuted = appState.isPreviewMuted,
            hasResumeProgress = (appState.watchProgress[focusedMovie.id] ?: 0f) > 0.02f,
            onPlayClick = { onPlayMovie(focusedMovie) },
            onInfoClick = { onOpenDetail(focusedMovie) },
            onMuteToggle = { appState.toggleMute() }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            itemsIndexed(
                items = rows,
                key = { _, row -> row.id }
            ) { rowIndex, row ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = row.title,
                        color = CinemaColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, bottom = 10.dp)
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRestorer(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(
                            items = row.movies,
                            key = { _, movie -> "${row.id}_${movie.id}" }
                        ) { cardIndex, movie ->
                            val slotKey = "${row.id}_${movie.id}"
                            val cardModifier = if (rowIndex == 0 && cardIndex == 0) {
                                Modifier.focusRequester(firstCardRequester)
                            } else {
                                Modifier
                            }

                            MovieCard(
                                movie = movie,
                                cardSlotKey = slotKey,
                                activeCardSlotKey = focusedCardSlotKey,
                                cardPlayer = previewController.cardPlayer,
                                inlinePreviewEnabled = showCardVideo,
                                isCardVideoReady = previewController.isCardVideoReady &&
                                    previewController.activeCardMovieId == movie.id,
                                cardPreviewProgress = previewController.cardProgress,
                                watchProgressFraction = appState.watchProgress[movie.id] ?: 0f,
                                onFocused = { m, key ->
                                    focusedMovie = m
                                    focusedCardSlotKey = key
                                },
                                onClick = { selected -> onOpenDetail(selected) },
                                modifier = cardModifier
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
