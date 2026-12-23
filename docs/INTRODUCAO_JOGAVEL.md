# Introdução jogável — Verden: Uma Segunda Vida

Status: primeira implementação funcional em desenvolvimento.

## Fluxo atual

1. **Cidade moderna:** cena ilustrada em tela cheia, com uma silhueta neutra do jogador e texto narrativo.
2. **Acidente:** transição escurecida e não gráfica; não há representação de ferimentos.
3. **Despertar:** o jogador encontra um salão branco e uma representação luminosa simbólica de Lys.
4. **Primeira conversa:** quatro perguntas possíveis, com respostas diferentes.
5. **Apresentação de Verden:** Lys apresenta o mundo e oferece quatro assuntos para o jogador perguntar.
6. **Despedida:** Lys deseja boas-vindas e o jogador retorna ao mundo.

A personalidade de Lys nesta cena é gentil. O diálogo mistura leveza, humor discreto e seriedade, sem tratar a morte do personagem como piada.

## Funcionamento técnico

- A cena abre apenas em mundos cujo gerador é o VerdenChunkGenerator.
- O progresso é individual por UUID e persistido em IntroductionProgressState, no estado persistente do Overworld.
- O servidor valida cada avanço e cada escolha; o cliente não pode marcar arbitrariamente a introdução como concluída.
- O jogador pode pular a cena. A opção é explícita e o progresso fica concluído.
- Sair do servidor no meio da introdução permite retomá-la no estágio salvo.
- A tela não pausa o servidor, portanto não interrompe a sessão de outros jogadores.
- A antiga abertura automática da ficha RPG foi removida do evento de entrada. A ficha RPG continua disponível pelo fluxo próprio, mas não é usada como criador de personagem obrigatório.

## Limites desta primeira etapa

- A cidade e o salão são cenários 2D estilizados desenhados pela interface; ainda não são ambientes 3D com câmera livre.
- Ainda não há animações de personagem, áudio, trilha sonora ou sincronização labial.
- A representação luminosa de Lys é deliberadamente simbólica; não define sua aparência canônica.
- A introdução termina no spawn normal de Verden. A criação de identidade visual livre (nome/aparência) precisa de uma etapa própria; a ficha RPG atual não deve ser usada como substituta, pois contém escolhas de raça/classe/perícias.
- A morte, o salão de recepção e a travessia entre mundos são elementos narrativos novos desta adaptação do mod, não fatos estabelecidos pelos livros Prelúdio e Agouro.

## Próximas etapas

1. Compilar e validar o fluxo no Minecraft 1.21.1.
2. Criar a etapa de identidade livre sem profissão, origem ou história obrigatória.
3. Substituir as cenas ilustradas por cenários 3D/câmera cinematográfica.
4. Adicionar efeitos sonoros, música original, legendas e opção de velocidade de texto.
5. Adicionar pré-visualização e personalização de aparência, respeitando o sistema de skins do Minecraft.
