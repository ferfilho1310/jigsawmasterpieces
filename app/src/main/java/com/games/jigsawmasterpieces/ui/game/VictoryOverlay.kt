package com.games.jigsawmasterpieces.ui.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.sp
import com.games.jigsawmasterpieces.ui.components.color
import com.games.jigsawmasterpieces.ui.components.labelRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night

/** Tela de vitória: a obra completa, quem pintou e uma curiosidade. */
@Composable
fun VictoryOverlay(
    artwork: Artwork,
    image: ImageBitmap,
    nextLevel: PieceCountLevel?,
    onNextLevel: (() -> Unit)?,
    onGallery: () -> Unit,
    victory: VictoryInfo = VictoryInfo(),
    roomName: String? = null,
    unlockedTitle: String? = null,
) {
    val info: @Composable () -> Unit = {
        Text(artwork.title.text(), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text("${artwork.artist} · ${artwork.year}", style = MaterialTheme.typography.bodyMedium, color = Muted)
        Spacer(Modifier.height(12.dp))
        VictoryBadges(victory, roomName, unlockedTitle)
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Gallery)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.victory_did_you_know), style = MaterialTheme.typography.labelLarge, color = Gold)
            Text(artwork.fact.text(), style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(20.dp))
        if (nextLevel != null && onNextLevel != null) {
            Button(
                onClick = onNextLevel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
            ) { Text(stringResource(R.string.victory_next, nextLevel.nominal)) }
            Spacer(Modifier.height(8.dp))
        }
        OutlinedButton(onClick = onGallery, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.victory_gallery))
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Night.copy(alpha = 0.94f))
            // bloqueia toques no tabuleiro por baixo
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .systemBarsPadding()
            .displayCutoutPadding(),
        contentAlignment = Alignment.Center,
    ) {
        if (maxWidth > maxHeight) {
            // deitado: obra à esquerda, informações à direita
            Row(Modifier.fillMaxSize().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(Modifier.weight(1.2f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.victory_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Gold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = image,
                        contentDescription = artwork.title.text(),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(6.dp)),
                    )
                }
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { info() }
            }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.victory_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Gold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Image(
                    bitmap = image,
                    contentDescription = artwork.title.text(),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .aspectRatio(image.width.toFloat() / image.height)
                        .clip(RoundedCornerShape(6.dp)),
                )
                Spacer(Modifier.height(16.dp))
                info()
            }
        }
    }
}

/** Recompensas da vitória: moldura nova, sala completa, sequência e dicas ganhas. */
@Composable
private fun VictoryBadges(victory: VictoryInfo, roomName: String?, unlockedTitle: String?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        victory.newFrame?.let { frame ->
            Badge(
                emoji = "🖼",
                text = stringResource(R.string.victory_new_frame, stringResource(frame.labelRes())),
                accent = frame.color(),
            )
        }
        if (victory.roomCompleted != null && roomName != null) {
            Badge(emoji = "🏛", text = stringResource(R.string.victory_room_complete, roomName), accent = Gold)
            if (unlockedTitle != null) {
                Badge(emoji = "🔓", text = stringResource(R.string.victory_unlocked, unlockedTitle), accent = Gold)
            }
        }
        victory.streak?.let { days ->
            Badge(emoji = "🔥", text = pluralStringResource(R.plurals.victory_streak, days, days), accent = Gold)
        }
        if (victory.hintsEarned > 0) {
            Badge(
                emoji = "💡",
                text = pluralStringResource(R.plurals.hints_earned, victory.hintsEarned, victory.hintsEarned),
                accent = Gold,
            )
        }
    }
}

@Composable
private fun Badge(emoji: String, text: String, accent: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Gallery)
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
