# Plano de 500 melhorias concretas — Verden-World

Este backlog contém **500 entregas distintas e rastreáveis**. Não significa que 500 funcionalidades já estejam implementadas: somente itens marcados `[x]` foram efetivamente concluídos. Cada item pendente exige código, integração e validação antes de ser marcado.

## Regras de execução

- *Prelúdio* e *Agouro* são a referência de cânone. Qualquer mecânica nova é identificada como adaptação de gameplay.
- Prioridade visual: mundo, arquitetura, interfaces, magia e sensação de mundo vivo.
- Não sobrescrever construções, não forçar carregamento de chunks e não fazer merge do PR #6.
- Não declarar build ou teste de cliente aprovado sem evidência correspondente.
- Atualizar o estado com commits e testes a cada lote.

## Estado

- **500** entregas rastreadas.
- **7** implementadas: multidão 3D com cinco skins visuais, passeios limitados, gestos sociais, proteção e limpeza por jogador.
- **495** pendentes.

## 01 · Introdução cinematográfica

### Multidão 3D da rua
- [x] **001.** Multidão 3D da rua — Gerar 14 figurantes 3D reais distribuídos pelas duas calçadas da abertura.
- [x] **002.** Multidão 3D da rua — Distribuir a multidão em 14 posições determinísticas, com slots sem duplicação.
- [x] **003.** Multidão 3D da rua — Vincular cada figurante ao UUID do jogador que possui a cena.
- [x] **004.** Multidão 3D da rua — Permitir passeios curtos e limitados à calçada, com olhares sociais.
- [x] **005.** Multidão 3D da rua — Remover a multidão ao concluir, pular ou reiniciar a introdução.

### Câmera da rua
- [ ] **006.** Câmera da rua — Refinar composição e linguagem visual própria deste elemento.
- [ ] **007.** Câmera da rua — Adicionar animações e reações contextuais específicas.
- [ ] **008.** Câmera da rua — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **009.** Câmera da rua — Persistir estado individual e recuperar após reconexão.
- [ ] **010.** Câmera da rua — Cobrir falhas, limpeza e regressões com testes.

### Protagonista
- [ ] **011.** Protagonista — Refinar composição e linguagem visual própria deste elemento.
- [ ] **012.** Protagonista — Adicionar animações e reações contextuais específicas.
- [ ] **013.** Protagonista — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **014.** Protagonista — Persistir estado individual e recuperar após reconexão.
- [ ] **015.** Protagonista — Cobrir falhas, limpeza e regressões com testes.

### Veículos da abertura
- [ ] **016.** Veículos da abertura — Refinar composição e linguagem visual própria deste elemento.
- [ ] **017.** Veículos da abertura — Adicionar animações e reações contextuais específicas.
- [ ] **018.** Veículos da abertura — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **019.** Veículos da abertura — Persistir estado individual e recuperar após reconexão.
- [ ] **020.** Veículos da abertura — Cobrir falhas, limpeza e regressões com testes.

### Lys no salão
- [ ] **021.** Lys no salão — Refinar composição e linguagem visual própria deste elemento.
- [ ] **022.** Lys no salão — Adicionar animações e reações contextuais específicas.
- [ ] **023.** Lys no salão — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **024.** Lys no salão — Persistir estado individual e recuperar após reconexão.
- [ ] **025.** Lys no salão — Cobrir falhas, limpeza e regressões com testes.

### Iluminação cinematográfica
- [ ] **026.** Iluminação cinematográfica — Refinar composição e linguagem visual própria deste elemento.
- [ ] **027.** Iluminação cinematográfica — Adicionar animações e reações contextuais específicas.
- [ ] **028.** Iluminação cinematográfica — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **029.** Iluminação cinematográfica — Persistir estado individual e recuperar após reconexão.
- [ ] **030.** Iluminação cinematográfica — Cobrir falhas, limpeza e regressões com testes.

### Áudio e trilha
- [ ] **031.** Áudio e trilha — Refinar composição e linguagem visual própria deste elemento.
- [ ] **032.** Áudio e trilha — Adicionar animações e reações contextuais específicas.
- [ ] **033.** Áudio e trilha — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **034.** Áudio e trilha — Persistir estado individual e recuperar após reconexão.
- [ ] **035.** Áudio e trilha — Cobrir falhas, limpeza e regressões com testes.

### Transições entre cenas
- [ ] **036.** Transições entre cenas — Refinar composição e linguagem visual própria deste elemento.
- [ ] **037.** Transições entre cenas — Adicionar animações e reações contextuais específicas.
- [ ] **038.** Transições entre cenas — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **039.** Transições entre cenas — Persistir estado individual e recuperar após reconexão.
- [ ] **040.** Transições entre cenas — Cobrir falhas, limpeza e regressões com testes.

### Diálogo e escolhas
- [ ] **041.** Diálogo e escolhas — Refinar composição e linguagem visual própria deste elemento.
- [ ] **042.** Diálogo e escolhas — Adicionar animações e reações contextuais específicas.
- [ ] **043.** Diálogo e escolhas — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **044.** Diálogo e escolhas — Persistir estado individual e recuperar após reconexão.
- [ ] **045.** Diálogo e escolhas — Cobrir falhas, limpeza e regressões com testes.

### Acessibilidade da introdução
- [ ] **046.** Acessibilidade da introdução — Refinar composição e linguagem visual própria deste elemento.
- [ ] **047.** Acessibilidade da introdução — Adicionar animações e reações contextuais específicas.
- [ ] **048.** Acessibilidade da introdução — Sincronizar com câmera, diálogo e tempo da cena.
- [ ] **049.** Acessibilidade da introdução — Persistir estado individual e recuperar após reconexão.
- [ ] **050.** Acessibilidade da introdução — Cobrir falhas, limpeza e regressões com testes.

## 02 · Rua movimentada e vida urbana

### Calçadas e travessias
- [ ] **051.** Calçadas e travessias — Definir geometria, colisão e continuidade do espaço.
- [ ] **052.** Calçadas e travessias — Adicionar variação visual e comportamento reconhecível.
- [ ] **053.** Calçadas e travessias — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **054.** Calçadas e travessias — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **055.** Calçadas e travessias — Validar desempenho, acessibilidade e limpeza do cenário.

### Pedestres e grupos
- [x] **056.** Pedestres e grupos — Definir geometria, colisão e continuidade do espaço.
- [ ] **057.** Pedestres e grupos — Adicionar variação visual e comportamento reconhecível.
- [ ] **058.** Pedestres e grupos — Conectar o elemento a rotas, horários e atividades próximas.
- [x] **059.** Pedestres e grupos — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **060.** Pedestres e grupos — Validar desempenho, acessibilidade e limpeza do cenário.

### Vitrines e fachadas comerciais
- [ ] **061.** Vitrines e fachadas comerciais — Definir geometria, colisão e continuidade do espaço.
- [ ] **062.** Vitrines e fachadas comerciais — Adicionar variação visual e comportamento reconhecível.
- [ ] **063.** Vitrines e fachadas comerciais — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **064.** Vitrines e fachadas comerciais — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **065.** Vitrines e fachadas comerciais — Validar desempenho, acessibilidade e limpeza do cenário.

### Tráfego urbano
- [ ] **066.** Tráfego urbano — Definir geometria, colisão e continuidade do espaço.
- [ ] **067.** Tráfego urbano — Adicionar variação visual e comportamento reconhecível.
- [ ] **068.** Tráfego urbano — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **069.** Tráfego urbano — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **070.** Tráfego urbano — Validar desempenho, acessibilidade e limpeza do cenário.

### Pontos de encontro
- [ ] **071.** Pontos de encontro — Definir geometria, colisão e continuidade do espaço.
- [ ] **072.** Pontos de encontro — Adicionar variação visual e comportamento reconhecível.
- [ ] **073.** Pontos de encontro — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **074.** Pontos de encontro — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **075.** Pontos de encontro — Validar desempenho, acessibilidade e limpeza do cenário.

### Bancos, mesas e mobiliário
- [ ] **076.** Bancos, mesas e mobiliário — Definir geometria, colisão e continuidade do espaço.
- [ ] **077.** Bancos, mesas e mobiliário — Adicionar variação visual e comportamento reconhecível.
- [ ] **078.** Bancos, mesas e mobiliário — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **079.** Bancos, mesas e mobiliário — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **080.** Bancos, mesas e mobiliário — Validar desempenho, acessibilidade e limpeza do cenário.

### Iluminação pública
- [ ] **081.** Iluminação pública — Definir geometria, colisão e continuidade do espaço.
- [ ] **082.** Iluminação pública — Adicionar variação visual e comportamento reconhecível.
- [ ] **083.** Iluminação pública — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **084.** Iluminação pública — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **085.** Iluminação pública — Validar desempenho, acessibilidade e limpeza do cenário.

### Placas e orientação
- [ ] **086.** Placas e orientação — Definir geometria, colisão e continuidade do espaço.
- [ ] **087.** Placas e orientação — Adicionar variação visual e comportamento reconhecível.
- [ ] **088.** Placas e orientação — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **089.** Placas e orientação — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **090.** Placas e orientação — Validar desempenho, acessibilidade e limpeza do cenário.

### Clima e ambiente
- [ ] **091.** Clima e ambiente — Definir geometria, colisão e continuidade do espaço.
- [ ] **092.** Clima e ambiente — Adicionar variação visual e comportamento reconhecível.
- [ ] **093.** Clima e ambiente — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **094.** Clima e ambiente — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **095.** Clima e ambiente — Validar desempenho, acessibilidade e limpeza do cenário.

### Pequenos detalhes urbanos
- [ ] **096.** Pequenos detalhes urbanos — Definir geometria, colisão e continuidade do espaço.
- [ ] **097.** Pequenos detalhes urbanos — Adicionar variação visual e comportamento reconhecível.
- [ ] **098.** Pequenos detalhes urbanos — Conectar o elemento a rotas, horários e atividades próximas.
- [ ] **099.** Pequenos detalhes urbanos — Evitar bloqueios, duplicação e conflitos de ocupação.
- [ ] **100.** Pequenos detalhes urbanos — Validar desempenho, acessibilidade e limpeza do cenário.

## 03 · NPCs e simulação social

### Identidade e aparência
- [ ] **101.** Identidade e aparência — Expandir dados e variações sem criar fatos canônicos.
- [ ] **102.** Identidade e aparência — Adicionar comportamento autônomo com limites claros.
- [ ] **103.** Identidade e aparência — Integrar persistência, relações e sistemas já existentes.
- [ ] **104.** Identidade e aparência — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **105.** Identidade e aparência — Criar testes para horários, reconexão e multiplayer.

### Rotinas diárias
- [ ] **106.** Rotinas diárias — Expandir dados e variações sem criar fatos canônicos.
- [ ] **107.** Rotinas diárias — Adicionar comportamento autônomo com limites claros.
- [ ] **108.** Rotinas diárias — Integrar persistência, relações e sistemas já existentes.
- [ ] **109.** Rotinas diárias — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **110.** Rotinas diárias — Criar testes para horários, reconexão e multiplayer.

### Navegação e destinos
- [ ] **111.** Navegação e destinos — Expandir dados e variações sem criar fatos canônicos.
- [ ] **112.** Navegação e destinos — Adicionar comportamento autônomo com limites claros.
- [ ] **113.** Navegação e destinos — Integrar persistência, relações e sistemas já existentes.
- [ ] **114.** Navegação e destinos — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **115.** Navegação e destinos — Criar testes para horários, reconexão e multiplayer.

### Conversas e memória
- [ ] **116.** Conversas e memória — Expandir dados e variações sem criar fatos canônicos.
- [ ] **117.** Conversas e memória — Adicionar comportamento autônomo com limites claros.
- [ ] **118.** Conversas e memória — Integrar persistência, relações e sistemas já existentes.
- [ ] **119.** Conversas e memória — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **120.** Conversas e memória — Criar testes para horários, reconexão e multiplayer.

### Relações entre moradores
- [ ] **121.** Relações entre moradores — Expandir dados e variações sem criar fatos canônicos.
- [ ] **122.** Relações entre moradores — Adicionar comportamento autônomo com limites claros.
- [ ] **123.** Relações entre moradores — Integrar persistência, relações e sistemas já existentes.
- [ ] **124.** Relações entre moradores — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **125.** Relações entre moradores — Criar testes para horários, reconexão e multiplayer.

### Casas e famílias
- [ ] **126.** Casas e famílias — Expandir dados e variações sem criar fatos canônicos.
- [ ] **127.** Casas e famílias — Adicionar comportamento autônomo com limites claros.
- [ ] **128.** Casas e famílias — Integrar persistência, relações e sistemas já existentes.
- [ ] **129.** Casas e famílias — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **130.** Casas e famílias — Criar testes para horários, reconexão e multiplayer.

### Comerciantes
- [ ] **131.** Comerciantes — Expandir dados e variações sem criar fatos canônicos.
- [ ] **132.** Comerciantes — Adicionar comportamento autônomo com limites claros.
- [ ] **133.** Comerciantes — Integrar persistência, relações e sistemas já existentes.
- [ ] **134.** Comerciantes — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **135.** Comerciantes — Criar testes para horários, reconexão e multiplayer.

### Trabalhadores e oficinas
- [ ] **136.** Trabalhadores e oficinas — Expandir dados e variações sem criar fatos canônicos.
- [ ] **137.** Trabalhadores e oficinas — Adicionar comportamento autônomo com limites claros.
- [ ] **138.** Trabalhadores e oficinas — Integrar persistência, relações e sistemas já existentes.
- [ ] **139.** Trabalhadores e oficinas — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **140.** Trabalhadores e oficinas — Criar testes para horários, reconexão e multiplayer.

### Viajantes
- [ ] **141.** Viajantes — Expandir dados e variações sem criar fatos canônicos.
- [ ] **142.** Viajantes — Adicionar comportamento autônomo com limites claros.
- [ ] **143.** Viajantes — Integrar persistência, relações e sistemas já existentes.
- [ ] **144.** Viajantes — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **145.** Viajantes — Criar testes para horários, reconexão e multiplayer.

### População e densidade
- [ ] **146.** População e densidade — Expandir dados e variações sem criar fatos canônicos.
- [ ] **147.** População e densidade — Adicionar comportamento autônomo com limites claros.
- [ ] **148.** População e densidade — Integrar persistência, relações e sistemas já existentes.
- [ ] **149.** População e densidade — Evitar duplicação, estados presos e rotas impossíveis.
- [ ] **150.** População e densidade — Criar testes para horários, reconexão e multiplayer.

## 04 · Arquitetura e construção do mundo

### Bairros de Flerin
- [ ] **151.** Bairros de Flerin — Definir proporção, silhueta e leitura à distância.
- [ ] **152.** Bairros de Flerin — Adicionar detalhes, materiais e transições coerentes.
- [ ] **153.** Bairros de Flerin — Conectar espaços a ruas, interiores e navegação.
- [ ] **154.** Bairros de Flerin — Evitar repetição, vazios e construções inacessíveis.
- [ ] **155.** Bairros de Flerin — Validar escala, terreno, hidrologia e referências canônicas.

### Malha de ruas
- [ ] **156.** Malha de ruas — Definir proporção, silhueta e leitura à distância.
- [ ] **157.** Malha de ruas — Adicionar detalhes, materiais e transições coerentes.
- [ ] **158.** Malha de ruas — Conectar espaços a ruas, interiores e navegação.
- [ ] **159.** Malha de ruas — Evitar repetição, vazios e construções inacessíveis.
- [ ] **160.** Malha de ruas — Validar escala, terreno, hidrologia e referências canônicas.

### Fachadas e volumetria
- [ ] **161.** Fachadas e volumetria — Definir proporção, silhueta e leitura à distância.
- [ ] **162.** Fachadas e volumetria — Adicionar detalhes, materiais e transições coerentes.
- [ ] **163.** Fachadas e volumetria — Conectar espaços a ruas, interiores e navegação.
- [ ] **164.** Fachadas e volumetria — Evitar repetição, vazios e construções inacessíveis.
- [ ] **165.** Fachadas e volumetria — Validar escala, terreno, hidrologia e referências canônicas.

### Telhados e coberturas
- [ ] **166.** Telhados e coberturas — Definir proporção, silhueta e leitura à distância.
- [ ] **167.** Telhados e coberturas — Adicionar detalhes, materiais e transições coerentes.
- [ ] **168.** Telhados e coberturas — Conectar espaços a ruas, interiores e navegação.
- [ ] **169.** Telhados e coberturas — Evitar repetição, vazios e construções inacessíveis.
- [ ] **170.** Telhados e coberturas — Validar escala, terreno, hidrologia e referências canônicas.

### Interiores residenciais
- [ ] **171.** Interiores residenciais — Definir proporção, silhueta e leitura à distância.
- [ ] **172.** Interiores residenciais — Adicionar detalhes, materiais e transições coerentes.
- [ ] **173.** Interiores residenciais — Conectar espaços a ruas, interiores e navegação.
- [ ] **174.** Interiores residenciais — Evitar repetição, vazios e construções inacessíveis.
- [ ] **175.** Interiores residenciais — Validar escala, terreno, hidrologia e referências canônicas.

### Praças e largos
- [ ] **176.** Praças e largos — Definir proporção, silhueta e leitura à distância.
- [ ] **177.** Praças e largos — Adicionar detalhes, materiais e transições coerentes.
- [ ] **178.** Praças e largos — Conectar espaços a ruas, interiores e navegação.
- [ ] **179.** Praças e largos — Evitar repetição, vazios e construções inacessíveis.
- [ ] **180.** Praças e largos — Validar escala, terreno, hidrologia e referências canônicas.

### Marcos arquitetônicos
- [ ] **181.** Marcos arquitetônicos — Definir proporção, silhueta e leitura à distância.
- [ ] **182.** Marcos arquitetônicos — Adicionar detalhes, materiais e transições coerentes.
- [ ] **183.** Marcos arquitetônicos — Conectar espaços a ruas, interiores e navegação.
- [ ] **184.** Marcos arquitetônicos — Evitar repetição, vazios e construções inacessíveis.
- [ ] **185.** Marcos arquitetônicos — Validar escala, terreno, hidrologia e referências canônicas.

### Margens e canais
- [ ] **186.** Margens e canais — Definir proporção, silhueta e leitura à distância.
- [ ] **187.** Margens e canais — Adicionar detalhes, materiais e transições coerentes.
- [ ] **188.** Margens e canais — Conectar espaços a ruas, interiores e navegação.
- [ ] **189.** Margens e canais — Evitar repetição, vazios e construções inacessíveis.
- [ ] **190.** Margens e canais — Validar escala, terreno, hidrologia e referências canônicas.

### Jardins e vegetação
- [ ] **191.** Jardins e vegetação — Definir proporção, silhueta e leitura à distância.
- [ ] **192.** Jardins e vegetação — Adicionar detalhes, materiais e transições coerentes.
- [ ] **193.** Jardins e vegetação — Conectar espaços a ruas, interiores e navegação.
- [ ] **194.** Jardins e vegetação — Evitar repetição, vazios e construções inacessíveis.
- [ ] **195.** Jardins e vegetação — Validar escala, terreno, hidrologia e referências canônicas.

### Castelos e edifícios especiais
- [ ] **196.** Castelos e edifícios especiais — Definir proporção, silhueta e leitura à distância.
- [ ] **197.** Castelos e edifícios especiais — Adicionar detalhes, materiais e transições coerentes.
- [ ] **198.** Castelos e edifícios especiais — Conectar espaços a ruas, interiores e navegação.
- [ ] **199.** Castelos e edifícios especiais — Evitar repetição, vazios e construções inacessíveis.
- [ ] **200.** Castelos e edifícios especiais — Validar escala, terreno, hidrologia e referências canônicas.

## 05 · Transporte, carroças e viagens

### Carroças funcionais
- [ ] **201.** Carroças funcionais — Melhorar controle, movimento e resposta física.
- [ ] **202.** Carroças funcionais — Adicionar animações e feedback visual contextual.
- [ ] **203.** Carroças funcionais — Integrar inventário, mapa, rotas e economia.
- [ ] **204.** Carroças funcionais — Evitar colisões, exploits e carregamento de chunks.
- [ ] **205.** Carroças funcionais — Testar salvamento, multiplayer e recuperação de falhas.

### Cavalos e arreios
- [ ] **206.** Cavalos e arreios — Melhorar controle, movimento e resposta física.
- [ ] **207.** Cavalos e arreios — Adicionar animações e feedback visual contextual.
- [ ] **208.** Cavalos e arreios — Integrar inventário, mapa, rotas e economia.
- [ ] **209.** Cavalos e arreios — Evitar colisões, exploits e carregamento de chunks.
- [ ] **210.** Cavalos e arreios — Testar salvamento, multiplayer e recuperação de falhas.

### Rodas e suspensão
- [ ] **211.** Rodas e suspensão — Melhorar controle, movimento e resposta física.
- [ ] **212.** Rodas e suspensão — Adicionar animações e feedback visual contextual.
- [ ] **213.** Rodas e suspensão — Integrar inventário, mapa, rotas e economia.
- [ ] **214.** Rodas e suspensão — Evitar colisões, exploits e carregamento de chunks.
- [ ] **215.** Rodas e suspensão — Testar salvamento, multiplayer e recuperação de falhas.

### Carga e inventário
- [ ] **216.** Carga e inventário — Melhorar controle, movimento e resposta física.
- [ ] **217.** Carga e inventário — Adicionar animações e feedback visual contextual.
- [ ] **218.** Carga e inventário — Integrar inventário, mapa, rotas e economia.
- [ ] **219.** Carga e inventário — Evitar colisões, exploits e carregamento de chunks.
- [ ] **220.** Carga e inventário — Testar salvamento, multiplayer e recuperação de falhas.

### Estradas regionais
- [ ] **221.** Estradas regionais — Melhorar controle, movimento e resposta física.
- [ ] **222.** Estradas regionais — Adicionar animações e feedback visual contextual.
- [ ] **223.** Estradas regionais — Integrar inventário, mapa, rotas e economia.
- [ ] **224.** Estradas regionais — Evitar colisões, exploits e carregamento de chunks.
- [ ] **225.** Estradas regionais — Testar salvamento, multiplayer e recuperação de falhas.

### Pontes e travessias
- [ ] **226.** Pontes e travessias — Melhorar controle, movimento e resposta física.
- [ ] **227.** Pontes e travessias — Adicionar animações e feedback visual contextual.
- [ ] **228.** Pontes e travessias — Integrar inventário, mapa, rotas e economia.
- [ ] **229.** Pontes e travessias — Evitar colisões, exploits e carregamento de chunks.
- [ ] **230.** Pontes e travessias — Testar salvamento, multiplayer e recuperação de falhas.

### Rotas e destinos
- [ ] **231.** Rotas e destinos — Melhorar controle, movimento e resposta física.
- [ ] **232.** Rotas e destinos — Adicionar animações e feedback visual contextual.
- [ ] **233.** Rotas e destinos — Integrar inventário, mapa, rotas e economia.
- [ ] **234.** Rotas e destinos — Evitar colisões, exploits e carregamento de chunks.
- [ ] **235.** Rotas e destinos — Testar salvamento, multiplayer e recuperação de falhas.

### Paradas e hospedagem
- [ ] **236.** Paradas e hospedagem — Melhorar controle, movimento e resposta física.
- [ ] **237.** Paradas e hospedagem — Adicionar animações e feedback visual contextual.
- [ ] **238.** Paradas e hospedagem — Integrar inventário, mapa, rotas e economia.
- [ ] **239.** Paradas e hospedagem — Evitar colisões, exploits e carregamento de chunks.
- [ ] **240.** Paradas e hospedagem — Testar salvamento, multiplayer e recuperação de falhas.

### Encontros de viagem
- [ ] **241.** Encontros de viagem — Melhorar controle, movimento e resposta física.
- [ ] **242.** Encontros de viagem — Adicionar animações e feedback visual contextual.
- [ ] **243.** Encontros de viagem — Integrar inventário, mapa, rotas e economia.
- [ ] **244.** Encontros de viagem — Evitar colisões, exploits e carregamento de chunks.
- [ ] **245.** Encontros de viagem — Testar salvamento, multiplayer e recuperação de falhas.

### Interface de navegação
- [ ] **246.** Interface de navegação — Melhorar controle, movimento e resposta física.
- [ ] **247.** Interface de navegação — Adicionar animações e feedback visual contextual.
- [ ] **248.** Interface de navegação — Integrar inventário, mapa, rotas e economia.
- [ ] **249.** Interface de navegação — Evitar colisões, exploits e carregamento de chunks.
- [ ] **250.** Interface de navegação — Testar salvamento, multiplayer e recuperação de falhas.

## 06 · Magia e grimório

### Catálogo do grimório
- [ ] **251.** Catálogo do grimório — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **252.** Catálogo do grimório — Adicionar efeitos visuais e animações próprias.
- [ ] **253.** Catálogo do grimório — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **254.** Catálogo do grimório — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **255.** Catálogo do grimório — Cobrir custos, cooldowns, permissões e casos-limite.

### Habilidades inatas de classe
- [ ] **256.** Habilidades inatas de classe — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **257.** Habilidades inatas de classe — Adicionar efeitos visuais e animações próprias.
- [ ] **258.** Habilidades inatas de classe — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **259.** Habilidades inatas de classe — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **260.** Habilidades inatas de classe — Cobrir custos, cooldowns, permissões e casos-limite.

### Seleção de alvo
- [ ] **261.** Seleção de alvo — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **262.** Seleção de alvo — Adicionar efeitos visuais e animações próprias.
- [ ] **263.** Seleção de alvo — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **264.** Seleção de alvo — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **265.** Seleção de alvo — Cobrir custos, cooldowns, permissões e casos-limite.

### Conjuração
- [ ] **266.** Conjuração — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **267.** Conjuração — Adicionar efeitos visuais e animações próprias.
- [ ] **268.** Conjuração — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **269.** Conjuração — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **270.** Conjuração — Cobrir custos, cooldowns, permissões e casos-limite.

### Partículas e trilhas
- [ ] **271.** Partículas e trilhas — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **272.** Partículas e trilhas — Adicionar efeitos visuais e animações próprias.
- [ ] **273.** Partículas e trilhas — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **274.** Partículas e trilhas — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **275.** Partículas e trilhas — Cobrir custos, cooldowns, permissões e casos-limite.

### Interação com ambiente
- [ ] **276.** Interação com ambiente — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **277.** Interação com ambiente — Adicionar efeitos visuais e animações próprias.
- [ ] **278.** Interação com ambiente — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **279.** Interação com ambiente — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **280.** Interação com ambiente — Cobrir custos, cooldowns, permissões e casos-limite.

### Barreiras e defesa
- [ ] **281.** Barreiras e defesa — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **282.** Barreiras e defesa — Adicionar efeitos visuais e animações próprias.
- [ ] **283.** Barreiras e defesa — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **284.** Barreiras e defesa — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **285.** Barreiras e defesa — Cobrir custos, cooldowns, permissões e casos-limite.

### Cura e suporte
- [ ] **286.** Cura e suporte — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **287.** Cura e suporte — Adicionar efeitos visuais e animações próprias.
- [ ] **288.** Cura e suporte — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **289.** Cura e suporte — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **290.** Cura e suporte — Cobrir custos, cooldowns, permissões e casos-limite.

### Condições mágicas
- [ ] **291.** Condições mágicas — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **292.** Condições mágicas — Adicionar efeitos visuais e animações próprias.
- [ ] **293.** Condições mágicas — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **294.** Condições mágicas — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **295.** Condições mágicas — Cobrir custos, cooldowns, permissões e casos-limite.

### Balanceamento e contrajogo
- [ ] **296.** Balanceamento e contrajogo — Separar regras, origem, custo e propriedade da habilidade.
- [ ] **297.** Balanceamento e contrajogo — Adicionar efeitos visuais e animações próprias.
- [ ] **298.** Balanceamento e contrajogo — Conectar alvo, ambiente e feedback ao servidor.
- [ ] **299.** Balanceamento e contrajogo — Impedir duplicação, abuso e efeitos sem contrajogo.
- [ ] **300.** Balanceamento e contrajogo — Cobrir custos, cooldowns, permissões e casos-limite.

## 07 · Combate e sobrevivência

### Combate corpo a corpo
- [ ] **301.** Combate corpo a corpo — Definir regras, janelas de ação e limites claros.
- [ ] **302.** Combate corpo a corpo — Adicionar animação, impacto e feedback legível.
- [ ] **303.** Combate corpo a corpo — Integrar atributos, resistências e progressão.
- [ ] **304.** Combate corpo a corpo — Evitar dano duplicado, exploits e griefing.
- [ ] **305.** Combate corpo a corpo — Testar latência, morte, recuperação e multiplayer.

### Combate à distância
- [ ] **306.** Combate à distância — Definir regras, janelas de ação e limites claros.
- [ ] **307.** Combate à distância — Adicionar animação, impacto e feedback legível.
- [ ] **308.** Combate à distância — Integrar atributos, resistências e progressão.
- [ ] **309.** Combate à distância — Evitar dano duplicado, exploits e griefing.
- [ ] **310.** Combate à distância — Testar latência, morte, recuperação e multiplayer.

### Bloqueio e aparo
- [ ] **311.** Bloqueio e aparo — Definir regras, janelas de ação e limites claros.
- [ ] **312.** Bloqueio e aparo — Adicionar animação, impacto e feedback legível.
- [ ] **313.** Bloqueio e aparo — Integrar atributos, resistências e progressão.
- [ ] **314.** Bloqueio e aparo — Evitar dano duplicado, exploits e griefing.
- [ ] **315.** Bloqueio e aparo — Testar latência, morte, recuperação e multiplayer.

### Esquiva e movimento
- [ ] **316.** Esquiva e movimento — Definir regras, janelas de ação e limites claros.
- [ ] **317.** Esquiva e movimento — Adicionar animação, impacto e feedback legível.
- [ ] **318.** Esquiva e movimento — Integrar atributos, resistências e progressão.
- [ ] **319.** Esquiva e movimento — Evitar dano duplicado, exploits e griefing.
- [ ] **320.** Esquiva e movimento — Testar latência, morte, recuperação e multiplayer.

### Atordoamento e interrupção
- [ ] **321.** Atordoamento e interrupção — Definir regras, janelas de ação e limites claros.
- [ ] **322.** Atordoamento e interrupção — Adicionar animação, impacto e feedback legível.
- [ ] **323.** Atordoamento e interrupção — Integrar atributos, resistências e progressão.
- [ ] **324.** Atordoamento e interrupção — Evitar dano duplicado, exploits e griefing.
- [ ] **325.** Atordoamento e interrupção — Testar latência, morte, recuperação e multiplayer.

### Dano a entidades
- [ ] **326.** Dano a entidades — Definir regras, janelas de ação e limites claros.
- [ ] **327.** Dano a entidades — Adicionar animação, impacto e feedback legível.
- [ ] **328.** Dano a entidades — Integrar atributos, resistências e progressão.
- [ ] **329.** Dano a entidades — Evitar dano duplicado, exploits e griefing.
- [ ] **330.** Dano a entidades — Testar latência, morte, recuperação e multiplayer.

### Dano a estruturas
- [ ] **331.** Dano a estruturas — Definir regras, janelas de ação e limites claros.
- [ ] **332.** Dano a estruturas — Adicionar animação, impacto e feedback legível.
- [ ] **333.** Dano a estruturas — Integrar atributos, resistências e progressão.
- [ ] **334.** Dano a estruturas — Evitar dano duplicado, exploits e griefing.
- [ ] **335.** Dano a estruturas — Testar latência, morte, recuperação e multiplayer.

### IA de inimigos
- [ ] **336.** IA de inimigos — Definir regras, janelas de ação e limites claros.
- [ ] **337.** IA de inimigos — Adicionar animação, impacto e feedback legível.
- [ ] **338.** IA de inimigos — Integrar atributos, resistências e progressão.
- [ ] **339.** IA de inimigos — Evitar dano duplicado, exploits e griefing.
- [ ] **340.** IA de inimigos — Testar latência, morte, recuperação e multiplayer.

### Equipamentos e armaduras
- [ ] **341.** Equipamentos e armaduras — Definir regras, janelas de ação e limites claros.
- [ ] **342.** Equipamentos e armaduras — Adicionar animação, impacto e feedback legível.
- [ ] **343.** Equipamentos e armaduras — Integrar atributos, resistências e progressão.
- [ ] **344.** Equipamentos e armaduras — Evitar dano duplicado, exploits e griefing.
- [ ] **345.** Equipamentos e armaduras — Testar latência, morte, recuperação e multiplayer.

### HUD e feedback de combate
- [ ] **346.** HUD e feedback de combate — Definir regras, janelas de ação e limites claros.
- [ ] **347.** HUD e feedback de combate — Adicionar animação, impacto e feedback legível.
- [ ] **348.** HUD e feedback de combate — Integrar atributos, resistências e progressão.
- [ ] **349.** HUD e feedback de combate — Evitar dano duplicado, exploits e griefing.
- [ ] **350.** HUD e feedback de combate — Testar latência, morte, recuperação e multiplayer.

## 08 · Interfaces e acessibilidade

### Painel /verden
- [ ] **351.** Painel /verden — Organizar hierarquia, navegação e informação essencial.
- [ ] **352.** Painel /verden — Adicionar estados, atalhos e respostas contextuais.
- [ ] **353.** Painel /verden — Integrar dados reais sem duplicar regras de negócio.
- [ ] **354.** Painel /verden — Evitar cortes, sobreposição e perda de foco.
- [ ] **355.** Painel /verden — Validar teclado, contraste, idiomas e resoluções.

### Atlas e mapa
- [ ] **356.** Atlas e mapa — Organizar hierarquia, navegação e informação essencial.
- [ ] **357.** Atlas e mapa — Adicionar estados, atalhos e respostas contextuais.
- [ ] **358.** Atlas e mapa — Integrar dados reais sem duplicar regras de negócio.
- [ ] **359.** Atlas e mapa — Evitar cortes, sobreposição e perda de foco.
- [ ] **360.** Atlas e mapa — Validar teclado, contraste, idiomas e resoluções.

### Ficha de personagem
- [ ] **361.** Ficha de personagem — Organizar hierarquia, navegação e informação essencial.
- [ ] **362.** Ficha de personagem — Adicionar estados, atalhos e respostas contextuais.
- [ ] **363.** Ficha de personagem — Integrar dados reais sem duplicar regras de negócio.
- [ ] **364.** Ficha de personagem — Evitar cortes, sobreposição e perda de foco.
- [ ] **365.** Ficha de personagem — Validar teclado, contraste, idiomas e resoluções.

### Grimório
- [ ] **366.** Grimório — Organizar hierarquia, navegação e informação essencial.
- [ ] **367.** Grimório — Adicionar estados, atalhos e respostas contextuais.
- [ ] **368.** Grimório — Integrar dados reais sem duplicar regras de negócio.
- [ ] **369.** Grimório — Evitar cortes, sobreposição e perda de foco.
- [ ] **370.** Grimório — Validar teclado, contraste, idiomas e resoluções.

### HUD de magia
- [ ] **371.** HUD de magia — Organizar hierarquia, navegação e informação essencial.
- [ ] **372.** HUD de magia — Adicionar estados, atalhos e respostas contextuais.
- [ ] **373.** HUD de magia — Integrar dados reais sem duplicar regras de negócio.
- [ ] **374.** HUD de magia — Evitar cortes, sobreposição e perda de foco.
- [ ] **375.** HUD de magia — Validar teclado, contraste, idiomas e resoluções.

### Diálogos
- [ ] **376.** Diálogos — Organizar hierarquia, navegação e informação essencial.
- [ ] **377.** Diálogos — Adicionar estados, atalhos e respostas contextuais.
- [ ] **378.** Diálogos — Integrar dados reais sem duplicar regras de negócio.
- [ ] **379.** Diálogos — Evitar cortes, sobreposição e perda de foco.
- [ ] **380.** Diálogos — Validar teclado, contraste, idiomas e resoluções.

### Controles
- [ ] **381.** Controles — Organizar hierarquia, navegação e informação essencial.
- [ ] **382.** Controles — Adicionar estados, atalhos e respostas contextuais.
- [ ] **383.** Controles — Integrar dados reais sem duplicar regras de negócio.
- [ ] **384.** Controles — Evitar cortes, sobreposição e perda de foco.
- [ ] **385.** Controles — Validar teclado, contraste, idiomas e resoluções.

### Acessibilidade geral
- [ ] **386.** Acessibilidade geral — Organizar hierarquia, navegação e informação essencial.
- [ ] **387.** Acessibilidade geral — Adicionar estados, atalhos e respostas contextuais.
- [ ] **388.** Acessibilidade geral — Integrar dados reais sem duplicar regras de negócio.
- [ ] **389.** Acessibilidade geral — Evitar cortes, sobreposição e perda de foco.
- [ ] **390.** Acessibilidade geral — Validar teclado, contraste, idiomas e resoluções.

### Localização
- [ ] **391.** Localização — Organizar hierarquia, navegação e informação essencial.
- [ ] **392.** Localização — Adicionar estados, atalhos e respostas contextuais.
- [ ] **393.** Localização — Integrar dados reais sem duplicar regras de negócio.
- [ ] **394.** Localização — Evitar cortes, sobreposição e perda de foco.
- [ ] **395.** Localização — Validar teclado, contraste, idiomas e resoluções.

### Mensagens e notificações
- [ ] **396.** Mensagens e notificações — Organizar hierarquia, navegação e informação essencial.
- [ ] **397.** Mensagens e notificações — Adicionar estados, atalhos e respostas contextuais.
- [ ] **398.** Mensagens e notificações — Integrar dados reais sem duplicar regras de negócio.
- [ ] **399.** Mensagens e notificações — Evitar cortes, sobreposição e perda de foco.
- [ ] **400.** Mensagens e notificações — Validar teclado, contraste, idiomas e resoluções.

## 09 · Vida, economia e progressão

### Mønters e carteira
- [ ] **401.** Mønters e carteira — Definir regras, limites e consequências transparentes.
- [ ] **402.** Mønters e carteira — Adicionar interações e feedback dentro do mundo.
- [ ] **403.** Mønters e carteira — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **404.** Mønters e carteira — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **405.** Mønters e carteira — Testar persistência, migração e validação no servidor.

### Mercado regional
- [ ] **406.** Mercado regional — Definir regras, limites e consequências transparentes.
- [ ] **407.** Mercado regional — Adicionar interações e feedback dentro do mundo.
- [ ] **408.** Mercado regional — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **409.** Mercado regional — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **410.** Mercado regional — Testar persistência, migração e validação no servidor.

### Estoque e oferta
- [ ] **411.** Estoque e oferta — Definir regras, limites e consequências transparentes.
- [ ] **412.** Estoque e oferta — Adicionar interações e feedback dentro do mundo.
- [ ] **413.** Estoque e oferta — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **414.** Estoque e oferta — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **415.** Estoque e oferta — Testar persistência, migração e validação no servidor.

### Preços e negociação
- [ ] **416.** Preços e negociação — Definir regras, limites e consequências transparentes.
- [ ] **417.** Preços e negociação — Adicionar interações e feedback dentro do mundo.
- [ ] **418.** Preços e negociação — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **419.** Preços e negociação — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **420.** Preços e negociação — Testar persistência, migração e validação no servidor.

### Ofícios e produção
- [ ] **421.** Ofícios e produção — Definir regras, limites e consequências transparentes.
- [ ] **422.** Ofícios e produção — Adicionar interações e feedback dentro do mundo.
- [ ] **423.** Ofícios e produção — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **424.** Ofícios e produção — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **425.** Ofícios e produção — Testar persistência, migração e validação no servidor.

### Emprego opcional
- [ ] **426.** Emprego opcional — Definir regras, limites e consequências transparentes.
- [ ] **427.** Emprego opcional — Adicionar interações e feedback dentro do mundo.
- [ ] **428.** Emprego opcional — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **429.** Emprego opcional — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **430.** Emprego opcional — Testar persistência, migração e validação no servidor.

### Moradia e propriedade
- [ ] **431.** Moradia e propriedade — Definir regras, limites e consequências transparentes.
- [ ] **432.** Moradia e propriedade — Adicionar interações e feedback dentro do mundo.
- [ ] **433.** Moradia e propriedade — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **434.** Moradia e propriedade — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **435.** Moradia e propriedade — Testar persistência, migração e validação no servidor.

### Alimentação e descanso
- [ ] **436.** Alimentação e descanso — Definir regras, limites e consequências transparentes.
- [ ] **437.** Alimentação e descanso — Adicionar interações e feedback dentro do mundo.
- [ ] **438.** Alimentação e descanso — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **439.** Alimentação e descanso — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **440.** Alimentação e descanso — Testar persistência, migração e validação no servidor.

### Calendário
- [ ] **441.** Calendário — Definir regras, limites e consequências transparentes.
- [ ] **442.** Calendário — Adicionar interações e feedback dentro do mundo.
- [ ] **443.** Calendário — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **444.** Calendário — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **445.** Calendário — Testar persistência, migração e validação no servidor.

### Relações e reputação
- [ ] **446.** Relações e reputação — Definir regras, limites e consequências transparentes.
- [ ] **447.** Relações e reputação — Adicionar interações e feedback dentro do mundo.
- [ ] **448.** Relações e reputação — Conectar sistemas existentes sem criar fluxos paralelos.
- [ ] **449.** Relações e reputação — Evitar duplicação, inflação e recompensas arbitrárias.
- [ ] **450.** Relações e reputação — Testar persistência, migração e validação no servidor.

## 10 · Qualidade técnica, segurança e entrega

### Testes automatizados
- [ ] **451.** Testes automatizados — Adicionar validações automáticas reproduzíveis.
- [ ] **452.** Testes automatizados — Registrar evidências e artefatos da entrega.
- [ ] **453.** Testes automatizados — Tratar desconexão, reconexão e concorrência.
- [ ] **454.** Testes automatizados — Preservar dados antigos e estados desconhecidos.
- [ ] **455.** Testes automatizados — Documentar limites e testar falhas antes de concluir.

### Build e artefatos
- [ ] **456.** Build e artefatos — Adicionar validações automáticas reproduzíveis.
- [ ] **457.** Build e artefatos — Registrar evidências e artefatos da entrega.
- [ ] **458.** Build e artefatos — Tratar desconexão, reconexão e concorrência.
- [ ] **459.** Build e artefatos — Preservar dados antigos e estados desconhecidos.
- [ ] **460.** Build e artefatos — Documentar limites e testar falhas antes de concluir.

### Multiplayer
- [ ] **461.** Multiplayer — Adicionar validações automáticas reproduzíveis.
- [ ] **462.** Multiplayer — Registrar evidências e artefatos da entrega.
- [ ] **463.** Multiplayer — Tratar desconexão, reconexão e concorrência.
- [ ] **464.** Multiplayer — Preservar dados antigos e estados desconhecidos.
- [ ] **465.** Multiplayer — Documentar limites e testar falhas antes de concluir.

### Persistência e NBT
- [ ] **466.** Persistência e NBT — Adicionar validações automáticas reproduzíveis.
- [ ] **467.** Persistência e NBT — Registrar evidências e artefatos da entrega.
- [ ] **468.** Persistência e NBT — Tratar desconexão, reconexão e concorrência.
- [ ] **469.** Persistência e NBT — Preservar dados antigos e estados desconhecidos.
- [ ] **470.** Persistência e NBT — Documentar limites e testar falhas antes de concluir.

### Migração de saves
- [ ] **471.** Migração de saves — Adicionar validações automáticas reproduzíveis.
- [ ] **472.** Migração de saves — Registrar evidências e artefatos da entrega.
- [ ] **473.** Migração de saves — Tratar desconexão, reconexão e concorrência.
- [ ] **474.** Migração de saves — Preservar dados antigos e estados desconhecidos.
- [ ] **475.** Migração de saves — Documentar limites e testar falhas antes de concluir.

### Segurança de chunks
- [ ] **476.** Segurança de chunks — Adicionar validações automáticas reproduzíveis.
- [ ] **477.** Segurança de chunks — Registrar evidências e artefatos da entrega.
- [ ] **478.** Segurança de chunks — Tratar desconexão, reconexão e concorrência.
- [ ] **479.** Segurança de chunks — Preservar dados antigos e estados desconhecidos.
- [ ] **480.** Segurança de chunks — Documentar limites e testar falhas antes de concluir.

### Desempenho
- [ ] **481.** Desempenho — Adicionar validações automáticas reproduzíveis.
- [ ] **482.** Desempenho — Registrar evidências e artefatos da entrega.
- [ ] **483.** Desempenho — Tratar desconexão, reconexão e concorrência.
- [ ] **484.** Desempenho — Preservar dados antigos e estados desconhecidos.
- [ ] **485.** Desempenho — Documentar limites e testar falhas antes de concluir.

### Assets e recursos
- [ ] **486.** Assets e recursos — Adicionar validações automáticas reproduzíveis.
- [ ] **487.** Assets e recursos — Registrar evidências e artefatos da entrega.
- [ ] **488.** Assets e recursos — Tratar desconexão, reconexão e concorrência.
- [ ] **489.** Assets e recursos — Preservar dados antigos e estados desconhecidos.
- [ ] **490.** Assets e recursos — Documentar limites e testar falhas antes de concluir.

### Compatibilidade
- [ ] **491.** Compatibilidade — Adicionar validações automáticas reproduzíveis.
- [ ] **492.** Compatibilidade — Registrar evidências e artefatos da entrega.
- [ ] **493.** Compatibilidade — Tratar desconexão, reconexão e concorrência.
- [ ] **494.** Compatibilidade — Preservar dados antigos e estados desconhecidos.
- [ ] **495.** Compatibilidade — Documentar limites e testar falhas antes de concluir.

### Documentação e diagnóstico
- [ ] **496.** Documentação e diagnóstico — Adicionar validações automáticas reproduzíveis.
- [ ] **497.** Documentação e diagnóstico — Registrar evidências e artefatos da entrega.
- [ ] **498.** Documentação e diagnóstico — Tratar desconexão, reconexão e concorrência.
- [ ] **499.** Documentação e diagnóstico — Preservar dados antigos e estados desconhecidos.
- [ ] **500.** Documentação e diagnóstico — Documentar limites e testar falhas antes de concluir.
