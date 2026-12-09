package com.games.jigsawmasterpieces.data

import com.games.jigsawmasterpieces.core.DailyPuzzle
import com.games.jigsawmasterpieces.core.ReminderSchedule
import java.util.Calendar
import java.util.TimeZone

/** Data local como inteiros, para o :core:game (sem java.time por causa do minSdk 24). */
data class Today(val epochDay: Long, val isoDayOfWeek: Int) {
    companion object {
        fun now(nowMs: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Today {
            val local = nowMs + zone.getOffset(nowMs)
            val epochDay = Math.floorDiv(local, ReminderSchedule.DAY)
            val calendar = Calendar.getInstance(zone).apply { timeInMillis = nowMs }
            // Calendar: domingo = 1 … sábado = 7  →  ISO: segunda = 1 … domingo = 7
            val iso = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
            return Today(epochDay, iso)
        }
    }
}

/** A Obra do Dia de hoje, com o slot de progresso próprio. */
fun Catalog.dailyFor(today: Today): PuzzleSlot.Daily? {
    val pick = DailyPuzzle.pick(artworks.map { it.id }, today.epochDay, today.isoDayOfWeek) ?: return null
    return PuzzleSlot.Daily(today.epochDay, pick.artworkId, pick.level)
}
