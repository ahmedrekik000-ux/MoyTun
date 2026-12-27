package tn.tunimoyenne.app.data

import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.SectionCurriculum
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectDefinition
import tn.tunimoyenne.app.model.YearLevel

object TunisianCurriculum {

    private fun std(id: String, name: String, coeff: Double) =
        SubjectDefinition(id, name, coeff, FormulaMode.STANDARD)

    private fun oral(id: String, name: String, coeff: Double) =
        SubjectDefinition(id, name, coeff, FormulaMode.WITH_ORAL_OR_TP, extraLabel = "Oral")

    private fun tp(id: String, name: String, coeff: Double) =
        SubjectDefinition(id, name, coeff, FormulaMode.WITH_ORAL_OR_TP, extraLabel = "TP")

    private fun sport(id: String, name: String, coeff: Double, canDispense: Boolean = true) =
        SubjectDefinition(
            id = id,
            name = name,
            coefficient = coeff,
            defaultFormula = FormulaMode.STANDARD,
            isSport = canDispense
        )

    val allCurricula: List<SectionCurriculum> = listOf(
        // ==================== 1ÈRE ANNÉE (Tronc Commun - Total 22.5) ====================
        SectionCurriculum(
            year = YearLevel.FIRST,
            section = SectionType.TRONC_COMMUN,
            subjects = listOf(
                std("maths", "Mathématiques", 3.0),
                oral("arabe", "Arabe", 3.0),
                oral("francais", "Français", 2.5),
                tp("physique", "Sciences Physiques", 2.5),
                oral("anglais", "Anglais", 1.5),
                std("histoire", "Histoire", 1.5),
                std("geo", "Géographie", 1.5),
                tp("svt", "SVT", 1.5),
                tp("info", "Informatique", 1.5),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                tp("tech", "Technologie", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),

        // ==================== 2ÈME ANNÉE ====================
        SectionCurriculum(
            year = YearLevel.SECOND,
            section = SectionType.SCIENCES,
            subjects = listOf(
                std("maths", "Mathématiques", 4.0),
                tp("physique", "Sciences Physiques", 4.0),
                tp("svt", "SVT", 2.0),
                tp("tech", "Technologie", 2.0),
                oral("arabe", "Arabe", 2.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                tp("info", "Informatique", 1.5),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.SECOND,
            section = SectionType.ECO_SERVICES,
            subjects = listOf(
                std("eco", "Économie", 3.0),
                std("gestion", "Gestion", 3.0),
                std("maths", "Mathématiques", 2.5),
                oral("arabe", "Arabe", 2.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                tp("physique", "Sciences Physiques", 2.0),
                std("histoire", "Histoire", 1.5),
                std("geo", "Géographie", 1.5),
                tp("svt", "SVT", 1.0),
                tp("info", "Informatique", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.SECOND,
            section = SectionType.INFO,
            subjects = listOf(
                std("maths", "Mathématiques", 4.0),
                tp("physique", "Sciences Physiques", 4.0),
                tp("info", "Informatique", 3.0),
                tp("tech", "Technologie", 2.0),
                oral("arabe", "Arabe", 2.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                tp("svt", "SVT", 2.0),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.SECOND,
            section = SectionType.LETTRES,
            subjects = listOf(
                oral("arabe", "Arabe", 4.0),
                oral("francais", "Français", 4.0),
                oral("anglais", "Anglais", 3.0),
                std("histoire", "Histoire", 1.5),
                std("geo", "Géographie", 1.5),
                std("maths", "Mathématiques", 1.0),
                tp("svt", "SVT", 1.0),
                tp("info", "Informatique", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.SECOND,
            section = SectionType.SPORT,
            subjects = listOf(
                sport("spec_sport", "Spécialité Sportive", 3.0, canDispense = false),
                oral("arabe", "Arabe", 2.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                std("maths", "Mathématiques", 2.0),
                tp("physique", "Sciences Physiques", 2.0),
                tp("svt", "Sciences Biologiques (SVT)", 2.0),
                sport("sport_gen", "Éducation Physique Générale", 2.0, canDispense = false),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                tp("info", "Informatique", 1.0)
            )
        ),

        // ==================== 3ÈME ANNÉE ====================
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.MATHS,
            subjects = listOf(
                std("maths", "Mathématiques", 4.0),
                tp("physique", "Sciences Physiques", 4.0),
                oral("francais", "Français", 2.0),
                oral("arabe", "Arabe", 2.0),
                oral("anglais", "Anglais", 2.0),
                tp("svt", "SVT", 1.5),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("philo", "Philosophie", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.SCIENCES_EXP,
            subjects = listOf(
                tp("physique", "Sciences Physiques", 4.0),
                tp("svt", "SVT", 4.0),
                std("maths", "Mathématiques", 3.0),
                oral("francais", "Français", 2.0),
                oral("arabe", "Arabe", 2.0),
                oral("anglais", "Anglais", 2.0),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("philo", "Philosophie", 1.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.TECHNIQUE,
            subjects = listOf(
                tp("physique", "Sciences Physiques", 4.0),
                tp("tech", "Technologie", 4.0),
                std("maths", "Mathématiques", 3.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                oral("arabe", "Arabe", 1.0),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.INFO,
            subjects = listOf(
                tp("algo", "Algorithmique & Prog.", 3.0),
                tp("sti", "STI", 3.0),
                std("maths", "Mathématiques", 3.0),
                tp("physique", "Sciences Physiques", 3.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                oral("arabe", "Arabe", 1.0),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("philo", "Philosophie", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.ECO,
            subjects = listOf(
                std("eco", "Économie", 4.0),
                std("gestion", "Gestion", 4.0),
                std("maths", "Mathématiques", 2.5),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                oral("arabe", "Arabe", 2.0),
                std("geo", "Géographie", 2.0),
                std("histoire", "Histoire", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.LETTRES,
            subjects = listOf(
                oral("arabe", "Arabe", 4.0),
                oral("francais", "Français", 3.0),
                oral("anglais", "Anglais", 3.0),
                std("histoire", "Histoire", 1.5),
                std("geo", "Géographie", 1.5),
                std("pensee_isl", "Pensée Islamique", 1.0),
                std("civique", "Éducation Civique", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.THIRD,
            section = SectionType.SPORT,
            subjects = listOf(
                tp("bio", "Sciences Biologiques", 3.0),
                sport("spec_sport", "Spécialité Sportive", 3.0, canDispense = false),
                std("maths", "Mathématiques", 2.0),
                tp("physique", "Sciences Physiques", 2.0),
                sport("sport_gen", "Éducation Physique Générale", 2.0, canDispense = false),
                oral("arabe", "Arabe", 1.5),
                oral("francais", "Français", 1.5),
                oral("anglais", "Anglais", 1.5),
                std("histoire", "Histoire", 1.0),
                std("geo", "Géographie", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0)
            )
        ),

        // ==================== 4ÈME ANNÉE (BACCALAURÉAT) ====================
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.MATHS,
            subjects = listOf(
                std("maths", "Mathématiques", 4.0),
                tp("physique", "Sciences Physiques", 4.0),
                tp("svt", "SVT", 1.0),
                oral("francais", "Français", 1.0),
                oral("anglais", "Anglais", 1.0),
                oral("arabe", "Arabe", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.SCIENCES_EXP,
            subjects = listOf(
                tp("svt", "SVT", 4.0),
                tp("physique", "Sciences Physiques", 4.0),
                std("maths", "Mathématiques", 3.0),
                oral("francais", "Français", 1.0),
                oral("anglais", "Anglais", 1.0),
                oral("arabe", "Arabe", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.TECHNIQUE,
            subjects = listOf(
                std("maths", "Mathématiques", 3.0),
                tp("physique", "Sciences Physiques", 3.0),
                std("tech", "Technologie (Écrit)", 3.0),
                tp("tech_tp", "Technologie (TP)", 1.0),
                oral("francais", "Français", 1.0),
                oral("anglais", "Anglais", 1.0),
                oral("arabe", "Arabe", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.INFO,
            subjects = listOf(
                std("maths", "Mathématiques", 3.0),
                tp("algo", "Algorithmique & Prog.", 3.0),
                tp("sti", "STI", 3.0),
                tp("physique", "Sciences Physiques", 2.0),
                oral("francais", "Français", 1.0),
                oral("anglais", "Anglais", 1.0),
                oral("arabe", "Arabe", 1.0),
                std("philo", "Philosophie", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.ECO,
            subjects = listOf(
                std("eco", "Économie", 3.0),
                std("gestion", "Gestion", 3.0),
                std("maths", "Mathématiques", 2.0),
                std("hist_geo", "Histoire - Géographie", 2.0),
                oral("francais", "Français", 1.0),
                oral("anglais", "Anglais", 1.0),
                oral("arabe", "Arabe", 1.0),
                std("philo", "Philosophie", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.LETTRES,
            subjects = listOf(
                oral("arabe", "Arabe", 4.0),
                std("philo", "Philosophie", 4.0),
                std("hist_geo", "Histoire - Géographie", 3.0),
                oral("francais", "Français", 2.0),
                oral("anglais", "Anglais", 2.0),
                std("pensee_isl", "Pensée Islamique", 1.0),
                tp("info", "Informatique", 1.0),
                sport("sport", "Éducation Physique (Sport)", 1.0)
            )
        ),
        SectionCurriculum(
            year = YearLevel.FOURTH,
            section = SectionType.SPORT,
            subjects = listOf(
                tp("bio", "Sciences Biologiques", 3.0),
                sport("spec_pratique", "Spécialité Sport (Pratique)", 2.5, canDispense = false),
                oral("francais", "Français", 1.5),
                oral("anglais", "Anglais", 1.5),
                std("philo", "Philosophie", 1.5),
                std("maths", "Mathématiques", 1.0),
                tp("physique", "Sciences Physiques", 1.0),
                oral("arabe", "Arabe", 1.0),
                sport("sport_gen", "Éducation Physique Générale", 1.0, canDispense = false),
                std("spec_theorie", "Spécialité Sport (Théorie)", 0.5)
            )
        )
    )

    fun sectionsForYear(year: YearLevel): List<SectionType> =
        allCurricula.filter { it.year == year }.map { it.section }

    fun getCurriculum(year: YearLevel, section: SectionType): SectionCurriculum =
        allCurricula.firstOrNull { it.year == year && it.section == section }
            ?: allCurricula.first { it.year == year }
}
