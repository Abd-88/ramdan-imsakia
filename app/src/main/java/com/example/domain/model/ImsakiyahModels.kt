package com.example.domain.model

import kotlin.math.abs

data class CityLocation(
    val id: String,
    val name: String,
    val country: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double = 0.0,
    val timeZoneId: String,
    val recommendedMethod: CalculationMethod = CalculationMethod.MWL,
    val isGpsResolved: Boolean = false,
    val isCustom: Boolean = false
) {
    val displayTitle: String
        get() = if (country.isNotBlank()) "$name, $country" else name

    val formattedCoordinates: String
        get() {
            val latDir = if (latitude >= 0) "N" else "S"
            val lonDir = if (longitude >= 0) "E" else "W"
            return String.format(
                java.util.Locale.US,
                "%.4f° %s, %.4f° %s",
                abs(latitude),
                latDir,
                abs(longitude),
                lonDir
            )
        }
}

data class ImsakiyahSettings(
    val city: CityLocation,
    val hijriYear: Int,
    val hijriStandard: HijriStandard = HijriStandard.UMM_AL_QURA,
    val hijriOffsetDays: Int = 0,
    val calculationMethod: CalculationMethod = city.recommendedMethod,
    val asrMethod: AsrMethod = AsrMethod.SHAFI,
    val imsakMinutesBeforeFajr: Int = 10,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val use24HourFormat: Boolean = true,
    val highlightSpecialNights: Boolean = true,
    val includeNotesSheet: Boolean = true,
    val excelPaperSize: ExcelPaperSize = ExcelPaperSize.A4,
    val excelLandscape: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH
)

data class RamadanDaySchedule(
    val ramadanDay: Int,
    val hijriYear: Int,
    val hijriDateFormatted: String,
    val hijriDateShort: String,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val gregorianDateFormatted: String,
    val gregorianDateIso: String,
    val weekdayShort: String,
    val weekdayFull: String,
    val isFriday: Boolean,
    val utcOffsetHours: Double,
    val isDst: Boolean,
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
) {
    val isLastTenNights: Boolean get() = ramadanDay >= 21
    val isOddLastTenNight: Boolean get() = ramadanDay in setOf(21, 23, 25, 27, 29)
}

data class ImsakiyahSchedule(
    val city: CityLocation,
    val settings: ImsakiyahSettings,
    val days: List<RamadanDaySchedule>,
    val ramadanLengthDays: Int,
    val dateRangeFormatted: String,
    val eidAlFitrDateFormatted: String,
    val minFastingMinutes: Int,
    val maxFastingMinutes: Int,
    val hasDstTransition: Boolean
)
