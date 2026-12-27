package com.echodream.screensaver.data

enum class WidgetType(val label: String) {
    ANALOG_CLOCK("Analog Clock"),
    DIGITAL_CLOCK("Digital Clock"),
    FLIP_CLOCK("Flip Clock"),
    CALENDAR("Calendar"),
    CURRENT_WEATHER("Current Weather"),
    WEEKLY_WEATHER("Weekly Weather")
}

enum class FontFamilyOption(val label: String) {
    SANS_SERIF("Sans-serif"),
    SERIF("Serif"),
    DISPLAY("Display"),
    MONOSPACE("Monospace"),
    ELECTRONIC("Electronic")
}

enum class WeatherIconMode(val label: String) {
    COLOR("Color"),
    MONOCHROME("Monochrome"),
    MONOCHROME_INVERTED("Monochrome Inverted")
}

data class CityConfig(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class ColumnConfig(
    val widgetType: WidgetType,
    val fontFamily: FontFamilyOption = FontFamilyOption.SANS_SERIF,
    val backgroundColor: Int? = null,
    val backgroundAlphaPercent: Int = 35,
    val cornerRadiusDp: Float = 24f,
    val primaryColor: Int? = null,
    val secondaryColor: Int? = null,
    val accentColor: Int? = null,
    val showWeatherComplication: Boolean = true,
    val weatherIconMode: WeatherIconMode = WeatherIconMode.COLOR,
    val darkFlipClock: Boolean = false
)

data class DreamConfig(
    val paletteId: Int = 0,
    val leftColumn: ColumnConfig = ColumnConfig(WidgetType.DIGITAL_CLOCK),
    val rightColumn: ColumnConfig = ColumnConfig(WidgetType.CALENDAR),
    val leftAvailableWidgets: Set<WidgetType> = WidgetType.entries.toSet(),
    val rightAvailableWidgets: Set<WidgetType> = WidgetType.entries.toSet(),
    val city: CityConfig? = null,
    val enableCalendarNavigation: Boolean = false,
    val enablePixelShift: Boolean = true,
    val enableDithering: Boolean = true,
    val dayBrightnessPercent: Int = 50,
    val nightBrightnessPercent: Int = 10
) {
    fun dimBrightnessPercentAt(hourOfDay: Int): Int =
        if (hourOfDay >= 21 || hourOfDay < 7) nightBrightnessPercent else dayBrightnessPercent

    fun requiresWeather(): Boolean {
        val cols = listOf(leftColumn, rightColumn)
        return cols.any {
            it.widgetType == WidgetType.CURRENT_WEATHER ||
                it.widgetType == WidgetType.WEEKLY_WEATHER ||
                (it.widgetType == WidgetType.ANALOG_CLOCK && it.showWeatherComplication) ||
                ((it.widgetType == WidgetType.DIGITAL_CLOCK || it.widgetType == WidgetType.FLIP_CLOCK) &&
                    it.showWeatherComplication)
        }
    }
}