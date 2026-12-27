package com.echodream.screensaver.ui.preview

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.echodream.screensaver.data.DreamConfig
import com.echodream.screensaver.data.DreamPreferences
import com.echodream.screensaver.data.PaletteCatalog
import com.echodream.screensaver.databinding.DreamMainBinding
import com.echodream.screensaver.dream.GradientBackgroundView
import com.echodream.screensaver.dream.PixelBurnInOverlay
import com.echodream.screensaver.network.OpenMeteoClient
import com.echodream.screensaver.network.WeatherResult
import com.echodream.screensaver.ui.widgets.WidgetFactory
import com.echodream.screensaver.ui.widgets.WidgetHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

private const val DIM_AFTER_INACTIVITY_MS = 2 * 60 * 1000L

class PreviewActivity : AppCompatActivity() {
    private lateinit var binding: DreamMainBinding
    private lateinit var config: DreamConfig
    private lateinit var preferences: DreamPreferences
    private lateinit var weatherClient: OpenMeteoClient
    private var gradientView: GradientBackgroundView? = null
    private var burnInOverlay: PixelBurnInOverlay? = null
    private var leftHolder: WidgetHolder? = null
    private var rightHolder: WidgetHolder? = null
    private var weatherJob: Job? = null
    private var latestWeatherResult: WeatherResult? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lowBrightness = false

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
        val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        setBrightness(config.dimBrightnessPercentAt(hourOfDay))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DreamMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyImmersiveMode()

        preferences = DreamPreferences(this)
        config = preferences.load()
        weatherClient = OpenMeteoClient(this)
        restoreSystemBrightness()
        binding.dreamRoot.setOnClickListener { handleShortTap() }
        val palette = PaletteCatalog.get(config.paletteId)
        gradientView = GradientBackgroundView(this, palette, config.enableDithering)
        binding.backgroundContainer.removeAllViews()
        binding.backgroundContainer.addView(gradientView)
        gradientView?.startAnimation()

        renderWidget(isLeft = true)
        renderWidget(isLeft = false)
        if (config.enableDithering) {
            burnInOverlay = PixelBurnInOverlay(this).also {
                binding.dreamRoot.addView(
                    it,
                    android.widget.FrameLayout.LayoutParams(
                        android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                        android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )
                it.startPattern()
            }
        }

        handler.post(clockRunnable)
        lowBrightness = false
        scheduleInactivityDim()
        startWeatherUpdates()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        weatherJob?.cancel()
        weatherJob = null
        gradientView?.stopAnimation()
        burnInOverlay?.stopPattern()
        restoreSystemBrightness()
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
        handler.postDelayed(inactivityRunnable, DIM_AFTER_INACTIVITY_MS)
    }

    private fun setBrightness(percent: Int) {
        setWindowBrightness(percent.coerceIn(1, 100) / 100f)
    }

    private fun handleShortTap() {
        if (lowBrightness) {
            lowBrightness = false
            restoreSystemBrightness()
            scheduleInactivityDim()
        } else {
            restoreSystemBrightness()
            finish()
        }
    }

    private fun restoreSystemBrightness() {
        setWindowBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
    }

    private fun setWindowBrightness(brightness: Float) {
        val params = window.attributes
        params.screenBrightness = brightness
        window.attributes = params
    }

    private fun renderWidget(isLeft: Boolean) {
        val columnConfig = if (isLeft) config.leftColumn else config.rightColumn
        val holder = WidgetFactory.create(
            this,
            columnConfig,
            PaletteCatalog.get(config.paletteId),
            config.enableCalendarNavigation,
            onCalendarNavigation = { activateAfterInteraction() }
        )
        WidgetFactory.setLongPressListener(
            holder,
            onShortTap = { handleShortTap() },
            onLongPress = { cycleWidget(isLeft) },
            onUserInteraction = { scheduleInactivityDim() }
        )
        val container = if (isLeft) binding.leftColumnContainer else binding.rightColumnContainer
        container.removeAllViews()
        container.addView(holder.root)
        if (isLeft) leftHolder = holder else rightHolder = holder
        latestWeatherResult?.let { WidgetFactory.bindWeather(holder, it) }
    }

    private fun cycleWidget(isLeft: Boolean) {
        activateAfterInteraction()
        val currentColumn = if (isLeft) config.leftColumn else config.rightColumn
        val allowedWidgets = if (isLeft) config.leftAvailableWidgets else config.rightAvailableWidgets
        val nextType = WidgetFactory.nextWidgetType(
            currentColumn.widgetType,
            config.city != null,
            allowedWidgets
        )
        val nextColumn = currentColumn.copy(widgetType = nextType)
        config = if (isLeft) config.copy(leftColumn = nextColumn) else config.copy(rightColumn = nextColumn)
        preferences.save(config)
        renderWidget(isLeft)
        startWeatherUpdates()
    }

    private fun activateAfterInteraction() {
        if (lowBrightness) {
            lowBrightness = false
            restoreSystemBrightness()
        }
        scheduleInactivityDim()
    }

    private fun startWeatherUpdates() {
        val city = config.city
        if (city == null || !config.requiresWeather()) {
            weatherJob?.cancel()
            weatherJob = null
            latestWeatherResult = null
            return
        }
        if (weatherJob?.isActive == true) return
        weatherJob = lifecycleScope.launch {
            var retryDelayMs = OpenMeteoClient.INITIAL_RETRY_DELAY_MS
            while (true) {
                val result = weatherClient.fetchWeather(city)
                latestWeatherResult = result
                leftHolder?.let { WidgetFactory.bindWeather(it, result) }
                rightHolder?.let { WidgetFactory.bindWeather(it, result) }
                val waitMs = if (result.requiresRetry) {
                    retryDelayMs.also {
                        retryDelayMs = (retryDelayMs * 2)
                            .coerceAtMost(OpenMeteoClient.MAX_RETRY_DELAY_MS)
                    }
                } else {
                    retryDelayMs = OpenMeteoClient.INITIAL_RETRY_DELAY_MS
                    OpenMeteoClient.REFRESH_INTERVAL_MS
                }
                delay(waitMs)
            }
        }
    }
}
