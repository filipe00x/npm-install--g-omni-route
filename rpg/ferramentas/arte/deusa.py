"""Retrato da Deusa (40x40): coroa de raios de sol, gema na testa, cabelo prateado,
olhos dourados, vestido branco com gola de ouro e manto azul estrelado. Sem auréola, sem asas.
No jogo, sai com o mesmo contorno escuro dos outros retratos (com_contorno)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
import math
from PIL import Image

W = H = 40
BAYER = [0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5]
def bayer(x, y): return (BAYER[(y & 3) * 4 + (x & 3)] + 0.5) / 16
def tom(rampa, v, x=0, y=0, pontilhado=False):
    v = max(0.0, min(0.9999, v)) * (len(rampa) - 1)
    i = int(v); f = v - i
    lim = bayer(x, y) if pontilhado else 0.5
    return rampa[min(len(rampa) - 1, i + (1 if f > lim else 0))]

PELE = [0x9C5E58, 0xD49A86, 0xF2CCB4, 0xFFEADC]
CABELO = [0x34305A, 0x625E90, 0x9C9AC8, 0xD4D4F0, 0xF8F8FF]
OURO = [0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C]
VESTE = [0x6C7298, 0xA4AECC, 0xD8DEF0, 0xFFFFFF]
MANTO = [0x0A0E30, 0x16205C, 0x243890, 0x3E5EBE]
CEU = [0x0C0E2C, 0x1A1C50, 0x2E2C72, 0x4C3888, 0x7A4A90]
GEMA = [0x0E3A5A, 0x1E7AAE, 0x48BEE8, 0xC8F4FF]
OLHO, OLHO2, LABIO, LABIO2, CONTORNO = 0xF0B020, 0xA86A10, 0xC04E62, 0xE4808C, 0x1C1232

img = [[0] * W for _ in range(H)]
def px(x, y, c):
    if 0 <= x < W and 0 <= y < H: img[y][x] = c

# 1. Céu estrelado.
for y in range(H):
    for x in range(W): px(x, y, tom(CEU, 0.06 + y / H * 0.9, x, y, pontilhado=True))
for x, y, c in [(3, 5, 0xFFFFFF), (35, 4, 0xFFF4C0), (6, 17, 0xB8B8E8), (37, 15, 0xFFFFFF), (2, 27, 0xB8B8E8),
                (37, 27, 0xFFF4C0), (32, 10, 0xB8B8E8), (8, 9, 0xB8B8E8)]:
    px(x, y, c)
for x, y in [(35, 4), (3, 5)]:
    for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]: px(x + dx, y + dy, 0x7C7CC4)
FUNDO = [linha[:] for linha in img]      # o céu, guardado para achar o contorno da figura

# 2. Coroa de raios: um leque de pontas douradas, longas e curtas, saindo de trás da cabeça.
cx, cy = 20.0, 13.0
for k in range(11):
    ang = math.radians(-90 + (k - 5) * 16)
    comp = 17 if k % 2 == 0 else 13
    for t10 in range(80, comp * 10):
        t = t10 / 10
        larg = 1.7 * (1 - (t - 8) / (comp - 8)) + 0.2
        for o10 in range(-20, 21, 2):
            o = o10 / 10
            if abs(o) > larg: continue
            x = cx + math.cos(ang) * t - math.sin(ang) * o
            y = cy + math.sin(ang) * t + math.cos(ang) * o
            px(int(x), int(y), OURO[3] if o < -0.3 else (OURO[2] if o < 0.5 else OURO[1]))

# 3. Cabelo de trás, longo, com mechas.
def cabelo_v(x, y, dx):
    fio = math.sin(abs(dx) * 1.5 + y * 0.12)
    return 0.45 + 0.2 * fio - (0.15 if dx > 0 else -0.05)
for y in range(7, H):
    meia = 7.5 + (y - 7) * 0.5 if y < 15 else 11.5 + (y - 15) * 0.1
    for x in range(W):
        dx = x + 0.5 - 20
        if abs(dx) <= meia: px(x, y, tom(CABELO, cabelo_v(x, y, dx) - 0.1))

# 4. Manto azul estrelado nos ombros.
for y in range(29, H):
    for x in range(W):
        dx = abs(x + 0.5 - 20)
        if dx <= min(19.5, 8 + (y - 29) * 2.4):
            px(x, y, tom(MANTO, 0.62 - (y - 29) / 16 - (dx / 20) * 0.25 + (0.1 if x < 20 else 0)))
for x, y in [(5, 36), (10, 38), (32, 35), (35, 38), (3, 39), (28, 39), (8, 33), (31, 32), (14, 39)]:
    px(x, y, 0xF4ECC0)

# 5. Pescoço e vestido branco.
for y in range(23, H):
    for x in range(W):
        dx = x + 0.5 - 20
        if y < 30 and abs(dx) <= 3.0:
            px(x, y, PELE[1] if (y < 26 or dx > 1) else PELE[2])
        elif y >= 30 and abs(dx) <= 9.2 - (y - 30) * 0.3:
            px(x, y, VESTE[3] if dx < -3 else (VESTE[2] if dx < 4 else VESTE[1]))
for y in range(31, 38):     # pregas do vestido
    px(17, y, VESTE[1]); px(23, y, VESTE[0])
for y in range(30, 34):     # decote
    for x in range(W):
        if abs(x + 0.5 - 20) <= 2.6 - (y - 30) * 0.8: px(x, y, PELE[2])
# Gola de ouro em arco, com três gemas.
for x in range(W):
    dx = x + 0.5 - 20
    if abs(dx) <= 9.6:
        yb = 29 + int(round(dx * dx / 42))
        px(x, yb - 1, OURO[3] if dx < 1 else OURO[2])
        px(x, yb, OURO[2] if dx < 1 else OURO[1])
        px(x, yb + 1, OURO[1] if dx < 1 else OURO[0])
for x, y in ((14, 30), (20, 29), (26, 30)):
    px(x, y, GEMA[2]); px(x, y + 1, GEMA[1])
px(20, 31, OURO[1]); px(20, 32, GEMA[2]); px(20, 33, GEMA[0])   # pingente
# Barra de ouro do manto.
for y in range(30, H):
    for s in (-1, 1):
        x = int(round(20 + s * (9.7 - (y - 30) * 0.3)))
        px(x, y, OURO[2] if s < 0 else OURO[1])

# 6. Rosto: sombreado em faixas, sem pontilhado.
fcx, fcy, rx, ry = 20.0, 18.5, 6.4, 8.0
def no_rosto(x, y):
    nx = (x + 0.5 - fcx) / rx; ny = (y + 0.5 - fcy) / ry
    if ny > 0.15: nx *= 1 + (ny - 0.15) * 0.6
    return nx, ny, nx * nx + ny * ny <= 1
for y in range(H):
    for x in range(W):
        nx, ny, dentro = no_rosto(x, y)
        if dentro:
            luz = -0.55 * nx - 0.35 * ny + 0.55
            px(x, y, PELE[3] if luz > 0.95 else PELE[2] if luz > 0.35 else PELE[1])

# 7. Cabelo da frente: franja repartida e cortinas dos lados.
for y in range(7, 33):
    for x in range(W):
        dx = x + 0.5 - 20
        franja = y < 15 and abs(dx) <= 7.6 - max(0, 10 - y) * 1.0 and not (y >= 12 and abs(dx) < 4.0 - (y - 12) * 1.6) \
            and not (y >= 13 and abs(dx) < 5.6)
        lado = 13 <= y and 5.4 + (y - 13) * 0.04 <= abs(dx) <= 8.2 + (y - 13) * 0.2 and not (y > 27 and abs(dx) < 7.8)
        if franja or lado:
            fio = math.sin(abs(dx) * 1.6 + y * 0.3)
            v = 0.66 + 0.2 * fio - (0.22 if dx > 0 else 0) - max(0, y - 20) * 0.012
            px(x, y, tom(CABELO, v))
for y in range(8, 12): px(20, y, CABELO[1])
# Sombra que a franja faz na testa.
for x in range(14, 27):
    if img[13][x] in PELE and img[12][x] in CABELO: px(x, 13, PELE[1])

# 8. Diadema: faixa na testa e a gema no meio.
for x in range(13, 28):
    dx = x + 0.5 - 20
    yb = 11 + int(round(abs(dx) * 0.2))
    px(x, yb, OURO[3] if dx < 0 else OURO[2]); px(x, yb + 1, OURO[1] if dx < 0 else OURO[0])
for (x, y, c) in [(19, 10, GEMA[3]), (20, 10, GEMA[2]), (19, 11, GEMA[2]), (20, 11, GEMA[1]), (19, 12, GEMA[1]),
                  (20, 12, GEMA[0]), (18, 11, OURO[3]), (21, 11, OURO[1]), (19, 9, OURO[2]), (20, 9, OURO[1]),
                  (19, 13, OURO[1]), (20, 13, OURO[0])]:
    px(x, y, c)

# 9. Olhos dourados (3x2), sobrancelhas finas, nariz e boca.
for lado in (-1, 1):
    x0 = 16 if lado < 0 else 22
    fora = x0 if lado < 0 else x0 + 2
    dentro = x0 + 2 if lado < 0 else x0
    for i in range(3): px(x0 + i, 17, CONTORNO)                     # cílios de cima
    px(fora + (-1 if lado < 0 else 1), 16, CONTORNO)                # pontinha do cílio
    px(fora, 18, 0xFFFFFF); px(x0 + 1, 18, OLHO); px(dentro, 18, OLHO2)
    px(fora, 19, PELE[2]); px(x0 + 1, 19, OLHO2); px(dentro, 19, CONTORNO)
    px(x0 + 1, 18, 0xFFF4C8) if False else None
    for i in range(3): px(x0 + i, 15 - (1 if i == 1 else 0), CABELO[1])   # sobrancelha
px(21, 21, PELE[1]); px(21, 22, PELE[1])
px(19, 24, LABIO); px(20, 24, LABIO); px(21, 24, LABIO); px(20, 25, LABIO2)
px(16, 22, 0xF4B0A4); px(24, 22, 0xF4B0A4)

# 10. Brincos de ouro em gota.
for x in (13, 27):
    px(x, 22, OURO[2]); px(x, 23, OURO[1]); px(x, 24, GEMA[2]); px(x, 25, GEMA[0])

def com_contorno(cor=0x140E1C):
    """O retrato com o contorno escuro por fora da figura, como os outros retratos (retratos.py)."""
    figura = {(x, y) for y in range(H) for x in range(W) if img[y][x] != FUNDO[y][x]}
    out = [linha[:] for linha in img]
    for y in range(H):
        for x in range(W):
            if (x, y) not in figura and any((x + dx, y + dy) in figura for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out[y][x] = cor
    return out


def salvar(arq, zoom=8):
    out = Image.new('RGB', (W * zoom, H * zoom))
    p = out.load()
    for y in range(H):
        for x in range(W):
            c = img[y][x]
            for yy in range(zoom):
                for xx in range(zoom): p[x * zoom + xx, y * zoom + yy] = ((c >> 16) & 255, (c >> 8) & 255, c & 255)
    out.save(arq)

if __name__ == '__main__':
    salvar(caminho_previa('teste_deusa.png'))
    print('ok')
