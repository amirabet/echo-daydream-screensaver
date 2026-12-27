package com.echodream.screensaver.ui.icons

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.echodream.screensaver.data.WeatherIconMode

class WeatherIconView(context: Context) : View(context) {
    var weatherCode: Int = 0
        set(value) { field = value; invalidate() }
    var iconMode: WeatherIconMode = WeatherIconMode.COLOR
        set(value) { field = value; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f

        val sunColor = when (iconMode) {
            WeatherIconMode.COLOR -> 0xFFFACC15.toInt()
            WeatherIconMode.MONOCHROME -> Color.BLACK
            WeatherIconMode.MONOCHROME_INVERTED -> Color.WHITE
        }
        val cloudColor = when (iconMode) {
            WeatherIconMode.COLOR -> 0xFFE2E8F0.toInt()
            WeatherIconMode.MONOCHROME -> Color.DKGRAY
            WeatherIconMode.MONOCHROME_INVERTED -> 0xFFF1F5F9.toInt()
        }
        val rainColor = when (iconMode) {
            WeatherIconMode.COLOR -> 0xFF38BDF8.toInt()
            WeatherIconMode.MONOCHROME -> Color.BLACK
            WeatherIconMode.MONOCHROME_INVERTED -> 0xFFBAE6FD.toInt()
        }

        when (weatherCode) {
            0 -> {
                paint.color = sunColor
                canvas.drawCircle(cx, cy, size * 0.28f, paint)
            }
            1, 2, 3 -> {
                paint.color = sunColor
                canvas.drawCircle(cx + size * 0.08f, cy - size * 0.08f, size * 0.22f, paint)
                paint.color = cloudColor
                canvas.drawRoundRect(cx - size * 0.34f, cy - size * 0.04f, cx + size * 0.34f, cy + size * 0.26f, size * 0.14f, size * 0.14f, paint)
            }
            in 51..67, in 80..82 -> {
                paint.color = cloudColor
                canvas.drawRoundRect(cx - size * 0.34f, cy - size * 0.22f, cx + size * 0.34f, cy + size * 0.08f, size * 0.14f, size * 0.14f, paint)
                paint.color = rainColor
                paint.strokeWidth = size * 0.06f
                for (dx in listOf(-0.2f, 0f, 0.2f)) {
                    canvas.drawLine(cx + size * dx, cy + size * 0.14f, cx + size * (dx - 0.08f), cy + size * 0.34f, paint)
                }
            }
            in 95..99 -> {
                paint.color = cloudColor
                canvas.drawRoundRect(cx - size * 0.34f, cy - size * 0.24f, cx + size * 0.34f, cy + size * 0.06f, size * 0.14f, size * 0.14f, paint)
                paint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(cx, cy + size * 0.24f, size * 0.09f, paint)
            }
            else -> {
                paint.color = sunColor
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = size * 0.07f
                canvas.drawCircle(cx, cy, size * 0.26f, paint)
                paint.style = Paint.Style.FILL
            }
        }
    }
}