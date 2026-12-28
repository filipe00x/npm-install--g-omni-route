package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Esquiva
import io.github.filipe00x.rpg.combate.Habilidades

/**
 * Escreve o docs/HABILIDADES.md a partir dos dados do jogo: como funcionam os botões da luta e a
 * energia, as duas habilidades e a ult de cada arma e as 6 habilidades de cada classe. Assim o documento
 * nunca fica diferente do jogo.
 */
fun documentoDasHabilidades(): String = buildString {
    val tipos = TipoDeArma.entries
    val daClasse = tipos.sumOf { Habilidades.daClasse(it).size }
    val ults = Arma.entries.size
    val daArma = 2 * Arma.entries.size
    val armas = Arma.entries.count { it.temTier }
    val profs = Habilidades.PROFICIENCIAS
    fun recargas(l: List<Int>) = "${l.min()} a ${l.max()} s"
    val simples = tipos.flatMap { Habilidades.simples(it) }.map { it.recarga } + Arma.entries.map { Habilidades.daArma(it).simples.recarga }
    val fortes = tipos.flatMap { Habilidades.fortes(it) }.map { it.recarga } + Arma.entries.map { Habilidades.daArma(it).forte.recarga }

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
            listOf("**Simples**", "Da arma: cada uma tem a sua (ou 1 das 3 simples da classe)", "Recarga de ${recargas(simples)}"),
            listOf("**Forte**", "Da arma: cada uma tem a sua (ou 1 das 3 fortes da classe)", "Recarga de ${recargas(fortes)}"),
            listOf("**Ult**", "Da arma: cada uma tem a sua", "Barra de energia"),
            listOf("**Ativa do peito**", "Da peça de peito (veja [EQUIPAMENTO.md](EQUIPAMENTO.md))", "Recarga da habilidade"),
            listOf("**Esquiva**", "Todos têm", "${Esquiva.CARGAS} cargas; cada uma volta em ${Esquiva.RECARGA.toInt()} s"),
            listOf("**Poção**", "Da bolsa", "Uma por vez, enquanto houver"),
        ),
    )
    linha()
    linha("- **As da arma.** Cada uma das $armas armas, e o forcado, tem uma habilidade simples e uma forte só dela, que valem desde o primeiro dia. Trocar de arma troca as duas, e a ult junto.")
    linha("- **A mira.** A habilidade vai no monstro escolhido, se ele está ao alcance, ou no mais perto. Sem ninguém ao alcance ela não sai e não gasta nada. As que o herói usa em si mesmo saem sempre.")
    linha("- **A magia.** Uma simples gasta ${Batalha.CUSTO_SIMPLES} de magia e uma forte, ${Batalha.CUSTO_FORTE}. Bater enche a magia de volta. Se a esquiva interrompe a habilidade antes do primeiro golpe, a magia e a recarga voltam.")
    linha("- **Proficiência.** As 6 habilidades de cada classe se liberam com a proficiência com o tipo da arma: ${juntarNumeros(profs)}, alternando simples e forte. A proficiência sobe usando a arma.")
    linha("- **A montagem.** Antes da luta, no campo de treino do Piaro, o herói pode trocar as da arma por 1 simples e 1 forte da classe, entre as que já liberou. Durante a luta não dá para trocar.")
    linha("- **Movimento.** As que também levam o herói pelo campo (uma investida, um salto, um teleporte) estão marcadas com ➜ nas tabelas. Elas servem também para escapar dos ataques marcados no chão.")
    linha("- **A ult.** Cada uma das $armas armas tem a sua ult, e o forcado também: trocar de arma troca a ult. Ela não tem recarga: gasta a barra de energia inteira.")
    linha("- **A energia.** A barra vai de 0 a ${Energia.MAXIMA} e enche com o que o herói faz na luta. Cheia, o botão da ult acende. A energia que sobra fica para a próxima luta, então dá para guardar a ult para um chefe.")
    linha()
    tabela(
        listOf("O que acontece", "Energia"),
        listOf(
            listOf("Cada segundo de luta", "+${Energia.POR_SEGUNDO}"),
            listOf("Cada golpe normal que acerta", "+${Energia.POR_GOLPE}"),
            listOf("Cada monstro que uma habilidade acerta, até ${Energia.ALVOS_DA_HABILIDADE} por uso", "+${Energia.POR_HABILIDADE}"),
            listOf("Um ataque marcado no chão de que o herói escapa com a esquiva (na hora certa, a perfeita)", "+${Energia.POR_DESVIO} (+${Esquiva.ENERGIA_PERFEITA})"),
            listOf("Dano sofrido", "+1 a cada ${Energia.VIDA_POR_PONTO}% da vida máxima"),
        ),
    )
    linha()
    val exemplo = Energia.ganho(segundos = 40, golpes = 60, habilidades = 12, desvios = 6, vidaPerdidaPorCento = 40)
    linha("Numa luta de uns 40 s, com 60 golpes, 12 monstros acertados por habilidades, 6 desvios e 40% da vida perdida, o herói ganha $exemplo de energia: duas ults por luta, quase três.")
    linha()

    linha("## As $daArma habilidades das armas")
    linha()
    val doForcado = Habilidades.daArma(Arma.FORCADO)
    linha("Duas por arma: a simples primeiro, a forte depois. ➜ move o herói. As do forcado são **${doForcado.simples.nome}** (${doForcado.simples.recarga} s): ${doForcado.simples.descricao.replaceFirstChar { it.lowercase() }} E **${doForcado.forte.nome}** (${doForcado.forte.recarga} s): ${doForcado.forte.descricao.replaceFirstChar { it.lowercase() }}")
    linha()
    for (tipo in tipos) {
        linha("### ${tipo.classe} (${tipo.nome.lowercase()})")
        linha()
        tabela(
            listOf("Arma", "Espaço", "Habilidade", "Recarga", "O que faz"),
            Arma.entries.filter { it.temTier && it.tipo == tipo }.flatMap { a ->
                Habilidades.daArma(a).let { listOf(it.simples, it.forte) }.map { h ->
                    listOf(a.nome, h.espaco.nome, "**${h.nome}**" + if (h.movimento) " ➜" else "", "${h.recarga} s", h.descricao)
                }
            },
        )
        linha()
    }

    linha("## As $daClasse habilidades das classes")
    linha()
    linha("Elas servem com qualquer arma da classe, no lugar das da arma. Em ordem de proficiência. ➜ move o herói.")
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
