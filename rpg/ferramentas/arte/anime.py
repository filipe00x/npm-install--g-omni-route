"""Ferramentas dos retratos em estilo anime (64×64).

O retrato é montado em peças, como numa folha de animação: o fundo, as mechas de trás do cabelo,
o corpo, o pescoço, o rosto, os olhos e as mechas da frente. Cada peça é pintada por cima das
anteriores e pertence a um material (pele, cabelo, roupa...).

A luz vem de cima, à esquerda. O sombreado é em chapadas (cel shading): duas ou três cores por
material, com a borda da sombra bem marcada, sem degradê. No fim (compor), cada peça ganha uma
linha da cor escura do seu material onde encosta numa peça de baixo, e a figura inteira ganha um
contorno por fora. É isso que dá o traço de anime: o cabelo desenhado por cima do rosto, a gola
por cima do pescoço, cada um com a sua linha.
"""
import math

W = H = 64

BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def bayer(x, y):
    return (BAYER[y % 4][x % 4] + 0.5) / 16


def rgb(c):
    return (c >> 16) & 255, (c >> 8) & 255, c & 255


def hexa(r, g, b):
    return (max(0, min(255, int(round(r)))) << 16) | (max(0, min(255, int(round(g)))) << 8) | max(0, min(255, int(round(b))))


def mistura(a, b, t):
    ra, ga, ba = rgb(a)
    rb, gb, bb = rgb(b)
    return hexa(ra + (rb - ra) * t, ga + (gb - ga) * t, ba + (bb - ba) * t)


def tom(rampa, v, x=0, y=0, pontilhado=True):
    """Cor da rampa (do escuro ao claro) para o valor v em 0..1, com pontilhado Bayer entre as
    cores (para fundos e degradês; a figura usa chapadas)."""
    v = max(0.0, min(0.9999, v)) * (len(rampa) - 1)
    i = int(v)
    if i >= len(rampa) - 1:
        return rampa[-1]
    f = v - i
    if pontilhado:
        return rampa[i + 1] if f > bayer(x, y) else rampa[i]
    return rampa[i + 1] if f >= 0.5 else rampa[i]


# ---------------------------------------------------------------- formas


def poligono(pts):
    """Os pixels cujo centro fica dentro do polígono (regra par-ímpar)."""
    ys = [p[1] for p in pts]
    y0, y1 = int(math.floor(min(ys))), int(math.ceil(max(ys)))
    n = len(pts)
    saida = set()
    for y in range(y0, y1 + 1):
        yc = y + 0.5
        xs = []
        for i in range(n):
            (xa, ya), (xb, yb) = pts[i], pts[(i + 1) % n]
            if (ya <= yc < yb) or (yb <= yc < ya):
                xs.append(xa + (yc - ya) * (xb - xa) / (yb - ya))
        xs.sort()
        for k in range(0, len(xs) - 1, 2):
            for x in range(int(math.ceil(xs[k] - 0.5)), int(math.floor(xs[k + 1] - 0.5)) + 1):
                saida.add((x, y))
    return saida


def elipse(cx, cy, rx, ry):
    saida = set()
    for y in range(int(cy - ry - 1), int(cy + ry + 2)):
        for x in range(int(cx - rx - 1), int(cx + rx + 2)):
            if ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1:
                saida.add((x, y))
    return saida


def bezier(p0, p1, p2, n=12):
    """Curva de 3 pontos (quadrática), com n+1 pontos."""
    pts = []
    for i in range(n + 1):
        t = i / n
        a, b, c = (1 - t) ** 2, 2 * (1 - t) * t, t * t
        pts.append((a * p0[0] + b * p1[0] + c * p2[0], a * p0[1] + b * p1[1] + c * p2[1]))
    return pts


def bezier3(p0, p1, p2, p3, n=16):
    pts = []
    for i in range(n + 1):
        t = i / n
        a, b, c, d = (1 - t) ** 3, 3 * (1 - t) ** 2 * t, 3 * (1 - t) * t * t, t ** 3
        pts.append((a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1]))
    return pts


def mecha(raiz, ponta, largura, curva=0.0, n=14, bojo=0.6):
    """Uma mecha de cabelo (ou um espinho, uma chama): larga na raiz e fina na ponta, curvada.
    curva desloca o meio da mecha para o lado (em pixels, positivo para a direita de quem vai da
    raiz à ponta). bojo é o quanto a mecha engorda no meio."""
    (rx, ry), (tx, ty) = raiz, ponta
    dx, dy = tx - rx, ty - ry
    comp = math.hypot(dx, dy) or 1
    nx, ny = -dy / comp, dx / comp  # à direita de quem vai da raiz à ponta
    mx, my = rx + dx * 0.5 - nx * curva, ry + dy * 0.5 - ny * curva
    a = (rx + nx * largura, ry + ny * largura)
    b = (rx - nx * largura, ry - ny * largura)
    ca = (mx + nx * largura * bojo, my + ny * largura * bojo)
    cb = (mx - nx * largura * bojo, my - ny * largura * bojo)
    return bezier(a, ca, ponta, n) + list(reversed(bezier(b, cb, ponta, n)))[1:]


def linha_grossa(pts, espessura=1.0):
    """Os pixels de uma linha (polilinha) com a espessura dada."""
    saida = set()
    r = espessura / 2
    for (xa, ya), (xb, yb) in zip(pts, pts[1:]):
        passos = int(max(abs(xb - xa), abs(yb - ya)) * 2) + 1
        for i in range(passos + 1):
            t = i / passos
            x, y = xa + (xb - xa) * t, ya + (yb - ya) * t
            if espessura <= 1:
                saida.add((int(math.floor(x)), int(math.floor(y))))
            else:
                for yy in range(int(y - r - 1), int(y + r + 2)):
                    for xx in range(int(x - r - 1), int(x + r + 2)):
                        if (xx + 0.5 - x) ** 2 + (yy + 0.5 - y) ** 2 <= r * r:
                            saida.add((xx, yy))
    return saida


def deslocar(pts, dx, dy):
    return [(x + dx, y + dy) for x, y in pts]


def espelhar_x(pts, eixo):
    return [(2 * eixo - x, y) for x, y in pts]


# ---------------------------------------------------------------- o retrato


class Peca:
    def __init__(self, ident, linha, entre_si, contorno, material, linha_mesmo=None, cor_contorno=None):
        self.id = ident
        self.cor_contorno = cor_contorno  # o contorno de fora desta peça, se não for o da figura
        self.linha = linha          # cor da linha onde encosta numa peça de baixo (None: sem linha)
        self.entre_si = entre_si    # se a linha aparece também contra peças do mesmo material
        self.linha_mesmo = linha_mesmo if linha_mesmo is not None else linha  # a linha entre mechas, mais clara
        self.contorno = contorno    # se a peça faz parte da silhueta (ganha contorno por fora)
        self.material = material


class Retrato:
    def __init__(self, largura=W, altura=H):
        self.w, self.h = largura, altura
        self.fundo = [[0] * largura for _ in range(altura)]
        self.cor = {}
        self.dono = {}
        self.pecas = []

    def dentro(self, x, y):
        return 0 <= x < self.w and 0 <= y < self.h

    # fundo
    def fundo_por(self, func):
        for y in range(self.h):
            for x in range(self.w):
                c = func(x, y)
                if c is not None:
                    self.fundo[y][x] = c

    def f(self, x, y, c):
        if self.dentro(x, y):
            self.fundo[y][x] = c

    def f_pixels(self, pixels, cor):
        for x, y in pixels:
            if self.dentro(x, y):
                c = cor(x, y) if callable(cor) else cor
                if c is not None:
                    self.fundo[y][x] = c

    # figura
    def peca(self, material, linha=None, entre_si=False, contorno=True, linha_mesmo=None, cor_contorno=None):
        p = Peca(len(self.pecas), linha, entre_si, contorno, material, linha_mesmo, cor_contorno)
        self.pecas.append(p)
        return p

    def pintar(self, peca, pixels, cor):
        for x, y in pixels:
            if not self.dentro(x, y):
                continue
            c = cor(x, y) if callable(cor) else cor
            if c is None:
                continue
            self.cor[(x, y)] = c
            self.dono[(x, y)] = peca.id

    def recolorir(self, pixels, cor, so_de=None):
        """Troca a cor de pixels já pintados, sem mudar de peça (sombras e brilhos)."""
        for x, y in pixels:
            if (x, y) not in self.cor:
                continue
            if so_de is not None and self.pecas[self.dono[(x, y)]] not in so_de:
                continue
            c = cor(x, y) if callable(cor) else cor
            if c is not None:
                self.cor[(x, y)] = c

    def de(self, *pecas):
        """Os pixels que hoje são das peças dadas."""
        ids = {p.id for p in pecas}
        return {xy for xy, d in self.dono.items() if d in ids}

    def material_em(self, x, y):
        d = self.dono.get((x, y))
        return None if d is None else self.pecas[d].material

    def sombra_projetada(self, alvos, fontes, dx, dy, cor):
        """O que está nas peças fontes faz sombra nas peças alvo, deslocada (dx, dy) para longe da
        luz. cor(x, y, cor_atual) dá a cor da sombra."""
        ids_f = {p.id for p in fontes}
        for (x, y) in list(self.de(*alvos)):
            d = self.dono.get((x - dx, y - dy))
            if d is not None and d in ids_f:
                self.cor[(x, y)] = cor(x, y, self.cor[(x, y)])

    def borda_de_luz(self, pecas, cor, lados=((1, 0),), largura=1):
        """Luz de recorte (rim light): os pixels das peças que encostam no fundo pelos lados dados."""
        ids = {p.id for p in pecas}
        alvo = []
        for (x, y), d in self.dono.items():
            if d not in ids:
                continue
            for lx, ly in lados:
                if any(self.dentro(x + lx * k, y + ly * k) and (x + lx * k, y + ly * k) not in self.dono
                       for k in range(1, largura + 1)):
                    alvo.append((x, y))
                    break
        for x, y in alvo:
            self.cor[(x, y)] = cor(x, y, self.cor[(x, y)]) if callable(cor) else cor

    def compor(self, contorno=0x140E1C, sem_contorno_em=None):
        img = [linha[:] for linha in self.fundo]
        for (x, y), c in self.cor.items():
            img[y][x] = c
        for (x, y), d in self.dono.items():
            p = self.pecas[d]
            if p.linha is None:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                q = self.dono.get((x + dx, y + dy))
                if q is None or q >= d:
                    continue
                pq = self.pecas[q]
                if pq.material != p.material:
                    img[y][x] = p.linha
                    break
                if p.entre_si:
                    img[y][x] = p.linha_mesmo
                    break
        silhueta = {xy for xy, d in self.dono.items() if self.pecas[d].contorno}
        for y in range(self.h):
            for x in range(self.w):
                if (x, y) in self.dono:
                    continue
                if sem_contorno_em and sem_contorno_em(x, y):
                    continue
                vizinhas = [self.dono[(x + dx, y + dy)] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
                            if (x + dx, y + dy) in silhueta]
                if vizinhas:
                    cc = self.pecas[max(vizinhas)].cor_contorno
                    img[y][x] = contorno if cc is None else cc
        return img


# ---------------------------------------------------------------- volume e luz

LUZ = (-0.56, -0.62, 0.55)  # de cima, à esquerda, um pouco de frente


def unitario(v):
    m = math.sqrt(sum(c * c for c in v)) or 1.0
    return tuple(c / m for c in v)


def tubo(caminho, raio, passo=0.2):
    """Um tubo (chifre, cajado, mecha grossa) ao longo de uma polilinha. raio é (r0, r1), do
    começo ao fim, ou uma função de t. Devolve {(x, y): (t, s, nx, ny)}: t vai de 0 a 1 ao longo
    do tubo, s de -1 a 1 de um lado ao outro (positivo à direita de quem anda no caminho) e
    (nx, ny) é essa direita. Onde o tubo cruza consigo mesmo, a parte do fim fica por cima."""
    if not callable(raio):
        r0, r1 = raio
        raio = (lambda t, r0=r0, r1=r1: r0 + (r1 - r0) * t)
    segs, total = [], 0.0
    for a, b in zip(caminho, caminho[1:]):
        comp = math.hypot(b[0] - a[0], b[1] - a[1])
        if comp > 1e-9:
            segs.append((a, b, total, comp))
            total += comp
    saida = {}
    n = max(1, int(total / passo))
    k = 0
    for i in range(n + 1):
        d = total * i / n
        while k < len(segs) - 1 and segs[k][2] + segs[k][3] < d:
            k += 1
        a, b, d0, comp = segs[k]
        u = min(1.0, max(0.0, (d - d0) / comp))
        cx, cy = a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u
        dx, dy = (b[0] - a[0]) / comp, (b[1] - a[1]) / comp
        nx, ny = -dy, dx
        t = d / total
        rr = raio(t)
        for y in range(int(math.floor(cy - rr - 1)), int(math.ceil(cy + rr + 1)) + 1):
            for x in range(int(math.floor(cx - rr - 1)), int(math.ceil(cx + rr + 1)) + 1):
                px, py = x + 0.5 - cx, y + 0.5 - cy
                lon, lat = px * dx + py * dy, px * nx + py * ny
                if lon * lon + lat * lat > rr * rr:
                    continue
                ant = saida.get((x, y))
                if ant is None or t - ant[0] > 0.15 or abs(lon) < ant[4]:
                    saida[(x, y)] = (t, max(-1.0, min(1.0, lat / rr)), nx, ny, abs(lon))
    return {xy: v[:4] for xy, v in saida.items()}


def normais_do_tubo(t_s):
    """As normais de um tubo (a seção é um círculo)."""
    saida = {}
    for xy, (t, s, nx, ny) in t_s.items():
        z = math.sqrt(max(0.0, 1 - s * s))
        saida[xy] = (nx * s, ny * s, z)
    return saida


def inflar(pixels, raio=4.0):
    """Normais de uma forma inflada como uma almofada: chata no meio e arredondada até a borda,
    num raio dado. Dá volume a manto, pelo, armadura, barba."""
    pix = set(pixels)
    borda = [(x, y) for (x, y) in pix
             if any((x + dx, y + dy) not in pix for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    alt = {}
    for (x, y) in pix:
        d = (min(math.hypot(x - bx, y - by) for bx, by in borda) + 0.5) if borda else raio
        q = min(d, raio) / raio
        alt[(x, y)] = raio * math.sqrt(max(0.0, 1 - (1 - q) ** 2))
    normais = {}
    for (x, y) in pix:
        hx = (alt.get((x + 1, y), 0.0) - alt.get((x - 1, y), 0.0)) / 2
        hy = (alt.get((x, y + 1), 0.0) - alt.get((x, y - 1), 0.0)) / 2
        normais[(x, y)] = unitario((-hx, -hy, 1.0))
    return normais


def faixa(v, limiares):
    """Em qual faixa da rampa cai o valor v (quantos limiares ele passou)."""
    return sum(1 for l in limiares if v >= l)


def sombrear(r, normais, rampa, limiares, luz=LUZ, ajuste=None, so_de=None):
    """Pinta por chapadas de luz: para cada pixel, a luz (produto da normal com a direção da luz,
    mais o ajuste(x, y), se houver) escolhe a cor da rampa (do escuro ao claro)."""
    L = unitario(luz)
    ids = None if so_de is None else {p.id for p in so_de}
    for (x, y), n in normais.items():
        if (x, y) not in r.cor:
            continue
        if ids is not None and r.dono[(x, y)] not in ids:
            continue
        v = n[0] * L[0] + n[1] * L[1] + n[2] * L[2]
        if ajuste:
            v += ajuste(x, y)
        r.cor[(x, y)] = rampa[min(len(rampa) - 1, faixa(v, limiares))]


def halo(r, fontes, cores, no_fundo=True, na_figura=True, so_de=None):
    """Brilho em volta dos pixels fontes (olhos em brasa, lava, gemas): os vizinhos a distância 1
    ganham cores[0], a distância 2, cores[1]... cada cor pode ser uma função (x, y, cor_atual)."""
    fontes = set(fontes)
    ids = None if so_de is None else {p.id for p in so_de}
    alcance = len(cores)
    feitos = set(fontes)
    borda = set(fontes)
    for k in range(alcance):
        nova = set()
        for (x, y) in borda:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1)):
                q = (x + dx, y + dy)
                if q in feitos or not r.dentro(*q):
                    continue
                if k > 0 and dx != 0 and dy != 0:
                    continue
                nova.add(q)
        for (x, y) in nova:
            feitos.add((x, y))
            c = cores[k]
            if (x, y) in r.cor:
                if not na_figura or (ids is not None and r.dono[(x, y)] not in ids):
                    continue
                r.cor[(x, y)] = c(x, y, r.cor[(x, y)]) if callable(c) else c
            elif no_fundo:
                r.fundo[y][x] = c(x, y, r.fundo[y][x]) if callable(c) else c
        borda = nova


def rachaduras(sementes, regiao, rnd, passos=(6, 12), ramo=0.18, jitter=0.55):
    """Rachaduras finas e tortas (lava, pedra, gelo): cada semente é (x, y, ângulo); a rachadura
    anda um pixel por vez, torcendo um pouco, e às vezes se divide. Fica dentro da região."""
    saida = set()
    pilha = [(x, y, a, rnd.randint(*passos)) for x, y, a in sementes]
    while pilha:
        x, y, a, n = pilha.pop()
        for _ in range(n):
            a += rnd.uniform(-jitter, jitter)
            x, y = x + math.cos(a), y + math.sin(a)
            p = (int(math.floor(x)), int(math.floor(y)))
            if p not in regiao:
                break
            saida.add(p)
            if rnd.random() < ramo:
                pilha.append((x, y, a + rnd.choice((-1, 1)) * rnd.uniform(0.6, 1.1), max(2, n // 2)))
    return saida


# ---------------------------------------------------------------- desenhos prontos


def desenho(r, peca, x0, y0, linhas, cores, espelhar=False):
    """Pinta um desenho em texto (olho, boca, brinco...). '.' não pinta."""
    larg = max(len(l) for l in linhas)
    for j, l in enumerate(linhas):
        for i, ch in enumerate(l):
            if ch == '.' or ch == ' ':
                continue
            x = x0 + (larg - 1 - i if espelhar else i)
            r.pintar(peca, [(x, y0 + j)], cores[ch])


def mecha_sombreada(r, peca, raiz, ponta, largura, curva, rampa, luz=(-0.7, -0.7), brilho=None,
                    sombra_lado=0.45, bojo=0.6):
    """Mecha em chapadas: a mecha inteira na cor de sombra, um miolo deslocado para a luz na cor
    base e, se pedir, um risco de brilho perto da raiz. rampa: [sombra, base, luz, brilho]."""
    pts = mecha(raiz, ponta, largura, curva, bojo=bojo)
    r.pintar(peca, poligono(pts), rampa[0])
    ox, oy = luz[0] * largura * sombra_lado, luz[1] * largura * sombra_lado
    miolo = mecha((raiz[0] + ox, raiz[1] + oy), (ponta[0] + ox * 0.5, ponta[1] + oy * 0.5), largura * 0.62, curva, bojo=bojo)
    pix = poligono(miolo) & poligono(pts)
    r.pintar(peca, pix, rampa[1])
    if brilho:
        t0, t1 = brilho
        (rx, ry), (tx, ty) = raiz, ponta
        a = (rx + (tx - rx) * t0 + ox * 0.8, ry + (ty - ry) * t0 + oy * 0.8)
        b = (rx + (tx - rx) * t1 + ox * 0.8, ry + (ty - ry) * t1 + oy * 0.8)
        risco = mecha(a, b, max(0.7, largura * 0.28), curva * (t1 - t0))
        r.pintar(peca, poligono(risco) & poligono(pts), rampa[3] if len(rampa) > 3 else rampa[2])
    return pts


def degrade_vertical(cores, y0, y1):
    """Função de fundo: degradê pontilhado de cima (y0) para baixo (y1)."""
    def f(x, y):
        return tom(cores, (y - y0) / max(1, (y1 - y0)), x, y)
    return f


def raios(cx, cy, n, largura_ang, giro=0.0):
    """Função (x, y) -> bool: se o ponto está num dos n raios que saem de (cx, cy)."""
    def f(x, y):
        a = math.atan2(y + 0.5 - cy, x + 0.5 - cx) + giro
        k = (a / (2 * math.pi) * n) % 1
        return k < largura_ang
    return f


def salvar(img, arq, zoom=1):
    from PIL import Image
    h, w = len(img), len(img[0])
    im = Image.new('RGB', (w * zoom, h * zoom))
    px = im.load()
    for y in range(h):
        for x in range(w):
            c = rgb(img[y][x])
            for yy in range(zoom):
                for xx in range(zoom):
                    px[x * zoom + xx, y * zoom + yy] = c
    im.save(arq)


def contar_cores(img):
    return len({c for linha in img for c in linha})
