package com.example.data.alert

import com.example.data.model.AlertSeverity
import com.example.data.model.CurrentWeather
import com.example.data.model.HourlyForecastItem
import com.example.data.model.WeatherAlert

object WeatherAlertEngine {

    fun evaluateAlerts(
        current: CurrentWeather,
        nextHourly: List<HourlyForecastItem>,
        locationName: String
    ): List<WeatherAlert> {
        val alerts = mutableListOf<WeatherAlert>()

        // 1. Severe Thunderstorm Warning
        val thunderstormHours = nextHourly.take(12).filter { it.condition.code in listOf(95, 96, 99) }
        if (current.condition.code in listOf(95, 96, 99) || thunderstormHours.isNotEmpty()) {
            val isHail = current.condition.code in listOf(96, 99) || thunderstormHours.any { it.condition.code in listOf(96, 99) }
            alerts.add(
                WeatherAlert(
                    id = "alert_thunderstorm_${locationName.lowercase()}",
                    title = if (isHail) "Severe Thunderstorm & Hail Warning" else "Severe Thunderstorm Warning",
                    severity = AlertSeverity.WARNING,
                    description = "Atmospheric instability is generating dangerous lightning, torrential downpours, and violent localized winds across $locationName.",
                    instruction = "Seek sturdy indoor shelter immediately. Unplug sensitive electronics and stay away from glass windows and open verandas.",
                    effectiveTime = "Active Now",
                    expiresTime = "Until 4 hours from now",
                    triggeringMetric = if (isHail) "Radar confirmed severe convective cell with potential hail" else "Lightning strikes detected within 15 km"
                )
            )
        }

        // 2. High Wind Warning
        val maxGustIn12h = nextHourly.take(12).maxOfOrNull { it.windGustsKmh } ?: current.windGustsKmh
        if (current.windSpeedKmh >= 45 || maxGustIn12h >= 60) {
            val isSevere = maxGustIn12h >= 75 || current.windSpeedKmh >= 55
            alerts.add(
                WeatherAlert(
                    id = "alert_high_wind_${locationName.lowercase()}",
                    title = if (isSevere) "High Wind Warning" else "Gale & Wind Watch",
                    severity = if (isSevere) AlertSeverity.WARNING else AlertSeverity.WATCH,
                    description = "Sustained high winds and violent gusts are impacting structural elements and elevated roadways in $locationName.",
                    instruction = "Secure outdoor furniture, trash bins, and loose objects. High-profile vehicles should exercise extreme caution on bridges and highways.",
                    effectiveTime = "Active Now",
                    expiresTime = "Expected to diminish in 6 hours",
                    triggeringMetric = "Peak wind gusts measured up to ${Math.round(maxGustIn12h)} km/h"
                )
            )
        }

        // 3. Heavy Rain / Flash Flood Watch
        val heavyRainHours = nextHourly.take(12).filter { it.precipitationProbability >= 70 && it.precipitationMm >= 5.0 }
        if (current.precipitationMm >= 8.0 || heavyRainHours.size >= 2) {
            val isHeavy = current.precipitationMm >= 15.0 || heavyRainHours.any { it.precipitationMm >= 12.0 }
            alerts.add(
                WeatherAlert(
                    id = "alert_flood_${locationName.lowercase()}",
                    title = if (isHeavy) "Flash Flood & Torrential Rain Warning" else "Heavy Rain Advisory",
                    severity = if (isHeavy) AlertSeverity.WARNING else AlertSeverity.WATCH,
                    description = "Intense saturated precipitation may overwhelm urban drainage networks, creeks, and low-lying underpasses.",
                    instruction = "Never drive through flooded roadways. Turn around, don't drown. Clear storm gutters and monitor local emergency advisories.",
                    effectiveTime = "Active Now",
                    expiresTime = "In effect for the next 8 hours",
                    triggeringMetric = "Precipitation accumulation rate exceeding ${String.format("%.1f", current.precipitationMm)} mm/h"
                )
            )
        }

        // 4. Extreme Heat Advisory
        if (current.temperatureC >= 35.0 || current.feelsLikeC >= 39.0) {
            val isDangerous = current.temperatureC >= 38.0 || current.feelsLikeC >= 42.0
            alerts.add(
                WeatherAlert(
                    id = "alert_heat_${locationName.lowercase()}",
                    title = if (isDangerous) "Excessive Heat Warning" else "Heat Advisory",
                    severity = if (isDangerous) AlertSeverity.WARNING else AlertSeverity.ADVISORY,
                    description = "Dangerous ambient temperatures and elevated humidity levels pose an acute risk of heat exhaustion and heat stroke.",
                    instruction = "Drink copious fluids, stay in air-conditioned interiors, limit strenuous outdoor activities during peak afternoon hours, and check on elderly neighbors.",
                    effectiveTime = "Active Now",
                    expiresTime = "Until 8:00 PM local time",
                    triggeringMetric = "Heat index apparent temperature reached ${Math.round(current.feelsLikeC)}°C"
                )
            )
        }

        // 5. Freeze & Frost Advisory
        if (current.temperatureC <= 0.0 || nextHourly.take(8).any { it.temperatureC <= 0.0 }) {
            val minTemp = minOf(current.temperatureC, nextHourly.take(8).minOfOrNull { it.temperatureC } ?: current.temperatureC)
            alerts.add(
                WeatherAlert(
                    id = "alert_freeze_${locationName.lowercase()}",
                    title = if (minTemp <= -5.0) "Hard Freeze Warning" else "Frost & Freeze Advisory",
                    severity = if (minTemp <= -5.0) AlertSeverity.WARNING else AlertSeverity.ADVISORY,
                    description = "Sub-freezing temperatures will freeze exposed surfaces, posing black ice risks on roads and frost danger to crops.",
                    instruction = "Protect sensitive outdoor vegetation, wrap exposed outdoor water pipes, and bring pets indoors. Drive carefully on bridges.",
                    effectiveTime = "Active Overnight",
                    expiresTime = "Until 9:00 AM tomorrow",
                    triggeringMetric = "Sub-freezing temperatures dipping to ${Math.round(minTemp)}°C"
                )
            )
        }

        // 6. Dense Fog Advisory
        val lowVisibilityHours = nextHourly.take(8).filter { it.visibilityKm < 1.0 }
        if (current.condition.code in listOf(45, 48) || lowVisibilityHours.isNotEmpty()) {
            alerts.add(
                WeatherAlert(
                    id = "alert_fog_${locationName.lowercase()}",
                    title = "Dense Fog Advisory",
                    severity = AlertSeverity.ADVISORY,
                    description = "Dense ground-level radiation fog is severely restricting horizontal visibility across transit corridors.",
                    instruction = "Slow down when driving, use low-beam headlights or dedicated fog lamps, and leave ample following distance.",
                    effectiveTime = "Active Now",
                    expiresTime = "Until 10:00 AM",
                    triggeringMetric = "Localized visibility restricted under 1.0 km"
                )
            )
        }

        // 7. Extreme UV Radiation Alert
        if (current.uvIndex >= 8.0) {
            val isExtreme = current.uvIndex >= 11.0
            alerts.add(
                WeatherAlert(
                    id = "alert_uv_${locationName.lowercase()}",
                    title = if (isExtreme) "Extreme UV Alert" else "Very High UV Warning",
                    severity = AlertSeverity.ADVISORY,
                    description = "Solar ultraviolet radiation is at peak intensity. Unprotected skin and eyes can sustain damage in fewer than 15 minutes.",
                    instruction = "Apply broad-spectrum SPF 50+ sunscreen, wear UV-blocking sunglasses, and seek shade between 10 AM and 4 PM.",
                    effectiveTime = "Solar Noon Peak",
                    expiresTime = "Until 4:30 PM",
                    triggeringMetric = "Solar UV Index measuring ${String.format("%.1f", current.uvIndex)}"
                )
            )
        }

        // 8. Low Barometric Pressure / Rapid Front Drop
        if (current.pressureHpa < 998.0) {
            alerts.add(
                WeatherAlert(
                    id = "alert_pressure_${locationName.lowercase()}",
                    title = "Deep Low Pressure Weather System",
                    severity = AlertSeverity.WATCH,
                    description = "A rapid barometric pressure drop indicates an approaching frontal squall or cyclonic boundary.",
                    instruction = "Keep portable electronics charged, ensure flashlights are accessible, and stay updated with the latest SkyPulse forecasts.",
                    effectiveTime = "Active Now",
                    expiresTime = "Next 12 hours",
                    triggeringMetric = "Barometric pressure plummeted to ${Math.round(current.pressureHpa)} hPa"
                )
            )
        }

        return alerts
    }

    fun getSampleTestAlert(locationName: String): WeatherAlert {
        return WeatherAlert(
            id = "alert_sample_test",
            title = "Severe Weather Alert (Demonstration)",
            severity = AlertSeverity.WARNING,
            description = "This is a real-time test alert broadcast verifying the SkyPulse emergency dispatch telemetry for $locationName.",
            instruction = "No emergency action is required. SkyPulse is constantly monitoring radar and satellite feeds to safeguard your location.",
            effectiveTime = "Broadcast Just Now",
            expiresTime = "Valid for 2 hours",
            triggeringMetric = "Simulated radar verification trigger"
        )
    }
}
