# dClock

A minimalist, customizable, landscape-oriented Android clock app built with Kotlin and Jetpack Compose by **Coil Foundation**.

Designed for always-on desk or bedside displays, `dClock` runs in immersive full-screen mode with `FLAG_KEEP_SCREEN_ON`, fetches timezone/location data automatically via `ip-api.com`, and falls back seamlessly to system time when offline.

## Features

- **Always-On Immersive Display:** Runs in landscape full-screen mode with system bars hidden and screen sleep prevented (`FLAG_KEEP_SCREEN_ON`).
- **Automatic Time & Location Sync:** Uses `http://ip-api.com/json/?lang=en` to detect timezone and city/country with automatic fallback to local system time when offline.
- **Custom Configuration (`clock.conf`):** Load user-defined themes to customize colors, fonts, font size, layout, and analog/digital display options.
- **Google Fonts Support:** Automatically downloads and caches fonts defined in `clock.conf` for offline use.
- **Digital & Analog Modes:** Clean monospace digital clock with optional `Canvas`-based analog clock overlay.
- **Lightweight & Automated Builds:** Built with Gradle, Kotlin 2.0.20, Jetpack Compose, and GitHub Actions CI for generating release APKs and AABs.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Min SDK:** Android 8.0 (API 26)
- **Target / Compile SDK:** Android 15 (API 35)
- **Build System:** Gradle 8.9 (AGP 8.5.2)
- **CI/CD:** GitHub Actions

## Configuration (`clock.conf`)

You can customize `dClock` by loading a `clock.conf` file using simple `key=value` syntax:

```ini
clock_color=#ff0045
bg_color=#06053b
date_color=#eda7ba
accent_color=#d924d5
font=JetBrains Mono
font_size=84
analog_enabled=true
show_seconds=true
show_date=true
show_location=true
