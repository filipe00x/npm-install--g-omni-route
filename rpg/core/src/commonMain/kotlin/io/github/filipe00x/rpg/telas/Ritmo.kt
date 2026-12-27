package io.github.filipe00x.rpg.telas

/**
 * O ritmo de uma fala: as letras que se escrevem uma a uma, com um respiro na vírgula e outro, maior, no ponto; quem
 * fala que entra em cena; o grito, que treme. Quem conversa avisa quando a página muda ([pagina]) e conta o tempo
 * ([andar]); a tela pergunta o que já aparece.
 */
class RitmoDaFala {
    /** Segundos desde que a página de agora começou. */
    var t = 0f
        private set

    /** Segundos desde que quem fala agora começou a falar, em todas as páginas e falas seguidas dele. */
    var doFalante = 0f
        private set

    private var falante: String? = null

    /** Em que segundo cada letra da página aparece; null antes da primeira página. */
    private var horas: FloatArray? = null

    /** Se há um grito na página (uma palavra inteira em maiúsculas). */
    var grito = false
        private set

    /** Começa uma página: [quem] fala e as [linhas] dela, sem as escolhas. */
    fun pagina(quem: String, linhas: List<String>) {
        if (quem != falante) {
            falante = quem
            doFalante = 0f
        }
        t = 0f
        grito = linhas.any(::temGrito)
        val texto = linhas.joinToString("")
        // Um texto comprido se escreve mais depressa: ninguém espera mais de dois segundos por uma página.
        val passo = minOf(PASSO, 2f / maxOf(1, texto.length))
        var hora = if (doFalante < 0.05f) 0.14f else 0.03f
        horas = FloatArray(texto.length) { i ->
            val agora = hora
            hora += passo
            val fimDePalavra = i + 1 >= texto.length || texto[i + 1] == ' ' || texto[i + 1] == '"'
            if (i < texto.lastIndex && fimDePalavra) hora += when (texto[i]) {
                ',', ';', ':' -> 0.06f
                '.', '!', '?', '…' -> 0.14f
                else -> 0f
            }
            agora
        }
    }

    fun andar(segundos: Float) {
        t += segundos
        doFalante += segundos
    }

    /** Quantas letras da página já aparecem. */
    val letras: Int
        get() {
            val h = horas ?: return 0
            if (completa) return h.size
            var n = 0
            while (n < h.size && h[n] <= t) n++
            return n
        }

    /** Se há letras saindo agora. No respiro da vírgula e do ponto a boca de quem fala fecha. */
    val falando: Boolean
        get() {
            val h = horas ?: return false
            if (completa) return false
            val n = letras
            return n > 0 && t - h[n - 1] < 0.05f
        }

    val completa: Boolean get() = horas?.let { it.isEmpty() || t >= it.last() } ?: false

    /** Segundos desde que a última letra apareceu (0 enquanto o texto se escreve). */
    val depoisDoFim: Float get() = if (completa) t - (horas?.lastOrNull() ?: 0f) else 0f

    /** Escreve o resto da página de uma vez. */
    fun completar() {
        if (!completa) t = horas?.lastOrNull() ?: t
    }

    companion object {
        private const val PASSO = 1f / 62f

        /** Se uma palavra está toda em maiúsculas (três letras ou mais): quem fala está gritando. */
        fun temGrito(texto: String): Boolean = texto.split(' ').any(::gritada)

        internal fun gritada(palavra: String): Boolean {
            val letras = palavra.filter { it.isLetter() }
            return letras.length >= 3 && letras.all { it.isUpperCase() }
        }
    }
}
