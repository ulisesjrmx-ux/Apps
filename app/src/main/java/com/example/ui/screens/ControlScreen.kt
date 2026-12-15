package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.service.BiometricLockHelper
import com.example.ui.InvictoUiState
import com.example.ui.components.PatienceUnlockDialog
import com.example.ui.components.SetupPinDialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard

@Composable
fun ControlScreen(
    uiState: InvictoUiState,
    onSavePersonalWhy: (String) -> Unit,
    onToggleBiometricLock: (Boolean) -> Unit,
    onSaveCustomPin: (String) -> Unit,
    onGrantTempUnlock: () -> Unit,
    onRevokeTempUnlock: () -> Unit,
    onResetStreak: (String) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAppDetailsSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val hasSystemBiometrics = remember(context) {
        BiometricLockHelper.canUseSystemBiometrics(context)
    }

    var whyDraft by remember(uiState.config.personalWhy) {
        mutableStateOf(uiState.config.personalWhy)
    }
    var savedBanner by remember { mutableStateOf(false) }
    var biometricError by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var enableLockAfterPin by remember { mutableStateOf(false) }
    var showPatienceDialog by remember { mutableStateOf(false) }
    var showRelapseDialog by remember { mutableStateOf(false) }
    var relapseNote by remember { mutableStateOf("") }

    val tempUnlockRemainingMs = (uiState.config.unlockTempUntil - uiState.nowMillis).coerceAtLeast(0L)
    val tempUnlockActive = tempUnlockRemainingMs > 0L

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
                Column {
                    Text(
                        text = "Propósito y Control",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Tu motivación personal, huella y controles anti-impulso",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Biometric / Fingerprint & PIN Lock card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "BLOQUEO CON HUELLA Y PIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = if (uiState.config.biometricLockEnabled) {
                                    EmeraldAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pedir huella / PIN al abrir",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (hasSystemBiometrics) {
                                        "Protege tu racha, reglas y ajustes con tu huella o clave del teléfono."
                                    } else {
                                        "Sin huella del sistema: se usará tu PIN de respaldo de 4-6 dígitos."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.config.biometricLockEnabled,
                                onCheckedChange = { wantEnable ->
                                    biometricError = null
                                    if (wantEnable) {
                                        if (hasSystemBiometrics && activity != null) {
                                            BiometricLockHelper.authenticate(
                                                activity = activity,
                                                title = "Activar bloqueo con huella",
                                                subtitle = "Confirma tu huella para proteger Invicto",
                                                onSuccess = { onToggleBiometricLock(true) },
                                                onError = { msg -> biometricError = msg }
                                            )
                                        } else if (uiState.config.customPin.length >= 4) {
                                            onToggleBiometricLock(true)
                                        } else {
                                            enableLockAfterPin = true
                                            showPinDialog = true
                                        }
                                    } else {
                                        if (hasSystemBiometrics && activity != null) {
                                            BiometricLockHelper.authenticate(
                                                activity = activity,
                                                title = "Desactivar bloqueo",
                                                subtitle = "Confirma tu huella para desactivar el bloqueo",
                                                onSuccess = { onToggleBiometricLock(false) },
                                                onError = { msg -> biometricError = msg }
                                            )
                                        } else {
                                            onToggleBiometricLock(false)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("switch_biometric_lock")
                            )
                        }

                        if (!biometricError.isNullOrBlank()) {
                            Text(
                                text = biometricError.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAlert
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                enableLockAfterPin = false
                                showPinDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("setup_pin_button")
                        ) {
                            Icon(imageVector = Icons.Default.Pin, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text(
                                if (uiState.config.customPin.isNotEmpty()) {
                                    "Cambiar o quitar PIN de respaldo"
                                } else {
                                    "Configurar PIN de respaldo (opcional)"
                                }
                            )
                        }
                    }
                }
            }

            // Personal Why editor
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "MI PORQUÉ PERSONAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Este mensaje aparece en pantalla cada vez que el escudo bloquea algo o pulsas SOS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = whyDraft,
                            onValueChange = {
                                whyDraft = it
                                savedBanner = false
                            },
                            label = { Text("¿Por qué elegiste dejar esto?") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_why_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (savedBanner) {
                                Text(
                                    text = "Propósito guardado",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent
                                )
                            } else {
                                Spacer(modifier = Modifier)
                            }
                            Button(
                                onClick = {
                                    if (whyDraft.isNotBlank()) {
                                        onSavePersonalWhy(whyDraft)
                                        savedBanner = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("save_why_button")
                            ) {
                                Text("Guardar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Anti-disable lock management
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "DESBLOQUEO TEMPORAL DE AJUSTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (tempUnlockActive) {
                            val mins = (tempUnlockRemainingMs / 60_000L).toInt()
                            val secs = ((tempUnlockRemainingMs % 60_000L) / 1000L).toInt()
                            Text(
                                text = "Pausa activa: ${mins}m ${secs}s restantes para ajustes del sistema.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Button(
                                onClick = onRevokeTempUnlock,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Re-activar blindaje ahora", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Si activaste el Escudo Anti-Desactivación y necesitas entrar a Ajustes legítimamente, solicita una ventana de 5 minutos pasando la pausa de 20 segundos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { showPatienceDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("request_temp_unlock_button")
                            ) {
                                Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.padding(4.dp))
                                Text("Solicitar 5 min en Ajustes")
                            }
                        }
                    }
                }
            }

            // System shortcuts
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ACCESOS DEL SISTEMA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = onOpenAccessibilitySettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AccessibilityNew, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Abrir Ajustes de Accesibilidad")
                        }
                        OutlinedButton(
                            onClick = onOpenAppDetailsSettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Settings, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Info de la App y Permisos")
                        }
                    }
                }
            }

            // Honest Reset
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "REINICIO HONESTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonAlert,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Si tuviste una recaída, regístrala con honestidad. Tu mejor racha queda guardada y hoy vuelves a empezar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showRelapseDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_streak_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = CrimsonAlert
                            )
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Reiniciar racha hoy", color = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        SetupPinDialog(
            initialHasPin = uiState.config.customPin.isNotEmpty(),
            onSavePin = { pin ->
                onSaveCustomPin(pin)
                if (enableLockAfterPin) {
                    onToggleBiometricLock(true)
                }
                enableLockAfterPin = false
                showPinDialog = false
            },
            onClearPin = {
                onSaveCustomPin("")
                if (!hasSystemBiometrics) {
                    onToggleBiometricLock(false)
                }
                showPinDialog = false
            },
            onDismiss = {
                enableLockAfterPin = false
                showPinDialog = false
            }
        )
    }

    if (showPatienceDialog) {
        PatienceUnlockDialog(
            personalWhy = uiState.config.personalWhy,
            onUnlocked = {
                onGrantTempUnlock()
                showPatienceDialog = false
            },
            onDismiss = { showPatienceDialog = false }
        )
    }

    if (showRelapseDialog) {
        AlertDialog(
            onDismissRequest = { showRelapseDialog = false },
            title = { Text("Registrar recaída y reiniciar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Anota qué la detonó para aprender y protegerte mejor la próxima vez:")
                    OutlinedTextField(
                        value = relapseNote,
                        onValueChange = { relapseNote = it },
                        label = { Text("Reflexión breve (opcional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStreak(relapseNote)
                        relapseNote = ""
                        showRelapseDialog = false
                    }
                ) {
                    Text("Confirmar reinicio", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRelapseDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
