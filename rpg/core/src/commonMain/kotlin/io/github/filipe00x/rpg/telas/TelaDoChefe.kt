package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.FigurasDosChefes
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Peca
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fonte
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Pecado
import io.github.filipe00x.rpg.historia.Texto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A apresentação de um chefe antes da luta. O fundo acende nas cores do pecado dele, o círculo do selo se
 * desenha atrás e o chefe sobe em silhueta, só com os olhos acesos. Num clarão, ele aparece de verdade e a
 * tela treme. Depois entra o letreiro, com o posto, o nome e o título, e por fim ele provoca o herói. O
 * fogo do chão e as brasas não param.
 *
 * Quem era outra coisa antes de virar demônio ([Chefe.antes], o Leonel) entra com o letreiro de quem era,
 * nas cores frias da Aurora. O letreiro racha em brasa ([RACHA]), quebra num clarão com outro tranco
 * ([QUEBRA]), e a cena inteira vira para as cores do pecado, com o letreiro de demônio. A provocação
 * espera por isso ([ATRASO_DA_TROCA]).
 *
 * A tela só depende do [tempo], em segundos desde o começo: o jogo desenha um quadro de cada vez, e um
 * toque pula para o fim ([duracao]). No relógio, a provocação toma o lugar do letreiro; no celular, os
 * dois ficam, entre as faixas pretas de cinema.
 */
class TelaDoChefe(val chefe: Chefe, val aparencia: Aparencia, val tempo: Float) {

    /** A provocação, já com o nome e o gênero do herói. */
    val fala: String = Texto.montar(chefe.fala, aparencia.nome, aparencia.genero)

    /** Quanto a provocação espera a mais para o letreiro rachar e trocar (só de quem tem [Chefe.antes]). */
    private val atraso = if (chefe.antes != null) ATRASO_DA_TROCA else 0f

    /** Quando a provocação começa a ser escrita. No relógio, o letreiro já fechou. */
    val inicioDaFala: Float get() = INICIO_DA_FALA + atraso

    /** Quando a provocação termina de ser escrita. */
    val fimDaFala: Float get() = inicioDaFala + fala.length / LETRAS_POR_SEGUNDO

    /** Se a apresentação acabou e o jogo espera o toque para começar a luta. */
    val prontaParaLutar: Boolean get() = tempo >= fimDaFala + ESPERA_DEPOIS_DA_FALA

    /** As cores do pecado. Quem troca de letreiro começa nas da Aurora e vira no clarão da troca. */
    private val ira = coresDo(chefe)
    private val cores = if (chefe.antes == null) ira else misturar(CORES_DA_AURORA, ira, fase(QUEBRA, QUEBRA + VIRA_A_COR))
    private val figura = Figura.de(chefe)

    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    private fun relogio(p: Pincel, ap: Aparelho) {
        val fx = ap.centroX - figura.centroX
        val fy = (ap.altura - FigurasDosChefes.LADO) / 2 + 2
        palco(
            p, 0, 0, ap.largura, ap.altura, fx, fy, zoom = 1,
            raioDoSelo = ap.largura * 3 / 8, raioDoBrilho = ap.largura * 0.5f, quantasBrasas = 22,
        )
        vinhetaRedonda(p, ap)
        luzes(p, 0, 0, ap.largura, ap.altura)
        letreiro(p, ap, yDoLetreiroNoRelogio(ap))
        falaNoRelogio(p, ap)
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val base = ap.altura - ap.margemBase
        val linhas = linhasDaFala(fala, ap)
        val zoom = zoomNoCelular(ap)
        // O chefe, o letreiro, a fala e o aviso formam um bloco, no meio do espaço entre as faixas.
        val bloco = alturaDoConteudo(figura.altura * zoom, linhas)
        val livre = base - topo - 2 * FAIXA_DE_CINEMA
        val fx = w / 2 - figura.centroX * zoom
        val fy = topo + FAIXA_DE_CINEMA + maxOf(4, (livre - bloco) / 2) - figura.topo * zoom
        palco(
            p, 0, topo, w, base - topo, fx, fy, zoom,
            raioDoSelo = w / 2 - 6, raioDoBrilho = w * 0.62f, quantasBrasas = 46,
        )
        vinhetaDosLados(p, 0, topo, w, base - topo)
        luzes(p, 0, topo, w, base - topo)
        val yLetreiro = fy + (figura.base + 1) * zoom + ESPACO_ATE_O_LETREIRO
        letreiro(p, ap, yLetreiro)
        falaNoCelular(p, ap, yLetreiro + ALTURA_DO_LETREIRO + ESPACO_ATE_A_FALA, linhas)
        // As faixas pretas de cinema descem e sobem no começo; por fora delas, as barras do sistema.
        val faixa = (FAIXA_DE_CINEMA * suave(fase(0f, FIM_DO_ESCURO))).roundToInt()
        p.retangulo(0, 0, w, topo + faixa, Paleta.PRETO)
        p.retangulo(0, base - faixa, w, ap.altura - base + faixa, Paleta.PRETO)
    }

    // ------------------------------------------------------------------ o tempo

    /** De 0 a 1 enquanto o tempo vai de [a] a [b]. */
    private fun fase(a: Float, b: Float) = ((tempo - a) / (b - a)).coerceIn(0f, 1f)

    /** Começa rápido e chega devagar. */
    private fun suave(k: Float) = 1f - (1f - k) * (1f - k) * (1f - k)

    /** O tranco do clarão: a cena treme forte e vai parando. Quem troca de letreiro treme de novo na troca. */
    private fun tremor(): Pair<Int, Int> {
        val (x1, y1) = tranco(REVELACAO, 3.2f)
        if (chefe.antes == null) return x1 to y1
        val (x2, y2) = tranco(QUEBRA, 2.6f)
        return (x1 + x2) to (y1 + y2)
    }

    private fun tranco(inicio: Float, forca: Float): Pair<Int, Int> {
        val k = (tempo - inicio) / TREMOR
        if (k < 0f || k >= 1f) return 0 to 0
        val f = forca * (1f - k) * (1f - k)
        return (sin(k * 47f) * f).roundToInt() to (cos(k * 37f) * f * 0.7f).roundToInt()
    }

    /** Depois do tranco, o chefe respira: sobe e desce um pixel. */
    private fun respiro(): Int {
        val t = tempo - REVELACAO - TREMOR
        if (t < 0f) return 0
        return (sin(t * 2f * PI.toFloat() / 2.4f) * 1.4f).roundToInt()
    }

    private fun piscando() = prontaParaLutar && (tempo - fimDaFala) % 0.9f < 0.6f

    // ------------------------------------------------------------------ o palco

    /**
     * O palco, no retângulo ([x], [y], [largura], [altura]): o fundo, o selo, o fogo do chão, a sombra,
     * o chefe e as brasas. A figura de 128×128 fica em ([fx], [fy]).
     */
    private fun palco(
        p: Pincel, x: Int, y: Int, largura: Int, altura: Int, fx: Int, fy: Int, zoom: Int,
        raioDoSelo: Int, raioDoBrilho: Float, quantasBrasas: Int,
    ) {
        val chao = fy + (figura.base + 1) * zoom
        val cx = fx + figura.centroX * zoom
        val cy = fy + figura.meio * zoom
        p.recortado(x, y, largura, altura) {
            fundo(p, x, y, largura, altura, cx, cy, raioDoBrilho, chao)
            val (tx, ty) = tremor()
            p.deslocado(tx, ty) {
                selo(p, cx, cy, raioDoSelo)
                onda(p, cx, cy, raioDoSelo, REVELACAO, cores[4])
                if (chefe.antes != null) onda(p, cx, cy, raioDoSelo, QUEBRA, ira[4])
                fogo(p, x, largura, chao, zoom)
                sombra(p, fx, chao, zoom)
                desenharChefe(p, fx, fy + respiro() * zoom, zoom)
            }
            brasas(p, x, y, largura, y + altura, quantasBrasas)
        }
    }

    /**
     * O céu escuro do pecado, mais claro em volta do chefe, e o chão, aceso pelo fogo perto da linha.
     * As misturas são pontilhadas, como nos jogos de 16 bits.
     */
    private fun fundo(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, cx: Int, cy: Int, raio: Float, chao: Int) {
        val chaoEscuro = Cor.misturar(cores[0], Paleta.PRETO, 0.35f)
        for (yy in y until y + altura) {
            if (yy < chao) {
                val v = (yy - y).toFloat() / (chao - y).coerceAtLeast(1)
                for (xx in x until x + largura) {
                    val dx = (xx - cx).toFloat()
                    val dy = (yy - cy) * 1.15f
                    val brilho = (1f - sqrt(dx * dx + dy * dy) / raio).coerceAtLeast(0f)
                    val ceu = Cor.misturar(cores[0], cores[1], pontilhar(v * 0.8f, xx, yy, 4))
                    p.ponto(xx, yy, Cor.misturar(ceu, cores[2], pontilhar(brilho * brilho * 0.85f, xx, yy, 5)))
                }
            } else {
                val perto = (1f - (yy - chao) / 16f).coerceAtLeast(0f)
                for (xx in x until x + largura) {
                    val lado = (1f - abs(xx - cx) / raio * 0.7f).coerceAtLeast(0f)
                    p.ponto(xx, yy, Cor.misturar(chaoEscuro, cores[2], pontilhar(perto * perto * lado * 0.8f, xx, yy, 4)))
                }
            }
        }
    }

    /**
     * O círculo do selo atrás do chefe: dois anéis com runas entre eles e um anel tracejado por dentro.
     * Ele se desenha a partir de cima, girando devagar.
     */
    private fun selo(p: Pincel, cx: Int, cy: Int, raio: Int) {
        val k = suave(fase(INICIO_DO_SELO, FIM_DO_SELO))
        if (k <= 0f) return
        val forte = Cor.comAlfa(cores[3], 190)
        val fraca = Cor.comAlfa(cores[2], 210)
        val giro = tempo * 0.4f
        val interno = raio - 7
        val tracejado = (raio * 0.66f).roundToInt()
        val volta = 2f * PI.toFloat()
        for (yy in -raio - 1..raio + 1) {
            for (xx in -raio - 1..raio + 1) {
                val r = sqrt((xx * xx + yy * yy).toFloat())
                val anel = when {
                    abs(r - raio) < 0.5f -> 1
                    abs(r - interno) < 0.5f -> 2
                    abs(r - tracejado) < 0.5f -> 3
                    else -> 0
                }
                if (anel == 0) continue
                var a = (atan2(yy.toFloat(), xx.toFloat()) + volta / 4f - giro) / volta
                a -= floor(a)
                if (a > k) continue
                when (anel) {
                    1 -> p.ponto(cx + xx, cy + yy, forte)
                    2 -> p.ponto(cx + xx, cy + yy, fraca)
                    else -> if ((a * 72f).toInt() % 2 == 0) p.ponto(cx + xx, cy + yy, fraca)
                }
            }
        }
        val runas = 16
        for (i in 0 until runas) {
            val f = i / runas.toFloat()
            if (f > k) break
            val a = giro + f * volta - volta / 4f
            val rx = (cx + cos(a) * (raio - 3.5f)).roundToInt()
            val ry = (cy + sin(a) * (raio - 3.5f)).roundToInt()
            if (i % 4 == 0) {
                losango(p, rx, ry, cores[4])
            } else {
                val runa = RUNAS[i % RUNAS.size]
                for (j in 0 until 9) if (runa[j] == '#') p.ponto(rx - 1 + j % 3, ry - 1 + j / 3, forte)
            }
        }
    }

    /** A onda do clarão que começa em [inicio], que sai de trás do chefe e se apaga. */
    private fun onda(p: Pincel, cx: Int, cy: Int, raio: Int, inicio: Float, base: Int) {
        val k = (tempo - inicio) / 0.45f
        if (k < 0f || k >= 1f) return
        val r = raio * (0.35f + 1.3f * suave(k))
        val cor = Cor.comAlfa(Cor.misturar(base, Paleta.BRANCO, 0.4f), (230 * (1f - k)).toInt())
        val limite = r.toInt() + 2
        for (yy in -limite..limite) {
            for (xx in -limite..limite) {
                val d = sqrt((xx * xx + yy * yy).toFloat())
                if (abs(d - r) < 1f) p.ponto(cx + xx, cy + yy, cor)
            }
        }
    }

    /** O fogo do pecado, em línguas que sobem da linha do chão atrás do chefe e crescem no clarão. */
    private fun fogo(p: Pincel, x: Int, largura: Int, chao: Int, zoom: Int) {
        val clarao = if (tempo < REVELACAO) 0f else 1f - fase(REVELACAO, REVELACAO + 0.7f)
        val forca = fase(0.1f, 0.9f) * (1f + 0.9f * clarao)
        if (forca <= 0f) return
        for (xx in x until x + largura) {
            val onda = 0.55f * sin(xx * 0.31f + tempo * 5.7f) + 0.3f * sin(xx * 0.13f - tempo * 3.3f) +
                0.15f * sin(xx * 0.83f + tempo * 9.1f)
            val lingua = (onda + 1f) / 2f
            val alto = (3f + 15f * lingua * lingua * lingua) * forca * (1f + 0.45f * (zoom - 1))
            for (j in 0 until alto.roundToInt()) {
                val nivel = pontilhar(j / alto, xx, chao - j, 4)
                val cor = when {
                    nivel < 0.25f -> cores[4]
                    nivel < 0.5f -> cores[3]
                    nivel < 0.75f -> cores[2]
                    else -> cores[1]
                }
                p.ponto(xx, chao - 1 - j, cor)
            }
        }
    }

    private fun sombra(p: Pincel, fx: Int, chao: Int, zoom: Int) {
        val k = fase(INICIO_DA_SUBIDA, REVELACAO)
        if (k <= 0f) return
        val cx = fx + (figura.pesX0 + figura.pesX1 + 1) * zoom / 2
        val rx = ((figura.pesX1 - figura.pesX0) / 2 + 5) * zoom
        p.elipseCheia(cx, chao, rx, 3 * zoom, Cor.comAlfa(Paleta.PRETO, (130 * k).toInt()))
    }

    /**
     * O chefe. Antes do clarão, é uma silhueta escura de borda acesa que sobe do chão, só com os olhos
     * brilhando; no clarão, ele aparece com as cores de verdade, saindo do branco.
     */
    private fun desenharChefe(p: Pincel, fx: Int, fy: Int, zoom: Int) {
        val peca = figura.peca
        val s = peca.sprite
        val x0 = fx + peca.x * zoom
        if (tempo < REVELACAO) {
            val k = fase(INICIO_DA_SUBIDA, REVELACAO)
            if (k <= 0f) return
            val subida = ((1f - suave(k)) * SUBIDA * zoom).roundToInt()
            val a = (k * 2.5f).coerceAtMost(1f)
            val y0 = fy + peca.y * zoom + subida
            val borda = Cor.comAlfa(cores[3], (210 * a).toInt())
            ampliado(p, s, x0 - 1, y0, zoom) { borda }
            ampliado(p, s, x0 + 1, y0, zoom) { borda }
            ampliado(p, s, x0, y0 - 1, zoom) { borda }
            ampliado(p, s, x0, y0 + 1, zoom) { borda }
            val corpo = Cor.comAlfa(Cor.misturar(cores[0], Paleta.PRETO, 0.5f), (255 * a).toInt())
            ampliado(p, s, x0, y0, zoom) { corpo }
            olhos(p, fx, fy + subida, zoom, a)
            return
        }
        val y0 = fy + peca.y * zoom
        val k = fase(REVELACAO, REVELACAO + 0.22f)
        if (k >= 1f) {
            ampliado(p, s, x0, y0, zoom) { it }
            return
        }
        val luz = Cor.misturar(cores[4], Paleta.BRANCO, 0.6f)
        ampliado(p, s, x0, y0, zoom) { Cor.misturar(luz, it, k) }
    }

    /** Os olhos acesos na silhueta, com um brilho em volta. */
    private fun olhos(p: Pincel, fx: Int, fy: Int, zoom: Int, a: Float) {
        val o = figura.olhos
        val s = figura.peca.sprite
        val brilho = Cor.comAlfa(cores[4], (70 * a).toInt())
        for (i in o.indices step 2) {
            val x = fx + o[i] * zoom
            val y = fy + o[i + 1] * zoom
            p.retangulo(x - zoom, y, zoom, zoom, brilho)
            p.retangulo(x + zoom, y, zoom, zoom, brilho)
            p.retangulo(x, y - zoom, zoom, zoom, brilho)
            p.retangulo(x, y + zoom, zoom, zoom, brilho)
        }
        for (i in o.indices step 2) {
            val c = s[o[i] - figura.peca.x, o[i + 1] - figura.peca.y]
            val cor = Cor.comAlfa(Cor.misturar(c, Paleta.BRANCO, 0.2f), (255 * a).toInt())
            p.retangulo(fx + o[i] * zoom, fy + o[i + 1] * zoom, zoom, zoom, cor)
        }
    }

    /** As brasas que sobem do fundo do palco ([fundo]) até o alto ([y]) e se apagam no caminho. */
    private fun brasas(p: Pincel, x: Int, y: Int, largura: Int, fundo: Int, quantas: Int) {
        val forca = fase(0.2f, 1.2f)
        if (forca <= 0f) return
        val subida = (fundo - y + 6).toFloat()
        for (i in 0 until quantas) {
            val vel = 10f + 18f * sorte(i, 2)
            val ciclo = subida / vel
            val f = ((tempo + sorte(i, 3) * ciclo) % ciclo) / ciclo
            val by = (fundo - f * subida).toInt()
            val bx = (x + sorte(i, 1) * largura + sin(tempo * (1.1f + sorte(i, 4) * 1.7f) + i) * 3f).toInt()
            val vida = (1f - f) * forca
            p.ponto(bx, by, Cor.comAlfa(if (i % 3 == 0) cores[4] else cores[3], (255 * vida).toInt()))
            if (i % 4 == 0) p.ponto(bx, by + 1, Cor.comAlfa(cores[2], (190 * vida).toInt()))
        }
    }

    /** O relógio escurece perto da borda redonda. */
    private fun vinhetaRedonda(p: Pincel, ap: Aparelho) {
        val r = ap.largura / 2f
        p.filtrar(0, 0, ap.largura, ap.altura) { cor, px, py ->
            val dx = px + 0.5f - ap.largura / 2f
            val dy = py + 0.5f - ap.altura / 2f
            val f = ((sqrt(dx * dx + dy * dy) / r - 0.6f) / 0.4f).coerceIn(0f, 1f)
            if (f <= 0f) cor else Cor.misturar(cor, Paleta.PRETO, f * f * 0.7f)
        }
    }

    /** O celular escurece dos lados. */
    private fun vinhetaDosLados(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        val meio = x + largura / 2f
        p.filtrar(x, y, largura, altura) { cor, px, _ ->
            val f = ((abs(px + 0.5f - meio) / (largura / 2f) - 0.55f) / 0.45f).coerceIn(0f, 1f)
            if (f <= 0f) cor else Cor.misturar(cor, Paleta.PRETO, f * f * 0.6f)
        }
    }

    /** O escuro do começo, que vai clareando, e o clarão da revelação. */
    private fun luzes(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        val k = fase(0f, FIM_DO_ESCURO)
        if (k < 1f) p.retangulo(x, y, largura, altura, Cor.comAlfa(Paleta.PRETO, ((1f - k) * 255).toInt()))
        val c = (tempo - REVELACAO) / CLARAO
        if (c in 0f..1f) {
            val cor = Cor.misturar(cores[4], Paleta.BRANCO, 0.45f)
            p.retangulo(x, y, largura, altura, Cor.comAlfa(cor, (165 * (1f - c) * (1f - c)).toInt()))
        }
        // Na quebra, um clarão quente e forte, que esconde as cores virando por baixo dele.
        val q = (tempo - QUEBRA) / CLARAO_DA_QUEBRA
        if (chefe.antes != null && q in 0f..1f) {
            val cor = Cor.misturar(ira[4], Paleta.BRANCO, 0.55f)
            p.retangulo(x, y, largura, altura, Cor.comAlfa(cor, (230 * (1f - q) * (1f - q)).toInt()))
        }
    }

    // ------------------------------------------------------------------ o letreiro e a fala

    /**
     * O letreiro: uma faixa escura que abre do meio, com o posto, o nome grande e o título. Quem tem
     * [Chefe.antes] entra com o letreiro de quem era, que racha, quebra em cacos e dá lugar ao de demônio.
     */
    private fun letreiro(p: Pincel, ap: Aparelho, y: Int) {
        val abre = suave(fase(INICIO_DO_LETREIRO, INICIO_DO_LETREIRO + ABRE_O_LETREIRO))
        if (abre <= 0f) return
        // No relógio, o letreiro fecha antes da fala, que fica no lugar dele.
        val fecha = if (ap.redondo) fase(inicioDaFala - FECHA_O_LETREIRO, inicioDaFala) else 0f
        if (fecha >= 1f) return
        val meio = y + ALTURA_DO_LETREIRO / 2
        val meia = ((ALTURA_DO_LETREIRO / 2f) * abre * (1f - suave(fecha))).roundToInt().coerceAtLeast(1)
        val w = ap.largura
        p.retangulo(0, meio - meia, w, 2 * meia, Cor.comAlfa(Cor.misturar(cores[0], Paleta.PRETO, 0.45f), 225))
        p.linhaH(0, meio - meia - 1, w, cores[3])
        p.linhaH(0, meio + meia, w, cores[3])
        p.linhaH(0, meio - meia, w, Cor.comAlfa(cores[1], 200))
        p.linhaH(0, meio + meia - 1, w, Cor.comAlfa(cores[1], 200))
        val antes = chefe.antes
        val trocou = antes == null || tempo >= QUEBRA
        val entra = if (antes != null && trocou) {
            suave(fase(QUEBRA, QUEBRA + 0.3f))
        } else {
            suave(fase(INICIO_DO_LETREIRO + ABRE_O_LETREIRO * 0.5f, INICIO_DO_LETREIRO + ABRE_O_LETREIRO + 0.25f))
        }
        if (entra > 0f) {
            // O letreiro de demônio entra pelo lado contrário; enquanto o velho racha, as letras tremem.
            val desliza = ((1f - entra) * 40f).roundToInt() * (if (antes != null && trocou) -1 else 1)
            val racha = if (antes != null && !trocou) fase(RACHA, QUEBRA) else 0f
            val treme = if (racha > 0f) (sin(tempo * 73f) * (0.6f + 1.6f * racha)).roundToInt() else 0
            val posto = if (trocou) chefe.nomeDoPosto else antes!!.posto
            val nome = if (trocou) chefe.nome else antes!!.nome
            val titulo = if (trocou) chefe.titulo else antes!!.titulo
            val brilho = if (antes != null && trocou) QUEBRA + 0.4f else BRILHO_DO_NOME
            p.recortado(0, meio - meia, w, 2 * meia) {
                posto(p, ap, posto, ap.centroX + desliza + treme, y)
                nome(p, nome, ap.centroX - desliza - treme, y + 15, fatorDoNome(nome, ap, y), brilho)
                titulo(p, ap, titulo, ap.centroX + desliza + treme, y + 31)
            }
        }
        if (antes != null) {
            rachaduras(p, ap.centroX, meio, meia, w)
            cacos(p, meio, meia, w)
        }
    }

    /**
     * As rachaduras do letreiro de quem o chefe era: saem do meio e correm para os lados, tortas, em
     * brasa, até ele quebrar.
     */
    private fun rachaduras(p: Pincel, cx: Int, meio: Int, meia: Int, w: Int) {
        val k = fase(RACHA, QUEBRA)
        if (k <= 0f || tempo >= QUEBRA) return
        val brasa = ira[4]
        val volta = Cor.comAlfa(ira[2], 210)
        p.recortado(0, meio - meia, w, 2 * meia) {
            for (i in 0 until RACHADURAS) {
                val lado = if (i % 2 == 0) 1 else -1
                var x = cx + ((sorte(i, 7) - 0.5f) * 14f).roundToInt()
                var yy = meio + ((sorte(i, 8) - 0.5f) * meia).roundToInt()
                val alcance = (w / 2 + 8) * (0.4f + 0.6f * sorte(i, 9)) * suave(k)
                var andou = 0f
                var j = 0
                while (andou < alcance) {
                    val passo = 3 + (sorte(i, 20 + j) * 4f).toInt()
                    val nx = x + lado * passo
                    val ny = (yy + ((sorte(i, 40 + j) - 0.5f) * 6f).roundToInt()).coerceIn(meio - meia + 1, meio + meia - 2)
                    p.linha(x, yy - 1, nx, ny - 1, volta)
                    p.linha(x, yy + 1, nx, ny + 1, volta)
                    p.linha(x, yy, nx, ny, brasa)
                    x = nx
                    yy = ny
                    andou += passo
                    j++
                }
            }
        }
    }

    /** No clarão da troca, o letreiro velho se parte em cacos que voam e caem. */
    private fun cacos(p: Pincel, meio: Int, meia: Int, w: Int) {
        val t = tempo - QUEBRA
        if (t < 0f || t > VOAM_OS_CACOS) return
        val vida = 1f - t / VOAM_OS_CACOS
        val cor = Cor.comAlfa(Cor.misturar(CORES_DA_AURORA[1], Paleta.PRETO, 0.2f), (240 * vida).toInt())
        val beira = Cor.comAlfa(CORES_DA_AURORA[3], (240 * vida).toInt())
        val brasa = Cor.comAlfa(ira[4], (240 * vida).toInt())
        for (i in 0 until CACOS) {
            val x0 = sorte(i, 11) * w
            val y0 = meio + (sorte(i, 12) - 0.5f) * 2f * meia
            val vx = (sorte(i, 13) - 0.5f) * 110f
            val vy = (if (y0 < meio) -1f else 1f) * (25f + 60f * sorte(i, 14))
            val x = (x0 + vx * t).roundToInt()
            val y = (y0 + vy * t + 170f * t * t).roundToInt()
            val lado = 2 + (sorte(i, 15) * 4f).toInt()
            p.retangulo(x, y, lado, lado - 1, cor)
            p.linhaH(x, y, lado, beira)
            if (i % 3 == 0) p.ponto(x + lado - 1, y + lado - 2, brasa)
        }
    }

    /**
     * O posto, em letras pequenas e espaçadas (juntas, se espaçadas não couberem), com um traço de cada
     * lado quando cabe.
     */
    private fun posto(p: Pincel, ap: Aparelho, posto: String, cx: Int, y: Int) {
        val texto = posto.uppercase()
        val f = Fontes.mini
        val util = larguraUtil(ap, y + 3, y + 9)
        val extra = if (larguraEspacada(texto, f, 1) <= util) 1 else 0
        val largura = larguraEspacada(texto, f, extra)
        val x = cx - largura / 2
        escreverEspacado(p, texto, x, y + 5, cores[4], f, extra)
        if (largura + 2 * (TRACO + 4) <= util) {
            p.linhaH(x - 4 - TRACO, y + 7, TRACO, cores[2])
            p.linhaH(x + largura + 4, y + 7, TRACO, cores[2])
        }
    }

    /**
     * O nome em maiúsculas, ampliado [fator] vezes, com degradê de cima para baixo (do claro para a cor do
     * pecado), contorno e sombra. Em [brilho], logo depois de entrar, um brilho atravessa as letras.
     */
    private fun nome(p: Pincel, nome: String, cx: Int, topo: Int, fator: Int, brilho: Float) {
        val f = Fontes.normal
        val texto = nome.uppercase()
        val extra = if (fator > 1) 1 else 0
        val largura = larguraEspacada(texto, f, extra)
        val img = Imagem(largura, f.altura)
        escreverEspacado(Pincel(img), texto, 0, 0, Paleta.BRANCO, f, extra)
        val x0 = cx - largura * fator / 2
        val y0 = topo - f.topoMaiuscula * fator
        val sombra = Cor.misturar(cores[0], Paleta.PRETO, 0.7f)
        val contorno = Cor.misturar(cores[1], Paleta.PRETO, 0.3f)
        fun acesos(bloco: (Int, Int) -> Unit) {
            for (iy in 0 until img.altura) for (ix in 0 until img.largura) if (img[ix, iy] ushr 24 != 0) bloco(ix, iy)
        }
        acesos { ix, iy -> p.retangulo(x0 + ix * fator, y0 + iy * fator + 1, fator + 1, fator + 1, sombra) }
        acesos { ix, iy -> p.retangulo(x0 + ix * fator - 1, y0 + iy * fator - 1, fator + 2, fator + 2, contorno) }
        val alturaDasLetras = f.alturaMaiuscula * fator - 1f
        val passa = fase(brilho, brilho + 0.5f)
        val faixa = -12f + (largura * fator + 30f) * passa
        acesos { ix, iy ->
            for (sy in 0 until fator) {
                for (sx in 0 until fator) {
                    val px = ix * fator + sx
                    val py = iy * fator + sy
                    val t = ((py - f.topoMaiuscula * fator) / alturaDasLetras).coerceIn(0f, 1f)
                    var cor = if (t < 0.45f) Cor.misturar(Paleta.TEXTO, cores[4], t / 0.45f) else Cor.misturar(cores[4], cores[3], (t - 0.45f) / 0.55f)
                    if (passa in 0.001f..0.999f && abs(px - py * 0.6f - faixa) < 2.5f) cor = Cor.misturar(cor, Paleta.BRANCO, 0.75f)
                    p.ponto(x0 + px, y0 + py, cor)
                }
            }
        }
    }

    /** O título, com um losango de cada lado quando cabe (no relógio menor, o mais longo vai sem eles). */
    private fun titulo(p: Pincel, ap: Aparelho, titulo: String, cx: Int, y: Int) {
        val f = Fontes.normal
        val largura = f.largura(titulo)
        val x = cx - largura / 2
        p.texto(titulo, x, y, Paleta.TEXTO, f, sombra = Paleta.PRETO)
        if (largura + 2 * LOSANGO > larguraUtil(ap, y, y + 10)) return
        val meio = y + f.topoMaiuscula + f.alturaMaiuscula / 2
        losango(p, x - 6, meio, cores[3])
        losango(p, x + largura + 5, meio, cores[3])
    }

    /** O pedaço de [linhas] que já foi escrito, à razão de [LETRAS_POR_SEGUNDO]. */
    private fun digitadas(linhas: List<String>): List<String> {
        var resta = ((tempo - inicioDaFala) * LETRAS_POR_SEGUNDO).toInt()
        return linhas.map { linha ->
            val parte = linha.take(resta.coerceAtLeast(0))
            resta -= linha.length + 1
            parte
        }
    }

    /** No relógio, a fala fica onde ficam as do diálogo, na faixa mais larga do círculo. */
    private fun falaNoRelogio(p: Pincel, ap: Aparelho) {
        if (tempo < inicioDaFala) return
        val largura = TelaDialogo.larguraDaCaixa(ap)
        val linhas = quebrarFala(fala, ap)
        val n = linhasDaFala(fala, ap)
        val entra = suave(fase(inicioDaFala, inicioDaFala + 0.2f))
        // A caixa fica onde a dos diálogos fica; se a fala passar de uma página, ela cresce para cima.
        val acima = (n - TelaDialogo.linhasPorPagina(ap)).coerceAtLeast(0) * Componentes.LINHA
        val y = ap.centroY - 6 - acima + ((1f - entra) * 8f).roundToInt()
        Componentes.caixaDeTexto(
            p, ap.centroX - largura / 2, y, largura, digitadas(linhas), n,
            nome = chefe.nome, continua = piscando(),
        )
    }

    /** No celular, a fala fica embaixo do letreiro, com o aviso de tocar para lutar. */
    private fun falaNoCelular(p: Pincel, ap: Aparelho, y: Int, linhas: Int) {
        if (tempo < inicioDaFala) return
        val largura = ap.largura - 12
        val texto = quebrarFala(fala, ap)
        val entra = suave(fase(inicioDaFala, inicioDaFala + 0.2f))
        val yy = y + ((1f - entra) * 8f).roundToInt()
        val altura = Componentes.caixaDeTexto(p, 6, yy, largura, digitadas(texto), linhas, nome = chefe.nome)
        if (piscando()) p.textoCentro("Toque para lutar", ap.centroX, y + altura + 12, Paleta.TEXTO, sombra = Paleta.PRETO)
    }

    companion object {
        /** O escuro do começo some até aqui (e as faixas de cinema do celular descem). */
        const val FIM_DO_ESCURO = 0.45f
        const val INICIO_DO_SELO = 0.15f
        const val FIM_DO_SELO = 1.0f
        const val INICIO_DA_SUBIDA = 0.35f

        /** O clarão: o chefe aparece de verdade. */
        const val REVELACAO = 1.05f
        const val CLARAO = 0.26f
        const val TREMOR = 0.4f
        const val INICIO_DO_LETREIRO = 1.35f
        const val ABRE_O_LETREIRO = 0.22f
        const val FECHA_O_LETREIRO = 0.22f
        private const val BRILHO_DO_NOME = 1.95f

        /**
         * Quando a provocação começa a ser escrita, se o letreiro não troca. No relógio, o letreiro já
         * fechou. Quem troca de letreiro começa [ATRASO_DA_TROCA] depois (veja [inicioDaFala]).
         */
        const val INICIO_DA_FALA = 3.3f

        /** Quem troca de letreiro: ele começa a rachar em [RACHA] e quebra em [QUEBRA], com outro clarão. */
        const val RACHA = 2.6f
        const val QUEBRA = 3.05f
        const val ATRASO_DA_TROCA = 1.4f
        private const val VIRA_A_COR = 0.12f
        private const val CLARAO_DA_QUEBRA = 0.4f
        private const val VOAM_OS_CACOS = 0.7f
        private const val RACHADURAS = 7
        private const val CACOS = 26

        /** As cores frias da Aurora, de quem o chefe era antes da troca, da mais escura à mais clara. */
        private val CORES_DA_AURORA = intArrayOf(0x060A14, 0x101C34, 0x22385E, 0x5E7EAE, 0xC4D6F0).map { Cor.rgb(it) }.toIntArray()

        private fun misturar(de: IntArray, para: IntArray, t: Float) = IntArray(de.size) { Cor.misturar(de[it], para[it], t) }
        const val LETRAS_POR_SEGUNDO = 30f
        private const val ESPERA_DEPOIS_DA_FALA = 0.3f

        /** A altura da faixa do letreiro. */
        const val ALTURA_DO_LETREIRO = 44
        private const val ESPACO_ATE_O_LETREIRO = 10
        private const val ESPACO_ATE_A_FALA = 18
        private const val FAIXA_DE_CINEMA = 18
        private const val SUBIDA = 18f
        private const val MARGEM = 6
        private const val TRACO = 10

        /** O espaço de um losango ao lado do título. */
        private const val LOSANGO = 7

        /** Runas de 3×3 entre os anéis do selo. */
        private val RUNAS = listOf("#.#.#.#.#", "###.#..#.", "#..###..#", "##..#..##", "#.####..#", "..#.#.#..", ".#.#.#.#.")

        private val BAYER = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

        /** [t] (de 0 a 1) arredondado em [niveis] degraus, com o pontilhado ordenado de Bayer. */
        private fun pontilhar(t: Float, x: Int, y: Int, niveis: Int): Float {
            val limiar = (BAYER[(y and 3) * 4 + (x and 3)] + 0.5f) / 16f
            val v = t.coerceIn(0f, 1f) * niveis
            val degrau = floor(v)
            return ((degrau + if (v - degrau > limiar) 1f else 0f) / niveis).coerceIn(0f, 1f)
        }

        /** Um número de 0 a 1 que só depende de [i] e [k]: espalha as brasas sem sorteio. */
        private fun sorte(i: Int, k: Int): Float {
            var h = i * 374761393 + k * 668265263
            h = (h xor (h ushr 13)) * 1274126177
            h = h xor (h ushr 16)
            return (h and 0xFFFF) / 65536f
        }

        private fun losango(p: Pincel, x: Int, y: Int, cor: Int) {
            p.ponto(x, y, cor)
            p.ponto(x - 1, y, cor)
            p.ponto(x + 1, y, cor)
            p.ponto(x, y - 1, cor)
            p.ponto(x, y + 1, cor)
        }

        private fun larguraEspacada(texto: String, f: Fonte, extra: Int) =
            if (texto.isEmpty()) 0 else f.largura(texto) + extra * (texto.length - 1)

        private fun escreverEspacado(p: Pincel, texto: String, x: Int, y: Int, cor: Int, f: Fonte, extra: Int) {
            var cx = x
            for (c in texto) {
                p.texto(c.toString(), cx, y, cor, f)
                cx += f.glifo(c).largura + f.espacamento + extra
            }
        }

        /** As cores de cada pecado, da mais escura à mais clara. O Rei tem as dele, de sangue. */
        private fun coresDo(chefe: Chefe): IntArray = when (chefe.pecado) {
            Pecado.IRA -> intArrayOf(0x1A0604, 0x3A0C08, 0x6A1A10, 0xA83A1C, 0xF07838)
            Pecado.GULA -> intArrayOf(0x0C1206, 0x1E2C0E, 0x3A5418, 0x6C8A2A, 0xB4D25A)
            Pecado.GANANCIA -> intArrayOf(0x041414, 0x0C3030, 0x165856, 0x2A8C84, 0x7ED8C8)
            Pecado.SOBERBA -> intArrayOf(0x0C0A1E, 0x1E1A48, 0x3A3482, 0x6662C4, 0xB0ACF0)
            null -> intArrayOf(0x140306, 0x34060E, 0x620C1A, 0x9E1A2A, 0xDC3442)
        }.map { Cor.rgb(it) }.toIntArray()

        /** O y do letreiro no relógio: na faixa larga do círculo, um pouco abaixo do meio. */
        fun yDoLetreiroNoRelogio(ap: Aparelho) = ap.altura * 60 / 100 - ALTURA_DO_LETREIRO / 2

        /** A largura que o letreiro tem para o texto entre as linhas [y0] e [y1]. */
        private fun larguraUtil(ap: Aparelho, y0: Int, y1: Int) =
            if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(y0, y1) - 2 * MARGEM else ap.largura - 2 * MARGEM

        /** Quantas vezes o nome é ampliado no letreiro em [y]: 2 se couber; se não, 1. */
        fun fatorDoNome(chefe: Chefe, ap: Aparelho, y: Int = yDoLetreiro(ap)): Int = fatorDoNome(chefe.nome, ap, y)

        private fun fatorDoNome(nome: String, ap: Aparelho, y: Int): Int {
            val largura = larguraEspacada(nome.uppercase(), Fontes.normal, 1)
            return if (2 * largura + 2 <= larguraUtil(ap, y + 14, y + 30)) 2 else 1
        }

        /** O y do letreiro no aparelho (no celular, o do chefe cuja fala tem mais linhas não muda nada). */
        private fun yDoLetreiro(ap: Aparelho) = if (ap.redondo) yDoLetreiroNoRelogio(ap) else 0

        /**
         * O que não cabe no letreiro de [chefe] no aparelho, mesmo com o nome no tamanho normal (nos dois
         * letreiros, se ele troca).
         */
        fun problemasDoLetreiro(chefe: Chefe, ap: Aparelho): List<String> {
            val erros = problemas(chefe.nomeDoPosto, chefe.nome, chefe.titulo, ap).toMutableList()
            val antes = chefe.antes
            if (antes != null) erros += problemas(antes.posto, antes.nome, antes.titulo, ap).map { "antes da troca, $it" }
            return erros
        }

        private fun problemas(posto: String, nome: String, titulo: String, ap: Aparelho): List<String> {
            val y = yDoLetreiro(ap)
            val erros = mutableListOf<String>()
            if (larguraEspacada(posto.uppercase(), Fontes.mini, 0) > larguraUtil(ap, y + 3, y + 9)) erros += "o posto ($posto) não cabe"
            if (Fontes.normal.largura(nome.uppercase()) + 2 > larguraUtil(ap, y + 14, y + 30)) erros += "o nome ($nome) não cabe"
            if (Fontes.normal.largura(titulo) + 2 > larguraUtil(ap, y + 31, y + 41)) erros += "o título ($titulo) não cabe"
            return erros
        }

        /** A altura do chefe, do letreiro, da fala de [linhas] linhas e do aviso, no celular. */
        private fun alturaDoConteudo(alturaDaFigura: Int, linhas: Int) =
            alturaDaFigura + ESPACO_ATE_O_LETREIRO + ALTURA_DO_LETREIRO + ESPACO_ATE_A_FALA +
                Componentes.alturaDaCaixa(linhas) + 12 + Componentes.LINHA

        /**
         * Quantas vezes o chefe é ampliado no celular: 2, se o mais alto deles, o letreiro e uma fala de 3
         * linhas couberem entre as faixas de cinema; se não (num celular mais baixo), 1. É igual para todos
         * os chefes, para nenhum parecer menor que os outros. Os mais largos perdem as pontas dos lados.
         */
        fun zoomNoCelular(ap: Aparelho): Int {
            val livre = ap.altura - ap.margemTopo - ap.margemBase - 2 * FAIXA_DE_CINEMA
            val maisAlta = Chefe.entries.maxOf { Figura.de(it).altura }
            return if (alturaDoConteudo(2 * maisAlta, LINHAS_DA_FALA_NO_CELULAR) + 8 <= livre) 2 else 1
        }

        /**
         * As linhas da fala. No relógio, a última não chega ao canto da seta de "continua", que pisca no
         * fim: se chegar, ela é quebrada de novo, mais curta.
         */
        private fun quebrarFala(fala: String, ap: Aparelho): List<String> {
            val f = Fontes.normal
            if (!ap.redondo) return f.quebrar(fala, ap.largura - 24)
            val linhas = f.quebrar(fala, TelaDialogo.larguraDoTexto(ap))
            val semSeta = TelaDialogo.larguraDoTexto(ap) - Interface.SETA_BAIXO.largura - 2
            val ultima = linhas.lastOrNull() ?: return linhas
            return if (f.largura(ultima) <= semSeta) linhas else linhas.dropLast(1) + f.quebrar(ultima, semSeta)
        }

        /**
         * Quantas linhas a caixa da fala tem no aparelho: as que a fala ocupa, no mínimo 2. No relógio,
         * cabem até [LINHAS_DA_FALA_NO_RELOGIO] (uma a mais que nos diálogos, só com nomes bem largos no
         * relógio menor).
         */
        fun linhasDaFala(fala: String, ap: Aparelho): Int = quebrarFala(fala, ap).size.coerceAtLeast(2)

        /** O máximo de linhas da fala no relógio; no celular, ela tem no máximo 3. */
        const val LINHAS_DA_FALA_NO_RELOGIO = 5
        const val LINHAS_DA_FALA_NO_CELULAR = 3

        /** Quanto dura a apresentação, até o "Toque para lutar". Um toque antes disso pula para cá. */
        fun duracao(chefe: Chefe, aparencia: Aparencia): Float {
            val tela = TelaDoChefe(chefe, aparencia, 0f)
            return tela.fimDaFala + ESPERA_DEPOIS_DA_FALA
        }
    }
}

/** Uma figura de chefe já estudada: onde ficam os pés e o meio, e onde estão os olhos. */
private class Figura(val peca: Peca, val olhos: IntArray) {
    /** A linha mais baixa com desenho (os pés), na grade de 128. */
    val base: Int

    /** A linha mais alta com desenho, a altura do desenho e o meio dele, de cima a baixo (o centro do selo). */
    val topo: Int
    val altura: Int
    val meio: Int

    /** O meio do desenho, da esquerda à direita: a figura fica centrada por ele. */
    val centroX: Int

    /** Onde começa e termina a parte de baixo, para a sombra. */
    val pesX0: Int
    val pesX1: Int

    init {
        val s = peca.sprite
        var primeira = -1
        var ultima = 0
        for (y in 0 until s.altura) {
            for (x in 0 until s.largura) {
                if (s[x, y] ushr 24 != 0) {
                    if (primeira < 0) primeira = y
                    ultima = y
                }
            }
        }
        base = peca.y + ultima
        topo = peca.y + primeira
        altura = ultima - primeira + 1
        meio = peca.y + (primeira + ultima) / 2
        var esquerda = s.largura
        var direita = 0
        for (y in 0 until s.altura) {
            for (x in 0 until s.largura) {
                if (s[x, y] ushr 24 != 0) {
                    esquerda = minOf(esquerda, x)
                    direita = maxOf(direita, x)
                }
            }
        }
        centroX = peca.x + (esquerda + direita + 1) / 2
        var x0 = s.largura
        var x1 = 0
        for (y in maxOf(0, ultima - 6)..ultima) {
            for (x in 0 until s.largura) {
                if (s[x, y] ushr 24 != 0) {
                    x0 = minOf(x0, x)
                    x1 = maxOf(x1, x)
                }
            }
        }
        pesX0 = peca.x + x0
        pesX1 = peca.x + x1
    }

    companion object {
        private val estudadas = HashMap<Chefe, Figura>()

        fun de(chefe: Chefe): Figura =
            estudadas.getOrPut(chefe) { Figura(FigurasDosChefes.de(chefe), FigurasDosChefes.olhos(chefe)) }
    }
}

/** Desenha [s] ampliado [zoom] vezes em ([x], [y]), com a cor de cada pixel trocada por [cor]. */
private inline fun ampliado(p: Pincel, s: Sprite, x: Int, y: Int, zoom: Int, cor: (Int) -> Int) {
    for (sy in 0 until s.altura) {
        for (sx in 0 until s.largura) {
            val c = s.pixels[sy * s.largura + sx]
            if (c ushr 24 == 0) continue
            if (zoom == 1) p.ponto(x + sx, y + sy, cor(c)) else p.retangulo(x + sx * zoom, y + sy * zoom, zoom, zoom, cor(c))
        }
    }
}
