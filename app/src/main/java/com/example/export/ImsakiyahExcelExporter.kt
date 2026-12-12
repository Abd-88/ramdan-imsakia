package com.example.export

import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.ImsakiyahSchedule
import com.example.ui.i18n.stringsForLanguage
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Generates a standards-compliant, print-ready OOXML (.xlsx) Ramadan Imsakiyah workbook
 * with styled headers, merged title/metadata banners, frozen table headers, Friday & Last-10-Nights
 * highlights, A4/Letter fit-to-1-page print setup, and an optional Astronomical Notes worksheet.
 */
object ImsakiyahExcelExporter {

    fun suggestedFileName(schedule: ImsakiyahSchedule): String {
        val safeCity = schedule.city.name
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "city" }
        return "ramadan_${schedule.settings.hijriYear}_${safeCity}_imsakiyah.xlsx"
    }

    fun exportToBytes(schedule: ImsakiyahSchedule): ByteArray {
        val baos = ByteArrayOutputStream(32_768)
        exportToStream(schedule, baos)
        return baos.toByteArray()
    }

    fun exportToStream(schedule: ImsakiyahSchedule, outputStream: OutputStream) {
        val sst = SharedStringTable()
        val includeNotes = schedule.settings.includeNotesSheet
        val sheet1Result = buildScheduleSheetXml(schedule, sst)
        val sheet2Xml = if (includeNotes) buildNotesSheetXml(schedule, sst) else null

        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", buildContentTypesXml(includeNotes))
            writeZipEntry(zip, "_rels/.rels", buildRootRelsXml())
            writeZipEntry(zip, "docProps/core.xml", buildCorePropsXml(schedule))
            writeZipEntry(zip, "docProps/app.xml", buildAppPropsXml(schedule, includeNotes))
            writeZipEntry(zip, "xl/workbook.xml", buildWorkbookXml(schedule, includeNotes, sheet1Result.lastRow))
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml(includeNotes))
            writeZipEntry(zip, "xl/styles.xml", buildStylesXml())
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", sheet1Result.xml)
            if (sheet2Xml != null) {
                writeZipEntry(zip, "xl/worksheets/sheet2.xml", sheet2Xml)
            }
            writeZipEntry(zip, "xl/sharedStrings.xml", sst.toXml())
        }
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private data class SheetBuildResult(val xml: String, val lastRow: Int)

    private class SharedStringTable {
        private val indexMap = LinkedHashMap<String, Int>()
        private val strings = ArrayList<String>()
        private var totalCount = 0

        fun intern(value: String): Int {
            totalCount++
            return indexMap.getOrPut(value) {
                val idx = strings.size
                strings.add(value)
                idx
            }
        }

        fun toXml(): String = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" count="$totalCount" uniqueCount="${strings.size}">""")
            for (s in strings) {
                append("<si><t xml:space=\"preserve\">${escapeXml(s)}</t></si>")
            }
            append("</sst>")
        }
    }

    private fun buildScheduleSheetXml(schedule: ImsakiyahSchedule, sst: SharedStringTable): SheetBuildResult {
        val settings = schedule.settings
        val city = schedule.city
        val lang = settings.language
        val isArabic = lang == AppLanguage.ARABIC
        val strings = stringsForLanguage(lang)
        val use24 = settings.use24HourFormat
        val colCount = 12 // A..L

        val rowsXml = StringBuilder()
        val merges = mutableListOf<String>()

        // Row 1: Title Banner (A1:L1)
        val titleText = if (isArabic) {
            "إمساكية شهر رمضان ${settings.hijriYear} هـ — ${city.displayTitle}"
        } else {
            "RAMADAN ${settings.hijriYear} AH IMSAKIYAH — ${city.displayTitle.uppercase(Locale.US)}"
        }
        rowsXml.append(buildMergedBannerRow(1, colCount, titleText, styleId = 1, heightPt = 34.0, sst = sst))
        merges.add("A1:L1")

        // Row 2: Astronomical & Location Metadata (A2:L2)
        val metaText = if (isArabic) {
            buildString {
                append("الإحداثيات: ${city.formattedCoordinates}")
                append("  |  الارتفاع: ${city.elevationMeters.toInt()} م")
                append("  |  المنطقة: ${city.timeZoneId}")
                append("  |  الطريقة: ${strings.methodShort(settings.calculationMethod)}")
                append("  |  العصر: ${strings.asrNameFn(settings.asrMethod)}")
                append("  |  الإمساك: -${settings.imsakMinutesBeforeFajr} د")
                append("  |  التقويم: ${strings.hijriStdShort(settings.hijriStandard)}")
                if (settings.hijriOffsetDays != 0) {
                    val sign = if (settings.hijriOffsetDays > 0) "+" else ""
                    append(" ($sign${settings.hijriOffsetDays}ي)")
                }
            }
        } else {
            buildString {
                append("Coordinates: ${city.formattedCoordinates}")
                append("  |  Elev: ${city.elevationMeters.toInt()} m")
                append("  |  TZ: ${city.timeZoneId}")
                append("  |  Method: ${settings.calculationMethod.shortName}")
                append("  |  Asr: ${settings.asrMethod.displayName}")
                append("  |  Imsak: -${settings.imsakMinutesBeforeFajr} min")
                append("  |  Hijri: ${settings.hijriStandard.shortName}")
                if (settings.hijriOffsetDays != 0) {
                    val sign = if (settings.hijriOffsetDays > 0) "+" else ""
                    append(" ($sign${settings.hijriOffsetDays}d)")
                }
            }
        }
        rowsXml.append(buildMergedBannerRow(2, colCount, metaText, styleId = 2, heightPt = 24.0, sst = sst))
        merges.add("A2:L2")

        // Row 3: Summary Strip (A3:L3)
        val minFast = PrayerTimeCalculator.formatDuration(schedule.minFastingMinutes, lang)
        val maxFast = PrayerTimeCalculator.formatDuration(schedule.maxFastingMinutes, lang)
        val summaryText = if (isArabic) {
            buildString {
                append("الفترة: ${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} يوماً)")
                append("   •   ساعات الصيام: $minFast – $maxFast")
                append("   •   عيد الفطر المتوقع: ${schedule.eidAlFitrDateFormatted}")
                if (schedule.hasDstTransition) {
                    append("   •   تم تطبيق التوقيت الصيفي تلقائياً")
                }
            }
        } else {
            buildString {
                append("Ramadan Span: ${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} Days)")
                append("   •   Fasting Window: $minFast – $maxFast")
                append("   •   Projected Eid al-Fitr: ${schedule.eidAlFitrDateFormatted}")
                if (schedule.hasDstTransition) {
                    append("   •   DST transition automatically applied")
                }
            }
        }
        rowsXml.append(buildMergedBannerRow(3, colCount, summaryText, styleId = 3, heightPt = 22.0, sst = sst))
        merges.add("A3:L3")

        // Row 4: Spacer row
        rowsXml.append("""<row r="4" ht="8" customHeight="1"/>""")

        // Row 5: Column Headers
        val headers = listOf(
            strings.colDay,
            strings.colWeekday,
            strings.colHijri,
            strings.colGregorian,
            strings.colImsak,
            strings.colFajr,
            strings.colSunrise,
            strings.colDhuhr,
            strings.colAsr,
            strings.colMaghrib,
            strings.colIsha,
            strings.colFast
        )
        rowsXml.append("""<row r="5" ht="26" customHeight="1">""")
        headers.forEachIndexed { idx, h ->
            val ref = "${colLetter(idx)}5"
            val sIdx = sst.intern(h)
            rowsXml.append("""<c r="$ref" t="s" s="4"><v>$sIdx</v></c>""")
        }
        rowsXml.append("</row>")

        // Rows 6..(5 + days.size): Daily rows
        var currentRow = 6
        schedule.days.forEachIndexed { index, day ->
            val isZebra = index % 2 == 1
            val highlightFriday = settings.highlightSpecialNights && day.isFriday
            val highlightLastTen = settings.highlightSpecialNights && day.isOddLastTenNight

            val normalStyle = when {
                highlightFriday -> 9
                highlightLastTen -> 10
                isZebra -> 6
                else -> 5
            }
            val keyPrayerStyle = when {
                highlightFriday -> 16
                highlightLastTen -> 11
                isZebra -> 8
                else -> 7
            }

            val dayLabel = buildString {
                append(day.weekdayShort)
                if (day.isOddLastTenNight) append(" ★")
            }

            val hijriCell = if (isArabic) {
                "${day.ramadanDay} رمضان ${day.hijriYear}"
            } else {
                "${day.ramadanDay} Ramadan ${day.hijriYear}"
            }

            rowsXml.append("""<row r="$currentRow" ht="20" customHeight="1">""")
            // A: Day (numeric)
            rowsXml.append("""<c r="A$currentRow" t="n" s="$keyPrayerStyle"><v>${day.ramadanDay}</v></c>""")
            // B: Weekday
            rowsXml.append(stringCell("B$currentRow", dayLabel, normalStyle, sst))
            // C: Hijri Date
            rowsXml.append(stringCell("C$currentRow", hijriCell, normalStyle, sst))
            // D: Gregorian Date
            rowsXml.append(stringCell("D$currentRow", day.gregorianDateFormatted, normalStyle, sst))
            // E: Imsak (key)
            rowsXml.append(stringCell("E$currentRow", PrayerTimeCalculator.formatTime(day.imsakMinutes, use24, lang), keyPrayerStyle, sst))
            // F: Fajr (key)
            rowsXml.append(stringCell("F$currentRow", PrayerTimeCalculator.formatTime(day.fajrMinutes, use24, lang), keyPrayerStyle, sst))
            // G: Sunrise
            rowsXml.append(stringCell("G$currentRow", PrayerTimeCalculator.formatTime(day.sunriseMinutes, use24, lang), normalStyle, sst))
            // H: Dhuhr
            rowsXml.append(stringCell("H$currentRow", PrayerTimeCalculator.formatTime(day.dhuhrMinutes, use24, lang), normalStyle, sst))
            // I: Asr
            rowsXml.append(stringCell("I$currentRow", PrayerTimeCalculator.formatTime(day.asrMinutes, use24, lang), normalStyle, sst))
            // J: Maghrib (key)
            rowsXml.append(stringCell("J$currentRow", PrayerTimeCalculator.formatTime(day.maghribMinutes, use24, lang), keyPrayerStyle, sst))
            // K: Isha
            rowsXml.append(stringCell("K$currentRow", PrayerTimeCalculator.formatTime(day.ishaMinutes, use24, lang), normalStyle, sst))
            // L: Fasting duration
            rowsXml.append(stringCell("L$currentRow", PrayerTimeCalculator.formatDuration(day.fastingDurationMinutes, lang), normalStyle, sst))
            rowsXml.append("</row>")
            currentRow++
        }

        // Footer Note row
        val footerRow = currentRow + 1
        val footerNote = if (isArabic) {
            "ملاحظة: الصفوف المظللة تميز أيام الجمعة والليالي الوترية من العشر الأواخر (★). " +
                "تُحسب مدة الصيام من الفجر إلى المغرب، ويوفر الإمساك هامش احتياط قدره ${settings.imsakMinutesBeforeFajr} دقيقة قبل الفجر. " +
                "يعتمد إعلان بداية ونهاية رمضان رسمياً على ثبوت رؤية الهلال."
        } else {
            "Note: Highlighted rows mark Fridays (Jumu'ah) and odd nights of the last 10 nights (★). " +
                "Fasting duration is measured from Fajr to Maghrib; Imsak provides a ${settings.imsakMinutesBeforeFajr}-minute precautionary margin before Fajr. " +
                "Official start/end of Ramadan depends on local moon-sighting confirmation."
        }
        rowsXml.append("""<row r="$currentRow" ht="6" customHeight="1"/>""")
        rowsXml.append(buildMergedBannerRow(footerRow, colCount, footerNote, styleId = 12, heightPt = 28.0, sst = sst))
        merges.add("A$footerRow:L$footerRow")

        val colWidths = listOf(6.0, 11.5, 19.0, 17.0, 11.0, 11.0, 11.0, 11.0, 11.0, 11.0, 11.0, 12.0)
        val colsXml = buildString {
            append("<cols>")
            colWidths.forEachIndexed { i, w ->
                val colNum = i + 1
                append("""<col min="$colNum" max="$colNum" width="$w" customWidth="1"/>""")
            }
            append("</cols>")
        }

        val orientation = if (settings.excelLandscape) "landscape" else "portrait"
        val paperSize = settings.excelPaperSize.ooxmlPaperSizeCode
        val rtlAttr = if (isArabic) """ rightToLeft="1"""" else ""
        val headerTitle = if (isArabic) "${city.displayTitle} — رمضان ${settings.hijriYear} هـ" else "${city.displayTitle} — Ramadan ${settings.hijriYear} AH"
        val footerMethod = strings.methodShort(settings.calculationMethod)
        val footerApp = if (isArabic) "إمساكية ($footerMethod)" else "Imsakiyah ($footerMethod)"

        val xml = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
            append("""<sheetPr><pageSetUpPr fitToPage="1"/></sheetPr>""")
            append("""<dimension ref="A1:L$footerRow"/>""")
            append("""<sheetViews><sheetView tabSelected="1" workbookViewId="0"$rtlAttr><pane ySplit="5" topLeftCell="A6" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>""")
            append("""<sheetFormatPr defaultRowHeight="20"/>""")
            append(colsXml)
            append("<sheetData>")
            append(rowsXml)
            append("</sheetData>")
            append("""<mergeCells count="${merges.size}">""")
            for (m in merges) {
                append("""<mergeCell ref="$m"/>""")
            }
            append("</mergeCells>")
            append("""<printOptions horizontalCentered="1" verticalCentered="0" gridLines="0"/>""")
            append("""<pageMargins left="0.35" right="0.35" top="0.45" bottom="0.45" header="0.2" footer="0.2"/>""")
            append("""<pageSetup paperSize="$paperSize" orientation="$orientation" fitToWidth="1" fitToHeight="1"/>""")
            append("""<headerFooter><oddHeader>&amp;C&amp;B${escapeXml(headerTitle)}</oddHeader><oddFooter>&amp;L${escapeXml(footerApp)}&amp;RPage &amp;P of &amp;N</oddFooter></headerFooter>""")
            append("</worksheet>")
        }

        return SheetBuildResult(xml = xml, lastRow = footerRow)
    }

    private fun buildNotesSheetXml(schedule: ImsakiyahSchedule, sst: SharedStringTable): String {
        val settings = schedule.settings
        val city = schedule.city
        val lang = settings.language
        val isArabic = lang == AppLanguage.ARABIC
        val strings = stringsForLanguage(lang)
        val firstDay = schedule.days.first()
        val lastDay = schedule.days.last()

        val rowsXml = StringBuilder()
        val merges = mutableListOf<String>()

        val notesTitle = if (isArabic) {
            "المعايير الفلكية والتقويمية — ${city.displayTitle}"
        } else {
            "ASTRONOMICAL & CALENDAR PARAMETERS — ${city.displayTitle.uppercase(Locale.US)}"
        }
        rowsXml.append(buildMergedBannerRow(1, 5, notesTitle, styleId = 1, heightPt = 30.0, sst = sst))
        merges.add("A1:E1")

        val pairs = if (isArabic) {
            listOf(
                "المدينة والدولة" to city.displayTitle,
                "الإحداثيات" to city.formattedCoordinates,
                "الارتفاع عن سطح البحر" to "${city.elevationMeters.toInt()} متراً",
                "المنطقة الزمنية (IANA)" to city.timeZoneId,
                "التوقيت الصيفي خلال رمضان" to if (schedule.hasDstTransition) "نعم (يُطبّق تلقائياً حسب اليوم)" else "لا",
                "السنة والمعيار الهجري" to "${settings.hijriYear} هـ — ${strings.hijriStdName(settings.hijriStandard)}",
                "تعديل رؤية الهلال" to "${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays} يوم",
                "الفترة الميلادية" to "${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} يوماً)",
                "عيد الفطر المتوقع (1 شوال)" to schedule.eidAlFitrDateFormatted,
                "طريقة الحساب الفلكي" to strings.methodName(settings.calculationMethod),
                "زوايا الفجر والعشاء" to buildString {
                    append("الفجر ${settings.calculationMethod.fajrAngle}°")
                    if (settings.calculationMethod.ramadanIshaMinutesAfterMaghrib != null) {
                        append(" • العشاء ${settings.calculationMethod.ramadanIshaMinutesAfterMaghrib} دقيقة بعد المغرب في رمضان")
                    } else if (settings.calculationMethod.ishaAngle != null) {
                        append(" • العشاء ${settings.calculationMethod.ishaAngle}°")
                    }
                },
                "مذهب العصر" to strings.asrNameFn(settings.asrMethod),
                "هامش الإمساك" to "${settings.imsakMinutesBeforeFajr} دقيقة قبل الفجر",
                "قاعدة خطوط العرض العليا" to strings.highLatName(settings.highLatitudeRule),
                "ميل الشمس (اليوم 1 ← الأخير)" to String.format(
                    Locale.US,
                    "%.2f° ← %.2f°",
                    firstDay.solarDeclinationDeg,
                    lastDay.solarDeclinationDeg
                ),
                "نطاق ساعات الصيام" to "${PrayerTimeCalculator.formatDuration(schedule.minFastingMinutes, lang)} إلى ${PrayerTimeCalculator.formatDuration(schedule.maxFastingMinutes, lang)}"
            )
        } else {
            listOf(
                "City & Country" to city.displayTitle,
                "Coordinates" to city.formattedCoordinates,
                "Elevation" to "${city.elevationMeters.toInt()} meters above sea level",
                "IANA Time Zone" to city.timeZoneId,
                "DST Transition During Ramadan" to if (schedule.hasDstTransition) "Yes (per-day offset applied automatically)" else "No",
                "Hijri Year & Standard" to "${settings.hijriYear} AH — ${settings.hijriStandard.displayName}",
                "Moon Sighting Adjustment" to "${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays} day(s)",
                "Gregorian Date Span" to "${schedule.dateRangeFormatted} (${schedule.ramadanLengthDays} days)",
                "Projected Eid al-Fitr (1 Shawwal)" to schedule.eidAlFitrDateFormatted,
                "Prayer Calculation Method" to settings.calculationMethod.displayName,
                "Fajr / Isha Angles" to buildString {
                    append("Fajr ${settings.calculationMethod.fajrAngle}°")
                    if (settings.calculationMethod.ramadanIshaMinutesAfterMaghrib != null) {
                        append(" • Isha ${settings.calculationMethod.ramadanIshaMinutesAfterMaghrib} min after Maghrib (Ramadan)")
                    } else if (settings.calculationMethod.ishaAngle != null) {
                        append(" • Isha ${settings.calculationMethod.ishaAngle}°")
                    }
                },
                "Asr Juristic Shadow Factor" to settings.asrMethod.displayName,
                "Imsak Precautionary Margin" to "${settings.imsakMinutesBeforeFajr} minutes before Fajr",
                "High-Latitude Adjustment" to settings.highLatitudeRule.displayName,
                "Solar Declination (Day 1 → Last)" to String.format(
                    Locale.US,
                    "%.2f° → %.2f°",
                    firstDay.solarDeclinationDeg,
                    lastDay.solarDeclinationDeg
                ),
                "Fasting Duration Range" to "${PrayerTimeCalculator.formatDuration(schedule.minFastingMinutes)} to ${PrayerTimeCalculator.formatDuration(schedule.maxFastingMinutes)}"
            )
        }

        var r = 3
        rowsXml.append("""<row r="2" ht="8" customHeight="1"/>""")
        pairs.forEach { (label, value) ->
            rowsXml.append("""<row r="$r" ht="22" customHeight="1">""")
            rowsXml.append(stringCell("A$r", label, 14, sst))
            rowsXml.append(stringCell("B$r", "", 14, sst))
            rowsXml.append(stringCell("C$r", value, 15, sst))
            rowsXml.append(stringCell("D$r", "", 15, sst))
            rowsXml.append(stringCell("E$r", "", 15, sst))
            rowsXml.append("</row>")
            merges.add("A$r:B$r")
            merges.add("C$r:E$r")
            r++
        }

        // Daily Solar & Night Metadata table header
        r += 1
        rowsXml.append("""<row r="${r - 1}" ht="10" customHeight="1"/>""")
        val subHeaders = if (isArabic) {
            listOf("يوم رمضان", "التاريخ الميلادي", "فارق UTC", "ميل الشمس", "النهار / منتصف الليل")
        } else {
            listOf("Ramadan Day", "Gregorian Date", "UTC Offset", "Solar Declination", "Daylight / Midnight")
        }
        rowsXml.append("""<row r="$r" ht="24" customHeight="1">""")
        subHeaders.forEachIndexed { idx, h ->
            val sIdx = sst.intern(h)
            rowsXml.append("""<c r="${colLetter(idx)}$r" t="s" s="4"><v>$sIdx</v></c>""")
        }
        rowsXml.append("</row>")
        r++

        schedule.days.forEachIndexed { index, day ->
            val style = if (index % 2 == 1) 6 else 5
            val offsetSign = if (day.utcOffsetHours >= 0) "+" else "-"
            val absOff = kotlin.math.abs(day.utcOffsetHours)
            val offH = absOff.toInt()
            val offM = ((absOff - offH) * 60).toInt()
            val offsetText = if (offM == 0) "UTC$offsetSign$offH" else String.format(Locale.US, "UTC%s%d:%02d", offsetSign, offH, offM)
            val declText = String.format(Locale.US, "%+.2f°", day.solarDeclinationDeg)
            val dayNightText = "${PrayerTimeCalculator.formatDuration(day.daylightDurationMinutes, lang)} / ${PrayerTimeCalculator.formatTime(day.midnightMinutes, settings.use24HourFormat, lang)}"

            rowsXml.append("""<row r="$r" ht="19" customHeight="1">""")
            rowsXml.append("""<c r="A$r" t="n" s="$style"><v>${day.ramadanDay}</v></c>""")
            rowsXml.append(stringCell("B$r", day.gregorianDateFormatted, style, sst))
            rowsXml.append(stringCell("C$r", if (day.isDst) "$offsetText (DST)" else offsetText, style, sst))
            rowsXml.append(stringCell("D$r", declText, style, sst))
            rowsXml.append(stringCell("E$r", dayNightText, style, sst))
            rowsXml.append("</row>")
            r++
        }

        val lastRow = r - 1
        val colWidths = listOf(16.0, 18.0, 16.0, 18.0, 24.0)
        val colsXml = buildString {
            append("<cols>")
            colWidths.forEachIndexed { idx, w ->
                append("""<col min="${idx + 1}" max="${idx + 1}" width="$w" customWidth="1"/>""")
            }
            append("</cols>")
        }

        val orientation = if (settings.excelLandscape) "landscape" else "portrait"
        val paperSize = settings.excelPaperSize.ooxmlPaperSizeCode
        val rtlAttr = if (isArabic) """ rightToLeft="1"""" else ""

        return buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
            append("""<sheetPr><pageSetUpPr fitToPage="1"/></sheetPr>""")
            append("""<dimension ref="A1:E$lastRow"/>""")
            append("""<sheetViews><sheetView workbookViewId="0"$rtlAttr/></sheetViews>""")
            append("""<sheetFormatPr defaultRowHeight="20"/>""")
            append(colsXml)
            append("<sheetData>")
            append(rowsXml)
            append("</sheetData>")
            append("""<mergeCells count="${merges.size}">""")
            merges.forEach { append("""<mergeCell ref="$it"/>""") }
            append("</mergeCells>")
            append("""<printOptions horizontalCentered="1"/>""")
            append("""<pageMargins left="0.4" right="0.4" top="0.5" bottom="0.5" header="0.25" footer="0.25"/>""")
            append("""<pageSetup paperSize="$paperSize" orientation="$orientation" fitToWidth="1" fitToHeight="1"/>""")
            append("</worksheet>")
        }
    }

    private fun buildMergedBannerRow(
        rowNum: Int,
        colCount: Int,
        text: String,
        styleId: Int,
        heightPt: Double,
        sst: SharedStringTable
    ): String = buildString {
        append("""<row r="$rowNum" ht="$heightPt" customHeight="1">""")
        val sIdx = sst.intern(text)
        append("""<c r="A$rowNum" t="s" s="$styleId"><v>$sIdx</v></c>""")
        for (c in 1 until colCount) {
            append("""<c r="${colLetter(c)}$rowNum" s="$styleId"/>""")
        }
        append("</row>")
    }

    private fun stringCell(ref: String, value: String, styleId: Int, sst: SharedStringTable): String {
        val sIdx = sst.intern(value)
        return """<c r="$ref" t="s" s="$styleId"><v>$sIdx</v></c>"""
    }

    private fun colLetter(zeroBasedIndex: Int): String {
        return ('A' + zeroBasedIndex).toString()
    }

    private fun buildContentTypesXml(includeNotes: Boolean): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
        append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
        append("""<Override PartName="/xl/sharedStrings.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"/>""")
        append("""<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
        if (includeNotes) {
            append("""<Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
        }
        append("""<Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>""")
        append("""<Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>""")
        append("</Types>")
    }

    private fun buildRootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>"""

    private fun buildCorePropsXml(schedule: ImsakiyahSchedule): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties" xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:dcterms="http://purl.org/dc/terms/" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>${escapeXml("Ramadan ${schedule.settings.hijriYear} AH Imsakiyah - ${schedule.city.displayTitle}")}</dc:title>
  <dc:creator>Imsakiyah Android App</dc:creator>
  <dc:description>${escapeXml("Astronomical Ramadan prayer and fasting schedule for ${schedule.city.displayTitle}")}</dc:description>
</cp:coreProperties>"""

    private fun buildAppPropsXml(schedule: ImsakiyahSchedule, includeNotes: Boolean): String {
        val isArabic = schedule.settings.language == AppLanguage.ARABIC
        val s1 = if (isArabic) "إمساكية رمضان" else "Ramadan Imsakiyah"
        val s2 = if (isArabic) "ملاحظات فلكية" else "Astronomical Notes"
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties" xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>Imsakiyah</Application>
  <TitlesOfParts><vt:vector size="${if (includeNotes) 2 else 1}" baseType="lpstr"><vt:lpstr>$s1</vt:lpstr>${if (includeNotes) "<vt:lpstr>$s2</vt:lpstr>" else ""}</vt:vector></TitlesOfParts>
</Properties>"""
    }

    private fun buildWorkbookXml(
        schedule: ImsakiyahSchedule,
        includeNotes: Boolean,
        sheet1LastRow: Int
    ): String = buildString {
        val isArabic = schedule.settings.language == AppLanguage.ARABIC
        val s1 = if (isArabic) "إمساكية رمضان" else "Ramadan Imsakiyah"
        val s2 = if (isArabic) "ملاحظات فلكية" else "Astronomical Notes"
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
        append("<sheets>")
        append("""<sheet name="$s1" sheetId="1" r:id="rId1"/>""")
        if (includeNotes) {
            append("""<sheet name="$s2" sheetId="2" r:id="rId2"/>""")
        }
        append("</sheets>")
        append("<definedNames>")
        append("""<definedName name="_xlnm.Print_Titles" localSheetId="0">'$s1'!${'$'}1:${'$'}5</definedName>""")
        append("""<definedName name="_xlnm.Print_Area" localSheetId="0">'$s1'!${'$'}A${'$'}1:${'$'}L${'$'}$sheet1LastRow</definedName>""")
        append("</definedNames>")
        append("</workbook>")
    }

    private fun buildWorkbookRelsXml(includeNotes: Boolean): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        append("""<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>""")
        if (includeNotes) {
            append("""<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>""")
            append("""<Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
            append("""<Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/>""")
        } else {
            append("""<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
            append("""<Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/>""")
        }
        append("</Relationships>")
    }

    private fun buildStylesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="8">
    <font><sz val="10"/><color rgb="FF1F2933"/><name val="Calibri"/></font>
    <font><b/><sz val="15"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><sz val="9"/><color rgb="FF0D3B36"/><name val="Calibri"/></font>
    <font><b/><sz val="9"/><color rgb="FF7C5A10"/><name val="Calibri"/></font>
    <font><b/><sz val="10"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><b/><sz val="10"/><color rgb="FF0D3B36"/><name val="Calibri"/></font>
    <font><sz val="10"/><color rgb="FF5C4108"/><name val="Calibri"/></font>
    <font><i/><sz val="9"/><color rgb="FF4B5563"/><name val="Calibri"/></font>
  </fonts>
  <fills count="9">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0D3B36"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFEAF2EF"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFAF3DE"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFF6F9F8"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE6F4EE"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFFF7E0"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFD7EFE5"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFD4DCE0"/></left>
      <right style="thin"><color rgb="FFD4DCE0"/></right>
      <top style="thin"><color rgb="FFD4DCE0"/></top>
      <bottom style="thin"><color rgb="FFD4DCE0"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="17">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="2" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="3" fillId="4" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="4" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="5" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="5" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="5" fillId="6" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="6" fillId="7" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="5" fillId="7" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="7" fillId="0" borderId="0" xfId="0" applyFont="1" applyAlignment="1"><alignment horizontal="left" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="4" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center"/></xf>
    <xf numFmtId="0" fontId="5" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="left" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="5" fillId="8" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
  </cellXfs>
  <cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>
</styleSheet>"""

    private fun escapeXml(input: String): String = buildString(input.length + 8) {
        for (ch in input) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> append(ch)
            }
        }
    }
}
