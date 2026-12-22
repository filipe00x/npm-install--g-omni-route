package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** As passagens de tela, o anúncio dos lugares e o carimbo das missões, em todos os tamanhos de tela. */
class PassagemTest {
    private val aparelhos = listOf(
        Aparelho.relogio(480), Aparelho.relogio(438), Aparelho.relogio(396),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
    )

    private val velha = Cor.rgb(0x204060)
    private val nova = Cor.rgb(0xD0E0F0)

    private fun quadro(ap: Aparelho, passagem: Passagem): Imagem {
        val img = Imagem(ap.largura, ap.altura)
        img.preencher(nova)
        passagem.desenhar(Pincel(img))
        return img
    }

    private fun Imagem.parte(cor: Int) = pixels.count { it == cor }.toFloat() / pixels.size

    /** A tela de antes cobre tudo no começo, vai embora inteira no fim e nunca volta. */
    @Test
    fun aTelaDeAntesVaiEmboraInteira() {
        for (ap in aparelhos) for (tipo in TipoDePassagem.entries) for (titulo in listOf("", "Barão de Ferrugem")) {
            val foto = Imagem(ap.largura, ap.altura).also { it.preencher(velha) }
            val passagem = Passagem(tipo, foto, CoresDoLugar.de(Regiao.ESTRADA_REAL), titulo, if (titulo.isEmpty()) "" else "Nível 135 · 6 monstros")
            val onde = "$tipo \"$titulo\" em ${ap.nome}"
            assertTrue(quadro(ap, passagem).parte(nova) < 0.05f, "$onde: a tela nova apareceu cedo demais")
            assertTrue(passagem.segurando, onde)
            var segundos = 0f
            while (!passagem.acabou && segundos < 6f) {
                quadro(ap, passagem)
                passagem.andar(PASSO)
                segundos += PASSO
            }
            assertTrue(passagem.acabou, "$onde: não acabou")
            assertTrue(segundos < 3.2f, "$onde: demorou $segundos s")
            assertEquals(1f, quadro(ap, passagem).parte(nova), "$onde: sobrou alguma coisa na tela")
        }
    }

    /** No fim de cada passagem, a tela nova já está quase toda à vista: nada some de repente. */
    @Test
    fun aTelaNovaApareceAosPoucos() {
        for (ap in aparelhos) for (tipo in TipoDePassagem.entries) {
            val foto = Imagem(ap.largura, ap.altura).also { it.preencher(velha) }
            val passagem = Passagem(tipo, foto, CoresDoLugar.de(Regiao.LAGOS_DE_NEVOA))
            var ultimo = quadro(ap, passagem)
            while (!passagem.acabou) {
                ultimo = quadro(ap, passagem)
                passagem.andar(PASSO)
            }
            assertTrue(ultimo.parte(nova) > 0.8f, "$tipo em ${ap.nome}: no último quadro só ${ultimo.parte(nova)} da tela nova aparece")
        }
    }

    /** Um toque não espera a passagem acabar. */
    @Test
    fun oToqueSoltaATelaNova() {
        for (tipo in TipoDePassagem.entries) {
            val passagem = Passagem(tipo, Imagem(160, 160), CoresDoLugar.de(Regiao.VALE_DO_TRIGO), "Fagulho")
            assertTrue(passagem.segurando)
            passagem.soltar()
            assertFalse(passagem.segurando, "$tipo ainda segura a tela")
        }
    }

    @Test
    fun osNomesDosLugaresCabem() {
        val erros = mutableListOf<String>()
        for (ap in aparelhos) {
            for (r in Mapas.TODOS) {
                val c = Chegada(r.mapa.nome, r.mapa.niveis, r.regiao.frase, CoresDoLugar.de(r.regiao))
                erros += c.problemas(ap).map { "${r.id} em ${ap.nome}: $it" }
            }
            // As regiões que ainda não têm mapa também já têm nome e frase.
            for (r in Regiao.entries) {
                val c = Chegada(r.nome, r.faixa, r.frase, CoresDoLugar.de(r))
                erros += c.problemas(ap).map { "${r.nome} em ${ap.nome}: $it" }
            }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    @Test
    fun osNomesDosChefesCabem() {
        val erros = mutableListOf<String>()
        for (ap in aparelhos) for (r in Regiao.entries) {
            val (nome, _) = r.nomeDoChefe
            val foto = Imagem(ap.largura, ap.altura).also { it.preencher(velha) }
            erros += Passagem(TipoDePassagem.ESTILHACO, foto, CoresDoLugar.de(r), nome, "nível ${r.teto}").problemas(ap).map { "${r.nome} em ${ap.nome}: $it" }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    @Test
    fun osNomesDasMissoesCabemNoCarimbo() {
        val erros = mutableListOf<String>()
        for (ap in aparelhos) for (r in Regiao.entries) for (m in Missoes.da(r)) {
            erros += Carimbo(cumprida = true, m.nome, m.presente.ouro, m.presente.pocoes).problemas(ap).map { "${m.id} em ${ap.nome}: $it" }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    private companion object {
        const val PASSO = 1f / 30f
    }
}
