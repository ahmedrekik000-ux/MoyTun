package tn.tunimoyenne.app.ui

import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.AppThemeMode
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.YearLevel

data class AppStrings(
    val tabGrades: String,
    val tabProgram: String,
    val tabCalendar: String,
    val tabTimetable: String,
    val save: String,
    val savedMsg: String,
    val enterGradeFirst: String,
    val subjectsLabel: String,
    val coeffsLabel: String,
    val ptsLabel: String,
    val bonusLabel: String,
    val sportDispensed: String,
    val sportDispensedSub: String,
    val optionalSubject: String,
    val optionalSubjectSub: String,
    val optionalNameHint: String,
    val gradeHint: String,
    val dc1: String,
    val dc2: String,
    val synthese: String,
    val directAvg: String,
    val bacGrade: String,
    val targetSynthese: String,
    val historyTitle: String,
    val historyEmpty: String,
    val historyEmptySub: String,
    val historyNoteHint: String,
    val saveHistoryTitle: String,
    val clearAll: String,
    val resetTitle: String,
    val resetBtn: String,
    val cancelBtn: String,
    val annualEstimate: String,
    val annualOfficial: String,
    val annualFormula: String,
    val saveToHistory: String,
    val tapToEdit: String,
    val weeklySchedule: String,
    val weeklyScheduleSub: String,
    val photoBtn: String,
    val galleryBtn: String,
    val addCourseBtn: String,
    val scanningMsg: String,
    val noCourseForDay: String,
    val noCourseDetected: String,
    val ocrErrorPrefix: String,
    val ocrDetectedSuffix: String,
    val ocrReplace: String,
    val ocrImportedSuffix: String,
    val ocrAddedSuffix: String,
    val cameraUnavailable: String,
    val addCourseTitle: String,
    val editCourseTitle: String,
    val quickSubjectsLabel: String,
    val quickTimeLabel: String,
    val durationLabel: String,
    val startHint: String,
    val endHint: String,
    val subjectHint: String,
    val roomHint: String,
    val quickRooms: List<String>,
    val addBtn: String,
    val addAndNextBtn: String,
    val updateBtn: String,
    val deleteBtn: String,
    val duplicateBtn: String,
    val duplicateTitle: String,
    val duplicatedMsg: String,
    val clearDayBtn: String,
    val slotAddedMsg: String,
    val slotUpdatedMsg: String,
    val holidaysTitle: String,
    val editSchedule: String,
    val holidayLabel: String,
    val religiousLabel: String,
    val vacationLabel: String,
    val milestoneLabel: String,
    val restSunday: String,
    val sundayLabel: String,
    val noClassDay: String,
    val themePrefix: String,
    val coeffPrefix: String,
    val programTitle: String,
    val lessonsLabel: String,
    val lessonsCompletedLabel: String,
    val checkAll: String,
    val uncheckAll: String,
    val programDisclaimer: String,
    val directFormulaShort: String,
    val lessonSummaryLabel: String,
    val pickSubjectHint: String,
    val ocrTapToPickHint: String
)

fun appStrings(lang: AppLanguage): AppStrings = when (lang) {
    AppLanguage.FR -> AppStrings(
        tabGrades = "Moyennes",
        tabProgram = "Programme",
        tabCalendar = "Calendrier",
        tabTimetable = "Emploi",
        save = "Sauvegarder",
        savedMsg = "Moyenne enregistrée",
        enterGradeFirst = "Saisissez au moins une matière",
        subjectsLabel = "Matières",
        coeffsLabel = "Coeffs",
        ptsLabel = "Pts",
        bonusLabel = "pts bonus",
        sportDispensed = "Dispensé(e) de Sport",
        sportDispensedSub = "Exclut le coeff de Sport",
        optionalSubject = "Matière Optionnelle",
        optionalSubjectSub = "Bonus = points > 10/20",
        optionalNameHint = "Nom (ex: Espagnol)",
        gradeHint = "Note /20",
        dc1 = "DC 1",
        dc2 = "DC 2",
        synthese = "Synthèse ×2",
        directAvg = "Moyenne /20",
        bacGrade = "Note Bac /20",
        targetSynthese = "Objectif Synthèse",
        historyTitle = "Historique",
        historyEmpty = "Aucune moyenne sauvegardée",
        historyEmptySub = "Appuyez sur « Sauvegarder » pour garder une trace.",
        historyNoteHint = "Note (opt., ex: Avant DS2)",
        saveHistoryTitle = "Enregistrer la moyenne",
        clearAll = "Tout effacer",
        resetTitle = "Réinitialiser les notes ?",
        resetBtn = "Effacer",
        cancelBtn = "Annuler",
        annualEstimate = "Annuelle (Estimation)",
        annualOfficial = "Moyenne Annuelle",
        annualFormula = "(T1 + 2×T2 + 2×T3) ÷ 5",
        saveToHistory = "Enregistrer",
        tapToEdit = "Appuyer pour modifier",
        weeklySchedule = "Emploi de la semaine",
        weeklyScheduleSub = "Scannez votre tableau papier (AR/FR) ou ajoutez vos cours en 1 clic.",
        photoBtn = "Photo",
        galleryBtn = "Galerie",
        addCourseBtn = "Cours",
        scanningMsg = "Analyse du tableau (AR/FR)...",
        noCourseForDay = "Aucun cours pour",
        noCourseDetected = "Aucun cours détecté. Cadrez bien le tableau et essayez une photo plus nette.",
        ocrErrorPrefix = "Erreur",
        ocrDetectedSuffix = "cours détecté(s)",
        ocrReplace = "Remplacer",
        ocrImportedSuffix = "cours importés",
        ocrAddedSuffix = "cours ajoutés",
        cameraUnavailable = "Appareil photo indisponible",
        addCourseTitle = "Ajout rapide",
        editCourseTitle = "Modifier le cours",
        quickSubjectsLabel = "Matières (1 clic)",
        quickTimeLabel = "Heure de début",
        durationLabel = "Durée",
        startHint = "Début",
        endHint = "Fin",
        subjectHint = "Matière",
        roomHint = "Salle (opt.)",
        quickRooms = listOf("Salle", "Labo", "Info", "Terrain"),
        addBtn = "Ajouter",
        addAndNextBtn = "Ajouter & suivant",
        updateBtn = "Enregistrer",
        deleteBtn = "Supprimer",
        duplicateBtn = "Copier vers…",
        duplicateTitle = "Copier ce cours vers",
        duplicatedMsg = "Cours copié",
        clearDayBtn = "Vider la journée",
        slotAddedMsg = "Cours ajouté",
        slotUpdatedMsg = "Cours mis à jour",
        holidaysTitle = "Jours fériés & Vacances",
        editSchedule = "Modifier",
        holidayLabel = "Férié",
        religiousLabel = "Religieux*",
        vacationLabel = "Vacances",
        milestoneLabel = "Date clé",
        restSunday = "Repos (Dimanche)",
        sundayLabel = "Dimanche",
        noClassDay = "Aucun cours prévu.",
        themePrefix = "Thème",
        coeffPrefix = "Coeff",
        programTitle = "Programme scolaire",
        lessonsLabel = "chapitres",
        lessonsCompletedLabel = "chapitres révisés",
        checkAll = "Tout cocher",
        uncheckAll = "Tout décocher",
        programDisclaimer = "* Repères de progression pédagogique tunisienne (l'ordre exact peut varier selon l'enseignant).",
        directFormulaShort = "Direct",
        lessonSummaryLabel = "Résumé du cours",
        pickSubjectHint = "Choisir matière",
        ocrTapToPickHint = "Appuyez sur un créneau pour choisir ou corriger la matière."
    )

    AppLanguage.EN -> AppStrings(
        tabGrades = "Grades",
        tabProgram = "Program",
        tabCalendar = "Calendar",
        tabTimetable = "Schedule",
        save = "Save",
        savedMsg = "Average saved to history",
        enterGradeFirst = "Enter at least one subject first",
        subjectsLabel = "Subjects",
        coeffsLabel = "Coeffs",
        ptsLabel = "Pts",
        bonusLabel = "bonus pts",
        sportDispensed = "Sport Exempt",
        sportDispensedSub = "Excludes Sport coefficient",
        optionalSubject = "Optional Subject",
        optionalSubjectSub = "Bonus = points above 10/20",
        optionalNameHint = "Name (e.g. Spanish)",
        gradeHint = "Grade /20",
        dc1 = "Test 1",
        dc2 = "Test 2",
        synthese = "Exam ×2",
        directAvg = "Average /20",
        bacGrade = "Bac Grade /20",
        targetSynthese = "Target Exam",
        historyTitle = "History",
        historyEmpty = "No saved averages yet",
        historyEmptySub = "Tap « Save » on the summary card to keep a record.",
        historyNoteHint = "Note (opt., e.g. Before Exam 2)",
        saveHistoryTitle = "Save Average",
        clearAll = "Clear all",
        resetTitle = "Reset grades?",
        resetBtn = "Clear",
        cancelBtn = "Cancel",
        annualEstimate = "Annual (Estimate)",
        annualOfficial = "Annual Average",
        annualFormula = "(T1 + 2×T2 + 2×T3) ÷ 5",
        saveToHistory = "Save to history",
        tapToEdit = "Tap to edit",
        weeklySchedule = "Weekly Schedule",
        weeklyScheduleSub = "Scan your paper grid (AR/FR) or tap to add classes fast.",
        photoBtn = "Camera",
        galleryBtn = "Gallery",
        addCourseBtn = "Class",
        scanningMsg = "Scanning timetable grid...",
        noCourseForDay = "No classes for",
        noCourseDetected = "No classes detected. Crop closely to the grid and try a clearer photo.",
        ocrErrorPrefix = "Error",
        ocrDetectedSuffix = "class(es) detected",
        ocrReplace = "Replace",
        ocrImportedSuffix = "classes imported",
        ocrAddedSuffix = "classes added",
        cameraUnavailable = "Camera unavailable",
        addCourseTitle = "Quick add",
        editCourseTitle = "Edit class",
        quickSubjectsLabel = "Subjects (1 tap)",
        quickTimeLabel = "Start time",
        durationLabel = "Duration",
        startHint = "Start",
        endHint = "End",
        subjectHint = "Subject",
        roomHint = "Room (opt.)",
        quickRooms = listOf("Room", "Lab", "IT Lab", "Field"),
        addBtn = "Add",
        addAndNextBtn = "Add & next",
        updateBtn = "Save",
        deleteBtn = "Delete",
        duplicateBtn = "Copy to…",
        duplicateTitle = "Copy class to",
        duplicatedMsg = "Class copied",
        clearDayBtn = "Clear day",
        slotAddedMsg = "Class added",
        slotUpdatedMsg = "Class updated",
        holidaysTitle = "Holidays & Vacations",
        editSchedule = "Edit",
        holidayLabel = "Holiday",
        religiousLabel = "Lunar*",
        vacationLabel = "Vacation",
        milestoneLabel = "Key date",
        restSunday = "Weekend (Sunday)",
        sundayLabel = "Sunday",
        noClassDay = "No classes scheduled.",
        themePrefix = "Theme",
        coeffPrefix = "Coeff",
        programTitle = "School Program",
        lessonsLabel = "lessons",
        lessonsCompletedLabel = "lessons revised",
        checkAll = "Check all",
        uncheckAll = "Uncheck all",
        programDisclaimer = "* Tunisian pedagogical progression guide (exact pacing may vary by teacher).",
        directFormulaShort = "Direct",
        lessonSummaryLabel = "Lesson summary",
        pickSubjectHint = "Pick subject",
        ocrTapToPickHint = "Tap any slot to pick or fix its subject."
    )

    AppLanguage.AR -> AppStrings(
        tabGrades = "المعدلات",
        tabProgram = "البرنامج",
        tabCalendar = "الرزنامة",
        tabTimetable = "الأوقات",
        save = "حفظ",
        savedMsg = "تم حفظ المعدل في السجل",
        enterGradeFirst = "أدخل عدداً في مادة واحدة على الأقل",
        subjectsLabel = "المواد",
        coeffsLabel = "الضوارب",
        ptsLabel = "النقاط",
        bonusLabel = "نقاط إضافية",
        sportDispensed = "إعفاء من الرياضة",
        sportDispensedSub = "يُستثنى ضارب التربية البدنية",
        optionalSubject = "مادة اختيارية",
        optionalSubjectSub = "الامتياز = النقاط فوق 10/20",
        optionalNameHint = "الاسم (مثال: إسبانية)",
        gradeHint = "العدد /20",
        dc1 = "مراقبة 1",
        dc2 = "مراقبة 2",
        synthese = "تأليفي ×2",
        directAvg = "المعدل /20",
        bacGrade = "عدد البكالوريا /20",
        targetSynthese = "الهدف في التأليفي",
        historyTitle = "السجل",
        historyEmpty = "لا توجد معدلات محفوظة بعد",
        historyEmptySub = "اضغط على « حفظ » للاحتفاظ بالمعدل.",
        historyNoteHint = "ملاحظة (اختياري، مثال: قبل التأليفي 2)",
        saveHistoryTitle = "حفظ المعدل",
        clearAll = "مسح الكل",
        resetTitle = "مسح جميع الأعداد؟",
        resetBtn = "مسح",
        cancelBtn = "إلغاء",
        annualEstimate = "المعدل السنوي (تقديري)",
        annualOfficial = "المعدل السنوي",
        annualFormula = "(الثلاثي 1 + 2×الثلاثي 2 + 2×الثلاثي 3) ÷ 5",
        saveToHistory = "حفظ في السجل",
        tapToEdit = "اضغط للتعديل",
        weeklySchedule = "جدول الأوقات الأسبوعي",
        weeklyScheduleSub = "امسح جدولك الورقي (عربي/فرنسي) أو أضف الحصص بضغطة واحدة.",
        photoBtn = "تصوير",
        galleryBtn = "المعرض",
        addCourseBtn = "حصة",
        scanningMsg = "جارٍ تحليل جدول الأوقات...",
        noCourseForDay = "لا توجد حصص يوم",
        noCourseDetected = "لم يتم التعرف على حصص. قرّب الصورة من الجدول واستعمل صورة أوضح.",
        ocrErrorPrefix = "خطأ",
        ocrDetectedSuffix = "حصة تم اكتشافها",
        ocrReplace = "استبدال",
        ocrImportedSuffix = "حصة تم استيرادها",
        ocrAddedSuffix = "حصة تمت إضافتها",
        cameraUnavailable = "الكاميرا غير متاحة",
        addCourseTitle = "إضافة سريعة",
        editCourseTitle = "تعديل الحصة",
        quickSubjectsLabel = "المواد (ضغطة واحدة)",
        quickTimeLabel = "وقت البداية",
        durationLabel = "المدة",
        startHint = "البداية",
        endHint = "النهاية",
        subjectHint = "المادة",
        roomHint = "القاعة (اختياري)",
        quickRooms = listOf("قاعة", "مخبر", "إعلامية", "ملعب"),
        addBtn = "إضافة",
        addAndNextBtn = "إضافة والتالي",
        updateBtn = "حفظ",
        deleteBtn = "حذف",
        duplicateBtn = "نسخ إلى…",
        duplicateTitle = "نسخ الحصة إلى يوم",
        duplicatedMsg = "تم نسخ الحصة",
        clearDayBtn = "مسح اليوم",
        slotAddedMsg = "تمت إضافة الحصة",
        slotUpdatedMsg = "تم تحديث الحصة",
        holidaysTitle = "العطل والأعياد الوطنية",
        editSchedule = "تعديل",
        holidayLabel = "عطلة",
        religiousLabel = "ديني*",
        vacationLabel = "إجازة",
        milestoneLabel = "موعد هام",
        restSunday = "راحة (الأحد)",
        sundayLabel = "الأحد",
        noClassDay = "لا توجد حصص مبرمجة.",
        themePrefix = "المظهر",
        coeffPrefix = "الضارب",
        programTitle = "البرنامج الدراسي",
        lessonsLabel = "دروس",
        lessonsCompletedLabel = "دروس تمت مراجعتها",
        checkAll = "تحديد الكل",
        uncheckAll = "إلغاء الكل",
        programDisclaimer = "* دليل التوزيع البيداغوجي التونسي (قد يختلف الترتيب قليلاً حسب الأستاذ).",
        directFormulaShort = "مباشر",
        lessonSummaryLabel = "ملخص الدرس",
        pickSubjectHint = "اختر المادة",
        ocrTapToPickHint = "اضغط على أي حصة لاختيار أو تعديل المادة."
    )
}

fun YearLevel.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> label
    AppLanguage.EN -> when (this) {
        YearLevel.FIRST -> "1st Year"
        YearLevel.SECOND -> "2nd Year"
        YearLevel.THIRD -> "3rd Year"
        YearLevel.FOURTH -> "4th Year (Bac)"
    }
    AppLanguage.AR -> when (this) {
        YearLevel.FIRST -> "السنة الأولى"
        YearLevel.SECOND -> "السنة الثانية"
        YearLevel.THIRD -> "السنة الثالثة"
        YearLevel.FOURTH -> "السنة الرابعة (بكالوريا)"
    }
}

fun YearLevel.localizedShortLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> shortLabel
    AppLanguage.EN -> when (this) {
        YearLevel.FIRST -> "1st"
        YearLevel.SECOND -> "2nd"
        YearLevel.THIRD -> "3rd"
        YearLevel.FOURTH -> "4th Bac"
    }
    AppLanguage.AR -> when (this) {
        YearLevel.FIRST -> "الأولى"
        YearLevel.SECOND -> "الثانية"
        YearLevel.THIRD -> "الثالثة"
        YearLevel.FOURTH -> "رابعة باك"
    }
}

fun SectionType.localizedShortLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> shortLabel
    AppLanguage.EN -> when (this) {
        SectionType.TRONC_COMMUN -> "Common Core"
        SectionType.SCIENCES -> "Sciences"
        SectionType.SCIENCES_EXP -> "Exp. Sci."
        SectionType.MATHS -> "Maths"
        SectionType.TECHNIQUE -> "Technical"
        SectionType.INFO -> "CS / IT"
        SectionType.ECO -> "Economics"
        SectionType.ECO_SERVICES -> "Eco & Serv."
        SectionType.LETTRES -> "Arts"
        SectionType.SPORT -> "Sport"
    }
    AppLanguage.AR -> when (this) {
        SectionType.TRONC_COMMUN -> "جذع مشترك"
        SectionType.SCIENCES -> "علوم"
        SectionType.SCIENCES_EXP -> "علوم تجريبية"
        SectionType.MATHS -> "رياضيات"
        SectionType.TECHNIQUE -> "تقنية"
        SectionType.INFO -> "إعلامية"
        SectionType.ECO -> "اقتصاد وتصرف"
        SectionType.ECO_SERVICES -> "اقتصاد وخدمات"
        SectionType.LETTRES -> "آداب"
        SectionType.SPORT -> "رياضة"
    }
}

fun Term.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> label
    AppLanguage.EN -> when (this) {
        Term.T1 -> "Term 1"
        Term.T2 -> "Term 2"
        Term.T3 -> "Term 3"
        Term.ANNUAL -> "Annual Average"
        Term.BAC_EXAM -> "Bac Simulator"
    }
    AppLanguage.AR -> when (this) {
        Term.T1 -> "الثلاثي الأول"
        Term.T2 -> "الثلاثي الثاني"
        Term.T3 -> "الثلاثي الثالث"
        Term.ANNUAL -> "المعدل السنوي"
        Term.BAC_EXAM -> "محاكي الباك"
    }
}

fun Term.localizedShortLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> shortLabel
    AppLanguage.EN -> when (this) {
        Term.T1 -> "T1"
        Term.T2 -> "T2"
        Term.T3 -> "T3"
        Term.ANNUAL -> "Annual"
        Term.BAC_EXAM -> "Bac"
    }
    AppLanguage.AR -> when (this) {
        Term.T1 -> "ث1"
        Term.T2 -> "ث2"
        Term.T3 -> "ث3"
        Term.ANNUAL -> "سنوي"
        Term.BAC_EXAM -> "باك"
    }
}

fun DayOfWeekTn.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> label
    AppLanguage.EN -> when (this) {
        DayOfWeekTn.LUNDI -> "Monday"
        DayOfWeekTn.MARDI -> "Tuesday"
        DayOfWeekTn.MERCREDI -> "Wednesday"
        DayOfWeekTn.JEUDI -> "Thursday"
        DayOfWeekTn.VENDREDI -> "Friday"
        DayOfWeekTn.SAMEDI -> "Saturday"
    }
    AppLanguage.AR -> when (this) {
        DayOfWeekTn.LUNDI -> "الاثنين"
        DayOfWeekTn.MARDI -> "الثلاثاء"
        DayOfWeekTn.MERCREDI -> "الأربعاء"
        DayOfWeekTn.JEUDI -> "الخميس"
        DayOfWeekTn.VENDREDI -> "الجمعة"
        DayOfWeekTn.SAMEDI -> "السبت"
    }
}

fun DayOfWeekTn.localizedShortLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> shortLabel
    AppLanguage.EN -> when (this) {
        DayOfWeekTn.LUNDI -> "Mon"
        DayOfWeekTn.MARDI -> "Tue"
        DayOfWeekTn.MERCREDI -> "Wed"
        DayOfWeekTn.JEUDI -> "Thu"
        DayOfWeekTn.VENDREDI -> "Fri"
        DayOfWeekTn.SAMEDI -> "Sat"
    }
    AppLanguage.AR -> when (this) {
        DayOfWeekTn.LUNDI -> "اثن"
        DayOfWeekTn.MARDI -> "ثلا"
        DayOfWeekTn.MERCREDI -> "أرب"
        DayOfWeekTn.JEUDI -> "خمي"
        DayOfWeekTn.VENDREDI -> "جمع"
        DayOfWeekTn.SAMEDI -> "سبت"
    }
}

fun AppThemeMode.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> label
    AppLanguage.EN -> when (this) {
        AppThemeMode.SYSTEM -> "System"
        AppThemeMode.LIGHT -> "Light"
        AppThemeMode.DARK -> "Dark"
    }
    AppLanguage.AR -> when (this) {
        AppThemeMode.SYSTEM -> "تلقائي"
        AppThemeMode.LIGHT -> "فاتح"
        AppThemeMode.DARK -> "داكن"
    }
}

fun FormulaMode.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.FR -> label
    AppLanguage.EN -> when (this) {
        FormulaMode.STANDARD -> "Test + 2×Exam"
        FormulaMode.WITH_ORAL_OR_TP -> "Lab/Oral + Test + 2×Exam"
        FormulaMode.DIRECT -> "Direct average"
    }
    AppLanguage.AR -> when (this) {
        FormulaMode.STANDARD -> "مراقبة + 2×تأليفي"
        FormulaMode.WITH_ORAL_OR_TP -> "شفاهي/تطبيقي + مراقبة + 2×تأليفي"
        FormulaMode.DIRECT -> "معدل مباشر"
    }
}

fun localizedSubjectName(subjectId: String, fallbackName: String, lang: AppLanguage): String {
    if (lang != AppLanguage.AR) return fallbackName
    return when (subjectId) {
        "maths" -> "الرياضيات"
        "physique" -> "العلوم الفيزيائية"
        "svt", "bio" -> "علوم الحياة والأرض"
        "arabe" -> "اللغة العربية"
        "francais" -> "اللغة الفرنسية"
        "anglais" -> "اللغة الإنجليزية"
        "philo" -> "الفلسفة"
        "histoire" -> "التاريخ"
        "geo" -> "الجغرافيا"
        "hist_geo" -> "التاريخ والجغرافيا"
        "info" -> "الإعلامية"
        "algo" -> "الخوارزميات والبرمجة"
        "sti" -> "الأنظمة والشبكات (STI)"
        "tech" -> "التكنولوجيا"
        "tech_tp" -> "التكنولوجيا (تطبيقي)"
        "eco" -> "الاقتصاد"
        "gestion" -> "التصرف"
        "pensee_isl" -> "التفكير الإسلامي"
        "civique" -> "التربية المدنية"
        "sport", "sport_gen" -> "التربية البدنية"
        "spec_sport" -> "التخصص الرياضي"
        "spec_pratique" -> "الاختصاص الرياضي (تطبيقي)"
        "spec_theorie" -> "الاختصاص الرياضي (نظري)"
        else -> fallbackName
    }
}
