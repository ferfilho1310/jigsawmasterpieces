package com.games.jigsawmasterpieces.core

import kotlin.random.Random

/**
 * Obra do Dia. Datas entram como `epochDay` (dias desde 1970-01-01 no fuso local) e
 * dia da semana ISO (1 = segunda … 7 = domingo), para não depender de java.time (minSdk 24).
 */
object DailyPuzzle {
    const val REPEAT_WINDOW = 30
    private const val SALT = 0x5EED_0F_D41L

    data class Pick(val artworkId: String, val level: PieceCountLevel)

    fun pick(artworkIds: List<String>, epochDay: Long, isoDayOfWeek: Int): Pick? {
        if (artworkIds.isEmpty()) return null
        return Pick(artworkFor(artworkIds, epochDay), levelFor(isoDayOfWeek))
    }

    /** seg/ter 100, qua/qui 200, sex 300, sáb/dom 400. */
    fun levelFor(isoDayOfWeek: Int): PieceCountLevel = when (isoDayOfWeek) {
        1, 2 -> PieceCountLevel.EASY
        3, 4 -> PieceCountLevel.MEDIUM
        5 -> PieceCountLevel.HARD
        else -> PieceCountLevel.EXPERT
    }

    /**
     * Cada ciclo de n dias usa uma permutação das obras (nenhuma repete dentro do ciclo).
     * Na virada de ciclo, as primeiras obras do ciclo novo são trocadas para não repetir
     * as últimas do ciclo anterior. As trocas só usam posições do meio, que nunca entram
     * nessa comparação, então cada ciclo depende só do sorteio do anterior.
     */
    fun artworkFor(artworkIds: List<String>, epochDay: Long): String {
        val n = artworkIds.size
        val cycle = Math.floorDiv(epochDay, n.toLong())
        val index = Math.floorMod(epochDay, n.toLong()).toInt()
        return cyclePermutation(artworkIds, cycle)[index]
    }

    private fun window(n: Int): Int = minOf(REPEAT_WINDOW, n / 3)

    private fun rawPermutation(ids: List<String>, cycle: Long): List<String> =
        ids.shuffled(Random(SALT xor (cycle * 0x9E3779B97F4A7C15uL.toLong())))

    private fun cyclePermutation(ids: List<String>, cycle: Long): List<String> {
        val perm = rawPermutation(ids, cycle).toMutableList()
        val n = perm.size
        val w = window(n)
        if (w == 0) return perm
        val previousTail = rawPermutation(ids, cycle - 1).takeLast(w).toSet()
        var j = w
        for (i in 0 until w) {
            if (perm[i] !in previousTail) continue
            while (j < n - w && perm[j] in previousTail) j++
            if (j >= n - w) break
            val tmp = perm[i]
            perm[i] = perm[j]
            perm[j] = tmp
            j++
        }
        return perm
    }
}

/** Sequência de dias seguidos concluindo a Obra do Dia. */
data class Streak(val current: Int = 0, val lastEpochDay: Long = Long.MIN_VALUE) {

    /** Sequência que aparece hoje: zera se o jogador pulou um dia inteiro. */
    fun shown(today: Long): Int = if (lastEpochDay != Long.MIN_VALUE && today - lastEpochDay <= 1) current else 0

    fun completedToday(today: Long): Boolean = lastEpochDay == today

    fun onDailyCompleted(today: Long): Streak = when {
        lastEpochDay == today -> this
        lastEpochDay != Long.MIN_VALUE && lastEpochDay == today - 1 -> Streak(current + 1, today)
        else -> Streak(1, today)
    }

    companion object {
        /** Dicas guardadas por marco de sequência. */
        val MILESTONES = mapOf(3 to 2, 7 to 3, 14 to 5, 30 to 10)

        /** Recompensa se [after] acabou de atingir um marco (e não estava nele antes). */
        fun rewardFor(before: Streak, after: Streak): Int =
            if (after.current != before.current) MILESTONES[after.current] ?: 0 else 0
    }
}
