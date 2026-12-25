package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Encontro
import io.github.filipe00x.rpg.jogo.Encontros
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.mundo.Regiao
import java.io.File
import kotlin.test.Test

/**
 * O relatório de equilíbrio: joga muitas lutas com cada perfil do [Piloto] e imprime a mediana de cada caso,
 * para afinar as tabelas. Não afirma nada e é demorado, então só roda pedido:
 *
 *     BALANCO=/caminho/relatorio.txt gradle :core:jvmTest --tests '*RelatorioDeBalanco*' --rerun
 *
 * (com BALANCO=1, só imprime na saída do teste).
 */
class RelatorioDeBalancoTest {

    /** Um caso do relatório: o nome, o nível do herói e o encontro. */
    private class Caso(val nome: String, val nivel: Int, val encontro: Encontro)

    private class Heroi(val nome: String, val tipo: TipoDeArma, val linha: LinhaDeArmadura)

    private val herois = listOf(
        Heroi("Espada+Couro", TipoDeArma.ESPADA, LinhaDeArmadura.COURO),
        Heroi("Martelo+Placas", TipoDeArma.MARTELO, LinhaDeArmadura.PLACAS),
        Heroi("Cajado+Tecido", TipoDeArma.CAJADO, LinhaDeArmadura.TECIDO),
        Heroi("Arco+Couro", TipoDeArma.ARCO, LinhaDeArmadura.COURO),
    )

    /** Onde cada bando do Vale aparece no relatório: o meio do bando, em tiles. O herói chega pela esquerda. */
    private val lugarDoBando = mapOf(
        "corvos" to (36f to 18f),
        "javalis" to (36f to 18f),
        "trigal" to (18f to 21f),
        "fogo" to (18f to 30f),
        "ronda" to (38f to 37f),
    )

    private fun casos(): List<Caso> = buildList {
        for (e in listOf(Encontros.TREINO, Encontros.JAVALI, Encontros.ATAQUE)) {
            add(Caso("história ${e.id}", e.monstros.maxOf { it.especie.nivel }, e))
        }
        for (b in Bandos.DO_VALE) {
            val (c, l) = lugarDoBando[b.id] ?: (36f to 18f)
            val nivel = maxOf(b.nivelMinimo, b.monstros.maxOf { it.especie.nivel })
            add(Caso("bando ${b.id}", nivel, b.encontro(Regiao.VALE_DO_TRIGO, c, l, c - 4f, l, nivel, 1)))
        }
        for (m in Missoes.DO_VALE) add(Caso("missão ${m.id}", m.nivel, m.encontro))
    }

    @Test
    fun relatorioDeBalanco() {
        val pedido = System.getenv("BALANCO") ?: return
        val texto = buildString {
            append("caso (nível)".padEnd(28)).append("perfil".padEnd(10))
            for (h in herois) append(h.nome.padEnd(30))
            append('\n')
            append(" ".repeat(38))
            for (h in herois) append("vit%  seg (máx)   dano% poç ult ".padEnd(30))
            append('\n')
            for (caso in casos()) {
                for (perfil in PerfilDoPiloto.entries) {
                    append("${caso.nome} (${caso.nivel})".padEnd(28)).append(perfil.name.padEnd(10))
                    for (h in herois) {
                        val r = varias(sementesDo(perfil)) { s ->
                            lutar(caso.encontro, heroiDePar(caso.nivel, h.tipo, h.linha), perfil, s)
                        }
                        append(
                            String.format(
                                "%3.0f %5.1f (%5.1f) %5.0f %3.1f %3.1f ",
                                r.vitorias, r.segundos, r.maisLonga, r.dano, r.pocoes, r.ults,
                            ).padEnd(30),
                        )
                    }
                    append('\n')
                }
            }
        }
        println(texto)
        if (pedido != "1") File(pedido).writeText(texto)
    }
}
