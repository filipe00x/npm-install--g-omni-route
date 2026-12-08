/*
 * Renderizador de pre-visualizacao para Watch Face Format (WFF).
 *
 * Interpreta, em um <canvas>, o subconjunto da WFF usado pelo mostrador
 * Meridiano: Group, PartDraw (Line, Arc, Ellipse, Rectangle, RoundRectangle com
 * Stroke/Fill), PartText (Text, Font, Template, Upper/Lower), PartImage,
 * DigitalClock/TimeText, Condition, configuracoes do usuario, Transform,
 * Variant (modo ambiente) e ComplicationSlot com dados simulados.
 *
 * Nao e o renderizador do Wear OS: serve para ver o design fora do relogio,
 * gerar a imagem de preview e conferir a geometria.
 */
(function (global) {
  "use strict";

  // ------------------------------------------------------------------------
  // Expressoes
  // ------------------------------------------------------------------------
  const OPERADORES = ["||", "&&", "==", "!=", "<=", ">=", "<", ">", "+", "-", "*", "/", "%",
    "!", "~", "|", "&", "?", ":", "(", ")", ","];

  function tokenizar(src) {
    const t = [];
    let i = 0;
    while (i < src.length) {
      const c = src[i];
      if (/\s/.test(c)) { i++; continue; }
      if (c === "[") {
        const fim = src.indexOf("]", i);
        if (fim < 0) throw new Error("Fonte de dados sem ']' em: " + src);
        t.push({ t: "src", v: src.slice(i + 1, fim) });
        i = fim + 1;
        continue;
      }
      if (c === '"' || c === "'") {
        const fim = src.indexOf(c, i + 1);
        t.push({ t: "str", v: src.slice(i + 1, fim) });
        i = fim + 1;
        continue;
      }
      const num = /^\d+(\.\d+)?|^\.\d+/.exec(src.slice(i));
      if (num) { t.push({ t: "num", v: parseFloat(num[0]) }); i += num[0].length; continue; }
      const id = /^[A-Za-z_][A-Za-z0-9_]*/.exec(src.slice(i));
      if (id) { t.push({ t: "id", v: id[0] }); i += id[0].length; continue; }
      const op = OPERADORES.find((o) => src.startsWith(o, i));
      if (!op) throw new Error("Caractere inesperado '" + c + "' em: " + src);
      t.push({ t: "op", v: op });
      i += op.length;
    }
    return t;
  }

  const PRECEDENCIA = { "||": 1, "&&": 2, "|": 3, "&": 4, "==": 5, "!=": 5, "<": 6, "<=": 6, ">": 6,
    ">=": 6, "+": 7, "-": 7, "*": 8, "/": 8, "%": 8 };

  function analisar(src) {
    const tk = tokenizar(src);
    let p = 0;
    const olhar = () => tk[p];
    const pegar = () => tk[p++];
    const esperar = (v) => { const x = pegar(); if (!x || x.v !== v) throw new Error("Esperava '" + v + "' em: " + src); };

    function primario() {
      const x = pegar();
      if (!x) throw new Error("Expressao incompleta: " + src);
      if (x.t === "num") return { k: "lit", v: x.v };
      if (x.t === "str") return { k: "lit", v: x.v };
      if (x.t === "src") return { k: "src", v: x.v };
      if (x.t === "op" && x.v === "(") { const e = ternario(); esperar(")"); return e; }
      if (x.t === "op" && (x.v === "-" || x.v === "!" || x.v === "~" || x.v === "+")) {
        return { k: "un", op: x.v, a: unario() };
      }
      if (x.t === "id") {
        const nome = x.v;
        if (nome === "true") return { k: "lit", v: true };
        if (nome === "false") return { k: "lit", v: false };
        if (nome === "null") return { k: "lit", v: null };
        esperar("(");
        const args = [];
        if (!(olhar() && olhar().v === ")")) {
          args.push(ternario());
          while (olhar() && olhar().v === ",") { pegar(); args.push(ternario()); }
        }
        esperar(")");
        return { k: "fn", nome, args };
      }
      throw new Error("Token inesperado '" + x.v + "' em: " + src);
    }
    function unario() { return primario(); }
    function binario(min) {
      let esq = unario();
      for (;;) {
        const x = olhar();
        if (!x || x.t !== "op" || !(x.v in PRECEDENCIA) || PRECEDENCIA[x.v] < min) return esq;
        pegar();
        const dir = binario(PRECEDENCIA[x.v] + 1);
        esq = { k: "bin", op: x.v, a: esq, b: dir };
      }
    }
    function ternario() {
      const c = binario(1);
      if (olhar() && olhar().v === "?") {
        pegar();
        const a = ternario();
        esperar(":");
        const b = ternario();
        return { k: "ter", c, a, b };
      }
      return c;
    }
    const arv = ternario();
    if (p !== tk.length) throw new Error("Sobrou texto na expressao: " + src);
    return arv;
  }

  const num = (v) => (typeof v === "boolean" ? (v ? 1 : 0) : v === null || v === undefined ? 0 : Number(v));
  const FUNCOES = {
    round: (x) => Math.round(num(x)), floor: (x) => Math.floor(num(x)), ceil: (x) => Math.ceil(num(x)),
    fract: (x) => num(x) - Math.floor(num(x)), abs: (x) => Math.abs(num(x)),
    sin: (x) => Math.sin(num(x)), cos: (x) => Math.cos(num(x)), tan: (x) => Math.tan(num(x)),
    sqrt: (x) => Math.sqrt(num(x)), pow: (a, b) => Math.pow(num(a), num(b)),
    log: (x) => Math.log(num(x)), log10: (x) => Math.log10(num(x)),
    deg: (x) => (num(x) * 180) / Math.PI, rad: (x) => (num(x) * Math.PI) / 180,
    clamp: (x, a, b) => Math.min(Math.max(num(x), num(a)), num(b)),
    subText: (s, a, b) => String(s ?? "").substring(num(a), num(b)),
    textLength: (s) => String(s ?? "").length,
  };

  function avaliar(no, ctx) {
    switch (no.k) {
      case "lit": return no.v;
      case "src": return ctx.fonte(no.v);
      case "un": {
        const a = avaliar(no.a, ctx);
        if (no.op === "-") return -num(a);
        if (no.op === "+") return num(a);
        if (no.op === "!") return !(typeof a === "boolean" ? a : num(a) !== 0);
        return ~num(a);
      }
      case "ter": return verdade(avaliar(no.c, ctx)) ? avaliar(no.a, ctx) : avaliar(no.b, ctx);
      case "fn": {
        const f = FUNCOES[no.nome];
        if (!f) throw new Error("Funcao nao suportada no preview: " + no.nome);
        return f(...no.args.map((a) => avaliar(a, ctx)));
      }
      case "bin": {
        const a = avaliar(no.a, ctx);
        if (no.op === "&&") return verdade(a) && verdade(avaliar(no.b, ctx));
        if (no.op === "||") return verdade(a) || verdade(avaliar(no.b, ctx));
        const b = avaliar(no.b, ctx);
        switch (no.op) {
          case "==": return igual(a, b);
          case "!=": return !igual(a, b);
          case "<": return num(a) < num(b);
          case "<=": return num(a) <= num(b);
          case ">": return num(a) > num(b);
          case ">=": return num(a) >= num(b);
          case "+": return typeof a === "string" || typeof b === "string" ? String(a) + String(b) : num(a) + num(b);
          case "-": return num(a) - num(b);
          case "*": return num(a) * num(b);
          case "/": return num(b) === 0 ? 0 : num(a) / num(b);
          case "%": return num(a) % num(b);
          case "|": return num(a) | num(b);
          case "&": return num(a) & num(b);
        }
      }
    }
    throw new Error("No de expressao invalido");
  }
  function igual(a, b) {
    if (a === null || b === null || a === undefined || b === undefined) return (a ?? null) === (b ?? null);
    if (typeof a === "string" || typeof b === "string") return String(a) === String(b);
    return num(a) === num(b);
  }
  function verdade(v) {
    if (typeof v === "boolean") return v;
    if (v === null || v === undefined) return false;
    if (typeof v === "string") return v.length > 0 && v !== "FALSE" && v !== "false";
    return num(v) !== 0;
  }

  const cacheExpr = new Map();
  function expressao(src, ctx) {
    let arv = cacheExpr.get(src);
    if (!arv) { arv = analisar(src); cacheExpr.set(src, arv); }
    return avaliar(arv, ctx);
  }

  // ------------------------------------------------------------------------
  // Dados do relogio (fontes de dados da WFF)
  // ------------------------------------------------------------------------
  function dadosDoTempo(agora, idioma, formato24) {
    const dia = (o) => new Intl.DateTimeFormat(idioma, o).format(agora);
    const h = agora.getHours();
    const z = (n) => String(n).padStart(2, "0");
    return {
      SECOND: agora.getSeconds(), SECOND_Z: z(agora.getSeconds()),
      MINUTE: agora.getMinutes(), MINUTE_Z: z(agora.getMinutes()),
      HOUR_0_23: h, HOUR_0_23_Z: z(h), HOUR_1_12: h % 12 === 0 ? 12 : h % 12, HOUR_0_11: h % 12,
      DAY: agora.getDate(), DAY_Z: z(agora.getDate()), MONTH: agora.getMonth() + 1, MONTH_Z: z(agora.getMonth() + 1),
      YEAR: agora.getFullYear(), DAY_OF_WEEK: agora.getDay() + 1,
      DAY_OF_WEEK_S: dia({ weekday: "short" }), DAY_OF_WEEK_F: dia({ weekday: "long" }),
      MONTH_S: dia({ month: "short" }), MONTH_F: dia({ month: "long" }),
      AMPM_STATE: h >= 12 ? 1 : 0, AMPM_STRING: h >= 12 ? "PM" : "AM",
      IS_24_HOUR_MODE: !!formato24,
    };
  }

  // ------------------------------------------------------------------------
  // Utilitarios de desenho
  // ------------------------------------------------------------------------
  function corCss(c) {
    if (!c) return null;
    if (c.length === 9) { // #AARRGGBB
      const a = parseInt(c.slice(1, 3), 16) / 255;
      const r = parseInt(c.slice(3, 5), 16), g = parseInt(c.slice(5, 7), 16), b = parseInt(c.slice(7, 9), 16);
      return `rgba(${r},${g},${b},${a.toFixed(3)})`;
    }
    return c;
  }

  const filhos = (el) => Array.from(el.children);
  const filho = (el, tag) => filhos(el).find((c) => c.tagName === tag);

  function textoDireto(el) {
    // Concatena texto e CDATA diretos, ignorando espacos de formatacao entre elementos
    let s = "";
    for (const n of el.childNodes) {
      if (n.nodeType === 4) s += n.nodeValue; // CDATA
      else if (n.nodeType === 3 && n.nodeValue.trim()) s += n.nodeValue.trim();
    }
    return s;
  }

  // ------------------------------------------------------------------------
  // Renderizador
  // ------------------------------------------------------------------------
  class Renderizador {
    constructor(xmlTexto, recursos) {
      const doc = new DOMParser().parseFromString(xmlTexto, "application/xml");
      const erro = doc.querySelector("parsererror");
      if (erro) throw new Error("XML invalido: " + erro.textContent);
      this.doc = doc;
      this.raiz = doc.documentElement;
      this.largura = parseFloat(this.raiz.getAttribute("width"));
      this.altura = parseFloat(this.raiz.getAttribute("height"));
      this.recursos = recursos || {};
      this.fontes = (recursos && recursos.fontes) || {};
      this.imagens = (recursos && recursos.imagens) || {};
      this.config = {};
      this.temas = {};
      const uc = filho(this.raiz, "UserConfigurations");
      if (uc) {
        for (const c of filhos(uc)) {
          const id = c.getAttribute("id");
          this.config[id] = c.getAttribute("defaultValue");
          if (c.tagName === "ColorConfiguration") {
            this.temas[id] = {};
            for (const o of filhos(c)) this.temas[id][o.getAttribute("id")] = o.getAttribute("colors").split(/\s+/);
          }
        }
      }
      this.configDefinicoes = uc ? filhos(uc) : [];
      this.medidas = document.createElement("canvas").getContext("2d");
      this.offscreen = document.createElement("canvas");
    }

    /** estado: { agora, ambiente, config, dados, complicacoes, formato24, idioma } */
    desenhar(ctx, tamanhoPx, estado) {
      this.estado = estado;
      this.cfg = Object.assign({}, this.config, estado.config || {});
      this.tempo = dadosDoTempo(estado.agora, estado.idioma || "pt-BR", estado.formato24 !== false);
      this.slotAtual = null;
      const s = tamanhoPx / this.largura;
      ctx.save();
      ctx.clearRect(0, 0, tamanhoPx, tamanhoPx);
      ctx.scale(s, s);
      this.escala = s;
      // Recorte circular (clipShape padrao da WFF)
      ctx.beginPath();
      ctx.arc(this.largura / 2, this.altura / 2, this.largura / 2, 0, Math.PI * 2);
      ctx.clip();
      const cena = filho(this.raiz, "Scene");
      ctx.fillStyle = corCss(cena.getAttribute("backgroundColor") || "#000000");
      ctx.fillRect(0, 0, this.largura, this.altura);
      this.filhosDe(ctx, cena);
      ctx.restore();
    }

    // Fontes de dados ------------------------------------------------------
    fonte(nome) {
      if (nome.startsWith("CONFIGURATION.")) {
        const partes = nome.split(".");
        const id = partes[1];
        const valor = this.cfg[id];
        if (this.temas[id]) {
          const cores = this.temas[id][valor] || [];
          return partes.length > 2 ? cores[parseInt(partes[2], 10)] : cores[0];
        }
        return valor;
      }
      if (nome.startsWith("COMPLICATION.")) {
        const campo = nome.slice("COMPLICATION.".length);
        const slot = this.slotAtual;
        if (!slot) return null;
        const v = slot[campo];
        return v === undefined ? null : v;
      }
      if (nome in this.tempo) return this.tempo[nome];
      const d = this.estado.dados || {};
      if (nome in d) return d[nome];
      return null;
    }

    expr(src) { return expressao(src, this); }

    cor(valor) {
      if (!valor) return null;
      const m = /^\[(.+)\]$/.exec(valor.trim());
      return corCss(m ? this.fonte(m[1]) : valor);
    }

    /** Valor efetivo de um atributo: Variant (ambiente) > Transform > atributo */
    atributo(el, nome) {
      let v = el.getAttribute(nome);
      for (const t of filhos(el)) {
        if (t.tagName === "Transform" && t.getAttribute("target") === nome) v = this.expr(t.getAttribute("value"));
      }
      if (this.estado.ambiente) {
        for (const t of filhos(el)) {
          if (t.tagName === "Variant" && t.getAttribute("target") === nome) v = this.expr(t.getAttribute("value"));
        }
      }
      return v;
    }
    numero(el, nome, padrao = 0) {
      const v = this.atributo(el, nome);
      return v === null || v === undefined || v === "" ? padrao : Number(v);
    }

    // Estrutura -------------------------------------------------------------
    filhosDe(ctx, el) {
      for (const c of filhos(el)) this.no(ctx, c);
    }

    no(ctx, el) {
      // estado.ocultar: prefixos de "name" a pular (usado para gerar papeis de parede)
      const nome = el.getAttribute("name");
      if (nome && this.estado.ocultar && this.estado.ocultar.some((p) => nome.startsWith(p))) return;
      switch (el.tagName) {
        case "Group": return this.conteiner(ctx, el, () => this.filhosDe(ctx, el));
        case "PartDraw": return this.conteiner(ctx, el, () => this.formas(ctx, el));
        case "PartText": return this.conteiner(ctx, el, () => this.textoParte(ctx, el));
        case "PartImage": return this.conteiner(ctx, el, () => this.imagemParte(ctx, el));
        case "DigitalClock": return this.conteiner(ctx, el, () => {
          for (const tt of filhos(el)) if (tt.tagName === "TimeText") this.conteiner(ctx, tt, () => this.textoHora(ctx, tt));
        });
        case "Condition": return this.condicao(ctx, el);
        case "BooleanConfiguration":
        case "ListConfiguration": {
          const valor = this.cfg[el.getAttribute("id")];
          const opcao = filhos(el).find((o) => o.getAttribute("id") === String(valor));
          if (opcao) this.filhosDe(ctx, opcao);
          return;
        }
        case "ComplicationSlot": return this.slot(ctx, el);
        default: return; // Variant, Transform, Launch, Localization etc. sao tratados pelos pais
      }
    }

    conteiner(ctx, el, desenhar) {
      const x = this.numero(el, "x"), y = this.numero(el, "y");
      const w = this.numero(el, "width"), h = this.numero(el, "height");
      const alpha = this.numero(el, "alpha", 255);
      if (alpha <= 0) return;
      const angulo = this.numero(el, "angle", 0);
      const sx = this.numero(el, "scaleX", 1), sy = this.numero(el, "scaleY", 1);
      const px = this.numero(el, "pivotX", 0.5), py = this.numero(el, "pivotY", 0.5);
      ctx.save();
      ctx.globalAlpha *= alpha / 255;
      ctx.translate(x, y);
      if (angulo || sx !== 1 || sy !== 1) {
        ctx.translate(px * w, py * h);
        ctx.rotate((angulo * Math.PI) / 180);
        ctx.scale(sx, sy);
        ctx.translate(-px * w, -py * h);
      }
      const anterior = this.caixa;
      this.caixa = { w, h };
      desenhar();
      this.caixa = anterior;
      ctx.restore();
    }

    condicao(ctx, el) {
      const nomes = {};
      const ex = filho(el, "Expressions");
      if (ex) for (const e of filhos(ex)) nomes[e.getAttribute("name")] = textoDireto(e);
      for (const c of filhos(el)) {
        if (c.tagName === "Compare") {
          const nome = c.getAttribute("expression");
          const src = nomes[nome] !== undefined ? nomes[nome] : nome;
          if (verdade(this.expr(src))) { this.filhosDe(ctx, c); return; }
        }
      }
      const d = filho(el, "Default");
      if (d) this.filhosDe(ctx, d);
    }

    slot(ctx, el) {
      const dados = (this.estado.complicacoes || {})[el.getAttribute("slotId")];
      if (!dados || dados.type === "EMPTY") return;
      const comp = filhos(el).find((c) => c.tagName === "Complication" && c.getAttribute("type") === dados.type);
      if (!comp) return;
      const anterior = this.slotAtual;
      this.slotAtual = dados;
      this.conteiner(ctx, el, () => this.filhosDe(ctx, comp));
      this.slotAtual = anterior;
    }

    // Formas ----------------------------------------------------------------
    formas(ctx, pd) {
      for (const f of filhos(pd)) {
        const tag = f.tagName;
        if (!["Line", "Arc", "Ellipse", "Rectangle", "RoundRectangle"].includes(tag)) continue;
        const n = (a) => this.numero(f, a);
        ctx.beginPath();
        if (tag === "Line") {
          ctx.moveTo(n("startX"), n("startY"));
          ctx.lineTo(n("endX"), n("endY"));
        } else if (tag === "Arc") {
          const ini = n("startAngle"), fim = n("endAngle");
          const horario = (f.getAttribute("direction") || "CLOCKWISE") === "CLOCKWISE";
          if (Math.abs(fim - ini) < 1e-6) continue;
          const toRad = (a) => ((a - 90) * Math.PI) / 180;
          ctx.ellipse(n("centerX"), n("centerY"), n("width") / 2, n("height") / 2, 0, toRad(ini), toRad(fim), !horario);
        } else if (tag === "Ellipse") {
          ctx.ellipse(n("x") + n("width") / 2, n("y") + n("height") / 2, n("width") / 2, n("height") / 2, 0, 0, Math.PI * 2);
        } else if (tag === "Rectangle") {
          ctx.rect(n("x"), n("y"), n("width"), n("height"));
        } else {
          ctx.roundRect(n("x"), n("y"), n("width"), n("height"), Math.min(n("cornerRadiusX"), n("width") / 2, n("height") / 2));
        }
        const fill = filho(f, "Fill");
        if (fill) { ctx.fillStyle = this.cor(this.atributo(fill, "color")); ctx.fill(); }
        const st = filho(f, "Stroke");
        if (st) {
          ctx.strokeStyle = this.cor(this.atributo(st, "color"));
          ctx.lineWidth = this.numero(st, "thickness", 1);
          ctx.lineCap = (st.getAttribute("cap") || "BUTT").toLowerCase();
          const dash = st.getAttribute("dashIntervals");
          ctx.setLineDash(dash ? dash.trim().split(/\s+/).map(Number) : []);
          ctx.lineDashOffset = Number(st.getAttribute("dashPhase") || 0);
          ctx.stroke();
          ctx.setLineDash([]);
        }
      }
    }

    // Texto -----------------------------------------------------------------
    conteudoFonte(font) {
      // Texto simples, CDATA, Template, Upper e Lower
      let s = "";
      for (const n of font.childNodes) {
        if (n.nodeType === 4) s += n.nodeValue;
        else if (n.nodeType === 3) { if (n.nodeValue.trim()) s += n.nodeValue.trim(); }
        else if (n.nodeType === 1) {
          if (n.tagName === "Template") s += this.template(n);
          else if (n.tagName === "Upper") s += this.conteudoFonte(n).toLocaleUpperCase(this.estado.idioma || "pt-BR");
          else if (n.tagName === "Lower") s += this.conteudoFonte(n).toLocaleLowerCase(this.estado.idioma || "pt-BR");
          else s += this.conteudoFonte(n);
        }
      }
      return s;
    }

    template(t) {
      const formato = textoDireto(t);
      const params = filhos(t).filter((p) => p.tagName === "Parameter").map((p) => this.expr(p.getAttribute("expression")));
      let i = 0;
      return formato.replace(/%(\.\d+)?([sdf])/g, (_, prec, tipo) => {
        const v = params[i++];
        if (v === null || v === undefined) return "";
        if (tipo === "d") return String(Math.trunc(num(v)));
        if (tipo === "f") return num(v).toFixed(prec ? parseInt(prec.slice(1), 10) : 6);
        return String(v);
      });
    }

    familiaCss(familia) {
      if (!familia || familia === "SYNC_TO_DEVICE") return "Roboto, 'Google Sans', system-ui, sans-serif";
      return `"${familia}", system-ui, sans-serif`;
    }

    escreverLinha(ctx, texto, font, caixa, alinhamento, elipse) {
      const tamanho = Number(font.getAttribute("size"));
      ctx.font = `${tamanho}px ${this.familiaCss(font.getAttribute("family"))}`;
      const esp = Number(font.getAttribute("letterSpacing") || 0);
      ctx.letterSpacing = `${esp * tamanho}px`;
      ctx.fillStyle = this.cor(this.atributo(font, "color") || "#FFFFFF");
      let t = texto;
      if (elipse && ctx.measureText(t).width > caixa.w) {
        while (t.length > 1 && ctx.measureText(t + "…").width > caixa.w) t = t.slice(0, -1);
        t = t.trimEnd() + "…";
      }
      const m = ctx.measureText(t);
      const asc = m.fontBoundingBoxAscent, desc = m.fontBoundingBoxDescent;
      // Linha centrada verticalmente na caixa
      const baseline = (caixa.h - (asc + desc)) / 2 + asc;
      let x = 0;
      const largura = m.width - esp * tamanho; // o espacamento final nao conta
      if (alinhamento === "CENTER") x = (caixa.w - largura) / 2;
      else if (alinhamento === "END") x = caixa.w - largura;
      ctx.textBaseline = "alphabetic";
      ctx.textAlign = "left";
      ctx.fillText(t, x, baseline);
      ctx.letterSpacing = "0px";
    }

    textoParte(ctx, pt) {
      const txt = filho(pt, "Text");
      if (!txt) return;
      const font = filho(txt, "Font");
      if (!font) return;
      const conteudo = this.conteudoFonte(font);
      if (!conteudo) return;
      this.escreverLinha(ctx, conteudo, font, { w: this.caixa.w, h: this.caixa.h },
        txt.getAttribute("align") || "CENTER", txt.getAttribute("ellipsis") === "TRUE");
    }

    textoHora(ctx, tt) {
      const font = filho(tt, "Font");
      const formato = tt.getAttribute("format");
      const hf = tt.getAttribute("hourFormat") || "SYNC_TO_DEVICE";
      const em24 = hf === "24" || (hf === "SYNC_TO_DEVICE" && this.tempo.IS_24_HOUR_MODE);
      const t = this.tempo;
      const hora = em24 ? t.HOUR_0_23 : t.HOUR_1_12;
      const z = (n) => String(n).padStart(2, "0");
      const texto = formato
        .replace(/hh/g, z(hora)).replace(/(^|[^h])h(?!h)/g, (m, p) => p + String(hora))
        .replace(/mm/g, z(t.MINUTE)).replace(/ss/g, z(t.SECOND));
      this.escreverLinha(ctx, texto, font, { w: this.caixa.w, h: this.caixa.h }, tt.getAttribute("align") || "START", false);
    }

    // Imagens -----------------------------------------------------------------
    imagemParte(ctx, pi) {
      const im = filho(pi, "Image");
      if (!im) return;
      const ref = im.getAttribute("resource");
      const m = /^\[(.+)\]$/.exec(ref);
      const img = m ? this.fonte(m[1]) : this.imagens[ref];
      if (!img || !img.complete) return;
      const { w, h } = this.caixa;
      const tint = this.cor(this.atributo(pi, "tintColor"));
      if (!tint) { ctx.drawImage(img, 0, 0, w, h); return; }
      const res = Math.max(1, Math.round(Math.max(w, h) * this.escala * 2));
      const oc = this.offscreen;
      oc.width = res; oc.height = res;
      const o = oc.getContext("2d");
      o.clearRect(0, 0, res, res);
      o.globalCompositeOperation = "source-over";
      o.drawImage(img, 0, 0, res, res);
      o.globalCompositeOperation = "source-in";
      o.fillStyle = tint;
      o.fillRect(0, 0, res, res);
      ctx.drawImage(oc, 0, 0, w, h);
    }
  }

  // ------------------------------------------------------------------------
  // Utilitario: carrega fontes TTF por nome de recurso
  // ------------------------------------------------------------------------
  async function carregarFontes(mapa) {
    const promessas = Object.entries(mapa).map(async ([nome, url]) => {
      const f = new FontFace(nome, `url(${url})`);
      await f.load();
      document.fonts.add(f);
    });
    await Promise.all(promessas);
  }

  function carregarImagem(src) {
    return new Promise((ok, erro) => {
      const i = new Image();
      i.onload = () => ok(i);
      i.onerror = erro;
      i.src = src;
    });
  }

  global.WffPreview = { Renderizador, carregarFontes, carregarImagem, analisarExpressao: analisar, avaliarExpressao: expressao };
})(window);
