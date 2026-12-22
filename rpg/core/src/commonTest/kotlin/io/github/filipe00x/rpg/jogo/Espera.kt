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
