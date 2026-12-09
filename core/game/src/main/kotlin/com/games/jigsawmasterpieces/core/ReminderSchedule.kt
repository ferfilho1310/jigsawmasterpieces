package com.games.jigsawmasterpieces.core

/**
 * Agenda dos avisos de retorno.
 * - 1º aviso: 12 h depois do último uso;
 * - depois, +1 dia, +3 dias e +7 dias depois do aviso anterior; então para de vez;
 * - só entre 9h e 21h no horário local; fora disso, espera até as 9h.
 * Abrir o jogo zera tudo (o app passa [sentSinceLastOpen] = 0 de novo).
 */
object ReminderSchedule {
    const val HOUR = 3_600_000L
    const val DAY = 24 * HOUR
    val DELAYS = listOf(12 * HOUR, DAY, 3 * DAY, 7 * DAY)
    const val WINDOW_START_HOUR = 9
    const val WINDOW_END_HOUR = 21

    /**
     * Quando disparar o próximo aviso, em milissegundos UTC, ou null se já mandou todos.
     * @param anchorMs último uso (se nenhum aviso foi mandado) ou horário do último aviso.
     * @param utcOffsetMs deslocamento do fuso local naquele momento (TimeZone.getOffset).
     */
    fun nextFireAt(anchorMs: Long, sentSinceLastOpen: Int, utcOffsetMs: Long): Long? {
        val delay = DELAYS.getOrNull(sentSinceLastOpen) ?: return null
        return intoWindow(anchorMs + delay, utcOffsetMs)
    }

    /** Empurra [utcMs] para dentro da janela 9h–21h local. */
    fun intoWindow(utcMs: Long, utcOffsetMs: Long): Long {
        val local = utcMs + utcOffsetMs
        val dayStart = Math.floorDiv(local, DAY) * DAY
        val hour = (local - dayStart) / HOUR
        val adjustedLocal = when {
            hour < WINDOW_START_HOUR -> dayStart + WINDOW_START_HOUR * HOUR
            hour >= WINDOW_END_HOUR -> dayStart + DAY + WINDOW_START_HOUR * HOUR
            else -> local
        }
        return adjustedLocal - utcOffsetMs
    }
}

/** Uma partida em andamento, para o aviso "você parou em X%". */
data class UnfinishedGame(val artworkId: String, val percent: Int, val piecesLeft: Int)

/** O que o aviso diz, na ordem de prioridade da spec. */
sealed interface ReminderMessage {
    data class Unfinished(val artworkId: String, val percent: Int, val piecesLeft: Int) : ReminderMessage
    data class Daily(val artworkId: String) : ReminderMessage
    data class RoomAlmostDone(val collectionId: String, val missing: Int) : ReminderMessage
    data class KeepStreak(val days: Int) : ReminderMessage
    data object Generic : ReminderMessage

    companion object {
        fun choose(
            unfinished: UnfinishedGame?,
            dailyArtworkId: String?,
            dailyDoneToday: Boolean,
            rooms: List<RoomProgress>,
            streakShown: Int,
        ): ReminderMessage {
            if (unfinished != null && unfinished.percent > 20) {
                return Unfinished(unfinished.artworkId, unfinished.percent, unfinished.piecesLeft)
            }
            if (dailyArtworkId != null && !dailyDoneToday) return Daily(dailyArtworkId)
            rooms.filter { !it.isComplete && it.missing in 1..2 }
                .minByOrNull { it.missing }
                ?.let { return RoomAlmostDone(it.collectionId, it.missing) }
            if (streakShown > 0) return KeepStreak(streakShown)
            return Generic
        }
    }
}

/** De onde sai a próxima dica: grátis da partida, banco global ou anúncio recompensado. */
enum class HintSource {
    FREE, BANK, AD;

    companion object {
        fun choose(freeLeft: Int, bank: Int): HintSource = when {
            freeLeft > 0 -> FREE
            bank > 0 -> BANK
            else -> AD
        }
    }
}

/** Quando oferecer o convite de notificações: depois da 1ª vitória e, se recusado, uma vez depois da 5ª. */
object NotificationPrompt {
    fun shouldAsk(totalWins: Int, timesAsked: Int, accepted: Boolean): Boolean = when {
        accepted -> false
        timesAsked == 0 -> totalWins >= 1
        timesAsked == 1 -> totalWins >= 5
        else -> false
    }
}
