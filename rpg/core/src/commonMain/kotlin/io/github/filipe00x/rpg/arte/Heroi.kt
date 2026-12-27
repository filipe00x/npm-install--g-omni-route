package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Uma peça de um desenho em camadas: o sprite e a posição dele na grade do desenho inteiro. */
class Peca(val x: Int, val y: Int, val sprite: Sprite) {
    /** A mesma peça com as cores trocadas. */
    fun recolorida(trocas: Map<Int, Int>) = if (trocas.isEmpty()) this else Peca(x, y, sprite.recolorir(trocas))

    /** O pixel da gema marcadora mais acima (e mais à esquerda), na grade do desenho inteiro; null se não tem gema. */
    internal val gema: Pair<Int, Int>? by lazy {
        val marcas = DesenhosDoHeroi.GEMA_MARCADORA.map { Cor.rgb(it) }.toSet()
        for (yy in 0 until sprite.altura) {
            for (xx in 0 until sprite.largura) {
                if (sprite[xx, yy] in marcas) return@lazy (x + xx) to (y + yy)
            }
        }
        null
    }
}

/**
 * Os quadros de alguém andando no mapa ([frente] e [costas], 4 de cada), todos com os pés em
 * ([PES_X], [PES_Y]).
 */
class Passos(val frente: List<Sprite>, val costas: List<Sprite>) {
    companion object {
        const val PES_X = 1 + DesenhosDoMapa.LARGURA / 2
        const val PES_Y = 2 + DesenhosDoMapa.ALTURA - 1

        /** A primeira linha das pernas, no desenho do mapa. */
        internal const val CINTURA = 17
    }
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

/** Herói ou heroína. Muda o rosto: a heroína tem cílios, a boca e o queixo mais finos. */
enum class Genero(val nome: String) {
    HEROI("Herói"),
    HEROINA("Heroína"),
}

/** Os penteados da criação do personagem. Chapéus e elmos escondem a parte de cima. */
enum class Penteado(val nome: String) {
    ESPETADO("Espetado"),
    LONGO("Longo"),
    RABO("Rabo de cavalo"),
    TRANCA("Trança"),
    COQUE("Coque"),
    CHANEL("Chanel"),
    ;

    internal val peca: Peca get() = when (this) {
        ESPETADO -> DesenhosDoHeroi.CABELO_ESPETADO
        LONGO -> DesenhosDoHeroi.CABELO_LONGO
        RABO -> DesenhosDoHeroi.CABELO_RABO
        TRANCA -> DesenhosDoHeroi.CABELO_TRANCA
        COQUE -> DesenhosDoHeroi.CABELO_COQUE
        CHANEL -> DesenhosDoHeroi.CABELO_CHANEL
    }

    internal val mapa: Peca get() = when (this) {
        ESPETADO -> DesenhosDoMapa.CABELO_ESPETADO
        LONGO -> DesenhosDoMapa.CABELO_LONGO
        RABO -> DesenhosDoMapa.CABELO_RABO
        TRANCA -> DesenhosDoMapa.CABELO_TRANCA
        COQUE -> DesenhosDoMapa.CABELO_COQUE
        CHANEL -> DesenhosDoMapa.CABELO_CHANEL
    }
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

    /** A roupa no herói do mapa (sem os pés e sem o chapéu de palha do lavrador). */
    internal val mapa: Peca get() = when (this) {
        LENHADOR -> DesenhosDoMapa.ROUPA_LENHADOR
        LAVRADOR -> DesenhosDoMapa.ROUPA_LAVRADOR
        ANDARILHO -> DesenhosDoMapa.ROUPA_ANDARILHO
    }
}

/** Aparência escolhida antes da jornada. Vale para todas as telas. */
class Aparencia(
    nome: String = "Herói",
    val pele: TomDePele = TomDePele.DOURADA,
    val cabelo: CorDoCabelo = CorDoCabelo.CASTANHO,
    val roupa: RoupaInicial = RoupaInicial.LENHADOR,
    val genero: Genero = Genero.HEROI,
    val penteado: Penteado = Penteado.ESPETADO,
) {
    /** O nome do herói, sem espaços nas pontas e com no máximo [MAXIMO_DO_NOME] letras. */
    val nome: String = nome.trim().take(MAXIMO_DO_NOME)

    /** Os desenhos usam a pele e o cabelo padrão; estas trocas põem as cores escolhidas. */
    internal val trocas: Map<Int, Int> by lazy {
        buildMap {
            for (i in DesenhosDoHeroi.PELE_PADRAO.indices) {
                put(Cor.rgb(DesenhosDoHeroi.PELE_PADRAO[i]), Cor.rgb(pele.rampa[i]))
                put(Cor.rgb(DesenhosDoHeroi.CABELO_PADRAO[i]), Cor.rgb(cabelo.rampa[i]))
            }
        }
    }

    companion object {
        /** O nome tem no máximo 10 letras, para caber na etiqueta e nas falas do relógio. */
        const val MAXIMO_DO_NOME = 10
    }
}

/**
 * Os 8 tiers do equipamento. Todas as peças de um mesmo desenho servem do tier 1 ao 8: o que muda é a
 * força e a cor da gema que cada peça leva. Nos tiers 7 e 8 a gema brilha.
 */
enum class Tier {
    T1, T2, T3, T4, T5, T6, T7, T8;

    val numero: Int get() = ordinal + 1
    val nome: String get() = "T$numero"

    /** A pedra da gema deste tier (quartzo no T1, diamante no T8). */
    val gema: String get() = DesenhosDoHeroi.GEMAS_DOS_TIERS[ordinal].first

    /** Os tiers 7 e 8 brilham. */
    val brilha: Boolean get() = numero >= 7

    internal val rampa: IntArray get() = DesenhosDoHeroi.GEMAS_DOS_TIERS[ordinal].second

    /** Troca as cores da gema marcadora pelas deste tier. */
    internal val trocas: Map<Int, Int> by lazy {
        DesenhosDoHeroi.GEMA_MARCADORA.indices.associate { Cor.rgb(DesenhosDoHeroi.GEMA_MARCADORA[it]) to Cor.rgb(rampa[it]) }
    }

    companion object {
        fun de(numero: Int): Tier = entries[numero.coerceIn(1, entries.size) - 1]
    }
}

/** Uma peça de armadura vestida: de qual conjunto e de qual tier. */
class Vestido(val conjunto: Conjunto, val tier: Tier = Tier.T1)

/**
 * A arma na mão e o tier dela. O forcado não tem tier. Com [dragao], a arma tem o visual que a bênção
 * do dragão dá: outras cores, escamas no cabo e o elemento em volta.
 */
class Empunhada(val arma: Arma, val tier: Tier = Tier.T1, val dragao: CorDoDragao? = null)

/** O que o herói tem equipado nos espaços que aparecem no desenho. */
class Equipamento(
    val cabeca: Vestido? = null,
    val peito: Vestido? = null,
    val pes: Vestido? = null,
    val capa: Vestido? = null,
    val arma: Empunhada? = null,
) {
    companion object {
        /** O começo da jornada: o camponês só tem o forcado. */
        val INICIAL = Equipamento(arma = Empunhada(Arma.FORCADO))

        /** Todas as peças de um conjunto (e a arma, se tiver), no mesmo tier. */
        fun completo(conjunto: Conjunto, tier: Tier = Tier.T1, arma: Arma? = null): Equipamento {
            val v = Vestido(conjunto, tier)
            return Equipamento(cabeca = v, peito = v, pes = v, capa = v, arma = arma?.let { Empunhada(it, tier) })
        }
    }
}

/** As partes do herói grande, cada uma numa imagem de 44×48 (veja [Heroi.camadas]). */
internal class CamadasDoHeroi(
    val capa: Imagem?,
    /** O rosto e o cabelo, por baixo do tronco (o pescoço some na gola). */
    val rosto: Imagem,
    val pernas: Imagem,
    val tronco: Imagem,
    /** O que vai na cabeça, por cima do tronco. */
    val elmo: Imagem?,
    val arma: Imagem?,
    val mao: Imagem,
)

/**
 * As partes do boneco do mapa, cada uma na sua imagem de 20×22, sem contorno e já com a pele e o cabelo escolhidos (veja
 * [Heroi.partesDoMapa]). O corpo da luta ([CorpoDaLuta]) mexe cada uma por si.
 */
internal class PartesDoMapa(
    val capa: Imagem?,
    /** O rosto, com o alto da cabeça pintado de cabelo, e a nuca, que é ele visto de trás. */
    val rosto: Imagem,
    val nuca: Imagem,
    val botas: Imagem,
    val peito: Imagem,
    /** O cabelo e o que vai na cabeça, por cima do peito: de frente e de costas. */
    val cabelo: Imagem,
    val cabeloDeCostas: Imagem,
)

/** Monta os desenhos do herói com a aparência e o equipamento. */
object Heroi {
    const val LARGURA = DesenhosDoHeroi.LARGURA
    const val ALTURA = DesenhosDoHeroi.ALTURA

    /**
     * O herói grande (44×48), virado para a esquerda, para a criação e o equipamento. A ordem das
     * camadas é: capa, rosto, cabelo, pernas, pés, tronco, cabeça, arma e mão (ou luva). Cada peça
     * leva a gema do seu tier; depois vêm a pele e o cabelo escolhidos, o contorno colorido e o
     * brilho das gemas dos tiers 7 e 8. [fase] faz o brilho piscar (some um pouco nas fases ímpares).
     */
    fun grande(aparencia: Aparencia, eq: Equipamento = Equipamento(), fase: Int = 0): Sprite {
        val img = Imagem(LARGURA, ALTURA)
        val p = Pincel(img)
        val brilhos = mutableListOf<Pair<Pair<Int, Int>, Tier>>()
        fun por(peca: Peca?, tier: Tier? = null, dragao: CorDoDragao? = null) {
            if (peca == null) return
            val base = if (dragao == null) peca else ArmasDosDragoes.transformar(peca, dragao)
            if (tier == null) {
                p.sprite(base.sprite, base.x, base.y)
                return
            }
            val pintada = base.recolorida(tier.trocas)
            p.sprite(pintada.sprite, pintada.x, pintada.y)
            if (tier.brilha) peca.gema?.let { brilhos += it to tier }
        }

        eq.capa?.let { por(it.conjunto.desenho.capa, it.tier) }
        por(if (aparencia.genero == Genero.HEROINA) DesenhosDoHeroi.ROSTO_FEMININO else DesenhosDoHeroi.ROSTO)
        val cabelo = aparencia.penteado.peca
        val cabeca = eq.cabeca
        if (cabeca == null) {
            por(cabelo)
        } else {
            val y0 = cabeca.conjunto.desenho.escondeCabeloAte
            if (y0 < ALTURA) p.recortado(0, y0, LARGURA, ALTURA - y0) { por(cabelo) }
        }
        val peito = eq.peito
        val botas = eq.pes
        // As botas entram no lugar dos pés. Se elas começam mais embaixo que os pés de antes,
        // o alto desses pés continua aparecendo, como uma perneira, para não abrir um vão
        // entre a perna e a bota.
        fun pes(semBotas: Peca?, tier: Tier?) {
            if (botas == null) return por(semBotas, tier)
            val b = botas.conjunto.desenho.botas
            if (semBotas != null && semBotas.y < b.y) p.recortado(0, 0, LARGURA, b.y) { por(semBotas, tier) }
            por(b, botas.tier)
        }
        if (peito == null) {
            val roupa = aparencia.roupa
            por(roupa.pernas)
            pes(roupa.pes, null)
            por(roupa.tronco)
        } else {
            val d = peito.conjunto.desenho
            por(d.pernas, peito.tier)
            pes(d.pesSimples, peito.tier)
            por(d.tronco, peito.tier)
        }
        cabeca?.let { por(it.conjunto.desenho.cabeca, it.tier) }
        eq.arma?.let { por(it.arma.peca, if (it.arma.temTier) it.tier else null, it.dragao) }
        por(peito?.conjunto?.desenho?.luva ?: DesenhosDoHeroi.MAO)
        for (i in img.pixels.indices) aparencia.trocas[img.pixels[i]]?.let { img.pixels[i] = it }
        contornarColorido(img)
        eq.arma?.let { e -> e.dragao?.let { ArmasDosDragoes.aura(img, e.arma.peca, it, fase) } }
        for ((gema, tier) in brilhos) brilhar(p, gema, tier, fase)
        return Sprite.de(img)
    }

    /**
     * As mesmas camadas de [grande], cada parte na sua imagem e sem contorno, já com a pele, o cabelo e as gemas: o corpo
     * da luta ([CorpoDaLuta]) mexe cada uma por si.
     */
    internal fun camadas(aparencia: Aparencia, eq: Equipamento): CamadasDoHeroi {
        fun camada(pintar: Pincel.() -> Unit): Imagem {
            val img = Imagem(LARGURA, ALTURA)
            Pincel(img).pintar()
            for (i in img.pixels.indices) aparencia.trocas[img.pixels[i]]?.let { img.pixels[i] = it }
            return img
        }
        fun Pincel.por(peca: Peca?, tier: Tier? = null) {
            if (peca == null) return
            val pintada = if (tier == null) peca else peca.recolorida(tier.trocas)
            sprite(pintada.sprite, pintada.x, pintada.y)
        }
        val peito = eq.peito
        val botas = eq.pes
        val cabeca = eq.cabeca
        val rosto = camada {
            por(if (aparencia.genero == Genero.HEROINA) DesenhosDoHeroi.ROSTO_FEMININO else DesenhosDoHeroi.ROSTO)
            val y0 = cabeca?.conjunto?.desenho?.escondeCabeloAte ?: 0
            if (y0 < Heroi.ALTURA) recortado(0, y0, LARGURA, Heroi.ALTURA - y0) { por(aparencia.penteado.peca) }
        }
        val pernas = camada {
            val semBotas = if (peito == null) aparencia.roupa.pes else peito.conjunto.desenho.pesSimples
            por(if (peito == null) aparencia.roupa.pernas else peito.conjunto.desenho.pernas, peito?.tier)
            if (botas == null) {
                por(semBotas, peito?.tier)
            } else {
                val b = botas.conjunto.desenho.botas
                if (semBotas != null && semBotas.y < b.y) recortado(0, 0, LARGURA, b.y) { por(semBotas, peito?.tier) }
                por(b, botas.tier)
            }
        }
        return CamadasDoHeroi(
            capa = eq.capa?.let { c -> camada { por(c.conjunto.desenho.capa, c.tier) } },
            rosto = rosto,
            pernas = pernas,
            tronco = camada { por(if (peito == null) aparencia.roupa.tronco else peito.conjunto.desenho.tronco, peito?.tier) },
            elmo = cabeca?.let { c -> camada { por(c.conjunto.desenho.cabeca, c.tier) } },
            arma = eq.arma?.let { e ->
                camada { por(if (e.dragao == null) e.arma.peca else ArmasDosDragoes.transformar(e.arma.peca, e.dragao), if (e.arma.temTier) e.tier else null) }
            },
            mao = camada { por(peito?.conjunto?.desenho?.luva ?: DesenhosDoHeroi.MAO) },
        )
    }

    /** O brilho de uma gema dos tiers 7 e 8: uma estrelinha no canto de cima da gema. */
    private fun brilhar(p: Pincel, gema: Pair<Int, Int>, tier: Tier, fase: Int) {
        val (gx, gy) = gema
        val cx = gx - 1
        val cy = gy - 1
        val branco = Cor.rgb(0xFFFFFF)
        val claro = Cor.rgb(tier.rampa.last())
        val braco = (if (tier == Tier.T8) 2 else 1) - (fase and 1)
        p.ponto(cx, cy, branco)
        for (d in 1..braco) {
            p.ponto(cx - d, cy, claro)
            p.ponto(cx + d, cy, claro)
            p.ponto(cx, cy - d, claro)
            p.ponto(cx, cy + d, claro)
        }
        if (tier == Tier.T8 && fase and 1 == 0) p.ponto(gx + 3, gy + 2, branco)
    }

    /**
     * O herói no mapa (20×22, de frente), centrado nos pés. Cada conjunto tem a sua cabeça, o seu
     * peito, as suas botas e a sua capa; a arma vai nas costas (as adagas aparecem sobre os dois
     * ombros e o grimório pende do cinto). O tier não aparece no mapa: as peças são pequenas demais
     * para a gema.
     */
    fun noMapa(aparencia: Aparencia, eq: Equipamento = Equipamento.INICIAL): Sprite {
        val img = corpoNoMapa(aparencia, eq, armaNasCostas = true)
        contornarColorido(img)
        return Sprite.de(img)
    }

    /**
     * O corpo do herói do mapa, sem contorno; com [armaNasCostas], a arma vai nas costas. [deCostas]
     * desenha o herói visto de trás: o rosto vira a nuca (o mesmo contorno, com as cores do cabelo), e
     * a capa e a arma das costas vêm por cima de tudo.
     */
    private fun corpoNoMapa(aparencia: Aparencia, eq: Equipamento, armaNasCostas: Boolean, deCostas: Boolean = false, tracos: Tracos? = null): Imagem {
        val d = DesenhosDoMapa
        val img = Imagem(d.LARGURA, d.ALTURA)
        val p = Pincel(img)
        fun por(peca: Peca?) {
            if (peca != null) p.sprite(peca.sprite, peca.x, peca.y)
        }
        fun vestir(peca: Peca?) {
            if (peca != null) p.sprite(if (tracos == null || tracos.tingir.isEmpty()) peca.sprite else peca.sprite.recolorir(tracos.tingir), peca.x, peca.y)
        }
        val arma = if (!armaNasCostas) null else eq.arma?.arma?.let { if (it == Arma.FORCADO) d.FORCADO else it.tipo.mapa }
        val cabeca = eq.cabeca?.conjunto?.mapa
        val peito = eq.peito?.conjunto?.mapa
        // O chapéu de palha faz parte da roupa do lavrador: some com uma armadura no peito ou na cabeça.
        val adereco = tracos?.adereco?.takeIf { it != Adereco.NADA && cabeca == null }
        val chapeu = cabeca == null && peito == null && aparencia.roupa == RoupaInicial.LAVRADOR && adereco == null
        val rosto = if (aparencia.genero == Genero.HEROINA) d.ROSTO_FEMININO else d.ROSTO

        if (!deCostas) {
            vestir(eq.capa?.conjunto?.mapa?.capa)
            por(arma?.atras)
            por(rosto)
        } else {
            por(nuca(rosto))
        }
        // O alto da cabeça é couro cabeludo: nas beiras que o penteado não cobre, não aparece pele. Dentro de um elmo ou
        // de um capuz fechado, não aparece nada.
        val fechada = cabeca != null && cabeca.escondeCabeloAte >= CABECA_FECHADA
        for (y in rosto.y until TESTA) for (x in rosto.x until rosto.x + rosto.sprite.largura) {
            if (Cor.alfa(rosto.sprite[x - rosto.x, y - rosto.y]) == 0) continue
            if (fechada) img[x, y] = Cor.TRANSPARENTE else if (!deCostas) img[x, y] = Cor.rgb(DesenhosDoHeroi.CABELO_PADRAO[2])
        }
        vestir(eq.pes?.conjunto?.mapa?.botas ?: d.SAPATOS)
        vestir(peito?.peito ?: aparencia.roupa.mapa)
        if (!deCostas) tracos?.noRosto(p)
        val y0 = cabeca?.escondeCabeloAte ?: adereco?.escondeCabeloAte ?: if (chapeu) d.CHAPEU_LAVRADOR_ESCONDE else 0
        p.recortado(0, y0, d.LARGURA, d.ALTURA - y0) { por(aparencia.penteado.mapa) }
        tracos?.pontas?.let { cor ->
            val m = aparencia.penteado.mapa
            for (y in maxOf(9, m.y) until m.y + m.sprite.altura) for (x in m.x until m.x + m.sprite.largura) {
                if (Cor.alfa(m.sprite[x - m.x, y - m.y]) != 0) img[x, y] = Cor.rgb(cor)
            }
        }
        val daCabeca = if (deCostas) eq.cabeca?.conjunto?.let { CostasDaCabeca.de(it) } else cabeca?.cabeca
        por(daCabeca ?: if (chapeu) d.CHAPEU_LAVRADOR else null)
        if (cabeca == null) tracos?.naCabeca(p, deCostas)
        if (!deCostas) {
            por(arma?.frente)
        } else {
            vestir(eq.capa?.conjunto?.mapa?.capa)
            por(arma?.atras)
            por(arma?.frente)
        }
        for (i in img.pixels.indices) aparencia.trocas[img.pixels[i]]?.let { img.pixels[i] = it }
        return img
    }

    /** O boneco do mapa em partes, na mesma ordem de camadas de [corpoNoMapa], sem a arma das costas. */
    internal fun partesDoMapa(aparencia: Aparencia, eq: Equipamento): PartesDoMapa {
        val d = DesenhosDoMapa
        fun parte(pintar: Pincel.(Imagem) -> Unit): Imagem {
            val img = Imagem(d.LARGURA, d.ALTURA)
            Pincel(img).pintar(img)
            for (i in img.pixels.indices) aparencia.trocas[img.pixels[i]]?.let { img.pixels[i] = it }
            return img
        }
        fun Pincel.por(peca: Peca?) {
            if (peca != null) sprite(peca.sprite, peca.x, peca.y)
        }
        val cabeca = eq.cabeca?.conjunto?.mapa
        val peito = eq.peito?.conjunto?.mapa
        val chapeu = cabeca == null && peito == null && aparencia.roupa == RoupaInicial.LAVRADOR
        val rosto = if (aparencia.genero == Genero.HEROINA) d.ROSTO_FEMININO else d.ROSTO
        val fechada = cabeca != null && cabeca.escondeCabeloAte >= CABECA_FECHADA
        fun daCabeca(deCostas: Boolean) = parte { img ->
            por(if (deCostas) nuca(rosto) else rosto)
            for (y in rosto.y until TESTA) for (x in rosto.x until rosto.x + rosto.sprite.largura) {
                if (Cor.alfa(rosto.sprite[x - rosto.x, y - rosto.y]) == 0) continue
                if (fechada) img[x, y] = Cor.TRANSPARENTE else if (!deCostas) img[x, y] = Cor.rgb(DesenhosDoHeroi.CABELO_PADRAO[2])
            }
        }
        val y0 = cabeca?.escondeCabeloAte ?: if (chapeu) d.CHAPEU_LAVRADOR_ESCONDE else 0
        fun porCima(deCostas: Boolean) = parte {
            recortado(0, y0, d.LARGURA, d.ALTURA - y0) { por(aparencia.penteado.mapa) }
            val daCabeca = if (deCostas) eq.cabeca?.conjunto?.let { CostasDaCabeca.de(it) } else cabeca?.cabeca
            por(daCabeca ?: if (chapeu) d.CHAPEU_LAVRADOR else null)
        }
        return PartesDoMapa(
            capa = eq.capa?.let { c -> parte { por(c.conjunto.mapa.capa) } },
            rosto = daCabeca(false),
            nuca = daCabeca(true),
            botas = parte { por(eq.pes?.conjunto?.mapa?.botas ?: d.SAPATOS) },
            peito = parte { por(peito?.peito ?: aparencia.roupa.mapa) },
            cabelo = porCima(false),
            cabeloDeCostas = porCima(true),
        )
    }

    /** A primeira linha da testa, no desenho do mapa: acima dela só há cabelo. */
    private const val TESTA = 6

    /** Quem esconde o cabelo até aqui cobre a cabeça toda. */
    private const val CABECA_FECHADA = 13

    /**
     * A nuca: o contorno do [rosto] cheio de cabelo, nas cores do cabelo padrão (que as trocas da aparência depois
     * pintam com o cabelo escolhido). As mechas descem do alto, claras à esquerda, e escurecem no pescoço.
     */
    private fun nuca(rosto: Peca): Peca {
        val cabelo = DesenhosDoHeroi.CABELO_PADRAO.map { Cor.rgb(it) }
        val s = rosto.sprite
        val img = Imagem(s.largura, s.altura)
        for (y in 0 until s.altura) for (x in 0 until s.largura) {
            if (Cor.alfa(s[x, y]) == 0) continue
            val mecha = (x * 5 + y / 3) % 7 == 0
            val luz = 3.2f - 0.17f * x - 0.12f * y - if (mecha) 0.9f else 0f
            img[x, y] = cabelo[luz.toInt().coerceIn(if (y >= s.altura - 2) 0 else 1, if (y >= s.altura - 2) 1 else 3)]
        }
        return Peca(rosto.x, rosto.y, Sprite.de(img))
    }

    /**
     * O herói andando no mapa: 4 quadros de frente e 4 de costas (parado, um passo, parado, o outro
     * passo), como nos jogos de 16 bits. No passo, o tronco sobe 1 pixel, uma perna fica firme no chão
     * e o outro pé sobe 2. Os lados usam os quadros de frente, espelhados.
     */
    fun andandoNoMapa(aparencia: Aparencia, eq: Equipamento = Equipamento.INICIAL): Passos = andandoNoMapa(aparencia, eq, null)

    /** O mesmo, com os [tracos] de quem é da história: a barba, a coroa, os óculos. */
    internal fun andandoNoMapa(aparencia: Aparencia, eq: Equipamento, tracos: Tracos?): Passos {
        fun quadros(base: Imagem) = listOf(passo(base, 0), passo(base, 1), passo(base, 0), passo(base, -1))
        return Passos(
            quadros(corpoNoMapa(aparencia, eq, armaNasCostas = true, tracos = tracos)),
            quadros(corpoNoMapa(aparencia, eq, armaNasCostas = true, deCostas = true, tracos = tracos)),
        )
    }

    /** Um quadro do andar: [lado] 0 é parado; 1 levanta o pé da direita da tela, e -1, o da esquerda. */
    private fun passo(base: Imagem, lado: Int): Sprite {
        val d = DesenhosDoMapa
        val img = Imagem(d.LARGURA + 2, d.ALTURA + 3)
        val cintura = Passos.CINTURA
        fun copiar(x: Int, y: Int, dy: Int) {
            val cor = base[x, y]
            if (Cor.alfa(cor) != 0) img[x + 1, y + 2 + dy] = cor
        }
        if (lado == 0) {
            for (y in 0 until d.ALTURA) for (x in 0 until d.LARGURA) copiar(x, y, 0)
        } else {
            val levantaDireita = lado > 0
            // Primeiro as pernas: a que fica no chão estica 1 pixel para alcançar o tronco, que subiu;
            // a outra sobe 2, e o tronco cobre o alto dela.
            for (y in cintura until d.ALTURA) for (x in 0 until d.LARGURA) {
                val direita = x >= d.LARGURA / 2
                if (direita == levantaDireita) {
                    copiar(x, y, -2)
                } else {
                    copiar(x, y, 0)
                    if (y == cintura) copiar(x, y, -1)
                }
            }
            for (y in 0 until cintura) for (x in 0 until d.LARGURA) copiar(x, y, -1)
        }
        contornarColorido(img)
        return Sprite.de(img)
    }

    /** A arma que o herói segura na luta: o forcado tem a sua; as outras, uma por tipo. */
    private fun armaNaMao(eq: Equipamento): ArmaNaMao? {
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

    // As mãos do herói do mapa (o pixel de cima, de dentro de cada mão), de quem olha para ele.
    private const val MAO_DIREITA_X = 15
    private const val MAO_ESQUERDA_X = 4
    private const val MAO_Y = 16

    /**
     * O herói na luta: o mesmo do mapa, com a arma na mão em vez de nas costas, virado para a direita
     * (espelhe a [Figura] para a esquerda). Em guarda ([golpe] false), a arma fica em pé; no golpe, as
     * armas de bater e as de mirar (a besta, o cajado e o cetro) giram para a frente, e o arco e o
     * grimório só avançam, com a mão esticada. O escudo do martelo e a segunda adaga vão na outra mão.
     */
    fun naLuta(aparencia: Aparencia, eq: Equipamento = Equipamento.INICIAL, golpe: Boolean = false): Figura {
        val d = DesenhosDoMapa
        // Uma tela folgada, com o herói no meio; no fim, ela é recortada em volta do desenho.
        val margem = 16
        val largura = d.LARGURA + 2 * margem
        val altura = d.ALTURA + 2 * margem
        val img = Imagem(largura, altura)
        val p = Pincel(img)
        val corpo = corpoNoMapa(aparencia, eq, armaNasCostas = false)
        p.imagem(corpo, margem, margem)
        contornarColorido(img)

        val arma = armaNaMao(eq)
        if (arma != null) {
            val tipo = eq.arma?.arma?.tipo
            val gira = golpe && tipo != TipoDeArma.ARCO && tipo != TipoDeArma.GRIMORIO
            // No golpe, a mão vai para a frente (e um pouco para cima).
            val avanco = if (golpe) 2 else 0
            val sobe = if (!golpe) 0 else if (tipo == TipoDeArma.GRIMORIO) 3 else 1
            val maoX = margem + MAO_DIREITA_X + avanco
            val maoY = margem + MAO_Y - sobe
            val camada = Imagem(largura, altura)
            val c = Pincel(camada)
            fun por(peca: Peca, gx: Int, gy: Int, mx: Int, my: Int, girar: Boolean) {
                val s = peca.sprite
                for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
                    val cor = s[sx, sy]
                    if (cor ushr 24 == 0) continue
                    val dx = peca.x + sx - gx
                    val dy = peca.y + sy - gy
                    // Girar 90° no sentido do relógio: a ponta, que estava para cima, aponta para a frente.
                    if (girar) c.ponto(mx - dy, my + dx, cor) else c.ponto(mx + dx, my + dy, cor)
                }
            }
            por(arma.peca, arma.maoX, arma.maoY, maoX, maoY, gira)
            arma.outra?.let { por(it, arma.outraX, arma.outraY, margem + MAO_ESQUERDA_X, margem + MAO_Y, girar = false) }
            contornarColorido(camada)
            p.imagem(camada, 0, 0)
            // A mão fecha em volta do cabo: os pixels da mão voltam por cima da arma.
            fun mao(x: Int, origemX: Int) {
                for (yy in 0..1) for (xx in -1..0) {
                    val cor = corpo[origemX + xx, MAO_Y + yy]
                    if (cor ushr 24 != 0) p.ponto(x + xx, maoY + yy, cor)
                }
            }
            mao(maoX, MAO_DIREITA_X)
            if (arma.outra != null) {
                for (yy in 0..1) for (xx in -1..0) {
                    val cor = corpo[MAO_ESQUERDA_X + 1 + xx, MAO_Y + yy]
                    if (cor ushr 24 != 0) p.ponto(margem + MAO_ESQUERDA_X + 1 + xx, margem + MAO_Y + yy, cor)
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
        return Figura(recorte, margem + d.LARGURA / 2 - x0, margem + d.ALTURA - 1 - y0)
    }
}
