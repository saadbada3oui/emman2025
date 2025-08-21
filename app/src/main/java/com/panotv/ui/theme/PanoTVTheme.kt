package com.panotv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.GoogleFontProvider
import com.panotv.R

// Color scheme according to design
val DarkBlue = Color(0xFF1E1E2F)
val AccentOrange = Color(0xFFFF6F3C)
val PureWhite = Color(0xFFFFFFFF)

private val LightColors = androidx.compose.material3.lightColorScheme(
    primary = AccentOrange,
    onPrimary = PureWhite,
    background = PureWhite,
    surface = PureWhite,
    onBackground = DarkBlue,
    onSurface = DarkBlue,
)

private val DarkColors = androidx.compose.material3.darkColorScheme(
    primary = AccentOrange,
    onPrimary = DarkBlue,
    background = DarkBlue,
    surface = DarkBlue,
    onBackground = PureWhite,
    onSurface = PureWhite,
)

@Composable
fun PanoTVTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Load Google Fonts (Poppins, Roboto) dynamically
    val provider = GoogleFont.Provider(
        providerAuthority = "com.google.android.gms.fonts",
        providerPackage = "com.google.android.gms",
        certificates = R.array.com_google_android_gms_fonts_certs
    )
    val poppins = GoogleFont("Poppins")
    val roboto = GoogleFont("Roboto")

    val poppinsFamily = FontFamily(
        Font(googleFont = poppins, fontProvider = provider, weight = FontWeight.Bold),
    )
    val robotoFamily = FontFamily(
        Font(googleFont = roboto, fontProvider = provider, weight = FontWeight.Normal),
    )

    val typography = Typography(
        titleLarge = androidx.compose.ui.text.TextStyle(
            fontFamily = poppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = androidx.compose.ui.unit.sp(24)
        ),
        titleMedium = androidx.compose.ui.text.TextStyle(
            fontFamily = poppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize = androidx.compose.ui.unit.sp(20)
        ),
        bodyLarge = androidx.compose.ui.text.TextStyle(
            fontFamily = robotoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = androidx.compose.ui.unit.sp(16)
        ),
        bodyMedium = androidx.compose.ui.text.TextStyle(
            fontFamily = robotoFamily,
            fontWeight = FontWeight.Normal,
            fontSize = androidx.compose.ui.unit.sp(14)
        ),
        bodySmall = androidx.compose.ui.text.TextStyle(
            fontFamily = robotoFamily,
            fontWeight = FontWeight.Normal,
            fontSize = androidx.compose.ui.unit.sp(12)
        )
    )

    val colors: ColorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content
    )
}