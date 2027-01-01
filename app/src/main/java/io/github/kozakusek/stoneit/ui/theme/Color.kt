package io.github.kozakusek.stoneit.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Colours by role. Goals and limits have their own roles so they never look alike. */
@Immutable
data class StoneitColors(
    val background: Color,
    val panel: Color,
    val text: Color,
    val secondaryText: Color,
    val line: Color,
    val goal: Color,
    val onGoal: Color,
    val quietGoal: Color,
    val limit: Color,
    val onLimit: Color,
    val quietLimit: Color,
    /** The soft fill inside habit icons. */
    val goalTint: Color,
    val limitTint: Color,
    /** Laid over the screen behind a sheet. */
    val scrim: Color,
)

val LightColors = StoneitColors(
    background = Color(0xFFE9EEED),
    panel = Color(0xFFF8FAF9),
    text = Color(0xFF1C2B31),
    secondaryText = Color(0xFF4C5F67),
    line = Color(0xFFB9C6C8),
    goal = Color(0xFF2B5E78),
    onGoal = Color(0xFFFFFFFF),
    quietGoal = Color(0xFFC9DBE3),
    limit = Color(0xFF8F5A24),
    onLimit = Color(0xFFFFFFFF),
    quietLimit = Color(0xFFE8D8C3),
    goalTint = Color(0xFF9DC0D0),
    limitTint = Color(0xFFDDB98B),
    scrim = Color(0x611C2B31),
)

val DarkColors = StoneitColors(
    background = Color(0xFF12191C),
    panel = Color(0xFF1C262A),
    text = Color(0xFFDDE6E7),
    secondaryText = Color(0xFFA3B4BA),
    line = Color(0xFF3F5057),
    goal = Color(0xFF8DBDD4),
    onGoal = Color(0xFF0E222B),
    quietGoal = Color(0xFF233F4C),
    limit = Color(0xFFD8AB7C),
    onLimit = Color(0xFF2A1B0B),
    quietLimit = Color(0xFF43352A),
    goalTint = Color(0xFF33606F),
    limitTint = Color(0xFF6B4C2D),
    scrim = Color(0x9904080A),
)
