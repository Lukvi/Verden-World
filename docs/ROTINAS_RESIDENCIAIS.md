# Rotinas residenciais dos habitantes

As rotinas noturnas dos residentes nomeados de Flerin já procuram camas reais próximas ao endereço residencial persistido. A camada de figurantes agora utiliza a mesma regra de forma conservadora:

- Durante descanso noturno ou clima adverso, um figurante procura uma cama já construída em um raio horizontal de 12 blocos e entre 8 blocos abaixo e 8 acima, alcançando quartos em andares superiores e porões.
- A busca só consulta chunks já carregados; não força geração nem carregamento de terreno.
- Quando encontra uma cama, salva sua posição como endereço residencial no NBT do habitante e procura um dos lados caminháveis para se aproximar.
- A aproximação usa a altura real do bloco da cama ou estação, em vez do topo indicado pelo heightmap; a busca de oficinas alcança até 10 blocos abaixo da superfície, evitando que o NPC tente subir ao telhado para trabalhar.
- A descoberta (inclusive resultado negativo) e o ponto de aproximação usam caches limitados por entidade, evitando varreduras repetidas.
- Se não houver cama utilizável por perto, o habitante mantém o comportamento anterior e descansa onde está. Nenhuma cama ou casa é criada automaticamente.

Os horários, os raios de busca e a escolha de cama são adaptações de gameplay, não afirmações sobre costumes ou moradias canônicas dos livros.

- As transições de trabalho, convivência e deslocamento dos figurantes recebem uma variação determinística de até 45 minutos por identidade. A janela de descanso e a resposta a clima/eventos permanecem prioritárias, evitando que grupos inteiros do mesmo perfil mudem de atividade simultaneamente.

- O deslocamento individual é limitado a ±45 minutos e aplicado somente aos marcos internos da agenda diurna; a janela noturna permanece entre 20:00 e 06:00. Eventos comunitários continuam sincronizando os moradores durante o dia, enquanto chuva e clima adverso mantêm prioridade sobre qualquer atividade.
