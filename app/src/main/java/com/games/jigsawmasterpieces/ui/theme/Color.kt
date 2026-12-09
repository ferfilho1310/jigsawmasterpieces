package com.games.jigsawmasterpieces.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Paleta do jogo. O tema claro (padrão) imita a parede clara de um museu; o escuro é opcional nas
 * configurações. Em ambos, fundo, cartões e tabuleiro têm tons bem separados e todo texto passa de 4,5:1.
 */
@Immutable
data class JigsawPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val onBackground: Color,
    val muted: Color,
    /** Dourado legível: serve para texto sobre o fundo e para botões com [onGold]. */
    val gold: Color,
    val goldDeep: Color,
    val onGold: Color,
    val success: Color,
    /** Área em volta do tabuleiro. */
    val boardArea: Color,
    /** "Cama" do tabuleiro, onde as peças encaixam: contrasta com a área e com o contorno das peças. */
    val boardBed: Color,
    val outline: Color,
)

val LightPalette = JigsawPalette(
    isDark = false,
    background = Color(0xFFF6F1E7),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFECE3D3),
    onBackground = Color(0xFF2B2621),
    muted = Color(0xFF6B6258),
    gold = Color(0xFF8A5A0B),
    goldDeep = Color(0xFF6E4708),
    onGold = Color(0xFFFFFFFF),
    success = Color(0xFF2E7D4F),
    boardArea = Color(0xFFCFC3AF),
    boardBed = Color(0xFFEAE2D4),
    outline = Color(0xFFD6CBB8),
)

val DarkPalette = JigsawPalette(
    isDark = true,
    background = Color(0xFF24212F),
    surface = Color(0xFF312D40),
    surfaceHigh = Color(0xFF3D3850),
    onBackground = Color(0xFFF5EFE4),
    muted = Color(0xFFC2BAAD),
    gold = Color(0xFFE7C27D),
    goldDeep = Color(0xFFC89B4F),
    onGold = Color(0xFF1A1205),
    success = Color(0xFF8FD6A8),
    boardArea = Color(0xFF34404A),
    boardBed = Color(0xFF4A5763),
    outline = Color(0xFF4F4963),
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

// Nomes usados pelas telas. Leem a paleta do tema atual.
val Night: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.background
val Gallery: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surface
val GalleryHigh: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surfaceHigh
val Cream: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onBackground
val Muted: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.muted
val Gold: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.gold
val GoldDeep: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.goldDeep
val OnGold: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onGold
val Success: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.success
val Felt: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.boardArea
val BoardBed: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.boardBed
val FeltLine: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.outline
