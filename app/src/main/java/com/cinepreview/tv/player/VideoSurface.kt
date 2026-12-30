package com.cinepreview.tv.player

import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.cinepreview.tv.R

/**
 * TextureView-backed PlayerView so Compose can clip previews to rounded corners,
 * animate alpha crossfades, and scale focused movie cards smoothly.
 */
@OptIn(UnstableApi::class)
@Composable
fun PreviewVideoSurface(
    player: Player,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            (LayoutInflater.from(context)
                .inflate(R.layout.player_texture_view, null, false) as PlayerView)
                .apply {
                    this.player = player
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isClickable = false
                }
        },
        update = { playerView ->
            if (playerView.player !== player) {
                playerView.player = player
            }
        },
        onRelease = { playerView ->
            playerView.player = null
        }
    )
}

/**
 * SurfaceView-backed PlayerView for efficient fullscreen hardware playback.
 */
@OptIn(UnstableApi::class)
@Composable
fun FullscreenVideoSurface(
    player: Player,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            (LayoutInflater.from(context)
                .inflate(R.layout.player_surface_view, null, false) as PlayerView)
                .apply {
                    this.player = player
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isClickable = false
                }
        },
        update = { playerView ->
            if (playerView.player !== player) {
                playerView.player = player
            }
        },
        onRelease = { playerView ->
            playerView.player = null
        }
    )
}
