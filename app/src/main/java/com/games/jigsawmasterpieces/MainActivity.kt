package com.games.jigsawmasterpieces

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import com.games.jigsawmasterpieces.observability.FirebaseObservability
import com.games.jigsawmasterpieces.ui.AdActions
import com.games.jigsawmasterpieces.ui.JigsawRoot
import com.games.jigsawmasterpieces.ui.theme.JigsawMasterpiecesTheme

class MainActivity : ComponentActivity() {

    private var privacyRequired by mutableStateOf(false)
    private val container get() = (application as JigsawApp).container

    override fun onStart() {
        super.onStart()
        container.reminders.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        container.reminders.onAppBackground()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseObservability.maybeTestCrash(this)
        enableEdgeToEdge()

        // 1) se já havia consentimento de uma sessão anterior, inicializa logo
        container.initAdsIfAllowed()
        // 2) atualiza o consentimento (mostra o formulário se preciso) e então inicializa
        container.consent.gather(this) {
            privacyRequired = container.consent.privacyOptionsRequired
            container.initAdsIfAllowed()
        }

        val actions = AdActions(
            afterVictory = { then -> container.ads.afterVictory(this, then) },
            showRewarded = { onResult ->
                if (container.ads.rewardedReady) {
                    container.ads.showRewarded(this, onResult)
                } else {
                    container.ads.preload()
                    Toast.makeText(this, R.string.ad_unavailable, Toast.LENGTH_SHORT).show()
                    onResult(false)
                }
            },
            openPrivacyOptions = {
                container.consent.showPrivacyOptions(this) {
                    privacyRequired = container.consent.privacyOptionsRequired
                }
            },
        )

        setContent {
            val version by container.progress.version.collectAsState()
            val dark = remember(version) { container.progress.darkTheme }
            // ícones da barra de status escuros no tema claro e claros no escuro
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            JigsawMasterpiecesTheme(dark = dark) {
                val adsReady by container.adsReady.collectAsState()
                JigsawRoot(
                    catalogRepository = container.catalog,
                    progress = container.progress,
                    actions = actions,
                    adsReady = adsReady,
                    privacyRequired = privacyRequired,
                    onNotificationsChanged = { container.reminders.onAppForeground() },
                )
            }
        }
    }
}
