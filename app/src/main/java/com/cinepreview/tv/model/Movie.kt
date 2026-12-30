package com.cinepreview.tv.model

import androidx.annotation.DrawableRes

data class Movie(
    val id: String,
    val title: String,
    val tagline: String,
    val description: String,
    val year: Int,
    val durationLabel: String,
    val rating: String,
    val matchScore: Int,
    val qualityBadge: String,
    val genres: List<String>,
    val director: String,
    val cast: List<String>,
    val streamUrl: String,
    val previewUrl: String = streamUrl,
    val previewStartMs: Long = 8_000L,
    @DrawableRes val backdropRes: Int,
    val accentHex: Long,
    val isFeatured: Boolean = false
)

data class CategoryRow(
    val id: String,
    val title: String,
    val movies: List<Movie>
)

enum class PreviewMode(val label: String, val subtitle: String) {
    BOTH(
        label = "Hero + Inline Cards",
        subtitle = "Full-bleed hero trailer plus subtle live preview inside the focused card"
    ),
    HERO_ONLY(
        label = "Hero Banner Only",
        subtitle = "Classic TV style with a single muted trailer behind the top showcase"
    ),
    CARD_ONLY(
        label = "Inline Cards Only",
        subtitle = "Keep the hero backdrop static and preview directly inside focused tiles"
    ),
    OFF(
        label = "Off",
        subtitle = "Disable automatic video previews to save bandwidth"
    )
}

enum class PreviewDelayOption(val label: String, val delayMs: Long) {
    FAST("Instant (0.4s)", 400L),
    BALANCED("Balanced (0.7s)", 700L),
    RELAXED("Relaxed (1.2s)", 1200L)
}

data class PreviewSettings(
    val mode: PreviewMode = PreviewMode.BOTH,
    val delay: PreviewDelayOption = PreviewDelayOption.BALANCED,
    val startMuted: Boolean = true,
    val dataSaverCards: Boolean = true
)

sealed interface AppScreen {
    data object Home : AppScreen
    data object Search : AppScreen
    data object Watchlist : AppScreen
    data object Settings : AppScreen
    data class Detail(val movie: Movie) : AppScreen
    data class Player(val movie: Movie, val startPositionMs: Long = 0L) : AppScreen
}

enum class NavTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    WATCHLIST("Watchlist"),
    SETTINGS("Settings")
}
