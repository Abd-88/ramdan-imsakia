package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.RamadanDaySchedule
import com.example.ui.DayFilter
import com.example.ui.ImsakiyahUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrassLuminous
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.FridayRowDark
import com.example.ui.theme.FridayRowLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LastTenRowDark
import com.example.ui.theme.LastTenRowLight

@Composable
fun ScheduleScreen(
    uiState: ImsakiyahUiState,
    onOpenCityPicker: () -> Unit,
    onHijriYearChange: (Int) -> Unit,
    onSelectFilter: (DayFilter) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onSelectDay: (RamadanDaySchedule) -> Unit,
    onQuickSaveExcel: () -> Unit,
    onQuickShareExcel: () -> Unit,
    onNavigateToExportTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val schedule = uiState.schedule
    val settings = uiState.settings
    val lang = settings.language
    val use24 = settings.use24HourFormat
    val isDark = isSystemInDarkTheme()

    val filteredDays = remember(schedule.days, uiState.dayFilter) {
        when (uiState.dayFilter) {
            DayFilter.ALL -> schedule.days
            DayFilter.FRIDAYS -> schedule.days.filter { it.isFriday }
            DayFilter.LAST_TEN -> schedule.days.filter { it.isLastTenNights }
        }
    }

    val spotlightDay = remember(schedule.days, uiState.selectedDayNumber) {
        schedule.days.firstOrNull { it.ramadanDay == uiState.selectedDayNumber } ?: schedule.days.first()
    }

    val horizontalScrollState = rememberScrollState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Illustrated Twilight Hero Banner
        item {
            HeroBannerCard(
                uiState = uiState,
                onOpenCityPicker = onOpenCityPicker,
                onHijriYearChange = onHijriYearChange,
                onQuickSaveExcel = onQuickSaveExcel,
                onQuickShareExcel = onQuickShareExcel
            )
        }

        // 2. Spotlight Day Summary Card
        item {
            SpotlightDayCard(
                day = spotlightDay,
                use24Hour = use24,
                language = lang,
                onInspectDay = { onSelectDay(spotlightDay) },
                onOpenExcelPreview = onNavigateToExportTab
            )
        }

        // 3. Filter Chips & 24h/12h Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.dayFilter == DayFilter.ALL,
                            onClick = { onSelectFilter(DayFilter.ALL) },
                            label = { Text("${strings.filterAll} (${schedule.ramadanLengthDays})") },
                            modifier = Modifier.testTag("filter_all_days")
                        )
                    }
                    item {
                        FilterChip(
                            selected = uiState.dayFilter == DayFilter.FRIDAYS,
                            onClick = { onSelectFilter(DayFilter.FRIDAYS) },
                            label = { Text(strings.filterFridays) },
                            modifier = Modifier.testTag("filter_fridays")
                        )
                    }
                    item {
                        FilterChip(
                            selected = uiState.dayFilter == DayFilter.LAST_TEN,
                            onClick = { onSelectFilter(DayFilter.LAST_TEN) },
                            label = { Text(strings.filterLastTen) },
                            modifier = Modifier.testTag("filter_last_ten")
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggle24Hour(!use24) }
                        .testTag("toggle_time_format")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = strings.switch24hTitle,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (use24) "24h" else "12h",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 4. Synchronized Table Header
        item {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                color = EmeraldDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(horizontalScrollState)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderCell(strings.colDay, 52.dp)
                    HeaderCell(strings.colHijri, 116.dp)
                    HeaderCell(strings.colGregorian, 126.dp)
                    HeaderCell(strings.colImsak, 76.dp, highlight = true)
                    HeaderCell(strings.colFajr, 76.dp, highlight = true)
                    HeaderCell(strings.colSunrise, 76.dp)
                    HeaderCell(strings.colDhuhr, 76.dp)
                    HeaderCell(strings.colAsr, 76.dp)
                    HeaderCell(strings.colMaghrib, 80.dp, highlight = true)
                    HeaderCell(strings.colIsha, 76.dp)
                    HeaderCell(strings.colFast, 86.dp)
                }
            }
        }

        // 5. Table Rows
        itemsIndexed(filteredDays, key = { _, day -> day.ramadanDay }) { index, day ->
            val highlightFriday = settings.highlightSpecialNights && day.isFriday
            val highlightLastTen = settings.highlightSpecialNights && day.isOddLastTenNight

            val rowBg = when {
                highlightFriday -> if (isDark) FridayRowDark else FridayRowLight
                highlightLastTen -> if (isDark) LastTenRowDark else LastTenRowLight
                index % 2 == 1 -> MaterialTheme.colorScheme.surfaceContainerLow
                else -> MaterialTheme.colorScheme.surfaceContainerLowest
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg)
                    .clickable { onSelectDay(day) }
                    .testTag("schedule_row_day_${day.ramadanDay}")
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(horizontalScrollState)
                        .padding(vertical = 11.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Day badge
                    Box(
                        modifier = Modifier.width(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day.ramadanDay.toString(),
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (day.isOddLastTenNight) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = strings.oddNightBadge,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(start = 2.dp)
                                        .size(11.dp)
                                )
                            }
                        }
                    }

                    // Hijri Date
                    val hijriShortText = if (lang == AppLanguage.ARABIC) {
                        "${day.ramadanDay} رمضان ${day.hijriYear}"
                    } else {
                        "${day.ramadanDay} Ram ${day.hijriYear}"
                    }
                    Text(
                        text = hijriShortText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(116.dp),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Gregorian + Weekday
                    val gregCompact = day.gregorianDateFormatted.let {
                        if (it.length > 5 && lang == AppLanguage.ENGLISH) it.substring(0, 6) else it
                    }
                    Text(
                        text = "${day.weekdayShort}، $gregCompact".let {
                            if (lang == AppLanguage.ARABIC) it else "${day.weekdayShort}, $gregCompact"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (day.isFriday) FontWeight.Bold else FontWeight.Normal,
                        color = if (day.isFriday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(126.dp),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    TimeCell(PrayerTimeCalculator.formatTime(day.imsakMinutes, use24, lang), 76.dp, bold = true)
                    TimeCell(PrayerTimeCalculator.formatTime(day.fajrMinutes, use24, lang), 76.dp, bold = true)
                    TimeCell(PrayerTimeCalculator.formatTime(day.sunriseMinutes, use24, lang), 76.dp)
                    TimeCell(PrayerTimeCalculator.formatTime(day.dhuhrMinutes, use24, lang), 76.dp)
                    TimeCell(PrayerTimeCalculator.formatTime(day.asrMinutes, use24, lang), 76.dp)
                    TimeCell(PrayerTimeCalculator.formatTime(day.maghribMinutes, use24, lang), 80.dp, bold = true)
                    TimeCell(PrayerTimeCalculator.formatTime(day.ishaMinutes, use24, lang), 76.dp)
                    TimeCell(PrayerTimeCalculator.formatDuration(day.fastingDurationMinutes, lang), 86.dp)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            }
        }

        // 6. Astronomical Legend & Moon Sighting Note
        item {
            Surface(
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = strings.scheduleHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.moonSightingNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    uiState: ImsakiyahUiState,
    onOpenCityPicker: () -> Unit,
    onHijriYearChange: (Int) -> Unit,
    onQuickSaveExcel: () -> Unit,
    onQuickShareExcel: () -> Unit
) {
    val strings = LocalAppStrings.current
    val schedule = uiState.schedule
    val settings = uiState.settings
    val city = schedule.city
    val eraSuffix = if (settings.language == AppLanguage.ARABIC) "هـ" else "AH"

    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldMidnight)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ramadan_banner_1797057988956),
                contentDescription = stringResource(id = R.string.ramadan_banner_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                EmeraldMidnight.copy(alpha = 0.90f),
                                EmeraldDeep.copy(alpha = 0.80f),
                                EmeraldMidnight.copy(alpha = 0.72f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BrassLuminous.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenCityPicker)
                            .testTag("hero_city_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = strings.citiesButton,
                                tint = BrassLuminous,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = city.displayTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = Color.Black.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onHijriYearChange(settings.hijriYear - 1) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("hijri_year_prev")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous Hijri year",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "${settings.hijriYear} $eraSuffix",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrassLuminous,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onHijriYearChange(settings.hijriYear + 1) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("hijri_year_next")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next Hijri year",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.ramadanImsakiyahTitle,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} ${strings.daysSuffix})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrassLuminous,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${city.formattedCoordinates} • ${strings.methodShort(settings.calculationMethod)} • ${strings.hijriStdShort(settings.hijriStandard)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onQuickSaveExcel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassLuminous,
                            contentColor = EmeraldMidnight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_save_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = strings.saveXlsx,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.saveXlsx, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onQuickShareExcel,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_share_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.sharePrint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sharePrint)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightDayCard(
    day: RamadanDaySchedule,
    use24Hour: Boolean,
    language: AppLanguage,
    onInspectDay: () -> Unit,
    onOpenExcelPreview: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspectDay)
            .testTag("spotlight_day_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${day.hijriDateFormatted} • ${day.weekdayShort}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${day.gregorianDateFormatted} • ${strings.fastLabel} ${PrayerTimeCalculator.formatDuration(day.fastingDurationMinutes, language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenExcelPreview)
                        .testTag("spotlight_excel_preview_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TableChart,
                            contentDescription = strings.sheetView,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = strings.sheetView,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeyPrayerBox(
                    label = strings.imsakUpper,
                    time = PrayerTimeCalculator.formatTime(day.imsakMinutes, use24Hour, language),
                    emphasized = true,
                    modifier = Modifier.weight(1f)
                )
                KeyPrayerBox(
                    label = strings.fajrUpper,
                    time = PrayerTimeCalculator.formatTime(day.fajrMinutes, use24Hour, language),
                    emphasized = false,
                    modifier = Modifier.weight(1f)
                )
                KeyPrayerBox(
                    label = strings.maghribUpper,
                    time = PrayerTimeCalculator.formatTime(day.maghribMinutes, use24Hour, language),
                    emphasized = true,
                    modifier = Modifier.weight(1f)
                )
                KeyPrayerBox(
                    label = strings.ishaUpper,
                    time = PrayerTimeCalculator.formatTime(day.ishaMinutes, use24Hour, language),
                    emphasized = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KeyPrayerBox(
    label: String,
    time: String,
    emphasized: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (emphasized) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(12.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeaderCell(text: String, width: Dp, highlight: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (highlight) BrassLuminous else Color.White,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width),
        maxLines = 1
    )
}

@Composable
private fun TimeCell(text: String, width: Dp, bold: Boolean = false) {
    Text(
        text = text,
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width),
        maxLines = 1
    )
}
