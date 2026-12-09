package com.games.jigsawmasterpieces.core

/**
 * O detalhe a encontrar numa obra. [x],[y] são o centro, normalizados na imagem do arquivo (0..1);
 * [radius] é uma fração do menor lado da imagem.
 */
data class Detail(val x: Float, val y: Float, val radius: Float) {

    /** O toque ([tapX],[tapY], normalizados na mesma imagem de [width]x[height]) acertou? */
    fun isHit(tapX: Float, tapY: Float, width: Float, height: Float): Boolean {
        val dx = (tapX - x) * width
        val dy = (tapY - y) * height
        val r = radius * minOf(width, height)
        return dx * dx + dy * dy <= r * r
    }

    /**
     * O mesmo detalhe em coordenadas de um recorte da imagem, ou null se ficar fora dele.
     * O recorte é dado em frações da imagem original: [left],[top] até [right],[bottom].
     */
    fun inCrop(left: Float, top: Float, right: Float, bottom: Float): Detail? {
        val cw = right - left
        val ch = bottom - top
        if (cw <= 0f || ch <= 0f) return null
        val nx = (x - left) / cw
        val ny = (y - top) / ch
        if (nx !in 0f..1f || ny !in 0f..1f) return null
        // o raio é relativo ao menor lado; o menor lado do recorte encolhe na mesma proporção
        return Detail(nx, ny, radius / minOf(cw, ch))
    }
}

/** Estado do desafio "Encontre o detalhe": 3 tentativas, depois revela. */
data class DetailChallengeState(
    val attemptsLeft: Int = ATTEMPTS,
    val solved: Boolean = false,
    val revealed: Boolean = false,
    val lastMiss: Pair<Float, Float>? = null,
) {
    val finished: Boolean get() = solved || revealed

    fun tap(hit: Boolean, x: Float, y: Float): DetailChallengeState = when {
        finished -> this
        hit -> copy(solved = true, lastMiss = null)
        attemptsLeft <= 1 -> copy(attemptsLeft = 0, revealed = true, lastMiss = x to y)
        else -> copy(attemptsLeft = attemptsLeft - 1, lastMiss = x to y)
    }

    fun skip(): DetailChallengeState = if (finished) this else copy(revealed = true)

    companion object {
        const val ATTEMPTS = 3
        const val REWARD_HINTS = 1
    }
}
