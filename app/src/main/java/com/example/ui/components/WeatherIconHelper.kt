package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.FilterDrama
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.ConditionIconType
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RainBlue
import com.example.ui.theme.SunAmber

data class WeatherIconInfo(
    val icon: ImageVector,
    val tint: Color
)

object WeatherIconHelper {

    @Composable
    fun getIconInfo(type: ConditionIconType): WeatherIconInfo {
        return when (type) {
            ConditionIconType.CLEAR_DAY -> WeatherIconInfo(
                icon = Icons.Filled.WbSunny,
                tint = SunAmber
            )
            ConditionIconType.CLEAR_NIGHT -> WeatherIconInfo(
                icon = Icons.Filled.NightsStay,
                tint = Color(0xFFC0D6F9)
            )
            ConditionIconType.PARTLY_CLOUDY_DAY -> WeatherIconInfo(
                icon = Icons.Filled.WbCloudy,
                tint = SunAmber
            )
            ConditionIconType.PARTLY_CLOUDY_NIGHT -> WeatherIconInfo(
                icon = Icons.Outlined.FilterDrama,
                tint = Color(0xFFA6C5E8)
            )
            ConditionIconType.CLOUDY -> WeatherIconInfo(
                icon = Icons.Filled.Cloud,
                tint = Color(0xFFBAC7D5)
            )
            ConditionIconType.FOG -> WeatherIconInfo(
                icon = Icons.Filled.Air,
                tint = Color(0xFF90A4AE)
            )
            ConditionIconType.DRIZZLE -> WeatherIconInfo(
                icon = Icons.Outlined.Grain,
                tint = RainBlue
            )
            ConditionIconType.RAIN_SHOWERS -> WeatherIconInfo(
                icon = Icons.Filled.WaterDrop,
                tint = RainBlue
            )
            ConditionIconType.HEAVY_RAIN -> WeatherIconInfo(
                icon = Icons.Filled.Grain,
                tint = CyanAccent
            )
            ConditionIconType.SNOW -> WeatherIconInfo(
                icon = Icons.Outlined.AcUnit,
                tint = Color(0xFFE1F5FE)
            )
            ConditionIconType.THUNDERSTORM -> WeatherIconInfo(
                icon = Icons.Filled.Thunderstorm,
                tint = Color(0xFFFFD54F)
            )
            ConditionIconType.WINDY -> WeatherIconInfo(
                icon = Icons.Filled.Air,
                tint = Color(0xFF80DEEA)
            )
        }
    }
}
