package app.sipcat.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = CutePink,
    onPrimary = OnCutePink,
    secondary = SkyBlue,
    onSecondary = OnCutePink,
    tertiary = PeachAccent,
    onTertiary = CocoaText,
    background = CreamBackground,
    onBackground = CocoaText,
    surface = LightSurface,
    onSurface = CocoaText,
    surfaceVariant = CreamBackground,
    onSurfaceVariant = LightMutedText,
    outline = LightMutedText
)

private val DarkColors = darkColorScheme(
    primary = DarkPink,
    onPrimary = OnDarkPink,
    secondary = DarkWater,
    onSecondary = DarkBackground,
    tertiary = DarkPeach,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkMutedText,
    outline = DarkMutedText
)

private val SipCatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SipCatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SipCatTypography,
        shapes = SipCatShapes,
        content = content
    )
}
