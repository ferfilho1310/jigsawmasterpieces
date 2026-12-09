package com.games.jigsawmasterpieces.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.core.Streak
import com.games.jigsawmasterpieces.core.UnfinishedGame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Onde o progresso de uma partida é salvo: um nível normal de uma obra, ou a Obra do Dia de uma data.
 */
sealed interface PuzzleSlot {
    val artworkId: String
    val level: PieceCountLevel
    val key: String

    data class Regular(override val artworkId: String, override val level: PieceCountLevel) : PuzzleSlot {
        override val key: String get() = "${artworkId}_${level.nominal}"
    }

    data class Daily(val epochDay: Long, override val artworkId: String, override val level: PieceCountLevel) : PuzzleSlot {
        override val key: String get() = "daily_$epochDay"
    }
}

/** Progresso do jogador, salvo em SharedPreferences. [version] muda a cada gravação para as telas se atualizarem. */
interface Progress {
    val version: StateFlow<Int>

    fun completedLevels(artworkId: String): Set<PieceCountLevel>
    fun markCompleted(artworkId: String, level: PieceCountLevel)

    fun savedPlaced(slot: PuzzleSlot): String?
    fun savePlaced(slot: PuzzleSlot, encoded: String, progressPercent: Int, piecesLeft: Int)
    fun progressPercent(slot: PuzzleSlot): Int
    fun clearSave(slot: PuzzleSlot)

    /** A última partida normal deixada pela metade (para o aviso "você parou em X%"). */
    val lastUnfinished: UnfinishedGame?

    fun isUnlocked(artworkId: String): Boolean
    fun unlock(artworkId: String)

    val totalWins: Int
    fun incrementWins()

    /** Dicas guardadas (banco global). */
    val hintBank: Int
    fun addHints(count: Int)
    fun useBankHint(): Boolean

    fun isDetailSolved(artworkId: String): Boolean
    fun markDetailSolved(artworkId: String)

    var streak: Streak

    var showGuide: Boolean

    /** Tema escuro (o padrão é o claro). */
    var darkTheme: Boolean

    // avisos de retorno
    var notificationsEnabled: Boolean
    var notificationPromptsShown: Int
    var notificationsAccepted: Boolean
    var lastOpenMs: Long
    var remindersSentSinceOpen: Int
    var lastReminderMs: Long
}

class ProgressStore(context: Context) : Progress {
    private val prefs: SharedPreferences = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
    private val _version = MutableStateFlow(0)
    override val version: StateFlow<Int> = _version.asStateFlow()

    private fun changed() {
        _version.value++
    }

    override fun completedLevels(artworkId: String): Set<PieceCountLevel> {
        val mask = prefs.getInt("done_$artworkId", 0)
        return PieceCountLevel.entries.filterTo(LinkedHashSet()) { mask and (1 shl it.ordinal) != 0 }
    }

    override fun markCompleted(artworkId: String, level: PieceCountLevel) {
        val mask = prefs.getInt("done_$artworkId", 0) or (1 shl level.ordinal)
        prefs.edit { putInt("done_$artworkId", mask) }
        changed()
    }

    override fun savedPlaced(slot: PuzzleSlot): String? = prefs.getString("save_${slot.key}", null)

    override fun savePlaced(slot: PuzzleSlot, encoded: String, progressPercent: Int, piecesLeft: Int) {
        prefs.edit {
            putString("save_${slot.key}", encoded)
            putInt("pct_${slot.key}", progressPercent)
            if (slot is PuzzleSlot.Regular) {
                putString("last_art", slot.artworkId)
                putInt("last_pct", progressPercent)
                putInt("last_left", piecesLeft)
            }
        }
        changed()
    }

    override fun progressPercent(slot: PuzzleSlot): Int = prefs.getInt("pct_${slot.key}", 0)

    override fun clearSave(slot: PuzzleSlot) {
        prefs.edit {
            remove("save_${slot.key}")
            remove("pct_${slot.key}")
            if (slot is PuzzleSlot.Regular && prefs.getString("last_art", null) == slot.artworkId) {
                remove("last_art")
                remove("last_pct")
                remove("last_left")
            }
        }
        changed()
    }

    override val lastUnfinished: UnfinishedGame?
        get() {
            val id = prefs.getString("last_art", null) ?: return null
            return UnfinishedGame(id, prefs.getInt("last_pct", 0), prefs.getInt("last_left", 0))
        }

    override fun isUnlocked(artworkId: String): Boolean = prefs.getBoolean("unlocked_$artworkId", false)

    override fun unlock(artworkId: String) {
        prefs.edit { putBoolean("unlocked_$artworkId", true) }
        changed()
    }

    override val totalWins: Int get() = prefs.getInt("total_wins", 0)

    override fun incrementWins() {
        prefs.edit { putInt("total_wins", totalWins + 1) }
        changed()
    }

    override val hintBank: Int get() = prefs.getInt("hint_bank", 0)

    override fun addHints(count: Int) {
        if (count <= 0) return
        prefs.edit { putInt("hint_bank", hintBank + count) }
        changed()
    }

    override fun useBankHint(): Boolean {
        val bank = hintBank
        if (bank <= 0) return false
        prefs.edit { putInt("hint_bank", bank - 1) }
        changed()
        return true
    }

    override fun isDetailSolved(artworkId: String): Boolean = prefs.getBoolean("detail_$artworkId", false)

    override fun markDetailSolved(artworkId: String) {
        prefs.edit { putBoolean("detail_$artworkId", true) }
        changed()
    }

    override var streak: Streak
        get() = Streak(prefs.getInt("streak_current", 0), prefs.getLong("streak_last", Long.MIN_VALUE))
        set(value) {
            prefs.edit {
                putInt("streak_current", value.current)
                putLong("streak_last", value.lastEpochDay)
            }
            changed()
        }

    override var showGuide: Boolean
        get() = prefs.getBoolean("show_guide", true)
        set(value) {
            prefs.edit { putBoolean("show_guide", value) }
            changed()
        }

    override var darkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", false)
        set(value) {
            prefs.edit { putBoolean("dark_theme", value) }
            changed()
        }

    override var notificationsEnabled: Boolean
        get() = prefs.getBoolean("notif_enabled", true)
        set(value) {
            prefs.edit { putBoolean("notif_enabled", value) }
            changed()
        }

    override var notificationPromptsShown: Int
        get() = prefs.getInt("notif_prompts", 0)
        set(value) {
            prefs.edit { putInt("notif_prompts", value) }
            changed()
        }

    override var notificationsAccepted: Boolean
        get() = prefs.getBoolean("notif_accepted", false)
        set(value) {
            prefs.edit { putBoolean("notif_accepted", value) }
            changed()
        }

    override var lastOpenMs: Long
        get() = prefs.getLong("last_open", 0L)
        set(value) = prefs.edit { putLong("last_open", value) }

    override var remindersSentSinceOpen: Int
        get() = prefs.getInt("reminders_sent", 0)
        set(value) = prefs.edit { putInt("reminders_sent", value) }

    override var lastReminderMs: Long
        get() = prefs.getLong("last_reminder", 0L)
        set(value) = prefs.edit { putLong("last_reminder", value) }
}

/** Progresso em memória para Previews. */
class FakeProgress(
    private val done: Map<String, Set<PieceCountLevel>> = emptyMap(),
    private val percents: Map<Pair<String, PieceCountLevel>, Int> = emptyMap(),
    private val unlocked: Set<String> = emptySet(),
    override var streak: Streak = Streak(),
    override val hintBank: Int = 0,
    private val details: Set<String> = emptySet(),
) : Progress {
    override val version: StateFlow<Int> = MutableStateFlow(0)
    override fun completedLevels(artworkId: String) = done[artworkId].orEmpty()
    override fun markCompleted(artworkId: String, level: PieceCountLevel) = Unit
    override fun savedPlaced(slot: PuzzleSlot): String? = null
    override fun savePlaced(slot: PuzzleSlot, encoded: String, progressPercent: Int, piecesLeft: Int) = Unit
    override fun progressPercent(slot: PuzzleSlot) = percents[slot.artworkId to slot.level] ?: 0
    override fun clearSave(slot: PuzzleSlot) = Unit
    override val lastUnfinished: UnfinishedGame? = null
    override fun isUnlocked(artworkId: String) = artworkId in unlocked
    override fun unlock(artworkId: String) = Unit
    override val totalWins: Int = 0
    override fun incrementWins() = Unit
    override fun addHints(count: Int) = Unit
    override fun useBankHint() = hintBank > 0
    override fun isDetailSolved(artworkId: String) = artworkId in details
    override fun markDetailSolved(artworkId: String) = Unit
    override var showGuide: Boolean = true
    override var darkTheme: Boolean = false
    override var notificationsEnabled: Boolean = true
    override var notificationPromptsShown: Int = 0
    override var notificationsAccepted: Boolean = false
    override var lastOpenMs: Long = 0L
    override var remindersSentSinceOpen: Int = 0
    override var lastReminderMs: Long = 0L
}
