package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Papel
import io.github.filipe00x.rpg.mundo.Incendio
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Morador
import io.github.filipe00x.rpg.mundo.Passageiro
import io.github.filipe00x.rpg.mundo.Ponto
import io.github.filipe00x.rpg.mundo.TipoDePonto
import kotlin.math.abs
import kotlin.math.sign
import kotlin.random.Random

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
        bloqueado = false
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
        bloqueado = false
    }

    /** Para no próximo tile (termina o passo que já começou). */
    fun parar() {
        caminho.clear()
    }

    /** Se ele parou da última vez porque o próximo tile do caminho estava ocupado (veja [atualizar]). */
    var bloqueado = false
        private set

    /**
     * Anda [segundos]. Devolve true no instante em que chega ao fim do caminho. [podePisar] diz se dá para
     * entrar no próximo tile: quando não dá, ele para no tile em que está e fica [bloqueado].
     */
    fun atualizar(segundos: Float, podePisar: (Int, Int) -> Boolean = { _, _ -> true }): Boolean {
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
                val proximo = caminho.firstOrNull() ?: return true.also { tempoAndando = 0f }
                if (!podePisar(proximo.first, proximo.second)) {
                    caminho.clear()
                    bloqueado = true
                    tempoAndando = 0f
                    return false
                }
                caminho.removeFirst()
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

/**
 * Um morador andando pelo mapa: passeia perto de casa, para um pouco, olha em volta e anda de novo. Quem tem
 * [Morador.raio] zero não sai do lugar (o ferreiro na bigorna) e só vira para os lados.
 */
class MoradorNoMapa(val morador: Morador, semente: Int) {
    val andarilho = Andarilho(morador.coluna, morador.linha, morador.velocidade)
    private val sorte = Random(semente)
    private var espera = 0.5f + sorte.nextFloat() * 2.5f

    /** Parado de propósito: o herói vem falar com ele, ou está falando. */
    var parado = false

    /** Fora do mapa por enquanto (a Akari, quando já anda com o herói): não aparece nem ocupa lugar. */
    var oculto = false

    val coluna: Int get() = andarilho.coluna
    val linha: Int get() = andarilho.linha

    internal fun atualizar(segundos: Float, campo: Campo, livre: (Int, Int) -> Boolean) {
        andarilho.atualizar(segundos, livre)
        if (parado) {
            andarilho.parar()
            return
        }
        if (andarilho.andando) return
        espera -= segundos
        if (espera > 0f) return
        espera = 1.2f + sorte.nextFloat() * 3.3f
        val r = morador.raio
        if (r <= 0) {
            andarilho.direcao = if (sorte.nextInt(3) == 0) Direcao.entries[sorte.nextInt(Direcao.entries.size)] else Direcao.BAIXO
            return
        }
        repeat(6) {
            val c = morador.coluna + sorte.nextInt(-r, r + 1)
            val l = morador.linha + sorte.nextInt(-r, r + 1)
            if (!campo.dentro(c, l) || !livre(c, l)) return@repeat
            val caminho = Rotas.entre(campo, coluna to linha, c to l, livre)
            if (caminho.isNotEmpty() && caminho.size <= r * 3) {
                andarilho.seguir(caminho)
                return
            }
        }
    }
}

/**
 * Um bando de monstros à vista no mapa. Ele ronda a toca dele ([casaColuna], [casaLinha]); quando vê o
 * herói, um "!" aparece e ele corre atrás; encostou, a luta começa ali mesmo.
 */
class BandoNoMapa(val bando: Bando, val nivel: Int, val casaColuna: Int, val casaLinha: Int, semente: Int) {
    val andarilho = Andarilho(casaColuna, casaLinha, VELOCIDADE_RONDANDO)
    private val sorte = Random(semente)
    private var espera = 1f + sorte.nextFloat() * 3f

    /** Segundos desde que viu o herói (negativo: ainda não viu). */
    var alerta = -1f
        private set

    /** Segundos em que ele ignora o herói (depois de uma fuga). */
    var calma = 0f

    val coluna: Int get() = andarilho.coluna
    val linha: Int get() = andarilho.linha

    /**
     * Se o bando parece parte do campo: um espantalho, um toco ou um cogumelo dormindo, com os lacaios dele (os
     * corvos, os aranhiços) por perto. Ele não ronda e só acorda com o herói bem perto; de longe, é só enfeite.
     */
    val disfarcado: Boolean
        get() = bando.monstros.any { it.dormindo } && bando.monstros.all { it.dormindo || it.especie.papel == Papel.LACAIO }

    /** Indo de volta para a toca (depois de desistir do herói). */
    private var voltando = false

    /** Volta andando para a toca, sem ver o herói por [segundos]. */
    fun acalmar(segundos: Float) {
        distrair(segundos)
        voltando = true
    }

    /** Fica [segundos] sem ver o herói (logo depois de uma luta, para não emendar outra). */
    fun distrair(segundos: Float) {
        calma = maxOf(calma, segundos)
        alerta = -1f
        andarilho.velocidade = VELOCIDADE_RONDANDO
    }

    /**
     * Anda [segundos]. ([hc], [hl]) é o tile do herói; [livre] diz onde o bando pode pisar. Devolve true
     * quando encosta no herói.
     */
    internal fun atualizar(segundos: Float, campo: Campo, hc: Int, hl: Int, livre: (Int, Int) -> Boolean): Boolean {
        andarilho.atualizar(segundos, livre)
        if (calma > 0f) {
            calma -= segundos
        } else {
            val distancia = abs(hc - coluna) + abs(hl - linha)
            val longeDeCasa = abs(hc - casaColuna) + abs(hl - casaLinha)
            val vista = if (disfarcado) VISTA_DISFARCADO else VISTA
            if (alerta < 0f && distancia <= vista && longeDeCasa <= PERSEGUE) alerta = 0f
            if (alerta >= 0f) {
                alerta += segundos
                if (distancia <= 1) return true
                if (longeDeCasa > PERSEGUE + 2) {
                    // O herói fugiu para longe da toca: o bando desiste e volta.
                    acalmar(1f)
                    return false
                }
                // Depois do susto, corre atrás do herói, refazendo o caminho a cada tile.
                if (alerta >= SUSTO && !andarilho.andando) {
                    andarilho.velocidade = VELOCIDADE_CORRENDO
                    val caminho = Rotas.entre(campo, coluna to linha, hc to hl) { c, l -> (c == hc && l == hl) || livre(c, l) }
                    if (caminho.isEmpty()) {
                        // Não há por onde chegar (o herói entrou na vila, ou está do outro lado do rio):
                        // o bando perde o interesse e volta para a toca.
                        acalmar(SEM_CAMINHO)
                        return false
                    }
                    andarilho.seguir(caminho.take(1))
                }
                return false
            }
        }
        if (andarilho.andando) return false
        if (voltando) {
            voltando = false
            val caminho = Rotas.entre(campo, coluna to linha, casaColuna to casaLinha, livre)
            if (caminho.isNotEmpty()) {
                andarilho.seguir(caminho)
                return false
            }
        }
        if (disfarcado) return false
        espera -= segundos
        if (espera > 0f) return false
        espera = 1.5f + sorte.nextFloat() * 3f
        repeat(4) {
            val c = casaColuna + sorte.nextInt(-RONDA, RONDA + 1)
            val l = casaLinha + sorte.nextInt(-RONDA, RONDA + 1)
            if (!campo.dentro(c, l) || !livre(c, l)) return@repeat
            val caminho = Rotas.entre(campo, coluna to linha, c to l, livre)
            if (caminho.isNotEmpty() && caminho.size <= RONDA * 3) {
                andarilho.seguir(caminho)
                return false
            }
        }
        return false
    }

    companion object {
        const val VELOCIDADE_RONDANDO = 1.3f
        const val VELOCIDADE_CORRENDO = 4.2f

        /** A que distância (em tiles, andando) o bando vê o herói. */
        const val VISTA = 4

        /** O espantalho disfarçado só acorda com o herói a tantos tiles. */
        const val VISTA_DISFARCADO = 2

        /** Até que distância da toca ele corre atrás. */
        const val PERSEGUE = 9

        /** Quantos tiles em volta da toca ele ronda. */
        const val RONDA = 3

        /** O "!" fica parado um instante antes de o bando correr. */
        const val SUSTO = 0.45f

        /** Segundos que o bando ignora o herói depois de desistir por não ter caminho até ele. */
        const val SEM_CAMINHO = 6f
    }
}

/** Algo no mapa com que o herói faz alguma coisa: um ponto (porta, placa, baú) ou um morador. */
sealed class Interesse {
    abstract val nome: String
    abstract val acao: String

    data class DePonto(val ponto: Ponto) : Interesse() {
        override val nome: String get() = ponto.nome
        override val acao: String get() = ponto.tipo.acao
    }

    data class DeMorador(val morador: MoradorNoMapa) : Interesse() {
        override val nome: String get() = morador.morador.quem.nome
        override val acao: String get() = "Falar"
    }
}

/** O que acontece no mapa e a tela precisa tratar. */
sealed class Acontecimento {
    /** O herói chegou ao [interesse]: entrar, falar, ler, abrir. */
    class Chegou(val interesse: Interesse) : Acontecimento()

    /** Um bando encostou no herói: começa a luta. */
    class Emboscada(val bando: BandoNoMapa) : Acontecimento()
}

/**
 * O herói andando livre pelo mapa de uma região, com os moradores e os bandos de monstros. Tocar num tile
 * leva o herói até ele pelo caminho mais curto; tocar num ponto ou num morador leva até a porta, ou até o
 * lado dele, e devolve um [Acontecimento.Chegou] quando ele chega. Tudo é determinístico pela [semente].
 */
class Exploracao(
    val mapa: MapaRegiao,
    val campo: Campo,
    coluna: Int,
    linha: Int,
    moradores: List<Morador> = mapa.moradores,
    private val semente: Int = 1,
) {
    val heroi = Andarilho(coluna, linha, VELOCIDADE_DO_HEROI)
    val moradores: List<MoradorNoMapa> = moradores.mapIndexed { i, m -> MoradorNoMapa(m, semente * 31 + i) }

    /** Os bandos à vista; o que perde a luta sai da lista. */
    val bandos = mutableListOf<BandoNoMapa>()

    /** Quantos bandos havia da última vez que eles se espalharam: a conta de quanto o herói já limpou. */
    var quantosBandos = 0
        private set

    var tempo = 0f
        private set

    /** O que o herói vai fazer quando chegar (null: só andar). */
    var objetivo: Interesse? = null
        private set

    /** O tile para onde o herói está indo, para a marca no chão. */
    var marca: Pair<Int, Int>? = null
        private set
    var idadeDaMarca = 0f
        private set

    /** A área do mapa em que o herói está. */
    var zona: String = mapa.zonaEm(coluna, linha)
        private set

    /** Segundos desde que entrou na [zona] (o nome dela aparece no alto por um tempo). */
    var tempoNaZona = 0f
        private set

    /** O interesse escolhido com a coroa, ou null. */
    var escolhido: Interesse? = null
        private set

    /** Falando com alguém ou lendo: o herói e os bandos param; a vila continua. */
    var pausado = false

    /** Os marcos da partida: dizem quais dos objetos da história ([MapaRegiao.passageiros]) estão no mapa. */
    var marcos: Set<String> = emptySet()
        set(novos) {
            field = novos
            passageiros = mapa.passageiros.filter { it.presente(novos) }
            incendios = mapa.incendios.filter { it.aceso(novos) }
        }

    /** Os objetos da história que estão no mapa agora. */
    var passageiros: List<Passageiro> = mapa.passageiros.filter { it.presente(emptySet()) }
        private set

    /** Os fogos que a história acendeu e ainda queimam. */
    var incendios: List<Incendio> = mapa.incendios.filter { it.aceso(emptySet()) }
        private set

    private fun barrado(c: Int, l: Int) = passageiros.any { it.segura(c, l) }

    /** O tile em que o herói parou da última vez: pisar de novo no mesmo não conta como chegar. */
    private var ultimoTile: Pair<Int, Int> = coluna to linha

    private var tentativas = 0
    private val pisos: Set<Int> = mapa.pontos.map { it.pisoLinha * campo.colunas + it.pisoColuna }.toSet()

    fun moradorEm(c: Int, l: Int): MoradorNoMapa? = moradores.firstOrNull { !it.oculto && it.coluna == c && it.linha == l }

    private fun bandoEm(c: Int, l: Int): BandoNoMapa? = bandos.firstOrNull { it.coluna == c && it.linha == l }

    /** Se o herói pode pisar no tile: o chão deixa e não tem ninguém ali. */
    fun livreParaOHeroi(c: Int, l: Int): Boolean = campo.livre(c, l) && moradorEm(c, l) == null && !barrado(c, l)

    private fun livreParaOMorador(m: MoradorNoMapa): (Int, Int) -> Boolean = { c, l ->
        campo.livre(c, l) && !campo.aguaRasa(c, l) && !ehDoHeroi(c, l) && !barrado(c, l) && (l * campo.colunas + c) !in pisos &&
            moradores.none { it !== m && !it.oculto && it.coluna == c && it.linha == l }
    }

    private fun livreParaOBando(b: BandoNoMapa): (Int, Int) -> Boolean = { c, l ->
        campo.livre(c, l) && !barrado(c, l) && (l * campo.colunas + c) !in pisos && moradorEm(c, l) == null &&
            bandos.none { it !== b && abs(it.coluna - c) + abs(it.linha - l) < 2 } && !zonaSegura(c, l)
    }

    /** Se o tile ([c], [l]) fica numa área sem monstros (a vila): os bandos não entram nela. */
    fun zonaSegura(c: Int, l: Int): Boolean = mapa.zonaDe(c, l)?.let { it.niveis == null } ?: false

    private fun ehDoHeroi(c: Int, l: Int) = (c == heroi.coluna && l == heroi.linha) || heroi.destino == (c to l)

    // ---- Os toques --------------------------------------------------------------------------------

    /** Um toque no tile ([c], [l]) do mapa: falar com quem está ali, usar o ponto, ou só andar até lá. */
    fun tocar(c: Int, l: Int) {
        // O morador se toca no tile dele ou no de cima (a cabeça passa do tile).
        val m = moradores.firstOrNull { !it.oculto && it.coluna == c && (it.linha == l || it.linha == l + 1) }
        if (m != null) {
            ir(Interesse.DeMorador(m))
            return
        }
        val pt = mapa.pontos.firstOrNull { it.contem(c, l) }
        if (pt != null) {
            ir(Interesse.DePonto(pt))
            return
        }
        andarAte(c, l)
    }

    /** O dedo arrastando no mapa: o herói vai atrás dele, sem usar nada no caminho. */
    fun seguirDedo(c: Int, l: Int) {
        if (objetivo == null && marca == (c to l)) return
        andarAte(c, l)
    }

    /** Anda até o tile ([c], [l]), ou até o tile livre mais perto dele que dê para alcançar. */
    fun andarAte(c: Int, l: Int) {
        soltarMorador()
        objetivo = null
        tentativas = 0
        val de = heroi.coluna to heroi.linha
        val cc = c.coerceIn(0, campo.colunas - 1)
        val ll = l.coerceIn(0, campo.linhas - 1)
        val destino = if (livreParaOHeroi(cc, ll)) cc to ll else Rotas.pertoAlcancavel(campo, de, cc, ll, ::livreParaOHeroi)
        if (destino == null) return
        seguirAte(destino)
    }

    /** Vai até o [i] para usá-lo: a porta do ponto, ou o lado do morador. */
    fun ir(i: Interesse) {
        soltarMorador()
        objetivo = i
        tentativas = 0
        rumo(i)
    }

    /** Vai até o interesse em foco (o da etiqueta). */
    fun irAoFoco() {
        emFoco()?.let { ir(it) }
    }

    private fun seguirAte(destino: Pair<Int, Int>) {
        val de = heroi.coluna to heroi.linha
        heroi.seguir(Rotas.entre(campo, de, destino, ::livreParaOHeroi))
        marca = destino
        idadeDaMarca = 0f
    }

    private fun rumo(i: Interesse) {
        val de = heroi.coluna to heroi.linha
        val destino: Pair<Int, Int>? = when (i) {
            is Interesse.DePonto -> {
                val pt = i.ponto
                if (livreParaOHeroi(pt.pisoColuna, pt.pisoLinha) || de == (pt.pisoColuna to pt.pisoLinha)) {
                    pt.pisoColuna to pt.pisoLinha
                } else {
                    Rotas.pertoAlcancavel(campo, de, pt.pisoColuna, pt.pisoLinha, ::livreParaOHeroi)
                }
            }
            is Interesse.DeMorador -> {
                val m = i.morador
                m.parado = true
                ladoDo(m.coluna, m.linha)
            }
        }
        if (destino == null) {
            objetivo = null
            soltarMorador()
            return
        }
        seguirAte(destino)
    }

    /** O tile ao lado de ([c], [l]) mais perto do herói, que ele alcança (ou o dele, se já estiver ao lado). */
    private fun ladoDo(c: Int, l: Int): Pair<Int, Int>? {
        val hc = heroi.coluna
        val hl = heroi.linha
        if (abs(hc - c) + abs(hl - l) == 1) return hc to hl
        val alcance = Rotas.alcancaveis(campo, hc to hl, ::livreParaOHeroi)
        return listOf(c to l + 1, c - 1 to l, c + 1 to l, c to l - 1)
            .filter { (vc, vl) -> campo.dentro(vc, vl) && (vl * campo.colunas + vc) in alcance }
            .minByOrNull { (vc, vl) -> abs(vc - hc) + abs(vl - hl) }
    }

    private fun soltarMorador() {
        (objetivo as? Interesse.DeMorador)?.morador?.parado = false
    }

    /** Fim da conversa: o morador volta a passear. */
    fun terminarConversa(i: Interesse?) {
        (i as? Interesse.DeMorador)?.morador?.parado = false
        pausado = false
    }

    // ---- A coroa e a etiqueta -----------------------------------------------------------------------

    private fun distancia(i: Interesse): Int = when (i) {
        is Interesse.DePonto -> abs(i.ponto.pisoColuna - heroi.coluna) + abs(i.ponto.pisoLinha - heroi.linha)
        is Interesse.DeMorador -> abs(i.morador.coluna - heroi.coluna) + abs(i.morador.linha - heroi.linha)
    }

    /** Os interesses a até [raio] tiles do herói, do mais perto ao mais longe. */
    fun interesses(raio: Int = RAIO_DA_COROA): List<Interesse> {
        val todos = mapa.pontos.map { Interesse.DePonto(it) } + moradores.filter { !it.oculto }.map { Interesse.DeMorador(it) }
        return todos.filter { distancia(it) <= raio }.sortedBy { distancia(it) }
    }

    /** A coroa passa pelos interesses à vista, do mais perto ao mais longe. */
    fun girar(passos: Int) {
        val lista = interesses()
        if (lista.isEmpty()) {
            escolhido = null
            return
        }
        val atual = lista.indexOf(escolhido)
        escolhido = when {
            atual >= 0 -> lista[(atual + passos).mod(lista.size)]
            passos > 0 -> lista.first()
            else -> lista.last()
        }
    }

    /** O interesse da etiqueta: o escolhido com a coroa, se ainda estiver à vista, ou o mais perto, a até 2 tiles. */
    fun emFoco(): Interesse? {
        escolhido?.let { if (distancia(it) <= RAIO_DA_COROA && (it as? Interesse.DeMorador)?.morador?.oculto != true) return it }
        escolhido = null
        return interesses(RAIO_DA_ETIQUETA).firstOrNull()
    }

    // ---- O tempo ----------------------------------------------------------------------------------

    /** Anda o mapa [segundos]. Devolve o que aconteceu de importante (a chegada, a emboscada), ou null. */
    fun atualizar(segundos: Float): Acontecimento? {
        tempo += segundos
        idadeDaMarca += segundos
        for (m in moradores) if (!m.oculto) m.atualizar(segundos, campo, livreParaOMorador(m))
        if (pausado) return null
        heroi.atualizar(segundos, ::livreParaOHeroi)
        val z = mapa.zonaEm(heroi.coluna, heroi.linha)
        if (z != zona) {
            zona = z
            tempoNaZona = 0f
        } else {
            tempoNaZona += segundos
        }
        for (b in bandos) {
            // Longe do herói, o bando fica quieto (ninguém vê, e poupa a bateria).
            if (abs(b.coluna - heroi.coluna) + abs(b.linha - heroi.linha) > LONGE_DEMAIS) continue
            if (b.atualizar(segundos, campo, heroi.coluna, heroi.linha, livreParaOBando(b))) {
                heroi.parar()
                objetivo = null
                marca = null
                return Acontecimento.Emboscada(b)
            }
        }
        if (heroi.andando) return null
        // Quem anda até a beira do mapa, ou para dentro de uma boca de caverna, passa por ela sem precisar tocar.
        val aqui = heroi.coluna to heroi.linha
        if (aqui != ultimoTile) {
            ultimoTile = aqui
            val pt = if (objetivo == null) mapa.pontos.firstOrNull { it.pisoColuna == aqui.first && it.pisoLinha == aqui.second } else null
            if (pt != null && pt.destino != null && pt.tipo != TipoDePonto.TOCA && pt.aberta(marcos)) {
                marca = null
                return Acontecimento.Chegou(Interesse.DePonto(pt))
            }
        }
        val o = objetivo
        if (o != null) {
            if (alcancou(o)) {
                objetivo = null
                marca = null
                virarPara(o)
                return Acontecimento.Chegou(o)
            }
            // Não chegou: alguém entrou na frente, ou o morador andou. Tenta de novo, poucas vezes.
            if (tentativas < 3) {
                tentativas++
                rumo(o)
            } else {
                objetivo = null
                soltarMorador()
                marca = null
            }
            return null
        }
        val m = marca
        if (m != null && m != (heroi.coluna to heroi.linha)) {
            if (heroi.bloqueado && tentativas < 3) {
                tentativas++
                seguirAte(m)
            } else {
                marca = null
            }
        } else {
            marca = null
        }
        return null
    }

    private fun alcancou(i: Interesse): Boolean = when (i) {
        is Interesse.DePonto -> marca == (heroi.coluna to heroi.linha) || (heroi.coluna to heroi.linha) == (i.ponto.pisoColuna to i.ponto.pisoLinha)
        is Interesse.DeMorador -> abs(i.morador.coluna - heroi.coluna) + abs(i.morador.linha - heroi.linha) == 1
    }

    /** Vira o herói para o [i] (e o morador para o herói). */
    private fun virarPara(i: Interesse) {
        val hc = heroi.coluna
        val hl = heroi.linha
        when (i) {
            is Interesse.DePonto -> {
                val pt = i.ponto
                val tc = hc.coerceIn(pt.coluna, pt.coluna + pt.largura - 1)
                val tl = hl.coerceIn(pt.linha, pt.linha + pt.altura - 1)
                heroi.direcao = Direcao.de(tc - hc, tl - hl, Direcao.CIMA)
            }
            is Interesse.DeMorador -> {
                val m = i.morador
                heroi.direcao = Direcao.de(m.coluna - hc, m.linha - hl, heroi.direcao)
                m.andarilho.direcao = Direcao.de(hc - m.coluna, hl - m.linha, m.andarilho.direcao)
            }
        }
    }

    /** Põe o herói no tile ([c], [l]), parado (depois de uma luta, ou ao chegar de outro lugar). */
    fun porHeroi(c: Int, l: Int) {
        soltarMorador()
        objetivo = null
        marca = null
        heroi.por(c, l)
        ultimoTile = c to l
        zona = mapa.zonaEm(c, l)
    }

    /** O nome da área entra de novo no alto (o herói acabou de chegar ao mapa por uma passagem). */
    fun mostrarONome() {
        zona = mapa.zonaEm(heroi.coluna, heroi.linha)
        tempoNaZona = 0f
    }

    // ---- Os bandos ----------------------------------------------------------------------------------

    /**
     * Espalha os bandos pelas áreas perigosas do mapa, de novo: cada área com nível ([niveis]) ganha um ou
     * dois, sorteados entre os [possiveis] que andam nela, longe do herói. [vez] muda o sorteio (cada
     * descanso traz monstros novos). Num lugar fechado (a Toca), só entra o bando que tem a área na lista.
     */
    fun espalharBandos(possiveis: List<Bando>, niveis: Map<String, IntRange>, vez: Int) {
        bandos.clear()
        quantosBandos = 0
        if (possiveis.isEmpty()) return
        val sorte = Random(semente * 7919 + vez)
        // Só onde o herói chega: um bando preso num vão da mata não serve para nada.
        val alcance = Rotas.alcancaveis(campo, heroi.coluna to heroi.linha) { c, l -> campo.livre(c, l) }
        for (z in mapa.zonas) {
            val faixa = niveis[z.nome] ?: continue
            val daZona = possiveis.filter {
                (z.nome in it.zonas || (it.zonas.isEmpty() && !mapa.interior)) && it.nivelMinimo <= faixa.last
            }
            if (daZona.isEmpty()) continue
            val area = z.largura * z.altura
            val quantos = if (area >= 220) 3 else if (area >= 100) 2 else 1
            repeat(quantos) { k ->
                val bando = sortear(daZona, sorte) ?: return@repeat
                // Até 20 tentativas de achar uma toca livre, longe do herói e dos outros bandos.
                for (tentativa in 0 until 20) {
                    val c = z.coluna + sorte.nextInt(z.largura)
                    val l = z.linha + sorte.nextInt(z.altura)
                    val tile = l * campo.colunas + c
                    if (mapa.zonaEm(c, l) != z.nome || !campo.livre(c, l) || tile !in alcance || tile in pisos) continue
                    if (abs(c - heroi.coluna) + abs(l - heroi.linha) < LONGE_DO_HEROI) continue
                    if (bandos.any { abs(it.casaColuna - c) + abs(it.casaLinha - l) < 6 }) continue
                    val nivel = faixa.first + sorte.nextInt(faixa.last - faixa.first + 1)
                    bandos += BandoNoMapa(bando, nivel, c, l, semente * 131 + vez * 17 + k + bandos.size)
                    break
                }
            }
        }
        quantosBandos = bandos.size
    }

    private fun sortear(lista: List<Bando>, sorte: Random): Bando? {
        val total = lista.sumOf { it.peso.toDouble() }.toFloat()
        if (total <= 0f) return null
        var r = sorte.nextFloat() * total
        for (b in lista) {
            r -= b.peso
            if (r <= 0f) return b
        }
        return lista.last()
    }

    companion object {
        /** Tiles por segundo. */
        const val VELOCIDADE_DO_HEROI = 5f

        /** A coroa escolhe entre o que está a até tantos tiles. */
        const val RAIO_DA_COROA = 8

        /** Sem a coroa, a etiqueta mostra o que está a até tantos tiles. */
        const val RAIO_DA_ETIQUETA = 2

        /** Os bandos nascem pelo menos a tantos tiles do herói. */
        const val LONGE_DO_HEROI = 10

        /** Mais longe que isso do herói, o bando não se mexe. */
        const val LONGE_DEMAIS = 22

    }
}
