package com.games.jigsawmasterpieces.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.Detail
import com.games.jigsawmasterpieces.core.DetailChallengeState
import com.games.jigsawmasterpieces.ui.theme.Felt
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night
import com.games.jigsawmasterpieces.ui.theme.Success
import kotlin.math.min

/**
 * "Encontre o detalhe": a obra com zoom; o jogador toca onde acha que está o detalhe.
 * Coordenadas de [detail] e de [onTap] são normalizadas na imagem [image].
 */
@Composable
fun DetailChallengeOverlay(
    image: ImageBitmap,
    question: String,
    answer: String,
    detail: Detail,
    state: DetailChallengeState,
    onTap: (x: Float, y: Float) -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    val transform = remember(image) { BoardTransform(image.width, image.height) }
    val tap by rememberUpdatedState(onTap)
    val finished by rememberUpdatedState(state.finished)
    val circleColor = if (state.solved) Success else Gold

    val header: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.detail_title), style = MaterialTheme.typography.labelLarge, color = Gold)
            Spacer(Modifier.height(4.dp))
            Text(question, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        }

    }
    val imageArea: @Composable (Modifier) -> Unit = { imageModifier ->
        Box(imageModifier.background(Felt)) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(transform) {
                        detectTransformGestures { centroid, pan, zoom, _ ->
                            transform.gesture(centroid, pan, zoom, Size(size.width.toFloat(), size.height.toFloat()))
                        }
                    }
                    .pointerInput(transform) {
                        detectTapGestures(
                            onTap = { pos ->
                                if (finished) return@detectTapGestures
                                val area = Size(size.width.toFloat(), size.height.toFloat())
                                val p = transform.toBoard(pos, area)
                                val x = p.x / image.width
                                val y = p.y / image.height
                                if (x in 0f..1f && y in 0f..1f) tap(x, y)
                            },
                            onDoubleTap = { transform.reset() },
                        )
                    },
            ) {
                val s = transform.scale(size)
                val origin = transform.offset(size)
                translate(origin.x, origin.y) {
                    scale(s, s, pivot = Offset.Zero) {
                        drawImage(image)
                        val minSide = min(image.width, image.height).toFloat()
                        val stroke = Stroke(width = 3.dp.toPx() / s)
                        state.lastMiss?.let { (mx, my) ->
                            if (!state.revealed) {
                                drawCircle(
                                    color = Color(0xFFE57373),
                                    radius = minSide * 0.03f,
                                    center = Offset(mx * image.width, my * image.height),
                                    style = stroke,
                                )
                            }
                        }
                        if (state.finished) {
                            drawCircle(
                                color = circleColor,
                                radius = detail.radius * minSide,
                                center = Offset(detail.x * image.width, detail.y * image.height),
                                style = Stroke(width = 4.dp.toPx() / s),
                            )
                        }
                    }
                }
            }
        }

    }
    val panel: @Composable (Modifier) -> Unit = { panelModifier ->
        Column(
            panelModifier.background(Gallery).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when {
                state.solved -> Text(
                    stringResource(R.string.detail_found) + " " + answer,
                    style = MaterialTheme.typography.bodyLarge,
                )
                state.revealed -> Text(
                    stringResource(R.string.detail_revealed) + " " + answer,
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> Text(
                    pluralStringResource(R.plurals.detail_attempts, state.attemptsLeft, state.attemptsLeft) +
                        " · " + stringResource(R.string.detail_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
            if (state.finished) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                ) { Text(stringResource(R.string.detail_continue)) }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onSkip) { Text(stringResource(R.string.detail_skip), color = Muted) }
                }
            }
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Night)
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .systemBarsPadding()
            .displayCutoutPadding(),
    ) {
        if (maxWidth > maxHeight) {
            // deitado: obra à esquerda, pergunta e botões à direita
            Row(Modifier.fillMaxSize()) {
                imageArea(Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.width(300.dp).fillMaxHeight().background(Gallery)) {
                    header()
                    Spacer(Modifier.weight(1f))
                    panel(Modifier.fillMaxWidth())
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                header()
                imageArea(Modifier.weight(1f).fillMaxWidth())
                panel(Modifier.fillMaxWidth())
            }
        }
    }
}
