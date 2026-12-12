package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.astro.RamadanCalendarEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import com.example.domain.model.ExcelPaperSize
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.HijriStandard
import com.example.domain.model.ImsakiyahSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.imsakiyahDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "imsakiyah_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_REGION = stringPreferencesKey("city_region")
        val CITY_LAT = doublePreferencesKey("city_lat")
        val CITY_LON = doublePreferencesKey("city_lon")
        val CITY_ELEV = doublePreferencesKey("city_elev")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val CITY_IS_GPS = booleanPreferencesKey("city_is_gps")
        val CITY_IS_CUSTOM = booleanPreferencesKey("city_is_custom")

        val HIJRI_YEAR = intPreferencesKey("hijri_year")
        val HIJRI_STANDARD = stringPreferencesKey("hijri_standard")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val IMSAK_MINUTES = intPreferencesKey("imsak_minutes")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val USE_24H = booleanPreferencesKey("use_24h")
        val HIGHLIGHT_NIGHTS = booleanPreferencesKey("highlight_nights")
        val INCLUDE_NOTES_SHEET = booleanPreferencesKey("include_notes_sheet")
        val EXCEL_PAPER_SIZE = stringPreferencesKey("excel_paper_size")
        val EXCEL_LANDSCAPE = booleanPreferencesKey("excel_landscape")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val settingsFlow: Flow<ImsakiyahSettings> = context.imsakiyahDataStore.data.map { prefs ->
        val defaultCity = WorldCitiesRepository.defaultCity
        val cityId = prefs[Keys.CITY_ID]
        val savedPreset = WorldCitiesRepository.findById(cityId)

        val city = if (savedPreset != null && prefs[Keys.CITY_IS_CUSTOM] != true && prefs[Keys.CITY_IS_GPS] != true) {
            savedPreset
        } else if (prefs[Keys.CITY_NAME] != null && prefs[Keys.CITY_LAT] != null && prefs[Keys.CITY_LON] != null) {
            CityLocation(
                id = cityId ?: "custom",
                name = prefs[Keys.CITY_NAME] ?: defaultCity.name,
                country = prefs[Keys.CITY_COUNTRY] ?: "",
                region = prefs[Keys.CITY_REGION] ?: "Custom",
                latitude = prefs[Keys.CITY_LAT] ?: defaultCity.latitude,
                longitude = prefs[Keys.CITY_LON] ?: defaultCity.longitude,
                elevationMeters = prefs[Keys.CITY_ELEV] ?: 0.0,
                timeZoneId = prefs[Keys.CITY_TZ] ?: defaultCity.timeZoneId,
                recommendedMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD]),
                isGpsResolved = prefs[Keys.CITY_IS_GPS] ?: false,
                isCustom = prefs[Keys.CITY_IS_CUSTOM] ?: false
            )
        } else {
            defaultCity
        }

        val hijriStandard = HijriStandard.fromId(prefs[Keys.HIJRI_STANDARD])
        val defaultHijriYear = RamadanCalendarEngine.defaultRamadanHijriYear(standard = hijriStandard)

        ImsakiyahSettings(
            city = city,
            hijriYear = prefs[Keys.HIJRI_YEAR] ?: defaultHijriYear,
            hijriStandard = hijriStandard,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: city.recommendedMethod.id),
            asrMethod = AsrMethod.fromId(prefs[Keys.ASR_METHOD]),
            imsakMinutesBeforeFajr = (prefs[Keys.IMSAK_MINUTES] ?: 10).coerceIn(0, 30),
            highLatitudeRule = HighLatitudeRule.fromId(prefs[Keys.HIGH_LAT_RULE]),
            use24HourFormat = prefs[Keys.USE_24H] ?: true,
            highlightSpecialNights = prefs[Keys.HIGHLIGHT_NIGHTS] ?: true,
            includeNotesSheet = prefs[Keys.INCLUDE_NOTES_SHEET] ?: true,
            excelPaperSize = ExcelPaperSize.fromId(prefs[Keys.EXCEL_PAPER_SIZE]),
            excelLandscape = prefs[Keys.EXCEL_LANDSCAPE] ?: true,
            language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
        )
    }

    suspend fun saveSettings(settings: ImsakiyahSettings) {
        context.imsakiyahDataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = settings.city.id
            prefs[Keys.CITY_NAME] = settings.city.name
            prefs[Keys.CITY_COUNTRY] = settings.city.country
            prefs[Keys.CITY_REGION] = settings.city.region
            prefs[Keys.CITY_LAT] = settings.city.latitude
            prefs[Keys.CITY_LON] = settings.city.longitude
            prefs[Keys.CITY_ELEV] = settings.city.elevationMeters
            prefs[Keys.CITY_TZ] = settings.city.timeZoneId
            prefs[Keys.CITY_IS_GPS] = settings.city.isGpsResolved
            prefs[Keys.CITY_IS_CUSTOM] = settings.city.isCustom

            prefs[Keys.HIJRI_YEAR] = settings.hijriYear
            prefs[Keys.HIJRI_STANDARD] = settings.hijriStandard.id
            prefs[Keys.HIJRI_OFFSET] = settings.hijriOffsetDays
            prefs[Keys.CALC_METHOD] = settings.calculationMethod.id
            prefs[Keys.ASR_METHOD] = settings.asrMethod.id
            prefs[Keys.IMSAK_MINUTES] = settings.imsakMinutesBeforeFajr
            prefs[Keys.HIGH_LAT_RULE] = settings.highLatitudeRule.id
            prefs[Keys.USE_24H] = settings.use24HourFormat
            prefs[Keys.HIGHLIGHT_NIGHTS] = settings.highlightSpecialNights
            prefs[Keys.INCLUDE_NOTES_SHEET] = settings.includeNotesSheet
            prefs[Keys.EXCEL_PAPER_SIZE] = settings.excelPaperSize.id
            prefs[Keys.EXCEL_LANDSCAPE] = settings.excelLandscape
            prefs[Keys.APP_LANGUAGE] = settings.language.code
        }
    }
}
