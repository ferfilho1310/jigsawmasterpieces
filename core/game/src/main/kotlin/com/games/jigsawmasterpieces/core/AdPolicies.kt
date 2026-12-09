package com.games.jigsawmasterpieces.core

/**
 * Quando mostrar o intersticial (só ao sair da tela de vitória):
 * - nunca nas [graceWins] primeiras vitórias do jogador;
 * - no mínimo [minIntervalMs] entre dois intersticiais;
 * - nunca até [quietAfterRewardedMs] depois de um anúncio recompensado.
 */
class InterstitialPolicy(
    val graceWins: Int = 2,
    val minIntervalMs: Long = 180_000L,
    val quietAfterRewardedMs: Long = 60_000L,
) {
    fun shouldShow(
        nowMs: Long,
        totalWins: Int,
        lastInterstitialAtMs: Long?,
        lastRewardedAtMs: Long?,
    ): Boolean {
        if (totalWins <= graceWins) return false
        if (lastInterstitialAtMs != null && nowMs - lastInterstitialAtMs < minIntervalMs) return false
        if (lastRewardedAtMs != null && nowMs - lastRewardedAtMs < quietAfterRewardedMs) return false
        return true
    }
}

/** Dicas da partida: [FREE_PER_PUZZLE] grátis; cada recompensado dá mais [PER_REWARD]. */
data class HintWallet(val remaining: Int = FREE_PER_PUZZLE) {
    val canUse: Boolean get() = remaining > 0

    fun use(): HintWallet {
        check(canUse) { "sem dicas" }
        return copy(remaining = remaining - 1)
    }

    fun rewarded(): HintWallet = copy(remaining = remaining + PER_REWARD)

    companion object {
        const val FREE_PER_PUZZLE = 3
        const val PER_REWARD = 3
    }
}
