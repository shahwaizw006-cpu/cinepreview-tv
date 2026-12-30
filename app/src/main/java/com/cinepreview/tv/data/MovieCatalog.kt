package com.cinepreview.tv.data

import com.cinepreview.tv.R
import com.cinepreview.tv.model.CategoryRow
import com.cinepreview.tv.model.Movie

object MovieCatalog {

    val allMovies: List<Movie> = listOf(
        Movie(
            id = "sintel",
            title = "Sintel",
            tagline = "A relentless journey across ice and fire.",
            description = "A young wanderer searches the frozen wastes for a lost dragon companion, uncovering an ancient fortress guarded by myth and memory.",
            year = 2010,
            durationLabel = "15m",
            rating = "PG-13",
            matchScore = 98,
            qualityBadge = "4K HDR",
            genres = listOf("Fantasy", "Animation", "Adventure"),
            director = "Colin Levy",
            cast = listOf("Halina Reijn", "Thom Hoffman"),
            streamUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            previewUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            previewStartMs = 4_000L,
            backdropRes = R.drawable.movie_sintel,
            accentHex = 0xFFE11D48,
            isFeatured = true
        ),
        Movie(
            id = "tears-of-steel",
            title = "Tears of Steel",
            tagline = "Memories rewritten in glass and iron.",
            description = "In a rain-drenched future Amsterdam, a squad of fighters and scientists races to alter the past inside a towering bridge fortress before rogue machines take over.",
            year = 2012,
            durationLabel = "12m",
            rating = "PG-13",
            matchScore = 96,
            qualityBadge = "1080p",
            genres = listOf("Sci-Fi", "Action", "Drama"),
            director = "Ian Hubert",
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Rogier Schippers"),
            streamUrl = "https://test-streams.mux.dev/tos_ismc/main.m3u8",
            previewUrl = "https://content.jwplatform.com/manifests/vM7nH0Kl.m3u8",
            previewStartMs = 15_000L,
            backdropRes = R.drawable.movie_tears_of_steel,
            accentHex = 0xFF06B6D4,
            isFeatured = true
        ),
        Movie(
            id = "big-buck-bunny",
            title = "Big Buck Bunny",
            tagline = "Gentle giant. Unforgettable payback.",
            description = "When a trio of mischievous woodland bullies ruins a peaceful meadow morning, a good-natured giant rabbit crafts an elaborate comic revenge.",
            year = 2008,
            durationLabel = "10m",
            rating = "G",
            matchScore = 95,
            qualityBadge = "1080p ABR",
            genres = listOf("Animation", "Comedy", "Family"),
            director = "Sacha Goedegebure",
            cast = listOf("Blender Open Movie"),
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            previewUrl = "https://test-streams.mux.dev/test_001/stream.m3u8",
            previewStartMs = 12_000L,
            backdropRes = R.drawable.movie_big_buck_bunny,
            accentHex = 0xFFF59E0B,
            isFeatured = true
        ),
        Movie(
            id = "elephants-dream",
            title = "Elephants Dream",
            tagline = "Inside the endless clockwork labyrinth.",
            description = "Two travelers wander deep into a colossal, surreal machine cathedral where rusted gears, floating catwalks, and fragile trust bend reality itself.",
            year = 2006,
            durationLabel = "11m",
            rating = "PG",
            matchScore = 91,
            qualityBadge = "HD HLS",
            genres = listOf("Sci-Fi", "Animation", "Mystery"),
            director = "Bassam Kurdali",
            cast = listOf("Tygo Gernandt", "Cas Jansen"),
            streamUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
            previewUrl = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
            previewStartMs = 20_000L,
            backdropRes = R.drawable.movie_elephants_dream,
            accentHex = 0xFF8B5CF6,
            isFeatured = false
        ),
        Movie(
            id = "skate-4k",
            title = "Skate Phantom",
            tagline = "Gravity suspended at 1,000 frames a second.",
            description = "An ultra-crisp 4K slow-motion visual study capturing urban street skating, golden-hour concrete geometry, and fluid airborne precision.",
            year = 2024,
            durationLabel = "4m",
            rating = "G",
            matchScore = 93,
            qualityBadge = "4K UHD",
            genres = listOf("Documentary", "Sports", "Action"),
            director = "Vodobox Showcase",
            cast = listOf("Open 4K Test Cinema"),
            streamUrl = "https://sample.vodobox.net/skate_phantom_flex_4k/skate_phantom_flex_4k.m3u8",
            previewUrl = "https://sample.vodobox.net/skate_phantom_flex_4k/skate_phantom_flex_4k.m3u8",
            previewStartMs = 6_000L,
            backdropRes = R.drawable.movie_skate_4k,
            accentHex = 0xFFFB923C,
            isFeatured = true
        ),
        Movie(
            id = "horizon-hdr",
            title = "Aurora & Horizon",
            tagline = "A reference showcase in light and sound.",
            description = "Mastered in high dynamic range with multi-track spatial audio, this serene documentary sequence celebrates natural wonder and extreme contrast.",
            year = 2025,
            durationLabel = "6m",
            rating = "G",
            matchScore = 94,
            qualityBadge = "DV • ATMOS",
            genres = listOf("Documentary", "Adventure"),
            director = "Apple Reference Stream",
            cast = listOf("HDR Calibration Unit"),
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/adv_dv_atmos/main.m3u8",
            previewUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/adv_dv_atmos/main.m3u8",
            previewStartMs = 10_000L,
            backdropRes = R.drawable.movie_horizon_hdr,
            accentHex = 0xFF10B981,
            isFeatured = true
        ),
        Movie(
            id = "galactic-reel",
            title = "Behind the Galaxy",
            tagline = "Practical effects, starfields, and cinema craft.",
            description = "A rapid-cut convention production reel showcasing miniature spaceships, desert practical sets, and modern blockbuster filmmaking energy.",
            year = 2015,
            durationLabel = "4m",
            rating = "PG",
            matchScore = 92,
            qualityBadge = "1080p HLS",
            genres = listOf("Documentary", "Sci-Fi", "Action"),
            director = "Production Reel Archive",
            cast = listOf("Crew & Visual Artists"),
            streamUrl = "https://cdn.theoplayer.com/video/star_wars_episode_vii-the_force_awakens_official_comic-con_2015_reel_(2015)/index.m3u8",
            previewUrl = "https://cdn.theoplayer.com/video/star_wars_episode_vii-the_force_awakens_official_comic-con_2015_reel_(2015)/index.m3u8",
            previewStartMs = 12_000L,
            backdropRes = R.drawable.movie_tears_of_steel,
            accentHex = 0xFF3B82F6,
            isFeatured = false
        ),
        Movie(
            id = "coastal-bipbop",
            title = "Signal & Rhythm",
            tagline = "Precision adaptive streaming test reel.",
            description = "An fMP4 adaptive-bitrate reference stream built to verify frame-accurate switching, low-latency preview startup, and multi-track playback.",
            year = 2023,
            durationLabel = "30m",
            rating = "G",
            matchScore = 88,
            qualityBadge = "fMP4 ABR",
            genres = listOf("Documentary", "Mystery"),
            director = "Streaming Labs",
            cast = listOf("Adaptive Codec Suite"),
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            previewUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            previewStartMs = 8_000L,
            backdropRes = R.drawable.movie_horizon_hdr,
            accentHex = 0xFF6366F1,
            isFeatured = false
        )
    )

    val allGenres: List<String> = listOf("All") + allMovies
        .flatMap { it.genres }
        .distinct()
        .sorted()

    fun byId(id: String): Movie? = allMovies.firstOrNull { it.id == id }

    fun relatedMovies(movie: Movie): List<Movie> = allMovies
        .filter { it.id != movie.id }
        .sortedByDescending { candidate ->
            candidate.genres.count { it in movie.genres }
        }
        .take(5)

    fun buildHomeRows(continueWatching: List<Movie>): List<CategoryRow> {
        val rows = mutableListOf<CategoryRow>()

        if (continueWatching.isNotEmpty()) {
            rows += CategoryRow(
                id = "continue",
                title = "Continue Watching",
                movies = continueWatching
            )
        }

        rows += CategoryRow(
            id = "trending",
            title = "Trending on CinePreview",
            movies = listOfNotNull(
                byId("sintel"),
                byId("tears-of-steel"),
                byId("big-buck-bunny"),
                byId("skate-4k"),
                byId("horizon-hdr")
            )
        )

        rows += CategoryRow(
            id = "open-cinema",
            title = "Open-Source Animated & Sci-Fi",
            movies = listOfNotNull(
                byId("big-buck-bunny"),
                byId("elephants-dream"),
                byId("tears-of-steel"),
                byId("sintel"),
                byId("galactic-reel")
            )
        )

        rows += CategoryRow(
            id = "uhd-showcase",
            title = "4K HDR & Sound Showcases",
            movies = listOfNotNull(
                byId("horizon-hdr"),
                byId("skate-4k"),
                byId("coastal-bipbop"),
                byId("galactic-reel")
            )
        )

        return rows
    }
}
