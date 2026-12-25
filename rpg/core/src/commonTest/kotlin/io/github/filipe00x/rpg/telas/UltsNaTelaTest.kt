package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A ult na tela: toda ult se desenha do começo ao fim, a forma aparece no chão na carga e o nome some na hora. */
class UltsNaTelaTest {
    private val campo = MapaRegiao("Teste", "", Terreno.de((0 until 30).joinToString("\n") { ",".repeat(40) }), emptyList(), emptyList())
    private val x0 = 20 * TILE + TILE / 2f
    private val y0 = 15 * TILE + TILE / 2f

    private fun luta(arma: Arma): Batalha {
        val h = Lutador("Teste", 10, arma.tipo, vidaMax = 99999, magiaMax = 50, x = x0, y = y0, arma = arma)
        h.energia = Energia.MAXIMA
        h.invulneravel = 999f
        val monstros = listOf(40f to 0f, 30f to -30f, -40f to 10f, 70f to 20f).map { (gx, gy) ->
            Inimigo(Especie.BONECO, x0 + gx, y0 + gy * Aviso.ACHATAMENTO).also { it.vida = 1_000_000 }
        }
        return Batalha(campo, h, monstros, semente = 3, podeFugir = false)
    }

    private fun quietos(b: Batalha) {
        for (m in b.inimigos) m.recargas.fill(999f)
        b.heroi.faltaAtaque = 99f
    }

    /** Desenha tudo o que a ult tem num quadro, nas coordenadas do mapa, e devolve quantos pixels ela pintou. */
    private fun desenhar(t: UltsNaTela, b: Batalha, img: Imagem): Int {
        img.pixels.fill(0)
        val p = Pincel(img)
        val esquerda = (x0 - img.largura / 2).roundToInt()
        val topo = (y0 - img.altura / 2).roundToInt()
        t.escurecer(p, 0, 0, img.largura, img.altura, img.largura / 2, img.altura / 2)
        t.clarao(p, 0, 0, img.largura, img.altura, suave = false)
        p.deslocado(-esquerda, -topo) {
            t.chao(p)
            t.previa(p)
            t.atrasDoHeroi(p, b.heroi.x.roundToInt(), b.heroi.y.roundToInt())
            t.naFrenteDoHeroi(p, b.heroi.x.roundToInt(), b.heroi.y.roundToInt())
            for (m in b.inimigos) t.estados(p, m, m.x.roundToInt(), m.y.roundToInt(), 14)
            for (e in b.efeitos) t.efeito(p, e)
            t.porCima(p)
        }
        t.nome(p, img.largura / 2, 10, img.largura - 8, 2)
        return img.pixels.count { it != 0 }
    }

    @Test
    fun todaUltSeDesenhaDaCargaAteOFim() {
        val img = Imagem(260, 200)
        val semImpacto = mutableListOf<Arma>()
        for (arma in Arma.entries) {
            val b = luta(arma)
            val t = UltsNaTela(b) { 14 }
            repeat(30) {
                quietos(b)
                b.passo(Batalha.PASSO)
            }
            b.heroi.energia = Energia.MAXIMA
            quietos(b)
            b.passo(Batalha.PASSO, Comando(ult = true, alvo = b.inimigos.first()))
            assertTrue(b.ults.carregando, "$arma: a ult não carregou")
            // Na carga, a forma (ou, nos reforços, a luz no herói) aparece por cima do escuro.
            b.passo(Batalha.PASSO)
            b.passo(Batalha.PASSO)
            val escuro = Imagem(260, 200)
            t.escurecer(Pincel(escuro), 0, 0, escuro.largura, escuro.altura, 130, 100)
            desenhar(t, b, img)
            assertFalse(img.pixels.contentEquals(escuro.pixels), "$arma: na carga, nada apareceu por cima do escuro")
            assertTrue(t.nomeAparece(), "$arma: o nome não apareceu na carga")
            // Até 3 s depois de sair, um quadro a cada 3. Toda ult tem a hora do impacto (a forma se enche de luz),
            // menos a que some com o herói na fumaça.
            var n = 0
            var depois = 0f
            var impactou = false
            while (depois < 3f && n < 600) {
                quietos(b)
                b.passo(Batalha.PASSO)
                if (!b.ults.carregando) depois += Batalha.PASSO
                if (b.efeitos.any { it is ImpactoDaUlt }) impactou = true
                if (n++ % 3 == 0) desenhar(t, b, img)
            }
            assertFalse(b.ults.carregando, "$arma: a carga não acabou")
            if (!impactou) semImpacto += arma
            assertFalse(t.nomeAparece(), "$arma: o nome ficou na tela")
        }
        assertEquals(emptyList(), semImpacto, "Ults sem a hora do impacto")
    }

    @Test
    fun oNomeSomeLogoDepoisDeCancelarEFicaUmPoucoDepoisDeSair() {
        val b = luta(Arma.ESPADA_LONGA)
        val t = UltsNaTela(b) { 14 }
        quietos(b)
        b.passo(Batalha.PASSO, Comando(ult = true))
        assertTrue(t.nomeAparece())
        b.passo(Batalha.PASSO, Comando(cancelarUlt = true))
        assertFalse(b.ults.carregando)
        assertFalse(t.nomeAparece(), "Cancelada, a ult não mostra o nome")

        b.heroi.energia = Energia.MAXIMA
        quietos(b)
        b.passo(Batalha.PASSO, Comando(ult = true))
        b.passo(Batalha.PASSO, Comando(ult = true))
        assertFalse(b.ults.carregando, "O segundo toque solta na hora")
        assertTrue(t.nomeAparece(), "O nome fica um pouco depois de sair")
        var n = 0
        while (t.nomeAparece() && n++ < 120) {
            quietos(b)
            b.passo(Batalha.PASSO)
        }
        assertEquals(true, n * Batalha.PASSO in 0.3f..(UltsNaTela.NOME + 0.2f), "O nome ficou ${n * Batalha.PASSO} s")
    }

    @Test
    fun asCoresDaUltVemDoElementoOuDaClasse() {
        // As de fogo, fogo; o forcado, palha; as físicas puras, as cinco cores da classe.
        assertEquals(CoresDaUlt.FOGO.toList(), CoresDaUlt.daUlt(Arma.CAJADO_DE_BRASA, Habilidades.ultDa(Arma.CAJADO_DE_BRASA).elemento).toList())
        assertEquals(CoresDaUlt.PALHA.toList(), CoresDaUlt.daUlt(Arma.FORCADO, Habilidades.ultDa(Arma.FORCADO).elemento).toList())
        for (arma in Arma.entries) assertEquals(5, CoresDaUlt.daUlt(arma, Habilidades.ultDa(arma).elemento).size)
    }
}
