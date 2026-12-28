package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.itens.Efeitos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HabilidadesTest {
    @Test
    fun cadaClasseTem3SimplesE3FortesNaOrdemDaProficiencia() {
        for (t in TipoDeArma.entries) {
            val todas = Habilidades.daClasse(t)
            assertEquals(Habilidades.PROFICIENCIAS, todas.map { it.proficiencia }, t.classe)
            val espacos = todas.map { it.espaco }
            val esperado = List(3) { listOf(EspacoDeHabilidade.SIMPLES, EspacoDeHabilidade.FORTE) }.flatten()
            assertEquals(esperado, espacos, "${t.classe}: simples e fortes se alternam")
            assertEquals(3, Habilidades.simples(t).size)
            assertEquals(3, Habilidades.fortes(t).size)
        }
    }

    @Test
    fun asSimplesRecarregamRapidoEAsFortesDevagar() {
        for (t in TipoDeArma.entries) {
            for (h in Habilidades.simples(t)) assertTrue(h.recarga in 4..6, "${h.nome}: ${h.recarga} s")
            for (h in Habilidades.fortes(t)) assertTrue(h.recarga in 8..18, "${h.nome}: ${h.recarga} s")
        }
    }

    @Test
    fun todaClasseTemUmaHabilidadeDeMovimentoEntreAsFortes() {
        for (t in TipoDeArma.entries) {
            val movimento = Habilidades.daClasse(t).filter { it.movimento }
            assertEquals(1, movimento.size, t.classe)
            assertEquals(EspacoDeHabilidade.FORTE, movimento.single().espaco, t.classe)
        }
    }

    @Test
    fun cadaArmaTemASuaUlt() {
        val ults = Arma.entries.map { Habilidades.ultDa(it) }
        assertEquals(71, ults.size)
        assertEquals(71, ults.map { it.nome }.toSet().size, "As ults têm nomes diferentes")
        assertEquals(71, ults.map { it.descricao }.toSet().size, "As ults fazem coisas diferentes")
    }

    @Test
    fun nenhumNomeSeRepeteEntreHabilidadesEEfeitos() {
        val nomes = TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome } } +
            Arma.entries.map { Habilidades.ultDa(it).nome } +
            Conjunto.entries.flatMap { c ->
                val e = Efeitos.doConjunto(c)
                listOf(e.peito.nome, e.cabeca.nome, e.pes.nome, e.capa.nome)
            } +
            Arma.entries.mapNotNull { Efeitos.daArma(it)?.nome }
        val repetidos = nomes.groupBy { it }.filterValues { it.size > 1 }.keys
        assertTrue(repetidos.isEmpty(), "Nomes repetidos: $repetidos")
        assertEquals(60 + 71 + 84 + 70, nomes.size)
    }

    @Test
    fun osTextosCabemNoRelogio() {
        val textos = TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.descricao } } +
            Arma.entries.map { Habilidades.ultDa(it).descricao }
        for (t in textos) {
            assertTrue(t.length <= 120, "Texto longo demais para o relógio (${t.length}): $t")
            assertTrue(t.endsWith("."), "Falta o ponto final: $t")
        }
    }

    @Test
    fun aMontagemSoUsaOQueAProficienciaLiberou() {
        for (t in TipoDeArma.entries) {
            // As da própria arma valem desde o começo, com qualquer arma do tipo.
            assertTrue(Montagem.DA_ARMA.valeCom(1))
            for (a in Arma.entries.filter { it.tipo == t }) {
                assertEquals(Habilidades.daArma(a).simples, Montagem.DA_ARMA.simplesCom(a))
                assertEquals(Habilidades.daArma(a).forte, Montagem.DA_ARMA.forteCom(a))
            }
            val primeiras = Montagem(Habilidades.simples(t).first(), Habilidades.fortes(t).first())
            assertTrue(primeiras.valeCom(2))
            assertFalse(primeiras.valeCom(1))
            val ultima = Montagem(Habilidades.simples(t).last(), Habilidades.fortes(t).last())
            assertFalse(ultima.valeCom(9))
            assertTrue(ultima.valeCom(10))
            assertEquals(Habilidades.daClasse(t).take(3), Habilidades.liberadas(t, 5))
        }
        val t = TipoDeArma.ESPADA
        assertFailsWith<IllegalArgumentException> { Montagem(Habilidades.fortes(t).first(), Habilidades.fortes(t).last()) }
    }

    @Test
    fun umaLutaComumEncheABarraDuasVezesOuMais() {
        // 40 s de luta: 3 golpes a cada 2 s, 12 monstros acertados por habilidades, 6 desvios e 40% da vida perdida.
        val ganho = Energia.ganho(segundos = 40, golpes = 60, habilidades = 12, desvios = 6, vidaPerdidaPorCento = 40)
        assertTrue(ganho in 2 * Energia.MAXIMA until 3 * Energia.MAXIMA, "Ganho de $ganho em 40 s")
        // Só batendo, sem habilidades nem desvios, ainda demora mais de meio minuto.
        assertTrue(Energia.ganho(segundos = 30, golpes = 45, habilidades = 0, desvios = 0, vidaPerdidaPorCento = 0) < Energia.MAXIMA)
    }
}
