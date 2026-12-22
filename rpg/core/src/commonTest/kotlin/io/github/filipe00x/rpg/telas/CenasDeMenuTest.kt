package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Alvo
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** As cenas animadas dos menus: a abertura do jogo, a vitória (com e sem nível novo) e a derrota. */
class CenasDeMenuTest {
    private val aparelhos = listOf(
        Aparelho.relogio(480), Aparelho.relogio(438), Aparelho.relogio(396),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
        Aparelho.celular(1080, 2640, barraDeStatusPx = 63, barraDeGestosPx = 48),
    )

    private val simples = Heroi.grande(Aparencia("Teste"), Equipamento.INICIAL)
    private val lendario = Heroi.grande(Aparencia("Teste"), Equipamento.completo(Conjunto.DRAGONARIO, Tier.T8, Arma.LANCA_DRAGAO))

    private class Caso(val nome: String, val lista: TelaLista, val cena: CenaDeMenu)

    private val avisoComprido = "Nível 455 é o teto de Refúgio de Aeloria: vença Capitão Lodo Encharcado para subir mais."
    private val continuar = TelaLista("Vitória!", listOf(ItemDaLista("Continuar")))

    private fun resultados() = listOf(
        "sem nível" to Resultado(1, 0f, 1, 0.4f, 12, 5, 5),
        "um nível" to Resultado(9, 0.9f, 10, 0.1f, 300, 40, 900, perfeitas = 2, maiorGolpe = 91, segundos = 20),
        "cinco níveis" to Resultado(995, 0.3f, 1000, 0f, 1_234_567, 987_654, 9_876_543, perfeitas = 123, maiorGolpe = 1_234_567, segundos = 1234,
            avisos = listOf("O teto de nível subiu para 1000.", "Mago Elemental: proficiência 100.")),
        "barra que fecha na conta" to Resultado(20, 0f, 21, 0f, 100, 10, 10),
        "no teto" to Resultado(30, 0.99f, 30, 0.99f, 500, 60, 70, noTeto = true, avisos = listOf(avisoComprido, "A Akari cura 12.345 de vida.")),
    )

    private fun casos(ap: Aparelho): List<Caso> = buildList {
        val titulo = TelaLista(
            "Crônica dos Selos",
            listOf(
                ItemDaLista("Continuar", Interface.SETA_DIREITA, "NV 1000", if (ap.redondo) "Refúgio de Aeloria" else "Wwwwwwwwwwww, Refúgio de Aeloria."),
                ItemDaLista("Novo jogo", Interface.CASA, descricao = if (ap.redondo) "Do começo" else "Desde o começo, em Vila Aurora."),
            ),
        )
        add(Caso("título", titulo, TelaDoTitulo(ap, simples)))
        add(Caso("título no fim", titulo, TelaDoTitulo(ap, lendario, quebrados = 12)))
        for ((nome, r) in resultados()) for ((i, heroi) in listOf(simples, lendario).withIndex()) {
            add(Caso("vitória $nome $i", continuar, TelaDaVitoria(ap, heroi, Lendas.TODAS[i].cores, r)))
        }
        val historia = TelaLista(
            "Você caiu", listOf(ItemDaLista("Tentar de novo", Interface.SETA_DIREITA), ItemDaLista("Voltar para a cidade", Interface.CASA, descricao = "Descanse, compre e volte mais forte.")),
            texto = "Levanta. Isso ainda é treino.",
        )
        add(Caso("derrota da história", historia, TelaDaDerrota(ap, simples)))
        for (onde in listOf("na estalagem", "perto da fogueira")) {
            val lista = TelaLista("Você caiu", listOf(ItemDaLista("Continuar", Interface.SETA_DIREITA)), texto = "Você acordou $onde.")
            add(Caso("derrota $onde", lista, TelaDaDerrota(ap, lendario, perda = 123_456)))
        }
    }

    private fun desenhar(ap: Aparelho, c: Caso, t: Float): Pair<Imagem, List<Alvo>> {
        val img = Imagem(ap.largura, ap.altura)
        val p = Pincel(img)
        val alvos = mutableListOf<Alvo>()
        p.alvos = alvos
        c.cena.desenhar(p, c.lista, t)
        return img to alvos
    }

    /** Cada cena preenche a tela inteira, nunca fica parada e mostra as opções, dentro da tela, quando fica pronta. */
    @Test
    fun asCenasEnchemATelaSeMexemEMostramAsOpcoes() {
        for (ap in aparelhos) for (c in casos(ap)) {
            val onde = "${ap.nome}, ${c.nome}"
            var anterior: IntArray? = null
            val tempos = listOf(0f, c.cena.pronta * 0.3f, c.cena.pronta * 0.6f, c.cena.pronta + 0.01f, c.cena.pronta + 0.5f, c.cena.fim, c.cena.fim + 1.7f, c.cena.fim + 60f)
            for (t in tempos.sorted()) {
                val (img, alvos) = desenhar(ap, c, t)
                val vazio = img.pixels.indexOfFirst { it ushr 24 != 0xFF }
                assertTrue(vazio < 0, "$onde: sobrou o pixel ${vazio % ap.largura}, ${vazio / ap.largura} vazio em $t s")
                assertFalse(anterior.contentEquals(img.pixels), "$onde: a cena parou em $t s")
                anterior = img.pixels.copyOf()
                val opcoes = alvos.filter { it.chave == Toque.Confirmar || it.chave is Toque.Opcao }
                if (t < c.cena.pronta) {
                    assertTrue(alvos.isEmpty(), "$onde: aceitou um toque em $t s, no meio da entrada")
                } else {
                    assertTrue(opcoes.isNotEmpty(), "$onde: sem opções em $t s")
                    if (!ap.redondo && c.lista.itens.size > 1) assertEquals(c.lista.itens.size, opcoes.size, onde)
                    for (a in opcoes) {
                        assertTrue(a.x >= 0 && a.y >= 0 && a.x + a.largura <= ap.largura && a.y + a.altura <= ap.altura, "$onde: $a sai da tela")
                        if (ap.redondo) assertTrue(a.x + 4 >= ap.centroX - ap.meiaLarguraNaFaixa(a.y, a.y + a.altura - 1), "$onde: a placa sai do círculo")
                    }
                }
            }
        }
    }

    @Test
    fun osTextosCabemEmTodasAsTelas() {
        val problemas = aparelhos.flatMap { ap -> casos(ap).flatMap { c -> c.cena.problemas(c.lista).map { "${ap.nome}, ${c.nome}: $it" } } }
        assertTrue(problemas.isEmpty(), problemas.joinToString("\n"))
    }

    /** A vitória não prende ninguém: o botão aparece em menos de um segundo, e a contagem inteira acaba logo. */
    @Test
    fun aVitoriaContaDepressa() {
        for ((nome, r) in resultados()) {
            val cena = TelaDaVitoria(aparelhos[0], simples, Lendas.da(TipoDeArma.ARCO).cores, r)
            assertTrue(cena.pronta < 1f, nome)
            assertTrue(cena.fim in 2f..4f, "$nome: ${cena.fim} s")
        }
    }

    /** O eclipse do título acompanha a história: a coroa muda de cor conforme os selos caem. */
    @Test
    fun osSelosQuebradosMudamOTitulo() {
        val ap = aparelhos[0]
        val lista = TelaLista("Crônica dos Selos", listOf(ItemDaLista("Continuar")))
        val quadros = listOf(0, 1, 4, 9, 12).map { n -> desenhar(ap, Caso("$n", lista, TelaDoTitulo(ap, simples, n)), 4f).first.pixels }
        for (i in 1 until quadros.size) assertFalse(quadros[i - 1].contentEquals(quadros[i]), "O selo $i não mudou nada")
    }
}
