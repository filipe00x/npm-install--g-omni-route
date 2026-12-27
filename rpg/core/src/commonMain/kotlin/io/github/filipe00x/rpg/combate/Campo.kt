package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sqrt

/**
 * O terreno de uma luta. A luta acontece no próprio mapa da região, então tudo o que está nele conta:
 *
 * - **caminho:** todo mundo anda 15% mais rápido;
 * - **trigo e arbustos:** escondem quem está dentro e pegam fogo;
 * - **água rasa** (a beira do lago e do rio): deixa 40% mais lento e apaga a queimadura;
 * - **água funda** (o meio): ninguém atravessa, a não ser voando ou pela ponte;
 * - **árvores, pedras e casas:** bloqueiam os passos e os tiros, e servem de cobertura;
 * - **cercas e o quadro de missões:** bloqueiam os passos, mas os tiros passam por cima.
 *
 * As posições são em pixels do mapa, com o ponto nos pés de quem está ali.
 */
class Campo private constructor(
    val colunas: Int,
    val linhas: Int,
    private val solos: Array<Solo>,
    /** O objeto que ocupa cada tile, contando só a parte sólida dele (nas árvores, a linha do tronco). */
    private val objetos: Array<TipoDeObjeto?>,
) {
    /** O fogo que se espalha pelo trigo. */
    val fogo = Incendio(this)

    fun dentro(c: Int, l: Int) = c in 0 until colunas && l in 0 until linhas

    fun solo(c: Int, l: Int): Solo = solos[l.coerceIn(0, linhas - 1) * colunas + c.coerceIn(0, colunas - 1)]

    fun objeto(c: Int, l: Int): TipoDeObjeto? = if (dentro(c, l)) objetos[l * colunas + c] else null

    /** Água com água nas 8 casas em volta: o meio do lago e do rio. A ponte passa por cima. */
    fun aguaFunda(c: Int, l: Int): Boolean {
        if (solo(c, l) != Solo.AGUA || objeto(c, l) == TipoDeObjeto.PONTE) return false
        for (dl in -1..1) for (dc in -1..1) {
            val vc = c + dc
            val vl = l + dl
            if (dentro(vc, vl) && solo(vc, vl) != Solo.AGUA) return false
        }
        return true
    }

    /** Água rasa: a beira da água, onde dá para andar, devagar. */
    fun aguaRasa(c: Int, l: Int) = solo(c, l) == Solo.AGUA && objeto(c, l) != TipoDeObjeto.PONTE && !aguaFunda(c, l)

    /** Se dá para estar no tile: dentro do mapa, sem nada sólido e sem água funda. Quem voa só precisa estar no mapa. */
    fun livre(c: Int, l: Int, voa: Boolean = false): Boolean {
        if (!dentro(c, l)) return false
        if (voa) return true
        return objeto(c, l)?.bloqueiaPasso != true && !aguaFunda(c, l)
    }

    fun podePisar(x: Float, y: Float, voa: Boolean = false) = livre(tile(x), tile(y), voa)

    /** Quem voa baixo (o diabrete) passa por cima das cercas e da água rasa, mas não de árvores, pedras, casas e água funda. */
    fun livreVoandoBaixo(x: Float, y: Float): Boolean {
        val c = tile(x)
        val l = tile(y)
        return dentro(c, l) && !aguaFunda(c, l) && objeto(c, l)?.bloqueiaTiro != true
    }

    /** Se dá para andar em linha reta de ([x0], [y0]) até ([x1], [y1]) sem pisar num tile que segura o passo. */
    fun linhaLivre(x0: Float, y0: Float, x1: Float, y1: Float, voa: Boolean = false): Boolean {
        val passos = (distancia(x0, y0, x1, y1) / (TILE / 4f)).toInt() + 1
        for (i in 1..passos) {
            val t = i / passos.toFloat()
            if (!podePisar(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, voa)) return false
        }
        return true
    }

    // A busca do caminho reusa estes vetores: nada é criado a cada busca.
    private val veioDe = IntArray(colunas * linhas)
    private val visto = IntArray(colunas * linhas)
    private val fila = IntArray(colunas * linhas)
    private var busca = 0

    /**
     * Para onde andar agora para ir a pé de ([x0], [y0]) até ([x1], [y1]) pelo caminho mais curto, contornando
     * cercas, pedras, árvores e água funda: o ponto mais adiante do caminho que já se vê em linha reta. Null
     * se não há caminho perto (a busca para depois de [MAXIMO_DA_BUSCA] tiles).
     */
    fun rumo(x0: Float, y0: Float, x1: Float, y1: Float): Pair<Float, Float>? {
        val c0 = tile(x0)
        val l0 = tile(y0)
        val c1 = tile(x1)
        val l1 = tile(y1)
        if (!dentro(c0, l0) || !dentro(c1, l1)) return null
        if (c0 == c1 && l0 == l1) return x1 to y1
        busca++
        val inicio = l0 * colunas + c0
        val fim = l1 * colunas + c1
        visto[inicio] = busca
        veioDe[inicio] = inicio
        fila[0] = inicio
        var cabeca = 0
        var cauda = 1
        var achou = false
        while (cabeca < cauda && cabeca < MAXIMO_DA_BUSCA) {
            val t = fila[cabeca++]
            if (t == fim) {
                achou = true
                break
            }
            val c = t % colunas
            val l = t / colunas
            for (k in 0 until 8) {
                val vc = c + VIZINHOS_C[k]
                val vl = l + VIZINHOS_L[k]
                if (!dentro(vc, vl)) continue
                val v = vl * colunas + vc
                if (visto[v] == busca) continue
                if (v != fim && !livre(vc, vl)) continue
                // Na diagonal, só se os dois lados estão livres: nada de passar pela quina de uma cerca.
                if (k >= 4 && (!livre(vc, l) || !livre(c, vl))) continue
                visto[v] = busca
                veioDe[v] = t
                fila[cauda++] = v
            }
        }
        if (!achou) return null
        // Volta do fim até o começo, guardando o tile mais adiante que já se vê em linha reta.
        var t = fim
        var melhor = fim
        var passos = 0
        while (t != inicio) {
            passos++
            val x = (t % colunas + 0.5f) * TILE
            val y = (t / colunas + 0.5f) * TILE
            if (linhaLivre(x0, y0, x, y)) melhor = t
            t = veioDe[t]
        }
        if (melhor == fim) return x1 to y1
        return (melhor % colunas + 0.5f) * TILE to (melhor / colunas + 0.5f) * TILE
    }

    /** Quanto a velocidade muda no ponto: 1,15 no caminho, 0,6 na água rasa e 1 no resto. */
    fun velocidade(x: Float, y: Float, voa: Boolean = false): Float {
        if (voa) return 1f
        val c = tile(x)
        val l = tile(y)
        return when {
            objeto(c, l) == TipoDeObjeto.PONTE -> NO_CAMINHO
            aguaRasa(c, l) -> NA_AGUA
            solo(c, l) == Solo.CAMINHO || solo(c, l) == Solo.CALCADA -> NO_CAMINHO
            else -> 1f
        }
    }

    /**
     * Se quem está no ponto fica escondido: no meio do trigo ou dentro de um arbusto, desde que não
     * estejam pegando fogo nem já queimados.
     */
    fun esconde(x: Float, y: Float): Boolean {
        val c = tile(x)
        val l = tile(y)
        if (!dentro(c, l) || fogo.queimando(c, l) || fogo.queimado(c, l)) return false
        return objeto(c, l)?.esconde == true || solo(c, l) == Solo.TRIGO
    }

    /** Se o tile pega fogo: trigo e arbustos que ainda não queimaram. */
    fun inflamavel(c: Int, l: Int): Boolean {
        if (!dentro(c, l)) return false
        return objeto(c, l)?.queima == true || (solo(c, l) == Solo.TRIGO && objeto(c, l) == null)
    }

    /**
     * Segue um tiro de ([x0], [y0]) até ([x1], [y1]) e devolve onde ele para, se alguma coisa
     * bloquear o caminho (uma árvore, uma pedra, uma casa ou a borda do mapa); null se ele chega.
     */
    fun linhaDeTiro(x0: Float, y0: Float, x1: Float, y1: Float): Bloqueio? {
        val dx = x1 - x0
        val dy = y1 - y0
        val comprimento = sqrt(dx * dx + dy * dy)
        val passos = max(1, ceil(comprimento).toInt())
        for (i in 1..passos) {
            val t = i.toFloat() / passos
            val x = x0 + dx * t
            val y = y0 + dy * t
            val c = tile(x)
            val l = tile(y)
            if (!dentro(c, l)) return Bloqueio(x, y, null)
            val o = objeto(c, l)
            if (o != null && o.bloqueiaTiro) return Bloqueio(x, y, o)
        }
        return null
    }

    /**
     * Desliza do ponto na direção ([dx], [dy]) por até [distancia] pixels, de 1 em 1, e para antes do
     * primeiro tile em que não dá para estar. É o caminho da esquiva e dos empurrões.
     */
    fun deslizar(x: Float, y: Float, dx: Float, dy: Float, distancia: Float, voa: Boolean = false): Deslize {
        val n = sqrt(dx * dx + dy * dy)
        if (n == 0f || distancia <= 0f) return Deslize(x, y, 0f, null, false)
        val ux = dx / n
        val uy = dy / n
        var px = x
        var py = y
        var andou = 0f
        while (andou < distancia) {
            val passo = minOf(1f, distancia - andou)
            val nx = px + ux * passo
            val ny = py + uy * passo
            val c = tile(nx)
            val l = tile(ny)
            if (!livre(c, l, voa)) {
                val o = objeto(c, l)
                return Deslize(px, py, andou, if (o?.bloqueiaPasso == true) o else null, !dentro(c, l) || aguaFunda(c, l))
            }
            px = nx
            py = ny
            andou += passo
        }
        return Deslize(px, py, andou, null, false)
    }

    companion object {
        const val NO_CAMINHO = 1.15f
        const val NA_AGUA = 0.6f

        fun tile(v: Float) = floor(v / TILE).toInt()

        /** Quantos tiles a busca do caminho olha antes de desistir: uma zona de luta inteira cabe. */
        const val MAXIMO_DA_BUSCA = 900
        private val VIZINHOS_C = intArrayOf(1, -1, 0, 0, 1, 1, -1, -1)
        private val VIZINHOS_L = intArrayOf(0, 0, 1, -1, 1, -1, 1, -1)

        /**
         * O campo de um mapa: o chão de cada tile e a parte sólida de cada objeto. Nas árvores, só a
         * linha de baixo, a do tronco: a copa fica por cima e dá para passar embaixo dela.
         */
        fun de(mapa: MapaRegiao): Campo {
            val t = mapa.terreno
            val solos = Array(t.colunas * t.linhas) { t[it % t.colunas, it / t.colunas] }
            val objetos = arrayOfNulls<TipoDeObjeto>(t.colunas * t.linhas)
            // A parede da caverna segura passo e tiro, como a pedra; a lava e o vazio seguram só os passos.
            for (i in solos.indices) {
                when (solos[i]) {
                    Solo.PAREDE -> objetos[i] = TipoDeObjeto.PEDRA
                    Solo.LAVA -> objetos[i] = TipoDeObjeto.LAVA
                    Solo.ABISMO -> objetos[i] = TipoDeObjeto.VAZIO
                    else -> Unit
                }
            }
            for (o in mapa.objetos) {
                if (o.tipo == TipoDeObjeto.ENFEITE) continue
                val primeira = if (o.tipo == TipoDeObjeto.ARVORE) o.linha + o.alturaTiles - 1 else o.linha
                for (l in primeira until o.linha + o.alturaTiles) {
                    for (c in o.coluna until o.coluna + o.larguraTiles) {
                        if (c in 0 until t.colunas && l in 0 until t.linhas) objetos[l * t.colunas + c] = o.tipo
                    }
                }
            }
            return Campo(t.colunas, t.linhas, solos, objetos)
        }
    }
}

/** Onde um tiro parou e no quê ([objeto] é null na borda do mapa). */
class Bloqueio(val x: Float, val y: Float, val objeto: TipoDeObjeto?)

/**
 * O fim de uma esquiva ou de um empurrão: onde parou, quanto andou, em que objeto bateu (se bateu em
 * algum) e se parou na borda do mapa ou na água funda.
 */
class Deslize(val x: Float, val y: Float, val distancia: Float, val bateuEm: TipoDeObjeto?, val parouNaBorda: Boolean)

/**
 * O fogo no trigo e nos arbustos. Um tile aceso queima por [DURACAO] segundos e vira cinza; depois de
 * [ESPALHA] segundos aceso, passa o fogo para os vizinhos dos 4 lados que ainda podem queimar. A água,
 * o caminho e a grama param o fogo. Tudo é determinístico: o mesmo começo dá sempre o mesmo incêndio.
 */
class Incendio internal constructor(private val campo: Campo) {
    /** Segundos desde que cada tile pegou fogo; negativo se nunca pegou. */
    private val tempo = FloatArray(campo.colunas * campo.linhas) { -1f }

    private fun i(c: Int, l: Int) = l * campo.colunas + c

    fun queimando(c: Int, l: Int) = campo.dentro(c, l) && tempo[i(c, l)].let { it >= 0f && it < DURACAO }

    fun queimado(c: Int, l: Int) = campo.dentro(c, l) && tempo[i(c, l)] >= DURACAO

    /** Há quanto tempo o tile queima (para o desenho das chamas); negativo se não está queimando. */
    fun aceso(c: Int, l: Int): Float = if (queimando(c, l)) tempo[i(c, l)] else -1f

    /** Os tiles queimando agora. */
    val focos: List<Pair<Int, Int>>
        get() = buildList {
            for (l in 0 until campo.linhas) for (c in 0 until campo.colunas) if (queimando(c, l)) add(c to l)
        }

    /** Acende o tile, se ele pode queimar e ainda não queimou. Devolve se acendeu. */
    fun acender(c: Int, l: Int): Boolean {
        if (!campo.inflamavel(c, l) || tempo[i(c, l)] >= 0f) return false
        tempo[i(c, l)] = 0f
        return true
    }

    /** Acende o tile em que caiu uma bola de fogo, no ponto ([x], [y]) do mapa. */
    fun acenderEm(x: Float, y: Float) = acender(Campo.tile(x), Campo.tile(y))

    /** Avança o fogo [segundos], em passos de no máximo 0,1 s. */
    fun passo(segundos: Float) {
        var falta = segundos
        while (falta > 0f) {
            val dt = minOf(PASSO, falta)
            falta -= dt
            val acendem = mutableListOf<Pair<Int, Int>>()
            for (l in 0 until campo.linhas) for (c in 0 until campo.colunas) {
                val t = tempo[i(c, l)]
                if (t < 0f || t >= DURACAO) continue
                val novo = t + dt
                if (t < ESPALHA && novo >= ESPALHA) {
                    for ((vc, vl) in listOf(c + 1 to l, c - 1 to l, c to l + 1, c to l - 1)) {
                        if (campo.inflamavel(vc, vl) && tempo[i(vc, vl)] < 0f) acendem += vc to vl
                    }
                }
                tempo[i(c, l)] = novo
            }
            for ((c, l) in acendem) if (tempo[i(c, l)] < 0f) tempo[i(c, l)] = 0f
        }
    }

    companion object {
        /** Segundos que um tile fica queimando até virar cinza. */
        const val DURACAO = 4f

        /** Segundos até o fogo passar para os vizinhos. */
        const val ESPALHA = 0.6f

        private const val PASSO = 0.1f

        /** Quem fica no fogo perde esta fração da vida máxima por segundo, e continua queimando por [QUEIMADURA] s. */
        const val DANO_POR_SEGUNDO = 0.04f
        const val QUEIMADURA = 2f

        /** A bola de fogo que acerta deixa o herói queimando por menos tempo que o chão em chamas. */
        const val QUEIMADURA_DO_TIRO = 1f
    }
}

/** Distância entre dois pontos. */
internal fun distancia(x0: Float, y0: Float, x1: Float, y1: Float): Float {
    val dx = x1 - x0
    val dy = y1 - y0
    return sqrt(dx * dx + dy * dy)
}

/** Se o ponto está dentro da elipse de centro ([cx], [cy]) e raios [rx] e [ry]. */
internal fun naElipse(x: Float, y: Float, cx: Float, cy: Float, rx: Float, ry: Float): Boolean {
    if (rx <= 0f || ry <= 0f) return false
    val nx = (x - cx) / rx
    val ny = (y - cy) / ry
    return nx * nx + ny * ny <= 1f && abs(nx) <= 1f
}
