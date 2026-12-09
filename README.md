# Quebra-Cabeça: Obras-Primas · Jigsaw Masterpieces

Jogo de quebra-cabeça para Android (Kotlin + Jetpack Compose) com obras-primas da pintura em domínio público e fotos da NASA.
O jogador escolhe a obra e depois quantas peças quer montar: 100, 200, 300, 400 ou 500.

## Estrutura
- `core/game/`: regras puras em Kotlin (grade, formato das peças, encaixe, progresso, políticas de anúncio) com testes JUnit.
- `app/`: telas em Compose (galeria, escolha de peças, jogo, vitória), AdMob + UMP e previews em `ui/Previews.kt`.
- `app/src/main/assets/puzzles/catalog.json`: lista de obras (títulos e curiosidades em pt/en). Gerado por `tools/images/gen_catalog.py`.
- `tools/images/baixar-imagens.ps1`: baixa as imagens do Wikimedia Commons.
- `tools/logo/make_icon.py`: gera o ícone.
- `specs/`: constituição e specs (spec → plan → tasks).
- `docs/`: política de privacidade (para o GitHub Pages).
- `store/`: ícone 512 e textos da ficha da Play Store.

## Primeiros passos
1. Baixe as imagens (Windows, na pasta do projeto):
   ```
   powershell -ExecutionPolicy Bypass -File tools\images\baixar-imagens.ps1
   ```
2. Abra no Android Studio, sincronize o Gradle e rode o app em debug (anúncios de teste).
3. Testes do núcleo: `./gradlew :core:game:test`

## Anúncios
- Debug usa os IDs de teste do Google.
- Para o release, preencha os IDs reais no topo de `app/build.gradle.kts`. Sem eles, o build release falha de propósito.
- Intersticial só ao sair da tela de vitória (nunca nas 2 primeiras vitórias, no mínimo 3 min entre eles); recompensado opcional para dicas e obras premium; banner só na galeria e na escolha de peças.
