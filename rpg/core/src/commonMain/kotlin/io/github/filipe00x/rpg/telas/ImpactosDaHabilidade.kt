package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O golpe de cada habilidade no instante em que pega: o corte que passa, a roda de fogo, as garras, a pisada, o sopro, o
 * gongo, as asas. A forma ([Visual]) é do golpe; os pedaços que voam, a luz e as cores são do elemento. Os
 * da ult ([ImpactosDaUlt]) tomam a tela; estes têm o tamanho da área que pegam.
 *
 * O que dá a volta no herói se desenha em duas metades: a de trás no chão, antes de todos, e a da frente por cima.
 */
internal class ImpactosDaHabilidade(private val m: MesaDaUlt) {
    private val ar = ObjetosNoAr(m)
    private val massa = Bolotas(48)
    private val relogio get() = m.relogio

    fun noChao(p: Pincel, e: ImpactoDaUlt) {
        if (e.comprimento <= 0f) p.brilhando(Pedacos.luzDe(e.elemento)) { chao(p, e, m.tons(e.elemento)) }
    }

    fun porCima(p: Pincel, e: ImpactoDaUlt) {
        if (e.comprimento <= 0f) p.brilhando(Pedacos.luzDe(e.elemento)) { noAr(p, e, m.tons(e.elemento)) }
    }

    /** A luz do golpe no chão e em quem está perto; o aço e a terra não acendem nada. */
    fun luz(l: CamadaDeLuz, e: ImpactoDaUlt) {
        val forca = Pedacos.luzDe(e.elemento)
        if (e.comprimento > 0f || forca < 0.15f) return
        val k = 1f - Cinema.fase(e.idade, 0.08f, if (e.forte) 0.6f else 0.36f)
        if (k <= 0f) return
        val adiante = if (e.abertura < CHEIO) min(e.raio * 0.5f, 34f) else 0f
        val raio = min(e.raio * (if (e.forte) 1.9f else 1.6f) + 14f, 92f)
        l.luz(e.x + cos(e.angulo) * adiante, e.y + sin(e.angulo) * adiante * ACH - 6f, raio, m.tons(e.elemento)[3], min(1f, k * (0.5f + forca)), 0.1f + 0.2f * forca)
    }

    private fun semente(e: ImpactoDaUlt) = (e.x * 7f + e.y * 13f).toInt() + e.vez * 31
    private fun grao(e: ImpactoDaUlt) = m.graoDe(e.elemento)

    // ---- O que fica atrás de todos ------------------------------------------------------------------------------

    private fun chao(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        when (e.visual) {
            Visual.TALHO -> if (e.abertura < CHEIO) riscoNoChao(p, e, cs)
            Visual.RODA -> roda(p, e, cs, atras = true)
            Visual.CAUDA -> cauda(p, e, cs, atras = true)
            Visual.PISAO, Visual.BOLA_CAIDA -> terraRachada(p, e, cs)
            Visual.PALHEIRO -> ondaNoChao(p, e, cs, 0.3f)
            Visual.GRITO, Visual.GONGO, Visual.ASSOMBRO -> aneisDeSom(p, e, cs)
            Visual.ESTOURO_MIUDO -> manchaDoEstouro(p, e, cs)
            Visual.BROTA -> brota(p, e, cs, atras = true)
            Visual.ROSEIRA -> roseira(p, e, cs, atras = true)
            Visual.LOTUS -> {
                val k = Cinema.mola(Cinema.fase(e.idade, 0f, 0.26f)) * (1f - Cinema.fase(e.idade, e.duracao - 0.28f, e.duracao))
                m.impactos.elipse(p, e.x, e.y, e.raio * k, e.raio * k * ACH, Cor.comAlfa(Pedacos.ROSA[2], 90))
                Colossos.lotus(p, e.x, e.y + 3f, e.raio * 0.92f, k, Pedacos.ROSA, atras = true)
            }
            Visual.CLARAO -> claraoNoChao(p, e, cs)
            Visual.CONCHA -> ondaNoChao(p, e, cs, 0.34f)
            Visual.NASCENTE -> solNascendo(p, e, cs)
            Visual.VENTO_DE_PENAS -> {
                val k = Cinema.suave(Cinema.fase(e.idade, 0f, 0.1f)) * (1f - Cinema.fase(e.idade, 0.5f, 0.75f))
                val bate = -0.7f + 1.3f * Cinema.macio(Cinema.fase(e.idade, 0.04f, 0.2f)) - 0.5f * Cinema.macio(Cinema.fase(e.idade, 0.24f, 0.45f))
                Colossos.asas(p, e.x, e.y - 13f, k, bate, cs, 0.86f, alfa = 1f - Cinema.fase(e.idade, 0.5f, 0.75f))
            }
            Visual.CURA -> {
                val k = Cinema.fase(e.idade, 0f, 0.16f)
                val some = 1f - Cinema.fase(e.idade, e.duracao * 0.6f, e.duracao)
                m.impactos.elipse(p, e.x, e.y, e.raio * 0.95f * k, e.raio * 0.95f * k * ACH, Cor.comAlfa(cs[2], (80 * some).toInt()))
                if (some > 0.1f) Cinema.circulo(p, e.x.roundToInt(), e.y.roundToInt(), e.raio, ACH, relogio * 1.5f, k, Cor.comAlfa(cs[4], (255 * some).toInt()), Cor.comAlfa(cs[3], (190 * some).toInt()), 5)
                aneisQueSobem(p, e, cs, atras = true)
            }
            Visual.VIGOR -> aneisQueSobem(p, e, cs, atras = true)
            Visual.BOCA -> boca(p, e, cs, atras = true)
            Visual.MORDIDA_MIUDA -> if (e.elemento == Elemento.FISICO) mandibula(p, e, frente = false)
            else -> Unit
        }
    }

    private fun noAr(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        when (e.visual) {
            Visual.TALHO -> talho(p, e, cs)
            Visual.CRUZ -> cruz(p, e, cs)
            Visual.RODA -> {
                roda(p, e, cs, atras = false)
                Pedacos.voam(p, grao(e), e.x, e.y, if (e.forte) 14 else 9, e.raio * 0.5f, e.idade - 0.05f, 0.46f, cs, semente(e), de = e.raio * 0.85f)
            }
            Visual.CAUDA -> {
                cauda(p, e, cs, atras = false)
                Pedacos.voam(p, grao(e), e.x, e.y, 14, e.raio * 0.5f, e.idade - 0.08f, 0.5f, cs, semente(e), de = e.raio * 0.8f)
            }
            Visual.GARRA -> garras(p, e, cs)
            Visual.PISAO -> pisao(p, e, cs)
            Visual.PALHEIRO -> palheiro(p, e, cs)
            Visual.BOLA_CAIDA -> bolaCaida(p, e, cs)
            Visual.MALHA -> malha(p, e, cs)
            Visual.SOPRO -> sopro(p, e, cs)
            Visual.POLVORA -> polvora(p, e, cs)
            Visual.ASA_DE_FOGO -> asaDeFogo(p, e, cs)
            Visual.FACHO -> facho(p, e, cs)
            Visual.NASCENTE -> {
                lequeDeLuz(p, e, cs)
                Pedacos.voam(p, Grao.LUZ, e.x, e.y, 16, e.raio * 0.9f, e.idade - 0.04f, 0.7f, cs, semente(e), e.angulo, e.abertura, de = 14f)
            }
            Visual.VENTO_DE_PENAS -> {
                val a = naTela(e.angulo)
                Pedacos.vento(p, e.x, e.y - 8f, a, 10f, e.raio * 1.15f, e.raio * 1.2f, Cinema.fase(e.idade, 0.03f, 0.42f), 16, semente(e), cs)
                Pedacos.voam(p, Grao.PENA, e.x, e.y, 13, e.raio * 1.05f, e.idade - 0.03f, 0.95f, cs, semente(e), e.angulo, e.abertura, de = 9f, alto = 12f, tamanho = 1.15f)
            }
            Visual.GRITO -> grito(p, e, cs)
            Visual.GONGO -> gongo(p, e, cs)
            Visual.ASSOMBRO -> assombro(p, e, cs)
            Visual.BROQUEL -> broquel(p, e, cs)
            Visual.ESTOURO_MIUDO -> estouro(p, e, cs)
            Visual.BROTA -> {
                brota(p, e, cs, atras = false)
                Pedacos.voam(p, grao(e), e.x, e.y, if (e.forte) 12 else 7, e.raio * 0.8f, e.idade - 0.02f, 0.5f, cs, semente(e), de = e.raio * 0.3f)
            }
            Visual.ROSEIRA -> {
                roseira(p, e, cs, atras = false)
                Pedacos.voam(p, Grao.FOLHA, e.x, e.y, 12, e.raio * 0.8f, e.idade - 0.06f, 0.7f, cs, semente(e), de = e.raio * 0.4f)
            }
            Visual.LOTUS -> {
                val k = Cinema.mola(Cinema.fase(e.idade, 0f, 0.26f)) * (1f - Cinema.fase(e.idade, e.duracao - 0.28f, e.duracao))
                Colossos.lotus(p, e.x, e.y + 3f, e.raio * 0.92f, k, Pedacos.ROSA, atras = false)
                Pedacos.voam(p, Grao.PETALA, e.x, e.y, 15, e.raio * 0.9f, e.idade - 0.1f, 0.95f, cs, semente(e), alto = 12f)
                aneisQueSobem(p, e, m.tons(Elemento.LUZ), atras = false)
            }
            Visual.CLARAO -> clarao(p, e, cs)
            Visual.CONCHA -> concha(p, e, cs)
            Visual.BOCA -> {
                boca(p, e, cs, atras = false)
                if (e.idade > 0.09f) Pedacos.voam(p, Grao.SANGUE, e.x, e.y, 14, e.raio, e.idade - 0.09f, 0.5f, cs, semente(e), alto = 10f)
            }
            Visual.CURA -> cura(p, e, cs)
            Visual.VIGOR -> {
                aneisQueSobem(p, e, cs, atras = false)
                Pedacos.voam(p, grao(e), e.x, e.y, 9, 20f, e.idade - 0.02f, 0.5f, cs, semente(e), de = 8f, alto = 4f, tamanho = 0.9f)
            }
            Visual.SUMICO -> sumico(p, e, cs)
            Visual.MORDIDA_MIUDA -> mordida(p, e, cs)
            Visual.BICADA -> {
                if (e.idade < 0.06f) Gigantes.estrelao(p, e.x, e.y - 10f, 8f, 5, semente(e) * 0.3f, Paleta.BRANCO, cs[3])
                Pedacos.voam(p, Grao.SOMBRA, e.x, e.y, 5, 14f, e.idade, 0.4f, cs, semente(e), alto = 10f, tamanho = 0.8f)
            }
            else -> acertou(p, e, cs)
        }
    }

    // ---- O que voa e pega -----------------------------------------------------------------------------------------

    /** O acerto do que veio voando: uma estrela curta e os pedaços do elemento. */
    private fun acertou(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val y = e.y - 9f
        if (e.idade < 0.066f) Gigantes.estrelao(p, e.x, y, min(12f, e.raio * 0.85f) * (if (e.elemento == Elemento.RAIO) 0.66f else 1f), 6, semente(e) * 0.3f, Paleta.BRANCO, cs[3])
        val g = if (e.visual == Visual.PETALA) Grao.PETALA else if (e.visual == Visual.PENA) Grao.PENA else grao(e)
        Pedacos.voam(p, g, e.x, e.y, if (e.raio > 14f) 9 else 6, e.raio * 1.5f, e.idade, 0.4f, cs, semente(e), alto = 9f)
        val k = e.idade / 0.2f
        if (k < 1f) p.arco(e.x, y, 5f + e.raio * Cinema.suave(k), (5f + e.raio * Cinema.suave(k)) * 0.86f, 2.6f * (1f - k), 0f, 9f, cs[if (k < 0.5f) 4 else 3])
    }

    // ---- Os cortes ------------------------------------------------------------------------------------------------

    /** O corte em meia-lua: corre de uma ponta à outra, afina pela cauda, e solta a matéria do elemento pelo fio. */
    private fun talho(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val a = naTela(e.angulo)
        val vira = if (cos(e.angulo) < 0f) -1f else 1f
        val s = if (e.vez % 2 == 0) vira else -vira
        val noAlvo = e.abertura >= CHEIO
        val r = if (noAlvo) e.raio * 1.55f else e.raio * 1.06f
        val ry = if (noAlvo) r * 0.94f else r * 0.82f
        val cx = if (noAlvo) e.x - cos(a) * r * 0.72f else e.x
        val cy = if (noAlvo) e.y - 9f - sin(a) * r * 0.72f else e.y - 8f
        val meia = if (noAlvo) 1.25f else e.abertura * 0.5f + 0.16f
        val abre = Cinema.suave(Cinema.fase(t, -0.025f, 0.085f))
        val some = Cinema.fase(t, 0.1f, 0.28f)
        if (some < 1f) {
            Gigantes.talho(p, cx, cy, r * 0.8f, ry * 0.8f, a - s * meia, a + s * meia, r * 0.12f, cs, some, abre * 0.92f, alfa = 0.6f)
            Gigantes.talho(p, cx, cy, r, ry, a - s * meia, a + s * meia, max(5f, r * 0.33f) * (1f - 0.45f * some), cs, some, abre)
        }
        val g = grao(e)
        val n = if (noAlvo) 8 else 13
        for (i in 0 until n) {
            val q = (i + 0.5f) / n
            val b = a + s * meia * (q * 2f - 1f) * 0.92f
            // Cada pedaço nasce quando o fio passa por ele, e segue para fora.
            val x = cx + cos(b) * r * 0.94f
            val y = cy + sin(b) * ry * 0.94f
            Pedacos.solto(p, g, x, y + 4f, atan2(sin(b) / ACH, cos(b)), 9f + 13f * Cinema.sorte(i, semente(e)), t - 0.02f - 0.07f * q, 0.24f + 0.16f * Cinema.sorte(i, semente(e) + 1), cs, i + semente(e), alto = 4f)
        }
        if (noAlvo && t < 0.06f) Gigantes.estrelao(p, e.x, e.y - 9f, 9f, 6, 0.4f, Paleta.BRANCO, cs[4])
    }

    /** O risco que o corte deixou na terra. */
    private fun riscoNoChao(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val some = 1f - Cinema.fase(e.idade, 0.16f, 0.5f)
        val ate = Cinema.suave(Cinema.fase(e.idade, 0f, 0.1f))
        val n = (e.raio * e.abertura * 0.9f).toInt().coerceAtLeast(8)
        for (i in 0..(n * ate).toInt()) {
            val b = e.angulo - e.abertura / 2f + e.abertura * i / n
            val x = (e.x + cos(b) * e.raio * 0.94f).roundToInt()
            val y = (e.y + sin(b) * e.raio * 0.94f * ACH).roundToInt()
            p.pontoApagado(x, y + 1, Cor.comAlfa(Paleta.PRETO, (120 * some).toInt()))
            p.ponto(x, y, Cor.comAlfa(if (e.elemento == Elemento.FISICO) Gigantes.TERRA[4] else cs[3], (210 * some).toInt()))
        }
    }

    /** Dois riscos que se cruzam no alvo: um por golpe ou, nas de um golpe só, os dois quase juntos. */
    private fun cruz(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val y = e.y - 10f
        val longo = 38f + e.raio
        fun risca(lado: Float, desde: Float) {
            if (desde < 0f || desde > 0.26f) return
            val some = Cinema.fase(desde, 0.08f, 0.26f)
            val abre = Cinema.suave(Cinema.fase(desde, -0.025f, 0.06f))
            val c = cos(lado * 0.78f) * longo
            val s = sin(lado * 0.78f) * longo
            val de = -0.5f + 0.5f * Cinema.acelera(some)
            val ate = -0.5f + 1.06f * abre
            Pedacos.fio(p, e.x + c * de, y + s * de, e.x + c * ate, y + s * ate, 9f * (1f - some * some), cs, pico = 0.6f, curva = lado * 5f)
        }
        val juntos = e.vezes == 1
        if (juntos || e.vez % 2 == 0) risca(1f, t)
        if (juntos || e.vez % 2 == 1) risca(-1f, if (juntos) t - 0.045f else t)
        val fecha = if (juntos) t - 0.05f else if (e.vez % 2 == 1) t else -1f
        if (fecha in 0f..0.09f) Gigantes.estrelao(p, e.x, y, (12f + e.raio * 0.5f) * (1f - fecha * 5f), 8, 0.39f, Paleta.BRANCO, cs[4])
        Pedacos.voam(p, grao(e), e.x, e.y, if (juntos) 11 else 7, e.raio * 1.7f, t - 0.03f, 0.42f, cs, semente(e), alto = 10f)
    }

    /** As marcas das garras: três rasgos curvos que descem juntos, um instante atrás do outro. */
    private fun garras(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val vira = if (cos(e.angulo) < 0f) -1f else 1f
        val noAlvo = e.abertura >= CHEIO
        val d = if (noAlvo) 0f else e.raio * 0.62f
        val x = e.x + cos(e.angulo) * d
        val y = e.y - 9f + sin(e.angulo) * d * ACH
        val lado = if (e.vez % 2 == 0) vira else -vira
        val ang = PI.toFloat() / 2f + lado * 0.62f
        val longo = if (e.forte) 46f else 36f
        val some = Cinema.fase(t, 0.16f, 0.36f)
        val c = cos(ang)
        val s = sin(ang)
        for (j in -1..1) {
            val abre = Cinema.suave(Cinema.fase(t, (j + 1) * 0.018f - 0.02f, (j + 1) * 0.018f + 0.07f))
            if (abre <= 0f) continue
            val l = longo * (if (j == 0) 1f else 0.82f)
            val g = (if (e.forte) 6.4f else 5.2f) * (1f - some).pow(0.6f)
            fun em(q: Float): Pair<Float, Float> {
                val u = (q - 0.5f) * l
                val v = j * (if (e.forte) 10f else 8f) + lado * 5f * (1f - 4f * (q - 0.5f) * (q - 0.5f))
                return (x + c * u - s * v) to (y + s * u + c * v)
            }
            val n = 9
            for (camada in 0..2) for (i in 0 until n) {
                val q0 = i / n.toFloat()
                if (q0 >= abre || q0 < some * 0.8f) continue
                val q1 = min(abre, (i + 1f) / n)
                val (ax, ay) = em(q0)
                val (bx, by) = em(q1)
                val g0 = g * sin(PI.toFloat() * q0.coerceIn(0.04f, 0.96f)).pow(0.7f)
                val g1 = g * sin(PI.toFloat() * q1.coerceIn(0.04f, 0.96f)).pow(0.7f)
                when (camada) {
                    0 -> p.traco(ax, ay, bx, by, g0 + 2f, g1 + 2f, cs[1])
                    1 -> p.traco(ax, ay, bx, by, g0, g1, cs[3])
                    else -> p.traco(ax, ay, bx, by, g0 * 0.45f, g1 * 0.45f, if (some < 0.3f) Paleta.BRANCO else cs[4])
                }
            }
        }
        Pedacos.voam(p, grao(e), x, y + 9f, if (e.forte) 12 else 7, 26f, t - 0.03f, 0.45f, cs, semente(e), e.angulo, 2.4f, alto = 10f)
    }

    // ---- O que dá a volta no herói -----------------------------------------------------------------------------------

    private fun roda(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        when (e.elemento) {
            Elemento.FOGO -> anelDeFogo(p, e, cs, atras)
            Elemento.RAIO -> anelDeRaio(p, e, cs, atras)
            else -> {
                val t = e.idade
                val s = m.lado * (if (e.vez % 2 == 0) 1f else -1f)
                val r = e.raio * 1.05f
                val cy = e.y - 7f
                val a0 = (if (m.lado > 0f) PI.toFloat() * 0.9f else 0.3f) + e.vez * 1.4f
                val abre = Cinema.fase(t, -0.03f, 0.16f)
                val some = Cinema.fase(t, 0.11f, 0.33f)
                if (some < 1f) p.metade(e.x, cy, r, atras) {
                    Gigantes.talho(p, e.x, cy, r * 0.8f, r * 0.8f * 0.62f, a0, a0 + s * Cinema.VOLTA * 0.97f, r * 0.1f, cs, some, abre * 0.93f, alfa = 0.6f)
                    Gigantes.talho(p, e.x, cy, r, r * 0.66f, a0, a0 + s * Cinema.VOLTA * 0.97f, max(6f, r * 0.25f) * (1f - 0.4f * some), cs, some, abre)
                }
                if (atras) ondaNoChao(p, e, if (e.elemento == Elemento.FISICO) Gigantes.TERRA else cs, 0.28f)
            }
        }
    }

    /** O anel de chamas que se abre do herói para fora, queima em pé e se apaga. */
    private fun anelDeFogo(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val t = e.idade
        val abre = Cinema.suave(Cinema.fase(t, 0f, 0.28f))
        val r = e.raio * (0.22f + 0.78f * abre)
        val fim = if (e.forte) 0.95f else 0.5f
        val vive = 1f - Cinema.fase(t, fim * 0.45f, fim)
        if (vive <= 0f) return
        if (atras) {
            m.impactos.elipse(p, e.x, e.y, r, r * ACH, Cor.comAlfa(Paleta.PRETO, (70 * vive).toInt()))
            Cinema.anel(p, e.x.roundToInt(), e.y.roundToInt(), r + 2f, (r + 2f) * ACH, 5f * vive + 1f, Cor.comAlfa(cs[2], (220 * vive).toInt()))
        }
        val n = (e.raio * 0.62f).toInt().coerceIn(12, 34)
        val lugares = (0 until n).map { it to it * Cinema.VOLTA / n + t * 0.8f }.filter { (sin(it.second) < 0f) == atras }.sortedBy { sin(it.second) }
        for ((i, b) in lugares) {
            val alto = (12f + 10f * Cinema.sorte(i, 17)) * vive * (1.3f - 0.3f * abre)
            Pedacos.chama(p, e.x + cos(b) * r, e.y + sin(b) * r * ACH + 2f, 6f + 2f * Cinema.sorte(i, 18), alto, relogio, cs, i)
        }
    }

    /** O anel de raio: um zigue-zague fechado que se abre, trocando de desenho sem parar. */
    private fun anelDeRaio(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val t = e.idade
        if (t > 0.42f) return
        val r = e.raio * (0.2f + 0.85f * Cinema.suave(Cinema.fase(t, 0f, 0.2f)))
        val vive = 1f - Cinema.fase(t, 0.2f, 0.42f)
        val q = (t * 22f).toInt()
        val n = 18
        fun em(i: Int): Pair<Float, Float> {
            val b = i * Cinema.VOLTA / n
            val rr = r * (0.88f + 0.24f * Cinema.sorte(i % n, q + 3))
            return (e.x + cos(b) * rr) to (e.y - 5f + sin(b) * rr * ACH)
        }
        for (camada in 0..2) for (i in 0 until n) {
            val (ax, ay) = em(i)
            val (bx, by) = em(i + 1)
            if ((sin((i + 0.5f) * Cinema.VOLTA / n) < 0f) != atras) continue
            val g = (if (camada == 0) 4f else if (camada == 1) 2.3f else 0.9f) * vive
            p.traco(ax, ay, bx, by, g, g, if (camada == 0) cs[2] else if (camada == 1) cs[3] else Paleta.BRANCO)
        }
        for (i in 0 until n step 3) {
            val (ax, ay) = em(i)
            if ((sin(i * Cinema.VOLTA / n) < 0f) != atras) continue
            Pedacos.relampago(p, ax, ay, ax + (Cinema.sorte(i, q) - 0.5f) * 14f, ay - 17f * vive, 1.1f * vive, q + i, cs, 0)
        }
    }

    /** A cauda que varre em volta: grossa no corpo, fina na ponta, com os espinhos no dorso. */
    private fun cauda(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val t = e.idade
        val some = Cinema.fase(t, 0.36f, 0.52f)
        if (atras) ondaNoChao(p, e, Gigantes.TERRA, 0.3f)
        if (some >= 1f) return
        val s = m.lado
        val gira = Cinema.macio(Cinema.fase(t, -0.05f, 0.34f)) * Cinema.VOLTA * 1.2f
        val a0 = if (s > 0f) PI.toFloat() * 1.1f else -0.3f
        val cy = e.y - 7f
        val n = 15
        val fogo = e.elemento == Elemento.FOGO
        fun ang(q: Float) = a0 + s * (gira - q * q * 1.5f)
        fun em(q: Float): Pair<Float, Float> {
            val r = e.raio * 1.04f * q * (1f - 0.5f * some)
            return (e.x + cos(ang(q)) * r) to (cy + sin(ang(q)) * r * 0.68f)
        }
        // O vento que ela leva atrás.
        p.metade(e.x, cy, e.raio * 1.1f, atras) {
            Gigantes.talho(p, e.x, cy, e.raio * 1.08f, e.raio * 1.08f * 0.68f, ang(1f) - s * 2.1f, ang(1f), 9f, cs, 0f, 1f, alfa = 0.55f * (1f - some))
        }
        fun largo(q: Float) = 10f * (1f - q).pow(0.75f) + 2.2f
        for (camada in 0..2) for (i in 0 until n) {
            val q0 = i / n.toFloat()
            val q1 = (i + 1f) / n
            if ((sin(ang((q0 + q1) / 2f)) < 0f) != atras) continue
            val (ax, ay) = em(q0)
            val (bx, by) = em(q1)
            val g0 = largo(q0) * (1f - some)
            val g1 = largo(q1) * (1f - some)
            when (camada) {
                0 -> {
                    p.traco(ax, ay, bx, by, g0 + 2.4f, g1 + 2.4f, cs[0])
                    if (i % 2 == 1 && i < n - 1) p.traco(ax, ay - g0 * 0.4f, ax + (ax - bx) * 0.5f, ay - g0 * 0.5f - 5f, 3.4f, 0.8f, cs[3])
                }
                1 -> p.traco(ax, ay, bx, by, g0, g1, if (i % 2 == 0) cs[2] else cs[1])
                else -> p.traco(ax, ay - g0 * 0.22f, bx, by - g1 * 0.22f, g0 * 0.34f, g1 * 0.34f, cs[3])
            }
        }
        if ((sin(ang(1f)) < 0f) == atras) {
            val (x, y) = em(1f)
            if (fogo) for (i in 0 until 4) Pedacos.um(p, Grao.CHAMA, x + (Cinema.sorte(i, (t * 30f).toInt()) - 0.5f) * 7f, y + 3f - i * 2f, 0f, -1f, 0.1f + i * 0.12f, i, cs, 1.7f)
            else {
                // A ponta em lança.
                val (qx, qy) = em(0.9f)
                val b = atan2(y - qy, x - qx)
                p.traco(x - cos(b) * 2f, y - sin(b) * 2f, x + cos(b) * 8f, y + sin(b) * 8f, 9f, 0.8f, cs[0])
                p.traco(x - cos(b) * 1f, y - sin(b) * 1f, x + cos(b) * 6f, y + sin(b) * 6f, 6f, 0.6f, cs[3])
            }
        }
    }

    // ---- As pancadas no chão ------------------------------------------------------------------------------------------

    /** Um anel fino que corre rente ao chão até um pouco além da área. */
    private fun ondaNoChao(p: Pincel, e: ImpactoDaUlt, cs: IntArray, dura: Float) {
        val k = e.idade / dura
        if (k >= 1f) return
        val r = e.raio * (0.45f + 0.75f * Cinema.suave(k))
        val g = 5f * (1f - k) + 1f
        Cinema.anel(p, e.x.roundToInt(), e.y.roundToInt(), r, r * ACH, g, Cor.comAlfa(cs[3], (230 * (1f - k * k)).toInt()))
        Cinema.anel(p, e.x.roundToInt(), e.y.roundToInt(), r, r * ACH, max(1f, g * 0.4f), Cor.comAlfa(cs[4], (240 * (1f - k * k)).toInt()))
    }

    private fun terraRachada(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val some = 1f - Cinema.fase(t, e.duracao * 0.5f, e.duracao)
        val calor = when (e.elemento) {
            Elemento.FISICO -> 0f
            Elemento.FOGO -> 1f - t * 0.8f
            else -> 0.8f - t
        }
        Gigantes.rachaduras(p, e.x, e.y, e.raio * 0.98f, Cinema.suave(Cinema.fase(t, 0f, 0.1f)), calor, if (e.elemento == Elemento.FISICO) Gigantes.TERRA else cs, semente(e), if (e.raio > 26f) 9 else 6, some)
        ondaNoChao(p, e, if (e.elemento == Elemento.FISICO) Gigantes.TERRA else cs, 0.3f)
    }

    /** A pancada que levanta a terra: o clarão, a poeira que corre, as pedras e o que é do elemento. */
    private fun pisao(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val r = e.raio
        val s = semente(e)
        if (t < 0.066f) Gigantes.estrelao(p, e.x, e.y - 4f, min(24f, r * 0.8f), 9, s * 0.3f, Paleta.BRANCO, cs[4])
        Gigantes.poeirao(p, e.x, e.y, r * 0.95f, t, if (e.forte) 0.62f else 0.46f, Gigantes.POEIRA, s, if (r > 26f) 13 else 8)
        Gigantes.pedras(p, e.x, e.y, r * 0.75f, t, if (e.elemento == Elemento.FISICO) Gigantes.TERRA else cs, s, if (e.forte) 10 else 5, 0.72f, tamanho = 0.62f, de = 0.75f)
        when (e.elemento) {
            Elemento.LUZ, Elemento.LUA -> feixes(p, e, cs, 7, 34f)
            Elemento.FOGO -> {
                val vive = 1f - Cinema.fase(t, 0.2f, e.duracao)
                val n = (r * 0.36f).toInt().coerceIn(7, 14)
                for ((i, b) in (0 until n).map { it to it * Cinema.VOLTA * 0.382f }.sortedBy { sin(it.second) * sqrt(it.first + 0.5f) }) {
                    val d = r * 0.92f * sqrt((i + 0.5f) / n)
                    Pedacos.chama(p, e.x + cos(b) * d, e.y + sin(b) * d * ACH + 2f, 6.5f, (12f + 9f * Cinema.sorte(i, 5)) * vive * Cinema.fase(t, 0f, 0.05f), relogio, cs, i)
                }
                Pedacos.voam(p, Grao.CHAMA, e.x, e.y, 12, r * 1.1f, t, 0.6f, cs, s)
            }
            else -> Pedacos.voam(p, if (e.elemento == Elemento.FISICO) Grao.TERRA else grao(e), e.x, e.y, 12, r * 1.15f, t, 0.5f, cs, s)
        }
    }

    /** O fardo que estoura: palha para todo lado e um monte que fica um instante. */
    private fun palheiro(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val s = semente(e)
        val vive = 1f - Cinema.fase(t, 0.75f, e.duracao)
        if (t < 0.066f) Gigantes.estrelao(p, e.x, e.y - 6f, 20f, 9, 0.3f, Paleta.BRANCO, cs[4])
        Gigantes.poeirao(p, e.x, e.y, e.raio, t, 0.6f, POEIRA_DE_PALHA, s, 12)
        val alto = 9f * vive * Cinema.suave(Cinema.fase(t, 0f, 0.08f))
        for (i in 0 until 46) {
            val f = Cinema.sorte(i, s + 5)
            val b = Cinema.sorte(i, s + 6) * Cinema.VOLTA
            val d = e.raio * 0.62f * sqrt(f)
            if (vive < 0.98f && Cinema.sorte(i, 9) > vive) continue
            val x = e.x + cos(b) * d
            val y = e.y + sin(b) * d * ACH - alto * (1f - f) * Cinema.sorte(i, s + 8)
            Pedacos.um(p, Grao.PALHA, x, y, 1f, 0f, 0f, i, cs, 1.1f)
        }
        Pedacos.voam(p, Grao.PALHA, e.x, e.y, 26, e.raio * 1.5f, t, 0.85f, cs, s, alto = 8f, tamanho = 1.15f)
    }

    /** A bola de ferro no buraco que ela abriu, com a corrente até o herói; no fim ela volta a ser sombra. */
    private fun bolaCaida(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        pisao(p, e, cs)
        val t = e.idade
        val fica = 0.8f
        if (t < fica) p.brilhando(0f) {
            Colossos.corrente(p, m.h.x, m.h.y - 9f, e.x, e.y - 11f, 5f, m.ferro, 7f, 1f - Cinema.fase(t, 0.3f, 0.6f))
            ar.bolaDeFerro(p, e.x, e.y - 8f, 11f)
        } else Pedacos.voam(p, Grao.SOMBRA, e.x, e.y, 12, 16f, t - fica, 0.34f, cs, semente(e), alto = 9f, tamanho = 1.4f)
    }

    /** A rede caída em cima de quem estava embaixo. */
    private fun malha(p: Pincel, e: ImpactoDaUlt, cs: IntArray) = p.brilhando(0f) {
        val t = e.idade
        val assenta = Cinema.suave(Cinema.fase(t, 0f, 0.09f))
        val some = 1f - Cinema.fase(t, e.duracao - 0.3f, e.duracao)
        ar.malha(p, e.x, e.y - 12f + 9f * assenta, e.raio * (0.9f + 0.1f * assenta), e.raio * ACH * 0.95f, 5f, some)
        if (e.elemento == Elemento.AGUA) Pedacos.voam(p, Grao.GOTA, e.x, e.y, 14, e.raio * 0.7f, t, 0.5f, cs, semente(e), de = e.raio * 0.6f)
        else Pedacos.voam(p, Grao.TERRA, e.x, e.y, 9, e.raio * 0.6f, t, 0.4f, cs, semente(e), de = e.raio * 0.7f)
    }

    // ---- O sopro e os leques --------------------------------------------------------------------------------------------

    private fun sopro(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        when (e.elemento) {
            Elemento.FOGO -> soproDeBolotas(p, e, 0.2f, 0.28f, 40, 1f) {
                val fio = Cor.misturar(cs[0], cs[1], 0.6f)
                massa.pintar(p, arrayOf(intArrayOf(cs[1], cs[2], cs[3], cs[3], cs[4], Paleta.BRANCO), intArrayOf(cs[1], cs[1], cs[2], cs[2], cs[3], cs[4]), intArrayOf(fio, cs[1], cs[1], cs[2], cs[2], cs[3])), volume = 0.24f)
                Pedacos.voam(p, Grao.CHAMA, e.x, e.y, 13, e.raio * 1.05f, e.idade - 0.04f, 0.44f, cs, semente(e), e.angulo, e.abertura, de = 12f, alto = 8f)
            }
            Elemento.AREIA -> soproDeBolotas(p, e, 0.16f, 0.32f, 34, 1.15f) {
                massa.pintar(p, arrayOf(intArrayOf(cs[2], cs[2], cs[3], cs[3], cs[4], cs[4]), intArrayOf(cs[2], cs[2], cs[2], cs[3], cs[3], cs[4]), intArrayOf(cs[1], cs[2], cs[2], cs[2], cs[3], cs[3])), alfa = 0.9f, volume = 0.3f)
                Pedacos.voam(p, Grao.AREIA, e.x, e.y, 24, e.raio * 1.1f, e.idade - 0.02f, 0.46f, cs, semente(e), e.angulo, e.abertura * 1.1f, de = 10f, alto = 9f)
            }
            Elemento.LUA -> {
                // O luar que o escudo devolve: três arcos de prata, um atrás do outro.
                val a = naTela(e.angulo)
                for (i in 0..2) {
                    val s = e.idade - i * 0.055f
                    if (s < 0f || s > 0.3f) continue
                    val k = Cinema.suave(s / 0.3f)
                    val r = e.raio * (0.3f + 0.75f * k)
                    p.arco(e.x, e.y - 8f, r, r * 0.8f, (7f - i) * (1f - k * 0.8f), a, e.abertura * 0.55f, cs[if (i == 0) 4 else 3])
                    p.arco(e.x, e.y - 8f, r - 1f, (r - 1f) * 0.8f, 2.4f * (1f - k * 0.7f), a, e.abertura * 0.5f, Paleta.BRANCO)
                }
                Pedacos.voam(p, Grao.LUAR, e.x, e.y, 9, e.raio, e.idade - 0.03f, 0.46f, cs, semente(e), e.angulo, e.abertura, de = 12f, alto = 9f)
            }
            else -> {
                lequeDeLuz(p, e, cs)
                Pedacos.voam(p, grao(e), e.x, e.y, 12, e.raio * 0.9f, e.idade - 0.03f, 0.46f, cs, semente(e), e.angulo, e.abertura, de = 12f, alto = 9f)
            }
        }
    }

    /** Põe em [massa] as bolotas de um sopro: saem da arma por [solta] s, crescem até a beira do leque em [voo] s. */
    private fun soproDeBolotas(p: Pincel, e: ImpactoDaUlt, solta: Float, voo: Float, quantas: Int, gordas: Float, pintar: () -> Unit) {
        val t = e.idade
        val bx = e.x + cos(e.angulo) * 9f
        val by = e.y - 11f + sin(e.angulo) * 6f
        massa.limpar()
        for (i in 0 until quantas) {
            val s = (t - solta * i / quantas) / (voo * (0.8f + 0.35f * Cinema.sorte(i, 7)))
            if (s <= 0.03f || s >= 1f) continue
            val b = e.angulo + (Cinema.sorte(i, 8) - 0.5f) * e.abertura * 1.04f
            val d = e.raio * (0.74f + 0.32f * Cinema.sorte(i, 9))
            val x = bx + (e.x + cos(b) * d - bx) * Cinema.suave(s)
            val y = by + (e.y - 5f + sin(b) * d * ACH - by) * Cinema.suave(s) - 7f * s * s * Cinema.sorte(i, 10)
            val r = (2f + 6.4f * s) * (0.6f + 0.7f * Cinema.sorte(i, 11)) * gordas * (if (s > 0.66f) 1f - (s - 0.66f) * 2.4f else 1f)
            massa.por(x, y, r, 0.92f - 0.46f * s, (s * 2.7f).toInt().coerceIn(0, 2))
        }
        pintar()
    }

    /** Os raios de luz que se abrem no leque, do herói para fora, e se soltam dele no fim. */
    private fun lequeDeLuz(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val abre = Cinema.suave(Cinema.fase(t, 0f, 0.1f))
        val some = Cinema.fase(t, 0.16f, 0.44f)
        if (some >= 1f) return
        val n = (e.abertura / GRAU / 8f).toInt().coerceIn(6, 20)
        for (camada in 0..2) for (i in 0 until n) {
            val b = e.angulo - e.abertura / 2f + e.abertura * (i + 0.5f) / n + (Cinema.sorte(i, 3) - 0.5f) * 0.06f
            // Um comprido e um curto, e cada um treme no tempo dele.
            val r1 = e.raio * (if (i % 2 == 0) 1.06f else 0.78f + 0.12f * Cinema.sorte(i, 4)) * (0.2f + 0.8f * abre)
            val r0 = 10f + (r1 - 10f) * Cinema.acelera(some)
            val g = (if (i % 2 == 0) 5f else 3f) * (1f - some) * (0.85f + 0.15f * sin(relogio * 40f + i * 2f))
            // O miolo aceso acaba antes da ponta: o raio se desfaz na distância.
            val ate = r0 + (r1 - r0) * (if (camada == 0) 1f else if (camada == 1) 0.82f else 0.56f)
            val x0 = e.x + cos(b) * r0
            val y0 = e.y - 9f + sin(b) * r0 * ACH
            val x1 = e.x + cos(b) * ate
            val y1 = e.y - 9f + 3f * (ate - r0) / max(1f, r1 - r0) + sin(b) * ate * ACH
            when (camada) {
                0 -> p.traco(x0, y0, x1, y1, 1.6f, g + 1.6f, Cor.comAlfa(cs[2], (150 * (1f - some * 0.5f)).toInt()))
                1 -> p.traco(x0, y0, x1, y1, 1f, g * 0.8f, cs[3])
                else -> p.traco(x0, y0, x1, y1, 0.7f, max(0.8f, g * 0.36f), if (i % 4 == 0) Paleta.BRANCO else cs[4])
            }
        }
    }

    /** O facho da lanterna: um cone de luz que se abre de uma vez, com o pó que brilha dentro dele. */
    private fun facho(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val abre = Cinema.suave(Cinema.fase(t, 0f, 0.08f))
        val some = 1f - Cinema.fase(t, 0.2f, 0.48f)
        val c = cos(e.angulo)
        val s = sin(e.angulo) * ACH
        val ox = e.x + c * 8f
        val oy = e.y - 10f + s * 8f
        val longe = e.raio * (0.25f + 0.75f * abre)
        if (some > 0f) for ((k, cor, alfa) in FACHO_EM_TONS) {
            val meia = e.abertura / 2f * k * (0.5f + 0.5f * some)
            val pts = ArrayList<Pair<Float, Float>>()
            pts += ox to oy
            for (i in 0..8) {
                val b = e.angulo - meia + 2f * meia * i / 8f
                pts += (e.x + cos(b) * longe) to (e.y - 7f + sin(b) * longe * ACH)
            }
            p.poligono(pts) { _, _ -> Cor.comAlfa(cs[cor], (alfa * some).toInt()) }
        }
        if (t < 0.24f) Gigantes.estrelao(p, ox, oy, 9f * (1f - t * 2.6f) + 2f, 6, relogio * 4f, Paleta.BRANCO, cs[4])
        for (i in 0 until 16) {
            val d = 16f + (e.raio - 20f) * Cinema.sorte(i, 5)
            val b = e.angulo + (Cinema.sorte(i, 6) - 0.5f) * e.abertura * 0.8f
            if (d < longe && (i + (t * 16f).toInt()) % 4 != 0 && some > 0.15f) {
                Cinema.estrela(p, (e.x + cos(b) * d + t * 14f * c).roundToInt(), (e.y - 9f + sin(b) * d * ACH - t * 8f).roundToInt(), 1 + i % 2, cs[4])
            }
        }
    }

    /** O tiro de pólvora à queima-roupa: o clarão da boca, os chumbos que voam e a fumaça que fica. */
    private fun polvora(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val c = cos(e.angulo)
        val s = sin(e.angulo) * ACH
        val ox = e.x + c * 12f
        val oy = e.y - 10f + s * 12f
        val a = naTela(e.angulo)
        if (t < 0.12f) {
            val k = 1f - t / 0.12f
            for ((j, cor) in intArrayOf(cs[2], cs[3], Paleta.BRANCO).withIndex()) {
                val g = (17f - j * 5f) * k
                p.traco(ox, oy, ox + cos(a) * (30f - j * 6f), oy + sin(a) * (30f - j * 6f), g * 0.5f, g, cor)
                for (l in -1..1 step 2) p.traco(ox, oy, ox + cos(a + l * 0.62f) * (21f - j * 5f), oy + sin(a + l * 0.62f) * (21f - j * 5f), g * 0.4f, 1f, cor)
            }
            Gigantes.estrelao(p, ox + cos(a) * 8f, oy + sin(a) * 8f, 15f * k + 3f, 8, 0.2f, Paleta.BRANCO, cs[4])
        }
        for (i in 0 until 11) {
            val f = t / (0.13f + 0.05f * Cinema.sorte(i, 3))
            if (f >= 1f) continue
            val b = e.angulo + (i - 5f) / 10f * e.abertura
            val d = 12f + e.raio * f
            val px = e.x + cos(b) * d
            val py = e.y - 9f + sin(b) * d * ACH
            p.traco(px - cos(b) * 9f * (1f - f), py - sin(b) * 9f * (1f - f) * ACH, px, py, 0.6f, 2f, if (f < 0.6f) cs[4] else cs[3])
        }
        // A fumaça branca, que sai devagar e sobe.
        massa.limpar()
        for (i in 0 until 13) {
            val f = Cinema.fase(t, 0.02f + 0.004f * i, 0.5f)
            if (f <= 0f || f >= 1f) continue
            val b = e.angulo + (Cinema.sorte(i, 14) - 0.5f) * e.abertura
            val d = 14f + 30f * Cinema.suave(f) * (0.4f + 0.6f * Cinema.sorte(i, 15))
            massa.por(e.x + cos(b) * d, e.y - 10f + sin(b) * d * ACH - 12f * f, (3f + 5f * Cinema.sorte(i, 16)) * (if (f < 0.3f) 0.5f + f * 1.7f else 1f - (f - 0.3f) * 1.3f), 0.55f)
        }
        p.brilhando(0f) { massa.pintar(p, FUMACA, alfa = 0.85f, volume = 0.35f) }
    }

    /** A asa de chamas que varre a frente: penas de fogo, uma atrás da outra, e o chão que fica queimando. */
    private fun asaDeFogo(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val vira = if (cos(e.angulo) < 0f) -1f else 1f
        val varre = Cinema.macio(Cinema.fase(t, -0.03f, 0.26f))
        val some = Cinema.fase(t, 0.24f, 0.42f)
        val meia = e.abertura / 2f
        // As chamas que ela deixa na beira do leque.
        val n = 13
        for (i in 0 until n) {
            val q = (i + 0.5f) / n
            if (q > varre) continue
            val b = e.angulo + vira * meia * (q * 2f - 1f)
            val vive = 1f - Cinema.fase(t, 0.4f + 0.3f * q, 0.65f + 0.4f * q)
            val d = e.raio * (0.7f + 0.3f * (i % 3) / 2f)
            Pedacos.chama(p, e.x + cos(b) * d, e.y + sin(b) * d * ACH + 2f, 6.5f, (12f + 9f * Cinema.sorte(i, 7)) * vive, relogio, cs, i)
        }
        if (some < 1f) {
            // O braço da asa sai do ombro, sobe e dobra; as penas nascem dele e ficam para trás no giro.
            val frente = e.angulo + vira * meia * (varre * 2f - 1f)
            val ox = e.x
            val oy = e.y - 12f
            fun braco(q: Float): Pair<Float, Float> {
                val b = frente - vira * 0.34f * q * q
                val d = 5f + (e.raio * 0.74f - 5f) * q
                return (ox + cos(b) * d) to (oy + sin(b) * d * ACH - 15f * sin(q * PI.toFloat() * 0.82f))
            }
            val penas = 9
            for (camada in 0..2) for (i in penas - 1 downTo 0) {
                val q = 0.12f + 0.88f * i / (penas - 1f)
                val (bx, by) = braco(q)
                // As da ponta são as mais compridas e as mais abertas.
                val a = naTela(frente) - vira * (0.35f + 1.35f * (1f - q)) + 0.09f * sin(relogio * 15f + i * 0.8f)
                val longo = e.raio * (0.26f + 0.4f * q) * (1f - some) * (if (camada == 0) 1f else if (camada == 1) 0.86f else 0.6f)
                val g = (5.4f + 2.6f * q) * (1f - 0.6f * some)
                val mx = bx + cos(a) * longo * 0.52f
                val my = by + sin(a) * longo * 0.52f + 2f
                val dobra = a + vira * 0.34f
                val fx = mx + cos(dobra) * longo * 0.52f
                val fy = my + sin(dobra) * longo * 0.52f
                val largo = if (camada == 0) g + 1.6f else if (camada == 1) g * 0.72f else g * 0.3f
                val cor = if (camada == 0) (if (i % 2 == 0) cs[1] else cs[2]) else if (camada == 1) (if (i % 2 == 0) cs[2] else cs[3]) else cs[4]
                p.traco(bx, by, mx, my, largo * 0.8f, largo, cor)
                p.traco(mx, my, fx, fy, largo, 0.7f, cor)
            }
            for (camada in 0..2) for (i in 0 until 8) {
                val (ax, ay) = braco(i / 8f)
                val (bx, by) = braco((i + 1) / 8f)
                val g = (7.5f - 0.55f * i) * (1f - 0.7f * some)
                p.traco(ax, ay, bx, by, if (camada == 0) g else if (camada == 1) g * 0.62f else g * 0.26f, if (camada == 0) g - 0.5f else if (camada == 1) g * 0.56f else g * 0.22f, if (camada == 0) cs[2] else if (camada == 1) cs[3] else Paleta.BRANCO)
            }
        }
        Pedacos.voam(p, Grao.CHAMA, e.x, e.y, 18, e.raio * 0.9f, t - 0.06f, 0.6f, cs, semente(e), e.angulo, e.abertura, de = 18f, alto = 9f)
    }

    /** O sol que sobe atrás do herói. */
    private fun solNascendo(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val sobe = Cinema.mola(Cinema.fase(t, 0f, 0.26f))
        val some = Cinema.fase(t, 0.7f, 1.05f)
        val r = 17f * (1f - some)
        val y = e.y - 2f - 15f * sobe
        val chao = (e.y - 1f).roundToInt()
        p.recortado((e.x - 80f).roundToInt(), chao - 90, 160, 90) {
            Colossos.fachos(p, e.x, y, r, r * 2.5f + 6f * sobe, 13, relogio * 0.9f, Cor.comAlfa(cs[3], (130 * (1f - some)).toInt()))
            if (r > 2f) Gigantes.sol(p, e.x, y, r, relogio, cs, 14)
        }
        ondaNoChao(p, e, cs, 0.36f)
    }

    // ---- O som ------------------------------------------------------------------------------------------------------------

    private fun aneisDeSom(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        for (i in 0..2) {
            val s = e.idade - i * 0.075f
            if (s < 0f || s > 0.36f) continue
            val k = s / 0.36f
            val r = e.raio * (0.2f + 0.9f * Cinema.suave(k))
            val a = (235 * (1f - k * k)).toInt()
            Cinema.anel(p, e.x.roundToInt(), e.y.roundToInt(), r, r * ACH, 5f * (1f - k) + 1f, Cor.comAlfa(cs[if (i == 0) 3 else 2], a))
            Cinema.anel(p, e.x.roundToInt(), e.y.roundToInt(), r, r * ACH, 1.6f, Cor.comAlfa(cs[4], a))
        }
    }

    /** As ondas do grito dos dois lados da cabeça: "((  ))". */
    private fun ondasNaCabeca(p: Pincel, e: ImpactoDaUlt, cs: IntArray, y: Float) {
        for (i in 0..2) {
            val s = e.idade - i * 0.06f
            if (s < 0f || s > 0.3f) continue
            val k = s / 0.3f
            val r = 9f + (e.raio * 0.8f) * Cinema.suave(k)
            for (l in 0..1) {
                val a = if (l == 0) 0f else PI.toFloat()
                p.arco(e.x, y, r, r * 0.86f, 4.6f * (1f - k) + 1f, a, 0.75f, cs[if (k < 0.45f) 4 else 3])
                if (k < 0.7f) p.arco(e.x, y, r - 1f, (r - 1f) * 0.86f, 1.6f, a, 0.6f, Paleta.BRANCO)
            }
        }
    }

    private fun grito(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        ondasNaCabeca(p, e, cs, e.y - 14f)
        // Os riscos do susto, para fora.
        for (i in 0 until 10) {
            val f = Cinema.fase(t, 0.01f * (i % 3), 0.2f + 0.02f * (i % 4))
            if (f <= 0f || f >= 1f) continue
            val b = (i + 0.4f) * Cinema.VOLTA / 10f
            val d = 14f + e.raio * 0.62f * Cinema.suave(f)
            val longo = 9f * (1f - f)
            p.traco(e.x + cos(b) * d, e.y - 13f + sin(b) * d * 0.8f, e.x + cos(b) * (d + longo), e.y - 13f + sin(b) * (d + longo) * 0.8f, 2.2f, 0.7f, cs[4])
        }
        when (e.elemento) {
            Elemento.SANGUE -> {
                // O grito de guerra: a coragem sobe em labaredas vermelhas.
                val vive = 1f - Cinema.fase(t, 0.24f, 0.5f)
                for (l in intArrayOf(-2, 2, -1, 1, 0)) Pedacos.chama(p, e.x + l * 6f, e.y + 3f - abs(l), 8f, (28f - 6f * abs(l)) * vive * Cinema.suave(Cinema.fase(t, 0f, 0.08f)), relogio, cs, l + 3)
            }
            Elemento.AGUA -> for (i in 0 until 10) {
                val f = Cinema.fase(t, 0.02f, 0.55f + 0.2f * Cinema.sorte(i, 3))
                if (f <= 0f || f >= 1f) continue
                val b = (i + 0.5f) * Cinema.VOLTA / 10f
                val d = e.raio * (0.3f + 0.75f * Cinema.suave(f))
                Colossos.escama(p, e.x + cos(b) * d, e.y - 8f + sin(b) * d * ACH - 10f * sin(f * PI.toFloat()), 4.4f * (1f - f * 0.6f), cs, (i + (t * 14f).toInt()) % 3 == 0)
            }
            else -> Pedacos.voam(p, if (e.elemento == Elemento.FISICO) Grao.TERRA else grao(e), e.x, e.y, 14, e.raio * 0.8f, t, 0.5f, cs, semente(e), de = e.raio * 0.35f, alto = 2f)
        }
    }

    /** O escudo soa como um gongo: o disco dourado que treme e os círculos que saem dele. */
    private fun gongo(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val x = e.x + m.lado * 14f
        val y = e.y - 12f
        val vive = 1f - Cinema.fase(t, 0.16f, 0.32f)
        for (i in 0..2) {
            val s = t - i * 0.07f
            if (s < 0f || s > 0.3f) continue
            val k = s / 0.3f
            val r = 10f + e.raio * 0.95f * Cinema.suave(k)
            // O som treme: cada anel é uma volta de arcos soltos, não um círculo perfeito.
            for (j in 0 until 5) p.arco(x, y, r, r * 0.9f, 2.4f * (1f - k) + 0.7f, j * Cinema.VOLTA / 5f + i * 0.6f + k, 0.5f, Cor.comAlfa(cs[if (k < 0.25f) 4 else 3], (255 * (1f - k * k)).toInt()))
        }
        if (vive > 0f) {
            val treme = sin(t * 95f) * 1.6f * vive
            val r = 8f * (0.6f + 0.4f * vive)
            p.circuloCheio((x + treme).roundToInt(), y.roundToInt(), r.roundToInt() + 1, cs[1])
            p.circuloCheio((x + treme).roundToInt(), y.roundToInt(), r.roundToInt(), cs[2])
            p.circuloCheio((x + treme).roundToInt(), y.roundToInt(), (r * 0.76f).roundToInt(), cs[3])
            p.circuloCheio((x + treme - 1f).roundToInt(), y.roundToInt() - 1, (r * 0.36f).roundToInt(), cs[4])
            if (t < 0.066f) Gigantes.estrelao(p, x, y, 15f * (1f - t * 5f), 10, 0.2f, Paleta.BRANCO, cs[4])
        }
        Pedacos.voam(p, Grao.LUZ, e.x, e.y, 10, e.raio * 0.8f, t, 0.46f, cs, semente(e), alto = 10f)
    }

    /** O medo: uma cara de sombra que se abre em cima do herói e grita. */
    private fun assombro(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        ondasNaCabeca(p, e, cs, e.y - 22f)
        val k = Cinema.mola(Cinema.fase(t, 0f, 0.14f)) * (1f + 0.25f * Cinema.fase(t, 0.3f, 0.7f))
        val some = 1f - Cinema.fase(t, 0.4f, 0.72f)
        val x = e.x + sin(t * 70f) * 0.9f * some
        val y = e.y - 34f - 6f * Cinema.suave(Cinema.fase(t, 0f, 0.5f))
        if (k > 0.05f && some > 0.02f) {
            val a = (225 * some).toInt()
            val w = 17f * k
            // O capuz de sombra, que se rasga embaixo.
            val capuz = listOf(-1f to 0.1f, -0.86f to -0.62f, -0.4f to -1.05f, 0f to -1.16f, 0.4f to -1.05f, 0.86f to -0.62f, 1f to 0.1f, 0.72f to 0.9f, 0.5f to 0.55f, 0.25f to 1.15f, 0f to 0.7f, -0.25f to 1.2f, -0.5f to 0.6f, -0.72f to 0.95f)
            p.poligono(capuz.map { (u, v) -> (x + u * (w + 2f)) to (y + v * (w + 2f)) }) { _, _ -> Cor.comAlfa(cs[2], a) }
            p.poligono(capuz.map { (u, v) -> (x + u * w) to (y + v * w) }) { _, _ -> Cor.comAlfa(cs[0], a) }
            for (l in -1..1 step 2) {
                val olho = listOf(l * 0.18f to -0.12f, l * 0.72f to -0.5f, l * 0.62f to 0.02f)
                p.poligono(olho.map { (u, v) -> (x + u * w) to (y + v * w) }) { _, _ -> Cor.comAlfa(cs[4], a) }
            }
            val boca = listOf(-0.5f to 0.2f, -0.25f to 0.34f, 0f to 0.2f, 0.25f to 0.34f, 0.5f to 0.2f, 0.34f to 0.62f, 0.12f to 0.5f, -0.12f to 0.64f, -0.34f to 0.5f)
            p.poligono(boca.map { (u, v) -> (x + u * w) to (y + v * w) }) { _, _ -> Cor.comAlfa(cs[3], a) }
        }
        Pedacos.voam(p, Grao.SOMBRA, e.x, e.y, 13, e.raio * 0.9f, t, 0.6f, cs, semente(e), alto = 9f, tamanho = 1.2f)
    }

    /** A pancada do escudo: ele aparece grande, na frente do alvo, e estala. */
    private fun broquel(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val a = naTela(e.angulo)
        val k = Cinema.suave(Cinema.fase(t, 0f, 0.07f))
        val some = 1f - Cinema.fase(t, 0.12f, 0.27f)
        val x = e.x - cos(a) * (9f - 6f * k)
        val y = e.y - 10f - sin(a) * (9f - 6f * k)
        if (t < 0.08f) Gigantes.estrelao(p, e.x, e.y - 10f, 21f * (1f - t * 4f), 9, 0.3f, Paleta.BRANCO, cs[4])
        if (some > 0f) escudo(p, x, y, (0.85f + 0.4f * k), cs, some)
        val c = t / 0.24f
        if (c < 1f) p.arco(e.x, e.y - 10f, 8f + 22f * Cinema.suave(c), (8f + 22f * Cinema.suave(c)) * 0.9f, 4f * (1f - c) + 0.8f, a, 1.15f, cs[4])
        Pedacos.voam(p, Grao.ACO, e.x, e.y, 9, 24f, t, 0.36f, cs, semente(e), e.angulo, 3f, alto = 10f)
    }

    /** O escudo do herói feito de luz: o da arma, nos martelos; nas outras, um escudo de cavaleiro. */
    fun escudo(p: Pincel, x: Float, y: Float, escala: Float, cs: IntArray, alfa: Float) {
        val arma = m.u.arma
        if (arma.tipo == TipoDeArma.MARTELO) {
            Gigantes.escudo(p, arma, cs, x, y, 0.42f * escala, alfa = alfa)
            return
        }
        val forma = listOf(-8f to -10f, 0f to -8.4f, 8f to -10f, 8.4f to 0f, 5.4f to 7f, 0f to 12f, -5.4f to 7f, -8.4f to 0f)
        val a = (255 * alfa).toInt()
        p.poligono(forma.map { (u, v) -> (x + u * 1.24f * escala) to (y + v * 1.18f * escala) }) { _, _ -> Cor.comAlfa(cs[1], a) }
        p.poligono(forma.map { (u, v) -> (x + u * escala) to (y + v * escala) }) { xx, yy -> Cor.comAlfa(if (abs(xx + 0.5f - x) < 1.2f || abs(yy + 0.5f - y + 2f) < 1.2f) cs[4] else if (xx < x) cs[3] else cs[2], a) }
    }

    // ---- Os estouros miúdos -------------------------------------------------------------------------------------------------

    private fun manchaDoEstouro(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val some = 1f - Cinema.fase(e.idade, e.duracao * 0.45f, e.duracao)
        val r = e.raio * 0.8f * Cinema.suave(Cinema.fase(e.idade, 0f, 0.1f))
        val (cor, alfa) = when (e.elemento) {
            Elemento.FOGO -> Paleta.PRETO to 110
            Elemento.GELO -> cs[4] to 130
            Elemento.AGUA -> cs[2] to 120
            Elemento.TREVAS -> cs[0] to 120
            Elemento.FISICO -> return
            else -> cs[3] to 70
        }
        p.brilhando(0f) { m.impactos.elipse(p, e.x, e.y, r, r * ACH, Cor.comAlfa(cor, (alfa * some).toInt())) }
        if (e.elemento != Elemento.FOGO) ondaNoChao(p, e, cs, 0.24f)
    }

    private fun estouro(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val r = e.raio
        val s = semente(e)
        when (e.elemento) {
            Elemento.FOGO -> {
                // A bola de fogo inteira cabe na vida do impacto.
                Gigantes.explosao(p, e.x, e.y - 3f, max(12f, r * 1.08f), t * Gigantes.EXPLODE / e.duracao, cs, s)
                Pedacos.voam(p, Grao.CHAMA, e.x, e.y, if (r > 18f) 11 else 6, r * 1.6f, t, 0.46f, cs, s, tamanho = 0.9f)
            }
            Elemento.RAIO -> {
                if (t < 0.066f) Gigantes.estrelao(p, e.x, e.y - 5f, r * 0.78f * (1f - t * 4f), 7, s * 0.3f, Paleta.BRANCO, cs[3])
                val q = (t * 24f).toInt()
                if (t < 0.22f) for (i in 0 until 4) {
                    val b = i * Cinema.VOLTA / 4f + s + q
                    p.brilhando(Pedacos.luzDe(e.elemento) * 0.7f) { Pedacos.relampago(p, e.x, e.y - 4f, e.x + cos(b) * r * 1.2f, e.y - 4f + sin(b) * r * 0.8f, 1.2f * (1f - t * 3f), s + q * 5 + i, cs, 0) }
                }
                Pedacos.voam(p, Grao.RAIO, e.x, e.y, 9, r * 1.5f, t, 0.36f, cs, s, alto = 5f, tamanho = 1.2f)
            }
            Elemento.GELO -> {
                if (t < 0.066f) Gigantes.estrelao(p, e.x, e.y - 5f, r * 0.95f, 6, s * 0.3f, Paleta.BRANCO, cs[4])
                val vive = 1f - Cinema.fase(t, 0.3f, 0.5f)
                for (i in 0 until 3) Gigantes.cristal(p, e.x + (i - 1) * r * 0.5f, e.y + (if (i == 1) 2f else -1f), 11f + 5f * Cinema.sorte(i, s), 6f, (i - 1) * 5f, Cinema.mola(Cinema.fase(t, 0f, 0.12f)) * vive, cs)
                Pedacos.voam(p, Grao.GELO, e.x, e.y, 9, r * 1.5f, t, 0.42f, cs, s)
            }
            Elemento.AGUA -> {
                coroaDeAgua(p, e.x, e.y, r, t, cs, s)
                Pedacos.voam(p, Grao.GOTA, e.x, e.y, 12, r * 1.6f, t, 0.48f, cs, s, alto = 8f)
            }
            Elemento.TREVAS -> {
                fumaca(p, e, cs, r, 0.44f)
                if (t < 0.066f) Gigantes.estrelao(p, e.x, e.y - 7f, r * 0.95f, 7, s * 0.3f, cs[4], cs[2])
                Pedacos.voam(p, Grao.SOMBRA, e.x, e.y, 9, r * 1.4f, t, 0.44f, cs, s, alto = 8f)
            }
            Elemento.FISICO -> {
                if (t < 0.05f) Gigantes.estrelao(p, e.x, e.y - 3f, r * 0.7f, 6, s * 0.3f, Paleta.BRANCO, cs[4])
                Gigantes.poeirao(p, e.x, e.y, r * 0.8f, t, 0.36f, Gigantes.POEIRA, s, 6)
                Pedacos.voam(p, Grao.TERRA, e.x, e.y, 7, r * 1.3f, t, 0.36f, cs, s, alto = 3f)
            }
            else -> {
                if (t < 0.08f) Gigantes.estrelao(p, e.x, e.y - 6f, r * 1.1f * (1f - t * 3f), 8, s * 0.3f, Paleta.BRANCO, cs[3])
                feixes(p, e, cs, 5, 18f)
                Pedacos.voam(p, grao(e), e.x, e.y, 9, r * 1.4f, t, 0.44f, cs, s, alto = 7f)
            }
        }
    }

    /** A água que se levanta em volta de onde a coisa caiu, em coroa. */
    private fun coroaDeAgua(p: Pincel, x: Float, y: Float, r: Float, t: Float, cs: IntArray, semente: Int) {
        val k = t / 0.34f
        if (k <= 0f || k >= 1f) return
        val sobe = sin(k * PI.toFloat()).coerceAtLeast(0f).pow(0.7f)
        val n = 11
        for (camada in 0..1) for (i in 0 until n) {
            val b = i * Cinema.VOLTA / n + 0.2f
            val d = r * (0.35f + 0.5f * Cinema.suave(k))
            val alto = (13f + 8f * Cinema.sorte(i, semente)) * sobe
            val bx = x + cos(b) * d
            val by = y + sin(b) * d * ACH
            val tx = bx + cos(b) * 5f * k
            p.traco(bx, by, tx, by - alto, if (camada == 0) 5f else 2.6f, if (camada == 0) 2.2f else 1f, if (camada == 0) cs[2] else cs[4])
            if (camada == 1) p.ponto(tx.roundToInt(), (by - alto).roundToInt(), Paleta.BRANCO)
        }
    }

    /** Um punhado de fumaça nas cores do elemento, que se abre e some. */
    private fun fumaca(p: Pincel, e: ImpactoDaUlt, cs: IntArray, alcance: Float, dura: Float) {
        val k = e.idade / dura
        if (k >= 1f) return
        massa.limpar()
        for (i in 0 until 11) {
            val b = (i + Cinema.sorte(i, 21)) * Cinema.VOLTA / 11f
            val d = alcance * (0.25f + 0.65f * Cinema.suave(k)) * (0.6f + 0.4f * Cinema.sorte(i, 22))
            massa.por(e.x + cos(b) * d, e.y - 8f + sin(b) * d * 0.85f - 8f * k, (3f + alcance * 0.2f * Cinema.sorte(i, 23) + 1.4f) * (if (k < 0.25f) 0.6f + 1.6f * k else 1f - (k - 0.25f) * 1.2f), 0.45f)
        }
        massa.pintar(p, intArrayOf(cs[2], cs[0], cs[0], cs[1], cs[2], cs[3]), alfa = 0.95f - 0.5f * k, volume = 0.45f)
    }

    // ---- O que brota ------------------------------------------------------------------------------------------------------------

    private fun brota(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        if (e.elemento == Elemento.FOGO) {
            anelDeFogo(p, e, cs, atras)
            return
        }
        val fim = if (e.forte) 1f else 0.48f
        val s = semente(e)
        if (atras) {
            val some = 1f - Cinema.fase(e.idade, fim - 0.25f, fim)
            val r = e.raio * Cinema.suave(Cinema.fase(e.idade, 0f, 0.12f))
            if (e.elemento == Elemento.GELO) m.impactos.elipse(p, e.x, e.y, r, r * ACH, Cor.comAlfa(cs[4], (120 * some).toInt()))
            else Gigantes.rachaduras(p, e.x, e.y, e.raio, Cinema.fase(e.idade, 0f, 0.1f), 0.1f, Gigantes.TERRA, s, 8, some)
            ondaNoChao(p, e, cs, 0.28f)
        }
        val jeito = when {
            e.elemento == Elemento.GELO -> ImpactosDaUlt.Broto.CRISTAL
            e.raio < 24f -> ImpactosDaUlt.Broto.RAIZ
            else -> ImpactosDaUlt.Broto.ESPINHO
        }
        m.impactos.brotam(p, e.x, e.y, e.raio, e.idade, fim, cs, s, jeito, if (e.raio < 24f) 7 else (e.raio * 0.34f).toInt(), if (atras) -1 else 1)
    }

    /** A roseira: um anel de ramos com espinhos que se fecha em volta do herói e dá flor. */
    private fun roseira(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val t = e.idade
        val some = Cinema.fase(t, 0.86f, e.duracao)
        if (atras) {
            Gigantes.rachaduras(p, e.x, e.y, e.raio, Cinema.fase(t, 0f, 0.1f), 0.05f, Gigantes.TERRA, 5, 9, 1f - some)
            ondaNoChao(p, e, cs, 0.3f)
        }
        for (volta in 0..1) {
            val n = if (volta == 0) 13 else 9
            val lugares = (0 until n).map { (it + volta * 0.5f) * Cinema.VOLTA / n + 0.1f }.filter { (sin(it) < 0f) == atras }.sortedBy { sin(it) }
            for ((i, b) in lugares.withIndex()) {
                val d = e.raio * (if (volta == 0) 0.94f else 0.6f)
                val nasce = 0.04f + 0.1f * (1f - volta) + 0.02f * (i % 3)
                val k = Cinema.mola(Cinema.fase(t, nasce, nasce + 0.18f)) * (1f - some)
                if (k <= 0.03f) continue
                val x = e.x + cos(b) * d
                val y = e.y + sin(b) * d * ACH
                val alto = 17f + 9f * Cinema.sorte(i, 7 + volta)
                val tomba = (if (i % 2 == 0) 1f else -1f) * (6f + 5f * Cinema.sorte(i, 8))
                Gigantes.espinho(p, x, y, alto, 5f, tomba, k, cs)
                if (t > nasce + 0.16f) Pedacos.rosa(p, x + tomba * k, y - alto * k, if ((i + volta) % 2 == 0) 3 else 2)
            }
        }
    }

    // ---- A luz que sobe ------------------------------------------------------------------------------------------------------------

    /** Riscos de luz que sobem do chão, dentro da área, e se apagam de baixo para cima. */
    private fun feixes(p: Pincel, e: ImpactoDaUlt, cs: IntArray, quantos: Int, alto: Float) {
        val t = e.idade
        for (camada in 0..2) for (i in 0 until quantos) {
            val nasce = 0.05f * Cinema.sorte(i, 41)
            val k = Cinema.suave(Cinema.fase(t, nasce, nasce + 0.09f))
            val some = Cinema.fase(t, nasce + 0.12f, nasce + 0.34f)
            if (k <= 0f || some >= 1f) continue
            val b = (i + 0.5f) * Cinema.VOLTA * 0.618f
            val d = e.raio * 0.8f * sqrt((i + 0.3f) / quantos)
            val x = e.x + cos(b) * d
            val y = e.y + sin(b) * d * ACH
            val h = alto * (0.7f + 0.5f * Cinema.sorte(i, 42)) * k
            val g = (4.4f + 2.4f * Cinema.sorte(i, 43)) * (1f - some)
            p.traco(x, y - h * some, x, y - h, if (camada == 0) g + 2f else if (camada == 1) g else g * 0.4f, if (camada == 0) 1.6f else 0.8f, if (camada == 0) cs[2] else if (camada == 1) cs[3] else Paleta.BRANCO)
        }
    }

    private fun claraoNoChao(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val some = 1f - Cinema.fase(e.idade, 0.1f, if (e.forte) 0.6f else 0.36f)
        val r = e.raio * Cinema.suave(Cinema.fase(e.idade, 0f, 0.09f))
        if (e.elemento == Elemento.TREVAS) p.brilhando(0f) { m.impactos.elipse(p, e.x, e.y, r, r * ACH, Cor.comAlfa(cs[0], (190 * some).toInt())) }
        else m.impactos.elipse(p, e.x, e.y, r, r * ACH, Cor.comAlfa(cs[3], (120 * some).toInt()))
        ondaNoChao(p, e, cs, if (e.forte) 0.36f else 0.26f)
    }

    /** A luz que estoura onde a coisa caiu: a coluna curta no meio, os feixes em volta. A das trevas engole antes de estourar. */
    private fun clarao(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val r = e.raio
        val s = semente(e)
        if (e.elemento == Elemento.TREVAS) {
            val fecha = Cinema.fase(t, 0f, 0.08f)
            if (fecha < 1f) p.brilhando(0f) {
                m.impactos.elipse(p, e.x, e.y - 8f, r * (1f - 0.8f * fecha) + 2f, r * (1f - 0.8f * fecha) * 0.8f + 2f, cs[3])
                m.impactos.elipse(p, e.x, e.y - 8f, r * (1f - 0.8f * fecha), r * (1f - 0.8f * fecha) * 0.8f, Paleta.PRETO)
            } else {
                if (t < 0.16f) Gigantes.estrelao(p, e.x, e.y - 8f, r * 1.05f, 12, 0.4f, cs[4], cs[2])
                Gigantes.explosao(p, e.x, e.y - 2f, r * 0.92f, t - 0.07f, cs, s)
            }
            Pedacos.voam(p, Grao.SOMBRA, e.x, e.y, 15, r * 1.4f, t - 0.08f, 0.6f, cs, s, alto = 9f, tamanho = 1.2f)
            return
        }
        if (e.forte) {
            val meia = min(13f, r * 0.34f) * Cinema.suave(Cinema.fase(t, 0f, 0.06f)) * (1f - Cinema.acelera(Cinema.fase(t, 0.16f, 0.42f)))
            Gigantes.coluna(p, e.x, m.impactos.topo, e.y, meia, t, cs)
        }
        if (t < 0.1f) Gigantes.estrelao(p, e.x, e.y - 7f, min(30f, r) * (1.1f - t * 4f), 8, 0.39f, Paleta.BRANCO, cs[4])
        feixes(p, e, cs, (r * 0.3f).toInt().coerceIn(4, 11), if (e.forte) 40f else 26f)
        Pedacos.voam(p, grao(e), e.x, e.y, if (e.forte) 16 else 9, r * 1.35f, t, if (e.forte) 0.7f else 0.46f, cs, s, alto = 7f)
    }

    /** A concha que se fecha em volta do herói e vira o escudo dele. */
    private fun concha(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val fecha = Cinema.acelera(Cinema.fase(t, 0f, 0.13f))
        val some = 1f - Cinema.fase(t, 0.42f, 0.7f)
        if (some > 0f) Colossos.concha(p, e.x, e.y - 8f, 18f + 5f * (1f - some), 1f - 0.95f * fecha, relogio, cs, 0.86f * some)
        if (t in 0.12f..0.2f) Gigantes.estrelao(p, e.x, e.y - 10f, 26f * (1f - (t - 0.12f) * 8f), 9, 0.2f, Paleta.BRANCO, cs[4])
        coroaDeAgua(p, e.x, e.y, e.raio, t - 0.1f, cs, semente(e))
        Pedacos.voam(p, Grao.GOTA, e.x, e.y, 15, e.raio * 1.2f, t - 0.1f, 0.55f, cs, semente(e), de = 14f)
    }

    /** Os anéis de luz que sobem em volta do corpo de quem se cura. */
    private fun aneisQueSobem(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val dura = if (e.forte) 0.72f else 0.42f
        for (i in 0..2) {
            val k = (e.idade - i * 0.13f) / (dura * 0.62f)
            if (k <= 0f || k >= 1f) continue
            val y = e.y - 1f - 27f * Cinema.suave(k)
            val rx = 13f - 3f * k
            p.metade(e.x, y, 16f, atras) { p.arco(e.x, y, rx, rx * 0.42f, 2.6f, 0f, 9f, Cor.comAlfa(if (i % 2 == 0) cs[4] else cs[3], (255 * (1f - k * k)).toInt())) }
        }
    }

    private fun cura(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        aneisQueSobem(p, e, cs, atras = false)
        val g = grao(e)
        val n = if (e.forte) 20 else 11
        for (i in 0 until n) {
            val nasce = 0.5f * Cinema.sorte(i, 51) * e.duracao
            val k = (e.idade - nasce) / (0.42f + 0.2f * Cinema.sorte(i, 52))
            if (k <= 0f || k >= 1f) continue
            val b = Cinema.sorte(i, 53) * Cinema.VOLTA
            val d = e.raio * 0.85f * sqrt(Cinema.sorte(i, 54))
            Pedacos.um(p, if (g == Grao.GOTA) Grao.BOLHA else g, e.x + cos(b) * d + sin(k * 6f + i) * 2f, e.y + sin(b) * d * ACH - 34f * k, 0f, -1f, k, i, cs)
        }
    }

    // ---- O que some, o que morde ----------------------------------------------------------------------------------------------------

    /** O herói sumiu daqui, ou apareceu aqui: a fumaça do elemento e um risco em pé que se fecha. */
    private fun sumico(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val k = t / 0.14f
        if (e.elemento == Elemento.LUZ || e.elemento == Elemento.LUA || e.elemento == Elemento.GELO) {
            if (k < 1f) {
                p.traco(e.x, e.y + 2f, e.x, e.y - 30f, 9f * (1f - k), 5f * (1f - k), cs[3])
                p.traco(e.x, e.y + 1f, e.x, e.y - 28f, 4f * (1f - k), 2f * (1f - k), Paleta.BRANCO)
            }
            Pedacos.voam(p, grao(e), e.x, e.y, 11, 20f, t, 0.44f, cs, semente(e), alto = 11f)
        } else {
            val tons = when (e.elemento) {
                Elemento.FISICO -> FUMACA_CINZA
                Elemento.AREIA -> intArrayOf(cs[1], cs[2], cs[3], cs[3], cs[4])
                else -> cs
            }
            fumaca(p, e, tons, 14f, 0.36f)
            Pedacos.voam(p, if (e.elemento == Elemento.FISICO) Grao.ACO else grao(e), e.x, e.y, 9, 22f, t, 0.4f, cs, semente(e), alto = 10f)
        }
    }

    /** A boca do dragão que se fecha no alvo: os dentes nascem em volta dele, no chão e no alto. */
    private fun boca(p: Pincel, e: ImpactoDaUlt, cs: IntArray, atras: Boolean) {
        val t = e.idade
        val nasce = Cinema.suave(Cinema.fase(t, 0f, 0.05f))
        val fecha = Cinema.acelera(Cinema.fase(t, 0.03f, 0.1f))
        val some = Cinema.fase(t, 0.42f, 0.7f)
        if (some >= 1f) return
        val treme = if (t in 0.1f..0.3f) sin(t * 80f) * 1.6f else 0f
        val n = 11
        for ((cima, y0) in listOf(true to e.y - 40f + 15f * fecha, false to e.y + 5f - 3f * fecha)) {
            val lugares = (0 until n).map { it * Cinema.VOLTA / n + 0.15f }.filter { (sin(it) < 0f) == atras }.sortedBy { sin(it) }
            for ((i, b) in lugares.withIndex()) {
                val r = e.raio * 0.82f
                val x = e.x + cos(b) * r + treme
                val y = y0 + sin(b) * r * 0.42f
                val alto = (17f + 5f * Cinema.sorte(i, 3)) * nasce * (1f - some)
                val tx = x - cos(b) * r * 0.42f * fecha
                val ty = y + (if (cima) alto else -alto)
                p.traco(x, y, tx, ty, 9f * nasce, 1.4f, cs[1])
                p.traco(x, y, tx, ty, 6.6f * nasce, 0.8f, cs[3])
                p.traco(x - 1f, y, tx - 0.5f, ty, 2.8f * nasce, 0.6f, Paleta.BRANCO)
            }
            // A gengiva que segura os dentes.
            p.metade(e.x + treme, y0, e.raio, atras) { p.arco(e.x + treme, y0, e.raio * 0.9f, e.raio * 0.9f * 0.42f, 5f * (1f - some), 0f, 9f, cs[1]) }
        }
        if (!atras && t in 0.09f..0.16f) Gigantes.estrelao(p, e.x, e.y - 12f, 24f * (1f - (t - 0.09f) * 7f), 9, 0.4f, Paleta.BRANCO, cs[4])
    }

    /** A armadilha que se fechou no pé de quem pisou: a metade de trás ou a da frente. */
    private fun mandibula(p: Pincel, e: ImpactoDaUlt, frente: Boolean) {
        val fecha = Cinema.acelera(Cinema.fase(e.idade, 0f, 0.06f))
        val treme = if (e.idade in 0.06f..0.22f) sin(e.idade * 90f) else 0f
        Colossos.mandibula(p, e.x + treme, e.y, 11f, fecha * 0.86f, frente, m.ferro)
    }

    private fun mordida(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val y = e.y - 9f
        if (e.elemento == Elemento.FISICO) {
            mandibula(p, e, frente = true)
        } else {
            // Uma boca de luz, de lado: a mandíbula de cima desce, a de baixo sobe.
            val fecha = Cinema.acelera(Cinema.fase(t, 0f, 0.07f))
            val some = 1f - Cinema.fase(t, 0.2f, 0.38f)
            val r = max(13f, e.raio)
            if (some > 0f) for (l in -1..1 step 2) {
                val base = y + l * (3f + (r * 0.9f) * (1f - fecha))
                p.arco(e.x, base + l * 6f, r, r * 0.72f, 4f * some, if (l > 0) PI.toFloat() / 2f else -PI.toFloat() / 2f, 1.35f, cs[2])
                for (i in -2..2) {
                    val x = e.x + i * r * 0.36f
                    val pe = base + l * (7f - i * i * 0.9f)
                    p.traco(x, pe, x, pe - l * 11f, 6f * some, 1f, cs[1])
                    p.traco(x, pe, x, pe - l * 10f, 4f * some, 0.7f, cs[4])
                    p.traco(x - 0.5f, pe, x - 0.3f, pe - l * 8f, 1.6f * some, 0.6f, Paleta.BRANCO)
                }
            }
        }
        if (t in 0.05f..0.12f) Gigantes.estrelao(p, e.x, y, 13f, 7, 0.4f, Paleta.BRANCO, cs[4])
        Pedacos.voam(p, grao(e), e.x, e.y, 8, 20f, t - 0.05f, 0.4f, cs, semente(e), alto = 10f)
    }

    companion object {
        const val ACH = 0.7f
        private const val GRAU = (PI / 180.0).toFloat()

        /** Daqui para cima a abertura é a volta inteira. */
        private const val CHEIO = 6.2f

        /** O ângulo do chão visto na tela, que é achatada. */
        fun naTela(a: Float): Float = atan2(sin(a) * ACH, cos(a))

        /** As camadas do facho: a parte da abertura, a cor e a opacidade. */
        private val FACHO_EM_TONS = listOf(Triple(1f, 2, 92f), Triple(0.72f, 3, 120f), Triple(0.38f, 4, 170f))

        private val FUMACA = intArrayOf(Cor.rgb(0x4A4450), Cor.rgb(0x7A7480), Cor.rgb(0xA8A2AC), Cor.rgb(0xD0CCD2), Cor.rgb(0xF0EEF0))
        private val FUMACA_CINZA = intArrayOf(Cor.rgb(0x3A3642), Cor.rgb(0x5C5866), Cor.rgb(0x8A8694), Cor.rgb(0xB8B4C0), Cor.rgb(0xE8E6EC))
        private val POEIRA_DE_PALHA = intArrayOf(Cor.rgb(0x8A6A2C), Cor.rgb(0xB08C44), Cor.rgb(0xD0AE64), Cor.rgb(0xE8CC8A), Cor.rgb(0xF8E8B8))
    }
}
