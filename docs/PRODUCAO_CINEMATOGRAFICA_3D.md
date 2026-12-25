# Produção cinematográfica — Verden: Uma Segunda Vida

## Regra visual

A abertura deve parecer parte do Minecraft: volumes cúbicos, proporções estilizadas, texturas pintadas, materiais legíveis e animações articuladas. A qualidade vem da composição, atuação, câmera, iluminação e ritmo — não de anatomia hiper-realista. A produção deve criar e integrar os arquivos diretamente ao repositório; Blockbench e Blender não são dependências nem etapas obrigatórias.

## Estado implementado

- A rua moderna e o acidente são cenários 3D temporários construídos por código com blocos Minecraft.
- Dois carros cúbicos percorrem faixas paralelas em sentidos opostos por atualizações determinísticas de suas composições. A rua tem fachadas reposicionadas, calçadas mais largas, 14 residentes temporários 3D com cinco skins visuais, passeios limitados, gestos sociais e proteção contra interações de combate, além de dois pedestres provisórios feitos de blocos que caminham em sentidos opostos.
- A câmera da rua começa em plano diagonal e acompanha a aproximação do veículo com um dolly curto; o impacto usa um enquadramento baixo e tremor amortecido.
- O salão branco é um set tridimensional isolado por jogador, com piso, colunas, arcos, claraboia e iluminação.
- Lys é uma entidade 3D GeckoLib com geometria cúbica, textura própria e animações de boas-vindas, fala, explicação, empatia e despedida.
- A interface de diálogo fica sobre o mundo renderizado, sem substituir o salão por uma imagem.
- A câmera é dirigida individualmente pelo servidor usando a perspectiva do jogador: acompanha o carro na rua, aplica tremor amortecido na transição e percorre enquadramentos orbitais suaves no salão.
- O servidor controla estágios e escolhas; progresso e posição anterior são persistidos.
- Ao concluir ou pular, o cenário temporário e a entidade de Lys são removidos e o jogador retorna à posição original.

## Limites atuais

A câmera usa trajetórias determinísticas por estágio, não um editor geral de keyframes nem uma entidade de câmera separada. O veículo e o protagonista ainda não são entidades articuladas; o carro é composto por blocos e sua animação é feita pela atualização da composição. O modelo de Lys tem rig e animações iniciais, mas ainda precisa de revisão facial, mãos, tecidos e inspeção em cliente real. Não há trilha, efeitos sonoros originais, voz ou sincronização labial. A redução do clarão e a velocidade do texto já estão disponíveis.

## Próximas entregas

1. Substituir os dois pedestres provisórios feitos de blocos por entidades 3D articuladas e aprofundar os ciclos de caminhada, as conversas em grupo e as variações de comportamento dos 14 residentes; dar ao protagonista um modelo articulado que respeite a skin escolhida.
2. Transformar o carro em entidade 3D com rodas, faróis, suspensão e movimento controlado; adicionar tráfego secundário somente quando a encenação e a segurança da cena estiverem estáveis.
3. Refinar rosto, mãos, mangas, cabelo e expressões de Lys diretamente nos arquivos do projeto.
4. Criar áudio original em OGG e integrar mixagem, legendas temporizadas e controles de volume quando os recursos de áudio estiverem prontos.
5. Validar multiplayer, reconexão, pular cena, limpeza dos sets, desempenho e restauração da câmera em cliente Minecraft real.

## Produção direta de assets

- Geometria GeckoLib em JSON versionado no repositório.
- Texturas próprias em PNG, com atlas e resolução adequados à escala Minecraft.
- Animações GeckoLib em JSON com nomes estáveis.
- Áudio original em OGG quando produzido; não substituir áudio original por sons vanilla e não incluir material de terceiros sem licença.
- Validadores automatizados verificam estrutura do rig, nomes de ossos, animações, dimensões das texturas e presença dos recursos.
- Nenhuma ferramenta gráfica externa é exigida para criar, compilar, instalar ou jogar o mod.
