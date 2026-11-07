package it.marcozanetti.androidapilevels.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import it.marcozanetti.androidapilevels.R

/** Display font used for titles and headlines; body text keeps the system font. */
val DisplayFontFamily = FontFamily(Font(R.font.montserrat_bold, FontWeight.Bold))

private val Base = Typography()

val Typography = Typography(
    headlineMedium = Base.headlineMedium.copy(fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold),
    headlineSmall = Base.headlineSmall.copy(fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    labelSmall = Base.labelSmall.copy(fontWeight = FontWeight.SemiBold)
)

