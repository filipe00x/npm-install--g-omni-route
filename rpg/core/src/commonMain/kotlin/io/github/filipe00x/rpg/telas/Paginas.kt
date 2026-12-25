package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.historia.Texto

/**
 * As páginas de uma fala comprida. Uma página acaba no fim de uma frase, sempre que dá; senão, numa vírgula ou antes
 * de um "e", um "que", um "para". Nenhuma fica com uma palavra perdida, se houver outro jeito. O número de páginas é
 * sempre o menor que a fala pede.
 */
internal object Paginas {
    /** Os arranjos já feitos: de cada página, quantas palavras vão em cada linha. */
    private val prontos = HashMap<String, List<List<Int>>>()
    private const val GUARDADOS = 80

    /** As páginas de [texto] em linhas de [largura] pixels, até [cabem] por página. A última deixa [noFim] linhas livres. */
    fun de(texto: String, largura: Int, cabem: Int, noFim: Int = 0): List<List<String>> {
        val palavras = texto.split(' ').filter { it.isNotEmpty() }
        if (palavras.isEmpty()) return listOf(listOf(""))
        val firmes = palavras.map(::firme)
        val chave = "$largura/$cabem/$noFim/${firmes.joinToString(" ")}"
        val arranjo = prontos[chave] ?: arranjar(firmes, largura, cabem, noFim).also {
            if (prontos.size >= GUARDADOS) prontos.clear()
            prontos[chave] = it
        }
        var i = 0
        return arranjo.map { pagina -> pagina.map { n -> palavras.subList(i, i + n).joinToString(" ").also { i += n } } }
    }

    /**
     * Uma palavra embaralhada (as do Rei Demônio) troca de letras a cada quadro. No arranjo, vale sempre a letra mais
     * larga, para as linhas não pularem de um quadro para o outro.
     */
    private fun firme(palavra: String): String =
        if (palavra.none { it in Texto.RUIDO }) palavra
        else palavra.mapIndexed { i, c -> if (c in Texto.RUIDO && i in 1 until palavra.lastIndex) '%' else c }.joinToString("")

    /** Um jeito de dividir o resto da fala: quanto ele custa e as palavras por linha de cada página. */
    private class Divisao(val custo: Float, val paginas: List<List<Int>>)

    private fun arranjar(palavras: List<String>, largura: Int, cabem: Int, noFim: Int): List<List<Int>> {
        val feitas = HashMap<Int, Divisao?>()
        val total = palavras.size

        /** Onde acaba cada linha de uma página que começa na palavra [de], enchendo todas. */
        val fins = HashMap<Int, IntArray>()
        fun finsDe(de: Int): IntArray = fins.getOrPut(de) {
            val lista = mutableListOf<Int>()
            var i = de
            while (i < total && lista.size < cabem) {
                var linha = palavras[i++]
                while (i < total) {
                    val tentativa = "$linha ${palavras[i]}"
                    if (Fontes.normal.largura(tentativa) > largura) break
                    linha = tentativa
                    i++
                }
                lista += i
            }
            lista.toIntArray()
        }

        /** As palavras por linha da página que vai de [de] até antes de [ate]. */
        fun linhas(de: Int, ate: Int): List<Int> = buildList {
            var i = de
            for (f in finsDe(de)) {
                add(minOf(f, ate) - i)
                i = minOf(f, ate)
                if (i >= ate) break
            }
        }

        fun melhor(de: Int, paginas: Int): Divisao? {
            val chave = de * 64 + paginas
            if (chave in feitas) return feitas[chave]
            val fim = finsDe(de)
            var escolhida: Divisao? = null
            if (paginas == 1) {
                val l = if (fim.last() < total) null else linhas(de, total)
                if (l != null && l.size + noFim <= cabem) escolhida = Divisao(custoDaPagina(l.size + noFim), listOf(l))
                feitas[chave] = escolhida
                return escolhida
            }
            for (corte in de + 1..minOf(fim.last(), total - 1)) {
                val resto = melhor(corte, paginas - 1) ?: continue
                val l = linhas(de, corte)
                val custo = resto.custo + custoDaPagina(l.size) + custoDoCorte(palavras[corte - 1], palavras[corte])
                if (escolhida == null || custo < escolhida.custo) escolhida = Divisao(custo, listOf(l) + resto.paginas)
            }
            feitas[chave] = escolhida
            return escolhida
        }

        for (paginas in 1..total + 1) melhor(0, paginas)?.let { return it.paginas }
        // Só com escolhas demais para a página: a fala vai inteira, e elas ficam na seguinte.
        return arranjar(palavras, largura, cabem, 0)
    }

    private fun custoDaPagina(linhas: Int): Float = when (linhas) {
        1 -> 5f
        2 -> 1.5f
        3 -> 0.3f
        else -> 0f
    }

    /** O quanto dói virar a página entre a palavra [antes] e a [depois]. */
    private fun custoDoCorte(antes: String, depois: String): Float {
        val fim = antes.trimEnd('"', '\'', ')')
        return when {
            fim.endsWith("...") -> 1f
            fim.endsWith('.') || fim.endsWith('!') || fim.endsWith('?') || fim.endsWith('…') -> 0f
            fim.endsWith(';') || fim.endsWith(':') -> 2f
            fim.endsWith(',') -> 3f
            depois.lowercase() in LIGACOES -> 4f
            else -> 9f
        }
    }

    private val LIGACOES = setOf("e", "mas", "que", "para", "pra", "porque", "como", "quando", "se", "até", "ou", "nem", "sem", "só")
}
