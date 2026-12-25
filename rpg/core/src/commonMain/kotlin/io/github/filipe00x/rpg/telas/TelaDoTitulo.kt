package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.arte.ruidoF
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.telas.Cinema.VOLTA
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.limiar
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.sorte
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A abertura do jogo. No fim da tarde, a lua cobre o sol; na hora em que ele some, a coroa do eclipse explode, os
 * doze selos se acendem em volta dela e o nome do jogo bate na tela. Na frente, contra a luz, o herói da partida
 * olha o castelo do outro lado do vale, com a capa no vento. Depois, a cena fica viva atrás das opções.
 *
 * [quebrados] é quantos dos doze selos o herói já quebrou: eles aparecem apagados e rachados, e a coroa do eclipse
 * passa do dourado ao laranja e do laranja ao vermelho, como a Marca da Aurora na mão dele.
 */
class TelaDoTitulo(private val ap: Aparelho, heroi: Sprite, private val quebrados: Int = 0) : CenaDeMenu {
    private val w = ap.largura
    private val h = ap.altura
    private val redondo = ap.redondo
    private val cx = ap.centroX
    private val zoom = if (redondo) 1 else 2
    private val cores = COROAS[if (quebrados < 4) 0 else if (quebrados < 9) 1 else 2]

    override val pronta: Float get() = MENU + 0.25f

    // ---- Onde fica cada coisa ------------------------------------------------------------------------------

    /** A linha em que o herói pisa. */
    private val pes = if (redondo) h * 66 / 100 else h - ap.margemBase - 6 - 3 * LINHA_DO_CELULAR - 10

    /** O alto da placa das opções no relógio. */
    private val placaY = pes + if (h >= 150) 6 else 4
    private val raio = if (redondo) h * 165 / 1000 else minOf(62, (pes - ap.margemTopo) * 19 / 100)
    private val cy = pes - (if (redondo) h * 205 / 1000 else 39 * zoom)
    private val horizonte = pes - 5 * zoom

    private val figura = HeroiEmCena(heroi)
    private val escuro = figura.contraLuz(cores[4], Cor.rgb(0x0B0A1E), 0.62f)

    // ---- As contas que não mudam de um quadro para o outro ------------------------------------------------------

    /** De cada ponto do céu: o tom dele, a distância até o eclipse e o ângulo. */
    private val tomDoCeu = ByteArray(w * horizonte)
    private val distancia = ShortArray(w * horizonte)
    private val angulo = ByteArray(w * horizonte)
    private val maior: Int

    init {
        var longe = 0
        for (y in 0 until horizonte) for (x in 0 until w) {
            val i = y * w + x
            // O horizonte fica claro em volta toda, como num eclipse de verdade.
            val v = (y / (horizonte - 1f)).pow(1.55f) * (NOITE.size - 1)
            val n = v.toInt()
            tomDoCeu[i] = minOf(NOITE.lastIndex, if (v - n > limiar(x, y)) n + 1 else n).toByte()
            val dx = x + 0.5f - cx
            val dy = y + 0.5f - cy
            val d = sqrt(dx * dx + dy * dy)
            distancia[i] = (d + 0.5f).toInt().toShort()
            if (d > longe) longe = d.toInt() + 1
            angulo[i] = ((atan2(dy, dx) / VOLTA + 1f) * 256f).toInt().toByte()
        }
        maior = longe + 1
    }

    /** O brilho da coroa em cada distância, para [FORCAS] forças de raio. */
    private val queda = FloatArray((maior + 1) * FORCAS).also {
        for (d in 0..maior) for (f in 0 until FORCAS) {
            val s = f / (FORCAS - 1f)
            it[d * FORCAS + f] = if (d <= raio) 1f else (raio / d.toFloat()).pow(4.6f - 3f * s) * (0.62f + 0.38f * s)
        }
    }
    private val raios = IntArray(256)
    private val claros = IntArray(NOITE.size * (DEGRAUS + 1))
    private val paisagem = desenharPaisagem()
    private val chao = desenharChao()
    private val nuvensAltas = nuvens(semente = 3, altura = 26 * zoom, cheia = 0.60f)
    private val nuvensBaixas = nuvens(semente = 8, altura = 20 * zoom, cheia = 0.53f)
    private val corte = Cinema.corteQueCabe(PALAVRA, if (redondo) w * 62 / 100 else w - 26, 6)
    private val prefixoY: Int
    private val palavraY: Int
    private val corteDoPrefixo = if (redondo) Cinema.Corte(1, 2) else Cinema.Corte(2, 1)

    init {
        val alto = Cinema.alturaDoLetreiro(corteDoPrefixo.fator) + 4 * zoom + Cinema.alturaDoLetreiro(corte.fator)
        prefixoY = if (redondo) {
            val meia = Cinema.larguraDoLetreiro(PREFIXO, corteDoPrefixo) / 2 + 2
            h - 1 - ap.ultimaLinhaComMeiaLargura(meia) + 1
        } else {
            (ap.margemTopo + 14 + (cy - raio - ap.margemTopo - 14 - alto) / 2).coerceAtLeast(ap.margemTopo + 14)
        }
        palavraY = prefixoY + Cinema.alturaDoLetreiro(corteDoPrefixo.fator) + (if (redondo) 4 else 9)
    }

    // ---- O quadro ------------------------------------------------------------------------------------------

    override fun desenhar(p: Pincel, lista: TelaLista, t: Float) {
        val cobre = macio(fase(t, 0.2f, TOTAL))
        val (tx, ty) = tranco(t)
        ceu(p, t, cobre)
        p.deslocado(tx, ty) {
            astros(p, t, cobre)
            nuvem(p, nuvensAltas, cy - raio * 9 / 10 - 13 * zoom, t * 2.2f, cobre)
            nuvem(p, nuvensBaixas, horizonte - 26 * zoom, t * 4.6f + 90f, cobre)
            relampago(p, t)
            p.imagem(paisagem, 0, horizonte - paisagem.altura)
            morcegos(p, t)
            neblina(p, t, cobre)
            p.imagem(chao, 0, pes - ALTO_DO_CHAO * zoom)
            capim(p, t, atras = true)
            heroi(p, t, cobre)
            capim(p, t, atras = false)
            faiscas(p, t)
        }
        pancada(p, t)
        logotipo(p, t)
        opcoes(p, lista, t)
        // Do preto para a tarde, no começo.
        Cinema.camada(p, w, h, Paleta.PRETO, 1f - fase(t, 0f, 0.3f))
    }

    private fun tranco(t: Float): Pair<Int, Int> {
        val a = Cinema.tranco(t, TOTAL, 0.45f, 3.2f * zoom)
        val b = Cinema.tranco(t, NOME + 0.10f, 0.35f, 3f * zoom)
        return a.first + b.first to a.second + b.second
    }

    // ---- O céu e o eclipse -----------------------------------------------------------------------------------

    /** O céu, a coroa e o disco. [cobre] é quanto da tarde já virou noite. */
    private fun ceu(p: Pincel, t: Float, cobre: Float) {
        val depois = t - TOTAL
        // A coroa estoura além da conta e assenta, respirando.
        val estoura = if (depois < 0f) 0f else Cinema.mola(fase(depois, 0f, 0.55f)) + 0.9f * (1f - fase(depois, 0.05f, 0.7f))
        val respira = 1f + 0.05f * sin(t * 1.7f) + 0.03f * sin(t * 4.1f)
        val forca = 0.86f * estoura * respira + 0.28f * clarao(t)
        // Antes do eclipse, só o clarão curto em volta do sol.
        val tarde = (1f - cobre) * 0.8f
        for (i in 0 until 256) {
            val a = i * VOLTA / 256f
            val s = 0.42f + 0.26f * sin(a * 3f + t * 0.21f) + 0.20f * sin(a * 7f - t * 0.33f + 1.3f) + 0.17f * sin(a * 13f + t * 0.47f) + 0.10f * sin(a * 23f - t * 0.8f)
            raios[i] = (s.coerceIn(0f, 1f).let { it * it } * (FORCAS - 1) + 0.5f).toInt().coerceIn(0, FORCAS - 1)
        }
        // As cores que cada tom do céu ganha em cada degrau da coroa, uma vez por quadro.
        for (i in NOITE.indices) {
            val fundo = Cor.misturar(TARDE[i], NOITE[i], cobre)
            for (n in 0..DEGRAUS) claros[i * (DEGRAUS + 1) + n] = acender(fundo, n / DEGRAUS.toFloat())
        }
        val alvo = p.alvo
        val r = raio
        for (y in 0 until horizonte) {
            for (x in 0 until w) {
                val i = y * w + x
                val d = distancia[i].toInt()
                val v = if (d <= r) 0f else {
                    val s = raios[angulo[i].toInt() and 0xFF]
                    maxOf(queda[d * FORCAS + s] * forca, queda[d * FORCAS] * tarde)
                }
                val n = (v * DEGRAUS + limiar(x, y)).toInt().coerceIn(0, DEGRAUS)
                alvo.pixels[y * alvo.largura + x] = claros[tomDoCeu[i] * (DEGRAUS + 1) + n]
            }
        }
        disco(p, t, cobre)
    }

    /** A cor do céu com a luz da coroa por cima: soma a luz, e o mais forte vira branco. */
    private fun acender(fundo: Int, v: Float): Int {
        if (v <= 0f) return fundo
        val cor = if (v < 0.5f) Cor.misturar(cores[1], cores[2], v * 2f) else Cor.misturar(cores[2], cores[4], (v - 0.5f) * 2f)
        fun soma(a: Int, b: Int) = minOf(255, (a * (1f - 0.35f * v) + b * v * 0.95f).toInt())
        return Cor.rgb(
            (soma(Cor.vermelho(fundo), Cor.vermelho(cor)) shl 16) or
                (soma(Cor.verde(fundo), Cor.verde(cor)) shl 8) or soma(Cor.azul(fundo), Cor.azul(cor)),
        )
    }

    /** O sol e a lua que passa na frente dele; depois, o disco preto com a beira acesa. */
    private fun disco(p: Pincel, t: Float, cobre: Float) {
        val depois = t - TOTAL
        val r = raio + 0.35f
        val k = suave(fase(t, 0.2f, TOTAL)) * 0.35f + fase(t, 0.2f, TOTAL) * 0.65f
        // A lua vem do alto, à direita.
        val lx = cx + r * 2.15f * (1f - k) * 0.86f
        val ly = cy - r * 2.15f * (1f - k) * 0.5f
        val limite = raio + 1
        for (y in -limite..limite) for (x in -limite..limite) {
            val dx = x + 0.5f
            val dy = y + 0.5f
            val d = sqrt(dx * dx + dy * dy)
            if (d > r) continue
            val px = cx + x
            val py = cy + y
            if (depois >= 0f) {
                // A cromosfera: uma beira fina de luz, mais forte de um lado.
                val beira = d > r - (if (zoom == 1) 1.1f else 1.7f)
                p.ponto(px, py, if (beira) cores[if (dx + dy < 0f) 4 else 3] else if (d > r - 3f * zoom && limiar(px, py) < 0.4f) LUA_CLARA else LUA)
                continue
            }
            val mx = px + 0.5f - lx
            val my = py + 0.5f - ly
            if (mx * mx + my * my < r * r) {
                p.ponto(px, py, Cor.misturar(TARDE[4], LUA, macio((cobre * 1.4f).coerceAtMost(1f))))
            } else {
                p.ponto(px, py, if (d > r - 2f * zoom) cores[4] else Paleta.BRANCO)
            }
        }
        if (depois < 0f) return
        // O anel de diamante: o último pedaço de sol, num canto do disco. De vez em quando ele volta a piscar.
        val a = -0.62f
        val gx = cx + cos(a) * raio
        val gy = cy + sin(a) * raio
        val pisca = (1f - fase(depois, 0.1f, 0.9f)) + 0.45f * pulso(depois - 2f, 5.2f, 0.9f)
        if (pisca > 0.02f) {
            Cinema.brilho(p, gx, gy, (9f + 15f * pisca) * zoom, cores[4], 0.95f * pisca.coerceAtMost(1f))
            Cinema.estrela(p, gx.roundToInt(), gy.roundToInt(), (2 + 9 * pisca).toInt() * zoom, cores[4])
        }
    }

    /** As estrelas, que só aparecem no escuro, e os doze selos em volta do eclipse. */
    private fun astros(p: Pincel, t: Float, cobre: Float) {
        val noite = fase(cobre, 0.55f, 1f)
        if (noite > 0f) {
            for (i in 0 until if (redondo) 34 else 80) {
                val x = (sorte(i, 11) * w).toInt()
                val y = (sorte(i, 12) * horizonte * 0.72f).toInt()
                val dx = x - cx
                val dy = y - cy
                if (dx * dx + dy * dy < raio * raio * 3) continue
                val brilha = 0.45f + 0.55f * sin(t * (1.2f + 2f * sorte(i, 13)) + i)
                p.ponto(x, y, Cor.comAlfa(Paleta.BRANCO, (230 * noite * brilha.coerceAtLeast(0.12f)).toInt()))
                if (i % 9 == 0 && brilha > 0.8f) for ((ex, ey) in CRUZ) p.ponto(x + ex, y + ey, Cor.comAlfa(ESTRELA, (110 * noite).toInt()))
            }
        }
        if (t < SELOS) return
        val orbita = raio * 1.52f
        val giro = t * 0.09f - VOLTA / 4f
        // A corrente: pontinhos entre um selo e outro.
        val elos = if (redondo) 72 else 144
        val prende = fase(t, SELOS + 0.1f, SELOS + 0.8f)
        for (i in 0 until (elos * prende).toInt()) {
            val a = giro + i * VOLTA / elos
            val x = (cx + cos(a) * orbita).roundToInt()
            val y = (cy + sin(a) * orbita).roundToInt()
            p.ponto(x, y, Cor.comAlfa(cores[if (i % 3 == 0) 4 else 3], if (i % 3 == 0) 170 else 90))
        }
        for (i in 0 until 12) {
            val nasce = SELOS + i * 0.055f
            val k = (t - nasce) / 0.22f
            if (k < 0f) continue
            val a = giro + i * VOLTA / 12f
            val x = (cx + cos(a) * orbita).roundToInt()
            val y = (cy + sin(a) * orbita).roundToInt()
            selo(p, x, y, aceso = i >= quebrados, t = t + i * 0.7f)
            // Cada um chega com um estalo de luz.
            if (k < 1.6f) Cinema.estrela(p, x, y, ((1.6f - k) * 5f * zoom).toInt(), Cor.comAlfa(cores[4], (230 * (1f - k / 1.6f)).toInt()))
        }
    }

    /** Um selo: um losango de ouro com o miolo aceso, ou apagado e rachado quando o demônio dele já caiu. */
    private fun selo(p: Pincel, cx: Int, cy: Int, aceso: Boolean, t: Float) {
        val r = if (zoom == 1) 3 else 5
        val pulsa = 0.5f + 0.5f * sin(t * 2.3f)
        for (y in -r..r) for (x in -(r - abs(y))..(r - abs(y))) {
            val m = abs(x) + abs(y)
            val cor = when {
                m == r -> if (aceso) Cor.misturar(cores[1], Paleta.PRETO, 0.35f) else Cor.rgb(0x0A0810)
                aceso -> if (m == 0) Paleta.BRANCO else Cor.misturar(cores[4], cores[2], m / r.toFloat() + 0.2f - 0.25f * pulsa)
                // A rachadura do selo morto, com uma brasa no fundo.
                x == y || (x == 0 && y > 0) -> Cor.misturar(Cor.rgb(0x140C12), cores[2], 0.35f * pulsa)
                else -> Cor.rgb(if (x + y < 0) 0x4A3A48 else 0x2C2230)
            }
            p.ponto(cx + x, cy + y, cor)
        }
    }

    // ---- As nuvens, a neblina e o relâmpago ---------------------------------------------------------------------

    /** Uma faixa de nuvens compridas que se repete na horizontal: 0 é céu; 1 é a beira acesa; 2 e 3, o corpo. */
    private class Faixa(val largura: Int, val altura: Int, val tons: ByteArray)

    private fun nuvens(semente: Int, altura: Int, cheia: Float): Faixa {
        val largura = w * 2
        val v = FloatArray(largura * altura)
        // Ruído macio que dá a volta: as colunas do fim combinam com as do começo.
        fun rede(x: Int, y: Int, n: Int, k: Int) = sorte(x.mod(n) + y * 57, semente + k)
        fun suaveEm(x: Float, y: Float, n: Int, k: Int): Float {
            val ix = floor(x).toInt()
            val iy = floor(y).toInt()
            val fx = macio(x - ix)
            val fy = macio(y - iy)
            val a = rede(ix, iy, n, k) + (rede(ix + 1, iy, n, k) - rede(ix, iy, n, k)) * fx
            val b = rede(ix, iy + 1, n, k) + (rede(ix + 1, iy + 1, n, k) - rede(ix, iy + 1, n, k)) * fx
            return a + (b - a) * fy
        }
        for (y in 0 until altura) {
            // Mais cheia no meio da faixa, e nada nas beiras.
            val meio = 1f - abs(y - altura * 0.5f) / (altura * 0.5f)
            for (x in 0 until largura) {
                val u = x / largura.toFloat()
                val n = 0.62f * suaveEm(u * 9f, y / (5.5f * zoom), 9, 1) + 0.38f * suaveEm(u * 24f, y / (2.6f * zoom), 24, 2)
                v[y * largura + x] = n * (0.45f + 0.75f * meio)
            }
        }
        val tons = ByteArray(largura * altura)
        for (y in 0 until altura) for (x in 0 until largura) {
            val q = v[y * largura + x] + (limiar(x, y) - 0.5f) * 0.05f
            if (q < cheia) continue
            val acima = if (y == 0) 0f else v[(y - 1) * largura + x]
            tons[y * largura + x] = when {
                acima < cheia -> 1
                q < cheia + 0.09f -> 2
                else -> 3
            }
        }
        return Faixa(largura, altura, tons)
    }

    /** Uma faixa de nuvens com o alto em [y], [anda] pixels para a direita. */
    private fun nuvem(p: Pincel, f: Faixa, y: Int, anda: Float, cobre: Float) {
        val desloca = anda.toInt()
        for (dy in 0 until f.altura) {
            val py = y + dy
            if (py < 0 || py >= horizonte) continue
            for (x in 0 until w) {
                val n = f.tons[dy * f.largura + (x - desloca).mod(f.largura)].toInt()
                if (n == 0) continue
                // A luz do eclipse pega mais nas nuvens que passam perto dele.
                val d = distancia[py * w + x]
                val perto = (1f - (d - raio) / (raio * 2.6f)).coerceIn(0f, 1f)
                val fundo = Cor.misturar(TARDE[3], NUVEM, cobre)
                val cor = when (n) {
                    1 -> Cor.misturar(Cor.misturar(TARDE[7], NUVEM_CLARA, cobre), cores[3], 0.15f + 0.75f * perto)
                    2 -> Cor.misturar(fundo, cores[2], 0.34f * perto + 0.08f)
                    else -> Cor.misturar(fundo, cores[1], 0.22f * perto)
                }
                // Na frente do disco, só um véu: o preto do eclipse não se corta.
                p.ponto(x, py, Cor.comAlfa(cor, if (d < raio) 70 else if (n == 1) 215 else 235))
            }
        }
    }

    /** O fundo do vale e a neblina dele, acesa por trás, que passa entre as montanhas e o penhasco. */
    private fun neblina(p: Pincel, t: Float, cobre: Float) {
        val y0 = horizonte - 8 * zoom
        val alto = pes + 26 * zoom - y0
        p.retangulo(0, horizonte, w, h - horizonte, VALE)
        val veu = Cor.comAlfa(Cor.misturar(TARDE[6], Cor.misturar(cores[2], NOITE[5], 0.5f), cobre), 105)
        for (x in 0 until w) {
            val sobe = 0.5f + 0.24f * sin(x * 0.045f / zoom + t * 0.35f) + 0.2f * sin(x * 0.11f / zoom - t * 0.52f + 2f) + 0.12f * sin(x * 0.21f / zoom + t * 0.8f)
            // Sobe devagar do fundo e some de novo lá embaixo, no escuro.
            for (dy in 0 until alto) {
                val v = minOf(dy / (15f * zoom) - (1f - sobe) * 0.75f, (alto - dy) / (17f * zoom) - 0.1f - 0.3f * (1f - sobe))
                if (v * 1.5f > limiar(x, dy)) p.ponto(x, y0 + dy, veu)
            }
        }
    }

    /** O tempo desde o último relâmpago: um atrás do castelo, a cada sete segundos e pouco. */
    private fun desdeORaio(t: Float): Float = if (t < 3.4f) 9f else (t - 3.4f).mod(7.3f)

    private fun clarao(t: Float): Float {
        val r = desdeORaio(t)
        return if (r > 0.5f) 0f else (1f - r / 0.5f) * (if ((r * 22f).toInt() % 2 == 0) 1f else 0.35f)
    }

    private fun relampago(p: Pincel, t: Float) {
        val r = desdeORaio(t)
        if (r > 0.26f || (r > 0.09f && r < 0.14f)) return
        val vez = ((t - 3.4f) / 7.3f).toInt()
        val x = casteloX + ((sorte(vez, 41) - 0.5f) * 26 * zoom).toInt()
        val fim = horizonte - 14 * zoom
        Cinema.relampago(p, x + 9 * zoom, horizonte - 62 * zoom, x, fim, vez * 5 + (if (r < 0.1f) 0 else 1), RAIO, Paleta.BRANCO)
        Cinema.relampago(p, x + 5 * zoom, horizonte - 44 * zoom, x + 13 * zoom, fim, vez * 7 + 3, RAIO, Cor.misturar(RAIO, Paleta.BRANCO, 0.5f))
    }

    // ---- A paisagem -------------------------------------------------------------------------------------------

    private val casteloX get() = if (redondo) w * 25 / 100 else w * 20 / 100

    /** As montanhas e o castelo, escuros contra o céu, com um fio de luz nas cristas. */
    private fun desenharPaisagem(): Imagem {
        val alto = 58 * zoom
        val img = Imagem(w, alto)
        val p = Pincel(img)
        fun crista(x: Int, passo: Float, k: Int): Float {
            val u = x / passo
            val i = floor(u).toInt()
            val f = u - i
            return sorte(i, k) + (sorte(i + 1, k) - sorte(i, k)) * f
        }
        fun serra(semente: Int, corpo: Int, luz: Int, altura: (Float) -> Float) {
            var anterior = -1
            for (x in 0 until w) {
                val u = (x - cx) / (w / 2f)
                val a = altura(u) * (0.62f + 0.38f * crista(x, 17f * zoom, semente) + 0.2f * crista(x, 6f * zoom, semente + 1)) + 1.6f * zoom * crista(x, 2.4f * zoom, semente + 2)
                val y = (alto - a * zoom).roundToInt().coerceIn(0, alto - 1)
                p.linhaV(x, y, alto - y, corpo)
                // A crista acesa: as encostas viradas para o meio pegam mais luz.
                val sobe = if (anterior < 0) 0 else anterior - y
                val virada = if (x < cx) sobe <= 0 else sobe >= 0
                p.ponto(x, y, if (virada) luz else Cor.misturar(corpo, luz, 0.35f))
                if (virada) p.ponto(x, y + 1, Cor.misturar(corpo, luz, 0.3f))
                anterior = y
            }
        }
        // De longe para perto: mais claras e azuladas no fundo.
        serra(21, Cor.rgb(0x3A2450), Cor.misturar(cores[3], Cor.rgb(0x7A4468), 0.35f)) { u -> 7f + 15f * abs(u) }
        castelo(p, casteloX, alto - 9 * zoom)
        serra(31, Cor.rgb(0x1D1430), Cor.misturar(cores[2], Cor.rgb(0x3E2348), 0.45f)) { u -> 5f + 11f * u * u + 2f * sin(u * 5f) }
        return img
    }

    /** O castelo do Rei Demônio: torres finas em volta de uma torre alta com chifres, e as janelas em brasa. */
    private fun castelo(p: Pincel, x0: Int, base: Int) {
        val z = zoom
        val corpo = Cor.rgb(0x120B1F)
        val sombra = Cor.rgb(0x0B0715)
        val luz = Cor.misturar(cores[3], Cor.rgb(0x5A2C50), 0.4f)
        // A torre do lado do eclipse tem a beira acesa.
        fun torre(cx: Int, meia: Int, topo: Int, telhado: Int) {
            val x = x0 + cx * z
            val m = meia * z
            val t = base - topo * z
            p.retangulo(x - m, t, 2 * m + z, base + 12 * z - t, corpo)
            p.retangulo(x - m, t, z, base + 12 * z - t, sombra)
            p.linhaV(x + m + z - 1, t, base - t, luz)
            // O telhado em ponta, com o beiral.
            p.poligono(listOf((x - m - z).toFloat() to t.toFloat(), (x + 0.5f * z) to (t - telhado * z).toFloat(), (x + m + 2 * z).toFloat() to t.toFloat())) { px, _ -> if (px > x) corpo else sombra }
            p.linha(x + z / 2, t - telhado * z, x + m + 2 * z - 1, t - 1, luz)
        }
        // O morro embaixo do castelo.
        p.poligono(
            listOf((x0 - 26 * z).toFloat() to (base + 12 * z).toFloat(), (x0 - 15 * z).toFloat() to (base - 2 * z).toFloat(), (x0 + 15 * z).toFloat() to (base - 3 * z).toFloat(), (x0 + 28 * z).toFloat() to (base + 12 * z).toFloat()),
        ) { _, _ -> corpo }
        torre(-14, 1, 9, 6)
        torre(14, 1, 11, 7)
        // As muralhas entre as torres, com ameias.
        p.retangulo(x0 - 14 * z, base - 7 * z, 29 * z, 19 * z, corpo)
        for (i in 0 until 10) p.retangulo(x0 + (-14 + i * 3) * z, base - 8 * z, z, z, corpo)
        torre(-8, 2, 17, 9)
        torre(9, 2, 20, 10)
        torre(0, 3, 28, 12)
        // Os dois chifres da torre do meio.
        for (lado in listOf(-1, 1)) {
            val x = x0 + lado * 4 * z + z / 2
            p.linha(x, base - 28 * z, x + lado * 3 * z, base - 33 * z, corpo)
            p.linha(x + lado * 3 * z, base - 33 * z, x + lado * 2 * z, base - 38 * z, corpo)
            p.linha(x + lado * z, base - 28 * z, x + lado * 4 * z, base - 33 * z, if (lado > 0) luz else sombra)
        }
        // As janelas em brasa.
        val brasa = Cor.rgb(0xFF5A2A)
        for ((wx, wy, a) in listOf(Triple(0, 24, 3), Triple(0, 15, 2), Triple(-8, 13, 2), Triple(9, 15, 2), Triple(-14, 6, 1), Triple(14, 8, 1), Triple(5, 5, 1), Triple(-4, 5, 1))) {
            p.retangulo(x0 + wx * z, base - wy * z, z, a * z, brasa)
        }
        p.retangulo(x0, base - 24 * z, z, z, Cor.rgb(0xFFC060))
    }

    /** O penhasco em que o herói pisa e a pedra escura embaixo, onde ficam as opções. */
    private fun desenharChao(): Imagem {
        val acima = ALTO_DO_CHAO * zoom
        val img = Imagem(w, h - pes + acima)
        val altos = IntArray(w) { x -> acima + topoDoChao(x) - pes }
        for (x in 0 until w) for (y in altos[x] until img.altura) {
            val fundo = y - altos[x]
            val esquerda = if (x == 0) altos[x] else altos[x - 1]
            val cor = when {
                fundo == 0 -> Cor.misturar(cores[3], TERRA[3], if (x < cx - 24 * zoom) 0.45f else 0.15f)
                fundo < 2 * zoom -> Cor.misturar(TERRA[2], cores[1], 0.3f)
                // As faces da pedra: manchas grandes de dois tons, com fendas.
                else -> {
                    val n = ruidoF(x / (5 * zoom), (y + x / 3) / (4 * zoom), 77)
                    val desce = (fundo / (22f * zoom)).coerceIn(0f, 1f)
                    val tom = if (n > 0.62f && fundo < 16 * zoom) TERRA[2] else if (n > 0.3f) TERRA[1] else TERRA[0]
                    val fenda = (x + (y * 0.6f).toInt() + (n * 5f).toInt()) % (19 * zoom) == 0 && fundo < 20 * zoom
                    Cor.misturar(if (fenda) TERRA[0] else tom, TERRA[0], if (desce > limiar(x, y)) 1f else 0f)
                }
            }
            img[x, y] = if (fundo > 1 && esquerda > y) Cor.misturar(cor, cores[2], 0.35f) else cor
        }
        return img
    }

    /** O alto do chão na coluna [x]: reto embaixo do herói e caindo para o lado do castelo. */
    private fun topoDoChao(x: Int): Int {
        val beira = cx - 25 * zoom
        val cai = if (x >= beira) 0f else ((beira - x) / zoom).let { it * 0.42f + (it / 9) * 1.6f }
        val sobe = if (x <= cx + 26 * zoom) 0f else (x - cx - 26 * zoom) / zoom * 0.1f
        return pes + ((cai - sobe) * zoom).roundToInt() + (if (sorte(x / (3 * zoom), 91) > 0.7f) 1 else 0)
    }

    /** O capim da beira do penhasco, que deita no vento. */
    private fun capim(p: Pincel, t: Float, atras: Boolean) {
        val passo = if (redondo) 2 else 3
        var x = if (atras) 0 else 1
        while (x < w) {
            val s = sorte(x, 61)
            if (s > 0.35f) {
                val alto = (1.5f + 4.2f * sorte(x, 62)) * zoom * (if (atras) 1f else 0.7f)
                val deita = (1.1f + 0.9f * sin(t * 3.1f - x * 0.07f) + 0.4f * sin(t * 7f + x)) * zoom
                val y = topoDoChao(x) + if (atras) 1 else 2
                val n = alto.toInt().coerceAtLeast(2)
                for (i in 0 until n) {
                    val k = i / (n - 1f)
                    val cor = if (!atras) TERRA[0] else if (k > 0.7f) cores[3] else Cor.misturar(TERRA[2], cores[1], 0.25f + 0.4f * k)
                    p.ponto(x + (deita * k * k).roundToInt(), y - i, cor)
                }
            }
            x += passo
        }
    }

    /** O bando que voa em volta das torres. */
    private fun morcegos(p: Pincel, t: Float) {
        for (i in 0 until 6) {
            val a = t * (0.55f + 0.12f * i) + i * 1.9f
            val x = (casteloX + cos(a) * (13 + 4 * i) * zoom).roundToInt()
            val y = (horizonte - (41 + 2 * (i % 3)) * zoom + sin(a * 1.3f) * 7 * zoom).roundToInt()
            val asa = if (((t * 9f).toInt() + i) % 2 == 0) -1 else 0
            val cor = Cor.rgb(0x0A0612)
            p.retangulo(x, y, zoom, zoom, cor)
            for (lado in listOf(-1, 1)) {
                p.retangulo(x + lado * zoom, y + asa * zoom, zoom, zoom, cor)
                if (i % 2 == 0) p.retangulo(x + lado * 2 * zoom, y + (asa + 1) * zoom - zoom, zoom, zoom, cor)
            }
        }
    }

    // ---- O herói e as faíscas -----------------------------------------------------------------------------------

    private fun heroi(p: Pincel, t: Float, cobre: Float) {
        p.elipseCheia(cx, pes, 13 * zoom, 2 * zoom, Cor.comAlfa(Paleta.PRETO, 130))
        // Na tarde ele tem as cores dele; na sombra da lua, só a beira acesa.
        val noite = fase(cobre, 0.35f, 1f)
        if (noite < 1f) figura.desenhar(p, cx, pes, zoom, t)
        if (noite > 0f) figura.desenhar(p, cx, pes, zoom, t, desenho = escuro) { if (noite >= 1f) it else Cor.comAlfa(it, (255 * noite).toInt()) }
    }

    /** As brasas que o vento traz do castelo. */
    private fun faiscas(p: Pincel, t: Float) {
        if (t < TOTAL) return
        for (i in 0 until if (redondo) 16 else 34) {
            val vida = 3.2f + 3f * sorte(i, 71)
            val k = ((t - TOTAL) / vida + sorte(i, 72)).let { it - floor(it) }
            val volta = ((t - TOTAL) / vida + sorte(i, 72)).toInt()
            if (volta == 0 && t < TOTAL + 0.4f) continue
            val x = w * (-0.1f + 1.25f * k) + (sorte(i + volta * 37, 73) - 0.5f) * w * 0.5f
            val y = pes - 2 - (6f + 62f * sorte(i + volta * 37, 74)) * zoom * (0.35f + 0.65f * k) + sin(t * 2.4f + i) * 3 * zoom
            val some = (if (k < 0.15f) k / 0.15f else (1f - k) / 0.85f).coerceIn(0f, 1f)
            val cor = cores[if (sin(t * 11f + i * 2f) > 0.2f) 4 else 3]
            val px = x.roundToInt()
            val py = y.roundToInt()
            p.ponto(px, py, Cor.comAlfa(cor, (240 * some).toInt()))
            if (zoom == 2 || i % 3 == 0) p.ponto(px - 1, py, Cor.comAlfa(cores[2], (150 * some).toInt()))
        }
    }

    /** A pancada de luz na hora em que o sol some. */
    private fun pancada(p: Pincel, t: Float) {
        val d = t - TOTAL
        if (d < 0f || d > 1.2f) return
        Cinema.camada(p, w, h, cores[4], 0.85f * (1f - fase(d, 0.03f, 0.34f)))
        Cinema.onda(p, d, 0.02f, 0.75f, cx, cy, w * 0.8f, 1f, 7f * zoom, cores[4])
        Cinema.onda(p, d, 0.14f, 0.85f, cx, cy, w * 0.7f, 1f, 3f * zoom, cores[3])
    }

    // ---- O nome do jogo --------------------------------------------------------------------------------------------

    private fun logotipo(p: Pincel, t: Float) {
        val a = t - PRIMEIRA
        if (a > 0f) {
            // "Crônica dos" entra com as letras abertas e se fecha.
            val k = suave(fase(a, 0f, 0.38f))
            val abre = ((1f - k) * (if (redondo) 7 else 4)).roundToInt()
            Cinema.letreiro(p, PREFIXO, cx, prefixoY, Cinema.Corte(corteDoPrefixo.fator, corteDoPrefixo.extra + abre), PRATA, alfa = k)
        }
        val d = t - NOME
        if (d < 0f) return
        val chega = fase(d, 0f, 0.10f)
        val fator = corte.fator + if (chega < 0.5f) 3 else if (chega < 1f) 1 else 0
        val agora = if (chega < 1f) Cinema.Corte(fator, 0) else corte
        val meio = palavraY + Cinema.alturaDoLetreiro(corte.fator) / 2
        val (tx, ty) = Cinema.tranco(d, 0.09f, 0.3f, 2.6f * zoom)
        val brilho = if (d < 1.4f) fase(d, 0.45f, 1.1f) else fase((d - 1.4f).mod(4.6f), 3.6f, 4.4f)
        p.deslocado(tx, ty) {
            Cinema.letreiro(p, PALAVRA, cx, meio - Cinema.alturaDoLetreiro(agora.fator) / 2, agora, cores, brilho, 0.35f + 0.65f * chega)
            if (chega >= 1f) seloDaLetra(p, t, meio)
        }
        if (d < 0.10f) return
        // A pancada do nome: o clarão, as faíscas e o risco de luz que corre para os lados.
        val s = d - 0.10f
        Cinema.camada(p, w, h, cores[4], 0.4f * (1f - fase(s, 0f, 0.2f)))
        Cinema.faiscas(p, s + 0.06f, cx, meio, if (redondo) 22 else 40, w * 0.46f, cores, semente = 5, peso = 60f)
        val corre = suave(fase(s, 0f, 0.45f))
        if (corre < 1f) {
            val alcance = (w * 0.55f * corre).toInt()
            val y = meio + Cinema.alturaDoLetreiro(corte.fator) / 2 + 2 * zoom
            for (x in -alcance..alcance) p.ponto(cx + x, y, Cor.comAlfa(cores[4], (230 * (1f - corre) * (1f - abs(x) / (alcance + 1f))).toInt()))
        }
    }

    /** Dentro do "O" de SELOS mora um selo aceso. */
    private fun seloDaLetra(p: Pincel, t: Float, meio: Int) {
        if (corte.fator < 2) return
        val f = Fontes.normal
        val x0 = cx - Cinema.larguraEspacada(PALAVRA, f, corte.extra) * corte.fator / 2
        val antes = PALAVRA.substringBefore('O')
        val x = x0 + (f.largura(antes) + f.espacamento + corte.extra * antes.length) * corte.fator + f.glifo('O').largura * corte.fator / 2
        val r = corte.fator / 2 + 1
        val pulsa = 0.5f + 0.5f * sin(t * 3.1f)
        for (dy in -r..r) for (dx in -(r - abs(dy))..(r - abs(dy))) {
            val m = (abs(dx) + abs(dy)) / r.toFloat()
            p.ponto(x + dx, meio + dy, Cor.misturar(Cor.misturar(Paleta.BRANCO, cores[4], m), cores[2], m * (0.9f - 0.5f * pulsa)))
        }
    }

    // ---- As opções ---------------------------------------------------------------------------------------------------

    /** As linhas pequenas embaixo da placa do relógio, com o y de cada uma. Na tela menor, só cabe uma delas. */
    private fun embaixoDaPlaca(e: ItemDaLista): List<Pair<String, Int>> {
        val m = Fontes.mini
        val y = placaY + TelaLista.ALTURA_DA_PLACA + 4
        val textos = listOf(e.descricao, e.detalhe).filter { it.isNotEmpty() }.map { it.uppercase() }
        if (y + 2 * m.altura + 3 <= h - 9) return textos.mapIndexed { i, s -> s to y + i * (m.altura + 3) }
        val largura = 2 * ap.meiaLarguraNaFaixa(y, y + m.altura) - 4
        return listOfNotNull((listOf(textos.joinToString(" · ")) + textos).firstOrNull { m.largura(it) <= largura } ?: textos.lastOrNull()).map { it to y }
    }

    override fun problemas(lista: TelaLista): List<String> =
        if (!redondo) lista.cortadas(ap)
        else lista.itens.flatMap { embaixoDaPlaca(it) }
            .filter { (s, y) -> Fontes.mini.largura(s) > 2 * ap.meiaLarguraNaFaixa(y, y + Fontes.mini.altura) - 4 || y + Fontes.mini.altura > h - 8 }
            .map { "\"${it.first}\" não cabe embaixo da placa" }

    private fun opcoes(p: Pincel, lista: TelaLista, t: Float) {
        val k = fase(t, MENU, pronta)
        if (k <= 0f) return
        val sobe = 1f - suave(k)
        if (redondo) {
            val y = placaY
            lista.placa(p, ap, y, abre = 1f - sobe)
            if (k < 1f) {
                p.alvos?.clear()
                return
            }
            val e = lista.escolhido ?: return
            for ((i, par) in embaixoDaPlaca(e).withIndex()) {
                p.textoCentro(par.first, cx, par.second, if (i == 0) Paleta.TEXTO else Paleta.TEXTO_APAGADO, Fontes.mini)
            }
            if (lista.itens.size > 1) Componentes.pontos(p, cx, h - 7, lista.itens.size, lista.itens.indexOf(e))
        } else {
            val n = lista.itens.size
            val y0 = h - ap.margemBase - 6 - n * LINHA_DO_CELULAR
            lista.linhas(p, ap, y0 + (sobe * (h - y0)).toInt(), 0, n, LINHA_DO_CELULAR - 3)
            if (k < 1f) p.alvos?.clear()
        }
    }

    companion object {
        const val PREFIXO = "Crônica dos"
        const val PALAVRA = "SELOS"

        /** O tempo de cada batida da abertura, em segundos. */
        const val TOTAL = 1.05f
        const val SELOS = 1.2f
        const val PRIMEIRA = 1.35f
        const val NOME = 1.62f
        const val MENU = 2.15f

        private const val FORCAS = 12
        private const val DEGRAUS = 8
        private const val ALTO_DO_CHAO = 6
        private const val LINHA_DO_CELULAR = 33

        private fun tons(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }

        /** A coroa do eclipse, do escuro ao claro: dourada no começo, laranja no meio e vermelha no fim da cadeia. */
        private val COROAS = listOf(
            tons(0x3A1A10, 0x8A3A14, 0xE08A1E, 0xFFD25A, 0xFFF6D0),
            tons(0x3A100C, 0x8E2A10, 0xE8601A, 0xFFA03C, 0xFFE6B0),
            tons(0x2E060C, 0x7A0E18, 0xD0241E, 0xFF5A32, 0xFFD0A0),
        )
        private val PRATA = tons(0x1A1630, 0x3A3460, 0x8A86B4, 0xD6D4EE, 0xFFFFFF)

        /** O céu do alto ao horizonte, no eclipse e na tarde antes dele. */
        private val NOITE = tons(0x04050E, 0x070A1C, 0x0C0F2C, 0x171342, 0x2C1C5A, 0x4C2766, 0x7C375F, 0xB4574C, 0xE08A46)
        private val TARDE = tons(0x24468A, 0x34589A, 0x4E72AE, 0x7C8EBC, 0xB09CB6, 0xDCA8A0, 0xF4BC88, 0xFFD48A, 0xFFE8AE)
        private val TERRA = tons(0x070811, 0x0C0E1B, 0x161728, 0x2A2438)
        private val VALE = Cor.rgb(0x150E26)
        private val LUA = Cor.rgb(0x06050B)
        private val LUA_CLARA = Cor.rgb(0x120E1C)
        private val NUVEM = Cor.rgb(0x1C1436)
        private val NUVEM_CLARA = Cor.rgb(0x5A3A6A)
        private val ESTRELA = Cor.rgb(0xBFD2FF)
        private val RAIO = Cor.rgb(0xB46AFF)
        private val CRUZ = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

        /** Um pulso de luz que volta a cada [cada] segundos e dura [dura]. */
        private fun pulso(t: Float, cada: Float, dura: Float): Float {
            if (t < 0f) return 0f
            val k = t.mod(cada) / dura
            return if (k >= 1f) 0f else sin(k * VOLTA / 2f)
        }
    }
}
