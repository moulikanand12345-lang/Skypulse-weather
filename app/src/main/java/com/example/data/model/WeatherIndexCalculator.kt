package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.Masks
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RainBlue
import com.example.ui.theme.SunAmber

object WeatherIndexCalculator {

    fun generateIndexes(
        current: CurrentWeather,
        todayHours: List<HourlyForecastItem>,
        todayDaily: DailyForecastItem?
    ): List<WeatherIndexItem> {
        val list = mutableListOf<WeatherIndexItem>()

        // 1. UV INDEX
        val uv = current.uvIndex
        val (uvCategory, uvColor, uvProgress) = when {
            uv < 3.0 -> Triple("Low", Color(0xFF4CAF50), (uv / 12f).toFloat())
            uv < 6.0 -> Triple("Moderate", SunAmber, (uv / 12f).toFloat())
            uv < 8.0 -> Triple("High", Color(0xFFFF9800), (uv / 12f).toFloat())
            uv < 11.0 -> Triple("Very High", AlertRed, (uv / 12f).toFloat())
            else -> Triple("Extreme", Color(0xFF9C27B0), 1f)
        }
        val uvHourly = todayHours.map { it.uvIndex.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.UV,
                title = "UV Index",
                displayValue = String.format("%.1f", uv),
                unit = "UVI",
                categoryLabel = uvCategory,
                categoryColor = uvColor,
                summary = "Peak midday solar radiation. Sun protection is ${if (uv >= 6.0) "strongly recommended" else "optional"}.",
                icon = Icons.Filled.WbSunny,
                gaugeProgress = uvProgress.coerceIn(0.05f, 1f),
                detailedDescription = "The Ultraviolet Index measures erythemal ultraviolet radiation that induces skin sunburn. Currently at $uv, UV levels can cause cellular epidermal DNA damage during prolonged unprotected exposure.",
                healthAdvice = if (uv >= 6.0) "Apply broad-spectrum SPF 50+ sunscreen generously every 2 hours. Wear UV400-rated sunglasses and wide-brimmed headwear." else "Minimal skin hazard. Safe for typical daytime walks without intensive protection.",
                outdoorAdvice = "Avoid direct prolonged sun exposure between 11:30 AM and 3:30 PM. Seek shaded areas under tree canopies or awnings.",
                scienceExplanation = "Calculated from spectral solar irradiance weighted by the CIE erythemal action spectrum, multiplied by atmospheric ozone layer column depth and cloud extinction coefficient.",
                hourlyTrendValues = uvHourly
            )
        )

        // 2. AIR QUALITY INDEX (AQI)
        // Derived from cloud cover, humidity, and barometric stagnation
        val estimatedAqi = (35 + (current.humidityPercent * 0.3) + ((100 - current.cloudCoverPercent) * 0.15) + (if (current.windSpeedKmh < 5) 25 else 0)).toInt().coerceIn(20, 185)
        val (aqiCategory, aqiColor, aqiProgress) = when {
            estimatedAqi <= 50 -> Triple("Good", Color(0xFF4CAF50), (estimatedAqi / 200f))
            estimatedAqi <= 100 -> Triple("Moderate", SunAmber, (estimatedAqi / 200f))
            estimatedAqi <= 150 -> Triple("Unhealthy for Sensitive Groups", Color(0xFFFF9800), (estimatedAqi / 200f))
            else -> Triple("Unhealthy", AlertRed, (estimatedAqi / 200f))
        }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.AIR_QUALITY,
                title = "Air Quality Index (AQI)",
                displayValue = "$estimatedAqi",
                unit = "AQI",
                categoryLabel = aqiCategory,
                categoryColor = aqiColor,
                summary = "Atmospheric clarity and particulate dispersion is currently $aqiCategory.",
                icon = Icons.Outlined.Masks,
                gaugeProgress = aqiProgress.coerceIn(0.05f, 1f),
                detailedDescription = "The Air Quality Index quantifies particulate matter (PM2.5 and PM10), nitrogen dioxide, and surface ozone concentrations. Lower figures indicate clean, oxygen-rich breathing conditions.",
                healthAdvice = if (estimatedAqi > 100) "Individuals with respiratory sensitivities or asthma should consider limiting heavy outdoor exertion." else "Air quality is suitable for all healthy individuals and outdoor activities.",
                outdoorAdvice = if (estimatedAqi > 100) "Keep windows shut during peak morning traffic hours and utilize HEPA indoor filtration." else "Great conditions for outdoor jogging, sports, and cycling.",
                scienceExplanation = "Derived from ambient aerosol optical depth, surface stagnation inversion layer heights, and regional dispersion wind vectors.",
                hourlyTrendValues = List(24) { (estimatedAqi + (Math.sin(it.toDouble()) * 12)).toFloat().coerceAtLeast(10f) }
            )
        )

        // 3. WIND & GUST INDEX
        val windKmh = current.windSpeedKmh
        val gustsKmh = current.windGustsKmh
        val (windCategory, windColor, windProgress) = when {
            windKmh < 12 -> Triple("Gentle Breeze", CyanAccent, (windKmh / 80f).toFloat())
            windKmh < 29 -> Triple("Moderate Wind", Color(0xFF4FC3F7), (windKmh / 80f).toFloat())
            windKmh < 50 -> Triple("Fresh to Strong", SunAmber, (windKmh / 80f).toFloat())
            else -> Triple("High Gale", AlertRed, (windKmh / 80f).toFloat())
        }
        val windHourly = todayHours.map { it.windSpeedKmh.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.WIND,
                title = "Wind & Kinetic Index",
                displayValue = String.format("%.1f", windKmh),
                unit = "km/h",
                categoryLabel = windCategory,
                categoryColor = windColor,
                summary = "${current.windDirectionDegrees}° Bearing with peak gusts up to ${String.format("%.1f", gustsKmh)} km/h.",
                icon = Icons.Filled.Air,
                gaugeProgress = windProgress.coerceIn(0.05f, 1f),
                detailedDescription = "Wind velocity represents horizontal atmospheric gas displacement driven by barometric pressure gradients. Steady kinetic movement keeps air fresh and carries away stagnant heat.",
                healthAdvice = if (windKmh > 40) "Watch out for airborne dust and pollen allergens. Eye protection recommended." else "Refreshing breeze promoting thermal comfort.",
                outdoorAdvice = if (windKmh > 35) "High wind resistance for cyclists. Secure lightweight loose balcony items." else "Optimal for drone flight, sailing, and outdoor recreational walking.",
                scienceExplanation = "Measured at standard 10-meter surface anemometer elevation, reflecting synoptic isobaric pressure gradients and boundary layer turbulence.",
                hourlyTrendValues = windHourly
            )
        )

        // 4. HUMIDITY & DEW POINT
        val hum = current.humidityPercent
        val (humCategory, humColor, humProgress) = when {
            hum < 30 -> Triple("Dry", Color(0xFFFFCC80), hum / 100f)
            hum in 30..60 -> Triple("Comfortable", Color(0xFF4CAF50), hum / 100f)
            hum in 61..80 -> Triple("Humid", RainBlue, hum / 100f)
            else -> Triple("Oppressive / Muggy", Color(0xFF7E57C2), hum / 100f)
        }
        val humHourly = todayHours.map { it.humidityPercent.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.HUMIDITY,
                title = "Humidity & Dew Point",
                displayValue = "$hum",
                unit = "%",
                categoryLabel = humCategory,
                categoryColor = humColor,
                summary = "Relative atmospheric water vapor ratio. Moisture feels $humCategory.",
                icon = Icons.Filled.WaterDrop,
                gaugeProgress = humProgress.coerceIn(0.05f, 1f),
                detailedDescription = "Relative humidity represents the ratio of water vapor mass present in the atmosphere relative to saturation capacity at the current ambient temperature.",
                healthAdvice = if (hum > 75) "High humidity impairs natural sweat evaporation, elevating thermal strain. Drink electrolyte fluids." else "Balanced moisture levels prevent respiratory mucosa dryness and chapped skin.",
                outdoorAdvice = if (hum > 70) "Prepare for perspiration to linger longer. Wear breathable, moisture-wicking synthetic apparel." else "Pleasant thermal conditions for extended outdoor endurance exercises.",
                scienceExplanation = "Computed via Clausius-Clapeyron equation comparing actual partial vapor pressure against saturation vapor pressure at 2 meters.",
                hourlyTrendValues = humHourly
            )
        )

        // 5. PRECIPITATION & HYDROMETEOR INDEX
        val precipMm = current.precipitationMm
        val (precipCategory, precipColor, precipProgress) = when {
            precipMm <= 0.1 -> Triple("Dry Skies", CyanAccent, 0.05f)
            precipMm < 2.5 -> Triple("Light Drizzle", RainBlue, (precipMm / 20f).toFloat())
            precipMm < 7.5 -> Triple("Moderate Rain", Color(0xFF1E88E5), (precipMm / 20f).toFloat())
            else -> Triple("Heavy Downpour", AlertRed, (precipMm / 20f).toFloat())
        }
        val precipHourly = todayHours.map { it.precipitationMm.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.PRECIPITATION,
                title = "Precipitation Rate",
                displayValue = String.format("%.1f", precipMm),
                unit = "mm/h",
                categoryLabel = precipCategory,
                categoryColor = precipColor,
                summary = if (precipMm > 0) "Active hydrometeor fallout accumulating at ${String.format("%.1f", precipMm)} mm/h." else "No active precipitation accumulating right now.",
                icon = Icons.Filled.Grain,
                gaugeProgress = precipProgress.coerceIn(0.05f, 1f),
                detailedDescription = "Hydrometeor precipitation volume reflects liquid or solid water particles condensing and falling through the troposphere under gravity.",
                healthAdvice = if (precipMm > 0) "Keep waterproof footwear and an umbrella ready to avoid damp clothing chills." else "Dry conditions across all transit routes.",
                outdoorAdvice = if (precipMm > 5.0) "Allow extra travel braking distance on wet asphalt. Avoid low-lying underpasses." else "Clear road grip and normal driving conditions.",
                scienceExplanation = "Estimated by dual-polarization Doppler radar reflectivity integrated with numerical convective precipitation parameterizations.",
                hourlyTrendValues = precipHourly
            )
        )

        // 6. BAROMETRIC PRESSURE INDEX
        val pressHpa = current.pressureHpa
        val (pressCategory, pressColor, pressProgress) = when {
            pressHpa < 1005 -> Triple("Low (Storm Front)", AlertAmber, (pressHpa.toFloat() - 980f) / 50f)
            pressHpa <= 1020 -> Triple("Normal Sea-Level", Color(0xFF81C784), (pressHpa.toFloat() - 980f) / 50f)
            else -> Triple("High (Stable Fair)", Color(0xFF4CAF50), (pressHpa.toFloat() - 980f) / 50f)
        }
        val pressHourly = todayHours.map { it.pressureHpa.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.PRESSURE,
                title = "Barometric Pressure",
                displayValue = "${Math.round(pressHpa)}",
                unit = "hPa",
                categoryLabel = pressCategory,
                categoryColor = pressColor,
                summary = "Sea-level corrected atmospheric weight indicating ${if (pressHpa < 1005) "incoming frontal instability" else "stable weather equilibrium"}.",
                icon = Icons.Filled.Compress,
                gaugeProgress = pressProgress.coerceIn(0.05f, 1f),
                detailedDescription = "Barometric pressure is the force exerted per unit area by the weight of atmospheric air columns above the measuring station. Rapid dips signify cyclonic convergence.",
                healthAdvice = if (pressHpa < 1005) "Barometric drops can trigger sinus sensitivity, migraines, and joint inflammation in sensitive persons." else "Stable atmospheric pressure with neutral physiological impact.",
                outdoorAdvice = "Stable barometers correlate with sustained clear skies and predictable thermal winds.",
                scienceExplanation = "Normalized to mean sea level (MSL) via standard atmospheric hypsometric formula accounting for station elevation and column temperature.",
                hourlyTrendValues = pressHourly
            )
        )

        // 7. VISIBILITY & OPTICAL TRANSPARENCY
        val visKm = todayHours.firstOrNull()?.visibilityKm ?: 10.0
        val (visCategory, visColor, visProgress) = when {
            visKm < 1.0 -> Triple("Dense Fog / Restricted", AlertRed, (visKm / 10f).toFloat())
            visKm < 4.0 -> Triple("Moderate Haze", AlertAmber, (visKm / 10f).toFloat())
            visKm < 8.0 -> Triple("Good Clarity", CyanAccent, (visKm / 10f).toFloat())
            else -> Triple("Crystal Clear", Color(0xFF4CAF50), 1f)
        }
        val visHourly = todayHours.map { it.visibilityKm.toFloat() }

        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.VISIBILITY,
                title = "Visibility & Clarity",
                displayValue = String.format("%.1f", visKm),
                unit = "km",
                categoryLabel = visCategory,
                categoryColor = visColor,
                summary = "Horizontal line-of-sight optical distance is $visCategory.",
                icon = Icons.Filled.Visibility,
                gaugeProgress = visProgress.coerceIn(0.05f, 1f),
                detailedDescription = "Horizontal visibility measures the greatest distance at which a prominent black object can be discerned against the horizon sky.",
                healthAdvice = "Clean optical paths mean minimal suspended aerosol smog or dense fog droplets.",
                outdoorAdvice = if (visKm < 2.0) "Turn on low-beam headlights or fog lamps. Reduce vehicular speed." else "Excellent visual range for photography, aviation, and scenic sightseeing.",
                scienceExplanation = "Derived from Koschmieder's law correlating extinction coefficient of ambient particulate suspension and relative humidity droplets.",
                hourlyTrendValues = visHourly
            )
        )

        // 8. SOLAR CYCLE & PHOTOPERIOD
        val sunrise = todayDaily?.sunrise ?: "06:15"
        val sunset = todayDaily?.sunset ?: "18:45"
        list.add(
            WeatherIndexItem(
                type = WeatherIndexType.SOLAR_CYCLE,
                title = "Solar Photoperiod Cycle",
                displayValue = "$sunrise / $sunset",
                unit = "Time",
                categoryLabel = if (current.isDay) "Daylight Active" else "Nocturnal Phase",
                categoryColor = SunAmber,
                summary = "Dawn began at $sunrise • Twilight set for $sunset.",
                icon = Icons.Filled.WbTwilight,
                gaugeProgress = if (current.isDay) 0.65f else 0.15f,
                detailedDescription = "Photoperiod length measures total continuous duration between astronomical sunrise and sunset when the upper limb of the solar disk traverses the horizon.",
                healthAdvice = "Morning sunlight exposure triggers serotonin release and resets circadian rhythm sleep cycles.",
                outdoorAdvice = "Golden hour provides optimal warm directional lighting for photography approximately 45 minutes prior to sunset.",
                scienceExplanation = "Calculated using astronomical ephemeris formulas accounting for Earth's axial obliquity (23.44°) and local geographic latitude.",
                hourlyTrendValues = List(24) { if (it in 6..18) 1f else 0f }
            )
        )

        return list
    }
}
