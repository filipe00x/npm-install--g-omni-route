package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Paridade
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.limiar
import io.github.filipe00x.rpg.telas.Cinema.sorte
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** O que uma luta vencida deu ao herói, para a [TelaDaVitoria] contar. */
class Resultado(
    /** O nível e quanto da barra de experiência estava cheio (de 0 a 1), antes e depois da luta. */
    val nivel: Int,
    val barra: Float,
    val nivelFinal: Int,
    val barraFinal: Float,
    val experiencia: Int,
    /** O ouro ganho na luta e o total que o herói tem agora. */
    val ouro: Int,
    val ouroTotal: Int,
    /** O herói já estava no teto de nível: a experiência da luta se perdeu. */
    val noTeto: Boolean = false,
    val perfeitas: Int = 0,
    val maiorGolpe: Int = 0,
    val segundos: Int = 0,
    /** O que mais mudou: o teto de nível, a proficiência, a cura da Akari. */
    val avisos: List<String> = emptyList(),
)

/**
 * O fim de uma luta vencida. As letras caem uma por uma, o herói salta, a barra de experiência enche com o número
 * subindo e as moedas voam para o ouro. Cada nível novo é um estouro: uma coluna de luz cai no herói e o letreiro
 * vira o nível. As [cores] são as da classe dele, do escuro ao claro.
 */
class TelaDaVitoria(private val ap: Aparelho, heroi: Sprite, private val cores: IntArray, private val r: Resultado) : CenaDeMenu {
    private val w = ap.largura
    private val h = ap.altura
    private val redondo = ap.redondo
    private val cx = ap.centroX

    override val pronta: Float get() = 0.7f
    override val fim: Float get() = maxOf(ENCHE + DURA, NUMEROS + 0.9f) + 0.6f

    // ---- Onde fica cada coisa ------------------------------------------------------------------------------

    private val painelY = if (redondo) 0 else h - ap.margemBase - ALTURA_DO_PAINEL
    private val letras = cortesDasLetras("VITÓRIA!")
    private val nivelNovo = listOf("NÍVEL ${r.nivelFinal}!", "NV ${r.nivelFinal}!").let { textos ->
        textos.firstOrNull { cortesDasLetras(it).second.fator >= letras.second.fator } ?: textos.last()
    }
    private val letrasDoNivel = cortesDasLetras(nivelNovo)

    /** A linha em que o herói pisa e o tamanho dele. */
    private val pes = if (redondo) minOf(letras.first + 2 + HeroiEmCena.altura(1) + 16, h * 53 / 100) else painelY - 10
    private val zoom = if (redondo) 1 else if (pes - ap.margemTopo - 50 >= 150) 3 else 2
    private val letrasY = if (redondo) letras.first else {
        val alto = Cinema.alturaDoLetreiro(letras.second.fator)
        ap.margemTopo + 12 + (pes - HeroiEmCena.altura(zoom) - ap.margemTopo - 12 - alto).coerceAtLeast(0) / 2
    }
    private val placaY = if (redondo) minOf(pes + 45, ap.ultimaLinhaComMeiaLargura(40) - TelaLista.ALTURA_DA_PLACA - 1) else 0

    /** O corte do letreiro [texto] e, no relógio, a primeira linha em que ele cabe no círculo. */
    private fun cortesDasLetras(texto: String): Pair<Int, Cinema.Corte> {
        if (!redondo) return 0 to Cinema.corteQueCabe(texto, w - 24, 4)
        val corte = Cinema.Corte(2, 0)
        val y = h - ap.ultimaLinhaComMeiaLargura(Cinema.larguraDoLetreiro(texto, corte) / 2 + 1)
        return if (y <= h * 13 / 100) maxOf(y, h * 10 / 100) to corte else h * 12 / 100 to Cinema.corteQueCabe(texto, 2 * ap.meiaLarguraNaFaixa(h * 12 / 100, h * 12 / 100 + 14) - 4, 2)
    }

    // ---- As contas -------------------------------------------------------------------------------------------

    private val fundo = Cor.misturar(cores[0], Cor.rgb(0x080A16), 0.72f)
    private val figura = HeroiEmCena(heroi)
    private val luz = figura.contraLuz(cores[4], Cor.misturar(cores[0], Cor.rgb(0x0B0A1E), 0.5f), 0.16f)
    private val ceu = Cinema.Ceu(w, minOf(h, pes + 12 * zoom), cx, pes - 26 * zoom)

    /** A ponta mais alta da arma no desenho do herói, onde a luz pisca. */
    private val ponta: Pair<Int, Int> = run {
        for (y in 0 until heroi.altura) for (x in 0 until 14) if (heroi[x, y] ushr 24 != 0) return@run x to y
        10 to 10
    }

    private val inicio = r.barra
    private val total = r.nivelFinal - r.nivel + r.barraFinal

    /** Quantas barras já se encheram desde o nível [Resultado.nivel], com a fração da de agora. */
    private fun barra(t: Float): Float = inicio + (total - inicio) * suave(fase(t, ENCHE, ENCHE + DURA))

    /** A hora em que a barra completa cada nível novo. */
    private val subidas: List<Float> = (1..(r.nivelFinal - r.nivel)).map { n ->
        val q = ((n - inicio) / (total - inicio)).coerceIn(0f, 1f)
        ENCHE + DURA * (1f - (1f - q).pow(1f / 3f))
    }
    private val ultima: Float = subidas.lastOrNull() ?: Float.MAX_VALUE

    /** O que passa no pé do relógio, uma página de cada vez. */
    private val linhasLivres = if (redondo) ((placaY - (pes + 29)) / 8).coerceIn(0, 2) else 0
    private val paginas: List<List<String>> = if (!redondo) emptyList() else {
        val m = Fontes.mini
        val y = if (linhasLivres > 0) pes + 31 else pes + 21
        val largura = 2 * ap.meiaLarguraNaFaixa(y, y + 14) - 16
        val textos = r.avisos + "${r.perfeitas} esquivas perfeitas" + "Maior golpe: ${Paridade.milhar(r.maiorGolpe)}" + "Tempo: ${r.segundos} s"
        textos.flatMap { m.quebrar(it.uppercase(), largura).chunked(maxOf(1, linhasLivres)) }
    }

    override fun problemas(lista: TelaLista): List<String> = buildList {
        if (redondo) {
            val y = if (linhasLivres > 0) pes + 31 else pes + 21
            val largura = 2 * ap.meiaLarguraNaFaixa(y, y + 14) - 14
            for (l in paginas.flatten()) if (Fontes.mini.largura(l) > largura) add("\"$l\" não cabe no pé do relógio")
            if (placaY < pes + 29) add("A placa cobre o ouro")
        } else {
            val linhas = r.avisos.flatMap { Fontes.normal.quebrar(it, w - 28) }
            if (linhas.size > LINHAS_DE_AVISOS) add("Os avisos ocupam ${linhas.size} linhas")
            if (letrasY + Cinema.alturaDoLetreiro(letras.second.fator) > pes - HeroiEmCena.altura(zoom) + 8 * zoom) add("As letras cobrem o herói")
        }
    }

    // ---- O quadro ------------------------------------------------------------------------------------------

    override fun desenhar(p: Pincel, lista: TelaLista, t: Float) {
        val sobe = subidas.lastOrNull { it <= t }
        val (tx, ty) = tranco(t)
        ceu.pintar(p, t, cores, brilho = 0.82f + (if (sobe == null) 0f else 0.5f * (1f - fase(t, sobe, sobe + 0.6f))), forcaDosRaios = 1.1f)
        // O fundo do morro não treme: assim não sobra uma beira vazia quando o chão se desloca.
        p.retangulo(0, pes + 10 * zoom, w, h - pes - 10 * zoom, fundo)
        p.deslocado(tx, ty) {
            brasas(p, t)
            chao(p)
            heroi(p, t)
        }
        titulo(p, t)
        if (redondo) numerosDoRelogio(p, t) else numerosDoCelular(p, t)
        moedas(p, t)
        opcoes(p, lista, t)
        // A luta termina num clarão.
        Cinema.camada(p, w, h, Paleta.BRANCO, 0.85f * (1f - fase(t, 0f, 0.28f)))
        if (sobe != null) Cinema.camada(p, w, h, cores[4], (if (sobe == ultima) 0.55f else 0.22f) * (1f - fase(t, sobe, sobe + 0.22f)))
    }

    private fun tranco(t: Float): Pair<Int, Int> {
        val a = Cinema.tranco(t, POUSO, 0.22f, 1.6f * zoom)
        val b = Cinema.tranco(t, ultima, 0.4f, 2.6f * zoom)
        return a.first + b.first to a.second + b.second
    }

    /** O morro em que o herói comemora: escuro embaixo, para os números, com a beira acesa. */
    private fun chao(p: Pincel) {
        val grama = Cor.misturar(cores[1], fundo, 0.35f)
        for (x in 0 until w) {
            val u = (x - cx) / (w / 2f)
            val y = pes + (u * u * 9f * zoom).roundToInt() + (if (sorte(x / 2, 7) > 0.62f) 1 else 0)
            p.linhaV(x, y, h - y, fundo)
            p.linhaV(x, y, 2 * zoom, grama)
            p.ponto(x, y, Cor.misturar(cores[3], grama, 0.25f + 0.6f * abs(u)))
            // O capim em volta dos pés.
            if (sorte(x, 9) > 0.55f) p.linhaV(x, y - 1 - (sorte(x, 10) * 2.6f * zoom).toInt(), 2 * zoom, Cor.misturar(cores[2], grama, 0.3f + 0.6f * abs(u)))
            // Mais para baixo, o chão some no escuro.
            for (dy in 0 until 14 * zoom) if (dy / (14f * zoom) < limiar(x, y + dy) && dy > 2 * zoom) p.ponto(x, y + dy, Cor.misturar(fundo, cores[1], 0.22f))
        }
    }

    private fun heroi(p: Pincel, t: Float) {
        // Salta quando a luta acaba, e de novo, mais alto, quando sobe de nível.
        fun salto(inicio: Float, dura: Float, alto: Float): Float {
            val k = (t - inicio) / dura
            return if (k <= 0f || k >= 1f) 0f else 4f * k * (1f - k) * alto
        }
        val pulo = salto(0.18f, POUSO - 0.18f, 13f) + (if (ultima < 90f) salto(ultima + 0.06f, 0.5f, 17f) else 0f)
        val noAr = (pulo / 13f).coerceIn(0f, 1f)
        val raio = ((13 - 5 * noAr) * zoom).toInt()
        p.elipseCheia(cx, pes, raio, 2 * zoom, Cor.comAlfa(Paleta.PRETO, 120))
        val sobe = subidas.lastOrNull { it <= t }
        val desde = if (sobe == null) 9f else t - sobe
        val grande = sobe == ultima
        if (desde < 1.1f) {
            Cinema.onda(p, desde, 0f, 0.6f, cx, pes, (if (grande) w * 0.55f else 26f * zoom), 0.3f, 3f * zoom, cores[4])
            if (grande) {
                Cinema.onda(p, desde, 0.12f, 0.7f, cx, pes, w * 0.42f, 0.3f, 2f * zoom, cores[3])
                val abre = suave(fase(desde, 0f, 0.12f)) * (1f - fase(desde, 0.35f, 1.05f))
                Cinema.coluna(p, cx, 0, pes + 2 * zoom, 19f * zoom * abre, t, cores, 0.8f * (1f - fase(desde, 0.5f, 1.05f)))
            }
        }
        val branco = (1f - fase(desde, 0.02f, if (grande) 0.5f else 0.25f)).coerceIn(0f, 1f)
        val y = pes - (pulo * zoom).roundToInt()
        figura.desenhar(p, cx, y, zoom, t, vento = 0.7f + 0.5f * noAr, respira = pulo == 0f, desenho = luz) {
            if (desde < 0.6f) Cor.misturar(it, Paleta.BRANCO, branco) else it
        }
        // A luz corre pela arma e pisca na ponta.
        val brilha = (t - 0.75f).mod(3.6f)
        if (t > 0.75f && brilha < 0.45f && pulo == 0f) {
            val k = sin(brilha / 0.45f * Cinema.VOLTA / 2f)
            Cinema.estrela(p, cx + (ponta.first - HeroiEmCena.MEIO) * zoom + zoom / 2, y - (HeroiEmCena.altura(zoom)) + (ponta.second + 2) * zoom, (1 + 5 * k).toInt() * zoom, cores[4])
        }
        // A poeira do pouso.
        val poeira = t - POUSO
        if (poeira in 0f..0.45f) for (lado in listOf(-1, 1)) for (i in 0 until 4) {
            val k = poeira / 0.45f
            val px = cx + lado * ((9 + i * 3) + 12f * suave(k) * (0.5f + 0.5f * sorte(i, 3))) * zoom
            val py = pes - 5f * k * zoom * sorte(i, 4)
            p.circuloCheio(px.roundToInt(), py.roundToInt(), ((2f - 1.6f * k) * zoom).roundToInt(), Cor.comAlfa(Cor.misturar(cores[3], Paleta.BRANCO, 0.4f), (150 * (1f - k)).toInt()))
        }
        // O nível novo solta estrelas que sobem.
        if (grande && desde < 1.6f) for (i in 0 until 12) {
            val k = desde / (0.8f + 0.7f * sorte(i, 21))
            if (k >= 1f) continue
            val px = cx + (sorte(i, 22) - 0.5f) * 44f * zoom
            Cinema.estrela(p, px.roundToInt(), (pes - (4f + 58f * suave(k)) * zoom).roundToInt(), if (k < 0.5f) zoom + 1 else zoom, Cor.comAlfa(cores[4], (240 * (1f - k)).toInt()))
        }
    }

    /** As brasas douradas que sobem atrás do herói. */
    private fun brasas(p: Pincel, t: Float) {
        for (i in 0 until if (redondo) 18 else 40) {
            val vida = 2.2f + 2.4f * sorte(i, 31)
            val k = (t / vida + sorte(i, 32)).let { it - floor(it) }
            val x = sorte(i, 33) * w + sin(t * 1.6f + i * 2f) * 4f * zoom
            val y = pes + 4 - k * (pes + 10)
            val some = minOf(k * 6f, (1f - k) * 2f).coerceIn(0f, 1f)
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(cores[if (i % 3 == 0) 4 else 3], (230 * some).toInt()))
            if (zoom > 1 || i % 4 == 0) p.ponto(x.roundToInt(), y.roundToInt() + 1, Cor.comAlfa(cores[2], (140 * some).toInt()))
        }
    }

    // ---- As letras -------------------------------------------------------------------------------------------------

    private fun titulo(p: Pincel, t: Float) {
        val novo = t - ultima - 0.05f
        if (novo < 0f) {
            val d = t - 0.12f
            Cinema.letreiroQueCai(p, "VITÓRIA!", cx, letrasY, letras.second, OURO, d, brilho = brilho(d - 0.6f), alto = 30f)
            return
        }
        // O letreiro vira o nível: bate grande e assenta.
        val chega = fase(novo, 0f, 0.1f)
        val corte = letrasDoNivel.second
        val agora = if (chega < 1f) Cinema.Corte(corte.fator + 1, 0) else corte
        val (tx, ty) = Cinema.tranco(novo, 0.09f, 0.25f, 2f * zoom)
        val y = (if (redondo) letrasDoNivel.first else letrasY) - (Cinema.alturaDoLetreiro(agora.fator) - Cinema.alturaDoLetreiro(corte.fator)) / 2
        p.deslocado(tx, ty) { Cinema.letreiro(p, nivelNovo, cx, y, agora, cores, brilho(novo - 0.3f), 0.5f + 0.5f * chega) }
        Cinema.faiscas(p, novo - 0.06f, cx, y + Cinema.alturaDoLetreiro(corte.fator) / 2, if (redondo) 18 else 34, w * 0.42f, cores, semente = r.nivelFinal, peso = 70f)
    }

    private fun brilho(t: Float): Float = if (t < 0f) 0f else fase(t.mod(3.4f), 0f, 0.65f)

    // ---- Os números --------------------------------------------------------------------------------------------------

    /** O número [n] contado do zero, na hora dele. */
    private fun conta(n: Int, t: Float, inicio: Float, dura: Float) = Paridade.milhar((n * suave(fase(t, inicio, inicio + dura))).roundToInt())

    /** A barra de experiência: enche, estoura em cada nível e recomeça. */
    private fun barraDeExperiencia(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, t: Float) {
        val q = barra(t)
        val cheia = if (r.noTeto) 1f else if (t >= ENCHE + DURA) r.barraFinal else q - floor(q)
        p.retangulo(x - 1, y - 1, largura + 2, altura + 2, Paleta.PRETO)
        p.moldura(x - 2, y - 2, largura + 4, altura + 4, Cor.misturar(cores[2], Paleta.PRETO, 0.25f))
        val n = (largura * cheia).roundToInt()
        val antes = if (t < ENCHE + DURA && q < 1f) (largura * inicio).roundToInt() else 0
        for (dx in 0 until n) for (dy in 0 until altura) {
            val brilho = abs((dx + dy - t * 60f).mod(largura + 40f) - 6f) < 3f
            val base = if (dy == 0) cores[4] else if (dy == altura - 1) cores[2] else cores[3]
            // O que esta luta encheu brilha mais do que já estava na barra.
            p.ponto(x + dx, y + dy, if (brilho) Paleta.BRANCO else if (dx < antes) Cor.misturar(base, cores[1], 0.45f) else base)
        }
        // A ponta da barra é uma faísca enquanto ela enche.
        if (!r.noTeto && t > ENCHE && t < ENCHE + DURA && n > 0) {
            Cinema.brilho(p, (x + n).toFloat(), y + altura / 2f, 6f * (if (redondo) 1f else 1.6f), cores[4], 0.9f)
            for (i in 0 until 3) p.ponto(x + n + (sorte(i, (t * 30f).toInt()) * 5f).toInt(), y - 2 + (sorte(i + 5, (t * 30f).toInt()) * (altura + 4)).toInt(), Paleta.BRANCO)
        }
        val sobe = subidas.lastOrNull { it <= t }
        if (sobe != null && t - sobe < 0.3f) p.retangulo(x, y, largura, altura, Cor.comAlfa(Paleta.BRANCO, (255 * (1f - (t - sobe) / 0.3f)).toInt()))
    }

    private fun nivelAgora(t: Float) = if (t >= ENCHE + DURA) r.nivelFinal else r.nivel + floor(barra(t)).toInt().coerceAtMost(r.nivelFinal - r.nivel)

    private fun corDoNivel(t: Float): Int {
        val sobe = subidas.lastOrNull { it <= t } ?: return Paleta.TEXTO
        return Cor.misturar(Paleta.BRANCO, cores[4], fase(t, sobe, sobe + 0.5f))
    }

    private fun numerosDoRelogio(p: Pincel, t: Float) {
        val m = Fontes.mini
        val meia = minOf(42, ap.meiaLarguraNaFaixa(pes + 6, pes + 19) - 8)
        val y = pes + 6
        p.texto("NV ${nivelAgora(t)}", cx - meia, y, corDoNivel(t), m, Paleta.PRETO)
        val xp = if (r.noTeto) "NO TETO" else "+${conta(r.experiencia, t, ENCHE, DURA)} XP"
        p.texto(xp, cx + meia - m.largura(xp), y, if (r.noTeto) Paleta.VIDA_INIMIGO else cores[4], m, Paleta.PRETO)
        barraDeExperiencia(p, cx - meia, y + 9, 2 * meia, 4, t)
        // O ouro; embaixo dele (ou no lugar dele, no relógio pequeno), os avisos, um de cada vez.
        val tempo = t - NUMEROS - 1.3f
        val pagina = if (tempo < 0f) -1 else (tempo / PAGINA).toInt() % (paginas.size + (if (linhasLivres > 0) 0 else 1))
        if (linhasLivres > 0 || pagina < 0 || pagina >= paginas.size) ouroNoMeio(p, t, pes + 19)
        val linhas = paginas.getOrNull(pagina) ?: return
        val k = (tempo.mod(PAGINA))
        val alfa = (minOf(k, PAGINA - k) / 0.2f).coerceIn(0f, 1f)
        val y0 = if (linhasLivres > 0) pes + 31 + (if (linhas.size < linhasLivres) 3 else 0) else pes + 22
        for ((i, l) in linhas.withIndex()) p.textoCentro(l, cx, y0 + i * 8, Cor.comAlfa(Paleta.TEXTO, (255 * alfa).toInt()), m)
    }

    private fun ouroNoMeio(p: Pincel, t: Float, y: Int) {
        val f = Fontes.normal
        val texto = "+" + conta(r.ouro, t, NUMEROS, 0.7f)
        val x = cx - (Interface.MOEDA.largura + 3 + f.largura(texto)) / 2
        val pulo = if (t in NUMEROS..(NUMEROS + 0.7f) && (t * 16f).toInt() % 2 == 0) 1 else 0
        p.sprite(Interface.MOEDA, x, y + 2 - pulo)
        p.texto(texto, x + Interface.MOEDA.largura + 3, y, Paleta.DESTAQUE, f, Paleta.PRETO)
    }

    private fun numerosDoCelular(p: Pincel, t: Float) {
        val f = Fontes.normal
        val m = Fontes.mini
        val y = painelY
        p.texto("Nível ${nivelAgora(t)}", 14, y + 4, corDoNivel(t), f, Paleta.PRETO)
        val xp = if (r.noTeto) "No teto de nível" else "+${conta(r.experiencia, t, ENCHE, DURA)} XP"
        p.texto(xp, w - 14 - f.largura(xp), y + 4, if (r.noTeto) Paleta.VIDA_INIMIGO else cores[4], f, Paleta.PRETO)
        barraDeExperiencia(p, 14, y + 18, w - 28, 7, t)
        // O ouro.
        val ouro = "+${conta(r.ouro, t, NUMEROS, 0.7f)} de ouro"
        p.sprite(Interface.MOEDA, 14, y + 34 - (if (t in NUMEROS..(NUMEROS + 0.7f) && (t * 16f).toInt() % 2 == 0) 1 else 0))
        p.texto(ouro, 14 + Interface.MOEDA.largura + 4, y + 32, Paleta.DESTAQUE, f, Paleta.PRETO)
        val total = Paridade.milhar(r.ouroTotal)
        p.texto(total, w - 14 - f.largura(total), y + 32, Paleta.TEXTO_APAGADO, f, Paleta.PRETO)
        // As três medalhas da luta caem uma depois da outra.
        val largura = (w - 28 - 8) / 3
        val medalhas = listOf("${r.perfeitas}" to "PERFEITAS", Paridade.milhar(r.maiorGolpe) to "MAIOR GOLPE", "${r.segundos} s" to "TEMPO")
        for ((i, par) in medalhas.withIndex()) {
            val k = fase(t, NUMEROS + 0.35f + i * 0.14f, NUMEROS + 0.6f + i * 0.14f)
            if (k <= 0f) continue
            val x = 14 + i * (largura + 4)
            val my = y + 48 - ((1f - Cinema.mola(k)) * 16f).roundToInt()
            Interface.janela(p, x, my, largura, 27)
            p.textoCentro(par.first, x + largura / 2, my + 3, Cor.misturar(Paleta.BRANCO, Paleta.DESTAQUE, k), f)
            p.textoCentro(par.second, x + largura / 2, my + 16, Paleta.TEXTO_APAGADO, m)
        }
        val linhas = r.avisos.flatMap { f.quebrar(it, w - 28) }.take(LINHAS_DE_AVISOS)
        for ((i, l) in linhas.withIndex()) {
            val k = fase(t, NUMEROS + 0.8f + i * 0.12f, NUMEROS + 1.05f + i * 0.12f)
            if (k > 0f) p.texto(l, 14 + ((1f - suave(k)) * 14f).toInt(), y + 82 + i * 11, Cor.comAlfa(Paleta.TEXTO, (255 * k).toInt()), f)
        }
    }

    /** As moedas que saltam do chão e caem no ouro. */
    private fun moedas(p: Pincel, t: Float) {
        if (r.ouro <= 0) return
        val quantas = if (redondo) 6 else 10
        val xFim = if (redondo) cx - 14 else 18
        val yFim = if (redondo) pes + 24 else painelY + 37
        for (i in 0 until quantas) {
            val k = fase(t, NUMEROS - 0.25f + i * 0.06f, NUMEROS + 0.3f + i * 0.06f)
            if (k <= 0f || k >= 1f) continue
            val x0 = cx + (sorte(i, 51) - 0.5f) * 46f * zoom
            val alto = (20f + 22f * sorte(i, 52)) * zoom
            val x = x0 + (xFim - x0) * k
            val y = pes + (yFim - pes) * k - 4f * k * (1f - k) * alto
            // A moeda gira: vista de lado, ela é um risco.
            val lado = sin(t * 22f + i)
            if (abs(lado) < 0.35f) {
                p.linhaV(x.roundToInt(), y.roundToInt() - 3, 7, Paleta.DESTAQUE)
            } else {
                p.sprite(Interface.MOEDA, x.roundToInt() - Interface.MOEDA.largura / 2, y.roundToInt() - Interface.MOEDA.altura / 2)
            }
        }
    }

    // ---- A opção de continuar ---------------------------------------------------------------------------------------------

    private fun opcoes(p: Pincel, lista: TelaLista, t: Float) {
        val k = suave(fase(t, 0.45f, pronta))
        if (k <= 0f) return
        if (redondo) {
            lista.placa(p, ap, placaY, abre = k)
        } else {
            val y = h - ap.margemBase - 8 - 24
            val rotulo = lista.escolhido?.texto ?: return
            val yb = y + ((1f - k) * (h - y)).toInt()
            Interface.botao(p, 30, yb, w - 60, 24, rotulo, Interface.SETA_DIREITA, selecionado = true)
            p.alvo(30, yb, w - 60, 24, Toque.Confirmar)
        }
        if (t < pronta) p.alvos?.clear()
    }

    companion object {
        /** As batidas da cena, em segundos: o pouso do salto, a barra que enche e os números. */
        private const val POUSO = 0.62f
        private const val ENCHE = 0.75f
        private const val DURA = 1.35f
        private const val NUMEROS = 1.35f

        /** Quanto cada aviso fica no pé do relógio. */
        private const val PAGINA = 2.3f

        /** Quantas linhas de avisos cabem no celular. */
        private const val LINHAS_DE_AVISOS = 5

        /** A altura dos números, dos avisos e do botão no celular. */
        private const val ALTURA_DO_PAINEL = 178

        private fun tons(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }
        private val OURO = tons(0x3A1A10, 0x8A4A14, 0xE09A1E, 0xFFD65A, 0xFFF6D0)
    }
}
