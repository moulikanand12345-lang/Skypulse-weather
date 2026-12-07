package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String, // e.g., "lat_lon" or city name
    val name: String,
    val country: String,
    val region: String? = null,
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = false,
    val cachedTempC: Double? = null,
    val cachedConditionCode: Int? = null,
    val cachedConditionTitle: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
