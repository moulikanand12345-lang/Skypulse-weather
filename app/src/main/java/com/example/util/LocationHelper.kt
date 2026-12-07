package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.example.data.model.LocationItem
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): LocationItem? {
        return try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val location: Location? = suspendCancellableCoroutine { continuation ->
                fusedClient.lastLocation
                    .addOnSuccessListener { loc ->
                        continuation.resume(loc)
                    }
                    .addOnFailureListener {
                        continuation.resume(null)
                    }
            }
            if (location != null) {
                LocationItem(
                    name = "Current Location",
                    country = "GPS",
                    region = null,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    isCurrentGps = true
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
