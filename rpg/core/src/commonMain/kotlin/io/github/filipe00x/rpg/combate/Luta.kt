package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A esquiva: uma arrancada curta na direção em que o herói anda, sem levar dano no caminho. Tem
 * [CARGAS] cargas, e cada uma volta em [RECARGA] segundos. Ela para antes de árvores, pedras, cercas e
 * da água funda, mas atravessa os monstros.
 *
 * **Esquiva perfeita:** quem esquiva de dentro de um ataque marcado no chão quando faltam
 * [JANELA_PERFEITA] segundos ou menos para o golpe deixa o tempo mais lento por meio segundo, ganha
 * [ENERGIA_PERFEITA] de energia para a ult (o dobro de um desvio comum) e o próximo golpe é crítico.
 */
class Esquiva(cargas: Int = CARGAS) {
    var cargas = cargas.coerceIn(0, CARGAS)
        private set

    /** Segundos até a próxima carga voltar (0 com as cargas cheias). */
    var falta = 0f
        private set

    /** Gasta uma carga. Devolve false se não havia nenhuma. */
    fun usar(): Boolean {
        if (cargas == 0) return false
        if (cargas == CARGAS) falta = RECARGA
        cargas--
        return true
    }

    /** As cargas voltam uma de cada vez. */
    fun passo(segundos: Float) {
        var resto = segundos
        while (resto > 0f && cargas < CARGAS) {
            if (resto < falta) {
                falta -= resto
                return
            }
            resto -= falta
            cargas++
            falta = if (cargas < CARGAS) RECARGA else 0f
        }
    }

    companion object {
        const val CARGAS = 2
        const val RECARGA = 3f

        /** Pixels que a arrancada percorre: dois tiles e meio. */
        const val DISTANCIA = 40f

        /** Segundos sem levar dano, do começo da arrancada. */
        const val INVULNERAVEL = 0.3f

        const val JANELA_PERFEITA = 0.2f
        const val ENERGIA_PERFEITA = 2 * Energia.POR_DESVIO

        /** Se a esquiva foi perfeita: saiu de dentro da área marcada quando faltava pouco para o golpe. */
        fun perfeita(faltaParaOGolpe: Float, estavaNaArea: Boolean) =
            estavaNaArea && faltaParaOGolpe >= 0f && faltaParaOGolpe <= JANELA_PERFEITA
    }
}

/**
 * O combo. O ataque normal vem em sequências de 3 golpes; o terceiro é o **finalizador**, que empurra o
 * monstro (veja [Empurrao]). Se o herói demora mais de [JANELA] segundos entre dois golpes, a sequência
 * recomeça.
 *
 * Além da sequência, o combo conta os golpes seguidos sem levar dano. A cada 10, o dano sobe 5%, até
 * +25%, e cada golpe passa a dar 1 de energia a mais. Levar dano ou ficar [ESFRIA] segundos sem acertar
 * zera a contagem.
 */
class Combo {
    /** Golpes seguidos sem levar dano. */
    var golpes = 0
        private set

    /** A posição do último golpe na sequência de 3 (0 antes do primeiro). */
    var naSequencia = 0
        private set

    private var ultimo = Float.NEGATIVE_INFINITY

    /** Conta um golpe que acertou no instante [tempo], em segundos. Devolve true se foi o finalizador. */
    fun acertou(tempo: Float): Boolean {
        val intervalo = tempo - ultimo
        if (intervalo > ESFRIA) golpes = 0
        naSequencia = if (intervalo > JANELA || naSequencia == 3) 1 else naSequencia + 1
        golpes++
        ultimo = tempo
        return naSequencia == 3
    }

    fun levouDano() {
        golpes = 0
        naSequencia = 0
    }

    /** Quanto o dano sobe: 5% a cada 10 golpes, até 25%. */
    val bonusDeDano: Float get() = min(golpes / 10, 5) * 0.05f

    /** Energia que cada golpe dá agora: [Energia.POR_GOLPE], mais 1 a partir de 10 golpes. */
    val energiaPorGolpe: Int get() = Energia.POR_GOLPE + if (golpes >= 10) 1 else 0

    companion object {
        const val JANELA = 1.2f
        const val ESFRIA = 3f
    }
}

/**
 * Empurrões. O finalizador do combo e algumas habilidades jogam o monstro para trás. Se ele bate numa
 * árvore, pedra, cerca ou casa, fica **tonto** e leva um dano extra, do impacto. Se cai na água rasa,
 * fica **encharcado**: mais lento, e o fogo nele apaga. Se cai no fogo, começa a queimar.
 */
object Empurrao {
    /** Pixels que o finalizador empurra. */
    const val DO_FINALIZADOR = 24f

    /** Segundos tonto depois de bater em alguma coisa. */
    const val TONTO = 1.5f

    /** O dano do impacto, como fração do golpe que empurrou. */
    const val IMPACTO = 0.3f

    /** Empurra o monstro que está em ([x], [y]) na direção ([dx], [dy]). */
    fun aplicar(campo: Campo, x: Float, y: Float, dx: Float, dy: Float, distancia: Float, especie: Especie): Resultado {
        val d = campo.deslizar(x, y, dx, dy, distancia, especie.voa)
        val bateu = d.bateuEm?.takeIf { !especie.voa && it.bloqueiaPasso }
        val c = Campo.tile(d.x)
        val l = Campo.tile(d.y)
        return Resultado(
            x = d.x, y = d.y, bateuEm = bateu,
            tonto = if (bateu != null) especie.tontoAoBater else 0f,
            encharcado = !especie.voa && campo.aguaRasa(c, l),
            pegouFogo = !especie.voa && campo.fogo.queimando(c, l),
        )
    }

    class Resultado(
        val x: Float,
        val y: Float,
        val bateuEm: TipoDeObjeto?,
        /** Segundos que o monstro fica tonto (0 se não bateu). */
        val tonto: Float,
        val encharcado: Boolean,
        val pegouFogo: Boolean,
    )
}

/**
 * A emboscada: o primeiro golpe de quem está escondido (no trigo ou num arbusto) é crítico e dá
 * [BONUS] a mais de dano. Os monstros perdem de vista o herói escondido depois de [PERDE_DE_VISTA]
 * segundos e não conseguem mirar os tiros nele.
 */
object Emboscada {
    const val BONUS = 0.5f
    const val PERDE_DE_VISTA = 1f

    fun vale(campo: Campo, x: Float, y: Float) = campo.esconde(x, y)
}

/**
 * Os monstros e o que cada um faz com o terreno. Por enquanto, os do Vale do Trigo: os animais e os
 * espantalhos que a corrupção dos demônios tomou, e os diabretes que vieram com ela.
 */
enum class Especie(
    val nome: String,
    val nivel: Int,
    val vida: Int,
    /** Quem voa passa por cima de tudo: obstáculos, água funda e cercas. */
    val voa: Boolean,
    val ataque: String,
    val terreno: String,
    /** Segundos que fica tonto quando é empurrado contra alguma coisa. */
    val tontoAoBater: Float = Empurrao.TONTO,
    /** Quanto o fogo machuca: 2 é o dobro. */
    val contraFogo: Float = 1f,
) {
    JAVALI(
        "Javali Corrompido", nivel = 2, vida = 30, voa = false,
        ataque = "Raspa o casco e investe em linha reta, com a linha marcada no chão.",
        terreno = "Se a investida bater numa árvore, pedra, cerca ou casa, ele fica tonto por 3 s.",
        tontoAoBater = 3f,
    ),
    ESPANTALHO(
        "Espantalho Possuído", nivel = 3, vida = 44, voa = false,
        ataque = "Espera parado no trigo, como um espantalho qualquer, e pula em quem passa perto. Chama corvos.",
        terreno = "O fogo dobra o dano nele, mas, queimando, ele põe fogo no trigo em volta.",
        contraFogo = 2f,
    ),
    CORVO(
        "Corvo Agourento", nivel = 1, vida = 8, voa = true,
        ataque = "Voa em bando e mergulha em linha reta.",
        terreno = "Voa por cima de tudo: nem a água nem as árvores o param, mas também não se esconde.",
    ),
    DIABRETE(
        "Diabrete", nivel = 2, vida = 22, voa = true,
        ataque = "Fica longe, anda de lado e atira bolas de fogo.",
        terreno = "As bolas de fogo param em árvores, pedras e casas, e põem fogo no trigo e nos arbustos.",
    ),

    /** O boneco de palha do treino do Piaro: só existe no tutorial. */
    BONECO(
        "Boneco de Treino", nivel = 1, vida = 40, voa = false,
        ataque = "Não sai do lugar. Quando o herói chega perto, o Piaro gira o cajado em volta dele.",
        terreno = "É só palha: o fogo dobra o dano nele.",
        contraFogo = 2f,
    ),
}

/**
 * A força de um monstro pelo nível dele. Um monstro acima do nível da espécie tem 18% a mais de vida e
 * bate 12% mais forte por nível; abaixo, o contrário (até a metade da força).
 */
object NivelDoMonstro {
    fun vida(e: Especie, nivel: Int): Int = (e.vida * (1f + 0.18f * (nivel - e.nivel))).roundToInt().coerceAtLeast(1)

    fun forca(e: Especie, nivel: Int): Float = (1f + 0.12f * (nivel - e.nivel)).coerceAtLeast(0.5f)

    /** A experiência que o monstro dá ao ser derrotado. */
    fun experiencia(nivel: Int): Int = 6 * nivel + 4
}
