package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.AppLanguage
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.CustomCoordinatesDialog
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.DayDetailScreen
import com.example.ui.screens.ExcelExportScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ImsakiyahTheme

enum class ImsakiyahTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SCHEDULE(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_schedule"),
    DAILY(Icons.Filled.Today, Icons.Outlined.Today, "nav_daily"),
    EXPORT(Icons.Filled.Description, Icons.Outlined.Description, "nav_excel"),
    SETTINGS(Icons.Filled.Tune, Icons.Outlined.Tune, "nav_settings");

    fun label(strings: AppStrings): String = when (this) {
        SCHEDULE -> strings.navSchedule
        DAILY -> strings.navDayView
        EXPORT -> strings.navExcel
        SETTINGS -> strings.navSettings
    }
}

private const val XLSX_MIME_TYPE =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImsakiyahApp(
    viewModel: ImsakiyahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val language = uiState.settings.language
    val strings = remember(language) { stringsForLanguage(language) }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    ImsakiyahTheme(language = language) {
        CompositionLocalProvider(
            LocalLayoutDirection provides layoutDirection,
            LocalAppStrings provides strings
        ) {
            ImsakiyahAppContent(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImsakiyahAppContent(
    uiState: ImsakiyahUiState,
    viewModel: ImsakiyahViewModel
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(ImsakiyahTab.SCHEDULE) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showCustomCoordsDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = currentTab != ImsakiyahTab.SCHEDULE) {
        currentTab = ImsakiyahTab.SCHEDULE
    }

    val createExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(XLSX_MIME_TYPE)
    ) { uri ->
        if (uri != null) {
            viewModel.saveExcelToUri(context, uri)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.resolveCurrentGpsLocation()
        } else {
            viewModel.clearStatusMessage()
        }
    }

    fun triggerGpsLookup() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            viewModel.resolveCurrentGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun triggerSaveExcel() {
        createExcelLauncher.launch(viewModel.suggestedExcelFileName())
    }

    fun triggerShareExcel() {
        viewModel.createShareableExcelUri { uri, fileName ->
            val subject = if (uiState.settings.language == AppLanguage.ARABIC) {
                "إمساكية رمضان - ${uiState.settings.city.displayTitle}"
            } else {
                "Ramadan Imsakiyah - ${uiState.settings.city.displayTitle}"
            }
            val text = if (uiState.settings.language == AppLanguage.ARABIC) {
                "إمساكية رمضان ${uiState.settings.hijriYear} هـ ($fileName)"
            } else {
                "Printable Ramadan ${uiState.settings.hijriYear} AH Imsakiyah ($fileName)"
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = XLSX_MIME_TYPE
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = if (uiState.settings.language == AppLanguage.ARABIC) {
                "مشاركة أو فتح ملف الإكسل"
            } else {
                "Share or Open Excel Schedule"
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentTab) {
                                ImsakiyahTab.SCHEDULE -> "${strings.titleSchedulePrefix} • ${uiState.settings.city.name}"
                                ImsakiyahTab.DAILY -> "${strings.titleDayPrefix} ${uiState.selectedDayNumber} • ${uiState.settings.city.name}"
                                ImsakiyahTab.EXPORT -> strings.titleExcelExport
                                ImsakiyahTab.SETTINGS -> strings.titleSettings
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        val nextLang = if (uiState.settings.language == AppLanguage.ENGLISH) {
                            AppLanguage.ARABIC
                        } else {
                            AppLanguage.ENGLISH
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { viewModel.updateLanguage(nextLang) }
                                .testTag("topbar_language_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = strings.languageLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (uiState.settings.language == AppLanguage.ENGLISH) "العربية" else "EN",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        ImsakiyahTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tab.label(strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        ImsakiyahTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tab.label(strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier.widthIn(max = 900.dp)
                    when (currentTab) {
                        ImsakiyahTab.SCHEDULE -> {
                            ScheduleScreen(
                                uiState = uiState,
                                onOpenCityPicker = { showCityPicker = true },
                                onHijriYearChange = viewModel::updateHijriYear,
                                onSelectFilter = viewModel::setDayFilter,
                                onToggle24Hour = viewModel::toggle24HourFormat,
                                onSelectDay = { day ->
                                    viewModel.selectDay(day.ramadanDay)
                                    currentTab = ImsakiyahTab.DAILY
                                },
                                onQuickSaveExcel = ::triggerSaveExcel,
                                onQuickShareExcel = ::triggerShareExcel,
                                onNavigateToExportTab = { currentTab = ImsakiyahTab.EXPORT },
                                modifier = contentModifier
                            )
                        }
                        ImsakiyahTab.DAILY -> {
                            DayDetailScreen(
                                uiState = uiState,
                                onSelectDayNumber = viewModel::selectDay,
                                onOpenCityPicker = { showCityPicker = true },
                                modifier = contentModifier
                            )
                        }
                        ImsakiyahTab.EXPORT -> {
                            ExcelExportScreen(
                                uiState = uiState,
                                onSaveExcel = ::triggerSaveExcel,
                                onShareExcel = ::triggerShareExcel,
                                onToggle24Hour = viewModel::toggle24HourFormat,
                                onToggleHighlightSpecialNights = viewModel::toggleHighlightSpecialNights,
                                onToggleIncludeNotesSheet = viewModel::toggleIncludeNotesSheet,
                                onSelectPaperSize = viewModel::updateExcelPaperSize,
                                onSelectLandscape = viewModel::updateExcelLandscape,
                                modifier = contentModifier
                            )
                        }
                        ImsakiyahTab.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onSelectLanguage = viewModel::updateLanguage,
                                onOpenCityPicker = { showCityPicker = true },
                                onRequestGps = ::triggerGpsLookup,
                                onOpenCustomCoordinates = { showCustomCoordsDialog = true },
                                onHijriYearChange = viewModel::updateHijriYear,
                                onSelectHijriStandard = viewModel::updateHijriStandard,
                                onSelectHijriOffset = viewModel::updateHijriOffset,
                                onSelectCalculationMethod = viewModel::updateCalculationMethod,
                                onSelectAsrMethod = viewModel::updateAsrMethod,
                                onSelectImsakMinutes = viewModel::updateImsakMinutes,
                                onSelectHighLatitudeRule = viewModel::updateHighLatitudeRule,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            currentCity = uiState.settings.city,
            searchQuery = uiState.citySearchQuery,
            isLocatingGps = uiState.isLocatingGps,
            onSearchQueryChange = viewModel::setCitySearchQuery,
            onSelectCity = { city -> viewModel.selectCity(city) },
            onRequestGps = { triggerGpsLookup() },
            onOpenCustomCoordinates = {
                showCityPicker = false
                showCustomCoordsDialog = true
            },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showCustomCoordsDialog) {
        CustomCoordinatesDialog(
            initialCity = uiState.settings.city,
            onConfirm = viewModel::setCustomCity,
            onDismiss = { showCustomCoordsDialog = false }
        )
    }
}
