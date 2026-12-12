// Gerado por ferramentas/arte/exportar.py. Não edite à mão: mude o desenho lá e rode o script de novo.

package io.github.filipe00x.rpg.arte

/** Desenhos do herói da arena, dos monstros e dos retratos. */
internal object DesenhosDePersonagens {
    /** O herói na arena, de lado, virado para a direita: lenhador com espada. Já tem contorno. */
    val HEROI_ARENA: Peca by lazy {
        peca(
            2, 0,
            "1A1420 2E1A10 3A2416 3A2A1E 3C2416 54402E 5A3418 5E3A1C 5E3C24 664026 6E3E24 6E7C98 845A38 885224 8A5A16 8E2228 925E36 AE6E44 B07636 B4A486 C43834 C8922A D69A68 DCCDAE E4ECF8 EC6450 EEBE8E F0CC5A F4ECD6 F8F8F8",
            """
            ........0...0...........
            .......060.060..........
            .....006d006d60.........
            ....066dd66did60........
            ...06ddidddiidd60.....0.
            .006ddiidddddddd60...0o0
            0116dddddddddddd60...0ob
            .0016dddddd6dd6dd60.0ob0
            .0166dddd6qmmqm6660.0ob0
            ..006ddd6hmqmmmmm0.0ob0.
            ....06d6hmmm0tm0q0.0ob0.
            ....066ahmmm0m0hq0.0ob0.
            .....06hhhmmmmmmq00ob0..
            ......0ahhhmmmma0.0ob0..
            ....0000fkkkkkp0..0ob0..
            ...0pkffkkkkkkkp00ob0...
            ....0ff9gnssnng9g0ob0...
            .....009gnssnnggg9ob0...
            ......09gnnsnnggellle0..
            ......09gnjnnjgg0hmh0...
            ......04444rl4440mmq0...
            ......03555555530070....
            .....0355500355500l0....
            .....0288800288c000.....
            ....0288880028888c0.....
            .....00000..000000......
            """,
        )
    }

    /** Diabrete, de frente, com contorno: magro, chifres, olhos acesos e asas rasgadas. */
    val DIABRETE: Peca by lazy {
        peca(
            0, 0,
            "0C0206 1A0C22 1E0610 34183E 4A0E1E 6E5A48 7C1E30 B0A07C B4384A E0606A E8DCBC F4ECDC FF5A1E FFF6B0",
            """
            .......0...........0.......
            ......0a0.........0a0......
            ...0..07a0.......0a70..0...
            ..0a0..070.......070..0a0..
            ...070.05a0.....0a50.070...
            ...0740.05700000750.0470...
            ..051540.054898450.045150..
            .0353554004888884004553530.
            .0535354302224222034535350.
            01535352434cd2dc43425353510
            153051532400b0b004235150351
            053503533240444042335305350
            033533533330424033335335330
            030535333888868888333535030
            .0053533446664666443353500.
            .0503530634446444360353050.
            .0501504334662664334051050.
            ..01353603044644030635310..
            ..03350400046464000405330..
            ...00060..0442440..06000...
            .....0420.0640460.0240000..
            ....070700640.066007078890.
            ....07770040...04007774880.
            ...0a0a0a0060.0606a0a6a80..
            ....0.0.0.040.0400464000...
            ..........060.060.000......
            .........0040.0400.........
            ........07777077770........
            ........0a00a0a00a0........
            .........0..0.0..0.........
            """,
        )
    }

    /** Retrato da Deusa, 40×40, com o céu estrelado atrás. */
    val RETRATO_DEUSA: Peca by lazy {
        peca(
            0, 0,
            "0A0E30 0C0E2C 0E3A5A 16205C 1A1C50 1C1232 1E7AAE 2E2C72 34305A 48BEE8 4C3888 625E90 6C7298 6E4A0E 7A4A90 7C7CC4 9C9AC8 A4AECC A86A10 B8861C B8B8E8 C04E62 C8F4FF D49A86 D4D4F0 D8DEF0 E4808C F0B020 F0C434 F2CCB4 F4B0A4 F4ECC0 FFEADC FFEC9C FFF4C0 FFFFFF",
            """
            414141414141414xsj4ss1xsj141414141414141
            1411141ss4111s1xsjjssxxsj4s1141ss4111411
            4141414sss41sssxxsjsjxsjjxss41xss1414141
            14141414xsjj1xsxxsxsxxsjxss4xxss141f1414
            444f44414xsjjxsxxsxsxxsxxsxxxsj144fyf441
            14fzf4141xxsjxxxxxxsjxxxsxxxsjj4141f1414
            444f444444xxsxxxs444444xxxxsjj4444444444
            14441444ssjxbbgooggogbgogb88xxxs14441444
            44444444xxssbbgooogobbgogb8bxsss44444444
            444sssjjjjxgboggoogsjbggbbgbgxxxxxxss444
            447ssssjjjxgooggoogm9bggbbgggxxxxssss474
            44444xxxssggooggoxx96jsgbbgggbsssjj44444
            74747474xxggoxxxxjj62ddssssggbjj74747474
            474747474bgggjjjjwtjdttddddsgb8747474747
            747474747bbggoowwbtttttbnggdgb8474747474
            47474747gbbggoowbtbtttbtbggbbb8b47474z47
            77777777gbbggow5tttttttnn5gbb88b77777777
            474747k7gbbogoww555ttt555ngbg88b47474747
            77777777gbbogowtzritttirzngbg88b77777777
            47774777gbboggwtti5ttt5itnbbg88b47774777
            a777a777gbooggwttttttnnnnnbbgg8ba777a777
            77777777gbooggbttttttnnnn8bbgg8b77777777
            a7a7a7a7gboogsbtutttnnnnu8bsgg8ba7a7a7a7
            77777777gbgoojbgttttnnnnb8bjggbg77777777
            a7a7a7a7gbgoo9bbgttlllngb8b9gbbga7a7a7a7
            7a7a7a7ggggoo2bbgntnqnngb8b2gbbgba7a7a7a
            a7a7a7aggggoogbbgttttnnb88bggbbgb7a7a7a7
            7aka7a7ggggoogbbgttttnnb88bggbbgba7a7y7a
            aaaaaaagggbgggbxxxxxxssss8bgbbbgbaaaaaaa
            aa7aaa7bggbgxxxsssss9jjjjsssbbggba7aaa7a
            aaaaaaabooggss9jjjjj6ddddj9jbbggbaaaaaaa
            aaaaaaa3oogbjj6zzhttjtpchd6dbbgg3aaaaaaa
            eaaae333gogbzzzzzhpt9ppchhhh8bgb333aeaaa
            aa333333v33szzzzzhpp2ppchhhh3j33333300aa
            033333333333szzzzhpppppchhhhj33000000000
            000000333333szzzzhpppppchhhhj000v0000000
            00000v000003szzzzhpppppchhh0j00000000000
            000000000000szzzzhpppppchhh0j00000000000
            0000000000v00szzzppppppphhhj0000000v0000
            000v000000000szzzppppppphhhjv00000000000
            """,
        )
    }
}
