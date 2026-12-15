package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DayRecordStatus
import com.example.ui.INVICTO_MILESTONES
import com.example.ui.InvictoUiState
import com.example.ui.components.DayLogDialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.util.DateUtils

@Composable
fun CalendarScreen(
    uiState: InvictoUiState,
    onMonthDelta: (Int) -> Unit,
    onSelectDay: (Long) -> Unit,
    onSaveDay: (Long, DayRecordStatus, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingEpochDay by remember { mutableStateOf<Long?>(null) }

    val year = uiState.selectedYear
    val month = uiState.selectedMonth
    val daysInMonth = DateUtils.daysInMonth(year, month)
    val leadingBlanks = DateUtils.firstWeekdayOffsetMondayZero(year, month)
    val todayEpoch = DateUtils.todayEpochDay(uiState.nowMillis)
    val streakStartEpoch = DateUtils.todayEpochDay(uiState.config.streakStartTimestamp)

    // Monthly statistics
    var cleanInMonth = 0
    var relapseInMonth = 0
    for (d in 1..daysInMonth) {
        val eDay = DateUtils.ymdToEpochDay(year, month, d)
        if (eDay > todayEpoch) continue
        val rec = uiState.dayRecordsMap[eDay]
        when {
            rec?.status == DayRecordStatus.RELAPSE.name -> relapseInMonth++
            rec != null -> cleanInMonth++
            eDay >= streakStartEpoch -> cleanInMonth++
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Calendario de Racha",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Cada día verde fortalece tu mente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldDeep.copy(alpha = 0.6f))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "$cleanInMonth limpios",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmeraldAccent
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onMonthDelta(-1) },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Mes anterior",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = DateUtils.monthTitleSpanish(year, month),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { onMonthDelta(1) },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Mes siguiente",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Weekday labels
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("L", "M", "X", "J", "V", "S", "D").forEach { wd ->
                                Text(
                                    text = wd,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Calendar grid rows
                        val totalCells = leadingBlanks + daysInMonth
                        val rows = (totalCells + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val index = r * 7 + c
                                        val dayNum = index - leadingBlanks + 1
                                        if (dayNum < 1 || dayNum > daysInMonth) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        } else {
                                            val eDay = DateUtils.ymdToEpochDay(year, month, dayNum)
                                            val rec = uiState.dayRecordsMap[eDay]
                                            val implicitClean = rec == null && eDay in streakStartEpoch..todayEpoch
                                            val status = when {
                                                rec?.status == DayRecordStatus.RELAPSE.name -> DayRecordStatus.RELAPSE
                                                rec?.status == DayRecordStatus.URGE_OVERCOME.name -> DayRecordStatus.URGE_OVERCOME
                                                rec?.status == DayRecordStatus.CLEAN.name || implicitClean -> DayRecordStatus.CLEAN
                                                else -> null
                                            }
                                            CalendarDayCell(
                                                dayNumber = dayNum,
                                                status = status,
                                                isToday = eDay == todayEpoch,
                                                isSelected = eDay == uiState.selectedEpochDay,
                                                isFuture = eDay > todayEpoch,
                                                onClick = {
                                                    if (eDay <= todayEpoch) {
                                                        onSelectDay(eDay)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendDot("Limpio", EmeraldAccent)
                            LegendDot("Impulso vencido", GoldAccent)
                            LegendDot("Recaída", CrimsonAlert)
                        }
                    }
                }
            }

            // Selected Day Detail Card
            item {
                val selEpoch = uiState.selectedEpochDay
                val selRec = uiState.dayRecordsMap[selEpoch]
                val implicitClean = selRec == null && selEpoch in streakStartEpoch..todayEpoch
                val displayStatus = when {
                    selRec?.status == DayRecordStatus.RELAPSE.name -> "Recaída registrada"
                    selRec?.status == DayRecordStatus.URGE_OVERCOME.name -> "Impulso superado"
                    selRec?.status == DayRecordStatus.CLEAN.name || implicitClean -> "Día limpio"
                    else -> "Sin registro"
                }
                val accent = when {
                    selRec?.status == DayRecordStatus.RELAPSE.name -> CrimsonAlert
                    selRec?.status == DayRecordStatus.URGE_OVERCOME.name -> GoldAccent
                    selRec?.status == DayRecordStatus.CLEAN.name || implicitClean -> EmeraldAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = DateUtils.formatYmdSpanish(selEpoch),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = displayStatus,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = { editingEpochDay = selEpoch },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("calendar_edit_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Editar", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (!selRec?.note.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = selRec?.note.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Milestones strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Hitos de Racha",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    val best = maxOf(uiState.config.bestStreakDays, uiState.streakBreakdown.days)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(INVICTO_MILESTONES) { milestone ->
                            val unlocked = best >= milestone.days
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (unlocked) GoldDeep.copy(alpha = 0.6f) else ObsidianCard
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .width(126.dp)
                                    .border(
                                        1.dp,
                                        if (unlocked) GoldAccent else ObsidianBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (unlocked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${milestone.days}d",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) GoldAccent else Color.White
                                    )
                                    Text(
                                        text = milestone.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingEpochDay?.let { targetDay ->
        val rec = uiState.dayRecordsMap[targetDay]
        val initialStatus = runCatching {
            DayRecordStatus.valueOf(rec?.status ?: DayRecordStatus.CLEAN.name)
        }.getOrDefault(DayRecordStatus.CLEAN)

        DayLogDialog(
            title = DateUtils.formatYmdSpanish(targetDay),
            initialStatus = initialStatus,
            initialNote = rec?.note.orEmpty(),
            onSave = { status, note ->
                onSaveDay(targetDay, status, note)
                editingEpochDay = null
            },
            onDismiss = { editingEpochDay = null }
        )
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    status: DayRecordStatus?,
    isToday: Boolean,
    isSelected: Boolean,
    isFuture: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (status) {
        DayRecordStatus.CLEAN -> EmeraldDeep.copy(alpha = 0.72f)
        DayRecordStatus.URGE_OVERCOME -> GoldDeep.copy(alpha = 0.78f)
        DayRecordStatus.RELAPSE -> CrimsonDeep.copy(alpha = 0.72f)
        null -> ObsidianSurface
    }
    val borderColor = when {
        isSelected -> Color.White
        isToday -> EmeraldAccent
        status == DayRecordStatus.URGE_OVERCOME -> GoldAccent.copy(alpha = 0.7f)
        status == DayRecordStatus.CLEAN -> EmeraldAccent.copy(alpha = 0.45f)
        status == DayRecordStatus.RELAPSE -> CrimsonAlert.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFuture) ObsidianBg.copy(alpha = 0.45f) else bgColor)
            .border(
                width = if (isSelected || isToday) 1.8.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = !isFuture, onClick = onClick)
            .testTag("calendar_day_$dayNumber"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = dayNumber.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isFuture) Color.Gray.copy(alpha = 0.45f) else Color.White
            )
            when (status) {
                DayRecordStatus.CLEAN -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Día limpio",
                    tint = EmeraldAccent,
                    modifier = Modifier.size(11.dp)
                )
                DayRecordStatus.URGE_OVERCOME -> Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Impulso superado",
                    tint = GoldAccent,
                    modifier = Modifier.size(11.dp)
                )
                DayRecordStatus.RELAPSE -> Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Recaída",
                    tint = CrimsonAlert,
                    modifier = Modifier.size(11.dp)
                )
                null -> Spacer(modifier = Modifier.height(11.dp))
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
