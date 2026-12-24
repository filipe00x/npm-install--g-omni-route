package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Parte
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Uma conversa da história em cena: o cartão do capítulo, quando ela abre um; o plano de abertura, com o nome da cena
 * e o lugar; e as falas, com a câmera mais perto e a caixa de texto (que quem conversa desenha por cima). O [palco]
 * guarda quem está em cena e o que cada um faz.
 */
class CenaViva(
    private val ap: Aparelho,
    val palco: Palco,
    private val luz: Luz,
    capitulo: Parte? = null,
    private val titulo: Chegada? = null,
) {
    /** Em que altura a cena está. */
    enum class Momento { CAPITULO, LUGAR, FALAS }

    var momento = if (capitulo != null) Momento.CAPITULO else if (titulo != null) Momento.LUGAR else Momento.FALAS
        private set

    private val cartao = capitulo?.let(::CartaoDeCapitulo)

    /** Segundos neste momento. */
    private var t = 0f

    /** Se a conversa começou com o plano de abertura: aí a câmera desce até o lugar dela. */
    private val abriu = titulo != null

    private val mapa get() = palco.mapa
    private val vida = VidaDoMapa(palco.mapa)
    private val iluminacao = Iluminacao(palco.mapa)
    private val focos by lazy { Focos(palco.mapa, palco.heroi.x.roundToInt(), palco.heroi.y.roundToInt()) }
    private val emChamas get() = luz == Luz.CHAMAS || luz == Luz.FEIXE

    /** O quanto a caixa de texto já abriu, de 0 a 1. */
    val abre: Float get() = if (momento != Momento.FALAS) 0f else Cinema.fase(t, 0.05f, ABRE)

    /** Se as falas já podem se escrever. */
    val falando: Boolean get() = momento == Momento.FALAS && t >= ABRE

    /** Um toque antes das falas: pula o cartão do capítulo ou o plano de abertura. Devolve se pulou algum. */
    fun pular(): Boolean {
        if (momento == Momento.FALAS) return false
        proximo()
        return true
    }

    private fun proximo() {
        momento = if (momento == Momento.CAPITULO && titulo != null) Momento.LUGAR else Momento.FALAS
        t = 0f
    }

    fun atualizar(dt: Float, escrevendo: Boolean) {
        t += dt
        when (momento) {
            Momento.CAPITULO -> {
                if (t >= cartao!!.duracao) proximo()
                return
            }
            Momento.LUGAR -> if (t >= titulo!!.duracao - 0.35f) proximo()
            Momento.FALAS -> Unit
        }
        palco.atualizar(dt, escrevendo)
    }

    /** Se há um mundo na tela: no cartão do capítulo, não. */
    val temMundo: Boolean get() = momento != Momento.CAPITULO

    /** O que vai por cima do mundo ([desenharMundo]), sem a caixa: no celular, o painel dela cobre o resto. */
    fun desenhar(p: Pincel) {
        if (momento == Momento.CAPITULO) {
            cartao!!.desenhar(p, ap, t)
            return
        }
        porCima(p)
        if (momento == Momento.LUGAR) titulo?.desenhar(p, ap, t)
        // Depois do cartão, a cena clareia do preto.
        if (cartao != null && momento == Momento.LUGAR && t < 0.4f) {
            Cinema.camada(p, ap.largura, ap.altura, Paleta.PRETO, 1f - t / 0.4f)
        }
    }

    /** A câmera de agora: na abertura o herói fica no meio da tela; nas falas, em cima da caixa. */
    private fun camera(): Camera {
        val perto = if (momento != Momento.FALAS) 0f else if (abriu) Cinema.macio(Cinema.fase(t, 0f, 0.45f)) else 1f
        val longe = ap.altura * 58 / 100
        val telaY = (longe + (TelaDialogo.yDoHeroi(ap) - longe) * perto).roundToInt()
        val (fx, fy) = palco.focoDaCamera()
        return Camera.focada(mapa, fx, fy, ap.largura, ap.altura, ap.largura / 2, telaY)
    }

    /** O ponto da tela em que estão agora os pés de [e]. */
    internal fun naTela(e: EmCena): Pair<Int, Int> {
        val cam = camera()
        return e.x.roundToInt() - cam.esquerda to (e.y - e.noAr()).roundToInt() - cam.topo
    }

    /** A camada do mundo: o mapa com quem está em cena e a luz dele, em pixels do tamanho dos da interface. */
    fun desenharMundo(p: Pincel) {
        val w = p.alvo.largura
        val h = p.alvo.altura
        val cam = camera()
        val tempo = palco.t
        val doFogo = palco.tempoDoFogo
        val noFeixe = luz == Luz.FEIXE
        val gente = palco.emCena + palco.heroi
        p.retangulo(0, 0, w, h, Paleta.PRETO)
        p.luz?.let { l ->
            val luzes = if (emChamas) focos.lumes(cam, w, h, palco.fogo.valor) else emptyList()
            LuzViva.comecar(
                l, iluminacao, luz, mapa, tempo, doFogo, w, h, cam, luzes + palco.luzes, palco.heroi.x.roundToInt(), palco.heroi.y.roundToInt(),
                palco.fogo.valor, palco.noite.valor,
            )
            for (e in gente) if (e.visivel && !e.voa) iluminacao.sombraDeQuemAnda(l, e.x, e.y)
        }
        VistaDoMapa.desenhar(
            p, mapa, 0, 0, w, h, cam, heroi = null,
            noChao = { q ->
                vida.noChao(q, doFogo, w, h, cam)
                palco.sombras(q)
            },
            atores = palco.atores(p, comHeroi = !noFeixe) + vida.atores(p, doFogo, w, h, cam) +
                (if (emChamas) focos.atores(p, doFogo, cam, w, h, gente, palco.fogo.valor) else emptyList()),
            porCima = { q ->
                vida.porCima(q, doFogo, w, h, cam)
                if (emChamas && palco.fogo.valor > 0.05f) focos.fumacas(q, doFogo, cam, w, h, palco.fogo.valor)
            },
            trocar = { o -> palco.trocas[o.sprite]?.invoke() ?: vida.aoVento(o, doFogo) },
            tempo = doFogo,
        )
        if (noFeixe) feixe(p, cam, w, h)
        if (palco.memoria.valor > 0f) lembranca(p, w, h, palco.memoria.valor)
    }

    /** Por cima da luz: o que brilha por si (as fagulhas, as magias da cena), as lembranças e os balões. */
    private fun porCima(p: Pincel) {
        val w = ap.largura
        val h = ap.altura
        val cam = camera()
        LuzViva.porCima(p, luz, mapa, palco.t, palco.tempoDoFogo, w, h, cam, palco.fogo.valor)
        if (luz == Luz.FEIXE) poDeLuz(p, cam)
        p.deslocado(-cam.esquerda, -cam.topo) {
            palco.lembrancas(p)
            p.brilhando(0.8f) { for (e in palco.efeitos) if (e.camada == CamadaDoPalco.LUZ) e.desenho(p, palco.t - e.inicio) }
            palco.baloes(p)
        }
        if (palco.clarao.valor > 0f) Cinema.camada(p, w, h, Paleta.BRANCO, palco.clarao.valor)
    }

    /** A meia largura do facho da Deusa no chão, em pixels. */
    private fun meiaDoFeixe(): Float =
        15f * Cinema.suave(palco.feixe.valor) * (1f + 0.05f * sin(palco.t * 2.4f)) * (1f - 0.55f * palco.zanga.valor)

    /**
     * A luz da Deusa: o mundo parado perde a cor, menos dentro do facho que desce sobre o herói. O herói vem por
     * último, com as cores dele: é ele que está iluminado.
     */
    private fun feixe(p: Pincel, cam: Camera, w: Int, h: Int) {
        val aberto = palco.feixe.valor
        val parado = palco.parado.valor
        val hx = palco.heroi.x.roundToInt() - cam.esquerda
        val hy = palco.heroi.y.roundToInt() - cam.topo
        val meia = meiaDoFeixe()
        // O facho abre um pouco para baixo e se apaga aos poucos nas beiras.
        fun dentro(x: Int, y: Int): Float {
            if (aberto <= 0f || y > hy + 5) return 0f
            val largo = meia * (0.72f + 0.42f * (y / hy.coerceAtLeast(1).toFloat()).coerceAtMost(1f))
            return (1f - (abs(x + 0.5f - hx) - largo) / 6f).coerceIn(0f, 1f)
        }
        if (parado > 0.01f) p.filtrar(0, 0, w, h) { cor, x, y ->
            val cinza = (Cor.vermelho(cor) * 3 + Cor.verde(cor) * 6 + Cor.azul(cor)) / 10
            val frio = Cor.rgb(((cinza * 62 / 100) shl 16) or ((cinza * 74 / 100) shl 8) or minOf(255, cinza * 104 / 100 + 14))
            Cor.misturar(cor, frio, parado * 0.88f * (1f - dentro(x, y)))
        }
        p.luz?.let { l ->
            val tempo = palco.t
            l.abrir { x, y -> dentro(x - cam.esquerda, y - cam.topo) * 0.8f }
            l.clarear(if (palco.zanga.valor > 0.3f) LUZ_ZANGADA else LUZ) { x, y ->
                val f = dentro(x - cam.esquerda, y - cam.topo)
                if (f <= 0f) 0f else f * (0.3f + 0.05f * sin(x * 0.35f + tempo * 2f))
            }
            // A poça de luz no chão e o halo do herói.
            l.luz(palco.heroi.x, palco.heroi.y - 8f, 40f * aberto, LUZ, 1f, 0.25f)
        }
        p.deslocado(-cam.esquerda, -cam.topo) { palco.desenharHeroi(p) }
    }

    /** O pó de luz que desce devagar pelo facho, as penas e a borda da poça de luz. */
    private fun poDeLuz(p: Pincel, cam: Camera) {
        val aberto = palco.feixe.valor
        if (aberto <= 0f) return
        val hx = palco.heroi.x.roundToInt() - cam.esquerda
        val hy = palco.heroi.y.roundToInt() - cam.topo
        val t = palco.t
        val meia = meiaDoFeixe()
        val cores = if (palco.zanga.valor > 0.3f) CORES_DA_ZANGA else CORES_DA_LUZ
        for (i in 0 until 26) {
            val f = (t * (0.12f + 0.12f * Cinema.sorte(i, 21)) + Cinema.sorte(i, 22)) % 1f
            val x = hx + ((Cinema.sorte(i, 23) - 0.5f) * 2f * meia * 0.9f + sin(t * 1.7f + i) * 2f).roundToInt()
            val y = (f * (hy + 2)).roundToInt()
            val a = (255 * aberto * minOf(1f, f * 5f, (1f - f) * 5f)).toInt()
            if (i % 5 == 0) pena(p, x, y, t + i, Cor.comAlfa(Paleta.BRANCO, a)) else p.ponto(x, y, Cor.comAlfa(cores[if (i % 3 == 0) 4 else 3], a))
        }
        Cinema.anel(p, hx, hy + 1, meia * 1.05f, meia * 0.36f, 1f, Cor.comAlfa(cores[4], (150 * aberto).toInt()))
    }

    /** O mundo de agora recua para a lembrança aparecer: perde a cor e escurece nas beiras. */
    private fun lembranca(p: Pincel, w: Int, h: Int, forca: Float) {
        p.filtrar(0, 0, w, h) { cor, x, y ->
            val dx = (x - w / 2) / (w * 0.5f)
            val dy = (y - h * 0.3f) / (h * 0.5f)
            val luz = (Cor.vermelho(cor) * 3 + Cor.verde(cor) * 6 + Cor.azul(cor)) / 10
            val frio = Cor.rgb(((luz * 42 / 100) shl 16) or ((luz * 58 / 100 + 6) shl 8) or (luz * 70 / 100 + 18))
            val k = (0.62f + (dx * dx + dy * dy) * 0.3f).coerceAtMost(0.95f) * forca
            Cor.misturar(cor, frio, k)
        }
    }

    private fun pena(p: Pincel, x: Int, y: Int, t: Float, cor: Int) {
        val v = (t * 2f).toInt().mod(2)
        p.ponto(x, y, cor)
        p.ponto(x + 1, y - v, cor)
        p.ponto(x + 2, y - 1, cor)
        p.ponto(x + 3, y - 1 - v, cor)
    }

    companion object {
        /** Segundos que a caixa leva para abrir. */
        const val ABRE = 0.24f

        /** Segundos do plano de abertura de uma cena, com o nome dela. */
        const val ABERTURA = 2.7f

        private val LUZ = Cor.rgb(0xFFE498)
        private val LUZ_ZANGADA = Cor.rgb(0xF85038)
        private val CORES_DA_LUZ = Cinema.OURO
        private val CORES_DA_ZANGA = intArrayOf(Cor.rgb(0x300408), Cor.rgb(0x801018), Cor.rgb(0xD03020), Cor.rgb(0xF86848), Cor.rgb(0xFFC8A8))
    }
}
