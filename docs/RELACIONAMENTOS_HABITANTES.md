# Vínculos com habitantes

## Estado atual

Os vínculos entre jogador e morador são individuais, persistidos por UUID e avançam no máximo uma vez por dia de Verden quando há conversa ou ajuda. Os marcos de afinidade 5 e 10 são progressão original de gameplay; não descrevem relações canônicas dos livros.

## Progressão social

- Primeiro encontro com um residente próprio: +8 XP de Socialização.
- Uma nova interação em outro dia de Verden: +2 XP.
- Conversas ou ajudas repetidas no mesmo dia: sem recompensa adicional.
- Conversar, compartilhar alimento e ser reconhecido por uma contribuição comunitária utilizam o mesmo registro persistente e a mesma concessão de XP social, evitando recompensas duplicadas.
- A regra fica isolada em `ResidentSocialRewardPolicy` e coberta por `ResidentSocialRewardPolicyChecks`.

A conclusão de pedidos comunitários também pode fortalecer os vínculos com residentes próximos: a contribuição é reconhecida uma vez por dia e usa o mesmo caminho de interação, incluindo os marcos e a reputação regional.

A recompensa é uma adaptação de progressão de gameplay; os valores não representam uma regra dos livros.

## Consequência de gameplay: cuidado comunitário

A ajuda a um residente ferido continua exigindo alimento válido e consome uma unidade do item (exceto no Criativo). A afinidade melhora discretamente a eficácia desse cuidado:

| Afinidade | Bônus de cura |
|---:|---:|
| 0–4 | +0 |
| 5–9 | +1 |
| 10 ou mais | +2 |

O bônus é aplicado no servidor, não concede alimento nem cura gratuita e tem limite fixo. A mensagem de agradecimento também reconhece quando o vínculo já é próximo.

## Fronteira canônica

Esses limiares, bônus e mensagens são adaptações de gameplay para os habitantes originais do mod. Não alteram biografias, relações ou capacidades de personagens estabelecidos em *Prelúdio* e *Agouro*.

## Reputação regional por vínculo

Ao cruzar um novo marco de afinidade (5, 10, 25, 50 ou 100), o jogador também recebe reputação na região onde o residente está localizado. Os ganhos são, respectivamente, +1, +1, +2, +2 e +3 pontos, limitados pelo teto de 100 já aplicado pelo sistema regional. O prêmio é disparado somente no cruzamento do marco, não a cada conversa, ajuda ou visita. A reputação é individual por jogador e região e continua influenciando as condições comerciais já existentes.

Esses valores e a ligação entre amizade e confiança comercial são adaptações de gameplay; não estabelecem regras sociais ou econômicas canônicas de *Prelúdio* e *Agouro*.
