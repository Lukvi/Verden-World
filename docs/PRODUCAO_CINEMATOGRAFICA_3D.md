# Produção cinematográfica 3D — Verden: Uma Segunda Vida

## Objetivo

Substituir gradualmente a abertura 2D por uma cutscene 3D em tempo real, dentro do Minecraft 1.21.1 Fabric. A cena terá personagens modelados, cenários tridimensionais, câmera cinematográfica controlada por keyframes, animações, vozes (a definir), trilha original, efeitos sonoros e escolhas interativas.

**Meta visual:** realismo estilizado com acabamento de fantasia cinematográfica, materiais bem definidos, silhuetas legíveis, expressões faciais e iluminação dramática. “Qualidade AAA” é a referência de direção artística, não uma promessa de fidelidade gráfica idêntica a um jogo AAA: o resultado depende do renderizador do Minecraft, shaders instalados e hardware do jogador.

## Decisões já tomadas

- Estilo: realista estilizado.
- Lys: aparência original decidida pela direção de arte do projeto; precisa de aprovação do autor antes de ser considerada final.
- Personalidade: gentil; diálogo mistura humor discreto, emoção e seriedade.
- Voz: ainda não escolhida.
- Produção: 3D em tempo real, não vídeo pré-renderizado.
- Abertura 2D atual: permanece como fallback até a nova versão passar por testes dentro do cliente.

## Direção de arte inicial de Lys

**Conceito provisório, exclusivo desta adaptação:** figura feminina adulta, presença serena e expressiva; pele em tom quente; cabelo longo e escuro, fluido; olhos âmbar luminosos; vestes brancas em camadas com prata, pérolas e detalhes inspirados em conchas e ondas. A luz deve vir de forma sutil dos olhos, dos detalhes do traje e da iluminação da cena, não de um brilho branco que apague o rosto.

Evitar: visual genérico de “anjo com asas”, excesso de coroas/auréolas, vestido branco sem textura, proporções de boneca, brilho que esconda as expressões e aparência infantilizada.

**Importante:** é apenas uma proposta visual de produção. Não é afirmação sobre a aparência canônica de Lys nos livros. O modelo final só será fechado após o autor ver e aprovar o conceito.

## Arquitetura técnica escolhida

### 1. Personagens e animações

- GeckoLib 4.9.6 para Fabric 1.21.1 como biblioteca de animação 3D.
- Modelos e animações criados em Blockbench com o plugin GeckoLib Models & Animations.
- Formato exportado: geometria GeckoLib JSON, animações JSON e texturas PNG.
- Preservar sempre o arquivo editável `.bbmodel`.
- Criar rigs com ossos nomeados de forma estável: raiz, tronco, cabeça, braço_esq/dir, antebraço_esq/dir, mão_esq/dir, perna_esq/dir e cabelo/roupa quando necessário.
- Animações iniciais de Lys: idle respirando, idle olhando, falar, gesto acolhedor, apontar/indicar o horizonte, surpresa suave, tristeza/empatia e despedida.
- Protagonista: modelo neutro substituível, sem impor gênero ou aparência ao personagem do jogador. A personalização visual será definida depois; não presumir que a skin atual possa ser convertida automaticamente em um modelo cinematográfico de alta fidelidade.

### 2. Câmera cinematográfica

Criar um controlador próprio, separado da lógica de diálogos. Cada plano terá:
- posição inicial/final e rotação;
- duração em ticks e curva de interpolação;
- distância focal/FOV;
- alvo de foco e ponto de interesse;
- transição (corte, fade, dissolução);
- opção de câmera subjetiva ou terceira pessoa.

A câmera será controlada localmente no cliente. O servidor continuará responsável pelo estágio, escolhas e persistência. Não usar teleporte de câmera como substituto de direção cinematográfica. O jogador não poderá mover a câmera durante os planos bloqueados, mas poderá pular a cena.

### 3. Cenários

A produção começa com três sets isolados:
1. Cidade moderna: rua, calçada, fachadas, vitrine, pedestres e veículo.
2. Salão branco: arquitetura ampla, colunas, piso reflexivo estilizado, iluminação volumétrica e partículas discretas.
3. Plano de chegada a Verden: paisagem e ponto de chegada definidos com base em material canônico aprovado.

O método de isolamento (instância de cena/área reservada e limpeza) será implementado antes de colocar cenários no mundo persistente. Nenhum set poderá sobrescrever blocos, entidades ou construções de jogadores. A cidade moderna e o salão são cenários da adaptação narrativa, não locais canônicos.

### 4. Sequência e linguagem de câmera

| Ato | Conteúdo | Planos e movimento |
|---|---|---|
| 01 — Cidade | Pessoa caminhando; cidade viva; detalhe que desperta memória | Plano geral de estabelecimento, travelling lateral, plano de detalhe e acompanhamento por trás |
| 02 — Acidente | Veículo aproxima-se; reação; corte para branco/silêncio | Plano subjetivo breve, close em luz/reflexo, corte de impacto sem mostrar ferimentos |
| 03 — Despertar | Protagonista abre os olhos no salão | Plano desfocado que ganha foco, câmera baixa subindo e plano geral revelando o espaço |
| 04 — Lys | Lys é revelada e conversa com o protagonista | Plano médio, close nas expressões, contraplano e câmera lenta em momentos emocionais |
| 05 — Escolhas | Jogador pergunta; Lys responde com gestos e expressões | Câmera preserva continuidade e enquadra a personagem que fala |
| 06 — Verden | Apresentação do mundo e despedida | Plano de horizonte, movimento de câmera acompanhando o gesto de Lys e transição para o mundo |
| 07 — Identidade | Nome e aparência livres; início do jogo | Câmera volta ao controle do jogador sem classe, profissão, origem ou história imposta |

O roteiro atual é a base narrativa, mas será reescrito para caber em atuação, pausas, respiração, gestos e tempo de fala. Não acrescentar fatos de Verden sem consultar *Prelúdio* e *Agouro*.

### 5. Áudio

- Formato de distribuição recomendado: OGG Vorbis, com arquivos separados por linha de diálogo e por camada musical.
- Uma faixa musical por ato, com transições e ducking sob diálogos.
- Ambiência urbana, passos, tráfego, veículo, transição, reverberação do salão e detalhes mágicos.
- Falas com legendas sincronizadas; áudio nunca será a única forma de receber informação.
- Voz de Lys ainda não foi escolhida. Não gravar/gerar falas definitivas antes da aprovação de timbre e interpretação.
- Respeitar licenças de bibliotecas e efeitos; priorizar gravação original ou conteúdo com licença compatível.

### 6. Organização de código prevista

- `client/cinematic/CinematicDirector`: relógio, estados e sequência de planos.
- `client/cinematic/CinematicCameraController`: posição, rotação, FOV, easing e restauração da câmera.
- `client/cinematic/CinematicSceneManager`: criação, isolamento, carregamento e limpeza dos sets.
- `client/cinematic/CinematicAudioDirector`: música, efeitos, falas e mixagem.
- `client/cinematic/CinematicSubtitleTrack`: legendas sincronizadas.
- `client/cinematic/scene/ModernCityScene`, `WhiteHallScene`, `VerdenArrivalScene`: composição por ato.
- `client/entity/LysCinematicModel` e renderer GeckoLib: modelo e animações.
- Payloads existentes continuam sendo usados para sincronizar início, progresso, escolhas e conclusão com o servidor.

Esses nomes são a organização planejada; não representam classes já implementadas.

## Fases de produção

1. **Pré-produção (agora):** fixar pipeline, dependência, convenções de assets, conceito de Lys e lista de entregáveis.
2. **Prova técnica:** renderizar um modelo GeckoLib em cena, executar uma animação e testar a câmera com movimento suave; validar em cliente 1.21.1.
3. **Lys:** modelagem, textura, rig, expressões e animações essenciais.
4. **Salão branco:** cenário, materiais, luz, partículas e posicionamento dos personagens.
5. **Cidade moderna e acidente:** set, veículo, figurantes, câmera e montagem sem violência gráfica.
6. **Atuação e áudio:** falas, legendas, trilha, efeitos e sincronização.
7. **Integração:** escolhas, salvamento, multiplayer, pular, reconectar, limpeza de cena e fallback.
8. **Polimento:** teste em computadores modestos, qualidade escalável, acessibilidade e inspeção visual do autor.

## O que o autor precisa providenciar

**Para começar, basta instalar:**
- Blockbench: https://www.blockbench.net/
- No Blockbench, instalar o plugin `GeckoLib Models & Animations` pelo menu Plugins.

**Opcional, mas útil:**
- Blender: https://www.blender.org/ — para blockouts, referências de cenário e estudos de iluminação.
- Referências visuais próprias de Verden, caso já existam. Não é necessário produzir modelos nem comprar software.

Não é necessário decidir voz agora. Quando chegar à fase de áudio, será pedido apenas o material realmente necessário: teste de voz/ator ou autorização para voz sintética, conforme a escolha.

## Critérios para considerar a cutscene pronta

- Todos os atos têm modelos e cenário 3D, sem telas 2D fingindo ser a cena.
- A câmera percorre planos com easing e cortes intencionais; não é apenas o jogador olhando de um ponto fixo.
- Lys tem animações de fala e gestos; a boca/expressão responde às falas de forma compatível com o rig.
- Trilha, ambiência, efeitos e legendas estão sincronizados.
- Escolhas continuam funcionais e persistentes.
- Pular e reconectar não quebram o estado do jogador.
- Sets não alteram o mundo persistente nem afetam outros jogadores.
- Há opção de volume, legendas e redução de flashes.
- Build passa e o autor consegue testar dentro do Minecraft. CI verde sozinho não comprova qualidade visual.

## Primeira entrega de produção — Lys

Já foram adicionados ao repositório:
- geometria 3D inicial GeckoLib;
- textura PNG procedural;
- rig articulado inicial;
- seis clips de animação;
- entidade cinematográfica sem IA ou spawn natural;
- renderer GeckoLib registrado no cliente.

O primeiro teste de renderização poderá ser feito com `/summon verden_world:lys_cinematic` em um mundo com o mod instalado. Esse comando serve apenas como teste técnico; a entidade ainda não foi ligada ao palco da cutscene.

**O autor não precisa instalar Blockbench ou Blender.** Essas ferramentas são opcionais para inspeção/edição, não requisitos para continuar o desenvolvimento. O desenvolvimento dos assets, exportação e integração é responsabilidade do projeto.

## Compatibilidade de build

GeckoLib 4.9.6 para Fabric 1.21.1 foi publicado com metadados do Fabric Loom 1.19.6. O build antigo usava Loom 1.7.4 e falhou durante a configuração do Minecraft por incompatibilidade de versão. O projeto foi atualizado para Fabric Loom 1.19.6 e o workflow para Gradle 9.9.3. A validação do novo build ainda está pendente; não considerar resolvido até o CI concluir.

## Nova direção visual de Lys — referência de Iemanjá

A direção visual foi atualizada a pedido do autor: Lys deve lembrar Iemanjá, com predominância de branco e prata. A interpretação será respeitosa e fantástica: presença materna/acolhedora e majestosa, cabelo longo e escuro, tecidos brancos fluidos, joias de pérola, diadema prateado e motivos delicados de conchas/ondas. A paleta pode receber reflexos muito discretos de azul oceânico, mas branco, prata e pérola são dominantes. Não copiar literalmente uma imagem religiosa específica nem transformar a personagem em figura religiosa dentro do cânone de Verden.

A pele mantém tom quente para contraste com o traje claro; expressão gentil e humana, sem aura angelical genérica. As animações de cabelo e tecido devem sugerir uma brisa suave, como movimento de maré.
