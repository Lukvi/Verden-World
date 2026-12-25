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

## Origem e propriedade das habilidades

As habilidades listadas dentro de cada classe/subclasse no Tomo são **inatas**: a ficha correspondente concede o acesso a elas. Elas não são mercadorias, não devem cobrar Mønters para serem aprendidas e não entram no conjunto de habilidades compradas do grimório. O jogador pode equipar uma habilidade inata nos espaços de uso, mas a validação sempre confere a classe e a subclasse salvas na ficha.

As habilidades do **grimório** formam um conjunto separado de aquisições: são aprendidas por compra ou concessão do Mestre, independentemente das habilidades inatas da classe. A posse de uma habilidade comprada não concede capacidades de outra classe; da mesma forma, escolher uma classe não registra uma compra no grimório.

No estado atual do repositório, o catálogo importado em `canon.json` contém as habilidades de classe/subclasse, mas não contém o catálogo independente de magias compráveis do grimório. O SQL do site define a estrutura da tabela `bot_grimorio`, mas não fornece os registros de magias. Portanto, a interface atual foi corrigida para apresentar o **Tomo de Classes** e equipar habilidades inatas; não inventa uma lista de magias, preços, categorias ou requisitos para preencher a lacuna. A integração de compras do grimório depende da fonte de dados efetiva desse catálogo.

## Política de implementação no mod

### Cânone confirmado
Dados copiados do Tomo, das fichas e manifestações observadas nos livros. Podem ser implementados respeitando texto, requisitos, limites e identidade.

### Adaptação Minecraft
Controles, teclas, animações, efeitos visuais, cooldowns técnicos, integração com atributos e comportamento de mobs. Devem reproduzir o efeito da regra original, sem alterar seu significado.

### A definir pelo cânone / Mestre
Qualquer custo universal de mana, árvore de talentos adicional, progressão de subclasses, requisito de desbloqueio ou habilidade que não esteja descrita nas fontes. Não introduzir como regra oficial sem confirmação.

## Interface já integrada

A aba **RPG** do painel central abre o códice de classes: percorre as 17 classes, mostra CAC, resumo, subclasses, armas/proteção e as habilidades descritas no Tomo. A tela **Ficha de personagem**, aberta pela aba Pessoa, permite selecionar raça, classe, subclasse e até três perícias profissionais; o servidor valida as escolhas contra o catálogo canônico e persiste a ficha. A aba Pessoa também apresenta a ficha salva, as perícias e o HP-base de nível 1 quando o CVR está definido. A fórmula não é aplicada a raças sem CVR canônico, como Nørder.

A criação/edição da ficha e a consulta do códice são fluxos distintos: consultar o Tomo não concede habilidades, não define uma classe automaticamente e não altera os limites originais.

### Vida efetiva do personagem

A fórmula canônica de HP já é aplicada ao atributo de vida máxima do jogador no servidor quando a ficha é salva, ao entrar no mundo e após renascer. A adaptação atual usa nível 1 e bônus de equipamento zero, preserva a proporção de vida atual quando o máximo muda e limita valores ao intervalo aceito pelo atributo do Minecraft. Raças sem CVR definido, como Nørder, permanecem no valor-base padrão do Minecraft; nenhum coeficiente é inventado. Progressão de nível e bônus de equipamento ainda não estão conectados a essa fórmula.

### Leitura estruturada de limites do Tomo

O Compêndio agora extrai e exibe, sem reescrever a descrição original, os dados que o próprio texto explicita: expressão de dano, duração em minutos, usos por dia/semana e resistência em golpes. Também classifica as famílias de efeito para orientar a implementação (ofensa, cura, defesa, invocação, controle, mobilidade, furtividade, ressurreição e utilidade). Essa classificação é metadado de interface, não concede efeitos automaticamente.

Os limites extraídos não são convertidos em recargas arbitrárias: "2 vezes ao dia" continua sendo um limite diário no texto, não um cooldown escolhido pelo mod. A aplicação runtime dos usos diários/semanais depende de conectar o registro ao calendário de Verden, sem trocar o dia canônico por um dia Minecraft. Invocações, condições e defesas ainda exigem implementações específicas que respeitem alvo, duração, resistência e exceções descritas.

**CAC não é classe de armadura.** No Tomo, CAC participa da fórmula de HP junto de CVR, equipamento e nível. Não será usado como defesa, chance de esquiva ou redução de dano. O sistema numérico de defesa/armadura só será implementado quando as regras de combate e os valores de equipamento estiverem confirmados nas fontes do RPG.

### Invulnerabilidade e usos diários

**Paladino Divino — Aura Protetora** também está adaptada: cancela qualquer fonte de dano por cinco minutos e só pode ser ativada uma vez por dia. A contagem diária é persistida por personagem e usa o índice de dia do calendário de Verden; a proteção expira pelo relógio persistente do Overworld. O limite diário é extraído da descrição, não convertido em cooldown.

O registro diário agora é genérico: qualquer habilidade futura cuja descrição traga "N vezes ao dia" terá a contagem validada no servidor e salva no progresso. Limites semanais são extraídos e mostrados no Compêndio, mas ainda não são aplicados ao runtime enquanto a duração da semana não estiver definida nas regras disponíveis; não vou presumir que seja um ciclo de sete dias.

### Primeiras defesas por quantidade de golpes

Duas habilidades inatas já possuem adaptação jogável de barreira, usando exatamente os limites registrados no Tomo:

- **Mago Vulcânico — Escudo de Fogo:** absorve dois ataques.
- **Monge Alcoólatra — Chi Etílico:** absorve cinco ataques e dura quatro minutos.

A barreira é validada no servidor antes da aplicação do dano, consome uma carga por ataque recebido e tem seu estado salvo no progresso do jogador. Dano ambiental sem atacante não consome cargas. O tempo de Chi Etílico é convertido para 4 minutos reais de jogo (4.800 ticks) usando o relógio persistente do Overworld. Reativar uma barreira substitui a anterior; barreiras não se acumulam. Essas escolhas de integração são adaptações Minecraft, não regras adicionais do Tomo. Nenhuma Aura ou recarga artificial foi adicionada a essas duas habilidades.

### Rolagem de dano das habilidades

As habilidades ofensivas já adaptadas que possuem expressão de dano explícita no Tomo passam a rolar essa expressão em vez de usar um número fixo de dano no Minecraft. A leitura reconhece dados como `1d10` e `1d16`, além de modificadores explícitos, e rejeita expressões fora dos limites seguros. A rolagem é feita pelo gerador aleatório do jogador. Isso não cria dados para habilidades cuja descrição não informa dano; elas continuam sem adaptação ofensiva até que a regra esteja definida.
A Bola de Fogo mantém efeitos visuais de chama, mas não aplica uma duração arbitrária de queimadura: o texto consultado informa dano `1d16`, sem especificar uma condição ou duração adicional.

A habilidade **Cura individual de 2 HP por aliado** só pode ser usada em um alvo da mesma equipe que esteja ferido, restaurando exatamente 2 HP. A habilidade **Cura doenças e pragas** não é convertida em cura genérica de vida: permanece sem adaptação até existir um sistema de doenças compatível. A validação de equipe usa os times do Minecraft como ponte técnica, não como regra narrativa do cânone.

### Estado verificável das adaptações jogáveis

O catálogo contém 180 habilidades distribuídas pelas 17 classes. A execução no Minecraft permanece deliberadamente restrita a uma allowlist por **classe + subclasse + nome + descrição exata**:

- Mago Arcano — Raio de Luz.
- Feiticeiro Evocador — Raio de Luz.
- Mago Vulcânico — Bola de Fogo.
- Sacerdote Sombrio — Cura individual de 2 HP por aliado.

As duas versões de Raio de Luz são entradas canônicas distintas, embora compartilhem a mesma adaptação visual/técnica. A Cura do Sacerdote Purificante continua bloqueada: curar doenças e pragas não equivale a restaurar HP. Habilidades com nomes repetidos em outras subclasses não herdam uma implementação automaticamente.

A allowlist está em `core/AbilityAdaptationPolicy` e possui verificações automatizadas. A origem das habilidades é validada separadamente por `core/AbilityOwnershipPolicy`: capacidades de classe são inatas e não passam pelo fluxo de compra; aquisições do grimório exigem posse registrada. Os efeitos atualmente adaptados para habilidades inatas não carregam preço de aquisição; Aura e recargas permanecem somente parâmetros técnicos provisórios. IDs futuros do grimório devem usar namespace próprio (`grimoire.*`), separado dos IDs `classe.subclasse.habilidade`. Alterações no texto do Tomo exigem revisão explícita da adaptação; não se presume que uma descrição nova seja compatível com o efeito antigo.

**Limite importante:** a barra global de Aura, seus valores de custo, preços em Mønters e recargas atuais são parâmetros provisórios de gameplay já existentes no protótipo. Não são mana universal nem regras canônicas. Não serão ampliados para novas habilidades como se fossem custos oficiais; o modelo de usos por dia, requisitos e custos será implementado a partir do que cada habilidade realmente descreve, e qualquer regra adicional dependerá de confirmação do autor/Mestre.

## Próximas implementações

1. Integrar progressão de nível e bônus de equipamento à vida efetiva, respeitando os dados canônicos e as exceções de raça.
2. Expandir o combate com defesa por equipamento, condições e invocações a partir dos textos e limites explícitos do Tomo, sem usar CAC como classe de armadura.
3. Implementar habilidades mágicas e marciais a partir das descrições exatas do Tomo e do grimório, preservando usos por dia, duração, alcance e dados.
4. Integrar missões, recompensas e progressão às atividades do mundo, sem impor uma campanha linear.
5. Adaptar manifestações dos livros como conteúdo de personagens/itens específicos, sem transformar exceções narrativas em poderes universais.

## Cuidado com adaptações de outros protótipos

O repositório antigo `Lukvi/verden-mod` contém implementações de grimório e efeitos em Minecraft, mas elas são código de adaptação de campanha, não uma fonte automática de regras oficiais. A auditoria desse projeto registra poderes e conteúdos ainda não confirmados no livro e identifica termos que precisam ser corrigidos. Portanto:
- não importar uma habilidade só porque ela já existe naquele protótipo;
- conferir cada poder com os trechos dos livros e com a descrição do Tomo;
- não adotar custo universal de mana: as fontes consultadas não estabelecem uma barra universal de mana para todas as classes;
- respeitar limites por dia, duração, alcance e custos explícitos descritos por cada habilidade;
- não confundir habilidades de personagens específicos (por exemplo, a Névoa Carmesim de Vanessa ou as técnicas de Trinity) com poderes que qualquer personagem pode aprender.


- Mago Vulcânico — Escudo de Fogo.
- Monge Alcoólatra — Chi Etílico.
- Paladino Divino — Aura Protetora.
- Assassino Salafrário e Assassino Venenoso — Invisibilidade (até 4 minutos, sem custo de Aura).
- Assassino das Sombras — Camuflagem das Sombras (somente durante a noite do Overworld).
- Bruxo Controlador — Vórtice Sombrio (teleporte até 50 blocos, sem atravessar sólidos).
- Bruxo Ceifador — Névoa do Vazio (mesmo alcance, descrição própria).
- Bruxo Controlador — Chamas Negras (dano 1d16).
- Bardo Banjista e Bardo Flautista — Notas Ofensivas (dano 1d10).
- Bardo Banjista — Check de Proteção (barreira de 2 golpes).
