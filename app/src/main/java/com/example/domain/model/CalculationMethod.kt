package com.example.domain.model

enum class CalculationMethod(
    val id: String,
    val displayName: String,
    val shortName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int? = null,
    val ramadanIshaMinutesAfterMaghrib: Int? = null,
    val maghribOffsetMinutes: Double = 0.0,
    val dhuhrOffsetMinutes: Double = 1.0,
    val description: String
) {
    MWL(
        id = "MWL",
        displayName = "Muslim World League (MWL)",
        shortName = "MWL",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        description = "Fajr 18° • Isha 17° (Europe, Far East, parts of Americas)"
    ),
    UMM_AL_QURA(
        id = "UMM_AL_QURA",
        displayName = "Umm al-Qura University, Makkah",
        shortName = "Umm al-Qura",
        fajrAngle = 18.5,
        ishaAngle = null,
        ishaMinutesAfterMaghrib = 90,
        ramadanIshaMinutesAfterMaghrib = 120,
        description = "Fajr 18.5° • Isha 120 min after Maghrib in Ramadan (Saudi Arabia)"
    ),
    EGYPTIAN(
        id = "EGYPTIAN",
        displayName = "Egyptian General Authority of Survey",
        shortName = "Egyptian",
        fajrAngle = 19.5,
        ishaAngle = 17.5,
        description = "Fajr 19.5° • Isha 17.5° (Egypt, Africa, Syria, Lebanon)"
    ),
    ISNA(
        id = "ISNA",
        displayName = "Islamic Society of North America (ISNA)",
        shortName = "ISNA",
        fajrAngle = 15.0,
        ishaAngle = 15.0,
        description = "Fajr 15° • Isha 15° (United States, Canada)"
    ),
    KARACHI(
        id = "KARACHI",
        displayName = "University of Islamic Sciences, Karachi",
        shortName = "Karachi",
        fajrAngle = 18.0,
        ishaAngle = 18.0,
        description = "Fajr 18° • Isha 18° (Pakistan, India, Bangladesh, Afghanistan)"
    ),
    DUBAI(
        id = "DUBAI",
        displayName = "Dubai / UAE Islamic Affairs",
        shortName = "Dubai / UAE",
        fajrAngle = 18.2,
        ishaAngle = 18.2,
        description = "Fajr 18.2° • Isha 18.2° (United Arab Emirates, Gulf)"
    ),
    JAKIM(
        id = "JAKIM",
        displayName = "JAKIM / MUIS (Southeast Asia)",
        shortName = "JAKIM / MUIS",
        fajrAngle = 20.0,
        ishaAngle = 18.0,
        description = "Fajr 20° • Isha 18° (Malaysia, Singapore, Indonesia, Brunei)"
    ),
    DIYANET(
        id = "DIYANET",
        displayName = "Diyanet (Presidency of Religious Affairs)",
        shortName = "Diyanet",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        description = "Fajr 18° • Isha 17° (Türkiye, Balkans)"
    );

    companion object {
        fun fromId(id: String?): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

enum class AsrMethod(
    val id: String,
    val displayName: String,
    val shadowFactor: Double
) {
    SHAFI(
        id = "SHAFI",
        displayName = "Standard (Shafi'i, Maliki, Hanbali)",
        shadowFactor = 1.0
    ),
    HANAFI(
        id = "HANAFI",
        displayName = "Hanafi",
        shadowFactor = 2.0
    );

    companion object {
        fun fromId(id: String?): AsrMethod =
            entries.firstOrNull { it.id == id } ?: SHAFI
    }
}

enum class HighLatitudeRule(
    val id: String,
    val displayName: String,
    val description: String
) {
    ANGLE_BASED(
        id = "ANGLE_BASED",
        displayName = "Angle-Based (1/60th Night)",
        description = "Scales twilight portion proportionally to angle/60 of the night"
    ),
    ONE_SEVENTH(
        id = "ONE_SEVENTH",
        displayName = "One-Seventh of Night",
        description = "Fajr/Isha capped at 1/7th of night duration from sunrise/sunset"
    ),
    MIDDLE_OF_NIGHT(
        id = "MIDDLE_OF_NIGHT",
        displayName = "Middle of Night",
        description = "Fajr/Isha capped at half the night duration"
    ),
    NONE(
        id = "NONE",
        displayName = "No Adjustment",
        description = "Pure astronomical angle without high-latitude clamping"
    );

    companion object {
        fun fromId(id: String?): HighLatitudeRule =
            entries.firstOrNull { it.id == id } ?: ANGLE_BASED
    }
}

enum class HijriStandard(
    val id: String,
    val displayName: String,
    val shortName: String
) {
    UMM_AL_QURA(
        id = "UMM_AL_QURA",
        displayName = "Umm al-Qura (Saudi Astronomical)",
        shortName = "Umm al-Qura"
    ),
    ISLAMIC_ASTRONOMICAL(
        id = "ISLAMIC_ASTRONOMICAL",
        displayName = "Astronomical Sighting (ICU Islamic)",
        shortName = "Astronomical"
    ),
    ISLAMIC_CIVIL(
        id = "ISLAMIC_CIVIL",
        displayName = "Tabular Civil (Arithmetic)",
        shortName = "Tabular Civil"
    );

    companion object {
        fun fromId(id: String?): HijriStandard =
            entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

enum class ExcelPaperSize(val id: String, val displayName: String, val ooxmlPaperSizeCode: Int) {
    A4("A4", "A4 (210 × 297 mm)", 9),
    LETTER("LETTER", "US Letter (8.5 × 11 in)", 1);

    companion object {
        fun fromId(id: String?): ExcelPaperSize =
            entries.firstOrNull { it.id == id } ?: A4
    }
}

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية");

    val isRtl: Boolean get() = this == ARABIC

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
