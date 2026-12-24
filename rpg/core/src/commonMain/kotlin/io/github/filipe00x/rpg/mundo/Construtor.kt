package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Personagem
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Monta um mapa por partes: o chão (áreas, manchas, trilhas e rios), as construções com a porta delas, as
 * placas, os baús, os moradores e as áreas com nome; por fim, a natureza, espalhada nos lugares que sobraram.
 *
 * O que se põe à mão fica reservado: a natureza espalhada nunca cai num caminho, na frente de uma porta nem no
 * lugar de uma missão, e uma pedra ou árvore solta sempre deixa passagem em volta dela, então nada fecha um
 * lugar que se alcançava. Tudo é determinístico: a mesma [semente] dá sempre o mesmo mapa.
 *
 * Nos lugares fechados, o [fundo] é [Solo.PAREDE] e as salas se abrem nele com [area], [mancha] e [trilha];
 * a [base] é o chão que aparece nos cantos arredondados.
 */
internal class Construtor(
    val colunas: Int,
    val linhas: Int,
    private val bioma: Bioma,
    private val fundo: Solo = Solo.GRAMA,
    private val base: Solo = if (fundo == Solo.PAREDE || fundo == Solo.ABISMO) Solo.ROCHA else fundo,
    private val semente: Int = 1,
) {
    private val solos = Array(colunas * linhas) { fundo }
    private val reservado = BooleanArray(colunas * linhas)
    private val solido = BooleanArray(colunas * linhas)
    private val objetos = mutableListOf<ObjetoNoMapa>()
    private val pontos = mutableListOf<Ponto>()
    private val moradores = mutableListOf<Morador>()
    private val zonas = mutableListOf<Zona>()
    private val lugares = mutableListOf<Lugar>()
    private val fumacas = mutableListOf<Pair<Int, Int>>()
    private val moinhos = mutableListOf<Pair<Int, Int>>()
    private val galinhas = mutableListOf<Zona>()
    private val brasas = mutableListOf<Zona>()
    private val lumes = mutableListOf<Lume>()
    private val passageiros = mutableListOf<Passageiro>()
    private val incendios = mutableListOf<Incendio>()
    private var sorteios = 0

    private fun dentro(c: Int, l: Int) = c in 0 until colunas && l in 0 until linhas
    private fun i(c: Int, l: Int) = l * colunas + c

    operator fun get(c: Int, l: Int): Solo = solos[i(c.coerceIn(0, colunas - 1), l.coerceIn(0, linhas - 1))]

    operator fun set(c: Int, l: Int, s: Solo) {
        if (dentro(c, l)) solos[i(c, l)] = s
    }

    // ---- O chão -----------------------------------------------------------------------------------------

    /** Um retângulo de chão, de [w]×[h] tiles a partir de ([c], [l]). */
    fun area(s: Solo, c: Int, l: Int, w: Int, h: Int) {
        for (ll in l until l + h) for (cc in c until c + w) this[cc, ll] = s
    }

    /** Uma mancha de chão de borda irregular, com o meio em ([c], [l]). Com [sobre], só pinta em cima desses solos. */
    fun mancha(s: Solo, c: Float, l: Float, rx: Float, ry: Float, sobre: Set<Solo>? = null) {
        val f1 = ruido(c.toInt(), l.toInt(), semente + 1) % 628 / 100f
        val f2 = ruido(c.toInt(), l.toInt(), semente + 2) % 628 / 100f
        val f3 = ruido(c.toInt(), l.toInt(), semente + 3) % 628 / 100f
        for (ll in (l - ry * 1.4f).toInt()..(l + ry * 1.4f).toInt() + 1) for (cc in (c - rx * 1.4f).toInt()..(c + rx * 1.4f).toInt() + 1) {
            if (!dentro(cc, ll)) continue
            val dx = (cc + 0.5f - c) / rx
            val dy = (ll + 0.5f - l) / ry
            val a = atan2(dy, dx)
            val borda = 1f + 0.13f * sin(2f * a + f1) + 0.09f * sin(3f * a + f2) + 0.06f * sin(5f * a + f3)
            if (dx * dx + dy * dy > borda * borda) continue
            if (sobre != null && this[cc, ll] !in sobre) continue
            this[cc, ll] = s
        }
    }

    /** Um caminho de [largura] tiles que passa pelos [pontos], na ordem. O caminho fica reservado. */
    fun trilha(largura: Int, vararg pontos: Pair<Int, Int>, solo: Solo = Solo.CAMINHO) {
        fun pincelada(c: Int, l: Int) {
            for (dl in 0 until largura) for (dc in 0 until largura) {
                val cc = c + dc - (largura - 1) / 2
                val ll = l + dl - (largura - 1) / 2
                if (!dentro(cc, ll)) continue
                // A trilha não seca o rio: quem atravessa a água é a ponte.
                if (this[cc, ll] != Solo.AGUA && this[cc, ll] != Solo.LAVA) this[cc, ll] = solo
                reservado[i(cc, ll)] = true
            }
        }
        for (k in 0 until pontos.size - 1) {
            val (c0, l0) = pontos[k]
            val (c1, l1) = pontos[k + 1]
            val n = max(abs(c1 - c0), abs(l1 - l0)).coerceAtLeast(1)
            var antes = c0
            for (q in 0..n) {
                val c = c0 + ((c1 - c0) * q / n.toFloat()).roundToInt()
                val l = l0 + ((l1 - l0) * q / n.toFloat()).roundToInt()
                // Num passo na diagonal, o canto também é caminho: dá para andar nos 4 sentidos.
                if (c != antes) pincelada(antes, l)
                pincelada(c, l)
                antes = c
            }
        }
    }

    /** Um rio de uns [largura] tiles que serpenteia pelos [pontos], na ordem. */
    fun rio(largura: Float, vararg pontos: Pair<Int, Int>, solo: Solo = Solo.AGUA) {
        for (k in 0 until pontos.size - 1) {
            val (c0, l0) = pontos[k]
            val (c1, l1) = pontos[k + 1]
            val dc = (c1 - c0).toFloat()
            val dl = (l1 - l0).toFloat()
            val n = (sqrt(dc * dc + dl * dl) * 2f).roundToInt().coerceAtLeast(1)
            for (q in 0..n) {
                val f = q / n.toFloat()
                val balanco = sin((k * 3 + f * 2f) * PI.toFloat()) * 0.7f
                val c = c0 + dc * f + (if (abs(dl) > abs(dc)) balanco else 0f)
                val l = l0 + dl * f + (if (abs(dc) >= abs(dl)) balanco else 0f)
                val r = largura / 2f + sin(f * 9f + k) * 0.25f
                for (ll in (l - r).toInt()..(l + r).toInt() + 1) for (cc in (c - r).toInt()..(c + r).toInt() + 1) {
                    val x = cc - c
                    val y = ll - l
                    if (x * x + y * y <= r * r) this[cc, ll] = solo
                }
            }
        }
    }

    /** Guarda o retângulo: a natureza espalhada não entra nele (o lugar de uma luta, a frente de uma casa). */
    fun reservar(c: Int, l: Int, w: Int = 1, h: Int = 1) {
        for (ll in l until l + h) for (cc in c until c + w) if (dentro(cc, ll)) reservado[i(cc, ll)] = true
    }

    // ---- Os objetos ---------------------------------------------------------------------------------------

    /** Põe um objeto de [w]×[h] tiles com o canto de cima à esquerda em ([c], [l]) e reserva o lugar dele. */
    fun por(s: Sprite, c: Int, l: Int, w: Int = 1, h: Int = 1, tipo: TipoDeObjeto = TipoDeObjeto.ENFEITE, noChao: Boolean = false) {
        objetos += ObjetoNoMapa(s, c, l, w, h, tipo, noChao)
        reservar(c, l, w, h)
        if (tipo.bloqueiaPasso) {
            val primeira = if (tipo == TipoDeObjeto.ARVORE) l + h - 1 else l
            for (ll in primeira until l + h) for (cc in c until c + w) if (dentro(cc, ll)) solido[i(cc, ll)] = true
        }
    }

    /** Um objeto que a história põe ou tira: está no mapa do marco [desde] ao marco [ate]. */
    fun passageiro(
        s: Sprite, c: Int, l: Int, w: Int = 1, h: Int = 1, tipo: TipoDeObjeto = TipoDeObjeto.PEDRA, desde: String? = null, ate: String? = null,
        noChao: Boolean = false,
    ) {
        reservar(c, l, w, h)
        passageiros += Passageiro(ObjetoNoMapa(s, c, l, w, h, tipo, noChao), desde, ate)
    }

    /** Vários objetos iguais, um em cada tile de [onde]. */
    fun varios(s: Sprite, tipo: TipoDeObjeto, vararg onde: Pair<Int, Int>, w: Int = 1, h: Int = 1, noChao: Boolean = false) {
        for ((c, l) in onde) por(s, c, l, w, h, tipo, noChao)
    }

    /** Uma fileira de objetos de 1 tile (uma cerca, um muro), de ([c0], [l0]) a ([c1], [l1]), pulando os [vaos]. */
    fun fileira(s: Sprite, c0: Int, l0: Int, c1: Int, l1: Int, tipo: TipoDeObjeto = TipoDeObjeto.CERCA, vaos: Set<Pair<Int, Int>> = emptySet()) {
        for (l in l0..l1) for (c in c0..c1) if ((c to l) !in vaos) por(s, c, l, tipo = tipo)
    }

    /**
     * Uma construção em que se entra: o desenho, a área sólida e o ponto da porta, a [porta] tiles do canto da
     * esquerda. O tile na frente da porta fica livre.
     */
    fun predio(
        id: String, nome: String, tipo: TipoDePonto, s: Sprite, c: Int, l: Int, w: Int = 3, h: Int = 3,
        porta: Int = w / 2, texto: String = "", destino: Triple<String, Int, Int>? = null, exige: String? = null, fechado: String = "",
        solidez: TipoDeObjeto = TipoDeObjeto.CASA, quem: Personagem? = null,
    ) {
        por(s, c, l, w, h, solidez)
        reservar(c, l + h, w, 1)
        pontos += Ponto(
            id, nome, tipo, c, l, c + porta, l + h, texto, w, h,
            destino?.first, destino?.second ?: 0, destino?.third ?: 0, exige, fechado, quem,
        )
    }

    /** Alguém que não anda, de [w]×[h] tiles (a Vovó Carvalha): se fala com ele de ([pc], [pl]). */
    fun parado(
        id: String, quem: Personagem, s: Sprite, c: Int, l: Int, w: Int, h: Int, pc: Int = c + w / 2, pl: Int = l + h,
        solidez: TipoDeObjeto = TipoDeObjeto.PEDRA,
    ) {
        por(s, c, l, w, h, solidez)
        reservar(c, l + h, w, 1)
        reservar(pc, pl)
        pontos += Ponto(id, quem.nome, TipoDePonto.CONVERSA, c, l, pc, pl, "", w, h, quem = quem)
    }

    /** Uma casa que só enfeita a cidade. */
    fun casa(s: Sprite, c: Int, l: Int, w: Int = 3, h: Int = 3) {
        por(s, c, l, w, h, TipoDeObjeto.CASA)
        reservar(c, l + h, w, 1)
    }

    /** O quadro de missões, com o piso embaixo dele. */
    fun quadro(c: Int, l: Int) {
        por(Objetos.QUADRO, c, l, tipo = TipoDeObjeto.QUADRO)
        reservar(c, l + 1)
        pontos += Ponto("quadro", "Quadro de missões", TipoDePonto.QUADRO, c, l, c, l + 1)
    }

    /** Uma placa para ler, com o piso embaixo dela. */
    fun placa(id: String, c: Int, l: Int, texto: String, s: Sprite = Construcoes.PLACA) {
        por(s, c, l, tipo = TipoDeObjeto.CERCA)
        reservar(c, l + 1)
        pontos += Ponto("placa.$id", "Placa", TipoDePonto.PLACA, c, l, c, l + 1, texto)
    }

    /** Um monumento para ler (uma estátua, uma lápide grande), de [w]×[h] tiles, lido de ([pc], [pl]): embaixo dele, no meio. */
    fun monumento(
        id: String, nome: String, s: Sprite, c: Int, l: Int, w: Int, h: Int, texto: String, pc: Int = c + w / 2, pl: Int = l + h,
        tipo: TipoDeObjeto = TipoDeObjeto.PEDRA,
    ) {
        por(s, c, l, w, h, tipo)
        if (pl == l + h) reservar(c, pl, w, 1) else reservar(pc, pl)
        pontos += Ponto(id, nome, TipoDePonto.MEMORIAL, c, l, pc, pl, texto, w, h)
    }

    /** Um baú, com o piso embaixo dele (ou em ([pc], [pl])). */
    fun bau(id: String, c: Int, l: Int, pc: Int = c, pl: Int = l + 1) {
        por(Construcoes.BAU, c, l, tipo = TipoDeObjeto.CERCA)
        reservar(pc, pl)
        pontos += Ponto("bau.$id", "Baú", TipoDePonto.BAU, c, l, pc, pl)
    }

    /**
     * Uma passagem para outro mapa: a estrada na borda ([TipoDePonto.SAIDA]) ou a saída de um lugar fechado
     * ([TipoDePonto.PASSAGEM]). ([c], [l]) e [w]×[h] é a área do toque; ([pc], [pl]), o piso; [destino], o mapa e
     * o tile do outro lado.
     */
    fun passagem(
        id: String, nome: String, tipo: TipoDePonto, c: Int, l: Int, w: Int, h: Int, pc: Int, pl: Int,
        destino: Triple<String, Int, Int>?, exige: String? = null, fechado: String = "",
    ) {
        reservar(c, l, w, h)
        reservar(pc, pl)
        pontos += Ponto(
            id, nome, tipo, c, l, pc, pl, "", w, h, destino?.first, destino?.second ?: 0, destino?.third ?: 0, exige, fechado,
        )
    }

    /** Uma ponte de [tiles] tiles, de oeste a leste, sobre a água ou a lava. */
    fun ponte(c: Int, l: Int, tiles: Int) = por(Construcoes.ponte(tiles), c, l, tiles, 1, TipoDeObjeto.PONTE, noChao = true)

    /** Uma ponte de pedra de [tiles] tiles e duas pistas (as linhas [l] e a de baixo), de oeste a leste, com os arcos à vista. */
    fun ponteDePedra(c: Int, l: Int, tiles: Int) {
        por(Cidades.arcosDaPonte(tiles), c, l + 2, tiles, 1, noChao = true)
        por(Cidades.ponteDePedra(tiles), c, l, tiles, 2, TipoDeObjeto.PONTE, noChao = true)
    }

    /** Uma ponte de [tiles] tiles, de norte a sul. */
    fun ponteEmPe(c: Int, l: Int, tiles: Int) = por(Construcoes.ponteEmPe(tiles), c, l, 1, tiles, TipoDeObjeto.PONTE, noChao = true)

    // ---- Gente, áreas e vida --------------------------------------------------------------------------------

    fun morador(quem: Personagem, c: Int, l: Int, raio: Int = 2, velocidade: Float? = null, desde: String? = null, ate: String? = null) {
        reservar(c, l)
        moradores += Morador.doElenco(quem, c, l, raio, velocidade, desde, ate)
    }

    /** Uma área com nome; com [niveis], aparecem monstros nela. A primeira área que contém o tile é a que vale. */
    fun zona(nome: String, c: Int, l: Int, w: Int, h: Int, niveis: IntRange? = null) {
        zonas += Zona(nome, c, l, w, h, niveis)
    }

    fun lugar(l: Lugar) {
        lugares += l
    }

    /** A fumaça de uma chaminé: o tile da construção e o deslocamento em pixels. */
    fun fumaca(c: Int, l: Int, dx: Int, dy: Int) {
        fumacas += (c * TILE + dx) to (l * TILE + dy)
    }

    fun moinho(x: Int, y: Int) {
        moinhos += x to y
    }

    fun galinheiro(c: Int, l: Int, w: Int, h: Int) {
        galinhas += Zona("Galinhas", c, l, w, h)
    }

    fun brasas(c: Int, l: Int, w: Int, h: Int) {
        brasas += Zona("Brasas", c, l, w, h)
    }

    /** Um fogo que a história acende: o pé da chama está no tile ([c], [l]) mais ([dx], [dy]) pixels. */
    fun incendio(c: Int, l: Int, tamanho: Float, desde: String?, ate: String?, dx: Int = TILE / 2, dy: Int = TILE / 2) {
        incendios += Incendio(c * TILE + dx, l * TILE + dy, tamanho, desde, ate)
    }

    /** Uma luz que treme, no tile ([c], [l]) mais ([dx], [dy]) pixels. */
    fun lume(c: Int, l: Int, cor: Int, raio: Int = 22, dx: Int = TILE / 2, dy: Int = TILE / 2) {
        lumes += Lume(c * TILE + dx, l * TILE + dy, cor, raio)
    }

    // ---- A natureza -------------------------------------------------------------------------------------------

    /** Se dá para pôr alguma coisa sólida no tile: chão aberto, sem reserva e sem nada em cima. */
    private fun vago(c: Int, l: Int, sobre: Set<Solo>) = dentro(c, l) && !reservado[i(c, l)] && !solido[i(c, l)] && this[c, l] in sobre

    /** Se o tile segura quem anda (uma pedra, uma parede, água cercada de água). */
    private fun fechado(c: Int, l: Int): Boolean {
        if (!dentro(c, l)) return false
        if (solido[i(c, l)]) return true
        return when (this[c, l]) {
            Solo.PAREDE, Solo.LAVA, Solo.ABISMO, Solo.AGUA -> true
            else -> false
        }
    }

    /**
     * Espalha até [quantos] objetos, sorteados entre os [sprites], no retângulo ([c], [l], [w], [h]). O que
     * segura o passo sempre deixa os 8 tiles em volta livres, para não fechar caminho.
     */
    fun espalhar(
        quantos: Int, sprites: List<Sprite>, tipo: TipoDeObjeto, c: Int = 0, l: Int = 0, w: Int = colunas, h: Int = linhas,
        lado: Int = 1, sobre: Set<Solo> = ABERTO, noChao: Boolean = false,
    ) {
        val sorte = Random(semente * 7907 + sorteios++)
        var postos = 0
        var tentativas = quantos * 25
        while (postos < quantos && tentativas-- > 0) {
            val cc = c + sorte.nextInt(w)
            val ll = l + sorte.nextInt(h)
            var cabe = true
            for (y in 0 until lado) for (x in 0 until lado) if (!vago(cc + x, ll + y, sobre)) cabe = false
            if (!cabe) continue
            if (tipo.bloqueiaPasso) {
                val primeira = if (tipo == TipoDeObjeto.ARVORE) ll + lado - 1 else ll
                for (y in primeira - 1..ll + lado) for (x in cc - 1..cc + lado) if (fechado(x, y)) cabe = false
                if (!cabe) continue
            }
            por(sprites[sorte.nextInt(sprites.size)], cc, ll, lado, lado, tipo, noChao)
            postos++
        }
    }

    /**
     * Um pedaço de mata fechada: árvores de 2×2 lado a lado na elipse de meio ([c], [l]). As árvores não caem em
     * nada reservado, então um caminho que atravessa a mata continua aberto.
     */
    fun mata(sprites: List<Sprite>, c: Float, l: Float, rx: Float, ry: Float, sobre: Set<Solo> = ABERTO, rala: Float = 0.12f) {
        for (ll in (l - ry).toInt()..(l + ry).toInt() step 2) {
            val desloc = (ll / 2).mod(2)
            for (cc in ((c - rx).toInt() - desloc)..(c + rx).toInt() step 2) {
                val dx = (cc + 1 - c) / rx
                val dy = (ll + 1 - l) / ry
                if (dx * dx + dy * dy > 1f) continue
                plantar(sprites, cc, ll, sobre, rala)
            }
        }
    }

    /** Fecha a borda do mapa com árvores até uns [fundura] tiles para dentro, sem tapar o que está reservado. */
    fun borda(sprites: List<Sprite>, fundura: Int = 3, sobre: Set<Solo> = ABERTO, rala: Float = 0.06f) {
        for (ll in -1 until linhas step 2) {
            val desloc = ((ll + 1) / 2).mod(2)
            for (cc in -desloc until colunas step 2) {
                val d = minOf(cc, ll, colunas - 2 - cc, linhas - 2 - ll)
                val limite = fundura - 1 - ruido(cc / 5, ll / 5, semente + 9) % 2
                if (d > limite) continue
                plantar(sprites, cc, ll, sobre, rala)
            }
        }
    }

    private fun plantar(sprites: List<Sprite>, c: Int, l: Int, sobre: Set<Solo>, rala: Float) {
        if (c < 0 || c + 1 >= colunas || l + 1 >= linhas || l < 0) return
        for (y in 0..1) for (x in 0..1) if (!vago(c + x, l + y, sobre)) return
        val r = ruido(c, l, semente + 5)
        if (r % 100 < rala * 100) return
        por(sprites[(r / 100) % sprites.size], c, l, 2, 2, TipoDeObjeto.ARVORE)
    }

    // ---- O mapa -------------------------------------------------------------------------------------------------

    fun fechar(
        id: String, nome: String, niveis: String, inicio: Pair<Int, Int>, interior: Boolean = false,
        clima: Clima = Clima.LIMPO, penumbra: Int = 0, corDaPenumbra: Int? = null,
    ) = MapaRegiao(
        nome, niveis, Terreno(colunas, linhas, solos, base, bioma), objetos.toList(), lugares.toList(), pontos.toList(),
        moradores.toList(), zonas.toList(),
        Ambientacao(fumacas.toList(), moinhos.toList(), galinhas.toList(), brasas.toList(), lumes.toList(), clima, penumbra, corDaPenumbra),
        inicio, interior, id, passageiros.toList(), incendios.toList(),
    )

    companion object {
        /** Onde a natureza nasce sozinha. */
        val ABERTO = setOf(Solo.GRAMA, Solo.FLORES)
    }
}
