package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Os efeitos de impacto, em pixels, para a luta e para qualquer cena que precise deles: o clarão, a onda de
 * choque, as faíscas, os estilhaços que voam, a poeira, as brasas e os rastros de arma (em arco e em linha).
 *
 * Todos recebem a [fracao] do efeito (de 0, no começo, a 1, no fim) ou os tamanhos já calculados, e desenham
 * direto no [Pincel], sem guardar nada: quem chama decide quando cada um aparece. [ACHATAMENTO] é o do chão
 * da luta (os círculos no chão são elipses achatadas).
 */
object EfeitosDeGolpe {
    const val ACHATAMENTO = 0.7f
    private const val DUAS_PI = (2.0 * PI).toFloat()

    /**
     * O clarão de um impacto: um disco de [raio] na [cor], translúcido, com o miolo branco. Some com a
     * [fracao]: no começo, cheio; no fim, só um ponto.
     */
    fun clarao(p: Pincel, x: Int, y: Int, raio: Int, cor: Int, fracao: Float) {
        val f = fracao.coerceIn(0f, 1f)
        val r = (raio * (1f - f * 0.6f)).roundToInt()
        if (r <= 0) return
        val alfa = (200 * (1f - f)).toInt()
        p.circuloCheio(x, y, r, Cor.comAlfa(cor, alfa / 2))
        p.circuloCheio(x, y, max(1, r * 2 / 3), Cor.comAlfa(cor, alfa))
        p.circuloCheio(x, y, max(0, r / 3), Cor.comAlfa(Paleta.BRANCO, alfa + 40))
    }

    /**
     * A onda de choque: um anel no chão que abre até [raio] com a [fracao], de [espessura] pixels, na [cor] por
     * fora e branco por dentro, sumindo no fim. É uma elipse achatada, como o chão da luta.
     */
    fun ondaDeChoque(p: Pincel, cx: Int, cy: Int, raio: Float, cor: Int, fracao: Float, espessura: Int = 2) {
        val f = fracao.coerceIn(0f, 1f)
        // Abre rápido e freia no fim.
        val r = raio * (1f - (1f - f) * (1f - f))
        if (r < 1f) return
        val alfa = (230 * (1f - f * f)).toInt()
        anelGrosso(p, cx, cy, r, r * ACHATAMENTO, espessura, Cor.comAlfa(cor, alfa), Cor.comAlfa(Paleta.BRANCO, alfa))
    }

    /**
     * Um anel elíptico de raios [rx] e [ry], de [espessura] pixels: a borda de fora na [cor] e a de dentro na
     * [miolo]. Os pontos são postos pelo ângulo, então o anel não tem buracos.
     */
    fun anelGrosso(p: Pincel, cx: Int, cy: Int, rx: Float, ry: Float, espessura: Int, cor: Int, miolo: Int = cor) {
        if (rx < 0.5f || ry < 0.5f) return
        val passos = max(12, (DUAS_PI * rx * 1.5f).toInt())
        for (k in 0 until espessura) {
            val c = if (k == 0) cor else miolo
            val kx = rx - k
            val ky = ry - k * ACHATAMENTO
            if (kx < 0.5f || ky < 0.5f) break
            var ultimoX = Int.MIN_VALUE
            var ultimoY = Int.MIN_VALUE
            for (i in 0 until passos) {
                val a = i * DUAS_PI / passos
                val x = (cx + cos(a) * kx).roundToInt()
                val y = (cy + sin(a) * ky).roundToInt()
                if (x == ultimoX && y == ultimoY) continue
                ultimoX = x
                ultimoY = y
                p.ponto(x, y, c)
            }
        }
    }

    /**
     * A faísca do acerto: um "+" (ou um "x", com [cruz] false) de [tamanho] pixels para cada lado, na [cor], com
     * o meio branco. [tamanho] 2 dá a faísca de 5 px do plano; 3, a grande.
     */
    fun faisca(p: Pincel, x: Int, y: Int, cor: Int, mais: Boolean = true, tamanho: Int = 2) {
        for (k in 1..tamanho) {
            val c = if (k == tamanho) cor else Cor.misturar(cor, Paleta.BRANCO, 0.5f)
            if (mais) {
                p.ponto(x - k, y, c)
                p.ponto(x + k, y, c)
                p.ponto(x, y - k, c)
                p.ponto(x, y + k, c)
            } else {
                p.ponto(x - k, y - k, c)
                p.ponto(x + k, y - k, c)
                p.ponto(x - k, y + k, c)
                p.ponto(x + k, y + k, c)
            }
        }
        p.ponto(x, y, Paleta.BRANCO)
    }

    /**
     * Estilhaços que voam do ponto ([x], [y]): [quantos] pontos, cada um num rumo (sorteado com a [semente], em
     * volta do [angulo] com a [abertura], em radianos), indo até [distancia] pixels com a [fracao] e caindo um
     * pouco ([gravidade] pixels no fim). Os de [tamanho] 2 são quadradinhos de 2 × 2.
     */
    fun estilhacos(
        p: Pincel,
        x: Int,
        y: Int,
        quantos: Int,
        distancia: Float,
        cor: Int,
        fracao: Float,
        semente: Int,
        angulo: Float = 0f,
        abertura: Float = DUAS_PI,
        gravidade: Float = 0f,
        tamanho: Int = 1,
    ) {
        val f = fracao.coerceIn(0f, 1f)
        val anda = 1f - (1f - f) * (1f - f)
        val alfa = (255 * (1f - f * f)).toInt()
        for (i in 0 until quantos) {
            val sorte = ruido(semente, i, 77) % 1000 / 1000f
            val a = angulo + (sorte - 0.5f) * abertura
            val d = distancia * (0.6f + 0.4f * (ruido(semente, i, 78) % 100 / 100f)) * anda
            val px = (x + cos(a) * d).roundToInt()
            val py = (y + sin(a) * d * ACHATAMENTO + gravidade * f * f).roundToInt()
            val c = Cor.comAlfa(cor, alfa)
            if (tamanho >= 2) p.retangulo(px, py, 2, 2, c) else p.ponto(px, py, c)
        }
    }

    /**
     * O estouro de um acerto: [linhas] riscos que saem do ponto ([x], [y]) para todos os lados, como numa
     * explosão de quadrinho, e vão até [raio] pixels com a [fracao], encurtando e sumindo. O pé de cada risco é
     * branco e a ponta vai na [cor]. Lê bem até por cima de um monstro piscando de branco.
     */
    fun estouro(p: Pincel, x: Int, y: Int, raio: Float, cor: Int, fracao: Float, linhas: Int = 8, semente: Int = 0) {
        val f = fracao.coerceIn(0f, 1f)
        val alfa = (255 * (1f - f * f)).toInt()
        val giro = ruido(semente, 3, 9) % 100 / 100f * DUAS_PI / linhas
        for (i in 0 until linhas) {
            val a = giro + i * DUAS_PI / linhas
            val longa = i % 2 == 0
            val fim = raio * (if (longa) 1f else 0.7f) * (0.55f + 0.45f * f)
            val comeco = fim * (0.35f + 0.55f * f)
            val ax = (x + cos(a) * comeco).roundToInt()
            val ay = (y + sin(a) * comeco).roundToInt()
            val bx = (x + cos(a) * fim).roundToInt()
            val by = (y + sin(a) * fim).roundToInt()
            p.linha(ax, ay, bx, by, Cor.comAlfa(cor, alfa))
            p.ponto(ax, ay, Cor.comAlfa(Paleta.BRANCO, alfa))
        }
    }

    /** A poeira: um anel de bolinhas na [cor] do chão, que abre até [raio] e assenta. */
    fun poeira(p: Pincel, cx: Int, cy: Int, raio: Float, cor: Int, fracao: Float, semente: Int = 0) {
        val f = fracao.coerceIn(0f, 1f)
        val r = raio * (0.5f + 0.5f * f)
        val alfa = (190 * (1f - f)).toInt()
        val n = max(6, (r * 1.2f).toInt())
        for (i in 0 until n) {
            val a = i * DUAS_PI / n + ruido(semente, i, 5) % 10 * 0.03f
            val px = (cx + cos(a) * r).roundToInt()
            val py = (cy + sin(a) * r * ACHATAMENTO).roundToInt() - (f * 2f).roundToInt()
            val bola = if (i % 3 == 0) 1 else 0
            p.circuloCheio(px, py, bola, Cor.comAlfa(cor, alfa))
        }
    }

    /** Brasas que sobem e piscam, saindo de ([x], [y]). */
    fun brasas(p: Pincel, x: Int, y: Int, quantas: Int, altura: Float, fracao: Float, semente: Int = 0) {
        val f = fracao.coerceIn(0f, 1f)
        for (i in 0 until quantas) {
            val dx = ruido(semente, i, 21) % 7 - 3
            val sobe = (altura * f * (0.7f + 0.3f * (ruido(semente, i, 22) % 10 / 10f))).roundToInt()
            val c = if ((i + (f * 8f).toInt()) % 2 == 0) BRASA_CLARA else BRASA
            p.ponto(x + dx + (sin(f * 6f + i) * 1.2f).roundToInt(), y - sobe, Cor.comAlfa(c, (255 * (1f - f)).toInt()))
        }
    }

    /**
     * O rastro de uma arma em arco, o "smear" de um quadro: uma meia-lua do ângulo [de] ao [ate] (radianos, no
     * sentido do relógio na tela), em volta de ([cx], [cy]), com a borda de fora no [raio]. Ela engrossa do
     * começo (fino e apagado) até perto da ponta, com [espessura] pixels, e afina na ponta, que é branca. A
     * borda de fora vai na [cor1], o miolo na [cor2]. Com [miolo] (um alfa), um leque fraco preenche por dentro,
     * até perto do centro: o movimento da arma inteira. [achatado] deita o arco no chão. Cada pixel é pintado
     * uma vez só, então a meia-lua não tem manchas.
     */
    fun rastroEmArco(
        p: Pincel,
        cx: Int,
        cy: Int,
        raio: Float,
        de: Float,
        ate: Float,
        espessura: Int,
        cor1: Int,
        cor2: Int,
        alfa: Int = 255,
        achatado: Boolean = true,
        miolo: Int = 0,
    ) {
        if (espessura <= 0 || raio < 1f) return
        val ky = if (achatado) ACHATAMENTO else 1f
        val varre = ate - de
        val total = abs(varre)
        if (total < 0.01f) return
        val sentido = if (varre > 0f) 1f else -1f
        val minimo = if (miolo > 0) raio * 0.45f else raio - espessura
        val r0 = raio + 1f
        for (y in floor(cy - r0 * ky).toInt()..ceil(cy + r0 * ky).toInt()) {
            for (x in floor(cx - r0).toInt()..ceil(cx + r0).toInt()) {
                val dx = (x - cx).toFloat()
                val dy = (y - cy) / ky
                val d = sqrt(dx * dx + dy * dy)
                if (d > raio + 0.5f || d < minimo - 0.5f) continue
                var rel = (atan2(dy, dx) - de) * sentido
                rel = ((rel % DUAS_PI) + DUAS_PI) % DUAS_PI
                if (rel > total) continue
                val f = rel / total
                val grossura = espessura * perfil(f)
                val fundo = raio - d
                val a = (alfa * (0.2f + 0.8f * f)).toInt()
                if (fundo <= grossura + 0.5f) {
                    val c = when {
                        f > 0.86f -> Paleta.BRANCO
                        fundo < 1.2f -> cor1
                        else -> cor2
                    }
                    p.ponto(x, y, Cor.comAlfa(c, a))
                } else if (miolo > 0) {
                    p.ponto(x, y, Cor.comAlfa(cor2, (miolo * f * f).toInt()))
                }
            }
        }
    }

    /** A grossura do rastro ao longo dele: fino no começo, cheio perto da ponta, que é arredondada. */
    private fun perfil(f: Float): Float = if (f < 0.8f) 0.25f + 0.75f * (f / 0.8f) else 1f - (f - 0.8f) / 0.2f * 0.45f

    /**
     * O rastro de uma estocada, em forma de lança: uma faixa de ([x0], [y0]) até ([x1], [y1]) que engrossa até
     * [espessura] pixels e termina em ponta, na [cor1] nas bordas, na [cor2] no meio e branca na ponta, com
     * [riscos] riscos de velocidade de 1 px dos lados. Cada pixel é pintado uma vez só.
     */
    fun rastroEmLinha(
        p: Pincel,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        espessura: Int,
        cor1: Int,
        cor2: Int,
        alfa: Int = 255,
        riscos: Int = 0,
    ) {
        val vx = x1 - x0
        val vy = y1 - y0
        val comp = sqrt(vx * vx + vy * vy)
        if (comp < 1f || espessura <= 0) return
        val ux = vx / comp
        val uy = vy / comp
        val meia = espessura / 2f
        val folga = meia + 1f
        for (y in floor(min(y0, y1) - folga).toInt()..ceil(max(y0, y1) + folga).toInt()) {
            for (x in floor(min(x0, x1) - folga).toInt()..ceil(max(x0, x1) + folga).toInt()) {
                val px = x - x0
                val py = y - y0
                val t = px * ux + py * uy
                if (t < 0f || t > comp) continue
                val f = t / comp
                val lado = abs(px * -uy + py * ux)
                // A largura: cresce até 85% do caminho e fecha em ponta.
                val largura = max(0.5f, meia * if (f < 0.85f) 0.3f + 0.7f * f / 0.85f else (1f - f) / 0.15f)
                if (lado > largura) continue
                val c = when {
                    f > 0.8f -> Paleta.BRANCO
                    lado > largura - 1f && espessura > 1 -> cor1
                    else -> cor2
                }
                p.ponto(x, y, Cor.comAlfa(c, (alfa * (0.3f + 0.7f * f)).toInt()))
            }
        }
        // Os riscos de velocidade: linhas finas atrás da ponta, dos lados.
        for (r in 0 until riscos) {
            val lado = (r - (riscos - 1) / 2f) * (espessura + 2f)
            val tamanho = comp * (0.25f + 0.15f * r)
            val ix = x0 + vx * 0.2f - uy * lado
            val iy = y0 + vy * 0.2f + ux * lado
            p.linha(
                ix.roundToInt(), iy.roundToInt(), (ix + ux * tamanho).roundToInt(), (iy + uy * tamanho).roundToInt(),
                Cor.comAlfa(cor2, alfa / 2),
            )
        }
    }

    /** Um raio em zigue-zague de 1 px de ([x0], [y0]) até ([x1], [y1]), com o miolo branco e a borda na [cor]. */
    fun raio(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, cor: Int, semente: Int) {
        val vx = x1 - x0
        val vy = y1 - y0
        val comp = sqrt(vx * vx + vy * vy)
        if (comp < 1f) return
        val partes = max(2, (comp / 6f).toInt())
        var ax = x0
        var ay = y0
        for (i in 1..partes) {
            val f = i.toFloat() / partes
            val desvio = if (i == partes) 0f else (ruido(semente, i, 31) % 7 - 3).toFloat()
            val bx = x0 + vx * f - vy / comp * desvio
            val by = y0 + vy * f + vx / comp * desvio
            p.linha(ax.roundToInt(), ay.roundToInt() + 1, bx.roundToInt(), by.roundToInt() + 1, Cor.comAlfa(cor, 160))
            p.linha(ax.roundToInt(), ay.roundToInt(), bx.roundToInt(), by.roundToInt(), Paleta.BRANCO)
            ax = bx
            ay = by
        }
    }

    /** A escuridão de um instante (o mundo escurece na carga da ult): um xadrez de preto na área, de [forca] 0 a 1. */
    fun escurecer(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, forca: Float) {
        val f = forca.coerceIn(0f, 1f)
        if (f <= 0f) return
        p.filtrar(x, y, largura, altura) { cor, xx, yy ->
            val xadrez = (xx + yy) and 1 == 0
            Cor.misturar(cor, Paleta.PRETO, if (xadrez) f * 0.85f else f * 0.45f)
        }
    }

    private val BRASA = Cor.rgb(0xF08A28)
    private val BRASA_CLARA = Cor.rgb(0xFFD860)
}
