package com.echodream.screensaver.data

import android.content.Context
import android.content.SharedPreferences

class DreamPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): DreamConfig {
        val cityName = prefs.getString(KEY_CITY_NAME, null)
        val city = if (!cityName.isNullOrBlank()) {
            CityConfig(
                name = cityName,
                latitude = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_CITY_LAT, 0L)),
                longitude = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_CITY_LON, 0L))
            )
        } else null

        return DreamConfig(
            paletteId = prefs.getInt(KEY_PALETTE_ID, 0).coerceIn(0, 9),
            leftColumn = loadColumn(PREFIX_LEFT, WidgetType.DIGITAL_CLOCK),
            rightColumn = loadColumn(PREFIX_RIGHT, WidgetType.CALENDAR),
            leftAvailableWidgets = loadAvailableWidgets(KEY_LEFT_AVAILABLE_WIDGETS),
            rightAvailableWidgets = loadAvailableWidgets(KEY_RIGHT_AVAILABLE_WIDGETS),
            city = city,
            enableCalendarNavigation = prefs.getBoolean(KEY_CALENDAR_NAV, false),
            enablePixelShift = prefs.getBoolean(KEY_PIXEL_SHIFT, true),
            enableDithering = prefs.getBoolean(KEY_DITHERING, true),
            dayBrightnessPercent = prefs.getInt(KEY_DAY_BRIGHTNESS, 50).coerceIn(1, 100),
            nightBrightnessPercent = prefs.getInt(KEY_NIGHT_BRIGHTNESS, 10).coerceIn(1, 100)
        )
    }

    fun save(config: DreamConfig) {
        prefs.edit().apply {
            putInt(KEY_PALETTE_ID, config.paletteId.coerceIn(0, 9))
            saveColumn(this, PREFIX_LEFT, config.leftColumn)
            saveColumn(this, PREFIX_RIGHT, config.rightColumn)
            putStringSet(KEY_LEFT_AVAILABLE_WIDGETS, config.leftAvailableWidgets.mapTo(mutableSetOf()) { it.name })
            putStringSet(KEY_RIGHT_AVAILABLE_WIDGETS, config.rightAvailableWidgets.mapTo(mutableSetOf()) { it.name })
            if (config.city != null) {
                putString(KEY_CITY_NAME, config.city.name)
                putLong(KEY_CITY_LAT, java.lang.Double.doubleToRawLongBits(config.city.latitude))
                putLong(KEY_CITY_LON, java.lang.Double.doubleToRawLongBits(config.city.longitude))
            } else {
                remove(KEY_CITY_NAME)
                remove(KEY_CITY_LAT)
                remove(KEY_CITY_LON)
            }
            putBoolean(KEY_CALENDAR_NAV, config.enableCalendarNavigation)
            putBoolean(KEY_PIXEL_SHIFT, config.enablePixelShift)
            putBoolean(KEY_DITHERING, config.enableDithering)
            putInt(KEY_DAY_BRIGHTNESS, config.dayBrightnessPercent.coerceIn(1, 100))
            putInt(KEY_NIGHT_BRIGHTNESS, config.nightBrightnessPercent.coerceIn(1, 100))
            apply()
        }
    }

    private fun loadColumn(prefix: String, defaultType: WidgetType): ColumnConfig {
        val type = runCatching { WidgetType.valueOf(prefs.getString("${prefix}_type", "") ?: "") }
            .getOrDefault(defaultType)
        val font = runCatching { FontFamilyOption.valueOf(prefs.getString("${prefix}_font", "") ?: "") }
            .getOrDefault(FontFamilyOption.SANS_SERIF)
        val mode = runCatching { WeatherIconMode.valueOf(prefs.getString("${prefix}_icon_mode", "") ?: "") }
            .getOrDefault(WeatherIconMode.COLOR)

        return ColumnConfig(
            widgetType = type,
            fontFamily = font,
            backgroundColor = if (prefs.contains("${prefix}_bg")) prefs.getInt("${prefix}_bg", 0) else null,
            backgroundAlphaPercent = prefs.getInt("${prefix}_alpha", 35).coerceIn(0, 100),
            cornerRadiusDp = prefs.getFloat("${prefix}_radius", 24f),
            showWeatherComplication = prefs.getBoolean("${prefix}_weather", true),
            weatherIconMode = mode,
            darkFlipClock = prefs.getBoolean("${prefix}_dark_flip", false)
        )
    }

    private fun saveColumn(editor: SharedPreferences.Editor, prefix: String, col: ColumnConfig) {
        editor.putString("${prefix}_type", col.widgetType.name)
        editor.putString("${prefix}_font", col.fontFamily.name)
        if (col.backgroundColor != null) editor.putInt("${prefix}_bg", col.backgroundColor)
        else editor.remove("${prefix}_bg")
        editor.putInt("${prefix}_alpha", col.backgroundAlphaPercent.coerceIn(0, 100))
        editor.putFloat("${prefix}_radius", col.cornerRadiusDp)
        editor.putBoolean("${prefix}_weather", col.showWeatherComplication)
        editor.putString("${prefix}_icon_mode", col.weatherIconMode.name)
        editor.putBoolean("${prefix}_dark_flip", col.darkFlipClock)
    }

    private fun loadAvailableWidgets(key: String): Set<WidgetType> {
        val savedNames = prefs.getStringSet(key, null) ?: return WidgetType.entries.toSet()
        val savedTypes = savedNames.mapNotNull { name ->
            runCatching { WidgetType.valueOf(name) }.getOrNull()
        }.toSet()
        return savedTypes.ifEmpty { WidgetType.entries.toSet() }
    }

    companion object {
        private const val PREFS_NAME = "echodream_prefs"
        private const val KEY_PALETTE_ID = "palette_id"
        private const val KEY_CITY_NAME = "city_name"
        private const val KEY_CITY_LAT = "city_lat"
        private const val KEY_CITY_LON = "city_lon"
        private const val KEY_CALENDAR_NAV = "calendar_nav"
        private const val KEY_PIXEL_SHIFT = "pixel_shift"
        private const val KEY_DITHERING = "dithering"
        private const val KEY_DAY_BRIGHTNESS = "day_brightness"
        private const val KEY_NIGHT_BRIGHTNESS = "night_brightness"
        private const val KEY_LEFT_AVAILABLE_WIDGETS = "left_available_widgets"
        private const val KEY_RIGHT_AVAILABLE_WIDGETS = "right_available_widgets"
        private const val PREFIX_LEFT = "left"
        private const val PREFIX_RIGHT = "right"
    }
}