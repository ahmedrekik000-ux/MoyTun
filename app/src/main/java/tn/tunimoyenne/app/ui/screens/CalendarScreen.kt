package tn.tunimoyenne.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tn.tunimoyenne.app.data.CalendarEventType
import tn.tunimoyenne.app.data.TunisianCalendarData
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.DayOfWeekTn
import tn.tunimoyenne.app.model.TimetableSlot
import tn.tunimoyenne.app.ui.AppStrings
import tn.tunimoyenne.app.ui.components.marqueeIfOverflow
import tn.tunimoyenne.app.ui.localizedLabel
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    timetable: List<TimetableSlot>,
    language: AppLanguage,
    strings: AppStrings,
    onGoToTimetable: () -> Unit
) {
    val now = remember { Calendar.getInstance() }
    val currentYear = now.get(Calendar.YEAR)
    val currentMonth = now.get(Calendar.MONTH) + 1
    val currentDay = now.get(Calendar.DAY_OF_MONTH)

    val months = remember(currentYear, currentMonth) {
        TunisianCalendarData.schoolYearMonths(currentYear, currentMonth)
    }

    val initialMonthIdx = remember(months, currentYear, currentMonth) {
        val idx = months.indexOfFirst { it.first == currentYear && it.second == currentMonth }
        if (idx >= 0) idx else 0
    }

    var selectedMonthIdx by remember { mutableIntStateOf(initialMonthIdx) }
    val (displayYear, displayMonth) = months[selectedMonthIdx]

    var selectedDay by remember(displayYear, displayMonth) {
        mutableIntStateOf(
            if (displayYear == currentYear && displayMonth == currentMonth) currentDay else 1
        )
    }

    val daysInMonth = TunisianCalendarData.daysInMonth(displayYear, displayMonth)
    val firstDow = TunisianCalendarData.firstDayOfWeekMon1(displayYear, displayMonth) // 1..7
    val selectedEvent = TunisianCalendarData.eventForDate(displayYear, displayMonth, selectedDay, language)
    val selectedDow = TunisianCalendarData.dayOfWeekMon1(displayYear, displayMonth, selectedDay)
    val dayOfWeekTn = DayOfWeekTn.entries.firstOrNull { it.index == selectedDow }
    val isDayOff = selectedEvent?.type == CalendarEventType.NATIONAL_HOLIDAY ||
        selectedEvent?.type == CalendarEventType.RELIGIOUS_HOLIDAY ||
        selectedEvent?.type == CalendarEventType.VACATION
    val dayClasses = if (dayOfWeekTn != null && !isDayOff) {
        timetable.filter { it.day == dayOfWeekTn }
    } else {
        emptyList()
    }
    val summaryEvents = remember(currentYear, currentMonth, language) {
        TunisianCalendarData.yearlySummaryEvents(currentYear, currentMonth, language)
    }

    fun eventColor(type: CalendarEventType): Color = when (type) {
        CalendarEventType.NATIONAL_HOLIDAY -> Color(0xFFD90429)
        CalendarEventType.RELIGIOUS_HOLIDAY -> Color(0xFF7C3AED)
        CalendarEventType.VACATION -> Color(0xFFD97706)
        CalendarEventType.SCHOOL_MILESTONE -> Color(0xFF0D9488)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Month Selector Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                months.forEachIndexed { idx, (y, m) ->
                    val selected = idx == selectedMonthIdx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedMonthIdx = idx }
                    ) {
                        Text(
                            text = "${TunisianCalendarData.monthName(m, language).take(4)} ${y % 100}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Calendar Grid Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${TunisianCalendarData.monthName(displayMonth, language)} $displayYear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LegendDot(color = eventColor(CalendarEventType.NATIONAL_HOLIDAY), label = strings.holidayLabel)
                        LegendDot(color = eventColor(CalendarEventType.RELIGIOUS_HOLIDAY), label = strings.religiousLabel)
                        LegendDot(color = eventColor(CalendarEventType.VACATION), label = strings.vacationLabel)
                        LegendDot(color = eventColor(CalendarEventType.SCHOOL_MILESTONE), label = strings.milestoneLabel)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val headers = TunisianCalendarData.weekdayHeaders(language)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        headers.forEach { h ->
                            Text(
                                text = h,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val leadingBlanks = firstDow - 1
                    val totalCells = leadingBlanks + daysInMonth
                    val rows = (totalCells + 6) / 7

                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - leadingBlanks + 1
                                if (dayNum in 1..daysInMonth) {
                                    val event = TunisianCalendarData.eventForDate(displayYear, displayMonth, dayNum, language)
                                    val isSelected = dayNum == selectedDay
                                    val isToday = displayYear == currentYear && displayMonth == currentMonth && dayNum == currentDay
                                    val dotColor = event?.let { eventColor(it.type) }

                                    val cellBg = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        dotColor != null -> dotColor.copy(alpha = 0.14f)
                                        isToday -> MaterialTheme.colorScheme.surfaceVariant
                                        else -> Color.Transparent
                                    }

                                    val textColor = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        event?.type == CalendarEventType.NATIONAL_HOLIDAY -> MaterialTheme.colorScheme.primary
                                        event?.type == CalendarEventType.RELIGIOUS_HOLIDAY -> Color(0xFF7C3AED)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellBg)
                                            .clickable { selectedDay = dayNum },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected || isToday || event != null) FontWeight.Bold else FontWeight.Normal,
                                                color = textColor
                                            )
                                            if (dotColor != null && !isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        // Selected Day Info + Emploi for that day
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${dayOfWeekTn?.localizedLabel(language) ?: strings.sundayLabel} $selectedDay ${TunisianCalendarData.monthName(displayMonth, language)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = onGoToTimetable) {
                            Text(strings.editSchedule, maxLines = 1)
                        }
                    }

                    if (selectedEvent != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val evColor = eventColor(selectedEvent.type)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = evColor.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = evColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = selectedEvent.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = selectedEvent.type.localizedLabel(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (!isDayOff && dayClasses.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        dayClasses.forEach { slot ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${slot.startTime}–${slot.endTime}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = slot.subjectName + if (slot.room.isNotBlank()) " (${slot.room})" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.marqueeIfOverflow()
                                )
                            }
                        }
                    } else if (selectedEvent == null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (dayOfWeekTn == null) strings.restSunday else strings.noClassDay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Official Yearly Holidays & Vacations List
        item {
            Text(
                text = strings.holidaysTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(summaryEvents) { ev ->
            val dotColor = eventColor(ev.type)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(ev.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow())
                            Text(ev.type.localizedLabel(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, modifier = Modifier.marqueeIfOverflow())
                        }
                    }
                    Text(
                        text = ev.dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = dotColor
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
