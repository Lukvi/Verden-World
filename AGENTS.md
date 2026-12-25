# Regras para quem trabalha neste repositório (Claude, ChatGPT e outros)

**Um ramo só: `main`.** Todo o trabalho dos agentes fica nele.

1. Antes de começar: `git checkout main && git pull`.
2. Faça mudanças pequenas e envie para `main` assim que passarem nas verificações. Não acumule dias de trabalho.
3. Antes de enviar: `bash tools/run_checks.sh`, depois `git pull --rebase` e `git push`.
4. Depois de enviar, confira o build no GitHub Actions. Se quebrar, conserte antes de continuar.
5. Não crie ramos de longa duração nem faça `push --force` em `main`.
6. Antes de criar um item ou entidade, procure se o identificador já existe (registrar duas vezes derruba o jogo).
7. Se o ambiente só permitir enviar para outro ramo, envie, e traga para `main` no mesmo dia.

Arte gerada por script: veja `docs/ARTE_GERADA.md`. Não rode um gerador sobre modelos ajustados à mão.
