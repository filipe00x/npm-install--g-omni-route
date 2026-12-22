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
        // A tabela C.4 do adendo: o golpe G e a vida de referência VR, já ×10, nos níveis de 1 a 1000.
        val tabela = listOf(
            1 to (80 to 1000), 10 to (90 to 1364), 30 to (104 to 1865), 75 to (137 to 2768), 135 to (174 to 3712),
            270 to (243 to 5377), 355 to (294 to 6334), 535 to (386 to 8060), 745 to (553 to 10078), 1000 to (643 to 11860),
        )
        for ((nivel, gv) in tabela) {
            assertEquals(gv.first, Paridade.golpe(nivel).roundToInt(), "G no nível $nivel")
            assertEquals(gv.second, Paridade.vidaDeReferencia(nivel).roundToInt(), "VR no nível $nivel")
        }
        assertEquals(1.6f, Paridade.danoDoMonstro(6f), 0.001f)
        assertEquals(0.4f, Paridade.danoDoMonstro(-9f), 0.001f)
        assertEquals(1.36f, Paridade.danoDoHeroi(-6f), 0.001f)
        assertEquals(0.64f, Paridade.danoDoHeroi(9f), 0.001f)
        // A diferença conta em poder: no nível 30, 5 níveis acima são 1 ponto; 15, 3 pontos.
        assertEquals(1f, Paridade.diferenca(35, 30), 0.1f)
        assertEquals(3f, Paridade.diferenca(45, 30), 0.1f)
        assertEquals(-3f, Paridade.diferenca(30, 45), 0.1f)
    }

    @Test
    fun osNumerosVemComPontoDeMilhar() {
        assertEquals("7", Paridade.milhar(7))
        assertEquals("999", Paridade.milhar(999))
        assertEquals("1.000", Paridade.milhar(1000))
        assertEquals("12.700", Paridade.milhar(12700))
        assertEquals("88.000", Paridade.milhar(88000))
        assertEquals("1.234.567", Paridade.milhar(1234567))
        assertEquals("-1.500", Paridade.milhar(-1500))
    }

    /**
     * O tempo para matar (TTK) do plano 3.6 fica igual nos níveis 30, 355 e 1000, a ±5% da média, e o tempo para
     * morrer (TTD) também: os números crescem, mas a luta dura o mesmo.
     */
    @Test
    fun oTempoParaMatarEParaMorrerEOMesmoEm30_355E1000() {
        val niveis = listOf(30, 355, 1000)
        // TTK: a espada de par, só o golpe automático, contra cada papel do mesmo nível.
        for (papel in Papel.entries) {
            val ttk = niveis.map { n ->
                val h = heroiDePar(n, TipoDeArma.ESPADA, LinhaDeArmadura.COURO)
                val vida = (papel.vidaEmG * Paridade.golpe(n)).roundToInt()
                val porGolpe = h.ataque.dano * h.forca * (1f - papel.defesa)
                vida / porGolpe * h.ataque.cadencia
            }
            for (t in ttk) assertEquals(ttk.average().toFloat(), t, ttk.average().toFloat() * 0.05f, "TTK do $papel: $ttk")
        }
        // TTD: parado, sem esquivar, contra um bando de par que tira 5% da VR por segundo. Ele varia um pouco com o
        // tier (na tabela do plano, o tecido vai de 16 a 20 s), então a conta aceita 6%.
        for (linha in LinhaDeArmadura.entries) {
            val ttd = niveis.map { n ->
                val eq = atributosDePar(n, TipoDeArma.ESPADA, linha)
                val vida = Progressao.vidaMaxima(n, eq)
                val porSegundo = 0.05f * Paridade.vidaDeReferencia(n) * (1f - Progressao.defesa(eq, n))
                vida / porSegundo
            }
            for (t in ttd) assertEquals(ttd.average().toFloat(), t, ttd.average().toFloat() * 0.06f, "TTD de $linha: $ttd")
        }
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
        for (nivel in 1..Progressao.NIVEL_MAXIMO) {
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
