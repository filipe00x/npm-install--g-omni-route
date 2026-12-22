package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Os mapas por onde o herói anda: o de fora de cada região e os lugares fechados (a Toca das Brasas). Confere
 * que cada um se acha pelo id, que as passagens levam a um chão livre e têm volta, e que tudo se alcança a pé.
 */
class MapasTest {
    private val todos: List<MapaRegiao> = Regiao.entries.flatMap { listOf(Mapas.daRegiao(it)) + Mapas.interiores(it) }.distinct()

    private fun alcance(m: MapaRegiao): Pair<Campo, Set<Int>> {
        val campo = Campo.de(m)
        return campo to Rotas.alcancaveis(campo, m.inicio)
    }

    @Test
    fun cadaMapaSeAchaPeloId() {
        for (m in todos) assertSame(m, Mapas.de(m.id), "${m.nome}: Mapas.de(${m.id})")
        val ids = todos.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "Ids repetidos: $ids")
        assertTrue(Mapas.deFora(ValeDoTrigo.ID))
        assertFalse(Mapas.deFora(TocaDasBrasas.ID))
        assertTrue(TocaDasBrasas.mapa.interior)
        assertFalse(ValeDoTrigo.mapa.interior)
    }

    @Test
    fun cadaLugarFechadoTemAEntradaLaFora() {
        for (r in Regiao.entries) for (dentro in Mapas.interiores(r)) {
            assertTrue(dentro.interior, "${dentro.nome} não está marcado como lugar fechado")
            assertTrue(Mapas.daRegiao(r).pontos.any { it.destino == dentro.id }, "${dentro.nome} não tem entrada no mapa de ${r.nome}")
        }
    }

    @Test
    fun asPassagensLevamAUmChaoLivreETemVolta() {
        for (m in todos) {
            val (campo, alcancaveis) = alcance(m)
            assertTrue(campo.livre(m.inicio.first, m.inicio.second), "${m.nome}: o início ${m.inicio} está ocupado")
            for (pt in m.pontos) {
                // O piso de todo ponto (onde o herói para para usar) se alcança a pé do início do mapa.
                assertTrue(pt.pisoLinha * campo.colunas + pt.pisoColuna in alcancaveis, "${m.nome}: o piso de ${pt.id} não se alcança")
                val id = pt.destino ?: continue
                val outro = assertNotNull(Mapas.de(id), "${pt.id} leva a um mapa que não existe: $id")
                val (campoDoOutro, doOutro) = alcance(outro)
                val c = pt.destinoColuna
                val l = pt.destinoLinha
                assertTrue(campoDoOutro.livre(c, l), "${pt.id}: o herói chega num tile ocupado de ${outro.nome} ($c, $l)")
                assertTrue(l * campoDoOutro.colunas + c in doOutro, "${pt.id}: ($c, $l) não se alcança em ${outro.nome}")
                assertTrue(outro.pontos.any { it.destino == m.id }, "${outro.nome} não tem passagem de volta para ${m.nome}")
            }
        }
    }

    @Test
    fun aTocaTemParedesEmVoltaEAArenaDoFagulho() {
        val toca = TocaDasBrasas.mapa
        val t = toca.terreno
        val campo = Campo.de(toca)
        // A borda é parede, menos a boca no pé do mapa (a saída).
        for (c in 0 until campo.colunas) assertEquals(Solo.PAREDE, t[c, 0], "Sem parede no alto, coluna $c")
        for (l in 0 until campo.linhas) {
            assertEquals(Solo.PAREDE, t[0, l], "Sem parede à esquerda, linha $l")
            assertEquals(Solo.PAREDE, t[campo.colunas - 1, l], "Sem parede à direita, linha $l")
        }
        // Parede não se pisa.
        for (l in 0 until campo.linhas) for (c in 0 until campo.colunas) {
            if (t[c, l] == Solo.PAREDE) assertFalse(campo.livre(c, l), "A parede em ($c, $l) se pisa")
        }
        // O herói chega à câmara do ninho a pé, e ela tem os fardos e o lugar da luta.
        val (_, alcancaveis) = alcance(toca)
        val (hc, hl) = TocaDasBrasas.HEROI_NA_ARENA
        assertTrue(hl.toInt() * campo.colunas + hc.toInt() in alcancaveis, "A arena não se alcança da entrada")
        assertEquals("Ninho do Fagulho", toca.zonaEm(hc.toInt(), hl.toInt()))
        for ((c, l) in TocaDasBrasas.FENO) assertFalse(campo.livre(c, l), "O fardo em ($c, $l) não está no mapa")
        // O baú do bolsão se alcança.
        val bau = assertNotNull(toca.ponto("bau.toca"))
        assertTrue(bau.pisoLinha * campo.colunas + bau.pisoColuna in alcancaveis)
    }
}
