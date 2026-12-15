package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.jogo.Progressao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Confere que as provas dos dragões e a bênção seguem as regras da luta e da história. */
class DragoesTest {
    private val provas = ProvasDosDragoes.todas

    @Test
    fun cadaDragaoTemASuaProvaNoSeuCovil() {
        assertEquals(Dragao.entries.toList(), provas.map { it.dragao }, "Uma prova por dragão, na ordem das regiões")
        for (p in provas) {
            val d = p.dragao
            assertEquals(p, ProvasDosDragoes.de(d))
            assertEquals(d.covil, p.sala, "${d.nome}: a prova é no covil")
            assertTrue(p.nivel in d.regiao.niveis, "${d.nome}: nível ${p.nivel} fora de ${d.regiao.nome}")
            assertEquals(d.nome, d.personagem.nome, "${d.nome}: o dragão é o mesmo personagem das falas")
        }
        assertEquals(provas.map { it.nivel }.sorted(), provas.map { it.nivel }, "O nível sobe com as regiões")
        assertTrue(provas.last().nivel <= Progressao.NIVEIS_DO_ECLIPSE.first, "A última prova vem antes do Castelo do Eclipse")
        assertEquals(4, Dragao.entries.map { it.testa }.toSet().size, "Cada prova testa uma coisa diferente")
    }

    @Test
    fun aProvaAcabaNoBasta() {
        for (p in provas) {
            val nome = p.dragao.nome
            assertEquals(3, p.fases.size, "$nome: 2 fases e o Basta")
            assertEquals(100, p.fases.first().vida, nome)
            for ((a, b) in p.fases.zipWithNext()) assertTrue(b.vida in 1 until a.vida, "$nome: ${b.nome} começa com menos vida")
            val basta = p.fases.last()
            assertEquals(ProvasDosDragoes.BASTA, basta.vida, "$nome: para quando a vida chega a um terço")
            assertTrue(basta.nome.startsWith("Basta"), "$nome: a última fase é o Basta")
            assertTrue(!basta.ataca && p.golpesNaFase(p.fases.size).isEmpty(), "$nome: no Basta, o dragão para de lutar")
            assertTrue(p.fases.dropLast(1).all { it.ataca }, nome)
            assertTrue(p.golpes.any { it.fase == 2 } || p.bonus.any { it.fase == 2 }, "$nome: a fase 2 traz um golpe ou um bônus novo")
            assertTrue(p.golpes.all { it.fase in 1..2 } && p.bonus.all { it.fase in 1..2 }, nome)
        }
    }

    @Test
    fun oDragaoSeguraAForca() {
        for (p in provas) for (g in p.golpes) {
            val onde = "${p.dragao.nome}, ${g.nome}"
            assertTrue(g.danoTotal <= ProvasDosDragoes.DANO_MAXIMO, "$onde: o dragão segura a força (${g.danoTotal}%)")
            assertTrue(!g.drena, "$onde: dragão não rouba vida")
            assertTrue(g.recarga in 2..30, "$onde: recarga de ${g.recarga} s")
            if (g.forma == FormaDoAviso.NENHUMA) {
                assertEquals(0, g.dano, onde)
                assertEquals(MovimentoDaMarca.PARADA, g.movimento, onde)
                continue
            }
            assertTrue(g.forma != FormaDoAviso.COPIA, "$onde: só o Seraphel copia")
            // As mesmas regras de justiça das lutas com chefe.
            assertTrue(g.aviso >= 0.5f, "$onde: marca de ${g.aviso} s")
            if (g.dano >= 15) assertTrue(g.aviso >= 0.7f, "$onde: ${g.dano}% com ${g.aviso} s de marca")
            if (g.forma.grande) assertTrue(g.aviso >= 1.0f, "$onde: área grande com ${g.aviso} s de marca")
            if (g.forma == FormaDoAviso.METADE) assertTrue(g.aviso >= 1.4f, onde)
            if (g.forma == FormaDoAviso.ZONA) assertTrue(g.aviso >= 1.6f, onde)
            if (g.movimento.seMexe) assertTrue(g.aviso >= 0.8f, "$onde: uma marca que se mexe precisa de tempo")
            if (g.movimento == MovimentoDaMarca.FINTA) assertTrue(g.aviso >= 1.0f, "$onde: na finta, o herói precisa ver qual marca enche")
            if (g.dano == 0) assertTrue(g.condicoes.isNotEmpty(), onde)
        }
        for (p in provas) {
            val nome = p.dragao.nome
            assertTrue(p.golpes.size in 4..7, "$nome: ${p.golpes.size} golpes")
            assertTrue(p.golpesNaFase(1).size >= 3, "$nome: a primeira fase tem poucos golpes")
            assertTrue(p.golpesNaFase(1).any { it.dano > 0 && it.recarga <= 5 }, "$nome: precisa de um golpe frequente")
            assertTrue(p.golpes.any { it.forma.grande }, "$nome: precisa de um golpe grande")
            assertTrue(p.bonus.isNotEmpty(), nome)
        }
    }

    @Test
    fun cadaProvaTemASuaRegraEOSeuJeito() {
        val comuns = setOf(
            FormaDoAviso.CIRCULO to MovimentoDaMarca.PARADA,
            FormaDoAviso.LINHA to MovimentoDaMarca.PARADA,
            FormaDoAviso.LEQUE to MovimentoDaMarca.PARADA,
        )
        val dosChefes = LutasDeChefe.todas.flatMap { it.golpes }.map { it.forma to it.movimento }.toSet()
        val marcas = provas.associateWith { p ->
            p.golpes.filter { it.forma != FormaDoAviso.NENHUMA }.map { it.forma to it.movimento }.toSet()
        }
        for (p in provas) {
            val nome = p.dragao.nome
            for (t in listOf(p.terreno, p.regra, p.padrao, p.fraqueza)) assertTrue(t.isNotBlank(), nome)
            assertTrue(marcas.getValue(p).map { it.second }.toSet().size >= 3, "$nome: as marcas se mexem de poucos jeitos")
            assertTrue(ProvasDosDragoes.soDele(p).size >= 3, "$nome: precisa de 3 marcas que nenhum chefe nem dragão tem")
            // Fora as marcas dos monstros comuns, as marcas de um dragão são só dele.
            for (m in marcas.getValue(p) - comuns) {
                assertTrue(m !in dosChefes, "$nome: ${m.first.nome}, ${m.second.nome} já é de um chefe")
                val outros = provas.filter { it !== p && m in marcas.getValue(it) }
                assertTrue(outros.isEmpty(), "$nome: ${m.first.nome}, ${m.second.nome} também é de ${outros.map { it.dragao.nome }}")
            }
        }
    }

    @Test
    fun cadaClasseTemASuaVersaoComCadaDragao() {
        val todas = Especializacoes.todas
        assertEquals(TipoDeArma.entries.size * Dragao.entries.size, todas.size)
        assertEquals(todas.size, todas.map { it.nome }.toSet().size, "Os nomes das classes novas não se repetem")
        for (e in todas) {
            val onde = e.nome
            assertTrue(e.nome.endsWith(e.dragao.de), onde)
            assertTrue(e.nome.length <= 24, "$onde: nome comprido demais")
            assertEquals(EspacoDeHabilidade.SIMPLES, e.simples.espaco, onde)
            assertEquals(EspacoDeHabilidade.FORTE, e.forte.espaco, onde)
            assertEquals(Especializacoes.PROFICIENCIA, e.simples.proficiencia, onde)
            assertEquals(Especializacoes.PROFICIENCIA, e.forte.proficiencia, onde)
            // As mesmas recargas das habilidades da classe.
            assertTrue(e.simples.recarga in 4..6, "${e.simples.nome}: ${e.simples.recarga} s")
            assertTrue(e.forte.recarga in 8..18, "${e.forte.nome}: ${e.forte.recarga} s")
            for (t in listOf(e.bonus, e.simples.descricao, e.forte.descricao)) {
                assertTrue(t.length <= 120, "Texto longo demais para o relógio (${t.length}): $t")
                assertTrue(t.endsWith("."), "Falta o ponto final: $t")
            }
        }
        assertEquals(4, CoracoesDosDragoes.todos.map { it.nome }.toSet().size)
        for (c in CoracoesDosDragoes.todos) {
            for (t in listOf(c.nosGolpes, c.poder, c.naUlt, c.naArma, c.noFim)) assertTrue(t.endsWith("."), "${c.nome}: $t")
        }
    }

    @Test
    fun osNomesNaoSeRepetem() {
        val doHeroi = TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome } } +
            Arma.entries.map { Habilidades.ultDa(it).nome } +
            Conjunto.entries.flatMap { c ->
                val e = Efeitos.doConjunto(c)
                listOf(e.peito.nome, e.cabeca.nome, e.pes.nome, e.capa.nome)
            } +
            Arma.entries.mapNotNull { Efeitos.daArma(it)?.nome } +
            listOf("Prece", "Sentença", "Barriga cheia", "Juros")
        val dasClassesNovas = Especializacoes.todas.flatMap { listOf(it.simples.nome, it.forte.nome) }
        val dosChefes = LutasDeChefe.todas.flatMap { l -> l.golpes.map { it.nome } + l.bonus.map { it.nome } }
        val dosDragoes = provas.flatMap { p -> p.golpes.map { it.nome } + p.bonus.map { it.nome } }
        // Os nomes novos não se repetem entre si nem imitam os que já existem.
        val novos = dasClassesNovas + dosDragoes
        val repetidos = novos.groupBy { it.lowercase() }.filterValues { it.size > 1 }.keys
        assertTrue(repetidos.isEmpty(), "Nomes repetidos: $repetidos")
        val antigos = (doHeroi + dosChefes).map { it.lowercase() }.toSet()
        val iguais = novos.filter { it.lowercase() in antigos }
        assertTrue(iguais.isEmpty(), "Nomes que já existem: $iguais")
    }

    @Test
    fun aFonteDesenhaTodoOTexto() {
        val fonte = Fontes.normal
        val textos = buildList {
            for (d in Dragao.entries) for (t in listOf(d.nome, d.titulo, d.elemento, d.de, d.covil, d.testa)) add(d.nome to t)
            for (p in provas) {
                val onde = p.dragao.nome
                for (t in listOf(p.sala, p.terreno, p.regra, p.padrao, p.fraqueza)) add(onde to t)
                for (f in p.fases) { add(onde to f.nome); add(onde to f.descricao) }
                for (b in p.bonus) { add(onde to b.nome); add(onde to b.descricao) }
                for (g in p.golpes) { add(onde to g.nome); add(onde to g.descricao); add(onde to g.marca) }
            }
            for (c in CoracoesDosDragoes.todos) for (t in listOf(c.nome, c.nosGolpes, c.poder, c.naUlt, c.naArma, c.noFim)) add(c.nome to t)
            for (e in Especializacoes.todas) {
                for (t in listOf(e.nome, e.bonus, e.simples.nome, e.simples.descricao, e.forte.nome, e.forte.descricao)) add(e.nome to t)
            }
        }
        val faltando = textos.flatMap { (onde, t) -> t.filter { !fonte.tem(it) }.map { "$onde: '$it' em \"$t\"" } }
        assertTrue(faltando.isEmpty(), "Letras que a fonte não tem:\n" + faltando.joinToString("\n"))
    }
}
