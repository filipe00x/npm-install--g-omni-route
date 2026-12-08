#!/usr/bin/env python3
"""Valida o mostrador Meridiano antes de compilar.

1. Valida watchface.xml contra o XSD oficial da Watch Face Format (XSD 1.1),
   baixado do repositorio google/watchface, com o Xerces (mesmas dependencias
   do validador oficial, baixadas do Maven Central e conferidas por SHA-256).
2. Confere o que o XSD nao ve: fontes, textos e imagens referenciados precisam
   existir; toda string precisa de traducao em ingles; slots e ids sem repeticao;
   a versao da WFF no AndroidManifest precisa ser a mesma validada aqui.

Precisa de Python 3.9+ e de um JDK (javac e java) no PATH.
Uso (na pasta smartwatch/):
    python3 tools/validar_mostrador.py
"""

from __future__ import annotations

import hashlib
import os
import pathlib
import posixpath
import re
import subprocess
import sys
import urllib.request
import xml.etree.ElementTree as ET

RAIZ = pathlib.Path(__file__).resolve().parent.parent
MAIN = RAIZ / "watchface" / "src" / "main"
RES = MAIN / "res"
CACHE = RAIZ / "build" / "validador"

VERSAO_WFF = "2"
URL_XSD = "https://raw.githubusercontent.com/google/watchface/main/third_party/wff/specification/documents"
MAVEN = "https://repo1.maven.org/maven2"
# Dependencias do validador oficial (third_party/wff/validator no google/watchface)
JARS = [
    ("xml-apis/xml-apis/1.4.01/xml-apis-1.4.01.jar",
     "a840968176645684bb01aed376e067ab39614885f9eee44abe35a5f20ebe7fad"),
    ("org/exist-db/thirdparty/xerces/xercesImpl/2.12.0/xercesImpl-2.12.0-xml-schema-1.1.jar",
     "ddbe5a00ab903c93e5a7f2b750fe48bb1147c538ba2a7afeec3a4b535ee12dc4"),
    ("com/rackspace/eclipse/webtools/sourceediting/org.eclipse.wst.xml.xpath2.processor/2.1.100/"
     "org.eclipse.wst.xml.xpath2.processor-2.1.100.jar",
     "a7a73a0a668d0a9b9effb046d20076e33f18ae4c02d418b56721ef57b216ed79"),
    ("edu/princeton/cup/java-cup/10k/java-cup-10k.jar",
     "15894fad0a81611e351b5200bbc3bd21359fc6aed53af54a48998390e4b2700d"),
    ("com/ibm/icu/icu4j/4.6/icu4j-4.6.jar",
     "b7efe223de080eb29fd9f341777cd85bfa4c770469a7fea9b0c2d27108893673"),
]
ANDROID = "{http://schemas.android.com/apk/res/android}"


def sha256(caminho: pathlib.Path) -> str:
    return hashlib.sha256(caminho.read_bytes()).hexdigest()


def baixar(url: str, destino: pathlib.Path, soma: str | None = None) -> pathlib.Path:
    if destino.exists() and (soma is None or sha256(destino) == soma):
        return destino
    with urllib.request.urlopen(url, timeout=60) as resposta:
        dados = resposta.read()
    if soma and hashlib.sha256(dados).hexdigest() != soma:
        sys.exit(f"SHA-256 diferente do esperado: {url}")
    destino.parent.mkdir(parents=True, exist_ok=True)
    destino.write_bytes(dados)
    return destino


def baixar_xsd() -> pathlib.Path:
    """Baixa watchface.xsd e todos os arquivos que ele inclui (schemaLocation)."""
    raiz = CACHE / "xsd" / VERSAO_WFF
    fila, vistos = ["watchface.xsd"], set()
    while fila:
        rel = posixpath.normpath(fila.pop())
        if rel in vistos:
            continue
        vistos.add(rel)
        destino = baixar(f"{URL_XSD}/{VERSAO_WFF}/{rel}", raiz / rel)
        for local in re.findall(r'schemaLocation="([^"]+)"', destino.read_text(encoding="utf-8")):
            fila.append(posixpath.join(posixpath.dirname(rel), local))
    print(f"XSD da WFF v{VERSAO_WFF}: {len(vistos)} arquivos")
    return raiz / "watchface.xsd"


def validar_xsd(xsd: pathlib.Path, arquivos: list[pathlib.Path]) -> bool:
    jars = [baixar(f"{MAVEN}/{caminho}", CACHE / "lib" / posixpath.basename(caminho), soma)
            for caminho, soma in JARS]
    classpath = os.pathsep.join(str(j) for j in jars)
    fonte = RAIZ / "tools" / "validador" / "WffValidate.java"
    classes = CACHE / "classes"
    compilado = classes / "WffValidate.class"
    if not compilado.exists() or compilado.stat().st_mtime < fonte.stat().st_mtime:
        subprocess.run(["javac", "-d", str(classes), "-cp", classpath, str(fonte)], check=True)
    resultado = subprocess.run(
        ["java", "-cp", os.pathsep.join([str(classes), classpath]), "WffValidate", str(xsd),
         *(str(a) for a in arquivos)])
    return resultado.returncode == 0


def nomes_de_strings(caminho: pathlib.Path) -> set[str]:
    return {s.get("name") for s in ET.parse(caminho).getroot().iter("string")}


def verificar_referencias() -> list[str]:
    erros: list[str] = []
    mostrador = ET.parse(RES / "raw" / "watchface.xml").getroot()
    fontes = {p.stem for p in (RES / "font").glob("*.ttf")}
    imagens = {p.stem for p in RES.glob("drawable*/*.*")}
    strings = nomes_de_strings(RES / "values" / "strings.xml")
    strings_en = nomes_de_strings(RES / "values-en" / "strings.xml")

    for el in mostrador.iter():
        familia = el.get("family")
        if familia and familia != "SYNC_TO_DEVICE" and familia not in fontes:
            erros.append(f"<{el.tag}> usa a fonte '{familia}', que nao existe em res/font")
        nome = el.get("displayName")
        if nome and nome not in strings:
            erros.append(f"<{el.tag}> usa displayName '{nome}', que nao existe em values/strings.xml")
        recurso = el.get("resource")
        if recurso and not recurso.startswith("[") and recurso not in imagens:
            erros.append(f"<{el.tag}> usa a imagem '{recurso}', que nao existe em res/drawable*")

    slots = [s.get("slotId") for s in mostrador.iter("ComplicationSlot")]
    if len(slots) != len(set(slots)):
        erros.append(f"slotId repetido entre as complicacoes: {slots}")
    if len(slots) > 8:
        erros.append(f"{len(slots)} complicacoes; a WFF aceita no maximo 8")
    configuracoes = mostrador.find("UserConfigurations")
    ids = [c.get("id") for c in (configuracoes if configuracoes is not None else [])]
    if len(ids) != len(set(ids)):
        erros.append(f"id de configuracao repetido: {ids}")

    for faltando in sorted(strings - strings_en - {"app_name"}):
        erros.append(f"string '{faltando}' sem traducao em values-en/strings.xml")

    info = ET.parse(RES / "xml" / "watch_face_info.xml").getroot()
    preview = info.find("Preview")
    if preview is None or preview.get("value", "").removeprefix("@drawable/") not in imagens:
        erros.append("watch_face_info.xml: <Preview> precisa apontar para uma imagem em res/drawable*")

    manifesto = ET.parse(MAIN / "AndroidManifest.xml").getroot()
    aplicacao = manifesto.find("application")
    if aplicacao is None or aplicacao.get(f"{ANDROID}hasCode") != "false":
        erros.append('AndroidManifest.xml: <application> precisa de android:hasCode="false"')
    versoes = [p.get(f"{ANDROID}value") for p in manifesto.iter("property")
               if p.get(f"{ANDROID}name") == "com.google.wear.watchface.format.version"]
    if versoes != [VERSAO_WFF]:
        erros.append(f"AndroidManifest.xml declara a WFF {versoes}, mas o XSD validado e o v{VERSAO_WFF}")
    return erros


def main() -> int:
    mostrador = RES / "raw" / "watchface.xml"
    ok = validar_xsd(baixar_xsd(), [mostrador])
    erros = verificar_referencias()
    for erro in erros:
        print(f"ERRO  {erro}")
    if ok and not erros:
        print("Mostrador valido: XSD oficial e referencias conferidos.")
        return 0
    return 1


if __name__ == "__main__":
    sys.exit(main())
