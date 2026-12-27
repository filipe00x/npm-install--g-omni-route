"""Conjuntos de equipamento do herói grande: roupas iniciais, armaduras e capas.

Cada peito tem 3 partes: 'pernas' (por baixo das botas), 'pes' (os pés quando não há botas)
e 'tronco' (por cima das botas). A cabeça diz quanto do cabelo esconde.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from heroi import *

class Peito:
    def __init__(self, tronco, pernas=None, pes=None, luva=None):
        self.tronco, self.pernas, self.pes, self.luva = tronco, pernas, pes, luva

class Cabeca:
    def __init__(self, camada, esconde_ate=48):
        """esconde_ate: esconde o cabelo nas linhas acima deste y (48 = tudo)."""
        self.camada, self.esconde_ate = camada, esconde_ate

def roupa_inicial_partes(nome):
    """Separa as roupas antigas: botas viram 'pés', calças viram 'pernas', o resto é tronco."""
    tronco, pernas, pes = Camada(W, H), Camada(W, H), Camada(W, H)
    for y, linha in antigas[nome].items():
        for x, ch in linha.items():
            v = 'pele' if ch == 'F' else 'mao' if ch == 'f' else nome_antigo(ch)
            if ch in 'Oo': pes.px(x, y, v)
            elif ch in 'Pp': pernas.px(x, y, v)
            else: tronco.px(x, y, v)
    return Peito(tronco, pernas, pes)

ROUPAS = {n: roupa_inicial_partes(n) for n in ('lenhador', 'lavrador', 'andarilho')}

# ---- Guardião (placas) ------------------------------------------------------------------
TRONCO_GUARDIAO = {k: v for k, v in PEITO_GUARDIAO.items() if k <= 33}
TRONCO_GUARDIAO.update({
    34: [(15, "bbb"), (25, "BBBBBB"), (18, "DDDDDDD")],
    35: [(14, "bbbb"), (25, "OOOOOO"), (18, "DDDODDD")],
    36: [(14, "OOOO"), (18, "DDOOODD")],
    37: (18, "DOO*OOD"),
    38: (18, "DDOOODD"),
    39: (18, "DDDODDD"),
    40: (18, "DDDDDDD"),
    41: (18, "DDDDDD"),
    42: (18, "DDDDD"),
    43: (19, "OOO"),
})
PERNAS_GUARDIAO = {
    36: [(15, "AAAAAAAAA"), (24, "cccccc")],
    37: [(15, "A^AAAAAAA"), (25, "cccccc")],
    38: [(15, "AAAAAAAA"), (25, "cccccc")],
    39: [(15, "AAAAAAA"), (26, "cccccc")],
    40: [(15, "a*aaaa"), (27, "ca*cc")],
    41: [(15, "aaaaaa"), (27, "ccccc")],
    42: [(15, "bbbbbbb"), (26, "ccccccc")],
    43: [(15, "bbbbbb"), (27, "cccccc")],
}
PES_SIMPLES_GUARDIAO = {
    44: [(14, "bbbbbbb"), (26, "ccccccc")],
    45: [(13, "bbbbbbbb"), (25, "cccccccc")],
    46: [(12, "bbbbbbbbb"), (24, "ccccccccc")],
    47: [(12, "#########"), (24, "#########")],
}

# ---- Caçador (couro) ----------------------------------------------------------------------
mat('c_capuz', 'musgo', 3); mat('c_capuz_d', 'musgo', 2); mat('c_capuz2', 'musgo', 1, contato=set()); mat('c_borda', 'couro', 3)
mat('c_pelo', 'pelo', 2, 'pelo', contato=set()); mat('c_mascara', 'couro_esc', 1, contato=set())
mat('c_gibao', 'couro_esc', 3); mat('c_placa', 'couro', 3); mat('c_tira', 'couro', 1)
mat('c_braco', 'couro', 2); mat('c_calca', 'calca', 2); mat('c_calca2', 'calca', 1); mat('c_joelho', 'couro', 3)
mat('c_bolsa', 'couro', 2); mat('c_bota', 'couro_esc', 3); mat('c_bota2', 'couro_esc', 2)
mat('c_dobra', 'couro', 3); mat('c_dobra2', 'couro', 2); mat('c_capa', 'musgo', 2, 'pregas'); mat('c_capa2', 'musgo', 1)
mat('c_luva', 'couro_esc', 3)
LC = {'V': 'c_capuz', 'D': 'c_capuz_d', 'v': 'c_capuz2', 'E': 'c_borda', 'P': 'c_pelo', 'M': 'c_mascara', 'J': 'c_gibao',
      'N': 'c_placa', 'L': 'c_tira', 'B': 'c_braco', 'T': 'c_calca', 't': 'c_calca2', 'K': 'c_joelho',
      'b': 'c_bolsa', 'O': 'c_bota', 'o': 'c_bota2', 'F': 'c_dobra', 'f': 'c_dobra2', 'Q': 'c_capa', 'q': 'c_capa2',
      'G': 'c_luva',
      'S': ('ferro', 3), 's': ('ferro', 4), 'x': ('couro', 4), 'l': ('corda', 2), 'm': ('couro_esc', 1),
      '#': ('couro_esc', 0), 'y': ('musgo', 4)}

CAPUZ_CACADOR = {
    5: (24, "VVVV"),
    6: (21, "VVVVVVVV"),
    7: (19, "VVVVVVVVVVV"),
    8: (18, "VVVVVVVVVVVVD"),
    9: (17, "VVVVVVVVVVVVDDD"),
    10: (16, "VVVVVVVVVVVVDDDDD"),
    11: (16, "EEVVVVVVVVVVDDDDDD"),
    12: (15, "EEEEEEEEvVVVVDDDDDDD"),
    13: (15, "EvvvvvvvEvVVVDDDDDDDD"),
    14: (15, "Ev......EvVVVDDDDDDD"),
    15: (15, "Ev......EvVVDDDDDDD"),
    16: (15, "Ev......EvVVDDDDDDD"),
    17: (15, "MMMMMMMMEvVVDDDDDD"),
    18: (15, "MmMMMMMMEvVVDDDDDD"),
    19: (16, "MMMMMMMEvVVDDDDDDD"),
    20: (17, "MMMMMMEvVVDDDDDDDD"),
    21: (18, "MMMMMEPPPPDDDDDDD"),
    22: (21, "PPPPPPPPPDDDDD"),
    23: (24, "PPPPPPPPP"),
}
TRONCO_CACADOR = {
    22: (19, "JJ"),
    23: [(18, "NNNJ"), (22, "NNNNNNNNN")],
    24: [(17, "NxNLJ"), (22, "NSNNNNSNN")],
    25: [(17, "NNNNL"), (22, "NNNNNNNNN")],
    26: [(17, "xNNNNL"), (23, "JJJJJJJ")],
    27: [(17, "NNNNNN"), (23, "JJJJJJJ")],
    28: [(14, "BB"), (16, "BBBBBBB"), (23, "JJJJ"), (27, "JJJ")],
    29: [(14, "BB"), (16, "BlBlBlB"), (23, "JJJJ"), (27, "LJJ")],
    30: [(14, "BB"), (16, "BBBBBBB"), (23, "JJJ#"), (27, "JLJ")],
    31: (17, "NNNNNNNNNNLJJ"),
    32: (18, "SSLLLLLLLLLL"),
    33: (18, "SsLLLLLLLLLL"),
    34: [(17, "NNNNN"), (25, "bbbbb")],
    35: [(16, "NNNNNN"), (25, "bSbbb")],
    36: [(16, "NNNNNN"), (25, "bbbbb")],
    37: (17, "xNNN"),
}
PERNAS_CACADOR = {
    34: [(19, "TTTTTT"), (24, "t")],
    35: [(19, "TTTTTTTTTTT")],
    36: [(18, "TTTTTT"), (24, "tttttt")],
    37: [(17, "TTTTTTT"), (25, "tttttt")],
    38: [(17, "TTTTTT"), (25, "tttttt")],
    39: [(16, "KKKKKK"), (26, "tttttt")],
    40: [(16, "KxKKK"), (27, "KKKKK")],
    41: [(16, "TTTTT"), (27, "ttttt")],
    42: [(15, "TTTTTTT"), (26, "ttttttt")],
    43: [(15, "TTTTTT"), (27, "tttttt")],
}
PES_SIMPLES_CACADOR = {
    44: [(14, "OOOOOOO"), (26, "ooooooo")],
    45: [(13, "OOOOOOOO"), (25, "oooooooo")],
    46: [(12, "OOOOOOOOO"), (24, "ooooooooo")],
    47: [(12, "#########"), (24, "#########")],
}
LUVA_CACADOR = {28: (11, "GGGG"), 29: (11, "GGGG"), 30: (11, "mGGG"), 31: (11, "GGGG")}
BOTAS_CACADOR = {
    38: [(17, "FFFFFF"), (25, "ffffff")],
    39: [(16, "FxFFFF"), (26, "ffffff")],
    40: [(16, "OOOOO"), (27, "ooooo")],
    41: [(16, "LSLLL"), (27, "LLLLL")],
    42: [(15, "OOOOOOO"), (26, "ooooooo")],
    43: [(15, "OOOOOO"), (27, "oooooo")],
    44: [(14, "LLSLLLL"), (26, "LLLLLLL")],
    45: [(13, "OOOOOOOO"), (25, "oooooooo")],
    46: [(12, "OOOOOOOOO"), (24, "ooooooooo")],
    47: [(12, "#########"), (24, "#########")],
}
CAPA_CACADOR = {y: (x0, s) for y, x0, s in [
    (21, 26, "QQQQ"), (22, 27, "QQQQQQ"), (23, 28, "QQQQQQQ"), (24, 29, "QQQQQQQ"), (25, 29, "QQQQQQQQ"),
    (26, 30, "QQQQQQQq"), (27, 30, "QQQQQQQqq"), (28, 30, "QQQQQQQQq"), (29, 30, "QQQQQQQQQq"),
    (30, 31, "QQQQQQQQq"), (31, 31, "QQQQQQQQQq"), (32, 31, "QQQQQQQQQq"), (33, 31, "QQQQQQQQQq"),
    (34, 31, "QQQQQQQQQQq"), (35, 31, "QQQQQQQQQQ"), (36, 31, "QQ.QQQQ.QQQ"), (37, 32, "Q..QQQ..QQ"),
    (38, 32, "Q...Q...Q"), (39, 36, "Q")]}

# ---- Sábio (tecido) -----------------------------------------------------------------------
mat('s_manto', 'purpura', 3, 'pregas'); mat('s_manto2', 'purpura', 2, 'pregas'); mat('s_linho', 'linho', 3)
mat('s_linho2', 'linho', 2); mat('s_ouro', 'ouro', 3); mat('s_chapeu', 'purpura', 3); mat('s_aba', 'purpura', 1, contato=set())
mat('s_sapato', 'purpura', 2); mat('s_manga', 'purpura', 3); mat('s_manga2', 'purpura', 1, contato=set())
LS = {'U': 's_manto', 'u': 's_manto2', 'W': 's_linho', 'w': 's_linho2', 'O': 's_ouro', 'H': 's_chapeu',
      'h': 's_aba', 'Z': 's_sapato', 'A': 's_manga', 'a': 's_manga2', 'c': 'cabelo',
      '*': ('ouro', 4), 'o': ('ouro', 1), 'G': ('cristal', 3), 'g': ('cristal', 4), 'k': ('purpura', 0),
      'R': ('gema', 2), 'r': ('gema', 4)}
CHAPEU_SABIO = {
    0: (34, "HH"),
    1: (31, "HHHH*"),
    2: (29, "HHHHH"),
    3: (27, "HHHHHH"),
    4: (25, "HHHHHHH"),
    5: (24, "HHHHHHH"),
    6: (23, "HHHHHHHH"),
    7: (22, "HHHHHHHHH"),
    8: (21, "HHHHHHHHHH"),
    9: (20, "OOOOOOOOOOO"),
    10: (19, "OOOORrOOOOOO"),
    11: (13, "HHHHHHHHHHHHHHHHHHHHHHHH"),
    12: (12, "hhhhhhhhhhhhhhhhhhhhhhhhhh"),
}
TRONCO_SABIO = {
    21: (24, "WWWW"),
    22: [(19, "WWRWWWWWWWWW")],
    23: (18, "WWWWWWWWWWWWW"),
    24: (17, "WWWWWWWWWWWWWW"),
    25: (17, "OOOWWWWWWWWWWW"),
    26: [(17, "UWOU"), (21, "OOOOOOOOO")],
    27: [(17, "UWOUU"), (22, "AAAAAAAA")],
    28: [(14, "OOAAAAAAAAAA"), (26, "AUUU")],
    29: [(14, "OaAAAAAAAAAA"), (26, "AUUU")],
    30: [(14, "OaaAAAAAAAAA"), (26, "UUUU")],
    31: [(14, "Oaaaa"), (17, "UWOUUUUUUUUUU")],
    32: [(14, "Oaaa"), (18, "O*OOOOOOOOOO")],
    33: [(14, "OOO"), (18, "OOOOOOOOOOOO")],
    34: [(17, "UWOUUUUUUUUUU"), (17, "O")],
    35: [(17, "UWOUUUUUUUUUUU"), (16, "O")],
    36: [(16, "UUWOUUUUUUUUUUuu"), (16, "*")],
    37: (16, "UUWOUUUUUUUUUuuuu"),
    38: (15, "UUUWOUUUUUUUUuuuuu"),
    39: (15, "UUUWOUUUUUUUuuuuuu"),
    40: (15, "UUUWOUUUUUUuuuuuuu"),
    41: (14, "UUUUWOUUUUUuuuuuuuu"),
    42: (14, "UUUUWOUUUUuuuuuuuuuu"),
    43: (13, "UUUUUWOUUUuuuuuuuuuuu"),
    44: (13, "UUUUUWOUUUuuuuuuuuuuu"),
    45: (13, "O*O*OO*O*O*O*O*O*O*OO"),
}
PES_SIMPLES_SABIO = {46: [(12, "ZZZZZZZ"), (25, "ZZZZZZ")], 47: [(11, "ZZZZZZZZ"), (24, "ZZZZZZZ")]}

def peca(tabela, legenda):
    c = Camada(W, H); c.segmentos(legenda, tabela); return c

GUARDIAO = Peito(peca(TRONCO_GUARDIAO, LG), peca(PERNAS_GUARDIAO, LG), peca(PES_SIMPLES_GUARDIAO, LG), peca(LUVA_GUARDIAO, LG))
CACADOR = Peito(peca(TRONCO_CACADOR, LC), peca(PERNAS_CACADOR, LC), peca(PES_SIMPLES_CACADOR, LC), peca(LUVA_CACADOR, LC))
SABIO = Peito(peca(TRONCO_SABIO, LS), None, peca(PES_SIMPLES_SABIO, LS))
PEITOS = {'lenhador': ROUPAS['lenhador'], 'lavrador': ROUPAS['lavrador'], 'andarilho': ROUPAS['andarilho'],
          'guardiao': GUARDIAO, 'cacador': CACADOR, 'sabio': SABIO}
CABECAS = {'guardiao': Cabeca(peca(ELMO_GUARDIAO, LG)), 'cacador': Cabeca(peca(CAPUZ_CACADOR, LC)),
           'sabio': Cabeca(peca(CHAPEU_SABIO, LS), esconde_ate=13)}
PES = {'guardiao': peca(PES_GUARDIAO, LG), 'cacador': peca(BOTAS_CACADOR, LC)}
CAPAS = {'guardiao': peca(CAPA_GUARDIAO, LG), 'cacador': peca(CAPA_CACADOR, LC)}

def montar(peito='lenhador', cabeca=None, pes=None, capa=None, arma=None):
    """Lista de camadas na ordem de desenho."""
    rosto, cabelo, mao = corpo_partes()
    p = PEITOS[peito]
    ordem = []
    if capa: ordem.append(CAPAS[capa])
    ordem.append(rosto)
    cab = CABECAS.get(cabeca)
    if cab is None:
        ordem.append(cabelo)
    elif cab.esconde_ate < 48:
        parte = Camada(W, H)
        for x, y, v in cabelo.pixels():
            if y >= cab.esconde_ate: parte.px(x, y, v)
        ordem.append(parte)
    if p.pernas: ordem.append(p.pernas)
    ordem.append(PES[pes] if pes else p.pes)
    ordem.append(p.tronco)
    if cab: ordem.append(cab.camada)
    if arma is not None: ordem.extend(arma if isinstance(arma, list) else [arma])
    ordem.append(p.luva or mao)
    return ordem

def figura(**kw):
    m = empilhar(montar(**kw), W, H)
    s = sombrear(m); retocar(s)
    return contornar(s)

if __name__ == '__main__':
    espada = peca(ESPADA_LONGA, LG)
    figs = [
        figura(peito='lenhador', arma=espada),
        figura(peito='guardiao', cabeca='guardiao', pes='guardiao', capa='guardiao', arma=espada),
        figura(peito='cacador', cabeca='cacador', pes='cacador', capa='cacador'),
        figura(peito='sabio', cabeca='sabio'),
        figura(peito='andarilho', cabeca='guardiao', pes='cacador'),
    ]
    folha(figs, caminho_previa('teste_conjuntos.png'), zoom=5)
    print('ok')
