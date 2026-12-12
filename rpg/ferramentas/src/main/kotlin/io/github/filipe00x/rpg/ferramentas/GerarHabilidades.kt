package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Habilidades

/**
 * Escreve o docs/HABILIDADES.md a partir dos dados do jogo: como funcionam os botões da luta e a
 * energia, as 6 habilidades de cada classe e a ult de cada arma. Assim o documento nunca fica
 * diferente do jogo.
 */
fun documentoDasHabilidades(): String = buildString {
    val tipos = TipoDeArma.entries
    val daClasse = tipos.sumOf { Habilidades.daClasse(it).size }
    val ults = Arma.entries.size
    val armas = Arma.entries.count { it.temTier }
    val profs = Habilidades.PROFICIENCIAS
    fun recargas(l: List<Int>) = "${l.min()} a ${l.max()} s"
    val simples = tipos.flatMap { Habilidades.simples(it) }.map { it.recarga }
    val fortes = tipos.flatMap { Habilidades.fortes(it) }.map { it.recarga }

    linha("# Habilidades")
    linha()
    linha("> Gerado a partir dos dados do jogo por `ferramentas/.../GerarHabilidades.kt`. Não edite à mão:")
    linha("> mude os dados em `core/.../combate` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.")
    linha()
    linha("## Como funciona")
    linha()
    linha("Na luta, você leva o herói pelo terreno e ele ataca sozinho o monstro mais perto. Além disso, ele tem 6 botões:")
    linha()
    tabela(
        listOf("Botão", "De onde vem", "Como volta"),
        listOf(
            listOf("**Simples**", "Da classe: 1 entre as 3 simples", "Recarga de ${recargas(simples)}"),
            listOf("**Forte**", "Da classe: 1 entre as 3 fortes", "Recarga de ${recargas(fortes)}"),
            listOf("**Ult**", "Da arma: cada uma tem a sua", "Barra de energia"),
            listOf("**Ativa do peito**", "Da peça de peito (veja [EQUIPAMENTO.md](EQUIPAMENTO.md))", "Recarga da habilidade"),
            listOf("**Esquiva**", "Todos têm", "Recarga curta"),
            listOf("**Poção**", "Da bolsa", "Uma por vez, enquanto houver"),
        ),
    )
    linha()
    linha("- **Proficiência.** As 6 habilidades de cada classe se liberam com a proficiência com o tipo da arma: ${juntarNumeros(profs)}, alternando simples e forte. A proficiência sobe usando a arma.")
    linha("- **A montagem.** Antes da luta, no campo de treino do Piaro, o herói escolhe 1 simples e 1 forte entre as que já liberou. Durante a luta não dá para trocar.")
    linha("- **Movimento.** Cada classe tem uma forte que também leva o herói pelo campo (uma investida, um salto, um teleporte), marcada com ➜ nas tabelas. Ela serve também para escapar dos ataques marcados no chão.")
    linha("- **A ult.** Cada uma das $armas armas tem a sua ult, e o forcado também: trocar de arma troca a ult. Ela não tem recarga: gasta a barra de energia inteira.")
    linha("- **A energia.** A barra vai de 0 a ${Energia.MAXIMA} e enche com o que o herói faz na luta. Cheia, o botão da ult acende. A energia que sobra fica para a próxima luta, então dá para guardar a ult para um chefe.")
    linha()
    tabela(
        listOf("O que acontece", "Energia"),
        listOf(
            listOf("Um golpe que acerta", "+${Energia.POR_GOLPE}"),
            listOf("Uma habilidade que acerta (a da classe ou a do peito), uma vez por uso", "+${Energia.POR_HABILIDADE}"),
            listOf("Um ataque marcado no chão de que o herói escapa, saindo da área ou com a esquiva", "+${Energia.POR_DESVIO}"),
            listOf("Dano sofrido", "+1 a cada ${Energia.VIDA_POR_PONTO}% da vida máxima"),
        ),
    )
    linha()
    val exemplo = Energia.ganho(golpes = 45, habilidades = 9, desvios = 3, vidaPerdidaPorCento = 30)
    linha("Numa luta de uns 45 s, com 45 golpes, 9 habilidades que acertam, 3 desvios e 30% da vida perdida, o herói ganha $exemplo de energia: mais ou menos uma ult por luta.")
    linha()

    linha("## As $daClasse habilidades das classes")
    linha()
    linha("Em ordem de proficiência. ➜ move o herói.")
    linha()
    for (tipo in tipos) {
        linha("### ${tipo.classe} (${tipo.nome.lowercase()})")
        linha()
        tabela(
            listOf("Prof.", "Espaço", "Habilidade", "Recarga", "O que faz"),
            Habilidades.daClasse(tipo).map { h ->
                listOf(
                    "${h.proficiencia}", h.espaco.nome, "**${h.nome}**" + if (h.movimento) " ➜" else "",
                    "${h.recarga} s", h.descricao,
                )
            },
        )
        linha()
    }

    linha("## As $ults ults")
    linha()
    val forcado = Habilidades.ultDa(Arma.FORCADO)
    linha("Uma por arma. A do forcado, a arma do camponês no começo da jornada, é **${forcado.nome}**: ${forcado.descricao.replaceFirstChar { it.lowercase() }}")
    linha()
    for (tipo in tipos) {
        linha("### ${tipo.classe} (${tipo.nome.lowercase()})")
        linha()
        tabela(
            listOf("Arma", "Ult", "O que faz"),
            Arma.entries.filter { it.temTier && it.tipo == tipo }.map { a ->
                val u = Habilidades.ultDa(a)
                listOf(a.nome, "**${u.nome}**", u.descricao)
            },
        )
        linha()
    }
}

/** 1, 2, 4, 6, 8 e 10. */
private fun juntarNumeros(l: List<Int>): String = l.dropLast(1).joinToString(", ") + " e " + l.last()
