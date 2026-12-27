package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Passos
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.BandoNoMapa
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.jogo.Exploracao
import io.github.filipe00x.rpg.jogo.Interesse
import io.github.filipe00x.rpg.jogo.MoradorNoMapa
import io.github.filipe00x.rpg.mundo.Lume
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Os quadros de alguém andando no mapa, de frente e de costas (4 de cada: parado, um passo, parado, o
 * outro passo), com os pés em ([pesX], [pesY]). De lado, usa os de frente, espelhados para a esquerda.
 */
class Andar(
    val frente: List<Sprite>,
    val costas: List<Sprite>,
    val pesX: Int,
    val pesY: Int,
    /** A primeira linha das pernas: daí para cima, o corpo desce um pixel quando solta o ar. */
    private val cintura: Int = pesY - 4,
) {
    private val soltandoOAr by lazy { Figura(ombrosBaixos(frente[0]), pesX, pesY) to Figura(ombrosBaixos(costas[0]), pesX, pesY) }

    private fun ombrosBaixos(s: Sprite): Sprite {
        val img = Imagem(s.largura, s.altura)
        for (y in 0 until s.altura) for (x in 0 until s.largura) img[x, y] = if (y > cintura) s[x, y] else if (y > 0) s[x, y - 1] else 0
        return Sprite.de(img)
    }

    private val deFrente by lazy { frente.map { Figura(it, pesX, pesY) } }
    private val deCostas by lazy { costas.map { Figura(it, pesX, pesY) } }

    /** O desenho do [quadro] do andar (ou [SOLTANDO_O_AR]) para a [direcao]; para a esquerda, é o da direita espelhado. */
    fun figura(direcao: Direcao, quadro: Int): Figura = when {
        quadro == SOLTANDO_O_AR -> if (direcao == Direcao.CIMA) soltandoOAr.second else soltandoOAr.first
        direcao == Direcao.CIMA -> deCostas[quadro.mod(costas.size)]
        else -> deFrente[quadro.mod(frente.size)]
    }

    /** Desenha o [quadro] do andar virado para a [direcao], com os pés em ([x], [y]). */
    fun desenhar(p: Pincel, x: Int, y: Int, direcao: Direcao, quadro: Int, tinta: Int? = null) =
        figura(direcao, quadro).desenhar(p, x, y, direcao == Direcao.ESQUERDA, tinta)

    companion object {
        /** O quadro de quem está parado, com os ombros um pixel mais baixos. */
        const val SOLTANDO_O_AR = -1

        /** O quadro de quem está parado no segundo [t]: ele respira. Cada um no seu ritmo, pela [semente]. */
        fun parado(t: Float, semente: Int): Int {
            val folego = 1.9f + (semente * 7).mod(6) * 0.13f
            return if ((t + semente * 0.37f) % folego < folego * 0.42f) SOLTANDO_O_AR else 0
        }

        fun de(passos: Passos) = Andar(passos.frente, passos.costas, Passos.PES_X, Passos.PES_Y, CINTURA)

        /** A cintura nos quadros do mapa, que têm duas linhas livres em cima do desenho. */
        private const val CINTURA = 2 + Passos.CINTURA

        /**
         * A criança: a mesma cabeça (criança tem a cabeça grande para o corpo), com o tronco e as pernas
         * mais curtos. Cada quadro perde as linhas de [LINHAS_DA_CRIANCA].
         */
        fun crianca(passos: Passos): Andar {
            fun encurtar(s: Sprite): Sprite {
                val fica = (0 until s.altura).filter { it !in LINHAS_DA_CRIANCA }
                val img = Imagem(s.largura, fica.size)
                for ((ny, y) in fica.withIndex()) for (x in 0 until s.largura) img[x, ny] = s[x, y]
                return Sprite.de(img)
            }
            val tirados = LINHAS_DA_CRIANCA.count { it < Passos.PES_Y }
            return Andar(
                passos.frente.map(::encurtar), passos.costas.map(::encurtar), Passos.PES_X, Passos.PES_Y - tirados,
                CINTURA - LINHAS_DA_CRIANCA.count { it < CINTURA },
            )
        }

        /** As linhas que a criança perde: duas do tronco e uma das pernas (nos quadros de 25 linhas). */
        private val LINHAS_DA_CRIANCA = setOf(15, 16, 21)
    }
}

/**
 * Para onde a seta da missão seguida aponta: o ponto ([x], [y]) do mapa, em pixels, a [missao] e a [dica]
 * do que fazer. Num [lugar] (onde a luta começa), um anel no chão e um marcador dourado mostram o ponto;
 * numa pessoa, o balão em cima dela já basta.
 */
class AlvoDaMissao(val x: Float, val y: Float, val missao: String, val dica: String, val lugar: Boolean)

/**
 * O herói andando livre pelo mapa da região, como nos jogos de 16 bits: a câmera vai com ele, os moradores
 * passeiam, os bandos de monstros rondam e a vila tem vida (fumaça, moinho, galinhas, água brilhando, o
 * trigo balançando, as brasas da toca). São duas camadas, como na luta: o mundo ([desenharMundo]) e, por
 * cima, a interface ([desenhar]), com o nome da área ao entrar nela, a vida, a etiqueta do que está perto
 * e os botões.
 *
 * Tocar no chão leva o herói até lá (a plataforma passa o toque para [tileEm]); tocar na etiqueta
 * ([Toque.Confirmar]) usa o que ela mostra. No relógio, a coroa troca o que a etiqueta mostra.
 */
class TelaExploracao(
    val ex: Exploracao,
    private val andarDoHeroi: Andar,
    private val andarDo: (MoradorNoMapa) -> Andar,
) {
    /** A vida e o nível do herói, para o canto da tela. */
    var ficha: Ficha? = null

    /** Os baús já abertos, pelo id do ponto. */
    var abertos: Set<String> = emptySet()

    /** Segundos desde que um bando pegou o herói (o clarão antes da luta); negativo, nada. */
    var emboscada = -1f

    /** O quanto a tela está escura (0 a 1): a passagem por uma boca de caverna escurece e clareia. */
    var escuro = 0f

    /** Um aviso (ou o baú que se abre) está por cima da etiqueta do que está perto: ela não aparece, mas o toque nela continua valendo. */
    var etiquetaEscondida = false

    /** O anúncio do lugar em que o herói acabou de chegar, com os segundos desde a chegada. */
    var chegada: Pair<Chegada, Float>? = null

    /** As cores do lugar, do escuro ao claro: a beira do eclipse da passagem. */
    var coresDoLugar: IntArray = CoresDoLugar.de(Regiao.VALE_DO_TRIGO)

    /** Falando com alguém: a caixa da fala cobre a interface (no celular, a câmera sobe). */
    var conversando = false

    /** Na conversa: quem fala agora e o ritmo da fala. Quem começa a falar dá um pulinho, e a seta fica em cima dele. */
    var falante: Personagem? = null
    var ritmoDaFala: RitmoDaFala? = null

    /** Quem tem missão para o herói: o balão em cima da cabeça ('!' para pedir, '?' para entregar). */
    var baloes: Map<Personagem, Char> = emptyMap()

    /** O sinal de quem tem missão dentro de um prédio, em cima da porta dele: pelo id do ponto. */
    var baloesDasPortas: Map<String, Char> = emptyMap()

    /** A missão seguida: a seta aponta para ela quando está fora da tela; null, sem missão. */
    var alvo: AlvoDaMissao? = null

    /** Os companheiros, em fila atrás do herói. */
    internal var comitiva: Comitiva? = null

    /** O baú que está se abrindo agora. */
    internal var achado: Achado? = null

    private val t get() = ex.tempo

    /** O que se mexe no mapa sozinho: a água, o trigo, as árvores, o moinho, as galinhas, a fumaça e o fogo. */
    private val vida = VidaDoMapa(ex.mapa)
    private val passos = PassosNoChao(ex.mapa)
    private val passarinhos = Passarinhos(ex.mapa)
    private val iluminacao = Iluminacao(ex.mapa)
    private val chao = NoChaoDoMapa(ex.mapa)

    /** Quem está em pé neste quadro: cada um faz a sombra dele no chão. */
    private val emPe = ArrayList<EmPe>()

    /** O herói atrás de uma árvore, de uma casa ou de alguém: a silhueta dele. */
    private val corpoNaTela = CorpoNaTela()

    /** Segundos que o herói está parado sem fazer nada: ele começa a olhar em volta. */
    private var parado = 0f

    /** Passam [segundos]: os passos marcam o chão, os companheiros vão atrás do herói e os passarinhos se assustam. */
    fun atualizar(segundos: Float) {
        val h = ex.heroi
        parado = if (h.andando || conversando || achado != null) 0f else parado + segundos
        passos.andou(h, h.x, h.y, h.direcao, t)
        comitiva?.let { fila ->
            fila.acompanhar(h.x, h.y, h.direcao, segundos)
            for (s in fila.gente) passos.andou(s, s.x, s.y, s.direcao, t)
        }
        fun perto(x: Float, y: Float) = abs(x - h.x) < LONGE_DA_TELA && abs(y - h.y) < 2 * LONGE_DA_TELA
        for (m in ex.moradores) if (!m.oculto && perto(m.andarilho.x, m.andarilho.y)) passos.andou(m, m.andarilho.x, m.andarilho.y, m.andarilho.direcao, t)
        for (b in ex.bandos) if (perto(b.andarilho.x, b.andarilho.y)) passos.andou(b, b.andarilho.x, b.andarilho.y, b.andarilho.direcao, t)
        passarinhos.atualizar(t, h.x, h.y)
        corpoNaTela.passar(segundos)
        virada = (virada + (if (enquadrar != null) segundos else -segundos) / VIRADA_DA_CAMERA).coerceIn(0f, 1f)
    }

    /** Para onde o herói olha: com o achado na mão, para quem joga; parado faz tempo, para um lado e para o outro. */
    private fun direcaoDoHeroi(): Direcao {
        if (achado?.mostrando == true) return Direcao.BAIXO
        if (parado > ESPERA_DE_OLHAR) {
            val k = (parado - ESPERA_DE_OLHAR) % VOLTA_DE_OLHAR
            if (k < 0.9f) return Direcao.ESQUERDA
            if (k < 1.8f) return Direcao.DIREITA
        }
        return ex.heroi.direcao
    }

    // ---- A vista: a câmera ------------------------------------------------------------------------

    /** A área da camada do mundo em que o mapa aparece e a câmera dela. */
    private class Vista(val largura: Int, val altura: Int, val camera: Camera) {
        fun xNoMundo(mx: Float) = mx.roundToInt() - camera.esquerda
        fun yNoMundo(my: Float) = my.roundToInt() - camera.topo
    }

    /** A faixa da tela que a interface não cobre, em linhas da camada do mundo: o herói fica no meio dela. */
    private fun faixaLivre(ap: Aparelho): Pair<Int, Int> = if (ap.redondo) {
        ap.yNoMundo(10) to ap.yNoMundo(ap.altura - 30)
    } else {
        val baixo = if (conversando) TelaDialogo.yDoPainel(ap) else yDosBotoes(ap) - ALTURA_DO_BOTAO - 4
        ap.yNoMundo(ap.margemTopo + ALTURA_DA_FICHA + 6) to ap.yNoMundo(baixo)
    }

    private fun vista(ap: Aparelho): Vista {
        val largura = ap.larguraDoMundo
        val altura = ap.alturaDoMundo
        val (cima, baixo) = faixaLivre(ap)
        val telaY = (cima + baixo) / 2
        // A câmera vai com o herói e pode passar um pouco da borda do mapa (ali aparece a mata fechada):
        // perto da borda, ele continua quase no meio, e não embaixo da etiqueta ou dos botões.
        val mapaL = ex.mapa.chao.largura
        val mapaA = ex.mapa.chao.altura
        val sobraX = largura * 30 / 100
        val sobraY = altura * 30 / 100
        val minX = -sobraX
        val maxX = (mapaL - largura + sobraX).coerceAtLeast(minX)
        val minY = -sobraY
        val maxY = (mapaA - altura + sobraY).coerceAtLeast(minY)
        val h = ex.heroi
        // Um mapa que cabe inteiro na tela (a Toca, no celular) fica parado no meio dela.
        val esquerda = if (mapaL <= largura) (mapaL - largura) / 2 else (h.x.roundToInt() - largura / 2).coerceIn(minX, maxX)
        val topo = if (mapaA <= baixo - cima) mapaA / 2 - telaY else (h.y.roundToInt() - CENTRO_DO_CORPO - telaY).coerceIn(minY, maxY)
        if (virada <= 0f) return Vista(largura, altura, Camera(esquerda, topo))
        // Virada para os monstros: eles ficam no meio do que sobra acima da caixa de texto.
        val k = Cinema.macio(virada)
        val meio = (cima + ap.yNoMundo(topoDaFala(ap))) / 2
        val la = enquadrado.first.roundToInt() - largura / 2
        val lb = enquadrado.second.roundToInt() - meio
        return Vista(largura, altura, Camera(esquerda + ((la - esquerda) * k).roundToInt(), topo + ((lb - topo) * k).roundToInt()))
    }

    /** Onde começa a caixa de texto de uma fala no mapa, na interface. */
    private fun topoDaFala(ap: Aparelho): Int = if (ap.redondo) ap.altura * 47 / 100 else TelaDialogo.yDoPainel(ap)

    /**
     * O tile do mapa embaixo do ponto ([xMundo], [yMundo]) da camada do mundo (um toque no chão, que a
     * plataforma passa para os pixels do mundo dividindo por [Aparelho.escalaDoMundo]).
     */
    fun tileEm(ap: Aparelho, xMundo: Float, yMundo: Float): Pair<Int, Int> {
        val v = vista(ap)
        val mx = xMundo + v.camera.esquerda
        val my = yMundo + v.camera.topo
        return floor(mx / TILE).toInt() to floor(my / TILE).toInt()
    }

    /** O pixel da camada do mundo sobre o meio do tile ([c], [l]) (para os testes tocarem no mapa). */
    fun noMundo(ap: Aparelho, c: Int, l: Int): Pair<Int, Int> {
        val v = vista(ap)
        return c * TILE + TILE / 2 - v.camera.esquerda to l * TILE + TILE / 2 - v.camera.topo
    }

    // ---- O mundo ----------------------------------------------------------------------------------

    /** Desenha a camada do mundo, numa imagem de [Aparelho.larguraDoMundo]×[Aparelho.alturaDoMundo]. */
    fun desenharMundo(p: Pincel, ap: Aparelho) {
        val v = vista(ap)
        p.retangulo(0, 0, v.largura, v.altura, Paleta.PRETO)
        p.luz?.let { iluminar(it, v) }
        val baus = ex.mapa.pontos.filter { it.id in abertos }.map { it.coluna to it.linha }.toSet()
        VistaDoMapa.desenhar(
            p, ex.mapa, 0, 0, v.largura, v.altura, v.camera, heroi = null,
            noChao = { q -> noChao(q, v) }, atores = atores(p, v),
            porCima = { q ->
                corpoNaTela.porCima(q)
                passos.porCima(q, t)
                vida.porCima(q, t, v.largura, v.altura, v.camera)
                vida.incendios(q, ex.incendios, t, v.largura, v.altura, v.camera)
                passarinhos.porCima(q, t, v.largura, v.altura, v.camera)
            },
            trocar = { o ->
                if (o.sprite === Construcoes.BAU) {
                    if ((o.coluna to o.linha) in baus) Construcoes.BAU_ABERTO
                    else if (achado?.let { it.bau.coluna == o.coluna && it.bau.linha == o.linha && it.tremor() != 0 } == true) BAU_TREMENDO
                    else null
                } else {
                    vida.aoVento(o, t)
                }
            },
            passageiros = ex.passageiros.map { it.objeto },
            tempo = t, arredores = true,
        )
        val amb = ex.mapa.ambientacao
        Ambiente.clima(p, amb.clima, t, v.largura, v.altura, v.camera)
        achado?.let { a ->
            val (hx, hy) = pesDoHeroi()
            p.deslocado(-v.camera.esquerda, -v.camera.topo) { p.brilhando(0.6f) { a.porCima(p, hx, hy - a.pulo()) } }
        }
        if (emboscada >= 0f) clarao(p, v)
    }

    /** A luz deste quadro: o céu, as sombras do mapa e tudo o que tem luz própria. */
    private fun iluminar(l: CamadaDeLuz, v: Vista) {
        iluminacao.comecar(l, v.camera, v.largura, v.altura, t, passageiros = ex.passageiros.map { it.objeto })
        iluminacao.acender(l, luzes(), t)
    }

    /** Na passagem, a tela se fecha em volta do herói como um eclipse, e se abre do outro lado. */
    private fun eclipse(p: Pincel, ap: Aparelho, v: Vista) {
        if (escuro <= 0f) return
        val (mx, my) = meioDoHeroi(v)
        val hx = ap.xNaTela(mx)
        val hy = ap.yNaTela(my)
        val longe = hypot(maxOf(hx, ap.largura - hx).toFloat(), maxOf(hy, ap.altura - hy).toFloat())
        Cinema.iris(p, hx, hy, (1f - Cinema.macio(escuro.coerceIn(0f, 1f))) * longe - 5f, ap.largura, ap.altura, coresDoLugar, zoom = 2)
    }

    /** O meio do corpo do herói, na camada do mundo. */
    private fun meioDoHeroi(v: Vista): Pair<Int, Int> = v.xNoMundo(ex.heroi.x) to v.yNoMundo(ex.heroi.y) - CENTRO_DO_CORPO

    /** As luzes do mapa, a do baú que se abre e a do herói: no escuro, ele sempre enxerga em volta. */
    private fun luzes(): List<Lume> = buildList {
        addAll(ex.mapa.ambientacao.lumes)
        add(Lume(ex.heroi.x.roundToInt(), ex.heroi.y.roundToInt() - CENTRO_DO_CORPO, 0, RAIO_DA_LUZ_DO_HEROI))
        achado?.let { a -> add(Lume(a.luzX, a.luzY, LUZ_DO_BAU, (74 * a.clareia()).roundToInt().coerceAtLeast(4))) }
    }

    /** Onde os pés do herói aparecem: no lugar dele, ou um passo para trás, com o susto do baú que se abriu. */
    private fun pesDoHeroi(): Pair<Float, Float> {
        val (dx, dy) = achado?.recuo() ?: (0f to 0f)
        return ex.heroi.x + dx to ex.heroi.y + dy
    }

    /** O que fica rente ao chão: o brilho da água, o vento no trigo, as sombras e a marca do toque. */
    private fun noChao(p: Pincel, v: Vista) {
        vida.noChao(p, t, v.largura, v.altura, v.camera)
        passos.noChao(p, t)
        marca(p)
        achado?.noChao(p)
        // As sombras de quem anda: embaixo de tudo o que fica em pé. No mato alto e dentro da água, o chão não se vê.
        for (e in emPe) if (!passos.noMato(e.x.toFloat(), e.y.toFloat()) && !passos.naAgua(e.x.toFloat(), e.y.toFloat())) chao.sombra(p, e, iluminacao::naSombra)
    }

    /** O que o chão põe na frente dos pés de quem está em ([x], [y]): os fios de grama, o trigo ou a água rasa. */
    private fun pes(p: Pincel, x: Int, y: Int, meia: Int) {
        when {
            passos.noMato(x.toFloat(), y.toFloat()) -> passos.matoNaFrente(p, x, y, t, meia + 1)
            passos.naAgua(x.toFloat(), y.toFloat()) -> passos.aguaNaFrente(p, x, y, t, meia - 2)
            else -> chao.grama(p, x, y, meia)
        }
    }

    /** O lugar tocado: um anel que fecha e, depois, um losango pulsando até o herói chegar. */
    private fun marca(p: Pincel) {
        val (mc, ml) = ex.marca ?: return
        val cx = mc * TILE + TILE / 2
        val cy = ml * TILE + TILE - 4
        val idade = ex.idadeDaMarca
        if (idade < 0.3f) {
            val f = idade / 0.3f
            val rx = (8f - 4f * f).roundToInt()
            val ry = (4f - 2f * f).roundToInt()
            for (i in 0 until 16) {
                val a = i * (PI.toFloat() / 8f)
                p.ponto(cx + (cos(a) * rx).roundToInt(), cy + (sin(a) * ry).roundToInt(), Cor.comAlfa(Paleta.BRANCO, 220))
            }
        } else {
            val pulso = if ((idade * 4f).toInt() % 2 == 0) Paleta.DESTAQUE else Paleta.BRANCO
            p.ponto(cx, cy - 1, pulso)
            p.ponto(cx - 1, cy, pulso)
            p.ponto(cx + 1, cy, pulso)
            p.ponto(cx, cy + 1, pulso)
        }
    }

    /** Quem fica em pé no mapa, na fila de quem está mais na frente: o herói, os moradores, os bandos e a vila viva. */
    private fun atores(p: Pincel, v: Vista): List<Ator> {
        val lista = mutableListOf<Ator>()
        emPe.clear()
        fun aparece(x: Float, y: Float, folga: Int = 40) =
            x > v.camera.esquerda - folga && x < v.camera.esquerda + v.largura + folga &&
                y > v.camera.topo - folga && y < v.camera.topo + v.altura + folga + 30

        /** Alguém com os pés em ([x], [y]), [sobe] pixels no ar; no mato alto, as pernas somem nele. */
        fun gente(andar: Andar, x: Float, y: Float, sobe: Int, direcao: Direcao, quadro: Int, heroi: Boolean = false) {
            val e = EmPe(andar.figura(direcao, quadro), x.roundToInt(), y.roundToInt(), direcao == Direcao.ESQUERDA, sobe)
            emPe += e
            lista += Ator((y + 3f).toInt()) {
                e.figura.desenhar(p, e.x, e.y - sobe, e.esquerda)
                if (sobe <= 1) pes(p, e.x, e.y, 7)
                if (heroi) corpoNaTela.lembrar(p, e.figura, e.x, e.y - sobe, e.esquerda)
            }
        }

        val h = ex.heroi
        val (hx, hy) = pesDoHeroi()
        gente(andarDoHeroi, hx, hy, achado?.pulo() ?: 0, direcaoDoHeroi(), if (h.andando) h.quadro else Andar.parado(t, 0), heroi = true)
        comitiva?.let { fila ->
            for ((i, s) in fila.gente.withIndex()) gente(s.andar, s.x, s.y, 0, s.direcao, if (s.andando) s.quadro else Andar.parado(t, i + 1))
        }
        for ((i, m) in ex.moradores.withIndex()) {
            val a = m.andarilho
            if (m.oculto || !aparece(a.x, a.y)) continue
            val sobe = if (m.morador.quem == falante) pulinhoDaFala() else 0
            gente(andarDo(m), a.x, a.y, sobe, a.direcao, if (a.andando) a.quadro else Andar.parado(t, i + 5))
        }
        achado?.let { a -> lista += Ator(a.chaoDoBau) { a.luz(p) } }
        for (b in ex.bandos) {
            val a = b.andarilho
            if (aparece(a.x, a.y)) bando(p, b, lista)
        }
        for (tocaia in tocaias) {
            lista += tocaia.atores(p, emPe, hx, hy, prontos = emboscada >= 0f, penumbra = ex.mapa.ambientacao.penumbra, pes = { x, y, meia -> pes(p, x, y, meia) }) { x, y -> aparece(x, y, 70) }
        }
        lista += vida.atores(p, t, v.largura, v.altura, v.camera)
        lista += passarinhos.atores(p, t, v.largura, v.altura, v.camera)
        return lista
    }

    /** Quanto quem fala sobe do chão: um pulo quando a vez dele começa e um balanço leve enquanto as letras saem. */
    private fun pulinhoDaFala(): Int {
        val r = ritmoDaFala ?: return 0
        val pulo = Cinema.fase(r.doFalante, 0f, 0.26f)
        if (pulo < 1f) return (4f * 4f * pulo * (1f - pulo)).roundToInt()
        return if (r.falando && (r.t * 7f).toInt() % 2 == 0) 1 else 0
    }

    /** Os monstros das missões aceitas, no lugar da luta de cada uma (veja [Tocaia]). */
    internal var tocaias: Collection<Tocaia> = emptyList()

    /**
     * O ponto do mapa (em pixels) que a câmera mostra em vez do herói, no meio da parte da tela que a caixa de texto não
     * cobre: na chegada a uma missão, os monstros dela. Null, ela volta para o herói.
     */
    internal var enquadrar: Pair<Float, Float>? = null
        set(valor) {
            if (valor != null) enquadrado = valor
            field = valor
        }
    private var enquadrado = 0f to 0f

    /** Quanto a câmera já foi até [enquadrado], de 0 a 1. */
    private var virada = 0f

    /** Um bando: até três dos monstros dele, juntos, cada um no seu lugar da [fila]; quem voa, voa por cima, com a sombra no chão. */
    private fun bando(p: Pincel, b: BandoNoMapa, fila: MutableList<Ator>) {
        val a = b.andarilho
        val ax = a.x.roundToInt()
        val ay = a.y.roundToInt()
        val esquerda = when (a.direcao) {
            Direcao.ESQUERDA -> true
            Direcao.DIREITA -> false
            else -> ex.heroi.x < a.x
        }
        val assustado = b.alerta in 0f..TEMPO_DO_ALERTA
        val monstros = b.bando.monstros.take(3).withIndex().sortedBy { it.value.dl }
        val espaco = espacoDo(b)
        for ((i, m) in monstros) {
            val e = m.especie
            var x = ax + (m.dc * espaco).roundToInt()
            var y = ay + (m.dl * espaco * 0.6f).roundToInt()
            val dormindo = m.dormindo && b.disfarcado
            val jeito = Bichos.jeito(e)
            if (b.disfarcado && !dormindo) {
                // Os lacaios rodeiam devagar quem dorme: os corvos no espantalho, os aranhiços no toco.
                val ang = t * 1.1f + i * 2.1f
                x = ax + (cos(ang) * 12f).roundToInt()
                y = ay + (sin(ang) * 5f).roundToInt()
            }
            val pe = a.tempoAndando * 8f + i * 0.7f
            val gesto = when {
                dormindo -> Gesto.DORMINDO
                assustado -> Gesto.ARMANDO
                jeito == Jeito.VOA || jeito == Jeito.BOIA -> Bichos.batendo(e, t, i)
                a.andando || b.disfarcado -> if ((if (a.andando) pe else t * 6f + i).toInt() % 2 == 1) Gesto.ANDANDO else Gesto.PARADO
                // Parado, o bicho respira de vez em quando.
                else -> if ((t + i * 0.6f) % 2.1f < 0.2f) Gesto.ANDANDO else Gesto.PARADO
            }
            val sobe = when {
                jeito == Jeito.VOA -> VOO + (sin(t * 5f + i) * 1.5f).roundToInt()
                jeito == Jeito.BOIA -> VOO / 2 + (sin(t * 3f + i) * 1.5f).roundToInt()
                jeito == Jeito.PULA && a.andando -> (Bichos.pulo(a.tempoAndando * 8f + i) * 6f).roundToInt()
                // O susto: um pulinho, junto com o "!".
                assustado && b.alerta < 0.2f -> 3
                else -> 0
            }
            val f = Bichos.de(e)[gesto]
            val largo = Bichos.sombra(e, 0f).first
            emPe += EmPe(f, x, y, esquerda, sobe, largo + 0.5f, voa = jeito == Jeito.VOA || jeito == Jeito.BOIA)
            fila += Ator(y + 3) {
                if (!dormindo) Bichos.porBaixo(p, e, x, y, t)
                Bichos.aro(p, f, x, y - sobe, esquerda, ex.mapa.ambientacao.penumbra)
                f.desenhar(p, x, y - sobe, esquerda)
                if (!dormindo) Bichos.porCima(p, e, x, y - sobe, esquerda, t, i + 1)
                if (!e.voa && sobe == 0) pes(p, x, y, largo + 1)
            }
        }
    }

    /** Quanto o bando sobe acima do meio dele: o topo do monstro mais alto (quem voa, no alto do voo). */
    private fun alturaDo(b: BandoNoMapa): Int = b.bando.monstros.take(3).maxOf { m ->
        val voo = when (Bichos.jeito(m.especie)) {
            Jeito.VOA -> VOO + 1
            Jeito.BOIA -> VOO / 2 + 1
            else -> 0
        }
        Bichos.de(m.especie).altura + voo - (m.dl * espacoDo(b) * 0.6f).roundToInt()
    }

    /** Quantos pixels separam os monstros de um bando: os largos andam mais afastados, para um não cobrir o outro. */
    private fun espacoDo(b: BandoNoMapa): Float =
        (b.bando.monstros.take(3).map { m -> Bichos.de(m.especie).let { it.atras + it.frente } }.average().toFloat() * 0.62f).coerceIn(8f, 22f)

    /** O clarão da emboscada: a tela pisca branca duas vezes, as linhas de ação correm para o herói, e o golpe corta a tela. */
    private fun clarao(p: Pincel, v: Vista) {
        val e = emboscada
        val (hx, hy) = meioDoHeroi(v)
        val k = Cinema.suave(Cinema.fase(e, 0.06f, DURACAO_DA_EMBOSCADA))
        Cinema.linhasDeAcao(p, hx, hy, v.largura, v.altura, (e * 20f).toInt(), k, Cor.comAlfa(Paleta.PRETO, 225))
        Cinema.linhasDeAcao(p, hx, hy, v.largura, v.altura, (e * 20f).toInt() + 90, k * 0.8f, Cor.comAlfa(Paleta.BRANCO, 235))
        if (e < 0.24f && (e / 0.06f).toInt() % 2 == 0) p.retangulo(0, 0, v.largura, v.altura, Cor.comAlfa(Paleta.BRANCO, 170))
    }

    // ---- A interface ----------------------------------------------------------------------------

    /** Desenha a interface, transparente, por cima do mundo (use um [Pincel] com camada). */
    fun desenhar(p: Pincel, ap: Aparelho) {
        val v = vista(ap)
        eclipse(p, ap, v)
        // No escuro da passagem, a interface some junto com o mapa.
        if (escuro >= 0.5f) return
        sobreOMundo(p, ap, v)
        if (conversando || emboscada >= 0f) return
        if (ap.redondo) relogio(p, ap) else celular(p, ap)
        chegada?.let { (c, desde) -> c.desenhar(p, ap, desde) }
    }

    /** O "!" dos bandos que viram o herói, o nível dos que estão perto e a seta sobre o que está em foco. */
    private fun sobreOMundo(p: Pincel, ap: Aparelho, v: Vista) {
        val nivel = ficha?.nivel ?: 1
        val h = ex.heroi
        for (b in ex.bandos) {
            val a = b.andarilho
            val x = ap.xNaTela(v.xNoMundo(a.x))
            val topo = ap.yNaTela(v.yNoMundo(a.y) - alturaDo(b))
            if (b.alerta in 0f..TEMPO_DO_ALERTA) {
                val s = Interface.ALERTA
                val sobe = if (b.alerta < 0.12f) 2 else 0
                p.sprite(s, x - s.largura / 2, topo - s.altura - 2 - sobe)
                continue
            }
            if (b.disfarcado) continue
            val longe = abs(b.coluna - h.coluna) + abs(b.linha - h.linha)
            if (longe > DISTANCIA_DO_NIVEL) continue
            // As cores da luta: cinza não ensina mais nada, vermelho e caveira derrubam quem se distrai.
            val n = NivelNaTela.de(b.nivel, nivel)
            val x0 = x - n.largura(Fontes.mini, "NV") / 2
            NivelNaTela(n.nivel, Paleta.PRETO, n.caveira).desenhar(p, x0 + 1, topo - 6, Fontes.mini, "NV", 0)
            n.desenhar(p, x0, topo - 7, Fontes.mini, "NV", 0)
        }
        if (conversando) quemFala(p, ap, v)
        if (conversando || emboscada >= 0f || achado != null) return
        val foco = ex.emFoco()
        val seta = Interface.SETA_BAIXO
        baloes(p, ap, v, foco, seta.altura + 2)
        alvo?.let { alvo(p, ap, v, it) }
        if (foco == null) return
        val (fx, fy) = when (foco) {
            is Interesse.DeMorador -> {
                val a = foco.morador.andarilho
                a.x to a.y - ALTURA_DE_QUEM_ANDA
            }
            is Interesse.DePonto -> {
                val pt = foco.ponto
                (pt.coluna + pt.largura / 2f) * TILE to pt.linha * TILE.toFloat() - 2f
            }
        }
        val pula = if ((t * 3f).toInt() % 2 == 0) 0 else 1
        val sx = ap.xNaTela(v.xNoMundo(fx)) - seta.largura / 2
        val sy = ap.yNaTela(v.yNoMundo(fy)) - seta.altura - 1 + pula
        p.sprite(seta, sx, sy)
    }

    /** Na conversa, a seta dourada em cima de quem fala. */
    private fun quemFala(p: Pincel, ap: Aparelho, v: Vista) {
        val m = ex.moradores.firstOrNull { it.morador.quem == falante && !it.oculto } ?: return
        val a = m.andarilho
        Palco.setaDeQuemFala(p, ap.xNaTela(v.xNoMundo(a.x)), ap.yNaTela(v.yNoMundo(a.y - ALTURA_DE_QUEM_ANDA)) - 3 - pulinhoDaFala(), t)
    }

    /**
     * O balão de quem tem missão, em cima da cabeça, balançando devagar. Em quem está em foco, ele sobe
     * [acimaDaSeta] para dar lugar à seta do foco.
     */
    private fun baloes(p: Pincel, ap: Aparelho, v: Vista, foco: Interesse?, acimaDaSeta: Int) {
        if (baloes.isEmpty() && baloesDasPortas.isEmpty()) return
        // Quem não anda (a Vovó Carvalha) também pede e espera: o balão fica em cima do ponto dele.
        val pontoFocado = (foco as? Interesse.DePonto)?.ponto
        for (pt in ex.mapa.pontos) {
            val porta = pt.quem == null
            val b = when (if (porta) baloesDasPortas[pt.id] else baloes[pt.quem]) {
                '!' -> Interface.PEDIDO
                '?' -> Interface.ENTREGA
                else -> continue
            }
            val sobe = if ((t * 2f + pt.coluna * 0.37f).toInt() % 2 == 0) 0 else 1
            val x = ap.xNaTela(v.xNoMundo((pt.coluna + pt.largura / 2f) * TILE)) - b.largura / 2
            val y = ap.yNaTela(v.yNoMundo(pt.linha * TILE - TILE / 2f)) - b.altura - 1 - sobe - if (pt === pontoFocado) acimaDaSeta else 0
            p.sprite(b, x, y)
        }
        val focado = (foco as? Interesse.DeMorador)?.morador
        for (m in ex.moradores) {
            if (m.oculto) continue
            val b = when (baloes[m.morador.quem]) {
                '!' -> Interface.PEDIDO
                '?' -> Interface.ENTREGA
                else -> continue
            }
            val a = m.andarilho
            val sobe = if ((t * 2f + m.morador.coluna * 0.37f).toInt() % 2 == 0) 0 else 1
            val x = ap.xNaTela(v.xNoMundo(a.x)) - b.largura / 2
            val y = ap.yNaTela(v.yNoMundo(a.y - ALTURA_DE_QUEM_ANDA)) - b.altura - 1 - sobe - if (m === focado) acimaDaSeta else 0
            p.sprite(b, x, y)
        }
    }

    /**
     * A missão seguida: na tela, um anel no chão e o marcador dourado em cima do lugar; fora dela, uma
     * seta na borda, apontando para lá (no relógio, num círculo; no celular, na faixa livre do mapa).
     */
    private fun alvo(p: Pincel, ap: Aparelho, v: Vista, a: AlvoDaMissao) {
        val ax = ap.xNaTela(v.xNoMundo(a.x))
        val ay = ap.yNaTela(v.yNoMundo(a.y))
        val h = ex.heroi
        val hx = ap.xNaTela(v.xNoMundo(h.x)).toFloat()
        val hy = ap.yNaTela(v.yNoMundo(h.y - CENTRO_DO_CORPO)).toFloat()
        val dx = ax - hx
        val dy = ay - hy
        if (ap.redondo) {
            val cx = ap.centroX.toFloat()
            val cy = ap.altura / 2f
            val ddx = ax - cx
            val ddy = ay - cy
            if (ddx * ddx + ddy * ddy <= RAIO_DO_ALVO_NO_RELOGIO * RAIO_DO_ALVO_NO_RELOGIO) {
                if (a.lugar) marcadorDoLugar(p, ax, ay)
                return
            }
            val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
            setaNaBorda(p, cx + dx / d * RAIO_DA_SETA_NO_RELOGIO, cy + dy / d * RAIO_DA_SETA_NO_RELOGIO, dx / d, dy / d)
            return
        }
        val esquerda = MARGEM_DA_SETA.toFloat()
        val direita = (ap.largura - MARGEM_DA_SETA).toFloat()
        val cima = (ap.margemTopo + ALTURA_DA_FICHA + 4 + ALTURA_DO_RASTRO + MARGEM_DA_SETA).toFloat()
        val baixo = (yDosBotoes(ap) - ALTURA_DO_BOTAO - 4 - MARGEM_DA_SETA).toFloat()
        if (ax.toFloat() in esquerda..direita && ay.toFloat() in cima..baixo) {
            if (a.lugar) marcadorDoLugar(p, ax, ay)
            return
        }
        // O ponto em que o caminho do herói até o alvo sai da faixa livre.
        var f = 1f
        if (dx > 0f) f = minOf(f, (direita - hx) / dx)
        if (dx < 0f) f = minOf(f, (esquerda - hx) / dx)
        if (dy > 0f) f = minOf(f, (baixo - hy) / dy)
        if (dy < 0f) f = minOf(f, (cima - hy) / dy)
        f = f.coerceIn(0f, 1f)
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        setaNaBorda(p, hx + dx * f, hy + dy * f, dx / d, dy / d)
    }

    /** O lugar da missão na tela: um anel que pulsa no chão e o marcador dourado em cima, balançando. */
    private fun marcadorDoLugar(p: Pincel, x: Int, y: Int) {
        val r = 5 + (t * 3f).toInt() % 3
        for (i in 0 until 16) {
            val ang = i * (PI.toFloat() / 8f)
            p.ponto(x + (cos(ang) * r).roundToInt(), y + (sin(ang) * r * 0.5f).roundToInt(), Paleta.DESTAQUE)
        }
        val s = Interface.ALVO
        val sobe = (sin(t * 4f) * 2f).roundToInt()
        p.sprite(s, x - s.largura / 2, y - s.altura - 12 + sobe)
    }

    /** A seta da missão na borda: um triângulo dourado com contorno, com a ponta em ([ux], [uy]). */
    private fun setaNaBorda(p: Pincel, x: Float, y: Float, ux: Float, uy: Float) {
        val pulso = if ((t * 3f).toInt() % 2 == 0) 0f else 1f
        val cx = x + ux * pulso
        val cy = y + uy * pulso
        val px = -uy
        val py = ux
        val ax = cx + ux * 5f
        val ay = cy + uy * 5f
        val bx = cx - ux * 3f + px * 4f
        val by = cy - uy * 3f + py * 4f
        val ccx = cx - ux * 3f - px * 4f
        val ccy = cy - uy * 3f - py * 4f
        fun lado(x0: Float, y0: Float, x1: Float, y1: Float, qx: Float, qy: Float) = (x1 - x0) * (qy - y0) - (y1 - y0) * (qx - x0)
        val x0 = floor(minOf(ax, bx, ccx)).toInt()
        val x1 = floor(maxOf(ax, bx, ccx)).toInt() + 1
        val y0 = floor(minOf(ay, by, ccy)).toInt()
        val y1 = floor(maxOf(ay, by, ccy)).toInt() + 1
        for (yy in y0..y1) for (xx in x0..x1) {
            val qx = xx + 0.5f
            val qy = yy + 0.5f
            val l1 = lado(ax, ay, bx, by, qx, qy)
            val l2 = lado(bx, by, ccx, ccy, qx, qy)
            val l3 = lado(ccx, ccy, ax, ay, qx, qy)
            val dentro = (l1 >= 0f && l2 >= 0f && l3 >= 0f) || (l1 <= 0f && l2 <= 0f && l3 <= 0f)
            if (dentro) p.ponto(xx, yy, Paleta.DESTAQUE)
        }
        val cor = Paleta.CONTORNO
        p.linha(ax.roundToInt(), ay.roundToInt(), bx.roundToInt(), by.roundToInt(), cor)
        p.linha(bx.roundToInt(), by.roundToInt(), ccx.roundToInt(), ccy.roundToInt(), cor)
        p.linha(ccx.roundToInt(), ccy.roundToInt(), ax.roundToInt(), ay.roundToInt(), cor)
    }

    /** O nome da área entra deslizando do alto quando o herói chega nela e sai depois de um tempo. */
    private fun deslizeDoNome(): Int {
        val tz = ex.tempoNaZona
        return when {
            tz < 0.25f -> ((1f - tz / 0.25f) * -30f).roundToInt()
            tz > DURACAO_DO_NOME - 0.3f -> (((tz - (DURACAO_DO_NOME - 0.3f)) / 0.3f) * -30f).roundToInt()
            else -> 0
        }
    }

    private val mostraONome: Boolean get() = ex.tempoNaZona < DURACAO_DO_NOME

    /**
     * A segunda linha do nome da área: o nível dos monstros, ou que ali é seguro.
     * Em maiúsculas porque a fonte miúda não tem minúsculas.
     */
    private fun subtituloDaZona(): String {
        val z = ex.mapa.zonaDe(ex.heroi.coluna, ex.heroi.linha)
        val n = z?.niveis
        val texto = when {
            n != null -> if (n.first == n.last) "Monstros NV ${n.first}" else "Monstros NV ${n.first}-${n.last}"
            z != null -> "Lugar seguro"
            else -> ex.mapa.niveis
        }
        return texto.uppercase()
    }

    private fun relogio(p: Pincel, ap: Aparelho) {
        val fonte = Fontes.normal
        if (chegada != null) {
            // O nome grande do lugar toma o alto da tela.
        } else if (mostraONome) {
            val nome = ex.zona
            val sub = subtituloDaZona()
            val largura = maxOf(fonte.largura(nome), Fontes.mini.largura(sub)) + 14
            val altura = 22
            val y = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(largura / 2 + 2) + 1 + deslizeDoNome()
            Interface.janela(p, ap.centroX - largura / 2, y, largura, altura, destaque = true)
            p.textoCentro(nome, ap.centroX, y + 2, Paleta.DESTAQUE)
            p.textoCentro(sub, ap.centroX, y + 13, Paleta.TEXTO_APAGADO, Fontes.mini)
        } else {
            ficha?.let { vidaNoAlto(p, ap, it) }
        }

        // O botão do menu, no pé do círculo.
        val raio = 8
        val cy = ap.altura - 13
        Interface.botaoRedondo(p, ap.centroX, cy, raio, Interface.CASA)
        p.alvoRedondo(ap.centroX, cy, raio + 2, Toque.Menu)

        // A etiqueta do que está perto (ou do escolhido com a coroa), logo acima.
        val foco = ex.emFoco() ?: return
        val largura = maxOf(fonte.largura(foco.nome), fonte.largura(foco.acao)) + 18
        val altura = 24
        val base = cy - raio - 4
        val y = base - altura
        val x = ap.centroX - largura / 2
        p.alvo(x, y, largura, altura, Toque.Confirmar)
        if (etiquetaEscondida) return
        Interface.janela(p, x, y, largura, altura, destaque = true)
        p.textoCentro(foco.acao, ap.centroX, y + 2, Paleta.DESTAQUE)
        p.textoCentro(foco.nome, ap.centroX, y + 12, Paleta.TEXTO_APAGADO)
        if (ex.interesses().size > 1) Componentes.setasDeGirar(p, x - 3, x + largura + 2, y + altura / 2)
    }

    /** No relógio, a vida do herói no alto, quando o nome da área não está lá. */
    private fun vidaNoAlto(p: Pincel, ap: Aparelho, f: Ficha) {
        val mini = Fontes.mini
        val texto = "${f.vida}/${f.vidaMax}"
        val coracao = Interface.CORACAO
        val largura = coracao.largura + 3 + mini.largura(texto) + 10
        val altura = 15
        val y = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(largura / 2 + 1) + 1
        val x = ap.centroX - largura / 2
        Interface.janela(p, x, y, largura, altura)
        p.sprite(coracao, x + 5, y + 2)
        p.texto(texto, x + 5 + coracao.largura + 3, y + 3, Paleta.TEXTO, mini)
        Interface.barra(p, x + 4, y + altura - 6, largura - 8, f.vida, f.vidaMax, Paleta.VIDA, Paleta.VIDA_ESCURA)
    }

    private fun yDosBotoes(ap: Aparelho) = ap.altura - ap.margemBase - ALTURA_DO_BOTAO - 4

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        var y = ap.margemTopo + 3
        ficha?.let { fichaNoCelular(p, 6, y, w - 12, it) }
        y += ALTURA_DA_FICHA + 4
        if (chegada != null) {
            // O nome grande do lugar toma o alto da tela.
        } else if (mostraONome) {
            val fonte = Fontes.normal
            val nome = ex.zona
            val sub = subtituloDaZona()
            val largura = maxOf(fonte.largura(nome), Fontes.mini.largura(sub)) + 16
            val yNome = y + deslizeDoNome()
            p.recortado(0, y, w, 30) {
                Interface.janela(p, w / 2 - largura / 2, yNome, largura, 22, destaque = true)
                p.textoCentro(nome, w / 2, yNome + 2, Paleta.DESTAQUE)
                p.textoCentro(sub, w / 2, yNome + 13, Paleta.TEXTO_APAGADO, Fontes.mini)
            }
        } else {
            alvo?.let { rastro(p, w, y, it) }
        }

        // Os atalhos no pé da tela e, em cima deles, o botão do que está perto.
        val yBotoes = yDosBotoes(ap)
        val larguraAtalho = (w - 12 - 4) / 2
        Interface.botao(p, 6, yBotoes, larguraAtalho, ALTURA_DO_BOTAO, "Mochila", Interface.POCAO)
        p.alvo(6, yBotoes, larguraAtalho, ALTURA_DO_BOTAO, Toque.Mochila)
        Interface.botao(p, 6 + larguraAtalho + 4, yBotoes, larguraAtalho, ALTURA_DO_BOTAO, "Menu", Interface.CASA)
        p.alvo(6 + larguraAtalho + 4, yBotoes, larguraAtalho, ALTURA_DO_BOTAO, Toque.Menu)
        val foco = ex.emFoco() ?: return
        val yAcao = yBotoes - ALTURA_DO_BOTAO - 4
        p.alvo(6, yAcao, w - 12, ALTURA_DO_BOTAO, Toque.Confirmar)
        if (!etiquetaEscondida) Interface.botao(p, 6, yAcao, w - 12, ALTURA_DO_BOTAO, "${foco.acao}: ${foco.nome}", Interface.SETA_DIREITA, selecionado = true)
    }

    /** No celular, a missão seguida embaixo da ficha: o nome e o que fazer agora. */
    private fun rastro(p: Pincel, w: Int, y: Int, a: AlvoDaMissao) {
        val fonte = Fontes.normal
        val maxima = w - 12 - 16
        val nome = cortar(a.missao, maxima)
        val dica = cortar(a.dica, maxima)
        val largura = maxOf(fonte.largura(nome), fonte.largura(dica)) + 16
        Interface.janela(p, w / 2 - largura / 2, y, largura, ALTURA_DO_RASTRO)
        p.textoCentro(nome, w / 2, y + 2, Paleta.DESTAQUE)
        p.textoCentro(dica, w / 2, y + 12, Paleta.TEXTO_APAGADO)
    }

    /** O [texto] cortado com reticências para caber em [largura] pixels da fonte normal. */
    private fun cortar(texto: String, largura: Int): String {
        val fonte = Fontes.normal
        if (fonte.largura(texto) <= largura) return texto
        var fim = texto.length
        while (fim > 0 && fonte.largura(texto.take(fim).trimEnd() + "...") > largura) fim--
        return texto.take(fim).trimEnd() + "..."
    }

    /** A ficha do herói no alto do celular: o nome, o nível, a experiência, a vida e a magia. */
    private fun fichaNoCelular(p: Pincel, x: Int, y: Int, largura: Int, f: Ficha) {
        Interface.janela(p, x, y, largura, ALTURA_DA_FICHA)
        p.texto(f.nome, x + 6, y + 3, Paleta.TEXTO)
        p.texto("Nv ${f.nivel}", x + 6 + Fontes.normal.largura(f.nome) + 6, y + 3, Paleta.DESTAQUE)
        Componentes.medidor(
            p, x + largura - 6 - Componentes.larguraDoMedidor("XP", 40, 0, 1, mostrarNumero = false), y + 7,
            "XP", 40, f.experiencia, f.experienciaProxima, Paleta.DESTAQUE, Paleta.OURO1, mostrarNumero = false,
        )
        val yBarras = y + 19
        val usado = Componentes.medidor(p, x + 6, yBarras, "HP", 46, f.vida, f.vidaMax, Paleta.VIDA, Paleta.VIDA_ESCURA)
        Componentes.medidor(p, x + 6 + usado + 10, yBarras, "MP", 34, f.magia, f.magiaMax, Paleta.MAGIA, Paleta.MAGIA_ESCURA)
    }

    companion object {
        /** Segundos do clarão da emboscada, antes da luta. */
        const val DURACAO_DA_EMBOSCADA = 0.45f

        /** Segundos que o nome da área fica no alto. */
        const val DURACAO_DO_NOME = 2.6f

        /** Segundos que o "!" fica sobre o bando que viu o herói. */
        const val TEMPO_DO_ALERTA = 0.9f

        /** A tantos tiles do herói, o nível do bando aparece em cima dele. */
        const val DISTANCIA_DO_NIVEL = 7

        private const val ALTURA_DA_FICHA = 31
        private const val ALTURA_DO_BOTAO = 24

        /** A altura da caixa da missão seguida, embaixo da ficha do celular. */
        private const val ALTURA_DO_RASTRO = 24

        /** No relógio, o alvo dentro deste raio do meio da tela está à vista; fora, aparece a seta. */
        private const val RAIO_DO_ALVO_NO_RELOGIO = 60f

        /** No relógio, a seta da missão fica neste raio do meio da tela (longe do botão e da vida). */
        private const val RAIO_DA_SETA_NO_RELOGIO = 54f

        /** No celular, a seta fica a tantos pixels da borda da faixa livre. */
        private const val MARGEM_DA_SETA = 8

        /** Pixels do mapa entre os pés e o meio do corpo de quem anda (a câmera mira no meio do corpo). */
        private const val CENTRO_DO_CORPO = 9

        /** Até onde o herói enxerga num lugar escuro, em pixels. */
        private const val RAIO_DA_LUZ_DO_HEROI = 46

        /** A altura de quem anda, em pixels do mapa: a seta do foco fica por cima. */
        private const val ALTURA_DE_QUEM_ANDA = 24f


        /** Segundos que a câmera leva do herói até os monstros. */
        private const val VIRADA_DA_CAMERA = 0.55f

        /** A altura de quem voa num bando. */
        private const val VOO = 10

        /** Quem está a mais do que isto do herói, em pixels, não aparece na tela: não marca o chão. */
        private const val LONGE_DA_TELA = 170f

        /** Parado por tantos segundos, o herói olha em volta; e de novo a cada tantos. */
        private const val ESPERA_DE_OLHAR = 4f
        private const val VOLTA_DE_OLHAR = 6.5f

        private val LUZ_DO_BAU = Cor.rgb(0xFFD868)

        /** O baú um pixel para o lado: ele treme antes de abrir. */
        private val BAU_TREMENDO: Sprite by lazy {
            val s = Construcoes.BAU
            val img = Imagem(s.largura + 2, s.altura)
            for (y in 0 until s.altura) for (x in 0 until s.largura) img[x + 2, y] = s[x, y]
            Sprite.de(img)
        }
    }
}
