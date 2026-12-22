package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.jogo.Quadro
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.CenaDeMenu
import io.github.filipe00x.rpg.telas.ItemDaLista
import io.github.filipe00x.rpg.telas.Lendas
import io.github.filipe00x.rpg.telas.Resultado
import io.github.filipe00x.rpg.telas.TelaDaDerrota
import io.github.filipe00x.rpg.telas.TelaDaVitoria
import io.github.filipe00x.rpg.telas.TelaLista
import java.awt.image.BufferedImage
import java.io.File

/** Uma cena rodando: anda no tempo e mostra o quadro de agora. */
internal interface Filme {
    fun andar(segundos: Float)
    fun quadro(real: Boolean = false): Imagem
}

/** O jogo de verdade rodando. */
internal class FilmeDoJogo(private val j: Jogo) : Filme {
    override fun andar(segundos: Float) = j.atualizar(segundos)
    override fun quadro(real: Boolean) = junto(j.quadro(), j.ap, real)
}

/** Só a cena de um menu, com as opções dela, sem jogar até chegar nela. */
internal class FilmeDaCena(private val ap: Aparelho, private val lista: TelaLista, private val cena: CenaDeMenu) : Filme {
    private var t = 0f
    override fun andar(segundos: Float) { t += segundos }
    override fun quadro(real: Boolean) = Imagem(ap.largura, ap.altura).also {
        it.preencher(Paleta.PRETO)
        val p = Pincel(it)
        p.alvos = mutableListOf()
        cena.desenhar(p, lista, t)
    }
}

/**
 * Uma cena animada: [preparar] a leva até o começo, e os [instantes] (em segundos) são os quadros que contam a história
 * dela na folha. O filme vai do começo até [segundos].
 */
internal class CenaAnimada(val nome: String, val segundos: Float, val instantes: List<Float>, val preparar: (Aparelho, () -> Partida) -> Filme)

private val HEROINA = Aparencia("Lia", TomDePele.MORENA, CorDoCabelo.PRETO, genero = Genero.HEROINA, penteado = Penteado.LONGO)

private fun vitoria(ap: Aparelho, aparencia: Aparencia, eq: Equipamento, tipo: TipoDeArma, r: Resultado) =
    FilmeDaCena(ap, TelaLista("Vitória!", listOf(ItemDaLista("Continuar"))), TelaDaVitoria(ap, Heroi.grande(aparencia, eq), Lendas.da(tipo).cores, r))

internal val CENAS_ANIMADAS = listOf(
    CenaAnimada("titulo", 7f, listOf(0.25f, 0.6f, 0.9f, 1.08f, 1.2f, 1.36f, 1.5f, 1.66f, 1.76f, 2.0f, 2.3f, 3.0f, 3.46f, 5.5f)) { ap, partida ->
        FilmeDoJogo(Jogo(ap, partida().salvar()))
    },
    CenaAnimada("vitoria", 6f, listOf(0.1f, 0.3f, 0.42f, 0.55f, 0.75f, 1.0f, 1.3f, 1.5f, 1.8f, 2.2f, 3.2f, 5.4f)) { ap, partida ->
        val p = partida()
        vitoria(ap, p.aparencia, p.equipamento, TipoDeArma.ESPADA, Resultado(12, 0.22f, 12, 0.74f, 388, 105, 1250, perfeitas = 3, maiorGolpe = 412, segundos = 34))
    },
    CenaAnimada("nivel", 7f, listOf(0.5f, 1.0f, 1.2f, 1.44f, 1.5f, 1.56f, 1.64f, 1.8f, 2.0f, 2.4f, 3.4f, 5.6f)) { ap, _ ->
        vitoria(
            ap, HEROINA, Equipamento.completo(Conjunto.BOSQUE, Tier.T4, Arma.ARCO_ELFICO), TipoDeArma.ARCO,
            Resultado(134, 0.55f, 135, 0.18f, 12_840, 1_920, 23_480, perfeitas = 7, maiorGolpe = 12_340, segundos = 71,
                avisos = listOf("O teto de nível subiu para 200.", "Arqueiro: proficiência 6.")),
        )
    },
    CenaAnimada("derrota", 11f, listOf(0.1f, 0.4f, 0.8f, 1.2f, 1.6f, 2.6f, 3.8f, 4.8f, 6.0f, 7.0f)) { ap, partida ->
        val p = partida()
        val lista = TelaLista(
            "Você caiu", listOf(ItemDaLista("Tentar de novo"), ItemDaLista("Voltar para a cidade", descricao = "Descanse, compre e volte mais forte.")),
            texto = "Levanta. Isso ainda é treino.",
        )
        FilmeDaCena(ap, lista, TelaDaDerrota(ap, Heroi.grande(p.aparencia, p.equipamento)))
    },
    CenaAnimada("queda", 6f, listOf(0.6f, 1.0f, 1.3f, 1.6f, 2.0f, 2.5f, 3.5f, 5.0f)) { ap, _ ->
        val lista = TelaLista("Você caiu", listOf(ItemDaLista("Continuar")), texto = "Você acordou na estalagem.")
        FilmeDaCena(ap, lista, TelaDaDerrota(ap, Heroi.grande(HEROINA, Equipamento.completo(Conjunto.VANGUARDA, Tier.T3, Arma.LANCA_DRAGAO)), perda = 1_284))
    },
)

/**
 * As duas camadas de um quadro numa imagem só. Sem o mundo, é a própria tela lógica; com ele, a imagem fica do tamanho
 * do mundo, ou do tamanho real da tela quando [real].
 */
internal fun junto(q: Quadro, ap: Aparelho, real: Boolean = false): Imagem {
    val mundo = q.mundo ?: return Imagem(q.tela.largura, q.tela.altura).also { q.tela.pixels.copyInto(it.pixels) }
    val em = ap.escalaDoMundo
    val passo = if (real) 1 else em
    val img = Imagem(ap.larguraPx / passo, ap.alturaPx / passo)
    for (y in 0 until img.altura) for (x in 0 until img.largura) {
        val px = x * passo + passo / 2
        val py = y * passo + passo / 2
        val c = mundo[minOf(px / em, mundo.largura - 1), minOf(py / em, mundo.altura - 1)] or (0xFF shl 24)
        val ix = (px - ap.sobraX).floorDiv(ap.escala)
        val iy = (py - ap.sobraY).floorDiv(ap.escala)
        val u = if (ix in 0 until ap.largura && iy in 0 until ap.altura) q.tela[ix, iy] else 0
        img[x, y] = if (u ushr 24 == 0) c else Cor.sobre(c, u)
    }
    return img
}

/**
 * `run --args="cena pasta nome… [relogio] [relogio-pequeno] [celular] [celular-baixo] [filme] [tempo]"`: a folha de cada
 * cena pedida (sem nenhuma, de todas), nos aparelhos pedidos (sem nenhum, no relógio e no celular). Com `filme`, grava
 * também o GIF; com `tempo`, mede quanto custa um quadro.
 */
internal fun gerarCenas(destino: File, partida: () -> Partida, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val aparelhos = listOf(
        "relogio" to Aparelho.relogio(480), "celular" to Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        "relogio-pequeno" to Aparelho.relogio(396), "celular-baixo" to Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
    )
    val escolhidos = aparelhos.filter { it.first in pedidos }.ifEmpty { aparelhos.take(2) }
    val cenas = CENAS_ANIMADAS.filter { it.nome in pedidos }.ifEmpty { CENAS_ANIMADAS }
    for (cena in cenas) for ((aparelho, ap) in escolhidos) {
        val nome = "${cena.nome}-$aparelho"
        var f = cena.preparar(ap, partida)
        var t = 0f
        val quadros = cena.instantes.map { ate ->
            while (t + PASSO <= ate + 0.001f) {
                f.andar(PASSO)
                t += PASSO
            }
            f.quadro()
        }
        val grande = quadros[0].largura > 200
        val fator = if (ap.redondo && !grande) 2 else 1
        salvar(folhaDeQuadros(quadros, fator, if (ap.redondo) 5 else 7, ap.redondo), File(destino, "cena-$nome.png"))
        if ("filme" in pedidos) {
            f = cena.preparar(ap, partida)
            val filme = List((cena.segundos * 15).toInt()) {
                repeat(2) { f.andar(PASSO) }
                f.quadro(real = ap.redondo)
            }
            gravarFilme(filme, if (filme[0].largura > 220) 1 else 2, ap.redondo, 15, File(destino, "cena-$nome.gif"))
        }
        if ("tempo" in pedidos) {
            f = cena.preparar(ap, partida)
            repeat(120) { f.andar(PASSO); f.quadro() }
            val antes = System.nanoTime()
            repeat(120) { f.andar(PASSO); f.quadro() }
            println("  $nome: %.1f ms por quadro".format((System.nanoTime() - antes) / 1_000_000f / 120))
        }
    }
}

private const val PASSO = 1f / 30f
