package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CalendarEvent
import com.example.data.model.CategoryScope
import com.example.data.model.EventCategory
import com.example.data.model.EventDateUtils
import com.example.data.model.EventReminderOptions
import com.example.data.model.FamilyCategory
import com.example.data.model.WorkSchedule
import com.example.data.model.WorkShiftUtils
import com.example.data.model.coversDayKey
import com.example.data.model.formatSpanSummary
import com.example.data.model.resolvedReminders
import com.example.data.preferences.AppDesignStyle
import com.example.ui.FamilyWallViewModel
import com.example.ui.theme.LocalDesignStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: FamilyWallViewModel,
    modifier: Modifier = Modifier
) {
    val events by viewModel.filteredEvents.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val eventCategories = remember(allCategories) {
        allCategories.filter { it.scope == CategoryScope.EVENT.name }
    }
    val selectedMember by viewModel.selectedMemberFilter.collectAsStateWithLifecycle()
    val selectedDateMillis by viewModel.selectedCalendarDateMillis.collectAsStateWithLifecycle()
    val joseShiftSchedule by viewModel.joseShiftSchedule.collectAsStateWithLifecycle()
    val appearance by viewModel.appearanceSettings.collectAsStateWithLifecycle()

    val isBento = LocalDesignStyle.current == AppDesignStyle.NORDIC_BENTO
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val initialCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var showAllEvents by remember { mutableStateOf(false) }
    var showJoseShiftDialog by remember { mutableStateOf(false) }

    val todayKey = remember { EventDateUtils.dayKey(System.currentTimeMillis()) }
    val selectedDayKey = remember(selectedDateMillis) { EventDateUtils.dayKey(selectedDateMillis) }

    val monthTitle = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
            .format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }

    val calendarCells = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayDow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        val leadingEmpty = if (firstDayDow == Calendar.SUNDAY) 6 else firstDayDow - 2
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<Pair<Int?, Long?>>()
        repeat(leadingEmpty) { cells.add(null to null) }
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            cells.add(day to cal.timeInMillis)
        }
        while (cells.size % 7 != 0) {
            cells.add(null to null)
        }
        cells.chunked(7)
    }

    val eventsByDay = remember(events, calendarCells) {
        val map = mutableMapOf<Long, List<CalendarEvent>>()
        calendarCells.flatten().forEach { (_, millis) ->
            if (millis != null) {
                val k = EventDateUtils.dayKey(millis)
                map[k] = events.filter { it.coversDayKey(k) }
            }
        }
        map
    }

    val visibleEvents = remember(events, selectedDayKey, showAllEvents) {
        if (showAllEvents) events
        else events.filter { it.coversDayKey(selectedDayKey) }
    }

    val selectedDateLabel = remember(selectedDateMillis) {
        SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
            .format(Date(selectedDateMillis))
            .replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedMember == "Todos") "CALENDARIO FAMILIAR" else "AGENDA · ${selectedMember.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Agenda mensual",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.openManageCategories(CategoryScope.EVENT) },
                            modifier = Modifier.testTag("calendar_manage_categories_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Category,
                                contentDescription = "Gestionar categorías de agenda",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (!showAllEvents) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showAllEvents = !showAllEvents }
                                .testTag("calendar_toggle_all_button")
                        ) {
                            Text(
                                text = if (showAllEvents) "Ver solo día" else "Ver todos (${events.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (!showAllEvents) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Monthly Calendar Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Month controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (displayedMonth == 0) {
                                        displayedMonth = 11
                                        displayedYear -= 1
                                    } else {
                                        displayedMonth -= 1
                                    }
                                },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Mes anterior"
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = monthTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            val now = Calendar.getInstance()
                                            displayedYear = now.get(Calendar.YEAR)
                                            displayedMonth = now.get(Calendar.MONTH)
                                            viewModel.selectCalendarDate(now.timeInMillis)
                                        }
                                        .testTag("calendar_today_button")
                                ) {
                                    Text(
                                        text = "Hoy",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (displayedMonth == 11) {
                                        displayedMonth = 0
                                        displayedYear += 1
                                    } else {
                                        displayedMonth += 1
                                    }
                                },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Mes siguiente"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Jose shift bar: quick configure & 1-tap M/T visibility toggle
                        val isShiftConfigured = joseShiftSchedule?.enabled == true
                        val showShiftColumn = isShiftConfigured && appearance.showJoseShiftInCalendar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isShiftConfigured) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showJoseShiftDialog = true }
                                    .testTag("calendar_jose_shift_config_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = if (isShiftConfigured) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isShiftConfigured) "Turno Jose (M/T)" else "Configurar turno Jose",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isShiftConfigured) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isShiftConfigured) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (showShiftColumn) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            viewModel.setShowJoseShiftInCalendar(!appearance.showJoseShiftInCalendar)
                                        }
                                        .testTag("calendar_jose_shift_toggle_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (showShiftColumn) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                            contentDescription = if (showShiftColumn) "Ocultar M/T" else "Mostrar M/T",
                                            tint = if (showShiftColumn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (showShiftColumn) "M/T visible" else "M/T oculto",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (showShiftColumn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Weekday headers (optional J + L M X J V S D)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showShiftColumn) {
                                Box(
                                    modifier = Modifier.width(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "J",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            listOf("L", "M", "X", "J", "V", "S", "D").forEach { dow ->
                                Text(
                                    text = dow,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Calendar weeks
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            calendarCells.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (showShiftColumn) {
                                        val firstCellMillis = week.firstNotNullOfOrNull { it.second }
                                        val shift = if (firstCellMillis != null && joseShiftSchedule != null) {
                                            WorkShiftUtils.shiftForWeekMonday(
                                                weekMondayMillis = firstCellMillis,
                                                anchorMondayKey = joseShiftSchedule!!.anchorMondayKey,
                                                anchorShift = joseShiftSchedule!!.anchorShift
                                            )
                                        } else null
                                        Box(
                                            modifier = Modifier
                                                .width(26.dp)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { showJoseShiftDialog = true }
                                                .testTag("jose_shift_week_badge_${shift ?: "none"}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (shift != null) {
                                                val isMorning = shift == "M"
                                                val badgeBg = when {
                                                    isMorning && isDark -> Color(0xFF92400E).copy(alpha = 0.55f)
                                                    isMorning -> Color(0xFFFEF3C7)
                                                    isDark -> Color(0xFF3730A3).copy(alpha = 0.55f)
                                                    else -> Color(0xFFE0E7FF)
                                                }
                                                val badgeFg = when {
                                                    isMorning && isDark -> Color(0xFFFCD34D)
                                                    isMorning -> Color(0xFFB45309)
                                                    isDark -> Color(0xFFA5B4FC)
                                                    else -> Color(0xFF3730A3)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(7.dp),
                                                    color = badgeBg
                                                ) {
                                                    Text(
                                                        text = shift,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = badgeFg,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    week.forEach { (dayNum, cellMillis) ->
                                        if (dayNum == null || cellMillis == null) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            )
                                        } else {
                                            val k = EventDateUtils.dayKey(cellMillis)
                                            val isSelected = k == selectedDayKey
                                            val isToday = k == todayKey
                                            val dayEvents = eventsByDay[k].orEmpty()

                                            val cellShape = if (isBento) RoundedCornerShape(12.dp) else CircleShape
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .clip(cellShape)
                                                    .background(
                                                        when {
                                                            isSelected -> MaterialTheme.colorScheme.primary
                                                            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .then(
                                                        if (isToday && !isSelected) Modifier.border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.primary,
                                                            cellShape
                                                        ) else Modifier
                                                    )
                                                    .clickable {
                                                        viewModel.selectCalendarDate(cellMillis)
                                                        showAllEvents = false
                                                    }
                                                    .testTag("calendar_cell_$dayNum"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = "$dayNum",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = when {
                                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                                            isToday -> MaterialTheme.colorScheme.primary
                                                            else -> MaterialTheme.colorScheme.onSurface
                                                        }
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier.height(10.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (dayEvents.isNotEmpty()) {
                                                            val hasOverflow = dayEvents.size > 5
                                                            val visibleDotEvents = if (hasOverflow) dayEvents.take(4) else dayEvents
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                                modifier = if (isSelected) {
                                                                    Modifier
                                                                        .clip(RoundedCornerShape(50))
                                                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                                                                        .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                                                } else {
                                                                    Modifier
                                                                }
                                                            ) {
                                                                visibleDotEvents.forEach { ev ->
                                                                    val dotColor = runCatching {
                                                                        Color(android.graphics.Color.parseColor(ev.memberColorHex))
                                                                    }.getOrDefault(MaterialTheme.colorScheme.secondary)
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(5.dp)
                                                                            .clip(CircleShape)
                                                                            .background(dotColor)
                                                                    )
                                                                }
                                                                if (hasOverflow) {
                                                                    Text(
                                                                        text = "+",
                                                                        fontSize = 8.sp,
                                                                        lineHeight = 8.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = MaterialTheme.colorScheme.onSurface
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
                            }
                        }
                    }
                }
            }

            // Events section header
            item {
                Text(
                    text = if (showAllEvents) "Todos los eventos (${visibleEvents.size})" else "$selectedDateLabel (${visibleEvents.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (visibleEvents.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Event,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Día despejado",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pulsa 'Nuevo evento' para programar citas o actividades en esta fecha.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(visibleEvents, key = { it.id }) { event ->
                    CalendarEventCard(
                        event = event,
                        eventCategories = eventCategories,
                        dateLabel = viewModel.formatEventDate(event.dateEpochMillis),
                        onEdit = { viewModel.startEditingEvent(event) },
                        onTriggerNotification = { viewModel.triggerEventNotification(event) },
                        onDelete = { viewModel.deleteCalendarEvent(event) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { viewModel.setShowAddEventDialog(true) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Nuevo evento", style = MaterialTheme.typography.labelLarge) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_event_fab")
        )
    }

    if (showJoseShiftDialog) {
        JoseShiftConfigDialog(
            initialSchedule = joseShiftSchedule,
            selectedDateMillis = selectedDateMillis,
            onDismiss = { showJoseShiftDialog = false },
            onSave = { anchorMondayKey, anchorShift, enabled ->
                viewModel.saveJoseShiftSchedule(
                    anchorMondayKey = anchorMondayKey,
                    anchorShift = anchorShift,
                    enabled = enabled
                )
                showJoseShiftDialog = false
            }
        )
    }
}

@Composable
private fun JoseShiftConfigDialog(
    initialSchedule: WorkSchedule?,
    selectedDateMillis: Long,
    onDismiss: () -> Unit,
    onSave: (anchorMondayKey: String, anchorShift: String, enabled: Boolean) -> Unit
) {
    val currentMondayKey = remember { EventDateUtils.weekMondayKey(System.currentTimeMillis()) }
    val selectedDayMondayKey = remember(selectedDateMillis) { EventDateUtils.weekMondayKey(selectedDateMillis) }

    val defaultAnchorKey = remember(initialSchedule, currentMondayKey) {
        initialSchedule?.anchorMondayKey?.takeIf {
            EventDateUtils.parseDateKeyNoonMillis(it) != null
        } ?: currentMondayKey
    }
    var enabled by remember(initialSchedule) { mutableStateOf(initialSchedule?.enabled ?: true) }
    var anchorMondayKey by remember(defaultAnchorKey) { mutableStateOf(defaultAnchorKey) }
    var anchorShift by remember(initialSchedule) {
        mutableStateOf(
            if (initialSchedule?.anchorShift.equals("T", ignoreCase = true)) "T" else "M"
        )
    }

    val formatMondayLabel: (String) -> String = { mondayKey ->
        val millis = EventDateUtils.parseDateKeyNoonMillis(mondayKey) ?: System.currentTimeMillis()
        "Lun " + SimpleDateFormat("d MMM", Locale("es", "ES")).format(Date(millis))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Horario de Jose (M / T)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Alterna automáticamente 1 semana de Mañana (M) y 1 semana de Tarde (T) al inicio de cada semana en la agenda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Activar rotación semanal",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        modifier = Modifier.testTag("jose_shift_enabled_switch")
                    )
                }

                if (enabled) {
                    Text(
                        text = "Semana de referencia",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val weekOptions = buildList {
                        add(currentMondayKey to "Semana actual (${formatMondayLabel(currentMondayKey)})")
                        if (selectedDayMondayKey != currentMondayKey) {
                            add(selectedDayMondayKey to "Semana elegida (${formatMondayLabel(selectedDayMondayKey)})")
                        }
                        if (defaultAnchorKey != currentMondayKey && defaultAnchorKey != selectedDayMondayKey) {
                            add(defaultAnchorKey to "Guardada (${formatMondayLabel(defaultAnchorKey)})")
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        weekOptions.forEach { (key, label) ->
                            val picked = anchorMondayKey == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (picked) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { anchorMondayKey = key }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (picked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Turno en esa semana (${formatMondayLabel(anchorMondayKey)})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("M" to "☀️ M · Mañana", "T" to "🌙 T · Tarde").forEach { (code, label) ->
                            val picked = anchorShift == code
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { anchorShift = code }
                                    .testTag("jose_shift_pick_$code")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (picked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(anchorMondayKey, anchorShift, enabled) },
                modifier = Modifier.testTag("jose_shift_save_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun CalendarEventCard(
    event: CalendarEvent,
    eventCategories: List<FamilyCategory>,
    dateLabel: String,
    onEdit: () -> Unit,
    onTriggerNotification: () -> Unit,
    onDelete: () -> Unit
) {
    val memberColor = runCatching {
        Color(android.graphics.Color.parseColor(event.memberColorHex))
    }.getOrDefault(MaterialTheme.colorScheme.primary)
    val categoryEmoji = eventCategories.firstOrNull {
        it.name.equals(event.category, ignoreCase = true)
    }?.emoji ?: EventCategory.fromString(event.category).emoji
    val spanSummary = event.formatSpanSummary(dateLabel)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onEdit)
            .testTag("calendar_event_${event.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.width(60.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (event.allDay) {
                    Text(
                        text = "Todo\nel día",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = event.startTime,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = event.endTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(memberColor)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$categoryEmoji ${spanSummary.uppercase()} · ${event.assignedMemberName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = memberColor,
                        modifier = Modifier.weight(1f)
                    )

                    Row {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Editar evento",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Eliminar evento",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (event.location.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (event.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val remindersText = event.resolvedReminders()
                        .joinToString(", ") { EventReminderOptions.formatShort(it) }
                    Text(
                        text = "Avisos: $remindersText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    OutlinedButton(
                        onClick = onTriggerNotification,
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Probar aviso",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
