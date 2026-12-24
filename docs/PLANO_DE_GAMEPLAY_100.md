# Backlog de gameplay — 100 entregas

Este documento transforma a direção de gameplay em uma fila de implementação. Não é declaração de conteúdo já implementado. Cada item deve ser integrado aos sistemas existentes, com persistência, validação no servidor e testes.

## Princípios de aceitação

- O jogador pode viver em Verden sem seguir uma campanha, escolher classe ou entrar em combate.
- Atividades geram consequências e progressão legíveis; evitar grind obrigatório.
- Sistemas devem conversar entre si: NPCs, economia, calendário, viagens, missões, propriedades e progressão.
- Dados persistentes precisam de limites, migração compatível e proteção contra duplicação/abuso.
- O servidor valida recompensas, compras, missões, combate e alterações no mundo.
- O cânone dos livros é fonte de fatos; números, balanceamento e mecânicas novas são adaptações explicitamente identificadas.
- Nenhuma implementação pode substituir construções do jogador ou forçar carregamento de chunks.
- Cada entrega deve incluir testes automatizados e, quando envolver cliente, validação visual no Minecraft.

## Fila de 100 ideias

### A. Vida cotidiana e liberdade
1. Início sem profissão, dinheiro, propriedade ou destino obrigatório.
2. Necessidades de fome, sede, descanso, higiene e conforto com efeitos graduais.
3. Reputação social individual e regional.
4. Comprar, alugar, construir e reformar moradias.
5. Despesas recorrentes e pagamentos por serviços.
6. Rotina pessoal com compromissos opcionais.
7. Inventário pessoal para documentos, lembranças e pertences.
8. Amizades, rivalidades, romances e confiança.
9. Estilos de vida combináveis: comércio, artesanato, exploração e aventura.
10. Consequências cotidianas persistentes.

### B. Profissões e economia do trabalho
11. Catálogo de profissões opcionais.
12. Aprendizagem e progressão de aprendiz.
13. Técnicas, ferramentas e receitas profissionais desbloqueáveis.
14. Trabalhos temporários remunerados.
15. Contratos com prazo, requisitos e pagamento.
16. Administração de estabelecimentos e contratação.
17. Agricultura com plantio, irrigação, colheita e venda.
18. Criação e manejo de animais.
19. Produção artesanal com cadeia de materiais.
20. Contabilidade de negócios, despesas, estoque e lucro.

### C. Combate e sobrevivência
21. Progressão de combate por desempenho real.
22. Bloqueio, esquiva, aparo e contra-ataque.
23. Ferimentos com consequências contextualizadas.
24. Condições como sangramento, veneno, atordoamento e queimadura.
25. IA de inimigos com perseguição, recuo, cerco e defesa.
26. Chefes com padrões e fases identificáveis.
27. Equipamentos especializados com funções distintas.
28. Preparação de expedições e provisões.
29. Perigos ambientais e proteção adequada.
30. Morte com consequências configuráveis e recuperação possível.

### D. Magia e habilidades
31. Progressão mágica por prática.
32. Afinidades e especializações sem impor classe.
33. Composição de efeitos, alcance, intensidade e duração.
34. Interação mágica com ambiente e objetos.
35. Dano mágico a entidades e estruturas respeitando permissões.
36. Barreiras defensivas com propriedades distintas.
37. Magia de cura, suporte, purificação e enfraquecimento.
38. Custos, limites e contrajogo para poderes fortes.
39. Treinamento mágico com desafios seguros.
40. Combinações, neutralizações e reações entre poderes.

### E. Exploração e aventura
41. Expedições com preparação, objetivo e retorno.
42. Ruínas, cavernas, passagens e locais secretos.
43. Tesouros com procedência, descrição e utilidade.
44. Mapas físicos compráveis, encontráveis e atualizáveis.
45. Diário de lugares, criaturas e descobertas.
46. Viagens com duração, provisões e planejamento.
47. Encontros dinâmicos durante deslocamentos.
48. Regiões que exigem preparação específica.
49. Coleta especializada, caça, pesca e mineração.
50. Reconhecimento por descoberta e catalogação.

### F. Sociedade e NPCs
51. Memória individual de interações relevantes.
52. Personalidades e temperamentos distintos.
53. Relações autônomas entre moradores.
54. Famílias e lares persistentes com camas separadas.
55. Confiança que libera informações e serviços.
56. Reações sociais a ações públicas.
57. Rumores que circulam por redes de moradores e viajantes.
58. Necessidades próprias dos NPCs.
59. Interações sociais com opções e consequências.
60. Memória duradoura de acontecimentos importantes.

### G. Missões e histórias
61. Pedidos gerados por necessidades reais dos moradores.
62. Missões encadeadas com consequências.
63. Histórias pessoais opcionais dos NPCs.
64. Escolhas que alteram relações e oportunidades.
65. Soluções alternativas por diálogo, investigação, magia ou combate.
66. Investigação com evidências e relatos comparáveis.
67. Contratos de risco e recompensa.
68. Eventos comunitários e celebrações.
69. Oportunidades ocultas descobertas organicamente.
70. Diário de objetivos e compromissos não linear.

### H. Comércio e propriedade
71. Preços regionais por oferta, procura e distância.
72. Rotas comerciais terrestres, fluviais e marítimas.
73. Escassez e excedentes com efeitos persistentes.
74. Lojas administráveis pelo jogador.
75. Barganha influenciada por contexto e reputação.
76. Transporte físico de mercadorias.
77. Investimentos em oficinas e negócios.
78. Serviços bancários e empréstimos.
79. Propriedades sem sobrescrever construções existentes.
80. Economia de NPCs com renda, consumo e circulação de dinheiro.

### I. Progressão e personalização
81. Atributos evolutivos.
82. Árvores de habilidades e especializações.
83. Progressão livre sem classe obrigatória.
84. Equipamentos com qualidade, propriedades e durabilidade.
85. Artesanato avançado por conhecimento e ferramentas.
86. Personalização de roupas e aparência.
87. Títulos por feitos e reconhecimento.
88. Coleções e catálogos.
89. Conquistas contextualizadas.
90. Progressão horizontal que desbloqueia possibilidades.

### J. Mundo vivo e sistemas avançados
91. Calendário com estações e eventos integrados.
92. Acontecimentos dinâmicos que alteram localidades.
93. Segurança regional e patrulhas.
94. Criminalidade, testemunhas, investigação e justiça.
95. Facções e organizações compatíveis com a época/cânone.
96. Conflitos regionais com consequências sociais e econômicas.
97. Equipes, compartilhamento de recursos e divisão de recompensas.
98. Eventos cooperativos.
99. Persistência do mundo com simulação limitada e eficiente fora de área.
100. Modo de vida livre, sem campanha ou destino obrigatório.

## Ordem de execução

1. **Fundação de gameplay:** progressão, especializações, atributos, combate e magia.
2. **Loops jogáveis:** missões, exploração, profissões e atividades econômicas.
3. **Simulação social:** memória, relações, famílias, rotinas e serviços de NPCs.
4. **Mundo persistente:** economia regional, viagens, eventos, segurança e justiça.
5. **Integração e balanceamento:** painel /verden, multiplayer, acessibilidade, otimização e testes de cliente.

## Estado inicial conhecido

Já existem bases para progressão por dez habilidades cotidianas, exploração persistente, reputação regional, mercado, pedidos comunitários, viagens, rotinas de NPCs, oficinas e eventos regionais. Esses sistemas devem ser ampliados e conectados antes de criar sistemas paralelos.

Ainda não considerar concluídos apenas por existir uma classe ou serviço: interface, persistência, migração, exploração de casos-limite, multiplayer e teste visual são critérios separados.

## Registro de implementação

Atualizar este documento a cada lote com:
- itens concluídos e commits;
- arquivos e sistemas afetados;
- testes executados e resultados;
- limitações conhecidas;
- distinção entre cânone e adaptação de gameplay.

Não marcar uma ideia como concluída por documentação ou scaffolding isolado: deve existir comportamento jogável verificável.
