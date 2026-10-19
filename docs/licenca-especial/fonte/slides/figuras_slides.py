"""Figuras dos slides: AS-IS e TO-BE em BPMN (padrão Bizagi) e SIPOC atual e proposto.

Uso: python figuras_slides.py <pasta_das_fontes_ttf> <pasta_de_saida>
Cada figura é desenhada no tamanho em que aparece no slide (1664 px de largura) e gravada em dobro.
"""
import sys
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
from matplotlib.patches import FancyBboxPatch, Polygon

from bpmn_motor import FONT, FONT_SB, Diagrama, registrar_fontes

FONTES, OUT = Path(sys.argv[1]), Path(sys.argv[2])
OUT.mkdir(parents=True, exist_ok=True)
registrar_fontes(FONTES)

GEO = dict(W=1664, pool_band=40, lane_band=46, x_pad=12, right_pad=10, hdr=56, N=104, TW=168, TH=76, EV=40,
           GW=52, DSW=56, DSH=48, k=1.3, ik=1.15, icon_shift=4, lw=1.4,
           font=dict(task=18.5, due=16, label=16, lane=17, pool=18, phase=18, phase_sub=15, flow=16, annot=15))


def node(kind, col, lane, label, row="mid", due="", lp="below"):
    return dict(kind=kind, col=col, lane=lane, label=label, row=row, due=due, lp=lp)


def flow(fid, a, sa, b, sb, via=(), name="", lab=None):
    return dict(id=fid, a=a, sa=sa, b=b, sb=sb, via=via, name=name, lab=lab)


LANES = [("asp", "Aspirante", "Aspirante"), ("pol", "Polícia", "Polícia"), ("enc", None, None),
         ("cpel", "ComPel\n(Asp)", "ComPel (Asp)"), ("ccia", "ComCia\n(Asp)", "ComCia (Asp)"),
         ("ten", "ComCia\n(Tenente)", "ComCia (Tenente)")]


def lanes(enc_fig, enc_name):
    return [(k, enc_fig, enc_name) if k == "enc" else (k, a, b) for k, a, b in LANES]


# ------------------------------------------------------------------ processo atual (AS-IS)
ASIS = dict(
    id="AsIs", pool="Licença especial – processo atual (AS-IS)", process="Licença especial (AS-IS)",
    hdr_label="Etapas",
    lanes=lanes("Encarregado\nde Papeleta", "Encarregado de Papeleta"),
    cols=[("n", 16), ("w", 0), ("w", 0), ("w", 0), ("w", 0), ("w", 0), ("n", 0), ("w", 0), ("n", 0)],
    phases=[("Pedido", "papeleta em mãos", 0, 1), ("1ª assinatura", "sem horário", 2, 2),
            ("2ª assinatura", "sem horário", 3, 3), ("3ª assinatura", "sem horário", 4, 4),
            ("4ª assinatura", "sem horário", 5, 5), ("Saída", "a partir das 17h00", 6, 8)],
    nodes={
        "Inicio": node("start", 0, "asp", "Licença desejada", "main"),
        "T1": node("task", 1, "asp", "Confeccionar\na papeleta", "main"),
        "P1": node("nva", 2, "asp", "Procurar\no ComPel", "main"),
        "S1": node("task", 2, "cpel", "Verificar o\npelotão e assinar"),
        "P2": node("nva", 3, "asp", "Procurar o\nComCia (Asp)", "main"),
        "S2": node("task", 3, "ccia", "Verificar a\ncompanhia\ne assinar"),
        "P3": node("nva", 4, "asp", "Procurar o\nEncarregado", "main"),
        "S3": node("task", 4, "enc", "Conferir o saldo\ne assinar"),
        "S4": node("task", 5, "enc", "Levar a papeleta\nao Tenente"),
        "S5": node("task", 5, "ten", "Autorizar\ne assinar"),
        "Prazo1700": node("timer", 6, "asp", "17h00", "main", lp="above"),
        "A1": node("task", 7, "asp", "Apresentar a\npapeleta ao Polícia", "main"),
        "L1": node("task", 7, "pol", "Conferir a papeleta\ne liberar a saída"),
        "Fim": node("end", 8, "pol", "Aspirante\nlicenciado"),
    },
    flows=[
        flow("F1", "Inicio", "r", "T1", "l"),
        flow("F2", "T1", "r", "P1", "l"),
        flow("F3", "P1", "b", "S1", "t"),
        flow("F4", "S1", "r", "P2", "l", [(("e", 3), ("n", "S1")), (("e", 3), ("r", "asp", "main"))]),
        flow("F5", "P2", "b", "S2", "t"),
        flow("F6", "S2", "r", "P3", "l", [(("e", 4), ("n", "S2")), (("e", 4), ("r", "asp", "main"))]),
        flow("F7", "P3", "b", "S3", "t"),
        flow("F8", "S3", "r", "S4", "l"),
        flow("F9", "S4", "b", "S5", "t"),
        flow("F10", "S5", "r", "Prazo1700", "b", [(("c", 6), ("n", "S5"))]),
        flow("F11", "Prazo1700", "r", "A1", "l"),
        flow("F12", "A1", "b", "L1", "t"),
        flow("F13", "L1", "r", "Fim", "l"),
    ],
    annotations={"Nota1": dict(col_from=2, col_to=4, lane="asp", row="top", lines=2,
                               text="Busca e espera: se o assinante estiver em aula, de serviço ou fora da\n"
                                    "companhia, o aspirante volta em outro horário e repete a busca.")},
    assocs=[dict(id=f"N{i}", a="Nota1", sa="b", b=p, sb="t", at=p, kind="annot") for i, p in
            enumerate(("P1", "P2", "P3"), 1)],
)
GEO_ASIS = dict(GEO, lanes=dict(default=98, asp=160, pol=96),
                rows=dict(asp=dict(top=32, main=116)))

# ------------------------------------------------------------------ processo proposto (TO-BE)
TOBE = dict(
    id="ToBe", pool="Licença especial – processo proposto (TO-BE)", process="Licença especial (TO-BE)",
    lanes=lanes("Encarregado\nde Licenças", "Encarregado de Licenças"),
    cols=[("n", 16), ("w", 0), ("w", 0), ("n", 22), ("w", 0), ("w", 0), ("n", 8), ("w", 0), ("w", 0), ("n", 0)],
    phases=[("Pedido", "até 12h30", 0, 1), ("Conferência e aprovação", "12h30 às 16h00", 2, 4),
            ("Publicação", "16h30", 5, 5), ("Saída", "a partir das 17h00", 6, 7),
            ("Fechamento", "dia seguinte", 8, 9)],
    nodes={
        "Inicio": node("start", 0, "asp", "Licença desejada", "main"),
        "T1": node("user", 1, "asp", "Registrar\no pedido", "main", "até 12h30"),
        "Prazo1230": node("timer", 1, "enc", "12h30"),
        "T2": node("user", 2, "enc", "Consolidar e\nconferir pedidos", due="até 13h30"),
        "T3": node("user", 2, "cpel", "Tomar ciência\nda relação", due="até 14h00"),
        "G1": node("gateway", 3, "cpel", "Há\nimpedimento?", lp="above"),
        "T4": node("user", 4, "cpel", "Registrar o\nveto, com motivo"),
        "T5": node("user", 4, "ccia", "Revisar e dar\nvisto na RDLE", due="até 15h00"),
        "T6": node("user", 4, "ten", "Aprovar\na RDLE em lote", due="até 16h00"),
        "T7": node("send", 5, "enc", "Publicar e\nenviar ao Polícia", due="16h30"),
        "T8": node("user", 5, "asp", "Consultar\no resultado", "main"),
        "G2": node("gateway", 6, "asp", "Pedido\naprovado?", "main", lp="below-right"),
        "FimNegado": node("end", 7, "asp", "Pedido negado,\ncom motivo", "top", lp="right"),
        "Prazo1700": node("timer", 7, "asp", "17h00", "main", lp="right"),
        "T9": node("user", 7, "pol", "Conferir a\nidentidade e\nregistrar a saída"),
        "T10": node("user", 8, "enc", "Baixar o saldo\ne os indicadores", due="até 08h00"),
        "Fim": node("end", 9, "enc", "Licença\nregistrada"),
    },
    flows=[
        flow("F1", "Inicio", "r", "T1", "l"),
        flow("F2", "T1", "b", "Prazo1230", "t"),
        flow("F3", "Prazo1230", "r", "T2", "l"),
        flow("F4", "T2", "b", "T3", "t"),
        flow("F5", "T3", "r", "G1", "l"),
        flow("F6", "G1", "r", "T4", "l", name="Sim", lab=(5, -5, "left", "bottom")),
        flow("F7", "G1", "b", "T5", "l", [(("n", "G1"), ("r", "ccia"))], "Não", (8, 16, "left", "top")),
        flow("F8", "T4", "b", "T5", "t"),
        flow("F9", "T5", "b", "T6", "t"),
        flow("F10", "T6", "r", "T7", "b", [(("c", 5), ("r", "ten"))]),
        flow("F11", "T7", "t", "T8", "b"),
        flow("F12", "T8", "r", "G2", "l"),
        flow("F13", "G2", "t", "FimNegado", "l", [(("n", "G2"), ("r", "asp", "top"))], "Não",
             (7, -22, "left", "center")),
        flow("F14", "G2", "r", "Prazo1700", "l", name="Sim", lab=(6, -5, "left", "bottom")),
        flow("F15", "Prazo1700", "b", "T9", "t"),
        flow("F16", "T9", "r", "T10", "t", [(("c", 8), ("r", "pol"))]),
        flow("F17", "T10", "r", "Fim", "l"),
    ],
    default={"G1": "F7"},
    stores={"Planilha1": dict(col=3, lane="enc", label="Planilha de\ncontrole"),
            "Planilha2": dict(col=7, lane="enc", label="Planilha de\ncontrole")},
    assocs=[dict(id="A1", a="T2", sa="r", b="Planilha1", sb="l", kind="data"),
            dict(id="A2", a="T10", sa="l", b="Planilha2", sb="r", kind="data")],
)
GEO_TOBE = dict(GEO, lanes=dict(default=92, asp=144, pol=96, enc=116, cpel=112),
                rows=dict(asp=dict(top=32, main=94), enc=dict(mid=52), cpel=dict(mid=66)))


# ------------------------------------------------------------------ SIPOC
def sipoc(png, cols, steps, W=1664):
    """cols: 4 listas (S, I, O, C) de itens (texto, destaque) – destaque em {None, 'asp', 'novo', 'perda'}."""
    pt = lambda px: px * 0.72
    gap, head_h, pad = 16, 84, 18
    cw = (W - 4 * gap) / 5
    item_fs, lh = 18.5, 18.5 * 1.32
    wrap_chars = 25
    import textwrap

    def wrap(t):
        return textwrap.fill(t, wrap_chars)

    heights = []
    for items in cols:
        h = sum(wrap(t).count("\n") * lh + lh + 22 for t, _ in items)
        heights.append(h)
    step_h, arrow_h = 62, 20
    p_h = len(steps) * step_h + (len(steps) - 1) * arrow_h
    body_h = max(max(heights), p_h) + 2 * pad
    H = head_h + 12 + body_h + 4
    fig = plt.figure(figsize=(W / 100, H / 100), dpi=200)
    ax = fig.add_axes([0, 0, 1, 1])
    ax.set_xlim(0, W); ax.set_ylim(H, 0); ax.axis("off")
    names = [("S", "Fornecedores"), ("I", "Entradas"), ("P", "Processo"), ("O", "Saídas"), ("C", "Clientes")]
    hl = {"asp": ("#2F5D8C", "#FFFFFF"), "novo": ("#E1EFE5", "#2F6848"), "perda": ("#F6E1DE", "#B03A3A")}
    order = [cols[0], cols[1], None, cols[2], cols[3]]
    for i, ((letter, name), items) in enumerate(zip(names, order)):
        x = i * (cw + gap)
        ax.add_patch(FancyBboxPatch((x + 1, 1), cw - 2, head_h - 2, boxstyle="round,pad=0,rounding_size=12",
                                    fc="#2F5D8C", ec="none", zorder=2))
        ax.text(x + 26, head_h / 2, letter, ha="left", va="center", fontsize=pt(46), family=FONT_SB,
                color="white", zorder=3)
        ax.text(x + 74, head_h / 2 + 1, name.upper(), ha="left", va="center", fontsize=pt(17), family=FONT_SB,
                color="#DCE6F2", zorder=3)
        by = head_h + 12
        ax.add_patch(FancyBboxPatch((x + 2.5, by + 3), cw - 2, body_h - 2, boxstyle="round,pad=0,rounding_size=12",
                                    fc=(0, 0, 0, 0.05), ec="none", zorder=1))
        ax.add_patch(FancyBboxPatch((x + 1, by + 1), cw - 2, body_h - 2, boxstyle="round,pad=0,rounding_size=12",
                                    fc="white", ec="#D5DCE6", lw=pt(1.6), zorder=1.5))
        if items is None:   # processo: etapas no estilo das tarefas BPMN
            sy = by + pad + (body_h - 2 * pad - p_h) / 2
            for j, s in enumerate(steps):
                yy = sy + j * (step_h + arrow_h)
                p = FancyBboxPatch((x + 18, yy), cw - 36, step_h, boxstyle="round,pad=0,rounding_size=9",
                                   fc="none", ec="#03689A", lw=pt(1.6), zorder=5)
                ax.add_patch(p)
                c1, c2 = np.array(matplotlib.colors.to_rgb("#FFFFFF")), np.array(matplotlib.colors.to_rgb("#D6E6F5"))
                t = np.linspace(0, 1, 32)[:, None]
                im = ax.imshow((c1 * (1 - t) + c2 * t)[:, None, :].repeat(2, axis=1),
                               extent=(x + 18, x + cw - 18, yy + step_h, yy), aspect="auto", zorder=4.9)
                im.set_clip_path(p)
                ax.text(x + cw / 2, yy + step_h / 2, s, ha="center", va="center", fontsize=pt(17), color="#111111",
                        linespacing=1.15, zorder=6)
                if j < len(steps) - 1:
                    ax_ = x + cw / 2
                    ax.plot([ax_, ax_], [yy + step_h, yy + step_h + arrow_h - 7], color="#3C3C3C", lw=pt(1.6),
                            zorder=4)
                    ax.add_patch(Polygon([(ax_ - 5.5, yy + step_h + arrow_h - 8), (ax_ + 5.5, yy + step_h + arrow_h - 8),
                                          (ax_, yy + step_h + arrow_h)], closed=True, fc="#3C3C3C", ec="none",
                                         zorder=4))
            continue
        yy = by + pad + 6
        for t, mark in items:
            txt = wrap(t)
            n = txt.count("\n") + 1
            if mark:
                bg, fg = hl[mark]
                ax.add_patch(FancyBboxPatch((x + 14, yy - 7), cw - 28, n * lh + 12,
                                            boxstyle="round,pad=0,rounding_size=8", fc=bg, ec="none", zorder=2))
                ax.text(x + 26, yy, txt, ha="left", va="top", fontsize=pt(item_fs), family=FONT_SB, color=fg,
                        linespacing=1.28, zorder=3)
            else:
                ax.add_patch(FancyBboxPatch((x + 22, yy + 7), 8, 8, boxstyle="round,pad=0,rounding_size=1.5",
                                            fc="#2F5D8C", ec="none", zorder=3))
                ax.text(x + 40, yy, txt, ha="left", va="top", fontsize=pt(item_fs), color="#2B3440",
                        linespacing=1.28, zorder=3)
            yy += n * lh + 22
    fig.savefig(png, dpi=200, facecolor="white")
    plt.close(fig)
    return W, H


if __name__ == "__main__":
    for nome, mod, geo in (("asis", ASIS, GEO_ASIS), ("tobe", TOBE, GEO_TOBE)):
        d = Diagrama(mod, geo)
        d.render(OUT / f"slide_{nome}_bpmn.png")
        d.bpmn(OUT / f"Licenca_Especial_{nome.upper().replace('ASIS', 'AS-IS').replace('TOBE', 'TO-BE')}_slide.bpmn")
        print(nome, f"{d.W} x {d.H:.0f} px")

    print("sipoc atual", sipoc(OUT / "slide_sipoc_atual.png", [
        [("Aspirante solicitante", "asp"), ("ComPel (Asp)", None), ("ComCia (Asp)", None),
         ("Encarregado de Papeleta (Asp)", None), ("ComCia (Tenente)", None),
         ("Setor que controla o saldo de licença especial", None)],
        [("Papeleta confeccionada pelo aspirante", None), ("Dados do aspirante e do pedido", None),
         ("Quatro assinaturas", None), ("Controle de saldo de licença especial", None),
         ("Conhecimento informal de impedimentos", None)],
        [("Papeleta assinada (autorização individual)", None), ("Registro em papel da licença gozada", None),
         ("Aspirante licenciado a partir das 17h", None), ("Tempo livre consumido e interrupções dos oficiais", "perda")],
        [("Aspirante", "asp"), ("ComCia (Tenente)", None), ("Polícia", None), ("Comando do Corpo de Aspirantes", None)],
    ], ["1. Confeccionar a papeleta", "2. Assinatura do\nComPel (Asp)", "3. Assinatura do\nComCia (Asp)",
        "4. Assinatura do\nEncarregado", "5. Assinatura do\nComCia (Tenente)", "6. Licenciar a partir\ndas 17h"]))

    print("sipoc proposto", sipoc(OUT / "slide_sipoc_proposto.png", [
        [("Aspirante solicitante", None), ("Setor que concede a licença especial", None),
         ("Escalante de serviço", "novo"), ("Setor disciplinar", "novo"), ("ComPel (Asp)", None),
         ("Responsável pelo formulário e pela planilha", "novo")],
        [("Pedido eletrônico (formulário)", "novo"), ("Saldo de licença por aspirante", None),
         ("Escala de serviço do dia", "novo"), ("Relação de impedidos", "novo"),
         ("Vetos do ComPel, com motivo", None), ("Norma interna do processo", "novo")],
        [("RDLE aprovada, uma por companhia", "novo"), ("Resultado ao aspirante, com motivo", None),
         ("Lista de controle da Polícia", "novo"), ("Registro de saída e regresso", None),
         ("Saldo atualizado", None), ("Indicadores do processo", "novo")],
        [("Aspirante", None), ("ComCia (Tenente) e ComCia (Asp)", None), ("Polícia e Oficial de Serviço", None),
         ("Comando do Corpo de Aspirantes", None), ("Setor que controla a licença especial", None)],
    ], ["1. Registrar o pedido\naté 12h30", "2. Consolidar e conferir\nsaldo e impedimentos",
        "3. Ciência do ComPel,\nveto por exceção", "4. Validar (Asp) e\naprovar em lote (Ten)",
        "5. Publicar a RDLE\nàs 16h30", "6. Licenciar às 17h\ne baixar o saldo"]))
