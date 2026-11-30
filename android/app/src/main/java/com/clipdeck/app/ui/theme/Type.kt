package com.clipdeck.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.clipdeck.app.R

/**
 * The mono family is the bundled Google Sans Code from `brand/fonts`, not a
 * platform monospace. Used for timestamps, URLs, code, counts and meta.
 * docs/DESIGN.md section 3.
 */
object ClipdeckFonts {
    val Mono = FontFamily(
        Font(R.font.google_sans_code_regular, FontWeight.Normal),
        Font(R.font.google_sans_code_medium, FontWeight.Medium),
        Font(R.font.google_sans_code_semibold, FontWeight.SemiBold),
    )
}
