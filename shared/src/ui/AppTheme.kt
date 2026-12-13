package com.davi.dev.gemmasenpai.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.davi.dev.gemmasenpai.resources.Res
import com.davi.dev.gemmasenpai.resources.pt_sans_bold
import com.davi.dev.gemmasenpai.resources.pt_sans_regular
import org.jetbrains.compose.resources.Font

/** Material theme: logo colors (light/dark follow the system) and PT Sans (bundled, OFL; see licenses/). */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val family = FontFamily(
        Font(Res.font.pt_sans_regular, FontWeight.Normal),
        Font(Res.font.pt_sans_bold, FontWeight.Bold),
    )
    val typography = remember(family) {
        with(Typography()) {
            Typography(
                displayLarge = displayLarge.copy(fontFamily = family),
                displayMedium = displayMedium.copy(fontFamily = family),
                displaySmall = displaySmall.copy(fontFamily = family),
                headlineLarge = headlineLarge.copy(fontFamily = family),
                headlineMedium = headlineMedium.copy(fontFamily = family),
                headlineSmall = headlineSmall.copy(fontFamily = family),
                titleLarge = titleLarge.copy(fontFamily = family),
                titleMedium = titleMedium.copy(fontFamily = family),
                titleSmall = titleSmall.copy(fontFamily = family),
                bodyLarge = bodyLarge.copy(fontFamily = family),
                bodyMedium = bodyMedium.copy(fontFamily = family),
                bodySmall = bodySmall.copy(fontFamily = family),
                labelLarge = labelLarge.copy(fontFamily = family),
                labelMedium = labelMedium.copy(fontFamily = family),
                labelSmall = labelSmall.copy(fontFamily = family),
            )
        }
    }
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = typography,
        content = content,
    )
}
