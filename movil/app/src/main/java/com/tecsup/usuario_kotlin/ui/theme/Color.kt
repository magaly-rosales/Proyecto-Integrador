package com.tecsup.usuario_kotlin.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Colores originales de Material
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Estructura de la paleta de SeñasApp
internal data class SenasPalette(
    val background: Color,
    val card: Color,
    val elevated: Color,
    val accent: Color,
    val text: Color,
    val secondaryText: Color,
    val badge: Color,
    val error: Color,
    val success: Color,
    // Colores de la web (--t-item, --t-chip, --t-borde)
    val item: Color,
    val chip: Color,
    val border: Color
)

// Tema oscuro original
internal val DarkSenasPalette = SenasPalette(
    background = Color(0xFF121417),
    card = Color(0xFF1A1D21),
    elevated = Color(0xFF24282D),
    accent = Color(0xFF3AA6AE),
    text = Color(0xFFFFFFFF),
    secondaryText = Color(0xFFD3DDE0),
    badge = Color(0xFFF5B82E),
    error = Color(0xFFFF8585),
    success = Color(0xFF4ADE80),
    item = Color(0xFF121417),
    chip = Color(0xFF24282D),
    border = Color(0xFF2A2E33)
)

// Tema claro
internal val LightSenasPalette = SenasPalette(
    background = Color(0xFFE2E5E8),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFD3D8DC),
    accent = Color(0xFF2F8F96),
    text = Color(0xFF0F181D),
    secondaryText = Color(0xFF4C5E66),
    badge = Color(0xFF8A5300),
    error = Color(0xFFB3261E),
    success = Color(0xFF17753D),
    item = Color(0xFFF6F7F8),
    chip = Color(0xFFE4EFF0),
    border = Color(0xFF9FA7AE)
)

// Paleta disponible para los componentes Compose
internal val LocalSenasPalette = staticCompositionLocalOf {
    DarkSenasPalette
}

// Compatibilidad con los colores existentes
object ProfileColors {

    val BgDark: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.background

    val CardDark: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.card

    val CardElevated: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.elevated

    val AccentCyan: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.accent

    val TextPrimary: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.text

    val TextSecondary: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.secondaryText

    val BadgeYellow: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.badge

    val ErrorColor: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.error

    val SuccessColor: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.success

    // Colores de la web
    val ItemBg: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.item

    val ChipBg: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.chip

    val WebBorder: Color
        @Composable @ReadOnlyComposable
        get() = LocalSenasPalette.current.border

    // Barra superior/inferior azul oscuro de la web (igual en claro y oscuro)
    val Navy = Color(0xFF031A27)
    val NavyPill = Color(0xFF062433)
    val NavyText = Color(0xFFCFE3EA)
    val NavyLine = Color(0xFF2BBCC9)
    val OrangeNew = Color(0xFFF28C28)

    val BorderColor: Color
        @Composable @ReadOnlyComposable
        get() = TextSecondary.copy(alpha = 0.35f)

    val DisabledBorderColor: Color
        @Composable @ReadOnlyComposable
        get() = TextSecondary.copy(alpha = 0.20f)

    val SecondaryButtonBorder: Color
        @Composable @ReadOnlyComposable
        get() = TextSecondary.copy(alpha = 0.5f)

    val ErrorBackground: Color
        @Composable @ReadOnlyComposable
        get() = ErrorColor.copy(alpha = 0.10f)

    val ErrorBorder: Color
        @Composable @ReadOnlyComposable
        get() = ErrorColor.copy(alpha = 0.35f)

    val DisabledAccent: Color
        @Composable @ReadOnlyComposable
        get() = AccentCyan.copy(alpha = 0.5f)
}