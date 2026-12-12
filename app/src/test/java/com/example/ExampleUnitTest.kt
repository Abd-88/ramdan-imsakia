package com.example

import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.HighLatitudeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `makkah prayer times follow strict chronological order and umm al qura ramadan 120 min isha`() {
        val result = PrayerTimeCalculator.calculateDay(
            year = 2026,
            month = 3,
            day = 1,
            latitude = 21.4225,
            longitude = 39.8262,
            elevationMeters = 277.0,
            utcOffsetHours = 3.0,
            method = CalculationMethod.UMM_AL_QURA,
            asrMethod = AsrMethod.SHAFI,
            imsakOffsetMinutes = 10,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED,
            isRamadan = true
        )

        assertEquals(10, result.fajrMinutes - result.imsakMinutes)
        assertTrue(result.fajrMinutes < result.sunriseMinutes)
        assertTrue(result.sunriseMinutes < result.dhuhrMinutes)
        assertTrue(result.dhuhrMinutes < result.asrMinutes)
        assertTrue(result.asrMinutes < result.maghribMinutes)
        assertEquals(120, result.ishaMinutes - result.maghribMinutes)
        assertTrue(result.fastingDurationMinutes in 660..840)
    }

    @Test
    fun `hanafi asr is later than shafi asr`() {
        val shafi = PrayerTimeCalculator.calculateDay(
            year = 2026,
            month = 3,
            day = 10,
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23.0,
            utcOffsetHours = 2.0,
            method = CalculationMethod.EGYPTIAN,
            asrMethod = AsrMethod.SHAFI,
            imsakOffsetMinutes = 10,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED
        )
        val hanafi = PrayerTimeCalculator.calculateDay(
            year = 2026,
            month = 3,
            day = 10,
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23.0,
            utcOffsetHours = 2.0,
            method = CalculationMethod.EGYPTIAN,
            asrMethod = AsrMethod.HANAFI,
            imsakOffsetMinutes = 10,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED
        )

        assertEquals(shafi.dhuhrMinutes, hanafi.dhuhrMinutes)
        assertTrue(hanafi.asrMinutes > shafi.asrMinutes + 20)
    }

    @Test
    fun `high latitude summer twilight uses adjustment rule gracefully`() {
        val osloSummer = PrayerTimeCalculator.calculateDay(
            year = 2026,
            month = 6,
            day = 21,
            latitude = 59.9139,
            longitude = 10.7522,
            elevationMeters = 23.0,
            utcOffsetHours = 2.0,
            method = CalculationMethod.MWL,
            asrMethod = AsrMethod.SHAFI,
            imsakOffsetMinutes = 10,
            highLatitudeRule = HighLatitudeRule.ONE_SEVENTH
        )

        assertTrue(osloSummer.fajrMinutes in 60..300)
        assertTrue(osloSummer.maghribMinutes > 1200)
        assertTrue(osloSummer.ishaMinutes > osloSummer.maghribMinutes || osloSummer.ishaMinutes < 180)
    }
}
