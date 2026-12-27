package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.MarcosDosLagos
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * A casa da Tsumugi, em Brumal, 23×14 tiles: uma sala comprida, com a Tapeçaria das Eras na parede do fundo, um herói e
 * um Rei Demônio de cada vez, até o painel que falta; do lado dele, o tear.
 */
object CasaDaTsumugi {
    const val ID = "tear"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 10 to 11

    /** No tapete, de frente para a tapeçaria. */
    val TAPETE = 10 to 7

    /** A coluna do primeiro painel e a do que falta. */
    const val PRIMEIRO_PAINEL = 2
    const val PAINEL_QUE_FALTA = PRIMEIRO_PAINEL + 14

    private val LUZ_DA_VELA = Cor.rgb(0xF8D078)

    val mapa: MapaRegiao by lazy {
        Construtor(23, 14, Bioma.PALAFITA, fundo = Solo.PAREDE, base = Solo.MADEIRA, semente = 47).run {
            area(Solo.MADEIRA, 2, 4, 19, 8)
            area(Solo.MADEIRA, 9, 12, 4, 2)
            area(Solo.TAPETE, 5, 6, 12, 3)

            // A Tapeçaria das Eras: depois de cada herói, um rei com as mesmas cores.
            for (i in 0 until MarcosDosLagos.PARES) {
                por(MarcosDosLagos.painel(i, rei = false), PRIMEIRO_PAINEL + 2 * i, 3)
                por(MarcosDosLagos.painel(i, rei = true), PRIMEIRO_PAINEL + 2 * i + 1, 3)
            }
            monumento(
                "painel", "O painel que falta", MarcosDosLagos.PAINEL_VAZIO, PAINEL_QUE_FALTA, 3, 1, 1,
                "O último painel está vazio: só um contorno a carvão, do seu tamanho. Um fio vermelho espera, solto.",
                tipo = TipoDeObjeto.ENFEITE,
            )

            // O tear, as cestas de lã, a mesa e os rolos dos painéis mais antigos.
            por(MarcosDosLagos.TEAR, 18, 4, w = 3, h = 2, tipo = TipoDeObjeto.PEDRA)
            varios(MarcosDosLagos.NOVELOS, TipoDeObjeto.CERCA, 20 to 7, 2 to 8, 18 to 10)
            por(Salas.MESA_REDONDA, 3, 10, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Salas.BANCO, 16, 10, w = 2, tipo = TipoDeObjeto.CERCA)
            monumento(
                "rolos", "Baú da família", Construcoes.BAU_ABERTO, 2, 6, 1, 1,
                "Rolos e mais rolos de tapeçaria velha, que já não cabiam na parede. Você para de contar no trigésimo.",
            )
            varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 20 to 11)
            varios(Salas.CANDELABRO, TipoDeObjeto.CERCA, 6 to 9, 15 to 9)

            for ((c, l) in listOf(6 to 9, 15 to 9)) lume(c, l, LUZ_DA_VELA, raio = 40, dy = -12)
            lume(3, 10, LUZ_DA_VELA, raio = 26, dx = 16)
            lume(19, 5, LUZ_DA_VELA, raio = 30, dx = 8)
            por(Construcoes.LUZ_DA_SAIDA, 9, 12, w = 4, h = 2, noChao = true)
            lume(10, 12, Cor.rgb(0xD0E4E8), raio = 34, dx = 16)

            morador(Personagem.TSUMUGI, 17, 7, raio = 1)

            passagem(
                "saida.tear", "Porta da casa", TipoDePonto.PASSAGEM, 8, 13, 6, 1, 10, 12,
                Triple(LagosDeNevoa.ID, LagosDeNevoa.DA_TSUMUGI.first, LagosDeNevoa.DA_TSUMUGI.second),
            )
            zona("Casa da Tsumugi", 0, 0, 23, 14)
            lugar(Lugar("Porta da casa", "De volta a Brumal", TipoLugar.SAIDA, 10, 13, resumo = "Para Brumal"))

            fechar(ID, "Casa da Tsumugi", Regiao.LAGOS_DE_NEVOA.faixa, ENTRADA, interior = true, penumbra = 62)
        }
    }
}
