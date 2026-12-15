package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.data.BlocklistDefaults
import com.example.data.local.RuleType
import com.example.service.BiometricLockHelper
import com.example.ui.InvictoUiState
import com.example.ui.components.PatienceUnlockDialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.util.DateUtils

@Composable
fun ShieldScreen(
    uiState: InvictoUiState,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onToggleBlockIncognito: (Boolean) -> Unit,
    onToggleSettingsLock: (Boolean) -> Unit,
    onAddCustomRule: (String, RuleType) -> Unit,
    onToggleRule: (Long, Boolean) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onClearAttempts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canBiometric = remember(context) { BiometricLockHelper.canUseSystemBiometrics(context) }

    var newPattern by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(RuleType.DOMAIN) }
    var showPatienceToDisableLock by remember { mutableStateOf(false) }

    val tempUnlockActive = uiState.nowMillis < uiState.config.unlockTempUntil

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
                        text = "Escudo Total",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Motor de accesibilidad en tiempo real + reglas personalizadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Accessibility & Battery status card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Servicio de Accesibilidad",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (uiState.isAccessibilityEnabled) {
                                        "Activo: vigilando navegadores y búsquedas"
                                    } else {
                                        "Inactivo: pulsa activar para proteger el dispositivo"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.isAccessibilityEnabled) EmeraldAccent else CrimsonAlert
                                )
                            }
                            Button(
                                onClick = onOpenAccessibilitySettings,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.isAccessibilityEnabled) ObsidianBg else EmeraldAccent,
                                    contentColor = if (uiState.isAccessibilityEnabled) EmeraldAccent else ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("shield_accessibility_button")
                            ) {
                                Text(
                                    text = if (uiState.isAccessibilityEnabled) "Ajustes" else "Activar",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!uiState.isBatteryUnrestricted) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldAccent.copy(alpha = 0.12f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = GoldAccent
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Optimización de batería activa",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Excluye Invicto para evitar que Android cierre el escudo.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                OutlinedButton(onClick = onOpenBatterySettings) {
                                    Text("Abrir")
                                }
                            }
                        }
                    }
                }
            }

            // Protection Toggles
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "NIVELES DE PROTECCIÓN",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )

                        ProtectionSwitchRow(
                            icon = Icons.Default.Shield,
                            title = "Inspección estricta de contenido",
                            subtitle = "Bloquea palabras explícitas y búsquedas dentro de apps y navegadores.",
                            checked = uiState.config.strictModeEnabled,
                            onCheckedChange = { wantEnabled ->
                                if (!wantEnabled && uiState.config.biometricLockEnabled && canBiometric && activity != null) {
                                    BiometricLockHelper.authenticate(
                                        activity = activity,
                                        title = "Confirmar cambio",
                                        subtitle = "Usa tu huella para desactivar la inspección estricta",
                                        onSuccess = { onToggleStrictMode(false) },
                                        onError = {}
                                    )
                                } else {
                                    onToggleStrictMode(wantEnabled)
                                }
                            },
                            testTag = "switch_strict_mode"
                        )

                        ProtectionSwitchRow(
                            icon = Icons.Default.VisibilityOff,
                            title = "Bloquear Modo Incógnito",
                            subtitle = "Cierra automáticamente pestañas privadas e incógnito.",
                            checked = uiState.config.blockIncognito,
                            onCheckedChange = { wantEnabled ->
                                if (!wantEnabled && uiState.config.biometricLockEnabled && canBiometric && activity != null) {
                                    BiometricLockHelper.authenticate(
                                        activity = activity,
                                        title = "Confirmar cambio",
                                        subtitle = "Usa tu huella para permitir modo incógnito",
                                        onSuccess = { onToggleBlockIncognito(false) },
                                        onError = {}
                                    )
                                } else {
                                    onToggleBlockIncognito(wantEnabled)
                                }
                            },
                            testTag = "switch_block_incognito"
                        )

                        ProtectionSwitchRow(
                            icon = Icons.Default.Lock,
                            title = "Escudo Anti-Desactivación",
                            subtitle = "Impide entrar a Ajustes para apagar o desinstalar Invicto sin pausa de 20s.",
                            checked = uiState.config.settingsLockEnabled,
                            enabled = uiState.isAccessibilityEnabled,
                            onCheckedChange = { wantEnabled ->
                                if (wantEnabled) {
                                    onToggleSettingsLock(true)
                                } else if (tempUnlockActive) {
                                    onToggleSettingsLock(false)
                                } else {
                                    showPatienceToDisableLock = true
                                }
                            },
                            testTag = "switch_settings_lock"
                        )

                        if (!uiState.isAccessibilityEnabled) {
                            Text(
                                text = "Activa primero la Accesibilidad para habilitar el Escudo Anti-Desactivación.",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent
                            )
                        }
                    }
                }
            }

            // Built-in + Custom Blocklist Adder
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
                            text = "LISTA DE BLOQUEO",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Base integrada activa: ${BlocklistDefaults.adultDomains.size} dominios y ${BlocklistDefaults.adultKeywords.size} términos explícitos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedType == RuleType.DOMAIN,
                                onClick = { selectedType = RuleType.DOMAIN },
                                label = { Text("Dominio") }
                            )
                            FilterChip(
                                selected = selectedType == RuleType.KEYWORD,
                                onClick = { selectedType = RuleType.KEYWORD },
                                label = { Text("Palabra") }
                            )
                            FilterChip(
                                selected = selectedType == RuleType.PACKAGE,
                                onClick = { selectedType = RuleType.PACKAGE },
                                label = { Text("App (paquete)") }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newPattern,
                                onValueChange = { newPattern = it },
                                placeholder = {
                                    Text(
                                        when (selectedType) {
                                            RuleType.DOMAIN -> "ej. sitio-distractor.com"
                                            RuleType.KEYWORD -> "ej. palabra detonante"
                                            RuleType.PACKAGE -> "ej. com.reddit.frontpage"
                                        }
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_rule_input")
                            )
                            Button(
                                onClick = {
                                    if (newPattern.isNotBlank()) {
                                        onAddCustomRule(newPattern, selectedType)
                                        newPattern = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("add_custom_rule_button")
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir regla")
                            }
                        }
                    }
                }
            }

            if (uiState.blockedRules.isNotEmpty()) {
                item {
                    Text(
                        text = "Reglas Personalizadas (${uiState.blockedRules.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                items(uiState.blockedRules, key = { it.id }) { rule ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianCard)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.pattern,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (rule.type) {
                                    RuleType.DOMAIN.name -> "Dominio"
                                    RuleType.PACKAGE.name -> "Aplicación"
                                    else -> "Palabra clave"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent
                            )
                        }
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { onToggleRule(rule.id, it) }
                        )
                        IconButton(onClick = { onDeleteRule(rule.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar regla",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Recent Blocked Attempts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Intentos Bloqueados (${uiState.recentAttempts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (uiState.recentAttempts.isNotEmpty()) {
                        TextButton(onClick = onClearAttempts) {
                            Text("Limpiar")
                        }
                    }
                }
            }

            if (uiState.recentAttempts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sin intentos bloqueados todavía",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Cada bloqueo aparecerá aquí para que veas cuándo ocurre mayor tentación.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.recentAttempts, key = { it.id }) { attempt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianCard)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.matchedPattern,
                                style = MaterialTheme.typography.titleSmall,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = attempt.sourcePackage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = DateUtils.formatTimestamp(attempt.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showPatienceToDisableLock) {
        PatienceUnlockDialog(
            personalWhy = uiState.config.personalWhy,
            onUnlocked = {
                onToggleSettingsLock(false)
                showPatienceToDisableLock = false
            },
            onDismiss = { showPatienceToDisableLock = false }
        )
    }
}

@Composable
private fun ProtectionSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked && enabled) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}
