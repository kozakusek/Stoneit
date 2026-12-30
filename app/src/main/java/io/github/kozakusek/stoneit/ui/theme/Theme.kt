package io.github.kozakusek.stoneit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { LightColors }
private val LocalTextStyles = staticCompositionLocalOf { stoneitTextStyles(plainHeadings = false) }

/** The app's colours and text styles, for use inside [StoneitTheme]. */
object StoneitTheme {
    val colors: StoneitColors
        @Composable @ReadOnlyComposable get() = LocalColors.current
    val text: StoneitTextStyles
        @Composable @ReadOnlyComposable get() = LocalTextStyles.current
}

/** Colours are always the app's own. Wallpaper colours could make goals and limits look alike. */
@Composable
fun StoneitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    plainHeadings: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val text = remember(plainHeadings) { stoneitTextStyles(plainHeadings) }
    CompositionLocalProvider(LocalColors provides colors, LocalTextStyles provides text) {
        MaterialTheme(
            colorScheme = materialColors(colors, darkTheme),
            typography = materialTypography(text),
            content = content,
        )
    }
}

/** Lets Material components pick up the app's colours. */
private fun materialColors(colors: StoneitColors, dark: Boolean) =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.goal,
        onPrimary = colors.onGoal,
        primaryContainer = colors.quietGoal,
        onPrimaryContainer = colors.text,
        secondary = colors.goal,
        onSecondary = colors.onGoal,
        secondaryContainer = colors.quietGoal,
        onSecondaryContainer = colors.text,
        tertiary = colors.limit,
        onTertiary = colors.onLimit,
        tertiaryContainer = colors.quietLimit,
        onTertiaryContainer = colors.text,
        background = colors.background,
        onBackground = colors.text,
        surface = colors.background,
        onSurface = colors.text,
        surfaceVariant = colors.panel,
        onSurfaceVariant = colors.secondaryText,
        surfaceContainerLowest = colors.panel,
        surfaceContainerLow = colors.panel,
        surfaceContainer = colors.panel,
        surfaceContainerHigh = colors.panel,
        surfaceContainerHighest = colors.panel,
        outline = colors.line,
        outlineVariant = colors.line,
    )

private fun materialTypography(text: StoneitTextStyles) = Typography(
    headlineLarge = text.mainTitle,
    headlineMedium = text.pageTitle,
    titleLarge = text.group,
    titleMedium = text.rowName,
    bodyLarge = text.body,
    bodyMedium = text.small,
    labelLarge = text.button,
)
