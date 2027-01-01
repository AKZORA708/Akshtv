# AKSHTV — One App. Endless Entertainment.

**Developed by Akash Kumar** (`Creative Developer • Tech Enthusiast`)

AKSHTV is a futuristic, dark glassmorphic Android OTT entertainment ecosystem built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Auth (Google Sign-In)**, **Cloud Firestore**, **Room**, **Retrofit/Moshi (TMDB)**, and **Media3 ExoPlayer (HLS / DASH / MP4)**.

## Features Implemented
- **Holographic Developer Splash Screen:** Preserves Akash Kumar's original photograph with animated electric-blue/cyan holographic scanline reveal and `"Your Entertainment Universe"` subtitle.
- **4-Page Onboarding:** Explains multi-platform discovery, legal free content, cloud watchlist, and cross-device continue watching.
- **Google Sign-In & Cloud Sync:** Secured via Jetpack Credential Manager (`GetSignInWithGoogleOption`) and Firebase Firestore (named database `ai-studio-android-akshxtvl-cd404ee6-7f06-4c6f-afa4-6ee50a8add03`) for profiles, Watchlist, Watch History / Continue Watching, catalog movies, hero banners, and reports.
- **5-Tab Glass Navigation (Adaptive Phone Bar + Tablet Rail):** `Home`, `Explore`, `OTT Hub`, `My List`, `Profile`.
- **TMDB Live Discovery Integration:** Connects via `BuildConfig.TMDB_API_KEY` (with Room offline caching and a clean configuration card when missing — no fake movie listings).
- **OTT Universe Hub:** Official directory with legal Android deep-links & HTTPS fallback for JioHotstar, Netflix, Amazon Prime Video, SonyLIV, ZEE5, Apple TV, YouTube, and MX Player.
- **Free Entertainment Zone:** Strictly verified `FREE` Creative Commons open movies (Big Buck Bunny, Sintel, Tears of Steel, Elephants Dream) and official free public news HLS streams (DD News, WION, DW News, NHK World, France 24, Al Jazeera).
- **Built-in Media3 ExoPlayer:** Supports HLS, DASH, and progressive MP4 with play/pause, seek bar, ±10s skip, brightness slider, mute, playback speed (`0.5x–2.0x`), subtitle toggle, landscape toggle, Picture-in-Picture (API 26+), next/previous, and automatic Firestore watch progress sync.
- **Role-Gated Admin Dashboard:** Strictly gated to verified admins (`kumarlover4205@gmail.com` or `/admins/{uid}`) to manage catalog titles, hero banners, and user content reports.
- **Multi-Language Support:** English (`values/strings.xml`) and Hindi (`values-hi/strings.xml`).
- **Glass & FX Studio:** Live glass density, aurora glow, shimmer, particle, data saver, and splash replay controls.

## Setup Instructions
1. **TMDB API Key (Optional for live movies/TV catalog):**
   - Get a free v3 API key from [themoviedb.org](https://www.themoviedb.org/settings/api).
   - Add `TMDB_API_KEY` securely in the **Secrets panel in AI Studio** (do not use `local.properties`).
2. **Firebase Provisioning:**
   - Cloud Firestore & Google Sign-In are already configured and deployed (`gen-lang-client-0584268102`).
   - Features requiring manual Firebase Console setup if desired later: Email/Password auth, Firebase Storage uploads, Cloud Functions, and FCM push notifications.
3. **Debug APK:**
   - Built APK output: `releases/AKSHTV-debug.apk`.

## Legal & Policy Notes
AKSHTV strictly respects content provider rights. It never bypasses DRM, paywalls, authentication, or regional restrictions, and never scrapes protected OTT APIs. Only rights-validated open movies and public broadcasts display a `FREE` badge.
