# 100 novidades de transporte, comércio e viagem

Esta entrega acrescenta um catálogo de **100 elementos novos**, distribuídos em dez categorias com dez entradas cada. Não são apenas nomes em uma lista: o catálogo alimenta o cálculo de peso da carga, capacidade de remessa, assentos de passageiros e demanda das bancas. As definições são conteúdo de gameplay, não afirmações de cânone.

## 1–10. Carga
1. Sacos de grãos
2. Barril de farinha
3. Caixa de pães
4. Caixa de raízes
5. Barril de peixe fresco
6. Caixa de peixe defumado
7. Feixe de madeira
8. Rolo de couro
9. Engradado de rações
10. Barril de ensopado

## 11–20. Estradas e estações
11. Estalagem de estrada
12. Posto de muda
13. Oficina de rodas
14. Forja de caminho
15. Armazém coberto
16. Portão de pedágio
17. Posto de guarda
18. Pátio de estábulos
19. Oratório de viajantes
20. Feira de estrada

## 21–30. Portos e instalações
21. Cais de águas profundas
22. Píer de pesca
23. Carreira naval
24. Guindaste portuário
25. Alfândega
26. Ateliê de velas
27. Cordoaria
28. Casa de práticos
29. Doca seca
30. Farol costeiro

## 31–40. Melhorias navais
31. Quilha reforçada
32. Porão ampliado
33. Vela sobressalente
34. Cordame de tempestade
35. Cartas náuticas
36. Bússola de bordo
37. Bomba de porão
38. Guincho de convés
39. Compartimento fresco
40. Lanternas de sinalização

## 41–50. Melhorias de carruagem
41. Banco acolchoado
42. Capota impermeável
43. Eixo reforçado
44. Aros de ferro
45. Molas de suspensão
46. Bagageiro externo
47. Suportes de lampião
48. Mantas de viagem
49. Baú trancado
50. Compartimento médico

## 51–60. Contratos comerciais
51. Grãos Flerin–Veroogh
52. Madeira Veroogh–Montainezz
53. Pescado Okse–Flerin
54. Couro Jord–Grandeza
55. Rações Juttok–Okse
56. Provisões Maariz–Ost Sirener
57. Pão Geerd–Hejury
58. Raízes Hjam–Rodi
59. Minério Minas de Yettus–Rodi
60. Carga Porto de Jord–Jord

## 61–70. Acontecimentos de rota
61. Ventos favoráveis
62. Corrente transversal
63. Nevoeiro costeiro
64. Frente de tempestade
65. Detritos flutuantes
66. Velas suspeitas no horizonte
67. Sinal de farol
68. Maré favorável
69. Cordame danificado
70. Parada de reabastecimento

## 71–80. Bancas de mercado
71. Banca do padeiro
72. Banca de hortaliças
73. Banca do peixeiro
74. Banca de madeira
75. Banca do curtidor
76. Banca de refeições
77. Banca de ervas
78. Banca do oleiro
79. Banca do alfaiate
80. Banca do encadernador

## 81–90. Funções de tripulação
81. Timoneiro
82. Vigia do mastro
83. Contramestre
84. Mestre de carga
85. Marinheiro de velas
86. Cozinheiro de bordo
87. Carpinteiro naval
88. Navegador
89. Prático do porto
90. Grumete

## 91–100. Serviços de passageiros
91. Partida em horário marcado
92. Guichê de passagens
93. Conferência de bagagens
94. Compartimento familiar
95. Assento prioritário
96. Carruagem noturna
97. Parada de descanso
98. Escolta de estrada
99. Entrega de encomendas
100. Achados e perdidos

## Integração funcional desta etapa

- Os dez tipos de carga têm pesos diferentes. Peixe fresco e madeira ocupam mais capacidade do que pães e raízes.
- As estações rodoviárias, instalações portuárias, melhorias de navio/carruagem e funções de tripulação alimentam os limites de remessa por modal.
- Os serviços de passageiros definem o teto de assentos adicionais da rede de carruagens.
- As bancas de mercado adicionam procura diária para pão, raízes e pescado.
- Cada remessa passa por um manifesto: a quantidade carregada é limitada pelo estoque de origem, pelo peso unitário e pela capacidade do transporte.
- O manifesto é aplicado à transferência persistente dos estoques; não cria mercadorias.
- Quando um veículo é materializado, itens reais são colocados nos slots de seu inventário persistente e debitados do estoque regional de origem. O jogador pode abrir o porão/baú e descarregar a mercadoria.

## Limite técnico importante

Os slots visíveis do inventário já recebem mercadorias reais quando carroças, carruagens e embarcações são materializadas; a carga é debitada do estoque de origem. A etapa ainda não faz a entidade percorrer fisicamente o caminho completo entre as coordenadas das localidades nem descarregar automaticamente no destino. A inspeção visual e a interação de abertura do porão precisam de teste no cliente.
