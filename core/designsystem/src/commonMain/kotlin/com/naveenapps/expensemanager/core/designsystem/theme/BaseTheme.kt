package com.naveenapps.expensemanager.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.inter_variable
import org.jetbrains.compose.resources.Font

/*
 * What NaveenAppsTheme (com.naveenapps:designsystem 1.0.7) gave the app, copied here so the
 * library can go (OpenSpec change make-designsystem-resources-multiplatform, design D4). Values
 * read from the 1.0.7 artifact; the screenshot tests pin that the app looks the same.
 */

/**
 * Inter, one variable font. Each weight the type scale uses is registered so it is drawn from the
 * font's weight axis; with only Normal declared, Medium looked regular and bolder text was faked.
 */
@Composable
private fun interVariable(): FontFamily = FontFamily(
    Font(Res.font.inter_variable, FontWeight.Normal),
    Font(Res.font.inter_variable, FontWeight.Medium),
    Font(Res.font.inter_variable, FontWeight.SemiBold),
    Font(Res.font.inter_variable, FontWeight.Bold),
)

private fun FontFamily.style(
    size: Int,
    weight: FontWeight,
    lineHeight: Int,
    letterSpacing: Double,
    tabularFigures: Boolean = false,
) = TextStyle(
    fontSize = size.sp,
    fontWeight = weight,
    fontFamily = this,
    fontFeatureSettings = if (tabularFigures) "tnum" else null,
    letterSpacing = letterSpacing.sp,
    lineHeight = lineHeight.sp,
)

/**
 * The library's type scale: Inter, Material 3 sizes, tabular figures where amounts show.
 * Composable because Compose resources load the font in composition.
 */
@Composable
internal fun baseTypography(): Typography {
    val inter = interVariable()
    return remember(inter) { inter.typography() }
}

private fun FontFamily.typography() = Typography(
    displayLarge = style(57, FontWeight.Bold, 64, -0.25),
    displayMedium = style(45, FontWeight.Bold, 52, 0.0),
    displaySmall = style(36, FontWeight.SemiBold, 44, 0.0),
    headlineLarge = style(32, FontWeight.SemiBold, 40, 0.0, tabularFigures = true),
    headlineMedium = style(28, FontWeight.SemiBold, 36, 0.0, tabularFigures = true),
    headlineSmall = style(24, FontWeight.SemiBold, 32, 0.0),
    titleLarge = style(22, FontWeight.Medium, 28, 0.0),
    titleMedium = style(16, FontWeight.Medium, 24, 0.15),
    titleSmall = style(14, FontWeight.Medium, 20, 0.1),
    bodyLarge = style(16, FontWeight.Normal, 24, 0.5, tabularFigures = true),
    bodyMedium = style(14, FontWeight.Normal, 20, 0.25),
    bodySmall = style(12, FontWeight.Normal, 16, 0.4),
    labelLarge = style(14, FontWeight.Medium, 20, 0.1),
    labelMedium = style(12, FontWeight.Medium, 16, 0.5),
    labelSmall = style(11, FontWeight.Medium, 16, 0.5),
)

// The library's surfaces, for the system bars only (the app's own MaterialTheme replaces the
// rest of its colours). surfaceContainer is Material's default, as the library left it.
private val BaseLightColors = lightColorScheme(surface = Color.White)
private val BaseDarkColors = darkColorScheme(surface = Color(0xFF1A1D23))

/**
 * The outer theme ExpenseManagerTheme builds on: the library's base typography (which
 * emMaterialTypography derives from) and its system-bar colouring.
 */
@Composable
internal fun BaseTheme(
    isDarkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (isDarkTheme) BaseDarkColors else BaseLightColors
    SystemBarsEffect(isDarkTheme = isDarkTheme, colorScheme = colorScheme)
    MaterialTheme(colorScheme = colorScheme, typography = baseTypography(), content = content)
}

/**
 * Colours the system bars from [colorScheme]: status bar = surface, navigation bar =
 * surfaceContainer, light or dark icons to match [isDarkTheme]. Android only; iOS does nothing
 * for now (OpenSpec change move-designsystem-components-to-common, design D2).
 */
@Composable
internal expect fun SystemBarsEffect(isDarkTheme: Boolean, colorScheme: ColorScheme)
