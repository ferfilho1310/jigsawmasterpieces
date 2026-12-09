package com.games.jigsawmasterpieces.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.games.jigsawmasterpieces.ui.theme.LocalPalette
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Localized
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.GalleryHigh
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.OnGold

@Composable
fun isPortuguese(): Boolean = LocalConfiguration.current.locales[0].language == "pt"

@Composable
fun Localized.text(): String = get(isPortuguese())

@StringRes
fun Frame.labelRes(): Int = when (this) {
    Frame.WOOD -> R.string.frame_wood
    Frame.BRONZE -> R.string.frame_bronze
    Frame.SILVER -> R.string.frame_silver
    Frame.GOLD -> R.string.frame_gold
    Frame.MASTERPIECE -> R.string.frame_masterpiece
}

/** Cor principal de cada moldura. */
fun Frame.color(): Color = when (this) {
    Frame.WOOD -> Color(0xFF8B5A2B)
    Frame.BRONZE -> Color(0xFFB0773A)
    Frame.SILVER -> Color(0xFFC9CED6)
    Frame.GOLD -> Color(0xFFE2B84C)
    Frame.MASTERPIECE -> Color(0xFFF5D27A)
}

@StringRes
fun PieceCountLevel.labelRes(): Int = when (this) {
    PieceCountLevel.EASY -> R.string.level_easy
    PieceCountLevel.MEDIUM -> R.string.level_medium
    PieceCountLevel.HARD -> R.string.level_hard
    PieceCountLevel.EXPERT -> R.string.level_expert
    PieceCountLevel.MASTER -> R.string.level_master
}

/** Miniatura carregada fora da thread principal, recortada para preencher o espaço. */
@Composable
fun ArtworkThumbnail(
    artwork: Artwork,
    images: ArtImages,
    maxSidePx: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val bitmap by produceState<ImageBitmap?>(null, artwork.id, maxSidePx) {
        value = images.thumbnail(artwork, maxSidePx)
    }
    Box(modifier.background(GalleryHigh)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** Botão redondo com um símbolo de texto (evita depender da biblioteca de ícones). */
@Composable
fun GlyphButton(
    glyph: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    badge: String? = null,
) {
    Box(modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (highlighted) Gold.copy(alpha = 0.22f) else Color.Transparent)
                .clickable(onClickLabel = contentDescription, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, fontSize = 20.sp, color = if (highlighted) Gold else MaterialTheme.colorScheme.onSurface)
        }
        if (badge != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Gold),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge, color = OnGold, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun SelectChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .clip(shape)
            .background(if (selected) Gold else Color.Transparent)
            .border(1.dp, if (selected) Gold else Muted.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) OnGold else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** ★★★☆☆ */
@Composable
fun Stars(filled: Int, total: Int, modifier: Modifier = Modifier) {
    Text(
        text = "★".repeat(filled) + "☆".repeat((total - filled).coerceAtLeast(0)),
        color = Gold,
        fontSize = 13.sp,
        letterSpacing = 1.sp,
        modifier = modifier,
    )
}

/**
 * Regra de controles flutuantes: tudo que fica por cima de uma imagem vai num fundo sólido
 * (cartão a 92% com contorno e sombra). Assim o contraste não depende das cores da obra.
 */
@Composable
fun FloatingIconButton(
    glyph: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    badge: String? = null,
    onClick: (() -> Unit)? = null,
    /** Alternativa a [onClick]: chamado com true ao apertar e false ao soltar (ex.: "segure para ver"). */
    onHold: ((Boolean) -> Unit)? = null,
) {
    val hold by rememberUpdatedState(onHold)
    val palette = LocalPalette.current
    Box(modifier.size(56.dp), contentAlignment = Alignment.Center) {
        val base = Modifier
            .size(52.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(if (highlighted) palette.gold else palette.surface.copy(alpha = 0.92f))
            .border(1.dp, palette.outline, CircleShape)
            .semantics { this.contentDescription = contentDescription }
        val interactive = when {
            onClick != null -> base.clickable(role = Role.Button, onClick = onClick)
            onHold != null -> base.pointerInput(Unit) {
                detectTapGestures(onPress = {
                    hold?.invoke(true)
                    tryAwaitRelease()
                    hold?.invoke(false)
                })
            }
            else -> base
        }
        val tint = if (highlighted) palette.onGold else palette.onBackground
        Box(interactive, contentAlignment = Alignment.Center) {
            if (glyph == BACK_GLYPH) {
                // a seta "←" como texto fica baixa e torta (métrica da fonte): desenhada em vetor, centrada no círculo
                BackArrow(tint, Modifier.size(26.dp))
            } else {
                Text(
                    glyph,
                    color = tint,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
                    ),
                )
            }
        }
        if (badge != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(palette.gold),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge, color = palette.onGold, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

const val BACK_GLYPH = "←"

/** Seta de voltar em vetor: geometricamente centrada na caixa recebida. */
@Composable
private fun BackArrow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        val cy = h / 2f
        val left = w * 0.18f
        val right = w * 0.84f
        val head = w * 0.30f
        val arrow = Path().apply {
            moveTo(right, cy); lineTo(left, cy)
            moveTo(left + head, cy - head); lineTo(left, cy); lineTo(left + head, cy + head)
        }
        drawPath(arrow, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Texto por cima de imagem: sempre dentro desta pílula sólida. */
@Composable
fun FloatingPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val palette = LocalPalette.current
    Box(
        modifier
            .shadow(3.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(palette.surface.copy(alpha = 0.92f))
            .border(1.dp, palette.outline, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides palette.onBackground) { content() }
    }
}
