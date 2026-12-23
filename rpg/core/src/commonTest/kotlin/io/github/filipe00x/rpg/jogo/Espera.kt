package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.telas.Toque

/**
 * O título, a vitória e a derrota são cenas: elas só aceitam uma escolha depois da entrada. Anda o jogo até uma opção
 * aparecer na tela, como quem espera para tocar.
 */
internal fun Jogo.esperarAsOpcoes(limite: Float = 5f) {
    var t = 0f
    quadro()
    while (t < limite && alvos().none { it.chave == Toque.Confirmar || it.chave is Toque.Opcao }) {
        repeat(3) { atualizar(1f / 30f) }
        t += 0.1f
        quadro()
    }
}

/**
 * As falas se escrevem letra por letra, e as escolhas só valem um instante depois da última: anda o jogo até a página
 * de agora ficar pronta, como quem lê antes de tocar. Fora de uma conversa não faz nada.
 */
internal fun Jogo.lerAPagina(limite: Float = 14f) {
    var t = 0f
    while (!paginaPronta && t < limite) {
        repeat(3) { atualizar(1f / 30f) }
        t += 0.1f
    }
    quadro()
}
