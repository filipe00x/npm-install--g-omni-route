package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import kotlin.math.min
import kotlin.math.sqrt

const val TILE = 16

/** Tipos de chão do mapa. Cada um tem um caractere nos mapas em texto. */
enum class Solo(val simbolo: Char) {
    GRAMA(','),
    FLORES('\''),
    CAMINHO('='),
    TRIGO('w'),
    AGUA('~'),

    /** Terra arada, em sulcos: as hortas e a roça da fazenda. */
    ARADA('a'),

    /** As pedras da praça de Vila Aurora. Para os passos, vale como caminho. */
    CALCADA('#'),

    /** Os campos que queimaram na noite do ataque: carvão, cinza e alguma brasa. */
    QUEIMADO('x'),

    /** O cascalho da pedreira. */
    CASCALHO('r'),

    /** O chão de pedra das cavernas: escuro, com rachaduras e pedrinhas. */
    ROCHA('o'),

    /** A parede dos lugares fechados: rocha maciça ou blocos. Ninguém passa e nenhum tiro atravessa. */
    PAREDE('%'),

    /** Neve no chão, onde o fundo do mapa não é neve: o alto dos Montes de Ferro. */
    NEVE('n'),

    /** Areia: a praia e a beira do oásis. */
    AREIA('s'),

    /** Lama do brejo. */
    LAMA('l'),

    /** Tábuas: o cais, o convés e o chão das casas. */
    MADEIRA('m'),

    /** O piso de pedra lavrada dos castelos, das tumbas e das torres. */
    LADRILHO('t'),

    /** Tapete, com um fio dourado na beirada. */
    TAPETE('p'),

    /** Gelo liso: lagos congelados e o chão das cavernas da Tundra. */
    GELO('i'),

    /** Lava: ninguém atravessa andando, mas os tiros passam por cima. */
    LAVA('!'),

    /** O vazio: ninguém atravessa andando, mas os tiros passam por cima. */
    ABISMO('_'),
    ;

    /** Se o chão segura quem anda, mas deixa os tiros passarem (a lava e o vazio). */
    val seguraPasso: Boolean get() = this == LAVA || this == ABISMO

    companion object {
        fun de(c: Char) = entries.firstOrNull { it.simbolo == c } ?: error("Solo desconhecido: '$c'")
    }
}

/**
 * Chão de um mapa em tiles de 16×16. As texturas são geradas por código, com
 * bordas arredondadas entre os tipos de solo.
 */
class Terreno(
    val colunas: Int,
    val linhas: Int,
    private val solos: Array<Solo>,
    /** O chão de fundo, que aparece nos cantos arredondados: a grama lá fora, a pedra nas cavernas. */
    val base: Solo = Solo.GRAMA,
    /** As cores do lugar. */
    val bioma: Bioma = Bioma.VALE,
) {
    private val grama = bioma.grama
    private val terra = bioma.terra
    private val mato = bioma.mato
    private val agua = bioma.agua
    private val pedra = bioma.pedra

    operator fun get(c: Int, l: Int): Solo =
        solos[l.coerceIn(0, linhas - 1) * colunas + c.coerceIn(0, colunas - 1)]

    /**
     * Grama e flores contam como o mesmo terreno para efeito de bordas; o caminho e a calçada também (a
     * calçada emenda reta no caminho, sem a grama no meio).
     */
    private fun mesmaArea(a: Solo, b: Solo) = a == b || (a.grupo == b.grupo && a.grupo != 0)

    private val Solo.grupo: Int get() = when (this) {
        Solo.GRAMA, Solo.FLORES -> 1
        Solo.CAMINHO, Solo.CALCADA -> 2
        Solo.LADRILHO, Solo.ROCHA -> 3
        else -> 0
    }

    /**
     * Distância (em pixels) do ponto (lx, ly) dentro do tile (c, l) até a borda da
     * área do mesmo solo. Fica negativa nos cantos arredondados, que são de fora.
     */
    private fun distanciaDaBorda(c: Int, l: Int, lx: Int, ly: Int, raio: Float): Float {
        val s = this[c, l]
        fun outro(dc: Int, dl: Int) = !mesmaArea(this[c + dc, l + dl], s)
        val px = lx + 0.5f
        val py = ly + 0.5f
        val n = outro(0, -1)
        val sul = outro(0, 1)
        val o = outro(-1, 0)
        val l2 = outro(1, 0)
        var d = Float.MAX_VALUE
        if (n) d = min(d, py)
        if (sul) d = min(d, TILE - py)
        if (o) d = min(d, px)
        if (l2) d = min(d, TILE - px)

        // Cantos convexos: arredonda com um círculo de raio [raio].
        fun canto(ativo: Boolean, cx: Float, cy: Float) {
            if (!ativo) return
            val ddx = px - cx
            val ddy = py - cy
            val dentroDoQuadrante = (cx < TILE / 2 && px < cx || cx > TILE / 2 && px > cx) &&
                (cy < TILE / 2 && py < cy || cy > TILE / 2 && py > cy)
            if (dentroDoQuadrante) d = min(d, raio - sqrt(ddx * ddx + ddy * ddy))
        }
        canto(n && o, raio, raio)
        canto(n && l2, TILE - raio, raio)
        canto(sul && o, raio, TILE - raio)
        canto(sul && l2, TILE - raio, TILE - raio)

        // Cantos côncavos: o vizinho diagonal é de outro solo.
        fun diagonal(dc: Int, dl: Int, cx: Float, cy: Float) {
            if (!outro(dc, 0) && !outro(0, dl) && outro(dc, dl)) {
                val ddx = px - cx
                val ddy = py - cy
                d = min(d, sqrt(ddx * ddx + ddy * ddy))
            }
        }
        diagonal(-1, -1, 0f, 0f)
        diagonal(1, -1, TILE.toFloat(), 0f)
        diagonal(-1, 1, 0f, TILE.toFloat())
        diagonal(1, 1, TILE.toFloat(), TILE.toFloat())
        return d
    }

    /** Desenha o chão inteiro numa imagem de colunas×16 por linhas×16 pixels. */
    fun desenhar(): Imagem {
        val img = Imagem(colunas * TILE, linhas * TILE)
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                for (ly in 0 until TILE) {
                    for (lx in 0 until TILE) {
                        val x = c * TILE + lx
                        val y = l * TILE + ly
                        img[x, y] = corDoPixel(c, l, lx, ly, x, y)
                    }
                }
            }
        }
        decorar(img)
        return img
    }

    private fun corDoPixel(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        val solo = this[c, l]
        return when (solo) {
            Solo.GRAMA, Solo.FLORES -> relva(x, y)
            Solo.CAMINHO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> terra[1]
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) terra[1] else terra[2]
                    else -> {
                        val r = ruido(x, y, 11) % 100
                        when {
                            r < 4 -> terra[3]
                            r < 6 -> terra[1]
                            else -> terra[2]
                        }
                    }
                }
            }
            Solo.AGUA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> margem()
                    d < 2f -> terra[2]
                    d < 3f -> agua[4]
                    d < 5f -> if (limiarBayer(x, y) < (5f - d) / 2.5f) agua[3] else agua[2]
                    else -> {
                        // Reflexos curtos na horizontal, em posições fixas.
                        val faixa = (y / 3 + ruido(x / 5, y / 3, 7) % 3)
                        val brilho = ruido(x / 4, y, 5) % 23 == 0 && faixa % 2 == 0
                        val fundo = d > 9f && limiarBayer(x, y) < ((d - 9f) / 6f).coerceAtMost(0.5f)
                        when {
                            brilho -> agua[3]
                            fundo -> agua[1]
                            else -> agua[2]
                        }
                    }
                }
            }
            Solo.TRIGO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 2f)
                if (d < 0f) return fundo(c, l, lx, ly, x, y)
                if (d < 1f) return mato[0]
                if (!bioma.espigas) return matoAlto(x, y)
                // Fileiras de espigas: cabeças claras em cima, hastes embaixo.
                val faixa = y / 5
                val desloc = if (faixa % 2 == 0) 0 else 2
                val col = (x + desloc) % 4
                val linha = y % 5
                when {
                    linha <= 1 -> when (col) {
                        1 -> mato[3]
                        0, 2 -> mato[2]
                        else -> mato[1]
                    }
                    col == 1 -> mato[2]
                    col == 3 -> mato[0]
                    else -> mato[1]
                }
            }
            Solo.ARADA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 3f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> margem()
                    else -> {
                        // Sulcos na horizontal: a crista clara em cima, o fundo escuro embaixo e, na
                        // crista, um broto aqui e ali.
                        val sulco = y % 4
                        val broto = sulco == 0 && x % 4 == 1 && ruido(x / 4, y / 4, 13) % 5 == 0
                        when {
                            broto -> grama[3]
                            sulco == 0 -> terra[3]
                            sulco == 1 -> terra[2]
                            sulco == 2 -> if (ruido(x, y, 14) % 7 == 0) terra[2] else terra[1]
                            else -> terra[0]
                        }
                    }
                }
            }
            Solo.CALCADA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 3f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> terra[1]
                    else -> {
                        // Pedras de 5×3 em fileiras desencontradas, com o rejunte escuro, a luz em cima
                        // e, numa pedra ou outra, um tom diferente.
                        val fileira = y / 4
                        val desloc = if (fileira % 2 == 0) 0 else 3
                        val px = (x + desloc) % 6
                        val py = y % 4
                        val tom = ruido((x + desloc) / 6, fileira, 15) % 5
                        when {
                            px == 5 || py == 3 -> bioma.rejunte
                            py == 0 && px < 4 -> if (tom == 0) pedra[2] else pedra[3]
                            tom == 0 -> pedra[1]
                            tom == 1 -> bioma.pedraMorna
                            else -> pedra[2]
                        }
                    }
                }
            }
            Solo.QUEIMADO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    // A grama em volta ficou amarela e seca antes de queimar (na caverna, a pedra escurece).
                    d < 1.5f && base == Solo.ROCHA -> if (limiarBayer(x, y) < 0.5f) bioma.rochaEscura else bioma.carvaoClaro
                    d < 1.5f -> if (limiarBayer(x, y) < 0.5f) mato[0] else grama[1]
                    d < 3f -> if (limiarBayer(x, y) < (3f - d) / 1.5f) terra[0] else bioma.carvao
                    else -> {
                        val r = ruido(x, y, 16) % 100
                        when {
                            r < 4 -> bioma.cinza
                            r < 6 -> terra[1]
                            r < 30 -> bioma.carvaoClaro
                            else -> bioma.carvao
                        }
                    }
                }
            }
            Solo.ROCHA -> if (base == Solo.ROCHA) rocha(c, l, ly, x, y) else lajedo(c, l, lx, ly, x, y)
            Solo.PAREDE -> parede(c, l, lx, ly, x, y)
            Solo.CASCALHO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> margem()
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) terra[1] else bioma.cascalhoEscuro
                    else -> {
                        val r = ruido(x, y, 18) % 100
                        when {
                            r < 5 -> pedra[3]
                            r < 12 -> pedra[0]
                            r < 40 -> bioma.cascalhoEscuro
                            else -> bioma.cascalhoClaro
                        }
                    }
                }
            }
            Solo.NEVE -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> NEVE[0]
                    d < 3f -> if (limiarBayer(x, y) < (3f - d) / 2.5f) NEVE[0] else NEVE[1]
                    else -> neve(x, y, NEVE)
                }
            }
            Solo.AREIA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                val areia = bioma.areia
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> areia[0]
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) areia[0] else areia[1]
                    else -> areia(x, y, areia[1], areia[2], areia[3])
                }
            }
            Solo.LAMA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1.5f -> if (limiarBayer(x, y) < 0.5f) margem() else terra[0]
                    else -> {
                        // Barro molhado: ondas largas e um brilho de poça aqui e ali.
                        val onda = (y + ruido(x / 7, y / 6, 26) % 4) % 6
                        val poca = ruido(x / 6, y / 4, 27) % 9 == 0
                        when {
                            poca && onda == 2 -> agua[3]
                            poca && onda in 1..3 -> agua[1]
                            onda == 0 -> terra[1]
                            ruido(x, y, 28) % 100 < 6 -> terra[2]
                            onda == 1 -> Cor.misturar(terra[0], terra[1], 0.6f)
                            else -> terra[0]
                        }
                    }
                }
            }
            Solo.MADEIRA -> tabuas(c, l, lx, ly, x, y)
            Solo.LADRILHO -> ladrilho(c, l, ly, x, y)
            Solo.TAPETE -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 0f)
                val t = bioma.tapete
                when {
                    d < 1f -> t[0]
                    d < 2f -> t[3]
                    d < 3f -> t[0]
                    else -> {
                        // Losangos pequenos, quase da cor do pano.
                        val a = (x + y) % 8
                        val b = (x - y).mod(8)
                        when {
                            a == 0 && b == 0 -> t[3]
                            a == 0 || b == 0 -> t[2]
                            else -> t[1]
                        }
                    }
                }
            }
            Solo.GELO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1f -> GELO[3]
                    d < 2f -> GELO[2]
                    else -> {
                        // Riscos claros na diagonal e uma trinca escura de vez em quando.
                        val risco = (x + y * 2 + ruido(x / 16, y / 16, 29) % 9) % 23
                        val trinca = ruido(x / 9, y / 9, 30) % 6 == 0 && (x * 2 + y).mod(9) == 0
                        when {
                            trinca -> GELO[0]
                            risco == 0 -> GELO[3]
                            risco == 1 -> GELO[2]
                            limiarBayer(x, y) < 0.18f -> GELO[0]
                            else -> GELO[1]
                        }
                    }
                }
            }
            Solo.LAVA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                val lava = Bioma.TONS_DA_LAVA
                when {
                    d < 0f -> fundo(c, l, lx, ly, x, y)
                    d < 1.5f -> CROSTA
                    d < 3f -> if (limiarBayer(x, y) < 0.5f) lava[0] else lava[1]
                    else -> {
                        // Placas de crosta boiando, com o fogo nas emendas.
                        val a = ruido((x + ruido(y / 3, 0, 31) % 3) / 6, (y + ruido(x / 4, 0, 32) % 3) / 5, 33) % 10
                        val emenda = (x + ruido(y / 3, 0, 31) % 3) % 6 == 0 || (y + ruido(x / 4, 0, 32) % 3) % 5 == 0
                        when {
                            a < 3 && !emenda -> if (ruido(x, y, 34) % 6 == 0) lava[1] else lava[0]
                            emenda && a < 6 -> lava[3]
                            a < 6 -> lava[2]
                            limiarBayer(x, y) < 0.4f -> lava[1]
                            else -> lava[2]
                        }
                    }
                }
            }
            Solo.ABISMO -> abismo(c, l, ly, x, y)
        }
    }

    /** O chão de fundo num pixel: a grama, a areia ou a neve da região, a pedra da caverna, o piso do castelo. */
    private fun fundo(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int = when (base) {
        Solo.ROCHA -> rocha(c, l, ly, x, y)
        Solo.LADRILHO -> ladrilho(c, l, ly, x, y)
        Solo.MADEIRA -> tabuas(c, l, lx, ly, x, y)
        else -> relva(x, y)
    }

    /** A margem entre uma área e o chão de fundo. */
    private fun margem(): Int = when (base) {
        Solo.ROCHA, Solo.LADRILHO -> bioma.rochaEscura
        Solo.MADEIRA -> terra[0]
        else -> grama[0]
    }

    /** O chão aberto da região, sem os enfeites (que vêm depois, em [decorar]). */
    private fun relva(x: Int, y: Int): Int = when (bioma.textura) {
        Textura.GRAMA, Textura.MATA -> grama[2]
        Textura.AREIA -> areia(x, y, grama[1], grama[2], grama[3])
        Textura.NEVE -> neve(x, y, listOf(grama[1], grama[2], grama[3], grama[4]))
        Textura.CINZA -> {
            val r = ruido(x, y, 35) % 100
            val racha = ruido(x / 7, y / 7, 36) % 6 == 0 && (x + y * 2).mod(7) == 0
            when {
                racha -> grama[0]
                r < 5 -> grama[3]
                r < 22 -> grama[1]
                else -> grama[2]
            }
        }
        Textura.NUVEM -> {
            // Rolos de nuvem: arcos largos, claros em cima e azulados embaixo.
            val fileira = y / 9
            val passo = 22
            val cx = ((x + fileira * 11 + ruido(fileira, 0, 37) % 7) % passo) - passo / 2
            val fundoDoArco = cx * cx * 9 / (passo * passo / 4)
            val h = y % 9 - fundoDoArco / 2
            when {
                h == 0 -> grama[4]
                h == 7 || h == 8 -> if (limiarBayer(x, y) < 0.5f) grama[1] else grama[2]
                h > 4 -> grama[2]
                else -> grama[3]
            }
        }
    }

    /** Ondinhas de areia: arcos largos e baixos, com a crista clara e o vão escuro. */
    private fun areia(x: Int, y: Int, escura: Int, media: Int, clara: Int): Int {
        val fase = y + ((ruido(x / 24, y / 24, 38) % 8) + (x % 24).let { if (it < 12) it else 24 - it } / 4)
        val onda = fase.mod(9)
        val forte = ruido(x / 11, fase / 9, 39) % 5
        val r = ruido(x, y, 40) % 100
        return when {
            onda == 0 && forte < 3 -> clara
            onda == 1 && forte < 2 && limiarBayer(x, y) < 0.6f -> escura
            r < 3 -> clara
            r < 5 -> escura
            else -> media
        }
    }

    /** Neve: quase lisa, com sombras compridas e um brilho aqui e ali. [tons]: sombra, meio, claro e brilho. */
    private fun neve(x: Int, y: Int, tons: List<Int>): Int {
        val monte = ruido(x / 13, y / 7, 42) % 9
        val h = (y + ruido(x / 6, 0, 43) % 2) % 7
        val r = ruido(x, y, 44) % 200
        return when {
            r == 0 -> tons[3]
            monte == 0 && h == 5 -> tons[0]
            monte == 0 && h == 4 && limiarBayer(x, y) < 0.5f -> tons[0]
            monte == 1 && h == 1 -> tons[3]
            r < 8 -> tons[1]
            else -> tons[2]
        }
    }

    /** O mato alto das outras regiões: folhas em leque, em moitas desencontradas. */
    private fun matoAlto(x: Int, y: Int): Int {
        val fileira = y / FOLHAS.size
        val desloc = if (fileira % 2 == 0) 0 else 4
        val largura = FOLHAS[0].length
        return when (FOLHAS[y % FOLHAS.size][(x + desloc) % largura]) {
            'a' -> mato[3]
            'b' -> mato[2]
            'c' -> mato[1]
            else -> mato[0]
        }
    }

    /** Um lajedo de pedra a céu aberto: a rocha que aflora no meio da grama. */
    private fun lajedo(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
        return when {
            d < 0f -> fundo(c, l, lx, ly, x, y)
            d < 1f -> bioma.rochaSombra
            d < 2f -> bioma.rochaEscura
            else -> rocha(c, l, ly, x, y)
        }
    }

    /**
     * O chão da caverna: pedra escura com pedrinhas claras e rachaduras curtas. Embaixo de uma parede, a
     * sombra dela cai nos primeiros pixels.
     */
    private fun rocha(c: Int, l: Int, ly: Int, x: Int, y: Int): Int {
        if (l > 0 && this[c, l - 1] == Solo.PAREDE && ly < 3) {
            return if (ly == 0 || limiarBayer(x, y) < 0.5f) bioma.rochaSombra else bioma.rochaEscura
        }
        val r = ruido(x, y, 21) % 100
        val racha = ruido(x / 5, y / 5, 22) % 7 == 0 && (x - y).mod(5) == 0
        return when {
            racha -> bioma.rochaSombra
            r < 3 -> pedra[2]
            r < 10 -> bioma.rochaClara
            r < 16 -> bioma.rochaEscura
            else -> bioma.rochaMeio
        }
    }

    /** O piso lavrado dos castelos: lajes de 16×16 em dois tons, com a quina clara e uma ou outra rachada. */
    private fun ladrilho(c: Int, l: Int, ly: Int, x: Int, y: Int): Int {
        if (l > 0 && this[c, l - 1] == Solo.PAREDE && ly < 4) {
            return if (ly < 2 || limiarBayer(x, y) < 0.5f) bioma.rochaSombra else pedra[0]
        }
        val px = x % 16
        val py = y % 16
        val tile = ruido(x / 16, y / 16, 45) % 12
        val clara = (x / 16 + y / 16) % 2 == 0
        val meio = if (clara) Cor.misturar(pedra[1], pedra[2], 0.42f) else Cor.misturar(pedra[1], pedra[0], 0.12f)
        return when {
            px == 15 || py == 15 -> bioma.rochaSombra
            py == 0 || px == 0 -> if (clara) pedra[2] else pedra[1]
            tile == 0 && (px - py == 3 || (px + py == 17 && px > 9)) -> pedra[0]
            tile == 1 && px + py in 24..26 && px > 9 -> pedra[0]
            ruido(x, y, 46) % 100 < 5 -> pedra[1]
            else -> meio
        }
    }

    /** Tábuas na horizontal, cada uma com um tom, com as emendas e os pregos. Na beira do cais, a viga. */
    private fun tabuas(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        if (base != Solo.MADEIRA) {
            val d = distanciaDaBorda(c, l, lx, ly, raio = 0f)
            if (d < 1f) return Paleta.MADEIRA0
            if (d < 2f) return Paleta.MADEIRA1
        } else if (l > 0 && this[c, l - 1] == Solo.PAREDE && ly < 3) {
            return Paleta.MADEIRA0
        }
        val tabua = y / 5
        val desloc = ruido(tabua, 3, 47) % 32
        val px = (x + desloc) % 32
        val py = y % 5
        val tom = ruido((x + desloc) / 32, tabua, 48) % 4
        val meio = when (tom) {
            0 -> Paleta.MADEIRA2
            1 -> Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.55f)
            2 -> Cor.misturar(Paleta.MADEIRA1, Paleta.MADEIRA2, 0.7f)
            else -> Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.25f)
        }
        return when {
            py == 4 || px == 0 -> Paleta.MADEIRA0
            px == 2 && py == 1 || px == 30 && py == 2 -> Paleta.MADEIRA0
            py == 0 -> Cor.misturar(meio, Paleta.MADEIRA3, 0.55f)
            ruido(x / 6, y, 49) % 7 == 0 -> Cor.misturar(meio, Paleta.MADEIRA1, 0.45f)
            else -> meio
        }
    }

    /** O vazio: na beira de cima, a parede do barranco descendo; embaixo, o fundo do [Bioma.abismo]. */
    private fun abismo(c: Int, l: Int, ly: Int, x: Int, y: Int): Int {
        val tons = bioma.abismo
        val beira = l > 0 && this[c, l - 1] != Solo.ABISMO
        if (beira) {
            val fundo = 10 + ruido(x / 3, l, 50) % 5
            return when {
                ly == 0 -> pedra[2]
                ly < fundo -> if (limiarBayer(x, y) < ly / fundo.toFloat()) tons[2] else pedra[(if (ruido(x / 4, y / 3, 51) % 3 == 0) 0 else 1)]
                else -> tons[2]
            }
        }
        val r = ruido(x, y, 52) % 400
        return when {
            r == 0 -> tons[2]
            ly < 8 && l > 1 && this[c, l - 2] != Solo.ABISMO -> if (limiarBayer(x, y) < ly / 8f) tons[1] else tons[2]
            limiarBayer(x, y) < 0.3f -> tons[0]
            else -> tons[1]
        }
    }

    /**
     * A parede de um lugar fechado. Com chão embaixo, a face dela, vista do sul; sem chão embaixo, o alto da
     * parede, quase preto. A dos castelos tem mais de um tile de altura ([Bioma.alturaDaParede]).
     */
    private fun parede(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        // A quantos tiles está o chão, para baixo (1: logo embaixo).
        var chao = 0
        for (k in 1..bioma.alturaDaParede) {
            if (l + k < linhas && this[c, l + k] != Solo.PAREDE) {
                chao = k
                break
            }
        }
        if (chao == 0) {
            // Rente a um chão de cima, a beira do alto fica mais clara.
            if (l > 0 && this[c, l - 1] != Solo.PAREDE && ly < 2) return bioma.rochaEscura
            return if (ruido(x, y, 23) % 100 < 4) bioma.veioDaParede else bioma.topoDaParede
        }
        return when (bioma.parede) {
            Parede.ROCHA -> when {
                ly == 0 -> bioma.rochaClara
                ly == 1 -> pedra[2]
                ly >= 14 -> bioma.rochaSombra
                ly == 13 -> if (limiarBayer(x, y) < 0.5f) bioma.rochaSombra else bioma.rochaEscura
                else -> {
                    val camada = (y + ruido(x / 5, l, 24) % 3) / 3
                    when {
                        ruido(x, y, 25) % 100 < 5 -> bioma.rochaSombra
                        camada % 3 == 0 -> bioma.rochaMeio
                        camada % 3 == 1 -> bioma.rochaClara
                        else -> bioma.rochaEscura
                    }
                }
            }
            Parede.BLOCOS -> {
                // A altura dentro da face, do alto (0) até o chão.
                val altura = bioma.alturaDaParede * TILE
                val h = altura - chao * TILE + ly
                blocos(x, h, altura)
            }
            Parede.TABUAS -> {
                val altura = bioma.alturaDaParede * TILE
                tabuado(x, y, altura - chao * TILE + ly, altura)
            }
            Parede.ENXAIMEL -> {
                val altura = bioma.alturaDaParede * TILE
                enxaimel(x, altura - chao * TILE + ly, altura)
            }
        }
    }

    /** A face de tábuas em pé: a viga do alto, o rodapé e, nas paredes altas, uma travessa no meio. */
    private fun tabuado(x: Int, y: Int, h: Int, altura: Int): Int {
        val px = x % 6
        val travessa = if (altura > TILE) altura * 11 / 16 else -9
        return when {
            h <= 1 || h == travessa -> Paleta.MADEIRA3
            h == 2 || h >= altura - 2 || h == travessa + 2 -> Paleta.MADEIRA0
            h == travessa + 1 -> Paleta.MADEIRA2
            px == 5 -> Paleta.MADEIRA0
            px == 0 -> Paleta.MADEIRA2
            ruido(x / 6, y / 4, 53) % 5 == 0 -> Paleta.MADEIRA0
            else -> Paleta.MADEIRA1
        }
    }

    /** A face em enxaimel: a viga do alto, os esteios de tile em tile, a travessa no meio e as escoras na diagonal. */
    private fun enxaimel(x: Int, h: Int, altura: Int): Int {
        val px = x % TILE
        val travessa = altura * 15 / 32
        return when {
            h == 0 -> Paleta.MADEIRA3
            h < 4 -> if (h == 3) Paleta.MADEIRA0 else Paleta.MADEIRA2
            h >= altura - 2 -> bioma.rochaSombra
            h >= altura - 5 -> if (h == altura - 5) Paleta.MADEIRA3 else Paleta.MADEIRA1
            px == 0 -> Paleta.MADEIRA3
            px == 1 -> Paleta.MADEIRA2
            px == 2 -> Paleta.MADEIRA0
            h == travessa -> Paleta.MADEIRA3
            h == travessa + 1 -> Paleta.MADEIRA2
            h == travessa + 2 -> Paleta.MADEIRA0
            else -> {
                if (h > travessa) {
                    // As escoras alternam de lado, de um vão para o outro.
                    val k = (h - travessa - 3) * 13 / (altura - travessa - 8).coerceAtLeast(1)
                    val d = (if ((x / TILE) % 2 == 0) px - 3 else TILE - 1 - px) - k
                    if (d == 0) return Paleta.MADEIRA3
                    if (d == 1) return Paleta.MADEIRA1
                    if (d == 2) return Paleta.MADEIRA0
                }
                // O reboco: a sombra da viga em cima, uma mancha ou outra, e o pé mais escuro.
                val reboco = bioma.areia
                when {
                    h < 6 || h == travessa + 3 || px == 3 -> reboco[0]
                    ruido(x / 3, h / 2, 55) % 9 == 0 -> reboco[1]
                    h > altura - 9 && limiarBayer(x, h) < 0.4f -> reboco[1]
                    ruido(x, h, 56) % 100 < 6 -> reboco[3]
                    else -> reboco[2]
                }
            }
        }
    }

    /** A face de blocos: a cornija clara no alto, as fileiras de pedra e o rodapé escuro. */
    private fun blocos(x: Int, h: Int, altura: Int): Int {
        if (h == 0) return pedra[3]
        if (h == 1) return pedra[2]
        if (h == 2 || h == 3) return if (x % 8 < 5) pedra[1] else pedra[0]
        if (h == 4) return bioma.rochaSombra
        if (h >= altura - 3) return if (h == altura - 3) pedra[1] else bioma.rochaSombra
        val fileira = (h - 5) / 6
        val py = (h - 5) % 6
        val desloc = if (fileira % 2 == 0) 0 else 6
        val px = (x + desloc) % 12
        val tom = ruido((x + desloc) / 12, fileira, 54) % 6
        // De cima para baixo, a parede escurece um pouco.
        val escuro = h * 0.35f / altura
        val cor = when {
            py == 5 || px == 11 -> pedra[0]
            py == 0 -> pedra[2]
            px == 0 -> Cor.misturar(pedra[1], pedra[2], 0.5f)
            tom == 0 -> Cor.misturar(pedra[1], pedra[0], 0.5f)
            tom == 1 -> Cor.misturar(pedra[1], pedra[2], 0.3f)
            else -> pedra[1]
        }
        return Cor.misturar(cor, bioma.rochaSombra, escuro)
    }

    /** Os enfeites do chão aberto, em posições fixas: tufos de capim, folhas secas, conchas, gravetos e flores. */
    private fun decorar(img: Imagem) {
        // Nos lugares fechados não há relva para enfeitar.
        val temRelva = solos.any { it == Solo.GRAMA || it == Solo.FLORES }
        if (!temRelva) return
        when (bioma.textura) {
            Textura.GRAMA -> tufos(img, folhas = false)
            Textura.MATA -> tufos(img, folhas = true)
            Textura.AREIA -> salpicar(img) { x, y, r, pintar ->
                when {
                    // Uma pedrinha com sombra, ou um raminho seco.
                    r < 2 -> {
                        pintar(x, y, pedra[2])
                        pintar(x + 1, y, pedra[1])
                        pintar(x, y + 1, grama[0])
                        pintar(x + 1, y + 1, grama[0])
                    }
                    r == 3 -> {
                        pintar(x, y, mato[1])
                        pintar(x - 1, y - 1, mato[1])
                        pintar(x + 1, y - 1, mato[2])
                    }
                }
            }
            Textura.NEVE -> salpicar(img) { x, y, r, pintar ->
                when {
                    r < 2 -> {
                        pintar(x, y, mato[0])
                        pintar(x - 1, y - 1, mato[1])
                        pintar(x + 1, y - 1, mato[1])
                        pintar(x, y + 1, grama[1])
                    }
                    r == 3 -> {
                        pintar(x, y, grama[4])
                        pintar(x, y + 1, grama[1])
                        pintar(x + 1, y + 1, grama[1])
                    }
                }
            }
            Textura.CINZA -> salpicar(img) { x, y, r, pintar ->
                when {
                    r < 2 -> pintar(x, y, Bioma.TONS_DA_LAVA[2])
                    r == 2 -> {
                        pintar(x, y, grama[0])
                        pintar(x + 1, y + 1, grama[0])
                        pintar(x + 2, y + 1, grama[0])
                        pintar(x + 3, y + 2, grama[0])
                    }
                    r == 4 -> {
                        pintar(x, y, grama[4])
                        pintar(x + 1, y, grama[3])
                        pintar(x, y + 1, grama[0])
                    }
                }
            }
            Textura.NUVEM -> Unit
        }
        flores(img)
    }

    private fun ehRelva(x: Int, y: Int): Boolean {
        if (x < 0 || y < 0 || x >= colunas * TILE || y >= linhas * TILE) return false
        val s = this[x / TILE, y / TILE]
        return s == Solo.GRAMA || s == Solo.FLORES
    }

    /** Passa por todos os pixels de relva com um sorteio fixo de 0 a 999 para cada um. */
    private fun salpicar(img: Imagem, enfeite: (x: Int, y: Int, r: Int, pintar: (Int, Int, Int) -> Unit) -> Unit) {
        val pintar = { x: Int, y: Int, cor: Int -> if (ehRelva(x, y)) img[x, y] = cor }
        for (y in 0 until img.altura) for (x in 0 until img.largura) {
            if (ehRelva(x, y)) enfeite(x, y, ruido(x, y, 3) % 1000, pintar)
        }
    }

    /** Tufos de capim sobre a grama; com [folhas], as folhas caídas da mata. */
    private fun tufos(img: Imagem, folhas: Boolean) {
        fun ehGrama(x: Int, y: Int): Boolean = ehRelva(x, y) && img[x, y] == grama[2]
        fun pintar(x: Int, y: Int, cor: Int) {
            if (ehGrama(x, y)) img[x, y] = cor
        }
        for (y in 0 until img.altura) {
            for (x in 0 until img.largura) {
                if (!ehGrama(x, y)) continue
                val r = ruido(x, y, 3) % 1000
                when {
                    // Tufo claro em forma de "v" invertido, com sombra embaixo.
                    r < 9 -> {
                        pintar(x, y, grama[3])
                        pintar(x - 1, y + 1, grama[3])
                        pintar(x + 1, y + 1, grama[3])
                        pintar(x, y + 1, grama[1])
                    }
                    // Tufo escuro em "v".
                    r < 16 -> {
                        pintar(x, y, grama[1])
                        pintar(x + 2, y, grama[1])
                        pintar(x + 1, y + 1, grama[1])
                    }
                    r < 19 -> pintar(x, y, grama[4])
                    folhas && r < 23 -> {
                        val cor = if (r % 2 == 0) bioma.petalas[r % 3] else Cor.misturar(terra[2], grama[2], 0.35f)
                        pintar(x, y, cor)
                        pintar(x + 1, y, Cor.misturar(cor, grama[1], 0.45f))
                    }
                    folhas && r < 40 && ruido(x / 20, y / 14, 55) % 3 == 0 -> pintar(x, y, grama[1])
                }
            }
        }
    }

    /** Flores: algumas por tile, só nos tiles de flores. */
    private fun flores(img: Imagem) {
        val relvaLisa = bioma.textura == Textura.GRAMA || bioma.textura == Textura.MATA
        fun livre(x: Int, y: Int) = ehRelva(x, y) && (!relvaLisa || img[x, y] == grama[2])
        fun pintar(x: Int, y: Int, cor: Int) {
            if (livre(x, y)) img[x, y] = cor
        }
        val petalas = bioma.petalas
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                if (this[c, l] != Solo.FLORES) continue
                for (k in 0 until 4) {
                    val fx = c * TILE + 2 + ruido(c, l, 20 + k) % 12
                    val fy = l * TILE + 2 + ruido(c, l, 40 + k) % 12
                    val petala = petalas[ruido(c, l, 60 + k) % 3]
                    pintar(fx, fy - 1, petala)
                    pintar(fx - 1, fy, petala)
                    pintar(fx + 1, fy, petala)
                    pintar(fx, fy + 1, grama[1])
                    if (livre(fx, fy)) img[fx, fy] = if (petala == petalas[2]) petalas[1] else petalas[2]
                }
            }
        }
    }

    companion object {
        private val NEVE = listOf(Cor.rgb(0xA8BCD8), Cor.rgb(0xCCDCEC), Cor.rgb(0xE8F0F8), Cor.rgb(0xFFFFFF))
        private val GELO = listOf(Cor.rgb(0x6CA8D4), Cor.rgb(0x90C4E4), Cor.rgb(0xB8DEF2), Cor.rgb(0xEAF8FF))
        private val CROSTA = Cor.rgb(0x1C1012)

        /** Uma moita de folhas em leque, de 'a' (a ponta clara) a 'd' (o pé escuro). */
        private val FOLHAS = listOf(
            "ca....ac",
            "cba..abc",
            "dcbaabcd",
            "acdbbdca",
            "bacccccb",
            "dcdccdcd",
        ).map { it.replace('.', 'c') }

        /** O chão de um mapa escrito com os símbolos de [Solo], uma linha de texto por linha de tiles. */
        fun de(mapa: String, base: Solo = Solo.GRAMA, bioma: Bioma = Bioma.VALE): Terreno {
            val linhas = mapa.trimIndent().lines().filter { it.isNotBlank() }
            val colunas = linhas.first().length
            require(linhas.all { it.length == colunas }) { "Todas as linhas do mapa precisam ter $colunas colunas" }
            return Terreno(colunas, linhas.size, Array(colunas * linhas.size) { Solo.de(linhas[it / colunas][it % colunas]) }, base, bioma)
        }
    }
}
