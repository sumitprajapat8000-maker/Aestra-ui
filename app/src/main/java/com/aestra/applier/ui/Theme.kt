package com.aestra.applier.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.aestra.applier.R

val AxBg = Color(0xFF09090D)
val AxSurface = Color(0xFF15151D)
val AxAccent = Color(0xFFB59AFF)
val AxText = Color(0xFFF7F5FF)
val AxDim = Color(0xFF92909F)
val AxNav = Color(0xFF101017)
val AxOnAccent = Color(0xFF15101F)

val DmSans = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_bold, FontWeight.Bold),
)

// Heading font. Ships as Crimson Text (OFL). To use Playfair Display, replace
// res/font/display_medium.ttf and display_bold.ttf with the Playfair files (same names). No code change needed.
val Display = FontFamily(
    Font(R.font.display_medium, FontWeight.Normal),
    Font(R.font.display_medium, FontWeight.Medium),
    Font(R.font.display_bold, FontWeight.Bold),
)

private fun typography(): Typography {
    val b = Typography()
    fun TextStyle.f(f: FontFamily) = copy(fontFamily = f)
    return Typography(
        displayLarge = b.displayLarge.f(Display), displayMedium = b.displayMedium.f(Display), displaySmall = b.displaySmall.f(Display),
        headlineLarge = b.headlineLarge.f(Display), headlineMedium = b.headlineMedium.f(Display), headlineSmall = b.headlineSmall.f(Display),
        titleLarge = b.titleLarge.f(Display), titleMedium = b.titleMedium.f(DmSans), titleSmall = b.titleSmall.f(DmSans),
        bodyLarge = b.bodyLarge.f(DmSans), bodyMedium = b.bodyMedium.f(DmSans), bodySmall = b.bodySmall.f(DmSans),
        labelLarge = b.labelLarge.f(DmSans), labelMedium = b.labelMedium.f(DmSans), labelSmall = b.labelSmall.f(DmSans),
    )
}

private val scheme = darkColorScheme(
    primary = AxAccent, onPrimary = AxOnAccent,
    background = AxBg, onBackground = AxText,
    surface = AxSurface, onSurface = AxText,
    surfaceVariant = AxSurface, onSurfaceVariant = AxDim,
    secondaryContainer = Color(0xFF2A2250), onSecondaryContainer = AxText,
    outline = Color(0x33FFFFFF), outlineVariant = Color(0x1AFFFFFF),
)

@Composable
fun AestraUi(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography(), content = content)
}
