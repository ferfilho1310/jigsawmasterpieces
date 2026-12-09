package com.games.jigsawmasterpieces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPoliciesTest {

    private val policy = InterstitialPolicy()
    private val now = 10_000_000L

    @Test
    fun neverInTheFirstTwoWins() {
        assertFalse(policy.shouldShow(now, totalWins = 1, lastInterstitialAtMs = null, lastRewardedAtMs = null))
        assertFalse(policy.shouldShow(now, totalWins = 2, lastInterstitialAtMs = null, lastRewardedAtMs = null))
        assertTrue(policy.shouldShow(now, totalWins = 3, lastInterstitialAtMs = null, lastRewardedAtMs = null))
    }

    @Test
    fun respectsMinimumInterval() {
        assertFalse(policy.shouldShow(now, 10, lastInterstitialAtMs = now - 179_000, lastRewardedAtMs = null))
        assertTrue(policy.shouldShow(now, 10, lastInterstitialAtMs = now - 180_000, lastRewardedAtMs = null))
    }

    @Test
    fun staysQuietRightAfterRewarded() {
        assertFalse(policy.shouldShow(now, 10, lastInterstitialAtMs = null, lastRewardedAtMs = now - 30_000))
        assertTrue(policy.shouldShow(now, 10, lastInterstitialAtMs = null, lastRewardedAtMs = now - 60_000))
    }

    @Test
    fun hintWallet() {
        var wallet = HintWallet()
        repeat(HintWallet.FREE_PER_PUZZLE) {
            assertTrue(wallet.canUse)
            wallet = wallet.use()
        }
        assertFalse(wallet.canUse)
        wallet = wallet.rewarded()
        assertEquals(HintWallet.PER_REWARD, wallet.remaining)
    }

    @Test(expected = IllegalStateException::class)
    fun cannotUseEmptyWallet() {
        HintWallet(0).use()
    }
}
