package com.games.jigsawmasterpieces

import android.app.Application
import com.games.jigsawmasterpieces.ads.AdMobInterstitialAds
import com.games.jigsawmasterpieces.ads.AdMobRewardedAds
import com.games.jigsawmasterpieces.ads.AdsConsent
import com.games.jigsawmasterpieces.ads.AdsCoordinator
import com.games.jigsawmasterpieces.data.CatalogRepository
import com.games.jigsawmasterpieces.data.ProgressStore
import com.games.jigsawmasterpieces.notifications.ReminderScheduler
import com.games.jigsawmasterpieces.observability.AnalyticsLogger
import com.games.jigsawmasterpieces.observability.Diagnostics
import com.games.jigsawmasterpieces.observability.FirebaseObservability
import com.games.jigsawmasterpieces.observability.NoAnalytics
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class JigsawApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val analytics = FirebaseObservability.install(this)
        container = AppContainer(this, analytics)
        ReminderScheduler.createChannel(this)
    }
}

/** Injeção de dependências manual. */
class AppContainer(
    private val app: Application,
    /** Google Analytics for Firebase com trilha no Crashlytics (NoAnalytics sem google-services.json). */
    val analytics: AnalyticsLogger = NoAnalytics,
) {
    val catalog = CatalogRepository(app)
    val progress = ProgressStore(app)
    val consent = AdsConsent(app)
    val reminders = ReminderScheduler(app, progress)
    val ads = AdsCoordinator(
        interstitial = AdMobInterstitialAds(app, BuildConfig.ADMOB_INTERSTITIAL_ID),
        rewarded = AdMobRewardedAds(app, BuildConfig.ADMOB_REWARDED_ID),
        progress = progress,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val initStarted = AtomicBoolean(false)
    private val _adsReady = MutableStateFlow(false)
    val adsReady: StateFlow<Boolean> = _adsReady.asStateFlow()

    /** Chamado depois do consentimento: inicializa o SDK em IO e pré-carrega os anúncios. */
    fun initAdsIfAllowed() {
        if (!consent.canRequestAds || !initStarted.compareAndSet(false, true)) return
        scope.launch {
            Diagnostics.log("ads: MobileAds.initialize")
            withContext(Dispatchers.IO) { MobileAds.initialize(app) {} }
            _adsReady.value = true
            ads.preload()
        }
    }
}
