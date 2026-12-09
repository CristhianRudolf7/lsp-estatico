package pe.uncp.senas.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pe.uncp.senas.data.SignToken
import pe.uncp.senas.data.TextSigns
import pe.uncp.senas.ui.theme.SenasThemeTokens

@Composable
fun TextSignsScreen(
    bottomInset: Dp,
    initialText: String = "",
    onSpeak: (String) -> Unit = {},
    onSaveHistory: ((String) -> Unit)? = null,
    onShare: ((String) -> Unit)? = null,
    embedded: Boolean = false,
) {
    val colors = SenasThemeTokens.colors
    var text by rememberSaveable { mutableStateOf(initialText) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var milliseconds by rememberSaveable { mutableLongStateOf(1500L) }

    LaunchedEffect(initialText) {
        if (initialText.isNotBlank() && initialText != text) {
            text = initialText.take(280)
            index = 0
            playing = false
        }
    }

    val tokens = remember(text) { TextSigns.sequence(text) }
    val current = tokens.getOrNull(index)
    val unsupported = remember(tokens) {
        tokens.filter { it.sign == null && it.letter != " " }.map { it.letter }.distinct()
    }

    LaunchedEffect(playing, index, tokens.size, milliseconds) {
        if (playing) {
            delay(milliseconds)
            if (index >= tokens.lastIndex) playing = false else index++
        }
    }

    fun step(next: Int) {
        playing = false
        index = next
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(96.dp),
        modifier = Modifier
            .fillMaxSize()
            .then(if (embedded) Modifier else Modifier.statusBarsPadding())
            .imePadding(),
        contentPadding = PaddingValues(
            start = if (embedded) 0.dp else 16.dp,
            end = if (embedded) 0.dp else 16.dp,
            top = if (embedded) 6.dp else 20.dp,
            bottom = bottomInset + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!embedded) {
                    Text("Texto a señas", style = MaterialTheme.typography.headlineLarge, color = colors.text)
                }
                Text(
                    "Escribe una frase y recorre sus letras en el alfabeto dactilológico peruano.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(280); index = 0; playing = false },
                    label = { Text("Tu frase") },
                    placeholder = { Text("Por ejemplo: Hola, Perú") },
                    supportingText = { Text("${text.length}/280 caracteres") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (text.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onSpeak(text) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Icon(Icons.Rounded.VolumeUp, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Voz", maxLines = 1, softWrap = false)
                        }
                        if (onSaveHistory != null) {
                            OutlinedButton(onClick = { onSaveHistory(text) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 12.dp)) {
                                Icon(Icons.Rounded.BookmarkAdd, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Guardar", maxLines = 1, softWrap = false)
                            }
                        }
                        if (onShare != null) {
                            OutlinedButton(onClick = { onShare(text) }) {
                                Icon(Icons.Rounded.Share, "Compartir")
                            }
                        }
                    }
                }
                if (unsupported.isNotEmpty()) {
                    Text(
                        "Sin seña disponible: ${unsupported.joinToString(" ")}. Aparecen como pausas de referencia.",
                        color = colors.amber,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text("Tiempo por seña", style = MaterialTheme.typography.labelLarge, color = colors.text)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1000L to "1 s", 1500L to "1,5 s", 2500L to "2,5 s").forEach { (time, label) ->
                        FilterChip(selected = milliseconds == time, onClick = { milliseconds = time }, label = { Text(label) })
                    }
                    TextButton(onClick = { text = ""; index = 0; playing = false }, enabled = text.isNotEmpty()) { Text("Limpiar") }
                }
                Text(
                    if (current == null) "Escribe para empezar" else "Paso ${index + 1} de ${tokens.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.muted,
                )
                TokenImage(current, Modifier.fillMaxWidth().height(210.dp))
                Text(
                    current?.let {
                        if (it.sign != null) "Letra ${it.letter}"
                        else if (it.letter == " ") "Espacio entre palabras"
                        else "Carácter ${it.letter}: sin seña disponible"
                    } ?: "Tu frase, en señas",
                    color = colors.text,
                    style = MaterialTheme.typography.titleLarge,
                )
                if (current?.sign?.recognized == false) {
                    Text(
                        "${current.letter} requiere movimiento. Sigue la trayectoria de la ilustración.",
                        color = colors.amber,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = index > 0, onClick = { step(index - 1) }) { Text("Anterior") }
                    Button(
                        enabled = tokens.isNotEmpty(),
                        onClick = {
                            if (!playing && index == tokens.lastIndex) index = 0
                            playing = !playing
                        },
                    ) { Text(if (playing) "Pausar" else "Reproducir") }
                    TextButton(enabled = current != null && index < tokens.lastIndex, onClick = { step(index + 1) }) { Text("Siguiente") }
                }
                if (tokens.isNotEmpty()) {
                    Text("Tu frase, paso a paso", style = MaterialTheme.typography.titleMedium, color = colors.text)
                }
            }
        }
        itemsIndexed(tokens) { i, token ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(2.dp, if (i == index) colors.violet else colors.outline, RoundedCornerShape(16.dp))
                    .background(colors.surface, RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClickLabel = "Ver paso ${i + 1}") { step(i) }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TokenImage(token, Modifier.fillMaxWidth().height(92.dp))
                Text(if (token.letter == " ") "Espacio" else token.letter, color = colors.text)
                if (token.sign?.recognized == false) Text("Movimiento", style = MaterialTheme.typography.labelSmall, color = colors.amber)
            }
        }
    }
}

@Composable
private fun TokenImage(token: SignToken?, modifier: Modifier) {
    val colors = SenasThemeTokens.colors
    val sign = token?.sign
    Box(modifier.background(colors.surfaceHigh, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
        if (sign != null) {
            val image = rememberSignImage(sign)
            if (image != null) {
                Image(
                    image,
                    contentDescription = "Seña de la letra ${sign.letter}",
                    colorFilter = ColorFilter.tint(colors.text),
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                )
            } else {
                Text("Ilustración no disponible", color = colors.muted)
            }
        } else {
            Text(
                if (token == null) "Escribe una frase" else if (token.letter == " ") "Pausa" else token.letter,
                color = colors.muted,
            )
        }
    }
}
