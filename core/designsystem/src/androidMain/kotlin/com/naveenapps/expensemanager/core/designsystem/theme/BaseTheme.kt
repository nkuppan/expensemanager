package com.naveenapps.expensemanager.core.designsystem.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.inter_variable
import org.jetbrains.compose.resources.Font

/*
 * What NaveenAppsTheme (com.naveenapps:designsystem 1.0.7) gave the app, copied here so the
 * library can go (OpenSpec change make-designsystem-resources-multiplatform, design D4). Values
 * read from the 1.0.7 artifact; the screenshot tests pin that the app looks the same.
 */

/** Inter as one variable font at the normal weight, as the library declared it. */
@Composable
private fun interVariable(): FontFamily = FontFamily(Font(Res.font.inter_variable, FontWeight.Normal))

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
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.surfaceContainer.toArgb()
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.surface.toArgb()
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightNavigationBars = !isDarkTheme
            insets.isAppearanceLightStatusBars = !isDarkTheme
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    MaterialTheme(colorScheme = colorScheme, typography = baseTypography(), content = content)
}
