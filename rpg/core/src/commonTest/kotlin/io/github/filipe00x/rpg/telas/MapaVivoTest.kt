package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.Companheiro
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.jogo.Exploracao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** O mapa vivo: os companheiros em fila, os passarinhos, os passos no chão e o baú que se abre. */
class MapaVivoTest {
    private val vale = ValeDoTrigo.mapa
    private val campo = Campo.de(vale)

    private fun fila(quantos: Int = 4) = Comitiva(
        Companheiro.entries.take(quantos).map { c ->
            val f = assertNotNull(Elenco.de(c.personagem), "${c.personagem} não tem figurino")
            Seguidor(c.personagem, Andar.de(Heroi.andandoNoMapa(f.aoLadoDe(Aparencia()), f.equipamento)))
        },
    ) { c, l -> campo.livre(c, l) }

    private fun tile(x: Float, y: Float) = (x / TILE).toInt() to (y / TILE).toInt()

    /** Ao aparecer, a fila se forma atrás do herói sem ninguém dentro de uma parede, de uma casa ou do rio. */
    @Test
    fun aFilaSeFormaEmChaoLivre() {
        for (r in Mapas.TODOS) {
            val mapa = r.mapa
            val livre = Campo.de(mapa)
            val lugares = mapa.pontos.map { it.pisoColuna to it.pisoLinha } + mapa.inicio
            for ((c, l) in lugares) for (d in Direcao.entries) {
                val f = Comitiva(fila().gente) { cc, ll -> livre.livre(cc, ll) }
                val x = c * TILE + TILE / 2f
                val y = l * TILE + TILE - 3f
                f.acompanhar(x, y, d, 0.03f)
                for (s in f.gente) {
                    val (sc, sl) = tile(s.x, s.y)
                    assertTrue(livre.livre(sc, sl), "${mapa.id}: ${s.quem} apareceu em $sc, $sl, atrás do herói em $c, $l virado para $d")
                    assertTrue(abs(s.x - x) + abs(s.y - y) <= 5 * Comitiva.DISTANCIA, "${mapa.id}: ${s.quem} apareceu longe do herói em $c, $l")
                }
            }
        }
    }

    /** Andando, cada um pisa só onde o herói pisou, a uma distância certa do da frente; parado o herói, a fila para. */
    @Test
    fun aFilaPisaOndeOHeroiPisou() {
        val ex = Exploracao(vale, campo, 11, 14, moradores = emptyList())
        val f = fila()
        val pisados = mutableSetOf<Pair<Int, Int>>()
        f.acompanhar(ex.heroi.x, ex.heroi.y, ex.heroi.direcao, 0.03f)
        for (s in f.gente) pisados += tile(s.x, s.y)
        for ((c, l) in listOf(11 to 22, 4 to 22, 11 to 12, 30 to 12)) {
            ex.andarAte(c, l)
            var t = 0f
            while (t < 20f && (ex.heroi.andando || t == 0f)) {
                ex.atualizar(1 / 30f)
                t += 1 / 30f
                pisados += tile(ex.heroi.x, ex.heroi.y)
                f.acompanhar(ex.heroi.x, ex.heroi.y, ex.heroi.direcao, 1 / 30f)
                for (s in f.gente) assertTrue(tile(s.x, s.y) in pisados, "${s.quem} pisou em ${tile(s.x, s.y)}, fora do caminho do herói")
            }
            assertEquals(c to l, ex.heroi.coluna to ex.heroi.linha)
        }
        // Numa estrada reta, os quatro ficam em fila, um atrás do outro.
        val xs = listOf(ex.heroi.x) + f.gente.map { it.x }
        for ((a, b) in xs.zipWithNext()) assertEquals(Comitiva.DISTANCIA.toFloat(), a - b, 1.5f)
        f.acompanhar(ex.heroi.x, ex.heroi.y, ex.heroi.direcao, 1 / 30f)
        assertTrue(f.gente.none { it.andando }, "A fila não parou com o herói")
    }

    /** Todo mapa aberto tem passarinhos, em chão livre; eles fogem de quem chega perto e voltam só com ele longe. */
    @Test
    fun osPassarinhosFogemEVoltam() {
        for (r in Mapas.TODOS) {
            val pousos = Passarinhos(r.mapa).pousos
            if (r.mapa.interior) {
                assertTrue(pousos.isEmpty(), "Passarinhos dentro de ${r.mapa.id}")
                continue
            }
            assertTrue(pousos.size >= 8, "${r.mapa.id} só tem ${pousos.size} grupos de passarinhos")
            val livre = Campo.de(r.mapa)
            for ((c, l) in pousos) assertTrue(livre.livre(c, l), "Passarinhos num lugar fechado: ${r.mapa.id}, $c, $l")
        }
        val bando = Passarinhos(vale)
        val (c, l) = bando.pousos.first()
        val x = c * TILE + 8f
        val y = l * TILE + 12f
        val camera = Camera(c * TILE - 60, l * TILE - 60)
        val p = Pincel(Imagem(160, 160))
        fun noChao(t: Float) = bando.atores(p, t, 160, 160, camera).size
        bando.atualizar(1f, x + 200f, y)
        val pousados = noChao(1f)
        assertTrue(pousados >= 2)
        bando.atualizar(1.1f, x + 20f, y)
        assertTrue(noChao(1.1f) < pousados, "Eles não fugiram")
        // Com o herói por perto, não voltam; longe, voltam depois de um tempo.
        bando.atualizar(40f, x + 100f, y)
        assertTrue(noChao(40f) < pousados)
        bando.atualizar(41f, x + 260f, y)
        assertEquals(pousados, noChao(41f))
    }

    /** O chão responde a cada um: no trigo as pernas somem, na água os pés somem, e na ponte ninguém se molha. */
    @Test
    fun oChaoSabeEmQuePisa() {
        val passos = PassosNoChao(vale)
        fun em(c: Int, l: Int) = c * TILE + 8f to l * TILE + 13f
        val trigo = em(17, 20)
        assertEquals(Solo.TRIGO, vale.terreno[17, 20])
        assertTrue(passos.noMato(trigo.first, trigo.second))
        val lagoa = em(15, 8)
        assertEquals(Solo.AGUA, vale.terreno[15, 8])
        assertTrue(passos.naAgua(lagoa.first, lagoa.second))
        val ponte = em(25, 12)
        assertFalse(passos.naAgua(ponte.first, ponte.second), "Na ponte, os pés ficaram na água")
    }

    /** O baú treme, abre, e o achado chega na mão do herói; guardado, ele some, e o herói volta para o lugar. */
    @Test
    fun oBauSeAbreAosPoucos() {
        val a = Achado(assertNotNull(TocaDasBrasas.mapa.ponto("bau.toca")), 150, 1)
        assertFalse(a.aberto)
        assertEquals(0f, abs(a.recuo().first) + abs(a.recuo().second))
        var tremeu = false
        var abriu = 0
        while (!a.pronto) {
            a.atualizar(1 / 30f)
            if (a.tremor() != 0) tremeu = true
            if (a.acabouDeAbrir()) abriu++
            assertTrue(a.t < 3f, "O baú demora demais")
        }
        assertTrue(tremeu)
        assertEquals(1, abriu)
        assertTrue(abs(a.recuo().first) + abs(a.recuo().second) > 4f, "O herói não recuou")
        assertFalse(a.acabou)
        a.guardar()
        repeat(12) { a.atualizar(1 / 30f) }
        assertTrue(a.acabou)
        assertEquals(0f, a.recuo().first, 0.01f)
        // Com pressa, um toque leva direto ao achado.
        val b = Achado(assertNotNull(vale.ponto("bau.celeiro")), 40, 1)
        b.apressar()
        assertTrue(b.aberto && b.acabouDeAbrir())
        repeat(12) { b.atualizar(1 / 30f) }
        assertTrue(b.pronto)
    }

    /** Quem está parado respira: os ombros descem e sobem, e os pés não saem do lugar. */
    @Test
    fun quemEstaParadoRespira() {
        val andar = Andar.de(Heroi.andandoNoMapa(Aparencia()))
        fun desenho(quadro: Int): IntArray = Imagem(40, 40).also { andar.desenhar(Pincel(it), 20, 34, Direcao.BAIXO, quadro) }.pixels
        val cheio = desenho(0)
        val vazio = desenho(Andar.SOLTANDO_O_AR)
        assertFalse(cheio.contentEquals(vazio))
        // As três últimas linhas (os pés) são as mesmas.
        assertTrue((32 * 40 until 35 * 40).all { cheio[it] == vazio[it] }, "Os pés se mexeram")
        val quadros = List(200) { Andar.parado(it / 30f, Personagem.YUTO.ordinal) }.toSet()
        assertEquals(setOf(0, Andar.SOLTANDO_O_AR), quadros)
    }
}
