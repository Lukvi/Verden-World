# Introdução cinematográfica — Verden: Uma Segunda Vida

## Fluxo implementado

1. **Cidade moderna:** skyline urbano em camadas, fachadas e janelas iluminadas, rua em perspectiva, pedestres estilizados e silhueta neutra do protagonista.
2. **Acidente:** veículo se aproxima com faróis e movimento de câmera simulado; a transição usa clarão, sem ferimentos ou violência gráfica.
3. **Salão branco:** composição de mármore, colunas, arcos, luz volumétrica estilizada, partículas e uma presença luminosa simbólica de Lys.
4. **Primeira conversa:** quatro perguntas possíveis, com respostas diferentes.
5. **Apresentação de Verden:** Lys apresenta o mundo e oferece quatro assuntos para o jogador perguntar.
6. **Despedida:** Lys convida o jogador a escolher o próprio caminho.
7. **Identidade livre:** o jogador escolhe um nome de personagem; a aparência acompanha a skin atual do Minecraft.

A personalidade de Lys é gentil. A conversa mistura leveza, humor discreto e seriedade. O diálogo não transforma a morte em piada nem obriga o jogador a aceitar uma missão heroica.

## Funcionamento técnico

- A introdução abre somente em mundos que usam VerdenChunkGenerator.
- O progresso individual é salvo por UUID no estado persistente do Overworld.
- O jogador pode retomar a cena ao reconectar; o servidor valida cada avanço e cada escolha.
- O jogador fica imóvel e invulnerável durante a sequência, sem pausar o servidor ou interromper outros jogadores.
- Há opção de pular a cena.
- O nome escolhido é salvo, aplicado ao nome exibido sobre o personagem e usado no cabeçalho do painel /verden.
- A criação não impõe raça, classe, profissão, origem, biografia ou história.
- O jogador pode usar sua skin normal do Minecraft para definir a aparência.

## Limites honestos desta versão

- É uma cutscene 2D estilizada e animada dentro da interface do Minecraft, não uma cena 3D com câmera livre e modelos renderizados no mundo.
- A cidade, o veículo e o salão são ilustrações procedurais desenhadas por código; não são cenários físicos exploráveis.
- Ainda não há trilha musical ou efeitos sonoros originais, voz de Lys, sincronização labial, ajuste de velocidade do texto ou editor de skin dentro do mod.
- O editor de aparência é delegado à skin do perfil Minecraft; o mod não altera a skin da conta.
- A introdução termina no spawn configurado de Verden, em Flerin. Não cria uma nova origem, propriedade ou emprego.
- A morte, o salão de recepção e a travessia entre mundos são elementos narrativos desta adaptação do mod, não fatos estabelecidos nos livros Prelúdio e Agouro. A presença luminosa não define a aparência canônica de Lys.

## Próximos refinamentos possíveis

- Cenários 3D com câmera cinematográfica e personagens animados.
- Pacote de áudio original com música por ato e efeitos ambientais.
- Configurações de acessibilidade para velocidade de texto, legendas e reduzir flashes.
- Pré-visualização do avatar e atalho para abrir as opções de skin do Minecraft.

## Migração planejada para a produção 3D

A versão 2D permanece como fallback até que a sequência 3D esteja integrada e validada em cliente. A nova produção será renderizada em tempo real no Minecraft, não será um vídeo pré-renderizado.

- Modelos de personagens e animações: GeckoLib; arquivos editáveis de origem em Blockbench.
- Câmera: controlador cinematográfico próprio, com trilhas de keyframes, cortes, easing, foco e alternância entre planos gerais, médios e close-ups.
- Cenários: sets 3D montados em área de cena isolada, com carregamento e limpeza controlados; nenhum jogador ou construção do mundo normal deve ser afetado.
- Áudio: trilhas e efeitos em OGG, falas em arquivos separados por personagem/linha, legendas sincronizadas e mixagem configurável. Voz ainda não escolhida.
- A cena deve continuar individual por jogador em multiplayer; pular, reconectar e concluir não pode interferir nos demais.
- Acessibilidade mantida: opção de reduzir flashes, legendas, controle de volume e possibilidade de pular.
- A aparência da Lys terá um conceito original para esta adaptação. O conceito não estabelece nem altera o cânone de *Prelúdio* e *Agouro*.

O plano técnico e a lista de arquivos estão em [Produção cinematográfica 3D](PRODUCAO_CINEMATOGRAFICA_3D.md) e [Assets cinematográficos](ASSETS_CINEMATICOS.md).

## Primeiro asset 3D integrado

A primeira versão de modelo de Lys já existe como asset GeckoLib no projeto, com textura, rig e seis animações iniciais. Também foi registrada uma entidade de teste e seu renderer. Ela ainda não aparece na cutscene: a integração com o controlador de cena e a câmera será a próxima etapa. A introdução 2D continua como fallback até a sequência 3D estar pronta.
