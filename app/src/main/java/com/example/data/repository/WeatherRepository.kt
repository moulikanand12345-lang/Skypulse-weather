package com.example.data.repository

import com.example.data.alert.WeatherAlertEngine
import com.example.data.local.SavedLocationDao
import com.example.data.local.SavedLocationEntity
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastItem
import com.example.data.model.GeocodingResult
import com.example.data.model.HourlyForecastItem
import com.example.data.model.LocationItem
import com.example.data.model.OpenMeteoResponse
import com.example.data.model.WeatherAlert
import com.example.data.model.WeatherConditionMapper
import com.example.data.model.WeatherDashboardData
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WeatherRepository(
    private val savedLocationDao: SavedLocationDao
) {

    val savedLocations: Flow<List<LocationItem>> = savedLocationDao.getAllSavedLocations().map { list ->
        list.map { entity ->
            LocationItem(
                name = entity.name,
                country = entity.country,
                region = entity.region,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isFavorite = entity.isFavorite
            )
        }
    }

    suspend fun fetchWeather(location: LocationItem): WeatherDashboardData = withContext(Dispatchers.IO) {
        val response = NetworkClient.forecastApi.getForecast(
            latitude = location.latitude,
            longitude = location.longitude
        )

        val current = parseCurrent(response)
        val fiveDayHourly = parseFiveDayHourly(response)
        val fiveDayDaily = parseFiveDayDaily(response)
        val alerts = WeatherAlertEngine.evaluateAlerts(
            current = current,
            nextHourly = fiveDayHourly,
            locationName = location.name
        )

        // Cache weather summary in local db if already saved
        val locationId = generateLocationId(location.latitude, location.longitude)
        if (savedLocationDao.getLocationById(locationId) != null) {
            savedLocationDao.updateCachedWeather(
                id = locationId,
                tempC = current.temperatureC,
                code = current.condition.code,
                title = current.condition.title,
                now = System.currentTimeMillis()
            )
        }

        WeatherDashboardData(
            location = location,
            current = current,
            fiveDayHourly = fiveDayHourly,
            fiveDayDaily = fiveDayDaily,
            activeAlerts = alerts
        )
    }

    suspend fun searchLocations(query: String): List<LocationItem> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        try {
            val response = NetworkClient.geocodingApi.searchCity(name = query.trim())
            response.results?.map { item ->
                LocationItem(
                    name = item.name,
                    country = item.country ?: item.countryCode.orEmpty(),
                    region = item.admin1,
                    latitude = item.latitude,
                    longitude = item.longitude
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveLocation(location: LocationItem, isFavorite: Boolean = true) = withContext(Dispatchers.IO) {
        val id = generateLocationId(location.latitude, location.longitude)
        val entity = SavedLocationEntity(
            id = id,
            name = location.name,
            country = location.country,
            region = location.region,
            latitude = location.latitude,
            longitude = location.longitude,
            isFavorite = isFavorite
        )
        savedLocationDao.insertOrUpdate(entity)
    }

    suspend fun removeLocation(location: LocationItem) = withContext(Dispatchers.IO) {
        val id = generateLocationId(location.latitude, location.longitude)
        savedLocationDao.deleteById(id)
    }

    suspend fun toggleFavorite(location: LocationItem, isFav: Boolean) = withContext(Dispatchers.IO) {
        val id = generateLocationId(location.latitude, location.longitude)
        if (savedLocationDao.getLocationById(id) != null) {
            savedLocationDao.updateFavorite(id, isFav)
        } else {
            saveLocation(location, isFav)
        }
    }

    suspend fun isLocationSaved(location: LocationItem): Boolean = withContext(Dispatchers.IO) {
        val id = generateLocationId(location.latitude, location.longitude)
        savedLocationDao.getLocationById(id) != null
    }

    private fun generateLocationId(lat: Double, lon: Double): String {
        return String.format(Locale.US, "%.3f_%.3f", lat, lon)
    }

    private fun parseCurrent(response: OpenMeteoResponse): CurrentWeather {
        val curr = response.current
        val isDay = (curr?.isDay ?: 1) == 1
        val code = curr?.weatherCode ?: 0
        val condition = WeatherConditionMapper.getCondition(code, isDay)

        val minToday = response.daily?.temperature2mMin?.firstOrNull() ?: (curr?.temperature2m ?: 20.0) - 4
        val maxToday = response.daily?.temperature2mMax?.firstOrNull() ?: (curr?.temperature2m ?: 20.0) + 4

        return CurrentWeather(
            temperatureC = curr?.temperature2m ?: 0.0,
            feelsLikeC = curr?.apparentTemperature ?: curr?.temperature2m ?: 0.0,
            humidityPercent = curr?.relativeHumidity2m ?: 50,
            condition = condition,
            isDay = isDay,
            precipitationMm = curr?.precipitation ?: 0.0,
            windSpeedKmh = curr?.windSpeed10m ?: 0.0,
            windGustsKmh = curr?.windGusts10m ?: 0.0,
            windDirectionDegrees = curr?.windDirection10m ?: 0,
            pressureHpa = curr?.pressureMsl ?: curr?.surfacePressure ?: 1013.25,
            uvIndex = curr?.uvIndex ?: 0.0,
            cloudCoverPercent = curr?.cloudCover ?: 0,
            timeIso = curr?.time.orEmpty(),
            minTempTodayC = minToday,
            maxTempTodayC = maxToday
        )
    }

    private fun parseFiveDayHourly(response: OpenMeteoResponse): List<HourlyForecastItem> {
        val hourly = response.hourly ?: return emptyList()
        val times = hourly.time
        if (times.isEmpty()) return emptyList()

        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        val hourDisplayFormat = SimpleDateFormat("h a", Locale.US)
        val dateDisplayFormat = SimpleDateFormat("EEE, MMM d", Locale.US)

        val items = mutableListOf<HourlyForecastItem>()
        val baseDateStr = times.firstOrNull()?.substringBefore("T") ?: ""

        for (i in times.indices) {
            val timeStr = times[i]
            val datePart = timeStr.substringBefore("T")
            val hourPart = timeStr.substringAfter("T")

            // Calculate day index (0 to 4 for 5 days)
            val dayIndex = calculateDayDifference(baseDateStr, datePart)
            if (dayIndex > 4) {
                // We keep up to 5 complete days (0, 1, 2, 3, 4)
                continue
            }

            var formattedHour = hourPart
            var formattedDate = datePart
            try {
                val parsed = isoFormat.parse(timeStr)
                if (parsed != null) {
                    formattedHour = hourDisplayFormat.format(parsed)
                    formattedDate = dateDisplayFormat.format(parsed)
                }
            } catch (_: Exception) {}

            val isDay = hourly.isDay?.getOrNull(i)?.let { it == 1 } ?: true
            val code = hourly.weatherCode.getOrNull(i) ?: 0
            val condition = WeatherConditionMapper.getCondition(code, isDay)

            val temp = hourly.temperature2m.getOrNull(i) ?: 0.0
            val feelsLike = hourly.apparentTemperature.getOrNull(i) ?: temp
            val rainProb = hourly.precipitationProbability.getOrNull(i) ?: 0
            val rainMm = hourly.precipitation.getOrNull(i) ?: 0.0
            val windSpd = hourly.windSpeed10m.getOrNull(i) ?: 0.0
            val windGust = hourly.windGusts10m?.getOrNull(i) ?: windSpd
            val humidity = hourly.relativeHumidity2m.getOrNull(i) ?: 50
            val uv = hourly.uvIndex.getOrNull(i) ?: 0.0
            val pressure = hourly.surfacePressure?.getOrNull(i) ?: 1013.25
            val visKm = (hourly.visibility?.getOrNull(i) ?: 10000.0) / 1000.0
            val cloud = hourly.cloudCover?.getOrNull(i) ?: 0

            items.add(
                HourlyForecastItem(
                    dateTimeIso = timeStr,
                    formattedHour = formattedHour,
                    formattedDate = formattedDate,
                    dayIndex = dayIndex,
                    temperatureC = temp,
                    feelsLikeC = feelsLike,
                    condition = condition,
                    precipitationProbability = rainProb,
                    precipitationMm = rainMm,
                    windSpeedKmh = windSpd,
                    windGustsKmh = windGust,
                    humidityPercent = humidity,
                    uvIndex = uv,
                    pressureHpa = pressure,
                    visibilityKm = visKm,
                    cloudCoverPercent = cloud,
                    isDay = isDay
                )
            )
        }

        return items
    }

    private fun parseFiveDayDaily(response: OpenMeteoResponse): List<DailyForecastItem> {
        val daily = response.daily ?: return emptyList()
        val times = daily.time
        val items = mutableListOf<DailyForecastItem>()

        val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayOfWeekFormat = SimpleDateFormat("EEEE", Locale.US)
        val shortDateFormat = SimpleDateFormat("MMM d", Locale.US)

        val count = minOf(times.size, 7) // 7-day meteorological outlook
        for (i in 0 until count) {
            val dateStr = times[i]
            var dayOfWeek = "Day ${i + 1}"
            var formattedDate = dateStr
            try {
                val parsed = isoDateFormat.parse(dateStr)
                if (parsed != null) {
                    dayOfWeek = if (i == 0) "Today" else if (i == 1) "Tomorrow" else dayOfWeekFormat.format(parsed)
                    formattedDate = shortDateFormat.format(parsed)
                }
            } catch (_: Exception) {}

            val code = daily.weatherCode.getOrNull(i) ?: 0
            val condition = WeatherConditionMapper.getCondition(code, true)

            items.add(
                DailyForecastItem(
                    dateIso = dateStr,
                    dayOfWeek = dayOfWeek,
                    formattedDate = formattedDate,
                    dayIndex = i,
                    condition = condition,
                    minTempC = daily.temperature2mMin.getOrNull(i) ?: 0.0,
                    maxTempC = daily.temperature2mMax.getOrNull(i) ?: 0.0,
                    precipitationProbability = daily.precipitationProbabilityMax?.getOrNull(i) ?: 0,
                    precipitationSumMm = daily.precipitationSum?.getOrNull(i) ?: 0.0,
                    maxUvIndex = daily.uvIndexMax?.getOrNull(i) ?: 0.0,
                    maxWindSpeedKmh = daily.windSpeed10mMax?.getOrNull(i) ?: 0.0,
                    sunrise = daily.sunrise?.getOrNull(i)?.substringAfter("T") ?: "06:00",
                    sunset = daily.sunset?.getOrNull(i)?.substringAfter("T") ?: "18:00"
                )
            )
        }
        return items
    }

    private fun calculateDayDifference(baseDateStr: String, targetDateStr: String): Int {
        if (baseDateStr.isEmpty() || targetDateStr.isEmpty()) return 0
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = sdf.parse(baseDateStr)
            val d2 = sdf.parse(targetDateStr)
            if (d1 != null && d2 != null) {
                val diffMillis = d2.time - d1.time
                (diffMillis / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
            } else 0
        } catch (_: Exception) {
            0
        }
    }

    companion object {
        val DEFAULT_LOCATIONS = listOf(
            LocationItem(name = "Pindra", country = "India", region = "Uttar Pradesh", latitude = 25.5400, longitude = 82.8500),
            LocationItem(name = "New York", country = "United States", region = "New York", latitude = 40.7128, longitude = -74.0060),
            LocationItem(name = "Varanasi", country = "India", region = "Uttar Pradesh", latitude = 25.3176, longitude = 82.9739),
            LocationItem(name = "Tilhar", country = "India", region = "Uttar Pradesh", latitude = 27.9792, longitude = 79.7424),
            LocationItem(name = "San Francisco", country = "United States", region = "California", latitude = 37.7749, longitude = -122.4194),
            LocationItem(name = "London", country = "United Kingdom", region = "England", latitude = 51.5074, longitude = -0.1278),
            LocationItem(name = "Tokyo", country = "Japan", region = "Tokyo", latitude = 35.6762, longitude = 139.6503)
        )
    }
}
