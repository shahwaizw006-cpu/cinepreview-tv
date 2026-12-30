package com.cinepreview.tv.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.cinepreview.tv.model.Movie
import com.cinepreview.tv.model.PreviewMode
import com.cinepreview.tv.model.PreviewSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Coordinates automatic trailer previews across both the Hero Banner and
 * the single currently focused inline card.
 *
 * Uses two bounded ExoPlayer instances at most:
 * - [heroPlayer]: Full-bleed background showcase player (respects mute toggle).
 * - [cardPlayer]: Lightweight muted inline preview player capped at 480p / low bitrate
 *   when data saver is enabled, avoiding decoder exhaustion on Android TV boxes.
 */
@OptIn(UnstableApi::class)
@Stable
class PreviewPlayerController(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var heroDebounceJob: Job? = null
    private var cardDebounceJob: Job? = null
    private var progressJob: Job? = null

    private var currentHeroMovieId: String? = null
    private var currentCardMovieId: String? = null
    private var currentDataSaver: Boolean = true
    private var isForegroundPaused: Boolean = false

    val heroPlayer: ExoPlayer = createPreviewPlayer(maxWidth = 1920, maxHeight = 1080, isCard = false)
    val cardPlayer: ExoPlayer = createPreviewPlayer(maxWidth = 854, maxHeight = 480, isCard = true)

    var activeHeroMovieId by mutableStateOf<String?>(null)
        private set
    var isHeroVideoReady by mutableStateOf(false)
        private set
    var heroError by mutableStateOf(false)
        private set
    var heroProgress by mutableFloatStateOf(0f)
        private set

    var activeCardMovieId by mutableStateOf<String?>(null)
        private set
    var isCardVideoReady by mutableStateOf(false)
        private set
    var cardProgress by mutableFloatStateOf(0f)
        private set

    private val heroListener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            isHeroVideoReady = true
            heroError = false
        }

        override fun onPlayerError(error: PlaybackException) {
            isHeroVideoReady = false
            heroError = true
        }
    }

    private val cardListener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            isCardVideoReady = true
        }

        override fun onPlayerError(error: PlaybackException) {
            isCardVideoReady = false
        }
    }

    init {
        heroPlayer.addListener(heroListener)
        cardPlayer.addListener(cardListener)
        startProgressTicker()
    }

    private fun createPreviewPlayer(
        maxWidth: Int,
        maxHeight: Int,
        isCard: Boolean
    ): ExoPlayer {
        val trackSelector = DefaultTrackSelector(appContext).apply {
            setParameters(
                buildUponParameters()
                    .setMaxVideoSize(maxWidth, maxHeight)
                    .setForceLowestBitrate(false)
            )
        }

        // Shorter startup buffer so auto-previews begin quickly when hovering cards.
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ if (isCard) 2_500 else 4_000,
                /* maxBufferMs = */ if (isCard) 8_000 else 15_000,
                /* bufferForPlaybackMs = */ if (isCard) 800 else 1_000,
                /* bufferForPlaybackAfterRebufferMs = */ 1_500
            )
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        return ExoPlayer.Builder(appContext)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ONE
                playWhenReady = false
                volume = 0f
            }
    }

    fun applyDataSaver(enabled: Boolean) {
        if (currentDataSaver == enabled) return
        currentDataSaver = enabled
        val selector = cardPlayer.trackSelector as? DefaultTrackSelector ?: return
        selector.setParameters(
            selector.buildUponParameters()
                .setMaxVideoSize(if (enabled) 640 else 1280, if (enabled) 360 else 720)
                .setForceLowestBitrate(enabled)
        )
    }

    fun setMuted(muted: Boolean) {
        heroPlayer.volume = if (muted) 0f else 0.85f
        // Keep inline card preview silently ambient so audio never clashes with the hero.
        cardPlayer.volume = 0f
    }

    /**
     * Request a debounced automatic preview for the currently focused movie.
     * Automatically honors [PreviewSettings.mode] and [PreviewSettings.delay].
     */
    fun requestPreview(
        movie: Movie?,
        settings: PreviewSettings,
        muted: Boolean,
        allowInlineCard: Boolean = true
    ) {
        applyDataSaver(settings.dataSaverCards)
        setMuted(muted)

        heroDebounceJob?.cancel()
        cardDebounceJob?.cancel()

        if (isForegroundPaused || movie == null || settings.mode == PreviewMode.OFF) {
            stopAll()
            return
        }

        val wantsHero = settings.mode == PreviewMode.BOTH || settings.mode == PreviewMode.HERO_ONLY
        val wantsCard = allowInlineCard && (
            settings.mode == PreviewMode.BOTH || settings.mode == PreviewMode.CARD_ONLY
        )

        if (!wantsHero) stopHero()
        if (!wantsCard) stopCard()

        // Hero banner preview: smoothly crossfades in after the configured debounce.
        if (wantsHero) {
            if (currentHeroMovieId != movie.id) {
                isHeroVideoReady = false
                heroError = false
                heroProgress = 0f
                heroPlayer.pause()
                activeHeroMovieId = movie.id
            }
            heroDebounceJob = scope.launch {
                delay(settings.delay.delayMs)
                if (isForegroundPaused) return@launch
                prepareAndPlay(
                    player = heroPlayer,
                    movie = movie,
                    isHero = true,
                    muted = muted
                )
            }
        }

        // Subtle inline card preview: starts slightly earlier in BOTH mode (or at configured delay in CARD_ONLY).
        if (wantsCard) {
            if (currentCardMovieId != movie.id) {
                isCardVideoReady = false
                cardProgress = 0f
                cardPlayer.pause()
                activeCardMovieId = movie.id
            }
            val cardDelayMs = if (settings.mode == PreviewMode.BOTH) {
                (settings.delay.delayMs - 150L).coerceAtLeast(300L)
            } else {
                settings.delay.delayMs
            }
            cardDebounceJob = scope.launch {
                delay(cardDelayMs)
                if (isForegroundPaused) return@launch
                prepareAndPlay(
                    player = cardPlayer,
                    movie = movie,
                    isHero = false,
                    muted = true
                )
            }
        }
    }

    /**
     * Used on the Detail screen so the trailer plays in the hero backdrop without inline cards.
     */
    fun requestHeroOnlyPreview(movie: Movie, settings: PreviewSettings, muted: Boolean) {
        stopCard()
        heroDebounceJob?.cancel()
        setMuted(muted)

        if (isForegroundPaused || settings.mode == PreviewMode.OFF) {
            stopHero()
            return
        }

        if (currentHeroMovieId != movie.id) {
            isHeroVideoReady = false
            heroError = false
            heroProgress = 0f
            activeHeroMovieId = movie.id
        }

        heroDebounceJob = scope.launch {
            delay(350L)
            if (isForegroundPaused) return@launch
            prepareAndPlay(
                player = heroPlayer,
                movie = movie,
                isHero = true,
                muted = muted
            )
        }
    }

    private fun prepareAndPlay(
        player: ExoPlayer,
        movie: Movie,
        isHero: Boolean,
        muted: Boolean
    ) {
        val currentId = if (isHero) currentHeroMovieId else currentCardMovieId
        val startOffset = if (isHero) movie.previewStartMs else movie.previewStartMs + 4_000L

        if (currentId != movie.id) {
            val mediaItem = MediaItem.Builder()
                .setMediaId(movie.id)
                .setUri(movie.previewUrl)
                .build()
            player.setMediaItem(mediaItem, startOffset)
            player.prepare()
            if (isHero) {
                currentHeroMovieId = movie.id
                isHeroVideoReady = false
                heroError = false
            } else {
                currentCardMovieId = movie.id
                isCardVideoReady = false
            }
        }

        player.volume = if (isHero && !muted) 0.85f else 0f
        player.playWhenReady = true
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                delay(250L)
                if (!isForegroundPaused) {
                    val hDur = heroPlayer.duration
                    if (isHeroVideoReady && hDur > 0L) {
                        heroProgress = (heroPlayer.currentPosition.toFloat() / hDur.toFloat())
                            .coerceIn(0f, 1f)
                    }
                    val cDur = cardPlayer.duration
                    if (isCardVideoReady && cDur > 0L) {
                        cardProgress = (cardPlayer.currentPosition.toFloat() / cDur.toFloat())
                            .coerceIn(0f, 1f)
                    }
                }
            }
        }
    }

    fun pauseForOverlay() {
        isForegroundPaused = true
        heroDebounceJob?.cancel()
        cardDebounceJob?.cancel()
        heroPlayer.pause()
        cardPlayer.pause()
    }

    fun resumeFromOverlay() {
        isForegroundPaused = false
    }

    fun stopHero() {
        heroDebounceJob?.cancel()
        heroPlayer.pause()
        heroPlayer.playWhenReady = false
        isHeroVideoReady = false
        heroProgress = 0f
        activeHeroMovieId = null
    }

    fun stopCard() {
        cardDebounceJob?.cancel()
        cardPlayer.pause()
        cardPlayer.playWhenReady = false
        isCardVideoReady = false
        cardProgress = 0f
        activeCardMovieId = null
    }

    fun stopAll() {
        stopHero()
        stopCard()
    }

    fun release() {
        stopAll()
        progressJob?.cancel()
        scope.cancel()
        mainHandler.post {
            heroPlayer.removeListener(heroListener)
            cardPlayer.removeListener(cardListener)
            heroPlayer.release()
            cardPlayer.release()
        }
    }
}
