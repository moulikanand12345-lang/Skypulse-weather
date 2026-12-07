# SkyPulse Weather

A modern, atmospheric Android weather application built with **Kotlin** and **Jetpack Compose (Material 3)**. SkyPulse Weather features a compact **Dynamic Island pill** at the top of the screen, custom **Lenis spring-physics animations**, live **Open-Meteo** forecasts, interactive **atmospheric weather indexes** with a 24-hour dynamic precipitation probability chart, and a customizable **Island Pill home screen widget**.

---

## Screenshots

| Forecast & Dynamic Island | Weather Indexes & 24h Chart | Island Pill Widget Studio | Settings & Preferences |
| :---: | :---: | :---: | :---: |
| ![Forecast & Dynamic Island](docs/screenshots/forecast-dynamic-island.jpg) | ![Weather Indexes & 24h Precipitation Chart](docs/screenshots/indexes-precipitation-chart.jpg) | ![Island Pill Widget Studio](docs/screenshots/widget-studio.jpg) | ![Settings & Preferences](docs/screenshots/settings.jpg) |

---

## Features

### 1. Dynamic Island Pill Navigation
- Compact iPhone-style capsule at the top of the screen displaying your active location and live status indicator.
- **Long-press & swipe left/right** on the pill to smoothly switch between saved and global locations with tactile spring feedback.

### 2. Lenis Smooth Motion Engine
- Custom physics-driven motion system (`LenisMotionEngine`) powering fluid transitions, card entrances, pill expansions, and gesture interactions across the entire app.

### 3. Live Forecasts & Atmospheric Telemetry
- **Current Conditions Hero Card** with bold temperature typography and horizontal condition, feels-like, and high/low readouts.
- **5-Day Hourly & Daily Forecasts** powered by the [Open-Meteo Forecast & Geocoding APIs](https://open-meteo.com/).
- **Global Location Search & Favorites** stored locally with Room.
- **Real-Time Weather Advisories** engine detecting severe heat, storms, wind gusts, and precipitation spikes, plus an alert simulator in Settings.

### 4. Atmospheric Indexes & Dynamic Precipitation Chart
- Dedicated **Indexes** tab and scroll-reveal overview showing UV Index, Precipitation, Wind Speed, Humidity, Pressure, and Visibility at a glance.
- Tap any index to open its detail sheet featuring an interactive **24-hour Hourly Probability of Precipitation** Bezier line chart with touch/drag scrubbing, spotlight tooltip, peak indicator, and rainfall volume readouts.

### 5. Customizable Island Pill Home Screen Widget
- Dedicated **Widget** tab (**Island Pill Widget Studio**) with an interactive long-press & swipe preview deck.
- Customize background material (**OLED Black**, **Midnight Navy**, **Frosted Glass**, **Cyber Dark**), aura glow accents (**Cyan**, **Emerald**, **Amber**, **Rose**), capsule geometry, and information density.
- Pin directly to your Android home screen via the **Apply Island Widget to Home Screen** button, with chevron controls to cycle locations and tap-to-open support.

### 6. Settings Tab
- Quick-access **Atmosphere Island Widget** card with live preview and pin shortcut.
- Instant unit switching for temperature (**°C / °F**) and wind speed (**km/h / mph**).
- Toggle and test **Real-Time Weather Advisories**.

---

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose, Material Design 3
- **Architecture:** MVVM (`ViewModel`, `StateFlow`) + Repository pattern
- **Networking:** Retrofit, OkHttp, Moshi (Open-Meteo Forecast & Geocoding APIs)
- **Local Persistence:** Room Database + KSP
- **Location:** Google Play Services Location (`FusedLocationProviderClient`)
- **Home Screen Widget:** Android `AppWidgetProvider` (`RemoteViews`)
- **Build System:** Gradle Kotlin DSL (`AGP 9.1.1`, `Kotlin 2.2.10`, Version Catalog)

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   ├── alert/          # Real-time weather alert evaluation engine
│   ├── local/          # Room database, DAO, and saved location entities
│   ├── model/          # Weather domain models, mappers, and index calculators
│   ├── remote/         # Open-Meteo Retrofit/Moshi API client
│   └── repository/     # WeatherRepository
├── ui/
│   ├── components/     # DynamicIslandPill, WeatherIndexDetailSheet, charts, cards
│   ├── lenis/          # LenisMotionEngine physics & animation helpers
│   ├── screens/        # IndexesTabScreen, WidgetTabScreen, SettingsTabScreen
│   ├── settings/       # Settings dialog
│   ├── theme/          # Material 3 colors, typography, and SkyPulseTheme
│   ├── viewmodel/      # WeatherViewModel & state management
│   └── widget/         # Widget customization models & studio dialog
└── widget/
    └── AtmosphereIslandWidgetProvider.kt
```

---

## Building the APK

### Requirements
- **JDK:** 21
- **Android SDK:** `compileSdk 36` (minor API level 1), `minSdk 24`, `targetSdk 36`

### Local Build (CLI)

1. Decode the included debug keystore (if not already present):
   ```bash
   base64 -d debug.keystore.base64 > debug.keystore
   ```
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

### GitHub Actions CI/CD

The repository includes an automated APK build workflow at `.github/workflows/build.yml` that:
- Runs on pushes/pull requests to `main` or `master` and via manual `workflow_dispatch`.
- Sets up JDK 21, accepts Android SDK licenses, configures Gradle caching, decodes `debug.keystore.base64`, and builds `app-debug.apk`.
- Uploads `SkyPulse-Weather-debug-apk` as a downloadable build artifact.
- Optionally builds and uploads `SkyPulse-Weather-release-apk` if `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` are configured in your GitHub repository secrets.
