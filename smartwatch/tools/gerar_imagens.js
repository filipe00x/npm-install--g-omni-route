#!/usr/bin/env node
/*
 * Gera as imagens do Meridiano a partir do proprio watchface.xml, usando o
 * renderizador de pre-visualizacao (preview/wff-preview.js) num Chromium
 * headless:
 *
 *   watchface/src/main/res/drawable-nodpi/preview.png  imagem do seletor de mostradores
 *   docs/imagens/*.png                                 imagens do README
 *   papeis-de-parede/*.png                             fundos para relogios sem Wear OS
 *
 * Uso (na pasta smartwatch/):
 *   npm install --no-save playwright && npx playwright install chromium   # so na primeira vez
 *   node tools/gerar_imagens.js
 */
"use strict";

const fs = require("fs");
const path = require("path");
const { chromium } = require("playwright");

const RAIZ = path.resolve(__dirname, "..");
const RES = path.join(RAIZ, "watchface", "src", "main", "res");

// Mesma ordem e ids de TEMAS em tools/gerar_mostrador.py
const TEMAS = [
  ["0", "oceano"], ["1", "ambar"], ["2", "sinal"], ["3", "esmeralda"],
  ["4", "coral"], ["5", "lavanda"], ["6", "ouro"], ["7", "gelo"],
];

function fontesComoDataUrl() {
  const dir = path.join(RES, "font");
  const fontes = {};
  for (const f of fs.readdirSync(dir).filter((n) => n.endsWith(".ttf"))) {
    fontes[f.replace(/\.ttf$/, "")] = "data:font/ttf;base64," + fs.readFileSync(path.join(dir, f)).toString("base64");
  }
  return fontes;
}

function salvar(destino, dataUrl) {
  fs.mkdirSync(path.dirname(destino), { recursive: true });
  fs.writeFileSync(destino, Buffer.from(dataUrl.split(",")[1], "base64"));
  console.log(`${path.relative(RAIZ, destino)}  ${(fs.statSync(destino).size / 1024).toFixed(1)} KB`);
}

async function main() {
  const xml = fs.readFileSync(path.join(RES, "raw", "watchface.xml"), "utf8");
  const navegador = await chromium.launch();
  const pagina = await navegador.newPage();
  pagina.on("pageerror", (e) => { console.error("Erro na pagina:", e.message); process.exitCode = 1; });
  await pagina.setContent("<!DOCTYPE html><html><body></body></html>");
  await pagina.addScriptTag({ path: path.join(RAIZ, "preview", "wff-preview.js") });
  await pagina.addScriptTag({ path: path.join(RAIZ, "preview", "dados-exemplo.js") });

  await pagina.evaluate(async ({ xml, fontes }) => {
    await WffPreview.carregarFontes(fontes);
    const imagens = {};
    for (const [k, v] of Object.entries(MeridianoExemplo.ICONES)) imagens[k] = await WffPreview.carregarImagem(v);
    const renderizador = new WffPreview.Renderizador(xml);

    // 10:08:32 de uma terca-feira, 8 de dezembro (hora do preview oficial)
    const instante = (h = 10, m = 8, s = 32) => new Date(2026, 11, 8, h, m, s);

    /** Desenha o mostrador num canvas novo e devolve o canvas. */
    window.desenhar = (tamanho, opcoes = {}) => {
      const canvas = document.createElement("canvas");
      canvas.width = canvas.height = tamanho;
      const ctx = canvas.getContext("2d");
      renderizador.desenhar(ctx, tamanho, {
        agora: opcoes.agora || instante(),
        ambiente: !!opcoes.ambiente,
        config: opcoes.config || {},
        formato24: opcoes.formato24 !== false,
        idioma: "pt-BR",
        dados: { BATTERY_IS_LOW: false },
        complicacoes: opcoes.semComplicacoes ? {} : MeridianoExemplo.complicacoes(imagens),
        ocultar: opcoes.ocultar,
      });
      if (opcoes.fundoOpaco) {
        const fundo = document.createElement("canvas");
        fundo.width = fundo.height = tamanho;
        const f = fundo.getContext("2d");
        f.fillStyle = "#000";
        f.fillRect(0, 0, tamanho, tamanho);
        f.drawImage(canvas, 0, 0);
        return fundo;
      }
      return canvas;
    };
    window.png = (tamanho, opcoes) => window.desenhar(tamanho, opcoes).toDataURL("image/png");

    /** Grade de mostradores (um por tema). */
    window.grade = (temas, colunas, lado, vao) => {
      const linhas = Math.ceil(temas.length / colunas);
      const canvas = document.createElement("canvas");
      canvas.width = colunas * lado + (colunas - 1) * vao;
      canvas.height = linhas * lado + (linhas - 1) * vao;
      const ctx = canvas.getContext("2d");
      temas.forEach(([id], i) => {
        const x = (i % colunas) * (lado + vao), y = Math.floor(i / colunas) * (lado + vao);
        ctx.drawImage(window.desenhar(lado, { config: { tema: id } }), x, y);
      });
      return canvas.toDataURL("image/png");
    };
  }, { xml, fontes: fontesComoDataUrl() });

  // Preview mostrado no seletor do relogio (mesmo tamanho da tela virtual)
  salvar(path.join(RES, "drawable-nodpi", "preview.png"), await pagina.evaluate(() => png(450)));

  // Imagens do README (2x para telas de alta densidade)
  const docs = path.join(RAIZ, "docs", "imagens");
  salvar(path.join(docs, "ativo.png"), await pagina.evaluate(() => png(900)));
  salvar(path.join(docs, "ambiente.png"), await pagina.evaluate(() => png(900, { ambiente: true })));
  salvar(path.join(docs, "temas.png"), await pagina.evaluate((t) => grade(t, 4, 360, 32), TEMAS));
  salvar(path.join(docs, "estilos.png"), await pagina.evaluate(() => {
    const lado = 480, vao = 32;
    const canvas = document.createElement("canvas");
    canvas.width = 3 * lado + 2 * vao;
    canvas.height = lado;
    const ctx = canvas.getContext("2d");
    const exemplos = [
      { config: { tema: "1", estilo_hora: "0" } },
      { config: { tema: "3", estilo_hora: "2" }, agora: new Date(2026, 11, 8, 21, 47, 5), formato24: false },
      { config: { tema: "7", estilo_hora: "1", segundos: "FALSE" }, agora: new Date(2026, 11, 8, 6, 30, 0) },
    ];
    exemplos.forEach((o, i) => ctx.drawImage(desenhar(lado, o), i * (lado + vao), 0));
    return canvas.toDataURL("image/png");
  }));

  // Papeis de parede: so o anel e a marca das 12 h, sobre preto. Servem de
  // fundo em relogios que aceitam "foto personalizada" (o relogio desenha a hora).
  for (const [id, nome] of TEMAS) {
    const dataUrl = await pagina.evaluate((id) => png(480, {
      config: { tema: id, segundos: "FALSE" }, semComplicacoes: true,
      ocultar: ["hora", "data"], fundoOpaco: true,
    }), id);
    salvar(path.join(RAIZ, "papeis-de-parede", `meridiano-${nome}-480.png`), dataUrl);
  }

  await navegador.close();
}

main().catch((erro) => { console.error(erro); process.exit(1); });
