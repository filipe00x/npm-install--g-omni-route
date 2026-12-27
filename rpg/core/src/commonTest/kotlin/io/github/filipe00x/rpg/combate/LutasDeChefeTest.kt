package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Posto
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.jogo.Progressao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Confere que as lutas com os chefes seguem as regras da luta e da história. */
class LutasDeChefeTest {
    private val lutas = LutasDeChefe.todas

    @Test
    fun cadaChefeTemASuaLutaMenosORhazor() {
        assertNull(LutasDeChefe.de(Chefe.RHAZOR), "O Rhazor não tem luta: o Leonel luta no lugar dele")
        assertEquals(Chefe.entries - Chefe.RHAZOR, lutas.map { it.chefe }, "Uma luta por chefe, na ordem dos castelos")
        for (l in lutas) assertEquals(l, LutasDeChefe.de(l.chefe))
    }

    @Test
    fun osNiveisSobemComOsCastelos() {
        assertEquals(lutas.map { it.nivel }.sorted(), lutas.map { it.nivel })
        for (arqui in lutas.filter { it.chefe.posto == Posto.ARQUIDEMONIO }) {
            val altos = lutas.filter { it.chefe.posto == Posto.ALTO_DEMONIO && it.chefe.pecado == arqui.chefe.pecado }
            // Na Ira, os dois são a Skarna e o Leonel, que luta no lugar do Rhazor.
            assertEquals(2, altos.size, arqui.chefe.nome)
            assertTrue(altos.all { it.nivel < arqui.nivel }, "${arqui.chefe.nome} fica no topo, depois dos Altos Demônios")
        }
        assertTrue(lutas.last().nivel in Progressao.NIVEIS_DO_ECLIPSE, "O Diabolus fica no Castelo do Eclipse")
    }

    @Test
    fun osAltosDemoniosTem2FasesEOsOutros3() {
        for (l in lutas) {
            val nome = l.chefe.nome
            assertEquals(if (l.chefe.posto == Posto.ALTO_DEMONIO) 2 else 3, l.fases.size, nome)
            assertEquals(100, l.fases.first().vida, "$nome: a primeira fase começa com a vida cheia")
            for ((a, b) in l.fases.zipWithNext()) assertTrue(b.vida in 1 until a.vida, "$nome: ${b.nome} começa com menos vida")
            for ((i, f) in l.fases.withIndex()) {
                if (i == 0 || !f.ataca) continue
                val novidade = l.golpes.any { it.fase == i + 1 } || l.bonus.any { it.fase == i + 1 }
                assertTrue(novidade, "$nome: a fase ${f.nome} traz um golpe ou um bônus novo")
            }
            assertTrue(l.golpes.all { it.fase in 1..l.fases.size }, nome)
            assertTrue(l.bonus.all { it.fase in 1..l.fases.size }, nome)
        }
        val paradas = lutas.flatMap { l -> l.fases.filter { !it.ataca }.map { l.chefe } }
        assertEquals(listOf(Chefe.DIABOLUS), paradas, "Só o Diabolus para de lutar, no fim")
        assertTrue(LutasDeChefe.de(Chefe.DIABOLUS)!!.golpesNaFase(3).isEmpty())
    }

    @Test
    fun cadaChefeTemDe4a7GolpesUmBonusEUmPontoFraco() {
        for (l in lutas) {
            val nome = l.chefe.nome
            assertTrue(l.golpes.size in 4..7, "$nome: ${l.golpes.size} golpes")
            assertTrue(l.bonus.isNotEmpty(), "$nome: sem bônus")
            assertTrue(l.fraqueza.isNotBlank(), "$nome: sem ponto fraco")
            val primeira = l.golpesNaFase(1)
            assertTrue(primeira.size >= 3, "$nome: a primeira fase tem ${primeira.size} golpes")
            assertTrue(primeira.any { it.dano > 0 && it.recarga <= 5 }, "$nome: precisa de um golpe frequente, para não ficar parado")
            assertTrue(l.golpes.any { it.forma.grande }, "$nome: os chefes têm ataques grandes, como chuvas e meias zonas")
        }
    }

    @Test
    fun quantoMaisForteOGolpeMaisTempoParaFugir() {
        for (l in lutas) for (g in l.golpes) {
            val onde = "${l.chefe.nome}, ${g.nome}"
            assertTrue(g.recarga in 2..30, "$onde: recarga de ${g.recarga} s")
            assertTrue(g.vezes >= 1, onde)
            if (g.forma == FormaDoAviso.NENHUMA || g.forma == FormaDoAviso.COPIA) {
                assertEquals(MovimentoDaMarca.PARADA, g.movimento, "$onde: a cópia é igual à do herói, e sem marca não há o que mexer")
            }
            if (g.forma == FormaDoAviso.NENHUMA) {
                assertEquals(0, g.dano, "$onde: sem marca, não machuca")
                assertEquals(0f, g.aviso, onde)
                continue
            }
            assertTrue(g.aviso >= 0.5f, "$onde: marca de ${g.aviso} s")
            if (g.dano >= 15) assertTrue(g.aviso >= 0.7f, "$onde: ${g.dano}% com ${g.aviso} s de marca")
            if (g.dano >= 25) assertTrue(g.aviso >= 1.2f, "$onde: ${g.dano}% com ${g.aviso} s de marca")
            if (g.forma.grande) assertTrue(g.aviso >= 1.0f, "$onde: área grande com ${g.aviso} s de marca")
            if (g.forma == FormaDoAviso.METADE) assertTrue(g.aviso >= 1.4f, "$onde: atravessar meia zona leva tempo")
            if (g.forma == FormaDoAviso.ZONA) assertTrue(g.aviso >= 1.6f, "$onde: chegar ao abrigo leva tempo")
            if (g.movimento.seMexe) assertTrue(g.aviso >= 0.8f, "$onde: uma marca que se mexe precisa de tempo para o herói ler o caminho")
            if (g.movimento == MovimentoDaMarca.FINTA) assertTrue(g.aviso >= 1.0f, "$onde: na finta, o herói precisa ver qual marca enche")
            if (g.movimento == MovimentoDaMarca.EM_ORDEM) {
                val varias = g.vezes > 1 || g.forma in setOf(FormaDoAviso.CHUVA, FormaDoAviso.LINHAS, FormaDoAviso.XADREZ)
                assertTrue(varias, "$onde: em ordem, precisa de várias marcas com números")
            }
            if (g.forma == FormaDoAviso.FIO) assertTrue(g.drena, "$onde: o fio rouba vida enquanto está ligado")
            assertTrue(g.danoTotal <= 33, "$onde: nenhum golpe tira mais de um terço da vida (${g.danoTotal}%)")
            if (g.drena) assertTrue(g.dano in 1..6, "$onde: drena ${g.dano}% por segundo")
            if (g.dano == 0) assertTrue(g.condicoes.isNotEmpty(), "$onde: um golpe sem dano precisa fazer alguma coisa")
        }
        val maisCurta = lutas.flatMap { it.golpes }.filter { it.forma != FormaDoAviso.NENHUMA }.minOf { it.aviso }
        assertTrue(maisCurta * LutasDeChefe.AVISO_NO_RELOGIO >= 0.6f, "No relógio, nenhuma marca dura menos de 0,6 s")
    }

    @Test
    fun todasAsFormasOsMovimentosEAsCondicoesSaoUsados() {
        val golpes = lutas.flatMap { it.golpes }
        for (f in FormaDoAviso.entries) assertTrue(golpes.any { it.forma == f }, "Ninguém usa a forma ${f.nome}")
        for (m in MovimentoDaMarca.entries) assertTrue(golpes.any { it.movimento == m }, "Ninguém usa o movimento ${m.nome}")
        for (c in Condicao.entries) assertTrue(golpes.any { c in it.condicoes }, "Ninguém causa ${c.nome}")
    }

    @Test
    fun cadaChefeLutaDoSeuJeito() {
        // As marcas dos monstros comuns, paradas, podem se repetir. As outras marcam o jeito de cada chefe.
        val comuns = setOf(
            FormaDoAviso.CIRCULO to MovimentoDaMarca.PARADA,
            FormaDoAviso.LINHA to MovimentoDaMarca.PARADA,
            FormaDoAviso.LEQUE to MovimentoDaMarca.PARADA,
        )
        val marcas = lutas.associateWith { l ->
            l.golpes.filter { it.forma != FormaDoAviso.NENHUMA }.map { it.forma to it.movimento }.toSet()
        }
        for (l in lutas) {
            val nome = l.chefe.nome
            assertTrue(l.padrao.isNotBlank(), "$nome: sem padrão de ataque")
            val movimentos = marcas.getValue(l).map { it.second }.toSet()
            assertTrue(movimentos.size >= 3, "$nome: as marcas se mexem de só ${movimentos.size} jeitos")
            val so = LutasDeChefe.soDele(l)
            assertTrue(so.map { it.forma to it.movimento }.toSet().size >= 2, "$nome: precisa de 2 marcas que nenhum outro chefe tem")
        }
        for (marca in marcas.values.flatten().toSet() - comuns) {
            val quem = lutas.filter { marca in marcas.getValue(it) }
            assertTrue(quem.size <= 3, "${marca.first.nome}, ${marca.second.nome}: ${quem.map { it.chefe.nome }}")
            val porCastelo = quem.groupBy { it.chefe.pecado }.filter { it.value.size > 1 }
            assertTrue(porCastelo.isEmpty(), "${marca.first.nome}, ${marca.second.nome}: dois chefes do mesmo castelo, ${porCastelo.values.flatten().map { it.chefe.nome }}")
        }
    }

    @Test
    fun osNomesNaoSeRepetemNemImitamOsDoHeroi() {
        val doChefe = lutas.flatMap { l -> l.golpes.map { it.nome } + l.bonus.map { it.nome } }
        val repetidos = doChefe.groupBy { it.lowercase() }.filter { it.value.size > 1 }.keys
        assertTrue(repetidos.isEmpty(), "Nomes repetidos: $repetidos")
        val doHeroi = TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome } } +
            Arma.entries.map { Habilidades.ultDa(it).nome } +
            Conjunto.entries.flatMap { c ->
                val e = Efeitos.doConjunto(c)
                listOf(e.peito.nome, e.cabeca.nome, e.pes.nome, e.capa.nome)
            } +
            Arma.entries.mapNotNull { Efeitos.daArma(it)?.nome } +
            // Os bônus dos companheiros, no docs/HISTORIA.md.
            listOf("Prece", "Sentença", "Barriga cheia", "Juros")
        val iguais = doChefe.filter { n -> doHeroi.any { it.equals(n, ignoreCase = true) } }
        assertTrue(iguais.isEmpty(), "Nomes iguais aos do herói ou dos companheiros: $iguais")
        val doHeroiMinusculo = doHeroi.map { it.lowercase() }.toSet()
        for (c in Chefe.entries) assertTrue(c.nome.lowercase() !in doHeroiMinusculo, c.nome)
    }

    @Test
    fun osMomentosSaoDeQuemEstaNaLuta() {
        val companheiros = setOf(Personagem.AKARI, Personagem.KAZAN, Personagem.BERTA, Personagem.MOLL, Personagem.PIARO)
        for (l in lutas) {
            val m = l.momento ?: continue
            assertTrue(m.quem in companheiros, "${l.chefe.nome}: ${m.quem.nome} não luta ao lado do herói")
            assertTrue(m.fase in 1..l.fases.size, l.chefe.nome)
            if (m.quem == Personagem.PIARO) assertEquals(Chefe.DIABOLUS, l.chefe, "O Piaro só luta no Castelo do Eclipse")
        }
        assertTrue(LutasDeChefe.de(Chefe.LEONEL)!!.momento?.quem != Personagem.MOLL, "A Moll só entra no grupo no Ato II")
        // A cena de cada castelo, no docs/HISTORIA.md, é com um companheiro; a do Rei, com o Piaro.
        val doCastelo = mapOf(
            Chefe.KARZOG to Personagem.KAZAN, Chefe.VORAG to Personagem.BERTA, Chefe.MAMRAK to Personagem.MOLL,
            Chefe.LUCENDRA to Personagem.AKARI, Chefe.DIABOLUS to Personagem.PIARO,
        )
        for ((c, p) in doCastelo) assertEquals(p, LutasDeChefe.de(c)!!.momento?.quem, c.nome)
    }

    @Test
    fun aFonteDesenhaTodoOTexto() {
        val fonte = Fontes.normal
        val textos = buildList {
            for (l in lutas) {
                val onde = l.chefe.nome
                for (t in listOf(l.sala, l.terreno, l.padrao, l.fraqueza) + listOfNotNull(l.ajudantes, l.momento?.descricao)) add(onde to t)
                for (f in l.fases) { add(onde to f.nome); add(onde to f.descricao) }
                for (b in l.bonus) { add(onde to b.nome); add(onde to b.descricao) }
                for (g in l.golpes) { add(onde to g.nome); add(onde to g.descricao); add(onde to g.marca) }
            }
            for (f in FormaDoAviso.entries) { add("forma" to f.nome); add("forma" to f.descricao) }
            for (m in MovimentoDaMarca.entries) { add("movimento" to m.nome); add("movimento" to m.descricao) }
            for (c in Condicao.entries) { add("condição" to c.nome); add("condição" to c.descricao) }
        }
        val faltando = textos.flatMap { (onde, t) -> t.filter { !fonte.tem(it) }.map { "$onde: '$it' em \"$t\"" } }
        assertTrue(faltando.isEmpty(), "Letras que a fonte não tem:\n" + faltando.joinToString("\n"))
    }
}
