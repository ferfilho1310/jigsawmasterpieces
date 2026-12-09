# 001 — Jogo base: galeria, escolha de peças, montagem e anúncios

## Histórias de usuário

**H1 — Escolher a obra.** Como jogador, quero ver uma galeria de obras famosas, separadas por coleções, para escolher qual montar.
- A galeria mostra só as obras cuja imagem existe no app.
- Cada obra mostra miniatura, título e quantos dos 5 níveis já concluí (estrelas).
- Obras premium aparecem com cadeado e podem ser liberadas assistindo a um anúncio recompensado; a liberação é permanente.

**H2 — Escolher quantas peças.** Depois de escolher a obra, quero escolher entre 100, 200, 300, 400 e 500 peças.
- Cada nível mostra o nome da dificuldade (Fácil, Médio, Difícil, Expert, Mestre), o número real de peças da grade e o status: novo, em andamento (%) ou concluído.
- Todos os níveis ficam abertos desde o início.
- O número real de peças fica a no máximo 10% do nominal e as peças ficam perto de quadradas.

**H3 — Montar.** Quero arrastar peças da bandeja para o tabuleiro e vê-las encaixar.
- A peça encaixa quando o centro dela é solta a menos de 45% do tamanho de uma peça da posição correta; caso contrário volta para a bandeja.
- As peças têm formato de quebra-cabeça (encaixes macho/fêmea) e as bordas da imagem são retas.
- Posso dar zoom (até 5x) e arrastar o tabuleiro com dois dedos.
- A bandeja filtra: todas, bordas, miolo.
- Botão de imagem guia (mostra a obra inteira enquanto pressionado) e fundo guia suave liga/desliga.
- O progresso é salvo a cada peça; ao voltar, continuo de onde parei.

**H4 — Dicas.** Tenho 3 dicas grátis por partida; cada dica encaixa uma peça da bandeja (respeitando o filtro). Sem dicas, posso assistir a um recompensado para ganhar mais 3.

**H5 — Vitória.** Ao terminar, vejo a obra completa, autor, ano e uma curiosidade, e posso ir ao próximo nível ou voltar à galeria.

**H6 — Anúncios sem atrapalhar.**
- Intersticial só ao sair da tela de vitória, nunca nas 2 primeiras vitórias do jogador, no mínimo 3 minutos entre intersticiais e nunca até 60 s depois de um recompensado.
- Banner adaptativo só na galeria e na escolha de peças.
- Consentimento UMP antes de carregar qualquer anúncio; botão "Opções de privacidade" quando exigido.
- Debug usa IDs de teste do Google; o build release falha se os IDs reais não estiverem preenchidos.

## Fora do escopo desta versão
Peças soltas fora do lugar no tabuleiro, rotação de peças, compra "remover anúncios", música e imagens baixadas pela internet.
