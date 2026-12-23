package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** O corpo na luta: ninguém sobe em cima do herói, e quem apanha pisca de branco só um instante. */
class CorpoTest {
    /**
     * Em lutas do Vale com o piloto, os monstros ficam fora do corpo do herói (só quem corre ou salta num golpe
     * passa por ele): o herói e o golpe da arma ficam à vista.
     */
    @Test
    fun ninguemSobeEmCimaDoHeroi() {
        var amostras = 0
        var dentro = 0
        for (semente in 1..3) {
            val x = 18f * TILE
            val y = 30f * TILE
            val heroi = heroiDePar(12, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = x, y = y)
            heroi.pocoes = 5
            val monstros = listOf(
                Inimigo(Especie.JAVALI, x + 30f, y - 10f, nivel = 12),
                Inimigo(Especie.ESPANTALHO, x - 30f, y + 12f, nivel = 12),
                Inimigo(Especie.CORVO, x + 10f, y + 30f, nivel = 12),
                Inimigo(Especie.JAVALI, x - 20f, y - 30f, nivel = 12),
            )
            val b = Batalha(ValeDoTrigo.mapa, heroi, monstros, semente = semente, podeFugir = false)
            val piloto = Piloto(perfil = PerfilDoPiloto.MEDIO, semente = semente)
            while (!b.acabou && b.tempo < 15f) {
                b.passo(Batalha.PASSO, piloto.comando(b))
                for (m in b.inimigos) {
                    if (!m.vivo || m.entrando > 0f) continue
                    val e = m.golpe?.execucao
                    if (m.estado == Estado.ATACANDO || (m.estado == Estado.PREPARANDO && e == Execucao.SALTO)) continue
                    val dx = m.x - b.heroi.x
                    val dy = (m.y - b.heroi.y) / b.achatamentoDoCorpo(m, m.y)
                    amostras++
                    if (sqrt(dx * dx + dy * dy) < b.corpo(m) - 1f) dentro++
                }
            }
        }
        assertTrue(amostras > 1000, "poucas amostras: $amostras")
        // Encostado numa árvore ou na borda, um monstro pode ficar um instante mais perto.
        assertTrue(dentro * 100 <= amostras, "$dentro de $amostras amostras com um monstro em cima do herói")
    }

    /**
     * O branco do golpe dura 2 quadros de verdade, mesmo com a parada do golpe ainda correndo (antes, ele
     * esperava a parada e tapava o rastro da arma); depois vem o tranco, para trás.
     */
    @Test
    fun oBrancoDoGolpeEhCurtoEDepoisVemOTranco() {
        val x = 18f * TILE
        val y = 30f * TILE
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 4000, magiaMax = 15, x = x, y = y)
        val javali = Inimigo(Especie.JAVALI, x + 24f, y)
        val b = Batalha(ValeDoTrigo.mapa, heroi, listOf(javali), semente = 1, podeFugir = false)
        b.heroi.faltaAtaque = 99f
        b.passo(Batalha.PASSO)
        b.ferir(javali, 10, critico = false)
        b.congelar(6)
        assertTrue(javali.piscando > 0f && javali.tranco > 0f)
        assertTrue(javali.trancoX > 0.9f, "o tranco vai para longe do herói")
        var quadros = 0
        while (javali.piscando > 0f && quadros < 30) {
            b.passo(1f / 30f)
            quadros++
        }
        assertEquals(2, quadros, "o branco durou $quadros quadros")
        assertTrue(b.congelado > 0f, "a parada ainda corre")
        assertTrue(javali.tranco > 0f, "depois do branco, o tranco")
    }
}
