# AkshxTV

A native Android live TV streaming app (Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer) featuring animated glassmorphism effects, live Indian (`IN`) and global free-to-air HLS streams, and a real-time optical FX Studio.

## Download APK

The pre-built debug APK is available in a separate folder:

- [`releases/AkshxTV-debug.apk`](releases/AkshxTV-debug.apk)

## Project Structure

- `releases/` — Pre-built installable APK (`AkshxTV-debug.apk`)
- `app/src/main/java/com/example/`
  - `MainActivity.kt` — Edge-to-edge app entry, fullscreen video & adaptive navigation
  - `AkshxTvViewModel.kt` — State management, channel filtering, player & FX coordination
  - `data/` — Domain models, M3U playlist parser, curated HLS streams, IPTV-org repository, DataStore preferences
  - `player/` — Media3 ExoPlayer HLS streaming controller
  - `ui/theme/` — Color palettes (4 optical FX presets), bundled Google Fonts typography, theme provider
  - `ui/components/` — Glassmorphism backdrop, frosted cards, live player overlay, channel cards, floating glass nav, custom stream dialog
  - `ui/screens/` — `LiveScreen`, `ExploreScreen`, `FavoritesScreen`, `FxStudioScreen`
- `app/src/main/res/` — Adaptive launcher icons, artwork drawables, bundled fonts (`Outfit`, `Plus Jakarta Sans`, `JetBrains Mono`), string resources

## Features

- **Live TV Player**: Real HLS adaptive playback with play/pause, mute, next/previous zapping, fullscreen landscape mode, buffering indicator, and reconnect UI.
- **India (`IN`) Default & Global Regions**: Switches between India, USA, UK, Japan, Korea, and Global free-to-air channels with real-time playlist syncing.
- **Saved Deck & Custom Streams**: Pin favorite channels, track recently watched feeds, and add custom `.m3u8` URLs.
- **Glass & FX Studio**: Customize optical themes (`Aurora Glass`, `Neon Prism`, `Obsidian Frost`, `Solar Ember`), frost opacity, ambient glow, prism edge shimmer, drifting particles, and cinema vignette live.

## Build from Source

```bash
./gradlew :app:assembleDebug
```
