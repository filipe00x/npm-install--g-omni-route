package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * As construções e os objetos do Vale do Trigo grande: a estalagem, a forja, o templo, a fazenda e o
 * moinho, o cemitério, a pedreira e a toca do Fagulho. Como os de [Objetos], tudo é desenhado por
 * código, com a luz vindo do alto à esquerda, e a base de cada desenho fica na última linha da área
 * que ele ocupa no chão.
 */
object Construcoes {

    private val FOLHAGEM = listOf(Paleta.FOLHA1, Paleta.FOLHA2, Paleta.FOLHA3, Paleta.FOLHA4)
    private val ROCHA = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)
    private val TELHA = listOf(Paleta.TELHA0, Paleta.TELHA1, Paleta.TELHA2, Paleta.TELHA3)
    private val ARDOSIA = listOf(Paleta.ARDOSIA0, Paleta.ARDOSIA1, Paleta.ARDOSIA2, Paleta.ARDOSIA3)
    private val PALHA = listOf(Paleta.TRIGO0, Paleta.TRIGO1, Paleta.TRIGO2, Paleta.TRIGO3)

    /** O carvão das coisas queimadas. */
    val CARVAO = listOf(Cor.rgb(0x15100E), Cor.rgb(0x2A201C), Cor.rgb(0x423630), Cor.rgb(0x5E524A))
    val BRASA = listOf(Cor.rgb(0x8E1E10), Cor.rgb(0xD8461A), Cor.rgb(0xFF8A2A), Cor.rgb(0xFFD25A))

    /** Telhado de telhas em fileiras, num trapézio (como o das casas). */
    internal fun telhado(p: Pincel, topo: Int, base: Int, xTopo0: Float, xTopo1: Float, xBase0: Float, xBase1: Float, cores: List<Int>) {
        p.poligono(listOf(xTopo0 to topo.toFloat(), xTopo1 to topo.toFloat(), xBase1 to base.toFloat(), xBase0 to base.toFloat())) { x, y ->
            val fileira = (y - topo) / 4
            val dentro = (y - topo) % 4
            val emenda = (x + fileira * 3) % 7 == 0
            val meio = (xBase0 + xBase1) / 2
            when {
                dentro == 3 -> cores[1]
                dentro == 0 -> if (emenda) cores[1] else cores[3]
                emenda -> cores[1]
                x < meio -> cores[2]
                else -> if (limiarBayer(x, y) < 0.35f) cores[1] else cores[2]
            }
        }
        p.linhaH(xTopo0.toInt() + 1, topo, (xTopo1 - xTopo0).toInt() - 1, cores[3])
        p.linhaH(xBase0.toInt(), base - 1, (xBase1 - xBase0).toInt(), cores[0])
    }

    /** Janela de vidro com moldura; com [acesa], a luz de dentro é quente. */
    internal fun janela(p: Pincel, x: Int, y: Int, w: Int, h: Int, acesa: Boolean = false) {
        p.retangulo(x - 1, y - 1, w + 2, h + 2, Paleta.MADEIRA1)
        if (acesa) {
            p.retangulo(x, y, w, h, Paleta.OURO1)
            p.retangulo(x, y, w, h / 2, Paleta.OURO2)
            p.ponto(x, y, Paleta.OURO3)
        } else {
            p.retangulo(x, y, w, h, Paleta.AGUA2)
            p.retangulo(x, y, w / 2, h / 2, Paleta.AGUA3)
            p.ponto(x, y, Paleta.AGUA4)
        }
        p.linhaV(x + w / 2, y, h, Paleta.MADEIRA2)
        p.linhaH(x, y + h / 2, w, Paleta.MADEIRA2)
    }

    /** Base de pedra de uma construção, com um degrau na porta. */
    internal fun alicerce(p: Pincel, x: Int, y: Int, w: Int, portaX: Int, portaW: Int) {
        p.retangulo(x, y, w, 3, Paleta.PEDRA1)
        for (xx in x until x + w step 5) p.retangulo(xx, y, 4, 1, Paleta.PEDRA2)
        p.retangulo(portaX - 2, y, portaW + 4, 3, Paleta.PEDRA3)
        p.linhaH(portaX - 2, y + 2, portaW + 4, Paleta.PEDRA2)
    }

    // ---- A vila ---------------------------------------------------------------------------------

    /** A estalagem de Vila Aurora, 64×56 (4×3 tiles): dois andares, a placa da caneca e lanternas. */
    val ESTALAGEM: Sprite by lazy {
        val img = Imagem(64, 56)
        val p = Pincel(img)
        // Chaminé.
        p.retangulo(46, 0, 7, 12, Paleta.PEDRA2)
        p.linhaV(46, 0, 12, Paleta.PEDRA3)
        p.linhaV(52, 0, 12, Paleta.PEDRA1)
        p.linhaH(45, 0, 9, Paleta.PEDRA3)
        // Andar de cima: enxaimel com as diagonais.
        p.retangulo(5, 20, 54, 14, Paleta.PAREDE2)
        p.retangulo(5, 20, 54, 2, Paleta.PAREDE1)
        for (x in listOf(5, 21, 41, 57)) p.retangulo(x, 20, 2, 14, Paleta.MADEIRA1)
        p.linha(7, 33, 20, 22, Paleta.MADEIRA1)
        p.linha(43, 22, 56, 33, Paleta.MADEIRA1)
        p.linhaH(5, 33, 54, Paleta.MADEIRA0)
        for (x in listOf(10, 27, 47)) janela(p, x, 24, 6, 6)
        // Telhado.
        telhado(p, 4, 22, 9f, 55f, 1f, 63f, TELHA)
        // Andar de baixo.
        p.retangulo(3, 34, 58, 16, Paleta.PAREDE2)
        p.retangulo(3, 34, 2, 16, Paleta.MADEIRA1)
        p.retangulo(59, 34, 2, 16, Paleta.MADEIRA1)
        p.retangulo(52, 36, 7, 14, Paleta.PAREDE1)
        p.linhaH(5, 34, 54, Paleta.PAREDE1)
        janela(p, 6, 38, 7, 7, acesa = true)
        janela(p, 44, 38, 6, 7, acesa = true)
        // A porta (no meio do segundo tile), com a lanterna ao lado.
        p.retangulo(19, 37, 11, 13, Paleta.MADEIRA2)
        p.linhaH(20, 36, 9, Paleta.MADEIRA2)
        p.linhaV(19, 37, 13, Paleta.MADEIRA3)
        p.linhaV(24, 37, 13, Paleta.MADEIRA1)
        p.linhaV(29, 37, 13, Paleta.MADEIRA1)
        p.ponto(27, 44, Paleta.OURO2)
        p.retangulo(15, 39, 2, 4, Paleta.MADEIRA0)
        p.retangulo(14, 40, 4, 4, Paleta.OURO2)
        p.ponto(15, 41, Paleta.OURO3)
        // A placa pendurada: a caneca da estalagem.
        p.linhaH(31, 35, 10, Paleta.MADEIRA0)
        p.linhaV(33, 36, 2, Paleta.MADEIRA0)
        p.linhaV(38, 36, 2, Paleta.MADEIRA0)
        p.retangulo(31, 38, 10, 7, Paleta.MADEIRA3)
        p.moldura(31, 38, 10, 7, Paleta.MADEIRA1)
        p.retangulo(34, 40, 4, 4, Paleta.OURO2)
        p.linhaV(38, 41, 2, Paleta.OURO1)
        p.linhaH(34, 40, 4, Paleta.PAREDE3)
        // Barris na quina.
        for (bx in listOf(53, 57)) {
            p.esfera(bx + 1.5f, 47f, 2.8f, 3.5f, listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3))
            p.linhaH(bx - 1, 46, 5, Paleta.MADEIRA0)
        }
        alicerce(p, 3, 50, 58, 19, 11)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /**
     * A forja do Tetsu, 48×52 (3×3 tiles): a casa de pedra, a boca do forno acesa, a bigorna na frente
     * e a chaminé grossa. A fumaça sai animada (veja [Ambiente]).
     */
    val FORJA: Sprite by lazy {
        val img = Imagem(48, 52)
        val p = Pincel(img)
        // A chaminé grossa, à esquerda, com a boca vermelha.
        p.retangulo(6, 0, 9, 20, Paleta.PEDRA1)
        for (y in 1 until 20 step 4) for (x in 6 until 15 step 5) p.retangulo(x + (y / 4 % 2) * 2, y, 4, 3, Paleta.PEDRA2)
        p.linhaV(6, 0, 20, Paleta.PEDRA3)
        p.linhaH(5, 0, 11, Paleta.PEDRA3)
        p.linhaH(7, 1, 7, BRASA[1])
        // Telhado de ardósia.
        telhado(p, 10, 26, 6f, 42f, 0f, 48f, ARDOSIA)
        // Paredes de pedra.
        p.retangulo(2, 26, 44, 22, Paleta.PEDRA1)
        for (y in 26 until 48 step 4) {
            val desloc = if ((y / 4) % 2 == 0) 0 else 3
            for (x in 2 + desloc until 46 step 6) {
                p.retangulo(x, y, 5, 3, if (ruido(x, y, 41) % 4 == 0) Paleta.PEDRA1 else Paleta.PEDRA2)
                p.ponto(x, y, Paleta.PEDRA3)
            }
        }
        p.retangulo(40, 27, 6, 21, Cor.comAlfa(Paleta.PEDRA0, 120))
        // A boca da forja: escuro, com o fogo no fundo.
        p.retangulo(14, 31, 20, 17, Cor.rgb(0x1C1418))
        p.linhaH(14, 30, 20, Paleta.MADEIRA1)
        p.retangulo(13, 30, 2, 18, Paleta.MADEIRA1)
        p.retangulo(33, 30, 2, 18, Paleta.MADEIRA1)
        p.elipseCheia(24, 42, 7, 4, BRASA[0])
        p.elipseCheia(24, 42, 5, 3, BRASA[1])
        p.elipseCheia(24, 42, 3, 2, BRASA[2])
        p.ponto(23, 41, BRASA[3])
        p.ponto(25, 42, BRASA[3])
        // As ferramentas penduradas.
        p.linhaV(17, 33, 5, Paleta.PEDRA2)
        p.linhaH(16, 38, 3, Paleta.PEDRA2)
        p.linhaV(30, 33, 6, Paleta.MADEIRA2)
        p.retangulo(29, 33, 3, 2, Paleta.PEDRA2)
        // A bigorna, num toco, do lado de fora.
        p.retangulo(37, 45, 6, 5, Paleta.MADEIRA1)
        p.linhaV(37, 45, 5, Paleta.MADEIRA2)
        p.retangulo(35, 40, 10, 3, Paleta.PEDRA1)
        p.linhaH(35, 40, 10, Paleta.PEDRA3)
        p.retangulo(38, 43, 4, 2, Paleta.PEDRA0)
        p.retangulo(33, 41, 2, 1, Paleta.PEDRA1)
        // A placa da espada, pendurada à esquerda.
        p.linhaH(3, 31, 8, Paleta.MADEIRA0)
        p.retangulo(4, 33, 7, 9, Paleta.MADEIRA3)
        p.moldura(4, 33, 7, 9, Paleta.MADEIRA1)
        p.linhaV(7, 34, 6, Paleta.PEDRA3)
        p.linhaH(5, 39, 5, Paleta.OURO1)
        p.ponto(7, 40, Paleta.MADEIRA1)
        alicerce(p, 2, 48, 44, 14, 20)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /**
     * O Templo da Aurora, 48×56 (3×3 tiles): pedra clara, a torre do sino no alto, a rosácea do sol
     * nascendo em cima da porta e as janelas compridas dos lados.
     */
    val TEMPLO: Sprite by lazy {
        val img = Imagem(48, 56)
        val p = Pincel(img)
        // A torre do sino.
        p.retangulo(19, 3, 10, 14, Paleta.PAREDE2)
        p.linhaV(19, 3, 14, Paleta.PAREDE3)
        p.linhaV(28, 3, 14, Paleta.PAREDE1)
        p.retangulo(21, 6, 6, 7, Cor.rgb(0x2A2430))
        p.esfera(24f, 10f, 2.5f, 2.5f, listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3))
        p.linhaH(21, 6, 6, Paleta.PAREDE3)
        p.poligono(listOf(17f to 4f, 24f to 0f, 31f to 4f)) { x, _ -> if (x < 24) Paleta.ARDOSIA2 else Paleta.ARDOSIA1 }
        // O telhado, em duas águas, visto de frente.
        telhado(p, 14, 30, 10f, 38f, 1f, 47f, ARDOSIA)
        // As paredes, com pilastras.
        p.retangulo(4, 29, 40, 22, Paleta.PAREDE2)
        p.retangulo(36, 30, 8, 21, Paleta.PAREDE1)
        for (x in listOf(4, 15, 31, 42)) {
            p.retangulo(x, 29, 2, 22, Paleta.PAREDE3)
            p.linhaV(x + 1, 30, 21, Paleta.PAREDE2)
        }
        p.linhaH(4, 29, 40, Paleta.PAREDE3)
        // As janelas compridas, em arco.
        for (x in listOf(8, 36)) {
            p.retangulo(x, 35, 4, 10, Paleta.AGUA2)
            p.linhaH(x + 1, 34, 2, Paleta.AGUA2)
            p.retangulo(x, 35, 2, 4, Paleta.AGUA3)
            p.ponto(x + 1, 34, Paleta.AGUA4)
            p.linhaH(x, 40, 4, Paleta.PAREDE1)
        }
        // A rosácea: o sol nascendo, as cores da Aurora.
        p.circuloCheio(24, 33, 4, Paleta.PAREDE1)
        p.circuloCheio(24, 33, 3, Paleta.ROXO2)
        p.retangulo(21, 33, 7, 3, Paleta.OURO1)
        p.elipseCheia(24, 34, 2, 1, Paleta.OURO2)
        p.ponto(24, 33, Paleta.OURO3)
        p.ponto(21, 32, Paleta.OURO2)
        p.ponto(27, 32, Paleta.OURO2)
        p.ponto(24, 30, Paleta.OURO2)
        // A porta dupla, em arco.
        p.retangulo(19, 40, 10, 11, Paleta.MADEIRA2)
        p.linhaH(20, 39, 8, Paleta.MADEIRA2)
        p.linhaH(21, 38, 6, Paleta.MADEIRA1)
        p.linhaV(24, 39, 12, Paleta.MADEIRA0)
        p.linhaV(19, 40, 11, Paleta.MADEIRA3)
        p.ponto(23, 45, Paleta.OURO2)
        p.ponto(25, 45, Paleta.OURO2)
        // A escada.
        p.retangulo(14, 51, 20, 2, Paleta.PEDRA3)
        p.retangulo(12, 53, 24, 3, Paleta.PEDRA2)
        p.linhaH(12, 55, 24, Paleta.PEDRA1)
        p.retangulo(4, 51, 10, 3, Paleta.PEDRA1)
        p.retangulo(34, 51, 10, 3, Paleta.PEDRA1)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** Poço de pedra com telhadinho e balde, 16×24. */
    val POCO: Sprite by lazy {
        val img = Imagem(16, 24)
        val p = Pincel(img)
        p.elipseCheia(8, 19, 7, 4, Paleta.PEDRA1)
        p.elipseCheia(8, 17, 7, 3, Paleta.PEDRA2)
        p.elipseCheia(8, 17, 5, 2, Paleta.AGUA0)
        p.linhaH(4, 16, 3, Paleta.PEDRA3)
        for (x in listOf(2, 13)) {
            p.retangulo(x, 5, 2, 12, Paleta.MADEIRA1)
            p.linhaV(x, 5, 12, Paleta.MADEIRA2)
        }
        p.linhaH(3, 8, 11, Paleta.MADEIRA0)
        p.linhaV(8, 9, 5, Paleta.PAREDE1)
        p.retangulo(7, 13, 3, 2, Paleta.MADEIRA2)
        p.poligono(listOf(0f to 6f, 8f to 1f, 16f to 6f)) { x, y -> if ((x + y) % 3 == 0) Paleta.TELHA1 else Paleta.TELHA2 }
        p.linhaH(1, 6, 14, Paleta.TELHA0)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** Placa de madeira num poste, 16×16. */
    val PLACA: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(7, 8, 2, 7, Paleta.MADEIRA1)
        p.linhaV(7, 8, 7, Paleta.MADEIRA2)
        p.retangulo(1, 2, 14, 7, Paleta.MADEIRA2)
        p.linhaH(1, 2, 14, Paleta.MADEIRA3)
        p.linhaH(1, 8, 14, Paleta.MADEIRA1)
        p.linhaH(3, 4, 8, Paleta.MADEIRA0)
        p.linhaH(3, 6, 10, Paleta.MADEIRA0)
        contornar(img, Paleta.MADEIRA0)
        Objetos.sombra(img, 8, 15, 4, 1)
        Sprite.de(img)
    }

    // ---- A fazenda e o moinho ---------------------------------------------------------------------

    /** O celeiro vermelho do Seu Inaba, 64×52 (4×3 tiles), com o feno aparecendo na janela de cima. */
    val CELEIRO: Sprite by lazy {
        val img = Imagem(64, 52)
        val p = Pincel(img)
        val tabua = listOf(Cor.rgb(0x6A1E1A), Cor.rgb(0x9A2E24), Cor.rgb(0xB8402E), Cor.rgb(0xD4604A))
        // O telhado de duas inclinações.
        p.poligono(listOf(0f to 26f, 7f to 12f, 32f to 3f, 57f to 12f, 64f to 26f)) { x, y ->
            val fileira = (y - 3) / 3
            when {
                (y - 3) % 3 == 2 -> Paleta.MADEIRA0
                (x + fileira * 2) % 6 == 0 -> Paleta.MADEIRA0
                x < 32 -> Paleta.MADEIRA2
                else -> Paleta.MADEIRA1
            }
        }
        p.linha(0, 26, 7, 12, Paleta.PAREDE3)
        p.linha(7, 12, 32, 3, Paleta.PAREDE3)
        p.linha(32, 3, 57, 12, Paleta.PAREDE3)
        p.linha(57, 12, 63, 25, Paleta.PAREDE3)
        // As paredes de tábua.
        p.retangulo(3, 25, 58, 25, tabua[1])
        for (x in 3 until 61 step 4) {
            p.linhaV(x, 25, 25, tabua[0])
            p.linhaV(x + 1, 25, 25, tabua[2])
        }
        p.retangulo(50, 26, 11, 24, Cor.comAlfa(tabua[0], 110))
        // A janela do feno.
        p.retangulo(27, 15, 10, 9, Paleta.PAREDE3)
        p.retangulo(28, 16, 8, 7, Paleta.MADEIRA0)
        p.retangulo(28, 19, 8, 4, Paleta.TRIGO2)
        for (x in 28 until 36 step 2) p.ponto(x, 18, Paleta.TRIGO3)
        // O portão grande, com as tábuas em X.
        p.retangulo(21, 31, 22, 19, Paleta.PAREDE3)
        p.retangulo(23, 33, 18, 17, tabua[2])
        p.linhaV(32, 33, 17, Paleta.PAREDE3)
        p.linha(23, 33, 31, 49, Paleta.PAREDE3)
        p.linha(31, 33, 23, 49, Paleta.PAREDE3)
        p.linha(33, 33, 40, 49, Paleta.PAREDE3)
        p.linha(40, 33, 33, 49, Paleta.PAREDE3)
        // Feno no chão, ao lado do portão.
        p.esfera(11f, 47f, 5f, 3.5f, PALHA)
        p.esfera(53f, 47f, 4f, 3f, PALHA)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /**
     * O moinho de pedra, 48×64 (3×3 tiles): a torre afunila para cima e o telhado é de madeira. As
     * pás são outro desenho ([pas]), que gira em volta do eixo em ([EIXO_X], [EIXO_Y]).
     */
    val MOINHO: Sprite by lazy {
        val img = Imagem(48, 64)
        val p = Pincel(img)
        p.poligono(listOf(15f to 14f, 33f to 14f, 39f to 62f, 9f to 62f)) { x, y ->
            val fileira = y / 4
            val desloc = if (fileira % 2 == 0) 0 else 3
            val meio = 24f
            val borda = abs(x + 0.5f - meio) / (12f + (y - 14) / 8f)
            when {
                y % 4 == 3 || (x + desloc) % 6 == 5 -> Paleta.PEDRA1
                borda > 0.7f && x > meio -> Paleta.PEDRA1
                x < meio - 4 -> Paleta.PEDRA3
                else -> Paleta.PEDRA2
            }
        }
        // O telhado de madeira, em cone.
        p.poligono(listOf(12f to 16f, 24f to 2f, 36f to 16f)) { x, y ->
            when {
                (x + y) % 4 == 0 -> Paleta.MADEIRA0
                x < 24 -> Paleta.MADEIRA2
                else -> Paleta.MADEIRA1
            }
        }
        p.linhaH(12, 16, 25, Paleta.MADEIRA0)
        // A janelinha e a porta.
        p.retangulo(22, 28, 4, 5, Paleta.MADEIRA0)
        p.linhaH(22, 28, 4, Paleta.MADEIRA1)
        p.retangulo(20, 49, 8, 13, Paleta.MADEIRA2)
        p.linhaH(21, 48, 6, Paleta.MADEIRA2)
        p.linhaV(20, 49, 13, Paleta.MADEIRA3)
        p.linhaV(24, 48, 14, Paleta.MADEIRA1)
        p.ponto(26, 55, Paleta.OURO2)
        // Sacos de farinha na porta.
        p.esfera(13f, 59f, 3.5f, 3f, listOf(Paleta.PAREDE0, Paleta.PAREDE1, Paleta.PAREDE2, Paleta.PAREDE3))
        p.esfera(34f, 59f, 3f, 2.5f, listOf(Paleta.PAREDE0, Paleta.PAREDE1, Paleta.PAREDE2, Paleta.PAREDE3))
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** O eixo das pás do moinho, no desenho de [MOINHO]. */
    const val EIXO_X = 24
    const val EIXO_Y = 15

    /** O lado do desenho das pás ([pas]); o eixo fica no meio. */
    const val LADO_DAS_PAS = 58

    /** Quantos desenhos as pás têm para dar um quarto de volta (depois, as 4 pás se repetem). */
    const val QUADROS_DAS_PAS = 8

    /** As pás do moinho, giradas [quadro] oitavos de um quarto de volta. */
    fun pas(quadro: Int): Sprite = PAS[quadro.mod(QUADROS_DAS_PAS)]

    private val PAS: List<Sprite> by lazy {
        List(QUADROS_DAS_PAS) { q ->
            val img = Imagem(LADO_DAS_PAS, LADO_DAS_PAS)
            val p = Pincel(img)
            val c = LADO_DAS_PAS / 2f
            val giro = q * (PI.toFloat() / 2f) / QUADROS_DAS_PAS
            for (k in 0 until 4) {
                val a = giro + k * PI.toFloat() / 2f
                val ux = cos(a)
                val uy = sin(a)
                // A vela de pano fica de um lado da haste, do meio para a ponta.
                val vx = -uy
                val vy = ux
                val r0 = 6f
                val r1 = 27f
                val l = 5.5f
                p.poligono(
                    listOf(
                        c + ux * r0 to c + uy * r0,
                        c + ux * r1 to c + uy * r1,
                        c + ux * r1 + vx * l to c + uy * r1 + vy * l,
                        c + ux * r0 + vx * l to c + uy * r0 + vy * l,
                    ),
                ) { x, y ->
                    // As ripas da treliça, em xadrez sobre o pano.
                    val px = (x + 0.5f - c) * ux + (y + 0.5f - c) * uy
                    val ripa = (px.toInt() % 5 == 0)
                    if (ripa) Paleta.MADEIRA1 else if ((x + y) % 2 == 0) Paleta.PAREDE3 else Paleta.PAREDE2
                }
                p.linha((c + ux * 2).toInt(), (c + uy * 2).toInt(), (c + ux * r1).toInt(), (c + uy * r1).toInt(), Paleta.MADEIRA1)
            }
            p.circuloCheio(c.toInt(), c.toInt(), 2, Paleta.MADEIRA0)
            p.ponto(c.toInt() - 1, c.toInt() - 1, Paleta.MADEIRA2)
            contornar(img, Paleta.MADEIRA0)
            Sprite.de(img)
        }
    }

    /** Monte de feno, 16×16. */
    val FENO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 9f, 7f, 5.5f, PALHA, brilho = 0.05f)
        for (k in 0 until 7) {
            val x = 3 + ruido(k, 1, 51) % 10
            val y = 6 + ruido(k, 2, 51) % 7
            p.linha(x, y, x + 1, y - 2, if (k % 2 == 0) Paleta.TRIGO3 else Paleta.TRIGO0)
        }
        contornar(img, Paleta.MADEIRA0)
        Objetos.sombra(img, 8, 15, 7, 1)
        Sprite.de(img)
    }

    /** Espantalho de verdade (só pano e palha), 16×28: o que o Seu Inaba ainda tem no trigal. */
    val ESPANTALHO: Sprite by lazy {
        val img = Imagem(16, 28)
        val p = Pincel(img)
        p.retangulo(7, 9, 2, 18, Paleta.MADEIRA1)
        p.linhaV(7, 9, 18, Paleta.MADEIRA2)
        p.retangulo(1, 12, 14, 2, Paleta.MADEIRA1)
        // A camisa remendada.
        p.retangulo(4, 11, 8, 8, Paleta.TUNICA1)
        p.retangulo(4, 11, 3, 8, Paleta.TUNICA2)
        p.retangulo(9, 15, 2, 2, Paleta.FLOR_VERMELHA)
        // A palha das mãos e a cabeça de saco.
        p.linhaV(1, 13, 3, Paleta.TRIGO2)
        p.linhaV(14, 13, 3, Paleta.TRIGO2)
        p.esfera(8f, 7f, 3.5f, 3.5f, listOf(Paleta.PAREDE0, Paleta.PAREDE1, Paleta.PAREDE2, Paleta.PAREDE3))
        p.ponto(7, 7, Paleta.MADEIRA0)
        p.ponto(9, 7, Paleta.MADEIRA0)
        // O chapéu de palha.
        p.retangulo(3, 3, 10, 2, Paleta.TRIGO2)
        p.retangulo(5, 1, 6, 3, Paleta.TRIGO3)
        p.linhaH(5, 3, 6, Paleta.FLOR_VERMELHA)
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 27, 4, 1)
        Sprite.de(img)
    }

    /** Árvore de fruta do pomar, 32×36: a [Objetos.ARVORE] com maçãs. */
    val ARVORE_FRUTA: Sprite by lazy {
        val base = Objetos.ARVORE
        val img = Imagem(base.largura, base.altura)
        for (y in 0 until base.altura) for (x in 0 until base.largura) img[x, y] = base[x, y]
        val p = Pincel(img)
        for (k in 0 until 9) {
            val x = 6 + ruido(k, 1, 61) % 20
            val y = 5 + ruido(k, 2, 61) % 17
            if (Cor.alfa(img[x, y]) == 0 || Cor.alfa(img[x + 1, y + 1]) == 0) continue
            p.retangulo(x, y, 2, 2, Paleta.FLOR_VERMELHA)
            p.ponto(x + 1, y + 1, Paleta.TELHA1)
            p.ponto(x, y, Paleta.TELHA3)
        }
        Sprite.de(img)
    }

    // ---- O cemitério --------------------------------------------------------------------------

    /** Lápide de pedra, 16×16. */
    val LAPIDE: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(4, 5, 8, 9, Paleta.PEDRA2)
        p.linhaH(5, 4, 6, Paleta.PEDRA2)
        p.linhaH(6, 3, 4, Paleta.PEDRA2)
        p.retangulo(10, 5, 2, 9, Paleta.PEDRA1)
        p.linhaV(4, 5, 9, Paleta.PEDRA3)
        p.linhaH(6, 7, 4, Paleta.PEDRA0)
        p.linhaH(6, 9, 4, Paleta.PEDRA0)
        p.linhaH(3, 13, 10, Paleta.FOLHA1)
        p.ponto(5, 12, Paleta.FOLHA2)
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 15, 6, 1)
        Sprite.de(img)
    }

    /**
     * O memorial de Julius, 32×32 (2×2 tiles): a base de pedra com a placa e, fincada em cima, a
     * espada que ele deixou. Flores frescas: a Vó Ume vem sempre.
     */
    val MEMORIAL: Sprite by lazy {
        val img = Imagem(32, 32)
        val p = Pincel(img)
        // A base em dois degraus.
        p.retangulo(3, 26, 26, 5, Paleta.PEDRA1)
        p.linhaH(3, 26, 26, Paleta.PEDRA2)
        p.retangulo(7, 15, 18, 11, Paleta.PEDRA2)
        p.linhaV(7, 15, 11, Paleta.PEDRA3)
        p.retangulo(21, 15, 4, 11, Paleta.PEDRA1)
        p.linhaH(7, 15, 18, Paleta.PEDRA3)
        // A placa de bronze.
        p.retangulo(10, 18, 10, 5, Paleta.OURO0)
        p.retangulo(11, 19, 8, 3, Paleta.OURO1)
        p.linhaH(12, 20, 6, Paleta.OURO0)
        // A espada fincada na pedra.
        p.retangulo(15, 3, 2, 12, Paleta.PEDRA3)
        p.linhaV(16, 3, 12, Paleta.PEDRA1)
        p.ponto(15, 2, Paleta.PEDRA3)
        p.retangulo(11, 6, 10, 2, Paleta.MADEIRA1)
        p.linhaH(11, 6, 10, Paleta.MADEIRA3)
        p.retangulo(15, 0, 2, 6, Paleta.MADEIRA0)
        p.linhaH(14, 0, 4, Paleta.MADEIRA2)
        // O lenço amarrado no cabo, e as flores na base.
        p.retangulo(17, 8, 3, 2, Paleta.FLOR_VERMELHA)
        p.ponto(19, 10, Paleta.FLOR_VERMELHA)
        for ((x, cor) in listOf(5 to Paleta.FLOR_BRANCA, 8 to Paleta.FLOR_AMARELA, 23 to Paleta.FLOR_BRANCA, 26 to Paleta.FLOR_VERMELHA)) {
            p.ponto(x, 25, cor)
            p.ponto(x - 1, 26, cor)
            p.ponto(x + 1, 26, cor)
            p.ponto(x, 27, Paleta.FOLHA2)
        }
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** Árvore seca, sem folhas, 32×36: a do cemitério. */
    val ARVORE_SECA: Sprite by lazy { galhos(listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.PAREDE0, Paleta.PEDRA1), brasas = false) }

    /** Árvore queimada no ataque, 32×36: carvão e, aqui e ali, uma brasa. */
    val ARVORE_QUEIMADA: Sprite by lazy { galhos(CARVAO, brasas = true) }

    private fun galhos(cores: List<Int>, brasas: Boolean): Sprite {
        val img = Imagem(32, 36)
        val p = Pincel(img)
        p.retangulo(14, 14, 5, 19, cores[1])
        p.linhaV(14, 14, 19, cores[2])
        p.linhaV(18, 14, 19, cores[0])
        p.retangulo(11, 31, 10, 2, cores[1])
        p.linhaH(12, 31, 3, cores[2])
        // Os galhos, finos e tortos.
        val ramos = listOf(
            intArrayOf(15, 16, 7, 8), intArrayOf(7, 8, 3, 6), intArrayOf(7, 8, 8, 3),
            intArrayOf(17, 14, 25, 6), intArrayOf(25, 6, 28, 7), intArrayOf(25, 6, 24, 1),
            intArrayOf(16, 13, 15, 4), intArrayOf(15, 4, 12, 1), intArrayOf(15, 4, 18, 2),
            intArrayOf(18, 20, 24, 15), intArrayOf(14, 21, 9, 17),
        )
        for (r in ramos) {
            p.linha(r[0], r[1], r[2], r[3], cores[1])
            p.linha(r[0], r[1] + 1, r[2], r[3] + 1, cores[0])
        }
        if (brasas) {
            for ((x, y) in listOf(16 to 22, 15 to 27, 9 to 17, 24 to 15, 17 to 17)) {
                p.ponto(x, y, BRASA[2])
            }
            p.ponto(15, 22, BRASA[1])
        }
        contornar(img, Cor.rgb(0x0C0A0C))
        Objetos.sombra(img, 16, 33, 9, 2)
        return Sprite.de(img)
    }

    /** Toco queimado, 16×16. */
    val TOCO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(4, 7, 8, 7, CARVAO[1])
        p.linhaV(4, 7, 7, CARVAO[2])
        p.linhaV(11, 7, 7, CARVAO[0])
        p.linhaH(3, 13, 10, CARVAO[1])
        for ((x, y) in listOf(4 to 6, 6 to 5, 7 to 7, 9 to 4, 11 to 6)) p.ponto(x, y, CARVAO[1])
        p.ponto(7, 9, BRASA[2])
        p.ponto(8, 9, BRASA[1])
        contornar(img, Cor.rgb(0x0C0A0C))
        Objetos.sombra(img, 8, 15, 6, 1)
        Sprite.de(img)
    }

    /** Bloco de muro baixo de pedra, 16×16: emenda nos dois sentidos (o muro do cemitério). */
    val MURO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(0, 5, 16, 10, Paleta.PEDRA1)
        for ((x, y, w) in listOf(Triple(0, 5, 7), Triple(8, 5, 8), Triple(0, 10, 4), Triple(5, 10, 6), Triple(12, 10, 4))) {
            p.retangulo(x, y, w, 4, Paleta.PEDRA2)
            p.linhaH(x, y, w, Paleta.PEDRA3)
        }
        p.retangulo(0, 3, 16, 2, Paleta.PEDRA3)
        p.linhaH(0, 14, 16, Paleta.PEDRA0)
        p.ponto(3, 13, Paleta.FOLHA2)
        p.ponto(13, 8, Paleta.FOLHA1)
        Sprite.de(img)
    }

    // ---- A pedreira e a toca ----------------------------------------------------------------------

    /** Rochedo, 32×32 (2×2 tiles). */
    val ROCHEDO: Sprite by lazy {
        val img = Imagem(32, 32)
        val p = Pincel(img)
        p.esfera(16f, 20f, 14f, 10f, ROCHA, brilho = -0.05f)
        p.esfera(11f, 15f, 8f, 7f, ROCHA, brilho = 0.04f)
        p.esfera(22f, 17f, 7f, 6f, ROCHA)
        p.linha(14, 12, 17, 22, Paleta.PEDRA0)
        p.linha(17, 22, 15, 27, Paleta.PEDRA0)
        p.linha(22, 13, 24, 18, Paleta.PEDRA1)
        p.ponto(8, 25, Paleta.FOLHA1)
        p.ponto(9, 26, Paleta.FOLHA2)
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 16, 30, 13, 2)
        Sprite.de(img)
    }

    /** Carrinho de mina com pedras, 32×24 (2×1 tiles). */
    val CARRINHO: Sprite by lazy {
        val img = Imagem(32, 24)
        val p = Pincel(img)
        for (x in listOf(8, 22)) {
            p.circuloCheio(x, 20, 3, Paleta.PEDRA0)
            p.ponto(x, 20, Paleta.PEDRA2)
        }
        p.poligono(listOf(3f to 9f, 29f to 9f, 26f to 19f, 6f to 19f)) { x, _ -> if (x < 16) Paleta.MADEIRA2 else Paleta.MADEIRA1 }
        p.linhaH(3, 9, 27, Paleta.PEDRA2)
        p.linhaH(5, 14, 23, Paleta.PEDRA1)
        p.esfera(11f, 8f, 4f, 3f, ROCHA)
        p.esfera(18f, 7f, 4f, 3.5f, ROCHA, brilho = 0.05f)
        p.esfera(24f, 9f, 3f, 2f, ROCHA)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /**
     * A Toca das Brasas, 48×40 (3×2 tiles): a boca de pedra da caverna do Fagulho, com o fundo vermelho
     * de brasa, marcas de garra na pedra e ossos na entrada.
     */
    val TOCA: Sprite by lazy {
        val img = Imagem(48, 40)
        val p = Pincel(img)
        // A rocha em volta.
        p.esfera(24f, 22f, 24f, 18f, ROCHA, brilho = -0.12f)
        p.esfera(10f, 26f, 10f, 12f, ROCHA, brilho = -0.04f)
        p.esfera(38f, 26f, 10f, 12f, ROCHA, brilho = -0.1f)
        p.esfera(24f, 9f, 13f, 8f, ROCHA, brilho = 0.02f)
        // A boca: o escuro e o fundo em brasa.
        p.elipseCheia(24, 33, 11, 14, Cor.rgb(0x120A0E))
        p.retangulo(13, 33, 23, 7, Cor.rgb(0x120A0E))
        p.elipseCheia(24, 36, 7, 6, BRASA[0])
        p.elipseCheia(24, 37, 4, 3, BRASA[1])
        p.ponto(24, 37, BRASA[2])
        // Marcas de garra.
        for (k in 0 until 3) p.linha(37 + k * 2, 14, 35 + k * 2, 21, Paleta.PEDRA0)
        // Ossos na entrada.
        p.linhaH(8, 37, 5, Paleta.OSSO2)
        p.ponto(7, 36, Paleta.OSSO2)
        p.ponto(13, 38, Paleta.OSSO1)
        p.linhaH(36, 38, 4, Paleta.OSSO1)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    // ---- O interior da Toca das Brasas ------------------------------------------------------------

    /** Estalagmite, 16×24: a ponta de pedra que sobe do chão da caverna. Segura passo e tiro. */
    val ESTALAGMITE: Sprite by lazy {
        val img = Imagem(16, 24)
        val p = Pincel(img)
        p.esfera(8f, 19f, 6f, 4f, ROCHA, brilho = -0.08f)
        // O cone em três degraus, com a luz da esquerda.
        for (y in 4..19) {
            val meia = 1 + (y - 4) * 5 / 15
            p.linhaH(8 - meia, y, meia * 2, Paleta.PEDRA1)
            p.ponto(8 - meia, y, Paleta.PEDRA2)
            if (meia > 1) p.ponto(8 + meia - 1, y, Paleta.PEDRA0)
        }
        p.linhaV(7, 6, 10, Paleta.PEDRA3)
        p.linha(9, 10, 10, 15, Paleta.PEDRA0)
        // Uma gota de brasa escorrida, do calor da toca.
        p.ponto(6, 17, BRASA[0])
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 23, 6, 1)
        Sprite.de(img)
    }

    /** Ossos espalhados no chão, 16×16: o que sobrou do jantar do Fagulho. Só enfeite. */
    val OSSOS: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        fun osso(x0: Int, y0: Int, x1: Int, y1: Int) {
            p.linha(x0, y0, x1, y1, Paleta.OSSO2)
            for ((x, y) in listOf(x0 to y0, x1 to y1)) {
                p.ponto(x - 1, y, Paleta.OSSO2)
                p.ponto(x, y - 1, Paleta.OSSO1)
            }
        }
        osso(3, 11, 10, 8)
        osso(6, 13, 12, 13)
        // Um crânio pequeno de javali.
        p.elipseCheia(12, 8, 3, 2, Paleta.OSSO2)
        p.ponto(11, 8, CARVAO[0])
        p.ponto(13, 7, Paleta.OSSO1)
        contornar(img, CARVAO[0])
        Sprite.de(img)
    }

    /** Monte de brasas, 16×16: carvão aceso que o Fagulho junta para dormir quentinho. Só enfeite. */
    val BRASEIRO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.elipseCheia(8, 11, 6, 3, CARVAO[1])
        p.elipseCheia(8, 10, 4, 2, BRASA[0])
        for ((x, y, k) in listOf(Triple(6, 10, 1), Triple(9, 9, 2), Triple(10, 11, 1), Triple(5, 12, 0), Triple(8, 11, 3))) p.ponto(x, y, BRASA[k])
        p.ponto(7, 9, CARVAO[2])
        p.ponto(11, 10, CARVAO[2])
        contornar(img, CARVAO[0])
        Sprite.de(img)
    }

    /**
     * A fenda do covil, 48×32 (3 tiles de largura, na parede do fundo da câmara): o buraco por onde o
     * Fagulho entra e sai, com o calor vermelho lá dentro e garras riscadas na pedra.
     */
    val FENDA: Sprite by lazy {
        val img = Imagem(48, 32)
        val p = Pincel(img)
        p.esfera(24f, 20f, 23f, 12f, ROCHA, brilho = -0.2f)
        // A boca, em arco, com o fundo em brasa.
        p.elipseCheia(24, 26, 13, 12, Cor.rgb(0x120A0E))
        p.retangulo(11, 26, 27, 6, Cor.rgb(0x120A0E))
        p.elipseCheia(24, 29, 9, 5, BRASA[0])
        p.elipseCheia(24, 30, 5, 3, BRASA[1])
        p.linhaH(22, 30, 5, BRASA[2])
        p.ponto(24, 29, BRASA[3])
        // Dois olhos? Não: duas brasas maiores, que parecem olhos de longe.
        p.ponto(19, 24, BRASA[1])
        p.ponto(29, 24, BRASA[1])
        // As garras na pedra, dos dois lados.
        for (k in 0 until 3) {
            p.linha(5 + k * 2, 12, 3 + k * 2, 20, Paleta.PEDRA0)
            p.linha(39 + k * 2, 12, 41 + k * 2, 20, Paleta.PEDRA0)
        }
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /**
     * A luz do dia entrando pela boca da toca, 64×32 (4 tiles de largura, no chão das duas últimas linhas):
     * mais forte perto da saída e sumindo para dentro, em pontilhado, com tufos de capim lá fora. Mostra
     * de longe por onde se sai.
     */
    val LUZ_DA_SAIDA: Sprite by lazy {
        val img = Imagem(64, 32)
        val clara = Cor.misturar(Paleta.PEDRA2, Paleta.BRANCO, 0.5f)
        val morna = Cor.misturar(Paleta.PEDRA2, Paleta.TRIGO3, 0.45f)
        for (y in 0 until 32) for (x in 0 until 64) {
            val f = y / 31f
            val lado = (1f - abs(x - 31.5f) / 34f).coerceIn(0f, 1f)
            val d = f * f * lado
            if (d <= 0.04f || limiarBayer(x, y) >= d) continue
            img[x, y] = if (d > 0.55f) clara else morna
        }
        val p = Pincel(img)
        // Os tufos de capim de fora, que o vento empurra para dentro.
        for (x in listOf(6, 15, 27, 38, 47, 57)) {
            val k = ruido(x, 3, 61).mod(2)
            p.ponto(x, 31, Paleta.GRAMA1)
            p.ponto(x - 1, 30, Paleta.GRAMA2)
            p.ponto(x + 1, 30 - k, Paleta.GRAMA2)
            p.ponto(x, 29 - k, Paleta.GRAMA3)
        }
        Sprite.de(img)
    }

    // ---- Miudezas -------------------------------------------------------------------------------

    /** Baú fechado, 16×16. */
    val BAU: Sprite by lazy { bau(aberto = false) }

    /** Baú aberto e vazio, 16×16. */
    val BAU_ABERTO: Sprite by lazy { bau(aberto = true) }

    private fun bau(aberto: Boolean): Sprite {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(2, 8, 12, 6, Paleta.MADEIRA2)
        p.linhaH(2, 13, 12, Paleta.MADEIRA1)
        for (x in listOf(4, 11)) p.linhaV(x, 8, 6, Paleta.PEDRA1)
        if (aberto) {
            p.retangulo(2, 2, 12, 5, Paleta.MADEIRA1)
            p.linhaH(2, 2, 12, Paleta.MADEIRA2)
            p.retangulo(3, 7, 10, 2, Paleta.MADEIRA0)
        } else {
            p.retangulo(2, 4, 12, 4, Paleta.MADEIRA3)
            p.linhaH(3, 3, 10, Paleta.MADEIRA3)
            p.linhaH(2, 7, 12, Paleta.MADEIRA1)
            for (x in listOf(4, 11)) p.linhaV(x, 3, 5, Paleta.PEDRA2)
            p.retangulo(7, 7, 2, 3, Paleta.OURO2)
            p.ponto(7, 7, Paleta.OURO3)
        }
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 15, 6, 1)
        return Sprite.de(img)
    }

    /** Juncos da beira da lagoa, 16×16. */
    val JUNCO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        for ((x, alto) in listOf(4 to 9, 7 to 12, 9 to 8, 12 to 10)) {
            p.linhaV(x, 15 - alto, alto, Paleta.FOLHA2)
            p.ponto(x, 15 - alto, Paleta.FOLHA3)
        }
        for ((x, y) in listOf(7 to 4, 12 to 6)) {
            p.retangulo(x, y, 1, 3, Paleta.MADEIRA1)
            p.ponto(x, y, Paleta.MADEIRA2)
        }
        p.linha(5, 15, 2, 9, Paleta.FOLHA3)
        p.linha(10, 15, 14, 10, Paleta.FOLHA2)
        Sprite.de(img)
    }

    /** Vitória-régia com flor, 16×16, desenhada no chão (por cima da água). */
    val VITORIA_REGIA: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.elipseCheia(8, 9, 6, 4, Paleta.FOLHA2)
        p.elipseCheia(7, 8, 4, 2, Paleta.FOLHA3)
        p.linha(8, 9, 13, 8, Paleta.AGUA2)
        p.linha(8, 9, 13, 9, Paleta.AGUA2)
        p.ponto(6, 7, Paleta.FLOR_BRANCA)
        p.ponto(5, 8, Paleta.FLOR_BRANCA)
        p.ponto(7, 8, Paleta.FLOR_BRANCA)
        p.ponto(6, 8, Paleta.FLOR_AMARELA)
        Sprite.de(img)
    }

    /**
     * Ponte de tábuas de [tiles] tiles sobre o rio, que passa 4 pixels de cada lado para cobrir a margem.
     * A de 3 tiles é a [Objetos.PONTE].
     */
    fun ponte(tiles: Int): Sprite {
        val largura = tiles * TILE + 8
        val img = Imagem(largura, 18)
        val p = Pincel(img)
        p.retangulo(3, 15, largura - 6, 2, Cor.comAlfa(Paleta.AGUA0, 150))
        for (x in 1 until largura - 1 step 4) {
            val tom = when (ruido(x, 3, 17) % 3) {
                0 -> Paleta.MADEIRA2
                1 -> Paleta.MADEIRA3
                else -> Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.5f)
            }
            p.retangulo(x, 3, 3, 11, tom)
            p.linhaV(x, 3, 11, Cor.misturar(tom, Paleta.BRANCO, 0.18f))
            p.linhaV(x + 3, 3, 11, Paleta.MADEIRA1)
            p.ponto(x + 1, 5, Paleta.MADEIRA0)
            p.ponto(x + 1, 11, Paleta.MADEIRA0)
        }
        p.linhaH(1, 14, largura - 2, Paleta.MADEIRA0)
        for (y in listOf(1, 13)) {
            p.retangulo(0, y, largura, 2, Paleta.MADEIRA1)
            p.linhaH(0, y, largura, Paleta.MADEIRA3)
            var x = 2
            while (x < largura - 3) {
                p.retangulo(x, y - 1, 3, 4, Paleta.MADEIRA2)
                p.linhaH(x, y - 1, 3, Paleta.MADEIRA3)
                x += 16
            }
            p.retangulo(largura - 5, y - 1, 3, 4, Paleta.MADEIRA2)
        }
        contornar(img, Paleta.MADEIRA0)
        return Sprite.de(img)
    }

    /** Ponte de tábuas de [tiles] tiles, de norte a sul, que passa 4 pixels de cada lado para cobrir a margem. */
    fun ponteEmPe(tiles: Int): Sprite {
        val altura = tiles * TILE + 8
        val img = Imagem(20, altura)
        val p = Pincel(img)
        p.retangulo(18, 4, 2, altura - 8, Cor.comAlfa(Paleta.AGUA0, 150))
        for (y in 1 until altura - 1 step 4) {
            val tom = when (ruido(y, 3, 17) % 3) {
                0 -> Paleta.MADEIRA2
                1 -> Paleta.MADEIRA3
                else -> Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.5f)
            }
            p.retangulo(3, y, 13, 3, tom)
            p.linhaH(3, y, 13, Cor.misturar(tom, Paleta.BRANCO, 0.18f))
            p.linhaH(3, y + 3, 13, Paleta.MADEIRA1)
            p.ponto(5, y + 1, Paleta.MADEIRA0)
            p.ponto(13, y + 1, Paleta.MADEIRA0)
        }
        for (x in listOf(1, 16)) {
            p.retangulo(x, 0, 2, altura, Paleta.MADEIRA1)
            p.linhaV(x, 0, altura, Paleta.MADEIRA3)
            var y = 1
            while (y < altura - 3) {
                p.retangulo(x - 1, y, 4, 3, Paleta.MADEIRA2)
                p.linhaH(x - 1, y, 4, Paleta.MADEIRA3)
                y += 16
            }
            p.retangulo(x - 1, altura - 4, 4, 3, Paleta.MADEIRA2)
        }
        contornar(img, Paleta.MADEIRA0)
        return Sprite.de(img)
    }
}
