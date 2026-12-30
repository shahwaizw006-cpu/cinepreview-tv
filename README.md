# CinePreview TV

A native **Android TV** movie browsing app built with **Kotlin**, **Jetpack Compose for TV** (`androidx.tv:tv-material`), and **Media3 ExoPlayer** featuring **dual automatic previews** (full-bleed hero trailer + subtle inline card preview).

## Key Features

- **Dual Automatic Preview Engine** (`PreviewPlayerController.kt`)
  - **Hero Banner Auto-Preview:** Full-bleed muted trailer fades smoothly over the cinema backdrop after a configurable focus debounce (`0.4s`, `0.7s`, or `1.2s`).
  - **Subtle Inline Card Preview:** Focused 16:9 poster cards gently zoom (Ken Burns ambient drift) and crossfade into a silent, low-resolution (`360p`/`480p` capped) live video preview with a subtle `PREVIEW` indicator and progress line.
  - **Decoder-Safe Design:** Bounded to at most two `ExoPlayer` instances (Hero + 1 active card slot) using `TextureView`-backed `PlayerView` for clean rounded corners, alpha fades, and spring scale animations.
  - **Audio Controls:** Starts muted by default; toggle preview audio via the Hero Banner **Sound Off / Sound On** button or pressing **`M` / `Info`** on the remote.
- **Verified Out-of-the-Box Catalog**
  - Includes 8 public HTTPS MP4/HLS adaptive streams (`Sintel`, `Tears of Steel`, `Big Buck Bunny`, `Elephants Dream`, `Skate Phantom`, `Aurora & Horizon`, `Behind the Galaxy`, and `Signal & Rhythm`) paired with crisp bundled widescreen backdrops.
- **Complete 10-Foot TV Experience**
  - **Home Screen:** Full-bleed hero showcase + horizontal category rows with `focusRestorer()`.
  - **Details Screen:** Live trailer backdrop, metadata, Play / Resume / Restart, Watchlist toggle, and Related Movies row.
  - **Fullscreen Player:** `SurfaceView`-backed Media3 ExoPlayer with auto-hiding D-pad overlay controls (Play/Pause, ±10s Seek, Mute, Up Next, resume-position saving).
  - **Search & Discover:** Instant keyword filter + genre chips + inline card previews.
  - **My Watchlist:** Saved titles and Continue Watching progress bars.
  - **Settings:** Live toggles for Preview Mode (`Hero + Inline Cards`, `Hero Banner Only`, `Inline Cards Only`, `Off`), Focus Delay, Start Muted, Card Data Saver, and Clear Watch History.

## Project Structure

```text
cinepreview-tv/
├── app/src/main/
│   ├── AndroidManifest.xml          # LEANBACK_LAUNCHER, TV banner, landscape mode
│   ├── res/layout/
│   │   ├── player_texture_view.xml  # TextureView PlayerView for rounded/fading previews
│   │   └── player_surface_view.xml  # SurfaceView PlayerView for fullscreen playback
│   ├── res/drawable-nodpi/          # Bundled 16:9 movie backdrops
│   └── java/com/cinepreview/tv/
│       ├── MainActivity.kt
│       ├── model/Movie.kt
│       ├── data/MovieCatalog.kt
│       ├── player/
│       │   ├── PreviewPlayerController.kt
│       │   └── VideoSurface.kt
│       └── ui/
│           ├── theme/Theme.kt
│           ├── state/AppState.kt
│           ├── components/          # SideNavRail, HeroBanner, MovieCard
│           └── screens/             # Home, Detail, Player, Search, Watchlist, Settings
```

## Build & Install

### Debug APK (already built)
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Rebuild from source
Requirements: JDK 17+, Android SDK (API 34), Gradle 8.8.

```bash
gradle assembleDebug
```

### Install on Android TV / Google TV / Emulator
```bash
adb connect <TV_IP_ADDRESS>:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Remote Controls Quick Reference
| Key | Action |
| --- | --- |
| **D-Pad** | Navigate rail, hero actions, rows, and cards |
| **Center / Enter** | Open details or activate focused button |
| **M / Info** | Toggle preview sound on Home & Detail screens |
| **Left / Right (in Player)** | Rewind / fast-forward 10 seconds |
| **Back** | Return to previous screen / exit fullscreen player |

## Swapping in Your Own Catalog / API
Replace the static list in `app/src/main/java/com/cinepreview/tv/data/MovieCatalog.kt` with a repository backed by TMDB, Jellyfin, Plex, or your own REST API.
