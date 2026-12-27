package com.echodream.screensaver.ui.settings

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import com.echodream.screensaver.data.DreamPalette

class PalettePreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var palette: DreamPalette? = null
    private val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val secondaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }
    private val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val swatchBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x66FFFFFF
        style = Paint.Style.STROKE
    }

    fun setPalette(value: DreamPalette) {
        palette = value
        contentDescription = "${value.name} palette preview"
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val selected = palette ?: return
        val colors = selected.gradientColors
            .takeIf { it.size >= 2 }
            ?: intArrayOf(selected.defaultCardBg, selected.accent)
        val density = resources.displayMetrics.density
        val cornerRadius = 14f * density
        val inset = 2f * density
        val right = width - inset
        val bottom = height - inset

        gradientPaint.shader = LinearGradient(
            inset,
            inset,
            right,
            bottom,
            colors,
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(inset, inset, right, bottom, cornerRadius, cornerRadius, gradientPaint)

        val padding = 10f * density
        val cardLeft = padding + inset
        val cardTop = padding + inset
        val cardRight = width * 0.64f
        val cardBottom = height - padding - inset
        cardPaint.color = Color.argb(
            225,
            Color.red(selected.defaultCardBg),
            Color.green(selected.defaultCardBg),
            Color.blue(selected.defaultCardBg)
        )
        canvas.drawRoundRect(
            cardLeft,
            cardTop,
            cardRight,
            cardBottom,
            10f * density,
            10f * density,
            cardPaint
        )

        textPaint.color = selected.primaryText
        textPaint.textSize = 23f * density
        canvas.drawText("12:45", cardLeft + 12f * density, cardTop + height * 0.55f, textPaint)
        secondaryPaint.color = selected.secondaryText
        secondaryPaint.textSize = 11f * density
        canvas.drawText("vie, 27 dic", cardLeft + 12f * density, cardBottom - 9f * density, secondaryPaint)

        val swatchColors = intArrayOf(
            selected.accent,
            selected.primaryText,
            selected.secondaryText
        )
        val swatchRadius = 9f * density
        val swatchX = width * 0.82f
        val centerY = height / 2f
        val swatchGap = 2.25f * swatchRadius
        swatchColors.forEachIndexed { index, color ->
            val y = centerY + (index - 1) * swatchGap
            swatchPaint.color = color
            canvas.drawCircle(swatchX, y, swatchRadius, swatchPaint)
            swatchBorderPaint.strokeWidth = density
            canvas.drawCircle(swatchX, y, swatchRadius, swatchBorderPaint)
        }
    }
}
