# Vida cotidiana — primeira fundação

Este documento separa o que já funciona no mod do que ainda é planejamento. Nenhum item, cultivo, receita ou costume abaixo deve ser tratado como cânone literário sem uma passagem de fonte que o confirme.

## Direção

O jogador chega a Verden como uma pessoa comum, sem dinheiro, propriedade ou profissão. Flerin é o ponto de nascimento padrão atual; a seleção de região inicial poderá ser adicionada futuramente. A experiência deve permitir construir uma vida sem exigir que o jogador siga uma campanha heroica.

## Implementado nesta etapa

- Registro de quatro trilhas independentes de atividades: agricultura, culinária, pesca e coleta.
- Experiência persistida por jogador no arquivo de dados do mundo.
- Níveis derivados da experiência, sem armazenar estado redundante.
- Colher uma cultura vanilla madura concede experiência de agricultura (3 XP); quebrar mudas, colher no Criativo ou jogar fora do mundo Verden não concede progresso.
- O painel único `/verden` apresenta o progresso das atividades e dos ofícios.
- Testes puros para progressão, independência entre habilidades, XP negativo e overflow.

## Limites intencionais

- A etapa não adiciona culturas, sementes, alimentos, receitas, estações de cozinha ou blocos novos.
- Culinária, pesca e coleta estão registradas como trilhas, mas ainda não concedem experiência.
- O ganho de XP por colheita é uma regra de gameplay, não um costume canônico dos livros.
- O sistema não concede profissão automaticamente. Habilidade e profissão são conceitos separados.
- A agricultura ainda usa as culturas padrão do Minecraft; integração com cultivos próprios e calendários sazonais exige dados confiáveis sobre regiões, clima e fontes alimentares.

## Próximos passos recomendados

1. Consolidar catálogo de alimentos, plantas, bebidas e ingredientes com referências aos trechos dos livros.
2. Implementar preparo culinário a partir de ingredientes confirmados, com receitas declarativas e estações adequadas.
3. Expandir agricultura com culturas e condições regionais somente quando sustentadas pelo cânone ou explicitamente marcadas como adaptação de gameplay.
4. Depois, integrar pesca e coleta ao mesmo modelo de dados e progressão.
5. Ligar produção, armazenamento, moradores e comércio sem criar recursos ou hábitos contraditórios com a ambientação.

## Referências literárias iniciais

- *Prelúdio e Agouro*: Hejury é descrito como vilarejo de terra fértil e clima ameno, com agricultura de frutas, verduras e legumes; a produção é enviada a Jord.
- *Prelúdio e Agouro*: há referências a pão com queijo, refeições com carnes assadas, frutas silvestres e nozes, além de turuifu (xarope de frutas vermelhas com água gaseificada, morango e amora).
- *verden.txt*: há descrições de pesca com lanças improvisadas em rios, peixes assados em gravetos, pão rústico e queijo salgado.
- *verden.txt*: a Taverna Aldiva, na Floresta Brottus, é descrita com teto de madeira coberto de musgo, paredes de madeira, pequenas janelas e lareira; o interior tem mesas e cadeiras, comida e bebidas.

As referências acima são pontos de partida, não uma lista exaustiva nem autorização para inventar receitas adicionais.


## Conteúdo canônico incorporado do VerdenSite

Fonte consultada: `Lukvi/VerdenSite/profissoes-dados.js` (catálogo `PROF_RECEITAS` e dados `PROF_FONTES.pescador`, ramo `main`).

### Espécies de peixe registradas como itens

- Peixe Jhœt
- Peixe Dėll Ænder
- Peixe Oroke
- Peixe Leverkle
- Okdre Pixinil
- Okdre Turingui
- Okdre Quinronem
- Peixe Wæralhiquintus

### Ingredientes registrados como itens

- Carne Fresca, Sal Grosso, Farinha e Água Pura
- Erva Comum, Planta Fermentável e Cogumelo Comum

### Preparos e receitas implementados

- Carne Assada — Carne Fresca + Sal Grosso
- Peixe Grelhado — Peixe Jhœt + Sal Grosso
- Sopa de Ervas — 2 Ervas Comuns + Água Pura
- Pão Rústico — 2 Farinhas + Água Pura
- Caldo de Raiz Doce — 2 Plantas Fermentáveis + Água Pura + Sal Grosso
- Ensopado de Caça — 2 Carnes Frescas + Erva Comum + Água Pura
- Torta de Peixe — Peixe Dėll Ænder + 2 Farinhas + Sal Grosso
- Banquete do Caçador — 3 Carnes Frescas + Pão Rústico + 2 Ervas Comuns
- Festim Real — Ensopado de Caça + Torta de Peixe + Pão Rústico
- Chá de Ervas — 2 Ervas Comuns + Água Pura
- Infusão de Cogumelo — 2 Cogumelos Comuns + Água Pura

Os nomes, níveis mínimos e combinações de ingredientes vêm do catálogo do VerdenSite. As duas receitas de banquete adicionadas nesta etapa também seguem exatamente as combinações publicadas nesse catálogo. Os valores de nutrição/saturação e o uso de receitas shapeless na bancada são adaptações para Minecraft, não regras literais do RPG de mesa. As texturas atuais reutilizam ícones vanilla como placeholders visuais; não representam a aparência definitiva dos itens.

### Ainda não implementado

- Fontes de obtenção no mundo para cada ingrediente e espécie de peixe.
- Banquete dos Deuses permanece registrado como item, mas sua receita aguarda a implementação de Essência Vital como ingrediente.
- Estação culinária própria (fogão, panela, forno ou fogueira com receitas compostas).
- Profissões, níveis de profissão, chance de sucesso e progressão de receitas conforme o sistema do site.
- Modelos e texturas autorais dos itens.
- Conferência da lista de peixes e dos seus habitats contra a fonte de pescaria completa; não atribuir espécies a rios, lagos ou mares por suposição.


## Primeira coleta no mundo

- Quebrar flora vanilla reconhecida concede apenas experiência de Coleta.
- A atividade não gera automaticamente Erva Comum, Cogumelo Comum, Planta Fermentável ou qualquer outro ingrediente canônico.
- A obtenção de ingredientes dependerá de fontes botânicas, espécies e regiões confirmadas no cânone ou explicitamente identificadas como adaptação.

## Revisão de fidelidade — coleta

Foi removida a geração automática de Erva Comum, Cogumelo Comum e Planta Fermentável a partir de flores, gramíneas, cogumelos vanilla e arbustos de frutas do Minecraft. Essa associação não estava comprovada por fonte de Verden. A experiência de Coleta permanece como uma métrica provisória de atividade, mas os itens canônicos aguardam fontes botânicas e geográficas confirmadas.


## Receitas de progressão culinária adicionadas

Foram acrescentados dois preparos de nível mais alto, mantendo a cadeia de ingredientes do catálogo:
- Banquete do Caçador (cozinheiro, nível mínimo 7): 3 Carnes Frescas, 1 Pão Rústico e 2 Ervas Comuns.
- Festim Real (cozinheiro, nível mínimo 10): 1 Ensopado de Caça, 1 Torta de Peixe e 1 Pão Rústico.

Os itens estão registrados e as receitas estão disponíveis na bancada vanilla nesta fase técnica. Os níveis mínimos do RPG ainda não são impostos pelo Minecraft; a bancada dedicada e o sistema de profissões devem assumir esse controle numa etapa posterior.


## Catálogo de ofícios consultado no VerdenSite

O painel único ganhou uma aba informativa **Ofícios**, com os dez ofícios identificados no catálogo atual de `profissoes-dados.js`:
- Lenhador
- Caçador
- Herborista
- Minerador
- Pescador
- Ferreiro
- Cozinheiro
- Escriba
- Joalheiro
- Alquimista

A aba é um catálogo de referência, não uma seleção de profissão: o personagem continua começando sem profissão, conforme a proposta de jogo. Os quatro indicadores de atividade já existentes (Agricultura, Culinária, Pesca e Coleta) não foram renomeados artificialmente como profissões, pois são conceitos diferentes no projeto.

### Receita final da cadeia de banquetes

- Banquete dos Deuses — Festim Real + Essência Vital + 2 Carnes Frescas (cozinheiro, nível mínimo 13, chance-base 50% no RPG).

A receita foi cadastrada na bancada vanilla como ponte técnica. Ainda não aplica o requisito de nível nem a chance de sucesso do sistema de profissões. Isso exige uma estação de ofício e uma camada de crafting controlada pelo servidor; não deve ser simulado com XP genérico.


## Progressão inicial dos ofícios

A aba **Ofícios** agora exibe nível e experiência individual para os dez ofícios. O progresso é persistido por jogador no mundo e não exige escolher uma profissão única: o personagem pode desenvolver diferentes aptidões ao longo da vida.

Nesta primeira integração, ações já ligadas de forma segura ao mundo concedem progresso:
- Cortar troncos concede experiência de Lenhador.
- Minerar blocos de minério concede experiência de Minerador.
- Abater coelhos concede 10 XP de Caçador e abater lobos não domesticados concede 30 XP, conforme os valores de XP do catálogo `PROF_FONTES`; lobos domesticados não contam.

Os valores de XP por ação e a curva de níveis são parâmetros provisórios de gameplay do mod; não são apresentados como regras do RPG. Os demais ofícios permanecem visíveis, mas ainda não recebem XP até que suas ações, materiais e estações sejam integrados corretamente. Em particular, não atribuir XP de Caçador a abates vanilla nem XP de Pescador a qualquer captura sem cruzar espécies e regras com o catálogo.

A persistência usa um estado separado do progresso das atividades, preservando a distinção entre **atividade cotidiana** e **profissão**. A implementação não concede profissão inicial nem altera a ficha inicial sem dinheiro e propriedade.


## Sistemas futuros: moradia, propriedade e crime

A visão de longo prazo para o mod inclui dois sistemas conectados à simulação social. Eles ainda não estão implementados e não devem ser confundidos com funcionalidades já disponíveis.

### Moradia e propriedade

- Compra de lotes e imóveis em cidades, vilas e assentamentos.
- Terrenos vazios poderão permitir construção e expansão; casas prontas poderão ser compradas conforme disponibilidade.
- Propriedade persistente vinculada ao personagem, com proteção contra ocupação ou alteração não autorizada.
- Integração futura com decoração, armazenamento, descanso, cozinha, agricultura doméstica, aluguel e hospedagem.
- Regras, valores, impostos e disponibilidade deverão variar conforme cada localidade, sem inventar economia canônica antes de consultar as fontes.

### Crime, autoridades e reputação

- Ações criminosas deverão ser reconhecidas por regras claras e configuráveis, com gravidade proporcional.
- Testemunhas, denúncias e evidências serão a base para a reação das autoridades; guardas não terão conhecimento onisciente.
- Respostas possíveis incluem investigação, abordagem, perseguição, prisão, multa ou outras sanções coerentes com a localidade.
- Honra será uma medida da conduta do personagem; reputação refletirá como pessoas e comunidades o percebem.
- A reputação deverá ser contextual e regional, podendo variar entre cidades, vilas, facções e NPCs.
- O sistema deverá prever consequências sociais, como desconfiança, preços diferentes, recusa de serviços e reconhecimento por autoridades.

### Dependências

1. Economia e carteira persistente, com fontes e usos claros para o dinheiro.
2. Dados de localidades, lotes, edifícios, donos e limites de construção.
3. Sistema de moradores, testemunhas, relações e memória de acontecimentos.
4. Autoridades locais, jurisdição, leis e procedimentos de prisão.
5. Persistência e interface integradas ao painel único `/verden`.

Esses sistemas são metas futuras. Os valores de honra, reputação, preços, penas e regras locais precisam de definição própria e, quando aplicável, validação no material canônico de Verden.


### Integração inicial da caça

A primeira ligação do ofício Caçador usa apenas duas fontes identificadas nominalmente no catálogo do VerdenSite:
- Coelho: 10 XP.
- Lobo: 30 XP.

No Minecraft, coelhos e lobos não domesticados são usados como correspondências técnicas para essas fontes. O evento não cria drops novos nem concede XP por matar outras criaturas. Essa correspondência de entidades é uma adaptação para o jogo; os valores de XP vêm do catálogo. A caça de outras espécies aguardará entidades e fontes adequadas no mundo de Verden.
