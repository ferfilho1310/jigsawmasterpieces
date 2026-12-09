# 001 — Plano

## Módulos
- `:core:game` (Kotlin/JVM puro): `GridPlanner`, `PieceCountLevel`, `PuzzleLayout` (encaixes por semente), `PieceOutline` (curvas Bézier em coordenadas locais), `PuzzleState` (peças encaixadas, bandeja, filtro, dica, encaixe), `PlacedCodec` (salvar progresso), `InterstitialPolicy`, `HintWallet`.
- `:app` (Android, Jetpack Compose, Material 3).

## App
- `JigsawApp` + `AppContainer` (DI manual): catálogo, progresso (SharedPreferences), consentimento, intersticial, recompensado.
- `MainActivity`: UMP → `MobileAds.initialize` em IO → pré-carrega anúncios → `JigsawRoot`.
- `JigsawRoot`: navegação por estado (`Screen.Gallery`, `Screen.Levels`, `Screen.Game`) com `BackHandler`. Recebe callbacks de anúncios para as telas ficarem testáveis e com Preview.
- `data/Catalog`: lê `assets/puzzles/catalog.json`, filtra obras sem imagem, carrega bitmaps com amostragem e recorte central para a proporção do tabuleiro (limitada entre 3:4 e 3:2).
- `ui/game/PieceRenderer`: recorta cada peça (com margem para os encaixes) em um bitmap próprio, com contorno e brilho. 100–200 peças usam tabuleiro de 1600 px; 300+ usam 2048 px.
- `ui/game/GameScreen`: tabuleiro com zoom e pan (transformação `tela = origem + T + local·z`), bandeja `LazyRow` em que arrastar para cima tira a peça, sobreposição da peça flutuante e cálculo do ponto de soltura em coordenadas normalizadas.
- `ui/game/GameViewModel`: carrega bitmaps em `Dispatchers.Default`, guarda `PuzzleState` em `StateFlow` e salva o progresso a cada encaixe.

## Imagens
Obras em domínio público do Wikimedia Commons e fotos da NASA, baixadas pelo script `tools/images/baixar-imagens.ps1` (Windows) para `app/src/main/assets/puzzles/`. O script tenta nomes alternativos e avisa quando um arquivo não existe. O app ignora obras sem imagem.

## Anúncios
IDs de teste em debug; IDs reais em `app/build.gradle.kts` (release), e a task `checkAdMobIds` bloqueia o release com IDs vazios.
