"""Ferramentas para desenhar sprites em grade de caracteres e ver a prévia."""
from PIL import Image

class Grade:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.g = [['.'] * w for _ in range(h)]
    def ok(self, x, y): return 0 <= x < self.w and 0 <= y < self.h
    def get(self, x, y): return self.g[y][x] if self.ok(x, y) else '.'
    def px(self, x, y, c):
        if self.ok(x, y): self.g[y][x] = c
    def pxs(self, pontos, c):
        for x, y in pontos: self.px(x, y, c)
    def linha(self, x0, y0, x1, y1, c, so_onde=None):
        dx, dy = abs(x1 - x0), -abs(y1 - y0)
        sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
        e = dx + dy
        while True:
            if so_onde is None or self.get(x0, y0) in so_onde: self.px(x0, y0, c)
            if x0 == x1 and y0 == y1: break
            e2 = 2 * e
            if e2 >= dy: e += dy; x0 += sx
            if e2 <= dx: e += dx; y0 += sy
    def poligono(self, pts, c, so_onde=None):
        ys = [p[1] for p in pts]
        for y in range(int(min(ys)), int(max(ys)) + 1):
            yc = y + 0.5
            cortes = []
            for i in range(len(pts)):
                x0, y0 = pts[i]; x1, y1 = pts[(i + 1) % len(pts)]
                if (y0 <= yc < y1) or (y1 <= yc < y0):
                    cortes.append(x0 + (yc - y0) / (y1 - y0) * (x1 - x0))
            cortes.sort()
            for k in range(0, len(cortes) - 1, 2):
                import math
                for x in range(math.ceil(cortes[k] - 0.5), math.floor(cortes[k + 1] - 0.5) + 1):
                    if so_onde is None or self.get(x, y) in so_onde: self.px(x, y, c)
    def elipse(self, cx, cy, rx, ry, c, so_onde=None):
        for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
            for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
                nx = (x + 0.5 - cx) / rx; ny = (y + 0.5 - cy) / ry
                if nx * nx + ny * ny <= 1 and (so_onde is None or self.get(x, y) in so_onde): self.px(x, y, c)
    def espelhar(self, meio_esq):
        """Copia a metade esquerda (colunas 0..meio_esq) para a direita, espelhada."""
        for y in range(self.h):
            for x in range(meio_esq + 1):
                self.g[y][self.w - 1 - x] = self.g[y][x]
    def contornar(self, c='k', ignorar='.~', diagonais=False):
        orig = [row[:] for row in self.g]
        def opaco(x, y):
            return 0 <= x < self.w and 0 <= y < self.h and orig[y][x] not in ignorar
        for y in range(self.h):
            for x in range(self.w):
                if orig[y][x] not in '.~': continue
                viz = [(x-1,y),(x+1,y),(x,y-1),(x,y+1)]
                if diagonais: viz += [(x-1,y-1),(x+1,y-1),(x-1,y+1),(x+1,y+1)]
                if any(opaco(a, b) for a, b in viz): self.g[y][x] = c
    def texto(self): return '\n'.join(''.join(r) for r in self.g)

def de_texto(s):
    linhas = [l.rstrip() for l in s.strip('\n').split('\n')]
    linhas = [l.strip() for l in linhas if l.strip()]
    w = max(len(l) for l in linhas)
    g = Grade(w, len(linhas))
    for y, l in enumerate(linhas):
        for x, c in enumerate(l): g.g[y][x] = c
    return g

def previa(grade, paleta, arquivo, zoom=8, fundo=(60, 140, 70), xadrez=False):
    w, h = grade.w, grade.h
    img = Image.new('RGB', (w * zoom, h * zoom), fundo)
    px = img.load()
    for y in range(h):
        for x in range(w):
            c = grade.g[y][x]
            for yy in range(zoom):
                for xx in range(zoom):
                    if c == '.':
                        if xadrez and ((x + y) % 2 == 0): px[x*zoom+xx, y*zoom+yy] = tuple(max(0, v - 12) for v in fundo)
                        continue
                    cor = paleta[c]
                    if len(cor) == 4:
                        a = cor[3] / 255
                        f = px[x*zoom+xx, y*zoom+yy]
                        px[x*zoom+xx, y*zoom+yy] = tuple(int(f[i] * (1 - a) + cor[i] * a) for i in range(3))
                    else:
                        px[x*zoom+xx, y*zoom+yy] = cor
    img.save(arquivo)

def hexrgb(v): return ((v >> 16) & 255, (v >> 8) & 255, v & 255)
