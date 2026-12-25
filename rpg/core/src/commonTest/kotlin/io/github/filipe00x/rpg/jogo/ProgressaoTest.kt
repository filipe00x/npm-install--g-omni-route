package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.combate.LutasDeChefe
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressaoTest {
    @Test
    fun asRegioesSeEmendamEOTetoSobeAteONivel1000() {
        assertEquals(1, Regiao.entries.first().niveis.first)
        for ((a, b) in Regiao.entries.zipWithNext()) {
            assertEquals(a.teto, b.niveis.first, "${b.nome} começa no teto de ${a.nome}")
            assertEquals(b, a.seguinte)
        }
        val tetos = Progressao.ETAPAS.map { it.teto }
        assertEquals(tetos.sorted(), tetos, "O teto só sobe")
        assertEquals(tetos.size, tetos.toSet().size, "Cada etapa tem um teto diferente")
        // As dez regiões com cidade e, depois delas, as três áreas do fim.
        assertEquals(Regiao.COM_CIDADE.last().teto, Progressao.NIVEIS_DO_ECLIPSE.first)
        assertEquals(Regiao.entries.take(Regiao.COM_CIDADE.size), Regiao.COM_CIDADE)
        assertEquals(Progressao.NIVEIS_DO_ECLIPSE.last, Progressao.NIVEIS_DO_REINO_DOS_MORTOS.first)
        assertEquals(Progressao.NIVEIS_DO_REINO_DOS_MORTOS.last, Progressao.NIVEIS_DO_ALTAR.first)
        assertEquals(Progressao.NIVEL_MAXIMO, Progressao.NIVEIS_DO_ALTAR.last)
        assertEquals(Progressao.ETAPAS.size, Progressao.ETAPAS.map { it.marco }.toSet().size, "Um marco por chefe")
    }

    @Test
    fun oPoderVaiDe1A100() {
        assertEquals(1f, Progressao.poder(1), 0.001f)
        assertEquals(9.65f, Progressao.poder(30), 0.01f)
        assertEquals(50.1f, Progressao.poder(355), 0.05f)
        assertEquals(100f, Progressao.poder(1000), 0.001f)
        for (n in 1 until Progressao.NIVEL_MAXIMO) assertTrue(Progressao.poder(n + 1) > Progressao.poder(n), "nível $n")
    }

    @Test
    fun aExperienciaSegueATabela() {
        // A tabela C.3 do adendo: o que cada nível pede, um monstro de peso 1 e as missões no nível do herói.
        val tabela = listOf(
            listOf(1, 46, 3, 41), listOf(10, 160, 22, 298), listOf(30, 539, 101, 1391), listOf(100, 2429, 620, 8555),
            listOf(355, 12441, 4014, 55389), listOf(635, 26449, 9067, 125130), listOf(999, 47638, 16710, 230591),
        )
        for ((n, e, monstro, missao) in tabela) {
            assertEquals(e, Progressao.experienciaPara(n), "E($n)")
            assertEquals(monstro.toFloat(), Progressao.experienciaDoMonstro(n, n).toFloat(), 1f, "monstro no $n")
            assertEquals(missao.toFloat(), Progressao.experienciaDaMissao(n, n).toFloat(), missao * 0.002f + 1f, "missão no $n")
            val principal = Progressao.experienciaDaMissao(n, n, principal = true)
            assertTrue(abs(2 * Progressao.experienciaDaMissao(n, n) - principal) <= 1, "A principal paga o dobro")
        }
        assertEquals(19396, Progressao.experienciaPara(500))
        for (n in 1 until Progressao.NIVEL_MAXIMO) {
            assertTrue(Progressao.experienciaPara(n + 1) > Progressao.experienciaPara(n), "O nível ${n + 1} pede mais que o $n")
        }
        // Do 1 ao 1000 são 20,7 milhões: cabe num Int.
        val total = (1 until Progressao.NIVEL_MAXIMO).sumOf { Progressao.experienciaPara(it).toLong() }
        assertTrue(total in 20_000_000L..21_000_000L, "total: $total")
        // O prólogo (60, 80 e 110) leva o herói ao nível 5: o 5 pede 242.
        assertEquals(242, (1 until 5).sumOf { Progressao.experienciaPara(it) })
        // Lutas por nível: uma no Vale, menos de meia no fim.
        assertTrue(Progressao.lutasPorNivel(15) in 0.9f..1.4f)
        assertTrue(Progressao.lutasPorNivel(999) in 0.4f..0.45f)
    }

    @Test
    fun monstrosFracosDemaisQuaseNaoPagam() {
        // Contam os pontos de poder: no nível 30, 15 níveis acima são 3 pontos (+15%).
        assertEquals(1.15f, Progressao.fatorDeNivel(30, 45), 0.01f)
        assertEquals(1.25f, Progressao.fatorDeNivel(30, 200))
        assertEquals(1f, Progressao.fatorDeNivel(30, 30))
        // Até 2 pontos abaixo (no 30, uns 8 níveis), o normal; depois 75%, 50%, 30% e 10%.
        assertEquals(1f, Progressao.fatorDeNivel(30, 22))
        assertEquals(0.75f, Progressao.fatorDeNivel(30, 18))
        assertEquals(0.5f, Progressao.fatorDeNivel(30, 16))
        assertEquals(0.3f, Progressao.fatorDeNivel(30, 13))
        assertEquals(0.1f, Progressao.fatorDeNivel(30, 5))
        assertTrue(Progressao.experienciaDaMissao(30, 5) < Progressao.experienciaDaMissao(5, 5) / 5)
        // O ouro segue o poder: a missão do nível 3 paga 30; um comum do 30 deixa 30 moedas.
        assertEquals(30, Progressao.ouroDaMissao(3))
        assertEquals(30, Progressao.ouroDoMonstro(30, 1f))
    }

    @Test
    fun oNivelParaNoTetoAteOChefeDaAreaCair() {
        val p = Partida(Aparencia("Ana"))
        assertEquals(Regiao.VALE_DO_TRIGO.teto, p.teto)
        assertEquals("Vale do Trigo", p.etapa?.nome)

        // Experiência de sobra: o herói sobe até o teto do Vale e a barra para cheia, um ponto antes do fim.
        val niveis = p.ganharExperiencia(2_000_000)
        assertEquals((2..30).toList(), niveis)
        assertEquals(30, p.nivel)
        assertTrue(p.noTeto)
        assertEquals(p.experienciaProxima - 1, p.experiencia)
        assertEquals(emptyList(), p.ganharExperiencia(5_000), "No teto, a experiência não sobe o nível")
        assertEquals(p.experienciaProxima - 1, p.experiencia)

        // O chefe do Vale cai: o teto vai para o do Bosque, e o próximo ponto de experiência já sobe de nível.
        p.marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe
        assertEquals(Regiao.BOSQUE_DOS_SUSSURROS.teto, p.teto)
        assertFalse(p.noTeto)
        assertEquals(listOf(31), p.ganharExperiencia(1))

        // Com todos os chefes, não há mais teto: o herói vai até o nível 1000 e a barra zera.
        p.marcos += Progressao.ETAPAS.map { it.marco }
        assertNull(p.etapa)
        assertEquals(Progressao.NIVEL_MAXIMO, p.teto)
        p.ganharExperiencia(Int.MAX_VALUE / 2)
        assertEquals(Progressao.NIVEL_MAXIMO, p.nivel)
        assertEquals(0, p.experiencia)
        assertFalse(p.noTeto)
    }

    @Test
    fun oTetoSobeNaOrdemDaJornada() {
        val p = Partida(Aparencia("Ana"))
        // Vencer um chefe de uma região mais à frente não pula etapas: o teto é o da primeira que falta.
        p.marcos += Regiao.ESTRADA_REAL.marcoDoChefe
        assertEquals(Regiao.VALE_DO_TRIGO.teto, p.teto)
        p.marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe
        assertEquals(Regiao.BOSQUE_DOS_SUSSURROS.teto, p.teto)
        p.marcos += Regiao.BOSQUE_DOS_SUSSURROS.marcoDoChefe
        assertEquals(Regiao.LAGOS_DE_NEVOA.teto, p.teto)
    }

    @Test
    fun asLutasFicamNasFaixasDasEtapas() {
        // Os castelos ficam dentro da faixa de alguma região; o Diabolus, no Castelo do Eclipse.
        val faixas = Regiao.COM_CIDADE.map { it.niveis } + listOf(Progressao.NIVEIS_DO_ECLIPSE)
        for (l in LutasDeChefe.todas) {
            assertTrue(faixas.any { l.nivel in it }, "${l.chefe.nome}: nível ${l.nivel} fora das faixas")
        }
        // As missões do Vale ficam entre o começo e o teto do Vale.
        for (m in Missoes.DO_VALE) assertTrue(m.nivel in Regiao.VALE_DO_TRIGO.niveis, m.nome)
    }
}
