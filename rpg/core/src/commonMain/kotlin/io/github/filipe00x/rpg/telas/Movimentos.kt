package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.combate.Terceiro
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Um movimento do corpo da luta: as poses-chave e o quadro (de 1/30 s) de cada uma. Entre duas chaves, o corpo passa de
 * uma para a outra. O preparo é curto e exagerado, o golpe sai em 1 ou 2 quadros, e a pose do fim fica: é ela que se vê.
 */
class Movimento internal constructor(private vararg val chaves: Pair<Number, PoseDaLuta>) {
    /** Quantos quadros ele dura. */
    val quadros: Float get() = chaves.last().first.toFloat()

    fun em(quadro: Float): PoseDaLuta {
        for (i in 1 until chaves.size) {
            val fim = chaves[i].first.toFloat()
            if (quadro >= fim) continue
            val inicio = chaves[i - 1].first.toFloat()
            return chaves[i - 1].second.ate(chaves[i].second, ((quadro - inicio) / (fim - inicio)).coerceIn(0f, 1f))
        }
        return chaves.last().second
    }
}

/**
 * Como o herói se mexe na luta: a guarda, a corrida e os golpes de cada família de arma, a esquiva, a dor, a poção, a
 * ult, a vitória. Cada família tem três golpes diferentes, um emendado no outro: o fim de um é o começo do seguinte.
 */
object Movimentos {
    // ---- A guarda ----------------------------------------------------------------------------

    /** A guarda de cada família: os joelhos dobrados e a arma pronta. */
    fun guarda(f: FamiliaDeArma): PoseDaLuta = when (f) {
        FamiliaDeArma.ESPADA -> P(9f, 6f, 32f, outraX = 2f, outraY = 10f)
        FamiliaDeArma.LANCA -> P(2f, 8f, 66f)
        FamiliaDeArma.FORCADO -> P(3f, 7f, 58f)
        FamiliaDeArma.MACHADO -> P(6f, 5f, -34f)
        FamiliaDeArma.MARTELO -> P(3f, 4f, -34f, outraX = 9f, outraY = 5f)
        FamiliaDeArma.ADAGAS -> P(9f, 5f, 58f, outraX = 11f, outraY = 5f, outra = 75f, inclina = 8f, desce = 3.2f)
        FamiliaDeArma.ARCO -> P(3f, 9f, 14f, outraX = 9f, outraY = 7f)
        FamiliaDeArma.BESTA -> P(8f, 5f, 98f, outraX = 12f, outraY = 5f)
        FamiliaDeArma.CAJADO -> P(9f, 5f, 8f)
        FamiliaDeArma.CETRO -> P(9f, 5f, 20f, outraX = 2f, outraY = 10f)
        FamiliaDeArma.GRIMORIO -> P(9f, 4f, 0f, outraX = 3f, outraY = 9f)
    }

    /** Uma pose de luta: os joelhos um pouco dobrados e os pés afastados. */
    @Suppress("FunctionName")
    private fun P(
        maoX: Float, maoY: Float, arma: Float, outraX: Float = 4f, outraY: Float = 9f, outra: Float = 0f,
        inclina: Float = 4f, desce: Float = 1.6f, peF: Float = 2.4f, peT: Float = -3.2f, capa: Float = 8f,
    ) = PoseDaLuta(maoX, maoY, arma, outraX, outraY, outra, inclina, desce, peF, peT, capa = capa)

    /** A guarda respirando no instante [t]: o corpo sobe e desce um pouco, e a capa ondula. */
    fun parado(f: FamiliaDeArma, t: Float): PoseDaLuta {
        val g = guarda(f)
        val k = sin(t * 4.4f)
        return g.copy(desce = g.desce + 0.8f + 0.8f * k, maoY = g.maoY + 0.6f * k, arma = g.arma + 2f * k, onda = t * 3.4f)
    }

    /** Sem fôlego (pouca vida): curvado, com a arma baixa, ofegando. */
    fun cansado(f: FamiliaDeArma, t: Float): PoseDaLuta {
        val g = guarda(f)
        val k = sin(t * 8f)
        return g.copy(inclina = 15f + 3f * k, desce = 4.8f + k, maoY = g.maoY + 3f, maoX = g.maoX - 1f, arma = g.arma + if (abs(g.arma) < 40f) 14f else 8f, onda = t * 3f)
    }

    /**
     * A corrida: [fase] em radianos (uma volta são dois passos); [paraTras], ele recua sem dar as costas ao alvo.
     */
    fun correndo(f: FamiliaDeArma, fase: Float, paraTras: Boolean): PoseDaLuta {
        val g = guarda(f)
        val s = if (paraTras) -1f else 1f
        fun pe(a: Float) = cos(a) * 8f
        fun sobe(a: Float) = max(0f, -sin(a) * s) * 4.6f
        val balanco = sin(fase)
        return g.copy(
            maoX = g.maoX + 1.6f * balanco, maoY = g.maoY - 0.8f * abs(balanco), arma = g.arma + 5f * balanco,
            outraX = g.outraX - 2.4f * balanco,
            inclina = if (paraTras) -5f else 13f, desce = 1.2f + 1.6f * abs(cos(fase)),
            peF = pe(fase), peT = pe(fase + PI.toFloat()), sobeF = sobe(fase), sobeT = sobe(fase + PI.toFloat()),
            capa = if (paraTras) 6f else 52f, onda = fase * 1.6f,
        )
    }

    /** O rolamento da esquiva, de 0 a 1: encolhe, dá a volta inteira e levanta. */
    fun esquivando(f: FamiliaDeArma, k: Float, paraTras: Boolean): PoseDaLuta {
        val g = guarda(f)
        val volta = Cinema.suave(k) * 360f
        val encolhe = sin(k * PI.toFloat())
        return g.copy(
            maoX = 7f, maoY = 6f, arma = if (f == FamiliaDeArma.BESTA) 90f else 25f, outraX = 8f, outraY = 6f, inclina = 6f + 14f * encolhe,
            desce = 2f + 7f * encolhe, peF = 1f + 2f * encolhe, peT = -1f, sobeF = 3f * encolhe, sobeT = 3f * encolhe,
            capa = 20f, gira = if (paraTras) -volta else volta, pulo = 4f * encolhe,
        )
    }

    /** O tranco de quem apanhou, de 0 (agora) a 1. */
    fun apanhando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val dor = P(
            g.maoX - 6f, g.maoY + 3f, g.arma + 30f, g.outraX - 5f, g.outraY + 1f, g.outra,
            inclina = -20f, desce = 3.2f, peF = 6f, peT = -4f, capa = -16f,
        ).copy(cabeca = -2f, sobeF = 2f, avanca = -2f)
        return dor.ate(g, Cinema.suave(((k - 0.4f) / 0.6f).coerceIn(0f, 1f)))
    }

    /** Bebendo a poção, de 0 a 1: a outra mão leva o frasco à boca e a cabeça vai para trás. */
    fun bebendo(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val gole = g.copy(
            maoX = 2f, maoY = 11f, arma = if (f == FamiliaDeArma.BESTA) 120f else if (g.arma > 40f) 120f else 150f, outraX = 9f, outraY = -5f,
            inclina = -9f, cabeca = -1.6f, desce = 1.6f, aberto = 0f, livre = true,
        )
        return g.ate(gole, Cinema.suave((k * 5f).coerceIn(0f, 1f))).ate(g, Cinema.suave(((k - 0.85f) * 6f).coerceIn(0f, 1f)))
    }

    /** O salto da entrada, de 0 a 1: no ar com as pernas encolhidas, e cai agachado. */
    fun entrando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val noAr = g.copy(
            maoX = 0f, maoY = -9f, arma = if (f == FamiliaDeArma.BESTA) 60f else -40f, inclina = 10f, desce = 0f, peF = 6f, peT = -6f, sobeF = 5f, sobeT = 2.5f, capa = 65f, onda = k * 9f,
        )
        val pouso = g.copy(inclina = 18f, desce = 8f, peF = 8f, peT = -7f, capa = 40f)
        return if (k < 0.8f) g.ate(noAr, (k * 5f).coerceIn(0f, 1f)) else noAr.ate(pouso, (k - 0.8f) * 5f)
    }

    /** A vitória: a arma no alto, um pulinho e a capa ao vento. */
    fun vitoria(f: FamiliaDeArma, t: Float): PoseDaLuta {
        val g = guarda(f)
        val alto = when (f) {
            FamiliaDeArma.ARCO -> g.copy(outraX = 7f, outraY = -13f, arma = 0f, maoX = 1f, maoY = 10f)
            FamiliaDeArma.BESTA -> g.copy(maoX = 5f, maoY = -12f, arma = 10f, outraX = 1f, outraY = 10f)
            FamiliaDeArma.GRIMORIO -> g.copy(maoX = 7f, maoY = -8f, outraX = 1f, outraY = 10f)
            FamiliaDeArma.MARTELO -> g.copy(maoX = 5f, maoY = -14f, arma = 4f, outraX = 8f, outraY = 6f)
            FamiliaDeArma.ADAGAS -> g.copy(maoX = 5f, maoY = -13f, arma = 10f, outraX = 8f, outraY = -10f, outra = 30f)
            else -> g.copy(maoX = 5f, maoY = -14f, arma = 6f)
        }.copy(inclina = -4f, desce = 0f, peF = 3f, peT = -3f, capa = 26f, onda = t * 7f)
        val salto = if (t < 0.5f) max(0f, sin(t * 2f * PI.toFloat())) * 7f else 0f
        return g.ate(alto, Cinema.mola((t * 4f).coerceIn(0f, 1f)).coerceIn(0f, 1f)).copy(pulo = salto, onda = t * 7f)
    }

    /** A queda: ajoelha, larga a arma do lado e cai de lado, de 0 a 1. */
    fun caindo(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val joelhos = g.copy(inclina = 22f, desce = 9f, maoX = 5f, maoY = 11f, arma = 120f, outraX = 3f, outraY = 11f, peF = 3f, peT = -5f, cabeca = 2f)
        return if (k < 0.5f) g.ate(joelhos, Cinema.suave(k * 2f)) else joelhos.copy(gira = 84f * Cinema.acelera((k - 0.5f) * 2f))
    }

    // ---- Os golpes normais -------------------------------------------------------------------

    /** O movimento do golpe [posicao] (1 a 3) do ataque [a]. */
    fun golpe(a: AtaqueDaArma, posicao: Int): Movimento {
        val g = guarda(a.familia)
        val t = if (posicao == 3) a.terceiro else null
        return when (a.familia) {
            FamiliaDeArma.ESPADA -> when {
                a.forma == FormaDoAtaque.LINHA || t == Terceiro.ESTOCADA_DUPLA -> estocadaDaEspada(g, posicao)
                else -> espada(g, posicao)
            }
            FamiliaDeArma.LANCA -> if (a.forma == FormaDoAtaque.ARCO || t == Terceiro.CEIFA) ceifa(g, posicao) else lanca(g, posicao, 18f)
            FamiliaDeArma.FORCADO -> if (posicao == 3) revirada(g) else lanca(g, posicao, 16f)
            FamiliaDeArma.MACHADO -> if (t == Terceiro.ARREMESSO) arremesso(g) else machado(g, posicao)
            FamiliaDeArma.MARTELO -> martelo(g, posicao)
            FamiliaDeArma.ADAGAS -> adagas(g, posicao)
            FamiliaDeArma.ARCO -> arco(g, posicao)
            FamiliaDeArma.BESTA -> besta(g, posicao)
            FamiliaDeArma.CAJADO -> if (a.forma == FormaDoAtaque.SOPRO) sopro(g) else cajado(g, posicao)
            FamiliaDeArma.CETRO -> cetro(g, posicao)
            FamiliaDeArma.GRIMORIO -> grimorio(g, posicao)
        }
    }

    private fun espada(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -1f, maoY = -11f, arma = -50f, inclina = -7f, desce = 0.8f, peF = 0f, peT = -4f, capa = 4f)
        val baixo = g.copy(maoX = 1f, maoY = 12f, arma = 190f, inclina = 14f, desce = 5f, peF = 6f, peT = -5f, capa = 20f)
        val atras = g.copy(maoX = -5f, maoY = 5f, arma = -98f, inclina = -3f, desce = 4f, peF = 1f, peT = -5f)
        return when (n) {
            // De cima para baixo, em diagonal, com um passo.
            1 -> Movimento(
                0 to alto, 1.6f to alto.copy(maoX = -4f, maoY = -12f, arma = -80f, inclina = -11f),
                2 to alto.copy(maoX = 8f, maoY = -9f, arma = 15f, inclina = 4f, peF = 5f, sobeF = 3f),
                3 to g.copy(maoX = 13f, maoY = 3f, arma = 100f, inclina = 16f, desce = 3.2f, peF = 8f, peT = -6f, capa = 42f, avanca = 2f),
                4 to g.copy(maoX = 9f, maoY = 10f, arma = 146f, inclina = 19f, desce = 5f, peF = 9f, peT = -7f, capa = 50f, onda = 1.5f, avanca = 2f),
                8 to g.copy(maoX = 8f, maoY = 11f, arma = 154f, inclina = 18f, desce = 5f, peF = 9f, peT = -7f, capa = 30f, onda = 3f, avanca = 2f),
                13 to baixo,
            )
            // De baixo para cima, abrindo o peito.
            2 -> Movimento(
                0 to baixo, 1.6f to baixo.copy(maoX = -3f, maoY = 11f, arma = 216f, inclina = 11f, desce = 5.6f),
                2 to baixo.copy(maoX = 7f, maoY = 10f, arma = 150f),
                3 to g.copy(maoX = 13f, maoY = 0f, arma = 78f, inclina = 6f, desce = 1.6f, peF = 9f, peT = -6f, capa = 38f, avanca = 2f),
                4 to g.copy(maoX = 9f, maoY = -10f, arma = 16f, inclina = -4f, desce = 0f, peF = 8f, peT = -6f, capa = 24f, onda = 1.5f, estica = 0.04f, avanca = 2f),
                8 to g.copy(maoX = 6f, maoY = -13f, arma = -14f, inclina = -7f, desce = 0f, peF = 8f, peT = -6f, capa = 10f, onda = 3f, avanca = 1f),
                13 to atras,
            )
            // O giro: a volta inteira com a lâmina deitada, e a pose baixa.
            else -> Movimento(
                0 to atras, 1.5f to atras.copy(maoX = -7f, maoY = 6f, arma = -112f, desce = 5.6f),
                2 to g.copy(maoX = 11f, maoY = 5f, arma = 88f, desce = 4f, inclina = 4f, volta = 50f, capa = 50f),
                6 to g.copy(maoX = 13f, maoY = 4f, arma = 92f, desce = 4f, inclina = 8f, volta = 360f, capa = 70f, avanca = 2f),
                7 to g.copy(maoX = 10f, maoY = 9f, arma = 128f, inclina = 22f, desce = 6.4f, peF = 11f, peT = -8f, capa = 58f, onda = 1f, volta = 360f, avanca = 3f),
                11 to g.copy(maoX = 9f, maoY = 10f, arma = 134f, inclina = 22f, desce = 6.4f, peF = 11f, peT = -8f, capa = 28f, onda = 3f, volta = 360f, avanca = 3f),
                14 to alto.copy(volta = 360f),
            )
        }
    }

    /** A rapieira: estocadas retas, com o braço de trás no ar; a 3ª são duas seguidas. */
    private fun estocadaDaEspada(g: PoseDaLuta, n: Int): Movimento {
        val recua = g.copy(maoX = -4f, maoY = 1f, arma = 88f, outraX = -6f, outraY = -4f, inclina = -5f, desce = 1.6f, peF = 0f, peT = -5f)
        val vai = g.copy(maoX = 14f, maoY = 0f, arma = 91f, outraX = -8f, outraY = -6f, inclina = 17f, desce = 4f, peF = 11f, peT = -8f, capa = 45f, avanca = 3f)
        return when (n) {
            1 -> Movimento(0 to recua, 2 to recua.copy(maoX = -6f), 3 to vai, 7 to vai.copy(onda = 2f, capa = 25f), 13 to recua.copy(maoY = -5f, arma = 98f))
            2 -> Movimento(
                0 to recua.copy(maoY = -5f, arma = 98f), 2 to recua.copy(maoX = -6f, maoY = -6f, arma = 100f),
                3 to vai.copy(maoY = -3f, arma = 97f), 7 to vai.copy(maoY = -3f, arma = 97f, onda = 2f, capa = 25f), 13 to recua,
            )
            else -> Movimento(
                0 to recua, 1.5f to recua.copy(maoX = -7f, inclina = -9f), 2.5f to vai, 3.5f to vai.copy(onda = 1f),
                4.6f to recua.copy(peF = 6f, inclina = 4f), 6 to vai.copy(maoX = 15f, inclina = 24f, desce = 6.4f, peF = 14f, peT = -11f, capa = 65f, avanca = 5f),
                11 to vai.copy(inclina = 22f, desce = 6f, peF = 14f, peT = -11f, capa = 35f, onda = 3f, avanca = 4f), 14 to recua,
            )
        }
    }

    /** A lança (e o forcado): a estocada do quadril, a de cima do ombro e a longa, com o corpo esticado. */
    private fun lanca(g: PoseDaLuta, n: Int, fim: Float): Movimento {
        val baixa = g.copy(maoX = -6f, maoY = 7f, arma = 84f, inclina = -6f, desce = 2.4f, peF = 0f, peT = -6f)
        val alta = g.copy(maoX = -3f, maoY = -7f, arma = 104f, inclina = -4f, desce = 0.8f, peF = 1f, peT = -5f)
        val vai = g.copy(maoX = 12f, maoY = 4f, arma = 90f, inclina = 18f, desce = 4f, peF = 10f, peT = -8f, capa = 45f, avanca = 3f)
        return when (n) {
            1 -> Movimento(0 to baixa, 1.8f to baixa.copy(maoX = -10f, maoY = 6f, arma = 87f, inclina = -10f), 3 to vai, 6 to vai.copy(maoX = 13f, onda = 1.5f), 11 to g.copy(onda = 3f), fim to alta)
            2 -> Movimento(
                0 to alta, 1.8f to alta.copy(maoX = -7f, maoY = -9f, inclina = -9f), 3 to vai.copy(maoY = -2f, arma = 100f, inclina = 20f),
                6 to vai.copy(maoY = -1f, arma = 101f, inclina = 20f, onda = 1.5f), 11 to g.copy(onda = 3f), fim to baixa.copy(maoX = -9f, inclina = -10f, desce = 4.8f),
            )
            else -> Movimento(
                0 to baixa.copy(maoX = -9f, inclina = -10f, desce = 4.8f), 1.8f to baixa.copy(maoX = -12f, inclina = -13f, desce = 6.4f, peF = -2f, peT = -8f),
                3 to vai.copy(maoX = 15f, maoY = 3f, inclina = 27f, desce = 7.2f, peF = 15f, peT = -13f, capa = 68f, avanca = 5f),
                9 to vai.copy(maoX = 15f, maoY = 3f, inclina = 26f, desce = 7.2f, peF = 15f, peT = -13f, capa = 40f, onda = 3f, avanca = 5f),
                13 to g, fim to baixa,
            )
        }
    }

    /** O 3º do forcado: enterra os dentes embaixo e joga o alvo para cima, como feno. */
    private fun revirada(g: PoseDaLuta) = Movimento(
        0 to g.copy(maoX = -4f, maoY = 10f, arma = 104f, inclina = 10f, desce = 5f), 2 to g.copy(maoX = -7f, maoY = 11f, arma = 108f, inclina = 10f, desce = 6.4f),
        3 to g.copy(maoX = 12f, maoY = 9f, arma = 100f, inclina = 20f, desce = 6.4f, peF = 9f, peT = -7f, capa = 45f, avanca = 3f),
        5 to g.copy(maoX = 11f, maoY = -4f, arma = 46f, inclina = -4f, desce = 1.6f, peF = 9f, peT = -7f, avanca = 3f),
        6.5f to g.copy(maoX = 6f, maoY = -13f, arma = 4f, inclina = -14f, desce = 0f, peF = 8f, peT = -7f, estica = 0.08f, capa = 20f, avanca = 2f),
        11 to g.copy(maoX = 5f, maoY = -13f, arma = -4f, inclina = -13f, desce = 0f, peF = 8f, peT = -7f, capa = 10f, onda = 3f, avanca = 1f),
        16 to g.copy(maoX = -6f, maoY = 7f, arma = 84f, inclina = -6f, desce = 2.4f, peF = 0f, peT = -6f),
    )

    /** A alabarda: varre de lado a lado, com o cabo comprido. */
    private fun ceifa(g: PoseDaLuta, n: Int): Movimento {
        val atras = g.copy(maoX = -4f, maoY = 0f, arma = -70f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -6f)
        val baixo = g.copy(maoX = 0f, maoY = 11f, arma = 200f, inclina = 12f, desce = 5f, peF = 6f, peT = -6f)
        return if (n == 2) {
            Movimento(
                0 to baixo, 1.8f to baixo.copy(maoX = -5f, arma = 222f), 3 to g.copy(maoX = 12f, maoY = 1f, arma = 88f, inclina = 8f, desce = 2.4f, peF = 9f, peT = -7f, capa = 40f, avanca = 2f),
                4.5f to g.copy(maoX = 8f, maoY = -10f, arma = 12f, inclina = -6f, peF = 8f, peT = -7f, avanca = 2f), 10 to g.copy(maoX = 6f, maoY = -11f, arma = -10f, inclina = -7f, peF = 8f, peT = -7f, onda = 3f), 18 to atras,
            )
        } else {
            val grande = n == 3
            Movimento(
                0 to atras, 1.8f to atras.copy(maoX = -6f, arma = -100f, inclina = -13f, estica = 0.05f),
                2.3f to g.copy(maoX = 7f, maoY = -8f, arma = 20f), 3 to g.copy(maoX = 13f, maoY = 4f, arma = 100f, inclina = 20f, desce = 4.8f, peF = 10f, peT = -8f, capa = 50f, avanca = 3f),
                4.5f to g.copy(maoX = 7f, maoY = 11f, arma = 165f, inclina = 24f, desce = 6.4f, peF = if (grande) 13f else 10f, peT = -9f, capa = 60f, onda = 1f, avanca = 3f),
                10 to g.copy(maoX = 6f, maoY = 11f, arma = 172f, inclina = 23f, desce = 6.4f, peF = if (grande) 13f else 10f, peT = -9f, capa = 30f, onda = 3f, avanca = 2f), 18 to if (grande) atras else baixo,
            )
        }
    }

    /** O machado: a pancada de cima, a subida de trás e o rodopio de duas voltas. */
    private fun machado(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -2f, maoY = -11f, arma = -52f, inclina = -9f, desce = 0.8f, peF = 1f, peT = -5f)
        val baixo = g.copy(maoX = -1f, maoY = 11f, arma = 202f, inclina = 12f, desce = 5f, peF = 6f, peT = -5f)
        val lado = g.copy(maoX = -6f, maoY = 5f, arma = -95f, inclina = -3f, desce = 5f, peF = 0f, peT = -6f)
        return when (n) {
            1 -> Movimento(
                0 to alto, 2.6f to alto.copy(maoX = -5f, maoY = -13f, arma = -92f, inclina = -15f, desce = 0f, peF = 4f, sobeF = 4f, estica = 0.08f),
                3.2f to g.copy(maoX = 8f, maoY = -10f, arma = 16f, inclina = 2f, peF = 8f),
                4 to g.copy(maoX = 13f, maoY = 6f, arma = 118f, inclina = 23f, desce = 6.4f, peF = 11f, peT = -8f, capa = 50f, estica = -0.05f, avanca = 3f),
                5 to g.copy(maoX = 11f, maoY = 10f, arma = 140f, inclina = 25f, desce = 7.2f, peF = 11f, peT = -8f, capa = 58f, onda = 1f, avanca = 3f),
                11 to g.copy(maoX = 11f, maoY = 10f, arma = 142f, inclina = 24f, desce = 7.2f, peF = 11f, peT = -8f, capa = 26f, onda = 4f, avanca = 3f),
                16 to g.copy(maoX = 5f, maoY = 11f, arma = 172f, inclina = 16f, desce = 5f, peF = 8f, peT = -6f), 21 to baixo,
            )
            2 -> Movimento(
                0 to baixo, 2.6f to baixo.copy(maoX = -7f, maoY = 9f, arma = 236f, inclina = 8f, desce = 7.2f),
                3.2f to g.copy(maoX = 7f, maoY = 11f, arma = 156f, desce = 5f, peF = 8f),
                4 to g.copy(maoX = 13f, maoY = 0f, arma = 82f, inclina = 6f, desce = 1.6f, peF = 10f, peT = -7f, capa = 45f, avanca = 3f),
                5.4f to g.copy(maoX = 8f, maoY = -12f, arma = 8f, inclina = -8f, desce = 0f, peF = 9f, peT = -7f, estica = 0.08f, capa = 20f, avanca = 2f),
                11 to g.copy(maoX = 5f, maoY = -13f, arma = -18f, inclina = -10f, desce = 0f, peF = 9f, peT = -7f, capa = 10f, onda = 3f, avanca = 1f), 21 to lado,
            )
            else -> Movimento(
                0 to lado, 2.4f to lado.copy(maoX = -8f, maoY = 6f, arma = -112f, desce = 7.2f, inclina = -6f),
                3 to g.copy(maoX = 12f, maoY = 5f, arma = 90f, desce = 4f, volta = 40f, capa = 60f),
                9 to g.copy(maoX = 13f, maoY = 4f, arma = 92f, desce = 4f, volta = 720f, capa = 75f, avanca = 3f),
                10.5f to g.copy(maoX = 11f, maoY = 9f, arma = 132f, inclina = 24f, desce = 7.2f, peF = 13f, peT = -9f, capa = 60f, onda = 1f, volta = 720f, avanca = 4f),
                16 to g.copy(maoX = 10f, maoY = 10f, arma = 138f, inclina = 23f, desce = 7.2f, peF = 13f, peT = -9f, capa = 24f, onda = 4f, volta = 720f, avanca = 3f),
                21 to alto.copy(volta = 720f),
            )
        }
    }

    /** O 3º do machado das duas luas: joga o machado e fica com a mão aberta, à espera dele. */
    private fun arremesso(g: PoseDaLuta) = Movimento(
        0 to g.copy(maoX = -4f, maoY = -11f, arma = -70f, inclina = -10f, peF = 1f, peT = -6f), 3 to g.copy(maoX = -7f, maoY = -12f, arma = -105f, inclina = -15f, peF = 4f, sobeF = 3f, peT = -6f),
        4 to g.copy(maoX = 14f, maoY = -1f, arma = 80f, inclina = 20f, desce = 4f, peF = 11f, peT = -8f, capa = 55f, avanca = 3f),
        10 to g.copy(maoX = 13f, maoY = -2f, arma = 60f, inclina = 16f, desce = 4f, peF = 11f, peT = -8f, capa = 25f, onda = 3f, avanca = 2f), 21 to g,
    )

    /** O martelo: a marretada, a pancada com o escudo e o salto que faz a terra tremer. */
    private fun martelo(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -2f, maoY = -11f, arma = -48f, outraX = 8f, outraY = 4f, inclina = -8f, desce = 0.8f, peF = 0f, peT = -5f)
        val recuado = g.copy(maoX = -5f, maoY = 4f, arma = -64f, outraX = 3f, outraY = 5f, inclina = -7f, desce = 3.2f, peF = 0f, peT = -6f)
        return when (n) {
            1 -> Movimento(
                0 to alto, 1.8f to alto.copy(maoX = -5f, maoY = -13f, arma = -84f, inclina = -13f, estica = 0.06f), 2.3f to alto.copy(maoX = 8f, maoY = -9f, arma = 18f, inclina = 4f),
                3 to g.copy(maoX = 13f, maoY = 7f, arma = 122f, outraX = 4f, inclina = 21f, desce = 6.4f, peF = 9f, peT = -7f, capa = 48f, estica = -0.06f, avanca = 3f),
                4 to g.copy(maoX = 12f, maoY = 9f, arma = 136f, outraX = 3f, inclina = 24f, desce = 7.2f, peF = 9f, peT = -7f, capa = 55f, onda = 1f, avanca = 3f),
                10 to g.copy(maoX = 12f, maoY = 9f, arma = 136f, outraX = 4f, inclina = 22f, desce = 7.2f, peF = 9f, peT = -7f, capa = 24f, onda = 4f, avanca = 3f), 16 to g, 22 to recuado,
            )
            2 -> Movimento(
                0 to recuado, 1.8f to recuado.copy(outraX = -1f, outraY = 5f, inclina = -11f),
                3 to g.copy(maoX = -6f, maoY = 6f, arma = -84f, outraX = 15f, outraY = 2f, inclina = 20f, desce = 4f, peF = 11f, peT = -9f, capa = 52f, avanca = 5f),
                9 to g.copy(maoX = -6f, maoY = 6f, arma = -80f, outraX = 14f, outraY = 3f, inclina = 18f, desce = 4f, peF = 11f, peT = -9f, capa = 24f, onda = 3f, avanca = 4f), 15 to g,
                22 to alto.copy(desce = 5.6f, inclina = 4f),
            )
            else -> Movimento(
                0 to alto.copy(desce = 7.2f, inclina = 6f), 1.4f to alto.copy(maoX = -3f, maoY = -14f, arma = -74f, desce = 0f, peF = 4f, peT = -3f, sobeF = 5f, sobeT = 4f, estica = 0.08f, pulo = 9f, capa = 40f),
                3 to alto.copy(maoX = 6f, maoY = -12f, arma = 10f, desce = 0f, peF = 5f, peT = -4f, sobeF = 5f, sobeT = 4f, inclina = 8f, pulo = 8f, capa = 70f),
                4 to g.copy(maoX = 9f, maoY = 11f, arma = 158f, outraX = 6f, outraY = 7f, inclina = 22f, desce = 9.6f, peF = 9f, peT = -8f, estica = -0.12f, capa = 80f),
                6 to g.copy(maoX = 9f, maoY = 11f, arma = 158f, outraX = 6f, outraY = 7f, inclina = 20f, desce = 9.6f, peF = 9f, peT = -8f, capa = 50f, onda = 2f),
                13 to g.copy(maoX = 9f, maoY = 11f, arma = 158f, outraX = 6f, outraY = 7f, inclina = 18f, desce = 8.8f, peF = 9f, peT = -8f, capa = 14f, onda = 5f), 22 to alto,
            )
        }
    }

    /** As adagas: uma mão, a outra, e o passo que atravessa o alvo com as duas. */
    private fun adagas(g: PoseDaLuta, n: Int): Movimento {
        val direita = g.copy(maoX = -4f, maoY = -8f, arma = -45f, outraX = 9f, outraY = 6f, inclina = 2f, peF = 1f)
        val esquerda = g.copy(maoX = 7f, maoY = 9f, arma = 150f, outraX = -4f, outraY = -7f, outra = -45f, inclina = 8f)
        val juntas = g.copy(maoX = -7f, maoY = 5f, arma = 110f, outraX = -5f, outraY = 5f, outra = 100f, inclina = 22f, desce = 5.6f)
        return when (n) {
            1 -> Movimento(
                0 to direita, 1.2f to direita.copy(maoX = -6f, maoY = -9f, arma = -70f),
                2 to g.copy(maoX = 14f, maoY = 3f, arma = 108f, outraX = 2f, outraY = 8f, inclina = 19f, desce = 4f, peF = 9f, peT = -7f, capa = 48f, avanca = 3f),
                3 to g.copy(maoX = 9f, maoY = 10f, arma = 156f, outraX = 0f, outraY = 5f, outra = 20f, inclina = 21f, desce = 4.8f, peF = 9f, peT = -7f, capa = 52f, onda = 1f, avanca = 3f),
                6 to g.copy(maoX = 8f, maoY = 10f, arma = 158f, outraX = -2f, outraY = -3f, outra = -20f, inclina = 16f, desce = 4.8f, peF = 8f, peT = -6f, capa = 28f, onda = 3f, avanca = 2f), 9 to esquerda,
            )
            2 -> Movimento(
                0 to esquerda, 1.2f to esquerda.copy(outraX = -6f, outraY = -9f, outra = -70f),
                2 to g.copy(maoX = 1f, maoY = 9f, arma = 130f, outraX = 16f, outraY = 3f, outra = 108f, inclina = 19f, desce = 4f, peF = 9f, peT = -7f, capa = 48f, avanca = 3f),
                3 to g.copy(maoX = -1f, maoY = 8f, arma = 120f, outraX = 11f, outraY = 10f, outra = 156f, inclina = 21f, desce = 4.8f, peF = 9f, peT = -7f, capa = 52f, onda = 1f, avanca = 3f),
                6 to g.copy(maoX = -4f, maoY = 6f, arma = 112f, outraX = 8f, outraY = 10f, outra = 150f, inclina = 20f, desce = 5f, peF = 8f, peT = -6f, capa = 28f, onda = 3f, avanca = 2f), 9 to juntas,
            )
            else -> Movimento(
                0 to juntas, 1.2f to juntas.copy(inclina = 30f, desce = 6.4f, peF = -8f, peT = 9f, sobeT = 3f, capa = 80f),
                2 to g.copy(maoX = 14f, maoY = 1f, arma = 98f, outraX = 14f, outraY = 5f, outra = 112f, inclina = 24f, desce = 6.4f, peF = 13f, peT = -11f, capa = 80f, avanca = 4f),
                6 to g.copy(maoX = 12f, maoY = 4f, arma = 120f, outraX = -6f, outraY = 0f, outra = -100f, inclina = 22f, desce = 6.4f, peF = 13f, peT = -11f, capa = 40f, onda = 3f, avanca = 3f), 9 to direita,
            )
        }
    }

    /** O arco: a mão puxa a corda até o rosto, solta, e busca outra flecha nas costas; a 3ª, ajoelhado. */
    private fun arco(g: PoseDaLuta, n: Int): Movimento {
        val arma = g.copy(maoX = 10f, maoY = 2f, arma = 0f, outraX = 13f, outraY = 2f, inclina = 2f, peF = 5f, peT = -5f, corda = 0.2f)
        val busca = g.copy(maoX = -5f, maoY = -8f, arma = 8f, outraX = 11f, outraY = 5f, peF = 4f, peT = -4f)
        if (n < 3) {
            val alto = if (n == 2) 3f else 0f
            return Movimento(
                0 to arma, 1.8f to arma.copy(maoX = -2f, maoY = 0f - alto * 0.3f, corda = 1f, inclina = -4f), 2.9f to arma.copy(maoX = -3f, maoY = 0f, corda = 1f, inclina = -5f),
                3 to arma.copy(maoX = -6f, maoY = -1f, corda = 0f, inclina = -7f, avanca = -1f, capa = 20f), 6 to arma.copy(maoX = -8f, maoY = -1f, corda = 0f, inclina = -4f, onda = 2f),
                10 to busca, 13 to busca.copy(maoY = -10f), 18 to arma,
            )
        }
        val ajoelhado = arma.copy(desce = 8f, peF = 7f, peT = -10f, inclina = -3f)
        return Movimento(
            0 to arma, 1.6f to ajoelhado.copy(maoX = 2f, corda = 0.7f), 4.9f to ajoelhado.copy(maoX = -4f, maoY = 0f, corda = 1f, inclina = -7f),
            5 to ajoelhado.copy(maoX = -9f, maoY = -2f, corda = 0f, inclina = -12f, desce = 3f, sobeF = 4f, sobeT = 3f, pulo = 4f, capa = -10f),
            7 to ajoelhado.copy(maoX = -9f, maoY = -2f, corda = 0f, inclina = -10f, desce = 2f, sobeF = 4f, sobeT = 3f, pulo = 5f, capa = -6f),
            9 to ajoelhado.copy(maoX = -7f, maoY = 2f, corda = 0f, inclina = 6f, desce = 7f, capa = 30f), 13 to busca, 18 to arma,
        )
    }

    /** A besta: mira, o coice joga os braços para cima, e a corda volta com o arco no chão. */
    private fun besta(g: PoseDaLuta, n: Int): Movimento {
        val mira = g.copy(maoX = 10f, maoY = 0f, arma = 90f, outraX = 14f, outraY = 2f, inclina = 6f, peF = 4f, peT = -5f)
        val coice = if (n == 3) 1.7f else 1f
        val armando = g.copy(maoX = 8f, maoY = 9f, arma = 126f, outraX = 12f, outraY = 9f, inclina = 12f, desce = 4.8f)
        return Movimento(
            0 to mira, 1.9f to mira, 2 to mira.copy(maoX = 7f, maoY = -1f, arma = 84f),
            3 to mira.copy(maoX = 4f, maoY = -3f * coice, arma = 90f - 22f * coice, outraX = 9f, outraY = -2f * coice, inclina = -11f * coice, peF = 6f, sobeF = 2f * coice, capa = -8f, avanca = -2f * coice),
            6 to mira.copy(maoX = 7f, maoY = -1f, arma = 82f, inclina = -5f, avanca = -1f, onda = 1f), 9 to armando, 12 to armando.copy(outraX = 1f, outraY = 6f, inclina = 6f),
            15 to armando, 19 to armando.copy(outraX = 12f, outraY = 5f, arma = 110f, desce = 2f, inclina = 6f), 24 to mira,
        )
    }

    /** O cajado: a estocada de magia, a varrida de baixo e a pancada do alto com as duas mãos. */
    private fun cajado(g: PoseDaLuta, n: Int): Movimento {
        val atras = g.copy(maoX = 3f, maoY = -3f, arma = -24f, inclina = -6f)
        val baixo = g.copy(maoX = 1f, maoY = 10f, arma = 134f, inclina = 11f, desce = 4.8f)
        val alto = g.copy(maoX = 5f, maoY = -8f, arma = -2f, inclina = -5f)
        return when (n) {
            1 -> Movimento(
                0 to atras, 2 to atras.copy(maoX = 0f, maoY = -5f, arma = -40f, inclina = -11f), 3 to g.copy(maoX = 13f, maoY = 1f, arma = 60f, inclina = 16f, desce = 3.2f, peF = 8f, peT = -6f, capa = 40f, avanca = 2f),
                8 to g.copy(maoX = 13f, maoY = 2f, arma = 63f, inclina = 14f, desce = 3.2f, peF = 8f, peT = -6f, capa = 22f, onda = 3f, avanca = 2f), 14 to g, 21 to baixo,
            )
            2 -> Movimento(
                0 to baixo, 2 to baixo.copy(maoX = -2f, maoY = 11f, arma = 152f, desce = 6.4f), 3 to g.copy(maoX = 13f, maoY = -3f, arma = 44f, inclina = 2f, desce = 0f, peF = 7f, peT = -6f, capa = 36f, estica = 0.04f, avanca = 2f),
                8 to g.copy(maoX = 12f, maoY = -5f, arma = 36f, inclina = -2f, desce = 0f, peF = 7f, peT = -6f, capa = 18f, onda = 3f, avanca = 1f), 14 to g, 21 to alto,
            )
            else -> Movimento(
                0 to alto, 2 to alto.copy(maoY = -14f, arma = -10f, inclina = -10f, desce = 0f, peF = 1f, peT = -1f, estica = 0.08f, capa = 20f),
                3 to g.copy(maoX = 13f, maoY = 4f, arma = 76f, inclina = 23f, desce = 6.4f, peF = 11f, peT = -9f, capa = 60f, avanca = 3f),
                10 to g.copy(maoX = 13f, maoY = 4f, arma = 78f, inclina = 21f, desce = 6.4f, peF = 11f, peT = -9f, capa = 28f, onda = 4f, avanca = 3f), 21 to atras,
            )
        }
    }

    /** O sopro do cajado do dragão: a cabeça do cajado cospe fogo, e o corpo segura o coice. */
    private fun sopro(g: PoseDaLuta): Movimento {
        val sopra = g.copy(maoX = 12f, maoY = 2f, arma = 80f, inclina = 12f, desce = 4f, peF = 8f, peT = -8f, capa = 45f)
        return Movimento(
            0 to g.copy(maoX = 2f, maoY = -4f, arma = -20f, inclina = -8f), 2 to g.copy(maoX = 0f, maoY = -5f, arma = -34f, inclina = -11f), 3 to sopra, 5 to sopra.copy(maoX = 11f, inclina = 9f, onda = 2f),
            7 to sopra.copy(onda = 4f), 9 to sopra.copy(maoX = 11f, inclina = 9f, onda = 6f), 11 to sopra.copy(onda = 8f), 16 to g, 21 to g,
        )
    }

    /** O cetro: o golpe de luz, o de volta e o selo, com as duas mãos no alto. */
    private fun cetro(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = 3f, maoY = -9f, arma = -12f, inclina = -4f)
        val baixo = g.copy(maoX = 6f, maoY = 10f, arma = 140f, inclina = 8f, desce = 3.2f)
        return when (n) {
            1 -> Movimento(
                0 to alto, 1.4f to alto.copy(maoX = 0f, maoY = -11f, arma = -30f, inclina = -8f), 2 to g.copy(maoX = 13f, maoY = 0f, arma = 74f, outraX = -4f, outraY = 4f, inclina = 12f, desce = 2.4f, peF = 7f, peT = -5f, capa = 34f, avanca = 2f),
                7 to g.copy(maoX = 13f, maoY = 1f, arma = 76f, outraX = -4f, outraY = 5f, inclina = 11f, desce = 2.4f, peF = 7f, peT = -5f, capa = 18f, onda = 3f, avanca = 2f), 12 to g, 18 to baixo,
            )
            2 -> Movimento(
                0 to baixo, 1.4f to baixo.copy(maoX = 3f, maoY = 11f, arma = 160f), 2 to g.copy(maoX = 13f, maoY = -3f, arma = 52f, outraX = 0f, outraY = 9f, inclina = 3f, peF = 7f, peT = -5f, capa = 30f, avanca = 2f),
                7 to g.copy(maoX = 12f, maoY = -4f, arma = 46f, inclina = 1f, peF = 7f, peT = -5f, capa = 16f, onda = 3f, avanca = 1f), 12 to g, 18 to alto.copy(outraX = 6f, outraY = -5f),
            )
            else -> Movimento(
                0 to alto.copy(outraX = 6f, outraY = -5f), 2 to g.copy(maoX = 5f, maoY = -14f, arma = 2f, outraX = 9f, outraY = -11f, inclina = -7f, desce = 0f, peF = 1f, peT = -1f, estica = 0.07f, capa = 26f),
                9 to g.copy(maoX = 5f, maoY = -14f, arma = 2f, outraX = 9f, outraY = -11f, inclina = -6f, desce = 0f, peF = 1f, peT = -1f, capa = 30f, onda = 5f), 14 to g, 18 to alto,
            )
        }
    }

    /** O grimório: o livro aberto na altura da cintura, e a outra mão, na frente, empurra, ergue e agarra a sombra. */
    private fun grimorio(g: PoseDaLuta, n: Int): Movimento {
        val le = g.copy(maoX = 1f, maoY = 10f, aberto = 1f, outraX = 6f, outraY = 1f, inclina = -3f)
        return when (n) {
            1 -> Movimento(
                0 to le.copy(outraX = -3f, outraY = -5f, inclina = -7f), 1.2f to le.copy(outraX = -6f, outraY = -5f, inclina = -10f),
                2 to le.copy(maoX = -2f, outraX = 17f, outraY = -1f, inclina = 15f, desce = 2.4f, peF = 8f, peT = -6f, capa = 38f, avanca = 3f),
                8 to le.copy(maoX = -2f, outraX = 17f, outraY = 0f, inclina = 13f, desce = 2.4f, peF = 8f, peT = -6f, capa = 18f, onda = 3f, avanca = 2f), 14 to le, 19 to le.copy(outraX = 5f, outraY = 13f, inclina = 6f, desce = 4f),
            )
            2 -> Movimento(
                0 to le.copy(outraX = 5f, outraY = 13f, inclina = 6f, desce = 4f), 1.2f to le.copy(outraX = 2f, outraY = 14f, inclina = 10f, desce = 5.6f),
                2 to le.copy(outraX = 15f, outraY = -9f, inclina = -5f, desce = 0f, peF = 7f, peT = -6f, capa = 30f, estica = 0.05f, avanca = 2f),
                8 to le.copy(outraX = 13f, outraY = -11f, inclina = -7f, desce = 0f, peF = 7f, peT = -6f, capa = 16f, onda = 3f, avanca = 1f), 14 to le, 19 to le.copy(maoX = 4f, maoY = -9f, outraX = 8f, outraY = -10f, inclina = -5f),
            )
            else -> Movimento(
                0 to le.copy(maoX = 4f, maoY = -9f, outraX = 8f, outraY = -10f, inclina = -5f), 1.2f to le.copy(maoX = 3f, maoY = -12f, outraX = 5f, outraY = -14f, inclina = -11f, desce = 0f, estica = 0.08f),
                2 to le.copy(maoX = -4f, maoY = 7f, outraX = 18f, outraY = 3f, inclina = 23f, desce = 5.6f, peF = 11f, peT = -9f, capa = 58f, avanca = 4f),
                4 to le.copy(maoX = -4f, maoY = 7f, outraX = 18f, outraY = 3f, inclina = 23f, desce = 5.6f, peF = 11f, peT = -9f, capa = 52f, onda = 1f, avanca = 4f),
                7 to le.copy(maoX = -2f, outraX = 5f, outraY = 3f, inclina = -8f, desce = 4f, peF = 8f, peT = -9f, capa = 8f, onda = 3f, avanca = 1f),
                13 to le, 19 to le.copy(outraX = -3f, outraY = -5f, inclina = -7f),
            )
        }
    }

    // ---- As habilidades e as ults ------------------------------------------------------------

    /**
     * O movimento do [gesto] com uma arma da família [f]: o preparo até o quadro [GestoDaLuta.contato], quando a
     * habilidade sai, e a pose do fim, que fica à vista até o quadro [GestoDaLuta.quadros].
     */
    fun gesto(gesto: GestoDaLuta, f: FamiliaDeArma): Movimento {
        val g = guarda(f)
        val c = gesto.contato.toFloat()
        val fim = gesto.quadros.toFloat()
        val livro = f == FamiliaDeArma.GRIMORIO
        val arco = f == FamiliaDeArma.ARCO
        return when (gesto) {
            // A lâmina vai toda para trás e varre a frente com o corpo inteiro.
            GestoDaLuta.CORTE -> Movimento(
                0 to g, 2 to g.copy(maoX = -4f, maoY = -9f, arma = -78f, inclina = -10f, desce = 3.2f, peF = 0f, peT = -5f),
                c - 1.2f to g.copy(maoX = -7f, maoY = -7f, arma = -112f, inclina = -17f, desce = 5f, peF = -2f, peT = -6f, estica = 0.06f, capa = -8f),
                c - 0.5f to g.copy(maoX = 6f, maoY = -10f, arma = 6f, inclina = 2f, desce = 3.2f, peF = 8f, sobeF = 4f, capa = 30f, avanca = 2f),
                c to g.copy(maoX = 14f, maoY = 3f, arma = 98f, inclina = 21f, desce = 5f, peF = 12f, peT = -9f, capa = 60f, avanca = 5f),
                c + 1.4f to g.copy(maoX = 9f, maoY = 11f, arma = 160f, inclina = 25f, desce = 6.4f, peF = 13f, peT = -10f, capa = 72f, onda = 1.5f, avanca = 5f),
                fim - 5 to g.copy(maoX = 8f, maoY = 11f, arma = 166f, inclina = 23f, desce = 6.4f, peF = 13f, peT = -10f, capa = 36f, onda = 4f, avanca = 4f), fim to g,
            )
            // Encolhe, e roda como um pião.
            GestoDaLuta.GIRO -> Movimento(
                0 to g, c - 1 to g.copy(maoX = -7f, maoY = 6f, arma = -114f, inclina = -8f, desce = 7.2f, peF = 2f, peT = -5f, capa = -10f, outraX = -4f, outraY = 5f),
                c to g.copy(maoX = 12f, maoY = 4f, arma = 90f, desce = 4f, inclina = 4f, volta = 70f, capa = 60f, outraX = -6f, outraY = 3f),
                fim - 7 to g.copy(maoX = 13f, maoY = 3f, arma = 92f, desce = 3.2f, inclina = 3f, volta = 1080f, capa = 80f, outraX = -6f, outraY = 3f),
                fim - 5.5f to g.copy(maoX = 11f, maoY = 9f, arma = 132f, inclina = 23f, desce = 7.2f, peF = 13f, peT = -10f, capa = 66f, onda = 1f, volta = 1080f, avanca = 3f),
                fim - 2 to g.copy(maoX = 10f, maoY = 9f, arma = 136f, inclina = 22f, desce = 7.2f, peF = 13f, peT = -10f, capa = 30f, onda = 3f, volta = 1080f, avanca = 2f), fim to g.copy(volta = 1080f),
            )
            // O corpo inteiro vai atrás da ponta.
            GestoDaLuta.ESTOCADA -> Movimento(
                0 to g, c - 1.2f to g.copy(maoX = -11f, maoY = 4f, arma = 90f, inclina = -14f, desce = 7.2f, peF = -2f, peT = -8f, capa = -8f),
                c to g.copy(maoX = 15f, maoY = 2f, arma = 90f, inclina = 28f, desce = 7.2f, peF = 16f, peT = -13f, capa = 78f, avanca = 6f),
                fim - 5 to g.copy(maoX = 15f, maoY = 2f, arma = 90f, inclina = 27f, desce = 7.2f, peF = 16f, peT = -13f, capa = 44f, onda = 3f, avanca = 6f), fim to g,
            )
            GestoDaLuta.TRES_ESTOCADAS -> {
                val volta = g.copy(maoX = -6f, maoY = 3f, arma = 92f, inclina = 2f, desce = 4f, peF = 6f, peT = -7f, capa = 30f, avanca = 2f)
                fun vai(alto: Float, longe: Float) = g.copy(maoX = 14f, maoY = 2f - alto, arma = 90f + alto, inclina = 20f + longe, desce = 5f, peF = 11f + longe * 0.5f, peT = -9f, capa = 56f, avanca = 3f + longe * 0.3f)
                Movimento(
                    0 to g, c - 1.2f to volta.copy(maoX = -9f, inclina = -8f, avanca = 0f), c to vai(0f, 0f), c + 1.4f to vai(0f, 0f), c + 3 to volta, c + 4 to vai(6f, 2f), c + 5.4f to vai(6f, 2f),
                    c + 7 to volta.copy(maoX = -10f), c + 8 to vai(-3f, 8f), fim - 4 to vai(-3f, 7f).copy(onda = 3f, capa = 34f), fim to g,
                )
            }
            // Corre curvado, com a arma na frente; o fim da corrida é um golpe.
            GestoDaLuta.INVESTIDA -> Movimento(
                0 to g, c - 1 to g.copy(maoX = -6f, maoY = 6f, arma = 84f, inclina = 12f, desce = 8f, peF = 4f, peT = -9f, capa = 10f),
                c to g.copy(maoX = 11f, maoY = 4f, arma = 92f, inclina = 32f, desce = 5f, peF = 10f, peT = -11f, sobeT = 4f, capa = 86f),
                fim - 6 to g.copy(maoX = 13f, maoY = 4f, arma = 94f, inclina = 30f, desce = 6.4f, peF = 14f, peT = -12f, capa = 78f, onda = 4f), fim to g,
            )
            // Agacha, salta com a arma no alto e desce com ela no chão.
            GestoDaLuta.SALTO -> Movimento(
                0 to g, c - 1 to g.copy(maoX = 2f, maoY = 10f, arma = 60f, inclina = 16f, desce = 9.6f, peF = 4f, peT = -5f, estica = -0.08f), c to noAlto(g).copy(estica = 0.1f), fim to noAlto(g),
            )
            // A arma sobe, o corpo estica, e tudo desce no chão de uma vez.
            GestoDaLuta.PANCADA -> Movimento(
                0 to g, 3 to g.copy(maoX = 0f, maoY = -12f, arma = -54f, inclina = -10f, desce = 0.8f, peF = 2f, peT = -5f),
                c - 1.2f to g.copy(maoX = -4f, maoY = -14f, arma = -94f, inclina = -18f, desce = 0f, peF = 6f, sobeF = 5f, peT = -5f, estica = 0.1f, pulo = 3f, capa = 14f),
                c - 0.5f to g.copy(maoX = 8f, maoY = -11f, arma = 20f, inclina = 6f, desce = 0f, peF = 8f, peT = -6f, pulo = 4f, capa = 50f),
                c to g.copy(maoX = 11f, maoY = 11f, arma = 148f, inclina = 25f, desce = 9.6f, peF = 12f, peT = -9f, estica = -0.12f, capa = 82f, avanca = 3f),
                c + 2 to g.copy(maoX = 11f, maoY = 11f, arma = 150f, inclina = 25f, desce = 8.8f, peF = 12f, peT = -9f, capa = 62f, onda = 1.5f, avanca = 3f),
                fim - 6 to g.copy(maoX = 11f, maoY = 11f, arma = 150f, inclina = 23f, desce = 8.8f, peF = 12f, peT = -9f, capa = 20f, onda = 5f, avanca = 3f), fim to g,
            )
            // Joga a arma, e fica com a mão aberta à espera dela.
            GestoDaLuta.ARREMESSO -> Movimento(
                0 to g, c - 1.2f to g.copy(maoX = -7f, maoY = -11f, arma = -104f, inclina = -17f, desce = 1.6f, peF = 5f, sobeF = 5f, peT = -7f, outraX = 12f, outraY = 0f, livre = true, estica = 0.05f),
                c to g.copy(maoX = 15f, maoY = -1f, arma = 78f, inclina = 24f, desce = 5f, peF = 13f, peT = -10f, capa = 66f, avanca = 4f, semArma = true),
                fim - 5 to g.copy(maoX = 13f, maoY = -4f, arma = 50f, inclina = 16f, desce = 4f, peF = 12f, peT = -9f, capa = 28f, onda = 3f, avanca = 3f, semArma = true), fim to g.copy(semArma = true),
            )
            // Joga facas (ou pós, ou bombas) com a outra mão, sem largar a arma.
            GestoDaLuta.LANCAMENTO -> Movimento(
                0 to g, c - 1.2f to g.copy(outraX = -7f, outraY = -9f, outra = -70f, inclina = -13f, desce = 2.4f, peF = 4f, sobeF = 4f, peT = -6f, livre = true),
                c to g.copy(outraX = 16f, outraY = 0f, outra = 96f, inclina = 21f, desce = 4.8f, peF = 11f, peT = -9f, capa = 58f, avanca = 4f, livre = true),
                fim - 5 to g.copy(outraX = 13f, outraY = 5f, outra = 120f, inclina = 17f, desce = 4.8f, peF = 11f, peT = -9f, capa = 26f, onda = 3f, avanca = 3f, livre = true), fim to g,
            )
            GestoDaLuta.TIRO -> when (f) {
                FamiliaDeArma.ARCO -> tiroDoArco(g, c, fim, 0f)
                FamiliaDeArma.BESTA -> {
                    val mira = g.copy(maoX = 11f, maoY = 0f, arma = 90f, outraX = 14f, outraY = 2f, inclina = 9f, desce = 4f, peF = 8f, peT = -8f)
                    Movimento(
                        0 to g, 3 to mira, c - 0.2f to mira.copy(inclina = 12f), c to mira.copy(maoX = 7f),
                        c + 1 to mira.copy(maoX = 2f, maoY = -7f, arma = 46f, outraX = 7f, outraY = -6f, inclina = -22f, desce = 2.4f, sobeF = 4f, capa = -14f, avanca = -4f),
                        c + 5 to mira.copy(maoX = 5f, maoY = -4f, arma = 62f, outraX = 9f, outraY = -3f, inclina = -14f, desce = 3.2f, capa = 0f, onda = 2f, avanca = -4f), fim to g,
                    )
                }
                else -> lancando(g, c, fim, livro)
            }
            // Para o céu: a flecha (ou a magia) sobe, e cai mais adiante.
            GestoDaLuta.TIRO_PARA_CIMA -> if (arco) tiroDoArco(g, c, fim, 58f) else Movimento(
                0 to g, c - 1 to g.copy(maoX = 4f, maoY = 8f, arma = 60f, outraX = 7f, outraY = 9f, inclina = 12f, desce = 7.2f),
                c to g.copy(maoX = 7f, maoY = -11f, arma = 18f, outraX = 8f, outraY = -9f, inclina = -13f, desce = 0.8f, peF = 5f, peT = -5f, estica = 0.07f, capa = 26f),
                fim - 5 to g.copy(maoX = 6f, maoY = -11f, arma = 14f, outraX = 7f, outraY = -9f, inclina = -11f, desce = 1.6f, peF = 5f, peT = -5f, capa = 12f, onda = 3f), fim to g,
            )
            // Salta para trás e atira no ar.
            GestoDaLuta.RECUO -> {
                val base = if (arco) g.copy(outraX = 13f, outraY = 2f, maoX = -4f, maoY = 0f, arma = 0f, corda = 1f) else if (livro) g.copy(outraX = 14f, outraY = 1f, aberto = 1f) else g.copy(maoX = 12f, maoY = 1f, arma = 84f, outraX = 12f, outraY = 3f)
                val solta = if (arco) base.copy(maoX = -8f, corda = 0f) else base
                Movimento(
                    0 to g, c - 2 to g.copy(desce = 9f, inclina = 14f, peF = 5f, peT = -6f), c - 1 to base.copy(inclina = -10f, desce = 0f, peF = 8f, peT = 2f, sobeF = 5f, sobeT = 4f, pulo = 5f, capa = -20f),
                    c to solta.copy(inclina = -16f, desce = 0f, peF = 10f, peT = 2f, sobeF = 6f, sobeT = 4f, pulo = 7f, capa = -24f),
                    c + 3 to solta.copy(inclina = -8f, desce = 1f, peF = 8f, peT = 0f, sobeF = 4f, sobeT = 2f, pulo = 4f, capa = 10f), c + 5 to solta.copy(inclina = 14f, desce = 8.8f, peF = 8f, peT = -7f, capa = 46f, onda = 2f), fim to g,
                )
            }
            // A arma para o céu, com o corpo todo esticado.
            GestoDaLuta.ERGUER -> {
                val alto = erguida(g, f)
                Movimento(
                    0 to g, 3 to g.copy(desce = 8f, inclina = 12f, maoY = g.maoY + 4f, outraY = g.outraY + 3f), c - 1 to alto.copy(estica = 0.1f, pulo = 1f), c to alto,
                    fim - 5 to alto.copy(onda = 8f, capa = 44f), fim to g,
                )
            }
            // Levanta a arma e crava a ponta no chão.
            GestoDaLuta.CRAVAR -> if (livro || arco || f == FamiliaDeArma.BESTA) Movimento(
                0 to g, c - 2 to g.copy(outraX = 5f, outraY = -12f, inclina = -10f, desce = 0.8f, livre = true, aberto = if (livro) 1f else 0f),
                c to g.copy(maoX = 3f, maoY = 6f, outraX = 9f, outraY = 12f, inclina = 28f, desce = 10.4f, peF = 9f, peT = -8f, livre = true, capa = 66f, aberto = if (livro) 1f else 0f),
                fim - 5 to g.copy(maoX = 3f, maoY = 6f, outraX = 9f, outraY = 12f, inclina = 26f, desce = 10.4f, peF = 9f, peT = -8f, livre = true, capa = 18f, onda = 4f, aberto = if (livro) 1f else 0f), fim to g,
            ) else Movimento(
                0 to g, c - 2 to g.copy(maoX = 7f, maoY = -14f, arma = 176f, inclina = -8f, desce = 0f, peF = 3f, peT = -3f, estica = 0.08f, pulo = 3f, capa = 20f, livre = true, outraX = 8f, outraY = -10f),
                c to g.copy(maoX = 11f, maoY = 3f, arma = 180f, inclina = 18f, desce = 8f, peF = 8f, peT = -7f, estica = -0.08f, capa = 74f, livre = true, outraX = 13f, outraY = 1f),
                fim - 5 to g.copy(maoX = 11f, maoY = 3f, arma = 180f, inclina = 15f, desce = 7.2f, peF = 8f, peT = -7f, capa = 34f, onda = 5f, livre = true, outraX = 13f, outraY = 1f), fim to g,
            )
            GestoDaLuta.LANCAR -> lancando(g, c, fim, livro)
            // Segura a arma na frente enquanto ela cospe; o corpo aguenta o coice.
            GestoDaLuta.SOPRO -> {
                val s = if (livro) g.copy(aberto = 1f, maoX = 7f, outraX = 14f, outraY = 1f) else if (arco) g.copy(outraX = 13f, outraY = 2f, maoX = -3f, maoY = 0f, arma = 0f, corda = 1f) else g.copy(maoX = 12f, maoY = 2f, arma = 82f, outraX = 13f, outraY = 3f)
                val sopra = s.copy(inclina = 14f, desce = 5f, peF = 10f, peT = -10f, capa = 52f)
                Movimento(
                    0 to g, c - 1 to s.copy(maoX = s.maoX - 8f, inclina = -12f, desce = 3.2f), c to sopra, c + 4 to sopra.copy(inclina = 11f, onda = 3f), c + 8 to sopra.copy(onda = 6f), c + 12 to sopra.copy(inclina = 11f, onda = 9f),
                    fim - 4 to sopra.copy(onda = 12f), fim to g,
                )
            }
            // O peito aberto, os braços para trás: o grito.
            GestoDaLuta.GRITO -> {
                val grita = g.copy(maoX = -3f, maoY = 5f, arma = if (f == FamiliaDeArma.BESTA) 110f else -64f, outraX = -7f, outraY = 3f, outra = -60f, inclina = -13f, desce = 3.2f, peF = 6f, peT = -7f, cabeca = -1.6f, livre = true, capa = 56f, corda = 0f)
                Movimento(
                    0 to g, c - 1 to g.copy(maoX = 6f, maoY = 8f, outraX = 8f, outraY = 8f, inclina = 24f, desce = 8f, livre = true), c to grita.copy(estica = 0.08f), c + 2 to grita.copy(inclina = -16f, onda = 3f),
                    c + 4 to grita.copy(inclina = -12f, onda = 6f), c + 6 to grita.copy(inclina = -16f, onda = 9f), fim - 4 to grita.copy(onda = 12f), fim to g,
                )
            }
            // De joelhos, com a arma em pé na frente do rosto.
            GestoDaLuta.REZA -> {
                val reza = g.copy(maoX = 10f, maoY = 1f, arma = if (f == FamiliaDeArma.BESTA) 60f else 0f, outraX = 12f, outraY = 2f, inclina = 6f, desce = 10.4f, peF = 6f, peT = -9f, cabeca = 1.6f, capa = 16f, aberto = if (livro) 1f else 0f)
                Movimento(0 to g, 4 to reza, c to reza.copy(maoY = -1f, inclina = 2f, cabeca = -1.6f, capa = 34f), fim - 4 to reza.copy(maoY = -1f, inclina = 2f, cabeca = -1.6f, capa = 40f, onda = 7f), fim to g)
            }
            // Um corte atrás do outro, sem parar.
            GestoDaLuta.DANCA -> {
                val chaves = ArrayList<Pair<Number, PoseDaLuta>>()
                chaves += 0 to g
                chaves += (c - 1f) to g.copy(maoX = -6f, maoY = -8f, arma = -80f, outraX = -5f, outraY = -6f, outra = -70f, inclina = -8f, desce = 4f)
                var q = c
                var i = 0
                while (q < fim - 4f) {
                    chaves += when (i % 4) {
                        0 -> q to g.copy(maoX = 14f, maoY = 4f, arma = 110f, outraX = -4f, outraY = -5f, outra = -60f, inclina = 20f, desce = 4.8f, peF = 10f, peT = -8f, capa = 60f, onda = q, avanca = 3f, volta = i / 4 * 360f)
                        1 -> q to g.copy(maoX = 3f, maoY = 10f, arma = 160f, outraX = 16f, outraY = 2f, outra = 104f, inclina = 16f, desce = 4.8f, peF = 6f, peT = -6f, capa = 50f, onda = q, avanca = 3f, volta = i / 4 * 360f)
                        2 -> q to g.copy(maoX = 11f, maoY = -9f, arma = 24f, outraX = 9f, outraY = 9f, outra = 150f, inclina = -3f, desce = 1.6f, peF = 9f, peT = -7f, capa = 40f, onda = q, avanca = 2f, volta = i / 4 * 360f)
                        else -> q to g.copy(maoX = 13f, maoY = 2f, arma = 90f, outraX = -6f, outraY = 3f, outra = -90f, inclina = 6f, desce = 4f, capa = 76f, onda = q, avanca = 3f, volta = i / 4 * 360f + 200f)
                    }
                    q += 2.4f
                    i++
                }
                val voltas = ((i + 3) / 4) * 360f
                chaves += (fim - 3f) to g.copy(maoX = 12f, maoY = 8f, arma = 128f, outraX = -6f, outraY = 0f, outra = -100f, inclina = 24f, desce = 7.2f, peF = 14f, peT = -11f, capa = 40f, onda = q, avanca = 3f, volta = voltas)
                chaves += fim to g.copy(volta = voltas)
                Movimento(*chaves.toTypedArray())
            }
            // Agacha e arma alguma coisa no chão, com a outra mão.
            GestoDaLuta.ARMAR -> Movimento(
                0 to g, c - 2 to g.copy(inclina = 24f, desce = 9.6f, peF = 6f, peT = -7f, outraX = 6f, outraY = 8f, livre = true),
                c to g.copy(maoX = 1f, maoY = 6f, inclina = 34f, desce = 11.2f, peF = 6f, peT = -8f, outraX = 10f, outraY = 11f, livre = true, capa = 30f),
                fim - 5 to g.copy(maoX = 1f, maoY = 6f, inclina = 32f, desce = 11.2f, peF = 6f, peT = -8f, outraX = 9f, outraY = 11f, livre = true, capa = 20f, onda = 3f), fim to g,
            )
            // Some num lugar e aparece no outro: o corpo afina e estica.
            GestoDaLuta.PASSO -> Movimento(
                0 to g, c - 1 to g.copy(inclina = 22f, desce = 8f, estica = -0.12f, capa = 20f), c to g.copy(inclina = 26f, estica = 0.4f, peF = 8f, peT = -9f, capa = 85f),
                c + 2 to g.copy(inclina = 20f, desce = 8f, peF = 8f, peT = -8f, capa = 70f, onda = 1f), fim to g,
            )
        }
    }

    /** A arma no ponto mais alto do salto, com as pernas encolhidas. */
    private fun noAlto(g: PoseDaLuta) = g.copy(maoX = 1f, maoY = -14f, arma = -48f, outraX = 4f, outraY = -8f, inclina = -4f, desce = 0f, peF = 7f, peT = -4f, sobeF = 7f, sobeT = 5f, capa = 80f)

    /** A arma erguida para o céu, do jeito de cada uma. */
    private fun erguida(g: PoseDaLuta, f: FamiliaDeArma): PoseDaLuta = when (f) {
        FamiliaDeArma.ARCO -> g.copy(outraX = 6f, outraY = -14f, arma = 0f, maoX = 0f, maoY = 9f)
        FamiliaDeArma.BESTA -> g.copy(maoX = 5f, maoY = -13f, arma = 6f, outraX = 2f, outraY = 9f)
        FamiliaDeArma.GRIMORIO -> g.copy(maoX = 8f, maoY = 3f, outraX = 5f, outraY = -14f, aberto = 1f)
        FamiliaDeArma.ADAGAS -> g.copy(maoX = 5f, maoY = -13f, arma = 14f, outraX = 7f, outraY = -13f, outra = -8f)
        FamiliaDeArma.MARTELO -> g.copy(maoX = 5f, maoY = -14f, arma = 2f, outraX = 9f, outraY = 3f)
        else -> g.copy(maoX = 5f, maoY = -14f, arma = 2f, outraX = -3f, outraY = 7f)
    }.copy(inclina = -8f, desce = 0f, peF = 3f, peT = -3f, cabeca = -1.6f, capa = 36f)

    /** O tiro forte do arco, com a mira [alta] graus para cima. */
    private fun tiroDoArco(g: PoseDaLuta, c: Float, fim: Float, alta: Float): Movimento {
        fun p(maoX: Float, corda: Float, inclina: Float) =
            g.copy(maoX = maoX, maoY = 0f, arma = 0f, outraX = 13f, outraY = 2f, corda = corda, inclina = inclina, desce = 7.2f, peF = 9f, peT = -10f).apontada(alta)
        return Movimento(
            0 to g, 3 to p(8f, 0.3f, 4f), c - 2 to p(-4f, 1f, -5f), c - 0.2f to p(-5f, 1f, -8f), c to p(-9f, 0f, -13f).copy(capa = -12f, avanca = -2f),
            c + 2 to p(-10f, 0f, -10f).copy(capa = 14f, onda = 1f, avanca = -2f), fim - 4 to p(-9f, 0f, -4f).copy(onda = 3f), fim to g,
        )
    }

    /** A magia lançada: a arma (ou a mão livre, com o livro aberto) junta força atrás e empurra para a frente. */
    private fun lancando(g: PoseDaLuta, c: Float, fim: Float, livro: Boolean): Movimento {
        val junta = if (livro) g.copy(maoX = 7f, maoY = 3f, aberto = 1f, outraX = -7f, outraY = -4f) else g.copy(maoX = 2f, maoY = -11f, arma = -26f, outraX = -4f, outraY = 2f)
        val vai = if (livro) g.copy(maoX = 7f, maoY = 4f, aberto = 1f, outraX = 16f, outraY = 1f) else g.copy(maoX = 14f, maoY = 2f, arma = 74f, outraX = 14f, outraY = 5f)
        return Movimento(
            0 to g, c - 1.2f to junta.copy(inclina = -14f, desce = 2.4f, peF = 1f, peT = -5f, estica = 0.06f, capa = 10f),
            c to vai.copy(inclina = 23f, desce = 6.4f, peF = 12f, peT = -10f, capa = 66f, avanca = 4f), fim - 5 to vai.copy(inclina = 20f, desce = 6.4f, peF = 12f, peT = -10f, capa = 30f, onda = 4f, avanca = 3f), fim to g,
        )
    }

    /** A pose do preparo do [gesto] no auge, enquanto a ult carrega: o corpo treme, e a capa sobe com a força. */
    fun carregando(gesto: GestoDaLuta, f: FamiliaDeArma, t: Float): PoseDaLuta {
        val p = gesto(gesto, f).em(gesto.contato - 1.2f)
        val treme = if ((t * 30f).toInt() % 2 == 0) 0.5f else -0.5f
        return p.copy(capa = 48f + 14f * sin(t * 9f), onda = t * 14f, maoX = p.maoX + treme, pulo = 0f)
    }

    /** No ar, no salto de uma habilidade ou da ult, de 0 a 1: sobe com a arma no alto e desce golpeando. */
    fun saltando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val desce = g.copy(maoX = 10f, maoY = 4f, arma = 128f, outraX = 9f, outraY = 5f, inclina = 26f, peF = 8f, peT = -8f, sobeF = 3f, sobeT = 6f, capa = 100f)
        return if (k < 0.7f) noAlto(g).copy(onda = k * 14f) else noAlto(g).ate(desce, (k - 0.7f) / 0.3f)
    }

    /** O golpe no chão de quem pousou, [q] quadros depois. */
    fun pousando(f: FamiliaDeArma, q: Float): PoseDaLuta = gesto(GestoDaLuta.PANCADA, f).em(GestoDaLuta.PANCADA.contato + q)

    /** Correndo curvado na investida, com as pernas a [fase]. */
    fun investindo(f: FamiliaDeArma, fase: Float): PoseDaLuta =
        gesto(GestoDaLuta.INVESTIDA, f).em(GestoDaLuta.INVESTIDA.contato.toFloat()).comPernasDe(correndo(f, fase, false)).copy(onda = fase * 2f)
}
