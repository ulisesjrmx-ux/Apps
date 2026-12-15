package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DayRecordStatus
import com.example.ui.InvictoUiState
import com.example.ui.components.DayLogDialog
import com.example.ui.components.SosPanicDialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.util.DateUtils
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: InvictoUiState,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenShieldTab: () -> Unit,
    onOpenControlTab: () -> Unit,
    onMarkToday: (DayRecordStatus, String) -> Unit,
    onUrgeOvercomeFromSos: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSosDialog by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }

    val todayEpoch = DateUtils.todayEpochDay(uiState.nowMillis)
    val todayRecord = uiState.dayRecordsMap[todayEpoch]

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
                AccessibilityStatusBanner(
                    isEnabled = uiState.isAccessibilityEnabled,
                    onActivateClick = onOpenAccessibilitySettings,
                    onConfigureClick = onOpenShieldTab
                )
            }

            item {
                HeroStreakCard(
                    uiState = uiState
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showSosDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag("home_sos_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAlert,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.panic_button_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Calma rápida",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showCheckInDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag("home_checkin_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.checkin_button_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (todayRecord?.status) {
                                    DayRecordStatus.URGE_OVERCOME.name -> "Impulso vencido"
                                    DayRecordStatus.RELAPSE.name -> "Reinicio hoy"
                                    DayRecordStatus.CLEAN.name -> "Día limpio"
                                    else -> "Marcar estado"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = "Bloqueos hoy",
                        value = uiState.attemptsToday.toString(),
                        subtitle = "${uiState.totalAttempts} totales",
                        icon = Icons.Default.Security,
                        accent = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Impulsos vencidos",
                        value = uiState.config.totalUrgesOvercome.toString(),
                        subtitle = "Mejor racha: ${maxOf(uiState.config.bestStreakDays, uiState.streakBreakdown.days)}d",
                        icon = Icons.Default.LocalFireDepartment,
                        accent = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenControlTab)
                        .testTag("home_why_card"),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MI PORQUÉ",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "“${uiState.config.personalWhy}”",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar propósito",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSosDialog) {
        SosPanicDialog(
            personalWhy = uiState.config.personalWhy,
            streakDays = uiState.streakBreakdown.days,
            onOvercameUrge = {
                onUrgeOvercomeFromSos()
                showSosDialog = false
            },
            onDismiss = { showSosDialog = false }
        )
    }

    if (showCheckInDialog) {
        val initialStatus = runCatching {
            DayRecordStatus.valueOf(todayRecord?.status ?: DayRecordStatus.CLEAN.name)
        }.getOrDefault(DayRecordStatus.CLEAN)

        DayLogDialog(
            title = "Registro de hoy",
            initialStatus = initialStatus,
            initialNote = todayRecord?.note.orEmpty(),
            onSave = { status, note ->
                onMarkToday(status, note)
                showCheckInDialog = false
            },
            onDismiss = { showCheckInDialog = false }
        )
    }
}

@Composable
private fun AccessibilityStatusBanner(
    isEnabled: Boolean,
    onActivateClick: () -> Unit,
    onConfigureClick: () -> Unit
) {
    val bgColor = if (isEnabled) EmeraldDeep.copy(alpha = 0.55f) else CrimsonDeep.copy(alpha = 0.75f)
    val borderColor = if (isEnabled) EmeraldAccent.copy(alpha = 0.7f) else CrimsonAlert
    val iconTint = if (isEnabled) EmeraldAccent else CrimsonAlert

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { if (isEnabled) onConfigureClick() else onActivateClick() }
            .padding(16.dp)
            .testTag("accessibility_status_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Default.Shield else Icons.Default.Warning,
                    contentDescription = if (isEnabled) "Escudo activo" else "Escudo inactivo",
                    tint = iconTint
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnabled) {
                        stringResource(R.string.shield_active_title)
                    } else {
                        stringResource(R.string.shield_inactive_title)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = if (isEnabled) {
                        stringResource(R.string.shield_active_desc)
                    } else {
                        stringResource(R.string.shield_inactive_desc)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        AnimatedVisibility(visible = !isEnabled) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "Pasos: Ajustes → Accesibilidad → Apps instaladas → Escudo Invicto → Activar.",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onActivateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("activate_accessibility_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_activate_accessibility),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStreakCard(uiState: InvictoUiState) {
    val b = uiState.streakBreakdown
    val clockStr = String.format(Locale.US, "%02d:%02d:%02d", b.hours, b.minutes, b.seconds)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(26.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_shield_hero),
            contentDescription = "Fortaleza Invicto",
            modifier = Modifier
                .matchParentSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.35f),
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RACHA ACTUAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianCard.copy(alpha = 0.85f))
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = clockStr,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmeraldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${b.days}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 56.sp,
                    color = Color.White,
                    lineHeight = 58.sp,
                    modifier = Modifier.testTag("streak_days_text")
                )
                Text(
                    text = if (b.days == 1) "día invicto" else "días invicto",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Próximo hito: ${uiState.nextMilestone.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${b.days}/${uiState.nextMilestone.days} d",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { uiState.milestoneProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = GoldAccent,
                trackColor = ObsidianBg.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}
