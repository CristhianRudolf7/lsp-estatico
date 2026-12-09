package pe.uncp.senas.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SignLanguage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pe.uncp.senas.ui.theme.Palette
import pe.uncp.senas.ui.theme.SenasThemeTokens

/** Superficie translúcida oscura con borde sutil, pensada para flotar sobre la cámara. */
@Composable
fun Glass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    alpha: Float = 0.72f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .clip(shape)
            .background(Palette.Background.copy(alpha = alpha))
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape),
        content = content,
    )
}

@Composable
fun GlassIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    val bg by animateColorAsState(
        if (active) Palette.Violet.copy(alpha = 0.9f) else Palette.Background.copy(alpha = 0.6f),
        label = "bg",
    )
    Box(
        modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription, tint = Color.White, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun GlassVectorButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    val bg by animateColorAsState(
        if (active) Palette.Violet.copy(alpha = 0.9f) else Palette.Background.copy(alpha = 0.6f),
        label = "vbg",
    )
    Box(
        modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    vectorIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val colors = SenasThemeTokens.colors
    val interaction = remember { MutableInteractionSource() }
    val bgBrush = if (enabled) {
        colors.accentHorizontal
    } else {
        Brush.horizontalGradient(listOf(colors.outline, colors.outline))
    }
    Row(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(painterResource(icon), null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        } else if (vectorIcon != null) {
            Icon(vectorIcon, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) Color.White else colors.muted,
        )
    }
}

/** Tarjeta temática con separación nítida sobre el lienzo en modo claro y oscuro. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SenasThemeTokens.colors
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = if (colors.isDark) 0.7f else 0.9f), shape)
            .padding(padding),
        content = content,
    )
}

/** Píldora con un punto de color, para estados breves. */
@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
    }
}

/** Barra de sub-pestañas desplazable horizontalmente para conservar aire en pantallas pequeñas. */
@Composable
fun SegmentedTabRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SenasThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val shape = CircleShape
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(
                        if (selected) colors.accentHorizontal
                        else Brush.horizontalGradient(listOf(colors.surface, colors.surface))
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) Color.Transparent else colors.outline,
                        shape = shape,
                    )
                    .clickable(role = Role.Tab) { onSelect(idx) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else colors.muted,
                    maxLines = 1,
                )
            }
        }
    }
}

enum class Tab(val title: String, val icon: ImageVector) {
    Translate("Traducir", Icons.Rounded.SignLanguage),
    Practice("Práctica", Icons.Rounded.School),
    Phrases("Frases", Icons.Rounded.Bookmark),
    Progress("Progreso", Icons.Rounded.BarChart),
    Profile("Perfil", Icons.Rounded.Person),
}

/** Barra de navegación flotante de 5 pestañas adaptable a modo claro, oscuro y sobre cámara. */
@Composable
fun FloatingNav(
    current: Tab,
    onSelect: (Tab) -> Unit,
    overCamera: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = SenasThemeTokens.colors
    val containerColor = if (overCamera || colors.isDark) {
        Palette.Background.copy(alpha = 0.88f)
    } else {
        colors.surface.copy(alpha = 0.96f)
    }
    val borderColor = if (overCamera || colors.isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        colors.outline
    }

    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(28.dp))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Tab.entries.forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = tab == current,
                    darkSurface = overCamera || colors.isDark,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    tab: Tab,
    selected: Boolean,
    darkSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = SenasThemeTokens.colors
    val scale by animateFloatAsState(if (selected) 1f else 0.94f, label = "navScale")
    val background: Brush = if (selected) {
        colors.accentHorizontal
    } else {
        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val inactiveColor = if (darkSurface) Palette.Muted else colors.muted

    Column(
        modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.title,
            tint = if (selected) Color.White else inactiveColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tab.title,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (selected) Color.White else inactiveColor,
        )
    }
}

/** Barra de progreso con degradado. */
@Composable
fun GradientBar(progress: Float, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val colors = SenasThemeTokens.colors
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier
            .height(height)
            .clip(CircleShape)
            .background(colors.outline.copy(alpha = 0.45f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CircleShape)
                .background(colors.accentHorizontal)
        )
    }
}
