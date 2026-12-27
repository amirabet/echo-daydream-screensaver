package com.echodream.screensaver.dream

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import android.view.View
import android.view.animation.LinearInterpolator
import com.echodream.screensaver.data.DreamPalette
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class GradientBackgroundView(
    context: Context,
    private val palette: DreamPalette,
    private val enableDithering: Boolean
) : View(context) {

    private var phase = 0f
    private var animator: ValueAnimator? = null

    private val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = enableDithering
    }
    private val meshPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = enableDithering
    }
    private val sweepMatrix = Matrix()

    fun startAnimation() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 60_000L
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

        val colors = palette.gradientColors
        val c0 = colors.getOrElse(0) { 0xFF0F172A.toInt() }
        val c1 = colors.getOrElse(1) { c0 }
        val c2 = colors.getOrElse(2) { c1 }

        val sweepCx = w * 0.52f
        val sweepCy = h * 0.48f
        val sweepColors = intArrayOf(c0, c1, c2, c1, c0)
        val sweepPositions = floatArrayOf(0f, 0.32f, 0.62f, 0.86f, 1f)

        sweepMatrix.reset()
        sweepMatrix.postRotate(phase * 360f, sweepCx, sweepCy)
        sweepPaint.shader = SweepGradient(sweepCx, sweepCy, sweepColors, sweepPositions).apply {
            setLocalMatrix(sweepMatrix)
        }
        canvas.drawRect(0f, 0f, w, h, sweepPaint)

        val angle = phase * Math.PI * 2.0
        val meshCx = w * (0.5f + 0.22f * cos(angle).toFloat())
        val meshCy = h * (0.5f + 0.18f * sin(angle).toFloat())
        val radius = hypot(w.toDouble(), h.toDouble()).toFloat().coerceAtLeast(1f) * 0.55f

        val meshHighlight = Color.argb(
            135,
            Color.red(c2),
            Color.green(c2),
            Color.blue(c2)
        )
        meshPaint.shader = RadialGradient(
            meshCx,
            meshCy,
            radius,
            intArrayOf(meshHighlight, Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, meshPaint)
    }
}