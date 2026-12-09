package com.games.jigsawmasterpieces.core

/** Comandos de desenho independentes de plataforma; o app converte para android.graphics.Path. */
sealed interface PathOp {
    data class MoveTo(val x: Float, val y: Float) : PathOp
    data class LineTo(val x: Float, val y: Float) : PathOp
    data class CubicTo(
        val x1: Float, val y1: Float,
        val x2: Float, val y2: Float,
        val x: Float, val y: Float,
    ) : PathOp
    data object Close : PathOp
}

/**
 * Contorno de uma peça em coordenadas locais: o retângulo da célula vai de (0,0) a (width,height)
 * e os encaixes saem até [TAB_DEPTH] × min(width,height) para fora dele.
 */
object PieceOutline {

    /** Altura máxima do encaixe, em frações do menor lado da célula. */
    const val TAB_DEPTH = 0.27f

    /** Margem que um bitmap de peça precisa em cada lado para caber os encaixes. */
    const val MARGIN = 0.30f

    // Perfil do encaixe num lado unitário: pares (t ao longo do lado, n para fora), em 4 cúbicas.
    // É simétrico em t = 0.5, o que garante que duas peças vizinhas desenham a mesma curva.
    private val PROFILE = arrayOf(
        floatArrayOf(0.34f, 0.00f, 0.40f, 0.05f, 0.38f, 0.10f),
        floatArrayOf(0.33f, 0.20f, 0.40f, TAB_DEPTH, 0.50f, TAB_DEPTH),
        floatArrayOf(0.60f, TAB_DEPTH, 0.67f, 0.20f, 0.62f, 0.10f),
        floatArrayOf(0.60f, 0.05f, 0.66f, 0.00f, 1.00f, 0.00f),
    )

    fun build(sides: PieceSides, width: Float, height: Float): List<PathOp> {
        val s = minOf(width, height)
        val ops = ArrayList<PathOp>(18)
        ops += PathOp.MoveTo(0f, 0f)
        // topo: (0,0) → (w,0), para fora = -y
        addSide(ops, sides.top, s) { t, n -> (t * width) to (-n) }
        // direita: (w,0) → (w,h), para fora = +x
        addSide(ops, sides.right, s) { t, n -> (width + n) to (t * height) }
        // baixo: (w,h) → (0,h), para fora = +y
        addSide(ops, sides.bottom, s) { t, n -> (width - t * width) to (height + n) }
        // esquerda: (0,h) → (0,0), para fora = -x
        addSide(ops, sides.left, s) { t, n -> (-n) to (height - t * height) }
        ops += PathOp.Close
        return ops
    }

    private fun addSide(
        ops: MutableList<PathOp>,
        side: Side,
        scale: Float,
        map: (t: Float, n: Float) -> Pair<Float, Float>,
    ) {
        if (side.type == 0) {
            val (x, y) = map(1f, 0f)
            ops += PathOp.LineTo(x, y)
            return
        }
        val dir = side.type.toFloat()
        for (seg in PROFILE) {
            fun pt(i: Int): Pair<Float, Float> {
                val rawT = seg[i]
                // as pontas do lado (t = 0 ou 1) não se movem; só o encaixe desliza
                val t = if (rawT == 0f || rawT == 1f) rawT else rawT + side.jitter
                return map(t, seg[i + 1] * dir * scale)
            }
            val (x1, y1) = pt(0)
            val (x2, y2) = pt(2)
            val (x, y) = pt(4)
            ops += PathOp.CubicTo(x1, y1, x2, y2, x, y)
        }
    }
}
