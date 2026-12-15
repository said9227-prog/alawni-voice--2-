package com.alawni.voice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val EmeraldDeep = Color(0xFF064E38)
val EmeraldPrimary = Color(0xFF057A55)
val EmeraldBright = Color(0xFF10B981)
val EmeraldContainerLight = Color(0xFFD1FAE5)
val EmeraldContainerDark = Color(0xFF065F46)

val GoldAccent = Color(0xFFC99B2B)
val GoldBright = Color(0xFFFBBF24)
val GoldContainerLight = Color(0xFFFEF3C7)
val GoldContainerDark = Color(0xFF5C4308)

val IvoryBackground = Color(0xFFF8FAF9)
val CrispWhite = Color(0xFFFFFFFF)
val SoftMintSurface = Color(0xFFF0F5F2)
val CharcoalInk = Color(0xFF0F241D)
val MutedSlate = Color(0xFF4B635A)

val DarkBg = Color(0xFF071510)
val DarkSurface = Color(0xFF0E211A)
val DarkSurfaceVariant = Color(0xFF152E24)

val CairoFontFamily = FontFamily(
  Font(R.font.cairo, FontWeight.Normal),
  Font(R.font.cairo, FontWeight.Medium),
  Font(R.font.cairo, FontWeight.SemiBold),
  Font(R.font.cairo, FontWeight.Bold),
)

val JakartaFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

private val AlawniLightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = CrispWhite,
  primaryContainer = EmeraldContainerLight,
  onPrimaryContainer = EmeraldDeep,
  secondary = GoldAccent,
  onSecondary = CrispWhite,
  secondaryContainer = GoldContainerLight,
  onSecondaryContainer = Color(0xFF473100),
  tertiary = EmeraldDeep,
  onTertiary = CrispWhite,
  background = IvoryBackground,
  onBackground = CharcoalInk,
  surface = CrispWhite,
  onSurface = CharcoalInk,
  surfaceVariant = SoftMintSurface,
  onSurfaceVariant = MutedSlate,
  outline = Color(0xFFC5D5CE),
  error = Color(0xFFBA1A1A),
  onError = CrispWhite,
)

private val AlawniDarkColorScheme = darkColorScheme(
  primary = EmeraldBright,
  onPrimary = Color(0xFF002116),
  primaryContainer = EmeraldContainerDark,
  onPrimaryContainer = EmeraldContainerLight,
  secondary = GoldBright,
  onSecondary = Color(0xFF3E2C00),
  secondaryContainer = GoldContainerDark,
  onSecondaryContainer = GoldContainerLight,
  tertiary = Color(0xFF6EE7B7),
  onTertiary = Color(0xFF002116),
  background = DarkBg,
  onBackground = Color(0xFFE6F2EC),
  surface = DarkSurface,
  onSurface = Color(0xFFE6F2EC),
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFAEC5BB),
  outline = Color(0xFF2B4A3D),
  error = Color(0xFFFFB4AB),
  onError = Color(0xFF690005),
)

val AlawniTypography = Typography(
  displaySmall = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 30.sp,
    lineHeight = 38.sp,
  ),
  headlineMedium = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 32.sp,
  ),
  titleLarge = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 28.sp,
  ),
  titleMedium = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 24.sp,
  ),
  bodyLarge = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 17.sp,
    lineHeight = 28.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 22.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
  ),
)

val AlawniShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun AlawniTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) AlawniDarkColorScheme else AlawniLightColorScheme,
    typography = AlawniTypography,
    shapes = AlawniShapes,
    content = content,
  )
}
