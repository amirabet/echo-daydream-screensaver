# EchoDream Screensaver Codebase Review

## Resolution status

- [Resolved] Missing palette implementation
- [Resolved] Incomplete Gradle project
- [Resolved] Weather validation is inconsistent
- [Resolved] Weekly forecast is not implemented
- [Resolved] Calendar and clock widgets are placeholders
- [Resolved] Preview implementation is likely ineffective
- [Resolved] Immersive mode behavior is incomplete

## Build verification

`gradlew.bat assembleDebug` completed successfully after:

- Creating the root Gradle and wrapper configuration
- Locating the Android SDK through `local.properties`
- Moving `AndroidManifest.xml` to `app/src/main/AndroidManifest.xml`
- Correcting the widget source compilation error

## Blocking build errors

### Missing palette implementation

The code imports and references `DreamPalette` and `PaletteCatalog`, but neither type exists anywhere in the repository:

- `WidgetFactory.kt` imports `DreamPalette`.
- `SettingsActivity.kt` and `MainDreamService.kt` use `PaletteCatalog`.

As a result, the project cannot compile until these palette types and data are added or the references are replaced.

### Incomplete Gradle project

The repository contains `app/build.gradle.kts` but has no:

- Root `settings.gradle.kts`
- Root `build.gradle.kts`
- Gradle wrapper files

Android Studio cannot fully load or build the app module as currently structured. Add the standard Kotlin/Android Gradle configuration and wrapper.

## Functional errors

### Weather validation is inconsistent

`SettingsActivity.saveConfig()` requires a city only for `CURRENT_WEATHER` and `WEEKLY_WEATHER` widgets. However, `DreamConfig.requiresWeather()` also treats digital and analog clocks with weather complications as weather-dependent.

This allows a clock configuration without a city to be saved, while `MainDreamService` later checks `city != null` before fetching weather.

The city requirement should be derived from `DreamConfig.requiresWeather()` or the weather complication setting should be removed from clock configurations.

### Weekly forecast is not implemented

The app fetches daily forecast values from Open-Meteo, but `WEEKLY_WEATHER` is presented as the title "Weekly Forecast" while `WidgetFactory.bindWeather()` only displays the current city temperature.

Cached weather snapshots also omit the `daily` list. Cache serialization in `OpenMeteoClient` saves only the city name, temperature, weather code, and timestamp.

Implement weekly rendering and include the daily forecast in both serialized and deserialized cache data.

### Calendar and clock widgets are placeholders

The calendar uses a hard-coded text grid instead of generating dates for the selected month.

The calendar navigation buttons update only the month title; they do not update the calendar grid.

The analog clock is a static text label and is explicitly excluded from clock updates.

For a flip clock, `bindClock()` removes the `"FLIP "` prefix after the initial binding because it updates the clock text directly to `HH:mm`.

Implement real clock/calendar rendering and preserve the expected widget text and formatting.

### Preview implementation is likely ineffective

`SettingsActivity` calls `startService(Intent(this, MainDreamService::class.java))` for preview.

A `DreamService` is normally attached and controlled by the Android dream/daydream manager. Starting it as a regular service does not reliably attach its window or provide a usable preview.

Use Android's screensaver preview mechanism where available, or provide a separate activity/view-based preview.

## Android 11 robustness issues

### Immersive mode behavior is incomplete

On Android 11 (API 30), `MainDreamService.applyImmersiveMode()` hides the status and navigation bars but does not set `WindowInsetsController.BEHAVIOR_TRANSIENT_BARS_BY_SWIPE` or a compatible controller behavior.

Set an explicit Android 11+ inset-controller behavior and preserve the API 30 fallback for immersive full-screen operation.
