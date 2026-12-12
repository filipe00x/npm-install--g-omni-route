"""Penteados do herói grande e o rosto da heroína.

Cada penteado é uma camada de cabelo (material 'cabelo', que o jogo troca pela cor escolhida).
Todos cobrem a cabeça inteira (linhas 8 a 19) para não abrir buracos sob o cabelo.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *
from heroi import corpo_partes

LH = {'H': 'cabelo', 'd': ('cabelo', 1), 'k': ('cabelo', 0), 'l': ('cabelo', 3),
      'R': ('vermelho', 2), 'r': ('vermelho', 3), 'p': ('ouro', 3), 'P': ('ouro', 4)}

_, ESPETADO, _ = corpo_partes()

LONGO = grade(LH, """
  |01234567890123456789012345678901234567890123
 6|.....................HHHHH
 7|...................HHHlHHHHH
 8|..................HHlHHHHHHHHH
 9|.................HHlHHHHHHHHHHHH
10|................HHlHHHHHHHHHHHHHd
11|................HlHHHHHHHHdHHHHHHd
12|...............HHHHHHHHHHHdHHHHHHd
13|...............HHH.HHHHHHHHdHHHHHHd
14|...............HH......HHHHHdHHHHHd
15|...............H.......HHHHHHdHHHHHd
16|.......................HHHHHHdHHHHHd
17|........................HHHHHHdHHHHd
18|........................HHHHHHdHHHHd
19|........................HHHHHHHdHHHd
20|..........................HHHHHdHHHd
21|..........................HHHHHHdHHd
22|...........................HHHHHdHHd
23|...........................HHHHHdHHd
24|............................HHHHHdHd
25|............................HHHHHdHd
26|............................HHHHdHd
27|.............................HHHdHd
28|.............................HHHdd
29|..............................HHd
30|...............................d
""")

RABO = grade(LH, """
  |01234567890123456789012345678901234567890123
 7|....................HHHHHH
 8|..................HHlHHHHHHH
 9|.................HHlHHHHHHHHHH
10|.................HlHHHHHHHHHHHH
11|................HHHHHHHHHHHHHHHRR
12|................HHHHHHHHHHHHHHHrRHH
13|................HH.HH..HHHHHHHH..HHHd
14|.......................HHHHHHHH...HHHd
15|.......................H..HHHHH....HHHd
16|.......................H..HHHH......HHd
17|..........................HHH.......HHHd
18|.........................HHH........HHHd
19|.........................HH.........HHHd
20|....................................HHHd
21|...................................HHHd
22|...................................HHd
23|..................................HHd
24|.................................HHd
25|.................................Hd
""")

TRANCA = grade(LH, """
  |01234567890123456789012345678901234567890123
 7|....................HHHHHH
 8|..................HHlHHHHHHH
 9|.................HHlHHHHHHHHHH
10|.................HlHHHHHHHHHHHH
11|................HHHHHHHHHHHHHHHH
12|................HHHHHHHHHHHHHHHHd
13|................HH.HH..HHHHHHHHHd
14|.......................HHHHHHHHHHd
15|.......................H..HHHHHHHd
16|.......................H..HHHHHHHHd
17|..........................HHHHHdHHd
18|.........................HHHH..HdHH
19|.........................HH....dHHd
20|...............................HHdH
21|...............................dHHd
22|...............................HHdH
23|...............................dHHd
24|...............................HHdH
25|...............................dHHd
26|................................HdH
27|................................dHd
28|................................HHd
29|................................RR
30|................................rR
31|................................HH
32|.................................d
""")

COQUE = grade(LH, """
  |01234567890123456789012345678901234567890123
 4|................................P
 5|...........................HHHHp
 6|..........................HHlHpHH
 7|....................HHHHHHHlHpHHHd
 8|..................HHlHHHHHHHHpHHHd
 9|.................HHlHHHHHHHHHpHHHd
10|.................HlHHHHHHHHHHHHHd
11|................HHHHHHHHHHHHHHHHd
12|................HHHHHHHHHHHHHHHd
13|................HH.HH..HHHHHHHH
14|.......................HHHHHHHHH
15|.......................H..HHHHHH
16|.......................H..HHHHH
17|..........................HHHH
18|.........................HHHH
19|.........................HH
""")

CHANEL = grade(LH, """
  |01234567890123456789012345678901234567890123
 6|.....................HHHHHH
 7|...................HHHlHHHHHH
 8|..................HHlHHHHHHHHHH
 9|.................HHlHHHHHHHHHHHHH
10|................HHlHHHHHHHHHHHHHHd
11|...............HHlHHHHHHHHHHHHHHHd
12|...............HHHHHHHHHHHHHHHHHHHd
13|...............HHHHHHHHHHHHHHHHHHHd
14|...............dHddHdHHHHHHHHHHHHHd
15|.......................HHHHHHHHHHHd
16|.......................HHHHHHHHHHHd
17|.......................HHHHHHHHHHHd
18|........................HHHHHHHHHHd
19|........................HHHHHHHHHHd
20|........................dddddddddd
""")

# Nome no jogo, camada e se o penteado usa as mechas do desenho antigo (só o espetado).
PENTEADOS = {
    'espetado': ('Espetado', ESPETADO, True),
    'longo': ('Longo', LONGO, False),
    'rabo': ('Rabo de cavalo', RABO, False),
    'tranca': ('Trança', TRANCA, False),
    'coque': ('Coque', COQUE, False),
    'chanel': ('Chanel', CHANEL, False),
}

# Rosto da heroína (tons por cima do rosto retocado): os cílios saem para a frente no alto do olho,
# a bochecha fica mais cheia e clara, a boca mais suave e o queixo mais fino.
FEMININO = {(18, 15): ('olho', 0), (18, 16): ('pele', 2), (20, 18): ('pele', 3), (17, 19): ('pele', 1),
            (18, 19): ('pele', 1), (24, 20): None}


def feminizar(sombra):
    for (x, y), v in FEMININO.items():
        atual = sombra.g[y][x]
        if atual is None or atual[0] not in ('pele', 'olho', 'branco'): continue
        sombra.g[y][x] = v


def figura(roupa, penteado='espetado', feminino=False, **kw):
    nome, cabelo, mechas = PENTEADOS[penteado]
    camadas = montar(roupa=roupa, cabelo=cabelo, **kw)
    s = sombrear(empilhar(camadas, W, H))
    retocar(s, mechas=mechas)
    if feminino: feminizar(s)
    return s


if __name__ == '__main__':
    import conjuntos as cj
    roupas = {n: Conjunto(n, n, 'roupa', 0, None, cj.ROUPAS[n].tronco, cj.ROUPAS[n].pernas, cj.ROUPAS[n].pes)
              for n in ('lenhador', 'lavrador', 'andarilho')}
    figs = []
    for fem in (False, True):
        for p in PENTEADOS:
            figs.append(figura(roupas['lenhador'], p, fem))
    folha(figs, caminho_previa('penteados.png'), zoom=6, colunas=6)
    print('ok')
