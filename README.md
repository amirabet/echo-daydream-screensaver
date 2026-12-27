# EchoDream Screensaver

EchoDream is an Android Daydream-style screensaver for Android 11 / LineageOS, designed for an always-powered Amazon Echo-style landscape display.

It uses Android's `DreamService` API and presents clocks, calendars, and weather in a two-column layout over a slowly animated gradient.

## Features

- Landscape-only full-screen screensaver
- Android 11 / API 30+ system-bar handling
- Two independent 50/50 widget columns
- Digital, flip, analog, calendar, current-weather, and weekly-weather widgets
- Current weather summary with icon, temperature, city, and upcoming hourly forecast
- Ten predefined LineageOS-inspired palettes
- Configurable widget fonts and weather icon modes
- Optional calendar month navigation
- Optional pixel micro-shifting and an animated checkerboard burn-in pattern
- City search through Open-Meteo
- Weather polling every 30 minutes
- Cached weather with fresh, failed-refresh, stale, and no-cache states
- Full-screen settings preview
- 24-hour time, Celsius temperatures, English text, and Monday-first calendars

## Requirements

- Android 11 or newer
- Android SDK Platform 34
- JDK 17
- Internet access for city search and weather forecasts
- A device configuration that allows DreamService screensavers

No GPS permission or geolocation service is used.

## Building

The project uses Gradle 8.9 and Android Gradle Plugin 8.7.3.

```powershell
$env:JAVA_HOME="C:\Program Files\Amazon Corretto\jdk17.0.18_9"
.\gradlew.bat assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

If a local SDK is not detected, create `local.properties` in the repository root:

```properties
sdk.dir=C:\\Users\\<username>\\AppData\\Local\\Android\\Sdk
```

## Installing

With an Android device or emulator connected:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or open and run the project from Android Studio.

## Enabling the Screensaver

On Android or LineageOS:

1. Install EchoDream.
2. Open **Settings**.
3. Open **Display** and find the screensaver or daydream setting.
4. Select **EchoDream Screensaver**.
5. Choose EchoDream settings to configure the widgets.

Some LineageOS builds expose screensaver settings under **Display > Screen saver** or require the device to be charging/docked.

## Configuration

EchoDream settings support:

- Palette selection
- Independent left and right widget selection
- Per-widget left/right availability controls for selection and long-press cycling
- Widget font selection
- Weather icon color, monochrome, or inverted-monochrome mode
- City search for weather widgets
- Calendar navigation
- Pixel micro-shifting
- Animated checkerboard pixel dimming that switches patterns every minute

Settings are stored locally in `SharedPreferences`. The dream reads configuration when it starts; changes do not require restarting the app, but a currently running dream may need to be restarted.

A city is required when a weather widget or clock weather complication requires weather data.

## Preview

The **Preview** button in settings opens a dedicated full-screen landscape activity using the saved configuration. It starts the same gradient and clock/weather update paths as `MainDreamService`.

## Widget Behavior

### Clocks

- Digital clocks use 24-hour `HH:mm` formatting and show an English date.
- Flip clocks use the same 24-hour format and date.
- Analog clocks draw a live minute/hour/second dial and date.
- Digital and analog clocks can show an optional weather icon and status.

### Calendar

Calendars start on Monday and highlight the current day. Month navigation is optional and updates the month title and generated date grid.

### Weather

City search and forecasts use Open-Meteo:

- Geocoding: `geocoding-api.open-meteo.com`
- Forecast: `api.open-meteo.com`

Weather refreshes every 30 minutes while the dream or preview is active. No network request is started unless a selected widget or clock complication requires weather.

Cached data remains available on network failure:

- Less than 24 hours old: display the cache with a refresh-failure indicator
- 24 hours or older: display the cache with a stale/offline indicator
- No cache: display a restrained error message

## Architecture

Key packages:

- `data` - preferences, configuration models, and palette catalog
- `dream` - `DreamService`, lifecycle, immersive mode, and gradient background
- `network` - Open-Meteo city search, forecast parsing, and cache
- `ui/settings` - settings screen
- `ui/preview` - full-screen settings preview
- `ui/widgets` - clocks, calendar, weather views, and widget factory
- `ui/icons` - weather icon rendering

## Project Review

The chapter-closing implementation and build review are recorded in [CODEBASE_REVIEW.md](CODEBASE_REVIEW.md).

The debug build was verified with:

```powershell
.\gradlew.bat assembleDebug
```

## License

This project is licensed under the [MIT License](LICENSE).
