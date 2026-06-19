package com.example.a21068_fathul_mrnelson_project2.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String = "Unknown"
)

class LocationHelper(private val context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): UserLocation? {
        return try {
            val result = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).await()

            result?.let {
                val city = withContext(Dispatchers.IO) {
                    getCityName(it.latitude, it.longitude)
                }
                UserLocation(it.latitude, it.longitude, city)
            }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun getCityName(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            
            // Handle modern vs legacy Geocoder API
            val address = if (android.os.Build.VERSION.SDK_INT >= 33) {
                kotlin.coroutines.suspendCoroutine { continuation ->
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        continuation.resumeWith(Result.success(addresses.firstOrNull()))
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }

            if (address != null) {
                // Priority: Locality (City) -> SubAdminArea (County/District) -> AdminArea (State/Province)
                val city = address.locality ?: address.subAdminArea ?: address.adminArea
                val country = address.countryCode
                
                when {
                    city != null && country != null -> "$city, $country"
                    city != null -> city
                    country != null -> country
                    else -> "Unknown Location"
                }
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            "Unknown Location"
        }
    }
}
