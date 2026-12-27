package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.MarcosDosLagos
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor

/**
 * O Brejo Faminto, por dentro, 40×40 tiles: ilhas de lodo ligadas por tábuas, sobre uma água verde que engole casas. Da
 * boca, no sul, as tábuas sobem até a encruzilhada: a oeste, as casas engolidas; a leste, o varal de potes, em que a
 * Bruxa guarda gente; no norte, o quintal dela, com a cabana de pernas de raiz e o caldeirão.
 */
object BrejoFaminto {
    const val ID = "brejo"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 20 to 35

    /** Onde ele começa a luta com a Bruxa, já no quintal, e o meio dele. */
    val HEROI_NA_ARENA = 20f to 13.5f
    val CENTRO_DA_ARENA = 20f to 10.5f

    private val CALDO = Cor.rgb(0x98E058)
    private val AZUL = Cor.rgb(0x9CCCF0)
    private val LILAS = Cor.rgb(0xB094E0)

    val mapa: MapaRegiao by lazy {
        Construtor(40, 40, Bioma.BREJO, semente = 44).run {
            // ---- A água verde, as ilhas de lodo e as tábuas entre elas.
            mancha(Solo.AGUA, 20f, 20f, 17f, 17f)
            mancha(Solo.GRAMA, 20f, 10f, 12f, 6.4f)
            mancha(Solo.LAMA, 20f, 10.5f, 9f, 4.6f)
            mancha(Solo.LAMA, 20f, 26f, 5f, 3f)
            mancha(Solo.LAMA, 7.5f, 25f, 5.6f, 4.6f)
            mancha(Solo.LAMA, 32.5f, 25f, 5.4f, 4.6f)
            mancha(Solo.GRAMA, 20f, 36f, 6f, 3.4f)
            area(Solo.MADEIRA, 19, 28, 2, 7)
            area(Solo.MADEIRA, 19, 15, 2, 9)
            area(Solo.MADEIRA, 11, 25, 6, 2)
            area(Solo.MADEIRA, 24, 25, 6, 2)
            reservar(18, 14, 4, 25)
            reservar(5, 23, 31, 5)
            reservar(12, 7, 17, 8)

            // ---- O quintal: a cabana, o caldeirão e a prateleira.
            por(MarcosDosLagos.CABANA_DA_BRUXA, 22, 4, w = 6, h = 3, tipo = TipoDeObjeto.CASA)
            por(MarcosDosLagos.CALDEIRAO, 13, 5, w = 4, h = 2, tipo = TipoDeObjeto.PEDRA)
            por(MarcosDosLagos.POTES, 29, 8, w = 2, tipo = TipoDeObjeto.CERCA)
            por(MarcosDosLagos.POTES, 10, 9, w = 2, tipo = TipoDeObjeto.CERCA)
            varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 17 to 8, 25 to 13, 12 to 12, noChao = true)
            fumaca(13, 5, 28, -20)
            fumaca(22, 4, 78, -60)
            lume(13, 5, CALDO, raio = 58, dx = 32, dy = 4)
            lume(24, 5, CALDO, raio = 30, dy = 8)
            // O brilho do caldo no meio do quintal, para se ver com quem se fala.
            lume(20, 9, CALDO, raio = 44, dx = 8, dy = 4)
            for ((c, l) in listOf(29 to 8, 10 to 9)) lume(c, l, AZUL, raio = 26, dx = 16, dy = -4)

            // ---- As casas engolidas.
            varios(MarcosDosLagos.telhadoAfundado(0), TipoDeObjeto.CASA, 3 to 21, w = 3, h = 2)
            varios(MarcosDosLagos.telhadoAfundado(1), TipoDeObjeto.CASA, 7 to 28, w = 3, h = 2)
            por(Cidades.CARROCA_TOMBADA, 8, 22, w = 3, tipo = TipoDeObjeto.PEDRA)
            bau("casas", 3, 26, pc = 4, pl = 26)

            // ---- O varal de potes.
            varios(MarcosDosLagos.POTES, TipoDeObjeto.CERCA, 31 to 22, 34 to 23, 32 to 28, w = 2)
            for ((i, onde) in listOf(30 to 28, 35 to 27, 29 to 23, 36 to 25, 23 to 28, 16 to 24).withIndex()) {
                por(MarcosDosLagos.pote(1 + i % 2), onde.first, onde.second, tipo = TipoDeObjeto.CERCA)
                lume(onde.first, onde.second, if (i % 2 == 0) AZUL else LILAS, raio = 20)
            }
            for ((c, l) in listOf(31 to 22, 34 to 23, 32 to 28)) lume(c, l, LILAS, raio = 30, dx = 16, dy = -4)
            bau("potes", 36, 23, pc = 36, pl = 24)

            // ---- As lanternas das tábuas: potes também.
            for ((i, onde) in listOf(18 to 33, 21 to 30, 18 to 21, 21 to 18, 14 to 24, 26 to 27).withIndex()) {
                por(MarcosDosLagos.pote(1 + i % 2), onde.first, onde.second, tipo = TipoDeObjeto.CERCA)
                lume(onde.first, onde.second, if (i % 2 == 0) AZUL else LILAS, raio = 24)
            }
            varios(
                Construcoes.VITORIA_REGIA, TipoDeObjeto.ENFEITE, 14 to 30, 25 to 31, 12 to 20, 26 to 20, 28 to 17, 14 to 17, 9 to 32, 31 to 32, 24 to 22,
                16 to 20, noChao = true,
            )
            varios(Natureza.TABOA, TipoDeObjeto.ENFEITE, 16 to 29, 24 to 29, 12 to 23, 28 to 23, 13 to 28, 27 to 28, 15 to 16, 25 to 16)

            por(Construcoes.LUZ_DA_SAIDA, 18, 37, w = 4, h = 2, noChao = true)
            lume(19, 37, Cor.rgb(0xC8E8E8), raio = 36, dx = 16)
            passagem(
                "saida.brejo", "Saída do brejo", TipoDePonto.PASSAGEM, 17, 39, 6, 1, 20, 38,
                Triple(LagosDeNevoa.ID, LagosDeNevoa.DO_BREJO.first, LagosDeNevoa.DO_BREJO.second),
            )

            zona("Quintal da Bruxa", 8, 2, 24, 13, niveis = 200..200)
            zona("Casas Engolidas", 1, 19, 13, 13, niveis = 190..199)
            zona("Varal de Potes", 27, 19, 13, 13, niveis = 192..199)
            zona("Trilha de Tábuas", 14, 15, 13, 25)
            lugar(Lugar("Saída do brejo", "De volta aos Lagos", TipoLugar.SAIDA, 20, 39, resumo = "Para os Lagos"))

            // ---- As árvores que seguram a névoa.
            val doBrejo = listOf(Natureza.ARVORE_DO_BREJO, Natureza.ARVORE_MORTA, Natureza.ARVORE_DO_BREJO)
            borda(doBrejo, fundura = 5, rala = 0.02f)
            espalhar(9, doBrejo, TipoDeObjeto.ARVORE, 6, 3, 28, 12, lado = 2, sobre = setOf(Solo.GRAMA))
            espalhar(16, listOf(Natureza.MOITA_DO_BREJO), TipoDeObjeto.ARBUSTO, sobre = setOf(Solo.GRAMA, Solo.LAMA))

            fechar(
                ID, "Brejo Faminto", Regiao.LAGOS_DE_NEVOA.faixa, ENTRADA, interior = true, clima = Clima.NEVOA, penumbra = 104,
                corDaPenumbra = Cor.rgb(0x0A1A12),
            )
        }
    }
}
