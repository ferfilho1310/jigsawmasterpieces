package com.games.jigsawmasterpieces.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.games.jigsawmasterpieces.ads.BannerSlot
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.NotificationPrompt
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.CatalogRepository
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.data.PuzzleSlot
import com.games.jigsawmasterpieces.data.Today
import com.games.jigsawmasterpieces.data.dailyFor
import com.games.jigsawmasterpieces.ui.game.GameRoute
import com.games.jigsawmasterpieces.ui.gallery.DailyInfo
import com.games.jigsawmasterpieces.ui.gallery.GalleryScreen
import com.games.jigsawmasterpieces.ui.gallery.HomeTab
import com.games.jigsawmasterpieces.ui.levels.LevelSelectScreen
import com.games.jigsawmasterpieces.ui.museum.ArtworkViewer
import com.games.jigsawmasterpieces.ui.settings.NotificationInviteDialog
import com.games.jigsawmasterpieces.ui.settings.SettingsDialog

/** Ações de anúncio fornecidas pela Activity; as telas não conhecem o SDK. */
class AdActions(
    /** Chamado ao sair da tela de vitória: pode mostrar um intersticial antes de [then]. */
    val afterVictory: (then: () -> Unit) -> Unit,
    val showRewarded: (onResult: (earned: Boolean) -> Unit) -> Unit,
    val openPrivacyOptions: () -> Unit,
) {
    companion object {
        val NONE = AdActions(afterVictory = { it() }, showRewarded = { it(true) }, openPrivacyOptions = {})
    }
}

sealed interface Screen {
    data object Gallery : Screen
    data class Levels(val artworkId: String) : Screen
    data class Game(val slot: PuzzleSlot) : Screen
    data class Viewer(val artworkId: String) : Screen
}

@Composable
fun JigsawRoot(
    catalogRepository: CatalogRepository,
    progress: Progress,
    actions: AdActions,
    adsReady: Boolean,
    privacyRequired: Boolean,
    onNotificationsChanged: () -> Unit = {},
) {
    val context = LocalContext.current
    val loadedCatalog by produceState<Catalog?>(null) { value = catalogRepository.load() }
    val catalog = loadedCatalog ?: Catalog.EMPTY
    val progressVersion by progress.version.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Gallery) }
    var tab by remember { mutableStateOf(HomeTab.ARTWORKS) }
    var showSettings by remember { mutableStateOf(false) }
    var showInvite by remember { mutableStateOf(false) }

    fun needsPermission(): Boolean = Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        progress.notificationsAccepted = granted
        progress.notificationsEnabled = granted
        onNotificationsChanged()
    }

    fun enableNotifications() {
        if (needsPermission()) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            progress.notificationsAccepted = true
            progress.notificationsEnabled = true
            onNotificationsChanged()
        }
    }

    // convite de notificações: fora do jogo, depois da 1ª vitória (e uma única vez mais, depois da 5ª)
    val canInvite = screen !is Screen.Game &&
        NotificationPrompt.shouldAsk(progress.totalWins, progress.notificationPromptsShown, progress.notificationsAccepted)
    LaunchedEffect(canInvite, progressVersion) {
        if (canInvite && !showInvite) {
            progress.notificationPromptsShown = progress.notificationPromptsShown + 1
            showInvite = true
        }
    }

    BackHandler(enabled = screen != Screen.Gallery) {
        screen = when (val s = screen) {
            is Screen.Game -> if (s.slot is PuzzleSlot.Daily) Screen.Gallery else Screen.Levels(s.slot.artworkId)
            else -> Screen.Gallery
        }
    }

    when (val s = screen) {
        Screen.Gallery -> {
            val today = remember(progressVersion) { Today.now() }
            val daily = remember(catalog, today, progressVersion) {
                catalog.dailyFor(today)?.let { slot ->
                    catalog.artwork(slot.artworkId)?.let { art ->
                        DailyInfo(
                            artwork = art,
                            level = slot.level,
                            percent = progress.progressPercent(slot),
                            doneToday = progress.streak.completedToday(today.epochDay),
                            streak = progress.streak.shown(today.epochDay),
                        )
                    }
                }
            }
            GalleryScreen(
                catalog = catalog,
                loading = loadedCatalog == null,
                images = catalogRepository,
                progress = progress,
                progressVersion = progressVersion,
                tab = tab,
                daily = daily,
                onTab = { tab = it },
                onOpen = { screen = Screen.Levels(it.id) },
                onUnlock = { art ->
                    actions.showRewarded { earned ->
                        if (earned) {
                            progress.unlock(art.id)
                            screen = Screen.Levels(art.id)
                        }
                    }
                },
                onPlayDaily = { catalog.dailyFor(today)?.let { screen = Screen.Game(it) } },
                onOpenFramed = { screen = Screen.Viewer(it.id) },
                onSettings = { showSettings = true },
                banner = { BannerSlot(adsReady) },
            )
        }

        is Screen.Levels -> {
            val art = catalog.artwork(s.artworkId)
            if (art == null) {
                screen = Screen.Gallery
            } else {
                LevelSelectScreen(
                    artwork = art,
                    images = catalogRepository,
                    progress = progress,
                    progressVersion = progressVersion,
                    onBack = { screen = Screen.Gallery },
                    onPlay = { level -> screen = Screen.Game(PuzzleSlot.Regular(art.id, level)) },
                    onRestart = { level ->
                        val slot = PuzzleSlot.Regular(art.id, level)
                        progress.clearSave(slot)
                        screen = Screen.Game(slot)
                    },
                    banner = { BannerSlot(adsReady) },
                )
            }
        }

        is Screen.Game -> {
            val art = catalog.artwork(s.slot.artworkId)
            if (art == null) {
                screen = Screen.Gallery
            } else {
                GameRoute(
                    artwork = art,
                    slot = s.slot,
                    catalog = catalog,
                    images = catalogRepository,
                    progress = progress,
                    actions = actions,
                    onBack = {
                        screen = if (s.slot is PuzzleSlot.Daily) Screen.Gallery else Screen.Levels(art.id)
                    },
                    onOpenLevel = { level -> screen = Screen.Game(PuzzleSlot.Regular(art.id, level)) },
                    onGallery = { screen = Screen.Gallery },
                )
            }
        }

        is Screen.Viewer -> {
            val art = catalog.artwork(s.artworkId)
            if (art == null) {
                screen = Screen.Gallery
            } else {
                val frame = remember(art.id, progressVersion) { Frame.of(progress.completedLevels(art.id)) }
                ArtworkViewer(
                    artwork = art,
                    images = catalogRepository,
                    frame = frame,
                    onBack = { screen = Screen.Gallery },
                    onPlayMore = { screen = Screen.Levels(art.id) },
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            notificationsOn = progress.notificationsEnabled && progress.notificationsAccepted && !needsPermission(),
            guideOn = progress.showGuide,
            darkOn = progress.darkTheme,
            hintBank = progress.hintBank,
            privacyRequired = privacyRequired,
            onNotifications = { on ->
                if (on) {
                    enableNotifications()
                } else {
                    progress.notificationsEnabled = false
                    onNotificationsChanged()
                }
            },
            onGuide = { progress.showGuide = it },
            onDark = { progress.darkTheme = it },
            onPrivacyOptions = actions.openPrivacyOptions,
            onDismiss = { showSettings = false },
        )
    }

    if (showInvite) {
        NotificationInviteDialog(
            onYes = {
                showInvite = false
                enableNotifications()
            },
            onNotNow = { showInvite = false },
        )
    }
}
