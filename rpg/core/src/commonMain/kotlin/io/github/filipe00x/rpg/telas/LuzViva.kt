package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.Clima
import io.github.filipe00x.rpg.mundo.Lume
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** O fogo das cenas: as labaredas, os focos de um incêndio e as fagulhas que sobem. */
internal object Fogo {
    /** Do vermelho escuro ao miolo quase branco. */
    val CORES = intArrayOf(Cor.rgb(0x701808), Cor.rgb(0xC83010), Cor.rgb(0xF07820), Cor.rgb(0xFFC048), Cor.rgb(0xFFF4B0))

    /** Uma labareda com o pé em ([cx], [base]): larga embaixo, lambe para cima e se rasga na ponta. */
    fun labareda(p: Pincel, cx: Int, base: Int, altura: Float, t: Float, semente: Int, cores: IntArray = CORES) =
        p.brilhando(0.7f) { lingua(p, cx, base, altura, t, semente, cores) }

    private fun lingua(p: Pincel, cx: Int, base: Int, altura: Float, t: Float, semente: Int, cores: IntArray) {
        val alto = altura * (0.86f + 0.14f * sin(t * 9f + semente * 1.7f) + 0.06f * sin(t * 23f + semente))
        if (alto < 2f) return
        val largura = 1.2f + altura * 0.27f
        val passo = (t * 14f).toInt()
        for (j in 0 until alto.roundToInt()) {
            val f = j / alto
            val meia = largura * sqrt(1f - f) * (0.72f + 0.5f * sin(PI.toFloat() * minOf(1f, f * 1.5f + 0.12f)))
            val dx = sin(t * 8f + semente * 2.3f + f * 3.4f) * f * f * altura * 0.2f
            val x0 = (cx + dx - meia).roundToInt()
            val x1 = (cx + dx + meia).roundToInt()
            for (x in x0..x1) {
                val n = abs(x - cx - dx) / (meia + 0.6f)
                val v = (1f - n) * (1f - f * 0.72f)
                // A beira se rasga em línguas que mudam sem parar.
                if (n > 0.55f && ruido(x + semente, j - passo, 71).mod(5) < 2) continue
                p.ponto(x, base - j, cores[if (v > 0.6f) 4 else if (v > 0.38f) 3 else if (v > 0.18f) 2 else 1])
            }
        }
    }

    /** As fagulhas de um incêndio inteiro, subindo pela tela com o vento. */
    fun fagulhas(p: Pincel, t: Float, largura: Int, altura: Int, camera: Camera, quantas: Int = 44) {
        for (i in 0 until quantas) {
            val vida = 2.2f + 1.8f * Cinema.sorte(i, 91)
            val k = ((t + 7f * Cinema.sorte(i, 92)) / vida) % 1f
            val volta = ((t + 7f * Cinema.sorte(i, 92)) / vida).toInt()
            val x = (Cinema.sorte(i, 93 + volta) * (largura + 60) - 30 + k * 26f + sin(t * 2.2f + i) * 5f - camera.esquerda * 0.15f).mod(largura + 40f) - 20f
            val y = altura + 6f - k * (altura * (0.7f + 0.5f * Cinema.sorte(i, 94)))
            val cor = if (k < 0.35f) CORES[3] else if (k < 0.7f) CORES[2] else CORES[1]
            val a = (255 * (1f - k)).toInt()
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(cor, a))
            p.halo(x, y, 5f, cor, 0.4f * (1f - k))
            if (i % 3 == 0 && k < 0.6f) p.ponto(x.roundToInt() + 1, y.roundToInt(), Cor.comAlfa(cor, a / 2))
            if (i % 7 == 0 && k < 0.5f) {
                p.ponto(x.roundToInt(), y.roundToInt() - 1, Cor.comAlfa(cor, a))
                p.ponto(x.roundToInt() + 1, y.roundToInt() - 1, Cor.comAlfa(cor, a))
            }
        }
    }

    /** Um rolo de fumaça que sobe de ([x], [y]) e se abre. */
    fun fumaca(p: Pincel, x: Int, y: Int, t: Float, semente: Int, forca: Float = 1f) {
        for (k in 0 until 4) {
            val f = (t * 0.34f + k / 4f + semente * 0.17f) % 1f
            val fx = x + (sin(f * 5f + semente) * 3f + f * 12f).roundToInt()
            val fy = y - (f * 34f).roundToInt()
            p.circuloCheio(fx, fy, 1 + (f * 5f).toInt(), Cor.comAlfa(FUMACA, (105 * forca * (1f - f)).toInt()))
        }
    }

    /** A coluna de fumaça de uma casa que queima: rolos grandes que sobem, se juntam e tombam com o vento. */
    fun colunaDeFumaca(p: Pincel, x: Int, y: Int, t: Float, semente: Int, forca: Float = 1f) {
        for (k in 0 until 9) {
            val f = (t * 0.2f + k / 9f + semente * 0.13f) % 1f
            val fx = x + (sin(f * 4f + semente + k) * 4f + f * f * 34f).roundToInt()
            val fy = y - (f * 74f).roundToInt()
            val r = 2 + (f * 9f).toInt()
            val a = (150 * forca * minOf(1f, f * 6f) * (1f - f)).toInt()
            p.circuloCheio(fx, fy, r, Cor.comAlfa(FUMACA, a))
            p.circuloCheio(fx - r / 3, fy - r / 3, r / 2, Cor.comAlfa(FUMACA_CLARA, a / 2))
        }
    }

    private val FUMACA = Cor.rgb(0x2C2430)
    private val FUMACA_CLARA = Cor.rgb(0x5C5060)
}

/**
 * Os focos de um incêndio num mapa: todos os telhados em volta, as copas e o trigo mais perto do herói. São sempre os
 * mesmos para o mesmo lugar. Só o que está à vista da câmera se desenha e ilumina.
 */
internal class Focos(mapa: MapaRegiao, private val centroX: Int, private val centroY: Int) {
    class Foco(val x: Int, val y: Int, val base: Int, val altura: Float, val semente: Int, val deCasa: Boolean = false)

    val lista: List<Foco>

    init {
        val todos = mutableListOf<Foco>()
        fun perto(x: Int, y: Int, ate: Int) = abs(x - centroX) < ate && abs(y - centroY) < ate
        for (o in mapa.objetos) {
            val s = o.sprite
            val casa = o.tipo == TipoDeObjeto.CASA
            if (!perto(o.x + s.largura / 2, o.baseY, if (casa) 330 else 190)) continue
            val quantas = when (o.tipo) {
                TipoDeObjeto.CASA -> 3 + s.largura / 16
                TipoDeObjeto.ARVORE -> if (ruido(o.coluna, o.linha, 17).mod(3) == 0) 3 else 0
                else -> 0
            }
            for (k in 0 until quantas) {
                val semente = o.coluna * 31 + o.linha * 7 + k
                val sx = (((k + 0.5f + (Cinema.sorte(semente, 6) - 0.5f) * 0.5f) / quantas) * s.largura).toInt().coerceIn(0, s.largura - 1)
                // O alto do desenho nesta coluna: a chama nasce no telhado, não no ar.
                val topo = (0 until s.altura).firstOrNull { s[sx, it] ushr 24 == 0xFF } ?: continue
                val alto = if (casa) 15f + 11f * Cinema.sorte(semente, 3) else 11f + 8f * Cinema.sorte(semente, 3)
                val desce = if (casa) 4 + (9 * Cinema.sorte(semente, 4)).toInt() else 5 + (8 * Cinema.sorte(semente, 4)).toInt()
                todos += Foco(o.x + sx, o.y + topo + desce, o.baseY + 1, alto, semente, casa)
            }
        }
        for (l in 0 until mapa.terreno.linhas) for (c in 0 until mapa.terreno.colunas) {
            if (mapa.terreno[c, l] != Solo.TRIGO || ruido(c, l, 23).mod(4) != 0) continue
            val x = c * TILE + 8
            val y = l * TILE + 13
            // Em volta dos pés do herói sobra um claro: ele está de pé no meio do fogo, não dentro dele.
            if (perto(x, y, 170) && (abs(x - centroX) > 20 || abs(y - centroY) > 14)) todos += Foco(x, y, y, 9f + 7f * Cinema.sorte(c * 13 + l, 5), c * 13 + l)
        }
        lista = todos
    }

    /** Os focos que a [camera] vê, com uma folga em volta. */
    private fun aVista(camera: Camera, largura: Int, altura: Int, folga: Int = 26): List<Foco> = lista.filter { f ->
        f.x - camera.esquerda in -folga..largura + folga && f.y - camera.topo in -folga..altura + folga
    }

    /** As luzes dos maiores focos à vista, para abrir o escuro da noite. */
    fun lumes(camera: Camera, largura: Int, altura: Int, forca: Float): List<Lume> {
        if (forca <= 0.05f) return emptyList()
        return aVista(camera, largura, altura, 40).sortedByDescending { it.altura }.take(12)
            .map { Lume(it.x, it.y - 5, Cor.rgb(0xF07828), ((26 + it.altura * 0.8f) * forca).toInt()) }
    }

    /** Cada labareda na fila de quem está mais na frente. As que cobririam alguém por trás ficam de fora. */
    fun atores(p: Pincel, t: Float, camera: Camera, largura: Int, altura: Int, gente: List<EmCena>, forca: Float = 1f): List<Ator> {
        if (forca <= 0.05f) return emptyList()
        return aVista(camera, largura, altura).mapNotNull { f ->
            val cobre = gente.any { abs(it.x - f.x) < 9f && f.base < it.y && f.y > it.y - it.alto - 2 && f.y - f.altura < it.y }
            if (cobre) null else Ator(f.base) { Fogo.labareda(p, f.x, f.y, f.altura * forca, t, f.semente) }
        }
    }

    /** A fumaça de cada casa em chamas e a de uma ou outra árvore. */
    fun fumacas(p: Pincel, t: Float, camera: Camera, largura: Int, altura: Int, forca: Float) {
        for (f in aVista(camera, largura, altura, 60)) {
            if (f.deCasa && f.semente % 3 == 0) Fogo.colunaDeFumaca(p, f.x, f.y - (f.altura * forca).toInt(), t, f.semente, forca)
            else if (!f.deCasa && f.altura > 14f) Fogo.fumaca(p, f.x, f.y - (f.altura * forca).toInt(), t, f.semente, forca)
        }
    }
}

/** A luz viva das cenas da história: o dia com as nuvens passando, o sol baixo, a noite, a vila em chamas. */
internal object LuzViva {
    private val OURO = Cor.rgb(0xFFD070)
    private val AZUL_DA_NOITE = Cor.rgb(0x0A1238)
    private val ROXO_DO_FOGO = Cor.rgb(0x200A1C)

    /**
     * Começa a luz de um quadro da cena. [luzes] são os focos de luz dela (as chamas, uma fogueira) e ([hx], [hy]), o
     * herói no mapa: a noite nunca o esconde. O fogo tem o tempo dele, [doFogo], que pode parar, e o tamanho do
     * incêndio, [fogo], de 0 a 1. No entardecer, [noite] diz o quanto o sol já se pôs.
     */
    fun comecar(
        l: CamadaDeLuz, iluminacao: Iluminacao, luz: Luz, mapa: MapaRegiao, t: Float, doFogo: Float, largura: Int, altura: Int, camera: Camera,
        luzes: List<Lume>, hx: Int, hy: Int, fogo: Float = 1f, noite: Float = 0f,
    ) {
        val amb = mapa.ambientacao
        val doHeroi = Lume(hx, hy - 10, 0, 46)
        when (luz) {
            Luz.DIA -> {
                // Numa conversa, a caverna é mais escura do que no passeio: a luz fica em quem está em cena.
                val escuro = if (mapa.interior && amb.penumbra > 0) minOf(170, amb.penumbra + 44) else amb.penumbra
                iluminacao.comecar(l, camera, largura, altura, t, clima(mapa), escuro)
                iluminacao.acender(l, amb.lumes + luzes + doHeroi, t, escuro)
            }
            Luz.ENTARDECER -> {
                val veu = (70 * noite).toInt()
                iluminacao.comecar(l, camera, largura, altura, t, Clima.LIMPO, veu, AZUL_DA_NOITE, vinheta = 0.3f, ceu = LuzDoCeu.entre(LuzDoCeu.ENTARDECER, LuzDoCeu.CREPUSCULO, noite))
                iluminacao.acender(l, amb.lumes + luzes + (if (noite > 0.3f) listOf(doHeroi) else emptyList()), t, 60 + (90 * noite).toInt())
            }
            Luz.NOITE -> {
                iluminacao.comecar(l, camera, largura, altura, t, Clima.VAGALUMES, 118, AZUL_DA_NOITE, vinheta = 0.36f, ceu = LuzDoCeu.NOITE)
                iluminacao.acender(l, amb.lumes + luzes + doHeroi, t, 150)
            }
            Luz.CHAMAS, Luz.FEIXE -> {
                iluminacao.comecar(
                    l, camera, largura, altura, doFogo, Clima.VAGALUMES, 126, Cor.misturar(AZUL_DA_NOITE, ROXO_DO_FOGO, fogo), vinheta = 0.34f, ceu = LuzDoCeu.NOITE,
                )
                iluminacao.acender(l, amb.lumes + luzes + doHeroi, doFogo, 150)
                if (fogo > 0.05f) clarao(l, doFogo, altura, camera, fogo)
            }
        }
    }

    /** O ar da cena, por cima do mundo já iluminado: as nuvens não aparecem, os vagalumes e as fagulhas sim. */
    fun porCima(p: Pincel, luz: Luz, mapa: MapaRegiao, t: Float, doFogo: Float, largura: Int, altura: Int, camera: Camera, fogo: Float) {
        when (luz) {
            Luz.DIA -> Ambiente.clima(p, clima(mapa), t, largura, altura, camera)
            Luz.ENTARDECER -> poeiraDeOuro(p, t, largura, altura, camera)
            Luz.NOITE -> Ambiente.clima(p, Clima.VAGALUMES, t, largura, altura, camera)
            Luz.CHAMAS, Luz.FEIXE -> {
                if (fogo > 0.05f) Fogo.fagulhas(p, doFogo, largura, altura, camera, (44 * fogo).toInt())
                // Apagado o incêndio, sobra a noite, com os vagalumes dela.
                if (fogo < 0.5f) Ambiente.clima(p, Clima.VAGALUMES, t, largura, altura, camera)
            }
        }
    }

    /** Numa conversa, o dia limpo também tem as suas nuvens. */
    private fun clima(mapa: MapaRegiao): Clima =
        if (mapa.ambientacao.clima == Clima.LIMPO && !mapa.interior) Clima.NUVENS else mapa.ambientacao.clima

    /** O pó dourado que boia no fim da tarde. */
    private fun poeiraDeOuro(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        for (i in 0 until 22) {
            val x = (Cinema.sorte(i, 41) * (largura + 20) + t * (3f + 4f * Cinema.sorte(i, 42)) - c.esquerda).mod(largura + 20f) - 10f
            val y = (Cinema.sorte(i, 43) * (altura + 20) - t * (2f + 3f * Cinema.sorte(i, 44)) - c.topo).mod(altura + 20f) - 10f
            val f = sin(t * (1.1f + Cinema.sorte(i, 45)) + i * 1.9f)
            if (f <= 0f) continue
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(OURO, (235 * f).toInt()))
            if (i % 4 == 0) p.ponto(x.roundToInt() + 1, y.roundToInt(), Cor.comAlfa(OURO, (110 * f).toInt()))
            p.halo(x, y, 6f, OURO, 0.3f * f)
        }
    }

    /** O clarão laranja do incêndio, que sobe e desce nas beiras de baixo. */
    private fun clarao(l: CamadaDeLuz, t: Float, altura: Int, camera: Camera, fogo: Float) {
        val forca = (0.4f + 0.06f * sin(t * 7f) + 0.04f * sin(t * 17f)) * fogo
        l.clarear(Fogo.CORES[2]) { _, y ->
            val k = ((y - camera.topo) / altura.toFloat() - 0.5f) * 2f
            if (k <= 0f) 0f else k * k * forca
        }
    }
}
