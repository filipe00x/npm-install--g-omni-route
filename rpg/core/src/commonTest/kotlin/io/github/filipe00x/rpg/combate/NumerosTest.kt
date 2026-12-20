package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Progressao
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** As contas da luta, sem lutar: a vida dos papéis, o tamanho dos golpes e o peso de cada monstro. */
class NumerosTest {

    @Test
    fun asMedidasDeParBatemComATabela() {
        assertEquals(8.0f, Paridade.golpe(1), 0.05f)
        assertEquals(10.5f, Paridade.golpe(10), 0.05f)
        assertEquals(13.7f, Paridade.golpe(18), 0.05f)
        assertEquals(100f, Paridade.vidaDeReferencia(1))
        assertEquals(190f, Paridade.vidaDeReferencia(10))
        assertEquals(1.6f, Paridade.danoDoMonstro(6), 0.001f)
        assertEquals(0.4f, Paridade.danoDoMonstro(-9), 0.001f)
        assertEquals(1.36f, Paridade.danoDoHeroi(-6), 0.001f)
        assertEquals(0.64f, Paridade.danoDoHeroi(9), 0.001f)
    }

    @Test
    fun osPapeisMorremNoTempoCerto() {
        val faixas = mapOf(
            Papel.LACAIO to 1.6f..2.4f,
            Papel.COMUM to 6f..8.5f,
            Papel.BRUTO to 11f..15.5f,
            Papel.ELITE to 26f..34f,
            Papel.CHEFE to 85f..105f,
        )
        for (nivel in 1..100) {
            val g = Paridade.golpe(nivel)
            for ((papel, faixa) in faixas) {
                val vida = (papel.vidaEmG * g).roundToInt()
                val segundos = vida / (1f - papel.defesa) / (2f * g)
                assertTrue(segundos in faixa, "$papel no nível $nivel cai em $segundos s")
            }
        }
    }

    @Test
    fun nenhumGolpePassaDeUmTercoDaVidaDoTecido() {
        for (e in Especie.entries) {
            val porcento = Batalha.DANO.getValue(e)
            for (nivel in e.faixa) {
                val eq = atributosDePar(nivel, TipoDeArma.CAJADO, LinhaDeArmadura.TECIDO)
                val vida = Progressao.vidaMaxima(nivel, eq)
                val defesa = minOf(Progressao.defesa(eq, nivel), Progressao.resistencia(eq, nivel))
                val dano = porcento * NivelDoMonstro.forca(e, nivel) * (1f - defesa)
                assertTrue(dano < vida / 3f, "${e.nome} no nível $nivel tira $dano de $vida")
            }
        }
    }

    @Test
    fun osPesosSaoOsDaTabelaEOsChamadosNaoValemNada() {
        val tabela = mapOf(
            Papel.LACAIO to 0.4f, Papel.COMUM to 1.0f, Papel.BRUTO to 1.8f, Papel.ATIRADOR to 0.8f,
            Papel.CONJURADOR to 1.0f, Papel.ELITE to 4.5f, Papel.CHEFE to 15f,
        )
        for (p in Papel.entries) assertEquals(tabela.getValue(p), p.peso, "peso do $p")
        assertEquals(Papel.LACAIO.peso, Inimigo(Especie.CORVO, 0f, 0f).peso)
        assertEquals(0f, Inimigo(Especie.CORVO, 0f, 0f, invocado = true).peso)
    }
}
