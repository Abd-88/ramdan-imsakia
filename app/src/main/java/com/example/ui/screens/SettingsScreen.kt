package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.HijriStandard
import com.example.ui.ImsakiyahUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: ImsakiyahUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenCityPicker: () -> Unit,
    onRequestGps: () -> Unit,
    onOpenCustomCoordinates: () -> Unit,
    onHijriYearChange: (Int) -> Unit,
    onSelectHijriStandard: (HijriStandard) -> Unit,
    onSelectHijriOffset: (Int) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onSelectAsrMethod: (AsrMethod) -> Unit,
    onSelectImsakMinutes: (Int) -> Unit,
    onSelectHighLatitudeRule: (HighLatitudeRule) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val settings = uiState.settings
    val city = settings.city

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. App Language Card
        item {
            SettingsCard(
                icon = Icons.Filled.Translate,
                title = strings.languageLabel,
                subtitle = strings.languageSubtitle
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val label = when (lang) {
                            AppLanguage.ENGLISH -> strings.englishOption
                            AppLanguage.ARABIC -> strings.arabicOption
                        }
                        FilterChip(
                            selected = settings.language == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("language_${lang.code}")
                        )
                    }
                }
            }
        }

        // 1. City & Coordinates Card
        item {
            SettingsCard(
                icon = Icons.Filled.Public,
                title = strings.cityLocationTitle,
                subtitle = strings.cityLocationSubtitle
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = city.displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${city.formattedCoordinates} • ${strings.elevMetersFormat(city.elevationMeters.toInt())}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${strings.timezoneLabel}: ${city.timeZoneId}" +
                                if (uiState.schedule.hasDstTransition) " ${strings.dstAutoApplied}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRequestGps,
                        enabled = !uiState.isLocatingGps,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_gps_button")
                    ) {
                        if (uiState.isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = strings.gpsButton,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (uiState.isLocatingGps) strings.locatingButton else strings.gpsButton)
                    }

                    OutlinedButton(
                        onClick = onOpenCityPicker,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_city_list_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationCity,
                            contentDescription = strings.citiesButton,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.citiesButton)
                    }

                    OutlinedButton(
                        onClick = onOpenCustomCoordinates,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_custom_coords_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditLocationAlt,
                            contentDescription = strings.coordsButton,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.coordsButton)
                    }
                }
            }
        }

        // 2. Hijri & Gregorian Calendar Alignment Card
        item {
            SettingsCard(
                icon = Icons.Filled.CalendarMonth,
                title = strings.hijriGregCalendarTitle,
                subtitle = strings.hijriGregCalendarSubtitle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.ramadanHijriYear,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = uiState.schedule.dateRangeFormatted,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onHijriYearChange(settings.hijriYear - 1) },
                                modifier = Modifier.testTag("settings_hijri_year_prev")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = strings.ramadanHijriYear
                                )
                            }
                            val hijriSuffix = if (settings.language == AppLanguage.ARABIC) "هـ" else "AH"
                            Text(
                                text = "${settings.hijriYear} $hijriSuffix",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onHijriYearChange(settings.hijriYear + 1) },
                                modifier = Modifier.testTag("settings_hijri_year_next")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = strings.ramadanHijriYear
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.hijriStandardLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                HijriStandard.entries.forEach { std ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHijriStandard(std) }
                            .padding(vertical = 4.dp)
                            .testTag("hijri_std_${std.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.hijriStandard == std,
                            onClick = { onSelectHijriStandard(std) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.hijriStdName(std),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = strings.moonSightingOffsetLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-2, -1, 0, 1, 2).forEach { offset ->
                        val label = if (offset == 0) {
                            strings.exactZeroDay
                        } else {
                            strings.dayOffsetFormat(offset)
                        }
                        FilterChip(
                            selected = settings.hijriOffsetDays == offset,
                            onClick = { onSelectHijriOffset(offset) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("hijri_offset_$offset")
                        )
                    }
                }
            }
        }

        // 3. Astronomical Calculation Settings Card
        item {
            SettingsCard(
                icon = Icons.Filled.Tune,
                title = strings.astroParamsTitle,
                subtitle = strings.astroParamsSubtitle
            ) {
                Text(
                    text = strings.calculationConventionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                CalculationMethod.entries.forEachIndexed { idx, method ->
                    val selected = settings.calculationMethod == method
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCalculationMethod(method) }
                            .padding(vertical = 6.dp)
                            .testTag("calc_method_${method.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onSelectCalculationMethod(method) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.methodName(method),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = strings.methodDesc(method),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (idx < CalculationMethod.entries.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.asrMethodLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AsrMethod.entries.forEach { asr ->
                        FilterChip(
                            selected = settings.asrMethod == asr,
                            onClick = { onSelectAsrMethod(asr) },
                            label = { Text(strings.asrNameFn(asr)) },
                            modifier = Modifier.testTag("asr_method_${asr.id}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.imsakMarginLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5, 10, 12, 15, 20).forEach { mins ->
                        FilterChip(
                            selected = settings.imsakMinutesBeforeFajr == mins,
                            onClick = { onSelectImsakMinutes(mins) },
                            label = { Text("$mins ${strings.minutesShort}") },
                            modifier = Modifier.testTag("imsak_margin_$mins")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.highLatitudeRuleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                HighLatitudeRule.entries.forEach { rule ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHighLatitudeRule(rule) }
                            .padding(vertical = 4.dp)
                            .testTag("high_lat_${rule.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.highLatitudeRule == rule,
                            onClick = { onSelectHighLatitudeRule(rule) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.highLatName(rule),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = strings.highLatDesc(rule),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
