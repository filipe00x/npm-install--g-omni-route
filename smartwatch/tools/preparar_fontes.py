#!/usr/bin/env python3
"""Prepara as fontes do mostrador Meridiano a partir da Barlow Semi Condensed (OFL).

O que este script faz, para cada peso usado no mostrador:

1. "Congela" os algarismos tabulares (feature OpenType `tnum`): o cmap passa a
   apontar 0-9 para os glifos de largura fixa. A Watch Face Format nao permite
   ativar features OpenType, e com algarismos proporcionais o horario "pula"
   de lugar a cada minuto (o "1" e bem mais estreito que o "0").
2. Gera um subconjunto so com os caracteres necessarios, o que reduz o tamanho
   do arquivo e a memoria usada pelo relogio.

Uso:
    python3 tools/preparar_fontes.py

Entrada:  fontes-originais/*.ttf  (Barlow Semi Condensed, SIL OFL 1.1)
Saida:    watchface/src/main/res/font/*.ttf
"""

from __future__ import annotations

import pathlib

from fontTools import subset
from fontTools.ttLib import TTFont

RAIZ = pathlib.Path(__file__).resolve().parent.parent
ORIGEM = RAIZ / "fontes-originais"
DESTINO = RAIZ / "watchface" / "src" / "main" / "res" / "font"

DIGITOS = "0123456789"

# Fontes so de horario: algarismos, dois-pontos e espaco. Sem tabelas de layout
# (GSUB/GPOS), para que nenhum kerning altere a posicao dos digitos.
CARACTERES_HORA = DIGITOS + ": "

# Fonte de textos (data e complicacoes): latim completo para portugues, ingles,
# espanhol etc. Glifos ausentes caem automaticamente na fonte do sistema.
FAIXAS_TEXTO = [
    (0x0020, 0x007E),  # ASCII
    (0x00A0, 0x00FF),  # Latin-1 (acentos, grau, ponto medio)
    (0x0100, 0x017F),  # Latin Extended-A
    (0x2010, 0x2027),  # tracos, aspas, reticencias, marcador
    (0x2030, 0x203A),  # por mil, aspas angulares
    (0x2044, 0x2044),  # barra de fracao
    (0x20AC, 0x20AC),  # euro
    (0x2122, 0x2122),  # marca registrada
    (0x2190, 0x2193),  # setas
    (0x2212, 0x2212),  # sinal de menos
]

FONTES = [
    # (arquivo de origem, nome do recurso Android, tipo)
    ("BarlowSemiCondensed-SemiBold.ttf", "meridiano_hora_forte", "hora"),
    ("BarlowSemiCondensed-Light.ttf", "meridiano_hora_leve", "hora"),
    ("BarlowSemiCondensed-Thin.ttf", "meridiano_hora_fina", "hora"),
    ("BarlowSemiCondensed-Medium.ttf", "meridiano_texto", "texto"),
]


def mapa_tnum(fonte: TTFont) -> dict[str, str]:
    """Le a feature `tnum` do GSUB e devolve {glifo proporcional: glifo tabular}."""
    gsub = fonte["GSUB"].table
    indices = set()
    for registro in gsub.FeatureList.FeatureRecord:
        if registro.FeatureTag == "tnum":
            indices.update(registro.Feature.LookupListIndex)
    mapa: dict[str, str] = {}
    for indice in sorted(indices):
        lookup = gsub.LookupList.Lookup[indice]
        for sub in lookup.SubTable:
            if lookup.LookupType == 7:  # Extension
                sub = sub.ExtSubTable
            if hasattr(sub, "mapping"):  # SingleSubst
                mapa.update(sub.mapping)
    return mapa


def congelar_tnum(fonte: TTFont) -> None:
    mapa = mapa_tnum(fonte)
    trocas = 0
    for tabela in fonte["cmap"].tables:
        if not tabela.isUnicode():
            continue
        for d in DIGITOS:
            glifo = tabela.cmap.get(ord(d))
            if glifo in mapa:
                tabela.cmap[ord(d)] = mapa[glifo]
                trocas += 1
    if trocas == 0:
        raise SystemExit("Nenhum algarismo tabular encontrado na feature tnum")


def larguras_digitos(fonte: TTFont) -> set[int]:
    cmap = fonte.getBestCmap()
    return {fonte["hmtx"][cmap[ord(d)]][0] for d in DIGITOS}


def processar(origem: pathlib.Path, destino: pathlib.Path, tipo: str) -> None:
    fonte = TTFont(origem)
    congelar_tnum(fonte)
    opcoes = subset.Options()
    opcoes.name_IDs = ["*"]
    opcoes.name_legacy = True
    opcoes.name_languages = ["*"]
    opcoes.notdef_outline = True
    opcoes.glyph_names = False
    opcoes.hinting = False  # telas de relogio tem alta densidade; hinting so ocupa espaco
    if tipo == "hora":
        unicodes = [ord(c) for c in CARACTERES_HORA]
        opcoes.layout_features = []
        opcoes.drop_tables += ["GSUB", "GPOS", "GDEF"]
    else:
        unicodes = [cp for ini, fim in FAIXAS_TEXTO for cp in range(ini, fim + 1)]
        opcoes.layout_features = ["kern", "liga", "ccmp", "locl", "mark", "mkmk"]
    subsetter = subset.Subsetter(options=opcoes)
    subsetter.populate(unicodes=unicodes)
    subsetter.subset(fonte)
    larguras = larguras_digitos(fonte)
    if len(larguras) != 1:
        raise SystemExit(f"{destino.name}: algarismos com larguras diferentes {larguras}")
    destino.parent.mkdir(parents=True, exist_ok=True)
    fonte.save(destino)
    print(
        f"{destino.name:28s} {origem.stat().st_size / 1024:6.1f} KB -> "
        f"{destino.stat().st_size / 1024:5.1f} KB  (algarismos: {larguras.pop()} un.)"
    )


def main() -> None:
    for arquivo, recurso, tipo in FONTES:
        processar(ORIGEM / arquivo, DESTINO / f"{recurso}.ttf", tipo)


if __name__ == "__main__":
    main()
