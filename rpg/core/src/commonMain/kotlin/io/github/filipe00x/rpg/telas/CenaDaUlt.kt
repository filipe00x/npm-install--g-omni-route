package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.peca
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.UltsDoHeroi
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A cena de uma ult, no mundo: o que a arma **chama** no fim da carga (a lua, o dragão, a muralha de água), atrás do
 * herói, e o que acontece em volta do golpe depois do disparo, além das peças ([PecasDaUlt]) e dos impactos
 * ([ImpactosDaUlt]), que já se desenham sozinhos.
 *
 * Cada arma tem a sua, em [cenaDa]. Os desenhos recebem o tempo, e nada mais: `atras` e `naFrente`, os pés do herói, o
 * quanto a invocação já chegou (0 a 1) e os segundos dela; `chao`, `porCima` e `luzes`, os segundos desde o disparo.
 */
internal class CenaDaUlt(val m: MesaDaUlt) {
    val u: UltsDoHeroi get() = m.u
    val h: Lutador get() = m.h
    val cs: IntArray get() = m.cores
    val v: VistaDaUlt get() = m.vista
    val arma: Arma get() = u.arma
    val lado: Float get() = m.lado
    val relogio: Float get() = m.relogio

    /** As peças da ult que estão no mundo; as das habilidades não mexem com a cena. */
    val pecas get() = u.pecas.filter { !it.visual.daHabilidade }

    /** Segundos que o mundo leva para clarear depois do disparo, e o quanto ele fica escuro (0 a 1). */
    var dura = 1.1f
    var fundo = 0.58f

    /** O quanto a câmera olha adiante do herói, na mira, em pixels do mapa (negativo: a coisa gigante está atrás dele). */
    var adiante = 18f

    /** O quanto as duas metades da tela escorregam uma da outra, em pixels do mapa, [t] segundos depois do disparo. */
    var racha: ((Float) -> Float)? = null

    private var noComeco: (() -> Unit)? = null
    private var doAtras: ((Pincel, Float, Float, Float, Float) -> Unit)? = null
    private var daFrente: ((Pincel, Float, Float, Float, Float) -> Unit)? = null
    private var doChao: ((Pincel, Float) -> Unit)? = null
    private var deCima: ((Pincel, Float) -> Unit)? = null
    private var dasLuzes: ((CamadaDeLuz, Float) -> Unit)? = null

    fun comeca(d: () -> Unit) { noComeco = d }
    fun atras(d: (Pincel, Float, Float, Float, Float) -> Unit) { doAtras = d }
    fun naFrente(d: (Pincel, Float, Float, Float, Float) -> Unit) { daFrente = d }
    fun chao(d: (Pincel, Float) -> Unit) { doChao = d }
    fun porCima(d: (Pincel, Float) -> Unit) { deCima = d }
    fun luzes(d: (CamadaDeLuz, Float) -> Unit) { dasLuzes = d }

    // ---- Quem chama a cena ---------------------------------------------------------------------------------

    fun comecou() { noComeco?.invoke() }
    fun desenharAtras(p: Pincel, x: Float, y: Float, k: Float, t: Float) { doAtras?.invoke(p, x, y, k, t) }
    fun desenharNaFrente(p: Pincel, x: Float, y: Float, k: Float, t: Float) { daFrente?.invoke(p, x, y, k, t) }
    fun desenharChao(p: Pincel, t: Float) { doChao?.invoke(p, t) }
    fun desenharPorCima(p: Pincel, t: Float) { deCima?.invoke(p, t) }
    fun acender(l: CamadaDeLuz, t: Float) { dasLuzes?.invoke(l, t) }

    /** O quanto o mundo está escuro [t] segundos depois do disparo. */
    fun escuro(t: Float): Float = if (t < 0f) 0f else fundo * (1f - Cinema.macio(Cinema.fase(t, dura * 0.45f, dura)))

    // ---- O que as cenas usam -------------------------------------------------------------------------------

    /** O bote antes do golpe: de 0 a 1 nos últimos instantes da carga. */
    val puxa: Float get() = if (u.carregando) 1f - (u.falta / PUXA).coerceIn(0f, 1f) else 1f

    /** O ângulo da mira como a tela mostra (o chão é achatado). */
    val naTela: Float get() = atan2(sin(u.angulo) * ACH, cos(u.angulo))

    /** O impacto principal desta ult com o jeito [v], se ainda está na tela. */
    fun impacto(v: Visual): ImpactoDaUlt? {
        for (e in m.batalha.efeitos) if (e is ImpactoDaUlt && e.forte && e.visual == v) return e
        return null
    }

    /** Um ponto entre [x] e o meio da vista: o que é gigante não pode ficar cortado pela beira. */
    fun paraOMeio(x: Float, quanto: Float = 0.35f): Float = x + (v.cx - x) * quanto

    /** O círculo de runas nos pés, que se escreve enquanto a invocação chega. */
    fun runas(p: Pincel, x: Float, y: Float, k: Float, t: Float, raio: Float = 38f, pontas: Int = 6) =
        Cinema.circulo(p, x.roundToInt(), y.roundToInt(), raio, ACH, t * 2.4f, k, cs[4], cs[3], pontas)

    /** Os fachos de luz que giram atrás de tudo. */
    fun fachos(p: Pincel, x: Float, y: Float, k: Float, t: Float, raio: Float = 96f, n: Int = 14, cor: Int = cs[2], alfa: Int = 125) =
        Colossos.fachos(p, x, y, 6f, raio * Cinema.suave(k), n, t * 0.5f, Cor.comAlfa(cor, (alfa * k).toInt()))

    /**
     * A arma gigante atrás do herói: brota da mão dele e se ergue, no [angulo] (0: em pé). Nos últimos instantes da carga ela
     * vai para o ângulo [vai], de onde o golpe sai.
     */
    fun erguida(p: Pincel, x: Float, y: Float, k: Float, angulo: Float = 0f, vai: Float = angulo, escala: Float = 1f) {
        if (k <= 0f) return
        val a = angulo + (vai - angulo) * Cinema.macio(puxa)
        // O cabo comprido encosta no chão, em vez de atravessar a terra.
        val sobe = max(6f, Gigantes.cabo(arma) * escala * cos(a) - 3f)
        Gigantes.arma(p, arma, cs, x, y - sobe + 26f * (1f - Cinema.suave(k)), a, escala * Cinema.mola(k), lado > 0f, min(1f, k * 1.8f))
    }

    /** O arco (ou a besta) gigante, apontado para a mira, com o meio em ([x], [y]). */
    fun apontada(p: Pincel, x: Float, y: Float, k: Float, escala: Float = 1f, angulo: Float = naTela) {
        if (k <= 0f) return
        val direita = cos(angulo) >= 0f
        Gigantes.arma(p, arma, cs, x, y, if (direita) angulo else angulo - PI.toFloat(), escala * Cinema.mola(k), direita, min(1f, k * 1.8f))
    }

    /** A arma gigante de ponta para baixo sobre ([x], [y]), com a ponta [altura] px acima do chão. */
    fun paraBaixo(p: Pincel, x: Float, y: Float, altura: Float, escala: Float = 1f, alfa: Float = 1f) {
        val ate = Gigantes.alcance(arma) * escala
        Gigantes.arma(p, arma, cs, x, y - altura - ate, PI.toFloat(), escala, false, alfa)
    }

    /** A lua cheia atrás do herói. */
    fun lua(p: Pincel, x: Float, y: Float, k: Float, r: Float = 46f, alto: Float = 50f) {
        if (k <= 0.02f) return
        Gigantes.lua(p, paraOMeio(x), y - alto + 30f * (1f - Cinema.suave(k)), r * (0.6f + 0.4f * Cinema.suave(k)), cs, 1f, k)
    }

    /** As nuvens de tempestade que fecham no alto da vista, com os relâmpagos por dentro. */
    fun nuvens(p: Pincel, k: Float, t: Float, raios: Boolean = true) {
        if (k <= 0.02f) return
        Gigantes.nuvem(p, v.cx, v.y0 + 16f, v.largura * 1.05f, t, k, Gigantes.TEMPESTADE, 3)
        val q = (t * 14f).toInt()
        if (raios && Cinema.sorte(q, 71) < 0.45f * k) {
            val x = v.x0 + v.largura * (0.15f + 0.7f * Cinema.sorte(q, 72))
            Gigantes.raio(p, x - 20f, v.y0 + 14f, x + 24f, v.y0 + 34f, 1.8f, q, cs, 2)
        }
    }

    /** O alto da vista tingido de [cor], em faixas cada vez mais fracas. */
    fun ceu(p: Pincel, cor: Int, k: Float, alto: Float = 0.75f) {
        if (k <= 0.02f) return
        val n = 9
        val passo = v.altura * alto / n
        for (i in 0 until n) {
            val a = (130f * k * (1f - i / n.toFloat())).toInt()
            p.retangulo(v.x0.toInt(), (v.y0 + i * passo).toInt(), v.largura.toInt() + 1, (v.y0 + (i + 1) * passo).toInt() - (v.y0 + i * passo).toInt(), Cor.comAlfa(cor, a))
        }
    }

    /** O espírito de um desenho do jogo: três vezes maior, nas cores da ult, com o pé em ([x], [y]). */
    fun espirito(p: Pincel, de: Any, s: Sprite, x: Float, y: Float, escala: Float, alfa: Float = 1f) {
        if (escala < 0.05f || alfa <= 0.02f) return
        val g = Gigantes.espectroDe(de, s, cs)
        p.peca(g, g.largura / 2f, g.altura - 2f, x, y, 0f, escala, escala, false, alfa)
    }

    /** As pétalas, folhas ou penas que sobem girando em volta de ([x], [y]). */
    fun sobem(p: Pincel, x: Float, y: Float, raio: Float, alto: Float, t: Float, k: Float, quantas: Int = 18, desenho: (Float, Float, Float, Int) -> Unit) {
        for (i in 0 until (quantas * k).toInt()) {
            val s = (t * (0.45f + 0.35f * Cinema.sorte(i, 91)) + Cinema.sorte(i, 92)) % 1f
            val a = Cinema.sorte(i, 93) * Cinema.VOLTA + t * 2.2f + s * 2f
            val d = raio * (0.45f + 0.55f * Cinema.sorte(i, 94)) * (0.6f + 0.6f * s)
            desenho(x + cos(a) * d, y - s * alto + sin(a) * d * 0.35f, a + s * 6f, i)
        }
    }

    /** Uma folha (ou pétala) de dois tons. */
    fun folha(p: Pincel, x: Float, y: Float, giro: Float, tamanho: Float, clara: Int, escura: Int) {
        val c = cos(giro) * tamanho
        val s = sin(giro) * tamanho * 0.7f
        with(Gigantes) {
            p.traco(x - c, y - s, x, y, 0.8f, tamanho * 0.9f, escura)
            p.traco(x, y, x + c, y + s, tamanho * 0.9f, 0.8f, clara)
        }
    }

    /** As estrelas miúdas que piscam no alto da vista. */
    fun estrelas(p: Pincel, k: Float, t: Float, quantas: Int = 34, alto: Float = 0.7f) {
        for (i in 0 until (quantas * k).toInt()) {
            val pisca = sin(t * (4f + 5f * Cinema.sorte(i, 62)) + i)
            if (pisca < -0.3f) continue
            Cinema.estrela(
                p, (v.x0 + v.largura * Cinema.sorte(i, 63)).roundToInt(), (v.y0 + v.altura * alto * Cinema.sorte(i, 64)).roundToInt(),
                if (pisca > 0.6f) 1 + i % 3 else i % 2, cs[4], if (i % 3 == 0) cs[4] else Paleta.BRANCO,
            )
        }
    }

    companion object {
        const val ACH = 0.7f

        /** Os últimos segundos da carga, em que a arma gigante arma o bote. */
        const val PUXA = 0.16f

        /** Segundos que a invocação leva para chegar inteira. */
        const val CHEGA = 0.36f
    }
}
