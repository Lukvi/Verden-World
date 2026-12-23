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

Arquivos de autoria ficam em uma pasta de produção fora de `src/main/resources`, preservando `.bbmodel`, arquivos Blender, fontes de áudio, sessões de gravação e notas de exportação. Os nomes acima são alvos de organização; assets ainda não foram criados.

## Entregáveis por personagem

### Lys — prioridade máxima

- [ ] Projeto editável Blockbench (`.bbmodel`).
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
- [ ] Projeto-fonte Blockbench editável.
- [ ] Refinamento facial, mãos e acabamento de tecido.
- [ ] Prova visual em cliente e ajuste de proporções.

O autor não precisa instalar ferramentas nem editar arquivos para a produção avançar. Blockbench/Blender são ferramentas internas de autoria e podem ser usados pela equipe de desenvolvimento; o teste dentro do Minecraft será solicitado apenas quando houver build de teste.
