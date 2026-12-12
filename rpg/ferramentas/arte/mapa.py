"""Herói pequeno do mapa (16x20, de frente), em camadas que mudam com a aparência e o equipamento.

Ordem das camadas no jogo: capa (atrás de tudo), arma nas costas, rosto, botas, roupa (o peito
ou a roupa inicial), cabelo, cabeça (que esconde o cabelo acima de uma linha) e, por fim, a
arma que fica na frente (adagas e grimório, na cintura).

Cada conjunto tem a sua cabeça desenhada à mão; o peito segue o molde da linha (placas, couro
ou tecido) nas cores do conjunto, com um detalhe próprio; botas e capa usam as cores do conjunto.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from previas import caminho_previa
from nucleo import RAMPAS, Camada, mat, sombrear, empilhar
import heroi_mapa as antigo
import heroi_exportar as hx

W, H = 20, 22
# O corpo é desenhado numa grade de 16x20 e fica no meio da tela, com 2 pixels de folga dos lados
# e em cima para as armas, os chapéus e o contorno. As armas usam a grade da tela inteira.
DX, DY = 2, 2
FUNDO = (52, 120, 64)


def desenho(texto, legenda, dx=DX, dy=DY):
    """Lê linhas "NN|....". '.' e ' ' não pintam."""
    c = Camada(W, H)
    for linha in texto.strip('\n').splitlines():
        if '|' not in linha: continue
        num, conteudo = linha.split('|', 1)
        y = int(num)
        for x, ch in enumerate(conteudo):
            if ch in '. ': continue
            if ch not in legenda: raise KeyError(f'{ch!r} sem legenda (linha {y}, x {x})')
            c.px(x + dx, y + dy, legenda[ch])
    return c


# ---- Rosto e cabelo --------------------------------------------------------------------------
mat('mp_pele', 'pele', 2, contato=set())
mat('mp_cabelo', 'cabelo', 2, contato=set())
mat('mp_cabelo_2', 'cabelo', 2, contato=set())

PELE = {'s': 'mp_pele', 'E': ('olho', 0), 'm': ('pele', 0), 'c': ('pele', 1), 'l': ('pele', 3)}
ROSTO = """
 1|....ssssssss....
 2|...ssssssssss...
 3|..ssssssssssss..
 4|..ssssssssssss..
 5|..ssssssssssss..
 6|..ssllssssssss..
 7|..sssEssssEsss..
 8|..sssEssssEsss..
 9|...scsssssscs...
10|....sssmmsss....
11|.....ssssss.....
"""
# A heroína: cílios no canto de fora dos olhos e a boca menor.
ROSTO_FEMININO = ROSTO.replace(' 7|..sssEssssEsss..', ' 7|..ssEEssssEEss..') \
                      .replace('10|....sssmmsss....', '10|....sssmcsss....')

CAB = {'H': 'mp_cabelo', 'T': 'mp_cabelo_2', 'j': ('cabelo', 3), 'h': ('cabelo', 1), 'g': ('cabelo', 0)}
PENTEADOS = {
    'espetado': """
 0|.....H.HH.H.....
 1|....HjjHHHHH....
 2|...HjjHHHHhHH...
 3|..HjHHHHhHHHHH..
 4|..HHHHHHHhHHHH..
 5|..HH.HH..HH.HH..
 6|..HH........HH..
 7|..HH........HH..
 8|..HH........HH..
 9|...H........H...
""",
    'longo': """
 1|.....HHHHHH.....
 2|....HjHHgHHH....
 3|...HjHHHgHHHH...
 4|..HjHHHHgHHHHH..
 5|..HHHHH..HHHHH..
 6|..HHH......HHH..
 7|..HH........HH..
 8|..HH........HH..
 9|..HH........HH..
10|.HHH........HHH.
11|.HH..........HH.
12|.HH..........HH.
13|.Hh..........hH.
14|.h............h.
""",
    'rabo': """
 0|..........TTT...
 1|....HHHHHHgTTT..
 2|...HjjHHHHHHgTT.
 3|..HjHHHHHHHHHgT.
 4|..HHHHHHHHHHHHT.
 5|..HHH.HH..HHHHT.
 6|..HH........HHT.
 7|..HH........HHT.
 8|..HH........HHh.
 9|...H........H...
""",
    'tranca': """
 1|.....HHHHHH.....
 2|....HjjHHHHH....
 3|...HjHHHHHHHH...
 4|..HHHHHHHHHHHH..
 5|..HHHHHHH..HHH..
 6|..HHH.......HH..
 7|..HH........HH..
 8|..HH........HH..
 9|..HH........H...
10|..hjH...........
11|...Hjh..........
12|...hjH..........
13|....Hjh.........
14|....hjH.........
15|.....gg.........
16|.....hj.........
""",
    'coque': """
 0|......HHHH......
 1|.....HjHHHH.....
 2|....HhgggghH....
 3|...HjHHHHHHHH...
 4|..HjHHHHHHHHHH..
 5|..HHH......HHH..
 6|..HH........HH..
 7|..HH........HH..
 8|..HH........HH..
 9|...H........H...
""",
    'chanel': """
 1|....HHHHHHHH....
 2|...HjjHHHHHHH...
 3|..HjHHHHHHHHHH..
 4|..HHHHHHHHHHHH..
 5|..HHHHHHHHHHHH..
 6|..HHh......hHH..
 7|..HH........HH..
 8|..HH........HH..
 9|..HH........HH..
10|..Hh........hH..
""",
}


def rosto(feminino=False):
    return desenho(ROSTO_FEMININO if feminino else ROSTO, PELE)


def cabelo(nome):
    return desenho(PENTEADOS[nome], CAB)


# ---- Cores e prévia --------------------------------------------------------------------------

def rgb(k): return ((k >> 16) & 255, (k >> 8) & 255, k & 255)


def cores(camada_sombreada):
    """{(x, y): 0xRRGGBB} de uma camada já sombreada (tons (rampa, i))."""
    return {(x, y): RAMPAS[v[0]][v[1]] for x, y, v in camada_sombreada.pixels()}


def sombreada(camadas, alvo):
    """Sombreia as camadas juntas e devolve as cores só dos pixels de 'alvo' que ficam por cima."""
    pilha = empilhar(camadas, W, H)
    s = sombrear(pilha)
    out = {}
    for x, y, _ in alvo.pixels():
        if pilha.g[y][x] == alvo.g[y][x]:
            out[(x, y)] = RAMPAS[s.g[y][x][0]][s.g[y][x][1]]
    return out


def do_antigo(nome):
    """Uma camada do herói do mapa antigo (heroi_mapa.py), em cores."""
    cam = antigo.camadas()[nome]
    return {(x + DX, y + DY): hx.PALETA[cam.g[y][x]] for y in range(cam.h) for x in range(cam.w) if cam.g[y][x] != '.'}


def contorno_colorido(px, claro=0.62, escuro=0.8):
    """O mesmo contorno colorido do herói grande (Ferramentas.contornarColorido no jogo)."""
    base = rgb(0x1A1420)
    out = {}
    for y in range(H):
        for x in range(W):
            if (x, y) in px: continue
            viz = []
            for (a, b, luz) in ((x + 1, y, True), (x, y + 1, True), (x - 1, y, False), (x, y - 1, False)):
                if (a, b) in px: viz.append((px[(a, b)], luz))
            if not viz: continue
            c = min(viz, key=lambda v: sum(rgb(v[0])))[0]
            f = claro if all(l for _, l in viz) else escuro
            r, g, b = rgb(c)
            out[(x, y)] = (round(r + (base[0] - r) * f) << 16) | (round(g + (base[1] - g) * f) << 8) | round(b + (base[2] - b) * f)
    return out


def compor(*camadas):
    """Camadas em cores, de trás para a frente; devolve os pixels com o contorno."""
    px = {}
    for c in camadas:
        if c: px.update(c)
    px.update(contorno_colorido(px))
    return px


def imagem(px, zoom=8, fundo=FUNDO):
    img = Image.new('RGB', (W * zoom, H * zoom), fundo)
    p = img.load()
    for (x, y), k in px.items():
        for yy in range(zoom):
            for xx in range(zoom):
                p[x * zoom + xx, y * zoom + yy] = rgb(k)
    return img


def folha(lista, colunas, arquivo, zoom=8, vao=10):
    linhas = (len(lista) + colunas - 1) // colunas
    img = Image.new('RGB', (colunas * (W * zoom + vao) + vao, linhas * (H * zoom + vao) + vao), (30, 34, 40))
    for i, px in enumerate(lista):
        img.paste(imagem(px, zoom), (vao + (i % colunas) * (W * zoom + vao), vao + (i // colunas) * (H * zoom + vao)))
    img.save(caminho_previa(arquivo))
    return caminho_previa(arquivo)


# ---- Conjuntos e armas -----------------------------------------------------------------------
import mapa_conjuntos as mc

LINHA_DE = {}   # chave do conjunto -> 'placas', 'couro' ou 'tecido'


def _legenda(prefixo, cores):
    """Cria os materiais de uma legenda ('rampa:base[:textura]' ou 'rampa=i')."""
    leg = {'s': 'mp_pele', 'k': ('carvao', 0)}
    for letra, spec in cores.items():
        if '=' in spec:
            r, i = spec.split('=')
            leg[letra] = (r, int(i))
            continue
        partes = spec.split(':')
        nome = f'mp_{prefixo}_{letra}_{"M" if letra.isupper() else "m"}'
        mat(nome, partes[0], int(partes[1]), partes[2] if len(partes) > 2 else None, contato=set())
        leg[letra] = nome
    return leg


def _sem_vazio(texto):
    return texto if texto and texto.strip() else None


class PecasDoMapa:
    def __init__(self, chave, spec):
        self.chave = chave
        leg = _legenda(chave, spec['cores'])
        self.esconde = spec['esconde']
        self.cabeca = desenho(spec['cabeca'], leg)
        self.peito = desenho(spec['peito'], leg)
        self.botas = desenho(spec.get('botas', mc.BOTAS), leg)
        self.capa = desenho(spec.get('capa', mc.CAPA), leg)


PECAS = {k: PecasDoMapa(k, v) for k, v in mc.CONJUNTOS.items()}


class ArmaDoMapa:
    def __init__(self, tipo, spec):
        leg = _legenda('arma_' + tipo, spec['cores'])
        self.atras = desenho(spec['atras'], leg, 0, 0) if 'atras' in spec else None
        self.frente = desenho(spec['frente'], leg, 0, 0) if 'frente' in spec else None


ARMAS = {k: ArmaDoMapa(k, v) for k, v in mc.ARMAS.items()}


def esconder(cabelo, ate):
    c = Camada(W, H)
    for x, y, v in cabelo.pixels():
        if y >= ate: c.px(x, y, v)
    return c


def montar(feminino=False, penteado='espetado', cabeca=None, peito=None, botas=None, capa=None, arma=None,
           roupa='lenhador'):
    """Pixels do herói do mapa (com contorno). cabeca/peito/botas/capa: chaves de conjunto."""
    r = rosto(feminino)
    cab = cabelo(penteado)
    if cabeca: cab = esconder(cab, PECAS[cabeca].esconde + DY)
    camadas = []   # (camada de materiais ou None, pixels prontos ou None)
    if capa: camadas.append(PECAS[capa].capa)
    a = ARMAS.get(arma)
    if a and a.atras: camadas.append(a.atras)
    camadas.append(r)
    if botas: camadas.append(PECAS[botas].botas)
    antigo_px = None
    if peito: camadas.append(PECAS[peito].peito)
    else:
        antigo_px = do_antigo('roupa_' + roupa)
    camadas.append(cab)
    if cabeca: camadas.append(PECAS[cabeca].cabeca)
    if a and a.frente: camadas.append(a.frente)
    # Sombreia tudo junto, mas a roupa antiga (já pronta) entra por cima do que estiver atrás dela.
    px = {}
    for c in camadas:
        if antigo_px is not None and c is cab:
            px.update(antigo_px)
        px.update(sombreada(camadas, c))
    return compor(px)


# ---- Exportação ---------------------------------------------------------------------------------
# Os materiais do mapa não têm linha de contato, então cada peça pode ser sombreada sozinha: o
# resultado é o mesmo de sombrear o herói inteiro.

CHAPEU_LAVRADOR_ESCONDE = 4   # o chapéu de palha da roupa inicial do lavrador


def _sozinha(camada):
    return cores(sombrear(camada))


def roupas_iniciais():
    """{nome: pixels} das 3 roupas iniciais sem os pés, o chapéu do lavrador e os sapatos."""
    roupas, chapeu, sapatos = {}, None, None
    for nome in ('lenhador', 'lavrador', 'andarilho'):
        px = do_antigo('roupa_' + nome)
        corpo = {k: v for k, v in px.items() if 4 + DY < k[1] < 18 + DY}
        if nome == 'lavrador': chapeu = {k: v for k, v in px.items() if k[1] <= 4 + DY}
        if nome == 'lenhador': sapatos = {k: v for k, v in px.items() if k[1] >= 18 + DY}
        roupas[nome] = corpo
    return roupas, chapeu, sapatos


def exportaveis():
    """Tudo o que o jogo precisa, em pixels {(x, y): 0xRRGGBB} na grade da tela (20x22)."""
    pecas = {'ROSTO': _sozinha(rosto()), 'ROSTO_FEMININO': _sozinha(rosto(True))}
    for p in PENTEADOS: pecas['CABELO_' + p.upper()] = _sozinha(cabelo(p))
    roupas, chapeu, sapatos = roupas_iniciais()
    for nome, px in roupas.items(): pecas['ROUPA_' + nome.upper()] = px
    pecas['CHAPEU_LAVRADOR'] = chapeu
    pecas['SAPATOS'] = sapatos
    conjuntos = {}
    for chave, pc in PECAS.items():
        conjuntos[chave] = dict(cabeca=_sozinha(pc.cabeca), esconde=pc.esconde + DY, peito=_sozinha(pc.peito),
                                botas=_sozinha(pc.botas), capa=_sozinha(pc.capa))
    armas = {}
    for tipo, a in ARMAS.items():
        armas[tipo] = dict(atras=_sozinha(a.atras) if a.atras else None,
                           frente=_sozinha(a.frente) if a.frente else None)
    return pecas, conjuntos, armas


if __name__ == '__main__':
    roupa = do_antigo('roupa_lenhador')
    lista = []
    for fem in (False, True):
        for p in PENTEADOS:
            r = rosto(fem)
            c = cabelo(p)
            lista.append(compor(sombreada([r], r), roupa, sombreada([r, c], c)))
    print(folha(lista, 6, 'mapa_penteados.png'))
    estilos = list(PENTEADOS)
    tipos = {'vanguarda': 'espada', 'cavaleiro': 'martelo', 'lunar': 'lanca', 'solar': 'cetro',
             'dragonario': 'machado', 'bosque': 'espada', 'obsidiana': 'machado', 'batedor': 'arco',
             'rastreador': 'besta', 'lobo': 'adagas', 'serpe': 'arco', 'cacador': 'besta', 'corsario': 'espada',
             'nomade': 'adagas', 'alquimista': 'grimorio', 'viajante': 'cajado', 'sabio': 'cajado',
             'oraculo': 'cetro', 'arquimago': 'cajado', 'crepusculo': 'grimorio', 'monge': 'cajado'}
    lista = []
    for i, k in enumerate(PECAS):
        lista.append(montar(False, estilos[i % 6], k, k, k, k, tipos[k]))
    for i, k in enumerate(PECAS):
        lista.append(montar(True, estilos[(i + 3) % 6], k, k, k, k, tipos[k]))
    print(folha(lista, 7, 'mapa_conjuntos.png', zoom=6))
