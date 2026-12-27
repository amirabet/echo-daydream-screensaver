package com.echodream.screensaver.ui.widgets

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.echodream.screensaver.data.ColumnConfig
import com.echodream.screensaver.data.DreamPalette
import com.echodream.screensaver.data.FontFamilyOption
import com.echodream.screensaver.data.WidgetType
import com.echodream.screensaver.network.WeatherResult
import com.echodream.screensaver.ui.icons.WeatherIconView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WidgetHolder(
    val root: View,
    val weatherIcon: WeatherIconView? = null,
    val weatherStatusText: TextView? = null,
    val clockText: TextView? = null
)

object WidgetFactory {

    fun create(
        context: Context,
        config: ColumnConfig,
        palette: DreamPalette,
        enableCalendarNav: Boolean
    ): WidgetHolder {
        val alpha = ((config.backgroundAlphaPercent.coerceIn(0, 100) / 100f) * 255).toInt()
        val baseBg = config.backgroundColor ?: palette.defaultCardBg
        val bgWithAlpha = Color.argb(alpha, Color.red(baseBg), Color.green(baseBg), Color.blue(baseBg))
        val radiusPx = config.cornerRadiusDp * context.resources.displayMetrics.density

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            background = GradientDrawable().apply {
                setColor(bgWithAlpha)
                cornerRadius = radiusPx
            }
        }

        val typeface = resolveTypeface(config.fontFamily)

        return when (config.widgetType) {
            WidgetType.DIGITAL_CLOCK, WidgetType.FLIP_CLOCK -> {
                val prefix = if (config.widgetType == WidgetType.FLIP_CLOCK) "FLIP " else ""
                val tv = TextView(context).apply {
                    text = "${prefix}00:00"
                    textSize = 72f
                    setTextColor(palette.primaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                val icon = WeatherIconView(context).apply {
                    layoutParams = LinearLayout.LayoutParams(96, 96).apply { topMargin = 16 }
                    iconMode = config.weatherIconMode
                    visibility = if (config.showWeatherComplication) View.VISIBLE else View.GONE
                }
                val status = TextView(context).apply {
                    textSize = 20f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                container.addView(tv)
                container.addView(icon)
                container.addView(status)
                WidgetHolder(container, icon, status, tv)
            }

            WidgetType.ANALOG_CLOCK -> {
                val tv = TextView(context).apply {
                    text = "12  3  6  9\nAnalog"
                    textSize = 44f
                    setTextColor(palette.accent)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                container.addView(tv)
                WidgetHolder(container, clockText = tv)
            }

            WidgetType.CALENDAR -> {
                val cal = Calendar.getInstance(Locale.US).apply { firstDayOfWeek = Calendar.MONDAY }
                val header = TextView(context).apply {
                    text = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(Date())
                    textSize = 28f
                    setTextColor(palette.primaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                val grid = TextView(context).apply {
                    text = "Mo Tu We Th Fr Sa Su\n 1  2  3  4  5  6  7"
                    textSize = 22f
                    setTextColor(palette.secondaryText)
                    typeface = Typeface.MONOSPACE
                    gravity = Gravity.CENTER
                }
                container.addView(header)
                container.addView(grid)
                if (enableCalendarNav) {
                    val navRow = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                        topMargin(this, 16)
                    }
                    val prev = Button(context).apply { text = "<" }
                    val next = Button(context).apply { text = ">" }
                    var offset = 0
                    fun refresh() {
                        val c = Calendar.getInstance(Locale.US).apply {
                            firstDayOfWeek = Calendar.MONDAY
                            add(Calendar.MONTH, offset)
                        }
                        header.text = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(c.time)
                    }
                    prev.setOnClickListener { offset--; refresh() }
                    next.setOnClickListener { offset++; refresh() }
                    navRow.addView(prev)
                    navRow.addView(next)
                    container.addView(navRow)
                }
                WidgetHolder(container, clockText = header)
            }

            WidgetType.CURRENT_WEATHER, WidgetType.WEEKLY_WEATHER -> {
                val title = TextView(context).apply {
                    text = if (config.widgetType == WidgetType.CURRENT_WEATHER) "Current Weather" else "Weekly Forecast"
                    textSize = 26f
                    setTextColor(palette.primaryText)
                    this.typeface = typeface
                }
                val icon = WeatherIconView(context).apply {
                    layoutParams = LinearLayout.LayoutParams(140, 140).apply { topMargin = 16 }
                    iconMode = config.weatherIconMode
                }
                val status = TextView(context).apply {
                    text = "Loading..."
                    textSize = 24f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                container.addView(title)
                container.addView(icon)
                container.addView(status)
                WidgetHolder(container, icon, status)
            }
        }
    }

    fun bindClock(holder: WidgetHolder, now: Date = Date()) {
        val fmt = SimpleDateFormat("HH:mm", Locale.ENGLISH)
        if (holder.clockText?.text?.contains("Analog") == false && holder.clockText?.text?.contains("yyyy") == false) {
            holder.clockText?.text = fmt.format(now)
        }
    }

    fun bindWeather(holder: WidgetHolder, result: WeatherResult) {
        when (result) {
            is WeatherResult.Fresh -> {
                holder.weatherIcon?.weatherCode = result.data.weatherCode
                holder.weatherStatusText?.text = "${result.data.cityName}  ${result.data.temperatureC.toInt()}°C"
            }
            is WeatherResult.CachedError -> {
                holder.weatherIcon?.weatherCode = result.data.weatherCode
                val tag = if (result.stale24h) "Stale (>24h)" else "Update failed"
                holder.weatherStatusText?.text = "${result.data.cityName}  ${result.data.temperatureC.toInt()}°C · $tag"
            }
            is WeatherResult.ErrorNoCache -> {
                holder.weatherIcon?.weatherCode = -1
                holder.weatherStatusText?.text = result.message
            }
        }
    }

    private fun topMargin(v: View, dp: Int) {
        val px = (dp * v.resources.displayMetrics.density).toInt()
        v.setPadding(v.paddingLeft, px, v.paddingRight, v.paddingBottom)
    }

    private fun resolveTypeface(option: FontFamilyOption): Typeface = when (option) {
        FontFamilyOption.SANS_SERIF -> Typeface.SANS_SERIF
        FontFamilyOption.SERIF -> Typeface.SERIF
        FontFamilyOption.DISPLAY -> Typeface.create("sans-serif-condensed", Typeface.BOLD)
        FontFamilyOption.MONOSPACE -> Typeface.MONOSPACE
        FontFamilyOption.ELECTRONIC -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
}