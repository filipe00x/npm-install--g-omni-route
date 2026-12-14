package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.combate.Condicao
import io.github.filipe00x.rpg.combate.FormaDoAviso
import io.github.filipe00x.rpg.combate.GolpeDeChefe
import io.github.filipe00x.rpg.combate.LutaDeChefe
import io.github.filipe00x.rpg.combate.LutasDeChefe
import io.github.filipe00x.rpg.combate.MovimentoDaMarca
import io.github.filipe00x.rpg.historia.Posto

/**
 * Escreve o docs/CHEFES.md a partir dos dados do jogo: como funciona uma luta com chefe, as formas das
 * marcas no chão e como elas se mexem, o que os golpes deixam no herói e, para cada chefe, a sala, o
 * padrão de ataque, as fases, os bônus, os golpes, o ponto fraco, os ajudantes e o momento de um
 * companheiro.
 */
fun documentoDosChefes(): String = buildString {
    val lutas = LutasDeChefe.todas
    val golpes = lutas.flatMap { it.golpes }
    val curta = golpes.filter { it.forma != FormaDoAviso.NENHUMA }.minOf { it.aviso }

    linha("# Os chefes na luta")
    linha()
    linha("> Gerado a partir dos dados do jogo por `ferramentas/.../GerarChefes.kt`. Não edite à mão:")
    linha("> mude os dados em `core/.../combate/LutasDeChefe.kt` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.")
    linha()
    val altos = lutas.count { it.chefe.posto == Posto.ALTO_DEMONIO }
    val arquis = lutas.count { it.chefe.posto == Posto.ARQUIDEMONIO }
    linha(
        "São ${lutas.size} lutas: $altos Altos Demônios (o Leonel no lugar do Rhazor), $arquis Arquidemônios e o Rei Demônio, " +
            "com ${golpes.size} golpes e ${lutas.sumOf { it.bonus.size }} bônus. Os números são *sugestão*, para acertar depois de jogar.",
    )
    linha()

    linha("## Como funciona")
    linha()
    linha("- **As fases.** Os Altos Demônios têm 2 fases; os Arquidemônios e o Rei, 3. Cada fase começa quando a vida do chefe cai até um ponto e traz golpes ou bônus novos, que ficam até o fim.")
    linha("- **Os bônus.** O que o chefe tem de especial, a luta inteira ou a partir de uma fase.")
    linha("- **Os golpes.** Antes de cada golpe, o chefe marca no chão a área que vai acertar, e a marca enche até o golpe sair. O dano é a parte da vida máxima do herói que um acerto tira, com o herói no nível do castelo. No relógio, a marca dura ${porCento(LutasDeChefe.AVISO_NO_RELOGIO - 1f)} a mais, porque a tela é pequena.")
    linha("- **As marcas se mexem.** Cada marca tem uma forma e um movimento: ela pode seguir o herói, andar, girar, crescer, fechar, quicar, ir e voltar, cair em ordem, ficar no chão ou enganar com uma finta. Nas que se mexem, o tempo da marca conta até ela começar a se mexer; nas que seguem o herói, conta depois que ela para.")
    linha("- **O padrão.** Cada chefe tem o seu jeito de escolher e encadear os golpes, e pelo menos 2 marcas que nenhum outro chefe tem. Os chefes do mesmo castelo não repetem marca nenhuma, a não ser o círculo, a linha e o leque parados dos monstros comuns.")
    linha("- **O ponto fraco.** Cada chefe tem um, que o terreno da sala ou o jeito de lutar dele deixa ver.")
    linha("- **Os companheiros.** Nas lutas com chefe, eles lutam ao lado do herói (veja [HISTORIA.md](HISTORIA.md#os-companheiros-na-luta)), e quase todo chefe tem um momento com um deles.")
    linha("- **Sem fuga.** Não dá para fugir de uma luta com chefe. Um chefe protegido por selo pode ser enfrentado, mas a vida dele nunca cai abaixo de 1.")
    linha(
        "- **As regras de justiça**, que os testes conferem: nenhuma marca dura menos de ${segundos(curta)}; " +
            "um golpe de 15% ou mais tem pelo menos 0,7 s de marca, " +
            "e um de 25% ou mais, 1,2 s; as formas grandes têm pelo menos 1 s, a meia zona, 1,4 s, e a zona inteira, 1,6 s; " +
            "as marcas que se mexem têm pelo menos 0,8 s antes de começar, e a finta, 1 s; " +
            "e nenhum golpe tira mais de um terço da vida de uma vez.",
    )
    linha()

    linha("### As marcas no chão")
    linha()
    tabela(
        listOf("Marca", "Como é", "Grande"),
        FormaDoAviso.entries.map { f ->
            listOf("**${f.nome}**", f.descricao, if (f.grande) "sim" else "")
        },
    )
    linha()
    linha("### Como a marca se mexe")
    linha()
    tabela(
        listOf("Movimento", "Como é", "Chefes"),
        MovimentoDaMarca.entries.map { m ->
            val quem = lutas.filter { l -> l.golpes.any { it.forma != FormaDoAviso.NENHUMA && it.movimento == m } }
            listOf("**${m.nome}**", m.descricao, "${quem.size}")
        },
    )
    linha()
    linha("### O que os golpes deixam no herói")
    linha()
    tabela(
        listOf("Efeito", "O que faz", "Golpes"),
        Condicao.entries.map { c -> listOf("**${c.nome}**", c.descricao, "${golpes.count { c in it.condicoes }}") },
    )
    linha()

    linha("## Resumo")
    linha()
    tabela(
        listOf("Chefe", "Nível", "Golpes", "Marcas únicas", "Ponto fraco", "Companheiro"),
        lutas.map { l ->
            listOf(
                "**${l.chefe.nome}**", "${l.nivel}", "${l.golpes.size}",
                LutasDeChefe.soDele(l).map { it.marca }.distinct().joinToString(", "),
                l.fraqueza.substringBefore(':'), l.momento?.quem?.nome ?: "",
            )
        },
    )
    linha()

    for ((pecado, doPecado) in lutas.groupBy { it.chefe.pecado }) {
        val topo = doPecado.last().chefe
        linha(if (pecado == null) "## O Rei: ${topo.titulo}" else "## ${pecado.nome}: ${topo.titulo}")
        linha()
        if (pecado == lutas.first().chefe.pecado) {
            linha(
                "O **Rhazor**, o primeiro Alto Demônio da Ira, não tem luta: no fim do Ato I, Sir Leonel já o matou e, " +
                    "virando o novo Carniceiro, luta no lugar dele, com o cutelo, o gancho e a corrida em linha reta.",
            )
            linha()
        }
        for (l in doPecado) secao(l)
    }
}

/** A seção de uma luta. */
private fun StringBuilder.secao(l: LutaDeChefe) {
    val c = l.chefe
    linha(if (c.posto == Posto.ALTO_DEMONIO) "### ${c.nome}, ${c.titulo}" else "### ${c.nome}")
    linha()
    linha("*${c.nomeDoPosto} · nível ${l.nivel} · ${l.sala}*")
    linha()
    linha("**A sala.** ${l.terreno}")
    linha()
    linha("**O padrão.** ${l.padrao}")
    linha()
    tabela(
        listOf("Fase", "Começa com", "O que muda"),
        l.fases.mapIndexed { i, f -> listOf("${i + 1}. **${f.nome}**", "${f.vida}% da vida", f.descricao) },
    )
    linha()
    linha("**Bônus.**")
    linha()
    for (b in l.bonus) linha("- **${b.nome}" + (if (b.fase > 1) "** (fase ${b.fase})." else ".**") + " ${b.descricao}")
    linha()
    linha("**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.")
    linha()
    val unicos = LutasDeChefe.soDele(l)
    tabela(
        listOf("Golpe", "Fase", "Marca", "Recarga", "Dano", "O que faz"),
        l.golpes.map { g ->
            listOf("**${g.nome}**", "${g.fase}", marca(g, g in unicos), "${g.recarga} s", dano(g), g.descricao + efeitos(g))
        },
    )
    linha()
    linha("**Ponto fraco.** ${l.fraqueza}")
    linha()
    l.ajudantes?.let {
        linha("**Ajudantes.** $it")
        linha()
    }
    l.momento?.let {
        linha("**${it.quem.nome}** (fase ${it.fase}). ${it.descricao}")
        linha()
    }
}

/** "Linha que gira, 1 s", com o nome em negrito se a marca for [unica]; sem marca, só o nome. */
internal fun marca(g: GolpeDeChefe, unica: Boolean): String = when {
    g.forma == FormaDoAviso.NENHUMA -> g.forma.nome
    unica -> "**${g.marca}**, ${segundos(g.aviso)}"
    else -> "${g.marca}, ${segundos(g.aviso)}"
}

/** "10%", "3 × 10%" ou "5% por s". */
internal fun dano(g: GolpeDeChefe): String = when {
    g.dano == 0 -> "—"
    g.drena -> "${g.dano}% por s"
    g.vezes > 1 -> "${g.vezes} × ${g.dano}%"
    else -> "${g.dano}%"
}

/** " *Sangramento.*" no fim da descrição, ou nada. */
internal fun efeitos(g: GolpeDeChefe): String =
    if (g.condicoes.isEmpty()) "" else " *" + g.condicoes.joinToString(", ") { it.nome } + ".*"

/** 0,6 s em vez de 0.6 s. */
internal fun segundos(v: Float): String {
    val centesimos = kotlin.math.round(v * 100f).toInt()
    val texto = if (centesimos % 100 == 0) "${centesimos / 100}" else "${centesimos / 100},${"%02d".format(centesimos % 100).trimEnd('0')}"
    return "$texto s"
}

/** 0,25 vira "25%". */
private fun porCento(v: Float): String = "${kotlin.math.round(v * 100f).toInt()}%"
