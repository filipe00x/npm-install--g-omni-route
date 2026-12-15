"""Retratos 40x40 dos personagens da história, para as caixas de diálogo (os que o jogo usa hoje;
os novos, 64×64, estão em retratos.py).

Cada retrato tem duas camadas: o fundo (o lugar onde o personagem mais aparece) e a figura (o
personagem). Na hora de juntar, a figura ganha um contorno escuro por fora, para se destacar do fundo
mesmo na tela pequena do relógio. A luz vem sempre do alto, à esquerda, como no resto do jogo.

Rode na pasta rpg/:  python3 ferramentas/arte/retratos40.py   (gera a prévia em ferramentas/arte/previas)
"""
import os, sys, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from PIL import Image

W = H = 40
BAYER = [0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5]


def bayer(x, y): return (BAYER[(y & 3) * 4 + (x & 3)] + 0.5) / 16


def tom(rampa, v, x=0, y=0, pontilhado=False):
    """A cor da rampa no ponto v (0 a 1). Com pontilhado, mistura as duas cores vizinhas em xadrez."""
    v = max(0.0, min(0.9999, v)) * (len(rampa) - 1)
    i = int(v); f = v - i
    lim = bayer(x, y) if pontilhado else 0.5
    return rampa[min(len(rampa) - 1, i + (1 if f > lim else 0))]


def mistura(a, b, t):
    """Mistura duas cores: t=0 dá a, t=1 dá b."""
    return tuple(int(round(ca + (cb - ca) * t)) for ca, cb in zip(a, b))


def rgb(c): return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
def hexa(t): return (t[0] << 16) | (t[1] << 8) | t[2]


CONTORNO = 0x140E1C
BRANCO = 0xFFFFFF


class Quadro:
    def __init__(self):
        self.fundo = [[0] * W for _ in range(H)]
        self.fig = [[None] * W for _ in range(H)]

    def f(self, x, y, c):
        if 0 <= x < W and 0 <= y < H: self.fundo[y][x] = c

    def p(self, x, y, c):
        if 0 <= x < W and 0 <= y < H: self.fig[y][x] = c

    def tem(self, x, y):
        return 0 <= x < W and 0 <= y < H and self.fig[y][x] is not None

    def cor(self, x, y):
        return self.fig[y][x] if self.tem(x, y) else None

    def tirar(self, x, y):
        if 0 <= x < W and 0 <= y < H: self.fig[y][x] = None

    def compor(self, contorno=CONTORNO):
        """O retrato pronto: a figura por cima do fundo, com contorno por fora (menos embaixo)."""
        img = [linha[:] for linha in self.fundo]
        for y in range(H):
            for x in range(W):
                if self.fig[y][x] is not None:
                    img[y][x] = self.fig[y][x]
                elif contorno is not None and any(self.tem(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    img[y][x] = contorno
        return img


# ---- Formas -------------------------------------------------------------------------------------

def oval(cx, cy, rx, ry, queixo=0.6, corte=0.15):
    """O rosto: uma elipse que afina embaixo (queixo). Devolve dentro(x, y) -> (nx, ny) ou None."""
    def dentro(x, y):
        nx = (x + 0.5 - cx) / rx; ny = (y + 0.5 - cy) / ry
        if ny > corte: nx *= 1 + (ny - corte) * queixo
        return (nx, ny) if nx * nx + ny * ny <= 1 else None
    return dentro


def pintar_rosto(q, dentro, pele, claro=0.95, medio=0.35, escuro=-0.25):
    """Sombreado em faixas, sem pontilhado, como o retrato da Deusa."""
    for y in range(H):
        for x in range(W):
            n = dentro(x, y)
            if n:
                nx, ny = n
                luz = -0.55 * nx - 0.35 * ny + 0.55
                q.p(x, y, pele[3] if luz > claro else pele[2] if luz > medio else pele[1] if luz > escuro else pele[0])


def elipse(cx, cy, rx, ry):
    def dentro(x, y):
        nx = (x + 0.5 - cx) / rx; ny = (y + 0.5 - cy) / ry
        return nx * nx + ny * ny <= 1
    return dentro


def ombros(q, rampa, topo=29, abre=2.4, base=8.0, cx=20.0, brilho=0.62, func=None):
    """Os ombros e o peito, em trapézio. func(x, y, dx) pode trocar a cor de cada ponto."""
    for y in range(topo, H):
        for x in range(W):
            dx = x + 0.5 - cx
            if abs(dx) <= min(19.5, base + (y - topo) * abre):
                v = brilho - (y - topo) / 22 - (abs(dx) / 20) * 0.25 + (0.12 if dx < 0 else -0.04)
                c = tom(rampa, v)
                if func: c = func(x, y, dx, c)
                if c is not None: q.p(x, y, c)


def pescoco(q, pele, topo, base, meia=3.0, cx=20.0):
    for y in range(topo, base):
        for x in range(W):
            dx = x + 0.5 - cx
            if abs(dx) <= meia: q.p(x, y, pele[1] if (y < topo + 3 or dx > 1) else pele[2])


def olho(q, x0, y, lado, iris, iris2, estilo='grande', cilio=CONTORNO, pele=None, branco=BRANCO):
    """Um olho de 3 pontos de largura, com o canto de dentro em x0+2 (lado=-1) ou x0 (lado=1)."""
    fora = x0 if lado < 0 else x0 + 2
    dentro = x0 + 2 if lado < 0 else x0
    meio = x0 + 1
    if estilo == 'grande':          # cílios, branco, íris de dois tons e pupila
        for i in range(3): q.p(x0 + i, y, cilio)
        q.p(fora + lado, y - 1, cilio)
        q.p(fora, y + 1, branco); q.p(meio, y + 1, iris); q.p(dentro, y + 1, iris2)
        if pele: q.p(fora, y + 2, pele)
        q.p(meio, y + 2, iris2); q.p(dentro, y + 2, cilio)
    elif estilo == 'medio':         # pálpebra, branco, íris e pupila numa linha só
        for i in range(3): q.p(x0 + i, y, cilio)
        q.p(fora, y + 1, branco); q.p(meio, y + 1, iris); q.p(dentro, y + 1, iris2)
    elif estilo == 'fino':          # olho apertado: uma linha escura com a íris no meio
        q.p(fora, y, cilio); q.p(meio, y, iris); q.p(dentro, y, cilio)
    elif estilo == 'riso':          # fechado de tanto rir: um arco para cima
        q.p(x0, y + 1, cilio); q.p(meio, y, cilio); q.p(x0 + 2, y + 1, cilio)
    elif estilo == 'piscando':      # fechado, com a ponta de fora erguida
        q.p(dentro, y + 1, cilio); q.p(meio, y + 1, cilio); q.p(fora, y, cilio)


def sobrancelha(q, x0, y, lado, cor, forma='arco', cor2=None):
    """Sobrancelha de 3 a 4 pontos. forma: arco, reta, brava (desce para o meio), triste (sobe para o meio)."""
    xs = [x0, x0 + 1, x0 + 2]
    dentro = x0 + 2 if lado < 0 else x0
    for x in xs:
        dy = 0
        if forma == 'arco': dy = -1 if x == x0 + 1 else 0
        elif forma == 'brava': dy = 1 if x == dentro else 0
        elif forma == 'triste': dy = -1 if x == dentro else 0
        q.p(x, y + dy, cor)
        if cor2 is not None: q.p(x, y + dy + 1, cor2)


def nariz(q, x, y, comp, pele, ponta=True):
    """A sombra do nariz, do lado direito, e a ponta."""
    for i in range(comp): q.p(x, y + i, pele[1])
    if ponta: q.p(x - 1, y + comp, pele[1])


def cabelo_fios(v, x, y, dx, freq=1.6, inclina=0.3, forca=0.2):
    """Brilho dos fios: listras finas que seguem a curva da cabeça."""
    return v + forca * math.sin(abs(dx) * freq + y * inclina)


def salvar(img, arq, zoom=8):
    out = Image.new('RGB', (W * zoom, H * zoom))
    pp = out.load()
    for y in range(H):
        for x in range(W):
            c = rgb(img[y][x])
            for yy in range(zoom):
                for xx in range(zoom): pp[x * zoom + xx, y * zoom + yy] = c
    out.save(arq)


# =================================================================================================
# Piaro: 70 anos, careca no alto, cabelo branco dos lados, bigode e barba de bode, cicatriz na
# sobrancelha e o cajado de treino. Fundo: o morro no fim da tarde.
# =================================================================================================

def piaro():
    q = Quadro()
    CEU = [0x2A1E4A, 0x4A2658, 0x7A3058, 0xB2484E, 0xE07A48, 0xF6B058, 0xFFDC8A]
    for y in range(H):
        for x in range(W):
            q.f(x, y, tom(CEU, 0.05 + (y / 31) * 0.95, x, y, pontilhado=True))
    # O sol, meio escondido atrás do morro, à direita.
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - 33, y + 0.5 - 29)
            if d < 5.2: q.f(x, y, 0xFFF0C0 if d < 4 else 0xFFDC8A)
            elif d < 7.5 and bayer(x, y) > (d - 5.2) / 2.3: q.f(x, y, 0xFFDC8A)
    # O morro e o trigal, escuros, com espigas acesas pelo sol.
    for x in range(W):
        topo = 31 + int(round(1.6 * math.sin(x * 0.18 + 0.8) + 0.6 * math.sin(x * 0.7)))
        for y in range(topo, H):
            q.f(x, y, 0x3A1C1E if y < topo + 2 else 0x2A1218)
        if x % 3 != 1: q.f(x, topo - 1, 0x7A3A24)
        if x % 3 == 0: q.f(x, topo - 2, 0xC86A30); q.f(x, topo - 1, 0xF0A040)

    PELE = [0x5E3022, 0x9A5C40, 0xC88A64, 0xE6B48A]
    BRANCO_C = [0x5E5E70, 0x9898A8, 0xC8C8D4, 0xF2F2F8]
    LA = [0x2A2018, 0x4A3828, 0x6E5640, 0x8E7454, 0xAE9472]       # capa de lã velha
    MADEIRA = [0x3A2210, 0x5E3A1C, 0x86582C, 0xB0803E]

    # O cajado, em pé, atrás do ombro direito dele (à direita no quadro).
    for y in range(4, H):
        q.p(32, y, MADEIRA[2]); q.p(33, y, MADEIRA[1])
    for y in (4, 5): q.p(32, y, MADEIRA[3]); q.p(33, y, MADEIRA[2])
    for y in range(14, 19):                  # a pega, enrolada em pano
        q.p(32, y, 0xB4A486 if y % 2 else 0x8A7A60); q.p(33, y, 0x8A7A60 if y % 2 else 0x6E6250)

    # Capa de lã, com um remendo e a correia.
    def capa(x, y, dx, c):
        if 9 <= x <= 13 and 32 <= y <= 36:                       # remendo no ombro, costurado
            if (x, y) in ((9, 32), (13, 32), (9, 36), (13, 36), (11, 32), (9, 34), (13, 34), (11, 36)): return 0xB4A07A
            return tom([0x4A3420, 0x6A4C2E, 0x86663E], 0.75 - (y - 32) / 8)
        if abs((x - 20) - (y - 30) * 1.1 + 4) < 1.1 and y >= 30:  # correia de couro em diagonal
            return 0x3C2416 if (x + y) % 3 else 0x664026
        return c
    ombros(q, LA, topo=29, abre=2.6, base=8.5, func=capa)
    pescoco(q, PELE, 24, 30, meia=3.2)

    # Cabeça: careca no alto, com brilho.
    cranio = elipse(20, 16.5, 6.9, 8.6)
    for y in range(H):
        for x in range(W):
            if cranio(x, y):
                nx = (x + 0.5 - 20) / 6.9; ny = (y + 0.5 - 16.5) / 8.6
                luz = -0.6 * nx - 0.5 * ny + 0.45
                q.p(x, y, PELE[3] if luz > 0.95 else PELE[2] if luz > 0.3 else PELE[1])
    for x, y in ((16, 10), (17, 9), (18, 9), (17, 10)): q.p(x, y, 0xF6D2AE)   # brilho da careca
    rosto = oval(20, 18.8, 6.5, 8.2, queixo=0.45)
    pintar_rosto(q, rosto, PELE)
    # Orelhas.
    for (x, y, c) in ((13, 17, PELE[2]), (13, 18, PELE[1]), (13, 19, PELE[1]), (13, 20, PELE[0]),
                      (27, 17, PELE[1]), (27, 18, PELE[0]), (27, 19, PELE[1]), (27, 20, PELE[0])):
        q.p(x, y, c)
    # Cabelo branco dos lados, até a nuca.
    for y in range(12, 25):
        for x in range(W):
            dx = x + 0.5 - 20
            if 5.6 + max(0, 15 - y) * 0.35 <= abs(dx) <= 7.6 + (y - 12) * 0.12:
                if (x in (13, 27)) and 17 <= y <= 20: continue        # a orelha aparece
                q.p(x, y, tom(BRANCO_C, cabelo_fios(0.62 - (0.25 if dx > 0 else 0), x, y, dx, inclina=0.5)))
    # Rugas da testa.
    for x in range(17, 24): q.p(x, 12, PELE[1])
    for x in range(18, 23): q.p(x, 10, PELE[1] if x != 20 else PELE[2])
    # Sobrancelhas brancas, grossas e bravas; a direita, cortada pela cicatriz.
    sobrancelha(q, 15, 14, -1, BRANCO_C[3], 'brava', cor2=BRANCO_C[1])
    sobrancelha(q, 22, 14, 1, BRANCO_C[2], 'brava', cor2=BRANCO_C[1])
    q.p(14, 15, BRANCO_C[2]); q.p(25, 14, BRANCO_C[2])
    # Olhos apertados, com pés de galinha.
    IRIS = 0x5A7090
    olho(q, 15, 17, -1, IRIS, 0x2A3448, 'fino')
    olho(q, 22, 17, 1, IRIS, 0x2A3448, 'fino')
    for x, y in ((14, 16), (14, 18), (25, 16), (25, 18), (16, 18), (17, 18), (23, 18), (24, 18)): q.p(x, y, PELE[1])
    # Cicatriz: da sobrancelha até a bochecha, do lado direito.
    for x, y in ((24, 13), (24, 14), (24, 15), (25, 16), (25, 19), (25, 20)): q.p(x, y, 0xE8A890)
    q.p(25, 15, PELE[0]); q.p(26, 20, PELE[0])
    # Nariz grande, de gavião.
    for y in range(17, 22): q.p(21, y, PELE[1])
    q.p(20, 18, PELE[3]); q.p(20, 19, PELE[3])
    q.p(21, 22, PELE[0]); q.p(20, 22, PELE[1]); q.p(19, 22, PELE[1])
    # Bigodão caído e barba de bode.
    for y in range(22, 27):
        for x in range(W):
            dx = x + 0.5 - 20
            bigode = y <= 24 and abs(dx) <= 2.0 + (y - 22) * 1.6 and not (y == 22 and abs(dx) < 1)
            pontas = 24 <= y <= 26 and 4.2 <= abs(dx) <= 5.6 - (y - 24) * 0.4
            if bigode or pontas:
                q.p(x, y, tom(BRANCO_C, 0.85 - (0.3 if dx > 0 else 0) - (y - 22) * 0.06))
    for x in range(18, 23): q.p(x, 25, 0x4A2420)              # a boca, séria, embaixo do bigode
    for y in range(26, 31):
        for x in range(W):
            dx = x + 0.5 - 20
            if abs(dx) <= 3.2 - (y - 26) * 0.7:
                q.p(x, y, tom(BRANCO_C, 0.7 - (0.3 if dx > 0.5 else 0) - (y - 26) * 0.05))
    return q


# =================================================================================================
# Clara: aprendiz do Templo da Aurora. Capuz branco, franja e trança cor de cobre, olhos verdes,
# sardas e o pingente de sol. Fundo: a rosácea de vitral do templo.
# =================================================================================================

def clara():
    q = Quadro()
    PEDRA = [0x1E1822, 0x2E2632, 0x403644, 0x544856]
    CHUMBO = 0x3A2630
    cx, cy = 20.0, 14.0
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if d > 18.6:
                q.f(x, y, tom(PEDRA, 0.75 - d / 60, x, y, pontilhado=True)); continue
            if d > 17.6 or abs(d - 5.0) < 0.55 or abs(d - 11.5) < 0.55:
                q.f(x, y, CHUMBO); continue
            ang = (math.degrees(math.atan2(y + 0.5 - cy, x + 0.5 - cx)) + 360) % 360
            setores = 1 if d < 5.0 else (8 if d < 11.5 else 16)
            fatia = 360 / setores
            resto = ang % fatia
            if setores > 1 and d * math.radians(min(resto, fatia - resto)) < 0.5:
                q.f(x, y, CHUMBO); continue
            k = int(ang // fatia)
            if d < 5.0: c = tom([0xF8D478, 0xFFF0B8, 0xFFFCE6], 1 - d / 5)
            elif d < 11.5: c = 0xF0B848 if k % 2 else 0x8AB0E0
            else: c = 0xE09A48 if k % 2 else 0xF4CE78
            # A luz entra mais forte em cima, à esquerda.
            t = max(0.0, min(1.0, (x - y) / 46 + 0.3))
            q.f(x, y, hexa(mistura(rgb(c), (255, 250, 236), 0.35)) if bayer(x, y) < t * 0.6 else c)

    PELE = [0x9A5A48, 0xD4987C, 0xF0C4A4, 0xFFE4CE]
    COBRE = [0x3E1A12, 0x6E2E1A, 0xA44A26, 0xD27236, 0xF0A05A]
    LINHO = [0x5A5872, 0x8E90AC, 0xC0C4DA, 0xE6EAF6, 0xFCFCFF]
    OURO = [0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C]

    # Capuz, por trás de tudo.
    capuz = elipse(20, 17.5, 10.2, 12.2)
    for y in range(H):
        for x in range(W):
            if capuz(x, y) and y < 31:
                dx = x + 0.5 - 20
                v = 0.72 - dx / 30 - max(0, y - 18) / 40 + 0.05 * math.sin(dx * 0.9 + 1)
                q.p(x, y, tom(LINHO, v))
    # Veste branca com a gola de ouro e o pingente de sol.
    def veste(x, y, dx, c):
        yb = 30 + int(round(dx * dx / 48))
        if y in (yb, yb + 1) and abs(dx) < 9: return OURO[2] if dx < 1 else OURO[1]
        return c
    ombros(q, LINHO, topo=28, abre=2.6, base=9.5, brilho=0.8, func=veste)
    pescoco(q, PELE, 24, 30, meia=2.6)
    for y in range(29, 32):
        for x in range(W):
            if abs(x + 0.5 - 20) <= 2.2 - (y - 29) * 0.8: q.p(x, y, PELE[2])
    # Pingente: um sol de ouro com um rubi.
    for x, y, c in ((20, 32, OURO[1]), (19, 33, OURO[2]), (20, 33, 0xC83848), (21, 33, OURO[1]),
                    (20, 34, OURO[1]), (18, 33, OURO[3]), (22, 33, OURO[0]), (20, 35, OURO[0]),
                    (19, 34, OURO[2]), (21, 34, OURO[0]), (19, 32, OURO[3]), (21, 32, OURO[2])):
        q.p(x, y, c)
    # A trança, por cima do ombro esquerdo dela (à direita no quadro), com fita.
    for i in range(14):
        y = 23 + i
        x = 26 + int(round(i * 0.35))
        lado = (i % 3)
        q.p(x, y, tom(COBRE, 0.75 if lado == 0 else 0.55))
        q.p(x + 1, y, tom(COBRE, 0.45 if lado == 1 else 0.3))
        q.p(x - 1 if lado == 2 else x + 2, y, COBRE[1])
    for x, y in ((30, 37), (31, 37), (29, 38), (32, 38)): q.p(x, y, OURO[2])
    for x, y in ((30, 38), (31, 38), (30, 39), (31, 39)): q.p(x, y, tom(COBRE, 0.5))

    rosto = oval(20, 18.6, 6.2, 7.7, queixo=0.55)
    pintar_rosto(q, rosto, PELE)
    # Franja repartida e mechas dos lados, por dentro do capuz.
    for y in range(9, 27):
        for x in range(W):
            dx = x + 0.5 - 20
            franja = y < 15 and abs(dx) <= 7.4 - max(0, 11 - y) * 0.9 and not (y >= 12 and abs(dx) < 3.6 - (y - 12) * 1.4) \
                and not (y >= 13 and abs(dx) < 5.2)
            lado = 13 <= y and 5.2 <= abs(dx) <= 7.6 + (y - 13) * 0.1 and not (y > 24 and abs(dx) < 7)
            if franja or lado:
                v = cabelo_fios(0.64 - (0.22 if dx > 0 else 0) - max(0, y - 18) * 0.015, x, y, dx)
                q.p(x, y, tom(COBRE, v))
    for y in range(9, 12): q.p(20, y, COBRE[1])
    for x in range(14, 27):
        if q.cor(x, 13) in PELE and q.cor(x, 12) in COBRE: q.p(x, 13, PELE[1])
    # Olhos verdes, grandes e calmos.
    olho(q, 16, 17, -1, 0x4C9A48, 0x24602C, 'grande', pele=PELE[2])
    olho(q, 22, 17, 1, 0x4C9A48, 0x24602C, 'grande', pele=PELE[2])
    q.p(17, 18, 0x8CD27A); q.p(23, 18, 0x8CD27A)
    sobrancelha(q, 16, 15, -1, COBRE[1], 'arco')
    sobrancelha(q, 22, 15, 1, COBRE[1], 'arco')
    # Sardas, nariz, bochechas e sorriso.
    for x, y in ((16, 21), (17, 22), (15, 22), (23, 21), (24, 22), (25, 21)): q.p(x, y, 0xD48A6A)
    q.p(21, 21, PELE[1]); q.p(21, 22, PELE[1])
    q.p(16, 23, 0xF2A8A0); q.p(24, 23, 0xF2A8A0)
    for x, y in ((18, 24), (19, 25), (20, 25), (21, 25), (22, 24)): q.p(x, y, 0xB04A58)
    q.p(20, 26, PELE[1])
    return q


# =================================================================================================
# Dario: mercenário dos Campos Escarlates. Pele morena, cabelo preto raspado dos lados, barba por
# fazer, cicatriz no nariz, sorriso de deboche, ombreira de ferro, faixa vermelha e o machado.
# Fundo: o céu vermelho dos Campos, com lanças quebradas e brasas.
# =================================================================================================

def dario():
    q = Quadro()
    CEU = [0x1E0810, 0x3E0E18, 0x6A1A1E, 0x9E2E24, 0xD0522E, 0xF08A40]
    for y in range(H):
        for x in range(W):
            fumaca = 0.08 * math.sin(x * 0.35 + y * 0.6) + 0.06 * math.sin(x * 0.11 - y * 0.3)
            q.f(x, y, tom(CEU, 0.04 + (y / 32) * 0.92 + fumaca, x, y, pontilhado=True))
    for x in range(W):
        topo = 32 + int(round(0.8 * math.sin(x * 0.4)))
        for y in range(topo, H): q.f(x, y, 0x1A0A0C)
    # Lanças quebradas e um estandarte rasgado, em silhueta.
    for (x0, y0, inc) in ((3, 20, 0.15), (7, 24, -0.1), (36, 18, -0.2), (33, 25, 0.1)):
        for y in range(y0, 33): q.f(int(round(x0 + (y - y0) * inc)), y, 0x14080C)
    for y in range(20, 25):
        for x in range(4, 9 - (1 if y % 2 else 0)): q.f(x, y, 0x14080C)
    for x, y in ((12, 4), (27, 2), (35, 11), (5, 14), (14, 28), (38, 27), (2, 9), (30, 30)):
        q.f(x, y, 0xFFB050); q.f(x, y + 1, 0xC0402A)

    PELE = [0x3A1E12, 0x6A3C24, 0x96603C, 0xBC8458]
    CABELO = [0x0E0A0C, 0x1E1618, 0x34282A, 0x4E3E3C]
    COURO = [0x1C1410, 0x30241A, 0x4A3826, 0x685038, 0x8A7050]
    FERRO = [0x30363E, 0x56606C, 0x8A96A2, 0xC4CED8, 0xF2F6FA]
    VERMELHO = [0x5A1418, 0x8E2228, 0xC43834, 0xEC6450]
    MADEIRA = [0x3A2210, 0x5E3A1C, 0x86582C, 0xB0803E]

    # O machado, atrás do ombro esquerdo dele (à direita no quadro): cabo e lâmina em meia-lua.
    for y in range(9, H): q.p(31, y, MADEIRA[2] if y % 4 else MADEIRA[1]); q.p(32, y, MADEIRA[1])
    for y in range(9, 24):
        t = (y - 9) / 14
        larg = int(round(1 + 5.2 * math.sin(math.pi * t)))
        for i in range(larg):
            x = 33 + i
            c = FERRO[4] if i == larg - 1 and y < 18 else FERRO[3] if i == larg - 1 else FERRO[2] if i > larg // 2 else FERRO[1]
            q.p(x, y, c)
    for y in range(6, 9): q.p(31, y, FERRO[3]); q.p(32, y, FERRO[1])      # ponta de cima

    # Jaqueta de couro, ombreira de ferro com rebites e a faixa vermelha cruzando o peito.
    def roupa(x, y, dx, c):
        ombreira = (x + 0.5 - 8) ** 2 / 46 + (y + 0.5 - 33) ** 2 / 22 <= 1 and y >= 29
        if ombreira:
            placa = (y - 29) // 3
            v = 0.9 - (x - 2) / 24 - ((y - 29) % 3) / 7 - placa * 0.12
            if (y - 29) % 3 == 2: return FERRO[0]
            if (x, y) in ((7, 30), (11, 33)): return FERRO[4]
            return tom(FERRO, v)
        faixa = abs((x - 20) + (y - 30) * 1.15 - 6) < 1.6 and y >= 29
        if faixa: return VERMELHO[2] if (x + y) % 5 else VERMELHO[1]
        return c
    ombros(q, COURO, topo=28, abre=2.8, base=9.5, brilho=0.55, func=roupa)
    for y in range(26, 30):                  # gola alta
        for x in range(15, 26):
            if abs(x + 0.5 - 20) >= 3.2 - (29 - y) * 0.2: q.p(x, y, COURO[3] if x < 20 else COURO[2])
    pescoco(q, PELE, 24, 29, meia=3.0)

    rosto = oval(20, 18.6, 6.4, 8.0, queixo=0.32)
    pintar_rosto(q, rosto, PELE)
    for (x, y, c) in ((13, 17, PELE[2]), (13, 18, PELE[1]), (13, 19, PELE[1]), (27, 17, PELE[1]), (27, 18, PELE[0]), (27, 19, PELE[1])):
        q.p(x, y, c)
    q.p(13, 20, FERRO[3]); q.p(13, 21, FERRO[1])                         # argola na orelha
    # Barba por fazer no queixo e na mandíbula.
    for y in range(H):
        for x in range(W):
            n = rosto(x, y)
            if n and (n[1] > 0.42 or (n[1] > 0.1 and abs(n[0]) > 0.7)) and bayer(x, y) < 0.45:
                q.p(x, y, 0x4A2818)
    # Cabelo preto e curto em cima, raspado dos lados, com uma mecha caindo na testa.
    for y in range(6, 19):
        for x in range(W):
            dx = x + 0.5 - 20
            cima = y <= 12 and abs(dx) <= 6.6 - max(0, 9 - y) * 1.1 and (y >= 7 or abs(dx) < 3)
            raspado = 10 <= y <= 17 and 5.8 <= abs(dx) <= 7.2
            if cima:
                v = cabelo_fios(0.5 - (0.2 if dx > 0 else 0), x, y, dx, freq=2.2, inclina=0.8, forca=0.25)
                q.p(x, y, tom(CABELO, v))
            elif raspado and not (x in (13, 27) and y >= 17):
                q.p(x, y, 0x3A2620 if bayer(x, y) < 0.5 else PELE[1])
    for x, y in ((15, 12), (16, 13), (16, 14), (17, 12), (15, 13)): q.p(x, y, CABELO[2])   # mecha
    for x, y in ((7 + 9, 5), (19, 5), (22, 5), (24, 6)): q.p(x, y, CABELO[1])              # espetos
    # Sobrancelhas: uma reta, a outra erguida (o deboche).
    sobrancelha(q, 15, 15, -1, CABELO[1], 'reta')
    sobrancelha(q, 22, 14, 1, CABELO[1], 'arco')
    # Olhos de pálpebra pesada, cor de âmbar.
    olho(q, 15, 17, -1, 0xC88A2A, 0x5A3410, 'medio')
    olho(q, 22, 17, 1, 0xC88A2A, 0x5A3410, 'medio')
    for x in (15, 16, 17, 22, 23, 24): q.p(x, 16, PELE[1])
    # Cicatriz atravessando o nariz.
    for x, c in ((18, 0xC8987A), (19, 0xD8AA8A), (20, 0xD8AA8A), (21, 0xC8987A), (22, PELE[1])): q.p(x, 20, c)
    q.p(21, 19, PELE[1]); q.p(21, 21, PELE[1]); q.p(20, 22, PELE[0]); q.p(21, 22, PELE[0])
    # Sorriso torto.
    for x, y in ((18, 24), (19, 24), (20, 24), (21, 24), (22, 23)): q.p(x, y, 0x3A1610)
    q.p(19, 25, PELE[2])
    return q


# =================================================================================================
# Bia Mão-Leve: ladra do Beco das Gaivotas. Capuz verde-mar jogado para trás, cabelo curto e
# picado, uma piscadela, sorriso de dente e uma moeda no ar. Fundo: os telhados de Valcoroa à noite.
# =================================================================================================

def bia():
    q = Quadro()
    NOITE = [0x060A1C, 0x0E1630, 0x18244A, 0x243666, 0x34497E]
    for y in range(H):
        for x in range(W): q.f(x, y, tom(NOITE, 0.1 + y / 40 * 0.8, x, y, pontilhado=True))
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - 31, y + 0.5 - 9)
            if d < 6.5:
                c = 0xEEEAD2
                if math.hypot(x - 29, y - 7) < 1.6 or math.hypot(x + 0.5 - 33.5, y - 11) < 1.1 or (x, y) in ((27, 11), (33, 6), (34, 7)): c = 0xCEC8AE
                if x - 31 + (y - 9) * 0.3 > 4.2: c = 0xC4BEA4                   # a sombra da lua
                q.f(x, y, c)
            elif d < 8.5 and bayer(x, y) < (8.5 - d) / 4: q.f(x, y, 0x5A6A9A)
    for x, y in ((4, 4), (12, 2), (20, 6), (8, 15), (38, 20), (2, 22)): q.f(x, y, 0xCCD6F0)
    # Telhados: duas casas e uma chaminé, com janelas acesas.
    def telhado(x0, x1, topo, alto):
        meio = (x0 + x1) / 2
        for x in range(x0, x1 + 1):
            yt = int(round(topo + abs(x - meio) * alto))
            q.f(x, yt, 0x3A4C7A)
            for y in range(yt + 1, H): q.f(x, y, 0x0A0E1E)
    telhado(-2, 14, 24, 0.55); telhado(26, 42, 22, 0.5); telhado(12, 28, 30, 0.4)
    for y in range(17, 23): q.f(31, y, 0x0A0E1E); q.f(32, y, 0x0A0E1E)
    q.f(31, 16, 0x3A4C7A); q.f(32, 16, 0x3A4C7A)
    for x, y in ((4, 31), (5, 31), (4, 32), (5, 32), (34, 29), (35, 29), (34, 30), (35, 30), (9, 36), (10, 36)):
        q.f(x, y, 0xF6C850)

    PELE = [0x7A4A34, 0xB27A5A, 0xD8A27E, 0xF2C8A2]
    CABELO = [0x0C0C18, 0x1C1C30, 0x30304C, 0x4A4A6A]
    CAPUZ = [0x082224, 0x103C3C, 0x1C5C58, 0x328278, 0x5AAC9A]
    COURO = [0x1C1410, 0x30241A, 0x4A3826, 0x685038, 0x8A7050]
    OURO = [0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C]

    capuz = elipse(20, 18.0, 9.2, 10.6)
    for y in range(H):
        for x in range(W):
            if capuz(x, y) and y < 29:
                dx = x + 0.5 - 20
                q.p(x, y, tom(CAPUZ, 0.62 - dx / 26 - max(0, y - 14) / 30 + 0.06 * math.sin(dx * 0.8)))
    def roupa(x, y, dx, c):
        if abs(dx) < 3.2 + (y - 29) * 0.3 and y >= 31: return tom([0x8A7A60, 0xB4A486, 0xDCCDAE], 0.6 - (y - 31) / 14 - (0.25 if dx > 0 else 0))
        return c
    ombros(q, COURO, topo=29, abre=2.5, base=9.0, brilho=0.6, func=roupa)
    # O lenço de ladra, puxado para baixo no pescoço.
    LENCO = [0x1E1A20, 0x302A32, 0x463E48, 0x605662, 0x7E7482]
    pescoco(q, PELE, 23, 27, meia=2.8)
    for y in range(26, 31):
        for x in range(W):
            dx = x + 0.5 - 20
            if abs(dx) <= 5.6 - abs(y - 28) * 0.7:
                q.p(x, y, tom(LENCO, 0.75 - dx / 16 - (y - 26) / 12 + (0.12 if (x - y) % 3 == 0 else 0)))

    rosto = oval(20, 18.4, 6.0, 7.7, queixo=0.6)
    pintar_rosto(q, rosto, PELE)
    # Cabelo curto e picado, com a franja caindo para a direita do quadro.
    for y in range(8, 23):
        for x in range(W):
            dx = x + 0.5 - 20
            topo = y <= 14 and abs(dx) <= 7.2 - max(0, 10 - y) * 1.0
            franja = y >= 12 and -4 + (y - 12) * 0.8 <= dx <= 6.8 and y <= 15 - (1 if x % 2 else 0) - (2 if dx < -1 else 0)
            lados = 13 <= y <= 21 - (x % 2) and 5.0 <= abs(dx) <= 7.0
            if topo or franja or lados:
                v = cabelo_fios(0.55 - (0.2 if dx > 0 else 0), x, y, dx, freq=2.0, inclina=0.5, forca=0.25)
                q.p(x, y, tom(CABELO, v))
    for x in range(14, 27):
        if q.cor(x, 16) in PELE and q.cor(x, 15) in CABELO: q.p(x, 16, PELE[1])
    # Uma piscadela: o olho esquerdo do quadro aberto, o direito fechado.
    olho(q, 16, 17, -1, 0xC8A040, 0x6A4A12, 'grande', pele=PELE[2])
    olho(q, 22, 17, 1, 0, 0, 'piscando')
    q.p(17, 18, 0xF0D27A)
    sobrancelha(q, 16, 14, -1, CABELO[1], 'arco')
    for x, y in ((22, 16), (23, 16), (24, 15)): q.p(x, y, CABELO[1])
    # Sardas no nariz, nariz e o sorriso de dente.
    for x, y in ((18, 20), (19, 21), (22, 20), (23, 21)): q.p(x, y, 0xB07A5C)
    q.p(21, 20, PELE[1]); q.p(21, 21, PELE[1])
    for x, y, c in ((17, 23, 0x5A2028), (18, 24, 0x5A2028), (19, 24, BRANCO), (20, 24, BRANCO), (21, 24, 0x5A2028),
                    (22, 24, 0x5A2028), (23, 23, 0x5A2028), (19, 25, 0x8A3A40), (20, 25, 0x8A3A40), (21, 25, PELE[1])):
        q.p(x, y, c)
    # A moeda no ar, girando.
    for x, y, c in ((7, 10, OURO[2]), (8, 10, OURO[3]), (9, 10, OURO[2]), (6, 11, OURO[1]), (7, 11, OURO[3]), (8, 11, OURO[2]),
                    (9, 11, OURO[2]), (10, 11, OURO[1]), (6, 12, OURO[1]), (7, 12, OURO[2]), (8, 12, OURO[1]), (9, 12, OURO[2]),
                    (10, 12, OURO[0]), (7, 13, OURO[1]), (8, 13, OURO[0]), (9, 13, OURO[0])):
        q.p(x, y, c)
    q.f(5, 8, 0xFFF6C0); q.f(11, 9, 0xFFF6C0)
    return q


# =================================================================================================
# Dona Fartura: 51 anos, rindo alto. Lenço vermelho de bolinhas, cachos grisalhos, bochechas
# coradas, argolas de ouro, avental e a frigideira. Fundo: a carroça-taverna Panela Feliz.
# =================================================================================================

def fartura():
    q = Quadro()
    TABUA = [0x2E1A10, 0x4A2C18, 0x6A4022, 0x8C5A30, 0xB07A44]
    for y in range(H):
        for x in range(W):
            luz = max(0.0, 1 - math.hypot(x + 0.5 - 20, y + 0.5 - 12) / 26)
            v = 0.15 + luz * 0.75 + (0.05 if (x // 6) % 2 else 0)
            c = tom(TABUA, v, x, y, pontilhado=True)
            if x % 6 == 0: c = TABUA[0]
            q.f(x, y, c)
    COBRE = [0x5A2A14, 0x9A4A24, 0xD07A3A, 0xF0A860, 0xFFD8A0]
    for x in range(W): q.f(x, 1, 0x2A1A10)                                # a barra das panelas
    # Uma panela de cobre pendurada pela alça, à esquerda.
    for y in range(5, 12):
        for x in range(1, 11):
            dx = x + 0.5 - 6
            if abs(dx) <= 4.6 - max(0, y - 9) * 0.9:
                c = tom(COBRE, 0.85 - (x - 1) / 12 - (y - 5) / 14)
                if y == 5: c = COBRE[4] if dx < 0 else COBRE[3]
                q.f(x, y, c)
    for x, y in ((3, 2), (3, 3), (4, 4), (9, 2), (9, 3), (8, 4)): q.f(x, y, 0x2A1A10)
    # Uma concha, mais atrás.
    for y in range(2, 9): q.f(13, y, COBRE[1])
    for x, y in ((12, 9), (13, 9), (14, 9), (12, 10), (13, 10), (14, 10), (13, 11)): q.f(x, y, COBRE[2] if x < 14 else COBRE[1])

    PELE = [0x7A3E2C, 0xB86A4C, 0xE09A74, 0xF6C49E]
    LENCO = [0x5A1418, 0x8E2228, 0xC43834, 0xEC6450]
    GRIS = [0x3A3030, 0x6A5E5A, 0x9A908A, 0xC8C0B8]
    VESTIDO = [0x5A2406, 0x96420C, 0xD06A16, 0xF09A36, 0xFFCC6E]
    AVENTAL = [0x8A7E6A, 0xBCB29A, 0xE2DAC4, 0xF8F4E8]
    FERRO = [0x0E0C10, 0x1E1A20, 0x302A32, 0x463E48, 0x605662]
    OURO = [0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C]

    # A frigideira erguida, atrás do ombro direito do quadro.
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - 33, y + 0.5 - 13)
            if d < 5.6:
                q.p(x, y, FERRO[4] if d > 4.7 and x + y < 47 else FERRO[3] if d > 4.7 else tom(FERRO, 0.55 - d / 14 + (0.15 if x < 32 and y < 12 else 0)))
    for i in range(10):
        q.p(30 - i // 3, 18 + i, 0x5E3A1C); q.p(31 - i // 3, 18 + i, 0x86582C)
    def roupa(x, y, dx, c):
        if abs(dx) <= 5.5 - (y - 30) * 0.05 and y >= 31:
            if (x, y) in ((18, 35), (19, 35), (19, 36)): return 0xC8A070       # mancha de molho
            return tom(AVENTAL, 0.8 - (y - 31) / 16 - (0.3 if dx > 2 else 0))
        if abs(dx) <= 6.3 and y >= 31 and abs(dx) > 5.5: return AVENTAL[0]
        return c
    ombros(q, VESTIDO, topo=28, abre=2.4, base=11.0, brilho=0.66, func=roupa)
    pescoco(q, PELE, 24, 30, meia=3.6)
    for y in range(28, 31):
        for x in range(W):
            if abs(x + 0.5 - 20) <= 3.0 - (y - 28) * 0.9: q.p(x, y, PELE[2])

    rosto = oval(20, 19.4, 7.5, 7.6, queixo=0.22, corte=0.3)
    pintar_rosto(q, rosto, PELE)
    for x in range(16, 25): q.p(x, 27, PELE[1])                          # papada
    # Cachos grisalhos saindo do lenço.
    for y in range(11, 22):
        for x in range(W):
            dx = x + 0.5 - 20
            if 6.2 <= abs(dx) <= 8.6 - max(0, y - 18) * 0.5:
                cacho = math.sin(x * 1.6) * math.sin(y * 1.6)
                q.p(x, y, GRIS[3] if cacho > 0.45 else GRIS[2] if cacho > -0.2 else GRIS[1])
    # Lenço vermelho de bolinhas, com o nó em cima.
    lenco = elipse(20, 13.5, 8.6, 7.6)
    for y in range(4, 14):
        for x in range(W):
            if lenco(x, y):
                dx = x + 0.5 - 20
                c = tom(LENCO, 0.75 - dx / 22 - (y - 5) / 30)
                if (x + 2 * (y // 3)) % 4 == 0 and y % 3 == 1: c = 0xF8E8E0 if dx < 3 else 0xD8C0BC
                q.p(x, y, c)
    for x in range(12, 29): q.p(x, 13, LENCO[0] if x > 20 else LENCO[1])
    for x, y, c in ((25, 3, LENCO[2]), (26, 3, LENCO[3]), (24, 4, LENCO[2]), (27, 4, LENCO[1]), (28, 5, LENCO[1]), (26, 4, LENCO[2]),
                    (29, 4, LENCO[2]), (30, 3, LENCO[3]), (30, 5, LENCO[1]), (31, 4, LENCO[1])):
        q.p(x, y, c)
    # Olhos fechados de tanto rir, sobrancelhas lá em cima, bochechas coradas.
    olho(q, 15, 17, -1, 0, 0, 'riso', cilio=0x3A1A14)
    olho(q, 22, 17, 1, 0, 0, 'riso', cilio=0x3A1A14)
    sobrancelha(q, 15, 15, -1, GRIS[1], 'arco'); sobrancelha(q, 22, 15, 1, GRIS[1], 'arco')
    for x, y in ((14, 21), (15, 21), (15, 22), (25, 21), (26, 21), (25, 22)): q.p(x, y, 0xF08070)
    q.p(20, 20, PELE[3]); q.p(21, 21, PELE[1]); q.p(19, 22, PELE[1]); q.p(21, 22, PELE[1])
    # A gargalhada.
    for x in range(17, 24): q.p(x, 23, 0x6A1A20)
    for x in range(18, 23): q.p(x, 24, BRANCO)
    q.p(17, 24, 0x6A1A20); q.p(23, 24, 0x6A1A20)
    for x in range(18, 23): q.p(x, 25, 0x8A2030 if x in (18, 22) else 0xD86070)
    for x in range(19, 22): q.p(x, 26, 0x6A1A20)
    # Argolas de ouro.
    for x in (12, 28):
        for y, c in ((20, OURO[2]), (21, OURO[1]), (22, OURO[2]), (23, OURO[1])): q.p(x, y, c)
        q.p(x + (1 if x == 12 else -1), 23, OURO[0])
    return q


# =================================================================================================
# Vó Cida: baixinha, brava e engraçada. Coque branco com grampo de madeira, óculos redondos, uma
# sobrancelha erguida, xale de crochê. Atrás dela, na parede, o retrato de Elian e a vela acesa.
# =================================================================================================

def vo_cida():
    q = Quadro()
    PAREDE = [0x6A5A44, 0x94845E, 0xB8A880, 0xD6C8A2]
    for y in range(H):
        for x in range(W):
            vela = max(0.0, 1 - math.hypot(x + 0.5 - 34, y + 0.5 - 17) / 18)
            q.f(x, y, tom(PAREDE, 0.35 + vela * 0.55 + y / 200, x, y, pontilhado=True))
    for x in range(W):
        q.f(x, 0, 0x3A2210); q.f(x, 1, 0x5E3A1C); q.f(x, 2, 0x3A2210)
    # O retrato de Elian: moldura de madeira, céu azul, rosto e o lenço vermelho.
    for y in range(4, 14):
        for x in range(29, 38):
            if x in (29, 37) or y in (4, 13): q.f(x, y, 0x5E3A1C if (x + y) % 2 else 0x86582C)
            else: q.f(x, y, 0x7AA6D8 if y < 9 else 0x5A86C0)
    for x, y, c in ((33, 7, 0x885224), (32, 7, 0x885224), (34, 7, 0x885224), (32, 8, 0xE6B48A), (33, 8, 0xE6B48A),
                    (34, 8, 0xD69A68), (33, 9, 0xD69A68), (32, 10, 0xC43834), (33, 10, 0xEC6450), (34, 10, 0xC43834),
                    (31, 11, 0x664026), (32, 11, 0x925E36), (33, 11, 0x925E36), (34, 11, 0x925E36), (35, 11, 0x664026),
                    (31, 12, 0x664026), (35, 12, 0x664026), (32, 12, 0x925E36), (33, 12, 0x925E36), (34, 12, 0x925E36)):
        q.f(x, y, c)
    # A prateleira e a vela sempre acesa.
    for x in range(27, W): q.f(x, 21, 0x86582C); q.f(x, 22, 0x5E3A1C)
    for y in range(16, 21): q.f(34, y, 0xF4ECD6); q.f(35, y, 0xDCCDAE)
    q.f(34, 15, 0x3A2A20); q.f(34, 14, 0xFFE08A); q.f(34, 13, 0xFFF6C8); q.f(35, 14, 0xF0A040)

    PELE = [0x8A5444, 0xC48C76, 0xE8B49A, 0xFAD8C4]
    GRIS = [0x5A5A6A, 0x8C8C9C, 0xBCBCC8, 0xE6E6EE]
    XALE = [0x2A0A14, 0x4A1424, 0x6E2034, 0x983048, 0xC45064]
    VESTIDO = [0x0E1636, 0x1A2A5C, 0x2A4288, 0x4260B2]
    OURO = [0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C]

    def xale(x, y, dx, c):
        if abs(dx) < 2.5 + (y - 30) * 0.9 and y >= 31: return tom(VESTIDO, 0.55 - (y - 31) / 16 - (0.2 if dx > 0 else 0))
        ponto = (x + (y % 2)) % 2 == 0
        return tom(XALE, 0.62 - (y - 28) / 20 - abs(dx) / 40 + (0.1 if ponto else -0.05) + (0.08 if dx < 0 else 0))
    ombros(q, XALE, topo=28, abre=2.2, base=8.5, func=xale)
    for x, y, c in ((20, 31, OURO[2]), (19, 32, OURO[2]), (20, 32, 0xC83848), (21, 32, OURO[1]), (20, 33, OURO[1])):
        q.p(x, y, c)
    pescoco(q, PELE, 25, 30, meia=2.6)

    # O coque, com o grampo, e o cabelo puxado para trás.
    coque = elipse(20, 7.6, 3.7, 2.9)
    cranio = elipse(20, 16.0, 6.8, 8.0)
    for y in range(H):
        for x in range(W):
            dx = x + 0.5 - 20
            if coque(x, y):
                q.p(x, y, tom(GRIS, 0.78 - dx / 10 - (y - 5) / 10 + 0.18 * math.sin(math.atan2(y + 0.5 - 7.6, dx) * 3 + math.hypot(dx, y - 7) * 1.5)))
            elif cranio(x, y) and y < 17:
                q.p(x, y, tom(GRIS, cabelo_fios(0.7 - dx / 18 - (y - 9) / 30, x, y, dx, freq=1.3, inclina=-0.2, forca=0.15)))
    for i in range(9): q.p(15 + i, 9 - i // 2, 0xB0803E if i < 3 else 0x86582C)
    q.p(14, 9, 0x5E3A1C); q.p(24, 5, 0x5E3A1C)
    rosto = oval(20, 19.6, 6.0, 7.3, queixo=0.5)
    pintar_rosto(q, rosto, PELE)
    for y in range(12, 16):
        for x in range(W):
            if rosto(x, y) and y < 14 - (1 if abs(x + 0.5 - 20) < 3 else 0): q.p(x, y, tom(GRIS, 0.6 - (x - 14) / 30))
    for (x, y, c) in ((13, 18, PELE[2]), (13, 19, PELE[1]), (13, 20, PELE[1]), (27, 18, PELE[1]), (27, 19, PELE[0]), (27, 20, PELE[1])):
        q.p(x, y, c)
    # Rugas.
    for x in range(18, 23): q.p(x, 15, PELE[1])
    for x, y in ((16, 23), (16, 24), (24, 23), (24, 24), (15, 25), (25, 25), (18, 25), (22, 25)): q.p(x, y, PELE[1])
    # Óculos redondos de aro de latão, com os olhinhos e o brilho da vela na lente.
    def lente(ox, cima, baixo):
        for x in (ox - 1, ox, ox + 1): q.p(x, 16, cima); q.p(x, 20, baixo)
        for y in (17, 18, 19): q.p(ox - 2, y, cima if y < 19 else baixo); q.p(ox + 2, y, cima if y < 19 else baixo)
    lente(17, 0xC8962A, 0x8A6420); lente(23, 0xC8962A, 0x8A6420)
    q.p(20, 17, 0x8A6420)
    q.p(16, 18, 0x2A1A20); q.p(17, 18, 0x2A1A20); q.p(23, 18, 0x2A1A20); q.p(24, 18, 0x2A1A20)
    q.p(16, 19, PELE[1]); q.p(24, 19, PELE[1])
    q.p(18, 17, BRANCO); q.p(24, 17, BRANCO)
    # Uma sobrancelha erguida (a desconfiança) e a outra baixa.
    for x, y in ((15, 14), (16, 13), (17, 13), (18, 13)): q.p(x, y, GRIS[1])
    for x, y in ((22, 15), (23, 15), (24, 15)): q.p(x, y, GRIS[1])
    # Nariz, bochechas e a boca franzida, com o canto do sorriso escapando.
    q.p(21, 20, PELE[1]); q.p(21, 21, PELE[1]); q.p(20, 22, PELE[1])
    q.p(16, 22, 0xF0A0A0); q.p(24, 22, 0xF0A0A0)
    for x, y in ((19, 24), (20, 24), (21, 24), (22, 23)): q.p(x, y, 0xA05058)
    q.p(20, 25, PELE[1])
    return q


# =================================================================================================
# Diabolus, o Rei Demônio (Elian). Rosto magro e pálido, cabelo cinza comprido, a coroa de ferro
# negro com a pedra vermelha, olhos vermelhos e tristes, uma lágrima escura. Fundo: o eclipse.
# =================================================================================================

def diabolus():
    q = Quadro()
    CEU = [0x06030A, 0x12061A, 0x220A26, 0x3A0E2C]
    for y in range(H):
        for x in range(W): q.f(x, y, tom(CEU, 0.15 + y / 50, x, y, pontilhado=True))
    cx, cy = 20.0, 11.0
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            ang = math.atan2(y + 0.5 - cy, x + 0.5 - cx)
            raio = 0.6 + 0.4 * math.sin(ang * 9) * math.sin(ang * 4 + 1)
            if d < 10.5: q.f(x, y, 0x0A0610)
            elif d < 11.5: q.f(x, y, 0xFFE2A0)
            elif d < 12.8: q.f(x, y, 0xF0902E if bayer(x, y) < 0.8 else 0xFFE2A0)
            elif d < 14.5 + raio * 3: q.f(x, y, 0xA02A2A if bayer(x, y) < (14.5 + raio * 3 - d) / 3 else q.fundo[y][x])

    PELE = [0x3A2C40, 0x6E5C74, 0xA290A8, 0xD0C2D4]
    CINZA = [0x2E2A34, 0x5A5664, 0x8E8A9A, 0xC4C0CE]
    NEGRO = [0x08060E, 0x151124, 0x251E38, 0x3C3354, 0x6A6090]
    VINHO = [0x2A0A14, 0x4A1424, 0x6E2034, 0x983048, 0xC45064]
    COROA = [0x3A240C, 0x6E4A16, 0xA87A2A, 0xE0B050]

    # Cabelo comprido, atrás, caindo sobre os ombros.
    for y in range(8, H):
        for x in range(W):
            dx = x + 0.5 - 20
            meia = min(9.6, 6.8 + (y - 8) * 0.35)
            if abs(dx) <= meia and y < 37 - (abs(int(dx)) % 3):
                q.p(x, y, tom(CINZA, cabelo_fios(0.42 - (0.18 if dx > 0 else 0), x, y, dx, freq=1.9, inclina=0.08, forca=0.2)))
    # Armadura negra, gola alta e a capa vermelha por dentro.
    def armadura(x, y, dx, c):
        if abs(dx) >= 14: return tom(VINHO, 0.6 - (y - 30) / 16)
        if (x, y) in ((20, 31), (19, 32), (20, 32), (21, 32), (20, 33)): return 0xE03040 if (x, y) != (21, 32) else 0x8A1020
        return c
    ombros(q, NEGRO, topo=29, abre=2.6, base=10, brilho=0.7, func=armadura)
    for y in range(29, 33):                  # pontas das ombreiras
        for s in (-1, 1):
            q.p(20 + s * (9 + (32 - y)), y, NEGRO[3] if s < 0 else NEGRO[2])
    for y in range(24, 31):                  # gola alta
        for x in range(W):
            dx = x + 0.5 - 20
            if 2.6 <= abs(dx) <= 4.6 + (y - 24) * 0.4: q.p(x, y, tom(NEGRO, 0.75 - (y - 24) / 14 - (0.25 if dx > 0 else 0)))
    pescoco(q, PELE, 24, 30, meia=2.6)

    rosto = oval(20, 18.8, 5.9, 8.4, queixo=0.55)
    pintar_rosto(q, rosto, PELE)
    # Bochechas fundas.
    for y in range(20, 25):
        for x in range(W):
            n = rosto(x, y)
            if n and 0.42 <= abs(n[0]) <= 0.72: q.p(x, y, PELE[1] if n[0] < 0 else PELE[0])
    # Mechas da frente, repartidas no meio.
    for y in range(9, 30):
        for x in range(W):
            dx = x + 0.5 - 20
            frente = (y < 14 and abs(dx) <= 6.6 and not (abs(dx) < 1.5 + (y - 9) * 0.9 and y > 10)) or \
                     (y >= 14 and 4.8 + (y - 14) * 0.12 <= abs(dx) <= 6.8 + (y - 14) * 0.2)
            if frente:
                q.p(x, y, tom(CINZA, cabelo_fios(0.62 - (0.25 if dx > 0 else 0), x, y, dx, freq=2.1, inclina=0.1)))
    # A coroa: aro de ferro negro com cinco pontas e a pedra vermelha.
    for x in range(13, 28):
        dx = x + 0.5 - 20
        yb = 10 + int(round(abs(dx) * 0.12))
        q.p(x, yb, COROA[3] if dx < 0 else COROA[2]); q.p(x, yb + 1, COROA[1])
    for (x0, alto) in ((14, 3), (17, 5), (20, 7), (23, 5), (26, 3)):
        for i in range(alto):
            y = 9 - i
            q.p(x0, y, COROA[3] if (x0 < 20 or i == alto - 1) else COROA[2])
            if i < alto - 2: q.p(x0 + 1, y, COROA[1] if x0 < 20 else COROA[0])
    q.p(20, 10, 0xFF5A5A); q.p(21, 10, 0xC01A2A); q.p(20, 11, 0xC01A2A); q.p(21, 11, 0x6A0A1A)
    # Olhos vermelhos e cansados, com olheiras, e a lágrima escura.
    olho(q, 15, 17, -1, 0xE03040, 0x5A0A14, 'medio', cilio=0x14080E, branco=0xC8BCC8)
    olho(q, 22, 17, 1, 0xE03040, 0x5A0A14, 'medio', cilio=0x14080E, branco=0xC8BCC8)
    for x in (15, 16, 17, 22, 23, 24): q.p(x, 19, PELE[1])
    for y in range(19, 24): q.p(16, y, 0x3A1E44)
    sobrancelha(q, 15, 15, -1, CINZA[1], 'triste'); sobrancelha(q, 22, 15, 1, CINZA[1], 'triste')
    for y in range(18, 23): q.p(21, y, PELE[1])
    q.p(20, 23, PELE[1])
    for x, y in ((18, 26), (19, 25), (20, 25), (21, 25), (22, 26)): q.p(x, y, 0x2A1430)
    return q


# =================================================================================================
# Frei Anselmo: historiador distraído. Tonsura, óculos redondos, pena atrás da orelha, mancha de
# tinta na bochecha e a boca aberta no meio de uma explicação. Fundo: as estantes da biblioteca.
# =================================================================================================

def anselmo():
    q = Quadro()
    LIVROS = [0x6E2034, 0x24506A, 0x5A6A2A, 0x8A6A2A, 0x4A3A6A, 0x7A3A1E, 0x2E5A4A]
    for y in range(H):
        for x in range(W): q.f(x, y, 0x1A100A)
    for prat in (0, 13, 26):
        for x in range(W):
            q.f(x, prat + 11, 0x5E3A1C); q.f(x, prat + 12, 0x3A2210)
        x = 0; k = prat
        while x < W:
            larg = 1 + (k * 7) % 3
            alto = 7 + (k * 5) % 4
            cor = LIVROS[k % len(LIVROS)]
            claro = hexa(mistura(rgb(cor), (255, 230, 190), 0.3))
            sombra = hexa(mistura(rgb(cor), (10, 6, 4), 0.35))
            for xx in range(x, min(W, x + larg)):
                for y in range(prat + 11 - alto, prat + 11):
                    c = claro if y == prat + 11 - alto else cor
                    if y == prat + 13 - alto // 2 and larg > 1: c = 0xC8A050
                    if xx > 24 and bayer(xx, y) < (xx - 24) / 18: c = sombra      # a vela fica à esquerda
                    q.f(xx, y, c)
            x += larg + (1 if k % 4 == 3 else 0); k += 1

    PELE = [0x8A5040, 0xC88464, 0xECB08A, 0xFCD4B2]
    CABELO = [0x2E1A10, 0x5A3418, 0x885224, 0xB07636]
    HABITO = [0x22160E, 0x3C281A, 0x5A3E2E, 0x7A5842, 0x9E7C60]

    # A pena atrás da orelha, à direita do quadro.
    for i in range(10):
        x = 27 + i // 3; y = 21 - i
        q.p(x, y, 0xF4F0E6); q.p(x + 1, y, 0xC8C2B4 if i > 1 else 0x2A2030)
    q.p(27, 22, 0x2A2030)
    # Hábito marrom com o capuz dobrado no pescoço.
    ombros(q, HABITO, topo=29, abre=2.6, base=10, brilho=0.6)
    for y in range(26, 32):
        for x in range(W):
            dx = x + 0.5 - 20
            if abs(dx) <= 7.8 - abs(y - 28.5) * 0.5 and not (abs(dx) < 2.8 and y < 30):
                q.p(x, y, tom(HABITO, 0.85 - dx / 20 - (y - 26) / 16))
    pescoco(q, PELE, 24, 29, meia=2.8)
    # Cabeça redonda, com a tonsura: careca no alto e uma coroa de cabelo em volta.
    cranio = elipse(20, 16.5, 7.0, 8.4)
    for y in range(H):
        for x in range(W):
            if cranio(x, y):
                nx = (x + 0.5 - 20) / 7.0; ny = (y + 0.5 - 16.5) / 8.4
                luz = -0.6 * nx - 0.5 * ny + 0.45
                q.p(x, y, PELE[3] if luz > 0.95 else PELE[2] if luz > 0.3 else PELE[1])
    rosto = oval(20, 19.0, 6.8, 7.6, queixo=0.35)
    pintar_rosto(q, rosto, PELE)
    for y in range(10, 21):
        for x in range(W):
            dx = x + 0.5 - 20
            if cranio(x, y) and (abs(dx) >= 4.2 + max(0, 13 - y) * 0.8 or (y <= 12 and abs(dx) >= 3.0)) and (y < 14 or abs(dx) >= 6.0):
                q.p(x, y, tom(CABELO, cabelo_fios(0.6 - (0.25 if dx > 0 else 0), x, y, dx, freq=2.4, inclina=1.0)))
    q.p(17, 9, PELE[3]); q.p(18, 9, PELE[3])
    for (x, y, c) in ((12, 18, PELE[2]), (12, 19, PELE[1]), (12, 20, PELE[1]), (27, 18, PELE[1]), (27, 19, PELE[0]), (27, 20, PELE[1])):
        q.p(x, y, c)
    # Óculos redondos de ferro e os olhos animados, de sobrancelha alta.
    for ox in (17, 23):
        for y in range(15, 22):
            for x in range(ox - 3, ox + 3):
                d = math.hypot(x + 0.5 - (ox + 0.5), y + 0.5 - 18.5)
                if 2.0 <= d < 2.9: q.p(x, y, 0x3A3A44)
    q.p(20, 18, 0x3A3A44)
    q.p(16, 18, BRANCO); q.p(17, 18, 0x5A3418); q.p(23, 18, 0x5A3418); q.p(24, 18, BRANCO)
    q.p(17, 19, 0x2A1A10); q.p(23, 19, 0x2A1A10)
    q.p(16, 17, 0xDDEEFF); q.p(22, 17, 0xDDEEFF)
    sobrancelha(q, 15, 13, -1, CABELO[1], 'arco'); sobrancelha(q, 22, 13, 1, CABELO[1], 'arco')
    # Nariz redondo, mancha de tinta e a boca aberta: "Ó!"
    q.p(21, 21, PELE[1]); q.p(20, 22, PELE[1]); q.p(19, 21, PELE[3])
    q.p(15, 22, 0x2A3A6A); q.p(16, 23, 0x2A3A6A)
    for x, y, c in ((19, 24, 0x5A2028), (20, 24, 0x5A2028), (18, 25, 0x5A2028), (19, 25, 0x8A3040), (20, 25, 0x8A3040),
                    (21, 25, 0x5A2028), (19, 26, 0x5A2028), (20, 26, 0x5A2028)):
        q.p(x, y, c)
    return q


# =================================================================================================
# Elian, a alma, no Reino dos Mortos: rapaz de olhos cor de âmbar (os olhos da Cida), em tons de
# fantasma, que se desfaz na névoa embaixo. Contorno claro, como um brilho.
# =================================================================================================

def elian():
    q = Quadro()
    NEVOA = [0x060C10, 0x0C181E, 0x14262C, 0x1E3A3C, 0x2C524E]
    for y in range(H):
        for x in range(W):
            faixa = 0.18 * max(0.0, math.sin(y * 0.45 + math.sin(x * 0.2) * 1.5))
            q.f(x, y, tom(NEVOA, 0.12 + y / 60 + faixa, x, y, pontilhado=True))
    for x, y in ((5, 9), (34, 6), (36, 21), (3, 26), (9, 3), (30, 33)):
        q.f(x, y, 0x9CF6EC)
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): q.f(x + dx, y + dy, 0x3E8A86)

    PELE = [0x2E5660, 0x5E8C96, 0x96C4C6, 0xCCF0EC]
    CABELO = [0x10202A, 0x1E3642, 0x30525C, 0x4A7478]
    MANTO = [0x0C1C22, 0x163036, 0x22484C, 0x346866, 0x4A8A84]

    def manto(x, y, dx, c):
        if (x, y) in ((14, 31), (15, 31), (14, 32), (15, 32)): return 0xB8F0E8     # o broche
        return c
    ombros(q, MANTO, topo=29, abre=2.5, base=9, brilho=0.66, func=manto)
    pescoco(q, PELE, 24, 30, meia=2.8)
    rosto = oval(20, 18.6, 6.2, 7.9, queixo=0.55)
    pintar_rosto(q, rosto, PELE)
    for (x, y, c) in ((13, 17, PELE[2]), (13, 18, PELE[1]), (13, 19, PELE[1]), (27, 17, PELE[1]), (27, 18, PELE[0]), (27, 19, PELE[1])):
        q.p(x, y, c)
    # Cabelo bagunçado de viajante, com mechas na testa.
    for y in range(7, 22):
        for x in range(W):
            dx = x + 0.5 - 20
            topo = y <= 13 and abs(dx) <= 7.4 - max(0, 10 - y) * 1.1
            mechas = 13 < y <= 16 and abs(dx) <= 7.0 and math.sin(x * 1.3) > -0.1 - (y - 13) * 0.4 and not (abs(dx) < 5 and y > 14)
            lados = 13 <= y <= 21 and 5.6 <= abs(dx) <= 7.4
            if (topo or mechas or lados) and not (x in (13, 27) and 17 <= y <= 19):
                q.p(x, y, tom(CABELO, cabelo_fios(0.6 - (0.22 if dx > 0 else 0), x, y, dx, freq=1.8, inclina=0.6, forca=0.25)))
    for x, y in ((14, 6), (15, 6), (21, 6), (22, 5), (25, 7)): q.p(x, y, CABELO[2])
    # Os olhos da Cida: âmbar, vivos, no meio do fantasma.
    olho(q, 15, 17, -1, 0xF0B040, 0x8A5A10, 'medio', cilio=0x0A161C, branco=0xE6FFFA)
    olho(q, 22, 17, 1, 0xF0B040, 0x8A5A10, 'medio', cilio=0x0A161C, branco=0xE6FFFA)
    sobrancelha(q, 15, 15, -1, CABELO[1], 'triste'); sobrancelha(q, 22, 15, 1, CABELO[1], 'triste')
    q.p(21, 20, PELE[1]); q.p(21, 21, PELE[1]); q.p(20, 22, PELE[1])
    for x, y in ((18, 24), (19, 25), (20, 25), (21, 25), (22, 24)): q.p(x, y, 0x1E3A44)
    # Embaixo, ele se desfaz na névoa.
    for y in range(33, H):
        for x in range(W):
            if q.tem(x, y) and bayer(x, y) < (y - 32) / 8: q.tirar(x, y)
    return q


# =================================================================================================
# Tito: o irmão caçula, 9 anos. Cabelo espetado com redemoinho, curativo no nariz, sorriso banguela,
# suspensórios e a espada de pau no ombro. Fundo: o trigal de dia, com os vagalumes dourados.
# =================================================================================================

def tito():
    q = Quadro()
    CEU = [0x3A78C8, 0x5A9AE0, 0x86BCEE, 0xB8DCF8]
    for y in range(H):
        for x in range(W): q.f(x, y, tom(CEU, 0.1 + y / 30, x, y, pontilhado=True))
    for (cx, cy, rx, ry) in ((7, 6, 6, 2.2), (31, 4, 7, 2.0), (35, 7, 4, 1.6)):
        for y in range(H):
            for x in range(W):
                d = ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2
                if d < 1: q.f(x, y, 0xFFFFFF if y < cy else 0xE4F0FA)
    TRIGO = [0x7A5A1E, 0xB8903A, 0xE2C060, 0xF8E49A]
    for x in range(W):
        topo = 28 + (x * 7) % 3
        for y in range(topo, H):
            q.f(x, y, tom(TRIGO, 0.75 - (y - topo) / 16 + (0.15 if x % 2 else 0)))
        q.f(x, topo - 1, TRIGO[2] if x % 2 else TRIGO[3])
        if x % 3 == 0: q.f(x, topo - 2, TRIGO[2])
    # Os vagalumes dourados (os olhos da Deusa).
    for x, y in ((5, 16), (35, 13), (33, 24), (8, 25)):
        q.f(x, y, 0xFFF6B0)
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): q.f(x + dx, y + dy, 0xF0B030)

    PELE = [0x8A5038, 0xC8865E, 0xECB488, 0xFFD8B0]
    CABELO = [0x2E1A10, 0x5A3418, 0x885224, 0xB07636]
    CAMISA = [0x8A7A60, 0xB4A486, 0xDCCDAE, 0xF4ECD6]
    MADEIRA = [0x3A2210, 0x5E3A1C, 0x86582C, 0xB0803E, 0xD0A462]

    # A espada de pau, apoiada no ombro.
    for i in range(26):
        x = 26 + int(round(i * 0.42)); y = 35 - i
        q.p(x, y, MADEIRA[3] if i < 20 else MADEIRA[4]); q.p(x + 1, y, MADEIRA[2])
    for x in range(26, 34): q.p(x, 29 - (x - 26) // 4, MADEIRA[1])
    def roupa(x, y, dx, c):
        if abs(abs(dx) - 4.2) < 0.8 and y >= 29: return 0x5E3C24 if y % 3 else 0xC8922A
        return c
    ombros(q, CAMISA, topo=30, abre=2.2, base=8.0, brilho=0.7, func=roupa)
    pescoco(q, PELE, 25, 31, meia=2.6)
    rosto = oval(20, 20.0, 6.8, 7.2, queixo=0.35, corte=0.25)
    pintar_rosto(q, rosto, PELE)
    for (x, y, c) in ((12, 19, PELE[2]), (12, 20, PELE[1]), (12, 21, PELE[1]), (28, 19, PELE[1]), (28, 20, PELE[0]), (28, 21, PELE[1])):
        q.p(x, y, c)
    # Cabelo espetado, com o redemoinho em pé.
    for y in range(7, 18):
        for x in range(W):
            dx = x + 0.5 - 20
            topo = y <= 15 - (1 if x % 3 == 0 else 0) and abs(dx) <= 7.8 - max(0, 11 - y) * 1.2
            if topo and not (y >= 14 and abs(dx) < 5.5 - (x % 2)):
                q.p(x, y, tom(CABELO, cabelo_fios(0.6 - (0.22 if dx > 0 else 0), x, y, dx, freq=2.2, inclina=0.7, forca=0.25)))
    for x, y in ((21, 6), (21, 5), (22, 4), (23, 4), (13, 9), (27, 9), (16, 7), (25, 7)): q.p(x, y, CABELO[2])
    # Olhos grandes e brilhando, sobrancelhas lá em cima.
    olho(q, 15, 18, -1, 0x885224, 0x3A1E10, 'grande', pele=PELE[2])
    olho(q, 22, 18, 1, 0x885224, 0x3A1E10, 'grande', pele=PELE[2])
    q.p(16, 19, BRANCO); q.p(23, 19, BRANCO)
    sobrancelha(q, 15, 16, -1, CABELO[1], 'arco'); sobrancelha(q, 22, 16, 1, CABELO[1], 'arco')
    # Curativo no nariz, sardas e o sorriso banguela.
    for x in (19, 20, 21): q.p(x, 21, 0xF0D8A8)
    q.p(20, 21, 0xD8BC88)
    for x, y in ((16, 22), (17, 23), (24, 22), (23, 23)): q.p(x, y, 0xC87A58)
    for x, y, c in ((17, 24, 0x5A2028), (18, 25, BRANCO), (19, 25, BRANCO), (20, 25, 0x5A2028), (21, 25, BRANCO),
                    (22, 25, BRANCO), (23, 24, 0x5A2028), (18, 26, 0x8A3040), (19, 26, 0xD86070), (20, 26, 0xD86070),
                    (21, 26, 0xD86070), (22, 26, 0x8A3040)):
        q.p(x, y, c)
    return q


# =================================================================================================
# Sir Leonel, Cavaleiro da Aurora: nobre de Valcoroa, cabelo dourado penteado para trás, olhos azuis
# de gelo, sorriso de quem já venceu e armadura dourada. Fundo: o sol da Igreja num estandarte azul.
# =================================================================================================

def leonel():
    q = Quadro()
    AZUL = [0x0A1236, 0x101C4C, 0x1A2C6A, 0x26408A]
    cx, cy = 20.0, 15.0
    for y in range(H):
        for x in range(W):
            ang = math.atan2(y + 0.5 - cy, x + 0.5 - cx)
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            raio = math.sin(ang * 12) > 0.2
            v = 0.3 + (0.35 if raio else 0) - d / 60
            c = tom(AZUL, v, x, y, pontilhado=True)
            if 13.0 <= d < 14.4: c = 0xF0C434 if (x + y) % 2 or y < cy else 0xB8861C
            elif 14.4 <= d < 15.2: c = 0x6E4A0E
            q.f(x, y, c)

    PELE = [0x8A5444, 0xC89078, 0xECBCA0, 0xFFE2CC]
    LOURO = [0x6E4A16, 0xB08030, 0xE0B850, 0xFFE48A]
    DOURADO = [0x4E3A1C, 0x8A6A30, 0xC8A050, 0xF0D890, 0xFFF6D0]
    CAPA = [0x5A5872, 0x8E90AC, 0xC0C4DA, 0xE6EAF6]

    def armadura(x, y, dx, c):
        if abs(dx) >= 13.5: return tom(CAPA, 0.7 - (y - 30) / 14)
        ombreira = abs(dx) >= 6.5
        if ombreira:
            v = 0.85 - (y - 29) / 12 - (abs(dx) - 6.5) / 16 - (0.25 if dx > 0 else 0)
            if y in (31, 32) and abs(abs(dx) - 10) < 2: return DOURADO[4] if dx < 0 else DOURADO[3]
            return tom(DOURADO, v)
        if (x, y) in ((20, 33), (19, 34), (20, 34), (21, 34), (20, 35)): return 0xFFF6D0
        return tom(DOURADO, 0.6 - (y - 29) / 14 - (0.2 if dx > 0 else 0))
    ombros(q, DOURADO, topo=29, abre=2.6, base=9.5, func=armadura)
    for y in range(26, 30):                  # gorjal
        for x in range(W):
            dx = x + 0.5 - 20
            if abs(dx) <= 4.4: q.p(x, y, tom(DOURADO, 0.8 - (y - 26) / 10 - (0.3 if dx > 1 else 0)))
    pescoco(q, PELE, 24, 26, meia=2.6)
    rosto = oval(20, 18.6, 6.1, 8.0, queixo=0.5)
    pintar_rosto(q, rosto, PELE)
    for (x, y, c) in ((13, 17, PELE[2]), (13, 18, PELE[1]), (13, 19, PELE[1]), (27, 17, PELE[1]), (27, 18, PELE[0]), (27, 19, PELE[1])):
        q.p(x, y, c)
    # Cabelo dourado, penteado para trás, com uma onda e a risca do lado.
    for y in range(6, 22):
        for x in range(W):
            dx = x + 0.5 - 20
            topo = y <= 12 and abs(dx) <= 7.4 - max(0, 9 - y) * 1.2 and not (y == 12 and -2 < dx < 4)
            onda = y in (12, 13) and -6.5 <= dx <= -2 + (13 - y)
            nuca = 12 <= y <= 21 and 5.6 <= abs(dx) <= 7.6 and not (x in (13, 27) and 17 <= y <= 19)
            if topo or onda or nuca:
                q.p(x, y, tom(LOURO, cabelo_fios(0.66 - (0.25 if dx > 0 else 0), x, y, dx, freq=1.5, inclina=-0.5, forca=0.22)))
    for x, y in ((16, 8), (17, 9), (18, 9)): q.p(x, y, LOURO[0])                       # a risca
    # Olhos azuis de gelo, sobrancelhas de quem desdenha.
    olho(q, 15, 17, -1, 0x6AA8E0, 0x2A5A9A, 'medio')
    olho(q, 22, 17, 1, 0x6AA8E0, 0x2A5A9A, 'medio')
    sobrancelha(q, 15, 15, -1, LOURO[1], 'brava'); sobrancelha(q, 22, 14, 1, LOURO[1], 'reta')
    for y in range(18, 22): q.p(21, y, PELE[1])
    q.p(20, 22, PELE[1])
    for x, y in ((18, 24), (19, 24), (20, 24), (21, 24), (22, 23)): q.p(x, y, 0x8A3A40)
    q.p(20, 26, PELE[1]); q.p(21, 26, PELE[1])                                         # queixo marcado
    return q


RETRATOS = {
    'PIARO': (piaro, 'Piaro, 70 anos: careca, bigodão branco, cicatriz na sobrancelha e o cajado; o morro no fim da tarde.'),
    'CLARA': (clara, 'Clara: capuz do templo, franja e trança cor de cobre, olhos verdes e sardas; a rosácea do vitral.'),
    'DARIO': (dario, 'Dario: cabelo raspado dos lados, cicatriz no nariz, sorriso de deboche e o machado; o céu dos Campos Escarlates.'),
    'BIA': (bia, 'Bia Mão-Leve: capuz verde-mar, uma piscadela e a moeda no ar; os telhados de Valcoroa à noite.'),
    'FARTURA': (fartura, 'Dona Fartura rindo alto: lenço de bolinhas, argolas e a frigideira; a carroça-taverna Panela Feliz.'),
    'VO_CIDA': (vo_cida, 'Vó Cida: coque branco, óculos redondos e uma sobrancelha erguida; na parede, o retrato de Elian e a vela.'),
    'DIABOLUS': (diabolus, 'Diabolus, o Rei Demônio: a coroa de ferro negro, olhos vermelhos e uma lágrima escura; o eclipse.'),
    'ANSELMO': (anselmo, 'Frei Anselmo: tonsura, óculos, pena atrás da orelha e tinta na bochecha; as estantes da biblioteca.'),
    'ELIAN': (elian, 'Elian, a alma: tons de fantasma, os olhos âmbar da Cida e o corpo que vira névoa; o Reino dos Mortos.'),
    'TITO': (tito, 'Tito, 9 anos: redemoinho, curativo no nariz, sorriso banguela e a espada de pau; o trigal com os vagalumes.'),
    'LEONEL': (leonel, 'Sir Leonel, Cavaleiro da Aurora: cabelo dourado, olhos de gelo e armadura dourada; o sol da Igreja.'),
}

# O contorno de cada retrato: escuro, menos o da alma de Elian, que brilha.
CONTORNOS = {'ELIAN': 0x4AB8AE}


def imagem(nome):
    return RETRATOS[nome][0]().compor(CONTORNOS.get(nome, CONTORNO))


def previa(nomes=None, zoom=6, arq='retratos40.png'):
    nomes = nomes or list(RETRATOS)
    folha = Image.new('RGB', (len(nomes) * (W * zoom + 8) + 8, H * zoom + 16), (40, 40, 48))
    for i, n in enumerate(nomes):
        img = imagem(n)
        for y in range(H):
            for x in range(W):
                c = rgb(img[y][x])
                for yy in range(zoom):
                    for xx in range(zoom): folha.putpixel((8 + i * (W * zoom + 8) + x * zoom + xx, 8 + y * zoom + yy), c)
    caminho = caminho_previa(arq)
    folha.save(caminho)
    return caminho


if __name__ == '__main__':
    print(previa(sys.argv[1:] or None))
