"""Núcleo das camadas do herói: materiais, sombreamento automático, composição e prévia.

Cada peça é desenhada como texto com uma legenda própria. A legenda liga cada caractere a um
material (sombreado sozinho, com luz vindo do alto à esquerda) ou a um tom fixo de uma rampa.
"""
from PIL import Image

# Rampas de cor, do escuro ao claro.
RAMPAS = {
    'pele':      [0x6E3E24, 0xAE6E44, 0xD69A68, 0xEEBE8E],
    'cabelo':    [0x2E1A10, 0x5A3418, 0x885224, 0xB07636],
    'olho':      [0x1A1420],
    'branco':    [0xF8F8F8],
    'contorno':  [0x1A1420],
    'creme':     [0x6E6250, 0xB4A486, 0xDCCDAE, 0xF4ECD6],
    'couro':     [0x3C2416, 0x664026, 0x925E36, 0xBC844C, 0xDCAE72],
    'couro_esc': [0x1C1410, 0x30241A, 0x4A3826, 0x685038, 0x8A7050],
    'vermelho':  [0x5A1418, 0x8E2228, 0xC43834, 0xEC6450, 0xFFA088],
    'calca':     [0x24180F, 0x3A2A1E, 0x54402E, 0x705A44],
    'bota':      [0x1C120A, 0x3A2416, 0x5E3C24, 0x845A38],
    'ouro':      [0x4E300C, 0x8A5A16, 0xC8922A, 0xF0CC5A, 0xFFF4B8],
    'madeira':   [0x3A2210, 0x5E3A1C, 0x86582C, 0xB0803E, 0xD0A462],
    'ferro':     [0x30363E, 0x56606C, 0x8A96A2, 0xC4CED8, 0xF2F6FA],
    'aco':       [0x232838, 0x434C64, 0x6E7C98, 0xA6B4CC, 0xE4ECF8],
    'azul':      [0x1C2A5A, 0x2E4C96, 0x4A74C8, 0x80A8EA],
    'palha':     [0x7A5A1E, 0xB8903A, 0xE2C060, 0xF8E49A],
    'verde':     [0x14301E, 0x24502C, 0x3A7438, 0x5C9C4A],
    'ferrugem':  [0x4A1C10, 0x7E3418, 0xB05226, 0xD8783A],
    'malha':     [0x2C3038, 0x50565E, 0x80868E, 0xB4BAC0],
    'tabardo':   [0x101C40, 0x1C3470, 0x2E54A6, 0x5C86D6, 0x9CC0F4],
    'ardosia':   [0x1E2430, 0x323A4C, 0x4A5468, 0x6A748A],
    'gema':      [0x4A0618, 0x8E1230, 0xD8304C, 0xFF8C9C, 0xFFE4E8],
    'pelo':      [0x4A3C30, 0x7A6650, 0xA8927A, 0xD2C2A6, 0xF0E6D2],
    'musgo':     [0x0E1A12, 0x1C3022, 0x2E4A34, 0x46684A, 0x6A8C66],
    'purpura':   [0x1E0E2C, 0x3A1A52, 0x5C2C7E, 0x8446AA, 0xB078D2],
    'linho':     [0x5A5870, 0x9294AC, 0xC4C8DA, 0xEEF0FA, 0xFCFCFF],
    'cristal':   [0x0E3A5A, 0x1E7AAE, 0x48BEE8, 0xA8ECFF, 0xFFFFFF],
    'corda':     [0x6A5434, 0xA88E5E, 0xD8C694, 0xF4EAC8],
    # Rampas das armaduras novas (uma ou mais por conjunto).
    'gambao':    [0x46301A, 0x6E4E2A, 0x987040, 0xC09A5E, 0xE2C488],
    'prata':     [0x262C44, 0x48546E, 0x7686A6, 0xB2C0DC, 0xEEF4FE],
    'noite':     [0x0A0E24, 0x161E44, 0x24326A, 0x384E92, 0x5670BA],
    'luar':      [0x6A6650, 0xB0AA86, 0xE4DEB8, 0xFFFAE2],
    'alvo':      [0x6C6878, 0xA8A6B4, 0xD6D4DE, 0xF2F0F6, 0xFFFFFE],
    'dragao':    [0x180A0E, 0x341218, 0x5A1C22, 0x88302C, 0xB84E38],
    'osso':      [0x584C38, 0x968A6A, 0xCCC09E, 0xF0E8D0],
    'brasa':     [0x862808, 0xDA5E18, 0xFFAE3E, 0xFFEE9E],
    'cru':       [0x56422E, 0x866A4A, 0xB29266, 0xD8BC92, 0xF2DEBA],
    'lobo':      [0x1C1E26, 0x363A46, 0x585C6A, 0x888C98, 0xBEC2CA],
    'serpe':     [0x082224, 0x103C3C, 0x1C5C58, 0x328278, 0x5AAC9A],
    'membrana':  [0x180E2E, 0x2C1A4C, 0x46306C, 0x664A8E, 0x8E6EB2],
    'carvao':    [0x0E0C10, 0x1E1A20, 0x302A32, 0x463E48, 0x605662],
    'aniagem':   [0x4C402E, 0x7C6A4C, 0xAC9872, 0xD2C09A, 0xECDEBE],
    'anil':      [0x0E1636, 0x1A2A5C, 0x2A4288, 0x4260B2, 0x6A88D6],
    'feltro':    [0x22160E, 0x3C281A, 0x5A3E2E, 0x7A5842, 0x9E7C60],
    'celeste':   [0x2A486C, 0x4C7CA8, 0x82B2D8, 0xBCDAF0, 0xECF6FE],
    'estelar':   [0x0A0818, 0x161230, 0x241E4A, 0x363068, 0x504890],
    'bronze':    [0x3A2010, 0x6A3E1C, 0x9C6630, 0xC8944C, 0xEEC27E],
    'folha':     [0x10280E, 0x1E4416, 0x30661E, 0x4C8C2C, 0x78B44A],
    'obsidiana': [0x08060E, 0x151124, 0x251E38, 0x3C3354, 0x6A6090],
    'areia':     [0x6A4E2C, 0x9E7C4C, 0xC8A672, 0xE6CC98, 0xFAEACA],
    'acafrao':   [0x5A2406, 0x96420C, 0xD06A16, 0xF09A36, 0xFFCC6E],
    'coral':     [0x5C1A24, 0x9A2E38, 0xD25048, 0xF2866A, 0xFFC4A2],
    'vinho':     [0x2A0A14, 0x4A1424, 0x6E2034, 0x983048, 0xC45064],
    # Marcadora da gema de tier: o jogo troca estas cores pelas do tier da peça (gemas.py).
    'tier':      [0x3D0A3E, 0x7A1A7C, 0xC040C2, 0xF4A0F6],
}

class Material:
    def __init__(self, rampa, base=2, textura=None, contato='*', luz=True):
        self.rampa, self.base, self.textura, self.contato, self.luz = rampa, base, textura, contato, luz

# Materiais com sombreamento automático. 'contato' diz contra o que o material ganha uma linha
# escura (embaixo ou à direita): '*' contra qualquer outro material, ou um conjunto de nomes.
MATERIAIS = {}
def mat(nome, *args, **kw): MATERIAIS[nome] = Material(*args, **kw)

class Camada:
    """Uma peça: uma grade de materiais (nome) ou tons fixos (rampa, índice)."""
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.g = [[None] * w for _ in range(h)]
    def ok(self, x, y): return 0 <= x < self.w and 0 <= y < self.h
    def px(self, x, y, v):
        if self.ok(x, y): self.g[y][x] = v
    def get(self, x, y): return self.g[y][x] if self.ok(x, y) else None
    def apagar(self, x, y): self.px(x, y, None)
    def desenho(self, legenda, linhas, x0=0, y0=0):
        """Linhas de texto (com régua opcional). '.' e ' ' não pintam; '-' apaga."""
        for j, l in enumerate(linhas):
            for i, c in enumerate(l):
                if c in '. ': continue
                if c == '-': self.apagar(x0 + i, y0 + j); continue
                self.px(x0 + i, y0 + j, legenda[c])
    def segmentos(self, legenda, tabela):
        """tabela: {y: [(x0, 'texto'), ...]}"""
        for y, segs in tabela.items():
            if isinstance(segs, tuple): segs = [segs]
            for x0, s in segs:
                for i, c in enumerate(s):
                    if c in '. ': continue
                    if c == '-': self.apagar(x0 + i, y); continue
                    self.px(x0 + i, y, legenda[c])
    def copia(self):
        c = Camada(self.w, self.h); c.g = [r[:] for r in self.g]; return c
    def deslocada(self, dx, dy, w=None, h=None):
        c = Camada(w or self.w, h or self.h)
        for y in range(self.h):
            for x in range(self.w):
                if self.g[y][x] is not None: c.px(x + dx, y + dy, self.g[y][x])
        return c
    def pixels(self):
        for y in range(self.h):
            for x in range(self.w):
                if self.g[y][x] is not None: yield x, y, self.g[y][x]

def empilhar(camadas, w, h):
    m = Camada(w, h)
    for c in camadas:
        for x, y, v in c.pixels(): m.g[y][x] = v
    return m

def _ruido(x, y):
    n = (x * 374761393 + y * 668265263) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return (n ^ (n >> 16)) & 0xFF

def sombrear(m):
    """Devolve uma grade de (rampa, índice)."""
    out = Camada(m.w, m.h)
    for y in range(m.h):
        for x in range(m.w):
            v = m.g[y][x]
            if v is None: continue
            if isinstance(v, tuple):
                out.g[y][x] = v; continue
            mt = MATERIAIS[v]
            n = len(RAMPAS[mt.rampa])
            cima, esq, baixo, dir_ = m.get(x, y - 1), m.get(x - 1, y), m.get(x, y + 1), m.get(x + 1, y)
            i = mt.base
            if mt.luz:
                borda_baixo = baixo != v or dir_ != v
                borda_cima = cima != v or esq != v
                if borda_baixo and not borda_cima: i -= 1
                elif borda_cima and not borda_baixo: i += 1
            t = mt.textura
            if t == 'aneis' and (x + y) % 2 == 0 and i >= mt.base: i -= 1
            if t == 'tranca' and (x + 2 * y) % 4 == 0 and i >= mt.base: i -= 1
            if t == 'pregas' and x % 3 == 0 and i >= mt.base: i -= 1
            if t == 'pelo' and _ruido(x, y) < 90: i += (1 if _ruido(y, x) < 128 else -1)
            if t == 'fios' and y % 2 == 0 and i >= mt.base: i -= 1
            if t == 'escamas':
                k = (x + 2 * ((y // 2) % 2)) % 4
                if y % 2 == 1 and k == 0: i -= 1
                elif y % 2 == 0 and k == 1 and i <= mt.base: i += 1
            if t == 'acolchoado' and ((x + y) % 4 == 0 or (x - y) % 4 == 0) and i >= mt.base: i -= 1
            if t == 'estrelas':
                r = _ruido(x * 3 + 1, y * 5 + 2)
                if r < 10: i = n - 1
                elif r < 22: i = max(i, mt.base + 1)
            def toca(o):
                if o is None or o == v: return False
                if mt.contato == '*': return True
                if not mt.contato: return False
                nome = o if isinstance(o, str) else None
                return nome in mt.contato
            if toca(baixo) or toca(dir_): i = min(i, 0) if mt.base <= 2 else min(i, mt.base - 2)
            out.g[y][x] = (mt.rampa, max(0, min(n - 1, i)))
    return out

def extrair(sombreada, camada):
    c = Camada(camada.w, camada.h)
    for x, y, _ in camada.pixels(): c.g[y][x] = sombreada.g[y][x]
    return c

def contornar(c, cor=('contorno', 0)):
    orig = [r[:] for r in c.g]
    for y in range(c.h):
        for x in range(c.w):
            if orig[y][x] is not None: continue
            for a, b in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                if 0 <= a < c.w and 0 <= b < c.h and orig[b][a] is not None and orig[b][a] != ('sombra', 0):
                    c.g[y][x] = cor; break
    return c

def cor(v, trocas=None):
    rampa, i = v
    if trocas and rampa in trocas: return trocas[rampa][min(i, len(trocas[rampa]) - 1)]
    return RAMPAS[rampa][i]

def imagem(c, zoom=1, fundo=None, trocas=None):
    img = Image.new('RGBA', (c.w * zoom, c.h * zoom), fundo or (0, 0, 0, 0))
    px = img.load()
    for x, y, v in c.pixels():
        k = cor(v, trocas)
        rgb = ((k >> 16) & 255, (k >> 8) & 255, k & 255, 255)
        for yy in range(zoom):
            for xx in range(zoom):
                px[x * zoom + xx, y * zoom + yy] = rgb
    return img

def regua(w):
    return ''.join(str(x // 10) for x in range(w)) + '\n' + ''.join(str(x % 10) for x in range(w))
