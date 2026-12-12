package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.ExcelPaperSize
import com.example.export.ImsakiyahExcelExporter
import com.example.ui.ImsakiyahUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun ExcelExportScreen(
    uiState: ImsakiyahUiState,
    onSaveExcel: () -> Unit,
    onShareExcel: () -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleHighlightSpecialNights: (Boolean) -> Unit,
    onToggleIncludeNotesSheet: (Boolean) -> Unit,
    onSelectPaperSize: (ExcelPaperSize) -> Unit,
    onSelectLandscape: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val schedule = uiState.schedule
    val settings = uiState.settings
    val lang = settings.language
    val isArabic = lang == AppLanguage.ARABIC
    val fileName = ImsakiyahExcelExporter.suggestedFileName(schedule)
    val sheetScroll = rememberScrollState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Export & Print Action Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = strings.printableExcelTitle,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.printableExcelTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = fileName,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrintBadge(
                            icon = Icons.Filled.Print,
                            label = "${settings.excelPaperSize.id} • ${if (settings.excelLandscape) strings.landscapeTag else strings.portraitTag}"
                        )
                        PrintBadge(
                            icon = null,
                            label = strings.fitOnePageTag
                        )
                        PrintBadge(
                            icon = null,
                            label = if (settings.includeNotesSheet) strings.twoSheetsTag else strings.oneSheetTag
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSaveExcel,
                            enabled = !uiState.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_save_xlsx_button")
                        ) {
                            if (uiState.isExporting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = strings.saveXlsx,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.saveXlsx)
                        }

                        OutlinedButton(
                            onClick = onShareExcel,
                            enabled = !uiState.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_share_xlsx_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = strings.shareOpen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.shareOpen)
                        }
                    }

                    uiState.lastExportFeedback?.let { feedback ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (feedback.isError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (feedback.isError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${feedback.fileName} — ${feedback.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Live Spreadsheet Preview (Paper White Sheet)
        item {
            Column {
                Text(
                    text = strings.workbookPrintPreview,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.workbookPreviewSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFD0D7DE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .horizontalScroll(sheetScroll)
                            .padding(10.dp)
                    ) {
                        val colSpecs = listOf(
                            "A" to 38.dp,
                            "B" to 66.dp,
                            "C" to 112.dp,
                            "D" to 104.dp,
                            "E" to 64.dp,
                            "F" to 64.dp,
                            "G" to 64.dp,
                            "H" to 64.dp,
                            "I" to 64.dp,
                            "J" to 68.dp,
                            "K" to 64.dp,
                            "L" to 74.dp
                        )
                        val totalSheetWidth = colSpecs.fold(0.dp) { acc, pair -> acc + pair.second }

                        Row(
                            modifier = Modifier
                                .width(totalSheetWidth)
                                .background(Color(0xFFF3F4F6))
                                .border(0.5.dp, Color(0xFFD0D7DE))
                        ) {
                            colSpecs.forEach { (letter, w) ->
                                Text(
                                    text = letter,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF4B5563),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .width(w)
                                        .padding(vertical = 3.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(totalSheetWidth)
                                .background(EmeraldDeep)
                                .padding(vertical = 8.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val titleBanner = if (isArabic) {
                                "إمساكية شهر رمضان ${settings.hijriYear} هـ — ${schedule.city.displayTitle}"
                            } else {
                                "RAMADAN ${settings.hijriYear} AH IMSAKIYAH — ${schedule.city.displayTitle.uppercase(Locale.US)}"
                            }
                            Text(
                                text = titleBanner,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(totalSheetWidth)
                                .background(Color(0xFFEAF2EF))
                                .border(0.5.dp, Color(0xFFD4DCE0))
                                .padding(vertical = 5.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${schedule.city.formattedCoordinates} | ${strings.methodShort(settings.calculationMethod)} | ${strings.asrNameFn(settings.asrMethod)} | ${strings.hijriStdShort(settings.hijriStandard)}",
                                color = EmeraldDeep,
                                fontSize = 9.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(totalSheetWidth)
                                .background(Color(0xFFFAF3DE))
                                .border(0.5.dp, Color(0xFFD4DCE0))
                                .padding(vertical = 4.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} ${strings.daysSuffix}) • ${schedule.eidAlFitrDateFormatted}",
                                color = Color(0xFF7C5A10),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp
                            )
                        }

                        val headers = listOf(
                            strings.colDay, strings.colWeekday, strings.colHijri, strings.colGregorian,
                            strings.colImsak, strings.colFajr, strings.colSunrise, strings.colDhuhr,
                            strings.colAsr, strings.colMaghrib, strings.colIsha, strings.colFast
                        )
                        Row(
                            modifier = Modifier
                                .width(totalSheetWidth)
                                .background(EmeraldDeep)
                        ) {
                            headers.forEachIndexed { idx, h ->
                                ExcelPreviewCell(
                                    text = h,
                                    width = colSpecs[idx].second,
                                    color = Color.White,
                                    bold = true
                                )
                            }
                        }

                        val previewRows = buildList {
                            addAll(schedule.days.take(7))
                            if (schedule.days.size > 8) {
                                add(schedule.days.last())
                            }
                        }

                        previewRows.forEachIndexed { idx, day ->
                            if (idx == 7 && schedule.days.size > 8) {
                                Box(
                                    modifier = Modifier
                                        .width(totalSheetWidth)
                                        .background(Color(0xFFF9FAFB))
                                        .border(0.5.dp, Color(0xFFD4DCE0))
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = strings.previewEllipsis(schedule.ramadanLengthDays),
                                        fontSize = 9.5.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                }
                            }

                            val isFriday = settings.highlightSpecialNights && day.isFriday
                            val isOddLastTen = settings.highlightSpecialNights && day.isOddLastTenNight
                            val rowBg = when {
                                isFriday -> Color(0xFFE6F4EE)
                                isOddLastTen -> Color(0xFFFFF7E0)
                                idx % 2 == 1 -> Color(0xFFF6F9F8)
                                else -> Color.White
                            }
                            val use24 = settings.use24HourFormat
                            val hijriText = if (isArabic) {
                                "${day.ramadanDay} رمضان ${day.hijriYear}"
                            } else {
                                "${day.ramadanDay} Ramadan ${day.hijriYear}"
                            }
                            val cells = listOf(
                                day.ramadanDay.toString(),
                                if (day.isOddLastTenNight) "${day.weekdayShort} ★" else day.weekdayShort,
                                hijriText,
                                day.gregorianDateFormatted,
                                PrayerTimeCalculator.formatTime(day.imsakMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.fajrMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.sunriseMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.dhuhrMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.asrMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.maghribMinutes, use24, lang),
                                PrayerTimeCalculator.formatTime(day.ishaMinutes, use24, lang),
                                PrayerTimeCalculator.formatDuration(day.fastingDurationMinutes, lang)
                            )

                            Row(
                                modifier = Modifier
                                    .width(totalSheetWidth)
                                    .background(rowBg)
                            ) {
                                cells.forEachIndexed { cIdx, text ->
                                    val isKey = cIdx in setOf(0, 4, 5, 9)
                                    ExcelPreviewCell(
                                        text = text,
                                        width = colSpecs[cIdx].second,
                                        color = if (isKey) EmeraldDeep else Color(0xFF1F2933),
                                        bold = isKey,
                                        mono = cIdx >= 4
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Printable Formatting Options
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.printWorksheetLayout,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = strings.paperSizeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExcelPaperSize.entries.forEach { size ->
                            FilterChip(
                                selected = settings.excelPaperSize == size,
                                onClick = { onSelectPaperSize(size) },
                                label = { Text(strings.paperSizeName(size)) },
                                modifier = Modifier.testTag("paper_size_${size.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = strings.pageOrientationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.excelLandscape,
                            onClick = { onSelectLandscape(true) },
                            label = { Text(strings.landscapeRecommended) },
                            modifier = Modifier.testTag("orientation_landscape")
                        )
                        FilterChip(
                            selected = !settings.excelLandscape,
                            onClick = { onSelectLandscape(false) },
                            label = { Text(strings.portraitLabel) },
                            modifier = Modifier.testTag("orientation_portrait")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SwitchOptionRow(
                        title = strings.switch24hTitle,
                        subtitle = strings.switch24hSubtitle,
                        checked = settings.use24HourFormat,
                        onCheckedChange = onToggle24Hour,
                        testTag = "switch_24h_format"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchOptionRow(
                        title = strings.switchHighlightTitle,
                        subtitle = strings.switchHighlightSubtitle,
                        checked = settings.highlightSpecialNights,
                        onCheckedChange = onToggleHighlightSpecialNights,
                        testTag = "switch_highlight_nights"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchOptionRow(
                        title = strings.switchNotesTitle,
                        subtitle = strings.switchNotesSubtitle,
                        checked = settings.includeNotesSheet,
                        onCheckedChange = onToggleIncludeNotesSheet,
                        testTag = "switch_notes_sheet"
                    )
                }
            }
        }
    }
}

@Composable
private fun PrintBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ExcelPreviewCell(
    text: String,
    width: Dp,
    color: Color,
    bold: Boolean = false,
    mono: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, Color(0xFFD4DCE0))
            .padding(vertical = 5.dp, horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = if (mono) JetBrainsMonoFamily else MaterialTheme.typography.bodySmall.fontFamily,
            fontSize = 9.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SwitchOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
