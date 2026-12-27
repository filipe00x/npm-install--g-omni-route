"""Gema de tier: cada peça (cabeça, peito, botas, capa e arma) tem uma gema que muda de cor do T1 ao T8.

O desenho da peça é o mesmo em todos os tiers. A gema sai nas cores da rampa 'tier', que não existem
em nenhuma outra rampa; o jogo troca essas cores pelas do tier da peça. Nos tiers 7 e 8 o jogo
ainda acende um brilho em cima da gema.

O lugar da gema é escolhido sozinho: o ponto da peça mais perto do foco do espaço (a testa, o meio do
peito, a canela, a capa ou a empunhadura da arma) onde cabe uma gema de 2×2 que fica à mostra e
cercada pela própria peça.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *

# Os 8 tiers: nome da gema e a rampa dela (do escuro ao claro).
TIERS = [
    ('Quartzo', [0x3A3E48, 0x6C727E, 0xA8AEB8, 0xE4E8EE]),
    ('Âmbar', [0x5A2A10, 0x9C5222, 0xD88A3E, 0xF8C886]),
    ('Jade', [0x0C4428, 0x1C8448, 0x4CC872, 0xAEF2BE]),
    ('Safira', [0x102A6E, 0x2456C0, 0x5A92F0, 0xB8D6FF]),
    ('Ametista', [0x3A1260, 0x6E2AA8, 0xA866E0, 0xE0BCFF]),
    ('Rubi', [0x5E0A16, 0xA81828, 0xE84A56, 0xFFB4B4]),
    ('Topázio', [0x6A4208, 0xC08A10, 0xF4CC3A, 0xFFF6BA]),
    ('Diamante', [0x46688A, 0x94C4E8, 0xDDF4FF, 0xFFFFFF]),
]

FOCO = {'cabeca': (18, 10), 'peito': (19, 25), 'botas': (17, 42), 'capa': (35, 31)}
FOCO_ARMA = {'espada': (12, 23), 'lanca': (12, 9), 'machado': (9, 16), 'martelo': (5, 25), 'arco': (9, 30),
             'besta': (9, 27), 'adagas': (12, 23), 'cajado': (12, 5), 'cetro': (12, 6), 'grimorio': (9, 19)}


def visiveis(camadas, alvo):
    """{(x, y): material} dos pixels da camada 'alvo' que ficam por cima de todas as outras."""
    topo = {}
    for i, c in enumerate(camadas):
        for x, y, _ in c.pixels(): topo[(x, y)] = i
    i = next(k for k, c in enumerate(camadas) if c is alvo)
    return {p: alvo.get(*p) for p, k in topo.items() if k == i}


# Formas da gema: (dx, dy, tom da rampa 'tier') e o anel do engaste em volta (sem os cantos), claro em cima
# e à esquerda, escuro embaixo e à direita.
FORMAS = {
    '2x2': (((0, 0, 3), (1, 0, 2), (0, 1, 1), (1, 1, 0)),
            ((0, -1, 3), (1, -1, 3), (-1, 0, 3), (-1, 1, 2), (2, 0, 2), (2, 1, 1), (0, 2, 1), (1, 2, 1))),
    '2x1': (((0, 0, 3), (1, 0, 1)),
            ((0, -1, 3), (1, -1, 3), (-1, 0, 3), (2, 0, 1), (0, 1, 1), (1, 1, 1))),
    '1x1': (((0, 0, 2),),
            ((0, -1, 3), (-1, 0, 3), (1, 0, 1), (0, 1, 1))),
    '3x3': (((0, 0, 2), (1, 0, 3), (2, 0, 2), (0, 1, 3), (1, 1, 2), (2, 1, 1), (0, 2, 1), (1, 2, 1), (2, 2, 0)),
            ((0, -1, 3), (1, -1, 3), (2, -1, 3), (-1, 0, 3), (-1, 1, 3), (-1, 2, 2), (3, 0, 2), (3, 1, 1),
             (3, 2, 1), (0, 3, 1), (1, 3, 1), (2, 3, 1))),
    # Losango de 5 pixels (uma cruz), com (x, y) no canto de cima e da esquerda da caixa 3x3.
    'losango': (((1, 0, 3), (0, 1, 3), (1, 1, 2), (2, 1, 1), (1, 2, 0)),
                ((0, 0, 3), (2, 0, 2), (0, 2, 2), (2, 2, 1))),
}
# Engaste só dos lados (à esquerda e à direita da gema).
LADOS = {'2x2': ((-1, 0, 3), (-1, 1, 2), (2, 0, 2), (2, 1, 1)), '2x1': ((-1, 0, 3), (2, 0, 1)),
         '1x1': ((-1, 0, 3), (1, 0, 1))}

# O metal do engaste de cada conjunto (o resto usa ouro).
ENGASTES = {'lunar': 'prata', 'bosque': 'bronze', 'obsidiana': 'obsidiana', 'batedor': 'bronze',
            'rastreador': 'bronze', 'lobo': 'prata', 'alquimista': 'bronze', 'arquimago': 'prata',
            'crepusculo': 'prata', 'monge': 'madeira'}

# Lugares escolhidos à mão: (x, y, engaste, forma). Usam as joias que o desenho já tinha.
GEMAS_FIXAS = {
    'solar': {'peito': (24, 24, False, '3x3'), 'capa': (35, 33, False, 'losango')},
    'nomade': {'cabeca': (17, 11, 'lados', '2x2')},
    'arquimago': {'cabeca': (24, 2, False, 'losango')},
}
# O mesmo para as armas, pelo nome. Nos arcos a mão cobre o meio do arco, então a gema vai no ventre.
GEMAS_FIXAS_ARMAS = {
    'Arco recurvo': (12, 26, False, '2x2'),
    'Arco crescente': (8, 29, False, '2x2'),
    'Arco dos raios': (6, 28, False, 'losango'),
    'Arco élfico': (6, 29, False, '2x2'),
}
# A ordem de tentativa: forma, se leva engaste e quantos pixels do anel têm de ser da peça.
TENTATIVAS = (('2x2', True, 8), ('2x2', False, 7), ('2x2', False, 5), ('2x1', False, 4), ('1x1', False, 3))


def lugar(vis, foco):
    """(x, y, engaste, forma) da gema, com (x, y) no canto de cima e da esquerda, ou None se não couber.

    Com engaste, a gema e o anel em volta têm de ficar dentro da peça, à mostra. Entre os lugares que
    servem, ganha o mais perto do foco, de preferência numa parte lisa da peça (poucos materiais
    diferentes por baixo)."""
    for forma, engaste, anel_minimo in TENTATIVAS:
        gema, anel = FORMAS[forma]
        melhor = None
        for (x, y) in vis:
            bloco = [(x + a, y + b) for a, b, _ in gema]
            if not all(p in vis for p in bloco): continue
            volta = [(x + a, y + b) for a, b, _ in anel]
            if sum(p in vis for p in volta) < anel_minimo: continue
            mats = {vis[p] for p in bloco + volta if p in vis}
            d = (x + 0.5 - foco[0]) ** 2 + (y + 0.5 - foco[1]) ** 2 + 4 * (len(mats) - 1)
            if melhor is None or d < melhor[0]: melhor = (d, x, y)
        if melhor: return melhor[1], melhor[2], engaste, forma
    return None


def com_gema(camada, x, y, engaste=True, forma='2x2', metal='ouro'):
    gema, anel = FORMAS[forma]
    if engaste == 'lados': anel = LADOS[forma]
    c = camada.copia()
    for a, b, i in gema: c.px(x + a, y + b, ('tier', i))
    if engaste:
        for a, b, i in anel: c.px(x + a, y + b, (metal, i))
    return c


def gemas_do_conjunto(conj):
    """{'cabeca': (x, y, engaste, forma), 'peito': ..., 'botas': ..., 'capa': ...} para o conjunto vestido inteiro.
    GEMAS_FIXAS pode fixar o lugar de uma peça à mão: {'cabeca': (x, y)}, (x, y, engaste) ou
    (x, y, engaste, forma)."""
    camadas = completo(conj)
    fixos = GEMAS_FIXAS.get(conj.chave, {})
    lugares = {}
    for espaco, camada in (('cabeca', conj.cabeca), ('peito', conj.tronco), ('botas', conj.botas), ('capa', conj.capa)):
        if camada is None: continue
        if espaco in fixos:
            f = fixos[espaco]
            lugares[espaco] = tuple(f) + (True, '2x2')[len(f) - 2:]
            continue
        pos = lugar(visiveis(camadas, camada), FOCO[espaco])
        if pos is None: raise ValueError(f'Sem lugar para a gema: {conj.nome}, {espaco}')
        lugares[espaco] = pos
    return lugares


def gema_da_arma(arma, tipo, roupa, nome=None):
    if nome in GEMAS_FIXAS_ARMAS: return GEMAS_FIXAS_ARMAS[nome]
    camadas = montar(roupa=roupa, arma=arma)
    pos = lugar(visiveis(camadas, arma), FOCO_ARMA[tipo])
    if pos is None: raise ValueError(f'Sem lugar para a gema na arma ({tipo})')
    return pos


def conjunto_com_gemas(conj):
    """Uma cópia do conjunto com a gema desenhada em cada peça."""
    lug = gemas_do_conjunto(conj)
    metal = ENGASTES.get(conj.chave, 'ouro')
    novo = Conjunto(conj.chave, conj.nome, conj.linha, conj.nivel, conj.cabeca, conj.tronco, conj.pernas, conj.pes,
                    conj.luva, conj.botas, conj.capa, conj.esconde_ate, conj.nomes)
    if 'cabeca' in lug: novo.cabeca = com_gema(conj.cabeca, *lug['cabeca'], metal=metal)
    if 'peito' in lug: novo.tronco = com_gema(conj.tronco, *lug['peito'], metal=metal)
    if 'botas' in lug: novo.botas = com_gema(conj.botas, *lug['botas'], metal=metal)
    if 'capa' in lug: novo.capa = com_gema(conj.capa, *lug['capa'], metal=metal)
    return novo


# ---- Prévia: a gema em cada tier e o brilho dos tiers 7 e 8 --------------------------------------

def trocas_do_tier(n):
    return {RAMPAS['tier'][i]: TIERS[n - 1][1][i] for i in range(4)}


def brilho(px, gemas, n):
    """Pinta o brilho dos tiers 7 e 8 por cima (px: {(x, y): (r, g, b)})."""
    if n < 7: return
    claro = TIERS[n - 1][1][3]
    rgb = lambda k: ((k >> 16) & 255, (k >> 8) & 255, k & 255)
    for gx, gy, *_ in gemas:
        cx, cy = gx - 1, gy - 1
        px[(cx, cy)] = (255, 255, 255)
        braco = 2 if n == 8 else 1
        for d in range(1, braco + 1):
            for p in ((cx - d, cy), (cx + d, cy), (cx, cy - d), (cx, cy + d)):
                px[p] = rgb(claro)
        if n == 8:
            px[(gx + 3, gy + 2)] = (255, 255, 255)


def imagem_tier(camadas, n, gemas, zoom=5, fundo=(52, 120, 64)):
    from PIL import Image
    s = sombreada(camadas)
    t = trocas_do_tier(n)
    px = {}
    for x, y, v in s.pixels():
        k = cor(v)
        k = t.get(k, k)
        px[(x, y)] = ((k >> 16) & 255, (k >> 8) & 255, k & 255)
    px.update(contorno_colorido(px))
    brilho(px, gemas, n)
    img = Image.new('RGB', (W * zoom, H * zoom), fundo)
    p = img.load()
    for (x, y), c in px.items():
        if not (0 <= x < W and 0 <= y < H): continue
        for yy in range(zoom):
            for xx in range(zoom): p[x * zoom + xx, y * zoom + yy] = c
    return img


if __name__ == '__main__':
    from PIL import Image
    from placas import PLACAS
    from couro import COURO
    from tecido import TECIDO
    import conjuntos as cj
    import armas_novas as an
    roupa = Conjunto('lenhador', 'Lenhador', 'roupa', 0, None, cj.ROUPAS['lenhador'].tronco,
                     cj.ROUPAS['lenhador'].pernas, cj.ROUPAS['lenhador'].pes)
    # Todos os conjuntos com a gema (no tier 4), para conferir os lugares.
    figs = []
    for c in PLACAS + COURO + TECIDO:
        g = conjunto_com_gemas(c)
        figs.append(imagem_tier(completo(g), 4, list(gemas_do_conjunto(c).values()), zoom=4))
    lw, lh = W * 4 + 8, H * 4 + 8
    out = Image.new('RGB', (7 * lw, 3 * lh), (20, 23, 30))
    for i, im in enumerate(figs): out.paste(im, ((i % 7) * lw, (i // 7) * lh))
    out.save(caminho_previa('gemas_conjuntos.png'))
    # Um conjunto e uma arma do T1 ao T8.
    figs = []
    conj = conjunto_com_gemas(PLACAS[2])
    lugs = list(gemas_do_conjunto(PLACAS[2]).values())
    arma = an.CLASSES[0][3][3][0]
    pos = gema_da_arma(arma, 'espada', roupa)
    arma_g = com_gema(arma, *pos)
    for n in range(1, 9):
        figs.append(imagem_tier(completo(conj, arma=arma_g), n, lugs + [pos], zoom=4))
    out = Image.new('RGB', (8 * lw, lh), (20, 23, 30))
    for i, im in enumerate(figs): out.paste(im, (i * lw, 0))
    out.save(caminho_previa('tiers.png'))
    # Todas as armas com a gema.
    figs = []
    for tipo, classe, nome_tipo, lista in an.CLASSES:
        for a, nome in lista:
            pos = gema_da_arma(a, tipo, roupa, nome)
            figs.append(imagem_tier(montar(roupa=roupa, arma=com_gema(a, *pos)), 5, [pos], zoom=3))
    lw3, lh3 = W * 3 + 6, H * 3 + 6
    out = Image.new('RGB', (7 * lw3, 10 * lh3), (20, 23, 30))
    for i, im in enumerate(figs): out.paste(im, ((i % 7) * lw3, (i // 7) * lh3))
    out.save(caminho_previa('gemas_armas.png'))
    print('ok')
