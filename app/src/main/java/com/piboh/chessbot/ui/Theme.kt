package com.piboh.chessbot.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF07070A)
val Accent = Color(0xFFA897FF)
val Mint = Color(0xFF6FE7C2)
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xB8F5F5F7)
val TextTertiary = Color(0x8AF5F5F7)
val ColorWarning = Color(0xFFFF9B9B)

private val Scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF170F2C),
    secondary = Mint,
    onSecondary = Color(0xFF04201A),
    background = Ink,
    onBackground = TextPrimary,
    surface = Color(0xFF121218),
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF1A1A22),
    onSurfaceVariant = TextSecondary,
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineSmall = TextStyle(fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
)

@Composable
fun ChessBotTheme(content: @Composable () -> Unit) {
    // MaterialTheme does not provide a content colour, and the platform default is black.
    CompositionLocalProvider(LocalContentColor provides TextPrimary) {
        MaterialTheme(colorScheme = Scheme, typography = AppTypography, content = content)
    }
}
