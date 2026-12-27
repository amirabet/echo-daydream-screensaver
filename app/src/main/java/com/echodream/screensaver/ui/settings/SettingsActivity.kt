package com.echodream.screensaver.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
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
    private val widgetAvailabilityChecks = mutableMapOf<WidgetType, Pair<CheckBox, CheckBox>>()
    private var leftWidgetOptions: List<WidgetType> = WidgetType.entries
    private var rightWidgetOptions: List<WidgetType> = WidgetType.entries

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureDropdownWidths()

        prefs = DreamPreferences(this)
        weatherClient = OpenMeteoClient(this)
        val current = prefs.load()
        selectedCity = current.city

        setupSpinners(current)
        bindValues(current)
        setupWidgetAvailability(current)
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

    private fun configureDropdownWidths() {
        binding.root.post {
            val contentWidth = binding.root.width - binding.root.paddingLeft - binding.root.paddingRight
            val dropdownWidth = (contentWidth * 0.7f).toInt()
            listOf(
                binding.spinnerPalette,
                binding.spinnerLeftWidget,
                binding.spinnerLeftFont,
                binding.spinnerLeftIconMode,
                binding.spinnerRightWidget,
                binding.spinnerRightFont,
                binding.spinnerRightIconMode
            ).forEach { spinner ->
                val params = spinner.layoutParams
                params.width = dropdownWidth
                if (params is LinearLayout.LayoutParams) params.gravity = Gravity.START
                spinner.layoutParams = params
                spinner.dropDownWidth = dropdownWidth
                spinner.dropDownHorizontalOffset = 0
            }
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
        binding.tvDayBrightness.text =
            "Day brightness (07:00-20:59): ${current.dayBrightnessPercent}%"
        binding.seekNightBrightness.progress = current.nightBrightnessPercent
        binding.tvNightBrightness.text =
            "Night brightness (21:00-06:59): ${current.nightBrightnessPercent}%"
    }

    private fun setupWidgetAvailability(current: DreamConfig) {
        val container = binding.widgetAvailabilityContainer
        container.removeAllViews()
        widgetAvailabilityChecks.clear()

        WidgetType.entries.forEach { widgetType ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }
            val label = TextView(this).apply {
                text = widgetType.label
                setTextColor(getColor(android.R.color.white))
                layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f)
            }
            val left = availabilityCheckBox(widgetType, isLeft = true).apply {
                isChecked = widgetType in current.leftAvailableWidgets
            }
            val right = availabilityCheckBox(widgetType, isLeft = false).apply {
                isChecked = widgetType in current.rightAvailableWidgets
            }
            row.addView(label)
            row.addView(left)
            row.addView(right)
            container.addView(row)
            widgetAvailabilityChecks[widgetType] = left to right
        }

        widgetAvailabilityChecks.forEach { (_, checks) ->
            checks.first.setOnCheckedChangeListener { _, isChecked ->
                handleAvailabilityChange(checks.first, isChecked, isLeft = true)
            }
            checks.second.setOnCheckedChangeListener { _, isChecked ->
                handleAvailabilityChange(checks.second, isChecked, isLeft = false)
            }
        }
        refreshWidgetOptions(isLeft = true)
        refreshWidgetOptions(isLeft = false)
    }

    private fun availabilityCheckBox(widgetType: WidgetType, isLeft: Boolean) =
        CheckBox(this).apply {
            contentDescription = "${widgetType.label} available in ${if (isLeft) "left" else "right"} column"
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        }

    private fun handleAvailabilityChange(checkBox: CheckBox, isChecked: Boolean, isLeft: Boolean) {
        if (!isChecked && availableWidgets(isLeft).isEmpty()) {
            checkBox.isChecked = true
            Toast.makeText(this, "Keep at least one widget enabled for each column", Toast.LENGTH_SHORT).show()
            return
        }
        refreshWidgetOptions(isLeft)
    }

    private fun refreshWidgetOptions(isLeft: Boolean) {
        val spinner = if (isLeft) binding.spinnerLeftWidget else binding.spinnerRightWidget
        val previousSelection = selectedWidgetType(isLeft)
        val options = availableWidgets(isLeft).toList()
        if (options.isEmpty()) return

        val selection = previousSelection?.takeIf { it in options } ?: options.first()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            options.map { it.label }
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        if (isLeft) leftWidgetOptions = options else rightWidgetOptions = options
        spinner.adapter = adapter
        spinner.setSelection(options.indexOf(selection))
    }

    private fun selectedWidgetType(isLeft: Boolean): WidgetType? {
        val spinner = if (isLeft) binding.spinnerLeftWidget else binding.spinnerRightWidget
        val options = if (isLeft) leftWidgetOptions else rightWidgetOptions
        return options.getOrNull(spinner.selectedItemPosition)
    }

    private fun availableWidgets(isLeft: Boolean): Set<WidgetType> =
        widgetAvailabilityChecks.mapNotNull { (widgetType, checks) ->
            if ((if (isLeft) checks.first else checks.second).isChecked) widgetType else null
        }.toSet()

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun setupBrightnessControls() {
        binding.seekDayBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding.tvDayBrightness.text = "Day brightness (07:00-20:59): $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
        binding.seekNightBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding.tvNightBrightness.text = "Night brightness (21:00-06:59): $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    private fun saveConfig(): Boolean {
        val previous = prefs.load()
        val leftType = selectedWidgetType(isLeft = true) ?: return false
        val rightType = selectedWidgetType(isLeft = false) ?: return false
        val config = DreamConfig(
            paletteId = binding.spinnerPalette.selectedItemPosition,
            leftColumn = previous.leftColumn.copy(
                widgetType = leftType,
                fontFamily = FontFamilyOption.entries[binding.spinnerLeftFont.selectedItemPosition],
                weatherIconMode = WeatherIconMode.entries[binding.spinnerLeftIconMode.selectedItemPosition],
                darkFlipClock = binding.cbLeftDarkFlip.isChecked
            ),
            rightColumn = previous.rightColumn.copy(
                widgetType = rightType,
                fontFamily = FontFamilyOption.entries[binding.spinnerRightFont.selectedItemPosition],
                weatherIconMode = WeatherIconMode.entries[binding.spinnerRightIconMode.selectedItemPosition],
                darkFlipClock = binding.cbRightDarkFlip.isChecked
            ),
            leftAvailableWidgets = availableWidgets(isLeft = true),
            rightAvailableWidgets = availableWidgets(isLeft = false),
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