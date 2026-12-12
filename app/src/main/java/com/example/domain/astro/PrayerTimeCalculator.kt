package com.example.domain.astro

import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.HighLatitudeRule
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure astronomical prayer time calculator based on Jean Meeus solar position algorithms
 * (Astronomical Algorithms, 2nd ed.) and standard Islamic jurisprudence twilight angles.
 */
object PrayerTimeCalculator {

    data class DailyPrayerResult(
        val imsakMinutes: Int,
        val fajrMinutes: Int,
        val sunriseMinutes: Int,
        val dhuhrMinutes: Int,
        val asrMinutes: Int,
        val maghribMinutes: Int,
        val ishaMinutes: Int,
        val midnightMinutes: Int,
        val fastingDurationMinutes: Int,
        val daylightDurationMinutes: Int,
        val solarDeclinationDeg: Double
    )

    private data class SolarPosition(
        val declinationDeg: Double,
        val equationOfTimeMinutes: Double
    )

    fun calculateDay(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        elevationMeters: Double,
        utcOffsetHours: Double,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        imsakOffsetMinutes: Int,
        highLatitudeRule: HighLatitudeRule,
        isRamadan: Boolean = true
    ): DailyPrayerResult {
        val jdBase = julianDay(year, month, day) - longitude / 360.0

        // Initial estimates in day fraction [0..1]
        var fajrFrac = 5.0 / 24.0
        var sunriseFrac = 6.0 / 24.0
        var dhuhrFrac = 12.0 / 24.0
        var asrFrac = 15.0 / 24.0
        var sunsetFrac = 18.0 / 24.0
        var ishaFrac = 19.5 / 24.0

        // Horizon dip + atmospheric refraction for sunrise/sunset (degrees below geometric horizon)
        val horizonAngle = 0.833 + 0.0347 * sqrt(elevationMeters.coerceAtLeast(0.0))

        // Two astronomical refinement passes converge solar declination & EoT to < 1 second
        var noonDeclination = 0.0
        repeat(2) {
            val dhuhrPos = solarPosition(jdBase + dhuhrFrac)
            noonDeclination = dhuhrPos.declinationDeg
            dhuhrFrac = computeMidDay(
                declinationAndEot = dhuhrPos,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours
            ) / 24.0

            val sunrisePos = solarPosition(jdBase + sunriseFrac)
            sunriseFrac = computeSunAngleHour(
                angleDeg = horizonAngle,
                latitude = latitude,
                solar = sunrisePos,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours,
                isMorning = true
            ) / 24.0

            val sunsetPos = solarPosition(jdBase + sunsetFrac)
            sunsetFrac = computeSunAngleHour(
                angleDeg = horizonAngle,
                latitude = latitude,
                solar = sunsetPos,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours,
                isMorning = false
            ) / 24.0

            val fajrPos = solarPosition(jdBase + fajrFrac)
            val rawFajr = computeSunAngleHour(
                angleDeg = method.fajrAngle,
                latitude = latitude,
                solar = fajrPos,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours,
                isMorning = true
            )

            val asrPos = solarPosition(jdBase + asrFrac)
            asrFrac = computeAsrHour(
                shadowFactor = asrMethod.shadowFactor,
                latitude = latitude,
                solar = asrPos,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours
            ) / 24.0

            val rawIsha = if (method.ishaAngle != null) {
                val ishaPos = solarPosition(jdBase + ishaFrac)
                computeSunAngleHour(
                    angleDeg = method.ishaAngle,
                    latitude = latitude,
                    solar = ishaPos,
                    longitude = longitude,
                    utcOffsetHours = utcOffsetHours,
                    isMorning = false
                )
            } else {
                Double.NaN
            }

            fajrFrac = if (rawFajr.isNaN()) fajrFrac else rawFajr / 24.0
            if (!rawIsha.isNaN()) {
                ishaFrac = rawIsha / 24.0
            }
        }

        // Convert to local hours
        val sunriseHours = sunriseFrac * 24.0
        val sunsetHours = sunsetFrac * 24.0
        val dhuhrHours = dhuhrFrac * 24.0 + method.dhuhrOffsetMinutes / 60.0
        val asrHours = asrFrac * 24.0
        val maghribHours = sunsetHours + method.maghribOffsetMinutes / 60.0

        val nightDuration = ((sunriseHours + 24.0) - sunsetHours).let {
            if (it > 24.0) it - 24.0 else it
        }

        // Apply high-latitude fallback if sun never reaches twilight angle or exceeds portion threshold
        var fajrHours = computeSunAngleHour(
            angleDeg = method.fajrAngle,
            latitude = latitude,
            solar = solarPosition(jdBase + fajrFrac),
            longitude = longitude,
            utcOffsetHours = utcOffsetHours,
            isMorning = true
        )
        fajrHours = adjustHighLatitudeMorning(
            rawHour = fajrHours,
            sunriseHour = sunriseHours,
            nightDuration = nightDuration,
            angleDeg = method.fajrAngle,
            rule = highLatitudeRule
        )

        var ishaHours = when {
            isRamadan && method.ramadanIshaMinutesAfterMaghrib != null ->
                maghribHours + method.ramadanIshaMinutesAfterMaghrib / 60.0
            method.ishaMinutesAfterMaghrib != null ->
                maghribHours + method.ishaMinutesAfterMaghrib / 60.0
            method.ishaAngle != null -> {
                val raw = computeSunAngleHour(
                    angleDeg = method.ishaAngle,
                    latitude = latitude,
                    solar = solarPosition(jdBase + ishaFrac),
                    longitude = longitude,
                    utcOffsetHours = utcOffsetHours,
                    isMorning = false
                )
                adjustHighLatitudeEvening(
                    rawHour = raw,
                    sunsetHour = sunsetHours,
                    nightDuration = nightDuration,
                    angleDeg = method.ishaAngle,
                    rule = highLatitudeRule
                )
            }
            else -> maghribHours + 1.5
        }

        val imsakHours = fajrHours - (imsakOffsetMinutes / 60.0)
        val midnightHours = sunsetHours + nightDuration / 2.0

        val imsakMin = toDayMinutes(imsakHours)
        val fajrMin = toDayMinutes(fajrHours)
        val sunriseMin = toDayMinutes(sunriseHours)
        val dhuhrMin = toDayMinutes(dhuhrHours)
        val asrMin = toDayMinutes(asrHours)
        val maghribMin = toDayMinutes(maghribHours)
        val ishaMin = toDayMinutes(ishaHours)
        val midnightMin = toDayMinutes(midnightHours)

        val fastingMinutes = ((maghribHours - fajrHours) * 60.0).roundToInt().coerceAtLeast(0)
        val daylightMinutes = ((sunsetHours - sunriseHours) * 60.0).roundToInt().coerceAtLeast(0)

        return DailyPrayerResult(
            imsakMinutes = imsakMin,
            fajrMinutes = fajrMin,
            sunriseMinutes = sunriseMin,
            dhuhrMinutes = dhuhrMin,
            asrMinutes = asrMin,
            maghribMinutes = maghribMin,
            ishaMinutes = ishaMin,
            midnightMinutes = midnightMin,
            fastingDurationMinutes = fastingMinutes,
            daylightDurationMinutes = daylightMinutes,
            solarDeclinationDeg = noonDeclination
        )
    }

    private fun adjustHighLatitudeMorning(
        rawHour: Double,
        sunriseHour: Double,
        nightDuration: Double,
        angleDeg: Double,
        rule: HighLatitudeRule
    ): Double {
        if (rule == HighLatitudeRule.NONE) {
            return if (rawHour.isNaN()) sunriseHour - nightDuration / 2.0 else rawHour
        }
        val portion = nightPortion(angleDeg, rule) * nightDuration
        val diff = if (rawHour.isNaN()) Double.POSITIVE_INFINITY else (sunriseHour - rawHour)
        return if (rawHour.isNaN() || diff > portion) sunriseHour - portion else rawHour
    }

    private fun adjustHighLatitudeEvening(
        rawHour: Double,
        sunsetHour: Double,
        nightDuration: Double,
        angleDeg: Double,
        rule: HighLatitudeRule
    ): Double {
        if (rule == HighLatitudeRule.NONE) {
            return if (rawHour.isNaN()) sunsetHour + nightDuration / 2.0 else rawHour
        }
        val portion = nightPortion(angleDeg, rule) * nightDuration
        val diff = if (rawHour.isNaN()) Double.POSITIVE_INFINITY else (rawHour - sunsetHour)
        return if (rawHour.isNaN() || diff > portion) sunsetHour + portion else rawHour
    }

    private fun nightPortion(angleDeg: Double, rule: HighLatitudeRule): Double = when (rule) {
        HighLatitudeRule.ANGLE_BASED -> angleDeg / 60.0
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.MIDDLE_OF_NIGHT -> 0.5
        HighLatitudeRule.NONE -> 0.5
    }

    private fun computeMidDay(
        declinationAndEot: SolarPosition,
        longitude: Double,
        utcOffsetHours: Double
    ): Double {
        return 12.0 + utcOffsetHours - longitude / 15.0 - declinationAndEot.equationOfTimeMinutes / 60.0
    }

    private fun computeSunAngleHour(
        angleDeg: Double,
        latitude: Double,
        solar: SolarPosition,
        longitude: Double,
        utcOffsetHours: Double,
        isMorning: Boolean
    ): Double {
        val midDay = computeMidDay(solar, longitude, utcOffsetHours)
        val latRad = degToRad(latitude)
        val declRad = degToRad(solar.declinationDeg)
        val angleRad = degToRad(angleDeg)

        val cosHourAngle = (-sin(angleRad) - sin(latRad) * sin(declRad)) /
            (cos(latRad) * cos(declRad))

        if (cosHourAngle < -1.0 || cosHourAngle > 1.0) {
            return Double.NaN
        }

        val hourAngleHours = radToDeg(acos(cosHourAngle)) / 15.0
        return if (isMorning) midDay - hourAngleHours else midDay + hourAngleHours
    }

    private fun computeAsrHour(
        shadowFactor: Double,
        latitude: Double,
        solar: SolarPosition,
        longitude: Double,
        utcOffsetHours: Double
    ): Double {
        val midDay = computeMidDay(solar, longitude, utcOffsetHours)
        val latMinusDecl = abs(latitude - solar.declinationDeg)
        val asrAltitudeRad = atan(1.0 / (shadowFactor + tan(degToRad(latMinusDecl))))
        val latRad = degToRad(latitude)
        val declRad = degToRad(solar.declinationDeg)

        val cosHourAngle = (sin(asrAltitudeRad) - sin(latRad) * sin(declRad)) /
            (cos(latRad) * cos(declRad))

        if (cosHourAngle < -1.0 || cosHourAngle > 1.0) {
            return midDay + 3.0
        }
        val hourAngleHours = radToDeg(acos(cosHourAngle)) / 15.0
        return midDay + hourAngleHours
    }

    /**
     * Computes Julian Day at 0h UT for Gregorian calendar date.
     */
    fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun solarPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0 // Days since J2000.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2.0 * g)))

        val e = 23.439 - 0.00000036 * d
        val raHours = radToDeg(
            atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))
        ) / 15.0
        val declDeg = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqtMinutes = (q / 15.0 - fixHour(raHours)) * 60.0

        return SolarPosition(
            declinationDeg = declDeg,
            equationOfTimeMinutes = eqtMinutes
        )
    }

    private fun toDayMinutes(hours: Double): Int {
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        return normalized.let { (it * 60.0).roundToInt() } % 1440
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(a: Double): Double {
        var res = a % 24.0
        if (res < 0) res += 24.0
        return res
    }

    private fun degToRad(d: Double): Double = d * PI / 180.0
    private fun radToDeg(r: Double): Double = r * 180.0 / PI

    fun formatTime(
        totalMinutes: Int,
        use24Hour: Boolean,
        language: AppLanguage = AppLanguage.ENGLISH
    ): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val hour24 = wrapped / 60
        val minute = wrapped % 60
        return if (use24Hour) {
            String.format(java.util.Locale.US, "%02d:%02d", hour24, minute)
        } else {
            val amPm = when {
                language == AppLanguage.ARABIC && hour24 < 12 -> "ص"
                language == AppLanguage.ARABIC -> "م"
                hour24 < 12 -> "AM"
                else -> "PM"
            }
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format(java.util.Locale.US, "%d:%02d %s", hour12, minute, amPm)
        }
    }

    fun formatDuration(
        totalMinutes: Int,
        language: AppLanguage = AppLanguage.ENGLISH
    ): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return if (language == AppLanguage.ARABIC) {
            String.format(java.util.Locale.US, "%d س %02d د", h, m)
        } else {
            String.format(java.util.Locale.US, "%dh %02dm", h, m)
        }
    }
}
