#!/usr/bin/env python3
"""Gera o mostrador "Meridiano" em Watch Face Format (WFF v2).

Toda a geometria fica aqui (marcacoes do anel, arcos, centragem da hora), e o
script escreve:

    watchface/src/main/res/raw/watchface.xml
    watchface/src/main/res/values/strings.xml      (portugues, padrao)
    watchface/src/main/res/values-en/strings.xml   (ingles)

Uso:
    python3 tools/gerar_mostrador.py

Sistema de coordenadas: tela virtual de 450 x 450, centro em (225, 225).
Angulos seguem a WFF: 0 grau = 12 horas, sentido horario.
"""

from __future__ import annotations

import math
import pathlib
from dataclasses import dataclass, field
from xml.sax.saxutils import escape

RAIZ = pathlib.Path(__file__).resolve().parent.parent
RES = RAIZ / "watchface" / "src" / "main" / "res"

# ---------------------------------------------------------------------------
# Paleta
# ---------------------------------------------------------------------------
PRIMARIO = "#F2F5F7"     # texto principal (branco suave, menos agressivo que #FFF)
SECUNDARIO = "#8B95A1"   # texto secundario (cinza azulado)
TERCIARIO = "#5E6873"    # rotulos discretos
TICK_SEG = "#2A3037"     # trilha de segundos (60 marcacoes)
TICK_HORA = "#66707B"    # indices de hora
TICK_QUARTO = "#A9B2BC"  # 3, 6 e 9 horas
TRILHA = "#1C2127"       # trilha das complicacoes
ALERTA = "#FF4D4F"       # bateria fraca

# (id, chave da string, cor de destaque). As cores 1 e 2 de cada tema sao
# derivadas: versao profunda (trilhas) e versao para o modo ambiente.
TEMAS = [
    ("0", "tema_oceano", "#4FD8EB"),
    ("1", "tema_ambar", "#FFB547"),
    ("2", "tema_sinal", "#FF6B35"),
    ("3", "tema_esmeralda", "#3DDC97"),
    ("4", "tema_coral", "#FF5A6E"),
    ("5", "tema_lavanda", "#A78BFA"),
    ("6", "tema_ouro", "#D9B26F"),
    ("7", "tema_gelo", "#DDE6EE"),
]

COR = "[CONFIGURATION.tema.0]"        # destaque
COR_PROFUNDA = "[CONFIGURATION.tema.1]"
COR_AMBIENTE = "[CONFIGURATION.tema.2]"

# ---------------------------------------------------------------------------
# Tipografia (metricas da Barlow Semi Condensed: UPM 1000, ascent 1000,
# descent 200, altura de maiuscula 700; algarismos tabulares)
# ---------------------------------------------------------------------------
ASC, DESC, CAP = 1.0, 0.2, 0.7
ALTURA_LINHA = ASC + DESC
FONTE_FORTE = "meridiano_hora_forte"
FONTE_LEVE = "meridiano_hora_leve"
FONTE_FINA = "meridiano_hora_fina"
FONTE_TEXTO = "meridiano_texto"
AVANCO = {FONTE_FORTE: 0.507, FONTE_LEVE: 0.470, FONTE_FINA: 0.457, FONTE_TEXTO: 0.495}

W = H = 450
CX = CY = 225.0


def fmt(v: float) -> str:
    """Numero compacto para o XML (sem zeros inuteis)."""
    if abs(v - round(v)) < 1e-6:
        return str(int(round(v)))
    return f"{v:.2f}".rstrip("0").rstrip(".")


def misturar(hex_cor: str, alvo: str, t: float) -> str:
    a = [int(hex_cor[i : i + 2], 16) for i in (1, 3, 5)]
    b = [int(alvo[i : i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(x + (y - x) * t):02X}" for x, y in zip(a, b))


def caixa_texto(tamanho: float, centro_maiuscula: float) -> tuple[int, int]:
    """Topo e altura (inteiros) de uma caixa de texto com a altura de uma linha,
    de modo que o centro das maiusculas/algarismos caia em `centro_maiuscula`.
    Com a caixa do tamanho exato da linha, o alinhamento vertical padrao do
    renderizador (topo ou centro) da o mesmo resultado."""
    baseline = centro_maiuscula + CAP * tamanho / 2
    topo = baseline - ASC * tamanho
    return int(round(topo)), int(round(ALTURA_LINHA * tamanho))


# ---------------------------------------------------------------------------
# Mini construtor de XML
# ---------------------------------------------------------------------------
# Na WFF, x/y/width/height de conteineres sao inteiros (dimensionType); so as
# formas (Line, Arc, Ellipse...) aceitam numeros reais.
CONTEINERES = {
    "Group", "PartDraw", "PartText", "PartImage", "DigitalClock", "TimeText", "AnalogClock",
    "ComplicationSlot", "BoundingOval", "BoundingBox", "BoundingRoundBox",
}


@dataclass
class E:
    tag: str
    attrs: dict = field(default_factory=dict)
    filhos: list = field(default_factory=list)
    cdata: str | None = None
    comentario: str | None = None

    def __post_init__(self) -> None:
        if self.tag in CONTEINERES:
            for k in ("x", "y", "width", "height"):
                if k in self.attrs:
                    self.attrs[k] = str(int(round(float(self.attrs[k]))))

    def add(self, *filhos: "E") -> "E":
        self.filhos.extend(f for f in filhos if f is not None)
        return self

    def xml(self, nivel: int = 0) -> str:
        ind = "    " * nivel
        linhas = []
        if self.comentario:
            linhas.append(f"{ind}<!-- {self.comentario} -->")
        attrs = "".join(
            f' {k}="{escape(str(v), {chr(34): "&quot;"})}"' for k, v in self.attrs.items()
        )
        if self.cdata is not None and not self.filhos:
            linhas.append(f"{ind}<{self.tag}{attrs}><![CDATA[{self.cdata}]]></{self.tag}>")
        elif not self.filhos and self.cdata is None:
            linhas.append(f"{ind}<{self.tag}{attrs}/>")
        else:
            abertura = f"{ind}<{self.tag}{attrs}>"
            if self.cdata is not None:
                abertura += f"<![CDATA[{self.cdata}]]>"
            linhas.append(abertura)
            for f in self.filhos:
                linhas.append(f.xml(nivel + 1))
            linhas.append(f"{ind}</{self.tag}>")
        return "\n".join(linhas)


def num_attrs(**kw) -> dict:
    return {k: fmt(v) if isinstance(v, (int, float)) else v for k, v in kw.items()}


def ambiente_some() -> E:
    return E("Variant", {"mode": "AMBIENT", "target": "alpha", "value": "0"})


def ambiente_aparece() -> E:
    return E("Variant", {"mode": "AMBIENT", "target": "alpha", "value": "255"})


def linha_radial(angulo: float, r_in: float, r_out: float, cor: str, espessura: float,
                 cx: float = CX, cy: float = CY, cap: str = "BUTT") -> E:
    a = math.radians(angulo)
    x1, y1 = cx + r_in * math.sin(a), cy - r_in * math.cos(a)
    x2, y2 = cx + r_out * math.sin(a), cy - r_out * math.cos(a)
    return E("Line", num_attrs(startX=x1, startY=y1, endX=x2, endY=y2)).add(
        E("Stroke", num_attrs(color=cor, thickness=espessura, cap=cap))
    )


def texto(x, y, w, h, fonte, tamanho, cor, conteudo: E | str, align="CENTER",
          espacamento: float | None = None, elipse=False, nome=None, extras=()) -> E:
    font_attrs = num_attrs(family=fonte, size=tamanho, color=cor)
    if espacamento:
        font_attrs["letterSpacing"] = fmt(espacamento)
    font = E("Font", font_attrs)
    if isinstance(conteudo, str):
        font.cdata = conteudo
    else:
        font.add(conteudo)
    text_attrs = {"align": align}
    if elipse:
        text_attrs["ellipsis"] = "TRUE"
    attrs = num_attrs(x=x, y=y, width=w, height=h)
    if nome:
        attrs = {"name": nome, **attrs}
    return E("PartText", attrs).add(E("Text", text_attrs).add(font), *extras)


def template(formato: str, *expressoes: str) -> E:
    t = E("Template", cdata=formato)
    t.add(*(E("Parameter", {"expression": e}) for e in expressoes))
    return t


# ---------------------------------------------------------------------------
# Elementos do mostrador
# ---------------------------------------------------------------------------
# Anel externo: trilha de segundos (60 marcacoes) e indices de hora
R_SEG_IN, R_SEG_OUT = 212.0, 221.0
R_IDX_IN, R_IDX_OUT = 200.0, 208.0


def anel_minutos() -> E:
    pd = E("PartDraw", {"name": "anel_segundos_trilha", **num_attrs(x=0, y=0, width=W, height=H)})
    for i in range(60):
        pd.add(linha_radial(i * 6, R_SEG_IN, R_SEG_OUT, TICK_SEG, 2))
    pd.add(ambiente_some())

    idx = E("PartDraw", {"name": "indices_hora", **num_attrs(x=0, y=0, width=W, height=H)})
    for h in range(1, 12):
        if h % 3 == 0:
            idx.add(linha_radial(h * 30, R_IDX_IN - 3, R_IDX_OUT, TICK_QUARTO, 4))
        else:
            idx.add(linha_radial(h * 30, R_IDX_IN, R_IDX_OUT, TICK_HORA, 3))
    # No modo ambiente os indices ficam discretos (poucos pixels acesos)
    idx.add(E("Variant", {"mode": "AMBIENT", "target": "alpha", "value": "110"}))
    return E("Group", {"name": "anel", **num_attrs(x=0, y=0, width=W, height=H)}).add(pd, idx)


def marcador_12() -> E:
    """Marca das 12 h, como a linha de fe de uma agulha nautica. Fica vermelha
    quando a bateria esta fraca."""
    def pip(cor: str) -> E:
        return E("PartDraw", {"name": "marca_12", **num_attrs(x=CX - 4, y=CY - 210, width=8, height=24)}).add(
            E("RoundRectangle", num_attrs(x=0, y=0, width=8, height=24, cornerRadiusX=4, cornerRadiusY=4)).add(
                E("Fill", {"color": cor})
            ),
            E("Variant", {"mode": "AMBIENT", "target": "alpha", "value": "150"}),
        )
    return E("Condition").add(
        E("Expressions").add(E("Expression", {"name": "bateria_fraca"}, cdata="[BATTERY_IS_LOW]")),
        E("Compare", {"expression": "bateria_fraca"}).add(pip(ALERTA)),
        E("Default").add(pip(COR)),
    )


def anel_segundos() -> E:
    """Preenche a trilha de segundos progressivamente com a cor do tema, usando
    um unico arco tracejado cujo traco coincide com cada marcacao."""
    r = (R_SEG_IN + R_SEG_OUT) / 2
    traco = 2.8
    passo = 2 * math.pi * r / 60
    meio_graus = math.degrees((traco / 2) / r)
    arco = E("Arc", num_attrs(centerX=CX, centerY=CY, width=2 * r, height=2 * r,
                               startAngle=-meio_graus, endAngle=-meio_graus))
    arco.add(
        E("Transform", {"target": "endAngle", "value": f"[SECOND] * 6 + {fmt(meio_graus + 0.05)}"}),
        E("Stroke", {"color": COR, "thickness": fmt(R_SEG_OUT - R_SEG_IN),
                     "dashIntervals": f"{fmt(traco)} {fmt(passo - traco)}", "cap": "BUTT"}),
    )
    preenchimento = E("PartDraw", {"name": "anel_segundos", **num_attrs(x=0, y=0, width=W, height=H)}).add(arco)

    # Marcador do segundo atual: traco claro e mais longo
    ponteiro = E("Group", {"name": "segundo_atual", **num_attrs(x=0, y=0, width=W, height=H),
                           "pivotX": "0.5", "pivotY": "0.5"}).add(
        E("Transform", {"target": "angle", "value": "[SECOND] * 6"}),
        E("PartDraw", num_attrs(x=CX - 3, y=CY - R_SEG_OUT - 1, width=6, height=R_SEG_OUT - R_SEG_IN + 6)).add(
            E("Line", num_attrs(startX=3, startY=1, endX=3, endY=R_SEG_OUT - R_SEG_IN + 5)).add(
                E("Stroke", {"color": PRIMARIO, "thickness": "3", "cap": "BUTT"})
            )
        ),
    )
    grupo = E("Group", {"name": "segundos", **num_attrs(x=0, y=0, width=W, height=H)}).add(
        ambiente_some(), preenchimento, ponteiro
    )
    return E("BooleanConfiguration", {"id": "segundos"}).add(
        E("BooleanOption", {"id": "TRUE"}).add(grupo),
        E("BooleanOption", {"id": "FALSE"}).add(
            E("Group", {"name": "segundos_desligados", **num_attrs(x=0, y=0, width=1, height=1)}).add(
                E("PartDraw", num_attrs(x=0, y=0, width=1, height=1)).add(
                    E("Rectangle", num_attrs(x=0, y=0, width=1, height=1)).add(E("Fill", {"color": "#00000000"}))
                )
            )
        ),
    )


# Data e hora -----------------------------------------------------------------
DATA_TAM = 25
DATA_CENTRO = 112
HORA_TAM = 136
HORA_CENTRO = 196
VAO = 30  # espaco entre horas e minutos (onde ficam os dois pontos)


def bloco_data() -> E:
    topo, alt = caixa_texto(DATA_TAM, DATA_CENTRO)
    conteudo = E("Upper").add(
        template("%s %s %s", "subText([DAY_OF_WEEK_S], 0, 3)", "[DAY_Z]", "subText([MONTH_S], 0, 3)")
    )
    pt = texto(85, topo, 280, alt, FONTE_TEXTO, DATA_TAM, SECUNDARIO, conteudo,
               espacamento=0.14, nome="data", extras=(E("Launch", {"target": "CALENDAR"}),))
    return pt


def geometria_hora(fonte_h: str, fonte_m: str):
    """Caixas inteiras para horas e minutos. Como os algarismos sao tabulares,
    a largura do texto e constante e o bloco fica centrado com precisao."""
    larg_h = int(round(2 * AVANCO[fonte_h] * HORA_TAM))
    larg_m = int(round(2 * AVANCO[fonte_m] * HORA_TAM))
    total = larg_h + VAO + larg_m
    x0 = int(round(CX - total / 2))
    dois_pontos_x = x0 + larg_h + VAO // 2
    topo, alt = caixa_texto(HORA_TAM, HORA_CENTRO)
    return x0, larg_h, larg_m, dois_pontos_x, topo, alt


# Usamos a mesma geometria (a das fontes do modo interativo) para o modo
# ambiente, assim os algarismos nao "pulam" ao entrar/sair do modo ambiente.
X0, LARG_H, LARG_M, DOIS_PONTOS_X, HORA_TOPO, HORA_ALT = geometria_hora(FONTE_FORTE, FONTE_LEVE)


def relogio(fonte_h: str, fonte_m: str, cor_h: str, cor_m: str, sufixo: str, ambiente: bool) -> E:
    """Horas alinhadas a direita e minutos a esquerda dos dois pontos."""
    def clock(fmt_hora: str) -> E:
        horas = E("DigitalClock", {**num_attrs(x=X0, y=HORA_TOPO, width=LARG_H, height=HORA_ALT)}).add(
            E("TimeText", {"format": fmt_hora, "hourFormat": "SYNC_TO_DEVICE", "align": "END",
                           **num_attrs(x=0, y=0, width=LARG_H, height=HORA_ALT)}).add(
                E("Font", num_attrs(family=fonte_h, size=HORA_TAM, color=cor_h))
            )
        )
        return horas

    hora_24 = E("Compare", {"expression": "formato_24h"}).add(clock("hh"))
    hora_12 = E("Default").add(clock("h"))
    horas = E("Condition").add(
        E("Expressions").add(E("Expression", {"name": "formato_24h"}, cdata="[IS_24_HOUR_MODE]")),
        hora_24,
        hora_12,
    )
    x_min = DOIS_PONTOS_X + VAO // 2
    minutos = E("DigitalClock", num_attrs(x=x_min, y=HORA_TOPO, width=LARG_M, height=HORA_ALT)).add(
        E("TimeText", {"format": "mm", "align": "START", **num_attrs(x=0, y=0, width=LARG_M, height=HORA_ALT)}).add(
            E("Font", num_attrs(family=fonte_m, size=HORA_TAM, color=cor_m))
        )
    )
    # Dois pontos desenhados (mais refinados que o glifo da fonte). A caixa e
    # inteira e maior que os pontos; os circulos ficam centrados dentro dela.
    d = 9 if ambiente else 11
    sep = 21
    caixa_w, caixa_h = 16, 2 * sep + 16
    cor_pontos = COR_AMBIENTE if ambiente else COR
    dois_pontos = E("PartDraw", {"name": f"dois_pontos{sufixo}",
                                 **num_attrs(x=DOIS_PONTOS_X - caixa_w // 2, y=HORA_CENTRO - caixa_h // 2,
                                             width=caixa_w, height=caixa_h)}).add(
        E("Ellipse", num_attrs(x=(caixa_w - d) / 2, y=(caixa_h - 2 * sep - d) / 2, width=d, height=d)).add(
            E("Fill", {"color": cor_pontos})),
        E("Ellipse", num_attrs(x=(caixa_w - d) / 2, y=(caixa_h - 2 * sep - d) / 2 + 2 * sep, width=d, height=d)).add(
            E("Fill", {"color": cor_pontos})),
    )
    # AM/PM so aparece no formato de 12 horas
    ampm_topo, ampm_alt = caixa_texto(17, HORA_CENTRO - CAP * HORA_TAM / 2 + CAP * 17 / 2)
    ampm = E("Condition").add(
        E("Expressions").add(E("Expression", {"name": "formato_12h"}, cdata="![IS_24_HOUR_MODE]")),
        E("Compare", {"expression": "formato_12h"}).add(
            texto(x_min + LARG_M + 4, ampm_topo, 40, ampm_alt, FONTE_TEXTO, 17, SECUNDARIO,
                  template("%s", "[AMPM_STRING]"), align="START", nome=f"ampm{sufixo}")
        ),
    )
    grupo = E("Group", {"name": f"hora{sufixo}", **num_attrs(x=0, y=0, width=W, height=H)})
    # No formato de 12 horas, de 1 a 9 h a hora tem um algarismo so; o bloco
    # inteiro anda meio algarismo para a esquerda e continua centrado.
    meio_algarismo = int(round(AVANCO[fonte_h] * HORA_TAM / 2))
    grupo.add(E("Transform", {"target": "x",
                              "value": f"[IS_24_HOUR_MODE] || [HOUR_1_12] >= 10 ? 0 : -{meio_algarismo}"}))
    if ambiente:
        grupo.attrs["alpha"] = "0"
        grupo.add(ambiente_aparece())
    else:
        grupo.add(ambiente_some())
    grupo.add(horas, dois_pontos, minutos, ampm)
    return grupo


def bloco_hora() -> list[E]:
    estilos = [
        ("0", PRIMARIO, COR),        # Bicolor: horas brancas, minutos na cor do tema
        ("1", PRIMARIO, PRIMARIO),   # Branco
        ("2", COR, PRIMARIO),        # Destaque: horas na cor do tema
    ]
    interativo = E("ListConfiguration", {"id": "estilo_hora"})
    ambiente = E("ListConfiguration", {"id": "estilo_hora"})
    for opcao, cor_h, cor_m in estilos:
        # Interativo: horas em SemiBold, minutos em Light (contraste de peso)
        interativo.add(E("ListOption", {"id": opcao}).add(
            relogio(FONTE_FORTE, FONTE_LEVE, cor_h, cor_m, f"_{opcao}", ambiente=False)
        ))
        # Ambiente: tudo em Thin e com cores atenuadas (menos pixels e menos brilho)
        cor_h_amb = COR_AMBIENTE if cor_h == COR else "#C9D0D6"
        cor_m_amb = COR_AMBIENTE if cor_m == COR else "#C9D0D6"
        ambiente.add(E("ListOption", {"id": opcao}).add(
            relogio(FONTE_FINA, FONTE_FINA, cor_h_amb, cor_m_amb, f"_ambiente_{opcao}", ambiente=True)
        ))
    return [interativo, ambiente]


# Complicacoes ------------------------------------------------------------------
TIPOS_REDONDA = "RANGED_VALUE GOAL_PROGRESS SHORT_TEXT MONOCHROMATIC_IMAGE SMALL_IMAGE EMPTY"
TIPOS_INFERIOR = "SHORT_TEXT LONG_TEXT MONOCHROMATIC_IMAGE EMPTY"
D = 80          # diametro da complicacao redonda
R_ANEL = 36     # raio da trilha
LINHA_COMPLICACOES = 300  # centro vertical das tres complicacoes redondas
TOPO_INFERIOR = 356       # topo da complicacao inferior


def cond(nome_expr_pares: list[tuple[str, str, list[E]]], default: list[E] | None = None) -> E:
    c = E("Condition")
    exprs = E("Expressions")
    for nome, expr, _ in nome_expr_pares:
        exprs.add(E("Expression", {"name": nome}, cdata=expr))
    c.add(exprs)
    for nome, _, conteudo in nome_expr_pares:
        cmp = E("Compare", {"expression": nome})
        cmp.add(*conteudo)
        c.add(cmp)
    if default:
        c.add(E("Default").add(*default))
    return c


def icone(x, y, tam, recurso="[COMPLICATION.MONOCHROMATIC_IMAGE]", cor=COR) -> E:
    return E("PartImage", {**num_attrs(x=x, y=y, width=tam, height=tam), "tintColor": cor}).add(
        E("Image", {"resource": recurso})
    )


def textos_redonda(prefixo: str) -> E:
    """Icone, valor e titulo dentro de um circulo de 80 px; o arranjo muda
    conforme os campos que a fonte de dados fornece."""
    val_tam, tit_tam = 21, 12

    def valor(centro: float) -> E:
        topo, alt = caixa_texto(val_tam, centro)
        return texto(4, topo, D - 8, alt, FONTE_TEXTO, val_tam, PRIMARIO,
                     template("%s", "[COMPLICATION.TEXT]"), elipse=True)

    def titulo(centro: float) -> E:
        topo, alt = caixa_texto(tit_tam, centro)
        return texto(10, topo, D - 20, alt, FONTE_TEXTO, tit_tam, SECUNDARIO,
                     E("Upper").add(template("%s", "[COMPLICATION.TITLE]")), elipse=True, espacamento=0.06)

    return cond(
        [
            (f"{prefixo}_icone", "[COMPLICATION.MONOCHROMATIC_IMAGE] != null",
             [icone(D / 2 - 10, 15, 20), valor(48)]),
            (f"{prefixo}_titulo", "[COMPLICATION.TITLE] != null",
             [valor(35), titulo(55)]),
        ],
        default=[valor(D / 2)],
    )


def arco_progresso(expr_fracao: str) -> E:
    pd = E("PartDraw", num_attrs(x=0, y=0, width=D, height=D))
    pd.add(
        E("Arc", num_attrs(centerX=D / 2, centerY=D / 2, width=2 * R_ANEL, height=2 * R_ANEL,
                           startAngle=-135, endAngle=135)).add(
            E("Stroke", {"color": COR_PROFUNDA, "thickness": "4", "cap": "ROUND"})),
        E("Arc", num_attrs(centerX=D / 2, centerY=D / 2, width=2 * R_ANEL, height=2 * R_ANEL,
                           startAngle=-135, endAngle=-135)).add(
            E("Transform", {"target": "endAngle", "value": f"-135 + 270 * clamp({expr_fracao}, 0, 1)"}),
            E("Stroke", {"color": COR, "thickness": "4", "cap": "ROUND"})),
    )
    return pd


def anel_completo(cor=TRILHA, espessura=3) -> E:
    return E("PartDraw", num_attrs(x=0, y=0, width=D, height=D)).add(
        E("Ellipse", num_attrs(x=D / 2 - R_ANEL, y=D / 2 - R_ANEL, width=2 * R_ANEL, height=2 * R_ANEL)).add(
            E("Stroke", {"color": cor, "thickness": fmt(espessura)})
        )
    )


def slot_redondo(slot_id: str, nome: str, cx: float, cy: float, provedor: str, tipo: str) -> E:
    slot = E("ComplicationSlot", {
        "slotId": slot_id, "displayName": nome, "supportedTypes": TIPOS_REDONDA,
        **num_attrs(x=cx - D / 2, y=cy - D / 2, width=D, height=D),
    })
    slot.add(
        E("DefaultProviderPolicy", {"defaultSystemProvider": provedor, "defaultSystemProviderType": tipo}),
        E("BoundingOval", num_attrs(x=0, y=0, width=D, height=D)),
    )
    fracao_faixa = ("([COMPLICATION.RANGED_VALUE_VALUE] - [COMPLICATION.RANGED_VALUE_MIN]) / "
                    "([COMPLICATION.RANGED_VALUE_MAX] - [COMPLICATION.RANGED_VALUE_MIN])")
    slot.add(
        E("Complication", {"type": "RANGED_VALUE"}).add(
            arco_progresso(fracao_faixa), textos_redonda(f"s{slot_id}_rv")),
        E("Complication", {"type": "GOAL_PROGRESS"}).add(
            arco_progresso("[COMPLICATION.GOAL_PROGRESS_VALUE] / [COMPLICATION.GOAL_PROGRESS_TARGET_VALUE]"),
            textos_redonda(f"s{slot_id}_gp")),
        E("Complication", {"type": "SHORT_TEXT"}).add(
            anel_completo(), textos_redonda(f"s{slot_id}_st")),
        E("Complication", {"type": "MONOCHROMATIC_IMAGE"}).add(
            anel_completo(), icone(D / 2 - 15, D / 2 - 15, 30)),
        E("Complication", {"type": "SMALL_IMAGE"}).add(
            anel_completo(),
            E("PartImage", num_attrs(x=D / 2 - 22, y=D / 2 - 22, width=44, height=44)).add(
                E("Image", {"resource": "[COMPLICATION.SMALL_IMAGE]"}))),
        ambiente_some(),
    )
    return slot


def slot_inferior(slot_id: str, nome: str) -> E:
    w, h = 190, 50
    x, y = CX - w / 2, TOPO_INFERIOR
    slot = E("ComplicationSlot", {
        "slotId": slot_id, "displayName": nome, "supportedTypes": TIPOS_INFERIOR,
        **num_attrs(x=x, y=y, width=w, height=h),
    })
    slot.add(
        E("DefaultProviderPolicy", {"defaultSystemProvider": "SUNRISE_SUNSET", "defaultSystemProviderType": "SHORT_TEXT"}),
        E("BoundingBox", num_attrs(x=0, y=0, width=w, height=h)),
    )
    tam = 19

    def linha(centro: float, expr_tpl: E) -> E:
        topo, alt = caixa_texto(tam, centro)
        return texto(0, topo, w, alt, FONTE_TEXTO, tam, PRIMARIO, expr_tpl, elipse=True)

    def conteudo(prefixo: str) -> E:
        com_titulo = template("%s  %s", "[COMPLICATION.TITLE]", "[COMPLICATION.TEXT]")
        so_texto = template("%s", "[COMPLICATION.TEXT]")
        return cond(
            [
                (f"{prefixo}_icone_titulo",
                 "[COMPLICATION.MONOCHROMATIC_IMAGE] != null && [COMPLICATION.TITLE] != null",
                 [icone(w / 2 - 9, 2, 18), linha(36, com_titulo)]),
                (f"{prefixo}_icone", "[COMPLICATION.MONOCHROMATIC_IMAGE] != null",
                 [icone(w / 2 - 9, 2, 18), linha(36, so_texto)]),
                (f"{prefixo}_titulo", "[COMPLICATION.TITLE] != null", [linha(h / 2, com_titulo)]),
            ],
            default=[linha(h / 2, so_texto)],
        )

    slot.add(
        E("Complication", {"type": "SHORT_TEXT"}).add(conteudo(f"s{slot_id}_st")),
        E("Complication", {"type": "LONG_TEXT"}).add(conteudo(f"s{slot_id}_lt")),
        E("Complication", {"type": "MONOCHROMATIC_IMAGE"}).add(icone(w / 2 - 13, h / 2 - 13, 26)),
        ambiente_some(),
    )
    return slot


# ---------------------------------------------------------------------------
# Documento
# ---------------------------------------------------------------------------
def configuracoes() -> E:
    cores = E("ColorConfiguration", {"id": "tema", "displayName": "cfg_tema", "defaultValue": "0"})
    for opcao, chave, cor in TEMAS:
        profunda = misturar(cor, "#000000", 0.72)
        ambiente = misturar(cor, "#000000", 0.30)
        cores.add(E("ColorOption", {"id": opcao, "displayName": chave, "colors": f"{cor} {profunda} {ambiente}"}))
    segundos = E("BooleanConfiguration", {"id": "segundos", "displayName": "cfg_segundos", "defaultValue": "TRUE"})
    estilo = E("ListConfiguration", {"id": "estilo_hora", "displayName": "cfg_estilo_hora", "defaultValue": "0"}).add(
        E("ListOption", {"id": "0", "displayName": "estilo_bicolor"}),
        E("ListOption", {"id": "1", "displayName": "estilo_branco"}),
        E("ListOption", {"id": "2", "displayName": "estilo_destaque"}),
    )
    return E("UserConfigurations").add(cores, estilo, segundos)


def documento() -> str:
    raiz = E("WatchFace", num_attrs(width=W, height=H))
    raiz.add(
        E("Metadata", {"key": "CLOCK_TYPE", "value": "DIGITAL"}),
        E("Metadata", {"key": "PREVIEW_TIME", "value": "10:08:32"}),
        configuracoes(),
    )
    cena = E("Scene", {"backgroundColor": "#FF000000"})
    cena.add(
        anel_minutos(),
        anel_segundos(),
        marcador_12(),
        bloco_data(),
        *bloco_hora(),
        # Complicacoes por ultimo: a WFF desenha na ordem do XML, e deixar os
        # elementos dinamicos no fim reduz a memoria do modo ambiente.
        slot_redondo("1", "slot_esquerda", CX - 92, LINHA_COMPLICACOES, "WATCH_BATTERY", "RANGED_VALUE"),
        slot_redondo("2", "slot_centro", CX, LINHA_COMPLICACOES, "HEART_RATE", "SHORT_TEXT"),
        slot_redondo("3", "slot_direita", CX + 92, LINHA_COMPLICACOES, "STEP_COUNT", "SHORT_TEXT"),
        slot_inferior("4", "slot_inferior"),
    )
    raiz.add(cena)
    cabecalho = (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        "<!--\n"
        "  Meridiano: mostrador digital para Wear OS (Watch Face Format v2).\n"
        "  ARQUIVO GERADO por tools/gerar_mostrador.py. Edite o gerador, nao este arquivo.\n"
        "-->\n"
    )
    return cabecalho + raiz.xml() + "\n"


STRINGS = {
    "app_name": ("Meridiano", "Meridiano"),
    "cfg_tema": ("Cor", "Color"),
    "tema_oceano": ("Oceano", "Ocean"),
    "tema_ambar": ("Âmbar", "Amber"),
    "tema_sinal": ("Sinal", "Signal"),
    "tema_esmeralda": ("Esmeralda", "Emerald"),
    "tema_coral": ("Coral", "Coral"),
    "tema_lavanda": ("Lavanda", "Lavender"),
    "tema_ouro": ("Ouro", "Gold"),
    "tema_gelo": ("Gelo", "Ice"),
    "cfg_estilo_hora": ("Estilo da hora", "Time style"),
    "estilo_bicolor": ("Bicolor", "Two-tone"),
    "estilo_branco": ("Branco", "White"),
    "estilo_destaque": ("Destaque", "Accent"),
    "cfg_segundos": ("Anel de segundos", "Seconds ring"),
    "slot_esquerda": ("Esquerda", "Left"),
    "slot_centro": ("Centro", "Center"),
    "slot_direita": ("Direita", "Right"),
    "slot_inferior": ("Inferior", "Bottom"),
}


def strings_xml(idioma: int) -> str:
    linhas = ['<?xml version="1.0" encoding="utf-8"?>',
              "<!-- Gerado por tools/gerar_mostrador.py -->", "<resources>"]
    for chave, valores in STRINGS.items():
        if chave == "app_name" and idioma != 0:
            continue  # o nome nao e traduzido: fica so no arquivo padrao
        valor = escape(valores[idioma]).replace("'", "\\'")
        extra = ' translatable="false"' if chave == "app_name" else ""
        linhas.append(f'    <string name="{chave}"{extra}>{valor}</string>')
    linhas.append("</resources>")
    return "\n".join(linhas) + "\n"


def main() -> None:
    destino = RES / "raw" / "watchface.xml"
    destino.parent.mkdir(parents=True, exist_ok=True)
    destino.write_text(documento(), encoding="utf-8")
    (RES / "values").mkdir(parents=True, exist_ok=True)
    (RES / "values" / "strings.xml").write_text(strings_xml(0), encoding="utf-8")
    (RES / "values-en").mkdir(parents=True, exist_ok=True)
    (RES / "values-en" / "strings.xml").write_text(strings_xml(1), encoding="utf-8")
    print(f"{destino.relative_to(RAIZ)}: {destino.stat().st_size / 1024:.1f} KB")


if __name__ == "__main__":
    main()
