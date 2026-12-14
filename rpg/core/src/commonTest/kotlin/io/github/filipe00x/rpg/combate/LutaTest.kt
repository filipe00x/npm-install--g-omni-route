package io.github.filipe00x.rpg.combate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LutaTest {
    @Test
    fun aEsquivaTemDuasCargasQueVoltamUmaDeCadaVez() {
        val e = Esquiva()
        assertTrue(e.usar())
        assertTrue(e.usar())
        assertFalse(e.usar(), "sem cargas")
        e.passo(Esquiva.RECARGA - 0.1f)
        assertEquals(0, e.cargas)
        e.passo(0.1f)
        assertEquals(1, e.cargas)
        assertEquals(Esquiva.RECARGA, e.falta)
        e.passo(Esquiva.RECARGA * 5)
        assertEquals(Esquiva.CARGAS, e.cargas)
        assertEquals(0f, e.falta)
        // Gastar uma com a outra recarregando não reinicia a recarga.
        assertTrue(e.usar())
        e.passo(1f)
        assertTrue(e.usar())
        e.passo(Esquiva.RECARGA - 1f)
        assertEquals(1, e.cargas)
    }

    @Test
    fun aEsquivaPerfeitaEhNoUltimoInstante() {
        assertTrue(Esquiva.perfeita(0.1f, estavaNaArea = true))
        assertTrue(Esquiva.perfeita(Esquiva.JANELA_PERFEITA, estavaNaArea = true))
        assertFalse(Esquiva.perfeita(0.5f, estavaNaArea = true), "cedo demais")
        assertFalse(Esquiva.perfeita(0.1f, estavaNaArea = false), "não estava na área")
        assertEquals(2 * Energia.POR_DESVIO, Esquiva.ENERGIA_PERFEITA)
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
        assertEquals(Energia.POR_GOLPE, c.energiaPorGolpe)
        c.acertou(t)
        t += 0.5f
        assertEquals(0.05f, c.bonusDeDano)
        assertEquals(Energia.POR_GOLPE + 1, c.energiaPorGolpe)
        repeat(100) { c.acertou(t); t += 0.5f }
        assertEquals(0.25f, c.bonusDeDano, 0.0001f)
        // Ficar muito tempo sem acertar esfria o combo.
        c.acertou(t + Combo.ESFRIA + 1f)
        assertEquals(1, c.golpes)
    }

    @Test
    fun cadaMonstroDoValeUsaOTerreno() {
        // Os 4 do Vale do Trigo e o boneco do treino do Piaro.
        assertEquals(5, Especie.entries.size)
        assertTrue(Especie.CORVO.voa && Especie.DIABRETE.voa)
        assertFalse(Especie.JAVALI.voa || Especie.ESPANTALHO.voa)
        assertEquals(3f, Especie.JAVALI.tontoAoBater)
        assertEquals(2f, Especie.ESPANTALHO.contraFogo)
        for (e in Especie.entries) assertTrue(e.terreno.isNotBlank() && e.ataque.isNotBlank())
    }
}
