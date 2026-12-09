package com.games.jigsawmasterpieces.core

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Os 5 níveis que o jogador escolhe depois de escolher a obra. */
enum class PieceCountLevel(val nominal: Int) {
    EASY(100),
    MEDIUM(200),
    HARD(300),
    EXPERT(400),
    MASTER(500);

    val next: PieceCountLevel? get() = entries.getOrNull(ordinal + 1)

    companion object {
        fun fromNominal(nominal: Int): PieceCountLevel? = entries.firstOrNull { it.nominal == nominal }
    }
}

data class GridSize(val cols: Int, val rows: Int) {
    init {
        require(cols >= 2 && rows >= 2) { "Grade mínima 2x2" }
    }

    val count: Int get() = cols * rows

    fun col(index: Int): Int = index % cols
    fun row(index: Int): Int = index / cols
    fun index(col: Int, row: Int): Int = row * cols + col

    fun isEdge(index: Int): Boolean {
        val c = col(index)
        val r = row(index)
        return c == 0 || r == 0 || c == cols - 1 || r == rows - 1
    }
}

/**
 * Escolhe colunas x linhas para um número nominal de peças numa imagem de proporção [aspect]
 * (largura / altura), equilibrando o erro na contagem e o quanto as peças fogem do quadrado.
 */
object GridPlanner {
    private const val COUNT_WEIGHT = 1.0
    private const val SHAPE_WEIGHT = 0.5

    fun plan(nominal: Int, aspect: Float): GridSize {
        require(nominal >= 4) { "nominal muito pequeno" }
        require(aspect > 0f) { "aspect inválido" }
        val idealRows = sqrt(nominal / aspect.toDouble())
        var best: GridSize? = null
        var bestCost = Double.MAX_VALUE
        val minRows = maxOf(2, (idealRows * 0.5).toInt())
        val maxRows = (idealRows * 1.5).roundToInt() + 1
        for (rows in minRows..maxRows) {
            val baseCols = (nominal.toDouble() / rows).roundToInt()
            for (cols in (baseCols - 1)..(baseCols + 1)) {
                if (cols < 2) continue
                val countError = abs(cols * rows - nominal).toDouble() / nominal
                val pieceAspect = aspect.toDouble() * rows / cols
                val cost = COUNT_WEIGHT * countError + SHAPE_WEIGHT * abs(ln(pieceAspect))
                if (cost < bestCost) {
                    bestCost = cost
                    best = GridSize(cols, rows)
                }
            }
        }
        return best!!
    }
}
