# Banco de prosa

Conversas, histórias, romance, encargos e arcos. **Mire num morador adulto e aperte `,`** (configurável em Controles).
A conversa de sempre (clique direito) continua igual. Amizade, laços e marcos são os mesmos.

## O que há além dos assuntos
- **Menu normal**: opção "✦ Prosa e aventuras" (ou a tecla `,`).
- **Diário**: "✦ Meu diário" lista o que está em aberto, com quem, onde e quantos itens faltam.
- **Memória**: cumprimentos mudam com amizade, laço, hora, chuva e feitos; outros moradores comentam os arcos.
- **Conversas a três** (`roda`): com dois adultos próximos, eles discordam e você escolhe um lado (`lado=A|B|AB`,
  `&` é a fala do segundo). Os cumprimentos lembram quem foi apoiado ou contrariado.
- **Chamados** (`chamado`): entrega pendente, namoro, lado tomado ou amizade fazem o morador falar primeiro.
  Agachado, ninguém chama. No máximo um a cada 45 s; o mesmo morador só repete após 8 min.
- **Lembranças** (`lembranca`): algumas respostas viram a marca `disse.<assunto>.<1-4>`; um dia depois o mesmo morador
  retoma o assunto. Só se grava o que alguma lembrança usa.
- **Tramas** (`tramas.prosa`, `ostrel.prosa`): Jord, Geerd, Villaes e o vilão Ostrel, com dilema e epílogos
  diferentes. Personagens originais, fora da trama dos livros. `ProsaChecks` joga três caminhos.
- **Boatos**: arco concluído entra no `GossipService`.
- **Enigmas** com prêmio único e o arco final **A mesa comprida**, liberado pelos cinco arcos.
- `ProsaChecks` joga os arcos até o fim e falha se algum ficar sem saída.

## Onde escrever
`src/main/resources/verden_world/prosa/*.prosa`. Texto puro; nenhum Java é preciso para acrescentar conteúdo.

```
== id | Rótulo do botão          assunto: uma fala por temperamento
@ lugar=jord noite                condições (todas precisam valer)
CORAJOSO: ...                     CORAJOSO CAUTELOSO GENTIL RANZINZA CURIOSO BRINCALHAO
> resposta :: réplica :: +2       quatro respostas

## id | historia|romance|encargo|arco | Título      cena ramificada
@ amizade=10 temp=GENTIL
: fala do morador
> escolha -> nó +2 !marca !-apaga tirar=verden_world:pao_rustico*3 dar=verden_world:oat_cookies*2 monters=10 xp=20 adiar
# nó
: fala
```
`-> fim` encerra. `adiar` encerra sem marcar a cena como feita.

Condições: `temp=` `lugar=` `laco=` `amizade=` `noite` `dia` `chuva` `seco` `romance` `requer=` `sem=`
`mesmo=` (o morador que pôs a marca) `outro=` `dias=marca:N`.

## Regras
- Romance: só quem `RelationshipService.romanceable` aceita (nunca crianças nem a corte) e nunca com quem já tem par.
- Cenas acontecem uma vez; encargos e o cotidiano do casal voltam após 3 dias.
- Assuntos dão no máximo 6 pontos de amizade por morador por dia.
- Rótulos e escolhas: até 36 letras. `ProsaChecks` (em `tools/run_checks.sh`) barra o que estiver quebrado.

## Itens
Missões e recompensas usam **só itens do mod** (`ProsaChecks` barra vanilla). Os novos saem de
`tools/arte/prosa_itens.py` e têm receita; a flor de Lúnia só vem pela missão.

## Cânone
Cenários, deuses (Sne, Natur, Casthiel, Lys), lugares, criaturas e a Flor de Lúnia vêm dos livros. **As falas, missões
e histórias são criação de gameplay**, sem personagens nomeados e sem acontecimentos da trama. Adaptações: a Lúnia
é um item próprio (`verden_world:flor_de_lunia`), e o chá da vizinha é invenção (nos livros a flor serve à cura dos licantropos).

## Ainda não validado
Testar no cliente: tamanho dos botões em telas pequenas e o ritmo das recompensas.
