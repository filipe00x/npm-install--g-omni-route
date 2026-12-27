package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel

/**
 * O corpo do herói como ficou na imagem na vez dele. Depois que todos passaram, dá para saber quanto dele alguém tapou (um
 * monstro, uma árvore, uma casa); se for muito, só essa parte aparece por cima, como uma silhueta clara: ninguém perde o
 * herói de vista, e ele continua atrás de quem está na frente.
 */
internal class CorpoNaTela {
    private var figura: Figura? = null
    private var x0 = 0
    private var y0 = 0
    private var espelhar = false
    private var cores = IntArray(0)
    private var tapado = false
    private var aparece = 0f

    /** Passam [segundos]: tapado, a silhueta aparece aos poucos; e some aos poucos. */
    fun passar(segundos: Float) {
        aparece = (aparece + (if (tapado) segundos else -segundos) / DEMORA_A_APARECER).coerceIn(0f, 1f)
    }

    /** Guarda como [f] ficou na imagem, com os pés em ([x], [y]): tudo o que mudar daqui em diante está na frente dele. */
    fun lembrar(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean) {
        val s = f.sprite
        figura = f
        x0 = f.esquerdaEm(x, esquerda)
        y0 = y - f.pesY
        espelhar = esquerda != f.olhaParaEsquerda
        if (cores.size < s.largura * s.altura) cores = IntArray(s.largura * s.altura)
        cada { px, py, i -> cores[i] = p.ler(px, py) }
    }

    /** Depois de todo mundo: a silhueta do que está tapado. Com [mostra] false, ele não aparece (caiu, ou está escondido). */
    fun porCima(p: Pincel, mostra: Boolean = true) {
        val quanto = if (mostra) quantoTapado(p) else 0f
        tapado = quanto > if (tapado) POUCO_TAPADO else BEM_TAPADO
        if (aparece > 0f && quanto > 0f) {
            val cor = Cor.comAlfa(ATRAS_DE_ALGUEM, (ALFA_DE_TRAS * aparece).toInt())
            cada { px, py, i -> if (p.ler(px, py) != cores[i]) p.ponto(px, py, cor) }
        }
        figura = null
    }

    /** Que parte do corpo mudou de cor desde que ele foi desenhado, de 0 a 1. */
    private fun quantoTapado(p: Pincel): Float {
        var todos = 0
        var mudou = 0
        cada { px, py, i ->
            todos++
            if (p.ler(px, py) != cores[i]) mudou++
        }
        return if (todos == 0) 0f else mudou / todos.toFloat()
    }

    private inline fun cada(faz: (Int, Int, Int) -> Unit) {
        val s = figura?.sprite ?: return
        for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
            if (s[if (espelhar) s.largura - 1 - sx else sx, sy] ushr 24 == 0) continue
            faz(x0 + sx, y0 + sy, sy * s.largura + sx)
        }
    }

    private companion object {
        /** Com mais desta parte do corpo tapada, a silhueta aparece, e fica até ele sair quase todo de trás. */
        const val BEM_TAPADO = 0.25f
        const val POUCO_TAPADO = 0.15f

        /** Quantos segundos ela leva para aparecer e para sumir. */
        const val DEMORA_A_APARECER = 0.2f
        const val ALFA_DE_TRAS = 115
        val ATRAS_DE_ALGUEM = Cor.rgb(0x9CB4E8)
    }
}
