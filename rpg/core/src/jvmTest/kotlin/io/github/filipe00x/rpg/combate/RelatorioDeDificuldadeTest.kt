package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Contos
import io.github.filipe00x.rpg.jogo.Encontro
import io.github.filipe00x.rpg.jogo.Encontros
import io.github.filipe00x.rpg.jogo.Enredo
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.jogo.Passo
import io.github.filipe00x.rpg.jogo.Progressao
import io.github.filipe00x.rpg.mundo.Regiao
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.test.Test

/**
 * O relatório da dificuldade (as metas do D.1 do adendo): joga as lutas de cada região com cada classe e cada
 * perfil do [Piloto] e imprime, por região e por classe, quantas vence, quanto tempo leva, quanta vida perde e
 * quantas poções bebe. Não afirma nada e é demorado, então só roda pedido:
 *
 *     DIFICULDADE=/caminho/relatorio.txt gradle :core:jvmTest --tests '*RelatorioDeDificuldade*' --rerun
 *
 * (com DIFICULDADE=1, só imprime na saída do teste). PERFIS=MEDIO,PARADO escolhe os perfis do bloco de bandos, e
 * REGIOES=3,4 as regiões, pelo número (sem ela, todas as que já têm missões).
 */
class RelatorioDeDificuldadeTest {

    /** Uma luta do relatório: a região, o grupo (bando, missão, história, chefe), o nome, o nível do herói e o encontro. */
    private class Caso(val regiao: String, val grupo: String, val nome: String, val nivel: Int, val encontro: Encontro)

    private fun linha(t: TipoDeArma) = when {
        Progressao.magico(t) -> LinhaDeArmadura.TECIDO
        t == TipoDeArma.MARTELO -> LinhaDeArmadura.PLACAS
        else -> LinhaDeArmadura.COURO
    }

    /** O nível de herói com [d] de poder a menos que o [nivel] (d negativo: a mais). */
    private fun nivelComPoder(nivel: Int, d: Float): Int {
        val alvo = Progressao.poder(nivel) - d
        return (1000.0 * (alvo / 100.0).pow(1.5)).roundToInt().coerceIn(1, 1000)
    }

    private val lugarDoBandoNoVale = mapOf(
        "corvos" to (36f to 18f),
        "javalis" to (36f to 18f),
        "trigal" to (18f to 21f),
        "fogo" to (18f to 30f),
        "ronda" to (38f to 37f),
    )

    /** As regiões do relatório que têm missões contadas em [Contos] (o Vale tem as suas). */
    private val regioes: List<Regiao> by lazy {
        val pedidas = System.getenv("REGIOES")?.split(',')?.map { it.trim().toInt() }
        Regiao.entries.filter { (pedidas == null || it.numero in pedidas) && (it == Regiao.VALE_DO_TRIGO || Contos.da(it).missoes.isNotEmpty()) }
    }

    private fun nome(r: Regiao) = r.nome.split(' ').first().take(9)

    /** As lutas de par de cada região: os bandos (no lugar de uma missão da região) e as missões do quadro. */
    private fun dePar(): List<Caso> = buildList {
        if (Regiao.VALE_DO_TRIGO in regioes) for (b in Bandos.DO_VALE) {
            val (c, l) = lugarDoBandoNoVale[b.id] ?: (36f to 18f)
            val nivel = maxOf(b.nivelMinimo, b.monstros.maxOf { it.especie.nivel })
            add(Caso("Vale", "bando", b.id, nivel, b.encontro(Regiao.VALE_DO_TRIGO, c, l, c - 4f, l, nivel, 1)))
            add(Caso("Vale", "bando", "${b.id}@22", 22, b.encontro(Regiao.VALE_DO_TRIGO, c, l, c - 4f, l, 22, 1)))
        }
        if (Regiao.VALE_DO_TRIGO in regioes) for (m in Missoes.DO_VALE.filter { !it.principal }) add(Caso("Vale", "missão", m.id, m.nivel, m.encontro))
        for (r in regioes) if (r != Regiao.VALE_DO_TRIGO) {
            val contos = Contos.da(r)
            val lugares = contos.missoes.filter { !it.principal && it.encontro.noMapa == null }.map { it.encontro }
            for ((i, b) in contos.bandos.withIndex()) {
                val e = lugares[i % lugares.size]
                val nivel = maxOf(b.nivelMinimo, r.niveis.first + (r.teto - r.niveis.first) / 4)
                val c = 2f * e.zonaColuna - e.heroiColuna
                val l = 2f * e.zonaLinha - e.heroiLinha
                add(Caso(nome(r), "bando", b.id, nivel, b.encontro(r, c, l, e.heroiColuna, e.heroiLinha, nivel, 1)))
            }
            for (m in contos.missoes.filter { !it.principal }) add(Caso(nome(r), "missão", m.id, m.nivel, m.encontro))
        }
    }

    private fun chefes(): List<Caso> = buildList {
        for (r in regioes) Missoes.principal(r)?.let { add(Caso(nome(r), "chefe", it.id, it.nivel, it.encontro)) }
    }

    private fun historia(): List<Caso> = buildList {
        if (Regiao.VALE_DO_TRIGO in regioes) {
            add(Caso("Vale", "história", "javali (herói 1)", 1, Encontros.JAVALI))
            add(Caso("Vale", "história", "ataque (herói 1)", 1, Encontros.ATAQUE))
            add(Caso("Vale", "história", "ataque (herói 2)", 2, Encontros.ATAQUE))
        }
        for (p in Enredo.PASSOS.filterIsInstance<Passo.Luta>()) {
            val e = p.encontro
            if (e.regiao != Regiao.VALE_DO_TRIGO && e.regiao in regioes) add(Caso(nome(e.regiao), "história", e.id, e.nivel ?: e.regiao.niveis.first, e))
        }
    }

    private val pool = Executors.newFixedThreadPool(System.getenv("FIOS")?.toIntOrNull() ?: 2)

    /** Joga [sementes] lutas do [caso] com a [classe] e o [perfil], em paralelo com as outras. */
    private fun jogar(caso: Caso, classe: TipoDeArma, perfil: PerfilDoPiloto, sementes: Int, nivel: Int = caso.nivel): Future<Resumo> =
        pool.submit<Resumo> {
            varias(sementes) { s -> lutar(caso.encontro, heroiDePar(nivel, classe, linha(classe)), perfil, s) }
        }

    private fun linhaDoResumo(r: List<ResultadoDaLuta>): String {
        val v = r.count { it.venceu } * 100f / r.size
        val t = mediana(r.map { it.segundos })
        val d = r.map { it.dano }.average()
        val faixa = r.count { it.dano in 35f..80f } * 100f / r.size
        val p = r.map { it.pocoes }.average()
        return String.format("%4.0f %5.1f %5.0f %4.0f %4.2f", v, t, d, faixa, p)
    }

    @Test
    fun relatorioDeDificuldade() {
        val pedido = System.getenv("DIFICULDADE") ?: return
        val perfis = (System.getenv("PERFIS") ?: "MEDIO,INICIANTE,PARADO").split(',').map { PerfilDoPiloto.valueOf(it.trim()) }
        val classes = (System.getenv("CLASSES")?.split(',')?.map { TipoDeArma.valueOf(it.trim()) }) ?: TipoDeArma.entries
        val sementesDoPerfil = { p: PerfilDoPiloto -> if (p == PerfilDoPiloto.MEDIO) 8 else 4 }
        val inicio = System.nanoTime()
        // Aquece os mapas e os encontros num fio só (as caches não são para vários fios).
        val todos = dePar() + chefes() + historia()
        for (c in todos) c.encontro.inimigos()
        val texto = StringBuilder()
        texto.append("Cada célula: vitórias % | tempo mediano s | vida perdida média % | % das lutas com 35–80% | poções\n\n")
        // 1. As lutas de par, por região e por classe.
        val casos = dePar()
        val colunas = regioes.map { nome(it) } + "todas"
        for (perfil in perfis) {
            val porClasse = classes.associateWith { classe -> casos.map { caso -> caso to jogar(caso, classe, perfil, sementesDoPerfil(perfil)) } }
            texto.append("== Bandos e missões de par, ${perfil.name} (${sementesDoPerfil(perfil)} sementes por luta) ==\n")
            texto.append("classe".padEnd(16))
            for (r in colunas) texto.append(r.padEnd(30))
            texto.append('\n')
            val porRegiao = HashMap<String, MutableList<ResultadoDaLuta>>()
            for (classe in classes) {
                texto.append(classe.classe.padEnd(16))
                val daClasse = porClasse.getValue(classe).map { (caso, f) -> caso to f.get().lutas }
                for (r in colunas) {
                    val lutas = daClasse.filter { r == "todas" || it.first.regiao == r }.flatMap { it.second }
                    porRegiao.getOrPut(r) { ArrayList() } += lutas
                    texto.append(linhaDoResumo(lutas).padEnd(30))
                }
                texto.append('\n')
            }
            texto.append("todas".padEnd(16))
            for (r in colunas) texto.append(linhaDoResumo(porRegiao.getValue(r)).padEnd(30))
            texto.append("\n\n")
            // Os casos mais difíceis e mais fáceis (todas as classes juntas).
            val porCaso = casos.map { caso ->
                caso to classes.flatMap { classe -> porClasse.getValue(classe).first { it.first === caso }.second.get().lutas }
            }
            texto.append("por luta (todas as classes):\n")
            for ((caso, lutas) in porCaso) {
                texto.append("  ${caso.regiao} ${caso.grupo} ${caso.nome} (${caso.nivel})".padEnd(40)).append(linhaDoResumo(lutas)).append('\n')
            }
            texto.append('\n')
        }
        // 2. A história do prólogo, os chefes de área e o dL ±3.
        texto.append("== História, chefes e dL ==\n")
        val especiais = ArrayList<Pair<String, Future<Resumo>>>()
        for (caso in historia()) {
            for (perfil in listOf(PerfilDoPiloto.INICIANTE, PerfilDoPiloto.MEDIO)) {
                for (classe in classes) especiais += "${caso.nome} ${perfil.name}|${classe.classe}" to jogar(caso, classe, perfil, 6)
            }
        }
        for (caso in chefes()) {
            for (perfil in listOf(PerfilDoPiloto.PERFEITO, PerfilDoPiloto.MEDIO, PerfilDoPiloto.INICIANTE)) {
                for (classe in classes) especiais += "chefe ${caso.nome} ${perfil.name}|${classe.classe}" to jogar(caso, classe, perfil, 6)
            }
        }
        val paraDl = casos.filter { it.grupo == "bando" && (it.nome == "ronda@22" || it.nome.endsWith("matilha")) }
        for (caso in paraDl) {
            for ((rotulo, d) in listOf("dL+3" to 3f, "dL-3" to -3f)) {
                for (classe in classes) {
                    especiais += "$rotulo ${caso.nome} MEDIO|${classe.classe}" to
                        jogar(caso, classe, PerfilDoPiloto.MEDIO, 6, nivel = nivelComPoder(caso.nivel, d))
                }
            }
        }
        for ((nome, lista) in especiais.groupBy { it.first.substringBefore('|') }) {
            val lutas = lista.flatMap { it.second.get().lutas }
            texto.append("  ${nome.padEnd(36)}").append(linhaDoResumo(lutas))
            // As classes que mais perdem, para achar o caso injusto.
            val piores = lista.map { it.first.substringAfter('|') to it.second.get().vitorias }.sortedBy { it.second }.take(3)
            texto.append("   piores: ").append(piores.joinToString { "${it.first} ${it.second.roundToInt()}%" }).append('\n')
        }
        texto.append(String.format("\n(%.0f s)\n", (System.nanoTime() - inicio) / 1e9))
        pool.shutdown()
        println(texto)
        if (pedido != "1") File(pedido).writeText(texto.toString())
    }
}
