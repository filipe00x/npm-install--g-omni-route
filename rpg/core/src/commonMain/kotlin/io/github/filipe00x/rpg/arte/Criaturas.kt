package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * As criaturas que as ults chamam, esculpidas em tamanho grande: guardam só o volume, e cada ult pinta com as suas cinco
 * cores. Todas olham para a direita.
 */
object Criaturas {
    /** A cabeça do dragão, sem a mandíbula. O eixo é a junta da boca. */
    internal val DRAGAO: Molde by lazy {
        Escultor(118, 84).run {
            // A crina de chamas, atrás de tudo.
            massa(Escultor.crina("8,74 14,56 24,42 36,32 48,25", 7, 17f, -13f, 12f), 0.36f, 5f, 0.35f)
            // O pescoço, que se desfaz.
            massa(Contorno("60,38 46,36 32,46 20,62 10,80* 22,74* 26,84* 36,76* 44,84* 50,72 58,62 66,56"), 0.4f, 12f, 0.42f)
            risco("52,44 40,54 32,68", 1.2f)
            risco("58,50 47,60 42,72", 1.2f)
            // Os chifres, curvados para trás.
            haste("58,28 44,16 26,10 6,12", 9f, 0.6f, 0.62f, 0.4f, 0.3f, aneis = 8)
            haste("50,34 38,30 26,30 14,36", 6f, 0.5f, 0.5f, 0.35f, 0.3f, aneis = 6)
            // O crânio, o focinho e o lábio de cima.
            massa(Contorno("50,36 56,27 66,22 73,23 79,29 91,30 101,27 109,30 113,36* 111,43* 104,41 95,43 86,42 76,47 66,52 56,52 50,46"), 0.55f, 10f, 0.45f)
            // A sobrancelha em ponta e a maçã do rosto.
            massa(Contorno("60,27* 72,21 82,28 76,32 66,32"), 0.74f, 4f, 0.35f, 0.26f)
            massa(Contorno("56,42 66,37 75,41 69,49 59,50"), 0.6f, 5f, 0.35f, 0.18f)
            // A escama do nariz.
            massa(Contorno("99,28 105,21* 111,30 106,33"), 0.72f, 3f, 0.3f, 0.2f)
            risco("84,31 92,34 100,33", 1f, -0.18f)
            risco("104,33 108,34", 2f, -0.4f)
            olho("68,32* 74,30 80,33* 74,35")
            dentes("109,41,5,13 101,41,4,8 94,43,4,8 87,43,4,7 80,45,4,6 73,48,3,5")
            molde(62f, 50f)
        }
    }

    /** A mandíbula do dragão, fechada. O eixo é a mesma junta. */
    internal val MANDIBULA: Molde by lazy {
        Escultor(118, 84).run {
            massa(Contorno("56,48* 66,52 78,51 92,49 104,47* 107,52 100,58 84,63 68,63 58,58"), 0.42f, 7f, 0.42f)
            // A língua e os dentes de baixo.
            haste("70,51 84,50 96,48", 4f, 1f, 0.72f, 0.2f, 0.1f)
            dentes("103,48,4,-10 95,50,4,-7 87,51,4,-6 79,52,3,-5")
            haste("86,62 84,70 78,75", 4f, 0.5f, 0.5f)
            haste("74,63 70,71 63,75", 4f, 0.5f, 0.45f)
            risco("66,58 80,58 96,54", 1f)
            molde(62f, 50f)
        }
    }

    /** O javali em disparada: a cabeça baixa, as presas na frente e as cerdas em pé. O eixo é o meio do corpo. */
    internal val JAVALI: Molde by lazy {
        Escultor(116, 78).run {
            massa(Escultor.crina("8,36 22,22 42,13 62,14 78,24", 11, 13f, -9f, 8f), 0.34f, 5f, 0.35f)
            // As patas esticadas.
            haste("26,50 14,60 4,70", 11f, 4f, 0.32f)
            haste("70,54 82,64 96,68", 11f, 4f, 0.34f)
            haste("34,52 26,64 18,75", 12f, 5f, 0.5f)
            haste("62,56 72,68 84,75", 12f, 5f, 0.52f)
            // O corpo e a cabeça.
            massa(Contorno("6,40 16,26 34,18 54,16 72,22 84,34 80,50 64,58 42,58 22,56 10,50"), 0.5f, 17f, 0.45f)
            massa(Contorno("66,28 78,26 90,32 102,42 111,48 112,55* 104,59 92,59 78,56 66,48"), 0.58f, 9f, 0.45f)
            massa(Contorno("70,30* 66,14* 80,24"), 0.62f, 4f, 0.35f)
            risco("30,24 26,36 28,48", 1.4f, -0.14f)
            risco("46,20 42,34 44,50", 1.4f, -0.14f)
            risco("108,49 110,54", 2f, -0.4f)
            risco("94,56 104,55 110,57", 1.2f, -0.3f)
            olho("82,37* 88,36 91,40* 85,41")
            haste("98,56 108,60 116,50", 7f, 0.5f, 0.85f, 0.2f, 0.1f, materia = Materia.DENTE)
            haste("90,56 98,63 106,56", 6f, 0.5f, 0.7f, 0.2f, 0.1f, materia = Materia.DENTE)
            molde(56f, 44f)
        }
    }

    /** O touro da manada, de cabeça baixa. */
    internal val TOURO: Molde by lazy {
        Escultor(112, 80).run {
            haste("20,46 10,58 2,72", 10f, 4f, 0.32f)
            haste("66,54 78,64 92,70", 10f, 4f, 0.34f)
            haste("8,38 2,30 3,20 9,12", 3f, 5f, 0.4f)
            haste("30,50 24,64 14,77", 12f, 5f, 0.5f)
            haste("58,56 66,68 78,77", 12f, 5f, 0.52f)
            massa(Contorno("4,38 12,28 28,24 44,16 60,12 74,18 82,32 78,50 62,58 40,54 20,52 8,48"), 0.5f, 17f, 0.45f)
            massa(Contorno("66,24 80,22 92,30 98,44 100,58 92,66* 82,64 74,54 66,42"), 0.58f, 9f, 0.45f)
            risco("52,16 48,30 52,46", 1.4f, -0.14f)
            risco("34,24 30,36 32,48", 1.4f, -0.14f)
            olho("84,38* 90,37 92,41* 86,42")
            risco("93,58 97,57", 2.4f, -0.45f)
            haste("84,24 98,12 110,20", 9f, 0.6f, 0.85f, 0.2f, 0.12f, materia = Materia.DENTE)
            haste("74,22 82,6 96,2", 7f, 0.6f, 0.7f, 0.2f, 0.12f, materia = Materia.DENTE)
            molde(52f, 42f)
        }
    }

    /** O falcão no mergulho, visto do alto, de asas para trás: serve para qualquer direção. O eixo é o peito. */
    internal val FALCAO: Molde by lazy {
        Escultor(98, 80).run {
            massa(Contorno("34,40* 14,30* 20,37* 2,34* 12,40* 2,46* 20,43* 14,50*"), 0.44f, 5f, 0.35f)
            massa(Contorno("78,34* 66,22 48,8 24,0* 34,9* 14,8* 28,17* 12,19* 30,25* 22,29* 44,33 56,38"), 0.6f, 8f, 0.45f)
            massa(Contorno("78,46* 66,58 48,72 24,80* 34,71* 14,72* 28,63* 12,61* 30,55* 22,51* 44,47 56,42"), 0.46f, 8f, 0.4f)
            for (d in listOf("66,28 50,18 34,10", "62,31 46,23 30,17", "56,34 42,29 32,25", "66,52 50,62 34,70", "62,49 46,57 30,63", "56,46 42,51 32,55")) risco(d, 1.2f, -0.2f)
            massa(Contorno("26,40 40,34 60,32 76,34 82,40 76,46 60,48 40,46"), 0.56f, 8f, 0.45f)
            massa(Contorno("72,34 80,32 88,35 91,40 88,45 80,48 72,46"), 0.66f, 6f, 0.4f)
            massa(Contorno("87,36* 97,40* 87,44*"), 0.85f, 3f, 0.3f, 0.1f, Materia.DENTE)
            olho("82,34* 85,34 87,36* 84,37")
            olho("82,46* 85,46 87,44* 84,43")
            molde(60f, 40f)
        }
    }

    /** A naja de capelo aberto e boca aberta, no bote. O eixo é o pé do pescoço. */
    internal val SERPENTE: Molde by lazy {
        Escultor(96, 92).run {
            // O corpo enrolado subindo.
            haste("10,88 26,80 34,66 34,52 40,38", 15f, 14f, 0.42f, 0.45f, aneis = 11)
            // O capelo.
            massa(Contorno("40,14* 28,20 18,34 18,50 28,62 40,66 50,58 56,44 58,28 52,18"), 0.44f, 12f, 0.42f)
            massa(Contorno("40,22 32,32 31,48 38,58 46,50 49,34"), 0.6f, 6f, 0.3f, 0.16f)
            for (y in 0..3) risco("33,${33 + y * 7} 40,${35 + y * 7} 47,${33 + y * 7}", 1.2f, -0.2f)
            // A cabeça e as duas metades da boca.
            massa(Contorno("40,20 48,12 60,9 74,12 86,18* 84,24* 72,24 62,28 50,32 42,28"), 0.6f, 8f, 0.45f)
            massa(Contorno("46,30* 58,30 68,36 76,46* 68,46 56,42 46,38"), 0.5f, 5f, 0.4f)
            massa(Contorno("56,28* 70,25 66,31 58,31"), 0.2f, 2f, 0f, 0f, Materia.FUNDO)
            haste("66,31 78,32 88,29", 2f, 0.6f, 0.9f, 0f, 0f)
            olho("60,16* 66,14 70,18* 64,19")
            risco("80,17 83,18", 1.6f, -0.4f)
            dentes("80,23,4,12 74,24,3,8 70,41,3,-7")
            molde(34f, 86f)
        }
    }

    /** O corvo, só o corpo; as asas são outra peça, para bater. O eixo é o ombro. */
    internal val CORVO: Molde by lazy {
        Escultor(88, 44).run {
            massa(Contorno("26,24* 4,20* 12,25* 0,28* 12,30* 6,36* 28,32*"), 0.34f, 4f, 0.35f)
            massa(Contorno("20,28 34,18 52,14 64,17 66,26 54,34 36,36 24,34"), 0.46f, 10f, 0.45f)
            massa(Contorno("56,16 64,8 74,8 79,15 74,23 62,25"), 0.52f, 7f, 0.45f)
            massa(Contorno("74,11* 88,18* 74,19*"), 0.8f, 3f, 0.35f, 0.2f, Materia.DENTE)
            massa(Contorno("73,18* 84,21* 72,22*"), 0.4f, 2f, 0.3f, 0.2f, Materia.DENTE)
            olho("65,13* 69,11 71,14* 67,16")
            haste("44,34 48,40 54,42", 3f, 1f, 0.5f)
            haste("38,35 40,41 46,43", 3f, 1f, 0.5f)
            molde(46f, 20f)
        }
    }

    /** Uma asa do corvo, aberta para cima. O eixo é o ombro. */
    internal val ASA_DO_CORVO: Molde by lazy {
        Escultor(70, 62).run {
            massa(Contorno("58,58* 66,44 60,26 44,10 22,2* 28,12* 8,10* 18,20* 2,22* 16,29* 4,36* 20,38* 12,47* 30,46* 28,56* 44,54"), 0.46f, 9f, 0.42f)
            massa(Contorno("58,56* 63,44 57,30 44,18 40,30 46,44"), 0.6f, 6f, 0.35f, 0.18f)
            risco("48,24 34,16 24,10", 1f, -0.2f)
            risco("48,32 32,26 16,22", 1f, -0.2f)
            risco("50,40 34,36 16,34", 1f, -0.2f)
            risco("52,48 38,46 24,44", 1f, -0.2f)
            molde(59f, 54f)
        }
    }

    /** Uma pata de dragão que desce com as garras abertas. O eixo é o pulso. */
    internal val PATA: Molde by lazy {
        Escultor(78, 86).run {
            haste("36,-4 38,14 38,30", 26f, 24f, 0.42f, 0.45f)
            massa(Contorno("22,24 38,18 54,24 60,38 52,50 38,54 24,50 16,38"), 0.52f, 12f, 0.45f)
            for ((i, d) in listOf("22,42 12,54 8,66", "32,48 28,62 26,72", "44,48 48,62 50,72", "54,42 64,54 68,66").withIndex()) haste(d, 13f, 7f, 0.54f + i * 0.02f, 0.42f)
            for (g in listOf("8,62 3,74 6,84", "26,68 23,79 27,86", "50,68 53,79 49,86", "68,62 73,74 70,84")) haste(g, 9f, 0.5f, 0.85f, 0.25f, 0.12f, materia = Materia.DENTE)
            risco("28,30 38,27 48,30", 1.4f)
            risco("26,38 38,35 50,38", 1.4f)
            molde(38f, 34f)
        }
    }

    /** O machado do lenhador, enorme, com a lâmina para a esquerda como as armas do inventário. O eixo é a mão. */
    internal val MACHADO: Molde by lazy {
        Escultor(92, 124).run {
            haste("69,6 68,40 66,80 67,120", 9.5f, 8.5f, 0.34f, 0.34f, 0.2f)
            for (y in listOf(66, 72, 78, 84, 90)) risco("61,$y 73,${y + 3}", 2f, -0.16f)
            haste("72,30 80,27 90,30", 10f, 1f, 0.6f, 0.3f, 0.15f, materia = Materia.DENTE)
            // A lâmina barbada, o fio e o olho por onde o cabo passa.
            massa(Contorno("64,20* 50,20 34,15 20,3* 9,18 5,35 9,54 22,74* 29,60 40,49 64,42*"), 0.44f, 12f, 0.4f, 0.2f, Materia.DENTE)
            massa(Contorno("20,3* 9,18 5,35 9,54 22,74* 19,56 15,37 18,19"), 0.95f, 2f, 0.2f, 0f, Materia.DENTE)
            risco("22,16 19,36 24,60", 1.6f, -0.3f)
            massa(Contorno("60,16* 76,16* 77,46* 59,46*"), 0.5f, 6f, 0.4f, 0.3f)
            risco("60,22 77,22", 1.6f, -0.25f)
            risco("60,40 77,40", 1.6f, -0.25f)
            bola(43f, 31f, 7f, 7f, 0.3f, 0.3f)
            bola(43f, 31f, 4.4f, 4.4f, 0.7f, 0.4f, Materia.VEIO)
            molde(67f, 74f)
        }
    }

    /** A onda que se enrola, de lado, com as garras de espuma na crista. O eixo é o pé da frente dela. */
    internal val ONDA: Molde by lazy {
        Escultor(130, 94).run {
            // As costas, a crista que passa da base e o lado de dentro do tubo.
            massa(Contorno("0,93* 14,82 30,62 42,41 56,23 74,11 94,9 110,16 119,30* 110,27 102,31 94,35 86,42 80,50 74,60 74,72 82,84 98,93*"), 0.46f, 15f, 0.42f)
            massa(Contorno("104,30* 92,30 80,37 71,48 66,62 68,78 78,93* 97,93* 82,84 75,72 75,60 81,50 88,41 96,35"), 0.24f, 6f, 0.2f, 0.12f)
            // A água que sobe pelas costas e dá a volta por dentro.
            for (d in listOf("10,91 26,74 38,54 50,34 66,21 86,15 102,19", "24,92 38,74 48,54 60,38 76,26 96,23", "40,92 50,76 57,58 68,42 84,31 100,28")) risco(d, 1.5f, 0.2f)
            for (d in listOf("17,91 32,74 43,54 55,36 71,23 90,18", "32,92 44,76 53,57 64,40 80,28 98,25", "50,92 57,78 62,62 72,46 86,35")) risco(d, 1.3f, -0.16f)
            for (d in listOf("72,90 69,74 71,60 79,47 92,36", "80,91 73,76 73,63 80,51 90,41")) risco(d, 1.2f, 0.3f)
            // A espuma: a crista, os dedos que se fecham e o pé.
            for (b in listOf("47,31,5,4", "55,22,7,6", "66,13,8,6", "79,8,9,6", "93,7,9,6", "106,12,9,7", "116,22,7,7")) espuma(b)
            for (d in listOf("118,25 125,33 122,43", "111,24 117,35 112,45", "103,25 107,37 101,46", "95,28 97,39 91,47", "87,33 87,43 82,49")) haste(d, 7f, 0.8f, 0.7f, 0.3f, 0.12f, materia = Materia.DENTE)
            for (b in listOf("70,90,8,4", "82,89,9,5", "95,90,10,5", "107,92,7,3", "5,92,7,3")) espuma(b)
            for (b in listOf("124,15,2,2", "115,6,2,2", "101,1,2,1.6", "128,25,1.4,1.4", "60,8,1.6,1.6", "119,90,2,1.6", "127,51,1.4,1.6")) espuma(b)
            molde(92f, 92f)
        }
    }

    /** A mesma onda de frente, para quando ela corre para o alto ou para baixo da tela. O eixo é o meio do pé. */
    internal val ONDA_DE_FRENTE: Molde by lazy {
        Escultor(136, 80).run {
            massa(Contorno("2,79* 6,58 12,40 24,27 36,25 46,29 56,18 68,12 80,18 90,29 100,25 112,27 124,40 130,58 134,79*"), 0.42f, 16f, 0.42f)
            for (d in listOf("18,77 22,56 28,40", "42,78 42,58 46,40", "62,78 60,54 64,30", "76,78 78,54 74,30", "96,78 95,58 91,40", "118,77 114,56 108,40")) risco(d, 1.6f, 0.2f)
            for (d in listOf("30,78 33,56 37,42", "52,78 51,56 55,36", "69,78 69,54 69,34", "86,78 87,58 83,38", "107,78 105,58 100,42")) risco(d, 1.6f, -0.18f)
            for (b in listOf("11,42,7,7", "20,31,8,7", "32,25,9,6", "45,27,8,6", "55,18,9,7", "68,12,10,7", "81,18,9,7", "91,27,8,6", "104,25,9,6", "116,31,8,7", "125,42,7,7")) espuma(b)
            for (d in listOf("16,38 15,48 18,56", "30,30 29,42 32,50", "44,32 45,44 42,51", "58,24 57,37 60,45", "70,18 71,33 68,41", "83,24 83,37 80,45", "96,31 97,43 94,50", "110,31 111,43 108,52", "122,41 122,50 119,57")) haste(d, 6f, 0.8f, 0.7f, 0.3f, 0.12f, materia = Materia.DENTE)
            for (i in 0..11) espuma("${8 + i * 11},77,8,${3 + i % 2}")
            for (b in listOf("22,20,1.6,1.6", "48,13,2,2", "88,10,2,2", "68,2,1.6,1.6", "118,20,1.6,1.6")) espuma(b)
            molde(68f, 78f)
        }
    }

    /** Um floco de espuma: "x,y,raio,altura". */
    private fun Escultor.espuma(d: String) {
        val (x, y, rx, ry) = d.split(',').map { it.toFloat() }
        bola(x, y, rx, ry, 0.62f, 0.42f, Materia.DENTE)
    }

    /** Uma folha de conferência: cada criatura como espírito e como matéria, na cor de um elemento. */
    fun amostra(): List<Pair<String, Sprite>> {
        val fogo = intArrayOf(0x2A0804, 0x7A1A08, 0xD8481A, 0xF8A030, 0xFFEEA8).map { Cor.rgb(it) }.toIntArray()
        val lua = intArrayOf(0x060A18, 0x14285A, 0x2C58A4, 0x8CB8F4, 0xE0F0FF).map { Cor.rgb(it) }.toIntArray()
        val todas = listOf(
            "dragao" to DRAGAO, "mandibula" to MANDIBULA, "javali" to JAVALI, "touro" to TOURO, "falcao" to FALCAO, "serpente" to SERPENTE,
            "corvo" to CORVO, "asa" to ASA_DO_CORVO, "pata" to PATA, "onda" to ONDA, "onda de frente" to ONDA_DE_FRENTE, "machado" to MACHADO,
        )
        return todas.map { (n, m) -> n to m.pintado(fogo, Tinta.ESPIRITO) } + todas.map { (n, m) -> "$n 2" to m.pintado(lua, Tinta.SOLIDO) }
    }
}
