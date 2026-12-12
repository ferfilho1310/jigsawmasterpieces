package com.games.jigsawmasterpieces.observability

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.StrictMode
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Firebase Analytics + Crashlytics + saúde no debug, num lugar só.
 *
 * Sem `app/google-services.json` o projeto compila e roda sem Firebase (tudo vira No*): os plugins
 * só são aplicados quando o arquivo existe (ver app/build.gradle.kts).
 */
object FirebaseObservability {

    const val EXTRA_TEST_CRASH = "crashlytics_test"

    fun isDebuggable(context: Context) =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    fun isConfigured(context: Context) = FirebaseApp.getApps(context).isNotEmpty()

    /** Chamar no início do Application.onCreate. Devolve o logger de análise para o AppContainer. */
    fun install(app: Application): AnalyticsLogger {
        val debug = isDebuggable(app)
        if (debug) enableStrictMode()
        if (!isConfigured(app)) return NoAnalytics
        val crash = FirebaseCrashReporter()
        Diagnostics.reporter = crash
        val version = runCatching { app.packageManager.getPackageInfo(app.packageName, 0).versionName }.getOrNull()
        crash.setKey("version", version ?: "?")
        crash.setKey("debug", debug.toString())
        return BreadcrumbAnalytics(FirebaseAnalyticsLogger(app), crash)
    }

    /**
     * Crash de teste, só em build debug, para ativar o painel do Crashlytics:
     * adb shell am start -S -n <pacote>/.MainActivity --ez crashlytics_test true
     * Liga a coleta (no debug ela vem desligada), quebra o app e o relatório sobe ao abrir de novo.
     */
    fun maybeTestCrash(activity: Activity) {
        if (!isDebuggable(activity) || !activity.intent.getBooleanExtra(EXTRA_TEST_CRASH, false)) return
        if (isConfigured(activity)) FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true
        throw RuntimeException("Teste do Crashlytics (build debug)")
    }

    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
    }
}

class FirebaseCrashReporter : CrashReporter {
    private val crashlytics = FirebaseCrashlytics.getInstance()
    override fun setKey(key: String, value: String) = crashlytics.setCustomKey(key, value)
    override fun log(message: String) = crashlytics.log(message)
    override fun record(error: Throwable) = crashlytics.recordException(error)
}

/** Envia os eventos ao Google Analytics for Firebase. */
class FirebaseAnalyticsLogger(context: Context) : AnalyticsLogger {
    private val firebase = FirebaseAnalytics.getInstance(context)

    override fun log(event: String, params: Map<String, Any>) {
        val bundle = Bundle()
        params.forEach { (k, v) ->
            when (v) {
                is Long -> bundle.putLong(k, v)
                is Int -> bundle.putLong(k, v.toLong())
                is Double -> bundle.putDouble(k, v)
                is Boolean -> bundle.putLong(k, if (v) 1L else 0L)
                else -> bundle.putString(k, v.toString())
            }
        }
        firebase.logEvent(event, bundle)
    }

    override fun setUserProperty(name: String, value: String) = firebase.setUserProperty(name, value)
}
