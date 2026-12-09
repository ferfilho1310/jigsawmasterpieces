# Constituição — Jigsaw Masterpieces (Quebra-Cabeça: Obras-Primas)

1. **Regras do jogo em Kotlin puro e testadas.** Grade, formato das peças, encaixe, progresso salvo e políticas de anúncio ficam no módulo `:core:game` (JVM, sem Android) e têm testes JUnit. A UI só desenha estado e repassa gestos.
2. **Imagens só com direito de uso comercial.** Apenas obras em domínio público ou fotos da NASA. Cada imagem registra autor, ano e fonte no catálogo. Nada de personagens, marcas ou fotos de terceiros sem licença.
3. **Monetização respeitosa.**
   - Nenhum anúncio durante a montagem: sem banner sobre o tabuleiro e sem intersticial no meio da partida.
   - Intersticial só ao sair da tela de vitória, com frequência limitada e testada.
   - Anúncio recompensado sempre opcional (dicas extras, desbloquear obra premium).
   - Banner só na galeria e na escolha de peças.
   - Consentimento (UMP) antes de inicializar o SDK de anúncios.
4. **Relaxante e acessível.** Sem cronômetro obrigatório, progresso salvo a cada peça, funciona offline, textos em português e inglês.
5. **Leve.** Sem dependências desnecessárias; nenhuma coleta de dados além do SDK de anúncios.
6. **Spec antes do código.** Cada feature nasce em `specs/NNN-nome/` com spec → plan → tasks.
7. **Sempre com Preview.** Toda tela Compose tem `@Preview` em `ui/Previews.kt`, alimentada por dados falsos.
8. **Sem barra no topo; nada de texto solto sobre imagem.** Telas com obra (jogo, escolha de peças, quadro do museu) deixam a imagem ir até a borda. O voltar é um botão redondo flutuante no canto superior esquerdo, dentro da área segura (barra de status, recorte da câmera). Todo texto ou ícone por cima de uma imagem fica num fundo sólido (`FloatingIconButton`/`FloatingPill`: cartão a 92%, contorno e sombra), para o contraste não depender das cores da obra.
