# Introdução cinematográfica — Verden: Uma Segunda Vida

## Fronteira de cânone

A abertura isekai é uma adaptação narrativa do mod. A vida cotidiana moderna, o acidente, o salão de recepção e a conversa inicial não são apresentados como acontecimentos dos livros *Prelúdio* e *Agouro*. A personalidade gentil de Lys orienta a atuação da cena; a aparência e a encenação 3D são uma interpretação visual do jogo, não uma definição retroativa do cânone. O conteúdo da campanha *Grande Alvorecer* não é usado como fonte desta introdução.

## Sequência jogável

1. **Um dia comum:** o jogador observa uma rua urbana temporária, com fachadas, vitrines, iluminação, calçadas largas e uma rua movimentada por 14 figurantes como entidades 3D reais distribuídas pelas duas calçadas, com cinco variações visuais, passeios curtos e gestos sociais, além de dois pedestres provisórios de blocos que caminham em sentidos opostos.
2. **A aproximação:** dois veículos cúbicos percorrem faixas paralelas em sentidos opostos, enquanto grupos de pessoas ocupam as calçadas. A câmera começa em diagonal, faz um dolly curto e acompanha o carro principal enquanto o tráfego secundário cruza o fundo da cena.
3. **O impacto e a transição:** o enquadramento muda para um plano mais baixo e próximo do veículo; um tremor breve e amortecido conduz a transição, sem violência gráfica.
4. **Despertar:** o jogador acorda em um salão branco construído em 3D com mármore, colunas, arcos, claraboia, iluminação e partículas.
5. **Encontro com Lys:** uma entidade 3D própria, renderizada por GeckoLib, recebe o jogador. Suas animações de boas-vindas, fala, explicação, empatia e despedida acompanham os estágios da conversa.
6. **Diálogo:** o jogador pode perguntar onde está, quem é Lys, sobre a morte ou sobre o salão; depois pode perguntar sobre Verden, magia, vida tranquila ou perigos.
7. **Identidade:** o jogador escolhe o nome do personagem. A aparência permanece vinculada à skin do Minecraft, sem impor gênero, raça, classe, profissão, origem ou biografia.

## Câmera, diálogo e acessibilidade

- A câmera é individual por jogador e usa a própria perspectiva do jogador como câmera da cena; não existe uma entidade de câmera compartilhada.
- Na rua, a câmera acompanha a posição do veículo e muda gradualmente o ângulo do plano aberto para um enquadramento mais próximo. No impacto, o tremor é amortecido. No salão, a câmera percorre pequenos arcos de aproximação e afastamento ao redor de Lys, com interpolação suave e enquadramento do rosto/tronco. Mudanças entre falas no mesmo salão partem da última pose exibida e fazem uma breve transição de 18 ticks, evitando saltos quando o jogador responde rapidamente; a troca entre a rua e o salão permanece um corte intencional.
- O diálogo aparece progressivamente em uma faixa legível sobre o mundo 3D. O texto também funciona como legenda visual das falas; não há voz sincronizada nesta versão.
- O jogador pode alternar entre texto normal e rápido, reduzir a intensidade do clarão e pular a introdução.
- Os mesmos controles estão disponíveis por teclado: `Enter`/`Espaço` avança, `1`–`4` escolhe opções de diálogo, `S` pula a cena, `F` alterna a velocidade do texto e `R` reduz os flashes. `Esc` não fecha a sequência acidentalmente.
- O servidor valida os estágios e as escolhas. A cena não pausa o mundo nem interfere na introdução de outro jogador.

## Funcionamento técnico e segurança

- A introdução abre somente em mundos que usam `VerdenChunkGenerator`.
- O progresso é persistido por UUID. Ao reconectar, o jogador retoma o estágio salvo.
- O jogador fica imóvel e invulnerável durante a cena; ao concluir ou pular, retorna à posição e orientação anteriores.
- A rua e o salão são construídos em áreas temporárias isoladas por jogador. Antes de reivindicar cada região, o servidor verifica se o volume está vazio e sem block entities; regiões ocupadas não são sobrescritas.
- A posse de cada cenário é persistida por UUID. Reconexões podem reconstruir somente regiões que o próprio jogador já reivindicou; a limpeza não toca em regiões sem marcador de posse. Saves antigos sem o marcador são migrados apenas quando o ponto de retorno existe e a região contém exclusivamente blocos da paleta da cena, sem block entities.
- A multidão 3D vinculada ao UUID do jogador, os carros, os blocos de cenário e a entidade de Lys são removidos ao sair da sequência, mas apenas dentro da região temporária pertencente àquela introdução. A limpeza preserva block entities e blocos fora da paleta usada pelo cenário.
- Ao reconstruir a rua após reconexão ou mudança de estágio, o serviço atualiza somente o veículo e a figura dinâmica; não apaga novamente todo o quarteirão.
- Os construtores também preservam blocos colocados pelo jogador e block entities mesmo dentro de uma região já reivindicada; só substituem ar ou blocos reconhecidos da própria paleta cinematográfica.
- A entidade de Lys não tem spawn natural nem IA social; só é criada pelo controlador da cena.
- O nome escolhido é salvo, aplicado ao nome exibido e usado no cabeçalho do painel `/verden`.

## Estado atual e pendências honestas

- **Implementado:** cenários 3D temporários em blocos, dois veículos móveis em faixas opostas, 14 figurantes 3D nas calçadas, com cinco variações visuais, passeios curtos e gestos sociais, além de dois pedestres provisórios com passada animada, entidade 3D de Lys com respiração e gestos de fala aprimorados, modelo cúbico GeckoLib, textura própria, seis animações iniciais, câmera com acompanhamento do veículo, plano baixo no impacto, órbitas no salão, diálogo ramificado, texto progressivo, opção de pular, redução de flashes, legendas visuais opcionais para os quatro eventos sonoros e efeitos curtos por estágio. As legendas podem ser alternadas pelo botão da cena ou pela tecla C, independentemente do volume. O áudio pode ser ligado/desligado pelo botão da cena ou pela tecla M; o volume segue o controle principal de sons do Minecraft. Os efeitos atuais reutilizam eventos de som do jogo como camada provisória.
- **Pendente:** trilha e efeitos sonoros originais em assets próprios, voz (decisão ainda em aberto), sincronização labial, animação articulada do protagonista/pedestres/veículo, expressões faciais avançadas e inspeção multiplayer dentro de um cliente Minecraft real.
- **Limite da câmera:** a trajetória atual usa amostragem determinística por estágio e a perspectiva do jogador; ainda não é um sistema geral de trilhas editáveis com múltiplos rigs de câmera.
- **Limite dos cenários:** a rua e o salão são sets temporários montados com blocos Minecraft; não são regiões permanentes do mapa nem fatos geográficos de Verden.
- **Assets:** o modelo, a textura e as animações de Lys ficam diretamente em `src/main/resources/assets/verden_world`. A produção não depende de Blockbench ou Blender.

A cena termina no ponto inicial configurado de Verden, em Flerin. Não concede dinheiro, propriedade, emprego ou classe inicial. O conteúdo narrativo desta adaptação não altera o cânone dos livros.
