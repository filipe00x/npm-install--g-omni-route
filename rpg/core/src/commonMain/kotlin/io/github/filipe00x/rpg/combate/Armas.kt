package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TipoDeArma

/** A forma do golpe normal do herói: o que ele acerta e como a tela mostra. */
enum class FormaDoAtaque(val aDistancia: Boolean) {
    /** Um arco à frente, de raio [AtaqueDaArma.alcance] e abertura [AtaqueDaArma.angulo]: pega todos dentro. */
    ARCO(false),

    /** Uma estocada reta de [AtaqueDaArma.alcance] por [AtaqueDaArma.largura]: pega o primeiro (ou mais, se atravessa). */
    LINHA(false),

    /** Uma pancada no chão: um círculo de raio [AtaqueDaArma.largura], a [AtaqueDaArma.CENTRO_DA_PANCADA] px à frente. */
    CIRCULO(false),

    /** Um sopro curto em leque (o cajado do dragão), em 3 tiques. */
    SOPRO(false),

    /** Um tiro reto (flecha ou virote): acerta o primeiro que tocar. */
    TIRO(true),

    /** Um orbe que vira atrás do alvo. */
    ORBE(true),

    /** Um feixe que acerta na hora. */
    FEIXE(true),

    /** Uma mão de sombra que vai em S até o alvo (no grimório do corvo, dois corvinhos). */
    MAO(true),
}

/**
 * As famílias de arma: cada uma tem o seu golpe, o seu ritmo e o seu 3º golpe (a assinatura), e vibra de um
 * jeito no 3º. [contato] é o quadro (de 1/30 s, contado do 0) em que o golpe acerta ou o tiro sai, e
 * [quadros], quantos quadros o golpe dura (preparo, rastro, contato e volta); os do 3º golpe vêm depois.
 */
enum class FamiliaDeArma(
    val vibracao: Vibracao,
    val contato: Int,
    val quadros: Int,
    val contatoDoTerceiro: Int,
    val quadrosDoTerceiro: Int,
) {
    FORCADO(Vibracao.TERCEIRO, 3, 16, 3, 16),
    ESPADA(Vibracao.TERCEIRO, 3, 13, 6, 14),
    LANCA(Vibracao.TERCEIRO, 3, 18, 3, 18),
    MACHADO(Vibracao.TERCEIRO_MACHADO, 4, 21, 4, 21),
    MARTELO(Vibracao.TERCEIRO_MARTELO, 3, 22, 4, 22),
    ADAGAS(Vibracao.TERCEIRO_ADAGAS, 2, 9, 2, 9),
    ARCO(Vibracao.TERCEIRO_LEVE, 3, 18, 5, 18),
    BESTA(Vibracao.TERCEIRO_BESTA, 2, 24, 2, 24),
    CAJADO(Vibracao.TERCEIRO_CAJADO, 3, 21, 3, 21),
    CETRO(Vibracao.TERCEIRO_LEVE, 2, 18, 2, 18),
    GRIMORIO(Vibracao.TERCEIRO_GRIMORIO, 2, 19, 2, 19),
    ;

    companion object {
        fun de(tipo: TipoDeArma): FamiliaDeArma = when (tipo) {
            TipoDeArma.ESPADA -> ESPADA
            TipoDeArma.LANCA -> LANCA
            TipoDeArma.MACHADO -> MACHADO
            TipoDeArma.MARTELO -> MARTELO
            TipoDeArma.ARCO -> ARCO
            TipoDeArma.BESTA -> BESTA
            TipoDeArma.ADAGAS -> ADAGAS
            TipoDeArma.CAJADO -> CAJADO
            TipoDeArma.CETRO -> CETRO
            TipoDeArma.GRIMORIO -> GRIMORIO
        }
    }
}

/**
 * O que a arma faz a mais no acerto. As de efeito ([sorteada]) saem sempre no 3º golpe e nos outros com
 * [Propriedade.CHANCE] de chance; a luz, o dragão e o dreno valem em todo golpe.
 */
enum class Propriedade(val nome: String, val sorteada: Boolean = true) {
    /** Queimadura por [GolpesDoHeroi.QUEIMA] s; acende o trigo. */
    QUEIMAR("queimar"),

    /** Lentidão de 30% por 2 s. */
    FRIO("frio"),

    /** 40% do golpe salta para 1 inimigo a até 30 px. */
    CHOQUE("choque"),

    /** +25% contra demônios e mortos-vivos. */
    LUZ("luz", sorteada = false),

    /** +10% de chance de crítico; o crítico queima. */
    DRAGAO("dragão", sorteada = false),

    /** Sangramento por 4 s, até 3 acúmulos. */
    SANGRAR("sangrar"),

    /** Molhado por 3 s (+25% de dano de choque, apaga a queimadura) e empurra 8 px. */
    ENCHARCAR("encharcar"),

    /** −10% de defesa por 4 s (o dano sobe 10%), até 3 acúmulos. */
    RACHAR("rachar"),

    /** Preso 0,5 s (metade na elite e no chefe): não anda, mas ainda bate. */
    PRENDER("prender"),

    /** 5% do dano vira vida do herói. */
    DRENAR("drenar", sorteada = false),

    /** Veneno por 6 s. */
    VENENO("veneno"),

    /** O alvo erra metade dos golpes por 1 s. */
    CEGAR("cegar"),
    ;

    companion object {
        const val CHANCE = 0.2f
    }
}

/** O 3º golpe da sequência: a assinatura da família (ou da arma). [dano] multiplica o golpe normal. */
enum class Terceiro(val dano: Float) {
    /** Forcado: 130%, e o alvo voa 16 px para trás (a sombra fica no chão). */
    REVIRADA(1.3f),

    /** Espada: um giro de 360°, raio 22, que empurra 16 px. */
    GIRO(1.5f),

    /** Lança: uma estocada de 40 × 8 que atravessa todos; o herói avança 12 px. */
    ESTOCADA_LONGA(1.5f),

    /** Machado: 360°, raio 24, 170% e o dobro da postura. */
    RODOPIO(1.7f),

    /** Martelo: um anel de raio 30 em volta, com o triplo da postura; os lacaios caem 0,5 s. */
    TREMOR(1.5f),

    /** Adagas: passa para trás do alvo e corta 2 vezes de 90%, pelas costas (crítico). */
    ATRAVESSAR(0.9f),

    /** Arco: uma flecha de 150% que atravessa até 2; o herói salta 8 px para trás. */
    FLECHA_CARREGADA(1.5f),

    /** Besta: um virote de 150% que atravessa a linha toda e empurra 10 px. */
    VIROTE_PESADO(1.5f),

    /** Cajado: um orbe grande, de 150%, que estoura em raio 14. */
    ORBE_GRANDE(1.5f),

    /** Cetro: um selo de raio 14 no alvo, de 150%; se acerta, cura 2% da vida. */
    SELO(1.5f),

    /** Grimório: 150%, e o alvo fica marcado (leva 10% a mais por 3 s). */
    AGARRAR(1.5f),

    /** Rapieira: duas estocadas de 75%. */
    ESTOCADA_DUPLA(0.75f),

    /** Tridente: 3 pontas num leque de 20°, de 40 px (cada monstro leva uma vez só). */
    TRES_PONTAS(1.5f),

    /** Alabarda: uma ceifa de 180°, raio 30. */
    CEIFA(1.5f),

    /** Machado das duas luas: o machado vai 60 px e volta, com 85% na ida e 85% na volta. */
    ARREMESSO(0.85f),

    /** Arco crescente: 3 flechas num leque de 30°. */
    LEQUE_DE_FLECHAS(1.5f),

    /** Cetro da estrela: uma estrela cai no alvo (raio 14, atordoa 0,5 s). */
    ESTRELA(1.5f),
}

/** O que algumas armas fazem só elas (a tabela A.3 do adendo do combate). */
enum class Especial {
    /** Sabre crescente: o 3º solta uma meia-lua de 50 px que atravessa. */
    MEIA_LUA,

    /** Obsidiana: o 3º deixa uma fenda de 30 px que queima 1 s. */
    FENDA,

    /** Machado de batalha: +5% de velocidade de ataque a cada acerto seguido, até +25%; zera ao apanhar. */
    FURIA,

    /** Pavês lunar: 20% das bolas de fogo que batem no escudo voltam. */
    REFLETE,

    /** Escudo do sol: cada bloqueio solta 30% de luz em raio 16. */
    LUZ_NO_BLOQUEIO,

    /** Escudo de escamas: 10% do dano bloqueado volta para quem bateu. */
    DEVOLVE,

    /** Malho de obsidiana: o 3º deixa o chão em brasa (raio 16, 2 s). */
    CHAO_EM_BRASA,

    /** O 3º prende todos que pega. */
    PRENDE_NO_TERCEIRO,

    /** Arco élfico: parado 1 s, a próxima flecha dá 30% a mais. */
    PARADO_CARREGA,

    /** Arco de chifre: a flecha empurra 8 px (a do 3º, 20 px). */
    EMPURRA_A_FLECHA,

    /** Besta de caça: o 3º marca o alvo (+10% de dano por 4 s). */
    MARCA_NO_TERCEIRO,

    /** Besta de repetição: uma rajada de 3 virotes de 45% em 0,25 s. */
    RAJADA,

    /** Besta pesada do sol: o 3º estoura em raio 10. */
    ESTOURO_NO_TERCEIRO,

    /** Besta-arpão: o 3º puxa o alvo 20 px para o herói, com a corda à vista. */
    PUXA_NO_TERCEIRO,

    /** Punhal e facas: o 3º também joga uma faca reta de 60 px. */
    FACA_NO_TERCEIRO,

    /** Adagas do sol: o 3º atordoa demônio por 0,3 s. */
    ATORDOA_DEMONIO,

    /** Garras de dragão: o crítico sangra em vez de queimar. */
    SANGRA_NO_CRITICO,

    /** Jambiyas: o 3º levanta areia e cega 1 s em raio 12. */
    AREIA,

    /** Cajado dos elementos: fogo, frio e choque, um a cada golpe. */
    ELEMENTOS,

    /** Cajado da lua: o 3º congela os lacaios por 1 s. */
    CONGELA_LACAIOS,

    /** Cajado de brasa: o orbe acende o trigo onde estoura. */
    ACENDE_O_TRIGO,

    /** O orbe (cajado de coral) ou o feixe (cetro da pérola) salta para 1 vizinho. */
    RICOCHETE,

    /** Cetro das asas: +10% de velocidade enquanto ataca; no 3º, um pulo de 12 px para longe do monstro mais perto. */
    ASAS,

    /** Lanterna sagrada: o 3º cega 0,5 s. */
    LANTERNA,

    /** Cetro do lótus: o 3º cura 2% e dá 1 de energia. */
    LOTUS,

    /** Grimório do olho: a marca dura 5 s. */
    OLHO,

    /** Grimório acorrentado: a corrente de 1 px entre o livro e o alvo preso. */
    CORRENTE,

    /** Grimório do eclipse: o 3º puxa os vizinhos 10 px para o alvo. */
    PUXA_VIZINHOS,

    /** Grimório de escamas: 5% do dano vira escudo. */
    ESCUDO_DO_DANO,

    /** Grimório do corvo: em vez da mão, 2 corvinhos em curvas opostas, de 55% cada. */
    CORVINHOS,
}

/** As cores dos rastros das armas, em ARGB (a cor 1 vai por fora, a 2 por dentro). */
object CorDoRastro {
    const val BRANCO = 0xFFF4F4EC.toInt()
    const val PRATA = 0xFFC4CCDA.toInt()
    const val AZUL_ACO = 0xFF6E88B8.toInt()
    const val AZUL_LUA = 0xFF8CB8F4.toInt()
    const val AZUL_GELO = 0xFFB4ECFA.toInt()
    const val BRANCO_AZULADO = 0xFFDCEAFF.toInt()
    const val AZUL = 0xFF4078E0.toInt()
    const val CIANO = 0xFF48D8E0.toInt()
    const val LARANJA = 0xFFF08A28.toInt()
    const val AMARELO = 0xFFF8E048.toInt()
    const val DOURADO = 0xFFF0C030.toInt()
    const val AMBAR = 0xFFF0A830.toInt()
    const val VERMELHO = 0xFFE83C3C.toInt()
    const val VERMELHO_ESCURO = 0xFF9C2028.toInt()
    const val PRETO = 0xFF2A2232.toInt()
    const val MARROM = 0xFF8C5A30.toInt()
    const val CORDA = 0xFFC8A468.toInt()
    const val OSSO = 0xFFE8DCC0.toInt()
    const val AREIA = 0xFFE2C886.toInt()
    const val VERDE = 0xFF5CC44C.toInt()
    const val VERDE_ESCURO = 0xFF2E7A3A.toInt()
    const val VERDE_CLARO = 0xFFAAEA90.toInt()
    const val ROSA = 0xFFF08CC0.toInt()
    const val ROXO = 0xFF9450D0.toInt()
    const val CINZA = 0xFF8E8E9C.toInt()
}

/**
 * O ataque normal de uma arma: a forma, o alcance, o dano (×10, como a vida: veja [Paridade]), o ritmo, o 3º
 * golpe e o que ela faz a mais. Cada família tem o seu golpe ([FamiliaDeArma]); cada arma muda a cor do
 * rastro, ganha uma propriedade (ou é pura) e, algumas, mudam a forma. O DPS de cada família fica a ±10%
 * do da espada, contando o poder de cada uma: quem bate devagar bate em área.
 */
data class AtaqueDaArma(
    val familia: FamiliaDeArma,
    val forma: FormaDoAtaque,
    /** Até onde o golpe chega, em pixels do mapa: o raio do arco, o comprimento da estocada, o alcance do tiro. */
    val alcance: Float,
    val dano: Int,
    /** Segundos entre um golpe e outro. */
    val cadencia: Float,
    /** A abertura do arco (ou do sopro), em graus. */
    val angulo: Float = 0f,
    /** A largura da estocada, ou o raio do círculo da pancada. */
    val largura: Float = 0f,
    /** Pixels por segundo do tiro. */
    val velocidadeDoTiro: Float = 0f,
    /** Quantos graus por segundo o tiro vira atrás do alvo (0: vai reto). */
    val vira: Float = 0f,
    /** Quantos monstros o golpe atravessa além do primeiro. */
    val atravessa: Int = 0,
    /** Pixels que o herói anda a cada golpe (negativo: para trás, o coice da besta). */
    val passo: Float = 0f,
    val terceiro: Terceiro,
    /** Até onde chega a estocada longa do 3º (40 px; a lança de guerra, 48). */
    val alcanceDoTerceiro: Float = 40f,
    /** Quanto o 3º empurra, em pixels. */
    val empurraNoTerceiro: Float = 0f,
    /** O raio do estouro do 3º (o orbe grande, o virote do sol). */
    val estouroDoTerceiro: Float = 0f,
    /** A parte da vida que o 3º cura (o selo, o machado do sol). */
    val curaNoTerceiro: Float = 0f,
    /** Segundos que a propriedade de prender segura. */
    val prende: Float = 0.5f,
    /** A parte do dano de frente que o escudo segura enquanto o herói ataca (só o martelo). */
    val bloqueio: Float = 0f,
    /** Quanto o passo do herói é multiplicado (o escudo pipa pesa). */
    val velocidadeDoHeroi: Float = 1f,
    val propriedades: List<Propriedade> = emptyList(),
    val especiais: Set<Especial> = emptySet(),
    /** A arma básica: rastro branco e +10% de postura. */
    val pura: Boolean = false,
    val cor1: Int = CorDoRastro.BRANCO,
    val cor2: Int = CorDoRastro.BRANCO,
    val arma: Arma? = null,
) {
    /** Quanto a postura que a arma gasta é multiplicada: a pura gasta 10% a mais. */
    val fatorDePostura: Float get() = if (pura) POSTURA_DA_PURA else 1f

    val aDistancia: Boolean get() = forma.aDistancia

    fun tem(e: Especial) = e in especiais
    fun tem(p: Propriedade) = p in propriedades

    companion object {
        /** O centro do círculo da pancada do martelo fica tantos pixels à frente do herói. */
        const val CENTRO_DA_PANCADA = 14f

        /** A arma pura (sem propriedade) gasta 10% a mais de postura. */
        const val POSTURA_DA_PURA = 1.1f

        /** O ataque da arma básica do tipo (a primeira dele; a lança, a de javali). */
        fun de(tipo: TipoDeArma): AtaqueDaArma = de(Arma.entries.first { it.tipo == tipo && it != Arma.FORCADO })

        /** O ataque de cada uma das 71 armas. */
        fun de(arma: Arma): AtaqueDaArma = TABELA.getValue(arma)

        private val TABELA: Map<Arma, AtaqueDaArma> by lazy { Arma.entries.associateWith { criar(it) } }

        /** O golpe da família [f] sem nada da arma: a forma, o ritmo e o 3º golpe de todas as armas dela. */
        internal fun daFamilia(f: FamiliaDeArma): AtaqueDaArma = base(f)

        /** O golpe de cada família, antes do que a arma muda (veja a tabela A.1 do adendo). */
        private fun base(f: FamiliaDeArma): AtaqueDaArma = when (f) {
            FamiliaDeArma.FORCADO -> AtaqueDaArma(
                f, FormaDoAtaque.LINHA, alcance = 22f, largura = 8f, dano = 70, cadencia = 0.55f, passo = 2f,
                terceiro = Terceiro.REVIRADA, empurraNoTerceiro = 16f,
            )
            FamiliaDeArma.ESPADA -> AtaqueDaArma(
                f, FormaDoAtaque.ARCO, alcance = 20f, angulo = 120f, dano = 57, cadencia = 0.45f, passo = 4f,
                terceiro = Terceiro.GIRO, empurraNoTerceiro = 16f,
            )
            FamiliaDeArma.LANCA -> AtaqueDaArma(
                f, FormaDoAtaque.LINHA, alcance = 30f, largura = 8f, dano = 75, cadencia = 0.6f,
                terceiro = Terceiro.ESTOCADA_LONGA,
            )
            FamiliaDeArma.MACHADO -> AtaqueDaArma(
                f, FormaDoAtaque.ARCO, alcance = 20f, angulo = 160f, dano = 80, cadencia = 0.7f,
                terceiro = Terceiro.RODOPIO,
            )
            FamiliaDeArma.MARTELO -> AtaqueDaArma(
                f, FormaDoAtaque.CIRCULO, alcance = 24f, largura = 12f, dano = 100, cadencia = 0.75f,
                terceiro = Terceiro.TREMOR, bloqueio = 0.3f,
            )
            FamiliaDeArma.ADAGAS -> AtaqueDaArma(
                f, FormaDoAtaque.ARCO, alcance = 14f, angulo = 90f, dano = 24, cadencia = 0.3f, passo = 6f,
                terceiro = Terceiro.ATRAVESSAR,
            )
            FamiliaDeArma.ARCO -> AtaqueDaArma(
                f, FormaDoAtaque.TIRO, alcance = 110f, velocidadeDoTiro = 240f, dano = 75, cadencia = 0.6f,
                terceiro = Terceiro.FLECHA_CARREGADA,
            )
            FamiliaDeArma.BESTA -> AtaqueDaArma(
                f, FormaDoAtaque.TIRO, alcance = 100f, velocidadeDoTiro = 300f, dano = 95, cadencia = 0.8f, passo = -3f,
                terceiro = Terceiro.VIROTE_PESADO, empurraNoTerceiro = 10f,
            )
            FamiliaDeArma.CAJADO -> AtaqueDaArma(
                f, FormaDoAtaque.ORBE, alcance = 90f, velocidadeDoTiro = 150f, vira = 90f, dano = 65, cadencia = 0.7f,
                terceiro = Terceiro.ORBE_GRANDE, estouroDoTerceiro = 14f,
            )
            FamiliaDeArma.CETRO -> AtaqueDaArma(
                f, FormaDoAtaque.FEIXE, alcance = 80f, dano = 60, cadencia = 0.6f,
                terceiro = Terceiro.SELO, curaNoTerceiro = 0.02f,
            )
            FamiliaDeArma.GRIMORIO -> AtaqueDaArma(
                f, FormaDoAtaque.MAO, alcance = 85f, velocidadeDoTiro = 120f, vira = 360f, dano = 60, cadencia = 0.65f,
                terceiro = Terceiro.AGARRAR,
            )
        }

        private fun criar(a: Arma): AtaqueDaArma {
            val c = CorDoRastro
            val f = if (a == Arma.FORCADO) FamiliaDeArma.FORCADO else FamiliaDeArma.de(a.tipo)
            val b = base(f).copy(arma = a)
            fun p(vararg ps: Propriedade) = ps.toList()
            fun e(vararg es: Especial) = es.toSet()
            return when (a) {
                Arma.FORCADO -> b.copy(pura = true)

                // Espada
                Arma.ESPADA_DA_VANGUARDA -> b.copy(pura = true)
                Arma.ESPADA_LONGA -> b.copy(alcance = 24f, angulo = 140f, cadencia = 0.5f, cor1 = c.PRATA, cor2 = c.AZUL_ACO)
                Arma.SABRE_CRESCENTE -> b.copy(propriedades = p(Propriedade.FRIO), especiais = e(Especial.MEIA_LUA), cor1 = c.AZUL_LUA, cor2 = c.BRANCO)
                Arma.FLAMBERGA_SOLAR -> b.copy(propriedades = p(Propriedade.LUZ, Propriedade.QUEIMAR), cor1 = c.LARANJA, cor2 = c.AMARELO)
                Arma.PRESA_DE_DRAGAO -> b.copy(propriedades = p(Propriedade.SANGRAR), cor1 = c.VERMELHO, cor2 = c.DOURADO)
                Arma.RAPIEIRA_DO_CORSARIO -> b.copy(
                    forma = FormaDoAtaque.LINHA, alcance = 26f, largura = 6f, angulo = 0f, cadencia = 0.35f, dano = 47,
                    terceiro = Terceiro.ESTOCADA_DUPLA, empurraNoTerceiro = 0f, propriedades = p(Propriedade.ENCHARCAR),
                    cor1 = c.CIANO, cor2 = c.BRANCO,
                )
                Arma.LAMINA_DE_OBSIDIANA -> b.copy(propriedades = p(Propriedade.RACHAR), especiais = e(Especial.FENDA), cor1 = c.PRETO, cor2 = c.VERMELHO)

                // Lança
                Arma.LANCA_DE_JAVALI -> b.copy(pura = true, empurraNoTerceiro = 24f)
                Arma.LANCA_DE_GUERRA -> b.copy(alcance = 36f, cadencia = 0.7f, alcanceDoTerceiro = 48f, cor1 = c.PRATA, cor2 = c.PRATA)
                Arma.GLAIVE_LUNAR -> b.copy(
                    forma = FormaDoAtaque.ARCO, alcance = 26f, angulo = 140f, largura = 0f, propriedades = p(Propriedade.FRIO),
                    cor1 = c.AZUL_LUA, cor2 = c.BRANCO_AZULADO,
                )
                Arma.LANCA_DOS_RAIOS -> b.copy(propriedades = p(Propriedade.CHOQUE), cor1 = c.AMARELO, cor2 = c.BRANCO)
                Arma.LANCA_DRAGAO -> b.copy(propriedades = p(Propriedade.DRAGAO), cor1 = c.VERMELHO, cor2 = c.LARANJA)
                Arma.TRIDENTE_DAS_MARES -> b.copy(terceiro = Terceiro.TRES_PONTAS, propriedades = p(Propriedade.ENCHARCAR), cor1 = c.CIANO, cor2 = c.AZUL)
                Arma.ALABARDA -> b.copy(cadencia = 0.7f, terceiro = Terceiro.CEIFA, cor1 = c.PRATA, cor2 = c.MARROM)

                // Machado
                Arma.MACHADO_BARBADO -> b.copy(pura = true)
                Arma.MACHADO_DE_BATALHA -> b.copy(especiais = e(Especial.FURIA), cor1 = c.PRATA, cor2 = c.VERMELHO)
                Arma.MACHADO_DAS_DUAS_LUAS -> b.copy(terceiro = Terceiro.ARREMESSO, cor1 = c.AZUL_LUA, cor2 = c.BRANCO_AZULADO)
                Arma.MACHADO_DO_SOL -> b.copy(propriedades = p(Propriedade.LUZ), curaNoTerceiro = 0.01f, cor1 = c.LARANJA, cor2 = c.DOURADO)
                Arma.MACHADO_SERRILHADO -> b.copy(propriedades = p(Propriedade.SANGRAR), cor1 = c.VERMELHO_ESCURO, cor2 = c.VERMELHO)
                Arma.MACHADO_DE_OBSIDIANA -> b.copy(propriedades = p(Propriedade.RACHAR), especiais = e(Especial.FENDA), cor1 = c.PRETO, cor2 = c.LARANJA)
                Arma.MACHADO_DO_BOSQUE -> b.copy(propriedades = p(Propriedade.PRENDER), cor1 = c.VERDE, cor2 = c.MARROM)

                // Martelo e escudo
                Arma.MACA_E_BROQUEL -> b.copy(pura = true)
                Arma.MARTELO_E_ESCUDO_PIPA -> b.copy(bloqueio = 0.5f, velocidadeDoHeroi = 0.9f, cor1 = c.PRATA, cor2 = c.AZUL)
                Arma.MARTELO_E_PAVES_LUNAR -> b.copy(propriedades = p(Propriedade.FRIO), especiais = e(Especial.REFLETE), cor1 = c.AZUL_LUA, cor2 = c.BRANCO_AZULADO)
                Arma.MALHO_E_ESCUDO_DO_SOL -> b.copy(propriedades = p(Propriedade.LUZ), especiais = e(Especial.LUZ_NO_BLOQUEIO), cor1 = c.DOURADO, cor2 = c.LARANJA)
                Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> b.copy(especiais = e(Especial.DEVOLVE), cor1 = c.VERDE_ESCURO, cor2 = c.VERMELHO)
                Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> b.copy(especiais = e(Especial.CHAO_EM_BRASA), cor1 = c.PRETO, cor2 = c.LARANJA)
                Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> b.copy(especiais = e(Especial.PRENDE_NO_TERCEIRO), cor1 = c.VERDE, cor2 = c.MARROM)

                // Arco
                Arma.ARCO_DE_CACA -> b.copy(pura = true, vira = 60f)
                Arma.ARCO_RECURVO -> b.copy(alcance = 130f, velocidadeDoTiro = 300f, cor1 = c.PRATA, cor2 = c.PRATA)
                Arma.ARCO_CRESCENTE -> b.copy(terceiro = Terceiro.LEQUE_DE_FLECHAS, propriedades = p(Propriedade.FRIO), cor1 = c.AZUL_LUA, cor2 = c.AZUL_LUA)
                Arma.ARCO_DOS_RAIOS -> b.copy(propriedades = p(Propriedade.CHOQUE), cor1 = c.AMARELO, cor2 = c.AMARELO)
                Arma.ARCO_DE_OSSO_DE_DRAGAO -> b.copy(propriedades = p(Propriedade.DRAGAO), cor1 = c.VERMELHO, cor2 = c.OSSO)
                Arma.ARCO_ELFICO -> b.copy(atravessa = 1, especiais = e(Especial.PARADO_CARREGA), cor1 = c.VERDE_CLARO, cor2 = c.BRANCO)
                Arma.ARCO_DE_CHIFRE -> b.copy(especiais = e(Especial.EMPURRA_A_FLECHA), cor1 = c.MARROM, cor2 = c.OSSO)

                // Besta
                Arma.BESTA_LEVE -> b.copy(pura = true, cadencia = 0.7f, dano = 85)
                Arma.BESTA_DE_CACA -> b.copy(especiais = e(Especial.MARCA_NO_TERCEIRO), cor1 = c.PRATA, cor2 = c.VERDE)
                Arma.BESTA_DE_REPETICAO -> b.copy(cadencia = 1.0f, especiais = e(Especial.RAJADA), cor1 = c.PRATA, cor2 = c.AMARELO)
                Arma.BESTA_PESADA_DO_SOL -> b.copy(
                    dano = 120, cadencia = 1.0f, propriedades = p(Propriedade.LUZ), especiais = e(Especial.ESTOURO_NO_TERCEIRO),
                    estouroDoTerceiro = 10f, cor1 = c.DOURADO, cor2 = c.LARANJA,
                )
                Arma.BESTA_MANDIBULA -> b.copy(propriedades = p(Propriedade.PRENDER), prende = 0.8f, cor1 = c.VERMELHO, cor2 = c.OSSO)
                Arma.BESTA_DE_MAO_DO_CORSARIO -> b.copy(alcance = 70f, cadencia = 0.55f, dano = 70, propriedades = p(Propriedade.ENCHARCAR), cor1 = c.CIANO, cor2 = c.MARROM)
                Arma.BESTA_ARPAO -> b.copy(especiais = e(Especial.PUXA_NO_TERCEIRO), empurraNoTerceiro = 0f, cor1 = c.AZUL, cor2 = c.CORDA)

                // Adagas
                Arma.PUNHAL_E_FACAS -> b.copy(pura = true, especiais = e(Especial.FACA_NO_TERCEIRO))
                Arma.ADAGAS_GEMEAS -> b.copy(cadencia = 0.28f, cor1 = c.PRATA, cor2 = c.PRATA)
                Arma.KRIS_LUNARES -> b.copy(propriedades = p(Propriedade.VENENO), cor1 = c.AZUL, cor2 = c.VERDE)
                Arma.ADAGAS_DO_SOL -> b.copy(propriedades = p(Propriedade.LUZ), especiais = e(Especial.ATORDOA_DEMONIO), cor1 = c.DOURADO, cor2 = c.DOURADO)
                Arma.GARRAS_DE_DRAGAO -> b.copy(propriedades = p(Propriedade.DRAGAO), especiais = e(Especial.SANGRA_NO_CRITICO), cor1 = c.VERMELHO, cor2 = c.VERMELHO)
                Arma.PUNHAIS_DE_OBSIDIANA -> b.copy(propriedades = p(Propriedade.RACHAR), cor1 = c.PRETO, cor2 = c.VERMELHO)
                Arma.JAMBIYAS_DO_DESERTO -> b.copy(especiais = e(Especial.AREIA), cor1 = c.AREIA, cor2 = c.DOURADO)

                // Cajado
                Arma.CAJADO_DE_GALHO_VIVO -> b.copy(propriedades = p(Propriedade.PRENDER), cor1 = c.VERDE, cor2 = c.VERDE_CLARO)
                Arma.CAJADO_DOS_ELEMENTOS -> b.copy(especiais = e(Especial.ELEMENTOS), cor1 = c.LARANJA, cor2 = c.AMARELO)
                Arma.CAJADO_DA_LUA -> b.copy(propriedades = p(Propriedade.FRIO), especiais = e(Especial.CONGELA_LACAIOS), cor1 = c.AZUL_GELO, cor2 = c.BRANCO)
                Arma.CAJADO_DO_SOL -> b.copy(propriedades = p(Propriedade.LUZ, Propriedade.QUEIMAR), estouroDoTerceiro = 18f, cor1 = c.DOURADO, cor2 = c.LARANJA)
                Arma.CAJADO_DO_DRAGAO -> b.copy(
                    forma = FormaDoAtaque.SOPRO, alcance = 40f, angulo = 40f, velocidadeDoTiro = 0f, vira = 0f,
                    propriedades = p(Propriedade.QUEIMAR), cor1 = c.VERMELHO, cor2 = c.LARANJA,
                )
                Arma.CAJADO_DE_CORAL -> b.copy(propriedades = p(Propriedade.ENCHARCAR), especiais = e(Especial.RICOCHETE), cor1 = c.ROSA, cor2 = c.CIANO)
                Arma.CAJADO_DE_BRASA -> b.copy(propriedades = p(Propriedade.QUEIMAR), especiais = e(Especial.ACENDE_O_TRIGO), cor1 = c.LARANJA, cor2 = c.VERMELHO)

                // Cetro
                Arma.BORDAO_DO_PEREGRINO -> b.copy(pura = true, curaNoTerceiro = 0.03f)
                Arma.CETRO_DO_SOL_NASCENTE -> b.copy(propriedades = p(Propriedade.LUZ), cor1 = c.DOURADO, cor2 = c.DOURADO)
                Arma.CETRO_DA_PEROLA -> b.copy(especiais = e(Especial.RICOCHETE), cor1 = c.BRANCO_AZULADO, cor2 = c.BRANCO)
                Arma.CETRO_DA_ESTRELA -> b.copy(terceiro = Terceiro.ESTRELA, curaNoTerceiro = 0f, cor1 = c.AMARELO, cor2 = c.BRANCO)
                Arma.CETRO_DAS_ASAS -> b.copy(especiais = e(Especial.ASAS), cor1 = c.BRANCO, cor2 = c.AZUL)
                Arma.LANTERNA_SAGRADA -> b.copy(especiais = e(Especial.LANTERNA), cor1 = c.AMBAR, cor2 = c.AMBAR)
                Arma.CETRO_DO_LOTUS -> b.copy(especiais = e(Especial.LOTUS), cor1 = c.ROSA, cor2 = c.BRANCO)

                // Grimório
                Arma.LIVRO_DE_FIVELAS -> b.copy(pura = true, cor1 = c.ROXO, cor2 = c.CINZA)
                Arma.GRIMORIO_DO_OLHO -> b.copy(especiais = e(Especial.OLHO), cor1 = c.ROXO, cor2 = c.VERMELHO)
                Arma.GRIMORIO_ACORRENTADO -> b.copy(propriedades = p(Propriedade.PRENDER), prende = 0.8f, especiais = e(Especial.CORRENTE), cor1 = c.CINZA, cor2 = c.ROXO)
                Arma.GRIMORIO_DO_ECLIPSE -> b.copy(especiais = e(Especial.PUXA_VIZINHOS), cor1 = c.PRETO, cor2 = c.LARANJA)
                Arma.GRIMORIO_DE_ESCAMAS -> b.copy(especiais = e(Especial.ESCUDO_DO_DANO), cor1 = c.VERDE, cor2 = c.ROXO)
                Arma.GRIMORIO_DO_CORVO -> b.copy(especiais = e(Especial.CORVINHOS), cor1 = c.PRETO, cor2 = c.AZUL)
                Arma.GRIMORIO_DE_RAIZES -> b.copy(propriedades = p(Propriedade.DRENAR), especiais = e(Especial.PRENDE_NO_TERCEIRO), cor1 = c.VERDE_ESCURO, cor2 = c.ROXO)
            }
        }
    }
}
