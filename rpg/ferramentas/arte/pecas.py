"""Base dos conjuntos de armadura: desenho por linhas numeradas, o conjunto e a montagem do herói.

Cada peça é escrita como texto, uma linha por linha da grade 44x48, no formato "NN|....",
onde NN é o y da linha e cada caractere depois da barra é um x (a partir de 0).
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from previas import caminho_previa
from nucleo import *
from heroi import W, H, corpo_partes, retocar

CONTORNO = 0x1A1420


def grade(legenda, texto):
    """Lê uma peça escrita em linhas "NN|....". '.' e ' ' não pintam."""
    c = Camada(W, H)
    for linha in texto.strip('\n').splitlines():
        if '|' not in linha: continue
        num, conteudo = linha.split('|', 1)
        if not num.strip().isdigit(): continue
        y = int(num)
        for x, ch in enumerate(conteudo):
            if ch in '. ': continue
            if ch not in legenda: raise KeyError(f'{ch!r} sem legenda (linha {y}, x {x})')
            c.px(x, y, legenda[ch])
    return c


class Conjunto:
    """Um conjunto de armadura: cabeça, peito (tronco, pernas, pés sem botas e luva), botas e capa.

    esconde_ate: a cabeça esconde o cabelo acima desta linha (48 esconde tudo; 0 não esconde nada).
    """
    def __init__(self, chave, nome, linha, nivel, cabeca, tronco, pernas=None, pes=None, luva=None,
                 botas=None, capa=None, esconde_ate=H, nomes=None):
        self.chave, self.nome, self.linha, self.nivel = chave, nome, linha, nivel
        self.cabeca, self.tronco, self.pernas, self.pes, self.luva = cabeca, tronco, pernas, pes, luva
        self.botas, self.capa, self.esconde_ate = botas, capa, esconde_ate
        # Nomes das peças no jogo: cabeça, peito, botas e capa.
        self.nomes = nomes or {}


def sapatos(frente, tras, sola=('couro_esc', 0), y0=44):
    """Os pés simples (sem botas), nas cores do conjunto."""
    c = Camada(W, H)
    linhas = {44: ((14, 7), (26, 7)), 45: ((13, 8), (25, 8)), 46: ((12, 9), (24, 9))}
    for y, ((x0, n0), (x1, n1)) in linhas.items():
        if y < y0: continue
        for x in range(x0, x0 + n0): c.px(x, y, frente)
        for x in range(x1, x1 + n1): c.px(x, y, tras)
    for x in list(range(12, 21)) + list(range(24, 33)): c.px(x, 47, sola)
    return c


def esconder_cabelo(cabelo, ate):
    parte = Camada(W, H)
    for x, y, v in cabelo.pixels():
        if y >= ate: parte.px(x, y, v)
    return parte


def montar(roupa=None, peito=None, cabeca=None, pes=None, capa=None, arma=None, rosto=None, cabelo=None,
           mao=None):
    """Camadas na ordem de desenho: capa, rosto, cabelo, pernas, pés, tronco, cabeça, arma e mão.

    roupa: um Conjunto com as roupas iniciais (sem cabeça) para quando não há peito.
    """
    r0, c0, m0 = corpo_partes()
    rosto = rosto or r0
    cabelo = cabelo or c0
    mao = mao or m0
    p = peito or roupa
    ordem = []
    if capa and capa.capa: ordem.append(capa.capa)
    ordem.append(rosto)
    if cabeca is None: ordem.append(cabelo)
    elif cabeca.esconde_ate < H: ordem.append(esconder_cabelo(cabelo, cabeca.esconde_ate))
    if p.pernas: ordem.append(p.pernas)
    botas = pes.botas if pes else None
    if botas is not None:
        if p.pes is not None:
            y_botas = min(y for _, y, _ in botas.pixels())
            perneira = Camada(W, H)
            for x, y, v in p.pes.pixels():
                if y < y_botas: perneira.px(x, y, v)
            if any(True for _ in perneira.pixels()): ordem.append(perneira)
        ordem.append(botas)
    elif p.pes is not None:
        ordem.append(p.pes)
    ordem.append(p.tronco)
    if cabeca is not None: ordem.append(cabeca.cabeca)
    if arma is not None: ordem.extend(arma if isinstance(arma, list) else [arma])
    ordem.append(p.luva or mao)
    return ordem


def sombreada(camadas):
    s = sombrear(empilhar(camadas, W, H))
    retocar(s)
    return s


def completo(conj, arma=None, **kw):
    """O conjunto inteiro vestido."""
    return montar(peito=conj, cabeca=conj, pes=conj if conj.botas else None, capa=conj if conj.capa else None,
                  arma=arma, **kw)


# ---- Prévia com contorno colorido ---------------------------------------------------------------

def _rgb(k): return ((k >> 16) & 255, (k >> 8) & 255, k & 255)


def _mistura(a, b, t): return tuple(round(a[i] * (1 - t) + b[i] * t) for i in range(3))


def contorno_colorido(px, w=W, h=H, claro=0.62, escuro=0.8):
    """px: {(x, y): (r, g, b)}. Devolve só os pixels do contorno, cada um da cor do vizinho,
    bem escurecida (mais clara do lado da luz, em cima e à esquerda)."""
    escuro_rgb = _rgb(CONTORNO)
    out = {}
    for y in range(h):
        for x in range(w):
            if (x, y) in px: continue
            viz = []
            for (a, b, lado_luz) in ((x + 1, y, True), (x, y + 1, True), (x - 1, y, False), (x, y - 1, False)):
                if (a, b) in px: viz.append((px[(a, b)], lado_luz))
            if not viz: continue
            c, luz = min(viz, key=lambda v: sum(v[0]))
            luz = all(l for _, l in viz)
            out[(x, y)] = _mistura(c, escuro_rgb, claro if luz else escuro)
    return out


def imagem_rgb(s, zoom=5, fundo=(52, 120, 64), colorido=True):
    px = {(x, y): _rgb(cor(v)) for x, y, v in s.pixels()}
    if colorido:
        cont = contorno_colorido(px)
    else:
        cont = {}
        for y in range(H):
            for x in range(W):
                if (x, y) in px: continue
                if any((a, b) in px for a, b in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))):
                    cont[(x, y)] = _rgb(CONTORNO)
    px.update(cont)
    img = Image.new('RGB', (W * zoom, H * zoom), fundo)
    p = img.load()
    for (x, y), c in px.items():
        for yy in range(zoom):
            for xx in range(zoom): p[x * zoom + xx, y * zoom + yy] = c
    return img


def folha(figuras, arquivo, zoom=5, colunas=None, fundo=(52, 120, 64), legendas=None):
    """figuras: listas de camadas (montar) ou grades já sombreadas."""
    ims = []
    for f in figuras:
        s = sombreada(f) if isinstance(f, list) else f
        ims.append(imagem_rgb(s, zoom, fundo))
    colunas = colunas or len(ims)
    linhas = (len(ims) + colunas - 1) // colunas
    lw, lh = W * zoom + 8, H * zoom + 8
    out = Image.new('RGB', (colunas * lw, linhas * lh), (20, 23, 30))
    for i, im in enumerate(ims):
        out.paste(im, ((i % colunas) * lw, (i // colunas) * lh))
    out.save(arquivo)
    return arquivo
