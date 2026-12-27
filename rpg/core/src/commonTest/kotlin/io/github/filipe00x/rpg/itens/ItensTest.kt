package io.github.filipe00x.rpg.itens

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ItensTest {

    @Test
    fun armadurasDaMesmaLinhaTemOsMesmosAtributos() {
        for (linha in LinhaDeArmadura.entries) {
            val conjuntos = Conjunto.entries.filter { it.linha == linha }
            assertEquals(7, conjuntos.size, "${linha.nome} deveria ter 7 conjuntos")
            for (espaco in Espaco.ARMADURA) {
                for (tier in Tier.entries) {
                    val atributos = conjuntos.map { ItemDeArmadura(it, espaco, tier).atributos }.toSet()
                    assertEquals(1, atributos.size, "${linha.nome}, ${espaco.nome}, ${tier.nome}: $atributos")
                }
            }
        }
    }

    @Test
    fun armasDoMesmoTipoTemOsMesmosAtributos() {
        for (tipo in TipoDeArma.entries) {
            val armas = Arma.entries.filter { it.temTier && it.tipo == tipo }
            assertEquals(7, armas.size, "${tipo.nome} deveria ter 7 armas")
            for (tier in Tier.entries) {
                val atributos = armas.map { ItemDeArma(it, tier).atributos }.toSet()
                assertEquals(1, atributos.size, "${tipo.nome}, ${tier.nome}: $atributos")
            }
        }
    }

    @Test
    fun oTierSoAumentaOsAtributos() {
        fun conferir(nome: String, porTier: List<Atributos>) {
            for (a in Atributo.entries) {
                val valores = porTier.map { abs(it[a]) }
                for (i in 1 until valores.size) {
                    assertTrue(valores[i] >= valores[i - 1], "$nome, ${a.nome}: $valores")
                }
                // Os números (não as porcentagens) crescem bem do T1 ao T8; o peso das placas não muda.
                if (!a.porcentagem && valores.first() > 0) assertTrue(valores.last() >= 4 * valores.first(), "$nome, ${a.nome}: $valores")
            }
        }
        for (linha in LinhaDeArmadura.entries) {
            for (espaco in Espaco.ARMADURA) {
                conferir("${linha.nome} ${espaco.nome}", Tier.entries.map { Forca.daArmadura(linha, espaco, it) })
            }
        }
        for (tipo in TipoDeArma.entries) conferir(tipo.nome, Tier.entries.map { Forca.daArma(tipo, it) })
        // As placas pesam igual em todos os tiers.
        assertEquals(-5, Equipamento.completo(Conjunto.CAVALEIRO, Tier.T8).atributos()[Atributo.VELOCIDADE])
    }

    @Test
    fun oConjuntoCompletoSomaAsQuatroPecas() {
        val placas = Equipamento.completo(Conjunto.CAVALEIRO, Tier.T1).atributos()
        assertEquals(Atributos.de(Atributo.VIDA to 1000, Atributo.DEFESA to 40, Atributo.RESISTENCIA to 12, Atributo.VELOCIDADE to -5), placas)
        val couro = Equipamento.completo(Conjunto.LOBO, Tier.T1).atributos()
        assertEquals(Atributos.de(Atributo.VIDA to 600, Atributo.DEFESA to 24, Atributo.CRITICO to 6, Atributo.ESQUIVA to 5, Atributo.VELOCIDADE to 2), couro)
        val tecido = Equipamento.completo(Conjunto.SABIO, Tier.T1).atributos()
        assertEquals(Atributos.de(Atributo.MAGIA to 60, Atributo.PODER_MAGICO to 26, Atributo.RESISTENCIA to 22, Atributo.DEFESA to 9), tecido)
        // A arma entra na conta, e o forcado é a mais fraca de todas.
        val comArma = Equipamento.completo(Conjunto.CAVALEIRO, Tier.T1, Arma.ESPADA_LONGA).atributos()
        assertEquals(20, comArma[Atributo.ATAQUE])
        assertEquals(8, Equipamento.INICIAL.atributos()[Atributo.ATAQUE])
    }

    @Test
    fun cadaConjuntoTemUmaAtivaETresPassivasProprias() {
        val ativas = Conjunto.entries.map { Efeitos.doConjunto(it).peito }
        assertEquals(21, ativas.map { it.nome }.toSet().size, "As 21 habilidades de peito têm nomes diferentes")
        for (a in ativas) assertTrue(a.recarga in 10..30, "${a.nome}: recarga de ${a.recarga} s")
        val passivas = Conjunto.entries.flatMap { c -> Espaco.ARMADURA.mapNotNull { Efeitos.doConjunto(c).passiva(it) } }
        assertEquals(63, passivas.size)
        assertEquals(63, passivas.map { it.nome }.toSet().size, "As 63 passivas têm nomes diferentes")
        assertEquals(63, passivas.map { it.descricao }.toSet().size, "As 63 passivas fazem coisas diferentes")
        // Só o peito tem habilidade ativa.
        for (c in Conjunto.entries) {
            for (e in Espaco.ARMADURA) {
                val item = ItemDeArmadura(c, e, Tier.T1)
                if (e == Espaco.PEITO) {
                    assertNotNull(item.ativa)
                    assertNull(item.passiva)
                } else {
                    assertNull(item.ativa)
                    assertNotNull(item.passiva)
                }
            }
        }
    }

    @Test
    fun cadaArmaTemUmBeneficioProprio() {
        val armas = Arma.entries.filter { it.temTier }
        assertEquals(70, armas.size)
        val beneficios = armas.map { assertNotNull(Efeitos.daArma(it), "${it.nome} sem benefício") }
        assertEquals(70, beneficios.map { it.nome }.toSet().size, "Os 70 benefícios têm nomes diferentes")
        assertEquals(70, beneficios.map { it.descricao }.toSet().size, "Os 70 benefícios fazem coisas diferentes")
        assertNull(Efeitos.daArma(Arma.FORCADO))
    }

    @Test
    fun nenhumNomeDeEfeitoSeRepete() {
        val nomes = Conjunto.entries.flatMap { c ->
            val e = Efeitos.doConjunto(c)
            listOf(e.peito.nome, e.cabeca.nome, e.pes.nome, e.capa.nome)
        } + Arma.entries.mapNotNull { Efeitos.daArma(it)?.nome }
        val repetidos = nomes.groupBy { it }.filterValues { it.size > 1 }.keys
        assertTrue(repetidos.isEmpty(), "Nomes repetidos: $repetidos")
        assertEquals(154, nomes.size)
    }

    @Test
    fun asDescricoesCabemNoRelogio() {
        val textos = Conjunto.entries.flatMap { c ->
            val e = Efeitos.doConjunto(c)
            listOf(e.peito.descricao, e.cabeca.descricao, e.pes.descricao, e.capa.descricao)
        } + Arma.entries.mapNotNull { Efeitos.daArma(it)?.descricao }
        for (t in textos) {
            assertTrue(t.length <= 120, "Texto longo demais para o relógio (${t.length}): $t")
            assertTrue(t.endsWith("."), "Falta o ponto final: $t")
        }
    }

    @Test
    fun cadaCidadeVendeNumTierIgualOuMaiorQueAAnterior() {
        val tiers = Loja.TODAS.map { it.tier }
        assertEquals(Regiao.COM_CIDADE.size, tiers.size)
        assertEquals(Tier.T1, tiers.first())
        assertEquals(Tier.T8, tiers.last())
        for (i in 1 until tiers.size) assertTrue(tiers[i] >= tiers[i - 1], "As lojas não podem descer de tier: $tiers")
        assertEquals(Tier.entries.toSet(), tiers.toSet(), "Todos os tiers são vendidos em alguma cidade")
        for (loja in Loja.TODAS) {
            // O herói chega na cidade já podendo usar o que ela vende.
            assertTrue(
                Forca.nivelMinimo(loja.tier) <= loja.regiao.niveis.first,
                "${loja.regiao.cidade}: o ${loja.tier.nome} pede nível ${Forca.nivelMinimo(loja.tier)}",
            )
        }
        assertEquals(10, Loja.TODAS.map { it.vendedor }.toSet().size, "Cada cidade tem o seu vendedor")
    }

    @Test
    fun aLojaVendeTudoNoTierDaCidade() {
        for (loja in Loja.TODAS) {
            val estoque = loja.estoque
            assertEquals(70 + 21 * 4, estoque.size)
            assertTrue(estoque.all { it.tier == loja.tier })
            for (tipo in TipoDeArma.entries) assertEquals(7, loja.armas(tipo).size)
            for (linha in LinhaDeArmadura.entries) assertEquals(28, loja.armaduras(linha).size)
        }
    }

    @Test
    fun osPrecosSobemComOTier() {
        for (espaco in Espaco.entries) {
            val precos = Tier.entries.map { Forca.preco(espaco, it) }
            for (i in 1 until precos.size) assertTrue(precos[i] > precos[i - 1], "${espaco.nome}: $precos")
        }
        // O peito custa mais que a cabeça, que custa mais que os pés e a capa.
        for (tier in Tier.entries) {
            assertTrue(Forca.preco(Espaco.PEITO, tier) > Forca.preco(Espaco.CABECA, tier))
            assertTrue(Forca.preco(Espaco.CABECA, tier) > Forca.preco(Espaco.PES, tier))
            assertEquals(Forca.preco(Espaco.PES, tier), Forca.preco(Espaco.CAPA, tier))
        }
    }

    @Test
    fun vestirTrocaSoOEspacoDaPeca() {
        val antes = Equipamento.completo(Conjunto.CAVALEIRO, Tier.T2, Arma.ESPADA_LONGA)
        val depois = ItemDeArmadura(Conjunto.LOBO, Espaco.PES, Tier.T5).vestirEm(antes)
        assertEquals(Conjunto.LOBO, depois.pes?.conjunto)
        assertEquals(Tier.T5, depois.pes?.tier)
        assertEquals(Conjunto.CAVALEIRO, depois.cabeca?.conjunto)
        assertEquals(Conjunto.CAVALEIRO, depois.peito?.conjunto)
        assertEquals(Conjunto.CAVALEIRO, depois.capa?.conjunto)
        assertEquals(Arma.ESPADA_LONGA, depois.arma?.arma)
        val comArco = ItemDeArma(Arma.ARCO_ELFICO, Tier.T3).empunharEm(depois)
        assertEquals(Arma.ARCO_ELFICO, comArco.arma?.arma)
        assertEquals(Conjunto.LOBO, comArco.pes?.conjunto)
        // O equipamento novo troca a habilidade do peito e as passivas.
        assertEquals("Escudo de Honra", comArco.ativa()?.nome)
        assertEquals(listOf("Coragem", "Caça em Matilha", "Última Defesa", "Pontaria Élfica"), comArco.passivas().map { it.nome })
    }

    @Test
    fun asArmasPedemProficienciaENivel() {
        assertEquals(1, ItemDeArma(Arma.ESPADA_LONGA, Tier.T1).proficienciaMinima)
        assertEquals(8, ItemDeArma(Arma.ESPADA_LONGA, Tier.T8).proficienciaMinima)
        assertEquals(1, ItemDeArmadura(Conjunto.SABIO, Espaco.CABECA, Tier.T1).nivelMinimo)
        assertEquals(635, ItemDeArmadura(Conjunto.SABIO, Espaco.CABECA, Tier.T8).nivelMinimo)
    }
}
