package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.Andarilho
import io.github.filipe00x.rpg.jogo.Direcao
import kotlin.math.abs

/** Um companheiro que anda atrás do herói. */
internal class Seguidor(val quem: Personagem, val andar: Andar) {
    var x = 0f
        internal set
    var y = 0f
        internal set
    var direcao = Direcao.BAIXO
        internal set

    /** Quanto ele já andou, em pixels: a fase do andar. */
    internal var andado = 0f
    var andando = false
        internal set

    /** O quadro do andar, no mesmo passo do herói. */
    val quadro: Int get() = if (andando) (andado / PIXELS_POR_QUADRO).toInt() % 4 else 0

    private companion object {
        const val PIXELS_POR_QUADRO = 9f
    }
}

/**
 * Os companheiros atrás do herói, em fila, cada um pisando onde ele pisou. Eles não ocupam lugar: o herói e os outros
 * passam por eles. Parado, cada um fica onde está e olha em volta de vez em quando.
 */
internal class Comitiva(val gente: List<Seguidor>, private val livre: (Int, Int) -> Boolean) {
    private class Pegada(val x: Float, val y: Float, val direcao: Direcao)

    /** Por onde o herói passou, do mais novo para o mais velho, a cada pixel. */
    private val trilha = ArrayDeque<Pegada>()

    /** Onde o herói estava da última vez, e quanto falta para a trilha ganhar o próximo pixel. */
    private var ultimoX = 0f
    private var ultimoY = 0f
    private var falta = 1f
    private var parado = 0f

    /** O herói está em ([x], [y]), virado para [direcao]. */
    fun acompanhar(x: Float, y: Float, direcao: Direcao, dt: Float) {
        if (gente.isEmpty()) return
        val andado = abs(x - ultimoX) + abs(y - ultimoY)
        if (trilha.isEmpty() || andado > 2 * TILE) {
            formarFila(x, y, direcao)
            return
        }
        if (andado > 0f) {
            // Uma pegada por pixel andado, para a distância entre um e outro ser sempre a mesma.
            var d = falta
            while (d <= andado) {
                val k = d / andado
                trilha.addFirst(Pegada(ultimoX + (x - ultimoX) * k, ultimoY + (y - ultimoY) * k, direcao))
                d += 1f
            }
            falta = d - andado
            ultimoX = x
            ultimoY = y
            while (trilha.size > (gente.size + 1) * DISTANCIA + TILE) trilha.removeLast()
            parado = 0f
        } else {
            parado += dt
        }
        for ((i, s) in gente.withIndex()) {
            val pegada = trilha.getOrNull((i + 1) * DISTANCIA) ?: trilha.last()
            val passo = abs(pegada.x - s.x) + abs(pegada.y - s.y)
            s.andando = passo > 0.01f
            s.andado += passo
            s.x = pegada.x
            s.y = pegada.y
            s.direcao = if (parado > ESPERA) olhando(i, pegada.direcao) else pegada.direcao
        }
    }

    /** Parado faz tempo, cada um olha para um lado na sua hora. */
    private fun olhando(i: Int, direcao: Direcao): Direcao {
        val vez = ((parado - ESPERA) / 1.7f + i * 0.61f).toInt()
        return when ((vez * 7 + i * 3).mod(5)) {
            0 -> Direcao.ESQUERDA
            1 -> Direcao.DIREITA
            2, 3 -> Direcao.BAIXO
            else -> direcao
        }
    }

    /** O herói acabou de aparecer: a fila se forma atrás dele, só por onde dá para pisar. */
    private fun formarFila(x: Float, y: Float, direcao: Direcao) {
        trilha.clear()
        trilha.addLast(Pegada(x, y, direcao))
        ultimoX = x
        ultimoY = y
        falta = 1f
        var c = (x / TILE).toInt()
        var l = (y / TILE).toInt()
        val pisados = mutableSetOf(c to l)
        var rumo = when (direcao) {
            Direcao.CIMA -> 0 to 1
            Direcao.BAIXO -> 0 to -1
            Direcao.ESQUERDA -> 1 to 0
            Direcao.DIREITA -> -1 to 0
        }
        repeat(gente.size + 1) {
            val opcoes = listOf(rumo, rumo.second to rumo.first, -rumo.second to -rumo.first, -rumo.first to -rumo.second)
            val vai = opcoes.firstOrNull { (dc, dl) -> (c + dc to l + dl) !in pisados && livre(c + dc, l + dl) } ?: return@repeat
            rumo = vai
            val x0 = Andarilho.centroX(c)
            val y0 = Andarilho.centroY(l)
            c += vai.first
            l += vai.second
            pisados += c to l
            // Quem está atrás olha para onde o herói foi: o contrário do caminho para trás.
            val olha = Direcao.de(-vai.first, -vai.second, direcao)
            for (i in 1..TILE) trilha.addLast(Pegada(x0 + vai.first * i, y0 + vai.second * i, olha))
        }
        for ((i, s) in gente.withIndex()) {
            val pegada = trilha.getOrNull((i + 1) * DISTANCIA) ?: trilha.last()
            s.x = pegada.x
            s.y = pegada.y
            s.direcao = pegada.direcao
            s.andando = false
        }
        parado = 0f
    }

    companion object {
        /** Pixels entre um e outro na fila. */
        const val DISTANCIA = 17

        /** Segundos parados até começarem a olhar em volta. */
        private const val ESPERA = 2.2f
    }
}
