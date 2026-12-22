package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import kotlin.math.min
import kotlin.math.sqrt

const val TILE = 16

/** Tipos de chão do mapa. Cada um tem um caractere nos mapas em texto. */
enum class Solo(val simbolo: Char) {
    GRAMA(','),
    FLORES('\''),
    CAMINHO('='),
    TRIGO('w'),
    AGUA('~'),

    /** Terra arada, em sulcos: as hortas e a roça da fazenda. */
    ARADA('a'),

    /** As pedras da praça de Vila Aurora. Para os passos, vale como caminho. */
    CALCADA('#'),

    /** Os campos que queimaram na noite do ataque: carvão, cinza e alguma brasa. */
    QUEIMADO('x'),

    /** O cascalho da pedreira. */
    CASCALHO('r'),

    /** O chão de pedra das cavernas: escuro, com rachaduras e pedrinhas. */
    ROCHA('o'),

    /** A parede da caverna: rocha maciça. Ninguém passa e nenhum tiro atravessa. */
    PAREDE('%'),
    ;

    companion object {
        fun de(c: Char) = entries.firstOrNull { it.simbolo == c } ?: error("Solo desconhecido: '$c'")
    }
}

/**
 * Chão de um mapa em tiles de 16×16. As texturas são geradas por código, com
 * bordas arredondadas entre os tipos de solo.
 */
class Terreno(
    val colunas: Int,
    val linhas: Int,
    private val solos: Array<Solo>,
    /** O chão de fundo, que aparece nos cantos arredondados: a grama lá fora, a pedra nas cavernas. */
    val base: Solo = Solo.GRAMA,
) {

    operator fun get(c: Int, l: Int): Solo =
        solos[l.coerceIn(0, linhas - 1) * colunas + c.coerceIn(0, colunas - 1)]

    /**
     * Grama e flores contam como o mesmo terreno para efeito de bordas; o caminho e a calçada também (a
     * calçada emenda reta no caminho, sem a grama no meio).
     */
    private fun mesmaArea(a: Solo, b: Solo) = a == b || (a.grupo == b.grupo && a.grupo != 0)

    private val Solo.grupo: Int get() = when (this) {
        Solo.GRAMA, Solo.FLORES -> 1
        Solo.CAMINHO, Solo.CALCADA -> 2
        else -> 0
    }

    /**
     * Distância (em pixels) do ponto (lx, ly) dentro do tile (c, l) até a borda da
     * área do mesmo solo. Fica negativa nos cantos arredondados, que são de fora.
     */
    private fun distanciaDaBorda(c: Int, l: Int, lx: Int, ly: Int, raio: Float): Float {
        val s = this[c, l]
        fun outro(dc: Int, dl: Int) = !mesmaArea(this[c + dc, l + dl], s)
        val px = lx + 0.5f
        val py = ly + 0.5f
        val n = outro(0, -1)
        val sul = outro(0, 1)
        val o = outro(-1, 0)
        val l2 = outro(1, 0)
        var d = Float.MAX_VALUE
        if (n) d = min(d, py)
        if (sul) d = min(d, TILE - py)
        if (o) d = min(d, px)
        if (l2) d = min(d, TILE - px)

        // Cantos convexos: arredonda com um círculo de raio [raio].
        fun canto(ativo: Boolean, cx: Float, cy: Float) {
            if (!ativo) return
            val ddx = px - cx
            val ddy = py - cy
            val dentroDoQuadrante = (cx < TILE / 2 && px < cx || cx > TILE / 2 && px > cx) &&
                (cy < TILE / 2 && py < cy || cy > TILE / 2 && py > cy)
            if (dentroDoQuadrante) d = min(d, raio - sqrt(ddx * ddx + ddy * ddy))
        }
        canto(n && o, raio, raio)
        canto(n && l2, TILE - raio, raio)
        canto(sul && o, raio, TILE - raio)
        canto(sul && l2, TILE - raio, TILE - raio)

        // Cantos côncavos: o vizinho diagonal é de outro solo.
        fun diagonal(dc: Int, dl: Int, cx: Float, cy: Float) {
            if (!outro(dc, 0) && !outro(0, dl) && outro(dc, dl)) {
                val ddx = px - cx
                val ddy = py - cy
                d = min(d, sqrt(ddx * ddx + ddy * ddy))
            }
        }
        diagonal(-1, -1, 0f, 0f)
        diagonal(1, -1, TILE.toFloat(), 0f)
        diagonal(-1, 1, 0f, TILE.toFloat())
        diagonal(1, 1, TILE.toFloat(), TILE.toFloat())
        return d
    }

    /** Desenha o chão inteiro numa imagem de colunas×16 por linhas×16 pixels. */
    fun desenhar(): Imagem {
        val img = Imagem(colunas * TILE, linhas * TILE)
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                for (ly in 0 until TILE) {
                    for (lx in 0 until TILE) {
                        val x = c * TILE + lx
                        val y = l * TILE + ly
                        img[x, y] = corDoPixel(c, l, lx, ly, x, y)
                    }
                }
            }
        }
        decorarGrama(img)
        return img
    }

    private fun corDoPixel(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        val solo = this[c, l]
        return when (solo) {
            Solo.GRAMA, Solo.FLORES -> Paleta.GRAMA2
            Solo.CAMINHO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    d < 1f -> Paleta.TERRA1
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) Paleta.TERRA1 else Paleta.TERRA2
                    else -> {
                        val r = ruido(x, y, 11) % 100
                        when {
                            r < 4 -> Paleta.TERRA3
                            r < 6 -> Paleta.TERRA1
                            else -> Paleta.TERRA2
                        }
                    }
                }
            }
            Solo.AGUA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    d < 1f -> margem()
                    d < 2f -> Paleta.TERRA2
                    d < 3f -> Paleta.AGUA4
                    d < 5f -> if (limiarBayer(x, y) < (5f - d) / 2.5f) Paleta.AGUA3 else Paleta.AGUA2
                    else -> {
                        // Reflexos curtos na horizontal, em posições fixas.
                        val faixa = (y / 3 + ruido(x / 5, y / 3, 7) % 3)
                        val brilho = ruido(x / 4, y, 5) % 23 == 0 && faixa % 2 == 0
                        val fundo = d > 9f && limiarBayer(x, y) < ((d - 9f) / 6f).coerceAtMost(0.5f)
                        when {
                            brilho -> Paleta.AGUA3
                            fundo -> Paleta.AGUA1
                            else -> Paleta.AGUA2
                        }
                    }
                }
            }
            Solo.TRIGO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 2f)
                if (d < 0f) return fundo(c, l, ly, x, y)
                if (d < 1f) return Paleta.TRIGO0
                // Fileiras de espigas: cabeças claras em cima, hastes embaixo.
                val faixa = y / 5
                val desloc = if (faixa % 2 == 0) 0 else 2
                val col = (x + desloc) % 4
                val linha = y % 5
                when {
                    linha <= 1 -> when (col) {
                        1 -> Paleta.TRIGO3
                        0, 2 -> Paleta.TRIGO2
                        else -> Paleta.TRIGO1
                    }
                    col == 1 -> Paleta.TRIGO2
                    col == 3 -> Paleta.TRIGO0
                    else -> Paleta.TRIGO1
                }
            }
            Solo.ARADA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 3f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    d < 1f -> margem()
                    else -> {
                        // Sulcos na horizontal: a crista clara em cima, o fundo escuro embaixo e, na
                        // crista, um broto aqui e ali.
                        val sulco = y % 4
                        val broto = sulco == 0 && x % 4 == 1 && ruido(x / 4, y / 4, 13) % 5 == 0
                        when {
                            broto -> Paleta.GRAMA3
                            sulco == 0 -> Paleta.TERRA3
                            sulco == 1 -> Paleta.TERRA2
                            sulco == 2 -> if (ruido(x, y, 14) % 7 == 0) Paleta.TERRA2 else Paleta.TERRA1
                            else -> Paleta.TERRA0
                        }
                    }
                }
            }
            Solo.CALCADA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 3f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    d < 1f -> Paleta.TERRA1
                    else -> {
                        // Pedras de 5×3 em fileiras desencontradas, com o rejunte escuro, a luz em cima
                        // e, numa pedra ou outra, um tom diferente.
                        val fileira = y / 4
                        val desloc = if (fileira % 2 == 0) 0 else 3
                        val px = (x + desloc) % 6
                        val py = y % 4
                        val tom = ruido((x + desloc) / 6, fileira, 15) % 5
                        when {
                            px == 5 || py == 3 -> PEDRA_REJUNTE
                            py == 0 && px < 4 -> if (tom == 0) Paleta.PEDRA2 else Paleta.PEDRA3
                            tom == 0 -> Paleta.PEDRA1
                            tom == 1 -> PEDRA_MORNA
                            else -> Paleta.PEDRA2
                        }
                    }
                }
            }
            Solo.QUEIMADO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    // A grama em volta ficou amarela e seca antes de queimar (na caverna, a pedra escurece).
                    d < 1.5f && base == Solo.ROCHA -> if (limiarBayer(x, y) < 0.5f) ROCHA_ESCURA else CARVAO_CLARO
                    d < 1.5f -> if (limiarBayer(x, y) < 0.5f) Paleta.TRIGO0 else Paleta.GRAMA1
                    d < 3f -> if (limiarBayer(x, y) < (3f - d) / 1.5f) Paleta.TERRA0 else CARVAO
                    else -> {
                        val r = ruido(x, y, 16) % 100
                        when {
                            r < 4 -> CINZA
                            r < 6 -> Paleta.TERRA1
                            r < 30 -> CARVAO_CLARO
                            else -> CARVAO
                        }
                    }
                }
            }
            Solo.ROCHA -> rocha(c, l, ly, x, y)
            Solo.PAREDE -> parede(c, l, ly, x, y)
            Solo.CASCALHO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> fundo(c, l, ly, x, y)
                    d < 1f -> margem()
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) Paleta.TERRA1 else CASCALHO_ESCURO
                    else -> {
                        val r = ruido(x, y, 18) % 100
                        when {
                            r < 5 -> Paleta.PEDRA3
                            r < 12 -> Paleta.PEDRA0
                            r < 40 -> CASCALHO_ESCURO
                            else -> CASCALHO_CLARO
                        }
                    }
                }
            }
        }
    }

    /** O chão de fundo num pixel: a grama do vale ou a pedra da caverna. */
    private fun fundo(c: Int, l: Int, ly: Int, x: Int, y: Int): Int = if (base == Solo.ROCHA) rocha(c, l, ly, x, y) else Paleta.GRAMA2

    /** A margem entre uma área e o chão de fundo. */
    private fun margem(): Int = if (base == Solo.ROCHA) ROCHA_ESCURA else Paleta.GRAMA0

    /**
     * O chão da caverna: pedra escura com pedrinhas claras e rachaduras curtas. Embaixo de uma parede, a
     * sombra dela cai nos primeiros pixels.
     */
    private fun rocha(c: Int, l: Int, ly: Int, x: Int, y: Int): Int {
        if (l > 0 && this[c, l - 1] == Solo.PAREDE && ly < 3) {
            return if (ly == 0 || limiarBayer(x, y) < 0.5f) ROCHA_SOMBRA else ROCHA_ESCURA
        }
        val r = ruido(x, y, 21) % 100
        val racha = ruido(x / 5, y / 5, 22) % 7 == 0 && (x - y).mod(5) == 0
        return when {
            racha -> ROCHA_SOMBRA
            r < 3 -> Paleta.PEDRA2
            r < 10 -> ROCHA_CLARA
            r < 16 -> ROCHA_ESCURA
            else -> ROCHA_MEIO
        }
    }

    /**
     * A parede da caverna. Com chão embaixo, a face da rocha, vista do sul: a beira clara em cima, as
     * camadas de pedra e o pé escuro. Sem chão embaixo, o alto da rocha, quase preto.
     */
    private fun parede(c: Int, l: Int, ly: Int, x: Int, y: Int): Int {
        val face = l + 1 < linhas && this[c, l + 1] != Solo.PAREDE
        if (!face) {
            // Rente a um chão de cima, a beira do alto fica mais clara.
            if (l > 0 && this[c, l - 1] != Solo.PAREDE && ly < 2) return ROCHA_ESCURA
            return if (ruido(x, y, 23) % 100 < 4) PAREDE_VEIO else PAREDE_TOPO
        }
        return when {
            ly == 0 -> ROCHA_CLARA
            ly == 1 -> Paleta.PEDRA2
            ly >= 14 -> ROCHA_SOMBRA
            ly == 13 -> if (limiarBayer(x, y) < 0.5f) ROCHA_SOMBRA else ROCHA_ESCURA
            else -> {
                val camada = (y + ruido(x / 5, l, 24) % 3) / 3
                when {
                    ruido(x, y, 25) % 100 < 5 -> ROCHA_SOMBRA
                    camada % 3 == 0 -> ROCHA_MEIO
                    camada % 3 == 1 -> ROCHA_CLARA
                    else -> ROCHA_ESCURA
                }
            }
        }
    }

    /** Tufos de capim e flores sobre a grama, em posições fixas. */
    private fun decorarGrama(img: Imagem) {
        fun ehGrama(x: Int, y: Int): Boolean {
            if (!img.dentro(x, y)) return false
            val s = this[x / TILE, y / TILE]
            return (s == Solo.GRAMA || s == Solo.FLORES) && img[x, y] == Paleta.GRAMA2
        }
        fun pintar(x: Int, y: Int, cor: Int) {
            if (ehGrama(x, y)) img[x, y] = cor
        }
        for (y in 0 until img.altura) {
            for (x in 0 until img.largura) {
                if (!ehGrama(x, y)) continue
                val r = ruido(x, y, 3) % 1000
                when {
                    // Tufo claro em forma de "v" invertido, com sombra embaixo.
                    r < 9 -> {
                        pintar(x, y, Paleta.GRAMA3)
                        pintar(x - 1, y + 1, Paleta.GRAMA3)
                        pintar(x + 1, y + 1, Paleta.GRAMA3)
                        pintar(x, y + 1, Paleta.GRAMA1)
                    }
                    // Tufo escuro em "v".
                    r < 16 -> {
                        pintar(x, y, Paleta.GRAMA1)
                        pintar(x + 2, y, Paleta.GRAMA1)
                        pintar(x + 1, y + 1, Paleta.GRAMA1)
                    }
                    r < 19 -> pintar(x, y, Paleta.GRAMA4)
                }
            }
        }
        // Flores: algumas por tile, só nos tiles de flores.
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                if (this[c, l] != Solo.FLORES) continue
                for (k in 0 until 4) {
                    val fx = c * TILE + 2 + ruido(c, l, 20 + k) % 12
                    val fy = l * TILE + 2 + ruido(c, l, 40 + k) % 12
                    val petala = when (ruido(c, l, 60 + k) % 3) {
                        0 -> Paleta.FLOR_VERMELHA
                        1 -> Paleta.FLOR_BRANCA
                        else -> Paleta.FLOR_AMARELA
                    }
                    pintar(fx, fy - 1, petala)
                    pintar(fx - 1, fy, petala)
                    pintar(fx + 1, fy, petala)
                    pintar(fx, fy + 1, Paleta.GRAMA1)
                    if (ehGrama(fx, fy)) img[fx, fy] = if (petala == Paleta.FLOR_AMARELA) Paleta.FLOR_BRANCA else Paleta.FLOR_AMARELA
                }
            }
        }
    }

    companion object {
        private val PEDRA_REJUNTE = Cor.misturar(Paleta.PEDRA0, Paleta.TERRA0, 0.4f)
        private val PEDRA_MORNA = Cor.misturar(Paleta.PEDRA2, Paleta.TERRA3, 0.35f)
        private val CARVAO = Cor.misturar(Paleta.TERRA0, Paleta.PRETO, 0.55f)
        private val CARVAO_CLARO = Cor.misturar(Paleta.TERRA0, Paleta.PEDRA0, 0.5f)
        private val CINZA = Cor.misturar(Paleta.PEDRA1, Paleta.PEDRA2, 0.5f)
        private val CASCALHO_CLARO = Cor.misturar(Paleta.PEDRA2, Paleta.TERRA2, 0.45f)
        private val CASCALHO_ESCURO = Cor.misturar(Paleta.PEDRA1, Paleta.TERRA1, 0.45f)
        private val ROCHA_MEIO = Cor.misturar(Paleta.PEDRA1, Paleta.TERRA0, 0.45f)
        private val ROCHA_CLARA = Cor.misturar(Paleta.PEDRA2, Paleta.TERRA1, 0.4f)
        private val ROCHA_ESCURA = Cor.misturar(Paleta.PEDRA0, Paleta.TERRA0, 0.5f)
        private val ROCHA_SOMBRA = Cor.misturar(Paleta.PEDRA0, Paleta.PRETO, 0.5f)
        /** O topo das paredes da caverna, quase preto: também a rocha maciça fora do mapa. */
        internal val PAREDE_TOPO = Cor.misturar(Paleta.PEDRA0, Paleta.PRETO, 0.72f)
        private val PAREDE_VEIO = Cor.misturar(Paleta.PEDRA0, Paleta.PRETO, 0.45f)

        /** O chão de um mapa escrito com os símbolos de [Solo], uma linha de texto por linha de tiles. */
        fun de(mapa: String, base: Solo = Solo.GRAMA): Terreno {
            val linhas = mapa.trimIndent().lines().filter { it.isNotBlank() }
            val colunas = linhas.first().length
            require(linhas.all { it.length == colunas }) { "Todas as linhas do mapa precisam ter $colunas colunas" }
            return Terreno(colunas, linhas.size, Array(colunas * linhas.size) { Solo.de(linhas[it / colunas][it % colunas]) }, base)
        }
    }
}
