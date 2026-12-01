package com.clipdeck.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.clipdeck.app.R

/**
 * Sans is Fredoka (OFL), the wordmark's family: every UI text.
 * Mono is the bundled Google Sans Code: timestamps, URLs, code, counts and meta.
 * docs/DESIGN.md section 3.
 */
object ClipdeckFonts {
    // Two static cuts: 500 falls back to Regular, 600 to Bold.
    val Sans = FontFamily(
        Font(R.font.fredoka_regular, FontWeight.Normal),
        Font(R.font.fredoka_bold, FontWeight.Bold),
    )
    val Mono = FontFamily(
        Font(R.font.google_sans_code_regular, FontWeight.Normal),
        Font(R.font.google_sans_code_medium, FontWeight.Medium),
        Font(R.font.google_sans_code_semibold, FontWeight.SemiBold),
    )
}

private fun TextStyle.sans() = copy(fontFamily = ClipdeckFonts.Sans)

/** Material 3 defaults with Fredoka; styles that set their own family (mono, symbols) keep it. */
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
