package com.games.jigsawmasterpieces.ui.game

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.HintWallet
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.data.PuzzleSlot
import com.games.jigsawmasterpieces.ui.AdActions
import com.games.jigsawmasterpieces.ui.components.text

/** Liga o [GameController] à [GameScreen] e cuida dos anúncios da partida (dicas e intersticial pós-vitória). */
@Composable
fun GameRoute(
    artwork: Artwork,
    slot: PuzzleSlot,
    catalog: Catalog,
    images: ArtImages,
    progress: Progress,
    actions: AdActions,
    onBack: () -> Unit,
    onOpenLevel: (PieceCountLevel) -> Unit,
    onGallery: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val controller = remember(slot) {
        GameController(
            scope = scope,
            images = images,
            progress = progress,
            artwork = artwork,
            slot = slot,
            museum = catalog.museum,
            premiumOf = { catalog.premiumOf(it)?.id },
        )
    }
    val ui by controller.ui.collectAsState()
    var askForHintAd by remember { mutableStateOf(false) }

    // A tela gira conforme a obra: horizontal deita o jogo, vertical deixa em pé.
    val aspect by produceState<Float?>(null, artwork.id) { value = images.boardAspect(artwork) }
    FollowArtworkOrientation(aspect)

    val roomName = ui.victory.roomCompleted?.let { catalog.collection(it)?.name?.text() }
    val unlockedTitle = ui.victory.unlockedArtworkId?.let { catalog.artwork(it)?.title?.text() }
    // Obra do Dia não oferece "próximo nível": volta para a galeria
    val next = if (slot is PuzzleSlot.Daily) null else slot.level.next

    GameScreen(
        artwork = artwork,
        level = slot.level,
        ui = ui,
        onBack = onBack,
        onDrop = controller::drop,
        onHint = { if (controller.hint() == HintResult.NeedsAd) askForHintAd = true },
        onFilter = controller::setFilter,
        onToggleGuide = controller::toggleGuide,
        onNextLevel = next?.let { level -> { actions.afterVictory { onOpenLevel(level) } } },
        onGallery = { actions.afterVictory(onGallery) },
        detailQuestion = artwork.detail?.question?.text(),
        detailAnswer = artwork.detail?.answer?.text(),
        roomName = roomName,
        unlockedTitle = unlockedTitle,
        onDetailTap = controller::tapDetail,
        onDetailSkip = controller::skipDetail,
        onDetailContinue = controller::finishDetail,
    )

    if (askForHintAd) {
        AlertDialog(
            onDismissRequest = { askForHintAd = false },
            title = { Text(stringResource(R.string.hint_ad_title)) },
            text = { Text(stringResource(R.string.hint_ad_message, HintWallet.PER_REWARD)) },
            confirmButton = {
                TextButton(onClick = {
                    askForHintAd = false
                    actions.showRewarded { earned -> if (earned) controller.grantRewardHints() }
                }) { Text(stringResource(R.string.watch_ad)) }
            },
            dismissButton = {
                TextButton(onClick = { askForHintAd = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

/**
 * Trava a orientação pela proporção da obra enquanto a partida está aberta e, ao sair, volta para
 * em pé, que é a orientação fixa do resto do app (manifest). Girar o telefone não muda nada:
 * obra vertical fica em pé travada; obra horizontal fica deitada, aceitando só virar o aparelho
 * de um lado deitado para o outro.
 * Em tablets grandes o Android 16+ pode ignorar a trava; os layouts se adaptam mesmo assim.
 */
@Composable
private fun FollowArtworkOrientation(aspect: Float?) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(aspect) {
        if (aspect != null) {
            activity.requestedOrientation = if (aspect >= 1f) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        onDispose { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
