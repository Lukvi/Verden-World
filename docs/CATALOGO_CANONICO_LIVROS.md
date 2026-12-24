# Catálogo de conteúdo extraído dos livros

Este catálogo separa o que está explicitamente descrito em *Prelúdio e Agouro* do que já existe no mod. Ele é uma fila de implementação, não uma autorização para inventar localização, biografia, equipamento ou comportamento.

## Criaturas e povos identificados

| Entrada | Evidência narrativa | Estado no mod |
|---|---|---|
| Licantropos | Transformação de pessoas, garras, presas, grande porte, pele rígida e regeneração | Mob existente; modelo ainda provisório de lobo |
| Leviatã | Serpente marinha com escamas, pescoço longo, olhos brilhantes, rugido e ondas fortes | Entidade aquática e modelo cúbico próprios registrados; textura pixel art procedural. Spawn narrativo ainda não definido |
| Pandarinos | Povo com aparência de panda, postura ereta; Yonjii é um indivíduo nomeado | Representação racial existe no sistema de identidade; modelo e NPC nomeado não implementados |
| Tauren | Povo de grande estatura e chifres; Jason Thorne é um indivíduo nomeado | Representação racial existe no sistema de identidade; modelo e NPC nomeado não implementados |
| Elfos | Povo longevo; o texto descreve um elfo submetido a uma coroa que drena vitalidade | Representação racial existe no sistema de identidade; aparência e coroa ainda não implementadas |
| Anões | Trabalhadores mineiros descritos em uma mina subterrânea | Ainda sem modelo/rotina próprios; cristal luminoso de âmbar adicionável à construção |
| Dragão de névoa | Forma dracônica formada por névoas em uma cena mágica | Aparição/conjuração narrativa; não registrar como espécie natural sem evidência adicional |
| Gárgulas | Esculturas em telhados de edifícios de Jord | Elemento arquitetônico; não registrar como mob |

### Personagens nomeados a incorporar

- Trinity Reeves
- Dan Mubarak
- Lena
- Caesar
- Hethephéres
- Jason Thorne
- Mestre Yonjii
- Ruby
- Marie Chilgster
- Gabe
- Razor
- Lysander

A existência de um personagem nos livros não define automaticamente onde ele deve aparecer em um mundo aberto. Antes de criar spawns permanentes, devem ser respeitados os locais e momentos descritos na narrativa. O Templo Yak, por exemplo, ainda não tem ponto geográfico confirmado no arquivo de localidades.

## Objetos e equipamentos identificados

| Objeto | Estado no mod |
|---|---|
| Poção vermelha de cura leve usada por Trinity | Implementada |
| Poção Ferticilios | Implementada; cura e regeneração são adaptação de gameplay |
| Cilindro metálico de vapor/pressão de Dan | Item registrado; mecânica ainda não implementada |
| Dardos do mecanismo do punho de Dan | Item registrado; mecanismo ainda não implementado |
| Lumina | Arma registrada; técnica especial não implementada |
| A Virtuosa | Arma registrada; Runa da Fúria não implementada |
| Pó de fada luminoso | Item registrado; lamparina colocável e luminosa adicionada como adaptação visual/de construção |
| Caderno de couro negro | Item narrativo registrado; permanece sem interação |
| Adaga de lâmina curva | Arma registrada com atributos básicos adaptados |
| Binky, cavalo nomeado | Ferramenta criativa invoca um cavalo chamado Binky; não fixa estábulo nem local de surgimento |
| Coroa drenadora de vitalidade | Artefato narrativo registrado sem efeito mecânico inventado |
| Ração militar de Caesar | Item alimentar registrado; parâmetros de nutrição são adaptação |

## Próximos blocos de implementação

1. Leviatã: entidade aquática, atributos, perseguição e ataque corpo a corpo, modelo cúbico segmentado com animação ondulatória e textura pixel art procedural. A aparição/spawn em localidades específicas permanece pendente de confirmação literária.
2. NPCs nomeados com aparência, diálogo, rotina e presença espacial coerentes com o livro.
3. Modelos distintos para pandarinos, tauren, elfos e anões.
4. Equipamento de Dan com mecanismo de pressão e dardos como funcionalidades reais.
5. Pó de fada integrado a fontes de iluminação e objetos do mundo.
6. Definir, a partir das passagens completas, aparência/equipamento de Binky e a mecânica exata da coroa antes de lhes atribuir efeitos de sobrevivência.
7. Cenários e estruturas que representem as cenas documentadas, sem transformar aparições mágicas ou estátuas em espécies de mob.

## Regra de fidelidade

Quando o livro descreve uma criatura, objeto ou personagem, registrar primeiro a evidência. Quando o jogo exigir números, receitas, frequências, modelos provisórios ou rotinas que o livro não determina, identificar isso como adaptação de gameplay. Não fixar coordenadas ou spawns de personagens em locais não confirmados.


## Blocos de ambiente adicionados

- **Lamparina de pó de fada:** bloco colocável com luz própria, inspirado na lamparina da oficina secreta de Dan. A intensidade e a colocação como bloco são adaptação de gameplay; não há receita canônica atribuída.
- **Cristal luminoso de âmbar:** bloco decorativo luminoso para reproduzir a iluminação mágica descrita na mina subterrânea. Não gera em minas automaticamente e não define a localização da mina.
