package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class HeroiTest {
    private fun opacos(s: Sprite) = s.pixels.count { it ushr 24 != 0 }

    @Test
    fun heroiGrandeTemOTamanhoDoDesenho() {
        val s = Heroi.grande(Aparencia())
        assertEquals(Heroi.LARGURA, s.largura)
        assertEquals(Heroi.ALTURA, s.altura)
        assertTrue(opacos(s) > 500, "o herói saiu quase vazio")
    }

    /** O exportador já trocou o tronco com os pés das roupas iniciais, e o tronco sumia com botas. */
    @Test
    fun troncoFicaAcimaDosPes() {
        for (r in RoupaInicial.entries) assertTrue(r.tronco.y < r.pes.y, "${r.nome}: o tronco está abaixo dos pés")
        for (c in Conjunto.entries) assertTrue(c.tronco.y < c.pesSimples.y, "${c.nome}: o tronco está abaixo dos pés")
    }

    @Test
    fun botasSoMudamOsPes() {
        val botas = Vestido(Conjunto.CAVALEIRO, 2)
        // O contorno pode mudar 1 pixel acima das botas; acima disso, nada muda.
        val ate = Conjunto.CAVALEIRO.botas!!.y - 1
        for (r in RoupaInicial.entries) {
            val sem = Heroi.grande(Aparencia(roupa = r))
            val com = Heroi.grande(Aparencia(roupa = r), Equipamento(pes = botas))
            for (y in 0 until ate) for (x in 0 until Heroi.LARGURA) {
                assertEquals(sem[x, y], com[x, y], "${r.nome}: as botas mudaram o pixel ($x, $y)")
            }
        }
    }

    @Test
    fun peleECabeloTrocamTodasAsCoresPadrao() {
        val padrao = (DesenhosDoHeroi.PELE_PADRAO + DesenhosDoHeroi.CABELO_PADRAO).map { Cor.rgb(it) }.toSet()
        val s = Heroi.grande(Aparencia(pele = TomDePele.ESCURA, cabelo = CorDoCabelo.LOIRO))
        assertTrue(s.pixels.none { it in padrao }, "sobrou cor de pele ou de cabelo padrão")
        assertTrue(s.pixels.any { it in TomDePele.ESCURA.rampa.map(Cor::rgb) }, "a pele escolhida não aparece")
        assertTrue(s.pixels.any { it in CorDoCabelo.LOIRO.rampa.map(Cor::rgb) }, "o cabelo escolhido não aparece")
    }

    @Test
    fun cadaNivelDeMaterialTemCoresProprias() {
        for (c in Conjunto.entries) {
            val desenhos = (1..5).map { n -> Heroi.grande(Aparencia(), Equipamento.completo(c, n)).pixels.toList() }
            assertEquals(5, desenhos.toSet().size, "${c.nome}: há níveis com as mesmas cores")
        }
    }

    @Test
    fun cadaArmaApareceNoDesenho() {
        val semArma = Heroi.grande(Aparencia()).pixels.toList()
        for (a in Arma.entries) {
            assertNotEquals(semArma, Heroi.grande(Aparencia(), Equipamento(arma = a)).pixels.toList(), a.nome)
        }
    }

    @Test
    fun heroiDoMapaMudaComARoupaEComOPeito() {
        val desenhos = RoupaInicial.entries.map { Heroi.noMapa(Aparencia(roupa = it)).pixels.toList() } +
            listOf(Conjunto.CAVALEIRO, Conjunto.RASTREADOR).map { Heroi.noMapa(Aparencia(), peito = it).pixels.toList() }
        assertEquals(desenhos.size, desenhos.toSet().size)
    }
}
