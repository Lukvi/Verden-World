# Simulador de vida (v0.3)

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
- Todas as posições dentro de Flerin são provisórias. Só Lóros tem direção canônica (extremo oeste). As construções e estradas estão descritas abaixo.
- A descrição de Flerin usada veio de um resumo enviado pelo autor; conferir com os livros.

## Flerin construída (v0.3)
- Época: Flerin sob a Rainha Lena (decisão do autor).
- `core/sim/Town.java`: ruas (os próprios trajetos dos habitantes), 12 casas em Khemi, 30 em Lóros (algumas sobrepostas), Cervo de Bronze, feira, Câmara de Arenito, zigurate com praça-oásis e portão do deserto.
- Materiais e aparência seguem a descrição enviada; a planta, os tamanhos e os interiores são provisórios.
- Só aparece em áreas ainda não geradas (use um mundo novo).

## Flerin 20 × 20 km (v0.4)
- `core/sim/City.java`: cinco distritos, ruas, casas, muralhas (portões norte, oeste, leste), estrada até a costa e porto. Gerado por chunk.
- Decisões: o mapa não muda de escala, então o reino não terá os 235.956 km²; capital do tamanho do Plano Piloto; posições e planta provisórias; Akhen a leste.
- Só os distritos centrais e Lóros têm habitantes; a maioria das casas está vazia.
