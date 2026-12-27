package tn.tunimoyenne.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tn.tunimoyenne.app.data.OfflineStorage
import tn.tunimoyenne.app.data.TunisianCurriculum
import tn.tunimoyenne.app.logic.AnnualResult
import tn.tunimoyenne.app.logic.GradeCalculator
import tn.tunimoyenne.app.logic.TermResult
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.AppTab
import tn.tunimoyenne.app.model.AppThemeMode
import tn.tunimoyenne.app.model.AverageHistoryEntry
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.OptionalSubjectState
import tn.tunimoyenne.app.model.SectionCurriculum
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectGrades
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.TimetableSlot
import tn.tunimoyenne.app.model.YearLevel
import java.util.UUID

data class MainUiState(
    val activeTab: AppTab = AppTab.GRADES,
    val selectedYear: YearLevel = YearLevel.FOURTH,
    val availableSections: List<SectionType> = emptyList(),
    val selectedSection: SectionType = SectionType.MATHS,
    val selectedTerm: Term = Term.T1,
    val sportDispensed: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.FR,
    val history: List<AverageHistoryEntry> = emptyList(),
    val timetable: List<TimetableSlot> = emptyList(),
    val completedLessons: Set<String> = emptySet(),
    val curriculum: SectionCurriculum = TunisianCurriculum.getCurriculum(YearLevel.FOURTH, SectionType.MATHS),
    val gradesMap: Map<String, SubjectGrades> = emptyMap(),
    val optionalSubject: OptionalSubjectState = OptionalSubjectState(),
    val termResult: TermResult = TermResult(null, 0.0, 0.0, 0.0, 0, 0, 0.0),
    val t1Average: Double? = null,
    val t2Average: Double? = null,
    val t3Average: Double? = null,
    val annualResult: AnnualResult = AnnualResult(null, true)
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = OfflineStorage(application.applicationContext)

    // In-memory cache of T1/T2/T3 grades for the active year & section so keystrokes don't re-parse JSON
    private var cachedYear: YearLevel? = null
    private var cachedSection: SectionType? = null
    private val cachedTermData = mutableMapOf<Term, Pair<Map<String, SubjectGrades>, OptionalSubjectState>>()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val year = storage.loadYear()
        val section = storage.loadSection(year)
        val term = storage.loadTerm(year)
        val dispensed = storage.loadSportDispensed()
        val theme = storage.loadThemeMode()
        val lang = storage.loadLanguage()
        val history = storage.loadHistory()
        val timetable = storage.loadTimetable()
        val completedLessons = storage.loadCompletedLessons()
        loadState(year, section, term, dispensed, theme, lang, history, timetable, completedLessons)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectYear(year: YearLevel) {
        val validSections = TunisianCurriculum.sectionsForYear(year)
        val currentSection = _uiState.value.selectedSection
        val nextSection = if (currentSection in validSections) currentSection else validSections.first()
        val currentTerm = _uiState.value.selectedTerm
        val nextTerm = if (currentTerm == Term.BAC_EXAM && year != YearLevel.FOURTH) Term.T1 else currentTerm
        loadState(year, nextSection, nextTerm, _uiState.value.sportDispensed)
    }

    fun selectSection(section: SectionType) {
        val s = _uiState.value
        loadState(s.selectedYear, section, s.selectedTerm, s.sportDispensed)
    }

    fun selectTerm(term: Term) {
        val s = _uiState.value
        loadState(s.selectedYear, s.selectedSection, term, s.sportDispensed)
    }

    fun setSportDispensed(dispensed: Boolean) {
        val s = _uiState.value
        storage.saveSelection(s.selectedYear, s.selectedSection, s.selectedTerm, dispensed)
        _uiState.update { state ->
            recompute(state.copy(sportDispensed = dispensed))
        }
    }

    fun updateSubjectGrades(subjectId: String, updater: (SubjectGrades) -> SubjectGrades) {
        val current = _uiState.value
        val existing = current.gradesMap[subjectId] ?: SubjectGrades()
        val updated = updater(existing)
        val nextMap = current.gradesMap.toMutableMap().apply {
            put(subjectId, updated)
        }
        storage.saveTermGrades(
            current.selectedYear,
            current.selectedSection,
            current.selectedTerm,
            nextMap,
            current.optionalSubject
        )
        if (current.selectedTerm in listOf(Term.T1, Term.T2, Term.T3)) {
            cachedTermData[current.selectedTerm] = nextMap to current.optionalSubject
        }
        _uiState.update { state ->
            recompute(state.copy(gradesMap = nextMap))
        }
    }

    fun setSubjectFormula(subjectId: String, mode: FormulaMode) {
        updateSubjectGrades(subjectId) { it.copy(formulaOverride = mode) }
    }

    fun updateOptionalSubject(updater: (OptionalSubjectState) -> OptionalSubjectState) {
        val current = _uiState.value
        val updated = updater(current.optionalSubject)
        storage.saveTermGrades(
            current.selectedYear,
            current.selectedSection,
            current.selectedTerm,
            current.gradesMap,
            updated
        )
        if (current.selectedTerm in listOf(Term.T1, Term.T2, Term.T3)) {
            cachedTermData[current.selectedTerm] = current.gradesMap to updated
        }
        _uiState.update { state ->
            recompute(state.copy(optionalSubject = updated))
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        storage.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setLanguage(lang: AppLanguage) {
        storage.saveLanguage(lang)
        _uiState.update { it.copy(language = lang) }
    }

    fun saveCurrentToHistory(note: String = ""): Boolean {
        val s = _uiState.value
        val isAnnual = s.selectedTerm == Term.ANNUAL
        val isBac = s.selectedTerm == Term.BAC_EXAM
        val avg = if (isAnnual) s.annualResult.average else s.termResult.average
        if (avg == null) return false

        val entry = AverageHistoryEntry(
            id = UUID.randomUUID().toString(),
            timestampMillis = System.currentTimeMillis(),
            year = s.selectedYear,
            section = s.selectedSection,
            term = s.selectedTerm,
            average = avg,
            totalPoints = if (isAnnual) 0.0 else s.termResult.totalPoints,
            activeCoeffSum = if (isAnnual) 0.0 else s.termResult.activeCoeffSum,
            fullCoeffSum = if (isAnnual) 0.0 else s.termResult.fullCoeffSum,
            mention = GradeCalculator.getMention(avg, isBac, s.language),
            note = note.trim()
        )
        val updated = listOf(entry) + s.history
        storage.saveHistory(updated)
        _uiState.update { it.copy(history = updated) }
        return true
    }

    fun deleteHistoryEntry(id: String) {
        val updated = _uiState.value.history.filterNot { it.id == id }
        storage.saveHistory(updated)
        _uiState.update { it.copy(history = updated) }
    }

    fun clearHistory() {
        storage.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun addTimetableSlot(
        day: DayOfWeekTn,
        startTime: String,
        endTime: String,
        subjectName: String,
        room: String
    ) {
        val slot = TimetableSlot(
            id = UUID.randomUUID().toString(),
            day = day,
            startTime = startTime.trim(),
            endTime = endTime.trim(),
            subjectName = subjectName.trim(),
            room = room.trim()
        )
        val updated = (_uiState.value.timetable + slot)
            .sortedWith(compareBy({ it.day.index }, { it.startTime }))
        storage.saveTimetable(updated)
        _uiState.update { it.copy(timetable = updated) }
    }

    fun updateTimetableSlot(updatedSlot: TimetableSlot) {
        val updated = _uiState.value.timetable
            .map { if (it.id == updatedSlot.id) updatedSlot else it }
            .sortedWith(compareBy({ it.day.index }, { it.startTime }))
        storage.saveTimetable(updated)
        _uiState.update { it.copy(timetable = updated) }
    }

    fun deleteTimetableSlot(id: String) {
        val updated = _uiState.value.timetable.filterNot { it.id == id }
        storage.saveTimetable(updated)
        _uiState.update { it.copy(timetable = updated) }
    }

    fun clearTimetableDay(day: DayOfWeekTn) {
        val updated = _uiState.value.timetable.filterNot { it.day == day }
        storage.saveTimetable(updated)
        _uiState.update { it.copy(timetable = updated) }
    }

    fun importTimetableSlots(slots: List<TimetableSlot>, replaceExisting: Boolean) {
        val base = if (replaceExisting) emptyList() else _uiState.value.timetable
        val updated = (base + slots).sortedWith(compareBy({ it.day.index }, { it.startTime }))
        storage.saveTimetable(updated)
        _uiState.update { it.copy(timetable = updated) }
    }

    fun clearTimetable() {
        storage.clearTimetable()
        _uiState.update { it.copy(timetable = emptyList()) }
    }

    fun toggleProgramLesson(lessonId: String) {
        val current = _uiState.value.completedLessons
        val updated = if (lessonId in current) current - lessonId else current + lessonId
        storage.saveCompletedLessons(updated)
        _uiState.update { it.copy(completedLessons = updated) }
    }

    fun setProgramLessonsCompleted(lessonIds: List<String>, completed: Boolean) {
        val current = _uiState.value.completedLessons
        val updated = if (completed) current + lessonIds else current - lessonIds.toSet()
        storage.saveCompletedLessons(updated)
        _uiState.update { it.copy(completedLessons = updated) }
    }

    fun resetCurrentTerm() {
        val s = _uiState.value
        if (s.selectedTerm == Term.ANNUAL) return
        storage.clearTermGrades(s.selectedYear, s.selectedSection, s.selectedTerm)
        if (s.selectedTerm in listOf(Term.T1, Term.T2, Term.T3)) {
            cachedTermData[s.selectedTerm] = emptyMap<String, SubjectGrades>() to OptionalSubjectState()
        }
        _uiState.update { state ->
            recompute(state.copy(gradesMap = emptyMap(), optionalSubject = OptionalSubjectState()))
        }
    }

    private fun ensureCacheLoaded(year: YearLevel, section: SectionType) {
        if (cachedYear != year || cachedSection != section) {
            cachedYear = year
            cachedSection = section
            cachedTermData.clear()
            for (t in listOf(Term.T1, Term.T2, Term.T3)) {
                cachedTermData[t] = storage.loadTermGrades(year, section, t)
            }
        }
    }

    private fun loadState(
        year: YearLevel,
        section: SectionType,
        term: Term,
        sportDispensed: Boolean,
        themeMode: AppThemeMode = _uiState.value.themeMode,
        language: AppLanguage = _uiState.value.language,
        history: List<AverageHistoryEntry> = _uiState.value.history,
        timetable: List<TimetableSlot> = _uiState.value.timetable,
        completedLessons: Set<String> = _uiState.value.completedLessons
    ) {
        storage.saveSelection(year, section, term, sportDispensed)
        val curriculum = TunisianCurriculum.getCurriculum(year, section)
        val availableSections = TunisianCurriculum.sectionsForYear(year)
        ensureCacheLoaded(year, curriculum.section)

        val (gradesMap, optional) = when (term) {
            Term.ANNUAL -> emptyMap<String, SubjectGrades>() to OptionalSubjectState()
            Term.T1, Term.T2, Term.T3 -> cachedTermData[term] ?: (emptyMap<String, SubjectGrades>() to OptionalSubjectState())
            Term.BAC_EXAM -> storage.loadTermGrades(year, curriculum.section, term)
        }

        val state = MainUiState(
            activeTab = _uiState.value.activeTab,
            selectedYear = year,
            availableSections = availableSections,
            selectedSection = curriculum.section,
            selectedTerm = term,
            sportDispensed = sportDispensed,
            themeMode = themeMode,
            language = language,
            history = history,
            timetable = timetable,
            completedLessons = completedLessons,
            curriculum = curriculum,
            gradesMap = gradesMap,
            optionalSubject = optional
        )
        _uiState.value = recompute(state)
    }

    private fun recompute(state: MainUiState): MainUiState {
        ensureCacheLoaded(state.selectedYear, state.selectedSection)
        val isBacMode = state.selectedTerm == Term.BAC_EXAM
        val activeSubjects = state.curriculum.subjects.filter { !(state.sportDispensed && it.isSport) }
        val termResult = if (state.selectedTerm == Term.ANNUAL) {
            TermResult(
                average = null,
                totalPoints = 0.0,
                activeCoeffSum = 0.0,
                fullCoeffSum = activeSubjects.sumOf { it.coefficient },
                completedCount = 0,
                totalCount = activeSubjects.size,
                optionalBonus = 0.0
            )
        } else {
            GradeCalculator.computeTermResult(
                curriculum = state.curriculum,
                gradesMap = state.gradesMap,
                optionalSubject = state.optionalSubject,
                sportDispensed = state.sportDispensed,
                isBacMode = isBacMode
            )
        }

        fun avgFor(term: Term): Double? {
            val (g, opt) = if (state.selectedTerm == term) {
                state.gradesMap to state.optionalSubject
            } else {
                cachedTermData[term] ?: (emptyMap<String, SubjectGrades>() to OptionalSubjectState())
            }
            return GradeCalculator.computeTermResult(
                curriculum = state.curriculum,
                gradesMap = g,
                optionalSubject = opt,
                sportDispensed = state.sportDispensed,
                isBacMode = false
            ).average
        }

        val t1 = avgFor(Term.T1)
        val t2 = avgFor(Term.T2)
        val t3 = avgFor(Term.T3)
        val annual = GradeCalculator.computeAnnualAverage(t1, t2, t3)

        return state.copy(
            termResult = termResult,
            t1Average = t1,
            t2Average = t2,
            t3Average = t3,
            annualResult = annual
        )
    }
}
