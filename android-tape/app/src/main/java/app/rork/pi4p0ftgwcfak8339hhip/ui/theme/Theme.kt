package app.rork.pi4p0ftgwcfak8339hhip.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Tape Palette
private val TapeDarkBackground = Color(0xFF121212)
private val TapeDarkSurface = Color(0xFF1E1E1E)
private val TapeDarkSurfaceVariant = Color(0xFF2A2A2A)
private val TapeDarkPrimary = Color(0xFFFF6D00)      // Cassette amber/orange accent
private val TapeDarkSecondary = Color(0xFFFFAB40)
private val TapeDarkOnBackground = Color(0xFFF5F5F5)
private val TapeDarkOnSurface = Color(0xFFE0E0E0)
private val TapeDarkOnSurfaceVariant = Color(0xFF9E9E9E)

// Light Tape Palette
private val TapeLightBackground = Color(0xFFF6F4F0)     // Warm analog paper tone
private val TapeLightSurface = Color(0xFFFFFFFF)
private val TapeLightSurfaceVariant = Color(0xFFEAE6DF)
private val TapeLightPrimary = Color(0xFFE65100)
private val TapeLightSecondary = Color(0xFFF57C00)
private val TapeLightOnBackground = Color(0xFF1A1A1A)
private val TapeLightOnSurface = Color(0xFF212121)
private val TapeLightOnSurfaceVariant = Color(0xFF616161)

private val DarkColorScheme = darkColorScheme(
    primary = TapeDarkPrimary,
    onPrimary = Color.Black,
    secondary = TapeDarkSecondary,
    onSecondary = Color.Black,
    background = TapeDarkBackground,
    onBackground = TapeDarkOnBackground,
    surface = TapeDarkSurface,
    onSurface = TapeDarkOnSurface,
    surfaceVariant = TapeDarkSurfaceVariant,
    onSurfaceVariant = TapeDarkOnSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = TapeLightPrimary,
    onPrimary = Color.White,
    secondary = TapeLightSecondary,
    onSecondary = Color.White,
    background = TapeLightBackground,
    onBackground = TapeLightOnBackground,
    surface = TapeLightSurface,
    onSurface = TapeLightOnSurface,
    surfaceVariant = TapeLightSurfaceVariant,
    onSurfaceVariant = TapeLightOnSurfaceVariant
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
