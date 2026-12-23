# Simulador de vida (v0.2)

## Comandos
`/verden personagem` · `/verden personagem refazer` (cheats) · `/verden data` · `/verden lugares` · `/verden moradores`. Clique num morador para ver o que ele está fazendo.

## Estrutura
- `core/sim/`: calendário, personagem, lugares, habitantes e rotinas (Java puro, testado por `SimChecks`).
- `sim/`: persistência no mundo, rede, criação de personagem, corpos dos habitantes.
- `client/`: tela de criação.
- Dados: `resources/verden_world/sim/*.txt`. Arquivos `config/verden_world/places.txt` e `residents.txt` acrescentam ou substituem. Ajustes em `config/verden_world.properties`.

## Decisões provisórias (para revisar)
- Meses numerados, 30 dias, 12 meses; o ano 1 é o do começo do mundo. A data segue o relógio do Minecraft (`/time set` a altera).
- Habitantes são aldeões, sem comércio e invulneráveis, identificados pela função; não são personagens dos livros.
- Pele, cabelo e olhos são salvos mas ainda não aparecem no boneco. Altura muda a escala; as roupas são peças de couro tingidas (dão a proteção do couro).
- Todas as posições dentro de Flerin são provisórias. Só Lóros tem direção canônica (extremo oeste). Ainda não há construções nem estradas.
- A descrição de Flerin usada veio de um resumo enviado pelo autor; conferir com os livros.
