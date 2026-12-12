package com.example.domain.astro

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone as IcuTimeZone
import com.example.domain.model.AppLanguage
import com.example.domain.model.HijriStandard
import com.example.domain.model.ImsakiyahSchedule
import com.example.domain.model.ImsakiyahSettings
import com.example.domain.model.RamadanDaySchedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Generates the complete 29- or 30-day Ramadan Imsakiyah schedule aligning Hijri dates,
 * Gregorian dates, per-day Daylight Saving Time offsets, and astronomical prayer calculations.
 */
object RamadanCalendarEngine {

    /**
     * Determines the most relevant Hijri Ramadan year for today's date:
     * If we are currently before Shawwal of the current Hijri year (i.e., before or during Ramadan),
     * returns the current Hijri year; otherwise returns the upcoming Hijri year.
     */
    fun defaultRamadanHijriYear(
        nowMillis: Long = System.currentTimeMillis(),
        standard: HijriStandard = HijriStandard.UMM_AL_QURA
    ): Int {
        val icuCal = createIslamicCalendar(standard, IcuTimeZone.getDefault())
        icuCal.timeInMillis = nowMillis
        val year = icuCal.get(IcuCalendar.YEAR)
        val month = icuCal.get(IcuCalendar.MONTH)
        return if (month <= IslamicCalendar.RAMADAN) year else year + 1
    }

    fun generateSchedule(settings: ImsakiyahSettings): ImsakiyahSchedule {
        val city = settings.city
        val timeZone = TimeZone.getTimeZone(city.timeZoneId)
        val icuTimeZone = IcuTimeZone.getTimeZone(city.timeZoneId)

        val hijriCal = createIslamicCalendar(settings.hijriStandard, icuTimeZone).apply {
            set(IcuCalendar.YEAR, settings.hijriYear)
            set(IcuCalendar.MONTH, IslamicCalendar.RAMADAN)
            set(IcuCalendar.DAY_OF_MONTH, 1)
            set(IcuCalendar.HOUR_OF_DAY, 12)
            set(IcuCalendar.MINUTE, 0)
            set(IcuCalendar.SECOND, 0)
            set(IcuCalendar.MILLISECOND, 0)
        }

        val ramadanDaysCount = hijriCal.getActualMaximum(IcuCalendar.DAY_OF_MONTH).coerceIn(29, 30)

        val startGregorian = GregorianCalendar(timeZone, Locale.US).apply {
            timeInMillis = hijriCal.timeInMillis
            add(Calendar.DAY_OF_MONTH, settings.hijriOffsetDays)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val isArabic = settings.language == AppLanguage.ARABIC
        val displayLocale = if (isArabic) Locale.forLanguageTag("ar-u-nu-latn") else Locale.US
        val weekdayShortFmt = SimpleDateFormat("EEE", displayLocale).apply { this.timeZone = timeZone }
        val weekdayFullFmt = SimpleDateFormat("EEEE", displayLocale).apply { this.timeZone = timeZone }
        val gregorianDisplayFmt = SimpleDateFormat("dd MMM yyyy", displayLocale).apply { this.timeZone = timeZone }
        val gregorianIsoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }

        val days = ArrayList<RamadanDaySchedule>(ramadanDaysCount)
        val offsetsSeen = LinkedHashSet<Double>()

        for (dayIndex in 1..ramadanDaysCount) {
            val dayGreg = (startGregorian.clone() as GregorianCalendar).apply {
                add(Calendar.DAY_OF_MONTH, dayIndex - 1)
            }
            val dateObj: Date = dayGreg.time
            val gYear = dayGreg.get(Calendar.YEAR)
            val gMonth = dayGreg.get(Calendar.MONTH) + 1
            val gDay = dayGreg.get(Calendar.DAY_OF_MONTH)
            val dayOfWeek = dayGreg.get(Calendar.DAY_OF_WEEK)

            val offsetMillis = timeZone.getOffset(dayGreg.timeInMillis)
            val utcOffsetHours = offsetMillis / 3_600_000.0
            val isDst = timeZone.inDaylightTime(dateObj)
            offsetsSeen.add(utcOffsetHours)

            val prayers = PrayerTimeCalculator.calculateDay(
                year = gYear,
                month = gMonth,
                day = gDay,
                latitude = city.latitude,
                longitude = city.longitude,
                elevationMeters = city.elevationMeters,
                utcOffsetHours = utcOffsetHours,
                method = settings.calculationMethod,
                asrMethod = settings.asrMethod,
                imsakOffsetMinutes = settings.imsakMinutesBeforeFajr,
                highLatitudeRule = settings.highLatitudeRule,
                isRamadan = true
            )

            val hijriFormatted = if (isArabic) {
                "$dayIndex رمضان ${settings.hijriYear} هـ"
            } else {
                "$dayIndex Ramadan ${settings.hijriYear} AH"
            }

            days += RamadanDaySchedule(
                ramadanDay = dayIndex,
                hijriYear = settings.hijriYear,
                hijriDateFormatted = hijriFormatted,
                hijriDateShort = String.format(Locale.US, "%d-09-%02d", settings.hijriYear, dayIndex),
                gregorianYear = gYear,
                gregorianMonth = gMonth,
                gregorianDay = gDay,
                gregorianDateFormatted = gregorianDisplayFmt.format(dateObj),
                gregorianDateIso = gregorianIsoFmt.format(dateObj),
                weekdayShort = weekdayShortFmt.format(dateObj),
                weekdayFull = weekdayFullFmt.format(dateObj),
                isFriday = dayOfWeek == Calendar.FRIDAY,
                utcOffsetHours = utcOffsetHours,
                isDst = isDst,
                imsakMinutes = prayers.imsakMinutes,
                fajrMinutes = prayers.fajrMinutes,
                sunriseMinutes = prayers.sunriseMinutes,
                dhuhrMinutes = prayers.dhuhrMinutes,
                asrMinutes = prayers.asrMinutes,
                maghribMinutes = prayers.maghribMinutes,
                ishaMinutes = prayers.ishaMinutes,
                midnightMinutes = prayers.midnightMinutes,
                fastingDurationMinutes = prayers.fastingDurationMinutes,
                daylightDurationMinutes = prayers.daylightDurationMinutes,
                solarDeclinationDeg = prayers.solarDeclinationDeg
            )
        }

        val eidGreg = (startGregorian.clone() as GregorianCalendar).apply {
            add(Calendar.DAY_OF_MONTH, ramadanDaysCount)
        }

        val dateRangeFormatted = "${days.first().gregorianDateFormatted} – ${days.last().gregorianDateFormatted}"

        return ImsakiyahSchedule(
            city = city,
            settings = settings,
            days = days,
            ramadanLengthDays = ramadanDaysCount,
            dateRangeFormatted = dateRangeFormatted,
            eidAlFitrDateFormatted = gregorianDisplayFmt.format(eidGreg.time),
            minFastingMinutes = days.minOf { it.fastingDurationMinutes },
            maxFastingMinutes = days.maxOf { it.fastingDurationMinutes },
            hasDstTransition = offsetsSeen.size > 1
        )
    }

    private fun createIslamicCalendar(
        standard: HijriStandard,
        timeZone: IcuTimeZone
    ): IslamicCalendar {
        val calcType = when (standard) {
            HijriStandard.UMM_AL_QURA -> IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            HijriStandard.ISLAMIC_ASTRONOMICAL -> IslamicCalendar.CalculationType.ISLAMIC
            HijriStandard.ISLAMIC_CIVIL -> IslamicCalendar.CalculationType.ISLAMIC_CIVIL
        }
        return IslamicCalendar(timeZone, Locale.US).apply {
            calculationType = calcType
        }
    }
}
