package pe.uncp.senas.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.AppSettings
import pe.uncp.senas.data.preferences.PreferencesRepository
import pe.uncp.senas.data.preferences.ThemeMode
import pe.uncp.senas.data.repository.AuthRepository
import pe.uncp.senas.domain.PracticeCurriculum
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.notifications.NotificationHelper
import pe.uncp.senas.notifications.ReminderScheduler
import pe.uncp.senas.ui.theme.SenasThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileSettingsScreen(
    user: UserEntity,
    progress: ProgressSummary,
    settings: AppSettings,
    prefsRepository: PreferencesRepository,
    authRepository: AuthRepository,
    onSpeakSample: (String) -> Unit,
    onTestHaptic: () -> Unit,
    onLoggedOut: () -> Unit,
    bottomInset: Dp,
) {
    val colors = SenasThemeTokens.colors
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditName by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to colors.headerGlow, 0.35f to colors.background))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomInset + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text("Perfil y ajustes", style = MaterialTheme.typography.headlineLarge, color = colors.text)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Gestiona tu cuenta, racha diaria y preferencias nativas del dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
                Spacer(Modifier.height(14.dp))
                SegmentedTabRow(
                    options = listOf("Mi perfil", "Ajustes"),
                    selectedIndex = subTab,
                    onSelect = { subTab = it },
                )
            }

            if (subTab == 0) {
                item {
                    ProfileHeroCard(
                        user = user,
                        progress = progress,
                        onEditName = { showEditName = true },
                    )
                }
                item {
                    StreakAndLevelCard(user = user, progress = progress)
                }
                item {
                    AppCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Sesión local segura", style = MaterialTheme.typography.titleMedium, color = colors.text)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Tus datos se guardan en Room dentro de tu teléfono.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.muted,
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    authRepository.logout()
                                    onLoggedOut()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.Rounded.Logout, null, tint = colors.rose)
                            Spacer(Modifier.width(8.dp))
                            Text("Cerrar sesión", color = colors.rose)
                        }
                    }
                }
            } else {
                item {
                    ThemeSettingsCard(
                        current = settings.themeMode,
                        onSelect = { mode -> scope.launch { prefsRepository.setThemeMode(mode) } },
                    )
                }
                item {
                    VoiceSettingsCard(
                        speed = settings.ttsSpeed,
                        pitch = settings.ttsPitch,
                        onSpeedChange = { v -> scope.launch { prefsRepository.setTtsSpeed(v) } },
                        onPitchChange = { v -> scope.launch { prefsRepository.setTtsPitch(v) } },
                        onTestVoice = { onSpeakSample("Hola, así suena tu voz configurada en Lengua de Señas Peruana.") },
                    )
                }
                item {
                    HapticSettingsCard(
                        enabled = settings.hapticEnabled,
                        onToggle = { enabled ->
                            scope.launch { prefsRepository.setHapticEnabled(enabled) }
                            if (enabled) onTestHaptic()
                        },
                    )
                }
                item {
                    ReminderSettingsCard(
                        enabled = settings.reminderEnabled,
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute,
                        prefsRepository = prefsRepository,
                    )
                }
            }
        }
    }

    if (showEditName) {
        EditNameDialog(
            currentName = user.fullName,
            onDismiss = { showEditName = false },
            onSave = { newName ->
                scope.launch {
                    val err = authRepository.updateFullName(user.id, newName)
                    if (err == null) showEditName = false
                }
            },
        )
    }
}

@Composable
private fun ProfileHeroCard(
    user: UserEntity,
    progress: ProgressSummary,
    onEditName: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    val initials = remember(user.fullName) {
        user.fullName.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
            .ifEmpty { "LS" }
    }
    val memberSince = remember(user.createdAtMs) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-PE")).format(Date(user.createdAtMs))
    }

    AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(initials, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        user.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    IconButton(onClick = onEditName, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Edit, "Editar nombre", tint = colors.muted, modifier = Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Badge, null, tint = colors.violet, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("DNI ${user.dni}", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
                Spacer(Modifier.height(4.dp))
                Text("Miembro desde $memberSince", style = MaterialTheme.typography.labelMedium, color = colors.muted)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatusPill(
                text = if (progress.streak.practicedToday) "Racha activa hoy" else "Practica hoy",
                color = if (progress.streak.practicedToday) colors.teal else colors.amber,
            )
            StatusPill(
                text = "${progress.masteredCount}/${progress.totalRecognizable} dominadas",
                color = colors.violet,
            )
        }
    }
}

@Composable
private fun StreakAndLevelCard(user: UserEntity, progress: ProgressSummary) {
    val colors = SenasThemeTokens.colors
    val level = remember(user.totalXp) { PracticeCurriculum.levelForXp(user.totalXp) }

    AppCard(Modifier.fillMaxWidth(), padding = 18.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.amber.copy(alpha = 0.12f))
                    .padding(14.dp),
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, null, tint = colors.amber, modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(8.dp))
                Text("${progress.streak.currentStreak} días", style = MaterialTheme.typography.headlineSmall, color = colors.text)
                Text("Racha actual · Máx ${progress.streak.longestStreak}", style = MaterialTheme.typography.labelMedium, color = colors.muted)
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.violet.copy(alpha = 0.12f))
                    .padding(14.dp),
            ) {
                Icon(Icons.Rounded.Stars, null, tint = colors.violet, modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(8.dp))
                Text("${user.totalXp} XP", style = MaterialTheme.typography.headlineSmall, color = colors.text)
                Text("Nivel ${level.level} · ${level.title}", style = MaterialTheme.typography.labelMedium, color = colors.muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Avance de nivel", style = MaterialTheme.typography.labelMedium, color = colors.muted)
            Text("${level.currentXpInLevel}/${level.xpNeededForNext} XP", style = MaterialTheme.typography.labelMedium, color = colors.text)
        }
        Spacer(Modifier.height(6.dp))
        GradientBar(progress = level.progress, modifier = Modifier.fillMaxWidth(), height = 8.dp)
    }
}

@Composable
private fun ThemeSettingsCard(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val colors = SenasThemeTokens.colors
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DarkMode, null, tint = colors.violet)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Apariencia", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text("Elige modo claro, oscuro o seguir al sistema.", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEach { mode ->
                val selected = mode == current
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.violet.copy(alpha = 0.18f) else colors.surfaceHigh)
                        .border(1.dp, if (selected) colors.violet else colors.outline, RoundedCornerShape(14.dp))
                        .clickable { onSelect(mode) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.violet else colors.text,
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceSettingsCard(
    speed: Float,
    pitch: Float,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onTestVoice: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.RecordVoiceOver, null, tint = colors.teal)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Voz (Texto a Voz)", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text("Ajusta la velocidad y el tono de lectura.", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Velocidad", style = MaterialTheme.typography.labelLarge, color = colors.text)
            Text(String.format(Locale.US, "%.2fx", speed), style = MaterialTheme.typography.labelLarge, color = colors.violet)
        }
        Slider(value = speed, onValueChange = onSpeedChange, valueRange = 0.5f..2.0f, steps = 5)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tono de voz", style = MaterialTheme.typography.labelLarge, color = colors.text)
            Text(String.format(Locale.US, "%.2fx", pitch), style = MaterialTheme.typography.labelLarge, color = colors.teal)
        }
        Slider(value = pitch, onValueChange = onPitchChange, valueRange = 0.5f..2.0f, steps = 5)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onTestVoice,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Rounded.VolumeUp, null)
            Spacer(Modifier.width(8.dp))
            Text("Probar voz")
        }
    }
}

@Composable
private fun HapticSettingsCard(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    val colors = SenasThemeTokens.colors
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Vibration, null, tint = colors.amber)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Vibración háptica", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(
                    "Vibra suavemente al reconocer una letra o acertar un reto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun ReminderSettingsCard(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    prefsRepository: PreferencesRepository,
) {
    val colors = SenasThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val presets = listOf(8 to 0, 14 to 0, 19 to 0, 21 to 0)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch {
                prefsRepository.setReminder(true, hour, minute)
                ReminderScheduler.scheduleDaily(context, hour, minute)
            }
            Toast.makeText(context, "Recordatorio diario programado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Activa el permiso de notificaciones para recibir recordatorios", Toast.LENGTH_LONG).show()
        }
    }

    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = colors.violet)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Recordatorio diario", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(
                    "Notificación diaria con WorkManager para mantener tu racha.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { turnOn ->
                    if (turnOn) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            scope.launch {
                                prefsRepository.setReminder(true, hour, minute)
                                ReminderScheduler.scheduleDaily(context, hour, minute)
                            }
                            Toast.makeText(
                                context,
                                String.format(Locale.US, "Recordatorio diario a las %02d:%02d", hour, minute),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    } else {
                        scope.launch {
                            prefsRepository.setReminder(false, hour, minute)
                            ReminderScheduler.cancelDaily(context)
                        }
                    }
                },
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("Horario preferido", style = MaterialTheme.typography.labelLarge, color = colors.muted)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { (h, m) ->
                val selected = hour == h && minute == m
                FilterChip(
                    selected = selected,
                    onClick = {
                        scope.launch {
                            prefsRepository.setReminder(enabled, h, m)
                            if (enabled) ReminderScheduler.scheduleDaily(context, h, m)
                        }
                    },
                    label = { Text(String.format(Locale.US, "%02d:%02d", h, m)) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !NotificationHelper.hasNotificationPermission(context)
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val sent = NotificationHelper.showDailyReminder(context)
                    Toast.makeText(
                        context,
                        if (sent) "Notificación de prueba enviada" else "No se pudo mostrar la notificación",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Enviar notificación de prueba")
        }
    }
}

@Composable
private fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar nombre") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = { Text("Nombre completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { if (name.trim().length >= 2) onSave(name) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
