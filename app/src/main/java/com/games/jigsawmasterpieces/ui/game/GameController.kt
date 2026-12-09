package com.games.jigsawmasterpieces.ui.game

import com.games.jigsawmasterpieces.core.Detail
import com.games.jigsawmasterpieces.core.DetailChallengeState
import com.games.jigsawmasterpieces.core.Frame
import com.games.jigsawmasterpieces.core.GridPlanner
import com.games.jigsawmasterpieces.core.HintSource
import com.games.jigsawmasterpieces.core.HintWallet
import com.games.jigsawmasterpieces.core.MuseumRules
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.core.PlacedCodec
import com.games.jigsawmasterpieces.core.PuzzleLayout
import com.games.jigsawmasterpieces.core.PuzzleState
import com.games.jigsawmasterpieces.core.Streak
import com.games.jigsawmasterpieces.core.TrayFilter
import com.games.jigsawmasterpieces.data.ArtImages
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.data.PuzzleSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class GamePhase { PLAYING, DETAIL, SUMMARY }

/** O que mostrar na vitória além da obra. */
data class VictoryInfo(
    val newFrame: Frame? = null,
    /** Coleção cuja sala acabou de ficar completa. */
    val roomCompleted: String? = null,
    /** Obra premium liberada por completar a sala. */
    val unlockedArtworkId: String? = null,
    /** Sequência da Obra do Dia depois desta vitória (null se não for Obra do Dia). */
    val streak: Int? = null,
    /** Dicas guardadas ganhas nesta vitória (sala, sequência, detalhe). */
    val hintsEarned: Int = 0,
)

data class GameUiState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val board: BoardAssets? = null,
    val puzzle: PuzzleState? = null,
    val filter: TrayFilter = TrayFilter.ALL,
    val hints: HintWallet = HintWallet(),
    val hintBank: Int = 0,
    val showGuide: Boolean = true,
    /** Última peça encaixada e um contador que muda a cada encaixe, para animar o destaque. */
    val lastPlaced: Int? = null,
    val placeTick: Int = 0,
    val phase: GamePhase = GamePhase.PLAYING,
    /** Detalhe da obra em coordenadas normalizadas do tabuleiro (null = obra sem desafio). */
    val detail: Detail? = null,
    val detailState: DetailChallengeState = DetailChallengeState(),
    val victory: VictoryInfo = VictoryInfo(),
) {
    val completed: Boolean get() = puzzle?.isComplete == true
    val hintsAvailable: Int get() = hints.remaining + hintBank
}

sealed interface HintResult {
    data class Placed(val index: Int) : HintResult
    data object NeedsAd : HintResult
    data object None : HintResult
}

/**
 * Lógica da partida para a tela: carrega e recorta as peças, aplica encaixes e dicas, salva o progresso
 * e, na vitória, cuida de moldura, sala do museu, sequência da Obra do Dia e desafio do detalhe.
 * As regras em si ficam no :core:game; aqui só há a cola com Android.
 */
class GameController(
    private val scope: CoroutineScope,
    private val images: ArtImages,
    private val progress: Progress,
    val artwork: Artwork,
    val slot: PuzzleSlot,
    /** Salas do museu: ids das obras por coleção. */
    private val museum: List<Pair<String, List<String>>>,
    /** Obra premium de cada coleção. */
    private val premiumOf: (collectionId: String) -> String?,
) {
    val level: PieceCountLevel get() = slot.level
    val isDaily: Boolean get() = slot is PuzzleSlot.Daily

    private val _ui = MutableStateFlow(GameUiState(showGuide = progress.showGuide, hintBank = progress.hintBank))
    val ui: StateFlow<GameUiState> = _ui.asStateFlow()

    init {
        scope.launch { load() }
    }

    private suspend fun load() {
        val aspect = images.boardAspect(artwork)
        val source = images.board(artwork, boardMaxSide(level))
        if (aspect == null || source == null) {
            _ui.update { it.copy(loading = false, failed = true) }
            return
        }
        val grid = GridPlanner.plan(level.nominal, aspect)
        val seed = PuzzleState.seedFor(artwork.id, level)
        val board = withContext(Dispatchers.Default) { PieceRenderer.render(source, grid, PuzzleLayout(grid, seed)) }
        val saved = PlacedCodec.decode(progress.savedPlaced(slot), grid.count)
        val detail = images.boardDetail(artwork)
        _ui.update {
            it.copy(loading = false, board = board, puzzle = PuzzleState.create(grid, seed, saved), detail = detail)
        }
    }

    /** Solta a peça com o centro em ([centerX],[centerY]) normalizado. Devolve true se encaixou. */
    fun drop(index: Int, centerX: Float, centerY: Float): Boolean {
        val puzzle = _ui.value.puzzle ?: return false
        val next = puzzle.tryPlace(index, centerX, centerY) ?: return false
        commit(next, index)
        return true
    }

    fun hint(): HintResult {
        val state = _ui.value
        val puzzle = state.puzzle ?: return HintResult.None
        if (puzzle.isComplete) return HintResult.None
        val index = puzzle.hintPiece(state.filter) ?: return HintResult.None
        when (HintSource.choose(state.hints.remaining, progress.hintBank)) {
            HintSource.FREE -> _ui.update { it.copy(hints = it.hints.use()) }
            HintSource.BANK -> if (progress.useBankHint()) {
                _ui.update { it.copy(hintBank = progress.hintBank) }
            } else {
                return HintResult.NeedsAd
            }
            HintSource.AD -> return HintResult.NeedsAd
        }
        commit(puzzle.place(index), index)
        return HintResult.Placed(index)
    }

    fun grantRewardHints() {
        _ui.update { it.copy(hints = it.hints.rewarded()) }
    }

    fun setFilter(filter: TrayFilter) {
        _ui.update { it.copy(filter = filter) }
    }

    fun toggleGuide() {
        val show = !_ui.value.showGuide
        progress.showGuide = show
        _ui.update { it.copy(showGuide = show) }
    }

    /** Toque no desafio do detalhe, em coordenadas normalizadas do tabuleiro. */
    fun tapDetail(x: Float, y: Float) {
        val state = _ui.value
        val detail = state.detail ?: return
        val board = state.board ?: return
        if (state.detailState.finished) return
        val hit = detail.isHit(x, y, board.width.toFloat(), board.height.toFloat())
        val next = state.detailState.tap(hit, x, y)
        var reward = 0
        if (next.solved && !progress.isDetailSolved(artwork.id)) {
            progress.markDetailSolved(artwork.id)
            progress.addHints(DetailChallengeState.REWARD_HINTS)
            reward = DetailChallengeState.REWARD_HINTS
        }
        _ui.update {
            it.copy(
                detailState = next,
                hintBank = progress.hintBank,
                victory = it.victory.copy(hintsEarned = it.victory.hintsEarned + reward),
            )
        }
    }

    fun skipDetail() {
        _ui.update { it.copy(detailState = it.detailState.skip()) }
    }

    fun finishDetail() {
        _ui.update { it.copy(phase = GamePhase.SUMMARY) }
    }

    private fun commit(next: PuzzleState, placed: Int) {
        _ui.update { it.copy(puzzle = next, lastPlaced = placed, placeTick = it.placeTick + 1) }
        if (next.isComplete) {
            onVictory()
        } else {
            progress.savePlaced(
                slot,
                PlacedCodec.encode(next.placed, next.total),
                (next.progress * 100).toInt(),
                next.total - next.placedCount,
            )
        }
    }

    private fun onVictory() {
        val before = progress.completedLevels(artwork.id)
        val newFrame = Frame.upgrade(before, level)
        val room = MuseumRules.roomCompletedBy(artwork.id, museum) { id ->
            if (id == artwork.id) before else progress.completedLevels(id)
        }
        progress.markCompleted(artwork.id, level)
        progress.clearSave(slot)
        progress.incrementWins()

        var hints = 0
        var unlocked: String? = null
        if (room != null) {
            unlocked = premiumOf(room)?.takeIf { !progress.isUnlocked(it) }
            unlocked?.let { progress.unlock(it) }
            progress.addHints(MuseumRules.ROOM_REWARD_HINTS)
            hints += MuseumRules.ROOM_REWARD_HINTS
        }
        var streakNow: Int? = null
        if (slot is PuzzleSlot.Daily) {
            val old = progress.streak
            val updated = old.onDailyCompleted(slot.epochDay)
            progress.streak = updated
            val reward = Streak.rewardFor(old, updated)
            progress.addHints(reward)
            hints += reward
            streakNow = updated.current
        }

        _ui.update {
            it.copy(
                phase = if (it.detail != null) GamePhase.DETAIL else GamePhase.SUMMARY,
                hintBank = progress.hintBank,
                victory = VictoryInfo(newFrame, room, unlocked, streakNow, hints),
            )
        }
    }

    companion object {
        /** Tabuleiros maiores para muitas peças, para não ficarem borradas no zoom. */
        fun boardMaxSide(level: PieceCountLevel): Int = if (level.nominal <= 200) 1600 else 1920
    }
}
