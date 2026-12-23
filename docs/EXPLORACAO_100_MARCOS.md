# 100 novos marcos de exploração de Verden

Esta expansão acrescenta 100 pontos secundários de descoberta ao sistema já existente. Somados aos 50 marcos originais, o mapa passa a oferecer 150 descobertas persistentes. Cada marco é ativado ao chegar a até 112 blocos do ponto, concede itens de suprimento e experiência de Exploração, e só recompensa cada jogador uma vez.

**Natureza do conteúdo:** os nomes destes marcos, seus deslocamentos e recompensas são adaptações de gameplay para Minecraft. Eles não afirmam que tais construções ou acontecimentos aparecem nos livros. Os pontos são ancorados em localidades existentes nos dados cartográficos; não alteram terreno, rios, estruturas ou worldgen.

## Jord

1. Acampamento dos Cartógrafos
2. Marco da Estrada Sul
3. Posto de Vigília das Muralhas
4. Cisterna Antiga
5. Horta Abandonada
6. Pedreira dos Artesãos
7. Santuário da Estrada
8. Ponte dos Carreiros
9. Mirante do Sul
10. Entreposto de Carga

## Nagdaar

1. Posto dos Batedores
2. Ruínas da Guarnição
3. Forja Esquecida
4. Trilha dos Corvos
5. Acampamento dos Lenhadores
6. Altar de Pedra
7. Torre de Sinalização
8. Abrigo do Vigia
9. Mina Superficial
10. Passagem da Fronteira

## Flerin

1. Pomar da Colina
2. Cabana do Apicultor
3. Moinho dos Campos
4. Ponte de Arenito
5. Acampamento dos Viajantes
6. Jardim de Ervas
7. Pedra dos Encontros
8. Depósito de Carroças
9. Observatório Rural
10. Fonte da Trilha

## Veroogh

1. Mirante de Mármore
2. Jardim das Colunas
3. Arquivo dos Mensageiros
4. Fonte dos Viajantes
5. Pavilhão dos Artesãos
6. Escadaria Antiga
7. Posto dos Guardas
8. Jardim de Lanternas
9. Trilha das Neves
10. Refúgio dos Escribas

## Montainezz

1. Abrigo dos Alpinistas
2. Ponte de Gelo
3. Mirante das Nuvens
4. Capela da Montanha
5. Cabana dos Pastores
6. Mina de Cristal
7. Trilha dos Pinheiros
8. Posto de Sinal
9. Caverna de Abrigo
10. Jardim de Inverno

## Maariz

1. Cais das Redes
2. Acampamento dos Navegantes
3. Farol das Correntes
4. Armazém Salino
5. Enseada dos Desterrados
6. Naufrágio Raso
7. Gruta das Marés
8. Mirante dos Navegantes
9. Posto de Pesca
10. Santuário Costeiro

## Karamarraw

1. Círculo de Pedras
2. Acampamento Abandonado
3. Árvore Torcida
4. Fenda Sombria
5. Altar Deteriorado
6. Trilha das Cinzas
7. Cripta sem Nome
8. Poço Esquecido
9. Vigia das Brumas
10. Monólito Quebrado

## Torre de Merlim

1. Círculo de Estudo
2. Observatório Arcano
3. Arquivo dos Aprendizes
4. Jardim de Fungos
5. Sala dos Mapas
6. Pedra de Foco
7. Refúgio do Copista
8. Escada Oculta
9. Fonte de Cristal
10. Mirante das Estrelas

## Koold

1. Posto dos Trapistas
2. Abrigo da Geada
3. Ponte dos Glaciares
4. Caverna dos Cristais
5. Marco da Tundra
6. Cabana dos Caçadores
7. Bosque de Coníferas
8. Acampamento de Expedição
9. Posto de Observação
10. Mina de Gelo

## Yettus

1. Oásis dos Viajantes
2. Acampamento das Dunas
3. Ruínas de Arenito
4. Posto dos Caravaneiros
5. Fonte Soterrada
6. Trilha das Pedras Quentes
7. Abrigo dos Mercadores
8. Mirante das Tempestades
9. Jardim Resistente
10. Marco do Extremo Leste
## Regras de implementação

- Os marcos utilizam identificadores próprios e a persistência de pedidos já existente, sem limite de máscara de bits.
- A detecção ocorre apenas no mundo gerado por `VerdenChunkGenerator`, para jogadores vivos que não estejam no modo Criativo ou Espectador.
- As recompensas usam itens existentes, são entregues ao inventário ou deixadas no chão se ele estiver cheio.
- Cada marco concede de 18 a 30 pontos de experiência de Exploração.
- Os pontos ficam entre 320 e 640 blocos de sua localidade-âncora, afastados do raio dos marcos originais.
