package com.echodream.screensaver.network

import android.content.Context
import com.echodream.screensaver.data.CityConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double
)

data class HourlyForecast(
    val time: String,
    val weatherCode: Int,
    val temperatureC: Double
)

data class WeatherSnapshot(
    val cityName: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val fetchedAtMs: Long,
    val daily: List<DailyForecast>,
    val hourly: List<HourlyForecast> = emptyList()
) {
    fun ageMs(nowMs: Long = System.currentTimeMillis()): Long = (nowMs - fetchedAtMs).coerceAtLeast(0L)
    fun isStale24h(nowMs: Long = System.currentTimeMillis()): Boolean = ageMs(nowMs) >= 24 * 60 * 60 * 1000L
}

sealed class WeatherResult {
    val requiresRetry: Boolean
        get() = this is CachedError || this is ErrorNoCache

    data class Fresh(val data: WeatherSnapshot) : WeatherResult()
    data class CachedError(val data: WeatherSnapshot, val stale24h: Boolean) : WeatherResult()
    data class ErrorNoCache(val message: String) : WeatherResult()
}

class OpenMeteoClient(private val context: Context) {

    private val cachePrefs = context.applicationContext
        .getSharedPreferences("echodream_weather_cache", Context.MODE_PRIVATE)

    suspend fun searchCities(query: String): List<CityConfig> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=5&language=en&format=json"
        val json = httpGet(url) ?: return@withContext emptyList()
        val results = JSONObject(json).optJSONArray("results") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until results.length()) {
                val item = results.getJSONObject(i)
                val name = item.optString("name")
                val country = item.optString("country_code")
                add(
                    CityConfig(
                        name = if (country.isNotBlank()) "$name ($country)" else name,
                        latitude = item.getDouble("latitude"),
                        longitude = item.getDouble("longitude")
                    )
                )
            }
        }
    }

    suspend fun fetchWeather(city: CityConfig): WeatherResult = withContext(Dispatchers.IO) {
        val key = cacheKey(city)
        fetchMutex.withLock {
            val cached = cachePrefs.getString(key, null)?.let { deserialize(it) }
            if (cached != null && cached.ageMs() < FRESH_CACHE_TTL_MS) {
                return@withLock WeatherResult.Fresh(cached)
            }

            val url = "https://api.open-meteo.com/v1/forecast?latitude=${city.latitude}&longitude=${city.longitude}" +
                "&current=temperature_2m,weather_code&hourly=temperature_2m,weather_code" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto"
            val raw = httpGet(url)
            val snapshot = raw?.let { response ->
                runCatching {
                    val root = JSONObject(response)
                    val current = root.getJSONObject("current")
                    val dailyObj = root.getJSONObject("daily")
                    val times = dailyObj.getJSONArray("time")
                    val codes = dailyObj.getJSONArray("weather_code")
                    val maxs = dailyObj.getJSONArray("temperature_2m_max")
                    val mins = dailyObj.getJSONArray("temperature_2m_min")
                    val daily = (0 until minOf(times.length(), 7)).map { i ->
                        DailyForecast(times.getString(i), codes.getInt(i), maxs.getDouble(i), mins.getDouble(i))
                    }
                    val hourly = root.optJSONObject("hourly")?.let { hourlyObject ->
                        val hourlyTimes = hourlyObject.optJSONArray("time")
                        val hourlyCodes = hourlyObject.optJSONArray("weather_code")
                        val hourlyTemps = hourlyObject.optJSONArray("temperature_2m")
                        if (hourlyTimes == null || hourlyCodes == null || hourlyTemps == null) {
                            emptyList()
                        } else {
                            val hourlyCount = minOf(hourlyTimes.length(), hourlyCodes.length(), hourlyTemps.length())
                            val currentTime = current.optString("time")
                            val firstUpcomingHour = (0 until hourlyCount)
                                .firstOrNull { hourlyTimes.getString(it) > currentTime } ?: hourlyCount
                            (firstUpcomingHour until minOf(firstUpcomingHour + 5, hourlyCount)).map { i ->
                                HourlyForecast(
                                    hourlyTimes.getString(i),
                                    hourlyCodes.getInt(i),
                                    hourlyTemps.getDouble(i)
                                )
                            }
                        }
                    }.orEmpty()
                    WeatherSnapshot(
                        cityName = city.name,
                        temperatureC = current.getDouble("temperature_2m"),
                        weatherCode = current.getInt("weather_code"),
                        fetchedAtMs = System.currentTimeMillis(),
                        daily = daily,
                        hourly = hourly
                    )
                }.getOrNull()
            }
            if (snapshot != null) {
                cachePrefs.edit().putString(key, serialize(snapshot)).apply()
                return@withLock WeatherResult.Fresh(snapshot)
            }

            if (cached != null) {
                WeatherResult.CachedError(cached, cached.isStale24h())
            } else {
                WeatherResult.ErrorNoCache("Network error: no cached weather")
            }
        }
    }

    private fun httpGet(urlString: String): String? = runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
        }
        try {
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun cacheKey(city: CityConfig) = "w_${city.latitude}_${city.longitude}"

    companion object {
        const val FRESH_CACHE_TTL_MS = 10 * 60 * 1000L
        const val REFRESH_INTERVAL_MS = FRESH_CACHE_TTL_MS
        const val INITIAL_RETRY_DELAY_MS = 60 * 1000L
        const val MAX_RETRY_DELAY_MS = 10 * 60 * 1000L
        private val fetchMutex = Mutex()
    }

    private fun serialize(s: WeatherSnapshot): String = JSONObject().apply {
        put("cityName", s.cityName)
        put("temp", s.temperatureC)
        put("code", s.weatherCode)
        put("ts", s.fetchedAtMs)
        put("daily", org.json.JSONArray().apply {
            s.daily.forEach { day ->
                put(JSONObject().apply {
                    put("date", day.date)
                    put("code", day.weatherCode)
                    put("max", day.tempMaxC)
                    put("min", day.tempMinC)
                })
            }
        })
        put("hourly", org.json.JSONArray().apply {
            s.hourly.forEach { hour ->
                put(JSONObject().apply {
                    put("time", hour.time)
                    put("code", hour.weatherCode)
                    put("temp", hour.temperatureC)
                })
            }
        })
    }.toString()

    private fun deserialize(raw: String): WeatherSnapshot? = runCatching {
        val o = JSONObject(raw)
        val daily = mutableListOf<DailyForecast>()
        val dailyJson = o.optJSONArray("daily")
        if (dailyJson != null) {
            for (i in 0 until dailyJson.length()) {
                val day = dailyJson.getJSONObject(i)
                daily.add(
                    DailyForecast(
                        date = day.getString("date"),
                        weatherCode = day.getInt("code"),
                        tempMaxC = day.getDouble("max"),
                        tempMinC = day.getDouble("min")
                    )
                )
            }
        }
        val hourly = mutableListOf<HourlyForecast>()
        val hourlyJson = o.optJSONArray("hourly")
        if (hourlyJson != null) {
            for (i in 0 until hourlyJson.length()) {
                val hour = hourlyJson.getJSONObject(i)
                hourly.add(
                    HourlyForecast(
                        time = hour.getString("time"),
                        weatherCode = hour.getInt("code"),
                        temperatureC = hour.getDouble("temp")
                    )
                )
            }
        }
        WeatherSnapshot(
            o.getString("cityName"),
            o.getDouble("temp"),
            o.getInt("code"),
            o.getLong("ts"),
            daily,
            hourly
        )
    }.getOrNull()
}