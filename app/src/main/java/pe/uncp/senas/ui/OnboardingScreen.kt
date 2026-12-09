package pe.uncp.senas.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.SignLanguage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pe.uncp.senas.ui.theme.SenasThemeTokens

private data class OnboardingStep(
    val badge: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val highlight: String,
)

private val onboardingSteps = listOf(
    OnboardingStep(
        badge = "Paso 1 de 3",
        title = "Traduce LSP en tiempo real sin internet",
        description = "Apunta la cámara hacia tu mano y nuestro modelo offline con MediaPipe y Extra Trees reconocerá cada letra al instante con voz en español.",
        icon = Icons.Rounded.SignLanguage,
        highlight = "100% privado y offline en tu teléfono",
    ),
    OnboardingStep(
        badge = "Paso 2 de 3",
        title = "Practica con lecciones y retos contrarreloj",
        description = "Aprende las 24 señas estáticas por grupos progresivos o pon a prueba tu velocidad en el desafío de 60 segundos con puntaje y XP.",
        icon = Icons.Rounded.EmojiEvents,
        highlight = "Feedback visual y háptico en vivo",
    ),
    OnboardingStep(
        badge = "Paso 3 de 3",
        title = "Guarda frases, mide tu progreso y mantén tu racha",
        description = "Accede a tu historial y frases favoritas en un toque, compártelas en otras apps y visualiza tu dominio del alfabeto día a día.",
        icon = Icons.Rounded.AutoGraph,
        highlight = "Tu perfil protegido con DNI y contraseña",
    ),
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val colors = SenasThemeTokens.colors
    val pagerState = rememberPagerState(pageCount = { onboardingSteps.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == onboardingSteps.lastIndex

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to colors.headerGlow,
                    0.45f to colors.background,
                )
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.SignLanguage, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("LSP Móvil", style = MaterialTheme.typography.titleMedium, color = colors.text)
                }
                if (!isLast) {
                    TextButton(onClick = onFinish) {
                        Text("Omitir", color = colors.muted)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                val step = onboardingSteps[page]
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    StatusPill(step.badge, colors.violet)
                    Spacer(Modifier.height(28.dp))
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size(196.dp)
                                .clip(CircleShape)
                                .background(colors.violet.copy(alpha = 0.08f))
                        )
                        Box(
                            Modifier
                                .size(144.dp)
                                .clip(CircleShape)
                                .background(colors.teal.copy(alpha = 0.12f))
                        )
                        Box(
                            Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(30.dp))
                                .background(colors.accent)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(30.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(step.icon, null, tint = Color.White, modifier = Modifier.size(46.dp))
                        }
                    }
                    Spacer(Modifier.height(34.dp))
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.text,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    StatusPill(step.highlight, colors.teal)
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(onboardingSteps.size) { index ->
                    val selected = index == pagerState.currentPage
                    val width by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dotW")
                    val color by animateColorAsState(
                        if (selected) colors.violet else colors.outline,
                        label = "dotC",
                    )
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            GradientButton(
                text = if (isLast) "Empezar ahora" else "Siguiente",
                onClick = {
                    if (isLast) {
                        onFinish()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
