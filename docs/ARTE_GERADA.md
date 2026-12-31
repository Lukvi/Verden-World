# Arte gerada por script

Modelos e texturas de criaturas, moradores e itens 3D saem de `tools/arte`. Edite o script e rode de novo; não edite os arquivos gerados.

```
cd tools/arte
python3 criaturas.py   # inimigos, moradores, fauna (gera também MedievalModels, FaunaGeometry e ResidentLooks)
python3 itens.py       # itens 3D
python3 armaduras.py   # armaduras vestidas (viajante, guarda, placas)
python3 acampamento.py # fogueira de viajante, marco de trilha e corda
```

As prévias vão para `/tmp/previa`. Requer Pillow.
