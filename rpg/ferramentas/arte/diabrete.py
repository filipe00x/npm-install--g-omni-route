"""Diabrete da arena (de frente, 27x30): magro, chifres, olhos acesos, boca com presas, asas rasgadas."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from grade import Grade
from PIL import Image

W, H = 27, 30
C = 13  # coluna do meio
COR = {
    'd': 0x1E0610, 'D': 0x4A0E1E, 'm': 0x7C1E30, 'M': 0xB4384A, 'L': 0xE0606A,  # pele
    'w': 0x1A0C22, 'W': 0x34183E, 'v': 0x54285E,                               # membrana
    'x': 0x6E5A48, 'b': 0xB0A07C, 'B': 0xE8DCBC,                               # osso
    'Y': 0xFFF6B0, 'y': 0xFFC030, 'r': 0xFF5A1E,                               # olhos
    't': 0xF4ECDC, 'z': 0x0C0206,                                              # boca
    'k': 0x0C0206,                                                             # contorno
}

def asa(g):
    # Membrana (lado esquerdo), atrás do corpo.
    g.poligono([(11.5, 13), (10, 9.5), (4.5, 4.5), (0.5, 10.5), (1, 16), (4.5, 19.5), (10, 18)], 'W')
    # Recortes em arco entre as pontas dos dedos (borda de baixo da asa).
    g.elipse(2.4, 15.4, 1.6, 2.2, '.', so_onde='W')
    g.elipse(6.6, 19.6, 2.4, 1.6, '.', so_onde='W')
    g.elipse(0.4, 12.6, 0.9, 1.6, '.', so_onde='W')
    # Rasgos e buracos.
    for x, y in [(3, 10), (4, 11), (2, 13), (7, 15), (6, 16), (8, 17)]: g.px(x, y, '.')
    # Tom mais escuro longe dos ossos, mais claro perto do braço.
    for y in range(H):
        for x in range(C):
            if g.get(x, y) == 'W' and (x + y) % 5 == 0 and x < 6: g.px(x, y, 'w')
    # Ossos: braço (ombro -> pulso) e três dedos.
    g.linha(10, 11, 5, 5, 'D')
    g.linha(9, 11, 4, 5, 'd')
    g.linha(4, 5, 1, 11, 'x')
    g.linha(5, 6, 2, 16, 'x')
    g.linha(6, 7, 5, 18, 'x')
    g.px(4, 4, 'b'); g.px(3, 3, 'B'); g.px(4, 5, 'b')   # garra do pulso

def corpo(g):
    # Chifres: saem da testa, abrem para fora e sobem, finos na ponta.
    for x, y, ch in [(10, 6, 'x'), (11, 6, 'b'), (9, 5, 'x'), (10, 5, 'b'), (8, 4, 'x'), (9, 4, 'B'),
                     (8, 3, 'b'), (7, 2, 'b'), (8, 2, 'B'), (7, 1, 'B')]:
        g.px(x, y, ch)
    # Cabeça em cunha: testa larga, queixo fino.
    for y, (x0, ch) in {6: (11, 'D'), 7: (10, 'D'), 8: (10, 'D'), 9: (10, 'D'), 10: (11, 'D'), 11: (12, 'D')}.items():
        for x in range(x0, C + 1): g.px(x, y, 'm')
        g.px(x0, y, ch)
    for x in range(11, C + 1): g.px(x, 7, 'M')     # testa iluminada
    g.px(12, 6, 'M'); g.px(13, 6, 'L')
    # Sobrancelha funda (sombra) e olhos estreitos, inclinados para o meio (cara de raiva).
    g.px(10, 8, 'd'); g.px(11, 8, 'd'); g.px(12, 8, 'd'); g.px(13, 8, 'D')
    g.px(10, 9, 'D'); g.px(11, 9, 'r'); g.px(12, 9, 'Y'); g.px(13, 9, 'd')
    # Boca rasgada, escura, cheia de dentinhos.
    g.px(11, 10, 'z'); g.px(12, 10, 't'); g.px(13, 10, 'z')
    g.px(12, 11, 'D'); g.px(13, 11, 'D')
    # Pescoço fino e ombros curvados para a frente.
    g.px(12, 12, 'D'); g.px(13, 12, 'd')
    for y, x0 in {13: 9, 14: 9, 15: 10, 16: 10, 17: 11, 18: 11, 19: 11}.items():
        for x in range(x0, C + 1): g.px(x, y, 'm')
        g.px(x0, y, 'D')
    for x in range(9, 13): g.px(x, 13, 'M')      # ombro iluminado
    # Costelas.
    for y in (15, 17):
        for x in range(11, C): g.px(x, y, 'D')
    g.px(13, 14, 'D'); g.px(13, 16, 'd'); g.px(13, 18, 'D')
    g.px(12, 19, 'D'); g.px(13, 19, 'd')
    # Braço comprido descendo até as garras.
    for x, y, ch in [(8, 14, 'D'), (8, 15, 'm'), (7, 16, 'D'), (7, 17, 'm'), (7, 18, 'D'), (6, 19, 'm'),
                     (6, 20, 'D'), (7, 20, 'd')]:
        g.px(x, y, ch)
    for x, y in [(5, 21), (5, 22), (6, 22), (7, 21), (7, 22)]: g.px(x, y, 'b')
    g.px(4, 23, 'B'); g.px(6, 23, 'B'); g.px(8, 23, 'B')
    # Pernas dobradas para trás (de bicho), finas, com garras.
    for x, y, ch in [(11, 20, 'm'), (12, 20, 'D'), (10, 21, 'm'), (11, 21, 'D'), (10, 22, 'D'), (11, 23, 'm'),
                     (11, 24, 'D'), (11, 25, 'm'), (11, 26, 'D')]:
        g.px(x, y, ch)
    for x, y in [(9, 27), (10, 27), (11, 27), (12, 27)]: g.px(x, y, 'b')
    g.px(9, 28, 'B'); g.px(12, 28, 'B')

def espelhar(g):
    for y in range(H):
        for x in range(C):
            v = g.g[y][x]
            if v != '.' and g.g[y][2 * C - x] == '.': g.g[y][2 * C - x] = v
    # Olho direito: o lado claro fica para dentro.
    g.px(15, 9, 'r'); g.px(14, 9, 'Y')

def cauda(g):
    pts = [(15, 21), (16, 22), (17, 23), (18, 24), (19, 24), (20, 24), (21, 23), (22, 22)]
    for i, (x, y) in enumerate(pts): g.px(x, y, 'D' if i % 2 else 'm')
    for x, y in [(23, 21), (22, 21), (23, 22), (24, 22), (23, 23)]: g.px(x, y, 'M')
    g.px(24, 21, 'L')

def diabrete():
    g = Grade(W, H)
    asa(g)
    corpo(g)
    espelhar(g)
    cauda(g)
    g.contornar('k')
    return g

def png(g, arq, zoom=8, fundo=(76, 158, 68)):
    img = Image.new('RGB', (g.w * zoom, g.h * zoom), fundo)
    px = img.load()
    for y in range(g.h):
        for x in range(g.w):
            ch = g.g[y][x]
            if ch == '.': continue
            c = COR[ch]
            for yy in range(zoom):
                for xx in range(zoom): px[x * zoom + xx, y * zoom + yy] = ((c >> 16) & 255, (c >> 8) & 255, c & 255)
    img.save(arq)

if __name__ == '__main__':
    png(diabrete(), caminho_previa('teste_diabrete.png'))
    print('ok')
