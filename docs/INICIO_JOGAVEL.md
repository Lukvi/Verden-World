# Início jogável — Verden-World

## Requisitos

- Minecraft Java 1.21.1.
- Fabric Loader 0.16.0 ou superior.
- Fabric API compatível com 1.21.1.
- GeckoLib 4.9.6.
- Handcrafted 4.0.3, Another Furniture 4.0.2 e Immersive Furniture 0.5.0+1.21.1.
- JAR do Verden-World obtido da execução bem-sucedida mais recente da branch `feature/verden-panel-events`.

Os mods de terceiros devem ser baixados de suas páginas oficiais; o repositório não redistribui esses arquivos.

## Começar

1. Coloque todas as dependências e o JAR do Verden-World em `mods/`.
2. Abra Minecraft 1.21.1 pelo perfil Fabric.
3. Crie **um mundo novo** e selecione o tipo de mundo **Verden**.
4. Ative comandos para testes. Ao entrar, a introdução individual começa automaticamente.
5. A abertura começa numa rua urbana 3D construída com blocos: prédios, vitrines, calçadas, faixa de pedestres, árvores, postes, carro e uma figura anônima em estilo Minecraft. Ao avançar, o carro aparece junto à faixa e a figura está caída, encenando o acidente sem violência gráfica.
6. Ao abrir os olhos, você é levado a uma sala branca real, construída em 3D com blocos do Minecraft. Lys aparece como personagem 3D animada; escolha perguntas e avance pelos diálogos.
7. Ao terminar, escolha o nome do personagem. A aparência usa a skin que você já selecionou no Minecraft.
8. O jogador retorna ao ponto inicial de Flerin e pode explorar livremente. Não recebe dinheiro, casa, propriedade, profissão, classe ou passado definidos pelo mod.

## Recuperação de introdução

Se uma sessão ficar presa numa etapa da abertura, um administrador pode executar `/verden intro reset`. O comando limpa os cenários temporários, retorna ao ponto salvo antes da introdução e reinicia a primeira cena. Ele preserva o nome escolhido anteriormente.

## Controles da introdução

- Clique nas opções de diálogo para escolher uma pergunta.
- Use **Continuar** para avançar.
- **Pular cena** encerra a introdução e libera o jogador.
- **Texto rápido/normal** altera a velocidade de exibição.
- **Flash reduzido** reduz os clarões de transição.

O progresso é salvo por jogador. Se desconectar durante a introdução, o estágio é retomado ao entrar novamente.

## Limites conhecidos

Esta é uma primeira versão jogável experimental. A cidade e o salão são sets 3D temporários construídos no mundo; Lys usa modelo GeckoLib próprio. A câmera utiliza a perspectiva do jogador com trajetórias interpoladas por estágio, incluindo aproximação, órbita e tremor amortecido; ainda não há rig de câmera independente nem keyframes editáveis. O veículo continua sendo uma composição de blocos movida pelo servidor, não uma entidade articulada. Áudio original, voz e sincronização labial permanecem pendentes. A versão ainda precisa de teste visual dentro do cliente Minecraft. Não trate o estado de compilação do CI como validação de funcionamento em jogo.
