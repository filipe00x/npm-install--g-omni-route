package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Uma pose do herói no golpe normal: a arma girada [angulo] graus em volta da mão (0 em pé, como na guarda; 90
 * apontando para a frente; 180 para baixo; −60 para trás, por cima do ombro), a mão [avanco] pixels para a
 * frente e [sobe] pixels para cima. A outra mão (o escudo, a segunda adaga) gira [outra] graus e vai
 * [outraAvanco] pixels para a frente. Sem [corda], o arco fica sem a corda (a tela desenha a corda puxada).
 */
data class Pose(
    val angulo: Int = 0,
    val avanco: Int = 0,
    val sobe: Int = 0,
    val outra: Int = 0,
    val outraAvanco: Int = 0,
    val corda: Boolean = true,
)

/**
 * As poses do golpe do herói na luta: o corpo de [Heroi.naLuta] sem a arma, e a arma da mão girada em qualquer
 * ângulo, com contorno, e a mão por cima do cabo. Assim cada família tem o seu preparo, o seu golpe e a sua
 * volta, sem um desenho para cada quadro.
 */
object PosesDoGolpe {
    /** A mão direita do herói (o pixel de cima, de dentro), a partir dos pés: a mesma de [Heroi.naLuta]. */
    const val MAO_X = 5
    const val MAO_Y = -5

    /** A mão esquerda, a partir dos pés. */
    const val OUTRA_X = -6

    /** A cor da corda do arco (as poses sem corda tiram os pixels dela). */
    private const val CORDA = 0xE6DABC

    /** O corpo do herói na luta, sem a arma na mão. */
    fun corpo(aparencia: Aparencia, eq: Equipamento): Figura =
        Heroi.naLuta(aparencia, Equipamento(eq.cabeca, eq.peito, eq.pes, eq.capa, arma = null))

    /** A arma na mão do herói com este equipamento (a mesma de [Heroi.naLuta]); null sem arma. */
    internal fun armaNaMao(eq: Equipamento): ArmaNaMao? {
        val a = eq.arma?.arma ?: return null
        val l = DesenhosDaLuta
        if (a == Arma.FORCADO) return l.FORCADO
        return when (a.tipo) {
            TipoDeArma.ESPADA -> l.ESPADA
            TipoDeArma.LANCA -> l.LANCA
            TipoDeArma.MACHADO -> l.MACHADO
            TipoDeArma.MARTELO -> l.MARTELO
            TipoDeArma.ARCO -> l.ARCO
            TipoDeArma.BESTA -> l.BESTA
            TipoDeArma.ADAGAS -> l.ADAGAS
            TipoDeArma.CAJADO -> l.CAJADO
            TipoDeArma.CETRO -> l.CETRO
            TipoDeArma.GRIMORIO -> l.GRIMORIO
        }
    }

    /**
     * O herói na [pose], virado para a direita, com o [corpo] de [corpo] e a [arma] na mão. Cada pixel da arma
     * vai girado em volta do cabo, em 4 pontos por pixel, para a arma inclinada não ficar furada.
     */
    internal fun figura(corpo: Figura, arma: ArmaNaMao?, pose: Pose): Figura {
        val margem = 24
        val largura = corpo.largura + 2 * margem
        val altura = corpo.altura + 2 * margem
        val img = Imagem(largura, altura)
        val p = Pincel(img)
        p.sprite(corpo.sprite, margem, margem)
        val pesX = margem + corpo.pesX
        val pesY = margem + corpo.pesY
        if (arma != null) {
            val camada = Imagem(largura, altura)
            val c = Pincel(camada)
            val maoX = pesX + MAO_X + pose.avanco
            val maoY = pesY + MAO_Y - pose.sobe
            girar(c, arma.peca, arma.maoX, arma.maoY, maoX, maoY, pose.angulo, pose.corda)
            arma.outra?.let { girar(c, it, arma.outraX, arma.outraY, pesX + OUTRA_X + pose.outraAvanco, pesY + MAO_Y, pose.outra, true) }
            contornarColorido(camada)
            p.imagem(camada, 0, 0)
            // A mão fecha em volta do cabo: os pixels da mão voltam por cima da arma.
            for (yy in 0..1) for (xx in -1..0) {
                val cor = corpo.sprite[corpo.pesX + MAO_X + xx, corpo.pesY + MAO_Y + yy]
                if (cor ushr 24 != 0) p.ponto(maoX + xx, maoY + yy, cor)
            }
            if (arma.outra != null) {
                for (yy in 0..1) for (xx in 0..1) {
                    val sx = corpo.pesX + OUTRA_X + xx
                    val sy = corpo.pesY + MAO_Y + yy
                    if (sx !in 0 until corpo.largura || sy !in 0 until corpo.altura) continue
                    val cor = corpo.sprite[sx, sy]
                    if (cor ushr 24 != 0) p.ponto(pesX + OUTRA_X + pose.outraAvanco + xx, pesY + MAO_Y + yy, cor)
                }
            }
        }
        // Recorta em volta do que foi desenhado e guarda onde ficam os pés.
        var x0 = largura
        var y0 = altura
        var x1 = -1
        var y1 = -1
        for (yy in 0 until altura) for (xx in 0 until largura) {
            if (img[xx, yy] ushr 24 == 0) continue
            x0 = minOf(x0, xx)
            y0 = minOf(y0, yy)
            x1 = maxOf(x1, xx)
            y1 = maxOf(y1, yy)
        }
        val recorte = Sprite.desenhar(x1 - x0 + 1, y1 - y0 + 1) { imagem(img, -x0, -y0) }
        return Figura(recorte, pesX - x0, pesY - y0)
    }

    /** Põe a [peca] girada [graus] (no sentido do relógio) em volta do pixel ([gx], [gy]) dela, que fica em ([mx], [my]). */
    private fun girar(c: Pincel, peca: Peca, gx: Int, gy: Int, mx: Int, my: Int, graus: Int, corda: Boolean) {
        val s = peca.sprite
        val a = graus * 0.017453292f
        val cs = cos(a)
        val sn = sin(a)
        val exato = graus % 90 == 0
        for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
            val cor = s[sx, sy]
            if (cor ushr 24 == 0) continue
            if (!corda && (cor and 0xFFFFFF) == CORDA) continue
            val dx = (peca.x + sx - gx).toFloat()
            val dy = (peca.y + sy - gy).toFloat()
            if (exato) {
                c.ponto(mx + (dx * cs - dy * sn).roundToInt(), my + (dx * sn + dy * cs).roundToInt(), cor)
                continue
            }
            for (k in 0 until 4) {
                val ox = dx + if (k % 2 == 0) -0.25f else 0.25f
                val oy = dy + if (k < 2) -0.25f else 0.25f
                c.ponto(mx + (ox * cs - oy * sn).roundToInt(), my + (ox * sn + oy * cs).roundToInt(), cor)
            }
        }
    }
}
