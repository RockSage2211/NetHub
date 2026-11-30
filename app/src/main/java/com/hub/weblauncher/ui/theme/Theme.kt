package com.hub.weblauncher.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val PureBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF0C120E)
val SurfaceCard = Color(0xFF121A14)
val SurfaceDialog = Color(0xFF162019)
val DarkGreenPrimary = Color(0xFF2E7D32)
val DarkGreenDeep = Color(0xFF143818)
val DarkGreenMuted = Color(0xFF1B5E20)
val SageAccent = Color(0xFF81C784)
val SageLight = Color(0xFFA5D6A7)
val TextPrimary = Color(0xFFE6ECE7)
val TextMuted = Color(0xFF8FA392)
val BorderGreenGray = Color(0xFF243627)

private val BlackGreenColorScheme = darkColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = Color(0xFFE8F5E9),
    primaryContainer = DarkGreenDeep,
    onPrimaryContainer = SageLight,
    secondary = DarkGreenMuted,
    onSecondary = Color(0xFFE8F5E9),
    secondaryContainer = Color(0xFF122B15),
    onSecondaryContainer = SageAccent,
    tertiary = Color(0xFF388E3C),
    onTertiary = Color(0xFFE8F5E9),
    background = PureBlack,
    onBackground = TextPrimary,
    surface = PureBlack,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceDialog,
    surfaceContainerHighest = Color(0xFF1C2920),
    outline = BorderGreenGray,
    outlineVariant = Color(0xFF1A261C),
    error = Color(0xFFE57373),
    onError = Color(0xFF2B0B0E),
    errorContainer = Color(0xFF3B1219),
    onErrorContainer = Color(0xFFFFCDD2)
)

@Composable
fun WebHubTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PureBlack.toArgb()
            window.navigationBarColor = PureBlack.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = BlackGreenColorScheme,
        content = content
    )
}
