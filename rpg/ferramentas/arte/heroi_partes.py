"""Partes do herói na batalha (40x44, virado para a esquerda), como máscaras de material."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from grade import Grade

W, H = 40, 44

class Mascara:
    def __init__(self): self.g = Grade(W, H)
    def faixa(self, y, x0, x1, c):
        for x in range(x0, x1 + 1): self.g.px(x, y, c)
    def faixas(self, tabela, c):
        for y, (a, b) in tabela.items(): self.faixa(y, a, b, c)
    def texto(self, x0, y0, linhas):
        for j, l in enumerate(linhas):
            for i, c in enumerate(l):
                if c != '.': self.g.px(x0 + i, y0 + j, c)
    def px(self, x, y, c): self.g.px(x, y, c)

CABECA = [
    "........HH........",
    ".......HHH.....HH.",
    ".....HHHHHH...HHH.",
    "....HHHHHHHHHHHHH.",
    "...HHHHHHHHHHHHHHH",
    "..HHHHHHHHHHHHHHH.",
    "..HHHHHHHHHHHHHHHH",
    ".HHHHHHHHHHHHHHHH.",
    ".HHFHHFFHHHHHHHHH.",
    "..FFBBBFHHHHHHHHHH",
    "..FFEWFFHFFHHHHHH.",
    "..FFEFFFHF2HHHHH..",
    ".FFFFFFFFFFHHHH...",
    "..FFFFFFFFHHHH....",
    "..11FFFFFFHH......",
    "...FFFFFFF........",
    "....FFFF..........",
]

def corpo():
    m = Mascara()
    m.texto(12, 1, CABECA)
    m.faixas({17: (18, 21), 18: (18, 21)}, 'F')
    return m

# ---- Partes comuns das roupas -------------------------------------------------------

def pernas(m, calca='P', calca_tras='p', bota='O', bota_tras='o', cano_alto=False):
    m.faixas({32: (21, 26), 33: (22, 27), 34: (22, 27), 35: (23, 28), 36: (24, 28), 37: (24, 28)}, calca_tras)
    m.faixas({38: (23, 29), 39: (24, 29), 40: (23, 29), 41: (22, 29), 42: (21, 29), 43: (21, 29)}, bota_tras)
    for y in (30, 31): m.faixa(y, 16, 26, calca)
    m.faixas({32: (15, 20), 33: (14, 20), 34: (14, 19), 35: (13, 18), 36: (13, 17), 37: (13, 17)}, calca)
    m.faixas({38: (12, 18), 39: (12, 17), 40: (11, 17), 41: (10, 17), 42: (9, 17), 43: (9, 17)}, bota)
    if cano_alto:
        m.faixas({36: (12, 18), 37: (12, 18)}, bota)
        m.faixas({36: (23, 29), 37: (23, 29)}, bota_tras)

def tronco(m, c, x0=15, x1=26, y0=20, y1=27):
    for y in range(y0, y1 + 1): m.faixa(y, x0, x1, c)
    m.faixa(19, 17, 25, c)

def braco(m, manga='C', punho='K', antebraco='F'):
    m.faixas({20: (21, 24), 21: (20, 25), 22: (20, 25), 23: (20, 24)}, manga)
    if punho: m.faixa(24, 20, 24, punho)
    m.faixas({24: (12, 17), 25: (12, 22), 26: (12, 21)}, antebraco)

def cinto(m, c='L', fivela='Q', y=28):
    for yy in (y, y + 1): m.faixa(yy, 15, 26, c); m.faixa(yy, 15, 16, fivela)

# ---- Roupas iniciais -----------------------------------------------------------------

def roupa_lenhador():
    """Camisa creme com as mangas dobradas, colete de couro e lenço vermelho."""
    m = Mascara()
    pernas(m)
    tronco(m, 'V')
    m.faixas({20: (15, 17), 21: (15, 16), 22: (15, 16), 23: (15, 16), 24: (15, 16), 25: (15, 16), 26: (15, 16), 27: (15, 16)}, 'C')
    cinto(m)
    braco(m)
    m.faixas({17: (20, 24), 18: (16, 27), 19: (15, 29), 20: (15, 17), 21: (15, 16), 22: (15, 15)}, 'S')
    m.faixas({20: (27, 32), 21: (29, 34), 22: (31, 35), 23: (29, 33), 24: (31, 34)}, 'S')
    return m

def roupa_lavrador():
    """Chapéu de palha, túnica azul de mangas compridas e cinto de corda."""
    m = Mascara()
    pernas(m)
    tronco(m, 'T', y1=29)
    m.faixa(18, 18, 24, 'T')
    m.faixas({19: (16, 18), 20: (16, 17)}, 't')          # gola aberta
    braco(m, manga='T', punho='t', antebraco='F')
    m.faixas({24: (12, 17)}, 'F')
    for y in (27, 28): m.faixa(y, 15, 26, 'y')           # cinto de corda
    m.faixas({29: (14, 15), 30: (14, 14), 31: (13, 14)}, 'y')   # ponta da corda
    # Chapéu de palha: copa e aba larga, com fita vermelha.
    m.faixas({1: (18, 26), 2: (17, 27), 3: (16, 28), 4: (16, 28), 5: (16, 28)}, 'A')
    m.faixas({5: (16, 28)}, 'Z')
    m.faixas({6: (11, 32), 7: (12, 31)}, 'A')
    m.faixa(8, 14, 29, 'a')                               # sombra da aba
    return m

def roupa_andarilho():
    """Capa verde com capuz caído nas costas, túnica cor de ferrugem e bolsa a tiracolo."""
    m = Mascara()
    # Capa atrás do corpo, caindo reta dos ombros e abrindo um pouco embaixo.
    m.faixas({18: (22, 27), 19: (22, 28), 20: (23, 28), 21: (24, 29), 22: (24, 29), 23: (25, 29), 24: (25, 30),
              25: (25, 30), 26: (25, 30), 27: (26, 31), 28: (26, 31), 29: (26, 31), 30: (26, 32), 31: (27, 32),
              32: (27, 32), 33: (28, 32), 34: (29, 31)}, 'g')
    # Capuz caído atrás do pescoço.
    m.faixas({16: (22, 26), 17: (21, 27), 18: (20, 28), 19: (21, 28)}, 'J')
    pernas(m, cano_alto=True)
    tronco(m, 'R', y1=29)
    m.faixas({19: (17, 21), 20: (16, 20)}, 'J')           # gola do capuz na frente
    braco(m, manga='R', punho='r', antebraco='F')
    cinto(m, y=28)
    # Alça da bolsa, do ombro até o quadril de trás.
    for i in range(9):
        m.px(18 + i, 20 + i, 'L'); m.px(19 + i, 20 + i, 'L')
    m.faixas({28: (25, 29), 29: (25, 29), 30: (25, 29), 31: (26, 28)}, 'b')   # bolsa
    return m

# ---- Armaduras -------------------------------------------------------------------------

def armadura_couro():
    """Couraça de couro com tiras, ombreira redonda e braçadeira."""
    m = Mascara()
    pernas(m, calca='U', calca_tras='u', cano_alto=True)
    tronco(m, 'N')
    m.faixas({18: (17, 24)}, 'C')                         # gola da camisa por baixo
    for y in (21, 24): m.faixa(y, 15, 26, 'L')            # tiras
    cinto(m)
    m.faixas({29: (15, 26), 30: (15, 26), 31: (16, 25)}, 'v')   # saiote de couro
    # Ombreira e braço com braçadeira de couro.
    m.faixas({19: (20, 25), 20: (19, 26), 21: (19, 26), 22: (20, 25)}, 'V')
    m.px(22, 20, 'Q')
    m.faixas({23: (20, 24)}, 'C')
    m.faixas({24: (12, 17), 25: (12, 22), 26: (12, 21)}, 'v')
    m.faixas({24: (15, 15), 25: (15, 15), 26: (15, 15)}, 'L')
    return m

def armadura_malha():
    """Cota de malha com sobreveste azul e cinto."""
    m = Mascara()
    pernas(m, calca='M', calca_tras='m', cano_alto=True)
    tronco(m, 'M', y1=31)
    m.faixas({17: (19, 24), 18: (17, 25)}, 'M')           # gorjal de malha
    # Sobreveste (tabardo) por cima, com um emblema dourado.
    for y in range(20, 32): m.faixa(y, 16, 23, 'D')
    m.faixas({24: (18, 20), 25: (18, 20), 26: (19, 19)}, 'Q')
    cinto(m, y=28)
    # Manga de malha inteira até o punho, com luva de couro.
    m.faixas({20: (21, 24), 21: (20, 25), 22: (20, 25), 23: (20, 24), 24: (20, 24)}, 'M')
    m.faixas({24: (12, 17), 25: (12, 22), 26: (12, 21)}, 'M')
    return m

# ---- Armas -----------------------------------------------------------------------------

def arma_forcado():
    m = Mascara()
    for y in range(10, 44): m.faixa(y, 9, 10, 'X')
    for y in range(1, 7): m.px(7, y, 'Y'); m.px(12, y, 'Y')
    for y in range(0, 7): m.faixa(y, 9, 10, 'Y')
    m.faixa(6, 7, 12, 'Y'); m.faixa(7, 8, 11, 'Y'); m.faixa(8, 9, 10, 'Y'); m.faixa(9, 9, 10, 'Y')
    return m

def arma_espada():
    m = Mascara()
    m.px(9, 2, 'Y'); m.px(10, 2, 'Y')
    for y in range(3, 22): m.faixa(y, 9, 10, 'Y')
    m.faixa(1, 9, 10, 'Y')
    m.faixas({22: (6, 13), 23: (6, 13)}, 'Q')             # guarda
    for y in range(24, 29): m.faixa(y, 9, 10, 'z')        # empunhadura
    m.faixas({29: (8, 11), 30: (9, 10)}, 'Q')              # pomo
    return m

def arma_machado():
    m = Mascara()
    for y in range(5, 37): m.faixa(y, 9, 10, 'X')
    # Lâmina para a frente, mais larga no fio, e um esporão curto atrás.
    m.faixas({5: (6, 8), 6: (5, 10), 7: (4, 10), 8: (4, 10), 9: (4, 10), 10: (5, 10), 11: (6, 8)}, 'Y')
    m.faixas({7: (11, 12), 8: (11, 13), 9: (11, 12)}, 'Y')
    m.faixa(4, 9, 10, 'Y')
    return m

def mao():
    m = Mascara()
    for y in range(24, 28): m.faixa(y, 8, 11, 'f')
    return m

ROUPAS = {
    'lenhador': roupa_lenhador, 'lavrador': roupa_lavrador, 'andarilho': roupa_andarilho,
    'couro': armadura_couro, 'malha': armadura_malha,
}
ARMAS = {'forcado': arma_forcado, 'espada': arma_espada, 'machado': arma_machado}
