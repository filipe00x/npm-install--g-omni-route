package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * O salão da Guilda dos Aventureiros de Valcoroa, 20×16 tiles: a lareira no fundo, o balcão da Raika à direita, as
 * mesas de quem voltou e, na parede, a cabeça do que não voltou.
 */
object GuildaDeValcoroa {
    const val ID = "guilda"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 9 to 13

    /** No tapete, de frente para a lareira, com o balcão à direita. */
    val SALAO = 9 to 9

    private val LUZ_DO_FOGO = Cor.rgb(0xF8A848)
    private val LUZ_DA_VELA = Cor.rgb(0xF8D078)

    val mapa: MapaRegiao by lazy {
        Construtor(20, 16, Bioma.SALAO, fundo = Solo.PAREDE, base = Solo.MADEIRA, semente = 31).run {
            area(Solo.MADEIRA, 2, 5, 16, 9)
            area(Solo.MADEIRA, 8, 14, 4, 2)
            area(Solo.TAPETE, 7, 7, 6, 4)

            // O fundo: a lareira no meio e os troféus nas paredes.
            por(Salas.LAREIRA, 8, 5, w = 4, tipo = TipoDeObjeto.PEDRA)
            varios(Salas.TROFEU, TipoDeObjeto.ENFEITE, 6 to 4, 13 to 4)
            varios(Salas.pano(Salas.Cores.VALCOROA), TipoDeObjeto.ENFEITE, 3 to 4, 16 to 4)
            por(Salas.ARMEIRO, 4, 5, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Salas.estante(), 14, 5, w = 2, tipo = TipoDeObjeto.PEDRA)

            // O balcão da Raika e as mesas.
            por(Salas.BALCAO, 14, 8, w = 3, tipo = TipoDeObjeto.CERCA)
            varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 17 to 6, 17 to 7)
            por(Cidades.CAIXOTE, 17, 12, tipo = TipoDeObjeto.CERCA)
            varios(Salas.MESA_REDONDA, TipoDeObjeto.CERCA, 3 to 8, 14 to 11, w = 2)
            por(Salas.MESA, 3, 12, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Salas.BANCO, 3, 10, w = 2, tipo = TipoDeObjeto.CERCA)

            // A luz: o fogo, as velas das mesas e o dia que entra pela porta.
            lume(8, 5, LUZ_DO_FOGO, raio = 62, dx = 32, dy = 12)
            for ((c, l) in listOf(4 to 8, 15 to 11, 4 to 12, 15 to 8)) lume(c, l, LUZ_DA_VELA, raio = 26, dx = 0, dy = 2)
            por(Construcoes.LUZ_DA_SAIDA, 8, 14, w = 4, h = 2, noChao = true)
            lume(9, 14, Cor.rgb(0xF0E8C0), raio = 34, dx = 16)

            morador(Personagem.RAIKA, 13, 9, raio = 1)

            passagem(
                "saida.guilda", "Porta da Guilda", TipoDePonto.PASSAGEM, 7, 15, 6, 1, 9, 14,
                Triple(EstradaReal.ID, EstradaReal.DA_GUILDA.first, EstradaReal.DA_GUILDA.second),
            )
            zona("Guilda dos Aventureiros", 0, 0, 20, 16)
            lugar(Lugar("Porta da Guilda", "De volta à rua", TipoLugar.SAIDA, 9, 15, resumo = "Para a rua"))

            fechar(ID, "Guilda dos Aventureiros", Regiao.ESTRADA_REAL.faixa, ENTRADA, interior = true, penumbra = 58)
        }
    }
}
