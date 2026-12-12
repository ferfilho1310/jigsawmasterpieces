package com.games.jigsawmasterpieces.ads

import android.app.Activity
import android.content.Context
import com.games.jigsawmasterpieces.core.InterstitialPolicy
import com.games.jigsawmasterpieces.data.Progress
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.games.jigsawmasterpieces.observability.Diagnostics

interface InterstitialAds {
    val isLoaded: Boolean
    fun preload()

    /** Mostra o anúncio e chama [onDone] ao fechar. Sem anúncio carregado, chama [onDone] na hora. */
    fun show(activity: Activity, onDone: () -> Unit)
}

interface RewardedAds {
    val isLoaded: Boolean
    fun preload()

    /** [onResult] recebe true se o jogador ganhou a recompensa. Sem anúncio carregado, recebe false na hora. */
    fun show(activity: Activity, onResult: (earned: Boolean) -> Unit)
}

class AdMobInterstitialAds(private val context: Context, private val unitId: String) : InterstitialAds {
    private var ad: InterstitialAd? = null
    private var loading = false

    override val isLoaded: Boolean get() = ad != null

    override fun preload() {
        if (ad != null || loading) return
        loading = true
        InterstitialAd.load(context, unitId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(loaded: InterstitialAd) {
                ad = loaded
                loading = false
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Diagnostics.log("ads: intersticial não carregou: ${error.code} ${error.message}")
                ad = null
                loading = false
            }
        })
    }

    override fun show(activity: Activity, onDone: () -> Unit) {
        val current = ad
        if (current == null) {
            onDone()
            preload()
            return
        }
        ad = null
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                onDone()
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Diagnostics.log("ads: intersticial não abriu: ${error.code} ${error.message}")
                onDone()
                preload()
            }
        }
        current.show(activity)
    }
}

class AdMobRewardedAds(private val context: Context, private val unitId: String) : RewardedAds {
    private var ad: RewardedAd? = null
    private var loading = false

    override val isLoaded: Boolean get() = ad != null

    override fun preload() {
        if (ad != null || loading) return
        loading = true
        RewardedAd.load(context, unitId, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(loaded: RewardedAd) {
                ad = loaded
                loading = false
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Diagnostics.log("ads: premiado não carregou: ${error.code} ${error.message}")
                ad = null
                loading = false
            }
        })
    }

    override fun show(activity: Activity, onResult: (earned: Boolean) -> Unit) {
        val current = ad
        if (current == null) {
            onResult(false)
            preload()
            return
        }
        ad = null
        var earned = false
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                onResult(earned)
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Diagnostics.log("ads: premiado não abriu: ${error.code} ${error.message}")
                onResult(false)
                preload()
            }
        }
        current.show(activity) { earned = true }
    }
}

/** Para Previews e testes: nunca mostra nada. */
object NoInterstitialAds : InterstitialAds {
    override val isLoaded = false
    override fun preload() = Unit
    override fun show(activity: Activity, onDone: () -> Unit) = onDone()
}

/** Para Previews e testes: recompensa na hora. */
object InstantRewardedAds : RewardedAds {
    override val isLoaded = true
    override fun preload() = Unit
    override fun show(activity: Activity, onResult: (earned: Boolean) -> Unit) = onResult(true)
}

/**
 * Junta a política de frequência (testada no :core:game) com os anúncios reais.
 * O intersticial só é pedido ao sair da tela de vitória.
 */
class AdsCoordinator(
    private val interstitial: InterstitialAds,
    private val rewarded: RewardedAds,
    private val progress: Progress,
    private val policy: InterstitialPolicy = InterstitialPolicy(),
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private var lastInterstitialAt: Long? = null
    private var lastRewardedAt: Long? = null

    val rewardedReady: Boolean get() = rewarded.isLoaded

    fun preload() {
        interstitial.preload()
        rewarded.preload()
    }

    fun afterVictory(activity: Activity, then: () -> Unit) {
        val now = clock()
        val allowed = policy.shouldShow(now, progress.totalWins, lastInterstitialAt, lastRewardedAt)
        if (allowed && interstitial.isLoaded) {
            lastInterstitialAt = now
            interstitial.show(activity, then)
        } else {
            interstitial.preload()
            then()
        }
    }

    fun showRewarded(activity: Activity, onResult: (earned: Boolean) -> Unit) {
        rewarded.show(activity) { earned ->
            lastRewardedAt = clock()
            onResult(earned)
        }
    }
}
