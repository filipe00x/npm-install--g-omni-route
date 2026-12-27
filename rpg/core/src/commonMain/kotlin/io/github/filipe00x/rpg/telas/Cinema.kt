package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fonte
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Os truques de cinema do jogo: o tempo das animações, os clarões, as ondas, os raios de luz, os círculos de
 * runas, as colunas de luz, os desenhos girados e os letreiros grandes. Tudo só depende do tempo que recebe: o
 * mesmo instante dá sempre o mesmo quadro.
 */
object Cinema {
    const val VOLTA = 6.2831855f

    /** A luz da Aurora: do bronze ao quase branco. É da Deusa e de quem a serve, nunca dos demônios. */
    val OURO = intArrayOf(Cor.rgb(0x5C3C10), Cor.rgb(0xB88830), Cor.rgb(0xF0C050), Cor.rgb(0xFFE48C), Cor.rgb(0xFFFBE0))

    // ---- O tempo -------------------------------------------------------------------------------------------

    /** De 0 a 1 enquanto [t] vai de [a] a [b]. */
    fun fase(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

    /** Começa rápido e chega devagar. */
    fun suave(k: Float): Float = 1f - (1f - k) * (1f - k) * (1f - k)

    /** Começa devagar e chega rápido. */
    fun acelera(k: Float): Float = k * k * k

    /** Começa e chega devagar. */
    fun macio(k: Float): Float = k * k * (3f - 2f * k)

    /** Passa um pouco do ponto e volta. */
    fun mola(k: Float): Float {
        val r = k - 1f
        return 1f + 2.70158f * r * r * r + 1.70158f * r * r
    }

    /** Um número de 0 a 1 que só depende de [i] e [k]: espalha as partículas sem sorteio. */
    fun sorte(i: Int, k: Int): Float {
        var h = i * 374761393 + k * 668265263
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65536f
    }

    /** O tranco de uma pancada em [inicio]: treme forte e vai parando em [duracao] segundos. */
    fun tranco(t: Float, inicio: Float, duracao: Float, forca: Float): Pair<Int, Int> {
        val k = (t - inicio) / duracao
        if (k < 0f || k >= 1f) return 0 to 0
        val f = forca * (1f - k) * (1f - k)
        return (sin(k * 47f) * f).roundToInt() to (cos(k * 37f) * f * 0.7f).roundToInt()
    }

    // ---- As cores ------------------------------------------------------------------------------------------

    private val BAYER = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

    /** O limiar do pontilhado de Bayer em ([x], [y]), de 0 a 1. */
    fun limiar(x: Int, y: Int): Float = (BAYER[(y and 3) * 4 + (x and 3)] + 0.5f) / 16f

    /** O tom de [cores] para um [valor] de 0 a 1, com pontilhado entre um tom e outro. */
    fun tom(cores: IntArray, valor: Float, x: Int, y: Int): Int {
        val v = valor.coerceIn(0f, 1f) * (cores.size - 1)
        val i = v.toInt()
        return cores[if (v - i > limiar(x, y)) minOf(i + 1, cores.lastIndex) else i]
    }

    /** Uma camada da [cor] por cima de tudo, com a [forca] de 0 a 1: os clarões e os escuros. */
    fun camada(p: Pincel, largura: Int, altura: Int, cor: Int, forca: Float) {
        if (forca <= 0.004f) return
        p.retangulo(0, 0, largura, altura, Cor.comAlfa(cor, (255 * forca.coerceAtMost(1f)).toInt()))
    }

    // ---- As ondas e os círculos ----------------------------------------------------------------------------

    /** Um anel em volta de ([cx], [cy]), de raios [rx] e [ry] (iguais: um círculo; [ry] menor: deitado no chão). */
    fun anel(p: Pincel, cx: Int, cy: Int, rx: Float, ry: Float, grossura: Float, cor: Int) {
        if (rx < 1f || ry < 0.5f) return
        val dentroX = (rx - grossura).coerceAtLeast(0f)
        val dentroY = (ry - grossura * ry / rx).coerceAtLeast(0f)
        val limite = ceil(ry).toInt()
        for (y in -limite..limite) {
            val f = y / ry
            if (f * f >= 1f) continue
            val fora = (rx * sqrt(1f - f * f)).roundToInt()
            val g = if (dentroY <= 0f) 2f else y / dentroY
            if (g * g >= 1f) {
                p.linhaH(cx - fora, cy + y, 2 * fora + 1, cor)
            } else {
                val dentro = (dentroX * sqrt(1f - g * g)).roundToInt()
                val larg = maxOf(1, fora - dentro)
                p.linhaH(cx - fora, cy + y, larg, cor)
                p.linhaH(cx + fora - larg + 1, cy + y, larg, cor)
            }
        }
    }

    /** Uma onda que nasce em [inicio], cresce até [raio] em [duracao] segundos e se apaga. */
    fun onda(p: Pincel, t: Float, inicio: Float, duracao: Float, cx: Int, cy: Int, raio: Float, achatado: Float, grossura: Float, cor: Int) {
        val k = (t - inicio) / duracao
        if (k < 0f || k >= 1f) return
        val r = raio * suave(k)
        anel(p, cx, cy, r, r * achatado, grossura * (1f - k * 0.7f), Cor.comAlfa(cor, (235 * (1f - k)).toInt()))
    }

    /**
     * A tela preta com um furo redondo de [raio] em volta de ([cx], [cy]): a passagem por uma boca de caverna, o eclipse
     * que se abre. A beira do furo é a coroa, nas [cores] do claro para o escuro, com [zoom] vezes a grossura.
     */
    fun iris(p: Pincel, cx: Int, cy: Int, raio: Float, largura: Int, altura: Int, cores: IntArray, zoom: Int = 1) {
        val r = raio.coerceAtLeast(0f)
        val aro = 5f * zoom
        for (y in 0 until altura) {
            val dy = (y - cy).toFloat()
            if (abs(dy) >= r + aro) {
                p.linhaH(0, y, largura, Paleta.PRETO)
                continue
            }
            val dentro = if (abs(dy) < r) sqrt(r * r - dy * dy) else 0f
            val fora = sqrt((r + aro) * (r + aro) - dy * dy)
            val e = (cx - fora).toInt()
            val d = (cx + fora).toInt() + 1
            if (e > 0) p.linhaH(0, y, e, Paleta.PRETO)
            if (d < largura) p.linhaH(d, y, largura - d, Paleta.PRETO)
            if (r <= 0f) {
                p.linhaH(maxOf(0, e), y, d - maxOf(0, e), Paleta.PRETO)
                continue
            }
            fun beira(x: Int) {
                val dx = (x - cx).toFloat()
                val k = 1f - (sqrt(dx * dx + dy * dy) - r) / aro
                if (k > 1f) return
                p.ponto(x, y, if (k * k * 1.1f < limiar(x, y)) Paleta.PRETO else if (k > 0.8f) cores[4] else if (k > 0.5f) cores[3] else cores[2])
            }
            for (x in maxOf(0, e)..minOf(largura - 1, (cx - dentro).toInt() + 1)) beira(x)
            for (x in maxOf((cx - dentro).toInt() + 2, (cx + dentro).toInt() - 1)..minOf(largura - 1, d)) beira(x)
        }
    }

    /**
     * As linhas de ação: riscos em ponta que correm das beiras para ([cx], [cy]). O [quadro] troca o desenho delas; [k]
     * diz o quanto elas já fecharam em volta do meio.
     */
    fun linhasDeAcao(p: Pincel, cx: Int, cy: Int, largura: Int, altura: Int, quadro: Int, k: Float, cor: Int) {
        if (k <= 0f) return
        val longe = sqrt((largura * largura + altura * altura).toFloat()) * 0.62f
        val n = 40
        for (i in 0 until n) {
            val a = (i + 0.9f * sorte(i, quadro)) * VOLTA / n
            val perto = longe * (0.95f - 0.62f * k + 0.24f * sorte(i, quadro + 31))
            val largo = 0.02f + 0.045f * sorte(i, quadro + 57)
            val ex = cos(a)
            val ey = sin(a)
            var r = perto
            while (r < longe) {
                val meia = (r - perto) * largo
                val x = cx + ex * r
                val y = cy + ey * r
                if (abs(ey) > 0.7f) p.linhaH((x - meia).roundToInt(), y.roundToInt(), (2 * meia).toInt() + 1, cor)
                else p.linhaV(x.roundToInt(), (y - meia).roundToInt(), (2 * meia).toInt() + 1, cor)
                r += 1f
            }
        }
    }

    /**
     * O círculo de magia: dois anéis, os traços entre eles, uma estrela de [pontas] e as runas acesas nas pontas,
     * girando. [achatado] deita o círculo no chão; [k] diz quanto dele já se desenhou.
     */
    fun circulo(p: Pincel, cx: Int, cy: Int, raio: Float, achatado: Float, t: Float, k: Float, forte: Int, fraca: Int, pontas: Int = 6) {
        if (k <= 0f) return
        fun x(a: Float, r: Float) = (cx + cos(a) * r).roundToInt()
        fun y(a: Float, r: Float) = (cy + sin(a) * r * achatado).roundToInt()
        val r = raio * (0.6f + 0.4f * suave(k))
        anel(p, cx, cy, r, r * achatado, 1.3f, forte)
        anel(p, cx, cy, r * 0.84f, r * 0.84f * achatado, 1f, fraca)
        anel(p, cx, cy, r * 0.4f, r * 0.4f * achatado, 1f, fraca)
        val giro = t * 0.5f
        val tracos = 24
        for (i in 0 until (tracos * k).toInt()) {
            val a = giro + i * VOLTA / tracos
            if (i % 2 == 0) p.linha(x(a, r * 0.86f), y(a, r * 0.86f), x(a, r * 0.97f), y(a, r * 0.97f), fraca)
        }
        for (i in 0 until pontas) {
            val a = -giro * 0.7f + i * VOLTA / pontas
            val b = a + VOLTA * (pontas / 2 - if (pontas % 2 == 0) 1 else 0) / pontas
            p.linha(x(a, r * 0.84f), y(a, r * 0.84f), x(b, r * 0.84f), y(b, r * 0.84f), fraca)
            val px = x(a, r * 0.84f)
            val py = y(a, r * 0.84f)
            p.ponto(px, py, Paleta.BRANCO)
            for ((dx, dy) in VIZINHOS) p.ponto(px + dx, py + dy, forte)
        }
    }

    private val VIZINHOS = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

    /** Uma coluna de luz de [topo] a [base], com o meio branco e as beiras na cor. */
    fun coluna(p: Pincel, cx: Int, topo: Int, base: Int, meia: Float, t: Float, cores: IntArray, forca: Float) {
        if (meia < 0.5f || forca <= 0f) return
        for (y in topo until base) {
            // A beira ondula, e o pé se abre no chão.
            val pe = ((y - base + 14) / 14f).coerceIn(0f, 1f)
            val m = meia * (1f + 0.5f * pe * pe) + sin(y * 0.21f - t * 21f) * meia * 0.07f
            val x0 = (cx - m).roundToInt()
            val x1 = (cx + m).roundToInt()
            for (x in x0..x1) {
                val n = abs(x + 0.5f - cx) / m
                val listra = 0.12f * sin(x * 0.9f + t * 7f)
                val v = 1.25f - n * 1.15f + listra
                val a = (255 * forca * (if (v > limiar(x, y) * 0.5f) (0.35f + v * 0.75f).coerceAtMost(1f) else 0.18f)).toInt()
                p.ponto(x, y, Cor.comAlfa(if (v > 0.8f) Paleta.BRANCO else tom(cores, 0.55f + v * 0.5f, x, y), a.coerceIn(0, 255)))
            }
        }
    }

    /** Uma luz redonda e macia, da [cor], que se apaga até o [raio]. */
    fun brilho(p: Pincel, cx: Float, cy: Float, raio: Float, cor: Int, forca: Float) {
        if (forca <= 0.01f || raio < 1f) return
        for (y in floor(cy - raio).toInt()..ceil(cy + raio).toInt()) {
            for (x in floor(cx - raio).toInt()..ceil(cx + raio).toInt()) {
                val dx = x + 0.5f - cx
                val dy = y + 0.5f - cy
                val k = 1f - sqrt(dx * dx + dy * dy) / raio
                if (k > 0f) p.ponto(x, y, Cor.comAlfa(cor, (255f * forca * k * k).toInt()))
            }
        }
    }

    /** Uma estrelinha de quatro pontas, com o braço de [braco] pixels. */
    fun estrela(p: Pincel, x: Int, y: Int, braco: Int, cor: Int, centro: Int = Paleta.BRANCO) {
        for (d in 1..braco) {
            val c = if (d == braco && braco > 1) Cor.comAlfa(cor, 150) else cor
            p.ponto(x - d, y, c)
            p.ponto(x + d, y, c)
            p.ponto(x, y - d, c)
            p.ponto(x, y + d, c)
        }
        p.ponto(x, y, centro)
    }

    /**
     * As faíscas de uma pancada: [quantas] saem de ([cx], [cy]) no tempo zero de [t], voam para todo lado e caem.
     * [semente] muda o desenho de uma pancada para a outra.
     */
    fun faiscas(p: Pincel, t: Float, cx: Int, cy: Int, quantas: Int, alcance: Float, cores: IntArray, semente: Int = 0, peso: Float = 90f) {
        if (t < 0f) return
        for (i in 0 until quantas) {
            val vida = 0.45f + 0.75f * sorte(i, semente + 1)
            val k = t / vida
            if (k >= 1f) continue
            val a = VOLTA * (i + sorte(i, semente + 2)) / quantas
            val v = alcance * (0.45f + 0.9f * sorte(i, semente + 3)) * suave(k)
            val x = cx + cos(a) * v
            val y = cy + sin(a) * v * 0.85f + peso * t * t * 0.5f - 6f * (1f - k)
            val cor = if (k < 0.25f) Paleta.BRANCO else cores[if (k < 0.55f) 4 else if (k < 0.8f) 3 else 2]
            val px = x.roundToInt()
            val py = y.roundToInt()
            p.ponto(px, py, cor)
            if (k < 0.7f && i % 3 != 0) p.ponto(px + 1, py, cor)
            if (k < 0.5f) p.ponto((x - cos(a) * 2f).roundToInt(), (y - sin(a) * 2f).roundToInt(), Cor.comAlfa(cores[3], 190))
        }
    }

    /** Um raio em ziguezague de ([x0], [y0]) a ([x1], [y1]). A [semente] muda o desenho dele. */
    fun relampago(p: Pincel, x0: Int, y0: Int, x1: Int, y1: Int, semente: Int, cor: Int, miolo: Int = Paleta.BRANCO) {
        val passos = maxOf(3, (abs(x1 - x0) + abs(y1 - y0)) / 9)
        var ax = x0
        var ay = y0
        for (i in 1..passos) {
            val k = i / passos.toFloat()
            val folga = if (i == passos) 0f else 9f
            val bx = (x0 + (x1 - x0) * k + (sorte(semente * 31 + i, 5) - 0.5f) * folga).roundToInt()
            val by = (y0 + (y1 - y0) * k + (sorte(semente * 31 + i, 6) - 0.5f) * folga).roundToInt()
            p.linha(ax + 1, ay, bx + 1, by, Cor.comAlfa(cor, 170))
            p.linha(ax - 1, ay, bx - 1, by, Cor.comAlfa(cor, 110))
            p.linha(ax, ay, bx, by, miolo)
            ax = bx
            ay = by
        }
    }

    // ---- Os desenhos em movimento --------------------------------------------------------------------------

    /**
     * Um desenho girado [angulo] radianos e ampliado [escala] vezes em volta de ([cx], [cy]), sem suavizar.
     * [cor] troca a cor de cada pixel (para acender, escurecer ou apagar).
     */
    fun girado(p: Pincel, s: Sprite, cx: Float, cy: Float, angulo: Float, escala: Float, cor: (Int) -> Int = { it }) {
        val c = cos(angulo)
        val e = sin(angulo)
        val mw = s.largura / 2f
        val mh = s.altura / 2f
        val alcanceX = ceil((abs(c) * mw + abs(e) * mh) * escala).toInt()
        val alcanceY = ceil((abs(e) * mw + abs(c) * mh) * escala).toInt()
        val x0 = floor(cx).toInt()
        val y0 = floor(cy).toInt()
        for (y in y0 - alcanceY..y0 + alcanceY) {
            for (x in x0 - alcanceX..x0 + alcanceX) {
                val dx = (x + 0.5f - cx) / escala
                val dy = (y + 0.5f - cy) / escala
                val sx = floor(dx * c + dy * e + mw).toInt()
                val sy = floor(-dx * e + dy * c + mh).toInt()
                if (sx !in 0 until s.largura || sy !in 0 until s.altura) continue
                val pixel = s[sx, sy]
                if (pixel ushr 24 != 0) p.ponto(x, y, cor(pixel))
            }
        }
    }

    /** Um desenho ampliado [zoom] vezes; [cor] recebe o pixel e o lugar dele no desenho, e 0 não pinta nada. */
    inline fun ampliado(p: Pincel, s: Sprite, x: Int, y: Int, zoom: Int, cor: (pixel: Int, sx: Int, sy: Int) -> Int) {
        for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
            val pixel = s[sx, sy]
            if (pixel ushr 24 == 0) continue
            val c = cor(pixel, sx, sy)
            if (c ushr 24 != 0) p.retangulo(x + sx * zoom, y + sy * zoom, zoom, zoom, c)
        }
    }

    // ---- Os letreiros --------------------------------------------------------------------------------------

    fun larguraEspacada(texto: String, f: Fonte, extra: Int): Int = if (texto.isEmpty()) 0 else f.largura(texto) + extra * (texto.length - 1)

    fun espacado(p: Pincel, texto: String, x: Int, y: Int, cor: Int, f: Fonte = Fontes.mini, extra: Int = 1) {
        var cx = x
        for (c in texto) {
            p.texto(c.toString(), cx, y, cor, f)
            cx += f.glifo(c).largura + f.espacamento + extra
        }
    }

    fun espacadoNoCentro(p: Pincel, texto: String, cx: Int, y: Int, cor: Int, f: Fonte = Fontes.mini, extra: Int = 1) =
        espacado(p, texto, cx - larguraEspacada(texto, f, extra) / 2, y, cor, f, extra)

    private val letreiros = HashMap<Pair<String, Int>, Imagem>()

    /** As letras de um letreiro em maiúsculas, uma vez só para cada texto. */
    private fun letras(texto: String, extra: Int): Imagem = letreiros.getOrPut(texto to extra) {
        val f = Fontes.normal
        Imagem(larguraEspacada(texto, f, extra), f.altura).also { espacado(Pincel(it), texto, 0, 0, Paleta.BRANCO, f, extra) }
    }

    /** O corte de um letreiro: quantas vezes as letras crescem e o espaço a mais entre elas. */
    class Corte(val fator: Int, val extra: Int)

    /** O maior corte (até [maximo] vezes) em que o letreiro de [texto] cabe em [largura] pixels. */
    fun corteQueCabe(texto: String, largura: Int, maximo: Int): Corte {
        val t = texto.uppercase()
        for (fator in maximo downTo 1) for (extra in 1 downTo 0) {
            if (larguraEspacada(t, Fontes.normal, extra) * fator + 4 <= largura) return Corte(fator, extra)
        }
        return Corte(1, 0)
    }

    /** A largura de um letreiro no [corte], com o contorno. */
    fun larguraDoLetreiro(texto: String, corte: Corte): Int =
        larguraEspacada(texto.uppercase(), Fontes.normal, corte.extra) * corte.fator + 4

    /** A altura das maiúsculas de um letreiro ampliado [fator] vezes. */
    fun alturaDoLetreiro(fator: Int): Int = Fontes.normal.alturaMaiuscula * fator

    /**
     * Um letreiro em maiúsculas, com o alto das letras em [topo]: degradê do claro para a cor, contorno e sombra.
     * [cores] vai da mais escura à mais clara. [brilho] de 0 a 1 passa um risco de luz pelas letras; [alfa] apaga.
     */
    fun letreiro(p: Pincel, texto: String, cx: Int, topo: Int, corte: Corte, cores: IntArray, brilho: Float = 0f, alfa: Float = 1f) {
        if (alfa <= 0.02f) return
        val f = Fontes.normal
        val fator = corte.fator
        val img = letras(texto.uppercase(), corte.extra)
        val x0 = cx - img.largura * fator / 2
        val y0 = topo - f.topoMaiuscula * fator
        val a = (255 * alfa).toInt().coerceIn(0, 255)
        val sombra = Cor.comAlfa(Cor.misturar(cores[0], Paleta.PRETO, 0.7f), a)
        val contorno = Cor.comAlfa(Cor.misturar(cores[1], Paleta.PRETO, 0.35f), a)
        val afasta = maxOf(1, fator - 1)
        for (iy in 0 until img.altura) for (ix in 0 until img.largura) {
            if (img[ix, iy] ushr 24 != 0) p.retangulo(x0 + ix * fator - 1, y0 + iy * fator + afasta, fator + 2, fator + 1, sombra)
        }
        for (iy in 0 until img.altura) for (ix in 0 until img.largura) {
            if (img[ix, iy] ushr 24 != 0) p.retangulo(x0 + ix * fator - 1, y0 + iy * fator - 1, fator + 2, fator + 2, contorno)
        }
        val altura = f.alturaMaiuscula * fator - 1f
        val faixa = -14f + (img.largura * fator + 40f) * brilho
        val meio = cores[cores.size - 2]
        val claro = cores.last()
        for (iy in 0 until img.altura) for (ix in 0 until img.largura) {
            if (img[ix, iy] ushr 24 == 0) continue
            for (sy in 0 until fator) for (sx in 0 until fator) {
                val px = ix * fator + sx
                val py = iy * fator + sy
                val v = ((py - f.topoMaiuscula * fator) / altura).coerceIn(0f, 1f)
                var cor = if (v < 0.45f) Cor.misturar(Paleta.BRANCO, claro, v / 0.45f) else Cor.misturar(claro, meio, (v - 0.45f) / 0.55f)
                if (brilho > 0.001f && brilho < 0.999f && abs(px - py * 0.6f - faixa) < 1.5f + fator) cor = Cor.misturar(cor, Paleta.BRANCO, 0.8f)
                p.ponto(x0 + px, y0 + py, Cor.comAlfa(cor, a))
            }
        }
    }

    /**
     * O mesmo letreiro com as letras caindo uma por uma desde o tempo zero de [t]: cada uma bate, passa do ponto e
     * assenta. [passo] é o tempo entre uma letra e a próxima; [alto], de onde elas caem.
     */
    fun letreiroQueCai(
        p: Pincel, texto: String, cx: Int, topo: Int, corte: Corte, cores: IntArray, t: Float,
        brilho: Float = 0f, passo: Float = 0.045f, alto: Float = 26f,
    ) {
        if (t < 0f) return
        val maiusculas = texto.uppercase()
        if (t >= passo * maiusculas.length + 0.3f) {
            letreiro(p, maiusculas, cx, topo, corte, cores, brilho)
            return
        }
        val f = Fontes.normal
        var x = cx - larguraEspacada(maiusculas, f, corte.extra) * corte.fator / 2
        for ((i, c) in maiusculas.withIndex()) {
            val largura = f.glifo(c).largura
            val k = fase(t, i * passo, i * passo + 0.3f)
            if (k > 0f && c != ' ') {
                val y = topo - ((1f - mola(k)) * alto).roundToInt()
                letreiro(p, c.toString(), x + largura * corte.fator / 2, y, corte, cores, alfa = (k * 4f).coerceAtMost(1f))
            }
            x += (largura + f.espacamento + corte.extra) * corte.fator
        }
    }

    // ---- O fundo de raios ----------------------------------------------------------------------------------

    /**
     * O céu das cenas: um clarão em volta de ([cx], [cy]) e raios de luz que giram, pontilhados nas cores da cena.
     * As contas de distância e ângulo ficam guardadas: cada quadro só consulta as tabelas. Com uma [folga], o céu
     * pode descer até essa altura com a câmera.
     */
    class Ceu(val largura: Int, val altura: Int, val cx: Int, val cy: Int, private val folga: Int = 0) {
        private val linhas = altura + folga
        private val angulo = ByteArray(largura * linhas)
        private val distancia = ShortArray(largura * linhas)
        private var maior = 0

        init {
            for (y in 0 until linhas) for (x in 0 until largura) {
                val dx = x + 0.5f - cx
                val dy = y + 0.5f - cy - folga
                val i = y * largura + x
                angulo[i] = ((atan2(dy, dx) / VOLTA + 1f) * 256f).toInt().toByte()
                val d = sqrt(dx * dx + dy * dy).toInt()
                distancia[i] = d.toShort()
                if (d > maior) maior = d
            }
        }

        private val raios = FloatArray(256)
        private val clarao = FloatArray(maior + 1)
        private val alcance = FloatArray(maior + 1)

        /**
         * Pinta o céu em [cores] (5 tons, do escuro ao claro). Uma troca de cor é uma onda que sai do meio: até a
         * distância [troca] já é [cores]; de lá para fora, ainda [antes]. [desce] move o céu para baixo (até a folga).
         */
        fun pintar(
            p: Pincel, t: Float, cores: IntArray, antes: IntArray = cores, troca: Float = Float.MAX_VALUE,
            brilho: Float = 1f, forcaDosRaios: Float = 1f, raio: Float = maior * 0.62f, desce: Int = 0,
        ) {
            for (i in 0 until 256) {
                val a = i * VOLTA / 256f
                val s = maxOf(0f, sin(a * 7f + t * 0.5f)) * 0.5f + maxOf(0f, sin(a * 11f - t * 0.37f)) * 0.35f + maxOf(0f, sin(a * 5f + t * 0.21f + 1f)) * 0.3f
                raios[i] = s * s * forcaDosRaios
            }
            for (d in 0..maior) {
                val k = (1f - d / raio).coerceAtLeast(0f)
                clarao[d] = (0.10f + 0.62f * k * k) * brilho
                alcance[d] = (0.16f + 0.5f * (1f - d / maior.toFloat())) * brilho
            }
            val passo = cores.size - 1
            val alvo = p.alvo
            for (y in 0 until minOf(altura, alvo.altura)) {
                val linha = (y + folga - desce.coerceIn(0, folga)) * largura
                for (x in 0 until minOf(largura, alvo.largura)) {
                    val i = linha + x
                    val d = distancia[i].toInt()
                    val v = ((clarao[d] + raios[angulo[i].toInt() and 0xFF] * alcance[d]) * passo).coerceAtMost(passo - 0.01f)
                    val n = v.toInt()
                    val c = if (d < troca) cores else antes
                    val cor = c[if (v - n > limiar(x, y)) n + 1 else n]
                    // A crista da onda da troca vem acesa.
                    alvo.pixels[y * alvo.largura + x] = if (d < troca && d > troca - 5f) Cor.misturar(cor, cores.last(), 0.55f) else cor
                }
            }
        }
    }
}
