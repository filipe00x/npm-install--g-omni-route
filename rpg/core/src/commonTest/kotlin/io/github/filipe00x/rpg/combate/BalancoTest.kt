package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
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
}
