package com.echodream.screensaver.ui.icons

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.Drawable
import android.widget.ImageView
import android.view.View
import com.echodream.screensaver.data.WeatherIconMode
import com.echodream.screensaver.R
import java.util.Calendar

object WeatherIconFilterHelper {
    private val monochromeFilter by lazy {
        val matrix = ColorMatrix().apply {
            setSaturation(0f)
            val contrast = 1.25f
            val translate = (-0.5f * contrast + 0.5f) * 255f
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, translate,
                        0f, contrast, 0f, 0f, translate,
                        0f, 0f, contrast, 0f, translate,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        ColorMatrixColorFilter(matrix)
    }

    private val monochromeInvertedFilter by lazy {
        val matrix = ColorMatrix().apply {
            setSaturation(0f)
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        ColorMatrixColorFilter(matrix)
    }

    fun filterFor(mode: WeatherIconMode): ColorMatrixColorFilter? = when (mode) {
        WeatherIconMode.COLOR -> null
        WeatherIconMode.MONOCHROME -> monochromeFilter
        WeatherIconMode.MONOCHROME_INVERTED -> monochromeInvertedFilter
    }

    fun applyToDrawable(drawable: Drawable, mode: WeatherIconMode): Drawable {
        val target = drawable.mutate()
        target.colorFilter = filterFor(mode)
        return target
    }

    fun applyToImageView(imageView: ImageView, mode: WeatherIconMode) {
        imageView.colorFilter = filterFor(mode)
    }
}

class WeatherIconView(context: Context) : View(context) {
    var weatherCode: Int = 0
        set(value) { field = value; invalidate() }
    var iconMode: WeatherIconMode = WeatherIconMode.COLOR
        set(value) { field = value; invalidate() }

    private var drawableCache: Drawable? = null
    private var cachedResourceId = 0

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        if (size <= 0f) return

        drawIconAt(
            canvas,
            (width - size) / 2f,
            (height - size) / 2f,
            size
        )
    }

    fun drawIconAt(canvas: Canvas, left: Float, top: Float, size: Float) {
        if (size <= 0f) return
        val resourceId = resolveResourceId(weatherCode)
        if (resourceId != cachedResourceId) {
            drawableCache = resources.getDrawable(resourceId, null).mutate()
            cachedResourceId = resourceId
        }
        val drawable = drawableCache ?: return
        WeatherIconFilterHelper.applyToDrawable(drawable, iconMode)
        drawable.setBounds(
            left.toInt(),
            top.toInt(),
            (left + size).toInt(),
            (top + size).toInt()
        )
        drawable.draw(canvas)
    }

    private fun resolveResourceId(code: Int): Int {
        val isDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) in 6..17
        return when (code) {
            -1 -> R.drawable.ic_weather_no_data
            -2 -> R.drawable.ic_weather_offline
            -3 -> R.drawable.ic_weather_wind
            -4 -> R.drawable.ic_weather_wind_gusts
            -5 -> R.drawable.ic_weather_hail
            -6 -> R.drawable.ic_weather_blizzard
            0 -> if (isDay) R.drawable.ic_weather_clear_day else R.drawable.ic_weather_clear_night
            1 -> if (isDay) R.drawable.ic_weather_mostly_clear_day else R.drawable.ic_weather_mostly_clear_night
            2 -> if (isDay) R.drawable.ic_weather_partly_cloudy_day else R.drawable.ic_weather_partly_cloudy_night
            3 -> R.drawable.ic_weather_cloudy
            45, 48 -> R.drawable.ic_weather_fog
            51, 53, 55 -> R.drawable.ic_weather_drizzle
            56, 57 -> R.drawable.ic_weather_freezing_drizzle
            61, 63, 65 -> R.drawable.ic_weather_rain
            66, 67 -> R.drawable.ic_weather_freezing_rain
            71, 73, 75, 77 -> R.drawable.ic_weather_snow
            80, 81 -> if (isDay) R.drawable.ic_weather_showers_day else R.drawable.ic_weather_showers_night
            82 -> R.drawable.ic_weather_rain_clouds
            85, 86 -> R.drawable.ic_weather_snow_showers
            95 -> if (isDay) R.drawable.ic_weather_thunder_day else R.drawable.ic_weather_thunder_night
            96, 99 -> R.drawable.ic_weather_thunder_severe
            else -> R.drawable.ic_weather_unknown
        }
    }
}