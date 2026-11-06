@file:Suppress("DEPRECATION")
package com.example.networkinfo.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.networkinfo.data.model.LocationInfo
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class LocationDataSource(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    @SuppressLint("MissingPermission")
    fun getLocationFlow(): Flow<LocationInfo> = callbackFlow {
        val hasPermission = try {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }

        if (!hasPermission) {
            trySend(LocationInfo(hasFix = false, provider = "Permission Required"))
            awaitClose {}
            return@callbackFlow
        }

        fun sendLocation(loc: Location) {
            val info = LocationInfo(
                latitude = loc.latitude,
                longitude = loc.longitude,
                altitude = loc.altitude,
                accuracy = loc.accuracy,
                speed = loc.speed,
                bearing = loc.bearing,
                provider = loc.provider ?: "GPS/Network",
                timestamp = loc.time,
                hasFix = true
            )
            trySend(info)
        }

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    sendLocation(location)
                }
            }
        }

        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                sendLocation(location)
            }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateIntervalMillis(1000L)
                .build()
            fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())

            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                loc?.let { sendLocation(it) }
            }

            locationManager?.let { lm ->
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000L, 1f, locationListener, Looper.getMainLooper())
                    lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { sendLocation(it) }
                }
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 1f, locationListener, Looper.getMainLooper())
                    lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)?.let { sendLocation(it) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        awaitClose {
            try {
                fusedLocationClient.removeLocationUpdates(locationCallback)
                locationManager?.removeUpdates(locationListener)
            } catch (_: Exception) {}
        }
    }
}
