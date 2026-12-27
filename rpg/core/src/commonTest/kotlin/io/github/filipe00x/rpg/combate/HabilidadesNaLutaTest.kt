package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** As duas habilidades de cada arma e as seis de cada classe, apertadas de verdade numa luta. */
class HabilidadesNaLutaTest {
    private val campo = MapaRegiao("Teste", "", Terreno.de((0 until 40).joinToString("\n") { ",".repeat(50) }), emptyList(), emptyList())
    private val x0 = 25 * TILE + TILE / 2f
    private val y0 = 20 * TILE + TILE / 2f

    private fun boneco(dx: Float, dy: Float) = Inimigo(Especie.BONECO, x0 + dx, y0 + dy * Aviso.ACHATAMENTO, nivel = 10).also { it.vida = AGUENTA }

    /** Ele na frente de três bonecos que aguentam tudo e não batem. */
    private fun luta(
        arma: Arma,
        montagem: Montagem = Montagem.DA_ARMA,
        monstros: List<Inimigo> = listOf(boneco(26f, 0f), boneco(40f, 16f), boneco(42f, -18f)),
        zonaX: Float = x0,
    ): Batalha {
        val h = Lutador("Teste", 10, arma.tipo, vidaMax = 1000, magiaMax = 50, x = x0, y = y0, simples = montagem.simples, forte = montagem.forte, arma = arma)
        val b = Batalha(campo, h, monstros, zonaX = zonaX, zonaY = y0, semente = 5)
        for (m in b.inimigos) m.recargas.fill(999f)
        h.faltaAtaque = 99f
        return b
    }

    private fun Batalha.andar(segundos: Float, c: Comando = Comando.NADA, cada: () -> Unit = {}) {
        repeat((segundos / PASSO).toInt()) {
            passo(PASSO, c)
            cada()
        }
    }

    /** Todas: as 142 das armas e as 60 das classes, com a arma que as usa. */
    private fun todas(): List<Triple<Arma, HabilidadeDeLuta, Montagem>> =
        Arma.entries.flatMap { a -> Habilidades.daArma(a).let { listOf(it.simples, it.forte) }.map { Triple(a, it, Montagem.DA_ARMA) } } +
            TipoDeArma.entries.flatMap { t ->
                Habilidades.daClasse(t).map { Triple(Habilidades.armaBasica(t), it, if (it.espaco == EspacoDeHabilidade.SIMPLES) Montagem(simples = it) else Montagem(forte = it)) }
            }

    @Test
    fun cadaArmaTemDuasSoDela() {
        val nomes = Arma.entries.flatMap { a -> Habilidades.daArma(a).let { listOf(it.simples.nome, it.forte.nome) } }
        assertEquals(142, nomes.size)
        val tomados = nomes + TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome } } + Arma.entries.map { Habilidades.ultDa(it).nome }
        assertEquals(emptySet(), tomados.groupBy { it }.filterValues { it.size > 1 }.keys, "Nomes repetidos")
        for (a in Arma.entries) {
            val (r, f) = Habilidades.daArma(a).let { it.simples to it.forte }
            assertEquals(EspacoDeHabilidade.SIMPLES, r.espaco)
            assertEquals(EspacoDeHabilidade.FORTE, f.espaco)
            assertTrue(r.recarga in 4..6, "${r.nome}: ${r.recarga} s")
            assertTrue(f.recarga in 9..15, "${f.nome}: ${f.recarga} s")
            for (h in listOf(r, f)) {
                assertTrue(h.nome.length <= 20, "Nome comprido: ${h.nome}")
                assertTrue(h.descricao.length <= 120, "Texto comprido (${h.descricao.length}): ${h.descricao}")
                assertTrue(h.descricao.endsWith("."), "Falta o ponto final: ${h.descricao}")
            }
        }
    }

    @Test
    fun asDaClasseTemEfeitoProprio() {
        for (t in TipoDeArma.entries) for (h in Habilidades.daClasse(t)) assertTrue(EfeitosDasClasses.tem(h.nome), "${h.nome} usa o efeito genérico")
    }

    @Test
    fun todasSaemGastamEFazemAlgumaCoisa() {
        for ((arma, h, m) in todas()) {
            val b = luta(arma, m)
            val heroi = b.heroi
            heroi.vida = 400
            val onde = "${h.nome} (${arma.nome})"
            val forte = h.espaco == EspacoDeHabilidade.FORTE
            val magia = heroi.magia
            b.passo(PASSO, if (forte) Comando(forte = true) else Comando(simples = true))
            assertEquals(h, b.habilidades.atual?.habilidade, "$onde não começou")
            assertEquals(magia - if (forte) Batalha.CUSTO_FORTE else Batalha.CUSTO_SIMPLES, heroi.magia, onde)
            assertTrue((if (forte) heroi.faltaForte else heroi.faltaSimples) > h.recarga - 0.2f, "$onde não entrou em recarga")
            var fez = false
            b.andar(8f) {
                fez = fez || b.inimigos.any { it.vida < AGUENTA } || heroi.vida > 400 || heroi.escudo > 0 || heroi.critico || heroi.x != x0 || Reforco.entries.any { b.ults.tem(it) }
                val fora = b.distanciaNaZona(heroi.x, heroi.y)
                assertTrue(fora <= Batalha.ZONA, "$onde levou o herói para fora da zona ($fora)")
            }
            assertTrue(fez, "$onde não fez nada")
            assertNull(b.habilidades.atual, "$onde não acabou")
            assertFalse(b.ults.ocupado, "$onde deixou o herói preso")
        }
    }

    @Test
    fun semNinguemPertoNaoSaiENaoGasta() {
        for ((arma, h, m) in todas()) {
            // As que saem no próprio herói não pedem alvo, e um tiro de arco cruza a zona inteira.
            if (h.coreografia.alcance <= 0f || h.coreografia.alcance > 100f) continue
            // Um em cada ponta da zona.
            val b = luta(arma, m, listOf(boneco(-132f, 0f)), zonaX = x0 - 66f)
            b.andar(0.5f)
            val magia = b.heroi.magia
            b.passo(PASSO, if (h.espaco == EspacoDeHabilidade.FORTE) Comando(forte = true) else Comando(simples = true))
            assertNull(b.habilidades.atual, "${h.nome} saiu sem ninguém ao alcance")
            assertEquals(magia, b.heroi.magia, h.nome)
            assertTrue(b.efeitos.any { it is Efeito.Numero && it.texto == "LONGE" }, "${h.nome} não avisou")
        }
    }

    @Test
    fun aEsquivaAntesDoContatoDevolveTudo() {
        val b = luta(Arma.ESPADA_LONGA)
        val magia = b.heroi.magia
        b.passo(PASSO, Comando(simples = true))
        assertNotNull(b.habilidades.atual)
        b.passo(PASSO, Comando(dx = -1f, esquivar = true))
        assertNull(b.habilidades.atual)
        assertEquals(magia, b.heroi.magia)
        assertEquals(0f, b.heroi.faltaSimples)
        assertTrue(b.inimigos.all { it.vida == AGUENTA })
    }

    @Test
    fun trocarDeArmaTrocaAsDuas() {
        for (t in TipoDeArma.entries) {
            val armas = Arma.entries.filter { it.tipo == t }
            val feitas = armas.map { a ->
                val b = luta(a)
                b.passo(PASSO, Comando(simples = true))
                b.habilidades.atual!!.habilidade.nome
            }
            assertEquals(armas.size, feitas.toSet().size, "$t: $feitas")
        }
    }

    private companion object {
        const val AGUENTA = 1_000_000
        const val PASSO = Batalha.PASSO
    }
}
