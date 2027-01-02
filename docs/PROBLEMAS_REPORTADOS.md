# Problemas encontrados pelo dono jogando (29/12/2026)

Relato do dono ao andar pelo mundo. **Todo agente: ache aqui a sua área, resolva e marque `[x]` com o commit.**
Item "sem responsável": reserve no [QUADRO.md](../QUADRO.md) antes de mexer, e anote o seu nome ao lado.
A divisão abaixo segue o quadro; onde um item tocar a área de outro, combine pelo quadro.

## Urgente (quebram o jogo) — sem responsável

- [x] Nenhum inimigo causa dano ao jogador. — Claude (combate): a marca de invulnerável da abertura ficava presa e a Aura Protetora durava 5 min; falta o dono testar em sobrevivência, fora do modo pacífico
- [x] A skin do jogador não vai para o jogo; é obrigado a jogar de Alex. — resolvido: o dono confirmou que foi um bug do cliente, não do mod
- [ ] Alguns NPCs são tão grandes que não passam pelas portas. — Claude (combate): povos grandes encolhidos; falta o dono dizer se sobrou algum
- [x] Na taverna, os NPCs flutuam acima da cadeira. — Claude (personagem) (5904567b, falta o dono testar)
- [x] Na taverna não há fluxo de conversa. — Claude (personagem) (5904567b, falta o dono testar)
- [x] NPCs colocados em lugares ruins: em telhados e, pior, dentro do castelo. — Claude (personagem) (beaf76dc, falta o dono testar)
- [x] Nascem monstros demais dentro das cidades. — Claude (combate): não nascem mais sozinhos dentro de cidades e vilas

## Combate, chefes e habilidades — sem responsável

- [ ] Personagens dos livros adicionados estão fracos e não atacam como nos livros, principalmente o Dan. — Claude (combate): Asas de Ferro, mestres e alunos agora lutam; Marie ganhou golpes
- [x] Guardas e alunos não agem sozinhos com as habilidades da sua classe/subclasse. — Claude (combate): alunos usam magia e guardas lutam por ofício
- [x] NPCs não se defendem de monstros. — Claude (combate): mestres, alunos, guardas e Asas de Ferro
- [x] Ataques da Marie e do Asas de Ferro sem criatividade. — Claude (combate): passo de névoa, anel carmesim; ceifa, mergulho e saraivada
- [x] Razor não ataca. — Claude (combate): causa era a invulnerabilidade; ganhou alucinação e saraivada
- [x] Amálgama precisa ser maior e atacar. — Claude (combate): 1,5x, salta, arrasta e esmaga
- [x] Leviatã está minúsculo e não dá medo nenhum. — Claude (combate): 3x maior, 600 de vida
- [ ] Os chefes precisam ter a brutalidade que têm nos livros. — Claude (combate): mais vida, dano e golpes; falta o dono testar

## Modelos e itens — sem responsável

- [ ] Asas de Ferro (revisar). — Claude (Asas de Ferro): asas novas com lâminas articuladas e engrenagens, que abrem no ar e no golpe e se recolhem no chão; agora voam como élitra, com propulsão a gás, decolagem, freio e impulso e o Dan voa, avança com a lâmina, mergulha e protege o jogador (falta o dono testar)
- [x] Asas de Ferro aparecem com a armadura de ferro no corpo; armaduras vestidas e itens colocados usam visual do Minecraft. — Claude (aparência de equipamentos): asas sem peitoral por baixo, texturas próprias para viajante, guarda e placas, e blocos próprios para fogueira de acampamento, marco de trilha e corda (falta o dono testar; o que já estava colocado continua como era)
- [x] Modelo do licantropo está feio. — Claude (combate): modelo e pele novos (tools/arte/licantropo.py)
- [x] Muitos itens do mod não podem ser colocados no chão; os que podem viram modelos vanilla. — Claude (combate): botão direito no topo de um bloco deita o item no chão com o próprio modelo (Shift + botão direito se o item tem uso próprio); mão vazia recolhe. Blocos colocados do jeito normal não mudaram
- [x] A maioria dos itens e blocos do mod não está no inventário criativo, e o que está lá está desorganizado. — Claude (combate): aba "Verden — Tudo" com tudo em ordem de categoria
- [x] Ter um ovo de "habitante comum". — Claude (combate): Ovo de habitante comum

## Comércio, taverna e estalagem — sem responsável (prédios: cidades e vilas)

- [ ] Algumas lojas ainda não têm a interface comercial. (Ver recado no quadro: `ShopTradeService`/`ShopScreen`.) — Claude (comércio): as bancas das praças agora abrem a tela de compra (falta o dono dizer se sobrou alguma loja sem)
- [ ] O vendedor de comida deveria abrir uma tela de compra. — Claude (comércio): clique abre a banca; agachado, o mercado regional (falta testar)
- [ ] As tavernas têm pouca variedade de itens. — Claude (comércio): mais sete pratos (falta testar)
- [ ] Faltam comerciantes. — Claude (mascates): de dia há mascates a céu aberto nos povoados sem banca, três nas capitais (falta testar)
- [ ] Faltam estalagens, com quarto pago por dia: vencido o prazo o jogador é expulso; o quarto também guarda itens. — Claude (comércio): aba Quarto no balcão das tavernas e estalagens com andar de cima: diária de 8 Monters, baú por jogador e expulsão no fim do prazo (falta testar)

## Vida e moradores — Claude (personagem) e os agentes de "vida" (Flerin, Jord, Maariz, Veroogh)

- [x] Quase todos os NPCs (menos animais) devem fazer parte do sistema social. — Claude (personagem): caravanas, patrulha, músico, encantador, pescador, governador, criança e soldados agora conversam; mestres, alunos e heróis seguem com a fala própria (falta o dono testar)
- [x] Pouca opção de interação entre os NPCs. — Claude (personagem): conversas, discussões, músico com plateia e pregoeiro nas ruas (falta o dono testar)
- [x] Faltam multidões com rotina própria. — Claude (personagem): figurantes vão à feira, trabalho, praça, taverna e casa conforme a hora (falta o dono testar)
- [x] Falta movimento: gente trabalhando, entrando e saindo das cidades. — Claude (personagem): cenas de rua e carregadores passando pelos portões (falta o dono testar)

## Viagem e transporte — Claude (transportes)

- [ ] Viagem prática em tempo real, com opção de avançar: carruagens, carroças, caravanas e barcos, todos com cutscene.
- [ ] Faltam viajantes nas estradas.
- [ ] Faltam carruagens e barcos circulando.

## Missões, mapa e interface — sem responsável (HUD: falar com identidade visual)

- [x] Missões de taverna, loja e quadro: não davam a encomenda, não apontavam o destino e quem recebia não sabia de nada. — Claude (entregas e missões): encomenda vira item, destino entra no mapa e no diário, balcão abre no trabalho, qualquer balcão da cidade recebe entrega de fora (falta o dono testar)
- [x] Caçadas sem lugar certo (melhoria). — Claude (entregas e missões): campo de caça fora do povoado, marcado no mapa, onde as presas aparecem; gorjeta por entrega rápida; aba Missões no mapa (falta o dono testar)
- [x] Missões marcadas no mapa, ou uma trilha até o destino (o mapa é muito grande). — Claude (mapa GPS): objetivo no mapa e no minimapa, com rota e trilha de faíscas (falta o dono testar)
- [x] Teleporte melhor pelo Atlas de Verden: clicar no ponto exato para onde ir. — Claude (mapa GPS): tecla M, clicar e teleportar (falta o dono testar)
- [x] Interface mostrando quantos Mønter o jogador tem. — Claude (mapa GPS): aparece sob o minimapa, com as coordenadas (falta testar)

## Crime e controle das cidades — Claude (personagem)

- [x] Não há controle de quem entra e sai das cidades. — Claude (personagem): porteiros nas estradas das capitais e de Montainezz, registro de entrada e saída, reconhecem procurados (falta o dono testar)
- [x] Qualquer um entra no castelo. Invadir deve ser crime, com punição no estilo GTA e cutscene. — Claude (personagem): aviso, nível de procurado, guardas, multa ou cela com cena; passe com o guarda (falta o dono testar)

## Lugares e construções — Claude (cidades e vilas)

- [x] Algumas lojas ainda estão pequenas. — Claude (cidades e vilas): todo comércio tem no mínimo 9x9, com balcão e atendente (falta o dono testar)
- [x] Casas apertadas demais; é difícil até passar. — Claude (cidades e vilas): casas pequenas maiores e móveis encostados nas paredes (falta o dono testar)
- [ ] Portões dos reinos estão ruins. — cidades e vilas: portaria com arco, pilares mais altos, casa da guarda e lampiões (falta o dono testar)
- [ ] Câmara de Areia está feia. — cidades e vilas: refeita conforme Prelúdio e Agouro (abóbada, mesa em U, lustres, tapeçarias, pórtico) (falta o dono testar)
- [x] Alfaiataria não é encontrada (com roupas e clima). — cidades e vilas: toda cidade tem ao menos uma, com balcão (falta o dono testar)
- [ ] Mundo muito escuro: melhorar a iluminação. — cidades e vilas: calçamento luminoso nas ruas de cidades e vilas; as casas já têm lampiões (falta o dono testar; ermos não mudaram)
- [ ] Faltam poças d'água. — cidades e vilas: poças nas ruas planas, menos em Flerin (deserto) e Rodi (canais) (falta o dono testar)
- [x] Montainezz: mais montanhosa, sobre cordilheiras naturais, montanhas maiores; inspirada na Grécia antiga. — Claude (cidades e vilas): vale entre cordilheiras, casario e templos gregos (falta o dono testar)
- [ ] Montainezz: ensolarada, o clima é controlado por magia (com roupas e clima). — cidades e vilas: sem chuva nem neve; falta roupas e clima tirar o frio
- [x] Academia do Norte: maior, mais bem iluminada, portas estão ruins. — Claude (cidades e vilas): portas duplas, duas alas novas (salas de aula, alojamento, grande salão), quatro torres com mirante e cristais de luz nos pisos (falta o dono testar)
- [x] Enfermaria: ter enfermos e enfermeiros mágicos. — Claude (cidades e vilas): sete leitos ocupados e dois enfermeiros que fazem a ronda, todos habitantes do mod, com conversa (falta o dono testar)

## Karamarraw — Claude (cidades e vilas) no lugar; evento sem responsável

- [ ] A ilha parece tranquila. Faltam as alucinações de Razor e o clima de horror. — Claude (horror de Karamarraw): cena no primeiro desembarque e sussurros depois (falta o dono testar)
- [ ] Não pode haver nenhum ser vivo lá. Quando o jogador pisa, um NPC é dominado e tira a própria vida, e o jogador alucina e passa por um evento. — Claude (horror de Karamarraw): animais não nascem nem ficam na ilha; um enviado é dominado e some na névoa (sem mostrar morte), depois vêm as alucinações (falta o dono testar). Exceção: o confronto de Razor na masmorra continua lá
- [x] Lojas sem vendedor e tavernas sem taverneiro de manhã (01/01, falta testar no jogo de vocês): o relógio do comércio e das rotinas estava 6 horas atrasado em relação ao do painel (ao meio-dia, a cidade achava que eram 6h).
- [x] Alfaiatarias de Flerin sem vendedor (01/01): em 7 lojas "Sedas e Linhos" o atendente era posto dentro do estoque.
- [x] Novidade (01/01, falta testar no jogo de vocês): Caderneta do Viajante, um carimbo por cidade ao abrir o balcão da taverna ou estalagem, com prêmios e a direção da próxima.
- [x] Novidade (01/01, falta testar no jogo de vocês): correio. No dia seguinte a um trabalho, um mensageiro leva a carta de agradecimento com um agrado.
- [x] Caderneta, lojas e tavernas (01/01, falta o dono testar): lojas dos bairros de fora de Jord, Nagdaar e Veroogh sem atendente; balcões de Suttbahr, Juttok e Oerr tapados por tábuas; tavernas de Nagdaar e Veroogh não carimbavam. Em capital, na primeira chegada, os atendentes levam alguns segundos para aparecer.
- [x] Novidade (01/01, falta o dono testar): **sua taverna**. Numa casa ou lote seu, ponha a Tabuleta de taverna (qualquer placa + tigela) no chão: das 11h às 23h fregueses pedem pratos, pagam em Mønters, às vezes contam boatos, e a casa ganha fama.
- [x] Missão “Abra uma taverna” (02/01, falta o dono testar a tela): em qualquer taverna, aba Taverna do balcão; o taverneiro empresta a tabuleta, o mapa aponta cada passo e servir 3 fregueses rende 20 Mønters e pão.
- [x] Vida na taverna (02/01): depois de 5 fregueses um gato se muda para a casa; com 10, um músico toca à noite (19h–22h, +1 de gorjeta); os fregueses escrevem no livro da casa (use a tabuleta no ar).
- [x] Cartas do mensageiro, Caderneta do Viajante e livro da taverna não abriam ao usar; corrigido (02/01).
- [x] Receitas da estrada (02/01): cada taverna carimbada na Caderneta (12 delas) ensina um prato novo, que os fregueses da sua taverna passam a pedir. O livro da casa mostra o que falta.
- Fregueses fixos (02/01): na sua taverna, o primeiro freguês do dia pode ser a Cartógrafa, o Pescador, a Jardineira ou o Soldado de folga (personagens do jogo, não dos livros). Cada um conta a história em 4 visitas e depois manda uma carta com presente, que chega quando você está a céu aberto.
- Pesca (02/01): cada peixe fisgado vira uma espécie da água (rio, lago, mar, gelo, pântano, deserto, Verlaaf), com tamanho e recorde no Caderno do Pescador; há lendários e prêmios. Os peixes são invenção do jogo, não dos livros.
- Hortas (02/01): nabo (frio), morango (matas), cebola (campos), pimenta (calor) e inhame (pântanos); mudas no mato do lugar ou com o mascate de Frutas e Sementes; crescem mais rápido no clima de casa; colheita gigante de vez em quando; Sopa da Horta e Torta de Morango.
