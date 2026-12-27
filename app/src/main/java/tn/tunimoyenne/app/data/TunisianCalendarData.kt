package tn.tunimoyenne.app.data

import tn.tunimoyenne.app.model.AppLanguage
import java.util.Calendar

enum class CalendarEventType(val labelFr: String, val labelEn: String, val labelAr: String) {
    NATIONAL_HOLIDAY("Jour férié national", "National holiday", "عطلة وطنية"),
    RELIGIOUS_HOLIDAY("Fête religieuse (approx. lunaire)", "Religious holiday (approx. lunar)", "عيد ديني (تاريخ تقريبي)"),
    VACATION("Vacances scolaires", "School vacation", "عطلة مدرسية"),
    SCHOOL_MILESTONE("Date clé scolaire", "School milestone", "موعد مدرسي هام");

    val label: String get() = labelFr
    fun localizedLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.AR -> labelAr
    }
}

data class SchoolCalendarEvent(
    val title: String,
    val type: CalendarEventType,
    val dateLabel: String
)

data class VacationRange(
    val titleFr: String,
    val titleEn: String,
    val titleAr: String,
    val startMonth: Int, // 1..12
    val startDay: Int,
    val endMonth: Int,   // 1..12
    val endDay: Int,
    val dateLabelFr: String,
    val dateLabelEn: String,
    val dateLabelAr: String
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.AR -> titleAr
    }
    fun dateLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> dateLabelFr
        AppLanguage.EN -> dateLabelEn
        AppLanguage.AR -> dateLabelAr
    }
}

private data class FixedReligiousHoliday(
    val year: Int,
    val month: Int,
    val day: Int,
    val titleFr: String,
    val titleEn: String,
    val titleAr: String,
    val dateLabelFr: String,
    val dateLabelEn: String,
    val dateLabelAr: String
)

private data class LocalizedTitle(val fr: String, val en: String, val ar: String) {
    fun forLang(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> fr
        AppLanguage.EN -> en
        AppLanguage.AR -> ar
    }
}

object TunisianCalendarData {

    // Fixed yearly Tunisian National Holidays (month 1..12, day 1..31)
    private val nationalHolidays = mapOf(
        (1 to 1) to LocalizedTitle("Jour de l'An", "New Year's Day", "رأس السنة الإدارية"),
        (3 to 20) to LocalizedTitle("Fête de l'Indépendance", "Independence Day", "عيد الاستقلال"),
        (4 to 9) to LocalizedTitle("Journée des Martyrs", "Martyrs' Day", "عيد الشهداء"),
        (5 to 1) to LocalizedTitle("Fête du Travail", "Labour Day", "عيد الشغل"),
        (7 to 25) to LocalizedTitle("Fête de la République", "Republic Day", "عيد الجمهورية"),
        (8 to 13) to LocalizedTitle("Fête de la Femme", "Women's Day", "عيد المرأة"),
        (10 to 15) to LocalizedTitle("Fête de l'Évacuation", "Evacuation Day", "عيد الجلاء"),
        (12 to 17) to LocalizedTitle("Fête de la Révolution", "Revolution Day", "عيد الثورة")
    )

    private val milestones = mapOf(
        (9 to 15) to LocalizedTitle("Rentrée scolaire", "Back to School", "العودة المدرسية"),
        (6 to 30) to LocalizedTitle("Fin de l'année scolaire", "End of School Year", "نهاية السنة الدراسية")
    )

    // Approximate Islamic holidays in Tunisia (confirmed annually by lunar sighting)
    private val religiousHolidays: List<FixedReligiousHoliday> = listOf(
        // 2025–2026 school year
        FixedReligiousHoliday(2025, 9, 4, "Mawlid Ennabaoui", "Mawlid (Prophet's Birthday)", "المولد النبوي الشريف", "04 Sept 2025*", "Sep 04, 2025*", "04 سبتمبر 2025*"),
        FixedReligiousHoliday(2026, 3, 20, "Aïd El Fitr (approx.)", "Eid al-Fitr (approx.)", "عيد الفطر (تقريبي)", "20–21 Mar 2026*", "Mar 20–21, 2026*", "20–21 مارس 2026*"),
        FixedReligiousHoliday(2026, 3, 21, "Aïd El Fitr (2e jour, approx.)", "Eid al-Fitr (Day 2, approx.)", "ثاني أيام عيد الفطر (تقريبي)", "21 Mar 2026*", "Mar 21, 2026*", "21 مارس 2026*"),
        FixedReligiousHoliday(2026, 5, 27, "Aïd El Adha (approx.)", "Eid al-Adha (approx.)", "عيد الأضحى (تقريبي)", "27–28 Mai 2026*", "May 27–28, 2026*", "27–28 ماي 2026*"),
        FixedReligiousHoliday(2026, 5, 28, "Aïd El Adha (2e jour, approx.)", "Eid al-Adha (Day 2, approx.)", "ثاني أيام عيد الأضحى (تقريبي)", "28 Mai 2026*", "May 28, 2026*", "28 ماي 2026*"),
        FixedReligiousHoliday(2026, 6, 17, "Ras El Am El Hejri 1448", "Islamic New Year 1448", "رأس السنة الهجرية 1448", "17 Juin 2026*", "Jun 17, 2026*", "17 جوان 2026*"),
        // 2026–2027 school year
        FixedReligiousHoliday(2026, 8, 26, "Mawlid Ennabaoui (approx.)", "Mawlid (approx.)", "المولد النبوي الشريف (تقريبي)", "26 Août 2026*", "Aug 26, 2026*", "26 أوت 2026*"),
        FixedReligiousHoliday(2027, 3, 10, "Aïd El Fitr (approx.)", "Eid al-Fitr (approx.)", "عيد الفطر (تقريبي)", "10–11 Mar 2027*", "Mar 10–11, 2027*", "10–11 مارس 2027*"),
        FixedReligiousHoliday(2027, 3, 11, "Aïd El Fitr (2e jour, approx.)", "Eid al-Fitr (Day 2, approx.)", "ثاني أيام عيد الفطر (تقريبي)", "11 Mar 2027*", "Mar 11, 2027*", "11 مارس 2027*"),
        FixedReligiousHoliday(2027, 5, 16, "Aïd El Adha (approx.)", "Eid al-Adha (approx.)", "عيد الأضحى (تقريبي)", "16–17 Mai 2027*", "May 16–17, 2027*", "16–17 ماي 2027*"),
        FixedReligiousHoliday(2027, 5, 17, "Aïd El Adha (2e jour, approx.)", "Eid al-Adha (Day 2, approx.)", "ثاني أيام عيد الأضحى (تقريبي)", "17 Mai 2027*", "May 17, 2027*", "17 ماي 2027*"),
        FixedReligiousHoliday(2027, 6, 6, "Ras El Am El Hejri 1449", "Islamic New Year 1449", "رأس السنة الهجرية 1449", "06 Juin 2027*", "Jun 06, 2027*", "06 جوان 2027*"),
        // 2027–2028 school year
        FixedReligiousHoliday(2027, 8, 15, "Mawlid Ennabaoui (approx.)", "Mawlid (approx.)", "المولد النبوي الشريف (تقريبي)", "15 Août 2027*", "Aug 15, 2027*", "15 أوت 2027*"),
        FixedReligiousHoliday(2028, 2, 27, "Aïd El Fitr (approx.)", "Eid al-Fitr (approx.)", "عيد الفطر (تقريبي)", "27–28 Fév 2028*", "Feb 27–28, 2028*", "27–28 فيفري 2028*"),
        FixedReligiousHoliday(2028, 2, 28, "Aïd El Fitr (2e jour, approx.)", "Eid al-Fitr (Day 2, approx.)", "ثاني أيام عيد الفطر (تقريبي)", "28 Fév 2028*", "Feb 28, 2028*", "28 فيفري 2028*"),
        FixedReligiousHoliday(2028, 5, 5, "Aïd El Adha (approx.)", "Eid al-Adha (approx.)", "عيد الأضحى (تقريبي)", "05–06 Mai 2028*", "May 05–06, 2028*", "05–06 ماي 2028*"),
        FixedReligiousHoliday(2028, 5, 6, "Aïd El Adha (2e jour, approx.)", "Eid al-Adha (Day 2, approx.)", "ثاني أيام عيد الأضحى (تقريبي)", "06 Mai 2028*", "May 06, 2028*", "06 ماي 2028*"),
        FixedReligiousHoliday(2028, 5, 25, "Ras El Am El Hejri 1450", "Islamic New Year 1450", "رأس السنة الهجرية 1450", "25 Mai 2028*", "May 25, 2028*", "25 ماي 2028*")
    )

    // Official 2026–2027 Tunisian Ministry of Education vacation periods
    private val vacations2026_2027 = listOf(
        VacationRange("Vacances de la mi-T1", "Mid-T1 Break", "عطلة نصف الثلاثي الأول", 10, 26, 11, 1, "26 Oct – 01 Nov", "Oct 26 – Nov 01", "26 أكتوبر – 01 نوفمبر"),
        VacationRange("Vacances d'hiver (fin T1)", "Winter Break (End of T1)", "عطلة الشتاء (نهاية الثلاثي 1)", 12, 14, 12, 27, "14 Déc – 27 Déc", "Dec 14 – Dec 27", "14 ديسمبر – 27 ديسمبر"),
        VacationRange("Vacances de la mi-T2", "Mid-T2 Break", "عطلة نصف الثلاثي الثاني", 2, 1, 2, 7, "01 Fév – 07 Fév", "Feb 01 – Feb 07", "01 فيفري – 07 فيفري"),
        VacationRange("Vacances de printemps (fin T2)", "Spring Break (End of T2)", "عطلة الربيع (نهاية الثلاثي 2)", 3, 15, 3, 28, "15 Mar – 28 Mar", "Mar 15 – Mar 28", "15 مارس – 28 مارس")
    )

    // Standard yearly fallback windows for other school years
    val officialVacations = listOf(
        VacationRange("Vacances d'automne", "Autumn Break", "عطلة الخريف", 10, 28, 11, 3, "28 Oct – 03 Nov", "Oct 28 – Nov 03", "28 أكتوبر – 03 نوفمبر"),
        VacationRange("Vacances d'hiver & Nouvel An", "Winter & New Year Break", "عطلة الشتاء ورأس السنة", 12, 21, 1, 4, "21 Déc – 04 Jan", "Dec 21 – Jan 04", "21 ديسمبر – 04 جانفي"),
        VacationRange("Vacances de demi-trimestre", "Mid-Term Break", "عطلة نصف الثلاثي", 2, 2, 2, 8, "02 Fév – 08 Fév", "Feb 02 – Feb 08", "02 فيفري – 08 فيفري"),
        VacationRange("Vacances de printemps", "Spring Break", "عطلة الربيع", 3, 20, 4, 4, "20 Mar – 04 Avr", "Mar 20 – Apr 04", "20 مارس – 04 أفريل")
    )

    fun vacationsForSchoolYear(startYear: Int): List<VacationRange> =
        if (startYear == 2026) vacations2026_2027 else officialVacations

    private fun schoolYearStart(year: Int, month1Based: Int): Int =
        if (month1Based >= 9) year else year - 1

    fun yearlySummaryEvents(
        referenceYear: Int,
        referenceMonth1Based: Int,
        lang: AppLanguage = AppLanguage.FR
    ): List<SchoolCalendarEvent> {
        val startYear = schoolYearStart(referenceYear, referenceMonth1Based)
        val endYear = startYear + 1
        val vacs = vacationsForSchoolYear(startYear)

        fun add(
            titleFr: String,
            titleEn: String,
            titleAr: String,
            type: CalendarEventType,
            dateFr: String,
            dateEn: String,
            dateAr: String,
            sortKey: Int
        ): Pair<Int, SchoolCalendarEvent> =
            sortKey to SchoolCalendarEvent(
                title = when (lang) {
                    AppLanguage.FR -> titleFr
                    AppLanguage.EN -> titleEn
                    AppLanguage.AR -> titleAr
                },
                type = type,
                dateLabel = when (lang) {
                    AppLanguage.FR -> dateFr
                    AppLanguage.EN -> dateEn
                    AppLanguage.AR -> dateAr
                }
            )

        val keyed = mutableListOf<Pair<Int, SchoolCalendarEvent>>()
        keyed += add("Rentrée scolaire", "Back to School", "العودة المدرسية", CalendarEventType.SCHOOL_MILESTONE, "15 Sept $startYear", "Sep 15, $startYear", "15 سبتمبر $startYear", startYear * 10000 + 915)
        keyed += add("Fête de l'Évacuation", "Evacuation Day", "عيد الجلاء", CalendarEventType.NATIONAL_HOLIDAY, "15 Oct $startYear", "Oct 15, $startYear", "15 أكتوبر $startYear", startYear * 10000 + 1015)
        keyed += add("Fête de la Révolution", "Revolution Day", "عيد الثورة", CalendarEventType.NATIONAL_HOLIDAY, "17 Déc $startYear", "Dec 17, $startYear", "17 ديسمبر $startYear", startYear * 10000 + 1217)
        keyed += add("Jour de l'An", "New Year's Day", "رأس السنة الإدارية", CalendarEventType.NATIONAL_HOLIDAY, "01 Jan $endYear", "Jan 01, $endYear", "01 جانفي $endYear", endYear * 10000 + 101)
        keyed += add("Fête de l'Indépendance", "Independence Day", "عيد الاستقلال", CalendarEventType.NATIONAL_HOLIDAY, "20 Mar $endYear", "Mar 20, $endYear", "20 مارس $endYear", endYear * 10000 + 320)
        keyed += add("Journée des Martyrs", "Martyrs' Day", "عيد الشهداء", CalendarEventType.NATIONAL_HOLIDAY, "09 Avr $endYear", "Apr 09, $endYear", "09 أفريل $endYear", endYear * 10000 + 409)
        keyed += add("Fête du Travail", "Labour Day", "عيد الشغل", CalendarEventType.NATIONAL_HOLIDAY, "01 Mai $endYear", "May 01, $endYear", "01 ماي $endYear", endYear * 10000 + 501)
        keyed += add("Fin de l'année scolaire", "End of School Year", "نهاية السنة الدراسية", CalendarEventType.SCHOOL_MILESTONE, "30 Juin $endYear", "Jun 30, $endYear", "30 جوان $endYear", endYear * 10000 + 630)
        keyed += add("Fête de la République", "Republic Day", "عيد الجمهورية", CalendarEventType.NATIONAL_HOLIDAY, "25 Juil $endYear", "Jul 25, $endYear", "25 جويلية $endYear", endYear * 10000 + 725)
        keyed += add("Fête de la Femme", "Women's Day", "عيد المرأة", CalendarEventType.NATIONAL_HOLIDAY, "13 Août $endYear", "Aug 13, $endYear", "13 أوت $endYear", endYear * 10000 + 813)

        vacs.forEach { v ->
            val y = if (v.startMonth >= 9) startYear else endYear
            keyed += (y * 10000 + v.startMonth * 100 + v.startDay) to SchoolCalendarEvent(
                title = v.title(lang),
                type = CalendarEventType.VACATION,
                dateLabel = v.dateLabel(lang)
            )
        }

        val seenReligious = mutableSetOf<String>()
        religiousHolidays
            .filter {
                val key = it.year * 100 + it.month
                key in (startYear * 100 + 9)..(endYear * 100 + 8) && !it.titleFr.contains("2e jour")
            }
            .forEach { rh ->
                if (seenReligious.add(rh.titleFr)) {
                    keyed += (rh.year * 10000 + rh.month * 100 + rh.day) to SchoolCalendarEvent(
                        title = when (lang) {
                            AppLanguage.FR -> rh.titleFr
                            AppLanguage.EN -> rh.titleEn
                            AppLanguage.AR -> rh.titleAr
                        },
                        type = CalendarEventType.RELIGIOUS_HOLIDAY,
                        dateLabel = when (lang) {
                            AppLanguage.FR -> rh.dateLabelFr
                            AppLanguage.EN -> rh.dateLabelEn
                            AppLanguage.AR -> rh.dateLabelAr
                        }
                    )
                }
            }

        return keyed.sortedBy { it.first }.map { it.second }
    }

    /** Backwards-compatible overload using fixed holidays & standard vacations. */
    fun eventForDate(month1Based: Int, dayOfMonth: Int): SchoolCalendarEvent? =
        eventForDate(year = -1, month1Based = month1Based, dayOfMonth = dayOfMonth, lang = AppLanguage.FR)

    fun eventForDate(
        year: Int,
        month1Based: Int,
        dayOfMonth: Int,
        lang: AppLanguage = AppLanguage.FR
    ): SchoolCalendarEvent? {
        nationalHolidays[month1Based to dayOfMonth]?.let { titles ->
            return SchoolCalendarEvent(
                title = titles.forLang(lang),
                type = CalendarEventType.NATIONAL_HOLIDAY,
                dateLabel = "$dayOfMonth/$month1Based"
            )
        }
        if (year > 0) {
            religiousHolidays.firstOrNull {
                it.year == year && it.month == month1Based && it.day == dayOfMonth
            }?.let { rh ->
                return SchoolCalendarEvent(
                    title = when (lang) {
                        AppLanguage.FR -> rh.titleFr
                        AppLanguage.EN -> rh.titleEn
                        AppLanguage.AR -> rh.titleAr
                    },
                    type = CalendarEventType.RELIGIOUS_HOLIDAY,
                    dateLabel = when (lang) {
                        AppLanguage.FR -> rh.dateLabelFr
                        AppLanguage.EN -> rh.dateLabelEn
                        AppLanguage.AR -> rh.dateLabelAr
                    }
                )
            }
        }
        milestones[month1Based to dayOfMonth]?.let { titles ->
            return SchoolCalendarEvent(
                title = titles.forLang(lang),
                type = CalendarEventType.SCHOOL_MILESTONE,
                dateLabel = "$dayOfMonth/$month1Based"
            )
        }
        val vacs = if (year > 0) vacationsForSchoolYear(schoolYearStart(year, month1Based)) else officialVacations
        for (vac in vacs) {
            if (isDateInRange(month1Based, dayOfMonth, vac)) {
                return SchoolCalendarEvent(
                    title = vac.title(lang),
                    type = CalendarEventType.VACATION,
                    dateLabel = vac.dateLabel(lang)
                )
            }
        }
        return null
    }

    private fun isDateInRange(month: Int, day: Int, vac: VacationRange): Boolean {
        val current = month * 100 + day
        val start = vac.startMonth * 100 + vac.startDay
        val end = vac.endMonth * 100 + vac.endDay
        return if (start <= end) {
            current in start..end
        } else {
            current >= start || current <= end
        }
    }

    fun schoolYearMonths(referenceYear: Int, referenceMonth1Based: Int): List<Pair<Int, Int>> {
        val startYear = schoolYearStart(referenceYear, referenceMonth1Based)
        return listOf(
            startYear to 9,
            startYear to 10,
            startYear to 11,
            startYear to 12,
            (startYear + 1) to 1,
            (startYear + 1) to 2,
            (startYear + 1) to 3,
            (startYear + 1) to 4,
            (startYear + 1) to 5,
            (startYear + 1) to 6
        )
    }

    fun monthNameFr(month1Based: Int): String = monthName(month1Based, AppLanguage.FR)

    fun monthName(month1Based: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> when (month1Based) {
            1 -> "Janvier"
            2 -> "Février"
            3 -> "Mars"
            4 -> "Avril"
            5 -> "Mai"
            6 -> "Juin"
            7 -> "Juillet"
            8 -> "Août"
            9 -> "Septembre"
            10 -> "Octobre"
            11 -> "Novembre"
            12 -> "Décembre"
            else -> ""
        }
        AppLanguage.EN -> when (month1Based) {
            1 -> "January"
            2 -> "February"
            3 -> "March"
            4 -> "April"
            5 -> "May"
            6 -> "June"
            7 -> "July"
            8 -> "August"
            9 -> "September"
            10 -> "October"
            11 -> "November"
            12 -> "December"
            else -> ""
        }
        AppLanguage.AR -> when (month1Based) {
            1 -> "جانفي"
            2 -> "فيفري"
            3 -> "مارس"
            4 -> "أفريل"
            5 -> "ماي"
            6 -> "جوان"
            7 -> "جويلية"
            8 -> "أوت"
            9 -> "سبتمبر"
            10 -> "أكتوبر"
            11 -> "نوفمبر"
            12 -> "ديسمبر"
            else -> ""
        }
    }

    fun weekdayHeaders(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.FR -> listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
        AppLanguage.EN -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        AppLanguage.AR -> listOf("إثن", "ثلا", "أرب", "خمي", "جمع", "سبت", "أحد")
    }

    fun daysInMonth(year: Int, month1Based: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 1 for Monday .. 7 for Sunday */
    fun firstDayOfWeekMon1(year: Int, month1Based: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }

    /** Returns 1 for Monday .. 7 for Sunday */
    fun dayOfWeekMon1(year: Int, month1Based: Int, day: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }
}
