package com.games.jigsawmasterpieces.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.ui.components.ArtworkThumbnail
import com.games.jigsawmasterpieces.ui.components.GlyphButton
import com.games.jigsawmasterpieces.ui.components.SelectChip
import com.games.jigsawmasterpieces.ui.components.Stars
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.museum.museumItems
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night
import com.games.jigsawmasterpieces.ui.theme.OnGold
import com.games.jigsawmasterpieces.ui.theme.Success

enum class HomeTab { ARTWORKS, MUSEUM }

/** O cartão da Obra do Dia na tela inicial. */
data class DailyInfo(
    val artwork: Artwork,
    val level: PieceCountLevel,
    val percent: Int,
    val doneToday: Boolean,
    val streak: Int,
)

/** Tela inicial: abas Obras / Meu Museu, cartão da Obra do Dia e configurações. */
@Composable
fun GalleryScreen(
    catalog: Catalog,
    loading: Boolean,
    images: ArtImages,
    progress: Progress,
    progressVersion: Int,
    tab: HomeTab,
    daily: DailyInfo?,
    onTab: (HomeTab) -> Unit,
    onOpen: (Artwork) -> Unit,
    onUnlock: (Artwork) -> Unit,
    onPlayDaily: () -> Unit,
    onOpenFramed: (Artwork) -> Unit,
    onSettings: () -> Unit,
    banner: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    var askUnlock by remember { mutableStateOf<Artwork?>(null) }
    fun open(art: Artwork) {
        val locked = art.premium && !progress.isUnlocked(art.id)
        if (locked) askUnlock = art else onOpen(art)
    }

    Column(modifier.fillMaxSize().background(Night)) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = if (tab == HomeTab.MUSEUM) 104.dp else 156.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Header(onSettings)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectChip(stringResource(R.string.tab_artworks), tab == HomeTab.ARTWORKS, { onTab(HomeTab.ARTWORKS) })
                    SelectChip(stringResource(R.string.tab_museum), tab == HomeTab.MUSEUM, { onTab(HomeTab.MUSEUM) })
                }
            }
            if (!loading && catalog.artworks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(R.string.empty_catalog),
                        color = Muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp),
                    )
                }
            }
            when (tab) {
                HomeTab.ARTWORKS -> {
                    if (daily != null) {
                        item(key = "daily", span = { GridItemSpan(maxLineSpan) }) {
                            DailyCard(daily, images, onPlayDaily)
                        }
                    }
                    for ((collection, artworks) in catalog.grouped()) {
                        item(key = "h_${collection.id}", span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                collection.name.text(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Gold,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                        items(artworks, key = { it.id }) { art ->
                            // progressVersion força a releitura quando o progresso muda
                            val done = remember(art.id, progressVersion) { progress.completedLevels(art.id).size }
                            val unlocked = remember(art.id, progressVersion) { progress.isUnlocked(art.id) }
                            ArtworkCard(
                                artwork = art,
                                images = images,
                                stars = done,
                                locked = art.premium && !unlocked,
                                onClick = { open(art) },
                            )
                        }
                    }
                }
                HomeTab.MUSEUM -> museumItems(
                    catalog = catalog,
                    images = images,
                    progress = progress,
                    version = progressVersion,
                    onFramed = onOpenFramed,
                    onEmpty = { open(it) },
                )
            }
        }
        Box(Modifier.navigationBarsPadding()) { banner() }
    }

    askUnlock?.let { art ->
        AlertDialog(
            onDismissRequest = { askUnlock = null },
            title = { Text(stringResource(R.string.unlock_title)) },
            text = { Text(stringResource(R.string.unlock_message, art.title.text())) },
            confirmButton = {
                TextButton(onClick = {
                    askUnlock = null
                    onUnlock(art)
                }) { Text(stringResource(R.string.watch_ad)) }
            },
            dismissButton = {
                TextButton(onClick = { askUnlock = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun Header(onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.gallery_title), style = MaterialTheme.typography.displaySmall, color = Gold)
            Text(stringResource(R.string.gallery_subtitle), style = MaterialTheme.typography.bodyLarge, color = Muted)
        }
        GlyphButton("⚙", stringResource(R.string.settings_title), onSettings)
    }
}

@Composable
private fun DailyCard(daily: DailyInfo, images: ArtImages, onPlay: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Gallery)
            .border(1.dp, Gold.copy(alpha = 0.7f), shape)
            .clickable(onClick = onPlay)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArtworkThumbnail(
            artwork = daily.artwork,
            images = images,
            maxSidePx = 300,
            modifier = Modifier.size(84.dp).clip(RoundedCornerShape(10.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.daily_title), style = MaterialTheme.typography.labelLarge, color = Gold)
            Text(daily.artwork.title.text(), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(R.string.pieces_count, daily.level.nominal) +
                    if (daily.streak > 0) " · 🔥 " + pluralStringResource(R.plurals.streak_days, daily.streak, daily.streak) else "",
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
        }
        Spacer(Modifier.width(8.dp))
        when {
            daily.doneToday -> Text("✓ " + stringResource(R.string.daily_done), color = Success, style = MaterialTheme.typography.labelLarge)
            else -> Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Gold)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    if (daily.percent > 0) stringResource(R.string.status_progress, daily.percent) else stringResource(R.string.daily_play),
                    color = OnGold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ArtworkCard(
    artwork: Artwork,
    images: ArtImages,
    stars: Int,
    locked: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .clip(shape)
            .background(Gallery)
            .clickable(onClick = onClick),
    ) {
        Box {
            ArtworkThumbnail(
                artwork = artwork,
                images = images,
                maxSidePx = 480,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
            if (locked) {
                Box(
                    Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Gold)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🔒 " + stringResource(R.string.locked_badge), color = OnGold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                artwork.title.text(),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(artwork.artist, style = MaterialTheme.typography.labelMedium, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Stars(filled = stars, total = PieceCountLevel.entries.size, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
