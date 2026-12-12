package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import com.example.domain.model.CityLocation
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

object LocationHelper {

    sealed interface LocationResult {
        data class Success(val city: CityLocation) : LocationResult
        data class Error(val message: String) : LocationResult
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveCurrentCity(context: Context): LocationResult = withContext(Dispatchers.IO) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext LocationResult.Error("Location service is unavailable on this device.")

        val bestLastKnown = getBestLastKnownLocation(locationManager)
        val location = bestLastKnown ?: withTimeoutOrNull(8_000L) {
            requestSingleLocationUpdate(locationManager)
        } ?: return@withContext LocationResult.Error(
            "Unable to obtain a GPS fix. Please enable Location or choose a city from the list."
        )

        val lat = location.latitude
        val lon = location.longitude
        val elev = if (location.hasAltitude()) location.altitude.coerceAtLeast(0.0) else 0.0
        val tzId = TimeZone.getDefault().id
        val recommendedMethod = WorldCitiesRepository.recommendMethodForLocation(lat, lon)

        val geocoded = reverseGeocode(context, lat, lon)
        val cityName = geocoded?.locality
            ?: geocoded?.subAdminArea
            ?: geocoded?.adminArea
            ?: "Current Location"
        val countryName = geocoded?.countryName ?: ""

        LocationResult.Success(
            CityLocation(
                id = "gps_${lat.toInt()}_${lon.toInt()}",
                name = cityName,
                country = countryName,
                region = "GPS",
                latitude = lat,
                longitude = lon,
                elevationMeters = elev,
                timeZoneId = tzId,
                recommendedMethod = recommendedMethod,
                isGpsResolved = true
            )
        )
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).filter {
            runCatching { lm.isProviderEnabled(it) }.getOrDefault(false)
        }

        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time) {
                best = loc
            }
        }
        return best
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocationUpdate(lm: LocationManager): Location? =
        suspendCancellableCoroutine { cont ->
            val provider = when {
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.GPS_PROVIDER
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.NETWORK_PROVIDER
                else -> {
                    cont.resume(null)
                    return@suspendCancellableCoroutine
                }
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    lm.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in API 29")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderDisabled(provider: String) {}
                override fun onProviderEnabled(provider: String) {}
            }

            try {
                lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
            } catch (_: Throwable) {
                if (cont.isActive) cont.resume(null)
            }

            cont.invokeOnCancellation {
                runCatching { lm.removeUpdates(listener) }
            }
        }

    private suspend fun reverseGeocode(context: Context, lat: Double, lon: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }
        } catch (_: Throwable) {
            null
        }
    }
}
