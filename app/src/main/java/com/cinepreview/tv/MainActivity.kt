package com.cinepreview.tv

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cinepreview.tv.model.AppScreen
import com.cinepreview.tv.player.PreviewPlayerController
import com.cinepreview.tv.ui.components.SideNavRail
import com.cinepreview.tv.ui.screens.DetailScreen
import com.cinepreview.tv.ui.screens.HomeScreen
import com.cinepreview.tv.ui.screens.PlayerScreen
import com.cinepreview.tv.ui.screens.SearchScreen
import com.cinepreview.tv.ui.screens.SettingsScreen
import com.cinepreview.tv.ui.screens.WatchlistScreen
import com.cinepreview.tv.ui.state.rememberAppState
import com.cinepreview.tv.ui.theme.CinePreviewTheme
import com.cinepreview.tv.ui.theme.CinemaColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CinePreviewTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                val appState = rememberAppState()
                val previewController = remember { PreviewPlayerController(context) }

                // Pause/resume auto-previews cleanly with Activity lifecycle
                DisposableEffect(lifecycleOwner, previewController) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE,
                            Lifecycle.Event.ON_STOP -> previewController.pauseForOverlay()
                            Lifecycle.Event.ON_RESUME -> {
                                if (appState.currentScreen !is AppScreen.Player) {
                                    previewController.resumeFromOverlay()
                                }
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        previewController.release()
                    }
                }

                // Release decoder bandwidth while fullscreen playback is active
                LaunchedEffect(appState.currentScreen) {
                    if (appState.currentScreen is AppScreen.Player) {
                        previewController.pauseForOverlay()
                        previewController.stopAll()
                    } else {
                        previewController.resumeFromOverlay()
                    }
                }

                // Wire TV remote Back button into AppState navigation stack
                DisposableEffect(appState) {
                    val callback = object : OnBackPressedCallback(true) {
                        override fun handleOnBackPressed() {
                            if (!appState.navigateBack()) {
                                isEnabled = false
                                onBackPressedDispatcher.onBackPressed()
                                isEnabled = true
                            }
                        }
                    }
                    onBackPressedDispatcher.addCallback(callback)
                    onDispose { callback.remove() }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaColors.Background)
                        .onPreviewKeyEvent { keyEvent ->
                            // Convenient remote shortcut: press M or Info/Captions key to toggle preview sound
                            if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                                when (keyEvent.nativeKeyEvent.keyCode) {
                                    KeyEvent.KEYCODE_M,
                                    KeyEvent.KEYCODE_INFO -> {
                                        if (appState.currentScreen is AppScreen.Home ||
                                            appState.currentScreen is AppScreen.Detail
                                        ) {
                                            appState.toggleMute()
                                            return@onPreviewKeyEvent true
                                        }
                                    }
                                }
                            }
                            false
                        }
                ) {
                    when (val screen = appState.currentScreen) {
                        is AppScreen.Player -> {
                            PlayerScreen(
                                movie = screen.movie,
                                startPositionMs = screen.startPositionMs,
                                onProgressSaved = { id, pos, dur ->
                                    appState.savePlaybackProgress(id, pos, dur)
                                },
                                onPlayNext = { next ->
                                    appState.playMovie(next, restart = true)
                                },
                                onBack = { appState.navigateBack() }
                            )
                        }

                        is AppScreen.Detail -> {
                            DetailScreen(
                                movie = screen.movie,
                                appState = appState,
                                previewController = previewController,
                                onBack = { appState.navigateBack() },
                                onPlay = { m, restart -> appState.playMovie(m, restart) },
                                onSelectRelated = { related -> appState.openDetail(related) }
                            )
                        }

                        else -> {
                            Row(modifier = Modifier.fillMaxSize()) {
                                SideNavRail(
                                    activeTab = appState.activeTab,
                                    onSelectTab = { appState.selectTab(it) }
                                )

                                Box(modifier = Modifier.weight(1f)) {
                                    Crossfade(
                                        targetState = screen,
                                        animationSpec = tween(220),
                                        label = "screenFade"
                                    ) { current ->
                                        when (current) {
                                            is AppScreen.Home -> HomeScreen(
                                                appState = appState,
                                                previewController = previewController,
                                                onOpenDetail = { appState.openDetail(it) },
                                                onPlayMovie = { appState.playMovie(it) }
                                            )
                                            is AppScreen.Search -> SearchScreen(
                                                appState = appState,
                                                previewController = previewController,
                                                onOpenDetail = { appState.openDetail(it) }
                                            )
                                            is AppScreen.Watchlist -> WatchlistScreen(
                                                appState = appState,
                                                previewController = previewController,
                                                onOpenDetail = { appState.openDetail(it) }
                                            )
                                            is AppScreen.Settings -> SettingsScreen(
                                                appState = appState,
                                                previewController = previewController
                                            )
                                            else -> Unit
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
