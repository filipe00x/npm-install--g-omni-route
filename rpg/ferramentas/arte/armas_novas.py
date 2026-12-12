"""As 5 armas de cada classe (níveis I a V) e o forcado inicial.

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


def arma(texto, haste=None, mat='W', cabo=None, x=12):
    """Desenha a arma; haste=(y0, y1) põe um cabo de 2 pixels em x, x+1 (cabo=(y0, y1) enrolado em couro)."""
    c = Camada(W, H)
    if haste:
        for y in range(haste[0], haste[1] + 1):
            m = LN['z'] if cabo and cabo[0] <= y <= cabo[1] else LN[mat]
            c.px(x, y, m); c.px(x + 1, y, m)
    d = grade(LN, texto)
    for xx, yy, v in d.pixels(): c.px(xx, yy, v)
    return c


# =================================================================================================
# Espadachim · espadas
# =================================================================================================
ESPADA_1 = arma("""
  |012345678901234567890
11|............i
12|...........iIj
13|...........iIj
14|...........iIj
15|...........iIj
16|...........iIj
17|...........iIj
18|...........iIj
19|...........iIj
20|...........iIj
21|...........iIj
22|...........iIj
23|...........iIj
24|........jjjjjjjjj
25|........IIIIIIIII
26|............zz
27|............zz
28|............zz
29|............zz
30|............zz
31|............zz
32|...........jIIj
33|............II
""")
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
 4|..........iIIIj
 5|..........iIIIj
 6|...........iIj
 7|............I
 8|.........jjjIIjjj
""", haste=(9, 47), cabo=(24, 33))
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
16|........jIIIi
17|.......jIIIIIi
18|......jIIIIIIIWW
19|......iIIIIIIIWW
20|......jIIIIIIIWW
21|.......jIIIIIi
22|........jIIIi
""", haste=(16, 38), cabo=(26, 34))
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
 3|..........jIIj
 4|.........iWWWWj
 5|........iWiWWiWj
 6|........WWWWWWWW
 7|........WiWWWiWW
 8|........WWWWWWWW
 9|.........WiWWiW
10|..........WWWW
11|...........WW
20|...jjjjj
21|..jEEEEEj
22|.jEEEEEEEj
23|jEEEEEEEEEj
24|jEEEEiEEEEj
25|jEEEiIiEEEj
26|jEEEEiEEEEj
27|jEEEEEEEEEj
28|.jEEEEEEEj
29|..jEEEEEj
30|...jjjjj
""", haste=(10, 40), cabo=(24, 33))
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

ARCO_1 = _arco(_curva(30, 12, 10, 13), 'W', [(13, 17, 'V'), (13, 43, 'V')], corda_x=14)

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
21|......II
22|......WI
23|.....WWt
24|.....WW.t
25|....WW...t
26|....WWVVVVVVVWWWW
27|....WWWWWWWWWWWWWW
28|....WW...t...WW
29|.....WW.t....WW
30|.....WWt.....WW
31|......WI
32|......II
""")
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
def _adagas(texto_mao, texto_cinto):
    c = arma(texto_mao)
    for xx, yy, v in grade(LN, texto_cinto).pixels(): c.px(xx, yy, v)
    return c

ADAGAS_1 = _adagas("""
  |012345678901234567890
17|............i
18|...........iI
19|...........iI
20|...........iI
21|...........iI
22|...........iI
23|...........iIj
24|...........iIj
25|..........jjjjj
26|............ZZ
27|............ZZ
""", """
  |0123456789012345678901234567890
29|....................ZZ
30|.....................ZZ
31|......................Ij
32|.......................Ij
33|........................Ij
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
 2|.........W.....W
 3|.........W.....W
 4|..........W...W
 5|..........W.cCW
 6|...........WCkW
 7|...........WWW
 8|............WW
""", haste=(9, 47), cabo=(26, 33))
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
 5|............ii
 6|...........iIIj
 7|...........iIIj
 8|............jj
 9|...........FFWW
10|..........F.WW
11|..........F.WW
12|.........F..WW
""", haste=(13, 33), cabo=(26, 31))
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
16|.....bBBBBBBBb
17|.....BBBBBBBBTT
18|.....BBBBBBBBTT
19|.....BBBBBBBBTT
20|.....zzzzzzzzTT
21|.....BBBBBBBBTT
22|.....BBBBBBBBTT
23|.....BBBBBBBBTT
24|.....bBBBBBBBb
25|......wwwwwwww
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

FORCADO = velhas.FORCADO

# Classe, arma e os nomes dos 5 níveis. O nível II é a arma que já existia.
CLASSES = [
    ('espada', 'Espadachim', 'Espada', [
        (ESPADA_1, 'Espada curta de ferro'), (velhas.ESPADA, 'Espada longa'), (ESPADA_3, 'Sabre crescente'),
        (ESPADA_4, 'Flamberga solar'), (ESPADA_5, 'Presa de dragão')]),
    ('lanca', 'Lanceiro', 'Lança', [
        (LANCA_1, 'Lança de caça'), (velhas.LANCA, 'Lança de guerra'), (LANCA_3, 'Glaive lunar'),
        (LANCA_4, 'Lança dos raios'), (LANCA_5, 'Lança-dragão')]),
    ('machado', 'Guerreiro', 'Machado', [
        (MACHADO_1, 'Machadinha'), (velhas.MACHADO, 'Machado de batalha'), (MACHADO_3, 'Machado das duas luas'),
        (MACHADO_4, 'Machado do sol'), (MACHADO_5, 'Machado serrilhado')]),
    ('martelo', 'Guardião', 'Martelo e escudo', [
        (MARTELO_1, 'Maça e broquel'), (velhas.MARTELO_E_ESCUDO, 'Martelo e escudo pipa'),
        (MARTELO_3, 'Martelo e pavês lunar'), (MARTELO_4, 'Malho e escudo do sol'),
        (MARTELO_5, 'Martelo e escudo de escamas')]),
    ('arco', 'Arqueiro', 'Arco', [
        (ARCO_1, 'Arco curto'), (velhas.ARCO, 'Arco recurvo'), (ARCO_3, 'Arco crescente'),
        (ARCO_4, 'Arco dos raios'), (ARCO_5, 'Arco de osso de dragão')]),
    ('besta', 'Caçador', 'Besta', [
        (BESTA_1, 'Besta leve'), (velhas.BESTA, 'Besta de caça'), (BESTA_3, 'Besta de repetição'),
        (BESTA_4, 'Besta pesada do sol'), (BESTA_5, 'Besta mandíbula')]),
    ('adagas', 'Assassino', 'Adagas', [
        (ADAGAS_1, 'Facas de ferro'), (velhas.ADAGAS, 'Adagas gêmeas'), (ADAGAS_3, 'Kris lunares'),
        (ADAGAS_4, 'Adagas do sol'), (ADAGAS_5, 'Garras de dragão')]),
    ('cajado', 'Mago Elemental', 'Cajado', [
        (CAJADO_1, 'Galho bifurcado'), (velhas.CAJADO, 'Cajado dos elementos'), (CAJADO_3, 'Cajado da lua'),
        (CAJADO_4, 'Cajado do sol'), (CAJADO_5, 'Cajado do dragão')]),
    ('cetro', 'Clérigo', 'Cetro', [
        (CETRO_1, 'Cetro do peregrino'), (velhas.CETRO, 'Cetro do sol nascente'), (CETRO_3, 'Cetro da pérola'),
        (CETRO_4, 'Cetro da estrela'), (CETRO_5, 'Cetro das asas')]),
    ('grimorio', 'Mago das Sombras', 'Grimório', [
        (GRIMORIO_1, 'Livro de couro'), (velhas.GRIMORIO, 'Grimório do olho'), (GRIMORIO_3, 'Grimório acorrentado'),
        (GRIMORIO_4, 'Grimório do eclipse'), (GRIMORIO_5, 'Grimório de escamas')]),
]

if __name__ == '__main__':
    import conjuntos as cj
    roupa = Conjunto('lenhador', 'Lenhador', 'roupa', 0, None, cj.ROUPAS['lenhador'].tronco,
                     cj.ROUPAS['lenhador'].pernas, cj.ROUPAS['lenhador'].pes)
    figs = []
    for chave, classe, tipo, niveis in CLASSES:
        for a, nome in niveis: figs.append(montar(roupa=roupa, arma=a))
    folha(figs[:25], caminho_previa('armas_a.png'), zoom=4, colunas=5)
    folha(figs[25:], caminho_previa('armas_b.png'), zoom=4, colunas=5)
    print('ok')
