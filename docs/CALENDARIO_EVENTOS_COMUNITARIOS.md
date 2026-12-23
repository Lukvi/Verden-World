# Calendário de eventos comunitários

Esta camada de simulação da adaptação Minecraft oferece sete eventos cíclicos por localidade: dia de feira, feira de ofícios, celebração da colheita, encontro das águas, assembleia comunitária, noite das lanternas e chegada de caravana.

O calendário é determinístico e deriva o evento do dia e do identificador da localidade. Cada cidade recebe um deslocamento próprio no ciclo semanal, evitando que todas realizem o mesmo evento simultaneamente. Os horários são alinhados ao ciclo de 100 ticks usado pelas rotinas de residentes.

Durante o evento, os residentes distribuídos deixam temporariamente a atividade de trabalho e procuram o mercado ou a praça. Jogadores dentro do raio da localidade recebem um aviso no início do evento. A simulação respeita a regra existente de não forçar carregamento de chunks.

Os eventos são conteúdo original da adaptação Minecraft; não estabelecem novos fatos canônicos de Verden.
