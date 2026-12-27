"""Os 4 Altos Dragões em cenas de corpo inteiro, 128x128, com o mesmo kit dos demônios (anime.py e
figuras.py): sem contorno preto; cada peça escurece a própria borda e marca a junta com as vizinhas;
sombreado em chapadas, com a luz do lado que a cena pede (Ignavar é aceso por baixo, pela lava); sombras
de uma peça na outra e um recorte de luz na borda. Dragão não é demônio: o elemento (o raio, a água, o
gelo, o fogo) pode brilhar à vontade.

Cada um tem a sua silhueta e o seu cenário: Voltheron, branco, com a coroa de lâminas de ouro e a asa
erguida, debruçado na borda do Pico da Tempestade, olha o herói pequeno lá embaixo; Nerissa, a serpente
do mar, sobe das ondas em S, com as cores e os leques de dedos do dragão-azul do mar, debaixo da lua;
Hjalmira está sentada de lado como uma estátua no Palácio de Gelo, de asas de cristal fechadas, entre
os espelhos e a aurora; e Ignavar, baixo e largo, de obsidiana rachada de lava e asas queimadas, ronda a
caverna do vulcão.

Rode na pasta rpg/:
  python3 ferramentas/arte/dragoes.py [NOMES]   gera a prévia em ferramentas/arte/previas
  python3 ferramentas/arte/dragoes.py --folha   gera cada dragão e a folha dos 4 em build/figuras
"""
import os, sys, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from anime import (Retrato, poligono, elipse, linha_grossa, bezier, tom, mistura, bayer, rgb, contar_cores,
                   tubo, halo, rachaduras, desenho)
from retratos import curva
from figuras import (S, LUZ, pol, tinge, risco, volume, tubo_pintado, espinho, borda_escura, escuros,
                     particulas, disco, compor)


# ---------------------------------------------------------------- ajudas dos dragões

def escala(pts, cx, cy, k):
    """Os pontos aumentados (ou diminuídos) k vezes a partir de (cx, cy)."""
    return [(cx + (x - cx) * k, cy + (y - cy) * k) for x, y in pts]


def pe_de_garras(r, peca, unhas, calcanhar, dedos, rampa, rampa_garra, raio=(2.4, 1.6)):
    """Um pé de dragão: a sola no calcanhar e os dedos (tubos) com uma garra na ponta de cada um."""
    sp = pol(r, peca, elipse(calcanhar[0], calcanhar[1], 3.6, 2.6), rampa[2])
    volume(r, peca, sp, rampa, raio=1.6)
    for d in dedos:
        tubo_pintado(r, peca, [calcanhar, d], raio, rampa)
    for d in dedos:
        dx, dy = d[0] - calcanhar[0], d[1] - calcanhar[1]
        c = math.hypot(dx, dy) or 1
        espinho(r, unhas, (d[0] - dx / c * 0.6, d[1] - dy / c * 0.6), (d[0] + dx / c * 3.6, d[1] + dy / c * 3.6 + 1.2), 1.2, rampa_garra)


def placas(r, peca, pix, rampa, passo=3, raio=3.0, fase=0):
    """As placas do ventre e da garganta: a forma sombreada e uma risca mais escura a cada [passo] linhas."""
    volume(r, peca, pix, rampa, raio=raio)
    escurece = escuros(rampa)
    r.recolorir({q for q in pix if (q[1] + fase) % passo == 0}, lambda x, y: escurece.get(r.cor[(x, y)], r.cor[(x, y)]), so_de=[peca])


def recorte(a, b, alvo, k=0.3, n=8):
    """A borda da pele da asa entre duas pontas: curva para dentro, puxada na direção do alvo."""
    mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
    c = (mx + (alvo[0] - mx) * k, my + (alvo[1] - my) * k)
    return bezier(a, c, b, n)


def asa(r, osso, pele, ombro, cotovelo, pulso, pontas, flanco, rampa_osso, paineis, k=0.3,
        raio_braco=(2.6, 1.6), raio_dedo=(1.3, 0.5)):
    """Uma asa de morcego: o braço do ombro ao pulso, os dedos do pulso às pontas e a pele entre eles, com a
    borda recortada entre as pontas. paineis dá a cor de cada pedaço da pele, do primeiro dedo ao flanco.
    Devolve os pixels da pele e os caminhos dos dedos."""
    cantos = list(pontas) + [flanco]
    toda = set()
    for i in range(len(cantos) - 1):
        a, b = cantos[i], cantos[i + 1]
        pts = [pulso, a] + recorte(a, b, pulso, k)[1:-1] + [b]
        if i == len(cantos) - 2:
            pts += [ombro, cotovelo]
        pix = poligono(pts)
        r.pintar(pele, pix, paineis[i % len(paineis)])
        toda |= pix
    tubo_pintado(r, osso, curva([ombro, cotovelo, pulso], 5), raio_braco, rampa_osso)
    for p in pontas:
        tubo_pintado(r, osso, [pulso, p], raio_dedo, rampa_osso)
    return toda, [(pulso, p) for p in pontas]


def zigue(a, b, n, amp, rnd):
    """Um raio em zigue-zague de a até b, com n quebras."""
    pts = [a]
    dx, dy = b[0] - a[0], b[1] - a[1]
    comp = math.hypot(dx, dy) or 1
    nx, ny = -dy / comp, dx / comp
    for i in range(1, n):
        t = i / n
        o = (amp if i % 2 else -amp) * rnd.uniform(0.6, 1.0)
        pts.append((a[0] + dx * t + nx * o, a[1] + dy * t + ny * o))
    pts.append(b)
    return pts


def fechada(pts, n=6):
    """Uma curva suave e fechada (Catmull-Rom) que passa por todos os pontos dados."""
    m = len(pts)
    saida = []
    for i in range(m):
        p0, p1, p2, p3 = pts[i - 1], pts[i], pts[(i + 1) % m], pts[(i + 2) % m]
        for k in range(n):
            t = k / n
            t2, t3 = t * t, t * t * t
            saida.append(tuple(0.5 * (2 * p1[j] + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2
                                      + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in (0, 1)))
    return saida


# ---------------------------------------------------------------- Voltheron, o Dragão da Tempestade

def lamina(r, peca, pts, largura, rampa, luz=LUZ, ponta=0.8):
    """Uma lâmina (chifre, espinho da coroa) ao longo de uma polilinha, afinando até a ponta: o lado da luz
    claro, o outro escuro, o fio do meio num tom entre os dois e a ponta acesa. Com uma quebra no caminho,
    fica torta como um raio."""
    px = tubo(pts, lambda t: largura * max(0.0, 1 - t) ** 0.85 + 0.3)
    for (x, y), (t, s, nx, ny) in px.items():
        claro = (nx * luz[0] + ny * luz[1]) * s > 0
        if t > ponta:
            c = rampa[-1] if claro else rampa[3]
        elif abs(s) < 0.34:
            c = rampa[3] if claro else rampa[2]
        else:
            c = rampa[4] if claro else rampa[1]
        r.pintar(peca, [(x, y)], c)
    return set(px)


def relampago(a, b, rnd, desvio, prof):
    """Os pontos de um relâmpago de a até b: o meio de cada trecho se desvia para o lado, cada vez menos."""
    if prof == 0:
        return [a, b]
    dx, dy = b[0] - a[0], b[1] - a[1]
    c = math.hypot(dx, dy) or 1
    o = rnd.uniform(-desvio, desvio)
    m = ((a[0] + b[0]) / 2 - dy / c * o, (a[1] + b[1]) / 2 + dx / c * o)
    return relampago(a, m, rnd, desvio * 0.55, prof - 1)[:-1] + relampago(m, b, rnd, desvio * 0.55, prof - 1)


def nuvens(r, bolos, rampa, luz, claro=None):
    """Um banco de nuvens: cada bolo (cx, cy, rx, ry) é uma bola de algodão sombreada pela luz; o de depois
    fica na frente. claro(x, y) soma luz (o clarão do raio)."""
    L = math.sqrt(sum(c * c for c in luz))
    lx, ly, lz = (c / L for c in luz)
    for cx, cy, rx, ry in bolos:
        for (x, y) in elipse(cx, cy, rx, ry):
            nx, ny = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
            nz = math.sqrt(max(0.0, 1 - nx * nx - ny * ny))
            v = 0.5 + 0.5 * (nx * lx + ny * ly + nz * lz)
            if claro:
                v += claro(x, y)
            r.f(x, y, tom(rampa, v * 0.92, x, y))


HEROI = [
    ".....hh....",
    "....hhhh...",
    "....hhhh...",
    ".....hh....",
    "...cbbbb...",
    "..ccbbbbb..",
    "..ccbbbb.s.",
    ".cccbbbb.s.",
    ".cccbbbb.s.",
    ".ccc.bbb.s.",
    "..c..bbb...",
    ".....b.b...",
    ".....b.b...",
    ".....b.b...",
    "....bb.bb..",
]


def voltheron():
    """Voltheron, da Tempestade: orgulhoso, barulhento e impaciente; respeita quem não foge. Branco como a
    nuvem de raio, com uma coroa de lâminas de ouro em volta da cabeça, os olhos de relâmpago e a asa
    erguida, de pele escura com as veias acesas. Debruçado na borda do Pico da Tempestade, baixa a cabeça
    para olhar o herói, pequeno lá embaixo, ao lado da pedra de ferro onde o raio cai."""
    r = Retrato(S, S)
    rnd = random.Random(7)
    CEU = [0x15112A, 0x1C1634, 0x241D40, 0x2D244C, 0x382D5A, 0x46396A, 0x56487C, 0x6A5A90, 0x8270A6, 0xA090C0]
    NUVEM = [0x120D20, 0x1A142C, 0x241C3A, 0x30264A, 0x3E335C, 0x50446E, 0x665A84, 0x8276A0]
    MONTE = [0x1B152A, 0x251D37, 0x302744]
    FERRO = [0x09070F, 0x110E1B, 0x1B1727, 0x262134, 0x332C44, 0x433C56, 0x5A536E, 0x7C7690]
    ESCAMA = [0x2A2341, 0x484061, 0x6C6687, 0x948FAE, 0xBCB9D0, 0xE0DFEA, 0xFAF9FF]
    SOMBRA = [0x110C20, 0x1A142B, 0x251E38]
    OURO = [0x4A2808, 0x8A4E12, 0xC7841F, 0xEDB23A, 0xFFD96C, 0xFFF3C2]
    OURO_LONGE = [0x2E1A0A, 0x5A3410, 0x8A5A1C, 0xB07C2A, 0xCF9C40, 0xE8C070]
    MEMBR = [0x140E20, 0x1C152B, 0x261E38, 0x312846, 0x3E3456, 0x4E446A]
    RAIO = [0x8C76DA, 0xBAAAF6, 0xE8E0FF, 0xFFFFFF]
    OLHO = [0x0A4660, 0x1FB0DE, 0x96EEFF, 0xFFFFFF]
    BOCA = [0x1A0816, 0x44122C, 0x762444]
    GARRA = [0x1E1830, 0x3A3250, 0x655E80, 0xA29CBC, 0xDEDCEC]

    LV = (-0.74, -0.52, 0.42)  # a luz do raio, de lado

    # ---- o céu de tempestade, mais claro embaixo, à esquerda, onde o raio cai
    def clarao(x, y):
        d = math.hypot((x - 6) * 0.9, (y - 78) * 1.1)
        return 0.55 * max(0.0, 1 - d / 66) ** 1.6

    def clarao2(x, y):
        d = math.hypot(x - 116, (y - 14) * 1.2)
        return 0.4 * max(0.0, 1 - d / 60) ** 1.4

    r.fundo_por(lambda x, y: tom(CEU, 0.10 + 0.42 * (y / S) ** 1.3 + clarao(x, y) + clarao2(x, y) * 0.6, x, y))
    rn = random.Random(5)
    bolos = []
    for i in range(11):
        bolos.append((-8 + i * 14 + rn.uniform(-3, 3), rn.uniform(2, 8), rn.uniform(12, 16), rn.uniform(8, 11)))
    for i in range(14):
        bolos.append((-4 + i * 10 + rn.uniform(-3, 3), rn.uniform(13, 21), rn.uniform(6, 10), rn.uniform(4, 7)))
    nuvens(r, bolos, NUVEM, (-0.6, 0.55, 0.6), claro=lambda x, y: clarao(x, y) * 0.9 + clarao2(x, y) - 0.12)
    # a serra de ferro, longe
    serra = [(0, 100), (5, 96), (11, 99), (19, 92), (26, 97), (33, 94), (41, 100), (50, 95), (58, 100), (68, 96),
             (79, 101), (94, 97), (108, 102), (120, 98), (128, 100), (128, 112), (0, 112)]
    r.f_pixels(poligono(serra), MONTE[1])
    for a_, b_ in zip(serra, serra[1:-2]):
        if b_[1] > a_[1]:
            r.f_pixels(linha_grossa([a_, b_], 1.0), MONTE[2])

    # ---- o raio, que cai na pedra de ferro ao lado do herói
    rr = random.Random(3)
    caminho_raio = relampago((30, 8), (6, 77), rr, 9, 4)
    ramos = []
    for i in (3, 7, 11):
        a_ = caminho_raio[i]
        b_ = (a_[0] + rr.uniform(-14, 4), a_[1] + rr.uniform(8, 16))
        ramos.append(relampago(a_, b_, rr, 3, 2))
    brilho = linha_grossa(caminho_raio, 2.2)
    for ramo in ramos:
        brilho |= linha_grossa(ramo, 1.0)
    halo(r, brilho, [lambda x, y, c: mistura(c, RAIO[1], 0.5), lambda x, y, c: mistura(c, RAIO[0], 0.3),
                     lambda x, y, c: mistura(c, RAIO[0], 0.15)], na_figura=False)
    for ramo in ramos:
        r.f_pixels(linha_grossa(ramo, 1.0), RAIO[1])
    r.f_pixels(linha_grossa(caminho_raio, 2.0), RAIO[2])
    r.f_pixels(linha_grossa(caminho_raio, 0.9), RAIO[3])

    # ---- o platô de ferro e as pedras que chamam os raios
    for y in range(104, S):
        for x in range(S):
            topo = 111 - x * 0.04
            if y >= topo:
                v = 0.62 - (y - topo) / 22 * 0.45 + clarao(x, y) * 0.7
                r.f(x, y, tom(FERRO[1:7], v, x, y))
    for x in range(S):
        r.f(x, int(math.ceil(111 - x * 0.04)), FERRO[5])
    rp = random.Random(9)
    for _ in range(14):
        x0, y0 = rp.uniform(0, 124), rp.uniform(113, 126)
        r.f_pixels(linha_grossa([(x0, y0), (x0 + rp.uniform(4, 10), y0 - rp.uniform(-0.4, 0.4))], 1.0), FERRO[4])
    pedra = [(0, 113), (0, 86), (2, 82), (5, 77.5), (7, 76.5), (9, 80), (10.5, 88), (12, 98), (14, 106), (16, 113)]
    pp_ = poligono(pedra)
    r.f_pixels(pp_, lambda x, y: FERRO[4] if x < 7 - (y - 78) * 0.05 else FERRO[2])
    r.f_pixels(linha_grossa([(7, 79), (6, 90), (8, 101), (7, 112)], 1.0) & pp_, FERRO[1])
    halo(r, {(6, 77), (7, 77), (6, 78)}, [RAIO[3], RAIO[2], lambda x, y, c: mistura(c, RAIO[1], 0.5)], na_figura=False)
    pedra2 = [(36, 110), (38, 101), (40, 97), (42, 100), (44, 110)]
    r.f_pixels(poligono(pedra2), lambda x, y: FERRO[3] if x < 40 else FERRO[2])

    for (x, y) in elipse(96, 116, 36, 4.5):
        if r.dentro(x, y) and y >= 111 - x * 0.04:
            r.f(x, y, FERRO[1] if bayer(x, y) < 0.8 else FERRO[2])

    # ---- a chuva, que o vento empurra para a borda
    for _ in range(46):
        x0, y0 = rnd.uniform(0, 140), rnd.uniform(-6, 104)
        comp = rnd.uniform(3, 6)
        for (x, y) in linha_grossa([(x0, y0), (x0 - comp * 0.35, y0 + comp)], 1.0):
            if r.dentro(x, y) and y < 106:
                r.f(x, y, mistura(r.fundo[y][x], RAIO[2], 0.22))

    # ---- o herói, pequeno, olhando para cima
    cores_h = {'h': 0x0C0912, 'b': 0x0C0912, 'c': 0x2A0C1C, 's': 0xBDB8D0}
    for j, linha in enumerate(HEROI):
        for i, ch in enumerate(linha):
            if ch != '.':
                r.f(19 + i, 104 + j, cores_h[ch])
    for j, linha in enumerate(HEROI):
        i = min(k_ for k_, ch in enumerate(linha + 'x') if ch != '.')
        if i < len(linha):
            r.f(19 + i, 104 + j, 0x5A4C76)

    # ---- a perna da frente do outro lado, na sombra, e o tronco
    rampa_longe = [SOMBRA[0], SOMBRA[1], SOMBRA[2], ESCAMA[0], ESCAMA[1]]
    longe = r.peca('escama', linha=SOMBRA[0], entre_si=True)
    tubo_pintado(r, longe, curva([(100, 86), (104, 98), (100, 108)], 4), (5.6, 4.0), rampa_longe, luz=LV)
    pe3 = r.peca('escama', linha=SOMBRA[0], entre_si=True)
    unhas3 = r.peca('garra', linha=GARRA[0])
    pe_de_garras(r, pe3, unhas3, (99, 110), [(89, 113.5), (93.5, 115), (98, 115.5)], rampa_longe[:4], GARRA)
    tronco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    tp = pol(r, tronco, fechada([(76, 70), (81, 58), (92, 51), (108, 53), (122, 58), (132, 62), (132, 88), (118, 93),
                                 (104, 95), (92, 95), (82, 90)]), ESCAMA[3])
    volume(r, tronco, tp, ESCAMA[0:5], raio=9, luz=LV)
    # a barriga na sombra funda, como a nuvem por baixo
    r.recolorir({(x, y) for (x, y) in tp if y > 84 + (x - 80) * 0.05 + bayer(x, y) * 3},
                lambda x, y: SOMBRA[2] if y < 90 + (x - 80) * 0.05 else SOMBRA[1], so_de=[tronco])

    # ---- a perna de trás, agachada: a coxa, a canela para trás e o pé para a frente
    coxa = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    cxp = pol(r, coxa, fechada([(112, 66), (124, 62), (131, 68), (131, 82), (123, 92), (111, 94), (104, 87), (105, 74)]), ESCAMA[3])
    volume(r, coxa, cxp, ESCAMA[0:5], raio=7, luz=LV)
    canela = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    tubo_pintado(r, canela, curva([(109, 88), (116, 96), (122, 101)], 4), (5.2, 3.6), ESCAMA[0:6], luz=LV)
    metatarso = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    tubo_pintado(r, metatarso, curva([(122, 100), (121, 106), (118, 111)], 4), (3.8, 3.0), ESCAMA[0:6], luz=LV)
    pe2 = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    unhas2 = r.peca('garra', linha=GARRA[0])
    pe_de_garras(r, pe2, unhas2, (118, 112.5), [(107, 116), (111.5, 117.5), (116.5, 118)], ESCAMA[1:6], GARRA)

    # ---- a asa erguida, de cotovelo para a frente, com a pele por cima das costas
    osso = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    pele = r.peca('membrana', linha=MEMBR[0])
    ombro, cotovelo, pulso = (93, 57), (84, 30), (101, 5)
    pontas = [(129, -6), (132, 23), (131, 50), (128, 73)]
    flanco = (110, 60)
    pele_pix, dedos = asa(r, osso, pele, ombro, cotovelo, pulso, pontas, flanco, ESCAMA[1:6],
                          [MEMBR[2], MEMBR[1], MEMBR[2], MEMBR[1]], k=0.24, raio_braco=(4.0, 2.6), raio_dedo=(1.8, 0.8))
    # a borda recortada um pouco mais clara, para a asa não sumir na nuvem
    r.recolorir({q for q in pele_pix if r.dono.get(q) == pele.id and any(
        (q[0] + dx, q[1] + dy) not in r.dono for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}, 0x6A5E8C, so_de=[pele])
    for q in [q for q in pele_pix if r.dono.get(q) == pele.id]:
        dx, dy = q[0] + 0.5 - pulso[0], q[1] + 0.5 - pulso[1]
        if math.hypot(dx, dy) > 16 and int(math.degrees(math.atan2(dy, dx)) * 0.9) % 4 == 0:
            r.recolorir([q], escuros(MEMBR).get(r.cor[q], r.cor[q]), so_de=[pele])
    talao = r.peca('garra', linha=OURO[0])
    espinho(r, talao, (100, 7), (93, -2), 2.2, OURO)
    rv = random.Random(11)
    veio = set()
    for (a_, b_) in dedos:
        ang = math.atan2(b_[1] - a_[1], b_[0] - a_[0])
        for t0, lado_v in ((0.3, 1), (0.55, -1), (0.75, 1)):
            x0, y0 = a_[0] + (b_[0] - a_[0]) * t0, a_[1] + (b_[1] - a_[1]) * t0
            ang_v = ang + lado_v * 1.0
            comp = rv.uniform(7, 11)
            fim = (x0 + math.cos(ang_v) * comp, y0 + math.sin(ang_v) * comp)
            veio |= linha_grossa(zigue((x0, y0), fim, 3, 1.3, rv), 0.7) & (pele_pix - r.de(osso))
    halo(r, veio, [lambda x, y, c: MEMBR[5] if c in MEMBR[:5] else c, lambda x, y, c: MEMBR[4] if c in MEMBR[:4] else c],
         no_fundo=False, so_de=[pele])
    r.recolorir(veio, OURO[4], so_de=[pele])

    # ---- o pescoço em arco, com as placas da garganta e as lâminas de ouro da nuca
    pescoco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    cam_p = curva([(85, 68), (83, 55), (78, 45), (70, 38), (61, 36), (54, 40), (50, 47)], 8)
    pp = tubo_pintado(r, pescoco, cam_p, (12, 7), ESCAMA[0:7], luz=LV)
    garganta = {q for q, (t, s, nx, ny) in pp.items() if s < -0.45 and r.dono.get(q) == pescoco.id}
    r.recolorir({q for q in garganta if int(pp[q][0] * 44) % 3 == 0},
                lambda x, y: escuros(ESCAMA).get(r.cor[(x, y)], r.cor[(x, y)]), so_de=[pescoco])
    nuca = r.peca('chifre', linha=OURO[0])
    for t0, comp in ((0.18, 8), (0.32, 10), (0.46, 11), (0.6, 10), (0.72, 8)):
        i = int(t0 * (len(cam_p) - 1))
        (x0, y0), (x1, y1) = cam_p[i], cam_p[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        dx, dy = (x1 - x0) / d, (y1 - y0) / d
        nx, ny = -dy, dx
        w = 12 + (7 - 12) * t0
        base = (x0 + nx * w * 0.7, y0 + ny * w * 0.7)
        meio = (base[0] + nx * comp * 0.6, base[1] + ny * comp * 0.6)
        ponta = (base[0] + (nx * 0.55 - dx * 0.85) * comp, base[1] + (ny * 0.55 - dy * 0.85) * comp)
        lamina(r, nuca, bezier(base, meio, ponta, 6), 2.4, OURO)

    # ---- o ombro, o braço e o pé da frente, agarrado na borda
    ombro_p = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    op = pol(r, ombro_p, fechada([(78, 64), (86, 57), (95, 58), (100, 66), (99, 78), (95, 88), (88, 93), (81, 90),
                                  (77, 80)]), ESCAMA[3])
    volume(r, ombro_p, op, ESCAMA[0:7], raio=6, luz=LV)
    antebraco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    tubo_pintado(r, antebraco, curva([(89, 88), (85, 99), (78, 107)], 4), (6.6, 4.8), ESCAMA[0:7], luz=LV)
    pe = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    unhas = r.peca('garra', linha=GARRA[0])
    pe_de_garras(r, pe, unhas, (75, 110), [(62, 113.5), (66.5, 116), (72, 117.5)], ESCAMA[1:6], GARRA, raio=(2.8, 2.0))
    esporas = r.peca('chifre', linha=OURO[0], entre_si=True)
    for base, ponta in (((93, 87), (104, 85)), ((91, 92), (101, 96)), ((97, 62), (108, 57)), ((99, 68), (110, 67)),
                        ((99, 75), (108, 78))):
        meio = (base[0] + (ponta[0] - base[0]) * 0.5, base[1] + (ponta[1] - base[1]) * 0.5 - 1.5)
        lamina(r, esporas, bezier(base, meio, ponta, 6), 2.2, OURO)

    # ---- a cabeça, baixa, olhando o herói: desenhada de perfil e girada
    k = 1.12
    O = (53.0, 45.0)
    ang = math.radians(140)
    fx, fy = math.cos(ang), math.sin(ang)
    ux, uy = -fy, fx

    def T(pts):
        return [(O[0] + (x * fx + y * ux) * k, O[1] + (x * fy + y * uy) * k) for x, y in pts]

    def em_leque(grau, comp, raio0=4.0, centro=(2.0, 0.5), varre=0.3):
        """Uma lâmina que sai da nuca no ângulo dado e curva para trás."""
        a0 = math.radians(grau)
        a1 = math.radians(grau + (180 - grau) * varre)
        cx, cy = centro
        base = (cx + math.cos(a0) * raio0, cy + math.sin(a0) * raio0)
        meio = (cx + math.cos(a0) * (raio0 + comp * 0.55), cy + math.sin(a0) * (raio0 + comp * 0.55))
        return bezier(base, meio, (cx + math.cos(a1) * (raio0 + comp), cy + math.sin(a1) * (raio0 + comp)), 8)

    # a coroa de lâminas: as do outro lado, mais escuras, e as de cá, cada uma com o seu contorno
    for grau, comp in ((150, 17), (196, 14)):
        lamina(r, r.peca('chifre', linha=OURO_LONGE[0], entre_si=True), T(em_leque(grau, comp)), 2.6, OURO_LONGE)
    lamina(r, r.peca('chifre', linha=OURO_LONGE[0], entre_si=True), T([(7, 8), (1, 13), (-6, 17), (-13, 24)]), 2.8, OURO_LONGE)
    for grau, comp, larg in ((236, 12, 2.8), (212, 16, 3.0), (122, 18, 3.0), (172, 22, 3.4)):
        lamina(r, r.peca('chifre', linha=OURO[0], entre_si=True), T(em_leque(grau, comp)), larg, OURO)
    boca = r.peca('boca')
    pol(r, boca, T([(10, -1.4), (26, -2.2), (31, -1.4), (26.5, -8.4), (16, -5.0), (8, -2.8)]), BOCA[1])
    r.recolorir(set(poligono(T([(10, -1.4), (15, -1.8), (14, -4.2), (8, -2.8)]))), BOCA[0], so_de=[boca])
    r.recolorir(set(poligono(T([(15, -4.4), (24, -6.6), (26, -7.8), (16, -5.6)]))), BOCA[2], so_de=[boca])
    for x0 in (13.5, 17, 20.5, 24):
        r.recolorir(linha_grossa(T([(x0, -1.4), (x0 + 0.4, -3.2)]), 1.0), ESCAMA[6], so_de=[boca])
    r.recolorir(linha_grossa(T([(28, -1.2), (27.6, -4.4)]), 1.0), ESCAMA[6], so_de=[boca])
    for x0 in (16, 20.5, 24.5):
        y0 = -2.8 - (x0 - 8) * 0.3
        r.recolorir(linha_grossa(T([(x0, y0 - 0.2), (x0 + 0.3, y0 + 1.4)]), 1.0), ESCAMA[5], so_de=[boca])
    mand = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    mp = pol(r, mand, T([(7, -2.6), (16, -4.6), (26.5, -8.0), (28, -9.6), (25, -11.6), (14, -11.2), (5, -9.6), (0, -6.4),
                         (-1.5, -3.2)]), ESCAMA[3])
    volume(r, mand, mp, ESCAMA[0:6], raio=3, luz=LV)
    cranio = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    cp = pol(r, cranio, T([(-3, -2.5), (-3.5, 2.5), (0, 6.5), (5, 9), (10, 10.2), (14, 8.4), (19, 6.6), (24, 5.8), (28, 5.2),
                           (31, 3.8), (32.5, 1.5), (31.5, -1.2), (26, -2.2), (18, -2.0), (11, -1.4), (6, -2.6)]), ESCAMA[3])
    volume(r, cranio, cp, ESCAMA[0:7], raio=4, luz=LV)
    # os planos do rosto: o topo do focinho na luz, a bochecha e a órbita na sombra
    tinge(r, T([(1, 7), (5, 9), (10, 10.2), (14, 8.4), (19, 6.6), (24, 5.8), (28, 5.2), (31, 3.8), (29.6, 2.8), (24, 4.0),
                (17, 5.4), (11, 7.4), (5, 6.4)]), ESCAMA[5], [cranio])
    tinge(r, T([(-2.5, -1.5), (4, -1.8), (9, 0.8), (17, 2.2), (17, 0.4), (11, -1.2), (6, -2.4), (0, -2.6)]), ESCAMA[2], [cranio])
    tinge(r, T([(8.6, 3.4), (12.4, 6.0), (17.4, 5.8), (16.6, 3.0), (11.4, 2.4)]), ESCAMA[1], [cranio])
    olho_p = r.peca('olho')
    olhos = pol(r, olho_p, T([(10, 4.0), (12.6, 5.4), (16.2, 5.2), (15.2, 3.6), (11.6, 3.2)]), OLHO[1])
    r.recolorir(set(poligono(T([(13, 4.0), (16.2, 5.2), (15.2, 3.6)]))), OLHO[3], so_de=[olho_p])
    risco(r, T([(8.6, 7.2), (12.6, 7.6), (17, 6.6)]), ESCAMA[6], [cranio])
    risco(r, T([(29, 2.6), (29.8, 2.4)]), ESCAMA[0], [cranio])
    # o chifre grande de cá, por cima, e as esporas da bochecha, do queixo e do focinho
    lamina(r, r.peca('chifre', linha=OURO[0], entre_si=True), T([(10, 8.6), (4, 13), (-3, 16), (-16, 23)]), 3.2, OURO)
    for base, ponta, larg in (((4, -8), (-7, -17), 2.4), ((10, -10.4), (4, -19), 2.0), ((16, -11), (13, -16.4), 1.6),
                              ((21, -11), (19.6, -15.4), 1.3), ((25, 6), (27.6, 10.6), 1.5)):
        lamina(r, r.peca('chifre', linha=OURO[0], entre_si=True), T([base, ponta]), larg, OURO)
    r.sombra_projetada([pescoco], [cranio, mand], 2, 2, lambda x, y, c: escuros(ESCAMA).get(c, c))

    um_passo = escuros(ESCAMA, rampa_longe)
    r.sombra_projetada([tronco, coxa], [pele], 1, 3, lambda x, y, c: um_passo.get(c, c))
    r.sombra_projetada([tronco, longe, pe3], [ombro_p, antebraco, pe], 3, 2, lambda x, y, c: um_passo.get(c, c))
    r.sombra_projetada([tronco], [coxa, pescoco], 2, 1, lambda x, y, c: um_passo.get(c, c))

    # ---- luz: o recorte claro do raio do lado esquerdo, o brilho dos olhos e as faíscas de ouro
    corpo = [osso, coxa, canela, metatarso, pe2, tronco, pescoco, ombro_p, antebraco, pe, mand, cranio]
    r.borda_de_luz(corpo, lambda x, y, c: RAIO[2] if c in ESCAMA[3:] else ESCAMA[4], lados=((-1, 0),))
    halo(r, olhos, [lambda x, y, c: OLHO[1] if c in ESCAMA else c], no_fundo=False, so_de=[cranio])
    rf = random.Random(21)
    for a_, b_ in ((T([(-16, 23)])[0], T([(-21, 15)])[0]), (T([(-9, 21)])[0], T([(-20, 6)])[0]),
                   (T([(29, 10.6)])[0], T([(35, 7)])[0]), (T([(28, -9.6)])[0], T([(34, -13)])[0])):
        for (x, y) in linha_grossa(zigue(a_, b_, 4, 1.4, rf), 1.0):
            if r.dentro(x, y) and (x, y) not in r.dono:
                r.f(x, y, OURO[5])
    particulas(r, rnd, 30, (2, 2, 126, 104), [OURO[3], OURO[4], OURO[5]])
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- Nerissa, a Dragoa das Marés

def nerissa():
    """Nerissa, das Marés: calma, maternal e melancólica; fala como a maré, repetindo. Uma serpente do mar
    que sobe das ondas em S, com uma cauda longa e fina como um chicote. As cores e os enfeites vêm do
    dragão-azul do mar: as costas azul-cobalto com a risca escura no meio, os lados prateados, o ventre
    branco e, no lugar das asas e das barbatanas, leques de dedos finos, azuis com um risco claro e a ponta
    escura, que saem de uma almofada branca (nas costas, na cauda, no peito, nas orelhas e na bochecha).
    Uma pérola na testa e bigodes longos que boiam; olha para baixo, para o herói, de olhos meio fechados.
    Atrás, a lua cheia sobre o mar à noite; embaixo, as ondas com o brilho da lua e algumas bolhas."""
    r = Retrato(S, S)
    rnd = random.Random(19)
    NOITE = [0x03101A, 0x061A26, 0x0A2634, 0x0F3442, 0x164452, 0x1E5664]
    LUA = [0xB6C2BC, 0xD2DCD4, 0xE8EEE6, 0xFAFCF4]
    PEDRA = 0x04121A
    ESCAMA = [0x0A0C3A, 0x121A5E, 0x1C2C8A, 0x2A44B6, 0x3E64D6, 0x5C88EA]
    PRATA = [0x4A5C9A, 0x6E84BE, 0x96AADA, 0xBCCCEE, 0xE0E8FA, 0xF8FBFF]
    VENTRE = [0x8090C4, 0xA6B6E0, 0xC8D4F2, 0xE6EDFB, 0xFFFFFF]
    PELE = [0x0C1450, 0x16278E, 0x2A4AC8, 0x5A80E4, 0x9EBAF4, 0xE8F0FF]
    PEROLA = [0x8E9AB2, 0xC8D2E2, 0xF2F6FC, 0xFFFFFF]
    AGUA = [0x04202A, 0x0A3240, 0x124656, 0x1C5E6E, 0x6AAAB6, 0xDDF4F4]
    OLHO = [0xC09A30, 0xF0D070, 0xFFF4C0]

    # a noite sobre o mar, mais clara em volta da lua, com estrelas
    r.fundo_por(lambda x, y: tom(NOITE, 0.15 + 0.5 * (y / S) + 0.45 * max(0.0, 1 - math.hypot(x - 70, y - 42) / 70) ** 2, x, y))
    for _ in range(40):
        x, y = rnd.randint(0, 127), rnd.randint(0, 96)
        if math.hypot(x - 70, y - 42) > 40:
            r.f(x, y, rnd.choice([0x6E9CA8, 0xA8CCD4, 0xEAF6F6]))
    halo(r, elipse(70, 42, 35, 35), [lambda x, y, c: mistura(c, LUA[0], 0.35), lambda x, y, c: mistura(c, LUA[0], 0.2),
                                     lambda x, y, c: mistura(c, LUA[0], 0.1)], na_figura=False)
    disco(r, 70, 42, 35, LUA)
    # as pedras do mar no horizonte, dos dois lados
    for pts in ([(0, 108), (0, 90), (5, 84), (10, 86), (14, 96), (17, 108)],
                [(104, 108), (108, 94), (113, 86), (118, 88), (122, 80), (128, 84), (128, 108)]):
        r.f_pixels(poligono(pts), PEDRA)

    escurece = escuros(ESCAMA, PRATA, VENTRE, PELE, PEROLA, AGUA)
    rd = random.Random(23)
    pra_prata = dict(zip(ESCAMA, PRATA))

    def faixas(px, peca, _):
        """As cores do dragão-azul sobre o tubo já sombreado: a risca escura no meio das costas, o azul dos
        lados das costas e a faixa de prata antes do ventre."""
        for q, (t, s_, _, _) in px.items():
            if r.dono.get(q) != peca.id:
                continue
            c = r.cor[q]
            if s_ < -0.7:
                r.cor[q] = ESCAMA[max(0, ESCAMA.index(c) - 2)] if c in ESCAMA else c
            elif -0.18 < s_ <= 0.36 and c in pra_prata:
                r.cor[q] = pra_prata[c]

    def leque(peca, raiz, ang, abertura, n, comp, almofada=2.2, larg=1.6):
        """Um leque de dedos finos que saem de uma almofada branca, abertos em volta do ângulo dado: os do
        meio mais longos, cada um azul na borda, com um risco claro no meio e a ponta azul-escura."""
        for i in range(n):
            u = i / (n - 1) - 0.5
            a = ang + u * abertura + rd.uniform(-0.05, 0.05)
            L = comp * (0.5 + 0.5 * math.cos(u * math.pi * 0.9)) * rd.uniform(0.88, 1.06)
            ponta = (raiz[0] + math.cos(a) * L, raiz[1] + math.sin(a) * L)
            dobra = a + u * 0.5
            meio = (raiz[0] + math.cos(dobra) * L * 0.5, raiz[1] + math.sin(dobra) * L * 0.5)
            px = tubo(bezier(raiz, meio, ponta, 8), lambda t: larg * (1 - 0.72 * t) + 0.25)
            for (x, y), (t, s_, _, _) in px.items():
                if t > 0.8:
                    c = PELE[0] if t > 0.9 else PELE[1]
                elif abs(s_) < 0.4 and t < 0.68:
                    c = PELE[5] if t < 0.4 else PELE[4]
                elif t < 0.22:
                    c = PELE[4]
                elif t < 0.4:
                    c = PELE[3]
                else:
                    c = PELE[2] if s_ < 0 else PELE[1]
                r.pintar(peca, [(x, y)], c)
        ap = elipse(raiz[0], raiz[1], almofada, almofada)
        r.pintar(peca, ap, PELE[5])
        r.recolorir({q for q in ap if (q[0] + 0.5 - raiz[0]) + (q[1] + 0.5 - raiz[1]) > almofada * 0.6}, PELE[4], so_de=[peca])

    def dedos_no_dorso(peca, caminho_, largura, t0, lado, n, comp):
        """Um leque de dedos que sai das costas do tubo, no ponto t0 do caminho, aberto para fora."""
        i = int(t0 * (len(caminho_) - 1))
        (x0, y0), (x1, y1) = caminho_[i], caminho_[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        nx, ny = (y1 - y0) / d * lado, -(x1 - x0) / d * lado
        w = largura(t0)
        leque(peca, (x0 + nx * w * 0.6, y0 + ny * w * 0.6), math.atan2(ny, nx), 2.3, n, comp)

    # ---- a cauda, à direita: sai da água, sobe e se enrola num chicote fino, com um leque de dedos
    cauda = r.peca('escama', linha=ESCAMA[0])
    caminho_c = curva([(92, 126), (95, 108), (105, 98), (115, 100), (120, 92), (121, 80)], 6)
    caminho_c = caminho_c + curva([(121, 80), (119, 70), (113, 62), (106, 60)], 5)[1:]
    cpx = tubo_pintado(r, cauda, caminho_c, lambda t: 8.0 * (1 - t) ** 1.2 + 0.5, ESCAMA[0:6])
    faixas(cpx, cauda, 8.0)
    leque_c = r.peca('pele', linha=PELE[0])
    dedos_no_dorso(leque_c, caminho_c, lambda t: 8.0 * (1 - t) ** 1.2 + 0.5, 0.3, 1, 8, 15)

    # ---- o corpo em S, da água até a cabeça
    corpo = r.peca('escama', linha=ESCAMA[0])
    caminho = curva([(64, 27), (76, 36), (83, 52), (77, 65), (61, 71), (45, 75), (33, 87), (27, 102), (25, 126)], 7)
    bpx = tubo_pintado(r, corpo, caminho, lambda t: 7.4 + 4.6 * t, ESCAMA[0:6])
    faixas(bpx, corpo, 0)
    ventre = r.peca('ventre', linha=VENTRE[0])
    vp = {q for q, (t, s_, _, _) in bpx.items() if s_ > 0.36 and r.dono.get(q) == corpo.id}
    r.pintar(ventre, vp, VENTRE[2])
    placas(r, ventre, vp, VENTRE[1:5], passo=3, raio=2.0)
    for t0, n, comp in ((0.47, 10, 19), (0.74, 10, 19)):
        dedos_no_dorso(r.peca('pele', linha=PELE[0]), caminho, lambda t: 7.4 + 4.6 * t, t0, 1, n, comp)

    # ---- o leque do peito, aberto para a direita
    peito = r.peca('pele', linha=PELE[0])
    leque(peito, (87, 52), -0.4, 2.6, 12, 27, almofada=2.8, larg=1.8)

    # ---- a cabeça de perfil, virada para a esquerda, olhando para baixo
    K, HX, HY = 1.26, 68, 26
    def hd(pts):
        return escala(pts, HX, HY, K)
    orelha = r.peca('pele', linha=PELE[0])
    leque(orelha, hd([(67, 20)])[0], -0.6, 1.8, 7, 15, almofada=1.8, larg=1.3)
    leque(orelha, hd([(63.4, 17)])[0], -1.5, 1.2, 5, 10, almofada=1.4, larg=1.1)
    chifres = r.peca('perola', linha=PEROLA[0])
    for b_, p_ in (((60, 16), (70, 9)), ((64, 18), (75, 14))):
        b2, p2 = hd([b_, p_])
        espinho(r, chifres, b2, p2, 1.4, [PEROLA[0], PEROLA[0], PEROLA[1], PEROLA[2], PEROLA[3]])
    cabeca = r.peca('escama', linha=ESCAMA[0])
    cab = hd([(70, 22), (66, 16.6), (59, 14.6), (52, 15.6), (46, 19), (41.4, 23.4), (37.6, 27.4), (36.6, 30), (38.6, 31.6),
              (44, 31.6), (51, 31.2), (58, 30.4), (64, 29.6), (69.6, 27)])
    hp = pol(r, cabeca, cab, ESCAMA[3])
    volume(r, cabeca, hp, ESCAMA[1:6], raio=3.4)
    risco(r, hd([(38, 27), (44, 22), (50, 18.4)]), ESCAMA[5], [cabeca])
    # a boca fechada, com um canto de sorriso triste, e o queixo claro
    risco(r, hd([(38.6, 30.4), (46, 29.6), (54, 29.4), (58.6, 28.2)]), ESCAMA[0], [cabeca])
    risco(r, hd([(39.6, 31.4), (52, 31), (60, 30)]), VENTRE[2], [cabeca], larg=1.6)
    risco(r, hd([(40, 31.6), (52, 31.4)]), VENTRE[3], [cabeca])
    narina = [(int(x), int(y)) for x, y in hd([(39.6, 26.8), (40.4, 26.8)])]
    r.recolorir(narina, ESCAMA[0], so_de=[cabeca])
    # o leque da bochecha
    bochecha = r.peca('pele', linha=PELE[0])
    leque(bochecha, hd([(61, 28)])[0], 0.7, 1.4, 6, 7, almofada=1.6, larg=1.2)
    # o olho meio fechado, de pálpebra pesada, olhando para baixo, para o herói
    tinge(r, hd([(47.6, 19.6), (56.6, 18.2), (57.6, 20.6), (49, 21.6)]), ESCAMA[2], [cabeca])
    risco(r, hd([(47.4, 19), (56, 17.6)]), ESCAMA[5], [cabeca])
    desenho(r, cabeca, 44, 20, ["..kkkkkk.", ".kYYYoYYk", "..wYYoyk."],
            {'k': ESCAMA[0], 'Y': OLHO[1], 'o': 0x1C1608, 'y': OLHO[0], 'w': OLHO[2]})
    olhos = {(44 + i, 20 + j) for j, l in enumerate(["..kkkkkk.", ".kYYYoYYk", "..wYYoyk."]) for i, ch in enumerate(l) if ch in 'YoyW'}
    # a pérola na testa
    perola = r.peca('perola', linha=PEROLA[0])
    cx_, cy_ = hd([(57.6, 16.6)])[0]
    pp = pol(r, perola, elipse(cx_, cy_, 3.0, 2.8), PEROLA[1])
    r.recolorir({q for q in pp if q[0] + 0.5 < cx_ and q[1] + 0.5 < cy_}, PEROLA[2], so_de=[perola])
    r.recolorir([(int(cx_) - 1, int(cy_) - 1)], PEROLA[3], so_de=[perola])
    r.recolorir({q for q in pp if q[0] + 0.5 > cx_ + 1 and q[1] + 0.5 > cy_ + 0.6}, PELE[4], so_de=[perola])
    # os bigodes longos que boiam
    bigodes = r.peca('bigode', linha=None)
    for raiz, meio, fim in (((38.6, 29), (26, 36), (22, 54)), ((41, 31.4), (34, 44), (38, 60)), ((56, 30.6), (52, 42), (58, 50))):
        raiz, meio = hd([raiz, meio])
        pts = bezier(raiz, meio, fim, 16)
        r.pintar(bigodes, linha_grossa(pts, 1.2), PELE[4])
        r.recolorir(linha_grossa(pts[-5:], 1.2), PELE[5], so_de=[bigodes])

    # ---- as ondas, na frente do corpo
    agua = r.peca('agua', linha=AGUA[0])
    def onda(y0, amp, fase, compr):
        return [(x, y0 + math.sin(x / compr * 2 * math.pi + fase) * amp + math.sin(x / 9.0 + fase * 2) * 0.8) for x in range(-2, 131, 2)]
    for y0, amp, fase, compr, cor in ((108, 2.6, 0.4, 36, AGUA[3]), (116, 2.0, 2.2, 26, AGUA[2]), (123, 1.4, 4.0, 22, AGUA[1])):
        topo = onda(y0, amp, fase, compr)
        wp = pol(r, agua, topo + [(130, 130), (-2, 130)], cor)
        espuma = {(x, y) for (x, y) in wp if (x, y - 1) not in wp}
        r.recolorir(espuma, AGUA[5], so_de=[agua])
        r.recolorir({(x, y) for (x, y) in wp if 52 < x < 90 and (x * 3 + y * 5) % 7 == 0 and y < y0 + 6}, AGUA[4], so_de=[agua])
        r.recolorir({(x, y + 1) for (x, y) in espuma if (x * 7) % 5 < 2}, AGUA[4], so_de=[agua])

    todas = [p_ for p_ in r.pecas if p_.material not in ('agua', 'bigode')]
    borda_escura(r, todas, escurece)
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in ESCAMA[1:] else c], no_fundo=False, so_de=[cabeca])
    # as bolhas que sobem: anéis claros com um brilho
    rb = random.Random(5)
    for _ in range(14):
        x, y = rb.randint(4, 124), rb.randint(84, 104)
        grande = rb.random() < 0.45
        caixa = [(x + dx, y + dy) for dx in range(-2, 3) for dy in range(-2, 3)]
        if any(q in r.dono for q in caixa):
            continue
        if grande:
            for dx, dy in ((-1, -2), (0, -2), (1, -2), (-2, -1), (2, -1), (-2, 0), (2, 0), (-2, 1), (2, 1), (-1, 2), (0, 2), (1, 2)):
                r.f(x + dx, y + dy, AGUA[4])
            r.f(x - 1, y - 1, AGUA[5])
        else:
            for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)):
                r.f(x + dx, y + dy, AGUA[4])
    r.olhos = olhos
    return r


def cristal(r, peca, pix, rampa, rnd, n=8, aresta=None, luz=(-0.6, -0.8)):
    """Gelo em facetas: a forma é partida em pedaços (o mais perto de cada semente); cada faceta tem um tom,
    mais claro quanto mais virada para a luz (de cima, à esquerda), e as arestas entre elas acendem."""
    pix = set(pix)
    if not pix:
        return pix
    lista = sorted(pix)
    xs = [q[0] for q in lista]
    ys = [q[1] for q in lista]
    x0, x1, y0, y1 = min(xs), max(xs), min(ys), max(ys)
    sementes = [lista[rnd.randrange(len(lista))] for _ in range(n)]
    tons = []
    for sx, sy in sementes:
        u = ((sx - x0) / max(1, x1 - x0) - 0.5) * luz[0] + ((sy - y0) / max(1, y1 - y0) - 0.5) * luz[1]
        v = max(0.0, min(0.999, 0.5 + u * 0.7 + rnd.uniform(-0.25, 0.25)))
        tons.append(rampa[1 + int(v * (len(rampa) - 2))])
    dono = {}
    for q in pix:
        dono[q] = min(range(n), key=lambda i: (q[0] - sementes[i][0]) ** 2 + (q[1] - sementes[i][1]) ** 2)
    r.pintar(peca, pix, lambda x, y: tons[dono[(x, y)]])
    ar = {q for q in pix if any(dono.get((q[0] + dx, q[1] + dy), dono[q]) != dono[q] for dx, dy in ((1, 0), (0, 1)))}
    r.recolorir(ar, aresta if aresta is not None else rampa[-1], so_de=[peca])
    return pix


def flocos(r, rnd, n, caixa, cores):
    """Flocos de neve: cruzinhas e pontos, só no fundo."""
    x0, y0, x1, y1 = caixa
    for _ in range(n):
        x, y = rnd.randint(x0, x1), rnd.randint(y0, y1)
        cruz = [(x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)]
        if any(q in r.dono for q in cruz):
            continue
        if rnd.random() < 0.4:
            for q in cruz[1:]:
                r.f(q[0], q[1], cores[0])
            r.f(x, y, cores[-1])
        else:
            r.f(x, y, rnd.choice(cores))


# ---------------------------------------------------------------- Hjalmira, a Dragoa do Gelo

def hjalmira():
    """Hjalmira, do Gelo: fria, lógica e antiquíssima; guarda as lembranças do mundo no gelo. Sentada de lado
    como uma estátua no Palácio de Gelo, de peito alto e pescoço erguido, baixa a cabeça para olhar o herói,
    de olhos meio fechados. Escamas azul-geleira, o ventre de prata, uma coroa de chifres de cristal e as asas
    de cristal fechadas nas costas, com pingentes de gelo na borda. A cauda dá a volta pela frente das
    patas. Atrás, os espelhos altos do palácio e a aurora no céu da noite; o chão liso de gelo reflete tudo."""
    r = Retrato(S, S)
    rnd = random.Random(23)
    NOITE = [0x04060F, 0x070B1C, 0x0B1229, 0x101A36, 0x172446, 0x203056]
    AURORA = [0x1A7C6E, 0x34C4A0, 0x86F2CC, 0x5236A0, 0x8462DA]
    ESPELHO = [0x162E48, 0x24466A, 0x386688, 0x5A8CAC, 0x8AB8D0, 0xC4E2EE, 0xF2FCFF]
    CHAO = [0x0C1C30, 0x142A44, 0x1E3A5A, 0x2C5074]
    ESCAMA = [0x0B1530, 0x14264E, 0x203E70, 0x335E96, 0x5284BA, 0x7EAED8, 0xB4D8F2, 0xEAF6FF]
    VENTRE = [0x5A7A9E, 0x82A0C0, 0xAAC4DC, 0xD2E2F0, 0xF4FAFF]
    GELO = [0x0E3A5A, 0x1E6488, 0x3A94B8, 0x6CC4E0, 0xA8E6F6, 0xE6FCFF]
    GELO_LONGE = [0x0A2238, 0x123E5C, 0x225E80, 0x3E84A4, 0x64A8C4, 0x94CCE0]
    OLHO = [0x1A7A9A, 0x7AF0FF, 0xFFFFFF]
    LH = (-0.7, -0.55, 0.45)
    CHAO_Y = 106

    # ---- a noite com a aurora, as estrelas e os espelhos altos do palácio
    def aurora(x, y):
        meio = 20 + 7 * math.sin(x / 19.0 + 0.6) + 3 * math.sin(x / 7.0)
        d = y - meio
        if -4 < d < 30:
            k = (1 - abs(d) / 4) if d < 0 else math.exp(-d / 11)
            raio_ = 0.55 + 0.45 * math.sin(x * 1.7 + math.sin(x * 0.31) * 3)
            return max(0.0, k * (0.4 + 0.6 * raio_))
        return 0.0

    def ceu(x, y):
        c = tom(NOITE, 0.12 + 0.55 * (y / CHAO_Y), x, y)
        a = aurora(x, y)
        if a > 0:
            verde = AURORA[1] if a > 0.55 else AURORA[0]
            c = mistura(c, verde, min(0.85, a * 0.9))
            if a > 0.82 and bayer(x, y) < 0.5:
                c = AURORA[2]
        roxo = max(0.0, 1 - abs(y - (36 + 5 * math.sin(x / 15.0))) / 9) * 0.35
        if roxo > 0:
            c = mistura(c, AURORA[3], roxo)
        return c

    r.fundo_por(ceu)
    for _ in range(60):
        x, y = rnd.randint(0, 127), rnd.randint(0, 70)
        if aurora(x, y) < 0.3:
            r.f(x, y, rnd.choice([0x8AA6D6, 0xC6D8F6, 0xFFFFFF]))
    for pts, longe in (([(23, CHAO_Y), (23, 52), (28.5, 44), (34, 52), (34, CHAO_Y)], True),
                       ([(2, CHAO_Y), (2, 34), (10, 22), (18, 34), (18, CHAO_Y)], False),
                       ([(110, CHAO_Y), (110, 42), (118, 30), (126, 42), (126, CHAO_Y)], False)):
        moldura = poligono(pts)
        r.f_pixels(moldura, ESPELHO[0])
        xs = [p[0] for p in pts]
        dentro = {q for q in moldura if min(xs) + 1 < q[0] < max(xs) - 1 and q[1] > min(p[1] for p in pts) + 3}
        base = 0 if longe else 1
        r.f_pixels(dentro, lambda x, y: tom(ESPELHO[base:base + 4], 0.2 + 0.5 * (1 - y / CHAO_Y) + aurora(x, y) * 0.3, x, y))
        for k_ in (0, 5):
            x0 = min(xs) + 2 + k_ * 0.6
            r.f_pixels(linha_grossa([(x0, CHAO_Y - 6 - k_ * 3), (x0 + 8, CHAO_Y - 30 - k_ * 3)], 1.0) & dentro,
                       ESPELHO[base + 3])
    # o chão liso de gelo (o reflexo entra no fim)
    for y in range(CHAO_Y, S):
        for x in range(S):
            r.f(x, y, tom(CHAO, 0.75 - (y - CHAO_Y) / 26, x, y))
    for x in range(S):
        r.f(x, CHAO_Y, ESPELHO[3])

    # ---- a asa de cristal, fechada nas costas, com os pingentes na borda
    osso = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    pele = r.peca('cristal', linha=GELO[0])
    ombro, cotovelo, pulso = (78, 50), (98, 36), (90, 8)
    pontas = [(112, 20), (123, 44), (125, 74)]
    flanco = (108, 84)
    pele_pix, _ = asa(r, osso, pele, ombro, cotovelo, pulso, pontas, flanco, ESCAMA[2:7],
                          [GELO[2], GELO[1], GELO[2]], k=0.2, raio_braco=(3.6, 2.4), raio_dedo=(1.7, 0.8))
    rc = random.Random(4)
    cristal(r, pele, {q for q in pele_pix if r.dono.get(q) == pele.id}, GELO[1:5], rc, n=16, aresta=GELO[4])
    pingentes = r.peca('cristal', linha=GELO[0])
    for (a_, b_) in zip(pontas + [flanco], (pontas + [flanco])[1:]):
        for t0 in (0.25, 0.5, 0.75):
            x0, y0 = a_[0] + (b_[0] - a_[0]) * t0, a_[1] + (b_[1] - a_[1]) * t0
            lamina(r, pingentes, [(x0 - 1.2, y0 - 2), (x0 - 1.6, y0 + 4 + 3 * (t0 == 0.5))], 1.4, GELO)
    espinho(r, r.peca('cristal', linha=GELO[0]), (90, 10), (84, 0), 2.0, GELO)

    # ---- o tronco sentado, a coxa dobrada e o pé de trás
    tronco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    tp = pol(r, tronco, fechada([(56, 52), (70, 44), (86, 50), (100, 62), (108, 76), (104, 94), (86, 101), (66, 94),
                                 (55, 80), (53, 64)]), ESCAMA[3])
    volume(r, tronco, tp, ESCAMA[1:7], raio=9, luz=LH)
    coxa = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    cxp = pol(r, coxa, fechada([(92, 66), (106, 70), (113, 82), (110, 98), (98, 104), (84, 102), (80, 90), (83, 76)]), ESCAMA[3])
    volume(r, coxa, cxp, ESCAMA[1:7], raio=8, luz=LH)
    pe2 = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    unhas2 = r.peca('garra', linha=GELO[0])
    pe_de_garras(r, pe2, unhas2, (88, 104), [(73, 105.5), (77, 107), (82, 107.5)], ESCAMA[2:7], GELO, raio=(2.6, 1.8))

    # ---- as patas da frente, retas como colunas: a de lá na sombra, a de cá na luz
    longe = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    tubo_pintado(r, longe, curva([(70, 66), (70, 84), (67, 101)], 4), (5.2, 3.6), ESCAMA[0:5], luz=LH)
    pe3 = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[1])
    unhas3 = r.peca('garra', linha=GELO[0])
    pe_de_garras(r, pe3, unhas3, (67, 103), [(60, 105), (64, 106), (68.5, 106.5)], ESCAMA[0:4], GELO_LONGE, raio=(2.2, 1.6))
    peito = r.peca('ventre', linha=ESCAMA[0], entre_si=True, linha_mesmo=VENTRE[0])
    pp_ = pol(r, peito, fechada([(50, 50), (59, 43), (68, 47), (70, 60), (67, 74), (60, 82), (52, 77), (48, 64)]), VENTRE[2])
    placas(r, peito, pp_, VENTRE[0:5], passo=3, raio=4.0)
    braco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    bp_ = pol(r, braco, fechada([(58, 54), (66, 52), (70, 62), (67, 78), (61, 84), (56, 76), (55, 64)]), ESCAMA[4])
    volume(r, braco, bp_, ESCAMA[1:8], raio=5, luz=LH)
    antebraco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    tubo_pintado(r, antebraco, curva([(62, 80), (60, 92), (57, 101)], 4), (5.2, 3.8), ESCAMA[1:8], luz=LH)
    pe = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    unhas = r.peca('garra', linha=GELO[0])
    pe_de_garras(r, pe, unhas, (57, 103), [(46, 105), (50, 106.5), (55, 107)], ESCAMA[2:7], GELO, raio=(2.6, 1.8))

    # ---- o pescoço erguido, com as placas da garganta e os cristais da nuca
    pescoco = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    cam_p = curva([(61, 54), (59, 43), (56, 34), (52, 28), (47, 24)], 8)
    pp = tubo_pintado(r, pescoco, cam_p, (11, 6.5), ESCAMA[1:8], luz=LH)
    garganta = {q for q, (t, s_, nx, ny) in pp.items() if s_ < -0.35 and r.dono.get(q) == pescoco.id}
    r.pintar(pescoco, garganta, lambda x, y: VENTRE[min(4, max(0, ESCAMA.index(r.cor[(x, y)]) - 2))] if r.cor[(x, y)] in ESCAMA else r.cor[(x, y)])
    r.recolorir({q for q in garganta if int(pp[q][0] * 40) % 3 == 0}, lambda x, y: escuros(VENTRE).get(r.cor[(x, y)], r.cor[(x, y)]), so_de=[pescoco])
    nuca = r.peca('cristal', linha=GELO[0], entre_si=True)
    for t0, comp in ((0.15, 7), (0.32, 9), (0.5, 10), (0.68, 9)):
        i = int(t0 * (len(cam_p) - 1))
        (x0, y0), (x1, y1) = cam_p[i], cam_p[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        dx, dy = (x1 - x0) / d, (y1 - y0) / d
        nx, ny = -dy, dx
        w = 11 + (6.5 - 11) * t0
        base = (x0 + nx * w * 0.7, y0 + ny * w * 0.7)
        meio = (base[0] + nx * comp * 0.6, base[1] + ny * comp * 0.6)
        ponta = (base[0] + (nx * 0.5 + dx * 0.85) * comp, base[1] + (ny * 0.5 + dy * 0.85) * comp)
        lamina(r, nuca, bezier(base, meio, ponta, 6), 2.2, GELO)

    # ---- a cabeça, baixa e serena, com a coroa de cristal
    k = 1.16
    O = (48.0, 23.0)
    ang = math.radians(152)
    fx, fy = math.cos(ang), math.sin(ang)
    ux, uy = -fy, fx

    def T(pts):
        return [(O[0] + (x * fx + y * ux) * k, O[1] + (x * fy + y * uy) * k) for x, y in pts]

    for base, ponta in (((5, 8), (-7, 24)), ((1, 6), (-13, 17))):
        lamina(r, r.peca('cristal', linha=GELO_LONGE[0], entre_si=True), T(bezier(base, ((base[0] + ponta[0]) / 2 + 1.5, (base[1] + ponta[1]) / 2 + 1), ponta, 6)), 2.4, GELO_LONGE)
    cranio = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    cp = pol(r, cranio, T([(-3, -3), (-3.5, 2), (0, 6), (6, 8), (11, 8.6), (16, 7.2), (22, 6.0), (27, 5.0), (31, 3.6), (33, 1.4),
                           (32.6, -1.6), (28, -3.2), (20, -4.4), (12, -5.0), (5, -5.8), (0, -5.2)]), ESCAMA[4])
    volume(r, cranio, cp, ESCAMA[1:8], raio=4, luz=LH)
    tinge(r, T([(1, 6.8), (6, 8), (11, 8.6), (16, 7), (22, 5.2), (28, 4), (32, 2.6), (30.6, 1.8), (22, 3.4), (16, 5),
                (11, 6.6), (5, 6.2)]), ESCAMA[6], [cranio])
    tinge(r, T([(12, -1.8), (28, -1.0), (33.5, -0.6), (33.5, -1.2), (28, -2.4), (20, -3.4), (12, -4.4)]), VENTRE[2], [cranio])
    risco(r, T([(12, -1.6), (20, -1.4), (28, -0.8), (33, -0.2)]), ESCAMA[0], [cranio])
    tinge(r, T([(9.6, 2.6), (12.6, 5.0), (17.6, 4.8), (16.8, 2.4), (12, 1.8)]), ESCAMA[2], [cranio])
    olho_p = r.peca('olho')
    olhos = pol(r, olho_p, T([(11, 3.0), (13.6, 4.0), (16.6, 3.8), (15.6, 2.6), (12.2, 2.4)]), OLHO[1])
    r.recolorir(set(poligono(T([(13.8, 3.2), (16.6, 3.8), (15.6, 2.6)]))), OLHO[2], so_de=[olho_p])
    risco(r, T([(10, 5.4), (13.6, 5.8), (17.6, 5.0)]), ESCAMA[1], [cranio])
    risco(r, T([(30.6, 1.6), (31.4, 1.4)]), ESCAMA[0], [cranio])
    for base, ponta, larg in (((6, 8), (-10, 21), 3.0), ((10, 8.4), (1, 23), 2.6), ((2, 6.6), (-15, 13), 2.6),
                              ((-1, 4), (-16, 5), 2.2), ((14, 7.4), (9.5, 13.4), 1.5), ((3, -4.6), (-10, -10), 2.2),
                              ((7, -5.4), (-3, -13), 1.8)):
        meio = ((base[0] + ponta[0]) / 2 + 1.2, (base[1] + ponta[1]) / 2 + 1.2)
        lamina(r, r.peca('cristal', linha=GELO[0], entre_si=True), T(bezier(base, meio, ponta, 6)), larg, GELO)
    r.sombra_projetada([pescoco], [cranio], 2, 2, lambda x, y, c: escuros(ESCAMA, VENTRE).get(c, c))

    # ---- a cauda, que dá a volta pela frente das patas e acaba num cristal
    cauda = r.peca('escama', linha=ESCAMA[0], entre_si=True, linha_mesmo=ESCAMA[2])
    cam_c = curva([(108, 96), (106, 104), (96, 108.5), (80, 110), (62, 110), (46, 109), (36, 106), (31, 100)], 6)
    tubo_pintado(r, cauda, cam_c, (6.4, 1.8), ESCAMA[1:8], luz=LH)
    ponta_c = r.peca('cristal', linha=GELO[0], entre_si=True)
    lamina(r, ponta_c, [(31.5, 101), (29, 92)], 2.6, GELO)
    espinhos = r.peca('cristal', linha=GELO[0], entre_si=True)
    for t0 in (0.25, 0.4, 0.55, 0.7, 0.82):
        i = int(t0 * (len(cam_c) - 1))
        (x0, y0), (x1, y1) = cam_c[i], cam_c[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        nx, ny = -(y1 - y0) / d, (x1 - x0) / d
        w = 6.4 + (1.8 - 6.4) * t0
        lado = -1 if ny * -1 < 0 else 1
        base = (x0 - nx * w * 0.6 * lado, y0 - ny * w * 0.6 * lado)
        lamina(r, espinhos, [base, (base[0] - nx * 5 * lado + (x1 - x0) / d * 2, base[1] - ny * 5 * lado)], 1.6, GELO)

    # ---- luz: o recorte da aurora do lado esquerdo, o brilho do olho e o hálito de gelo
    corpo = [osso, tronco, coxa, pe2, braco, antebraco, pe, pescoco, cranio, cauda]
    r.borda_de_luz(corpo, lambda x, y, c: GELO[4] if c in ESCAMA[4:] else GELO[3], lados=((-1, 0),))
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in ESCAMA else c], no_fundo=False, so_de=[cranio])
    rh = random.Random(8)
    for i in range(3):
        a_ = T([(33, 1.2 - i * 0.8)])[0]
        pts = [(a_[0] - j * 1.6, a_[1] + j * 0.9 + math.sin(j * 0.9 + i) * 1.2) for j in range(9 + i * 3)]
        for j, (x, y) in enumerate(pts):
            q = (int(x), int(y))
            if r.dentro(*q) and q not in r.dono and rh.random() < 0.8:
                r.f(q[0], q[1], mistura(r.fundo[q[1]][q[0]], 0xDDF6FF, 0.6 - j * 0.04))
    flocos(r, rnd, 34, (0, 0, 127, CHAO_Y - 2), [0x9CC8E8, 0xD6F0FF, 0xFFFFFF])
    # o reflexo no chão de gelo
    for y in range(CHAO_Y + 1, S):
        ys = 2 * CHAO_Y - y
        for x in range(S):
            if (x, y) in r.dono or ys < 0:
                continue
            src = r.cor.get((x, ys), r.fundo[ys][x])
            r.fundo[y][x] = mistura(src, CHAO[1], min(0.92, 0.5 + (y - CHAO_Y) * 0.035))
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- Ignavar, o Dragão do Fogo

def ignavar():
    """Ignavar, do Fogo: o mais velho, cansado e furioso; queimou as asas na Guerra do Céu e não voa mais.
    De lado, baixo e pesado, anda devagar no Coração do Vulcão com a cabeça perto do chão e encara o herói.
    Escamas de obsidiana com rachaduras de lava, placas tortas nas costas, um chifre inteiro, curvo como o de
    um carneiro, e o outro quebrado, uma cicatriz no olho e a boca entreaberta com o fogo que ele segura. Das
    asas sobraram os ossos e farrapos queimados, com brasas nas bordas. A luz vem de baixo, da lava: atrás,
    os pilares de basalto e um rio de lava; na frente, a lava que corre no chão, e as brasas que sobem."""
    r = Retrato(S, S)
    rnd = random.Random(29)
    CAVERNA = [0x050304, 0x0B0607, 0x140A0A, 0x1F0F0C, 0x2E140E, 0x431C10, 0x5E2812]
    BASALTO = [0x0A0708, 0x141011, 0x1F1819, 0x2C2122, 0x3C2B28]
    LAVA = [0x4A0A04, 0x8E1C06, 0xD23E0A, 0xF8781A, 0xFFB84A, 0xFFEC9C]
    OBS = [0x070506, 0x100B0C, 0x1A1214, 0x271A1A, 0x382320, 0x4E2E24, 0x6C3C28]
    CHIFRE = [0x140F0C, 0x2A1F17, 0x463424, 0x6A5034, 0x94744C]
    OLHO = [0xB0200A, 0xFFD040, 0xFFFBE0]
    BOCA = [0x3A0A04, 0x8E1C06, 0xF0601A, 0xFFC050, 0xFFF4C0]
    LF = (-0.55, 0.5, 0.5)  # a luz da lava, de baixo, à esquerda
    CHAO_Y = 104

    # ---- a caverna, mais clara embaixo, onde a lava ilumina
    r.fundo_por(lambda x, y: tom(CAVERNA, 0.05 + 0.6 * max(0.0, (y - 20) / 90) ** 1.4 + 0.12 * math.sin(x / 13.0) * (y / S), x, y))
    def brilho_atras(x, y):
        d = math.hypot((x - 82) * 0.8, (y - 46) * 1.2)
        return 0.32 * max(0.0, 1 - d / 58) ** 1.3

    r.fundo_por(lambda x, y: tom(CAVERNA, 0.05 + 0.6 * max(0.0, (y - 20) / 90) ** 1.4 + 0.12 * math.sin(x / 13.0) * (y / S)
                                 + brilho_atras(x, y), x, y))
    # a fumaça no teto
    rf = random.Random(6)
    for _ in range(9):
        cx, cy = rf.uniform(0, 128), rf.uniform(2, 26)
        for (x, y) in elipse(cx, cy, rf.uniform(10, 18), rf.uniform(4, 7)):
            if r.dentro(x, y) and bayer(x, y) < 0.55:
                r.f(x, y, mistura(r.fundo[y][x], 0x3A2A2E, 0.45))
    # o rio de lava lá atrás, no pé da parede
    for x in range(S):
        topo = 92 + 2.5 * math.sin(x / 11.0) + 1.5 * math.sin(x / 4.3)
        for y in range(int(topo), CHAO_Y + 1):
            v = 0.45 + 0.5 * (1 - (y - topo) / 12) + 0.15 * math.sin(x * 0.7 + y)
            r.f(x, y, tom(LAVA[1:6], v, x, y))
    halo(r, {(x, int(92 + 2.5 * math.sin(x / 11.0) + 1.5 * math.sin(x / 4.3))) for x in range(S)},
         [lambda x, y, c: mistura(c, LAVA[2], 0.5), lambda x, y, c: mistura(c, LAVA[1], 0.35),
          lambda x, y, c: mistura(c, LAVA[1], 0.2), lambda x, y, c: mistura(c, LAVA[0], 0.12)], na_figura=False)
    # os pilares de basalto, de lado e quebrados no alto
    for x0, x1, topo in ((0, 13, 30), (13, 22, 48), (104, 116, 40), (116, 128, 22)):
        for y in range(int(topo), CHAO_Y + 2):
            for x in range(x0, x1):
                borda = x - x0
                c = BASALTO[3] if borda < 2 else (BASALTO[1] if x > x1 - 3 else BASALTO[2])
                if y > 80:
                    c = mistura(c, LAVA[1], (y - 80) / 60)
                r.f(x, y, c)
        r.f_pixels(linha_grossa([(x0, topo + 2), (x0 + (x1 - x0) * 0.5, topo - 3), (x1 - 1, topo + 1)], 1.0), BASALTO[3])
        for x in range(x0, x1):
            r.f(x, int(topo) + 8 + (x - x0) % 3 * 0, BASALTO[1]) if (x - x0) % 4 == 0 else None
        r.f_pixels(linha_grossa([(x0, topo), (x0, CHAO_Y)], 1.0), mistura(BASALTO[4], LAVA[3], 0.35))
    # o chão de basalto e a lava que corre na frente
    for y in range(CHAO_Y, S):
        for x in range(S):
            r.f(x, y, tom(BASALTO[1:5], 0.55 - (y - CHAO_Y) / 40 + 0.2 * math.sin(x / 9.0 + y / 5.0), x, y))
    rio = [(-2, 128), (-2, 116), (14, 113), (30, 117), (44, 121), (60, 123), (78, 128)]
    rp = poligono(rio)
    r.f_pixels(rp, lambda x, y: tom(LAVA[2:6], 0.4 + 0.35 * math.sin(x / 5.0 + y / 2.0) + 0.25 * bayer(x, y), x, y))
    halo(r, rp, [lambda x, y, c: mistura(c, LAVA[2], 0.55), lambda x, y, c: mistura(c, LAVA[1], 0.35),
                 lambda x, y, c: mistura(c, LAVA[1], 0.18)], na_figura=False)


    # ---- as asas queimadas: os ossos e os farrapos, com brasa nas bordas
    def asa_queimada(osso, farrapo, ombro, cotovelo, pulso, pontas, rampa_o, rampa_f, rasgo):
        tubo_pintado(r, osso, curva([ombro, cotovelo, pulso], 5), (4.0, 2.6), rampa_o, luz=LF)
        for p in pontas:
            tubo_pintado(r, osso, [pulso, p], (2.0, 0.9), rampa_o, luz=LF)
        cantos = pontas + [ombro]
        for i in range(len(cantos) - 1):
            a_, b_ = cantos[i], cantos[i + 1]
            pts = [pulso, (pulso[0] + (a_[0] - pulso[0]) * rasgo[i], pulso[1] + (a_[1] - pulso[1]) * rasgo[i])]
            pts += [(pulso[0] + (b_[0] - pulso[0]) * rasgo[i] * 0.7, pulso[1] + (b_[1] - pulso[1]) * rasgo[i] * 0.7)]
            if i == len(cantos) - 2:
                pts = [pulso, pts[1], (ombro[0] + (pulso[0] - ombro[0]) * 0.35 + 3, ombro[1] + (pulso[1] - ombro[1]) * 0.35 + 2), cotovelo]
            pix = poligono(pts)
            # a borda rasgada: tira pedaços em zigue-zague da beira
            pix = {q for q in pix if (q[0] * 7 + q[1] * 13) % 11 > 1 or math.hypot(q[0] - pulso[0], q[1] - pulso[1]) < 8}
            novos = {q for q in pix if q not in r.dono}
            r.pintar(farrapo, novos, rampa_f[1] if i % 2 else rampa_f[2])
            borda = {q for q in novos if any((q[0] + dx, q[1] + dy) not in pix for dx, dy in ((1, 0), (0, 1), (-1, 0), (0, -1)))}
            r.recolorir(borda, LAVA[3], so_de=[farrapo])

    osso_l = r.peca('escama', linha=OBS[0], entre_si=True)
    far_l = r.peca('farrapo', linha=OBS[0])
    asa_queimada(osso_l, far_l, (68, 46), (58, 26), (66, 8), [(48, 2), (40, 14), (44, 30)], OBS[0:5], OBS[0:4], [0.8, 0.66, 0.72])
    osso = r.peca('escama', linha=OBS[0], entre_si=True)
    far = r.peca('farrapo', linha=OBS[0])
    asa_queimada(osso, far, (80, 46), (98, 22), (86, 6), [(108, 0), (120, 12), (122, 30)], OBS[1:7], OBS[1:5], [0.84, 0.72, 0.78])

    # ---- a perna de trás e a da frente do outro lado, na sombra
    longe = r.peca('escama', linha=OBS[0], entre_si=True)
    tubo_pintado(r, longe, curva([(74, 76), (70, 90), (74, 102)], 4), (6.0, 4.4), OBS[0:5], luz=LF)
    pe3 = r.peca('escama', linha=OBS[0], entre_si=True)
    unhas3 = r.peca('garra', linha=CHIFRE[0])
    pe_de_garras(r, pe3, unhas3, (73, 104), [(64, 106.5), (68, 107.5), (72.5, 108)], OBS[0:4], CHIFRE)

    # ---- o tronco, pesado, baixo
    tronco = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    tp = pol(r, tronco, fechada([(50, 62), (60, 48), (76, 42), (94, 46), (110, 52), (122, 60), (124, 76), (114, 90), (98, 96),
                                 (80, 97), (64, 92), (52, 80)]), OBS[3])
    volume(r, tronco, tp, OBS[0:7], raio=10, luz=LF)
    coxa = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    cxp = pol(r, coxa, fechada([(100, 60), (114, 58), (124, 66), (124, 84), (116, 96), (104, 96), (96, 86), (96, 70)]), OBS[3])
    volume(r, coxa, cxp, OBS[0:7], raio=8, luz=LF)
    canela = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    tubo_pintado(r, canela, curva([(112, 92), (118, 98), (117, 104)], 4), (5.2, 4.0), OBS[0:7], luz=LF)
    pe2 = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    unhas2 = r.peca('garra', linha=CHIFRE[0])
    pe_de_garras(r, pe2, unhas2, (116, 105), [(105, 107.5), (109.5, 108.5), (114.5, 109)], OBS[1:6], CHIFRE, raio=(2.8, 2.0))
    # a cauda, que sai pela direita
    cauda = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    tubo_pintado(r, cauda, curva([(118, 64), (126, 60), (132, 62)], 4), (7.0, 5.0), OBS[0:7], luz=LF)
    # as placas tortas das costas, com a lava acesa no pé de cada uma
    placas_c = r.peca('placa', linha=OBS[0], entre_si=True)
    costas = curva([(52, 52), (62, 44), (76, 40), (94, 44), (110, 50), (124, 58)], 6)
    for t0, alto in ((0.08, 7), (0.2, 10), (0.33, 12), (0.47, 11), (0.6, 10), (0.73, 8), (0.86, 6)):
        i = int(t0 * (len(costas) - 1))
        (x0, y0), (x1, y1) = costas[i], costas[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        dx, dy = (x1 - x0) / d, (y1 - y0) / d
        nx, ny = dy, -dx
        base = (x0 + nx * 1.5, y0 + ny * 1.5)
        ponta = (base[0] + nx * alto + dx * alto * 0.45, base[1] + ny * alto + dy * alto * 0.45)
        pix = pol(r, placas_c, [(base[0] - dx * 3.4, base[1] - dy * 3.4), ponta, (base[0] + dx * 3.0, base[1] + dy * 3.0)], OBS[3])
        r.recolorir({q for q in pix if (q[0] + 0.5 - base[0]) * -dx + (q[1] + 0.5 - base[1]) * -dy > 0}, OBS[5], so_de=[placas_c])
        r.recolorir({q for q in pix if math.hypot(q[0] + 0.5 - base[0], q[1] + 0.5 - base[1]) < 2.2}, LAVA[3], so_de=[placas_c])

    # ---- o pescoço grosso e curto, e a pata da frente, dobrada
    pescoco = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    cam_p = curva([(64, 60), (54, 62), (44, 68), (36, 74)], 6)
    tubo_pintado(r, pescoco, cam_p, (13, 9), OBS[0:7], luz=LF)
    ombro_p = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    op = pol(r, ombro_p, fechada([(56, 62), (66, 56), (74, 62), (74, 76), (68, 86), (58, 86), (52, 76)]), OBS[3])
    volume(r, ombro_p, op, OBS[0:7], raio=6, luz=LF)
    antebraco = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    tubo_pintado(r, antebraco, curva([(60, 82), (54, 92), (56, 102)], 4), (6.4, 4.8), OBS[0:7], luz=LF)
    pe = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    unhas = r.peca('garra', linha=CHIFRE[0])
    pe_de_garras(r, pe, unhas, (55, 104), [(43, 106.5), (47.5, 108), (52.5, 108.5)], OBS[1:6], CHIFRE, raio=(3.0, 2.2))
    esporas = r.peca('placa', linha=OBS[0], entre_si=True)
    for base, ponta in (((70, 80), (80, 84)), ((66, 86), (74, 92))):
        espinho(r, esporas, base, ponta, 2.0, OBS[1:7])

    # ---- a cabeça velha e pesada, perto do chão
    k = 1.08
    O = (40.0, 72.0)
    ang = math.radians(168)
    fx, fy = math.cos(ang), math.sin(ang)
    ux, uy = -fy, fx

    def T(pts):
        return [(O[0] + (x * fx + y * ux) * k, O[1] + (x * fy + y * uy) * k) for x, y in pts]

    # o chifre de lá, inteiro, curvo como o de um carneiro
    chifre_l = r.peca('chifre', linha=CHIFRE[0], entre_si=True)
    tubo_pintado(r, chifre_l, T(curva([(0, 8), (-4, 12), (-9, 12.4), (-12, 8.6), (-11.4, 3.6), (-8, 1.6)], 4)), (3.4, 1.2), CHIFRE[0:4], luz=LF)
    boca = r.peca('boca')
    pol(r, boca, T([(8, -1.4), (28, -1.8), (31, -1.4), (28, -6.8), (14, -4.6), (6, -3.2)]), BOCA[2])
    r.recolorir(set(poligono(T([(10, -2.0), (24, -2.6), (22, -4.8), (12, -3.8)]))), BOCA[4], so_de=[boca])
    r.recolorir(set(poligono(T([(8, -1.4), (11, -1.6), (10, -3.4), (6, -3.2)]))), BOCA[1], so_de=[boca])
    for x0 in (12, 15.5, 19, 22.5, 26):
        r.recolorir(linha_grossa(T([(x0, -1.4), (x0 + 0.6, -3.4)]), 1.0), CHIFRE[4], so_de=[boca])
    for x0 in (15, 20, 25):
        y0 = -3.2 - (x0 - 6) * 0.17
        r.recolorir(linha_grossa(T([(x0, y0 - 0.3), (x0 + 0.4, y0 + 1.6)]), 1.0), CHIFRE[3], so_de=[boca])
    mand = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    mp = pol(r, mand, T([(5, -3.4), (14, -4.4), (26, -6.6), (30, -8.2), (28, -10.8), (16, -11.8), (6, -11), (-1, -8)]), OBS[3])
    volume(r, mand, mp, OBS[0:7], raio=3, luz=LF)
    cranio = r.peca('escama', linha=OBS[0], entre_si=True, linha_mesmo=OBS[2])
    cp = pol(r, cranio, T([(-4, -4), (-4.5, 3), (-1, 8), (5, 10.6), (11, 10.6), (15, 8.4), (21, 7.4), (27, 6.8), (31, 5.4),
                           (33, 3), (33, -0.5), (28, -1.6), (20, -1.6), (12, -1.2), (6, -3), (0, -6)]), OBS[3])
    volume(r, cranio, cp, OBS[0:7], raio=4, luz=LF)
    tinge(r, T([(4, 6), (9, 8.6), (14, 7.2), (14, 4.6), (9, 4.0), (5, 4.2)]), OBS[1], [cranio])
    olho_p = r.peca('olho')
    olhos = pol(r, olho_p, T([(8.4, 5.0), (11, 6.8), (14.2, 6.4), (13.2, 4.4), (10, 4.0)]), OLHO[1])
    r.recolorir(set(poligono(T([(11, 5.2), (14.2, 6.4), (13.2, 4.4)]))), OLHO[2], so_de=[olho_p])
    # a cicatriz que corta o olho, e o sobrolho pesado
    risco(r, T([(7, 11.2), (10, 7.6), (12, 4.0), (13.4, 0.6)]), CHIFRE[2], [cranio])
    risco(r, T([(6, 8.4), (10, 9.0), (15.4, 8.0)]), OBS[6], [cranio])
    risco(r, T([(29.6, 3.6), (30.6, 3.4)]), LAVA[3], [cranio])
    # o chifre de cá, quebrado, e as esporas da bochecha
    chifre = r.peca('chifre', linha=CHIFRE[0], entre_si=True)
    tubo_pintado(r, chifre, T(curva([(4, 9), (0, 14), (-4, 17)], 4)), (4.2, 3.2), CHIFRE[0:5], luz=LF)
    toco = T([(-1.6, 20.6), (-3, 18.4), (-5, 20), (-5.6, 17.2), (-8, 17.4), (-6.2, 14.2), (-2.4, 14.6)])
    r.pintar(chifre, poligono(toco), CHIFRE[3])
    r.recolorir(set(poligono(T([(-3, 18.4), (-5, 20), (-5.6, 17.2), (-8, 17.4), (-6.2, 14.6)]))), CHIFRE[1], so_de=[chifre])
    for base, ponta, larg in (((1, -6), (-9, -12), 2.4), ((6, -9), (-2, -16), 2.2), ((14, -11), (10, -16.4), 1.8),
                              ((21, -10.6), (19, -15), 1.5), ((14, 9.6), (11, 14.4), 1.6)):
        espinho(r, r.peca('placa', linha=OBS[0], entre_si=True), T([base])[0], T([ponta])[0], larg, OBS[1:7])

    # ---- a lava nas rachaduras das escamas e a luz de baixo
    corpo = [osso, tronco, coxa, canela, pe2, cauda, pescoco, ombro_p, antebraco, pe, mand, cranio]
    rr = random.Random(13)
    regiao = r.de(tronco, coxa, pescoco, ombro_p, antebraco, cranio, mand, cauda, canela)
    sementes = []
    for _ in range(15):
        q = rr.choice(sorted(regiao))
        sementes.append((q[0] + 0.5, q[1] + 0.5, rr.uniform(0, 2 * math.pi)))
    fendas = rachaduras(sementes, regiao, rr, passos=(4, 8), ramo=0.12, jitter=0.45)
    quentes = [tronco, coxa, pescoco, ombro_p, antebraco, cranio, mand, cauda, canela]
    halo(r, fendas, [lambda x, y, c: mistura(c, LAVA[1], 0.3)], no_fundo=False, so_de=quentes)
    r.recolorir(fendas, LAVA[3], so_de=quentes)
    r.borda_de_luz(corpo + [chifre, chifre_l, placas_c, osso_l, far, far_l], lambda x, y, c: 0x5E2A26, lados=((0, -1), (1, 0)))
    r.borda_de_luz(corpo + [chifre, chifre_l], lambda x, y, c: LAVA[3] if c in OBS[3:] or c in CHIFRE[2:] else LAVA[2], lados=((0, 1), (-1, 0)))
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in OBS else c, lambda x, y, c: mistura(c, OLHO[0], 0.4) if c in OBS else c],
         no_fundo=False, so_de=[cranio])
    # a fumaça que sai do nariz e as brasas que sobem
    for i in range(2):
        a_ = T([(31, 3.6 - i)])[0]
        for j in range(12):
            q = (int(a_[0] - j * 1.2 + math.sin(j * 0.8 + i * 2) * 1.5), int(a_[1] - j * 1.4))
            if r.dentro(*q) and q not in r.dono:
                r.f(q[0], q[1], mistura(r.fundo[q[1]][q[0]], 0x6A5A5E, 0.55 - j * 0.035))
    particulas(r, rnd, 50, (0, 4, 127, CHAO_Y), [LAVA[2], LAVA[3], LAVA[4], LAVA[5]])
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- registro

DRAGOES = {
    'VOLTHERON': (voltheron, 'Voltheron, o Dragão da Tempestade'),
    'NERISSA': (nerissa, 'Nerissa, a Dragoa das Marés'),
    'HJALMIRA': (hjalmira, 'Hjalmira, a Dragoa do Gelo'),
    'IGNAVAR': (ignavar, 'Ignavar, o Dragão do Fogo'),
}


def imagem(nome):
    return compor(DRAGOES[nome][0]())


def olhos(nome):
    r = DRAGOES[nome][0]()
    return sorted(q for q in getattr(r, 'olhos', ()) if q in r.dono)


def figura_sem_fundo(nome):
    r = DRAGOES[nome][0]()
    img = compor(r)
    return {(x, y): img[y][x] for (x, y) in r.dono}


def imagem_pil(nome):
    from PIL import Image
    img = imagem(nome)
    im = Image.new('RGB', (S, S))
    im.putdata([rgb(c) for linha in img for c in linha])
    return im


# o elemento, onde mora e o que a prova testa
INFO = {
    'VOLTHERON': ('Tempestade', 'Montes de Ferro', 'testa a coragem'),
    'NERISSA': ('Marés', 'Costa das Gaivotas', 'testa a compaixão'),
    'HJALMIRA': ('Gelo', 'Tundra de Cristal', 'testa a verdade'),
    'IGNAVAR': ('Fogo', 'Terras de Cinza', 'testa a resistência'),
}


def folha_dragoes(caminho, zoom=4):
    """A ficha dos 4 Altos Dragões, lado a lado: o elemento e o lugar em cima, o nome e o que a prova
    testa embaixo."""
    from PIL import Image, ImageDraw, ImageFont
    pasta_f = '/usr/share/fonts/truetype/dejavu/'
    grande = ImageFont.truetype(pasta_f + 'DejaVuSans-Bold.ttf', 26)
    media = ImageFont.truetype(pasta_f + 'DejaVuSans-Bold.ttf', 19)
    pequena = ImageFont.truetype(pasta_f + 'DejaVuSans.ttf', 17)
    gap = 24
    lado = S * zoom
    larg = len(DRAGOES) * lado + (len(DRAGOES) + 1) * gap
    alt = gap + 30 + lado + 92 + gap
    folha = Image.new('RGB', (larg, alt), (30, 28, 36))
    d = ImageDraw.Draw(folha)
    texto = (240, 232, 222)
    apagado = (160, 152, 172)
    for i, nome in enumerate(DRAGOES):
        x0 = gap + i * (lado + gap)
        elemento, lugar, testa = INFO[nome]
        d.text((x0, gap), (elemento + ' · ' + lugar).upper(), font=media, fill=apagado)
        folha.paste(imagem_pil(nome).resize((lado, lado), Image.NEAREST), (x0, gap + 30))
        n, titulo = DRAGOES[nome][1].split(', ', 1)
        d.text((x0, gap + 30 + lado + 8), n, font=grande, fill=texto)
        d.text((x0, gap + 30 + lado + 42), titulo + ', ' + testa, font=pequena, fill=apagado)
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    folha.save(caminho)
    return caminho


def exportar(pasta, zoom=5):
    """Cada dragão em PNG, ampliado, para mostrar."""
    from PIL import Image
    os.makedirs(pasta, exist_ok=True)
    for nome in DRAGOES:
        imagem_pil(nome).resize((S * zoom, S * zoom), Image.NEAREST).save(os.path.join(pasta, nome.lower() + '.png'))


def previa(nomes=None, zoom=4, arq='dragoes.png'):
    from PIL import Image
    nomes = nomes or list(DRAGOES)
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
        print(os.path.abspath(folha_dragoes(os.path.join(raiz, 'dragoes.png'))))
    else:
        print(previa(sys.argv[1:] or None))
