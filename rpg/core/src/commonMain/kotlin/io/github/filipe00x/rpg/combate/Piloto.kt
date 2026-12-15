package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TILE
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Um jogador automático que joga bem. Ele esquiva no último instante de dentro dos golpes marcados no chão
 * (a esquiva perfeita) e sai do fogo. Usa a ult e a forte quando elas pegam mais de um monstro, e a
 * simples sempre que dá. Quando não tem como esquivar, usa o escudo do peito. Com pouca vida, bebe a poção.
 * Para onde ele anda e quem ele persegue vem do [roteiro].
 *
 * Ele grava a luta de exemplo (os prints e o GIF) e joga nos testes de equilíbrio: jogando bem, dá para
 * ganhar? Um dia pode virar um botão AUTO.
 */
class Piloto(private val roteiro: List<Ordem> = emptyList()) {

    /**
     * A partir de [inicio] segundos de luta, andar na direção ([dx], [dy]) ou perseguir o monstro vivo mais
     * perto da [especie]. Sem direção nem espécie, ele fica parado e ataca quem chegar perto.
     */
    class Ordem(val inicio: Float, val dx: Float = 0f, val dy: Float = 0f, val especie: Especie? = null)

    /** O que fazer agora. */
    fun comando(b: Batalha): Comando {
        val h = b.heroi
        val ordem = roteiro.lastOrNull { it.inicio <= b.tempo + 1e-4f }
        val alvo = ordem?.especie?.let { e ->
            b.inimigos.filter { it.vivo && it.especie == e }.minByOrNull { distancia(h.x, h.y, it.x, it.y) }
        }
        val fuga = fuga(b)
        if (fuga != null) return Comando(fuga.first, fuga.second, esquivar = true, alvo = alvo)

        var dx = ordem?.dx ?: 0f
        var dy = ordem?.dy ?: 0f
        saidaDoFogo(b)?.let {
            dx = it.first
            dy = it.second
        }

        val vivos = b.inimigos.count { it.vivo }
        val ult = h.ultPronta && perto(b, Batalha.RAIO_DA_ULT) >= minOf(2, vivos)
        val forte = !ult && h.faltaForte <= 0f && h.magia >= Batalha.CUSTO_FORTE && perto(b, Batalha.RAIO_DA_FORTE) >= 2
        val m = b.alvo
        val simples = !ult && !forte && h.faltaSimples <= 0f && h.magia >= Batalha.CUSTO_SIMPLES &&
            m != null && b.aoAlcance(m, extra = 8f)
        val peito = h.recargaPeito > 0f && h.faltaPeito <= 0f && h.escudo == 0 && h.esquiva.cargas == 0 && ameacado(b)
        val pocao = h.pocoes > 0 && h.vida * 100 < h.vidaMax * POCAO_COM
        return Comando(dx, dy, simples = simples, forte = forte, ult = ult, peito = peito, pocao = pocao, alvo = alvo)
    }

    /** Quantos monstros acordados estão a até [raio] pixels (mais o tamanho deles). */
    private fun perto(b: Batalha, raio: Float) = b.inimigos.count {
        it.vivo && it.estado != Estado.DORMINDO && distancia(b.heroi.x, b.heroi.y, it.x, it.y) <= raio + it.raio
    }

    /** Se algum golpe marcado está para acertar o herói. */
    private fun ameacado(b: Batalha) = golpes(b).any { (aviso, falta) -> falta <= ESPERA * 2 && aviso.dentro(b.heroi.x, b.heroi.y) }

    /** Os golpes marcados no chão e quanto falta para cada um sair. */
    private fun golpes(b: Batalha): List<Pair<Aviso, Float>> = buildList {
        for (m in b.inimigos) m.aviso()?.let { add(it to m.faltaParaOGolpe) }
        for (t in b.tiros) t.aviso()?.let { add(it to t.faltaParaCair) }
    }

    /** A direção da esquiva, se é a hora: o herói está num golpe marcado que sai em [ESPERA] s ou menos. */
    private fun fuga(b: Batalha): Pair<Float, Float>? {
        val h = b.heroi
        if (h.arrancada > 0f || h.esquiva.cargas == 0) return null
        val (aviso, _) = golpes(b).firstOrNull { (aviso, falta) -> falta <= ESPERA && aviso.dentro(h.x, h.y) } ?: return null
        // A saída mais curta da área; se ali tem parede, fogo ou outra área, tenta os lados.
        val (sx, sy) = when (aviso) {
            is Aviso.Circulo -> direcao(h.x - aviso.cx, h.y - aviso.cy, if (h.esquerda) -1f else 1f, 0f)
            is Aviso.Linha -> {
                val (lx, ly) = direcao(aviso.x1 - aviso.x0, aviso.y1 - aviso.y0, 1f, 0f)
                // A perpendicular, para o lado em que o herói já está.
                val lado = (h.x - aviso.x0) * -ly + (h.y - aviso.y0) * lx
                if (lado >= 0f) -ly to lx else ly to -lx
            }
        }
        val avisos = golpes(b).map { it.first }
        for (giro in GIROS) {
            val c = cos(giro)
            val s = sin(giro)
            val dx = sx * c - sy * s
            val dy = sx * s + sy * c
            val x = h.x + dx * Esquiva.DISTANCIA
            val y = h.y + dy * Esquiva.DISTANCIA
            if (!b.campo.podePisar(x, y) || b.campo.fogo.queimando(Campo.tile(x), Campo.tile(y))) continue
            if (avisos.any { it.dentro(x, y) }) continue
            return dx to dy
        }
        return sx to sy
    }

    /** Pisando no fogo: a direção do tile vizinho mais perto que não queima. */
    private fun saidaDoFogo(b: Batalha): Pair<Float, Float>? {
        val h = b.heroi
        val col = Campo.tile(h.x)
        val lin = Campo.tile(h.y)
        if (!b.campo.fogo.queimando(col, lin)) return null
        var melhor: Pair<Float, Float>? = null
        var menor = Float.MAX_VALUE
        for (l in lin - 1..lin + 1) for (c in col - 1..col + 1) {
            if (!b.campo.livre(c, l) || b.campo.fogo.queimando(c, l)) continue
            val x = (c + 0.5f) * TILE
            val y = (l + 0.5f) * TILE
            val d = distancia(h.x, h.y, x, y)
            if (d < menor) {
                menor = d
                melhor = (x - h.x) to (y - h.y)
            }
        }
        return melhor
    }

    private fun direcao(dx: Float, dy: Float, padraoX: Float, padraoY: Float): Pair<Float, Float> {
        val n = sqrt(dx * dx + dy * dy)
        return if (n < 0.01f) padraoX to padraoY else (dx / n) to (dy / n)
    }

    companion object {
        /** Ele esquiva quando faltam até tantos segundos para o golpe: dentro da janela da esquiva perfeita. */
        const val ESPERA = 0.15f

        /** Bebe a poção com menos que esta porcentagem da vida. */
        const val POCAO_COM = 35

        /** Os giros tentados a partir da saída mais curta, em radianos: reto, os lados e para trás. */
        private val GIROS = listOf(0f, 0.6f, -0.6f, 1.2f, -1.2f, 1.9f, -1.9f, 3.14159f)
    }
}
