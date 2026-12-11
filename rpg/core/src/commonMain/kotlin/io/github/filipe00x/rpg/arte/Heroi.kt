package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Uma peça de um desenho em camadas: o sprite e a posição dele na grade do desenho inteiro. */
class Peca(val x: Int, val y: Int, val sprite: Sprite) {
    /** A mesma peça com as cores trocadas, como nos níveis do material. */
    fun recolorida(trocas: Map<Int, Int>) = if (trocas.isEmpty()) this else Peca(x, y, sprite.recolorir(trocas))
}

private const val SIMBOLOS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"

/** Lê uma peça exportada: as cores em hexadecimal, separadas por espaço, e o desenho com um símbolo por cor. */
internal fun peca(x: Int, y: Int, cores: String, desenho: String): Peca {
    val paleta = HashMap<Char, Int>()
    for ((i, hex) in cores.split(' ').withIndex()) paleta[SIMBOLOS[i]] = Cor.rgb(hex.toInt(16))
    return Peca(x, y, Sprite.de(desenho, paleta))
}

/** Tabela de trocas de cor a partir de pares 0xRRGGBB. */
internal fun trocas(vararg pares: Pair<Int, Int>): Map<Int, Int> =
    pares.associate { (de, para) -> Cor.rgb(de) to Cor.rgb(para) }

/** Tons de pele da criação do personagem. Cada rampa vai do tom mais escuro ao mais claro. */
enum class TomDePele(val nome: String, val rampa: IntArray) {
    CLARA("Clara", intArrayOf(0x8A5A4A, 0xC8907A, 0xF0C4A8, 0xFFE4D0)),
    ROSADA("Rosada", intArrayOf(0x8C4A44, 0xC6766A, 0xEAA692, 0xF8CEBC)),
    DOURADA("Dourada", DesenhosDoHeroi.PELE_PADRAO),
    MORENA("Morena", intArrayOf(0x55301C, 0x8A5434, 0xB4784C, 0xD69C6C)),
    BRONZE("Bronze", intArrayOf(0x452614, 0x724022, 0x9A5E36, 0xBE824E)),
    ESCURA("Escura", intArrayOf(0x2C1912, 0x4C2E1E, 0x6E4630, 0x926446)),
}

/** Cores de cabelo da criação do personagem. */
enum class CorDoCabelo(val nome: String, val rampa: IntArray) {
    CASTANHO("Castanho", DesenhosDoHeroi.CABELO_PADRAO),
    PRETO("Preto", intArrayOf(0x0E0E16, 0x1E1E2C, 0x34344A, 0x52526C)),
    LOIRO("Loiro", intArrayOf(0x7A5418, 0xB8862C, 0xE2B848, 0xF8E08A)),
    RUIVO("Ruivo", intArrayOf(0x5A1A0E, 0x96321A, 0xC85426, 0xEC8040)),
    GRISALHO("Grisalho", intArrayOf(0x4A4A56, 0x7E7E8C, 0xB2B2BE, 0xE4E4EC)),
    AZUL_NOITE("Azul-noite", intArrayOf(0x101838, 0x1E2E66, 0x30489A, 0x5070C8)),
    VERMELHO("Vermelho", intArrayOf(0x4A0A14, 0x861828, 0xC02A3A, 0xE85A60)),
    VERDE_MUSGO("Verde-musgo", intArrayOf(0x14261A, 0x26422C, 0x3C6440, 0x5A8A58)),
}

/** A roupa que o herói usa quando está sem armadura no peito. */
enum class RoupaInicial(val nome: String, val descricao: String) {
    LENHADOR("Lenhador", "Camisa, colete de couro e lenço vermelho"),
    LAVRADOR("Lavrador", "Chapéu de palha e túnica azul"),
    ANDARILHO("Andarilho", "Capa verde e túnica cor de ferrugem"),
    ;

    internal val tronco: Peca get() = when (this) {
        LENHADOR -> DesenhosDoHeroi.LENHADOR_TRONCO
        LAVRADOR -> DesenhosDoHeroi.LAVRADOR_TRONCO
        ANDARILHO -> DesenhosDoHeroi.ANDARILHO_TRONCO
    }
    internal val pernas: Peca get() = when (this) {
        LENHADOR -> DesenhosDoHeroi.LENHADOR_PERNAS
        LAVRADOR -> DesenhosDoHeroi.LAVRADOR_PERNAS
        ANDARILHO -> DesenhosDoHeroi.ANDARILHO_PERNAS
    }
    internal val pes: Peca get() = when (this) {
        LENHADOR -> DesenhosDoHeroi.LENHADOR_PES
        LAVRADOR -> DesenhosDoHeroi.LAVRADOR_PES
        ANDARILHO -> DesenhosDoHeroi.ANDARILHO_PES
    }
}

/** Aparência escolhida antes da jornada. Vale para todas as telas. */
class Aparencia(
    val nome: String = "Herói",
    val pele: TomDePele = TomDePele.DOURADA,
    val cabelo: CorDoCabelo = CorDoCabelo.CASTANHO,
    val roupa: RoupaInicial = RoupaInicial.LENHADOR,
) {
    /** Os desenhos usam a pele e o cabelo padrão; estas trocas põem as cores escolhidas. */
    internal val trocas: Map<Int, Int> by lazy {
        buildMap {
            for (i in DesenhosDoHeroi.PELE_PADRAO.indices) {
                put(Cor.rgb(DesenhosDoHeroi.PELE_PADRAO[i]), Cor.rgb(pele.rampa[i]))
                put(Cor.rgb(DesenhosDoHeroi.CABELO_PADRAO[i]), Cor.rgb(cabelo.rampa[i]))
            }
        }
    }
}

/** As 3 linhas de armadura. Cada uma tem 5 níveis de material, que mudam as cores das peças. */
enum class LinhaDeArmadura(val nome: String, val materiais: List<String>) {
    PLACAS("Placas", listOf("Ferro", "Aço", "Prata-lunar", "Ouro solar", "Escama de dragão")),
    COURO("Couro", listOf("Couro cru", "Couro curtido", "Couro de lobo sombrio", "Couro de serpe", "Couro de dragão")),
    TECIDO("Tecido", listOf("Linho", "Lã fina", "Seda", "Seda celeste", "Tecido estelar")),
    ;

    /** Trocas de cor do nível [nivel] (1 a 5). */
    internal fun trocas(nivel: Int): Map<Int, Int> = when (this) {
        PLACAS -> DesenhosDoHeroi.NIVEIS_PLACAS
        COURO -> DesenhosDoHeroi.NIVEIS_COURO
        TECIDO -> DesenhosDoHeroi.NIVEIS_TECIDO
    }[nivel.coerceIn(1, 5) - 1]
}

/** Os conjuntos de armadura já desenhados, um de cada linha. */
enum class Conjunto(val nome: String, val linha: LinhaDeArmadura) {
    CAVALEIRO("Cavaleiro", LinhaDeArmadura.PLACAS),
    RASTREADOR("Rastreador", LinhaDeArmadura.COURO),
    SABIO("Sábio", LinhaDeArmadura.TECIDO),
    ;

    internal val cabeca: Peca get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_CABECA
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_CABECA
        SABIO -> DesenhosDoHeroi.SABIO_CABECA
    }
    internal val tronco: Peca get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_TRONCO
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_TRONCO
        SABIO -> DesenhosDoHeroi.SABIO_TRONCO
    }
    internal val pernas: Peca? get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_PERNAS
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_PERNAS
        SABIO -> null
    }
    /** Os pés que o peito mostra quando o herói está sem botas. */
    internal val pesSimples: Peca get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_PES
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_PES
        SABIO -> DesenhosDoHeroi.SABIO_PES
    }
    internal val luva: Peca? get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_LUVA
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_LUVA
        SABIO -> null
    }
    internal val botas: Peca? get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_BOTAS
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_BOTAS
        SABIO -> null
    }
    internal val capa: Peca? get() = when (this) {
        CAVALEIRO -> DesenhosDoHeroi.CAVALEIRO_CAPA
        RASTREADOR -> DesenhosDoHeroi.RASTREADOR_CAPA
        SABIO -> null
    }
    /** O chapéu do Sábio deixa o cabelo aparecer embaixo; o elmo e o capuz escondem tudo. */
    internal val escondeCabeloAte: Int get() = if (this == SABIO) DesenhosDoHeroi.CHAPEU_ESCONDE_ATE else DesenhosDoHeroi.ALTURA

    val temBotas get() = botas != null
    val temCapa get() = capa != null
}

/** Uma peça de armadura vestida: o conjunto e o nível do material, de 1 (I) a 5 (V). */
class Vestido(val conjunto: Conjunto, val nivel: Int) {
    internal fun pintar(peca: Peca?): Peca? = peca?.recolorida(conjunto.linha.trocas(nivel))
}

/** As 11 armas. A arma equipada define a classe. */
enum class Arma(val nome: String, val classe: String) {
    FORCADO("Forcado", "Lanceiro"),
    ESPADA("Espada", "Espadachim"),
    LANCA("Lança", "Lanceiro"),
    MACHADO("Machado", "Guerreiro"),
    MARTELO("Martelo e escudo", "Guardião"),
    ARCO("Arco", "Arqueiro"),
    BESTA("Besta", "Caçador"),
    ADAGAS("Adagas", "Assassino"),
    CAJADO("Cajado", "Mago Elemental"),
    CETRO("Cetro", "Clérigo"),
    GRIMORIO("Grimório", "Mago das Sombras"),
    ;

    internal val peca: Peca get() = when (this) {
        FORCADO -> DesenhosDoHeroi.ARMA_FORCADO
        ESPADA -> DesenhosDoHeroi.ARMA_ESPADA
        LANCA -> DesenhosDoHeroi.ARMA_LANCA
        MACHADO -> DesenhosDoHeroi.ARMA_MACHADO
        MARTELO -> DesenhosDoHeroi.ARMA_MARTELO
        ARCO -> DesenhosDoHeroi.ARMA_ARCO
        BESTA -> DesenhosDoHeroi.ARMA_BESTA
        ADAGAS -> DesenhosDoHeroi.ARMA_ADAGAS
        CAJADO -> DesenhosDoHeroi.ARMA_CAJADO
        CETRO -> DesenhosDoHeroi.ARMA_CETRO
        GRIMORIO -> DesenhosDoHeroi.ARMA_GRIMORIO
    }
}

/** O que o herói tem equipado nos espaços que aparecem no desenho. */
class Equipamento(
    val cabeca: Vestido? = null,
    val peito: Vestido? = null,
    val pes: Vestido? = null,
    val capa: Vestido? = null,
    val arma: Arma? = null,
) {
    companion object {
        /** Todas as peças de um conjunto, no mesmo nível. */
        fun completo(conjunto: Conjunto, nivel: Int, arma: Arma? = null): Equipamento {
            val v = Vestido(conjunto, nivel)
            return Equipamento(
                cabeca = v, peito = v,
                pes = if (conjunto.temBotas) v else null,
                capa = if (conjunto.temCapa) v else null,
                arma = arma,
            )
        }
    }
}

/** Monta os desenhos do herói com a aparência e o equipamento. */
object Heroi {
    const val LARGURA = DesenhosDoHeroi.LARGURA
    const val ALTURA = DesenhosDoHeroi.ALTURA
    private val CONTORNO = Cor.rgb(0x1A1420)

    /**
     * O herói grande (44×48), virado para a esquerda, para a criação e o equipamento. A ordem
     * das camadas é: capa, rosto, cabelo, pernas, pés, tronco, cabeça, arma e mão (ou luva).
     */
    fun grande(aparencia: Aparencia, eq: Equipamento = Equipamento()): Sprite {
        val img = Imagem(LARGURA, ALTURA)
        val p = Pincel(img)
        fun por(peca: Peca?) {
            if (peca != null) p.sprite(peca.sprite, peca.x, peca.y)
        }

        eq.capa?.let { por(it.pintar(it.conjunto.capa)) }
        por(DesenhosDoHeroi.ROSTO)
        val cabeca = eq.cabeca
        if (cabeca == null) {
            por(DesenhosDoHeroi.CABELO)
        } else if (cabeca.conjunto.escondeCabeloAte < ALTURA) {
            val y0 = cabeca.conjunto.escondeCabeloAte
            p.recortado(0, y0, LARGURA, ALTURA - y0) { por(DesenhosDoHeroi.CABELO) }
        }
        val peito = eq.peito
        val botas = eq.pes?.let { it.pintar(it.conjunto.botas) }
        // As botas entram no lugar dos pés. Se elas começam mais embaixo que os pés de antes,
        // o alto desses pés continua aparecendo, como uma perneira, para não abrir um vão
        // entre a perna e a bota.
        fun pes(semBotas: Peca?) {
            if (botas == null) return por(semBotas)
            if (semBotas != null && semBotas.y < botas.y) p.recortado(0, 0, LARGURA, botas.y) { por(semBotas) }
            por(botas)
        }
        if (peito == null) {
            val roupa = aparencia.roupa
            por(roupa.pernas)
            pes(roupa.pes)
            por(roupa.tronco)
        } else {
            por(peito.pintar(peito.conjunto.pernas))
            pes(peito.pintar(peito.conjunto.pesSimples))
            por(peito.pintar(peito.conjunto.tronco))
        }
        cabeca?.let { por(it.pintar(it.conjunto.cabeca)) }
        eq.arma?.let { por(it.peca) }
        por(peito?.let { it.pintar(it.conjunto.luva) } ?: DesenhosDoHeroi.MAO)
        contornar(img, CONTORNO)
        return Sprite.de(img).recolorir(aparencia.trocas)
    }

    /** O herói na arena, de lado, virado para a direita. Por enquanto só existe o lenhador com espada. */
    fun naArena(aparencia: Aparencia): Sprite = DesenhosDePersonagens.HEROI_ARENA.sprite.recolorir(aparencia.trocas)

    /** Onde ficam os pés do herói da arena, dentro do sprite. */
    const val PES_ARENA_X = 11
    const val PES_ARENA_Y = 25

    /**
     * O herói no mapa (16×20, de frente), com a arma nas costas. No mapa, o Cavaleiro aparece
     * de cota de malha e o Rastreador de couro; o Sábio ainda não tem desenho aqui.
     */
    fun noMapa(aparencia: Aparencia, peito: Conjunto? = null, arma: Arma? = Arma.ESPADA): Sprite {
        val d = DesenhosDePersonagens
        val img = Imagem(16, 20)
        val p = Pincel(img)
        fun por(peca: Peca) = p.sprite(peca.sprite, peca.x, peca.y)
        when (arma) {
            Arma.FORCADO, Arma.LANCA -> por(d.MAPA_ARMA_FORCADO)
            Arma.MACHADO -> por(d.MAPA_ARMA_MACHADO)
            null -> {}
            else -> por(d.MAPA_ARMA_ESPADA)
        }
        por(d.MAPA_CORPO)
        por(
            when (peito) {
                Conjunto.CAVALEIRO -> d.MAPA_ROUPA_MALHA
                Conjunto.RASTREADOR -> d.MAPA_ROUPA_COURO
                else -> when (aparencia.roupa) {
                    RoupaInicial.LENHADOR -> d.MAPA_ROUPA_LENHADOR
                    RoupaInicial.LAVRADOR -> d.MAPA_ROUPA_LAVRADOR
                    RoupaInicial.ANDARILHO -> d.MAPA_ROUPA_ANDARILHO
                }
            },
        )
        contornar(img, Cor.rgb(DesenhosDePersonagens.CONTORNO_MAPA))
        return Sprite.de(img).recolorir(aparencia.trocas)
    }
}
