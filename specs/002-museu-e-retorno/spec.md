# 002 — Museu, Encontre o Detalhe, Obra do Dia, Notificações e catálogo de 80 obras

> Status: **aprovada** (8 dez 2026).

Objetivo: dar ao jogo uma identidade própria, *"Monte obras-primas e construa seu próprio museu"*, e motivos para o jogador voltar todo dia.

---

## A. Meu Museu

**H-A1 — Ver meu museu.** Na tela inicial alterno entre **Obras** (a galeria atual) e **Meu Museu**.
- O museu tem uma sala por coleção (Obras-primas, Impressionismo, Arte japonesa, Paisagens, Arte brasileira, Espaço).
- Cada sala é uma parede com molduras: obra concluída em qualquer nível aparece emoldurada; obra ainda não montada aparece como moldura vazia com a silhueta e o título.
- O topo da sala mostra o progresso: "7 de 12 quadros".

**H-A2 — Molduras pelo maior nível concluído.**

| Maior nível concluído | Moldura |
|---|---|
| 100 peças | Madeira |
| 200 peças | Bronze |
| 300 peças | Prata |
| 400 peças | Ouro |
| 500 peças | Obra-mestra (ouro ornamentado com brilho) |

- Ao concluir um nível que melhora a moldura, a vitória mostra: *"Nova moldura: Prata!"*.

**H-A3 — Completar uma sala.** Quando todas as obras de uma sala têm pelo menos uma moldura:
- aparece uma comemoração com a placa da sala;
- a obra premium daquela coleção é liberada de graça (sem anúncio);
- o jogador ganha 5 dicas guardadas (ver H-B3).

**H-A4 — Ver um quadro.** Ao tocar num quadro do museu, abro a obra em tela cheia com zoom, título, artista, ano, curiosidade e a moldura conquistada, além do atalho "Montar com mais peças".

## B. Encontre o Detalhe

**H-B1 — Desafio depois da vitória.** Ao terminar um quebra-cabeça, antes do resumo da vitória, aparece um desafio curto e opcional:
- *"Encontre o detalhe: onde está o Monte Fuji?"* (A Grande Onda) ou *"Onde está o reflexo do pintor?"* (O Casal Arnolfini).
- Posso dar zoom e tocar onde acho que está. Acerto se o toque cai dentro da área marcada.
- Tenho 3 tentativas; depois disso, ou se eu tocar em "Pular", o detalhe é mostrado com um círculo e o texto explicativo.

**H-B2 — Um detalhe por obra.** Cada obra do catálogo tem um detalhe (pergunta pt/en, posição e raio normalizados na imagem original, explicação pt/en). Obras sem detalhe pulam direto para a vitória.
- O detalhe sempre fica dentro da área recortada do tabuleiro.

**H-B3 — Recompensa.** Acertar dá **+1 dica guardada** e um selo de lupa 🔍 no quadro do museu.
- Dicas guardadas ficam num banco global, usado quando as dicas grátis da partida acabam, antes de oferecer o anúncio recompensado.

## C. Obra do Dia

**H-C1 — Um quebra-cabeça diário.** A tela inicial mostra um cartão **Obra do Dia** com a obra e o tamanho de hoje.
- A obra é escolhida de forma determinística pela data local, é a mesma para todos no mesmo dia e não repete em 30 dias. Obras premium também podem aparecer; nesse dia elas ficam liberadas para jogar.
- O tamanho varia pelo dia da semana: seg e ter 100, qua e qui 200, sex 300, sáb e dom 400 peças.
- A Obra do Dia tem progresso salvo próprio, separado dos níveis normais. Concluí-la também conta moldura no museu.

**H-C2 — Sequência.** Concluir a Obra do Dia em dias seguidos aumenta a sequência 🔥, mostrada no cartão.
- Perder um dia zera a sequência.
- Marcos de 3, 7, 14 e 30 dias dão dicas guardadas (+2, +3, +5, +10).

## D. Notificações de retorno

**H-D1 — Pedir permissão no momento certo.**
- Nunca ao abrir o jogo pela primeira vez.
- Depois da primeira vitória, mostro um convite do próprio jogo: *"Quer que eu te avise quando a Obra do Dia chegar?"* com **Sim** e **Agora não**.
- Só no **Sim** chamo a permissão do Android (Android 13+). Se a pessoa disser "Agora não", pergunto de novo uma única vez, depois da quinta vitória.

**H-D2 — Quando avisar.**
- Só depois de pelo menos 12 horas sem abrir o jogo, e somente entre 9h e 21h no horário local; se cair fora dessa janela, espera até as 9h.
- No máximo 1 notificação por dia.
- Sem abrir o jogo, os avisos ficam mais espaçados: 12 h, depois +1 dia, +3 dias e +7 dias. Depois disso, para de vez.
- Abrir o jogo zera o ciclo.

**H-D3 — O que dizer** (pt/en conforme o celular), na primeira condição verdadeira:
1. Partida em andamento acima de 20%: *"Você parou em 64% de A Noite Estrelada. Faltam só 36 peças!"*
2. Obra do Dia ainda não feita hoje: *"A Obra do Dia chegou: A Grande Onda de Kanagawa 🌊"*
3. Sala a 1 ou 2 quadros de completar: *"Faltam 2 quadros para completar a sala do Impressionismo."*
4. Sequência ativa: *"Não perca sua sequência de 6 dias 🔥"*
5. Genérica: *"Uma nova obra-prima está esperando por você."*

**H-D4 — Controle.** Um botão de configurações (⚙) na tela inicial abre: notificações ligadas/desligadas, imagem guia e opções de privacidade.
- Tudo é local (WorkManager), sem servidor, e nenhum dado novo é coletado.

## E. Catálogo de 80 obras

**H-E1 — 80 obras no lançamento**, 400 quebra-cabeças contando os 5 níveis. Todas em domínio público no Brasil (autor falecido há mais de 70 anos) e nos EUA, ou fotos da NASA (sem fotos de pessoas).
- A obra "Caminhada Livre no Espaço" sai do catálogo (mostra uma pessoa real) e é substituída por Plutão (New Horizons).

**H-E2 — Imagens leves.** O script baixa a 1920 px e regrava em JPEG qualidade 80 (≈ 400–500 KB por obra; app com ≈ 40 MB, tudo offline). Ele também grava os créditos de cada imagem.

**H-E3 — Obras novas** (≈ 53, somando às 27 atuais):

- **Obras-primas (+9):** A Última Ceia (Leonardo), A Leiteira (Vermeer), As Meninas (Velázquez), A Escola de Atenas (Rafael), A Criação de Adão (Michelangelo), A Torre de Babel (Bruegel), Os Embaixadores (Holbein), O Jardim das Delícias (Bosch, painel central), A Vocação de São Mateus (Caravaggio).
- **Impressionismo e pós (+13):** A Ponte Japonesa, Papoulas e Catedral de Rouen (Monet), A Aula de Dança (Degas), O Almoço dos Barqueiros (Renoir), Um Bar no Folies-Bergère (Manet), Rua de Paris, Dia Chuvoso (Caillebotte), Os Jogadores de Cartas e Monte Sainte-Victoire (Cézanne), O Quarto em Arles, Campo de Trigo com Ciprestes e Íris (Van Gogh), A Árvore da Vida (Klimt).
- **Arte japonesa (+6):** Trovoada sob o Cume e Cachoeira Kirifuri (Hokusai), Chuva Repentina na Ponte Ōhashi, Noite de Neve em Kambara e Fogos de Artifício em Ryōgoku (Hiroshige), uma gravura de Utamaro.
- **Paisagens (+7):** Chuva, Vapor e Velocidade (Turner), A Carroça de Feno (Constable), O Mar de Gelo (Friedrich), A Nona Onda (Aivazovsky), Manhã numa Floresta de Pinheiros (Shishkin), O Oxbow (Thomas Cole), Entre a Sierra Nevada (Bierstadt).
- **Arte brasileira (+11):** Primeira Missa no Brasil (Victor Meirelles), Saudade e O Violeiro (Almeida Júnior), duas obras de Debret, duas paisagens de Rugendas, Trigal (Eliseu Visconti), uma paisagem de Antônio Parreiras, uma marinha de Castagneto e uma vista de Santos de Benedito Calixto.
- **Espaço (+7):** Pálido Ponto Azul (Voyager), Selfie do Curiosity em Marte, Terra à Noite (NASA Black Marble), Plutão (New Horizons), Lua Cheia (LRO), Anéis de Saturno (Cassini), Aurora vista da Estação Espacial.

A lista final depende do download: nomes de arquivo que não existirem no Commons são trocados por obras equivalentes.

**H-E4 — Detalhes curados com a imagem real.** Depois que as imagens forem baixadas no seu computador, eu as abro e marco a posição de cada detalhe (H-B2) olhando a imagem, sem chutar coordenadas.

---

## Fora do escopo
Compras no app (remover anúncios), música, contas e sincronização na nuvem, ranking online.

## Regras que continuam valendo
Nenhum anúncio durante a montagem nem no desafio do detalhe; o intersticial continua só ao sair da tela de vitória; a lógica nova (museu, molduras, detalhe, obra do dia, sequência, agenda de notificações) fica no `:core:game` com testes; toda tela nova tem Preview.
