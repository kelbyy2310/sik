package app.rork.pi4p0ftgwcfak8339hhip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Tape palette: warm charcoal like a dim listening room, amber like VU-meter glow.
val Amber = Color(0xFFF0A030)
val AmberDim = Color(0xFFB77E2A)
val Cream = Color(0xFFF2EADD)
val Muted = Color(0xFFA79A88)
val Charcoal = Color(0xFF131110)
val Surface = Color(0xFF1D1A17)
val SurfaceHigh = Color(0xFF2A2620)
val Outline = Color(0xFF453E35)

private val TapeColorScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF241703),
    primaryContainer = Color(0xFF3D2D12),
    onPrimaryContainer = Color(0xFFFFDDB0),
    secondary = AmberDim,
    onSecondary = Color(0xFF241703),
    background = Charcoal,
    onBackground = Cream,
    surface = Surface,
    onSurface = Cream,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = Muted,
    outline = Outline,
    surfaceContainer = Surface,
    surfaceContainerHigh = SurfaceHigh,
)

private val TapeTypography = Typography().withSerifDisplay()

private fun Typography.withSerifDisplay(): Typography = copy(
    displayMedium = displayMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    displayLarge = displayLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    headlineMedium = headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TapeColorScheme,
        typography = TapeTypography,
        content = content,
    )
}
