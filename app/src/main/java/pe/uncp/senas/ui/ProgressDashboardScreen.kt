package pe.uncp.senas.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pe.uncp.senas.data.local.PracticeSessionEntity
import pe.uncp.senas.domain.DayActivityPoint
import pe.uncp.senas.domain.LetterMasteryUi
import pe.uncp.senas.domain.MasteryStatus
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.ui.theme.SenasThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressDashboardScreen(
    progress: ProgressSummary,
    recentSessions: List<PracticeSessionEntity>,
    bottomInset: Dp,
) {
    val colors = SenasThemeTokens.colors
    var selectedLetter by remember { mutableStateOf<LetterMasteryUi?>(null) }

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
                Text("Tu progreso", style = MaterialTheme.typography.headlineLarge, color = colors.text)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Estadísticas reales de tus letras dominadas, precisión y constancia diaria.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }

            // 2x2 KPI cards
            item {
                val kpis = listOf(
                    KpiData("Dominadas", "${progress.masteredCount}/${progress.totalRecognizable}", "letras estáticas", Icons.Rounded.CheckCircle, colors.teal),
                    KpiData("Precisión", "${(progress.averageAccuracy * 100).toInt()}%", "promedio global", Icons.Rounded.TrackChanges, colors.violet),
                    KpiData("Racha diaria", "${progress.streak.currentStreak} días", "máx. ${progress.streak.longestStreak} días", Icons.Rounded.LocalFireDepartment, colors.amber),
                    KpiData("Contrarreloj", "${progress.bestTimedScore}", "${progress.totalSessions} sesiones", Icons.Rounded.Bolt, colors.indigo),
                )
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // Two cards per row only when every title fits on one line in half the width
                    // (card padding 2x16, icon 34, gap 8); otherwise one card per row.
                    val measurer = rememberTextMeasurer()
                    val titleStyle = MaterialTheme.typography.labelLarge
                    val widestTitle = kpis.maxOf { measurer.measure(it.title, titleStyle, softWrap = false).size.width }
                    val halfTitleSpace = with(LocalDensity.current) { ((maxWidth - 10.dp) / 2 - 32.dp - 34.dp - 8.dp).toPx() }
                    val perRow = if (widestTitle <= halfTitleSpace) 2 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        kpis.chunked(perRow).forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { k ->
                                    KpiCard(k.title, k.value, k.subtitle, k.icon, k.tint, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Chart 1: Donut mastery chart
            item {
                MasteryDonutCard(progress)
            }

            // Chart 2: 7-day vertical bar chart
            item {
                WeeklyActivityChartCard(progress.streak.last7Days)
            }

            // Chart 3: 24-letter mastery grid
            item {
                LetterMasteryGridCard(
                    letters = progress.letterGrid,
                    selected = selectedLetter,
                    onSelect = { selectedLetter = it },
                )
            }

            item {
                Text("Sesiones recientes", style = MaterialTheme.typography.titleMedium, color = colors.text)
            }

            if (recentSessions.isEmpty()) {
                item {
                    AppCard(Modifier.fillMaxWidth()) {
                        Text(
                            "Aún no completas sesiones de práctica. Empieza una lección en la pestaña Práctica para ver tu historial aquí.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }
            } else {
                items(recentSessions, key = { it.id }) { session ->
                    SessionHistoryCard(session)
                }
            }
        }
    }
}

private data class KpiData(val title: String, val value: String, val subtitle: String, val icon: ImageVector, val tint: Color)

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val colors = SenasThemeTokens.colors
    AppCard(modifier = modifier, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = colors.muted)
        }
        Spacer(Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = colors.text)
        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = colors.muted)
    }
}

@Composable
private fun MasteryDonutCard(progress: ProgressSummary) {
    val colors = SenasThemeTokens.colors
    val total = progress.totalRecognizable.coerceAtLeast(1).toFloat()
    val masteredFrac by animateFloatAsState(progress.masteredCount / total, tween(600), label = "mFrac")
    val inProgFrac by animateFloatAsState(progress.inProgressCount / total, tween(600), label = "pFrac")
    val pct = ((progress.masteredCount * 100f) / total).toInt()

    AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
        Text("Dominio del alfabeto", style = MaterialTheme.typography.titleMedium, color = colors.text)
        Spacer(Modifier.height(14.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Side by side only when the ring centre and every legend line fit on one line;
            // otherwise a larger ring with the legend below at full width.
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            fun widthOf(text: String, style: TextStyle) = measurer.measure(text, style, softWrap = false).size.width
            val centreWidth = maxOf(
                widthOf("$pct%", MaterialTheme.typography.titleLarge),
                widthOf("dominado", MaterialTheme.typography.labelSmall),
            )
            val legendWidth = maxOf(
                listOf("Dominadas", "En progreso", "Por practicar").maxOf { widthOf(it, MaterialTheme.typography.bodyMedium) },
                listOf(progress.masteredCount, progress.inProgressCount, progress.notStartedCount)
                    .maxOf { widthOf("$it letras", MaterialTheme.typography.labelLarge) },
            )
            // Small ring: 124 box - 2x8 padding - 2x16 stroke = 76 inner; legend: ring + gap 20 + dot 10 + gap 10.
            val fitsSideBySide = with(density) {
                centreWidth <= 76.dp.toPx() && legendWidth <= (maxWidth - 124.dp - 40.dp).toPx()
            }
            val stacked = !fitsSideBySide
            val ring: @Composable () -> Unit = {
                Box(Modifier.size(if (stacked) 168.dp else 124.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                        val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                        val topLeft = Offset.Zero
                        val arcSize = Size(size.width, size.height)

                        // Track
                        drawArc(
                            color = colors.outline.copy(alpha = 0.45f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke,
                        )
                        // In progress arc
                        if (inProgFrac > 0f) {
                            drawArc(
                                color = colors.violet,
                                startAngle = -90f + masteredFrac * 360f,
                                sweepAngle = inProgFrac * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke,
                            )
                        }
                        // Mastered arc
                        if (masteredFrac > 0f) {
                            drawArc(
                                color = colors.teal,
                                startAngle = -90f,
                                sweepAngle = masteredFrac * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$pct%", style = MaterialTheme.typography.titleLarge, color = colors.text)
                        Text("dominado", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                    }
                }
            }
            val legend: @Composable (Modifier) -> Unit = { modifier ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = modifier) {
                    LegendRow("Dominadas", "${progress.masteredCount} letras", colors.teal)
                    LegendRow("En progreso", "${progress.inProgressCount} letras", colors.violet)
                    LegendRow("Por practicar", "${progress.notStartedCount} letras", colors.outline)
                }
            }
            if (stacked) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ring()
                    Spacer(Modifier.height(16.dp))
                    legend(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ring()
                    Spacer(Modifier.width(20.dp))
                    legend(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LegendRow(label: String, value: String, color: Color) {
    val colors = SenasThemeTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            Text(value, style = MaterialTheme.typography.labelLarge, color = colors.text)
        }
    }
}

@Composable
private fun WeeklyActivityChartCard(days: List<DayActivityPoint>) {
    val colors = SenasThemeTokens.colors
    val maxActions = (days.maxOfOrNull { it.actions } ?: 1).coerceAtLeast(1)

    AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
        Text("Actividad de los últimos 7 días", style = MaterialTheme.typography.titleMedium, color = colors.text)
        Text("Sesiones y traducciones guardadas por día", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(118.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val ratio = (day.actions.toFloat() / maxActions.toFloat()).coerceIn(0f, 1f)
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    if (day.actions > 0) {
                        Text("${day.actions}", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                        Spacer(Modifier.height(4.dp))
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((76f * ratio).dp.coerceAtLeast(if (day.actions > 0) 10.dp else 6.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    day.isToday && day.actions > 0 -> colors.accentHorizontal
                                    day.actions > 0 -> Brush.verticalGradient(listOf(colors.violet, colors.indigo))
                                    else -> Brush.verticalGradient(listOf(colors.outline.copy(alpha = 0.4f), colors.outline.copy(alpha = 0.4f)))
                                }
                            )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        day.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (day.isToday) colors.violet else colors.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterMasteryGridCard(
    letters: List<LetterMasteryUi>,
    selected: LetterMasteryUi?,
    onSelect: (LetterMasteryUi) -> Unit,
) {
    val colors = SenasThemeTokens.colors
    AppCard(Modifier.fillMaxWidth(), padding = 18.dp) {
        Text("Mapa de dominio (24 letras)", style = MaterialTheme.typography.titleMedium, color = colors.text)
        Text("Toca una letra para ver tus intentos y precisión.", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        Spacer(Modifier.height(14.dp))

        letters.chunked(6).forEach { row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { item ->
                    val bg = when (item.status) {
                        MasteryStatus.MASTERED -> colors.teal.copy(alpha = 0.20f)
                        MasteryStatus.IN_PROGRESS -> colors.violet.copy(alpha = 0.18f)
                        MasteryStatus.NOT_STARTED -> colors.surfaceHigh
                    }
                    val border = when {
                        selected?.letter == item.letter -> colors.amber
                        item.status == MasteryStatus.MASTERED -> colors.teal
                        item.status == MasteryStatus.IN_PROGRESS -> colors.violet
                        else -> colors.outline
                    }
                    val textColor = when (item.status) {
                        MasteryStatus.MASTERED -> colors.teal
                        MasteryStatus.IN_PROGRESS -> colors.violet
                        MasteryStatus.NOT_STARTED -> colors.muted
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(1.2.dp, border, RoundedCornerShape(12.dp))
                            .clickable { onSelect(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(item.letter, style = MaterialTheme.typography.titleMedium, color = textColor)
                    }
                }
            }
        }

        if (selected != null) {
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceHigh)
                    .padding(12.dp)
            ) {
                val statusText = when (selected.status) {
                    MasteryStatus.MASTERED -> "Dominada"
                    MasteryStatus.IN_PROGRESS -> "En progreso"
                    MasteryStatus.NOT_STARTED -> "Sin practicar"
                }
                Text(
                    "Letra ${selected.letter}: $statusText · ${selected.corrects}/${selected.attempts} aciertos (${(selected.accuracy * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(session: PracticeSessionEntity) {
    val colors = SenasThemeTokens.colors
    val date = remember(session.completedAtMs) {
        SimpleDateFormat("dd MMM · HH:mm", Locale.forLanguageTag("es-PE")).format(Date(session.completedAtMs))
    }
    AppCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(session.lessonTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(
                    "$date · ${session.correctCount}/${session.totalCount} (${(session.accuracy * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${session.score} pts", style = MaterialTheme.typography.titleMedium, color = colors.violet)
                Text("+${session.xpEarned} XP", style = MaterialTheme.typography.labelMedium, color = colors.teal)
            }
        }
    }
}
