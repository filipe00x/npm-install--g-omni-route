"""As 7 armas de cada classe e o forcado inicial.

O nível II de cada classe é a arma que já existia (armas.py). Os temas dos níveis seguem os das
armaduras: I ferro e madeira, II aço, III prata da lua, IV ouro do sol, V partes de dragão.
A mão fica em x 11..14, y 28..31; o cabo passa por x 12..13.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *
import armas as velhas

mat('n_madeira', 'madeira', 2); mat('n_madeira2', 'madeira', 3); mat('n_cabo', 'couro', 1, 'tranca')
mat('n_cabo2', 'couro_esc', 2, 'tranca'); mat('n_ferro', 'ferro', 2); mat('n_aco', 'aco', 3); mat('n_aco2', 'aco', 2)
mat('n_prata', 'prata', 3); mat('n_prata2', 'prata', 2); mat('n_ouro', 'ouro', 3); mat('n_ouro2', 'ouro', 2)
mat('n_dragao', 'dragao', 3, 'escamas'); mat('n_dragao2', 'dragao', 2); mat('n_osso', 'osso', 2)
mat('n_noite', 'noite', 3); mat('n_livro', 'couro', 2); mat('n_escudo', 'madeira', 3, 'fios')
mat('n_borla', 'vermelho', 2, 'pregas'); mat('n_luar', 'luar', 2); mat('n_cristal', 'cristal', 2)
mat('n_carvao', 'carvao', 3); mat('n_fita', 'alvo', 3, contato=set()); mat('n_alvo', 'alvo', 3)
mat('n_roxo', 'purpura', 2); mat('n_corrente', 'prata', 2, 'aneis')
mat('n_obs', 'obsidiana', 2); mat('n_verde', 'verde', 3); mat('n_palha', 'palha', 3); mat('n_coral', 'coral', 3)
mat('n_bronze', 'bronze', 3); mat('n_folha', 'folha', 3, contato=set()); mat('n_areia', 'areia', 3)
mat('n_serpe', 'serpe', 3); mat('n_lotus', 'coral', 4, contato=set()); mat('n_pena', 'carvao', 2, 'escamas')
LN = {'W': 'n_madeira', 'V': 'n_madeira2', 'z': 'n_cabo', 'Z': 'n_cabo2', 'I': 'n_ferro', 'A': 'n_aco', 'a': 'n_aco2',
      'P': 'n_prata', 'p': 'n_prata2', 'O': 'n_ouro', 'Q': 'n_ouro2', 'D': 'n_dragao', 'd': 'n_dragao2',
      'X': 'n_osso', 'N': 'n_noite', 'B': 'n_livro', 'E': 'n_escudo', 'R': 'n_borla', 'L': 'n_luar',
      'C': 'n_cristal', 'K': 'n_carvao', 'F': 'n_fita', 'U': 'n_alvo', 'M': 'n_roxo', 'J': 'n_corrente',
      '^': ('aco', 4), '#': ('aco', 0), 'i': ('ferro', 4), 'j': ('ferro', 1), 's': ('prata', 4), 'S': ('prata', 1),
      '*': ('ouro', 4), 'q': ('ouro', 1), 'g': ('gema', 2), 'G': ('gema', 4), 'c': ('cristal', 4), 'k': ('cristal', 1),
      'u': ('luar', 3), 'l': ('luar', 1), 'y': ('brasa', 2), 'Y': ('brasa', 3), 'h': ('brasa', 1), 'x': ('osso', 3),
      'e': ('carvao', 0), 'r': ('vermelho', 3), 'm': ('membrana', 3), 'v': ('purpura', 1), 'n': ('noite', 1),
      't': ('corda', 3), 'f': ('alvo', 4), 'b': ('couro', 1), 'w': ('madeira', 1), 'H': ('dragao', 4),
      'T': ('linho', 3), 'o': ('ouro', 2), 'E2': None}
del LN['E2']


def arma(texto, haste=None, mat='W', cabo=None, x=12, leg=None):
    """Desenha a arma; haste=(y0, y1) põe um cabo de 2 pixels em x, x+1 (cabo=(y0, y1) enrolado em couro).
    leg: letras a mais (ou trocadas) só para esta arma."""
    L = dict(LN, **(leg or {}))
    c = Camada(W, H)
    if haste:
        for y in range(haste[0], haste[1] + 1):
            m = L['z'] if cabo and cabo[0] <= y <= cabo[1] else L[mat]
            c.px(x, y, m); c.px(x + 1, y, m)
    d = grade(L, texto)
    for xx, yy, v in d.pixels(): c.px(xx, yy, v)
    return c


# =================================================================================================
# Espadachim · espadas
# =================================================================================================
ESPADA_1 = arma("""
  |012345678901234567890
 7|............i
 8|...........iIj
 9|...........iIj
10|...........ijj
11|...........ijj
12|...........ijj
13|...........ijj
14|...........ijj
15|...........ijj
16|...........ijj
17|...........ijj
18|...........ijj
19|...........ijj
20|...........iIj
21|...........iIj
22|..........oiIjo
23|.......O..OOOOO..O
24|........OOOOOOOOOO
25|..........o.OO.o
26|............zz
27|............zz
28|............zz
29|............zz
30|............zz
31|............zz
32|...........oOOo
33|...........OGGO
34|............OO
35|............G
36|...........G.G
""", leg={'G': 'n_verde'})
ESPADA_3 = arma("""
  |012345678901234567890
 3|.......s
 4|.......sP
 5|.......sPp
 6|........sPp
 7|........sPp
 8|........sPPp
 9|.........sPp
10|.........sPPp
11|.........sPPp
12|..........sPPp
13|..........sPPp
14|..........sPPp
15|...........sPPp
16|...........sPPp
17|...........sPPp
18|...........sPPp
19|...........sPPp
20|...........sPPp
21|...........sPPp
22|...........sPPp
23|.........LLLLLLLL
24|........LlLLLuLLl
25|.........lLLLLLl
26|............zz
27|............zz
28|............zz
29|............zz
30|............zz
31|............zz
32|...........LuuL
33|............LL
""")
ESPADA_4 = arma("""
  |012345678901234567890
 0|............*
 1|............AA
 2|...........^AAa
 3|...........^AAa
 4|............^AAa
 5|............^AAa
 6|...........^AAa
 7|...........^AAa
 8|............^AAa
 9|............^AAa
10|...........^AAa
11|...........^AAa
12|............^AAa
13|............^AAa
14|...........^AAa
15|...........^AAa
16|............^AAa
17|............^AAa
18|...........^AAa
19|...........^AAa
20|...........^AAa
21|.......O..O*OOO*O..O
22|........O.OgggggO.O
23|.......OOOOgGgggOOOO
24|........O.OOgggOO.O
25|.......O...OOOOO...O
26|............zz
27|............zz
28|............zz
29|............zz
30|............zz
31|............zz
32|...........OggO
33|............OO
""")
ESPADA_5 = arma("""
  |012345678901234567890
 2|............x
 3|............xX
 4|...........xXX
 5|...........xXX
 6|...........xXXX
 7|...........xXXX
 8|..........xXXXX
 9|..........xXXXX
10|..........xXXXX
11|..........xXXXXX
12|..........xXXXXX
13|..........xXXXXX
14|..........xXXXXX
15|.........xXXXXXX
16|.........xXXXXXX
17|.........xXXXXXX
18|.........xXXXXXX
19|..........xXXXXX
20|..........XXXXXX
21|.......D...DDDD...D
22|.......DDDDDyDDDDDD
23|........DDDDDDDDDD
24|...........DDDD
25|............ZZ
26|............ZZ
27|............ZZ
28|............ZZ
29|............ZZ
30|............ZZ
31|............ZZ
32|...........DyyD
33|............DD
""")

# =================================================================================================
# Lanceiro · lanças
# =================================================================================================
LANCA_1 = arma("""
  |012345678901234567890
 0|............i
 1|...........iIj
 2|...........iIj
 3|..........iIIIj
 4|..........iIjIj
 5|.........iIIjIIj
 6|..........iIjIj
 7|..........iIIIj
 8|...........iIj
 9|............I
10|...........oOOo
11|........jjjIIIIjjj
12|.........j.zz..j
13|..........RRRR
14|..........RRRR
15|...........RR
""", haste=(10, 47), cabo=(24, 33))
LANCA_3 = arma("""
  |012345678901234567890
 0|...........s
 1|..........sP
 2|.........sPP
 3|........sPPp..LL
 4|........sPPp...L
 5|.......sPPPp..LL
 6|.......sPPPp
 7|.......sPPPpp
 8|........sPPPp
 9|.........sPPp
10|..........sPPp
11|...........PPp
12|..........LLLLL
13|...........LuL
14|...........u.u
15|..........u...u
""", haste=(13, 47), mat='N', cabo=(25, 33))
LANCA_4 = arma("""
  |012345678901234567890
 0|............*
 1|............O
 2|.......O...*OO...O
 3|........O..*OO..O
 4|.........O.*OO.O
 5|..........O*OOO
 6|.......OOOO*OOOOOOO
 7|..........O*OOO
 8|.........O.*OO.O
 9|........O..OOO..O
10|.......O...OgO...O
11|...........OOO
12|............FF
13|...........F..F
14|..........F....F
15|..........F.....F
""", haste=(12, 47), mat='U', cabo=(25, 33))
LANCA_5 = arma("""
  |012345678901234567890
 0|............x
 1|...........xX
 2|...........xXX
 3|..........xXXX
 4|..........xXXX
 5|.........eDxXXD
 6|........DDDDDDDD.x
 7|.......xDDyDDDDDDX
 8|........DDDDDDDDDx
 9|.........DxDxDDDD
10|..........DDDDDD
11|...........DDDD
12|............DDD
13|............DD
""", haste=(14, 47), mat='d', cabo=(25, 33))

# =================================================================================================
# Guerreiro · machados
# =================================================================================================
MACHADO_1 = arma("""
  |012345678901234567890
12|........ij
13|.......iIIj
14|......iIIIIj
15|.....iIIIIIIoooo
16|.....iIIIIIIIIIj
17|.....iIIjjIIIIIj
18|.....iIIIIIIIIIj
19|.....iIIIIIIoooo
20|......iIIIIj
21|.......iIIj
22|........iIj
23|.........ij
""", haste=(11, 40), cabo=(26, 34))
MACHADO_3 = arma("""
  |012345678901234567890
 2|.....sP.........Ps
 3|....sPP..........PPs
 4|...sPP.....s.....PPp
 5|...sPP....LLL....PPp
 6|..sPPP...PPPPP...PPPp
 7|..sPPPPPPPPPPPPPPPPPp
 8|..sPPPPPPPPuuPPPPPPPp
 9|..sPPPPPPPPuuPPPPPPPp
10|..sPPPPPPPPPPPPPPPPPp
11|..sPPP...PPPPP...PPPp
12|...sPP....LLL....PPp
13|...sPP...........PPp
14|....sPP..........PPs
15|.....sP.........Ps
""", haste=(5, 44), mat='N', cabo=(25, 34))
MACHADO_4 = arma("""
  |012345678901234567890
 1|.........O
 2|....O....*.......
 3|.....O..OOOO
 4|......OOOOOOOO
 5|...OOOOOOOOOOOOQ
 6|....OOOOOggOOOOQQ
 7|..*OOOOOOgGgOOOOQQ
 8|....OOOOOggOOOOQQ
 9|...OOOOOOOOOOOOQ
10|......OOOOOOOO
11|.....O..OOOO
12|....O....*
13|.........O
""", haste=(3, 44), mat='U', cabo=(25, 34))
MACHADO_5 = arma("""
  |012345678901234567890
 1|...........x
 2|....x.x....xX
 3|...xDxDx...XX
 4|..xDDDDDD.DDDD
 5|..DDDDDDDDDDDDD
 6|.xDDDDDDDDDDDDDy
 7|..DDDDDDDDDDDDD
 8|.xDDDDDDDDDDDDD
 9|..DDDDDDDDDDDD
10|.xDDDDDDDDDD
11|..DDDDDDD.DD
12|..xDxDxD..DD
13|...x.x.x..DD
""", haste=(4, 44), mat='d', cabo=(25, 34))

# =================================================================================================
# Guardião · martelo e escudo
# =================================================================================================
MARTELO_1 = arma("""
  |012345678901234567890
 2|............ii
 3|..........iiIIjj
 4|.........iIjIIjIj
 5|........iIIjIIjIIj
 6|.........iIjIIjIj
 7|........iIIjIIjIIj
 8|.........iIjIIjIj
 9|..........jjIIjj
10|...........oOOo
11|............oo
20|...ooooo
21|..oGGGGGo
22|.oGGGPGGGo
23|oGGGPPPGGGo
24|oGGPPOPPGGo
25|oGPPOiOPPGo
26|oGGPPOPPGGo
27|oGGGPPPGGGo
28|.oGGGPGGGo
29|..oGGGGGo
30|...ooooo
""", haste=(10, 40), cabo=(24, 33), leg={'G': 'n_verde', 'P': 'n_palha'})
MARTELO_3 = arma("""
  |012345678901234567890
 1|...........ss
 2|.......sPPPPPPPPPp
 3|.......sPPPPPPPPPp
 4|.......sPPLLLLPPPp
 5|.......sPPPPPPPPPp
 6|.......SSSSSSSSSSS
 7|...........PP
17|PPPPPPPPPP
18|PNNNNNNNNP
19|PNNNNNNNNP
20|PNNNNuuNNP
21|PNNNuNNNNP
22|PNNuNNNNNP
23|PNNuNNNNNP
24|PNNuNNNNNP
25|PNNNuNNNNP
26|PNNNNuuNNP
27|PNNNNNNNNP
28|PNNNNNNNNP
29|PNNNNNNNNP
30|PNNNNNNNNP
31|PNNNNNNNNP
32|PNNNNNNNNP
33|PNNNNNNNNP
34|PPPPPPPPPP
""", haste=(8, 40), mat='N', cabo=(24, 33))
MARTELO_4 = arma("""
  |012345678901234567890
 0|...........*
 1|.......OOOOOOOOOO
 2|.......OOOOOOOOOQ
 3|......*OOOgggOOOQ*
 4|.......OOOOOOOOOQ
 5|.......QQQQQQQQQQ
 6|...........OO
17|...O.....O
18|....O.OO.O
19|..O.OOOOOO.O
20|...OOOOOOOOO
21|..OOOOOOOOOOO
22|.OOOOOggOOOOOO
23|OOOOOggGgOOOOO*
24|.OOOOOggOOOOOO
25|..OOOOOOOOOOO
26|...OOOOOOOOO
27|..O.OOOOOO.O
28|....O.OO.O
29|...O.....O
""", haste=(6, 40), mat='U', cabo=(24, 33))
MARTELO_5 = arma("""
  |012345678901234567890
 0|........x.......x
 1|........xx.....xx
 2|.......XXXXXXXXXXX
 3|.......XDDDDDDDDDX
 4|.......XDDDDyDDDDX
 5|.......XDDDDDDDDDX
 6|.......XXXXXXXXXXX
 7|...........dd
17|.x......x
18|.xx....xx
19|.DDDDDDDD
20|DDDDDDDDDD
21|DDDDDDDDDD
22|DDDDDDDDDD
23|DDDDyyDDDD
24|DDDyYYyDDD
25|DDDDyyDDDD
26|DDDDDDDDDD
27|DDDDDDDDDD
28|.DDDDDDDD
29|.DDDDDDDD
30|..DDDDDD
31|...DDDD
32|....DD
""", haste=(7, 40), mat='d', cabo=(24, 33))

# =================================================================================================
# Arqueiro · arcos
# =================================================================================================
def _arco(centros, mat, pontas, corda=('corda', 3), corda_x=15, extra=None):
    c = Camada(W, H)
    for y, x0 in centros.items():
        c.px(x0, y, LN[mat]); c.px(x0 + 1, y, LN[mat])
    y0, y1 = min(centros), max(centros)
    for x, y, v in pontas: c.px(x, y, LN[v] if isinstance(v, str) else v)
    for y in range(y0, y1 + 1):
        if c.get(corda_x, y) is None: c.px(corda_x, y, corda)
    for y in range(27, 33): c.px(12, y, LN['z']); c.px(13, y, LN['z'])
    if extra:
        for xx, yy, v in grade(LN, extra).pixels(): c.px(xx, yy, v)
    return c

def _curva(y_meio, meia, x_meio, x_ponta):
    """Centro do arco: x vai de x_ponta (nas pontas) a x_meio (no meio), em parábola."""
    t = {}
    for dy in range(-meia, meia + 1):
        f = (dy / meia) ** 2
        t[y_meio + dy] = round(x_meio + (x_ponta - x_meio) * f)
    return t

_c1 = _curva(30, 15, 9, 13)
ARCO_1 = _arco(_c1, 'W', [(13, 15, 'x'), (14, 14, 'x'), (13, 45, 'x'), (14, 46, 'x')], corda_x=15, extra="""
  |012345678901234567890
27|.........zz
28|........zz
29|........zz
30|........zz
31|........zz
32|........zz
33|.........zz
34|.......t
35|......FtF
36|......FrF
37|......F.F
38|.......r
""")
for _y, _x0 in _c1.items():
    if abs(_y - 30) in (6, 7, 11, 12): ARCO_1.px(_x0, _y, LN['b']); ARCO_1.px(_x0 + 1, _y, LN['b'])
def _enfeitar(arco, curva, passo, faixa, enfeite, afastamento=1):
    """Põe um enfeite do lado de fora do arco (à esquerda), a cada 'passo' linhas dentro de 'faixa'."""
    meio = (min(curva) + max(curva)) // 2
    for y, x0 in curva.items():
        dy = y - meio
        if faixa[0] <= abs(dy) <= faixa[1] and dy % passo == 0:
            for k, v in enumerate(enfeite):
                arco.px(x0 - afastamento - k, y, LN[v] if isinstance(v, str) else v)

_c3 = _curva(30, 17, 8, 13)
ARCO_3 = _arco(_c3, 'P', [(14, 13, 's'), (15, 12, 's'), (14, 47, 's'), (15, 47, 's')], corda=('luar', 3), corda_x=15,
               extra="""
  |012345678901234567890
13|............sP
14|...........sPp
15|..........sPp
27|......Lu
28|.....Lu
29|.....L
30|.....L
31|.....Lu
32|......Lu
""")
for y, x0 in _c3.items():
    if abs(y - 30) >= 14: ARCO_3.px(x0 - 1, y, LN['p'])

_c4 = _curva(30, 16, 9, 13)
ARCO_4 = _arco(_c4, 'O', [(14, 14, '*'), (15, 13, 'O'), (16, 12, 'O'), (14, 46, '*'), (15, 47, 'O')],
               corda=('alvo', 4), corda_x=16, extra="""
  |012345678901234567890
27|......*O*
28|.....OOgO
29|....*OgGgO
30|.....OOgO
31|......*O*
""")
_enfeitar(ARCO_4, _c4, 4, (4, 14), ['O', '*'])

_c5 = _curva(30, 17, 9, 13)
ARCO_5 = _arco(_c5, 'X', [(14, 13, 'D'), (15, 13, 'D'), (15, 12, 'y'), (14, 47, 'D'), (15, 47, 'D')],
               corda=('vermelho', 2), corda_x=16, extra="""
  |012345678901234567890
11|...........DD
12|..........DyDD
13|...........DDx
""")
_enfeitar(ARCO_5, _c5, 3, (3, 15), ['x'])

# =================================================================================================
# Caçador · bestas
# =================================================================================================
BESTA_1 = arma("""
  |012345678901234567890
21|......Ij
22|......WIj
23|.....WWt
24|.....WW.t
25|.jj..W....t
26|j..joWVVVVVVVWWWWWW
27|j..joWWWWWWWWWWWWWWW
28|.jj..W....t...WW
29|.....WW..t....WW
30|.....WWt......WW
31|......WIj
32|......Ij
""")
for _x in range(3, 18): BESTA_1.px(_x, 25, LN['i'] if _x < 6 else LN['W'] if _x > 14 else LN['I'])
BESTA_1.px(15, 25, LN['r']); BESTA_1.px(16, 25, LN['r']); BESTA_1.px(16, 24, LN['r'])
BESTA_3 = arma("""
  |012345678901234567890
18|.......SPPPPPPS
19|.......PNNNNNNP
20|.......PNNNNNNP
21|.....PPPPPPPPPPP
22|....PP.........
23|...PP.t........
24|...P...t.......
25|..PP....t......
26|..PNNNNNNNNNNNNNNN
27|..PNNuNNNNNNNNNNNNN
28|..PP....t....NN
29|...P...t.....NN
30|...PP.t......NN
31|....PP.......
32|.....PP
""")
BESTA_4 = arma("""
  |012345678901234567890
19|.......O
20|......OO
21|.....OO.t
22|....OO...t
23|...OO.....t
24|..OO*......t
25|.O*gO.......t
26|OOgGgOOOOOOOOOOOOOO
27|.O*gOOOOOOOOOOOOOOOO
28|..OO*......t..OO
29|...OO.....t...OO
30|....OO...t....OO
31|.....OO.t.....OO
32|......OO
33|.......O
""")
BESTA_5 = arma("""
  |012345678901234567890
18|.....xX
19|....xXX
20|...xXXxx.t
21|...XX.x.x..t
22|..xXX.......t
23|..XX.........t
24|..XX..........t
25|.DDD...........t
26|DyDDDDDDDDDDDDDDDD
27|DDDDdddddddddddddd
28|.DDD...........t.d
29|..XX..........t..d
30|..XX.........t...d
31|..xXX.......t
32|...XX.x.x..t
33|...xXXxx.t
34|....xXX
35|.....xX
""")

# =================================================================================================
# Assassino · adagas (uma na mão e outra na cintura)
# =================================================================================================
def _adagas(texto_mao, texto_cinto, leg=None):
    c = arma(texto_mao, leg=leg)
    for xx, yy, v in grade(dict(LN, **(leg or {})), texto_cinto).pixels(): c.px(xx, yy, v)
    return c

ADAGAS_1 = _adagas("""
  |012345678901234567890
15|............i
16|...........iIj
17|...........iIj
18|...........iIj
19|...........iIj
20|...........iIj
21|...........iIj
22|...........iIj
23|..........oiIjo
24|.........ooooooo
25|............zz
26|............zz
27|............zz
""", """
  |0123456789012345678901234567890
28|...................o.o
29|...................ZoZo
30|....................BBBB
31|.....................BBBB
32|......................BBBb
33|.......................bb
""")
ADAGAS_3 = _adagas("""
  |012345678901234567890
13|............s
14|...........sP
15|............sP
16|...........sPp
17|...........sPp
18|............sPp
19|...........sPPp
20|...........sPPp
21|............sPp
22|...........sPPp
23|...........sPPp
24|.........L.LLLL.L
25|..........LLuLL
26|............NN
27|............NN
""", """
  |0123456789012345678901234567890
29|....................LuL
30|.....................NN
31|......................Ps
32|.......................Ps
33|........................Ps
""")
ADAGAS_4 = _adagas("""
  |012345678901234567890
14|.......*O
15|........OO
16|.........OO
17|.........OO
18|.........OOO
19|..........OO
20|..........OOO
21|...........OO
22|...........OOQ
23|...........OOQ
24|..........OgggO
25|...........OOO
26|............zz
27|............zz
""", """
  |0123456789012345678901234567890
29|.....................OgO
30|......................zz
31|.......................OO
32|........................OO.
33|.........................OO*
""")
ADAGAS_5 = arma("""
  |012345678901234567890
17|......x.....x
18|.....xX....xX
19|....xXX...xXX..x
20|....XX...xXX..xX
21|...xXX...XX..xXX
22|...XX...xX...XX
23|...XX...XX..xXX
24|...XX...XX..XX
25|...DD...DD..DD
26|...DDDDDDDDDDD
27|....DDDDDyDDDD
""")

# =================================================================================================
# Mago Elemental · cajados
# =================================================================================================
CAJADO_1 = arma("""
  |012345678901234567890
 0|.......F........F
 1|......FFW......WFF
 2|.......FW......W.F
 3|.........W....W
 4|.........W.cC.W
 5|..........WCkCW
 6|...........cCW.FF
 7|...........WWWFF
 8|............WW
 9|...........FWW
10|..........FFWW
""", haste=(9, 47), cabo=(26, 33), leg={'F': 'n_folha'})
CAJADO_3 = arma("""
  |012345678901234567890
 0|.......sPp
 1|......sPp
 2|.....sPp.....s
 3|.....sP....sTTs
 4|.....sP....TffT
 5|.....sP....TfTT
 6|.....sPp....TT
 7|......sPp.......
 8|.......sPPPPPPP
 9|.........PLuLP
10|...........PP
""", haste=(11, 47), mat='N', cabo=(26, 33))
CAJADO_4 = arma("""
  |012345678901234567890
 0|............*
 1|.......*....O....*
 2|........O...O...O
 3|.........O.OOO.O
 4|..........OOOOO
 5|......*OOOOgGOOOO*
 6|..........OOgOO
 7|.........O.OOO.O
 8|........O...O...O
 9|.......*....O....*
10|...........OOO
""", haste=(11, 47), mat='U', cabo=(26, 33))
CAJADO_5 = arma("""
  |012345678901234567890
 1|..........x.x
 2|..........xXxX
 3|........DDDDDDDx
 4|......DDDHDDyDDD
 5|....xDDDDDDDDDDD
 6|...YyDDxDxDDDDD
 7|..YyhYe...DDDDD
 8|..YyhYDxDx.DDDD
 9|...YyDDDDDDDDD
10|.........DDDDD
11|...........DD
""", haste=(12, 47), mat='d', cabo=(26, 33))

# =================================================================================================
# Clérigo · cetros
# =================================================================================================
CETRO_1 = arma("""
  |012345678901234567890
 3|............ii
 4|...........iIIj
 5|..........iI..Ij
 6|..........I....I
 7|..........I...oI
 8|..........I..oOo
 9|...........j.oOo
10|............jjo
11|...........FFWW
12|..........F.WW
13|..........F.WW
14|.........F..WW
""", haste=(11, 33), cabo=(26, 31))
CETRO_3 = arma("""
  |012345678901234567890
 1|............ss
 2|...........sPPp
 3|..Lu......sP..Pp......
 4|...Lu....sP.TT.Pp.uL
 5|....LLu..sP.Tf.Pp.uL
 6|.....LLLLsPTTT.PpLL
 7|.......LLLsP..PpLL
 8|..........sPPPp
 9|...........PLP
""", haste=(10, 33), mat='P', cabo=(26, 31))
CETRO_4 = arma("""
  |012345678901234567890
 0|............*
 1|..........OOOOO
 2|.........O..O..O
 3|........O...O...O
 4|........O..OgO..O
 5|.......*OOOgGgOOO*
 6|........O..OgO..O
 7|........O...O...O
 8|.........O..O..O
 9|..........OOOOO
10|...........OOO
""", haste=(11, 33), mat='U', cabo=(26, 31))
CETRO_5 = arma("""
  |012345678901234567890
 2|....xX..........Xx
 3|...xDDX........XDDx
 4|..xDDDDX..yy..XDDDDx
 5|..DDDDDDDyYYyDDDDDDD
 6|...DDDDDDyhhyDDDDDD
 7|.....DDDDDyyDDDDD
 8|........DDDDDD
 9|..........DD
""", haste=(10, 33), mat='d', cabo=(26, 31))

# =================================================================================================
# Mago das Sombras · grimórios (flutuam à frente da mão)
# =================================================================================================
GRIMORIO_1 = arma("""
  |012345678901234567890
15|.....oBBBBBBBo
16|.....BBBBBBBBTT
17|.....BBbbbbBBTT
18|.....BBbOObBBTT
19|.....zzzOOzzzzT
20|.....BBbOObBBTT
21|.....BBbbbbBBTT
22|.....BBBBBBBBTT
23|.....oBBBBBBBo
24|......wwwwwwwr
25|.............r
26|............r
""")
GRIMORIO_3 = arma("""
  |012345678901234567890
15|.....sPPPPPPPs
16|.....PNNNNNNNPTT
17|.....PNNNuNNNPTT
18|.....PNNuNNNNPTT
19|.....PNNuNNNNPTT
20|.....PNNuNNNNPTT
21|.....PNNNuNNNPTT
22|.....PNNNNNNNPTT
23|.....sPPPPPPPs
24|......SSSSSSSS
25|..J...........J
26|...J..........J
27|....JJJJ......J
""")
GRIMORIO_4 = arma("""
  |012345678901234567890
13|.........*
14|....*.........*
15|.....KKKKKKKKKO
16|.....KOOOOOOOKOTT
17|.....KOKKKKKOKOTT
18|.*...KOKeeeKOKOTT..*
19|.....KOKeeeKOKOTT
20|.....KOKKKKKOKOTT
21|.....KOOOOOOOKOTT
22|.....KKKKKKKKKO
23|......qqqqqqqqq
24|....*.........*
25|.........*
""")
GRIMORIO_5 = arma("""
  |012345678901234567890
14|....x.......x
15|....xDDDDDDDx
16|.....DDDDDDDDTT
17|.....DDDXXXDDTT
18|.....DDXyyyXDTT
19|.....DDXyeyXDTT
20|.....DDXyyyXDTT
21|.....DDDXXXDDTT
22|.....DDDDDDDDTT
23|....xDDDDDDDx
24|....x.dddddddx
""")

# =================================================================================================
# Armas novas: 2 por classe (temas do corsário, da obsidiana, do bosque, do deserto, do mar e do monge)
# =================================================================================================
OBS = {'K': 'n_obs', 'k': ('obsidiana', 4), 'e': ('obsidiana', 0)}

ESPADA_6 = arma("""
  |012345678901234567890
 1|............i
 2|............iI
 3|............iI
 4|............iI
 5|............iI
 6|............iI
 7|............iI
 8|............iI
 9|............iI
10|............iI
11|............iI
12|............iI
13|............iI
14|............iI
15|............iI
16|............iI
17|............iI
18|............iI
19|............iI
20|............iI
21|...........oiIo
22|..........OOOOOO
23|.........O.oOOo.O
24|........O..OOOO..O
25|........O...oo
26|........O...zz
27|.........O..zz
28|..........O.zz
29|..........O.zz
30|..........O.zz
31|..........O.zz
32|...........OOOO
33|............OG
""", leg={'G': ('vermelho', 3)})
ESPADA_7 = arma("""
  |012345678901234567890
 2|............k
 3|...........kK
 4|..........kKKe
 5|..........kKhK
 6|.........kKKyKe
 7|..........kKhKK
 8|.........kKKKKe
 9|..........kKKyK
10|.........kKKhKKe
11|..........kKyKK
12|.........kKKhKKe
13|..........kKKKK
14|.........kKKyKKe
15|..........kKhKK
16|.........kKKKKKe
17|..........kKyKK
18|.........kKKhKKe
19|..........kKKKK
20|.........kKKyKKe
21|..........kKKKK
22|........hyYYyYYyh
23|.........KKKKKKK
24|..........K.zz.K
25|............zz
26|............zz
27|............zz
28|............zz
29|............zz
30|............zz
31|............zz
32|...........KyyK
33|............KK
""", leg=OBS)

LANCA_6 = arma("""
  |012345678901234567890
 0|........s...s...s
 1|.......sP..sPp..sP
 2|.......sP..sPp..sP
 3|.......sP..sPp..sP
 4|.......sPp.sPp.sPp
 5|........sPPPPPPPPp
 6|.........sPPPPPPp
 7|..........RcPPcR
 8|...........RPPR
 9|............PP
""", haste=(9, 47), mat='N', cabo=(24, 33), leg={'R': 'n_coral', 'N': 'n_serpe', 'c': ('alvo', 4)})
LANCA_7 = arma("""
  |012345678901234567890
 0|............i
 1|...........iIj
 2|...........iIj
 3|............Ij
 4|.....jiiiiiIIj
 5|....jIIIIIIIIj
 6|...jIIIIIIIIIjjj
 7|...iIIIIIIIIIj.Ij
 8|...iIIIIIIIIIj..j
 9|...jIIIIIIIIIj
10|....jIIIIIIIIj
11|.....jjjjjjIIj
12|...........oOOo
13|............RR
14|...........RRRR
""", haste=(12, 47), cabo=(24, 33))

MACHADO_6 = arma("""
  |012345678901234567890
 9|.........k
10|........kK
11|.......kKKK
12|......kKKhKe
13|.....kKKKyKKKK
14|....kKKyhKKKKK
15|...kKKhYyKKKKK
16|....kKKyhKKKKK
17|.....kKKKyKKKK
18|......kKKhKe
19|.......kKKK
20|........kK
21|.........k
""", haste=(8, 40), mat='K', cabo=(26, 34), leg=OBS)
MACHADO_7 = arma("""
  |012345678901234567890
10|..........FF
11|.........FWWF
12|........oOOOOW
13|......oOOOOOOWW
14|.....oOOvOOOOWW
15|....oOOOOvOOOWW
16|....oOOOOOvOOWW
17|.....oOOOOOOOWW
18|......oOOOOOOWW
19|........oOOOO
20|.........F.F
21|........FF.FF
""", haste=(10, 40), cabo=(26, 34), leg={'O': 'n_bronze', 'o': ('bronze', 4), 'v': ('folha', 4), 'F': 'n_folha'})

MARTELO_6 = arma("""
  |012345678901234567890
 1|.......kKKKKKKKKKKe
 2|.......kKKKyKKKKKKe
 3|.......kKKyhyKKyKKe
 4|.......kKKKyKKyhyKe
 5|.......kKKKKKKKyKKe
 6|.......kKKKKKKKKKKe
 7|...........KK
18|.kkkkkkkk
19|kKKKKKKKKe
20|kKKyKKKKKe
21|kKKKhKKKKe
22|kKKKKyKKKe
23|kKKKKYhKKe
24|kKKKyKKKKe
25|kKKhKKKKKe
26|kKyKKKKKKe
27|.kKKKKKKe
28|..kKKKKe
29|...kKKe
30|....ke
""", haste=(7, 40), mat='K', cabo=(24, 33), leg=OBS)
MARTELO_7 = arma("""
  |012345678901234567890
 1|..........F..F
 2|.........FWWWWF
 3|........wWWWWWWw
 4|........WWwWWwWW
 5|........WWWWWWWW
 6|........wWWwWWWw
 7|.........WWWWWW
 8|..........wWWw
 9|...........WW
19|..wwwwww
20|.wEEEEEEw
21|wEEEEEEEEw
22|wEEEFFEEEw
23|wEEFFFFEEw
24|wEEEFFEEEw
25|wEEEEFEEEw
26|wEEEEEEEEw
27|.wEEEEEEw
28|..wEEEEw
29|...wwww
""", haste=(9, 40), cabo=(24, 33), leg={'F': 'n_folha'})

_c6 = _curva(30, 17, 8, 13)
ARCO_6 = _arco(_c6, 'U', [(14, 13, 'O'), (15, 12, 'O'), (14, 47, 'O'), (15, 46, 'O')], corda=('luar', 3), corda_x=15,
               extra="""
  |012345678901234567890
27|......FO
28|.....FOO
29|....FFOo
30|....FOOo
31|.....FOO
32|......FO
""".replace('F', 'L'))
for _y, _x0 in _c6.items():
    _d = abs(_y - 30)
    if _d in (5, 10, 15): ARCO_6.px(_x0 - 1, _y, LN['O']); ARCO_6.px(_x0 - 2, _y, ('folha', 4))

_c7 = _curva(30, 13, 9, 12)
ARCO_7 = _arco(_c7, 'X', [(11, 16, 'X'), (10, 16, 'x'), (9, 15, 'x'), (11, 44, 'X'), (10, 44, 'x'), (9, 45, 'x')],
               corda=('corda', 3), corda_x=13, extra="""
  |012345678901234567890
26|.........tt
27|........btt
28|........tbt
29|........btt
30|........tbt
31|........btt
32|........tbt
33|.........tt
""")

BESTA_6 = arma("""
  |012345678901234567890
22|.......O
23|......OO.t
24|.....OO...t
25|....OO.....t
26|..ooOVVVVVVVVOO
27|..oOOOOOOOOOOOOWW
28|....OO.....t.WWWW
29|.....OO...t..WWW
30|......OO.t...WW
31|.......O.....WW
""", leg={'V': 'n_vinho' if False else 'n_madeira2'})
BESTA_7 = arma("""
  |012345678901234567890
20|......II
21|.....IIj
22|.....II.t
23|....II...t
24|....II....t
25|jiI.II.....t
26|IIIIIIIIIIIIIIIIIi
27|jiI.WWWWWWWWWWWWWWW
28|....II.....t..WW
29|....II....t...WWtt
30|.....II..t....WWtt
31|.....IIjt.......tt
32|......II
""")

ADAGAS_6 = _adagas("""
  |012345678901234567890
14|............k
15|...........kK
16|...........kKe
17|..........kKye
18|...........kKe
19|..........kKhe
20|...........kKe
21|..........kKye
22|...........kKe
23|..........yYYYy
24|...........KKK
25|............zz
26|............zz
27|............zz
""", """
  |0123456789012345678901234567890
29|....................yYy
30|.....................KK
31|......................kK
32|.......................kK
33|........................ke
""", leg=OBS)
ADAGAS_7 = _adagas("""
  |012345678901234567890
14|.........i
15|........iI
16|.........iI
17|.........iIj
18|..........iIj
19|..........iIj
20|...........iIj
21|...........iIj
22|...........iIj
23|..........oOcOo
24|...........OOO
25|............zz
26|............zz
27|............zz
""", """
  |0123456789012345678901234567890
29|....................oOcO
30|.....................OO
31|......................II
32|......................iII
33|.......................iI
""", leg={'c': ('serpe', 4)})

CAJADO_6 = arma("""
  |012345678901234567890
 0|........R.....R
 1|.......RR....RR
 2|........R.R..R..R
 3|.........RR.RR.RR
 4|..........RffRR
 5|..........RffR
 6|...........RRR
 7|............RR
 8|............RR
""", haste=(8, 47), mat='N', cabo=(26, 33), leg={'R': 'n_coral', 'N': 'n_serpe', 'f': ('alvo', 4)})
CAJADO_7 = arma("""
  |012345678901234567890
 0|...........k
 1|.........kK.Kk
 2|........kK...Kk
 3|........K.yYy.K
 4|.......kK.YhY.Kk
 5|........K.yYy.K
 6|........kK...Kk
 7|.........kKKKk
 8|...........KK
 9|..........kKKk
""", haste=(9, 47), mat='K', cabo=(26, 33), leg=OBS)

CETRO_6 = arma("""
  |012345678901234567890
 0|............OO
 1|...........O..O
 2|............OO
 3|.......*..OOOOOO..*
 4|..........OYYYYO
 5|........*.OYffYO.*
 6|..........OYffYO
 7|..........OYYYYO
 8|..........OOOOOO
 9|...........OOOO
10|............OO
""", haste=(10, 33), mat='U', cabo=(26, 31), leg={'f': ('alvo', 4), 'Y': ('ouro', 4)})
CETRO_7 = arma("""
  |012345678901234567890
 1|............f
 2|...........fLf
 3|.......L...fLf...L
 4|.......fL..fLf..Lf
 5|........fL.fLf.Lf
 6|.........fLfLfLf
 7|..........fLLLf
 8|.........GGGGGG
 9|..........GGGG
10|............OO
""", haste=(10, 33), mat='W', cabo=(26, 31), leg={'L': 'n_lotus', 'f': ('alvo', 4), 'G': 'n_folha'})

GRIMORIO_6 = arma("""
  |012345678901234567890
13|...ee
14|..eKKe
15|....eKKKKKKKKK
16|.....KKKKKKKKKTT
17|.....KKKxxxKKKTT
18|.....KKxmmmxKKTT
19|.....KKxmxmxKKTT
20|.....KKKxxxKKKTT
21|.....KKKKKKKKKTT
22|.....KKKKKKKKKTT
23|....eKKKKKKKKK
24|..eKKe.vvvvvvvv
25|...ee
""", leg={'K': 'n_pena', 'e': ('carvao', 1), 'x': ('osso', 3), 'm': ('purpura', 4)})
GRIMORIO_7 = arma("""
  |012345678901234567890
14|.....F......F
15|....FWWWWWWWWW
16|.....WwWWWwWWWTT
17|.....WWwWWwWWWTT
18|.....WWWvGvWWWTT
19|.....WwWGgGWwWTT
20|.....WWWvGvWWWTT
21|.....WWwWWwWWWTT
22|.....WwWWWWwWWTT
23|....FWWWWWWWWW
24|.....F.wwwwwwww
""", leg={'F': 'n_folha', 'G': ('folha', 4), 'g': ('folha', 2), 'v': ('madeira', 1)})

FORCADO = velhas.FORCADO

# Classe, arma e os nomes dos 5 níveis. O nível II é a arma que já existia.
CLASSES = [
    ('espada', 'Espadachim', 'Espada', [
        (ESPADA_1, 'Espada da vanguarda'), (velhas.ESPADA, 'Espada longa'), (ESPADA_3, 'Sabre crescente'),
        (ESPADA_4, 'Flamberga solar'), (ESPADA_5, 'Presa de dragão'), (ESPADA_6, 'Rapieira do corsário'),
        (ESPADA_7, 'Lâmina de obsidiana')]),
    ('lanca', 'Lanceiro', 'Lança', [
        (LANCA_1, 'Lança de javali'), (velhas.LANCA, 'Lança de guerra'), (LANCA_3, 'Glaive lunar'),
        (LANCA_4, 'Lança dos raios'), (LANCA_5, 'Lança-dragão'), (LANCA_6, 'Tridente das marés'),
        (LANCA_7, 'Alabarda')]),
    ('machado', 'Guerreiro', 'Machado', [
        (MACHADO_1, 'Machado barbado'), (velhas.MACHADO, 'Machado de batalha'), (MACHADO_3, 'Machado das duas luas'),
        (MACHADO_4, 'Machado do sol'), (MACHADO_5, 'Machado serrilhado'), (MACHADO_6, 'Machado de obsidiana'),
        (MACHADO_7, 'Machado do bosque')]),
    ('martelo', 'Guardião', 'Martelo e escudo', [
        (MARTELO_1, 'Maça e broquel'), (velhas.MARTELO_E_ESCUDO, 'Martelo e escudo pipa'),
        (MARTELO_3, 'Martelo e pavês lunar'), (MARTELO_4, 'Malho e escudo do sol'),
        (MARTELO_5, 'Martelo e escudo de escamas'), (MARTELO_6, 'Malho e escudo de obsidiana'),
        (MARTELO_7, 'Martelo de raiz e escudo de casca')]),
    ('arco', 'Arqueiro', 'Arco', [
        (ARCO_1, 'Arco de caça'), (velhas.ARCO, 'Arco recurvo'), (ARCO_3, 'Arco crescente'),
        (ARCO_4, 'Arco dos raios'), (ARCO_5, 'Arco de osso de dragão'), (ARCO_6, 'Arco élfico'),
        (ARCO_7, 'Arco de chifre')]),
    ('besta', 'Caçador', 'Besta', [
        (BESTA_1, 'Besta leve'), (velhas.BESTA, 'Besta de caça'), (BESTA_3, 'Besta de repetição'),
        (BESTA_4, 'Besta pesada do sol'), (BESTA_5, 'Besta mandíbula'), (BESTA_6, 'Besta de mão do corsário'),
        (BESTA_7, 'Besta-arpão')]),
    ('adagas', 'Assassino', 'Adagas', [
        (ADAGAS_1, 'Punhal e facas'), (velhas.ADAGAS, 'Adagas gêmeas'), (ADAGAS_3, 'Kris lunares'),
        (ADAGAS_4, 'Adagas do sol'), (ADAGAS_5, 'Garras de dragão'), (ADAGAS_6, 'Punhais de obsidiana'),
        (ADAGAS_7, 'Jambiyas do deserto')]),
    ('cajado', 'Mago Elemental', 'Cajado', [
        (CAJADO_1, 'Cajado de galho vivo'), (velhas.CAJADO, 'Cajado dos elementos'), (CAJADO_3, 'Cajado da lua'),
        (CAJADO_4, 'Cajado do sol'), (CAJADO_5, 'Cajado do dragão'), (CAJADO_6, 'Cajado de coral'),
        (CAJADO_7, 'Cajado de brasa')]),
    ('cetro', 'Clérigo', 'Cetro', [
        (CETRO_1, 'Bordão do peregrino'), (velhas.CETRO, 'Cetro do sol nascente'), (CETRO_3, 'Cetro da pérola'),
        (CETRO_4, 'Cetro da estrela'), (CETRO_5, 'Cetro das asas'), (CETRO_6, 'Lanterna sagrada'),
        (CETRO_7, 'Cetro do lótus')]),
    ('grimorio', 'Mago das Sombras', 'Grimório', [
        (GRIMORIO_1, 'Livro de fivelas'), (velhas.GRIMORIO, 'Grimório do olho'), (GRIMORIO_3, 'Grimório acorrentado'),
        (GRIMORIO_4, 'Grimório do eclipse'), (GRIMORIO_5, 'Grimório de escamas'), (GRIMORIO_6, 'Grimório do corvo'),
        (GRIMORIO_7, 'Grimório de raízes')]),
]

if __name__ == '__main__':
    import conjuntos as cj
    roupa = Conjunto('lenhador', 'Lenhador', 'roupa', 0, None, cj.ROUPAS['lenhador'].tronco,
                     cj.ROUPAS['lenhador'].pernas, cj.ROUPAS['lenhador'].pes)
    figs = []
    for chave, classe, tipo, niveis in CLASSES:
        for a, nome in niveis: figs.append(montar(roupa=roupa, arma=a))
    folha(figs[:35], caminho_previa('armas_a.png'), zoom=4, colunas=7)
    folha(figs[35:], caminho_previa('armas_b.png'), zoom=4, colunas=7)
    print('ok')
