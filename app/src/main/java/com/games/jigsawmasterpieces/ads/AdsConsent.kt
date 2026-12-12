package com.games.jigsawmasterpieces.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.games.jigsawmasterpieces.observability.Diagnostics

/** Consentimento LGPD/GDPR pelo UMP do Google. Tem que rodar antes de inicializar os anúncios. */
class AdsConsent(context: Context) {
    private val info: ConsentInformation = UserMessagingPlatform.getConsentInformation(context)

    val canRequestAds: Boolean get() = info.canRequestAds()

    val privacyOptionsRequired: Boolean
        get() = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    /** Atualiza o consentimento e mostra o formulário se for preciso; [onDone] é chamado em qualquer caso. */
    fun gather(activity: Activity, onDone: () -> Unit) {
        val params = ConsentRequestParameters.Builder().build()
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    formError?.let { Diagnostics.log("consent: erro no formulário: ${it.message}") }
                    Diagnostics.log("consent: canRequestAds=${info.canRequestAds()}")
                    onDone()
                }
            },
            { error ->
                Diagnostics.log("consent: não atualizado: ${error.message}")
                onDone()
            },
        )
    }

    fun showPrivacyOptions(activity: Activity, onDone: () -> Unit) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { onDone() }
    }
}
