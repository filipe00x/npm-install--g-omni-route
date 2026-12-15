package io.github.filipe00x.rpg.historia

/**
 * As partes da história, na ordem do jogo. [abertura] é a frase da Crônica dos Selos que abre a
 * parte; as conversas do acampamento, as cartas e o povo das cidades não têm abertura.
 */
enum class Parte(val titulo: String, val abertura: String?) {
    PROLOGO("Prólogo: A Colheita", "Ninguém escreve sobre lavradores. Por isso eu comecei por um."),
    ATO_I("Ato I: A Marca da Aurora", "Toda marca conta uma história. Esta contava a mesma havia mil anos."),
    ATO_II("Ato II: Os Doze Selos", "Doze selos e uma coroa. Ninguém perguntou para quem era a coroa."),
    ATO_III("Ato III: A Queda do Rei", "Os reis caem. E sempre tem alguém embaixo."),
    ATO_IV("Ato IV: O Reino dos Mortos", "Nos livros, os mortos não falam. Nos livros."),
    FINAL("Final: O Altar dos Céus", "Para subir ao céu, primeiro foi preciso descer."),
    EPILOGO("Epílogo: A Festa da Colheita", "Esta crônica termina numa colheita. As boas terminam assim."),
    ACAMPAMENTO("Conversas no acampamento", null),
    CARTAS("As cartas do Piaro", null),
    POVO("O povo das cidades", null),
}

/**
 * Uma fala. Se tiver [escolhas], a caixa de texto mostra as opções embaixo do texto, e o jogador
 * responde tocando numa delas.
 */
class Fala(val quem: Personagem, val texto: String, val escolhas: List<String> = emptyList())

/**
 * Uma cena: uma conversa curta, de cerca de um minuto, num [lugar]. [nota] diz quando ela acontece,
 * se não for na ordem normal (por exemplo, "depois do 2º castelo").
 */
class Cena(
    val id: String,
    val parte: Parte,
    val titulo: String,
    val lugar: String,
    val falas: List<Fala>,
    val nota: String? = null,
)

/** O jeito de escrever uma cena: `PIARO diz "..."`, uma fala por linha. */
class Roteiro internal constructor() {
    internal val falas = mutableListOf<Fala>()

    infix fun Personagem.diz(texto: String) {
        falas += Fala(this, texto)
    }

    /** Põe opções na última fala, que vira a pergunta. */
    fun escolha(vararg opcoes: String) {
        val ultima = falas.removeAt(falas.lastIndex)
        falas += Fala(ultima.quem, ultima.texto, opcoes.toList())
    }
}

internal fun cena(
    id: String,
    parte: Parte,
    titulo: String,
    lugar: String,
    nota: String? = null,
    roteiro: Roteiro.() -> Unit,
): Cena = Cena(id, parte, titulo, lugar, Roteiro().apply(roteiro).falas.toList(), nota)
