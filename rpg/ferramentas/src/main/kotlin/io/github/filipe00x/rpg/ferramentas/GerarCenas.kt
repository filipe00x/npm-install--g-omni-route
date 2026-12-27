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
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.Bando
import io.github.filipe00x.rpg.jogo.BandoNoMapa
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Companheiro
import io.github.filipe00x.rpg.jogo.Enredo
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.jogo.Passo
import io.github.filipe00x.rpg.jogo.Quadro
import io.github.filipe00x.rpg.mundo.BosqueDosSussurros
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.CenaDeMenu
import io.github.filipe00x.rpg.telas.ItemDaLista
import io.github.filipe00x.rpg.telas.Lendas
import io.github.filipe00x.rpg.telas.Resultado
import io.github.filipe00x.rpg.telas.TelaDaDerrota
import io.github.filipe00x.rpg.telas.TelaDaVitoria
import io.github.filipe00x.rpg.telas.TelaLista
import io.github.filipe00x.rpg.telas.Toque
import java.awt.image.BufferedImage
import java.io.File

/** Uma cena rodando: anda no tempo e mostra o quadro de agora. */
internal interface Filme {
    fun andar(segundos: Float)
    fun quadro(real: Boolean = false): Imagem

    /** O jogo de verdade que está rodando, quando a cena é dele. */
    val jogo: Jogo? get() = null
}

/** O jogo de verdade rodando; o [roteiro] diz o que o jogador faz, e em que segundo. */
internal class FilmeDoJogo(private val j: Jogo, private vararg val roteiro: Pair<Float, Jogo.() -> Unit>) : Filme {
    override val jogo get() = j
    private var t = 0f
    private var feitos = 0

    override fun andar(segundos: Float) {
        // O jogo de verdade desenha a cada passo: a passagem de tela usa o último quadro.
        j.quadro()
        t += segundos
        while (feitos < roteiro.size && roteiro[feitos].first <= t) j.apply(roteiro[feitos++].second)
        j.atualizar(segundos)
    }

    override fun quadro(real: Boolean) = junto(j.quadro(), j.ap, real)
}

/** O jogo já no mapa, com o herói em ([coluna], [linha]) do mapa [id], sem bandos por perto. */
internal fun noMapa(ap: Aparelho, p: Partida, id: String, coluna: Int, linha: Int, espera: Float = 4f): Jogo {
    val j = Jogo(ap, p.apply { levarPara(id, coluna, linha) }.salvar())
    var t = 0f
    while (j.nomeDoModo != "mapa" && t < 6f) {
        j.atualizar(PASSO)
        j.quadro()
        t += PASSO
        if (j.nomeDoModo == "titulo" && !j.tocarEm(Toque.Confirmar)) j.tocarEm(Toque.Opcao(0))
    }
    check(j.nomeDoModo == "mapa") { "O jogo não chegou no mapa: ${j.nomeDoModo}" }
    j.exploracaoAgora?.bandos?.clear()
    t = 0f
    while (t < espera) {
        j.atualizar(PASSO)
        t += PASSO
    }
    return j
}

/** Um bando do mapa ao lado do herói, já de olho nele. */
private fun Jogo.porBando(id: String, bandos: List<Bando>, dc: Int, dl: Int) {
    val ex = exploracaoAgora ?: return
    ex.bandos += BandoNoMapa(bandos.first { it.id == id }, 5, ex.heroi.coluna + dc, ex.heroi.linha + dl, 1)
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

/** Segundos até o nome do lugar sair da tela. */
private const val SEM_LETREIRO = 7f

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
    CenaAnimada("chegada", 8f, listOf(0.1f, 0.3f, 0.45f, 0.6f, 0.75f, 0.9f, 1.1f, 1.3f, 1.6f, 1.9f, 2.4f, 3.2f, 5.0f, 6.2f)) { ap, partida ->
        // Do título ao Bosque, na primeira vez que o herói pisa nele.
        val j = Jogo(ap, partida().apply { passo = "fim"; nivel = 32; BosqueDosSussurros.DO_VALE.let { (c, l) -> levarPara(BosqueDosSussurros.ID, c, l) } }.salvar())
        repeat(100) { j.atualizar(PASSO) }
        FilmeDoJogo(j, 0.05f to { if (!tocarEm(Toque.Confirmar)) tocarEm(Toque.Opcao(0)) })
    },
    CenaAnimada("emboscada", 5f, listOf(0.3f, 0.9f, 1.1f, 1.3f, 1.5f, 1.6f, 1.66f, 1.72f, 1.8f, 1.9f, 2.0f, 2.1f, 2.3f, 2.5f, 2.7f, 2.8f, 2.9f, 3.1f)) { ap, partida ->
        val j = noMapa(ap, partida(), ValeDoTrigo.ID, 20, 22)
        FilmeDoJogo(j, 0.1f to { porBando("javalis", Bandos.DO_VALE, -3, 0) })
    },
    CenaAnimada("missao", 6f, listOf(0.1f, 0.2f, 0.3f, 0.36f, 0.42f, 0.5f, 0.7f, 1.2f, 2.3f, 2.5f, 3.2f, 3.36f, 3.5f, 3.7f, 4.4f, 5.4f)) { ap, partida ->
        // O pedido do Yuto, aceito, e depois a entrega ao Seu Inaba.
        val j = noMapa(ap, partida(), ValeDoTrigo.ID, 12, 8)
        j.falarCom(Personagem.YUTO)
        j.lerTudo()
        FilmeDoJogo(
            j,
            0.05f to { tocarEm(Toque.Opcao(0)) },
            2.7f to { falarCom(Personagem.INABA); lerTudo() },
        )
    },
    CenaAnimada("toca", 4f, listOf(0.1f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f, 1.1f, 1.3f, 1.6f, 2.2f, 3.4f)) { ap, partida ->
        val p = partida()
        val saida = ValeDoTrigo.mapa.pontos.first { it.destino == TocaDasBrasas.ID }
        val j = noMapa(ap, p, ValeDoTrigo.ID, saida.pisoColuna, saida.pisoLinha + 1)
        FilmeDoJogo(j, 0.05f to { irAoPonto(saida.id) })
    },
    CenaAnimada("bau", 6f, listOf(0.5f, 0.75f, 0.95f, 1.0f, 1.06f, 1.14f, 1.24f, 1.36f, 1.5f, 1.66f, 1.8f, 2.0f, 2.4f, 3.4f, 4.6f, 4.75f)) { ap, partida ->
        // O baú do celeiro: treme, salta, e o achado fica na mão do herói.
        val j = noMapa(ap, partida(), ValeDoTrigo.ID, 39, 4, espera = SEM_LETREIRO)
        FilmeDoJogo(j, 0.05f to { irAoPonto("bau.celeiro") }, 4.0f to { lerTudo() })
    },
    CenaAnimada("bau-toca", 5f, listOf(0.3f, 0.6f, 0.8f, 0.86f, 0.94f, 1.04f, 1.2f, 1.4f, 1.6f, 2.0f)) { ap, partida ->
        val j = noMapa(ap, partida(), TocaDasBrasas.ID, 24, 20)
        FilmeDoJogo(j, 0.05f to { irAoPonto("bau.toca") })
    },
    CenaAnimada("passeio", 14f, listOf(0.3f, 0.9f, 1.5f, 2.1f, 2.7f, 3.3f, 3.9f, 4.5f, 5.1f, 5.7f, 6.3f, 7.0f, 8.0f, 9.0f, 11.0f)) { ap, partida ->
        // Com os quatro companheiros atrás, pela estrada e para dentro do trigal.
        val j = noMapa(ap, partida().apply { companheiros += Companheiro.entries }, ValeDoTrigo.ID, 11, 13, espera = SEM_LETREIRO)
        FilmeDoJogo(j, 0.3f to { exploracaoAgora!!.andarAte(16, 16) }, 3.2f to { exploracaoAgora!!.andarAte(17, 21) }, 6.0f to { exploracaoAgora!!.andarAte(20, 20) })
    },
    CenaAnimada("lagoa", 12f, List(15) { 0.8f * (it + 1) }) { ap, partida ->
        FilmeDoJogo(noMapa(ap, partida(), ValeDoTrigo.ID, 17, 12, espera = SEM_LETREIRO))
    },
    CenaAnimada("vau", 7f, List(10) { 0.45f * (it + 1) }) { ap, partida ->
        // O herói atravessa a beira da lagoa, com a Akari atrás.
        val j = noMapa(ap, partida().apply { companheiros += Companheiro.AKARI }, ValeDoTrigo.ID, 13, 9, espera = SEM_LETREIRO)
        FilmeDoJogo(j, 0.1f to { exploracaoAgora!!.andarAte(14, 9) }, 0.6f to { exploracaoAgora!!.andarAte(15, 8) }, 1.4f to { exploracaoAgora!!.andarAte(18, 8) })
    },
    CenaAnimada("fogueira", 8f, List(10) { 0.5f * (it + 1) }) { ap, partida ->
        val p = partida().apply { passo = "fim"; nivel = 40; companheiros += Companheiro.AKARI }
        FilmeDoJogo(noMapa(ap, p, BosqueDosSussurros.ID, 33, 20, espera = SEM_LETREIRO))
    },
    CenaAnimada("chefe", 6f, listOf(0.1f, 0.3f, 0.5f, 0.54f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f, 1.15f, 1.3f, 1.38f, 1.44f, 1.5f, 1.6f, 1.8f, 2.3f, 2.9f, 3.1f, 3.6f)) { ap, partida ->
        // O Fagulho, na câmara dele: "Lutar", o clarão, os cacos e o nome.
        val j = noMapa(ap, partida().apply { nivel = 28 }, TocaDasBrasas.ID, 15, 14, espera = 0f)
        val m = Missoes.missao("vale.toca")!!
        j.exploracaoAgora!!.porHeroi(m.coluna.toInt(), m.linha.toInt())
        j.lerTudo()
        FilmeDoJogo(j, 0.05f to { tocarEm(Toque.Opcao(0)) })
    },
    CenaAnimada("ataque", 3f, listOf(0.05f, 0.15f, 0.25f, 0.35f, 0.45f, 0.55f, 0.65f, 0.75f, 0.85f, 0.95f, 1.05f, 1.5f)) { ap, partida ->
        // O morro ao entardecer pega fogo: o ataque a Vila Aurora.
        val i = Enredo.PASSOS.indexOfFirst { it.id == "ataque" }
        val j = Jogo(ap, partida().apply { this.passo = Enredo.PASSOS[i - 1].id }.salvar())
        repeat(100) { j.atualizar(PASSO) }
        if (!j.tocarEm(Toque.Confirmar)) j.tocarEm(Toque.Opcao(0))
        var voltas = 0
        while (voltas++ < 120 && !j.naUltimaFala) {
            j.esperarAPagina(0.5f)
            j.quadro()
            if (!j.naUltimaFala) j.tocarEm(Toque.Confirmar)
        }
        FilmeDoJogo(j, 0.05f to { tocarEm(Toque.Confirmar) })
    },
    CenaAnimada("queda", 6f, listOf(0.6f, 1.0f, 1.3f, 1.6f, 2.0f, 2.5f, 3.5f, 5.0f)) { ap, _ ->
        val lista = TelaLista("Você caiu", listOf(ItemDaLista("Continuar")), texto = "Você acordou na estalagem.")
        FilmeDaCena(ap, lista, TelaDaDerrota(ap, Heroi.grande(HEROINA, Equipamento.completo(Conjunto.VANGUARDA, Tier.T3, Arma.LANCA_DRAGAO)), perda = 1_284))
    },
)

/** Com `inteiro`, cada quadro sai no tamanho da tela de verdade, pixel por pixel. */
private var INTEIRO = false

/**
 * As duas camadas de um quadro numa imagem só. Sem o mundo, é a própria tela lógica; com ele, a imagem fica do tamanho
 * do mapa ou, quando [real], do tamanho real da tela (no celular, metade dele).
 */
internal fun junto(q: Quadro, ap: Aparelho, real: Boolean = false): Imagem {
    if (q.mundo == null) return Imagem(q.tela.largura, q.tela.altura).also { q.tela.pixels.copyInto(it.pixels) }
    // Numa conversa, o mundo e a interface têm pixels do mesmo tamanho.
    val passo = if (INTEIRO) 1 else if (real) (if (ap.redondo) 1 else 2) else if (q.escalaDoMundo == ap.escala) ap.escala else ap.escalaDoMundo
    val img = Imagem(ap.larguraPx / passo, ap.alturaPx / passo)
    for (y in 0 until img.altura) for (x in 0 until img.largura) img[x, y] = q.cor(ap, x * passo + passo / 2, y * passo + passo / 2)
    return img
}

/**
 * `run --args="cena pasta nome… [relogio] [relogio-pequeno] [celular] [celular-baixo] [filme] [quadros] [tempo] [inteiro]"`: a folha de cada
 * cena pedida (sem nenhuma, de todas), nos aparelhos pedidos (sem nenhum, no relógio e no celular). Com `filme`, grava
 * também o GIF; com `tempo`, mede quanto custa um quadro.
 */
internal fun gerarCenas(destino: File, partida: () -> Partida, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val aparelhos = listOf(
        "relogio" to Aparelho.relogio(480), "celular" to Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        "relogio-pequeno" to Aparelho.relogio(396), "celular-baixo" to Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
    )
    val escolhidos = aparelhos.filter { it.first in pedidos }.ifEmpty { aparelhos.take(2) }
    // `arma:ESPADA_LONGA`: uma luta com ela, dos golpes à ult.
    val armas = pedidos.filter { it.startsWith("arma:") }.map { lutaCom(Arma.valueOf(it.substringAfter(':'))) }
    // `missao:bosque.lobos`: a chegada ao lugar da missão e a luta dela; `bando:bosque.lobos`: um bando do mapa.
    val missoes = pedidos.filter { it.startsWith("missao:") }.map { chegadaDaMissao(it.substringAfter(':')) }
    val bandos = pedidos.filter { it.startsWith("bando:") }.map { encontroComBando(it.substringAfter(':')) }
    val cenas = (CENAS_ANIMADAS.filter { it.nome in pedidos } + armas + missoes + bandos).ifEmpty { CENAS_ANIMADAS }
    for (cena in cenas) for ((aparelho, ap) in escolhidos) {
        val nome = "${cena.nome}-$aparelho"
        var f = cena.preparar(ap, partida)
        var t = 0f
        val quadros = cena.instantes.mapIndexed { i, ate ->
            while (t + PASSO <= ate + 0.001f) {
                f.andar(PASSO)
                t += PASSO
            }
            if ("inteiro" in pedidos) {
                INTEIRO = true
                salvar(folhaDeQuadros(listOf(f.quadro(real = true)), 1, 1, false), File(destino, "inteiro-$nome-$i.png"))
                INTEIRO = false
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
                f.quadro(real = true)
            }
            gravarFilme(filme, if (filme[0].largura > 220) 1 else 2, ap.redondo, 15, File(destino, "cena-$nome.gif"))
        }
        if ("quadros" in pedidos) {
            // Os quadros soltos, 30 por segundo e com todas as cores, para montar um filme fora daqui.
            f = cena.preparar(ap, partida)
            val pasta = File(destino, "quadros-$nome").apply { deleteRecursively(); mkdirs() }
            repeat((cena.segundos * 30).toInt()) { i ->
                f.andar(PASSO)
                salvar(folhaDeQuadros(listOf(f.quadro(real = true)), 1, 1, false), File(pasta, "%03d.png".format(i)))
            }
        }
        if ("tempo" in pedidos) {
            // A cena inteira, depois de aquecer: o tempo médio de um quadro, o dos piores e em que segundo eles estão.
            // Com o jogo de verdade, só o desenho dele, sem as contas do robô nem as desta ferramenta.
            val total = (cena.segundos * 30).toInt()
            var tempos = emptyList<Float>()
            repeat(3) {
                f = cena.preparar(ap, partida)
                tempos = List(total) {
                    val jogo = f.jogo
                    if (jogo != null) f.andar(PASSO)
                    val antes = System.nanoTime()
                    if (jogo != null) jogo.quadro() else {
                        f.andar(PASSO)
                        f.quadro()
                    }
                    (System.nanoTime() - antes) / 1_000_000f
                }
            }
            val piores = tempos.withIndex().sortedByDescending { it.value }.take(total / 20)
            println("  %s: %.1f ms por quadro; os piores, %.1f ms, em %s".format(nome, tempos.average(), piores.map { it.value }.average(),
                piores.map { it.index / 30f }.sorted().take(8).joinToString(" ") { "%.2f".format(it) }))
        }
    }
}

/** Passa as falas do mapa até a pergunta, ou até o fim delas. */
private fun Jogo.lerTudo() {
    var t = 0f
    while (falaNoMapa == null && t < 8f) {
        atualizar(PASSO)
        t += PASSO
    }
    var voltas = 0
    while (falaNoMapa != null && !perguntaNoMapa && voltas++ < 60) {
        esperarAPagina()
        if (perguntaNoMapa) break
        quadro()
        tocarEm(Toque.Confirmar)
        repeat(4) { atualizar(PASSO) }
    }
}

private const val PASSO = 1f / 30f
