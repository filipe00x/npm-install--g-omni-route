"""Herói no mapa (16x20, de frente), em camadas como o da batalha."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from grade import Grade, previa, hexrgb
import heroi_exportar as hx
from PIL import Image

W, H = 16, 20

def mascara(linhas):
    g = Grade(W, H)
    for y, l in enumerate(linhas):
        for x, c in enumerate(l):
            if c not in '. ': g.g[y][x] = c
    return g

CORPO = [
    ".....H.HH.H.....",
    "....HHHHHHHH....",
    "...HHHHHHHHHH...",
    "..HHHHHHHHHHHH..",
    "..HHHHHHHHHHHH..",
    "..HHFHHFFHHFHH..",
    "..HHFFFFFFFFHH..",
    "..HHFEFFFFEFHH..",
    "..HHFEFFFFEFHH..",
    "...HFFFFFFFFH...",
    "....FFF11FFF....",
    ".....FFFFFF.....",
]

ROUPAS = {
    'lenhador': [
        "", "", "", "", "", "", "", "", "", "", "",
        "....SSSSSSSSSSS.",
        "..CCVSSCCVVVCCS.",
        "..CCVVSCCVVVCC..",
        "..FFVVVCCVVVFF..",
        "..ffLLLQQLLLff..",
        "....PPPPPPPP....",
        "....PPP..PPP....",
        "....OOO..OOO....",
        "...OOOO..OOOO...",
    ],
    'lavrador': [
        "....AAAAAAAA....",
        "...AAAAAAAAAA...",
        "...ZZZZZZZZZZ...",
        "AAAAAAAAAAAAAAAA",
        ".aaaaaaaaaaaaaa.",
        "", "", "", "", "", "",
        "....TTTTTTTT....",
        "..TTTTttttTTTT..",
        "..TTTTTTTTTTTT..",
        "..FTTTTTTTTTTF..",
        "..fyyyyyyyyyyf..",
        "....PPPPPPPP....",
        "....PPP..PPP....",
        "....OOO..OOO....",
        "...OOOO..OOOO...",
    ],
    'andarilho': [
        "", "", "", "", "", "", "", "", "", "",
        "...JJ......JJ...",
        "..gJJJJJJJJJJg..",
        ".gRRRJJJJJJRRRg.",
        ".gRRRLRRRRRRRRg.",
        ".gFRRRLRRRRRRFg.",
        ".gfLLLQLLLLLLfg.",
        ".ggPPPPPPPPbbgg.",
        "..gPPP..PPPbbg..",
        "...OOO..OOO.....",
        "..OOOO..OOOO....",
    ],
    'couro': [
        "", "", "", "", "", "", "", "", "", "", "",
        "....CCCCCCCC....",
        ".VVVNNNNNNNNVVV.",
        ".VVVLLLLLLLLVVV.",
        "..vvNNNNNNNNvv..",
        "..ffLLLQQLLLff..",
        "....UUUUUUUU....",
        "....UUU..UUU....",
        "....OOO..OOO....",
        "...OOOO..OOOO...",
    ],
    'malha': [
        "", "", "", "", "", "", "", "", "", "", "",
        "....MMMMMMMM....",
        "..MMMDDDDDDMMM..",
        "..MMMDDQQDDMMM..",
        "..MMMDDDDDDMMM..",
        "..ffLLLQQLLLff..",
        "....MMDDDDMM....",
        "....MMM..MMM....",
        "....OOO..OOO....",
        "...OOOO..OOOO...",
    ],
}

ARMAS = {   # nas costas: aparecem por cima do ombro direito (lado esquerdo da imagem)
    'forcado': ["", "Y.Y.Y", "Y.Y.Y", "YYYYY", "..X", "..X.", "...X", "...X", "....X", "....X", "", "", ""],
    'espada': ["", "", "..Q", ".QQQ", "..z", "..z", "...Y", "...Y", "....Y", "....Y"],
    'machado': ["", "", "YYY", "YYYX", "YYY.X", "....X", ".....X", ".....X", "......X"],
}

def arma(nome):
    g = Grade(W, H)
    for y, l in enumerate(ARMAS[nome]):
        for x, c in enumerate(l):
            if c != '.': g.g[y][x] = c
    return g

def sombrear(g):
    # Reaproveita o sombreador da batalha, que trabalha numa grade de 40x44.
    big = Grade(hx.W, hx.H)
    for y in range(H):
        for x in range(W): big.g[y][x] = g.g[y][x]
    s = hx.sombrear(big)
    out = Grade(W, H)
    for y in range(H):
        for x in range(W): out.g[y][x] = s.g[y][x]
    return out

def empilhar(*gs):
    out = Grade(W, H)
    for g in gs:
        for y in range(H):
            for x in range(W):
                if g.g[y][x] != '.': out.g[y][x] = g.g[y][x]
    return out

def extrair(s, m):
    out = Grade(W, H)
    for y in range(H):
        for x in range(W):
            if m.g[y][x] != '.': out.g[y][x] = s.g[y][x]
    return out

def camadas():
    c = mascara(CORPO)
    res = {'corpo': extrair(sombrear(empilhar(c, mascara(ROUPAS['lenhador']))), c)}
    for nome, linhas in ROUPAS.items():
        r = mascara(linhas)
        res['roupa_' + nome] = extrair(sombrear(empilhar(c, r)), r)
    for nome in ARMAS:
        a = arma(nome)
        res['arma_' + nome] = extrair(sombrear(a), a)
    # Olhos com brilho e bochechas.
    for y, x, ch in [(7, 5, 'e'), (8, 5, 'e'), (7, 10, 'e'), (8, 10, 'e'), (9, 4, 'r'), (9, 11, 'r'), (6, 4, 't'), (6, 5, 't'),
                     (1, 5, 'j'), (2, 4, 'j'), (2, 5, 'j'), (3, 3, 'j'), (1, 6, 'j'), (3, 8, 'h'), (4, 9, 'h'), (2, 10, 'h')]:
        if res['corpo'].g[y][x] != '.': res['corpo'].g[y][x] = ch
    return res

def compor(cam, roupa, arma_):
    g = Grade(W, H)
    for nome in ['arma_' + arma_, 'corpo', 'roupa_' + roupa]:
        for y in range(H):
            for x in range(W):
                if cam[nome].g[y][x] != '.': g.g[y][x] = cam[nome].g[y][x]
    g.contornar('k')
    return g

if __name__ == '__main__':
    cam = camadas()
    pal = {k: hexrgb(v) for k, v in hx.PALETA.items()}
    combos = [('lenhador', 'forcado'), ('lavrador', 'forcado'), ('andarilho', 'forcado'),
              ('couro', 'espada'), ('malha', 'espada'), ('couro', 'machado')]
    z = 8
    folha = Image.new('RGB', (len(combos) * (W * z + 12), H * z), (52, 120, 64))
    for i, (r, a) in enumerate(combos):
        g = compor(cam, r, a)
        previa(g, pal, caminho_previa('tmp.png'), zoom=z, fundo=(52, 120, 64))
        folha.paste(Image.open(caminho_previa('tmp.png')), (i * (W * z + 12), 0))
    folha.save(caminho_previa('variacoes_mapa.png'))
    print('ok')
