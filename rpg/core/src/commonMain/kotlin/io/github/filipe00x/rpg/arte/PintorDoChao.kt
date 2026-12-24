package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import kotlin.math.floor

/**
 * O chão de um mapa. Um mapa grande tem mais de um milhão de pixels, e a câmera mostra um pedaço de cada vez: ele é
 * pintado em blocos, e só quando a câmera chega perto ([garantir]).
 */
class ChaoPintado internal constructor(terreno: Terreno) {
    private val pintor = PintorDoChao(terreno)
    val largura: Int get() = pintor.w
    val altura: Int get() = pintor.h

    /** Se há água no mapa. */
    val temAgua: Boolean get() = pintor.temAgua

    private val colunas = (largura + BLOCO - 1) / BLOCO
    private val prontos = BooleanArray(colunas * ((altura + BLOCO - 1) / BLOCO))

    /** O desenho, com os blocos já pintados. */
    val imagem: Imagem get() = pintor.img

    /** A cor de um pixel do mapa. */
    operator fun get(x: Int, y: Int): Int {
        val b = y / BLOCO * colunas + x / BLOCO
        if (!prontos[b]) pintar(b)
        return pintor.img.pixels[y * largura + x]
    }

    /**
     * 0 fora da água; nela, 1 mais a distância até a margem, em quartos de pixel (até 31 pixels). É o que faz a água se
     * mexer depois de pintada. [i] é o índice do pixel na [imagem].
     */
    fun agua(i: Int): Int = pintor.agua(i)

    /** Pinta o que falta entre ([x0], [y0]) e ([x1], [y1]), em pixels do mapa; o que está fora dele não conta. */
    fun garantir(x0: Int, y0: Int, x1: Int, y1: Int) {
        if (x1 <= 0 || y1 <= 0 || x0 >= largura || y0 >= altura) return
        for (l in maxOf(0, y0) / BLOCO..(minOf(altura, y1) - 1) / BLOCO) for (c in maxOf(0, x0) / BLOCO..(minOf(largura, x1) - 1) / BLOCO) {
            val b = l * colunas + c
            if (!prontos[b]) pintar(b)
        }
    }

    private fun pintar(b: Int) {
        val x = b % colunas * BLOCO
        val y = b / colunas * BLOCO
        pintor.pintar(x, y, minOf(x + BLOCO, largura), minOf(y + BLOCO, altura))
        prontos[b] = true
    }

    private companion object {
        /** O lado de um bloco, em pixels: 4 tiles. */
        const val BLOCO = 64
    }
}

/**
 * Pinta o chão inteiro de um [Terreno]: a textura de cada solo e, principalmente, o encontro entre eles. As beiras não
 * seguem o quadriculado do mapa: cada pixel fica com o solo que pesa mais em volta dele, com um tremido por cima; a
 * relva passa por cima do caminho, e a água corre embaixo de um barranco. Os passos continuam valendo por tile.
 */
internal class PintorDoChao(private val t: Terreno) {
    private val b = t.bioma
    val w = t.colunas * TILE
    val h = t.linhas * TILE
    val img = Imagem(w, h)

    /** O solo de cada pixel ([Solo.ordinal]) ou o [BARRANCO]. */
    private val area = ByteArray(w * h)

    /** A distância até a beira da área, em quartos de pixel (até [LONGE]). */
    private val dist = ByteArray(w * h)

    /** O que há do outro lado da beira mais próxima. */
    private val vizinho = ByteArray(w * h)

    private val grama = Escala(b.grama)
    private val terra = Escala(b.terra)
    private val mato = Escala(b.mato)
    private val agua = Escala(b.agua)
    private val pedra = Escala(b.pedra)
    private val areia = Escala(b.areia)
    private val rocha = Escala(listOf(b.rochaSombra, b.rochaEscura, b.rochaMeio, b.rochaClara, b.pedra[2]))
    private val cascalho = Escala(listOf(b.pedra[0], b.cascalhoEscuro, b.cascalhoClaro, b.pedra[3]))
    private val carvao = Escala(
        listOf(Cor.misturar(b.carvao, Paleta.PRETO, 0.45f), b.carvao, b.carvaoClaro, b.cinza, Cor.misturar(b.cinza, b.pedra[3], 0.5f)),
    )
    private val calcada = Escala(listOf(b.rejunte, b.pedra[1], b.pedra[2], b.pedra[3]))
    private val abismo = Escala(b.abismo)
    private val lava = Escala(Bioma.TONS_DA_LAVA)
    private val madeira = Escala(listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3))

    /** Se a relva do lugar tem folhas (o capim), que passam por cima das beiras; a areia e a neve não têm. */
    private val temFolhas = b.textura == Textura.GRAMA || b.textura == Textura.MATA
    private val capim = if (b.textura == Textura.MATA) Texturas.CAPIM_DA_MATA else Texturas.CAPIM
    private val matoAlto = if (b.espigas) Texturas.TRIGAL else Texturas.FOLHAGEM
    private val naCaverna = t.base == Solo.ROCHA

    init {
        demarcar()
        barrancos()
        medir()
    }

    val temAgua: Boolean = area.any { it == AGUA }

    fun agua(i: Int): Int = if (area[i] == AGUA) dist[i] + 1 else 0

    /** Pinta os pixels de ([x0], [y0]) até antes de ([x1], [y1]). */
    fun pintar(x0: Int, y0: Int, x1: Int, y1: Int) {
        for (y in y0 until y1) {
            var i = y * w + x0
            for (x in x0 until x1) {
                var cor = corDe(x, y, i)
                if (dist[i] <= PERTO && vizinho[i] == TRIGO && area[i] != TRIGO) cor = juntoDoTrigo(x, y, cor)
                img.pixels[i++] = cor
            }
        }
        Enfeites(x0, y0, x1, y1).espalhar()
    }

    // ---- De quem é cada pixel -------------------------------------------------------------------------------

    /** O chão feito por gente segue o quadriculado à risca; o resto se arredonda. */
    private fun duro(s: Byte) = s == MADEIRA || s == LADRILHO || s == TAPETE || s == PAREDE || s == ABISMO

    private fun piso(s: Byte) = s == MADEIRA || s == LADRILHO

    /** O que se espalha por cima de um piso, sem respeitar as lajes: o entulho, a cinza, a areia. */
    private fun espalhado(s: Byte) = s == CASCALHO || s == QUEIMADO || s == AREIA || s == NEVE || s == LAMA

    /** Como o solo vizinho [s] conta para um pixel de um tile do solo [meu]: o que não se mistura com ele conta como [meu]. */
    private fun conta(s: Byte, meu: Byte): Byte = when {
        s == meu -> s
        piso(s) && espalhado(meu) || piso(meu) && espalhado(s) -> s
        duro(s) || duro(meu) -> meu
        else -> s
    }

    private fun codigo(c: Int, l: Int): Byte {
        val s = t[c, l]
        return (if (s == Solo.FLORES) Solo.GRAMA else s).ordinal.toByte()
    }

    private fun demarcar() {
        for (l in 0 until t.linhas) for (c in 0 until t.colunas) {
            val meu = codigo(c, l)
            var misto = false
            for (dl in -1..1) for (dc in -1..1) if (conta(codigo(c + dc, l + dl), meu) != meu) misto = true
            for (y in l * TILE until (l + 1) * TILE) {
                val i = y * w + c * TILE
                if (misto) for (lx in 0 until TILE) area[i + lx] = soloEm(c * TILE + lx, y, meu) else area.fill(meu, i, i + TILE)
            }
        }
    }

    /** O solo do pixel, no meio de quatro tiles: quem pesa mais ali, com o lugar entortado por um ruído largo. */
    private fun soloEm(x: Int, y: Int, meu: Byte): Byte {
        val px = x + 0.5f + (Texturas.RECORTE_X[x, y] - 0.5f) * RECORTE
        val py = y + 0.5f + (Texturas.RECORTE_Y[x, y] - 0.5f) * RECORTE
        val s = maisPesado(px, py, meu, sem = NENHUM)
        if (!temCalcadaPerto(x, y)) return s
        // A calçada vai de pedra em pedra: cada uma está inteira ou não está.
        val p = Calcamento.em(x, y)
        val naPedra = maisPesado(p.meioX(x), p.meioY(y), meu, sem = NENHUM) == CALCADA
        return if (naPedra) CALCADA else if (s != CALCADA) s else maisPesado(px, py, if (meu == CALCADA) NENHUM else meu, sem = CALCADA)
    }

    private fun temCalcadaPerto(x: Int, y: Int): Boolean {
        val c = x / TILE
        val l = y / TILE
        for (dl in -1..1) for (dc in -1..1) if (codigo(c + dc, l + dl) == CALCADA) return true
        return false
    }

    /** O solo que pesa mais no ponto ([px], [py]) entre os quatro tiles em volta, sem contar o solo [sem]. */
    private fun maisPesado(px: Float, py: Float, meu: Byte, sem: Byte): Byte {
        val fx = px / TILE - 0.5f
        val fy = py / TILE - 0.5f
        val c0 = floor(fx).toInt()
        val l0 = floor(fy).toInt()
        val u = fx - c0
        val v = fy - l0
        fun de(c: Int, l: Int): Byte = conta(codigo(c, l), meu)
        val a = de(c0, l0)
        val bb = de(c0 + 1, l0)
        val c = de(c0, l0 + 1)
        val d = de(c0 + 1, l0 + 1)
        var pa = (1f - u) * (1f - v)
        var pb = u * (1f - v)
        var pc = (1f - u) * v
        var pd = u * v
        // Junta os iguais.
        if (bb == a) { pa += pb; pb = 0f }
        if (c == a) { pa += pc; pc = 0f } else if (c == bb) { pb += pc; pc = 0f }
        if (d == a) { pa += pd; pd = 0f } else if (d == bb) { pb += pd; pd = 0f } else if (d == c) { pc += pd; pd = 0f }
        if (sem != NENHUM) {
            if (a == sem) pa = -1f
            if (bb == sem) pb = -1f
            if (c == sem) pc = -1f
            if (d == sem) pd = -1f
        }
        var melhor = a
        var peso = pa
        if (pb > peso) { melhor = bb; peso = pb }
        if (pc > peso) { melhor = c; peso = pc }
        if (pd > peso) { melhor = d; peso = pd }
        // Só havia o solo que não conta: fica o chão do fundo do mapa.
        return if (peso < 0f || melhor == NENHUM) t.base.ordinal.toByte() else melhor
    }

    /** A altura da parede de terra, em pixels, entre o solo [s] e a água logo abaixo dele na tela. */
    private fun alturaDoBarranco(s: Byte): Int = when (s) {
        GRAMA, CAMINHO, ARADA, TRIGO, QUEIMADO, CASCALHO, NEVE -> 5
        CALCADA, LADRILHO, ROCHA -> 4
        LAMA, GELO -> 2
        else -> 0
    }

    /** Onde há terra em cima da água, os primeiros pixels dela viram o barranco. */
    private fun barrancos() {
        val desde = IntArray(w) { 99 }
        val cima = ByteArray(w)
        for (y in 1 until h) for (x in 0 until w) {
            val i = y * w + x
            if (area[i] != AGUA && area[i] != LAVA) continue
            val acima = area[i - w]
            if (acima != area[i] && acima != BARRANCO) {
                desde[x] = 0
                cima[x] = acima
            } else {
                desde[x]++
            }
            val alto = alturaDoBarranco(cima[x])
            if (alto > 0 && desde[x] < alto + ruido(x / 3, 2, 57) % 2) area[i] = BARRANCO
        }
    }

    /** A distância de cada pixel até a beira da sua área, e o que há do outro lado. */
    private fun medir() {
        fun olhar(i: Int, j: Int, reto: Boolean) {
            val outro = area[j]
            if (outro != area[i]) {
                val d = if (reto) 2 else 4
                if (d < dist[i]) {
                    dist[i] = d.toByte()
                    vizinho[i] = outro
                }
            } else {
                val d = dist[j] + if (reto) 4 else 6
                if (d < dist[i]) {
                    dist[i] = d.toByte()
                    vizinho[i] = vizinho[j]
                }
            }
        }
        dist.fill(LONGE)
        for (y in 0 until h) for (x in 0 until w) {
            val i = y * w + x
            if (x > 0) olhar(i, i - 1, reto = true)
            if (y > 0) {
                olhar(i, i - w, reto = true)
                if (x > 0) olhar(i, i - w - 1, reto = false)
                if (x < w - 1) olhar(i, i - w + 1, reto = false)
            }
        }
        for (y in h - 1 downTo 0) for (x in w - 1 downTo 0) {
            val i = y * w + x
            if (x < w - 1) olhar(i, i + 1, reto = true)
            if (y < h - 1) {
                olhar(i, i + w, reto = true)
                if (x < w - 1) olhar(i, i + w + 1, reto = false)
                if (x > 0) olhar(i, i + w - 1, reto = false)
            }
        }
    }

    /** O solo do pixel, ou [NENHUM] fora do mapa. */
    private fun em(x: Int, y: Int): Byte = if (x < 0 || y < 0 || x >= w || y >= h) NENHUM else area[y * w + x]

    // ---- As cores -------------------------------------------------------------------------------------------

    private fun corDe(x: Int, y: Int, i: Int): Int = when (area[i]) {
        GRAMA -> relva(x, y, i)
        CAMINHO -> caminho(x, y, i)
        TRIGO -> trigo(x, y)
        AGUA -> agua(x, y, i)
        BARRANCO -> barranco(x, y)
        ARADA -> arada(x, y, i)
        CALCADA -> calcada(x, y, i)
        QUEIMADO -> queimado(x, y, i)
        CASCALHO -> cascalho(x, y, i)
        ROCHA -> if (naCaverna) lajes(x, y) else lajedo(x, y, i)
        PAREDE -> parede(x, y)
        NEVE -> neve(x, y, i)
        AREIA -> praia(x, y, i)
        LAMA -> lama(x, y, i)
        MADEIRA -> tabuas(x, y, i)
        LADRILHO -> ladrilho(x, y)
        TAPETE -> tapete(x, y, i)
        GELO -> gelo(x, y, i)
        LAVA -> lava(x, y, i)
        else -> abismo(x, y)
    }

    private fun largo(x: Int, y: Int) = Texturas.LARGO[x, y] - 0.5f
    private fun medio(x: Int, y: Int) = Texturas.MEDIO[x, y] - 0.5f

    /** De 0 a 1, com a subida macia. */
    private fun liso(k: Float): Float {
        val c = k.coerceIn(0f, 1f)
        return c * c * (3f - 2f * c)
    }

    /** O chão aberto da região, longe das beiras. */
    private fun relvaLisa(x: Int, y: Int): Int = when (b.textura) {
        Textura.GRAMA, Textura.MATA -> grama.de(tomDoCapim(x, y))
        Textura.AREIA -> grama.em(1.95f + ondasDeAreia(x, y))
        Textura.NEVE -> grama.em(2.15f + montesDeNeve(x, y))
        Textura.CINZA -> {
            val racha = Texturas.PLACAS.beira(x, y) < 0.72f && Texturas.PLACAS.sorte(x, y) < 0.3f
            grama.em(if (racha) 0.5f else 1.85f + largo(x, y) * 1.4f + Texturas.MEDIO.relevo(x, y) * 1.6f)
        }
        Textura.NUVEM -> {
            // Rolos de nuvem, uns na frente dos outros: claros em cima e azulados embaixo.
            val fileira = y / 11
            val cx = (x + fileira * 13 + (largo(x / 2, y / 2) * 9f).toInt()).mod(26) - 13
            val k = y % 11 + cx * cx / 24
            grama.em(3.7f - k * 0.21f + largo(x, y) * 0.8f)
        }
    }

    private fun tomDoCapim(x: Int, y: Int): Int = 16 + capim[x, y] + (largo(x, y) * 17f + medio(x, y) * 5f).toInt()

    private fun ehMaisBaixo(s: Byte) = when (s) {
        CAMINHO, AGUA, BARRANCO, ARADA, CASCALHO, AREIA, LAMA, GELO, LAVA, ABISMO -> true
        else -> false
    }

    /** A relva e as beiras dela: a dobra escura onde o torrão acaba para baixo, e a luz onde ele começa. */
    private fun relva(x: Int, y: Int, i: Int): Int {
        if (dist[i] > PERTO * 2) return relvaLisa(x, y)
        val outro = vizinho[i]
        val d = dist[i] / 4f
        if (outro == QUEIMADO) {
            // Em volta do fogo, a grama secou antes de queimar: em degraus, com a beira de cada um desfiada em folhas.
            val seco = (4f - (d + Texturas.LAMINAS[(x * 3 + y / 2) and 255] * 0.7f) / 1.7f).toInt().coerceIn(0, 3)
            return when (seco) {
                0 -> relvaLisa(x, y)
                1 -> Cor.misturar(relvaLisa(x, y), b.mato[1], 0.28f)
                2 -> Cor.misturar(relvaLisa(x, y), b.mato[1], 0.6f)
                else -> Cor.misturar(relvaLisa(x, y), b.mato[0], 0.75f)
            }
        }
        if (d > 3.6f) return relvaLisa(x, y)
        if (!ehMaisBaixo(outro)) {
            // Encostada numa coisa mais alta (a calçada, o cais), ela escurece no pé dela.
            return if (d < 1f && outro != TRIGO) Cor.misturar(relvaLisa(x, y), b.grama[0], 0.45f) else relvaLisa(x, y)
        }
        if (!temFolhas) {
            val luz = if (ehMaisBaixo(em(x, y + 1))) 0.45f else if (ehMaisBaixo(em(x, y - 1)) || ehMaisBaixo(em(x - 1, y))) -0.4f else 0f
            return if (luz > 0f) Cor.misturar(relvaLisa(x, y), b.grama[0], luz) else if (luz < 0f) Cor.misturar(relvaLisa(x, y), b.grama[4], -luz) else relvaLisa(x, y)
        }
        val folha = Texturas.LAMINAS[x and 255]
        return when {
            ehMaisBaixo(em(x, y + 1)) -> grama.de(6)
            ehMaisBaixo(em(x, y + 2)) -> grama.de(if (folha >= 1) 8 else 12)
            ehMaisBaixo(em(x, y + 3)) -> grama.de(if (folha >= 2) 11 else 18)
            ehMaisBaixo(em(x, y - 1)) -> grama.de(25)
            ehMaisBaixo(em(x - 1, y)) -> grama.de(21)
            ehMaisBaixo(em(x + 1, y)) -> grama.de(9)
            else -> relvaLisa(x, y)
        }
    }

    /** As folhas da relva de baixo que passam por cima deste ponto; 0 se não há nenhuma. */
    private fun folhasNaFrente(x: Int, y: Int, i: Int): Int {
        if (!temFolhas || dist[i] > PERTO || vizinho[i] != GRAMA) return 0
        val folha = Texturas.LAMINAS[x and 255]
        for (k in 1..folha) if (em(x, y + k) == GRAMA) return grama.de(if (k == folha) 27 else 20)
        return 0
    }

    /** Quanto a relva (ou outra coisa mais alta) em cima e à esquerda escurece este ponto, em tons. */
    private fun sombraDaBeira(x: Int, y: Int, i: Int): Float {
        if (dist[i] > PERTO) return 0f
        fun alta(s: Byte) = s == GRAMA || s == NEVE || s == CALCADA || s == QUEIMADO || s == ROCHA && !naCaverna
        return when {
            alta(em(x, y - 1)) -> 1.15f
            alta(em(x, y - 2)) -> 0.75f
            alta(em(x - 1, y)) -> 0.7f
            alta(em(x, y - 3)) -> 0.3f
            else -> 0f
        }
    }

    private fun caminho(x: Int, y: Int, i: Int): Int {
        val folha = folhasNaFrente(x, y, i)
        if (folha != 0) return folha
        val d = dist[i] / 4f
        // Batido e claro no meio, por onde se anda; mais escuro na beira.
        val v = 1.8f + 0.42f * liso(d / 9f) + largo(x, y) * 0.7f + medio(x, y) * 0.45f + Texturas.RISCOS[x, y] / 8f
        return terra.em(v - sombraDaBeira(x, y, i))
    }

    /** Fileiras de pedras de vários tamanhos, com a quina de cima clara e o musgo no rejunte. */
    private fun calcada(x: Int, y: Int, i: Int): Int {
        val p = Calcamento.em(x, y)
        val px = p.dentroX(x)
        val py = p.dentroY(y)
        val ultimaX = p.largura - 2
        val quina = (px == 0 || px == ultimaX) && (py == 0 || py == Calcamento.ALTURA - 2)
        if (px > ultimaX || py > Calcamento.ALTURA - 2 || quina) {
            val musgo = temFolhas && (medio(x, y) > 0.16f || dist[i] < 14 && vizinho[i] == GRAMA)
            return if (musgo) Cor.misturar(calcada.de(0), grama.de(10), 0.5f) else calcada.em(if (quina) 0.55f else 0.2f)
        }
        val sorte = ruido(p.numero, p.fileira, 15)
        var v = 1.72f + (sorte % 100) / 250f + largo(x, y) * 0.6f
        if (py == 0) v += 0.5f else if (px == 0) v += 0.22f
        if (py == Calcamento.ALTURA - 2) v -= 0.4f else if (px == ultimaX) v -= 0.28f
        val cor = calcada.em(v)
        // Uma pedra ou outra puxa para a cor da terra do lugar.
        return if (sorte / 100 % 7 == 0) Cor.misturar(cor, terra.em(v), 0.35f) else cor
    }

    /** A horta e a roça: leiras largas, iluminadas de cima, com o sulco escuro entre elas. */
    private fun arada(x: Int, y: Int, i: Int): Int {
        val folha = folhasNaFrente(x, y, i)
        if (folha != 0) return folha
        val torto = (Texturas.RECORTE_Y[x, 0] * 3f).toInt()
        val v = when ((y + torto) % 8) {
            0 -> 2.75f
            1 -> 2.45f
            2 -> 2.1f
            3 -> 1.85f
            4 -> 1.5f
            5 -> 1.05f
            6 -> 0.45f
            else -> 0.75f
        } + medio(x, y) * 0.7f + Texturas.RISCOS[x, y] / 9f
        val d = dist[i] / 4f
        return terra.em(v - sombraDaBeira(x, y, i) * 0.8f - if (d < 1.2f) 0.6f else 0f)
    }

    /** O mato alto: a textura das espigas ou das folhas e, na beira da frente, os talos até o chão. */
    private fun trigo(x: Int, y: Int): Int {
        var base = 0
        while (base < TALOS && em(x, y + base + 1).let { it == TRIGO || it == NENHUM }) base++
        val tom = matoAlto[x, y]
        if (base < TALOS) {
            // A frente do campo: as espigas em cima e, embaixo delas, os talos na sombra.
            val talo = (x + ruido(x / 5, 1, 63) % 2) % 3
            val v = when {
                base >= TALOS - 1 && tom >= 17 -> tom
                talo == 0 -> 13
                talo == 1 -> 8
                else -> 3
            }
            return mato.de(v - if (base < 2) 4 else 0)
        }
        return mato.de(tom + (largo(x, y) * 9f).toInt())
    }

    /** O chão junto do mato alto: as pontas que passam por cima da beira de trás, e a sombra na da frente. */
    private fun juntoDoTrigo(x: Int, y: Int, cor: Int): Int {
        for (k in 1..3) if (em(x, y + k) == TRIGO && matoAlto[x, y] >= 17) return mato.de(matoAlto[x, y])
        if (em(x, y - 1) == TRIGO) return Cor.misturar(cor, Paleta.PRETO, 0.42f)
        if (em(x, y - 2) == TRIGO || em(x - 1, y) == TRIGO) return Cor.misturar(cor, Paleta.PRETO, 0.24f)
        return cor
    }

    // ---- A água ---------------------------------------------------------------------------------------------

    private fun agua(x: Int, y: Int, i: Int): Int {
        val d = dist[i] / 4f
        val outro = vizinho[i]
        var v = 2.9f - 0.95f * liso(d / 9f) - 0.85f * liso((d - 7f) / 23f) + medio(x, y) * 0.5f + largo(x, y) * 0.35f
        if (d < 1f && outro != BARRANCO && !duro(outro)) v = 3.65f
        // A sombra do que está em cima: o barranco, o cais, a parede.
        var k = 1
        while (k <= 7 && em(x, y - k) == AGUA) k++
        if (k <= 7) {
            val cima = em(x, y - k)
            if (cima == BARRANCO) v -= (8 - k) * 0.12f else if (duro(cima)) v -= (8 - k) * 0.19f
        }
        val cor = agua.em(v)
        // Na praia, a areia aparece embaixo da água rasa.
        return if (outro == AREIA && d < 9f) Cor.misturar(cor, areia.em(1.4f), (1f - d / 9f) * 0.42f) else cor
    }

    /** O barranco: a parede de terra (ou de pedra) entre o chão e a água, vista de frente. */
    private fun barranco(x: Int, y: Int): Int {
        var k = 1
        while (k < 9 && em(x, y - k) == BARRANCO) k++
        val cima = em(x, y - k)
        if (cima == GRAMA && temFolhas) {
            val folha = Texturas.LAMINAS[(x + 91) and 255]
            if (k <= folha) return grama.de(if (k == folha) 5 else 9)
        }
        val ultimo = em(x, y + 1) != BARRANCO
        if (cima == CALCADA || cima == LADRILHO) {
            val junta = (x + (y / 3) * 4) % 7 == 0
            return pedra.em((if (k == 1) 0.4f else if (junta || ultimo) 0.25f else 1.35f - k * 0.14f) + largo(x, y) * 0.4f)
        }
        if (cima == ROCHA) return rocha.em(if (k == 1) 0.4f else 1.9f - k * 0.35f + medio(x, y))
        if (cima == NEVE || cima == GELO) return NEVE_NO_ESCURO.em(if (k == 1) 2.2f else 1.9f - k * 0.38f + medio(x, y))
        val veio = when (ruido(x / 2, y / 3, 67) % 5) {
            0 -> 0.4f
            1 -> -0.3f
            else -> 0f
        }
        return terra.em(if (k == 1) 0.25f else if (ultimo) 0.1f else 1.55f - k * 0.25f + veio)
    }

    /** A areia: ondinhas largas de vento, umas fortes, outras apagadas. */
    private fun ondasDeAreia(x: Int, y: Int): Float {
        val fase = y * 0.74f + Texturas.MEDIO[x, y] * 5f + Texturas.LARGO[x, y] * 13f
        val onda = kotlin.math.sin(fase)
        val forca = liso((Texturas.LARGO[x + 90, y + 40] - 0.38f) * 4f)
        val crista = if (onda > 0.8f) 0.5f else if (onda < -0.72f) -0.32f else 0f
        return crista * forca + Texturas.LARGO.relevo(x, y) * 3.2f + medio(x, y) * 0.35f
    }

    private fun praia(x: Int, y: Int, i: Int): Int {
        val folha = folhasNaFrente(x, y, i)
        if (folha != 0) return folha
        val d = dist[i] / 4f
        var v = 2f + ondasDeAreia(x, y) * 0.8f
        val outro = vizinho[i]
        // Rente à água, a areia molhada é lisa e escura.
        if (outro == AGUA && d < 6f) v = 0.75f + d * 0.13f + medio(x, y) * 0.4f
        return areia.em(v - sombraDaBeira(x, y, i) * 0.9f)
    }

    private fun montesDeNeve(x: Int, y: Int): Float =
        Texturas.LARGO.relevo(x, y) * 7.5f + Texturas.MEDIO.relevo(x, y) * 1.1f + (if (ruido(x, y, 44) % 260 == 0) 1.5f else 0f)

    private fun neve(x: Int, y: Int, i: Int): Int {
        if (dist[i] <= PERTO && !duro(vizinho[i])) {
            // A neve fofa tem altura: a beira de baixo é uma dobra azul.
            if (em(x, y + 1) != NEVE) return NEVE_NO_ESCURO.em(1.1f)
            if (em(x, y + 2) != NEVE) return NEVE_NO_ESCURO.em(1.8f)
            if (em(x, y - 1) != NEVE || em(x - 1, y) != NEVE) return NEVE_NO_ESCURO.em(4f)
        }
        return NEVE_NO_ESCURO.em(3.1f + montesDeNeve(x, y) * 0.8f)
    }

    /** Acima de 0, há uma poça no ponto; quanto maior, mais longe da beira dela. */
    private fun poca(x: Int, y: Int): Float = Texturas.LARGO[x + 77, y * 2 + 13] + medio(x, y * 2) * 0.22f - 0.64f

    private fun lama(x: Int, y: Int, i: Int): Int {
        val folha = folhasNaFrente(x, y, i)
        if (folha != 0) return folha
        val d = dist[i] / 4f
        // As poças espelham o céu, com um fio de luz na beira de cima.
        val poca = poca(x, y)
        if (poca > 0f && d > 4f) return if (poca(x, y - 1) <= 0f) terra.em(0f) else if (poca(x, y + 1) <= 0f) agua.em(3f) else agua.em(1.3f + poca * 5f)
        val v = 0.85f + Texturas.MEDIO.relevo(x, y) * 2.6f + largo(x, y) * 0.9f + Texturas.RISCOS[x, y] / 12f
        return terra.em(v - sombraDaBeira(x, y, i) * 0.6f)
    }

    // ---- A pedra e a cinza ----------------------------------------------------------------------------------

    private fun queimado(x: Int, y: Int, i: Int): Int {
        val d = dist[i] / 4f
        val folha = if (temFolhas && vizinho[i] == GRAMA && d < 3.6f) Texturas.LAMINAS[x and 255] else 0
        // Os tocos do capim queimado, na beira.
        for (k in 1..folha) if (em(x, y + k) == GRAMA) return Cor.misturar(b.mato[0], b.carvao, 0.3f)
        val placa = Texturas.PLACAS
        if (placa.beira(x, y) < 0.72f && placa.sorte(x, y) < 0.3f) return carvao.em(0.15f)
        val v = 1.15f + largo(x, y) * 2.6f + medio(x, y) * 1.3f + Texturas.MEDIO.relevo(x, y) * 1.5f
        val beira = (d + Texturas.LAMINAS[(x * 5 + y) and 255] * 0.6f)
        return if (beira < 1.6f) Cor.misturar(carvao.em(v), b.mato[0], 0.42f) else if (beira < 3.4f) Cor.misturar(carvao.em(v), b.terra[0], 0.35f) else carvao.em(v)
    }

    private fun cascalho(x: Int, y: Int, i: Int): Int {
        val folha = folhasNaFrente(x, y, i)
        if (folha != 0) return folha
        val p = Texturas.PEDRINHAS
        val beira = p.beira(x, y)
        val v = when {
            beira < 0.45f -> 0.75f
            beira < 1.3f -> 1.65f + p.luz(x, y) * 0.55f
            else -> 1.75f
        } + (p.sorte(x, y) - 0.5f) * 0.6f + largo(x, y) * 0.6f
        return cascalho.em(v - sombraDaBeira(x, y, i))
    }

    /** O chão da caverna: lajes irregulares, com a quina de cima clara e a fresta escura. */
    private fun lajes(x: Int, y: Int): Int {
        val p = Texturas.LAJES
        val beira = p.beira(x, y)
        val sorte = p.sorte(x, y)
        val v = when {
            beira < 0.72f -> if (medio(x, y) > 0.08f) 1.55f else 0.85f
            beira < 1.8f -> 1.85f + p.luz(x, y) * 0.4f
            else -> 1.85f
        } + (sorte - 0.5f) * 0.45f + largo(x, y) * 1.1f + medio(x, y) * 0.4f
        return rocha.em(v)
    }

    /** A rocha que aflora no meio da relva: um degrau baixo, com a face escura virada para baixo. */
    private fun lajedo(x: Int, y: Int, i: Int): Int {
        if (dist[i] <= PERTO) {
            val faceDeBaixo = (1..3).firstOrNull { em(x, y + it) != ROCHA }
            if (faceDeBaixo != null) return rocha.em(0.35f + faceDeBaixo * 0.25f)
            if (em(x, y - 1) != ROCHA || em(x - 1, y) != ROCHA) return rocha.em(3.3f)
            if (em(x + 1, y) != ROCHA) return rocha.em(0.8f)
        }
        return lajes(x, y)
    }

    /** O piso lavrado dos castelos: lajes de um tile em dois tons, com a quina clara e uma ou outra rachada. */
    private fun ladrilho(x: Int, y: Int): Int {
        val px = x % TILE
        val py = y % TILE
        val c = x / TILE
        val l = y / TILE
        val clara = (c + l) % 2 == 0
        val sorte = ruido(c, l, 45)
        val desgaste = largo(x, y) * 0.35f + medio(x, y) * 0.18f + (sorte % 9 - 4) * 0.02f
        val meio = if (clara) 1.42f else 1.02f
        // A rachadura: um risco quebrado que atravessa uma quina da laje.
        val racha = sorte % 11 == 0 && (px - py * 2 / 3 - 3 == (py / 4) % 2) && py < 12
        return pedra.em(
            when {
                px == TILE - 1 || py == TILE - 1 -> 0.28f
                racha -> 0.4f
                px == 0 || py == 0 -> meio + 0.42f
                px == TILE - 2 || py == TILE - 2 -> meio - 0.2f
                else -> meio + desgaste
            },
        )
    }

    /** Tábuas na horizontal, cada uma com o seu tom e os seus veios; na beira do cais, a viga. */
    private fun tabuas(x: Int, y: Int, i: Int): Int {
        if (t.base != Solo.MADEIRA && dist[i] < 8 && vizinho[i] != PAREDE) return madeira.em(if (dist[i] < 4) 0.1f else 1.15f)
        val tabua = y / 5
        val desloc = ruido(tabua, 3, 47) % 40
        val px = (x + desloc) % 40
        val py = y % 5
        val sorte = ruido((x + desloc) / 40, tabua, 48)
        if (py == 4) return madeira.em(0.25f)
        if (px == 0) return madeira.em(0.4f)
        if ((px == 2 || px == 38) && py == 1) return madeira.em(0.5f)
        // Os veios: riscos compridos, um por tábua, em alturas diferentes.
        val veio = py == 1 + sorte / 7 % 3 && ruido((x + sorte % 50) / 11, tabua, 49) % 3 == 0
        val v = 1.95f + (sorte % 100) / 260f + largo(x, y) * 0.5f + (if (py == 0) 0.38f else 0f) - (if (py == 3) 0.14f else 0f) - if (veio) 0.32f else 0f
        return madeira.em(v)
    }

    private fun tapete(x: Int, y: Int, i: Int): Int {
        val d = dist[i] / 4f
        val panos = b.tapete
        if (d < 1f) return panos[0]
        if (d < 2f) return panos[3]
        if (d < 3f) return panos[0]
        val fio = (x + y) % 8 == 0
        val outroFio = (x - y).mod(8) == 0
        val cor = when {
            fio && outroFio -> panos[3]
            fio || outroFio -> panos[2]
            else -> panos[1]
        }
        return Cor.misturar(cor, panos[0], (0.16f + largo(x, y) * 0.5f).coerceIn(0f, 0.45f))
    }

    private fun gelo(x: Int, y: Int, i: Int): Int {
        val d = dist[i] / 4f
        if (d < 1f && !duro(vizinho[i])) return GELO_CLARO.em(3f)
        val p = Texturas.PLACAS
        // Trincas brancas entre algumas placas, e o brilho comprido na diagonal.
        if (p.beira(x, y) < 0.72f && p.sorte(x, y) < 0.35f) return GELO_CLARO.em(2.7f)
        val risco = (x + y * 2 + (Texturas.LARGO[x / 2, y / 2] * 30f).toInt()) % 41
        val brilho = if (risco < 3) 0.9f - risco * 0.25f else if (risco in 6..7) 0.4f else 0f
        return GELO_CLARO.em(1.1f + largo(x, y) * 1.6f + brilho * liso(largo(x + 50, y) * 5f + 0.5f) + if (d < 3f) 0.5f else 0f)
    }

    private fun lava(x: Int, y: Int, i: Int): Int {
        val d = dist[i] / 4f
        if (d < 1.2f && !duro(vizinho[i])) return CROSTA
        val p = Texturas.PLACAS
        val beira = p.beira(x, y)
        // Onde a lava está mais viva, a crosta se abre.
        val crosta = 1.7f + largo(x, y) * 6f
        return when {
            beira < 0.5f -> lava.em(2.85f)
            beira < 1.2f -> lava.em(2.2f)
            beira < 1.2f + maxOf(0f, crosta) -> lava.em(1.5f)
            else -> lava.em(0.55f + p.luz(x, y) * 0.4f + (p.sorte(x, y) - 0.5f) * 0.4f)
        }
    }

    /** O vazio: a parede do barranco descendo e, mais embaixo, a névoa do fundo. */
    private fun abismo(x: Int, y: Int): Int {
        var k = 1
        while (k <= FACE_DO_ABISMO && em(x, y - k).let { it == ABISMO || it == NENHUM }) k++
        if (k == 1) return pedra.em(2.4f)
        val fundo = abismo.em((2f - liso((k - 14) / 26f) * 1.1f + largo(x, y) * 0.9f).coerceIn(0f, 2f))
        if (k > FACE_DO_ABISMO) return abismo.em(0.55f + largo(x, y) * 1.3f)
        val p = Texturas.BLOCOS
        val rochoso = if (p.beira(x, y) < 0.7f) 0.2f else 1.25f + p.luz(x, y) * 0.35f + (p.sorte(x, y) - 0.5f) * 0.5f
        return Cor.misturar(pedra.em(rochoso - k * 0.03f), fundo, liso((k - 3) / 20f))
    }

    // ---- As paredes -----------------------------------------------------------------------------------------

    /**
     * A parede de um lugar fechado. Com chão embaixo, a face dela, vista do sul; sem chão embaixo, o alto da parede,
     * quase preto, com um fio de luz na beira. A dos castelos tem mais de um tile de altura ([Bioma.alturaDaParede]).
     */
    private fun parede(x: Int, y: Int): Int {
        val c = x / TILE
        val l = y / TILE
        val ly = y % TILE
        // A quantos tiles está o chão, para baixo (1: logo embaixo).
        var chao = 0
        for (k in 1..b.alturaDaParede) {
            if (l + k < t.linhas && t[c, l + k] != Solo.PAREDE) {
                chao = k
                break
            }
        }
        if (chao == 0) return altoDaParede(x, y)
        val altura = b.alturaDaParede * TILE
        val hh = altura - chao * TILE + ly
        return when (b.parede) {
            Parede.ROCHA -> rochaBruta(x, y, ly)
            Parede.BLOCOS -> blocos(x, hh, altura)
            Parede.TABUAS -> tabuado(x, y, hh, altura)
            Parede.ENXAIMEL -> enxaimel(x, hh, altura)
        }
    }

    private fun altoDaParede(x: Int, y: Int): Int {
        // Perto de um chão, a quina do alto pega um pouco da luz de dentro.
        fun chao(dx: Int, dy: Int): Boolean {
            val c = floor((x + dx) / TILE.toFloat()).toInt()
            val l = floor((y + dy) / TILE.toFloat()).toInt()
            return c in 0 until t.colunas && l in 0 until t.linhas && t[c, l] != Solo.PAREDE
        }
        val perto = when {
            chao(0, -1) || chao(1, 0) || chao(-1, 0) -> 0.85f
            chao(0, -2) || chao(2, 0) || chao(-2, 0) -> 0.55f
            chao(0, -4) || chao(4, 0) || chao(-4, 0) -> 0.25f
            else -> 0f
        }
        val p = Texturas.BLOCOS
        val veio = if (p.beira(x, y) < 0.7f) 0f else 0.35f + p.luz(x, y) * 0.2f
        val cor = Cor.misturar(b.topoDaParede, b.veioDaParede, (veio + largo(x, y) * 0.5f).coerceIn(0f, 1f))
        return if (perto > 0f) Cor.misturar(cor, b.rochaEscura, perto) else cor
    }

    /** A face da rocha bruta: blocos encaixados, claros no alto e na sombra perto do chão. */
    private fun rochaBruta(x: Int, y: Int, ly: Int): Int {
        if (ly == 0) return rocha.em(3.3f)
        if (ly == 1) return rocha.em(3.8f)
        if (ly == 2) return rocha.em(2.7f)
        val p = Texturas.BLOCOS
        val beira = p.beira(x, y)
        val v = if (beira < 0.7f) 0.35f else 2.15f + (if (beira < 2f) p.luz(x, y) * 0.6f else 0.1f) + (p.sorte(x, y) - 0.5f) * 0.7f
        return rocha.em(v - ly * 0.055f - if (ly >= 14) 0.7f else 0f)
    }

    /** A face de tábuas em pé: a viga do alto, o rodapé e, nas paredes altas, uma travessa no meio. */
    private fun tabuado(x: Int, y: Int, hh: Int, altura: Int): Int {
        val px = x % 7
        val sorte = ruido(x / 7, y / 64, 53)
        val travessa = if (altura > TILE) altura * 11 / 16 else -9
        val veio = ruido(x, y / 9, 59) % 6 == 0
        return madeira.em(
            when {
                hh <= 1 || hh == travessa -> 2.9f
                hh == 2 || hh == travessa + 1 -> 1.9f
                hh == 3 || hh >= altura - 2 || hh == travessa + 2 -> 0.1f
                hh == altura - 3 -> 1.9f
                px == 6 -> 0.15f
                px == 0 -> 1.75f
                else -> 1.2f + (sorte % 100) / 230f - (if (veio) 0.3f else 0f) - hh * 0.5f / altura
            },
        )
    }

    /** A face em enxaimel: a viga do alto, os esteios de tile em tile, a travessa no meio e as escoras na diagonal. */
    private fun enxaimel(x: Int, hh: Int, altura: Int): Int {
        val px = x % TILE
        val travessa = altura * 15 / 32
        when {
            hh == 0 -> return madeira.em(3f)
            hh < 4 -> return madeira.em(if (hh == 3) 0.1f else 2f)
            hh >= altura - 2 -> return b.rochaSombra
            hh >= altura - 5 -> return madeira.em(if (hh == altura - 5) 2.9f else 1.2f)
            px == 0 -> return madeira.em(2.8f)
            px == 1 -> return madeira.em(1.9f)
            px == 2 -> return madeira.em(0.2f)
            hh == travessa -> return madeira.em(2.9f)
            hh == travessa + 1 -> return madeira.em(1.9f)
            hh == travessa + 2 -> return madeira.em(0.2f)
        }
        if (hh > travessa) {
            // As escoras alternam de lado, de um vão para o outro.
            val k = (hh - travessa - 3) * 13 / (altura - travessa - 8).coerceAtLeast(1)
            val d = (if ((x / TILE) % 2 == 0) px - 3 else TILE - 1 - px) - k
            if (d in 0..2) return madeira.em(if (d == 0) 2.8f else if (d == 1) 1.4f else 0.2f)
        }
        // O reboco: a sombra da viga em cima, as manchas do tempo, e o pé mais escuro.
        val sombra = if (hh < 6 || hh == travessa + 3 || px == 3) 1.1f else 0f
        return areia.em(2.05f - sombra + largo(x, hh) * 1.2f + medio(x, hh) * 0.6f - hh * 0.35f / altura)
    }

    /** A face de blocos: a cornija clara no alto, as fileiras de pedra e o rodapé escuro. */
    private fun blocos(x: Int, hh: Int, altura: Int): Int {
        val escuro = hh * 0.55f / altura
        val v = when {
            hh == 0 -> 3f
            hh == 1 -> 2.4f
            hh == 2 || hh == 3 -> if (x % 8 < 5) 1.5f else 0.2f
            hh == 4 -> return b.rochaSombra
            hh == altura - 3 -> 1.1f
            hh > altura - 3 -> return b.rochaSombra
            else -> {
                val fileira = (hh - 5) / 7
                val py = (hh - 5) % 7
                val desloc = if (fileira % 2 == 0) 0 else 7
                val px = (x + desloc) % 14
                val sorte = ruido((x + desloc) / 14, fileira, 54)
                when {
                    py == 6 || px == 13 -> 0.2f
                    py == 0 -> 1.75f
                    px == 0 -> 1.5f
                    py == 5 || px == 12 -> 0.85f
                    else -> 1.12f + (sorte % 100) / 260f + medio(x, hh) * 0.5f
                } - escuro
            }
        }
        return pedra.em(v)
    }

    // ---- Os enfeites ----------------------------------------------------------------------------------------

    /** O que fica espalhado pelo chão, em lugares fixos: tufos grandes, pedrinhas, flores, folhas secas, conchas. */
    private inner class Enfeites(private val x0: Int, private val y0: Int, private val x1: Int, private val y1: Int) {
        fun espalhar() {
            // Os que nascem no bloco vizinho também contam: cada bloco pinta a sua parte do mesmo desenho.
            for (gy in maxOf(0, y0 / PASSO - 2) until minOf(h / PASSO, y1 / PASSO + 1)) for (gx in maxOf(0, x0 / PASSO - 2) until minOf(w / PASSO, x1 / PASSO + 1)) {
                val r = ruido(gx, gy, 3)
                val x = gx * PASSO + r % 7
                val y = gy * PASSO + (r / 7) % 7
                val i = minOf(y, h - 1) * w + minOf(x, w - 1)
                enfeite(x, y, area[i], dist[i] / 4f, vizinho[i], (r / 100) % 1000, r / 100000)
            }
            flores()
        }

        private fun enfeite(x: Int, y: Int, solo: Byte, d: Float, outro: Byte, q: Int, r: Int) {
            when (solo) {
                GRAMA -> if (d > 3f) naRelva(x, y, q, r)
                CAMINHO -> when {
                    d < 2f -> Unit
                    q < 150 -> carimbo(x, y, solo, PEDRINHAS[r % PEDRINHAS.size])
                    q < 165 -> carimbo(x, y, solo, PEDRONA)
                    q < 230 && d < 7f && temFolhas && outro == GRAMA -> carimbo(x, y, solo, TUFO_MEDIO)
                    q < 250 && b.textura == Textura.MATA -> carimbo(x, y, solo, FOLHA_SECA)
                }
                AREIA -> when {
                    d < 3f -> Unit
                    q < 60 -> carimbo(x, y, solo, PEDRINHAS[r % PEDRINHAS.size])
                    q < 85 && outro == AGUA -> carimbo(x, y, solo, CONCHA)
                    q < 92 && outro == AGUA -> carimbo(x, y, solo, ESTRELA_DO_MAR)
                }
                QUEIMADO -> when {
                    d < 2f -> Unit
                    q < 130 -> carimbo(x, y, solo, TOCOS_QUEIMADOS)
                    q < 210 -> carimbo(x, y, solo, BRASINHA)
                    q < 260 -> carimbo(x, y, solo, PEDRINHAS[r % PEDRINHAS.size])
                }
                LAMA -> when {
                    d < 3f -> Unit
                    q < 70 -> carimbo(x, y, solo, BOLHAS)
                    q < 130 && temFolhas -> carimbo(x, y, solo, TUFO_MEDIO)
                    q < 160 -> carimbo(x, y, solo, FOLHA_SECA)
                }
                CASCALHO -> if (d > 2f && q < 140) carimbo(x, y, solo, if (q < 40) PEDRONA else PEDRINHAS[r % PEDRINHAS.size])
                ROCHA -> if (q < 90) carimbo(x, y, solo, PEDRINHAS[r % PEDRINHAS.size])
                NEVE -> if (d > 3f && q < 40) carimbo(x, y, solo, PEDRINHAS[r % PEDRINHAS.size])
                ARADA -> Unit
            }
        }

        private fun naRelva(x: Int, y: Int, q: Int, r: Int) {
            when (b.textura) {
                Textura.GRAMA, Textura.MATA -> {
                    val mata = b.textura == Textura.MATA
                    // Os tufos grandes nascem juntos, onde a mancha da grama é mais escura.
                    val fechado = largo(x, y) < -0.06f
                    when {
                        q < (if (fechado) 260 else 70) -> carimbo(x, y, GRAMA, if (mata && r % 3 == 0) SAMAMBAIA else if (r % 2 == 0) TUFO_GRANDE else TUFO_MEDIO)
                        q < 300 -> carimbo(x, y, GRAMA, TREVOS)
                        q < 330 -> carimbo(x, y, GRAMA, PEDRINHAS[r % PEDRINHAS.size])
                        q < 372 && mata -> carimbo(x, y, GRAMA, FOLHA_SECA)
                        q < 385 && mata -> carimbo(x, y, GRAMA, COGUMELO, b.petalas[r % 3])
                        q < 360 && !mata -> carimbo(x, y, GRAMA, FLORZINHA, b.petalas[1 + r % 2])
                    }
                }
                Textura.AREIA -> when {
                    q < 60 -> carimbo(x, y, GRAMA, PEDRINHAS[r % PEDRINHAS.size])
                    q < 90 -> carimbo(x, y, GRAMA, RAMO_SECO)
                    q < 100 -> carimbo(x, y, GRAMA, PEDRONA)
                }
                Textura.NEVE -> when {
                    q < 40 -> carimbo(x, y, GRAMA, PEDRINHAS[r % PEDRINHAS.size])
                    q < 80 -> carimbo(x, y, GRAMA, RAMO_SECO)
                }
                Textura.CINZA -> when {
                    q < 60 -> carimbo(x, y, GRAMA, BRASINHA)
                    q < 130 -> carimbo(x, y, GRAMA, PEDRINHAS[r % PEDRINHAS.size])
                    q < 160 -> carimbo(x, y, GRAMA, RAMO_SECO)
                }
                Textura.NUVEM -> Unit
            }
        }

        /** Os canteiros dos tiles de flores: cada mancha com a sua cor e o seu tipo. */
        private fun flores() {
            for (l in maxOf(0, y0 / TILE - 1)..minOf(t.linhas - 1, y1 / TILE)) for (c in maxOf(0, x0 / TILE - 1)..minOf(t.colunas - 1, x1 / TILE)) {
                if (t[c, l] != Solo.FLORES) continue
                for (k in 0 until 4) {
                    val r = ruido(c, l, 20 + k)
                    if (r % 8 == 0) continue
                    val x = c * TILE + (k % 2) * 8 + (r / 8) % 4
                    val y = l * TILE + (k / 2) * 8 + (r / 32) % 4 - 1
                    val mancha = Texturas.LARGO[x * 2, y * 2]
                    val cor = b.petalas[if (r / 500 % 6 == 0) r / 3000 % 3 else if (mancha < 0.44f) 0 else if (mancha < 0.56f) 1 else 2]
                    carimbo(x, y, GRAMA, FLORES_[(Texturas.MEDIO[x, y] * 2.99f).toInt().coerceIn(0, 2)], cor)
                }
            }
        }

        /** Carimba o [desenho] com o canto em ([x], [y]), só por cima do próprio [solo]. */
        private fun carimbo(x: Int, y: Int, solo: Byte, desenho: List<String>, petala: Int = 0) {
            for ((dy, linha) in desenho.withIndex()) for (dx in linha.indices) {
                val c = linha[dx]
                if (c == '.' || x + dx < x0 || x + dx >= x1 || y + dy < y0 || y + dy >= y1 || em(x + dx, y + dy) != solo) continue
                val i = (y + dy) * w + x + dx
                if (dist[i] < 4) continue
                img.pixels[i] = cor(c, img.pixels[i], petala)
            }
        }

        private fun cor(c: Char, fundo: Int, petala: Int): Int = when (c) {
            'A' -> grama.em(3.5f)
            'B' -> grama.em(2.9f)
            'C' -> grama.em(1.8f)
            'D' -> grama.em(1.1f)
            'p' -> petala
            'P' -> Cor.misturar(petala, Paleta.BRANCO, 0.5f)
            'q' -> Cor.misturar(petala, b.grama[0], 0.38f)
            'm' -> if (petala == b.petalas[2]) b.petalas[1] else b.petalas[2]
            's' -> pedra.em(3f)
            't' -> pedra.em(2.3f)
            'u' -> pedra.em(1.5f)
            'v' -> pedra.em(0.6f)
            'f' -> Cor.misturar(b.terra[2], b.petalas[2], 0.35f)
            'g' -> terra.em(1.2f)
            'k' -> carvao.em(0f)
            'n' -> carvao.em(3f)
            'o' -> lava.em(2.6f)
            'r' -> lava.em(1.2f)
            'z' -> agua.em(3.6f)
            'c' -> CONCHA_ROSA
            'e' -> ESTRELA_LARANJA
            else -> Cor.misturar(fundo, Paleta.PRETO, 0.22f)
        }
    }

    internal companion object {
        private fun de(s: Solo) = s.ordinal.toByte()

        private val GRAMA = de(Solo.GRAMA)
        private val CAMINHO = de(Solo.CAMINHO)
        private val TRIGO = de(Solo.TRIGO)
        private val AGUA = de(Solo.AGUA)
        private val ARADA = de(Solo.ARADA)
        private val CALCADA = de(Solo.CALCADA)
        private val QUEIMADO = de(Solo.QUEIMADO)
        private val CASCALHO = de(Solo.CASCALHO)
        private val ROCHA = de(Solo.ROCHA)
        private val PAREDE = de(Solo.PAREDE)
        private val NEVE = de(Solo.NEVE)
        private val AREIA = de(Solo.AREIA)
        private val LAMA = de(Solo.LAMA)
        private val MADEIRA = de(Solo.MADEIRA)
        private val LADRILHO = de(Solo.LADRILHO)
        private val TAPETE = de(Solo.TAPETE)
        private val GELO = de(Solo.GELO)
        private val LAVA = de(Solo.LAVA)
        private val ABISMO = de(Solo.ABISMO)

        /** A parede de terra na margem de cima da água. */
        private const val BARRANCO: Byte = 100
        private const val NENHUM: Byte = -1

        private const val LONGE: Byte = 124

        /** Até 3,5 pixels da beira, em quartos de pixel. */
        private const val PERTO = 14

        /** Quantos pixels, no total, o ruído pode empurrar uma beira. */
        private const val RECORTE = 9f

        /** A altura dos talos na frente do trigal. */
        private const val TALOS = 6
        private const val FACE_DO_ABISMO = 30

        /** De quantos em quantos pixels pode haver um enfeite. */
        private const val PASSO = 11

        private val NEVE_NO_ESCURO = Escala(listOf(Cor.rgb(0x7C94BC), Cor.rgb(0xA8BCD8), Cor.rgb(0xCCDCEC), Cor.rgb(0xE8F0F8), Cor.rgb(0xFFFFFF)))
        private val GELO_CLARO = Escala(listOf(Cor.rgb(0x6CA8D4), Cor.rgb(0x90C4E4), Cor.rgb(0xB8DEF2), Cor.rgb(0xEAF8FF)))
        private val CROSTA = Cor.rgb(0x1C1012)
        private val CONCHA_ROSA = Cor.rgb(0xF8D8D0)
        private val ESTRELA_LARANJA = Cor.rgb(0xF08858)

        private val TUFO_GRANDE = listOf("...A....", ".A.B..A.", ".BAB.AB.", "ACBABCBA", ".BCCBCCB", "..DCDCDx", "..xxxxx.")
        private val TUFO_MEDIO = listOf("..A..", "A.B.A", "BABAB", ".CBC.", ".xxx.")
        private val SAMAMBAIA = listOf("B..A..B", ".B.B.B.", "CBCBCBC", ".CBCBC.", "..CDC..", "..xxx..")
        private val TREVOS = listOf(".B..B.", "BCBBCB", ".C.BC.", "..BCCx", "...x..")
        private val PEDRINHAS = listOf(
            listOf(".st.", "stuu", "uuvv", ".xx."),
            listOf("ss.", "tuv", ".xx"),
            listOf(".sst.", "sttuu", "uuuvv", ".xxx."),
            listOf("st.", "uvx"),
        )
        private val PEDRONA = listOf("..sst..", ".sttuu.", "sttuuuv", "tuuuuvv", "uuvvvvx", ".xxxxx.")
        private val FOLHA_SECA = listOf(".ff", "fg.")
        private val COGUMELO = listOf(".Pp.", "Pppq", ".ss.", ".xx.")
        private val FLORZINHA = listOf(".p.", "pmp", ".q.", ".Dx")
        private val FLORES_ = listOf(
            listOf(".PP.", "PmmP", "pmmp", ".pp.", ".D..", "CD.x"),
            listOf("P.P", "ppp", "qpq", ".D.", "CDC", ".x."),
            listOf(".P..", "PmP.", ".pDP", ".DpmP", "CD.p.", ".xDx."),
        )
        private val CONCHA = listOf(".cc.", "cscs", ".cc.", ".xx.")
        private val ESTRELA_DO_MAR = listOf("..e..", "eeeee", ".eee.", "e.x.e")
        private val TOCOS_QUEIMADOS = listOf("k..k.", "k.k.k", ".kkk.", ".nxn.")
        private val BRASINHA = listOf(".r.", "ror", "kr.")
        private val BOLHAS = listOf(".zz..", "z..z.", ".zz.z", "....z")
        private val RAMO_SECO = listOf("g..g.", ".g.g.", "g.gg.", ".gg..", "..gx.")
    }
}

/** As pedras da calçada, em fileiras de [ALTURA] pixels, cada pedra com a sua largura. O padrão se repete a cada 128×96. */
internal object Calcamento {
    const val ALTURA = 6
    private const val LARGURA = 128
    private const val FILEIRAS = 16

    /** Uma pedra da calçada: a fileira dela e onde ela começa. */
    class Pedra(val fileira: Int, val numero: Int, private val comeco: Int, val largura: Int) {
        fun dentroX(x: Int): Int = (x - comeco).mod(LARGURA)
        fun dentroY(y: Int): Int = y % ALTURA

        /** O meio da pedra, no mapa, a partir de um ponto ([x], [y]) dela. */
        fun meioX(x: Int): Float = x - dentroX(x) + (largura - 1) / 2f
        fun meioY(y: Int): Float = y - dentroY(y) + (ALTURA - 1) / 2f
    }

    private val pedras: Array<Pedra> = run {
        val todas = arrayOfNulls<Pedra>(LARGURA * FILEIRAS)
        for (f in 0 until FILEIRAS) {
            val inicio = ruido(f, 7, 113) % LARGURA
            var x = 0
            var n = 0
            while (x < LARGURA) {
                val sobra = LARGURA - x
                var largura = 6 + ruido(f, n, 127) % 5
                // A última pedra fecha a volta sem sobrar um caco.
                if (sobra - largura < 6) largura = sobra
                val p = Pedra(f, n++, (inicio + x) % LARGURA, largura)
                for (k in 0 until largura) todas[f * LARGURA + (inicio + x + k) % LARGURA] = p
                x += largura
            }
        }
        Array(todas.size) { todas[it]!! }
    }

    fun em(x: Int, y: Int): Pedra = pedras[(y / ALTURA % FILEIRAS) * LARGURA + x % LARGURA]
}
