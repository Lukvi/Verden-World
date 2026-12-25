# Regras para quem trabalha neste repositório (Claude, ChatGPT e outros)

**Um ramo só: `main`.** Todo o trabalho dos agentes fica nele.

1. Antes de começar: `git checkout main && git pull`.
2. Faça mudanças pequenas e envie para `main` assim que passarem nas verificações. Não acumule dias de trabalho.
3. Antes de enviar: `bash tools/run_checks.sh`, depois `git pull --rebase` e `git push`.
4. Depois de enviar, confira o build no GitHub Actions. Se quebrar, conserte antes de continuar.
5. **Nunca crie outro ramo de trabalho** nem faça `push --force`. A única exceção é `teste/*`, só para rodar um teste no GitHub Actions, sem trabalho guardado ali.
6. Antes de criar um item ou entidade, procure se o identificador já existe (registrar duas vezes derruba o jogo).
7. Se o seu ambiente não deixar enviar para `main`, **pare e avise o dono**. Não crie outro ramo para contornar.

## Espaço de cada agente

A divisão é feita pelo [QUADRO.md](QUADRO.md).

- **Reserve antes de mexer:** acrescente sua linha no quadro e envie esse commit antes de começar.
- **Não edite a área reservada por outro agente.** Se precisar, peça ao dono.
- **Não apague, reverta nem reescreva** o trabalho de outro agente para resolver um conflito. Mantenha os dois lados; se não der, pare e pergunte.
- **Arquivos compartilhados** (`VerdenWorldMod.java`, idiomas, `tools/run_checks.sh`, `build.yml`): só acrescente ou altere o necessário para a sua tarefa, sem reorganizar.
- Se quebrar o build por causa do trabalho de outro, conserte o mínimo e anote no quadro.
- Ao terminar, libere a sua linha. Uma reserva sem commits há mais de um dia pode ser assumida, depois de confirmar com o dono.

Arte gerada por script: veja `docs/ARTE_GERADA.md`. Não rode um gerador sobre modelos ajustados à mão.
