package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.max

/**
 * Os potes de fichas de ataque. Um monstro só começa um golpe com uma ficha do pote dele e a devolve no fim
 * do descanso; quem não tem ficha espera em volta. Assim a luta tem ritmo: nunca vêm todos de uma vez.
 */
enum class FichaDeAtaque { PESADA, LEVE, TIRO }

/** Como o golpe sai quando o preparo acaba. */
enum class Execucao {
    /** A área leva o golpe na hora: o círculo, a roda, o leque, o anel. */
    AREA,

    /** O monstro corre pela linha marcada e acerta quem estiver no caminho: a investida e o mergulho. */
    CORRIDA,

    /** O monstro salta no fim do preparo e cai no círculo marcado. */
    SALTO,

    /** Sai um tiro (ou vários, em leque) que marca no chão onde vai cair. */
    TIRO,

    /** Não machuca: chama ajuda ou se afasta. */
    OUTRA,
}

/**
 * A forma da área de um golpe. O círculo fica onde o monstro mira; a linha sai dele e passa pela mira; o
 * leque, a roda e o anel ficam em volta dele.
 */
enum class FormaDoGolpe { CIRCULO, LINHA, LEQUE, RODA, ANEL }

/**
 * Um golpe de monstro, em dados. Todo golpe tem 4 partes: o **preparo** (a pose e, nos golpes pesados, a
 * marca no chão), o **golpe** ([ativo]), o **descanso** (a janela de punir: o monstro leva 25% a mais) e a
 * [recarga]. O [dano] é a % da vida de referência do nível do monstro (veja [Paridade]).
 *
 * Os golpes [leve]s não marcam o chão: a pose é o aviso, e um brilho branco pisca 0,2 s antes de sair.
 */
class GolpeDoMonstro(
    val nome: String,
    val execucao: Execucao,
    val forma: FormaDoGolpe,
    /** O pote de onde sai a ficha; null para quem não ataca (chamar ajuda, pular para trás). */
    val ficha: FichaDeAtaque?,
    /** Segundos de preparo na base: sem o multiplicador da região nem o do relógio. */
    val preparo: Float,
    /** Segundos do golpe em si (a pose do golpe). Na corrida, quem manda é a [velocidade]. */
    val ativo: Float,
    /** Segundos de descanso depois do golpe. */
    val descanso: Float,
    val dano: Float,
    /** Segundos até poder usar de novo, sorteados entre [recarga] e [recargaMaxima]. */
    val recarga: Float,
    /** Usa o golpe com o herói a até tantos pixels. */
    val alcance: Float,
    /** O raio do círculo, da roda, do leque e do anel; a largura da linha. */
    val tamanho: Float,
    val recargaMaxima: Float = recarga,
    /** A abertura do leque (ou do leque de tiros), em graus; no anel, o raio de dentro. */
    val abertura: Float = 0f,
    /** Sem marca no chão: só a pose e o brilho. */
    val leve: Boolean = false,
    /** Quantos pixels empurra o herói. */
    val empurra: Float = 0f,
    /** A resistência segura (e não a defesa). */
    val magico: Boolean = false,
    /** O nível a partir do qual a espécie usa o golpe. */
    val nivelMinimo: Int = 1,
    /** Pixels por segundo da corrida ou do tiro. */
    val velocidade: Float = 0f,
    /** Quantos tiros saem de uma vez, em leque. */
    val tiros: Int = 1,
    /** A linha da corrida tem sempre este comprimento (até bater); 0: vai até a mira e passa [alem] dela. */
    val comprimento: Float = 0f,
    val alem: Float = 0f,
    /** Segundos de recarga no começo da luta. */
    val primeira: Float = 0f,
    /** O círculo segue o herói até [PARA_DE_SEGUIR] s antes do golpe. */
    val segue: Boolean = false,
) {
    /** Quanto o golpe joga o herói: o leve, pelo menos 6 px; o pesado, 14 (ou o [empurra] dele, se for mais). */
    val empurraOHeroi: Float
        get() = max(empurra, if (leve) Batalha.EMPURRAO_LEVE else Batalha.EMPURRAO_PESADO)

    /** Segundos de preparo de verdade nesta luta. */
    fun preparo(ritmo: Ritmo, escalaDosAvisos: Float): Float =
        if (leve || execucao == Execucao.TIRO || execucao == Execucao.OUTRA) preparo else marca(ritmo, escalaDosAvisos, preparo)

    /** Quanto a marca de [base] segundos fica no chão nesta luta: com os multiplicadores, e nunca menos que as regras. */
    fun marca(ritmo: Ritmo, escalaDosAvisos: Float, base: Float = preparo): Float =
        max(base * ritmo.preparo * escalaDosAvisos, marcaMinima(dano))

    companion object {
        /** O círculo que segue o herói para tantos segundos antes do golpe. */
        const val PARA_DE_SEGUIR = 0.35f

        /** O tiro marca o chão por pelo menos tantos segundos (antes dos multiplicadores). */
        const val VOO_MINIMO = 0.6f

        /**
         * As regras de marca: nenhuma marca com menos de 0,5 s; golpe de 15% da vida de referência ou mais,
         * 0,7 s; de 25%, 1,2 s.
         */
        fun marcaMinima(dano: Float): Float = when {
            dano >= 25f -> 1.2f
            dano >= 15f -> 0.7f
            else -> 0.5f
        }
    }
}

/**
 * O ritmo de uma região: quantas fichas cada pote tem e quanto o preparo dos golpes marcados é multiplicado.
 * No Vale as marcas duram mais e só um golpe pesado vem de cada vez; do Bosque em diante podem vir dois, um
 * logo depois do outro (o herói tem cinco esquivas para isso), e no fim do jogo vêm mais juntos.
 */
class Ritmo(val pesadas: Int, val leves: Int, val tiros: Int, val preparo: Float) {
    /** Quantas fichas o pote tem. */
    fun fichas(f: FichaDeAtaque): Int = when (f) {
        FichaDeAtaque.PESADA -> pesadas
        FichaDeAtaque.LEVE -> leves
        FichaDeAtaque.TIRO -> tiros
    }

    companion object {
        /** Sem limite de fichas e sem multiplicador. */
        val LIVRE = Ritmo(99, 99, 99, 1f)

        val VALE = Ritmo(1, 1, 1, 1.2f)
        val BOSQUE = Ritmo(2, 2, 1, 1.1f)

        /** O ritmo das lutas da [regiao]. */
        fun da(regiao: Regiao): Ritmo = when (regiao.numero) {
            1 -> VALE
            2 -> BOSQUE
            3, 4, 5 -> Ritmo(2, 2, 2, 1f)
            6, 7, 8 -> Ritmo(2, 3, 2, 0.95f)
            else -> Ritmo(3, 3, 2, 0.9f)
        }
    }
}

/** Os golpes de cada espécie. Os números são os do plano do combate (Parte 5). */
object GolpesDosMonstros {

    // ---- Corvo Agourento (lacaio) ------------------------------------------------------------------

    /** Abre as asas e mergulha em linha reta, passando do herói. Depois pousa um instante. */
    val MERGULHO = GolpeDoMonstro(
        "Mergulho", Execucao.CORRIDA, FormaDoGolpe.LINHA, FichaDeAtaque.LEVE,
        preparo = 0.6f, ativo = 0f, descanso = 0.6f, dano = 11f, recarga = 2.5f, recargaMaxima = 4f,
        alcance = 90f, tamanho = 10f, velocidade = 150f, alem = 18f,
    )

    /** Do lado do herói (no corpo dele, sem subir em cima), joga a cabeça para trás e bica. */
    val BICADA = GolpeDoMonstro(
        "Bicada", Execucao.AREA, FormaDoGolpe.RODA, FichaDeAtaque.LEVE,
        preparo = 0.35f, ativo = 0.1f, descanso = 0.4f, dano = 5f, recarga = 2.5f,
        alcance = 22f, tamanho = 22f, leve = true, nivelMinimo = 5,
    )

    // ---- Javali Corrompido (bruto) -----------------------------------------------------------------

    /** Cava o chão e investe em linha reta. Batendo numa árvore, pedra, cerca ou casa, fica tonto. */
    val INVESTIDA = GolpeDoMonstro(
        "Investida", Execucao.CORRIDA, FormaDoGolpe.LINHA, FichaDeAtaque.PESADA,
        preparo = 0.9f, ativo = 0f, descanso = 1f, dano = 12f, recarga = 2.5f,
        alcance = 110f, tamanho = 16f, empurra = 14f, velocidade = 175f, comprimento = 110f,
    )

    /** Abaixa a cabeça e dá uma chifrada curta na frente. */
    val CHIFRADA = GolpeDoMonstro(
        "Chifrada", Execucao.AREA, FormaDoGolpe.LEQUE, FichaDeAtaque.LEVE,
        preparo = 0.45f, ativo = 0.1f, descanso = 0.5f, dano = 5f, recarga = 2f,
        alcance = 27f, tamanho = 30f, abertura = 100f, leve = true, empurra = 8f,
    )

    // ---- Espantalho Possuído (comum) ---------------------------------------------------------------

    /** Agacha e salta onde o herói estava, caindo num círculo. Fica preso no chão um instante. */
    val SALTO = GolpeDoMonstro(
        "Salto", Execucao.SALTO, FormaDoGolpe.CIRCULO, FichaDeAtaque.PESADA,
        preparo = 0.8f, ativo = 0.15f, descanso = 0.8f, dano = 9f, recarga = 3f,
        alcance = 64f, tamanho = Inimigo.RAIO_DO_PULO,
    )

    /** Varre a palha num leque curto na frente. */
    val VARRIDA = GolpeDoMonstro(
        "Varrida de palha", Execucao.AREA, FormaDoGolpe.LEQUE, FichaDeAtaque.LEVE,
        preparo = 0.4f, ativo = 0.1f, descanso = 0.5f, dano = 6f, recarga = 2f,
        alcance = 23f, tamanho = 28f, abertura = 90f, leve = true,
    )

    /** Levanta os braços e grita: chegam 2 corvos pela borda da zona (que não valem nada). */
    val CHAMAR_CORVOS = GolpeDoMonstro(
        "Chamar corvos", Execucao.OUTRA, FormaDoGolpe.RODA, ficha = null,
        preparo = 1f, ativo = 0.3f, descanso = 0.3f, dano = 0f, recarga = 10f,
        alcance = 200f, tamanho = 0f, primeira = 3f,
    )

    // ---- Diabrete (conjurador, demônio) ------------------------------------------------------------

    /** Junta fogo nas mãos e atira uma bola que cai onde o herói estava. */
    val BOLA_DE_FOGO = GolpeDoMonstro(
        "Bola de fogo", Execucao.TIRO, FormaDoGolpe.CIRCULO, FichaDeAtaque.TIRO,
        preparo = 0.6f, ativo = 0.1f, descanso = 0.5f, dano = 9f, recarga = 2.4f, recargaMaxima = 3.2f,
        alcance = 110f, tamanho = 11f, magico = true, velocidade = 95f,
    )

    /** Três bolas de fogo em leque. */
    val RAJADA_TRIPLA = GolpeDoMonstro(
        "Rajada tripla", Execucao.TIRO, FormaDoGolpe.CIRCULO, FichaDeAtaque.TIRO,
        preparo = 0.9f, ativo = 0.1f, descanso = 0.6f, dano = 6f, recarga = 8f,
        alcance = 110f, tamanho = 11f, abertura = 30f, magico = true, velocidade = 95f, tiros = 3,
        nivelMinimo = 11, primeira = 3f,
    )

    /** Com o herói perto demais, some numa nuvem de fumaça preta e reaparece mais longe. */
    val PULO_PARA_TRAS = GolpeDoMonstro(
        "Pulo para trás", Execucao.OUTRA, FormaDoGolpe.RODA, ficha = null,
        preparo = 0.3f, ativo = 0.2f, descanso = 0f, dano = 0f, recarga = 5f,
        alcance = 30f, tamanho = 40f,
    )

    // ---- O boneco do treino ------------------------------------------------------------------------

    /** O Piaro gira o cajado em volta do boneco, com o chão marcado: quem sai a tempo não leva nada. */
    val GIRO_DO_CAJADO = GolpeDoMonstro(
        "Giro do cajado", Execucao.AREA, FormaDoGolpe.RODA, FichaDeAtaque.PESADA,
        preparo = 1.3f, ativo = 0.2f, descanso = 2.2f, dano = 6f, recarga = 0f,
        alcance = 36f, tamanho = Inimigo.RAIO_DO_PULO,
    )

    /** Os golpes da espécie, do mais forte ao mais fraco. */
    fun da(e: Especie): List<GolpeDoMonstro> = when (e) {
        Especie.CORVO -> CORVO
        Especie.JAVALI -> JAVALI
        Especie.ESPANTALHO -> ESPANTALHO
        Especie.DIABRETE -> DIABRETE
        Especie.BONECO -> BONECO
        // Quem ainda não tem kit próprio usa o da espécie que imita.
        else -> e.como?.let { da(it) }.orEmpty()
    }

    private val CORVO = listOf(MERGULHO, BICADA)
    private val JAVALI = listOf(INVESTIDA, CHIFRADA)
    private val ESPANTALHO = listOf(SALTO, VARRIDA, CHAMAR_CORVOS)
    private val DIABRETE = listOf(RAJADA_TRIPLA, BOLA_DE_FOGO, PULO_PARA_TRAS)
    private val BONECO = listOf(GIRO_DO_CAJADO)
}
