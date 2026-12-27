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
            .takeIf { it.size >= 2 }
            ?: intArrayOf(palette.defaultCardBg, palette.accent)
        val c1 = colors.getOrElse(1) { colors.first() }
        val c2 = colors.getOrElse(2) { colors.last() }
        val c3 = colors.getOrElse(3) { colors.last() }

        val sweepCx = w * 0.52f
        val sweepCy = h * 0.48f
        val sweepPositions = FloatArray(colors.size) { index ->
            index.toFloat() / (colors.size - 1)
        }

        sweepMatrix.reset()
        sweepMatrix.postRotate(phase * 360f, sweepCx, sweepCy)
        sweepPaint.shader = SweepGradient(sweepCx, sweepCy, colors, sweepPositions).apply {
            setLocalMatrix(sweepMatrix)
        }
        sweepPaint.alpha = 210
        canvas.drawRect(0f, 0f, w, h, sweepPaint)

        val angle = phase * Math.PI * 2.0
        val shortSide = minOf(w, h).coerceAtLeast(1f)
        val radius = shortSide * 0.72f
        drawMeshBlob(
            canvas,
            w * (0.25f + 0.12f * cos(angle).toFloat()),
            h * (0.30f + 0.10f * sin(angle).toFloat()),
            radius,
            c1,
            185,
            w,
            h
        )
        drawMeshBlob(
            canvas,
            w * (0.76f + 0.11f * cos(angle + 2.1).toFloat()),
            h * (0.66f + 0.10f * sin(angle + 2.1).toFloat()),
            radius,
            c2,
            175,
            w,
            h
        )
        drawMeshBlob(
            canvas,
            w * (0.50f + 0.18f * cos(angle + 4.2).toFloat()),
            h * (0.78f + 0.08f * sin(angle + 4.2).toFloat()),
            radius,
            c3,
            145,
            w,
            h
        )
    }

    private fun drawMeshBlob(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        color: Int,
        alpha: Int,
        width: Float,
        height: Float
    ) {
        val highlight = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        meshPaint.alpha = 255
        meshPaint.shader = RadialGradient(
            cx,
            cy,
            radius,
            intArrayOf(highlight, Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, meshPaint)
    }
}