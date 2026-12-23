package com.poketienda.app.ui.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// Paleta de plan.md, sección 7

internal val ColoresClaros = lightColorScheme(
    primary = Color(0xFFB3261E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD5),
    onPrimaryContainer = Color(0xFF410002),
    inversePrimary = Color(0xFFFFB4AA),
    secondary = Color(0xFF2B5DA8),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E2FF),
    onSecondaryContainer = Color(0xFF001A41),
    tertiary = Color(0xFF6F5D00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE16B),
    onTertiaryContainer = Color(0xFF221B00),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF201A19),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF201A19),
    surfaceVariant = Color(0xFFF5DDDA),
    onSurfaceVariant = Color(0xFF534341),
    error = Color(0xFF8C1D18),
    onError = Color(0xFFFFFFFF),
).conTonosDeLaPaleta()

internal val ColoresOscuros = darkColorScheme(
    primary = Color(0xFFFFB4AA),
    onPrimary = Color(0xFF690003),
    primaryContainer = Color(0xFF8F1410),
    onPrimaryContainer = Color(0xFFFFDAD5),
    inversePrimary = Color(0xFFB3261E),
    secondary = Color(0xFFADC6FF),
    onSecondary = Color(0xFF002E69),
    secondaryContainer = Color(0xFF0D448E),
    onSecondaryContainer = Color(0xFFD8E2FF),
    tertiary = Color(0xFFE4C532),
    onTertiary = Color(0xFF3A3000),
    tertiaryContainer = Color(0xFF544600),
    onTertiaryContainer = Color(0xFFFFE16B),
    background = Color(0xFF201A19),
    onBackground = Color(0xFFEDE0DE),
    surface = Color(0xFF201A19),
    onSurface = Color(0xFFEDE0DE),
    surfaceVariant = Color(0xFF534341),
    onSurfaceVariant = Color(0xFFD8C2BF),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
).conTonosDeLaPaleta()

/** La paleta no define estos tonos y los de Material son morados: se mezclan los que sí define. */
private fun ColorScheme.conTonosDeLaPaleta(): ColorScheme {
    fun fondo(mezcla: Float) = lerp(surface, surfaceVariant, mezcla)
    return copy(
        surfaceContainerLowest = surface,
        surfaceContainerLow = fondo(0.2f),
        surfaceContainer = fondo(0.35f),
        surfaceContainerHigh = fondo(0.35f),
        surfaceContainerHighest = fondo(0.5f),
        outline = lerp(surfaceVariant, onSurfaceVariant, 0.7f),
        outlineVariant = surfaceVariant,
        inverseSurface = onSurface,
        inverseOnSurface = surface,
    )
}

/** Mira el color y no el celular, porque el tema se podrá elegir en Perfil (RF-53). */
val ColorScheme.esOscuro: Boolean get() = background.luminance() < 0.5f

/** El rojo de la barra superior y del logotipo (plan.md, sección 7). */
val ColorScheme.fondoBarra: Color get() = if (esOscuro) primaryContainer else primary
