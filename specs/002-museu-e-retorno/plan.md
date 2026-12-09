# 002 — Plano

## Núcleo (`:core:game`, testado)
- `Museum.kt`: `Frame` (madeira → obra-mestra) a partir dos níveis concluídos, `RoomProgress`, salas recém-completadas e melhoria de moldura.
- `DailyPuzzle.kt`: obra do dia por `epochDay` (permutação por ciclo, sem repetir numa janela de 30 dias entre ciclos), tamanho pelo dia da semana, `Streak` com marcos de recompensa. Usa `epochDay`/`isoDayOfWeek` inteiros (sem `java.time`, por causa do minSdk 24).
- `DetailChallenge.kt`: `Detail` (x, y, r normalizados), acerto por distância, estado com 3 tentativas.
- `Hints.kt`: origem da dica (grátis da partida → banco global → anúncio).
- `ReminderSchedule.kt`: próximo aviso (12 h, +1 d, +3 d, +7 d, depois para), janela 9h–21h no fuso local, escolha da mensagem por prioridade.

## App
- `ProgressStore`: banco de dicas, detalhes resolvidos, progresso e sequência da Obra do Dia, último uso, estado dos avisos, convites de permissão, preferência de notificações.
- Tela inicial com abas **Obras / Meu Museu**, cartão da **Obra do Dia** e botão ⚙ (configurações).
- `MuseumScreen` (salas com molduras e silhuetas) e `ArtworkViewer` (tela cheia com zoom).
- `DetailChallengeOverlay` antes do resumo da vitória; a vitória mostra moldura nova e sala completa.
- `GameController` ganha modo "Obra do Dia" (slot de progresso próprio) e usa o banco de dicas.
- Notificações: `ReminderWorker` (WorkManager), canal próprio, agendado em `onStop` e cancelado em `onStart`; convite do jogo antes da permissão do Android 13+.
- Coordenadas dos detalhes em `catalog.json` (campo `detail`), marcadas olhando as imagens baixadas.
