package tn.tunimoyenne.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import tn.tunimoyenne.app.logic.GradeCalculator
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.AppTab
import tn.tunimoyenne.app.model.AppThemeMode
import tn.tunimoyenne.app.model.AverageHistoryEntry
import tn.tunimoyenne.app.model.OptionalSubjectState
import tn.tunimoyenne.app.model.SectionType
import tn.tunimoyenne.app.model.SubjectGrades
import tn.tunimoyenne.app.model.Term
import tn.tunimoyenne.app.model.YearLevel
import tn.tunimoyenne.app.ui.components.GradeTextField
import tn.tunimoyenne.app.ui.components.SubjectCard
import tn.tunimoyenne.app.ui.components.marqueeIfOverflow
import tn.tunimoyenne.app.ui.screens.CalendarScreen
import tn.tunimoyenne.app.ui.screens.ProgramScreen
import tn.tunimoyenne.app.ui.screens.TimetableScreen
import tn.tunimoyenne.app.ui.theme.appBackgroundBrush
import tn.tunimoyenne.app.ui.theme.gradeColor
import tn.tunimoyenne.app.ui.theme.isAppDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSaveNoteDialog by remember { mutableStateOf(false) }
    var pendingSaveNote by remember { mutableStateOf("") }
    var showThemeAndLangMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDark = isAppDarkTheme(state.themeMode)
    val strings = remember(state.language) { appStrings(state.language) }

    val availableTerms = remember(state.selectedYear) {
        if (state.selectedYear == YearLevel.FOURTH) {
            listOf(Term.T1, Term.T2, Term.T3, Term.ANNUAL, Term.BAC_EXAM)
        } else {
            listOf(Term.T1, Term.T2, Term.T3, Term.ANNUAL)
        }
    }

    fun requestSaveToHistory() {
        val avg = if (state.selectedTerm == Term.ANNUAL) state.annualResult.average else state.termResult.average
        if (avg == null) {
            scope.launch { snackbarHostState.showSnackbar(strings.enterGradeFirst) }
        } else {
            pendingSaveNote = ""
            showSaveNoteDialog = true
        }
    }

    if (showSaveNoteDialog) {
        val avg = if (state.selectedTerm == Term.ANNUAL) state.annualResult.average else state.termResult.average
        AlertDialog(
            onDismissRequest = { showSaveNoteDialog = false },
            title = { Text(strings.saveHistoryTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${state.selectedYear.localizedShortLabel(state.language)} • ${state.selectedSection.localizedShortLabel(state.language)} (${state.selectedTerm.localizedShortLabel(state.language)}) — ${GradeCalculator.formatGrade(avg)}/20",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextField(
                        value = pendingSaveNote,
                        onValueChange = { if (it.length <= 80) pendingSaveNote = it },
                        label = { Text(strings.historyNoteHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val saved = viewModel.saveCurrentToHistory(pendingSaveNote)
                        showSaveNoteDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar(if (saved) strings.savedMsg else strings.enterGradeFirst)
                        }
                    }
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveNoteDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetTitle) },
            text = {
                Text("${state.selectedYear.localizedShortLabel(state.language)} • ${state.selectedSection.localizedShortLabel(state.language)} (${state.selectedTerm.localizedLabel(state.language)})")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetCurrentTerm()
                        showResetDialog = false
                    }
                ) {
                    Text(strings.resetBtn, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            HistoryBottomSheetContent(
                history = state.history,
                language = state.language,
                strings = strings,
                onDelete = { viewModel.deleteHistoryEntry(it) },
                onClearAll = { viewModel.clearHistory() }
            )
        }
    }

    val layoutDirection = if (state.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundBrush(isDark))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "MoyTun",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    },
                    actions = {
                        IconButton(onClick = { showHistorySheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (state.history.isNotEmpty()) {
                                        Badge { Text("${state.history.size}") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = strings.historyTitle
                                )
                            }
                        }

                        // Theme + Language Menu
                        Box {
                            IconButton(onClick = { showThemeAndLangMenu = true }) {
                                Icon(
                                    imageVector = when (state.themeMode) {
                                        AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                                        AppThemeMode.DARK -> Icons.Rounded.DarkMode
                                        AppThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                                    },
                                    contentDescription = strings.themePrefix
                                )
                            }
                            DropdownMenu(
                                expanded = showThemeAndLangMenu,
                                onDismissRequest = { showThemeAndLangMenu = false }
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${strings.themePrefix}: ${mode.localizedLabel(state.language)}",
                                                fontWeight = if (state.themeMode == mode) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = when (mode) {
                                                    AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                                                    AppThemeMode.DARK -> Icons.Rounded.DarkMode
                                                    AppThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                                                },
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            viewModel.setThemeMode(mode)
                                            showThemeAndLangMenu = false
                                        }
                                    )
                                }
                                HorizontalDivider()
                                AppLanguage.entries.forEach { lang ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = lang.label,
                                                fontWeight = if (state.language == lang) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Language,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            viewModel.setLanguage(lang)
                                            showThemeAndLangMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        if (state.activeTab == AppTab.GRADES && state.selectedTerm != Term.ANNUAL) {
                            IconButton(onClick = { showResetDialog = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.resetBtn
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                ) {
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.GRADES,
                        onClick = { viewModel.selectTab(AppTab.GRADES) },
                        icon = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
                        label = { Text(strings.tabGrades, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow()) }
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.PROGRAM,
                        onClick = { viewModel.selectTab(AppTab.PROGRAM) },
                        icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
                        label = { Text(strings.tabProgram, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow()) }
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.CALENDAR,
                        onClick = { viewModel.selectTab(AppTab.CALENDAR) },
                        icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        label = { Text(strings.tabCalendar, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow()) }
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.TIMETABLE,
                        onClick = { viewModel.selectTab(AppTab.TIMETABLE) },
                        icon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                        label = { Text(strings.tabTimetable, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow()) }
                    )
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (state.activeTab) {
                    AppTab.GRADES -> GradesTabContent(
                        state = state,
                        availableTerms = availableTerms,
                        isDark = isDark,
                        strings = strings,
                        viewModel = viewModel,
                        onSaveHistory = ::requestSaveToHistory
                    )

                    AppTab.PROGRAM -> ProgramScreen(
                        selectedYear = state.selectedYear,
                        availableSections = state.availableSections,
                        selectedSection = state.selectedSection,
                        language = state.language,
                        completedLessons = state.completedLessons,
                        strings = strings,
                        onSelectYear = { viewModel.selectYear(it) },
                        onSelectSection = { viewModel.selectSection(it) },
                        onToggleLesson = { viewModel.toggleProgramLesson(it) },
                        onToggleSubjectAll = { ids, markDone ->
                            viewModel.setProgramLessonsCompleted(ids, markDone)
                        }
                    )

                    AppTab.CALENDAR -> CalendarScreen(
                        timetable = state.timetable,
                        language = state.language,
                        strings = strings,
                        onGoToTimetable = { viewModel.selectTab(AppTab.TIMETABLE) }
                    )

                    AppTab.TIMETABLE -> TimetableScreen(
                        timetable = state.timetable,
                        curriculumSubjects = state.curriculum.subjects,
                        language = state.language,
                        strings = strings,
                        onAddSlot = { day, start, end, subject, room ->
                            viewModel.addTimetableSlot(day, start, end, subject, room)
                        },
                        onUpdateSlot = { viewModel.updateTimetableSlot(it) },
                        onDeleteSlot = { viewModel.deleteTimetableSlot(it) },
                        onClearDay = { viewModel.clearTimetableDay(it) },
                        onImportSlots = { slots, replace ->
                            viewModel.importTimetableSlots(slots, replace)
                        },
                        onShowMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun GradesTabContent(
    state: MainUiState,
    availableTerms: List<Term>,
    isDark: Boolean,
    strings: AppStrings,
    viewModel: MainViewModel,
    onSaveHistory: () -> Unit
) {
    val lang = state.language
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YearLevel.entries.forEach { year ->
                PillChip(
                    text = year.localizedShortLabel(lang),
                    selected = state.selectedYear == year,
                    onClick = { viewModel.selectYear(year) }
                )
            }
        }

        if (state.availableSections.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.availableSections.forEach { section ->
                    PillChip(
                        text = section.localizedShortLabel(lang),
                        selected = state.selectedSection == section,
                        onClick = { viewModel.selectSection(section) },
                        tonal = true
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableTerms.forEach { term ->
                    val selected = state.selectedTerm == term
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectTerm(term) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = term.localizedShortLabel(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        if (state.selectedTerm == Term.ANNUAL) {
            AnnualSummaryView(
                state = state,
                strings = strings,
                onJumpToTerm = { viewModel.selectTerm(it) },
                onSaveHistory = onSaveHistory
            )
        } else {
            val isBacMode = state.selectedTerm == Term.BAC_EXAM
            val activeSubjects = state.curriculum.subjects.filter {
                !(state.sportDispensed && it.isSport)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    FlatSummaryCard(
                        state = state,
                        isBacMode = isBacMode,
                        isDark = isDark,
                        strings = strings,
                        onSaveHistory = onSaveHistory
                    )
                }

                if (state.selectedSection != SectionType.SPORT) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.sportDispensed,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.marqueeIfOverflow()
                                    )
                                    Text(
                                        text = strings.sportDispensedSub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.marqueeIfOverflow()
                                    )
                                }
                                Switch(
                                    checked = state.sportDispensed,
                                    onCheckedChange = { viewModel.setSportDispensed(it) }
                                )
                            }
                        }
                    }
                }

                items(activeSubjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        grades = state.gradesMap[subject.id] ?: SubjectGrades(),
                        isBacMode = isBacMode,
                        language = state.language,
                        strings = strings,
                        onGradesChange = { updater ->
                            viewModel.updateSubjectGrades(subject.id, updater)
                        },
                        onFormulaChange = { mode ->
                            viewModel.setSubjectFormula(subject.id, mode)
                        }
                    )
                }

                item {
                    OptionalSubjectCard(
                        state = state,
                        strings = strings,
                        onUpdate = { updater -> viewModel.updateOptionalSubject(updater) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun PillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    tonal: Boolean = false
) {
    val bgColor = when {
        selected && !tonal -> MaterialTheme.colorScheme.primary
        selected && tonal -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        selected && !tonal -> MaterialTheme.colorScheme.onPrimary
        selected && tonal -> MaterialTheme.colorScheme.onSecondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            color = textColor
        )
    }
}

@Composable
private fun FlatSummaryCard(
    state: MainUiState,
    isBacMode: Boolean,
    isDark: Boolean,
    strings: AppStrings,
    onSaveHistory: () -> Unit
) {
    val result = state.termResult
    val avg = result.average
    val progress = if (result.totalCount > 0) {
        result.completedCount.toFloat() / result.totalCount.toFloat()
    } else 0f

    val cardColor = if (isDark) Color(0xFF21181E) else Color(0xFFF0E6E9)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${state.selectedYear.localizedShortLabel(state.language)} • ${state.selectedSection.localizedShortLabel(state.language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.marqueeIfOverflow()
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.selectedTerm.localizedLabel(state.language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSaveHistory)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = strings.save,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val scoreColor = gradeColor(avg)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (avg != null) GradeCalculator.formatGrade(avg) else "--.--",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (avg != null) scoreColor else MaterialTheme.colorScheme.onSurface,
                        lineHeight = 42.sp
                    )
                    Text(
                        text = " /20",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                if (avg != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = scoreColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = GradeCalculator.getMention(avg, isBacMode, state.language),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.subjectsLabel}: ${result.completedCount}/${result.totalCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${strings.coeffsLabel}: ${GradeCalculator.formatCoeff(result.activeCoeffSum)}/${GradeCalculator.formatCoeff(result.fullCoeffSum)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${strings.ptsLabel}: ${GradeCalculator.formatGrade(result.totalPoints)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            if (result.optionalBonus > 0.0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "+${GradeCalculator.formatGrade(result.optionalBonus)} ${strings.bonusLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OptionalSubjectCard(
    state: MainUiState,
    strings: AppStrings,
    onUpdate: ((OptionalSubjectState) -> OptionalSubjectState) -> Unit
) {
    val opt = state.optionalSubject
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.optionalSubject,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = strings.optionalSubjectSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.marqueeIfOverflow()
                    )
                }
                Switch(
                    checked = opt.enabled,
                    onCheckedChange = { enabled -> onUpdate { it.copy(enabled = enabled) } }
                )
            }

            if (opt.enabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextField(
                        value = opt.name,
                        onValueChange = { name -> onUpdate { it.copy(name = name) } },
                        label = { Text(strings.optionalNameHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1.3f)
                    )
                    GradeTextField(
                        value = opt.grade,
                        label = strings.gradeHint,
                        onValueChange = { grade -> onUpdate { it.copy(grade = grade) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnualSummaryView(
    state: MainUiState,
    strings: AppStrings,
    onJumpToTerm: (Term) -> Unit,
    onSaveHistory: () -> Unit
) {
    val annual = state.annualResult
    val color = gradeColor(annual.average)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (annual.isPartialEstimate) strings.annualEstimate else strings.annualOfficial,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (annual.average != null) "${GradeCalculator.formatGrade(annual.average)}/20" else "--/20",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = color
                    )
                    if (annual.average != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = color.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = GradeCalculator.getMention(annual.average, isBacMode = false, lang = state.language),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onSaveHistory,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.saveToHistory, maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.annualFormula,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val terms = listOf(
            Triple(Term.T1, "${strings.coeffPrefix} 1", state.t1Average),
            Triple(Term.T2, "${strings.coeffPrefix} 2", state.t2Average),
            Triple(Term.T3, "${strings.coeffPrefix} 2", state.t3Average)
        )
        items(terms) { (term, weightLabel, avg) ->
            val tColor = gradeColor(avg)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                onClick = { onJumpToTerm(term) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(tColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = term.localizedLabel(state.language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "$weightLabel • ${strings.tapToEdit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = if (avg != null) "${GradeCalculator.formatGrade(avg)}/20" else "--/20",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = tColor
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryBottomSheetContent(
    history: List<AverageHistoryEntry>,
    language: AppLanguage,
    strings: AppStrings,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${history.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (history.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text(strings.clearAll, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (history.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.historyEmpty,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.historyEmptySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    val color = gradeColor(entry.average)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.year.localizedShortLabel(language)} • ${entry.section.localizedShortLabel(language)} (${entry.term.localizedShortLabel(language)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.marqueeIfOverflow()
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dateFormat.format(Date(entry.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (entry.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = color.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = entry.mention,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${GradeCalculator.formatGrade(entry.average)}/20",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = color
                                )
                                IconButton(onClick = { onDelete(entry.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.deleteBtn,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
