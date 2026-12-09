package pe.uncp.senas.ui

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignLanguage
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.data.repository.HistoryRepository
import pe.uncp.senas.ui.theme.SenasThemeTokens
import pe.uncp.senas.util.ShareHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PhrasesScreen(
    userId: Long,
    historyRepository: HistoryRepository,
    onSpeak: (String) -> Unit,
    bottomInset: Dp,
) {
    val colors = SenasThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTextForSigns by rememberSaveable { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val items by remember(userId, searchQuery, subTab) {
        historyRepository.observeHistory(
            userId = userId,
            query = searchQuery,
            favoritesOnly = subTab == 1,
        )
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to colors.headerGlow, 0.35f to colors.background))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Frases e historial", style = MaterialTheme.typography.headlineLarge, color = colors.text)
                    Text(
                        "Reproduce en voz o señas con un toque y comparte.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                    )
                }
                if (subTab != 2) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.accentHorizontal)
                            .clickable { showAddDialog = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Add, "Nueva frase", tint = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            SegmentedTabRow(
                options = listOf("Historial", "Favoritas", "Texto a señas"),
                selectedIndex = subTab,
                onSelect = { subTab = it },
            )
            Spacer(Modifier.height(12.dp))

            if (subTab == 2) {
                TextSignsScreen(
                    bottomInset = bottomInset,
                    initialText = selectedTextForSigns,
                    onSpeak = onSpeak,
                    onSaveHistory = { phrase ->
                        scope.launch {
                            historyRepository.saveTranslation(userId, phrase, source = "TEXT_TO_SIGN", isFavorite = false)
                        }
                        Toast.makeText(context, "Frase guardada en historial", Toast.LENGTH_SHORT).show()
                    },
                    onShare = { ShareHelper.shareText(context, it) },
                    embedded = true,
                )
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar en tus frases…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))

                if (items.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (searchQuery.isNotBlank()) "Sin resultados para “$searchQuery”"
                                else if (subTab == 1) "Aún no tienes frases favoritas"
                                else "Aún no hay traducciones guardadas",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.text,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Guarda una traducción desde la cámara o toca + para agregar una frase rápida.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = bottomInset + 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items, key = { it.id }) { item ->
                            PhraseCard(
                                item = item,
                                onSpeak = { onSpeak(item.text) },
                                onShowInSigns = {
                                    selectedTextForSigns = item.text
                                    subTab = 2
                                },
                                onToggleFavorite = {
                                    scope.launch { historyRepository.toggleFavorite(item.id, !item.isFavorite) }
                                },
                                onShare = { ShareHelper.shareText(context, item.text) },
                                onDelete = {
                                    scope.launch { historyRepository.deleteItem(item.id) }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPhraseDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { text, fav ->
                scope.launch {
                    historyRepository.saveTranslation(userId, text, source = "QUICK_PHRASE", isFavorite = fav)
                }
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun PhraseCard(
    item: TranslationHistoryEntity,
    onSpeak: () -> Unit,
    onShowInSigns: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    val dateLabel = remember(item.createdAtMs) {
        SimpleDateFormat("dd MMM · HH:mm", Locale.forLanguageTag("es-PE")).format(Date(item.createdAtMs))
    }
    val sourceLabel = when (item.source) {
        "CAMERA" -> "Cámara"
        "TEXT_TO_SIGN" -> "Texto a señas"
        else -> "Frase rápida"
    }

    AppCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(item.text, style = MaterialTheme.typography.titleMedium, color = colors.text)
                Spacer(Modifier.height(4.dp))
                Text("$sourceLabel · $dateLabel", style = MaterialTheme.typography.labelMedium, color = colors.muted)
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                Icon(
                    if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorita",
                    tint = if (item.isFavorite) colors.amber else colors.muted,
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.DeleteOutline, "Eliminar", tint = colors.muted, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PhraseActionChip(Icons.Rounded.VolumeUp, "Voz", colors.teal, onSpeak)
            PhraseActionChip(Icons.Rounded.SignLanguage, "En señas", colors.violet, onShowInSigns)
            PhraseActionChip(Icons.Rounded.Share, "Compartir", colors.indigo, onShare)
        }
    }
}

@Composable
private fun PhraseActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

@Composable
private fun AddPhraseDialog(
    onDismiss: () -> Unit,
    onAdd: (text: String, isFavorite: Boolean) -> Unit,
) {
    var phrase by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva frase favorita") },
        text = {
            OutlinedTextField(
                value = phrase,
                onValueChange = { phrase = it.take(180) },
                label = { Text("Frase o palabra") },
                placeholder = { Text("Ej. Necesito ayuda") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { if (phrase.isNotBlank()) onAdd(phrase.trim(), true) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
