package com.poketienda.app.ui.tema

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

// Tamaños de Material 3, con los títulos más marcados
internal val Tipografia = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}
