"""Figuras de corpo inteiro 128x128, no estilo de fantasia sombria: silhueta alta e marcante, chifres,
máscaras e coroas, capas rasgadas, poucas cores por material e brilho mágico. Demônio tem cara de
demônio: nada de auréola, sol ou luz dourada de templo neles.

Não há contorno preto por fora: cada peça escurece a própria borda com o tom mais escuro do seu
material, e a figura se destaca do fundo claro pelo valor e pela cor. O sombreado é em chapadas, com a
luz vindo de cima, à esquerda.

Rode na pasta rpg/:
  python3 ferramentas/arte/figuras.py [NOMES]   gera a prévia em ferramentas/arte/previas
  python3 ferramentas/arte/figuras.py --folha   gera cada figura e a folha da hierarquia em build/figuras
"""
import os, sys, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from anime import (Retrato, poligono, elipse, mecha, linha_grossa, desenho, tom, mistura, bayer, rgb, raios,
                   contar_cores, tubo, normais_do_tubo, inflar, sombrear, halo, rachaduras, espelhar_x)
from retratos import curva

S = 128
C = 64
LUZ = (-0.5, -0.55, 0.67)


# ---------------------------------------------------------------- ajudas

def sim(metade, eixo=C):
    """Polígono simétrico a partir da metade esquerda, do ponto de cima no eixo ao de baixo no eixo."""
    return list(metade) + list(reversed(espelhar_x(metade, eixo)))[1:-1]


def esp(pts, eixo=C):
    return espelhar_x(pts, eixo)


def pol(r, peca, pts, cor, dentro=None):
    pix = set(pts) if isinstance(pts, set) else poligono(pts)
    if dentro is not None:
        pix &= dentro
    r.pintar(peca, pix, cor)
    return pix


def tinge(r, alvo, cor, pecas=None, dentro=None):
    pix = poligono(alvo) if isinstance(alvo, list) else set(alvo)
    if dentro is not None:
        pix &= dentro
    r.recolorir(pix, cor, so_de=pecas)
    return pix


def risco(r, pts, cor, pecas=None, larg=1.0):
    pix = linha_grossa(pts, larg)
    r.recolorir(pix, cor, so_de=pecas)
    return pix


def volume(r, peca, pix, rampa, raio=5.0, limiares=None, luz=LUZ):
    """Sombreia a forma em chapadas, como uma almofada sob a luz."""
    n = len(rampa)
    limiares = limiares or [0.15 + 0.75 * k / (n - 1) for k in range(n - 1)]
    sombrear(r, inflar(pix, raio), rampa, limiares, luz=luz, so_de=[peca])


def tubo_pintado(r, peca, caminho, raio, rampa, limiares=None, luz=LUZ):
    px = tubo(caminho, raio)
    r.pintar(peca, px, rampa[len(rampa) // 2])
    n = len(rampa)
    limiares = limiares or [0.1 + 0.8 * k / (n - 1) for k in range(n - 1)]
    sombrear(r, normais_do_tubo(px), rampa, limiares, luz=luz, so_de=[peca])
    return px


def espinho(r, peca, base, ponta, largura, rampa, curva_=0.0):
    """Um espinho (ou raio de coroa) em chapadas: o lado da luz claro, o outro escuro, a ponta clara."""
    pts = mecha(base, ponta, largura, curva_, bojo=0.3)
    pix = pol(r, peca, pts, rampa[2])
    (bx, by), (tx, ty) = base, ponta
    comp = math.hypot(tx - bx, ty - by) or 1
    nx, ny = -(ty - by) / comp, (tx - bx) / comp
    for (x, y) in pix:
        lado = (x + 0.5 - bx) * nx + (y + 0.5 - by) * ny
        t = ((x + 0.5 - bx) * (tx - bx) + (y + 0.5 - by) * (ty - by)) / (comp * comp)
        claro = (nx * LUZ[0] + ny * LUZ[1]) * lado < 0
        c = rampa[3] if claro else rampa[1]
        if t > 0.82:
            c = rampa[-1] if claro else rampa[2]
        r.pintar(peca, [(x, y)], c)
    return pix


def borda_escura(r, pecas, escurecer):
    """O contorno de dentro: os pixels das peças que encostam no fundo ficam no tom mais escuro do material."""
    r.borda_de_luz(pecas, lambda x, y, c: escurecer.get(c, c), lados=((1, 0), (-1, 0), (0, 1), (0, -1)))


def escuros(*rampas, passos=1):
    """Mapa de cada cor para a cor um (ou mais) passo mais escura da mesma rampa."""
    m = {}
    for rp in rampas:
        for i, c in enumerate(rp):
            m[c] = rp[max(0, i - passos)]
    return m


def fundo_ficha(r, rampa):
    """O fundo claro da ficha de personagem, num degradê suave de cima para baixo."""
    r.fundo_por(lambda x, y: tom(rampa, 0.95 - y / S * 0.8, x, y))


def chao(r, y0, cor_linha, cor_chao):
    for x in range(S):
        r.f(x, y0, cor_linha)
        for y in range(y0 + 1, S):
            r.f(x, y, cor_chao)


def espada_fincada(r, x, y_chao, alto, cor, inclina=0.0):
    """Silhueta de uma espada fincada no chão, no fundo."""
    topo = (x + inclina, y_chao - alto)
    r.f_pixels(linha_grossa([(x, y_chao), topo], 1.6), cor)
    gy = y_chao - alto * 0.72
    gx = x + inclina * 0.72
    r.f_pixels(linha_grossa([(gx - 3.4, gy), (gx + 3.4, gy)], 1.2), cor)
    r.f_pixels(elipse(topo[0], topo[1] - 0.6, 1.3, 1.3), cor)


def particulas(r, rnd, n, caixa, cores, so_no_fundo=True):
    x0, y0, x1, y1 = caixa
    for _ in range(n):
        x, y = rnd.randint(x0, x1), rnd.randint(y0, y1)
        if so_no_fundo and (x, y) in r.dono:
            continue
        r.f(x, y, rnd.choice(cores))
        if rnd.random() < 0.25 and (x, y - 1) not in r.dono:
            r.f(x, y - 1, cores[-1])


def disco(r, cx, cy, raio, rampa):
    """O disco grande atrás da figura (lua, sol, eclipse), claro em cima à esquerda, com a borda acesa."""
    for (x, y) in elipse(cx, cy, raio, raio):
        d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
        luz = ((x + 0.5 - cx) * -0.6 + (y + 0.5 - cy) * -0.8) / raio
        c = rampa[1]
        if d > raio - 1.2:
            c = rampa[3]
        elif luz > 0.35 and bayer(x, y) < (luz - 0.35) * 2.2:
            c = rampa[2]
        elif luz < -0.45:
            c = rampa[0] if bayer(x, y) < (-0.45 - luz) * 2.5 else rampa[1]
        r.f(x, y, c)


def linguas(r, peca, raizes, cores, rnd, largura=(2.0, 3.2), curvas=1.0):
    """Línguas de fogo (ou gavinhas): cada uma de (raiz, ponta), pintadas em camadas, da borda ao miolo."""
    formas = []
    for raiz, ponta in raizes:
        w = rnd.uniform(*largura)
        cv = rnd.uniform(-1, 1) * curvas * math.hypot(ponta[0] - raiz[0], ponta[1] - raiz[1]) * 0.15
        formas.append((raiz, ponta, w, cv))
    n = len(cores)
    for k, cor in enumerate(cores):
        f = 1 - k / n
        for raiz, ponta, w, cv in formas:
            p2 = (raiz[0] + (ponta[0] - raiz[0]) * (0.25 + 0.75 * f), raiz[1] + (ponta[1] - raiz[1]) * (0.25 + 0.75 * f))
            r.pintar(peca, poligono(mecha(raiz, p2, w * (0.4 + 0.6 * f) + 0.3, cv * f)), cor)


def corrente(r, peca, a, b, cores, elo=3.0):
    """Uma corrente de elos alternados de a até b."""
    comp = math.hypot(b[0] - a[0], b[1] - a[1])
    n = max(1, int(comp / elo))
    for i in range(n):
        t0, t1 = i / n, (i + 1) / n
        p0 = (a[0] + (b[0] - a[0]) * t0, a[1] + (b[1] - a[1]) * t0)
        p1 = (a[0] + (b[0] - a[0]) * t1, a[1] + (b[1] - a[1]) * t1)
        pix = linha_grossa([p0, p1], 1.6 if i % 2 else 1.0)
        r.pintar(peca, pix, cores[1] if i % 2 else cores[0])


def relevo(r, peca, pix, claro, escuro):
    """Faz uma forma parecer em relevo: a borda de cima e da esquerda clara, a de baixo e da direita escura."""
    pix = set(pix)
    r.recolorir({q for q in pix if (q[0] - 1, q[1] - 1) not in pix or (q[0], q[1] - 1) not in pix}, claro, so_de=[peca])
    r.recolorir({q for q in pix if (q[0] + 1, q[1] + 1) not in pix or (q[0], q[1] + 1) not in pix}, escuro, so_de=[peca])


def fumaca(r, peca, raiz, ponta, larg, cores, ondas=1.2, amp=3.0, fase=0.0):
    """Um fio de fumaça (ou de trevas): sobe ondulando e afina. A borda no tom mais claro, o miolo no mais escuro."""
    (rx, ry), (tx, ty) = raiz, ponta
    dx, dy = tx - rx, ty - ry
    comp = math.hypot(dx, dy) or 1
    nx, ny = -dy / comp, dx / comp
    pts = []
    for i in range(17):
        t = i / 16
        o = math.sin(t * math.pi * 2 * ondas + fase) * amp * t ** 0.6
        pts.append((rx + dx * t + nx * o, ry + dy * t + ny * o))
    px = tubo(pts, lambda t: larg * (1 - t) ** 0.8 + 0.5)
    for (x, y), (t, s_, _, _) in px.items():
        a = abs(s_)
        c = cores[2] if a < 0.4 and t < 0.7 else (cores[1] if a < 0.78 else cores[0])
        r.pintar(peca, [(x, y)], c)
    return px


def compor(r):
    """Sem contorno por fora: a figura se destaca pelo valor. O que passou da borda da tela é cortado."""
    for q in [q for q in r.cor if not r.dentro(*q)]:
        del r.cor[q]
        r.dono.pop(q, None)
    return r.compor(0, sem_contorno_em=lambda x, y: True)


# ---------------------------------------------------------------- Diabolus, o Rei Demônio

def diabolus():
    """Diabolus, o Rei Demônio, que foi Julius, o herói de 45 anos atrás. Alto e magro como um rei
    morto: a coroa de raios de ouro que a Deusa lhe deu, rachada de um lado; no
    lugar do rosto, uma máscara de ouro partida ao meio, com dois riscos de brasa; a armadura negra
    feita de costelas, com o coração de rubi aceso; numa mão a espada longa de herói, de gume em brasa,
    na outra um sol negro de fogo. A capa rasgada cai dos ombros como asas. Atrás, a lua de sangue; no
    chão, as espadas dos heróis que vieram antes dele."""
    r = Retrato(S, S)
    rnd = random.Random(31)
    FUNDO = [0xBEB4A8, 0xCCC3B8, 0xD9D1C7, 0xE5DFD6]
    LUA = [0x3E0A14, 0x5C1220, 0x781C2A, 0x92283A]
    SIL = 0xA89E92
    OURO = [0x5A3A10, 0x8E5E18, 0xC28A2A, 0xEAB848, 0xFFE68E]
    NEGRO = [0x07060B, 0x121018, 0x1E1A26, 0x2E2938, 0x463F52]
    RUBI = [0x34060E, 0x620C1A, 0x9E1A2A, 0xDC3442, 0xFF8478]
    OSSO = [0x7E7668, 0xB4AC9C, 0xE2DCCC]

    fundo_ficha(r, FUNDO)
    lx, ly, lr = 64, 33, 27
    for (x, y) in elipse(lx, ly, lr, lr):
        d = math.hypot(x + 0.5 - lx, y + 0.5 - ly)
        luz = ((x + 0.5 - lx) * -0.6 + (y + 0.5 - ly) * -0.8) / lr
        c = LUA[1]
        if d > lr - 1.2:
            c = LUA[3]
        elif luz > 0.35 and bayer(x, y) < (luz - 0.35) * 2.2:
            c = LUA[2]
        elif luz < -0.45:
            c = LUA[0] if bayer(x, y) < (-0.45 - luz) * 2.5 else LUA[1]
        r.f(x, y, c)
    chao(r, 124, 0x6E655B, 0x8C8378)
    for x, alto, inc in ((6, 17, -1.2), (15, 11, 0.6), (24, 21, -0.4), (104, 20, 0.5), (113, 13, -0.8), (122, 18, 1.0)):
        espada_fincada(r, x, 124, alto, SIL, inc)

    escurece = escuros(OURO, NEGRO, RUBI, OSSO, [0x1A0C28, 0x2C1644, 0x44225E, 0x60327E])

    # ---- a capa rasgada, que cai dos ombros como um par de asas
    capa = r.peca('capa', linha=NEGRO[0])
    lado = [(52, 33), (40.6, 36.4), (33.4, 43.6), (30, 55), (28.6, 69), (27.4, 83), (25, 98), (30, 89.4), (31.4, 102),
            (35.6, 90), (38.4, 105), (41.4, 89), (44.6, 97), (46.6, 82), (50, 60)]
    for pts in (lado, esp(lado)):
        pol(r, capa, pts, NEGRO[2])
    volume(r, capa, r.de(capa), NEGRO[1:4], raio=5.0)
    for a, b in (((42, 40), (30.6, 92)), ((46, 42), (37.4, 98)), ((48.6, 48), (44, 92))):
        for aa, bb in ((a, b), (esp([a])[0], esp([b])[0])):
            risco(r, [aa, bb], NEGRO[3] if aa[0] < 64 else NEGRO[1], [capa])
    # o forro violeta, que aparece porque a capa está aberta atrás dele
    VIO = [0x1A0C28, 0x2C1644, 0x44225E, 0x60327E]
    forro = [(49, 44), (40.4, 43), (35.6, 50), (33, 63), (31.8, 78), (30.4, 92), (32.6, 96), (34.6, 92), (37, 100),
             (39.4, 92), (42, 100), (44.4, 92), (46.8, 84), (49.4, 62)]
    for pp, rampa in ((forro, (VIO[2], VIO[3], VIO[1])), (esp(forro), (VIO[1], VIO[2], VIO[0]))):
        pix = poligono(pp) & r.de(capa)
        for (x, y) in pix:
            dobra = math.sin((x + 0.5) * 1.1 + y * 0.12)
            r.recolorir([(x, y)], rampa[1] if dobra > 0.55 else (rampa[2] if dobra < -0.6 else rampa[0]), so_de=[capa])
    for pts in ([(25, 98), (30, 89.4), (31.4, 102), (35.6, 90), (38.4, 105), (41.4, 89), (44.6, 97), (45.4, 92), (26, 92)],):
        for pp in (pts, esp(pts)):
            tinge(r, pp, RUBI[1], [capa])

    # ---- o manto negro, longo, com a faixa vermelha e o sol invertido de ouro
    manto = r.peca('manto', linha=NEGRO[0])
    forma = sim([(64, 57), (56.6, 57.4), (53.6, 66), (51.6, 80), (51.4, 92), (53.4, 103), (55.6, 113), (57.4, 108),
                 (58.6, 118), (61, 111), (64, 123)])
    mpix = pol(r, manto, forma, NEGRO[2])
    volume(r, manto, mpix, NEGRO[1:4], raio=5.0)
    for a, b in (((56, 64), (54.4, 104)), ((72, 64), (73.6, 104))):
        risco(r, [a, b], NEGRO[3] if a[0] < 64 else NEGRO[1], [manto])
    faixa = r.peca('pano', linha=RUBI[0])
    fpts = sim([(64, 58), (59.4, 58), (59.6, 90), (60.6, 108), (64, 118)])
    pol(r, faixa, fpts, RUBI[2])
    tinge(r, [(64.4, 58), (68.6, 58), (68.4, 90), (67.4, 108), (64.4, 117)], RUBI[1], [faixa])
    risco(r, [(60.4, 59), (60.6, 98)], RUBI[3], [faixa])
    sol = r.peca('ouro', linha=OURO[0])
    pol(r, sol, elipse(64, 76, 2.6, 2.6), OURO[3])
    for k in range(5):
        a = math.radians(30 + k * 30)
        espinho(r, sol, (64 + math.cos(a) * 2.2, 76 + math.sin(a) * 2.2), (64 + math.cos(a) * 6.4, 76 + math.sin(a) * 6.4), 1.0, OURO)
    cinto = r.peca('ouro', linha=OURO[0])
    pol(r, cinto, [(56.4, 56), (71.6, 56), (72, 59.4), (56, 59.4)], OURO[2])
    risco(r, [(56.8, 56.6), (71.2, 56.6)], OURO[3], [cinto])

    # ---- o tronco: a armadura negra de costelas, com o coração de rubi
    tronco = r.peca('armadura', linha=NEGRO[0])
    t = sim([(64, 29.4), (57, 31), (50.4, 33.4), (48, 38), (50.4, 45), (54.4, 52), (56.4, 57), (64, 57.6)])
    tpix = pol(r, tronco, t, NEGRO[2])
    volume(r, tronco, tpix, NEGRO[1:5], raio=4.0)
    costelas = r.peca('osso', linha=NEGRO[0])
    for k in range(4):
        y0 = 36.6 + k * 4.4
        abre = 10.6 - k * 1.2
        arco = curva([(63.2, y0), (63.2 - abre * 0.5, y0 + 0.4), (63.2 - abre, y0 + 2.8), (63.4 - abre - 1.0, y0 + 5.4)], 5)
        for a in (arco, esp(arco)):
            pix = linha_grossa(a, 1.6) & tpix
            r.pintar(costelas, pix, OSSO[1])
            r.recolorir({(x, y) for (x, y) in pix if (x, y - 1) not in pix}, OSSO[2] if a[0][0] < 64 else OSSO[1], so_de=[costelas])
            r.recolorir({(x, y) for (x, y) in pix if (x, y + 1) not in pix and (x, y + 1) in tpix}, OSSO[0], so_de=[costelas])
            fresta = {(x, y + 2) for (x, y) in pix if (x, y + 2) in tpix and abs(x + 0.5 - 64) < abre - 1.5}
            r.recolorir(fresta - r.de(costelas), RUBI[2] if k < 2 else RUBI[1], so_de=[tronco])
    pol(r, costelas, [(62.8, 33), (65.2, 33), (64.8, 52), (63.2, 52)], OSSO[1])
    r.recolorir({(63, y) for y in range(33, 52)}, OSSO[2], so_de=[costelas])
    coracao = r.peca('joia', linha=RUBI[0])
    cpts = [(64, 39.6), (66.8, 42.6), (64, 47), (61.2, 42.6)]
    pol(r, coracao, cpts, RUBI[3])
    tinge(r, [(64.4, 41), (66, 42.6), (64.4, 45.6)], RUBI[2], [coracao])
    r.recolorir([(63, 41), (62, 42)], RUBI[4], so_de=[coracao])
    halo(r, poligono(cpts), [lambda x, y, c: RUBI[2] if c in NEGRO or c in OSSO else c,
                             lambda x, y, c: RUBI[1] if c in NEGRO else c], no_fundo=False)

    # ---- as ombreiras e o colar de ouro, com espinhos
    ouro = r.peca('ouro', linha=OURO[0])
    om = [(54, 32), (47, 30.4), (42.6, 33.4), (41.6, 38.6), (45.4, 41.6), (51, 39.4), (54, 36)]
    for pts in (om, esp(om)):
        pix = pol(r, ouro, pts, OURO[2])
        volume(r, ouro, pix, OURO[1:5], raio=3.0)
    for base, ponta, w in (((45, 33), (37, 21), 2.2), ((49.6, 31), (46, 18.6), 1.9)):
        espinho(r, ouro, base, ponta, w, OURO)
        espinho(r, ouro, esp([base])[0], esp([ponta])[0], w, OURO)
    colar = sim([(64, 27.6), (58.6, 27.8), (55.6, 30.4), (57.6, 34), (61, 32.6), (64, 34.4)])
    pix = pol(r, ouro, colar, OURO[2])
    volume(r, ouro, pix, OURO[1:5], raio=2.2)

    # ---- os braços longos: a mão de cá segura o sol negro; a de lá, a espada de herói
    bracos = r.peca('armadura', linha=NEGRO[0])
    for cam in ([(48.6, 38), (44.6, 45), (41.4, 51.6)], [(41.4, 51.6), (40.6, 58), (41.6, 63.4)],
                [(79.4, 38), (82.6, 46), (84, 52)], [(84, 52), (86, 57.6), (87.6, 62)]):
        tubo_pintado(r, bracos, curva(cam, 4), (2.4, 2.1), NEGRO[1:5])
    for cam in ([(41.2, 53.4), (40.6, 58), (41.2, 61.4)], [(84.2, 52.6), (85.8, 57.4), (87, 60.6)]):
        px = tubo(curva(cam, 4), (2.5, 2.3))
        r.pintar(ouro, px, OURO[2])
        sombrear(r, normais_do_tubo(px), OURO[1:5], (0.2, 0.5, 0.8), luz=LUZ, so_de=[ouro])
    espinho(r, ouro, (42.2, 50), (36.4, 47.6), 1.4, OURO)
    espinho(r, ouro, (83.4, 50.4), (89, 48.4), 1.4, OURO)
    maos = r.peca('armadura', linha=NEGRO[0])
    pix = pol(r, maos, [(37.6, 62.4), (46.4, 61.8), (46.8, 64.6), (43, 66.8), (38.4, 65.6)], NEGRO[3])
    volume(r, maos, pix, NEGRO[1:5], raio=1.6)
    for x0 in (38, 40, 44, 46):
        r.pintar(ouro, [(x0, 61)], OURO[3])

    # o sol negro: uma esfera de fogo escuro sobre a palma
    sol_n = r.peca('magia', linha=None)
    centro = (42.6, 56.4)
    chamas_ = []
    for k, (dx, alto, w) in enumerate(((-4.6, 7, 1.8), (-2, 12, 2.2), (0.8, 15, 2.4), (3.4, 10, 2.0), (5.2, 6, 1.6))):
        chamas_.append(mecha((centro[0] + dx * 0.7, centro[1] + 1), (centro[0] + dx * 1.2, centro[1] - 3 - alto), w, 0.9 * (1 if k % 2 else -1)))
    for pts in chamas_:
        r.pintar(sol_n, poligono(pts), RUBI[2])
    for pts in chamas_:
        miolo = [(x * 0.6 + centro[0] * 0.4, y * 0.7 + centro[1] * 0.3) for x, y in pts]
        r.pintar(sol_n, poligono(miolo), RUBI[3])
    for (x, y) in elipse(centro[0], centro[1], 5.6, 5.6):
        d = math.hypot(x + 0.5 - centro[0], y + 0.5 - centro[1])
        r.pintar(sol_n, [(x, y)], RUBI[3] if d > 4.4 else (RUBI[1] if d > 3.2 else NEGRO[0]))
    r.pintar(sol_n, {(int(centro[0]) - 1, int(centro[1]) - 1), (int(centro[0]), int(centro[1]) - 1)}, RUBI[4])
    halo(r, r.de(sol_n), [lambda x, y, c: mistura(c, RUBI[3], 0.5), lambda x, y, c: mistura(c, RUBI[2], 0.25)], na_figura=False)
    halo(r, r.de(sol_n), [lambda x, y, c: mistura(c, RUBI[3], 0.5) if c in NEGRO or c in [0x1A0C28, 0x2C1644, 0x44225E, 0x60327E] else c],
         no_fundo=False, so_de=[capa])

    # a espada longa de herói, na mão de lá, apontada para o chão
    espada = r.peca('espada', linha=NEGRO[0])
    a, b = (89.4, 64.6), (109.6, 120.4)
    comp = math.hypot(b[0] - a[0], b[1] - a[1])
    ux, uy = (b[0] - a[0]) / comp, (b[1] - a[1]) / comp
    nx, ny = -uy, ux
    lamina = [(a[0] + nx * 2.0, a[1] + ny * 2.0), (b[0] - ux * 7 + nx * 1.4, b[1] - uy * 7 + ny * 1.4), b,
              (b[0] - ux * 7 - nx * 1.4, b[1] - uy * 7 - ny * 1.4), (a[0] - nx * 2.0, a[1] - ny * 2.0)]
    lpix = pol(r, espada, lamina, NEGRO[1])
    for (x, y) in lpix:
        lat = (x + 0.5 - a[0]) * nx + (y + 0.5 - a[1]) * ny
        lon = (x + 0.5 - a[0]) * ux + (y + 0.5 - a[1]) * uy
        larg = 2.0 - 0.6 * lon / comp
        if abs(lat) > larg - 0.9:
            r.recolorir([(x, y)], RUBI[3], so_de=[espada])
        elif abs(lat) < 0.5:
            r.recolorir([(x, y)], NEGRO[3], so_de=[espada])
    guarda = r.peca('ouro', linha=OURO[0])
    g0 = (a[0] - ux * 0.6, a[1] - uy * 0.6)
    gpts = [(g0[0] + nx * 6.4, g0[1] + ny * 6.4), (g0[0] + nx * 6.4 + ux * 2.2, g0[1] + ny * 6.4 + uy * 2.2),
            (g0[0] - nx * 6.4 + ux * 2.2, g0[1] - ny * 6.4 + uy * 2.2), (g0[0] - nx * 6.4, g0[1] - ny * 6.4)]
    pol(r, guarda, gpts, OURO[2])
    risco(r, [gpts[0], gpts[3]], OURO[3], [guarda])
    pol(r, guarda, elipse(g0[0] - ux * 6.6, g0[1] - uy * 6.6, 1.8, 1.8), OURO[3])
    pix = pol(r, maos, [(85.4, 59.6), (90.6, 59.4), (91.6, 63.4), (88, 65.4), (85, 63.4)], NEGRO[3])
    volume(r, maos, pix, NEGRO[1:5], raio=1.6)
    for xy in ((90, 61), (91, 62)):
        r.pintar(ouro, [xy], OURO[3])

    # ---- a cabeça: o capuz negro e a máscara de ouro partida, com os riscos de brasa
    capuz = r.peca('capa', linha=NEGRO[0])
    hpix = pol(r, capuz, sim([(64, 12.4), (58.4, 15), (56, 19.6), (55.8, 25.6), (57.6, 30), (64, 31.4)]), NEGRO[2])
    volume(r, capuz, hpix, NEGRO[1:4], raio=2.6)
    mascara = r.peca('ouro', linha=OURO[0])
    mp = pol(r, mascara, sim([(64, 15.4), (60.4, 16.8), (58.8, 20.6), (59.4, 25.4), (61.4, 28.6), (64, 30)]), OURO[3])
    for (x, y) in mp:
        if x >= 65:
            r.recolorir([(x, y)], OURO[2], so_de=[mascara])
    risco(r, [(59.6, 21), (64, 22.6), (68.4, 21)], OURO[1], [mascara])
    risco(r, [(59.8, 20), (63, 21.4)], OURO[4], [mascara])
    olhos = set()
    for pts in ([(60, 22.8), (62.8, 24)], [(68, 22.8), (65.2, 24)]):
        olhos |= risco(r, pts, RUBI[3], [mascara], 1.2)
    r.recolorir([(61, 23), (66, 23)], RUBI[4], so_de=[mascara])
    r.olhos = olhos
    risco(r, [(64, 15.6), (63.4, 19), (64.4, 23.4), (63.6, 27), (64, 29.6)], OURO[0], [mascara])
    halo(r, {(61, 23), (66, 23)}, [lambda x, y, c: RUBI[2] if c in OURO else c], no_fundo=False)

    # ---- a coroa de raios, rachada à esquerda
    coroa = r.peca('ouro', linha=OURO[0])
    for ang, comp_, w in ((-90, 16, 2.6), (-70, 18, 2.6), (-110, 18, 2.6), (-50, 21, 2.8), (-130, 13, 2.8),
                          (-30, 19, 2.6), (-150, 17, 2.6), (-11, 12, 2.2), (-169, 9, 2.2)):
        a_ = math.radians(ang)
        base = (64 + math.cos(a_) * 5.6, 19.6 + math.sin(a_) * 5.6)
        ponta = (64 + math.cos(a_) * (5.6 + comp_), 19.6 + math.sin(a_) * (5.6 + comp_))
        espinho(r, coroa, base, ponta, w, OURO)
    for (x, y), c in (((44, 8), OURO[3]), ((45, 8), OURO[2]), ((44, 9), OURO[2]), ((42, 11), OURO[1])):
        r.f(x, y, c)
    aro = sim([(64, 13.6), (59.6, 14.6), (57, 17.6), (59, 18.4), (64, 16.8)])
    pix = pol(r, coroa, aro, OURO[2])
    volume(r, coroa, pix, OURO[1:5], raio=1.6)

    # ---- o contorno de dentro e as fagulhas
    borda_escura(r, [capa, manto, tronco, bracos, maos, capuz, espada], escurece)
    borda_escura(r, [ouro, coroa, guarda, mascara, cinto, faixa, sol], escurece)
    particulas(r, rnd, 26, (30, 52, 60, 96), [RUBI[2], RUBI[3], RUBI[4]])
    particulas(r, rnd, 22, (88, 66, 118, 118), [RUBI[2], RUBI[3]])
    particulas(r, rnd, 10, (36, 2, 92, 30), [OURO[3], OURO[4]])
    return r

# ---------------------------------------------------------------- Karzog, da Ira

def karzog():
    """Karzog, da Ira, que foi Mamoru, o escudo do grupo de Julius. Um brutamontes curvado de pele rubra
    e escura, com as veias de lava entre os músculos, uma rachadura em brasa no peito e as placas de ferro
    cravadas na carne. O elmo da guarda de Valcoroa virou crânio; os chifres de touro, de ferro em brasa,
    o atravessaram, e o fogo sai por cima como uma juba. O escudo de torre ficou grudado no braço, com o
    rosto de ferro que chora lava e grita (o grito por ajuda que ninguém ouviu); na outra mão, o montante
    partido. Algemas rompidas nos pulsos. Pernas de demônio, de pelo nas canelas e cascos. Atrás, o sol
    da guerra; no chão, as lanças e as mãos dos mortos que levantam toda noite."""
    r = Retrato(S, S)
    rnd = random.Random(41)
    FUNDO = [0xBEB4A8, 0xCCC3B8, 0xD9D1C7, 0xE5DFD6]
    SOL = [0x6E2210, 0x963416, 0xBA4C20, 0xD8692E]
    SIL = 0xA89E92
    PELE = [0x120607, 0x260B0D, 0x401512, 0x5E2118, 0x803222]
    LAVA = [0x6A1408, 0xB0300E, 0xE8601A, 0xFFA040, 0xFFE08A]
    FERRO = [0x0A0A0E, 0x18181E, 0x28282E, 0x3C3C44, 0x5A5A64, 0x84848E]
    OSSO = [0x7E7668, 0xB4AC9C, 0xE2DCCC]
    PANO = [0x3A0A0C, 0x5E1214, 0x84201C]
    ACO = [0x3A3640, 0x5E5A66, 0x8A8692, 0xBAB6C2, 0xE6E2EC]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 40, 32, SOL)
    chao(r, 124, 0x6E655B, 0x8C8378)
    for x, alto, inc in ((5, 22, -1.4), (13, 15, 0.8), (114, 18, 1.2), (122, 24, -0.6)):
        r.f_pixels(linha_grossa([(x, 124), (x + inc, 124 - alto)], 1.2), SIL)
        r.f_pixels(poligono([(x + inc - 1.6, 124 - alto + 2), (x + inc, 124 - alto - 3.4), (x + inc + 1.6, 124 - alto + 2)]), SIL)
    for hx, a in ((20, -0.2), (108, 0.25), (100, -0.3)):
        braco = [(hx, 125), (hx + math.sin(a) * 9, 113)]
        r.f_pixels(linha_grossa(braco, 2.0), SIL)
        for k in range(4):
            ang = -math.pi / 2 + a + (k - 1.5) * 0.45
            r.f_pixels(linha_grossa([braco[1], (braco[1][0] + math.cos(ang) * 4.2, braco[1][1] + math.sin(ang) * 4.2)], 1.0), SIL)

    escurece = escuros(PELE, LAVA, FERRO, OSSO, PANO, ACO)

    def musculo(pts, raio=3.0):
        pec = r.peca('pele', linha=LAVA[1], entre_si=True, linha_mesmo=LAVA[1])
        pix = pol(r, pec, pts, PELE[2])
        volume(r, pec, pix, PELE[1:5], raio=raio)
        return pec

    # ---- a juba de fogo, atrás da cabeça
    fogo = r.peca('fogo', linha=None)
    raizes = []
    for ang, comp in ((-90, 21), (-74, 19), (-106, 20), (-58, 16), (-122, 17), (-42, 11), (-138, 12), (-82, 14), (-98, 15)):
        a = math.radians(ang)
        raiz = (64 + math.cos(a) * 5, 27 + math.sin(a) * 5)
        raizes.append((raiz, (raiz[0] + math.cos(a) * comp, raiz[1] + math.sin(a) * comp - comp * 0.15)))
    linguas(r, fogo, raizes, [LAVA[1], LAVA[2], LAVA[3], LAVA[4]], random.Random(5), largura=(3.8, 5.4))

    # ---- os chifres de touro, de ferro, com anéis e as pontas em brasa
    chifres = r.peca('chifre', linha=FERRO[0])
    c = [(57, 28), (48, 26), (40.4, 20), (37.4, 11), (40, 4)]
    for cc in (c, esp(c)):
        px = tubo_pintado(r, chifres, curva(cc, 6), lambda t: 4.6 * max(0.0, 1 - t) ** 0.7 + 0.6, FERRO[1:6])
        for (x, y), (t, s_, nx, ny) in px.items():
            if r.dono.get((x, y)) != chifres.id:
                continue
            if t > 0.62:
                r.cor[(x, y)] = LAVA[1] if t < 0.74 else (LAVA[2] if t < 0.86 else LAVA[3])
            elif (t * 16) % 1 < 0.16:
                r.cor[(x, y)] = FERRO[1]

    # ---- as pernas de demônio: coxa grossa, canela para trás com pelo, casco fendido
    for lado in (1, -1):
        def m(pts, lado=lado):
            return pts if lado == 1 else esp(pts)
        musculo(m([(51, 78), (61.6, 80), (60, 89), (55, 96.4), (47, 94), (46.4, 86)]), 3.0)
        musculo(m([(47.4, 93), (55.6, 94), (58.4, 103), (59.6, 112), (54, 112), (50.6, 103)]), 2.2)
    pelo = r.peca('pele', linha=PELE[0])
    for lado in (1, -1):
        for k in range(5):
            x0 = 48.6 + k * 1.8
            pts = [(x0, 94.6), (x0 + 1.8, 94.6), (x0 + 0.6 + (k % 2), 100.6 + (k % 3) * 1.4)]
            r.pintar(pelo, poligono(pts if lado == 1 else esp(pts)), PELE[1] if k % 2 else PELE[0])
    cascos = r.peca('casco', linha=FERRO[0])
    for pts in ([(52.6, 111), (60.6, 111), (62, 120.6), (51, 120.6)],):
        for pp in (pts, esp(pts)):
            pix = pol(r, cascos, pp, FERRO[2])
            volume(r, cascos, pix, FERRO[1:5], raio=2.0)
            meio = (pp[0][0] + pp[1][0]) / 2
            risco(r, [(meio, 115.6), (meio, 120.6)], FERRO[0], [cascos])
    joelho = r.peca('ferro', linha=FERRO[0])
    for b, pp in (((48.4, 93), (41.6, 88.6)), (esp([(48.4, 93)])[0], esp([(41.6, 88.6)])[0])):
        espinho(r, joelho, b, pp, 2.2, FERRO[1:6])

    # ---- o saiote rasgado
    saiote = r.peca('pano', linha=PANO[0])
    pol(r, saiote, [(53, 77), (75, 77), (74.4, 92), (71, 89), (69.4, 100), (65.6, 91), (62, 102), (58.6, 90), (55.6, 96), (53.4, 89)], PANO[1])
    tinge(r, [(64.4, 77), (75, 77), (74.4, 92), (71, 89), (69.4, 100), (65.6, 91)], PANO[0], [saiote])
    risco(r, [(56, 78), (55.4, 92)], PANO[2], [saiote])

    # ---- o tronco musculoso, curvado, com as veias de lava entre os músculos
    musculo([(46, 52), (52, 56), (54.4, 76), (49.6, 72), (46.4, 62)], 2.4)
    musculo(esp([(46, 52), (52, 56), (54.4, 76), (49.6, 72), (46.4, 62)]), 2.4)
    for y0, y1, w0, w1 in ((56, 62.4, 9.4, 9.0), (62.4, 68.6, 9.0, 8.4), (68.6, 76.4, 8.4, 7.6)):
        musculo([(64, y0), (64 - w0, y0), (64 - w1, y1), (64, y1)], 1.8)
        musculo([(64, y0), (64 + w0, y0), (64 + w1, y1), (64, y1)], 1.8)
    peit = [(64, 39), (54, 38.4), (46.4, 42.6), (45.6, 50), (50.6, 55.6), (57.6, 57), (64, 55.4)]
    musculo(peit, 3.4)
    musculo(esp(peit), 3.4)
    # a rachadura em brasa no meio do peito: o coração de lava
    ferida = r.peca('lava', linha=None)
    fer = linha_grossa(curva([(63.4, 40.6), (64.8, 44.4), (63.4, 48.4), (64.4, 54)], 4), 0.9)
    r.pintar(ferida, fer, LAVA[3])
    r.recolorir(linha_grossa([(64, 44), (64, 50)], 0.4), LAVA[4], so_de=[ferida])
    # a placa da guarda de Valcoroa, cravada no peito com pregos; a lava escorre por baixo
    placa = r.peca('ferro', linha=FERRO[0])
    ppix = pol(r, placa, [(66.6, 45), (77, 46.4), (78.4, 53.6), (73, 58.4), (67, 56.6)], FERRO[3])
    volume(r, placa, ppix, FERRO[2:6], raio=2.0)
    desenho(r, placa, 70, 48, [".OOO.", "OoOoO", "OOOOO", ".OkO.", "..O.."], {'O': 0xB08A40, 'o': 0xE0C070, 'k': 0x5A4218})
    for xy in ((68, 46), (76, 47), (76, 53), (68, 55)):
        r.recolorir([xy], FERRO[5], so_de=[placa])
    risco(r, [(67.4, 57.4), (72.4, 59.2)], LAVA[2])
    for y in (60, 66.6, 72.6):
        risco(r, [(61.6, y), (66.4, y)], FERRO[4])
        r.recolorir([(61, int(y)), (66, int(y))], FERRO[1])
    cinto = r.peca('ferro', linha=FERRO[0])
    pol(r, cinto, [(52.4, 75.2), (75.6, 75.2), (76, 79.4), (52, 79.4)], FERRO[2])
    risco(r, [(53, 76), (75, 76)], FERRO[4], [cinto])
    desenho(r, cinto, 61, 74, [".kkkkk.", "kOOOOOk", "kOkOkOk", "kOOOOOk", ".kOOOk."], {'k': OSSO[0], 'O': OSSO[1]})

    # ---- o braço de lá, com a algema rompida e o montante partido
    musculo([(80, 44), (90, 46), (95, 58), (95.6, 68), (90, 69), (85, 58)], 3.0)
    musculo([(89.6, 67), (96, 67.6), (98.6, 78), (93, 80.6), (90.4, 76)], 2.4)
    elos = r.peca('ferro', linha=FERRO[0])
    def algema(pts, de, ate):
        ap_ = pol(r, elos, pts, FERRO[3])
        risco(r, [pts[0], pts[1]], FERRO[5], [elos])
        corrente(r, elos, de, ate, [FERRO[4], FERRO[2]])
    algema([(89.6, 72), (98, 72.6), (98.6, 76.4), (90.4, 76.4)], (98, 75), (104, 84))
    espada = r.peca('aco', linha=FERRO[0])
    r.pintar(espada, linha_grossa([(96.2, 74), (96.2, 86)], 1.1), 0x4A2E18)
    pol(r, espada, [(87.6, 85.6), (104.6, 85.6), (104.6, 88.6), (87.6, 88.6)], FERRO[3])
    risco(r, [(88, 86), (104, 86)], FERRO[5], [espada])
    for b_, p_ in (((88.4, 87), (85, 82)), ((103.8, 87), (107.2, 82))):
        espinho(r, espada, b_, p_, 1.4, FERRO[1:6])
    lam = [(92.4, 88.6), (100, 88.6), (100.4, 103), (102.6, 105.4), (99, 107.4), (100.4, 112.6), (96, 110), (93.4, 114), (92.2, 104)]
    lp = pol(r, espada, lam, ACO[2])
    tinge(r, [(96.2, 88.6), (100, 88.6), (100.4, 103), (99, 107.4), (97, 106)], ACO[1], [espada])
    risco(r, [(93.4, 90), (93.2, 104)], ACO[4], [espada])
    risco(r, [(96.2, 90), (96.2, 104)], ACO[0], [espada])
    quebra = {q for q in lp if q[1] >= 105}
    r.recolorir(quebra, LAVA[2], so_de=[espada])
    r.recolorir({q for q in quebra if (q[0], q[1] + 1) not in lp}, LAVA[3], so_de=[espada])
    punho = musculo(elipse(96.4, 81.4, 4.0, 3.6), 1.8)
    # ---- o braço de cá, que some no escudo
    musculo([(48, 44), (38, 46), (32.6, 58), (34, 66), (40, 64), (44, 56)], 3.0)

    # ---- o escudo de torre, com o rosto de ferro que chora lava e grita
    escudo = r.peca('escudo', linha=FERRO[0])
    forma = [(15, 60), (27, 54), (41.6, 55.6), (44.4, 65), (43.4, 104), (36.4, 114), (22, 114), (14.4, 105)]
    epix = pol(r, escudo, forma, FERRO[2])
    volume(r, escudo, epix, FERRO[1:5], raio=5.0)
    aro = {q for q in epix if any((q[0] + dx, q[1] + dy) not in epix for dx, dy in ((2, 0), (-2, 0), (0, 2), (0, -2)))}
    r.recolorir(aro, FERRO[4], so_de=[escudo])
    r.recolorir({q for q in aro if q[0] > 36 or q[1] > 108}, FERRO[3], so_de=[escudo])
    for k in range(len(forma)):
        a_, b_ = forma[k], forma[(k + 1) % len(forma)]
        comp = math.hypot(b_[0] - a_[0], b_[1] - a_[1])
        for j in range(1, int(comp // 6) + 1):
            t = j * 6 / comp
            x, y = a_[0] + (b_[0] - a_[0]) * t, a_[1] + (b_[1] - a_[1]) * t
            cx, cy = x + (29 - x) * 0.09, y + (84 - y) * 0.09
            r.recolorir([(int(cx), int(cy))], FERRO[5], so_de=[escudo])
    for (x, y) in rachaduras([(17, 64, 1.2), (41, 100, -2.0), (24, 110, -1.0), (40, 60, 2.4)], epix - aro, random.Random(3), passos=(5, 9)):
        r.recolorir([(x, y)], LAVA[1], so_de=[escudo])
    placa_r = poligono([(20, 66), (24, 62), (34, 62), (38, 66), (38.6, 80), (36, 92), (29, 97.4), (22, 92), (19.4, 80)]) & epix
    r.recolorir(placa_r, FERRO[3], so_de=[escudo])
    relevo(r, escudo, placa_r, FERRO[5], FERRO[1])
    risco(r, [(20.6, 71.6), (27, 68)], FERRO[0], [escudo], larg=1.2)
    risco(r, [(31, 68), (37.4, 71.6)], FERRO[0], [escudo], larg=1.2)
    for olho in ([(21.4, 72.6), (27, 70.6), (27.4, 75), (22.6, 76)], [(36.6, 72.6), (31, 70.6), (30.6, 75), (35.4, 76)]):
        r.recolorir(poligono(olho), FERRO[0], so_de=[escudo])
    r.recolorir([(24, 73), (25, 73), (33, 73), (34, 73)], LAVA[2], so_de=[escudo])
    r.recolorir([(24, 73), (34, 73)], LAVA[3], so_de=[escudo])
    for a_, b_ in (((24.4, 76.4), (23.6, 89)), ((33.6, 76.4), (34.4, 87))):
        risco(r, [a_, b_], LAVA[1], [escudo])
        r.recolorir([(int(b_[0]), int(b_[1]))], LAVA[2], so_de=[escudo])
    for a_, b_ in (((21, 80), (24, 84.6)), ((37, 80), (34, 84.6))):
        risco(r, [a_, b_], FERRO[1], [escudo])
    r.recolorir(elipse(29, 86.6, 4.0, 6.2), FERRO[0], so_de=[escudo])
    r.recolorir(elipse(29, 87.4, 2.8, 4.8), LAVA[1], so_de=[escudo])
    r.recolorir(elipse(29, 88.2, 1.8, 3.4), LAVA[2], so_de=[escudo])
    r.recolorir(elipse(29, 88.8, 0.9, 1.9), LAVA[3], so_de=[escudo])
    espinhos_e = r.peca('ferro', linha=FERRO[0])
    for b_, p_ in (((20, 58.6), (16.4, 47)), ((28.4, 55), (28.6, 43.6)), ((37, 55.4), (41, 45))):
        espinho(r, espinhos_e, b_, p_, 2.0, FERRO[1:6])
    corrente(r, elos, (16, 70), (44, 62), [FERRO[4], FERRO[3]])
    corrente(r, elos, (15, 98), (44, 90), [FERRO[4], FERRO[3]])

    # ---- as ombreiras de placas, com crânios, espinhos e frestas em brasa
    ombro = r.peca('ferro', linha=FERRO[0])
    om = [(56, 39), (46, 35), (36, 36), (29, 41), (27.6, 48), (31.4, 52.4), (40.6, 51), (50.6, 46.6), (56, 44)]
    for pts in (om, esp(om)):
        pix = pol(r, ombro, pts, FERRO[2])
        volume(r, ombro, pix, FERRO[1:5], raio=5.0)
    for dy in (5, 10):
        arco = [(56, 39 + dy), (46, 35.4 + dy), (36, 36.6 + dy), (29.4, 41.4 + dy)]
        for a in (arco, esp(arco)):
            risco(r, a, LAVA[1], [ombro])
            risco(r, [(x, y - 1) for x, y in a], FERRO[0], [ombro])
    cranios = r.peca('osso', linha=OSSO[0])
    for (cx, cy) in ((38, 40), (86, 40)):
        cr = elipse(cx, cy, 3.0, 2.6) | poligono([(cx - 1.8, cy + 1), (cx + 1.8, cy + 1), (cx + 1.4, cy + 4), (cx - 1.4, cy + 4)])
        r.pintar(cranios, cr, OSSO[1])
        r.recolorir({q for q in cr if q[1] < cy - 0.6}, OSSO[2], so_de=[cranios])
        r.recolorir([(int(cx) - 1, int(cy) + 1), (int(cx) + 1, int(cy) + 1)], FERRO[0], so_de=[cranios])
        r.recolorir([(int(cx) - 1, int(cy) + 1)], LAVA[3], so_de=[cranios])
        r.recolorir([(int(cx), int(cy) + 3)], OSSO[0], so_de=[cranios])
    espinhos = r.peca('ferro', linha=FERRO[0])
    for base, ponta, w in (((34, 39), (23, 23), 3.0), ((42.6, 36), (37.4, 20), 2.6), ((29, 46), (17, 41), 2.2)):
        for b, pp in ((base, ponta), (esp([base])[0], esp([ponta])[0])):
            espinho(r, espinhos, b, pp, w, FERRO[1:6])

    # ---- a cabeça baixa: o elmo da guarda virou crânio, a fresta dos olhos em brasa, as presas
    cabeca = r.peca('ferro', linha=FERRO[0])
    hpix = pol(r, cabeca, sim([(64, 21), (58.6, 22.4), (55.4, 26.4), (55.2, 32.4), (57.6, 37), (64, 38.6)]), FERRO[3])
    volume(r, cabeca, hpix, FERRO[1:6], raio=3.0)
    risco(r, [(64, 21.6), (64, 28)], FERRO[5], [cabeca])
    tinge(r, [(57.4, 30.4), (70.6, 30.4), (69.8, 33.4), (58.2, 33.4)], FERRO[0], [cabeca])
    risco(r, [(56.4, 27.2), (63.4, 30), (64.6, 30), (71.6, 27.2)], FERRO[0], [cabeca], larg=1.2)
    risco(r, [(56.8, 26), (62.6, 28.2)], FERRO[5], [cabeca])
    olhos = set()
    olhos |= risco(r, [(58.4, 31), (62.4, 32.4)], LAVA[3], [cabeca])
    olhos |= risco(r, [(65.6, 32.4), (69.6, 31)], LAVA[3], [cabeca])
    r.recolorir([(61, 32), (66, 32)], LAVA[4], so_de=[cabeca])
    queixo = r.peca('pele', linha=PELE[0])
    pol(r, queixo, [(57.6, 35), (70.4, 35), (68.6, 42), (59.4, 42)], PELE[3])
    risco(r, [(58.4, 37.4), (69.6, 37.4)], OSSO[2], [queixo])
    risco(r, [(59, 38.4), (69, 38.4)], PELE[0], [queixo])
    for x in range(60, 69, 2):
        r.recolorir([(x, 37)], PELE[1], so_de=[queixo])
    presas = r.peca('osso', linha=OSSO[0])
    for b_, p_ in (((59, 41), (55.2, 33)), ((69, 41), (72.8, 33))):
        espinho(r, presas, b_, p_, 1.8, [OSSO[0], OSSO[0], OSSO[1], OSSO[2], OSSO[2]], curva_=0.5 if b_[0] < 64 else -0.5)

    todas = [p_ for p_ in r.pecas if p_.material not in ('fogo', 'lava')]
    borda_escura(r, todas, escurece)
    halo(r, fer | olhos, [lambda x, y, c: LAVA[1] if c in PELE[2:] or c in FERRO[2:] else c], no_fundo=False)
    particulas(r, rnd, 40, (8, 4, 120, 120), [LAVA[2], LAVA[3], LAVA[4]])
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- Vorag, da Gula

def vorag():
    """Vorag, da Gula, que foi Koji, o cozinheiro do grupo de Julius. Um colosso em forma de pera, de
    cabeça pequena e careca, ainda com o lenço vermelho de bolinhas de cozinheiro; chora sem parar,
    a boca de cima caída de tristeza. A fome abriu uma boca de verdade na barriga, rasgando o avental:
    dentes amarelos, língua roxa. Uma mão segura a concha de pau gigante; a outra, uma casinha meio
    comida. Musgo e cogumelos pelas costas; da lama dos pés saem gavinhas pretas com bocas pequenas.
    Atrás, a lua doente do pântano."""
    r = Retrato(S, S)
    rnd = random.Random(52)
    FUNDO = [0xB9BBA8, 0xC8CAB8, 0xD6D8C7, 0xE3E4D6]
    LUA = [0x3E4A1A, 0x56662A, 0x6E8236, 0x8CA046]
    SIL = 0xA3A694
    PELE = [0x1C2216, 0x283020, 0x3C4630, 0x566240, 0x748058, 0x929C70]
    BOCA = [0x1A0612, 0x3A0C24, 0x5E1A3A, 0x8A2E52, 0xB8507A]
    DENTE = [0x8E7A2E, 0xC4AE4E, 0xEEDD8A]
    PANO = [0x7A6E58, 0xA89A7C, 0xCEC2A2, 0xEAE0C4]
    LENCO = [0x5A0E10, 0x8E1A1C, 0xC42E2A]
    MADEIRA = [0x3A2210, 0x5E3A1C, 0x86582C, 0xB07C40]
    MUSGO = [0x2A3A12, 0x44601C, 0x6A8C2A]
    COGU = [0x6A2A1A, 0xA8482A, 0xE8D8B8]
    LAMA = [0x0E0C0A, 0x1E1A14, 0x2E2820]
    LAGRIMA = [0x6AA8B8, 0xBCE8F0]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 40, 30, LUA)
    # o pântano: chão alagado, juncos e casas tortas no fundo
    for x in range(S):
        r.f(x, 118, 0x7E8270)
        for y in range(119, S):
            r.f(x, y, 0x8E927E if (x + y) % 7 else 0x9EA28E)
    for (x0, alto, w) in ((4, 14, 9), (100, 11, 8), (114, 16, 10)):
        r.f_pixels(poligono([(x0, 118), (x0 + w, 118), (x0 + w, 118 - alto), (x0 + w / 2, 118 - alto - 5), (x0, 118 - alto)]), SIL)
    for x, alto in ((16, 18), (19, 13), (92, 15), (96, 20), (124, 12)):
        r.f_pixels(linha_grossa([(x, 119), (x + 1, 119 - alto)], 1.0), SIL)
        r.f_pixels(elipse(x + 1, 119 - alto, 1.0, 2.4), SIL)

    escurece = escuros(PELE, BOCA, DENTE, PANO, LENCO, MADEIRA, MUSGO, COGU, LAMA)

    # ---- as gavinhas de lama com boquinhas, saindo da água
    lama = r.peca('lama', linha=LAMA[0])
    for raiz, meio, ponta in (((28, 121), (20, 112), (24, 104)), ((100, 121), (108, 113), (104, 105))):
        cam = curva([raiz, meio, ponta], 6)
        tubo_pintado(r, lama, cam, lambda t: 1.9 * (1 - t) + 1.0, LAMA)
        bx, by = ponta
        pol(r, lama, elipse(bx, by - 1, 2.4, 2.6), LAMA[1])
        pol(r, lama, elipse(bx, by - 1.4, 1.4, 1.6), BOCA[2])
        r.recolorir([(int(bx - 1), int(by - 3)), (int(bx + 1), int(by - 3)), (int(bx), int(by + 0))], DENTE[2], so_de=[lama])

    # ---- o corpo de pera, com as costas de musgo e cogumelos
    corpo = r.peca('pele', linha=PELE[0])
    forma = sim([(64, 30), (57, 31.4), (52, 36), (46, 44), (38, 58), (33, 74), (32.6, 90), (36, 104), (44, 112), (54, 115.6), (64, 116)])
    cpix = pol(r, corpo, forma, PELE[3])
    volume(r, corpo, cpix, PELE[1:6], raio=12.0)
    # as dobras de gordura
    for y0, w in ((64, 26), (98, 25)):
        arco = [(64 - w, y0 - 4), (64 - w * 0.6, y0 + 1), (64, y0 + 2.4), (64 + w * 0.6, y0 + 1), (64 + w, y0 - 4)]
        risco(r, curva(arco, 5), PELE[1], [corpo])
        risco(r, [(x, y + 1) for x, y in curva(arco, 5)], PELE[4], [corpo])
    musgo = r.peca('musgo', linha=MUSGO[0])
    rm = random.Random(9)
    for (cx, cy, rx, ry) in ((38, 70, 5, 9), (90, 66, 6, 10), (35, 92, 4, 8), (93, 94, 4, 9), (46, 46, 5, 4), (82, 46, 5, 4)):
        mp = set()
        for _ in range(7):
            ox, oy = rm.uniform(-rx, rx) * 0.6, rm.uniform(-ry, ry) * 0.7
            mp |= elipse(cx + ox, cy + oy, rx * 0.55, ry * 0.45)
        mp &= cpix
        r.pintar(musgo, mp, MUSGO[1])
        r.recolorir({q for q in mp if (q[0] - 1, q[1] - 1) in mp and (q[0] - 2, q[1] - 2) not in mp}, MUSGO[2], so_de=[musgo])
        r.recolorir({q for q in mp if (q[0] + 1, q[1] + 1) not in mp}, MUSGO[0], so_de=[musgo])
    cogus = r.peca('cogu', linha=COGU[0])
    for (cx, cy, tam) in ((34, 64, 3.4), (31, 70, 2.4), (94, 60, 3.0), (97, 66, 2.2), (33, 88, 2.6)):
        pol(r, cogus, [(cx - 0.6, cy), (cx + 0.6, cy), (cx + 0.6, cy + tam), (cx - 0.6, cy + tam)], COGU[2])
        pol(r, cogus, elipse(cx, cy - 0.2, tam, tam * 0.6), COGU[1])
        r.recolorir([(int(cx - tam * 0.4), int(cy - tam * 0.3)), (int(cx + tam * 0.3), int(cy - tam * 0.1))], COGU[2], so_de=[cogus])

    # ---- o avental rasgado e a boca da barriga
    avental = r.peca('pano', linha=PANO[0])
    av = [(46, 56), (82, 56), (86, 80), (88, 104), (80, 100), (76, 108), (70, 101), (63, 110), (56, 100), (50, 107), (45.6, 99), (39.4, 104), (41, 80)]
    apix = pol(r, avental, av, PANO[2])
    volume(r, avental, apix, PANO[0:4], raio=6.0)
    for y in (58, 59):
        risco(r, [(45, y), (83, y)], LENCO[1], [avental])
    boca = r.peca('boca', linha=BOCA[0])
    forma_boca = [(44, 76), (52, 68.4), (64, 66.4), (76, 68.4), (84, 76), (80.6, 88), (72, 95), (64, 96.4), (56, 95), (47.4, 88)]
    bpix = pol(r, boca, forma_boca, BOCA[1])
    tinge(r, [(48, 78), (80, 78), (76.6, 88), (64, 92.6), (51.4, 88)], BOCA[0], [boca])
    pol(r, boca, [(55, 86), (64, 80.6), (73, 86), (70, 91), (64, 92), (58, 91)], BOCA[2], bpix)
    risco(r, [(58, 84.4), (64, 82), (70, 84.4)], BOCA[3], [boca])
    risco(r, [(64, 83), (64, 89.6)], BOCA[1], [boca])
    # a borda do rasgo do avental, em volta da boca
    borda = {q for q in elipse(64, 81, 22.6, 17.4)} - {q for q in elipse(64, 81, 20.4, 15.2)}
    r.recolorir(borda & apix, PANO[0], so_de=[avental])
    for k in range(9):
        a = math.pi * (0.06 + 0.88 * k / 8)
        x0, y0 = 64 + math.cos(a + math.pi) * 20.6, 81 - math.sin(a) * 14.6
        r.recolorir(linha_grossa([(x0, y0), (x0 + math.cos(a + math.pi) * 2.4, y0 - math.sin(a) * 2.4)], 1.0) & apix, PANO[0], so_de=[avental])
    dentes = r.peca('dente', linha=DENTE[0])
    for k in range(8):
        t = (k + 0.5) / 8
        x = 47 + t * 34
        yt = 70.6 - math.sin(t * math.pi) * 3.2
        comp = 5.4 - abs(t - 0.5) * 4
        pol(r, dentes, [(x - 2.2, yt), (x + 2.2, yt), (x + 0.3, yt + comp), (x - 0.3, yt + comp)], DENTE[1])
        risco(r, [(x - 1.4, yt + 0.6), (x - 0.2, yt + comp - 1)], DENTE[2], [dentes])
        yb = 93.4 - math.sin(t * math.pi) * 1.6
        comp = 4.6 - abs(t - 0.5) * 3.6
        pol(r, dentes, [(x - 2.0, yb), (x + 2.0, yb), (x + 0.3, yb - comp), (x - 0.3, yb - comp)], DENTE[1])
        r.recolorir([(int(x - 1), int(yb - 1))], DENTE[2], so_de=[dentes])

    # ---- as pernas curtas na lama
    for lado in (1, -1):
        pts = [(48, 110), (58, 111), (58.6, 119), (47.4, 119)]
        if lado < 0:
            pts = esp(pts)
        pp = pol(r, corpo, pts, PELE[2])
        volume(r, corpo, pp, PELE[1:5], raio=3.0)
    for x in range(30, 100):
        for y in (117, 118):
            if (x, y) in r.dono and r.dono[(x, y)] in (corpo.id, lama.id) and bayer(x, y) < 0.6:
                r.cor[(x, y)] = LAMA[2]

    # ---- os braços compridos: a concha de pau numa mão, a casinha comida na outra
    braco_la = r.peca('pele', linha=PELE[0])
    tubo_pintado(r, braco_la, curva([(88, 50), (100, 62), (104, 78), (103, 92)], 6), lambda t: 5.6 - t * 1.4, PELE[1:6])
    concha = r.peca('madeira', linha=MADEIRA[0])
    tubo_pintado(r, concha, curva([(99.4, 24), (102.6, 34), (103.6, 60), (103.4, 104)], 6), lambda t: 1.7, MADEIRA)
    bojo = {q for q in elipse(108, 22, 9.0, 8.0) if q[1] >= 22}
    r.pintar(concha, bojo, MADEIRA[2])
    volume(r, concha, bojo, MADEIRA, raio=4.0)
    boca_c = elipse(108, 22, 8.0, 2.2)
    r.pintar(concha, boca_c, 0x44601C)
    r.recolorir({q for q in boca_c if q[1] < 22}, 0x6A8C2A, so_de=[concha])
    risco(r, [(99.6, 22), (116.4, 22)], MADEIRA[3], [concha])
    for x, comp in ((111, 7), (114, 4)):
        r.pintar(concha, linha_grossa([(x, 27), (x, 27 + comp)], 0.7), 0x6A8C2A)
        r.pintar(concha, [(x, 27 + comp + 1)], 0x44601C)
    pol(r, braco_la, elipse(103, 94, 4.4, 4.0), PELE[3])
    volume(r, braco_la, elipse(103, 94, 4.4, 4.0), PELE[1:6], raio=2.4)
    risco(r, [(99.6, 94), (106.6, 94)], PELE[1], [braco_la])

    braco_ca = r.peca('pele', linha=PELE[0])
    tubo_pintado(r, braco_ca, curva([(40, 50), (28, 58), (22, 70), (24, 80)], 6), lambda t: 5.6 - t * 1.4, PELE[1:6])
    casa = r.peca('madeira', linha=MADEIRA[0])
    pol(r, casa, [(14, 72), (30, 72), (30, 84), (14, 84)], MADEIRA[2])
    pol(r, casa, [(12, 72.6), (22, 63), (32, 72.6)], LENCO[0])
    tinge(r, [(22, 63), (32, 72.6), (22, 72.6)], 0x3A0A0C, [casa])
    pol(r, casa, [(18.6, 76), (22, 76), (22, 84), (18.6, 84)], MADEIRA[0])
    pol(r, casa, [(25, 75.4), (28, 75.4), (28, 78.4), (25, 78.4)], 0xE8C060)
    # a mordida: um arco arrancado no canto de cima
    for q in elipse(31, 64, 7.0, 6.4):
        if r.dono.get(q) == casa.id:
            del r.dono[q]
            del r.cor[q]
    for k in range(5):
        a = math.pi * (0.55 + 0.35 * k / 4)
        x, y = 31 + math.cos(a) * 7.2, 64 - math.sin(a) * 6.6
        r.recolorir(linha_grossa([(x, y), (x + 1, y + 1)], 1.0), MADEIRA[0], so_de=[casa])
    mao = r.peca('pele', linha=PELE[0])
    pol(r, mao, elipse(24, 82, 5.0, 4.2), PELE[3])
    volume(r, mao, elipse(24, 82, 5.0, 4.2), PELE[1:6], raio=2.4)
    for x in (20.6, 23.6, 26.6):
        risco(r, [(x, 79.4), (x, 84)], PELE[1], [mao])

    # ---- a cabeça pequena e careca, o lenço de bolinhas, o choro
    cabeca = r.peca('pele', linha=PELE[0])
    hpix = pol(r, cabeca, elipse(64, 36, 9.4, 9.0), PELE[3])
    volume(r, cabeca, hpix, PELE[1:6], raio=5.0)
    lenco = r.peca('lenco', linha=LENCO[0])
    pol(r, lenco, [(54.6, 33), (56, 27.4), (60, 26), (64, 25.6), (68, 26), (72, 27.4), (73.4, 33), (64, 30.4)], LENCO[1])
    tinge(r, [(64, 25.6), (68, 26), (72, 27.4), (73.4, 33), (64, 30.4)], LENCO[0], [lenco])
    for xy in ((58, 29), (63, 27), (68, 28), (71, 31), (61, 30)):
        r.recolorir([xy], PANO[3], so_de=[lenco])
    pol(r, lenco, [(73, 31), (78.4, 34), (76.6, 36.4), (72.6, 34)], LENCO[1])
    pol(r, lenco, [(73, 33), (77, 38.6), (74.6, 39.4), (72, 35)], LENCO[0])
    # as órbitas fundas, as pupilas doentes, as lágrimas que não param e a boca caída que baba
    for ox, sentido in ((59.6, 1), (68.4, -1)):
        pol(r, cabeca, elipse(ox, 36.2, 2.4, 2.0), PELE[0])
        risco(r, [(ox - 2.8 * sentido, 34.0), (ox + 2.2 * sentido, 33.0)], PELE[1], [cabeca])
        r.recolorir([(int(ox), 36)], 0xD8E070, so_de=[cabeca])
        risco(r, [(ox, 38.4), (ox - sentido * 0.4, 44)], LAGRIMA[0], [cabeca])
        r.recolorir([(int(ox), 38)], LAGRIMA[1], so_de=[cabeca])
    pol(r, cabeca, [(59.6, 42.6), (61.6, 40.6), (66.4, 40.6), (68.4, 42.6), (67, 44), (61, 44)], BOCA[0])
    risco(r, [(61, 41.6), (67, 41.6)], DENTE[1], [cabeca])
    r.pintar(cabeca, linha_grossa([(62.6, 44), (62.4, 47.6)], 0.7), 0x8CA046)
    r.pintar(cabeca, [(62, 48)], 0xB8C870)
    for (x, y) in ((54, 50), (73, 52), (55, 56)):
        r.f_pixels(elipse(x, y, 0.9, 1.4) - set(r.dono), LAGRIMA[0])

    todas = [p_ for p_ in r.pecas]
    borda_escura(r, todas, escurece)
    particulas(r, rnd, 26, (6, 4, 122, 112), [0x6E8236, 0x8CA046, 0xB8C870])
    r.olhos = {(59, 36), (68, 36)}
    return r


# ---------------------------------------------------------------- Mamrak, da Ganância

def mamrak():
    """Mamrak, da Ganância, que foi Zenji, o ladrão do grupo de Julius. Um nobre alto e magro, de
    casaca violeta comprida bordada de ouro; o rosto é uma máscara de comédia dourada, sorrindo para
    sempre, e atrás dela só há escuro e dois olhos de moeda. Chifres de íbex dourados. Seis braços finos:
    um segura a moeda, outro a chave, outro a balança, outro a bolsa, outro o contrato, e o último aponta
    para quem lhe deve. As moedas flutuam em volta. Atrás, o disco verde-mar das águas do porto, e as
    estátuas de ouro dos que não pagaram."""
    r = Retrato(S, S)
    rnd = random.Random(63)
    FUNDO = [0xB4BCBA, 0xC3CAC8, 0xD2D8D6, 0xE0E5E3]
    MAR = [0x0C3A3E, 0x145256, 0x1E6A6C, 0x2E8684]
    SIL = 0x9EA8A6
    OURO = [0x4A300C, 0x7E5414, 0xB88422, 0xE6B440, 0xFFE68E]
    VIO = [0x16081E, 0x2A1036, 0x421A52, 0x5E2A70, 0x7C3E8E]
    NEGRO = [0x08060C, 0x141018, 0x221C28]
    PELE = [0x2A2230, 0x403448, 0x5A4C62]
    PAPEL = [0x9C8C6A, 0xD2C49E, 0xF2E8C8]
    RUBI = [0x5A0A14, 0xA0182A, 0xE0404E]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 46, 33, MAR)
    chao(r, 122, 0x7A8280, 0x929A98)
    # as estátuas de ouro dos devedores, em silhueta: gente ajoelhada, com as mãos para cima
    for x0, esc in ((10, 1.0), (24, 0.8), (104, 0.9), (118, 1.1)):
        base = 122
        r.f_pixels(poligono([(x0 - 5 * esc, base), (x0 + 5 * esc, base), (x0 + 4 * esc, base - 10 * esc), (x0 - 4 * esc, base - 10 * esc)]), SIL)
        r.f_pixels(elipse(x0, base - 13 * esc, 2.6 * esc, 2.8 * esc), SIL)
        r.f_pixels(linha_grossa([(x0 - 3 * esc, base - 9 * esc), (x0 - 4 * esc, base - 19 * esc)], 1.0 * esc + 0.4), SIL)
        r.f_pixels(linha_grossa([(x0 + 3 * esc, base - 9 * esc), (x0 + 4.4 * esc, base - 18 * esc)], 1.0 * esc + 0.4), SIL)

    escurece = escuros(OURO, VIO, NEGRO, PELE, PAPEL, RUBI)

    # ---- a casaca comprida, aberta embaixo como cauda
    casaca = r.peca('pano', linha=VIO[0])
    forma = sim([(64, 40), (56, 41), (49, 46), (47, 58), (47.6, 74), (45, 92), (41, 110), (38, 121), (48, 119), (54, 121), (58, 104), (64, 100)])
    cpx = pol(r, casaca, forma, VIO[2])
    volume(r, casaca, cpx, VIO[1:5], raio=6.0)
    # o forro de ouro na abertura e o bordado
    pol(r, casaca, [(58, 100), (64, 96), (70, 100), (73.6, 121), (64, 112), (54.4, 121)], NEGRO[1], cpx)
    for lado in (1, -1):
        borda = [(56.6, 52), (57.6, 74), (58, 100), (54.4, 121)]
        if lado < 0:
            borda = esp(borda)
        risco(r, borda, OURO[3], [casaca])
        for y in range(60, 116, 8):
            x = 52 if lado > 0 else 76
            desenho(r, casaca, x - 2, y, [".O.", "OoO", ".O."], {'O': OURO[2], 'o': OURO[4]})
    for y in range(44, 110, 5):
        r.recolorir([(int(48 + (y - 44) * -0.04), y)], OURO[2], so_de=[casaca])
    # o colete e a gravata de rubi
    colete = r.peca('pano', linha=NEGRO[0])
    pol(r, colete, [(58, 44), (70, 44), (69.4, 72), (64, 78), (58.6, 72)], NEGRO[2])
    for y in (52, 58, 64, 70):
        r.recolorir([(64, y)], OURO[3], so_de=[colete])
    pol(r, colete, [(61.6, 44), (66.4, 44), (65, 49), (63, 49)], RUBI[1])
    r.recolorir([(63, 45)], RUBI[2], so_de=[colete])
    # as pernas finas, de meias escuras e sapatos de fivela
    pernas = r.peca('pano', linha=NEGRO[0])
    for pts in ([(58, 98), (62.4, 98), (61.6, 118), (58.6, 118)],):
        for pp in (pts, esp(pts)):
            pol(r, pernas, pp, NEGRO[1])
    for pts in ([(55.4, 118), (62.4, 117.6), (62.6, 121.6), (54, 121.6)],):
        for pp in (pts, esp(pts)):
            pol(r, pernas, pp, NEGRO[0])
            r.recolorir([(int(pp[1][0]) - 2, 119)], OURO[3], so_de=[pernas])

    # ---- os seis braços finos, em leque, cada um com o seu tesouro
    bracos = r.peca('pano', linha=VIO[0])
    maos = r.peca('pele', linha=PELE[0])
    ombro_e, ombro_d = (50, 48), (78, 48)
    def braco(ombro, cotovelo, mao):
        tubo_pintado(r, bracos, curva([ombro, cotovelo, mao], 5), lambda t: 2.2 - t * 0.6, VIO[1:5])
        punho = linha_grossa([cotovelo, mao], 1.0)
        m = elipse(mao[0], mao[1], 2.2, 2.0)
        r.pintar(maos, m, PELE[1])
        r.recolorir({q for q in m if q[0] < mao[0] and q[1] < mao[1]}, PELE[2], so_de=[maos])
        return m
    # de cá (esquerda de quem olha): moeda no alto, chave no meio, bolsa embaixo
    braco((50, 47), (34, 38), (24, 24))
    braco((49, 52), (34, 54), (20, 50))
    braco((49, 58), (38, 70), (30, 80))
    # de lá: balança no alto, contrato no meio, o dedo que aponta embaixo
    braco((78, 47), (94, 38), (104, 26))
    braco((79, 52), (94, 56), (108, 52))
    braco((79, 58), (90, 70), (100, 78))
    tesouros = r.peca('ouro', linha=OURO[0])
    # a moeda grande
    disco_m = elipse(24, 18, 4.6, 4.6)
    r.pintar(tesouros, disco_m, OURO[3])
    r.recolorir(elipse(24, 18, 3.0, 3.0), OURO[2], so_de=[tesouros])
    desenho(r, tesouros, 23, 16, [".o", "oo", ".o", "oo"], {'o': OURO[4]})
    # a chave
    r.pintar(tesouros, linha_grossa([(18, 50), (10, 50)], 1.0), OURO[3])
    r.pintar(tesouros, elipse(20.6, 50, 2.0, 2.0) - elipse(20.6, 50, 0.8, 0.8), OURO[3])
    r.pintar(tesouros, [(10, 51), (10, 52), (12, 51), (12, 52)], OURO[3])
    # a bolsa pesada
    pol(r, tesouros, elipse(30, 87, 4.6, 4.4), 0x6A3A1C)
    pol(r, tesouros, [(28, 82), (32, 82), (31, 84), (29, 84)], 0x4A2810)
    desenho(r, tesouros, 28, 85, ["oOo", ".o."], {'o': OURO[3], 'O': OURO[4]})
    # a balança
    r.pintar(tesouros, linha_grossa([(104, 26), (104, 16)], 1.0), OURO[2])
    r.pintar(tesouros, linha_grossa([(97, 16), (111, 16)], 1.0), OURO[3])
    for bx in (97, 111):
        r.pintar(tesouros, linha_grossa([(bx, 16), (bx - 2, 21)], 0.8) | linha_grossa([(bx, 16), (bx + 2, 21)], 0.8), OURO[2])
        r.pintar(tesouros, poligono([(bx - 3, 21), (bx + 3, 21), (bx + 2, 23), (bx - 2, 23)]), OURO[3])
    r.pintar(tesouros, elipse(97, 20, 1.2, 1.0), RUBI[2])
    # o contrato, desenrolando
    contrato = r.peca('papel', linha=PAPEL[0])
    pol(r, contrato, [(108, 46), (118, 44), (120, 68), (116, 74), (110, 70)], PAPEL[2])
    for y in range(50, 68, 3):
        risco(r, [(111, y), (117, y - 1)], PAPEL[0], [contrato])
    pol(r, contrato, elipse(114, 70, 2.0, 2.0), RUBI[1])
    # o dedo que aponta (o anel)
    r.pintar(maos, linha_grossa([(100, 78), (106, 84)], 0.8), PELE[2])
    r.recolorir([(102, 80)], OURO[4], so_de=[maos])

    # ---- a gola alta e as dragonas de ouro
    gola = r.peca('ouro', linha=OURO[0])
    for pts in ([(56, 40), (50, 36), (47, 42), (50, 48), (57, 46)],):
        for pp in (pts, esp(pts)):
            gp = pol(r, gola, pp, VIO[3])
            volume(r, gola, gp, VIO[2:5], raio=2.0)
    drag = r.peca('ouro', linha=OURO[0])
    for pts in ([(57, 44), (48, 44), (44, 48), (46, 51), (56, 49)],):
        for pp in (pts, esp(pts)):
            dp = pol(r, drag, pp, OURO[2])
            volume(r, drag, dp, OURO[1:5], raio=2.0)
            for k in range(5):
                x = pp[2][0] + (k - 2) * 1.6 * (1 if pp is pts else -1)
                risco(r, [(x, 51), (x, 55)], OURO[2] if k % 2 else OURO[3])

    # ---- a cabeça: escuro, os olhos de moeda, a máscara de comédia que sorri, os chifres de íbex
    cabeca = r.peca('pele', linha=NEGRO[0])
    pol(r, cabeca, elipse(64, 32, 7.6, 9.0), NEGRO[1])
    chifres = r.peca('ouro', linha=OURO[0])
    for c in ([(59, 26), (54, 18), (52.4, 9), (55, 2)],):
        for cc in (c, esp(c)):
            px = tubo_pintado(r, chifres, curva(cc, 6), lambda t: 2.8 * (1 - t) + 0.6, OURO[1:5])
            anel = {q for q in px if q[1] % 3 == 0}
            r.recolorir(anel, OURO[1], so_de=[chifres])
    mascara = r.peca('ouro', linha=OURO[0])
    mforma = sim([(64, 24.4), (59.4, 25), (56.6, 28), (56, 33), (57.4, 38), (60.4, 41.6), (64, 42.6)])
    mp = pol(r, mascara, mforma, OURO[3])
    volume(r, mascara, mp, OURO[1:5], raio=3.4)
    # os olhos: dois arcos sorridentes recortados, e no escuro as moedas
    for ox in (60, 68):
        furo = {q for q in elipse(ox, 32, 2.6, 2.0) if q[1] <= 32}
        r.recolorir(furo & mp, NEGRO[0], so_de=[mascara])
        r.recolorir([(ox, 31), (ox - 1, 31)], OURO[4], so_de=[mascara])
    # o sorriso largo
    sorriso = [(57.6, 35.6), (60, 38.4), (64, 39.6), (68, 38.4), (70.4, 35.6)]
    risco(r, curva(sorriso, 5), NEGRO[0], [mascara], larg=1.4)
    risco(r, [(58.6, 34.4), (57.6, 35.6)], NEGRO[0], [mascara])
    risco(r, [(69.4, 34.4), (70.4, 35.6)], NEGRO[0], [mascara])
    for ox in (58.6, 69.4):
        r.recolorir([(int(ox), 34)], RUBI[2], so_de=[mascara])

    # ---- as moedas que flutuam
    moedas = r.peca('ouro', linha=OURO[0])
    for (x, y) in ((36, 14), (88, 10), (14, 34), (116, 36), (40, 98), (90, 96), (18, 66), (112, 88), (78, 18), (50, 12)):
        m = elipse(x, y, 1.8, 1.8)
        r.pintar(moedas, m, OURO[3])
        r.recolorir([(x - 1, y - 1)], OURO[4], so_de=[moedas])

    todas = [p_ for p_ in r.pecas]
    borda_escura(r, todas, escurece)
    halo(r, disco_m, [lambda x, y, c: mistura(c, OURO[4], 0.5), lambda x, y, c: mistura(c, OURO[3], 0.25)], na_figura=False)
    particulas(r, rnd, 22, (6, 4, 122, 118), [OURO[3], OURO[4]])
    r.olhos = {(59, 31), (60, 31), (67, 31), (68, 31)}
    return r


# ---------------------------------------------------------------- Lucendra, da Soberba

def lucendra():
    """Lucendra, da Soberba, que foi Ruri, a sacerdotisa do grupo de Julius, a única que serve Paimon
    sabendo de tudo. Uma sacerdotisa caída que virou rainha-demônio e flutua acima das nuvens: atrás
    dela, o sol da Deusa apagado, um eclipse negro de borda vermelha. A auréola virou um anel de espinhos
    negros, partido; as asas são seis lascas de vidro negro. Chifres de obsidiana e a coroa de chifres
    com a pedra de sangue. O cabelo comprido azul-lápis (Ruri é a pedra azul). O rosto de porcelana,
    rachado, de olhos negros com pupila vermelha, olhando de cima, e as lágrimas de tinta. O vestido é
    negro, com o espartilho, a estola cor de sangue e a barra de espinhos; embaixo, ele vira tinta. As
    mãos de garras ainda rezam, com o rosário negro, e o pendente é o sol negro."""
    r = Retrato(S, S)
    rnd = random.Random(74)
    FUNDO = [0xB8B6C4, 0xC7C5D2, 0xD6D4DF, 0xE4E2EB]
    ECLIPSE = [0x0A0818, 0x130F26, 0x1E1838, 0x9A2A5A]
    NUVEM = [0x8E8AA2, 0xA8A4BA]
    OBS = [0x06050C, 0x120F22, 0x221C3A, 0x3A2E5E, 0x6E5AA6]
    CABELO = [0x0E1438, 0x18245C, 0x243882, 0x3456AE, 0x5278D0]
    PELE = [0x6E5E86, 0x9A8CB0, 0xC4B8D6, 0xE6E0EE]
    VESTE = [0x0C0916, 0x171226, 0x251D3A, 0x392C56]
    TINTA = [0x08060E, 0x16121E, 0x26202E]
    SANGUE = [0x3A0A1E, 0x5E1230, 0x8A1E44, 0xD0305A, 0xFF7A9A]
    PIRITA = 0xB08024
    BOCA = 0x2A0820

    fundo_ficha(r, FUNDO)
    disco(r, 64, 46, 33, ECLIPSE)
    for (x, y) in ((44, 22), (80, 20), (88, 30), (40, 40), (92, 52), (36, 58), (86, 66)):
        r.f(x, y, ECLIPSE[2])
    for (cx, cy, rx, ry) in ((18, 119, 18, 6), (50, 123, 20, 6), (86, 121, 18, 6), (114, 118, 16, 6), (64, 128, 44, 5)):
        r.f_pixels(elipse(cx, cy, rx, ry), NUVEM[1])
    for (cx, cy, rx, ry) in ((20, 122, 14, 4), (88, 124, 14, 4), (50, 126, 16, 3)):
        r.f_pixels(elipse(cx, cy, rx, ry), NUVEM[0])

    escurece = escuros(OBS, CABELO, PELE, VESTE, TINTA, SANGUE)

    # ---- a auréola que virou um anel de espinhos negros, partido, e os cacos que flutuam
    aureola = r.peca('obsidiana', linha=OBS[0])
    anel = elipse(64, 17, 15, 14) - elipse(64, 17, 12.4, 11.4)
    quebra = lambda q: q[0] >= 70 and q[1] <= 7
    anel = {q for q in anel if not quebra(q)}
    r.pintar(aureola, anel, OBS[2])
    r.recolorir({q for q in anel if (q[0] - 64) * -0.6 + (q[1] - 17) * -0.8 > 7}, OBS[3], so_de=[aureola])
    r.recolorir({q for q in anel if (q[0] - 64) * -0.6 + (q[1] - 17) * -0.8 < -8}, OBS[1], so_de=[aureola])
    for k in range(16):
        a = -math.pi / 2 + k * math.pi * 2 / 16 + 0.1
        bx, by = 64 + math.cos(a) * 14.4, 17 + math.sin(a) * 13.4
        if quebra((int(bx), int(by))) or quebra((int(bx) - 2, int(by) + 2)):
            continue
        tam = 4.6 if k % 2 == 0 else 2.8
        espinho(r, aureola, (bx, by), (bx + math.cos(a) * tam, by + math.sin(a) * tam), 1.2, OBS[1:5])
    for pts in ([(78, 1), (84, 2.4), (82.6, 5.4), (77, 4)], [(88, 8), (91.6, 10.4), (89, 12), (86.4, 10)]):
        pol(r, aureola, pts, OBS[3])
    fendas = set()
    for (x, y) in ((50, 12), (51, 13), (57, 4), (58, 4), (76, 24), (77, 25), (52, 26), (53, 27)):
        if (x, y) in anel:
            r.recolorir([(x, y)], SANGUE[2], so_de=[aureola])
            fendas.add((x, y))

    # ---- as seis asas de lascas de vidro negro, em leque, com o brilho violeta
    asas = r.peca('obsidiana', linha=OBS[0])
    for base, ponta, w in (((56, 46), (24, 12), 5.6), ((54, 54), (8, 40), 5.4), ((55, 62), (14, 78), 4.6)):
        for b, pp in ((base, ponta), (esp([base])[0], esp([ponta])[0])):
            pix = pol(r, asas, mecha(b, pp, w, 0.0, bojo=0.5), OBS[2])
            (bx, by), (tx, ty) = b, pp
            comp = math.hypot(tx - bx, ty - by)
            nx, ny = -(ty - by) / comp, (tx - bx) / comp
            for (x, y) in pix:
                lado = (x + 0.5 - bx) * nx + (y + 0.5 - by) * ny
                r.cor[(x, y)] = OBS[3] if (nx * LUZ[0] + ny * LUZ[1]) * lado < 0 else OBS[1]
            risco(r, [(bx + (tx - bx) * 0.2, by + (ty - by) * 0.2), (bx + (tx - bx) * 0.97, by + (ty - by) * 0.97)], OBS[4], [asas])
            for f in (0.45, 0.7):
                px_, py_ = bx + (tx - bx) * f, by + (ty - by) * f
                r.recolorir(linha_grossa([(px_ + nx * w * 0.5, py_ + ny * w * 0.5), (px_ - nx * w * 0.5, py_ - ny * w * 0.5)], 0.5), OBS[0], so_de=[asas])

    # ---- o véu negro, que cai pelas costas
    veu = r.peca('pano', linha=TINTA[0])
    pol(r, veu, sim([(64, 13.6), (57.6, 15), (53, 21), (51.4, 30), (49.6, 44), (46, 56), (64, 54)]), TINTA[1])
    tinge(r, [(64, 13.6), (70.4, 15), (75, 21), (76.6, 30), (78.4, 44), (82, 56), (64, 54)], TINTA[0], [veu])

    # ---- o cabelo azul-lápis, com os pontinhos de pirita
    cabelo = r.peca('cabelo', linha=CABELO[0])
    locks = [((58, 22), (49, 50), (44, 84), 4.8, 0.10), ((59, 24), (52, 54), (49, 94), 4.2, 0.06),
             ((60, 26), (54, 46), (53, 70), 3.4, 0.0)]
    for raiz, meio, ponta, w, cv in locks:
        for lado in (1, -1):
            pts = [raiz, meio, ponta] if lado > 0 else esp([raiz, meio, ponta])
            px = tubo_pintado(r, cabelo, curva(pts, 6), lambda t, w=w: w * (1 - t) ** 0.7 + 0.6, CABELO[1:5])
            for q in px:
                if r.dono.get(q) == cabelo.id and bayer(q[0] * 5 + 3, q[1] * 3) < 0.018:
                    r.cor[q] = PIRITA

    # ---- o vestido negro: o espartilho, a barra de espinhos e, embaixo, a tinta
    veste = r.peca('pano', linha=VESTE[0])
    forma = sim([(64, 46), (57.6, 47), (53.6, 51), (53, 60), (55, 68), (52.4, 80), (47, 93), (41, 106), (64, 106)])
    mpx = pol(r, veste, forma, VESTE[2])
    volume(r, veste, mpx, VESTE, raio=6.0)
    for x0, x1 in ((58, 54.6), (61, 59.6), (67, 68.4), (70, 73.4)):
        risco(r, [(x0, 70), (x1, 104)], VESTE[0], [veste])
    espartilho = poligono([(56.6, 58), (71.4, 58), (70.4, 69), (64, 71.6), (57.6, 69)]) & mpx
    r.recolorir(espartilho, SANGUE[0], so_de=[veste])
    relevo(r, veste, espartilho, SANGUE[1], VESTE[0])
    for y in range(60, 70, 2):
        r.recolorir([(62, y), (66, y + 1)], VESTE[3], so_de=[veste])
        r.recolorir([(63, y + 1), (64, y + 1), (65, y)], VESTE[3], so_de=[veste])
    for x in range(44, 85):
        y = 98 + (2 if (x // 3) % 2 else 0)
        r.recolorir([(x, y)], OBS[4] if x % 3 == 0 else OBS[3], so_de=[veste])
        if x % 6 == 0:
            r.recolorir([(x, y - 1), (x, y - 2)], OBS[3], so_de=[veste])
    tinta = r.peca('pano', linha=TINTA[0])
    franja = [(42, 100), (86, 100), (92, 112), (88, 110), (89, 121), (84, 112), (81, 126), (77, 113), (73, 122), (69, 112),
              (65, 127), (62, 113), (58, 123), (54, 112), (50, 125), (46, 111), (41, 120), (40, 110), (36, 112)]
    pol(r, tinta, franja, TINTA[1])
    tinge(r, [(64, 100), (86, 100), (92, 112), (88, 110), (89, 121), (84, 112), (81, 126), (77, 113), (73, 122), (69, 112), (65, 127), (64, 127)], TINTA[0], [tinta])
    risco(r, [(43, 101), (85, 101)], TINTA[2], [tinta])
    for (x, y) in ((40, 114), (52, 117), (75, 119), (91, 116), (60, 120), (83, 121)):
        r.pintar(tinta, elipse(x, y + 4, 0.8, 1.2), TINTA[1])
    # a estola cor de sangue, com os espinhos bordados e as pontas em franja
    estola = r.peca('pano', linha=SANGUE[0])
    for lado in (1, -1):
        e_ = [(57.6, 47), (60.4, 47.6), (60, 70), (60.8, 92), (57.6, 93.4), (56.6, 70)]
        e_ = e_ if lado > 0 else esp(e_)
        ep = pol(r, estola, e_, SANGUE[1])
        tinge(r, [(e_[0][0], 47), (e_[0][0] + lado * 1.2, 47), (e_[5][0] + lado * 1.2, 70), (e_[3][0] - lado * 1.6, 92), (e_[4][0], 93.4)], SANGUE[2], [estola])
        for y in range(52, 90, 5):
            xm = 58.6 if lado > 0 else 69.4
            r.recolorir([(int(xm), y), (int(xm) + lado, y + 1), (int(xm), y + 2)], SANGUE[0], so_de=[estola])
        for k in range(3):
            xb = (57.8 + k * 1.2) if lado > 0 else (70.2 - k * 1.2)
            r.pintar(estola, linha_grossa([(xb, 93), (xb, 96 + (k % 2))], 0.5), SANGUE[0])

    # ---- os braços dobrados, as mãos de garras que rezam, o rosário negro e o sol negro
    bracos = r.peca('pano', linha=VESTE[0])
    for lado in (1, -1):
        manga = [(54, 50), (49, 58), (46.4, 72), (49.6, 76), (52, 72), (60.6, 66), (58, 60), (56.6, 53)]
        manga = manga if lado > 0 else esp(manga)
        mg = pol(r, bracos, manga, VESTE[2])
        volume(r, bracos, mg, VESTE[0:4], raio=3.0)
        forro = [(46.6, 72), (49.6, 76), (52, 72), (50, 70.6)]
        pol(r, bracos, forro if lado > 0 else esp(forro), SANGUE[1])
        punho = [(58.4, 64.4), (61.4, 62.6), (61.8, 67.6), (59.6, 68.6)]
        pol(r, bracos, punho if lado > 0 else esp(punho), SANGUE[2])
    maos = r.peca('pele', linha=PELE[0])
    pol(r, maos, [(61.6, 67), (61.4, 61), (62.4, 57.6), (64, 56.2), (65.6, 57.6), (66.6, 61), (66.4, 67), (64, 68)], PELE[2])
    tinge(r, [(64, 56.2), (65.6, 57.6), (66.6, 61), (66.4, 67), (64, 68)], PELE[1], [maos])
    tinge(r, [(62.4, 58.4), (63.4, 57.4), (63.4, 62), (62.4, 62)], PELE[3], [maos])
    risco(r, [(64, 57.4), (64, 67.4)], PELE[0], [maos])
    garras = r.peca('obsidiana', linha=OBS[0])
    for b_, p_ in (((63.2, 57.4), (62.4, 51.6)), ((64.8, 57.4), (65.6, 51.6)), ((62.2, 59.6), (60.2, 55.4)), ((65.8, 59.6), (67.8, 55.4))):
        espinho(r, garras, b_, p_, 0.8, OBS[1:5])
    rosario = r.peca('obsidiana', linha=OBS[0])
    for k in range(15):
        a = math.pi * (0.08 + 0.84 * k / 14)
        x, y = 64 + math.cos(a) * 6.6, 67 + math.sin(a) * 8.6
        r.pintar(rosario, elipse(x, y, 0.8, 0.8), OBS[2] if k % 4 else SANGUE[2])
    sol = r.peca('obsidiana', linha=OBS[0])
    r.pintar(sol, linha_grossa([(64, 75.6), (64, 78)], 0.6), OBS[2])
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        espinho(r, sol, (64 + math.cos(a) * 3.4, 82 + math.sin(a) * 3.4), (64 + math.cos(a) * 7.2, 82 + math.sin(a) * 7.2), 1.0, OBS[1:5])
    coroa_sol = elipse(64, 82, 4.0, 4.0)
    r.pintar(sol, coroa_sol, SANGUE[3])
    sp = elipse(64, 82, 3.0, 3.0)
    r.pintar(sol, sp, OBS[0])
    r.recolorir([(62, 80), (63, 80)], OBS[2], so_de=[sol])
    anel_sol = coroa_sol - sp

    # ---- o rosto de porcelana, rachado, olhando de cima: olhos negros de pupila vermelha
    rosto = r.peca('pele', linha=PELE[0])
    pol(r, rosto, sim([(64, 19.6), (59.4, 21), (57.4, 25.6), (57.6, 31), (59.6, 35.6), (62, 38.2), (64, 38.8)]), PELE[2])
    tinge(r, [(64, 19.6), (68.6, 21), (70.6, 25.6), (70.4, 31), (68.4, 35.6), (66, 38.2), (64, 38.8)], PELE[1], [rosto])
    tinge(r, [(58.4, 24), (61, 22), (61.6, 27), (59, 30)], PELE[3], [rosto])
    for pts in ([(64, 17.6), (59.6, 19.6), (57.4, 26)], [(64, 17.6), (68.4, 19.6), (70.6, 26)], [(64, 18), (61.4, 23.4)],
                [(58, 20), (55.6, 30), (56.4, 42)], [(70, 20), (72.4, 30), (71.6, 42)]):
        tubo_pintado(r, cabelo, curva(pts, 4), lambda t: 1.9 * (1 - t) + 0.7, CABELO[2:5])
    risco(r, [(58.6, 26), (60.6, 25), (62.6, 25.6)], CABELO[0], [rosto])
    risco(r, [(65.4, 25.6), (67.4, 25), (69.4, 26)], CABELO[0], [rosto])
    olhos = set()
    for olho, iris in (([(59, 28.4), (60.6, 27.6), (62.6, 28.2), (62.4, 29.4), (60, 29.6)], (61, 28)),
                       ([(65.4, 28.2), (67.4, 27.6), (69, 28.4), (68, 29.6), (65.6, 29.4)], (66, 28))):
        r.recolorir(poligono(olho), OBS[0], so_de=[rosto])
        r.recolorir([iris], SANGUE[3], so_de=[rosto])
        olhos.add(iris)
    r.recolorir(linha_grossa([(59.4, 30.4), (62, 30.6)], 0.5), PELE[1], so_de=[rosto])
    r.recolorir(linha_grossa([(66, 30.6), (68.6, 30.4)], 0.5), PELE[0], so_de=[rosto])
    r.recolorir([(64, 32), (64, 33)], PELE[1], so_de=[rosto])
    risco(r, [(62, 35.2), (64, 35.6), (66.4, 34.8)], BOCA, [rosto])
    r.recolorir([(63, 36)], PELE[1], so_de=[rosto])
    for a_, b_ in (((60.4, 30), (60, 38)), ((67.6, 30), (68.2, 36.6))):
        risco(r, [a_, b_], TINTA[1], [rosto])
        r.recolorir([(int(b_[0]), int(b_[1]))], TINTA[0], so_de=[rosto])
    risco(r, [(66.6, 20.4), (65.4, 23), (66.4, 24.6), (65.6, 26.6)], PELE[0], [rosto])
    # os chifres de obsidiana e a coroa de chifres, com a pedra de sangue
    chifres = r.peca('obsidiana', linha=OBS[0])
    for cc in ([(59.4, 21), (55, 17.6), (52.6, 12), (54, 5.6)], esp([(59.4, 21), (55, 17.6), (52.6, 12), (54, 5.6)])):
        px = tubo_pintado(r, chifres, curva(cc, 5), lambda t: 2.3 * max(0.0, 1 - t) ** 0.6 + 0.5, OBS[1:5])
        for (x, y), (t, s_, nx, ny) in px.items():
            if r.dono.get((x, y)) == chifres.id and (t * 9) % 1 < 0.18 and t < 0.8:
                r.cor[(x, y)] = OBS[1]
    diadema = r.peca('obsidiana', linha=OBS[0])
    for k in range(7):
        a = math.pi * (1.12 + 0.76 * k / 6)
        bx, by = 64 + math.cos(a) * 6.4, 20 + math.sin(a) * 2.6
        tam = 3.6 if k in (0, 6) else (8.6 if k == 3 else 3.2)
        espinho(r, diadema, (bx, by), (bx + math.cos(a) * tam * 0.5, by + math.sin(a) * tam), 1.4, OBS[1:5])
    pedra = elipse(64, 18.4, 1.4, 1.2)
    pol(r, diadema, pedra, SANGUE[2])
    r.recolorir([(63, 18)], SANGUE[4], so_de=[diadema])

    todas = [p_ for p_ in r.pecas]
    borda_escura(r, todas, escurece)
    halo(r, anel_sol, [lambda x, y, c: SANGUE[0] if c in VESTE or c in TINTA else c], no_fundo=False)
    halo(r, olhos | fendas | pedra, [lambda x, y, c: SANGUE[1] if c in OBS[:3] or c == TINTA[1] else c], no_fundo=False)
    particulas(r, rnd, 22, (6, 4, 122, 110), [ECLIPSE[3], OBS[3], OBS[4]])
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- os Altos Demônios
# Cada Arquidemônio tem dois. Eles são figuras estranhas e quietas, de silhueta simples e poucas cores,
# com um selo pequeno atrás da cabeça na cor do seu senhor.

def ficha_alto(r, fundo, selo, cy=40, raio=21, sombra=(64, 121, 26)):
    fundo_ficha(r, fundo)
    disco(r, 64, cy, raio, selo)
    sx, sy, srx = sombra
    r.f_pixels(elipse(sx, sy, srx, 2.6), tom(fundo, 0.0, 0, 0))


SELO_IRA = [0x9A4A2A, 0xAE5C34, 0xC2703E, 0xD8884C]
SELO_GULA = [0x6A7A3A, 0x7C8E46, 0x8EA052, 0xA2B462]
SELO_GANANCIA = [0x2E6E6C, 0x3A8280, 0x489694, 0x5AAAA6]
SELO_SOBERBA = [0x3A3680, 0x48449A, 0x5652B0, 0x6662C4]


def rhazor():
    """Rhazor, o Carniceiro (Ira, sob Karzog): a raiva que não pensa. Um açougueiro-demônio enorme e
    encurvado, de pele cinza de cadáver, cheia de costuras e cicatrizes, com ganchos de carne cravados
    nos ombros. Na cabeça, o capuz de couro pregado e a máscara de crânio de javali: o focinho comprido,
    as presas enormes e os olhos em brasa; atrás, a crina de javali. O avental de couro sujo de sangue,
    com a marca de uma mão; no cinto, as facas e o gancho com a carne. Cascos fendidos. Um cutelo
    enferrujado pende, pingando; o outro está erguido sobre o ombro. Avança em linha reta e não para."""
    r = Retrato(S, S)
    rnd = random.Random(81)
    FUNDO = [0xC2B8AE, 0xCFC6BC, 0xDBD3CA, 0xE6E0D8]
    PELE = [0x1A1218, 0x2E2228, 0x46363A, 0x625052, 0x806A68]
    OSSO = [0x6E6656, 0x9E9680, 0xCEC6AE, 0xF2ECD8]
    COURO = [0x140E0A, 0x261A12, 0x3E2C1C, 0x5A4028]
    LINHO = [0x241A16, 0x3A2C24, 0x523E32, 0x6C5444]
    ACO = [0x2A2A32, 0x4A4A56, 0x7A7A88, 0xB4B4C2, 0xECECF6]
    FERRUGEM = [0x5A2E16, 0x8E4E26]
    SANGUE = [0x4A060C, 0x8A1218, 0xC02028, 0xF0503C]
    GORDURA = 0xE6D6C0
    BRASA = 0xFFC090
    CICATRIZ = 0x9A5A5E
    ficha_alto(r, FUNDO, SELO_IRA, cy=34, raio=24, sombra=(64, 121, 42))
    escurece = escuros(PELE, OSSO, COURO, LINHO, ACO, SANGUE)

    # ---- a crina de javali, atrás da cabeça
    crina = r.peca('couro', linha=COURO[0])
    for (bx, by, tx, ty, w) in ((56, 20, 50, 4, 3.6), (61, 17, 59.6, 1, 3.4), (66, 17, 69, 0.4, 3.6), (71, 20, 78, 5, 3.4),
                                (52, 25, 42, 14, 3.0), (76, 25, 86, 13, 3.0), (49, 32, 38, 26, 2.6), (79, 32, 91, 25, 2.6)):
        espinho(r, crina, (bx, by), (tx, ty), w, COURO, curva_=1.2 if tx < 64 else -1.2)

    # ---- as pernas curtas e os cascos fendidos
    pernas = r.peca('pele', linha=PELE[0])
    for pts in ([(46, 92), (60, 92), (60.4, 106), (47.4, 106)],):
        for pp in (pts, esp(pts)):
            lp = pol(r, pernas, pp, PELE[2])
            volume(r, pernas, lp, PELE[1:5], raio=3.0)
    cascos = r.peca('couro', linha=COURO[0])
    for pts in ([(46, 105), (60.6, 105), (61.4, 113), (58.6, 120.6), (54.4, 120.6), (53.2, 116), (52, 120.6), (47.4, 120.6), (44.6, 113)],):
        for pp in (pts, esp(pts)):
            cp_ = pol(r, cascos, pp, COURO[1])
            volume(r, cascos, cp_, COURO, raio=2.0)
            r.recolorir(linha_grossa([pp[0], pp[1]], 0.8), COURO[3], so_de=[cascos])

    # ---- o tronco enorme, encurvado, com as costuras
    tronco = r.peca('pele', linha=PELE[0])
    tp = pol(r, tronco, sim([(64, 28), (54, 28.6), (43, 32), (34, 40), (32, 52), (35, 66), (40, 80), (44, 94), (50, 100), (64, 102)]), PELE[2])
    volume(r, tronco, tp, PELE[1:5], raio=10.0)
    def costura(pts, pecas):
        risco(r, curva(pts, 6), CICATRIZ, pecas)
        linha = linha_grossa(curva(pts, 6), 0.5)
        lista = sorted(linha, key=lambda q: (q[1], q[0]))
        for i, (x, y) in enumerate(lista):
            if i % 3 == 0:
                r.recolorir([(x - 1, y), (x + 1, y)], PELE[0], so_de=pecas)
    costura([(40, 40), (46, 50), (47, 62)], [tronco])
    costura([(88, 38), (84, 48), (86, 58)], [tronco])
    for sem in ((38, 58, 1.2), (90, 70, 2.0)):
        r.recolorir(rachaduras([sem], tp, random.Random(int(sem[0])), passos=(5, 9)), SANGUE[0], so_de=[tronco])

    # ---- o avental de couro, sujo: os respingos, as escorridas e a marca de uma mão
    avental = r.peca('pano', linha=LINHO[0])
    ap = pol(r, avental, [(50, 44), (78, 44), (82, 70), (85, 104), (77, 100), (71, 106), (64, 101), (57, 107), (51, 100), (43, 104), (46, 70)], LINHO[2])
    volume(r, avental, ap, LINHO, raio=6.0)
    for x in (55, 63, 72):
        risco(r, [(x, 76), (x - 1 + (x % 3), 100)], LINHO[1], [avental])
    rm = random.Random(4)
    for (x0, y0, x1, y1) in ((76, 46, 60, 64), (80, 60, 66, 72), (70, 50, 58, 54)):
        for k in range(9):
            t = k / 8
            x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
            gota = elipse(x + rm.uniform(-1, 1), y + rm.uniform(-1, 1), 1.6 * (1 - t) + 0.6, 1.2 * (1 - t) + 0.5) & ap
            r.recolorir(gota, SANGUE[2] if t < 0.5 else SANGUE[1], so_de=[avental])
    for (x, y0, y1) in ((60, 64, 82), (66, 72, 96), (70, 58, 74), (57, 66, 76), (76, 74, 101)):
        r.recolorir(linha_grossa([(x, y0), (x, y1)], 0.8) & ap, SANGUE[1], so_de=[avental])
        r.recolorir([(x, y0)], SANGUE[3], so_de=[avental])
        r.recolorir([(x, y1)], SANGUE[2], so_de=[avental])
    mao_s = elipse(52, 90, 2.8, 3.2)
    for k, dx in enumerate((-2.0, -0.6, 0.8, 2.2)):
        mao_s |= linha_grossa([(52 + dx, 87.6), (52 + dx * 1.2, 82.6 - (1 if k in (1, 2) else 0))], 1.2)
    mao_s |= linha_grossa([(54.6, 90), (57, 88)], 1.2)
    r.recolorir(mao_s & ap, SANGUE[1], so_de=[avental])
    r.recolorir({q for q in mao_s & ap if q[1] < 89}, SANGUE[2], so_de=[avental])

    # ---- o cinto, as facas e o gancho com a carne
    cinto = r.peca('couro', linha=COURO[0])
    pol(r, cinto, [(44, 70), (84, 70), (85, 75.4), (43, 75.4)], COURO[2])
    risco(r, [(44.6, 70.6), (83.4, 70.6)], COURO[3], [cinto])
    pol(r, cinto, [(61, 69.4), (67, 69.4), (67, 76), (61, 76)], FERRUGEM[1])
    r.recolorir(poligono([(62.6, 71), (65.4, 71), (65.4, 74.4), (62.6, 74.4)]), COURO[0], so_de=[cinto])
    facas = r.peca('aco', linha=ACO[0])
    for (x, inc) in ((48, -1.4), (51.6, -0.4), (78.4, 1.2)):
        r.pintar(facas, linha_grossa([(x, 72), (x + inc, 64)], 1.6), COURO[2])
        r.pintar(facas, [(int(x + inc), 63)], ACO[3])
        r.pintar(facas, linha_grossa([(x - 1.6, 71.6), (x + 1.6, 71.6)], 0.8), ACO[2])
    elos = r.peca('aco', linha=ACO[0])
    corrente(r, elos, (46, 76), (40, 96), [ACO[3], ACO[2]])
    r.pintar(elos, linha_grossa(curva([(40, 96), (38.6, 101), (41.4, 103.4), (43.4, 100.6)], 4), 0.9), ACO[3])
    carne = r.peca('carne', linha=SANGUE[0])
    cp2 = pol(r, carne, [(36, 99), (44, 98.4), (46, 106), (42, 113), (35, 111), (33.6, 104)], SANGUE[1])
    tinge(r, [(36, 99), (44, 98.4), (45, 102), (35, 103)], SANGUE[2], [carne])
    tinge(r, [(38, 104), (42, 104), (41, 109), (37.6, 108)], GORDURA, [carne])
    risco(r, [(38, 110), (43, 105)], OSSO[2], [carne])
    r.pintar(carne, linha_grossa([(40, 113), (40, 117)], 0.6), SANGUE[1])

    # ---- o braço de cá pende com o cutelo, que pinga
    bracos = r.peca('pele', linha=PELE[0])
    tubo_pintado(r, bracos, curva([(40, 40), (31, 56), (27, 72)], 6), lambda t: 7.0 + 2.2 * math.sin(math.pi * min(1.0, t * 1.2)), PELE[1:5])
    antebraco = tubo_pintado(r, bracos, curva([(27, 72), (24.4, 84), (23.4, 94)], 6), lambda t: 8.0 - t * 2.0, PELE[1:5])
    costura([(34, 48), (28, 62)], [bracos])
    for pts in ([(37, 44), (31.6, 52), (30.6, 60)], [(31, 64), (27.6, 70)], [(24.6, 76), (22.6, 82)]):
        risco(r, curva(pts, 4), PELE[1], [bracos])
    for pts in ([(36.6, 46), (31.4, 53.6)], [(27, 74), (25, 78)]):
        risco(r, pts, PELE[4], [bracos])
    r.recolorir(rachaduras([(30, 56, 1.6), (26, 66, 1.4)], {q for q, d in r.dono.items() if d == bracos.id}, random.Random(12), passos=(4, 7)),
                0x6A2A34, so_de=[bracos])
    braco_d = r.peca('couro', linha=COURO[0])
    for (q, (t, s_, nx, ny)) in antebraco.items():
        if 0.34 < t < 0.78 and r.dono.get(q) == bracos.id:
            r.pintar(braco_d, [q], COURO[3] if s_ < -0.4 else (COURO[2] if s_ < 0.3 else COURO[1]))
    for (x, y) in ((20, 82), (26, 81), (21, 88), (27, 87)):
        r.pintar(braco_d, [(x, y)], ACO[3])
    for y in (78, 84, 90):
        corrente(r, elos, (17, y + 3), (31, y - 3), [ACO[3], ACO[2]], elo=2.6)
    cutelos = r.peca('aco', linha=ACO[0])
    pol(r, cutelos, [(21.4, 98), (25.6, 98), (25.6, 104), (21.4, 104)], COURO[2])
    lam = [(10, 103), (33, 103), (34, 120), (16, 123.4), (9, 119)]
    lp = pol(r, cutelos, lam, ACO[2])
    tinge(r, [(10, 103), (33, 103), (33.2, 106.6), (10, 106.6)], ACO[3], [cutelos])
    risco(r, [(9.8, 107), (9.6, 118.4)], ACO[4], [cutelos])
    tinge(r, [(24, 112), (34, 112), (34, 120), (16, 123.4)], ACO[1], [cutelos])
    pol(r, cutelos, elipse(29.6, 108.4, 1.6, 1.6), FUNDO[2])
    for sem in ((14, 112, 0.4), (27, 116, 2.6), (31, 105, 1.6)):
        r.recolorir(rachaduras([sem], lp, random.Random(int(sem[0] + sem[1])), passos=(3, 6), jitter=0.9), FERRUGEM[0], so_de=[cutelos])
    r.recolorir(linha_grossa([(10.4, 108), (12, 121)], 1.0), SANGUE[1], so_de=[cutelos])
    r.recolorir(linha_grossa([(20, 106), (22, 118)], 0.6), SANGUE[1], so_de=[cutelos])
    for (x, y0, y1) in ((11, 121, 125), (17, 123.6, 126), (13, 119, 122)):
        r.pintar(carne, linha_grossa([(x, y0), (x, y1)], 0.6), SANGUE[1])
    maos = r.peca('pele', linha=PELE[0])
    m = elipse(23.4, 96, 6.0, 5.0)
    r.pintar(maos, m, PELE[3])
    volume(r, maos, m, PELE[1:5], raio=2.4)
    for x in (20, 23, 26):
        risco(r, [(x, 94), (x + 0.6, 99)], PELE[1], [maos])

    # ---- o braço de lá, erguido, com o outro cutelo sobre o ombro
    lam2 = [(90, 6), (118, 2), (124, 26), (96, 30)]
    lp2 = pol(r, cutelos, lam2, ACO[2])
    tinge(r, [(90, 6), (118, 2), (118.8, 6.4), (90.8, 10.6)], ACO[4], [cutelos])
    tinge(r, [(98, 26), (124, 22), (124, 26), (96, 30)], ACO[1], [cutelos])
    risco(r, [(96.4, 29), (123.6, 25)], SANGUE[1], [cutelos])
    for sem in ((112, 8, 1.8), (100, 18, 0.2), (118, 16, 2.8)):
        r.recolorir(rachaduras([sem], lp2, random.Random(int(sem[0] * 2 + sem[1])), passos=(3, 6), jitter=0.9), FERRUGEM[0], so_de=[cutelos])
    pol(r, cutelos, elipse(95, 10, 1.7, 1.7), FUNDO[2])
    for (x, y0, y1) in ((104, 28, 33), (116, 25.6, 31), (110, 27, 29)):
        r.pintar(cutelos, linha_grossa([(x, y0), (x, y1)], 0.6), SANGUE[1])
    r.pintar(cutelos, linha_grossa([(106, 32), (108, 44)], 2.0), COURO[2])
    tubo_pintado(r, bracos, curva([(88, 40), (100, 50), (108, 60)], 6), lambda t: 7.0 + 2.0 * math.sin(math.pi * min(1.0, t * 1.2)), PELE[1:5])
    tubo_pintado(r, bracos, curva([(108, 60), (110.4, 52), (108.4, 42)], 6), lambda t: 7.6 - t * 1.6, PELE[1:5])
    costura([(94, 44), (104, 54)], [bracos])
    for pts in ([(90, 44), (98, 50), (104, 56)], [(106, 58), (108.6, 52)]):
        risco(r, curva(pts, 4), PELE[1], [bracos])
    risco(r, [(91, 41), (99, 46.6)], PELE[4], [bracos])
    m2 = elipse(108, 42, 5.6, 5.0)
    r.pintar(maos, m2, PELE[3])
    volume(r, maos, m2, PELE[1:5], raio=2.4)
    for y in (40, 43):
        risco(r, [(104, y), (112, y + 0.6)], PELE[1], [maos])
    for y in (50, 55):
        corrente(r, elos, (102, y + 4), (114, y - 2), [ACO[3], ACO[2]], elo=2.6)

    # ---- os ganchos de carne cravados nos ombros
    ganchos = r.peca('aco', linha=ACO[0])
    for (x, y, lado) in ((42, 36, -1), (86, 36, 1)):
        r.pintar(ganchos, linha_grossa(curva([(x, y - 6), (x + lado * 3, y - 9), (x + lado * 5, y - 5), (x + lado * 2, y + 1)], 5), 1.0), ACO[3])
        r.recolorir([(x, y - 6)], ACO[4], so_de=[ganchos])
        r.pintar(carne, [(x + lado * 2, y + 2), (x + lado * 2, y + 3)], SANGUE[1])

    # ---- o capuz de couro pregado e a máscara de crânio de javali
    capuz = r.peca('couro', linha=COURO[0])
    cp = pol(r, capuz, sim([(64, 15), (57, 16.4), (51.6, 21.4), (49.4, 30), (49.6, 40), (53.6, 46.6), (64, 47.4)]), COURO[2])
    volume(r, capuz, cp, COURO, raio=5.0)
    costura([(64, 15.4), (64, 24)], [capuz])
    for (x, y) in ((56, 20), (64, 17), (72, 20)):
        r.recolorir([(x, y)], FERRUGEM[1], so_de=[capuz])
        r.recolorir([(x, y + 1)], COURO[0], so_de=[capuz])
    mascara = r.peca('osso', linha=OSSO[0])
    mp = pol(r, mascara, sim([(64, 23), (58, 24.4), (55, 28.6), (55.4, 35), (58, 41), (59.6, 47), (60.6, 52.6), (64, 55)]), OSSO[2])
    volume(r, mascara, mp, OSSO, raio=3.0)
    focinho = elipse(64, 52.4, 4.0, 2.8)
    r.pintar(mascara, focinho, OSSO[2])
    r.recolorir({q for q in focinho if q[1] <= 51}, OSSO[3], so_de=[mascara])
    for ox in (62, 66):
        r.recolorir(elipse(ox + 0.4, 52.8, 0.9, 1.2), COURO[0], so_de=[mascara])
    risco(r, [(64, 25), (64, 46)], OSSO[1], [mascara])
    risco(r, [(63, 26), (63, 45)], OSSO[3], [mascara])
    olhos = set()
    for pts, olho in (([(56.4, 29.4), (62.4, 32.2), (61.6, 36), (57.2, 34.6)], (59, 33)), ([(71.6, 29.4), (65.6, 32.2), (66.4, 36), (70.8, 34.6)], (68, 33))):
        r.recolorir(poligono(pts), COURO[0], so_de=[mascara])
        r.recolorir([olho, (olho[0] + 1, olho[1])], SANGUE[3], so_de=[mascara])
        r.recolorir([(olho[0] + (1 if olho[0] < 64 else 0), olho[1])], BRASA, so_de=[mascara])
        olhos |= {olho, (olho[0] + 1, olho[1])}
    risco(r, [(55.6, 28), (62.6, 31)], OSSO[3], [mascara])
    risco(r, [(72.4, 28), (65.4, 31)], OSSO[3], [mascara])
    for lado in (1, -1):
        for k in range(4):
            y = 40 + k * 2.6
            x = 59.6 - k * 0.2 if lado == 1 else 68.4 + k * 0.2
            r.recolorir([(int(x), int(y)), (int(x), int(y) + 1)], COURO[0], so_de=[mascara])
            r.recolorir([(int(x) + lado, int(y))], OSSO[3], so_de=[mascara])
    r.recolorir(rachaduras([(60, 24, 1.4), (68, 38, 1.8)], mp, random.Random(9), passos=(4, 7)), OSSO[0], so_de=[mascara])
    presas = r.peca('osso', linha=OSSO[0])
    for b, pp in (((60, 50.4), (44.6, 38)), ((68, 50.4), (83.4, 38))):
        espinho(r, presas, b, pp, 3.0, [OSSO[0], OSSO[1], OSSO[2], OSSO[3], OSSO[3]], curva_=2.2 if b[0] < 64 else -2.2)
    for (x, y0, y1) in ((62, 54, 59), (66, 54, 57.6)):
        r.pintar(carne, linha_grossa([(x, y0), (x, y1)], 0.6), SANGUE[1])
        r.pintar(carne, [(x, int(y1) + 1)], SANGUE[2])

    borda_escura(r, [p_ for p_ in r.pecas], escurece)
    halo(r, olhos, [lambda x, y, c: SANGUE[0] if c == COURO[0] else c], no_fundo=False)
    particulas(r, rnd, 18, (4, 6, 124, 118), [SANGUE[1], SANGUE[2], FERRUGEM[1]])
    r.olhos = olhos
    return r


def skarna():
    """Skarna, a Duelista (Ira, sob Karzog). Um fantasma alto e fino, carmesim, sem pernas: o corpo
    termina em fiapos. A máscara branca de osso tem os riscos de cada duelo que venceu. Um cachecol
    vermelho comprido voa para trás; na mão, uma lâmina longa e fina."""
    r = Retrato(S, S)
    rnd = random.Random(82)
    FUNDO = [0xC4BAB2, 0xD0C8C0, 0xDCD5CE, 0xE7E2DC]
    CARM = [0x2A040C, 0x4E0A18, 0x7A1424, 0xA82434, 0xD4444C]
    OSSO = [0x8A8478, 0xC4BEB0, 0xEAE6DA, 0xFFFDF6]
    ACO = [0x4A4A58, 0x8A8A9A, 0xC4C4D2, 0xF4F4FF]
    OURO = [0x6A4810, 0xB08024, 0xE6BC48]
    ficha_alto(r, FUNDO, SELO_IRA, cy=34, raio=19, sombra=(60, 121, 16))
    escurece = escuros(CARM, OSSO, ACO, OURO)

    # o cachecol que voa para trás, como uma fita larga, de borda acesa em cima
    cachecol = r.peca('pano', linha=CARM[0])
    cam = curva([(66, 40), (80, 35), (94, 41), (106, 35), (118, 39), (127, 33)], 6)
    fita = tubo(cam, lambda t: 3.4 - t * 1.2)
    r.pintar(cachecol, fita, CARM[2])
    for xy, (t, s_, nx, ny) in fita.items():
        if s_ < -0.35:
            r.cor[xy] = CARM[4] if s_ < -0.7 else CARM[3]
        elif s_ > 0.55:
            r.cor[xy] = CARM[1]
    for x, y in ((116, 42), (121, 39)):
        r.pintar(cachecol, poligono([(x, y), (x + 3, y), (x + 4, y + 7), (x + 1.4, y + 4)]), CARM[1])
    # a casaca de duelista, alta e fina; aberta embaixo, e dentro dela só o escuro; termina em fiapos
    corpo = r.peca('pano', linha=CARM[0])
    forma = sim([(64, 36), (58, 37.4), (55, 41), (55.4, 50), (57.4, 60), (56, 72), (53.6, 86), (52, 98), (55, 104), (58, 100), (61, 108), (64, 104)])
    bp = pol(r, corpo, forma, CARM[2])
    volume(r, corpo, bp, CARM[1:5], raio=4.0)
    pol(r, corpo, [(64, 60), (67.6, 72), (70, 92), (64, 100), (58, 92), (60.4, 72)], CARM[0], bp)
    for (a, b) in (((58, 64), (55.4, 96)), ((70, 64), (72.6, 96)), ((61.4, 40), (60, 58))):
        risco(r, [a, b], CARM[1], [corpo])
    risco(r, [(57.4, 59), (70.6, 59)], CARM[0], [corpo], larg=1.2)
    r.recolorir([(63, 59), (64, 59), (65, 59)], OURO[2], so_de=[corpo])
    for x0, comp, curv in ((54, 12, 1.4), (57, 18, -1.0), (61, 14, 1.2), (66, 16, -1.4), (70, 10, 1.0), (73, 8, -0.8)):
        y0 = 100 if x0 < 64 else 99
        r.pintar(corpo, linha_grossa(curva([(x0, y0), (x0 + curv, y0 + comp * 0.5), (x0 - curv * 0.6, y0 + comp)], 4), 0.8), CARM[1])
    # a gola alta
    gola = r.peca('pano', linha=CARM[0])
    for pp in ([(58, 36), (55, 30), (54, 38), (57, 42)], esp([(58, 36), (55, 30), (54, 38), (57, 42)])):
        pol(r, gola, pp, CARM[3])
    # o braço de lá, para trás, nas costas (o duelista)
    bracos = r.peca('pano', linha=CARM[0])
    tubo_pintado(r, bracos, curva([(72, 42), (78, 52), (74, 60)], 5), lambda t: 2.4, CARM[1:4])
    # o braço de cá, estendido, e a lâmina longa
    tubo_pintado(r, bracos, curva([(56, 42), (48, 54), (42, 64)], 5), lambda t: 2.6 - t * 0.6, CARM[2:5])
    lamina = r.peca('aco', linha=ACO[0])
    r.pintar(lamina, linha_grossa([(40, 67), (8, 116)], 0.9), ACO[2])
    r.recolorir(linha_grossa([(39, 66), (10, 111)], 0.5), ACO[3], so_de=[lamina])
    guarda = r.peca('ouro', linha=OURO[0])
    r.pintar(guarda, linha_grossa(curva([(36, 62), (41, 69), (46, 66)], 4), 0.8), OURO[2])
    r.pintar(guarda, elipse(42, 65, 1.6, 1.6), OURO[1])
    # a cabeça: o cabelo carmesim que escorre para trás e a máscara riscada
    cabelo = r.peca('pano', linha=CARM[0])
    for pts in ([(62, 21), (72, 22), (82, 26), (92, 24)], [(62, 25), (72, 28), (82, 32)]):
        tubo_pintado(r, cabelo, curva(pts, 5), lambda t: 2.6 * (1 - t) + 0.6, CARM[1:5])
    mascara = r.peca('osso', linha=OSSO[0])
    mp = pol(r, mascara, sim([(64, 20), (59.6, 21.4), (57.6, 26), (58, 32), (60.4, 37), (64, 39)]), OSSO[2])
    volume(r, mascara, mp, OSSO, raio=3.0)
    for (a, b) in (((59, 29.6), (62.6, 30.6)), ((65.4, 30.6), (69, 29.6))):
        risco(r, [a, b], CARM[0], [mascara])
    r.recolorir([(61, 30), (67, 30)], CARM[4], so_de=[mascara])
    for k in range(5):
        x = 60.4 + k * 1.6
        risco(r, [(x, 33.4), (x, 36.6)], OSSO[0], [mascara])
    risco(r, [(59.6, 36.6), (68.4, 33.4)], OSSO[0], [mascara])
    risco(r, [(60, 23.4), (61.4, 26.6)], OSSO[3], [mascara])

    borda_escura(r, list(r.pecas), escurece)
    particulas(r, rnd, 12, (6, 6, 122, 118), [CARM[3], CARM[4]])
    r.olhos = {(61, 30), (67, 30)}
    return r


def bulgor():
    """Bulgor, o Sapo da Aldeia (Gula, sob Vorag). Um sapo enorme e achatado, de muitos olhos, com a
    aldeia que engoliu nas costas: casinhas tortas, a torre do sino, as janelas acesas. A língua
    comprida pende da boca larga."""
    r = Retrato(S, S)
    rnd = random.Random(83)
    FUNDO = [0xBCBEAC, 0xC9CBBA, 0xD6D8C8, 0xE2E4D6]
    SAPO = [0x141C10, 0x222E1A, 0x344628, 0x4A6036, 0x647C48, 0x84985E]
    BARRIGA = [0x7A7A4A, 0xA4A26C, 0xC8C48E]
    OLHO = [0x2A2008, 0xB89A1C, 0xF0D850]
    LINGUA = [0x4A0E22, 0x8A2440, 0xC04C66]
    CASA = [0x2E1E12, 0x4E3420, 0x6E4C2E, 0x8E6A42]
    TELHA = [0x3A0E0C, 0x621C16, 0x8A2E20]
    LUZ_J = [0xE8B040, 0xFFE08A]
    ficha_alto(r, FUNDO, SELO_GULA, cy=50, raio=26, sombra=(64, 121, 44))
    escurece = escuros(SAPO, BARRIGA, OLHO, LINGUA, CASA, TELHA)

    # a aldeia nas costas (atrás do corpo)
    casas = r.peca('casa', linha=CASA[0])
    for (x0, y0, w, h, inc) in ((30, 52, 12, 10, -0.2), (44, 44, 11, 11, 0.1), (74, 46, 12, 9, 0.15), (88, 54, 11, 9, -0.1)):
        base = [(x0, y0 + h), (x0 + w, y0 + h), (x0 + w + inc * 6, y0), (x0 + inc * 6, y0)]
        pol(r, casas, base, CASA[2])
        tinge(r, [(x0 + w * 0.6, y0 + h), (x0 + w, y0 + h), (x0 + w + inc * 6, y0), (x0 + w * 0.6 + inc * 6, y0)], CASA[1], [casas])
        pol(r, casas, [(x0 - 1.6 + inc * 6, y0 + 0.4), (x0 + w / 2 + inc * 8, y0 - 7), (x0 + w + 1.6 + inc * 6, y0 + 0.4)], TELHA[1])
        tinge(r, [(x0 + w / 2 + inc * 8, y0 - 7), (x0 + w + 1.6 + inc * 6, y0 + 0.4), (x0 + w / 2 + inc * 6, y0 + 0.4)], TELHA[0], [casas])
        jx, jy = x0 + w * 0.3, y0 + h * 0.35
        pol(r, casas, [(jx, jy), (jx + 2.4, jy), (jx + 2.4, jy + 2.6), (jx, jy + 2.6)], LUZ_J[0])
        r.recolorir([(int(jx), int(jy))], LUZ_J[1], so_de=[casas])
    torre = [(60, 50), (68, 50), (68, 20), (60, 20)]
    pol(r, casas, torre, CASA[2])
    tinge(r, [(65, 50), (68, 50), (68, 20), (65, 20)], CASA[1], [casas])
    pol(r, casas, [(58.4, 20.4), (64, 8), (69.6, 20.4)], TELHA[1])
    tinge(r, [(64, 8), (69.6, 20.4), (64, 20.4)], TELHA[0], [casas])
    pol(r, casas, elipse(64, 26, 2.0, 2.4), LUZ_J[0])
    r.recolorir([(63, 25)], LUZ_J[1], so_de=[casas])
    r.pintar(casas, linha_grossa([(64, 8), (64, 2)], 0.6), CASA[1])
    r.pintar(casas, poligono([(64.4, 2), (69, 3.4), (64.4, 5)]), TELHA[2])
    # o corpo de sapo, achatado e largo
    corpo = r.peca('pele', linha=SAPO[0])
    forma = sim([(64, 50), (52, 51), (38, 56), (24, 66), (16, 80), (14, 96), (20, 110), (34, 118), (50, 120), (64, 120)])
    cp = pol(r, corpo, forma, SAPO[3])
    volume(r, corpo, cp, SAPO[1:6], raio=12.0)
    for (cx, cy, rr) in ((26, 78, 2.6), (34, 66, 2.0), (98, 70, 2.4), (106, 84, 2.0), (20, 96, 1.8), (110, 100, 2.2), (44, 60, 1.6), (84, 60, 1.8)):
        verr = elipse(cx, cy, rr, rr * 0.8) & cp
        r.recolorir(verr, SAPO[4], so_de=[corpo])
        r.recolorir({q for q in verr if (q[0], q[1] + 1) not in verr}, SAPO[1], so_de=[corpo])
    barriga = r.peca('pele', linha=BARRIGA[0])
    bp = pol(r, barriga, sim([(64, 98), (50, 99), (40, 104), (38, 112), (46, 118), (64, 119)]), BARRIGA[1])
    volume(r, barriga, bp, BARRIGA, raio=5.0)
    # as patas da frente, abertas no chão
    patas = r.peca('pele', linha=SAPO[0])
    for pts in ([(26, 104), (36, 106), (34, 118), (20, 121), (14, 119), (20, 113)],):
        for pp in (pts, esp(pts)):
            pp_ = pol(r, patas, pp, SAPO[3])
            volume(r, patas, pp_, SAPO[1:5], raio=3.0)
    for dx in (0, 5, 10):
        for lado in (1, -1):
            x = 14 + dx if lado > 0 else 114 - dx
            r.pintar(patas, elipse(x, 120.4, 1.6, 1.2), SAPO[4])
    # a boca larga e a língua que pende
    risco(r, curva([(20, 96), (34, 92), (64, 96), (94, 92), (108, 96)], 6), SAPO[0], [corpo], larg=1.6)
    risco(r, curva([(34, 93.6), (64, 97.6), (94, 93.6)], 6), SAPO[4], [corpo])
    lingua = r.peca('lingua', linha=LINGUA[0])
    lt = tubo(curva([(72, 96), (77, 104), (73, 112), (78, 121)], 5), lambda t: 3.2 - t * 0.6)
    r.pintar(lingua, lt, LINGUA[1])
    for xy, (t, s_, nx, ny) in lt.items():
        if s_ < -0.3:
            r.cor[xy] = LINGUA[2]
        elif abs(s_) < 0.12:
            r.cor[xy] = LINGUA[0]
    # os muitos olhos, em cachos
    olhos = r.peca('olho', linha=OLHO[0])
    for (cx, cy, rr) in ((40, 74, 4.6), (88, 74, 4.6), (52, 66, 3.4), (76, 66, 3.4), (64, 72, 2.8), (30, 84, 2.6), (98, 84, 2.6), (46, 82, 2.0), (82, 82, 2.0)):
        e = elipse(cx, cy, rr, rr)
        r.pintar(olhos, e, OLHO[1])
        r.recolorir({q for q in e if q[1] < cy - rr * 0.3}, OLHO[2], so_de=[olhos])
        r.pintar(olhos, poligono([(cx - rr * 0.8, cy - 0.5), (cx + rr * 0.8, cy - 0.5), (cx + rr * 0.5, cy + 0.9), (cx - rr * 0.5, cy + 0.9)]), OLHO[0])
        r.recolorir({q for q in e if q[1] < cy - rr * 0.45}, SAPO[2], so_de=[olhos])
        aro = {q for q in elipse(cx, cy, rr + 1.0, rr + 1.0) if q not in e}
        r.recolorir(aro & cp, SAPO[1], so_de=[corpo])

    borda_escura(r, list(r.pecas), escurece)
    particulas(r, rnd, 14, (6, 4, 122, 116), [0x8EA052, 0xB8C870])
    r.olhos = {q for q, d in r.dono.items() if d == olhos.id and r.cor[q] in (OLHO[1], OLHO[2])}
    return r


def vessa():
    """Vessa, a Sanguessuga (Gula, sob Vorag): a sede. Uma bruxa que bebeu tanto sangue que virou um
    corpo enorme de gomos de sanguessuga, cor de vinho; entre os gomos, o sangue que ela bebeu brilha. A
    cabeça é um capuz de bruxa feito de anéis de sanguessuga, com a ponta caída para trás; dentro, os
    olhos verdes e a boca redonda de lampreia, cheia de dentes em anel. No peito, outra boca de
    sanguessuga, aberta como um buraco, guarda o coração que ela roubou por último, ainda batendo. As
    mãos são garras grandes, e delas saem os fios vermelhos com que ela rouba vida de longe, com os
    corações presos na ponta. Ela não tem pernas: embaixo, o corpo se desfaz em sanguessugas e sangue,
    que pinga numa poça."""
    r = Retrato(S, S)
    rnd = random.Random(84)
    FUNDO = [0xBEBCB0, 0xCBC9BE, 0xD8D6CC, 0xE4E2DA]
    CARNE = [0x1E0610, 0x36101C, 0x521A2A, 0x70283A, 0x90384C]
    SANGUE = [0x5A0812, 0xA0141F, 0xDE3442, 0xFF8078, 0xFFDCD2]
    OLHO = [0x2A6A26, 0x8CF06A, 0xE6FFC8]
    DENTE = [0x9A8E78, 0xE0D6C0]
    ficha_alto(r, FUNDO, SELO_GULA, cy=40, raio=26, sombra=(64, 121, 30))
    escurece = escuros(CARNE, SANGUE, DENTE)

    # ---- a poça de sangue no chão
    r.f_pixels(elipse(64, 118.6, 32, 4.2), SANGUE[0])
    r.f_pixels(elipse(64, 118, 26, 2.8), SANGUE[1])
    for (x0, x1, y) in ((44, 54, 117), (70, 82, 118), (58, 63, 119)):
        r.f_pixels(linha_grossa([(x0, y), (x1, y)], 0.6), SANGUE[2])

    def encolhe(pix, regiao):
        """Tira de um gomo a borda que encosta nos outros gomos (fica a fresta de sangue entre eles)."""
        return {q for q in pix if all(((q[0] + dx, q[1] + dy) in pix) or ((q[0] + dx, q[1] + dy) not in regiao)
                                      for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}

    sangue = r.peca('sangue', linha=None)
    gomos = r.peca('carne', linha=CARNE[0])
    todos_gomos = []

    def gomo(pix, regiao, raio=2.6, aneis=0):
        g = encolhe(set(pix) & regiao, regiao)
        r.pintar(gomos, g, CARNE[2])
        volume(r, gomos, g, CARNE[1:5], raio=raio)
        if aneis and g:
            ys = [q[1] for q in g]
            y0, y1 = min(ys), max(ys)
            for k in range(1, aneis + 1):
                yy = y0 + (y1 - y0) * k / (aneis + 1)
                r.recolorir({q for q in g if abs(q[1] + 0.5 - yy) < 0.5 and (q[0] + k) % 4 != 0}, CARNE[1], so_de=[gomos])
        todos_gomos.append(g)
        return g

    def membro(caminho, raio_fn, cortes, aneis=0):
        px = tubo(curva(caminho, 5), raio_fn)
        regiao = set(px)
        r.pintar(sangue, regiao, SANGUE[2])
        for a, b in zip(cortes, cortes[1:]):
            gomo({q for q, v in px.items() if a <= v[0] < b}, regiao, raio=2.2, aneis=aneis)
        return px

    # ---- embaixo, o corpo se desfaz em sanguessugas e em sangue que pinga
    for cam, r0, n in (([(54, 82), (50, 94), (44, 104), (40, 113)], 3.4, 6), ([(60, 84), (58, 97), (61, 107), (57, 116)], 3.6, 7),
                       ([(68, 84), (70, 96), (67, 106), (71, 116)], 3.6, 7), ([(74, 82), (78, 93), (84, 102), (88, 111)], 3.4, 6),
                       ([(56, 82), (50, 90), (44, 93), (39, 91.6)], 2.6, 4), ([(72, 82), (78, 88), (84, 90), (89, 88)], 2.6, 4)):
        px = membro(cam, lambda t, r0=r0: r0 * (1 - t) ** 0.5 + 1.0, [k / n for k in range(n + 1)])
        ponta = cam[-1]
        r.pintar(sangue, elipse(ponta[0], ponta[1], 1.4, 1.4), CARNE[0])
        r.pintar(sangue, [(int(ponta[0]), int(ponta[1]))], SANGUE[3])
    for (x, y0, y1) in ((52, 100, 116), (64, 104, 118), (76, 98, 115), (47, 108, 117)):
        r.pintar(sangue, linha_grossa([(x, y0), (x, y1)], 0.6), SANGUE[2])
        r.pintar(sangue, [(x, y1 - 3)], SANGUE[3])

    # ---- os braços enormes, de anéis, e as garras
    for lado in (1, -1):
        def m(pts, lado=lado):
            return pts if lado == 1 else esp(pts)
        membro(m([(40, 52), (32, 64), (26, 76)]), lambda t: 6.6 - t * 1.2, [0, 0.36, 0.7, 1.01], aneis=1)
        membro(m([(26, 76), (23, 86), (22, 94)]), lambda t: 6.2 + t * 1.2, [0, 0.5, 1.01], aneis=1)
        mao = poligono(m([(13, 92), (28, 89), (33, 97), (31, 106), (19, 108.6), (11.6, 102)]))
        r.pintar(sangue, mao, SANGUE[2])
        gomo({q for q in mao if (q[0] - 22) * lado < -2 or q[1] < 97} if lado == 1 else {q for q in mao if (q[0] - 106) * -1 < -2 or q[1] < 97}, mao, raio=2.4)
        gomo({q for q in mao if not ((q[0] - 22) * lado < -2 or q[1] < 97)} if lado == 1 else {q for q in mao if not ((q[0] - 106) * -1 < -2 or q[1] < 97)}, mao, raio=2.0)
        for b_, p_, cv in (((14, 103), (9.6, 115.6), -1.4), ((19, 107), (16.4, 120), -0.8), ((25, 107), (27.6, 119.4), 0.6), ((30.4, 103), (35, 112), 1.0),
                           ((31.6, 95), (37.6, 100.6), 0.6)):
            b2, p2 = (b_, p_) if lado == 1 else (esp([b_])[0], esp([p_])[0])
            espinho(r, gomos, b2, p2, 1.7, [CARNE[0], CARNE[1], CARNE[2], CARNE[3], DENTE[0]], curva_=cv * lado)

    # ---- os fios vermelhos que roubam vida, com os corações na ponta
    fios = r.peca('fio', linha=None)
    coracao = ["dd.dd", "rRrrr", "rrrrr", ".rrr.", "..r.."]
    for de, meio, ate in (((10, 115), (4, 100), (6, 84)), ((17, 120), (8, 124), (2, 118)), ((118, 115), (124, 100), (122, 84)),
                          ((111, 120), (120, 124), (126, 116))):
        r.pintar(fios, linha_grossa(curva([de, meio, ate], 6), 0.5), SANGUE[2])
    for (x, y) in ((4, 80), (120, 80)):
        desenho(r, fios, x, y, coracao, {'r': SANGUE[2], 'R': SANGUE[4], 'd': SANGUE[1]})

    # ---- o tronco: os gomos com o sangue brilhando entre eles
    silhueta = poligono([(53, 44), (46, 37.4), (37, 38.6), (30, 46), (28, 57), (31, 64), (38, 66), (44, 72), (48, 80), (52, 86), (58, 88), (64, 89),
                         (70, 88), (76, 86), (80, 80), (84, 72), (90, 66), (97, 64), (100, 57), (98, 46), (91, 38.6), (82, 37.4), (75, 44)])
    r.pintar(sangue, silhueta, SANGUE[2])
    placas = [[(29, 49), (36, 40.4), (45, 38.4), (53, 44), (51, 54), (42, 59.6), (31, 60)],
              [(50, 47.6), (64, 50), (64, 59.4), (55, 61), (49, 57)],
              [(30, 60), (41, 60.6), (48.6, 57.6), (51, 64), (44, 71), (36, 66)],
              [(50, 61.6), (57, 62), (64, 60.6), (64, 68.4), (52, 69.6)],
              [(44, 70), (64, 69.4), (64, 78), (51, 79), (45, 74)],
              [(47, 78.4), (64, 78), (64, 90), (55, 88), (50, 84)]]
    for pts in placas:
        for pp in (pts, esp(pts)):
            gomo(poligono(pp), silhueta, raio=3.0, aneis=2 if len(pp) > 5 else 1)
    # o buraco no peito: outra boca de sanguessuga, com o coração roubado lá dentro
    buraco = r.peca('buraco', linha=CARNE[0])
    cx, cy = 64, 66
    for (x, y) in elipse(cx, cy, 7.0, 7.2):
        d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
        a = math.atan2(y + 0.5 - cy, x + 0.5 - cx)
        if d > 6.0:
            c = CARNE[3] if y < cy else CARNE[1]
        elif d > 4.8:
            c = DENTE[1] if int((a + math.pi) / (math.pi * 2) * 14) % 2 == 0 else CARNE[0]
        else:
            c = SANGUE[0]
        r.pintar(buraco, [(x, y)], c)
    for a in (0.6, 2.2, 3.8, 5.2):
        r.recolorir(linha_grossa([(cx + math.cos(a) * 2.4, cy + math.sin(a) * 2.4), (cx + math.cos(a) * 5.0, cy + math.sin(a) * 5.0)], 0.5), SANGUE[1], so_de=[buraco])
    coracao_p = ["dd.dd", "rRrrd", "rrrrd", ".rrd.", "..d.."]
    desenho(r, buraco, cx - 2, cy - 2, coracao_p, {'r': SANGUE[2], 'R': SANGUE[4], 'd': SANGUE[1]})
    r.recolorir([(cx - 2, cy - 2), (cx - 1, cy - 2), (cx + 1, cy - 2), (cx + 2, cy - 2)], SANGUE[2], so_de=[buraco])
    peito_luz = {(cx - 1, cy - 1), (cx, cy), (cx - 1, cy)}

    # ---- o capuz de bruxa, de anéis de sanguessuga, com a ponta caída para trás
    capuz_reg = poligono([(65, 15), (59.4, 19.6), (54.6, 29), (52, 40), (52.6, 49), (57, 54.6), (64, 56), (71, 54.6), (75.4, 49), (76, 40), (73.6, 29),
                          (72, 22), (78.6, 15.4), (86, 13), (81.4, 18.6), (76.6, 26)])
    r.pintar(sangue, capuz_reg, SANGUE[2])
    for y0, y1 in ((0, 27), (27, 38), (38, 48), (48, 60)):
        gomo({q for q in capuz_reg if y0 <= q[1] < y1}, capuz_reg, raio=2.8, aneis=1)
    rosto = r.peca('rosto', linha=SANGUE[1])
    face = poligono([(64, 26), (58.6, 29.6), (56.6, 36), (56.8, 44), (59.4, 50.4), (64, 53), (68.6, 50.4), (71.2, 44), (71.4, 36), (69.4, 29.6)])
    r.pintar(rosto, face, CARNE[0])
    r.recolorir({q for q in face if q[1] <= 29 or q[0] <= 57}, CARNE[1], so_de=[rosto])
    olhos = set()
    for pts in ([(59.2, 32.4), (62.4, 34.2)], [(68.8, 32.4), (65.6, 34.2)]):
        px_ = linha_grossa(pts, 1.2)
        r.recolorir(px_, OLHO[1], so_de=[rosto])
        olhos |= px_
    r.recolorir([(61, 33), (66, 33)], OLHO[2], so_de=[rosto])
    boca = set()
    bx, by = 64, 43.8
    for (x, y) in elipse(bx, by, 6.2, 6.0):
        d = math.hypot(x + 0.5 - bx, y + 0.5 - by)
        a = math.atan2(y + 0.5 - by, x + 0.5 - bx)
        if d > 5.2:
            c = CARNE[3] if y < by else CARNE[2]
        elif d > 4.1:
            c = DENTE[1] if int((a + math.pi) / (math.pi * 2) * 16) % 2 == 0 else SANGUE[0]
        elif d > 3.0:
            c = SANGUE[0]
        elif d > 1.9:
            c = DENTE[0] if int((a + math.pi) / (math.pi * 2) * 10) % 2 == 1 else SANGUE[1]
        else:
            c = SANGUE[3]
            boca.add((x, y))
        r.pintar(rosto, [(x, y)], c)
    r.pintar(sangue, linha_grossa([(64, 50), (64.4, 53), (63.6, 57)], 0.6), SANGUE[2])
    r.pintar(sangue, [(63, 57)], SANGUE[3])

    # o brilho do sangue nas bordas dos gomos, como brasa
    fresta = {q for q, d in r.dono.items() if d == sangue.id and r.cor[q] == SANGUE[2]}
    novo = {}
    for (x, y) in fresta:
        dens = sum(1 for dx in range(-2, 3) for dy in range(-2, 3) if (x + dx, y + dy) in fresta)
        borda = any((x + dx, y + dy) not in r.dono for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if borda:
            novo[(x, y)] = SANGUE[1]
        elif dens >= 15:
            novo[(x, y)] = SANGUE[4] if dens >= 19 else SANGUE[3]
        elif dens >= 10:
            novo[(x, y)] = SANGUE[2]
        else:
            novo[(x, y)] = SANGUE[1]
    r.cor.update(novo)
    lit = {}
    for g in todos_gomos:
        for (x, y) in g:
            if r.dono.get((x, y)) != gomos.id:
                continue
            if any(r.cor.get((x + dx, y + dy)) in (SANGUE[3], SANGUE[4]) and r.dono.get((x + dx, y + dy)) == sangue.id
                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                c = r.cor[(x, y)]
                lit[(x, y)] = CARNE[4] if c in (CARNE[3], CARNE[4]) else CARNE[3]
    for q, c in lit.items():
        r.cor[q] = c
    # o sangue que pinga das bordas de baixo dos gomos
    for (x, y, n) in ((32, 60, 4), (40, 61, 3), (96, 60, 4), (88, 61, 3), (14, 108, 3), (114, 108, 3), (49, 84, 3), (79, 84, 3), (30, 106, 2), (98, 106, 2)):
        yy = y
        while (x, yy) in r.dono and yy < y + 6:
            yy += 1
        pts = [(x, yy + k) for k in range(n) if (x, yy + k) not in r.dono]
        r.pintar(sangue, pts, SANGUE[1])
        if pts:
            r.pintar(sangue, [(x, pts[-1][1] + 2)], SANGUE[2])

    borda_escura(r, [p_ for p_ in r.pecas if p_.material not in ('sangue', 'fio')], escurece)
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in (CARNE[0], CARNE[1]) else c], no_fundo=False)
    halo(r, peito_luz, [lambda x, y, c: SANGUE[1] if c == SANGUE[0] else c], no_fundo=False, na_figura=True, so_de=[buraco])
    particulas(r, rnd, 20, (4, 4, 124, 112), [SANGUE[1], SANGUE[2], OLHO[1]])
    r.olhos = olhos | {(61, 33), (66, 33)}
    return r


def kobrix():
    """Kobrix, o Cobrador (Ganância, sob Mamrak): a dívida. Um espantalho-demônio altíssimo, de pernas
    de pau remendadas e chapéu pontudo e torto, com o fecho de ouro e as moedas penduradas na aba.
    Debaixo da aba só há escuro: um olho é uma moeda acesa, o outro foi costurado, e o sorriso é de
    dentes finos. O poncho é feito das páginas do livro de dívidas, com as contas riscadas de vermelho,
    os selos de cera e os pregos. Tem quatro braços de dedos compridos: um segura a pena negra do tamanho
    de um cajado, que pinga tinta vermelha; outro, o tinteiro-lanterna de fogo verde; o terceiro abre o
    livro-caixa acorrentado a ele; o quarto conta nos dedos os juros."""
    r = Retrato(S, S)
    rnd = random.Random(85)
    FUNDO = [0xB8C0BC, 0xC6CDCA, 0xD4DAD7, 0xE1E6E3]
    CHAPEU = [0x10160E, 0x1C2616, 0x2C3A22, 0x40522E]
    PAPEL = [0x7A6C50, 0xA89A78, 0xCEC2A0, 0xEDE4C8]
    NEGRO = [0x08080A, 0x141418, 0x222228, 0x363440]
    OURO = [0x6A4810, 0xB08024, 0xE6BC48, 0xFFE89A]
    TINTA_V = [0x5E0C14, 0x9A1C24, 0xD03A3A]
    VERDE = [0x1E6A3A, 0x3CC070, 0xB8FFCC]
    DENTE = [0x9A9282, 0xE4DCCA]
    ficha_alto(r, FUNDO, SELO_GANANCIA, cy=18, raio=17, sombra=(64, 121, 26))
    escurece = escuros(CHAPEU, PAPEL, NEGRO, OURO, TINTA_V, DENTE)

    # ---- as pernas de pau, remendadas, e os sapatos pontudos de fivela
    pernas = r.peca('negro', linha=NEGRO[0])
    for pts in ([(60, 76), (58.4, 98), (59.6, 118)], esp([(60, 76), (58.4, 98), (59.6, 118)])):
        tubo_pintado(r, pernas, curva(pts, 5), lambda t: 1.5, NEGRO)
    for pts in ([(60.6, 117), (61.6, 121), (50, 121.6), (47, 119.4), (54, 118.2)],):
        for pp in (pts, esp(pts)):
            pol(r, pernas, pp, NEGRO[2])
    for x in (58, 70):
        r.pintar(pernas, [(x, 119), (x + 1, 119)], OURO[2])
    remendos = r.peca('papel', linha=PAPEL[0])
    for y in (86, 92, 104, 110):
        for x in (57.4, 68.6):
            xx = x + (0.6 if y > 98 else 0)
            r.pintar(remendos, linha_grossa([(xx - 0.6, y + 1.2), (xx + 3.2, y - 0.6)], 1.0), PAPEL[1] if y % 3 else PAPEL[2])

    # ---- a pena negra do tamanho de um cajado, pingando tinta vermelha
    pena = r.peca('pena', linha=NEGRO[0])
    r.pintar(pena, linha_grossa([(31, 112), (27, 20)], 0.8), PAPEL[2])
    for k in range(15):
        y = 21 + k * 2.4
        w = 6.0 * math.sin(math.pi * (k + 1) / 16)
        x0 = 27.2 - (y - 20) * 0.04
        r.pintar(pena, linha_grossa([(x0, y), (x0 - w, y - 3)], 0.8), NEGRO[3] if k % 2 else NEGRO[2])
        r.pintar(pena, linha_grossa([(x0 + 0.3, y), (x0 + 0.5 + w * 0.6, y - 2.4)], 0.8), NEGRO[2])
    for (x, y) in ((22, 30), (21, 41), (24, 52)):
        r.pintar(pena, linha_grossa([(x, y), (x - 2.4, y + 1.6)], 0.5), FUNDO[1])
    r.pintar(pena, poligono([(30, 110), (32.4, 110), (32, 116), (31.2, 120)]), OURO[2])
    r.pintar(pena, [(31, 113)], OURO[0])
    for (y, n) in ((121, 1), (124, 2)):
        r.f(31, y, TINTA_V[1])
        if n > 1:
            r.f(31, y + 1, TINTA_V[1])
    r.pintar(pena, linha_grossa([(31.2, 118), (31.2, 121)], 0.6), TINTA_V[1])

    # ---- o poncho de páginas de dívida: as contas, os riscos vermelhos, os selos de cera e os pregos
    poncho = r.peca('papel', linha=PAPEL[0])
    forma = sim([(64, 32), (56, 33), (46, 40), (38, 56), (34, 72), (38, 70), (42, 78), (46, 72), (50, 80), (54, 74), (58, 80), (64, 76)])
    pp_ = pol(r, poncho, forma, PAPEL[2])
    volume(r, poncho, pp_, PAPEL, raio=5.0)
    for (x0, y0, x1, y1) in ((46, 44, 62, 40), (42, 52, 58, 48), (40, 60, 56, 58), (38, 68, 54, 66), (70, 42, 82, 46), (72, 50, 86, 54), (74, 58, 90, 62), (76, 66, 92, 70)):
        for k in range(3):
            risco(r, [(x0 + 1, y0 + 1 + k * 2), (x1 - 1, y1 + 1 + k * 2)], PAPEL[1], [poncho])
        risco(r, [(x0 + 3, y0 + 0.4), (x0 + 7, y0 + 5.6)], TINTA_V[1], [poncho])
    for (a, b) in (((64, 33), (64, 76)), ((50, 38), (44, 70)), ((78, 38), (84, 70))):
        risco(r, [a, b], PAPEL[0], [poncho])
    for (x, y) in ((52, 56), (77, 49), (66, 68), (86, 64)):
        selo = elipse(x, y, 2.2, 2.0)
        r.recolorir(selo, TINTA_V[1], so_de=[poncho])
        r.recolorir({q for q in selo if q[1] < y - 0.4}, TINTA_V[2], so_de=[poncho])
        r.recolorir([(x, y)], TINTA_V[0], so_de=[poncho])
        r.recolorir([(x + 2, y + 2), (x + 2, y + 3)], TINTA_V[1], so_de=[poncho])
    for (x, y) in ((46, 42), (82, 42), (40, 62), (88, 66), (60, 47)):
        r.recolorir([(x, y)], NEGRO[3], so_de=[poncho])
        r.recolorir([(x - 1, y - 1)], PAPEL[3], so_de=[poncho])
    for (x, y) in ((56, 62), (72, 58), (48, 70)):
        r.recolorir(elipse(x, y, 1.2, 1.2), OURO[2], so_de=[poncho])
        r.recolorir([(x, y)], OURO[1], so_de=[poncho])

    # ---- os braços de dedos compridos
    bracos = r.peca('negro', linha=NEGRO[0])
    def dedos(cx, cy, angs, comp=4.6):
        for a in angs:
            a_ = math.radians(a)
            ponta = (cx + math.cos(a_) * comp, cy + math.sin(a_) * comp)
            r.pintar(bracos, linha_grossa([(cx, cy), ponta], 0.8), NEGRO[2])
            r.pintar(bracos, [(int(ponta[0] + math.cos(a_) * 1.2), int(ponta[1] + math.sin(a_) * 1.2))], DENTE[0])
    tubo_pintado(r, bracos, curva([(44, 44), (34, 56), (30, 64)], 5), lambda t: 1.5, NEGRO)
    r.pintar(bracos, elipse(30, 64, 2.2, 2.0), NEGRO[2])
    dedos(30, 64, (-20, 0, 20, 150), 4.0)
    tubo_pintado(r, bracos, curva([(84, 44), (94, 56), (98, 64)], 5), lambda t: 1.5, NEGRO)
    r.pintar(bracos, elipse(98, 64, 2.0, 1.8), NEGRO[2])
    dedos(98, 64, (60, 80, 100), 3.6)
    # o terceiro braço abre o livro-caixa; o quarto conta nos dedos
    tubo_pintado(r, bracos, curva([(46, 62), (40, 72), (40, 80)], 5), lambda t: 1.3, NEGRO)
    tubo_pintado(r, bracos, curva([(82, 62), (90, 70), (98, 74)], 5), lambda t: 1.3, NEGRO)
    r.pintar(bracos, elipse(98.6, 74.4, 1.8, 1.6), NEGRO[2])
    dedos(98.6, 74.4, (-60, -30, 0), 4.6)
    livro = r.peca('papel', linha=NEGRO[0])
    pol(r, livro, [(30, 80), (50, 82), (49, 95), (29, 93)], NEGRO[2])
    pg = pol(r, livro, [(31, 81), (39.6, 82.4), (39.4, 93), (30.4, 92)], PAPEL[3])
    pg2 = pol(r, livro, [(40.4, 82.4), (49, 83.4), (48, 94), (40.2, 93)], PAPEL[2])
    for k in range(5):
        y = 84 + k * 1.8
        r.recolorir(linha_grossa([(32, y), (38.4, y + 0.4)], 0.5), PAPEL[1], so_de=[livro])
        r.recolorir(linha_grossa([(41.4, y + 0.5), (47.4, y + 0.9)], 0.5), PAPEL[1], so_de=[livro])
    r.recolorir(linha_grossa([(41.6, 90), (46.6, 86)], 0.6), TINTA_V[1], so_de=[livro])
    r.recolorir(linha_grossa([(32.4, 91), (37.6, 87.6)], 0.6), TINTA_V[1], so_de=[livro])
    dedos(40, 80, (60, 100, 120), 3.0)
    elos = r.peca('ouro', linha=NEGRO[0])
    corrente(r, elos, (49.6, 88), (62, 76), [NEGRO[3], NEGRO[2]], elo=2.4)

    # ---- o tinteiro-lanterna, com o fogo verde
    lant = r.peca('ouro', linha=NEGRO[0])
    r.pintar(lant, linha_grossa([(98, 66), (98, 72)], 0.5), OURO[1])
    pol(r, lant, [(94.4, 72), (101.6, 72), (102.6, 81), (100, 84), (96, 84), (93.4, 81)], NEGRO[2])
    vid = pol(r, lant, [(95.6, 74), (100.4, 74), (101, 80.6), (95, 80.6)], VERDE[0])
    chama = poligono([(96.4, 80.6), (99.6, 80.6), (99.6, 77), (98, 74.6), (96.6, 76.6)])
    r.recolorir(chama, VERDE[1], so_de=[lant])
    r.recolorir([(98, 78), (98, 79), (97, 79)], VERDE[2], so_de=[lant])
    r.pintar(lant, linha_grossa([(94, 72), (102, 72)], 0.6), OURO[1])

    # ---- o chapéu pontudo e torto: os remendos, o fecho de ouro e as moedas penduradas
    chapeu = r.peca('chapeu', linha=CHAPEU[0])
    pol(r, chapeu, elipse(64, 32, 24, 4.2), CHAPEU[2])
    tinge(r, [(40, 33), (88, 33), (88, 37), (40, 37)], CHAPEU[1], [chapeu])
    copa = [(52, 31), (76, 31), (72, 18), (70, 10), (78, 4), (86, 2), (74, 2), (64, 8), (58, 18)]
    pol(r, chapeu, copa, CHAPEU[2])
    tinge(r, [(64, 31), (76, 31), (72, 18), (70, 10), (78, 4), (86, 2), (74, 2), (66, 10), (66, 24)], CHAPEU[1], [chapeu])
    risco(r, [(53, 28), (75, 28)], TINTA_V[1], [chapeu], larg=1.4)
    pol(r, chapeu, [(59.4, 26.4), (63.6, 26.4), (63.6, 30), (59.4, 30)], OURO[2])
    r.recolorir([(60, 27), (61, 27)], OURO[3], so_de=[chapeu])
    r.recolorir([(61, 28), (62, 28)], CHAPEU[0], so_de=[chapeu])
    risco(r, [(59, 18), (63, 10)], CHAPEU[3], [chapeu])
    for (x0, y0, w, h) in ((66, 14, 4, 4), (55, 21, 4, 3)):
        r.recolorir(poligono([(x0, y0), (x0 + w, y0), (x0 + w, y0 + h), (x0, y0 + h)]), CHAPEU[3], so_de=[chapeu])
        for k in range(0, w + 1, 2):
            r.recolorir([(x0 + k, y0), (x0 + k, y0 + h)], CHAPEU[0], so_de=[chapeu])
    moedas = r.peca('ouro', linha=OURO[0])
    for (x, comp) in ((44, 7), (50, 4), (78, 5), (84, 8), (72, 3)):
        ytop = 32 + int(4.2 * math.sqrt(max(0.0, 1 - ((x - 64) / 24) ** 2)))
        r.pintar(moedas, linha_grossa([(x, ytop), (x, ytop + comp)], 0.5), PAPEL[0])
        r.pintar(moedas, elipse(x, ytop + comp + 1.6, 1.7, 1.7), OURO[2])
        r.recolorir([(x - 1, ytop + comp + 1)], OURO[3], so_de=[moedas])
    # o escuro debaixo da aba: o olho de moeda, o olho costurado e o sorriso de dentes finos
    rosto = r.peca('negro', linha=NEGRO[0])
    pol(r, rosto, [(53, 35), (75, 35), (72, 45), (56, 45)], NEGRO[0])
    olho = elipse(68, 38.4, 2.2, 2.2)
    r.pintar(rosto, olho, OURO[2])
    r.recolorir([(67, 37)], OURO[3], so_de=[rosto])
    r.recolorir([(68, 38), (68, 39)], OURO[0], so_de=[rosto])
    for (a, b) in (((57.6, 37), (61, 40)), ((61, 37), (57.6, 40))):
        r.pintar(rosto, linha_grossa([a, b], 0.5), TINTA_V[2])
    for k in range(9):
        x = 57 + k * 1.6
        y = 42.6 - math.sin(math.pi * k / 8) * 1.0 + (0.8 if k in (0, 8) else 0)
        r.pintar(rosto, poligono([(x - 0.5, y - 1.0), (x + 0.6, y - 1.0), (x, y + 1.4)]), DENTE[1])
    borda_escura(r, [p_ for p_ in r.pecas], escurece)
    halo(r, olho, [lambda x, y, c: mistura(c, OURO[2], 0.4) if c in NEGRO else c], no_fundo=False)
    halo(r, chama, [lambda x, y, c: VERDE[0] if c in NEGRO else c], no_fundo=False)
    brilho = {}
    def brilha(x, y, c):
        if c not in brilho:
            brilho[c] = mistura(c, VERDE[1], 0.35)
        return brilho[c]
    halo(r, vid, [brilha], na_figura=False)
    particulas(r, rnd, 14, (6, 6, 122, 118), [OURO[2], VERDE[1], 0x5AAAA6])
    r.olhos = set(olho)
    return r


def midra():
    """Midra, a Moedeira (Ganância, sob Mamrak): a cobiça que transforma gente em moeda. Uma aranha de
    ferro cujo corpo é uma moeda enorme de pé, com a serrilha, o anel de letras e a coroa de louros; a
    cara cunhada tem nove olhos vermelhos e uma bocarra dentada que racha a moeda e baba ouro derretido.
    Atrás, a pilha de moedas serrilhadas faz de abdome. Seis pernas de ferro com anéis de ouro nas
    juntas e garras de ouro. Um braço ergue o martelo de cunhar, que solta faíscas; o outro segura, com
    a tenaz, a moeda que ainda está em brasa. No chão, as moedas recém-cunhadas: cada uma tem um rosto
    que grita."""
    r = Retrato(S, S)
    rnd = random.Random(86)
    FUNDO = [0xB6BEBC, 0xC4CBC9, 0xD2D8D6, 0xE0E5E3]
    OURO = [0x4A300C, 0x7E5414, 0xB88422, 0xE6B440, 0xFFE68E]
    FERRO = [0x0A0A0E, 0x18181E, 0x2A2A32, 0x42424E, 0x62626E]
    OLHO = [0x5A0A10, 0xC0202C, 0xFF6A60]
    BRASA = [0xA8320E, 0xF07A20, 0xFFD070]
    MADEIRA = 0x5E3A1C
    ficha_alto(r, FUNDO, SELO_GANANCIA, cy=46, raio=22, sombra=(64, 121, 48))
    escurece = escuros(OURO, FERRO, OLHO, BRASA)

    # ---- a pilha de moedas serrilhadas atrás, inclinada como o abdome de uma aranha
    pilha = r.peca('ouro', linha=OURO[0])
    for k in range(9):
        x, y = 70 + k * 2.2, 66 - k * 3.4
        e = elipse(x, y, 11.6 - k * 0.5, 2.6)
        r.pintar(pilha, e, OURO[2])
        r.recolorir({q for q in e if q[1] < y - 0.8}, OURO[3], so_de=[pilha])
        r.recolorir({q for q in e if q[1] > y + 1.0}, OURO[1], so_de=[pilha])
        fundo_e = {q for q in e if (q[0], q[1] + 1) not in e}
        r.recolorir(fundo_e, OURO[0], so_de=[pilha])
        r.recolorir({q for q in fundo_e if q[0] % 2 == 0}, OURO[2], so_de=[pilha])

    # ---- as seis pernas de ferro, com os anéis de ouro nas juntas e as garras de ouro
    pernas = r.peca('ferro', linha=FERRO[0])
    juntas = r.peca('ouro', linha=OURO[0])
    for joelho, pe in (((30, 54), (14, 120)), ((24, 70), (24, 120)), ((34, 84), (40, 120))):
        for j, pp in ((joelho, pe), (esp([joelho])[0], esp([pe])[0])):
            base = (50 if j[0] < 64 else 78, 78)
            tubo_pintado(r, pernas, curva([base, j], 3), lambda t: 2.4 - t * 0.6, FERRO[1:5])
            tubo_pintado(r, pernas, curva([j, pp], 3), lambda t: 1.6 - t * 0.6, FERRO[1:5])
            espinho(r, pernas, j, (j[0] + (-3 if j[0] < 64 else 3), j[1] - 6), 1.3, FERRO[1:5])
            r.pintar(juntas, elipse(j[0], j[1], 2.2, 2.2), OURO[2])
            r.recolorir([(int(j[0]) - 1, int(j[1]) - 1)], OURO[4], so_de=[juntas])
            r.recolorir([(int(j[0]), int(j[1]))], OURO[0], so_de=[juntas])
            for f in (0.35, 0.7):
                mx, my = j[0] + (pp[0] - j[0]) * f, j[1] + (pp[1] - j[1]) * f
                r.pintar(juntas, linha_grossa([(mx - 1.4, my), (mx + 1.4, my)], 0.8), OURO[2])
            lado = -1 if j[0] < 64 else 1
            espinho(r, juntas, (pp[0], pp[1] - 2), (pp[0] + lado * 2.6, pp[1] + 1.4), 0.9, OURO[0:5])

    # ---- o braço do martelo de cunhar, que solta faíscas, com o cunho de ouro
    braco = r.peca('ferro', linha=FERRO[0])
    tubo_pintado(r, braco, curva([(56, 62), (40, 44), (30, 30)], 5), lambda t: 2.6 - t * 0.6, FERRO[1:5])
    r.pintar(juntas, elipse(40, 44, 1.8, 1.8), OURO[2])
    martelo = r.peca('ferro', linha=FERRO[0])
    r.pintar(martelo, linha_grossa([(29, 34), (29, 14)], 1.1), MADEIRA)
    mp = pol(r, martelo, [(16, 4), (40, 4), (40, 16), (16, 16)], FERRO[3])
    volume(r, martelo, mp, FERRO[1:5], raio=2.4)
    for x in (20, 36):
        risco(r, [(x, 5), (x, 15)], FERRO[1], [martelo])
    for (x, y) in ((18, 6), (38, 6), (18, 14), (38, 14)):
        r.recolorir([(x, y)], OURO[3], so_de=[martelo])
    cunho = pol(r, martelo, [(11, 6), (16, 6), (16, 14), (11, 14)], OURO[3])
    relevo(r, martelo, cunho, OURO[4], OURO[1])
    r.recolorir([(13, 9), (13, 10), (14, 9)], OURO[1], so_de=[martelo])
    r.pintar(martelo, elipse(29.4, 31.6, 2.6, 2.6), FERRO[3])
    faiscas = set()
    for (x, y, a, comp) in ((9, 4, -2.4, 3), (8, 10, 3.0, 4), (9, 16, 2.4, 3), (6, 8, -2.8, 2), (12, 2, -1.8, 2)):
        pts = linha_grossa([(x, y), (x + math.cos(a) * comp, y + math.sin(a) * comp)], 0.5)
        r.f_pixels(pts, BRASA[2])
        faiscas |= pts

    # ---- o outro braço e a tenaz com a moeda em brasa
    tubo_pintado(r, braco, curva([(72, 66), (96, 58), (104, 46)], 5), lambda t: 2.4 - t * 0.6, FERRO[1:5])
    r.pintar(juntas, elipse(96, 58, 1.8, 1.8), OURO[2])
    tenaz = r.peca('ferro', linha=FERRO[0])
    for dx in (-1.6, 1.6):
        r.pintar(tenaz, linha_grossa([(104, 46), (104 + dx, 38), (104 + dx * 0.6, 34)], 0.8), FERRO[3])
    brasa = elipse(104, 31.6, 3.4, 3.0)
    r.pintar(tenaz, brasa, BRASA[1])
    r.recolorir({q for q in brasa if q[1] < 31}, BRASA[2], so_de=[tenaz])
    r.recolorir({q for q in brasa if q[1] > 33}, BRASA[0], so_de=[tenaz])

    # ---- a moeda-corpo: a serrilha, o anel de letras, a coroa de louros e a cara de nove olhos
    moeda = r.peca('ouro', linha=OURO[0])
    mpx = pol(r, moeda, elipse(64, 78, 19, 19), OURO[3])
    campo = elipse(64, 78, 15.6, 15.6)
    borda = mpx - campo
    r.recolorir(borda, OURO[2], so_de=[moeda])
    for k in range(48):
        a = k * math.pi / 24
        if k % 2:
            r.recolorir(linha_grossa([(64 + math.cos(a) * 16.4, 78 + math.sin(a) * 16.4), (64 + math.cos(a) * 18.6, 78 + math.sin(a) * 18.6)], 0.5), OURO[1], so_de=[moeda])
    r.recolorir({q for q in borda if (q[0] - 64) * -0.6 + (q[1] - 78) * -0.8 > 11}, OURO[4], so_de=[moeda])
    r.recolorir({q for q in borda if (q[0] - 64) * -0.6 + (q[1] - 78) * -0.8 < -13}, OURO[0], so_de=[moeda])
    relevo(r, moeda, campo, OURO[1], OURO[4])
    for k in range(40):
        a = -math.pi / 2 + k * math.pi * 2 / 40
        if k % 5 == 4 or 18 <= k <= 22:
            continue
        x, y = 64 + math.cos(a) * 14.2, 78 + math.sin(a) * 14.2
        r.recolorir([(int(x), int(y))], OURO[1] if k % 2 else OURO[2], so_de=[moeda])
    for lado in (1, -1):
        for k in range(6):
            a = math.radians(110 + k * 16) if lado == 1 else math.radians(70 - k * 16)
            x, y = 64 + math.cos(a) * 11.6, 80 + math.sin(a) * 11.6
            folha = poligono(mecha((x, y), (x + math.cos(a - lado * 1.9) * 2.6, y + math.sin(a - lado * 1.9) * 2.6), 1.0, 0.0))
            r.recolorir(folha, OURO[4] if k % 2 else OURO[2], so_de=[moeda])
    coroa = poligono([(54, 70), (54, 63), (57.4, 66.4), (60.6, 61), (64, 65.6), (67.4, 61), (70.6, 66.4), (74, 63), (74, 70)])
    r.recolorir(coroa, OURO[3], so_de=[moeda])
    relevo(r, moeda, coroa, OURO[4], OURO[1])
    rosto = poligono(sim([(64, 69), (57.6, 70), (54.6, 74), (55, 81), (57.6, 87), (61, 90.4), (64, 91)]))
    r.recolorir(rosto, OURO[3], so_de=[moeda])
    relevo(r, moeda, rosto, OURO[4], OURO[1])
    # a bocarra dentada, que racha a moeda até a borda e baba ouro derretido
    boca = poligono([(54.6, 82), (60, 84.4), (64, 85.2), (68, 84.4), (73.4, 82), (71.4, 89), (66, 92.6), (64, 96.6), (62, 92.6), (56.6, 89)])
    r.recolorir(boca, FERRO[0], so_de=[moeda])
    r.recolorir({q for q in boca if q[1] >= 88}, OLHO[0], so_de=[moeda])
    for k in range(8):
        x = 56.4 + k * 2.2
        y = 82.6 + math.sin(math.pi * k / 7) * 2.2
        r.recolorir(poligono([(x - 0.8, y), (x + 0.8, y), (x, y + 2.6)]), OURO[4], so_de=[moeda])
    for k in range(5):
        x = 59.4 + k * 2.3
        y = 90.4 + math.sin(math.pi * k / 4) * 1.2
        r.recolorir(poligono([(x - 0.7, y + 0.6), (x + 0.7, y + 0.6), (x, y - 1.8)]), OURO[3], so_de=[moeda])
    trinca = linha_grossa([(64, 96.6), (63.4, 97.6), (64.4, 98.6)], 0.6)
    r.recolorir(trinca, FERRO[0], so_de=[moeda])
    olhos = r.peca('olho', linha=OLHO[0])
    pontos_olho = ((60, 76, 1.8), (68, 76, 1.8), (64, 72.6, 1.2), (58, 72.4, 1.0), (70, 72.4, 1.0), (61.4, 80, 0.9), (66.6, 80, 0.9), (56.6, 77.6, 0.8), (71.4, 77.6, 0.8))
    for (x, y, rr) in pontos_olho:
        r.pintar(olhos, elipse(x, y, rr + 0.6, rr + 0.4), OURO[0])
        e = elipse(x, y, rr, rr)
        r.pintar(olhos, e, OLHO[1])
        r.recolorir([(int(x - 0.4), int(y - 0.4))], OLHO[2], so_de=[olhos])
    derretido = r.peca('ouro', linha=None)
    for (x, y0, comp) in ((60.6, 91, 9), (66.4, 92, 13), (63.4, 97, 6)):
        r.pintar(derretido, linha_grossa([(x, y0), (x, y0 + comp)], 1.2), OURO[3])
        r.pintar(derretido, elipse(x, y0 + comp + 0.6, 1.1, 1.3), OURO[3])
        r.recolorir([(int(x), int(y0) + 1)], OURO[4], so_de=[derretido])

    # ---- no chão, as moedas recém-cunhadas: cada uma tem um rosto que grita
    caidas = r.peca('ouro', linha=OURO[0])
    for (x, y) in ((46, 117), (82, 118), (64, 120.4), (30, 112), (98, 112)):
        c_ = elipse(x, y, 4.2, 2.4)
        r.pintar(caidas, c_, OURO[3])
        r.recolorir({q for q in c_ if q[1] > y + 0.6}, OURO[1], so_de=[caidas])
        r.recolorir({q for q in c_ if q[1] < y - 1}, OURO[4], so_de=[caidas])
        r.recolorir([(x - 1, y - 1), (x + 1, y - 1)], OURO[0], so_de=[caidas])
        r.recolorir([(x, y), (x, y + 1)], OURO[0], so_de=[caidas])
    for (x, y) in ((40, 100), (86, 104), (50, 108), (78, 96)):
        r.pintar(caidas, elipse(x, y, 1.8, 1.2), OURO[3])
        r.recolorir([(x - 1, y - 1)], OURO[4], so_de=[caidas])

    borda_escura(r, [p_ for p_ in r.pecas if p_ is not derretido], escurece)
    halo(r, set().union(*[elipse(x, y, 1.8, 1.8) for x, y in ((60, 76), (68, 76))]), [lambda x, y, c: mistura(c, OLHO[1], 0.35) if c in OURO[2:] else c], no_fundo=False)
    brilho = {}
    def brilha(x, y, c):
        if c not in brilho:
            brilho[c] = mistura(c, BRASA[1], 0.4)
        return brilho[c]
    halo(r, brasa | faiscas, [brilha], na_figura=False)
    particulas(r, rnd, 14, (6, 4, 122, 118), [OURO[3], OURO[4], BRASA[2]])
    r.olhos = {q for q, d in r.dono.items() if d == olhos.id and r.cor[q] in (OLHO[1], OLHO[2])}
    return r


def seraphel():
    """Seraphel, o Espelho (Soberba, sob Lucendra). Uma figura pálida e comprida que flutua; o rosto é
    um espelho oval de moldura de prata, rachado, e no reflexo aparece um olho que não é o dele, de
    pupila em fenda, que pinga tinta pela racha. Coroa de pontas de vidro num aro de prata com pedras violeta, e
    uma gola alta de cacos de espelho. Atrás, as asas são cacos de espelho em leque, engastados em
    prata, alguns rachados, e lascas soltas flutuam em volta. A túnica comprida tem o corpete de cordão
    de prata, a faixa violeta com o fecho de espelho e lantejoulas que aumentam até a barra, onde o pano
    vira vidro e termina em fios que pingam. Os dedos compridos têm garras. Na mão, um espelho de mão
    de prata: quem se olha, se vê perfeito, e não consegue mais parar de olhar. No chão, os cacos que
    caíram."""
    r = Retrato(S, S)
    rnd = random.Random(87)
    FUNDO = [0xBAB8C6, 0xC8C6D3, 0xD6D4DF, 0xE3E1EA]
    VEST = [0x6E6884, 0x9A94AE, 0xC4BED4, 0xE6E2EE, 0xFAF8FC]
    ESP = [0x3A4660, 0x6A7EA0, 0xA4B8D4, 0xDCE8F6, 0xFFFFFF]
    VIDRO = [0x2C4A5A, 0x4E7A8C, 0x86B6C6, 0xC6E6EE]
    PRATA = [0x2C2838, 0x524E64, 0x86829A, 0xBEBACE, 0xEEECF6]
    VIOL = [0x221C4E, 0x3A3482, 0x5A54B4, 0x7E7AD8, 0xB0ACF0]
    RUBI = [0x4A0A16, 0x8E1422, 0xC8243A, 0xF4707A]
    NEGRO = [0x0A0A12, 0x1A1A26]
    ficha_alto(r, FUNDO, SELO_SOBERBA, cy=32, raio=19, sombra=(64, 121, 14))
    escurece = escuros(VEST, ESP, VIDRO, PRATA, VIOL, RUBI, NEGRO)
    LX, LY = -0.6, -0.8  # para onde fica a luz

    def caco(peca, b, a, comp, larg, rampa, racha=False, listras=True):
        """Um caco de espelho, da base b para o ângulo a: o lado da luz claro, o outro escuro, o fio de luz
        na aresta do meio e, se pedido, o risco do reflexo perto da ponta e uma racha."""
        dx, dy = math.cos(a), math.sin(a)
        nx, ny = -dy, dx
        pts = [(b[0] + nx * larg * 0.5, b[1] + ny * larg * 0.5),
               (b[0] + dx * comp * 0.55 + nx * larg, b[1] + dy * comp * 0.55 + ny * larg),
               (b[0] + dx * comp, b[1] + dy * comp),
               (b[0] + dx * comp * 0.5 - nx * larg * 0.7, b[1] + dy * comp * 0.5 - ny * larg * 0.7),
               (b[0] - nx * larg * 0.5, b[1] - ny * larg * 0.5)]
        pix = poligono(pts)
        nl = nx * LX + ny * LY
        for (x, y) in pix:
            s_ = (x + 0.5 - b[0]) * nx + (y + 0.5 - b[1]) * ny
            t = ((x + 0.5 - b[0]) * dx + (y + 0.5 - b[1]) * dy) / comp
            acesa = s_ * nl > 0
            if acesa:
                c = rampa[3] if t > 0.3 else rampa[2]
            else:
                c = rampa[1] if t < 0.72 else rampa[2]
            r.pintar(peca, [(x, y)], c)
        # o fio de luz na aresta do meio
        risco(r, [(b[0] + dx * comp * 0.25, b[1] + dy * comp * 0.25), (b[0] + dx * comp * 0.8, b[1] + dy * comp * 0.8)], rampa[4], [peca])
        if listras:
            m = (b[0] + dx * comp * 0.66, b[1] + dy * comp * 0.66)
            r.recolorir(linha_grossa([(m[0] + nx * larg * 0.9, m[1] + ny * larg * 0.9), (m[0] + dx * 2.2 - nx * larg * 0.6, m[1] + dy * 2.2 - ny * larg * 0.6)], 0.5) & pix,
                        rampa[4], so_de=[peca])
        if racha:
            m = (b[0] + dx * comp * 0.58, b[1] + dy * comp * 0.58)
            risco(r, [(m[0] + nx * larg, m[1] + ny * larg), (m[0] + dx * 1.2, m[1] + dy * 1.2),
                      (m[0] - nx * larg, m[1] - ny * larg)], rampa[1], [peca])
        return pix

    # ---- as asas: dois leques de cacos de espelho, apontando para fora, engastados em prata
    asas = r.peca('espelho', linha=ESP[0])
    engaste = r.peca('prata', linha=PRATA[0])
    for lado in (1, -1):
        for k, (ang, comp, larg) in enumerate(((-150, 16, 4.6), (-168, 18, 5.0), (174, 17, 4.6), (156, 15, 4.0), (138, 12, 3.4), (-132, 12, 3.6))):
            a = math.radians(ang)
            if lado < 0:
                a = math.pi - a
            b = (64 + math.cos(a) * 14, 50 + math.sin(a) * 14)
            caco(asas, b, a, comp, larg, ESP, racha=(k == 1 if lado > 0 else k == 3), listras=k in (0, 2, 4))
            r.pintar(engaste, elipse(b[0], b[1], 1.0, 1.0), PRATA[3])
    # ---- a gola alta, um leque de cacos de espelho atrás do pescoço
    gola = r.peca('espelho', linha=ESP[0])
    for k in range(9):
        a = math.radians(-168 + 156 * k / 8)
        tam = 8.2 - abs(k - 4) * 0.5
        b = (64 + math.cos(a) * 3.0, 39.4 + math.sin(a) * 1.4)
        caco(gola, b, a, tam, 2.6, ESP, listras=False)

    # ---- os fios de vidro que pingam da barra (atrás da túnica, que os cobre no começo)
    fios = r.peca('vidro', linha=VIDRO[0])
    for x0, comp, larg in ((53, 10, 0.6), (56, 18, 0.6), (59.4, 13, 1.2), (62, 22, 0.6), (64.6, 15, 0.6), (67, 20, 1.2),
                           (69.6, 12, 0.6), (72.4, 16, 0.6), (75, 9, 0.6)):
        x1, y1 = x0 + 0.4, 97 + comp
        fio = linha_grossa([(x0, 95), (x1, y1)], larg)
        r.pintar(fios, fio, VIDRO[2])
        if larg > 1:
            r.recolorir({q for q in fio if q[0] == min(p[0] for p in fio if p[1] == q[1])}, VIDRO[3], so_de=[fios])
        for t in ((0.55,) if comp in (18, 22, 20, 16) else ()):
            by = 97 + comp * t
            r.pintar(fios, elipse(x0 + 0.4 * t, by, 1.0, 1.2), VIDRO[2])
            r.pintar(fios, [(int(x0 + 0.4 * t - 0.5), int(by - 0.5))], VIDRO[3])
        r.pintar(fios, elipse(x1, y1 + 1, 0.9, 1.4), VIDRO[3])
        r.pintar(fios, [(int(x1 - 0.6), int(y1))], ESP[4])
        if comp in (22, 18):
            r.pintar(fios, [(int(x1), int(y1) + 4), (int(x1), int(y1) + 5)], VIDRO[2])

    # ---- a túnica comprida, de cintura fina, que vira vidro na barra
    vest = r.peca('pano', linha=VEST[0])
    forma = sim([(64, 37), (60, 37.6), (58, 41), (58.4, 50), (59.6, 60), (58, 72), (55, 86), (51.4, 98.6),
                 (53.2, 96.2), (55.2, 99.4), (57.4, 96.6), (59.6, 99.8), (61.8, 96.8), (64, 100)])
    vp = pol(r, vest, forma, VEST[2])
    volume(r, vest, vp, VEST, raio=4.0)
    # as dobras: a sombra e, à esquerda dela, a luz
    for a_, b_ in (((61, 62), (57, 96)), ((64, 62), (64, 98)), ((67, 62), (71, 96))):
        risco(r, [a_, b_], VEST[1], [vest])
        risco(r, [(a_[0] - 1, a_[1] + 2), (b_[0] - 1, b_[1] - 1)], VEST[4], [vest])
    # o corpete, com o cordão de prata cruzado
    corpete = pol(r, vest, sim([(64, 44.6), (61.6, 46), (60.8, 52), (61.4, 59.4), (64, 60)]), VEST[3])
    r.recolorir({q for q in corpete if q[0] >= 66}, VEST[2], so_de=[vest])
    for y in range(46, 59):
        if y % 2 == 0:
            r.recolorir([(63, y), (65, y)], PRATA[3], so_de=[vest])
        else:
            r.recolorir([(64, y)], PRATA[2], so_de=[vest])
    risco(r, [(58.6, 41.4), (64, 44.6), (69.4, 41.4)], PRATA[3], [vest])
    risco(r, [(59.4, 42.6), (64, 45.6), (68.6, 42.6)], PRATA[1], [vest])
    # as lantejoulas de espelho, mais e mais perto da barra, onde o pano vira vidro
    vidra = {VEST[4]: ESP[4], VEST[3]: ESP[3], VEST[2]: VIDRO[3], VEST[1]: VIDRO[2], VEST[0]: VIDRO[1]}
    for (x, y) in vp:
        if r.dono.get((x, y)) != vest.id:
            continue
        if y > 92:
            t = (y - 92) / 8
            if bayer(x, y) < t:
                r.cor[(x, y)] = vidra.get(r.cor[(x, y)], r.cor[(x, y)])
                continue
        if y > 66 and (x * 5 + y * 3) % 29 == 0 and bayer(x, y) < 0.2 + (y - 66) / 40:
            r.cor[(x, y)] = ESP[4] if r.cor[(x, y)] in (VEST[2], VEST[1]) else ESP[3]
    # a faixa violeta, o fecho de espelho e as duas pontas que caem
    faixa = r.peca('faixa', linha=None)
    fx = pol(r, faixa, [(58.6, 59.2), (69.4, 59.2), (69.6, 61.4), (58.4, 61.4)], VIOL[3])
    r.recolorir({q for q in fx if q[1] == 61}, VIOL[2], so_de=[faixa])
    for (x0, y0), (x1, y1) in (((62.6, 61), (61.4, 70)), ((65.4, 61), (66.4, 67.6))):
        pts = [(x0 - 0.8, y0), (x0 + 0.8, y0), (x1 + 0.7, y1), (x1 - 0.7, y1)]
        pp = pol(r, faixa, pts, VIOL[3])
        r.recolorir({q for q in pp if q[0] + 0.5 > (x0 + x1) / 2 + 0.4}, VIOL[2], so_de=[faixa])
        r.pintar(faixa, [(int(x1 - 1), int(y1)), (int(x1), int(y1)), (int(x1), int(y1) + 1)], PRATA[3])
    r.pintar(faixa, elipse(64, 60.4, 2.0, 1.8), PRATA[3])
    r.pintar(faixa, elipse(64, 60.4, 1.0, 0.9), ESP[3])
    r.pintar(faixa, [(64, 60)], ESP[4])

    # ---- os braços longos e finos, os punhos de prata e as mãos de garras
    bracos = r.peca('pano', linha=VEST[0])
    tubo_pintado(r, bracos, curva([(58, 44), (50, 60), (46, 76)], 5), lambda t: 1.8, VEST[1:4])
    tubo_pintado(r, bracos, curva([(70, 44), (80, 54), (86, 48)], 5), lambda t: 1.8, VEST[1:4])
    r.recolorir(linha_grossa([(44.6, 73.4), (48.4, 74.4)], 1.2), PRATA[2], so_de=[bracos])
    r.recolorir(linha_grossa([(83.6, 50.6), (85.6, 52.4)], 1.2), PRATA[2], so_de=[bracos])
    maos = r.peca('pano', linha=VEST[0])
    r.pintar(maos, elipse(46, 77, 1.8, 1.8), VEST[3])
    for (xa, ya), (xb, yb) in (((44.6, 78), (44, 82.4)), ((45.8, 78.4), (45.6, 83.4)), ((47, 78.2), (47.4, 82.6)), ((48, 77), (49.2, 79.6))):
        r.pintar(maos, linha_grossa([(xa, ya), (xb, yb)], 0.6), VEST[3])
        r.pintar(maos, [(int(xb), int(yb))], PRATA[2])
    r.pintar(maos, elipse(86, 47, 1.8, 1.8), VEST[3])
    for q in ((84, 45), (88, 48)):
        r.pintar(maos, [q], PRATA[2])
    # o espelho de mão: o cabo de prata torcido, a moldura com as bolinhas, a pedra violeta e o vidro
    espelho = r.peca('prata', linha=PRATA[0])
    cabo = linha_grossa([(85.8, 47.4), (90.4, 37.8)], 0.8)
    r.pintar(espelho, cabo, PRATA[3])
    r.recolorir({q for q in cabo if (q[0] + q[1]) % 3 == 0}, PRATA[4], so_de=[espelho])
    r.pintar(espelho, [(85, 48), (85, 49)], PRATA[3])
    mold = elipse(92, 31.6, 4.6, 5.8)
    r.pintar(espelho, mold, PRATA[3])
    r.recolorir({q for q in mold if q[0] < 91 and q[1] < 31}, PRATA[4], so_de=[espelho])
    r.recolorir({q for q in mold if q[0] > 93 and q[1] > 32}, PRATA[2], so_de=[espelho])
    vidro = elipse(92, 31.6, 3.6, 4.8)
    for (x, y) in vidro:
        v = 1 - (y - 27) / 9 - (x - 88) / 14
        r.pintar(espelho, [(x, y)], tom([ESP[1], ESP[2], ESP[3]], v, x, y))
    r.pintar(espelho, linha_grossa([(89.6, 31), (92, 28)], 0.5), ESP[4])
    r.pintar(espelho, linha_grossa([(90.4, 33.4), (93.4, 29.4)], 0.5), ESP[4])
    r.pintar(espelho, [(93, 34), (94, 34)], VIOL[4])
    for q, c in (((92, 24), PRATA[3]), ((92, 23), VIDRO[3]), ((86, 31), PRATA[3]), ((97, 32), PRATA[1]), ((91, 37), VIOL[3]), ((92, 37), VIOL[3]), ((92, 38), VIOL[1])):
        r.pintar(espelho, [q], c)

    # ---- o rosto: o espelho oval de moldura de prata, o céu refletido, a racha e o olho de outro
    rosto = r.peca('espelho', linha=ESP[0])
    rp = pol(r, rosto, elipse(64, 28, 6.6, 9.0), ESP[1])
    for (x, y) in rp:
        v = 1 - (y - 19) / 17 - (x - 58) / 30
        r.pintar(rosto, [(x, y)], tom([ESP[1], ESP[2], ESP[3]], v, x, y))
    for d in (0, 2.4):
        r.recolorir(linha_grossa([(59.4 + d, 27 - d * 0.2), (63 + d, 20.4 - d * 0.2)], 0.5) & rp, ESP[4], so_de=[rosto])
    aro = elipse(64, 28, 6.6, 9.0) - elipse(64, 28, 5.4, 7.8)
    r.recolorir(aro, PRATA[3], so_de=[rosto])
    r.recolorir({q for q in aro if q[0] < 64 and q[1] < 29}, PRATA[4], so_de=[rosto])
    r.recolorir({q for q in aro if q[0] > 65 and q[1] > 29}, PRATA[2], so_de=[rosto])
    # os arabescos dos lados da moldura e o pingente violeta no peito
    for q, c in (((56, 25), PRATA[3]), ((56, 26), PRATA[2]), ((57, 27), PRATA[3]), ((56, 30), PRATA[2]),
                 ((71, 25), PRATA[2]), ((71, 26), PRATA[1]), ((70, 27), PRATA[2]), ((71, 30), PRATA[1]),
                 ((64, 37), PRATA[3]), ((64, 38), VIOL[3]), ((63, 38), PRATA[2]), ((65, 38), PRATA[1]), ((64, 39), VIOL[2]), ((64, 40), VIOL[1])):
        r.pintar(rosto, [q], c)
    # a racha, o brilho na lasca, o olho de outro e a tinta que pinga
    for pts in ([(67.6, 21), (65.6, 25.4), (66.2, 27.4)], [(65.6, 25.4), (61.6, 26.6)], [(61.6, 26.6), (60.4, 31)]):
        risco(r, pts, NEGRO[1], [rosto])
    r.recolorir([(68, 23)], ESP[0], so_de=[rosto])
    r.recolorir([(64, 24)], ESP[4], so_de=[rosto])
    desenho(r, rosto, 62, 28, [".kkkkk.", "kwRNRwk", ".ooooo."], {'k': NEGRO[1], 'o': ESP[0], 'w': ESP[4], 'R': RUBI[2], 'N': NEGRO[0]})
    r.pintar(rosto, [(64, 29)], RUBI[3])
    for q, c in (((65, 31), NEGRO[1]), ((65, 32), NEGRO[1]), ((65, 33), ESP[0]), ((65, 34), NEGRO[1])):
        r.pintar(rosto, [q], c)

    # ---- a coroa: o aro de prata com as pedras violeta e as pontas de vidro
    coroa = r.peca('vidro', linha=VIDRO[0])
    for k in range(11):
        a = math.pi * (1.08 + 0.84 * k / 10)
        bx, by = 64 + math.cos(a) * 6.2, 22 + math.sin(a) * 3.2
        tam = 4.6 + (5 - abs(k - 5)) * 1.6 - (1.6 if k % 2 else 0)
        espinho(r, coroa, (bx, by), (bx + math.cos(a) * tam * 0.4, by + math.sin(a) * tam), 1.1,
                [VIDRO[0], VIDRO[1], VIDRO[2], VIDRO[3], ESP[4]])
    aro_c = [(64 + math.cos(math.pi * (1.04 + 0.92 * k / 16)) * 6.6, 22.6 + math.sin(math.pi * (1.04 + 0.92 * k / 16)) * 3.4) for k in range(17)]
    r.pintar(coroa, linha_grossa(aro_c, 1.4), PRATA[2])
    r.recolorir({q for q in linha_grossa(aro_c, 1.4) if q[0] < 63}, PRATA[3], so_de=[coroa])
    for q, c in (((64, 18), VIOL[3]), ((64, 19), VIOL[2]), ((63, 19), VIOL[4]), ((59, 20), VIOL[3]), ((69, 20), VIOL[2])):
        r.pintar(coroa, [q], c)

    borda_escura(r, list(r.pecas), escurece)
    # as lascas soltas que flutuam em volta das asas e os cacos que caíram no chão
    for (x, y) in ((30, 44), (98, 40), (34, 66), (95, 70), (40, 30), (88, 22)):
        r.f(x, y, ESP[3]); r.f(x + 1, y, ESP[2]); r.f(x, y + 1, ESP[1]); r.f(x + 1, y - 1, ESP[4])
    for (x, y) in ((52, 120), (57, 122), (70, 121), (75, 120), (63, 123)):
        r.f(x, y, ESP[2]); r.f(x + 1, y - 1, ESP[4]); r.f(x + 1, y, ESP[1])
    particulas(r, rnd, 18, (6, 4, 122, 118), [VIDRO[2], ESP[4], 0x6662C4])
    r.olhos = {(x, 29) for x in range(63, 68)}
    return r


def varion():
    """Varion, o Cavaleiro sem Rosto (Soberba, sob Lucendra): a obediência. Um cavaleiro no meio da
    transformação em monstro. O corpo virou sombra (curvado, de braços compridos que arrastam as garras
    no chão), e a armadura negra ainda está presa nele, rachando: o elmo, as ombreiras, o peitoral
    aberto, a manopla de um lado e a greva do outro, o cinto e a sobreveste rasgada. Pelas rachaduras
    escapa a luz fria da Deusa, que é tudo o que há dentro dele: pela fresta em T do elmo (não há rosto),
    pelo núcleo no peito, pelos antebraços e pelos cristais que furam as ombreiras. Em cima do elmo, a
    coroa negra e pingada. No chão, os pedaços da armadura que já caíram. É ele quem assiste, do morro,
    ao ataque do prólogo; derrotado, o elmo cai e só sobra a luz."""
    r = Retrato(S, S)
    rnd = random.Random(88)
    FUNDO = [0xBCBAC6, 0xC9C7D2, 0xD6D4DE, 0xE3E2EA]
    CORPO = [0x0A0E1C, 0x141A2E, 0x1F2742, 0x2D3758, 0x404C72]
    ARM = [0x05050A, 0x0E0D16, 0x1A1824, 0x292636, 0x3E3A50, 0x5E5A74]
    PRATA = [0x575268, 0x8A8498]
    LUZ = [0x1E3A6A, 0x2E66A8, 0x46A2D8, 0x7ED8F2, 0xDAFAFF]
    TAB = [0x150F28, 0x221A40, 0x34285C]
    CAPA = [0x07050C, 0x110D1A, 0x1C1628, 0x2A2038]
    ficha_alto(r, FUNDO, SELO_SOBERBA, cy=30, raio=25, sombra=(64, 121, 46))
    escurece = escuros(CORPO, ARM, LUZ, TAB, CAPA)
    luz_dir = (-0.6, -0.8)

    def cristal(peca, base, ponta, larg):
        """Um cristal de luz que fura a armadura: escuro na base, quase branco na ponta."""
        pix = poligono(mecha(base, ponta, larg, 0.0, bojo=0.3))
        (bx, by), (tx, ty) = base, ponta
        comp = math.hypot(tx - bx, ty - by) or 1
        nx, ny = -(ty - by) / comp, (tx - bx) / comp
        for (x, y) in pix:
            t = ((x + 0.5 - bx) * (tx - bx) + (y + 0.5 - by) * (ty - by)) / (comp * comp)
            lado = (x + 0.5 - bx) * nx + (y + 0.5 - by) * ny
            k = 0 if t < 0.12 else (1 if t < 0.36 else (2 if t < 0.64 else 3))
            if k >= 2 and lado * (nx * luz_dir[0] + ny * luz_dir[1]) < 0:
                k += 1
            r.pintar(peca, [(x, y)], LUZ[min(k, 4)])
        return pix

    def membro(peca, caminho, raio_fn, rampa, aneis=0):
        px = tubo_pintado(r, peca, curva(caminho, 5), raio_fn, rampa)
        if aneis:
            for (x, y), (t, s_, nx, ny) in px.items():
                if r.dono.get((x, y)) == peca.id and (t * aneis) % 1 < 0.14 and abs(s_) < 0.85:
                    r.cor[(x, y)] = rampa[0]
        return px

    # ---- as trevas que escorrem dele, atrás de tudo
    FUMO = [0x3A4466, 0x232A44, 0x12162A]
    fumo = r.peca('fumaca', linha=None)
    for raiz, ponta, larg, fase in (((40, 44), (12, 22), 4.4, 0.0), ((36, 58), (4, 50), 3.6, 2.0), ((88, 44), (116, 22), 4.4, 3.0),
                                    ((92, 58), (124, 50), 3.6, 1.2), ((40, 92), (14, 108), 3.2, 0.8), ((88, 92), (114, 108), 3.2, 2.6),
                                    ((56, 30), (44, 2), 3.0, 1.6), ((72, 30), (86, 2), 3.0, 4.2)):
        fumaca(r, fumo, raiz, ponta, larg, FUMO, ondas=1.4, amp=3.6, fase=fase)

    # ---- a capa curta, em farrapos, atrás do corpo
    capa = r.peca('pano', linha=CAPA[0])
    forma = [(44, 34), (84, 34), (92, 44), (94, 62), (96, 84), (92, 80), (90, 93), (85, 84), (82, 97), (77, 86), (72, 95), (64, 86),
             (56, 95), (51, 86), (46, 97), (43, 84), (38, 93), (36, 80), (32, 84), (34, 62), (36, 44)]
    pol(r, capa, forma, CAPA[1])
    tinge(r, [(44, 34), (64, 34), (64, 86), (56, 95), (51, 86), (46, 97), (43, 84), (38, 93), (36, 80), (32, 84), (34, 62), (36, 44)], CAPA[2], [capa])
    for (a, b) in (((40, 50), (37, 90)), ((88, 50), (91, 90))):
        risco(r, [a, b], CAPA[0], [capa])
    risco(r, [(38, 52), (35, 82)], CAPA[3], [capa])

    # ---- as pernas, agachadas: a de cá já é monstro; a de lá ainda tem a joelheira, a greva e o escarpe
    carne = r.peca('carne', linha=CORPO[0])
    coxa_l = membro(carne, [(55, 74), (49, 85), (44, 95)], lambda t: 5.4 - t * 1.0, CORPO[1:5], aneis=4)
    membro(carne, [(44, 95), (45.4, 104), (47, 112)], lambda t: 4.0 - t * 1.0, CORPO[1:5], aneis=3)
    for b_, p_ in (((44.6, 112), (38.6, 119.6)), ((47.4, 113), (46, 121)), ((50, 112), (53.4, 120)), ((45, 110), (40.6, 112))):
        espinho(r, carne, b_, p_, 1.3, CORPO)
    coxa_r = membro(carne, [(73, 74), (79, 85), (84, 95)], lambda t: 5.4 - t * 1.0, CORPO[1:5], aneis=4)
    membro(carne, [(84, 95), (82.6, 104), (81, 112)], lambda t: 4.0 - t * 1.0, CORPO[1:5])
    perna = r.peca('arma', linha=ARM[0])
    gv = pol(r, perna, [(79.4, 98), (86, 98), (84.6, 112), (78.6, 112)], ARM[3])
    volume(r, perna, gv, ARM[1:6], raio=2.0)
    risco(r, [(82.6, 100), (81.8, 111)], PRATA[0], [perna])
    jp = pol(r, perna, [(79, 91), (88.6, 91), (88, 97.6), (84, 100.6), (79.6, 97.6)], ARM[4])
    volume(r, perna, jp, ARM[2:6], raio=1.6)
    risco(r, [(79.4, 91.4), (88.2, 91.4)], PRATA[1], [perna])
    espinho(r, perna, (87.6, 94), (93.6, 91), 1.4, ARM[1:6])
    sab = pol(r, perna, [(78, 112), (85.6, 112), (90.6, 117), (91, 121.4), (77.4, 121.4)], ARM[2])
    volume(r, perna, sab, ARM[1:5], raio=1.4)
    risco(r, [(78.4, 112.6), (85.4, 112.6)], PRATA[0], [perna])
    for b_, p_ in (((89.6, 118), (94.6, 121.4)), ((87, 119), (90.6, 122))):
        espinho(r, carne, b_, p_, 1.0, CORPO)
    r.recolorir([(88, 117), (89, 118)], LUZ[2], so_de=[perna])

    # ---- o tronco de sombra, com os anéis de carne
    tronco = r.peca('carne', linha=CORPO[0])
    tp = pol(r, tronco, sim([(64, 33), (56, 32.4), (48, 30.6), (40, 33), (34.6, 40), (33.4, 50), (36, 60), (42, 68), (48, 76), (54, 80), (64, 81)]), CORPO[2])
    volume(r, tronco, tp, CORPO[1:5], raio=7.0)
    for k in range(5):
        y = 60 + k * 4.2
        arco = [(40 + k * 1.6, y - 2), (52, y + 1.4), (64, y + 2), (76, y + 1.4), (88 - k * 1.6, y - 2)]
        risco(r, curva(arco, 6), CORPO[0], [tronco])
        risco(r, curva([(x, y_ - 1) for x, y_ in arco[:3]], 6), CORPO[3], [tronco])

    # ---- a sobreveste rasgada e o cinto
    tabardo = r.peca('pano', linha=TAB[0])
    pol(r, tabardo, [(56, 68), (72, 68), (73.4, 92), (70, 88.6), (68.4, 98), (65, 90.6), (62.6, 100), (60, 90), (56.6, 95), (54.6, 90)], TAB[1])
    tinge(r, [(64, 68), (72, 68), (73.4, 92), (70, 88.6), (68.4, 98), (65, 90.6), (64, 95)], TAB[0], [tabardo])
    risco(r, [(57, 69), (55.6, 89)], TAB[2], [tabardo])
    desenho(r, tabardo, 60, 75, ["k.......k", ".k.....k.", "..kkkkk..", ".kk...kk.", "kk.....kk", ".kk...kk.", "..kkkkk.."],
            {'k': TAB[2]})
    cinto = r.peca('arma', linha=ARM[0])
    pol(r, cinto, [(45.6, 65), (82.4, 65), (83, 69.6), (45, 69.6)], ARM[2])
    risco(r, [(46, 65.6), (82, 65.6)], ARM[4], [cinto])
    pol(r, cinto, [(60.6, 64.4), (67.4, 64.4), (67.4, 70.4), (60.6, 70.4)], PRATA[0])
    r.recolorir(poligono([(62.6, 66.4), (65.4, 66.4), (65.4, 68.4), (62.6, 68.4)]), ARM[1], so_de=[cinto])
    r.recolorir([(61, 65), (62, 65), (63, 65)], PRATA[1], so_de=[cinto])

    # ---- o peitoral, aberto ao meio: dentro, o núcleo de luz rachado
    peito = r.peca('arma', linha=ARM[0])
    abertura = elipse(64, 50.6, 7.4, 7.8)
    for a in (0.3, 1.4, 2.6, 3.5, 4.4, 5.5):
        abertura |= poligono(mecha((64 + math.cos(a) * 6.6, 50.6 + math.sin(a) * 7.0), (64 + math.cos(a) * 10.6, 50.6 + math.sin(a) * 11.0), 1.6, 0.0))
    placa = poligono(sim([(64, 35), (57, 35), (50.6, 38), (49, 47), (51, 56), (56, 61.6), (64, 63)])) - abertura
    pol(r, peito, placa, ARM[3])
    volume(r, peito, placa, ARM[1:6], raio=5.0)
    beira = {q for q in placa if any((q[0] + dx, q[1] + dy) in abertura for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
    r.recolorir(beira, PRATA[0], so_de=[peito])
    r.recolorir({q for q in beira if q[0] < 64}, PRATA[1], so_de=[peito])
    for arco_ in ([(51, 40), (56, 37), (61, 36.4)], [(52.4, 55.4), (56, 59.4), (60, 61)]):
        for a_ in (arco_, esp(arco_)):
            risco(r, curva(a_, 4), ARM[1], [peito])
    nucleo = r.peca('luz', linha=None)
    r.pintar(nucleo, abertura, CORPO[0])
    r.recolorir({q for q in abertura if math.hypot(q[0] + 0.5 - 64, q[1] + 0.5 - 50.6) > 6.4}, CORPO[1], so_de=[nucleo])
    for a in (0.2, 0.9, 1.7, 2.5, 3.3, 4.1, 4.9, 5.7):
        r.recolorir(linha_grossa([(64 + math.cos(a) * 4.6, 50.6 + math.sin(a) * 4.8), (64 + math.cos(a) * 9.4, 50.6 + math.sin(a) * 9.8)], 0.5),
                    LUZ[1], so_de=[nucleo])
    orbe = elipse(64, 50.6, 4.6, 4.8)
    for (x, y) in orbe:
        d = math.hypot((x + 0.5 - 64) / 4.6, (y + 0.5 - 50.6) / 4.8)
        r.pintar(nucleo, [(x, y)], LUZ[4] if d < 0.42 else (LUZ[3] if d < 0.78 else LUZ[2]))
    for a in (0.5, 1.9, 3.4, 4.6, 5.6):
        r.recolorir(linha_grossa([(64 + math.cos(a) * 1.6, 50.6 + math.sin(a) * 1.7), (64 + math.cos(a) * 4.6, 50.6 + math.sin(a) * 4.8)], 0.5),
                    LUZ[2], so_de=[nucleo])
    fontes = set(orbe)
    trincas = set()
    for sem in ((56, 44, 3.6), (72, 44, -0.6), (56, 57, 2.4), (72, 57, 0.7), (60, 39, -1.8), (68, 39, -1.2)):
        trincas |= rachaduras([sem], placa, random.Random(int(sem[0] * 7 + sem[1])), passos=(4, 8))
    r.recolorir(trincas, LUZ[2], so_de=[peito])
    rach_corpo = rachaduras([(46, 62, 2.6), (82, 62, 0.6), (50, 72, 2.0), (78, 72, 1.2)], tp, random.Random(5), passos=(4, 7))
    r.recolorir(rach_corpo, LUZ[1], so_de=[tronco])

    # ---- os braços compridos: em cima, carne de sombra; os antebraços são luz, presos em restos de armadura
    ombro_l = membro(carne, [(38, 42), (30.6, 58), (25, 73)], lambda t: 5.8 - t * 0.8, CORPO[1:5], aneis=5)
    ombro_r = membro(carne, [(90, 42), (97.4, 58), (103, 73)], lambda t: 5.8 - t * 0.8, CORPO[1:5], aneis=5)
    veias = set()
    for px_, sem in ((ombro_l, [(30, 62, 1.9), (34, 50, 2.2)]), (ombro_r, [(98, 62, 1.2), (94, 50, 0.9)]),
                     (coxa_l, [(50, 84, 2.0)]), (coxa_r, [(78, 84, 1.1)])):
        veias |= rachaduras(sem, {q for q in px_ if r.dono.get(q) == carne.id}, random.Random(int(sem[0][0] * 3 + sem[0][1])), passos=(4, 8))
    r.recolorir(veias, LUZ[1], so_de=[carne])
    luzb = r.peca('luz', linha=LUZ[0])
    braco_l = membro(luzb, [(25, 73), (21.6, 85), (20, 96)], lambda t: 5.2 + t * 0.8, LUZ[1:5])
    braco_r = membro(luzb, [(103, 73), (106.4, 85), (108, 96)], lambda t: 5.2 + t * 0.8, LUZ[1:5])
    fontes |= {q for q, v in braco_l.items() if abs(v[1]) < 0.3} | {q for q, v in braco_r.items() if abs(v[1]) < 0.3}
    restos = r.peca('arma', linha=ARM[0])
    for (q, (t, s_, nx, ny)) in braco_l.items():
        if 0.06 < t < 0.2 or 0.74 < t < 0.86:
            r.pintar(restos, [q], ARM[3] if s_ < 0 else ARM[1])
    for (q, (t, s_, nx, ny)) in braco_r.items():
        fenda = abs(s_ + 0.15 - 0.28 * math.sin(t * 13)) < 0.2
        if t > 0.08 and not fenda:
            r.pintar(restos, [q], ARM[4] if s_ < -0.45 else (ARM[3] if s_ < 0.2 else ARM[1]))
    r.pintar(restos, elipse(103, 73, 5.0, 4.4), ARM[3])
    volume(r, restos, elipse(103, 73, 5.0, 4.4), ARM[1:6], raio=2.0)
    espinho(r, restos, (106, 71.6), (113, 65), 2.0, ARM[1:6])
    for (q, (t, s_, nx, ny)) in braco_r.items():
        if t > 0.94:
            r.recolorir([q], PRATA[0], so_de=[restos])

    # ---- as mãos no chão: a de cá, garra de monstro; a de lá, ainda na manopla, com as garras furando os dedos
    maos = r.peca('carne', linha=CORPO[0])
    mp = elipse(20.6, 103.6, 6.6, 6.2)
    r.pintar(maos, mp, CORPO[2])
    volume(r, maos, mp, CORPO[1:5], raio=2.6)
    for x in (16, 20, 24):
        risco(r, [(x, 100), (x + 0.6, 107)], CORPO[1], [maos])
    for b_, p_, cv in (((15, 107), (8.4, 119.4), 1.0), ((19, 109), (15.4, 122), 0.7), ((23.4, 109), (24, 122.6), 0.0), ((26.6, 106.4), (31.6, 119.4), -0.8),
                       ((26.4, 100), (33.4, 106.6), -0.5)):
        espinho(r, maos, b_, p_, 2.1, CORPO, curva_=cv)
    manopla = r.peca('arma', linha=ARM[0])
    mg = elipse(107.4, 103.6, 6.6, 6.2)
    r.pintar(manopla, mg, ARM[3])
    volume(r, manopla, mg, ARM[1:6], raio=2.6)
    for k in range(4):
        r.recolorir([(102 + k * 3, 105), (103 + k * 3, 105)], PRATA[1], so_de=[manopla])
        r.recolorir([(102 + k * 3, 106), (103 + k * 3, 106)], ARM[1], so_de=[manopla])
    risco(r, [(103, 98), (112, 98)], PRATA[0], [manopla])
    for b_, p_, cv in (((101.4, 106.4), (96.4, 119.4), 0.8), ((105, 109), (104, 122.6), 0.0), ((109.4, 109), (113, 122), -0.7), ((113, 107), (119.6, 119.4), -1.0),
                       ((101.6, 100), (94.6, 106.6), 0.5)):
        espinho(r, manopla, b_, p_, 2.0, ARM[1:6], curva_=cv)
    vaza = {(102, 108), (105, 110), (109, 110), (112, 108), (103, 108), (110, 110)}
    for q in vaza:
        r.recolorir([q], LUZ[3], so_de=[manopla])
    fontes |= vaza

    # ---- as ombreiras rachadas, e os cristais de luz que furam a armadura
    ombros = r.peca('arma', linha=ARM[0])
    om = [(52, 32), (46, 29), (38, 31), (33, 38), (32.4, 48), (36.4, 52), (44, 50), (50, 44)]
    oms = []
    for pp in (om, esp(om)):
        op = pol(r, ombros, pp, ARM[3])
        volume(r, ombros, op, ARM[1:6], raio=4.0)
        oms.append(op)
    for k, dy in enumerate((5, 10)):
        lam_ = [(52, 31 + dy), (46, 28.6 + dy), (38, 30.6 + dy), (33.4, 37.6 + dy)]
        for a_ in (lam_, esp(lam_)):
            risco(r, curva(a_, 4), ARM[1], [ombros])
            risco(r, curva([(x, y_ - 1) for x, y_ in a_], 4), ARM[4], [ombros])
    for a_ in ([(52, 32.4), (46, 29.4), (38, 31.4), (33.4, 38.4), (32.8, 47)],):
        for b_ in (a_, esp(a_)):
            risco(r, curva(b_, 4), PRATA[0], [ombros])
    buraco = elipse(86, 44, 3.4, 2.6) | elipse(90, 47, 2.4, 2.0)
    r.recolorir(buraco, CORPO[2], so_de=[ombros])
    r.recolorir({q for q in buraco if q[1] <= 43}, CORPO[1], so_de=[ombros])
    tr_o = rachaduras([(40, 36, 1.0), (46, 40, 2.2), (88, 36, 2.2), (82, 40, 0.8)], oms[0] | oms[1], random.Random(11), passos=(4, 8))
    r.recolorir(tr_o, LUZ[2], so_de=[ombros])
    cristais = r.peca('luz', linha=LUZ[0])
    for base, ponta, w in (((38.6, 34), (30, 6), 2.4), ((43, 31.6), (39, 13), 1.9), ((35.4, 40), (21, 21), 2.0), ((47.4, 31), (46.6, 20), 1.4),
                           ((33.6, 45), (17, 37), 1.5), ((53.6, 32), (51, 8), 1.5),
                           ((89.4, 34), (99, 9), 2.5), ((85, 31.6), (88.6, 15), 1.7), ((92.6, 40), (108, 19), 2.0), ((80.6, 31), (80, 23), 1.2),
                           ((94.4, 46), (112, 39), 1.5), ((74.4, 32), (78.6, 4), 1.7),
                           ((21, 80), (9, 70), 1.5), ((107, 80), (119, 70), 1.5), ((17, 90), (6, 88), 1.2), ((111, 90), (122, 87), 1.2)):
        px_ = cristal(cristais, base, ponta, w)
        fontes |= {q for q in px_ if r.cor.get(q) in (LUZ[3], LUZ[4])}

    # ---- o elmo, torto: sem rosto, só o vazio e um olho de luz em fenda; a rachadura escorre luz
    # pelo queixo partido em dentes; em cima, a coroa negra e pingada
    ang = -0.2
    def g(pts, cx=64, cy=28, dx=-1.0, dy=3.0):
        return [(cx + (x - cx) * math.cos(ang) - (y - cy) * math.sin(ang) + dx, cy + (x - cx) * math.sin(ang) + (y - cy) * math.cos(ang) + dy) for x, y in pts]
    coroa = r.peca('arma', linha=ARM[0])
    xs = [55.6, 57.2, 58.8, 60.4, 62.2, 64, 65.8, 67.4, 69, 70.6, 72.4]
    topos = [10, 4.4, 8.6, 1.0, 6.4, -1.0, 5.6, 2.4, 8.6, 5.0, 11]
    for k, (x, topo) in enumerate(zip(xs, topos)):
        base_y = 16 + ((x - 64) / 9) ** 2 * 5
        curva_x = (x - 64) * 0.22 + (1.6 if k % 3 == 1 else 0)
        pts = g([(x, base_y), (x + curva_x * 0.5, (base_y + topo) / 2), (x + curva_x, topo)])
        r.pintar(coroa, linha_grossa(pts, 1.7 if k % 2 == 0 else 1.2), CORPO[1] if k % 2 else ARM[2])
        r.recolorir([(int(pts[-1][0]), int(pts[-1][1]) + 1)], CORPO[3] if x < 64 else CORPO[2], so_de=[coroa])
    elmo = r.peca('arma', linha=ARM[0])
    ep = pol(r, elmo, g(sim([(64, 15), (59, 16), (56, 20), (55.4, 28), (56.6, 34), (59, 37.4), (64, 38.4)])), ARM[3])
    volume(r, elmo, ep, ARM[1:6], raio=3.6)
    risco(r, g([(64, 15.6), (64, 21)]), ARM[5], [elmo])
    vazio = poligono(g([(57.4, 23.2), (70.6, 23.2), (70.6, 26.2), (65.8, 26.2), (65.8, 32.6), (62.2, 32.6), (62.2, 26.2), (57.4, 26.2)]))
    r.recolorir(vazio, CORPO[0], so_de=[elmo])
    olho = poligono(g([(64, 21.8), (65.6, 24.8), (64, 28.4), (62.4, 24.8)]))
    r.recolorir(olho, LUZ[3], so_de=[elmo])
    nucleo_olho = {(int(x), int(y)) for x, y in g([(64, 24.4), (64, 25.4)])}
    r.recolorir(nucleo_olho, LUZ[4], so_de=[elmo])
    trinca_e = linha_grossa(g([(64, 28.4), (63, 30.6), (65, 33), (63.4, 35.6), (64.6, 38.6)]), 0.7)
    r.recolorir(trinca_e, LUZ[2], so_de=[elmo])
    r.recolorir(linha_grossa(g([(58.4, 16.6), (60, 19), (59, 21), (60.4, 23)]), 0.6), LUZ[1], so_de=[elmo])
    for q in g([(58, 29), (58, 31), (70, 29), (70, 31)]):
        r.recolorir([(int(q[0]), int(q[1]))], LUZ[1], so_de=[elmo])
    dentes = r.peca('arma', linha=ARM[0])
    for k in range(6):
        x = 57.6 + k * 2.4
        base = g([(x - 1.0, 36.6 - abs(x - 64) * 0.3), (x + 1.0, 36.6 - abs(x - 64) * 0.3), (x + 0.2, 40.6 + (k % 2) * 1.6 - abs(x - 64) * 0.3)])
        espinho(r, dentes, ((base[0][0] + base[1][0]) / 2, (base[0][1] + base[1][1]) / 2), base[2], 1.0, ARM[1:6])
    baba = r.peca('luz', linha=None)
    queixo = g([(64.6, 38.6)])[0]
    for (x0, comp) in ((queixo[0], 7), (queixo[0] - 4, 4), (queixo[0] + 3.4, 5)):
        y0 = queixo[1] + (0 if x0 == queixo[0] else 1)
        r.pintar(baba, linha_grossa([(x0, y0), (x0, y0 + comp)], 0.6), LUZ[2])
        r.pintar(baba, [(int(x0), int(y0 + comp))], LUZ[3])
    fontes |= olho | trinca_e

    # ---- no chão, os pedaços da armadura que já caíram
    cacos = r.peca('arma', linha=ARM[0])
    for pts in ([(33, 117), (39, 115.4), (41, 119), (35, 120.6)], [(56, 119), (61, 118), (60.4, 121.4), (55, 121.4)], [(95, 118.6), (99, 117.4), (99.6, 120.6), (94, 121)]):
        cp_ = pol(r, cacos, pts, ARM[3])
        r.recolorir({q for q in cp_ if q[1] <= min(p[1] for p in pts) + 1}, ARM[4], so_de=[cacos])

    borda_escura(r, [p_ for p_ in r.pecas if p_.material != 'luz'], escurece)
    escuros_luz = {c: LUZ[0] for c in CORPO[:3] + ARM[:3] + CAPA + TAB}
    escuros_luz.update({c: LUZ[1] for c in CORPO[3:] + ARM[3:]})
    halo(r, fontes, [lambda x, y, c: escuros_luz.get(c, c)], no_fundo=False)
    brilho = {}
    def brilha(x, y, c):
        if c not in brilho:
            brilho[c] = mistura(c, LUZ[3], 0.35 if c in FUNDO else 0.45)
        return brilho[c] if c not in brilho.values() else c
    halo(r, fontes, [brilha], na_figura=False)
    particulas(r, rnd, 26, (4, 2, 124, 116), [LUZ[2], LUZ[3], LUZ[4]])
    r.olhos = olho | nucleo_olho
    return r


# ---------------------------------------------------------------- Leonel, o novo Carniceiro

def leonel():
    """Sir Leonel no meio da transformação no novo Carniceiro (Ira), no fim do Ato I. Metade ainda é o
    Cavaleiro da Aurora, de pé: a armadura de aço, o cabelo dourado penteado para trás, um olho azul de
    gelo, com a sobrancelha de quem não entende por que dói, e a mão de cá que finca a espada no chão,
    como se pudesse se segurar nela. A outra metade já é o Carniceiro: a máscara de crânio de javali
    cresce por cima do rosto, com a presa e o olho em brasa, e a crina toma o lugar do cabelo; o braço
    de lá estourou a braçadeira, inchado e cinza de cadáver, preso em correntes, e ergue o cutelo do
    Rhazor; o gancho de carne fura a ombreira rachada, e o casco fendido racha o escarpe. O avental de
    couro está costurado por cima da sobreveste creme, e o berrante rachado pende do cinto. O brasão do
    peito queimou até ficar preto: pelas rachaduras escapa a brasa da Ira, que queima por dentro. Nada
    de luz dourada: o que brilha nele é brasa."""
    r = Retrato(S, S)
    rnd = random.Random(90)
    FUNDO = [0xC2B8AE, 0xCFC6BC, 0xDBD3CA, 0xE6E0D8]
    ACO = [0x1C1D26, 0x333543, 0x52566A, 0x787D92, 0xA2A8BA, 0xCCD1DE]
    LATAO = [0x3A2A16, 0x5C4422, 0x7E6232]
    PELE = [0x5E3C38, 0x9A6C60, 0xC8967E, 0xE6BCA2]
    LOURO = [0x6E4A16, 0xB08030, 0xDCB44E, 0xF6DC86]
    GELO = [0x2A5A9A, 0x6AA8E0]
    CARNE = [0x1A1218, 0x2E2228, 0x46363A, 0x625052, 0x806A68]
    OSSO = [0x6E6656, 0x9E9680, 0xCEC6AE, 0xF2ECD8]
    COURO = [0x140E0A, 0x261A12, 0x3E2C1C, 0x5A4028]
    TAB = [0x5A5044, 0x857A66, 0xAEA288, 0xD2C6AA]
    CAPA = [0x0C0E1C, 0x151B34, 0x20294C, 0x2F3B66]
    SANGUE = [0x4A060C, 0x8A1218, 0xC02028, 0xF0503C]
    BRASA = [0x5A1A08, 0x9A3410, 0xD85A1C, 0xF68A3A, 0xFFC090]
    FERRUGEM = [0x5A2E16, 0x8E4E26]
    QUEIMADO = [COURO[0], COURO[1], CARNE[1]]
    CICATRIZ = 0x9A5A5E
    ficha_alto(r, FUNDO, SELO_IRA, cy=30, raio=24, sombra=(64, 121, 40))
    escurece = escuros(ACO, LATAO, PELE, LOURO, CARNE, OSSO, COURO, TAB, CAPA, SANGUE)
    nucleos = set()     # o miolo da brasa, que esquenta o que está em volta
    V4 = ((1, 0), (-1, 0), (0, 1), (0, -1))

    # As peças, na ordem em que ganham a linha umas contra as outras: o que é fino e claro (corrente,
    # gancho) vem antes do que está embaixo dele, para a linha escura cair em volta, e não em cima.
    capa = r.peca('pano', linha=CAPA[0])
    crina = r.peca('couro', linha=COURO[0])
    cutelos = r.peca('aco', linha=ACO[0])
    canela = r.peca('carne', linha=CARNE[0])
    casco = r.peca('couro', linha=COURO[0])
    pernas = r.peca('aco', linha=ACO[0])
    joelhos = r.peca('aco', linha=ACO[0], entre_si=True, linha_mesmo=ACO[0])
    estouro = r.peca('carne', linha=CARNE[0])
    peito = r.peca('aco', linha=ACO[0])
    sobreveste = r.peca('pano', linha=TAB[0])
    avental = r.peca('pano', linha=COURO[0])
    cinto = r.peca('couro', linha=COURO[0])
    berrante = r.peca('osso', linha=OSSO[0])
    espada = r.peca('aco', linha=ACO[0], entre_si=True, linha_mesmo=ACO[0])
    braco_c = r.peca('aco', linha=ACO[0], entre_si=True, linha_mesmo=ACO[0])
    elos = r.peca('aco', linha=None)
    braco_d = r.peca('carne', linha=CARNE[0])
    restos = r.peca('aco', linha=ACO[0])
    maos = r.peca('carne', linha=CARNE[0])
    ganchos = r.peca('aco', linha=None)
    ombros = r.peca('aco', linha=ACO[0], entre_si=True, linha_mesmo=ACO[0])
    pescoco = r.peca('pele', linha=PELE[0])
    gorjal = r.peca('aco', linha=ACO[0], entre_si=True, linha_mesmo=ACO[0])
    rosto = r.peca('pele', linha=PELE[0])
    cabelo = r.peca('cabelo', linha=LOURO[0])
    presa = r.peca('osso', linha=OSSO[0])
    mascara = r.peca('osso', linha=OSSO[0])
    gotas = r.peca('carne', linha=None)

    def placa(peca, pts, raio=2.4, rampa=ACO[1:6]):
        """Uma placa de armadura (ou de carne) com volume."""
        px = poligono(pts) if isinstance(pts, list) else set(pts)
        r.pintar(peca, px, rampa[len(rampa) // 2])
        volume(r, peca, px, rampa, raio=raio)
        return px

    def brasa(pix, peca, miolo=False):
        """A brasa da Ira, que vaza pelas rachaduras (o pixel continua da sua peça)."""
        pix = {q for q in pix if r.dono.get(q) == peca.id}
        r.recolorir(pix, BRASA[4] if miolo else BRASA[3], so_de=[peca])
        if miolo:
            nucleos.update(pix)
        return pix

    def de(peca, pix):
        return {q for q in pix if r.dono.get(q) == peca.id}

    def costura(pts, pecas, linha=CICATRIZ, ponto=CARNE[0]):
        risco(r, curva(pts, 6), linha, pecas)
        lista = sorted(linha_grossa(curva(pts, 6), 0.5), key=lambda q: (q[1], q[0]))
        for i, (x, y) in enumerate(lista):
            if i % 3 == 0:
                r.recolorir([(x - 1, y), (x + 1, y)], ponto, so_de=pecas)

    # ---- a capa azul da Igreja, atrás de tudo: rasgada, e o sangue já subiu pela barra
    forma = [(46, 34), (82, 34), (90, 44), (95, 62), (99, 84), (102, 109), (97, 103.4), (93.6, 112), (88.4, 103), (84, 110.6),
             (79, 104), (49, 104), (44, 110.6), (39.6, 103), (34.4, 112), (31, 103.4), (26, 109), (29, 84), (33, 62), (38, 44)]
    cpix = pol(r, capa, forma, CAPA[2])
    tinge(r, [(64, 34), (82, 34), (90, 44), (95, 62), (99, 84), (102, 112), (64, 112)], CAPA[1], [capa])
    for (a, b) in (((41, 48), (34, 104)), ((87, 48), (94, 104)), ((45, 60), (41, 104)), ((83, 60), (88, 104))):
        risco(r, [a, b], CAPA[0], [capa])
    risco(r, [(39, 50), (31.6, 100)], CAPA[3], [capa])
    for (x, y) in cpix:
        lim = 101 + 2.0 * math.sin(x * 0.7) + 1.2 * math.sin(x * 1.9 + 1)
        if y > lim + 2 or (y > lim and bayer(x, y) < (y - lim) / 2):
            r.recolorir([(x, y)], SANGUE[0] if r.cor[(x, y)] in (CAPA[2], CAPA[3]) else CAPA[0], so_de=[capa])

    # ---- a crina de javali, que toma o lugar do cabelo do lado de lá e desce pela nuca, penteada para trás
    juba = pol(r, crina, [(66, 11.6), (72.6, 9.6), (78, 13), (80, 20.6), (79, 28.4), (75, 34), (69.6, 35), (67.6, 28)], COURO[1])
    volume(r, crina, juba, [COURO[0], COURO[0], COURO[1], COURO[2]], raio=3.0)
    for (bx, by, tx, ty, w, cv) in ((69, 11.6, 76.6, 4.4, 1.8, -1.0), (72.6, 13, 82, 8.6, 2.0, -1.0), (75, 16.6, 85.6, 15, 2.2, -0.8),
                                    (76.6, 21.6, 87.6, 22.6, 2.2, -0.4), (76.4, 26, 86.6, 30, 2.0, 0.2), (74.6, 30, 83, 36.6, 2.0, 0.4),
                                    (71.4, 32.6, 77.4, 40.4, 1.8, 0.6), (74, 19, 80, 17.4, 1.4, 0.0), (73.6, 25, 80.4, 26.6, 1.4, 0.0)):
        espinho(r, crina, (bx, by), (tx, ty), w, [COURO[0], COURO[0], COURO[1], COURO[3], COURO[3]], curva_=cv)

    # ---- o cutelo do Rhazor, erguido pelo braço de lá e jogado para trás: o cabo sai do dorso, e o fio,
    # sujo de sangue, fica para fora
    def gira(pts, ang=-0.5, cx=108, cy=33):
        c, s = math.cos(ang), math.sin(ang)
        return [(cx + (x - cx) * c - (y - cy) * s, cy + (x - cx) * s + (y - cy) * c) for x, y in pts]
    lp = pol(r, cutelos, gira([(110.4, 4.6), (124.6, 6.4), (124.4, 24), (109.4, 25.6)]), ACO[3])
    tinge(r, gira([(110.4, 4.6), (112.4, 4.8), (111.6, 25.4), (109.4, 25.6)]), ACO[2], [cutelos])
    risco(r, gira([(110.6, 5.4), (109.8, 24.8)]), ACO[4], [cutelos])
    tinge(r, gira([(121.6, 6.1), (124.6, 6.4), (124.4, 24), (121.4, 24.3)]), ACO[4], [cutelos])
    risco(r, gira([(124, 7), (123.8, 23.4)]), ACO[5], [cutelos])
    tinge(r, gira([(113, 16), (121.4, 15), (121.4, 24.3), (112.2, 25.3)]), ACO[2], [cutelos])
    for (sx, sy, sa) in ((116, 10, 1.8), (114, 19, 0.2), (119, 14, 2.8)):
        (gx, gy), = gira([(sx, sy)])
        r.recolorir(rachaduras([(gx, gy, sa - 0.3)], lp, random.Random(int(sx * 2 + sy)), passos=(3, 6), jitter=0.9), FERRUGEM[0], so_de=[cutelos])
    (fx_, fy_), = gira([(115.6, 8.6)])
    for q in elipse(fx_, fy_, 1.6, 1.6):
        r.cor.pop(q, None)
        r.dono.pop(q, None)
    r.recolorir(linha_grossa(gira([(123.6, 10), (123.4, 20)]), 1.0), SANGUE[1], so_de=[cutelos])
    for (x0, y, x1) in ((122.6, 12, 117), (122.6, 16.4, 119), (122.6, 19.6, 116.4)):
        pts_ = gira([(x0, y), (x1, y + 0.6)])
        r.recolorir(linha_grossa(pts_, 0.6), SANGUE[1], so_de=[cutelos])
        r.recolorir([(int(pts_[1][0]), int(pts_[1][1]))], SANGUE[2], so_de=[cutelos])
    r.pintar(cutelos, linha_grossa(gira([(108.4, 40), (110.4, 25)]), 2.2), COURO[2])
    r.pintar(cutelos, linha_grossa(gira([(108.6, 26.6), (112.4, 26.2)]), 1.6), ACO[1])
    (gx, gy), = gira([(124.2, 22)])
    for (dx_, y0, y1) in ((0, 0, 6), (-2, 1, 4)):
        r.pintar(gotas, linha_grossa([(gx + dx_, gy + y0), (gx + dx_, gy + y1)], 0.6), SANGUE[1])

    # ---- as pernas: a de cá ainda é do cavaleiro; na de lá, a greva rachou, a carne inchou, e o casco
    # fendido estourou o escarpe
    placa(pernas, [(50.4, 70), (61, 70), (60.6, 92), (51.4, 92)], raio=3.0)
    placa(pernas, [(67, 70), (77.6, 70), (76.6, 92), (67.4, 92)], raio=3.0)
    placa(pernas, [(51.6, 96), (59.6, 96), (59.8, 101), (58.8, 112), (52.6, 112), (51.2, 101)], raio=2.4)
    risco(r, [(54, 97), (53.8, 111)], ACO[4], [pernas])
    placa(pernas, [(51.6, 111), (59, 111), (59.8, 115), (59.4, 120.8), (46, 120.8), (46.6, 117), (49.6, 115)], raio=1.8)
    for (y, x0) in ((114, 49), (117, 46.6)):
        risco(r, [(x0, y), (59.2, y)], ACO[1], [pernas])
        risco(r, [(x0 + 0.6, y - 1), (59.2, y - 1)], ACO[4], [pernas])
    cn = pol(r, canela, [(67.6, 96), (79, 96), (81, 102), (79.6, 110.6), (68.4, 110.6), (67, 102)], CARNE[3])
    volume(r, canela, cn, CARNE[1:5], raio=3.0)
    risco(r, curva([(76, 98), (78.4, 103), (76.6, 109)], 4), CARNE[1], [canela])
    costura([(77, 97), (79.4, 102)], [canela])
    placa(pernas, [(67.8, 96.6), (73.4, 96.6), (72.4, 100.6), (73.6, 104.4), (72.2, 108), (73, 111), (68.8, 111), (67.6, 104)], raio=2.0)
    brasa({q for q in cn if any(r.dono.get((q[0] + dx, q[1])) == pernas.id for dx in (1, -1))}, canela)
    placa(pernas, [(68.4, 110.4), (76.4, 110.4), (79.6, 113.4), (82.4, 117), (82, 120.8), (68, 120.8), (67.6, 115)], raio=1.8)
    for dedo in ([(69.4, 113.6), (73.8, 113.6), (73.6, 117.4), (72.8, 121.6), (68.2, 121.6), (68.4, 117.4)],
                 [(75.6, 113.6), (80.4, 114.2), (82.8, 118), (82.8, 121.6), (76.6, 121.6), (75.8, 117.4)]):
        dp = pol(r, casco, dedo, COURO[1])
        volume(r, casco, dp, COURO, raio=1.4)
        r.recolorir({q for q in dp if (q[0], q[1] - 1) not in dp or (q[0] - 1, q[1]) not in dp}, COURO[3], so_de=[casco])
    for q in [(74, y) for y in range(116, 122)] + [(75, y) for y in range(117, 122)]:
        r.cor.pop(q, None)
        r.dono.pop(q, None)
    for (cx_, cy_, lado) in ((55.6, 93.6, -1), (72.4, 93.6, 1)):
        jp = elipse(cx_, cy_, 3.8, 3.0)
        r.pintar(joelhos, jp, ACO[3])
        volume(r, joelhos, jp, ACO[1:6], raio=1.6)
        asa = poligono(mecha((cx_ + lado * 2.4, cy_ - 0.2), (cx_ + lado * 6.4, cy_ - 1.6), 1.6, 0.0, bojo=0.6))
        r.pintar(joelhos, asa, ACO[2])
        volume(r, joelhos, asa, ACO[1:6], raio=1.0)
        r.recolorir([(int(cx_), int(cy_))], LATAO[2], so_de=[joelhos])
    brasa(rachaduras([(72.4, 93.6, 0.8), (72, 95, 2.4)], elipse(72.4, 93.6, 3.8, 3.0), random.Random(3), passos=(2, 4)), joelhos)

    # ---- o peitoral de aço: o brasão queimou até ficar preto, e a brasa racha o aço de dentro para fora;
    # do lado de lá, a carne estourou a placa
    tronco = poligono(sim([(64, 33.4), (57, 33.6), (51, 35.8), (48.6, 42), (49.2, 50), (51.4, 57), (55.6, 61.8), (64, 63)]))
    buraco = elipse(73.4, 53.6, 3.4, 4.6)
    for (b_, p_) in (((73.4, 49.6), (75.6, 45.4)), ((76.4, 52), (79.6, 50)), ((71, 57), (68.4, 59.8)), ((70.4, 51), (67.4, 49.4))):
        buraco |= poligono(mecha(b_, p_, 1.2, 0.0, bojo=0.4))
    buraco &= tronco
    pp = placa(peito, tronco - buraco, raio=6.0)
    risco(r, [(64, 35), (64, 60)], ACO[4], [peito])
    risco(r, [(65, 35), (65, 60)], ACO[2], [peito])
    for arco_ in ([(51, 40), (56, 37), (61, 36.4)], [(52.4, 54.6), (56.4, 58.4), (61, 59.6)]):
        for a_ in (arco_, esp(arco_)):
            risco(r, curva(a_, 4), ACO[2], [peito])
    beira = {q for q in pp if any((q[0] + dx, q[1] + dy) in buraco for dx, dy in V4)}
    r.recolorir({q for q in beira if q[0] < 73.4 or q[1] < 53}, ACO[5], so_de=[peito])
    queimado = elipse(60.4, 45, 4.4, 4.8)
    for (b_, p_) in (((58.4, 41.4), (57.4, 37.6)), ((62, 41.4), (63.4, 38)), ((63.4, 44), (66, 41.6))):
        queimado |= poligono(mecha(b_, p_, 1.4, 0.3, bojo=0.5))
    for q in queimado & pp:
        d = math.hypot((q[0] + 0.5 - 60.4) / 4.4, (q[1] + 0.5 - 45) / 4.8)
        c = QUEIMADO[0] if d < 0.7 else (QUEIMADO[1] if d < 1.0 or bayer(*q) < 0.55 else QUEIMADO[2])
        r.recolorir([q], c, so_de=[peito])
    trincas = rachaduras([(60.4, 45, a) for a in (-0.2, 0.8, 2.3, 3.7, 5.2)], pp, random.Random(31), passos=(5, 9))
    trincas |= rachaduras([(73.4, 53.6, a) for a in (2.4, 3.6)], pp, random.Random(32), passos=(3, 6))
    r.recolorir(trincas, BRASA[2], so_de=[peito])
    brasa({q for q in trincas if math.hypot(q[0] + 0.5 - 60.4, q[1] + 0.5 - 45) < 6.4 or math.hypot(q[0] + 0.5 - 73.4, q[1] + 0.5 - 53.6) < 6}, peito)
    brasa({(60, 44), (61, 44), (60, 45), (61, 45), (59, 45), (60, 46)}, peito, miolo=True)
    r.pintar(estouro, buraco, CARNE[3])
    volume(r, estouro, buraco, CARNE[1:5], raio=2.6)
    brasa(rachaduras([(73.4, 53.6, 1.0), (73.4, 53.6, 4.2)], buraco, random.Random(7), passos=(2, 4)), estouro)
    brasa({(73, 53), (73, 54)}, estouro, miolo=True)
    for (x, y0, y1) in ((70, 58, 62), (76.6, 57, 61), (68, 50, 53)):
        r.recolorir(linha_grossa([(x, y0), (x, y1)], 0.7) & pp, SANGUE[1], so_de=[peito])

    # ---- a sobreveste creme da Aurora, rasgada; do lado de lá, o avental do Carniceiro costurado por cima
    sp = pol(r, sobreveste, [(49.4, 64), (78.6, 64), (79.6, 76), (80.6, 88), (77, 85), (74.6, 91), (70.6, 86), (67.4, 92), (64, 86.4),
                             (60.4, 91.6), (57, 85.6), (53.6, 91), (50, 85), (47.4, 89), (48.4, 76)], TAB[2])
    volume(r, sobreveste, sp, TAB, raio=5.0)
    for pts in ([(53, 67), (52.2, 76), (53.4, 88)], [(57.6, 67), (58.6, 77), (57.4, 85)], [(61.6, 68), (61, 78), (61.8, 89)]):
        risco(r, curva(pts, 4), TAB[1], [sobreveste])
        risco(r, curva([(x - 1, y) for x, y in pts], 4), TAB[3], [sobreveste])
    for (x, y) in sp:
        lim = 82 + 2.4 * math.sin(x * 0.9) + 1.4 * math.sin(x * 2.3)
        if y > lim + 2 or (y > lim and bayer(x, y) < (y - lim) / 2):
            r.recolorir([(x, y)], SANGUE[1] if r.cor[(x, y)] in (TAB[2], TAB[3]) else SANGUE[0], so_de=[sobreveste])
    av = pol(r, avental, [(64.6, 64), (78.6, 64), (80.2, 78), (82.2, 96), (77.4, 92), (73, 99), (69.4, 92.6), (64.8, 97)], COURO[2])
    volume(r, avental, av, COURO, raio=5.0)
    costura([(64.8, 65), (64.4, 80), (64.8, 100)], [avental, sobreveste], linha=COURO[0], ponto=OSSO[1])
    rm = random.Random(4)
    for (x0, y0, x1, y1) in ((78, 66, 68, 78), (77, 80, 69, 88)):
        for k in range(8):
            t = k / 7
            x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
            gota = elipse(x + rm.uniform(-1, 1), y + rm.uniform(-1, 1), 1.4 * (1 - t) + 0.6, 1.1 * (1 - t) + 0.5) & av
            r.recolorir(gota, SANGUE[2] if t < 0.5 else SANGUE[1], so_de=[avental])
    for (x, y0, y1) in ((70, 76, 92), (76, 84, 98), (67, 70, 80)):
        r.recolorir(linha_grossa([(x, y0), (x, y1)], 0.8) & av, SANGUE[1], so_de=[avental])
        r.recolorir([(x, y0)], SANGUE[3], so_de=[avental])
    mao_s = elipse(72.6, 89, 2.4, 2.8)
    for k, dx in enumerate((-1.8, -0.6, 0.6, 1.8)):
        mao_s |= linha_grossa([(72.6 + dx, 86.6), (72.6 + dx * 1.2, 82.4 - (1 if k in (1, 2) else 0))], 1.1)
    mao_s |= linha_grossa([(74.8, 89), (77, 87)], 1.1)
    r.recolorir(mao_s & av, SANGUE[1], so_de=[avental])

    # ---- o cinto, com a fivela de latão gasto, e o berrante rachado da Aurora pendurado nele
    pol(r, cinto, [(48.4, 60.6), (79.6, 60.6), (80.2, 65.6), (47.8, 65.6)], COURO[2])
    risco(r, [(49, 61.2), (79, 61.2)], COURO[3], [cinto])
    pol(r, cinto, [(60.6, 60), (67.4, 60), (67.4, 66.2), (60.6, 66.2)], LATAO[1])
    r.recolorir(poligono([(62.4, 61.8), (65.6, 61.8), (65.6, 64.4), (62.4, 64.4)]), COURO[0], so_de=[cinto])
    r.recolorir([(61, 60), (62, 60), (63, 60), (61, 61)], LATAO[2], so_de=[cinto])
    for (a, b) in (((74.6, 65.4), (77.6, 70.6)), ((80, 65.4), (84.6, 73.6))):
        r.pintar(cinto, linha_grossa([a, b], 1.0), COURO[1])
    caminho_b = curva([(74.4, 68.6), (79, 73.4), (85, 74.8), (90.6, 71.2)], 6)
    bp = tubo_pintado(r, berrante, caminho_b, lambda t: 0.9 + t * 2.6, OSSO)
    for (q, (t, s_, nx, ny)) in bp.items():
        if r.dono.get(q) == berrante.id and (any(abs(t - c) < 0.045 for c in (0.3, 0.62)) or t > 0.92):
            r.recolorir([q], LATAO[2] if s_ < -0.2 else LATAO[1], so_de=[berrante])
    (ax, ay), (bx, by) = caminho_b[-2], caminho_b[-1]
    dx, dy = bx - ax, by - ay
    comp = math.hypot(dx, dy) or 1
    ux, uy = dx / comp, dy / comp
    boca = {(x, y) for x in range(84, 96) for y in range(64, 78)
            if (((x + 0.5 - bx) * ux + (y + 0.5 - by) * uy) / 1.0) ** 2 + (((x + 0.5 - bx) * -uy + (y + 0.5 - by) * ux) / 2.6) ** 2 <= 1}
    r.pintar(berrante, boca, LATAO[1])
    r.recolorir({q for q in boca if ((q[0] + 0.5 - bx) * -uy + (q[1] + 0.5 - by) * ux) ** 2 < 2.6}, COURO[0], so_de=[berrante])
    r.recolorir(linha_grossa([(83, 72.6), (84.4, 74.4), (83.6, 75.6), (85, 77)], 0.6), OSSO[0], so_de=[berrante])

    # ---- a espada longa, fincada no chão: a mão de cá ainda se segura nela
    lamina = poligono([(33.4, 74.4), (37, 74.4), (35.8, 110), (34.3, 121), (32.9, 110)])
    r.pintar(espada, lamina, ACO[3])
    for (x, y) in lamina:
        ex = 35.2 - (y - 74) * 0.03
        c = ACO[4] if x + 0.5 < ex - 0.5 else (ACO[1] if x + 0.5 < ex + 0.5 and y < 104 else ACO[2])
        r.recolorir([(x, y)], c, so_de=[espada])
    for (x, y0, y1) in ((35, 80, 89), (34, 96, 104)):
        r.recolorir(linha_grossa([(x, y0), (x - 0.2, y1)], 0.7), SANGUE[1], so_de=[espada])
    r.pintar(espada, linha_grossa([(28.4, 73.6), (42, 72.8)], 1.8), LATAO[1])
    risco(r, [(28.6, 72.8), (41.8, 72)], LATAO[2], [espada])
    r.pintar(espada, [(27, 72), (27, 71), (43, 71), (43, 70)], LATAO[1])
    r.pintar(espada, linha_grossa([(35.4, 60), (35.2, 72)], 1.8), COURO[2])
    for y in (62, 64, 66, 68, 70):
        r.recolorir([(34, y), (35, y), (36, y)], COURO[1], so_de=[espada])
    pomo = elipse(35.5, 59, 2.0, 1.8)
    r.pintar(espada, pomo, LATAO[1])
    r.recolorir({q for q in pomo if q[0] < 35 and q[1] < 59}, LATAO[2], so_de=[espada])
    for (x, y) in ((31, 121), (30, 122), (37, 121), (38, 122), (29, 121)):
        r.f(x, y, 0x8A8076)

    # ---- o braço de cá, ainda de cavaleiro: a braçadeira, a cotoveleira e a manopla na empunhadura
    sup = tubo_pintado(r, braco_c, curva([(47.4, 42), (44.4, 48.6), (41.2, 54.6)], 5), lambda t: 4.4 - t * 0.4, ACO[1:6])
    inf = tubo_pintado(r, braco_c, curva([(41.2, 54.6), (38.6, 59.6), (36.6, 64.4)], 5), lambda t: 4.0 - t * 0.5, ACO[1:6])
    for px_, n_ in ((sup, 3), (inf, 2)):
        r.recolorir({q for q, v in px_.items() if (v[0] * n_) % 1 < 0.12 and v[0] > 0.1}, ACO[1], so_de=[braco_c])
    cot = elipse(41, 55, 3.6, 3.2)
    r.pintar(braco_c, cot, ACO[3])
    volume(r, braco_c, cot, ACO[1:6], raio=1.8)
    asa = poligono(mecha((38.4, 55.6), (33.4, 52.4), 2.0, 0.0, bojo=0.6))
    r.pintar(braco_c, asa, ACO[2])
    volume(r, braco_c, asa, ACO[1:6], raio=1.2)
    r.recolorir([(41, 55)], LATAO[2], so_de=[braco_c])
    manopla = elipse(35.4, 67.4, 3.4, 3.8)
    r.pintar(braco_c, manopla, ACO[3])
    volume(r, braco_c, manopla, ACO[1:6], raio=2.0)
    for y in (66, 68, 70):
        risco(r, [(32.6, y), (37.4, y + 0.4)], ACO[1], [braco_c])
    risco(r, [(32.8, 64.2), (37.2, 64.4)], LATAO[1], [braco_c])

    # ---- o braço de lá já é do Carniceiro: inchado e cinza de cadáver, estourou a braçadeira, está preso
    # em correntes e ergue o cutelo
    sup_d = tubo_pintado(r, braco_d, curva([(80, 41), (90.6, 46.4), (100.6, 53.4)], 6),
                         lambda t: 6.0 + 1.6 * math.sin(math.pi * min(1.0, t * 1.15)), CARNE[1:5])
    ante_d = tubo_pintado(r, braco_d, curva([(100.6, 53.4), (105.4, 45.6), (107.6, 37)], 6), lambda t: 7.6 - t * 1.8, CARNE[1:5])
    costura([(84, 40), (90, 44), (95, 49)], [braco_d])
    risco(r, curva([(83, 46.4), (91, 50.4), (97, 56)], 4), CARNE[1], [braco_d])
    r.recolorir(rachaduras([(88, 48, 0.4), (96, 52, 0.6)], de(braco_d, sup_d), random.Random(12), passos=(4, 7)), SANGUE[0], so_de=[braco_d])
    aberto = set()
    for (q, (t, s_, nx, ny)) in ante_d.items():
        if r.dono.get(q) != braco_d.id or not (0.16 < t < 0.84):
            continue
        dz = abs(s_ - 0.1 - 0.32 * math.sin(t * 15))
        if dz >= 0.26:
            borda_l = t < 0.2 or t > 0.8
            r.pintar(restos, [q], LATAO[1] if borda_l else (ACO[4] if s_ < -0.5 else (ACO[3] if s_ < 0.15 else ACO[2])))
        else:
            aberto.add(q)
    brasa({q for q in aberto if abs(ante_d[q][1] - 0.1 - 0.32 * math.sin(ante_d[q][0] * 15)) < 0.1}, braco_d)
    brasa({q for q in aberto if abs(ante_d[q][1] - 0.1 - 0.32 * math.sin(ante_d[q][0] * 15)) < 0.04}, braco_d, miolo=True)
    corrente(r, elos, (100, 41), (114, 35.6), [ACO[3], ACO[2]], elo=2.4)
    corrente(r, elos, (93.4, 57), (108, 51), [ACO[3], ACO[2]], elo=2.4)
    corrente(r, elos, (98, 58), (95.4, 75), [ACO[3], ACO[2]], elo=2.4)
    m2 = elipse(108, 33.4, 5.4, 4.8)
    r.pintar(maos, m2, CARNE[3])
    volume(r, maos, m2, CARNE[1:5], raio=2.4)
    for y in (31.6, 34.6):
        risco(r, [(104, y), (112, y + 0.6)], CARNE[1], [maos])

    # ---- as ombreiras: a de cá inteira, com o friso de latão gasto; a de lá rachou, furada pelo gancho de carne
    om = [(54.4, 33.2), (48.6, 30.8), (42, 32.2), (37.4, 37.4), (36.6, 45.4), (39.6, 49.6), (45.4, 48.4), (51, 43.2)]
    quebra = poligono([(83, 41), (88, 37.6), (92.6, 41), (92, 50), (84, 49), (86.4, 45)])
    op_l = placa(ombros, om, raio=4.0)
    op_r = placa(ombros, poligono(esp(om)) - quebra, raio=4.0)
    for dy in (4.6, 8.8):
        lam_ = [(51.6, 33.6 + dy), (46.4, 31.4 + dy), (40.6, 33 + dy), (37.6, 37 + dy)]
        for a_ in (lam_, esp(lam_)):
            risco(r, curva(a_, 4), ACO[1], [ombros])
            risco(r, curva([(x, y_ - 1) for x, y_ in a_], 4), ACO[4], [ombros])
    r.recolorir({q for q in op_l if (q[0], q[1] + 1) not in op_l}, LATAO[1], so_de=[ombros])
    r.recolorir({q for q in op_r if (q[0], q[1] + 1) not in op_r and q[0] < 82}, LATAO[0], so_de=[ombros])
    tr_o = rachaduras([(80, 36, 0.4), (78, 44, 0.8)], op_r, random.Random(15), passos=(4, 7))
    r.recolorir(tr_o, BRASA[2], so_de=[ombros])
    brasa({q for q in tr_o if math.hypot(q[0] + 0.5 - 80, q[1] + 0.5 - 40) < 4}, ombros)
    gancho = linha_grossa(curva([(79, 38.4), (79.6, 31.6), (83.6, 28.6), (87.4, 31.4), (86.4, 36.4), (84, 37.6)], 5), 1.6)
    r.pintar(ganchos, gancho, FERRUGEM[0])
    r.recolorir({q for q in gancho if (q[0] - 1, q[1] - 1) not in gancho or (q[0], q[1] - 1) not in gancho}, FERRUGEM[1], so_de=[ganchos])
    r.recolorir([(84, 37), (83, 37)], ACO[4], so_de=[ganchos])
    r.pintar(gotas, [(84, 39), (84, 40), (85, 42), (79, 40), (79, 41)], SANGUE[1])

    # ---- o pescoço e o gorjal
    pol(r, pescoco, [(61, 27), (67, 27), (67.4, 32.6), (60.6, 32.6)], PELE[1])
    r.recolorir({(x_, y_) for x_ in range(64, 68) for y_ in range(27, 33)}, CARNE[3], so_de=[pescoco])
    placa(gorjal, sim([(64, 30.4), (60, 30.6), (56.6, 32.4), (55.4, 35.6), (58.4, 37.2), (64, 37.6)]), raio=2.4)
    risco(r, [(57.4, 31.6), (70.6, 31.6)], LATAO[1], [gorjal])

    # ---- a cabeça: metade ainda é o Leonel, de olho azul de gelo e cabelo dourado penteado para trás; na
    # outra metade, a máscara de crânio de javali cresce por cima, com a presa e o olho em brasa
    fp = elipse(64, 22.4, 5.8, 7.4)
    r.pintar(rosto, fp, PELE[2])
    volume(r, rosto, fp, PELE, raio=3.0)
    r.recolorir([(59, 22)], OSSO[3], so_de=[rosto])
    r.recolorir([(60, 22)], GELO[1], so_de=[rosto])
    r.recolorir([(61, 22)], GELO[0], so_de=[rosto])
    r.recolorir([(59, 21), (60, 21), (61, 21)], COURO[1], so_de=[rosto])
    r.recolorir([(59, 23), (60, 23), (61, 23)], PELE[1], so_de=[rosto])
    r.recolorir([(58, 20), (59, 19), (60, 19), (61, 18)], LOURO[1], so_de=[rosto])
    r.recolorir([(62, 25), (63, 22), (63, 23), (63, 24)], PELE[1], so_de=[rosto])
    r.recolorir([(60, 27), (61, 27), (62, 27), (63, 27)], COURO[1], so_de=[rosto])
    r.recolorir([(61, 28), (62, 28)], SANGUE[0], so_de=[rosto])
    cab = {q for q in elipse(64, 17.4, 7.0, 6.8) if q[1] < 17} | poligono([(57.6, 13.4), (55.6, 18), (55.6, 24.4), (56.8, 29), (58.8, 29.4), (58.8, 20), (60, 17)])
    r.pintar(cabelo, cab, LOURO[2])
    volume(r, cabelo, cab, LOURO, raio=3.0)
    for pts in ([(61, 16.6), (58.6, 13), (57.6, 11.6)], [(64, 16.6), (62.4, 12.6), (61.6, 10.8)], [(58.6, 18), (56.6, 21), (56.8, 26)]):
        risco(r, curva(pts, 4), LOURO[1], [cabelo])
    risco(r, curva([(60, 12.4), (57.6, 14.6), (56.6, 18)], 4), LOURO[3], [cabelo])
    r.pintar(cabelo, poligono(mecha((61.4, 15.6), (59.4, 21.6), 1.0, 0.6)), LOURO[2])
    for q in cab:
        if q[0] > 67 or (q[0] > 65 and bayer(*q) < (q[0] - 65) / 2.0):
            r.recolorir([q], COURO[2] if r.cor.get(q) in (LOURO[2], LOURO[3]) else COURO[1], so_de=[cabelo])
    borda_m = [(64.6, 13.6), (65.6, 17), (64.2, 19.4), (65.2, 22), (63.8, 24.6), (65, 27.2), (63.6, 30.6)]
    mp = pol(r, mascara, borda_m + [(66.6, 32.6), (70.8, 30.4), (71.4, 24.6), (71, 18.4), (69, 14.6)], OSSO[2])
    volume(r, mascara, mp, OSSO, raio=2.4)
    focinho = poligono([(65.6, 26), (70, 25.4), (73.4, 27.4), (73.6, 31.6), (69, 33.6), (65, 32.2)])
    r.pintar(mascara, focinho, OSSO[2])
    volume(r, mascara, focinho, OSSO, raio=1.6)
    r.recolorir(elipse(71.4, 29.8, 1.9, 1.9), OSSO[3], so_de=[mascara])
    r.recolorir([(71, 30), (72, 30), (71, 31)], COURO[0], so_de=[mascara])
    for k in range(3):
        r.recolorir([(66 + k * 2, 32), (66 + k * 2, 33)], COURO[0], so_de=[mascara])
    espinho(r, presa, (70.4, 31.6), (82.6, 20), 2.2, [OSSO[0], OSSO[1], OSSO[2], OSSO[3], OSSO[3]], curva_=-2.4)
    r.recolorir(poligono([(65.2, 20.6), (70.6, 18.4), (70.2, 22.4), (66.2, 23.8)]), COURO[0], so_de=[mascara])
    risco(r, [(65.2, 19.6), (70.6, 17.4)], OSSO[3], [mascara])
    r.recolorir(rachaduras([(68, 15, 1.4), (70, 25, 1.8)], mp, random.Random(9), passos=(3, 6)), OSSO[0], so_de=[mascara])
    olho_d = {(67, 22), (68, 22)}
    r.recolorir([(67, 22)], BRASA[4], so_de=[mascara])
    r.recolorir([(68, 22)], BRASA[3], so_de=[mascara])
    nucleos.update(olho_d)
    brasa({q for q in fp if r.dono.get(q) == rosto.id and any(r.dono.get((q[0] + dx, q[1] + dy)) == mascara.id for dx, dy in V4)}, rosto)
    r.recolorir(rachaduras([(62, 17, 3.4), (62, 26, 2.8)], de(rosto, fp), random.Random(21), passos=(2, 4)), CARNE[4], so_de=[rosto])

    borda_escura(r, [p_ for p_ in r.pecas if p_ not in (gotas, elos, ganchos)], escurece)
    escuro = {COURO[0], COURO[1], CARNE[0], CARNE[1], CARNE[2], ACO[0], ACO[1]}
    halo(r, nucleos, [lambda x, y, c: SANGUE[0] if c in escuro else c], no_fundo=False)
    particulas(r, rnd, 22, (4, 4, 124, 118), [SANGUE[1], SANGUE[2], BRASA[2], BRASA[3]])
    r.olhos = {(60, 22), (61, 22)} | olho_d
    return r


# ---------------------------------------------------------------- registro

FIGURAS = {
    'DIABOLUS': (diabolus, 'Diabolus, o Rei Demônio'),
    'KARZOG': (karzog, 'Karzog, da Ira'),
    'VORAG': (vorag, 'Vorag, da Gula'),
    'MAMRAK': (mamrak, 'Mamrak, da Ganância'),
    'LUCENDRA': (lucendra, 'Lucendra, da Soberba'),
    'RHAZOR': (rhazor, 'Rhazor, o Carniceiro'),
    'SKARNA': (skarna, 'Skarna, a Lâmina Rubra'),
    'BULGOR': (bulgor, 'Bulgor, o Inchado'),
    'VESSA': (vessa, 'Vessa, a Sanguessuga'),
    'KOBRIX': (kobrix, 'Kobrix, o Cobrador'),
    'MIDRA': (midra, 'Midra, a Moedeira'),
    'SERAPHEL': (seraphel, 'Seraphel, o Espelho'),
    'VARION': (varion, 'Varion, o Cavaleiro sem Rosto'),
    'LEONEL': (leonel, 'Leonel, o Novo Carniceiro'),
}


def imagem(nome):
    return compor(FIGURAS[nome][0]())


def olhos(nome):
    """Os pixels dos olhos do chefe (ou do que faz as vezes deles: o olho de luz do Varion, o olho de outro
    no espelho do Seraphel), como [(x, y)] na grade de 128×128. Na apresentação, são a única coisa acesa
    na silhueta, antes do clarão."""
    r = FIGURAS[nome][0]()
    return sorted(q for q in getattr(r, 'olhos', ()) if q in r.dono)


def figura_sem_fundo(nome):
    """Só a figura, sem a ficha atrás dela (o fundo claro, o disco, a sombra e as partículas), como
    {(x, y): 0xRRGGBB} na grade de 128×128. É o que o jogo usa na apresentação do chefe, por cima do
    fundo que ele mesmo desenha."""
    r = FIGURAS[nome][0]()
    img = compor(r)
    return {(x, y): img[y][x] for (x, y) in r.dono}


def imagem_pil(nome):
    from PIL import Image
    img = imagem(nome)
    im = Image.new('RGB', (S, S))
    im.putdata([rgb(c) for linha in img for c in linha])
    return im


# quem serve a quem: cada Arquidemônio, o seu pecado e os seus dois Altos Demônios
HIERARQUIA = [
    ('KARZOG', 'Ira', ['RHAZOR', 'SKARNA']),
    ('VORAG', 'Gula', ['BULGOR', 'VESSA']),
    ('MAMRAK', 'Ganância', ['KOBRIX', 'MIDRA']),
    ('LUCENDRA', 'Soberba', ['SERAPHEL', 'VARION']),
]


def folha_demonios(caminho, z_rei=4, z_arq=4, z_alto=2):
    """A ficha da hierarquia: o Rei Demônio em cima, os quatro Arquidemônios no meio e, embaixo de
    cada um, os seus dois Altos Demônios."""
    from PIL import Image, ImageDraw, ImageFont
    pasta_f = '/usr/share/fonts/truetype/dejavu/'
    grande = ImageFont.truetype(pasta_f + 'DejaVuSans-Bold.ttf', 26)
    media = ImageFont.truetype(pasta_f + 'DejaVuSans-Bold.ttf', 19)
    pequena = ImageFont.truetype(pasta_f + 'DejaVuSans.ttf', 17)
    gap = 24
    alto_w = S * z_alto
    col = max(S * z_arq, 2 * alto_w + 16)
    larg = 4 * col + 5 * gap
    y_rei = gap
    y_arq = y_rei + S * z_rei + 52
    y_alto = y_arq + 30 + S * z_arq + 46
    alt = y_alto + alto_w + 44 + gap
    folha = Image.new('RGB', (larg, alt), (30, 28, 36))
    d = ImageDraw.Draw(folha)
    texto = (240, 232, 222)
    apagado = (160, 152, 172)

    def cola(nome, x, y, z):
        folha.paste(imagem_pil(nome).resize((S * z, S * z), Image.NEAREST), (int(x), int(y)))

    xr = (larg - S * z_rei) // 2
    cola('DIABOLUS', xr, y_rei, z_rei)
    d.text((xr + S * z_rei + 20, y_rei + S * z_rei - 70), FIGURAS['DIABOLUS'][1], font=grande, fill=texto)
    d.text((xr + S * z_rei + 20, y_rei + S * z_rei - 36), 'foi Julius, o herói de 45 anos atrás', font=pequena, fill=apagado)
    for i, (arq, pecado, altos) in enumerate(HIERARQUIA):
        x0 = gap + i * (col + gap)
        d.text((x0, y_arq), pecado.upper(), font=media, fill=apagado)
        cola(arq, x0 + (col - S * z_arq) // 2, y_arq + 30, z_arq)
        d.text((x0, y_arq + 30 + S * z_arq + 8), FIGURAS[arq][1], font=grande, fill=texto)
        for j, alto in enumerate(altos):
            xa = x0 + j * (col - alto_w)
            cola(alto, xa, y_alto, z_alto)
            nome, titulo = FIGURAS[alto][1].split(', ', 1)
            d.text((xa, y_alto + alto_w + 6), nome, font=media, fill=texto)
            d.text((xa, y_alto + alto_w + 28), titulo, font=pequena, fill=apagado)
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    folha.save(caminho)
    return caminho


def exportar(pasta, zoom=5):
    """Cada figura em PNG, ampliada, para mostrar."""
    from PIL import Image
    os.makedirs(pasta, exist_ok=True)
    for nome in FIGURAS:
        imagem_pil(nome).resize((S * zoom, S * zoom), Image.NEAREST).save(os.path.join(pasta, nome.lower() + '.png'))


def previa(nomes=None, zoom=4, arq='figuras.png'):
    from PIL import Image
    nomes = nomes or list(FIGURAS)
    folha = Image.new('RGB', (len(nomes) * (S * zoom + 16 + S + 16) + 16, S * zoom + 32), (36, 36, 44))
    for i, n in enumerate(nomes):
        img = imagem(n)
        print(n, contar_cores(img), 'cores')
        im = Image.new('RGB', (S, S))
        im.putdata([rgb(c) for linha in img for c in linha])
        x0 = 16 + i * (S * zoom + 16 + S + 16)
        folha.paste(im.resize((S * zoom, S * zoom), Image.NEAREST), (x0, 16))
        folha.paste(im, (x0 + S * zoom + 16, 16))
    caminho = caminho_previa(arq)
    folha.save(caminho)
    return caminho


if __name__ == '__main__':
    if sys.argv[1:2] == ['--folha']:
        raiz = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'build', 'figuras')
        exportar(raiz)
        print(os.path.abspath(folha_demonios(os.path.join(raiz, 'demonios.png'))))
    else:
        print(previa(sys.argv[1:] or None))
