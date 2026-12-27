package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.jogo.Enredo
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.jogo.Passo
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Toque
import java.awt.image.BufferedImage
import java.io.File

private const val UM_QUADRO = 1f / 30f

/** O jogo aberto direto na conversa [passo] da história, como se o jogador tivesse salvado ali. */
internal fun naConversa(ap: Aparelho, partida: Partida, passo: String): Jogo {
    // Sem o chefe do vale vencido, a partida salva na despedida volta para a manhã.
    val lugar = Enredo.PASSOS.indexOfFirst { it.id == passo }
    if (lugar >= Enredo.PASSOS.indexOfFirst { it.id == "partida" }) partida.marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe
    val j = Jogo(ap, partida.apply { this.passo = passo }.salvar())
    var t = 0f
    while (j.nomeDoModo == "titulo" && t < 6f) {
        j.atualizar(UM_QUADRO)
        j.quadro()
        t += UM_QUADRO
        if (!j.tocarEm(Toque.Confirmar)) j.tocarEm(Toque.Opcao(0))
    }
    check(j.nomeDoModo == "conversa:$passo") { "O jogo não chegou em $passo: ${j.nomeDoModo}" }
    return j
}

/** Anda até a página de agora estar inteira na tela (ou até o tempo acabar). */
internal fun Jogo.esperarAPagina(limite: Float = 14f, aCadaPasso: () -> Unit = {}): Float {
    var t = 0f
    while (!paginaPronta && t < limite) {
        atualizar(UM_QUADRO)
        t += UM_QUADRO
        aCadaPasso()
    }
    return t
}

/**
 * `run --args="conversas pasta [passo…] [relogio] [relogio-medio] [relogio-pequeno] [celular] [celular-baixo] [filme]"`: a folha de
 * cada conversa da história: o cartão do capítulo, a abertura e, de cada página, um quadro no começo e outro com ela
 * inteira. Com `filme`, o GIF da conversa toda, no ritmo de quem lê.
 */
internal fun gerarConversas(destino: File, partida: () -> Partida, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val aparelhos = listOf(
        "relogio" to Aparelho.relogio(480), "celular" to Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        "relogio-medio" to Aparelho.relogio(438), "relogio-pequeno" to Aparelho.relogio(396), "celular-baixo" to Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
    )
    val escolhidos = aparelhos.filter { it.first in pedidos }.ifEmpty { aparelhos.take(1) }
    val passos = Enredo.PASSOS.filterIsInstance<Passo.Conversa>().filter { c -> c.id in pedidos || pedidos.none { Enredo.existe(it) } }
    for (c in passos) for ((aparelho, ap) in escolhidos) {
        val j = naConversa(ap, partida(), c.id)
        val quadros = mutableListOf<Imagem>()
        fun foto() { quadros += junto(j.quadro(), ap) }
        fun andar(segundos: Float) = repeat((segundos * 30).toInt()) { j.atualizar(UM_QUADRO) }
        // A passagem do título, e o que vem antes da primeira letra: um quadro a cada tanto.
        andar(1.4f)
        var antes = 0f
        while (j.falaPorEscrever && antes < 14f) {
            foto()
            andar(1.1f)
            antes += 1.1f
        }
        var paginas = 0
        while (j.nomeDoModo == "conversa:${c.id}" && paginas++ < 40) {
            andar(0.45f)
            foto()
            j.esperarAPagina()
            andar(0.7f)
            foto()
            if (j.naUltimaFala) break
            j.quadro()
            // Nas perguntas, a primeira escolha; só a primeira vez que a bênção é oferecida, a recusa.
            if (!j.tocarEm(Toque.Opcao(if (c.desvio != null && paginas in 2..5 && j.falaDoDesvio.not()) 1 else 0))) j.tocarEm(Toque.Confirmar)
        }
        val fator = if (ap.redondo) 2 else 1
        salvar(folhaDeQuadros(quadros, fator, if (ap.redondo) 6 else 9, ap.redondo), File(destino, "conversa-${c.id}-$aparelho.png"))
        if ("filme" in pedidos) filmar(naConversa(ap, partida(), c.id), ap, File(destino, "conversa-${c.id}-$aparelho.gif"))
    }
}

/** O filme de uma conversa inteira, com um respiro para ler no fim de cada página. */
internal fun filmar(j: Jogo, ap: Aparelho, arquivo: File, limite: Float = 70f) {
    val quadros = mutableListOf<Imagem>()
    val nome = j.nomeDoModo
    var t = 0f
    var pronta = 0f
    var par = false
    while (t < limite && j.nomeDoModo == nome) {
        j.atualizar(UM_QUADRO)
        t += UM_QUADRO
        val img = j.quadro()
        if (par) quadros += junto(img, ap, real = false)
        par = !par
        pronta = if (j.paginaPronta) pronta + UM_QUADRO else 0f
        if (pronta < 1.1f) continue
        if (j.naUltimaFala && pronta < 2f) continue
        pronta = 0f
        if (!j.tocarEm(Toque.Opcao(0))) j.tocarEm(Toque.Confirmar)
    }
    gravarFilme(quadros, 2, ap.redondo, 15, arquivo)
}
