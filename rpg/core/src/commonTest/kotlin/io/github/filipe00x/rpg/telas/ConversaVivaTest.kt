package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Parte
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.jogo.Enredo
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.jogo.Passo
import io.github.filipe00x.rpg.jogo.lerAPagina
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** As conversas da história em cena: quem aparece, onde pisa, as páginas e o toque, em todos os tamanhos de tela. */
class ConversaVivaTest {
    private val relogio = Aparelho.relogio(480)
    private val aparelhos = listOf(
        relogio, Aparelho.relogio(438), Aparelho.relogio(396),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
    )
    private val conversas = Enredo.PASSOS.filterIsInstance<Passo.Conversa>()

    /** O jogo salvo na conversa [passo], já aberto nela. */
    private fun naConversa(ap: Aparelho, passo: String): Jogo {
        val p = Partida(Aparencia("Caio", TomDePele.MORENA, CorDoCabelo.RUIVO, RoupaInicial.LENHADOR, Genero.HEROI))
        // Sem o chefe do vale vencido, a partida salva na despedida volta para a manhã.
        val lugar = Enredo.PASSOS.indexOfFirst { it.id == passo }
        if (lugar >= Enredo.PASSOS.indexOfFirst { it.id == "partida" }) p.marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe
        p.passo = passo
        val j = Jogo(ap, p.salvar())
        var voltas = 0
        while (j.nomeDoModo == "titulo" && voltas++ < 200) {
            j.atualizar(PASSO)
            j.quadro()
            if (!j.tocarEm(Toque.Confirmar)) j.tocarEm(Toque.Opcao(0))
        }
        assertEquals("conversa:$passo", j.nomeDoModo)
        return j
    }

    private fun Jogo.andar(segundos: Float) = repeat((segundos / PASSO).toInt()) { atualizar(PASSO) }

    /** Toca para seguir: a primeira escolha, quando há uma. */
    private fun Jogo.seguir() {
        quadro()
        if (!tocarEm(Toque.Opcao(0))) tocarEm(Toque.Confirmar)
    }

    /** Joga a conversa até o fim; [emCadaPagina] roda com a página inteira na tela e todo mundo já no lugar. */
    private fun jogar(j: Jogo, passo: Passo.Conversa, emCadaPagina: (fala: Int) -> Unit) {
        val falas = Historia.cena(passo.cena).falas
        var paginas = 0
        while (j.nomeDoModo == "conversa:${passo.id}") {
            assertTrue(paginas++ < 80, "${passo.id} não acaba")
            j.lerAPagina()
            j.andar(1.2f)
            emCadaPagina(falas.indexOf(j.falaAgora))
            j.seguir()
        }
    }

    @Test
    fun todoMundoPisaEmChaoLivre() {
        val erros = mutableListOf<String>()
        for (c in conversas) {
            val j = naConversa(relogio, c.id)
            jogar(j, c) { fala ->
                val palco = j.cenaViva!!.palco
                for (e in palco.emCena + palco.heroi) {
                    if (e.voa || e.lembranca || e.andando || e.altura > 0f) continue
                    if (!palco.podePisar(e.x, e.y)) {
                        val dc = (e.x - palco.origemX) / TILE_PX
                        val dl = (e.y - palco.origemY) / TILE_PX
                        erros += "${c.id}, fala $fala: ${e.quem ?: "figurante"} pisa em chão fechado, a ($dc, $dl) do herói"
                    }
                }
            }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    /** Quem fala e está em cena aparece: dentro da tela, acima da caixa e fora do retrato. */
    @Test
    fun quemFalaAparece() {
        val erros = mutableListOf<String>()
        for (ap in aparelhos) for (c in conversas) {
            val j = naConversa(ap, c.id)
            jogar(j, c) { fala ->
                val viva = j.cenaViva!!
                val quem = viva.palco.falando
                if (quem == null || "${c.id}:$fala" in CAMERA_LONGE) return@jogar
                val (x, pes) = viva.naTela(quem)
                val y = pes - MEIO_DO_CORPO
                val onde = "${c.id}, fala $fala, em ${ap.nome}: ${quem.quem}"
                if (!quem.visivel) erros += "$onde fala sem estar em cena"
                if (y < 6 || y >= TelaDialogo.fimDaCena(ap)) erros += "$onde está em y = $y, fora da cena (até ${TelaDialogo.fimDaCena(ap)})"
                if (abs(x - ap.centroX) > ap.meiaLarguraVisivel(y.coerceIn(0, ap.altura - 1)) - 3) erros += "$onde está em x = $x, fora da tela"
                if (ap.redondo && viva.palco.mostraRetrato(ap) && quem !== viva.palco.heroi) {
                    val topo = TelaDialogo.yDoRetratoNoRelogio(ap)
                    val fim = topo + TelaDialogo.alturaDoRetratoNoRelogio(ap) + 6
                    if (abs(x - ap.centroX) < 23 && y in topo until fim) erros += "$onde está atrás do retrato, em ($x, $y)"
                }
            }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    @Test
    fun oPrimeiroToqueEscreveAPaginaEOSegundoPassaDela() {
        for (ap in listOf(relogio, aparelhos[3])) {
            val j = naConversa(ap, "treino.depois")
            // A passagem do título para a cena, e a caixa que se abre.
            var voltas = 0
            while (j.falaPorEscrever && voltas++ < 60) j.andar(0.1f)
            repeat(5) {
                assertFalse(j.falaPorEscrever, "as letras já começaram")
                assertFalse(j.paginaPronta, "página $it: ainda se escreve")
                j.quadro()
                j.tocarEm(Toque.Confirmar)
                assertTrue(j.paginaPronta, "página $it: o toque escreve o resto")
                val fala = j.falaAgora
                j.quadro()
                j.tocarEm(Toque.Confirmar)
                assertFalse(j.paginaPronta, "página $it: o toque seguinte passa dela")
                if (!ap.redondo) assertTrue(j.falaAgora !== fala, "no celular, cada fala do Piaro cabe numa página")
                j.andar(0.1f)
            }
        }
    }

    /** O cartão do capítulo e o nome da cena passam sozinhos, ou com um toque cada um. */
    @Test
    fun aAberturaPassaComUmToqueOuSozinha() {
        val j = naConversa(relogio, "acorda")
        val momentos = mutableListOf(j.cenaViva!!.momento)
        repeat(2) {
            j.andar(0.3f)
            assertTrue(j.falaPorEscrever)
            j.quadro()
            j.tocarEm(Toque.Confirmar)
            momentos += j.cenaViva!!.momento
        }
        assertEquals(listOf(CenaViva.Momento.CAPITULO, CenaViva.Momento.LUGAR, CenaViva.Momento.FALAS), momentos)
        j.andar(0.5f)
        assertFalse(j.falaPorEscrever, "as falas começam depois da abertura")

        val sozinho = naConversa(relogio, "acorda")
        sozinho.andar(12f)
        assertFalse(sozinho.falaPorEscrever, "a abertura passa sozinha em menos de 12 s")
    }

    /** O cartão do capítulo abre só a primeira conversa de cada parte. */
    @Test
    fun cadaCapituloAbreUmaVez() {
        val abrem = conversas.mapNotNull { c -> Enredo.capituloQueAbre(c)?.let { c.id to it } }
        assertEquals(listOf("acorda" to Parte.PROLOGO, "sussurros" to Parte.ATO_I), abrem.take(2))
        assertEquals(abrem.size, abrem.map { it.second }.toSet().size, "uma parte abriu duas vezes: $abrem")
    }

    /** As escolhas só valem com a pergunta inteira na tela, e um instante depois: quem toca para ler não escolhe sem querer. */
    @Test
    fun aEscolhaEsperaAPergunta() {
        val j = naConversa(relogio, "bencao")
        var voltas = 0
        while (j.falaAgora?.escolhas.isNullOrEmpty() && voltas++ < 60) {
            j.lerAPagina()
            j.seguir()
        }
        while (!j.esperandoEscolha && voltas++ < 120) {
            val fala = assertNotNull(j.falaAgora)
            // Toques seguidos, sem ler: terminam a página ou passam dela, mas não respondem.
            j.quadro()
            j.tocarEm(Toque.Opcao(1))
            j.tocarEm(Toque.Confirmar)
            assertTrue(j.falaAgora === fala, "um toque apressado respondeu a Deusa")
            assertFalse(j.falaDoDesvio)
            j.andar(0.12f)
        }
        assertTrue(j.esperandoEscolha)
        j.quadro()
        j.tocarEm(Toque.Opcao(1))
        assertTrue(j.falaDoDesvio, "agora sim, a recusa vale")
    }

    @Test
    fun osNomesDasCenasEOsCapitulosCabem() {
        val erros = mutableListOf<String>()
        val contadas = Enredo.PASSOS.filterIsInstance<Passo.Conversa>().map { it.cena }.toSet()
        val comAbertura = Historia.cenas.filter { it.id in contadas || (it.parte != Parte.CARTAS && it.parte != Parte.POVO) }
        for (ap in aparelhos) {
            for (cena in comAbertura) {
                val c = Chegada(cena.titulo, cena.lugar, "", CoresDoLugar.de(Regiao.VALE_DO_TRIGO))
                erros += c.problemas(ap).map { "${cena.id} em ${ap.nome}: $it" }
            }
            for (parte in Parte.entries) if (parte.abertura != null) erros += CartaoDeCapitulo(parte).problemas(ap)
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    /** As páginas não perdem palavra, são sempre o mínimo que a fala pede e quase nunca viram no meio de uma frase. */
    @Test
    fun asPaginasViramOndeAFraseAcaba() {
        val erros = mutableListOf<String>()
        var viradas = 0
        var emPausa = 0
        for (ap in aparelhos) {
            val largura = TelaDialogo.larguraDoTexto(ap)
            val cabem = TelaDialogo.linhasPorPagina(ap)
            for (cena in Historia.cenas) for (f in cena.falas) {
                val texto = Texto.montar(f.texto, "Caio", Genero.HEROI)
                val paginas = Paginas.de(texto, largura, cabem)
                val onde = "${cena.id} (${f.quem}) em ${ap.nome}"
                if (paginas.flatten().joinToString(" ") != texto) erros += "$onde: o texto mudou"
                val linhas = io.github.filipe00x.rpg.gfx.Fontes.normal.quebrar(texto, largura).size
                if (paginas.size > (linhas + cabem - 1) / cabem) erros += "$onde: ${paginas.size} páginas para $linhas linhas"
                if (paginas.any { it.size > cabem }) erros += "$onde: uma página tem linhas demais"
                for (p in paginas.dropLast(1)) {
                    viradas++
                    if (p.last().last() in ".!?…,;:") emPausa++
                }
            }
        }
        assertTrue(erros.isEmpty(), erros.distinct().take(30).joinToString("\n"))
        assertTrue(emPausa >= viradas * 0.85f, "só $emPausa das $viradas viradas de página caem numa pausa da frase")
    }

    /** Uma fala que chega sem ninguém em cena (a Crônica, a Deusa, o carvalho) não derruba a conversa. */
    @Test
    fun soFalaSemEstarEmCenaQuemNaoTemCorpoNoPalco() {
        val semCorpo = setOf(Personagem.NARRADOR, Personagem.PAIMON, Personagem.CARVALHA, Personagem.SUSSURRO)
        for (c in conversas) {
            val j = naConversa(relogio, c.id)
            jogar(j, c) { fala ->
                val quem = j.falaAgora!!.quem
                assertEquals(quem in semCorpo, j.cenaViva!!.palco.falando == null, "${c.id}, fala $fala: $quem")
            }
        }
    }

    private companion object {
        const val PASSO = 1f / 30f
        const val TILE_PX = 16f

        /** Dos pés ao meio do corpo de quem está em cena, em pixels. */
        const val MEIO_DO_CORPO = 12

        /** As falas em que a câmera vai mostrar outra coisa, e quem fala só se ouve: os vagalumes no trigal. */
        val CAMERA_LONGE = setOf("morro:7")
    }
}
