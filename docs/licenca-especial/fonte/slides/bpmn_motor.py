"""Motor de diagramas BPMN no padrão visual do Bizagi Modeler.

A partir de um modelo (raias, colunas, elementos e fluxos) e de uma geometria, gera:
  * a figura PNG;
  * o arquivo BPMN 2.0 com diagrama (DI), importável no Bizagi Modeler (Exportar/Importar > Importar > BPMN).
Todas as medidas da geometria estão em px do diagrama; a figura é gravada com 2 px de imagem por px do diagrama.
"""
import glob
import math
from xml.sax.saxutils import escape

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
from matplotlib import font_manager as fm
from matplotlib.patches import Arc, Circle, Ellipse, FancyBboxPatch, Polygon, Rectangle

INK, LINE, SEP = "#1E1E1E", "#3C3C3C", "#9AA7B6"
BAND, HEAD = "#F3F6FA", "#E6EDF6"
NAVY, SUB = "#16324F", "#3F5872"
DUE = "#03689A"
STYLE = {  # borda, topo do degradê, base do degradê, espessura relativa
    "task": ("#03689A", "#FFFFFF", "#D6E6F5", 1.0),
    "nva": ("#B03A3A", "#FFFFFF", "#F5D2CC", 1.0),
    "start": ("#62A716", "#FFFFFF", "#D3EFA0", 1.1),
    "end": ("#990000", "#FFFFFF", "#F0B4B4", 2.4),
    "timer": ("#3F6E9E", "#FFFFFF", "#DDE9F6", 0.95),
    "gateway": ("#B39A00", "#FFFFFF", "#FFF0A0", 1.0),
    "store": ("#6B7785", "#FFFFFF", "#E3E8EE", 0.9),
}
TASKS = ("task", "nva", "user", "send")
FONT = "IBM Plex Sans"
FONT_SB = "IBM Plex Sans SmBld"


def registrar_fontes(pasta):
    for p in glob.glob(f"{pasta}/*.ttf"):
        fm.fontManager.addfont(p)
    plt.rcParams["font.family"] = FONT


class Diagrama:
    def __init__(self, modelo, geo):
        self.m, self.g = modelo, geo
        g = geo
        fixed = sum(g["N"] + extra for kind, extra in modelo["cols"] if kind == "n")
        n_w = sum(1 for kind, _ in modelo["cols"] if kind == "w")
        self.x0 = g["pool_band"] + g["lane_band"] + g["x_pad"]
        self.WD = (g["W"] - self.x0 - g["right_pad"] - fixed) / n_w
        self.edges = [self.x0]
        for kind, extra in modelo["cols"]:
            self.edges.append(self.edges[-1] + (self.WD if kind == "w" else g["N"] + extra))
        self.cx = [(a + b) / 2 for a, b in zip(self.edges, self.edges[1:])]
        self.W = g["W"]
        self.lane = {}
        y = g["hdr"]
        for key, _, _ in modelo["lanes"]:
            h = g["lanes"].get(key, g["lanes"]["default"])
            self.lane[key] = (y, h)
            y += h
        self.H = y

    # ---------------------------------------------------------------- geometria
    def row(self, lane, row="mid"):
        y0, h = self.lane[lane]
        return y0 + self.g["rows"].get(lane, {}).get(row, h / 2)

    def size(self, kind):
        g = self.g
        if kind in TASKS:
            return g["TW"], g["TH"]
        if kind == "gateway":
            return g["GW"], g["GW"]
        if kind == "store":
            return g["DSW"], g["DSH"]
        return g["EV"], g["EV"]

    def center(self, n):
        if n in self.m["nodes"]:
            nd = self.m["nodes"][n]
            return self.cx[nd["col"]], self.row(nd["lane"], nd.get("row", "mid"))
        if n in self.m.get("stores", {}):
            s = self.m["stores"][n]
            return self.cx[s["col"]], self.row(s["lane"], s.get("row", "mid"))
        a = self.m["annotations"][n]
        x, y, w, h = self.box(n)
        return x + w / 2, y + h / 2

    def kind(self, n):
        if n in self.m["nodes"]:
            return self.m["nodes"][n]["kind"]
        return "store" if n in self.m.get("stores", {}) else "annotation"

    def box(self, n):
        if n in self.m.get("annotations", {}):
            a = self.m["annotations"][n]
            x = self.edges[a["col_from"]] + 6
            w = self.edges[a["col_to"] + 1] - 6 - x
            h = a["lines"] * self.g["font"]["annot"] * 1.3 + 14
            return x, self.row(a["lane"], a.get("row", "mid")) - h / 2, w, h
        xc, yc = self.center(n)
        w, h = self.size(self.kind(n))
        return xc - w / 2, yc - h / 2, w, h

    def port(self, n, side, at=None):
        x, y, w, h = self.box(n)
        p = {"l": (x, y + h / 2), "r": (x + w, y + h / 2), "t": (x + w / 2, y), "b": (x + w / 2, y + h)}[side]
        if at is not None:  # ponto da borda alinhado a outro elemento
            p = (self.center(at)[0], p[1]) if side in "tb" else (p[0], self.center(at)[1])
        return p

    def coord(self, spec, axis):
        t = spec[0]
        if t == "c":
            return self.cx[spec[1]]
        if t == "e":
            return self.edges[spec[1]]
        if t == "n":
            return self.center(spec[1])[axis]
        if t == "r":
            return self.row(spec[1], spec[2] if len(spec) > 2 else "mid")
        raise ValueError(spec)

    def path(self, a, sa, b, sb, via=()):
        pts = [self.port(a, sa)]
        pts += [(self.coord(xs, 0), self.coord(ys, 1)) for xs, ys in via]
        pts.append(self.port(b, sb))
        return pts

    def label_spot(self, n):
        x, y, w, h = self.box(n)
        pos = self.m["nodes"][n].get("lp", "below") if n in self.m["nodes"] else "below"
        xc, yc = self.center(n)
        if pos == "above":
            return xc, y - 4, "center", "bottom"
        if pos == "right":
            return x + w + 7, yc, "left", "center"
        if pos == "below-right":
            return x + w + 2, yc + 8, "left", "top"
        return xc, y + h + 4, "center", "top"

    # ---------------------------------------------------------------- desenho
    def render(self, png):
        g, m = self.g, self.m
        F = g["font"]
        k = g["k"]
        dpi = 200
        fig = plt.figure(figsize=(self.W / 100, self.H / 100), dpi=dpi)
        ax = fig.add_axes([0, 0, 1, 1])
        ax.set_xlim(0, self.W)
        ax.set_ylim(self.H, 0)
        ax.axis("off")
        pt = lambda px: px * 0.72        # 1 px do diagrama = 1/100 pol
        lw = pt(g["lw"])
        xl = g["pool_band"] + g["lane_band"]

        def grad(patch, x, y, w, h, top, bot):
            c1, c2 = (np.array(matplotlib.colors.to_rgb(c)) for c in (top, bot))
            t = np.linspace(0, 1, 64)[:, None]
            img = (c1 * (1 - t) + c2 * t)[:, None, :].repeat(2, axis=1)
            im = ax.imshow(img, extent=(x, x + w, y + h, y), aspect="auto", zorder=patch.get_zorder() - 0.01,
                           interpolation="bilinear")
            im.set_clip_path(patch)

        def shadow(mk):
            s = mk(2.2 * k, 2.6 * k)
            s.set_facecolor((0, 0, 0, 0.12)); s.set_edgecolor("none"); s.set_zorder(4.4)
            ax.add_patch(s)

        def arrow(pts, color=LINE, dashed=False, head="filled"):
            ex, ey = pts[-1]
            px_, py_ = pts[-2]
            ang = math.atan2(ey - py_, ex - px_)
            L, Wd = 10 * k, 4 * k
            stop = 0 if head == "none" else L * (0.15 if head == "open" else 0.8)
            xs = [p[0] for p in pts[:-1]] + [ex - stop * math.cos(ang)]
            ys = [p[1] for p in pts[:-1]] + [ey - stop * math.sin(ang)]
            ax.plot(xs, ys, color=color, lw=lw * (0.9 if dashed else 1), zorder=4, solid_joinstyle="miter",
                    linestyle=(0, (1.3, 2.3)) if dashed else "-")
            if head == "none":
                return
            tip = [(ex - L * math.cos(ang) + Wd * math.sin(ang), ey - L * math.sin(ang) - Wd * math.cos(ang)),
                   (ex, ey),
                   (ex - L * math.cos(ang) - Wd * math.sin(ang), ey - L * math.sin(ang) + Wd * math.cos(ang))]
            if head == "open":
                ax.plot(*zip(*tip), color=color, lw=lw * 0.9, zorder=4, solid_joinstyle="miter")
            else:
                ax.add_patch(Polygon(tip, closed=True, fc=color, ec=color, lw=0.3, zorder=4))

        # piscina, fases e raias
        ax.add_patch(Rectangle((0, 0), self.W, self.H, fc="white", ec="none", zorder=0.5))
        ax.add_patch(Rectangle((0, 0), g["pool_band"], self.H, fc=HEAD, ec="none", zorder=0.6))
        ax.add_patch(Rectangle((g["pool_band"], g["hdr"]), g["lane_band"], self.H - g["hdr"], fc=BAND, ec="none",
                               zorder=0.6))
        ax.add_patch(Rectangle((g["pool_band"], 0), self.W - g["pool_band"], g["hdr"], fc=HEAD, ec="none",
                               zorder=0.6))
        ax.text(g["pool_band"] / 2, self.H / 2, m["pool"], rotation=90, ha="center", va="center",
                fontsize=pt(F["pool"]), family=FONT_SB, color=NAVY, zorder=3)
        ax.text(xl - g["lane_band"] / 2, g["hdr"] / 2, m.get("hdr_label", "Fases"), rotation=90, ha="center",
                va="center", fontsize=pt(F["phase_sub"] * 0.9), color="#4A5B6D", zorder=3)
        for title, sub, c1, c2 in m["phases"]:
            a = xl if c1 == 0 else self.edges[c1]
            b = self.W if c2 == len(m["cols"]) - 1 else self.edges[c2 + 1]
            ax.text((a + b) / 2, g["hdr"] * 0.36, title, ha="center", va="center", fontsize=pt(F["phase"]),
                    family=FONT_SB, color=NAVY, zorder=3)
            ax.text((a + b) / 2, g["hdr"] * 0.72, sub, ha="center", va="center", fontsize=pt(F["phase_sub"]),
                    color=SUB, zorder=3)
            if c1:
                ax.plot([a, a], [0, g["hdr"]], color=SEP, lw=lw * 0.8, zorder=2)
                ax.plot([a, a], [g["hdr"], self.H], color=SEP, lw=lw * 0.7, ls=(0, (4, 3)), zorder=1)
        ax.plot([xl, xl], [0, g["hdr"]], color=SEP, lw=lw * 0.8, zorder=2)
        for key, label, _ in m["lanes"]:
            y0, h = self.lane[key]
            ax.plot([g["pool_band"], self.W], [y0, y0], color=LINE, lw=lw * 0.8, zorder=2)
            ax.text(xl - g["lane_band"] / 2, y0 + h / 2, label, rotation=90, ha="center", va="center",
                    fontsize=pt(F["lane"]), color=INK, linespacing=1.05, zorder=3)
        ax.plot([g["pool_band"]] * 2, [0, self.H], color=LINE, lw=lw, zorder=2)
        ax.plot([xl] * 2, [g["hdr"], self.H], color=LINE, lw=lw * 0.8, zorder=2)
        ax.add_patch(Rectangle((0.5, 0.5), self.W - 1, self.H - 1, fc="none", ec=LINE, lw=lw * 1.2, zorder=8))

        # fluxos, associações e rótulos dos fluxos
        for f in m["flows"]:
            pts = self.path(f["a"], f["sa"], f["b"], f["sb"], f.get("via", ()))
            arrow(pts)
            if f.get("name") and f.get("lab"):
                dx, dy, ha, va = f["lab"]
                ax.text(pts[0][0] + dx, pts[0][1] + dy, f["name"], ha=ha, va=va, fontsize=pt(F["flow"]),
                        color=INK, zorder=6)
        for gw, fid in m.get("default", {}).items():
            gx, gy = self.port(gw, next(f["sa"] for f in m["flows"] if f["id"] == fid))
            ax.plot([gx - 6 * k, gx + 6 * k], [gy + 12 * k, gy + 4 * k], color=LINE, lw=lw * 1.1, zorder=4)
        for a in m.get("assocs", []):
            pts = [self.port(a["a"], a["sa"], a.get("at")), self.port(a["b"], a["sb"], a.get("at"))]
            arrow(pts, color="#55606C", dashed=True, head="open" if a["kind"] == "data" else "none")

        texts = []
        # anotações
        for n, a in m.get("annotations", {}).items():
            x, y, w, h = self.box(n)
            tick = 12 * k
            ax.plot([x + tick, x, x, x + tick], [y, y, y + h, y + h], color="#55606C", lw=lw, zorder=5)
            ax.add_patch(Rectangle((x + 1, y), w - 1, h, fc=(1, 1, 1, 0.85), ec="none", zorder=4.8))
            ax.text(x + 10 * k, y + h / 2, a["text"], ha="left", va="center", fontsize=pt(F["annot"]),
                    color="#3D4752", linespacing=1.25, zorder=6)

        # repositórios de dados
        for n, s in m.get("stores", {}).items():
            x, y, w, h = self.box(n)
            e = h * 0.15
            ec, top, bot, lwm = STYLE["store"]

            def body(dx=0, dy=0):
                ts = np.linspace(math.pi, 0, 30)
                up = [(x + w / 2 + dx + w / 2 * math.cos(t), y + e / 2 + dy - e / 2 * math.sin(t)) for t in ts]
                lo = [(x + w / 2 + dx + w / 2 * math.cos(t), y + h - e / 2 + dy + e / 2 * math.sin(t))
                      for t in ts[::-1]]
                return Polygon(up + lo, closed=True)

            shadow(body)
            p = body()
            p.set_facecolor("none"); p.set_edgecolor(ec); p.set_linewidth(lw * lwm); p.set_zorder(5)
            ax.add_patch(p)
            grad(p, x, y, w, h, top, bot)
            ax.add_patch(Ellipse((x + w / 2, y + e / 2), w, e, fc="#F7F9FB", ec=ec, lw=lw * lwm, zorder=5.2))
            ts = np.linspace(math.pi, 0, 30)
            for j in (1, 2):
                ax.plot(x + w / 2 + w / 2 * np.cos(ts), y + e / 2 + 0.11 * h * j + e / 2 * np.sin(ts), color=ec,
                        lw=lw * 0.55, zorder=5.3)
            lx, ly, ha, va = self.label_spot(n)
            ax.text(lx, ly, s["label"], ha=ha, va=va, fontsize=pt(F["label"] * 0.95), color="#3D4752",
                    linespacing=1.05, zorder=6)

        # objetos de fluxo
        for n, nd in m["nodes"].items():
            kind = nd["kind"]
            x, y, w, h = self.box(n)
            xc, yc = self.center(n)
            if kind in TASKS:
                ec, top, bot, lwm = STYLE["nva" if kind == "nva" else "task"]
                mk = lambda dx=0, dy=0: FancyBboxPatch((x + dx, y + dy), w, h,
                                                       boxstyle=f"round,pad=0,rounding_size={8 * k}")
                shadow(mk)
                p = mk()
                p.set_facecolor("none"); p.set_edgecolor(ec); p.set_linewidth(lw * 1.15); p.set_zorder(5)
                ax.add_patch(p)
                grad(p, x, y, w, h, top, bot)
                icon = None
                ik = g.get("ik", k)
                if kind == "user":
                    icon = self._user_icon(ax, x + 6 * ik, y + 6 * ik, ik, lw)
                elif kind == "send":
                    icon = self._send_icon(ax, x + 6 * ik, y + 6 * ik, ik)
                if kind == "nva":
                    self._loop(ax, xc, y + h - 10 * k, k, lw, ec)
                lines = nd["label"].count("\n") + 1
                lh = F["task"] * 1.18
                block = lines * lh + (F["due"] * 1.2 if nd.get("due") else 0)
                lift = 6 * k if kind == "nva" else 0
                top_y = yc - block / 2 + 2 - lift
                tx = xc + (g.get("icon_shift", 0) if icon else 0)
                t = ax.text(tx, top_y, nd["label"], ha="center", va="top", fontsize=pt(F["task"]),
                            color="#111111", linespacing=1.12, zorder=6)
                texts.append((n, t, (x, y, w, h), icon))
                if nd.get("due"):
                    d = ax.text(tx, top_y + lines * lh + 1, nd["due"], ha="center", va="top",
                                fontsize=pt(F["due"]), family=FONT_SB, color=DUE, zorder=6)
                    texts.append((n, d, (x, y, w, h), None))
                continue
            ec, top, bot, lwm = STYLE[kind]
            if kind == "gateway":
                mk = lambda dx=0, dy=0: Polygon([(xc + dx, y + dy), (x + w + dx, yc + dy), (xc + dx, y + h + dy),
                                                 (x + dx, yc + dy)], closed=True)
                shadow(mk)
                p = mk()
                p.set_facecolor("none"); p.set_edgecolor(ec); p.set_linewidth(lw * lwm * 1.1); p.set_zorder(5)
                ax.add_patch(p)
                grad(p, x, y, w, h, top, bot)
                d = w * 0.17
                for s in (1, -1):
                    ax.plot([xc - d, xc + d], [yc - s * d, yc + s * d], color="#5A4D00", lw=lw * 1.8, zorder=6,
                            solid_capstyle="round")
            else:
                r = w / 2
                shadow(lambda dx, dy: Circle((xc + dx, yc + dy), r))
                p = Circle((xc, yc), r, fc="none", ec=ec, lw=lw * lwm * 1.1, zorder=5)
                ax.add_patch(p)
                grad(p, x, y, w, h, top, bot)
                if kind == "timer":
                    ax.add_patch(Circle((xc, yc), r * 0.81, fc="none", ec=ec, lw=lw * 0.9, zorder=6))
                    rc = r * 0.53
                    ax.add_patch(Circle((xc, yc), rc, fc="white", ec="#333333", lw=lw * 0.8, zorder=6))
                    for j in range(12):
                        a = j * math.pi / 6
                        ax.plot([xc + rc * math.cos(a), xc + rc * 0.75 * math.cos(a)],
                                [yc + rc * math.sin(a), yc + rc * 0.75 * math.sin(a)], color="#333333",
                                lw=lw * 0.5, zorder=7)
                    ax.plot([xc, xc], [yc, yc - rc * 0.8], color="#333333", lw=lw * 0.8, zorder=7)
                    ax.plot([xc, xc + rc * 0.6], [yc, yc + rc * 0.2], color="#333333", lw=lw * 0.8, zorder=7)
            lx, ly, ha, va = self.label_spot(n)
            strong = kind == "timer"
            ax.text(lx, ly, nd["label"], ha=ha, va=va, fontsize=pt(F["label"] * (1.05 if strong else 1)),
                    family=FONT_SB if strong else FONT, color=DUE if strong else INK, linespacing=1.08, zorder=6)

        # conferência: texto dentro da tarefa e longe do ícone
        fig.canvas.draw()
        rend = fig.canvas.get_renderer()
        inv = ax.transData.inverted()

        def ext(t):
            bb = t.get_window_extent(rend)
            (x0, y1), (x1, y0) = inv.transform([(bb.x0, bb.y0), (bb.x1, bb.y1)])
            return x0, x1, y0, y1

        problems = []
        for n, t, (x, y, w, h), icon in texts:
            x0, x1, y0, y1 = ext(t)
            if not (x0 > x + 4 and x1 < x + w - 4 and y0 > y + 2 and y1 < y + h - 2):
                problems.append((n, "vaza", round(x0 - x), round(x + w - x1), round(y0 - y), round(y + h - y1)))
            if icon:
                first = ax.text(*t.get_position(), t.get_text().split("\n")[0], ha="center", va="top",
                                fontsize=t.get_fontsize())
                fx0, _, fy0, fy1 = ext(first)
                first.remove()
                if fx0 < icon[2] + 3 and fy0 < icon[3]:
                    problems.append((n, "ícone", round(fx0 - icon[2])))
        if problems:
            raise SystemExit(f"{png}: {problems}")
        fig.savefig(png, dpi=dpi, facecolor="white")
        plt.close(fig)

    @staticmethod
    def _user_icon(ax, x, y, k, lw):
        s = k
        ax.add_patch(Ellipse((x + 7 * s, y + 13.2 * s), 13 * s, 9 * s, fc="white", ec=INK, lw=lw * 0.6, zorder=7))
        ax.add_patch(Rectangle((x, y + 13.2 * s), 14 * s, 5 * s, fc="white", ec="none", zorder=7.05))
        ax.plot([x + 0.5 * s, x + 0.5 * s, x + 13.5 * s, x + 13.5 * s],
                [y + 13.4 * s, y + 17.8 * s, y + 17.8 * s, y + 13.4 * s], color=INK, lw=lw * 0.6, zorder=7.1)
        ax.add_patch(Circle((x + 7 * s, y + 5.6 * s), 3.6 * s, fc="white", ec=INK, lw=lw * 0.6, zorder=7.2))
        ax.add_patch(Polygon([(x + 3.3 * s, y + 5.2 * s), (x + 4.2 * s, y + 2.4 * s), (x + 7 * s, y + 1.7 * s),
                              (x + 9.8 * s, y + 2.4 * s), (x + 10.7 * s, y + 5.2 * s), (x + 8.6 * s, y + 3.9 * s),
                              (x + 5.4 * s, y + 3.9 * s)], closed=True, fc=INK, ec=INK, lw=0.3, zorder=7.3))
        return (x, y, x + 14 * s, y + 18 * s)

    @staticmethod
    def _send_icon(ax, x, y, k):
        s = k
        ax.add_patch(Rectangle((x, y + 2 * s), 16 * s, 11 * s, fc=INK, ec=INK, lw=0.4, zorder=7))
        ax.plot([x + 0.4 * s, x + 8 * s, x + 15.6 * s], [y + 2.6 * s, y + 8.4 * s, y + 2.6 * s], color="white",
                lw=0.9, zorder=7.1)
        return (x, y, x + 16 * s, y + 13 * s)

    @staticmethod
    def _loop(ax, xc, yc, k, lw, color):
        """Marcador de atividade em laço (BPMN): seta circular no centro inferior da tarefa."""
        r = 5.5 * k
        ax.add_patch(Arc((xc, yc), 2 * r, 2 * r, theta1=-60, theta2=220, color=color, lw=lw * 1.1, zorder=7))
        a = math.radians(-60)
        ex, ey = xc + r * math.cos(a), yc + r * math.sin(a)
        tx, ty = math.sin(a), -math.cos(a)        # tangente no sentido de θ decrescente
        L = 4.6 * k
        nx, ny = -ty, tx
        ax.add_patch(Polygon([(ex + L * tx, ey + L * ty), (ex + 0.5 * L * nx, ey + 0.5 * L * ny),
                              (ex - 0.5 * L * nx, ey - 0.5 * L * ny)], closed=True, fc=color, ec=color, lw=0.3,
                             zorder=7))

    # ---------------------------------------------------------------- BPMN 2.0 + DI
    def bpmn(self, path):
        m = self.m
        tag = {"start": "startEvent", "end": "endEvent", "timer": "intermediateCatchEvent",
               "gateway": "exclusiveGateway", "user": "userTask", "send": "sendTask", "task": "task", "nva": "task"}
        inc = {n: [] for n in m["nodes"]}
        out = {n: [] for n in m["nodes"]}
        for f in m["flows"]:
            out[f["a"]].append(f["id"])
            inc[f["b"]].append(f["id"])
        L = ['<?xml version="1.0" encoding="UTF-8"?>',
             '<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL" '
             'xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI" '
             'xmlns:dc="http://www.omg.org/spec/DD/20100524/DC" xmlns:di="http://www.omg.org/spec/DD/20100524/DI" '
             f'id="Definicoes_{m["id"]}" targetNamespace="http://bpmn.io/schema/bpmn" exporter="bpmn_motor.py" '
             'exporterVersion="1.0">',
             '  <collaboration id="Colaboracao_1">',
             f'    <participant id="Piscina_1" name="{escape(m["pool"])}" processRef="Processo_1"/>',
             '  </collaboration>']
        if m.get("stores"):
            L.append('  <dataStore id="Planilha" name="Planilha de controle"/>')
        L += [f'  <process id="Processo_1" name="{escape(m["process"])}" isExecutable="false">',
              '    <laneSet id="Raias_1">']
        for i, (key, _, name) in enumerate(m["lanes"]):
            L.append(f'      <lane id="Raia_{key}" name="{escape(name)}">')
            L += [f"        <flowNodeRef>{n}</flowNodeRef>" for n, nd in m["nodes"].items() if nd["lane"] == key]
            L.append("      </lane>")
        L.append("    </laneSet>")
        for n, nd in m["nodes"].items():
            name = " ".join(nd["label"].split()) + (f' ({nd["due"]})' if nd.get("due") else "")
            dflt = f' default="{m["default"][n]}"' if n in m.get("default", {}) else ""
            L.append(f'    <{tag[nd["kind"]]} id="{n}" name="{escape(name)}"{dflt}>')
            L += [f"      <incoming>{f}</incoming>" for f in inc[n]]
            L += [f"      <outgoing>{f}</outgoing>" for f in out[n]]
            for a in m.get("assocs", []):
                if a["kind"] == "data" and a["a"] == n:
                    L.append(f'      <dataOutputAssociation id="{a["id"]}"><targetRef>{a["b"]}</targetRef>'
                             '</dataOutputAssociation>')
            if nd["kind"] == "nva":
                L.append(f'      <standardLoopCharacteristics id="{n}_Laco"/>')
            if nd["kind"] == "timer":
                L.append(f'      <timerEventDefinition id="{n}_Def"/>')
            L.append(f'    </{tag[nd["kind"]]}>')
        for n, s in m.get("stores", {}).items():
            L.append(f'    <dataStoreReference id="{n}" name="{escape(" ".join(s["label"].split()))}" '
                     'dataStoreRef="Planilha"/>')
        for n, a in m.get("annotations", {}).items():
            L.append(f'    <textAnnotation id="{n}"><text>{escape(" ".join(a["text"].split()))}</text></textAnnotation>')
        for a in m.get("assocs", []):
            if a["kind"] == "annot":
                L.append(f'    <association id="{a["id"]}" sourceRef="{a["a"]}" targetRef="{a["b"]}" '
                         'associationDirection="None"/>')
        for f in m["flows"]:
            nm = f' name="{f["name"]}"' if f.get("name") else ""
            L.append(f'    <sequenceFlow id="{f["id"]}"{nm} sourceRef="{f["a"]}" targetRef="{f["b"]}"/>')
        L.append("  </process>")
        L.append(f'  <bpmndi:BPMNDiagram id="Diagrama_1" name="{escape(m["process"])}">')
        L.append('    <bpmndi:BPMNPlane id="Plano_1" bpmnElement="Colaboracao_1">')
        g = self.g
        b_ = lambda x, y, w, h: f'<dc:Bounds x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}"/>'
        L.append(f'      <bpmndi:BPMNShape id="Piscina_1_di" bpmnElement="Piscina_1" isHorizontal="true">'
                 f'{b_(0, g["hdr"], self.W, self.H - g["hdr"])}</bpmndi:BPMNShape>')
        for key, _, _ in m["lanes"]:
            y0, h = self.lane[key]
            L.append(f'      <bpmndi:BPMNShape id="Raia_{key}_di" bpmnElement="Raia_{key}" isHorizontal="true">'
                     f'{b_(g["pool_band"], y0, self.W - g["pool_band"], h)}</bpmndi:BPMNShape>')

        def lab(n):
            lx, ly, ha, va = self.label_spot(n)
            w, h = 110, 30
            bx = lx if ha == "left" else lx - w / 2
            by = {"top": ly, "bottom": ly - h}.get(va, ly - h / 2)
            return f"<bpmndi:BPMNLabel>{b_(bx, by, w, h)}</bpmndi:BPMNLabel>"

        for n, nd in m["nodes"].items():
            extra = ' isMarkerVisible="true"' if nd["kind"] == "gateway" else ""
            L.append(f'      <bpmndi:BPMNShape id="{n}_di" bpmnElement="{n}"{extra}>{b_(*self.box(n))}'
                     f'{"" if nd["kind"] in TASKS else lab(n)}</bpmndi:BPMNShape>')
        for n in m.get("stores", {}):
            L.append(f'      <bpmndi:BPMNShape id="{n}_di" bpmnElement="{n}">{b_(*self.box(n))}{lab(n)}'
                     '</bpmndi:BPMNShape>')
        for n in m.get("annotations", {}):
            L.append(f'      <bpmndi:BPMNShape id="{n}_di" bpmnElement="{n}">{b_(*self.box(n))}</bpmndi:BPMNShape>')
        wp = lambda pts: "".join(f'<di:waypoint x="{x:.0f}" y="{y:.0f}"/>' for x, y in pts)
        for f in m["flows"]:
            pts = self.path(f["a"], f["sa"], f["b"], f["sb"], f.get("via", ()))
            L.append(f'      <bpmndi:BPMNEdge id="{f["id"]}_di" bpmnElement="{f["id"]}">{wp(pts)}</bpmndi:BPMNEdge>')
        for a in m.get("assocs", []):
            pts = [self.port(a["a"], a["sa"], a.get("at")), self.port(a["b"], a["sb"], a.get("at"))]
            L.append(f'      <bpmndi:BPMNEdge id="{a["id"]}_di" bpmnElement="{a["id"]}">{wp(pts)}</bpmndi:BPMNEdge>')
        L += ["    </bpmndi:BPMNPlane>", "  </bpmndi:BPMNDiagram>", "</definitions>", ""]
        with open(path, "w", encoding="utf-8") as fh:
            fh.write("\n".join(L))
