package com.cinepreview.tv.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.cinepreview.tv.data.MovieCatalog
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.ui.components.MovieCard
import com.cinepreview.tv.ui.state.AppState
import com.cinepreview.tv.ui.theme.CinemaColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SearchScreen(
    appState: AppState,
    previewController: PreviewPlayerController,
    onOpenDetail: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val query = appState.searchQuery
    val genre = appState.selectedGenre
    var activeSlot by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query, genre) {
        MovieCatalog.allMovies.filter { movie ->
            val matchesGenre = genre == "All" || movie.genres.contains(genre)
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                movie.title.lowercase().contains(q) ||
                movie.description.lowercase().contains(q) ||
                movie.genres.any { it.lowercase().contains(q) } ||
                movie.director.lowercase().contains(q)
            matchesGenre && matchesQuery
        }
    }

    LaunchedEffect(Unit) {
        previewController.stopHero()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 28.dp, end = 32.dp, top = 30.dp, bottom = 20.dp)
    ) {
        Text(
            text = "Search & Discover",
            color = CinemaColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Filter by title, director, or genre — hover any result for a live auto-preview.",
            color = CinemaColors.TextMuted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(18.dp))

        // TV search bar
        var fieldFocused by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CinemaColors.SurfaceElevated)
                .border(
                    width = if (fieldFocused) 2.dp else 1.dp,
                    color = if (fieldFocused) Color.White else CinemaColors.BorderSubtle,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = CinemaColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Type movie title, genre, or creator…",
                        color = CinemaColors.TextMuted,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { appState.searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(CinemaColors.AccentRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { fieldFocused = it.isFocused }
                )
            }
            if (query.isNotEmpty()) {
                var clearFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (clearFocused) Color.White else Color.Transparent)
                        .onFocusChanged { clearFocused = it.isFocused }
                        .focusable()
                        .clickable { appState.searchQuery = "" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Clear search",
                        tint = if (clearFocused) Color.Black else CinemaColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Genre chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(MovieCatalog.allGenres, key = { it }) { item ->
                GenreChip(
                    label = item,
                    selected = genre == item,
                    onClick = { appState.selectedGenre = item }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No movies match \"$query\" in $genre.",
                    color = CinemaColors.TextMuted,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp, end = 12.dp)
            ) {
                items(filtered, key = { it.id }) { movie ->
                    val slotKey = "search_${movie.id}"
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

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun GenreChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                when {
                    focused -> Color.White
                    selected -> CinemaColors.AccentRed
                    else -> CinemaColors.SurfaceElevated
                }
            )
            .border(
                width = 1.dp,
                color = when {
                    focused -> Color.White
                    selected -> CinemaColors.AccentRed
                    else -> CinemaColors.BorderSubtle
                },
                shape = RoundedCornerShape(50)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = when {
                focused -> Color(0xFF080A10)
                selected -> Color.White
                else -> CinemaColors.TextSecondary
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
