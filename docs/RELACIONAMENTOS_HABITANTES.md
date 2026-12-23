# Vínculos com habitantes

## Estado atual

Os vínculos entre jogador e morador são individuais, persistidos por UUID e avançam no máximo uma vez por dia de Verden quando há conversa ou ajuda. Os marcos de afinidade 5 e 10 são progressão original de gameplay; não descrevem relações canônicas dos livros.

## Progressão social

- Primeiro encontro com um residente próprio: +8 XP de Socialização.
- Uma nova interação em outro dia de Verden: +2 XP.
- Conversas ou ajudas repetidas no mesmo dia: sem recompensa adicional.
- Conversar e compartilhar alimento utilizam o mesmo registro persistente, evitando recompensas duplicadas.
- A regra fica isolada em `ResidentSocialRewardPolicy` e coberta por `ResidentSocialRewardPolicyChecks`.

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
