package io.github.filipe00x.rpg.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.os.Build
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.jogo.Evento
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.telas.Aparelho
import kotlin.math.abs
import kotlin.math.min

/**
 * A tela do jogo: desenha os quadros do [Jogo] ampliados sem suavizar, a 30 quadros por segundo, e passa
 * a ele os toques e a coroa. No relógio, deslizar da borda esquerda para a direita é o "voltar".
 *
 * Para poupar bateria, a tela só é redesenhada quando a imagem do jogo muda: num menu parado, o Android
 * não redesenha nada.
 *
 * O [Jogo] nasce quando a tela sabe o próprio tamanho (e, no celular, as barras do sistema). Se o tamanho
 * mudar depois, ele renasce da última partida salva.
 */
class TelaDoJogo(
    context: Context,
    private val relogio: Boolean,
    /** A última partida salva, em texto. */
    private var salvo: String?,
    private val atender: (Evento) -> Unit,
    private val voltar: () -> Unit,
) : View(context), Choreographer.FrameCallback {

    var jogo: Jogo? = null
        private set
    private var ap: Aparelho? = null

    private var barraDeCima = 0
    private var barraDeBaixo = 0

    /** Uma camada do quadro: o bitmap dela e o que está nele, para saber se o quadro novo mudou alguma coisa. */
    private class Camada(largura: Int, altura: Int) {
        val bitmap: Bitmap = Bitmap.createBitmap(largura, altura, Bitmap.Config.ARGB_8888)
        val copia = IntArray(largura * altura)
    }

    /** O mundo numa escala (a do mapa, a da luta e a das cenas têm tamanhos diferentes), com as duas imagens da luz. */
    private class Mundo(val imagem: Camada, val vezes: Camada?, val mais: Camada?)

    private var tela: Camada? = null
    private val mundos = mutableMapOf<Int, Mundo>()
    private var temMundo = false
    private var escalaDoMundo = 0

    /** Onde a luz começa, em pixels da tela: até uma célula dela antes do canto. */
    private var luzX = 0
    private var luzY = 0

    /** Passa o próximo quadro para os bitmaps mesmo se ele parecer igual (o jogo ou os bitmaps são novos). */
    private var forcar = true
    private val pincel = Paint().apply {
        isFilterBitmap = false
        isAntiAlias = false
        isDither = false
    }

    /** A luz é ampliada macia: primeiro multiplica as cores do mundo, depois soma o clarão. */
    private val pincelQueMultiplica = Paint().apply {
        isFilterBitmap = true
        xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
    }
    private val pincelQueSoma = Paint().apply {
        isFilterBitmap = true
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
    private val origem = Rect()
    private val destino = Rect()

    private var rodando = false
    private var ultimoQuadro = 0L

    /** O deslizar da borda (só no relógio): onde o dedo encostou, e se o gesto já virou "voltar". */
    private var bordaX = -1f
    private var bordaY = 0f
    private var gestoDeVoltar = false

    /** A coroa: o que sobra de um giro contínuo até completar um passo. */
    private var giro = 0f

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        setBackgroundColor(Color.BLACK)
    }

    /** A última partida salva, guardada também aqui para o jogo renascer se a tela mudar. */
    fun salvou(texto: String) {
        salvo = texto
    }

    fun definirNome(nome: String) {
        jogo?.definirNome(nome)
    }

    // ---- O tamanho e as barras do sistema -------------------------------------------------------

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        if (!relogio) {
            val (cima, baixo) = if (Build.VERSION.SDK_INT >= 30) {
                val barras = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                barras.top to barras.bottom
            } else {
                @Suppress("DEPRECATION")
                insets.systemWindowInsetTop to insets.systemWindowInsetBottom
            }
            if (cima != barraDeCima || baixo != barraDeBaixo) {
                barraDeCima = cima
                barraDeBaixo = baixo
                criarJogo()
            }
        }
        return insets
    }

    override fun onSizeChanged(w: Int, h: Int, antigoW: Int, antigoH: Int) {
        super.onSizeChanged(w, h, antigoW, antigoH)
        criarJogo()
    }

    private fun criarJogo() {
        if (width <= 0 || height <= 0) return
        val novo = if (relogio) {
            Aparelho.relogio(min(width, height))
        } else {
            Aparelho.celular(width, height, barraDeStatusPx = barraDeCima, barraDeGestosPx = barraDeBaixo)
        }
        val atual = ap
        if (atual != null && atual.larguraPx == novo.larguraPx && atual.alturaPx == novo.alturaPx &&
            atual.margemTopo == novo.margemTopo && atual.margemBase == novo.margemBase
        ) {
            return
        }
        ap = novo
        jogo = Jogo(novo, salvo)
        tela = Camada(novo.largura, novo.altura)
        mundos.clear()
        forcar = true
        if (preparar()) invalidate()
    }

    // ---- O laço dos quadros -----------------------------------------------------------------------

    fun continuar() {
        if (rodando) return
        rodando = true
        ultimoQuadro = 0L
        forcar = true
        Choreographer.getInstance().postFrameCallback(this)
    }

    /** O app saiu da frente: o jogo para, e a luta abre a pausa para não continuar de surpresa. */
    fun pausar() {
        rodando = false
        Choreographer.getInstance().removeFrameCallback(this)
        val j = jogo ?: return
        j.cancelar()
        if (j.emLuta) j.voltar()
        tratarEventos(j)
        if (preparar()) invalidate()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!rodando) return
        Choreographer.getInstance().postFrameCallback(this)
        val j = jogo ?: return
        if (ultimoQuadro != 0L) {
            val dt = (frameTimeNanos - ultimoQuadro) / 1e9f
            // 30 quadros por segundo: numa tela de 60 Hz, um quadro a cada dois.
            if (dt < MEIO_QUADRO) return
            j.atualizar(dt)
        }
        ultimoQuadro = frameTimeNanos
        tratarEventos(j)
        keepScreenOn = j.emLuta
        if (preparar()) invalidate()
    }

    private fun tratarEventos(j: Jogo) {
        for (e in j.tirarEventos()) {
            if (e is Evento.Salvar) salvo = e.texto
            atender(e)
        }
    }

    // ---- O desenho --------------------------------------------------------------------------------

    /**
     * Pede o quadro ao jogo e o passa para os bitmaps. Diz se algo mudou desde o último quadro: se nada
     * mudou, a tela não precisa ser redesenhada.
     */
    private fun preparar(): Boolean {
        val j = jogo ?: return false
        val daTela = tela ?: return false
        val q = j.quadro()
        val mundo = q.mundo
        var mudou = forcar || (mundo != null) != temMundo
        forcar = false
        temMundo = mundo != null
        if (mundo != null) {
            val luz = q.luz
            val m = mundos.getOrPut(q.escalaDoMundo) {
                Mundo(Camada(mundo.largura, mundo.altura), luz?.let { Camada(it.largura, it.altura) }, luz?.let { Camada(it.largura, it.altura) })
            }
            if (escalaDoMundo != q.escalaDoMundo) {
                escalaDoMundo = q.escalaDoMundo
                mudou = true
            }
            if (copiar(mundo, m.imagem, opaca = true, sempre = mudou)) mudou = true
            if (luz != null && m.vezes != null && m.mais != null) {
                val x = (luz.x0 - luz.cameraX) * escalaDoMundo
                val y = (luz.y0 - luz.cameraY) * escalaDoMundo
                if (x != luzX || y != luzY) {
                    luzX = x
                    luzY = y
                    mudou = true
                }
                if (copiar(luz.vezes, m.vezes, opaca = true, sempre = mudou)) mudou = true
                if (copiar(luz.mais, m.mais, opaca = true, sempre = mudou)) mudou = true
            }
        }
        if (copiar(q.tela, daTela, opaca = mundo == null, sempre = mudou)) mudou = true
        return mudou
    }

    /**
     * Passa a imagem do jogo para a [camada], se ela mudou (ou [sempre]). As de baixo vão opacas; a interface por cima
     * do mundo, com o alfa. Diz se mudou.
     */
    private fun copiar(img: Imagem, camada: Camada, opaca: Boolean, sempre: Boolean): Boolean {
        val px = img.pixels
        val copia = camada.copia
        val mascara = if (opaca) OPACO else 0
        var mudou = sempre
        for (i in copia.indices) {
            val c = px[i] or mascara
            if (copia[i] != c) {
                copia[i] = c
                mudou = true
            }
        }
        if (mudou) camada.bitmap.setPixels(copia, 0, img.largura, 0, 0, img.largura, img.altura)
        return mudou
    }

    override fun onDraw(canvas: Canvas) {
        val a = ap ?: return
        val daTela = tela ?: return
        val m = mundos[escalaDoMundo]
        if (temMundo && m != null) {
            desenhar(canvas, m.imagem.bitmap, 0, 0, escalaDoMundo, pincel)
            val porCelula = escalaDoMundo * CamadaDeLuz.CELULA
            m.vezes?.let { desenhar(canvas, it.bitmap, luzX, luzY, porCelula, pincelQueMultiplica) }
            m.mais?.let { desenhar(canvas, it.bitmap, luzX, luzY, porCelula, pincelQueSoma) }
        } else {
            canvas.drawColor(Color.BLACK)
        }
        desenhar(canvas, daTela.bitmap, a.sobraX, a.sobraY, a.escala, pincel)
    }

    /** O bitmap [b] inteiro, ampliado [vezes] vezes, com o canto em ([x], [y]). */
    private fun desenhar(canvas: Canvas, b: Bitmap, x: Int, y: Int, vezes: Int, pincel: Paint) {
        origem.set(0, 0, b.width, b.height)
        destino.set(x, y, x + b.width * vezes, y + b.height * vezes)
        canvas.drawBitmap(b, origem, destino, pincel)
    }

    // ---- Os toques, a coroa e o voltar ---------------------------------------------------------------

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val j = jogo ?: return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                gestoDeVoltar = false
                bordaX = if (relogio && e.x < width * BORDA) e.x else -1f
                bordaY = e.y
                j.apertar(e.getPointerId(0), e.x, e.y)
            }
            MotionEvent.ACTION_POINTER_DOWN -> if (!gestoDeVoltar) {
                val i = e.actionIndex
                j.apertar(e.getPointerId(i), e.getX(i), e.getY(i))
            }
            MotionEvent.ACTION_MOVE -> if (!gestoDeVoltar) {
                if (bordaX >= 0f && e.pointerCount == 1) {
                    val dx = e.x - bordaX
                    if (dx > width * DESLIZE && abs(e.y - bordaY) < dx) {
                        gestoDeVoltar = true
                        j.cancelar()
                        voltar()
                        return true
                    }
                }
                for (i in 0 until e.pointerCount) j.arrastar(e.getPointerId(i), e.getX(i), e.getY(i))
            }
            MotionEvent.ACTION_POINTER_UP -> if (!gestoDeVoltar) {
                val i = e.actionIndex
                j.soltar(e.getPointerId(i), e.getX(i), e.getY(i))
            }
            MotionEvent.ACTION_UP -> {
                if (!gestoDeVoltar) j.soltar(e.getPointerId(0), e.x, e.y)
                gestoDeVoltar = false
                bordaX = -1f
            }
            MotionEvent.ACTION_CANCEL -> {
                j.cancelar()
                gestoDeVoltar = false
                bordaX = -1f
            }
        }
        tratarEventos(j)
        return true
    }

    /** A coroa e a moldura giratória do relógio (e a rodinha do mouse, no celular). */
    override fun onGenericMotionEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_SCROLL) {
            val j = jogo ?: return false
            // Girar no sentido do relógio rola para baixo: o eixo fica negativo.
            giro -= e.getAxisValue(MotionEvent.AXIS_SCROLL)
            var passos = 0
            while (giro >= 1f) {
                passos++
                giro -= 1f
            }
            while (giro <= -1f) {
                passos--
                giro += 1f
            }
            if (passos != 0) {
                j.girar(passos)
                tratarEventos(j)
            }
            return true
        }
        return super.onGenericMotionEvent(e)
    }

    companion object {
        private const val OPACO = 0xFF shl 24

        /** Pula o vsync se o último quadro foi há menos que isso (a 60 Hz, sobra um quadro a cada dois). */
        private const val MEIO_QUADRO = 1f / 40f

        /** O deslizar de voltar começa na borda esquerda (esta fração da largura) e anda esta outra fração. */
        private const val BORDA = 0.14f
        private const val DESLIZE = 0.22f
    }
}
