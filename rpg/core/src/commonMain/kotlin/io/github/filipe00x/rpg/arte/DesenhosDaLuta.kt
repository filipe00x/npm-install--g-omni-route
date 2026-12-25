// Gerado por ferramentas/arte/exportar.py. Não edite à mão: mude o desenho lá e rode o script de novo.

package io.github.filipe00x.rpg.arte

/**
 * Uma arma na mão do herói da luta, em pé, com a ponta para cima e sem contorno. ([maoX], [maoY]) é o
 * pixel do cabo que fica na mão. [outra] vai na outra mão: o escudo do martelo e a segunda adaga.
 */
internal class ArmaNaMao(
    val peca: Peca,
    val maoX: Int,
    val maoY: Int,
    val outra: Peca? = null,
    val outraX: Int = 0,
    val outraY: Int = 0,
)

/** Os monstros do Vale do Trigo e as armas na mão do herói, para a luta no terreno. */
internal object DesenhosDaLuta {
    /** O Javali Corrompido, de lado, virado para a esquerda: a crina roxa brilha com a corrupção. Já tem contorno. */
    val JAVALI: Peca by lazy {
        peca(
            0, 0,
            "140C0A 181118 1A141C 1A1420 1C120E 1E1425 1F171E 211529 24182C 24191C 251A20 2B1F22 2C1638 2D1F26 2F2020 322426 352216 38282F 3B2925 3E292C 44374D 47332B 4C2A5E 523420 593772 695675 6D6665 704A2C 7A4C40 90663C B07A6C B49E86 C070F8 D0A090 E8283A EAC2FF F4ECD6 FFE848",
            """
            ...........p..p..p..p.........
            ..........ozkozkozkozk........
            .........iwm8wm8wm8wm8........
            ........7rmcmmcmmcmmcm8.......
            .......7crnttttrr5885c5e....e.
            ......lltngtttrrnnrrrrnna..ena
            ....lltttrtttrtrrntrrrrnnaenrb
            ..qlttttrrnnrrrrnn4wrrnnnnn6b.
            .qAfttyBtrrntrrnngwzrrrnnggg6.
            .1Axutrrrrnn4rnngwnrnrnngg42..
            10Avxuurrnnggnngg4wnwnngggg6..
            jsuAuusrnngggngg4nnnwngg442...
            .duuusnnngggngg4nnngngg4gg6...
            ..hhhd6g42gggngggggg4g44gg6...
            .......629gg6gg666662gg2gg6...
            .........9gg6gg6....9gg6gg6...
            .........9gg6gg6....9gg6gg6...
            .........3333333....3333333...
            ..........33.33......33.33....
            """,
        )
    }

    /** O Corvo Agourento voando, de asas abertas, virado para a direita. Já tem contorno. */
    val CORVO: Peca by lazy {
        peca(
            0, 0,
            "0C0C14 15111B 17121E 1A1522 1A1623 1A1A28 1E1927 211D2D 231E2F 2A2537 2B273C 2C2C42 38354B 433C3F 46466A 483E28 6A6A92 B0A07C E8283A E8DCBC FFE848",
            """
            .a.................
            ae8.............a..
            7be8a.........aae8.
            .6bee8a.....aaeeb6.
            ..6bbee8...aeebb6..
            ...35bbe84aebb53c..
            ....355be5eb553gg9.
            .....355bbb553egikf
            ......25bbbbbeehjf.
            .....105355555b6d..
            ....10202355236....
            .....2.2..3202.....
            ............2......
            """,
        )
    }

    /** O Espantalho Possuído, de frente: chapéu pontudo, saco de estopa com olhos roxos e boca costurada. Já tem contorno. */
    val ESPANTALHO: Peca by lazy {
        peca(
            0, 0,
            "1B141E 1C141C 1C151B 1D1A2A 1E1614 1F1F33 21171E 212032 24140C 271A1C 272A41 283252 291D21 2A1F23 2D211E 322324 322628 382926 3A2A22 3A2B22 3C2416 3C4E78 413427 463C32 483730 563F25 56402E 5C74A0 64502E 664026 6A4C30 6E6043 7A5418 8E2A26 925E36 94704A A83A2C B49E86 B8862C BC9668 C070F8 D8584A DCBC8A DDB244 F0D8FF F6DC7C",
            """
            .............22..........
            ............2440.........
            ...........24i40.........
            ..........24iiq0.........
            .........24iiii40........
            ......2224ixxxxi4022.....
            .....2444iiiiiiii4440....
            ......04444444444440.....
            .......00uDGGGGDu00......
            .......ozDDGGGGDDzg......
            .......ozEIDGGDIEzg......
            .......ozDEDDDDEDzg......
            .......oz8DDDDD8zg.......
            ........18G8G8G81........
            ........huzDzDzud........
            .vps..55ad7BBBBd55...spv.
            vJCHj5bbllllllllbb35pHCJn
            pCHJCbbllrrrrrrlllbbCJHCj
            .jCHCbllrrrAFrrrllbbCHCj.
            ..jmj33bllrrAArrrllb3mj..
            ......5bllrrrrrrllbb3....
            ......5bbllrrrrlllbb3....
            ......5bblllllllllbb3....
            ......sHCwHCwHCwHCwHm....
            .......jCeHjCkyCjHeCj....
            ........j.m9kyfj.m.j.....
            ...........9kyf..........
            ...........9kyf..........
            ...........9kyf..........
            ..........9ktyyf.........
            ...........6cff..........
            """,
        )
    }

    val ESPADA: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "664026 6E7C98 925E36 A6B4CC C08E1C E4ECF8 F0C434",
                """
                .5.
                .53
                .53
                .53
                .53
                .53
                .51
                464
                .0.
                .2.
                .6.
                """,
            ),
            maoX = 1, maoY = 9,
        )
    }

    val LANCA: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "3C2416 664026 6E7C98 925E36 A6B4CC BC844C E4ECF8 E84848",
                """
                .6.
                .6.
                664
                642
                .2.
                .7.
                .5.
                .3.
                .3.
                .3.
                .3.
                .1.
                .3.
                .3.
                .3.
                .0.
                """,
            ),
            maoX = 1, maoY = 12,
        )
    }

    val MACHADO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                1, 0,
                "3C2416 664026 6E7C98 925E36 A6B4CC E4ECF8",
                """
                .24..
                2554.
                15554
                15554
                12554
                1.24.
                3....
                3....
                3....
                1....
                3....
                0....
                """,
            ),
            maoX = 1, maoY = 9,
        )
    }

    val MARTELO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "3C2416 664026 6E7C98 925E36 A6B4CC E4ECF8 F0C434",
                """
                24442
                45554
                45654
                22222
                ..3..
                ..3..
                ..3..
                ..1..
                ..3..
                ..0..
                """,
            ),
            maoX = 2, maoY = 7,
            outra =
                peca(
                    0, 0,
                    "6E7C98 A6B4CC C08E1C E4ECF8 F0C434",
                    """
                    .010.
                    02420
                    14341
                    02420
                    .010.
                    """,
                ),
            outraX = 2, outraY = 2,
        )
    }

    val ARCO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "664026 925E36 BC844C E6DABC",
                """
                21..
                3.1.
                3..1
                3..1
                3..2
                3..0
                3..0
                3..2
                3..1
                3..1
                3.1.
                21..
                """,
            ),
            maoX = 3, maoY = 6,
        )
    }

    val BESTA: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "3C2416 664026 925E36 A6B4CC BC844C E6DABC",
                """
                4.....4
                24...42
                .22122.
                55.3.55
                ...1...
                ...1...
                ...2...
                ...0...
                """,
            ),
            maoX = 3, maoY = 5,
        )
    }

    val ADAGAS: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "3C2416 664026 6E7C98 A6B4CC C08E1C E4ECF8 F0C434",
                """
                .5.
                .53
                .52
                464
                .1.
                .0.
                """,
            ),
            maoX = 1, maoY = 4,
            outra =
                peca(
                    0, 0,
                    "3C2416 664026 6E7C98 A6B4CC C08E1C E4ECF8 F0C434",
                    """
                    .5.
                    35.
                    25.
                    464
                    .1.
                    .0.
                    """,
                ),
            outraX = 1, outraY = 4,
        )
    }

    val CAJADO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "2C64B4 3C2416 58A8F8 664026 925E36 BC844C D4F0FC",
                """
                .6.
                626
                020
                .0.
                .5.
                .4.
                .4.
                .4.
                .4.
                .4.
                .3.
                .4.
                .4.
                .1.
                """,
            ),
            maoX = 1, maoY = 10,
        )
    }

    val CETRO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "664026 8E2228 C08E1C E84848 F0C434",
                """
                4.4.4
                24342
                .212.
                ..4..
                ..2..
                ..4..
                ..0..
                ..2..
                """,
            ),
            maoX = 2, maoY = 6,
        )
    }

    val GRIMORIO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "4C2A5E 74468E A274BE C070F8 C08E1C F4ECD6",
                """
                40004
                01210
                02320
                01310
                01210
                40004
                55555
                """,
            ),
            maoX = 0, maoY = 4,
        )
    }

    val FORCADO: ArmaNaMao by lazy {
        ArmaNaMao(
            peca(
                0, 0,
                "3C2416 664026 6E7C98 925E36 A6B4CC",
                """
                4.4.4
                4.4.4
                24242
                ..3..
                ..3..
                ..3..
                ..3..
                ..3..
                ..3..
                ..1..
                ..3..
                ..3..
                ..0..
                """,
            ),
            maoX = 2, maoY = 9,
        )
    }
}
