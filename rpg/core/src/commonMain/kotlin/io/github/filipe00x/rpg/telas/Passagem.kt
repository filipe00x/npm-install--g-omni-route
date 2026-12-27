package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Cinema.VOLTA
import io.github.filipe00x.rpg.telas.Cinema.acelera
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.limiar
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.sorte
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Como uma tela dá lugar à outra. */
enum class TipoDePassagem {
    /** Um golpe corta a tela na diagonal e as metades se afastam: o começo de uma luta. */
    CORTE,

    /** A tela trinca como vidro e os cacos voam: um chefe. */
    ESTILHACO,

    /** A lua cobre a tela e se abre de novo, com a coroa do eclipse na beira: a volta ao jogo e as viagens. */
    ECLIPSE,

    /** A tela queima das beiras para o meio, como papel. */
    BRASA,

    /** A tela se desfaz em poeira: uma cena puxa a outra. */
    POEIRA,
}

/**
 * A tela de antes indo embora por cima da nova. A [foto] é o último quadro dela, nos pixels da interface. Enquanto a
 * nova está coberta ([segurando]), ela espera parada; um toque não espera ([soltar]). O [titulo] e o [detalhe] são o
 * nome da luta, que passa no meio do [TipoDePassagem.CORTE], ou o nome do chefe, que bate na tela depois do
 * [TipoDePassagem.ESTILHACO].
 */
class Passagem(
    val tipo: TipoDePassagem,
    private val foto: Imagem,
    private val cores: IntArray,
    private val titulo: String = "",
    private val detalhe: String = "",
) {
    private val w = foto.largura
    private val h = foto.altura
    private val cx = w / 2
    private val cy = h / 2
    private val zoom = if (w > 200) 2 else 1
    private val canto = sqrt((w * w + h * h).toFloat()) / 2f

    private var t = 0f

    private val duracao: Float = when (tipo) {
        TipoDePassagem.CORTE -> if (titulo.isEmpty()) 0.7f else 1.3f
        TipoDePassagem.ESTILHACO -> if (titulo.isEmpty()) CACOS else 2.95f
        TipoDePassagem.ECLIPSE -> 0.95f
        TipoDePassagem.BRASA -> 1.1f
        TipoDePassagem.POEIRA -> 0.45f
    }

    private val segura: Float = when (tipo) {
        TipoDePassagem.CORTE -> if (titulo.isEmpty()) 0.35f else 0.9f
        TipoDePassagem.ESTILHACO -> if (titulo.isEmpty()) TRINCA else 2.45f
        TipoDePassagem.ECLIPSE -> 0.42f
        TipoDePassagem.BRASA -> 0.3f
        TipoDePassagem.POEIRA -> 0.1f
    }

    val acabou: Boolean get() = t >= duracao

    /** A tela nova ainda está coberta. */
    val segurando: Boolean get() = t < segura

    fun andar(segundos: Float) {
        t += segundos
    }

    /** Um toque: a tela nova começa a andar já. */
    fun soltar() {
        t = maxOf(t, segura)
    }

    fun desenhar(p: Pincel) {
        if (acabou) return
        when (tipo) {
            TipoDePassagem.CORTE -> corte(p)
            TipoDePassagem.ESTILHACO -> {
                if (titulo.isNotEmpty()) nomeDoChefe(p)
                if (t < CACOS) estilhaco(p)
            }
            TipoDePassagem.ECLIPSE -> eclipse(p)
            TipoDePassagem.BRASA -> brasa(p)
            TipoDePassagem.POEIRA -> poeira(p)
        }
    }

    // ---- O corte ---------------------------------------------------------------------------------------------

    private fun corte(p: Pincel) {
        val abre = acelera(fase(t, 0.1f, 0.6f))
        // A lâmina passa de baixo, à esquerda, para cima, à direita; cada metade foge para o seu lado.
        val longe = abre * canto * 1.25f
        val desliza = abre * canto * 0.5f
        if (abre <= 0f) p.imagem(foto, 0, 0)
        else if (abre < 1f) for (lado in intArrayOf(-1, 1)) metade(p, lado, NX * longe * lado + EX * desliza * lado, NY * longe * lado + EY * desliza * lado, abre)
        // O fio da lâmina: atravessa a tela num instante e se apaga.
        val risco = fase(t, 0f, 0.09f)
        val some = 1f - fase(t, 0.16f, 0.42f)
        if (some > 0f) {
            val grosso = (1.2f + 3.2f * fase(t, 0.04f, 0.1f)) * some * zoom
            val de = -canto
            val ate = -canto + 2f * canto * risco
            var d = de
            while (d < ate) {
                // Mais grosso no meio, em ponta nas beiras.
                val meia = grosso * (1f - (d / canto) * (d / canto)).coerceAtLeast(0f)
                val x = cx + EX * d
                val y = cy + EY * d
                p.linhaV(x.roundToInt(), (y - meia - 1f).roundToInt(), (2f * meia + 3f).roundToInt(), Cor.comAlfa(cores[3], (210 * some).toInt()))
                p.linhaV(x.roundToInt(), (y - meia).roundToInt(), (2f * meia + 1f).roundToInt(), Cor.comAlfa(Paleta.BRANCO, (255 * some).toInt()))
                d += 1f
            }
        }
        // As faíscas saltam do corte.
        val f = t - 0.08f
        if (f in 0f..0.55f) for (i in 0 until 26 * zoom) {
            val k = f / (0.25f + 0.3f * sorte(i, 1))
            if (k >= 1f) continue
            val d = (sorte(i, 2) - 0.5f) * 2f * canto
            val lado = if (i % 2 == 0) 1f else -1f
            val voa = lado * (6f + 34f * sorte(i, 3)) * suave(k) * zoom
            val x = cx + EX * d + NX * voa + EX * voa * 0.6f
            val y = cy + EY * d + NY * voa + 26f * k * k * zoom
            val cor = Cor.comAlfa(if (k < 0.4f) Paleta.BRANCO else cores[3], (255 * (1f - k)).toInt())
            p.linha(x.roundToInt(), y.roundToInt(), (x - EX * lado * 3f * zoom).roundToInt(), (y - EY * lado * 3f * zoom).roundToInt(), cor)
        }
        Cinema.camada(p, w, h, Paleta.BRANCO, 0.6f * (1f - fase(t, 0.08f, 0.2f)) * (if (t >= 0.08f) 1f else 0f))
        if (titulo.isNotEmpty()) nomeDaLuta(p)
    }

    /** Uma metade da foto, do [lado] dela do corte, deslocada por ([ox], [oy]), com a beira do corte acesa. */
    private fun metade(p: Pincel, lado: Int, ox: Float, oy: Float, abre: Float) {
        val dx = ox.roundToInt()
        val dy = oy.roundToInt()
        val beira = 3f * zoom
        for (y in maxOf(0, dy) until minOf(h, h + dy)) {
            val sy = y - dy
            for (x in maxOf(0, dx) until minOf(w, w + dx)) {
                val sx = x - dx
                val funda = ((sx - cx) * NX + (sy - cy) * NY) * lado
                if (funda < 0f) continue
                var c = foto[sx, sy]
                if (funda < beira) c = Cor.misturar(c, if (funda < beira / 3f) Paleta.BRANCO else cores[3], (1f - funda / beira) * (1f - abre * 0.6f))
                p.ponto(x, y, c)
            }
        }
    }

    /** O nome da luta numa faixa escura que se abre no meio da tela e se fecha. */
    private fun nomeDaLuta(p: Pincel) {
        val entra = suave(fase(t, 0.2f, 0.42f))
        val sai = fase(t, 1.02f, duracao)
        if (entra <= 0f || sai >= 1f) return
        val meia = (if (detalhe.isEmpty()) 12 else 17) * zoom * (1f - acelera(sai))
        val largura = entra * (w / 2f + 12f)
        for (dy in -meia.toInt()..meia.toInt()) {
            // As pontas da faixa são cortadas na mesma diagonal do golpe.
            val torto = (-dy * 0.8f).roundToInt()
            val x0 = (cx - largura).roundToInt() + torto
            val x1 = (cx + largura).roundToInt() + torto
            val borda = abs(dy) >= meia.toInt()
            p.linhaH(x0, cy + dy, x1 - x0, if (borda) cores[3] else Cor.comAlfa(cores[0], 214))
        }
        val corte = Cinema.corteQueCabe(titulo, (if (w == h) w * 9 / 10 else w - 16), 2 * zoom)
        val alto = Cinema.alturaDoLetreiro(corte.fator)
        // O nome vem de um lado e o detalhe do outro; na saída, seguem em frente.
        val foge = ((1f - entra) * -w * 0.6f + acelera(sai) * w).roundToInt()
        val alfa = (1f - sai).coerceIn(0f, 1f)
        val y = cy - alto / 2 - (if (detalhe.isEmpty()) 0 else 4 * zoom)
        Cinema.letreiro(p, titulo, cx + foge + ((t - 0.4f).coerceAtLeast(0f) * 5f).roundToInt(), y, corte, cores, fase(t, 0.45f, 0.85f), alfa)
        if (detalhe.isNotEmpty()) {
            Cinema.espacadoNoCentro(p, detalhe.uppercase(), cx - foge, y + alto + 4 * zoom, Cor.comAlfa(Paleta.BRANCO, (255 * alfa).toInt()), Fontes.mini, 1)
        }
    }

    // ---- O estilhaço ------------------------------------------------------------------------------------------

    private class Caco(val x: Float, val y: Float, val vx: Float, val vy: Float, val giraX: Float, val giraY: Float, val espera: Float)

    private val colunas = 5
    private val linhas = maxOf(5, h * colunas / w)
    private val cacos: List<Caco> by lazy {
        List(colunas * linhas) { i ->
            val x = (i % colunas + 0.15f + 0.7f * sorte(i, 11)) * w / colunas
            val y = (i / colunas + 0.15f + 0.7f * sorte(i, 12)) * h / linhas
            val dx = x - cx
            val dy = y - cy
            val d = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val forca = canto * (0.7f + 0.8f * sorte(i, 13))
            Caco(x, y, dx / d * forca, dy / d * forca - canto * 0.25f, 3f + 6f * sorte(i, 14), 3f + 6f * sorte(i, 15), d / canto * 0.14f)
        }
    }

    /** O caco de cada pixel da foto: o do centro mais perto. */
    private val dono: IntArray by lazy {
        IntArray(w * h) { i ->
            val x = i % w
            val y = i / w
            val c = x * colunas / w
            val l = y * linhas / h
            var melhor = 0
            var menor = Float.MAX_VALUE
            for (ll in maxOf(0, l - 1)..minOf(linhas - 1, l + 1)) for (cc in maxOf(0, c - 1)..minOf(colunas - 1, c + 1)) {
                val k = cacos[ll * colunas + cc]
                val d = (k.x - x) * (k.x - x) + (k.y - y) * (k.y - y)
                if (d < menor) {
                    menor = d
                    melhor = ll * colunas + cc
                }
            }
            melhor
        }
    }

    private fun trinca(x: Int, y: Int): Boolean {
        val i = y * w + x
        return (x + 1 < w && dono[i + 1] != dono[i]) || (y + 1 < h && dono[i + w] != dono[i])
    }

    private fun estilhaco(p: Pincel) {
        val voo = t - TRINCA
        if (voo < 0f) {
            // As trincas correm do meio para as beiras, e o vidro treme.
            val ate = suave(fase(t, 0.02f, 0.2f)) * canto * 1.1f
            val (tx, ty) = Cinema.tranco(t, 0f, TRINCA, 3f * zoom)
            for (y in 0 until h) for (x in 0 until w) {
                val sx = (x - tx).coerceIn(0, w - 1)
                val sy = (y - ty).coerceIn(0, h - 1)
                val dx = (sx - cx).toFloat()
                val dy = (sy - cy).toFloat()
                val rachado = dx * dx + dy * dy < ate * ate
                val c = foto[sx, sy]
                p.ponto(x, y, if (rachado && trinca(sx, sy)) Paleta.BRANCO else if (rachado) Cor.misturar(c, cores[1], 0.25f) else c)
            }
            Cinema.camada(p, w, h, Paleta.BRANCO, 0.75f * (1f - fase(t, 0f, 0.12f)))
            return
        }
        // Cada caco gira, encolhe e cai para fora.
        val n = cacos.size
        val desloca = FloatArray(n * 2)
        val aperta = FloatArray(n * 2)
        val some = FloatArray(n)
        for ((i, c) in cacos.withIndex()) {
            val k = ((voo - c.espera) / (CACOS - TRINCA - 0.14f)).coerceIn(0f, 1f)
            desloca[i * 2] = c.x + c.vx * k * (0.35f + 0.9f * k)
            desloca[i * 2 + 1] = c.y + c.vy * k * (0.35f + 0.5f * k) + canto * 1.3f * k * k
            val tamanho = 1f - 0.25f * k - 0.75f * k * k * k
            aperta[i * 2] = cos(k * c.giraX) * tamanho
            aperta[i * 2 + 1] = cos(k * c.giraY * 0.6f) * tamanho
            some[i] = k
        }
        for (y in 0 until h) for (x in 0 until w) {
            val i = dono[y * w + x]
            val k = some[i]
            if (k >= 1f) continue
            val c = cacos[i]
            val px = desloca[i * 2] + (x - c.x) * aperta[i * 2]
            val py = desloca[i * 2 + 1] + (y - c.y) * aperta[i * 2 + 1]
            // De lado, o vidro brilha.
            val claro = 1f - abs(aperta[i * 2] * aperta[i * 2 + 1])
            val cor = if (trinca(x, y)) Cor.misturar(Paleta.BRANCO, cores[3], k) else Cor.misturar(foto[x, y], cores[4], 0.55f * claro * claro)
            p.ponto(px.roundToInt(), py.roundToInt(), cor)
        }
        Cinema.camada(p, w, h, cores[4], 0.5f * (1f - fase(voo, 0f, 0.18f)))
    }

    /**
     * O nome do chefe: o campo escurece entre duas barras, o nome chega enorme, bate no meio da tela e treme, com um anel
     * de choque. A última palavra vai grande, e o começo ("Barão de"), pequeno em cima dela.
     */
    private fun nomeDoChefe(p: Pincel) {
        val f = Fontes.normal
        val bate = CACOS - 0.25f
        val some = 1f - macio(fase(t, segura, duracao))
        Cinema.camada(p, w, h, cores[0], 0.72f * some)
        val barra = (suave(fase(t, TRINCA, CACOS)) * some * (if (w == h) h * 16 / 100 else h * 9 / 100)).toInt()
        p.retangulo(0, 0, w, barra, Paleta.PRETO)
        p.retangulo(0, h - barra, w, barra, Paleta.PRETO)
        if (barra > 0) {
            p.linhaH(0, barra, w, Cor.comAlfa(cores[2], (255 * some).toInt()))
            p.linhaH(0, h - barra - 1, w, Cor.comAlfa(cores[2], (255 * some).toInt()))
        }
        // As brasas sobem do campo.
        for (i in 0 until 26 * zoom) {
            val q = (t * (0.35f + 0.4f * sorte(i, 41)) + sorte(i, 42)) % 1f
            val x = sorte(i, 43) * w + 5f * sin(q * 7f + i)
            val y = h - barra - q * (h - 2 * barra)
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(if (i % 3 == 0) cores[4] else cores[3], (230 * (1f - q) * some * fase(t, TRINCA, CACOS)).toInt()))
        }
        val antes = titulo.substringBeforeLast(' ', "")
        val palavra = titulo.substringAfterLast(' ')
        val largura = if (w == h) w * 88 / 100 else w - 18
        val corte = Cinema.corteQueCabe(palavra, largura, 3 * zoom)
        val alto = Cinema.alturaDoLetreiro(corte.fator)
        val topo = cy - alto / 2 - (if (antes.isEmpty()) 2 * zoom else 0)
        val cai = fase(t, bate - 0.2f, bate)
        if (cai <= 0f) return
        val passou = t - bate
        val (tx, ty) = Cinema.tranco(t, bate, 0.35f, 4f * zoom)
        p.deslocado(tx, ty) {
            if (cai < 1f) {
                // O nome vem de perto: maior e mais apagado, até bater.
                val perto = Cinema.Corte(corte.fator + ((1f - cai) * 3f * zoom).roundToInt(), corte.extra)
                Cinema.letreiro(p, palavra, cx, cy - Cinema.alturaDoLetreiro(perto.fator) / 2, perto, cores, 0f, 0.35f + 0.65f * cai)
                return@deslocado
            }
            Cinema.onda(p, passou, 0f, 0.5f, cx, cy, canto * 1.1f, 0.6f, 4f * zoom, cores[4])
            Cinema.faiscas(p, passou, cx, cy, 30 * zoom, canto * 0.9f, cores, semente = titulo.length)
            Cinema.letreiro(p, palavra, cx, topo, corte, cores, fase(t, bate + 0.45f, bate + 0.95f), some)
            val chega = suave(fase(passou, 0.12f, 0.35f))
            if (antes.isNotEmpty() && chega > 0f) {
                Cinema.espacadoNoCentro(p, antes, cx - ((1f - chega) * w / 2).toInt(), topo - 12 - f.topoMaiuscula + 2, Cor.comAlfa(cores[4], (255 * some * chega).toInt()), f, 1)
            }
            // O fio e o detalhe embaixo.
            val fio = (suave(fase(passou, 0.1f, 0.45f)) * largura * 0.42f).toInt()
            val yFio = topo + alto + 5
            for (dx in -fio..fio) p.ponto(cx + dx, yFio, Cor.comAlfa(cores[3], (240 * some * (1f - abs(dx) / (fio + 1f))).toInt()))
            if (detalhe.isNotEmpty() && chega > 0f) {
                Cinema.espacadoNoCentro(p, detalhe.uppercase(), cx + ((1f - chega) * w / 2).toInt(), yFio + 6, Cor.comAlfa(Paleta.TEXTO, (255 * some * chega).toInt()), Fontes.mini, 1)
            }
        }
        if (passou >= 0f) Cinema.camada(p, w, h, cores[4], 0.55f * (1f - fase(passou, 0f, 0.16f)))
    }

    // ---- O eclipse --------------------------------------------------------------------------------------------------

    private fun eclipse(p: Pincel) {
        val fecha = fase(t, 0f, 0.38f)
        if (fecha < 1f) {
            val raio = (0.06f + 0.94f * fecha * fecha) * canto * 1.04f
            p.imagem(foto, 0, 0)
            disco(p, cx, cy, raio)
            // A coroa em volta da lua, com os raios tremendo.
            val brilha = 9f * zoom * (0.6f + 0.4f * fecha)
            for (y in 0 until h) for (x in 0 until w) {
                val dx = (x - cx).toFloat()
                val dy = (y - cy).toFloat()
                val d = sqrt(dx * dx + dy * dy) - raio
                if (d < 0f || d > brilha) continue
                val k = 1f - d / brilha
                if (k * k > limiar(x, y)) p.ponto(x, y, if (k > 0.75f) cores[4] else if (k > 0.45f) cores[3] else cores[2])
            }
            return
        }
        Cinema.iris(p, cx, cy, macio(fase(t, 0.42f, duracao)) * canto * 1.08f, w, h, cores, zoom)
    }

    private fun disco(p: Pincel, x: Int, y: Int, raio: Float) {
        for (dy in -raio.toInt()..raio.toInt()) {
            val meia = sqrt(raio * raio - dy * dy).toInt()
            p.linhaH(x - meia, y + dy, 2 * meia + 1, Paleta.PRETO)
        }
    }

    // ---- A brasa e a poeira ---------------------------------------------------------------------------------------------

    /** Um relevo liso de 0 a 1, em manchas de [lado] pixels. */
    private fun manchas(x: Int, y: Int, lado: Float, semente: Int): Float {
        val fx = x / lado
        val fy = y / lado
        val x0 = floor(fx).toInt()
        val y0 = floor(fy).toInt()
        val kx = macio(fx - x0)
        val ky = macio(fy - y0)
        fun no(c: Int, l: Int) = sorte(c + l * 131, semente)
        val a = no(x0, y0) + (no(x0 + 1, y0) - no(x0, y0)) * kx
        val b = no(x0, y0 + 1) + (no(x0 + 1, y0 + 1) - no(x0, y0 + 1)) * kx
        return a + (b - a) * ky
    }

    /** A hora em que cada pixel da foto some, de 0 a 1: as beiras antes, em manchas (a brasa); ou só em manchas (a poeira). */
    private val hora: FloatArray by lazy {
        FloatArray(w * h) { i ->
            val x = i % w
            val y = i / w
            val m = 0.65f * manchas(x, y, 22f * zoom, 5) + 0.35f * manchas(x, y, 8f * zoom, 6)
            if (tipo == TipoDePassagem.BRASA) {
                val dx = (x - cx).toFloat()
                val dy = (y - cy).toFloat()
                0.55f * (1f - sqrt(dx * dx + dy * dy) / canto) + 0.45f * m
            } else {
                0.6f * m + 0.4f * limiar(x, y)
            }
        }
    }

    private fun brasa(p: Pincel) {
        val k = fase(t, 0.02f, duracao) * 1.2f
        for (y in 0 until h) for (x in 0 until w) {
            val falta = hora[y * w + x] - k
            if (falta < 0f) continue
            val c = foto[x, y]
            p.ponto(
                x, y,
                when {
                    falta < 0.025f -> FOGO[4]
                    falta < 0.055f -> FOGO[3]
                    falta < 0.095f -> FOGO[2]
                    falta < 0.15f -> Cor.misturar(FOGO[0], c, (falta - 0.095f) / 0.055f * 0.5f)
                    falta < 0.24f -> Cor.misturar(FOGO[1], c, 0.45f + (falta - 0.15f) / 0.09f * 0.55f)
                    else -> c
                },
            )
        }
        // As fagulhas sobem do papel.
        for (i in 0 until 30 * zoom) {
            val q = (t - sorte(i, 21) * 0.7f) / 0.5f
            if (q <= 0f || q >= 1f) continue
            val a = sorte(i, 22) * VOLTA
            val d = canto * (1f - 0.8f * k.coerceAtMost(1f)) * (0.7f + 0.4f * sorte(i, 23))
            val x = cx + cos(a) * d + sin(q * 9f + i) * 3f
            val y = cy + sin(a) * d - q * 40f * zoom
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(if (i % 3 == 0) FOGO[4] else FOGO[3], (255 * (1f - q)).toInt()))
        }
    }

    private fun poeira(p: Pincel) {
        val k = fase(t, 0f, duracao)
        for (y in 0 until h) for (x in 0 until w) if (hora[y * w + x] >= k) p.ponto(x, y, foto[x, y])
    }

    /** O nome da luta ou do chefe que não cabe no [ap], para os testes. */
    fun problemas(ap: Aparelho): List<String> {
        if (titulo.isEmpty()) return emptyList()
        val chefe = tipo == TipoDePassagem.ESTILHACO
        val palavra = if (chefe) titulo.substringAfterLast(' ') else titulo
        val largura = if (chefe) (if (w == h) w * 88 / 100 else w - 18) else (if (w == h) w * 9 / 10 else w - 16)
        val corte = Cinema.corteQueCabe(palavra, largura, (if (chefe) 3 else 2) * zoom)
        val meia = Cinema.alturaDoLetreiro(corte.fator) / 2
        val espaco = 2 * ap.meiaLarguraNaFaixa(cy - meia, cy + meia)
        return if (Cinema.larguraDoLetreiro(palavra, corte) > espaco) listOf("\"$palavra\" sai da tela") else emptyList()
    }

    companion object {
        /** Quando o vidro solta os cacos, e quando o último sai da tela. */
        private const val TRINCA = 0.32f
        private const val CACOS = 1.15f

        /** A direção do golpe e a perpendicular dele. */
        private const val EX = 0.906f
        private const val EY = -0.423f
        private const val NX = 0.423f
        private const val NY = 0.906f

        private val FOGO = intArrayOf(Cor.rgb(0x140608), Cor.rgb(0x5A1A10), Cor.rgb(0xC8421A), Cor.rgb(0xFF9A2C), Cor.rgb(0xFFF0B0))
    }
}
