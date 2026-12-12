package io.github.filipe00x.rpg.itens

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.Vestido

/** Uma peça de equipamento num tier: o que a loja vende e o herói veste ou empunha. */
sealed class Item(val tier: Tier) {
    abstract val nome: String
    abstract val espaco: Espaco
    abstract val atributos: Atributos

    /** O efeito que a peça dá sozinha (a habilidade do peito fica em [ItemDeArmadura.ativa]). */
    abstract val passiva: Passiva?

    val preco: Int get() = Forca.preco(espaco, tier)
    val nivelMinimo: Int get() = Forca.nivelMinimo(tier)
}

/** Uma peça de armadura: cabeça, peito, pés ou capa de um conjunto. */
class ItemDeArmadura(val conjunto: Conjunto, override val espaco: Espaco, tier: Tier) : Item(tier) {
    init {
        require(espaco != Espaco.ARMA) { "Use ItemDeArma para armas" }
    }

    override val nome: String
        get() = when (espaco) {
            Espaco.CABECA -> conjunto.nomeDaCabeca
            Espaco.PEITO -> conjunto.nomeDoPeito
            Espaco.PES -> conjunto.nomeDasBotas
            else -> conjunto.nomeDaCapa
        }

    override val atributos: Atributos get() = Forca.daArmadura(conjunto.linha, espaco, tier)

    /** A habilidade com botão na arena; só a peça de peito tem. */
    val ativa: Ativa? get() = if (espaco == Espaco.PEITO) Efeitos.doConjunto(conjunto).peito else null

    override val passiva: Passiva? get() = Efeitos.doConjunto(conjunto).passiva(espaco)

    /** A peça como o desenho do herói a entende. */
    val vestido: Vestido get() = Vestido(conjunto, tier)

    /** O equipamento com esta peça no lugar da que estava no mesmo espaço. */
    fun vestirEm(eq: Equipamento): Equipamento = when (espaco) {
        Espaco.CABECA -> Equipamento(vestido, eq.peito, eq.pes, eq.capa, eq.arma)
        Espaco.PEITO -> Equipamento(eq.cabeca, vestido, eq.pes, eq.capa, eq.arma)
        Espaco.PES -> Equipamento(eq.cabeca, eq.peito, vestido, eq.capa, eq.arma)
        else -> Equipamento(eq.cabeca, eq.peito, eq.pes, vestido, eq.arma)
    }
}

/** Uma arma num tier. A arma define a classe; as do tier N pedem proficiência N com o tipo dela. */
class ItemDeArma(val arma: Arma, tier: Tier) : Item(tier) {
    init {
        require(arma.temTier) { "O forcado não é vendido" }
    }

    override val nome: String get() = arma.nome
    override val espaco: Espaco get() = Espaco.ARMA
    override val atributos: Atributos get() = Forca.daArma(arma.tipo, tier)
    override val passiva: Passiva? get() = Efeitos.daArma(arma)
    val proficienciaMinima: Int get() = Forca.proficienciaMinima(tier)
    val empunhada: Empunhada get() = Empunhada(arma, tier)

    fun empunharEm(eq: Equipamento): Equipamento = Equipamento(eq.cabeca, eq.peito, eq.pes, eq.capa, empunhada)
}

/** Os atributos de tudo o que o herói tem equipado, somados. */
fun Equipamento.atributos(): Atributos {
    var total = Atributos.NENHUM
    fun somar(v: Vestido?, espaco: Espaco) {
        if (v != null) total += Forca.daArmadura(v.conjunto.linha, espaco, v.tier)
    }
    somar(cabeca, Espaco.CABECA)
    somar(peito, Espaco.PEITO)
    somar(pes, Espaco.PES)
    somar(capa, Espaco.CAPA)
    arma?.let { total += if (it.arma.temTier) Forca.daArma(it.arma.tipo, it.tier) else Forca.FORCADO }
    return total
}

/** A habilidade da peça de peito vestida, se houver. */
fun Equipamento.ativa(): Ativa? = peito?.let { Efeitos.doConjunto(it.conjunto).peito }

/** As passivas de tudo o que está equipado: cabeça, pés, capa e a arma. */
fun Equipamento.passivas(): List<Passiva> = listOfNotNull(
    cabeca?.let { Efeitos.doConjunto(it.conjunto).cabeca },
    pes?.let { Efeitos.doConjunto(it.conjunto).pes },
    capa?.let { Efeitos.doConjunto(it.conjunto).capa },
    arma?.let { Efeitos.daArma(it.arma) },
)
