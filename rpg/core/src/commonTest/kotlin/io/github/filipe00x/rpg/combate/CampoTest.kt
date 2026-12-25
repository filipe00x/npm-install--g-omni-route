package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CampoTest {
    private val nada = Sprite(1, 1, IntArray(1))

    /** Um campo pequeno, com o chão em texto e os objetos por (tipo, coluna, linha). */
    private fun campo(chao: String, vararg objetos: Triple<TipoDeObjeto, Int, Int>): Campo {
        val lista = objetos.map { (tipo, c, l) -> ObjetoNoMapa(nada, c, l, tipo = tipo) }
        return Campo.de(MapaRegiao("Teste", "", Terreno.de(chao), lista, emptyList()))
    }

    /** O centro do tile, em pixels. */
    private fun meio(t: Int) = t * TILE + TILE / 2f

    @Test
    fun oValeTemOQueALutaPrecisa() {
        val c = Campo.de(ValeDoTrigo.mapa)
        // A ponte atravessa o rio; ao lado dela, o meio do rio é fundo e a beira é rasa.
        for (col in 24..26) assertTrue(c.livre(col, 12), "a ponte em $col")
        assertTrue(c.aguaFunda(26, 5))
        assertFalse(c.livre(26, 5))
        // Embaixo do barranco do morro, a margem do rio está livre.
        assertTrue(c.aguaRasa(25, 9))
        assertTrue(c.livre(25, 9))
        // A árvore do canto bloqueia só a linha do tronco; a copa fica por cima.
        assertTrue(c.livre(0, 0))
        assertFalse(c.livre(0, 1))
        assertFalse(c.livre(1, 1))
        // As casas e a cerca do trigal bloqueiam; o tiro passa por cima da cerca.
        for (col in 7..9) for (l in 3..5) assertFalse(c.livre(col, l), "casa em $col, $l")
        assertFalse(c.livre(13, 17))
        assertNull(c.linhaDeTiro(meio(13), meio(16), meio(13), meio(18)))
        // O trigal esconde, e o caminho é mais rápido.
        assertTrue(c.esconde(meio(16), meio(20)))
        assertEquals(Campo.NO_CAMINHO, c.velocidade(meio(11), meio(20)))
        assertEquals(Campo.NA_AGUA, c.velocidade(meio(25), meio(9)))
    }

    @Test
    fun osTirosParamEmArvoresPedrasECasasMasPassamPorCercasEArbustos() {
        val c = campo(
            """
            ,,,,,,,,
            ,,,,,,,,
            ,,,,,,,,
            """,
            Triple(TipoDeObjeto.PEDRA, 4, 0),
            Triple(TipoDeObjeto.CERCA, 4, 1),
            Triple(TipoDeObjeto.ARBUSTO, 4, 2),
        )
        val b = assertNotNull(c.linhaDeTiro(meio(0), meio(0), meio(7), meio(0)))
        assertEquals(TipoDeObjeto.PEDRA, b.objeto)
        assertEquals(4, Campo.tile(b.x))
        assertNull(c.linhaDeTiro(meio(0), meio(1), meio(7), meio(1)))
        assertNull(c.linhaDeTiro(meio(0), meio(2), meio(7), meio(2)))
        // Na borda do mapa o tiro para, sem objeto.
        val borda = assertNotNull(c.linhaDeTiro(meio(0), meio(2), meio(12), meio(2)))
        assertNull(borda.objeto)
    }

    @Test
    fun aEsquivaParaAntesDosObstaculos() {
        val c = campo(
            """
            ,,,,,,,,
            ,,,,,,,,
            """,
            Triple(TipoDeObjeto.ARVORE, 3, 0),
        )
        // Pelo campo aberto, a arrancada vai inteira.
        val livre = c.deslizar(meio(0), meio(1), 1f, 0f, Esquiva.DISTANCIA)
        assertEquals(Esquiva.DISTANCIA, livre.distancia)
        assertNull(livre.bateuEm)
        // Na linha da árvore, para encostada no tronco.
        val d = c.deslizar(meio(0), meio(0), 1f, 0f, Esquiva.DISTANCIA)
        assertEquals(TipoDeObjeto.ARVORE, d.bateuEm)
        assertEquals(2, Campo.tile(d.x))
        assertTrue(d.x < 3 * TILE)
    }

    @Test
    fun oEmpurraoContraUmaPedraDeixaTonto() {
        val c = campo(
            """
            ,,,,,,,,
            ,,,,,~~~
            ,,,,,~~~
            """,
            Triple(TipoDeObjeto.PEDRA, 4, 0),
        )
        val javali = Empurrao.aplicar(c, meio(2), meio(0), 1f, 0f, Empurrao.DO_FINALIZADOR, Especie.JAVALI)
        assertEquals(TipoDeObjeto.PEDRA, javali.bateuEm)
        assertEquals(3f, javali.tonto)
        val corvo = Empurrao.aplicar(c, meio(2), meio(0), 1f, 0f, Empurrao.DO_FINALIZADOR, Especie.CORVO)
        assertNull(corvo.bateuEm, "quem voa alto passa por cima")
        assertEquals(0f, corvo.tonto)
        // O diabrete voa baixo: bate na pedra como quem anda.
        val diabrete = Empurrao.aplicar(c, meio(2), meio(0), 1f, 0f, Empurrao.DO_FINALIZADOR, Especie.DIABRETE)
        assertEquals(TipoDeObjeto.PEDRA, diabrete.bateuEm, "quem voa baixo bate na pedra")
        assertTrue(diabrete.tonto > 0f)
        // Empurrado para a beira da água, o monstro fica encharcado.
        val molhado = Empurrao.aplicar(c, meio(3), meio(1), 1f, 0f, Empurrao.DO_FINALIZADOR, Especie.ESPANTALHO)
        assertTrue(molhado.encharcado)
        assertEquals(0f, molhado.tonto)
    }

    @Test
    fun oFogoSeEspalhaPeloTrigoEParaNaGramaNoCaminhoENaAgua() {
        val c = campo(
            """
            wwwww=ww
            wwwww=ww
            wwwww~ww
            ,,,,,,,,
            """,
        )
        val fogo = c.fogo
        assertFalse(fogo.acender(0, 3), "grama não pega fogo")
        assertTrue(fogo.acender(2, 1))
        assertTrue(c.esconde(meio(0), meio(0)))
        assertFalse(c.esconde(meio(2), meio(1)), "o trigo pegando fogo não esconde")
        fogo.passo(Incendio.ESPALHA)
        for ((col, l) in listOf(1 to 1, 3 to 1, 2 to 0, 2 to 2)) assertTrue(fogo.queimando(col, l), "vizinho $col, $l")
        assertFalse(fogo.queimando(1, 0), "a diagonal só pega depois")
        fogo.passo(Incendio.DURACAO * 3)
        // O trigal da esquerda queimou todo; o caminho e a água pararam o fogo.
        for (l in 0..2) for (col in 0..4) assertTrue(fogo.queimado(col, l), "cinza em $col, $l")
        for (l in 0..2) for (col in 6..7) assertFalse(fogo.queimado(col, l) || fogo.queimando(col, l), "do outro lado, $col, $l")
        assertTrue(fogo.focos.isEmpty())
        assertFalse(fogo.acender(2, 1), "a cinza não queima de novo")
        assertFalse(c.esconde(meio(0), meio(0)), "a cinza não esconde")
    }

    @Test
    fun oArbustoQueimaEDeixaDeEsconder() {
        val c = campo(
            """
            ,,,
            """,
            Triple(TipoDeObjeto.ARBUSTO, 1, 0),
        )
        assertTrue(c.esconde(meio(1), meio(0)))
        assertTrue(Emboscada.vale(c, meio(1), meio(0)))
        assertTrue(c.fogo.acenderEm(meio(1), meio(0)))
        assertFalse(c.esconde(meio(1), meio(0)))
        assertFalse(c.fogo.acender(0, 0))
    }
}
