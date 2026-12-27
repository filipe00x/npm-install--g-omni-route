package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Personagem

/** O que alguém usa na cabeça, no tamanho do mapa. O cabelo some acima da linha [escondeCabeloAte]. */
internal enum class Adereco(val escondeCabeloAte: Int = 0) { NADA, COROA, MITRA(7), TIARA, FAIXA, GORRO(6), LENCO(6), PALHA(DesenhosDoMapa.CHAPEU_LAVRADOR_ESCONDE), TURBANTE(6), VEU }

/**
 * O que distingue alguém no mapa, além da roupa e do cabelo: a barba, o que vai na cabeça, o tapa-olho, a careca, os
 * óculos. São os traços do retrato, em meia dúzia de pixels. [tingir] troca as cores da roupa, [pano] é a cor do pano da
 * cabeça, e [pontas], a das pontas do cabelo.
 */
internal class Tracos(
    val barba: Barba = Barba.NENHUMA,
    val adereco: Adereco = Adereco.NADA,
    val tapaOlho: Boolean = false,
    val careca: Boolean = false,
    val oculos: Int? = null,
    val pano: Int = 0xB03028,
    val pontas: Int? = null,
    val tingir: Map<Int, Int> = emptyMap(),
) {
    /** A barba, os óculos e o tapa-olho: por cima da roupa e do rosto, por baixo do cabelo. */
    fun noRosto(p: Pincel) {
        when (barba) {
            Barba.NENHUMA -> null
            Barba.CURTA -> CURTA
            Barba.CHEIA -> CHEIA
            Barba.LONGA -> LONGA
            Barba.BIGODE -> BIGODE
            Barba.CAVANHAQUE -> CAVANHAQUE
        }?.let { p.sprite(it.sprite, it.x, it.y) }
        if (oculos != null) {
            val aro = Cor.rgb(oculos)
            for (x in intArrayOf(6, 11)) {
                p.linhaH(x, 8, 3, aro)
                p.linhaH(x, 11, 3, aro)
                for (y in 9..10) {
                    if (p.ler(x, y).let { Cor.vermelho(it) } > 80) p.ponto(x, y, LENTE)
                    if (p.ler(x + 2, y).let { Cor.vermelho(it) } > 80) p.ponto(x + 2, y, LENTE)
                }
            }
            p.linhaH(9, 9, 2, aro)
        }
    }

    /** O que vai por cima do cabelo. */
    fun naCabeca(p: Pincel, deCostas: Boolean) {
        if (careca) p.sprite(CARECA.sprite, CARECA.x, CARECA.y)
        if (tapaOlho && !deCostas) {
            p.retangulo(11, 9, 3, 2, COURO)
            p.linhaH(12, 8, 3, COURO)
            p.ponto(15, 7, COURO)
            for (k in 0..4) p.ponto(10 - k, 8 - k / 2, COURO)
        }
        val a = when (adereco) {
            Adereco.NADA -> return
            Adereco.COROA -> COROA
            Adereco.MITRA -> MITRA
            Adereco.TIARA -> TIARA
            Adereco.PALHA -> DesenhosDoMapa.CHAPEU_LAVRADOR
            Adereco.VEU -> if (deCostas) VEU_DE_COSTAS else VEU
            Adereco.FAIXA -> FAIXA
            Adereco.GORRO -> GORRO
            Adereco.LENCO -> LENCO
            Adereco.TURBANTE -> TURBANTE
        }
        p.sprite(a.sprite.recolorir(cores()), a.x, a.y)
    }

    /** O pano marcador (três tons) nas cores de [pano]. */
    private fun cores(): Map<Int, Int> {
        val meio = Cor.rgb(pano)
        return mapOf(
            Cor.rgb(PANO[0]) to Cor.misturar(meio, Cor.rgb(0x101020), 0.42f), Cor.rgb(PANO[1]) to meio,
            Cor.rgb(PANO[2]) to Cor.misturar(meio, Cor.rgb(0xFFFFFF), 0.32f),
        )
    }

    companion object {
        /** Os traços de [quem]: os do retrato montado, ou os copiados do retrato desenhado à mão. */
        fun de(quem: Personagem): Tracos? = when (quem) {
            Personagem.VO_UME -> Tracos(oculos = 0xD8A030, tingir = VINHO)
            Personagem.PIARO -> Tracos(Barba.CHEIA, careca = true, tingir = PONCHO)
            Personagem.AKARI -> Tracos(adereco = Adereco.VEU, tingir = LINHO)
            Personagem.BERTA -> Tracos(adereco = Adereco.LENCO, pano = 0xD03434, tingir = AVENTAL)
            Personagem.MOLL -> Tracos(pontas = 0x2C8C80, tingir = PENUMBRA)
            Personagem.LOURENCO -> Tracos(careca = true, oculos = 0x2A2434, tingir = BUREL)
            else -> Semblantes.de(quem)?.let { s ->
                Tracos(
                    s.barba,
                    when (s.naCabeca) {
                        NaCabeca.PALHA -> Adereco.PALHA
                        NaCabeca.COROA -> Adereco.COROA
                        NaCabeca.MITRA -> Adereco.MITRA
                        NaCabeca.TURBANTE -> Adereco.TURBANTE
                        NaCabeca.FAIXA -> Adereco.FAIXA
                        NaCabeca.TIARA -> Adereco.TIARA
                        NaCabeca.GORRO -> Adereco.GORRO
                        // O capuz e o tricórnio são peças de roupa, que o figurino já veste.
                        NaCabeca.NADA, NaCabeca.CAPUZ, NaCabeca.TRICORNE -> Adereco.NADA
                    },
                    s.tapaOlho, pano = s.pano,
                )
            }
        }

        private val COURO = Cor.rgb(0x1C1824)
        private val LENTE = Cor.rgb(0xE8F0F8)

        // ---- As tintas da roupa -------------------------------------------------------------------------------

        /** O hábito branco da Akari, com a faixa dourada, em cima da túnica laranja do monge. */
        private val LINHO = trocas(0xD06A16 to 0xA49CB8, 0xF09A36 to 0xDCD8EA, 0xFFCC6E to 0xFFFFFF, 0x7A5842 to 0xD8A030, 0xC4C8DA to 0xFFE48C)

        /** O burel marrom do frei, com a corda na cintura. */
        private val BUREL = trocas(0xD06A16 to 0x3E2A1A, 0xF09A36 to 0x6A4A32, 0xFFCC6E to 0x8C6848, 0x7A5842 to 0xC8B488, 0xC4C8DA to 0xE8DCB8)

        /** O poncho de estrada do Piaro. */
        private val PONCHO = trocas(
            0x14301E to 0x241810, 0x24502C to 0x44301E, 0x3A7438 to 0x664A30, 0x5C9C4A to 0x8A6846, 0xB05226 to 0x5A4630, 0xD8783A to 0x7C6446, 0x4A1C10 to 0x2C1E14,
        )

        /** O xale vinho da Vó Ume, em cima do vestido azul. */
        private val VINHO = trocas(
            0x6E1A1E to 0x4A1028, 0xD8443A to 0x8C2040, 0xF27A5C to 0xB84060, 0xB4A486 to 0x661832, 0xDCCDAE to 0x842444, 0xF4ECD6 to 0xA03856,
            0x925E36 to 0x1C2A5A, 0xBC844C to 0x3C5CA8, 0x3C2416 to 0x16204A, 0x54402E to 0x1C2A5A, 0x705A44 to 0x2E4C96,
        )

        /** O laranja da Dona Berta. */
        private val AVENTAL = trocas(0x6E1A1E to 0x9C4410, 0xD8443A to 0xE08028, 0xF27A5C to 0xFFB058)

        /** O casaco da Moll: feito para não ser visto. */
        private val PENUMBRA = trocas(0x6E2034 to 0x2C2028, 0x983048 to 0x4A3638, 0xC45064 to 0x6C5248, 0xEEF0FA to 0xA8A0B4, 0xC4C8DA to 0x746C84)

        // ---- As barbas, nas cores do cabelo padrão ------------------------------------------------------------

        private const val PELOS = "2E1A10 5A3418 885224 B07636"

        private val CURTA by lazy {
            peca(
                5, 11, PELOS,
                """
                1........1
                .12....21.
                ..122211..
                """,
            )
        }
        private val CHEIA by lazy {
            peca(
                5, 11, PELOS,
                """
                23.2332.21
                .332..221.
                .23322211.
                ..232211..
                ....11....
                """,
            )
        }
        private val LONGA by lazy {
            peca(
                5, 11, PELOS,
                """
                23.2332.21
                .332..221.
                .23322211.
                .23322211.
                ..232211..
                ...2211...
                ....11....
                """,
            )
        }
        private val BIGODE by lazy {
            peca(
                5, 11, PELOS,
                """
                ..233332..
                .22....11.
                """,
            )
        }
        private val CAVANHAQUE by lazy {
            peca(
                5, 11, PELOS,
                """
                ...2222...
                ..........
                ...1221...
                ....11....
                """,
            )
        }

        /** O alto da cabeça sem cabelo, nas cores da pele padrão: sobra a coroa de cabelo dos lados. */
        private val CARECA by lazy {
            peca(
                5, 2, "6E3E24 AE6E44 D69A68 EEBE8E",
                """
                ...3333...
                ..333333..
                .33333322.
                .33333222.
                .23333222.
                ..222222..
                """,
            )
        }

        // ---- O que vai na cabeça ------------------------------------------------------------------------------

        private val PANO = intArrayOf(0x010203, 0x010204, 0x010205)
        private const val PANOS = "010203 010204 010205"

        private val COROA by lazy {
            peca(
                4, 1, "8C5C18 D8A030 FFE48C C83040",
                """
                .2...22...2.
                .12..21..21.
                .1121331211.
                .0111111110.
                """,
            )
        }
        private val MITRA by lazy {
            peca(
                4, 0, "D8A030 C4C8DC F6F6FC",
                """
                .....22.....
                ....2221....
                ...220011...
                ..22200111..
                ..20000001..
                .2222002111.
                .0000000000.
                """,
            )
        }
        private val TIARA by lazy { peca(5, 6, "D8A030 FFE48C 4888D0", "0011221100") }
        private val VEU by lazy {
            peca(
                3, 2, "9890B0 C8C4DC F8F8FF E8B848",
                """
                ....222221....
                ..2222222211..
                .222222222211.
                .233333333331.
                .22........11.
                .2..........1.
                .2..........1.
                .2..........1.
                .2..........1.
                .2..........1.
                .2..........1.
                .1..........0.
                ..1........0..
                """,
            )
        }
        private val VEU_DE_COSTAS by lazy {
            peca(
                3, 2, "9890B0 C8C4DC F8F8FF E8B848",
                """
                ....222221....
                ..2222222211..
                .222222222211.
                .222212221211.
                .222212221211.
                .222212221211.
                .222212221211.
                .222212221210.
                .222212221210.
                .222112211210.
                .222112211210.
                .211101110100.
                ..3333333333..
                """,
            )
        }
        private val FAIXA by lazy {
            peca(
                4, 5, PANOS,
                """
                12222222221100
                01111111111.10
                .............0
                """,
            )
        }
        private val GORRO by lazy {
            peca(
                3, 1, "$PANOS F0E8DC C8BCA8",
                """
                .....2221.....
                ...22222111...
                ..2222211111..
                .222221111110.
                .333333333333.
                .434343434343.
                """,
            )
        }
        private val LENCO by lazy {
            peca(
                3, 1, "$PANOS FFF0E8",
                """
                .....2211......
                ...22322111....
                ..222222311....
                .22322221111...
                .222222231110..
                .1111111111000.
                .............10
                """,
            )
        }
        private val TURBANTE by lazy {
            peca(
                3, 0, PANOS,
                """
                .....1221.....
                ...22222111...
                ..2222211111..
                .122221111100.
                .211222221110.
                .222111122221.
                ..0111111110..
                """,
            )
        }
    }
}
