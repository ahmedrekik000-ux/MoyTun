package tn.tunimoyenne.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import tn.tunimoyenne.app.logic.EmploiOcrParser
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.SubjectDefinition
import tn.tunimoyenne.app.model.TimetableSlot
import tn.tunimoyenne.app.ui.AppStrings
import tn.tunimoyenne.app.ui.components.marqueeIfOverflow
import tn.tunimoyenne.app.ui.localizedLabel
import tn.tunimoyenne.app.ui.localizedShortLabel
import tn.tunimoyenne.app.ui.localizedSubjectName
import java.io.File
import java.util.Calendar
import java.util.Locale

private val quickStartTimes = listOf(
    "08:00", "09:00", "10:00", "11:00",
    "13:00", "14:00", "15:00", "16:00", "17:00"
)

private val durationOptionsMinutes = listOf(
    60 to "1h",
    90 to "1h30",
    120 to "2h"
)

@Composable
fun TimetableScreen(
    timetable: List<TimetableSlot>,
    curriculumSubjects: List<SubjectDefinition>,
    language: AppLanguage,
    strings: AppStrings,
    onAddSlot: (DayOfWeekTn, String, String, String, String) -> Unit,
    onUpdateSlot: (TimetableSlot) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onClearDay: (DayOfWeekTn) -> Unit,
    onImportSlots: (List<TimetableSlot>, Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    val todayIndex = remember {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 1 else dow - 1
    }
    var selectedDay by remember {
        mutableStateOf(DayOfWeekTn.entries.firstOrNull { it.index == todayIndex } ?: DayOfWeekTn.LUNDI)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimetableSlot?>(null) }
    var duplicatingSlot by remember { mutableStateOf<TimetableSlot?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var pendingOcrSlots by remember { mutableStateOf<List<TimetableSlot>?>(null) }
    var pickingOcrSlot by remember { mutableStateOf<TimetableSlot?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            isScanning = true
            EmploiOcrParser.recognizeFromUri(
                context = context,
                uri = uri,
                onResult = { slots, _ ->
                    isScanning = false
                    if (slots.isEmpty()) {
                        onShowMessage(strings.noCourseDetected)
                    } else {
                        pendingOcrSlots = slots
                    }
                },
                onError = { msg ->
                    isScanning = false
                    onShowMessage("${strings.ocrErrorPrefix} : $msg")
                }
            )
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            isScanning = true
            EmploiOcrParser.recognizeFromUri(
                context = context,
                uri = uri,
                onResult = { slots, _ ->
                    isScanning = false
                    if (slots.isEmpty()) {
                        onShowMessage(strings.noCourseDetected)
                    } else {
                        pendingOcrSlots = slots
                    }
                },
                onError = { msg ->
                    isScanning = false
                    onShowMessage("${strings.ocrErrorPrefix} : $msg")
                }
            )
        }
    }

    fun launchFullResCamera() {
        try {
            val ocrDir = File(context.cacheDir, "ocr").apply { if (!exists()) mkdirs() }
            val photoFile = File(ocrDir, "emploi_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            onShowMessage(strings.cameraUnavailable)
        }
    }

    if (showAddDialog) {
        val suggestedStart = remember(timetable, selectedDay) {
            suggestNextStartTime(timetable, selectedDay)
        }
        QuickAddEditSlotDialog(
            existingSlot = null,
            initialDay = selectedDay,
            initialStart = suggestedStart,
            curriculumSubjects = curriculumSubjects,
            language = language,
            strings = strings,
            onDismiss = { showAddDialog = false },
            onSave = { day, start, end, subject, room, keepOpenForNext ->
                onAddSlot(day, start, end, subject, room)
                selectedDay = day
                if (!keepOpenForNext) {
                    showAddDialog = false
                }
                onShowMessage(strings.slotAddedMsg)
            },
            onDelete = null
        )
    }

    editingSlot?.let { slotToEdit ->
        QuickAddEditSlotDialog(
            existingSlot = slotToEdit,
            initialDay = slotToEdit.day,
            initialStart = slotToEdit.startTime,
            curriculumSubjects = curriculumSubjects,
            language = language,
            strings = strings,
            onDismiss = { editingSlot = null },
            onSave = { day, start, end, subject, room, _ ->
                onUpdateSlot(
                    slotToEdit.copy(
                        day = day,
                        startTime = start,
                        endTime = end,
                        subjectName = subject,
                        room = room
                    )
                )
                selectedDay = day
                editingSlot = null
                onShowMessage(strings.slotUpdatedMsg)
            },
            onDelete = {
                onDeleteSlot(slotToEdit.id)
                editingSlot = null
            }
        )
    }

    duplicatingSlot?.let { slotToCopy ->
        AlertDialog(
            onDismissRequest = { duplicatingSlot = null },
            title = { Text(strings.duplicateTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${slotToCopy.startTime}–${slotToCopy.endTime} • ${slotToCopy.subjectName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    DayOfWeekTn.entries.forEach { targetDay ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddSlot(
                                        targetDay,
                                        slotToCopy.startTime,
                                        slotToCopy.endTime,
                                        slotToCopy.subjectName,
                                        slotToCopy.room
                                    )
                                    duplicatingSlot = null
                                    onShowMessage(strings.duplicatedMsg)
                                }
                        ) {
                            Text(
                                text = targetDay.localizedLabel(language),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { duplicatingSlot = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    pickingOcrSlot?.let { slotToPick ->
        AlertDialog(
            onDismissRequest = { pickingOcrSlot = null },
            title = {
                Text("${slotToPick.day.localizedShortLabel(language)} ${slotToPick.startTime}–${slotToPick.endTime}")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    curriculumSubjects.forEach { subj ->
                        val label = localizedSubjectName(subj.id, subj.name, language)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (slotToPick.subjectName == label) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    pendingOcrSlots = pendingOcrSlots?.map {
                                        if (it.id == slotToPick.id) it.copy(subjectName = label) else it
                                    }
                                    pickingOcrSlot = null
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).marqueeIfOverflow()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pickingOcrSlot = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    pendingOcrSlots?.let { detected ->
        val readyCount = detected.count { it.subjectName.isNotBlank() }
        AlertDialog(
            onDismissRequest = { pendingOcrSlots = null },
            title = { Text("${detected.size} ${strings.ocrDetectedSuffix}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.ocrTapToPickHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        detected.forEach { s ->
                            val isMissing = s.subjectName.isBlank()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { pickingOcrSlot = s }
                                    .padding(vertical = 4.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${s.day.localizedShortLabel(language)} ${s.startTime}–${s.endTime} : " +
                                        (if (isMissing) strings.pickSubjectHint else s.subjectName) +
                                        if (s.room.isNotBlank()) " (${s.room})" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isMissing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.weight(1f).marqueeIfOverflow()
                                )
                                IconButton(
                                    onClick = {
                                        val remaining = detected.filterNot { it.id == s.id }
                                        pendingOcrSlots = if (remaining.isEmpty()) null else remaining
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.deleteBtn,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = readyCount > 0,
                    onClick = {
                        val valid = detected.filter { it.subjectName.isNotBlank() }
                        onImportSlots(valid, true)
                        pendingOcrSlots = null
                        onShowMessage("${valid.size} ${strings.ocrImportedSuffix}")
                    }
                ) {
                    Text(strings.ocrReplace)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = readyCount > 0,
                    onClick = {
                        val valid = detected.filter { it.subjectName.isNotBlank() }
                        onImportSlots(valid, false)
                        pendingOcrSlots = null
                        onShowMessage("${valid.size} ${strings.ocrAddedSuffix}")
                    }
                ) {
                    Text(strings.addBtn)
                }
            }
        )
    }

    val daySlots = timetable.filter { it.day == selectedDay }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.weeklySchedule,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.weeklyScheduleSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isScanning) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.scanningMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { launchFullResCamera() },
                            enabled = !isScanning,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.photoBtn, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow())
                        }
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            enabled = !isScanning,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.galleryBtn, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow())
                        }
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(strings.addCourseBtn, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow())
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayOfWeekTn.entries.forEach { day ->
                    val selected = day == selectedDay
                    val count = timetable.count { it.day == day }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedDay = day }
                    ) {
                        Text(
                            text = if (count > 0) "${day.localizedShortLabel(language)} ($count)" else day.localizedShortLabel(language),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (daySlots.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${strings.noCourseForDay} ${selectedDay.localizedLabel(language)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.addCourseTitle, maxLines = 1)
                        }
                    }
                }
            }
        } else {
            items(daySlots, key = { it.id }) { slot ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { editingSlot = slot },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = slot.startTime,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = slot.endTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = slot.subjectName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.marqueeIfOverflow()
                                )
                                if (slot.room.isNotBlank()) {
                                    Text(
                                        text = slot.room,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.marqueeIfOverflow()
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { duplicatingSlot = slot }) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.duplicateBtn,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { editingSlot = slot }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = strings.editCourseTitle,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteSlot(slot.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.deleteBtn,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onClearDay(selectedDay) }) {
                        Text(strings.clearDayBtn, color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addAndNextBtn)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private fun suggestNextStartTime(timetable: List<TimetableSlot>, day: DayOfWeekTn): String {
    val lastEnd = timetable
        .filter { it.day == day }
        .maxByOrNull { it.endTime }
        ?.endTime ?: return "08:00"
    val mins = parseTimeToMinutes(lastEnd) ?: return "08:00"
    return when {
        mins in 720..779 -> "13:00" // Skip noon lunch gap automatically
        mins >= 1080 -> "08:00"
        else -> formatMinutes(mins)
    }
}

private fun parseTimeToMinutes(time: String): Int? {
    val cleaned = time.trim().replace('h', ':').replace('H', ':')
    val parts = cleaned.split(':')
    val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

private fun formatMinutes(totalMinutes: Int): String {
    val clamped = totalMinutes.coerceIn(0, 23 * 60 + 59)
    return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60)
}

private fun addMinutes(startTime: String, deltaMinutes: Int): String {
    val base = parseTimeToMinutes(startTime) ?: (8 * 60)
    return formatMinutes((base + deltaMinutes).coerceAtMost(20 * 60))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickAddEditSlotDialog(
    existingSlot: TimetableSlot?,
    initialDay: DayOfWeekTn,
    initialStart: String,
    curriculumSubjects: List<SubjectDefinition>,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (DayOfWeekTn, String, String, String, String, Boolean) -> Unit,
    onDelete: (() -> Unit)?
) {
    val isEditing = existingSlot != null
    var day by remember { mutableStateOf(existingSlot?.day ?: initialDay) }
    var durationMinutes by remember {
        val initialDuration = if (existingSlot != null) {
            val s = parseTimeToMinutes(existingSlot.startTime)
            val e = parseTimeToMinutes(existingSlot.endTime)
            if (s != null && e != null && e > s && e - s in listOf(60, 90, 120)) e - s else 60
        } else 60
        mutableIntStateOf(initialDuration)
    }
    var start by remember { mutableStateOf(existingSlot?.startTime ?: initialStart) }
    var end by remember {
        mutableStateOf(existingSlot?.endTime ?: addMinutes(initialStart, durationMinutes))
    }
    var subject by remember {
        mutableStateOf(existingSlot?.subjectName ?: curriculumSubjects.firstOrNull()?.name ?: "Mathématiques")
    }
    var room by remember { mutableStateOf(existingSlot?.room ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEditing) strings.editCourseTitle else strings.addCourseTitle)
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Day selector chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeekTn.entries.forEach { d ->
                        val selected = d == day
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { day = d }
                        ) {
                            Text(
                                text = d.localizedShortLabel(language),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // One-tap duration selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        durationOptionsMinutes.forEach { (mins, label) ->
                            val selected = durationMinutes == mins
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        durationMinutes = mins
                                        end = addMinutes(start, mins)
                                    }
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // One-tap start time chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.quickTimeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickStartTimes.forEach { t ->
                            val selected = start == t
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        start = t
                                        end = addMinutes(t, durationMinutes)
                                    }
                            ) {
                                Text(
                                    text = t,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Editable Start / End fields (auto-filled by chips)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = start,
                        onValueChange = {
                            start = it
                            if (parseTimeToMinutes(it) != null) {
                                end = addMinutes(it, durationMinutes)
                            }
                        },
                        label = { Text(strings.startHint, maxLines = 1) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    TextField(
                        value = end,
                        onValueChange = { end = it },
                        label = { Text(strings.endHint, maxLines = 1) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // One-tap curriculum subject chips
                if (curriculumSubjects.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.quickSubjectsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            curriculumSubjects.forEach { subj ->
                                val chipLabel = localizedSubjectName(subj.id, subj.name, language)
                                val selected = subject == chipLabel || subject == subj.name
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { subject = chipLabel }
                                ) {
                                    Text(
                                        text = chipLabel,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                TextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(strings.subjectHint, maxLines = 1) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick room chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    strings.quickRooms.forEach { quickRoom ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (room == quickRoom) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { room = quickRoom }
                        ) {
                            Text(
                                text = quickRoom,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (room == quickRoom) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                TextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text(strings.roomHint, maxLines = 1) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isEditing) {
                    Button(
                        onClick = {
                            if (subject.isNotBlank()) {
                                val savedStart = start
                                val savedEnd = end
                                onSave(day, savedStart, savedEnd, subject, room, true)
                                val nextStartMins = parseTimeToMinutes(savedEnd) ?: 480
                                val nextStart = if (nextStartMins in 720..779) "13:00" else formatMinutes(nextStartMins.coerceAtMost(18 * 60))
                                start = nextStart
                                end = addMinutes(nextStart, durationMinutes)
                                room = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addAndNextBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                if (isEditing && onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.deleteBtn, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (subject.isNotBlank()) {
                        onSave(day, start, end, subject, room, false)
                    }
                }
            ) {
                Text(if (isEditing) strings.updateBtn else strings.addBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn)
            }
        }
    )
}
