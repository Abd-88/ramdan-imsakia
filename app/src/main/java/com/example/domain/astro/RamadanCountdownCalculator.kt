package com.example.domain.astro

import com.example.domain.model.AppLanguage
import com.example.domain.model.ImsakiyahSchedule
import com.example.domain.model.RamadanDaySchedule
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Pure time-remaining calculation for a specific Ramadan day's Imsak (start of fast cutoff)
 * and Iftar (Maghrib — breaking of fast) relative to a given wall-clock timestamp and city timezone.
 */
object RamadanCountdownCalculator {

    enum class EventPhase {
        UPCOMING_TODAY,
        UPCOMING_FUTURE_DAY,
        PASSED
    }

    data class EventCountdown(
        val phase: EventPhase,
        val targetEpochMillis: Long,
        val remainingMillis: Long,
        val elapsedMillis: Long,
        val formattedCountdown: String,
        val statusLabel: String
    )

    data class DayCountdownSummary(
        val imsak: EventCountdown,
        val iftar: EventCountdown,
        val isFastingWindowActive: Boolean,
        val fastingProgressFraction: Float,
        val nextPrayerName: String?,
        val nextPrayerRemainingMillis: Long?
    )

    fun compute(
        day: RamadanDaySchedule,
        timeZoneId: String,
        nowMillis: Long = System.currentTimeMillis(),
        nextDay: RamadanDaySchedule? = null,
        language: AppLanguage = AppLanguage.ENGLISH
    ): DayCountdownSummary {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val imsakMillis = toEpochMillis(day, day.imsakMinutes, tz)
        val fajrMillis = toEpochMillis(day, day.fajrMinutes, tz)
        val iftarMillis = toEpochMillis(day, day.maghribMinutes, tz)

        val isSameLocalDay = isSameCalendarDay(nowMillis, imsakMillis, tz)

        val imsakCountdown = buildEventCountdown(
            targetMillis = imsakMillis,
            nowMillis = nowMillis,
            isSameLocalDay = isSameLocalDay,
            futureLabel = "Remaining until Imsak",
            passedLabel = "Imsak has passed",
            language = language
        )

        val iftarCountdown = buildEventCountdown(
            targetMillis = iftarMillis,
            nowMillis = nowMillis,
            isSameLocalDay = isSameLocalDay,
            futureLabel = "Remaining until Iftar",
            passedLabel = "Iftar has passed",
            language = language
        )

        val isFastingActive = nowMillis in fajrMillis..iftarMillis
        val fastingProgress = when {
            nowMillis <= fajrMillis -> 0f
            nowMillis >= iftarMillis -> 1f
            iftarMillis > fajrMillis ->
                ((nowMillis - fajrMillis).toDouble() / (iftarMillis - fajrMillis).toDouble())
                    .toFloat()
                    .coerceIn(0f, 1f)
            else -> 0f
        }

        // Determine next upcoming milestone on this day (or next day's Imsak if passed)
        val milestones = listOf(
            "Imsak" to toEpochMillis(day, day.imsakMinutes, tz),
            "Fajr" to fajrMillis,
            "Sunrise" to toEpochMillis(day, day.sunriseMinutes, tz),
            "Dhuhr" to toEpochMillis(day, day.dhuhrMinutes, tz),
            "Asr" to toEpochMillis(day, day.asrMinutes, tz),
            "Maghrib (Iftar)" to iftarMillis,
            "Isha" to toEpochMillis(day, day.ishaMinutes, tz)
        )
        val nextMilestone = milestones.firstOrNull { it.second > nowMillis }
            ?: nextDay?.let {
                "Next Day Imsak" to toEpochMillis(it, it.imsakMinutes, tz)
            }

        return DayCountdownSummary(
            imsak = imsakCountdown,
            iftar = iftarCountdown,
            isFastingWindowActive = isFastingActive,
            fastingProgressFraction = fastingProgress,
            nextPrayerName = nextMilestone?.first,
            nextPrayerRemainingMillis = nextMilestone?.let { it.second - nowMillis }
        )
    }

    fun findTodayRamadanDay(
        schedule: ImsakiyahSchedule,
        nowMillis: Long = System.currentTimeMillis()
    ): Int? {
        val tz = TimeZone.getTimeZone(schedule.city.timeZoneId)
        val nowCal = GregorianCalendar(tz, Locale.US).apply { timeInMillis = nowMillis }
        val y = nowCal.get(Calendar.YEAR)
        val m = nowCal.get(Calendar.MONTH) + 1
        val d = nowCal.get(Calendar.DAY_OF_MONTH)
        return schedule.days.firstOrNull {
            it.gregorianYear == y && it.gregorianMonth == m && it.gregorianDay == d
        }?.ramadanDay
    }

    fun toEpochMillis(day: RamadanDaySchedule, minutesFromMidnight: Int, tz: TimeZone): Long {
        val hour = minutesFromMidnight / 60
        val minute = minutesFromMidnight % 60
        return GregorianCalendar(tz, Locale.US).apply {
            set(Calendar.YEAR, day.gregorianYear)
            set(Calendar.MONTH, day.gregorianMonth - 1)
            set(Calendar.DAY_OF_MONTH, day.gregorianDay)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun buildEventCountdown(
        targetMillis: Long,
        nowMillis: Long,
        isSameLocalDay: Boolean,
        futureLabel: String,
        passedLabel: String,
        language: AppLanguage
    ): EventCountdown {
        val diff = targetMillis - nowMillis
        return when {
            diff > 0L -> {
                val totalSeconds = diff / 1000L
                val days = totalSeconds / 86_400L
                val phase = if (isSameLocalDay || days == 0L) {
                    EventPhase.UPCOMING_TODAY
                } else {
                    EventPhase.UPCOMING_FUTURE_DAY
                }
                EventCountdown(
                    phase = phase,
                    targetEpochMillis = targetMillis,
                    remainingMillis = diff,
                    elapsedMillis = 0L,
                    formattedCountdown = formatRemainingMillis(diff, language),
                    statusLabel = futureLabel
                )
            }
            else -> {
                val elapsed = -diff
                EventCountdown(
                    phase = EventPhase.PASSED,
                    targetEpochMillis = targetMillis,
                    remainingMillis = 0L,
                    elapsedMillis = elapsed,
                    formattedCountdown = formatElapsedCompact(elapsed, language),
                    statusLabel = passedLabel
                )
            }
        }
    }

    private fun isSameCalendarDay(aMillis: Long, bMillis: Long, tz: TimeZone): Boolean {
        val calA = GregorianCalendar(tz, Locale.US).apply { timeInMillis = aMillis }
        val calB = GregorianCalendar(tz, Locale.US).apply { timeInMillis = bMillis }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun formatRemainingMillis(millis: Long, language: AppLanguage = AppLanguage.ENGLISH): String {
        val totalSec = (millis.coerceAtLeast(0L)) / 1000L
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3600L
        val minutes = (totalSec % 3600L) / 60L
        val seconds = totalSec % 60L
        return if (days > 0L) {
            if (language == AppLanguage.ARABIC) {
                String.format(Locale.US, "%dي %02dس %02dد %02dث", days, hours, minutes, seconds)
            } else {
                String.format(Locale.US, "%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
            }
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
    }

    private fun formatElapsedCompact(millis: Long, language: AppLanguage): String {
        val totalMin = (millis.coerceAtLeast(0L)) / 60_000L
        val days = totalMin / 1440L
        val hours = (totalMin % 1440L) / 60L
        val mins = totalMin % 60L
        return if (language == AppLanguage.ARABIC) {
            when {
                days > 0L -> "منذ ${days}ي ${hours}س"
                hours > 0L -> "منذ ${hours}س ${mins}د"
                else -> "منذ ${mins}د"
            }
        } else {
            when {
                days > 0L -> "${days}d ${hours}h ago"
                hours > 0L -> "${hours}h ${mins}m ago"
                else -> "${mins}m ago"
            }
        }
    }
}
