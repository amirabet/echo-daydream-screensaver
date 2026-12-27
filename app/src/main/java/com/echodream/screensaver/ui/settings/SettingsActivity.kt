package com.echodream.screensaver.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.view.View
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.echodream.screensaver.data.CityConfig
import com.echodream.screensaver.data.DreamConfig
import com.echodream.screensaver.data.DreamPreferences
import com.echodream.screensaver.data.FontFamilyOption
import com.echodream.screensaver.data.PaletteCatalog
import com.echodream.screensaver.data.WeatherIconMode
import com.echodream.screensaver.data.WidgetType
import com.echodream.screensaver.databinding.ActivitySettingsBinding
import com.echodream.screensaver.ui.preview.PreviewActivity
import com.echodream.screensaver.network.OpenMeteoClient
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: DreamPreferences
    private lateinit var weatherClient: OpenMeteoClient
    private var selectedCity: CityConfig? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = DreamPreferences(this)
        weatherClient = OpenMeteoClient(this)
        val current = prefs.load()
        selectedCity = current.city

        setupSpinners(current)
        bindValues(current)
        setupFlipClockOptions()
        setupBrightnessControls()

        binding.btnSearchCity.setOnClickListener {
            val q = binding.inputCityQuery.text.toString()
            if (q.isBlank()) return@setOnClickListener
            lifecycleScope.launch {
                val results = weatherClient.searchCities(q)
                if (results.isEmpty()) {
                    Toast.makeText(this@SettingsActivity, "No city found", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val labels = results.map { "${it.name} (${it.latitude}, ${it.longitude})" }.toTypedArray()
                AlertDialog.Builder(this@SettingsActivity)
                    .setTitle("Select city")
                    .setItems(labels) { _, idx ->
                        selectedCity = results[idx]
                        binding.tvSelectedCity.text = "Selected city: ${results[idx].name}"
                    }
                    .show()
            }
        }

        binding.btnSave.setOnClickListener {
            if (saveConfig()) {
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnPreview.setOnClickListener {
            if (saveConfig()) {
                startActivity(Intent(this, PreviewActivity::class.java))
            }
        }
    }

    private fun setupSpinners(current: DreamConfig) {
        binding.spinnerPalette.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            PaletteCatalog.palettes.map { "${it.id + 1}. ${it.name}" }
        )
        val widgets = WidgetType.entries.map { it.label }
        val fonts = FontFamilyOption.entries.map { it.label }
        val modes = WeatherIconMode.entries.map { it.label }

        binding.spinnerLeftWidget.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, widgets)
        binding.spinnerRightWidget.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, widgets)
        binding.spinnerLeftFont.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fonts)
        binding.spinnerRightFont.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fonts)
        binding.spinnerLeftIconMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, modes)
        binding.spinnerRightIconMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, modes)

        binding.spinnerPalette.setSelection(current.paletteId)
        binding.palettePreview.setPalette(PaletteCatalog.get(current.paletteId))
        binding.spinnerPalette.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                binding.palettePreview.setPalette(PaletteCatalog.get(position))
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
    }

    private fun bindValues(current: DreamConfig) {
        binding.spinnerLeftWidget.setSelection(current.leftColumn.widgetType.ordinal)
        binding.spinnerRightWidget.setSelection(current.rightColumn.widgetType.ordinal)
        binding.spinnerLeftFont.setSelection(current.leftColumn.fontFamily.ordinal)
        binding.spinnerRightFont.setSelection(current.rightColumn.fontFamily.ordinal)
        binding.spinnerLeftIconMode.setSelection(current.leftColumn.weatherIconMode.ordinal)
        binding.spinnerRightIconMode.setSelection(current.rightColumn.weatherIconMode.ordinal)
        binding.tvSelectedCity.text = "Selected city: ${current.city?.name ?: "none"}"
        binding.cbCalendarNav.isChecked = current.enableCalendarNavigation
        binding.cbPixelShift.isChecked = current.enablePixelShift
        binding.cbDithering.isChecked = current.enableDithering
        binding.cbLeftDarkFlip.isChecked = current.leftColumn.darkFlipClock
        binding.cbRightDarkFlip.isChecked = current.rightColumn.darkFlipClock
        binding.seekDayBrightness.progress = current.dayBrightnessPercent
        binding.tvDayBrightness.text = "Day brightness: ${current.dayBrightnessPercent}%"
        binding.seekNightBrightness.progress = current.nightBrightnessPercent
        binding.tvNightBrightness.text = "Night brightness: ${current.nightBrightnessPercent}%"
    }

    private fun setupFlipClockOptions() {
        bindFlipClockOption(binding.spinnerLeftWidget, binding.cbLeftDarkFlip)
        bindFlipClockOption(binding.spinnerRightWidget, binding.cbRightDarkFlip)
    }

    private fun bindFlipClockOption(spinner: Spinner, option: View) {
        fun updateVisibility() {
            val selected = WidgetType.entries.getOrNull(spinner.selectedItemPosition)
            option.visibility = if (selected == WidgetType.FLIP_CLOCK) View.VISIBLE else View.GONE
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) = updateVisibility()

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        updateVisibility()
    }

    private fun setupBrightnessControls() {
        binding.seekDayBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding.tvDayBrightness.text = "Day brightness: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
        binding.seekNightBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding.tvNightBrightness.text = "Night brightness: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    private fun saveConfig(): Boolean {
        val leftType = WidgetType.entries[binding.spinnerLeftWidget.selectedItemPosition]
        val rightType = WidgetType.entries[binding.spinnerRightWidget.selectedItemPosition]
        val config = DreamConfig(
            paletteId = binding.spinnerPalette.selectedItemPosition,
            leftColumn = prefs.load().leftColumn.copy(
                widgetType = leftType,
                fontFamily = FontFamilyOption.entries[binding.spinnerLeftFont.selectedItemPosition],
                weatherIconMode = WeatherIconMode.entries[binding.spinnerLeftIconMode.selectedItemPosition],
                darkFlipClock = binding.cbLeftDarkFlip.isChecked
            ),
            rightColumn = prefs.load().rightColumn.copy(
                widgetType = rightType,
                fontFamily = FontFamilyOption.entries[binding.spinnerRightFont.selectedItemPosition],
                weatherIconMode = WeatherIconMode.entries[binding.spinnerRightIconMode.selectedItemPosition],
                darkFlipClock = binding.cbRightDarkFlip.isChecked
            ),
            city = selectedCity,
            enableCalendarNavigation = binding.cbCalendarNav.isChecked,
            enablePixelShift = binding.cbPixelShift.isChecked,
            enableDithering = binding.cbDithering.isChecked,
            dayBrightnessPercent = binding.seekDayBrightness.progress.coerceAtLeast(1),
            nightBrightnessPercent = binding.seekNightBrightness.progress.coerceAtLeast(1)
        )

        if (config.requiresWeather() && config.city == null) {
            Toast.makeText(this, "City is mandatory when weather is enabled", Toast.LENGTH_LONG).show()
            return false
        }

        prefs.save(config)
        return true
    }
}