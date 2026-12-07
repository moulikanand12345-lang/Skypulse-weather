package com.example.data.model

object WeatherConditionMapper {

    fun getCondition(code: Int, isDay: Boolean = true): WeatherCondition {
        return when (code) {
            0 -> WeatherCondition(
                code = code,
                title = "Clear Sky",
                description = if (isDay) "Clear and sunny" else "Clear night",
                iconType = if (isDay) ConditionIconType.CLEAR_DAY else ConditionIconType.CLEAR_NIGHT
            )
            1 -> WeatherCondition(
                code = code,
                title = "Mainly Clear",
                description = "Mostly sunny with slight clouds",
                iconType = if (isDay) ConditionIconType.CLEAR_DAY else ConditionIconType.CLEAR_NIGHT
            )
            2 -> WeatherCondition(
                code = code,
                title = "Partly Cloudy",
                description = "Scattered clouds throughout the sky",
                iconType = if (isDay) ConditionIconType.PARTLY_CLOUDY_DAY else ConditionIconType.PARTLY_CLOUDY_NIGHT
            )
            3 -> WeatherCondition(
                code = code,
                title = "Overcast",
                description = "Dense cloud cover",
                iconType = ConditionIconType.CLOUDY
            )
            45, 48 -> WeatherCondition(
                code = code,
                title = "Foggy",
                description = "Fog and reduced horizontal visibility",
                iconType = ConditionIconType.FOG
            )
            51, 53, 55 -> WeatherCondition(
                code = code,
                title = "Drizzle",
                description = "Light patchy drizzle",
                iconType = ConditionIconType.DRIZZLE
            )
            56, 57 -> WeatherCondition(
                code = code,
                title = "Freezing Drizzle",
                description = "Freezing mist and icy droplets",
                iconType = ConditionIconType.SNOW
            )
            61, 63 -> WeatherCondition(
                code = code,
                title = "Rain",
                description = "Moderate rainfall",
                iconType = ConditionIconType.RAIN_SHOWERS
            )
            65 -> WeatherCondition(
                code = code,
                title = "Heavy Rain",
                description = "Substantial heavy rain downpour",
                iconType = ConditionIconType.HEAVY_RAIN
            )
            66, 67 -> WeatherCondition(
                code = code,
                title = "Freezing Rain",
                description = "Freezing rain causing icy slicks",
                iconType = ConditionIconType.SNOW
            )
            71, 73, 75, 77 -> WeatherCondition(
                code = code,
                title = "Snowfall",
                description = "Snow showers and accumulation",
                iconType = ConditionIconType.SNOW
            )
            80, 81 -> WeatherCondition(
                code = code,
                title = "Rain Showers",
                description = "Intermittent rain showers",
                iconType = ConditionIconType.RAIN_SHOWERS
            )
            82 -> WeatherCondition(
                code = code,
                title = "Violent Rain Showers",
                description = "Sudden heavy torrential rain bursts",
                iconType = ConditionIconType.HEAVY_RAIN
            )
            85, 86 -> WeatherCondition(
                code = code,
                title = "Snow Showers",
                description = "Passing snow flurries",
                iconType = ConditionIconType.SNOW
            )
            95 -> WeatherCondition(
                code = code,
                title = "Thunderstorm",
                description = "Active thunderstorm with lightning",
                iconType = ConditionIconType.THUNDERSTORM
            )
            96, 99 -> WeatherCondition(
                code = code,
                title = "Severe Thunderstorm",
                description = "Severe thunderstorm with hail and high winds",
                iconType = ConditionIconType.THUNDERSTORM
            )
            else -> WeatherCondition(
                code = code,
                title = "Partly Cloudy",
                description = "Fair conditions with clouds",
                iconType = if (isDay) ConditionIconType.PARTLY_CLOUDY_DAY else ConditionIconType.PARTLY_CLOUDY_NIGHT
            )
        }
    }
}
