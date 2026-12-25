package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.EN }

private val SteppyLightColorScheme = lightColorScheme(
    primary = SteppyColors.Pill,
    onPrimary = SteppyColors.PillContent,
    primaryContainer = SteppyColors.GreenLight,
    onPrimaryContainer = SteppyColors.Ink,
    secondary = SteppyColors.Green,
    onSecondary = SteppyColors.PillContent,
    secondaryContainer = SteppyColors.GreenLight,
    onSecondaryContainer = SteppyColors.Ink,
    tertiary = SteppyColors.Gold,
    onTertiary = SteppyColors.PillContent,
    tertiaryContainer = SteppyColors.GoldLight,
    onTertiaryContainer = SteppyColors.Ink,
    background = SteppyColors.Cream,
    onBackground = SteppyColors.Ink,
    surface = SteppyColors.CardWhite,
    onSurface = SteppyColors.Ink,
    surfaceVariant = SteppyColors.CreamSurface,
    onSurfaceVariant = SteppyColors.Muted,
    surfaceContainerLowest = SteppyColors.CardWhite,
    surfaceContainerLow = SteppyColors.Cream,
    surfaceContainer = SteppyColors.CreamSurface,
    surfaceContainerHigh = SteppyColors.CreamDeep,
    outline = SteppyColors.CreamDeep,
    outlineVariant = SteppyColors.NeutralBar,
    error = SteppyColors.Terracotta,
    onError = SteppyColors.PillContent
)

private val SteppyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(999.dp)
)

@Composable
fun SteppybaraTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides direction
    ) {
        MaterialTheme(
            colorScheme = SteppyLightColorScheme,
            typography = steppyTypography(language),
            shapes = SteppyShapes,
            content = content
        )
    }
}
