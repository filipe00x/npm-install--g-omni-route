"""Retratos 64x64 dos personagens da história, em estilo anime, para as caixas de diálogo.

Cada retrato é montado com as peças de anime.py: o fundo é o lugar do personagem, e a figura vem por
cima, em chapadas, com o traço colorido de cada material e um contorno escuro por fora. O volume
das formas grandes (manto, pelo, chifre, cajado) vem de anime.inflar e anime.tubo, sombreado em
chapadas pela luz; os detalhes do rosto são desenhados pixel a pixel.

No relógio, o retrato aparece num arco: os cantos de cima são cortados por um semicírculo de raio
32. Por isso nada importante fica nos cantos de cima.

Rode na pasta rpg/:  python3 ferramentas/arte/retratos.py [NOMES]   (gera a prévia em ferramentas/arte/previas)
"""
import os, sys, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from anime import (W, H, Retrato, poligono, elipse, mecha, mecha_sombreada, linha_grossa, desenho,
                   degrade_vertical, raios, tom, mistura, bayer, rgb, contar_cores, tubo, normais_do_tubo,
                   inflar, sombrear, halo, rachaduras, unitario, espelhar_x)

CONTORNO = 0x140E1C


def curva(pts, n=8):
    """Uma curva suave (Catmull-Rom) que passa por todos os pontos dados."""
    p = [pts[0]] + list(pts) + [pts[-1]]
    saida = []
    for i in range(1, len(p) - 2):
        p0, p1, p2, p3 = p[i - 1], p[i], p[i + 1], p[i + 2]
        for k in range(n):
            t = k / n
            t2, t3 = t * t, t * t * t
            saida.append(tuple(0.5 * (2 * p1[j] + (-p0[j] + p2[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t2
                                      + (-p0[j] + 3 * p1[j] - 3 * p2[j] + p3[j]) * t3) for j in (0, 1)))
    saida.append(tuple(pts[-1]))
    return saida


def simetrico(metade, eixo=32):
    """Polígono simétrico a partir da metade esquerda, do ponto de cima no eixo ao ponto de baixo
    no eixo."""
    return list(metade) + list(reversed(espelhar_x(metade, eixo)))[1:-1]


def apagar(r, pixels):
    for xy in pixels:
        r.cor.pop(xy, None)
        r.dono.pop(xy, None)


def um_acima(rampa):
    """Para f_pixels: a cor do fundo um passo acima na rampa (riscos de vento, brilhos)."""
    def f(r, x, y):
        c = r.fundo[y][x]
        return rampa[min(len(rampa) - 1, rampa.index(c) + 1)] if c in rampa else c
    return f


# ---------------------------------------------------------------- Piaro


def piaro():
    """Piaro, o mestre. Setenta anos e ainda uma muralha: o rosto duro, de queixo largo, a barba
    por fazer, os olhos estreitos de quem mede o adversário de cima, o sorriso de canto e o cabelo
    branco espetado para trás pelo vento. Uma cicatriz desce da testa ao rosto e fechou o olho
    esquerdo para sempre; outras marcam o rosto e o peito. Um talo de trigo no canto da boca. O
    sobretudo escuro jogado nos ombros, a camisa aberta e, apoiado no ombro e atravessado atrás da
    cabeça, o cabo da lança que ele largou há 45 anos, sem a ponta. Atrás, o morro ao anoitecer."""
    r = Retrato()
    CEU = [0x0B0D22, 0x171A3E, 0x2A2452, 0x482C58, 0x763852, 0xB25246, 0xE88A48]

    def ceu(x, y):
        quente = max(0.0, 1 - math.hypot(x - 60, y - 70) / 50)
        return tom(CEU, 0.05 + (y / 63) * 0.4 + quente * 0.62, x, y)
    r.fundo_por(ceu)
    for x, y in [(6, 31), (10, 39), (3, 45), (16, 5), (50, 6), (55, 30), (59, 39), (8, 22)]:
        r.f(x, y, 0xD8D4F4)
    r.f_pixels(elipse(12, 14, 4.4, 4.4) - elipse(13.9, 12.8, 3.9, 3.9), 0xF6F0DA)
    vento = um_acima(CEU)
    for a, b in [((0, 36), (7, 33.8)), ((2, 50), (9, 47.8)), ((49, 22), (56, 20.4)), ((54, 37), (61, 35.4))]:
        r.f_pixels(linha_grossa([a, b], 1.0), lambda x, y: vento(r, x, y))

    PELE_L = 0x3A1814
    PELE = [0x5E2C24, 0x8C4C3A, 0xBA7A5A, 0xDCA07A, 0xF2C6A0]
    CICATRIZ, CICATRIZ_ESC = 0xE8B4A0, 0x6E342C
    CAB_L = 0x2A2C44
    CAB = [0x56587A, 0x888AAA, 0xBABCD0, 0xE2E0E8, 0xFFFAF0]
    SOB = [0x4E5070, 0x8E90AA]
    BARBA = [0x6E5E5E, 0xA49896, 0xC6BCBA]
    CASACO_L = 0x06060E
    CASACO = [0x121328, 0x1D1F40, 0x2C3056, 0x444A70, 0x626A90]
    FORRO = [0x52141A, 0x84282C]
    CAMISA_L = 0x443830
    CAMISA = [0x887C6E, 0xB2A694, 0xD6CCBA, 0xEEE6D6]
    MADEIRA_L = 0x160C08
    MADEIRA = [0x2E1A12, 0x4E301E, 0x74482A, 0x9C6A3E]
    FERRO = [0x34344A, 0x6A6A84, 0xB0B0C6]
    PANO = [0x6E1A1C, 0xA8342E]
    TRIGO = [0xA8782A, 0xE8C060]
    QUENTE = [0xF2A070, 0xC86A50]
    OLHO_L = 0x180E0E

    # ---- o cabo da lança, apoiado no ombro de cá e atravessado atrás da cabeça
    cabo_px = tubo([(62, 56.2), (2, 18.8)], (1.8, 1.6))
    cabo = r.peca('madeira', linha=MADEIRA_L)
    r.pintar(cabo, cabo_px, MADEIRA[2])
    sombrear(r, normais_do_tubo(cabo_px), MADEIRA, (0.2, 0.45, 0.8), so_de=[cabo])
    for (x, y), (t, s, nx, ny) in cabo_px.items():
        if (x, y) not in r.cor:
            continue
        if any(abs(t - c) < 0.009 for c in (0.86, 0.9)) or t > 0.975:
            r.cor[(x, y)] = FERRO[2] if s > 0.3 else FERRO[1] if s > -0.4 else FERRO[0]
        elif 0.11 < t < 0.21:
            listra = int(t * 70 * 0.8 - s * 1.5) % 2
            r.cor[(x, y)] = PANO[1] if (listra == 0 and s > -0.35) else PANO[0]
        elif t < 0.11 and s < -0.5:
            r.cor[(x, y)] = QUENTE[1]
    cores_do_cabo = {xy: r.cor[xy] for xy in cabo_px if xy in r.cor}

    # ---- o sobretudo jogado nos ombros, a gola em pé com o forro vermelho
    casaco = r.peca('casaco', linha=CASACO_L, entre_si=True, linha_mesmo=CASACO[0])
    ombros = poligono([(-1, 65), (-1, 55.4), (5, 51.6), (13, 49.6), (21, 48.4), (25.6, 47.6), (37.6, 47.4),
                       (42, 48.0), (49, 48.8), (57, 51.0), (65, 55.2), (65, 65)])
    r.pintar(casaco, ombros, CASACO[2])
    sombrear(r, inflar(ombros, 7.0), CASACO, (0.2, 0.47, 0.7, 0.86), so_de=[casaco])
    for a, b, c in [((8, 53), (6.6, 58.6), (6.2, 64)), ((16, 51), (15.6, 57.6), (16.8, 64)),
                    ((47, 50.6), (48.4, 57), (48.2, 64)), ((56, 53), (58.2, 58.4), (59.2, 64))]:
        dobra = linha_grossa(curva([a, b, c], 4), 1.0)
        r.recolorir({(x - 1, y) for x, y in dobra} - dobra, CASACO[3], so_de=[casaco])
        r.recolorir(dobra, CASACO[1], so_de=[casaco])
    frente_cabo = r.peca('madeira', linha=MADEIRA_L)
    r.pintar(frente_cabo, [xy for xy in cores_do_cabo if cabo_px[xy][0] < 0.26], lambda x, y: cores_do_cabo[(x, y)])
    gola = r.peca('casaco', linha=CASACO_L, entre_si=True, linha_mesmo=CASACO[0])
    r.pintar(gola, poligono([(25.8, 47.8), (22.2, 43.4), (19.8, 45.0), (20.8, 49.0)]), CASACO[3])
    r.pintar(gola, poligono([(37.4, 47.6), (41.0, 42.8), (44.0, 44.2), (42.6, 49.0)]), CASACO[2])
    r.recolorir(poligono([(25.8, 47.8), (22.2, 43.4), (21.6, 44.0), (24.4, 48.2)]), FORRO[1], so_de=[gola])
    r.recolorir(poligono([(37.4, 47.6), (41.0, 42.8), (41.8, 43.2), (39.0, 48.2)]), FORRO[0], so_de=[gola])

    # ---- a camisa aberta e o peito largo, marcado de cicatrizes
    camisa = r.peca('camisa', linha=CAMISA_L, entre_si=True, linha_mesmo=CAMISA[1])
    abertura = poligono([(25.4, 47.6), (37.6, 47.4), (41.0, 65), (21.6, 65)])
    r.pintar(camisa, abertura, CAMISA[2])
    sombrear(r, inflar(abertura, 3.0), CAMISA, (0.2, 0.45, 0.75), so_de=[camisa])
    r.recolorir(poligono([(33, 54), (37.6, 47.4), (41.0, 65), (35, 65)]), CAMISA[1], so_de=[camisa])
    peito = r.peca('pele', linha=PELE_L, entre_si=True)
    r.pintar(peito, poligono([(27.4, 47.6), (35.6, 47.4), (31.8, 60.4), (30.8, 60.4)]), PELE[2])
    r.recolorir(poligono([(31.4, 48), (35.6, 47.4), (31.8, 60.4), (31.4, 54)]), PELE[1], so_de=[peito])
    r.recolorir([(31, 52), (31, 53), (31, 54), (31, 55), (31, 56)], PELE[1], so_de=[peito])
    for a, b in [((27.8, 49.6), (33.6, 53.4)), ((29.0, 53.2), (32.4, 56.0))]:
        r.recolorir(linha_grossa([a, b], 1.0), CICATRIZ, so_de=[peito])

    # ---- o pescoço grosso
    pescoco = r.peca('pele', linha=PELE_L, entre_si=True)
    r.pintar(pescoco, poligono([(23.4, 39.4), (39.8, 39.4), (40.8, 48.4), (37.8, 49.6), (25.4, 49.6), (22.4, 48.2)]), PELE[2])
    r.recolorir(poligono([(31.6, 39), (39.8, 39.4), (40.8, 48.4), (37.8, 49.6), (33, 49.6)]), PELE[1], so_de=[pescoco])
    r.recolorir(linha_grossa([(25.6, 44), (27.4, 49)], 1.0), PELE[3], so_de=[pescoco])

    # ---- as orelhas (a de cá, rasgada)
    orelhas = r.peca('pele', linha=PELE_L, entre_si=True)
    r.pintar(orelhas, poligono([(20.6, 25.0), (18.2, 24.4), (17.4, 27.0), (17.8, 30.6), (19.2, 33.0), (20.8, 33.2)]), PELE[2])
    r.pintar(orelhas, poligono([(42.8, 25.0), (45.4, 24.2), (46.6, 26.6), (46.2, 30.6), (44.8, 33.4), (42.8, 33.6)]), PELE[1])
    r.recolorir([(19, 27), (19, 28), (19, 29), (20, 30)], PELE[1], so_de=[orelhas])
    r.recolorir([(44, 27), (44, 28), (44, 29), (43, 30), (45, 28)], PELE[0], so_de=[orelhas])
    apagar(r, [(46, 28), (46, 29)])

    # ---- o rosto, pixel a pixel: queixo quadrado, maçãs altas e bochechas fundas; a luz vem do alto
    # à esquerda e o lado direito fica na sombra. Um olho estreito, de íris pequena e branco por baixo,
    # sob a sobrancelha grossa e baixa; o outro, fechado pela cicatriz. O sorriso de canto, com os
    # dentes de um lado, e a barba branca no queixo.
    ROSTO = {
        14: "....11111111111111" + "00....",
        15: "..1111111111111111" + "0000..",
        16: ".2333333332222222211111.",
        17: ".2333333332222222211111.",
        18: "223333333322222222111111",
        19: "223333333322222222111111",
        20: "223222222322222222111111",
        21: "2EEEE33332212222221eeee1",
        22: "1eEEEEE2222122111eeeeef1",
        23: "11eeEEEEEe21211eeeeeff00",
        24: "211111eeee2321ffff000000",
        25: "21LLLLLLL12321" + "0000000111",
        26: "12LWIPIWL12321" + "LLLLLLL101",
        27: "2111www1122321" + "100000L111",
        28: "212111112223" + "111111111111",
        29: "233333322223" + "111112221111",
        30: "233333222223" + "111122211111",
        31: "122222222223" + "111111111111",
        32: "112222222233" + "111111111111",
        33: "111222222134" + "101111111111",
        34: "111122221" + "1K2K0" + "1111111111",
        35: "111122221" + "1111" + "00" + "111111111",
        36: ".112222122222110" + "1111111.",
        37: ".122222122" + "2KKKKKK" + "111111.",
        38: ".122221KKKKTTTTtK111111.",
        39: ".1222222333KKKKK0111111.",
        40: "..122222" + "11BBBB1" + "1111111..",
        41: "...122222BCCBBB111111...",
        42: "....1bBBCCCCBBBbbb10....",
        43: ".....bBBCCCCBBBbbb0.....",
        44: "......BBCCCBBBBbbb......",
        45: ".......BCCCBBBbbb.......",
        46: "........BCCBBBbb........",
        47: "..........BBBb..........",
        48: "...........bb...........",
    }
    # cicatrizes: a do olho, da testa à bochecha (com a borda escura do lado da sombra), uma na maçã
    # do rosto e uma que abre um risco na barba do queixo
    CICATRIZES = [(37, y, 'S') for y in range(18, 31)] + [(38, y, 's') for y in range(18, 31) if y not in (21, 22, 26)]
    CICATRIZES += [(36, y, 'S') for y in range(31, 36)] + [(37, y, 's') for y in range(31, 36)]
    CICATRIZES += [(22, 31, 'S'), (23, 32, 'S'), (24, 33, 'S'), (22, 32, '1'), (23, 33, '1')]
    CICATRIZES += [(34, 42, 'S'), (33, 43, 'S'), (33, 44, '2')]
    CORES = {'0': PELE[0], '1': PELE[1], '2': PELE[2], '3': PELE[3], '4': PELE[4], 'K': PELE_L, 'L': OLHO_L,
             'W': 0xEEE6E0, 'w': 0xB4A4A0, 'I': 0x56607A, 'P': 0x0E0C14,
             'E': CAB[1], 'e': CAB[0], 'f': 0x3A3C58, 'r': QUENTE[1], 'S': CICATRIZ, 's': CICATRIZ_ESC,
             'T': 0xF0EAE0, 't': 0xB8AEA2, 'C': CAB[2], 'B': CAB[1], 'b': CAB[0]}
    rosto = r.peca('pele', linha=PELE_L, entre_si=True)
    for y, linha in ROSTO.items():
        assert len(linha) == 24, (y, len(linha))
        for i, ch in enumerate(linha):
            if ch != '.':
                r.pintar(rosto, [(20 + i, y)], CORES[ch])
    for x, y, ch in CICATRIZES:
        r.recolorir([(x, y)], CORES[ch], so_de=[rosto])
    # a luz quente do poente no maxilar, do lado da sombra
    for x, y in [(43, 33), (43, 34), (43, 35), (42, 36), (42, 37), (42, 38), (42, 39), (41, 40), (40, 41), (39, 42)]:
        r.recolorir([(x, y)], QUENTE[1], so_de=[rosto])
    # a barba por fazer, branca, ao longo do maxilar até o queixo, e uns pelos sobre a boca
    for y in range(32, 42):
        linha = [x for x in range(18, 46) if r.dono.get((x, y)) == rosto.id]
        if not linha:
            continue
        a, b = min(linha), max(linha)
        largura = 1 if y < 35 else 2
        for x in list(range(a, a + largura)) + list(range(b - largura + 1, b + 1)):
            if r.cor[(x, y)] in (PELE[0], PELE[1], PELE[2], PELE[3], QUENTE[1]):
                claro = x < 32 and r.cor[(x, y)] in (PELE[2], PELE[3])
                r.cor[(x, y)] = (CAB[1] if claro else CAB[0]) if (x + y) % 3 else (PELE[1] if claro else PELE[0])
    for x, y in [(28, 36), (30, 36), (32, 36), (29, 37), (34, 36), (24, 40), (26, 41), (36, 40), (38, 40)]:
        c = r.cor.get((x, y))
        if c in (PELE[1], PELE[2], PELE[3]):
            r.recolorir([(x, y)], CAB[1] if x < 32 and c != PELE[1] else CAB[0], so_de=[rosto])
    # fios na barba do queixo
    for x, y in [(29, 43), (29, 44), (31, 44), (31, 45), (30, 46), (32, 42), (35, 44), (35, 45)]:
        c = r.cor.get((x, y))
        r.recolorir([(x, y)], CAB[1] if c == CAB[2] else CAB[0], so_de=[rosto])

    # ---- o cabelo branco, espetado e varrido para trás
    tras = r.peca('cabelo', linha=CAB_L, entre_si=True, linha_mesmo=CAB[0])
    r.pintar(tras, poligono([(20.0, 22.6), (19.6, 16.8), (21.6, 11.2), (25.8, 6.8), (31.6, 4.8), (37.8, 5.6),
                             (43.0, 9.2), (46.0, 14.4), (46.4, 20.8), (45.2, 26.2), (43.0, 26.8), (42.6, 21.4),
                             (41.0, 17.0), (36.6, 15.2), (31.6, 14.8), (26.0, 15.4), (21.8, 17.8)]), CAB[1])
    rampa = CAB[1:]
    for raiz, ponta, larg, cv in [
        ((23.4, 10.2), (25.0, 2.4), 2.8, -0.8),
        ((28.0, 7.4), (33.6, -2.0), 3.4, -1.4),
        ((33.2, 6.6), (41.0, 1.8), 3.0, -1.0),
        ((37.6, 7.6), (51.4, 2.6), 3.4, -1.6),
        ((42.0, 11.0), (52.0, 11.2), 2.8, -0.6),
        ((44.4, 15.2), (57.8, 17.0), 3.2, -1.0),
        ((45.4, 21.0), (52.6, 25.4), 2.2, 0.6),
    ]:
        mecha_sombreada(r, tras, raiz, ponta, larg, cv, rampa, sombra_lado=0.5)
    frente = r.peca('cabelo', linha=CAB_L, entre_si=True, linha_mesmo=CAB[0])
    for raiz, ponta, larg, cv, brilho in [
        ((21.0, 18.4), (27.4, 6.4), 2.4, -1.2, (0.2, 0.5)),
        ((24.6, 16.2), (33.0, 4.6), 2.6, -1.2, (0.2, 0.5)),
        ((28.6, 15.2), (39.2, 5.2), 2.6, -1.0, (0.25, 0.5)),
        ((32.8, 15.0), (44.0, 8.6), 2.5, -0.8, None),
        ((36.8, 15.6), (46.2, 13.8), 2.2, -0.4, None),
        ((40.0, 17.2), (46.4, 20.4), 1.8, 0.0, None),
    ]:
        mecha_sombreada(r, frente, raiz, ponta, larg, cv, rampa, brilho=brilho, sombra_lado=0.5)
    for raiz, ponta, larg, cv in [((25.8, 15.2), (23.2, 22.4), 1.5, 1.0), ((29.4, 14.8), (28.4, 20.4), 1.2, 0.6)]:
        mecha_sombreada(r, frente, raiz, ponta, larg, cv, rampa, sombra_lado=0.4)
    r.pintar(frente, poligono([(19.0, 20.6), (20.8, 20.4), (20.6, 30.4), (20.0, 33.4), (19.2, 28)]), CAB[1])
    r.pintar(frente, poligono([(42.4, 20.0), (43.6, 21.0), (43.4, 27.2), (42.6, 32.6), (42.0, 26)]), CAB[0])

    r.sombra_projetada([rosto], [frente, tras], 1, 2, lambda x, y, c: {PELE[2]: PELE[1], PELE[3]: PELE[1], PELE[4]: PELE[2], PELE[1]: PELE[0]}.get(c, c))
    r.sombra_projetada([pescoco], [rosto, orelhas], 0, 2, lambda x, y, c: PELE[0])
    r.sombra_projetada([pescoco, peito], [gola], 0, 1, lambda x, y, c: PELE[0])
    r.borda_de_luz([tras, frente], lambda x, y, c: QUENTE[0] if y >= 15 else CAB[4], lados=((1, 0),))
    r.borda_de_luz([orelhas, pescoco, rosto], QUENTE[1], lados=((1, 0),))
    r.borda_de_luz([casaco, gola], 0xA0606A, lados=((1, 0), (0, -1)))
    return r


# ---------------------------------------------------------------- Diabolus


def tufos(r, peca, regiao, rampa, rnd, passo=3.4, comprimento=6.0, largura=2.0):
    """Pelo em tufos que pendem: fileiras desencontradas de mechas curtas, claras na raiz e escuras
    na ponta; cada fileira cobre as pontas da de cima, e as da última passam da borda, que fica
    recortada. rampa: [sombra, base, luz, brilho]."""
    xs = [x for x, y in regiao]
    ys = [y for x, y in regiao]
    y, k = min(ys) - 1.0, 0
    while y <= max(ys) - 1:
        x = min(xs) - 1 + (passo / 2 if k % 2 else 0)
        while x <= max(xs) + 1:
            if (int(x), int(y) + 1) in regiao:
                lado = 1 if x >= 32 else -1
                raiz = (x + rnd.uniform(-0.5, 0.5), y + rnd.uniform(-0.4, 0.4))
                ponta = (raiz[0] + lado * rnd.uniform(0.3, 1.5), raiz[1] + comprimento + rnd.uniform(-1.2, 0.8))
                ax, ay = ponta[0] - raiz[0], ponta[1] - raiz[1]
                comp2 = ax * ax + ay * ay
                for (px, py) in poligono(mecha(raiz, ponta, largura, lado * 0.5)):
                    t = ((px + 0.5 - raiz[0]) * ax + (py + 0.5 - raiz[1]) * ay) / comp2
                    lat = abs((px + 0.5 - raiz[0]) * ay - (py + 0.5 - raiz[1]) * ax) / math.sqrt(comp2)
                    if t < 0.22 and lat < largura * 0.25:
                        c = rampa[3]
                    elif t < 0.5 and lat < largura * 0.45:
                        c = rampa[2]
                    elif t < 0.82:
                        c = rampa[1]
                    else:
                        c = rampa[0]
                    r.pintar(peca, [(px, py)], c)
            x += passo
        y += passo * 0.75
        k += 1


def diabolus():
    """Diabolus, o Rei Demônio: um soberano antigo. A pele cinza-carvão rachada de lava, que escorre
    dos olhos como lágrimas; olhos de brasa sem pupila sob a arcada pesada; a coroa de ouro velho
    assentada na cabeça, com os chifres de carneiro saindo dela e o olho da Deusa no meio; a barba
    pontuda presa num anel; o manto de pele sobre a armadura negra e a capa vermelha. Atrás, o
    eclipse e o trono."""
    r = Retrato()
    FOGO = [0xFFF4C4, 0xFFC448, 0xF06A1E, 0xB02A12]
    CEU = [0x080204, 0x1A0408, 0x34080C, 0x5A1210, 0x88200E, FOGO[3]]

    def ceu(x, y):
        return tom(CEU, 0.04 + (y / 63) ** 1.4 * 0.95, x, y)
    r.fundo_por(ceu)
    ex, ey, er = 32, 21, 19.5
    rr = raios(ex, ey, 24, 0.3)
    for y in range(H):
        for x in range(W):
            d = math.hypot(x + 0.5 - ex, y + 0.5 - ey)
            if d <= er:
                r.f(x, y, 0x140306)
            elif d <= er + 1.0:
                r.f(x, y, FOGO[0])
            elif d <= er + 2.2:
                r.f(x, y, FOGO[1])
            elif d <= er + 3.4:
                r.f(x, y, FOGO[2] if bayer(x, y) < 0.7 else FOGO[3])
            elif d <= er + 7 and rr(x, y) and bayer(x, y) < 1 - (d - er - 3.4) / 3.6:
                r.f(x, y, FOGO[3])
    PEDRA = [0x0C080E, 0x1A1420, 0x2C2434]
    coluna = [(-1, 65), (-1, 30), (2.4, 23), (5, 30), (7.6, 34), (8.4, 65)]
    for pts in (coluna, espelhar_x(coluna, 32)):
        r.f_pixels(poligono(pts), PEDRA[1])
    r.f_pixels(linha_grossa([(7.6, 34.5), (7.6, 64)], 1.0), FOGO[3])
    r.f_pixels(linha_grossa([(56.4, 34.5), (56.4, 64)], 1.0), FOGO[3])
    rnd = random.Random(11)
    for _ in range(26):
        x, y = rnd.randint(1, 62), rnd.randint(28, 62)
        if r.fundo[y][x] in CEU:
            r.f(x, y, FOGO[1] if rnd.random() < 0.4 else FOGO[2])

    LUZ_D = (-0.3, 0.5, 0.81)  # do fogo, de baixo e da esquerda
    PELE_L = 0x0A080E
    PELE = [0x1E1A26, 0x302A3A, 0x484054, 0x62586E, 0x82768C]
    BRASA = 0x6A2420
    CAB_L = 0x050408
    CAB = [0x0E0C14, 0x1C1826, 0x2E2A3C, 0x4A4660]
    BARBA_L = 0x16141E
    BARBA = [0x3C3848, 0x5E5A6E, 0x8A869A, 0xB8B4C6]
    PELO_L = 0x060406
    PELO = [0x120E10, 0x261E1C, 0x3E322C, 0x5E4E44, 0x8A7A6C]
    ARM = [0x0C0C12, 0x1A1A24, 0x2E2E3A, 0x4A4A58]
    CAPA = [0x30060A, 0x5E0E14, 0x8E1A1E]
    OURO_L = 0x201004
    OURO = [0x4E3210, 0x86601E, 0xBC8C36, 0xE8C25C]
    CHIFRE_L = 0x1A120E
    CHIFRE = [0x3C2E26, 0x66503E, 0x927858, 0xBCA27C, 0xE2CEA4]

    # ---- o cabelo comprido e negro, atrás dos chifres, até os ombros
    tras = r.peca('cabelo', linha=CAB_L, entre_si=True, linha_mesmo=CAB[0])
    lado = [(32, 4.6), (24, 6.2), (17.6, 11), (13.2, 18), (11.4, 27), (11.8, 37), (13.6, 45), (18, 48.6), (22.6, 47),
            (22.4, 38), (21.6, 26), (22.6, 16), (32, 13)]
    r.pintar(tras, poligono(simetrico(lado)), CAB[1])
    sombrear(r, inflar(r.de(tras), 4.0), CAB, (0.3, 0.6, 0.88), luz=LUZ_D, so_de=[tras])
    for raiz, ponta in [((18, 14), (14.4, 40)), ((15.6, 20), (13.2, 44)), ((20.6, 18), (18.4, 46))]:
        for a, b in ((raiz, ponta), (espelhar_x([raiz], 32)[0], espelhar_x([ponta], 32)[0])):
            r.recolorir(linha_grossa(curva([a, ((a[0] + b[0]) / 2 - 1.2 * (1 if a[0] < 32 else -1), (a[1] + b[1]) / 2), b], 4), 1.0),
                        CAB[3], so_de=[tras])

    # ---- a capa vermelha, a armadura negra e o manto de pele
    capa = r.peca('capa', linha=0x16020A, entre_si=True)
    lado_capa = [(-1, 65), (-1, 49), (8, 46), (21, 48), (24, 65)]
    for pts in (lado_capa, espelhar_x(lado_capa, 32)):
        r.pintar(capa, poligono(pts), CAPA[1])
    sombrear(r, inflar(r.de(capa), 4.0), CAPA, (0.5, 0.88), luz=LUZ_D, so_de=[capa])
    armadura = r.peca('armadura', linha=0x04040A, entre_si=True)
    peito = poligono([(19, 65), (20.6, 50), (26, 45.6), (38, 45.6), (43.4, 50), (45, 65)])
    r.pintar(armadura, peito, ARM[2])
    sombrear(r, inflar(peito, 4.0), ARM, (0.35, 0.6, 0.88), luz=LUZ_D, so_de=[armadura])
    r.recolorir(linha_grossa([(21, 52), (26.6, 47.2), (32, 46.4), (37.4, 47.2), (43, 52)], 1.0), OURO[2], so_de=[armadura])
    r.recolorir(linha_grossa([(20.4, 58), (25, 55.6)], 1.0), OURO[1], so_de=[armadura])
    r.recolorir(linha_grossa([(43.6, 58), (39, 55.6)], 1.0), OURO[1], so_de=[armadura])

    pelo = r.peca('pelo', linha=PELO_L)
    manto = [(26, 44), (21, 41.6), (14, 41.4), (7, 43.6), (2, 47), (-1, 50.6), (-1, 59), (4, 58.4), (9, 60.6),
             (14, 58.6), (19.4, 59.8), (22.6, 55), (25.4, 49)]
    regiao = poligono(manto) | poligono(espelhar_x(manto, 32))
    r.pintar(pelo, regiao, PELO[1])
    tufos(r, pelo, regiao, [PELO[0], PELO[1], PELO[2], PELO[3]], random.Random(5), passo=4.6, comprimento=9.0, largura=3.0)
    r.borda_de_luz([pelo], FOGO[2], lados=((0, -1),))

    # ---- o gorjal, por cima do pescoço
    gorjal = r.peca('armadura', linha=0x04040A, entre_si=True)
    r.pintar(gorjal, poligono([(24, 39.6), (40, 39.6), (41.6, 46.4), (22.4, 46.4)]), ARM[2])
    sombrear(r, inflar(r.de(gorjal), 3.0), ARM, (0.35, 0.6, 0.88), luz=LUZ_D, so_de=[gorjal])
    r.recolorir(linha_grossa([(23.0, 45.4), (41.0, 45.4)], 1.0), OURO[1], so_de=[gorjal])

    # ---- o rosto, pixel a pixel: a arcada pesada em V sobre os olhos de brasa, as maçãs altas que a
    # luz do fogo pega por baixo, as bochechas fundas, o nariz comprido, a boca dura com as presas e
    # as lágrimas de lava que escorrem dos olhos
    ROSTO = {
        15: ".000000000000000000000.",
        16: ".0" + "1" * 19 + "0.",
        17: ".0111111" + "2222222" + "111111" + "0.",
        18: ".0111111" + "2222222" + "111111" + "0.",
        19: ".0111111" + "22K2K22" + "111111" + "0.",
        20: "01111111" + "12K2K21" + "11111110",
        21: "KKK111111" + "1K2K1" + "111111KKK",
        22: "oOGKKK1111K2K1111KKKGOo",
        23: "1oGYYGKK11" + "121" + "11KKGYYGo1",
        24: "1uoGYYYGKK" + "121" + "KKGYYYGou1",
        25: "1uuoOGGGOK" + "121" + "KOGGGOouu1",
        26: "11uuooGoo1" + "121" + "1ooGoouu11",
        27: "111uuoOo11" + "u21" + "11oOouu111",
        28: "22111oO111" + "u20" + "111Oo11122",
        29: "1UU211o111" + "u20" + "111o112UU1",
        30: "01UUU21111" + "u30" + "11112UUU10",
        31: ".001UU2111" + "u30" + "1112UU100.",
        32: ".00011U211" + "UU1" + "112U11000.",
        33: ".000011U1K" + "UUu" + "K1U110000.",
        34: "..00011u11" + "uUu" + "11u11000..",
        35: "..000111K" + "uUUUu" + "K111000..",
        36: "..00011KM" + "TMMMT" + "MK11000..",
        37: "...001K1u" + "TUUUT" + "u1K100...",
        38: "...001111" + "uuUuu" + "111100...",
        39: "....01111" + "1uUu1" + "11110....",
        40: "....01111" + "11u11" + "11110....",
        41: ".....0111" + "11111" + "1110.....",
        42: "......011" + "11111" + "110......",
    }
    CORES = {'0': PELE[0], '1': PELE[1], '2': PELE[2], '3': PELE[3], 'K': PELE_L, 'u': 0x4A2C34, 'U': 0x7A4A48,
             'o': BRASA, 'O': FOGO[2], 'G': FOGO[1], 'Y': FOGO[0], 'M': 0x060206, 'T': CHIFRE[4]}
    rosto = r.peca('pele', linha=PELE_L, entre_si=True)
    for y, linha in ROSTO.items():
        assert len(linha) == 23, (y, len(linha))
        for i, ch in enumerate(linha):
            if ch != '.':
                r.pintar(rosto, [(21 + i, y)], CORES[ch])
    # uma racha de lava na testa, que sai de baixo da coroa
    for (x, y), ch in [((36, 16), 'o'), ((36, 17), 'O'), ((35, 18), 'O'), ((35, 19), 'o'), ((37, 18), 'o')]:
        r.recolorir([(x, y)], CORES[ch], so_de=[rosto])

    # ---- a barba pontuda, de prata velha, presa num anel de ouro; o bigode caído e as presas
    barba = r.peca('barba', linha=BARBA_L, entre_si=True, linha_mesmo=BARBA[0])
    r.pintar(barba, poligono([(25, 38.5), (28.5, 40.8), (32, 41.4), (35.5, 40.8), (39, 38.5), (39.6, 41.5), (37.8, 46),
                              (35.4, 51), (33.2, 56.2), (32, 58.6), (30.8, 56.2), (28.6, 51), (26.2, 46), (24.4, 41.5)]), BARBA[2])
    sombrear(r, inflar(r.de(barba), 3.0), BARBA, (0.3, 0.6, 0.88), luz=LUZ_D, so_de=[barba])
    for a, b in [((28.6, 41.8), (30.8, 54.6)), ((31.4, 42.4), (31.6, 56.6)), ((34.4, 41.8), (32.8, 55))]:
        r.recolorir(linha_grossa([a, b], 1.0), BARBA[1], so_de=[barba])
    anel = r.peca('ouro', linha=OURO_L)
    r.pintar(anel, poligono([(28.6, 49.4), (35.4, 49.4), (35.0, 52.4), (29.0, 52.4)]), OURO[2])
    r.recolorir([(29, 50), (30, 50), (31, 50)], OURO[3], so_de=[anel])
    r.recolorir([(33, 51), (34, 51), (34, 50)], OURO[1], so_de=[anel])
    bigode = r.peca('barba', linha=BARBA_L, entre_si=True, linha_mesmo=BARBA[0])
    BIG = [(32.0, 34.0), (29.0, 34.2), (26.8, 35.6), (25.6, 38.2), (25.0, 43.0), (26.6, 43.0), (27.4, 38.8), (28.6, 36.4), (30.4, 35.4), (32.0, 35.4)]
    for pts in (BIG, espelhar_x(BIG, 32)):
        r.pintar(bigode, poligono(pts), BARBA[2])
    sombrear(r, inflar(r.de(bigode), 2.0), BARBA, (0.3, 0.6, 0.88), luz=LUZ_D, so_de=[bigode])

    # ---- os chifres de carneiro, que saem de baixo da coroa e se enrolam do lado do rosto
    caminho = curva([(22.4, 14.2), (19.6, 10.0), (15.4, 7.8), (11.0, 9.2), (8.2, 13.2), (7.4, 18.4), (8.8, 23.6),
                     (12.2, 27.2), (16.4, 28.4), (19.4, 26.8), (20.6, 23.8)], 6)
    chifres = r.peca('chifre', linha=CHIFRE_L, entre_si=True, linha_mesmo=CHIFRE[0])
    for cam in (caminho, espelhar_x(caminho, 32)):
        px = tubo(cam, lambda t: 4.2 * max(0.0, 1 - t) ** 0.85 + 0.6)
        r.pintar(chifres, px, CHIFRE[2])
        sombrear(r, normais_do_tubo(px), CHIFRE, (0.2, 0.45, 0.7, 0.9), luz=LUZ_D, so_de=[chifres])
        px = {xy: v for xy, v in px.items() if xy in r.cor}
        for (x, y), (t, s, nx, ny) in px.items():
            fase = (t * 44) / (1.4 + 2.2 * (1 - t))
            if fase % 1 < 0.3 and abs(s) < 0.92:
                c = r.cor[(x, y)]
                r.cor[(x, y)] = CHIFRE[max(0, CHIFRE.index(c) - 1)] if c in CHIFRE else c
            if abs(s) > 0.7 and ny * s < -0.35:
                r.cor[(x, y)] = FOGO[1] if t < 0.6 else FOGO[2]

    # ---- a coroa de ferro negro e ouro velho, assentada na testa: o aro curvo acompanha a cabeça e
    # os espinhos se abrem para fora, recortados contra o eclipse
    FERRO = [0x0C0A12, 0x1C1824, 0x2E2838]
    coroa = r.peca('ouro', linha=OURO_L, entre_si=True, linha_mesmo=OURO[0])

    def topo(x):
        return 10.2 + 0.012 * (x - 32) ** 2
    for cx, alto, meia, inclina in [(32, 12.2, 3.3, 0.0), (25.8, 9.0, 2.7, -2.2), (38.2, 9.0, 2.7, 2.2),
                                    (21.6, 5.8, 2.1, -3.0), (42.4, 5.8, 2.1, 3.0)]:
        base = topo(cx) + 1.0
        pico = poligono([(cx - meia, base), (cx + inclina, base - alto), (cx + meia, base)])
        ponta = min(y for x, y in pico)
        for (x, y) in pico:
            meio = cx + inclina * (base - y - 0.5) / alto
            if y <= ponta + 1:
                c = OURO[3]
            elif x + 0.5 < meio:
                c = OURO[3] if (x - 1, y) not in pico else OURO[2]
            else:
                c = OURO[1] if (x + 1, y) in pico else OURO[0]
            r.pintar(coroa, [(x, y)], c)
    xs = [20.4 + i * 1.45 for i in range(17)]
    aro = poligono([(x, topo(x)) for x in xs] + [(x, topo(x) + 4.4) for x in reversed(xs)])
    for (x, y) in aro:
        dy = y + 0.5 - topo(x + 0.5)
        if dy < 1.2:
            c = OURO[3]
        elif dy < 2.3:
            c = OURO[2]
        elif dy < 3.4:
            c = OURO[2] if x % 4 == 0 else FERRO[1]
        else:
            c = OURO[1]
        r.pintar(coroa, [(x, y)], c)
    # o olho da Deusa no meio do aro: uma gema vermelha com a pupila em fenda
    joia = r.peca('joia')
    desenho(r, joia, 30, 9, [
        ".GGG.",
        "GrRrG",
        "rRPRr",
        "rRPRr",
        ".rrr.",
    ], {'r': FOGO[3], 'R': FOGO[2], 'P': 0x140306, 'G': OURO[3]})
    r.recolorir([(31, 11)], FOGO[0], so_de=[joia])

    r.borda_de_luz([rosto], FOGO[3], lados=((1, 0), (-1, 0)))
    r.borda_de_luz([coroa], FOGO[0], lados=((0, -1),))
    return r


# ---------------------------------------------------------------- registro

RETRATOS = {
    'PIARO': (piaro, 'Piaro, o mestre, no morro ao anoitecer, com o cabo da lança atrás da cabeça'),
    'DIABOLUS': (diabolus, 'Diabolus, o Rei Demônio, no trono, diante do eclipse'),
}
CONTORNOS = {'DIABOLUS': 0x060204}


def imagem(nome):
    return RETRATOS[nome][0]().compor(CONTORNOS.get(nome, CONTORNO))


def no_arco(img, fundo=0x101018):
    """Como o retrato aparece no relógio: os cantos de cima cortados por um semicírculo."""
    saida = [linha[:] for linha in img]
    meio = W / 2
    for y in range(H):
        for x in range(W):
            if y < meio and math.hypot(x + 0.5 - meio, y + 0.5 - meio) > meio:
                saida[y][x] = fundo
    return saida


def previa(nomes=None, zoom=8, arq='retratos.png'):
    from PIL import Image
    nomes = nomes or list(RETRATOS)
    passo = W * zoom + 24 + W * 3 + 24 + W
    folha = Image.new('RGB', (len(nomes) * (passo + 16) + 16, H * zoom + 32), (36, 36, 44))
    for i, n in enumerate(nomes):
        img = imagem(n)
        print(n, contar_cores(img), 'cores')
        x0 = 16 + i * (passo + 16)
        for z, ox, quadro in ((zoom, 0, img), (3, W * zoom + 24, no_arco(img)), (1, W * zoom + 24 + W * 3 + 24, img)):
            for y in range(H):
                for x in range(W):
                    c = rgb(quadro[y][x])
                    for yy in range(z):
                        for xx in range(z):
                            folha.putpixel((x0 + ox + x * z + xx, 16 + y * z + yy), c)
    caminho = caminho_previa(arq)
    folha.save(caminho)
    return caminho


if __name__ == '__main__':
    print(previa(sys.argv[1:] or None))
