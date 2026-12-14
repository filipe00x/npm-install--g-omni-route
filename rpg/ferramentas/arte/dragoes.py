"""Os 4 Altos Dragões em figuras de corpo inteiro 128x128, no mesmo estilo dos demônios (figuras.py): sem
contorno preto, cada peça escurece a própria borda, sombreado em chapadas com a luz de cima, à esquerda, e
a ficha clara atrás, com o disco do elemento. Dragão não é demônio: o elemento (o raio, a água, o gelo, o
fogo) pode brilhar à vontade.

Cada um tem a sua silhueta: Voltheron empinado, de asas abertas para cima; Nerissa, uma serpente do mar
que sobe das ondas, de barbatanas no lugar das asas; Hjalmira sentada como uma estátua, de asas de
cristal fechadas; Ignavar baixo e largo, agachado, com os tocos queimados das asas.

Rode na pasta rpg/:
  python3 ferramentas/arte/dragoes.py [NOMES]   gera a prévia em ferramentas/arte/previas
  python3 ferramentas/arte/dragoes.py --folha   gera cada dragão e a folha dos 4 em build/figuras
"""
import os, sys, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from anime import (Retrato, poligono, elipse, linha_grossa, bezier, tom, mistura, bayer, rgb, contar_cores,
                   tubo, normais_do_tubo, sombrear, halo, rachaduras, desenho, mecha)
from retratos import curva
from figuras import (S, LUZ, sim, esp, pol, tinge, risco, volume, tubo_pintado, espinho, borda_escura, escuros,
                     fundo_ficha, chao, particulas, disco, linguas, compor)


# ---------------------------------------------------------------- ajudas dos dragões

def um_tom(rampas):
    """Mapa de cada cor para a cor um passo mais escura da mesma rampa."""
    return escuros(*rampas)


def escamas(r, pix, escurece, pecas=None, w=5, h=3, claros=None):
    """Escamas em fileiras desencontradas: a borda de baixo de cada escama (um U) fica um tom mais escura.
    Com [claros], só onde a cor é uma delas (a sombra fica lisa)."""
    alvo = set()
    for (x, y) in pix:
        fila = y // h
        u = (x + (w // 2) * (fila % 2)) % w
        v = y % h
        if (v == h - 1 and 0 < u < w - 1) or (v == h - 2 and u in (0, w - 1)):
            if claros is None or r.cor.get((x, y)) in claros:
                alvo.add((x, y))
    r.recolorir(alvo, lambda x, y: escurece.get(r.cor[(x, y)], r.cor[(x, y)]), so_de=pecas)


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


def veias(r, pele, regiao, dedos, rnd, cor, por_dedo=3, passos=(4, 9)):
    """Veias finas que saem dos dedos para a pele da asa."""
    sementes = []
    for (a, b) in dedos:
        ang = math.atan2(b[1] - a[1], b[0] - a[0])
        for j in range(por_dedo):
            t = 0.25 + 0.6 * (j + rnd.random() * 0.5) / por_dedo
            x, y = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t
            sementes.append((x, y, ang + rnd.choice((-1, 1)) * rnd.uniform(0.9, 1.4)))
    pix = rachaduras(sementes, regiao, rnd, passos=passos, ramo=0.22, jitter=0.5)
    r.recolorir(pix, cor, so_de=[pele])
    return pix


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


def garras(r, peca, mao, pontas, rampa, largura=1.3):
    """Os dedos com as garras: cada uma sai da mão para a sua ponta."""
    for p in pontas:
        espinho(r, peca, mao, p, largura, rampa)


# ---------------------------------------------------------------- Voltheron, o Dragão da Tempestade

def voltheron():
    """Voltheron, da Tempestade: orgulhoso, barulhento e impaciente; respeita quem não foge. Empinado no topo
    do Pico da Tempestade, de asas abertas para cima, ruge para o céu e abre as garras para o herói.
    Escamas de ardósia azul, a pele das asas violeta com as veias acesas como raios, chifres em zigue-zague
    e a ponta da cauda em forma de raio. Atrás, a nuvem de tempestade, rachada por um raio; no chão, as
    pedras de ferro que chamam os raios."""
    r = Retrato(S, S)
    rnd = random.Random(7)
    FUNDO = [0xA9AEC2, 0xB8BCCE, 0xC7CBDA, 0xD6D9E4]
    NUVEM = [0x2A2E52, 0x363C68, 0x464F82, 0x5A649A]
    SIL = 0x969AB0
    ESCAMA = [0x0C0E20, 0x161A34, 0x20284C, 0x2E3A66, 0x40508A, 0x5A6CAA]
    VENTRE = [0x46486A, 0x62658A, 0x8689AC, 0xACAFCC, 0xD0D3E8]
    MEMBR = [0x20143A, 0x302052, 0x44306C, 0x5C468A, 0x765EA6]
    CHIFRE = [0x2A2E42, 0x4A5066, 0x767D96, 0xAAB1C6, 0xDCE1EC]
    ESPINHO = [0x161826, 0x2A2E44, 0x464C68, 0x727896, 0xA8AEC6]
    RAIO = [0xB89028, 0xF2D050, 0xFFF0A0, 0xFFFFFF]
    GARRA = [0x1C1C28, 0x3C3E50, 0x70728A, 0xB4B6CA, 0xE4E6F0]
    BOCA = [0x1A0A18, 0x3A1430, 0x6A2848, 0x9C4668]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 44, 38, NUVEM)
    # os raios que racham a nuvem, atrás dele
    rr = random.Random(3)
    brilho = set()
    # os raios caem nas pedras de ferro, dos dois lados
    for a, b, n in (((24, 62), (9, 101), 5), ((100, 50), (112.4, 70), 4)):
        pts = zigue(a, b, n, 3.0, rr)
        r.f_pixels(linha_grossa(pts, 2.2), RAIO[1])
        r.f_pixels(linha_grossa(pts, 0.8), RAIO[3])
        brilho |= linha_grossa(pts, 2.2)
    halo(r, brilho, [lambda x, y, c: mistura(c, RAIO[2], 0.45)], na_figura=False)
    chao(r, 123, 0x6C7084, 0x868A9E)
    for pts in ([(2, 123), (5, 104), (9, 100), (13, 106), (16, 123)],
                [(110, 123), (112, 108), (117, 99), (121, 103), (125, 123)],
                [(18, 123), (21, 114), (25, 116), (27, 123)]):
        r.f_pixels(poligono(pts), SIL)

    escurece = escuros(ESCAMA, VENTRE, MEMBR, CHIFRE, GARRA, ESPINHO)
    claros = set(ESCAMA[3:])

    # ---- as asas, abertas para cima, atrás de tudo
    osso = r.peca('escama', linha=ESCAMA[0])
    pele = r.peca('membrana', linha=MEMBR[0])
    pele_toda = set()
    dedos_todos = []
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        ombro, cotovelo, pulso = m([(52, 48), (40, 36), (31, 18)])
        pontas = m([(16, 1), (5, 12), (2, 28), (7, 44)])
        flanco = m([(47, 64)])[0]
        paineis = [MEMBR[3], MEMBR[2], MEMBR[3], MEMBR[2]] if lado == 1 else [MEMBR[2], MEMBR[1], MEMBR[2], MEMBR[1]]
        pix, dedos = asa(r, osso, pele, ombro, cotovelo, pulso, pontas, flanco, ESCAMA[1:6], paineis, k=0.3,
                         raio_braco=(3.0, 2.0), raio_dedo=(1.5, 0.6))
        pele_toda |= pix
        dedos_todos += dedos
        espinho(r, osso, (pulso[0], pulso[1] + 1), (pulso[0] + 4 * lado, pulso[1] - 8), 1.7, GARRA)
    # as veias acesas da pele das asas, em zigue-zague como raios
    rv = random.Random(11)
    for (a_, b_) in dedos_todos:
        ang = math.atan2(b_[1] - a_[1], b_[0] - a_[0])
        for t0, lado_v in ((0.4, 1), (0.68, -1)):
            x0, y0 = a_[0] + (b_[0] - a_[0]) * t0, a_[1] + (b_[1] - a_[1]) * t0
            ang_v = ang + lado_v * 0.9
            comp = rv.uniform(6, 9)
            fim = (x0 + math.cos(ang_v) * comp, y0 + math.sin(ang_v) * comp)
            veia = linha_grossa(zigue((x0, y0), fim, 3, 1.2, rv), 0.6) & (pele_toda - r.de(osso))
            r.recolorir(veia, RAIO[1], so_de=[pele])
            halo(r, veia, [lambda x, y, c: MEMBR[4] if c in MEMBR[1:4] else c], no_fundo=False, so_de=[pele])

    # ---- a cauda, que dá a volta por trás da perna e termina num raio
    cauda = r.peca('escama', linha=ESCAMA[0])
    caminho = curva([(70, 86), (82, 100), (96, 110), (110, 111), (119, 102), (120, 91), (116, 84)], 6)
    px = tubo_pintado(r, cauda, caminho, (6.5, 1.8), ESCAMA[0:5])
    escamas(r, {q for q in px if r.dono.get(q) == cauda.id}, escurece, [cauda], claros=claros)
    espinhos = r.peca('espinho', linha=ESPINHO[0])
    for t0 in (0.18, 0.34, 0.5, 0.64, 0.76):
        i = int(t0 * (len(caminho) - 1))
        (x0, y0), (x1, y1) = caminho[i], caminho[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        nx, ny = (y1 - y0) / d, -(x1 - x0) / d
        w = 6.5 + (1.8 - 6.5) * t0
        espinho(r, espinhos, (x0 + nx * w * 0.5, y0 + ny * w * 0.5), (x0 + nx * (w + 5.6), y0 + ny * (w + 5.6)), 1.8, ESPINHO)
    ponta = r.peca('chifre', linha=CHIFRE[0])
    raio_c = [(113, 88), (109, 80), (114, 80.6), (110.6, 69), (123, 82.6), (117.6, 82), (121, 89.6)]
    pol(r, ponta, raio_c, CHIFRE[3])
    tinge(r, [(115.4, 79), (123, 82.6), (117.6, 82), (121, 89.6), (116, 89)], CHIFRE[2], [ponta])
    nucleo = risco(r, [(113, 86), (115.4, 81.4), (113.4, 75)], RAIO[2], [ponta])

    # ---- as pernas de trás, arqueadas, agarradas na pedra
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        coxa = r.peca('escama', linha=ESCAMA[0])
        cp = pol(r, coxa, m([(56, 75), (46, 76), (38, 83), (34, 93), (36.6, 101.6), (44, 104), (52, 99), (56.6, 88)]), ESCAMA[3])
        volume(r, coxa, cp, ESCAMA[0:5], raio=4.4)
        escamas(r, cp, escurece, [coxa], claros=claros)
        canela = r.peca('escama', linha=ESCAMA[0])
        tubo_pintado(r, canela, curva(m([(39, 99), (40, 108), (44.4, 114)]), 4), (4.4, 3.0), ESCAMA[0:5])
        pe = r.peca('escama', linha=ESCAMA[0])
        unhas = r.peca('garra', linha=GARRA[0])
        pe_de_garras(r, pe, unhas, m([(44.6, 115.4)])[0], m([(37.6, 119.4), (43, 120.6), (49.6, 119.4)]),
                     ESCAMA[1:5], GARRA)
        joelho = r.peca('espinho', linha=ESPINHO[0])
        espinho(r, joelho, m([(36.4, 94)])[0], m([(29, 90)])[0], 2.0, ESPINHO)

    # ---- o tronco, de peito largo, com as placas do ventre
    tronco = r.peca('escama', linha=ESCAMA[0])
    tp = pol(r, tronco, sim([(64, 39), (56, 40), (48.6, 44.6), (45.6, 52), (46.4, 62), (49.6, 72), (53, 81), (57.4, 88), (64, 90)]), ESCAMA[3])
    volume(r, tronco, tp, ESCAMA[0:5], raio=6.0)
    escamas(r, tp, escurece, [tronco], claros=claros)
    barriga = r.peca('ventre', linha=VENTRE[0])
    bp = pol(r, barriga, sim([(64, 44), (59.6, 45), (56.6, 51), (56, 61), (56.8, 72), (58.8, 82), (64, 87.6)]), VENTRE[2])
    placas(r, barriga, bp, VENTRE[1:5], passo=4, raio=3.5)

    # ---- o pescoço, que sobe e vira a cabeça para o céu
    pescoco = r.peca('escama', linha=ESCAMA[0])
    caminho_p = curva([(64, 47), (65, 38), (66, 30), (64, 22)], 6)
    npx = tubo_pintado(r, pescoco, caminho_p, (8.8, 5.6), ESCAMA[0:5])
    escamas(r, set(npx) & r.de(pescoco), escurece, [pescoco], claros=claros)
    garganta = r.peca('ventre', linha=VENTRE[0])
    gp = {q for q, (t, s_, _, _) in npx.items() if 0.3 < s_ < 0.9 and r.dono.get(q) == pescoco.id}
    r.pintar(garganta, gp, VENTRE[1])
    placas(r, garganta, gp, VENTRE[0:4], passo=3, raio=1.6, fase=1)
    nuca = r.peca('espinho', linha=ESPINHO[0])
    for t0 in (0.12, 0.36, 0.6, 0.82):
        i = int(t0 * (len(caminho_p) - 1))
        x0, y0 = caminho_p[i]
        w = 8.8 + (5.6 - 8.8) * t0
        espinho(r, nuca, (x0 + w - 2.0, y0 + 1), (x0 + w + 5.0, y0 - 3.0), 2.0, ESPINHO)

    # ---- a cabeça de perfil, virada para a esquerda, rugindo para o céu
    K, HX, HY = 1.14, 62, 22
    def hd(pts):
        return escala(pts, HX, HY, K)
    boca = r.peca('boca', linha=None)
    pol(r, boca, hd([(37.4, 21.6), (44, 22.4), (52, 23.4), (59.4, 25.4), (52, 27), (45, 29.4), (40, 31.6)]), BOCA[1])
    tinge(r, hd([(44, 25.6), (52, 25.2), (58, 25.8), (50, 27.6), (44, 29)]), BOCA[3], [boca])
    risco(r, hd([(45, 26.4), (54, 25.8)]), BOCA[2], [boca])
    queixo = r.peca('escama', linha=ESCAMA[0])
    qp = pol(r, queixo, hd([(59.6, 25), (52, 26.6), (45, 29), (39.6, 31.4), (38.6, 33.4), (42, 34.4), (50, 33), (57, 31), (62.4, 28)]), ESCAMA[3])
    volume(r, queixo, qp, ESCAMA[1:5], raio=2.0)
    risco(r, hd([(41, 34), (49.6, 32.8), (56.4, 30.6)]), VENTRE[3], [queixo])
    cabeca = r.peca('escama', linha=ESCAMA[0])
    cab = hd([(68.6, 17), (64.6, 12.6), (58.6, 11.6), (52.4, 13), (46, 14.6), (40, 16), (36, 17.6), (35, 19.6),
              (37.4, 21.6), (44, 22.2), (52, 23.2), (59.6, 25), (66, 24.4), (69.4, 21)])
    hp = pol(r, cabeca, cab, ESCAMA[3])
    volume(r, cabeca, hp, ESCAMA[1:6], raio=3.0)
    escamas(r, {q for q in hp if q[0] > 52}, escurece, [cabeca], w=3, h=2, claros=claros)
    risco(r, hd([(37, 18.6), (46, 16), (52.6, 14.4)]), ESCAMA[5], [cabeca])
    tinge(r, hd([(51.6, 14.4), (59.4, 13.2), (60.4, 16.8), (53, 17.6)]), ESCAMA[1], [cabeca])
    olhos = set(pol(r, cabeca, hd([(53.4, 17.4), (58.8, 16.6), (58.2, 18.8), (54.2, 19.0)]), RAIO[1]))
    xs = sorted(olhos)
    r.recolorir(xs[len(xs) // 2:len(xs) // 2 + 2], RAIO[3], so_de=[cabeca])
    r.recolorir([min(olhos)], ESCAMA[0], so_de=[cabeca])
    r.recolorir([(int(x), int(y)) for x, y in hd([(38.4, 18.4), (39.4, 18.4)])], ESCAMA[0], so_de=[cabeca])
    dentes = r.peca('dente', linha=None)
    for x, alto in ((38.6, 3.4), (42, 2.0), (45.4, 2.4), (49, 2.0), (52.6, 2.8)):
        pol(r, dentes, hd([(x - 0.9, 22.2 + (x - 38) * 0.06), (x + 0.9, 22.4 + (x - 38) * 0.06), (x + 0.1, 22.4 + alto)]), GARRA[4])
    for x, alto in ((41.4, 3.2), (45, 2.2), (48.8, 2.2), (52.4, 2.0)):
        y = 31.6 - (x - 40) * 0.36
        pol(r, dentes, hd([(x - 0.9, y), (x + 0.9, y - 0.3), (x - 0.2, y - alto)]), GARRA[4])
    chifres = r.peca('chifre', linha=CHIFRE[0])
    for caminho_c, raio in ((hd([(60.6, 14), (66.6, 8.4), (64.8, 6.2), (71, 1.4), (70.4, -1)]), (3.0, 0.5)),
                            (hd([(65.6, 17), (71.6, 13.4), (70.4, 11), (77, 8.6), (79.4, 6)]), (2.6, 0.5))):
        cpx = tubo_pintado(r, chifres, caminho_c, lambda t, r0=raio[0], r1=raio[1]: r0 + (r1 - r0) * t, CHIFRE[1:5])
        r.recolorir({q for q, v in cpx.items() if v[0] > 0.8}, RAIO[2], so_de=[chifres])
    b_, p_ = hd([(41.6, 15.6), (41, 10.4)])
    espinho(r, chifres, b_, p_, 1.4, CHIFRE)
    for b_, p_ in ((( 67, 22), (77.6, 20.6)), ((66, 25), (75.4, 28.4)), ((63.6, 28.4), (69.4, 34))):
        b2, p2 = hd([b_, p_])
        espinho(r, nuca, b2, p2, 1.8, ESPINHO)

    # ---- os braços, para a frente, de garras abertas, com faíscas entre os dedos
    faiscas = set()
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        braco = r.peca('escama', linha=ESCAMA[0])
        tubo_pintado(r, braco, curva(m([(53, 49), (43, 57), (35.4, 67)]), 5), (5.6, 3.4), ESCAMA[0:5])
        mao = r.peca('escama', linha=ESCAMA[0])
        mp = pol(r, mao, elipse(*m([(34.4, 68.4)])[0], 3.4, 3.0), ESCAMA[3])
        volume(r, mao, mp, ESCAMA[1:5], raio=1.6)
        unhas = r.peca('garra', linha=GARRA[0])
        pontas_g = m([(27.4, 66.4), (27.6, 71.6), (30.4, 75.4), (35.4, 76.6)])
        garras(r, unhas, m([(33.6, 69)])[0], pontas_g, GARRA, largura=1.4)
        for a_, b_ in zip(pontas_g, pontas_g[1:]):
            faiscas |= linha_grossa(zigue(a_, b_, 3, 1.2, rr), 0.6)
    for (x, y) in faiscas:
        if (x, y) not in r.dono:
            r.f(x, y, RAIO[2])

    todas = [p_ for p_ in r.pecas if p_.material not in ('boca', 'dente')]
    borda_escura(r, todas, escurece)
    halo(r, olhos, [lambda x, y, c: RAIO[0] if c in ESCAMA[2:] else c], no_fundo=False, so_de=[cabeca])
    halo(r, nucleo, [lambda x, y, c: RAIO[1] if c in CHIFRE else c], no_fundo=False, so_de=[ponta])
    particulas(r, rnd, 46, (4, 2, 124, 118), [RAIO[1], RAIO[2], RAIO[3]])
    r.olhos = olhos
    return r


def barbatana(r, peca, raiz, pontas, rampa, k=0.22, raios=True):
    """Uma barbatana em leque: a pele entre a raiz e as pontas, recortada entre elas, e os raios (as
    varetas) da raiz até cada ponta. Os gomos alternam dois tons."""
    toda = set()
    for i in range(len(pontas) - 1):
        a, b = pontas[i], pontas[i + 1]
        pts = [raiz, a] + recorte(a, b, raiz, k)[1:-1] + [b]
        pix = poligono(pts)
        r.pintar(peca, pix, rampa[2] if i % 2 == 0 else rampa[1])
        toda |= pix
    if raios:
        for p in pontas:
            r.recolorir(linha_grossa([raiz, p], 0.7) & toda, rampa[0], so_de=[peca])
    return toda


def crista(r, peca, caminho, de, ate, lado, altura, rampa, ondas=7):
    """A crista de barbatana ao longo de um tubo (o caminho), de t=de a t=ate, do lado dado (1 ou -1):
    a pele sai da borda do tubo, ondulada, com um raio em cada onda."""
    n = len(caminho) - 1
    borda, topo = [], []
    passos = 24
    for j in range(passos + 1):
        t = de + (ate - de) * j / passos
        i = min(n - 1, int(t * n))
        (x0, y0), (x1, y1) = caminho[i], caminho[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        nx, ny = -(y1 - y0) / d * lado, (x1 - x0) / d * lado
        cx, cy = caminho[i]
        u = j / passos
        r0 = altura[0][0] + (altura[1][0] - altura[0][0]) * u
        h = (altura[0][1] + (altura[1][1] - altura[0][1]) * u) * (0.55 + 0.45 * abs(math.sin(u * ondas * math.pi)))
        borda.append((cx + nx * r0, cy + ny * r0))
        topo.append((cx + nx * (r0 + h), cy + ny * (r0 + h)))
    pix = poligono(borda + list(reversed(topo)))
    r.pintar(peca, pix, rampa[2])
    for j in range(0, passos + 1, 2):
        r.recolorir(linha_grossa([borda[j], topo[j]], 0.6) & pix, rampa[0], so_de=[peca])
    r.recolorir({q for q in pix if any((q[0] + dx, q[1] + dy) not in pix and (q[0] + dx, q[1] + dy) not in r.dono
                                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}, rampa[3], so_de=[peca])
    return pix


# ---------------------------------------------------------------- Nerissa, a Dragoa das Marés

def nerissa():
    """Nerissa, das Marés: calma, maternal e melancólica; fala como a maré, repetindo. Uma serpente do mar
    que sobe das ondas em S, de barbatanas no lugar das asas: a crista ao longo das costas, os leques do
    peito e as orelhas de barbatana, num azul fundo de mar. Escamas verde-mar, o ventre claro, uma pérola
    na testa e bigodes longos que boiam. Olha para baixo, para o herói, de olhos meio fechados. Atrás, a
    lua cheia sobre o mar; embaixo, as ondas, e bolhas subindo."""
    r = Retrato(S, S)
    rnd = random.Random(19)
    FUNDO = [0x9DBCC2, 0xAECAD0, 0xBFD8DC, 0xD0E4E6]
    LUA = [0xC8BC96, 0xDAD0AE, 0xE8E0C4, 0xF6F0DC]
    PEDRA = 0x86A4AC
    ESCAMA = [0x082022, 0x0E3236, 0x16484A, 0x206262, 0x2E7E7A, 0x449C94]
    VENTRE = [0x4C786A, 0x6C9884, 0x92BAA0, 0xBAD6BE, 0xDEEEDE]
    PELE = [0x162E5C, 0x203F7A, 0x2E5494, 0x4A72B0, 0x7C9ED0, 0xB8D2EE]
    PEROLA = [0x8E9AB2, 0xC8D2E2, 0xF2F6FC, 0xFFFFFF]
    AGUA = [0x184E5E, 0x246272, 0x33788A, 0x4C94A2, 0x8CC2CA, 0xEAF8F8]
    OLHO = [0xC09A30, 0xF0D070, 0xFFF4C0]

    fundo_ficha(r, FUNDO)
    disco(r, 70, 42, 35, LUA)
    # as pedras do mar no horizonte, dos dois lados
    for pts in ([(0, 108), (0, 90), (5, 84), (10, 86), (14, 96), (17, 108)],
                [(104, 108), (108, 94), (113, 86), (118, 88), (122, 80), (128, 84), (128, 108)]):
        r.f_pixels(poligono(pts), PEDRA)

    escurece = escuros(ESCAMA, VENTRE, PELE, PEROLA, AGUA)
    claros = set(ESCAMA[3:])

    # ---- o arco da cauda, à direita, que sai da água e termina num leque
    cauda = r.peca('escama', linha=ESCAMA[0])
    caminho_c = curva([(92, 126), (95, 108), (105, 98), (115, 100), (120, 92), (121, 80)], 6)
    cpx = tubo_pintado(r, cauda, caminho_c, (8.0, 2.4), ESCAMA[0:5])
    escamas(r, {q for q in cpx if r.dono.get(q) == cauda.id}, escurece, [cauda], claros=claros)
    fin_c = r.peca('pele', linha=PELE[0])
    barbatana(r, fin_c, (121, 83), [(108, 62), (115, 58), (123, 60), (128, 70)], PELE[1:])
    crista(r, fin_c, caminho_c, 0.16, 0.74, -1, ((7.2, 5.0), (3.2, 3.2)), PELE[1:], ondas=4)

    # ---- o corpo em S, da água até a cabeça
    corpo = r.peca('escama', linha=ESCAMA[0])
    caminho = curva([(64, 27), (76, 36), (83, 52), (77, 65), (61, 71), (45, 75), (33, 87), (27, 102), (25, 126)], 7)
    bpx = tubo_pintado(r, corpo, caminho, lambda t: 7.4 + 4.6 * t, ESCAMA[0:5])
    escamas(r, {q for q in bpx if r.dono.get(q) == corpo.id}, escurece, [corpo], claros=claros)
    ventre = r.peca('ventre', linha=VENTRE[0])
    vp = {q for q, (t, s_, _, _) in bpx.items() if s_ > 0.32 and r.dono.get(q) == corpo.id}
    r.pintar(ventre, vp, VENTRE[2])
    placas(r, ventre, vp, VENTRE[1:5], passo=3, raio=2.0)
    fins = r.peca('pele', linha=PELE[0])
    crista(r, fins, caminho, 0.05, 0.86, -1, ((7.4, 6.4), (11.4, 4.0)), PELE[1:], ondas=9)

    # ---- o leque do peito, aberto para a direita
    peito = r.peca('pele', linha=PELE[0])
    barbatana(r, peito, (84, 54), [(102, 30), (113, 36), (120, 48), (118, 61), (108, 70)], PELE[1:], k=0.24)
    tubo_pintado(r, peito, [(81, 54), (88, 52)], (2.6, 1.6), ESCAMA[2:6])

    # ---- a cabeça de perfil, virada para a esquerda, olhando para baixo
    K, HX, HY = 1.26, 68, 26
    def hd(pts):
        return escala(pts, HX, HY, K)
    orelha = r.peca('pele', linha=PELE[0])
    barbatana(r, orelha, hd([(67, 20)])[0], hd([(76, 5), (84, 8), (89, 16), (87, 25)]), PELE[1:], k=0.26)
    barbatana(r, orelha, hd([(63.4, 17)])[0], hd([(60.4, 5), (66, 3.4), (71.6, 6)]), PELE[1:], k=0.2)
    chifres = r.peca('perola', linha=PEROLA[0])
    for b_, p_ in (((60, 16), (70, 9)), ((64, 18), (75, 14))):
        b2, p2 = hd([b_, p_])
        espinho(r, chifres, b2, p2, 1.4, [PEROLA[0], PEROLA[0], PEROLA[1], PEROLA[2], PEROLA[3]])
    cabeca = r.peca('escama', linha=ESCAMA[0])
    cab = hd([(70, 22), (66, 16.6), (59, 14.6), (52, 15.6), (46, 19), (41.4, 23.4), (37.6, 27.4), (36.6, 30), (38.6, 31.6),
              (44, 31.6), (51, 31.2), (58, 30.4), (64, 29.6), (69.6, 27)])
    hp = pol(r, cabeca, cab, ESCAMA[3])
    volume(r, cabeca, hp, ESCAMA[1:6], raio=3.4)
    escamas(r, {q for q in hp if q[0] > 56}, escurece, [cabeca], w=3, h=2, claros=claros)
    risco(r, hd([(38, 27), (44, 22), (50, 18.4)]), ESCAMA[5], [cabeca])
    # a boca fechada, com um canto de sorriso triste, e o queixo claro
    risco(r, hd([(38.6, 30.4), (46, 29.6), (54, 29.4), (58.6, 28.2)]), ESCAMA[0], [cabeca])
    risco(r, hd([(39.6, 31.4), (52, 31), (60, 30)]), VENTRE[2], [cabeca], larg=1.6)
    risco(r, hd([(40, 31.6), (52, 31.4)]), VENTRE[3], [cabeca])
    narina = [(int(x), int(y)) for x, y in hd([(39.6, 26.8), (40.4, 26.8)])]
    r.recolorir(narina, ESCAMA[0], so_de=[cabeca])
    # a bochecha de barbatana
    bochecha = r.peca('pele', linha=PELE[0])
    barbatana(r, bochecha, hd([(60, 27)])[0], hd([(66, 33), (70, 31), (73, 27)]), PELE[1:], k=0.2, raios=False)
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
        r.recolorir({(x, y + 1) for (x, y) in espuma if (x * 7) % 5 < 2}, AGUA[4], so_de=[agua])

    todas = [p_ for p_ in r.pecas if p_.material not in ('agua', 'bigode')]
    borda_escura(r, todas, escurece)
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in ESCAMA[1:] else c], no_fundo=False, so_de=[cabeca])
    # as bolhas que sobem: anéis claros com um brilho
    rb = random.Random(5)
    for _ in range(26):
        x, y = rb.randint(4, 124), rb.randint(6, 104)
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
    """Hjalmira, do Gelo: fria, lógica e antiquíssima; guarda as lembranças do mundo no gelo. Sentada como
    uma estátua no Palácio de Gelo, de pescoço erguido e cabeça de frente, olha de cima para o herói. As
    asas de cristal ficam fechadas atrás dela como um manto; os chifres são uma coroa de gelo. Escamas
    branco-azuladas, o ventre prateado, os olhos de gelo aceso. A cauda dá a volta pela frente das patas.
    Atrás, o disco de gelo com o floco; no chão, os cristais e a neve."""
    r = Retrato(S, S)
    rnd = random.Random(23)
    FUNDO = [0xACBCCC, 0xBCCAD8, 0xCCD8E4, 0xDCE6EE]
    DISCO = [0x1C2C4C, 0x243A62, 0x304C7A, 0x426292]
    ESCAMA = [0x14243E, 0x203858, 0x30507A, 0x4A6E9A, 0x7092BC, 0xA6C2DE]
    VENTRE = [0x5C6A8C, 0x8290B0, 0xA8B4CE, 0xCCD6E8, 0xEEF2FA]
    GELO = [0x1E4A78, 0x2E6496, 0x4886B8, 0x70ACD6, 0xA6D2EE, 0xE2F6FF]
    GARRA = [0x2A3448, 0x4A5672, 0x7A88A6, 0xB4C2D8, 0xE8F0FA]
    OLHO = [0x3AA8C8, 0x8AE4F4, 0xE4FCFF]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 32, 30, DISCO)
    # o floco de neve no disco, de seis braços
    for k in range(6):
        a = math.pi / 6 + k * math.pi / 3
        fim = (64 + math.cos(a) * 26, 32 + math.sin(a) * 26)
        r.f_pixels(linha_grossa([(64, 32), fim], 1.2), 0x5C7CAA)
        for t in (0.5, 0.75):
            bx, by = 64 + math.cos(a) * 26 * t, 32 + math.sin(a) * 26 * t
            for da in (-0.7, 0.7):
                r.f_pixels(linha_grossa([(bx, by), (bx + math.cos(a + da) * 6, by + math.sin(a + da) * 6)], 1.0), 0x5C7CAA)
    chao(r, 123, 0x8C9CB2, 0xA8B6C8)
    # os cristais do chão, no fundo
    for base, alto, inc in ((6, 26, -2), (13, 16, 2), (118, 30, 2), (110, 18, -2), (20, 10, 1)):
        r.f_pixels(poligono([(base - 3, 123), (base + inc, 123 - alto), (base + 3, 123)]), 0xB8C8DA)
        r.f_pixels(linha_grossa([(base + inc * 0.4, 121), (base + inc * 0.9, 123 - alto * 0.8)], 0.6), 0xDCE8F2)

    escurece = escuros(ESCAMA, VENTRE, GELO, GARRA)
    claros = set(ESCAMA[3:])

    # ---- as asas fechadas: o braço sobe do ombro até a ponta, e a pele é um leque de pingentes de gelo
    asas = r.peca('gelo', linha=GELO[0])
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        braco_a = curva(m([(53, 54), (43, 38), (37, 18), (36, 6)]), 6)
        bases = [(0.92, (-16, 50), 4.0), (0.8, (-19, 62), 4.4), (0.66, (-18, 70), 4.6), (0.52, (-15, 72), 4.6),
                 (0.38, (-12, 68), 4.4), (0.24, (-8, 60), 4.0)]
        for k, (t, (dx, dy), w) in enumerate(bases):
            i = int(t * (len(braco_a) - 1))
            bx, by = braco_a[i]
            espinho(r, asas, (bx, by), (bx + dx * lado, by + dy), w, GELO[1:] if k % 2 == 0 else GELO[0:5])
        tubo_pintado(r, asas, braco_a, (3.4, 1.8), GELO[0:5])
        espinho(r, asas, m([(36.4, 9)])[0], m([(38, -2)])[0], 2.0, GELO[1:])
        for t in (0.35, 0.6):
            i = int(t * (len(braco_a) - 1))
            bx, by = braco_a[i]
            espinho(r, asas, (bx, by), (bx + 7 * lado, by - 5), 1.4, GELO[1:])

    # ---- a cauda, que dá a volta pela frente das patas
    cauda = r.peca('escama', linha=ESCAMA[0])
    caminho_c = curva([(92, 102), (104, 111), (98, 119.4), (80, 121.6), (60, 121.8), (42, 120.4), (30, 117)], 6)
    cpx = tubo_pintado(r, cauda, caminho_c, (6.4, 2.2), ESCAMA[1:6])
    escamas(r, {q for q in cpx if r.dono.get(q) == cauda.id}, escurece, [cauda], claros=claros)
    ponta = r.peca('gelo', linha=GELO[0])
    for b_, p_, w in (((31, 117), (18, 108), 3.0), ((31, 118), (16, 118), 2.4), ((32, 116), (26, 104), 2.0)):
        espinho(r, ponta, b_, p_, w, GELO[1:])

    # ---- as patas de trás, dobradas dos lados
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        anca = r.peca('escama', linha=ESCAMA[0])
        ap = pol(r, anca, m([(54, 78), (43, 77), (33, 84), (28, 96), (30.6, 107), (40, 112.6), (51, 110), (56, 98)]), ESCAMA[3])
        volume(r, anca, ap, ESCAMA[1:6], raio=6.0)
        escamas(r, ap, escurece, [anca], claros=claros)
        pe = r.peca('escama', linha=ESCAMA[0])
        unhas = r.peca('garra', linha=GARRA[0])
        pe_de_garras(r, pe, unhas, m([(35.4, 112.4)])[0], m([(29, 116), (33.6, 117.6), (39.6, 117)]), ESCAMA[2:6], GARRA,
                     raio=(2.4, 1.6))

    # ---- o tronco, de peito alto, com as placas do ventre
    tronco = r.peca('escama', linha=ESCAMA[0])
    tp = pol(r, tronco, sim([(64, 44), (55, 46), (48.6, 52), (46, 62), (47, 74), (51, 86), (57, 96), (64, 100)]), ESCAMA[3])
    volume(r, tronco, tp, ESCAMA[1:6], raio=6.0)
    escamas(r, tp, escurece, [tronco], claros=claros)
    barriga = r.peca('ventre', linha=VENTRE[0])
    bp = pol(r, barriga, sim([(64, 49), (59.6, 50), (57, 57), (56.6, 70), (57.6, 84), (60.2, 94), (64, 97)]), VENTRE[2])
    placas(r, barriga, bp, VENTRE[1:5], passo=4, raio=3.0)

    # ---- as patas da frente, retas, como as de uma estátua
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        braco = r.peca('escama', linha=ESCAMA[0])
        tubo_pintado(r, braco, curva(m([(52.6, 56), (49, 70), (50, 88), (51.4, 106)]), 5), (7.4, 4.6), ESCAMA[1:6])
        musculo = r.peca('escama', linha=ESCAMA[0])
        mp = pol(r, musculo, elipse(*m([(50.4, 62)])[0], 6.4, 8.0), ESCAMA[3])
        volume(r, musculo, mp, ESCAMA[1:6], raio=4.0)
        escamas(r, mp, escurece, [musculo], claros=claros)
        pe = r.peca('escama', linha=ESCAMA[0])
        unhas = r.peca('garra', linha=GARRA[0])
        pe_de_garras(r, pe, unhas, m([(51.4, 109)])[0], m([(46, 114), (50.6, 116), (56, 114.6)]), ESCAMA[2:6], GARRA,
                     raio=(2.6, 1.7))
        ombro = r.peca('gelo', linha=GELO[0])
        for b_, p_ in (((47, 56), (39, 50)), ((46, 62), (38, 60))):
            espinho(r, ombro, m([b_])[0], m([p_])[0], 2.0, GELO[1:])
        # o punho de cristais, no pulso
        for b_, p_ in (((47, 96), (40, 92)), ((47.4, 100), (40, 101)), ((56, 97), (61, 92))):
            espinho(r, ombro, m([b_])[0], m([p_])[0], 1.6, GELO[1:])

    # ---- o pescoço, erguido, com as placas da garganta na frente
    pescoco = r.peca('escama', linha=ESCAMA[0])
    caminho_p = [(64, 54), (64, 42), (64, 30)]
    npx = tubo_pintado(r, pescoco, caminho_p, (8.2, 6.0), ESCAMA[1:6])
    escamas(r, set(npx) & r.de(pescoco), escurece, [pescoco], claros=claros)
    garganta = r.peca('ventre', linha=VENTRE[0])
    gp = {q for q, (t, s_, _, _) in npx.items() if abs(s_) < 0.5 and r.dono.get(q) == pescoco.id}
    r.pintar(garganta, gp, VENTRE[2])
    placas(r, garganta, gp, VENTRE[1:5], passo=3, raio=1.6)
    gola = r.peca('gelo', linha=GELO[0])
    for b_, p_ in (((57, 49), (48, 43)), ((59, 45), (53, 37)), ((71, 49), (80, 43)), ((69, 45), (75, 37))):
        espinho(r, gola, b_, p_, 2.0, GELO[1:])

    # ---- a cabeça de frente, olhando de cima para o herói
    K, HX, HY = 1.22, 64, 24
    def hd(pts):
        return escala(pts, HX, HY, K)
    chifres = r.peca('gelo', linha=GELO[0])
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        tubo_pintado(r, chifres, curva(hd(m([(55, 18), (47, 15), (42, 8), (42, 1)])), 5), (3.0, 0.7), GELO[1:6])
    coroa = r.peca('gelo', linha=GELO[0])
    for b_, p_, w in (((64, 14), (64, 1), 2.6), ((60.4, 14.4), (56, 3), 2.0), ((67.6, 14.4), (72, 3), 2.0)):
        b2, p2 = hd([b_, p_])
        espinho(r, coroa, b2, p2, w, GELO[1:])
    cabeca = r.peca('escama', linha=ESCAMA[0])
    hp = pol(r, cabeca, hd(sim([(64, 13), (59, 13.6), (55, 16), (53.6, 20), (55, 24.4), (57.6, 28.4), (59.4, 32), (61, 34.4), (64, 35)])), ESCAMA[3])
    volume(r, cabeca, hp, ESCAMA[1:6], raio=3.4)
    tinge(r, hd(sim([(64, 26), (61, 27), (60, 31), (61.4, 34), (64, 34.6)])), ESCAMA[4], [cabeca])
    for x, y in hd([(61.6, 31.4), (66.4, 31.4)]):
        r.recolorir([(int(x), int(y))], ESCAMA[0], so_de=[cabeca])
    risco(r, hd([(60.4, 33.6), (64, 34.4), (67.6, 33.6)]), ESCAMA[1], [cabeca])
    risco(r, hd([(64, 14), (64, 24)]), ESCAMA[5], [cabeca])
    # as sobrancelhas pesadas e os olhos de gelo aceso
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        tinge(r, hd(m([(54.6, 17.6), (61.4, 19.6), (61.4, 21.4), (55.4, 21)])), ESCAMA[1], [cabeca])
    olho_e = {(54, 22), (55, 22), (56, 22), (57, 22), (58, 22), (55, 23), (56, 23), (57, 23)}
    olho_d = {(127 - x, y) for x, y in olho_e}
    olhos = olho_e | olho_d
    r.recolorir(olhos, OLHO[1], so_de=[cabeca])
    r.recolorir([(57, 22), (70, 22)], OLHO[2], so_de=[cabeca])
    for b_, p_ in (((54.6, 25), (47, 28)), ((56.4, 29), (50, 34))):
        for lado in (1, -1):
            m = (lambda pts: pts) if lado == 1 else esp
            b2, p2 = hd(m([b_, p_]))
            espinho(r, chifres, b2, p2, 1.4, GELO[1:])

    todas = [p_ for p_ in r.pecas if p_.material not in ('gelo',)]
    borda_escura(r, todas, escurece)
    # a geada: a borda de cima e da esquerda das escamas acende, branca
    r.borda_de_luz([p_ for p_ in r.pecas if p_.material == 'escama'], lambda x, y, c: ESCAMA[5] if c in ESCAMA[2:] else ESCAMA[4],
                   lados=((-1, 0), (0, -1)))
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in ESCAMA[2:] else c], no_fundo=False, so_de=[cabeca])
    flocos(r, rnd, 70, (2, 2, 125, 120), [0xEEF6FC, 0xFFFFFF, 0xD2E2F0])
    r.olhos = olhos
    return r


# ---------------------------------------------------------------- Ignavar, o Dragão do Fogo

def ignavar():
    """Ignavar, do Fogo: o mais velho, cansado e furioso; queimou as asas na Guerra do Céu e não voa mais.
    Agachado no Coração do Vulcão, baixo e largo, de ombros enormes e patas plantadas, encara o herói de
    cabeça baixa. Escamas de obsidiana com rachaduras de lava, um chifre inteiro e o outro quebrado, uma
    cicatriz no olho, a boca entreaberta com o fogo que ele segura. Das asas sobraram os ossos e farrapos
    queimados, com brasas nas bordas. Atrás, a fumaça do vulcão; no chão, a lava."""
    r = Retrato(S, S)
    rnd = random.Random(29)
    FUNDO = [0xB2AAA4, 0xC0B9B2, 0xCEC8C0, 0xDCD6CE]
    DISCO = [0xB4461A, 0xCC5E22, 0xE07C30, 0xF4A448]
    OSSO = [0x161010, 0x2A201E, 0x443632, 0x62504A, 0x84706A]
    ESCAMA = [0x080606, 0x141010, 0x201a1a, 0x2E2626, 0x423636, 0x5A4A46]
    VENTRE = [0x1A1110, 0x281A16, 0x38261E, 0x4A3226, 0x5E4030]
    LAVA = [0x6A1408, 0xB0300E, 0xE8601A, 0xFFA040, 0xFFE08A]
    CHIFRE = [0x2E2824, 0x4E4640, 0x786E66, 0xA69A8E, 0xD2C6B8]
    PELE = [0x1A1010, 0x2A1A18, 0x3E2824, 0x563830]
    GARRA = [0x1A1614, 0x38302C, 0x625650, 0x988A80, 0xCCC0B4]
    OLHO = [0xD0500E, 0xFF9A30, 0xFFE07A]

    fundo_ficha(r, FUNDO)
    disco(r, 64, 40, 37, DISCO)
    # o cone do vulcão no horizonte, escuro contra o disco, com a lava descendo
    cone = poligono([(14, 123), (40, 84), (52, 80), (76, 80), (88, 84), (114, 123)])
    r.f_pixels(cone, 0x6A5A54)
    for a_, b_ in (((50, 81), (40, 104)), ((74, 81), (86, 108)), ((62, 80), (60, 96))):
        r.f_pixels(linha_grossa(zigue(a_, b_, 4, 1.2, random.Random(8)), 0.8) & cone, LAVA[2])
    chao(r, 122, 0x5A504A, 0x6E645C)
    # a lava no chão rachado
    lava_chao = rachaduras([(4, 124, 0.1), (60, 125, 0.0), (120, 124, 3.1), (90, 126, 2.8), (30, 126, -0.2)],
                           {(x, y) for x in range(S) for y in range(123, S)}, random.Random(2), passos=(10, 22), ramo=0.3)
    r.f_pixels(lava_chao, LAVA[2])
    escurece = escuros(ESCAMA, VENTRE, CHIFRE, PELE, GARRA)
    claros = set(ESCAMA[3:])

    def magma(pecas, pix, sementes, semente_rnd, passos=(5, 10)):
        """Rachaduras de lava na pele de obsidiana, com o brilho em volta."""
        rc = rachaduras(sementes, pix, random.Random(semente_rnd), passos=passos, ramo=0.2, jitter=0.35)
        r.recolorir(rc, LAVA[1], so_de=pecas)
        r.recolorir({q for q in rc if rnd.random() < 0.45}, LAVA[2], so_de=pecas)
        r.recolorir({q for q in rc if rnd.random() < 0.12}, LAVA[3], so_de=pecas)
        return rc

    # ---- os tocos das asas: os ossos, e os farrapos queimados com brasas nas bordas
    asas = r.peca('pele', linha=PELE[0])
    ossos = r.peca('chifre', linha=CHIFRE[0])
    for lado, quebrada in ((1, False), (-1, True)):
        m = (lambda pts: pts) if lado == 1 else esp
        ombro, cotovelo, pulso = m([(42, 50), (32, 34), (26, 16)])
        pontas = m([(8, 8), (6, 26), (12, 40)]) if not quebrada else m([(14, 14), (10, 30)])
        farrapo = set()
        for a, b in zip([pulso] + pontas, pontas + [m([(30, 56)])[0]]):
            pts = [pulso, a] + recorte(a, b, pulso, 0.38)[1:-1] + [b]
            farrapo |= poligono(pts)
        rf = random.Random(5 + lado)
        for _ in range(9):
            x, y = rf.choice(sorted(farrapo))
            farrapo -= elipse(x + 0.5, y + 0.5, rf.uniform(1.5, 3.4), rf.uniform(1.2, 2.6))
        r.pintar(asas, farrapo, lambda x, y: PELE[2] if (x + y) % 7 else PELE[1])
        borda = {q for q in farrapo if any((q[0] + dx, q[1] + dy) not in farrapo for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
        r.recolorir({q for q in borda if rnd.random() < 0.45}, LAVA[1], so_de=[asas])
        r.recolorir({q for q in borda if rnd.random() < 0.15}, LAVA[3], so_de=[asas])
        tubo_pintado(r, ossos, curva([ombro, cotovelo, pulso], 5), (3.6, 2.4), OSSO)
        for p in pontas:
            opx = tubo_pintado(r, ossos, [pulso, p], (1.8, 1.0), OSSO)
            r.recolorir({q for q, v in opx.items() if v[0] > 0.86}, LAVA[2], so_de=[ossos])
        espinho(r, ossos, (pulso[0], pulso[1] + 1), (pulso[0] + 5 * lado, pulso[1] - 8), 2.0, OSSO)

    # ---- as ancas, atrás das patas da frente, e a cauda que vem pela direita
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        anca = r.peca('escama', linha=ESCAMA[0])
        ap = pol(r, anca, elipse(*m([(22, 98)])[0], 13, 12), ESCAMA[3])
        volume(r, anca, ap, ESCAMA[1:6], raio=5.0)
        escamas(r, ap, escurece, [anca], claros=claros)
        magma([anca], ap, [(m([(16, 92)])[0][0], 92, 0.6), (m([(26, 104)])[0][0], 104, -1.0)], 40 + lado)
    cauda = r.peca('escama', linha=ESCAMA[0])
    caminho_c = curva([(110, 104), (121, 112), (116, 120.6), (98, 122.4), (80, 121.6)], 6)
    cpx = tubo_pintado(r, cauda, caminho_c, (7.4, 2.8), ESCAMA[1:6])
    escamas(r, {q for q in cpx if r.dono.get(q) == cauda.id}, escurece, [cauda], claros=claros)
    espinhos = r.peca('chifre', linha=CHIFRE[0])
    for t0 in (0.15, 0.32, 0.5, 0.68, 0.84):
        i = int(t0 * (len(caminho_c) - 1))
        (x0, y0), (x1, y1) = caminho_c[i], caminho_c[i + 1]
        d = math.hypot(x1 - x0, y1 - y0) or 1
        nx, ny = -(y1 - y0) / d, (x1 - x0) / d
        w = 7.4 + (2.8 - 7.4) * t0
        espinho(r, espinhos, (x0 - nx * w * 0.5, y0 - ny * w * 0.5), (x0 - nx * (w + 4), y0 - ny * (w + 4)), 1.8, CHIFRE)

    # ---- o tronco atrás da cabeça, com as placas do peito
    tronco = r.peca('escama', linha=ESCAMA[0])
    tp = pol(r, tronco, sim([(64, 52), (52, 54), (44, 62), (43, 76), (47, 90), (54, 100), (64, 104)]), ESCAMA[3])
    volume(r, tronco, tp, ESCAMA[1:6], raio=6.0)
    peito = r.peca('ventre', linha=VENTRE[0])
    pp = pol(r, peito, sim([(64, 66), (58, 67), (55, 74), (55.6, 86), (59, 96), (64, 99)]), VENTRE[2])
    placas(r, peito, pp, VENTRE[1:5], passo=4, raio=3.0)
    r.recolorir({q for q in pp if q[1] % 4 == 0 and rnd.random() < 0.6}, LAVA[1], so_de=[peito])

    # ---- as patas da frente, enormes, plantadas de lado
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        pata = r.peca('escama', linha=ESCAMA[0])
        tubo_pintado(r, pata, curva(m([(42, 62), (32, 78), (30, 96), (32, 108)]), 5), (9.6, 6.4), ESCAMA[0:5])
        ombro = r.peca('escama', linha=ESCAMA[0])
        op = pol(r, ombro, m([(52, 52), (40, 50), (30, 56), (26, 66), (30, 76), (40, 78), (48, 70)]), ESCAMA[3])
        volume(r, ombro, op, ESCAMA[1:6], raio=6.0)
        escamas(r, op, escurece, [ombro], claros=claros)
        magma([ombro, pata], op | r.de(pata), [(m([(32, 60)])[0][0], 60, 1.2), (m([(30, 84)])[0][0], 84, 1.6),
                                                 (m([(34, 98)])[0][0], 98, 1.4)], 60 + lado, passos=(6, 12))
        for b_, p_ in (((34, 56), (24, 48)), ((30, 64), (19, 60))):
            espinho(r, espinhos, m([b_])[0], m([p_])[0], 2.4, CHIFRE)
        pe = r.peca('escama', linha=ESCAMA[0])
        unhas = r.peca('garra', linha=GARRA[0])
        pe_de_garras(r, pe, unhas, m([(32, 111)])[0], m([(23.6, 115.4), (28.6, 117.6), (35, 117.6), (40, 115)]), ESCAMA[1:5],
                     GARRA, raio=(3.0, 2.0))

    # ---- a cabeça baixa e pesada, de frente, de focinho comprido
    queixo = r.peca('escama', linha=ESCAMA[0])
    qp = pol(r, queixo, sim([(64, 63), (58, 62), (55.6, 65), (58.4, 70), (64, 71.6)]), ESCAMA[3])
    volume(r, queixo, qp, ESCAMA[1:5], raio=2.4)
    boca = r.peca('lava', linha=None)
    fogo = pol(r, boca, sim([(64, 65), (59.4, 63.6), (57.6, 65.4), (60, 68), (64, 69)]), LAVA[2])
    r.recolorir({q for q in fogo if abs(q[0] - 63.5) < 3.4 and 65 <= q[1] <= 67}, LAVA[3], so_de=[boca])
    r.recolorir({q for q in fogo if abs(q[0] - 63.5) < 1.6 and q[1] == 66}, LAVA[4], so_de=[boca])
    cabeca = r.peca('escama', linha=ESCAMA[0])
    hp = pol(r, cabeca, sim([(64, 31), (57, 32), (51, 35.6), (47.4, 40.6), (48.2, 46), (51.4, 51), (54.6, 56), (57.4, 61), (59.4, 65), (64, 66.4)]), ESCAMA[3])
    volume(r, cabeca, hp, ESCAMA[1:6], raio=4.0)
    escamas(r, hp, escurece, [cabeca], w=4, h=3, claros=claros)
    # o focinho, as narinas que fumegam, as presas
    tinge(r, sim([(64, 48), (61, 49), (59.6, 56), (60.6, 63), (64, 65.4)]), ESCAMA[4], [cabeca])
    risco(r, [(64, 34), (64, 48)], ESCAMA[4], [cabeca])
    for q in ((61, 61), (62, 61), (65, 61), (66, 61)):
        r.recolorir([q], ESCAMA[0], so_de=[cabeca])
    r.recolorir([(61, 62), (66, 62)], LAVA[1], so_de=[cabeca])
    dentes = r.peca('dente', linha=None)
    for x, alto in ((59.4, 4.6), (61.6, 1.8), (66.4, 1.8), (68.6, 4.6)):
        y = 64.4 - abs(x - 64) * 0.1
        pol(r, dentes, [(x - 1.0, y), (x + 1.0, y), (x + (0.3 if x < 64 else -0.3), y + alto)], CHIFRE[4])
    for raiz, ponta, fase in (((60, 60), (49, 44), 0.5), ((67, 60), (79, 44), 2.6)):
        pts = []
        for i in range(13):
            t = i / 12
            o = math.sin(t * math.pi * 2.0 + fase) * 2.0 * t
            pts.append((raiz[0] + (ponta[0] - raiz[0]) * t + o, raiz[1] + (ponta[1] - raiz[1]) * t))
        for (x, y), (t, s_, _, _) in tubo(pts, lambda t: 1.6 * (1 - t) + 0.4).items():
            if t > 0.35 and (x, y) not in r.dono:
                r.f(x, y, 0x8C827C if abs(s_) > 0.4 else 0xA49A94)
    # as sobrancelhas pesadas, os olhos meio fechados em brasa e a cicatriz no olho esquerdo
    for lado in (1, -1):
        m = (lambda pts: pts) if lado == 1 else esp
        tinge(r, m([(48, 39.6), (60, 42.6), (60, 45), (49.4, 44)]), ESCAMA[0], [cabeca])
    olho_e = {(51, 43), (52, 43), (53, 44), (54, 44), (55, 44), (56, 45), (57, 45), (52, 44), (53, 45), (54, 45), (55, 45), (56, 46)}
    olho_d = {(127 - x, y) for x, y in olho_e}
    olhos = olho_e | olho_d
    r.recolorir(olhos, OLHO[1], so_de=[cabeca])
    r.recolorir([(55, 44), (72, 44)], OLHO[2], so_de=[cabeca])
    r.recolorir([(53, 45), (74, 45)], OLHO[0], so_de=[cabeca])
    cicatriz = linha_grossa([(55, 35), (53, 43), (55.4, 48), (54, 55)], 0.6)
    r.recolorir(cicatriz - olhos, CHIFRE[2], so_de=[cabeca])
    # os chifres: o da esquerda inteiro, o da direita quebrado
    chifres = r.peca('chifre', linha=CHIFRE[0])
    cp1 = tubo_pintado(r, chifres, curva([(52, 39), (42, 36), (33, 30), (28, 20), (30, 11)], 6), (4.6, 0.7), CHIFRE[0:5])
    cp2 = tubo_pintado(r, chifres, curva([(76, 39), (86, 36), (93, 31.4)], 6), (4.6, 3.0), CHIFRE[0:5])
    for cp in (cp1, cp2):
        r.recolorir({q for q, v in cp.items() if (v[0] * 14) % 1 < 0.14 and v[0] < 0.85}, CHIFRE[0], so_de=[chifres])
    quebra = pol(r, chifres, [(91, 27.4), (95.6, 29), (96.4, 33.6), (92.4, 35), (93.6, 31.6)], CHIFRE[4])
    r.recolorir({(93, 31), (94, 32)}, CHIFRE[2], so_de=[chifres])
    for b_, p_ in (((48.4, 47), (39, 49)), ((51.6, 52), (43, 57)), ((79.6, 47), (89, 49)), ((76.4, 52), (85, 57))):
        espinho(r, espinhos, b_, p_, 1.8, CHIFRE)

    todas = [p_ for p_ in r.pecas if p_.material not in ('lava', 'dente', 'fumaca')]
    borda_escura(r, todas, escurece)
    halo(r, olhos, [lambda x, y, c: OLHO[0] if c in ESCAMA[1:] else c], no_fundo=False, so_de=[cabeca])
    halo(r, fogo, [lambda x, y, c: LAVA[1] if c in ESCAMA[1:] or c in CHIFRE else c], no_fundo=False, so_de=[cabeca, queixo, dentes])
    particulas(r, rnd, 50, (2, 2, 125, 118), [LAVA[2], LAVA[3], LAVA[4]])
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
