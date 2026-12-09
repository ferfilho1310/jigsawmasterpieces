package com.games.jigsawmasterpieces.ui.museum

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.ui.components.FloatingIconButton
import com.games.jigsawmasterpieces.ui.components.color
import com.games.jigsawmasterpieces.ui.components.labelRes
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.game.BoardTransform
import com.games.jigsawmasterpieces.ui.theme.Felt
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night

/** Um quadro do museu em tela cheia, com zoom, moldura conquistada e curiosidade. */
@Composable
fun ArtworkViewer(
    artwork: Artwork,
    images: ArtImages,
    frame: Frame?,
    onBack: () -> Unit,
    onPlayMore: () -> Unit,
) {
    val image by produceState<ImageBitmap?>(null, artwork.id) { value = images.thumbnail(artwork, 1600) }

    // Sem barra no topo: a obra vai até a borda e o voltar flutua por cima dela.
    val imageArea: @Composable (Modifier) -> Unit = { m ->
        Box(m.background(Felt), contentAlignment = Alignment.Center) {
            val bmp = image
            if (bmp == null) CircularProgressIndicator(color = Gold) else ZoomableImage(bmp)
            FloatingIconButton(
                "←",
                stringResource(R.string.back),
                Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Start))
                    .padding(6.dp),
                onClick = onBack,
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Night)) {
        // lidos aqui: dentro de Row/Column o escopo do BoxWithConstraints não é acessível
        val landscape = maxWidth > maxHeight
        val panelMaxHeight = maxHeight * 0.45f
        if (landscape) {
            Row(Modifier.fillMaxSize()) {
                imageArea(Modifier.weight(1.4f).fillMaxHeight())
                InfoPanel(artwork, frame, onPlayMore, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                imageArea(Modifier.weight(1f).fillMaxWidth())
                InfoPanel(artwork, frame, onPlayMore, Modifier.fillMaxWidth().heightIn(max = panelMaxHeight))
            }
        }
    }
}

@Composable
private fun InfoPanel(artwork: Artwork, frame: Frame?, onPlayMore: () -> Unit, modifier: Modifier) {
        Column(
            modifier
                .background(Gallery)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Bottom))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(artwork.title.text(), style = MaterialTheme.typography.titleLarge)
            Text("${artwork.artist} · ${artwork.year}", style = MaterialTheme.typography.bodyMedium, color = Muted)
            if (frame != null) {
                Text(
                    "🖼 " + stringResource(R.string.museum_frame, stringResource(frame.labelRes())),
                    color = Gold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(artwork.fact.text(), style = MaterialTheme.typography.bodyMedium)
            if (frame?.level != PieceCountLevel.MASTER) {
                Button(
                    onClick = onPlayMore,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                ) { Text(stringResource(R.string.museum_play_more)) }
            }
        }
}

@Composable
private fun ZoomableImage(image: ImageBitmap) {
    val transform = remember(image) { BoardTransform(image.width, image.height) }
    Canvas(
        Modifier
            .fillMaxSize()
            .pointerInput(transform) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    transform.gesture(centroid, pan, zoom, Size(size.width.toFloat(), size.height.toFloat()))
                }
            }
            .pointerInput(transform) { detectTapGestures(onDoubleTap = { transform.reset() }) },
    ) {
        val s = transform.scale(size)
        val origin = transform.offset(size)
        translate(origin.x, origin.y) {
            scale(s, s, pivot = Offset.Zero) { drawImage(image) }
        }
    }
}
