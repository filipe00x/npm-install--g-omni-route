package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Campo
import kotlin.math.abs
import kotlin.math.sign

/** Para onde alguém está virado no mapa. */
enum class Direcao(val dc: Int, val dl: Int) {
    BAIXO(0, 1),
    CIMA(0, -1),
    ESQUERDA(-1, 0),
    DIREITA(1, 0),
    ;

    companion object {
        /** A direção de um passo de ([dc], [dl]); na diagonal, vale a maior. */
        fun de(dc: Int, dl: Int, padrao: Direcao = BAIXO): Direcao = when {
            dc == 0 && dl == 0 -> padrao
            abs(dc) > abs(dl) -> if (dc > 0) DIREITA else ESQUERDA
            else -> if (dl > 0) BAIXO else CIMA
        }
    }
}

/**
 * Alguém que anda no mapa de tile em tile, como nos jogos de 16 bits, mas desenhado entre um tile e
 * outro: o herói e os moradores. [x] e [y] são os pés, em pixels do mapa; [coluna] e [linha], o tile
 * em que os pés estão (ou para onde estão indo). [velocidade] é em tiles por segundo.
 */
class Andarilho(coluna: Int, linha: Int, var velocidade: Float) {
    var coluna = coluna
        private set
    var linha = linha
        private set
    var x = centroX(coluna)
        private set
    var y = centroY(linha)
        private set
    var direcao = Direcao.BAIXO
    private val caminho = ArrayDeque<Pair<Int, Int>>()

    /** Segundos andando sem parar: a fase do andar (os quadros trocam 8 vezes por segundo). */
    var tempoAndando = 0f
        private set

    /** Se está entre um tile e outro, ou ainda tem caminho pela frente. */
    val andando: Boolean get() = caminho.isNotEmpty() || x != centroX(coluna) || y != centroY(linha)

    /** O fim do caminho de agora (ou o tile em que está, parado). */
    val destino: Pair<Int, Int> get() = caminho.lastOrNull() ?: (coluna to linha)

    /** O quadro do andar: 0 parado; andando, 0, 1, 0, 2... (veja [io.github.filipe00x.rpg.arte.Passos]). */
    val quadro: Int get() = if (!andando) 0 else (tempoAndando * QUADROS_POR_SEGUNDO).toInt() % 4

    /** Põe o andarilho direto no tile ([c], [l]), parado. */
    fun por(c: Int, l: Int) {
        caminho.clear()
        coluna = c
        linha = l
        x = centroX(c)
        y = centroY(l)
        tempoAndando = 0f
    }

    /** Troca o caminho: daqui, tile a tile, por [tiles] (sem o tile de agora). */
    fun seguir(tiles: List<Pair<Int, Int>>) {
        caminho.clear()
        caminho.addAll(tiles)
    }

    /** Para no próximo tile (termina o passo que já começou). */
    fun parar() {
        caminho.clear()
    }

    /** Anda [segundos]. Devolve true no instante em que chega ao fim do caminho. */
    fun atualizar(segundos: Float): Boolean {
        if (!andando) {
            tempoAndando = 0f
            return false
        }
        tempoAndando += segundos
        var resta = velocidade * TILE * segundos
        while (resta > 0f) {
            val alvoX = centroX(coluna)
            val alvoY = centroY(linha)
            val dx = alvoX - x
            val dy = alvoY - y
            val falta = abs(dx) + abs(dy)
            if (falta > 0f) {
                direcao = Direcao.de(dx.sign.toInt(), dy.sign.toInt(), direcao)
                if (falta <= resta) {
                    x = alvoX
                    y = alvoY
                    resta -= falta
                } else {
                    // Anda em linha reta (os caminhos são de tiles vizinhos: só um eixo muda).
                    x += dx.sign * minOf(abs(dx), resta)
                    y += dy.sign * minOf(abs(dy), resta)
                    resta = 0f
                }
            }
            if (x == alvoX && y == alvoY) {
                val proximo = caminho.removeFirstOrNull() ?: return true.also { tempoAndando = 0f }
                direcao = Direcao.de(proximo.first - coluna, proximo.second - linha, direcao)
                coluna = proximo.first
                linha = proximo.second
            }
        }
        return false
    }

    companion object {
        const val QUADROS_POR_SEGUNDO = 8f

        /** O meio do tile, onde ficam os pés. */
        fun centroX(c: Int) = c * TILE + TILE / 2f
        fun centroY(l: Int) = l * TILE + TILE - 3f
    }
}

/** Os caminhos no mapa, tile a tile, nos 4 sentidos. */
internal object Rotas {
    private val VIZINHOS = listOf(0 to 1, 0 to -1, -1 to 0, 1 to 0)

    /**
     * O caminho mais curto de [de] até [para], sem o primeiro tile; vazio se não há caminho ou se
     * [de] == [para]. [livre] diz se dá para pisar num tile (o campo e quem estiver no caminho).
     */
    fun entre(campo: Campo, de: Pair<Int, Int>, para: Pair<Int, Int>, livre: (Int, Int) -> Boolean = campo::livre): List<Pair<Int, Int>> {
        if (de == para) return emptyList()
        val colunas = campo.colunas
        val veioDe = IntArray(campo.colunas * campo.linhas) { -1 }
        fun i(c: Int, l: Int) = l * colunas + c
        val fila = ArrayDeque<Int>()
        val inicio = i(de.first, de.second)
        val fim = i(para.first, para.second)
        veioDe[inicio] = inicio
        fila += inicio
        while (fila.isNotEmpty()) {
            val t = fila.removeFirst()
            if (t == fim) break
            val c = t % colunas
            val l = t / colunas
            for ((dc, dl) in VIZINHOS) {
                val vc = c + dc
                val vl = l + dl
                if (!campo.dentro(vc, vl)) continue
                val v = i(vc, vl)
                if (veioDe[v] >= 0 || !livre(vc, vl)) continue
                veioDe[v] = t
                fila += v
            }
        }
        if (veioDe[fim] < 0) return emptyList()
        val caminho = mutableListOf<Pair<Int, Int>>()
        var t = fim
        while (t != inicio) {
            caminho += (t % colunas) to (t / colunas)
            t = veioDe[t]
        }
        return caminho.reversed()
    }

    /** O tile livre mais perto de ([c], [l]) que se alcança a partir de [de] (ele mesmo, se der). */
    fun pertoAlcancavel(campo: Campo, de: Pair<Int, Int>, c: Int, l: Int, livre: (Int, Int) -> Boolean = campo::livre): Pair<Int, Int>? {
        val alcance = alcancaveis(campo, de, livre)
        var melhor: Pair<Int, Int>? = null
        var menor = Int.MAX_VALUE
        for (t in alcance) {
            val d = abs(t % campo.colunas - c) + abs(t / campo.colunas - l)
            if (d < menor) {
                menor = d
                melhor = (t % campo.colunas) to (t / campo.colunas)
            }
        }
        return melhor
    }

    /** Os tiles (pelo índice linha × colunas + coluna) que se alcançam a pé a partir de [de]. */
    fun alcancaveis(campo: Campo, de: Pair<Int, Int>, livre: (Int, Int) -> Boolean = campo::livre): Set<Int> {
        val colunas = campo.colunas
        val vistos = HashSet<Int>()
        val fila = ArrayDeque(listOf(de.second * colunas + de.first))
        vistos += fila.first()
        while (fila.isNotEmpty()) {
            val t = fila.removeFirst()
            val c = t % colunas
            val l = t / colunas
            for ((dc, dl) in VIZINHOS) {
                val vc = c + dc
                val vl = l + dl
                if (!campo.dentro(vc, vl) || !livre(vc, vl)) continue
                val v = vl * colunas + vc
                if (vistos.add(v)) fila += v
            }
        }
        return vistos
    }
}
