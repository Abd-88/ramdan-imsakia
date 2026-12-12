package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethod
import com.example.domain.model.CalculationMethod
import com.example.domain.model.ExcelPaperSize
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.HijriStandard

data class AppStrings(
    val language: AppLanguage,
    // Navigation & App Bar
    val navSchedule: String,
    val navDayView: String,
    val navExcel: String,
    val navSettings: String,
    val titleSchedulePrefix: String,
    val titleDayPrefix: String,
    val titleExcelExport: String,
    val titleSettings: String,
    val languageLabel: String,
    val languageSubtitle: String,
    val englishOption: String,
    val arabicOption: String,

    // Schedule Screen
    val ramadanImsakiyahTitle: String,
    val daysSuffix: String,
    val saveXlsx: String,
    val sharePrint: String,
    val sheetView: String,
    val filterAll: String,
    val filterFridays: String,
    val filterLastTen: String,
    val colDay: String,
    val colWeekday: String,
    val colHijri: String,
    val colGregorian: String,
    val colImsak: String,
    val colFajr: String,
    val colSunrise: String,
    val colDhuhr: String,
    val colAsr: String,
    val colMaghrib: String,
    val colIsha: String,
    val colFast: String,
    val scheduleHint: String,
    val moonSightingNote: String,
    val fastLabel: String,
    val imsakUpper: String,
    val fajrUpper: String,
    val maghribUpper: String,
    val ishaUpper: String,
    val iftarUpper: String,

    // Day Detail Screen
    val todayLabel: String,
    val jumuahBadge: String,
    val oddNightBadge: String,
    val jumuahOddBadge: String,
    val dayOfFormat: (Int, Int) -> String,
    val startOfFastSubtitle: (String) -> String,
    val breakFastSubtitle: String,
    val remainingUntilImsak: String,
    val remainingUntilIftar: String,
    val imsakPassed: String,
    val iftarPassed: String,
    val fastingWindowPrefix: String,
    val elapsedSuffix: String,
    val completedLabel: String,
    val nextMilestonePrefix: String,
    val nextBadge: String,
    val dailyPrayerTimetable: String,
    val astroCalendarSummary: String,
    val fastingMetric: String,
    val daylightMetric: String,
    val solarDeclMetric: String,
    val utcOffsetMetric: String,
    val imsakName: String,
    val imsakDesc: String,
    val fajrName: String,
    val fajrDesc: String,
    val sunriseName: String,
    val sunriseDesc: String,
    val dhuhrName: String,
    val dhuhrDesc: String,
    val asrName: String,
    val asrDesc: String,
    val maghribIftarName: String,
    val maghribDesc: String,
    val ishaName: String,
    val ishaDesc: String,
    val midnightName: String,
    val midnightDesc: String,

    // Excel Export Screen
    val printableExcelTitle: String,
    val landscapeTag: String,
    val portraitTag: String,
    val fitOnePageTag: String,
    val twoSheetsTag: String,
    val oneSheetTag: String,
    val shareOpen: String,
    val workbookPrintPreview: String,
    val workbookPreviewSubtitle: String,
    val previewEllipsis: (Int) -> String,
    val printWorksheetLayout: String,
    val paperSizeLabel: String,
    val pageOrientationLabel: String,
    val landscapeRecommended: String,
    val portraitLabel: String,
    val switch24hTitle: String,
    val switch24hSubtitle: String,
    val switchHighlightTitle: String,
    val switchHighlightSubtitle: String,
    val switchNotesTitle: String,
    val switchNotesSubtitle: String,

    // Settings Screen
    val cityLocationTitle: String,
    val cityLocationSubtitle: String,
    val elevMetersFormat: (Int) -> String,
    val timezoneLabel: String,
    val dstAutoApplied: String,
    val gpsButton: String,
    val locatingButton: String,
    val citiesButton: String,
    val coordsButton: String,
    val hijriGregCalendarTitle: String,
    val hijriGregCalendarSubtitle: String,
    val ramadanHijriYear: String,
    val hijriStandardLabel: String,
    val moonSightingOffsetLabel: String,
    val exactZeroDay: String,
    val dayOffsetFormat: (Int) -> String,
    val astroParamsTitle: String,
    val astroParamsSubtitle: String,
    val calculationConventionLabel: String,
    val asrMethodLabel: String,
    val imsakMarginLabel: String,
    val minutesShort: String,
    val highLatitudeRuleLabel: String,

    // City Picker & Custom Dialog
    val selectCityTitle: String,
    val selectCitySubtitle: String,
    val useGpsButton: String,
    val customButton: String,
    val searchCitiesPlaceholder: String,
    val noMatchingCities: String,
    val noMatchingCitiesHint: String,
    val regionAll: String,
    val regionMiddleEast: String,
    val regionAfrica: String,
    val regionAsia: String,
    val regionEurope: String,
    val regionAmericas: String,
    val regionOceania: String,
    val customCoordsTitle: String,
    val cityNameLabel: String,
    val countryOptionalLabel: String,
    val latitudeLabel: String,
    val longitudeLabel: String,
    val elevationLabel: String,
    val ianaTimezoneLabel: String,
    val applyLocation: String,
    val cancel: String,
    val errLatRange: String,
    val errLonRange: String,
    val errUnknownTz: String,

    // Dynamic Enums
    val methodName: (CalculationMethod) -> String,
    val methodShort: (CalculationMethod) -> String,
    val methodDesc: (CalculationMethod) -> String,
    val asrNameFn: (AsrMethod) -> String,
    val highLatName: (HighLatitudeRule) -> String,
    val highLatDesc: (HighLatitudeRule) -> String,
    val hijriStdName: (HijriStandard) -> String,
    val hijriStdShort: (HijriStandard) -> String,
    val paperSizeName: (ExcelPaperSize) -> String,
    val regionName: (String) -> String,
    val prayerLabelByKey: (String) -> String
)

val EnglishStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    navSchedule = "Schedule",
    navDayView = "Day View",
    navExcel = "Excel",
    navSettings = "Location",
    titleSchedulePrefix = "Imsakiyah",
    titleDayPrefix = "Day",
    titleExcelExport = "Printable Excel Export",
    titleSettings = "Location & Calculations",
    languageLabel = "App Language",
    languageSubtitle = "Switch interface, calendar dates, and Excel export language",
    englishOption = "English",
    arabicOption = "العربية (Arabic)",

    ramadanImsakiyahTitle = "Ramadan Imsakiyah",
    daysSuffix = "Days",
    saveXlsx = "Save .xlsx",
    sharePrint = "Share / Print",
    sheetView = "Sheet View",
    filterAll = "All",
    filterFridays = "Fridays",
    filterLastTen = "Last 10 Nights",
    colDay = "Day",
    colWeekday = "Weekday",
    colHijri = "Hijri",
    colGregorian = "Gregorian",
    colImsak = "Imsak",
    colFajr = "Fajr",
    colSunrise = "Sunrise",
    colDhuhr = "Dhuhr",
    colAsr = "Asr",
    colMaghrib = "Maghrib",
    colIsha = "Isha",
    colFast = "Fast",
    scheduleHint = "Tap any day for live Imsak & Iftar countdowns and prayer details • Swipe table horizontally",
    moonSightingNote = "Dates follow the selected Hijri standard and offset; local moon-sighting declarations may vary by ±1 day.",
    fastLabel = "Fast",
    imsakUpper = "IMSAK",
    fajrUpper = "FAJR",
    maghribUpper = "MAGHRIB",
    ishaUpper = "ISHA",
    iftarUpper = "IFTAR",

    todayLabel = "Today",
    jumuahBadge = "Jumu'ah",
    oddNightBadge = "Odd Night ★",
    jumuahOddBadge = "Jumu'ah ★",
    dayOfFormat = { d, total -> "Day $d of $total" },
    startOfFastSubtitle = { fajr -> "Start of fast • Fajr $fajr" },
    breakFastSubtitle = "Maghrib • Break fast",
    remainingUntilImsak = "Remaining until Imsak",
    remainingUntilIftar = "Remaining until Iftar",
    imsakPassed = "Imsak has passed",
    iftarPassed = "Iftar has passed",
    fastingWindowPrefix = "Fasting Window",
    elapsedSuffix = "% elapsed",
    completedLabel = "Completed",
    nextMilestonePrefix = "Next milestone",
    nextBadge = "NEXT",
    dailyPrayerTimetable = "Daily Prayer Timetable",
    astroCalendarSummary = "Astronomical & Calendar Summary",
    fastingMetric = "Fasting",
    daylightMetric = "Daylight",
    solarDeclMetric = "Solar Decl.",
    utcOffsetMetric = "UTC Offset",
    imsakName = "Imsak",
    imsakDesc = "Precautionary Suhoor cutoff",
    fajrName = "Fajr",
    fajrDesc = "True dawn — start of fast",
    sunriseName = "Sunrise (Shuruq)",
    sunriseDesc = "Upper solar limb at horizon",
    dhuhrName = "Dhuhr",
    dhuhrDesc = "Solar transit (zenith)",
    asrName = "Asr",
    asrDesc = "Afternoon shadow prayer",
    maghribIftarName = "Maghrib (Iftar)",
    maghribDesc = "Sunset — break fast",
    ishaName = "Isha",
    ishaDesc = "Nightfall prayer",
    midnightName = "Islamic Midnight",
    midnightDesc = "Midpoint between Sunset & Fajr",

    printableExcelTitle = "Printable Excel (.xlsx)",
    landscapeTag = "Landscape",
    portraitTag = "Portrait",
    fitOnePageTag = "Fit 1 Page",
    twoSheetsTag = "2 Sheets",
    oneSheetTag = "1 Sheet",
    shareOpen = "Share / Open",
    workbookPrintPreview = "Workbook Print Preview",
    workbookPreviewSubtitle = "Exact cell formatting, frozen headers, and borders included in the exported .xlsx file.",
    previewEllipsis = { last -> "•••  Days 8 to ${last - 1} included in full exported workbook  •••" },
    printWorksheetLayout = "Print & Worksheet Layout",
    paperSizeLabel = "Paper Size",
    pageOrientationLabel = "Page Orientation",
    landscapeRecommended = "Landscape (Recommended)",
    portraitLabel = "Portrait",
    switch24hTitle = "24-Hour Time Format",
    switch24hSubtitle = "Show 04:52 instead of 4:52 AM in sheet & schedule",
    switchHighlightTitle = "Highlight Fridays & Last 10 Odd Nights",
    switchHighlightSubtitle = "Tint Jumu'ah rows emerald and odd Laylat al-Qadr nights gold",
    switchNotesTitle = "Include 'Astronomical Notes' Sheet",
    switchNotesSubtitle = "Adds a second Excel tab with solar declination, DST & angles",

    cityLocationTitle = "City & Astronomical Location",
    cityLocationSubtitle = "Coordinates, elevation, and DST-aware timezone",
    elevMetersFormat = { m -> "Elev $m m" },
    timezoneLabel = "Timezone",
    dstAutoApplied = "(DST shift handled automatically)",
    gpsButton = "GPS",
    locatingButton = "Locating...",
    citiesButton = "Cities",
    coordsButton = "Coords",
    hijriGregCalendarTitle = "Hijri & Gregorian Calendar",
    hijriGregCalendarSubtitle = "Ramadan year, calendar standard, and moon-sighting offset",
    ramadanHijriYear = "Ramadan Hijri Year",
    hijriStandardLabel = "Hijri Calendar Standard",
    moonSightingOffsetLabel = "Moon-Sighting Offset (Days)",
    exactZeroDay = "0 (Exact)",
    dayOffsetFormat = { o -> if (o > 0) "+$o day" else "$o day" },
    astroParamsTitle = "Astronomical Prayer Parameters",
    astroParamsSubtitle = "Twilight angles, Asr shadow factor, Imsak & high-latitude rules",
    calculationConventionLabel = "Calculation Convention",
    asrMethodLabel = "Asr Juristic Shadow Method",
    imsakMarginLabel = "Imsak Precautionary Margin (Before Fajr)",
    minutesShort = "min",
    highLatitudeRuleLabel = "High-Latitude Twilight Rule",

    selectCityTitle = "Select City Location",
    selectCitySubtitle = "Prayer times and Hijri/Gregorian alignment adapt automatically to coordinates and timezone.",
    useGpsButton = "Use GPS",
    customButton = "Custom",
    searchCitiesPlaceholder = "Search city, country, or region",
    noMatchingCities = "No matching cities in preset catalog",
    noMatchingCitiesHint = "Tap 'Custom' above to enter any latitude & longitude.",
    regionAll = "All",
    regionMiddleEast = "Middle East",
    regionAfrica = "Africa",
    regionAsia = "Asia",
    regionEurope = "Europe",
    regionAmericas = "Americas",
    regionOceania = "Oceania",
    customCoordsTitle = "Custom Location Coordinates",
    cityNameLabel = "City Name",
    countryOptionalLabel = "Country / Region (Optional)",
    latitudeLabel = "Latitude",
    longitudeLabel = "Longitude",
    elevationLabel = "Elevation (m)",
    ianaTimezoneLabel = "IANA Timezone",
    applyLocation = "Apply Location",
    cancel = "Cancel",
    errLatRange = "Latitude must be between -89.9 and 89.9.",
    errLonRange = "Longitude must be between -180.0 and 180.0.",
    errUnknownTz = "Unknown IANA timezone (e.g. Asia/Riyadh, Europe/London).",

    methodName = { it.displayName },
    methodShort = { it.shortName },
    methodDesc = { it.description },
    asrNameFn = { it.displayName },
    highLatName = { it.displayName },
    highLatDesc = { it.description },
    hijriStdName = { it.displayName },
    hijriStdShort = { it.shortName },
    paperSizeName = { it.displayName },
    regionName = { it },
    prayerLabelByKey = { it }
)

val ArabicStrings = AppStrings(
    language = AppLanguage.ARABIC,
    navSchedule = "الإمساكية",
    navDayView = "اليوم",
    navExcel = "إكسل",
    navSettings = "الموقع",
    titleSchedulePrefix = "إمساكية",
    titleDayPrefix = "يوم",
    titleExcelExport = "تصدير إكسل للطباعة",
    titleSettings = "الموقع والحساب الفلكي",
    languageLabel = "لغة التطبيق",
    languageSubtitle = "تبديل لغة الواجهة والتقويم وملف الإكسل المصدر",
    englishOption = "English",
    arabicOption = "العربية",

    ramadanImsakiyahTitle = "إمساكية رمضان",
    daysSuffix = "يوماً",
    saveXlsx = "حفظ .xlsx",
    sharePrint = "مشاركة / طباعة",
    sheetView = "معاينة الجدول",
    filterAll = "الكل",
    filterFridays = "أيام الجمعة",
    filterLastTen = "العشر الأواخر",
    colDay = "اليوم",
    colWeekday = "الأسبوع",
    colHijri = "الهجري",
    colGregorian = "الميلادي",
    colImsak = "الإمساك",
    colFajr = "الفجر",
    colSunrise = "الشروق",
    colDhuhr = "الظهر",
    colAsr = "العصر",
    colMaghrib = "المغرب",
    colIsha = "العشاء",
    colFast = "الصيام",
    scheduleHint = "اضغط على أي يوم لعرض العد التنازلي للإمساك والإفطار وتفاصيل الصلوات • اسحب الجدول أفقياً",
    moonSightingNote = "تتبع التواريخ المعيار الهجري والإزاحة المختارة؛ وقد يختلف إعلان بداية الشهر محلياً بيوم واحد حسب رؤية الهلال.",
    fastLabel = "الصيام",
    imsakUpper = "الإمساك",
    fajrUpper = "الفجر",
    maghribUpper = "المغرب",
    ishaUpper = "العشاء",
    iftarUpper = "الإفطار",

    todayLabel = "اليوم",
    jumuahBadge = "الجمعة",
    oddNightBadge = "ليلة وترية ★",
    jumuahOddBadge = "الجمعة • وترية ★",
    dayOfFormat = { d, total -> "اليوم $d من $total" },
    startOfFastSubtitle = { fajr -> "بدء الصيام • الفجر $fajr" },
    breakFastSubtitle = "المغرب • وقت الإفطار",
    remainingUntilImsak = "المتبقي حتى الإمساك",
    remainingUntilIftar = "المتبقي حتى الإفطار",
    imsakPassed = "مضى وقت الإمساك",
    iftarPassed = "مضى وقت الإفطار",
    fastingWindowPrefix = "مدة الصيام",
    elapsedSuffix = "% منقضية",
    completedLabel = "مكتمل",
    nextMilestonePrefix = "الموعد القادم",
    nextBadge = "التالي",
    dailyPrayerTimetable = "مواقيت الصلاة لليوم",
    astroCalendarSummary = "البيانات الفلكية والتقويمية",
    fastingMetric = "الصيام",
    daylightMetric = "النهار",
    solarDeclMetric = "ميل الشمس",
    utcOffsetMetric = "فارق التوقيت",
    imsakName = "الإمساك",
    imsakDesc = "حد الاحتياط قبل الفجر للسحور",
    fajrName = "الفجر",
    fajrDesc = "الفجر الصادق — بداية الصيام",
    sunriseName = "الشروق",
    sunriseDesc = "طلوع الشمس عند الأفق",
    dhuhrName = "الظهر",
    dhuhrDesc = "زوال الشمس",
    asrName = "العصر",
    asrDesc = "صلاة العصر حسب المذهب",
    maghribIftarName = "المغرب (الإفطار)",
    maghribDesc = "غروب الشمس — موعد الإفطار",
    ishaName = "العشاء",
    ishaDesc = "صلاة العشاء",
    midnightName = "منتصف الليل الشرعي",
    midnightDesc = "منتصف الوقت بين المغرب والفجر",

    printableExcelTitle = "ملف إكسل قابل للطباعة (.xlsx)",
    landscapeTag = "أفقي",
    portraitTag = "عمودي",
    fitOnePageTag = "ملاءمة صفحة واحدة",
    twoSheetsTag = "ورقتا عمل",
    oneSheetTag = "ورقة واحدة",
    shareOpen = "مشاركة / فتح",
    workbookPrintPreview = "معاينة ورقة الطباعة",
    workbookPreviewSubtitle = "التنسيق الفعلي والحدود وتجميد العناوين كما ستظهر في ملف إكسل المصدر.",
    previewEllipsis = { last -> "•••  الأيام من 8 إلى ${last - 1} متضمنة بالكامل في الملف المصدر  •••" },
    printWorksheetLayout = "إعدادات الطباعة والورقة",
    paperSizeLabel = "حجم الورق",
    pageOrientationLabel = "اتجاه الصفحة",
    landscapeRecommended = "أفقي (موصى به)",
    portraitLabel = "عمودي",
    switch24hTitle = "تنسيق 24 ساعة",
    switch24hSubtitle = "عرض 04:52 بدلاً من 4:52 ص في الجدول وإكسل",
    switchHighlightTitle = "تمييز أيام الجمعة والليالي الوترية",
    switchHighlightSubtitle = "تظليل صفوف الجمعة بالأخضر والليالي الوترية من العشر الأواخر بالذهبي",
    switchNotesTitle = "تضمين ورقة «ملاحظات فلكية»",
    switchNotesSubtitle = "إضافة ورقة عمل ثانية بالميل الشمسي والتوقيت الصيفي وزوايا الشفق",

    cityLocationTitle = "المدينة والموقع الفلكي",
    cityLocationSubtitle = "الإحداثيات والارتفاع والمنطقة الزمنية",
    elevMetersFormat = { m -> "الارتفاع $m م" },
    timezoneLabel = "المنطقة الزمنية",
    dstAutoApplied = "(تطبيق التوقيت الصيفي تلقائياً)",
    gpsButton = "تحديد GPS",
    locatingButton = "جاري التحديد...",
    citiesButton = "المدن",
    coordsButton = "إحداثيات",
    hijriGregCalendarTitle = "التقويم الهجري والميلادي",
    hijriGregCalendarSubtitle = "سنة رمضان، المعيار الهجري، وتعديل رؤية الهلال",
    ramadanHijriYear = "سنة رمضان الهجرية",
    hijriStandardLabel = "معيار التقويم الهجري",
    moonSightingOffsetLabel = "تعديل رؤية الهلال (بالأيام)",
    exactZeroDay = "0 (مطابق)",
    dayOffsetFormat = { o -> if (o > 0) "+$o يوم" else "$o يوم" },
    astroParamsTitle = "معايير الحساب الفلكي للصلوات",
    astroParamsSubtitle = "زوايا الشفق، مذهب العصر، الإمساك وخطوط العرض العليا",
    calculationConventionLabel = "طريقة الحساب المعتمدة",
    asrMethodLabel = "مذهب صلاة العصر",
    imsakMarginLabel = "هامش الإمساك الاحتياطي (قبل الفجر)",
    minutesShort = "د",
    highLatitudeRuleLabel = "قاعدة خطوط العرض العليا",

    selectCityTitle = "اختيار المدينة",
    selectCitySubtitle = "تتحدث أوقات الصلاة والتوافق الهجري والميلادي تلقائياً حسب الإحداثيات.",
    useGpsButton = "تحديد الموقع",
    customButton = "مخصص",
    searchCitiesPlaceholder = "ابحث عن مدينة أو دولة أو منطقة",
    noMatchingCities = "لا توجد مدن مطابقة في القائمة",
    noMatchingCitiesHint = "اضغط على «مخصص» أعلاه لإدخال خط العرض والطول يدوياً.",
    regionAll = "الكل",
    regionMiddleEast = "الشرق الأوسط",
    regionAfrica = "أفريقيا",
    regionAsia = "آسيا",
    regionEurope = "أوروبا",
    regionAmericas = "الأمريكتان",
    regionOceania = "أوقيانوسيا",
    customCoordsTitle = "إحداثيات موقع مخصص",
    cityNameLabel = "اسم المدينة",
    countryOptionalLabel = "الدولة / المنطقة (اختياري)",
    latitudeLabel = "خط العرض",
    longitudeLabel = "خط الطول",
    elevationLabel = "الارتفاع (متر)",
    ianaTimezoneLabel = "المنطقة الزمنية (IANA)",
    applyLocation = "اعتماد الموقع",
    cancel = "إلغاء",
    errLatRange = "يجب أن يكون خط العرض بين 89.9- و89.9.",
    errLonRange = "يجب أن يكون خط الطول بين 180.0- و180.0.",
    errUnknownTz = "منطقة زمنية غير معروفة (مثل Asia/Riyadh أو Africa/Cairo).",

    methodName = {
        when (it) {
            CalculationMethod.MWL -> "رابطة العالم الإسلامي (MWL)"
            CalculationMethod.UMM_AL_QURA -> "جامعة أم القرى، مكة المكرمة"
            CalculationMethod.EGYPTIAN -> "الهيئة المصرية العامة للمساحة"
            CalculationMethod.ISNA -> "الجمعية الإسلامية لأمريكا الشمالية (ISNA)"
            CalculationMethod.KARACHI -> "جامعة العلوم الإسلامية بكراتشي"
            CalculationMethod.DUBAI -> "دائرة الشؤون الإسلامية بدبي / الإمارات"
            CalculationMethod.JAKIM -> "جاكيم / سنغافورة (جنوب شرق آسيا)"
            CalculationMethod.DIYANET -> "رئاسة الشؤون الدينية التركية (ديانت)"
        }
    },
    methodShort = {
        when (it) {
            CalculationMethod.MWL -> "رابطة العالم"
            CalculationMethod.UMM_AL_QURA -> "أم القرى"
            CalculationMethod.EGYPTIAN -> "المصرية"
            CalculationMethod.ISNA -> "ISNA"
            CalculationMethod.KARACHI -> "كراتشي"
            CalculationMethod.DUBAI -> "دبي"
            CalculationMethod.JAKIM -> "جاكيم"
            CalculationMethod.DIYANET -> "ديانت"
        }
    },
    methodDesc = {
        when (it) {
            CalculationMethod.MWL -> "الفجر 18° • العشاء 17° (أوروبا والشرق الأقصى)"
            CalculationMethod.UMM_AL_QURA -> "الفجر 18.5° • العشاء 120 دقيقة بعد المغرب في رمضان"
            CalculationMethod.EGYPTIAN -> "الفجر 19.5° • العشاء 17.5° (مصر وأفريقيا والشام)"
            CalculationMethod.ISNA -> "الفجر 15° • العشاء 15° (أمريكا وكندا)"
            CalculationMethod.KARACHI -> "الفجر 18° • العشاء 18° (باكستان والهند وبنغلاديش)"
            CalculationMethod.DUBAI -> "الفجر 18.2° • العشاء 18.2° (الإمارات والخليج)"
            CalculationMethod.JAKIM -> "الفجر 20° • العشاء 18° (ماليزيا وإندونيسيا)"
            CalculationMethod.DIYANET -> "الفجر 18° • العشاء 17° (تركيا والبلقان)"
        }
    },
    asrNameFn = {
        when (it) {
            AsrMethod.SHAFI -> "الجمهور (الشافعي والمالكي والحنبلي)"
            AsrMethod.HANAFI -> "المذهب الحنفي"
        }
    },
    highLatName = {
        when (it) {
            HighLatitudeRule.ANGLE_BASED -> "حسب الزاوية (جزء من 60 من الليل)"
            HighLatitudeRule.ONE_SEVENTH -> "سُبع الليل"
            HighLatitudeRule.MIDDLE_OF_NIGHT -> "منتصف الليل"
            HighLatitudeRule.NONE -> "بدون تعديل"
        }
    },
    highLatDesc = {
        when (it) {
            HighLatitudeRule.ANGLE_BASED -> "تقدير الشفق بنسبة الزاوية إلى 60 من طول الليل"
            HighLatitudeRule.ONE_SEVENTH -> "تقييد الفجر والعشاء بسُبع الليل"
            HighLatitudeRule.MIDDLE_OF_NIGHT -> "تقييد الفجر والعشاء بنصف الليل"
            HighLatitudeRule.NONE -> "استخدام الزاوية الفلكية الصرفة"
        }
    },
    hijriStdName = {
        when (it) {
            HijriStandard.UMM_AL_QURA -> "تقويم أم القرى (الفلكي السعودي)"
            HijriStandard.ISLAMIC_ASTRONOMICAL -> "التقويم الهجري الفلكي (ICU)"
            HijriStandard.ISLAMIC_CIVIL -> "التقويم الهجري المدني (الاصطلاحي)"
        }
    },
    hijriStdShort = {
        when (it) {
            HijriStandard.UMM_AL_QURA -> "أم القرى"
            HijriStandard.ISLAMIC_ASTRONOMICAL -> "الفلكي"
            HijriStandard.ISLAMIC_CIVIL -> "المدني"
        }
    },
    paperSizeName = {
        when (it) {
            ExcelPaperSize.A4 -> "A4 (210 × 297 مم)"
            ExcelPaperSize.LETTER -> "Letter (8.5 × 11 بوصة)"
        }
    },
    regionName = { region ->
        when (region) {
            "All" -> "الكل"
            "Middle East" -> "الشرق الأوسط"
            "Africa" -> "أفريقيا"
            "Asia" -> "آسيا"
            "Europe" -> "أوروبا"
            "Americas" -> "الأمريكتان"
            "Oceania" -> "أوقيانوسيا"
            else -> region
        }
    },
    prayerLabelByKey = { key ->
        when (key) {
            "Imsak" -> "الإمساك"
            "Fajr" -> "الفجر"
            "Sunrise" -> "الشروق"
            "Dhuhr" -> "الظهر"
            "Asr" -> "العصر"
            "Maghrib (Iftar)" -> "المغرب (الإفطار)"
            "Isha" -> "العشاء"
            "Next Day Imsak" -> "إمساك اليوم التالي"
            else -> key
        }
    }
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.ARABIC -> ArabicStrings
}

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
