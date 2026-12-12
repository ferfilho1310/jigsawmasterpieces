# 004 · Observabilidade e saúde (Firebase Analytics + Crashlytics + debug)

Padrão obrigatório de todos os projetos (skill android-casual-game-skeleton, seção 2.1).

## O que foi feito
- `observability/Diagnostics.kt` (Kotlin puro): `AnalyticsLogger`/`NoAnalytics`, `CrashReporter`/`NoCrashReporter`,
  `Diagnostics` (trilha global) e `BreadcrumbAnalytics` (cada evento vira trilha no Crashlytics).
- `observability/FirebaseObservability.kt`: `install(app)` no Application (StrictMode no debug, Crashlytics, logger de
  análise para o `AppContainer.analytics`). Sem `app/google-services.json` tudo vira No* e o app roda igual.
- Plugins `google-services` 4.6.0 e `firebase-crashlytics` 3.0.8 aplicados só quando `app/google-services.json` existe;
  Firebase BoM 35.3.0 (analytics + crashlytics); LeakCanary 2.14 só no debug.
- Crashlytics desligado no debug e ligado no release (`firebase_crashlytics_collection_enabled`).

## Falta
- [ ] Criar o app Android `com.games.jigsawmasterpieces` no Firebase e pôr `google-services.json` em `app/` (fica fora do Git).
- [ ] Eventos do jogo em `AppContainer.analytics` (início/fim de fase ou sala, dicas, anúncios premiados, marcos
      `complete_*` para conversão no Google Ads), com testes, no padrão do Pop Tubes (`GameEvents`).
- [ ] Crash de teste: `adb shell am start -S -n com.games.jigsawmasterpieces/.MainActivity --ez crashlytics_test true`, abrir de novo e ver no console.
- [ ] Vincular AdMob, Google Ads e Play no Firebase; ativar o modo de consentimento no AdMob.
- [ ] Política de privacidade e Segurança dos dados citando Analytics e Crashlytics.
