# Catálogo de 1.000 atividades comunitárias

O catálogo contém exatamente mil atividades originais da adaptação Minecraft, organizadas em dez pilares, com cem atividades por pilar:

1. Vida doméstica
2. Sociedade e vizinhança
3. Serviços e ofícios urbanos
4. Economia e comércio
5. Exploração
6. Combate e patrulha
7. Magia e Aura
8. Livros e conhecimento
9. Vida tranquila, cultivo e animais
10. Festas e eventos

Cada atividade possui identificador estável, cena, ação, destino lógico e descrição. A seleção diária é determinística por identificador do morador e dia do mundo, evitando aleatoriedade inconsistente e permitindo que a conversa do habitante apresente um plano diferente ao longo do tempo.

O ofício direciona o morador ao pilar correspondente: agricultores para vida tranquila, guardas para combate, magos para magia, bibliotecários para conhecimento, comerciantes para economia, artesãos para serviços urbanos, entre outros. Os habitantes agora mencionam uma atividade comunitária planejada ao conversar com o jogador. Durante o período central do dia, também se deslocam para o destino lógico dessa atividade; esta movimentação usa somente chunks já carregados e tenta aproveitar estações de trabalho compatíveis que existam nas proximidades.

**Limite honesto:** o catálogo e a seleção diária estão implementados e conectados às conversas. Os destinos são identificadores lógicos e a animação atual é uma ação genérica de rotina; nem todas as mil tarefas possuem ainda interação exclusiva, recompensa ou infraestrutura de bloco própria. Isso será desenvolvido por etapas, sem apresentar dados catalogados como sistemas completos.
