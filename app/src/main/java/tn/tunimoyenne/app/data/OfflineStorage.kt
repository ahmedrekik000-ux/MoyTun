package tn.tunimoyenne.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.AppThemeMode
import tn.tunimoyenne.app.model.AverageHistoryEntry
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.OptionalSubjectState
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectGrades
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.TimetableSlot
import tn.tunimoyenne.app.model.YearLevel

class OfflineStorage(context: Context) {

    private val prefs = context.getSharedPreferences("tunimoyenne_offline_prefs", Context.MODE_PRIVATE)

    fun saveSelection(year: YearLevel, section: SectionType, term: Term, sportDispensed: Boolean) {
        prefs.edit()
            .putString(KEY_YEAR, year.id)
            .putString(KEY_SECTION, section.id)
            .putString(KEY_TERM, term.id)
            .putBoolean(KEY_SPORT_DISPENSED, sportDispensed)
            .apply()
    }

    fun loadYear(): YearLevel {
        val id = prefs.getString(KEY_YEAR, YearLevel.FOURTH.id)
        return YearLevel.entries.firstOrNull { it.id == id } ?: YearLevel.FOURTH
    }

    fun loadSection(year: YearLevel): SectionType {
        val id = prefs.getString(KEY_SECTION, null)
        val validSections = TunisianCurriculum.sectionsForYear(year)
        return validSections.firstOrNull { it.id == id } ?: validSections.first()
    }

    fun loadTerm(year: YearLevel): Term {
        val id = prefs.getString(KEY_TERM, Term.T1.id)
        val term = Term.entries.firstOrNull { it.id == id } ?: Term.T1
        return if (term == Term.BAC_EXAM && year != YearLevel.FOURTH) Term.T1 else term
    }

    fun loadSportDispensed(): Boolean = prefs.getBoolean(KEY_SPORT_DISPENSED, false)

    fun saveTermGrades(
        year: YearLevel,
        section: SectionType,
        term: Term,
        grades: Map<String, SubjectGrades>,
        optional: OptionalSubjectState
    ) {
        val root = JSONObject()
        val subjectsJson = JSONObject()
        for ((subjectId, g) in grades) {
            val obj = JSONObject().apply {
                put("dc1", g.dc1)
                put("dc2", g.dc2)
                put("extra", g.extra)
                put("ds", g.ds)
                put("direct", g.direct)
                put("formula", g.formulaOverride?.name ?: "")
            }
            subjectsJson.put(subjectId, obj)
        }
        root.put("subjects", subjectsJson)
        root.put("opt_enabled", optional.enabled)
        root.put("opt_name", optional.name)
        root.put("opt_grade", optional.grade)

        prefs.edit().putString(gradesKey(year, section, term), root.toString()).apply()
    }

    fun loadTermGrades(
        year: YearLevel,
        section: SectionType,
        term: Term
    ): Pair<Map<String, SubjectGrades>, OptionalSubjectState> {
        val raw = prefs.getString(gradesKey(year, section, term), null)
            ?: return emptyMap<String, SubjectGrades>() to OptionalSubjectState()

        return try {
            val root = JSONObject(raw)
            val subjectsJson = root.optJSONObject("subjects") ?: JSONObject()
            val map = mutableMapOf<String, SubjectGrades>()
            val keys = subjectsJson.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = subjectsJson.getJSONObject(id)
                val formulaStr = obj.optString("formula", "")
                val formula = FormulaMode.entries.firstOrNull { it.name == formulaStr }
                map[id] = SubjectGrades(
                    dc1 = obj.optString("dc1", ""),
                    dc2 = obj.optString("dc2", ""),
                    extra = obj.optString("extra", ""),
                    ds = obj.optString("ds", ""),
                    direct = obj.optString("direct", ""),
                    formulaOverride = formula
                )
            }
            val optional = OptionalSubjectState(
                enabled = root.optBoolean("opt_enabled", false),
                name = root.optString("opt_name", "Matière Optionnelle"),
                grade = root.optString("opt_grade", "")
            )
            map to optional
        } catch (_: Exception) {
            emptyMap<String, SubjectGrades>() to OptionalSubjectState()
        }
    }

    fun clearTermGrades(year: YearLevel, section: SectionType, term: Term) {
        prefs.edit().remove(gradesKey(year, section, term)).apply()
    }

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
    }

    fun loadThemeMode(): AppThemeMode {
        val id = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.id)
        return AppThemeMode.entries.firstOrNull { it.id == id } ?: AppThemeMode.SYSTEM
    }

    fun saveLanguage(lang: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, lang.id).apply()
    }

    fun loadLanguage(): AppLanguage {
        val id = prefs.getString(KEY_LANGUAGE, AppLanguage.FR.id)
        return AppLanguage.entries.firstOrNull { it.id == id } ?: AppLanguage.FR
    }

    fun saveHistory(entries: List<AverageHistoryEntry>) {
        val arr = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("ts", entry.timestampMillis)
                put("year", entry.year.id)
                put("section", entry.section.id)
                put("term", entry.term.id)
                put("avg", entry.average)
                put("pts", entry.totalPoints)
                put("activeCoeff", entry.activeCoeffSum)
                put("fullCoeff", entry.fullCoeffSum)
                put("mention", entry.mention)
                put("note", entry.note)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadHistory(): List<AverageHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<AverageHistoryEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val year = YearLevel.entries.firstOrNull { it.id == obj.optString("year") } ?: continue
                val section = SectionType.entries.firstOrNull { it.id == obj.optString("section") } ?: continue
                val term = Term.entries.firstOrNull { it.id == obj.optString("term") } ?: continue
                list.add(
                    AverageHistoryEntry(
                        id = obj.optString("id"),
                        timestampMillis = obj.optLong("ts"),
                        year = year,
                        section = section,
                        term = term,
                        average = obj.optDouble("avg"),
                        totalPoints = obj.optDouble("pts"),
                        activeCoeffSum = obj.optDouble("activeCoeff"),
                        fullCoeffSum = obj.optDouble("fullCoeff"),
                        mention = obj.optString("mention"),
                        note = obj.optString("note", "")
                    )
                )
            }
            list.sortedByDescending { it.timestampMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun gradesKey(year: YearLevel, section: SectionType, term: Term): String =
        "grades_${year.id}_${section.id}_${term.id}"

    fun saveTimetable(slots: List<TimetableSlot>) {
        val arr = JSONArray()
        for (slot in slots) {
            val obj = JSONObject().apply {
                put("id", slot.id)
                put("day", slot.day.index)
                put("start", slot.startTime)
                put("end", slot.endTime)
                put("subject", slot.subjectName)
                put("room", slot.room)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_TIMETABLE, arr.toString()).apply()
    }

    fun loadTimetable(): List<TimetableSlot> {
        val raw = prefs.getString(KEY_TIMETABLE, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<TimetableSlot>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val day = DayOfWeekTn.entries.firstOrNull { it.index == obj.optInt("day") } ?: continue
                list.add(
                    TimetableSlot(
                        id = obj.optString("id"),
                        day = day,
                        startTime = obj.optString("start", "08:00"),
                        endTime = obj.optString("end", "10:00"),
                        subjectName = obj.optString("subject", ""),
                        room = obj.optString("room", "")
                    )
                )
            }
            list.sortedWith(compareBy({ it.day.index }, { it.startTime }))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearTimetable() {
        prefs.edit().remove(KEY_TIMETABLE).apply()
    }

    fun saveCompletedLessons(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_LESSONS, ids.toSet()).apply()
    }

    fun loadCompletedLessons(): Set<String> {
        return prefs.getStringSet(KEY_COMPLETED_LESSONS, emptySet())?.toSet() ?: emptySet()
    }

    companion object {
        private const val KEY_YEAR = "selected_year"
        private const val KEY_SECTION = "selected_section"
        private const val KEY_TERM = "selected_term"
        private const val KEY_SPORT_DISPENSED = "sport_dispensed"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_HISTORY = "average_history"
        private const val KEY_TIMETABLE = "weekly_timetable"
        private const val KEY_COMPLETED_LESSONS = "completed_program_lessons"
    }
}
