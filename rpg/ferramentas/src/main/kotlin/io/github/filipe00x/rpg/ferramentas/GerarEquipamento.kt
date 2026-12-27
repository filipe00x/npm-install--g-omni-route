package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.itens.Atributo
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.itens.ItemDeArmadura
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * Escreve o docs/EQUIPAMENTO.md a partir dos dados do jogo: os atributos de cada linha e classe por
 * tier, os preços, as habilidades dos 21 conjuntos, os benefícios e as ults das 70 armas e as lojas.
 * Assim o documento nunca fica diferente do jogo.
 */
fun documentoDoEquipamento(): String = buildString {
    val tiers = Tier.entries
    val pecas = Conjunto.entries.size * Espaco.ARMADURA.size
    val armas = Arma.entries.count { it.temTier }
    val porLoja = Loja.TODAS.first().estoque.size

    linha("# Equipamento")
    linha()
    linha("> Gerado a partir dos dados do jogo por `ferramentas/.../GerarEquipamento.kt`. Não edite à mão:")
    linha("> mude os dados em `core/.../itens` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.")
    linha()
    linha("## Como funciona")
    linha()
    linha("- **${Conjunto.entries.size} conjuntos de armadura**, ${Conjunto.entries.size / LinhaDeArmadura.entries.size} por linha (placas, couro e tecido), com 4 peças cada: cabeça, peito, pés e capa. São $pecas peças.")
    linha("- **$armas armas**, ${armas / TipoDeArma.entries.size} por classe. O forcado, a arma do camponês no começo, não tem tier nem benefício.")
    linha("- **${tiers.size} tiers**, do T1 ao T8. O desenho da peça é o mesmo em todos: só muda a cor da gema, que brilha no T7 e no T8.")
    linha("- **Peças equivalentes.** No mesmo tier, as peças de uma linha num mesmo espaço do corpo têm os mesmos atributos, e as armas de uma classe também. O que diferencia uma peça da outra é a habilidade.")
    linha("- **Habilidades.** O peito dá uma habilidade **ativa**: um botão a mais na luta, com recarga. Cabeça, pés e capa dão **passivas**. Cada arma tem um **benefício** próprio e dá a **ult** do herói, que enche com a energia da luta (veja [HABILIDADES.md](HABILIDADES.md)). Os efeitos não mudam com o tier: só os atributos crescem.")
    linha("- **Lojas.** Cada cidade tem um vendedor de equipamento com as $porLoja peças ($armas armas e $pecas de armadura), todas no tier da cidade.")
    linha()

    linha("## Atributos")
    linha()
    tabela(listOf("Sigla", "Atributo", "Em %"), Atributo.entries.map { listOf(it.sigla, it.nome, if (it.porcentagem) "sim" else "") })
    linha()

    linha("## Tiers")
    linha()
    linha("Os números do T1 são multiplicados pelo fator do tier. As porcentagens crescem mais devagar e dobram do T1 ao T8. A velocidade que as placas tiram não muda com o tier. Para usar uma arma, além do nível, é preciso ter a proficiência com o tipo dela.")
    linha()
    tabela(
        listOf("Tier", "Gema", "Fator", "% (crítico, esquiva, velocidade)", "Nível mínimo", "Proficiência (armas)"),
        tiers.map { t ->
            listOf(
                t.nome + if (t.brilha) " ✦" else "", t.gema, "×" + decimal(Forca.FATORES[t.ordinal]),
                "×" + decimal(1f + t.ordinal / 7f), "${Forca.nivelMinimo(t)}", "${Forca.proficienciaMinima(t)}",
            )
        },
    )
    linha()
    linha("✦ brilha.")
    linha()

    linha("## Preços")
    linha()
    linha("Em ouro. O conjunto completo é a soma das 4 peças de armadura.")
    linha()
    tabela(
        listOf("Tier", "Arma", "Peito", "Cabeça", "Pés", "Capa", "Conjunto completo"),
        tiers.map { t ->
            val conjunto = Espaco.ARMADURA.sumOf { Forca.preco(it, t) }
            listOf(t.nome) + listOf(Espaco.ARMA, Espaco.PEITO, Espaco.CABECA, Espaco.PES, Espaco.CAPA).map { "${Forca.preco(it, t)}" } + "$conjunto"
        },
    )
    linha()

    linha("## Atributos das armaduras")
    linha()
    val resumoDaLinha = mapOf(
        LinhaDeArmadura.PLACAS to "muita vida e defesa, um pouco de resistência mágica; pesam e tiram velocidade.",
        LinhaDeArmadura.COURO to "vida e defesa médias, com crítico, esquiva e um pouco de velocidade.",
        LinhaDeArmadura.TECIDO to "magia, poder mágico e resistência mágica, com pouca defesa.",
    )
    for (l in LinhaDeArmadura.entries) {
        linha("### ${l.nome}")
        linha()
        linha("${l.nome}: ${resumoDaLinha.getValue(l)}")
        linha()
        tabela(
            listOf("Tier", "Cabeça", "Peito", "Pés", "Capa", "Conjunto completo"),
            tiers.map { t ->
                val porPeca = listOf(Espaco.CABECA, Espaco.PEITO, Espaco.PES, Espaco.CAPA).map { Forca.daArmadura(l, it, t) }
                listOf(t.nome) + porPeca.map { atributos(it) } + atributos(porPeca.reduce { a, b -> a + b })
            },
        )
        linha()
    }

    linha("## Atributos das armas")
    linha()
    linha("Todas as 7 armas de uma classe têm os mesmos atributos. O forcado dá ${atributos(Forca.FORCADO)}.")
    linha()
    for (grupo in TipoDeArma.entries.chunked(5)) {
        tabela(
            listOf("Tier") + grupo.map { "${it.classe} (${it.nome.lowercase()})" },
            tiers.map { t -> listOf(t.nome) + grupo.map { atributos(Forca.daArma(it, t)) } },
        )
        linha()
    }

    linha("## Os ${Conjunto.entries.size} conjuntos")
    linha()
    for (l in LinhaDeArmadura.entries) {
        linha("### ${l.nome}")
        linha()
        for (c in Conjunto.entries.filter { it.linha == l }) {
            val e = Efeitos.doConjunto(c)
            linha("#### ${c.nome}")
            linha()
            tabela(
                listOf("Peça", "Nome", "Habilidade", "O que faz"),
                listOf(
                    listOf("Peito", c.nomeDoPeito, "**${e.peito.nome}** · ativa, recarga ${e.peito.recarga} s", e.peito.descricao),
                ) + listOf(Espaco.CABECA, Espaco.PES, Espaco.CAPA).map { espaco ->
                    val passiva = e.passiva(espaco)!!
                    listOf(espaco.nome, ItemDeArmadura(c, espaco, Tier.T1).nome, "**${passiva.nome}** · passiva", passiva.descricao)
                },
            )
            linha()
        }
    }

    linha("## As $armas armas")
    linha()
    linha("O que cada ult faz está em [HABILIDADES.md](HABILIDADES.md).")
    linha()
    for (tipo in TipoDeArma.entries) {
        linha("### ${tipo.classe} (${tipo.nome.lowercase()})")
        linha()
        tabela(
            listOf("Arma", "Benefício", "O que faz", "Ult"),
            Arma.entries.filter { it.temTier && it.tipo == tipo }.map { a ->
                val b = Efeitos.daArma(a)!!
                listOf(a.nome, "**${b.nome}**", b.descricao, Habilidades.ultDa(a).nome)
            },
        )
        linha()
    }

    linha("## Lojas")
    linha()
    linha("Cada loja vende tudo no tier da cidade. Os nomes das cidades (menos a Vila Aurora) e dos vendedores são **sugestões**.")
    val repetem = Loja.TODAS.zipWithNext().filter { (a, b) -> a.tier == b.tier }.map { it.second.regiao.cidade }
    if (repetem.isNotEmpty()) {
        linha("São ${Regiao.COM_CIDADE.size} cidades e ${tiers.size} tiers: ${juntar(repetem)} repetem o tier da cidade anterior.")
    }
    linha()
    tabela(
        listOf("Região", "Níveis", "Cidade", "Vendedor", "Tier", "Nível mínimo do tier"),
        Loja.TODAS.map { loja ->
            val r = loja.regiao
            listOf(
                "${r.numero}. ${r.nome}", "${r.niveis.first} a ${r.niveis.last}", r.cidade,
                "${loja.vendedor}, ${loja.oficio}", "${loja.tier.nome} (${loja.tier.gema.lowercase()})", "${Forca.nivelMinimo(loja.tier)}",
            )
        },
    )
}

internal fun StringBuilder.linha(texto: String = "") {
    append(texto)
    append('\n')
}

internal fun StringBuilder.tabela(cabecalho: List<String>, linhas: List<List<String>>) {
    linha(cabecalho.joinToString(" | ", "| ", " |"))
    linha(cabecalho.joinToString(" | ", "| ", " |") { "---" })
    for (l in linhas) linha(l.joinToString(" | ", "| ", " |") { it.replace("|", "\\|") })
}

/** Os atributos numa célula: "VID +40 · DEF +16 · VEL -2%". */
private fun atributos(a: Atributos): String = a.lista.joinToString(" · ") { (at, v) -> "${at.sigla} ${at.formatar(v)}" }

/** 1,3 em vez de 1.3; sem casa decimal quando é inteiro. */
private fun decimal(v: Float): String {
    val arredondado = kotlin.math.round(v * 100f) / 100f
    val texto = if (arredondado == kotlin.math.floor(arredondado)) "${arredondado.toInt()}" else "$arredondado".trimEnd('0')
    return texto.replace('.', ',')
}

private fun juntar(nomes: List<String>): String = when (nomes.size) {
    1 -> nomes[0]
    else -> nomes.dropLast(1).joinToString(", ") + " e " + nomes.last()
}
