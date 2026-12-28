package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.BauDoPiaro
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.contornar
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.jogo.Classes
import io.github.filipe00x.rpg.telas.Cinema.VOLTA
import io.github.filipe00x.rpg.telas.Cinema.acelera
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.limiar
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.mola
import io.github.filipe00x.rpg.telas.Cinema.sorte
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O desenho da cena do [Despertar]: o baú do Piaro no escuro, o sol de armas em volta do herói, a lenda de cada
 * classe e a pancada de luz de quem escolhe. No relógio, as pontas das armas seguem a borda da tela e giram com a
 * coroa; no celular, o anel fica no alto e o texto da classe, embaixo.
 *
 * Os desenhos pesados (as lendas, as armas com contorno, o céu) são feitos uma vez e guardados aqui: o jogo cria
 * uma tela destas quando a cena começa e a usa até o fim.
 */
class TelaDoDespertar(val ap: Aparelho, val cena: Despertar) {
    private val w = ap.largura
    private val h = ap.altura
    private val redondo = ap.redondo
    private val cx = ap.centroX

    // ---- As medidas ----------------------------------------------------------------------------------------

    /** Celular baixo: tudo um pouco menor, para o texto caber. */
    private val apertado = !redondo && h - ap.margemTopo - ap.margemBase < 430

    /** O que sobra num celular comprido, além dos 430 pixels em que a cena cabe. */
    private val sobra = maxOf(0, h - ap.margemTopo - ap.margemBase - 430)

    /** Quantas vezes a lenda é ampliada. */
    private val zoom = if (redondo || apertado) 2 else 3

    /** O raio das pontas das armas no anel. */
    private val raio = when {
        redondo -> w / 2f - 1f
        apertado -> 84f
        else -> w / 2f - 2f
    }
    private val anelY = if (redondo) ap.centroY else ap.margemTopo + (if (apertado) 16 else 34 + sobra / 8) + raio.roundToInt()

    /** Quanto a câmera do celular desce no despertar, quando a janela sai e sobra tela embaixo. */
    private val mergulho = if (redondo) 0 else minOf(78, h / 7)

    /** O alto e os pés da lenda. */
    private val topo = if (redondo) (6 - (160 - w) * 0.29f).roundToInt() else anelY - 27 * zoom
    private val pes = topo + (Heroi.ALTURA - 2) * zoom

    /** O alto das letras do nome da classe. */
    private val nomeY = if (redondo) (w * 0.75f - 25f).roundToInt() else pes + 16
    private val larguraDoNome = if (redondo) 2 * ap.meiaLarguraNaFaixa(nomeY, nomeY + 14) - 6 else w - 14
    private val cortes = cena.lendas.map { Cinema.corteQueCabe(it.palavra, larguraDoNome, if (redondo) 2 else 3) }

    /** Onde o texto começa, logo abaixo do nome, e até onde ele vai no relógio. */
    private val textoY = nomeY + Cinema.alturaDoLetreiro(if (redondo) 2 else 3) + (if (redondo) 3 else 6)
    private val fimDoTexto = textoY + 3 * PASSO

    // ---- Os desenhos guardados -----------------------------------------------------------------------------

    private val ceu by lazy { Cinema.Ceu(w, h, cx, topo + 24 * zoom, folga = mergulho) }
    private val ceuDoBau by lazy { Cinema.Ceu(w, h, cx, bocaDoBau) }

    private val lendas = HashMap<Int, Sprite>()
    private fun lenda(i: Int, fase: Int = 0): Sprite =
        lendas.getOrPut(i * 2 + fase) { Heroi.grande(cena.aparencia, cena.lendas[i].traje, fase) }

    /** O herói de verdade, com a roupa que veste e a arma [i] do baú na mão. */
    private val herois = HashMap<Int, Sprite>()
    private fun heroi(i: Int): Sprite = herois.getOrPut(i) {
        Heroi.grande(cena.aparencia, ItemDeArma(cena.lendas[i].arma, Tier.T1).empunharEm(cena.equipamento))
    }

    /** O herói sem arma nenhuma: é quem está no meio do anel antes da primeira lenda. */
    private val desarmado: Sprite by lazy {
        val e = cena.equipamento
        Heroi.grande(cena.aparencia, Equipamento(e.cabeca, e.peito, e.pes, e.capa, arma = null))
    }

    /** O contorno de luz de um desenho, 1 pixel maior de cada lado. */
    private val contornos = HashMap<Sprite, Sprite>()
    private fun contorno(s: Sprite): Sprite = contornos.getOrPut(s) {
        val cheio = Imagem(s.largura + 2, s.altura + 2)
        Pincel(cheio).sprite(s, 1, 1)
        val beira = Imagem(s.largura + 2, s.altura + 2)
        for (i in cheio.pixels.indices) beira.pixels[i] = cheio.pixels[i]
        contornar(beira, Paleta.BRANCO)
        for (i in cheio.pixels.indices) if (cheio.pixels[i] != 0) beira.pixels[i] = 0
        Sprite.de(beira)
    }

    /** As armas do anel, com um contorno da cor de cada classe. */
    private val armas: List<Sprite> by lazy {
        cena.lendas.map { l ->
            val s = l.arma.peca.recolorida(Tier.T1.trocas).sprite
            val img = Imagem(s.largura + 2, s.altura + 2)
            Pincel(img).sprite(s, 1, 1)
            contornar(img, l.cores[3])
            Sprite.de(img)
        }
    }

    /** As armas pequenas crescem um pouco no anel, para nenhuma sumir ao lado de uma lança. */
    private fun tamanho(t: TipoDeArma): Float = when (t) {
        TipoDeArma.BESTA, TipoDeArma.ADAGAS -> 1.5f
        TipoDeArma.GRIMORIO -> 1.7f
        TipoDeArma.ESPADA, TipoDeArma.MACHADO, TipoDeArma.CETRO -> 1.2f
        else -> 1f
    } * (if (redondo) 1f else if (apertado) 1.1f else 1.35f)

    /** Para a ponta da arma ficar para fora: o arco e a besta são desenhados virados para a esquerda. */
    private fun deitada(t: TipoDeArma) = t == TipoDeArma.ARCO || t == TipoDeArma.BESTA

    // ---- O quadro ------------------------------------------------------------------------------------------

    fun desenhar(p: Pincel) {
        when (cena.momento) {
            Despertar.Momento.BAU -> bau(p)
            Despertar.Momento.ESCOLHA -> escolha(p)
            Despertar.Momento.DESPERTAR -> despertar(p)
        }
    }

    // ---- O baú ---------------------------------------------------------------------------------------------

    private val zoomDoBau = if (redondo || apertado) 2 else 3
    private val bocaDoBau = if (redondo) h * 60 / 100 else h * 56 / 100

    private fun bau(p: Pincel) {
        val t = cena.t
        // A luz que já vaza do baú: cresce a cada tranco, e depois da abertura toma a cena.
        val vaza = 0.12f * fase(t, 0.3f, 0.7f) + 0.2f * pulso(t, Despertar.TRANCO_1) + 0.3f * pulso(t, Despertar.TRANCO_2) +
            0.75f * fase(t, Despertar.TRANCO_3, Despertar.ABRE)
        val aberto = t >= Despertar.ABRE
        val sobe = acelera(fase(t, Despertar.SUBIDA, Despertar.CHEGADA))
        val clarao = if (aberto) 1f - fase(t, Despertar.ABRE, 3.0f) * 0.25f else vaza * 0.85f
        val quente = if (aberto) 1f else (vaza * 1.2f).coerceAtMost(1f)
        val cores = IntArray(MADRUGADA.size) { Cor.misturar(MADRUGADA[it], OURO_DA_LUZ[it], quente) }
        ceuDoBau.pintar(p, t * (1f + vaza), cores, brilho = 0.2f * fase(t, 0f, 0.6f) + clarao, forcaDosRaios = if (aberto) 1.3f else vaza * 1.5f)
        // Com a câmera subindo, o céu do baú dá lugar ao céu da primeira lenda.
        if (sobe > 0f) {
            p.filtrar(0, 0, w, h) { cor, x, y -> if (limiar(x, y) < sobe) Cor.misturar(cor, cena.lenda.cores[0], 0.86f) else cor }
        }
        val (tx, ty) = if (aberto) {
            Cinema.tranco(t, Despertar.ABRE, 0.7f, 5f)
        } else {
            val treme = 1.2f * pulso(t, Despertar.TRANCO_1) + 1.8f * pulso(t, Despertar.TRANCO_2) + 2.6f * fase(t, Despertar.TRANCO_3, Despertar.ABRE)
            (sin(t * 61f) * treme).roundToInt() to 0
        }
        val desce = (sobe * h * 0.8f).roundToInt()
        p.deslocado(tx, ty + desce) { baudesenhado(p, t, vaza, aberto) }
        poFlutuando(p, t, vaza)
        if (aberto) {
            // A coluna de luz que sai da boca, e as armas voando por ela.
            val k = fase(t, Despertar.ABRE, Despertar.ABRE + 0.25f)
            val some = 1f - fase(t, 3.1f, Despertar.FIM_DO_BAU)
            Cinema.coluna(p, cx, 0, minOf(h, bocaDoBau + desce), (6f + 26f * mola(k)) * (0.35f + 0.65f * some) * w / 160f, t, OURO_DA_LUZ, 0.75f * some)
            p.deslocado(0, desce) {
                Cinema.onda(p, t, Despertar.ABRE, 0.7f, cx, bocaDoBau, w * 0.75f, 0.32f, 5f, OURO_DA_LUZ[3])
                Cinema.onda(p, t, Despertar.ABRE + 0.1f, 0.8f, cx, bocaDoBau, w * 0.95f, 0.32f, 3f, OURO_DA_LUZ[2])
            }
            Cinema.faiscas(p, t - Despertar.ABRE, cx, bocaDoBau - 6, if (redondo) 34 else 60, w * 0.62f, OURO_DA_LUZ, semente = 3)
            voando(p, t, atras = true)
            silhuetaChegando(p, t, sobe)
            voando(p, t, atras = false)
            Cinema.camada(p, w, h, Paleta.BRANCO, 1f - fase(t, Despertar.ABRE, Despertar.ABRE + 0.45f))
        }
        Cinema.camada(p, w, h, Paleta.PRETO, 1f - fase(t, 0f, 0.55f))
        if (!redondo) legendaDoAlto(p, fase(t, 0.3f, 0.8f) * (1f - fase(t, Despertar.ABRE, Despertar.ABRE + 0.1f)))
        p.alvo(0, 0, w, h, Toque.Confirmar)
    }

    /** Um tranco curto: sobe de uma vez e cai em 0,3 s. */
    private fun pulso(t: Float, quando: Float): Float {
        val k = (t - quando) / 0.3f
        return if (k < 0f || k >= 1f) 0f else (1f - k) * (1f - k)
    }

    private fun baudesenhado(p: Pincel, t: Float, vaza: Float, aberto: Boolean) {
        val z = zoomDoBau
        val x = cx - BauDoPiaro.LARGURA * z / 2
        val boca = bocaDoBau
        val chao = boca + BauDoPiaro.ALTURA_DO_CORPO * z
        p.elipseCheia(cx, chao - z, BauDoPiaro.LARGURA * z / 2 + 5, 4 * z, Cor.comAlfa(Paleta.PRETO, 150))
        val quente = OURO_DA_LUZ[4]
        fun pintar(s: Sprite, y: Int, luz: Float) = Cinema.ampliado(p, s, x, y, z) { c, _, sy ->
            // Quem está perto da boca pega a luz que sai dela.
            val perto = if (y < boca) sy / s.altura.toFloat() else 1f - sy / s.altura.toFloat()
            Cor.misturar(Cor.misturar(Paleta.PRETO, c, 0.62f + 0.38f * luz), quente, luz * perto * perto * 0.5f)
        }
        if (aberto) {
            pintar(BauDoPiaro.ABERTA, boca - BauDoPiaro.ALTURA_DA_ABERTA * z, 1f)
            pintar(BauDoPiaro.CORPO, boca, 1f)
            // A boca acesa por dentro.
            p.elipseCheia(cx, boca, 23 * z, 3 * z, OURO_DA_LUZ[3])
            p.elipseCheia(cx, boca, 20 * z, 2 * z, Paleta.BRANCO)
            Cinema.brilho(p, cx.toFloat(), boca.toFloat(), 34f * z, OURO_DA_LUZ[4], 0.8f)
            return
        }
        // Os trancos levantam a tampa; no último ela não assenta mais.
        val pulo = z * (1.2f * pulso(t, Despertar.TRANCO_1) + 2f * pulso(t, Despertar.TRANCO_2) + fase(t, Despertar.TRANCO_3, Despertar.ABRE) * (2.2f + sin(t * 47f)))
        val fresta = pulo.roundToInt()
        pintar(BauDoPiaro.CORPO, boca, vaza)
        if (fresta > 0) {
            p.retangulo(x + 2 * z, boca - fresta, (BauDoPiaro.LARGURA - 4) * z, fresta + z, OURO_DA_LUZ[4])
            leque(p, boca - fresta / 2, vaza)
        }
        pintar(BauDoPiaro.TAMPA, boca - BauDoPiaro.ALTURA_DA_TAMPA * z + z - fresta, vaza)
        // A fechadura brilha por dentro antes mesmo do primeiro tranco.
        Cinema.brilho(p, cx.toFloat(), boca + 5f * z, (5f + 12f * vaza) * z, OURO_DA_LUZ[3], 0.25f + vaza * 0.7f)
    }

    /** As lâminas de luz que escapam pela fresta, para os dois lados. */
    private fun leque(p: Pincel, y: Int, forca: Float) {
        val meia = BauDoPiaro.LARGURA * zoomDoBau / 2f
        for (lado in intArrayOf(-1, 1)) {
            val alcance = (w * 0.5f * (0.3f + forca)).roundToInt()
            for (d in 0 until alcance) {
                val k = 1f - d / alcance.toFloat()
                val aberturaDaLuz = 1f + d * 0.28f
                val x = (cx + lado * (meia - 4f + d)).roundToInt()
                for (dy in -aberturaDaLuz.roundToInt()..aberturaDaLuz.roundToInt()) {
                    if (k * forca * 1.2f > limiar(x, y + dy)) p.ponto(x, y + dy, Cor.comAlfa(OURO_DA_LUZ[4], (200 * k * k).toInt()))
                }
            }
        }
    }

    private fun poFlutuando(p: Pincel, t: Float, vaza: Float) {
        for (i in 0 until (if (redondo) 16 else 34)) {
            val x = (sorte(i, 11) * w + sin(t * 0.6f + i) * 7f).roundToInt()
            val y = ((sorte(i, 12) + t * (0.02f + 0.03f * sorte(i, 13)) * (if (i % 2 == 0) -1f else 1f)).mod(1f) * h).roundToInt()
            p.ponto(x, y, Cor.comAlfa(OURO_DA_LUZ[4], ((0.12f + vaza * 0.6f) * 255f * (0.5f + 0.5f * sin(t * 2f + i * 2f))).toInt().coerceIn(0, 255)))
        }
    }

    /** Enquanto a câmera sobe, o herói desce do alto da coluna de luz até o lugar dele, só em silhueta. */
    private fun silhuetaChegando(p: Pincel, t: Float, sobe: Float) {
        if (t < Despertar.SUBIDA) return
        val y = topo - ((1f - suave(fase(t, Despertar.SUBIDA, Despertar.CHEGADA + 0.1f))) * h * 0.7f).roundToInt()
        val x = cx - CENTRO_DO_HEROI * zoom
        val luz = fase(t, Despertar.CHEGADA, Despertar.FIM_DO_BAU)
        Cinema.ampliado(p, contorno(desarmado), x - zoom, y - zoom, zoom) { _, _, _ -> Cor.comAlfa(OURO_DA_LUZ[4], (230 * sobe).toInt()) }
        Cinema.ampliado(p, desarmado, x, y, zoom) { c, _, _ -> Cor.misturar(Cor.rgb(0x1A0E08), c, 0.12f + 0.3f * luz) }
        val chao = pes
        Cinema.onda(p, t, Despertar.CHEGADA, 0.35f, cx, chao, w * 0.5f, 0.24f, 3f, OURO_DA_LUZ[4])
    }

    /** As dez armas saem da boca do baú como cometas e param cada uma no seu lugar do anel. */
    private fun voando(p: Pincel, t: Float, atras: Boolean) {
        for (i in cena.lendas.indices) {
            val saida = Despertar.VOO + i * Despertar.ENTRE_VOOS
            val k = (t - saida) / Despertar.DURACAO_DO_VOO
            // Quem já chegou ao anel fica atrás do herói; quem ainda voa passa na frente.
            if (k < 0f || atras != (k >= 0.8f)) continue
            val l = cena.lendas[i]
            val a = -i * PASSO_DO_ANEL
            val lugar = Lugar.no(this, i, a)
            // A curva: sai para cima, abre para o lado e chega ao anel.
            val meioX = cx + sin(a) * raio * 1.1f + (sorte(i, 21) - 0.5f) * 40f
            val meioY = -h * 0.12f
            fun em(q: Float): Pair<Float, Float> {
                val r = 1f - q
                return (r * r * cx + 2f * r * q * meioX + q * q * lugar.x) to (r * r * bocaDoBau + 2f * r * q * meioY + q * q * lugar.y)
            }
            val q = suave(k.coerceAtMost(1f))
            if (k < 1f) {
                val cauda = 1f - fase(k, 0.6f, 1f)
                for (n in 1..14) {
                    val (rx, ry) = em((q - n * 0.022f).coerceAtLeast(0f))
                    Cinema.brilho(p, rx, ry, (8f - n * 0.42f) * (if (redondo) 1f else 1.5f), if (n < 4) l.cores[4] else l.cores[3], (0.95f - n * 0.05f) * cauda)
                }
            }
            val (x, y) = em(q)
            val volta = (1f - q) * VOLTA * 1.75f
            val acesa = 0.9f * (1f - fase(k, 0.25f, 0.95f))
            Cinema.girado(p, armas[i], x, y, lugar.angulo + volta, tamanho(l.tipo)) { c -> Cor.misturar(c, l.cores[4], acesa) }
            if (k in 1f..1.5f) Cinema.brilho(p, lugar.x, lugar.y, 16f, l.cores[4], (1.5f - k) * 1.4f)
        }
    }

    // ---- O anel --------------------------------------------------------------------------------------------

    /** Onde uma arma fica no anel: o centro dela, o ângulo do desenho e quanto ela se afasta do alto (0 a 5). */
    private class Lugar(val x: Float, val y: Float, val angulo: Float, val longe: Float) {
        companion object {
            /** O lugar da arma [i] a [a] radianos do alto, com a ponta encostada no raio do anel. */
            fun no(tela: TelaDoDespertar, i: Int, a: Float, folga: Float = 0f): Lugar {
                val l = tela.cena.lendas[i]
                val s = tela.armas[i]
                val deitada = tela.deitada(l.tipo)
                val comprimento = (if (deitada) s.largura else s.altura) * tela.tamanho(l.tipo)
                val r = tela.raio - comprimento / 2f + folga
                var longe = abs(a / PASSO_DO_ANEL).mod(10f)
                if (longe > 5f) longe = 10f - longe
                return Lugar(tela.cx + sin(a) * r, tela.anelY - cos(a) * r, a + (if (deitada) VOLTA / 4f else 0f), longe)
            }
        }
    }

    /** O ângulo da arma [i] agora: a escolhida fica no alto, e as de índice maior vêm pela esquerda. */
    private fun anguloDe(i: Int): Float = (cena.giro - i) * PASSO_DO_ANEL

    private fun anel(p: Pincel) {
        val tempo = cena.tempo
        for (i in cena.lendas.indices) {
            val l = cena.lendas[i]
            val lugar = Lugar.no(this, i, anguloDe(i), folga = sin(tempo * 1.7f + i * 1.3f) * 1.4f - 1.4f)
            // A do alto não está no anel: ela está na mão da lenda.
            val presente = fase(lugar.longe, 0.35f, 0.85f)
            if (presente <= 0.01f) continue
            val luz = when {
                lugar.longe < 1.6f -> 1f
                lugar.longe < 2.6f -> 0.8f
                else -> 0.62f
            }
            Cinema.brilho(p, lugar.x, lugar.y, 20f * tamanho(l.tipo), l.cores[3], 0.34f * luz * presente)
            Cinema.girado(p, armas[i], lugar.x, lugar.y, lugar.angulo, tamanho(l.tipo)) { c ->
                Cor.comAlfa(Cor.misturar(l.cores[1], c, luz), (255 * presente).toInt())
            }
        }
    }

    // ---- A escolha -----------------------------------------------------------------------------------------

    private fun escolha(p: Pincel) {
        val l = cena.lenda
        val antes = cena.lendas[cena.anterior]
        val d = cena.desde
        val tempo = cena.tempo
        val surge = fase(d, 0.14f, 0.46f)
        ceu.pintar(p, tempo, l.cores, antes.cores, troca = d * w * 2.6f, brilho = 0.92f + 0.25f * (1f - fase(d, 0.1f, 0.5f)))
        Cinema.circulo(p, cx, pes - 1, w * (if (redondo) 0.4f else 0.42f), 0.23f, tempo, 1f, l.cores[3], l.cores[2])
        anel(p)
        penumbraDoTexto(p)
        poeira(p, l, tempo, atras = true)
        val respiro = (sin(tempo * 2.1f) * 1.3f).roundToInt()
        figuraDaEscolha(p, l, antes, d, topo + respiro)
        poeira(p, l, tempo, atras = false)
        Cinema.faiscas(p, d - 0.14f, cx, topo + 26 * zoom, if (redondo) 16 else 28, w * 0.42f, l.cores, semente = cena.sel, peso = 40f)
        nome(p, l, cena.sel, d - 0.16f)
        if (redondo) textoDoRelogio(p, l, d) else textoDoCelular(p, l, d)
        Cinema.camada(p, w, h, l.cores[4], 0.42f * (1f - fase(d, 0.1f, 0.34f)) * (if (d >= 0.1f) 1f else 0f))
        setas(p, l, surge)
        // Quem entra na escolha vem do clarão do baú.
        if (cena.anterior == cena.sel) Cinema.camada(p, w, h, Paleta.BRANCO, 0.9f * (1f - fase(cena.t, 0f, 0.4f)))
        alvosDaEscolha(p)
    }

    /** A lenda de antes vira um vulto de luz e some; a nova nasce do vulto, dos pés à cabeça. */
    private fun figuraDaEscolha(p: Pincel, l: Lenda, antes: Lenda, d: Float, y: Int) {
        val x = cx - CENTRO_DO_HEROI * zoom
        if (d < 0.09f) {
            val velha = if (cena.anterior == cena.sel) desarmado else lenda(antes.tipo.ordinal)
            val k = d / 0.09f
            Cinema.ampliado(p, velha, x, y, zoom) { c, _, _ -> Cor.misturar(c, antes.cores[4], 0.4f + 0.6f * k) }
            return
        }
        // As gemas brilham pequenas e, de vez em quando, dão um clarão.
        val piscar = if ((cena.tempo * 4f).toInt() % 7 == 0) 0 else 1
        val s = lenda(cena.sel, piscar)
        val k = fase(d, 0.16f, 0.46f)
        val linha = Heroi.ALTURA * (1f - k)
        val aura = 0.55f + 0.25f * sin(cena.tempo * 4.3f)
        Cinema.ampliado(p, contorno(lenda(cena.sel)), x - zoom, y - zoom, zoom) { _, sx, sy ->
            Cor.comAlfa(l.cores[if (limiar(sx, sy + (cena.tempo * 14f).toInt()) < 0.35f) 4 else 3], (255 * aura).toInt())
        }
        Cinema.ampliado(p, s, x, y, zoom) { c, _, sy ->
            when {
                k >= 1f -> c
                sy >= linha + 3f -> Cor.misturar(c, l.cores[4], 0.35f * (1f - k))
                sy >= linha -> Paleta.BRANCO
                else -> l.cores[4]
            }
        }
    }

    /** O nome da classe entra batendo: grande demais por um instante, e depois assenta com um risco de luz. */
    private fun nome(p: Pincel, l: Lenda, i: Int, d: Float) {
        if (d < 0f) return
        val corte = cortes[i]
        val chega = fase(d, 0f, 0.09f)
        val (tx, ty) = Cinema.tranco(d, 0.06f, 0.24f, 2.4f)
        val agora = if (chega < 1f) Cinema.Corte(corte.fator + 1, 0) else corte
        val base = nomeY + Cinema.alturaDoLetreiro(if (redondo) 2 else 3)
        val y = base - Cinema.alturaDoLetreiro(agora.fator)
        val passa = fase((d + 0.35f).mod(3.4f), 0.55f, 1.15f)
        p.deslocado(tx, ty) {
            if (l.prefixo.isNotEmpty()) {
                val texto = l.prefixo.uppercase()
                val f = Fontes.normal
                val x = cx - Cinema.larguraEspacada(texto, f, 3) / 2
                val yp = base - Cinema.alturaDoLetreiro(corte.fator) - f.altura - 1
                for (dy in -1..1) for (dx in -1..1) Cinema.espacado(p, texto, x + dx, yp + dy, Cor.misturar(l.cores[0], Paleta.PRETO, 0.4f), f, 3)
                Cinema.espacado(p, texto, x, yp, l.cores[4], f, 3)
            }
            Cinema.letreiro(p, l.palavra, cx, y, agora, l.cores, brilho = passa, alfa = 0.4f + 0.6f * chega)
        }
    }

    /** O pé da tela escurece, para o texto ler bem em cima dos raios: as armas de baixo do anel afundam no escuro. */
    private fun penumbraDoTexto(p: Pincel, desce: Int = 0) {
        val y0 = nomeY + desce - (if (redondo) 12 else 20)
        val y1 = nomeY + desce + (if (redondo) 15 else 24)
        p.filtrar(0, y0, w, h - y0) { cor, _, y -> Cor.misturar(cor, Paleta.PRETO, 0.86f * macio(fase(y.toFloat(), y0.toFloat(), y1.toFloat()))) }
    }

    private fun textoDoRelogio(p: Pincel, l: Lenda, d: Float) {
        // Primeiro o eco da arma; quem fica olhando lê o que a classe faz.
        val eco = fase(d, 0.32f, 0.55f) * (1f - fase(d, TROCA_DO_TEXTO, TROCA_DO_TEXTO + 0.2f))
        val resumo = fase(d, TROCA_DO_TEXTO + 0.2f, TROCA_DO_TEXTO + 0.45f)
        if (eco > 0.02f) Componentes.textoNoCirculo(p, ap, l.eco, textoY, fimDoTexto, Cor.comAlfa(l.cores[4], (255 * eco).toInt()), margem = MARGEM, passo = PASSO)
        if (resumo > 0.02f) Componentes.textoNoCirculo(p, ap, Classes.resumo(l.tipo), textoY, fimDoTexto, Cor.comAlfa(Paleta.TEXTO, (255 * resumo).toInt()), margem = MARGEM, passo = PASSO)
        val f = Fontes.mini
        val y = fimDoTexto + 2
        if (2 * ap.meiaLarguraNaFaixa(y, y + f.altura) - 4 >= f.largura(CONVITE) && (cena.tempo % 1.4f) < 1f) {
            p.textoCentro(CONVITE, cx, y, l.cores[3], f)
        }
    }

    private fun textoDoCelular(p: Pincel, l: Lenda, d: Float) {
        legendaDoAlto(p, 1f)
        val f = Fontes.normal
        val k = fase(d, 0.28f, 0.5f)
        var y = textoY
        for (linha in f.quebrar(l.eco, w - 36)) {
            p.textoCentro(linha, cx, y, Cor.comAlfa(l.cores[4], (255 * k).toInt()), f)
            y += PASSO + 1
        }
        val botao = botaoY()
        Componentes.pontos(p, cx, botao - 9, cena.lendas.size, cena.sel)
        val linhas = linhasDoPainel(l)
        val altura = alturaDoPainel(linhas)
        val painel = y + (botao - 17 - altura - y) / 2
        Interface.janela(p, 10, painel, w - 20, altura)
        var ly = painel + 3
        for (linha in linhas) {
            val meio = (linha.alto - PASSO - 1) / 2
            p.texto(linha.rotulo, 18, ly + meio + 3, l.cores[3], Fontes.mini)
            var x = 18 + RECUO
            for (ic in linha.icones) {
                p.sprite(ic, x + (15 - ic.largura) / 2, ly + (linha.alto - ic.altura) / 2)
                x += if (linha.texto.isEmpty()) 24 else 19
            }
            p.texto(linha.texto, x, ly + meio, Paleta.TEXTO, f)
            ly += linha.alto
        }
        val pulsa = (cena.tempo % 1.1f) < 0.7f
        Interface.botao(p, 34, botao, w - 68, ALTURA_DO_BOTAO, "Despertar", Interface.SETA_DIREITA, selecionado = pulsa)
    }

    private fun botaoY() = h - ap.margemBase - ALTURA_DO_BOTAO - (if (apertado) 6 else 12)

    /** Uma linha da janela do celular: o rótulo, os desenhos e o texto. */
    private class LinhaDoPainel(val rotulo: String, val texto: String, val alto: Int = PASSO + 1, val icones: List<Sprite> = emptyList())

    /**
     * O que a janela do celular diz da classe: o jeito de lutar, a arma do baú e os três golpes que ela dá, cada um com o
     * seu desenho e o seu nome ou, se a tela for baixa, só os desenhos, lado a lado.
     */
    private fun linhasDoPainel(l: Lenda): List<LinhaDoPainel> {
        val f = Fontes.normal
        val luta = f.quebrar(Classes.resumo(l.tipo), w - 20 - 14 - RECUO).mapIndexed { i, linha -> LinhaDoPainel(if (i == 0) "LUTA" else "", linha) }
        val inicio = luta + LinhaDoPainel("ARMA", l.arma.nome)
        val daArma = Habilidades.daArma(l.arma)
        val golpes = listOf("SIMPLES" to daArma.simples, "FORTE" to daArma.forte, "ULT" to Habilidades.ultDa(l.arma))
        val inteira = inicio + golpes.map { (rotulo, h) -> LinhaDoPainel(rotulo, h.nome, 17, listOf(IconesDasHabilidades.de(h))) }
        val y = textoY + f.quebrar(l.eco, w - 36).size * (PASSO + 1)
        if (alturaDoPainel(inteira) + 6 <= botaoY() - 17 - y) return inteira
        return inicio + LinhaDoPainel("GOLPES", "", 17, golpes.map { IconesDasHabilidades.de(it.second) })
    }

    private fun alturaDoPainel(linhas: List<LinhaDoPainel>) = linhas.sumOf { it.alto } + 7

    private fun legendaDoAlto(p: Pincel, forca: Float) {
        if (forca <= 0.02f) return
        val y = ap.margemTopo + (if (apertado) 3 else 8)
        Cinema.espacadoNoCentro(p, "O BAÚ DO PIARO", cx, y, Cor.comAlfa(OURO_DA_LUZ[4], (235 * forca).toInt()), Fontes.mini, 2)
    }

    /** As pontas de seta dos lados, que lembram que o anel gira. */
    private fun setas(p: Pincel, l: Lenda, forca: Float) {
        val y = anelY + (if (redondo) 0 else 4)
        val balanco = ((cena.tempo * 1.3f) % 1f * 2.99f).toInt()
        for (lado in intArrayOf(-1, 1)) {
            val x = if (lado < 0) 6 - balanco else w - 7 + balanco
            for (i in 0 until 4) {
                val alfa = (255 * forca).toInt()
                p.linhaV(x - lado * i + lado * 3, y - i - 1, 2 * i + 3, Cor.comAlfa(Paleta.PRETO, alfa))
                p.linhaV(x - lado * i + lado * 3, y - i, 2 * i + 1, Cor.comAlfa(l.cores[4], alfa))
            }
        }
    }

    private fun alvosDaEscolha(p: Pincel) {
        if (redondo) {
            p.alvo(cx - 46, topo, 92, h - topo - 6, Toque.Confirmar)
        } else {
            p.alvo(34, botaoY() - 2, w - 68, ALTURA_DO_BOTAO + 4, Toque.Confirmar)
        }
        for (i in cena.lendas.indices) {
            val a = anguloDe(i)
            val longe = Lugar.no(this, i, a).longe
            if (longe < 0.5f || longe > (if (redondo) 2.4f else 3.4f)) continue
            val r = raio - 13f
            p.alvoRedondo((cx + sin(a) * r).roundToInt(), (anelY - cos(a) * r).roundToInt(), 11, Toque.Opcao(i))
        }
        // As setas por último, para valerem mais: com o anel girando, uma arma que passa por baixo não rouba o toque.
        val y = anelY + (if (redondo) 0 else 4)
        p.alvo(0, y - 14, 17, 29, Toque.Girar(-1))
        p.alvo(w - 17, y - 14, 17, 29, Toque.Girar(1))
    }

    // ---- O despertar ---------------------------------------------------------------------------------------

    private fun despertar(p: Pincel) {
        val l = cena.lenda
        val t = cena.t
        val tempo = cena.tempo
        val carga = fase(t, 0f, Despertar.PANCADA - 0.12f)
        val bateu = t >= Despertar.PANCADA
        val lendaAtras = t >= Despertar.LENDA
        // O céu apaga enquanto a energia se junta, e explode na pancada.
        val brilho = when {
            !bateu -> 0.9f - 0.72f * macio(carga)
            else -> 0.8f + 0.75f * (1f - fase(t, Despertar.PANCADA, Despertar.PANCADA + 0.9f)) + 0.4f * (1f - fase(t, Despertar.LENDA, Despertar.LENDA + 0.6f)) * (if (lendaAtras) 1f else 0f)
        }
        val desce = (mergulho * macio(fase(t, 0f, 0.7f))).roundToInt()
        ceu.pintar(p, tempo, l.cores, brilho = brilho, forcaDosRaios = if (bateu) 1.25f else 1f - 0.7f * carga, desce = desce)
        if (lendaAtras) penumbraDoTexto(p, desce)
        val (a, b) = Cinema.tranco(t, Despertar.PANCADA, 0.8f, 7f)
        val (c, d) = Cinema.tranco(t, Despertar.LENDA, 0.55f, 5f)
        val treme = if (bateu) 0f else 2.4f * carga * carga
        p.deslocado(a + c + (sin(t * 71f) * treme).roundToInt(), desce + b + d + (cos(t * 59f) * treme * 0.6f).roundToInt()) {
            if (!bateu) juntando(p, l, t, carga) else if (!lendaAtras) naLuz(p, l, t) else comALenda(p, l, t)
        }
        Cinema.camada(p, w, h, Paleta.BRANCO, if (bateu) 1f - fase(t, Despertar.PANCADA, Despertar.PANCADA + 0.5f) else 0f)
        Cinema.camada(p, w, h, l.cores[4], if (lendaAtras) 0.85f * (1f - fase(t, Despertar.LENDA, Despertar.LENDA + 0.35f)) else 0f)
        p.alvo(0, 0, w, h, Toque.Confirmar)
    }

    /** Antes da pancada: as outras armas vão embora, a energia corre para o herói e a escolhida desce girando. */
    private fun juntando(p: Pincel, l: Lenda, t: Float, carga: Float) {
        val centroY = topo + 26 * zoom
        Cinema.circulo(p, cx, pes - 1, w * 0.4f * (1f + 0.12f * sin(t * 23f) * carga), 0.23f, cena.tempo + carga * carga * 9f, 1f, l.cores[4], l.cores[3])
        // As nove se soltam do anel e somem girando para fora.
        for (i in cena.lendas.indices) {
            if (i == cena.sel) continue
            val k = fase(t, 0.02f + sorte(i, 31) * 0.16f, 0.6f + sorte(i, 31) * 0.16f)
            if (k >= 1f) continue
            val g = acelera(k)
            val lugar = Lugar.no(this, i, anguloDe(i) + g * 1.4f, folga = g * w * 0.8f)
            Cinema.brilho(p, lugar.x, lugar.y, 18f, cena.lendas[i].cores[3], 0.5f)
            Cinema.girado(p, armas[i], lugar.x, lugar.y, lugar.angulo + g * 5f, tamanho(cena.lendas[i].tipo)) { c -> Cor.misturar(c, cena.lendas[i].cores[4], 0.3f + 0.7f * k) }
        }
        // As linhas de energia, de fora para dentro, em espiral.
        for (i in 0 until (if (redondo) 44 else 80)) {
            val nasce = sorte(i, 41) * 0.95f
            val k = (t - nasce) / 0.34f
            if (k !in 0f..1f) continue
            val r = w * 0.72f * (1f - k * k)
            val a = sorte(i, 42) * VOLTA + k * 1.1f
            for (n in 0..5) {
                val q = r + n * 2.2f
                p.ponto((cx + cos(a) * q).roundToInt(), (centroY + sin(a) * q).roundToInt(), if (n < 2) Paleta.BRANCO else Cor.comAlfa(l.cores[3], 230 - n * 30))
            }
        }
        // A lenda se desfaz em luz, da cabeça aos pés, e sobra a silhueta do herói.
        val x = cx - CENTRO_DO_HEROI * zoom
        val desfaz = fase(t, 0.15f, 0.85f)
        val s = lenda(cena.sel)
        Cinema.ampliado(p, desarmado, x, topo, zoom) { cor, _, _ -> Cor.comAlfa(Cor.misturar(l.cores[1], cor, 0.25f), (255 * fase(desfaz, 0.3f, 0.9f)).toInt()) }
        Cinema.ampliado(p, s, x, topo, zoom) { cor, sx, sy ->
            if (desfaz * 1.4f - sy / Heroi.ALTURA.toFloat() * 0.4f > limiar(sx, sy)) 0 else Cor.misturar(cor, l.cores[4], 0.5f + 0.5f * desfaz)
        }
        Cinema.ampliado(p, contorno(desarmado), x - zoom, topo - zoom, zoom) { _, _, _ -> Cor.comAlfa(l.cores[4], (255 * carga).toInt()) }
        Cinema.brilho(p, cx.toFloat(), centroY.toFloat(), (14f + 30f * carga) * zoom / 2f, l.cores[4], 0.25f + 0.55f * carga)
        // A arma escolhida desce do alto até a mão.
        val k = fase(t, Despertar.DESCIDA, Despertar.PANCADA)
        if (k <= 0f) return
        val peca = l.arma.peca
        val alvoX = x + (peca.x + peca.sprite.largura / 2f) * zoom
        val alvoY = topo + (peca.y + peca.sprite.altura / 2f) * zoom
        val q = k * k
        val ax = cx + (alvoX - cx) * q
        val alto = -mergulho - 20f * zoom
        val ay = alto + (alvoY - alto) * q
        for (n in 1..9) Cinema.brilho(p, ax, ay - n * 7f, 11f - n, if (n < 3) Paleta.BRANCO else l.cores[3], 0.7f - n * 0.06f)
        Cinema.girado(p, armas[cena.sel], ax, ay, (1f - k) * VOLTA * 2f, zoom.toFloat()) { cor -> Cor.misturar(cor, Paleta.BRANCO, 0.65f - 0.4f * k) }
    }

    /** Depois da pancada: o herói de pé na coluna de luz, com a arma na mão, e o chão rachado. */
    private fun naLuz(p: Pincel, l: Lenda, t: Float) {
        val d = t - Despertar.PANCADA
        rachaduras(p, l, d)
        val abre = mola(fase(d, 0f, 0.22f))
        val fecha = fase(d, 0.4f, 1.1f)
        Cinema.coluna(p, cx, -mergulho, pes + 2, (w * 0.34f * abre * (1f - 0.62f * macio(fecha))).coerceAtLeast(2f), t, l.cores, 0.92f - 0.35f * fecha)
        Cinema.onda(p, t, Despertar.PANCADA, 0.65f, cx, pes, w * 0.8f, 0.3f, 6f, Paleta.BRANCO)
        Cinema.onda(p, t, Despertar.PANCADA + 0.12f, 0.8f, cx, pes, w * 0.9f, 0.3f, 4f, l.cores[4])
        Cinema.onda(p, t, Despertar.PANCADA + 0.03f, 0.55f, cx, topo + 26 * zoom, w * 0.8f, 1f, 5f, l.cores[3])
        val x = cx - CENTRO_DO_HEROI * zoom
        val s = heroi(cena.sel)
        val cor = fase(d, 0.3f, 0.85f)
        val y = topo - (2f * sin(d * 2.6f)).roundToInt()
        Cinema.ampliado(p, contorno(s), x - zoom, y - zoom, zoom) { _, _, _ -> l.cores[4] }
        Cinema.ampliado(p, s, x, y, zoom) { c, _, sy ->
            val linha = (cor * 1.3f - sy / Heroi.ALTURA.toFloat() * 0.3f).coerceIn(0f, 1f)
            Cor.misturar(Paleta.BRANCO, c, linha)
        }
        Cinema.faiscas(p, d, cx, pes - 6, if (redondo) 46 else 80, w * 0.72f, l.cores, semente = 7)
        Cinema.faiscas(p, d - 0.1f, cx, topo + 24 * zoom, if (redondo) 24 else 44, w * 0.5f, l.cores, semente = 13, peso = 30f)
        poeira(p, l, cena.tempo, atras = false)
    }

    /** O fim: o herói pequeno, de verdade, com a lenda gigante acordada atrás dele, e o nome da classe batendo. */
    private fun comALenda(p: Pincel, l: Lenda, t: Float) {
        val d = t - Despertar.LENDA
        val zl = zoom + (if (redondo) 1 else 2)
        val zh = zoom - 1
        val chega = suave(fase(d, 0f, 0.5f))
        fantasma(p, l, zl, chega)
        Cinema.circulo(p, cx, nomeY - 6, w * 0.38f, 0.22f, cena.tempo, fase(d, 0f, 0.3f), l.cores[3], l.cores[2])
        poeira(p, l, cena.tempo, atras = true)
        val s = heroi(cena.sel)
        val yh = nomeY - (if (l.prefixo.isEmpty()) 5 else 14) - (Heroi.ALTURA - 1) * zh
        val xh = cx - CENTRO_DO_HEROI * zh
        Cinema.brilho(p, cx.toFloat(), yh + 24f * zh, 34f * zh, l.cores[4], 0.5f)
        Cinema.ampliado(p, contorno(s), xh - zh, yh - zh, zh) { _, _, _ -> l.cores[4] }
        Cinema.ampliado(p, s, xh, yh, zh) { c, _, _ -> c }
        poeira(p, l, cena.tempo, atras = false)
        Cinema.onda(p, t, Despertar.LENDA, 0.6f, cx, nomeY - 6, w * 0.85f, 0.3f, 5f, l.cores[4])
        Cinema.faiscas(p, d - 0.08f, cx - w / 4, nomeY + 6, if (redondo) 14 else 26, w * 0.4f, l.cores, semente = 17)
        Cinema.faiscas(p, d - 0.08f, cx + w / 4, nomeY + 6, if (redondo) 14 else 26, w * 0.4f, l.cores, semente = 19)
        nome(p, l, cena.sel, d - 0.05f)
        val k = fase(t, Despertar.RESPOSTA, Despertar.RESPOSTA + 0.35f)
        val cor = Cor.comAlfa(l.cores[4], (255 * k).toInt())
        if (redondo) {
            Componentes.textoNoCirculo(p, ap, l.resposta, textoY, fimDoTexto, cor, margem = MARGEM, passo = PASSO)
        } else {
            var y = textoY + 2
            for (linha in Fontes.normal.quebrar(l.resposta, w - 36)) {
                p.textoCentro(linha, cx, y, cor, Fontes.normal)
                y += PASSO + 1
            }
            val ult = "ULT: ${Habilidades.ultDa(l.arma).nome}".uppercase()
            Cinema.espacadoNoCentro(p, "${l.arma.nome}".uppercase(), cx, y + 10, Cor.comAlfa(Paleta.TEXTO, (255 * k).toInt()), Fontes.mini, 1)
            Cinema.espacadoNoCentro(p, ult, cx, y + 20, Cor.comAlfa(l.cores[3], (255 * k).toInt()), Fontes.mini, 1)
        }
        if (cena.pronto && (cena.t % 1f) < 0.65f) {
            val y = if (redondo) fimDoTexto + 1 else h - ap.margemBase - mergulho - 26
            val seta = Interface.SETA_BAIXO
            p.sprite(seta, cx - seta.largura / 2, y)
        }
    }

    /** A lenda atrás do herói: enorme, feita de luz, com uma faixa mais clara subindo por ela. */
    private fun fantasma(p: Pincel, l: Lenda, z: Int, chega: Float) {
        val s = lenda(cena.sel)
        val x = cx - CENTRO_DO_HEROI * z
        val y = (if (redondo) 3 else nomeY - 46 * z) + ((1f - chega) * 18f).roundToInt()
        val faixa = (cena.tempo * 26f).mod(70f)
        fun forcaEm(sy: Int): Float = (1f - fase((y + sy * z).toFloat(), nomeY - 26f, nomeY + 8f))
        Cinema.ampliado(p, contorno(s), x - z, y - z, z) { _, _, sy -> Cor.comAlfa(l.cores[4], (215 * chega * forcaEm(sy)).toInt()) }
        Cinema.ampliado(p, s, x, y, z) { c, sx, sy ->
            // Só a luz do desenho, pintada na cor da classe: um vulto, não outro herói.
            val claridade = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 2550f
            val passa = abs(Heroi.ALTURA - faixa - sy)
            val v = (claridade * 1.1f + 0.14f + (if (passa < 5f) 0.3f * (1f - passa / 5f) else 0f)).coerceIn(0f, 0.999f) * (l.cores.size - 1)
            val n = v.toInt()
            val luz = Cor.misturar(l.cores[n], l.cores[n + 1], v - n)
            Cor.comAlfa(Cor.misturar(luz, c, 0.25f), ((if (sx % 2 == sy % 2) 190 else 165) * chega * forcaEm(sy)).toInt())
        }
    }

    /** O chão rachado em volta dos pés, com luz saindo das rachaduras. */
    private fun rachaduras(p: Pincel, l: Lenda, d: Float) {
        val k = suave(fase(d, 0f, 0.18f))
        val acesa = 1f - 0.6f * fase(d, 0.5f, 1.2f)
        for (i in 0 until 9) {
            var a = VOLTA * (i + sorte(i, 51) * 0.7f) / 9f
            var x = cx.toFloat()
            var y = pes.toFloat()
            val passos = 5 + (sorte(i, 52) * 3f).toInt()
            for (n in 0 until (passos * k).roundToInt()) {
                a += (sorte(i * 7 + n, 53) - 0.5f) * 0.9f
                val nx = x + cos(a) * w * 0.075f
                val ny = y + sin(a) * w * 0.022f
                p.linha(x.roundToInt(), y.roundToInt() + 1, nx.roundToInt(), ny.roundToInt() + 1, Cor.comAlfa(l.cores[3], (220 * acesa).toInt()))
                p.linha(x.roundToInt(), y.roundToInt(), nx.roundToInt(), ny.roundToInt(), Cor.comAlfa(if (n < 3) Paleta.BRANCO else l.cores[4], (255 * acesa).toInt()))
                x = nx
                y = ny
            }
        }
    }

    // ---- O pó de cada classe -------------------------------------------------------------------------------

    /** O que voa em volta da lenda. Metade passa [atras] do herói e metade na frente. */
    private fun poeira(p: Pincel, l: Lenda, t: Float, atras: Boolean) {
        val chao = nomeY + 4f
        val total = if (redondo) 22 else 44
        for (i in 0 until total) {
            if ((i % 2 == 0) != atras) continue
            val r1 = sorte(i, 61)
            val r2 = sorte(i, 62)
            val r3 = sorte(i, 63)
            val claro = l.cores[4]
            val medio = l.cores[3]
            when (l.poeira) {
                Poeira.CENTELHAS -> {
                    // Estrelinhas de ouro que nascem, crescem e somem no lugar, subindo devagar.
                    val k = (t * (0.3f + 0.25f * r3) + r2).mod(1f)
                    val x = (r1 * w).roundToInt()
                    val y = (chao * (0.05f + 0.95f * sorte(i + (t * (0.3f + 0.25f * r3) + r2).toInt() * 17, 64)) - k * 9f).roundToInt()
                    val braco = (sin(k * PI.toFloat()) * (if (i % 5 == 0) 3.4f else 1.9f)).roundToInt()
                    if (braco > 0) Cinema.estrela(p, x, y, braco, medio, Paleta.BRANCO) else p.ponto(x, y, medio)
                }
                Poeira.BRASAS, Poeira.LASCAS -> {
                    // Brasas que sobem balançando. As do machado são lascas de pedra acesa: maiores e mais pesadas.
                    val lasca = l.poeira == Poeira.LASCAS
                    val k = (t * (if (lasca) 0.22f else 0.38f) * (0.7f + 0.7f * r3) + r2).mod(1f)
                    val x = (r1 * w + sin(t * 1.6f + i) * (if (lasca) 2f else 6f)).roundToInt()
                    val y = (chao * (1.05f - k * 1.1f)).roundToInt()
                    val cor = if (k < 0.3f) claro else if (k < 0.7f) medio else l.cores[2]
                    p.ponto(x, y, cor)
                    if (i % 3 == 0) p.ponto(x + 1, y, cor)
                    if (lasca) {
                        p.ponto(x, y + 1, l.cores[2])
                        p.ponto(x + 1, y + 1, l.cores[1])
                        if (i % 4 == 0) p.ponto(x - 1, y, medio)
                    } else if (i % 2 == 0) {
                        p.ponto(x, y + 1, Cor.comAlfa(medio, 150))
                        p.ponto(x, y + 2, Cor.comAlfa(medio, 70))
                    }
                }
                Poeira.LUARES -> {
                    // Pontos de luar que descem devagar, com um rastro.
                    val k = (t * (0.14f + 0.12f * r3) + r2).mod(1f)
                    val x = (r1 * w + sin(t * 0.8f + i * 2f) * 5f).roundToInt()
                    val y = (chao * (k * 1.1f - 0.05f)).roundToInt()
                    for (n in 1..5) p.ponto(x, y - n, Cor.comAlfa(medio, 150 - n * 26))
                    p.ponto(x, y, claro)
                    if (i % 4 == 0) Cinema.estrela(p, x, y, 1, medio)
                }
                Poeira.FOLHAS, Poeira.SEMENTES -> {
                    // Folhas no vento, em diagonal; as sementes do caçador só flutuam.
                    val semente = l.poeira == Poeira.SEMENTES
                    val v = if (semente) 0.09f + 0.06f * r3 else 0.2f + 0.18f * r3
                    val k = (t * v + r2).mod(1f)
                    val x = if (semente) r1 * w + sin(t * 0.7f + i) * 12f else (r1 * 1.4f - k * 0.9f).mod(1.2f) * w - 0.1f * w
                    val y = chao * (if (semente) 1.05f - k * 1.1f else k * 1.1f - 0.05f) + sin(t * 2.2f + i) * 3f
                    val px = x.roundToInt()
                    val py = y.roundToInt()
                    if (semente) {
                        p.ponto(px, py, claro)
                        p.ponto(px, py + 1, Cor.comAlfa(medio, 170))
                        for (dx in -1..1) p.ponto(px + dx, py - 1, Cor.comAlfa(claro, 120))
                    } else {
                        folha(p, px, py, ((t * 5f + i * 1.7f) % 4f).toInt(), claro, medio, l.cores[2])
                    }
                }
                Poeira.LAMINAS -> {
                    // Cortes no ar: um risco inclinado que aparece de uma vez e some.
                    val passo = t * (0.55f + 0.3f * r3) + r2
                    val k = passo.mod(1f)
                    if (k < 0.3f && i % 2 == (if (atras) 0 else 1)) {
                        val volta = passo.toInt()
                        val x = sorte(i + volta * 13, 65) * w
                        val y = sorte(i + volta * 13, 66) * chao
                        val inclina = if ((i / 2 + volta) % 2 == 0) 1f else -1f
                        val tamanho = 7f + 9f * r1
                        val ponta = suave(k / 0.3f)
                        for (n in 0..(tamanho * ponta).toInt()) {
                            val alfa = (255 * (1f - k / 0.3f) * (0.3f + 0.7f * n / tamanho)).toInt()
                            p.ponto((x + n).roundToInt(), (y - n * inclina * 0.8f).roundToInt(), Cor.comAlfa(if (n > tamanho * 0.6f) Paleta.BRANCO else medio, alfa))
                        }
                    }
                    if (i % 4 == 0) p.ponto((r1 * w).roundToInt(), (chao * (1f - (t * 0.1f + r2).mod(1f))).roundToInt(), Cor.comAlfa(medio, 180))
                }
                Poeira.RAIOS -> {
                    // Fagulhas elétricas, e de vez em quando um raio entre o anel e o herói.
                    if (i < 4) {
                        val passo = t * 0.9f + r2 + i * 0.25f
                        if (passo.mod(1f) < 0.13f) {
                            val volta = passo.toInt() + i * 5
                            val a = sorte(volta, 67) * PI.toFloat() * 1.3f - 0.65f * PI.toFloat()
                            Cinema.relampago(
                                p, (cx + sin(a) * raio * 0.98f).roundToInt(), (anelY - cos(a) * raio * 0.98f).roundToInt(),
                                (cx + sin(a) * 13f * zoom).roundToInt(), (topo + 24 * zoom - cos(a) * 15f * zoom).roundToInt(), volta * 3 + (t * 30f).toInt(), medio,
                            )
                        }
                    } else {
                        val k = (t * (0.9f + 0.6f * r3) + r2).mod(1f)
                        if (k < 0.45f) {
                            val volta = (t * (0.9f + 0.6f * r3) + r2).toInt()
                            val x = (sorte(i + volta * 11, 68) * w).roundToInt()
                            val y = (sorte(i + volta * 11, 69) * chao).roundToInt()
                            p.ponto(x, y, Paleta.BRANCO)
                            p.ponto(x + 1, y - 1, medio)
                            p.ponto(x - 1, y + 1, medio)
                            if (k < 0.2f) p.ponto(x + 2, y - 1, claro)
                        }
                    }
                }
                Poeira.PLUMAS -> {
                    // Penas de luz que caem balançando.
                    val k = (t * (0.1f + 0.08f * r3) + r2).mod(1f)
                    val balanco = sin(t * 1.4f + i * 1.9f)
                    val x = (r1 * w + balanco * 9f).roundToInt()
                    val y = (chao * (k * 1.1f - 0.05f)).roundToInt()
                    val lado = if (balanco > 0f) 1 else -1
                    for (n in 0..3) p.ponto(x + n * lado, y - n / 2, if (n < 2) Paleta.BRANCO else claro)
                    p.ponto(x + 2 * lado, y, medio)
                    p.ponto(x - lado, y + 1, Cor.comAlfa(medio, 160))
                }
                Poeira.SOMBRAS -> {
                    // Tufos de sombra que sobem do chão, e letras soltas do livro.
                    val k = (t * (0.24f + 0.2f * r3) + r2).mod(1f)
                    val x = (r1 * w + sin(t * 1.1f + i) * 5f).roundToInt()
                    val y = (chao * (1.05f - k * (if (i % 3 == 0) 1f else 0.6f))).roundToInt()
                    if (i % 3 == 0) {
                        val runa = RUNAS[(i / 3) % RUNAS.size]
                        val alfa = (230 * sin(k * PI.toFloat())).toInt()
                        for (gy in 0 until 5) for (gx in 0 until 3) {
                            if (runa[gy * 3 + gx] == '#') p.ponto(x + gx, y + gy, Cor.comAlfa(if (gy < 2) claro else medio, alfa))
                        }
                    } else {
                        val raioDaSombra = ((1f - k) * 4.5f).roundToInt()
                        if (raioDaSombra > 0) {
                            p.circuloCheio(x, y, raioDaSombra, Cor.comAlfa(l.cores[0], 150))
                            p.ponto(x - raioDaSombra / 2, y - raioDaSombra, Cor.comAlfa(medio, 200))
                            p.ponto(x - raioDaSombra / 2 + 1, y - raioDaSombra, Cor.comAlfa(medio, 120))
                        }
                    }
                }
            }
        }
    }

    /** Uma folhinha de 4 posições, para ela rodar no vento. */
    private fun folha(p: Pincel, x: Int, y: Int, pose: Int, claro: Int, medio: Int, escuro: Int) {
        when (pose) {
            0 -> { p.linhaH(x, y, 3, medio); p.ponto(x + 1, y - 1, claro); p.ponto(x + 3, y + 1, escuro) }
            1 -> { p.ponto(x, y, claro); p.ponto(x + 1, y + 1, medio); p.ponto(x + 1, y, medio); p.ponto(x + 2, y + 2, escuro) }
            2 -> { p.linhaV(x, y, 3, medio); p.ponto(x + 1, y + 1, claro); p.ponto(x, y + 3, escuro) }
            else -> { p.ponto(x + 2, y, claro); p.ponto(x + 1, y + 1, medio); p.ponto(x + 1, y, medio); p.ponto(x, y + 2, escuro) }
        }
    }

    // ---- As contas dos testes ------------------------------------------------------------------------------

    /** O que não cabe nesta tela: as letras fora do círculo, o texto cortado, a janela por cima do nome. */
    fun problemas(): List<String> = buildList {
        for ((i, l) in cena.lendas.withIndex()) {
            val nome = l.tipo.classe
            if (Cinema.larguraDoLetreiro(l.palavra, cortes[i]) > larguraDoNome) add("O letreiro de $nome não cabe")
            if (cortes[i].fator < 2) add("O letreiro de $nome ficou pequeno")
            if (redondo) {
                for (texto in listOf(l.eco, l.resposta, Classes.resumo(l.tipo))) if (!cabeNoCirculo(texto)) add("$nome: \"$texto\" não cabe no relógio")
            } else {
                val linhas = Fontes.normal.quebrar(l.eco, w - 36).size
                val livre = botaoY() - 17 - alturaDoPainel(linhasDoPainel(l)) - (textoY + linhas * (PASSO + 1))
                if (livre < 0) add("$nome: a janela passa por cima do texto ($livre px)")
            }
        }
    }

    private fun cabeNoCirculo(texto: String): Boolean {
        val f = Fontes.normal
        var y = textoY
        var resto = texto.split(' ')
        while (resto.isNotEmpty() && y + PASSO <= fimDoTexto) {
            val cabe = 2 * ap.meiaLarguraNaFaixa(y, y + PASSO - 1) - 2 * MARGEM
            var n = 1
            while (n < resto.size && f.largura(resto.take(n + 1).joinToString(" ")) <= cabe) n++
            if (f.largura(resto.take(n).joinToString(" ")) > cabe) return false
            resto = resto.drop(n)
            y += PASSO
        }
        return resto.isEmpty()
    }

    private companion object {
        /** A coluna do desenho do herói (44 de largura) que fica no meio da tela: o meio do corpo, não o da arma. */
        const val CENTRO_DO_HEROI = 24
        const val PASSO_DO_ANEL = VOLTA / 10f
        const val PASSO = 10
        const val MARGEM = 5
        const val RECUO = 32
        const val ALTURA_DO_BOTAO = 24
        const val TROCA_DO_TEXTO = 2.6f
        const val CONVITE = "TOQUE"

        val OURO_DA_LUZ = intArrayOf(0x1A0E06, 0x5A3410, 0xC0842C, 0xFFD070, 0xFFF4CC).map { Cor.rgb(it) }.toIntArray()
        val MADRUGADA = intArrayOf(0x020204, 0x100A0C, 0x3A2010, 0x9A6424, 0xF8D888).map { Cor.rgb(it) }.toIntArray()

        /** As letras do livro das sombras, de 3×5. */
        val RUNAS = listOf("#.##.####.#.#..", "##..#.##..#.###", ".#.####.#.#.#.#", "###..#.#.#..###", "#.##.#.#.#.##.#")
    }
}
