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
    fun aExperienciaFicaMaisDificil() {
        // Do 1 ao 10, mais de 7 mil pontos: o dobro de 50 vezes o que a curva antiga pedia (360).
        assertEquals(7024, (1 until 10).sumOf { Progressao.experienciaPara(it) })
        for (n in 1 until Progressao.NIVEL_MAXIMO) {
            assertTrue(Progressao.experienciaPara(n + 1) > Progressao.experienciaPara(n), "O nível ${n + 1} pede mais que o $n")
        }
        // Uma missão no nível do herói paga mais da metade de um nível; um monstro, uns 3%.
        val n = 5
        val nivel = Progressao.experienciaPara(n)
        assertTrue(Progressao.experienciaDaMissao(n, n) in (nivel / 2)..(nivel * 2 / 3))
        assertTrue(Progressao.experienciaDoMonstro(n, n) in 1..(nivel / 20))
        val principal = Progressao.experienciaDaMissao(n, n, principal = true)
        assertTrue(abs(2 * Progressao.experienciaDaMissao(n, n) - principal) <= 1, "A principal paga o dobro")
    }

    @Test
    fun monstrosFracosDemaisQuaseNaoPagam() {
        assertEquals(1.25f, Progressao.fatorDeNivel(5, 20))
        assertEquals(1.05f, Progressao.fatorDeNivel(5, 6), 0.001f)
        assertEquals(1f, Progressao.fatorDeNivel(5, 5))
        assertEquals(1f, Progressao.fatorDeNivel(7, 5))
        assertEquals(0.75f, Progressao.fatorDeNivel(8, 5))
        assertEquals(0.5f, Progressao.fatorDeNivel(9, 5))
        assertEquals(0.3f, Progressao.fatorDeNivel(10, 5))
        assertEquals(0.1f, Progressao.fatorDeNivel(30, 5))
        assertTrue(Progressao.experienciaDaMissao(10, 2) < Progressao.experienciaDaMissao(2, 2) / 5)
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
