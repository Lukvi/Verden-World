# RPG de Verden — cânone e adaptação para Minecraft

## Fontes consultadas

- [VerdenSite — Tomo de Raças e Classes](https://github.com/Lukvi/VerdenSite/blob/main/dados.js): fonte mecânica atual de raças, classes, subclasses, habilidades e perícias.
- [Gerador de Fichas Verden RPG](https://github.com/Lukvi/GeradorDeFichasVerdenRPG/blob/main/script.js): confirma o formato da ficha (identidade, raça, até três perícias, classe, subclasse, facção e árvore genealógica) e a seleção de subclasses vinculada à classe.
- [Verden — livros](https://github.com/Lukvi/verden-livros): fonte narrativa para manifestações mágicas e técnicas de combate.
- [VerdenFightGame — referência de poderes](https://github.com/Lukvi/VerdenFightGame/blob/main/GDD/References/Powers-Reference.md): inventário de poderes observados nos livros, com distinção explícita entre canônico, adaptação e ponto ainda não confirmado.
- [VerdenSite — combate e ficha do jogador](https://github.com/Lukvi/VerdenSite): uso de dados, vida, armas, defesas, grimório e condições.

## Catálogo fiel importado

O arquivo `src/main/resources/data/verden_world/rpg/canon.json` contém uma cópia estruturada dos dados atuais de `RACAS`, `CLASSES` e `PERICIAS` do Tomo.

- 11 entradas de raça, incluindo as raças marcadas como escondidas.
- 17 classes e 45 subclasses, com restrições de equipamento, descrições e habilidades.
- Perícias e atributo-chave correspondente.
- Textos originais das habilidades preservados, incluindo dados de dano, duração e usos diários.

Não substituir nomes ou habilidades por arquétipos genéricos. Em especial, manter as diferenças entre Mago, Bruxo, Feiticeiro, Druida, Xamã, Sacerdote, Paladino, Bardo, Cartomante, Golemante e Forfatter.

## Regras de ficha que a adaptação deve respeitar

- A ficha relaciona raça, classe e subclasse; a lista de subclasses depende da classe escolhida.
- A ficha permite selecionar até três perícias.
- A regra documentada de sinergia concede +2 ao resultado final no Discord quando duas ou mais perícias escolhidas compartilham o mesmo atributo-chave.
- A fórmula registrada para vida é `HP = CVR × CAC + bônus de equipamento + nível do personagem × 5`.
- A raça Nørder não tem `CVR` definido nos dados atuais. Não inventar esse coeficiente nem calcular HP por essa fórmula para Nørder até que o cânone o defina.
- O sistema do grimório classifica habilidades em Iniciais, Médios, Avançados e Outras; habilidades podem ser aprendidas com Mønters ou concedidas pelo Mestre.
- O catálogo de combate trabalha com dados de dano, vida, armas, escudos/defesas e condições. A adaptação deve preservar os dados e limites que cada habilidade já descreve.

## Magia e combate nos livros

Os livros são a autoridade para decidir como um poder se manifesta no mundo; o Tomo e as fichas são a autoridade para as regras jogáveis. Não presumir que todo personagem com classe mágica manifesta todos os poderes, nem que todo fenômeno sobrenatural é uma escola universal de magia.

Exemplos narrativos que devem permanecer distintos:
- Vanessa manifesta a Névoa Carmesim pelas mãos; Luke ainda não sabe se possui magia no sangue.
- Trinity manifesta clarividência e controle de água; Vindheed é uma técnica associada à espada Lumina.
- Razor manifesta energia e sombras.
- Dan usa dispositivos mecânicos de vapor/gás e armas integradas; não deve ser convertido em mago.
- Hethephéres usa uma espada rúnica; a Runa da Fúria é uma habilidade da arma/personagem, não um elemento genérico.

Esses exemplos não autorizam atribuir automaticamente tais poderes ao jogador. São referências de mundo e de personagens.

## Política de implementação no mod

### Cânone confirmado
Dados copiados do Tomo, das fichas e manifestações observadas nos livros. Podem ser implementados respeitando texto, requisitos, limites e identidade.

### Adaptação Minecraft
Controles, teclas, animações, efeitos visuais, cooldowns técnicos, integração com atributos e comportamento de mobs. Devem reproduzir o efeito da regra original, sem alterar seu significado.

### A definir pelo cânone / Mestre
Qualquer custo universal de mana, árvore de talentos adicional, progressão de subclasses, requisito de desbloqueio ou habilidade que não esteja descrita nas fontes. Não introduzir como regra oficial sem confirmação.

## Interface já integrada

A aba **RPG** do painel central abre o códice de classes: percorre as 17 classes, mostra CAC, resumo, subclasses, armas/proteção e as habilidades descritas no Tomo. A consulta é somente leitura; não atribui classe nem libera poderes automaticamente.

## Prioridade atual: combate e magia jogáveis

A ficha e o catálogo já existem. O próximo foco do projeto é o núcleo RPG de combate, sem abrir novos sistemas paralelos até essa base ficar sólida.

### Primeira leva de habilidades utilizáveis

A adaptação Minecraft já possui execução para habilidades canônicas específicas, com validação de classe/subclasse no servidor, Aura, recarga, alvo e dados de dano:

- **Feiticeiro Evocador / Mago Arcano:** Raio de Luz (1d16).
- **Mago Vulcânico:** Bola de Fogo (1d16).
- **Bruxo Controlador:** Chamas Negras (1d16).
- **Xamã Elemental:** Magia Elemental (1d16).
- **Monge Espiritual:** Punho Ventoso (1d16).
- **Druida Verdeal:** Natureza Ofensiva (1d16), Controle da Terra (1d12) e Cura Verdeal (3 HP em aliados próximos).
- **Feiticeiro Rúnico:** Assalto Vital (1d16 e absorção de vida).
- **Bruxo Necromante / Ceifador:** Dreno Vital e Roubo de Alma (1d16 e absorção de vida).
- **Sacerdote Sombrio:** Magia (1d12 e absorção de vida) e Cura (2 HP em um aliado).
- **Sacerdote da Luz / Purificante:** Ataques (1d12).
- **Bardo Banjista / Flautista:** Notas Ofensivas (1d10).
- **Bardo Tamborista:** Tambores Tempestuosos (1d16).

Os números de dados vêm das descrições do Tomo. Os custos de Aura, recargas técnicas, efeitos visuais e a conversão dos pontos de dano para a vida do Minecraft são adaptações de implementação, não regras universais declaradas pelo cânone. Habilidades ainda sem efeito implementado continuam bloqueadas para aprendizado/uso, em vez de receberem efeitos genéricos.

### Próximos passos do núcleo de combate

1. Criar projéteis reais para feitiços arremessados, em vez de apenas desenhar trajetórias até um alvo.
2. Integrar HP do personagem à fórmula CVR × CAC + bônus de equipamento + nível × 5, definindo uma progressão de nível RPG separada dos níveis de XP vanilla.
3. Implementar combate físico com dados, defesa, esquiva, bloqueio, condições e armas, sem restringir equipamento por classe.
4. Adicionar as demais habilidades do Tomo por grupos, respeitando efeitos, duração, alcance e usos diários/semanais.
5. Só depois retomar sistemas secundários de exploração e colecionáveis.

## Cuidado com adaptações de outros protótipos

O repositório antigo `Lukvi/verden-mod` contém implementações de grimório e efeitos em Minecraft, mas elas são código de adaptação de campanha, não uma fonte automática de regras oficiais. A auditoria desse projeto registra poderes e conteúdos ainda não confirmados no livro e identifica termos que precisam ser corrigidos. Portanto:
- não importar uma habilidade só porque ela já existe naquele protótipo;
- conferir cada poder com os trechos dos livros e com a descrição do Tomo;
- não adotar custo universal de mana: as fontes consultadas não estabelecem uma barra universal de mana para todas as classes;
- respeitar limites por dia, duração, alcance e custos explícitos descritos por cada habilidade;
- não confundir habilidades de personagens específicos (por exemplo, a Névoa Carmesim de Vanessa ou as técnicas de Trinity) com poderes que qualquer personagem pode aprender.
