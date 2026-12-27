"""Monstros do Vale do Trigo e as armas na mão do herói, para a luta no terreno.

Os monstros são desenhados aqui com o contorno colorido já pronto (o mesmo do jogo). As armas na
mão ficam em pé, com a ponta para cima e sem contorno; o jogo contorna, gira 90 graus no golpe e
encaixa o cabo na mão do herói do mapa.

Prévia:  python3 ferramentas/arte/luta.py   (gera previas/luta.png)
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa

import math
from PIL import Image

BAYER4 = [0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5]
def bayer(x, y): return (BAYER4[(y & 3) * 4 + (x & 3)] + 0.5) / 16

def hexrgb(v): return ((v >> 16) & 255, (v >> 8) & 255, v & 255)

class Tela:
    def __init__(s, w, h):
        s.w, s.h = w, h
        s.px = {}
    def ponto(s, x, y, c):
        x, y = int(x), int(y)
        if 0 <= x < s.w and 0 <= y < s.h and c is not None:
            s.px[(x, y)] = hexrgb(c) if isinstance(c, int) else c
    def ret(s, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w): s.ponto(xx, yy, c)
    def esfera(s, cx, cy, rx, ry, rampa, brilho=0.0, pont=True, so_onde=None):
        for y in range(math.floor(cy - ry), math.ceil(cy + ry) + 1):
            for x in range(math.floor(cx - rx), math.ceil(cx + rx) + 1):
                nx = (x + 0.5 - cx) / rx; ny = (y + 0.5 - cy) / ry
                d2 = nx * nx + ny * ny
                if d2 > 1: continue
                nz = math.sqrt(1 - d2)
                luz = -0.55 * nx - 0.62 * ny + 0.56 * nz
                v = min(max(luz * 0.62 + 0.38 + brilho, 0), 0.9999) * (len(rampa) - 1)
                i = int(v); f = v - i
                prox = f > bayer(x, y) if pont else f > 0.5
                c = rampa[min(i + 1 if prox else i, len(rampa) - 1)]
                if so_onde and not so_onde(x, y): continue
                s.ponto(x, y, c)
    def desenho(s, x0, y0, linhas, pal):
        for j, linha in enumerate(linhas):
            for i, ch in enumerate(linha):
                if ch == '.' or ch == ' ': continue
                if ch == '_':
                    s.px.pop((x0 + i, y0 + j), None); continue
                s.ponto(x0 + i, y0 + j, pal[ch])
    def contorno(s, escuro=(0x1A, 0x14, 0x20), luz=0.62, sombra=0.8):
        orig = dict(s.px)
        for y in range(s.h):
            for x in range(s.w):
                if (x, y) in orig: continue
                melhor = None; menor = 10 ** 9; algum = False; todos_luz = True
                for dx, dy, l in ((1, 0, 1), (0, 1, 1), (-1, 0, 0), (0, -1, 0)):
                    q = (x + dx, y + dy)
                    if q in orig:
                        algum = True
                        if l == 0: todos_luz = False
                        c = orig[q]; sm = sum(c)
                        if sm < menor: menor = sm; melhor = c
                if algum:
                    t = luz if todos_luz else sombra
                    s.px[(x, y)] = tuple(int(melhor[i] + (escuro[i] - melhor[i]) * t + 0.5) for i in range(3))
    def imagem(s, k=8, fundo=(0x4C, 0x9E, 0x44)):
        im = Image.new('RGB', (s.w * k, s.h * k), fundo)
        for (x, y), c in s.px.items():
            for i in range(k):
                for j in range(k): im.putpixel((x * k + i, y * k + j), c)
        return im


def lado_a_lado(telas, k=8, fundo=(0x4C, 0x9E, 0x44), vao=4):
    ims = [t.imagem(k, fundo) for t in telas]
    W = sum(i.width for i in ims) + vao * k * (len(ims) + 1)
    H = max(i.height for i in ims) + 2 * vao * k
    out = Image.new('RGB', (W, H), fundo)
    x = vao * k
    for i in ims:
        out.paste(i, (x, H - vao * k - i.height)); x += i.width + vao * k
    return out


def pixels(t):
    """Os pixels da tela, em 0xRRGGBB, para o exportar.py."""
    return {xy: (c[0] << 16) | (c[1] << 8) | c[2] for xy, c in t.px.items()}


# ---- Monstros --------------------------------------------------------------------------------

PELO = [0x1C120E, 0x352216, 0x523420, 0x704A2C, 0x90663C]
PAL = {'m': 0x2C1638, 'n': 0x4C2A5E, 'o': 0x74468E, 'v': 0xC070F8, 'w': 0xEAC2FF,
       't': 0xF4ECD6, 'T': 0xB49E86, 'r': 0xE8283A, 'y': 0xFFE848, 's': 0xB07A6C, 'S': 0x7A4C40,
       'k': 0x140C0A, 'h': 0x1A1420, 'a': PELO[0], 'b': PELO[1], 'c': PELO[2], 'd': PELO[3], 'e': PELO[4]}

def javali():
    t = Tela(30, 20)
    ox, oy = 1, 1
    for x in (9, 12, 20, 23):
        t.ret(ox + x, oy + 11, 2, 5, PELO[1])
        t.ponto(ox + x, oy + 11, PELO[2])
        t.ret(ox + x, oy + 16, 2, 1, PAL['h'])
    t.esfera(ox + 17, oy + 8.5, 9.2, 5.0, PELO)
    t.esfera(ox + 12, oy + 7.0, 5.6, 5.2, PELO, brilho=0.06)
    t.esfera(ox + 7.0, oy + 8.8, 4.6, 3.8, PELO, brilho=0.05)
    t.esfera(ox + 3.0, oy + 10.2, 2.9, 1.9, [PAL['S'], PAL['s'], 0xD0A090], brilho=0.08)
    t.desenho(ox + 25, oy + 4, ["..c", ".cd", "c..", ".b."], PAL)
    t.desenho(ox, oy, [
        "..........w..w..w..w....",
        ".........vn.vn.vn.vn....",
        "........mnmnnmnnmnnmn...",
        ".......mm...........m...",
    ], PAL)
    t.desenho(ox + 8, oy + 2, ["d", "dc", "cb"], PAL)
    t.desenho(ox + 5, oy + 7, ["ry"], PAL)
    t.desenho(ox + 0, oy + 9, ["k", "S"], PAL)
    t.desenho(ox + 1, oy + 7, ["t.", "t.", "tT", ".t"], PAL)
    t.desenho(ox + 16, oy + 6, ["..v.", ".vw.", "v...", ".v.v", "...v"], PAL)
    t.contorno()
    return t


PENA = [0x0C0C14, 0x1A1A28, 0x2C2C42, 0x46466A, 0x6A6A92]
PAL_CORVO = {'a': PENA[0], 'b': PENA[1], 'c': PENA[2], 'd': PENA[3], 'e': PENA[4],
       'r': 0xE8283A, 'y': 0xFFE848, 'k': 0xB0A07C, 'K': 0xE8DCBC, 'v': 0xC070F8}

def corvo():
    t = Tela(19, 13)
    t.desenho(1, 1, [
        # asas abertas para cima, corpo no meio, cabeça à direita (olhando para a direita)
        "d...............",
        "cd.............d",
        ".cdd.........ddc",
        "..ccdd.....ddcc.",
        "...bccd...dccb..",
        "....bbcdbdcbb.ee",
        ".....bbcccbb.dery",
        "......bcccccddkK",
        ".....ab.bbbbbc..",
        "....a.a..bb.....",
        "...........a....",
    ], PAL_CORVO)
    t.contorno()
    return t


PAL_ESPANTALHO = {
    'h': 0x1E1614, 'H': 0x3A2A22, 'i': 0x56402E, 'B': 0x8E2A26,
    'a': 0x6A4C30, 'b': 0x94704A, 'c': 0xBC9668, 'd': 0xDCBC8A,
    'k': 0x24140C, 'v': 0xC070F8, 'w': 0xF0D8FF,
    'p': 0x283252, 'q': 0x3C4E78, 'u': 0x5C74A0, 'P': 0xA83A2C, 'Q': 0xD8584A,
    't': 0x7A5418, 'T': 0xB8862C, 'x': 0xDDB244, 'X': 0xF6DC7C,
    'm': 0x3C2416, 'M': 0x664026, 'n': 0x925E36, 'o': 0xB49E86,
}

def espantalho():
    t = Tela(26, 33)
    t.desenho(1, 1, [
        "............hh..........",
        "...........hHh..........",
        "..........hHHi..........",
        ".........hHHHHh.........",
        "........hHBBBBHh........",
        ".....hhhHHHHHHHHhhh.....",
        "......hhhhhhhhhhhh......",
        "........acddddca........",
        ".......bccddddccb.......",
        ".......bvwcddcwvb.......",
        ".......bcvccccvcb.......",
        ".......bkccccckb........",
        "........kdkdkdk.........",
        "........abcbcba.........",
        "..........oooo..........",
        "XTx..ppqqqqqqqqpp...xTX.",
        "TxXTppqquuuuuuqqqppTXxT.",
        ".TxTpqquuuPQuuuqqppTxT..",
        "......pqquuPPuuuqqp.....",
        "......pqquuuuuuqqpp.....",
        "......ppqquuuuqqqpp.....",
        "......ppqqqqqqqqqpp.....",
        "......xTtxTtxTtxTtx.....",
        ".......T.x.TmnT.x.T.....",
        "...........mn...........",
        "...........mn...........",
        "...........mn...........",
        "...........mn...........",
        "..........mMnn..........",
    ], PAL_ESPANTALHO)
    t.contorno()
    return t


# ---- Armas na mão ----------------------------------------------------------------------------
# Em pé, com a ponta para cima, sem contorno. 'M' marca o pixel do cabo que fica na mão (ele é
# pintado com a cor de madeira de baixo dele, ou de metal no caso das lâminas curtas).

ARMA = {
    'w': 0xE4ECF8, 's': 0xA6B4CC, 'S': 0x6E7C98,
    'g': 0xC08E1C, 'G': 0xF0C434,
    'm': 0x664026, 'n': 0x925E36, 'N': 0xBC844C, 'k': 0x3C2416,
    'o': 0xE6DABC,
    'b': 0x58A8F8, 'B': 0xD4F0FC, 'c': 0x2C64B4,
    'p': 0x74468E, 'P': 0xA274BE, 'q': 0x4C2A5E,
    'r': 0xE84848, 'R': 0x8E2228, 'v': 0xC070F8, 'e': 0xF4ECD6,
}

# Cada arma: (desenho, onde fica a mão (x, y), segunda peça na outra mão ou None).
ARMAS_NA_MAO = {
    'ESPADA': ([
        ".w.",
        ".ws",
        ".ws",
        ".ws",
        ".ws",
        ".ws",
        ".wS",
        "gGg",
        ".m.",
        ".n.",
        ".G.",
    ], (1, 9), None),
    'LANCA': ([
        ".w.",
        ".w.",
        "wws",
        "wsS",
        ".S.",
        ".r.",
        ".N.",
        ".n.",
        ".n.",
        ".n.",
        ".n.",
        ".m.",
        ".n.",
        ".n.",
        ".n.",
        ".k.",
    ], (1, 12), None),
    'MACHADO': ([
        "..Ss..",
        ".Swws.",
        ".mwwws",
        ".mwwws",
        ".mSwws",
        ".m.Ss.",
        ".n....",
        ".n....",
        ".n....",
        ".m....",
        ".n....",
        ".k....",
    ], (1, 9), None),
    'MARTELO': ([
        "SsssS",
        "swwws",
        "swGws",
        "SSSSS",
        "..n..",
        "..n..",
        "..n..",
        "..m..",
        "..n..",
        "..k..",
    ], (2, 7), ([
        # o escudo redondo, na outra mão
        ".SsS.",
        "SgGgS",
        "sGwGs",
        "SgGgS",
        ".SsS.",
    ], (2, 2))),
    'ARCO': ([
        "Nn..",
        "o.n.",
        "o..n",
        "o..n",
        "o..N",
        "o..m",
        "o..m",
        "o..N",
        "o..n",
        "o..n",
        "o.n.",
        "Nn..",
    ], (3, 6), None),
    'BESTA': ([
        "N.....N",
        "nN...Nn",
        ".nnmnn.",
        "oo.s.oo",
        "...m...",
        "...m...",
        "...n...",
        "...k...",
    ], (3, 5), None),
    'ADAGAS': ([
        ".w.",
        ".ws",
        ".wS",
        "gGg",
        ".m.",
        ".k.",
    ], (1, 4), ([
        ".w.",
        "sw.",
        "Sw.",
        "gGg",
        ".m.",
        ".k.",
    ], (1, 4))),
    'CAJADO': ([
        ".B.",
        "BbB",
        "cbc",
        ".c.",
        ".N.",
        ".n.",
        ".n.",
        ".n.",
        ".n.",
        ".n.",
        ".m.",
        ".n.",
        ".n.",
        ".k.",
    ], (1, 10), None),
    'CETRO': ([
        "G.G.G",
        "gGrGg",
        ".gRg.",
        "..G..",
        "..g..",
        "..G..",
        "..m..",
        "..g..",
    ], (2, 6), None),
    'GRIMORIO': ([
        "gqqqg",
        "qpPpq",
        "qPvPq",
        "qpvpq",
        "qpPpq",
        "gqqqg",
        "eeeee",
    ], (0, 4), None),
    'FORCADO': ([
        "s.s.s",
        "s.s.s",
        "SsSsS",
        "..n..",
        "..n..",
        "..n..",
        "..n..",
        "..n..",
        "..n..",
        "..m..",
        "..n..",
        "..n..",
        "..k..",
    ], (2, 9), None),
}


def arma_na_mao(chave):
    """{(x, y): 0xRRGGBB} da arma, a mão e a peça da outra mão (ou None), como no ARMAS_NA_MAO."""
    desenho, mao, outra = ARMAS_NA_MAO[chave]
    def px(linhas):
        return {(x, y): ARMA[ch] for y, l in enumerate(linhas) for x, ch in enumerate(l) if ch != '.'}
    return px(desenho), mao, (None if outra is None else (px(outra[0]), outra[1]))


if __name__ == '__main__':
    armas = []
    for chave in ARMAS_NA_MAO:
        p, _, outra = arma_na_mao(chave)
        w = max(x for x, _ in p) + 3; h = max(y for _, y in p) + 3
        t = Tela(w, h)
        for (x, y), c in p.items(): t.ponto(x + 1, y + 1, c)
        t.contorno()
        armas.append(t)
    lado_a_lado([javali(), corvo(), espantalho()] + armas, k=8).save(caminho_previa('luta.png'))
    print(caminho_previa('luta.png'))
