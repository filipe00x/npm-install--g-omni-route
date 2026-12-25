package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.AcertoDaUlt
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.CadeiaDaUlt
import io.github.filipe00x.rpg.combate.CanalDaUlt
import io.github.filipe00x.rpg.combate.ClaraoDaUlt
import io.github.filipe00x.rpg.combate.CorridaDaUlt
import io.github.filipe00x.rpg.combate.DEPOIS_DO_IMPACTO
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.FaixaDaUlt
import io.github.filipe00x.rpg.combate.FormaDaUlt
import io.github.filipe00x.rpg.combate.GolpesDaUlt
import io.github.filipe00x.rpg.combate.IMPACTO
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.MarcaNoMonstro
import io.github.filipe00x.rpg.combate.OndaDaUlt
import io.github.filipe00x.rpg.combate.ProjetilDaUlt
import io.github.filipe00x.rpg.combate.QuedaDaUlt
import io.github.filipe00x.rpg.combate.Reforco
import io.github.filipe00x.rpg.combate.RestoDaUlt
import io.github.filipe00x.rpg.combate.SaltoDaUlt
import io.github.filipe00x.rpg.combate.TipoDeNumero
import io.github.filipe00x.rpg.combate.UltsDoHeroi
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.ZonaDaUlt
import io.github.filipe00x.rpg.combate.anguloNoChao
import io.github.filipe00x.rpg.combate.diferencaDeAngulo
import io.github.filipe00x.rpg.combate.distanciaNoChao
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Cinco tons de cada elemento das ults, do mais escuro ao mais claro (como as cores das [Lendas]). */
internal object CoresDaUlt {
    private fun tons(vararg rgb: Int) = IntArray(rgb.size) { Cor.rgb(rgb[it]) }

    val FISICO = tons(0x16161E, 0x464656, 0x8E8E9C, 0xC4CCDA, 0xF4F4EC)
    val FOGO = tons(0x2A0804, 0x7A1A08, 0xD8481A, 0xF8A030, 0xFFEEA8)
    val GELO = tons(0x06101E, 0x1C4A78, 0x4C9AD8, 0x9CDCF8, 0xEAFBFF)
    val RAIO = tons(0x12102A, 0x34308A, 0x7C78F0, 0xF8E048, 0xFFFDE0)
    val LUZ = tons(0x2A1C06, 0x8A6418, 0xE0A830, 0xF8E070, 0xFFFBE0)
    val TREVAS = tons(0x0A0418, 0x2A1056, 0x5628A8, 0xA070F4, 0xECD8FF)
    val NATUREZA = tons(0x04100A, 0x0E3A22, 0x1E7A44, 0x60D070, 0xDCFFBC)
    val AGUA = tons(0x04101C, 0x0C3A5C, 0x1E78B4, 0x50C0F0, 0xD8F6FF)
    val LUA = tons(0x060A18, 0x14285A, 0x2C58A4, 0x8CB8F4, 0xE0F0FF)
    val SANGUE = tons(0x14040A, 0x4A0C18, 0x9C2028, 0xE83C3C, 0xFFC8B8)
    val AREIA = tons(0x1A1204, 0x5A4214, 0xA88A40, 0xE2C886, 0xFFF4D0)
    val VENENO = tons(0x0A1404, 0x2A4A0C, 0x5C9C1C, 0xA8E040, 0xEAFFC0)

    /** O forcado do começo: palha e ferro velho. */
    val PALHA = tons(0x1A1206, 0x5A4418, 0xA88A40, 0xE8D088, 0xFFF6D8)

    fun de(e: Elemento): IntArray = when (e) {
        Elemento.FISICO -> FISICO
        Elemento.FOGO -> FOGO
        Elemento.GELO -> GELO
        Elemento.RAIO -> RAIO
        Elemento.LUZ -> LUZ
        Elemento.TREVAS -> TREVAS
        Elemento.NATUREZA -> NATUREZA
        Elemento.AGUA -> AGUA
        Elemento.LUA -> LUA
        Elemento.SANGUE -> SANGUE
        Elemento.AREIA -> AREIA
        Elemento.VENENO -> VENENO
    }

    /**
     * As cores da ult de [arma] com o [elemento]: as do elemento; nas físicas, as da classe ([Lendas]) quando a
     * arma é pura, ou as do rastro dela.
     */
    fun daUlt(arma: Arma, elemento: Elemento): IntArray {
        if (elemento != Elemento.FISICO) return de(elemento)
        if (arma == Arma.FORCADO) return PALHA
        val a = AtaqueDaArma.de(arma)
        if (a.pura || a.cor1 == a.cor2) return Lendas.da(arma.tipo).cores
        return intArrayOf(
            Cor.misturar(a.cor1, Paleta.PRETO, 0.8f), Cor.misturar(a.cor1, Paleta.PRETO, 0.5f), a.cor1, a.cor2,
            Cor.misturar(a.cor2, Paleta.BRANCO, 0.6f),
        )
    }
}

/**
 * A ult na tela, do começo ao fim, como um acontecimento:
 * - a **carga**: a luta para, o mundo escurece, as linhas de ação fecham no herói, que junta a luz da arma; a
 *   forma da ult aparece no chão com o tamanho e a direção de verdade, e quem vai ser pego pisca de branco;
 * - o **disparo**: o clarão na cor da ult e a pancada de cada forma (a onda, a faixa, a queda, a zona, o salto,
 *   a corrida, a corrente, o canal), com faíscas e o tranco da tela (o da [Batalha], que respeita a opção);
 * - o **depois**: o que fica no chão (a cratera, a geada, a luz, a marca do corte) e os reforços em volta do herói.
 *
 * Tudo na cor da ult ([cores]): a do elemento, ou a da classe nas físicas. As marcas de perigo dos monstros
 * continuam por cima de tudo (quem chama desenha a borda delas depois).
 */
internal class UltsNaTela(private val batalha: Batalha, private val alturaDo: (Inimigo) -> Int) {
    private val u: UltsDoHeroi get() = batalha.ults
    private val h get() = batalha.heroi
    private val relogio get() = batalha.relogio

    /** As cores desta ult, do escuro ao claro (a arma não muda no meio da luta). */
    val cores: IntArray = CoresDaUlt.daUlt(batalha.ults.arma, batalha.ults.ult.elemento)

    private fun tons(e: Elemento) = if (e == Elemento.FISICO || e == u.ult.elemento) cores else CoresDaUlt.de(e)

    /** O maior tempo que cada reforço teve desta vez (para o arco do tempo que falta). */
    private val totais = FloatArray(Reforco.entries.size)

    // ---- A carga ------------------------------------------------------------------------------------

    /** O quanto o mundo escureceu na carga, de 0 a 1. */
    val escuro: Float get() = if (u.carregando) Cinema.suave(Cinema.fase(u.carga, 0f, ESCURECE)) else 0f

    /**
     * O escuro da carga sobre a vista ([x], [y], [largura], [altura]): o mundo apaga e as linhas de ação fecham
     * em volta do herói, em ([hx], [hy]) na imagem.
     */
    fun escurecer(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, hx: Int, hy: Int) {
        val k = escuro
        if (k <= 0f) return
        p.retangulo(x, y, largura, altura, Cor.comAlfa(Cor.misturar(cores[0], Paleta.PRETO, 0.45f), (175 * k).toInt()))
        // As linhas fecham no herói enquanto a carga enche (trocando de desenho 12 vezes por segundo).
        val fecha = 0.35f + 0.6f * Cinema.suave(Cinema.fase(u.carga, 0f, 0.45f))
        Cinema.linhasDeAcao(p, hx, hy, largura, altura, (relogio * 12f).toInt(), fecha, Cor.comAlfa(cores[4], (130 * k).toInt()))
    }

    /** A forma da ult no chão, durante a carga: cresce do herói, com a borda clara e uma onda que corre para fora. */
    fun previa(p: Pincel) {
        if (!u.carregando) return
        val cresce = Cinema.suave(Cinema.fase(u.carga, 0f, CRESCE))
        val pulso = (u.carga / PULSO) % 1f
        val hx = h.x
        val hy = h.y
        val fx = u.faixas
        val f = u.forma
        when {
            fx != null -> for (k in fx.angulos) {
                val a = u.angulo + k
                faixaNaPrevia(p, hx, hy, a, min(fx.comprimento, u.ateABorda(hx, hy, a)) * cresce, fx.largura, pulso)
            }
            f is FormaDaUlt.NoHeroi -> circuloNaPrevia(p, hx, hy, f.raio * cresce, pulso)
            f is FormaDaUlt.NoPonto -> pontoNaPrevia(p, f, cresce, pulso)
            f is FormaDaUlt.Cone -> lequeNaPrevia(p, hx, hy, f.raio * cresce, u.angulo, f.abertura * GRAU, pulso)
            f is FormaDaUlt.Linha ->
                faixaNaPrevia(p, hx, hy, u.angulo, min(f.comprimento, u.ateABorda(hx, hy, u.angulo)) * cresce, f.largura, pulso)
            f is FormaDaUlt.Investida ->
                faixaNaPrevia(p, hx, hy, u.angulo, max(0f, min(f.comprimento, u.ateABorda(hx, hy, u.angulo) - 2f)) * cresce, f.largura, pulso)
            f is FormaDaUlt.Alvo -> alvoNaPrevia(p, f)
            else -> Unit
        }
    }

    /** Atrás do herói, na carga: a luz da ult juntando, os anéis que fecham nos pés ([x], [y]) e, nos reforços, a coluna. */
    fun atrasDoHeroi(p: Pincel, x: Int, y: Int) {
        if (!u.carregando) return
        val c = u.carga
        val pulso = 0.85f + 0.15f * sin(relogio * 30f)
        Cinema.brilho(p, x.toFloat(), y - 10f, (16f + 12f * Cinema.fase(c, 0f, 0.4f)) * pulso, cores[3], 0.7f)
        for (i in 0 until 2) {
            val k = ((c + i * 0.17f) / 0.34f) % 1f
            val r = 26f * (1f - Cinema.suave(k)) + 3f
            Cinema.anel(p, x, y, r, r * ACH, 1.2f, Cor.comAlfa(cores[4], (230 * k).toInt()))
        }
        if (u.forma == FormaDaUlt.Reforco) Cinema.coluna(p, x, y - 44, y + 1, 5f + 2f * pulso, relogio, cores, 0.5f * escuro)
    }

    /** Na frente do herói, na carga: as faíscas que voam para ele e, no fim, a luz que aperta antes de estourar. */
    fun naFrenteDoHeroi(p: Pincel, x: Int, y: Int) {
        if (!u.carregando) return
        val c = u.carga
        for (i in 0 until 14) {
            val vida = 0.3f + 0.15f * Cinema.sorte(i, 3)
            val k = ((c + vida * Cinema.sorte(i, 4)) / vida) % 1f
            val a = Cinema.VOLTA * Cinema.sorte(i, 5) + k * 1.5f
            val d = 30f * (1f - k) * (1f - 0.3f * k)
            val px = x + cos(a) * d
            val py = y - 10f + sin(a) * d * 0.8f
            p.pt(px, py, if (k > 0.7f) Paleta.BRANCO else cores[4 - i % 2])
            if (k < 0.6f) p.pt(px + cos(a) * 1.5f, py + sin(a) * 1.2f, Cor.comAlfa(cores[3], 150))
        }
        val fim = 1f - (u.falta / 0.12f).coerceIn(0f, 1f)
        if (fim > 0f) {
            Cinema.brilho(p, x.toFloat(), y - 10f, 10f + 8f * fim, Paleta.BRANCO, 0.6f * fim)
            Cinema.estrela(p, x, y - 12, 2 + (fim * 5f).toInt(), cores[4])
        }
    }

    /**
     * O nome da ult em letras grandes, que caem na carga e somem [NOME] s depois do disparo, com o meio em [cx] e
     * o alto das letras em [topo], em até [largura] pixels (no máximo [maximo] vezes maior). Devolve se desenhou.
     */
    fun nome(p: Pincel, cx: Int, topo: Int, largura: Int, maximo: Int): Boolean {
        if (!nomeAparece()) return false
        val desde = relogio - u.comecouEm
        val depois = if (u.carregando) 0f else relogio - u.soltouEm
        val corte = Cinema.corteQueCabe(u.ult.nome, largura, maximo)
        val alfa = if (depois > NOME - 0.25f) ((NOME - depois) / 0.25f).coerceIn(0f, 1f) else 1f
        if (alfa < 1f) {
            Cinema.letreiro(p, u.ult.nome, cx, topo, corte, cores, alfa = alfa)
        } else {
            Cinema.letreiroQueCai(p, u.ult.nome, cx, topo, corte, cores, desde, brilho = Cinema.fase(desde, 0.35f, 0.9f), passo = 0.03f, alto = 14f)
        }
        return true
    }

    /** Se o nome da ult está na tela agora. */
    fun nomeAparece(): Boolean {
        if (u.comecouEm < 0f || relogio < u.comecouEm) return false
        if (u.carregando) return true
        return u.soltouEm >= u.comecouEm && relogio - u.soltouEm <= NOME
    }

    // ---- As formas na carga --------------------------------------------------------------------------

    /**
     * Pinta, pixel a pixel, a área em que [dentro] é verdade, na caixa de ([x0], [y0]) a ([x1], [y1]) e só dentro
     * da zona: a borda de 1 pixel (com traços brancos que andam), o xadrez de 25% e a onda que corre para fora
     * ([pulso], de 0 a 1, contra a [distancia] de 0 a 1 de cada ponto).
     */
    private inline fun area(
        p: Pincel,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        pulso: Float,
        dentro: (Float, Float) -> Boolean,
        distancia: (Float, Float) -> Float,
    ) {
        val borda = cores[4]
        val fundo = Cor.comAlfa(cores[3], 140)
        val onda = Cor.comAlfa(cores[4], 190)
        val anda = (relogio * 24f).toInt()
        val zona = batalha.zonaRaio + 0.5f
        for (y in floor(y0).toInt() - 1..ceil(y1).toInt() + 1) {
            for (x in floor(x0).toInt() - 1..ceil(x1).toInt() + 1) {
                val px = x + 0.5f
                val py = y + 0.5f
                val naZona = batalha.distanciaNaZona(px, py)
                if (naZona > zona || !dentro(px, py)) continue
                val naBorda = naZona > zona - 1f || !dentro(px - 1f, py) || !dentro(px + 1f, py) || !dentro(px, py - 1f) || !dentro(px, py + 1f)
                val cor = when {
                    naBorda -> if ((x + y + anda) % 9 < 2) Paleta.BRANCO else borda
                    abs(distancia(px, py) - pulso) < 0.045f -> onda
                    (x and 1) == 0 && (y and 1) == 0 -> fundo
                    else -> 0
                }
                if (cor != 0) p.ponto(x, y, cor)
            }
        }
    }

    private fun circuloNaPrevia(p: Pincel, cx: Float, cy: Float, raio: Float, pulso: Float) {
        if (raio < 1f) return
        area(
            p, cx - raio, cy - raio * ACH, cx + raio, cy + raio * ACH, pulso,
            { x, y -> distanciaNoChao(cx, cy, x, y) <= raio },
            { x, y -> distanciaNoChao(cx, cy, x, y) / raio },
        )
    }

    private fun lequeNaPrevia(p: Pincel, cx: Float, cy: Float, raio: Float, angulo: Float, abertura: Float, pulso: Float) {
        if (raio < 1f) return
        val meia = abertura / 2f
        area(
            p, cx - raio, cy - raio * ACH, cx + raio, cy + raio * ACH, pulso,
            { x, y ->
                val d = distanciaNoChao(cx, cy, x, y)
                d <= raio && (d < 1.5f || abs(diferencaDeAngulo(anguloNoChao(cx, cy, x, y), angulo)) <= meia)
            },
            { x, y -> distanciaNoChao(cx, cy, x, y) / raio },
        )
    }

    private fun faixaNaPrevia(p: Pincel, x0: Float, y0: Float, angulo: Float, comprimento: Float, largura: Float, pulso: Float) {
        if (comprimento < 1f) return
        val ux = cos(angulo)
        val uy = sin(angulo)
        val meia = largura / 2f
        val fimX = x0 + ux * comprimento
        val fimY = y0 + uy * comprimento * ACH
        val margem = meia + 2f
        area(
            p, min(x0, fimX) - margem, min(y0, fimY) - margem, max(x0, fimX) + margem, max(y0, fimY) + margem, pulso,
            { x, y ->
                val dx = x - x0
                val dy = (y - y0) / ACH
                val ao = dx * ux + dy * uy
                ao in 0f..comprimento && abs(-dx * uy + dy * ux) <= meia
            },
            { x, y -> ((x - x0) * ux + (y - y0) / ACH * uy) / comprimento },
        )
        // As setas que correm para a frente: a direção da ult.
        val passo = 14f
        var d = (relogio * 40f) % passo + 4f
        while (d < comprimento - 3f) {
            seta(p, x0 + ux * d, y0 + uy * d * ACH, angulo, min(meia + 1f, 4f), Cor.comAlfa(cores[4], 220))
            d += passo
        }
    }

    private fun pontoNaPrevia(p: Pincel, f: FormaDaUlt.NoPonto, cresce: Float, pulso: Float) {
        val hx = h.x
        val hy = h.y
        anelTracejado(p, hx, hy, f.ate + f.raio, Cor.comAlfa(cores[3], 140))
        val px = u.pontoX
        val py = u.pontoY
        pontilhado(p, hx, hy, hx + (px - hx) * cresce, hy + (py - hy) * cresce)
        val eclipse = u.arma == Arma.GRIMORIO_DO_ECLIPSE
        circuloNaPrevia(p, px, py, (if (eclipse) UltsDoHeroi.ABISMO_PUXA else f.raio) * cresce, pulso)
        // No eclipse, o anel de dentro é a explosão; o de fora, até onde ele puxa.
        if (eclipse) anelTracejado(p, px, py, f.raio * cresce, cores[4])
        mira(p, px, py, 5f, principal = true)
    }

    private fun alvoNaPrevia(p: Pincel, f: FormaDaUlt.Alvo) {
        anelTracejado(p, h.x, h.y, max(f.ate, f.salta), Cor.comAlfa(cores[3], 140))
        val alvo = u.alvo?.takeIf { it.vivo }
        var antes: Inimigo? = null
        for (m in u.pegos) {
            mira(p, m.x, m.y, m.raio + 4f, principal = m === alvo)
            // A corrente do arco dos raios: de um para o outro.
            if (u.arma == Arma.ARCO_DOS_RAIOS && antes != null) pontilhado(p, antes.x, antes.y - 6f, m.x, m.y - 6f)
            antes = m
        }
        if (alvo != null) pontilhado(p, h.x, h.y - 8f, alvo.x, alvo.y - 6f)
    }

    /** A mira: quatro colchetes girando em volta de ([x], [y]) no chão; a [principal] pulsa e tem o ponto no meio. */
    private fun mira(p: Pincel, x: Float, y: Float, raio: Float, principal: Boolean) {
        val cor = if (principal) cores[4] else Cor.comAlfa(cores[3], 220)
        val r = raio + if (principal) sin(relogio * 12f) else 0f
        val gira = relogio * 3f
        for (k in 0 until 4) {
            val ang = gira + k * Cinema.VOLTA / 4
            for (s in -2..2) {
                val aa = ang + s * 0.13f
                p.pt(x + cos(aa) * r, y + sin(aa) * r * ACH, cor)
            }
            p.pt(x + cos(ang) * (r - 2f), y + sin(ang) * (r - 2f) * ACH, cor)
        }
        if (principal) p.pt(x, y, Paleta.BRANCO)
    }

    /** Um anel tracejado no chão, com os traços andando: o alcance da ult. */
    private fun anelTracejado(p: Pincel, cx: Float, cy: Float, raio: Float, cor: Int) {
        if (raio < 2f) return
        val n = (Cinema.VOLTA * raio / 2f).toInt().coerceAtLeast(12)
        val anda = (relogio * 10f).toInt()
        for (i in 0 until n) {
            if ((i + anda) % 6 >= 3) continue
            val ang = i * Cinema.VOLTA / n
            p.pt(cx + cos(ang) * raio, cy + sin(ang) * raio * ACH, cor)
        }
    }

    /** Uma linha de pontos que andam de ([x0], [y0]) para ([x1], [y1]). */
    private fun pontilhado(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float) {
        val dx = x1 - x0
        val dy = y1 - y0
        val d = sqrt(dx * dx + dy * dy)
        if (d < 2f) return
        var s = (relogio * 30f) % 4f
        while (s < d) {
            p.pt(x0 + dx * s / d, y0 + dy * s / d, Cor.comAlfa(cores[4], 210))
            s += 4f
        }
    }

    /** Uma seta ">" no chão em ([x], [y]), apontando para o [angulo] (no chão). */
    private fun seta(p: Pincel, x: Float, y: Float, angulo: Float, meia: Float, cor: Int) {
        val ux = cos(angulo)
        val uy = sin(angulo)
        val bx = x - ux * meia
        val by = y - uy * meia * ACH
        p.reta(bx - uy * meia, by + ux * meia * ACH, x, y, cor)
        p.reta(bx + uy * meia, by - ux * meia * ACH, x, y, cor)
    }

    // ---- O clarão e os efeitos --------------------------------------------------------------------------

    /** Desenha um efeito da ult por cima de todos (o clarão em volta do herói e o acerto). Devolve false se não é dela. */
    fun efeito(p: Pincel, e: Efeito): Boolean {
        when (e) {
            is AcertoDaUlt -> acerto(p, e)
            is ImpactoDaUlt -> impactoPorCima(p, e)
            is ClaraoDaUlt -> {
                val cs = tons(e.elemento)
                val x = e.x.roundToInt()
                val y = e.y.roundToInt()
                Cinema.brilho(p, e.x, e.y - 10f, 14f + 22f * e.fracao, cs[4], 0.75f * (1f - e.fracao))
                Cinema.onda(p, e.idade, 0f, e.duracao, x, y, 60f, ACH, 3f, cs[4])
                Cinema.onda(p, e.idade, 0.03f, e.duracao, x, y, 40f, ACH, 2f, Paleta.BRANCO)
                Cinema.faiscas(p, e.idade, x, y - 10, 16, 34f, cs, x * 3 + y)
            }
            is RestoDaUlt -> if (e.visual == Visual.INVERNO && u.pecas.none { it is ZonaDaUlt && it.visual == Visual.CHAO_GELADO && abs(it.x - e.x) < 1f && abs(it.y - e.y) < 1f }) {
                cristais(p, e.x, e.y, e.raio, e.idade, e.duracao, tons(e.elemento), (e.x * 3f).toInt())
            }
            else -> return false
        }
        return true
    }

    /** O acerto da ult num monstro: o estouro, as faíscas e, no grande, o clarão. */
    private fun acerto(p: Pincel, e: AcertoDaUlt) {
        val cs = tons(e.elemento)
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        val f = e.fracao
        val semente = x * 7 + y * 13
        if (e.grande && e.idade < 0.08f) EfeitosDeGolpe.clarao(p, x, y, 9, cs[3], e.idade / 0.08f)
        EfeitosDeGolpe.estouro(p, x, y, if (e.grande) 16f else 10f, cs[4], f, if (e.grande) 10 else 6, semente)
        Cinema.faiscas(p, e.idade, x, y, if (e.grande) 12 else 6, if (e.grande) 20f else 12f, cs, semente)
        if (e.grande && f < 0.5f) Cinema.estrela(p, x, y, 2 + ((1f - f * 2f) * 4f).toInt(), cs[4])
    }

    // ---- O impacto ------------------------------------------------------------------------------------

    /** Quando a vista inteira piscou pela última vez (no relógio da luta): um quadro só por impacto. */
    private var piscouEm = -9f

    /**
     * O clarão da ult na vista inteira: um quadro só, fraco, no impacto principal ([suave]: mais fraco ainda, para
     * quem desligou o tremor). A luz forte fica dentro da forma (veja [impactoPorCima]).
     */
    fun clarao(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, suave: Boolean) {
        if (relogio - piscouEm < PISCA_DE_NOVO) return
        var e: ImpactoDaUlt? = null
        for (f in batalha.efeitos) if (f is ImpactoDaUlt && f.forte && f.pisca && f.idade < CLARAO_NA_TELA) e = f
        if (e == null) return
        piscouEm = relogio
        p.retangulo(x, y, largura, altura, Cor.comAlfa(tons(e.elemento)[4], if (suave) 16 else 34))
    }

    /** O chão do impacto: a forma inteira cheia de luz, embaixo de quem está nela. */
    private fun impactoNoChao(p: Pincel, e: ImpactoDaUlt) {
        val cs = tons(e.elemento)
        if (e.comprimento > 0f) {
            faixaDeImpacto(p, e, cs)
            return
        }
        val k = e.idade / IMPACTO
        if (k >= 1f || e.raio < 2f) return
        val furo = if (e.visual == Visual.AURA) 0.45f else 0f
        formaCheia(p, e.x, e.y, e.raio, e.angulo, e.abertura, k, cs, furo, e.elemento == Elemento.TREVAS)
    }

    /**
     * Por cima de todos: o clarão dentro da forma (os primeiros instantes, que lavam quem está nela), a onda de
     * choque e o que voa.
     */
    private fun impactoPorCima(p: Pincel, e: ImpactoDaUlt) {
        val cs = tons(e.elemento)
        if (e.comprimento > 0f) {
            faixaPorCima(p, e, cs)
            return
        }
        if (e.idade < CLARAO_NA_FORMA && e.raio >= 8f && e.visual != Visual.AURA) {
            val f = 1f - e.idade / CLARAO_NA_FORMA
            val claro = Cor.misturar(cs[4], Paleta.BRANCO, 0.5f)
            val cheio = e.abertura >= Cinema.VOLTA - 0.01f
            preencher(p, e.x, e.y, e.raio, e.angulo, e.abertura, Cor.comAlfa(claro, (170 * f).toInt()), 0)
            // A luz sobe da forma e lava o corpo de quem está nela.
            val meio = if (cheio) 0f else e.raio * 0.5f
            Cinema.brilho(
                p, e.x + cos(e.angulo) * meio, e.y + sin(e.angulo) * meio * ACH - 8f, e.raio * (if (cheio) 0.9f else 0.6f), claro, 0.85f * f,
            )
        }
        choque(p, e, cs)
        destrocos(p, e, cs)
    }

    /**
     * Um círculo (ou leque) cheio de luz no instante [k] (de 0 a 1) do impacto: enche de uma vez, com o miolo quase
     * branco, a borda de 2 px na cor forte e o contorno escuro (para aparecer em qualquer chão). A partir de 1/4, o
     * meio se apaga em xadrez até sobrar a borda, que some no fim. [furo]: a parte do meio que já começa apagada
     * (a aura deixa o herói à vista). Nas [trevas], o miolo é um poço preto.
     */
    private fun formaCheia(
        p: Pincel, cx: Float, cy: Float, raio: Float, angulo: Float, abertura: Float, k: Float, cs: IntArray, furo: Float, trevas: Boolean,
    ) {
        val alfa = (235 * (1f - Cinema.fase(k, 0.6f, 1f))).toInt()
        if (alfa <= 0) return
        val cheio = abertura >= Cinema.VOLTA - 0.01f
        val meia = abertura / 2f
        val buraco = max(furo, 1.05f * Cinema.suave(Cinema.fase(k, 0.25f, 1f)))
        val contorno = Cor.comAlfa(cs[1], alfa)
        val borda = Cor.comAlfa(cs[2], alfa)
        val claro = Cor.comAlfa(cs[3], alfa)
        val mais = Cor.comAlfa(cs[4], alfa)
        val miolo = Cor.comAlfa(Cor.misturar(cs[4], Paleta.BRANCO, 0.55f), alfa)
        val poco = Cor.comAlfa(Paleta.PRETO, alfa)
        // As beiras retas do leque: o seno e o cosseno de cada uma.
        val s1 = sin(angulo - meia)
        val c1 = cos(angulo - meia)
        val s2 = sin(angulo + meia)
        val c2 = cos(angulo + meia)
        val ry = raio * ACH
        for (y in floor(cy - ry).toInt()..ceil(cy + ry).toInt()) {
            val gy = (y + 0.5f - cy) / ACH
            if (gy * gy >= raio * raio) continue
            val largura = sqrt(raio * raio - gy * gy)
            for (x in floor(cx - largura).toInt()..ceil(cx + largura).toInt()) {
                val dx = x + 0.5f - cx
                val d = sqrt(dx * dx + gy * gy)
                if (d > raio) continue
                var ate = raio - d
                if (!cheio) {
                    if (d > 1.5f && abs(diferencaDeAngulo(atan2(gy, dx), angulo)) > meia) continue
                    ate = min(ate, min(abs(-s1 * dx + c1 * gy), abs(-s2 * dx + c2 * gy)))
                }
                val q = d / raio
                if (q < buraco - 0.15f) continue
                if (q < buraco && Cinema.limiar(x, y) > (q - buraco + 0.15f) / 0.15f) continue
                val cor = when {
                    ate < 1f -> contorno
                    ate < 3f -> borda
                    trevas && q < 0.24f -> poco
                    q < 0.4f -> miolo
                    q < 0.62f -> mais
                    q < 0.8f -> claro
                    Cinema.limiar(x, y) < (q - 0.8f) / 0.2f -> borda
                    else -> claro
                }
                p.ponto(x, y, cor)
            }
        }
    }

    /** A onda de choque: sai da borda da forma, de 3 px (2 nos impactos miúdos), com a sombra embaixo, e some. */
    private fun choque(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val k = e.idade / CHOQUE
        if (k >= 1f || e.raio < 2f) return
        val r = e.raio * (if (e.forte) 1f + 0.5f * Cinema.suave(k) else 0.6f + 0.8f * Cinema.suave(k))
        val grossura = if (e.forte && k < 0.45f) 3 else 2
        val a = (255 * (1f - k * k)).toInt()
        val claro = Cor.comAlfa(Paleta.BRANCO, a)
        val forte = Cor.comAlfa(cs[3], a)
        val sombra = Cor.comAlfa(cs[0], a * 2 / 3)
        if (e.abertura >= Cinema.VOLTA - 0.01f) {
            val x = e.x.roundToInt()
            val y = e.y.roundToInt()
            Cinema.anel(p, x, y + 1, r, r * ACH, 1f, sombra)
            EfeitosDeGolpe.anelGrosso(p, x, y, r, r * ACH, grossura, claro, forte)
        } else {
            val de = e.angulo - e.abertura / 2f
            val ate = e.angulo + e.abertura / 2f
            arco(p, e.x, e.y + 1f, r, de, ate, 1, sombra)
            arco(p, e.x, e.y, r, de, ate, grossura, claro, forte)
        }
    }

    /** O que o impacto arranca do chão: sai de dentro da forma, sobe e cai (ou sobe, a brasa e a luz) com o peso de cada um. */
    private fun destrocos(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val vida = DEPOIS_DO_IMPACTO
        if (t >= vida) return
        val n = if (e.forte) (8f + e.raio * 0.3f).toInt().coerceAtMost(26) else 5
        val semente = (e.x * 7f + e.y * 13f).toInt()
        val cheio = e.abertura >= Cinema.VOLTA - 0.01f
        val some = 1f - Cinema.fase(t, vida * 0.55f, vida)
        for (i in 0 until n) {
            val a = if (cheio) Cinema.sorte(i, semente) * Cinema.VOLTA else e.angulo + (Cinema.sorte(i, semente) - 0.5f) * e.abertura
            val d0 = e.raio * (0.1f + 0.55f * Cinema.sorte(i, semente + 1))
            val v = (e.raio * 1.2f + 30f) * (0.5f + Cinema.sorte(i, semente + 2))
            val sobe = 40f + 70f * Cinema.sorte(i, semente + 3)
            val tipo = pedacoDe(e, i)
            val d = d0 + v * t * (1f - 0.35f * t / vida)
            val x = e.x + cos(a) * d
            val chao = e.y + sin(a) * d * ACH
            val altura = max(0f, sobe * t - 0.5f * tipo.peso * t * t)
            pedaco(p, x, chao - altura, tipo, i, t, cs, some, cos(a), sin(a) * ACH)
        }
    }

    /** A faixa do impacto no chão: enche atrás da ponta, com o miolo quase branco e a beira na cor forte, e some de trás para a frente. */
    private fun faixaDeImpacto(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val v = e.velocidade
        val frente = if (v > 0f) min(e.comprimento, v * t) else e.comprimento
        if (frente < 1f) return
        val ux = cos(e.angulo)
        val uy = sin(e.angulo)
        val meia = e.largura / 2f
        val bx = e.x + ux * frente
        val by = e.y + uy * frente * ACH
        val miolo = Cor.misturar(cs[4], Paleta.BRANCO, 0.55f)
        for (y in floor(min(e.y, by) - meia - 1f).toInt()..ceil(max(e.y, by) + meia + 1f).toInt()) {
            for (x in floor(min(e.x, bx) - meia - 1f).toInt()..ceil(max(e.x, bx) + meia + 1f).toInt()) {
                val dx = x + 0.5f - e.x
                val dy = (y + 0.5f - e.y) / ACH
                val ao = dx * ux + dy * uy
                if (ao < 0f || ao > frente) continue
                val lado = abs(-dx * uy + dy * ux)
                if (lado > meia) continue
                val k = (if (v > 0f) t - ao / v else t) / IMPACTO
                if (k >= 1f || Cinema.limiar(x, y) < Cinema.fase(k, 0.35f, 1f)) continue
                val q = lado / meia
                val ate = meia - lado
                val cor = when {
                    ate < 1f -> cs[1]
                    ate < 2.5f -> cs[2]
                    q < 0.4f -> miolo
                    q < 0.7f -> cs[4]
                    else -> cs[3]
                }
                p.ponto(x, y, Cor.comAlfa(cor, (235 * (1f - Cinema.fase(k, 0.7f, 1f))).toInt()))
            }
        }
    }

    /** Por cima da faixa: o risco branco atrás da ponta, as duas linhas de choque que se abrem e o que voa dos lados. */
    private fun faixaPorCima(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val t = e.idade
        val v = e.velocidade
        val frente = if (v > 0f) min(e.comprimento, v * t) else e.comprimento
        val ux = cos(e.angulo)
        val uy = sin(e.angulo)
        val meia = e.largura / 2f
        var d = 0f
        while (d <= frente) {
            val desde = if (v > 0f) t - d / v else t
            val k = desde / CHOQUE
            if (k in 0f..1f) {
                val a = (255 * (1f - k * k)).toInt()
                val abre = meia + 1f + 5f * Cinema.suave(k)
                val cor = Cor.comAlfa(if (k < 0.4f) Paleta.BRANCO else cs[4], a)
                for (lado in intArrayOf(-1, 1)) {
                    for (g in 0..1) {
                        val o = (abre + g) * lado
                        val px = e.x + ux * d - uy * o
                        val py = e.y + (uy * d + ux * o) * ACH
                        if (g == 1) p.pt(px, py + 1f, Cor.comAlfa(cs[0], a / 2))
                        p.pt(px, py, if (g == 0) cor else Cor.comAlfa(cs[3], a))
                    }
                }
                if (desde < CLARAO_NA_FORMA) p.pt(e.x + ux * d, e.y + uy * d * ACH - 1f, Cor.comAlfa(Paleta.BRANCO, 230))
            }
            d += 0.7f
        }
        val n = (e.comprimento / 7f).toInt().coerceIn(4, 22)
        val semente = (e.x * 5f + e.y * 11f).toInt()
        for (i in 0 until n) {
            val ao = e.comprimento * Cinema.sorte(i, semente)
            if (ao > frente) continue
            val desde = if (v > 0f) t - ao / v else t
            if (desde >= DEPOIS_DO_IMPACTO * 0.8f) continue
            val lado = if (Cinema.sorte(i, semente + 1) < 0.5f) -1f else 1f
            val sai = meia * 0.5f + (30f + 50f * Cinema.sorte(i, semente + 2)) * desde
            val sobe = 40f + 60f * Cinema.sorte(i, semente + 3)
            val tipo = pedacoDe(e, i)
            val x = e.x + ux * ao - uy * sai * lado
            val chao = e.y + (uy * ao + ux * sai * lado) * ACH
            val altura = max(0f, sobe * desde - 0.5f * tipo.peso * desde * desde)
            val some = 1f - Cinema.fase(desde, DEPOIS_DO_IMPACTO * 0.45f, DEPOIS_DO_IMPACTO * 0.8f)
            pedaco(p, x, chao - altura, tipo, i, desde, cs, some, -uy * lado, ux * lado * ACH)
        }
    }

    /** O que voa de cada impacto, pelo elemento (a aura solta luz, seja qual for). */
    private fun pedacoDe(e: ImpactoDaUlt, i: Int): Pedaco {
        if (e.visual == Visual.AURA) return Pedaco.LUZ
        val explode = e.visual == Visual.EXPLOSAO || e.visual == Visual.ESTOURO || e.visual == Visual.LAVA || e.visual == Visual.BASTIAO
        return when (e.elemento) {
            Elemento.FISICO -> if (e.visual == Visual.CORTE || e.visual == Visual.GIRO || e.visual == Visual.CEIFA) {
                if (i % 2 == 0) Pedaco.FAISCA else Pedaco.TERRA
            } else {
                Pedaco.TERRA
            }
            Elemento.FOGO -> if (explode && i % 3 == 0) Pedaco.PEDRA else Pedaco.BRASA
            Elemento.GELO -> Pedaco.GELO
            Elemento.RAIO -> Pedaco.FAISCA
            Elemento.LUZ -> if (i % 3 == 0) Pedaco.FAISCA else Pedaco.LUZ
            Elemento.TREVAS -> Pedaco.SOMBRA
            Elemento.NATUREZA -> if (i % 2 == 0) Pedaco.FOLHA else Pedaco.TERRA
            Elemento.AGUA, Elemento.SANGUE, Elemento.VENENO -> Pedaco.GOTA
            Elemento.LUA -> if (i % 2 == 0) Pedaco.GELO else Pedaco.LUZ
            Elemento.AREIA -> Pedaco.AREIA
        }
    }

    /** Um pedaço que voa, em ([x], [y]), andando na direção ([dx], [dy]) da tela. */
    private fun pedaco(p: Pincel, x: Float, y: Float, tipo: Pedaco, i: Int, t: Float, cs: IntArray, some: Float, dx: Float, dy: Float) {
        val a = (255 * some).toInt()
        if (a <= 0) return
        val xi = x.roundToInt()
        val yi = y.roundToInt()
        when (tipo) {
            Pedaco.TERRA -> {
                p.retangulo(xi, yi, 2, 2, Cor.comAlfa(Paleta.TERRA0, a))
                p.ponto(xi, yi, Cor.comAlfa(Paleta.TERRA2, a))
            }
            Pedaco.PEDRA -> {
                p.retangulo(xi, yi, 2, 2, Cor.comAlfa(Paleta.PEDRA0, a))
                p.ponto(xi + 1, yi, Cor.comAlfa(cs[3], a))
            }
            Pedaco.BRASA -> {
                p.ponto(xi, yi, Cor.comAlfa(if ((i + (t * 20f).toInt()) % 2 == 0) cs[4] else cs[3], a))
                p.ponto(xi, yi + 1, Cor.comAlfa(cs[2], a / 2))
            }
            Pedaco.GELO -> {
                val deitado = ((t * 16f).toInt() + i) % 2 == 0
                p.retangulo(xi, yi, if (deitado) 2 else 1, if (deitado) 1 else 2, Cor.comAlfa(cs[3], a))
                p.ponto(xi, yi, Cor.comAlfa(Paleta.BRANCO, a))
            }
            Pedaco.FAISCA -> {
                p.reta(x - dx * 3f, y - dy * 3f + 1f, x, y, Cor.comAlfa(cs[3], a))
                p.ponto(xi, yi, Cor.comAlfa(Paleta.BRANCO, a))
            }
            Pedaco.LUZ -> if ((i + (t * 14f).toInt()) % 3 != 0) Cinema.estrela(p, xi, yi, 1, Cor.comAlfa(cs[4], a), Cor.comAlfa(Paleta.BRANCO, a))
            Pedaco.SOMBRA -> {
                p.retangulo(xi, yi, 2, 2, Cor.comAlfa(cs[1], a))
                p.ponto(xi, yi, Cor.comAlfa(cs[3], a))
            }
            Pedaco.GOTA -> {
                p.retangulo(xi, yi, 1, 2, Cor.comAlfa(cs[3], a))
                p.ponto(xi, yi, Cor.comAlfa(cs[4], a))
            }
            Pedaco.FOLHA -> {
                val balanca = (sin(t * 18f + i) * 1.5f).roundToInt()
                p.retangulo(xi + balanca, yi, 2, 1, Cor.comAlfa(cs[3], a))
                p.ponto(xi + balanca, yi, Cor.comAlfa(cs[4], a))
            }
            Pedaco.AREIA -> p.ponto(xi, yi, Cor.comAlfa(if (i % 2 == 0) cs[3] else cs[4], a))
        }
    }

    /** O que voa do impacto e o quanto pesa (px/s²; negativo sobe, como a brasa e a luz). */
    private enum class Pedaco(val peso: Float) { TERRA(520f), PEDRA(480f), BRASA(-60f), GELO(460f), FAISCA(200f), LUZ(-90f), SOMBRA(0f), GOTA(520f), FOLHA(160f), AREIA(380f) }

    // ---- O chão e o que vai por cima ------------------------------------------------------------------

    /** O que a ult deixa rente ao chão, embaixo das marcas: os restos, as zonas, a trilha, os alvos das quedas e os pousos. */
    fun chao(p: Pincel) {
        for (e in batalha.efeitos) if (e is RestoDaUlt) resto(p, e)
        if (u.trilha.isNotEmpty()) trilha(p)
        for (peca in u.pecas) {
            when (peca) {
                is ZonaDaUlt -> zonaNoChao(p, peca)
                is QuedaDaUlt -> if (!peca.caiu) alvoDaQueda(p, peca)
                is SaltoDaUlt -> pouso(p, peca)
                is CanalDaUlt -> canalNoChao(p, peca)
                is FaixaDaUlt -> if (peca.visual == Visual.FENDA || peca.visual == Visual.MAREMOTO) faixaNoChao(p, peca)
                is CorridaDaUlt -> corridaNoChao(p, peca)
                else -> Unit
            }
        }
        reforcosNoChao(p)
        for (e in batalha.efeitos) if (e is ImpactoDaUlt) impactoNoChao(p, e)
    }

    /** As partes da ult por cima de todos: ondas, faixas, quedas, tiros, golpes, saltos, correntes, canais, marcas e reforços. */
    fun porCima(p: Pincel) {
        for (peca in u.pecas) {
            when (peca) {
                is OndaDaUlt -> onda(p, peca)
                is FaixaDaUlt -> faixa(p, peca)
                is QuedaDaUlt -> queda(p, peca)
                is ZonaDaUlt -> zonaPorCima(p, peca)
                is ProjetilDaUlt -> projetil(p, peca)
                is GolpesDaUlt -> golpes(p, peca)
                is SaltoDaUlt -> salto(p, peca)
                is CorridaDaUlt -> corrida(p, peca)
                is CadeiaDaUlt -> cadeia(p, peca)
                is CanalDaUlt -> canal(p, peca)
                is MarcaNoMonstro -> marca(p, peca)
                else -> Unit
            }
        }
        reforcos(p)
    }

    // ---- As ondas -----------------------------------------------------------------------------------

    private fun onda(p: Pincel, o: OndaDaUlt) {
        val cs = tons(o.elemento)
        val f = o.fracao
        val r = o.raioAgora
        val cx = o.x.roundToInt()
        val cy = o.y.roundToInt()
        val circulo = o.abertura >= Cinema.VOLTA - 0.01f
        val de = o.angulo - o.abertura / 2f
        val ate = o.angulo + o.abertura / 2f
        val semente = (o.x * 7f + o.y * 3f).toInt()
        // O corpo: um leque claro que se apaga; a frente: grossa, com o miolo branco.
        if (f < 0.75f) preencher(p, o.x, o.y, r, o.angulo, o.abertura, Cor.comAlfa(cs[3], (120 * (1f - f / 0.75f)).toInt()), 1)
        if (circulo) {
            EfeitosDeGolpe.anelGrosso(
                p, cx, cy, r, r * ACH, 3, Cor.comAlfa(cs[4], (245 * (1f - f * f)).toInt()), Cor.comAlfa(Paleta.BRANCO, (230 * (1f - f)).toInt()),
            )
        } else {
            arco(p, o.x, o.y, r, de, ate, 3, Cor.comAlfa(cs[4], (245 * (1f - f * f)).toInt()), Cor.comAlfa(Paleta.BRANCO, (220 * (1f - f)).toInt()))
        }
        when (o.visual) {
            Visual.GIRO, Visual.CEIFA -> {
                val volta = Cinema.suave(f) * Cinema.VOLTA * (if (o.visual == Visual.CEIFA) 1.25f else 1f)
                val a0 = if (h.esquerda) PI.toFloat() else 0f
                EfeitosDeGolpe.rastroEmArco(
                    p, cx, cy - 4, max(8f, o.raio * 0.9f), a0 + volta - 2.4f, a0 + volta, 4, cs[3], cs[4], (255 * (1f - f)).toInt(), miolo = 110,
                )
                Cinema.faiscas(p, o.idade, cx, cy - 4, 10, o.raio, cs, semente)
            }
            Visual.CORTE -> {
                val varre = Cinema.suave((f * 1.8f).coerceAtMost(1f))
                EfeitosDeGolpe.rastroEmArco(
                    p, cx, cy - 4, o.raio * (0.85f + 0.15f * f), de, de + o.abertura * varre, 8, cs[3], cs[4], (255 * (1f - f * f)).toInt(), miolo = 170,
                )
                EfeitosDeGolpe.rastroEmArco(p, cx, cy - 4, o.raio * 0.6f, de, de + o.abertura * varre, 3, cs[2], cs[3], (220 * (1f - f)).toInt())
                Cinema.faiscas(p, o.idade, (o.x + cos(o.angulo) * o.raio * 0.7f).roundToInt(), cy - 6, 10, 22f, cs, semente)
            }
            Visual.COLUNA -> {
                // A coluna de luz da largura do círculo: cai inteira no golpe, afina e some.
                val meia = o.raio * (0.2f + 0.5f * (1f - Cinema.suave(f)))
                Cinema.coluna(p, cx, cy - 160, cy + 2, meia, relogio, cs, 1f - f * f)
                Cinema.brilho(p, o.x, o.y - 4f, o.raio, cs[3], 0.5f * (1f - f))
            }
            Visual.LAVA -> {
                for (i in 0 until 12) {
                    val a = i * Cinema.VOLTA / 12 + Cinema.sorte(i, semente)
                    val d = r * (0.5f + 0.5f * Cinema.sorte(i, semente + 1))
                    val bx = o.x + cos(a) * d
                    val by = o.y + sin(a) * d * ACH
                    p.circuloCheio(bx.roundToInt(), by.roundToInt(), if (f < 0.5f) 2 else 1, Cor.comAlfa(cs[3], (255 * (1f - f)).toInt()))
                    p.pt(bx, by - 1f, cs[4])
                }
                EfeitosDeGolpe.brasas(p, cx, cy, 10, 20f, f, semente)
                Cinema.faiscas(p, o.idade, cx, cy - 2, 12, o.raio, cs, semente, peso = 140f)
            }
            Visual.RAIZES -> raizes(p, o.x, o.y, o.raio, Cinema.suave((f * 1.6f).coerceAtMost(1f)), 1f - f * f, cs, semente)
            Visual.RAIAR, Visual.SOL -> raios(p, o, cs, if (o.visual == Visual.RAIAR) 12 else 8)
            Visual.FAROL -> {
                val gira = o.idade * 9f
                for (k in 0 until 3) preencher(p, o.x, o.y, r, gira + k * Cinema.VOLTA / 3, 0.45f, Cor.comAlfa(cs[4], (140 * (1f - f)).toInt()), 1)
                Cinema.brilho(p, o.x, o.y - 12f, 12f, Paleta.BRANCO, 0.8f * (1f - f))
            }
            Visual.INVERNO -> Cinema.faiscas(p, o.idade, cx, cy - 4, 14, o.raio, cs, semente, peso = 60f)
            Visual.ESPINHOS -> estacas(p, o.x, o.y, o.raio, r, f, cs, semente, gelo = false)
            Visual.PAGINAS -> {
                for (i in 0 until 10) {
                    val a = o.angulo + (Cinema.sorte(i, 21) - 0.5f) * o.abertura
                    val d = o.raio * Cinema.suave(f) * (0.4f + 0.6f * Cinema.sorte(i, 22))
                    val x = o.x + cos(a) * d
                    val y = o.y - 8f + sin(a) * d * ACH + sin(f * 12f + i) * 2f
                    val aberta = sin(o.idade * 20f + i) > 0f
                    p.retangulo(x.roundToInt() - 1, y.roundToInt() - 2, if (aberta) 3 else 1, 4, Cor.comAlfa(PAPEL, (255 * (1f - f * f)).toInt()))
                    p.pt(x, y, cs[2])
                }
            }
            Visual.ESTOURO -> {
                EfeitosDeGolpe.poeira(p, cx, cy, o.raio, Paleta.TERRA2, f, semente)
                EfeitosDeGolpe.estilhacos(p, cx, cy - 3, 10, o.raio * 0.8f, cs[2], f, semente, gravidade = 5f, tamanho = 2)
                Cinema.faiscas(p, o.idade, cx, cy - 4, 12, o.raio * 0.8f, cs, semente)
            }
            Visual.EXPLOSAO -> {
                val k = 1f - f
                Cinema.brilho(p, o.x, o.y - 5f, o.raio * 0.9f, cs[3], 0.75f * k)
                Cinema.brilho(p, o.x, o.y - 5f, o.raio * 0.45f, Paleta.BRANCO, 0.85f * k * k)
                Cinema.faiscas(p, o.idade, cx, cy - 5, 18, o.raio * 0.9f, cs, semente)
                EfeitosDeGolpe.estilhacos(p, cx, cy - 3, 8, o.raio * 0.7f, cs[1], f, semente, gravidade = 6f, tamanho = 2)
            }
            Visual.TROVAO -> {
                if (f < 0.6f) {
                    Cinema.relampago(p, cx + 6, cy - 92, cx, cy - 2, semente + (o.idade * 30f).toInt(), cs[3])
                    for (i in 0 until 5) {
                        val a = i * Cinema.VOLTA / 5 + Cinema.sorte(i, semente)
                        Cinema.relampago(
                            p, cx, cy - 2, (o.x + cos(a) * r).roundToInt(), (o.y + sin(a) * r * ACH).roundToInt(), semente + i * 5, cs[2],
                        )
                    }
                }
                Cinema.brilho(p, o.x, o.y - 6f, r * 0.6f, cs[4], 0.6f * (1f - f))
            }
            Visual.LUZ -> {
                Cinema.brilho(p, o.x, o.y - 6f, o.raio * 0.8f, cs[4], 0.7f * (1f - f))
                Cinema.estrela(p, cx, cy - 8, 3 + (6f * (1f - f)).toInt(), cs[4])
                Cinema.faiscas(p, o.idade, cx, cy - 6, 12, o.raio, cs, semente)
            }
            Visual.ABISMO -> {
                // As trevas que abrem: um buraco escuro que estoura em roxo.
                elipse(p, cx, cy, r * 0.8f, Cor.comAlfa(Paleta.PRETO, (170 * (1f - f)).toInt()))
                Cinema.anel(p, cx, cy, r * 0.8f, r * 0.8f * ACH, 1.5f, Cor.comAlfa(cs[3], (230 * (1f - f)).toInt()))
                Cinema.faiscas(p, o.idade, cx, cy - 4, 16, o.raio, cs, semente, peso = 20f)
            }
            Visual.BASTIAO -> {
                EfeitosDeGolpe.estouro(p, cx, cy - 6, o.raio * 0.8f, cs[4], f, 12, semente)
                Cinema.faiscas(p, o.idade, cx, cy - 6, 14, o.raio, cs, semente)
            }
            else -> Cinema.faiscas(p, o.idade, cx, cy - 4, 10, o.raio, cs, semente)
        }
    }

    /** Os raios de sol que giram e saem do centro da onda; no sol nascente, a cura brilha no herói. */
    private fun raios(p: Pincel, o: OndaDaUlt, cs: IntArray, n: Int) {
        val f = o.fracao
        val r = o.raioAgora
        val gira = o.idade * 2f
        for (i in 0 until n) {
            val a = gira + i * Cinema.VOLTA / n
            val d0 = r * 0.25f
            val d1 = r * (if (i % 2 == 0) 1f else 0.75f)
            p.reta(
                o.x + cos(a) * d0, o.y - 6f + sin(a) * d0 * ACH, o.x + cos(a) * d1, o.y - 6f + sin(a) * d1 * ACH,
                Cor.comAlfa(cs[4], (240 * (1f - f)).toInt()),
            )
        }
        Cinema.brilho(p, o.x, o.y - 6f, r * 0.6f, cs[4], 0.7f * (1f - f))
        if (o.visual == Visual.RAIAR) {
            for (i in 0 until 6) {
                val x = h.x + (Cinema.sorte(i, 31) - 0.5f) * 16f
                val y = h.y - 6f - f * 20f - Cinema.sorte(i, 32) * 8f
                Cinema.estrela(p, x.roundToInt(), y.roundToInt(), 1 + i % 2, Paleta.VIDA)
            }
        }
    }

    /**
     * As estacas que brotam do chão quando a onda passa por elas: de gelo ([gelo]) ou os espinhos do galho vivo.
     * [raio] é o tamanho da onda; [r], até onde ela chegou.
     */
    private fun estacas(p: Pincel, cx: Float, cy: Float, raio: Float, r: Float, f: Float, cs: IntArray, semente: Int, gelo: Boolean) {
        val some = if (f < 0.75f) 1f else (1f - f) / 0.25f
        for (i in 0 until 18) {
            val a = Cinema.sorte(i, semente + 11) * Cinema.VOLTA
            val d = raio * sqrt(Cinema.sorte(i, semente + 12))
            if (d > r + 2f) continue
            val x = cx + cos(a) * d
            val y = cy + sin(a) * d * ACH
            val cresce = ((r - d) / 10f + 0.3f).coerceAtMost(1f)
            val alto = (4f + 6f * Cinema.sorte(i, semente + 13)) * cresce * some
            if (alto < 1f) continue
            val tomba = (Cinema.sorte(i, semente + 14) - 0.5f) * 3f
            if (gelo) {
                p.reta(x, y, x + tomba, y - alto, cs[3])
                p.reta(x + 1f, y, x + 1f + tomba * 0.7f, y - alto * 0.7f, cs[2])
                p.pt(x + tomba, y - alto, Paleta.BRANCO)
            } else {
                p.reta(x, y, x + tomba, y - alto, cs[1])
                p.reta(x + 1f, y, x + 1f + tomba * 0.6f, y - alto * 0.6f, cs[2])
                p.pt(x + tomba, y - alto, cs[4])
            }
        }
    }


    /**
     * Os cristais de gelo em volta de ([cx], [cy]): brotam do chão quando a onda passa por eles (ela leva
     * [ONDA_DO_GELO] s até a borda), ficam em pé e, nos últimos instantes antes de [fim], se quebram em cacos.
     */
    private fun cristais(p: Pincel, cx: Float, cy: Float, raio: Float, idade: Float, fim: Float, cs: IntArray, semente: Int) {
        val n = (raio * 0.26f).toInt().coerceIn(5, 16)
        val quebra = Cinema.fase(idade, fim - 0.3f, fim)
        val xs = FloatArray(n)
        val ys = FloatArray(n)
        val ds = FloatArray(n)
        for (i in 0 until n) {
            val a = Cinema.sorte(i, semente) * Cinema.VOLTA
            val d = raio * (0.22f + 0.78f * sqrt(Cinema.sorte(i, semente + 1)))
            xs[i] = cx + cos(a) * d
            ys[i] = cy + sin(a) * d * ACH
            ds[i] = d
        }
        // De trás para a frente, para o de baixo cobrir o de cima.
        for (i in (0 until n).sortedBy { ys[it] }) {
            val brota = Cinema.suave(Cinema.fase(idade, ds[i] / raio * ONDA_DO_GELO, ds[i] / raio * ONDA_DO_GELO + 0.1f))
            if (brota <= 0f) continue
            val x = xs[i].roundToInt()
            val y = ys[i].roundToInt()
            val alto = (7f + 9f * Cinema.sorte(i, semente + 2)) * brota * (1f - quebra)
            val largura = if (Cinema.sorte(i, semente + 3) > 0.5f) 5 else 4
            val tomba = (Cinema.sorte(i, semente + 4) - 0.5f) * 5f
            val alfa = (235 * (1f - quebra * quebra)).toInt()
            if (alto >= 2f) {
                // O pequeno do lado, tombado para fora, e o grande na frente dele.
                val lado = if (tomba >= 0f) 1 else -1
                cristal(p, x + lado * 3, y, (alto * 0.55f).roundToInt(), 3, lado * 2.5f, cs, alfa)
                cristal(p, x, y + 1, alto.roundToInt(), largura, tomba, cs, alfa)
            }
            if (quebra > 0f) {
                EfeitosDeGolpe.estilhacos(p, x, y - 6, 5, 12f, cs[4], quebra, semente + i * 7, gravidade = 10f)
                EfeitosDeGolpe.estilhacos(p, x, y - 3, 3, 9f, Paleta.BRANCO, quebra, semente + i * 11, gravidade = 8f)
            }
        }
    }

    /**
     * Um cristal de gelo em pé em ([x], [y]): [alto] px, [largura] na base e a ponta torta [tomba] px; a face da
     * esquerda clara, a da direita na cor, o contorno escuro e o brilho branco perto da ponta.
     */
    private fun cristal(p: Pincel, x: Int, y: Int, alto: Int, largura: Int, tomba: Float, cs: IntArray, alfa: Int) {
        if (alto < 2) return
        val contorno = Cor.comAlfa(cs[1], alfa)
        val clara = Cor.comAlfa(cs[4], alfa)
        val escura = Cor.comAlfa(cs[3], alfa)
        val ponta = Cor.comAlfa(Paleta.BRANCO, alfa)
        for (j in 0 until alto) {
            val f = j / alto.toFloat()
            val meio = x + tomba * f
            val meia = largura / 2f * (1f - f)
            val x0 = (meio - meia).roundToInt()
            val x1 = (meio + meia).roundToInt()
            val yy = y - j
            if (x1 - x0 < 2) {
                p.ponto(x0, yy, if (j >= alto - 2) ponta else contorno)
                if (x1 > x0) p.ponto(x1, yy, contorno)
                continue
            }
            p.ponto(x0, yy, contorno)
            p.ponto(x1, yy, contorno)
            val mx = meio.roundToInt()
            for (xx in x0 + 1 until x1) p.ponto(xx, yy, if (xx < mx) clara else escura)
        }
        p.linhaH(x - largura / 2, y + 1, largura, Cor.comAlfa(cs[2], alfa / 2))
        p.ponto((x + tomba * 0.6f).roundToInt() - 1, y - (alto * 0.6f).roundToInt(), ponta)
    }

    /** As raízes que correm pelo chão de ([cx], [cy]) para fora, até [raio] × [k], com folhas. */
    private fun raizes(p: Pincel, cx: Float, cy: Float, raio: Float, k: Float, forca: Float, cs: IntArray, semente: Int) {
        val n = 9
        val tronco = Cor.comAlfa(RAIZ, (255 * forca).toInt())
        val folha = Cor.comAlfa(cs[3], (255 * forca).toInt())
        for (i in 0 until n) {
            val a = i * Cinema.VOLTA / n + Cinema.sorte(i, semente) * 0.5f
            val comprimento = raio * k * (0.7f + 0.3f * Cinema.sorte(i, semente + 1))
            var px = cx
            var py = cy
            var d = 3f
            var s = 0
            while (d <= comprimento) {
                val zig = (Cinema.sorte(i * 31 + s, semente + 9) - 0.5f) * 3f
                val nx = cx + cos(a) * d - sin(a) * zig
                val ny = cy + (sin(a) * d + cos(a) * zig) * ACH
                p.reta(px, py, nx, ny, tronco)
                if (s % 3 == 2) p.pt(nx, ny - 1f, folha)
                px = nx
                py = ny
                d += 3f
                s++
            }
            if (comprimento > 6f) p.reta(px, py, px, py - 3f * forca, folha)
        }
    }

    // ---- As faixas -----------------------------------------------------------------------------------

    private fun faixa(p: Pincel, fx: FaixaDaUlt) {
        val cs = tons(fx.elemento)
        val forca = ((fx.duracao - fx.idade) / FaixaDaUlt.RASTRO).coerceIn(0f, 1f)
        val frente = fx.frente
        val x = fx.xEm(frente)
        val y = fx.yEm(frente) - ALTO
        val ux = cos(fx.angulo)
        val uy = sin(fx.angulo) * ACH
        val n = sqrt(ux * ux + uy * uy)
        val sx = ux / n
        val sy = uy / n
        val alfa = (255 * forca).toInt()
        when (fx.visual) {
            Visual.MEIA_LUA, Visual.FACA -> {
                rastro(p, fx, frente - 36f, frente, cs, forca, 2)
                if (fx.visual == Visual.MEIA_LUA) {
                    val a = atan2(sy, sx)
                    EfeitosDeGolpe.rastroEmArco(p, x.roundToInt(), y.roundToInt(), 7f, a - 1.3f, a + 1.3f, 3, cs[3], cs[4], alfa, achatado = false)
                } else {
                    val gira = fx.idade * 30f
                    p.reta(x - cos(gira) * 3f, y - sin(gira) * 3f, x + cos(gira) * 3f, y + sin(gira) * 3f, Cor.comAlfa(cs[4], alfa))
                    p.pt(x, y, Paleta.BRANCO)
                }
            }
            Visual.LANCA_DE_LUZ -> {
                val x0 = fx.x
                val y0 = fx.y - ALTO
                EfeitosDeGolpe.rastroEmLinha(p, x0, y0, x, y, 9, cs[2], cs[3], alfa, riscos = 2)
                EfeitosDeGolpe.rastroEmLinha(p, x0, y0, x, y, 4, cs[4], Paleta.BRANCO, alfa)
                Cinema.brilho(p, x, y, 12f, cs[4], 0.85f * forca)
                Cinema.faiscas(p, fx.idade, fx.x.roundToInt(), y0.roundToInt(), 10, 16f, cs, fx.x.toInt())
            }
            Visual.MAREMOTO -> {
                // A crista da onda, de lado a lado da faixa, com espuma.
                val meia = fx.largura / 2f
                for (s in -meia.toInt()..meia.toInt()) {
                    val ox = -sin(fx.angulo) * s
                    val oy = cos(fx.angulo) * s * ACH
                    val alto = 5f + 2f * sin(s * 0.9f + fx.idade * 20f)
                    val bx = x + ox
                    val by = fx.yEm(frente) + oy
                    p.reta(bx, by, bx, by - alto, Cor.comAlfa(cs[3], alfa))
                    p.pt(bx, by - alto, Cor.comAlfa(Paleta.BRANCO, alfa))
                    if ((s + (fx.idade * 30f).toInt()) % 3 == 0) p.pt(bx - sx * 2f, by - alto - 1f, Cor.comAlfa(cs[4], alfa))
                }
                EfeitosDeGolpe.estilhacos(p, x.roundToInt(), y.roundToInt() + 2, 6, 10f, cs[4], (fx.idade * 4f) % 1f, fx.x.toInt(), gravidade = 4f)
            }
            Visual.MACHADO -> {
                rastro(p, fx, frente - 24f, frente, cs, forca, 1)
                val gira = fx.idade * 28f
                for (k in 0 until 2) {
                    val a = gira + k * PI.toFloat() / 2f
                    p.reta(x - cos(a) * 4f, y - sin(a) * 4f, x + cos(a) * 4f, y + sin(a) * 4f, Cor.comAlfa(if (k == 0) cs[4] else cs[2], alfa))
                }
                EfeitosDeGolpe.rastroEmArco(p, x.roundToInt(), y.roundToInt(), 6f, gira, gira + 2.4f, 2, cs[3], cs[4], alfa / 2, achatado = false)
            }
            Visual.FENDA -> {
                EfeitosDeGolpe.brasas(p, x.roundToInt(), fx.yEm(frente).roundToInt(), 4, 10f, (fx.idade * 3f) % 1f, fx.x.toInt())
                Cinema.brilho(p, x, fx.yEm(frente) - 2f, 6f, cs[3], 0.6f * forca)
            }
            Visual.FLECHA_ESTELAR -> {
                EfeitosDeGolpe.rastroEmLinha(p, x - sx * 40f, y - sy * 40f, x, y, 4, cs[3], cs[4], alfa, riscos = 2)
                // As estrelas que ficam piscando no caminho.
                var d = 6f
                while (d < frente) {
                    val k = ((d * 0.37f + relogio * 4f) % 1f)
                    if (k < 0.5f) Cinema.estrela(p, fx.xEm(d).roundToInt(), (fx.yEm(d) - ALTO).roundToInt(), 1 + (d.toInt() / 6) % 2, cs[4])
                    d += 9f
                }
                Cinema.estrela(p, x.roundToInt(), y.roundToInt(), 4, cs[4])
            }
            Visual.ARPAO -> {
                val x0 = fx.x
                val y0 = fx.y - ALTO
                val meioX = (x0 + x) / 2f
                val meioY = (y0 + y) / 2f + 3f * (1f - forca)
                p.reta(x0, y0, meioX, meioY, Cor.comAlfa(CORDA, alfa))
                p.reta(meioX, meioY, x, y, Cor.comAlfa(CORDA, alfa))
                flecha(p, x, y, sx, sy, 6f, cs[4], Cor.comAlfa(Paleta.PEDRA2, alfa), cs[3])
            }
            Visual.MANDIBULA -> {
                rastro(p, fx, frente - 24f, frente, cs, forca, 1)
                flecha(p, x, y, sx, sy, 5f, cs[4], Cor.comAlfa(MADEIRA, alfa), cs[3])
                if (fx.parou >= 0f) {
                    // A mandíbula fecha no primeiro que pegou.
                    val fecha = Cinema.suave(((fx.duracao - fx.idade) / FaixaDaUlt.RASTRO).coerceIn(0f, 1f))
                    for (lado in intArrayOf(-1, 1)) {
                        val abre = 2f + 4f * fecha
                        p.reta(x - 4f, y + lado * abre, x + 4f, y + lado * abre * 0.4f, Cor.comAlfa(Paleta.BRANCO, alfa))
                    }
                }
            }
            else -> {
                // As flechas e os virotes: a haste, a ponta e o rastro.
                rastro(p, fx, frente - 26f, frente, cs, forca, 1)
                val luar = fx.visual == Visual.FLECHA_DE_LUAR
                flecha(p, x, y, sx, sy, if (fx.visual == Visual.VIROTE) 5f else 7f, cs[4], Cor.comAlfa(if (luar) cs[3] else MADEIRA, alfa), cs[3])
                if (luar && (relogio * 20f).toInt() % 2 == 0) Cinema.estrela(p, (x - sx * 8f).roundToInt(), (y - sy * 8f).roundToInt(), 1, cs[4])
            }
        }
        if (fx.parou >= 0f) EfeitosDeGolpe.clarao(p, x.roundToInt(), y.roundToInt(), 6, cs[3], 1f - forca)
    }

    /** O rastro de uma faixa de [de] a [ate] (na faixa), que some de trás para a frente. */
    private fun rastro(p: Pincel, fx: FaixaDaUlt, de: Float, ate: Float, cs: IntArray, forca: Float, grossura: Int) {
        val inicio = max(0f, de)
        if (ate - inicio < 1f) return
        EfeitosDeGolpe.rastroEmLinha(
            p, fx.xEm(inicio), fx.yEm(inicio) - ALTO, fx.xEm(ate), fx.yEm(ate) - ALTO, grossura + 1, cs[2], cs[3], (200 * forca).toInt(),
        )
    }

    /** A fenda e a onda no chão: a lava que racha e a água que molha por onde a faixa passou. */
    private fun faixaNoChao(p: Pincel, fx: FaixaDaUlt) {
        val cs = tons(fx.elemento)
        val forca = ((fx.duracao - fx.idade) / FaixaDaUlt.RASTRO).coerceIn(0f, 1f)
        if (fx.visual == Visual.MAREMOTO) {
            val de = max(0f, fx.frente - 40f)
            faixaCheia(p, fx.x, fx.y, fx.angulo, de, fx.frente, fx.largura, Cor.comAlfa(cs[2], (130 * forca).toInt()), 1)
            return
        }
        fenda(p, fx.x, fx.y, fx.angulo, fx.frente, cs, forca, fx.x.toInt())
    }

    /**
     * Uma rachadura de lava de ([x0], [y0]) no [angulo], até [comprimento]: 3 px de largura (a beira escura e o
     * miolo de lava aceso, que corre e pulsa), com um nó mais largo a cada tanto, que brilha.
     */
    private fun fenda(p: Pincel, x0: Float, y0: Float, angulo: Float, comprimento: Float, cs: IntArray, forca: Float, semente: Int) {
        if (comprimento < 1f) return
        val ux = cos(angulo)
        val uy = sin(angulo)
        // A direção da rachadura na tela e a perpendicular a ela, para a beira.
        val tx = ux
        val ty = uy * ACH
        val n = sqrt(tx * tx + ty * ty)
        val nx = -ty / n
        val ny = tx / n
        val alfa = (255 * forca).toInt()
        val beira = Cor.comAlfa(Cor.misturar(cs[0], Paleta.PRETO, 0.4f), alfa)
        val brasa = Cor.comAlfa(cs[2], alfa)
        val lava = Cor.comAlfa(cs[3], alfa)
        val viva = Cor.comAlfa(cs[4], alfa)
        val corre = (relogio * 26f).toInt()
        var i = 0f
        while (i <= comprimento) {
            val passo = (i / 4f).toInt()
            val zig = (Cinema.sorte(passo, semente + 5) - 0.5f) * 4f + (Cinema.sorte(passo + 1, semente + 5) - Cinema.sorte(passo, semente + 5)) * 4f * (i / 4f - passo)
            val x = x0 + ux * i - uy * zig
            val y = y0 + (uy * i + ux * zig) * ACH
            val no = (passo % 5 == 2)
            val largo = if (no) 2f else 1f
            p.pt(x + nx * (largo + 0.6f), y + ny * (largo + 0.6f), beira)
            p.pt(x - nx * (largo + 0.6f), y - ny * (largo + 0.6f), beira)
            if (no) {
                p.pt(x + nx, y + ny, brasa)
                p.pt(x - nx, y - ny, brasa)
            }
            val k = i.toInt() + corre
            p.pt(x, y, if (k % 7 == 0 || (no && k % 3 == 0)) viva else lava)
            i += 0.5f
        }
        // O brilho dos nós, que pulsa.
        var d = 10f
        var j = 0
        while (d < comprimento) {
            val pulsa = 0.55f + 0.45f * sin(relogio * 9f + j * 1.7f)
            Cinema.brilho(p, x0 + ux * d, y0 + uy * d * ACH, 5f, cs[3], 0.5f * pulsa * forca)
            d += 20f
            j++
        }
    }

    // ---- As quedas -----------------------------------------------------------------------------------

    /** O alvo de uma queda no chão: o anel que gira, o miolo que enche e, no meteoro, a sombra que cresce. */
    private fun alvoDaQueda(p: Pincel, q: QuedaDaUlt) {
        val cs = tons(q.elemento)
        val k = (q.idade / q.atraso).coerceIn(0f, 1f)
        if (q.visual == Visual.BARRIL) return
        // O anel de onde vai cair (com sombra, para aparecer no chão claro), o miolo que enche e um anel que
        // fecha de fora até ele bem na hora da queda.
        preencher(p, q.x, q.y, q.raio * Cinema.suave(k), 0f, Cinema.VOLTA, Cor.comAlfa(cs[3], 90 + (60 * k).toInt()), 1)
        anelForte(p, q.x, q.y, q.raio, cs, 0.75f + 0.25f * sin(relogio * 18f))
        val fecha = q.raio * (1f + 0.7f * (1f - k))
        if (k < 1f) Cinema.anel(p, q.x.roundToInt(), q.y.roundToInt(), fecha, fecha * ACH, 1f, Cor.comAlfa(cs[4], (220 * k).toInt()))
        mira(p, q.x, q.y, 4f, principal = true)
        if (q.visual == Visual.METEORO) {
            elipse(p, q.x.roundToInt(), q.y.roundToInt(), 2f + 12f * k * k, Cor.comAlfa(Paleta.PRETO, (60 + 110 * k).toInt()), 0.5f)
            if (k > 0.6f) Cinema.brilho(p, q.x, q.y, q.raio * 0.7f, cs[2], 0.5f * (k - 0.6f) / 0.4f)
        }
        if (q.visual == Visual.ESPINHOS) raizes(p, q.x, q.y, q.raio, k, 0.6f, cs, q.x.toInt())
    }

    private fun queda(p: Pincel, q: QuedaDaUlt) {
        val cs = tons(q.elemento)
        val x = q.x
        val y = q.y
        val semente = (x * 5f + y).toInt()
        if (!q.caiu) {
            val k = (q.idade / q.atraso).coerceIn(0f, 1f)
            when (q.visual) {
                Visual.RAIO -> nuvem(p, x, y - 64f, k, cs, semente)
                Visual.ESTRELA -> {
                    val c = Cinema.acelera(k)
                    val sx = x + 40f * (1f - c)
                    val sy = y - 8f - 84f * (1f - c)
                    EfeitosDeGolpe.rastroEmLinha(p, sx + 14f, sy - 22f, sx, sy, 3, cs[3], cs[4], 220)
                    Cinema.estrela(p, sx.roundToInt(), sy.roundToInt(), 3 + (k * 2f).toInt(), cs[4])
                }
                Visual.METEORO -> meteoro(p, q, k, cs, semente)
                Visual.SOL_A_PINO -> {
                    val sy = y - 58f
                    Cinema.brilho(p, x, sy, 6f + 12f * k, cs[4], 0.8f)
                    p.circuloCheio(x.roundToInt(), sy.roundToInt(), (2f + 3f * k).roundToInt(), Paleta.BRANCO)
                    for (i in 0 until 8) {
                        val a = i * Cinema.VOLTA / 8 + relogio * 2f
                        val d = 6f + 5f * k
                        p.reta(x + cos(a) * d, sy + sin(a) * d, x + cos(a) * (d + 3f), sy + sin(a) * (d + 3f), cs[4])
                    }
                    if (k > 0.6f) p.reta(x, sy, x, y, Cor.comAlfa(cs[4], (200 * (k - 0.6f) / 0.4f).toInt()))
                }
                Visual.BARRIL -> barril(p, q, cs)
                Visual.TRIADE_FOGO, Visual.TRIADE_GELO, Visual.TRIADE_RAIO -> {
                    val c = Cinema.acelera(k)
                    val oy = y - 8f - 52f * (1f - c)
                    EfeitosDeGolpe.rastroEmLinha(p, x, oy - 14f, x, oy, 3, cs[2], cs[3], 200)
                    Cinema.brilho(p, x, oy, 6f, cs[3], 0.8f)
                    p.circuloCheio(x.roundToInt(), oy.roundToInt(), 2, cs[4])
                }
                Visual.ESPINHOS -> EfeitosDeGolpe.estilhacos(p, x.roundToInt(), y.roundToInt(), 6, q.raio * 0.6f, cs[3], k, semente, gravidade = -4f)
                else -> Unit
            }
            return
        }
        val k = ((q.idade - q.atraso) / QuedaDaUlt.DEPOIS).coerceIn(0f, 1f)
        val xi = x.roundToInt()
        val yi = y.roundToInt()
        when (q.visual) {
            Visual.RAIO -> if (k < 0.5f) {
                Cinema.relampago(p, xi + 4, yi - 100, xi, yi - 2, semente + (k * 8f).toInt(), cs[3])
                Cinema.relampago(p, xi - 5, yi - 90, xi + 1, yi - 2, semente + 3, cs[2])
                Cinema.brilho(p, x, y - 4f, 16f, Paleta.BRANCO, 0.9f * (1f - k * 2f))
            }
            Visual.ESTRELA -> {
                Cinema.estrela(p, xi, yi - 6, (10f * (1f - k)).roundToInt() + 1, cs[4])
                Cinema.brilho(p, x, y - 6f, 18f * (1f - k), cs[4], 0.8f * (1f - k))
            }
            Visual.METEORO -> {
                // A labareda que sobe do buraco e a fumaça que vem atrás.
                Cinema.brilho(p, x, y - 8f, 30f * (1f - k * 0.5f), cs[4], 0.9f * (1f - k))
                Cinema.coluna(p, xi, yi - 56, yi + 1, 14f * (1f - Cinema.suave(k)), relogio, cs, 1f - k)
                for (i in 0 until 7) {
                    val sobe = k * (18f + 10f * Cinema.sorte(i, semente))
                    val fx = x + (Cinema.sorte(i, semente + 1) - 0.5f) * 22f * (0.4f + k)
                    val fy = y - 6f - sobe - i * 2f
                    val r = (2f + 3f * k + Cinema.sorte(i, semente + 2) * 2f).roundToInt()
                    p.circuloCheio(fx.roundToInt(), fy.roundToInt(), r, Cor.comAlfa(if (i % 2 == 0) FUMACA else Cor.misturar(FUMACA, cs[1], 0.5f), (200 * k * (1f - k) * 2.5f).toInt().coerceAtMost(200)))
                }
            }
            Visual.SOL_A_PINO -> Cinema.coluna(p, xi, yi - 110, yi + 2, q.raio * 0.45f * (1f - Cinema.suave(k)), relogio, cs, 1f - k)
            Visual.BARRIL -> EfeitosDeGolpe.estilhacos(p, xi, yi - 4, 10, 26f, MADEIRA, k, semente, gravidade = 10f, tamanho = 2)
            Visual.TRIADE_FOGO, Visual.TRIADE_GELO, Visual.TRIADE_RAIO -> {
                Cinema.brilho(p, x, y - 4f, 14f * (1f - k), cs[4], 0.9f * (1f - k))
                if (q.visual == Visual.TRIADE_RAIO && k < 0.4f) Cinema.relampago(p, xi, yi - 60, xi, yi - 2, semente, cs[3])
            }
            else -> Unit
        }
    }


    /**
     * O meteoro caindo: aparece alto na vista, pequeno e em brasa, e cai em diagonal cada vez mais rápido, com a pedra
     * escura de beira acesa, o rastro de fogo e a fumaça que fica para trás. A sombra e o brilho no chão crescem.
     */
    private fun meteoro(p: Pincel, q: QuedaDaUlt, k: Float, cs: IntArray, semente: Int) {
        // Do alto da vista (o topo fica uns 100 px acima do meio da zona) até o ponto, vindo do lado do meio da
        // zona, para a queda inteira caber na tela.
        val alto = (q.y - (batalha.zonaY - 96f)).coerceIn(50f, 118f)
        val lado = if (q.x > batalha.zonaX) -1f else 1f
        fun xEm(c: Float) = q.x + lado * alto * 0.6f * (1f - c)
        fun yEm(c: Float) = q.y - 6f - alto * (1f - c)
        val c = k * k
        val mx = xEm(c)
        val my = yEm(c)
        val r = 2f + 6f * k
        // A fumaça que ficou para trás no caminho.
        for (j in 1..6) {
            val kj = k - j * 0.07f
            if (kj <= 0f) break
            val cj = kj * kj
            val rj = (1.5f + j * 0.7f + 2f * kj).roundToInt()
            val a = (170 * (1f - j / 7f)).toInt()
            p.circuloCheio(xEm(cj).roundToInt() + j % 2, yEm(cj).roundToInt() - 1, rj, Cor.comAlfa(if (j < 3) cs[1] else FUMACA, a))
        }
        // O rastro de fogo: largo atrás da pedra, afinando.
        val rastro = 12f + 46f * k
        val ux = lado * 0.6f / sqrt(1.36f)
        val uy = -1f / sqrt(1.36f)
        EfeitosDeGolpe.rastroEmLinha(
            p, mx + ux * rastro, my + uy * rastro, mx, my, (r * 1.6f).roundToInt().coerceAtLeast(2), cs[2], cs[3], 225, riscos = 2,
        )
        EfeitosDeGolpe.rastroEmLinha(p, mx + ux * rastro * 0.55f, my + uy * rastro * 0.55f, mx, my, (r * 0.8f).roundToInt().coerceAtLeast(1), cs[4], Paleta.BRANCO, 230)
        Cinema.brilho(p, mx, my, r * 2.6f, cs[3], 0.75f)
        // A pedra: escura, com a beira da frente em brasa e o brilho branco.
        val xi = mx.roundToInt()
        val yi = my.roundToInt()
        val ri = r.roundToInt()
        val atras = lado.roundToInt() * (ri + 2) / 3
        p.circuloCheio(xi, yi, ri, cs[2])
        p.circuloCheio(xi + atras, yi - (ri + 2) / 3, (r * 0.75f).roundToInt(), Paleta.PEDRA0)
        p.circuloCheio(xi + atras, yi - (ri + 2) / 3, (r * 0.4f).roundToInt(), Paleta.PEDRA1)
        val frente = -lado.roundToInt()
        p.ponto(xi + frente * (ri - 1), yi + ri - 1, cs[4])
        p.ponto(xi + frente * (ri - 2), yi + ri - 1, Paleta.BRANCO)
        Cinema.faiscas(p, q.idade % 0.4f, xi, yi, 8, 12f + 6f * k, cs, semente + (q.idade * 2.5f).toInt())
    }

    /** A cratera do meteoro: a terra queimada, a beira levantada, o fundo escuro com a lava que pulsa e a fumaça que sobe. */
    private fun cratera(p: Pincel, e: RestoDaUlt, cs: IntArray) {
        val some = ((1f - e.fracao) / 0.3f).coerceIn(0f, 1f)
        val a = (255 * some).toInt()
        val x = e.x
        val y = e.y
        val r = e.raio * 0.5f
        val semente = (x * 5f + y).toInt()
        preencher(p, x, y, e.raio * 0.85f, 0f, Cinema.VOLTA, Cor.comAlfa(Paleta.PRETO, 70 * a / 255), 1)
        // A beira de terra levantada (clara em cima, escura embaixo), o fundo e a lava.
        elipse(p, x.roundToInt(), y.roundToInt() + 1, r + 2f, Cor.comAlfa(Paleta.TERRA0, a))
        elipse(p, x.roundToInt(), y.roundToInt(), r + 1f, Cor.comAlfa(Paleta.TERRA1, a))
        elipse(p, x.roundToInt(), y.roundToInt() + 1, r, Cor.comAlfa(Cor.misturar(Paleta.PEDRA0, Paleta.PRETO, 0.5f), a))
        val pulsa = 0.6f + 0.4f * sin(relogio * 7f)
        elipse(p, x.roundToInt(), y.roundToInt() + 2, r * 0.5f, Cor.comAlfa(cs[2], (a * pulsa).toInt()))
        elipse(p, x.roundToInt(), y.roundToInt() + 2, r * 0.25f, Cor.comAlfa(cs[4], (a * pulsa).toInt()))
        // As rachaduras acesas que saem da beira.
        for (i in 0 until 6) {
            val ang = i * Cinema.VOLTA / 6 + Cinema.sorte(i, semente)
            var px = x + cos(ang) * (r + 1f)
            var py = y + sin(ang) * (r + 1f) * ACH
            for (sg in 1..3) {
                val d = r + 1f + sg * e.raio * 0.12f
                val nx = x + cos(ang + (Cinema.sorte(i * 5 + sg, semente) - 0.5f) * 0.5f) * d
                val ny = y + sin(ang) * d * ACH
                p.reta(px, py, nx, ny, Cor.comAlfa(Paleta.PRETO, 200 * a / 255))
                if ((sg + (relogio * 6f).toInt()) % 3 == 0) p.pt(nx, ny - 1f, Cor.comAlfa(cs[3], a))
                px = nx
                py = ny
            }
        }
        // A fumaça que sobe do buraco, cada fiapo no seu tempo.
        for (i in 0 until 5) {
            val vida = 1.3f
            val k = ((e.idade + vida * Cinema.sorte(i, semente + 3)) / vida) % 1f
            val fx = x + (Cinema.sorte(i, semente + 4) - 0.5f) * r + sin(k * 5f + i) * 2f
            val fy = y - 2f - k * 22f
            p.circuloCheio(fx.roundToInt(), fy.roundToInt(), 1 + (k * 3f).toInt(), Cor.comAlfa(FUMACA, (150 * (1f - k) * some).toInt()))
        }
    }

    /** A nuvem escura que junta em cima do ponto antes do raio. */
    private fun nuvem(p: Pincel, x: Float, y: Float, k: Float, cs: IntArray, semente: Int) {
        for (i in 0 until 6) {
            val bx = x + (i - 2.5f) * 6f * (0.6f + 0.4f * k)
            val by = y + sin(i * 1.7f) * 2f
            val r = ((3f + 3f * Cinema.sorte(i, semente)) * (0.4f + 0.6f * k)).roundToInt()
            p.circuloCheio(bx.roundToInt(), by.roundToInt(), r, Cor.comAlfa(NUVEM, 220))
            p.circuloCheio(bx.roundToInt(), by.roundToInt() - 1, max(0, r - 2), Cor.comAlfa(cs[1], 200))
        }
        if (k > 0.5f && (relogio * 20f).toInt() % 3 == 0) {
            Cinema.relampago(p, x.roundToInt() - 6, y.roundToInt() + 2, x.roundToInt() + 4, y.roundToInt() + 10, semente + (relogio * 10f).toInt(), cs[3])
        }
    }

    /** O barril do corsário: rola do herói até o ponto, girando, e o pavio solta faíscas. */
    private fun barril(p: Pincel, q: QuedaDaUlt, cs: IntArray) {
        val rola = (q.atraso - 0.5f).coerceAtLeast(0.01f)
        val k = (q.idade / rola).coerceIn(0f, 1f)
        val x = q.deX + (q.x - q.deX) * k
        val y = q.deY + (q.y - q.deY) * k - 4f
        val treme = if (k >= 1f) sin(relogio * 60f) else 0f
        val bx = (x + treme).roundToInt()
        val by = y.roundToInt()
        p.retangulo(bx - 3, by - 3, 7, 7, MADEIRA)
        val faixa = ((q.idade * 14f).toInt() % 3) - 1
        p.linhaH(bx - 3, by + faixa, 7, Paleta.PEDRA2)
        p.linhaV(bx - 3, by - 3, 7, MADEIRA_ESCURA)
        // O pavio aceso, piscando.
        val pisca = (relogio * 24f).toInt() % 2 == 0
        p.ponto(bx + 1, by - 4, MADEIRA_ESCURA)
        Cinema.estrela(p, bx + 2, by - 5, if (pisca) 2 else 1, cs[4])
    }

    // ---- As zonas ------------------------------------------------------------------------------------

    private fun zonaNoChao(p: Pincel, z: ZonaDaUlt) {
        val cs = tons(z.elemento)
        val entra = Cinema.fase(z.idade, 0f, 0.15f)
        val sai = ((z.duracao - z.idade) / 0.4f).coerceIn(0f, 1f)
        val k = entra * sai
        val semente = (z.x * 3f).toInt()
        when (z.visual) {
            Visual.CHAO_GELADO -> {
                preencher(p, z.x, z.y, z.raio, 0f, Cinema.VOLTA, Cor.comAlfa(cs[3], (110 * k).toInt()), 1)
                Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), z.raio, z.raio * ACH, 1f, Cor.comAlfa(cs[4], (180 * k).toInt()))
                for (i in 0 until 10) {
                    if ((relogio * 3f + Cinema.sorte(i, semente)) % 1f > 0.3f) continue
                    val a = Cinema.sorte(i, semente + 1) * Cinema.VOLTA
                    val d = z.raio * sqrt(Cinema.sorte(i, semente + 2))
                    Cinema.estrela(p, (z.x + cos(a) * d).roundToInt(), (z.y + sin(a) * d * ACH).roundToInt(), 1, cs[4])
                }
            }
            Visual.BRASA -> {
                val n = (z.raio * z.raio * 0.45f).toInt()
                for (i in 0 until n) {
                    val a = Cinema.sorte(i, semente + 3) * Cinema.VOLTA
                    val d = sqrt(Cinema.sorte(i, semente + 4)) * z.raio
                    val vivo = (i + (relogio * 12f).toInt()) % 5 == 0
                    val cor = if (vivo) cs[4] else if (i % 2 == 0) cs[3] else cs[1]
                    p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH, Cor.comAlfa(cor, (230 * k).toInt()))
                }
            }
            Visual.REDEMOINHO -> {
                preencher(p, z.x, z.y, z.raio, 0f, Cinema.VOLTA, Cor.comAlfa(cs[1], (120 * k).toInt()), 1)
                for (braco in 0 until 3) {
                    for (s in 0 until 22) {
                        val f = s / 22f
                        val a = braco * Cinema.VOLTA / 3 + f * 4f - z.idade * 7f
                        val d = z.raio * f
                        p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH, Cor.comAlfa(if (s % 4 == 0) Paleta.BRANCO else cs[3], (230 * k).toInt()))
                    }
                }
                Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), z.raio, z.raio * ACH, 1.5f, Cor.comAlfa(cs[4], (200 * k).toInt()))
            }
            Visual.JARDIM -> {
                preencher(p, z.x, z.y, z.raio, 0f, Cinema.VOLTA, Cor.comAlfa(cs[1], (130 * k).toInt()), 1)
                raizes(p, z.x, z.y, z.raio, entra, k, cs, semente)
                for (i in 0 until 9) {
                    val a = Cinema.sorte(i, semente + 7) * Cinema.VOLTA
                    val d = z.raio * sqrt(Cinema.sorte(i, semente + 8))
                    val fx = z.x + cos(a) * d
                    val fy = z.y + sin(a) * d * ACH
                    val abre = Cinema.fase(z.idade, 0.1f + i * 0.08f, 0.4f + i * 0.08f) * sai
                    if (abre <= 0f) continue
                    p.pt(fx, fy, cs[2])
                    p.pt(fx, fy - 1f, cs[3])
                    if (abre > 0.5f) Cinema.estrela(p, fx.roundToInt(), (fy - 2f).roundToInt(), 1, FLOR, Paleta.BRANCO)
                }
            }
            Visual.AREIA -> Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), z.raio, z.raio * ACH, 2f, Cor.comAlfa(cs[2], (120 * k).toInt()))
            Visual.SUPERNOVA -> {
                // A hora marcada: o círculo enche de fogo, a borda pisca cada vez mais rápido e o ponteiro branco
                // dá a volta inteira até a explosão. No fim, o miolo acende.
                val f = z.fracao
                val pisca = 0.6f + 0.4f * sin(relogio * (6f + 22f * f))
                preencher(p, z.x, z.y, z.raio * (0.3f + 0.7f * f), 0f, Cinema.VOLTA, Cor.comAlfa(cs[2], (70 + 90 * f).toInt()), 1)
                if (f > 0.75f) preencher(p, z.x, z.y, z.raio * 0.6f * (f - 0.75f) / 0.25f, 0f, Cinema.VOLTA, Cor.comAlfa(cs[4], 170), 1)
                anelForte(p, z.x, z.y, z.raio, cs, pisca)
                anelForte(p, z.x, z.y, z.raio - 1f, cs, pisca * 0.8f)
                val topo = -PI.toFloat() / 2f
                arco(p, z.x, z.y, z.raio + 1f, topo, topo + Cinema.VOLTA * f, 3, Paleta.BRANCO, cs[4])
            }
            Visual.FENDA_ACESA -> fenda(p, z.x, z.y, z.angulo, z.comprimento, cs, k, semente)
            Visual.RODA_DA_LUA -> Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), z.raio, z.raio * ACH, 1f, Cor.comAlfa(cs[4], (150 * k).toInt()))
            Visual.ABISMO -> {
                // O buraco: escuro em volta e preto no meio, com os braços roxos girando para dentro.
                val r = z.raio * (0.4f + 0.6f * Cinema.suave(entra))
                elipse(p, z.x.roundToInt(), z.y.roundToInt(), r, Cor.comAlfa(Cor.misturar(cs[0], Paleta.PRETO, 0.5f), (130 * sai).toInt()))
                elipse(p, z.x.roundToInt(), z.y.roundToInt(), r * 0.55f, Cor.comAlfa(Paleta.PRETO, (190 * sai).toInt()))
                for (braco in 0 until 4) {
                    for (s in 0 until 24) {
                        val f = s / 24f
                        val a = braco * Cinema.VOLTA / 4 + f * 5f + z.idade * 9f
                        val d = r * (1f - f)
                        val cor = Cor.comAlfa(if (s % 5 == 0) cs[4] else cs[3], (235 * (1f - f * 0.5f) * sai).toInt())
                        p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH, cor)
                        p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH + 1f, Cor.comAlfa(cs[2], (160 * sai).toInt()))
                    }
                }
                anelForte(p, z.x, z.y, r, cs, sai)
            }
            else -> Unit
        }
    }

    private fun zonaPorCima(p: Pincel, z: ZonaDaUlt) {
        val cs = tons(z.elemento)
        val sai = ((z.duracao - z.idade) / 0.4f).coerceIn(0f, 1f)
        val semente = (z.x * 3f).toInt()
        when (z.visual) {
            Visual.BRASA -> for (i in 0 until 4) {
                val f = (z.idade * 1.3f + i * 0.25f) % 1f
                EfeitosDeGolpe.brasas(p, (z.x + (i - 1.5f) * z.raio * 0.4f).roundToInt(), z.y.roundToInt(), 3, 16f, f, semente + i)
            }
            Visual.AREIA -> for (i in 0 until 36) {
                val a = Cinema.sorte(i, semente) * Cinema.VOLTA + z.idade * (3f + 2f * Cinema.sorte(i, 4))
                val d = z.raio * (0.35f + 0.65f * Cinema.sorte(i, 5))
                val sobe = (z.idade * 9f + i * 3f) % 16f
                p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH - sobe, Cor.comAlfa(if (i % 3 == 0) cs[4] else cs[3], (230 * sai).toInt()))
            }
            Visual.SUPERNOVA -> {
                // O sol que cresce em volta do herói: os anéis fecham, a luz aperta e as faíscas são puxadas.
                val f = z.fracao
                Cinema.brilho(p, z.x, z.y - 10f, 10f + 26f * f, cs[3], 0.35f + 0.4f * f)
                Cinema.brilho(p, z.x, z.y - 10f, 5f + 10f * f, Paleta.BRANCO, 0.4f + 0.5f * f)
                for (i in 0 until 2) {
                    val k = ((z.idade + i * 0.12f) / 0.24f) % 1f
                    val r = z.raio * (1f - Cinema.suave(k))
                    Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), r, r * ACH, 1.2f, Cor.comAlfa(cs[4], (200 * k).toInt()))
                }
                for (i in 0 until 16) {
                    val vida = 0.35f
                    val k = ((z.idade + vida * Cinema.sorte(i, 9)) / vida) % 1f
                    val a = Cinema.sorte(i, 10) * Cinema.VOLTA
                    val d = z.raio * (1f - k)
                    p.pt(z.x + cos(a) * d, z.y - 8f + sin(a) * d * 0.8f, if (k > 0.7f) Paleta.BRANCO else cs[4])
                }
            }
            Visual.CHAO_GELADO -> cristais(p, z.x, z.y, z.raio, z.idade, z.duracao, cs, semente)
            Visual.FENDA_ACESA -> {
                // As fagulhas que sobem da lava, cada uma no seu tempo, e as linguinhas de fogo nos nós.
                val ux = cos(z.angulo)
                val uy = sin(z.angulo)
                var d = 3f
                var i = 0
                while (d < z.comprimento) {
                    val fx = z.x + ux * d
                    val fy = z.y + uy * d * ACH
                    val vida = 0.7f + 0.4f * Cinema.sorte(i, semente)
                    val k = ((z.idade + vida * Cinema.sorte(i, semente + 1)) / vida) % 1f
                    val sx = fx + sin(k * 7f + i) * 1.5f
                    val sy = fy - 2f - k * (12f + 8f * Cinema.sorte(i, semente + 2))
                    val a = (255 * (1f - k) * sai).toInt()
                    p.pt(sx, sy, Cor.comAlfa(if (k < 0.4f) cs[4] else cs[3], a))
                    if (k < 0.25f) p.pt(sx, sy + 1f, Cor.comAlfa(cs[2], a / 2))
                    if (i % 3 == 0) {
                        val alto = ((2f + 2f * sin(relogio * 16f + d)) * sai).roundToInt()
                        if (alto > 0) {
                            p.reta(fx, fy - 1f, fx + sin(relogio * 11f + d) * 0.8f, fy - 1f - alto, Cor.comAlfa(cs[3], (220 * sai).toInt()))
                            p.pt(fx, fy - 1f - alto, Cor.comAlfa(cs[4], (220 * sai).toInt()))
                        }
                    }
                    d += 5f
                    i++
                }
            }
            Visual.RODA_DA_LUA -> {
                // As lâminas da glaive girando em volta do herói.
                val gira = z.idade * 14f
                for (k in 0 until 3) {
                    val a = gira + k * Cinema.VOLTA / 3
                    EfeitosDeGolpe.rastroEmArco(
                        p, z.x.roundToInt(), (z.y - 6f).roundToInt(), z.raio * 0.9f, a, a + 1.1f, 3, cs[3], cs[4], (240 * sai).toInt(),
                    )
                }
            }
            Visual.ABISMO -> {
                // O eclipse em cima do abismo: o disco preto com a coroa roxa, e o que ele puxa.
                val f = Cinema.suave(Cinema.fase(z.idade, 0f, 0.3f))
                val ex = z.x
                val ey = z.y - 26f
                Cinema.brilho(p, ex, ey, 10f + 10f * f, cs[3], 0.75f)
                p.circuloCheio(ex.roundToInt(), ey.roundToInt(), (3f + 5f * f).roundToInt(), Paleta.PRETO)
                Cinema.anel(p, ex.roundToInt(), ey.roundToInt(), 4f + 5f * f, 4f + 5f * f, 1.2f, cs[4])
                for (i in 0 until 14) {
                    val vida = 0.4f
                    val k = ((z.idade + vida * Cinema.sorte(i, 13)) / vida) % 1f
                    val a = Cinema.sorte(i, 14) * Cinema.VOLTA
                    val d = z.raio * (1f - Cinema.suave(k))
                    p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH - 4f * k, Cor.comAlfa(cs[4], (255 * (1f - k * 0.5f)).toInt()))
                }
            }
            Visual.REDEMOINHO -> for (i in 0 until 10) {
                val a = Cinema.sorte(i, semente) * Cinema.VOLTA - z.idade * 7f
                val d = z.raio * (0.5f + 0.5f * Cinema.sorte(i, 3))
                val sobe = (z.idade * 20f + i * 5f) % 10f
                p.pt(z.x + cos(a) * d, z.y + sin(a) * d * ACH - sobe, Cor.comAlfa(cs[4], (200 * sai).toInt()))
            }
            else -> Unit
        }
    }

    // ---- Os tiros, os golpes de perto, os saltos e as corridas ---------------------------------------

    private fun projetil(p: Pincel, pr: ProjetilDaUlt) {
        val cs = tons(pr.elemento)
        val ux = cos(pr.angulo)
        val uy = sin(pr.angulo)
        for (i in 1..12) p.pt(pr.x - ux * i, pr.y - uy * i, Cor.comAlfa(cs[3], (180 * (1f - i / 12f)).toInt()))
        when (pr.visual) {
            Visual.PUNHAL -> {
                Cinema.brilho(p, pr.x, pr.y, 5f, cs[3], 0.6f)
                val gira = pr.idade * 26f
                p.reta(pr.x - cos(gira) * 3f, pr.y - sin(gira) * 3f, pr.x + cos(gira) * 3f, pr.y + sin(gira) * 3f, OBSIDIANA)
                p.pt(pr.x + cos(gira) * 3f, pr.y + sin(gira) * 3f, cs[4])
            }
            Visual.VIROTE -> flecha(p, pr.x, pr.y, ux, uy, 5f, cs[4], MADEIRA, cs[3])
            else -> {
                flecha(p, pr.x, pr.y, ux, uy, 7f, cs[4], MADEIRA, cs[3])
                if ((relogio * 20f).toInt() % 2 == 0) Cinema.estrela(p, pr.x.roundToInt(), pr.y.roundToInt(), 1, cs[4])
            }
        }
    }

    /** Uma flecha com a ponta em ([x], [y]), voando na direção ([ux], [uy]) da tela. */
    private fun flecha(p: Pincel, x: Float, y: Float, ux: Float, uy: Float, comprimento: Float, ponta: Int, haste: Int, pena: Int) {
        val tx = x - ux * comprimento
        val ty = y - uy * comprimento
        p.reta(tx, ty, x, y, haste)
        p.pt(x - ux * 1.5f - uy, y - uy * 1.5f + ux, ponta)
        p.pt(x - ux * 1.5f + uy, y - uy * 1.5f - ux, ponta)
        p.pt(x, y, Paleta.BRANCO)
        p.pt(tx - uy, ty + ux, pena)
        p.pt(tx + uy, ty - ux, pena)
    }

    private fun golpes(p: Pincel, g: GolpesDaUlt) {
        if (g.feitos <= 0) return
        val m = g.alvo
        val cs = tons(g.elemento)
        val x = m.x
        val y = m.y - 7f - m.altura
        val k = (g.desdeOUltimo / 0.14f).coerceIn(0f, 1f)
        val i = g.feitos - 1
        val alfa = (255 * (1f - k * k)).toInt()
        val semente = i * 17 + x.toInt()
        when (g.visual) {
            Visual.MORDIDA -> {
                // As mandíbulas do dragão fecham no monstro: a de cima desce, a de baixo sobe.
                val abre = 9f * (1f - Cinema.suave(min(1f, k * 1.6f)))
                for (lado in intArrayOf(-1, 1)) {
                    for (dx in -7..7) {
                        val curva = dx * dx / 18f
                        val jy = y + lado * (abre + 1f + curva)
                        p.pt(x + dx, jy, Cor.comAlfa(cs[2], alfa))
                        p.pt(x + dx, jy + lado, Cor.comAlfa(cs[1], alfa))
                        if (dx % 3 == 0) p.pt(x + dx, jy - lado * 2f, Cor.comAlfa(Paleta.BRANCO, alfa))
                    }
                }
            }
            Visual.MACHADADA -> {
                val cai = Cinema.acelera(min(1f, k * 1.7f))
                EfeitosDeGolpe.rastroEmLinha(p, x - 1f, y - 32f, x + 1f, y - 30f + 32f * cai, 6, cs[3], cs[4], alfa, riscos = 2)
                if (k > 0.55f) {
                    val q = (k - 0.55f) / 0.45f
                    for (r in 0 until 5) {
                        val a = r * Cinema.VOLTA / 5 + 0.3f
                        p.reta(x, m.y, x + cos(a) * 10f * q, m.y + sin(a) * 10f * q * ACH, Cor.comAlfa(Paleta.PRETO, 200))
                    }
                    EfeitosDeGolpe.poeira(p, x.roundToInt(), m.y.roundToInt(), 14f, Paleta.TERRA2, q, semente)
                }
            }
            Visual.RETALHO -> {
                val lado = if (i % 2 == 0) 1f else -1f
                val corte = Cinema.suave(min(1f, k * 2f))
                EfeitosDeGolpe.rastroEmLinha(p, x - 9f * lado, y - 8f, x - 9f * lado + 18f * lado * corte, y - 8f + 14f * corte, 3, cs[2], cs[3], alfa)
            }
            Visual.PICADA -> {
                val dx = if (h.x < x) 1f else -1f
                val entra = Cinema.suave(min(1f, k * 2f))
                p.reta(x - dx * 9f, y + (i % 3 - 1) * 2f, x - dx * 9f + dx * (7f + 4f * entra), y + (i % 3 - 1) * 2f, Cor.comAlfa(cs[4], alfa))
                EfeitosDeGolpe.estilhacos(p, x.roundToInt(), y.roundToInt(), 4, 7f, cs[3], k, semente, gravidade = -3f)
            }
            Visual.AURORA -> {
                val a0 = i * 1.3f
                EfeitosDeGolpe.rastroEmArco(p, x.roundToInt(), y.roundToInt(), 9f, a0, a0 + 2.6f * Cinema.suave(k), 2, cs[3], cs[4], alfa, achatado = false)
                Cinema.estrela(p, (x + cos(a0) * 9f).roundToInt(), (y + sin(a0) * 9f).roundToInt(), 2, cs[4])
            }
            else -> Unit
        }
        if (k < 0.5f) EfeitosDeGolpe.clarao(p, x.roundToInt(), y.roundToInt(), 5, cs[3], k * 2f)
    }

    private fun salto(p: Pincel, s: SaltoDaUlt) {
        val cs = tons(s.elemento)
        val x = h.x
        val y = h.y - s.alturaAgora
        if (s.visual == Visual.VOO) {
            // As asas de luz nas costas, batendo, e as penas que caem.
            val bate = sin(s.idade * 18f)
            for (lado in intArrayOf(-1, 1)) {
                for (j in 0 until 4) {
                    val comprimento = 11f - j * 2f
                    val a = -0.5f - 0.4f * bate + j * 0.25f
                    val bx = x + lado * 2f
                    val by = y - 15f + j * 2f
                    p.reta(bx, by, bx + lado * cos(a) * comprimento, by + sin(a) * comprimento, Cor.comAlfa(cs[4 - j % 2], 230))
                }
            }
            for (i in 0 until 5) {
                val cai = (s.idade * 1.5f + i * 0.2f) % 1f
                p.pt(x + (Cinema.sorte(i, 3) - 0.5f) * 16f + sin(cai * 9f + i) * 2f, y - 10f + cai * 18f, Cor.comAlfa(Paleta.BRANCO, (220 * (1f - cai)).toInt()))
            }
            return
        }
        if (s.altura <= 12f) return
        // O salto alto: os riscos de velocidade embaixo e o brilho da arma no alto.
        for (i in 0 until 3) {
            val rx = x - 3f + i * 3f
            p.reta(rx, y + 2f, rx, y + 3f + 5f * (1f - abs(s.fracao - 0.5f) * 2f), Cor.comAlfa(cs[3], 150))
        }
        if (s.fracao in 0.35f..0.65f) Cinema.estrela(p, (x + if (h.esquerda) -6f else 6f).roundToInt(), (y - 22f).roundToInt(), 3, cs[4])
    }

    /** Onde o salto vai pousar: um anel que fecha no ponto, com a mira. */
    private fun pouso(p: Pincel, s: SaltoDaUlt) {
        if (s.altura <= 12f) return
        val cs = tons(s.elemento)
        val r = 8f + 22f * (1f - s.fracao)
        anelForte(p, s.paraX, s.paraY, r, cs, (110 + 140 * s.fracao) / 255f)
        mira(p, s.paraX, s.paraY, 5f, principal = true)
    }

    private fun corrida(p: Pincel, c: CorridaDaUlt) {
        val cs = tons(c.elemento)
        if (c.visual == Visual.RECUO) {
            if (c.idade < 0.3f) EfeitosDeGolpe.poeira(p, c.deX.roundToInt(), c.deY.roundToInt(), 10f, Paleta.TERRA2, c.idade / 0.3f, 5)
            return
        }
        val ux = cos(c.angulo)
        val uy = sin(c.angulo) * ACH
        val x = h.x
        val y = h.y
        if (!c.chegou) {
            // Os riscos de velocidade atrás e a ponta da arma brilhando na frente.
            for (i in 0 until 5) {
                val lado = (i - 2) * 3f
                val comprimento = 14f + 10f * Cinema.sorte(i, (relogio * 20f).toInt())
                val bx = x - ux * 6f - sin(c.angulo) * lado
                val by = y - 9f - uy * 6f + cos(c.angulo) * lado * ACH
                p.reta(bx, by, bx - ux * comprimento, by - uy * comprimento, Cor.comAlfa(cs[4], 170))
            }
            Cinema.estrela(p, (x + ux * 11f).roundToInt(), (y - 9f + uy * 11f).roundToInt(), 3, cs[4])
            EfeitosDeGolpe.poeira(p, (x - ux * 5f).roundToInt(), y.roundToInt(), 6f, Paleta.TERRA2, (relogio * 6f) % 1f, 3)
        } else {
            val k = 1f - ((c.duracao - c.idade) / 0.3f).coerceIn(0f, 1f)
            EfeitosDeGolpe.poeira(p, x.roundToInt(), y.roundToInt(), 14f, Paleta.TERRA2, k, 7)
        }
    }

    /** O rastro da investida no chão: a faixa por onde o herói passou, que some. */
    private fun corridaNoChao(p: Pincel, c: CorridaDaUlt) {
        if (c.visual == Visual.RECUO || c.andou < 2f) return
        val cs = tons(c.elemento)
        val forca = if (c.chegou) ((c.duracao - c.idade) / 0.3f).coerceIn(0f, 1f) else 1f
        faixaCheia(p, c.deX, c.deY, c.angulo, 0f, c.andou, c.largura, Cor.comAlfa(cs[3], (110 * forca).toInt()), 1)
    }

    // ---- As correntes e os canais ---------------------------------------------------------------------

    private fun cadeia(p: Pincel, c: CadeiaDaUlt) {
        val cs = tons(c.elemento)
        var ax = c.deX
        var ay = c.deY
        for ((i, ponto) in c.caminho.withIndex()) {
            val desde = c.idade - c.quando[i]
            val bx = ponto.first
            val by = ponto.second
            when (c.visual) {
                Visual.CORRENTE_DE_RAIO -> if (desde < 0.3f) {
                    Cinema.relampago(p, ax.roundToInt(), ay.roundToInt(), bx.roundToInt(), by.roundToInt(), i * 13 + (relogio * 20f).toInt(), cs[3])
                    Cinema.brilho(p, bx, by, 7f, cs[4], 0.75f * (1f - desde / 0.3f))
                }
                else -> if (desde < 0.35f) {
                    // A dança e os mil cortes: um X no monstro e o risco do herói passando de um para o outro.
                    val k = desde / 0.35f
                    val alfa = (255 * (1f - k)).toInt()
                    val corte = Cinema.suave(min(1f, k * 3f))
                    val s = 7f
                    EfeitosDeGolpe.rastroEmLinha(p, bx - s, by - s * 0.6f, bx - s + 2f * s * corte, by - s * 0.6f + 1.2f * s * corte, 2, cs[2], cs[3], alfa)
                    if (k > 0.15f) {
                        val c2 = Cinema.suave(min(1f, (k - 0.15f) * 3f))
                        EfeitosDeGolpe.rastroEmLinha(p, bx + s, by - s * 0.6f, bx + s - 2f * s * c2, by - s * 0.6f + 1.2f * s * c2, 2, cs[2], cs[3], alfa)
                    }
                    p.reta(ax, ay, bx, by, Cor.comAlfa(cs[4], (140 * (1f - k)).toInt()))
                }
            }
            ax = bx
            ay = by
        }
    }

    private fun canalNoChao(p: Pincel, c: CanalDaUlt) {
        val cs = tons(c.elemento)
        val ab = c.abertura * GRAU
        val de = c.angulo - ab / 2f
        val ate = c.angulo + ab / 2f
        val cor = Cor.comAlfa(cs[4], 150)
        arco(p, h.x, h.y, c.raio, de, ate, 1, cor)
        p.reta(h.x, h.y, h.x + cos(de) * c.raio, h.y + sin(de) * c.raio * ACH, Cor.comAlfa(cs[3], 110))
        p.reta(h.x, h.y, h.x + cos(ate) * c.raio, h.y + sin(ate) * c.raio * ACH, Cor.comAlfa(cs[3], 110))
    }

    private fun canal(p: Pincel, c: CanalDaUlt) {
        val cs = tons(c.elemento)
        val ab = c.abertura * GRAU
        val hx = h.x
        val hy = h.y
        when (c.visual) {
            Visual.TEMPESTADE_DE_MACA -> {
                // A maça vai de um lado ao outro do leque, um arco por pancada.
                val tique = c.duracao / 6f
                val n = (c.idade / tique).toInt()
                val k = Cinema.suave((c.idade % tique) / tique)
                val de = c.angulo - ab / 2f
                val ate = c.angulo + ab / 2f
                val (a0, a1) = if (n % 2 == 0) de to de + (ate - de) * k else ate to ate - (ate - de) * k
                EfeitosDeGolpe.rastroEmArco(p, hx.roundToInt(), (hy - 6f).roundToInt(), c.raio, a0, a1, 4, cs[3], cs[4], 235, miolo = 90)
            }
            Visual.SARAIVADA -> {
                val k = (c.idade % (1f / 3f)) * 3f
                if (k < 0.3f) Cinema.brilho(p, hx + cos(c.angulo) * 8f, hy - 10f + sin(c.angulo) * 8f * ACH, 5f, cs[4], 1f - k / 0.3f)
            }
            Visual.LABAREDA -> {
                // O sopro do dragão: chamas que saem do herói e se abrem no leque, do branco à fumaça.
                Cinema.brilho(p, hx + cos(c.angulo) * c.raio * 0.45f, hy - 9f + sin(c.angulo) * c.raio * 0.45f * ACH, c.raio * 0.5f, cs[3], 0.35f)
                for (i in 0 until 80) {
                    val s = (c.idade / 0.45f + Cinema.sorte(i, 7)) % 1f
                    val a = c.angulo + (Cinema.sorte(i, 8) - 0.5f) * ab * (0.3f + 0.7f * s)
                    val d = c.raio * s
                    val x = hx + cos(a) * d
                    val y = hy - 9f + sin(a) * d * ACH - s * s * 6f
                    val cor = when {
                        s < 0.15f -> Paleta.BRANCO
                        s < 0.4f -> cs[4]
                        s < 0.7f -> cs[3]
                        s < 0.9f -> cs[2]
                        else -> FUMACA
                    }
                    p.circuloCheio(x.roundToInt(), y.roundToInt(), if (s in 0.25f..0.85f) 2 else 1, Cor.comAlfa(cor, (235 * (1f - s * 0.6f)).toInt()))
                }
                Cinema.brilho(p, hx + cos(c.angulo) * 6f, hy - 10f + sin(c.angulo) * 6f * ACH, 6f, cs[4], 0.7f)
            }
            else -> Unit
        }
    }

    // ---- As marcas nos monstros ----------------------------------------------------------------------

    private fun marca(p: Pincel, mk: MarcaNoMonstro) {
        val m = mk.monstro
        val cs = tons(mk.elemento)
        val pe = mk.y - (if (m.vivo) m.altura else 0f)
        val alto = alturaDo(m)
        val entra = Cinema.fase(mk.idade, 0f, 0.25f)
        val sai = ((mk.duracao - mk.idade) / 0.3f).coerceIn(0f, 1f)
        when (mk.visual) {
            Visual.OLHO -> if (m.vivo) olho(p, mk.x, pe - alto - 8f, min(entra, sai), cs)
            Visual.CORRENTES -> if (m.vivo) correntes(p, mk.x, pe, alto, min(entra, sai), cs)
            Visual.CRAVADO -> cravado(p, mk, mk.x, pe - alto * 0.5f, cs)
            else -> Unit
        }
    }

    /** O olho maldito em cima do monstro: abre, olha para ele e pulsa. */
    private fun olho(p: Pincel, x: Float, y: Float, abre: Float, cs: IntArray) {
        if (abre <= 0f) return
        Cinema.brilho(p, x, y, 9f, cs[3], 0.3f + 0.1f * sin(relogio * 6f))
        val alto = 3.5f * abre
        for (dx in -5..5) {
            val dy = alto * (1f - dx * dx / 25f)
            var yy = -dy + 1f
            while (yy < dy) {
                p.pt(x + dx, y + yy, Cor.comAlfa(OLHO_CLARO, 230))
                yy += 1f
            }
            p.pt(x + dx, y - dy, cs[4])
            p.pt(x + dx, y + dy, cs[4])
        }
        if (abre > 0.4f) {
            p.circuloCheio(x.roundToInt(), y.roundToInt(), 2, cs[3])
            p.pt(x, y, Paleta.PRETO)
            p.pt(x - 1f, y - 1f, Paleta.BRANCO)
        }
    }

    /** As correntes das trevas: dois anéis de elos em volta do corpo e as correntes presas no chão. */
    private fun correntes(p: Pincel, x: Float, pe: Float, alto: Int, k: Float, cs: IntArray) {
        if (k <= 0f) return
        val elo = Cor.comAlfa(ELO, (255 * k).toInt())
        val escuro = Cor.comAlfa(cs[1], (255 * k).toInt())
        for (j in 0 until 2) {
            val cy = pe - alto * (0.3f + 0.3f * j)
            for (i in 0 until 14) {
                val a = i * Cinema.VOLTA / 14 + j * 0.4f
                p.pt(x + cos(a) * 8f, cy + sin(a) * 2.5f, if (i % 2 == 0) elo else escuro)
            }
        }
        for (lado in intArrayOf(-1, 1)) p.reta(x + lado * 8f, pe - alto * 0.3f, x + lado * 12f, pe + 1f, escuro)
        if ((relogio * 8f).toInt() % 3 == 0) Cinema.estrela(p, x.roundToInt() + 3, (pe - alto * 0.6f).roundToInt(), 1, cs[4])
    }

    /** O punhal cravado: o cabo para fora e o miolo que pisca mais depressa até estourar. */
    private fun cravado(p: Pincel, mk: MarcaNoMonstro, x: Float, y: Float, cs: IntArray) {
        val falta = (mk.duracao - mk.idade).coerceAtLeast(0f)
        val ritmo = 3f + 14f * (1f - falta / mk.duracao)
        val pisca = 0.5f + 0.5f * sin(relogio * ritmo * Cinema.VOLTA / 2f)
        Cinema.brilho(p, x, y, 5f + 4f * pisca, cs[3], 0.65f)
        p.reta(x - 5f, y - 5f, x, y, OBSIDIANA)
        p.pt(x - 5f, y - 5f, cs[4])
        p.pt(x, y, Paleta.BRANCO)
        val r = 4f + 12f * falta / mk.duracao
        Cinema.anel(p, x.roundToInt(), mk.y.roundToInt(), r, r * ACH, 1f, Cor.comAlfa(cs[4], 200))
    }

    /**
     * O que a ult deixa num monstro, em volta dos pés ([x], [y]) e da figura de [alto] pixels: a fraqueza (as
     * gotas roxas que escorrem), a confusão (as penas que giram na cabeça) e a ferida (o sangue, o veneno, o fogo).
     */
    fun estados(p: Pincel, m: Inimigo, x: Int, y: Int, alto: Int) {
        val t = batalha.tempo
        if (m.fraco > 0f) {
            for (i in 0 until 2) {
                val cai = (t * 1.2f + i * 0.5f) % 1f
                p.ponto(x - 3 + i * 6, y - alto + 4 + (cai * 10f).toInt(), Cor.comAlfa(CoresDaUlt.TREVAS[3], (220 * (1f - cai)).toInt()))
            }
        }
        if (m.confuso > 0f) {
            for (i in 0 until 3) {
                val a = t * 5f + i * Cinema.VOLTA / 3
                val px = x + (cos(a) * 6f).roundToInt()
                val py = y - alto - 3 + (sin(a) * 2f).roundToInt()
                p.ponto(px, py, PENA)
                p.ponto(px + 1, py, Cor.comAlfa(PENA, 160))
            }
        }
        if (m.ferida > 0f) {
            when (m.tipoDaFerida) {
                TipoDeNumero.VENENO -> for (i in 0 until 2) {
                    val sobe = (t * 1.5f + i * 0.5f) % 1f
                    p.ponto(x - 2 + i * 4 + (sin(sobe * 8f) * 1.2f).roundToInt(), y - alto / 2 - (sobe * 8f).toInt(), Cor.comAlfa(CoresDaUlt.VENENO[3], (230 * (1f - sobe)).toInt()))
                }
                TipoDeNumero.FOGO -> EfeitosDeGolpe.brasas(p, x, y - alto / 3, 3, 10f, (t * 1.5f) % 1f, x)
                else -> for (i in 0 until 2) {
                    val cai = (t * 2f + i * 0.5f) % 1f
                    p.ponto(x - 2 + i * 5, y - alto / 2 + (cai * 8f).toInt(), Cor.comAlfa(CoresDaUlt.SANGUE[3], (240 * (1f - cai)).toInt()))
                }
            }
        }
    }

    // ---- Os reforços ---------------------------------------------------------------------------------

    /** Embaixo do herói: o anel do reforço, com o arco do tempo que falta. */
    private fun reforcosNoChao(p: Pincel) {
        val hx = h.x
        val hy = h.y
        for (r in Reforco.entries) {
            val falta = u.falta(r)
            if (falta <= 0f || r == Reforco.TRILHA || r == Reforco.SUMIDO) continue
            val cs = coresDoReforco(r)
            val total = max(totais[r.ordinal], falta)
            val pisca = falta < 1f && (relogio * 10f).toInt() % 2 == 0
            if (pisca) continue
            preencher(p, hx, hy, 11f, 0f, Cinema.VOLTA, Cor.comAlfa(cs[3], 70), 1)
            val inicio = -PI.toFloat() / 2f
            arco(p, hx, hy, 12f, inicio, inicio + Cinema.VOLTA * (falta / total), 1, cs[4])
        }
    }

    /** As cores de cada reforço: as da ult, menos nos que vêm de outro elemento. */
    private fun coresDoReforco(r: Reforco): IntArray = when (r) {
        Reforco.FURIA_IMORTAL, Reforco.FRENESI -> CoresDaUlt.SANGUE
        Reforco.FURIA_DO_SOL, Reforco.SOL_INVICTO, Reforco.MILAGRE, Reforco.TRILHA -> CoresDaUlt.LUZ
        Reforco.MIRA_DO_DRAGAO -> CoresDaUlt.FOGO
        Reforco.MURALHA, Reforco.ESPELHO -> CoresDaUlt.LUA
        Reforco.CASCA -> CoresDaUlt.NATUREZA
        Reforco.COURACA, Reforco.CORVOS -> CoresDaUlt.TREVAS
        else -> cores
    }

    /** Em volta do herói: o que cada reforço tem de seu (chamas, escudos, a pérola, os corvos). */
    private fun reforcos(p: Pincel) {
        val hx = h.x
        val hy = h.y - u.alturaDoHeroi
        val frente = if (h.esquerda) -1f else 1f
        for (r in Reforco.entries) {
            val falta = u.falta(r)
            if (falta <= 0f) {
                totais[r.ordinal] = 0f
                continue
            }
            if (falta > totais[r.ordinal]) totais[r.ordinal] = falta
            val cs = coresDoReforco(r)
            when (r) {
                Reforco.FURIA_IMORTAL, Reforco.FURIA_DO_SOL -> chamasEmVolta(p, hx, hy, cs, if (r == Reforco.FURIA_IMORTAL) 10 else 8)
                Reforco.FRENESI -> {
                    val n = (relogio * 4f).toInt()
                    val k = (relogio * 4f) % 1f
                    val a = Cinema.sorte(n, 77) * Cinema.VOLTA
                    val cx = hx + cos(a) * 12f
                    val cy = hy - 10f + sin(a) * 8f
                    for (j in -1..1) {
                        p.reta(cx + j * 2f - 3f, cy - 3f, cx + j * 2f + 3f * (1f - k), cy + 3f * (1f - k), Cor.comAlfa(cs[3], (255 * (1f - k)).toInt()))
                    }
                    chamasEmVolta(p, hx, hy, cs, 4)
                }
                Reforco.MIRA_DO_DRAGAO -> {
                    batalha.alvo?.takeIf { it.vivo }?.let { mira(p, it.x, it.y, it.raio + 5f, principal = true) }
                    EfeitosDeGolpe.brasas(p, (hx + frente * 3f).roundToInt(), (hy - 16f).roundToInt(), 2, 8f, (relogio * 2f) % 1f, 3)
                }
                Reforco.BASTIAO -> {
                    val brilho = 0.75f + 0.25f * sin(relogio * 8f)
                    Cinema.anel(p, hx.roundToInt(), (hy - 10f).roundToInt(), 13f, 16f, 1.2f, Cor.comAlfa(cs[4], (200 * brilho).toInt()))
                    Cinema.anel(p, hx.roundToInt(), (hy - 10f).roundToInt(), 11f, 14f, 1f, Cor.comAlfa(cs[3], 90))
                    val a = relogio * 3f
                    p.pt(hx + cos(a) * 12f, hy - 10f + sin(a) * 15f, Paleta.BRANCO)
                }
                Reforco.MURALHA -> for (i in 0 until 6) {
                    val a = relogio * 1.5f + i * Cinema.VOLTA / 6
                    val px = (hx + cos(a) * 14f).roundToInt()
                    val py = (hy - 8f + sin(a) * 14f * ACH).roundToInt()
                    p.retangulo(px - 1, py - 2, 2, 4, cs[3])
                    p.ponto(px, py - 2, Paleta.BRANCO)
                }
                Reforco.SOL_INVICTO, Reforco.GUARDA -> {
                    val sx = hx + frente * 9f
                    val sy = hy - 10f
                    Cinema.brilho(p, sx, sy, 7f, cs[4], 0.55f)
                    if (r == Reforco.SOL_INVICTO) {
                        p.circuloCheio(sx.roundToInt(), sy.roundToInt(), 2, cs[4])
                        for (i in 0 until 8) {
                            val a = relogio * 2f + i * Cinema.VOLTA / 8
                            p.pt(sx + cos(a) * 4f, sy + sin(a) * 4f, cs[3])
                        }
                    } else {
                        arco(p, sx, sy + 3f, 5f, -1.2f + (if (frente < 0) PI.toFloat() else 0f), 1.2f + (if (frente < 0) PI.toFloat() else 0f), 1, cs[4])
                    }
                }
                Reforco.ESPELHO -> for (i in 0 until 8) {
                    val a = relogio * 4f + i * Cinema.VOLTA / 8
                    val pisca = (i + (relogio * 12f).toInt()) % 4 == 0
                    p.pt(hx + cos(a) * 12f, hy - 10f + sin(a) * 15f, if (pisca) Paleta.BRANCO else Cor.comAlfa(cs[4], 180))
                }
                Reforco.CASCA -> for (j in 0 until 3) {
                    val cy = hy - 4f - j * 6f
                    arco(p, hx, cy, 7f, 0.3f, PI.toFloat() - 0.3f, 1, Cor.comAlfa(RAIZ, 220))
                    p.pt(hx + 6f * cos(relogio + j), cy, cs[3])
                }
                Reforco.COURACA -> for (i in 0 until 6) {
                    val a = -relogio * 2f + i * Cinema.VOLTA / 6
                    val px = (hx + cos(a) * 10f).roundToInt()
                    val py = (hy - 10f + sin(a) * 6f).roundToInt()
                    p.ponto(px, py - 1, cs[3])
                    p.ponto(px - 1, py, cs[2])
                    p.ponto(px + 1, py, cs[2])
                    p.ponto(px, py + 1, cs[1])
                }
                Reforco.MILAGRE -> {
                    Cinema.anel(p, hx.roundToInt(), (hy - 26f).roundToInt(), 5f, 1.8f, 1f, Cor.comAlfa(cs[4], 220))
                    val a = relogio * 3f
                    p.pt(hx + cos(a) * 5f, hy - 26f + sin(a) * 1.8f, Paleta.BRANCO)
                }
                Reforco.PEROLA -> perola(p, cs)
                Reforco.CORVOS -> corvos(p, hx, hy, cs)
                Reforco.SUMIDO -> EfeitosDeGolpe.poeira(p, hx.roundToInt(), hy.roundToInt(), 12f, FUMACA, 1f - falta, 9)
                Reforco.RIPOSTA -> if ((relogio * 2f) % 1f < 0.2f) Cinema.estrela(p, (hx + frente * 8f).roundToInt(), (hy - 15f).roundToInt(), 2, cs[4])
                Reforco.TRILHA -> Unit
            }
        }
    }

    /** As chamas da fúria em volta do herói, subindo dos pés. */
    private fun chamasEmVolta(p: Pincel, hx: Float, hy: Float, cs: IntArray, quantas: Int) {
        for (i in 0 until quantas) {
            val sobe = (relogio * 1.8f + Cinema.sorte(i, 41)) % 1f
            val x = hx + (Cinema.sorte(i, 42) - 0.5f) * 16f + sin(sobe * 7f + i) * 1.5f
            val y = hy - 2f - sobe * 22f
            val cor = if (sobe < 0.3f) cs[4] else if (sobe < 0.7f) cs[3] else cs[2]
            p.pt(x, y, Cor.comAlfa(cor, (240 * (1f - sobe)).toInt()))
            if (sobe < 0.5f) p.pt(x, y + 1f, Cor.comAlfa(cs[2], 180))
        }
    }

    /** A pérola girando em volta do herói, com o rastro de luz. */
    private fun perola(p: Pincel, cs: IntArray) {
        val volta = Cinema.VOLTA / UltsDoHeroi.VOLTA_DA_PEROLA
        for (i in 1..5) {
            val a = u.anguloDaPerola - i * 0.18f
            val x = h.x + cos(a) * UltsDoHeroi.ORBITA_DA_PEROLA
            val y = h.y - 10f + sin(a) * UltsDoHeroi.ORBITA_DA_PEROLA * ACH
            p.pt(x, y, Cor.comAlfa(cs[4], 200 - i * 35))
        }
        val x = u.perolaX
        val y = u.perolaY - 10f
        Cinema.brilho(p, x, y, 6f, cs[4], 0.6f)
        p.circuloCheio(x.roundToInt(), y.roundToInt(), 2, Paleta.BRANCO)
        p.pt(x + 1f, y + 1f, cs[3])
        if (volta > 0f && (relogio * 10f).toInt() % 4 == 0) Cinema.estrela(p, x.roundToInt(), y.roundToInt(), 2, cs[4])
    }

    /** Os corvos que voam em volta do herói; o que ataca mergulha no monstro. */
    private fun corvos(p: Pincel, hx: Float, hy: Float, cs: IntArray) {
        val ataca = u.corvoEm?.takeIf { it.vivo && u.corvoHa < 0.25f }
        for (i in 0 until 5) {
            val a = relogio * 2.5f + i * Cinema.VOLTA / 5
            var x = hx + cos(a) * 26f
            var y = hy - 18f + sin(a) * 26f * ACH + sin(relogio * 6f + i) * 2f
            if (i == 0 && ataca != null) {
                val k = Cinema.suave(u.corvoHa / 0.25f)
                x += (ataca.x - x) * k
                y += (ataca.y - 8f - ataca.altura - y) * k
            }
            val asa = if ((relogio * 10f + i).toInt() % 2 == 0) -2f else 1f
            p.pt(x, y, PENA)
            p.pt(x - 1f, y + asa * 0.5f, PENA)
            p.pt(x + 1f, y + asa * 0.5f, PENA)
            p.pt(x - 2f, y + asa, Cor.comAlfa(PENA, 200))
            p.pt(x + 2f, y + asa, Cor.comAlfa(PENA, 200))
            p.pt(x + if (cos(a) < 0f) -1f else 1f, y - 1f, cs[3])
        }
    }

    /** A trilha de luz do bordão: pontos dourados no chão que se apagam. */
    private fun trilha(p: Pincel) {
        val cs = CoresDaUlt.LUZ
        for ((i, ponto) in u.trilha.withIndex()) {
            val k = 1f - ponto.idade / UltsDoHeroi.VIDA_DA_TRILHA
            if (k <= 0f) continue
            elipse(p, ponto.x.roundToInt(), ponto.y.roundToInt(), 3f, Cor.comAlfa(cs[3], (150 * k).toInt()), 0.4f)
            p.pt(ponto.x, ponto.y, Cor.comAlfa(cs[4], (230 * k).toInt()))
            if ((i + (relogio * 6f).toInt()) % 7 == 0) Cinema.estrela(p, ponto.x.roundToInt(), (ponto.y - 2f - 4f * (1f - k)).roundToInt(), 1, cs[4])
        }
    }

    // ---- O que fica no chão depois --------------------------------------------------------------------

    /** O resto da ult no chão por [RESTO] s: a terra queimada, a geada, a luz que sobe, a marca do corte, as rachaduras. */
    private fun resto(p: Pincel, e: RestoDaUlt) {
        val cs = tons(e.elemento)
        val k = 1f - e.fracao
        val cx = e.x.roundToInt()
        val cy = e.y.roundToInt()
        val semente = cx * 5 + cy
        val raio = e.raio
        when (e.visual) {
            Visual.METEORO -> cratera(p, e, cs)
            Visual.LAVA, Visual.EXPLOSAO, Visual.COLUNA, Visual.SOL, Visual.TROVAO, Visual.ESTOURO, Visual.BASTIAO -> {
                // A terra queimada (ou rachada), com brasas que se apagam e as rachaduras.
                val fogo = e.elemento == Elemento.FOGO || e.visual == Visual.LAVA || e.visual == Visual.EXPLOSAO
                preencher(p, e.x, e.y, raio * 0.75f, 0f, Cinema.VOLTA, Cor.comAlfa(Paleta.PRETO, (90 * k).toInt()), 1)
                for (i in 0 until 6) {
                    val a = i * Cinema.VOLTA / 6 + Cinema.sorte(i, semente)
                    var px = e.x
                    var py = e.y
                    for (s in 1..4) {
                        val d = raio * 0.2f * s
                        val nx = e.x + cos(a + (Cinema.sorte(i * 7 + s, semente) - 0.5f) * 0.6f) * d
                        val ny = e.y + sin(a) * d * ACH
                        p.reta(px, py, nx, ny, Cor.comAlfa(Paleta.PRETO, (180 * k).toInt()))
                        px = nx
                        py = ny
                    }
                }
                if (fogo) {
                    for (i in 0 until 10) {
                        if ((i + (relogio * 8f).toInt()) % 3 != 0) continue
                        val a = Cinema.sorte(i, semente + 2) * Cinema.VOLTA
                        val d = raio * 0.7f * sqrt(Cinema.sorte(i, semente + 3))
                        p.pt(e.x + cos(a) * d, e.y + sin(a) * d * ACH, Cor.comAlfa(cs[3], (255 * k).toInt()))
                    }
                }
            }
            Visual.INVERNO -> {
                for (i in 0 until 26) {
                    val a = Cinema.sorte(i, semente) * Cinema.VOLTA
                    val d = raio * sqrt(Cinema.sorte(i, semente + 1))
                    p.pt(e.x + cos(a) * d, e.y + sin(a) * d * ACH, Cor.comAlfa(if (i % 4 == 0) Paleta.BRANCO else cs[3], (220 * k).toInt()))
                }
            }
            Visual.LUZ, Visual.RAIAR, Visual.FAROL -> for (i in 0 until 10) {
                val a = Cinema.sorte(i, semente) * Cinema.VOLTA
                val d = raio * 0.8f * sqrt(Cinema.sorte(i, semente + 1))
                val sobe = e.fracao * 14f * (0.5f + Cinema.sorte(i, semente + 2))
                p.pt(e.x + cos(a) * d, e.y + sin(a) * d * ACH - sobe, Cor.comAlfa(cs[4], (230 * k).toInt()))
            }
            Visual.CORTE, Visual.GIRO, Visual.CEIFA -> {
                val de = e.angulo - e.abertura / 2f
                arco(p, e.x, e.y, raio * 0.85f, de, de + e.abertura, 1, Cor.comAlfa(Paleta.PRETO, (150 * k).toInt()))
                arco(p, e.x, e.y + 1f, raio * 0.85f, de, de + e.abertura, 1, Cor.comAlfa(cs[3], (120 * k).toInt()))
            }
            Visual.RAIZES, Visual.ESPINHOS -> raizes(p, e.x, e.y, raio, 1f, k * 0.8f, cs, semente)
            Visual.PAGINAS -> for (i in 0 until 8) {
                val a = e.angulo + (Cinema.sorte(i, semente) - 0.5f) * e.abertura
                val d = raio * (0.3f + 0.6f * Cinema.sorte(i, semente + 1))
                val sobe = e.fracao * 10f
                val x = e.x + cos(a) * d
                val y = e.y + sin(a) * d * ACH - sobe
                p.pt(x, y, Cor.comAlfa(cs[3], (240 * k).toInt()))
                p.pt(x + 1f, y - 1f, Cor.comAlfa(cs[4], (200 * k).toInt()))
            }
            Visual.ABISMO -> {
                Cinema.anel(p, cx, cy, raio, raio * ACH, 1.5f, Cor.comAlfa(cs[2], (180 * k).toInt()))
                preencher(p, e.x, e.y, raio * 0.6f, 0f, Cinema.VOLTA, Cor.comAlfa(Paleta.PRETO, (110 * k).toInt()), 1)
            }
            else -> Cinema.anel(p, cx, cy, raio, raio * ACH, 1f, Cor.comAlfa(cs[3], (130 * k).toInt()))
        }
    }

    // ---- Os desenhos de base -------------------------------------------------------------------------

    /** Um disco (ou um leque, com [abertura] menor que uma volta) achatado no chão, com o [padrao] de pontos. */
    private fun preencher(p: Pincel, cx: Float, cy: Float, raio: Float, angulo: Float, abertura: Float, cor: Int, padrao: Int) {
        if (raio < 1f || cor ushr 24 == 0) return
        val ry = raio * ACH
        val cheio = abertura >= Cinema.VOLTA - 0.01f
        val meia = abertura / 2f
        for (y in floor(cy - ry).toInt()..ceil(cy + ry).toInt()) {
            val dy = (y + 0.5f - cy) / ry
            if (dy * dy >= 1f) continue
            val largura = raio * sqrt(1f - dy * dy)
            for (x in floor(cx - largura).toInt()..ceil(cx + largura).toInt()) {
                val dx = x + 0.5f - cx
                if (dx * dx > largura * largura) continue
                if (!xadrez(x, y, padrao)) continue
                if (!cheio) {
                    val gy = (y + 0.5f - cy) / ACH
                    if (dx * dx + gy * gy > 2.25f && abs(diferencaDeAngulo(atan2(gy, dx), angulo)) > meia) continue
                }
                p.ponto(x, y, cor)
            }
        }
    }

    /** Uma faixa cheia no chão, de [de] a [ate] pixels de ([x0], [y0]) no [angulo], com [largura]. */
    private fun faixaCheia(p: Pincel, x0: Float, y0: Float, angulo: Float, de: Float, ate: Float, largura: Float, cor: Int, padrao: Int) {
        if (ate - de < 1f || cor ushr 24 == 0) return
        val ux = cos(angulo)
        val uy = sin(angulo)
        val meia = largura / 2f
        val ax = x0 + ux * de
        val ay = y0 + uy * de * ACH
        val bx = x0 + ux * ate
        val by = y0 + uy * ate * ACH
        for (y in floor(min(ay, by) - meia).toInt()..ceil(max(ay, by) + meia).toInt()) {
            for (x in floor(min(ax, bx) - meia).toInt()..ceil(max(ax, bx) + meia).toInt()) {
                if (!xadrez(x, y, padrao)) continue
                val dx = x + 0.5f - x0
                val dy = (y + 0.5f - y0) / ACH
                val ao = dx * ux + dy * uy
                if (ao < de || ao > ate || abs(-dx * uy + dy * ux) > meia) continue
                p.ponto(x, y, cor)
            }
        }
    }

    /** Uma elipse cheia no chão de [raio] (o de cima e baixo, [achatado] dele); nada se ela não tem tamanho. */
    private fun elipse(p: Pincel, cx: Int, cy: Int, raio: Float, cor: Int, achatado: Float = ACH) {
        val rx = raio.roundToInt()
        val ry = (raio * achatado).roundToInt()
        if (rx < 1 || ry < 1) return
        p.elipseCheia(cx, cy, rx, ry, cor)
    }

    /** Um anel no chão que aparece em qualquer chão: a sombra escura embaixo e a cor da ult por cima. */
    private fun anelForte(p: Pincel, cx: Float, cy: Float, raio: Float, cs: IntArray, forca: Float) {
        if (raio < 1f) return
        val x = cx.roundToInt()
        val y = cy.roundToInt()
        val a = (255 * forca.coerceIn(0f, 1f)).toInt()
        Cinema.anel(p, x, y + 1, raio, raio * ACH, 1.5f, Cor.comAlfa(cs[0], a * 3 / 4))
        Cinema.anel(p, x, y, raio, raio * ACH, 1.5f, Cor.comAlfa(cs[4], a))
    }

    private fun xadrez(x: Int, y: Int, padrao: Int) = when (padrao) {
        1 -> (x + y) and 1 == 0
        2 -> (x and 1) == 0 && (y and 1) == 0
        else -> true
    }

    /** Um arco no chão em volta de ([cx], [cy]), de [de] a [ate] (radianos no chão), de [grossura] pixels para dentro. */
    private fun arco(p: Pincel, cx: Float, cy: Float, raio: Float, de: Float, ate: Float, grossura: Int, cor: Int, miolo: Int = cor) {
        if (raio < 1f) return
        val n = (abs(ate - de) * raio * 1.3f).toInt().coerceAtLeast(4)
        for (i in 0..n) {
            val a = de + (ate - de) * i / n
            val c = cos(a)
            val s = sin(a)
            for (g in 0 until grossura) {
                val r = raio - g
                if (r < 0.5f) break
                p.pt(cx + c * r, cy + s * r * ACH, if (g == 0) cor else miolo)
            }
        }
    }

    companion object {
        private const val ACH = 0.7f
        private const val GRAU = (PI / 180.0).toFloat()

        /** A altura dos tiros e das faixas que voam, acima do chão. */
        private const val ALTO = 9f

        /** Na carga: o mundo escurece em [ESCURECE] s, a forma cresce do herói em [CRESCE] s e a onda corre a cada [PULSO] s. */
        private const val ESCURECE = 0.12f
        private const val CRESCE = 0.22f
        private const val PULSO = 0.45f

        /** O nome da ult fica na tela até tanto depois do disparo. */
        const val NOME = 0.55f

        /**
         * No impacto: a vista inteira pisca um quadro (até [CLARAO_NA_TELA] s depois dele, e não de novo antes de
         * [PISCA_DE_NOVO] s); a forma fica branca por [CLARAO_NA_FORMA] s; a onda de choque dura [CHOQUE] s.
         */
        private const val CLARAO_NA_TELA = 0.06f
        private const val PISCA_DE_NOVO = 0.2f
        private const val CLARAO_NA_FORMA = 0.05f
        private const val CHOQUE = 0.32f

        /** Segundos que a onda do inverno leva do meio até a borda (os cristais brotam quando ela passa). */
        private const val ONDA_DO_GELO = 0.18f

        private val PAPEL = Cor.rgb(0xF0E6D0)
        private val RAIZ = Cor.rgb(0x6A4424)
        private val FLOR = Cor.rgb(0xF08CC0)
        private val NUVEM = Cor.rgb(0x2A2838)
        private val MADEIRA = Cor.rgb(0x8C5A30)
        private val MADEIRA_ESCURA = Cor.rgb(0x4A2E18)
        private val CORDA = Cor.rgb(0xC8A468)
        private val OBSIDIANA = Cor.rgb(0x2A2232)
        private val OLHO_CLARO = Cor.rgb(0xF4ECFF)
        private val ELO = Cor.rgb(0x9A92A8)
        private val PENA = Cor.rgb(0x1E1927)
        private val FUMACA = Cor.rgb(0x5A5460)
    }
}

private fun Pincel.pt(x: Float, y: Float, cor: Int) = ponto(x.roundToInt(), y.roundToInt(), cor)

private fun Pincel.reta(x0: Float, y0: Float, x1: Float, y1: Float, cor: Int) =
    linha(x0.roundToInt(), y0.roundToInt(), x1.roundToInt(), y1.roundToInt(), cor)
