package tn.tunimoyenne.app.model

enum class YearLevel(val id: String, val label: String, val shortLabel: String) {
    FIRST("1ere", "1ère Année", "1ère"),
    SECOND("2eme", "2ème Année", "2ème"),
    THIRD("3eme", "3ème Année", "3ème"),
    FOURTH("4eme", "4ème Année (Bac)", "4ème Bac")
}

enum class SectionType(val id: String, val label: String, val shortLabel: String) {
    TRONC_COMMUN("tronc_commun", "Tronc Commun", "Tronc Commun"),
    SCIENCES("sciences", "Sciences", "Sciences"),
    SCIENCES_EXP("sciences_exp", "Sciences Expérimentales", "Sc. Exp"),
    MATHS("maths", "Mathématiques", "Maths"),
    TECHNIQUE("technique", "Sciences Techniques", "Technique"),
    INFO("info", "Sciences de l'Informatique", "Info"),
    ECO("eco", "Économie & Gestion", "Éco"),
    ECO_SERVICES("eco_services", "Économie & Services", "Éco & Serv."),
    LETTRES("lettres", "Lettres", "Lettres"),
    SPORT("sport", "Sport", "Sport")
}

/**
 * Defines how a subject's trimester average is calculated.
 * - STANDARD: (avg(DC1, DC2) + 2 * DS) / 3
 * - WITH_ORAL_OR_TP: (Oral/TP + avg(DC1, DC2) + 2 * DS) / 4
 * - DIRECT: User enters the subject average directly (0..20)
 */
enum class FormulaMode(val label: String) {
    STANDARD("Contrôle + 2×Synthèse"),
    WITH_ORAL_OR_TP("TP/Oral + Contrôle + 2×Synthèse"),
    DIRECT("Moyenne directe")
}

enum class Term(val id: String, val label: String, val shortLabel: String) {
    T1("T1", "1er Trimestre", "T1"),
    T2("T2", "2ème Trimestre", "T2"),
    T3("T3", "3ème Trimestre", "T3"),
    ANNUAL("ANNUAL", "Moyenne Annuelle", "Annuelle"),
    BAC_EXAM("BAC", "Simulateur Bac", "Bac")
}

data class SubjectDefinition(
    val id: String,
    val name: String,
    val coefficient: Double,
    val defaultFormula: FormulaMode,
    val extraLabel: String = "Oral / TP",
    val isSport: Boolean = false
)

data class SectionCurriculum(
    val year: YearLevel,
    val section: SectionType,
    val subjects: List<SubjectDefinition>
) {
    val totalCoefficient: Double
        get() = subjects.sumOf { it.coefficient }
}

data class SubjectGrades(
    val dc1: String = "",
    val dc2: String = "",
    val extra: String = "", // Oral or TP
    val ds: String = "",    // Devoir de synthèse
    val direct: String = "",
    val formulaOverride: FormulaMode? = null
)

data class OptionalSubjectState(
    val enabled: Boolean = false,
    val name: String = "Matière Optionnelle",
    val grade: String = ""
)

enum class AppThemeMode(val id: String, val label: String) {
    SYSTEM("system", "Système"),
    LIGHT("light", "Clair"),
    DARK("dark", "Sombre")
}

enum class AppLanguage(val id: String, val label: String) {
    FR("fr", "Français"),
    EN("en", "English"),
    AR("ar", "العربية")
}

data class AverageHistoryEntry(
    val id: String,
    val timestampMillis: Long,
    val year: YearLevel,
    val section: SectionType,
    val term: Term,
    val average: Double,
    val totalPoints: Double,
    val activeCoeffSum: Double,
    val fullCoeffSum: Double,
    val mention: String,
    val note: String = ""
)

enum class AppTab(val label: String) {
    GRADES("Moyennes"),
    PROGRAM("Programme"),
    CALENDAR("Calendrier"),
    TIMETABLE("Emploi")
}

enum class DayOfWeekTn(val index: Int, val label: String, val shortLabel: String) {
    LUNDI(1, "Lundi", "Lun"),
    MARDI(2, "Mardi", "Mar"),
    MERCREDI(3, "Mercredi", "Mer"),
    JEUDI(4, "Jeudi", "Jeu"),
    VENDREDI(5, "Vendredi", "Ven"),
    SAMEDI(6, "Samedi", "Sam")
}

data class TimetableSlot(
    val id: String,
    val day: DayOfWeekTn,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val room: String = ""
)

data class ProgramLesson(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val summary: String = "",
    val isRtl: Boolean = false
)

data class SubjectProgram(
    val subjectId: String,
    val subjectName: String,
    val lessons: List<ProgramLesson>
)
