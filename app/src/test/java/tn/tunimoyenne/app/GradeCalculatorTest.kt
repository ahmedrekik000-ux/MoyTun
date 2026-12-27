package tn.tunimoyenne.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import tn.tunimoyenne.app.data.CalendarEventType
import tn.tunimoyenne.app.data.TunisianCalendarData
import tn.tunimoyenne.app.data.TunisianCurriculum
import tn.tunimoyenne.app.data.TunisianProgramData
import tn.tunimoyenne.app.logic.EmploiOcrParser
import tn.tunimoyenne.app.logic.GradeCalculator
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.AppTab
import tn.tunimoyenne.app.model.AppThemeMode
import tn.tunimoyenne.app.model.AverageHistoryEntry
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.OptionalSubjectState
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectDefinition
import tn.tunimoyenne.app.model.SubjectGrades
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.YearLevel
import tn.tunimoyenne.app.ui.appStrings
import tn.tunimoyenne.app.ui.localizedSubjectName

class GradeCalculatorTest {

    @Test
    fun curriculumCoefficientsMatchOfficialTotals() {
        assertEquals(22.5, TunisianCurriculum.getCurriculum(YearLevel.FIRST, SectionType.TRONC_COMMUN).totalCoefficient, 0.001)
        assertEquals(15.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.MATHS).totalCoefficient, 0.001)
        assertEquals(17.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.SCIENCES_EXP).totalCoefficient, 0.001)
        assertEquals(16.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.TECHNIQUE).totalCoefficient, 0.001)
        assertEquals(16.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.INFO).totalCoefficient, 0.001)
        assertEquals(16.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.ECO).totalCoefficient, 0.001)
        assertEquals(18.0, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.LETTRES).totalCoefficient, 0.001)
        assertEquals(14.5, TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.SPORT).totalCoefficient, 0.001)

        assertTrue(TunisianCurriculum.sectionsForYear(YearLevel.SECOND).size == 5)
        assertTrue(TunisianCurriculum.sectionsForYear(YearLevel.THIRD).size == 7)
        assertTrue(TunisianCurriculum.sectionsForYear(YearLevel.FOURTH).size == 7)
    }

    @Test
    fun standardSubjectFormulaWeightsSyntheseDouble() {
        val math = SubjectDefinition("maths", "Mathématiques", 4.0, FormulaMode.STANDARD)
        val grades = SubjectGrades(dc1 = "12", dc2 = "14", ds = "16")
        val avg = GradeCalculator.computeSubjectAverage(math, grades)
        assertNotNull(avg)
        assertEquals(15.0, avg!!, 0.001)
    }

    @Test
    fun oralOrTpFormulaIncludesExtraGrade() {
        val phys = SubjectDefinition("physique", "Sciences Physiques", 4.0, FormulaMode.WITH_ORAL_OR_TP, "TP")
        val grades = SubjectGrades(dc1 = "12", extra = "16", ds = "14")
        val avg = GradeCalculator.computeSubjectAverage(phys, grades)
        assertNotNull(avg)
        assertEquals(14.0, avg!!, 0.001)
    }

    @Test
    fun requiredSyntheseComputesTargetCorrectly() {
        val math = SubjectDefinition("maths", "Mathématiques", 4.0, FormulaMode.STANDARD)
        val grades = SubjectGrades(dc1 = "10")
        val req = GradeCalculator.requiredSynthese(math, grades, 12.0)
        assertNotNull(req)
        assertEquals(13.0, req!!, 0.001)
    }

    @Test
    fun optionalBonusAndSportDispenseWorkCorrectly() {
        val curriculum = TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.MATHS)
        val grades = curriculum.subjects.associate {
            it.id to SubjectGrades(direct = "12", formulaOverride = FormulaMode.DIRECT)
        }
        val opt = OptionalSubjectState(enabled = true, name = "Espagnol", grade = "15")

        val result = GradeCalculator.computeTermResult(
            curriculum = curriculum,
            gradesMap = grades,
            optionalSubject = opt,
            sportDispensed = true
        )
        assertEquals(14.0, result.activeCoeffSum, 0.001)
        assertEquals(5.0, result.optionalBonus, 0.001)
        assertEquals(173.0 / 14.0, result.average!!, 0.001)
    }

    @Test
    fun annualAverageHandlesCompleteAndAnyPartialSubset() {
        val full = GradeCalculator.computeAnnualAverage(11.0, 13.0, 15.0)
        assertFalse(full.isPartialEstimate)
        assertEquals(13.4, full.average!!, 0.001)

        val t2Only = GradeCalculator.computeAnnualAverage(null, 14.0, null)
        assertTrue(t2Only.isPartialEstimate)
        assertEquals(14.0, t2Only.average!!, 0.001)

        val t2AndT3 = GradeCalculator.computeAnnualAverage(null, 12.0, 15.0)
        assertTrue(t2AndT3.isPartialEstimate)
        assertEquals(13.5, t2AndT3.average!!, 0.001)

        val t1AndT3 = GradeCalculator.computeAnnualAverage(10.0, null, 16.0)
        assertTrue(t1AndT3.isPartialEstimate)
        assertEquals(14.0, t1AndT3.average!!, 0.001)
    }

    @Test
    fun sanitizeFormatAndLocalizationWorkForFrEnAr() {
        assertEquals("14.52", GradeCalculator.sanitizeGradeInput("14.5.2abc"))
        assertEquals("12,75", GradeCalculator.sanitizeGradeInput("12,759"))
        assertEquals("15.50", GradeCalculator.formatGrade(15.5))
        assertEquals("Bien", GradeCalculator.getMention(14.5, isBacMode = false, lang = AppLanguage.FR))
        assertEquals("Good", GradeCalculator.getMention(14.5, isBacMode = false, lang = AppLanguage.EN))
        assertEquals("حسن", GradeCalculator.getMention(14.5, isBacMode = false, lang = AppLanguage.AR))

        assertEquals(3, AppLanguage.entries.size)
        assertEquals("No classes for", appStrings(AppLanguage.EN).noCourseForDay)
        assertEquals("المعدلات", appStrings(AppLanguage.AR).tabGrades)
        assertEquals("الرياضيات", localizedSubjectName("maths", "Mathématiques", AppLanguage.AR))
        assertEquals("Mathématiques", localizedSubjectName("maths", "Mathématiques", AppLanguage.FR))
        assertEquals(7, TunisianCalendarData.weekdayHeaders(AppLanguage.AR).size)
        assertEquals("جانفي", TunisianCalendarData.monthName(1, AppLanguage.AR))
    }

    @Test
    fun themeModesAndHistoryEntryModelsWork() {
        assertEquals(3, AppThemeMode.entries.size)
        assertEquals(4, AppTab.entries.size)
        val entry = AverageHistoryEntry(
            id = "test-1",
            timestampMillis = 1700000000000L,
            year = YearLevel.FOURTH,
            section = SectionType.MATHS,
            term = Term.T1,
            average = 14.85,
            totalPoints = 193.05,
            activeCoeffSum = 13.0,
            fullCoeffSum = 15.0,
            mention = GradeCalculator.getMention(14.85),
            note = "Avant DS2"
        )
        assertEquals("Bien", entry.mention)
        assertEquals("Avant DS2", entry.note)
    }

    @Test
    fun calendarHolidays2026_2027AndReligiousEventsWork() {
        val independence = TunisianCalendarData.eventForDate(3, 20)
        assertNotNull(independence)
        assertEquals(CalendarEventType.NATIONAL_HOLIDAY, independence!!.type)
        assertEquals("Fête de l'Indépendance", independence.title)

        val winterBreak = TunisianCalendarData.eventForDate(2026, 12, 15, AppLanguage.FR)
        assertNotNull(winterBreak)
        assertEquals(CalendarEventType.VACATION, winterBreak!!.type)

        val winterBreakAr = TunisianCalendarData.eventForDate(2026, 12, 15, AppLanguage.AR)
        assertNotNull(winterBreakAr)
        assertTrue(winterBreakAr!!.title.contains("عطلة"))

        val eid2027 = TunisianCalendarData.eventForDate(2027, 3, 10, AppLanguage.EN)
        assertNotNull(eid2027)
        assertEquals(CalendarEventType.RELIGIOUS_HOLIDAY, eid2027!!.type)
    }

    @Test
    fun ocrParserHandlesFrArTunisianAbbreviationsAndAvoidsFalsePositives() {
        val sampleOcr = """
            Lundi
            08:00 - 10:00 Mathématiques
            10:15 - 12:15 Physique
            Le marché est fermé pour information
            Mardi
            08h00 - 09h00 Anglais
        """.trimIndent()
        val parsed = EmploiOcrParser.parseRawText(sampleOcr)
        assertEquals(3, parsed.size)
        assertEquals(DayOfWeekTn.LUNDI, parsed[0].day)
        assertEquals("Mathématiques", parsed[0].subjectName)
        assertEquals("08:00", parsed[0].startTime)
        assertEquals(DayOfWeekTn.MARDI, parsed[2].day)
        assertEquals("Anglais", parsed[2].subjectName)

        val arabicOcr = """
            الإثنين
            ٠٨:٠٠ - ١٠:٠٠ رياضيات
            ١٠:٠٠ - ١٢:٠٠ ع فيزيائية
            الثلاثاء
            ٠٨:٠٠ - ١٠:٠٠ التا و الجغ
            الأربعاء
            ٠٨:٠٠ - ١٠:٠٠ ت بدنية
            الخميس
            ١٤:٠٠ - ١٦:٠٠ خوارزميات وبرم
            السبت
            ٠٨:٠٠ - ١٢:٠٠ الأنظمة والشبكات
        """.trimIndent()
        val parsedAr = EmploiOcrParser.parseRawText(arabicOcr)
        assertEquals(6, parsedAr.size)
        assertEquals("Mathématiques", parsedAr[0].subjectName)
        assertEquals("Sciences Physiques", parsedAr[1].subjectName)
        assertEquals("Histoire - Géographie", parsedAr[2].subjectName)
        assertEquals("Éducation Physique (Sport)", parsedAr[3].subjectName)
        assertEquals("Algorithmique & Prog.", parsedAr[4].subjectName)
        assertEquals("STI", parsedAr[5].subjectName)
    }

    @Test
    fun programDataCoversEveryCurriculumWithSummariesAndRtlFlags() {
        for (curriculum in TunisianCurriculum.allCurricula) {
            for (term in listOf(Term.T1, Term.T2, Term.T3)) {
                val program = TunisianProgramData.getProgramForTerm(curriculum.year, curriculum.section, term)
                assertEquals(curriculum.subjects.size, program.size)
                assertTrue(program.all { it.lessons.isNotEmpty() })

                for (sp in program) {
                    val expectedRtl = sp.subjectId == "arabe" || sp.subjectId == "pensee_isl"
                    for (lesson in sp.lessons) {
                        assertTrue("Empty summary for ${lesson.id}", lesson.summary.isNotBlank())
                        assertEquals("RTL mismatch for ${lesson.id}", expectedRtl, lesson.isRtl)
                    }
                }

                val ids = program.flatMap { sp -> sp.lessons.map { it.id } }
                assertEquals("Duplicate lesson IDs found", ids.size, ids.toSet().size)
            }
        }
    }
}
