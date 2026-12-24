package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.cos
import kotlin.math.sin

/**
 * O que há dentro dos lugares fechados: estantes, colunas, tronos, altares, mesas, candelabros e grades. As
 * colunas, os tronos e os estandartes vêm nas cores de cada castelo ([Alvenaria]).
 */
object Salas {
    private val MADEIRA = listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3)
    private val OURO = listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3)
    private val FERRO = Obra.cores(0x24242E, 0x44485A, 0x747C90, 0xB4BCCC)

    /** As paletas dos lugares fechados, para [coluna], [trono], [pano] e [arcada]. */
    enum class Cores { VALCOROA, TEMPLO, FERRUGEM, ANAO, ESCARLATE, AFUNDADO, DOURADO, OBSIDIANA, ECLIPSE, GELO, ELFICA, CINZA }

    private fun de(c: Cores): Alvenaria = when (c) {
        Cores.VALCOROA -> Obra.VALCOROA
        Cores.TEMPLO -> Obra.MARMORE
        Cores.FERRUGEM -> Obra.FERRUGEM
        Cores.ANAO -> Obra.ANAO
        Cores.ESCARLATE -> Obra.ESCARLATE
        Cores.AFUNDADO -> Obra.AFUNDADO
        Cores.DOURADO -> Obra.DOURADO
        Cores.OBSIDIANA -> Obra.OBSIDIANA
        Cores.ECLIPSE -> Obra.ECLIPSE
        Cores.GELO -> Obra.GELO
        Cores.ELFICA -> Obra.ELFICA
        Cores.CINZA -> Obra.CINZA
    }

    private val guardados = HashMap<String, Sprite>()

    private fun guardar(chave: String, montar: () -> Sprite): Sprite = guardados.getOrPut(chave, montar)

    /** Uma coluna, 16×44 (1 tile); [quebrada], só o toco dela, 16×24. */
    fun coluna(c: Cores, quebrada: Boolean = false): Sprite = guardar("coluna $c $quebrada") {
        val a = de(c)
        val h = if (quebrada) 26 else 46
        Obra.peca(16, h) { p ->
            val topo = if (quebrada) 6 else 6
            for (x in 3 until 13) {
                val n = (x - 7.5f) / 5f
                val sulco = if (x % 3 == 0) -0.12f else 0f
                val comeco = if (quebrada) topo + ruido(x, 3, 17) % 5 else topo
                for (y in comeco until h - 5) p.ponto(x, y, tomDaRampa(a.pedra, 0.68f - 0.4f * n + sulco, x, y))
            }
            if (!quebrada) {
                p.retangulo(1, 2, 14, 4, a.pedra[3])
                p.linhaH(1, 2, 14, a.pedra.last())
                p.linhaH(2, 6, 12, a.detalhe[1])
                p.linhaH(2, 6, 5, a.detalhe[3])
            }
            p.retangulo(1, h - 6, 14, 4, a.pedra[2])
            p.linhaH(1, h - 6, 14, a.pedra[4])
            p.linhaH(1, h - 3, 14, a.pedra[0])
        }
    }

    /** Uma estante de livros, 32×40 (2×1 tiles); [velha], com vãos vazios e teias. */
    fun estante(velha: Boolean = false, variante: Int = 0): Sprite = guardar("estante $velha $variante") {
        val lombadas = Obra.cores(0x8C2C30, 0x2C5088, 0x3C7048, 0xB48828, 0x6C3C80, 0xB0A890, 0x2C6C74, 0x9C5024)
        Obra.peca(32, 42) { p ->
            p.retangulo(1, 1, 30, 39, MADEIRA[1])
            p.retangulo(1, 1, 30, 3, MADEIRA[3])
            p.linhaV(1, 1, 39, MADEIRA[2])
            p.linhaV(30, 1, 39, MADEIRA[0])
            for ((i, y) in listOf(5, 14, 23, 32).withIndex()) {
                p.retangulo(3, y, 26, 7, Cor.rgb(0x241820))
                var x = 3
                while (x < 28) {
                    val r = ruido(x, i, 40 + variante * 7)
                    val larg = 2 + r % 2
                    val alt = 5 + r / 7 % 3
                    val vazio = velha && r % 5 < 2
                    if (!vazio && x + larg <= 29) {
                        val cor = lombadas[r / 11 % lombadas.size].let { if (velha) Cor.misturar(it, Cor.rgb(0x5C5058), 0.45f) else it }
                        p.retangulo(x, y + 7 - alt, larg, alt, cor)
                        p.linhaV(x, y + 7 - alt, alt, Cor.misturar(cor, Paleta.BRANCO, 0.28f))
                        if (r % 3 == 0) p.linhaH(x, y + 7 - alt + 2, larg, OURO[2])
                    }
                    x += larg
                }
                p.linhaH(2, y + 7, 28, MADEIRA[3])
            }
        }
    }

    /** Um livro enorme aberto num pedestal, 16×26 (1 tile). */
    val ATRIL: Sprite by lazy {
        Obra.peca(16, 28) { p ->
            p.retangulo(6, 12, 4, 13, MADEIRA[1])
            p.linhaV(6, 12, 13, MADEIRA[3])
            p.retangulo(3, 24, 10, 2, MADEIRA[2])
            p.poligono(listOf(1f to 6f, 8f to 9f, 15f to 6f, 15f to 12f, 8f to 15f, 1f to 12f)) { x, _ -> if (x < 8) Cor.rgb(0xF8F0DC) else Cor.rgb(0xDCD0B4) }
            p.linhaV(8, 9, 6, Cor.rgb(0x8C6C48))
            for (y in listOf(8, 10)) {
                p.linhaH(3, y, 4, Cor.rgb(0x8C7C68))
                p.linhaH(10, y, 4, Cor.rgb(0x8C7C68))
            }
        }
    }

    /** Pilhas de livros no chão, 16×16 (1 tile). */
    val LIVROS: Sprite by lazy {
        Obra.peca(16, 18) { p ->
            for ((i, c) in Obra.cores(0x8C2C30, 0x2C5088, 0xB48828, 0x3C7048).withIndex()) {
                val y = 13 - i * 3
                val x = 2 + ruido(i, 2, 5) % 3
                p.retangulo(x, y, 11, 3, c)
                p.linhaH(x, y, 11, Cor.misturar(c, Paleta.BRANCO, 0.35f))
                p.linhaV(x + 10, y, 3, Cor.rgb(0xF0E4C8))
            }
        }
    }

    /** Um trono, 32×52 (2×1 tiles), nas cores do castelo. */
    fun trono(c: Cores): Sprite = guardar("trono $c") {
        val a = de(c)
        Obra.peca(32, 54) { p ->
            // O espaldar, com as pontas.
            p.poligono(listOf(6f to 40f, 5f to 12f, 10f to 6f, 16f to 0f, 22f to 6f, 27f to 12f, 26f to 40f)) { x, y -> tomDaRampa(a.pedra, 0.62f - 0.022f * (x - 8) - if (y % 6 == 0) 0.12f else 0f, x, y) }
            p.poligono(listOf(9f to 38f, 9f to 14f, 16f to 7f, 23f to 14f, 23f to 38f)) { x, y -> tomDaRampa(a.telhado, 0.55f - 0.02f * (x - 12) + if ((x + y) % 5 == 0) 0.12f else 0f, x, y) }
            for (x in listOf(5, 26)) {
                p.linhaV(x, 10, 30, a.detalhe[2])
                p.esfera(x + 0.5f, 9f, 2.4f, 2.4f, a.detalhe)
            }
            p.esfera(16f, 5f, 2.6f, 2.6f, a.detalhe)
            p.ponto(16, 4, a.luz)
            // O assento e os braços.
            p.retangulo(4, 36, 24, 5, a.telhado[2])
            p.linhaH(4, 36, 24, a.telhado[3])
            p.retangulo(3, 41, 26, 8, a.pedra[2])
            p.linhaH(3, 41, 26, a.pedra[4])
            for (x in listOf(1, 26)) {
                p.retangulo(x, 30, 5, 18, a.pedra[2])
                p.linhaV(x, 30, 18, a.pedra[4])
                p.linhaH(x, 30, 5, a.detalhe[2])
            }
            p.retangulo(0, 48, 32, 4, a.pedra[1])
            p.linhaH(0, 48, 32, a.pedra[3])
        }
    }

    /** O altar da Aurora, 48×44 (3×1 tiles): mármore, ouro e as velas acesas. */
    val ALTAR: Sprite by lazy {
        val a = Obra.MARMORE
        Obra.peca(48, 46) { p ->
            // O disco do sol, atrás.
            for (g in 0 until 16) {
                val ang = g * 0.3927f
                p.linha(24, 15, 24 + (cos(ang) * 14f).toInt(), 15 + (sin(ang) * 14f).toInt(), OURO[if (g % 2 == 0) 2 else 1])
            }
            p.circuloCheio(24, 15, 9, OURO[1])
            p.circuloCheio(24, 15, 8, OURO[2])
            p.circuloCheio(22, 13, 4, OURO[3])
            // A mesa.
            Obra.parede(p, 6, 30, 36, 13, a)
            p.retangulo(3, 27, 42, 4, a.pedra[4])
            p.linhaH(3, 30, 42, a.pedra[2])
            p.retangulo(14, 27, 20, 12, Cor.rgb(0xC8403C))
            p.linhaH(14, 38, 20, OURO[2])
            for (x in 14 until 34 step 3) p.ponto(x, 39, OURO[2])
            for (x in listOf(7, 11, 36, 40)) {
                p.retangulo(x, 21, 2, 6, Paleta.BRANCO)
                p.ponto(x, 19, Cor.rgb(0xFFC040))
                p.ponto(x, 20, Cor.rgb(0xFFF4B0))
            }
            p.retangulo(2, 42, 44, 2, a.pedra[3])
        }
    }

    /** Um banco de igreja, 32×18 (2×1 tiles). */
    val BANCO: Sprite by lazy {
        Obra.peca(32, 20) { p ->
            p.retangulo(1, 2, 30, 6, MADEIRA[2])
            p.linhaH(1, 2, 30, MADEIRA[3])
            p.retangulo(1, 9, 30, 4, MADEIRA[3])
            p.retangulo(1, 13, 30, 2, MADEIRA[1])
            for (x in listOf(2, 28)) p.retangulo(x, 13, 2, 5, MADEIRA[0])
            for (x in 6..26 step 5) p.linhaV(x, 3, 5, MADEIRA[1])
        }
    }

    /** Uma mesa comprida, 32×24 (2×1 tiles), com pratos, canecas e um pão. */
    val MESA: Sprite by lazy {
        Obra.peca(32, 26) { p ->
            for (x in listOf(3, 27)) p.retangulo(x, 14, 2, 10, MADEIRA[0])
            p.retangulo(1, 6, 30, 9, MADEIRA[2])
            p.linhaH(1, 6, 30, MADEIRA[3])
            p.linhaH(1, 14, 30, MADEIRA[0])
            for (y in listOf(9, 12)) p.linhaH(2, y, 28, MADEIRA[1])
            for (x in listOf(7, 22)) {
                p.elipseCheia(x, 9, 3, 2, Cor.rgb(0xE8E4DC))
                p.elipseCheia(x, 9, 2, 1, Cor.rgb(0xB8743C))
            }
            p.retangulo(13, 4, 4, 6, MADEIRA[3])
            p.linhaH(13, 4, 4, Paleta.BRANCO)
            p.ponto(17, 6, MADEIRA[1])
        }
    }

    /** Uma lareira de pedra, 48×58 (3×1 tiles): a coifa sobe pela parede, e o fogo vivo do mapa arde na boca dela. */
    val LAREIRA: Sprite by lazy {
        val a = Alvenaria(Obra.cores(0x4A4044, 0x70646A, 0x988C8E, 0xBCB2AE, 0xDCD4CC), Obra.ANAO.telhado, OURO, Obra.ANAO.luz)
        Obra.peca(48, 58) { p ->
            // A coifa, que afina para o alto.
            p.poligono(listOf(12f to 0f, 36f to 0f, 43f to 24f, 5f to 24f)) { x, y -> tomDaRampa(a.pedra, 0.66f - 0.012f * (x - 6) - if (y % 6 == 5 || (x + y / 6 * 5) % 10 == 0) 0.2f else 0f, x, y, pontilhado = false) }
            // As ombreiras e a boca escura.
            Obra.parede(p, 4, 28, 40, 28, a, bloco = 9, fiada = 6)
            for (y in 34 until 56) for (x in 13 until 35) {
                val dx = (x + 0.5f - 24f) / 11f
                val alto = 56 - y
                if (alto <= 15 || dx * dx + ((alto - 15) / 7f) * ((alto - 15) / 7f) <= 1f) p.ponto(x, y, if (alto < 5) Cor.rgb(0x5C2410) else Cor.rgb(0x1E1012))
            }
            // A prateleira de madeira, com uma caneca, um sino e um troféu.
            p.retangulo(1, 24, 46, 5, MADEIRA[2])
            p.linhaH(1, 24, 46, MADEIRA[3])
            p.linhaH(1, 28, 46, MADEIRA[0])
            p.retangulo(7, 19, 4, 5, MADEIRA[3])
            p.linhaH(7, 19, 4, Paleta.BRANCO)
            p.esfera(38f, 21f, 2.4f, 3f, OURO)
            p.ponto(38, 17, OURO[3])
            p.retangulo(22, 18, 5, 2, OURO[2])
            p.linhaV(24, 20, 3, OURO[1])
            p.linhaH(22, 23, 5, OURO[2])
            // A lenha.
            p.linha(16, 54, 31, 51, MADEIRA[1])
            p.linha(16, 51, 31, 54, MADEIRA[2])
            p.linhaH(15, 55, 18, MADEIRA[0])
        }
    }

    /** O balcão da guilda, 48×30 (3×1 tiles): o livro dos contratos, a pena e as canecas. */
    val BALCAO: Sprite by lazy {
        Obra.peca(48, 30) { p ->
            p.retangulo(1, 10, 46, 5, MADEIRA[3])
            p.linhaH(1, 10, 46, Cor.misturar(MADEIRA[3], Paleta.BRANCO, 0.4f))
            p.linhaH(1, 14, 46, MADEIRA[0])
            p.retangulo(2, 15, 44, 13, MADEIRA[1])
            for (x in 2..46 step 11) p.linhaV(x, 15, 13, MADEIRA[2])
            for (x in 5..40 step 11) p.moldura(x, 17, 7, 9, MADEIRA[0])
            // O livro aberto, a pena no tinteiro e duas canecas.
            p.poligono(listOf(6f to 6f, 12f to 8f, 18f to 6f, 18f to 11f, 12f to 13f, 6f to 11f)) { x, _ -> if (x < 12) Cor.rgb(0xF8F0DC) else Cor.rgb(0xDCD0B4) }
            for (y in listOf(8, 10)) {
                p.linhaH(8, y, 3, Cor.rgb(0x8C7C68))
                p.linhaH(14, y, 3, Cor.rgb(0x8C7C68))
            }
            p.retangulo(22, 8, 3, 3, FERRO[0])
            p.linha(23, 8, 27, 1, Paleta.BRANCO)
            for (x in listOf(33, 40)) {
                p.retangulo(x, 5, 4, 6, MADEIRA[2])
                p.linhaH(x, 5, 4, Paleta.BRANCO)
                p.ponto(x + 4, 7, MADEIRA[1])
                p.ponto(x + 4, 8, MADEIRA[1])
            }
        }
    }

    /** Uma mesa redonda com dois bancos, 32×26 (2×1 tiles), e as cartas de um jogo largado no meio. */
    val MESA_REDONDA: Sprite by lazy {
        Obra.peca(32, 26) { p ->
            for (x in listOf(3, 29)) p.elipseCheia(x, 20, 3, 2, MADEIRA[1])
            p.retangulo(14, 14, 4, 9, MADEIRA[0])
            p.elipseCheia(16, 23, 6, 2, MADEIRA[1])
            p.elipseCheia(16, 12, 13, 7, MADEIRA[1])
            p.elipseCheia(16, 10, 13, 7, MADEIRA[2])
            p.elipseCheia(15, 9, 9, 4, MADEIRA[3])
            for ((x, y, c) in listOf(Triple(9, 9, 0xF8F4E8), Triple(13, 11, 0xE8D8D0), Triple(20, 8, 0xF8F4E8))) {
                p.retangulo(x, y, 3, 2, Cor.rgb(c))
                p.ponto(x + 1, y, Cor.rgb(0xC83838))
            }
            p.retangulo(22, 7, 3, 5, MADEIRA[1])
            p.linhaH(22, 7, 3, Paleta.BRANCO)
        }
    }

    /** A cabeça de um javali na parede, 16×22 (1 tile): o primeiro troféu de todo aventureiro. */
    val TROFEU: Sprite by lazy {
        val pelo = Obra.cores(0x2C1C18, 0x4C3228, 0x74503C, 0x9C7458)
        Obra.peca(16, 22, sombra = false) { p ->
            p.elipseCheia(8, 10, 7, 8, MADEIRA[2])
            p.elipseCheia(8, 10, 6, 7, MADEIRA[1])
            p.esfera(8f, 10f, 4.6f, 5f, pelo)
            p.esfera(8f, 13f, 2.6f, 2f, Obra.cores(0x5C3830, 0x8C5C50, 0xB48474))
            p.ponto(7, 13, Paleta.PRETO)
            p.ponto(9, 13, Paleta.PRETO)
            p.ponto(6, 9, Cor.rgb(0xF8D860))
            p.ponto(10, 9, Cor.rgb(0xF8D860))
            for (x in listOf(4, 11)) {
                p.linhaV(x, 12, 3, Paleta.BRANCO)
                p.linhaV(x + if (x == 4) 1 else 0, 4, 3, pelo[2])
            }
        }
    }

    /** Um vitral alto da Aurora, 16×36 (1 tile), para a parede do templo; [variante] troca as cores do vidro. */
    fun vitral(variante: Int = 0): Sprite = guardar("vitral $variante") {
        val vidros = listOf(
            Obra.cores(0xF8C850, 0xE07048, 0x5C8CD8, 0xF0E0A0), Obra.cores(0xF8DC80, 0x8C5CC8, 0xE05878, 0xD0E8F8), Obra.cores(0xF8C850, 0x48A070, 0x5C8CD8, 0xF8F0C0),
        )[variante.mod(3)]
        Obra.peca(16, 36, sombra = false) { p ->
            for (y in 1 until 34) for (x in 2 until 14) {
                val dx = (x + 0.5f - 8f) / 6f
                val alto = 34 - y
                if (alto > 26 && dx * dx + ((alto - 26) / 7f) * ((alto - 26) / 7f) > 1f) continue
                val chumbo = x == 2 || x == 13 || y == 33 || (x - 8) % 4 == 0 && y > 14 || (y - 14) % 6 == 0
                val raio = kotlin.math.atan2((y - 14).toFloat(), x + 0.5f - 8f)
                val vidro = if (y < 14) (if ((x - 8) * (x - 8) + (y - 13) * (y - 13) < 14) vidros[0] else vidros[if (((raio + 6.3f) * 3f).toInt() % 2 == 0) 3 else 1]) else vidros[1 + ruido(x / 4, y / 6, 60 + variante) % 3]
                p.ponto(x, y, if (chumbo) Cor.rgb(0x4A4050) else if (ruido(x, y, 61) % 5 == 0) Cor.misturar(vidro, Paleta.BRANCO, 0.35f) else vidro)
            }
            p.linhaH(1, 34, 14, Obra.MARMORE.pedra[3])
        }
    }

    /** Um candelabro de pé, 16×36 (1 tile), com três velas. */
    val CANDELABRO: Sprite by lazy {
        Obra.peca(16, 38) { p ->
            p.linhaV(7, 10, 25, OURO[2])
            p.linhaV(8, 10, 25, OURO[0])
            p.retangulo(4, 34, 8, 2, OURO[1])
            p.linhaH(2, 11, 12, OURO[2])
            for (x in listOf(2, 7, 12)) {
                p.retangulo(x, 5, 2, 6, Paleta.BRANCO)
                p.ponto(x, 2, Cor.rgb(0xFF9830))
                p.ponto(x, 3, Cor.rgb(0xFFD860))
                p.ponto(x + 1, 3, Cor.rgb(0xFFC040))
                p.ponto(x, 4, Cor.rgb(0xFFF4B0))
            }
        }
    }

    /** Uma grade de ferro, 16×32 (1 tile). */
    val GRADE: Sprite by lazy {
        Obra.peca(16, 34, sombra = false) { p ->
            for (x in listOf(1, 5, 9, 13)) {
                p.retangulo(x, 3, 2, 29, FERRO[1])
                p.linhaV(x, 3, 29, FERRO[3])
                p.ponto(x, 1, FERRO[3])
                p.ponto(x, 2, FERRO[2])
            }
            for (y in listOf(8, 24)) p.linhaH(0, y, 16, FERRO[2])
        }
    }

    /** Um cabide de armas, 32×30 (2×1 tiles). */
    val ARMEIRO: Sprite by lazy {
        Obra.peca(32, 32) { p ->
            for (x in listOf(2, 28)) p.retangulo(x, 6, 2, 24, MADEIRA[1])
            for (y in listOf(10, 24)) {
                p.retangulo(2, y, 28, 2, MADEIRA[2])
                p.linhaH(2, y, 28, MADEIRA[3])
            }
            // Uma espada, um machado, uma lança e um escudo.
            p.linhaV(7, 4, 20, FERRO[3])
            p.linhaV(8, 4, 20, FERRO[1])
            p.linhaH(5, 20, 6, OURO[2])
            p.linhaV(13, 5, 22, MADEIRA[3])
            p.elipseCheia(14, 8, 3, 4, FERRO[2])
            p.linhaV(17, 6, 5, FERRO[3])
            p.linhaV(19, 4, 24, MADEIRA[2])
            p.poligono(listOf(17f to 6f, 19.5f to 0f, 22f to 6f)) { x, _ -> if (x < 20) FERRO[3] else FERRO[1] }
            p.esfera(25f, 17f, 4f, 5f, Obra.cores(0x1C2C58, 0x2C4684, 0x4468B0, 0x74A0DC))
        }
    }

    /** Um arco de passagem entre salas, 48×48 (3 tiles de largura): só enfeite, o vão é livre. */
    fun arcada(c: Cores): Sprite = guardar("arcada $c") {
        val a = de(c)
        Obra.peca(48, 50, sombra = false) { p ->
            Obra.parede(p, 0, 4, 48, 46, a)
            for (y in 14 until 50) for (x in 6 until 42) {
                val dx = x + 0.5f - 24f
                val dy = 50 - y - 20f
                if (50 - y <= 20 || dx * dx / (18f * 18f) + dy * dy / (15f * 15f) <= 1f) p.alvo[x, y] = Cor.TRANSPARENTE
            }
            p.retangulo(0, 2, 48, 3, a.pedra[3])
            p.linhaH(0, 2, 48, a.pedra.last())
            p.linhaH(0, 6, 48, a.detalhe[1])
            p.esfera(24f, 9f, 3f, 3f, a.detalhe)
        }
    }

    /** Um pano de parede comprido, 16×44 (1 tile), nas cores do castelo. */
    fun pano(c: Cores): Sprite = guardar("pano $c") {
        val a = de(c)
        Obra.peca(16, 46, sombra = false) { p ->
            p.linhaH(1, 2, 14, a.detalhe[3])
            Obra.estandarte(p, 3, 4, 10, 34, a.telhado) { q, x, y ->
                q.linha(x, y - 4, x + 3, y, a.detalhe[2])
                q.linha(x + 3, y, x, y + 4, a.detalhe[2])
                q.linha(x, y + 4, x - 3, y, a.detalhe[2])
                q.linha(x - 3, y, x, y - 4, a.detalhe[2])
                q.ponto(x, y, a.luz)
            }
        }
    }

    /** Uma pilha de ossos com um crânio, 16×16 (1 tile). */
    val OSSOS: Sprite by lazy {
        val osso = Obra.cores(0x6C6458, 0xA89C88, 0xDCD4C0, 0xF8F4E8)
        Obra.peca(16, 16) { p ->
            p.linha(2, 13, 9, 10, osso[2])
            p.linha(5, 14, 13, 11, osso[1])
            p.esfera(9f, 7f, 4f, 3.8f, osso)
            p.retangulo(7, 9, 5, 3, osso[2])
            p.retangulo(7, 7, 2, 2, Cor.rgb(0x181018))
            p.retangulo(10, 7, 2, 2, Cor.rgb(0x181018))
            for (x in listOf(8, 10)) p.ponto(x, 11, osso[0])
        }
    }
}
