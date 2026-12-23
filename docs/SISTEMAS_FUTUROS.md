# Sistemas futuros — vida em Verden

Este documento registra a direção de sistemas maiores que serão desenvolvidos em etapas. O conteúdo abaixo é planejamento, não funcionalidade já disponível nem cânone confirmado.

## Princípios

- O jogador deve poder viver em Verden sem precisar seguir uma campanha de combate.
- Sistemas sociais precisam reagir ao contexto local e às ações observáveis, não funcionar como barras abstratas sem consequência.
- Estado importante deve ser persistente por personagem e salvo no mundo.
- A interface de acesso permanece concentrada no painel único `/verden`; não criar uma coleção de comandos separados.
- Não alterar nem duplicar a construção de Flerin durante estas etapas.
- Separar cânone confirmado, adaptação de gameplay e conteúdo original de preenchimento.

## Economia e comércio — fundação anterior

- Carteira persistente por personagem.
- Dinheiro inicial continua em zero; não conceder salário ou recompensa inicial sem uma fonte definida.
- Moeda, preços e conversão devem ser padronizados antes de abrir lojas.
- Comerciantes e estoques precisam de identidade, localidade, inventário e regras de reposição.
- Preços podem considerar oferta, demanda, distância e reputação, mas isso será uma adaptação de simulação, não uma regra canônica presumida.

## Moradia e propriedade

### Aquisição
- Comprar lotes em cidades, vilas e assentamentos.
- Comprar casas prontas quando estiverem disponíveis.
- Consultar placa, corretor, proprietário ou interface local para ver preço, tamanho, estado e regras do imóvel.
- Permitir alugar ou hospedar-se antes de o jogador ter condições de comprar.

### Construção e vida doméstica
- Construir no lote adquirido, com limites definidos pela localidade.
- Reformar, ampliar e decorar a casa.
- Guardar itens, dormir, cozinhar, cultivar e receber visitantes.
- Vincular propriedades ao personagem e persistir a posse.
- Proteger terrenos e interiores contra alterações de terceiros, respeitando permissões de servidor.

### Integrações
- Carteira e transações.
- Comerciantes, materiais de construção e serviços.
- NPCs, vizinhança e regras urbanas.
- Futuramente: aluguel, impostos, manutenção e imóveis comerciais.

## Crime e justiça

### Detecção e denúncia
- Definir ações e infrações por tipo, gravidade e contexto.
- Distinguir propriedade privada, espaços públicos, áreas restritas e locais protegidos.
- Testemunhas precisam estar presentes e ter condições de perceber o ato.
- Denúncias e evidências podem gerar suspeita; não tornar as autoridades oniscientes.
- Identificação do autor deve depender do que foi observado ou comprovado.

### Resposta das autoridades
- Guardas e autoridades vinculados a uma cidade ou jurisdição.
- Reação proporcional: advertência, abordagem, investigação, perseguição, captura, multa ou prisão.
- Prisão com local, duração, condições de saída e possibilidade de fiança, se essas regras forem aprovadas.
- A letalidade deve ser excepcional e definida pelas leis, gravidade e contexto do local — não uma reação automática a qualquer infração.

### Honra e reputação
- Honra: avaliação mais ampla da conduta do personagem.
- Reputação: percepção social situada, que pode variar entre localidades, grupos e NPCs.
- Crimes testemunhados ou comprovados afetam a reputação de quem teve conhecimento do fato; rumores podem se espalhar com alcance e confiabilidade limitados.
- Consequências: comerciantes podem recusar atendimento, moradores podem evitar o personagem, guardas podem reconhecê-lo e serviços podem ficar indisponíveis.
- Possibilidade de reparar danos, cumprir pena, pagar multas ou reconstruir confiança, conforme o sistema futuro.

## Ordem de implementação sugerida

1. Exibir e consolidar o saldo já armazenado na ficha do personagem.
2. Implementar transações seguras e um primeiro comerciante de teste fora de Flerin.
3. Modelar lotes e imóveis com IDs estáveis, coordenadas, localidade, preço, estado e proprietário.
4. Integrar compra de lote/casa e proteção de propriedade.
5. Criar NPCs com relações, testemunhas e memória de acontecimentos.
6. Implementar leis locais, denúncias, autoridades e prisão.
7. Integrar honra e reputação às relações e ao comércio.

## Limites atuais

- O personagem já possui campos de dinheiro e propriedades na ficha, mas a economia, as transações e a compra de imóveis ainda não estão implementadas.
- Não existe ainda sistema de testemunhas, crime, autoridades, prisão, honra ou reputação.
- Não alterar Flerin; os primeiros testes desses sistemas deverão usar localidades secundárias ou áreas de teste isoladas.
