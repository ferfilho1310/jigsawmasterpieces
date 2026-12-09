package com.games.jigsawmasterpieces.ui.museum

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.MuseumRules
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.ui.components.ArtworkThumbnail
import com.games.jigsawmasterpieces.ui.components.color
import com.games.jigsawmasterpieces.ui.components.labelRes
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.GalleryHigh
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Success

/**
 * Salas do museu dentro de uma grade: um cabeçalho por coleção com o progresso e
 * uma moldura por obra (vazia, com silhueta, enquanto a obra não foi montada).
 */
fun LazyGridScope.museumItems(
    catalog: Catalog,
    images: ArtImages,
    progress: Progress,
    /** Muda quando o progresso muda, para as molduras se atualizarem. */
    version: Int,
    onFramed: (Artwork) -> Unit,
    onEmpty: (Artwork) -> Unit,
) {
    val rooms = MuseumRules.rooms(catalog.museum) { progress.completedLevels(it) }.also { version.hashCode() }
    for ((collection, artworks) in catalog.grouped()) {
        val room = rooms.first { it.collectionId == collection.id }
        item(key = "room_${collection.id}", span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        collection.name.text(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Gold,
                        modifier = Modifier.weight(1f),
                    )
                    if (room.isComplete) {
                        Text("✓ " + stringResource(R.string.museum_room_complete), color = Success, style = MaterialTheme.typography.labelLarge)
                    } else {
                        Text(
                            stringResource(R.string.museum_room_progress, room.framed, room.total),
                            color = Muted,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { room.framed.toFloat() / room.total },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = if (room.isComplete) Success else Gold,
                    trackColor = GalleryHigh,
                )
            }
        }
        items(artworks, key = { "m_${it.id}" }) { art ->
            val frame = remember(art.id, version) { Frame.of(progress.completedLevels(art.id)) }
            val solved = remember(art.id, version) { progress.isDetailSolved(art.id) }
            FramedArtwork(
                artwork = art,
                images = images,
                frame = frame,
                detailSolved = solved,
                onClick = { if (frame != null) onFramed(art) else onEmpty(art) },
            )
        }
    }
}

@Composable
fun FramedArtwork(
    artwork: Artwork,
    images: ArtImages,
    frame: Frame?,
    detailSolved: Boolean,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        val frameColor = frame?.color() ?: GalleryHigh
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
                .background(frameColor.copy(alpha = if (frame == null) 0.5f else 1f))
                .padding(if (frame == Frame.MASTERPIECE) 9.dp else 7.dp)
                .border(1.dp, Color.Black.copy(alpha = 0.35f))
                .background(Gallery)
                .padding(5.dp),
        ) {
            ArtworkThumbnail(
                artwork = artwork,
                images = images,
                maxSidePx = 400,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (frame == null) 0.22f else 1f),
            )
            if (frame == null) {
                Text(
                    "?",
                    fontSize = 34.sp,
                    color = Muted,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            if (detailSolved) {
                Text("🔍", fontSize = 14.sp, modifier = Modifier.align(Alignment.TopEnd))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            artwork.title.text(),
            style = MaterialTheme.typography.labelMedium,
            color = if (frame == null) Muted else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (frame != null) {
            Text(stringResource(frame.labelRes()), style = MaterialTheme.typography.labelMedium, color = Gold, fontSize = 11.sp)
        }
    }
}
