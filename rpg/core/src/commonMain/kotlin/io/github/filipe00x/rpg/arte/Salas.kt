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
    enum class Cores { TEMPLO, FERRUGEM, ANAO, ESCARLATE, AFUNDADO, DOURADO, OBSIDIANA, ECLIPSE, GELO, ELFICA, CINZA }

    private fun de(c: Cores): Alvenaria = when (c) {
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
