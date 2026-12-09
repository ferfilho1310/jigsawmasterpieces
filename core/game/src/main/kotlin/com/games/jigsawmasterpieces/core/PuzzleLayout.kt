package com.games.jigsawmasterpieces.core

import kotlin.random.Random

/**
 * Um lado de peça.
 * [type]: 0 = reto (borda da imagem), +1 = encaixe para fora (macho), -1 = para dentro (fêmea).
 * [jitter]: deslocamento do encaixe ao longo do lado, no sentido em que o contorno percorre esse lado.
 */
data class Side(val type: Int, val jitter: Float) {
    companion object {
        val FLAT = Side(0, 0f)
    }
}

data class PieceSides(val top: Side, val right: Side, val bottom: Side, val left: Side)

/**
 * Sorteia, de forma determinística pela [seed], os encaixes de todas as arestas internas.
 * Peças vizinhas sempre recebem lados complementares (o macho de uma é a fêmea da outra).
 */
class PuzzleLayout(val grid: GridSize, val seed: Long) {

    /** Arestas entre a linha r e r+1, na coluna c: [r][c]. Valor = tipo do lado de BAIXO da peça de cima. */
    private val horizontalTypes: Array<IntArray>
    private val horizontalJitter: Array<FloatArray>

    /** Arestas entre a coluna c e c+1, na linha r: [c][r]. Valor = tipo do lado DIREITO da peça da esquerda. */
    private val verticalTypes: Array<IntArray>
    private val verticalJitter: Array<FloatArray>

    init {
        val random = Random(seed)
        horizontalTypes = Array(grid.rows - 1) { IntArray(grid.cols) { if (random.nextBoolean()) 1 else -1 } }
        horizontalJitter = Array(grid.rows - 1) { FloatArray(grid.cols) { random.nextJitter() } }
        verticalTypes = Array(grid.cols - 1) { IntArray(grid.rows) { if (random.nextBoolean()) 1 else -1 } }
        verticalJitter = Array(grid.cols - 1) { FloatArray(grid.rows) { random.nextJitter() } }
    }

    fun sidesOf(index: Int): PieceSides {
        val c = grid.col(index)
        val r = grid.row(index)
        // O contorno é percorrido no sentido horário: topo (esq→dir), direita (cima→baixo),
        // baixo (dir→esq), esquerda (baixo→cima). Arestas horizontais têm sentido canônico esq→dir,
        // verticais cima→baixo; quem percorre ao contrário inverte o jitter.
        val top = if (r == 0) Side.FLAT else Side(-horizontalTypes[r - 1][c], horizontalJitter[r - 1][c])
        val bottom = if (r == grid.rows - 1) Side.FLAT else Side(horizontalTypes[r][c], -horizontalJitter[r][c])
        val right = if (c == grid.cols - 1) Side.FLAT else Side(verticalTypes[c][r], verticalJitter[c][r])
        val left = if (c == 0) Side.FLAT else Side(-verticalTypes[c - 1][r], -verticalJitter[c - 1][r])
        return PieceSides(top, right, bottom, left)
    }

    private fun Random.nextJitter(): Float = (nextFloat() * 2f - 1f) * MAX_JITTER

    companion object {
        const val MAX_JITTER = 0.06f
    }
}
