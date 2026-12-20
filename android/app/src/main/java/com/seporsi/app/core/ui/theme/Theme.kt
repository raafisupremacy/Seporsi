package com.seporsi.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SeporsiColorScheme = lightColorScheme(
    primary = Sambal600,
    onPrimary = OnSambal,
    primaryContainer = Sambal100,
    onPrimaryContainer = Sambal700,
    secondary = Kunyit500,
    onSecondary = Kunyit900,
    secondaryContainer = Kunyit100,
    onSecondaryContainer = Kunyit900,
    background = Krem50,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = Abu100,
    onSurfaceVariant = InkMuted,
    outline = Garis,
    outlineVariant = GarisTegas,
    error = Merah700,
    onError = OnSambal,
    errorContainer = Merah100,
    onErrorContainer = Merah700,
)

@Composable
fun SeporsiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SeporsiColorScheme,
        typography = SeporsiTypography,
        content = content,
    )
}
