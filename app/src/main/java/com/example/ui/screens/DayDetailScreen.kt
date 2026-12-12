package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.astro.RamadanCountdownCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.RamadanDaySchedule
import com.example.ui.ImsakiyahUiState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrassLuminous
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun DayDetailScreen(
    uiState: ImsakiyahUiState,
    onSelectDayNumber: (Int) -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val schedule = uiState.schedule
    val settings = uiState.settings
    val lang = settings.language
    val city = schedule.city
    val use24 = settings.use24HourFormat

    val selectedDay = remember(schedule.days, uiState.selectedDayNumber) {
        schedule.days.firstOrNull { it.ramadanDay == uiState.selectedDayNumber }
            ?: schedule.days.first()
    }
    val nextDay = remember(schedule.days, selectedDay.ramadanDay) {
        schedule.days.firstOrNull { it.ramadanDay == selectedDay.ramadanDay + 1 }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val todayRamadanDay = remember(schedule, nowMillis / 60_000L) {
        RamadanCountdownCalculator.findTodayRamadanDay(schedule, nowMillis)
    }

    val countdown = remember(selectedDay, city.timeZoneId, nowMillis, nextDay, lang) {
        RamadanCountdownCalculator.compute(
            day = selectedDay,
            timeZoneId = city.timeZoneId,
            nowMillis = nowMillis,
            nextDay = nextDay,
            language = lang
        )
    }

    val dayStripState = rememberLazyListState()
    LaunchedEffect(selectedDay.ramadanDay) {
        val targetIndex = (selectedDay.ramadanDay - 1).coerceIn(0, (schedule.days.size - 1).coerceAtLeast(0))
        dayStripState.animateScrollToItem(targetIndex)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Day Header & Horizontal Day Scrubber
        item {
            DayHeaderNavigatorCard(
                day = selectedDay,
                totalDays = schedule.ramadanLengthDays,
                cityTitle = city.displayTitle,
                todayRamadanDay = todayRamadanDay,
                onPreviousDay = {
                    if (selectedDay.ramadanDay > 1) {
                        onSelectDayNumber(selectedDay.ramadanDay - 1)
                    }
                },
                onNextDay = {
                    if (selectedDay.ramadanDay < schedule.ramadanLengthDays) {
                        onSelectDayNumber(selectedDay.ramadanDay + 1)
                    }
                },
                onJumpToToday = {
                    todayRamadanDay?.let { onSelectDayNumber(it) }
                },
                onOpenCityPicker = onOpenCityPicker
            )
        }

        // 2. Quick Day Selector Strip (1..29/30)
        item {
            LazyRow(
                state = dayStripState,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(schedule.days, key = { it.ramadanDay }) { dayItem ->
                    val isSelected = dayItem.ramadanDay == selectedDay.ramadanDay
                    val isToday = dayItem.ramadanDay == todayRamadanDay
                    DayNumberChip(
                        day = dayItem,
                        isSelected = isSelected,
                        isToday = isToday,
                        onClick = { onSelectDayNumber(dayItem.ramadanDay) }
                    )
                }
            }
        }

        // 3. Time Remaining Until Imsak & Iftar Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val imsakStatus = if (countdown.imsak.phase == RamadanCountdownCalculator.EventPhase.PASSED) {
                        strings.imsakPassed
                    } else {
                        strings.remainingUntilImsak
                    }
                    val iftarStatus = if (countdown.iftar.phase == RamadanCountdownCalculator.EventPhase.PASSED) {
                        strings.iftarPassed
                    } else {
                        strings.remainingUntilIftar
                    }

                    CountdownMilestoneCard(
                        title = strings.imsakUpper,
                        subtitle = strings.startOfFastSubtitle(
                            PrayerTimeCalculator.formatTime(selectedDay.fajrMinutes, use24, lang)
                        ),
                        scheduledTime = PrayerTimeCalculator.formatTime(selectedDay.imsakMinutes, use24, lang),
                        statusLabel = imsakStatus,
                        formattedCountdown = countdown.imsak.formattedCountdown,
                        icon = Icons.Filled.NightsStay,
                        accentEmerald = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("countdown_imsak_card")
                    )
                    CountdownMilestoneCard(
                        title = strings.iftarUpper,
                        subtitle = strings.breakFastSubtitle,
                        scheduledTime = PrayerTimeCalculator.formatTime(selectedDay.maghribMinutes, use24, lang),
                        statusLabel = iftarStatus,
                        formattedCountdown = countdown.iftar.formattedCountdown,
                        icon = Icons.Filled.WbTwilight,
                        accentEmerald = false,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("countdown_iftar_card")
                    )
                }

                // Fasting Window & Next Prayer Progress Card
                FastingProgressCard(
                    day = selectedDay,
                    countdown = countdown,
                    use24Hour = use24,
                    language = lang
                )
            }
        }

        // 4. Complete Prayer Times List for This Ramadan Day
        item {
            PrayerTimesListCard(
                day = selectedDay,
                use24Hour = use24,
                language = lang,
                nextPrayerKey = countdown.nextPrayerName
            )
        }

        // 5. Astronomical & Calendar Metadata Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.astroCalendarSummary,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AstroMetricColumn(
                            label = strings.fastingMetric,
                            value = PrayerTimeCalculator.formatDuration(selectedDay.fastingDurationMinutes, lang)
                        )
                        AstroMetricColumn(
                            label = strings.daylightMetric,
                            value = PrayerTimeCalculator.formatDuration(selectedDay.daylightDurationMinutes, lang)
                        )
                        AstroMetricColumn(
                            label = strings.solarDeclMetric,
                            value = String.format(Locale.US, "%+.2f°", selectedDay.solarDeclinationDeg)
                        )
                        AstroMetricColumn(
                            label = strings.utcOffsetMetric,
                            value = formatOffset(selectedDay.utcOffsetHours, selectedDay.isDst)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${city.displayTitle} (${city.formattedCoordinates}) • ${strings.methodName(settings.calculationMethod)} • ${strings.asrNameFn(settings.asrMethod)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DayHeaderNavigatorCard(
    day: RamadanDaySchedule,
    totalDays: Int,
    cityTitle: String,
    todayRamadanDay: Int?,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(EmeraldMidnight, EmeraldDeep)
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BrassLuminous.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenCityPicker)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = strings.citiesButton,
                                tint = BrassLuminous,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = cityTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (todayRamadanDay != null && todayRamadanDay != day.ramadanDay) {
                            Surface(
                                color = BrassLuminous,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onJumpToToday)
                                    .testTag("day_detail_jump_today")
                            ) {
                                Text(
                                    text = strings.todayLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldMidnight,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (day.isFriday || day.isOddLastTenNight) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = when {
                                        day.isFriday && day.isOddLastTenNight -> strings.jumuahOddBadge
                                        day.isFriday -> strings.jumuahBadge
                                        else -> strings.oddNightBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrassLuminous,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPreviousDay,
                        enabled = day.ramadanDay > 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("day_detail_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Ramadan day",
                            tint = if (day.ramadanDay > 1) Color.White else Color.White.copy(alpha = 0.35f)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = day.hijriDateFormatted,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${day.weekdayFull}، ${day.gregorianDateFormatted} • ${strings.dayOfFormat(day.ramadanDay, totalDays)}".let {
                                if (strings.language == AppLanguage.ARABIC) it else "${day.weekdayFull}, ${day.gregorianDateFormatted} • ${strings.dayOfFormat(day.ramadanDay, totalDays)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BrassLuminous
                        )
                    }

                    IconButton(
                        onClick = onNextDay,
                        enabled = day.ramadanDay < totalDays,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("day_detail_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Ramadan day",
                            tint = if (day.ramadanDay < totalDays) Color.White else Color.White.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayNumberChip(
    day: RamadanDaySchedule,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        day.isFriday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        day.isOddLastTenNight -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected || isToday) 1.5.dp else 1.dp,
            color = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("day_chip_${day.ramadanDay}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = day.ramadanDay.toString(),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                if (day.isOddLastTenNight) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = strings.oddNightBadge,
                        tint = if (isSelected) BrassLuminous else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            Text(
                text = if (isToday) strings.todayLabel else day.weekdayShort,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) contentColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CountdownMilestoneCard(
    title: String,
    subtitle: String,
    scheduledTime: String,
    statusLabel: String,
    formattedCountdown: String,
    icon: ImageVector,
    accentEmerald: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (accentEmerald) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    }
    val accentColor = if (accentEmerald) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                Text(
                    text = scheduledTime,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formattedCountdown,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FastingProgressCard(
    day: RamadanDaySchedule,
    countdown: RamadanCountdownCalculator.DayCountdownSummary,
    use24Hour: Boolean,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = strings.fastingWindowPrefix,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${strings.fastingWindowPrefix}: ${PrayerTimeCalculator.formatDuration(day.fastingDurationMinutes, language)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val pct = (countdown.fastingProgressFraction * 100).toInt()
                Text(
                    text = when {
                        countdown.isFastingWindowActive -> "$pct${strings.elapsedSuffix}"
                        countdown.iftar.phase == RamadanCountdownCalculator.EventPhase.PASSED -> strings.completedLabel
                        else -> "${PrayerTimeCalculator.formatTime(day.fajrMinutes, use24Hour, language)} → ${PrayerTimeCalculator.formatTime(day.maghribMinutes, use24Hour, language)}"
                    },
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (countdown.isFastingWindowActive) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { countdown.fastingProgressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }

            if (countdown.nextPrayerName != null && countdown.nextPrayerRemainingMillis != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val nextLabel = strings.prayerLabelByKey(countdown.nextPrayerName)
                val remaining = RamadanCountdownCalculator.formatRemainingMillis(
                    countdown.nextPrayerRemainingMillis,
                    language
                )
                Text(
                    text = "${strings.nextMilestonePrefix}: $nextLabel ($remaining)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PrayerTimesListCard(
    day: RamadanDaySchedule,
    use24Hour: Boolean,
    language: AppLanguage,
    nextPrayerKey: String?
) {
    val strings = LocalAppStrings.current
    data class PrayerRowItem(
        val key: String,
        val name: String,
        val subtitle: String,
        val time: String,
        val isKeyFast: Boolean
    )

    val rows = listOf(
        PrayerRowItem("Imsak", strings.imsakName, strings.imsakDesc, PrayerTimeCalculator.formatTime(day.imsakMinutes, use24Hour, language), true),
        PrayerRowItem("Fajr", strings.fajrName, strings.fajrDesc, PrayerTimeCalculator.formatTime(day.fajrMinutes, use24Hour, language), true),
        PrayerRowItem("Sunrise", strings.sunriseName, strings.sunriseDesc, PrayerTimeCalculator.formatTime(day.sunriseMinutes, use24Hour, language), false),
        PrayerRowItem("Dhuhr", strings.dhuhrName, strings.dhuhrDesc, PrayerTimeCalculator.formatTime(day.dhuhrMinutes, use24Hour, language), false),
        PrayerRowItem("Asr", strings.asrName, strings.asrDesc, PrayerTimeCalculator.formatTime(day.asrMinutes, use24Hour, language), false),
        PrayerRowItem("Maghrib (Iftar)", strings.maghribIftarName, strings.maghribDesc, PrayerTimeCalculator.formatTime(day.maghribMinutes, use24Hour, language), true),
        PrayerRowItem("Isha", strings.ishaName, strings.ishaDesc, PrayerTimeCalculator.formatTime(day.ishaMinutes, use24Hour, language), false),
        PrayerRowItem("Midnight", strings.midnightName, strings.midnightDesc, PrayerTimeCalculator.formatTime(day.midnightMinutes, use24Hour, language), false)
    )

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldDeep)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.dailyPrayerTimetable,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = day.gregorianDateFormatted,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassLuminous
                )
            }

            rows.forEachIndexed { idx, row ->
                val isNext = nextPrayerKey != null && row.key == nextPrayerKey

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                isNext -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                row.isKeyFast -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (row.isKeyFast || isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (row.isKeyFast || isNext) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (isNext) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(
                                        text = strings.nextBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = row.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = row.time,
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (row.isKeyFast || isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (row.isKeyFast || isNext) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun AstroMetricColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatOffset(offsetHours: Double, isDst: Boolean): String {
    val sign = if (offsetHours >= 0) "+" else "-"
    val absVal = kotlin.math.abs(offsetHours)
    val h = absVal.toInt()
    val m = ((absVal - h) * 60).toInt()
    val base = if (m == 0) "UTC$sign$h" else String.format(Locale.US, "UTC%s%d:%02d", sign, h, m)
    return if (isDst) "$base DST" else base
}
