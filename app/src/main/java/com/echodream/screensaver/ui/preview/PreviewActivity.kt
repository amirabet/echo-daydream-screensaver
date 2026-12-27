package com.echodream.screensaver.ui.preview

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.echodream.screensaver.data.DreamPreferences
import com.echodream.screensaver.data.PaletteCatalog
import com.echodream.screensaver.databinding.DreamMainBinding
import com.echodream.screensaver.dream.GradientBackgroundView
import com.echodream.screensaver.network.OpenMeteoClient
import com.echodream.screensaver.ui.widgets.WidgetFactory
import com.echodream.screensaver.ui.widgets.WidgetHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Date

class PreviewActivity : AppCompatActivity() {
    private lateinit var binding: DreamMainBinding
    private var gradientView: GradientBackgroundView? = null
    private var leftHolder: WidgetHolder? = null
    private var rightHolder: WidgetHolder? = null
    private var weatherJob: Job? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lowBrightness = false
    private var dayBrightnessPercent = 50
    private var nightBrightnessPercent = 10

    private val clockRunnable = object : Runnable {
        override fun run() {
            val now = Date()
            leftHolder?.let { WidgetFactory.bindClock(it, now) }
            rightHolder?.let { WidgetFactory.bindClock(it, now) }
            handler.postDelayed(this, 1_000L)
        }
    }

    private val inactivityRunnable = Runnable {
        lowBrightness = true
        setBrightness(nightBrightnessPercent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DreamMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyImmersiveMode()

        val config = DreamPreferences(this).load()
        dayBrightnessPercent = config.dayBrightnessPercent
        nightBrightnessPercent = config.nightBrightnessPercent
        setBrightness(dayBrightnessPercent)
        binding.dreamRoot.setOnClickListener {
            if (lowBrightness) {
                lowBrightness = false
                setBrightness(dayBrightnessPercent)
                scheduleInactivityDim()
            } else {
                setBrightness(dayBrightnessPercent)
                finish()
            }
        }
        val palette = PaletteCatalog.get(config.paletteId)
        gradientView = GradientBackgroundView(this, palette, config.enableDithering)
        binding.backgroundContainer.removeAllViews()
        binding.backgroundContainer.addView(gradientView)
        gradientView?.startAnimation()

        leftHolder = WidgetFactory.create(this, config.leftColumn, palette, config.enableCalendarNavigation).also {
            binding.leftColumnContainer.removeAllViews()
            binding.leftColumnContainer.addView(it.root)
        }
        rightHolder = WidgetFactory.create(this, config.rightColumn, palette, config.enableCalendarNavigation).also {
            binding.rightColumnContainer.removeAllViews()
            binding.rightColumnContainer.addView(it.root)
        }

        handler.post(clockRunnable)
        lowBrightness = false
        scheduleInactivityDim()
        val city = config.city
        if (config.requiresWeather() && city != null) {
            val weatherClient = OpenMeteoClient(this)
            weatherJob = lifecycleScope.launch {
                while (true) {
                    val result = weatherClient.fetchWeather(city)
                    leftHolder?.let { WidgetFactory.bindWeather(it, result) }
                    rightHolder?.let { WidgetFactory.bindWeather(it, result) }
                    delay(30 * 60 * 1_000L)
                }
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        weatherJob?.cancel()
        gradientView?.stopAnimation()
        setBrightness(dayBrightnessPercent)
        super.onDestroy()
    }

    private fun applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            window.insetsController?.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }

    private fun scheduleInactivityDim() {
        handler.removeCallbacks(inactivityRunnable)
        handler.postDelayed(inactivityRunnable, 60_000L)
    }

    private fun setBrightness(percent: Int) {
        val brightness = percent.coerceIn(1, 100) / 100f
        val params = window.attributes
        params.screenBrightness = brightness
        window.attributes = params
    }
}
