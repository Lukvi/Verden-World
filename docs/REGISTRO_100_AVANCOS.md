# Registro de avanços do Verden-World

Este registro contabiliza entregas funcionais, recursos, integrações e verificações já presentes no branch. Os números separam partes verificáveis de sistemas maiores; não significam commits independentes. Valores, receitas e comportamentos identificados como adaptação de gameplay não são apresentados como cânone dos livros.

## Cozinha e comércio

1. Receita de ensopado de viagem com carne bovina.
2. Receita com bacalhau.
3. Receita com frango.
4. Receita com coelho.
5. Receita com porco.
6. Receita com carneiro.
7. Receita com salmão.
8. Receita vegetal com beterraba.
9. Receita com peixe tropical.
10. Segunda combinação vegetal com batata assada.
11. Trigo disponível no mercado regional.
12. Pão disponível no mercado regional.
13. Madeira disponível no mercado regional.
14. Bacalhau disponível no mercado regional.
15. Ensopado de viagem disponível no mercado regional.
16. Cenoura disponível no mercado regional.
17. Frango assado disponível no mercado regional.
18. Couro disponível no mercado regional.
19. Caixote decorativo disponível no mercado regional.
20. Paginação do mercado para consultar nove produtos sem comprimir as linhas.
21. Pedido comunitário para repor cenouras.
22. Pedido comunitário para preparar provisões de frango.
23. Pedido comunitário por couro para reparos.
24. Pedido comunitário por caixotes de transporte.

## Construção e espaços públicos

25. Novo bloco decorativo de caixote de madeira.
26. Receita de fabricação com tábuas de qualquer madeira.
27. Blockstate próprio do caixote.
28. Modelo de bloco próprio.
29. Modelo de item próprio.
30. Tradução portuguesa do caixote.
31. Tradução inglesa do caixote.
32. Caixotes integrados às bancas de Flerin.
33. Caixotes integrados às bancas de Jord.
34. Caixotes integrados ao pátio logístico do Porto de Jord.
35. Caixotes de suprimentos associados aos quadros comunitários.
36. Caixote liberado como assento no perfil SitOnEverything do modpack.
37. Quadro comunitário com forma de colisão correspondente ao modelo.
38. Quadro comunitário configurado como não opaco.
39. Altura de colocação dos quadros corrigida para apoiar os postes no solo.
40. Quadros renderizados depois das estruturas principais para evitar sobrescrita.
41. Posições de quadros ignoram localidades pendentes ou não resolvidas.

## Cobertura das localidades e sociedade

42. Classificação centralizada de localidades aptas a receber população.
43. Capitais reconhecidas como assentamentos.
44. Cidades-montanha reconhecidas.
45. Vilas reconhecidas.
46. Vilas-porto reconhecidas.
47. Vilas militares reconhecidas.
48. Ilhas-vila reconhecidas.
49. Ilhas-cidade reconhecidas.
50. Minas reconhecidas como locais de trabalhadores.
51. Florestas deixam de receber população civil automaticamente.
52. Torres e pontos de interesse isolados deixam de receber população civil automaticamente.
53. Geração de habitantes usa a classificação compartilhada.
54. Rotinas de habitantes usam a mesma classificação.
55. Jogadores espectadores não provocam geração de residentes.
56. Uma localidade não recebe duas passagens de população no mesmo tick por causa de jogadores próximos.
57. Rotina de atividade/trabalho para figurantes genéricos.
58. Rotina de convivência social.
59. Rotina de visita a áreas de comércio.
60. Rotina curta de deslocamento para viajantes.
61. Rotina de pausa e descanso.
62. Eventos comunitários aproximam habitantes de áreas públicas.
63. Eventos comerciais influenciam a rotina dos habitantes.
64. Eventos de viagem influenciam a rotina dos habitantes.
65. Eventos de descoberta influenciam a rotina dos habitantes.
66. Eventos de clima interrompem deslocamentos de figurantes.
67. Rotinas só consultam localidades próximas de jogadores.
68. Rotinas não forçam carregamento de chunks.
69. Destinos verificam espaço livre para os pés.
70. Destinos verificam espaço livre para a cabeça.
71. Destinos verificam piso sólido e ausência de fluido.
72. Habitantes podem olhar para blocos de armazenamento e bancadas durante visitas ao mercado.
73. Viajantes receberam gestos ambientais próprios.

## Fauna e encontros

74. Cuidado de animais concede XP uma vez por animal, por jogador, por dia de Verden.
75. O limite diário de cuidado usa os dados persistentes de cooldown.
76. Entradas antigas de cooldown de cuidado são podadas quando expiram.
77. Mineração concede XP somente quando o jogador usa uma picareta.
78. Coleta reconhece o tag completo de flores, incluindo variedades além da classe básica.
79. Fauna ambiente não usa plantações como piso de spawn.
80. Jogadores espectadores não provocam novos spawns de fauna.
81. Eventos regionais de clima suspendem novos grupos de fauna.
82. A exclusão de fauna urbana considera apenas assentamentos, não qualquer ponto de interesse.
83. Encontros de licantropos ignoram jogadores espectadores.
84. Encontros de licantropos evitam o entorno de assentamentos.
85. Encontros de licantropos evitam pisos perigosos, como magma, fogueiras e estalagmites.

## Equipamentos, magia e combate

86. Cilindro de pressão recebeu classe de item funcional.
87. Cilindro cria impulso em área sobre entidades deslocáveis.
88. Impulso do cilindro não causa dano nem destrói blocos.
89. Cilindro consome uma unidade e tem recarga.
90. Cilindro recebeu receita própria.
91. Dardo explosivo recebeu classe de item funcional.
92. Dardo causa dano direto em alvos vivos.
93. Dardo causa dano menor em área próxima.
94. Dardo empurra entidades deslocáveis não vivas.
95. Dardo só quebra blocos dentro do limite de dureza definido.
96. Dardo protege blocos com entidade/inventário.
97. Dardo respeita a permissão de modificação do jogador.
98. Dardo consome uma unidade e tem recarga.
99. Dardo recebeu receita própria.
100. Habilidade de raio recebeu feedback sonoro próprio.
101. Habilidade de fogo recebeu feedback sonoro próprio.
102. Habilidade de cura recebeu feedback sonoro próprio.

## Qualidade e validação

103. Testes do mercado cobrem os nove produtos.
104. Testes verificam demanda comunitária por hortaliças.
105. Testes verificam redução de oferta de peixe em eventos de clima.
106. Testes verificam provisões em eventos de viagem.
107. Testes verificam oferta de caixotes em eventos comerciais.
108. Testes do núcleo cobrem a classificação de vilas, minas, cidades e pontos de interesse.
109. Testes verificam cobertura de quadros comunitários em dezesseis localidades.
110. Testes verificam a altura de apoio dos quadros no solo.
111. O pipeline valida a sintaxe de todos os JSONs de recursos.
112. O pipeline verifica as dez variações de receita do ensopado.
113. O pipeline verifica assets e traduções dos novos objetos e equipamentos.
114. O pipeline verifica o entrypoint de progressão e os mixins de pesca e fabricação.

## Limites conhecidos

- Os quadros e caixotes têm posições de geração configuradas; a validação automatizada verifica as posições e recursos, mas ainda falta inspeção visual em um cliente Minecraft real para confirmar o resultado em cada cidade.
- O cilindro, o dardo, suas receitas, danos, recargas e efeitos são adaptações de gameplay inspiradas nos itens descritos nos livros.
- O Leviatã já possui entidade aquática, modelo cúbico segmentado próprio, animação ondulatória procedural, mandíbula móvel, textura pixel art procedural 128×128 e renderer dedicado. A descarga de ondas tem alcance e recarga testados. Permanecem pendentes inspeção visual no cliente, refinamento artístico e uma política canônica/criteriosa de encontros e aparição natural; a entidade não deve ser espalhada automaticamente por oceanos sem validação do autor.
- O build do mod foi aprovado no head `4f40748dae95dcf934e80acde13923640f5da223`, incluindo a distribuição revisada de equipamentos dos moradores.

115. A maioria dos moradores comuns permanece desarmada; viajantes e uma minoria podem portar equipamento, sem transformar a população inteira em combatentes.
116. A licantropia só registra infecção em jogadores e aldeões elegíveis; animais e outros mobs sem transformação implementada não ocupam o estado persistente.
117. A patrulha de Nagdaar detecta criaturas hostis próximas, interrompe temporariamente a ronda e alerta jogadores próximos com sinal sonoro/visual e mensagem localizada.
118. Alertas da patrulha usam recarga por mundo para evitar repetição e sobreposição de avisos.

119. A percepção da patrulha de Nagdaar exige linha de visão e raio esférico de 18 blocos; os testes rejeitam falsos positivos nos cantos da consulta cúbica.

120. Patrulhas também reconhecem licantropos de Verden como ameaças; a detecção não depende exclusivamente da classe vanilla `HostileEntity`.

121. Alertas de patrulha distinguem licantropos de outras criaturas hostis, com mensagens localizadas em português e inglês e testes para a seleção da mensagem.


122. Entregas do quadro comunitário guardam cópia dos slots do jogador e restauram o inventário se a retirada de itens ou a confirmação do pedido falhar.
123. Produção de oficinas confirma a quantidade real de insumos removidos e produtos inseridos; qualquer divergência restaura integralmente o depósito.
124. Moradores podem ocupar assentos livres do Another Furniture durante descanso, permanência doméstica e convivência social.
125. A integração usa a entidade de assento e as regras de disponibilidade do mod parceiro, com classes Minecraft resolvidas pelos tipos do runtime Fabric e sem dependência de compilação.
126. Falhas de versão/API da integração de assentos são tratadas como recurso opcional indisponível, sem impedir o carregamento do Verden-World.
127. Verificações de regressão cobrem ocupação, espaço livre, carregamento de chunks, compatibilidade de runtime e liberação do assento quando a rotina muda.

128. Moradores desmontam automaticamente quando o destino da agenda muda, antes de a navegação ser reiniciada.
129. A entidade de assento do Another Furniture conclui sua própria remoção no tick seguinte ao desmontar, preservando a atualização do sinal analógico do móvel.

130. Moradores também podem usar cadeiras do Handcrafted por meio da interface `SittableBlock` e da entidade `Seat` do próprio mod.
131. Assentos Handcrafted verificam ocupação, espaço livre, chunks carregados e limpam a entidade corretamente se a montagem falhar.

132. A introdução mantém rua e salão como cenários 3D no mundo Minecraft; a tela de diálogo não redesenha cenários 2D por cima deles.
133. Rotinas que deixam descanso, permanência doméstica ou convivência desmontam tanto de assentos Another Furniture quanto Handcrafted; testes de regressão protegem as duas integrações.

134. Acampamentos de estrada verificam se todos os chunks ocupados pela barraca já estão carregados antes de ler ou alterar blocos, evitando carregamentos laterais ao redor do viajante.

135. Immersive Furniture: verificações agora cobrem assentos ocupados, criação da entidade oficial, montagem do residente e descarte de assentos órfãos quando a montagem falha.
136. A compatibilidade de assentos permanece opcional em runtime: falhas de reflexão/API são isoladas e não interrompem as rotinas gerais dos habitantes.

137. Residentes podem sentar em móveis do Immersive Furniture usando a pose SITTING definida pelo próprio móvel e a entidade SittingEntity oficial; offsets, ocupação, chunks carregados e desmontagem por mudança de rotina são tratados pela compatibilidade de runtime.

138. Encontros de estrada agora tentam o próximo ponto candidato quando o spawn do viajante falha; a entidade não inserida é descartada, e somente um spawn confirmado encerra a busca.
139. A suíte de regressão valida a recuperação de falhas no spawn de viajantes e mantém verificações de ciclo de vida de assentos Immersive Furniture em um bloco Python corretamente delimitado.

140. Fauna ambiente tenta outros pontos candidatos quando a criação ou inserção de um animal falha; entidades rejeitadas são descartadas e a população não desiste após a primeira posição inválida.

141. Malhas locais agora acompanham o raio urbano: capitais, cidades de montanha e localidades menores usam espaçamentos próprios, evitando que vilas compactas recebam apenas uma avenida em cruz. O teste de Villaes verifica ruas paralelas nos dois lados do centro para preservar quarteirões conectados; espaçamentos e traçados continuam adaptações de gameplay.

142. Rotinas de moradores, patrulhas e ciclos de fauna consultam o relógio persistente do Overworld, mantendo horários, eventos e calendário coerentes ao trocar de dimensão; os intervalos continuam sendo adaptações de gameplay.
143. O poste urbano de Verden possui geometria cúbica própria, textura do mod, registro como bloco/item e colisão alinhada aos cinco cuboides do modelo; a malha de ruas usa esse poste em vez da lanterna vanilla.
144. Bancos públicos de madeira usam modelo cúbico e textura pixel art próprios, receita e loot table; cruzamentos de assentamentos recebem assentos no lado oposto aos postes e o modpack permite sentar neles. A distribuição urbana é uma adaptação de gameplay.
145. Ajuda cotidiana aceita coelho assado e torta de abóbora; a política limita a cura à vida realmente perdida e testa valores inválidos e bônus de afinidade. A interação continua sendo uma adaptação de gameplay.
146. O diálogo de ajuda dos moradores agora lista os alimentos adicionais aceitos pelo sistema de cura, incluindo refeições próprias do mod; uma verificação automatizada impede divergência entre orientação e mecânica. É uma adaptação de gameplay.
147. A oficina rural de Tomás também prepara batatas assadas no defumador, consumindo batatas físicas do armazenamento e produzindo um alimento já aceito na ajuda aos moradores; receita e integração são adaptações de gameplay.
148. Villaes passou a ter três bancas físicas na praça central, integradas ao catálogo de comerciantes, ao acesso por proximidade e ao estoque regional persistente. O catálogo agora cobre doze bancas em quatro localidades; posições e comércio local são adaptações de gameplay, não coordenadas canônicas.
149. O HUD de Aura recebeu moldura própria, glifo pixel art e medidor segmentado em doze partes, mantendo sincronização com o valor autoritativo do servidor e respeitando a opção de ocultar a interface vanilla. A representação visual é uma adaptação de gameplay.
150. O HUD de Aura limita o valor recebido ao máximo autoritativo antes de desenhar e calcula o percentual com aritmética de 64 bits, evitando barras inconsistentes por valores extremos; verificações de regressão cobrem a saturação e o overflow. A representação e os limites continuam sendo adaptação de gameplay.
151. O cálculo do HUD de Aura foi extraído para `AuraHudPolicy`, com normalização de valores recebidos, proteção de overflow, percentual e medidor segmentado. `AuraHudPolicyChecks` cobre valores negativos, máximos inválidos, limites inteiros e quantidade de segmentos; a rotina passou a integrar as verificações automáticas. Esta política é uma adaptação técnica de gameplay, não uma regra canônica dos livros.
152. O medidor segmentado de Aura calcula o preenchimento diretamente pela razão entre valor atual e máximo, usando `long` para evitar overflow e preservando progresso fracionário que se perdia ao arredondar primeiro para percentual inteiro. Testes cobrem avanço parcial e limites inteiros extremos; trata-se de refinamento técnico de HUD, não de regra canônica.

153. O Leviatã recebeu entidade aquática própria, atributos de chefe, perseguição e ataque, modelo cúbico segmentado com animação ondulatória e textura pixel art procedural gerada pelo próprio mod. A criatura foi registrada sem spawn automático em localidades específicas: a distribuição depende de confirmação literária e futura adaptação de encontro oceânico.

154. O Grimório passou a exibir sigilos pixel art originais para famílias visuais de cura, fogo/raio, proteção, sombras e magia arcana. A classificação é apenas apresentação de interface e não cria escolas ou regras mágicas novas no cânone.
155. A atribuição de residências dos moradores agora evita repetir buscas extensas quando ainda não há cama construída: aplica intervalo de 600 ticks com cache limitado, consulta chunks carregados uma vez por coluna horizontal e deduplica camas por conjunto. O morador continua tentando encontrar uma casa física existente, sem gerar ou sobrescrever construções. Os limites e o intervalo são adaptações técnicas de desempenho, não regras canônicas.
156. O modelo do Leviatã ganhou animação procedural da mandíbula, com movimento sutil integrado ao ciclo da criatura, e teste de regressão para garantir que a peça esteja vinculada ao modelo. É refinamento visual de gameplay; não altera a descrição canônica.
157. A validação de endereços residenciais passou a consultar a população carregada sob demanda: moradores cujo endereço persistido aponta para chunk ainda descarregado retornam sem executar consulta espacial; buscas por novas camas só consultam vizinhos depois do cooldown. A lista de residentes é reutilizada durante a varredura, preservando a reserva de camas e sem carregar chunks. Otimização técnica, não regra canônica.
158. Os recursos da introdução de Lys agora possuem verificações automatizadas de integridade: JSON do rig e das animações, existência das seis animações usadas pela entidade, correspondência entre ossos animados e ossos do modelo e assinatura/dimensão do atlas PNG 128×128. É uma proteção de qualidade dos assets, sem alterar a narrativa ou acrescentar cânone.
159. O ofício de carpintaria agora tem duas etapas no mesmo posto: transforma toras em tábuas e, quando o depósito já possui tábuas suficientes, fabrica caixotes próprios de Verden. O serviço seleciona a primeira receita com insumos e espaço disponíveis; os caixotes entram no manifesto de consignação e no estoque/negociação regional já existente. É uma cadeia de produção e comércio de gameplay, não um preço ou costume canônico.
160. O script de verificações agora valida que os identificadores do registro de avanços sejam únicos e estritamente crescentes. Isso evita que ciclos autônomos registrem duas entregas sob o mesmo número e preserva a rastreabilidade do desenvolvimento; é uma proteção de manutenção, não conteúdo de jogo.
161. A presença física de comerciantes passou a cobrir todas as bancas já construídas nos mercados de Flerin (seis), Veroogh (cinco) e Jord (cinco), mantendo as três bancas da praça de Villaes. Os NPCs continuam surgindo apenas com jogadores próximos, em chunks carregados e no horário comercial, e abrem o mercado regional pelo painel /verden. Coordenadas e horários são adaptações de gameplay; os mercados e suas arquiteturas permanecem referências separadas conforme a auditoria de cânone.
162. O Grimório agora trata explicitamente um Tomo sem classes registradas: em vez de acessar uma lista vazia e encerrar a tela com erro, apresenta um estado vazio estilizado e uma mensagem clara. Um teste de regressão verifica que a guarda antecede o acesso indexado. É robustez de interface; não altera classes, habilidades nem cânone.
163. O estado vazio do Grimório também protege a interação: cliques nas áreas dos seletores são ignorados com segurança quando não há classes registradas. O teste de regressão agora verifica a proteção tanto na renderização quanto no tratamento de cliques, evitando exceções em telas sem dados.
164. A população ambiente deixou de exigir uma cama atribuída para existir: figurantes locais podem aparecer também em assentamentos cujas casas ainda não foram construídas/identificadas. A rotina continua tentando encontrar moradia sem bloquear trabalho, circulação e convívio durante o dia; sem endereço, o descanso os mantém no local em segurança. Isso permite que cidades em desenvolvimento não pareçam vazias, sem gerar casas automaticamente nem reivindicar construções de jogadores. É adaptação de gameplay, não afirmação canônica.
165. O Grimório ganhou navegação por teclado: A/D alternam caminho, W/S alternam trilha, setas esquerda/direita percorrem habilidades, Enter solicita aprendizado e 1–4 equipam nos slots. Os controles são exibidos na própria tela; Escape continua fechando o Grimório mesmo quando o Tomo está vazio. O servidor continua validando aprendizado e equipamento.
166. O painel /verden agora pode ser navegado pelo teclado: setas esquerda/direita e Tab alternam entre as oito abas, Shift+Tab percorre no sentido inverso, Home/End vão à primeira/última aba e Escape mantém o fechamento padrão. Os atalhos são indicados no cabeçalho. Também foi protegida a interação da aba RPG quando o catálogo de classes está vazio, evitando acesso inválido mesmo que a tela renderize corretamente o estado vazio. São melhorias de interface e robustez, sem alterar cânone ou regras de progressão.
167. O HUD de Aura agora sinaliza reservas em 25% ou menos com uma paleta âmbar, enquanto mantém o violeta no estado normal. O alerta usa mudança estática de cor, sem flashes ou pulsos, e a regra foi isolada em AuraHudPolicy com testes para Aura esgotada, limite de 25%, 26% e máximo inválido. A mudança é visual e não altera consumo, regeneração ou valores de Aura.
168. A responsável pela taverna de Villaes agora atende pedidos diretos: ao interagir com Mønters no inventário, o jogador pode comprar um Ensopado de Viagem por quatro moedas; o pagamento é retirado integralmente antes da entrega, e o modo criativo não consome moeda. Sem moedas, a interação continua como conversa; outros residentes não vendem a refeição. O ensopado já existia como item próprio, com modelo e atlas do mod, e já integrava o mercado regional e a ajuda aos residentes. Preço e atendimento são adaptações de gameplay, não cânone.
169. Corrigida uma verificação de regressão do HUD de Aura que ainda esperava a assinatura antiga do glifo. O HUD já recebia as cores dinâmicas de Aura baixa, mas o teste procurava a chamada anterior sem parâmetros de cor e interrompia a suíte antes do build. A asserção agora verifica a chamada com as cores normal/âmbar, sem alterar o comportamento visual ou os valores de Aura.
170. O Atlas de Verden agora marca a posição atual do jogador no mapa e calcula distância em linha reta e rumo aproximado até a localidade selecionada, usando o mesmo referencial de coordenadas do gerador de terreno. A lista de localidades ganhou navegação por teclado (setas, Page Up/Down, Home e End), e os detalhes foram compactados para não encobrir as instruções em resoluções menores. A projeção, os oito rumos, distâncias, posições fora do raster e entradas inválidas têm testes próprios. A distância exibida não representa caminho caminhável nem altera o sistema de exploração.
171. As rotinas dos residentes nomeados de Flerin e da responsável pela taverna de Villaes deixaram de depender da atribuição bem-sucedida de uma cama para continuar funcionando. A descoberta de moradia continua sendo tentada e, quando há cama, o residente ainda se desloca até ela; quando não há, trabalho e convívio seguem normalmente e o descanso interrompe a navegação e mantém o morador no local seguro. Nenhuma casa ou cama é criada automaticamente, e nenhuma construção do jogador é reivindicada. É uma correção de robustez e adaptação de gameplay, não cânone.
172. A responsável pela taverna de Villaes recebeu uma animação de saudação própria no modelo cúbico de residentes: quando está parada, mantém o braço direito elevado em um gesto lento e discreto; ao caminhar, a pose retorna à passada normal. Os eixos de rotação são redefinidos a cada quadro para impedir acúmulo de pose. É acabamento visual de gameplay para Lina, sem acrescentar fatos canônicos.
173. A verificação do HUD de Aura foi alinhada à política compartilhada AuraHudPolicy: o cliente usa isLow para decidir a paleta e o teste agora verifica essa chamada e a troca violeta/âmbar. Isso elimina uma segunda asserção obsoleta que ainda exigia o cálculo percentual direto no renderer, sem modificar a política ou o desenho do HUD.
174. O Atlas e a bússola agora rejeitam coordenadas não finitas nas conversões de posição, distância e rumo. Isso impede que valores NaN ou infinitos sejam convertidos silenciosamente em pixels ou direções aparentemente válidas. Foram acrescentados casos de regressão para origem NaN, distância infinita e rumo NaN. É robustez de navegação; não altera a escala do mapa nem a localização das cidades.
175. A introdução ganhou efeitos sonoros curtos para a cidade, a transição, o despertar no salão e a chegada; o jogador pode silenciar/reativar pelo botão da cena ou pela tecla M, e o volume respeita o controle principal de sons do Minecraft. Os efeitos atuais reutilizam eventos de som do Minecraft como camada provisória; trilha e assets sonoros originais continuam pendentes.
176. A patrulha de Nagdaar recebeu textura pixel art procedural própria (64×64), com elmo, peitoral, tecido verde-musgo, latão e couro; o registro é feito no cliente e não depende de PNG externo. A aparência é adaptação de gameplay, sem estabelecer uniforme canônico.
177. O modelo cúbico dos habitantes agora inclui escudo e lança como partes 3D condicionais da patrulha de Nagdaar; os acessórios usam UVs próprios na textura procedural e permanecem invisíveis para os demais perfis.
178. Tomás agora também pode compostar excedente de cenouras no composteiro para gerar farinha de osso, além das sementes. A entrada é consumida e a saída respeita os limites reais do inventário; receita e mapeamento foram cobertos por teste. É uma extensão de gameplay, não uma prática atribuída pelo cânone.
179. A reconciliação de comerciantes duplicados agora mantém o NPC mais próximo da banca, usando UUID como desempate estável. A política trata distâncias inválidas como prioridade inferior e ganhou testes para proximidade, empate e NaN/infinito; isso evita que a ordem incidental de consulta de entidades escolha outro comerciante a cada carregamento.
180. Comerciantes físicos receberam textura pixel art procedural 64×64 própria e acessórios cúbicos condicionais (gorro e avental) no modelo humanoide de Verden. A paleta de lona, creme, couro e latão é uma adaptação visual de gameplay; não estabelece uniforme canônico. O gorro usa UVs reservados da sobrecamada, sem reaproveitar os pixels do rosto; o avental 3D também recebeu uma região UV livre, isolada do tronco e das pernas. Registro e verificações estruturais foram adicionados.
181. Durante atividades sociais, residentes agora procuram outro morador próximo primeiro e, na ausência dele, reconhecem o jogador mais próximo em até sete blocos. Espectadores são ignorados; o olhar e o gesto são apenas feedback de gameplay, sem criar diálogo ou vínculo canônico. A integração ganhou verificação estrutural automatizada.
182. A atenção social dos residentes agora considera somente jogadores não espectadores a até sete blocos e com linha de visão desobstruída. A seleção ocorre entre os jogadores visíveis, evitando que um visitante atrás de uma parede impeça o reconhecimento de outro que esteja ao alcance. A verificação estrutural foi atualizada; é refinamento de gameplay, sem conteúdo canônico novo.
183. O atendimento de Lina agora confirma a venda do ensopado de viagem com gesto de braço e resposta sonora discreta, somente depois da cobrança e da entrega. A verificação estrutural garante a ordem das operações; o feedback é uma adaptação de gameplay e não adiciona conteúdo canônico.
184. As rotinas dos figurantes agora armazenam por 200 ticks a posição caminhável de destino, por residente e atividade. A cache reutiliza a infraestrutura limitada e dimensionalmente segura já existente, valida chunks carregados e revalida o piso antes do uso. O teste estrutural protege a integração e a busca original permanece como fallback.
185. Adicionada a jardineira urbana de Verden: modelo cúbico próprio com vaso, terra e folhagem em camadas, colisão limitada ao recipiente, duas texturas pixel art 16x16, receita, loot, registro e item no grupo do mod. Verificação estrutural cobre os recursos e registros.
186. Corrigidos quatro erros de compilação expostos pelo build real: tipo de alvo hostil, sobrescrita final da respiração aquática, importação da política de partida de viajantes e falso positivo do CI causado por pipeline sem pipefail. Adicionadas verificações estruturais para impedir regressão.
187. A jardineira urbana recebeu registro de renderização cutout no inicializador do cliente para exibir corretamente os pixels transparentes da folhagem; verificação estrutural adicionada.
188. A moeda Mønter recebeu ícone pixel art 16×16 próprio, medalhão dourado com marca “M”, modelo de item com UV completo e testes de assinatura/dimensões/UV para remover a dependência do atlas provisório.
189. Lina, responsável pela taverna de Villaes, agora usa textura pixel art procedural exclusiva 64×64, com paleta verde-mar, linho, ocre e cobre, em vez da textura genérica compartilhada pelos figurantes. O atlas é gerado e registrado diretamente no cliente, sem PNG externo ou ferramenta de modelagem. A aparência é identidade visual de gameplay, não informação canônica dos livros; teste estrutural verifica paleta, perfil e registro antes do renderer.
190. Corrigido o modelo de Lina: os acessórios cúbicos de gorro e avental agora ficam visíveis também para o perfil `VILLAES_TAVERN_HOST`, sem alterar a textura individual. O teste de regressão verifica que ambos os acessórios consideram o perfil da anfitriã da taverna.
191. A taverna de Villaes agora usa três módulos de mesa cúbicos próprios do mod, com tampo e pedestal, colisão correspondente, textura pixel art procedural 32×32, receita de fabricação e loot de retorno. O mobiliário é registrado no catálogo, traduzido em pt-BR e inglês e integrado à estrutura gerada; o teste de Villaes e as verificações de assets protegem modelo, registro, posicionamento e recursos. É adaptação visual/de gameplay, não detalhe canônico novo.
192. O atendimento de Lina agora exige intenção explícita: agachar e interagir abre o pedido do ensopado; carregar Mønters não interrompe mais uma conversa comum. O cardápio informa o preço mesmo sem saldo, a resposta de falta de dinheiro foi corrigida e os testes cobrem intenção, perfil e limites de pagamento. A interação e o preço são adaptações de gameplay, não costumes canônicos.
193. A taverna de Villaes recebeu duas banquetas próprias em modelo cúbico de cinco partes, textura pixel art procedural 32×32, colisão, receita e loot. Os assentos genéricos anteriores foram substituídos na estrutura; registro, traduções e testes de geometria, recursos e posicionamento foram integrados. São peças visuais de gameplay, sem atribuição de costumes novos ao cânone.
194. A aba de economia do painel /verden agora informa como pedir o ensopado de Lina: agachar e interagir, por 4 Mønters. A orientação é limitada à largura do painel e possui teste estrutural para evitar divergência com o serviço. É instrução de interface de gameplay, não costume canônico.
195. As quatro linhas longas do caderno de cozinha na aba `/verden` agora são limitadas à largura útil do painel. Isso impede que a lista de ingredientes-base, carnes, peixes e combinações vegetais ultrapasse a área de conteúdo. Uma verificação estrutural protege cada linha contra regressões. Melhoria de interface de gameplay, sem alteração de receitas ou cânone.
196. A aba Vida do painel `/verden` foi atualizada para refletir toda a produção atual de Ivo: tábuas, mesas de taverna, banquetas e caixotes. Um teste estrutural compara a descrição com essa lista, evitando que a interface fique desatualizada quando a cadeia de carpintaria evolui. Adaptação de interface de gameplay, sem alteração canônica.
197. A documentação interna da política de produção de Ivo foi alinhada às receitas atuais: as etapas de marcenaria agora descrevem explicitamente a fabricação de mesas, banquetas e caixotes, em vez de chamar a produção de caixotes de segunda etapa única. Correção de manutenção/documentação da adaptação de gameplay.
198. As banquetas próprias da taverna de Villaes agora permitem que o jogador sente ao interagir. A interação cria uma entidade de assento invisível e temporária, impede ocupação simultânea, posiciona o passageiro sobre o tampo e remove o assento quando o jogador se levanta ou a banqueta deixa de existir. O comportamento é uma adaptação funcional de gameplay, não um costume canônico dos livros.
199. A verificação de ocupação das banquetas foi estreitada à área física do assento. Antes, a expansão da caixa podia tratar banquetas vizinhas como se fossem a mesma cadeira, impedindo dois jogadores de se sentarem lado a lado. O teste estrutural agora protege a área local de cada assento. Correção de gameplay, sem impacto no cânone.
200. Ao tentar usar uma banqueta ocupada, o jogador agora recebe uma mensagem curta na barra de ação em vez de uma interação silenciosamente ignorada. O texto foi localizado em português e inglês e protegido por verificações estruturais. Adaptação de usabilidade, sem alteração canônica.
201. O sistema de conversas dos residentes passou a localizar saudações iniciais e familiares, identidade RPG, observações climáticas, ferimentos, rumores regionais e marcos de afinidade em PT-BR e EN-US. Os diálogos continuam associados aos perfis de gameplay existentes; nenhuma fala nova foi atribuída a personagens canônicos dos livros. Teste estrutural verifica as 53 chaves de tradução e a inclusão do nome do morador nas falas.
202. A introdução agora oferece legendas visuais independentes para os efeitos de cidade, transição, salão e chegada. O controle fica disponível junto às opções de som, texto e flashes e pode ser alternado pela tecla C; as seis novas chaves estão localizadas em PT-BR e EN-US e são verificadas pelo script de núcleo. É um recurso de acessibilidade da adaptação, sem adicionar fatos ao cânone.
203. Reservas de oficinas agora são exclusivas por residente e estação ativa: ao mudar de bancada, as reservas anteriores daquele morador são liberadas; se não houver posto alcançável, todas as reservas dele são descartadas. A política preserva reservas de outros NPCs e a estação atual. Testes unitários cobrem troca de posto, liberação total e isolamento entre moradores. Adaptação de simulação de rotina, sem afirmação canônica.
204. Mobiliário dos pequenos parques passou a usar os blocos próprios `verden_bench` e `street_lamp`, com modelos e texturas já existentes no projeto, em vez de escadas, cercas e lanternas vanilla como aparência final. Os testes verificam a presença dos IDs próprios, quantidade mínima, determinismo e independência das bordas de chunks. Adaptação de ambientação, sem estabelecer cânone.
205. A troca de estação de trabalho dos moradores agora é atômica: primeiro verifica se o novo posto está livre; somente depois libera a reserva anterior e confirma a nova. Se outro NPC já ocupa a estação desejada, o solicitante mantém seu posto atual. Teste de regressão cobre o conflito e a troca bem-sucedida.
206. Os interiores residenciais gerados em Flerin substituíram os antigos marcadores de mesa e assento (placa de pressão e escada) pelos blocos próprios `tavern_table` e `tavern_stool`. A banqueta mantém sua interação de sentar já implementada. `FlerinChecks` agora verifica a presença mínima de mesas e banquetas próprias nas casas, além das camas e baús existentes. Adaptação de ambientação e mobiliário, sem estabelecer cânone.
207. Os bancos públicos `verden_bench` agora permitem sentar usando a mesma entidade temporária de assento já utilizada pelas banquetas. A entidade foi ajustada para reconhecer os dois blocos de apoio e continuar removendo assentos sem passageiro ou sem mobiliário. O teste estrutural verifica a interação nos dois tipos e preserva a funcionalidade existente da banqueta. Adaptação de gameplay.


208. Figurantes em rotinas sociais podem procurar e ocupar bancos públicos próprios dos parques de assentamento; assentos ocupados por jogadores ou outros moradores são respeitados, e o NPC desmonta ao mudar para outra atividade. É uma adaptação de gameplay, sem atribuir costumes canônicos às localidades.

209. A seleção de bancos nas rotinas sociais agora exclui assentos já ocupados antes de definir o destino do morador. A mesma verificação é reutilizada no embarque para fechar a janela entre busca e uso; assim, figurantes procuram outro banco livre em vez de se acumularem diante de um assento ocupado por jogador ou NPC. Teste estrutural cobre a seleção e a validação final. É refinamento de gameplay, sem estabelecer costumes canônicos.

210. Diálogos de residentes agora consultam rumores e acontecimentos usando a região do próprio morador, não a posição do jogador. Isso evita notícias regionais incoerentes quando uma conversa ocorre perto da fronteira entre localidades. O check estrutural protege a origem correta dos rumores. Ajuste de contextualização de gameplay, sem criar fatos canônicos.

211. As rotinas próprias de Amália, Tomás e Ivo em Flerin agora também procuram os bancos dos parques durante suas janelas sociais. A seleção usa os mesmos pontos determinísticos, valida chunks carregados e ocupação, caminha até a aproximação segura e mantém o residente sentado enquanto a atividade continua; sem banco disponível, preserva o destino social anterior. A rotina genérica e a rotina dos moradores nomeados compartilham a política de permanência no assento, protegida por verificações estruturais. Adaptação de gameplay, sem atribuir hábitos canônicos aos personagens.

212. A aba Pessoa do painel `/verden` agora permite percorrer todos os vínculos conhecidos, em páginas de dois moradores, em vez de exibir apenas os dois primeiros. Os controles anterior/próximo respeitam os limites e a página é normalizada quando a lista muda; o teste estrutural verifica navegação, índice e chamada de renderização. É melhoria de interface para o sistema social de gameplay, sem alterar dados canônicos.

213. A tela da introdução encerra o áudio exclusivo da etapa ao ser removida, incluindo avanço, conclusão ou pulo da sequência. O check estrutural protege a limpeza do som junto com a restauração de HUD e campo de visão. Melhoria técnica de acessibilidade/imersão, sem alteração do conteúdo canônico.

214. A barra de habilidades impede equipar a mesma habilidade em vários espaços: ao escolher outro espaço, a habilidade é movida e o anterior é liberado. A política normaliza listas antigas ou incompletas, mantém o limite de espaços e possui testes próprios. Adaptação de gameplay/UI, sem alterar as regras canônicas do Tomo.

215. O HUD de magia passa a exibir o atalho atualmente configurado pelo jogador em cada espaço da barra, em vez de presumir Z/X/C/V. Isso mantém os indicadores coerentes com remapeamentos e controles personalizados. Melhoria de interface/acessibilidade, sem alteração de cânone ou de mecânica.
 
216. Viajantes figurantes criados pela população ambiente agora recebem o mesmo prazo de permanência dos encontros de estrada. Antes, somente viajantes surgidos em encontros ocasionais tinham partida programada; os viajantes ambientes recém-criados podiam permanecer indefinidamente porque o prazo padrão era aplicado apenas ao carregar NBT antigo. A correção programa a saída no momento do spawn e mantém moradores permanentes fora dessa regra. Adaptação de ciclo de vida de gameplay, sem definir rotas ou costumes canônicos.
