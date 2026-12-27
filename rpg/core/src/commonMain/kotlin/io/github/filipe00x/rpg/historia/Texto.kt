package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.arte.Genero

/**
 * As marcas que o texto das falas pode ter, trocadas na hora de mostrar:
 *
 * - `{nome}` vira o nome que o jogador escolheu;
 * - `{camponês|camponesa}` vira a primeira palavra para o herói e a segunda para a heroína;
 * - `{~Deusa}` vira uma palavra embaralhada, com a primeira e a última letra no lugar e sinais no meio.
 *   É como o Rei Demônio fala da Deusa e da coroa: a coroa não o deixa dizer.
 */
object Texto {
    private val MARCA = Regex("\\{([^{}]*)\\}")

    /** Os sinais que trocam as letras do meio de uma palavra embaralhada. */
    const val RUIDO = "%×·?"

    /** O texto pronto para a tela. [quadro] muda os sinais das palavras embaralhadas, para elas tremerem. */
    fun montar(texto: String, nome: String, genero: Genero, quadro: Int = 0): String =
        MARCA.replace(texto) { m ->
            val dentro = m.groupValues[1]
            when {
                dentro == "nome" -> nome
                dentro.startsWith("~") -> embaralhar(dentro.drop(1), quadro)
                '|' in dentro -> dentro.split('|').let { if (genero == Genero.HEROINA) it[1] else it[0] }
                else -> m.value
            }
        }

    fun embaralhar(palavra: String, quadro: Int = 0): String =
        palavra.mapIndexed { i, c ->
            if (i == 0 || i == palavra.lastIndex || !c.isLetter()) c else RUIDO[(i + quadro) % RUIDO.length]
        }.joinToString("")

    /**
     * Os problemas das marcas de [texto]: chaves sem par, marcas desconhecidas e escolhas de gênero
     * que não têm exatamente duas palavras. Uma lista vazia quer dizer que está tudo certo.
     */
    fun problemas(texto: String): List<String> {
        val erros = mutableListOf<String>()
        var aberta = -1
        for ((i, c) in texto.withIndex()) {
            when (c) {
                '{' -> if (aberta >= 0) erros += "chave aberta duas vezes na posição $i" else aberta = i
                '}' -> if (aberta < 0) erros += "chave fechada sem abrir na posição $i" else aberta = -1
            }
        }
        if (aberta >= 0) erros += "chave sem fechar na posição $aberta"
        for (m in MARCA.findAll(texto)) {
            val dentro = m.groupValues[1]
            val ok = when {
                dentro == "nome" -> true
                dentro.startsWith("~") -> dentro.length > 3 && dentro.drop(1).all { it.isLetter() }
                '|' in dentro -> dentro.split('|').let { it.size == 2 && it.all { p -> p.isNotBlank() } }
                else -> false
            }
            if (!ok) erros += "marca desconhecida: ${m.value}"
        }
        return erros
    }
}
