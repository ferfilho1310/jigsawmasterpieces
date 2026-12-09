plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// ---------------------------------------------------------------------------
// AdMob
// Debug usa sempre os IDs de teste do Google.
// Preencha os IDs reais abaixo antes de gerar o release (o build release falha com eles vazios).
// ---------------------------------------------------------------------------
val admobAppId = "ca-app-pub-2528240545678093~1587038974"
val admobInterstitialId = "ca-app-pub-2528240545678093/6396512525"
val admobRewardedId = "ca-app-pub-2528240545678093/7369140859"
val admobBannerId = "ca-app-pub-2528240545678093/5317692582"

val testAdmobAppId = "ca-app-pub-3940256099942544~3347511713"
val testInterstitialId = "ca-app-pub-3940256099942544/1033173712"
val testRewardedId = "ca-app-pub-3940256099942544/5224354917"
val testBannerId = "ca-app-pub-3940256099942544/9214589741"

android {
    namespace = "com.games.jigsawmasterpieces"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.games.jigsawmasterpieces"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = testAdmobAppId
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$testInterstitialId\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$testRewardedId\"")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$testBannerId\"")
        }
        release {
            optimization {
                enable = true
                // Sem packageScope: otimizar só androidx/kotlin quebrava o release. O R8 mexia em
                // classes do Kotlin (ex.: AbstractList) usadas por bibliotecas fora do escopo
                // (AdMob/UMP/WorkManager) e o app fechava ao abrir com IllegalAccessError.
            }
            manifestPlaceholders["admobAppId"] = admobAppId
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobInterstitialId\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobBannerId\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Impede gerar release sem os IDs reais do AdMob (compatível com configuration cache).
val checkAdMobIds = tasks.register("checkAdMobIds") {
    val missing = listOf(admobAppId, admobInterstitialId, admobRewardedId, admobBannerId).any { it.isBlank() }
    inputs.property("admobIdsMissing", missing)
    doLast {
        if (inputs.properties["admobIdsMissing"] == true) {
            throw GradleException("Preencha os IDs reais do AdMob no topo de app/build.gradle.kts antes do release.")
        }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(checkAdMobIds) }

dependencies {
    implementation(project(":core:game"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)
    implementation(libs.androidx.work.runtime.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
