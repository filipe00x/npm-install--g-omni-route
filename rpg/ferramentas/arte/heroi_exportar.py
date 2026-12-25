import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from grade import Grade, previa, hexrgb
from heroi_partes import *
from PIL import Image

# Rampas de saída (do escuro ao claro). Cada material usa uma rampa e um deslocamento.
RAMPA = {
    'pele': 'qrst', 'cabelo': 'ghij', 'creme': 'abcd', 'couro': 'lLnN', 'vermelho': 'RSTU',
    'calca': 'ABCD', 'bota': 'mMoO', 'ouro': 'fFFF', 'madeira': 'uuvx', 'ferro': 'GHIJ',
    'azul': '5678', 'palha': '1234', 'verde': '%&*+', 'ferrugem': '<=>?', 'malha': '90@#',
    'tabardo': '()[]', 'ardosia': '{}^~', 'olho': 'eeee', 'branco': 'wwww', 'escuro': 'kkkk',
}
MATERIAL = {   # letra -> (rampa, deslocamento, textura)
    'H': ('cabelo', 0, None), 'B': ('cabelo', -1, 'fixo1'), 'F': ('pele', 0, None), 'f': ('pele', 0, None),
    'E': ('olho', 0, None), 'W': ('branco', 0, None), '1': ('pele', 0, 'fixo0'), '2': ('pele', 0, 'fixo1'),
    'C': ('creme', 0, None), 'K': ('creme', 1, None), 'V': ('couro', 0, None), 'v': ('couro', -1, None),
    'N': ('couro', 1, None), 'S': ('vermelho', 0, None), 'L': ('couro', -2, None), 'Q': ('ouro', 0, None),
    'P': ('calca', 0, None), 'p': ('calca', -1, None), 'O': ('bota', 0, None), 'o': ('bota', -1, None),
    'T': ('azul', 0, None), 't': ('azul', 1, None), 'A': ('palha', 0, 'tranca'), 'a': ('palha', 0, 'fixo0'),
    'Z': ('vermelho', 0, None), 'y': ('palha', -1, 'tranca'), 'g': ('verde', 0, 'pregas'), 'J': ('verde', 1, None),
    'R': ('ferrugem', 0, None), 'r': ('ferrugem', 1, None), 'b': ('couro', 0, None),
    'M': ('malha', 0, 'aneis'), 'm': ('malha', -1, 'aneis'), 'D': ('tabardo', 0, None),
    'U': ('ardosia', 0, None), 'u': ('ardosia', -1, None),
    'X': ('madeira', 0, None), 'Y': ('ferro', 0, None), 'z': ('couro', -1, 'tranca'),
}
# Linha escura quando o material encosta (embaixo ou à direita) em um destes.
LINHAS = {
    'H': set('BEW12'), 'C': set('f'), 'K': set('F'), 'V': set('LCK'), 'S': set('CVFTRJ'), 'P': set('O'),
    'p': set('o'), 'T': set('yF'), 'A': set('HF'), 'R': set('LJF'), 'g': set('RPp'), 'M': set('DLF'),
    'D': set('L'), 'N': set('CVL'), 'U': set('O'), 'u': set('o'),
}

PALETA = {
    'k': 0x1A1420, 'e': 0x1A1420, 'w': 0xF8F8F8,
    'q': 0x6E3E24, 'r': 0xAE6E44, 's': 0xD69A68, 't': 0xEEBE8E,
    'g': 0x2E1A10, 'h': 0x5A3418, 'i': 0x885224, 'j': 0xB07636,
    'a': 0x6E6250, 'b': 0xB4A486, 'c': 0xDCCDAE, 'd': 0xF4ECD6,
    'l': 0x3C2416, 'L': 0x664026, 'n': 0x925E36, 'N': 0xBC844C,
    'R': 0x6E1A1E, 'S': 0xA42A2A, 'T': 0xD8443A, 'U': 0xF27A5C,
    'A': 0x24180F, 'B': 0x3A2A1E, 'C': 0x54402E, 'D': 0x705A44,
    'm': 0x1C120A, 'M': 0x3A2416, 'o': 0x5E3C24, 'O': 0x845A38,
    'f': 0x9A7428, 'F': 0xE8C860,
    'u': 0x4A3018, 'v': 0x8C6034, 'x': 0xB88A52,
    'G': 0x40464E, 'H': 0x7A848E, 'I': 0xB8C2CC, 'J': 0xE8EEF2,
    '5': 0x1C2A5A, '6': 0x2E4C96, '7': 0x4A74C8, '8': 0x80A8EA,
    '1': 0x7A5A1E, '2': 0xB8903A, '3': 0xE2C060, '4': 0xF8E49A,
    '%': 0x14301E, '&': 0x24502C, '*': 0x3A7438, '+': 0x5C9C4A,
    '<': 0x4A1C10, '=': 0x7E3418, '>': 0xB05226, '?': 0xD8783A,
    '9': 0x2C3038, '0': 0x50565E, '@': 0x80868E, '#': 0xB4BAC0,
    '{': 0x1E2430, '}': 0x323A4C, '^': 0x4A5468, '~': 0x6A748A,
    '(': 0x14244A, ')': 0x24407E, '[': 0x3A62B0, ']': 0x6A90DA,
}

def empilhar(*mascaras):
    g = Grade(W, H)
    for m in mascaras:
        for y in range(H):
            for x in range(W):
                if m.g.g[y][x] != '.': g.g[y][x] = m.g.g[y][x]
    return g

def sombrear(m):
    out = Grade(W, H)
    for y in range(H):
        for x in range(W):
            c = m.g[y][x]
            if c == '.': continue
            rampa, desloc, textura = MATERIAL[c]
            r = RAMPA[rampa]
            viz = lambda a, b: m.get(a, b)
            cima, esq, baixo, dir_ = viz(x, y - 1), viz(x - 1, y), viz(x, y + 1), viz(x + 1, y)
            borda_baixo = baixo != c or dir_ != c
            borda_cima = cima != c or esq != c
            i = 2
            if borda_baixo and not borda_cima: i = 1
            elif borda_cima and not borda_baixo: i = 3
            if textura == 'aneis' and (x + y) % 2 == 0 and i >= 2: i -= 1
            if textura == 'tranca' and (x + 2 * y) % 4 == 0 and i >= 2: i -= 1
            if textura == 'pregas' and x % 3 == 0 and i >= 2: i -= 1
            if baixo in LINHAS.get(c, ()) or dir_ in LINHAS.get(c, ()): i = 0
            i += desloc
            if textura == 'fixo0': i = 0
            if textura == 'fixo1': i = 1
            out.g[y][x] = r[max(0, min(3, i))]
    return out

def retocar_rosto(out):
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
    for y, linha in ROSTO.items():
        for x, c in linha.items():
            if out.g[y][x] != '.': out.g[y][x] = c
    CLARAS = [(17, 3), (18, 3), (16, 4), (17, 4), (15, 5), (16, 5), (15, 6), (21, 2), (22, 3), (19, 5), (20, 4), (26, 3), (27, 2)]
    ESCURAS = [(24, 5), (25, 6), (26, 7), (27, 8), (22, 6), (23, 7), (24, 8), (25, 9), (19, 7), (20, 8), (28, 9), (28, 10), (27, 11)]
    for x, y in CLARAS:
        if out.g[y][x] in 'ij': out.g[y][x] = 'j'
    for x, y in ESCURAS:
        if out.g[y][x] in 'ij': out.g[y][x] = 'h'

def extrair(sombreado, mascara):
    g = Grade(W, H)
    for y in range(H):
        for x in range(W):
            if mascara.g.g[y][x] != '.': g.g[y][x] = sombreado.g[y][x]
    return g

def camadas():
    c = corpo()
    base = empilhar(c, roupa_lenhador())
    s = sombrear(base); retocar_rosto(s)
    res = {'corpo': extrair(s, c)}
    for nome, f in ROUPAS.items():
        r = f()
        s = sombrear(empilhar(c, r)); retocar_rosto(s)
        res['roupa_' + nome] = extrair(s, r)
    for nome, f in ARMAS.items():
        a = f()
        s = sombrear(empilhar(c, roupa_lenhador(), a, mao()))
        res['arma_' + nome] = extrair(s, a)
    mm = mao()
    s = sombrear(empilhar(c, roupa_lenhador(), arma_forcado(), mm))
    res['mao'] = extrair(s, mm)
    return res

def compor(cam, roupa, arma):
    g = Grade(W, H)
    for nome in ['corpo', 'roupa_' + roupa, 'arma_' + arma, 'mao']:
        for y in range(H):
            for x in range(W):
                if cam[nome].g[y][x] != '.': g.g[y][x] = cam[nome].g[y][x]
    g.contornar('k')
    return g

if __name__ == '__main__':
    cam = camadas()
    pal = {k: hexrgb(v) for k, v in PALETA.items()}
    combos = [('lenhador', 'forcado'), ('lavrador', 'forcado'), ('andarilho', 'forcado'),
              ('couro', 'espada'), ('malha', 'espada'), ('couro', 'machado')]
    z = 6
    folha = Image.new('RGB', (len(combos) * (W * z + 12), H * z), (52, 120, 64))
    for i, (r, a) in enumerate(combos):
        g = compor(cam, r, a)
        previa(g, pal, caminho_previa('tmp.png'), zoom=z, fundo=(52, 120, 64))
        folha.paste(Image.open(caminho_previa('tmp.png')), (i * (W * z + 12), 0))
    folha.save(caminho_previa('variacoes.png'))
    print('ok')
