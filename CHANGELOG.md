# Changelog

## 0.2.0 - 2026-12-27

- Matched the flip, digital, and analog clock top positions with a shared inset.
- Changed flip-clock digits to use the selected palette accent color, matching widget titles.
- Kept per-column dark flip style controls visible regardless of the currently selected widget.
- Increased flip-clock card translucency while retaining theme-specific surfaces and borders.
- Darkened light-mode flip digits with a palette-tinted accent and raised their layouts for consistent top alignment.
- Raised the analog dial to the widget's inner top edge and added a small accent-colored digital time inside the sphere.
- Raised the digital clock to the widget's inner top edge.
- Restored digital clock digits to the palette's primary text color.
- Changed the Current Weather widget title to “EL TIEMPO AHORA”.
- Set settings dropdown controls and menus to 70% content width and left-aligned them.
- Cached weather results for 10 minutes and kept the weather refresh loop running across widget changes.
- Retried failed weather refreshes with exponential backoff from 1 minute to a 10-minute maximum.
- Restored system brightness on calendar navigation and widget changes, dimming after two minutes using configurable day (default 50%, 07:00-20:59) or night (default 10%, 21:00-06:59) brightness.

## 0.1.0 - 2026-12-27

- Redesigned Current Weather with a compact icon, temperature, and city pill plus the upcoming-hours forecast strip.
- Anchored the current-weather hourly strip at the widget bottom and styled city pills with the translucent rounded forecast-card treatment.
- Restyled flip-clock cards and added matching half-width weather and two-line date pills below them.
- Enlarged the digital clock in a translucent accent pill and gave it the same split weather/date footer layout.
- Simplified the analog clock to a large translucent, theme-colored dial with no markers and the shared weather/date footer.
- Moved the digital and flip clocks higher above their footers, and slightly reduced and raised the analog dial.
- Increased flip-card translucency while retaining separate light and dark theme surfaces.
- Expanded the Current Weather summary pill across the widget and increased its height, icon, and text sizes.

## 0.0.3 - 2026-12-27

- Removed the separator dots between the hour and minute flip-clock cards.
- Added an optional dark flip-clock style, configurable independently for each column.
- Updated the animated background to use every gradient color stop defined by each palette.
- Added an animated checkerboard pixel-dimming overlay that alternates every minute when pixel dithering is enabled.
- Enlarged the analog clock, matched its dial to the selected palette, moved the date below the dial, and placed current weather inside the face.
- Restyled digital and flip-clock weather complications as compact icon/temperature/city pills.
- Added per-widget left/right column availability controls; unavailable widgets are omitted from selection and long-press cycling.
- Unified existing calendar and weather widget titles with the calendar’s uppercase accent style, aligned at the top-left.
- Added a launcher icon combining a minimal clock face with a weather-symbol calendar.

## 0.0.2 - 2026-12-27

- Completed the Android Gradle project and verified debug APK builds.
- Added ten selectable color palettes and an animated conical gradient with moving radial mesh highlights, dithering, and optional pixel shifting.
- Added a live palette preview in settings with the selected gradient, widget surface, text colors, and accent swatches.
- Added configurable digital, analog, flip-clock, calendar, current-weather, and weekly-weather widgets in independent columns.
- Implemented live clocks, a split-flap flip clock with animated digit changes, Spanish date/time formatting, generated Monday-first calendars, current-day highlighting, and optional month navigation.
- Restyled the calendar with a bold accent month heading, compact month arrows, Spanish weekday labels, and a circular highlight for today.
- Added long-press widget cycling (digital → analog → flip → calendar); weather widgets are included when a city is configured. The selected widget is saved.
- Added Open-Meteo city search, current conditions, weekly forecasts, 30-minute refreshes, weather caching, and offline/error states.
- Redesigned weekly weather with an upcoming-hours strip, a seven-day icon forecast, and daily high/low temperatures; air quality is omitted when unavailable.
- Added drawable weather icons for WMO conditions, including day/night variants and offline, no-data, and unknown states; supports color, monochrome, and inverted monochrome filters.
- Added full-screen preview and immersive screensaver behavior.
- Added configurable day/night brightness (defaults: 50%/10%), dimming after one minute of inactivity, and tap actions to restore brightness or exit the screensaver.
- Added local settings for palettes, widgets, fonts, weather icon modes, calendar navigation, brightness, dithering, and pixel shifting.

## 0.0.1 - 2026-12-27

- Created the initial Android screensaver prototype using `DreamService`.
- Added a landscape two-column layout, initial settings screen, and local configuration model.
- Added the first clock, calendar, weather, gradient, and Open-Meteo client implementations.
