package pe.uncp.senas.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.uncp.senas.R
import pe.uncp.senas.TranslatorViewModel
import pe.uncp.senas.data.Alphabet
import pe.uncp.senas.data.repository.PracticeRepository
import pe.uncp.senas.domain.PracticeCurriculum
import pe.uncp.senas.domain.PracticeLesson
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.ui.theme.Palette
import pe.uncp.senas.ui.theme.SenasThemeTokens

sealed interface ActivePractice {
    data class Lesson(val lesson: PracticeLesson) : ActivePractice
    data object TimedChallenge : ActivePractice
}

@Composable
fun PracticeHubScreen(
    progress: ProgressSummary,
    bestLessonScores: Map<String, Int>,
    onStartPractice: (ActivePractice) -> Unit,
    onSpeak: (String) -> Unit,
    bottomInset: Dp,
) {
    val colors = SenasThemeTokens.colors
    var subTab by rememberSaveable { mutableIntStateOf(0) }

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
            Text("Práctica y retos", style = MaterialTheme.typography.headlineLarge, color = colors.text)
            Spacer(Modifier.height(4.dp))
            Text(
                "Aprende el alfabeto LSP con cámara en vivo, puntaje y racha diaria.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
            )
            Spacer(Modifier.height(14.dp))
            SegmentedTabRow(
                options = listOf("Lecciones y retos", "Alfabeto LSP"),
                selectedIndex = subTab,
                onSelect = { subTab = it },
            )
            Spacer(Modifier.height(14.dp))

            if (subTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomInset + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        TimedChallengeHeroCard(
                            bestScore = progress.bestTimedScore,
                            onStart = { onStartPractice(ActivePractice.TimedChallenge) },
                        )
                    }
                    item {
                        Text(
                            "Lecciones guiadas (24 señas estáticas)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(PracticeCurriculum.lessons, key = { it.id }) { lesson ->
                        LessonCard(
                            lesson = lesson,
                            bestScore = bestLessonScores[lesson.id],
                            onClick = { onStartPractice(ActivePractice.Lesson(lesson)) },
                        )
                    }
                }
            } else {
                AlphabetScreen(onSpeak = onSpeak, bottomInset = bottomInset, embedded = true)
            }
        }
    }
}

@Composable
private fun TimedChallengeHeroCard(bestScore: Int, onStart: () -> Unit) {
    val colors = SenasThemeTokens.colors
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.accent)
            .clickable(onClick = onStart)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Bolt, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Reto Contrarreloj · 60 s", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "Haz la mayor cantidad de señas aleatorias antes de que acabe el tiempo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        if (bestScore > 0) "Récord: $bestScore pts" else "Sin récord aún",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = colors.indigo, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Jugar", style = MaterialTheme.typography.labelLarge, color = colors.indigo)
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: PracticeLesson,
    bestScore: Int?,
    onClick: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        padding = 16.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(lesson.difficulty, if (lesson.difficulty == "Básico") colors.teal else colors.violet)
                    Text("+${lesson.xpReward} XP", style = MaterialTheme.typography.labelMedium, color = colors.amber)
                }
                Spacer(Modifier.height(8.dp))
                Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(lesson.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            }
            if (bestScore != null) {
                Icon(Icons.Rounded.CheckCircle, "Completada", tint = colors.teal, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                lesson.letters.forEach { letter ->
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(letter, style = MaterialTheme.typography.labelLarge, color = colors.text)
                    }
                }
            }
            Text(
                bestScore?.let { "Mejor: $it pts" } ?: "Empezar →",
                style = MaterialTheme.typography.labelLarge,
                color = colors.violet,
            )
        }
    }
}

@Composable
fun PracticeSessionScreen(
    mode: ActivePractice,
    userId: Long,
    vm: TranslatorViewModel,
    practiceRepository: PracticeRepository,
    hasCameraPermission: Boolean,
    cameraPermanentlyDenied: Boolean,
    onRequestCamera: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    if (!hasCameraPermission) {
        PracticeCameraPermissionGate(
            permanentlyDenied = cameraPermanentlyDenied,
            onRequestCamera = onRequestCamera,
            onClose = onClose,
        )
        return
    }

    val state by vm.state.collectAsStateWithLifecycle()
    val stableEvent by vm.stableEvent.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        vm.setPracticeModeActive(true)
        onDispose { vm.setPracticeModeActive(false) }
    }

    val isTimed = mode is ActivePractice.TimedChallenge
    val lesson = (mode as? ActivePractice.Lesson)?.lesson
    val queue = remember(mode) {
        if (lesson != null) lesson.letters
        else PracticeCurriculum.recognizedLetters.shuffled()
    }

    var front by rememberSaveable { mutableStateOf(true) }
    var showHint by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentTarget by remember { mutableStateOf(queue.first()) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(0) }
    var corrects by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(PracticeCurriculum.TIMED_CHALLENGE_SECONDS) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var lastConsumedSeq by remember { mutableStateOf(stableEvent?.seq ?: 0L) }

    fun finishAndSave() {
        if (finished) return
        finished = true
        if (!saved) {
            saved = true
            val xp = if (isTimed) (corrects * 15).coerceAtLeast(10) else (lesson?.xpReward ?: 50) * corrects / queue.size.coerceAtLeast(1)
            scope.launch {
                practiceRepository.completeSession(
                    userId = userId,
                    mode = if (isTimed) "TIMED_CHALLENGE" else "LESSON",
                    lessonId = lesson?.id,
                    lessonTitle = lesson?.title ?: "Reto Contrarreloj 60s",
                    score = score,
                    correctCount = corrects,
                    totalCount = attempts.coerceAtLeast(if (isTimed) corrects else queue.size),
                    xpEarned = xp.coerceAtLeast(10),
                    durationSeconds = elapsedSeconds.coerceAtLeast(1),
                )
            }
        }
    }

    fun nextLetter() {
        showHint = false
        if (isTimed) {
            val next = PracticeCurriculum.recognizedLetters.filter { it != currentTarget }.random()
            currentTarget = next
        } else {
            if (currentIndex + 1 >= queue.size) {
                finishAndSave()
            } else {
                currentIndex++
                currentTarget = queue[currentIndex]
            }
        }
    }

    // Timer loop
    LaunchedEffect(finished) {
        while (!finished) {
            delay(1000L)
            elapsedSeconds++
            if (isTimed) {
                secondsLeft--
                if (secondsLeft <= 0) {
                    finishAndSave()
                }
            }
        }
    }

    // React to stabilized letter from MediaPipe + ExtraTrees
    LaunchedEffect(stableEvent) {
        val ev = stableEvent ?: return@LaunchedEffect
        if (finished || ev.seq <= lastConsumedSeq) return@LaunchedEffect
        lastConsumedSeq = ev.seq
        if (ev.label == currentTarget) {
            vm.tickSuccess()
            vm.sayLabel(ev.label)
            corrects++
            attempts++
            combo++
            if (combo > bestCombo) bestCombo = combo
            score += 100 + (combo - 1) * 20
            val matchedLetter = currentTarget
            scope.launch {
                practiceRepository.recordLetterAttempt(userId, matchedLetter, correct = true, confidence = ev.confidence)
            }
            nextLetter()
        }
    }

    if (finished) {
        PracticeSummaryView(
            title = lesson?.title ?: "Reto Contrarreloj",
            score = score,
            corrects = corrects,
            total = attempts.coerceAtLeast(if (isTimed) corrects else queue.size),
            bestCombo = bestCombo,
            onDone = onClose,
        )
        return
    }

    val targetSign = remember(currentTarget) { Alphabet.letters.firstOrNull { it.letter == currentTarget } }

    Box(Modifier.fillMaxSize().background(Palette.Background)) {
        CameraPreview(front = front, onFrame = vm::analyze, modifier = Modifier.fillMaxSize())
        HandOverlay(state.hand, mirrored = front, modifier = Modifier.fillMaxSize())

        Box(
            Modifier.fillMaxWidth().height(210.dp).align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Palette.Background.copy(alpha = 0.88f), Color.Transparent)))
        )
        Box(
            Modifier.fillMaxWidth().height(340.dp).align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Palette.Background.copy(alpha = 0.94f))))
        )

        // Top bar
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassVectorButton(Icons.Rounded.Close, "Salir", onClick = onClose)
                Spacer(Modifier.width(10.dp))
                Glass(Modifier.weight(1f), shape = CircleShape, alpha = 0.7f) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isTimed) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, null, tint = if (secondsLeft <= 10) Palette.Rose else Palette.Amber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${secondsLeft}s", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                        } else {
                            Text("${currentIndex + 1}/${queue.size}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Text("$score pts", style = MaterialTheme.typography.titleMedium, color = Palette.Teal)
                    }
                }
                Spacer(Modifier.width(10.dp))
                GlassIconButton(R.drawable.ic_cameraswitch, "Cambiar cámara", onClick = { front = !front })
            }
            if (!isTimed) {
                Spacer(Modifier.height(10.dp))
                GradientBar((currentIndex.toFloat() / queue.size.coerceAtLeast(1)), Modifier.fillMaxWidth())
            }
        }

        // Optional visual sign hint overlay
        if (showHint && targetSign != null) {
            val hintImg = rememberSignImage(targetSign)
            Glass(
                Modifier
                    .align(Alignment.Center)
                    .size(190.dp),
                shape = RoundedCornerShape(28.dp),
                alpha = 0.88f,
            ) {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (hintImg != null) {
                        Image(
                            hintImg,
                            contentDescription = "Pista letra $currentTarget",
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }
                    Text("Pista: Letra $currentTarget", style = MaterialTheme.typography.labelLarge, color = Palette.Amber)
                }
            }
        }

        // Bottom target card
        Glass(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            alpha = 0.85f,
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Palette.Accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            currentTarget,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp, lineHeight = 54.sp),
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        StatusPill(
                            text = if (combo >= 2) "Racha x$combo" else "Haz esta seña",
                            color = if (combo >= 2) Palette.Amber else Palette.Teal,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Detectado: ${state.guess?.label ?: "—"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        val matchConfidence = if (state.guess?.label == currentTarget) state.guess?.confidence ?: 0f else 0f
                        GradientBar(matchConfidence, Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.HelpOutline, null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(if (showHint) "Ocultar pista" else "Ver pista", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            val skippedLetter = currentTarget
                            attempts++
                            combo = 0
                            scope.launch {
                                practiceRepository.recordLetterAttempt(userId, skippedLetter, correct = false, confidence = 0f)
                            }
                            nextLetter()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.SkipNext, null, tint = Palette.Amber)
                        Spacer(Modifier.width(6.dp))
                        Text("Omitir", color = Palette.Amber)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PracticeCameraPermissionGate(
    permanentlyDenied: Boolean,
    onRequestCamera: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    Box(Modifier.fillMaxSize()) {
        PermissionScreen(
            permanentlyDenied = permanentlyDenied,
            onRequest = onRequestCamera,
            bottomInset = 24.dp,
        )
        GlassVectorButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Cerrar",
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp),
        )
    }
}

@Composable
private fun PracticeSummaryView(
    title: String,
    score: Int,
    corrects: Int,
    total: Int,
    bestCombo: Int,
    onDone: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    val accuracyPct = if (total > 0) (corrects * 100 / total) else 0

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to colors.headerGlow, 0.45f to colors.background))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("¡Práctica completada!", style = MaterialTheme.typography.headlineLarge, color = colors.text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.muted)
            Spacer(Modifier.height(24.dp))

            AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SummaryStat("Puntaje", "$score", colors.violet)
                    SummaryStat("Precisión", "$accuracyPct%", colors.teal)
                    SummaryStat("Mejor racha", "x$bestCombo", colors.amber)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Aciertos: $corrects de $total · Guardado en tu progreso local.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(28.dp))
            GradientButton(text = "Continuar", onClick = onDone, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    val colors = SenasThemeTokens.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.muted)
    }
}
