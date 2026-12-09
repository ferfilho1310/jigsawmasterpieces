package com.games.jigsawmasterpieces.ui.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.GridPlanner
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.data.PuzzleSlot
import com.games.jigsawmasterpieces.ui.components.ArtworkThumbnail
import com.games.jigsawmasterpieces.ui.components.FloatingIconButton
import com.games.jigsawmasterpieces.ui.components.labelRes
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night
import com.games.jigsawmasterpieces.ui.theme.Success

/** Depois de escolher a obra: quantas peças (100 a 500), como níveis. */
@Composable
fun LevelSelectScreen(
    artwork: Artwork,
    images: ArtImages,
    progress: Progress,
    progressVersion: Int,
    onBack: () -> Unit,
    onPlay: (PieceCountLevel) -> Unit,
    onRestart: (PieceCountLevel) -> Unit,
    banner: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aspect by produceState<Float?>(null, artwork.id) { value = images.boardAspect(artwork) }
    val done = remember(artwork.id, progressVersion) { progress.completedLevels(artwork.id) }

    val hero: @Composable (Modifier) -> Unit = { m ->
        ArtworkThumbnail(
            artwork = artwork,
            images = images,
            maxSidePx = 1280,
            contentScale = ContentScale.Crop,
            modifier = m,
        )
    }
    val details: @Composable () -> Unit = {
        Text(artwork.title.text(), style = MaterialTheme.typography.headlineSmall)
        Text("${artwork.artist} · ${artwork.year}", style = MaterialTheme.typography.bodyMedium, color = Muted)
        Frame.of(done)?.let { frame ->
            Text(
                "🖼 " + stringResource(R.string.museum_frame, stringResource(frame.labelRes())),
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.choose_pieces), style = MaterialTheme.typography.titleMedium, color = Gold)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (level in PieceCountLevel.entries) {
                val percent = remember(artwork.id, level, progressVersion) {
                    progress.progressPercent(PuzzleSlot.Regular(artwork.id, level))
                }
                val count = aspect?.let { GridPlanner.plan(level.nominal, it).count } ?: level.nominal
                LevelRow(
                    level = level,
                    pieces = count,
                    completed = level in done,
                    percent = percent,
                    onPlay = { onPlay(level) },
                    onRestart = { onRestart(level) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    val back: @Composable (Modifier) -> Unit = { m ->
        FloatingIconButton(
            "←",
            stringResource(R.string.back),
            m.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Start)).padding(6.dp),
            onClick = onBack,
        )
    }

    // Sem barra no topo: a obra ocupa o alto da tela e o voltar flutua por cima dela.
    BoxWithConstraints(modifier.fillMaxSize().background(Night)) {
        // lidos aqui: dentro de Row/Column o escopo do BoxWithConstraints não é acessível
        val landscape = maxWidth > maxHeight
        val heroHeight = maxHeight * 0.42f
        if (landscape) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    hero(Modifier.fillMaxSize())
                    back(Modifier.align(Alignment.TopStart))
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) { details() }
                    Box(Modifier.navigationBarsPadding()) { banner() }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        hero(Modifier.fillMaxWidth().height(heroHeight))
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { details() }
                    }
                    back(Modifier.align(Alignment.TopStart))
                }
                Box(Modifier.navigationBarsPadding()) { banner() }
            }
        }
    }
}

@Composable
private fun LevelRow(
    level: PieceCountLevel,
    pieces: Int,
    completed: Boolean,
    percent: Int,
    onPlay: () -> Unit,
    onRestart: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val inProgress = percent > 0
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Gallery)
            .border(1.dp, if (inProgress) Gold.copy(alpha = 0.6f) else Gallery, shape)
            .clickable(onClick = onPlay)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            level.nominal.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = Gold,
            modifier = Modifier.width(64.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(stringResource(level.labelRes()), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.pieces_count, pieces),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
        }
        when {
            inProgress -> Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.status_progress, percent), color = Gold, style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = onRestart) {
                    Text(stringResource(R.string.restart), color = Muted, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            completed -> Text("✓ " + stringResource(R.string.status_done), color = Success, style = MaterialTheme.typography.labelLarge)
            else -> Text(stringResource(R.string.status_new), color = Muted, style = MaterialTheme.typography.labelLarge)
        }
    }
}
