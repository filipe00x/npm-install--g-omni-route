package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Despertar.Momento
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A cena da escolha da classe: o andamento, as dez lendas e os textos em todas as telas. */
class DespertarTest {
    private val aparelhos = listOf(
        Aparelho.relogio(480), Aparelho.relogio(438), Aparelho.relogio(396),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
        Aparelho.celular(1080, 2640, barraDeStatusPx = 63, barraDeGestosPx = 48),
    )

    private fun cena() = Despertar(Aparencia("Teste"), Equipamento.INICIAL)

    private fun Despertar.andar(segundos: Float) {
        var falta = segundos
        while (falta > 0.0001f) {
            val dt = minOf(falta, 1f / 30f)
            atualizar(dt)
            falta -= dt
        }
    }

    @Test
    fun asDezLendas() {
        assertEquals(TipoDeArma.entries.toList(), Lendas.TODAS.map { it.tipo })
        for (l in Lendas.TODAS) {
            val nome = l.tipo.classe
            assertEquals(l.tipo, l.traje.arma?.arma?.tipo, "$nome: a lenda segura a arma da classe")
            assertEquals(Tier.T8, l.traje.arma?.tier, nome)
            assertEquals(l.tipo, l.arma.tipo)
            assertEquals(nome, listOf(l.prefixo, l.palavra).filter { it.isNotEmpty() }.joinToString(" "))
            val claridade = l.cores.map { Cor.vermelho(it) * 3 + Cor.verde(it) * 6 + Cor.azul(it) }
            assertEquals(5, claridade.size, nome)
            assertEquals(claridade.sorted(), claridade, "$nome: as cores vão da escura à clara")
        }
        for (campo in listOf<(Lenda) -> Any>({ it.eco }, { it.resposta }, { it.poeira }, { it.traje.arma!!.arma }, { it.cores[3] })) {
            assertEquals(10, Lendas.TODAS.map(campo).toSet().size, "Cada classe tem o seu")
        }
    }

    @Test
    fun osTextosCabemEmTodasAsTelas() {
        val problemas = aparelhos.flatMap { ap -> TelaDoDespertar(ap, cena()).problemas().map { "${ap.nome}: $it" } }
        assertTrue(problemas.isEmpty(), problemas.joinToString("\n"))
    }

    @Test
    fun oBauSeAbreSozinhoEOAnelGira() {
        val c = cena()
        assertEquals(Momento.BAU, c.momento)
        assertFalse(c.podePular, "O toque que passou a fala de antes não pula a cena")
        c.andar(Despertar.FIM_DO_BAU + 0.1f)
        assertEquals(Momento.ESCOLHA, c.momento)
        assertTrue(c.tirarPulsos().size >= 5, "O baú treme na mão")
        assertEquals(0, c.sel)
        // Uma volta inteira para cada lado passa por todas e volta ao começo.
        val vistas = mutableSetOf<Int>()
        repeat(10) {
            c.girar(1)
            vistas += c.sel
        }
        assertEquals(10, vistas.size)
        assertEquals(0, c.sel)
        c.girar(-1)
        assertEquals(9, c.sel)
        c.andar(1.5f)
        assertEquals(9f, c.giro, 0.01f, "O anel para com a arma escolhida no alto")
        // O toque numa arma vai pelo lado mais curto.
        c.irPara(2)
        assertEquals(2, c.sel)
        assertEquals(1, c.sentido)
        c.irPara(9)
        assertEquals(9, c.sel)
        assertEquals(-1, c.sentido)
    }

    @Test
    fun aArmaEscolhidaDesceEACenaEsperaOToque() {
        val c = cena()
        c.escolher()
        assertEquals(Momento.BAU, c.momento, "Com o baú fechado não há o que escolher")
        c.pular()
        c.girar(4)
        c.tirarPulsos()
        c.escolher()
        assertEquals(Momento.DESPERTAR, c.momento)
        assertEquals(TipoDeArma.entries[4], c.lenda.tipo)
        c.girar(1)
        assertEquals(4, c.sel, "Depois de escolher, o anel não gira mais")
        assertFalse(c.podePular, "O segundo toque de um dedo apressado não pula a cena")
        c.andar(1.1f)
        assertTrue(c.podePular)
        assertFalse(c.pronto)
        c.andar(3f)
        assertTrue(c.pronto)
        assertTrue(c.tirarPulsos().max() >= 200, "A pancada vibra forte")
    }

    /** A cena inteira se desenha em qualquer tela, sem deixar pixel vazio, e nunca fica parada. */
    @Test
    fun aCenaSeDesenhaDoComecoAoFim() {
        for (ap in aparelhos) {
            val c = cena()
            val tela = TelaDoDespertar(ap, c)
            var anterior: IntArray? = null
            fun conferir(oQue: String) {
                val img = Imagem(ap.largura, ap.altura)
                tela.desenhar(Pincel(img))
                val vazios = img.pixels.count { it ushr 24 != 0xFF }
                assertEquals(0, vazios, "$oQue em ${ap.nome}: pixels sem desenho")
                anterior?.let { a -> assertTrue(a.indices.any { a[it] != img.pixels[it] }, "$oQue em ${ap.nome}: a cena parou") }
                anterior = img.pixels.copyOf()
            }
            for (i in 0 until 9) {
                conferir("O baú ($i)")
                c.andar(Despertar.FIM_DO_BAU / 9f)
            }
            c.andar(0.1f)
            assertEquals(Momento.ESCOLHA, c.momento)
            for (i in 0 until 10) {
                c.andar(if (i % 2 == 0) 0.12f else 0.8f)
                conferir("A lenda ${c.lenda.tipo.classe}")
                c.girar(1)
            }
            c.andar(0.5f)
            c.escolher()
            for (i in 0 until 9) {
                conferir("O despertar ($i)")
                c.andar(Despertar.PRONTO / 9f)
            }
            conferir("O fim")
        }
    }
}
