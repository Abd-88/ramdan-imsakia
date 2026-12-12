package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocationHelper
import com.example.data.SettingsRepository
import com.example.data.WorldCitiesRepository
import com.example.domain.astro.RamadanCalendarEngine
import com.example.domain.astro.RamadanCountdownCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import com.example.domain.model.ExcelPaperSize
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.HijriStandard
import com.example.domain.model.ImsakiyahSchedule
import com.example.domain.model.ImsakiyahSettings
import com.example.export.ImsakiyahExcelExporter
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DayFilter(val label: String) {
    ALL("All Days"),
    FRIDAYS("Fridays"),
    LAST_TEN("Last 10 Nights")
}

data class ExportResultFeedback(
    val fileName: String,
    val byteCount: Int,
    val message: String,
    val isError: Boolean = false
)

data class ImsakiyahUiState(
    val settings: ImsakiyahSettings,
    val schedule: ImsakiyahSchedule,
    val selectedDayNumber: Int = 1,
    val dayFilter: DayFilter = DayFilter.ALL,
    val citySearchQuery: String = "",
    val isLocatingGps: Boolean = false,
    val isExporting: Boolean = false,
    val statusMessage: String? = null,
    val lastExportFeedback: ExportResultFeedback? = null
)

class ImsakiyahViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)

    private val initialSettings = ImsakiyahSettings(
        city = WorldCitiesRepository.defaultCity,
        hijriYear = RamadanCalendarEngine.defaultRamadanHijriYear()
    )

    private val initialSchedule = RamadanCalendarEngine.generateSchedule(initialSettings)

    private val _uiState = MutableStateFlow(
        ImsakiyahUiState(
            settings = initialSettings,
            schedule = initialSchedule,
            selectedDayNumber = RamadanCountdownCalculator.findTodayRamadanDay(initialSchedule) ?: 1
        )
    )
    val uiState: StateFlow<ImsakiyahUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = settingsRepository.settingsFlow.first()
            applySettings(saved, persist = false, selectTodayIfAvailable = true)
        }
    }

    fun selectCity(city: CityLocation, adoptRecommendedMethod: Boolean = true) {
        val current = _uiState.value.settings
        val updated = current.copy(
            city = city,
            calculationMethod = if (adoptRecommendedMethod) city.recommendedMethod else current.calculationMethod
        )
        applySettings(updated)
    }

    fun setCustomCity(
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        elevationMeters: Double,
        timeZoneId: String
    ) {
        val cleanName = name.trim().ifEmpty { "Custom City" }
        val recommended = WorldCitiesRepository.recommendMethodForLocation(latitude, longitude)
        val city = CityLocation(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            country = country.trim(),
            region = "Custom",
            latitude = latitude.coerceIn(-89.9, 89.9),
            longitude = longitude.coerceIn(-180.0, 180.0),
            elevationMeters = elevationMeters.coerceIn(0.0, 9000.0),
            timeZoneId = timeZoneId,
            recommendedMethod = recommended,
            isCustom = true
        )
        selectCity(city, adoptRecommendedMethod = true)
    }

    fun resolveCurrentGpsLocation() {
        if (_uiState.value.isLocatingGps) return
        _uiState.update { it.copy(isLocatingGps = true, statusMessage = null) }
        viewModelScope.launch {
            val isArabic = _uiState.value.settings.language == AppLanguage.ARABIC
            when (val result = LocationHelper.resolveCurrentCity(getApplication())) {
                is LocationHelper.LocationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            statusMessage = if (isArabic) {
                                "تم تحديث الموقع إلى ${result.city.displayTitle}"
                            } else {
                                "Location updated to ${result.city.displayTitle}"
                            }
                        )
                    }
                    selectCity(result.city, adoptRecommendedMethod = true)
                }
                is LocationHelper.LocationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            statusMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun updateHijriYear(year: Int) {
        val clamped = year.coerceIn(1440, 1465)
        applySettings(_uiState.value.settings.copy(hijriYear = clamped))
    }

    fun updateHijriStandard(standard: HijriStandard) {
        applySettings(_uiState.value.settings.copy(hijriStandard = standard))
    }

    fun updateHijriOffset(offsetDays: Int) {
        applySettings(_uiState.value.settings.copy(hijriOffsetDays = offsetDays.coerceIn(-2, 2)))
    }

    fun updateCalculationMethod(method: CalculationMethod) {
        applySettings(_uiState.value.settings.copy(calculationMethod = method))
    }

    fun updateAsrMethod(asrMethod: AsrMethod) {
        applySettings(_uiState.value.settings.copy(asrMethod = asrMethod))
    }

    fun updateImsakMinutes(minutes: Int) {
        applySettings(_uiState.value.settings.copy(imsakMinutesBeforeFajr = minutes.coerceIn(0, 30)))
    }

    fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        applySettings(_uiState.value.settings.copy(highLatitudeRule = rule))
    }

    fun toggle24HourFormat(use24Hour: Boolean) {
        applySettings(_uiState.value.settings.copy(use24HourFormat = use24Hour))
    }

    fun toggleHighlightSpecialNights(enabled: Boolean) {
        applySettings(_uiState.value.settings.copy(highlightSpecialNights = enabled))
    }

    fun toggleIncludeNotesSheet(enabled: Boolean) {
        applySettings(_uiState.value.settings.copy(includeNotesSheet = enabled))
    }

    fun updateExcelPaperSize(paperSize: ExcelPaperSize) {
        applySettings(_uiState.value.settings.copy(excelPaperSize = paperSize))
    }

    fun updateExcelLandscape(landscape: Boolean) {
        applySettings(_uiState.value.settings.copy(excelLandscape = landscape))
    }

    fun updateLanguage(language: AppLanguage) {
        applySettings(_uiState.value.settings.copy(language = language))
    }

    fun selectDay(dayNumber: Int) {
        _uiState.update { it.copy(selectedDayNumber = dayNumber.coerceIn(1, it.schedule.ramadanLengthDays)) }
    }

    fun setDayFilter(filter: DayFilter) {
        _uiState.update { it.copy(dayFilter = filter) }
    }

    fun setCitySearchQuery(query: String) {
        _uiState.update { it.copy(citySearchQuery = query) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun suggestedExcelFileName(): String =
        ImsakiyahExcelExporter.suggestedFileName(_uiState.value.schedule)

    fun saveExcelToUri(context: Context, uri: Uri) {
        val schedule = _uiState.value.schedule
        val isArabic = schedule.settings.language == AppLanguage.ARABIC
        val fileName = ImsakiyahExcelExporter.suggestedFileName(schedule)
        _uiState.update { it.copy(isExporting = true) }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = ImsakiyahExcelExporter.exportToBytes(schedule)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(bytes)
                        out.flush()
                    } ?: error("Could not open destination document stream.")
                    bytes.size
                }
            }
            result.fold(
                onSuccess = { size ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = if (isArabic) {
                                "تم حفظ ملف الإكسل ($fileName)"
                            } else {
                                "Saved printable Excel schedule ($fileName)"
                            },
                            lastExportFeedback = ExportResultFeedback(
                                fileName = fileName,
                                byteCount = size,
                                message = if (isArabic) {
                                    "تم الحفظ بنجاح (${size / 1024} كيلوبايت)"
                                } else {
                                    "Saved successfully (${size / 1024} KB)"
                                }
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = if (isArabic) {
                                "فشل التصدير: ${err.localizedMessage ?: "خطأ غير معروف"}"
                            } else {
                                "Export failed: ${err.localizedMessage ?: "Unknown error"}"
                            },
                            lastExportFeedback = ExportResultFeedback(
                                fileName = fileName,
                                byteCount = 0,
                                message = err.localizedMessage ?: if (isArabic) "تعذر كتابة الملف" else "Unable to write file",
                                isError = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun createShareableExcelUri(onReady: (Uri, String) -> Unit) {
        val schedule = _uiState.value.schedule
        val isArabic = schedule.settings.language == AppLanguage.ARABIC
        val fileName = ImsakiyahExcelExporter.suggestedFileName(schedule)
        val context = getApplication<Application>().applicationContext
        _uiState.update { it.copy(isExporting = true) }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = ImsakiyahExcelExporter.exportToBytes(schedule)
                    val dir = File(context.cacheDir, "schedules").apply { mkdirs() }
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { out ->
                        out.write(bytes)
                        out.flush()
                    }
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    uri to bytes.size
                }
            }
            result.fold(
                onSuccess = { (uri, size) ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            lastExportFeedback = ExportResultFeedback(
                                fileName = fileName,
                                byteCount = size,
                                message = if (isArabic) {
                                    "جاهز للمشاركة أو الفتح (${size / 1024} كيلوبايت)"
                                } else {
                                    "Ready to share or open (${size / 1024} KB)"
                                }
                            )
                        )
                    }
                    onReady(uri, fileName)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = if (isArabic) {
                                "فشلت المشاركة: ${err.localizedMessage ?: "خطأ غير معروف"}"
                            } else {
                                "Share failed: ${err.localizedMessage ?: "Unknown error"}"
                            }
                        )
                    }
                }
            )
        }
    }

    private fun applySettings(
        newSettings: ImsakiyahSettings,
        persist: Boolean = true,
        selectTodayIfAvailable: Boolean = false
    ) {
        val newSchedule = RamadanCalendarEngine.generateSchedule(newSettings)
        val todayDay = if (selectTodayIfAvailable) {
            RamadanCountdownCalculator.findTodayRamadanDay(newSchedule)
        } else {
            null
        }
        _uiState.update { state ->
            state.copy(
                settings = newSettings,
                schedule = newSchedule,
                selectedDayNumber = (todayDay ?: state.selectedDayNumber)
                    .coerceIn(1, newSchedule.ramadanLengthDays)
            )
        }
        if (persist) {
            viewModelScope.launch {
                settingsRepository.saveSettings(newSettings)
            }
        }
    }
}
