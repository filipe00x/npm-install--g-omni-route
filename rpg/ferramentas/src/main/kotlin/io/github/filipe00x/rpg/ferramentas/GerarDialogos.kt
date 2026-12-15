package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Parte
import io.github.filipe00x.rpg.historia.Personagem

/** O nome do herói no documento: o mesmo dos prints. */
private const val NOME_DO_HEROI = "Caio"

private val MARCA = Regex("\\{([^{}]*)\\}")

/**
 * O texto de uma fala para ler no documento: o herói se chama [NOME_DO_HEROI], a forma da heroína vem
 * em itálico entre parênteses e as palavras que o Rei Demônio não consegue dizer saem riscadas.
 */
private fun paraLer(texto: String): String = MARCA.replace(texto) { m ->
    val dentro = m.groupValues[1]
    when {
        dentro == "nome" -> NOME_DO_HEROI
        dentro.startsWith("~") -> "~~${dentro.drop(1)}~~"
        '|' in dentro -> dentro.split('|').let { (dele, dela) -> "$dele *($dela)*" }
        else -> m.value
    }
}

private fun quemFala(f: Fala): String = when (f.quem) {
    Personagem.HEROI -> NOME_DO_HEROI
    else -> f.quem.nome
}

/**
 * Escreve o docs/DIALOGOS.md a partir das cenas do jogo (core/.../historia): todas as falas, na
 * ordem da história, com o lugar de cada cena, as escolhas do jogador e quem tem retrato. Assim o
 * roteiro que se lê é o mesmo que o jogo mostra.
 */
fun documentoDosDialogos(): String = buildString {
    val cenas = Historia.cenas
    val falas = Historia.falas
    val porQuem = falas.groupingBy { it.quem }.eachCount()
    val escolhas = falas.count { it.escolhas.isNotEmpty() }

    linha("# Diálogos")
    linha()
    linha("> Gerado a partir das cenas do jogo por `ferramentas/.../GerarDialogos.kt`. Não edite à mão:")
    linha("> mude as cenas em `core/.../historia` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.")
    linha("> O enredo inteiro, com os segredos de cada personagem, está no [HISTORIA.md](HISTORIA.md).")
    linha()
    linha("São ${cenas.size} cenas e ${falas.size} falas, de ${porQuem.size} personagens. Em $escolhas falas, o jogador escolhe a resposta.")
    linha()
    linha("**Como ler**")
    linha()
    linha("- O herói se chama **$NOME_DO_HEROI** aqui, como nos prints. No jogo, é o nome que o jogador escolhe na criação.")
    linha("- Onde o texto muda para a heroína, a forma dela vem em itálico, entre parênteses: \"cheio *(cheia)*\".")
    linha("- As palavras ~~riscadas~~ são as que o Rei Demônio tenta dizer e a coroa não deixa: na tela, elas tremem embaralhadas (\"A D%×·a está olhando\").")
    linha("- As escolhas aparecem embaixo da fala, com ▸.")
    linha("- Toda fala cabe em até duas páginas da caixa de texto do Galaxy Watch8, com 4 linhas por página. Um teste confere isso.")
    linha()

    linha("## Quem fala")
    linha()
    tabela(
        listOf("Personagem", "Quem é", "Falas", "Retrato"),
        Personagem.entries.filter { porQuem.containsKey(it) }.sortedByDescending { porQuem.getValue(it) }.map { p ->
            listOf(
                if (p == Personagem.HEROI) "**$NOME_DO_HEROI** (o herói)" else "**${p.nome}**",
                p.quem, porQuem.getValue(p).toString(), if (Retratos.de(p) != null) "Sim" else "",
            )
        },
    )
    linha()
    linha("Os retratos estão no [catalogo-retratos.png](prova-visual/catalogo-retratos.png).")
    linha()

    for (parte in Parte.entries) {
        val daParte = Historia.daParte(parte)
        if (daParte.isEmpty()) continue
        linha("## ${parte.titulo}")
        linha()
        parte.abertura?.let {
            linha("> *\"$it\"*")
            linha(">")
            linha("> — Crônica dos Selos")
            linha()
        }
        for (cena in daParte) {
            linha("### ${cena.titulo}")
            linha()
            val lugar = if (cena.lugar.last() in ".!?") cena.lugar else "${cena.lugar}."
            linha("*$lugar*" + (cena.nota?.let { " $it" } ?: ""))
            linha()
            for (f in cena.falas) {
                if (f.quem == Personagem.NARRADOR) linha("> *${paraLer(f.texto)}*")
                else linha("**${quemFala(f)}:** ${paraLer(f.texto)}")
                linha()
                if (f.escolhas.isNotEmpty()) {
                    for (e in f.escolhas) linha("- ▸ ${paraLer(e)}")
                    linha()
                }
            }
        }
    }

    linha("## Antes das lutas com chefe")
    linha()
    linha(
        "Antes da luta com um demônio da cadeia, uma cena curta mostra que a luta é com um chefe: " +
            "o letreiro traz o posto, o nome e o título (ou o castelo), e o demônio provoca o herói. " +
            "São ${Chefe.entries.size} apresentações. " +
            "Veja o [catalogo-chefes.png](prova-visual/catalogo-chefes.png) e o [chefe-relogio.gif](prova-visual/chefe-relogio.gif).",
    )
    linha()
    tabela(
        listOf("Chefe", "Posto", "Título ou castelo", "A provocação"),
        Chefe.entries.map { c ->
            val nome = c.antes?.let { "**${c.nome}** (entra como ${it.nome}, ${it.titulo})" } ?: "**${c.nome}**"
            listOf(nome, c.nomeDoPosto, c.titulo, paraLer(c.fala))
        },
    )
    linha()
    for (c in Chefe.entries) {
        val antes = c.antes ?: continue
        linha(
            "Pela história, o herói não chega a lutar com o ${c.selo.nome}: na Ala do Carniceiro, no fim do Ato I, quem está no lugar dele é " +
                "${antes.nome}, já virando ${c.titulo}. O letreiro dele entra com as cores frias da Aurora " +
                "(\"${antes.posto} · ${antes.nome} · ${antes.titulo}\"), racha em brasa e quebra em cacos num clarão, " +
                "e volta como o de demônio (\"${c.nomeDoPosto} · ${c.nome} · ${c.titulo}\"). " +
                "Veja o [chefe-leonel.gif](prova-visual/chefe-leonel.gif).",
        )
    }
}
