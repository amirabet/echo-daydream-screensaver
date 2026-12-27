package com.echodream.screensaver.dream

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import com.echodream.screensaver.data.DreamPalette

class GradientBackgroundView(
    context: Context,
    private val palette: DreamPalette,
    private val enableDithering: Boolean
) : View(context) {

    private var phase = 0f
    private var animator: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = enableDithering
    }

    fun startAnimation() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 45_000L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                phase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun stopAnimation() {
        animator?.cancel()
        animator = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        val shiftX = w * phase
        val shiftY = h * (phase * 0.5f)
        paint.shader = LinearGradient(
            -shiftX, -shiftY,
            w + shiftX, h + shiftY,
            palette.gradientColors,
            null,
            Shader.TileMode.MIRROR
        )
        canvas.drawRect(0f, 0f, w, h, paint)
    }
}