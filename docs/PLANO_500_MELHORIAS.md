# Plano de 500 melhorias concretas — Verden-World

Este arquivo é um backlog de entregas rastreáveis, não uma afirmação de que 500 funcionalidades já estejam prontas. Cada linha representa uma mudança específica a implementar, testar e revisar. A primeira leva de cinco itens está implementada no código da multidão cinematográfica; as demais permanecem pendentes até haver comportamento verificável.

## Regras de execução

- Não inventar fatos para o cânone de *Prelúdio* e *Agouro*; adaptações de gameplay devem ser identificadas como tais.
- Priorizar qualidade visual, mundo vivo, interfaces e magia sem abandonar estabilidade.
- Não sobrescrever construções, não forçar chunks e não fazer merge do PR #6.
- Marcar como concluído somente após implementação real; testes de cliente precisam ser distinguidos de checks automatizados.
- Atualizar este arquivo com commits, evidências e limitações a cada lote.

## Resumo de estado

- Total de entregas rastreadas: **500**.
- Implementadas nesta leva: **5** (multidão 3D temporária na introdução).
- Pendentes: **495**.

## 01 · Introdução cinematográfica

### Crowd 3D da rua
- [x] **001.** Crowd 3D da rua — Gerar 14 figurantes 3D de verdade nas duas calçadas da introdução.
- [x] **002.** Crowd 3D da rua — Distribuir a multidão por 14 posições determinísticas e sem sobreposição.
- [x] **003.** Crowd 3D da rua — Associar cada figurante ao UUID do jogador dono da cena.
- [x] **004.** Crowd 3D da rua — Permitir passeios curtos e limitados à calçada, com olhares sociais.
- [x] **005.** Crowd 3D da rua — Remover a multidão ao terminar, pular ou reiniciar a introdução.

### Câmera da rua
- [ ] **006.** Câmera da rua — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **007.** Câmera da rua — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **008.** Câmera da rua — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **009.** Câmera da rua — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **010.** Câmera da rua — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Protagonista
- [ ] **011.** Protagonista — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **012.** Protagonista — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **013.** Protagonista — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **014.** Protagonista — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **015.** Protagonista — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Veículos da abertura
- [ ] **016.** Veículos da abertura — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **017.** Veículos da abertura — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **018.** Veículos da abertura — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **019.** Veículos da abertura — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **020.** Veículos da abertura — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Lys no salão
- [ ] **021.** Lys no salão — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **022.** Lys no salão — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **023.** Lys no salão — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **024.** Lys no salão — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **025.** Lys no salão — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Iluminação cinematográfica
- [ ] **026.** Iluminação cinematográfica — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **027.** Iluminação cinematográfica — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **028.** Iluminação cinematográfica — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **029.** Iluminação cinematográfica — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **030.** Iluminação cinematográfica — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Áudio e trilha
- [ ] **031.** Áudio e trilha — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **032.** Áudio e trilha — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **033.** Áudio e trilha — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **034.** Áudio e trilha — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **035.** Áudio e trilha — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Transições entre cenas
- [ ] **036.** Transições entre cenas — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **037.** Transições entre cenas — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **038.** Transições entre cenas — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **039.** Transições entre cenas — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **040.** Transições entre cenas — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Diálogo e escolhas
- [ ] **041.** Diálogo e escolhas — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **042.** Diálogo e escolhas — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **043.** Diálogo e escolhas — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **044.** Diálogo e escolhas — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **045.** Diálogo e escolhas — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

### Acessibilidade da introdução
- [ ] **046.** Acessibilidade da introdução — Criar variação de atuação e silhueta sem inventar fatos do cânone,Adicionar movimento contextual com limites espaciais claros,Sincronizar a ação com a câmera e o estágio narrativo,Persistir o estado individual e evitar duplicação após reconexão,Cobrir entrada, saída e limpeza com testes de regressão
- [ ] **047.** Acessibilidade da introdução — Refinar enquadramento, distância focal simulada e composição por plano,Adicionar transições suaves com curvas de aceleração,Criar alternativas de plano para cenas curtas e longas,Sincronizar a trajetória com eventos de personagem e veículo,Validar restauração da perspectiva em pulo, desconexão e erro
- [ ] **048.** Acessibilidade da introdução — Integrar a skin escolhida a um rig cúbico articulado,Adicionar ciclos de caminhada, queda e recuperação sem violência gráfica,Sincronizar posição, pose e olhar com a narrativa,Preservar aparência e identidade após reconexão,Testar hitbox, câmera, animações e compatibilidade multiplayer
- [ ] **049.** Acessibilidade da introdução — Substituir composições estáticas por entidades com rodas articuladas,Adicionar direção, suspensão e inclinação em curvas,Sincronizar faróis, som e deslocamento com a velocidade,Evitar colisões com pedestres e objetos do cenário,Validar remoção segura e desempenho em servidores
- [ ] **050.** Acessibilidade da introdução — Refinar expressões faciais, olhos, mãos, cabelo e mangas,Adicionar gestos distintos para acolhimento, fala e empatia,Sincronizar expressão e animação com cada fala,Criar variações de olhar sem perder a personalidade gentil,Validar rig, textura e animações no cliente real

## 02 · Rua movimentada e vida urbana

### Calçadas e travessias
- [ ] **051.** Calçadas e travessias — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **052.** Calçadas e travessias — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **053.** Calçadas e travessias — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **054.** Calçadas e travessias — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **055.** Calçadas e travessias — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Pedestres e grupos
- [ ] **056.** Pedestres e grupos — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **057.** Pedestres e grupos — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **058.** Pedestres e grupos — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **059.** Pedestres e grupos — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **060.** Pedestres e grupos — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Vitrines e fachadas comerciais
- [ ] **061.** Vitrines e fachadas comerciais — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **062.** Vitrines e fachadas comerciais — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **063.** Vitrines e fachadas comerciais — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **064.** Vitrines e fachadas comerciais — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **065.** Vitrines e fachadas comerciais — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Tráfego urbano
- [ ] **066.** Tráfego urbano — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **067.** Tráfego urbano — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **068.** Tráfego urbano — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **069.** Tráfego urbano — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **070.** Tráfego urbano — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Pontos de encontro
- [ ] **071.** Pontos de encontro — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **072.** Pontos de encontro — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **073.** Pontos de encontro — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **074.** Pontos de encontro — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **075.** Pontos de encontro — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Bancos, mesas e mobiliário
- [ ] **076.** Bancos, mesas e mobiliário — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **077.** Bancos, mesas e mobiliário — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **078.** Bancos, mesas e mobiliário — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **079.** Bancos, mesas e mobiliário — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **080.** Bancos, mesas e mobiliário — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Iluminação pública
- [ ] **081.** Iluminação pública — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **082.** Iluminação pública — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **083.** Iluminação pública — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **084.** Iluminação pública — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **085.** Iluminação pública — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Placas e orientação
- [ ] **086.** Placas e orientação — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **087.** Placas e orientação — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **088.** Placas e orientação — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **089.** Placas e orientação — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **090.** Placas e orientação — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Clima e ambiente
- [ ] **091.** Clima e ambiente — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **092.** Clima e ambiente — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **093.** Clima e ambiente — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **094.** Clima e ambiente — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **095.** Clima e ambiente — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

### Pequenos detalhes urbanos
- [ ] **096.** Pequenos detalhes urbanos — Definir largura, altura e continuidade de cada trecho caminhável,Adicionar rampas, esquinas e travessias legíveis,Separar circulação de pedestres e veículos com segurança,Adicionar variações de piso e desgaste coerentes,Validar colisão, acessibilidade e caminhos sem becos falsos
- [ ] **097.** Pequenos detalhes urbanos — Criar grupos com distâncias e formações variadas,Adicionar ações de conversar, observar, esperar e caminhar,Evitar sobreposição, bloqueio de portas e aglomeração artificial,Distribuir personagens por horários e densidade de rua,Otimizar spawn, distância de simulação e remoção
- [ ] **098.** Pequenos detalhes urbanos — Adicionar interiores visíveis e produtos nas vitrines,Criar portas, toldos, letreiros e iluminação de loja,Variar fachadas por função sem misturar estilos incompatíveis,Adicionar interação visual de abrir, fechar e atender,Validar continuidade entre exterior e interior
- [ ] **099.** Pequenos detalhes urbanos — Criar faixas, cruzamentos e pontos de parada,Adicionar veículos com dimensões e velocidades variadas,Sincronizar tráfego com pedestres e semáforos fictícios,Evitar bloqueios, colisões repetidas e veículos presos,Adicionar regras de remoção e simulação fora da tela
- [ ] **100.** Pequenos detalhes urbanos — Criar praças pequenas e recantos de descanso,Adicionar encontros sociais com começo e fim,Distribuir atividades por horário e fluxo de visitantes,Conectar pontos de encontro a rotas caminháveis,Evitar ocupação permanente e NPCs agrupados sem motivo

## 03 · NPCs e simulação social

### Identidade e aparência
- [ ] **101.** Identidade e aparência — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **102.** Identidade e aparência — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **103.** Identidade e aparência — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **104.** Identidade e aparência — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **105.** Identidade e aparência — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Rotinas diárias
- [ ] **106.** Rotinas diárias — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **107.** Rotinas diárias — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **108.** Rotinas diárias — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **109.** Rotinas diárias — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **110.** Rotinas diárias — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Navegação e destinos
- [ ] **111.** Navegação e destinos — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **112.** Navegação e destinos — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **113.** Navegação e destinos — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **114.** Navegação e destinos — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **115.** Navegação e destinos — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Conversas e memória
- [ ] **116.** Conversas e memória — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **117.** Conversas e memória — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **118.** Conversas e memória — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **119.** Conversas e memória — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **120.** Conversas e memória — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Relações entre moradores
- [ ] **121.** Relações entre moradores — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **122.** Relações entre moradores — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **123.** Relações entre moradores — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **124.** Relações entre moradores — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **125.** Relações entre moradores — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Casas e famílias
- [ ] **126.** Casas e famílias — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **127.** Casas e famílias — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **128.** Casas e famílias — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **129.** Casas e famílias — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **130.** Casas e famílias — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Comerciantes
- [ ] **131.** Comerciantes — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **132.** Comerciantes — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **133.** Comerciantes — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **134.** Comerciantes — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **135.** Comerciantes — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Trabalhadores e oficinas
- [ ] **136.** Trabalhadores e oficinas — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **137.** Trabalhadores e oficinas — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **138.** Trabalhadores e oficinas — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **139.** Trabalhadores e oficinas — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **140.** Trabalhadores e oficinas — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### Viajantes
- [ ] **141.** Viajantes — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **142.** Viajantes — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **143.** Viajantes — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **144.** Viajantes — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **145.** Viajantes — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

### População e densidade
- [ ] **146.** População e densidade — Expandir variação de roupas, texturas e silhuetas por perfil,Separar identidade visual de classe e profissão,Persistir aparência sem sobrescrever dados antigos,Criar limites para nomes e descrições geradas,Testar identidade em renderização, NBT e multiplayer
- [ ] **147.** População e densidade — Distribuir atividades com transições naturais,Adicionar pausas, deslocamentos e variações de ritmo,Evitar mudanças de destino a cada atualização,Sincronizar rotinas com calendário e eventos,Validar horários, ausências e retomada após descarregamento
- [ ] **148.** População e densidade — Criar destinos alcançáveis e pontos de aproximação,Evitar água, lava, fogo e blocos perigosos,Adicionar recuperação de NPC preso sem teleporte abusivo,Respeitar chunks carregados e construções dos jogadores,Testar rotas em portas, escadas, pontes e ruas estreitas
- [ ] **149.** População e densidade — Adicionar histórico limitado de conversas relevantes,Evitar repetição imediata de falas,Relacionar respostas a afinidade e acontecimentos observados,Separar rumor, fato local e opinião do figurante,Validar localização e tamanho de dados persistidos
- [ ] **150.** População e densidade — Criar amizades, rivalidades e afinidade entre NPCs,Adicionar interações sociais autônomas com duração limitada,Evitar relações duplicadas ou contraditórias,Conectar relações a eventos e rotinas,Testar limites de memória e atualização

## 04 · Arquitetura e construção do mundo

### Bairros de Flerin
- [ ] **151.** Bairros de Flerin — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **152.** Bairros de Flerin — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **153.** Bairros de Flerin — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **154.** Bairros de Flerin — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **155.** Bairros de Flerin — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Malha de ruas
- [ ] **156.** Malha de ruas — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **157.** Malha de ruas — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **158.** Malha de ruas — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **159.** Malha de ruas — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **160.** Malha de ruas — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Fachadas e volumetria
- [ ] **161.** Fachadas e volumetria — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **162.** Fachadas e volumetria — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **163.** Fachadas e volumetria — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **164.** Fachadas e volumetria — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **165.** Fachadas e volumetria — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Telhados e coberturas
- [ ] **166.** Telhados e coberturas — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **167.** Telhados e coberturas — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **168.** Telhados e coberturas — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **169.** Telhados e coberturas — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **170.** Telhados e coberturas — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Interiores residenciais
- [ ] **171.** Interiores residenciais — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **172.** Interiores residenciais — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **173.** Interiores residenciais — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **174.** Interiores residenciais — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **175.** Interiores residenciais — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Praças e largos
- [ ] **176.** Praças e largos — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **177.** Praças e largos — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **178.** Praças e largos — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **179.** Praças e largos — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **180.** Praças e largos — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Marcos arquitetônicos
- [ ] **181.** Marcos arquitetônicos — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **182.** Marcos arquitetônicos — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **183.** Marcos arquitetônicos — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **184.** Marcos arquitetônicos — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **185.** Marcos arquitetônicos — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Margens e canais
- [ ] **186.** Margens e canais — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **187.** Margens e canais — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **188.** Margens e canais — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **189.** Margens e canais — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **190.** Margens e canais — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Jardins e vegetação
- [ ] **191.** Jardins e vegetação — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **192.** Jardins e vegetação — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **193.** Jardins e vegetação — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **194.** Jardins e vegetação — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **195.** Jardins e vegetação — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

### Castelos e edifícios especiais
- [ ] **196.** Castelos e edifícios especiais — Definir zonas com identidade visual e função distintas,Criar transições graduais entre centro e periferia,Organizar comércio, moradia e serviços sem dispersão excessiva,Conectar bairros por ruas e praças legíveis,Validar proporções com atlas e referências canônicas
- [ ] **197.** Castelos e edifícios especiais — Criar hierarquia entre vias principais e becos,Alinhar cruzamentos e evitar ruas que terminam no vazio,Adicionar calçadas e travessias contínuas,Conectar entradas de edifícios a caminhos caminháveis,Testar rotas e continuidade entre chunks
- [ ] **198.** Castelos e edifícios especiais — Variar altura, largura e recuo de edifícios,Adicionar portas, janelas, molduras e ornamentos,Evitar fachadas planas e repetição modular excessiva,Relacionar aparência à região sem importar estilos indevidos,Validar escala humana e silhueta à distância
- [ ] **199.** Castelos e edifícios especiais — Garantir cobertura completa dos cômodos,Adicionar beirais, cumeeiras e águas pluviais,Variar inclinação e material conforme construção,Evitar blocos flutuantes e vazamentos de luz,Testar colisão, interior e integridade do telhado
- [ ] **200.** Castelos e edifícios especiais — Adicionar cômodos com função legível e mobiliário funcional,Criar circulação entre portas, camas e estações,Evitar casas grandes e vazias,Distribuir baús e móveis sem bloquear passagens,Validar entrada, saída, iluminação e navegação de NPCs

## 05 · Transporte, carroças e viagens

### Carroças funcionais
- [ ] **201.** Carroças funcionais — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **202.** Carroças funcionais — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **203.** Carroças funcionais — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **204.** Carroças funcionais — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **205.** Carroças funcionais — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Cavalos e arreios
- [ ] **206.** Cavalos e arreios — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **207.** Cavalos e arreios — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **208.** Cavalos e arreios — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **209.** Cavalos e arreios — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **210.** Cavalos e arreios — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Rodas e suspensão
- [ ] **211.** Rodas e suspensão — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **212.** Rodas e suspensão — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **213.** Rodas e suspensão — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **214.** Rodas e suspensão — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **215.** Rodas e suspensão — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Carga e inventário
- [ ] **216.** Carga e inventário — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **217.** Carga e inventário — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **218.** Carga e inventário — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **219.** Carga e inventário — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **220.** Carga e inventário — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Estradas regionais
- [ ] **221.** Estradas regionais — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **222.** Estradas regionais — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **223.** Estradas regionais — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **224.** Estradas regionais — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **225.** Estradas regionais — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Pontes e travessias
- [ ] **226.** Pontes e travessias — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **227.** Pontes e travessias — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **228.** Pontes e travessias — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **229.** Pontes e travessias — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **230.** Pontes e travessias — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Rotas e destinos
- [ ] **231.** Rotas e destinos — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **232.** Rotas e destinos — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **233.** Rotas e destinos — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **234.** Rotas e destinos — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **235.** Rotas e destinos — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Paradas e hospedagem
- [ ] **236.** Paradas e hospedagem — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **237.** Paradas e hospedagem — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **238.** Paradas e hospedagem — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **239.** Paradas e hospedagem — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **240.** Paradas e hospedagem — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Encontros de viagem
- [ ] **241.** Encontros de viagem — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **242.** Encontros de viagem — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **243.** Encontros de viagem — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **244.** Encontros de viagem — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **245.** Encontros de viagem — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

### Interface de navegação
- [ ] **246.** Interface de navegação — Melhorar condução, frenagem e estabilidade,Adicionar animação de eixo e balanço da carroça,Evitar atravessar paredes e degraus,Integrar montagem e desmontagem com segurança,Testar multiplayer e salvamento da entidade
- [ ] **247.** Interface de navegação — Adicionar animação de marcha e parada,Sincronizar rédeas e movimento do veículo,Controlar fadiga e recuperação sem grind obrigatório,Evitar colisão com NPCs e obstáculos,Validar compatibilidade com entidades e equipamentos
- [ ] **248.** Interface de navegação — Adicionar rotação visual independente das rodas,Simular suspensão em terreno irregular,Sincronizar rodas com velocidade e direção,Evitar vibração e clipping em curvas,Testar diferentes velocidades e blocos de terreno
- [ ] **249.** Interface de navegação — Permitir armazenar e retirar itens sem duplicação,Exibir capacidade e peso de forma clara,Preservar inventário após quebra e reconexão,Adicionar proteção contra acesso indevido em multiplayer,Testar carga, descarga e queda de itens
- [ ] **250.** Interface de navegação — Conectar assentamentos por caminhos legíveis,Variar largura e material por importância da rota,Adicionar acostamentos e marcos de distância,Evitar estradas elevadas em blocos sem integração ao terreno,Testar continuidade e inclinação

## 06 · Magia e grimório

### Catálogo do grimório
- [ ] **251.** Catálogo do grimório — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **252.** Catálogo do grimório — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **253.** Catálogo do grimório — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **254.** Catálogo do grimório — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **255.** Catálogo do grimório — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Habilidades inatas de classe
- [ ] **256.** Habilidades inatas de classe — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **257.** Habilidades inatas de classe — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **258.** Habilidades inatas de classe — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **259.** Habilidades inatas de classe — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **260.** Habilidades inatas de classe — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Seleção de alvo
- [ ] **261.** Seleção de alvo — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **262.** Seleção de alvo — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **263.** Seleção de alvo — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **264.** Seleção de alvo — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **265.** Seleção de alvo — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Conjuração
- [ ] **266.** Conjuração — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **267.** Conjuração — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **268.** Conjuração — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **269.** Conjuração — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **270.** Conjuração — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Partículas e trilhas
- [ ] **271.** Partículas e trilhas — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **272.** Partículas e trilhas — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **273.** Partículas e trilhas — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **274.** Partículas e trilhas — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **275.** Partículas e trilhas — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Interação com ambiente
- [ ] **276.** Interação com ambiente — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **277.** Interação com ambiente — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **278.** Interação com ambiente — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **279.** Interação com ambiente — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **280.** Interação com ambiente — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Barreiras e defesa
- [ ] **281.** Barreiras e defesa — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **282.** Barreiras e defesa — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **283.** Barreiras e defesa — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **284.** Barreiras e defesa — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **285.** Barreiras e defesa — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Cura e suporte
- [ ] **286.** Cura e suporte — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **287.** Cura e suporte — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **288.** Cura e suporte — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **289.** Cura e suporte — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **290.** Cura e suporte — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Condições mágicas
- [ ] **291.** Condições mágicas — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **292.** Condições mágicas — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **293.** Condições mágicas — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **294.** Condições mágicas — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **295.** Condições mágicas — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

### Balanceamento e contrajogo
- [ ] **296.** Balanceamento e contrajogo — Separar habilidades compradas das inatas,Adicionar filtros por trilha, custo e efeito,Exibir requisitos e compatibilidade antes da compra,Persistir catálogo aprendido sem duplicação,Testar inventário, painel e servidor
- [ ] **297.** Balanceamento e contrajogo — Exibir habilidades inatas sem preço de compra,Validar classe e subclasse no servidor,Permitir equipar sem consumir Mønters,Separar slots e progressão de grimório,Testar migração de fichas antigas
- [ ] **298.** Balanceamento e contrajogo — Adicionar seleção por distância e linha de visão,Exibir alvo válido e motivo de bloqueio,Permitir aliados, inimigos e objetos conforme habilidade,Evitar seleção através de paredes,Testar multiplayer e troca rápida de alvo
- [ ] **299.** Balanceamento e contrajogo — Criar gestos de conjuração por família de efeito,Sincronizar animação, custo e cooldown,Adicionar cancelamento e interrupção coerentes,Evitar conjuração duplicada por pacotes repetidos,Testar latência e validação do servidor
- [ ] **300.** Balanceamento e contrajogo — Criar efeitos próprios para cada trilha mágica,Adicionar impacto, dissipação e variação de intensidade,Sincronizar partículas com trajetória real,Controlar quantidade por jogador e distância,Validar textura, atlas e custo de renderização

## 07 · Combate e sobrevivência

### Combate corpo a corpo
- [ ] **301.** Combate corpo a corpo — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **302.** Combate corpo a corpo — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **303.** Combate corpo a corpo — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **304.** Combate corpo a corpo — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **305.** Combate corpo a corpo — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Combate à distância
- [ ] **306.** Combate à distância — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **307.** Combate à distância — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **308.** Combate à distância — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **309.** Combate à distância — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **310.** Combate à distância — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Bloqueio e aparo
- [ ] **311.** Bloqueio e aparo — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **312.** Bloqueio e aparo — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **313.** Bloqueio e aparo — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **314.** Bloqueio e aparo — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **315.** Bloqueio e aparo — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Esquiva e movimento
- [ ] **316.** Esquiva e movimento — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **317.** Esquiva e movimento — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **318.** Esquiva e movimento — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **319.** Esquiva e movimento — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **320.** Esquiva e movimento — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Atordoamento e interrupção
- [ ] **321.** Atordoamento e interrupção — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **322.** Atordoamento e interrupção — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **323.** Atordoamento e interrupção — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **324.** Atordoamento e interrupção — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **325.** Atordoamento e interrupção — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Dano a entidades
- [ ] **326.** Dano a entidades — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **327.** Dano a entidades — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **328.** Dano a entidades — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **329.** Dano a entidades — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **330.** Dano a entidades — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Dano a estruturas
- [ ] **331.** Dano a estruturas — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **332.** Dano a estruturas — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **333.** Dano a estruturas — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **334.** Dano a estruturas — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **335.** Dano a estruturas — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### IA de inimigos
- [ ] **336.** IA de inimigos — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **337.** IA de inimigos — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **338.** IA de inimigos — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **339.** IA de inimigos — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **340.** IA de inimigos — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### Equipamentos e armaduras
- [ ] **341.** Equipamentos e armaduras — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **342.** Equipamentos e armaduras — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **343.** Equipamentos e armaduras — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **344.** Equipamentos e armaduras — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **345.** Equipamentos e armaduras — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

### HUD e feedback de combate
- [ ] **346.** HUD e feedback de combate — Adicionar janelas de ataque e recuperação,Diferenciar alcance e velocidade por arma,Criar animações de golpe e impacto,Evitar hitbox maior que a arma visual,Testar dano, cooldown e servidor
- [ ] **347.** HUD e feedback de combate — Adicionar trajetória e queda de projéteis,Diferenciar velocidade e precisão,Criar feedback de acerto e erro,Evitar atravessar paredes e alvos indevidos,Testar latência, colisão e munição
- [ ] **348.** HUD e feedback de combate — Criar janela de aparo com risco e recompensa,Diferenciar escudo, arma e barreira,Adicionar reação visual e sonora ao bloqueio,Evitar defesa infinita sem custo,Testar ângulo, tempo e dano residual
- [ ] **349.** HUD e feedback de combate — Adicionar custo e recuperação por esquiva,Evitar atravessar blocos e entidades,Sincronizar animação com invulnerabilidade limitada,Permitir interrupção por condições fortes,Testar movimento em terreno irregular
- [ ] **350.** HUD e feedback de combate — Criar interrupção por impacto com duração limitada,Diferenciar resistência por porte e tipo de alvo,Exibir estado sem esconder informação essencial,Evitar travamento permanente de entidade,Testar imunidade temporária e recuperação

## 08 · Interfaces e acessibilidade

### Painel /verden
- [ ] **351.** Painel /verden — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **352.** Painel /verden — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **353.** Painel /verden — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **354.** Painel /verden — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **355.** Painel /verden — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Atlas e mapa
- [ ] **356.** Atlas e mapa — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **357.** Atlas e mapa — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **358.** Atlas e mapa — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **359.** Atlas e mapa — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **360.** Atlas e mapa — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Ficha de personagem
- [ ] **361.** Ficha de personagem — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **362.** Ficha de personagem — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **363.** Ficha de personagem — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **364.** Ficha de personagem — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **365.** Ficha de personagem — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Grimório
- [ ] **366.** Grimório — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **367.** Grimório — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **368.** Grimório — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **369.** Grimório — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **370.** Grimório — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### HUD de magia
- [ ] **371.** HUD de magia — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **372.** HUD de magia — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **373.** HUD de magia — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **374.** HUD de magia — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **375.** HUD de magia — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Diálogos
- [ ] **376.** Diálogos — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **377.** Diálogos — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **378.** Diálogos — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **379.** Diálogos — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **380.** Diálogos — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Controles
- [ ] **381.** Controles — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **382.** Controles — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **383.** Controles — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **384.** Controles — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **385.** Controles — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Acessibilidade geral
- [ ] **386.** Acessibilidade geral — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **387.** Acessibilidade geral — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **388.** Acessibilidade geral — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **389.** Acessibilidade geral — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **390.** Acessibilidade geral — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Localização
- [ ] **391.** Localização — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **392.** Localização — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **393.** Localização — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **394.** Localização — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **395.** Localização — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

### Mensagens e notificações
- [ ] **396.** Mensagens e notificações — Organizar abas por tarefa e contexto,Adicionar indicadores de estado e conteúdo novo,Evitar texto cortado e rolagem perdida,Integrar dados reais dos sistemas,Testar resolução, teclado e multiplayer
- [ ] **397.** Mensagens e notificações — Adicionar zoom e camadas de informação,Exibir localidades descobertas e pendentes,Conectar placas, bússola e mapa,Melhorar legibilidade de rios e relevo,Testar escala, navegação e precisão
- [ ] **398.** Mensagens e notificações — Agrupar atributos, classe e subclasse com clareza,Exibir habilidades inatas separadas das compradas,Adicionar comparação antes de redistribuir,Preservar escolhas e histórico,Testar validação e migração
- [ ] **399.** Mensagens e notificações — Adicionar busca e filtros funcionais,Exibir origem, custo, requisitos e efeito,Separar aprender, equipar e remover,Mostrar cooldown e estado de posse,Testar teclado, foco e atualizações de servidor
- [ ] **400.** Mensagens e notificações — Permitir reposicionar e redimensionar indicadores,Exibir teclas remapeadas corretamente,Evitar sobreposição com outros mods,Adicionar opção de ocultar elementos,Testar escalas e diferentes proporções

## 09 · Vida, economia e progressão

### Mønters e carteira
- [ ] **401.** Mønters e carteira — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **402.** Mønters e carteira — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **403.** Mønters e carteira — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **404.** Mønters e carteira — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **405.** Mønters e carteira — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Mercado regional
- [ ] **406.** Mercado regional — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **407.** Mercado regional — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **408.** Mercado regional — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **409.** Mercado regional — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **410.** Mercado regional — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Estoque e oferta
- [ ] **411.** Estoque e oferta — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **412.** Estoque e oferta — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **413.** Estoque e oferta — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **414.** Estoque e oferta — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **415.** Estoque e oferta — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Preços e negociação
- [ ] **416.** Preços e negociação — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **417.** Preços e negociação — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **418.** Preços e negociação — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **419.** Preços e negociação — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **420.** Preços e negociação — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Ofícios e produção
- [ ] **421.** Ofícios e produção — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **422.** Ofícios e produção — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **423.** Ofícios e produção — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **424.** Ofícios e produção — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **425.** Ofícios e produção — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Emprego opcional
- [ ] **426.** Emprego opcional — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **427.** Emprego opcional — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **428.** Emprego opcional — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **429.** Emprego opcional — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **430.** Emprego opcional — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Moradia e propriedade
- [ ] **431.** Moradia e propriedade — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **432.** Moradia e propriedade — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **433.** Moradia e propriedade — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **434.** Moradia e propriedade — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **435.** Moradia e propriedade — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Alimentação e descanso
- [ ] **436.** Alimentação e descanso — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **437.** Alimentação e descanso — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **438.** Alimentação e descanso — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **439.** Alimentação e descanso — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **440.** Alimentação e descanso — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Calendário
- [ ] **441.** Calendário — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **442.** Calendário — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **443.** Calendário — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **444.** Calendário — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **445.** Calendário — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

### Relações e reputação
- [ ] **446.** Relações e reputação — Exibir saldo e histórico de transações,Validar toda alteração no servidor,Evitar duplicação por repetição de pacote,Integrar carteira a painel e lojas,Testar limites, persistência e migração
- [ ] **447.** Relações e reputação — Conectar bancas a localidades reais,Adicionar catálogo contextual por região,Exibir disponibilidade e horário,Evitar vendedores duplicados,Testar compra, venda e consignação
- [ ] **448.** Relações e reputação — Atualizar estoque por produção e consumo,Adicionar reposição com limites claros,Evitar itens infinitos e desaparecimento arbitrário,Persistir estoque sem salvar a cada tick,Testar reinício e concorrência
- [ ] **449.** Relações e reputação — Exibir preço-base e modificadores regionais,Adicionar barganha com limites transparentes,Conectar reputação e oferta sem arbitrariedade,Evitar preços negativos e exploits,Testar cálculo, arredondamento e interface
- [ ] **450.** Relações e reputação — Conectar receitas a bancadas e materiais,Adicionar qualidade e tempo de produção,Permitir cancelamento sem perda indevida,Integrar saída ao mercado regional,Testar cooldown e reserva de estação

## 10 · Qualidade técnica, segurança e entrega

### Testes automatizados
- [ ] **451.** Testes automatizados — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **452.** Testes automatizados — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **453.** Testes automatizados — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **454.** Testes automatizados — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **455.** Testes automatizados — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Build e artefatos
- [ ] **456.** Build e artefatos — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **457.** Build e artefatos — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **458.** Build e artefatos — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **459.** Build e artefatos — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **460.** Build e artefatos — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Multiplayer
- [ ] **461.** Multiplayer — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **462.** Multiplayer — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **463.** Multiplayer — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **464.** Multiplayer — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **465.** Multiplayer — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Persistência e NBT
- [ ] **466.** Persistência e NBT — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **467.** Persistência e NBT — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **468.** Persistência e NBT — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **469.** Persistência e NBT — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **470.** Persistência e NBT — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Migração de saves
- [ ] **471.** Migração de saves — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **472.** Migração de saves — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **473.** Migração de saves — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **474.** Migração de saves — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **475.** Migração de saves — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Segurança de chunks
- [ ] **476.** Segurança de chunks — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **477.** Segurança de chunks — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **478.** Segurança de chunks — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **479.** Segurança de chunks — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **480.** Segurança de chunks — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Desempenho
- [ ] **481.** Desempenho — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **482.** Desempenho — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **483.** Desempenho — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **484.** Desempenho — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **485.** Desempenho — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Assets e recursos
- [ ] **486.** Assets e recursos — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **487.** Assets e recursos — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **488.** Assets e recursos — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **489.** Assets e recursos — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **490.** Assets e recursos — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Compatibilidade
- [ ] **491.** Compatibilidade — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **492.** Compatibilidade — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **493.** Compatibilidade — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **494.** Compatibilidade — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **495.** Compatibilidade — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores

### Documentação e diagnóstico
- [ ] **496.** Documentação e diagnóstico — Criar testes unitários para regras novas,Adicionar verificações estruturais para recursos e telas,Cobrir regressões reportadas em jogo,Executar todos os checks no CI,Separar teste aprovado de teste ainda não executado
- [ ] **497.** Documentação e diagnóstico — Validar build completo em Java e Fabric suportados,Publicar JAR somente após sucesso confirmado,Anexar logs de diagnóstico úteis,Evitar artefatos antigos apresentados como atuais,Testar instalação limpa e atualização
- [ ] **498.** Documentação e diagnóstico — Testar duas ou mais pessoas na mesma cena,Isolar entidades, câmera e progresso por jogador,Validar pacotes fora de ordem e repetidos,Evitar ações duplicadas e estado compartilhado indevido,Testar desconexão, reconexão e transferência de dimensão
- [ ] **499.** Documentação e diagnóstico — Salvar somente estado necessário e versionado,Validar UUIDs e dados ausentes,Evitar dados sem limite ou corrupção,Preservar entidades antigas compatíveis,Testar salvar, fechar, abrir e continuar
- [ ] **500.** Documentação e diagnóstico — Criar migração explícita para cada formato alterado,Manter fallback seguro para saves antigos,Evitar sobrescrever dados desconhecidos,Registrar avisos de migração,Testar mundos de versões anteriores
