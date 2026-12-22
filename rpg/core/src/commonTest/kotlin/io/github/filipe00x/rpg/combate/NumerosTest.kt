package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Progressao
import io.github.filipe00x.rpg.mundo.Regiao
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
        for (e in Especie.entries) for (g in e.golpes) {
            for (nivel in e.faixa) {
                val eq = atributosDePar(nivel, TipoDeArma.CAJADO, LinhaDeArmadura.TECIDO)
                val vida = Progressao.vidaMaxima(nivel, eq)
                val defesa = minOf(Progressao.defesa(eq, nivel), Progressao.resistencia(eq, nivel))
                val dano = g.dano * g.tiros * NivelDoMonstro.forca(e, nivel) * (1f - defesa)
                assertTrue(dano < vida / 3f, "${g.nome} (${e.nome}) no nível $nivel tira $dano de $vida")
            }
        }
    }

    /**
     * Golpe grande tem marca longa: 15% da vida de referência ou mais, 0,7 s; 25%, 1,2 s; toda marca, 0,5 s,
     * em todas as regiões, no celular e no relógio. Os golpes leves ficam curtos e fracos: a pose é o aviso.
     */
    @Test
    fun golpesGrandesTemMarcasLongas() {
        for (e in Especie.entries) for (g in e.golpes) {
            if (g.leve) {
                assertTrue(g.preparo in 0.35f..0.5f, "${g.nome}: o golpe leve prepara em 0,35 a 0,5 s")
                assertTrue(g.dano <= 6f, "${g.nome}: o golpe leve tira até 6% da vida de referência")
                continue
            }
            if (g.dano <= 0f) continue
            for (r in Regiao.entries.map { Ritmo.da(it) }) for (escala in listOf(1f, LutasDeChefe.AVISO_NO_RELOGIO)) {
                val marca = if (g.execucao == Execucao.TIRO) g.marca(r, escala, GolpeDoMonstro.VOO_MINIMO) else g.preparo(r, escala)
                assertTrue(marca >= 0.5f, "${g.nome}: marca de $marca s")
                if (g.dano >= 15f) assertTrue(marca >= 0.7f, "${g.nome}: ${g.dano}% com marca de $marca s")
                if (g.dano >= 25f) assertTrue(marca >= 1.2f, "${g.nome}: ${g.dano}% com marca de $marca s")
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
