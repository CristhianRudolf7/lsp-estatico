package pe.uncp.senas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pe.uncp.senas.R
import pe.uncp.senas.data.preferences.ThemeMode

/**
 * Paleta de marca original (usada directamente en overlays sobre cámara y tema oscuro).
 */
object Palette {
    val Background = Color(0xFF0B0B14)
    val Surface = Color(0xFF15151F)
    val SurfaceHigh = Color(0xFF1E1E2B)
    val Outline = Color(0xFF2B2A3C)
    val Violet = Color(0xFF8B6CFF)
    val Indigo = Color(0xFF5B4BDB)
    val Teal = Color(0xFF22C7B8)
    val Amber = Color(0xFFFFB547)
    val Rose = Color(0xFFFF6B81)
    val Text = Color(0xFFF4F3FF)
    val Muted = Color(0xFFA19FBA)

    val Accent = Brush.linearGradient(listOf(Violet, Indigo, Teal))
    val AccentHorizontal = Brush.horizontalGradient(listOf(Violet, Teal))
}

@Immutable
data class SenasColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val violet: Color,
    val indigo: Color,
    val teal: Color,
    val amber: Color,
    val rose: Color,
    val text: Color,
    val muted: Color,
    val headerGlow: Color,
) {
    val accent: Brush
        get() = Brush.linearGradient(listOf(violet, indigo, teal))

    val accentHorizontal: Brush
        get() = Brush.horizontalGradient(listOf(violet, teal))
}

val DarkSenasColors = SenasColors(
    isDark = true,
    background = Palette.Background,
    surface = Palette.Surface,
    surfaceHigh = Palette.SurfaceHigh,
    outline = Palette.Outline,
    violet = Palette.Violet,
    indigo = Palette.Indigo,
    teal = Palette.Teal,
    amber = Palette.Amber,
    rose = Palette.Rose,
    text = Palette.Text,
    muted = Palette.Muted,
    headerGlow = Color(0xFF17142B),
)

val LightSenasColors = SenasColors(
    isDark = false,
    background = Color(0xFFF5F4FC),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFECEAF8),
    outline = Color(0xFFD8D4EC),
    violet = Color(0xFF6F4EF2),
    indigo = Color(0xFF4B3AC4),
    teal = Color(0xFF0E9F92),
    amber = Color(0xFFD9860D),
    rose = Color(0xFFD93F5C),
    text = Color(0xFF141226),
    muted = Color(0xFF625E7C),
    headerGlow = Color(0xFFE7E2FA),
)

val LocalSenasColors = staticCompositionLocalOf { DarkSenasColors }

object SenasThemeTokens {
    val colors: SenasColors
        @Composable get() = LocalSenasColors.current
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun jakarta(weight: Int) = Font(
    R.font.jakarta,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Jakarta = FontFamily(jakarta(400), jakarta(500), jakarta(600), jakarta(700), jakarta(800))

private val typography = Typography(
    displayLarge = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 96.sp, lineHeight = 96.sp),
    headlineLarge = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp),
)

private fun toDarkColorScheme(c: SenasColors) = darkColorScheme(
    primary = c.violet,
    onPrimary = Color.White,
    secondary = c.teal,
    onSecondary = Color(0xFF062320),
    tertiary = c.amber,
    error = c.rose,
    background = c.background,
    onBackground = c.text,
    surface = c.surface,
    onSurface = c.text,
    surfaceVariant = c.surfaceHigh,
    onSurfaceVariant = c.muted,
    surfaceContainerLow = c.surface,
    surfaceContainer = c.surface,
    surfaceContainerHigh = c.surfaceHigh,
    outline = c.outline,
)

private fun toLightColorScheme(c: SenasColors) = lightColorScheme(
    primary = c.violet,
    onPrimary = Color.White,
    secondary = c.teal,
    onSecondary = Color.White,
    tertiary = c.amber,
    error = c.rose,
    background = c.background,
    onBackground = c.text,
    surface = c.surface,
    onSurface = c.text,
    surfaceVariant = c.surfaceHigh,
    onSurfaceVariant = c.muted,
    surfaceContainerLow = c.surface,
    surfaceContainer = c.surface,
    surfaceContainerHigh = c.surfaceHigh,
    outline = c.outline,
)

@Composable
fun SenasTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val tokens = if (useDark) DarkSenasColors else LightSenasColors
    val colorScheme = if (useDark) toDarkColorScheme(tokens) else toLightColorScheme(tokens)

    CompositionLocalProvider(LocalSenasColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
