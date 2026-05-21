package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

// Theme 0: Lavender Mint (Lavender base with calming mint highlights)
private val LavenderMintLight = lightColorScheme(
    primary = Color(0xFF7B66A4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3EDF7),
    onPrimaryContainer = Color(0xFF381E72),
    secondary = Color(0xFF5A756C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0ECE8),
    onSecondaryContainer = Color(0xFF21005D),
    tertiary = Color(0xFF7E5264),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    background = Color(0xFFFAF8FC),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFAF8FC),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE9E5EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFFCAC4D0),
    error = Color(0xFFB3261E)
)

private val LavenderMintDark = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFF2B8B5)
)

// Theme 1: Minty Breeze
private val MintyBreezeLight = lightColorScheme(
    primary = Color(0xFF3A887E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4F5F2),
    onPrimaryContainer = Color(0xFF0F3D37),
    secondary = Color(0xFF8B6B7C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6EBF1),
    onSecondaryContainer = Color(0xFF3B1E2E),
    tertiary = Color(0xFF5A7A2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE2F4C5),
    onTertiaryContainer = Color(0xFF1A2A04),
    background = Color(0xFFF5FAF9),
    onBackground = Color(0xFF1E2423),
    surface = Color(0xFFF5FAF9),
    onSurface = Color(0xFF1E2423),
    surfaceVariant = Color(0xFFDFEAE8),
    onSurfaceVariant = Color(0xFF424C4A),
    outline = Color(0xFFC0CDC9),
    error = Color(0xFFBA1A1A)
)

private val MintyBreezeDark = darkColorScheme(
    primary = Color(0xFF82D3C7),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF1E4F46),
    onPrimaryContainer = Color(0xFFA2EFE3),
    secondary = Color(0xFFFFB4AB),
    onSecondary = Color(0xFF3D1F2E),
    secondaryContainer = Color(0xFF533F49),
    onSecondaryContainer = Color(0xFFF5D6E6),
    tertiary = Color(0xFFC6DBA7),
    onTertiary = Color(0xFF283A14),
    tertiaryContainer = Color(0xFF3E512A),
    onTertiaryContainer = Color(0xFFE2F9C2),
    background = Color(0xFF111716),
    onBackground = Color(0xFFE0EAE7),
    surface = Color(0xFF111716),
    onSurface = Color(0xFFE0EAE7),
    surfaceVariant = Color(0xFF424C4A),
    onSurfaceVariant = Color(0xFFC0CDC9),
    outline = Color(0xFF8B9693),
    error = Color(0xFFFFB4AB)
)

// Theme 2: Sakura Blossom
private val SakuraBlossomLight = lightColorScheme(
    primary = Color(0xFFC46C7E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF0F2),
    onPrimaryContainer = Color(0xFF4A101C),
    secondary = Color(0xFF6E7A68),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFF1EE),
    onSecondaryContainer = Color(0xFF232D1F),
    tertiary = Color(0xFF8B775C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDF0DF),
    onTertiaryContainer = Color(0xFF2E200C),
    background = Color(0xFFFCF7F8),
    onBackground = Color(0xFF231F20),
    surface = Color(0xFFFCF7F8),
    onSurface = Color(0xFF231F20),
    surfaceVariant = Color(0xFFF3ECEE),
    onSurfaceVariant = Color(0xFF514547),
    outline = Color(0xFFCCBFC3),
    error = Color(0xFFB3261E)
)

private val SakuraBlossomDark = darkColorScheme(
    primary = Color(0xFFEBA6B4),
    onPrimary = Color(0xFF5B1B29),
    primaryContainer = Color(0xFF762E3B),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = Color(0xFFBFCFBF),
    onSecondary = Color(0xFF253426),
    secondaryContainer = Color(0xFF3C4B3C),
    onSecondaryContainer = Color(0xFFDCEDDC),
    tertiary = Color(0xFFDFCCA5),
    onTertiary = Color(0xFF3E3019),
    tertiaryContainer = Color(0xFF57462E),
    onTertiaryContainer = Color(0xFFFCECD1),
    background = Color(0xFF191314),
    onBackground = Color(0xFFECE0E2),
    surface = Color(0xFF191314),
    onSurface = Color(0xFFECE0E2),
    surfaceVariant = Color(0xFF504346),
    onSurfaceVariant = Color(0xFFCCBFC3),
    outline = Color(0xFF988C90),
    error = Color(0xFFF2B8B5)
)

// Theme 3: Honey Butter
private val HoneyButterLight = lightColorScheme(
    primary = Color(0xFFB18825),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3DC),
    onPrimaryContainer = Color(0xFF423000),
    secondary = Color(0xFF6F7B5E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDF3E5),
    onSecondaryContainer = Color(0xFF242A19),
    tertiary = Color(0xFF9F6E4A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECE1),
    onTertiaryContainer = Color(0xFF3B1500),
    background = Color(0xFFFDFCF7),
    onBackground = Color(0xFF211F1B),
    surface = Color(0xFFFDFCF7),
    onSurface = Color(0xFF211F1B),
    surfaceVariant = Color(0xFFECE8DF),
    onSurfaceVariant = Color(0xFF4D483E),
    outline = Color(0xFFCDC7BB),
    error = Color(0xFFBA1A1A)
)

private val HoneyButterDark = darkColorScheme(
    primary = Color(0xFFEBC169),
    onPrimary = Color(0xFF423100),
    primaryContainer = Color(0xFF5D4708),
    onPrimaryContainer = Color(0xFFFFE0A1),
    secondary = Color(0xFFB5C1A3),
    onSecondary = Color(0xFF232D18),
    secondaryContainer = Color(0xFF39432D),
    onSecondaryContainer = Color(0xFFDCEDC7),
    tertiary = Color(0xFFEECBA0),
    onTertiary = Color(0xFF3B2F1F),
    tertiaryContainer = Color(0xFF544533),
    onTertiaryContainer = Color(0xFFFFECC4),
    background = Color(0xFF161511),
    onBackground = Color(0xFFEBE6DF),
    surface = Color(0xFF161511),
    onSurface = Color(0xFFEBE6DF),
    surfaceVariant = Color(0xFF4D473E),
    onSurfaceVariant = Color(0xFFCDC7BB),
    outline = Color(0xFF969085),
    error = Color(0xFFFFB4AB)
)

// Theme 4: Ocean Mist
private val OceanMistLight = lightColorScheme(
    primary = Color(0xFF5277A3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF3FA),
    onPrimaryContainer = Color(0xFF10284D),
    secondary = Color(0xFFA57D5C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFAF2ED),
    onSecondaryContainer = Color(0xFF3C200B),
    tertiary = Color(0xFF6E789B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDEEF3),
    onTertiaryContainer = Color(0xFF1E243A),
    background = Color(0xFFF4F9FB),
    onBackground = Color(0xFF202325),
    surface = Color(0xFFF4F9FB),
    onSurface = Color(0xFF202325),
    surfaceVariant = Color(0xFFECF0F3),
    onSurfaceVariant = Color(0xFF494C51),
    outline = Color(0xFFCAD1D4),
    error = Color(0xFFBA1A1A)
)

private val OceanMistDark = darkColorScheme(
    primary = Color(0xFF9EC1EF),
    onPrimary = Color(0xFF152A42),
    primaryContainer = Color(0xFF2D4058),
    onPrimaryContainer = Color(0xFFCEEFFF),
    secondary = Color(0xFFEBAEA1),
    onSecondary = Color(0xFF381F10),
    secondaryContainer = Color(0xFF513A2B),
    onSecondaryContainer = Color(0xFFFFE0D6),
    tertiary = Color(0xFFB0CDCE),
    onTertiary = Color(0xFF1B2E2F),
    tertiaryContainer = Color(0xFF32494B),
    onTertiaryContainer = Color(0xFFCEEFF1),
    background = Color(0xFF121416),
    onBackground = Color(0xFFE2E7E9),
    surface = Color(0xFF121416),
    onSurface = Color(0xFFE2E7E9),
    surfaceVariant = Color(0xFF494C51),
    onSurfaceVariant = Color(0xFFCAD1D4),
    outline = Color(0xFF8F9398),
    error = Color(0xFFFFB4AB)
)

@Composable
fun MyApplicationTheme(
  themeIndex: Int = 0,
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> {
        when (themeIndex) {
          0 -> LavenderMintDark
          1 -> MintyBreezeDark
          2 -> SakuraBlossomDark
          3 -> HoneyButterDark
          4 -> OceanMistDark
          else -> LavenderMintDark
        }
      }
      else -> {
        when (themeIndex) {
          0 -> LavenderMintLight
          1 -> MintyBreezeLight
          2 -> SakuraBlossomLight
          3 -> HoneyButterLight
          4 -> OceanMistLight
          else -> LavenderMintLight
        }
      }
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
