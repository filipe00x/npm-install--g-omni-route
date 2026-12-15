package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.CoracoesDosDragoes
import io.github.filipe00x.rpg.combate.Dragao
import io.github.filipe00x.rpg.combate.Especializacoes
import io.github.filipe00x.rpg.combate.HabilidadeDaClasse
import io.github.filipe00x.rpg.combate.ProvaDoDragao
import io.github.filipe00x.rpg.combate.ProvasDosDragoes

/**
 * Escreve o docs/DRAGOES.md a partir dos dados do jogo: como é a prova de um dragão, a prova de cada um
 * (a regra, o padrão, as fases até o "Basta!", os bônus, os golpes e o ponto fraco), o coração que ele
 * dá e as 40 classes com o dragão.
 */
fun documentoDosDragoes(): String = buildString {
    val provas = ProvasDosDragoes.todas

    linha("# Os Altos Dragões")
    linha()
    linha("> Gerado a partir dos dados do jogo por `ferramentas/.../GerarDragoes.kt`. Não edite à mão:")
    linha("> mude os dados em `core/.../combate/Dragoes.kt` e `Especializacoes.kt` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.")
    linha()
    linha(
        "Os dragões perderam a Guerra do Céu contra Paimon e juraram nunca mais lutar no mundo dos homens. Mas cada um pode dar o seu " +
            "coração, o **Coração do Dragão**, a um mortal por ciclo. O herói escolhe um dos ${provas.size} antes do Castelo do Eclipse " +
            "e vence a prova dele; depois disso, os outros três o recusam. A história de cada um está em [HISTORIA.md](HISTORIA.md#os-4-altos-dragões). " +
            "Os números são *sugestão*, para acertar depois de jogar.",
    )
    linha()
    linha("![Os 4 Altos Dragões](prova-visual/dragoes.png)")
    linha()

    linha("## Como é a prova")
    linha()
    linha("- **Um duelo.** O herói vai sozinho; os companheiros só assistem. É uma luta com chefe, com as mesmas marcas no chão e as mesmas regras de justiça (veja [CHEFES.md](CHEFES.md#como-funciona)), e mais uma regra própria de cada dragão.")
    linha("- **O dragão segura a força.** Nenhum golpe dele tira mais de ${ProvasDosDragoes.DANO_MAXIMO}% da vida do herói, e nenhum rouba vida.")
    linha("- **\"Basta!\"** Quando a vida do dragão chega a ${ProvasDosDragoes.BASTA}%, ele para e dá o coração. O herói não mata o dragão: vencer é aguentar até ali.")
    linha("- **Ninguém morre.** Se o herói cair, o dragão para a luta, e dá para tentar de novo sem perder nada.")
    linha("- **O nível.** O dragão mede a força pelo herói: a prova é no nível do herói, e nunca abaixo do nível da tabela.")
    linha("- **As marcas.** Cada dragão tem marcas que nenhum chefe nem outro dragão tem, a não ser o círculo, a linha e o leque parados dos monstros comuns.")
    linha()

    linha("## Resumo")
    linha()
    tabela(
        listOf("Dragão", "Onde", "Nível", "Testa", "A regra", "Marcas só dele"),
        provas.map { p ->
            val d = p.dragao
            listOf(
                "**${d.nome}**, ${d.titulo}", "${p.sala}, ${d.regiao.nome}", "${p.nivel}", d.testa,
                p.regra.substringBefore('.') + ".",
                ProvasDosDragoes.soDele(p).map { it.marca }.distinct().joinToString(", "),
            )
        },
    )
    linha()

    for (p in provas) secao(p)

    linha("## A bênção: as classes com o dragão")
    linha()
    linha(
        "O coração do dragão é uma especialização: a classe vira uma versão avançada, ligada ao dragão. Como o herói troca de classe " +
            "quando troca de arma, vale para as ${TipoDeArma.entries.size} classes. Cada classe com o dragão tem o elemento dele nos golpes, " +
            "1 bônus a mais e 2 habilidades novas, uma simples e uma forte, que a proficiência ${Especializacoes.PROFICIENCIA} libera e que " +
            "entram nas opções da montagem. As ults das armas ganham o elemento do dragão, e as armas mudam de cara.",
    )
    linha()
    linha("### Os nomes")
    linha()
    tabela(
        listOf("Classe") + Dragao.entries.map { it.nome },
        TipoDeArma.entries.map { t -> listOf("**${t.classe}**") + Dragao.entries.map { d -> Especializacoes.de(t, d).nome } },
    )
    linha()
    for (t in TipoDeArma.entries) {
        linha("### ${t.classe}")
        linha()
        tabela(
            listOf("Com", "Classe nova", "Bônus", "Simples", "Forte"),
            Dragao.entries.map { d ->
                val e = Especializacoes.de(t, d)
                listOf("**${d.nome}**", e.nome, e.bonus, habilidade(e.simples), habilidade(e.forte))
            },
        )
        linha()
    }

    linha("## As armas com o dragão")
    linha()
    linha("Depois da bênção, as armas do herói ganham traços do dragão: o metal muda de cor, a empunhadura ganha escamas e o elemento brilha em volta. Vale para as 70 armas, e o desenho de cada uma muda um pouco.")
    linha()
    for (c in CoracoesDosDragoes.todos) linha("- **${c.dragao.nome}.** ${c.naArma}")
    linha()
    linha("![As armas com o dragão](prova-visual/catalogo-armas-dos-dragoes.png)")
    linha()
}

/** A seção de uma prova. */
private fun StringBuilder.secao(p: ProvaDoDragao) {
    val d = p.dragao
    val c = CoracoesDosDragoes.de(d)
    linha("## ${d.nome}, ${d.titulo}")
    linha()
    linha("*${d.testa} · nível ${p.nivel} · ${p.sala}, ${d.regiao.nome}*")
    linha()
    linha("**O covil.** ${p.terreno}")
    linha()
    linha("**A regra.** ${p.regra}")
    linha()
    linha("**O padrão.** ${p.padrao}")
    linha()
    tabela(
        listOf("Fase", "Começa com", "O que muda"),
        p.fases.mapIndexed { i, f -> listOf("${i + 1}. **${f.nome}**", "${f.vida}% da vida", f.descricao) },
    )
    linha()
    linha("**Bônus.**")
    linha()
    for (b in p.bonus) linha("- **${b.nome}" + (if (b.fase > 1) "** (fase ${b.fase})." else ".**") + " ${b.descricao}")
    linha()
    linha("**Golpes.** Em negrito, as marcas que nenhum chefe nem outro dragão tem.")
    linha()
    val unicos = ProvasDosDragoes.soDele(p)
    tabela(
        listOf("Golpe", "Fase", "Marca", "Recarga", "Dano", "O que faz"),
        p.golpes.map { g ->
            listOf("**${g.nome}**", "${g.fase}", marca(g, g in unicos), "${g.recarga} s", dano(g), g.descricao + efeitos(g))
        },
    )
    linha()
    linha("**Ponto fraco.** ${p.fraqueza}")
    linha()
    linha("**${c.nome}.** O que o herói ganha com o coração de ${d.nome}:")
    linha()
    linha("- **Nos golpes:** ${c.nosGolpes}")
    linha("- **O poder:** ${c.poder}")
    linha("- **Na ult:** ${c.naUlt}")
    linha("- **Nas armas:** ${c.naArma}")
    linha("- **No fim:** ${c.noFim}")
    linha()
}

/** "**Corte Faiscante** (5 s): Um corte de 130% de raio..." */
private fun habilidade(h: HabilidadeDaClasse): String = "**${h.nome}** (${h.recarga} s). ${h.descricao}"
