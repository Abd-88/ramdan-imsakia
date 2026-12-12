package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WorldCitiesRepository
import com.example.domain.astro.PrayerTimeCalculator
import com.example.domain.astro.RamadanCalendarEngine
import com.example.domain.astro.RamadanCountdownCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.HijriStandard
import com.example.domain.model.ImsakiyahSettings
import com.example.export.ImsakiyahExcelExporter
import java.io.ByteArrayInputStream
import java.util.TimeZone
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Imsakiyah`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Imsakiyah", appName)
    }

    @Test
    fun `ramadan schedule aligns hijri and gregorian dates across full month`() {
        val cairo = WorldCitiesRepository.findById("cairo")!!
        val settings = ImsakiyahSettings(
            city = cairo,
            hijriYear = 1448,
            hijriStandard = HijriStandard.UMM_AL_QURA,
            calculationMethod = CalculationMethod.EGYPTIAN,
            asrMethod = AsrMethod.SHAFI,
            imsakMinutesBeforeFajr = 10
        )

        val schedule = RamadanCalendarEngine.generateSchedule(settings)
        assertTrue(schedule.ramadanLengthDays in 29..30)
        assertEquals(schedule.ramadanLengthDays, schedule.days.size)
        assertEquals(1, schedule.days.first().ramadanDay)
        assertEquals(schedule.ramadanLengthDays, schedule.days.last().ramadanDay)
        assertTrue(schedule.days.all { it.imsakMinutes < it.fajrMinutes })
        assertTrue(schedule.days.all { it.fajrMinutes < it.sunriseMinutes })
        assertTrue(schedule.days.all { it.sunriseMinutes < it.dhuhrMinutes })
        assertTrue(schedule.days.all { it.dhuhrMinutes < it.asrMinutes })
        assertTrue(schedule.days.all { it.asrMinutes < it.maghribMinutes })
        assertTrue(schedule.days.all { it.maghribMinutes < it.ishaMinutes })
    }

    @Test
    fun `excel export produces valid well-formed ooxml xlsx workbook with print setup`() {
        val london = WorldCitiesRepository.findById("london")!!
        val settings = ImsakiyahSettings(
            city = london,
            hijriYear = 1447,
            calculationMethod = CalculationMethod.MWL,
            includeNotesSheet = true
        )
        val schedule = RamadanCalendarEngine.generateSchedule(settings)
        val bytes = ImsakiyahExcelExporter.exportToBytes(schedule)
        assertTrue("XLSX output should be non-empty", bytes.size > 4000)

        val entries = LinkedHashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes()
                entry = zis.nextEntry
            }
        }

        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("_rels/.rels"))
        assertTrue(entries.containsKey("xl/workbook.xml"))
        assertTrue(entries.containsKey("xl/styles.xml"))
        assertTrue(entries.containsKey("xl/sharedStrings.xml"))
        assertTrue(entries.containsKey("xl/worksheets/sheet1.xml"))
        assertTrue(entries.containsKey("xl/worksheets/sheet2.xml"))

        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val builder = factory.newDocumentBuilder()
        entries.filterKeys { it.endsWith(".xml") || it.endsWith(".rels") }.forEach { (path, data) ->
            val doc = builder.parse(ByteArrayInputStream(data))
            assertTrue("Expected root element in $path", doc.documentElement != null)
        }

        val sheet1Xml = entries.getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
        assertTrue(sheet1Xml.contains("""fitToWidth="1""""))
        assertTrue(sheet1Xml.contains("""fitToHeight="1""""))
        assertTrue(sheet1Xml.contains("""ySplit="5""""))
        assertTrue(sheet1Xml.contains("""orientation="landscape""""))
    }

    @Test
    fun `countdown calculator computes remaining time until imsak and iftar across phases`() {
        val makkah = WorldCitiesRepository.findById("makkah")!!
        val schedule = RamadanCalendarEngine.generateSchedule(
            ImsakiyahSettings(city = makkah, hijriYear = 1448)
        )
        val day1 = schedule.days.first()
        val day2 = schedule.days[1]
        val tz = TimeZone.getTimeZone(makkah.timeZoneId)

        // 1. 30 minutes before Imsak
        val imsakMillis = RamadanCountdownCalculator.toEpochMillis(day1, day1.imsakMinutes, tz)
        val preImsakNow = imsakMillis - 30 * 60_000L
        val preImsak = RamadanCountdownCalculator.compute(day1, makkah.timeZoneId, preImsakNow, day2)
        assertEquals(RamadanCountdownCalculator.EventPhase.UPCOMING_TODAY, preImsak.imsak.phase)
        assertEquals("00:30:00", preImsak.imsak.formattedCountdown)
        assertEquals(RamadanCountdownCalculator.EventPhase.UPCOMING_TODAY, preImsak.iftar.phase)
        assertFalse(preImsak.isFastingWindowActive)
        assertEquals("Imsak", preImsak.nextPrayerName)

        // 2. Midpoint between Fajr and Maghrib
        val fajrMillis = RamadanCountdownCalculator.toEpochMillis(day1, day1.fajrMinutes, tz)
        val iftarMillis = RamadanCountdownCalculator.toEpochMillis(day1, day1.maghribMinutes, tz)
        val midFastNow = (fajrMillis + iftarMillis) / 2L
        val midFast = RamadanCountdownCalculator.compute(day1, makkah.timeZoneId, midFastNow, day2)
        assertEquals(RamadanCountdownCalculator.EventPhase.PASSED, midFast.imsak.phase)
        assertEquals(RamadanCountdownCalculator.EventPhase.UPCOMING_TODAY, midFast.iftar.phase)
        assertTrue(midFast.isFastingWindowActive)
        assertTrue(midFast.fastingProgressFraction in 0.45f..0.55f)
        assertEquals(day1.ramadanDay, RamadanCountdownCalculator.findTodayRamadanDay(schedule, midFastNow))
    }

    @Test
    fun `arabic language localizes schedule, prayer formatting, and rtl excel export`() {
        val riyadh = WorldCitiesRepository.findById("riyadh")!!
        val settings = ImsakiyahSettings(
            city = riyadh,
            hijriYear = 1448,
            calculationMethod = CalculationMethod.UMM_AL_QURA,
            language = AppLanguage.ARABIC,
            use24HourFormat = false,
            includeNotesSheet = true
        )
        val schedule = RamadanCalendarEngine.generateSchedule(settings)
        val day1 = schedule.days.first()

        assertEquals("1 رمضان 1448 هـ", day1.hijriDateFormatted)
        assertTrue(PrayerTimeCalculator.formatTime(day1.fajrMinutes, use24Hour = false, language = AppLanguage.ARABIC).endsWith("ص"))
        assertTrue(PrayerTimeCalculator.formatTime(day1.maghribMinutes, use24Hour = false, language = AppLanguage.ARABIC).endsWith("م"))
        assertTrue(PrayerTimeCalculator.formatDuration(day1.fastingDurationMinutes, AppLanguage.ARABIC).contains("س"))

        val bytes = ImsakiyahExcelExporter.exportToBytes(schedule)
        val entries = LinkedHashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes()
                entry = zis.nextEntry
            }
        }

        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val builder = factory.newDocumentBuilder()
        entries.filterKeys { it.endsWith(".xml") || it.endsWith(".rels") }.forEach { (path, data) ->
            val doc = builder.parse(ByteArrayInputStream(data))
            assertTrue("Expected root element in $path", doc.documentElement != null)
        }

        val workbookXml = entries.getValue("xl/workbook.xml").toString(Charsets.UTF_8)
        val sheet1Xml = entries.getValue("xl/worksheets/sheet1.xml").toString(Charsets.UTF_8)
        val sharedStringsXml = entries.getValue("xl/sharedStrings.xml").toString(Charsets.UTF_8)

        assertTrue(workbookXml.contains("إمساكية رمضان"))
        assertTrue(workbookXml.contains("ملاحظات فلكية"))
        assertTrue(sheet1Xml.contains("""rightToLeft="1""""))
        assertTrue(sharedStringsXml.contains("الفجر"))
        assertTrue(sharedStringsXml.contains("المغرب"))
    }
}
