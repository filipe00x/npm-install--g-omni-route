package io.github.filipe00x.rpg.telas

/**
 * O que fica embaixo de um toque. Enquanto desenham, as telas marcam os pontos que se tocam com estas
 * chaves (veja [io.github.filipe00x.rpg.gfx.Pincel.alvo]), e o jogo decide o que cada uma faz.
 */
sealed class Toque {
    /** As setinhas dos lados de uma escolha: o mesmo que girar a coroa [passos]. [grupo] diz qual escolha. */
    data class Girar(val passos: Int, val grupo: Int = 0) : Toque()

    /** O botão principal da tela: começar, escolher, comprar, usar. */
    data object Confirmar : Toque()

    /** Uma aba, ou um campo da tela, pela ordem. */
    data class Aba(val indice: Int) : Toque()

    /** Uma opção de uma lista, pela ordem. */
    data class Opcao(val indice: Int) : Toque()

    /** Um valor de um grupo de escolhas (a cor da pele, a roupa), pela ordem. */
    data class Valor(val grupo: Int, val indice: Int) : Toque()

    /** A página com o texto inteiro (da habilidade, da peça). */
    data object Detalhes : Toque()

    /** O nome do herói, para escrever. */
    data object Nome : Toque()

    data object Menu : Toque()
    data object Mochila : Toque()
}

/** Os botões da luta. */
enum class BotaoDaLuta { SIMPLES, FORTE, ULT, PEITO, ESQUIVA, POCAO, PAUSA, DIRECIONAL }
