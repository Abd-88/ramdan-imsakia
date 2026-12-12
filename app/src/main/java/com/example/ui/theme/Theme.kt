package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.domain.model.AppLanguage

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldMist,
    onPrimaryContainer = EmeraldForest,
    secondary = BrassGold,
    onSecondary = Color.White,
    secondaryContainer = BrassWashLight,
    onSecondaryContainer = BrassInkDark,
    tertiary = Color(0xFF2B5B6C),
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentBg,
    onSurface = InkDark,
    surfaceVariant = ParchmentMid,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentLow,
    surfaceContainer = ParchmentMid,
    surfaceContainerHigh = ParchmentHigh,
    outline = OutlineWarm,
    outlineVariant = OutlineWarmSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldMint,
    onPrimary = Color(0xFF032621),
    primaryContainer = Color(0xFF124B44),
    onPrimaryContainer = Color(0xFFC2F2E6),
    secondary = BrassLuminous,
    onSecondary = Color(0xFF3E2B00),
    secondaryContainer = BrassWashDark,
    onSecondaryContainer = Color(0xFFFFE7AD),
    tertiary = Color(0xFF8CCAE0),
    onTertiary = Color(0xFF072E3B),
    background = EmeraldMidnight,
    onBackground = InkLight,
    surface = EmeraldNightSurface,
    onSurface = InkLight,
    surfaceVariant = EmeraldNightContainer,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = Color(0xFF061613),
    surfaceContainerLow = Color(0xFF102B26),
    surfaceContainer = EmeraldNightContainer,
    surfaceContainerHigh = EmeraldNightContainerHigh,
    outline = OutlineDark,
    outlineVariant = Color(0xFF233D38)
)

val ImsakiyahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ImsakiyahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = imsakiyahTypography(language),
        shapes = ImsakiyahShapes,
        content = content
    )
}
