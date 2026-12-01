package com.clipdeck.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.clipdeck.app.R

/**
 * Sans is Fredoka (OFL), the wordmark's family, for general UI text.
 * Nunito is bundled for timestamps, URLs, code, counts and meta.
 * docs/DESIGN.md section 3.
 */
object ClipdeckFonts {
    val Sans = FontFamily(
        Font(R.font.fredoka_regular, FontWeight.Normal),
        Font(R.font.fredoka_bold, FontWeight.Bold),
    )
    // 500 falls back to Regular, and 600 to Bold.
    val Nunito = FontFamily(
        Font(R.font.nunito_regular, FontWeight.Normal),
        Font(R.font.nunito_bold, FontWeight.Bold),
    )
}

private fun TextStyle.sans() = copy(fontFamily = ClipdeckFonts.Sans)

/** Material 3 defaults with Fredoka; styles that set Nunito or symbols keep their own family. */
val ClipdeckTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.sans(),
        displayMedium = displayMedium.sans(),
        displaySmall = displaySmall.sans(),
        headlineLarge = headlineLarge.sans(),
        headlineMedium = headlineMedium.sans(),
        headlineSmall = headlineSmall.sans(),
        titleLarge = titleLarge.sans(),
        titleMedium = titleMedium.sans(),
        titleSmall = titleSmall.sans(),
        bodyLarge = bodyLarge.sans(),
        bodyMedium = bodyMedium.sans(),
        bodySmall = bodySmall.sans(),
        labelLarge = labelLarge.sans(),
        labelMedium = labelMedium.sans(),
        labelSmall = labelSmall.sans(),
    )
}
