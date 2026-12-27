package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.combate.Dragao
import io.github.filipe00x.rpg.gfx.Cor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ArmasDosDragoesTest {
    private val marcadora = DesenhosDoHeroi.GEMA_MARCADORA.map { Cor.rgb(it) }.toSet()

    /** A pele e o cabelo são trocados depois que a arma é desenhada: a arma não pode usar essas cores. */
    private val daPeleEDoCabelo = (DesenhosDoHeroi.PELE_PADRAO + DesenhosDoHeroi.CABELO_PADRAO).map { Cor.rgb(it) }.toSet()

    /**
     * A bênção muda as cores, não a arma: os mesmos pixels cheios, no mesmo lugar, e a gema do tier
     * onde estava, com as cores marcadoras para o tier pintar depois.
     */
    @Test
    fun aArmaComODragaoTemAMesmaForma() {
        for (a in Arma.entries) {
            for (c in CorDoDragao.entries) {
                val antes = a.peca
                val depois = ArmasDosDragoes.transformar(antes, c)
                val nome = "${a.nome} com ${c.nome}"
                assertEquals(antes.x to antes.y, depois.x to depois.y, "$nome: a arma saiu do lugar")
                assertEquals(antes.sprite.largura to antes.sprite.altura, depois.sprite.largura to depois.sprite.altura, nome)
                var cheios = 0
                var mudaram = 0
                for (i in antes.sprite.pixels.indices) {
                    val p = antes.sprite.pixels[i]
                    val q = depois.sprite.pixels[i]
                    assertEquals(Cor.alfa(p) != 0, Cor.alfa(q) != 0, "$nome: a forma mudou")
                    if (Cor.alfa(p) == 0) continue
                    cheios++
                    if (p in marcadora) {
                        assertEquals(p, q, "$nome: a gema do tier mudou de cor")
                    } else {
                        if (p != q) mudaram++
                        assertTrue(q !in marcadora, "$nome: um pixel virou cor da gema")
                        assertTrue(q !in daPeleEDoCabelo, "$nome: um pixel virou cor da pele ou do cabelo")
                    }
                }
                assertTrue(mudaram * 2 > cheios, "$nome: só $mudaram de $cheios pixels mudaram de cor")
                assertEquals(antes.gema, depois.gema, "$nome: a gema saiu do lugar")
            }
        }
    }

    /** Cada dragão dá o seu visual: as quatro bênçãos deixam a mesma arma com cores diferentes. */
    @Test
    fun cadaDragaoDaOSeuVisual() {
        assertEquals(CorDoDragao.entries.toSet(), Dragao.entries.map { it.arma }.toSet())
        for (a in Arma.entries.filter { it.temTier }) {
            val versoes = CorDoDragao.entries.map { ArmasDosDragoes.transformar(a.peca, it).sprite.pixels.toList() }
            assertEquals(versoes.size, versoes.toSet().size, "${a.nome}: duas bênçãos deram a mesma arma")
        }
        for (c in CorDoDragao.entries) {
            val todas = (c.metal + c.acento + c.escama + c.aura).map { Cor.rgb(it) } + listOfNotNull(c.veio?.let { Cor.rgb(it) })
            for (cor in todas) {
                assertTrue(cor !in marcadora && cor !in daPeleEDoCabelo, "${c.nome}: ${(cor and 0xFFFFFF).toString(16)} já é de outra coisa")
            }
        }
    }

    /**
     * No desenho do herói, a arma com o dragão ganha o elemento em volta: partículas só no fundo vazio,
     * sem apagar nada do herói, e que mudam de lugar de uma fase para a outra.
     */
    @Test
    fun oElementoSobeEmVoltaDaArma() {
        val ap = Aparencia()
        for (a in Arma.entries.filter { it.temTier }) {
            val sem = Heroi.grande(ap, Equipamento(arma = Empunhada(a, Tier.T5)))
            for (c in CorDoDragao.entries) {
                val nome = "${a.nome} com ${c.nome}"
                val com = Heroi.grande(ap, Equipamento(arma = Empunhada(a, Tier.T5, c)))
                var particulas = 0
                for (i in sem.pixels.indices) {
                    val antes = Cor.alfa(sem.pixels[i]) != 0
                    val depois = Cor.alfa(com.pixels[i]) != 0
                    if (antes) assertTrue(depois, "$nome: a bênção apagou um pixel do herói")
                    if (!antes && depois) particulas++
                }
                assertTrue(particulas in 2..60, "$nome: $particulas pixels de partículas")
                val outraFase = Heroi.grande(ap, Equipamento(arma = Empunhada(a, Tier.T5, c)), fase = 1)
                assertNotEquals(com.pixels.toList(), outraFase.pixels.toList(), "$nome: as partículas não se mexem")
            }
        }
    }
}
