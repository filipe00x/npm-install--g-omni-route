package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O que os pés levantam do chão: poeira na estrada, folhinhas na grama, pétalas nas flores, espigas no trigal; na neve,
 * na areia e na lama ficam as pegadas, e na água rasa, os anéis. O mato alto cobre as pernas de quem entra nele, e a
 * água, os pés.
 */
internal class PassosNoChao(private val mapa: MapaRegiao) {
    private class Pisada(val x: Float, val y: Float, val solo: Solo, val nasceu: Float, val lado: Int, val direcao: Direcao, val semente: Int)

    private class Andante(var x: Float, var y: Float) {
        var falta = 0f
        var lado = 1
    }

    private val pisadas = ArrayDeque<Pisada>()
    private val andantes = HashMap<Any, Andante>()
    private var conta = 0

    /** Os tiles de ponte: quem passa por cima deles não pisa na água que corre embaixo. */
    private val pontes: Set<Pair<Int, Int>> = buildSet {
        for (o in mapa.objetos) if (o.tipo == TipoDeObjeto.PONTE) {
            for (l in o.linha until o.linha + o.alturaTiles) for (c in o.coluna until o.coluna + o.larguraTiles) add(c to l)
        }
    }

    private fun solo(x: Float, y: Float): Solo {
        val c = (x / TILE).toInt()
        val l = (y / TILE).toInt()
        return if (c to l in pontes) Solo.MADEIRA else mapa.terreno[c, l]
    }

    /** [quem] está agora em ([x], [y]), no segundo [t]: a cada passo que ele anda, o chão responde. */
    fun andou(quem: Any, x: Float, y: Float, direcao: Direcao, t: Float) {
        val a = andantes.getOrPut(quem) { Andante(x, y) }
        val andado = abs(x - a.x) + abs(y - a.y)
        a.x = x
        a.y = y
        // Um salto (a passagem para outro lugar) não é um passo.
        if (andado == 0f || andado > TILE) return
        a.falta -= andado
        if (a.falta > 0f) return
        a.falta = PASSO
        a.lado = -a.lado
        pisadas.addLast(Pisada(x, y, solo(x, y), t, a.lado, direcao, conta++))
        while (pisadas.size > MAXIMO) pisadas.removeFirst()
    }

    /** As pegadas e a poeira, rente ao chão: ficam embaixo de quem anda. */
    fun noChao(p: Pincel, t: Float) {
        while (pisadas.isNotEmpty() && t - pisadas.first().nasceu > DURACAO_DA_PEGADA) pisadas.removeFirst()
        for (s in pisadas) {
            val idade = t - s.nasceu
            if (idade < 0f) continue
            corDaPegada(s.solo)?.let { pegada(p, s, idade, it) }
            corDaPoeira(s.solo)?.let { if (idade < DURACAO_DA_POEIRA) poeira(p, s, idade / DURACAO_DA_POEIRA, it) }
            if (s.solo == Solo.AGUA && idade < DURACAO_DO_ANEL) {
                val k = idade / DURACAO_DO_ANEL
                Cinema.anel(p, s.x.roundToInt(), s.y.roundToInt() - 1, 4f + 8f * k, 2f + 3.5f * k, 1f, Cor.comAlfa(mapa.terreno.bioma.agua[4], (210 * (1f - k)).toInt()))
            }
        }
    }

    /** As folhinhas, as pétalas e as espigas que pulam dos pés. */
    fun porCima(p: Pincel, t: Float) {
        for (s in pisadas) {
            val k = (t - s.nasceu) / DURACAO_DAS_FOLHAS
            if (k !in 0f..1f) continue
            val cores = when (s.solo) {
                Solo.GRAMA -> listOf(mapa.terreno.bioma.grama[4], mapa.terreno.bioma.grama[3])
                Solo.FLORES -> mapa.terreno.bioma.petalas
                Solo.TRIGO -> listOf(mapa.terreno.bioma.mato[3], mapa.terreno.bioma.mato[2], mapa.terreno.bioma.mato[3])
                Solo.AGUA -> listOf(mapa.terreno.bioma.agua[4], mapa.terreno.bioma.agua[4], mapa.terreno.bioma.agua[3])
                else -> continue
            }
            // Na Tundra, a "grama" do lugar é a neve: as folhinhas viram flocos.
            for ((i, cor) in cores.withIndex()) {
                val h = ruido(s.semente, i, 17)
                val vx = (h.mod(17) - 8) * 0.9f
                val alto = 5f + (h / 17).mod(5)
                val x = s.x + s.lado * 2 + vx * k
                val y = s.y - 1f - 4f * alto * k * (1f - k)
                p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(cor, (255 * (1f - k * k)).toInt()))
                if (s.solo == Solo.TRIGO) p.ponto(x.roundToInt() + (if (h % 2 == 0) 1 else -1), y.roundToInt() - 1, Cor.comAlfa(cor, (200 * (1f - k)).toInt()))
            }
        }
    }

    private fun pegada(p: Pincel, s: Pisada, idade: Float, cor: Int) {
        val some = ((DURACAO_DA_PEGADA - idade) / 2f).coerceIn(0f, 1f)
        val tom = Cor.comAlfa(cor, (150 * some).toInt())
        val x = s.x.roundToInt()
        val y = s.y.roundToInt()
        if (s.direcao == Direcao.CIMA || s.direcao == Direcao.BAIXO) {
            p.linhaV(x + s.lado * 2, y - 1, 2, tom)
        } else {
            p.linhaH(x - 1, y - 1 + s.lado, 2, tom)
        }
    }

    private fun poeira(p: Pincel, s: Pisada, k: Float, cor: Int) {
        // A nuvem fica para trás de quem anda e se abre subindo.
        val (dx, dy) = when (s.direcao) {
            Direcao.ESQUERDA -> 1 to 0
            Direcao.DIREITA -> -1 to 0
            Direcao.CIMA -> 0 to 1
            Direcao.BAIXO -> 0 to -1
        }
        val a = (170 * (1f - k)).toInt()
        val x = s.x + dx * (2f + 4f * k)
        val y = s.y + dy * (1f + 3f * k) - 2.5f * k
        p.circuloCheio((x + s.lado * 2).roundToInt(), y.roundToInt(), (0.6f + 1.8f * k).roundToInt(), Cor.comAlfa(cor, a))
        p.circuloCheio((x - s.lado * (1f + 2f * k)).roundToInt(), (y + 1f).roundToInt(), (0.4f + 1.2f * k).roundToInt(), Cor.comAlfa(cor, a * 2 / 3))
    }

    private fun corDaPegada(s: Solo): Int? = when (s) {
        Solo.NEVE -> PEGADA_NA_NEVE
        Solo.AREIA -> mapa.terreno.bioma.areia[0]
        Solo.LAMA -> mapa.terreno.bioma.terra[0]
        Solo.QUEIMADO -> Paleta.PRETO
        else -> null
    }

    private fun corDaPoeira(s: Solo): Int? = when (s) {
        Solo.CAMINHO, Solo.ARADA -> mapa.terreno.bioma.terra[3]
        Solo.AREIA -> mapa.terreno.bioma.areia[3]
        Solo.CASCALHO -> mapa.terreno.bioma.pedra[3]
        Solo.ROCHA -> mapa.terreno.bioma.pedra[2]
        Solo.QUEIMADO -> CINZA
        Solo.NEVE -> Paleta.BRANCO
        else -> null
    }

    /**
     * O mato alto na frente das pernas de quem está em ([x], [y]), com [meia] pixels para cada lado: o próprio chão,
     * desenhado por cima, com as pontas balançando. Ele cobre [alto] pixels do corpo.
     */
    fun matoNaFrente(p: Pincel, x: Int, y: Int, t: Float, meia: Int = 8, alto: Int = ALTURA_DO_MATO) {
        val chao = mapa.chao
        for (dx in -meia..meia) {
            val px = x + dx
            // Nas pontas do corpo o mato é mais baixo: ninguém fica dentro de um retângulo.
            val beira = if (abs(dx) > meia - 2) 1 else 0
            val ate = y - (alto - beira + ruido(px, 3, 29).mod(3) + if (sin(t * 5f + px * 0.6f) > 0.4f) 1 else 0)
            if (mapa.terreno[px.floorDiv(TILE), (y - 1).floorDiv(TILE)] != Solo.TRIGO) continue
            for (py in ate..y + 1) {
                if (px !in 0 until chao.largura || py !in 0 until chao.altura) continue
                p.ponto(px, py, if (py == ate) mapa.terreno.bioma.mato[3] else chao[px, py])
            }
        }
    }

    /** Se quem está em ([x], [y]) pisa no mato alto. */
    fun noMato(x: Float, y: Float) = solo(x, y) == Solo.TRIGO

    /** Se quem está em ([x], [y]) está com os pés na água (e não numa ponte). */
    fun naAgua(x: Float, y: Float) = solo(x, y) == Solo.AGUA

    /** A água na frente dos pés de quem está em ([x], [y]), com um anel em volta das pernas que abre e fecha. */
    fun aguaNaFrente(p: Pincel, x: Int, y: Int, t: Float, meia: Int = 5) {
        val chao = mapa.chao
        val agua = AguaViva(mapa, t)
        for (py in y - FUNDURA..y + 1) for (px in x - meia..x + meia) {
            if (px in 0 until chao.largura && py in 0 until chao.altura) p.ponto(px, py, agua.cor(px, py))
        }
        val abre = meia + 1.2f + 0.8f * sin(t * 3.2f + x * 0.1f)
        val claro = mapa.terreno.bioma.agua[4]
        // Só a metade da frente do anel: a de trás fica atrás do corpo.
        for (dx in -abre.roundToInt()..abre.roundToInt()) {
            val dy = sqrt((1f - (dx / abre) * (dx / abre)).coerceAtLeast(0f)) * 2.2f
            p.ponto(x + dx, (y - FUNDURA + dy).roundToInt(), Cor.comAlfa(claro, 200))
        }
        p.ponto(x - meia - 2, y - FUNDURA, Cor.comAlfa(claro, 130))
        p.ponto(x + meia + 2, y - FUNDURA, Cor.comAlfa(claro, 130))
    }

    private companion object {
        /** Pixels entre um passo e outro. */
        const val PASSO = 9f
        const val MAXIMO = 90
        const val DURACAO_DA_PEGADA = 6f
        const val DURACAO_DA_POEIRA = 0.42f
        const val DURACAO_DAS_FOLHAS = 0.45f
        const val DURACAO_DO_ANEL = 0.6f
        const val ALTURA_DO_MATO = 4

        /** Quantos pixels das pernas a água rasa cobre. */
        const val FUNDURA = 4

        val PEGADA_NA_NEVE = Cor.rgb(0x7C98BC)
        val CINZA = Cor.rgb(0x8A8088)
    }
}
