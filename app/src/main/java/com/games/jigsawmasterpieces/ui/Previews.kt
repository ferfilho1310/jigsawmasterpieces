package com.games.jigsawmasterpieces.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import com.games.jigsawmasterpieces.ads.BannerSlot
import com.games.jigsawmasterpieces.core.Detail
import com.games.jigsawmasterpieces.core.DetailChallengeState
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.Streak
import com.games.jigsawmasterpieces.data.ArtDetail
import com.games.jigsawmasterpieces.ui.game.DetailChallengeOverlay
import com.games.jigsawmasterpieces.ui.game.VictoryInfo
import com.games.jigsawmasterpieces.ui.gallery.DailyInfo
import com.games.jigsawmasterpieces.ui.gallery.HomeTab
import com.games.jigsawmasterpieces.ui.museum.ArtworkViewer
import com.games.jigsawmasterpieces.ui.settings.NotificationInviteDialog
import com.games.jigsawmasterpieces.ui.settings.SettingsDialog
import com.games.jigsawmasterpieces.core.GridSize
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.core.PuzzleLayout
import com.games.jigsawmasterpieces.core.PuzzleState
import com.games.jigsawmasterpieces.data.ArtCollection
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.FakeProgress
import com.games.jigsawmasterpieces.data.Localized
import com.games.jigsawmasterpieces.ui.game.GameScreen
import com.games.jigsawmasterpieces.ui.game.GameUiState
import com.games.jigsawmasterpieces.ui.game.PieceRenderer
import com.games.jigsawmasterpieces.ui.game.VictoryOverlay
import com.games.jigsawmasterpieces.ui.gallery.GalleryScreen
import com.games.jigsawmasterpieces.ui.levels.LevelSelectScreen
import com.games.jigsawmasterpieces.ui.theme.JigsawMasterpiecesTheme
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Dados falsos para os Previews (sem precisar das imagens reais em assets/)
// ---------------------------------------------------------------------------

private fun fakePainting(width: Int, height: Int, seed: Int): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val palettes = listOf(
        intArrayOf(0xFF0B1E4A.toInt(), 0xFF2F5DA8.toInt(), 0xFFF2C94C.toInt()),
        intArrayOf(0xFF3B2414.toInt(), 0xFFB5652B.toInt(), 0xFFF4D7A1.toInt()),
        intArrayOf(0xFF0E3B43.toInt(), 0xFF4FA3A5.toInt(), 0xFFF6F1E3.toInt()),
        intArrayOf(0xFF2A1B3D.toInt(), 0xFFA9446B.toInt(), 0xFFF7B267.toInt()),
    )
    val p = palettes[seed % palettes.size]
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), p[0], p[1], Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    val random = Random(seed)
    repeat(14) {
        val x = random.nextFloat() * width
        val y = random.nextFloat() * height
        val r = (0.05f + random.nextFloat() * 0.18f) * width
        paint.shader = RadialGradient(x, y, r, p[2], 0x00000000, Shader.TileMode.CLAMP)
        canvas.drawCircle(x, y, r, paint)
    }
    return bmp
}

private object PreviewImages : ArtImages {
    override suspend fun boardAspect(artwork: Artwork): Float = 4f / 3f
    override suspend fun thumbnail(artwork: Artwork, maxSidePx: Int): ImageBitmap =
        fakePainting(320, 240, artwork.id.length).asImageBitmap()
    override suspend fun board(artwork: Artwork, maxSide: Int): Bitmap = fakePainting(800, 600, artwork.id.length)
    override suspend fun boardDetail(artwork: Artwork): Detail? = artwork.detail?.detail
}

private fun art(id: String, collection: String, title: String, artist: String, premium: Boolean = false) = Artwork(
    id = id,
    collectionId = collection,
    file = "puzzles/$id.jpg",
    artist = artist,
    year = "1889",
    title = Localized(title, title),
    fact = Localized(
        "Van Gogh pintou a vista da janela do quarto no asilo de Saint-Rémy-de-Provence.",
        "Van Gogh painted the view from his room at the Saint-Rémy-de-Provence asylum.",
    ),
    premium = premium,
)

private val previewCatalog = Catalog(
    collections = listOf(
        ArtCollection("masterpieces", Localized("Obras-primas", "Masterpieces")),
        ArtCollection("japan", Localized("Arte japonesa", "Japanese Art")),
    ),
    artworks = listOf(
        art("starry_night", "masterpieces", "A Noite Estrelada", "Vincent van Gogh"),
        art("mona_lisa", "masterpieces", "Mona Lisa", "Leonardo da Vinci"),
        art("girl_pearl", "masterpieces", "Moça com Brinco de Pérola", "Johannes Vermeer"),
        art("arnolfini", "masterpieces", "O Casal Arnolfini", "Jan van Eyck", premium = true),
        art("great_wave", "japan", "A Grande Onda", "Katsushika Hokusai").copy(
            detail = ArtDetail(
                Detail(0.62f, 0.62f, 0.06f),
                Localized("Onde está o Monte Fuji?", "Where is Mount Fuji?"),
                Localized("Pequenino ao fundo, entre as ondas.", "Tiny in the background, between the waves."),
            ),
        ),
        art("red_fuji", "japan", "Fuji Vermelho", "Katsushika Hokusai"),
    ),
)

private val previewProgress = FakeProgress(
    done = mapOf(
        "starry_night" to setOf(PieceCountLevel.EASY, PieceCountLevel.MEDIUM, PieceCountLevel.HARD),
        "mona_lisa" to setOf(PieceCountLevel.EASY),
        "girl_pearl" to setOf(PieceCountLevel.MASTER),
        "great_wave" to setOf(PieceCountLevel.EXPERT),
        "red_fuji" to setOf(PieceCountLevel.MEDIUM),
    ),
    percents = mapOf(("starry_night" to PieceCountLevel.EXPERT) to 42),
    streak = Streak(4, Long.MAX_VALUE / 2),
    hintBank = 6,
    details = setOf("great_wave"),
)

private val previewDaily = DailyInfo(
    artwork = previewCatalog.artworks[4],
    level = PieceCountLevel.MEDIUM,
    percent = 0,
    doneToday = false,
    streak = 4,
)

@Composable
private fun previewGameState(placedFraction: Float): GameUiState = remember(placedFraction) {
    val grid = GridSize(8, 6)
    val board = PieceRenderer.render(fakePainting(800, 600, 3), grid, PuzzleLayout(grid, 11L))
    val count = (grid.count * placedFraction).toInt()
    val placed = PuzzleState.create(grid, 11L).tray().take(count).toSet()
    GameUiState(loading = false, board = board, puzzle = PuzzleState.create(grid, 11L, placed), lastPlaced = placed.firstOrNull())
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview(name = "Início · Obras", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GalleryPreview() = JigsawMasterpiecesTheme {
    GalleryScreen(
        catalog = previewCatalog,
        loading = false,
        images = PreviewImages,
        progress = previewProgress,
        progressVersion = 0,
        tab = HomeTab.ARTWORKS,
        daily = previewDaily,
        onTab = {},
        onOpen = {},
        onUnlock = {},
        onPlayDaily = {},
        onOpenFramed = {},
        onSettings = {},
        banner = { BannerSlot(adsReady = true) },
    )
}

@Preview(name = "Início · Meu Museu", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MuseumPreview() = JigsawMasterpiecesTheme {
    GalleryScreen(
        catalog = previewCatalog,
        loading = false,
        images = PreviewImages,
        progress = previewProgress,
        progressVersion = 0,
        tab = HomeTab.MUSEUM,
        daily = previewDaily,
        onTab = {},
        onOpen = {},
        onUnlock = {},
        onPlayDaily = {},
        onOpenFramed = {},
        onSettings = {},
        banner = { BannerSlot(adsReady = true) },
    )
}

@Preview(name = "Início · tema escuro", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GalleryDarkPreview() = JigsawMasterpiecesTheme(dark = true) {
    GalleryScreen(
        catalog = previewCatalog,
        loading = false,
        images = PreviewImages,
        progress = previewProgress,
        progressVersion = 0,
        tab = HomeTab.ARTWORKS,
        daily = previewDaily,
        onTab = {},
        onOpen = {},
        onUnlock = {},
        onPlayDaily = {},
        onOpenFramed = {},
        onSettings = {},
        banner = { BannerSlot(adsReady = true) },
    )
}

@Preview(name = "Meu Museu (pt-BR)", locale = "pt-rBR", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MuseumPtPreview() = MuseumPreview()

@Preview(name = "Galeria vazia (sem imagens)", showBackground = true, widthDp = 400, heightDp = 500)
@Composable
private fun GalleryEmptyPreview() = JigsawMasterpiecesTheme {
    GalleryScreen(
        catalog = Catalog.EMPTY,
        loading = false,
        images = PreviewImages,
        progress = previewProgress,
        progressVersion = 0,
        tab = HomeTab.ARTWORKS,
        daily = null,
        onTab = {},
        onOpen = {},
        onUnlock = {},
        onPlayDaily = {},
        onOpenFramed = {},
        onSettings = {},
        banner = {},
    )
}

@Preview(name = "Quadro do museu", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun ArtworkViewerPreview() = JigsawMasterpiecesTheme {
    ArtworkViewer(
        artwork = previewCatalog.artworks.first(),
        images = PreviewImages,
        frame = Frame.SILVER,
        onBack = {},
        onPlayMore = {},
    )
}

@Preview(name = "Configurações", showBackground = true, widthDp = 400, heightDp = 600)
@Composable
private fun SettingsPreview() = JigsawMasterpiecesTheme {
    SettingsDialog(
        notificationsOn = true,
        guideOn = true,
        darkOn = false,
        hintBank = 6,
        privacyRequired = true,
        onNotifications = {},
        onGuide = {},
        onDark = {},
        onPrivacyOptions = {},
        onDismiss = {},
    )
}

@Preview(name = "Convite de notificações (pt-BR)", locale = "pt-rBR", showBackground = true, widthDp = 400, heightDp = 500)
@Composable
private fun NotificationInvitePreview() = JigsawMasterpiecesTheme {
    NotificationInviteDialog(onYes = {}, onNotNow = {})
}

@Preview(name = "Encontre o detalhe", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun DetailChallengePreview() = JigsawMasterpiecesTheme {
    DetailChallengeOverlay(
        image = remember { fakePainting(800, 600, 3).asImageBitmap() },
        question = "Onde está o Monte Fuji?",
        answer = "Pequenino ao fundo, entre as ondas.",
        detail = Detail(0.62f, 0.62f, 0.06f),
        state = DetailChallengeState(attemptsLeft = 2, lastMiss = 0.3f to 0.4f),
        onTap = { _, _ -> },
        onSkip = {},
        onContinue = {},
    )
}

@Preview(name = "Detalhe encontrado (pt-BR)", locale = "pt-rBR", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun DetailSolvedPreview() = JigsawMasterpiecesTheme {
    DetailChallengeOverlay(
        image = remember { fakePainting(800, 600, 3).asImageBitmap() },
        question = "Onde está o Monte Fuji?",
        answer = "Pequenino ao fundo, entre as ondas.",
        detail = Detail(0.62f, 0.62f, 0.06f),
        state = DetailChallengeState(solved = true),
        onTap = { _, _ -> },
        onSkip = {},
        onContinue = {},
    )
}

@Preview(name = "Escolha de peças", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LevelSelectPreview() = JigsawMasterpiecesTheme {
    LevelSelectScreen(
        artwork = previewCatalog.artworks.first(),
        images = PreviewImages,
        progress = previewProgress,
        progressVersion = 0,
        onBack = {},
        onPlay = {},
        onRestart = {},
        banner = { BannerSlot(adsReady = true) },
    )
}

@Preview(name = "Escolha de peças (pt-BR)", locale = "pt-rBR", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LevelSelectPtPreview() = LevelSelectPreview()

@Preview(name = "Jogo em andamento", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GamePreview() = JigsawMasterpiecesTheme {
    GameScreen(
        artwork = previewCatalog.artworks.first(),
        level = PieceCountLevel.EASY,
        ui = previewGameState(0.45f),
        onBack = {},
        onDrop = { _, _, _ -> false },
        onHint = {},
        onFilter = {},
        onToggleGuide = {},
        onNextLevel = {},
        onGallery = {},
    )
}

@Preview(name = "Jogo deitado (obra horizontal, com contornos)", showBackground = true, widthDp = 860, heightDp = 400)
@Composable
private fun GameLandscapePreview() = JigsawMasterpiecesTheme {
    GameScreen(
        artwork = previewCatalog.artworks.first(),
        level = PieceCountLevel.EASY,
        ui = previewGameState(0.35f),
        onBack = {},
        onDrop = { _, _, _ -> false },
        onHint = {},
        onFilter = {},
        onToggleGuide = {},
        onNextLevel = {},
        onGallery = {},
    )
}

@Preview(name = "Jogo deitado sem contornos (Difícil)", showBackground = true, widthDp = 860, heightDp = 400)
@Composable
private fun GameLandscapeHardPreview() = JigsawMasterpiecesTheme {
    GameScreen(
        artwork = previewCatalog.artworks.first(),
        level = PieceCountLevel.HARD,
        ui = previewGameState(0.35f),
        onBack = {},
        onDrop = { _, _, _ -> false },
        onHint = {},
        onFilter = {},
        onToggleGuide = {},
        onNextLevel = {},
        onGallery = {},
    )
}

@Preview(name = "Vitória deitada", showBackground = true, widthDp = 860, heightDp = 400)
@Composable
private fun VictoryLandscapePreview() = VictoryPreview()

@Preview(name = "Encontre o detalhe deitado", showBackground = true, widthDp = 860, heightDp = 400)
@Composable
private fun DetailLandscapePreview() = DetailChallengePreview()

@Preview(name = "Jogo · tema escuro", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GameDarkPreview() = JigsawMasterpiecesTheme(dark = true) {
    GameScreen(
        artwork = previewCatalog.artworks.first(),
        level = PieceCountLevel.EASY,
        ui = previewGameState(0.45f),
        onBack = {},
        onDrop = { _, _, _ -> false },
        onHint = {},
        onFilter = {},
        onToggleGuide = {},
        onNextLevel = {},
        onGallery = {},
    )
}

@Preview(name = "Jogo (pt-BR)", locale = "pt-rBR", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GamePtPreview() = GamePreview()

@Preview(name = "Jogo carregando", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun GameLoadingPreview() = JigsawMasterpiecesTheme {
    GameScreen(
        artwork = previewCatalog.artworks.first(),
        level = PieceCountLevel.MASTER,
        ui = GameUiState(),
        onBack = {},
        onDrop = { _, _, _ -> false },
        onHint = {},
        onFilter = {},
        onToggleGuide = {},
        onNextLevel = null,
        onGallery = {},
    )
}

@Preview(name = "Vitória", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun VictoryPreview() = JigsawMasterpiecesTheme {
    VictoryOverlay(
        artwork = previewCatalog.artworks.first(),
        image = remember { fakePainting(800, 600, 3).asImageBitmap() },
        nextLevel = PieceCountLevel.MEDIUM,
        onNextLevel = {},
        onGallery = {},
        victory = VictoryInfo(
            newFrame = Frame.SILVER,
            roomCompleted = "japan",
            unlockedArtworkId = "kambara_snow",
            streak = 4,
            hintsEarned = 6,
        ),
        roomName = "Arte japonesa",
        unlockedTitle = "Noite de Neve em Kambara",
    )
}
