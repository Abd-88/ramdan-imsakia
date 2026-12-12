package com.example.data

import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object WorldCitiesRepository {

    val defaultCity: CityLocation = CityLocation(
        id = "makkah",
        name = "Makkah",
        country = "Saudi Arabia",
        region = "Middle East",
        latitude = 21.4225,
        longitude = 39.8262,
        elevationMeters = 277.0,
        timeZoneId = "Asia/Riyadh",
        recommendedMethod = CalculationMethod.UMM_AL_QURA
    )

    val cities: List<CityLocation> = listOf(
        // Middle East
        defaultCity,
        CityLocation("madinah", "Madinah", "Saudi Arabia", "Middle East", 24.4672, 39.6111, 608.0, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("riyadh", "Riyadh", "Saudi Arabia", "Middle East", 24.7136, 46.6753, 612.0, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("jeddah", "Jeddah", "Saudi Arabia", "Middle East", 21.4858, 39.1925, 12.0, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityLocation("dubai", "Dubai", "UAE", "Middle East", 25.2048, 55.2708, 5.0, "Asia/Dubai", CalculationMethod.DUBAI),
        CityLocation("abu_dhabi", "Abu Dhabi", "UAE", "Middle East", 24.4539, 54.3773, 13.0, "Asia/Dubai", CalculationMethod.DUBAI),
        CityLocation("doha", "Doha", "Qatar", "Middle East", 25.2854, 51.5310, 10.0, "Asia/Qatar", CalculationMethod.UMM_AL_QURA),
        CityLocation("kuwait_city", "Kuwait City", "Kuwait", "Middle East", 29.3759, 47.9774, 16.0, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA),
        CityLocation("manama", "Manama", "Bahrain", "Middle East", 26.2285, 50.5860, 10.0, "Asia/Bahrain", CalculationMethod.UMM_AL_QURA),
        CityLocation("muscat", "Muscat", "Oman", "Middle East", 23.5880, 58.3829, 25.0, "Asia/Muscat", CalculationMethod.UMM_AL_QURA),
        CityLocation("jerusalem", "Al-Quds (Jerusalem)", "Palestine", "Middle East", 31.7683, 35.2137, 754.0, "Asia/Jerusalem", CalculationMethod.EGYPTIAN),
        CityLocation("amman", "Amman", "Jordan", "Middle East", 31.9454, 35.9284, 773.0, "Asia/Amman", CalculationMethod.EGYPTIAN),
        CityLocation("beirut", "Beirut", "Lebanon", "Middle East", 33.8938, 35.5018, 40.0, "Asia/Beirut", CalculationMethod.EGYPTIAN),
        CityLocation("damascus", "Damascus", "Syria", "Middle East", 33.5138, 36.2765, 700.0, "Asia/Damascus", CalculationMethod.EGYPTIAN),
        CityLocation("baghdad", "Baghdad", "Iraq", "Middle East", 33.3152, 44.3661, 34.0, "Asia/Baghdad", CalculationMethod.MWL),
        CityLocation("sanaa", "Sana'a", "Yemen", "Middle East", 15.3694, 44.1910, 2250.0, "Asia/Aden", CalculationMethod.UMM_AL_QURA),
        CityLocation("istanbul", "Istanbul", "Türkiye", "Middle East", 41.0082, 28.9784, 40.0, "Europe/Istanbul", CalculationMethod.DIYANET),
        CityLocation("ankara", "Ankara", "Türkiye", "Middle East", 39.9334, 32.8597, 938.0, "Europe/Istanbul", CalculationMethod.DIYANET),

        // North & West/East Africa
        CityLocation("cairo", "Cairo", "Egypt", "Africa", 30.0444, 31.2357, 23.0, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityLocation("alexandria", "Alexandria", "Egypt", "Africa", 31.2001, 29.9187, 5.0, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityLocation("casablanca", "Casablanca", "Morocco", "Africa", 33.5731, -7.5898, 27.0, "Africa/Casablanca", CalculationMethod.MWL),
        CityLocation("rabat", "Rabat", "Morocco", "Africa", 34.0209, -6.8416, 40.0, "Africa/Casablanca", CalculationMethod.MWL),
        CityLocation("algiers", "Algiers", "Algeria", "Africa", 36.7538, 3.0588, 25.0, "Africa/Algiers", CalculationMethod.MWL),
        CityLocation("tunis", "Tunis", "Tunisia", "Africa", 36.8065, 10.1815, 10.0, "Africa/Tunis", CalculationMethod.MWL),
        CityLocation("tripoli", "Tripoli", "Libya", "Africa", 32.8872, 13.1913, 12.0, "Africa/Tripoli", CalculationMethod.EGYPTIAN),
        CityLocation("khartoum", "Khartoum", "Sudan", "Africa", 15.5007, 32.5599, 381.0, "Africa/Khartoum", CalculationMethod.EGYPTIAN),
        CityLocation("lagos", "Lagos", "Nigeria", "Africa", 6.5244, 3.3792, 10.0, "Africa/Lagos", CalculationMethod.EGYPTIAN),
        CityLocation("abuja", "Abuja", "Nigeria", "Africa", 9.0765, 7.3986, 476.0, "Africa/Lagos", CalculationMethod.EGYPTIAN),
        CityLocation("dakar", "Dakar", "Senegal", "Africa", 14.7167, -17.4677, 15.0, "Africa/Dakar", CalculationMethod.MWL),
        CityLocation("nairobi", "Nairobi", "Kenya", "Africa", -1.2921, 36.8219, 1795.0, "Africa/Nairobi", CalculationMethod.EGYPTIAN),
        CityLocation("johannesburg", "Johannesburg", "South Africa", "Africa", -26.2041, 28.0473, 1753.0, "Africa/Johannesburg", CalculationMethod.MWL),
        CityLocation("cape_town", "Cape Town", "South Africa", "Africa", -33.9249, 18.4241, 25.0, "Africa/Johannesburg", CalculationMethod.MWL),

        // South & Southeast Asia
        CityLocation("karachi", "Karachi", "Pakistan", "Asia", 24.8607, 67.0011, 10.0, "Asia/Karachi", CalculationMethod.KARACHI),
        CityLocation("lahore", "Lahore", "Pakistan", "Asia", 31.5204, 74.3587, 217.0, "Asia/Karachi", CalculationMethod.KARACHI),
        CityLocation("islamabad", "Islamabad", "Pakistan", "Asia", 33.6844, 73.0479, 507.0, "Asia/Karachi", CalculationMethod.KARACHI),
        CityLocation("delhi", "New Delhi", "India", "Asia", 28.6139, 77.2090, 216.0, "Asia/Kolkata", CalculationMethod.KARACHI),
        CityLocation("mumbai", "Mumbai", "India", "Asia", 19.0760, 72.8777, 14.0, "Asia/Kolkata", CalculationMethod.KARACHI),
        CityLocation("hyderabad", "Hyderabad", "India", "Asia", 17.3850, 78.4867, 505.0, "Asia/Kolkata", CalculationMethod.KARACHI),
        CityLocation("dhaka", "Dhaka", "Bangladesh", "Asia", 23.8103, 90.4125, 8.0, "Asia/Dhaka", CalculationMethod.KARACHI),
        CityLocation("kabul", "Kabul", "Afghanistan", "Asia", 34.5553, 69.2075, 1791.0, "Asia/Kabul", CalculationMethod.KARACHI),
        CityLocation("tashkent", "Tashkent", "Uzbekistan", "Asia", 41.2995, 69.2401, 455.0, "Asia/Tashkent", CalculationMethod.MWL),
        CityLocation("jakarta", "Jakarta", "Indonesia", "Asia", -6.2088, 106.8456, 8.0, "Asia/Jakarta", CalculationMethod.JAKIM),
        CityLocation("surabaya", "Surabaya", "Indonesia", "Asia", -7.2575, 112.7521, 5.0, "Asia/Jakarta", CalculationMethod.JAKIM),
        CityLocation("kuala_lumpur", "Kuala Lumpur", "Malaysia", "Asia", 3.1390, 101.6869, 60.0, "Asia/Kuala_Lumpur", CalculationMethod.JAKIM),
        CityLocation("singapore", "Singapore", "Singapore", "Asia", 1.3521, 103.8198, 15.0, "Asia/Singapore", CalculationMethod.JAKIM),
        CityLocation("brunei", "Bandar Seri Begawan", "Brunei", "Asia", 4.9031, 114.9398, 15.0, "Asia/Brunei", CalculationMethod.JAKIM),
        CityLocation("tokyo", "Tokyo", "Japan", "Asia", 35.6762, 139.6503, 40.0, "Asia/Tokyo", CalculationMethod.MWL),

        // Europe
        CityLocation("london", "London", "United Kingdom", "Europe", 51.5072, -0.1276, 11.0, "Europe/London", CalculationMethod.MWL),
        CityLocation("birmingham", "Birmingham", "United Kingdom", "Europe", 52.4862, -1.8904, 140.0, "Europe/London", CalculationMethod.MWL),
        CityLocation("paris", "Paris", "France", "Europe", 48.8566, 2.3522, 35.0, "Europe/Paris", CalculationMethod.MWL),
        CityLocation("marseille", "Marseille", "France", "Europe", 43.2965, 5.3698, 12.0, "Europe/Paris", CalculationMethod.MWL),
        CityLocation("berlin", "Berlin", "Germany", "Europe", 52.5200, 13.4050, 34.0, "Europe/Berlin", CalculationMethod.MWL),
        CityLocation("frankfurt", "Frankfurt", "Germany", "Europe", 50.1109, 8.6821, 112.0, "Europe/Berlin", CalculationMethod.MWL),
        CityLocation("amsterdam", "Amsterdam", "Netherlands", "Europe", 52.3676, 4.9041, 2.0, "Europe/Amsterdam", CalculationMethod.MWL),
        CityLocation("brussels", "Brussels", "Belgium", "Europe", 50.8503, 4.3517, 13.0, "Europe/Brussels", CalculationMethod.MWL),
        CityLocation("madrid", "Madrid", "Spain", "Europe", 40.4168, -3.7038, 667.0, "Europe/Madrid", CalculationMethod.MWL),
        CityLocation("rome", "Rome", "Italy", "Europe", 41.9028, 12.4964, 21.0, "Europe/Rome", CalculationMethod.MWL),
        CityLocation("vienna", "Vienna", "Austria", "Europe", 48.2082, 16.3738, 171.0, "Europe/Vienna", CalculationMethod.MWL),
        CityLocation("zurich", "Zurich", "Switzerland", "Europe", 47.3769, 8.5417, 408.0, "Europe/Zurich", CalculationMethod.MWL),
        CityLocation("stockholm", "Stockholm", "Sweden", "Europe", 59.3293, 18.0686, 28.0, "Europe/Stockholm", CalculationMethod.MWL),
        CityLocation("oslo", "Oslo", "Norway", "Europe", 59.9139, 10.7522, 23.0, "Europe/Oslo", CalculationMethod.MWL),
        CityLocation("sarajevo", "Sarajevo", "Bosnia & Herzegovina", "Europe", 43.8563, 18.4131, 518.0, "Europe/Sarajevo", CalculationMethod.DIYANET),
        CityLocation("moscow", "Moscow", "Russia", "Europe", 55.7558, 37.6173, 156.0, "Europe/Moscow", CalculationMethod.MWL),

        // Americas & Oceania
        CityLocation("new_york", "New York", "United States", "Americas", 40.7128, -74.0060, 10.0, "America/New_York", CalculationMethod.ISNA),
        CityLocation("chicago", "Chicago", "United States", "Americas", 41.8781, -87.6298, 181.0, "America/Chicago", CalculationMethod.ISNA),
        CityLocation("houston", "Houston", "United States", "Americas", 29.7604, -95.3698, 15.0, "America/Chicago", CalculationMethod.ISNA),
        CityLocation("los_angeles", "Los Angeles", "United States", "Americas", 34.0522, -118.2437, 89.0, "America/Los_Angeles", CalculationMethod.ISNA),
        CityLocation("san_francisco", "San Francisco", "United States", "Americas", 37.7749, -122.4194, 16.0, "America/Los_Angeles", CalculationMethod.ISNA),
        CityLocation("dearborn", "Dearborn", "United States", "Americas", 42.3223, -83.1763, 180.0, "America/Detroit", CalculationMethod.ISNA),
        CityLocation("toronto", "Toronto", "Canada", "Americas", 43.6532, -79.3832, 76.0, "America/Toronto", CalculationMethod.ISNA),
        CityLocation("montreal", "Montreal", "Canada", "Americas", 45.5017, -73.5673, 36.0, "America/Toronto", CalculationMethod.ISNA),
        CityLocation("vancouver", "Vancouver", "Canada", "Americas", 49.2827, -123.1207, 25.0, "America/Vancouver", CalculationMethod.ISNA),
        CityLocation("sao_paulo", "São Paulo", "Brazil", "Americas", -23.5505, -46.6333, 760.0, "America/Sao_Paulo", CalculationMethod.MWL),
        CityLocation("sydney", "Sydney", "Australia", "Oceania", -33.8688, 151.2093, 19.0, "Australia/Sydney", CalculationMethod.MWL),
        CityLocation("melbourne", "Melbourne", "Australia", "Oceania", -37.8136, 144.9631, 31.0, "Australia/Melbourne", CalculationMethod.MWL),
        CityLocation("auckland", "Auckland", "New Zealand", "Oceania", -36.8485, 174.7633, 25.0, "Pacific/Auckland", CalculationMethod.MWL)
    )

    fun findById(id: String?): CityLocation? = cities.firstOrNull { it.id == id }

    fun search(query: String): List<CityLocation> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return cities
        return cities.filter { city ->
            city.name.lowercase().contains(trimmed) ||
                city.country.lowercase().contains(trimmed) ||
                city.region.lowercase().contains(trimmed)
        }
    }

    fun findNearest(latitude: Double, longitude: Double): CityLocation {
        return cities.minBy { haversineKm(latitude, longitude, it.latitude, it.longitude) }
    }

    fun recommendMethodForLocation(latitude: Double, longitude: Double): CalculationMethod {
        val nearest = findNearest(latitude, longitude)
        return nearest.recommendedMethod
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
