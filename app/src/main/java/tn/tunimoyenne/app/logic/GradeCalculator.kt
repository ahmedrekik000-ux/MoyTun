package tn.tunimoyenne.app.logic

import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.OptionalSubjectState
import tn.tunimoyenne.app.model.SectionCurriculum
import tn.tunimoyenne.app.model.SubjectDefinition
import tn.tunimoyenne.app.model.SubjectGrades
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class TermResult(
    val average: Double?,
    val totalPoints: Double,
    val activeCoeffSum: Double,
    val fullCoeffSum: Double,
    val completedCount: Int,
    val totalCount: Int,
    val optionalBonus: Double
)

data class AnnualResult(
    val average: Double?,
    val isPartialEstimate: Boolean
)

object GradeCalculator {

    fun sanitizeGradeInput(raw: String): String {
        val sb = StringBuilder()
        var hasSeparator = false
        for (ch in raw) {
            if (sb.length >= 5) break
            when {
                ch.isDigit() -> sb.append(ch)
                (ch == '.' || ch == ',') && !hasSeparator -> {
                    hasSeparator = true
                    sb.append(ch)
                }
            }
        }
        return sb.toString()
    }

    fun parseGrade(raw: String): Double? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value in 0.0..20.0) value else null
    }

    fun isValidInput(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return true
        val normalized = trimmed.replace(',', '.')
        val value = normalized.toDoubleOrNull() ?: return false
        return value in 0.0..20.0
    }

    fun effectiveFormula(subject: SubjectDefinition, grades: SubjectGrades, isBacMode: Boolean): FormulaMode {
        if (isBacMode) return FormulaMode.DIRECT
        return grades.formulaOverride ?: subject.defaultFormula
    }

    fun computeSubjectAverage(
        subject: SubjectDefinition,
        grades: SubjectGrades,
        isBacMode: Boolean = false
    ): Double? {
        val mode = effectiveFormula(subject, grades, isBacMode)
        if (mode == FormulaMode.DIRECT) {
            return parseGrade(grades.direct)
        }

        val ds = parseGrade(grades.ds) ?: return null
        val dcValues = listOfNotNull(parseGrade(grades.dc1), parseGrade(grades.dc2))
        if (dcValues.isEmpty()) return null
        val dcAvg = dcValues.average()

        return when (mode) {
            FormulaMode.STANDARD -> (dcAvg + 2.0 * ds) / 3.0
            FormulaMode.WITH_ORAL_OR_TP -> {
                val extra = parseGrade(grades.extra)
                if (extra != null) {
                    (extra + dcAvg + 2.0 * ds) / 4.0
                } else {
                    (dcAvg + 2.0 * ds) / 3.0
                }
            }
            FormulaMode.DIRECT -> parseGrade(grades.direct)
        }
    }

    /**
     * Estimates the minimum Devoir de Synthèse grade needed to reach [targetAverage]
     * in this subject, given the currently entered Contrôle (and Oral/TP) grades.
     */
    fun requiredSynthese(
        subject: SubjectDefinition,
        grades: SubjectGrades,
        targetAverage: Double
    ): Double? {
        val mode = effectiveFormula(subject, grades, isBacMode = false)
        if (mode == FormulaMode.DIRECT) return null

        val dcValues = listOfNotNull(parseGrade(grades.dc1), parseGrade(grades.dc2))
        if (dcValues.isEmpty()) return null
        val dcAvg = dcValues.average()

        return when (mode) {
            FormulaMode.STANDARD -> (3.0 * targetAverage - dcAvg) / 2.0
            FormulaMode.WITH_ORAL_OR_TP -> {
                val extra = parseGrade(grades.extra)
                if (extra != null) {
                    (4.0 * targetAverage - extra - dcAvg) / 2.0
                } else {
                    (3.0 * targetAverage - dcAvg) / 2.0
                }
            }
            FormulaMode.DIRECT -> null
        }
    }

    fun computeTermResult(
        curriculum: SectionCurriculum,
        gradesMap: Map<String, SubjectGrades>,
        optionalSubject: OptionalSubjectState,
        sportDispensed: Boolean,
        isBacMode: Boolean = false
    ): TermResult {
        val activeSubjects = curriculum.subjects.filter { !(sportDispensed && it.isSport) }
        val fullCoeffSum = activeSubjects.sumOf { it.coefficient }

        var totalPoints = 0.0
        var activeCoeffSum = 0.0
        var completedCount = 0

        for (subject in activeSubjects) {
            val grades = gradesMap[subject.id] ?: SubjectGrades()
            val avg = computeSubjectAverage(subject, grades, isBacMode)
            if (avg != null) {
                totalPoints += avg * subject.coefficient
                activeCoeffSum += subject.coefficient
                completedCount++
            }
        }

        val optionalGrade = if (optionalSubject.enabled) parseGrade(optionalSubject.grade) else null
        val optionalBonus = if (optionalGrade != null) max(0.0, optionalGrade - 10.0) else 0.0
        totalPoints += optionalBonus

        val average = if (activeCoeffSum > 0.0) {
            totalPoints / activeCoeffSum
        } else {
            null
        }

        return TermResult(
            average = average,
            totalPoints = totalPoints,
            activeCoeffSum = activeCoeffSum,
            fullCoeffSum = fullCoeffSum,
            completedCount = completedCount,
            totalCount = activeSubjects.size,
            optionalBonus = optionalBonus
        )
    }

    fun computeAnnualAverage(t1: Double?, t2: Double?, t3: Double?): AnnualResult {
        var weightedSum = 0.0
        var weightTotal = 0.0
        if (t1 != null) {
            weightedSum += t1 * 1.0
            weightTotal += 1.0
        }
        if (t2 != null) {
            weightedSum += t2 * 2.0
            weightTotal += 2.0
        }
        if (t3 != null) {
            weightedSum += t3 * 2.0
            weightTotal += 2.0
        }
        if (weightTotal == 0.0) {
            return AnnualResult(average = null, isPartialEstimate = true)
        }
        val isComplete = t1 != null && t2 != null && t3 != null
        return AnnualResult(
            average = weightedSum / weightTotal,
            isPartialEstimate = !isComplete
        )
    }

    fun getMention(
        average: Double,
        isBacMode: Boolean = false,
        lang: AppLanguage = AppLanguage.FR
    ): String = when (lang) {
        AppLanguage.FR -> when {
            average >= 18.0 -> "Excellent"
            average >= 16.0 -> "Très Bien"
            average >= 14.0 -> "Bien"
            average >= 12.0 -> "Assez Bien"
            average >= 10.0 -> "Passable (Admis)"
            isBacMode && average >= 7.0 -> "Session de Contrôle"
            isBacMode -> "Ajourné"
            else -> "Insuffisant (< 10)"
        }
        AppLanguage.EN -> when {
            average >= 18.0 -> "Excellent"
            average >= 16.0 -> "Very Good"
            average >= 14.0 -> "Good"
            average >= 12.0 -> "Fairly Good"
            average >= 10.0 -> "Pass"
            isBacMode && average >= 7.0 -> "Control Session"
            isBacMode -> "Failed"
            else -> "Below Pass (< 10)"
        }
        AppLanguage.AR -> when {
            average >= 18.0 -> "ممتاز"
            average >= 16.0 -> "حسن جداً"
            average >= 14.0 -> "حسن"
            average >= 12.0 -> "قريب من الحسن"
            average >= 10.0 -> "متوسط (ناجح)"
            isBacMode && average >= 7.0 -> "دورة المراقبة"
            isBacMode -> "مؤجل"
            else -> "دون المعدل (< 10)"
        }
    }

    fun formatGrade(value: Double?): String {
        if (value == null) return "--"
        val rounded = (value * 100.0).roundToInt() / 100.0
        return String.format(Locale.US, "%.2f", rounded)
    }

    fun formatCoeff(coeff: Double): String {
        return if (coeff % 1.0 == 0.0) coeff.toInt().toString() else coeff.toString()
    }
}
