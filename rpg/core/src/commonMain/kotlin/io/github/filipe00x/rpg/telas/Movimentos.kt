package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.combate.Terceiro
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

/**
 * Um movimento do corpo da luta: os desenhos dele, e o quadro (de 1/30 s) em que cada um aparece. O desenho fica parado
 * até o próximo e a troca é seca, como nos bichos e nos moradores do mapa: é a pose segurada que mostra a força do golpe.
 * Só a volta do corpo, o avanço e o pulo andam a cada quadro.
 */
class Movimento internal constructor(private vararg val desenhos: Pair<Int, PoseDaLuta>) {
    /** Quantos quadros ele dura. */
    val quadros: Float get() = desenhos.last().first.toFloat()

    fun em(quadro: Float): PoseDaLuta {
        val q = floor(quadro + 0.01f).toInt()
        var i = desenhos.lastIndex
        while (i > 0 && desenhos[i].first > q) i--
        val (inicio, pose) = desenhos[i]
        val (fim, depois) = desenhos.getOrNull(i + 1) ?: return pose
        if (pose.volta == depois.volta && pose.pulo == depois.pulo && pose.avanca == depois.avanca) return pose
        val k = ((q - inicio) / (fim - inicio).toFloat()).coerceIn(0f, 1f)
        fun m(a: Float, b: Float) = a + (b - a) * k
        return pose.copy(volta = m(pose.volta, depois.volta), pulo = m(pose.pulo, depois.pulo), avanca = m(pose.avanca, depois.avanca))
    }
}

/**
 * Como o herói se mexe na luta: a guarda, a corrida e os golpes de cada família de arma, a esquiva, a dor, a poção, a
 * ult, a vitória. Cada família tem três golpes diferentes, um emendado no outro: o fim de um é o começo do seguinte.
 *
 * Um golpe tem o preparo (dois desenhos, o segundo com tudo recolhido), o contato (com o corpo todo jogado para a
 * frente), a passagem do ponto, que fica à vista, e a volta.
 */
object Movimentos {
    // ---- A guarda ----------------------------------------------------------------------------

    /** A guarda de cada família: a arma pronta do lado do corpo, sem cobrir o rosto. */
    fun guarda(f: FamiliaDeArma): PoseDaLuta = when (f) {
        FamiliaDeArma.ESPADA -> P(9f, 6f, 26f, outraX = 2f, outraY = 10f)
        FamiliaDeArma.LANCA -> P(2f, 8f, 66f)
        FamiliaDeArma.FORCADO -> P(3f, 7f, 64f)
        FamiliaDeArma.MACHADO -> P(9f, 6.4f, 24f)
        FamiliaDeArma.MARTELO -> P(9f, 6f, 24f, outraX = 5.9f, outraY = 6f)
        FamiliaDeArma.ADAGAS -> P(9f, 5f, 62f, outraX = 6f, outraY = 5f, outra = 68f, inclina = 8f, desce = 3.2f)
        FamiliaDeArma.ARCO -> P(-7f, 7f, 0f, outraX = 12f, outraY = 4.4f)
        FamiliaDeArma.BESTA -> P(8f, 5f, 90f, outraX = 12f, outraY = 5f)
        FamiliaDeArma.CAJADO -> P(9f, 5f, 0f)
        FamiliaDeArma.CETRO -> P(9f, 5f, 22f, outraX = 2f, outraY = 10f)
        FamiliaDeArma.GRIMORIO -> P(9f, 4f, 0f, outraX = 3f, outraY = 9f)
    }

    /** Uma pose de luta: os joelhos um pouco dobrados e os pés afastados. */
    @Suppress("FunctionName")
    private fun P(
        maoX: Float, maoY: Float, arma: Float, outraX: Float = 4f, outraY: Float = 9f, outra: Float = 0f,
        inclina: Float = 4f, desce: Float = 1.6f, peF: Float = 2.4f, peT: Float = -3.2f, capa: Float = 8f,
    ) = PoseDaLuta(maoX, maoY, arma, outraX, outraY, outra, inclina, desce, peF, peT, capa = capa)

    /** Em qual dos dois desenhos uma coisa que vai e volta está no instante [t], com [quadros] quadros em cada um. */
    private fun vez(t: Float, quadros: Int): Float = if ((t * 30f / quadros).toInt() % 2 == 0) 0f else 1f

    /** A guarda respirando no instante [t]: dois desenhos, com o corpo um pixel mais baixo no segundo. */
    fun parado(f: FamiliaDeArma, t: Float): PoseDaLuta = guarda(f).let { it.copy(desce = it.desce + 2.2f * vez(t, 12)) }

    /** Sem fôlego (pouca vida): curvado, ofegando. */
    fun cansado(f: FamiliaDeArma, t: Float): PoseDaLuta =
        guarda(f).let { it.copy(inclina = 12f, desce = 3.2f + 2.2f * vez(t, 7), cabeca = 1.6f, capa = 0f) }

    /**
     * A corrida, em quatro desenhos por volta, como no mapa: um pé na frente, as pernas juntas, o outro pé, juntas de novo.
     * [fase] em radianos (uma volta são dois passos); [paraTras], ele recua sem dar as costas ao alvo.
     */
    fun correndo(f: FamiliaDeArma, fase: Float, paraTras: Boolean): PoseDaLuta {
        val g = guarda(f)
        val q = floor(fase / (PI.toFloat() / 2f)).toInt().mod(4)
        val juntas = q % 2 == 1
        val lado = if (q < 2) 1f else -1f
        val sobeT = juntas && (q == 1) != paraTras
        return g.copy(
            inclina = if (paraTras) -8f else 10f, desce = if (juntas) 1f else 3.2f,
            peF = if (juntas) 0f else 7.8f * lado, peT = if (juntas) 0f else -7.8f * lado,
            sobeF = if (juntas && !sobeT) 4.4f else 0f, sobeT = if (sobeT) 4.4f else 0f,
            capa = if (paraTras) 0f else 36f, onda = q * 1.6f,
        )
    }

    /** O rolamento da esquiva, de 0 a 1: agacha, vira uma bola que dá a volta em quartos, e levanta. */
    fun esquivando(f: FamiliaDeArma, k: Float, paraTras: Boolean): PoseDaLuta {
        val g = guarda(f)
        val q = floor(k.coerceIn(0f, 0.999f) * 9f).toInt()
        val agachado = g.copy(maoX = 7f, maoY = 5f, arma = if (f == FamiliaDeArma.BESTA) 90f else 45f, inclina = if (paraTras) -12f else 16f, desce = 7.6f, peF = 5.2f, peT = -5.2f, capa = 36f)
        if (q < 2 || q == 8) return agachado
        val volta = 90f * (q / 2)
        return agachado.copy(bola = true, gira = if (paraTras) -volta else volta, pulo = if (q in 4..5) 3f else 1f)
    }

    /** O tranco de quem apanhou, de 0 (agora) a 1: o corpo vai para trás, e a arma cai. */
    fun apanhando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        if (k > 0.75f) return g.copy(inclina = -8f, desce = 3.2f, peF = 5.2f)
        return g.copy(
            maoX = 7.7f, maoY = 8f, arma = if (f == FamiliaDeArma.BESTA) 112f else 68f, outraX = if (f == FamiliaDeArma.ARCO) 11f else g.outraX, outraY = g.outraY + 2f,
            inclina = -18f, desce = 1f, peF = 5.2f, peT = 0f, sobeF = 2.4f, capa = -26f, avanca = -2f,
        )
    }

    /** Bebendo a poção, de 0 a 1: a outra mão leva o frasco à boca e a cabeça vai para trás, em goles. */
    fun bebendo(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        if (k < 0.12f || k > 0.9f) return g.copy(desce = 3.2f)
        val gole = (k * 9f).toInt() % 2
        return g.copy(
            maoX = 8f, maoY = 9f, arma = if (f == FamiliaDeArma.BESTA) 112f else 157f, outraX = 9f, outraY = -5f, outra = 0f,
            inclina = -8f, cabeca = -1.6f, desce = 1f + 2.2f * gole, aberto = 0f, livre = true,
        )
    }

    /** O salto da entrada, de 0 a 1: no ar com as pernas encolhidas, e cai agachado. */
    fun entrando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        if (k >= 0.85f) return g.copy(inclina = 18f, desce = 7.6f, peF = 7.8f, peT = -7.8f, capa = 45f)
        return g.copy(maoX = 0f, maoY = -9f, arma = if (f == FamiliaDeArma.BESTA) 60f else -46f, inclina = 10f, desce = 1f, peF = 5.2f, peT = -5.2f, sobeF = 4.4f, sobeT = 2.2f, capa = 60f)
    }

    /** A vitória: a arma no alto, um pulinho e a capa ao vento. */
    fun vitoria(f: FamiliaDeArma, t: Float): PoseDaLuta {
        val g = guarda(f)
        if (t < 0.1f) return g.copy(desce = 5.4f, inclina = 8f)
        val alto = when (f) {
            FamiliaDeArma.ARCO -> g.copy(outraX = 13f, outraY = -13f)
            FamiliaDeArma.BESTA -> g.copy(maoX = 9f, maoY = -12f, arma = 0f, outraX = 2f, outraY = 10f)
            FamiliaDeArma.GRIMORIO -> g.copy(maoX = 9f, maoY = -10f, outraX = 2f, outraY = 10f)
            FamiliaDeArma.ADAGAS -> g.copy(maoX = 9f, maoY = -12f, arma = 10f, outraX = 4f, outraY = -12f, outra = -10f)
            else -> g.copy(maoX = 9f, maoY = -13f, arma = 4f)
        }.copy(inclina = 0f, desce = 1f, peF = 2.6f, peT = -2.6f, capa = 27f)
        val salto = if (t < 0.6f) max(0f, sin((t - 0.1f) * 2f * PI.toFloat())) * 7f else 0f
        return alto.copy(pulo = salto, onda = t * 7f)
    }

    /** A queda, de 0 a 1: cambaleia, ajoelha e cai de lado. */
    fun caindo(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        val joelhos = g.copy(inclina = 18f, desce = 7.6f, maoX = 8f, maoY = 6f, arma = 112f, outraX = 4f, outraY = 9f, peF = 2.6f, peT = -5.2f, cabeca = 1.6f, capa = 0f)
        return when {
            k < 0.2f -> g.copy(inclina = -18f, desce = 1f, maoX = 8f, maoY = 8f, arma = 68f, peF = 5.2f, peT = -2.6f, capa = -18f)
            k < 0.7f -> joelhos
            else -> joelhos.copy(gira = 90f)
        }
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
            FamiliaDeArma.LANCA -> if (a.forma == FormaDoAtaque.ARCO || t == Terceiro.CEIFA) ceifa(g, posicao) else lanca(g, posicao, 18)
            FamiliaDeArma.FORCADO -> if (posicao == 3) revirada(g) else lanca(g, posicao, 16)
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
        val alto = g.copy(maoX = -1f, maoY = -11f, arma = -46f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -6f)
        val baixo = g.copy(maoX = 8f, maoY = 8f, arma = 158f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -8f)
        val atras = g.copy(maoX = -3f, maoY = 4.5f, arma = -90f, inclina = -16f, desce = 3.2f, peF = 0f, peT = -7.8f, capa = 0f)
        return when (n) {
            // De cima para baixo, em diagonal, com um passo.
            1 -> Movimento(
                0 to alto, 2 to alto.copy(arma = -68f, inclina = -18f, desce = 3.2f, peF = -2.6f, peT = -5.2f, capa = -16f),
                3 to g.copy(maoX = 13f, maoY = 2.2f, arma = 112f, inclina = 19f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 54f, avanca = 2f),
                5 to g.copy(maoX = 11.7f, maoY = 4.3f, arma = 135f, inclina = 19f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 38f, onda = 2f, avanca = 2f),
                7 to g.copy(maoX = 7.7f, maoY = 6.4f, arma = 157f, inclina = 16f, desce = 5.4f, peF = 7.8f, peT = -5.2f, capa = 20f, onda = 4f, avanca = 2f),
                10 to baixo.copy(inclina = 8f, peF = 5.2f, capa = 9f, avanca = 1f), 13 to baixo,
            )
            // De baixo para cima, abrindo o peito.
            2 -> Movimento(
                0 to baixo, 2 to baixo.copy(maoX = 4.6f, maoY = 6.4f, arma = 202f, desce = 5.4f),
                3 to g.copy(maoX = 11.7f, maoY = -2.7f, arma = 52f, inclina = 15f, desce = 1f, peF = 7.8f, peT = -5.2f, capa = 40f, avanca = 2f),
                5 to g.copy(maoX = 10f, maoY = -5.3f, arma = 22f, inclina = 15f, desce = 1f, estica = 0.05f, peF = 7.8f, peT = -5.2f, capa = 27f, onda = 2f, avanca = 2f),
                7 to g.copy(maoX = 10f, maoY = -5.3f, arma = 0f, inclina = 8f, desce = 1f, peF = 7.8f, peT = -5.2f, capa = 18f, onda = 4f, avanca = 2f),
                10 to g.copy(maoX = 9f, maoY = 1f, arma = 10f, inclina = 2f, peF = 2.6f, peT = -2.6f, capa = 9f, avanca = 1f), 13 to atras,
            )
            // O giro: a volta inteira com a lâmina deitada, um pulo, e ela desce com o corpo.
            else -> Movimento(
                0 to atras, 2 to g.copy(maoX = 11.5f, maoY = 5f, arma = 90f, inclina = 8f, desce = 3.2f, peF = 5.2f, peT = -5.2f, volta = 90f, capa = 40f),
                5 to alto.copy(inclina = 0f, volta = 360f, pulo = 3f, peF = 2.6f, peT = -2.6f, capa = 30f, avanca = 1f),
                6 to g.copy(maoX = 13f, maoY = 4.3f, arma = 130f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 58f, volta = 360f, avanca = 3f),
                9 to g.copy(maoX = 11.7f, maoY = 6.4f, arma = 137f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -7.8f, capa = 28f, onda = 3f, volta = 360f, avanca = 3f),
                12 to g.copy(maoX = 7f, maoY = 6.4f, arma = 68f, inclina = 8f, desce = 3.2f, peF = 5.2f, peT = -2.6f, capa = 9f, volta = 360f, avanca = 1f), 14 to alto.copy(volta = 360f),
            )
        }
    }

    /** A rapieira: estocadas retas, com o corpo atrás da ponta; a 3ª são duas seguidas. */
    private fun estocadaDaEspada(g: PoseDaLuta, n: Int): Movimento {
        val recua = g.copy(maoX = -1f, maoY = 3f, arma = 90f, inclina = -18f, desce = 3.2f, peF = -2.6f, peT = -7.8f, capa = -16f)
        val vai = g.copy(maoX = 14f, maoY = 2.2f, arma = 90f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 54f, avanca = 3f)
        val volta = g.copy(maoX = 9f, maoY = 4f, arma = 68f, inclina = 8f, desce = 3.2f, peF = 5.2f, peT = -5.2f, capa = 14f, avanca = 1f)
        return when (n) {
            1 -> Movimento(0 to recua.copy(maoX = 3f, inclina = -8f, peF = 0f, capa = -6f), 2 to recua, 3 to vai, 5 to vai.copy(onda = 2f, capa = 34f), 8 to volta, 13 to recua)
            2 -> Movimento(
                0 to recua.copy(maoX = 3f, maoY = 6f, arma = 100f, inclina = -8f, peF = 0f, capa = -6f), 2 to recua.copy(maoY = 7f, arma = 108f, desce = 5.4f),
                3 to vai.copy(maoY = 0f, arma = 70f), 5 to vai.copy(maoY = 0f, arma = 70f, onda = 2f, capa = 34f), 8 to volta, 13 to recua,
            )
            else -> Movimento(
                0 to recua, 3 to vai, 4 to recua.copy(peF = 5.2f, avanca = 2f),
                6 to vai.copy(inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, capa = 63f, avanca = 5f),
                9 to vai.copy(inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, capa = 36f, onda = 3f, avanca = 5f), 12 to volta, 14 to recua,
            )
        }
    }

    /** A lança (e o forcado): a estocada do quadril, a que sobe do chão e a longa, com o corpo esticado. */
    private fun lanca(g: PoseDaLuta, n: Int, fim: Int): Movimento {
        val recolhe = g.copy(maoX = 2f, maoY = 5f, arma = 90f, inclina = -8f, desce = 1f, peF = 2.6f, peT = -5.2f, capa = -8f)
        val toda = g.copy(maoX = -1f, maoY = 4.3f, arma = 90f, inclina = -18f, desce = 3.2f, peF = 0f, peT = -7.8f, capa = -16f)
        val vai = g.copy(maoX = 11.7f, maoY = 3f, arma = 90f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 54f, avanca = 3f)
        val meia = g.copy(maoX = 6f, maoY = 5f, arma = 90f, inclina = 8f, desce = 1f, peF = 7.8f, peT = -5.2f, capa = 18f, onda = 3f, avanca = 2f)
        return when (n) {
            1 -> Movimento(0 to recolhe, 2 to toda, 3 to vai, 5 to vai.copy(capa = 36f, onda = 2f), 8 to meia, 12 to g, fim to recolhe)
            2 -> Movimento(
                0 to recolhe.copy(maoY = 7f, arma = 108f), 2 to toda.copy(maoY = 7f, arma = 112f, desce = 5.4f),
                3 to vai.copy(maoY = 1f, arma = 68f, desce = 1f), 5 to vai.copy(maoY = 1f, arma = 68f, desce = 1f, capa = 36f, onda = 2f), 8 to meia.copy(arma = 68f), 12 to g, fim to recolhe,
            )
            else -> Movimento(
                0 to toda, 2 to toda.copy(desce = 5.4f, peF = -2.6f, peT = -10.4f, capa = -22f),
                3 to vai.copy(maoX = 13f, inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, capa = 63f, avanca = 5f),
                6 to vai.copy(maoX = 13f, inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, capa = 40f, onda = 2f, avanca = 5f), 10 to meia, 14 to g, fim to recolhe,
            )
        }
    }

    /** O 3º do forcado: enterra os dentes embaixo e joga o alvo para cima, como feno. */
    private fun revirada(g: PoseDaLuta) = Movimento(
        0 to g.copy(maoX = 3f, maoY = 7f, arma = 112f, inclina = 8f, desce = 3.2f, peT = -5.2f), 2 to g.copy(maoX = 0f, maoY = 7f, arma = 112f, inclina = 8f, desce = 5.4f, peF = 0f, peT = -7.8f),
        3 to g.copy(maoX = 11.7f, maoY = 6f, arma = 112f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -5.2f, capa = 45f, avanca = 3f),
        5 to g.copy(maoX = 11f, maoY = 0f, arma = 45f, inclina = 0f, desce = 1f, peF = 10.4f, peT = -5.2f, capa = 27f, onda = 2f, avanca = 3f),
        7 to g.copy(maoX = 10f, maoY = -9f, arma = 12f, inclina = -16f, desce = 1f, estica = 0.05f, peF = 7.8f, peT = -5.2f, capa = 9f, avanca = 2f),
        12 to g, 16 to g,
    )

    /** A alabarda: varre de lado a lado, com o cabo comprido. */
    private fun ceifa(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -1f, maoY = -11f, arma = -46f, inclina = -8f, desce = 1f, peF = 0f, peT = -5.2f, capa = -6f)
        val baixo = g.copy(maoX = 5f, maoY = 7f, arma = 180f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -8f)
        return if (n == 2) {
            Movimento(
                0 to baixo, 2 to baixo.copy(maoX = 2f, arma = 205f, desce = 5.4f), 3 to g.copy(maoX = 11.7f, maoY = 0f, arma = 68f, inclina = 15f, desce = 1f, peF = 10.4f, peT = -5.2f, capa = 45f, avanca = 2f),
                5 to g.copy(maoX = 10f, maoY = -4f, arma = 22f, inclina = 8f, desce = 1f, estica = 0.05f, peF = 7.8f, peT = -5.2f, capa = 27f, onda = 2f, avanca = 2f), 11 to g, 18 to alto,
            )
        } else {
            val grande = n == 3
            Movimento(
                0 to alto, 2 to alto.copy(arma = -68f, inclina = -18f, desce = 3.2f, peT = -7.8f, capa = -16f),
                3 to g.copy(maoX = 12f, maoY = 3f, arma = 112f, inclina = if (grande) 29f else 20f, desce = 3.2f, peF = if (grande) 13f else 10.4f, peT = -7.8f, capa = 56f, avanca = 3f),
                5 to g.copy(maoX = 10f, maoY = 5f, arma = 135f, inclina = 20f, desce = 5.4f, peF = if (grande) 13f else 10.4f, peT = -7.8f, capa = 34f, onda = 2f, avanca = 3f),
                12 to if (grande) g else baixo.copy(inclina = 8f, peF = 5.2f, capa = 9f), 18 to if (grande) alto else baixo,
            )
        }
    }

    /** O machado: a pancada de cima, a subida de trás e o rodopio de duas voltas. */
    private fun machado(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -1f, maoY = -11f, arma = -46f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -6f)
        val baixo = g.copy(maoX = 5f, maoY = 7f, arma = 180f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -8f)
        val lado = g.copy(maoX = -3f, maoY = 4.5f, arma = -90f, inclina = -16f, desce = 3.2f, peF = 0f, peT = -7.8f, capa = 0f)
        return when (n) {
            1 -> Movimento(
                0 to alto, 2 to alto.copy(arma = -68f, inclina = -8f, estica = 0.05f, peF = 2.6f, sobeF = 4.4f, peT = -2.6f, capa = -16f),
                4 to g.copy(maoX = 11.7f, maoY = 4.3f, arma = 112f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -5.2f, capa = 56f, avanca = 3f),
                6 to g.copy(maoX = 11f, maoY = 6f, arma = 130f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -5.2f, capa = 30f, onda = 2f, avanca = 3f),
                11 to g.copy(maoX = 9f, maoY = 4f, arma = 112f, inclina = 15f, desce = 3.2f, peF = 7.8f, peT = -5.2f, capa = 14f, avanca = 2f), 16 to baixo, 21 to baixo,
            )
            2 -> Movimento(
                0 to baixo, 2 to baixo.copy(maoX = 2f, arma = 210f, desce = 5.4f, peT = -7.8f),
                4 to g.copy(maoX = 11.7f, maoY = -1f, arma = 62f, inclina = 15f, desce = 1f, peF = 10.4f, peT = -5.2f, capa = 45f, avanca = 3f),
                6 to g.copy(maoX = 10f, maoY = -6f, arma = 12f, inclina = 0f, desce = 1f, estica = 0.05f, peF = 7.8f, peT = -5.2f, capa = 27f, onda = 2f, avanca = 2f),
                12 to g.copy(maoX = 9f, maoY = 2f, arma = 22f, peF = 5.2f, avanca = 1f), 17 to lado, 21 to lado,
            )
            else -> Movimento(
                0 to lado, 2 to lado.copy(desce = 7.6f, inclina = -8f),
                3 to g.copy(maoX = 11.5f, maoY = 5f, arma = 90f, desce = 3.2f, inclina = 8f, peF = 5.2f, peT = -5.2f, volta = 90f, capa = 60f),
                10 to g.copy(maoX = 12f, maoY = 5f, arma = 118f, inclina = 20f, desce = 5.4f, peF = 13f, peT = -7.8f, capa = 60f, volta = 720f, avanca = 4f),
                12 to g.copy(maoX = 11f, maoY = 6f, arma = 130f, inclina = 20f, desce = 5.4f, peF = 13f, peT = -7.8f, capa = 28f, onda = 2f, volta = 720f, avanca = 4f),
                17 to g.copy(volta = 720f, desce = 3.2f), 21 to alto.copy(volta = 720f),
            )
        }
    }

    /** O 3º do machado das duas luas: joga o machado e fica com a mão aberta, à espera dele. */
    private fun arremesso(g: PoseDaLuta) = Movimento(
        0 to g.copy(maoX = -1f, maoY = -11f, arma = -46f, inclina = -8f, desce = 1f, peF = 0f, peT = -5.2f, capa = -6f),
        2 to g.copy(maoX = -1f, maoY = -11f, arma = -68f, inclina = -18f, desce = 3.2f, peF = 2.6f, sobeF = 4.4f, peT = -5.2f, capa = -16f),
        4 to g.copy(maoX = 14f, maoY = 0f, arma = 90f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 56f, avanca = 3f),
        8 to g.copy(maoX = 13f, maoY = -2f, arma = 68f, inclina = 15f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 20f, onda = 3f, avanca = 2f), 21 to g,
    )

    /** O martelo: a marretada, a pancada com o escudo e o salto que faz a terra tremer. */
    private fun martelo(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -1f, maoY = -11f, arma = -46f, outraX = 6f, outraY = 5f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -6f)
        val recuado = g.copy(maoX = -3f, maoY = 5f, arma = -80f, outraX = 8.6f, outraY = 5f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = 0f)
        return when (n) {
            1 -> Movimento(
                0 to alto, 2 to alto.copy(arma = -62f, estica = 0.05f, peF = 2.6f, sobeF = 4.4f, capa = -14f),
                3 to g.copy(maoX = 11.7f, maoY = 4.3f, arma = 118f, outraX = 6f, outraY = 6f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -5.2f, capa = 56f, avanca = 3f),
                5 to g.copy(maoX = 11f, maoY = 6f, arma = 130f, outraX = 6f, outraY = 6f, inclina = 20f, desce = 7.6f, peF = 10.4f, peT = -5.2f, capa = 26f, onda = 2f, avanca = 3f),
                10 to g.copy(maoX = 9f, maoY = 5f, arma = 90f, inclina = 15f, desce = 3.2f, peF = 7.8f, peT = -5.2f, capa = 14f, avanca = 2f), 16 to recuado, 22 to recuado,
            )
            // A pancada com o escudo: o corpo inteiro entra atrás dele.
            2 -> Movimento(
                0 to recuado, 2 to recuado.copy(outraX = 6f, inclina = -18f, desce = 3.2f, peT = -7.8f, capa = -10f),
                3 to g.copy(maoX = -1f, maoY = 6f, arma = -68f, outraX = 15f, outraY = 2f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -10.4f, capa = 56f, avanca = 5f),
                6 to g.copy(maoX = -1f, maoY = 6f, arma = -68f, outraX = 14f, outraY = 3f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -10.4f, capa = 28f, onda = 2f, avanca = 5f),
                11 to g.copy(outraX = 10f, peF = 5.2f, avanca = 2f), 16 to alto, 22 to alto,
            )
            // Agacha, sobe com o martelo no alto e cai com ele.
            else -> Movimento(
                0 to alto.copy(desce = 7.6f, inclina = 0f), 1 to alto.copy(inclina = 0f, estica = 0.05f, peF = 2.6f, peT = -2.6f, sobeF = 4.4f, sobeT = 2.2f, pulo = 5f, capa = 36f),
                3 to alto.copy(arma = -30f, inclina = 8f, estica = 0.05f, peF = 5.2f, peT = -2.6f, sobeF = 4.4f, sobeT = 4.4f, pulo = 8f, capa = 63f),
                4 to g.copy(maoX = 11f, maoY = 7f, arma = 135f, outraX = 6f, outraY = 6f, inclina = 20f, desce = 7.6f, peF = 7.8f, peT = -7.8f, estica = -0.05f, capa = 63f),
                6 to g.copy(maoX = 11f, maoY = 7f, arma = 135f, outraX = 6f, outraY = 6f, inclina = 20f, desce = 7.6f, peF = 7.8f, peT = -7.8f, capa = 20f, onda = 2f),
                14 to g.copy(desce = 3.2f, peF = 5.2f), 22 to alto,
            )
        }
    }

    /** As adagas: uma mão, a outra, e o passo que atravessa o alvo com as duas. */
    private fun adagas(g: PoseDaLuta, n: Int): Movimento {
        val direita = g.copy(maoX = -1f, maoY = -9f, arma = -50f, outraX = 9f, outraY = 5f, outra = 68f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -6f)
        val esquerda = g.copy(maoX = 9f, maoY = 6f, arma = 112f, outraX = 3f, outraY = 2f, outra = -45f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -6f)
        val juntas = g.copy(maoX = 0f, maoY = 5f, arma = 112f, outraX = 4f, outraY = 4f, outra = 112f, inclina = 20f, desce = 7.6f, peF = 2.6f, peT = -7.8f, capa = 10f)
        return when (n) {
            1 -> Movimento(
                0 to direita, 2 to g.copy(maoX = 14f, maoY = 1f, arma = 90f, outraX = 7f, outraY = 6f, outra = 68f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 54f, avanca = 3f),
                3 to g.copy(maoX = 12.5f, maoY = 5f, arma = 135f, outraX = 6f, outraY = 5f, outra = 45f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 38f, onda = 2f, avanca = 3f), 6 to esquerda.copy(inclina = 8f, peF = 5.2f, avanca = 1f), 9 to esquerda,
            )
            2 -> Movimento(
                0 to esquerda, 2 to g.copy(maoX = 7f, maoY = 7f, arma = 135f, outraX = 15f, outraY = 1f, outra = 90f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 54f, avanca = 3f),
                3 to g.copy(maoX = 5f, maoY = 6f, arma = 112f, outraX = 14f, outraY = 5f, outra = 135f, inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -5.2f, capa = 38f, onda = 2f, avanca = 3f), 6 to juntas.copy(inclina = 8f, desce = 5.4f, peF = 5.2f, avanca = 1f), 9 to juntas,
            )
            else -> Movimento(
                0 to juntas, 2 to g.copy(maoX = 14f, maoY = -1f, arma = 68f, outraX = 14f, outraY = 5f, outra = 112f, inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, capa = 63f, avanca = 4f),
                4 to g.copy(maoX = 13f, maoY = 3f, arma = 112f, outraX = 3f, outraY = 3f, outra = -90f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -10.4f, capa = 34f, onda = 2f, avanca = 3f), 7 to g, 9 to direita,
            )
        }
    }

    /** O arco: a mão puxa a corda até o rosto, solta, e busca outra flecha nas costas; na 3ª, ele se ajoelha e o tiro o joga para trás. */
    private fun arco(g: PoseDaLuta, n: Int): Movimento {
        val arma = g.copy(maoX = 7f, maoY = 1f, arma = 0f, outraX = 14.1f, outraY = 1f, inclina = 0f, desce = 1f, peF = 2.6f, peT = -5.2f, corda = 0.5f)
        val busca = g.copy(maoX = -8f, maoY = -5f, outraX = 12.6f, outraY = 5f, inclina = 4f, desce = 3.2f, peF = 2.6f, peT = -2.6f, corda = 0f)
        if (n < 3) return Movimento(
            0 to arma, 2 to arma.copy(maoX = 1f, corda = 1f, inclina = -8f, outraX = 16f), 3 to arma.copy(maoX = -8f, maoY = 0f, corda = 0f, inclina = -8f, outraX = 16f, capa = 18f, avanca = -1f),
            9 to busca, 14 to g.copy(maoX = 4f, maoY = 4f), 18 to arma,
        )
        val ajoelha = arma.copy(desce = 7.6f, peF = 5.2f, peT = -10.4f)
        return Movimento(
            0 to ajoelha, 2 to ajoelha.copy(maoX = 1f, corda = 1f, inclina = -8f, outraX = 16f),
            5 to arma.copy(maoX = -8f, maoY = -1f, corda = 0f, inclina = -18f, outraX = 16f, estica = 0.05f, peF = 7.8f, sobeF = 4.4f, peT = 0f, sobeT = 2.2f, pulo = 4f, capa = -18f),
            8 to arma.copy(maoX = -8f, maoY = 1f, corda = 0f, inclina = 8f, desce = 5.4f, peF = 5.2f, peT = -7.8f, capa = 36f), 11 to busca, 15 to g.copy(maoX = 4f, maoY = 4f), 18 to arma,
        )
    }

    /** A besta: mira, o coice joga os braços para cima, e a corda volta com o arco no chão. */
    private fun besta(g: PoseDaLuta, n: Int): Movimento {
        val mira = g.copy(maoX = 11f, maoY = 1f, arma = 90f, outraX = 13.5f, outraY = 2f, inclina = 4f, desce = 1f, peF = 2.6f, peT = -5.2f)
        val coice = if (n == 3) mira.copy(maoX = 8f, maoY = -3f, arma = 45f, outraX = 11f, outraY = -1f, inclina = -18f, sobeF = 4.4f, capa = -20f, avanca = -3f) else mira.copy(maoX = 9f, maoY = 0f, arma = 68f, outraX = 11.5f, outraY = 1f, inclina = -15f, capa = -14f, avanca = -2f)
        val armando = g.copy(maoX = 9f, maoY = 7f, arma = 135f, outraX = 11.5f, outraY = 7f, inclina = 10f, desce = 5.4f, peF = 5.2f)
        return Movimento(
            0 to mira, 2 to coice, 5 to mira.copy(inclina = -6f, avanca = -1f), 9 to armando, 13 to armando.copy(outraX = 7f, outraY = 4f, inclina = 4f), 17 to armando, 20 to mira, 24 to mira,
        )
    }

    /** O cajado: a estocada de magia, a varrida de baixo e a pancada do alto com as duas mãos. */
    private fun cajado(g: PoseDaLuta, n: Int): Movimento {
        val junta = g.copy(maoX = 8f, maoY = 2f, arma = 0f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -8f)
        val vai = g.copy(maoX = 11.7f, maoY = 0f, arma = 45f, inclina = 15f, desce = 1f, peF = 7.8f, peT = -7.8f, capa = 54f, avanca = 2f)
        val fica = g.copy(maoX = 9f, maoY = 4f, arma = 22f, inclina = 8f, desce = 1f, peF = 5.2f, peT = -3f, capa = 16f, onda = 2f, avanca = 1f)
        return when (n) {
            1 -> Movimento(0 to junta, 2 to junta.copy(maoX = 7f, maoY = 3f, arma = -22f, desce = 3.2f, inclina = -10f, peT = -5.2f, capa = -16f), 3 to vai, 5 to vai.copy(capa = 30f, onda = 2f), 9 to fica, 15 to g, 21 to g)
            2 -> Movimento(
                0 to g.copy(maoX = 9f, maoY = 6f, arma = 135f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -8f), 2 to g.copy(maoX = 7f, maoY = 6f, arma = 157f, inclina = -10f, desce = 5.4f, peF = 0f, peT = -5.2f, capa = -14f),
                3 to vai.copy(maoY = 1f, arma = 68f), 5 to vai.copy(maoY = -1f, arma = 45f, capa = 30f, onda = 2f), 9 to fica, 15 to g, 21 to g,
            )
            else -> Movimento(
                0 to g.copy(maoX = 9f, maoY = -5f, arma = 0f, inclina = -4f, desce = 1f, peF = 0f, peT = -2.6f), 2 to g.copy(maoX = 9f, maoY = -10f, arma = -10f, inclina = -8f, desce = 1f, estica = 0.05f, peF = 0f, peT = -2.6f, capa = 14f),
                3 to vai.copy(maoY = 3f, arma = 68f, inclina = 20f, desce = 5.4f, peF = 10.4f, capa = 60f, avanca = 3f), 6 to vai.copy(maoY = 3f, arma = 68f, inclina = 20f, desce = 5.4f, peF = 10.4f, capa = 28f, onda = 2f, avanca = 3f), 12 to fica, 17 to g, 21 to g,
            )
        }
    }

    /** O sopro do cajado do dragão: a cabeça do cajado cospe fogo, e o corpo segura o coice. */
    private fun sopro(g: PoseDaLuta): Movimento {
        val sopra = g.copy(maoX = 11.7f, maoY = 3f, arma = 90f, inclina = 15f, desce = 3.2f, peF = 7.8f, peT = -7.8f, capa = 45f)
        val coice = sopra.copy(maoX = 10.4f, inclina = 12f, onda = 2f)
        return Movimento(
            0 to g.copy(maoX = 7f, maoY = 3f, arma = 0f, inclina = -8f, capa = -8f), 2 to g.copy(maoX = 6f, maoY = 3f, arma = -22f, inclina = -12f, desce = 3.2f, capa = -16f),
            3 to sopra, 6 to coice, 9 to sopra, 12 to coice, 15 to g, 21 to g,
        )
    }

    /** O cetro: o golpe de luz, o de volta e o selo, com as duas mãos no alto. */
    private fun cetro(g: PoseDaLuta, n: Int): Movimento {
        val alto = g.copy(maoX = -1f, maoY = -10f, arma = -46f, inclina = -8f, desce = 1f, peF = 0f, peT = -3f, capa = -8f)
        val aponta = g.copy(maoX = 13f, maoY = 0f, arma = 68f, inclina = 15f, desce = 1f, peF = 7.8f, peT = -5.2f, capa = 45f, avanca = 2f)
        val fica = g.copy(maoX = 10.4f, maoY = 4f, arma = 45f, inclina = 8f, desce = 1f, peF = 5.2f, peT = -2.6f, capa = 14f, onda = 2f, avanca = 1f)
        return when (n) {
            1 -> Movimento(0 to alto, 2 to aponta, 4 to aponta.copy(capa = 27f, onda = 2f), 8 to fica, 13 to g, 18 to g)
            2 -> Movimento(
                0 to g.copy(maoX = 7f, maoY = 7f, arma = 157f, inclina = -8f, desce = 3.2f, peF = 0f, peT = -5.2f, capa = -8f), 2 to aponta.copy(maoY = -1f, arma = 45f), 4 to aponta.copy(maoY = -2f, arma = 45f, capa = 27f, onda = 2f), 8 to fica, 13 to g, 18 to g,
            )
            else -> Movimento(
                0 to g.copy(maoX = 9f, maoY = 2f, arma = 0f, outraX = 9f, outraY = 3f, desce = 5.4f, inclina = 4f),
                2 to g.copy(maoX = 9f, maoY = -12f, arma = 0f, outraX = 4f, outraY = -11f, inclina = 0f, desce = 1f, estica = 0.05f, peF = 2.6f, peT = -2.6f, capa = 27f),
                6 to g.copy(maoX = 9f, maoY = -12f, arma = 0f, outraX = 4f, outraY = -11f, inclina = 0f, desce = 1f, peF = 2.6f, peT = -2.6f, capa = 27f, onda = 2f), 11 to g, 18 to g,
            )
        }
    }

    /** O grimório: o livro aberto na altura do peito, e a outra mão empurra, ergue e agarra a sombra. */
    private fun grimorio(g: PoseDaLuta, n: Int): Movimento {
        val le = g.copy(maoX = 4f, maoY = 6f, aberto = 1f, outraX = 4f, outraY = 3f, inclina = 0f, desce = 1f)
        val empurra = le.copy(outraX = 16f, outraY = 0f, inclina = 15f, peF = 7.8f, peT = -5.2f, capa = 45f, avanca = 3f)
        return when (n) {
            1 -> Movimento(0 to le.copy(outraX = 2f, outraY = 0f, inclina = -8f, peF = 0f, capa = -8f), 2 to empurra, 4 to empurra.copy(capa = 27f, onda = 2f), 9 to le.copy(outraX = 6f, avanca = 1f), 14 to le, 19 to le)
            2 -> Movimento(
                0 to le.copy(outraX = 8f, outraY = 9f, inclina = 8f, desce = 5.4f), 2 to empurra.copy(outraX = 15f, outraY = -8f, inclina = 6f, estica = 0.05f), 4 to empurra.copy(outraX = 15f, outraY = -8f, inclina = 6f, capa = 27f, onda = 2f),
                9 to le.copy(outraX = 6f, avanca = 1f), 14 to le, 19 to le,
            )
            else -> Movimento(
                0 to le.copy(outraX = 4f, outraY = -11f, inclina = -8f, estica = 0.05f), 2 to empurra.copy(outraY = 2f, inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -7.8f, capa = 60f, avanca = 4f),
                // Fecha a mão e puxa: a sombra vem com ela.
                5 to le.copy(outraX = 9f, outraY = 3f, inclina = -8f, desce = 3.2f, peF = 7.8f, peT = -5.2f, capa = 0f, avanca = 2f), 11 to le, 19 to le,
            )
        }
    }

    // ---- As habilidades e as ults ------------------------------------------------------------

    /**
     * O movimento do [gesto] com uma arma da família [f]: o preparo até o quadro [GestoDaLuta.contato], quando a
     * habilidade sai, e a pose do fim, que fica à vista até o quadro [GestoDaLuta.quadros]. É um golpe normal com mais
     * preparo e o corpo mais longe.
     */
    fun gesto(gesto: GestoDaLuta, f: FamiliaDeArma): Movimento {
        val g = guarda(f)
        val c = gesto.contato
        val fim = gesto.quadros
        val livro = f == FamiliaDeArma.GRIMORIO
        val arco = f == FamiliaDeArma.ARCO
        val besta = f == FamiliaDeArma.BESTA
        // Toda recolhida atrás da cabeça, com o peso na perna de trás.
        val recolhida = g.copy(maoX = -1f, maoY = -11f, arma = -68f, inclina = -18f, desce = 3.2f, peF = -2.6f, peT = -5.2f, capa = -16f)
        val estende = g.copy(desce = 5.4f, inclina = 29f, peF = 13f, peT = -10.4f, capa = 63f, avanca = 5f)
        return when (gesto) {
            // A lâmina vai toda para trás e varre a frente com o corpo inteiro.
            GestoDaLuta.CORTE -> Movimento(
                0 to recolhida.copy(arma = -46f, inclina = -8f, desce = 1f, peF = 0f), 3 to recolhida.copy(desce = 5.4f),
                c to estende.copy(maoX = 13f, maoY = 2.2f, arma = 112f), c + 2 to estende.copy(maoX = 11f, maoY = 6f, arma = 137f, inclina = 20f, capa = 45f, onda = 1.6f),
                fim - 5 to g.copy(maoX = 8f, maoY = 7f, arma = 157f, inclina = 15f, desce = 5.4f, peF = 7.8f, peT = -5.2f, capa = 18f, avanca = 2f), fim to g,
            )
            // O corte que volta: a lâmina sai de baixo, de onde o primeiro parou, e sobe rasgando até o alto da frente.
            GestoDaLuta.REVES -> Movimento(
                0 to g.copy(maoX = 8f, maoY = 7f, arma = 157f, inclina = 15f, desce = 5.4f, peF = 7.8f, peT = -5.2f, capa = 18f), 2 to g.copy(maoX = 4f, maoY = 8f, arma = 180f, inclina = 8f, desce = 7.6f, peF = 5.2f, peT = -7.8f, capa = -10f),
                c to estende.copy(maoX = 12f, maoY = -5f, arma = 45f, inclina = 15f, desce = 1f, estica = 0.05f, peT = -10.4f), c + 2 to estende.copy(maoX = 9f, maoY = -10f, arma = 0f, inclina = 6f, desce = 1f, capa = 45f, onda = 1.6f),
                fim - 4 to g.copy(maoX = 5f, maoY = -9f, arma = -22f, inclina = 0f, desce = 1f, peF = 7.8f, peT = -5.2f, capa = 18f, avanca = 2f), fim to g,
            )
            // Encolhe, e roda como um pião.
            GestoDaLuta.GIRO -> Movimento(
                0 to g.copy(maoX = -3f, maoY = 4.5f, arma = -90f, inclina = -16f, desce = 3.2f, peF = 0f, peT = -7.8f), 2 to g.copy(maoX = -3f, maoY = 4.5f, arma = -90f, inclina = -8f, desce = 7.6f, peF = 2.6f, peT = -7.8f, capa = -10f),
                c to g.copy(maoX = 11.5f, maoY = 5f, arma = 90f, desce = 3.2f, inclina = 8f, peF = 5.2f, peT = -5.2f, volta = 90f, capa = 60f),
                fim - 7 to estende.copy(maoX = 12f, maoY = 5f, arma = 118f, inclina = 20f, volta = 720f),
                fim - 4 to estende.copy(maoX = 11f, maoY = 6f, arma = 130f, inclina = 20f, capa = 27f, onda = 1.6f, volta = 720f, avanca = 3f), fim to g.copy(volta = 720f),
            )
            // O corpo inteiro vai atrás da ponta.
            GestoDaLuta.ESTOCADA -> Movimento(
                0 to g.copy(maoX = 2f, maoY = 5f, arma = 90f, inclina = -8f, peF = 2.6f, peT = -5.2f), 2 to g.copy(maoX = -1f, maoY = 4.3f, arma = 90f, inclina = -18f, desce = 5.4f, peF = -2.6f, peT = -10.4f, capa = -20f),
                c to estende.copy(maoX = 14f, maoY = 3f, arma = 90f, peT = -13f, avanca = 6f), c + 3 to estende.copy(maoX = 14f, maoY = 3f, arma = 90f, peT = -13f, capa = 36f, onda = 1.6f, avanca = 6f), fim - 3 to g.copy(maoX = 6f, maoY = 5f, arma = 90f, inclina = 8f, peF = 7.8f, peT = -5.2f, avanca = 2f), fim to g,
            )
            GestoDaLuta.TRES_ESTOCADAS -> {
                val volta = g.copy(maoX = 2f, maoY = 4.3f, arma = 90f, inclina = -8f, desce = 3.2f, peF = 5.2f, peT = -7.8f, capa = 18f, avanca = 2f)
                val vai = estende.copy(maoX = 13f, maoY = 3f, arma = 90f, inclina = 20f, desce = 3.2f, peF = 10.4f, capa = 54f, avanca = 3f)
                Movimento(
                    0 to volta.copy(avanca = 0f), 2 to volta.copy(maoX = -1f, inclina = -18f, avanca = 0f), c to vai, c + 2 to volta, c + 4 to vai.copy(maoY = 0f, arma = 68f, desce = 1f), c + 6 to volta,
                    c + 8 to vai.copy(inclina = 29f, desce = 5.4f, peF = 13f, peT = -13f, avanca = 5f), fim - 4 to volta.copy(inclina = 8f), fim to g,
                )
            }
            // Corre curvado, com a arma na frente; o fim da corrida é um golpe.
            GestoDaLuta.INVESTIDA -> Movimento(
                0 to g.copy(maoX = 2f, maoY = 5f, arma = 90f, inclina = 8f, desce = 7.6f, peF = 5.2f, peT = -7.8f), c to estende.copy(maoX = 12f, maoY = 4f, arma = 90f, desce = 3.2f, peT = -10.4f, sobeT = 4.4f, avanca = 0f),
                fim - 4 to estende.copy(maoX = 12f, maoY = 4f, arma = 90f, capa = 40f, onda = 1.6f, avanca = 0f), fim to g,
            )
            // Agacha, salta com a arma no alto e desce com ela no chão.
            GestoDaLuta.SALTO -> Movimento(0 to g.copy(maoX = 7f, maoY = 5f, inclina = 16f, desce = 7.6f, peF = 5.2f, peT = -5.2f), c to noAlto(g), fim to noAlto(g))
            // A arma sobe, o corpo estica, e tudo desce no chão de uma vez.
            GestoDaLuta.PANCADA -> Movimento(
                0 to g.copy(desce = 5.4f, inclina = 8f), 3 to recolhida.copy(arma = -46f, inclina = -8f, desce = 1f, peF = 0f),
                5 to recolhida.copy(inclina = -8f, desce = 1f, estica = 0.05f, peF = 5.2f, sobeF = 4.4f, pulo = 3f),
                c to estende.copy(maoX = 11f, maoY = 7f, arma = 137f, inclina = 20f, desce = 7.6f, peT = -7.8f, avanca = 3f),
                c + 3 to estende.copy(maoX = 11f, maoY = 7f, arma = 137f, inclina = 20f, desce = 7.6f, peT = -7.8f, capa = 22f, onda = 1.6f, avanca = 3f), fim - 4 to g.copy(maoX = 9f, maoY = 5f, arma = 90f, inclina = 15f, desce = 3.2f, peF = 7.8f, peT = -5.2f, avanca = 2f), fim to g,
            )
            // Joga a arma, e fica com a mão aberta à espera dela.
            GestoDaLuta.ARREMESSO -> Movimento(
                0 to recolhida.copy(arma = -46f, inclina = -8f, desce = 1f, peF = 0f), 3 to recolhida.copy(peF = 2.6f, sobeF = 4.4f),
                c to estende.copy(maoX = 14f, maoY = 0f, arma = 90f, inclina = 20f, semArma = true), fim - 6 to g.copy(maoX = 13f, maoY = -2f, inclina = 15f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 20f, avanca = 2f, semArma = true), fim to g.copy(semArma = true),
            )
            // Joga facas (ou pós, ou bombas) com a outra mão, sem largar a arma.
            GestoDaLuta.LANCAMENTO -> Movimento(
                0 to g.copy(outraX = 4f, outraY = -4f, outra = -45f, inclina = -8f, desce = 1f, livre = true), 2 to g.copy(outraX = 2f, outraY = -8f, outra = -68f, inclina = -18f, desce = 3.2f, peF = 2.6f, sobeF = 4.4f, peT = -5.2f, livre = true),
                c to estende.copy(outraX = 16f, outraY = 0f, outra = 90f, inclina = 20f, desce = 3.2f, avanca = 4f, livre = true),
                fim - 5 to g.copy(outraX = 13f, outraY = 5f, outra = 112f, inclina = 15f, desce = 3.2f, peF = 7.8f, peT = -5.2f, capa = 20f, avanca = 2f, livre = true), fim to g,
            )
            GestoDaLuta.TIRO -> when {
                arco -> tiroDoArco(g, c, fim, 0f)
                besta -> {
                    val mira = g.copy(maoX = 11f, maoY = 1f, arma = 90f, outraX = 13.5f, outraY = 2f, inclina = 8f, desce = 3.2f, peF = 7.8f, peT = -7.8f)
                    Movimento(
                        0 to g, 3 to mira, 6 to mira.copy(inclina = 15f, desce = 5.4f), c to mira.copy(maoX = 8f, maoY = -4f, arma = 45f, outraX = 11f, outraY = -2f, inclina = -18f, desce = 1f, sobeF = 4.4f, capa = -20f, avanca = -4f),
                        c + 4 to mira.copy(maoX = 9f, maoY = -1f, arma = 68f, outraX = 11.5f, outraY = 0f, inclina = -8f, avanca = -3f), fim - 3 to mira.copy(avanca = -1f), fim to g,
                    )
                }
                else -> lancando(g, c, fim, livro)
            }
            // Para o céu: a flecha (ou a magia) sobe, e cai mais adiante.
            GestoDaLuta.TIRO_PARA_CIMA -> if (arco) tiroDoArco(g, c, fim, 45f) else Movimento(
                0 to g.copy(desce = 3.2f, inclina = 8f), 3 to g.copy(maoX = 8f, maoY = 7f, arma = 68f, outraX = 9f, outraY = 7f, inclina = 15f, desce = 7.6f),
                c to g.copy(maoX = 9f, maoY = -11f, arma = 22f, outraX = 11f, outraY = -8f, inclina = -16f, desce = 1f, estica = 0.05f, peF = 5.2f, peT = -5.2f, capa = 27f),
                c + 3 to g.copy(maoX = 9f, maoY = -11f, arma = 22f, outraX = 11f, outraY = -8f, inclina = -16f, desce = 1f, peF = 5.2f, peT = -5.2f, capa = 14f), fim - 3 to g.copy(desce = 3.2f), fim to g,
            )
            // Salta para trás e atira no ar.
            GestoDaLuta.RECUO -> {
                val base = if (arco) g.copy(maoX = 1f, maoY = 1f, outraX = 16f, outraY = 1f, corda = 1f) else if (livro) g.copy(maoX = 4f, maoY = 6f, outraX = 16f, outraY = 0f, aberto = 1f) else g.copy(maoX = 11.7f, maoY = 1f, arma = 90f, outraX = 13.5f, outraY = 2f)
                val solta = if (arco) base.copy(maoX = -8f, corda = 0f) else base
                Movimento(
                    0 to g.copy(desce = 7.6f, inclina = 12f, peF = 5.2f, peT = -5.2f), c - 2 to base.copy(inclina = -8f, estica = 0.05f, desce = 1f, peF = 7.8f, peT = 0f, sobeF = 4.4f, sobeT = 4.4f, pulo = 5f, capa = -18f),
                    c to solta.copy(inclina = -18f, estica = 0.05f, desce = 1f, peF = 10.4f, peT = 0f, sobeF = 4.4f, sobeT = 4.4f, pulo = 7f, capa = -24f), c + 5 to solta.copy(inclina = 15f, desce = 7.6f, peF = 7.8f, peT = -7.8f, capa = 45f), fim - 2 to g.copy(desce = 3.2f), fim to g,
                )
            }
            // A arma para o céu, com o corpo todo esticado.
            GestoDaLuta.ERGUER -> {
                val alto = erguida(g, f)
                Movimento(0 to g.copy(desce = 3.2f), 3 to g.copy(desce = 7.6f, inclina = 10f, maoY = g.maoY + 2f, capa = 0f), c - 1 to alto.copy(estica = 0.05f, pulo = 1f), c + 1 to alto, c + 6 to alto.copy(onda = 1.6f, capa = 45f), fim - 3 to g.copy(desce = 3.2f), fim to g)
            }
            // Levanta a arma e crava a ponta no chão.
            GestoDaLuta.CRAVAR -> {
                val aberto = if (livro) 1f else 0f
                if (livro || arco || besta) Movimento(
                    0 to g, 3 to g.copy(outraX = 11f, outraY = -10f, inclina = -8f, desce = 1f, estica = 0.05f, livre = true, aberto = aberto),
                    c to g.copy(outraX = 13f, outraY = 9f, inclina = 20f, desce = 7.6f, peF = 7.8f, peT = -7.8f, livre = true, capa = 63f, aberto = aberto),
                    c + 3 to g.copy(outraX = 13f, outraY = 9f, inclina = 20f, desce = 7.6f, peF = 7.8f, peT = -7.8f, livre = true, capa = 18f, onda = 1.6f, aberto = aberto), fim - 3 to g.copy(desce = 3.2f), fim to g,
                ) else Movimento(
                    0 to g, 3 to g.copy(maoX = 10f, maoY = -8f, arma = 180f, inclina = 0f, desce = 1f, estica = 0.05f, peF = 2.6f, peT = -2.6f, pulo = 4f, capa = 20f),
                    c to g.copy(maoX = 12f, maoY = 2f, arma = 180f, inclina = 15f, desce = 7.6f, peF = 7.8f, peT = -7.8f, capa = 63f),
                    c + 3 to g.copy(maoX = 12f, maoY = 2f, arma = 180f, inclina = 15f, desce = 7.6f, peF = 7.8f, peT = -7.8f, capa = 30f, onda = 1.6f), fim - 3 to g.copy(desce = 3.2f), fim to g,
                )
            }
            GestoDaLuta.LANCAR -> lancando(g, c, fim, livro)
            // Segura a arma na frente enquanto ela cospe; o corpo aguenta o coice.
            GestoDaLuta.SOPRO -> {
                val s = if (livro) g.copy(aberto = 1f, maoX = 4f, maoY = 6f, outraX = 15f, outraY = 1f) else if (arco) g.copy(outraX = 16f, outraY = 1f, maoX = 1f, maoY = 1f, corda = 1f) else g.copy(maoX = 11.7f, maoY = 3f, arma = 90f, outraX = 13.5f, outraY = 3f)
                val sopra = s.copy(inclina = 15f, desce = 5.4f, peF = 7.8f, peT = -10.4f, capa = 54f)
                val coice = sopra.copy(inclina = 10f, onda = 1.6f)
                Movimento(0 to g, 3 to s.copy(maoX = if (arco) s.maoX else s.maoX - 6f, inclina = -10f, desce = 3.2f), c to sopra, c + 3 to coice, c + 6 to sopra, c + 9 to coice, c + 12 to sopra, fim - 3 to g.copy(desce = 3.2f), fim to g)
            }
            // O peito aberto, os braços para trás: o grito.
            GestoDaLuta.GRITO -> {
                val grita = g.copy(maoX = -4f, maoY = 5f, arma = if (besta) 135f else -45f, outraX = 2f, outraY = 5f, outra = -45f, inclina = -10f, desce = 1f, peF = 5.2f, peT = -7.8f, cabeca = -1.6f, livre = true, capa = 54f, corda = 0f)
                Movimento(
                    0 to g.copy(inclina = 10f, desce = 5.4f), 3 to g.copy(maoX = 8f, maoY = 7f, inclina = 20f, desce = 7.6f), c to grita.copy(estica = 0.05f), c + 2 to grita.copy(desce = 3.2f, onda = 1.6f), c + 4 to grita, c + 6 to grita.copy(desce = 3.2f, onda = 1.6f), c + 8 to grita, fim - 3 to g.copy(desce = 3.2f), fim to g,
                )
            }
            // De joelhos, com a arma em pé na frente do corpo.
            GestoDaLuta.REZA -> {
                val reza = g.copy(maoX = 9f, maoY = 2f, arma = if (besta) 45f else 0f, outraX = 11f, outraY = 3f, inclina = 6f, desce = 7.6f, peF = 5.2f, peT = -7.8f, cabeca = 1.6f, capa = 0f, aberto = if (livro) 1f else 0f)
                Movimento(0 to g.copy(desce = 3.2f), 4 to reza, c to reza.copy(cabeca = 0f, capa = 30f), c + 4 to reza.copy(cabeca = 0f, capa = 30f, onda = 1.6f), fim - 3 to g.copy(desce = 3.2f), fim to g)
            }
            // Um corte atrás do outro, sem parar; o quarto é uma volta.
            GestoDaLuta.DANCA -> {
                val corta = g.copy(inclina = 20f, desce = 3.2f, peF = 10.4f, peT = -7.8f, capa = 54f, avanca = 3f)
                val cortes = listOf(
                    corta.copy(maoX = 13f, maoY = 2.2f, arma = 112f, outraX = 4f, outraY = 2f, outra = -45f), corta.copy(maoX = 10f, maoY = -5f, arma = 22f, outraX = 14f, outraY = 5f, outra = 112f, inclina = 15f, desce = 1f, peF = 7.8f, onda = 1.6f),
                    corta.copy(maoX = 11.5f, maoY = 5f, arma = 90f, outraX = 9f, outraY = 5f, outra = 90f, inclina = 8f, volta = 90f), corta.copy(maoX = 12f, maoY = 5f, arma = 130f, outraX = 14f, outraY = 2f, outra = 68f, volta = 360f),
                    corta.copy(maoX = 10f, maoY = -5f, arma = 0f, outraX = 14f, outraY = 6f, outra = 135f, inclina = 15f, desce = 1f, volta = 360f, onda = 1.6f), corta.copy(maoX = 13f, maoY = 5f, arma = 130f, outraX = 4f, outraY = 3f, outra = -90f, inclina = 29f, desce = 5.4f, peF = 13f, volta = 360f),
                )
                Movimento(0 to recolhida.copy(outraX = 2f, outraY = -4f, outra = -45f), *Array(cortes.size) { i -> c + 3 * i to cortes[i] }, fim to g.copy(volta = 360f))
            }
            // Agacha e arma alguma coisa no chão, com a outra mão.
            GestoDaLuta.ARMAR -> Movimento(
                0 to g.copy(desce = 5.4f, inclina = 10f), 3 to g.copy(inclina = 18f, desce = 7.6f, peF = 5.2f, peT = -5.2f, outraX = 9f, outraY = 7f, livre = true),
                c to g.copy(inclina = 29f, desce = 7.6f, peF = 5.2f, peT = -7.8f, outraX = 13f, outraY = 9f, livre = true, capa = 30f), fim - 4 to g.copy(desce = 5.4f, inclina = 8f, livre = true), fim to g,
            )
            // Some num lugar e aparece no outro.
            GestoDaLuta.PASSO -> Movimento(0 to g.copy(inclina = 18f, desce = 7.6f), c to estende.copy(maoX = 12f, maoY = 4f, arma = 90f, avanca = 0f), c + 3 to g.copy(inclina = 18f, desce = 5.4f, peF = 7.8f, peT = -7.8f, capa = 45f), fim to g)
        }
    }

    /** A arma no ponto mais alto do salto, com as pernas encolhidas. */
    private fun noAlto(g: PoseDaLuta) = g.copy(maoX = -1f, maoY = -11f, arma = -46f, outraX = 4f, outraY = -4f, inclina = 0f, desce = 1f, estica = 0.05f, peF = 5.2f, peT = -5.2f, sobeF = 6.6f, sobeT = 4.4f, capa = 63f)

    /** A arma erguida para o céu, do jeito de cada uma. */
    private fun erguida(g: PoseDaLuta, f: FamiliaDeArma): PoseDaLuta = when (f) {
        FamiliaDeArma.ARCO -> g.copy(outraX = 13f, outraY = -13f)
        FamiliaDeArma.BESTA -> g.copy(maoX = 9f, maoY = -12f, arma = 0f, outraX = 2f, outraY = 10f)
        FamiliaDeArma.GRIMORIO -> g.copy(maoX = 4f, maoY = 6f, outraX = 13f, outraY = -12f, aberto = 1f)
        FamiliaDeArma.ADAGAS -> g.copy(maoX = 9f, maoY = -12f, arma = 10f, outraX = 4f, outraY = -12f, outra = -10f)
        else -> g.copy(maoX = 9f, maoY = -13f, arma = 0f)
    }.copy(inclina = 0f, desce = 1f, peF = 2.6f, peT = -2.6f, capa = 36f)

    /** O tiro forte do arco, com a mira [alta] graus para cima. */
    private fun tiroDoArco(g: PoseDaLuta, c: Int, fim: Int, alta: Float): Movimento {
        fun p(maoX: Float, corda: Float, inclina: Float) =
            g.copy(maoX = maoX, maoY = 1f, arma = 0f, outraX = 16f, outraY = 1f, corda = corda, inclina = inclina, desce = 5.4f, peF = 7.8f, peT = -10.4f).apontada(alta)
        return Movimento(
            0 to p(7f, 0.5f, 0f), 2 to p(4f, 0.75f, 0f), 4 to p(1f, 1f, -8f), c to p(-8f, 0f, -18f).copy(capa = -18f, avanca = -2f),
            c + 3 to p(-8f, 0f, -8f).copy(capa = 20f, avanca = -2f), fim - 3 to g.copy(desce = 3.2f), fim to g,
        )
    }

    /** A magia lançada: a arma (ou a mão livre, com o livro aberto) junta força atrás e empurra para a frente. */
    private fun lancando(g: PoseDaLuta, c: Int, fim: Int, livro: Boolean): Movimento {
        val junta = if (livro) g.copy(maoX = 4f, maoY = 6f, aberto = 1f, outraX = 2f, outraY = 0f) else g.copy(maoX = 7f, maoY = 3f, arma = -22f)
        val vai = if (livro) g.copy(maoX = 4f, maoY = 6f, aberto = 1f, outraX = 16f, outraY = 0f) else g.copy(maoX = 11.7f, maoY = 1f, arma = 68f)
        return Movimento(
            0 to junta.copy(inclina = -8f, desce = 1f, peF = 0f), 3 to junta.copy(inclina = -18f, desce = 3.2f, peF = -2.6f, peT = -5.2f, capa = -14f),
            c to vai.copy(inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -10.4f, capa = 63f, avanca = 4f), c + 3 to vai.copy(inclina = 20f, desce = 5.4f, peF = 10.4f, peT = -10.4f, capa = 28f, onda = 1.6f, avanca = 4f), fim - 3 to g.copy(desce = 3.2f), fim to g,
        )
    }

    /** O preparo do [gesto] no auge, enquanto a ult carrega: o corpo treme um pixel, e a capa sobe com a força. */
    fun carregando(gesto: GestoDaLuta, f: FamiliaDeArma, t: Float): PoseDaLuta =
        gesto(gesto, f).em(gesto.contato - 1f).copy(capa = if (vez(t, 4) == 0f) 45f else 54f, onda = 1.6f * vez(t, 3), pulo = 0f, avanca = vez(t, 2))

    /** No ar, no salto de uma habilidade ou da ult, de 0 a 1: sobe com a arma no alto e desce golpeando. */
    fun saltando(f: FamiliaDeArma, k: Float): PoseDaLuta {
        val g = guarda(f)
        if (k < 0.75f) return noAlto(g)
        return g.copy(maoX = 12f, maoY = 3f, arma = 118f, outraX = 12f, outraY = 4f, inclina = 20f, desce = 1f, peF = 7.8f, peT = -7.8f, sobeF = 2.2f, sobeT = 4.4f, capa = 63f)
    }

    /** O golpe no chão de quem pousou, [q] quadros depois. */
    fun pousando(f: FamiliaDeArma, q: Float): PoseDaLuta = gesto(GestoDaLuta.PANCADA, f).em(GestoDaLuta.PANCADA.contato + q)

    /** Correndo curvado na investida, com as pernas a [fase]. */
    fun investindo(f: FamiliaDeArma, fase: Float): PoseDaLuta =
        gesto(GestoDaLuta.INVESTIDA, f).em(GestoDaLuta.INVESTIDA.contato.toFloat()).comPernasDe(correndo(f, fase, false)).copy(onda = 1.6f * (floor(fase).toInt() % 2))
}
