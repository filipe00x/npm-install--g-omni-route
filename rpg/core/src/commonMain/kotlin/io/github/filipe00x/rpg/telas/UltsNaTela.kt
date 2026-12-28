package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.AcertoDaUlt
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.ClaraoDaUlt
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.FormaDaUlt
import io.github.filipe00x.rpg.combate.HabilidadeEmCurso
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Mira
import io.github.filipe00x.rpg.combate.Reforco
import io.github.filipe00x.rpg.combate.RestoDaUlt
import io.github.filipe00x.rpg.combate.TipoDeNumero
import io.github.filipe00x.rpg.combate.UltsDoHeroi
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.ZonaDaUlt
import io.github.filipe00x.rpg.combate.anguloNoChao
import io.github.filipe00x.rpg.combate.diferencaDeAngulo
import io.github.filipe00x.rpg.combate.distanciaNoChao
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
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

    /** A Lança Celeste: o azul do dia, com a luz do sol na ponta. */
    val CELESTE = tons(0x081430, 0x20509C, 0x5CACF0, 0xB8E4FF, 0xFFF6D0)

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
        if (arma == Arma.LANCA_DE_GUERRA) return CELESTE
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

    private val mesa = MesaDaUlt(batalha, cores, alturaDo)
    private val impactos = mesa.impactos
    private val pecas = PecasDaUlt(mesa)
    private val reforcos = ReforcosDaUlt(mesa)
    private val cena = cenaDa(mesa)

    fun tons(e: Elemento) = mesa.tons(e)

    /** O que se junta na arma antes do primeiro golpe da habilidade [a], em [onde]. */
    fun naArma(p: Pincel, a: HabilidadeEmCurso, onde: Pair<Int, Int>) = pecas.miudas.naArma(p, a, onde.first.toFloat(), onde.second.toFloat())

    /** Diz que pedaço do mapa a tela mostra neste quadro, em pixels do mapa: o céu das ults desce do alto dele. */
    fun olhar(x: Int, y: Int, largura: Int, altura: Int) {
        mesa.vista.por(x, y, largura, altura)
        impactos.topo = y
    }

    /** Na carga, o quanto a câmera olha adiante do herói, em pixels do mapa; null fora dela. */
    val adiante: Float? get() = if (!u.carregando) null else if (u.ult.mira == Mira.HEROI) 0f else cos(u.angulo) * cena.adiante

    /** A ult acabou de sair: a câmera fica onde está até a cena passar, mesmo que o herói salte para longe. */
    val seguraACamera: Boolean get() = !u.carregando && mesa.desde < SEGURA

    // ---- A invocação --------------------------------------------------------------------------------

    /** A carga que a cena já conhece, e quando a invocação dela começou (no relógio da luta; negativo: ainda não). */
    private var cargaDe = -9f
    private var invocouEm = -1f

    /** Segundos desde que a arma começou a chamar a coisa gigante dela, ou negativo: ela espera a faixa da abertura sair. */
    private fun invocacao(): Float {
        if (!u.carregando) return -1f
        if (u.comecouEm != cargaDe) {
            cargaDe = u.comecouEm
            invocouEm = -1f
            cena.comecou()
        }
        if (invocouEm < 0f && (u.mirou || relogio - u.comecouEm >= INVOCA)) invocouEm = relogio
        return if (invocouEm < 0f) -1f else relogio - invocouEm
    }

    /** Na carga, embaixo da prévia e de quem luta: a coisa gigante atrás do herói, com os pés dele em ([x], [y]). */
    fun invocarAtras(p: Pincel, x: Int, y: Int) {
        val t = invocacao()
        if (t >= 0f) cena.desenharAtras(p, x.toFloat(), y.toFloat(), Cinema.fase(t, 0f, CenaDaUlt.CHEGA), t)
    }

    /** Na carga, por cima do herói. */
    fun invocarNaFrente(p: Pincel, x: Int, y: Int) {
        val t = invocacao()
        if (t >= 0f) cena.desenharNaFrente(p, x.toFloat(), y.toFloat(), Cinema.fase(t, 0f, CenaDaUlt.CHEGA), t)
    }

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
     * da zona: a borda de 1 pixel (com traços brancos que andam), o fundo claro e a onda que corre para fora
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
        val fundo = Cor.comAlfa(cores[3], 46)
        val onda = Cor.comAlfa(cores[4], 170)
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
                    else -> fundo
                }
                p.ponto(x, y, cor)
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
            is ImpactoDaUlt -> if (e.visual.daHabilidade) pecas.miudas.impactos.porCima(p, e) else impactos.porCima(p, e)
            is ClaraoDaUlt -> {
                val cs = tons(e.elemento)
                val x = e.x.roundToInt()
                val y = e.y.roundToInt()
                Cinema.brilho(p, e.x, e.y - 10f, 14f + 22f * e.fracao, cs[4], 0.75f * (1f - e.fracao))
                Cinema.onda(p, e.idade, 0f, e.duracao, x, y, 60f, ACH, 3f, cs[4])
                Cinema.onda(p, e.idade, 0.03f, e.duracao, x, y, 40f, ACH, 2f, Paleta.BRANCO)
                Cinema.faiscas(p, e.idade, x, y - 10, 16, 34f, cs, x * 3 + y)
            }
            is RestoDaUlt -> brotar(p, e)
            else -> return false
        }
        return true
    }

    /** O que nasce do chão onde a ult passou: os cristais do inverno, os espinhos e as raízes. */
    private fun brotar(p: Pincel, e: RestoDaUlt) {
        val jeito = when (e.visual) {
            // No chão gelado, os cristais são da zona, que dura mais.
            Visual.INVERNO -> if (u.pecas.any { it is ZonaDaUlt && it.visual == Visual.CHAO_GELADO && abs(it.x - e.x) < 1f && abs(it.y - e.y) < 1f }) return else ImpactosDaUlt.Broto.CRISTAL
            Visual.ESPINHOS -> ImpactosDaUlt.Broto.ESPINHO
            Visual.RAIZES -> ImpactosDaUlt.Broto.RAIZ
            else -> return
        }
        impactos.brotam(p, e.x, e.y, e.raio, e.idade, e.duracao, tons(e.elemento), (e.x * 3f).toInt(), jeito)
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
     * quem desligou o tremor). A luz forte fica dentro da forma (veja [ImpactosDaUlt]).
     */
    fun clarao(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, suave: Boolean) {
        if (relogio - piscouEm < PISCA_DE_NOVO) return
        var e: ImpactoDaUlt? = null
        for (f in batalha.efeitos) if (f is ImpactoDaUlt && f.forte && f.pisca && f.idade < CLARAO_NA_TELA) e = f
        if (e == null) return
        piscouEm = relogio
        p.retangulo(x, y, largura, altura, Cor.comAlfa(tons(e.elemento)[4], if (suave) 16 else 34))
    }

    /** O quadro de impacto já foi desta vez (o instante do disparo que ele marcou). */
    private var quadroDe = -9f

    /**
     * O quadro de impacto, como nos desenhos: na pancada principal da ult, a tela inteira vira duas cores por um instante.
     * 1: fundo claro com as figuras em preto; 2: fundo escuro com as figuras acesas; 0: nada. Uma vez por ult.
     */
    fun quadroDeImpacto(): Pair<Int, ImpactoDaUlt>? {
        if (u.carregando || quadroDe == u.soltouEm) return null
        var e: ImpactoDaUlt? = null
        for (f in batalha.efeitos) if (f is ImpactoDaUlt && f.forte && f.pisca && f.idade < QUADRO && (f.raio >= 20f || f.comprimento > 0f)) e = f
        if (e == null) return null
        if (e.idade >= QUADRO / 2f) {
            // O segundo fecha o par; se o jogo pular quadros, ele também serve de fim.
            if (e.idade >= QUADRO * 0.92f) quadroDe = u.soltouEm
            return 2 to e
        }
        return 1 to e
    }

    /** Passou do quadro de impacto: as pancadas seguintes desta ult não piscam mais. */
    fun passouOQuadro() {
        if (!u.carregando && quadroDe != u.soltouEm && batalha.efeitos.any { it is ImpactoDaUlt && it.forte && it.pisca && it.idade >= QUADRO && it.idade < QUADRO * 3f }) quadroDe = u.soltouEm
    }

    /** O quanto as duas metades da tela estão fora do lugar agora, e a linha do corte (y do mapa); null: a tela está inteira. */
    fun rachadura(): Pair<Float, Int>? {
        val racha = cena.racha ?: return null
        if (u.carregando || u.soltouEm < 0f) return null
        val d = racha(relogio - u.soltouEm)
        return if (d < 0.5f) null else (h.y - 11f) to d.roundToInt()
    }

    // ---- O chão, o que vai por cima e a luz -----------------------------------------------------------

    /** O que a ult deixa rente ao chão, embaixo das marcas: os restos, a cena, a trilha, os reforços e as peças. */
    fun chao(p: Pincel) {
        for (e in batalha.efeitos) if (e is RestoDaUlt) impactos.resto(p, e)
        if (!u.carregando) cena.desenharChao(p, mesa.desde)
        if (u.trilha.isNotEmpty()) reforcos.trilha(p)
        reforcos.noChao(p)
        for (peca in u.pecas) pecas.noChao(p, peca)
        for (e in batalha.efeitos) if (e is ImpactoDaUlt) if (e.visual.daHabilidade) pecas.miudas.impactos.noChao(p, e) else impactos.noChao(p, e)
    }

    /** As partes da ult por cima de todos: as peças gigantes, os reforços e a cena. */
    fun porCima(p: Pincel) {
        for (peca in u.pecas) pecas.porCima(p, peca)
        reforcos.porCima(p)
        if (!u.carregando) cena.desenharPorCima(p, mesa.desde)
    }

    /**
     * A luz da ult: depois do disparo o mundo fica escuro por um instante, e só o golpe acende o chão, os monstros e o
     * herói; os reforços iluminam em volta dele enquanto duram.
     */
    fun iluminar(l: CamadaDeLuz) {
        if (!u.carregando) {
            val t = mesa.desde
            val k = cena.escuro(t)
            if (k > 0.01f) {
                l.anoitecer(Cor.misturar(cores[0], SOMBRA_DO_MUNDO, 0.55f), k)
                l.luz(h.x, h.y - 10f, 40f, Paleta.BRANCO, k, 0f)
            }
            cena.acender(l, t)
        }
        for (e in batalha.efeitos) if (e is ImpactoDaUlt) if (e.visual.daHabilidade) pecas.miudas.impactos.luz(l, e) else impactos.luz(l, e)
        for (peca in u.pecas) pecas.luz(l, peca)
        reforcos.luz(l)
    }

    // ---- O que a ult deixa nos monstros -----------------------------------------------------------------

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

    companion object {
        private const val ACH = 0.7f
        private const val GRAU = (PI / 180.0).toFloat()

        /** Na carga: o mundo escurece em [ESCURECE] s, a forma cresce do herói em [CRESCE] s e a onda corre a cada [PULSO] s. */
        private const val ESCURECE = 0.12f
        private const val CRESCE = 0.22f
        private const val PULSO = 0.45f

        /** Segundos de carga até a coisa gigante aparecer atrás do herói (a faixa da abertura está saindo). */
        private const val INVOCA = 0.6f

        /** Por quantos segundos a câmera espera, parada, depois do disparo. */
        private const val SEGURA = 0.9f

        /** O nome da ult fica na tela até tanto depois do disparo. */
        const val NOME = 0.55f

        /** No impacto, a vista inteira pisca um quadro (até [CLARAO_NA_TELA] s depois dele, e não de novo antes de [PISCA_DE_NOVO] s). */
        private const val CLARAO_NA_TELA = 0.06f
        private const val PISCA_DE_NOVO = 0.2f

        /** Segundos do quadro de impacto: metade claro, metade escuro. */
        private const val QUADRO = 0.07f

        /** Para onde o mundo escurece em volta do golpe. */
        private val SOMBRA_DO_MUNDO = Cor.rgb(0x141230)

        private val PENA = Cor.rgb(0x1E1927)
    }
}

private fun Pincel.pt(x: Float, y: Float, cor: Int) = ponto(x.roundToInt(), y.roundToInt(), cor)

private fun Pincel.reta(x0: Float, y0: Float, x1: Float, y1: Float, cor: Int) =
    linha(x0.roundToInt(), y0.roundToInt(), x1.roundToInt(), y1.roundToInt(), cor)
