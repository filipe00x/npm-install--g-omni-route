package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * O dano que pinga (o fogo, o veneno, o sangramento): não pisca de branco, não treme a tela, não zera o combo e
 * vira um número só, que soma no lugar, em vez de uma fila de "-1 -2 -1".
 */
class DanoQuePingaTest {
    private val x = 18f * TILE
    private val y = 30f * TILE

    /** Uma luta com o herói parado e um boneco longe, quieto. */
    private fun luta(): Pair<Batalha, Inimigo> {
        val heroi = Lutador("Teste", 30, TipoDeArma.ESPADA, vidaMax = 4000, magiaMax = 15, x = x, y = y)
        val boneco = Inimigo(Especie.BONECO, x + 60f, y)
        val b = Batalha(ValeDoTrigo.mapa, heroi, listOf(boneco), semente = 1, podeFugir = false)
        heroi.faltaAtaque = 99f
        return b to boneco
    }

    @Test
    fun oHeroiQueimandoNaoFicaBrancoENemEmpilhaNumeros() {
        val (b, boneco) = luta()
        val h = b.heroi
        // Uma sequência de golpes em curso: o fogo não a zera.
        repeat(12) { h.combo.acertou(0f, it % 3 + 1) }
        h.queimando = 2f
        var numeros = 0
        var tremeu = false
        while (b.tempo < 2f) {
            boneco.recargas.fill(999f)
            b.passo(Batalha.PASSO)
            // Sem a piscada (que pinta o herói de branco no 1º quadro e de vermelho depois).
            assertEquals(0f, h.apanhou, "o fogo fez o herói piscar em ${b.tempo} s")
            numeros = max(numeros, b.efeitos.count { it is Efeito.Numero && it.tipo == TipoDeNumero.FOGO })
            tremeu = tremeu || b.tremor > 0f
        }
        assertTrue(h.vida < h.vidaMax, "o fogo não queimou")
        assertTrue(numeros <= 1, "$numeros números de fogo do herói ao mesmo tempo")
        assertTrue(!tremeu, "o fogo tremeu a tela")
        assertEquals(12, h.combo.golpes, "o fogo zerou a sequência")
        val fogo = b.efeitos.filterIsInstance<Efeito.Numero>().single { it.tipo == TipoDeNumero.FOGO }
        assertEquals("-${h.vidaMax - h.vida}", fogo.texto, "o número soma o fogo todo")
    }

    @Test
    fun oMonstroQueimandoNaoPiscaENemEmpilhaNumeros() {
        val (b, boneco) = luta()
        boneco.queimando = 2f
        var numeros = 0
        while (b.tempo < 2f) {
            boneco.recargas.fill(999f)
            b.passo(Batalha.PASSO)
            assertEquals(0f, boneco.piscando, "o fogo fez o boneco piscar em ${b.tempo} s")
            numeros = max(numeros, b.efeitos.count { it is Efeito.Numero && it.dono === boneco })
        }
        assertTrue(boneco.vida < boneco.vidaMax, "o fogo não queimou")
        assertTrue(numeros <= 1, "$numeros números de fogo do boneco ao mesmo tempo")
    }
}
