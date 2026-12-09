package com.games.jigsawmasterpieces.core

import kotlin.math.abs
import kotlin.random.Random

enum class TrayFilter { ALL, EDGES, MIDDLE }

/**
 * Estado imutável de uma partida: quais peças já estão no lugar e a ordem (embaralhada) da bandeja.
 * Coordenadas normalizadas: (0,0) é o canto superior esquerdo do tabuleiro e (1,1) o inferior direito.
 */
class PuzzleState private constructor(
    val grid: GridSize,
    val seed: Long,
    val placed: Set<Int>,
    private val order: List<Int>,
) {
    val total: Int get() = grid.count
    val placedCount: Int get() = placed.size
    val isComplete: Boolean get() = placed.size == grid.count
    val progress: Float get() = placed.size.toFloat() / grid.count

    fun isPlaced(index: Int): Boolean = index in placed

    fun tray(filter: TrayFilter = TrayFilter.ALL): List<Int> = order.filter { index ->
        index !in placed && when (filter) {
            TrayFilter.ALL -> true
            TrayFilter.EDGES -> grid.isEdge(index)
            TrayFilter.MIDDLE -> !grid.isEdge(index)
        }
    }

    /** Centro correto da peça, normalizado. */
    fun targetCenter(index: Int): Pair<Float, Float> =
        ((grid.col(index) + 0.5f) / grid.cols) to ((grid.row(index) + 0.5f) / grid.rows)

    /** A peça encaixa se o centro dela for solto perto o bastante do lugar certo. */
    fun isNearTarget(index: Int, centerX: Float, centerY: Float): Boolean {
        val (tx, ty) = targetCenter(index)
        return abs(centerX - tx) <= SNAP_TOLERANCE / grid.cols &&
            abs(centerY - ty) <= SNAP_TOLERANCE / grid.rows
    }

    /** Devolve o novo estado se encaixou, ou null se a peça deve voltar para a bandeja. */
    fun tryPlace(index: Int, centerX: Float, centerY: Float): PuzzleState? {
        if (index !in 0 until grid.count || index in placed) return null
        return if (isNearTarget(index, centerX, centerY)) place(index) else null
    }

    fun place(index: Int): PuzzleState {
        require(index in 0 until grid.count) { "peça inválida: $index" }
        if (index in placed) return this
        return PuzzleState(grid, seed, placed + index, order)
    }

    /** Peça que a dica vai encaixar: a primeira visível na bandeja com o filtro atual. */
    fun hintPiece(filter: TrayFilter): Int? = tray(filter).firstOrNull() ?: tray(TrayFilter.ALL).firstOrNull()

    companion object {
        const val SNAP_TOLERANCE = 0.45f

        fun create(grid: GridSize, seed: Long, placed: Set<Int> = emptySet()): PuzzleState {
            val valid = placed.filterTo(HashSet()) { it in 0 until grid.count }
            val order = (0 until grid.count).shuffled(Random(seed))
            return PuzzleState(grid, seed, valid, order)
        }

        /** Semente estável por obra e nível (String.hashCode é definido pela especificação do Java). */
        fun seedFor(artworkId: String, level: PieceCountLevel): Long =
            artworkId.hashCode().toLong() * 31L + level.nominal
    }
}

/** Salva as peças encaixadas como um bitset em hexadecimal (500 peças → 125 caracteres). */
object PlacedCodec {
    private const val HEX = "0123456789abcdef"

    fun encode(placed: Set<Int>, count: Int): String {
        val chars = CharArray((count + 3) / 4)
        for (i in chars.indices) {
            var nibble = 0
            for (b in 0 until 4) {
                val index = i * 4 + b
                if (index < count && index in placed) nibble = nibble or (1 shl b)
            }
            chars[i] = HEX[nibble]
        }
        return String(chars)
    }

    /** Devolve conjunto vazio se o texto não bater com a contagem (por exemplo, grade mudou). */
    fun decode(text: String?, count: Int): Set<Int> {
        if (text.isNullOrEmpty() || text.length != (count + 3) / 4) return emptySet()
        val result = HashSet<Int>()
        for ((i, ch) in text.withIndex()) {
            val nibble = HEX.indexOf(ch)
            if (nibble < 0) return emptySet()
            for (b in 0 until 4) {
                val index = i * 4 + b
                if (nibble and (1 shl b) != 0) {
                    if (index >= count) return emptySet()
                    result += index
                }
            }
        }
        return result
    }
}
