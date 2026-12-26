package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BerryPrimary,
    onPrimary = BerryOnPrimary,
    primaryContainer = BerryPrimaryContainer,
    onPrimaryContainer = BerryOnPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = MintOnSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = MintOnSecondaryContainer,
    tertiary = LavenderTertiary,
    onTertiary = LavenderOnTertiary,
    tertiaryContainer = LavenderTertiaryContainer,
    onTertiaryContainer = LavenderOnTertiaryContainer,
    background = CreamBackground,
    onBackground = PlumOnBackground,
    surface = PureSurface,
    onSurface = PlumOnSurface,
    surfaceVariant = SoftLavenderSurfaceVariant,
    onSurfaceVariant = PlumMutedOnSurfaceVariant,
    outline = LavenderOutline,
    outlineVariant = LavenderOutlineVariant,
    error = StatusError,
    onError = BerryOnPrimary,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBerryPrimary,
    onPrimary = DarkBerryOnPrimary,
    primaryContainer = DarkBerryContainer,
    onPrimaryContainer = DarkBerryOnContainer,
    secondary = DarkMintSecondary,
    onSecondary = DarkMintOnSecondary,
    secondaryContainer = DarkMintContainer,
    onSecondaryContainer = DarkMintOnContainer,
    tertiary = DarkLavenderTertiary,
    onTertiary = DarkLavenderOnTertiary,
    tertiaryContainer = DarkLavenderContainer,
    onTertiaryContainer = DarkLavenderOnContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkBerryPrimary,
    onError = DarkBerryOnPrimary,
    errorContainer = DarkBerryContainer,
    onErrorContainer = DarkBerryOnContainer,
)

val KoodakYarShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun KoodakYarTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme

    // Always force full RTL layout for Persian UI
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = KoodakYarShapes,
            content = content,
        )
    }
}
