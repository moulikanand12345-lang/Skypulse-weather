package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.alert.WeatherAlertEngine
import com.example.data.model.AlertSeverity
import com.example.data.model.ConditionIconType
import com.example.data.model.CurrentWeather
import com.example.data.model.HourlyForecastItem
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherConditionMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SkyPulse", appName)
    }

    @Test
    fun `weather condition mapper returns correct clear sky`() {
        val dayCondition = WeatherConditionMapper.getCondition(0, isDay = true)
        assertEquals("Clear Sky", dayCondition.title)
        assertEquals(ConditionIconType.CLEAR_DAY, dayCondition.iconType)

        val nightCondition = WeatherConditionMapper.getCondition(0, isDay = false)
        assertEquals(ConditionIconType.CLEAR_NIGHT, nightCondition.iconType)
    }

    @Test
    fun `temperature unit converts correctly`() {
        val tempC = 20.0
        val tempF = TemperatureUnit.FAHRENHEIT.convert(tempC)
        assertEquals(68.0, tempF, 0.01)
        assertEquals("68°F", TemperatureUnit.FAHRENHEIT.format(tempC))
        assertEquals("20°C", TemperatureUnit.CELSIUS.format(tempC))
    }

    @Test
    fun `weather alert engine detects thunderstorm warning`() {
        val stormCondition = WeatherConditionMapper.getCondition(95, isDay = true)
        val current = CurrentWeather(
            temperatureC = 22.0,
            feelsLikeC = 24.0,
            humidityPercent = 85,
            condition = stormCondition,
            isDay = true,
            precipitationMm = 15.0,
            windSpeedKmh = 40.0,
            windGustsKmh = 65.0,
            windDirectionDegrees = 180,
            pressureHpa = 998.0,
            uvIndex = 2.0,
            cloudCoverPercent = 100,
            timeIso = "2026-10-07T14:00",
            minTempTodayC = 16.0,
            maxTempTodayC = 24.0
        )

        val alerts = WeatherAlertEngine.evaluateAlerts(
            current = current,
            nextHourly = emptyList(),
            locationName = "San Francisco"
        )

        assertTrue(alerts.any { it.severity == AlertSeverity.WARNING && it.title.contains("Thunderstorm") })
    }
}
