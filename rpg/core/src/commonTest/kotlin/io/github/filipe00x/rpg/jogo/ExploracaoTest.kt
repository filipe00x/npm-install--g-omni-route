package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/** O herói andando livre pelo Vale do Trigo: os caminhos, os pontos, a coroa, os moradores e os bandos. */
class ExploracaoTest {
    private val mapa = ValeDoTrigo.mapa
    private val campo = Campo.de(mapa)
    private val dt = 1f / 30f

    /** O vale sem moradores e sem bandos, com o herói em ([c], [l]) ou no tile livre mais perto. */
    private fun vazio(c: Int, l: Int): Exploracao {
        val (hc, hl) = Caminhos.perto(campo, c, l)
        return Exploracao(mapa, campo, hc, hl, moradores = emptyList())
    }

    /** Anda o mapa até acontecer alguma coisa, ou por [maximo] segundos. */
    private fun Exploracao.ate(maximo: Float): Acontecimento? {
        var t = 0f
        while (t < maximo) {
            atualizar(dt)?.let { return it }
            t += dt
        }
        return null
    }

    private fun distancia(a: Pair<Int, Int>, b: Pair<Int, Int>) = abs(a.first - b.first) + abs(a.second - b.second)

    private val Andarilho.tile: Pair<Int, Int> get() = coluna to linha

    @Test
    fun todoPontoDoValeTemOPisoLivreEAlcancavelAPe() {
        val inicio = Caminhos.perto(campo, mapa.inicio.first, mapa.inicio.second)
        val alcance = Rotas.alcancaveis(campo, inicio)
        fun alcanca(c: Int, l: Int) = l * campo.colunas + c in alcance
        val ids = mutableSetOf<String>()
        for (pt in mapa.pontos) {
            assertTrue(ids.add(pt.id), "Dois pontos com o id ${pt.id}")
            assertTrue(campo.livre(pt.pisoColuna, pt.pisoLinha), "O piso de ${pt.id} está bloqueado")
            assertTrue(alcanca(pt.pisoColuna, pt.pisoLinha), "Não se chega a pé em ${pt.id}")
            // O herói para no objeto (a saída) ou de frente para ele.
            val dc = maxOf(pt.coluna - pt.pisoColuna, 0, pt.pisoColuna - (pt.coluna + pt.largura - 1))
            val dl = maxOf(pt.linha - pt.pisoLinha, 0, pt.pisoLinha - (pt.linha + pt.altura - 1))
            assertTrue(dc + dl <= 1, "O piso de ${pt.id} está longe do objeto")
        }
        for (m in mapa.moradores) {
            assertTrue(campo.livre(m.coluna, m.linha), "${m.quem} começa num tile bloqueado")
            assertTrue(alcanca(m.coluna, m.linha), "${m.quem} começa num lugar aonde o herói não chega")
        }
        // Toda área com monstros tem chão alcançável para os bandos andarem.
        for (z in mapa.zonas) {
            if (z.niveis == null) continue
            var livres = 0
            for (c in z.coluna until z.coluna + z.largura) for (l in z.linha until z.linha + z.altura) {
                if (mapa.zonaDe(c, l) === z && campo.livre(c, l) && alcanca(c, l)) livres++
            }
            assertTrue(livres >= 20, "${z.nome} tem só $livres tiles livres")
        }
    }

    @Test
    fun oHeroiVaiAteOTileTocadoEParaLa() {
        val ex = vazio(11, 8)
        val destino = Caminhos.perto(campo, 11, 16)
        ex.andarAte(destino.first, destino.second)
        assertEquals(destino, ex.marca)
        assertTrue(ex.heroi.andando)
        assertNull(ex.ate(10f), "Andar até o chão não é chegar em nada")
        assertEquals(destino, ex.heroi.tile)
        assertFalse(ex.heroi.andando)
        assertNull(ex.marca, "A marca do toque some quando ele chega")

        // Um toque dentro da parede da casa leva ao tile livre mais perto dela.
        ex.andarAte(8, 4)
        ex.ate(10f)
        assertTrue(campo.livre(ex.heroi.coluna, ex.heroi.linha))
        assertTrue(distancia(ex.heroi.tile, 8 to 4) <= 2, "Parou longe da casa: ${ex.heroi.tile}")

        // Um toque fora do mapa vale como na beira dele.
        ex.andarAte(-5, 9)
        ex.ate(15f)
        assertTrue(ex.heroi.coluna <= 2, "Não foi para a beira esquerda: ${ex.heroi.tile}")
    }

    @Test
    fun tocarNumPontoLevaAtePortaEAvisaAChegada() {
        val ex = vazio(11, 8)
        val forja = assertNotNull(mapa.ponto("forja"))
        ex.tocar(forja.coluna + 1, forja.linha + 1)
        val a = assertIs<Acontecimento.Chegou>(ex.ate(15f))
        assertEquals(Interesse.DePonto(forja), a.interesse)
        assertEquals(forja.pisoColuna to forja.pisoLinha, ex.heroi.tile)
        assertEquals(Direcao.CIMA, ex.heroi.direcao, "O herói fica de frente para a porta")
        // Chegou uma vez só.
        assertNull(ex.ate(1f))
    }

    @Test
    fun aCoroaEscolheEntreOQueEstaPerto() {
        val quadro = assertNotNull(mapa.ponto("quadro"))
        val ex = vazio(quadro.pisoColuna, quadro.pisoLinha)
        // Sem a coroa, a etiqueta mostra o que está a até 2 tiles.
        assertEquals(Interesse.DePonto(quadro), ex.emFoco())
        val perto = ex.interesses()
        assertTrue(perto.size >= 3, "Pouca coisa perto do quadro: $perto")
        assertEquals(perto.sortedBy { distancia(ex.heroi.tile, (it as Interesse.DePonto).ponto.let { p -> p.pisoColuna to p.pisoLinha }) }, perto)
        ex.girar(1)
        assertEquals(perto[0], ex.emFoco())
        ex.girar(1)
        assertEquals(perto[1], ex.emFoco())
        ex.girar(-2)
        assertEquals(perto.last(), ex.emFoco(), "A coroa dá a volta")
        // Confirmar leva até o escolhido.
        ex.girar(-1)
        val escolhido = assertIs<Interesse.DePonto>(ex.emFoco())
        ex.irAoFoco()
        val a = assertIs<Acontecimento.Chegou>(ex.ate(15f))
        assertEquals(escolhido, a.interesse)
    }

    @Test
    fun osMoradoresPasseiamPertoDeCasaEOFerreiroFicaNaBigorna() {
        val ex = Exploracao(mapa, campo, 11, 9)
        val casa = ex.moradores.associateWith { it.coluna to it.linha }
        val andaram = mutableSetOf<Personagem>()
        repeat(60 * 30) {
            ex.atualizar(dt)
            for (m in ex.moradores) {
                val (c0, l0) = casa.getValue(m)
                val r = m.morador.raio
                assertTrue(abs(m.coluna - c0) <= 3 * r && abs(m.linha - l0) <= 3 * r, "${m.morador.quem} foi longe demais de casa")
                assertTrue(campo.livre(m.coluna, m.linha), "${m.morador.quem} entrou num tile bloqueado")
                assertFalse(m.coluna == ex.heroi.coluna && m.linha == ex.heroi.linha, "${m.morador.quem} pisou no herói")
                if (m.coluna != c0 || m.linha != l0) andaram += m.morador.quem
            }
            // Dois moradores nunca no mesmo tile.
            assertEquals(ex.moradores.size, ex.moradores.map { it.coluna to it.linha }.toSet().size)
        }
        assertTrue(Personagem.YUTO in andaram && Personagem.VO_UME in andaram, "A vila ficou parada: $andaram")
        assertFalse(Personagem.TETSU in andaram, "O ferreiro não sai da bigorna")
    }

    @Test
    fun quemVemConversarParaEEsperaOHeroi() {
        val ex = Exploracao(mapa, campo, 11, 9)
        val vo = ex.moradores.first { it.morador.quem == Personagem.VO_UME }
        ex.ir(Interesse.DeMorador(vo))
        assertTrue(vo.parado, "Ela espera o herói chegar")
        val a = assertIs<Acontecimento.Chegou>(ex.ate(15f))
        assertEquals(Interesse.DeMorador(vo), a.interesse)
        assertEquals(1, distancia(ex.heroi.tile, vo.andarilho.tile), "O herói para do lado dela")
        // Enquanto conversam, ela não sai do lugar; no fim, volta a passear.
        ex.pausado = true
        val onde = vo.andarilho.tile
        repeat(5 * 30) { ex.atualizar(dt) }
        assertEquals(onde, vo.andarilho.tile)
        ex.terminarConversa(a.interesse)
        assertFalse(vo.parado)
        assertFalse(ex.pausado)
    }

    @Test
    fun oBandoVeOHeroiDaOAlertaECorreAteEle() {
        val ex = vazio(20, 22)
        val casa = Caminhos.perto(campo, ex.heroi.coluna - 3, ex.heroi.linha)
        assertTrue(distancia(casa, ex.heroi.tile) <= BandoNoMapa.VISTA)
        val b = BandoNoMapa(Bandos.DO_VALE.first { it.id == "javalis" }, 3, casa.first, casa.second, semente = 1)
        ex.bandos += b
        ex.atualizar(dt)
        assertTrue(b.alerta >= 0f, "Ele viu o herói a ${distancia(casa, ex.heroi.tile)} tiles")
        // O "!" fica um instante parado; depois ele corre e encosta.
        ex.atualizar(BandoNoMapa.SUSTO / 2)
        assertEquals(casa, b.andarilho.tile, "Durante o susto o bando não anda")
        val a = assertIs<Acontecimento.Emboscada>(ex.ate(5f))
        assertTrue(a.bando === b)
        assertTrue(distancia(b.andarilho.tile, ex.heroi.tile) <= 1)
        assertFalse(ex.heroi.andando, "A emboscada para o herói")
    }

    @Test
    fun oEspantalhoDisfarcadoSoAcordaComOHeroiBemPerto() {
        val ex = vazio(20, 22)
        val trigal = Bandos.DO_VALE.first { it.id == "trigal" }
        val casa = Caminhos.perto(campo, ex.heroi.coluna - 4, ex.heroi.linha)
        val b = BandoNoMapa(trigal, 3, casa.first, casa.second, semente = 2)
        assertTrue(b.disfarcado)
        ex.bandos += b
        repeat(3 * 30) { ex.atualizar(dt) }
        assertTrue(b.alerta < 0f, "De longe, é só mais um espantalho")
        assertEquals(casa, b.andarilho.tile, "Disfarçado, ele não ronda")
        // O herói chega perto: ele acorda.
        val perto = Caminhos.perto(campo, casa.first + 2, casa.second)
        ex.porHeroi(perto.first, perto.second)
        assertIs<Acontecimento.Emboscada>(ex.ate(5f))
    }

    @Test
    fun oBandoNaoEntraNaVilaEDesisteDoHeroiLaDentro() {
        val ex = vazio(11, 9)
        assertTrue(ex.zonaSegura(ex.heroi.coluna, ex.heroi.linha), "O herói começa dentro da vila")
        // Um tile livre fora da vila, à vista do herói.
        val casa = (0 until campo.colunas).flatMap { c -> (0 until campo.linhas).map { c to it } }
            .filter { (c, l) -> campo.livre(c, l) && !ex.zonaSegura(c, l) && distancia(c to l, ex.heroi.tile) in 2..BandoNoMapa.VISTA }
            .minByOrNull { distancia(it, ex.heroi.tile) }
            ?: fail("Nenhum tile fora da vila perto de ${ex.heroi.tile}")
        val b = BandoNoMapa(Bandos.DO_VALE.first { it.id == "javalis" }, 3, casa.first, casa.second, semente = 4)
        ex.bandos += b
        var viu = false
        repeat(10 * 30) {
            assertNull(ex.atualizar(dt), "O bando alcançou o herói dentro da vila")
            if (b.alerta >= 0f) viu = true
            assertFalse(ex.zonaSegura(b.coluna, b.linha), "O bando entrou na vila em ${b.andarilho.tile}")
        }
        assertTrue(viu, "O bando nem viu o herói")
        assertTrue(b.alerta < 0f || b.calma > 0f, "O bando não desistiu")
    }

    @Test
    fun oHeroiQueFogeParaLongeDaTocaDespistaOBando() {
        val ex = vazio(20, 22)
        val casa = Caminhos.perto(campo, ex.heroi.coluna - 3, ex.heroi.linha)
        val b = BandoNoMapa(Bandos.DO_VALE.first { it.id == "javalis" }, 3, casa.first, casa.second, semente = 5)
        ex.bandos += b
        ex.atualizar(dt)
        assertTrue(b.alerta >= 0f)
        // Longe da toca, o bando desiste e volta.
        val longe = Caminhos.perto(campo, casa.first + BandoNoMapa.PERSEGUE + 5, casa.second)
        ex.porHeroi(longe.first, longe.second)
        ex.atualizar(dt)
        assertTrue(b.alerta < 0f, "O bando continuou atrás do herói")
        assertNull(ex.ate(6f))
        assertTrue(distancia(b.andarilho.tile, casa) <= BandoNoMapa.RONDA * 2, "O bando não voltou para a toca: ${b.andarilho.tile}")
    }

    @Test
    fun osBandosNascemNasAreasDeMonstroLongeDoHeroi() {
        val ex = vazio(mapa.inicio.first, mapa.inicio.second)
        val niveis = mapa.niveisDasZonas
        for (vez in 0 until 6) {
            ex.espalharBandos(Bandos.DO_VALE, niveis, vez)
            for (z in mapa.zonas) {
                val faixa = z.niveis ?: continue
                val daZona = ex.bandos.filter { mapa.zonaDe(it.casaColuna, it.casaLinha) === z }
                assertTrue(daZona.isNotEmpty(), "${z.nome} ficou sem bando na vez $vez")
                for (b in daZona) {
                    assertTrue(b.nivel in faixa, "Nível ${b.nivel} fora de $faixa em ${z.nome}")
                    assertTrue(b.bando.zonas.isEmpty() || z.nome in b.bando.zonas, "${b.bando.id} não anda em ${z.nome}")
                    assertTrue(b.bando.nivelMinimo <= faixa.last)
                }
            }
            for (b in ex.bandos) {
                assertTrue(campo.livre(b.casaColuna, b.casaLinha))
                assertFalse(ex.zonaSegura(b.casaColuna, b.casaLinha))
                assertTrue(distancia(b.casaColuna to b.casaLinha, ex.heroi.tile) >= Exploracao.LONGE_DO_HEROI)
                assertTrue(mapa.pontos.none { it.pisoColuna == b.casaColuna && it.pisoLinha == b.casaLinha }, "Bando na porta de um ponto")
                for (o in ex.bandos) {
                    if (o !== b) assertTrue(distancia(b.casaColuna to b.casaLinha, o.casaColuna to o.casaLinha) >= 6)
                }
            }
        }
        // Cada vez sorteia de outro jeito.
        ex.espalharBandos(Bandos.DO_VALE, niveis, 0)
        val primeira = ex.bandos.map { it.casaColuna to it.casaLinha }
        ex.espalharBandos(Bandos.DO_VALE, niveis, 1)
        assertTrue(primeira != ex.bandos.map { it.casaColuna to it.casaLinha })
    }
}
