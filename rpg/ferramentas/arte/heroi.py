"""Herói grande (44x48, virado para a esquerda), em camadas, para as telas de criação e de equipamento."""
import os, sys, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from nucleo import *

W, H = 44, 48

# ---- Materiais do corpo e das roupas iniciais (portados do desenho anterior) ----------------
mat('cabelo', 'cabelo', 2, contato={'sobrancelha', 'olho', 'branco', 'boca', 'orelha'})
mat('pele', 'pele', 2, contato=set())
mat('mao', 'pele', 2, contato=set())
# Roupas iniciais: um material por letra antiga, com as mesmas linhas de contato.
ANTIGOS = {
    'C': ('creme', 2, None, 'f'), 'K': ('creme', 3, None, 'F'), 'V': ('couro', 2, None, 'LCK'),
    'v': ('couro', 1, None, ''), 'N': ('couro', 3, None, 'CVL'), 'S': ('vermelho', 2, None, 'CVFTRJ'),
    'L': ('couro', 0, None, ''), 'Q': ('ouro', 3, None, ''), 'P': ('calca', 2, None, 'O'),
    'p': ('calca', 1, None, 'o'), 'O': ('bota', 2, None, ''), 'o': ('bota', 1, None, ''),
    'T': ('azul', 2, None, 'yF'), 't': ('azul', 3, None, ''), 'A': ('palha', 2, 'tranca', 'HF'),
    'a': ('palha', 0, 'fixo', ''), 'Z': ('vermelho', 2, None, ''), 'y': ('palha', 1, 'tranca', ''),
    'g': ('verde', 2, 'pregas', 'RPp'), 'J': ('verde', 3, None, ''), 'R': ('ferrugem', 2, None, 'LJF'),
    'r': ('ferrugem', 3, None, ''), 'b': ('couro', 2, None, ''),
}
def nome_antigo(c): return 'v1_' + c
for c, (rampa, base, tex, linhas) in ANTIGOS.items():
    cont = {nome_antigo(x) for x in linhas}
    if 'F' in linhas: cont |= {'pele'}
    if 'f' in linhas: cont |= {'mao'}
    if 'H' in linhas: cont |= {'cabelo'}
    if tex == 'fixo':
        MATERIAIS[nome_antigo(c)] = Material(rampa, base, None, set(), luz=False)
    else:
        MATERIAIS[nome_antigo(c)] = Material(rampa, base, tex, cont)

antigas = {k: {int(y): {int(x): c for x, c in l.items()} for y, l in v.items()}
           for k, v in json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'antigas.json'))).items()}

def camada_antiga(nome, mapa):
    c = Camada(W, H)
    for y, linha in antigas[nome].items():
        for x, ch in linha.items():
            c.px(x, y, mapa(ch))
    return c

def corpo_partes():
    """Rosto (pele, olhos, boca), cabelo e mão, separados."""
    rosto, cabelo = Camada(W, H), Camada(W, H)
    for y, linha in antigas['corpo'].items():
        for x, ch in linha.items():
            if ch == 'H': cabelo.px(x, y, 'cabelo')
            elif ch == 'B': rosto.px(x, y, ('cabelo', 1))
            elif ch == 'E': rosto.px(x, y, ('olho', 0))
            elif ch == 'W': rosto.px(x, y, ('branco', 0))
            elif ch == '1': rosto.px(x, y, ('pele', 0))
            elif ch == '2': rosto.px(x, y, ('pele', 1))
            else: rosto.px(x, y, 'pele')
    mao = camada_antiga('mao', lambda ch: 'mao')
    return rosto, cabelo, mao

# Retoques do rosto e mechas do cabelo, do desenho anterior (coordenadas antigas + (3, 4)).
ROSTO = {
    9: {13: 'j', 14: 'h', 15: 't', 16: 'i', 17: 'h', 18: 's', 19: 's', 20: 'h'},
    10: {14: 't', 15: 's', 16: 'h', 17: 'h', 18: 's', 19: 's', 20: 'h', 21: 's', 22: 'r'},
    11: {14: 't', 15: 's', 16: 'e', 17: 'w', 18: 's', 19: 'r', 20: 'h', 21: 't', 22: 'r'},
    12: {14: 's', 15: 's', 16: 'e', 17: 's', 18: 's', 19: 's', 20: 'r', 21: 's', 22: 'r'},
    13: {13: 't', 14: 's', 15: 's', 16: 's', 17: 's', 18: 's', 19: 's', 20: 's', 21: 'r'},
    14: {14: 'r', 15: 's', 16: 's', 17: 's', 18: 's', 19: 's', 20: 'r', 21: 'r'},
    15: {14: 'q', 15: 'q', 16: 's', 17: 's', 18: 's', 19: 'r', 20: 'r'},
    16: {15: 'r', 16: 's', 17: 's', 18: 'r', 19: 'r'},
}
TOM = {'q': ('pele', 0), 'r': ('pele', 1), 's': ('pele', 2), 't': ('pele', 3),
       'g': ('cabelo', 0), 'h': ('cabelo', 1), 'i': ('cabelo', 2), 'j': ('cabelo', 3),
       'e': ('olho', 0), 'w': ('branco', 0)}
CLARAS = [(17, 3), (18, 3), (16, 4), (17, 4), (15, 5), (16, 5), (15, 6), (21, 2), (22, 3), (19, 5), (20, 4), (26, 3), (27, 2)]
ESCURAS = [(24, 5), (25, 6), (26, 7), (27, 8), (22, 6), (23, 7), (24, 8), (25, 9), (19, 7), (20, 8), (28, 9), (28, 10), (27, 11)]

def retocar(sombra, mechas=True):
    """Tons do rosto e das mechas da franja. Só pinta onde o tom é da mesma rampa (pele sobre pele,
    cabelo sobre cabelo; olhos sobre pele): elmos, franjas e penteados por cima ficam como estão.
    mechas=False deixa de fora o brilho e as sombras do cabelo espetado (os outros penteados têm os seus)."""
    for y, linha in ROSTO.items():
        for x, ch in linha.items():
            X, Y = x + 3, y + 4
            v = sombra.g[Y][X]
            if v is None: continue
            alvo = TOM[ch]
            pode = v[0] == alvo[0] or (alvo[0] in ('olho', 'branco') and v[0] in ('pele', 'olho', 'branco'))
            if alvo[0] == 'cabelo' and not mechas: pode = False
            if pode: sombra.g[Y][X] = alvo
    if not mechas: return
    for x, y in CLARAS:
        X, Y = x + 3, y + 4
        v = sombra.g[Y][X]
        if v and v[0] == 'cabelo' and v[1] >= 2: sombra.g[Y][X] = ('cabelo', 3)
    for x, y in ESCURAS:
        X, Y = x + 3, y + 4
        v = sombra.g[Y][X]
        if v and v[0] == 'cabelo' and v[1] >= 2: sombra.g[Y][X] = ('cabelo', 1)

def roupa_inicial(nome):
    # As roupas iniciais incluem os antebraços de fora (pele).
    return camada_antiga(nome, lambda ch: 'pele' if ch == 'F' else 'mao' if ch == 'f' else nome_antigo(ch))

if __name__ == '__main__':
    rosto, cabelo, mao = corpo_partes()
    previas = []
    for r in ('lenhador', 'lavrador', 'andarilho'):
        roupa = roupa_inicial(r)
        m = empilhar([rosto, cabelo, roupa, mao], W, H)
        s = sombrear(m); retocar(s)
        c = contornar(s)
        previas.append(imagem(c, 6, (52, 120, 64, 255)))
    folha = Image.new('RGBA', (len(previas) * (W * 6 + 12), H * 6), (52, 120, 64, 255))
    for i, im in enumerate(previas): folha.paste(im, (i * (W * 6 + 12), 0))
    folha.save(caminho_previa('teste_roupas.png'))
    print('ok')

# ============================================================================================
# Conjunto de placas: Guardião
# ============================================================================================
mat('g_peito', 'aco', 3); mat('g_ombro', 'aco', 3); mat('g_lam', 'aco', 3); mat('g_lam2', 'aco', 3)
mat('g_tras', 'aco', 2); mat('g_tras2', 'aco', 2); mat('g_ouro', 'ouro', 2); mat('g_tab', 'tabardo', 2)
mat('g_cinto', 'couro', 1, 'tranca'); mat('g_pluma', 'vermelho', 2, 'pregas'); mat('g_capa', 'vermelho', 2, 'pregas')
mat('g_forro', 'vermelho', 1); mat('g_dorso', 'aco', 1); mat('g_cabo', 'couro', 1, 'tranca')
mat('g_lamina', 'aco', 3, contato=set())

LG = {'A': 'g_peito', 'a': 'g_ombro', 'b': 'g_lam', 'B': 'g_lam2', 'c': 'g_tras', 'C': 'g_tras2',
      'O': 'g_ouro', 'D': 'g_tab', 'L': 'g_cinto', 'Y': 'g_pluma', 'K': 'g_capa', 'F': 'g_forro',
      'd': 'g_dorso', 'z': 'g_cabo',
      '^': ('aco', 4), '#': ('aco', 0), '*': ('ouro', 4), 'o': ('ouro', 1), 'G': ('gema', 2), 'g': ('gema', 4),
      'h': ('gema', 1), 's': ('aco', 3), 'f': ('aco', 1), 'm': ('aco', 2)}

def peca(tabela, legenda=LG):
    c = Camada(W, H); c.segmentos(legenda, tabela); return c

PEITO_GUARDIAO = {
    21: (24, "aaaa"),
    22: [(19, "OOOb"), (23, "aaaaaaa")],
    23: [(18, "AOOb"), (22, "aaaaaaaaa")],
    24: [(17, "AA^AA"), (22, "a*aaaaa*a")],
    25: [(17, "A^AAA"), (22, "OOOOOOOOO")],
    26: [(17, "^AAAAA"), (23, "BBBBBBBB")],
    27: [(17, "AAAAAA"), (23, "OOOOOOOO")],
    28: [(14, "OO"), (16, "b^^^^^b"), (23, "aaaa"), (27, "AAA")],
    29: [(14, "OO"), (16, "bbbbbbb"), (23, "a^aa"), (27, "AAA")],
    30: [(14, "OO"), (16, "bbbbbbb"), (23, "aaa#"), (27, "AAA")],
    31: (17, "AOOOOOOOOOOOO"),
    32: (18, "O*OLLLLLLLLL"),
    33: (18, "OOOLLLLLLLLL"),
    34: [(15, "bbb"), (25, "BBBBBB"), (18, "DDDDDDD")],
    35: [(14, "bbbb"), (25, "OOOOOO"), (18, "DDDODDD")],
    36: [(14, "OOOO"), (25, "cccccc"), (18, "DDOOODD")],
    37: [(15, "AA"), (25, "cccccc"), (18, "DOO*OOD")],
    38: [(15, "AA"), (25, "cccccc"), (18, "DDOOODD")],
    39: [(15, "A^"), (26, "cccccc"), (18, "DDDODDD")],
    40: [(15, "a*a"), (27, "ca*cc"), (18, "DDDDDDD")],
    41: [(15, "aaa"), (27, "ccccc"), (18, "DDDDDD")],
    42: [(15, "bbbbbbb"), (26, "ccccccc"), (18, "DDDDD")],
    43: [(15, "bbbbbb"), (27, "cccccc"), (19, "OOO")],
    44: [(14, "bbbbbbb"), (26, "ccccccc")],
    45: [(13, "bbbbbbbb"), (25, "cccccccc")],
    46: [(12, "bbbbbbbbb"), (24, "ccccccccc")],
    47: [(12, "bbbbbbbbb"), (24, "ccccccccc")],
}
LUVA_GUARDIAO = {28: (11, "b^^b"), 29: (11, "aaab"), 30: (11, "#aab"), 31: (11, "aabb")}
PES_GUARDIAO = {
    42: [(15, "OOOOOO"), (26, "OOOOOOO")],
    43: [(15, "b^bbbb"), (27, "cccccc")],
    44: [(14, "bbbbbbb"), (26, "ccccccc")],
    45: [(13, "BB*BBBBB"), (25, "CCoCCCCC")],
    46: [(12, "B^BBBBBBB"), (24, "CCCCCCCCC")],
    47: [(12, "#########"), (24, "#########")],
}
ELMO_GUARDIAO = {
    1: (22, "YYYYYY"),
    2: (20, "YYYYYYYYYYY"),
    3: (19, "YYYYYYYYYYYYYY"),
    4: (19, "YYYYYYYYYYYYYYYY"),
    5: [(20, "OOOOOOOOOOO"), (31, "YYYYYY")],
    6: [(21, "aaaaaaaaa"), (32, "YYYYYY")],
    7: [(20, "a^^aaaaaaa"), (33, "YYYYY")],
    8: [(19, "a^aaaaaaaaaa"), (34, "YYYY")],
    9: [(18, "a^aaaaaaaaaaaa"), (35, "YYY")],
    10: [(17, "a^aaaaaaaaaaaaaa"), (36, "YY")],
    11: (17, "aaaaaaaaaaaaaaaa"),
    12: (16, "aaaaaaaa*aa*aa*aa"),
    13: (16, "OOOOOOOObbbbbbbbbb"),
    14: (23, "Oaaabbbbbbb"),
    15: (23, "Oa^abbbbbbb"),
    16: (23, "Oaaabbbbbbb"),
    17: (23, "Oaaacccccc"),
    18: (23, "Oaaaccccccc"),
    19: (23, "OOOacccccccc"),
    20: (27, "OOOOOOOO"),
}
CAPA_GUARDIAO = {y: (x0, s) for y, x0, s in [
    (21, 26, "KKKK"), (22, 27, "KKKKKK"), (23, 28, "KKKKKKK"), (24, 29, "KKKKKKK"), (25, 29, "KKKKKKKK"),
    (26, 30, "KKKKKKFF"), (27, 30, "KKKKKKKFF"), (28, 30, "KKKKKKKKFF"), (29, 30, "KKKKKKKKKFF"),
    (30, 31, "KKKKKKKKKF"), (31, 31, "KKKKKKKKKF"), (32, 31, "KKKKKKKKKF"), (33, 31, "KKKKKKKKKKF"),
    (34, 31, "KKKKKKKKKKF"), (35, 31, "KKKKKKKKKKF"), (36, 30, "KKKKKKKKKKKF"), (37, 30, "KKKKKKKKKKKF"),
    (38, 30, "KKKKKKKKKKKF"), (39, 30, "KKKKKKKKKKKF"), (40, 29, "KKKKKKKKKKKKF"), (41, 29, "KKKKKKKKKKKKF"),
    (42, 29, "KKKKKKKKKKKKF"), (43, 28, "KKKKKKKKKKKKKF"), (44, 28, "KKKKKKKKKKKKKF"), (45, 27, "KKKKKKKKKKKKKKF"),
    (46, 27, "OOOOOOOOOOOOOOO")]}
ESPADA_LONGA = {
    1: (12, "ss"),
    **{y: (11, "^sfm") for y in range(2, 21)},
    21: (11, "^ssm"), 22: (11, "^ssm"),
    23: [(6, "O"), (11, "^ssm"), (19, "O")],
    24: (6, "OOOOOGGOOOOOOO"),
    25: (7, "oooogggooooo"),
    26: (12, "zz"), 27: (12, "zz"), 28: (12, "zz"), 29: (12, "zz"), 30: (12, "zz"), 31: (12, "zz"),
    32: (11, "OOOO"), 33: (11, "OGgO"), 34: (12, "OO"),
}


def folha(figuras, arquivo, zoom=5, fundo=(52, 120, 64, 255)):
    ims = [imagem(f, zoom, fundo) for f in figuras]
    out = Image.new('RGBA', (len(ims) * (W * zoom + 10), H * zoom), fundo)
    for i, im in enumerate(ims): out.paste(im, (i * (W * zoom + 10), 0))
    out.save(arquivo)
