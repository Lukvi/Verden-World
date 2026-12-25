# Pacote de assets — produção cinematográfica 3D

Este documento é o contrato de organização para os arquivos artísticos da introdução. Preservar fontes editáveis, exports e licenças. Não adicionar assets de terceiros sem comprovar permissão de uso e redistribuição.

## Estrutura de pastas prevista

```
src/main/resources/assets/verden_world/
  geo/cinematic/
    lys.geo.json
    protagonist_neutral.geo.json
    pedestrian_*.geo.json
    vehicle_*.geo.json
  animations/cinematic/
    lys.animation.json
    protagonist.animation.json
    pedestrian.animation.json
    vehicle.animation.json
  textures/cinematic/
    lys/
      lys_base.png
      lys_emissive.png
    protagonist/
      protagonist_base.png
    city/
      vehicle_base.png
      pedestrian_*.png
  sounds/cinematic/
    music/
    ambience/
    sfx/
    dialogue/
  cinematic/
    scenes/
      modern_city.json
      white_hall.json
      verden_arrival.json
    subtitles/
      pt_br.json
      en_us.json
```

As fontes primárias de autoria e entrega ficam versionadas diretamente em `src/main/resources`: geometria e animações em JSON, texturas em PNG e áudio original em OGG. Arquivos intermediários externos são opcionais e nunca são necessários para compilar, instalar ou jogar. A criação e a integração devem poder ser feitas editando os próprios arquivos do projeto, sem Blockbench ou Blender.

## Entregáveis por personagem

### Lys — prioridade máxima

- [x] Geometria e rig editáveis diretamente no JSON GeckoLib versionado no repositório.
- [ ] Geometria exportada para GeckoLib.
- [ ] Textura base PNG.
- [ ] Textura emissiva PNG, se usada.
- [ ] Rig com ossos de cabeça, tronco, braços, mãos, pernas, cabelo e peças de roupa.
- [ ] Animação idle/respiração.
- [ ] Animação de fala.
- [ ] Animação de gesto acolhedor.
- [ ] Animação de explicação/indicação.
- [ ] Animação de empatia/tristeza.
- [ ] Animação de despedida.
- [ ] Expressões faciais e formas de boca suficientes para a atuação.
- [ ] Teste de silhueta, leitura facial e materiais em luz clara e baixa.

Direção provisória de Lys está em [Produção cinematográfica 3D](PRODUCAO_CINEMATOGRAFICA_3D.md): inspiração estética em Iemanjá, com branco, prata, pérolas, cabelo longo e escuro, diadema e elementos sutis de concha/onda. Não considerar o conceito final sem aprovação do autor.

### Protagonista

- [ ] Modelo neutro e substituível.
- [ ] Animações de caminhada, parada, olhar, despertar e reação.
- [ ] Opção de adaptar aparência sem impor gênero, raça, profissão ou história.
- [ ] Definir como a skin do Minecraft será representada no modelo de cutscene; não prometer conversão automática antes de um protótipo.

### Cidade moderna

- [ ] Módulos de edifícios e fachadas.
- [ ] Calçada, rua, faixa de pedestres, postes e mobiliário urbano.
- [ ] Vitrine/livraria e pequenos detalhes narrativos.
- [ ] Veículo com rodas, faróis e animação de aproximação.
- [ ] Pedestres com ciclos de caminhada e variação visual.
- [ ] Materiais de vidro, metal, concreto e asfalto molhado/seco conforme a direção final.

### Salão branco

- [ ] Colunas, arcos, piso, paredes e elementos de escala.
- [ ] Materiais de mármore/rocha clara sem estourar a exposição.
- [ ] Luzes e partículas com limite de desempenho.
- [ ] Posições de atuação e marcas de câmera.

### Chegada a Verden

- [ ] Escolher local apenas com referência dos livros/mapas aprovada.
- [ ] Modelos de cenário e vegetação correspondentes à região confirmada.
- [ ] Não usar arquitetura ou geografia inventada como se fosse cânone.

## Convenções de exportação

- Modelos GeckoLib: exportar no formato de modelo animado GeckoLib, não como modelo genérico de entidade Java.
- Animações: arquivos JSON exportados pelo plugin GeckoLib; manter nomes de animação estáveis e em minúsculas.
- Texturas: PNG, potência de resolução adequada ao modelo; preferir 2K como teto inicial e testar memória antes de aumentar.
- Áudio final: OGG Vorbis; manter WAV de alta qualidade como master editável fora do pacote.
- Preservar arquivos-fonte e registrar ferramenta/versão usada em cada export.
- Não incluir fontes de áudio, modelos ou texturas sem licença documentada.

## Materiais que o usuário pode enviar

- Referências de aparência de Lys, caso tenha imagens que queira usar como inspiração (não são obrigatórias).
- Referências visuais de cidade moderna e salão branco, se houver preferências.
- Referências de Verden dos livros/mapas para a cena final.
- Mais tarde: vozes gravadas ou decisão sobre voz sintética.

Nenhum desses materiais precisa estar pronto para iniciar a prova técnica. O autor não precisa instalar Blockbench, Blender ou plugins: a criação, exportação e integração dos assets é responsabilidade do desenvolvimento. O teste dentro do Minecraft só será solicitado quando houver uma build pronta.

## Estado real dos assets da Lys

- [x] Geometria GeckoLib inicial (`geo/cinematic/lys.geo.json`).
- [x] Textura atlas PNG 128×128 (`textures/cinematic/lys/lys_base.png`).
- [x] Seis animações iniciais (`animations/cinematic/lys.animation.json`).
- [x] Rig inicial com cabeça, tronco, braços, tranças e saia.
- [x] Entidade e renderer GeckoLib registrados no mod.
- [x] Fonte primária da geometria e das animações disponível em JSON no próprio repositório.
- [ ] Refinamento facial, mãos e acabamento de tecido.
- [ ] Prova visual em cliente e ajuste de proporções.
- [ ] Áudio original da introdução (ambiente urbano, transição e salão); ainda não existem arquivos OGG próprios para essas cenas.
- [x] Verificação automatizada de JSON, rig, nomes de animação, ossos e assinatura/dimensão do PNG integrada a `tools/run_checks.sh`.

O autor não precisa instalar ferramentas gráficas. A produção dos modelos, texturas e animações deve continuar diretamente nos arquivos JSON/PNG/OGG do repositório; Blockbench e Blender não fazem parte do fluxo obrigatório nem são dependências do projeto. O teste dentro do Minecraft será solicitado apenas quando houver build de teste.


## Modelos 3D dos habitantes

Os moradores usam a geometria cúbica própria de `VerdenResidentModel`, definida diretamente em Java com `ModelPartBuilder`; o renderer não instancia `PlayerEntityModel`. A textura é selecionada pelo `ResidentProfile`, usando PNGs próprios versionados em `textures/entity/residents/`. O mercador possui skin pixel art 64×64 dedicada e um gesto de atendimento discreto. Os testes de recursos verificam presença, integridade PNG, dimensão e ligação entre perfil, modelo e renderer.

A geometria usa a API de partes do Minecraft apenas como base técnica. O modelo final, suas proporções, a seleção de textura e os movimentos são controlados pelo código do mod. O licantropo também possui geometria humanoide cúbica própria em `VerdenLycanthropeModel` e atlas pixel art RGBA 128×128 (`textures/entity/lycanthrope.png`); `WolfEntity` é usado somente para navegação e seleção de alvos. O formato bípede e a pelagem cinza são adaptações visuais de gameplay, enquanto porte, musculatura, olhos negros, garras, presas e regeneração seguem as referências dos livros.

## Leviatã — modelo cúbico procedural

- [x] Entidade aquática registrada com atributos próprios.
- [x] Geometria cúbica segmentada construída diretamente com `ModelPartBuilder`.
- [x] Sete segmentos corporais, cabeça, mandíbula, crista, nadadeiras e cauda.
- [x] Animação ondulatória procedural aplicada ao corpo e à cauda.
- [x] Movimento procedural sutil da mandíbula integrado ao ciclo de animação.
- [x] Atlas 128×128 gerado por código Java, sem dependência de ferramentas externas.
- [x] Teste estático de dimensões, correspondência do atlas e empacotamento ABGR exigido por NativeImage.
- [ ] Ajuste de UV por inspeção visual no cliente Minecraft.
- [ ] Animação de ataque e investida.
- [x] Pulso de ondas como habilidade de encontro: partículas de água, afastamento do alvo e recarga; não causa dano adicional nem define spawn automático.
- [ ] Áudio original de rugido; não usar som de criatura vanilla como substituto final.

A geometria e o comportamento são adaptações de gameplay baseadas na descrição literária da serpente marinha. A existência da criatura é canônica; distribuição geográfica, frequência de encontros, valores de combate e efeitos de habilidade são decisões de implementação ainda sujeitas a validação.
