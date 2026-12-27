package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Encontros
import io.github.filipe00x.rpg.jogo.Missoes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Os testes de equilíbrio da luta, jogados pelo [Piloto] com os perfis de jogador. */
class BalancoTest {

    @Test
    fun aMesmaSementeDaAMesmaLuta() {
        val missao = Missoes.DO_VALE.first { it.id == "vale.ronda" }
        for (perfil in listOf(PerfilDoPiloto.PERFEITO, PerfilDoPiloto.MEDIO)) {
            val a = lutar(missao.encontro, heroiDePar(missao.nivel, TipoDeArma.ESPADA, LinhaDeArmadura.COURO), perfil, 42)
            val b = lutar(missao.encontro, heroiDePar(missao.nivel, TipoDeArma.ESPADA, LinhaDeArmadura.COURO), perfil, 42)
            assertEquals(a.venceu, b.venceu)
            assertEquals(a.segundos, b.segundos)
            assertEquals(a.dano, b.dano)
            assertEquals(a.esquivas, b.esquivas)
        }
    }

    @Test
    fun osPerfisErramMaisQueOPerfeito() {
        val missao = Missoes.DO_VALE.first { it.id == "vale.ronda" }
        fun golpes(perfil: PerfilDoPiloto) = (1..6).sumOf { s ->
            lutar(missao.encontro, heroiDePar(missao.nivel, TipoDeArma.ESPADA, LinhaDeArmadura.COURO), perfil, s).golpesLevados
        }
        assertTrue(golpes(PerfilDoPiloto.INICIANTE) > golpes(PerfilDoPiloto.PERFEITO), "O iniciante não apanhou mais que o perfeito")
    }

    // ---- As metas do adendo D.1, com poucas lutas (o relatório inteiro é o RelatorioDeDificuldadeTest) -------

    /** Missões do Vale de par, de vários jeitos: javalis, diabretes, a mistura e a ronda. */
    private val dePar = listOf("vale.javalis", "vale.moinho", "vale.lagoa", "vale.diabretes", "vale.memorial", "vale.ronda")
        .map { id -> Missoes.DO_VALE.first { it.id == id } }

    private val classes = listOf(TipoDeArma.ESPADA to LinhaDeArmadura.COURO, TipoDeArma.CAJADO to LinhaDeArmadura.TECIDO)

    private fun jogar(perfil: PerfilDoPiloto): List<ResultadoDaLuta> = dePar.flatMap { m ->
        classes.flatMap { (tipo, linha) -> (1..2).map { s -> lutar(m.encontro, heroiDePar(m.nivel, tipo, linha), perfil, s * 31 + 7) } }
    }

    @Test
    fun oMedioGanhaAsLutasDeParMasPerdeVidaDeVerdade() {
        val lutas = jogar(PerfilDoPiloto.MEDIO)
        val vitorias = lutas.count { it.venceu } * 100 / lutas.size
        val vida = lutas.sumOf { it.dano.toDouble() } / lutas.size
        assertTrue(vitorias >= 80, "o médio ganhou só $vitorias% das lutas de par")
        assertTrue(vida in 30.0..85.0, "o médio perdeu $vida% da vida, em média")
    }

    @Test
    fun quemSoBateSemEsquivarPerdeAsLutasDePar() {
        val lutas = jogar(PerfilDoPiloto.PARADO)
        val vitorias = lutas.count { it.venceu } * 100 / lutas.size
        assertTrue(vitorias <= 35, "quem só bate ganhou $vitorias% das lutas de par: a luta se joga sozinha")
    }

    @Test
    fun oPrologoContinuaGanhavelParaQuemEsquivaMal() {
        val tipos = listOf(TipoDeArma.ESPADA to LinhaDeArmadura.COURO, TipoDeArma.ARCO to LinhaDeArmadura.COURO, TipoDeArma.CAJADO to LinhaDeArmadura.TECIDO)
        for ((encontro, nome) in listOf(Encontros.JAVALI to "o javali", Encontros.ATAQUE to "o ataque à vila")) {
            val lutas = tipos.flatMap { (tipo, linha) ->
                (1..4).map { s -> lutar(encontro, heroiDePar(1, tipo, linha), PerfilDoPiloto.INICIANTE, s * 53 + 3) }
            }
            val vitorias = lutas.count { it.venceu } * 100 / lutas.size
            assertTrue(vitorias >= 50, "o iniciante de nível 1 ganhou só $vitorias% de $nome")
        }
    }
}
