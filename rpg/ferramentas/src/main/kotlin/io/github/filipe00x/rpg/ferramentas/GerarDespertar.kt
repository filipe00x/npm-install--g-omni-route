package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Despertar
import io.github.filipe00x.rpg.telas.TelaDoDespertar
import java.awt.image.BufferedImage
import java.io.File

/** A cena da escolha da classe rodando fora do jogo, para os prints e para o GIF. */
internal class FilmeDoDespertar(val ap: Aparelho, aparencia: Aparencia) {
    val cena = Despertar(aparencia, Equipamento.INICIAL)
    private val tela = TelaDoDespertar(ap, cena)

    fun andar(segundos: Float) {
        var falta = segundos
        while (falta > 0.0001f) {
            val dt = minOf(falta, 1f / 30f)
            cena.atualizar(dt)
            falta -= dt
        }
    }

    fun quadro(): Imagem {
        val img = Imagem(ap.largura, ap.altura)
        img.preencher(Paleta.PRETO)
        tela.desenhar(Pincel(img))
        return img
    }
}

/** Os instantes da cena que contam a história dela, do baú fechado à lenda acordada. */
internal fun quadrosDoDespertar(ap: Aparelho, aparencia: Aparencia, classe: Int): List<Pair<String, Imagem>> = buildList {
    val f = FilmeDoDespertar(ap, aparencia)
    fun ate(t: Float, nome: String) {
        f.andar(t - f.cena.t)
        add(nome to f.quadro())
    }
    ate(0.6f, "baú"); ate(1.24f, "tranco"); ate(1.95f, "luz"); ate(2.35f, "abre"); ate(2.7f, "voam"); ate(3.1f, "sobe"); ate(3.5f, "chega")
    f.andar(Despertar.FIM_DO_BAU + 0.02f - f.cena.t)
    f.andar(1.2f)
    add("primeira" to f.quadro())
    repeat(classe) { f.cena.girar(1); f.andar(0.35f) }
    if (classe > 0) {
        f.cena.girar(-1)
        f.andar(1f)
        f.cena.girar(1)
        for (t in listOf(0.05f, 0.09f, 0.1f, 0.12f)) {
            f.andar(t)
            add("troca" to f.quadro())
        }
    }
    f.andar(1.1f)
    add("eco" to f.quadro())
    f.andar(2f)
    add("resumo" to f.quadro())
    f.cena.escolher()
    ate(0.4f, "soltam"); ate(0.95f, "desce"); ate(1.25f, "quase"); ate(1.42f, "pancada"); ate(1.75f, "luz"); ate(2.3f, "de pé"); ate(2.62f, "lenda"); ate(3.0f, "nome"); ate(4.1f, "fim")
}

/** Uma imagem lógica ampliada [fator] vezes, com o que fica fora do relógio redondo apagado. */
internal fun ampliada(img: Imagem, fator: Int, redondo: Boolean): BufferedImage {
    val saida = BufferedImage(img.largura * fator, img.altura * fator, BufferedImage.TYPE_INT_ARGB)
    val r = saida.width / 2f
    for (y in 0 until saida.height) for (x in 0 until saida.width) {
        val dx = x + 0.5f - r
        val dy = y + 0.5f - saida.height / 2f
        saida.setRGB(x, y, if (redondo && dx * dx + dy * dy > r * r) Cor.rgb(0x20242C) else img[x / fator, y / fator] or (0xFF shl 24))
    }
    return saida
}

/** Uma folha com os quadros lado a lado, [colunas] por linha. */
internal fun folhaDeQuadros(quadros: List<Imagem>, fator: Int, colunas: Int, redondo: Boolean): BufferedImage {
    val w = quadros[0].largura * fator + 6
    val h = quadros[0].altura * fator + 6
    val linhas = (quadros.size + colunas - 1) / colunas
    val saida = BufferedImage(w * colunas, h * linhas, BufferedImage.TYPE_INT_ARGB)
    val g = saida.createGraphics()
    g.color = java.awt.Color(0x20, 0x24, 0x2C)
    g.fillRect(0, 0, saida.width, saida.height)
    for ((i, q) in quadros.withIndex()) g.drawImage(ampliada(q, fator, redondo), (i % colunas) * w + 3, (i / colunas) * h + 3, null)
    g.dispose()
    return saida
}

/** As dez lendas, cada uma parada no anel: a folha para conferir as cores, os nomes e o pó de cada classe. */
internal fun folhaDasLendas(ap: Aparelho, aparencia: Aparencia, fator: Int, colunas: Int): BufferedImage {
    val f = FilmeDoDespertar(ap, aparencia)
    f.cena.pular()
    val quadros = List(f.cena.lendas.size) {
        if (it > 0) f.cena.girar(1)
        f.andar(if (it % 2 == 0) 1.3f else 3.4f)
        f.quadro()
    }
    return folhaDeQuadros(quadros, fator, colunas, ap.redondo)
}

/**
 * O roteiro do filme: a abertura inteira, umas voltas no anel e o despertar de uma classe. O [curto] mostra menos
 * classes, para o GIF dos documentos não pesar.
 */
internal fun filmeDoDespertar(ap: Aparelho, aparencia: Aparencia, porSegundo: Int = 15, curto: Boolean = false): List<Imagem> {
    val f = FilmeDoDespertar(ap, aparencia)
    val dt = 1f / porSegundo
    val quadros = mutableListOf<Imagem>()
    fun rodar(segundos: Float) = repeat((segundos * porSegundo).toInt()) {
        f.andar(dt)
        quadros += f.quadro()
    }
    rodar(Despertar.FIM_DO_BAU + (if (curto) 0.9f else 1.6f))
    for (espera in if (curto) listOf(0.6f, 0.6f, 0.6f, 0.9f) else listOf(1f, 1f, 1f, 1f, 1f, 1f, 1f, 1.2f, 1.6f)) {
        f.cena.girar(1)
        rodar(espera)
    }
    if (!curto) {
        f.cena.girar(-2)
        rodar(1.6f)
    }
    f.cena.escolher()
    rodar(Despertar.PRONTO + (if (curto) 0.6f else 1.4f))
    return quadros
}

/** Grava os [quadros] de uma cena, ampliados [fator] vezes, num GIF a [porSegundo] quadros por segundo. */
internal fun gravarFilme(quadros: List<Imagem>, fator: Int, redondo: Boolean, porSegundo: Int, arquivo: File) {
    val largura = quadros[0].largura * fator
    val altura = quadros[0].altura * fator
    val pixels = quadros.map { ampliada(it, fator, redondo).getRGB(0, 0, largura, altura, null, 0, largura) }
    // O tempo de cada quadro é um número inteiro de centésimos: a sobra vai para o quadro seguinte.
    val tempos = quadros.indices.map { (it + 1) * 100 / porSegundo - it * 100 / porSegundo }
    Gif.gravar(pixels, largura, altura, tempos, arquivo)
    println("  ${arquivo.name} ($largura×$altura, ${quadros.size} quadros, ${arquivo.length() / 1024} KB)")
}

/**
 * `run --args="despertar pasta [classe] [relogio] [relogio-pequeno] [celular] [celular-baixo] [tempo] [filme]"`: a
 * folha da cena e a das dez lendas, nos aparelhos pedidos (sem nenhum, em todos). Com `tempo`, mede quanto custa um
 * quadro; com `filme`, grava só o GIF da cena.
 */
internal fun gerarODespertar(destino: File, aparencia: Aparencia, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val aparelhos = listOf(
        "relogio" to Aparelho.relogio(480), "relogio-pequeno" to Aparelho.relogio(396),
        "celular" to Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        "celular-baixo" to Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
    )
    val classe = pedidos.firstNotNullOfOrNull { it.toIntOrNull() } ?: 0
    val escolhidos = aparelhos.filter { it.first in pedidos }.ifEmpty { aparelhos }
    for ((nome, ap) in escolhidos) {
        for (p in TelaDoDespertar(ap, Despertar(aparencia, Equipamento.INICIAL)).problemas()) println("  $nome: $p")
        if ("tempo" in pedidos) println("  $nome: %.1f ms por quadro".format(tempoPorQuadro(ap, aparencia)))
        val fator = if (ap.redondo) 2 else 1
        if ("filme" in pedidos) {
            gravarFilme(filmeDoDespertar(ap, aparencia, porSegundo = 15, curto = true), 2, ap.redondo, 15, File(destino, "despertar-$nome.gif"))
            continue
        }
        if (nome == "relogio" || nome == "celular") {
            salvar(folhaDeQuadros(quadrosDoDespertar(ap, aparencia, classe).map { it.second }, fator, if (ap.redondo) 6 else 8, ap.redondo), File(destino, "despertar-$nome.png"))
        }
        salvar(folhaDasLendas(ap, aparencia, fator, 5), File(destino, "lendas-$nome.png"))
    }
}

/** Quanto custa um quadro da cena, em milissegundos, depois de o programa esquentar. */
private fun tempoPorQuadro(ap: Aparelho, aparencia: Aparencia): Float {
    filmeDoDespertar(ap, aparencia)
    val antes = System.nanoTime()
    val quadros = filmeDoDespertar(ap, aparencia)
    return (System.nanoTime() - antes) / 1_000_000f / quadros.size
}
