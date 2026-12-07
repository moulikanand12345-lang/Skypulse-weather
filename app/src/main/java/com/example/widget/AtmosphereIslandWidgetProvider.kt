package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * Atmosphere Dynamic Island Home Screen Widget Provider.
 * Displays the sleek Dynamic Island pill on the user's home screen.
 * Users can tap left/right arrows to swipe/cycle between saved cities,
 * and tap the island pill to open the app.
 */
class AtmosphereIslandWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_PREV_LOCATION -> {
                cycleLocation(context, delta = -1)
            }
            ACTION_NEXT_LOCATION -> {
                cycleLocation(context, delta = 1)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        const val ACTION_PREV_LOCATION = "com.example.widget.ACTION_PREV_LOCATION"
        const val ACTION_NEXT_LOCATION = "com.example.widget.ACTION_NEXT_LOCATION"

        private const val PREFS_NAME = "atmosphere_widget_prefs"
        private const val KEY_LOCATION_INDEX = "key_location_index"
        private const val KEY_CUSTOM_CITY = "key_custom_city"
        private const val KEY_CUSTOM_TEMP = "key_custom_temp"
        private const val KEY_CUSTOM_COND = "key_custom_cond"

        // Default cities with temperatures to swipe/cycle through on the widget
        val SAMPLE_DECK = listOf(
            Triple("Pindra", "29°", "Clear Sky"),
            Triple("New York", "18°", "Partly Cloudy"),
            Triple("Varanasi", "31°", "Sunny"),
            Triple("Tilhar", "28°", "Mostly Clear"),
            Triple("London", "15°", "Light Rain"),
            Triple("Tokyo", "22°", "Clear Sky"),
            Triple("Paris", "19°", "Overcast")
        )

        private fun getPrefs(context: Context): SharedPreferences {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        private fun cycleLocation(context: Context, delta: Int) {
            val prefs = getPrefs(context)
            val currentIndex = prefs.getInt(KEY_LOCATION_INDEX, 0)
            val nextIndex = (currentIndex + delta + SAMPLE_DECK.size) % SAMPLE_DECK.size
            prefs.edit()
                .putInt(KEY_LOCATION_INDEX, nextIndex)
                .remove(KEY_CUSTOM_CITY) // Switch to deck item on manual cycle
                .remove(KEY_CUSTOM_TEMP)
                .remove(KEY_CUSTOM_COND)
                .apply()

            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, AtmosphereIslandWidgetProvider::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (widgetId in allWidgetIds) {
                updateAppWidget(context, appWidgetManager, widgetId)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            overrideCity: String? = null,
            overrideTemp: String? = null,
            overrideCond: String? = null
        ) {
            val prefs = getPrefs(context)
            val currentIndex = prefs.getInt(KEY_LOCATION_INDEX, 0)
            val defaultItem = SAMPLE_DECK[currentIndex % SAMPLE_DECK.size]

            val cityName = overrideCity ?: prefs.getString(KEY_CUSTOM_CITY, null) ?: defaultItem.first
            val temperature = overrideTemp ?: prefs.getString(KEY_CUSTOM_TEMP, null) ?: defaultItem.second
            val condition = overrideCond ?: prefs.getString(KEY_CUSTOM_COND, null) ?: defaultItem.third

            val views = RemoteViews(context.packageName, R.layout.widget_island_pill)
            views.setTextViewText(R.id.widget_city_name, cityName)
            views.setTextViewText(R.id.widget_temperature, temperature)
            views.setTextViewText(R.id.widget_condition, condition)

            // PendingIntent for Previous Location
            val prevIntent = Intent(context, AtmosphereIslandWidgetProvider::class.java).apply {
                action = ACTION_PREV_LOCATION
            }
            val prevPendingIntent = PendingIntent.getBroadcast(
                context,
                101,
                prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_prev, prevPendingIntent)

            // PendingIntent for Next Location
            val nextIntent = Intent(context, AtmosphereIslandWidgetProvider::class.java).apply {
                action = ACTION_NEXT_LOCATION
            }
            val nextPendingIntent = PendingIntent.getBroadcast(
                context,
                102,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_next, nextPendingIntent)

            // PendingIntent for Open App when tapping content
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                100,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_content_container, openAppPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateAllWidgets(
            context: Context,
            cityName: String,
            temperature: String,
            condition: String
        ) {
            val prefs = getPrefs(context)
            prefs.edit()
                .putString(KEY_CUSTOM_CITY, cityName)
                .putString(KEY_CUSTOM_TEMP, temperature)
                .putString(KEY_CUSTOM_COND, condition)
                .apply()

            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, AtmosphereIslandWidgetProvider::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (widgetId in allWidgetIds) {
                updateAppWidget(context, appWidgetManager, widgetId, cityName, temperature, condition)
            }
        }
    }
}
