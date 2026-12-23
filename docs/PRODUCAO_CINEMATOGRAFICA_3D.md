# Produção cinematográfica — Verden: Uma Segunda Vida

## Regra visual

Toda a abertura 3D deve parecer parte do Minecraft. Modelos feitos com geometria cúbica, proporções estilizadas, texturas pintadas e animações articuladas. A qualidade deve vir da composição, direção de câmera, iluminação, atuação e cenários — não de transformar personagens em humanos hiper-realistas.

## Estado implementado

- A cidade moderna e o acidente já são cenários 3D temporários construídos com blocos nativos; o carro e a figura anônima são composições cúbicas de blocos.
- O encontro no salão já usa cenário tridimensional construído com blocos nativos do Minecraft.
- Lys é uma entidade 3D GeckoLib, com textura branca/prateada e animações de boas-vindas, fala, explicação, empatia e despedida.
- A interface de diálogo fica sobre o mundo renderizado, em vez de substituir o salão por uma imagem.
- O servidor controla os estágios e escolhas; o progresso e a posição anterior do jogador são persistidos.
- A sala é construída numa área elevada reservada por jogador, removida ao terminar/pular a cena, e o jogador retorna à posição original.
- A criação de identidade continua livre: nome escolhido pelo jogador e aparência herdada da skin escolhida no Minecraft; sem classe, profissão, origem, dinheiro ou propriedade iniciais.

## Limites atuais

A integração do salão é a primeira prova funcional de cena 3D, não a cutscene final. A câmera ainda usa a perspectiva do jogador, sem planos com keyframes; o carro e a figura do acidente ainda são montagens estáticas de blocos; não há áudio, voz, lip-sync ou atuação facial avançada. A aparência de Lys continua sendo uma proposta visual desta adaptação até inspeção e aprovação no jogo.

## Próximas entregas

1. Substituir o carro e a figura montados com blocos por entidades 3D articuladas, mantendo a estética Minecraft.
2. Criar câmera cinematográfica com planos, curvas de movimento e restauração segura da visão do jogador.
3. Refinar o modelo Minecraft de Lys: rosto, mãos, mangas, cabelo e expressões.
4. Adicionar legendas temporizadas, efeitos sonoros e trilha original; a voz será decidida depois.
5. Validar multiplayer, reconexão, pular cena, limpeza do cenário e desempenho em cliente real.

O autor não precisa instalar ferramentas de modelagem para jogar ou receber os builds. Blockbench/Blender são opcionais para inspeção ou edição pessoal dos assets.
