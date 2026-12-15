package app.sipcat.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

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
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SipCatTypography,
        shapes = SipCatShapes,
        content = content
    )
}
