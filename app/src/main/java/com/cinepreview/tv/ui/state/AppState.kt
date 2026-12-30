package com.cinepreview.tv.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.cinepreview.tv.data.MovieCatalog
import com.cinepreview.tv.model.AppScreen
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.NavTab
import com.cinepreview.tv.model.PreviewSettings

@Stable
class AppState {
    var activeTab by mutableStateOf(NavTab.HOME)
        private set

    var currentScreen by mutableStateOf<AppScreen>(AppScreen.Home)
        private set

    private val backStack = mutableStateListOf<AppScreen>()

    var settings by mutableStateOf(PreviewSettings())

    var isPreviewMuted by mutableStateOf(true)

    val watchlistIds = mutableStateListOf("sintel", "tears-of-steel", "horizon-hdr")

    // movieId -> fraction watched (0f..1f) and last position in ms
    val watchProgress = mutableStateMapOf<String, Float>().apply {
        put("big-buck-bunny", 0.34f)
        put("elephants-dream", 0.62f)
    }
    val resumePositionsMs = mutableStateMapOf<String, Long>().apply {
        put("big-buck-bunny", 195_000L)
        put("elephants-dream", 360_000L)
    }

    var searchQuery by mutableStateOf("")
    var selectedGenre by mutableStateOf("All")

    fun selectTab(tab: NavTab) {
        activeTab = tab
        backStack.clear()
        currentScreen = when (tab) {
            NavTab.HOME -> AppScreen.Home
            NavTab.SEARCH -> AppScreen.Search
            NavTab.WATCHLIST -> AppScreen.Watchlist
            NavTab.SETTINGS -> AppScreen.Settings
        }
    }

    fun openDetail(movie: Movie) {
        backStack.add(currentScreen)
        currentScreen = AppScreen.Detail(movie)
    }

    fun playMovie(movie: Movie, restart: Boolean = false) {
        backStack.add(currentScreen)
        val resumeMs = if (restart) 0L else (resumePositionsMs[movie.id] ?: 0L)
        currentScreen = AppScreen.Player(movie = movie, startPositionMs = resumeMs)
    }

    fun navigateBack(): Boolean {
        if (backStack.isEmpty()) {
            if (currentScreen !is AppScreen.Home) {
                selectTab(NavTab.HOME)
                return true
            }
            return false
        }
        val previous = backStack.removeAt(backStack.lastIndex)
        currentScreen = previous
        when (previous) {
            is AppScreen.Home -> activeTab = NavTab.HOME
            is AppScreen.Search -> activeTab = NavTab.SEARCH
            is AppScreen.Watchlist -> activeTab = NavTab.WATCHLIST
            is AppScreen.Settings -> activeTab = NavTab.SETTINGS
            else -> Unit
        }
        return true
    }

    fun toggleWatchlist(movieId: String) {
        if (watchlistIds.contains(movieId)) {
            watchlistIds.remove(movieId)
        } else {
            watchlistIds.add(0, movieId)
        }
    }

    fun isInWatchlist(movieId: String): Boolean = watchlistIds.contains(movieId)

    fun savePlaybackProgress(movieId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        val fraction = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        if (fraction > 0.02f) {
            watchProgress[movieId] = fraction
            resumePositionsMs[movieId] = if (fraction > 0.96f) 0L else positionMs
        }
    }

    fun clearHistory() {
        watchProgress.clear()
        resumePositionsMs.clear()
    }

    fun updateSettings(transform: (PreviewSettings) -> PreviewSettings) {
        val updated = transform(settings)
        val muteDefaultChanged = updated.startMuted != settings.startMuted
        settings = updated
        if (muteDefaultChanged) {
            isPreviewMuted = updated.startMuted
        }
    }

    fun toggleMute() {
        isPreviewMuted = !isPreviewMuted
    }

    fun watchlistMovies(): List<Movie> =
        watchlistIds.mapNotNull { id -> MovieCatalog.allMovies.firstOrNull { it.id == id } }

    fun continueWatchingMovies(): List<Movie> =
        watchProgress.entries
            .filter { it.value in 0.02f..0.96f }
            .mapNotNull { (id, _) -> MovieCatalog.allMovies.firstOrNull { it.id == id } }
}

@Composable
fun rememberAppState(): AppState = remember { AppState() }
