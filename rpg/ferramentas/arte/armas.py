"""As armas das 10 classes e o forcado inicial, para o herói grande (mão em x 11..14, y 28..31)."""
import os, sys, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from conjuntos import *

mat('w_madeira', 'madeira', 2); mat('w_madeira2', 'madeira', 3); mat('w_ouro', 'ouro', 3)
mat('w_cabo', 'couro', 1, 'tranca'); mat('w_ferro', 'ferro', 2); mat('w_escudo', 'tabardo', 3)
mat('w_livro', 'purpura', 2); mat('w_fita', 'linho', 3); mat('w_borla', 'vermelho', 2, 'pregas')
mat('w_aco', 'aco', 3); mat('w_aco2', 'aco', 2); mat('w_escura', 'purpura', 1)
LW = {'W': 'w_madeira', 'w': 'w_madeira2', 'O': 'w_ouro', 'z': 'w_cabo', 'I': 'w_ferro', 'E': 'w_escudo',
      'B': 'w_livro', 'F': 'w_fita', 'R': 'w_borla', 'A': 'w_aco', 'a': 'w_aco2', 'Y': 'w_escura',
      '^': ('aco', 4), 's': ('aco', 3), 'm': ('aco', 2), 'f': ('aco', 1), '#': ('aco', 0),
      '*': ('ouro', 4), 'o': ('ouro', 1), 'G': ('gema', 2), 'g': ('gema', 4), 'h': ('gema', 1),
      'C': ('cristal', 3), 'c': ('cristal', 4), 'K': ('cristal', 2), 'k': ('cristal', 1),
      'P': ('purpura', 4), 'p': ('purpura', 3), 'd': ('purpura', 0), 'L': ('linho', 3), 'l': ('linho', 2),
      'S': ('ferro', 3), 'x': ('ferro', 1), 'r': ('vermelho', 3), 'u': ('corda', 3), 'U': ('corda', 1),
      'q': ('vermelho', 4), 'y': ('palha', 3), 'Q': ('ouro', 2), 'e': ('olho', 0)}

def arma(tabela):
    c = Camada(W, H); c.segmentos(LW, tabela); return c

def haste(y0, y1, x=12, cabo=None, mat='W'):
    t = {y: (x, mat * 2) for y in range(y0, y1 + 1)}
    if cabo:
        for y in range(cabo[0], cabo[1] + 1): t[y] = (x, 'zz')
    return t

ESPADA = arma({
    1: (12, "ss"),
    **{y: (11, "^sfm") for y in range(2, 21)},
    21: (11, "^ssm"), 22: (11, "^ssm"),
    23: [(6, "O"), (11, "^ssm"), (19, "O")],
    24: (6, "OOOOOGGOOOOOOO"),
    25: (7, "oooogggooooo"),
    **{y: (12, "zz") for y in range(26, 32)},
    32: (11, "OOOO"), 33: (11, "OGgO"), 34: (12, "OO"),
})

LANCA = arma({
    **haste(12, 44, cabo=(24, 33)),
    0: (12, "^"), 1: (12, "^s"), 2: (11, "^^sm"), 3: (11, "^sfm"), 4: (10, "^^sfmm"), 5: (10, "^ssfmm"),
    6: (10, "^ssfmm"), 7: (11, "^sfm"), 8: (11, "^sfm"), 9: (12, "sm"),
    10: (10, "OOOOOO"), 11: [(11, "oOOo"), (10, "R")], 12: (9, "RR"), 13: (9, "RRR"), 14: (9, "RRR"),
    15: (9, "R.R"), 16: (9, "R"),
    45: (12, "SS"), 46: (12, "SS"), 47: (12, "xx"),
})

MACHADO = arma({
    **haste(14, 44, cabo=(25, 34)),
    1: (12, "^s"), 2: (12, "^s"), 3: [(5, "^s"), (12, "^s")], 4: [(4, "^ssm"), (12, "sm")],
    5: [(3, "^sssmm"), (11, "aAAa")], 6: (3, "^ssssmmmaAAa"), 7: (2, "^sssssmmmaAAa"),
    8: (2, "^ssOOOsmmaAAaAA"), 9: (2, "^sOsssOmmaAGaAA"), 10: (2, "^ssOOOsmmaAAaAA"),
    11: (2, "^ssssssmmaAAa"), 12: (2, "^sssssmmfaAAa"), 13: (3, "^ssssmmfaAAa"), 14: (3, "^sssmmf"),
    15: (4, "^ssmf"), 16: (5, "^sm"), 17: (6, "^s"),
    43: (12, "SS"), 44: (12, "xx"),
})

def _martelo_e_escudo():
    t = {**haste(9, 40, cabo=(24, 33)),
         0: (12, "^s"), 1: (12, "^s"),
         2: (8, "^sssssssmm"), 3: (8, "^OOOOOOOOm"), 4: (8, "^ssssssssm"), 5: (8, "^sssOOsssm"),
         6: (8, "^ssssssssm"), 7: (8, "^OOOOOOOOm"), 8: (8, "^mmmmmmmmf"),
         41: (12, "OO")}
    c = arma(t)
    # Escudo pipa no braço de trás, à frente do corpo.
    esc = {20: (2, "OOOOOOOO"), 21: (1, "OEEEEEEEEO"), 22: (1, "OEEEEEEEEO"), 23: (1, "OEEEEEEEEO"),
           24: (1, "OEEEOOEEEO"), 25: (1, "OEEOOOOEEO"), 26: (1, "OEOOAAOOEO"), 27: (1, "OEOOAAOOEO"),
           28: (1, "OEEOOOOEEO"), 29: (1, "OEEEOOEEEO"), 30: (1, "OEEEEEEEEO"), 31: (1, "OEEEEEEEEO"),
           32: (2, "OEEEEEEO"), 33: (2, "OEEEEEEO"), 34: (3, "OEEEEO"), 35: (3, "OEEEEO"),
           36: (4, "OEEO"), 37: (4, "OEEO"), 38: (5, "OO")}
    c.segmentos(LW, esc)
    for x, y in ((4, 23), (7, 23), (3, 26), (8, 26), (4, 29), (7, 29)):   # raios do sol
        c.px(x, y, 'w_ouro')
    return c
MARTELO_E_ESCUDO = _martelo_e_escudo()

def _arco():
    c = Camada(W, H)
    centros = {26: 12.5, 25: 12, 24: 11.5, 23: 11, 22: 10.5, 21: 10.5, 20: 10, 19: 10, 18: 10, 17: 10,
               16: 10.5, 15: 11, 14: 11.5, 13: 12.5}
    for y, cx in centros.items():
        for yy in (y, 59 - y):
            x0 = int(math.floor(cx - 0.5))
            if yy < H:
                c.px(x0, yy, 'w_madeira'); c.px(x0 + 1, yy, 'w_madeira')
    for y in range(27, 33): c.px(12, y, 'w_cabo'); c.px(13, y, 'w_cabo')
    for y in (26, 33): c.px(12, y, 'w_ouro'); c.px(13, y, 'w_ouro')
    # Pontas recurvas douradas e a corda.
    for x, y in ((13, 12), (14, 12), (14, 11), (13, 46), (14, 46), (14, 47)):
        c.px(x, y, 'w_ouro')
    for y in range(12, 47): c.px(15, y, ('corda', 3))
    for y in (17, 20, 39, 42): c.px(10, y, ('ouro', 4))   # runas nos braços do arco
    return c
ARCO = _arco()

def _besta():
    c = Camada(W, H)
    t = {
        25: [(0, "^s"), (2, "wwwwwwww"), (10, "rr")],          # virote com penas vermelhas
        26: (3, "WWWWWWWWWWWWWWW"),                            # coronha
        27: [(3, "WWWWOOOOWWWWWWWWWW")],
        28: (3, "WWWWWWWWWWWWWWW"),
        29: (12, "WW"), 30: (12, "WW"), 31: (12, "WW"),
    }
    c.segmentos(LW, t)
    # Arco de aço da besta, curvo para a frente, e a corda puxada até a noz.
    pontos = {19: 6, 20: 5, 21: 5, 22: 4, 23: 4, 24: 3, 25: 3, 26: 3, 27: 3, 28: 3, 29: 4, 30: 4, 31: 5,
              32: 5, 33: 6, 34: 6}
    for y, x in pontos.items():
        c.px(x, y, 'w_aco'); c.px(x - 1, y, 'w_aco')
    for (x0, y0) in ((6, 19), (6, 34)):
        n = 12
        for i in range(n + 1):
            x = round(x0 + (12 - x0) * i / n); y = round(y0 + (27 - y0) * i / n)
            if c.get(x, y) is None: c.px(x, y, ('corda', 3))
    c.px(1, 27, ('aco', 4)); c.px(1, 26, ('aco', 4))
    return c
BESTA = _besta()

ADAGAS = arma({
    15: (12, "P"), 16: (12, "Pd"), **{y: (12, "Pd") for y in range(17, 26)},
    18: (12, "PY"), 21: (12, "PY"), 24: (12, "PY"),
    26: (11, "OOOO"), 27: (10, "OoGGoO"), 28: (10, "O"), 29: (15, "O"),
    32: (12, "OG"),
    # Segunda adaga na bainha, na cintura.
    31: (21, "OO"),
})
for i, (x, y) in enumerate([(22, 32), (23, 33), (24, 34), (25, 35), (26, 36), (27, 37)]):
    ADAGAS.px(x, y, ('couro_esc', 1)); ADAGAS.px(x + 1, y, ('couro_esc', 2))
ADAGAS.px(20, 30, 'w_ouro'); ADAGAS.px(21, 30, ('gema', 2))

def _cajado():
    c = arma({**haste(8, 47, cabo=(26, 33)),
              14: (12, "OO"), 22: (12, "OO"), 40: (12, "OO"), 46: (12, "SS"), 47: (12, "xx"),
              0: (12, "cC"), 1: (11, "cCCK"), 2: (10, "cCCCKk"), 3: (10, "cCCCKk"), 4: (10, "CCCKKk"),
              5: (11, "CKKk"), 6: (12, "Kk"),
              7: [(10, "O"), (15, "O")], 8: (11, "OOOO")})
    for x, y in ((9, 6), (9, 5), (9, 4), (16, 6), (16, 5), (16, 4)): c.px(x, y, 'w_ouro')
    c.px(9, 3, ('ouro', 4)); c.px(16, 3, ('ouro', 4))
    # Orbes dos elementos: fogo, gelo e raio.
    for x, y, v in ((6, 2, ('vermelho', 3)), (7, 2, ('vermelho', 4)), (6, 3, ('vermelho', 2)),
                    (18, 1, ('cristal', 4)), (18, 2, ('cristal', 2)),
                    (17, 9, ('palha', 3)), (18, 10, ('palha', 2))):
        c.px(x, y, v)
    return c
CAJADO = _cajado()

def _cetro():
    c = arma({**{y: (12, "LL") for y in range(11, 32)}, 16: (12, "OO"), 24: (12, "OO"),
              **{y: (12, "zz") for y in range(26, 32)}, 32: (11, "OOOO"), 33: (12, "OO")})
    cx, cy = 12.5, 5.5
    for y in range(0, 12):
        for x in range(6, 20):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if d <= 3.3: c.px(x, y, 'w_ouro')
    for ang in range(0, 360, 45):
        a = math.radians(ang)
        for r in (4.3, 5.2):
            x = int(math.floor(cx + r * math.cos(a))); y = int(math.floor(cy + r * math.sin(a)))
            if 0 <= y < 11: c.px(x, y, 'w_ouro')
    for x, y, v in ((12, 5, ('linho', 4)), (13, 5, ('cristal', 3)), (12, 6, ('cristal', 3)), (13, 6, ('cristal', 2))):
        c.px(x, y, v)
    for x, y in ((11, 11), (10, 12), (11, 12), (10, 13), (9, 14), (10, 14), (9, 15)):   # fita
        c.px(x, y, 'w_fita')
    return c
CETRO = _cetro()

def _grimorio():
    c = arma({
        16: (5, "SBBBBBBS"),
        17: (5, "BBBBBBBBl"),
        18: (5, "BBBOOOBBl"),
        19: (5, "BBOdPdOBl"),
        20: (5, "BBOPePOBl"),
        21: (5, "BBOdPdOBl"),
        22: (5, "BBBOOOBBl"),
        23: (5, "BBBBBBBBl"),
        24: (5, "SBBBBBBSl"),
        25: (6, "xxxxxxxx"),
    })
    for x, y in ((3, 18), (4, 14), (14, 15), (15, 20), (3, 23), (8, 13), (13, 27), (6, 27)):
        c.px(x, y, ('purpura', 4))
    for x, y in ((2, 20), (11, 13), (15, 24), (9, 27)):
        c.px(x, y, ('purpura', 3))
    return c
GRIMORIO = _grimorio()

FORCADO = arma({
    **haste(12, 47), 26: (12, "uu"), 27: (12, "UU"),
    4: [(10, "s"), (12, "^s"), (15, "s")],
    **{y: [(10, "m"), (12, "sm"), (15, "m")] for y in range(5, 10)},
    10: (10, "ssssss"), 11: (11, "mmmm"), 12: (12, "mm"), 13: (12, "Sm"), 14: (12, "mm"),
})

ARMAS = {
    'forcado': FORCADO, 'espada': ESPADA, 'lanca': LANCA, 'machado': MACHADO, 'martelo': MARTELO_E_ESCUDO,
    'arco': ARCO, 'besta': BESTA, 'adagas': ADAGAS, 'cajado': CAJADO, 'cetro': CETRO, 'grimorio': GRIMORIO,
}

if __name__ == '__main__':
    figs = [figura(peito='lenhador', arma=a) for a in ARMAS.values()]
    folha(figs[:6], caminho_previa('teste_armas1.png'), zoom=4)
    folha(figs[6:], caminho_previa('teste_armas2.png'), zoom=4)
    print('ok')
