package io.github.filipe00x.rpg.combate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LutaTest {
    @Test
    fun aEsquivaTemCincoCargasQueVoltamUmaPorSegundo() {
        assertEquals(5, Esquiva.CARGAS)
        assertEquals(1f, Esquiva.RECARGA)
        val e = Esquiva()
        repeat(Esquiva.CARGAS) { assertTrue(e.usar(), "a ${it + 1}ª seguida") }
        assertFalse(e.usar(), "sem cargas")
        e.passo(Esquiva.RECARGA / 2f)
        assertEquals(0, e.cargas)
        e.passo(Esquiva.RECARGA / 2f)
        assertEquals(1, e.cargas)
        assertEquals(Esquiva.RECARGA, e.falta)
        e.passo(Esquiva.RECARGA * 5)
        assertEquals(Esquiva.CARGAS, e.cargas)
        assertEquals(0f, e.falta)
        // Gastar uma com a outra recarregando não reinicia a recarga.
        assertTrue(e.usar())
        e.passo(0.6f)
        assertTrue(e.usar())
        assertEquals(Esquiva.CARGAS - 2, e.cargas)
        e.passo(Esquiva.RECARGA - 0.5f)
        assertEquals(Esquiva.CARGAS - 1, e.cargas)
    }

    @Test
    fun aEsquivaPerfeitaEhNoUltimoInstante() {
        assertTrue(Esquiva.perfeita(0.1f, estavaNaArea = true))
        assertTrue(Esquiva.perfeita(Esquiva.JANELA_PERFEITA, estavaNaArea = true))
        assertFalse(Esquiva.perfeita(0.5f, estavaNaArea = true), "cedo demais")
        assertFalse(Esquiva.perfeita(0.1f, estavaNaArea = false), "não estava na área")
        assertTrue(Esquiva.ENERGIA_PERFEITA > Energia.POR_DESVIO, "a perfeita dá mais energia que o desvio comum")
    }

    @Test
    fun oTerceiroGolpeDaSequenciaEhOFinalizador() {
        val c = Combo()
        assertFalse(c.acertou(0f))
        assertFalse(c.acertou(0.6f))
        assertTrue(c.acertou(1.2f))
        assertFalse(c.acertou(1.8f), "depois do finalizador, a sequência recomeça")
        assertEquals(1, c.naSequencia)
        // Uma pausa maior que a janela recomeça a sequência, mas não zera a contagem.
        assertFalse(c.acertou(1.8f + Combo.JANELA + 0.1f))
        assertEquals(1, c.naSequencia)
        assertEquals(5, c.golpes)
        c.levouDano()
        assertEquals(0, c.golpes)
    }

    @Test
    fun oComboAumentaODanoACadaDezGolpesAteVinteECincoPorCento() {
        val c = Combo()
        var t = 0f
        repeat(9) { c.acertou(t); t += 0.5f }
        assertEquals(0f, c.bonusDeDano)
        c.acertou(t)
        t += 0.5f
        assertEquals(0.05f, c.bonusDeDano)
        repeat(100) { c.acertou(t); t += 0.5f }
        assertEquals(0.25f, c.bonusDeDano, 0.0001f)
        // Ficar muito tempo sem acertar esfria o combo.
        c.acertou(t + Combo.ESFRIA + 1f)
        assertEquals(1, c.golpes)
    }

    @Test
    fun cadaMonstroUsaOTerreno() {
        assertTrue(Especie.CORVO.voa && Especie.DIABRETE.voa)
        assertFalse(Especie.JAVALI.voa || Especie.ESPANTALHO.voa)
        assertEquals(3f, Especie.JAVALI.tontoAoBater)
        assertEquals(2f, Especie.ESPANTALHO.contraFogo)
        for (e in Especie.entries) assertTrue(e.terreno.isNotBlank() && e.ataque.isNotBlank())
    }

    /** Quem ainda não tem golpes seus luta como outra espécie; e quem ela chama também existe na luta. */
    @Test
    fun cadaEspecieTemGolpesEQuemChamarTemAjuda() {
        for (e in Especie.entries) {
            assertTrue(e.golpes.isNotEmpty(), "${e.nome} não tem golpes")
            assertTrue(e.jeito.como == null, "${e.nome} imita ${e.jeito.nome}, que imita outra")
            assertTrue(e.nivel in e.faixa, "${e.nome}: nível ${e.nivel} fora de ${e.faixa}")
            assertTrue(e.raio in 5f..20f && e.porte in 1f..1.6f, "${e.nome}: raio ${e.raio}, porte ${e.porte}")
            e.ajuda?.let { assertEquals(Papel.LACAIO, it.papel, "${e.nome} chama ${it.nome}, que não é lacaio") }
            if (e.municao.queima) assertTrue(e.jeito != Especie.DIABRETE || e.demonio, "${e.nome} atira fogo sem ser demônio")
        }
        // Do demônio não sai luz: quem atira fogo atira brasa, e só ele põe fogo no campo.
        assertEquals(listOf(Municao.FOGO), Municao.entries.filter { it.queima })
    }
}
