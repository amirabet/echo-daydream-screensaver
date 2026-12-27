# Act as a senior Android developer (Kotlin) specializing in system services (`DreamService`), low-power animations, and clean UI design

## We are going to build a screensaver using the **Daydream (`DreamService`)** API for **Android 11 / LineageOS**, running on an **Amazon Echo** (permanently connected to power)

### 1. General & System Behavior

- **Orientation:** Strictly **landscape** in this first version. No rotation support.
- **Activation & wake:** Identical to LineageOS's default screensaver. Active when docked/charging; a single screen tap or physical button press wakes the device.
- **Brightness:** Delegated completely to the operating system (Android / LineageOS). Do not apply brightness limits or overrides from the app.
- **Language & formats (v1):** Everything in **English** (UI, settings, labels, and messages). **24-hour** time format, **Celsius (°C)** temperature, and weeks starting on **Monday**.
- **Persistence:** All settings are stored **locally** only (no account or cloud). Configuration is read when `DreamService` starts (hot-reload/live sync is not required).

### 2. Background & Color Scheme (LineageOS Colors Style)

- **Background engine:** Smooth, slow-moving animated multicolor gradient, following the principles of the LineageOS _Colors_ screensaver.
- **10 predefined palettes:** Based on the 10 five-color strips selected during design.
- **Color inheritance:** Each palette defines default colors for widgets, although users can override them individually.
- **Burn-in protection:**
  - Periodic pixel micro-shifting enabled by default within safe margins.
  - Subtle dithering strategy to prevent gradient banding and refresh static areas without annoying flicker.

### 3. Widget Layout & Customization

- **2-column layout (50/50 horizontal):** Users can freely choose which widget goes in each column (including repeating the same widget in both, configuring each column independently).
- **No manual resizing:** Widgets cannot be dragged or resized; they automatically adapt to their column slot while respecting the micro-shifting margin.
- **Configurable container box per column:**
  - Rounded corners (configurable `cornerRadius`).
  - Configurable background color.
  - Transparency percentage (`alpha` 0–100%).
- **Typography:** Selector with **5 common, varied font families**:
  1. Sans-serif (modern/geometric)
  2. Serif
  3. Display
  4. Monospace
  5. Electronic / Pixel / Digital
- **Interaction:** All widgets are **read-only** (for the calendar, consider adding optional month navigation with auto-return to the current month).

### 4. Widget Catalog (6 Total)

1. **Analog clock:** Clean dial (minute ticks, main 12/3/6/9 numerals, accent second hand) with date and optional weather complication.
2. **Digital clock:** Bold/legible typography (horizontal or stacked), date, and optional icon/temperature.
3. **Flip clock:** Hinged-plate digits with flip animation.
4. **Calendar:** Current month only, no external calendar integrations, starting on Monday and highlighting the current day.
5. **Current weather & city:** City name, temperature in °C, and prominent visual icon.
6. **Weekly weather panel:** Compact multi-day forecast (icon, min/max, and optional precipitation).

### 5. Weather Data, Icons & Offline Resilience

- **No GPS / Geolocation:** Do not request location permissions. Settings must include a mandatory **city search** before allowing a weather widget to be enabled/saved.
- **Open API:** Connect to an open API relevant/useful for Spain with no paid dependencies (e.g., Open-Meteo for geocoding and forecast).
- **Polling & network savings:** Automatic refresh every **30 minutes**. If neither column uses weather widgets, **make no network requests**.
- **Caching & errors:**
  - Network failure with cache `< 24 h`: keep last data and show a discreet refresh-failure indicator.
  - Network failure with cache `>= 24 h`: keep data and show a clear stale/offline notice.
  - No cache and network failure: show a restrained error message inside the widget.
- **Minimalist weather icons:** Flat, visual style (sun, moon, clouds, rain, storm, wind, fog, snow, hail, and `?`/error state) with **only 3 selectable modes**:
  1. Color
  2. Monochrome (black & white)
  3. Inverted monochrome (for dark backgrounds)

### 6. Settings Screen & Preview

- **Dedicated settings (`dreamSettingsActivity`):** Lets users pick both columns, search for a city (required if weather is used), choose one of the 10 palettes, customize box/colors/transparency/typography/icon mode per column, and toggle optional calendar navigation.
- **Built-in preview:** Button in settings to preview the screensaver full-screen in landscape without waiting for the dock to trigger.
