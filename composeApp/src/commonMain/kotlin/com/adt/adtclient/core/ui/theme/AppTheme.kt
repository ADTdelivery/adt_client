package com.adt.adtclient.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Brand700,
    onPrimary = NeutralWhite,
    primaryContainer = Brand50,
    onPrimaryContainer = Brand900,
    secondary = Brand400,
    onSecondary = NeutralWhite,
    secondaryContainer = Brand100,
    onSecondaryContainer = Brand800,
    tertiary = PurpleAccent,
    onTertiary = NeutralWhite,
    error = ErrorDark,
    onError = NeutralWhite,
    errorContainer = ErrorLight,
    onErrorContainer = ErrorDark,
    background = NeutralWhite,
    onBackground = NeutralGray900,
    surface = NeutralWhite,
    onSurface = NeutralGray900,
    surfaceVariant = NeutralGray100,
    onSurfaceVariant = NeutralGray600,
    outline = NeutralGray300,
    outlineVariant = NeutralGray200,
)

@Composable
fun MototaxiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = interTypography(),
        content = content
    )
}
