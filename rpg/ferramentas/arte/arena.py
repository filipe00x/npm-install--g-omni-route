"""Herói pequeno da arena (de lado, virado para a direita), em camadas, e prévia."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from nucleo import RAMPAS, Camada, contornar, imagem
from PIL import Image

AW, AH = 22, 26
# Tons fixos: letra -> (rampa, índice)
T = {
    'n': ('cabelo', 0), 'h': ('cabelo', 1), 'H': ('cabelo', 2), 'i': ('cabelo', 3),
    'q': ('pele', 0), 'S': ('pele', 1), 's': ('pele', 2), 'l': ('pele', 3),
    'e': ('olho', 0), 'w': ('branco', 0),
    'c': ('creme', 1), 'C': ('creme', 2), 'K': ('creme', 3),
    'x': ('couro', 0), 'v': ('couro', 1), 'V': ('couro', 2), 'u': ('couro', 3),
    'r': ('vermelho', 1), 'R': ('vermelho', 2), 'j': ('vermelho', 3),
    'Q': ('ouro', 3), 'G': ('ouro', 2), 'g': ('ouro', 1),
    'p': ('calca', 1), 'P': ('calca', 2), 'y': ('calca', 3),
    'o': ('bota', 1), 'O': ('bota', 2), 'b': ('bota', 0), 'B': ('bota', 3),
    'A': ('aco', 4), 'a': ('aco', 3), 'Z': ('aco', 2), 'z': ('aco', 1),
    'm': ('madeira', 1), 'M': ('madeira', 2),
}

def camada(linhas, legenda=T, dx=0, dy=0):
    c = Camada(AW, AH)
    for y, l in enumerate(linhas):
        for x, ch in enumerate(l):
            if ch in '. ': continue
            c.px(x + dx, y + dy, legenda[ch])
    return c

# Corpo: cabeça (cabelo + rosto), pescoço e mão de trás. Coordenadas na tela 22x26.
CABELO = [
    "......................",   # 0
    ".........h..h.........",   # 1
    ".......hhHhhHh........",   # 2
    "......hHHiHHiHh.......",   # 3
    ".....hHHiiHHHHHh......",   # 4
    "....hHHHHiHHHHHHh.....",   # 5
    "...nhHHHHHHHHHHHHh....",   # 6
    "....hHHHHHHhHHHhHHh...",   # 7
    "...nhHHHHHh...h...h...",   # 8
    "....hHHHHh............",   # 9
    ".....hHHh.............",   # 10
    "......hh..............",   # 11
]
ROSTO = [
    "", "", "", "", "", "", "", "",
    "...........sssHssss...",   # 8
    "..........qsslssses...",   # 9
    "..........qSsssssesl..",   # 10
    ".........hSSssssssss..",   # 11
    "..........SSSssssssq..",   # 12
    "...........qSSSSSq....",   # 13
]
LENHADOR = [
    "", "", "", "", "", "", "", "", "", "", "", "", "", "",
    "..........rRRRRj......",   # 14 lenço
    ".....jRrrRRRRRRRj.....",   # 15
    "......rrvVCKKCCVr.....",   # 16
    "........vVCKKCCVV.....",   # 17
    "........vVCCKCCVV.....",   # 18
    "........vVCcCCcVV.....",   # 19
    "........xxxxQGxxx.....",   # 20 cinto
    "........pPPPPPPPp.....",   # 21
    ".......pPPP..pPPP.....",   # 22
    ".......oOOO..oOOB.....",   # 23
    "......oOOOO..oOOOOB...",   # 24
]
MAO = [
    "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "",
    "...............Vv.....",   # 16 ombro
    "...............VVv....",   # 17 braço
    "................Ssl...",   # 18 mão
]
ESPADA = [
    "", "", "", "", "",
    ".....................A",   # 5
    "....................AZ",   # 6
    "...................AZ.",   # 7
    "..................AZ..",   # 8
    ".................AZ...",   # 9
    "................AZ....",   # 10
    "...............AZ.....",   # 11
    "..............AZ......",   # 12
    "...........g.AZ.......",   # 13
    "............GZ........",   # 14
    "...........gGGG.......",   # 15
    "..........mM..gG......",   # 16
    ".........mM...........",   # 17
    "........gG............",   # 18
]

def heroi(*camadas):
    m = Camada(AW, AH)
    for c in camadas:
        for x, y, v in c.pixels(): m.g[y][x] = v
    return contornar(m)

def folha(figs, arq, zoom=8, fundo=(76, 158, 68, 255)):
    ims = [imagem(f, zoom, fundo) for f in figs]
    w = max(f.w for f in figs) * zoom + 8
    out = Image.new('RGBA', (len(ims) * w, max(f.h for f in figs) * zoom), fundo)
    for i, im in enumerate(ims): out.paste(im, (i * w, 0))
    out.save(arq)

if __name__ == '__main__':
    base = [camada(CABELO), camada(ROSTO), camada(LENHADOR)]
    f1 = heroi(*base, camada(ESPADA), camada(MAO))
    folha([f1], caminho_previa('teste_arena.png'))
    print('ok')
