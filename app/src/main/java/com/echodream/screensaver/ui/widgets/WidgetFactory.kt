package com.echodream.screensaver.ui.widgets

import android.content.Context
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.Canvas
import android.graphics.Paint
import android.text.TextUtils
import android.text.TextPaint
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import android.widget.FrameLayout
import com.echodream.screensaver.data.ColumnConfig
import com.echodream.screensaver.data.DreamPalette
import com.echodream.screensaver.data.FontFamilyOption
import com.echodream.screensaver.data.WeatherIconMode
import com.echodream.screensaver.data.WidgetType
import com.echodream.screensaver.network.WeatherSnapshot
import com.echodream.screensaver.network.WeatherResult
import com.echodream.screensaver.network.HourlyForecast
import com.echodream.screensaver.ui.icons.WeatherIconView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WidgetHolder(
    val root: View,
    val weatherIcon: WeatherIconView? = null,
    val weatherStatusText: TextView? = null,
    val clockText: TextView? = null,
    val widgetType: WidgetType? = null,
    val analogClock: AnalogClockView? = null,
    val flipClock: FlipClockView? = null,
    val calendarGrid: CalendarGridView? = null,
    val dateText: TextView? = null,
    val weeklyForecast: WeeklyForecastView? = null,
    val weatherTemperatureText: TextView? = null,
    val dateWeekdayText: TextView? = null,
    val dateMonthText: TextView? = null
)

private fun TextView.applyWidgetTitleStyle(palette: DreamPalette, typeface: Typeface) {
    textSize = 25f
    setTextColor(palette.accent)
    this.typeface = Typeface.create(typeface, Typeface.BOLD)
    gravity = Gravity.TOP or Gravity.START
    textAlignment = View.TEXT_ALIGNMENT_VIEW_START
    maxLines = 1
    ellipsize = TextUtils.TruncateAt.END
}

private fun colorWithAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

class AnalogClockView(
    context: Context,
    private val palette: DreamPalette,
    iconMode: WeatherIconMode,
    private val showWeather: Boolean,
    typeface: Typeface
) : View(context) {
    private var hour = 12
    private var minute = 0
    private var second = 0
    private var weatherCaption = ""
    private val weatherIcon = WeatherIconView(context).apply {
        this.iconMode = iconMode
        weatherCode = -1
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.defaultCardBg
        textAlign = Paint.Align.CENTER
        this.typeface = typeface
    }

    fun setTime(now: Date) {
        val calendar = Calendar.getInstance(Locale.US)
        calendar.time = now
        hour = calendar.get(Calendar.HOUR)
        minute = calendar.get(Calendar.MINUTE)
        second = calendar.get(Calendar.SECOND)
        invalidate()
    }

    fun setWeather(weatherCode: Int, caption: String) {
        weatherIcon.weatherCode = weatherCode
        weatherCaption = caption
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) * 0.46f
        val density = resources.displayMetrics.density

        paint.style = Paint.Style.FILL
        paint.color = palette.primaryText
        canvas.drawCircle(cx, cy, radius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = density * 6f
        paint.color = palette.accent
        canvas.drawCircle(cx, cy, radius - density * 3f, paint)
        paint.strokeWidth = density
        paint.color = Color.argb(45, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
        canvas.drawCircle(cx, cy, radius * 0.91f, paint)

        for (tick in 0 until 60) {
            val angle = Math.toRadians((tick * 6 - 90).toDouble())
            val outer = radius * 0.86f
            val inner = if (tick % 5 == 0) radius * 0.77f else radius * 0.82f
            val cos = kotlin.math.cos(angle).toFloat()
            val sin = kotlin.math.sin(angle).toFloat()
            paint.strokeWidth = if (tick % 5 == 0) density * 3f else density
            paint.color = palette.defaultCardBg
            canvas.drawLine(cx + inner * cos, cy + inner * sin, cx + outer * cos, cy + outer * sin, paint)
        }

        drawHourLabels(canvas, cx, cy, radius)
        drawHand(canvas, cx, cy, radius, (hour % 12 + minute / 60f) * 30f, radius * 0.48f, density * 8f)
        drawHand(canvas, cx, cy, radius, (minute + second / 60f) * 6f, radius * 0.68f, density * 5f)
        paint.strokeWidth = density * 2f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = palette.accent
        val secondAngle = Math.toRadians((second * 6 - 90).toDouble())
        canvas.drawLine(
            cx - radius * 0.12f * kotlin.math.cos(secondAngle).toFloat(),
            cy - radius * 0.12f * kotlin.math.sin(secondAngle).toFloat(),
            cx + radius * 0.74f * kotlin.math.cos(secondAngle).toFloat(),
            cy + radius * 0.74f * kotlin.math.sin(secondAngle).toFloat(),
            paint
        )

        paint.style = Paint.Style.FILL
        paint.color = palette.accent
        canvas.drawCircle(cx, cy, density * 8f, paint)
        paint.color = palette.defaultCardBg
        canvas.drawCircle(cx, cy, density * 3f, paint)

        if (showWeather) {
            val iconSize = minOf(radius * 0.25f, density * 68f)
            val iconTop = cy + radius * 0.43f
            weatherIcon.drawIconAt(canvas, cx - iconSize / 2f, iconTop, iconSize)
            if (weatherCaption.isNotBlank()) {
                captionPaint.textSize = minOf(radius * 0.095f, density * 18f)
                val caption = TextUtils.ellipsize(
                    weatherCaption,
                    captionPaint,
                    radius * 1.45f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(caption, cx, cy + radius * 0.86f, captionPaint)
            }
        }
    }

    private fun drawHourLabels(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        paint.style = Paint.Style.FILL
        paint.color = palette.defaultCardBg
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textSize = radius * 0.12f
        val labelRadius = radius * 0.66f
        listOf(12, 3, 6, 9).forEach { label ->
            val angle = Math.toRadians((label * 30 - 90).toDouble())
            val x = cx + labelRadius * kotlin.math.cos(angle).toFloat()
            val y = cy + labelRadius * kotlin.math.sin(angle).toFloat() + paint.textSize * 0.35f
            canvas.drawText(label.toString(), x, y, paint)
        }
    }

    private fun drawHand(canvas: Canvas, cx: Float, cy: Float, radius: Float, degrees: Float, length: Float, width: Float) {
        val angle = Math.toRadians((degrees - 90).toDouble())
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = palette.defaultCardBg
        canvas.drawLine(cx, cy, cx + length * kotlin.math.cos(angle).toFloat(), cy + length * kotlin.math.sin(angle).toFloat(), paint)
    }
}

class FlipClockView(
    context: Context,
    private val darkStyle: Boolean,
    private val palette: DreamPalette
) : View(context) {
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorWithAlpha(
            if (darkStyle) palette.defaultCardBg else palette.primaryText,
            if (darkStyle) 224 else 232
        )
    }
    private val digitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (darkStyle) palette.primaryText else palette.defaultCardBg
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    }
    private val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorWithAlpha(
            if (darkStyle) Color.BLACK else palette.defaultCardBg,
            if (darkStyle) 150 else 90
        )
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.SQUARE
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorWithAlpha(palette.accent, if (darkStyle) 150 else 125)
        style = Paint.Style.STROKE
    }
    private var hourText = "00"
    private var minuteText = "00"
    private var previousHourText = "00"
    private var previousMinuteText = "00"
    private var hourFlipProgress = 1f
    private var minuteFlipProgress = 1f
    private var hasTime = false
    private var hourAnimator: ValueAnimator? = null
    private var minuteAnimator: ValueAnimator? = null

    init {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    }

    fun setTime(now: Date) {
        val formatter = SimpleDateFormat("HH:mm", Locale.US)
        val formatted = formatter.format(now)
        val newHour = formatted.substring(0, 2)
        val newMinute = formatted.substring(3, 5)

        if (!hasTime) {
            hourText = newHour
            minuteText = newMinute
            hasTime = true
            invalidate()
            return
        }

        if (newHour != hourText) {
            previousHourText = hourText
            hourText = newHour
            animateFlip(isHour = true)
        }
        if (newMinute != minuteText) {
            previousMinuteText = minuteText
            minuteText = newMinute
            animateFlip(isHour = false)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val gap = resources.displayMetrics.density * 18f
        val cardHeight = minOf(height * 0.84f, (width - gap) / 1.64f)
            .coerceAtLeast(1f)
        val cardWidth = cardHeight * 0.82f
        val totalWidth = cardWidth * 2f + gap
        val startX = (width - totalWidth) / 2f
        val top = (height - cardHeight) / 2f
        val leftHour = startX
        val leftMinute = leftHour + cardWidth + gap
        val radius = cardHeight * 0.075f

        drawCard(canvas, leftHour, top, cardWidth, cardHeight, hourText, radius)
        drawCard(canvas, leftMinute, top, cardWidth, cardHeight, minuteText, radius)
        drawFlippingTop(
            canvas, leftHour, top, cardWidth, cardHeight,
            previousHourText, hourText, hourFlipProgress, radius
        )
        drawFlippingTop(
            canvas, leftMinute, top, cardWidth, cardHeight,
            previousMinuteText, minuteText, minuteFlipProgress, radius
        )
    }

    private fun drawCard(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        value: String,
        cornerRadius: Float
    ) {
        val right = left + width
        val bottom = top + height
        val centerY = top + height / 2f
        facePaint.style = Paint.Style.FILL
        canvas.drawRoundRect(left, top, right, bottom, cornerRadius, cornerRadius, facePaint)
        borderPaint.strokeWidth = resources.displayMetrics.density
        canvas.drawRoundRect(left, top, right, bottom, cornerRadius, cornerRadius, borderPaint)

        digitPaint.textSize = height * 0.72f
        val baseline = centerY - (digitPaint.ascent() + digitPaint.descent()) / 2f
        canvas.drawText(value, left + width / 2f, baseline, digitPaint)

        seamPaint.strokeWidth = resources.displayMetrics.density * 2f
        canvas.drawLine(left, centerY, right, centerY, seamPaint)
        seamPaint.color = Color.argb(45, 0, 0, 0)
        canvas.drawLine(left, centerY + seamPaint.strokeWidth, right, centerY + seamPaint.strokeWidth, seamPaint)
        seamPaint.color = colorWithAlpha(
            if (darkStyle) Color.BLACK else palette.defaultCardBg,
            if (darkStyle) 150 else 90
        )
    }

    private fun drawFlippingTop(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        oldValue: String,
        newValue: String,
        progress: Float,
        cornerRadius: Float
    ) {
        if (progress >= 1f) return
        val centerY = top + height / 2f
        val firstHalf = progress < 0.5f
        val scaleY = if (firstHalf) 1f - progress * 2f else (progress - 0.5f) * 2f
        val value = if (firstHalf) oldValue else newValue

        canvas.save()
        canvas.clipRect(left, top, left + width, centerY)
        canvas.scale(1f, scaleY.coerceAtLeast(0.01f), left + width / 2f, centerY)
        drawCard(canvas, left, top, width, height, value, cornerRadius)
        canvas.restore()
    }

    private fun animateFlip(isHour: Boolean) {
        val currentAnimator = if (isHour) hourAnimator else minuteAnimator
        currentAnimator?.cancel()
        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 420L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                if (isHour) hourFlipProgress = it.animatedValue as Float
                else minuteFlipProgress = it.animatedValue as Float
                invalidate()
            }
        }
        if (isHour) {
            hourFlipProgress = 0f
            hourAnimator = animator
        } else {
            minuteFlipProgress = 0f
            minuteAnimator = animator
        }
        animator.start()
    }
}

class CalendarGridView(
    context: Context,
    private val accentColor: Int,
    private val primaryTextColor: Int,
    private val secondaryTextColor: Int,
    private val typeface: Typeface
) : View(context) {
    private val month = Calendar.getInstance(Locale("es", "ES")).apply {
        firstDayOfWeek = Calendar.MONDAY
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
    }
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
    }

    fun setMonth(value: Calendar) {
        month.timeInMillis = value.timeInMillis
        month.firstDayOfWeek = Calendar.MONDAY
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val monthStart = month.clone() as Calendar
        monthStart.set(Calendar.DAY_OF_MONTH, 1)
        val leadingDays = (monthStart.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
        val daysInMonth = monthStart.getActualMaximum(Calendar.DAY_OF_MONTH)
        val weekCount = (leadingDays + daysInMonth + 6) / 7
        val cellWidth = width / 7f
        val headerHeight = minOf(height * 0.2f, sp(36f))
        val rowHeight = (height - headerHeight) / weekCount
        val labels = arrayOf("lu", "ma", "mi", "ju", "vi", "sá", "do")

        textPaint.textSize = minOf(sp(16f), cellWidth * 0.62f)
        textPaint.color = secondaryTextColor
        val headerBaseline = centeredBaseline(headerHeight / 2f)
        labels.forEachIndexed { column, label ->
            canvas.drawText(label, (column + 0.5f) * cellWidth, headerBaseline, textPaint)
        }

        val today = Calendar.getInstance()
        val isCurrentMonth =
            monthStart.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                monthStart.get(Calendar.MONTH) == today.get(Calendar.MONTH)
        val todayNumber = today.get(Calendar.DAY_OF_MONTH)
        textPaint.textSize = minOf(sp(22f), cellWidth * 0.56f, rowHeight * 0.68f)

        for (day in 1..daysInMonth) {
            val cellIndex = leadingDays + day - 1
            val column = cellIndex % 7
            val row = cellIndex / 7
            val centerX = (column + 0.5f) * cellWidth
            val centerY = headerHeight + (row + 0.5f) * rowHeight
            if (isCurrentMonth && day == todayNumber) {
                canvas.drawCircle(centerX, centerY, minOf(cellWidth, rowHeight) * 0.37f, highlightPaint)
                textPaint.color = Color.WHITE
            } else {
                textPaint.color = if (column >= 5) {
                    Color.argb(
                        150,
                        Color.red(secondaryTextColor),
                        Color.green(secondaryTextColor),
                        Color.blue(secondaryTextColor)
                    )
                } else {
                    primaryTextColor
                }
            }
            canvas.drawText(day.toString(), centerX, centeredBaseline(centerY), textPaint)
        }
    }

    private fun centeredBaseline(centerY: Float): Float =
        centerY - (textPaint.ascent() + textPaint.descent()) / 2f

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}

class WeeklyForecastView(
    context: Context,
    private val palette: DreamPalette,
    private val iconMode: WeatherIconMode,
    private val typeface: Typeface,
    private val currentWeatherLayout: Boolean = false
) : LinearLayout(context) {
    private val cityText = TextView(context)
    private val temperatureText = TextView(context)
    private val freshnessText = TextView(context)
    val currentIcon = WeatherIconView(context)
    private val dayCells = mutableListOf<DayCell>()
    private val hourCells = mutableListOf<HourCell>()
    private val hourlyTitle = TextView(context)
    private val hourlyRow = LinearLayout(context)

    private data class DayCell(
        val root: LinearLayout,
        val dayText: TextView,
        val icon: WeatherIconView,
        val highText: TextView,
        val lowText: TextView
    )

    private data class HourCell(
        val root: LinearLayout,
        val timeText: TextView,
        val icon: WeatherIconView,
        val temperatureText: TextView
    )

    init {
        orientation = VERTICAL
        if (currentWeatherLayout) {
            val title = TextView(context).apply {
                text = "CURRENT WEATHER"
                applyWidgetTitleStyle(palette, typeface)
            }
            addView(title, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

            cityText.apply {
                text = "Cargando..."
                textSize = 13f
                setTextColor(palette.primaryText)
                this.typeface = typeface
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            freshnessText.apply {
                textSize = 11f
                setTextColor(palette.secondaryText)
                this.typeface = typeface
                maxLines = 1
                visibility = View.GONE
            }
            temperatureText.apply {
                text = "--°"
                textSize = 21f
                setTextColor(palette.primaryText)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
            }
            currentIcon.apply {
                layoutParams = LayoutParams(dp(40), dp(40))
                this.iconMode = this@WeeklyForecastView.iconMode
                weatherCode = -1
            }
            val textColumn = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                addView(temperatureText)
                addView(cityText)
                addView(freshnessText)
            }
            val summaryPill = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(6), dp(16), dp(6))
                background = GradientDrawable().apply {
                    setColor(
                        Color.argb(
                            48,
                            Color.red(palette.accent),
                            Color.green(palette.accent),
                            Color.blue(palette.accent)
                        )
                    )
                    cornerRadius = dp(12).toFloat()
                }
                addView(currentIcon)
                addView(
                    textColumn,
                    LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                        marginStart = dp(8)
                    }
                )
            }
            addView(
                summaryPill,
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    topMargin = dp(8)
                }
            )
            addView(Space(context), LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        } else {
            val header = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.TOP
            }
            val titleColumn = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.TOP or Gravity.START
            }
            cityText.apply {
                applyWidgetTitleStyle(palette, typeface)
            }
            freshnessText.apply {
                textSize = 14f
                setTextColor(palette.secondaryText)
                this.typeface = typeface
            }
            temperatureText.apply {
                text = "--°"
                textSize = 38f
                setTextColor(palette.primaryText)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER_VERTICAL
            }
            currentIcon.apply {
                layoutParams = LayoutParams(dp(64), dp(64)).apply {
                    marginStart = dp(12)
                    marginEnd = dp(12)
                }
                this.iconMode = this@WeeklyForecastView.iconMode
                weatherCode = -1
            }
            titleColumn.addView(cityText)
            titleColumn.addView(freshnessText)
            header.addView(titleColumn, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            header.addView(temperatureText)
            header.addView(currentIcon)
            addView(header, LayoutParams(LayoutParams.MATCH_PARENT, dp(88)))
        }

        hourlyTitle.apply {
            text = "PRÓXIMAS HORAS"
            textSize = 13f
            setTextColor(palette.secondaryText)
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(2))
        }
        addView(
            hourlyTitle,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                if (currentWeatherLayout) topMargin = dp(10)
            }
        )
        hourlyRow.apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
        }
        repeat(5) {
            val hourCell = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(2), dp(3), dp(2), dp(3))
            }
            val timeText = TextView(context).apply {
                textSize = 13f
                setTextColor(palette.secondaryText)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
            }
            val icon = WeatherIconView(context).apply {
                layoutParams = LayoutParams(dp(30), dp(30)).apply {
                    topMargin = dp(2)
                    bottomMargin = dp(2)
                }
                iconMode = this@WeeklyForecastView.iconMode
                weatherCode = -1
            }
            val temperature = TextView(context).apply {
                textSize = 16f
                setTextColor(palette.primaryText)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
            }
            hourCell.addView(timeText)
            hourCell.addView(icon)
            hourCell.addView(temperature)
            hourlyRow.addView(hourCell, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
            hourCells.add(HourCell(hourCell, timeText, icon, temperature))
        }
        addView(hourlyRow, LayoutParams(LayoutParams.MATCH_PARENT, dp(82)))

        if (!currentWeatherLayout) {
            val dailyTitle = TextView(context).apply {
                text = "PRÓXIMOS DÍAS"
                textSize = 13f
                setTextColor(palette.secondaryText)
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                setPadding(0, dp(4), 0, dp(2))
            }
            addView(dailyTitle, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

            val dailyRow = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
            }
            repeat(7) { index ->
                val dayCell = LinearLayout(context).apply {
                    orientation = VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(2), dp(8), dp(2), dp(8))
                    background = GradientDrawable().apply {
                        setColor(Color.argb(48, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent)))
                        cornerRadius = dp(12).toFloat()
                    }
                }
                val dayText = TextView(context).apply {
                    textSize = 13f
                    setTextColor(palette.secondaryText)
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    maxLines = 1
                }
                val icon = WeatherIconView(context).apply {
                    layoutParams = LayoutParams(dp(34), dp(34)).apply {
                        topMargin = dp(4)
                        bottomMargin = dp(4)
                    }
                    iconMode = this@WeeklyForecastView.iconMode
                    weatherCode = -1
                }
                val highText = TextView(context).apply {
                    textSize = 16f
                    setTextColor(palette.primaryText)
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    gravity = Gravity.CENTER
                }
                val lowText = TextView(context).apply {
                    textSize = 14f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                }
                dayCell.addView(dayText)
                dayCell.addView(icon)
                dayCell.addView(highText)
                dayCell.addView(lowText)
                dailyRow.addView(
                    dayCell,
                    LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                )
                dayCells.add(DayCell(dayCell, dayText, icon, highText, lowText))
            }
            addView(dailyRow, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        }
    }

    fun bind(
        data: com.echodream.screensaver.network.WeatherSnapshot,
        stale: Boolean = false,
        refreshFailed: Boolean = false
    ) {
        cityText.text = if (currentWeatherLayout) {
            data.cityName
        } else {
            data.cityName.uppercase(Locale("es", "ES"))
        }
        temperatureText.text = "${data.temperatureC.toInt()}°"
        freshnessText.text = when {
            stale -> "Datos meteorológicos antiguos"
            refreshFailed -> "No se pudo actualizar"
            else -> "Previsión semanal"
        }
        freshnessText.visibility = if (currentWeatherLayout && !stale && !refreshFailed) {
            View.GONE
        } else {
            View.VISIBLE
        }
        currentIcon.weatherCode = if (stale || refreshFailed) -2 else data.weatherCode
        val hourly = data.hourly.take(hourCells.size)
        hourlyTitle.visibility = if (hourly.isEmpty()) View.GONE else View.VISIBLE
        hourlyRow.visibility = if (hourly.isEmpty()) View.GONE else View.VISIBLE
        hourCells.forEachIndexed { index, cell ->
            val forecast = hourly.getOrNull(index)
            if (forecast == null) {
                cell.root.visibility = View.GONE
            } else {
                cell.root.visibility = View.VISIBLE
                cell.timeText.text = forecast.time.substringAfter('T').take(5)
                cell.icon.weatherCode = forecast.weatherCode
                cell.temperatureText.text = "${forecast.temperatureC.toInt()}°"
            }
        }
        val locale = Locale("es", "ES")
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFormat = SimpleDateFormat("EEE", locale)
        dayCells.forEachIndexed { index, cell ->
            val forecast = data.daily.getOrNull(index)
            if (forecast == null) {
                cell.root.visibility = View.GONE
            } else {
                cell.root.visibility = View.VISIBLE
                cell.dayText.text = if (index == 0) "Hoy" else runCatching {
                    dayFormat.format(inputFormat.parse(forecast.date)!!)
                        .replaceFirstChar { it.titlecase(locale) }
                }.getOrElse { forecast.date.takeLast(2) }
                cell.icon.weatherCode = forecast.weatherCode
                cell.highText.text = "${forecast.tempMaxC.toInt()}°"
                cell.lowText.text = "${forecast.tempMinC.toInt()}°"
            }
        }
    }

    fun showError(message: String) {
        cityText.text = if (currentWeatherLayout) {
            "Sin datos"
        } else {
            "Previsión no disponible".uppercase(Locale("es", "ES"))
        }
        freshnessText.text = message
        freshnessText.visibility = View.VISIBLE
        temperatureText.text = "--°"
        currentIcon.weatherCode = -1
        hourlyTitle.visibility = View.GONE
        hourlyRow.visibility = View.GONE
        hourCells.forEach { it.root.visibility = View.GONE }
        dayCells.forEach { it.root.visibility = View.GONE }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

object WidgetFactory {

    fun nextWidgetType(
        current: WidgetType,
        hasCity: Boolean,
        allowedWidgetTypes: Set<WidgetType> = WidgetType.entries.toSet()
    ): WidgetType {
        val types = listOf(
            WidgetType.DIGITAL_CLOCK,
            WidgetType.ANALOG_CLOCK,
            WidgetType.FLIP_CLOCK,
            WidgetType.CALENDAR,
            WidgetType.CURRENT_WEATHER,
            WidgetType.WEEKLY_WEATHER
        ).filter {
            it in allowedWidgetTypes &&
                (hasCity || (it != WidgetType.CURRENT_WEATHER && it != WidgetType.WEEKLY_WEATHER))
        }
        if (types.isEmpty()) return current
        val currentIndex = types.indexOf(current)
        return types[(currentIndex + 1) % types.size]
    }

    fun setLongPressListener(holder: WidgetHolder, onLongPress: () -> Unit) {
        fun attach(view: View) {
            view.setOnLongClickListener {
                onLongPress()
                true
            }
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) {
                    attach(view.getChildAt(index))
                }
            }
        }

        attach(holder.root)
    }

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
                val icon = WeatherIconView(context).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(context, 40), dp(context, 40))
                    iconMode = config.weatherIconMode
                }
                val temperature = TextView(context).apply {
                    text = "--°"
                    textSize = 21f
                    setTextColor(palette.primaryText)
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    maxLines = 1
                }
                val location = TextView(context).apply {
                    text = "Cargando..."
                    textSize = 13f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
                val weatherText = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(temperature)
                    addView(location)
                }
                val weatherComplication = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 12), dp(context, 6), dp(context, 16), dp(context, 6))
                    background = GradientDrawable().apply {
                        setColor(
                            Color.argb(
                                48,
                                Color.red(palette.accent),
                                Color.green(palette.accent),
                                Color.blue(palette.accent)
                            )
                        )
                        cornerRadius = dp(context, 12).toFloat()
                    }
                    visibility = if (config.showWeatherComplication) View.VISIBLE else View.GONE
                    addView(icon)
                    addView(weatherText, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = dp(context, 8) })
                }

                icon.layoutParams = LinearLayout.LayoutParams(
                    dp(context, 48),
                    dp(context, 48)
                )
                temperature.textSize = 18f
                val weekdayText = TextView(context).apply {
                    textSize = 17f
                    setTextColor(palette.primaryText)
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
                val monthDateText = TextView(context).apply {
                    textSize = 14f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                    maxLines = 1
                }
                val datePill = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
                    background = GradientDrawable().apply {
                        setColor(
                            Color.argb(
                                48,
                                Color.red(palette.accent),
                                Color.green(palette.accent),
                                Color.blue(palette.accent)
                            )
                        )
                        cornerRadius = dp(context, 12).toFloat()
                    }
                    addView(weekdayText)
                    addView(monthDateText)
                }
                val bottomRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                }
                val halfGap = dp(context, 9)
                val weatherSlot = FrameLayout(context).apply {
                    addView(
                        weatherComplication,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )
                }
                bottomRow.addView(
                    weatherSlot,
                    LinearLayout.LayoutParams(0, dp(context, 64), 1f).apply {
                        marginEnd = halfGap
                    }
                )
                bottomRow.addView(
                    datePill,
                    LinearLayout.LayoutParams(0, dp(context, 64), 1f).apply {
                        marginStart = halfGap
                    }
                )

                if (config.widgetType == WidgetType.FLIP_CLOCK) {
                    val flipClock = FlipClockView(context, config.darkFlipClock, palette)
                    container.addView(flipClock)
                    container.addView(bottomRow)
                    return WidgetHolder(
                        container,
                        icon,
                        location,
                        widgetType = config.widgetType,
                        flipClock = flipClock,
                        weatherTemperatureText = temperature,
                        dateWeekdayText = weekdayText,
                        dateMonthText = monthDateText
                    )
                }

                val digitalClock = TextView(context).apply {
                    text = "00:00"
                    textSize = 96f
                    setTextColor(palette.primaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                    maxLines = 1
                    setPadding(dp(context, 24), dp(context, 10), dp(context, 24), dp(context, 10))
                    background = GradientDrawable().apply {
                        setColor(
                            Color.argb(
                                48,
                                Color.red(palette.accent),
                                Color.green(palette.accent),
                                Color.blue(palette.accent)
                            )
                        )
                        cornerRadius = dp(context, 16).toFloat()
                    }
                }
                val digitalClockArea = FrameLayout(context)
                digitalClockArea.addView(
                    digitalClock,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                )
                container.addView(
                    digitalClockArea,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    )
                )
                container.addView(bottomRow)
                WidgetHolder(
                    container,
                    icon,
                    location,
                    digitalClock,
                    config.widgetType,
                    weatherTemperatureText = temperature,
                    dateWeekdayText = weekdayText,
                    dateMonthText = monthDateText
                )
            }

            WidgetType.ANALOG_CLOCK -> {
                val analogClock = AnalogClockView(
                    context,
                    palette,
                    config.weatherIconMode,
                    config.showWeatherComplication,
                    typeface
                ).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    ).apply { weight = 1f }
                }
                val dateText = TextView(context).apply {
                    textSize = 22f
                    setTextColor(palette.secondaryText)
                    this.typeface = typeface
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = (4 * context.resources.displayMetrics.density).toInt()
                    }
                }
                container.addView(analogClock)
                container.addView(dateText)
                WidgetHolder(
                    container,
                    widgetType = config.widgetType,
                    analogClock = analogClock,
                    dateText = dateText
                )
            }

            WidgetType.CALENDAR -> {
                val cal = Calendar.getInstance(Locale.US).apply { firstDayOfWeek = Calendar.MONDAY }
                val spanish = Locale("es", "ES")
                val header = TextView(context).apply {
                    text = SimpleDateFormat("MMMM yyyy", spanish).format(cal.time).uppercase(spanish)
                    applyWidgetTitleStyle(palette, typeface)
                }
                val grid = CalendarGridView(
                    context,
                    palette.accent,
                    palette.primaryText,
                    palette.secondaryText,
                    typeface
                ).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    )
                }
                val headerRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                headerRow.addView(
                    header,
                    LinearLayout.LayoutParams(
                        0,
                        (52 * context.resources.displayMetrics.density).toInt(),
                        1f
                    )
                )
                if (enableCalendarNav) {
                    var offset = 0
                    fun refresh() {
                        val displayedMonth = cal.clone() as Calendar
                        displayedMonth.add(Calendar.MONTH, offset)
                        header.text = SimpleDateFormat("MMMM yyyy", spanish)
                            .format(displayedMonth.time)
                            .uppercase(spanish)
                        grid.setMonth(displayedMonth)
                    }
                    val arrowSize = (48 * context.resources.displayMetrics.density).toInt()
                    val previous = TextView(context).apply {
                        text = "‹"
                        textSize = 38f
                        setTextColor(palette.primaryText)
                        this.typeface = typeface
                        gravity = Gravity.CENTER
                        contentDescription = "Previous month"
                        setOnClickListener {
                            offset--
                            refresh()
                        }
                    }
                    val next = TextView(context).apply {
                        text = "›"
                        textSize = 38f
                        setTextColor(palette.primaryText)
                        this.typeface = typeface
                        gravity = Gravity.CENTER
                        contentDescription = "Next month"
                        setOnClickListener {
                            offset++
                            refresh()
                        }
                    }
                    headerRow.addView(previous, arrowSize, arrowSize)
                    headerRow.addView(next, arrowSize, arrowSize)
                }
                container.addView(headerRow)
                container.addView(grid)
                WidgetHolder(
                    container,
                    clockText = header,
                    widgetType = config.widgetType,
                    calendarGrid = grid
                )
            }

            WidgetType.WEEKLY_WEATHER -> {
                val forecast = WeeklyForecastView(context, palette, config.weatherIconMode, typeface)
                container.addView(
                    forecast,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    )
                )
                WidgetHolder(
                    container,
                    weatherIcon = forecast.currentIcon,
                    widgetType = config.widgetType,
                    weeklyForecast = forecast
                )
            }

            WidgetType.CURRENT_WEATHER -> {
                val forecast = WeeklyForecastView(
                    context,
                    palette,
                    config.weatherIconMode,
                    typeface,
                    currentWeatherLayout = true
                )
                container.addView(
                    forecast,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                    )
                )
                WidgetHolder(
                    container,
                    weatherIcon = forecast.currentIcon,
                    widgetType = config.widgetType,
                    weeklyForecast = forecast
                )
            }
        }
    }

    fun bindClock(holder: WidgetHolder, now: Date = Date()) {
        val spanish = Locale("es", "ES")
        val fmt = SimpleDateFormat("HH:mm", spanish)
        val dateFmt = SimpleDateFormat("EEE, d MMM", spanish)

        when (holder.widgetType) {
            WidgetType.ANALOG_CLOCK -> {
                holder.analogClock?.setTime(now)
                holder.dateText?.text = dateFmt.format(now)
            }
            WidgetType.FLIP_CLOCK -> {
                holder.flipClock?.setTime(now)
                bindDatePill(holder, now, spanish)
            }
            WidgetType.DIGITAL_CLOCK -> {
                holder.clockText?.text = fmt.format(now)
                bindDatePill(holder, now, spanish)
            }
            else -> Unit
        }
    }

    private fun bindDatePill(holder: WidgetHolder, now: Date, locale: Locale) {
        holder.dateWeekdayText?.text = SimpleDateFormat("EEEE", locale)
            .format(now)
            .replaceFirstChar { it.titlecase(locale) }
        holder.dateMonthText?.text = SimpleDateFormat("d MMM", locale).format(now)
    }

    fun bindWeather(holder: WidgetHolder, result: WeatherResult) {
        when (result) {
            is WeatherResult.Fresh -> {
                holder.weeklyForecast?.bind(result.data) ?: run {
                    val data = result.data
                    bindWeatherDetails(
                        holder,
                        data.weatherCode,
                        formatWeatherText(data),
                        "${data.temperatureC.toInt()}°",
                        data.cityName
                    )
                }
            }
            is WeatherResult.CachedError -> {
                if (holder.weeklyForecast != null) {
                    holder.weeklyForecast.bind(
                        result.data,
                        stale = result.stale24h,
                        refreshFailed = !result.stale24h
                    )
                } else {
                    val tag = if (result.stale24h) "Stale (>24h)" else "Update failed"
                    val data = result.data
                    bindWeatherDetails(
                        holder,
                        -2,
                        "${formatWeatherText(data)} · $tag",
                        "${data.temperatureC.toInt()}°",
                        "${data.cityName} · $tag"
                    )
                }
            }
            is WeatherResult.ErrorNoCache -> {
                holder.weeklyForecast?.showError(result.message) ?: run {
                    bindWeatherDetails(holder, -1, result.message)
                }
            }
        }
    }

    private fun bindWeatherDetails(
        holder: WidgetHolder,
        weatherCode: Int,
        caption: String,
        temperatureText: String = "--°",
        locationText: String = caption
    ) {
        holder.analogClock?.setWeather(weatherCode, caption)
        holder.weatherIcon?.weatherCode = weatherCode
        holder.weatherStatusText?.text = locationText
        holder.weatherTemperatureText?.text = temperatureText
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    private fun formatWeatherText(data: WeatherSnapshot): String =
        "${data.cityName}  ${data.temperatureC.toInt()}°C"

    private fun resolveTypeface(option: FontFamilyOption): Typeface = when (option) {
        FontFamilyOption.SANS_SERIF -> Typeface.SANS_SERIF
        FontFamilyOption.SERIF -> Typeface.SERIF
        FontFamilyOption.DISPLAY -> Typeface.create("sans-serif-condensed", Typeface.BOLD)
        FontFamilyOption.MONOSPACE -> Typeface.MONOSPACE
        FontFamilyOption.ELECTRONIC -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
}