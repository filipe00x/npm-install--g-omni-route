package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TipoDePonto
import io.github.filipe00x.rpg.mundo.TipoLugar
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
    private val todos: List<MapaRegiao> = Mapas.TODOS.map { it.mapa }

    private val alcances = HashMap<String, Pair<Campo, Set<Int>>>()

    private fun alcance(m: MapaRegiao): Pair<Campo, Set<Int>> = alcances.getOrPut(m.id) {
        val campo = Campo.de(m)
        campo to Rotas.alcancaveis(campo, m.inicio)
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
        for (r in Mapas.TODOS) {
            assertEquals(r.id, r.mapa.id, "O registro ${r.id} guarda o mapa ${r.mapa.id}")
            assertEquals(r.interior, r.mapa.interior, "${r.mapa.nome}: lugar fechado?")
            val pai = r.pai ?: continue
            assertEquals(r.regiao, Mapas.regiaoDe(pai), "${r.mapa.nome} fica dentro de um mapa de outra região")
            assertTrue(assertNotNull(Mapas.de(pai)).pontos.any { it.destino == r.id }, "${r.mapa.nome} não tem entrada em $pai")
        }
    }

    /** Todo mapa de fora tem onde descansar e um quadro; as áreas do fim, só a fogueira. */
    @Test
    fun cadaRegiaoTemDescansoEQuadro() {
        for (r in Regiao.entries) {
            if (!Mapas.tem(r)) continue
            val m = Mapas.daRegiao(r)
            assertNotNull(m.ponto("estalagem"), "${m.nome} não tem onde descansar")
            if (r.temCidade) {
                assertNotNull(m.ponto("quadro"), "${m.nome} não tem o quadro de missões")
                assertTrue(m.pontos.any { it.tipo == TipoDePonto.LOJA }, "${m.nome} não tem loja")
            }
            assertTrue(m.lugares.any { it.tipo == TipoLugar.VILA }, "${m.nome} não diz onde fica a cidade")
        }
    }

    /**
     * Do mapa de fora de cada região se chega ao da seguinte andando, e se volta. Uma passagem pode pedir o chefe
     * da área; o que a fecha (as teias) sai do mapa com o mesmo marco.
     */
    @Test
    fun aEstradaLigaUmaRegiaoNaOutra() {
        for ((a, b) in Regiao.entries.zipWithNext()) {
            if (!Mapas.tem(a) || !Mapas.tem(b)) continue
            val ida = Mapas.daRegiao(a).pontos.filter { it.destino == Mapas.idDeFora(b) }
            assertTrue(ida.isNotEmpty(), "Não há estrada de ${a.nome} para ${b.nome}")
            assertTrue(ida.any { it.exige == a.marcoDoChefe }, "A estrada para ${b.nome} tem de esperar o chefe de ${a.nome}")
            val volta = Mapas.daRegiao(b).pontos.filter { it.destino == Mapas.idDeFora(a) }
            assertTrue(volta.any { it.exige == null }, "Não há volta de ${b.nome} para ${a.nome}")
            for (pt in ida) if (pt.exige != null) assertTrue(pt.fechado.isNotBlank(), "${pt.id} fechada não diz por quê")
        }
    }

    /** O que a história põe no caminho nunca prende o herói: com ele no lugar, os pisos ainda se alcançam. */
    @Test
    fun osPassageirosNaoPrendemNinguem() {
        for (m in todos) {
            if (m.passageiros.isEmpty()) continue
            val (campo, _) = alcance(m)
            for (marcos in listOf(emptySet(), m.passageiros.mapNotNull { it.desde }.toSet(), m.passageiros.mapNotNull { it.ate }.toSet())) {
                val aqui = m.passageiros.filter { it.presente(marcos) }
                val livre = Rotas.alcancaveis(campo, m.inicio) { c, l -> campo.livre(c, l) && aqui.none { it.segura(c, l) } }
                for (pt in m.pontos) {
                    if (!pt.aberta(marcos)) continue
                    assertTrue(pt.pisoLinha * campo.colunas + pt.pisoColuna in livre, "${m.nome}: ${pt.id} fica preso com $marcos")
                }
            }
        }
    }

    /** Cada área com monstros tem algum bando que ronda nela, e cada bando ronda áreas que existem. */
    @Test
    fun cadaAreaPerigosaTemOsSeusBandos() {
        val erros = mutableListOf<String>()
        for (r in Regiao.entries) {
            if (!Mapas.tem(r)) continue
            val mapas = listOf(Mapas.daRegiao(r)) + Mapas.interiores(r)
            val nomes = mapas.flatMap { it.zonas }.map { it.nome }.toSet()
            val bandos = Bandos.da(r)
            for (b in bandos) for (z in b.zonas) if (z !in nomes) erros += "${b.id} ronda \"$z\", que não existe em ${r.nome}"
            for (m in mapas) for (z in m.zonas) {
                val n = z.niveis ?: continue
                // A arena do chefe fica vazia até a missão principal.
                if (n.first == r.teto) continue
                if (n.first < r.niveis.first || n.last > r.teto) erros += "${m.nome}, ${z.nome}: níveis $n fora de ${r.niveis}"
                val possiveis = bandos.filter { (z.nome in it.zonas || (it.zonas.isEmpty() && !m.interior)) && it.nivelMinimo <= n.first }
                if (possiveis.isEmpty()) erros += "${m.nome}, ${z.nome}: nenhum bando ronda ali"
            }
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
    }

    /** Quem mora no mapa não nasce em cima de nada, nem longe de todo caminho. */
    @Test
    fun osMoradoresPisamEmChaoLivre() {
        for (m in todos) {
            val (campo, alcancaveis) = alcance(m)
            for (mo in m.moradores) {
                assertTrue(campo.livre(mo.coluna, mo.linha), "${m.nome}: ${mo.quem.name} nasce num tile ocupado (${mo.coluna}, ${mo.linha})")
                assertTrue(mo.linha * campo.colunas + mo.coluna in alcancaveis, "${m.nome}: ${mo.quem.name} nasce preso")
            }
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
                // Quem chega não pode cair em cima da passagem de volta: ele voltaria sem querer.
                assertFalse(
                    outro.pontos.any { it.destino != null && it.pisoColuna == c && it.pisoLinha == l && it.tipo != TipoDePonto.TOCA },
                    "${pt.id}: o herói chega em cima de uma passagem de ${outro.nome} ($c, $l)",
                )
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
