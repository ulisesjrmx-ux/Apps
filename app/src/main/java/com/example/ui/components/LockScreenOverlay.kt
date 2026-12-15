package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface

@Composable
fun LockScreenOverlay(
    streakDays: Int,
    hasBiometrics: Boolean,
    hasCustomPin: Boolean,
    errorMessage: String?,
    onRequestBiometric: () -> Unit,
    onSubmitPin: (String) -> Boolean,
    onOpenSos: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    LaunchedEffect(hasBiometrics) {
        if (hasBiometrics) {
            onRequestBiometric()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = ObsidianBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(EmeraldDeep.copy(alpha = 0.65f))
                        .border(2.dp, EmeraldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasBiometrics) Icons.Default.Fingerprint else Icons.Default.Lock,
                        contentDescription = "Bloqueo con huella",
                        tint = EmeraldAccent,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = "Invicto Protegido",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "$streakDays días de racha protegida",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = EmeraldAccent,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (hasBiometrics) {
                        "Verifica tu huella o credencial para abrir ajustes y estadísticas."
                    } else {
                        "Ingresa tu PIN de seguridad para desbloquear Invicto."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (hasBiometrics) {
                    Button(
                        onClick = onRequestBiometric,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("unlock_biometric_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Desbloquear con Huella / PIN",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (hasCustomPin) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                                pinInput = it
                                pinError = false
                            }
                        },
                        label = { Text("PIN de respaldo") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lock_pin_input")
                    )

                    Button(
                        onClick = {
                            val ok = onSubmitPin(pinInput)
                            if (!ok) {
                                pinError = true
                            }
                        },
                        enabled = pinInput.length >= 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lock_pin_submit_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Confirmar PIN")
                    }
                }

                if (pinError) {
                    Text(
                        text = "PIN incorrecto. Intenta de nuevo.",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonAlert
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonAlert,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = onOpenSos,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("lock_sos_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = CrimsonAlert
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Modo SOS urgente (sin desbloquear)")
                }
            }
        }
    }
}

@Composable
fun SetupPinDialog(
    initialHasPin: Boolean,
    onSavePin: (String) -> Unit,
    onClearPin: () -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var mismatch by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialHasPin) "Cambiar PIN de respaldo" else "Crear PIN de respaldo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Útil si quieres una clave propia de 4 a 6 dígitos además de tu huella.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            pin = it
                            mismatch = false
                        }
                    },
                    label = { Text("Nuevo PIN (4-6 dígitos)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            confirmPin = it
                            mismatch = false
                        }
                    },
                    label = { Text("Repite el PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = mismatch,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mismatch) {
                    Text(
                        text = "Los PIN no coinciden o tienen menos de 4 dígitos.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonAlert
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (initialHasPin) {
                        OutlinedButton(
                            onClick = onClearPin,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Quitar PIN", color = CrimsonAlert)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }
                    }
                    Button(
                        onClick = {
                            if (pin.length >= 4 && pin == confirmPin) {
                                onSavePin(pin)
                            } else {
                                mismatch = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
