package com.echodream.screensaver.dream

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.view.View

class PixelBurnInOverlay(context: Context) : View(context) {
    private val handler = Handler(Looper.getMainLooper())
    private val shaders = listOf(createPattern(false), createPattern(true))
    private val paint = Paint().apply {
        isAntiAlias = false
        isFilterBitmap = false
        shader = shaders[0]
    }
    private var patternIndex = 0

    private val patternSwitcher = object : Runnable {
        override fun run() {
            patternIndex = 1 - patternIndex
            paint.shader = shaders[patternIndex]
            invalidate()
            handler.postDelayed(this, PATTERN_INTERVAL_MS)
        }
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun startPattern() {
        handler.removeCallbacks(patternSwitcher)
        patternIndex = 0
        paint.shader = shaders[patternIndex]
        invalidate()
        handler.postDelayed(patternSwitcher, PATTERN_INTERVAL_MS)
    }

    fun stopPattern() {
        handler.removeCallbacks(patternSwitcher)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun createPattern(inverted: Boolean): BitmapShader {
        val dimPixel = Color.argb(PATTERN_ALPHA, 0, 0, 0)
        val clearPixel = Color.TRANSPARENT
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, if (inverted) clearPixel else dimPixel)
            setPixel(1, 0, if (inverted) dimPixel else clearPixel)
            setPixel(0, 1, if (inverted) dimPixel else clearPixel)
            setPixel(1, 1, if (inverted) clearPixel else dimPixel)
        }
        val shader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        val cellSizePx = (resources.displayMetrics.density * CELL_SIZE_DP).coerceAtLeast(1f)
        shader.setLocalMatrix(Matrix().apply { setScale(cellSizePx, cellSizePx) })
        return shader
    }

    companion object {
        private const val CELL_SIZE_DP = 2f
        private const val PATTERN_ALPHA = 40
        private const val PATTERN_INTERVAL_MS = 60_000L
    }
}
