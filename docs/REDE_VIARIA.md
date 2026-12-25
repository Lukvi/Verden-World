# Rede viária de Verden

## Objetivo
Conectar as localidades do atlas por estradas legíveis, com hierarquia, sinalização e pontos de descanso. Os traçados exatos são adaptações de gameplay; não são rotas históricas afirmadas pelos livros.

## Hierarquia e ligações
- **Principais (7 blocos):** Veroogh, Nagdaar, Jord e Flerin conectam-se à Interseção dos Rios.
- **Regionais (5 blocos):** Veroogh–Montainezz, Veroogh–Geerd, Nagdaar–Hejury, Nagdaar–Hyjnottir, Jord–Okse, Flerin–Verfaeg, Verfaeg–Villaes, Flerin–Rodi, Rodi–Hjam, Veroogh–Suttbahr e Suttbahr–Flerin.
- A malha curvada substitui as ligações diretas duplicadas do grafo regional; os ramais não cobertos continuam sendo calculados pela rede regional.

## Elementos ao longo das rotas
- Placas direcionais nos dois sentidos, com acabamento visual associado às localidades conectadas.
- Abrigos abertos de descanso em trechos das quatro rotas principais.
- Oito pequenas propriedades rurais candidatas, duas por rota principal, somente em clareiras estáveis e afastadas dos núcleos urbanos.
- Travessias fluviais com tabuleiro, guarda-corpos e apoios; mar aberto e lagos não são atravessados automaticamente.

## Regras
1. Os pontos de origem/destino vêm do atlas existente; nenhuma localidade é reposicionada.
2. As estradas acompanham curvas e relevo, substituindo a camada superficial em vez de criar plataformas elevadas.
3. A vegetação no corredor viário é limpa antes da arquitetura, para que casas e edifícios mantenham prioridade.
4. As rotas são determinísticas e renderizadas por chunk.
5. Propriedades rurais só são colocadas em terreno adequado; a camada de plantio substitui o bloco superficial e as culturas ficam na altura correta.
6. A contagem de validação exige pelo menos 400 colocações no trecho curvo de teste Flerin–Verfaeg.

## Limites
A largura, as pontes e a posição dos pontos de descanso precisam de inspeção dentro do Minecraft. A compilação e as prévias superiores não substituem a avaliação em primeira pessoa.
