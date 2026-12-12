package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Um monstro na arena: onde estão os pés dele no chão da arena, e a vida. */
class MonstroNaArena(
    val nome: String,
    val nivel: Int,
    val sprite: Sprite,
    /** Onde ficam os pés, dentro do sprite. */
    val pesNoSpriteX: Int,
    val pesNoSpriteY: Int,
    val x: Int,
    val y: Int,
    val vida: Int,
    val vidaMax: Int,
)

/**
 * Aviso vermelho no chão: a área que um golpe forte vai acertar. [carga] vai de 0 a 1 até
 * o golpe sair; quem sair da área a tempo não leva dano.
 */
sealed class Aviso(val carga: Float) {
    class Circulo(val cx: Int, val cy: Int, val raioX: Int, val raioY: Int, carga: Float) : Aviso(carga)

    /** Faixa reta de [x0], [y0] até [x1], [y1], como uma investida ou um sopro. */
    class Linha(val x0: Int, val y0: Int, val x1: Int, val y1: Int, val largura: Int, carga: Float) : Aviso(carga)
}

/** Bola de fogo na posição ([x], [y]), indo na direção ([dx], [dy]). */
class Projetil(val x: Float, val y: Float, val dx: Float, val dy: Float)

/** Número de dano subindo de onde o golpe acertou. */
class NumeroDeDano(val x: Int, val y: Int, val texto: String, val critico: Boolean = false)

/** Uma habilidade num botão: o ícone, a recarga total e quantos segundos ainda faltam. */
class BotaoDeHabilidade(val nome: String, val icone: Sprite, val recarga: Int, val falta: Float = 0f) {
    val fracao get() = if (recarga == 0) 0f else (falta / recarga).coerceIn(0f, 1f)
    val segundos get() = kotlin.math.ceil(falta).toInt()
}

/**
 * A ult num botão: o ícone e quanto a barra de energia já encheu, de 0 a 1. A barra enche
 * quando o herói acerta, desvia e apanha (veja [io.github.filipe00x.rpg.combate.Energia]).
 */
class BotaoDaUlt(val nome: String, val icone: Sprite, val energia: Float) {
    val pronta get() = energia >= 1f
}

/** Tudo o que está acontecendo na arena num instante. As posições são em pixels do chão da arena. */
class CenaDaArena(
    val chao: MapaRegiao,
    val heroi: Sprite,
    val heroiX: Int,
    val heroiY: Int,
    val monstros: List<MonstroNaArena>,
    /** Índice do monstro escolhido como alvo. */
    val alvo: Int,
    val avisos: List<Aviso> = emptyList(),
    val projeteis: List<Projetil> = emptyList(),
    val danos: List<NumeroDeDano> = emptyList(),
    /** O herói está no meio de um golpe: desenha o rastro da espada. */
    val golpeando: Boolean = false,
    /** Ponto da arena que fica no meio da ação, para a câmera. */
    val focoX: Int,
    val focoY: Int,
)

/** Altura do painel de baixo na luta do celular: ficha, dica e controles. */
private const val PAINEL_DA_ARENA = 170

/**
 * Batalha em tempo real, numa arena com o terreno de onde o herói está. Tocar no chão move o
 * herói (no celular também dá para andar com o direcional); tocar num monstro escolhe o alvo,
 * e o herói ataca sozinho. Os botões usam as 3 habilidades da arma (a [simples], a [forte] e a
 * [ult], que gasta a barra de energia), a esquiva, a habilidade da peça de peito ([armadura], que
 * só aparece com uma armadura no peito) e a poção. Os avisos vermelhos no chão mostram de onde
 * sair.
 */
class TelaArena(
    val cena: CenaDaArena,
    val ficha: Ficha,
    val classe: String,
    val simples: BotaoDeHabilidade,
    val forte: BotaoDeHabilidade,
    val ult: BotaoDaUlt,
    val esquiva: BotaoDeHabilidade,
    val pocoes: Int,
    val armadura: BotaoDeHabilidade? = null,
) {
    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    private val alvo get() = cena.monstros[cena.alvo]

    // ---- A arena ------------------------------------------------------------------------

    /**
     * Desenha a arena na área dada, com o foco da ação em ([telaX], [telaY]) dessa área. A
     * câmera não passa das bordas do chão.
     */
    private fun arena(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, telaX: Int, telaY: Int) {
        val camera = Camera.focada(cena.chao, cena.focoX, cena.focoY, largura, altura, telaX, telaY)
        VistaDoMapa.desenhar(p, cena.chao, x, y, largura, altura, camera, heroi = null) { q -> acao(q) }
    }

    /** Tudo o que se mexe, em coordenadas do chão da arena. */
    private fun acao(p: Pincel) {
        for (a in cena.avisos) aviso(p, a)
        anelDoAlvo(p, alvo.x, alvo.y)

        val sombra = Cor.comAlfa(Paleta.PRETO, 85)
        p.elipseCheia(cena.heroiX, cena.heroiY, 7, 2, sombra)
        for (m in cena.monstros) p.elipseCheia(m.x, m.y, 9, 2, sombra)

        // Quem está mais embaixo fica na frente.
        val desenhos = mutableListOf<Pair<Int, () -> Unit>>()
        desenhos += cena.heroiY to {
            p.sprite(cena.heroi, cena.heroiX - Heroi.PES_ARENA_X, cena.heroiY - Heroi.PES_ARENA_Y)
        }
        for (m in cena.monstros) {
            desenhos += m.y to { p.sprite(m.sprite, m.x - m.pesNoSpriteX, m.y - m.pesNoSpriteY) }
        }
        desenhos.sortBy { it.first }
        for ((_, d) in desenhos) d()

        if (cena.golpeando) golpe(p, cena.heroiX + 7, cena.heroiY - 12)
        for (b in cena.projeteis) bolaDeFogo(p, b)
        for (m in cena.monstros) barraDeVida(p, m, alvo = m === alvo)
        for (d in cena.danos) numero(p, d)
    }

    private val VERMELHO = Cor.rgb(0xE8283A)
    private val VERMELHO_VIVO = Cor.rgb(0xFF5A4A)

    private fun aviso(p: Pincel, a: Aviso) {
        when (a) {
        is Aviso.Circulo -> {
            p.elipseCheia(a.cx, a.cy, a.raioX, a.raioY, Cor.comAlfa(VERMELHO, 60))
            val rx = (a.raioX * a.carga).roundToInt()
            val ry = (a.raioY * a.carga).roundToInt()
            if (rx > 0 && ry > 0) p.elipseCheia(a.cx, a.cy, rx, ry, Cor.comAlfa(VERMELHO, 70))
            anel(p, a.cx, a.cy, a.raioX, a.raioY, VERMELHO_VIVO)
            if (rx > 2 && ry > 1) anel(p, a.cx, a.cy, rx, ry, Cor.comAlfa(VERMELHO_VIVO, 150))
        }
        is Aviso.Linha -> faixa(p, a)
        }
    }

    /** Anel elíptico de 1 px. */
    private fun anel(p: Pincel, cx: Int, cy: Int, rx: Int, ry: Int, cor: Int, tracejado: Boolean = false) {
        for (yy in cy - ry - 1..cy + ry + 1) {
            for (xx in cx - rx - 1..cx + rx + 1) {
                val nx = (xx + 0.5f - cx - 0.5f) / rx
                val ny = (yy + 0.5f - cy - 0.5f) / ry
                val d = sqrt(nx * nx + ny * ny)
                val passo = 1f / minOf(rx, ry)
                if (d > 1f + passo * 0.5f || d < 1f - passo * 0.9f) continue
                if (tracejado) {
                    val ang = atan2(ny, nx) * 57.29578f + 180f
                    if ((ang / 30f).toInt() % 2 == 1) continue
                }
                p.ponto(xx, yy, cor)
            }
        }
    }

    private fun faixa(p: Pincel, a: Aviso.Linha) {
        val vx = (a.x1 - a.x0).toFloat()
        val vy = (a.y1 - a.y0).toFloat()
        val comp = sqrt(vx * vx + vy * vy)
        val ux = vx / comp
        val uy = vy / comp
        val meia = a.largura / 2f
        val x0 = minOf(a.x0, a.x1) - a.largura
        val y0 = minOf(a.y0, a.y1) - a.largura
        val x1 = maxOf(a.x0, a.x1) + a.largura
        val y1 = maxOf(a.y0, a.y1) + a.largura
        for (yy in y0..y1) {
            for (xx in x0..x1) {
                val px = xx + 0.5f - a.x0
                val py = yy + 0.5f - a.y0
                val t = px * ux + py * uy
                val d = -px * uy + py * ux
                if (t < 0f || t > comp || kotlin.math.abs(d) > meia) continue
                val borda = kotlin.math.abs(d) > meia - 1f || t < 1f || t > comp - 1f
                val cor = when {
                    borda -> VERMELHO_VIVO
                    t < comp * a.carga -> Cor.comAlfa(VERMELHO, 120)
                    else -> Cor.comAlfa(VERMELHO, 60)
                }
                p.ponto(xx, yy, cor)
            }
        }
    }

    /** Anel tracejado dourado no chão, embaixo do alvo, e uma setinha em cima. */
    private fun anelDoAlvo(p: Pincel, x: Int, y: Int) {
        anel(p, x, y, 12, 4, Paleta.PRETO, tracejado = true)
        anel(p, x, y - 1, 12, 4, Paleta.DESTAQUE, tracejado = true)
    }

    /** Rastro da espada: um crescente branco na frente do herói. */
    private fun golpe(p: Pincel, cx: Int, cy: Int) {
        val externo = 16f
        val interno = 11f
        for (yy in cy - 17..cy + 17) {
            for (xx in cx - 4..cx + 17) {
                val dx = xx + 0.5f - cx
                val dy = yy + 0.5f - cy
                val r = sqrt(dx * dx + dy * dy)
                val ang = atan2(dy, dx) * 57.29578f // 0 = frente, positivo = para baixo
                if (ang < -80f || ang > 55f) continue
                // O crescente é mais grosso no meio do arco e some nas pontas.
                val t = (ang + 80f) / 135f
                val grossura = (externo - interno) * sin(t * kotlin.math.PI.toFloat())
                if (r > externo || r < externo - grossura) continue
                val perto = (externo - r) / grossura.coerceAtLeast(0.01f)
                val cor = when {
                    perto < 0.35f -> Paleta.BRANCO
                    perto < 0.7f -> Cor.comAlfa(Cor.rgb(0xFFF4B8), 220)
                    else -> Cor.comAlfa(Cor.rgb(0xF8CC40), 150)
                }
                if (t < 0.25f && limiarBayer(xx, yy) > t * 4f) continue
                p.ponto(xx, yy, cor)
            }
        }
        // Faísca do acerto, na ponta do golpe.
        val fx = cx + 14
        val fy = cy + 2
        for (i in -3..3) {
            val forte = kotlin.math.abs(i) < 2
            p.ponto(fx + i, fy, if (forte) Paleta.BRANCO else Paleta.DESTAQUE)
            p.ponto(fx, fy + i, if (forte) Paleta.BRANCO else Paleta.DESTAQUE)
        }
        p.ponto(fx - 2, fy - 2, Paleta.DESTAQUE)
        p.ponto(fx + 2, fy + 2, Paleta.DESTAQUE)
        p.ponto(fx + 2, fy - 2, Paleta.DESTAQUE)
        p.ponto(fx - 2, fy + 2, Paleta.DESTAQUE)
    }

    private fun bolaDeFogo(p: Pincel, b: Projetil) {
        val n = sqrt(b.dx * b.dx + b.dy * b.dy)
        val ux = b.dx / n
        val uy = b.dy / n
        // Rastro atrás da bola.
        val rastro = listOf(4f to 2.6f, 7f to 2.1f, 10f to 1.6f, 13f to 1.1f)
        for ((i, par) in rastro.withIndex()) {
            val (dist, raio) = par
            val cor = if (i < 2) Cor.comAlfa(Cor.rgb(0xFF8A20), 200 - i * 40) else Cor.comAlfa(Cor.rgb(0xD8341C), 150 - i * 30)
            p.elipseCheia((b.x - ux * dist).roundToInt(), (b.y - uy * dist).roundToInt(), raio.roundToInt(), raio.roundToInt(), cor)
        }
        val x = b.x.roundToInt()
        val y = b.y.roundToInt()
        p.circuloCheio(x, y, 5, Cor.comAlfa(Cor.rgb(0xFF6A1E), 70))
        p.circuloCheio(x, y, 3, Cor.rgb(0xF2541C))
        p.circuloCheio(x, y, 2, Cor.rgb(0xFF9A2A))
        p.retangulo(x - 1, y - 1, 2, 2, Cor.rgb(0xFFF2A8))
        p.ponto(x - 1, y - 1, Paleta.BRANCO)
        // Faíscas soltas.
        p.ponto((b.x - ux * 9 + uy * 4).roundToInt(), (b.y - uy * 9 - ux * 4).roundToInt(), Cor.rgb(0xFFD040))
        p.ponto((b.x - ux * 12 - uy * 3).roundToInt(), (b.y - uy * 12 + ux * 3).roundToInt(), Cor.rgb(0xFF8A20))
    }

    private fun barraDeVida(p: Pincel, m: MonstroNaArena, alvo: Boolean) {
        val largura = 18
        val x = m.x - largura / 2
        val y = m.y - m.pesNoSpriteY - 5
        p.retangulo(x - 1, y - 1, largura + 2, 5, Paleta.PRETO)
        p.retangulo(x, y, largura, 3, Paleta.BARRA_VAZIA)
        val cheio = if (m.vidaMax <= 0) 0 else (largura * m.vida.coerceIn(0, m.vidaMax)) / m.vidaMax
        p.retangulo(x, y, cheio, 2, Paleta.VIDA_INIMIGO)
        p.linhaH(x, y + 2, cheio, Paleta.VIDA_INIMIGO_ESCURA)
        if (alvo) {
            val seta = Interface.SETA_BAIXO
            p.sprite(seta, m.x - seta.largura / 2, y - seta.altura - 2)
        }
    }

    private fun numero(p: Pincel, d: NumeroDeDano) {
        val f = Fontes.normal
        val x = d.x - f.largura(d.texto) / 2
        val y = d.y - f.topoMaiuscula
        Componentes.textoComContorno(p, d.texto, x, y, if (d.critico) Paleta.DESTAQUE else Paleta.BRANCO)
    }

    // ---- Relógio ------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val r = ap.largura / 2
        val cx = ap.centroX
        val cy = ap.centroY
        // A ação fica um pouco acima do meio: os botões ocupam a parte de baixo do círculo.
        arena(p, 0, 0, ap.largura, ap.altura, telaX = cx, telaY = ap.altura * 44 / 100)

        // Vida (esquerda) e magia (direita) na borda da tela, enchendo de baixo para cima.
        val rExt = r - 3
        val rInt = r - 5
        fun fracao(valor: Int, maximo: Int) = if (maximo <= 0) 0f else (valor.toFloat() / maximo).coerceIn(0f, 1f)
        Componentes.arco(p, cx, cy, rInt, rExt, 160f, 250f, fracao(ficha.vida, ficha.vidaMax), Paleta.VIDA, Paleta.VIDA_ESCURA)
        Componentes.arco(p, cx, cy, rInt, rExt, 20f, -70f, fracao(ficha.magia, ficha.magiaMax), Paleta.MAGIA, Paleta.MAGIA_ESCURA)

        // Nome do alvo no alto.
        val fonte = Fontes.normal
        val nivel = "NV${alvo.nivel}"
        val larguraNome = fonte.largura(alvo.nome) + 4 + Fontes.mini.largura(nivel)
        val larguraTitulo = larguraNome + 12
        val yTitulo = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(larguraTitulo / 2 + 3) + 1
        Interface.janela(p, cx - larguraTitulo / 2, yTitulo, larguraTitulo, 14)
        val xNome = cx - larguraNome / 2
        p.texto(alvo.nome, xNome, yTitulo + 1, Paleta.TEXTO)
        p.texto(nivel, xNome + fonte.largura(alvo.nome) + 4, yTitulo + 5, Paleta.DESTAQUE, Fontes.mini)

        // Botões no arco de baixo: a simples e a forte à esquerda, a esquiva no meio, a ult (com
        // a barra de energia na borda) e a da armadura à direita. A poção, pequena, sobe para a
        // ponta de baixo da barra de vida, que ela enche. Sem armadura no peito, a poção fica no
        // lugar do botão da armadura.
        val raioDoArco = r * 78 / 100
        val raioBotao = (r * 0.165f).roundToInt()
        fun posicao(angulo: Float, raio: Int = raioDoArco): Pair<Int, Int> {
            val a = angulo * 0.017453292f
            return (cx + cos(a) * raio).roundToInt() to (cy + sin(a) * raio).roundToInt()
        }
        for ((ang, h) in listOf(150f to simples, 120f to forte)) {
            val (bx, by) = posicao(ang)
            Interface.botaoRedondo(p, bx, by, raioBotao, h.icone, h.fracao, h.segundos)
        }
        val (ex, ey) = posicao(90f)
        Interface.botaoRedondo(p, ex, ey, raioBotao + 2, esquiva.icone, esquiva.fracao, esquiva.segundos, destaque = true)
        val (ux, uy) = posicao(60f)
        Interface.botaoDaUlt(p, ux, uy, raioBotao + 1, ult.icone, ult.energia)
        val a = armadura
        if (a != null) {
            val (ax, ay) = posicao(30f)
            Interface.botaoRedondo(p, ax, ay, raioBotao, a.icone, a.fracao, a.segundos)
        }
        val (px, py) = if (a != null) posicao(176f, r * 74 / 100) else posicao(30f)
        Interface.botaoRedondo(p, px, py, raioBotao - 3, Interface.POCAO, contador = pocoes)
    }

    // ---- Celular ------------------------------------------------------------------------

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val baseY = ap.altura - ap.margemBase
        // Na luta, a arena fica mais alta que a cena das outras telas: o painel só tem a ficha,
        // uma dica e os controles. A cena nunca passa da altura do chão da arena.
        val alturaCena = minOf(baseY - topo - PAINEL_DA_ARENA, cena.chao.chao.altura)
        p.retangulo(0, 0, w, topo, Paleta.PRETO)
        arena(p, 0, topo, w, alturaCena, telaX = w / 2, telaY = alturaCena / 2)

        // Alvo no canto de cima, quantos inimigos há na luta e a pausa.
        val fonte = Fontes.normal
        val larguraAlvo = 92
        Interface.janela(p, 5, topo + 5, larguraAlvo, 23)
        p.texto(alvo.nome, 10, topo + 7, Paleta.TEXTO)
        p.texto("Nv ${alvo.nivel}", 10 + fonte.largura(alvo.nome) + 4, topo + 7, Paleta.DESTAQUE)
        Interface.barra(p, 10, topo + 19, larguraAlvo - 10, alvo.vida, alvo.vidaMax, Paleta.VIDA_INIMIGO, Paleta.VIDA_INIMIGO_ESCURA)
        val m = Fontes.mini
        val restantes = "${cena.monstros.size} INIMIGOS"
        // Uma faixa escura embaixo do texto pequeno, para ele não se perder no chão.
        p.retangulo(6, topo + 30, m.largura(restantes) + 6, m.altura + 4, Cor.comAlfa(Paleta.PRETO, 160))
        p.texto(restantes, 9, topo + 32, Paleta.TEXTO, m)
        Interface.botaoRedondo(p, w - 15, topo + 15, 9, Interface.PAUSA)

        // Painel de baixo: a ficha do herói e a dica.
        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val y = yPainel + 5
        Interface.janela(p, 6, y, w - 12, 31)
        p.texto(ficha.nome, 12, y + 3, Paleta.TEXTO)
        p.texto("Nv ${ficha.nivel}", 12 + fonte.largura(ficha.nome) + 5, y + 3, Paleta.DESTAQUE)
        p.texto(classe, w - 12 - fonte.largura(classe), y + 3, Paleta.TEXTO_APAGADO)
        val yBarras = y + 19
        val usado = Componentes.medidor(p, 12, yBarras, "HP", 56, ficha.vida, ficha.vidaMax, Paleta.VIDA, Paleta.VIDA_ESCURA)
        Componentes.medidor(p, 12 + usado + 10, yBarras, "MP", 44, ficha.magia, ficha.magiaMax, Paleta.MAGIA, Paleta.MAGIA_ESCURA)
        // A dica fica à esquerda, para não bater na ult, que sobe no alto do arco dos botões.
        p.texto("Toque num monstro para atacar", 12, y + 36, Paleta.TEXTO_APAGADO)

        // Controles no pé da tela, onde os polegares ficam. À direita, a esquiva grande e, em
        // volta dela, a simples, a forte e a ult, maior, no alto do arco, com a barra de energia
        // na borda. A da armadura fica embaixo, e a poção, que é o que desce mais, perto do
        // direcional.
        val ex = w - 38
        val ey = baseY - 3 - 53
        Interface.botaoRedondo(p, ex, ey, 20, esquiva.icone, esquiva.fracao, esquiva.segundos, destaque = true)
        fun emVolta(angulo: Float, distancia: Int): Pair<Int, Int> {
            val a = angulo * 0.017453292f
            return (ex + cos(a) * distancia).roundToInt() to (ey + sin(a) * distancia).roundToInt()
        }
        for ((ang, h) in listOf(180f to simples, 228f to forte)) {
            val (bx, by) = emVolta(ang, 45)
            Interface.botaoRedondo(p, bx, by, 16, h.icone, h.fracao, h.segundos)
        }
        val (ux, uy) = emVolta(278f, 47)
        Interface.botaoDaUlt(p, ux, uy, 18, ult.icone, ult.energia)
        armadura?.let { a ->
            val (ax, ay) = emVolta(132f, 48)
            Interface.botaoRedondo(p, ax, ay, 16, a.icone, a.fracao, a.segundos)
        }
        Interface.botaoRedondo(p, ex - 78, ey + 36, 11, Interface.POCAO, contador = pocoes)
        p.texto("ESQUIVA", ex - m.largura("ESQUIVA") / 2, ey + 24, Paleta.TEXTO_APAGADO, m)

        // À esquerda, o direcional para andar, na altura da esquiva.
        direcional(p, 50, ey - 8)
    }

    /** Direcional virtual: uma base redonda e o botão do polegar puxado para a direita. */
    private fun direcional(p: Pincel, cx: Int, cy: Int) {
        val r = 32
        p.circuloCheio(cx, cy, r + 1, Paleta.PRETO)
        p.circuloCheio(cx, cy, r, Paleta.JANELA_BORDA_INTERNA)
        p.circuloCheio(cx, cy, r - 2, Paleta.JANELA_FUNDO_CLARO)
        p.circuloCheio(cx, cy, r - 12, Cor.misturar(Paleta.JANELA_FUNDO_CLARO, Paleta.JANELA_FUNDO, 0.5f))
        // Setas nos quatro lados.
        for (i in 0 until 3) {
            p.linhaH(cx - i, cy - r + 5 + i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaH(cx - i, cy + r - 5 - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaV(cx - r + 5 + i, cy - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaV(cx + r - 5 - i, cy - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
        }
        val kx = cx + 9
        val ky = cy - 3
        p.circuloCheio(kx, ky + 1, 13, Paleta.PRETO)
        p.circuloCheio(kx, ky, 12, Paleta.JANELA_BORDA)
        p.circuloCheio(kx, ky, 11, Cor.misturar(Paleta.JANELA_BORDA, Paleta.TEXTO_APAGADO, 0.45f))
        p.circuloCheio(kx - 2, ky - 2, 6, Cor.misturar(Paleta.JANELA_BORDA, Paleta.BRANCO, 0.4f))
    }
}
