package cl.cmqsalud.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Teal600,
    onPrimary = Color.White,
    primaryContainer = Mint200,
    onPrimaryContainer = Teal900,
    secondary = Color(0xFF3F6B73),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E8EC),
    onSecondaryContainer = Color(0xFF0E2A2F),
    tertiary = Amber700,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE8B8),
    onTertiaryContainer = Color(0xFF3B2A00),
    background = Color(0xFFF4F9FA),
    onBackground = Color(0xFF111D1F),
    surface = Color.White,
    onSurface = Color(0xFF111D1F),
    surfaceVariant = Color(0xFFE3EEF0),
    onSurfaceVariant = Color(0xFF3F5559),
    outline = Color(0xFF6F8A8F),
    outlineVariant = Color(0xFFC9DADD),
    error = Color(0xFFB3261E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F9FA),
    surfaceContainer = Color(0xFFEBF3F4),
    surfaceContainerHigh = Color(0xFFE3EEF0),
    surfaceContainerHighest = Color(0xFFDCE8EA)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6FD3E0),
    onPrimary = Color(0xFF00363C),
    primaryContainer = Color(0xFF004F57),
    onPrimaryContainer = Color(0xFFB7EEF5),
    secondary = Color(0xFFB4CBD0),
    onSecondary = Color(0xFF1F3338),
    secondaryContainer = Color(0xFF354A4F),
    onSecondaryContainer = Color(0xFFD0E7EC),
    tertiary = Color(0xFFF2C14E),
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5A4300),
    onTertiaryContainer = Color(0xFFFFE8B8),
    background = Color(0xFF0B1415),
    onBackground = Color(0xFFE0E3E4),
    surface = Color(0xFF111D1F),
    onSurface = Color(0xFFE0E3E4),
    surfaceVariant = Color(0xFF3F4A4C),
    onSurfaceVariant = Color(0xFFBFC8CA),
    outline = Color(0xFF899294),
    outlineVariant = Color(0xFF3F4A4C),
    error = Color(0xFFFFB4AB),
    surfaceContainerLowest = Color(0xFF0B1415),
    surfaceContainerLow = Color(0xFF111D1F),
    surfaceContainer = Color(0xFF16252A),
    surfaceContainerHigh = Color(0xFF1D2F34),
    surfaceContainerHighest = Color(0xFF263A40)
)

private val FormasCmq = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

/**
 * Tema de la app. Se usa la paleta propia de CMQ Salud (no el color dinámico del
 * teléfono) para que todos los usuarios vean la misma identidad visual.
 */
@Composable
fun CMQ_SaludTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = FormasCmq,
        content = content
    )
}
