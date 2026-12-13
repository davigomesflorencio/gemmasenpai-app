package com.davi.dev.gemmasenpai.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palette sampled from the app logo: navy #0C163A, indigo #314179, violet #A258E6, lavender #7D7CDA,
// cyan #60CDE1 and pink #E967A6. Dark is the logo's own look; light uses deeper tones for contrast.
// Error colors are left at the Material defaults.
val DarkColors = darkColorScheme(
    primary = Color(0xFFB07CF0), onPrimary = Color(0xFF2A0F55),
    primaryContainer = Color(0xFF4A2A8C), onPrimaryContainer = Color(0xFFEBDDFF),
    secondary = Color(0xFF60CDE1), onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF004F58), onSecondaryContainer = Color(0xFFBEEFFA),
    tertiary = Color(0xFFE967A6), onTertiary = Color(0xFF55003A),
    tertiaryContainer = Color(0xFF7A2656), onTertiaryContainer = Color(0xFFFFD8EA),
    background = Color(0xFF0C163A), onBackground = Color(0xFFE3E7F7),
    surface = Color(0xFF0C163A), onSurface = Color(0xFFE3E7F7),
    surfaceVariant = Color(0xFF26346C), onSurfaceVariant = Color(0xFFBFCBE0),
    surfaceContainerLowest = Color(0xFF080F2B), surfaceContainerLow = Color(0xFF121C47),
    surfaceContainer = Color(0xFF172252), surfaceContainerHigh = Color(0xFF1E2A5E),
    surfaceContainerHighest = Color(0xFF26346C),
    outline = Color(0xFF7F8DB5), outlineVariant = Color(0xFF2C3B73),
)

val LightColors = lightColorScheme(
    primary = Color(0xFF6B3FC4), onPrimary = Color.White,
    primaryContainer = Color(0xFFEBDDFF), onPrimaryContainer = Color(0xFF26005A),
    secondary = Color(0xFF006A78), onSecondary = Color.White,
    secondaryContainer = Color(0xFFBEEFFA), onSecondaryContainer = Color(0xFF001F25),
    tertiary = Color(0xFFB02F74), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8EA), onTertiaryContainer = Color(0xFF3D0026),
    background = Color(0xFFF7F8FF), onBackground = Color(0xFF0C163A),
    surface = Color(0xFFF7F8FF), onSurface = Color(0xFF0C163A),
    surfaceVariant = Color(0xFFDBE0F2), onSurfaceVariant = Color(0xFF3E4A75),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF0F2FC),
    surfaceContainer = Color(0xFFE9ECF8), surfaceContainerHigh = Color(0xFFE2E6F5),
    surfaceContainerHighest = Color(0xFFDBE0F2),
    outline = Color(0xFF6F7BA6), outlineVariant = Color(0xFFC5CCE6),
)
