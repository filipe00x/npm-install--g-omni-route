package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.arte.contornarColorido
import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.arte.ruidoF
import io.github.filipe00x.rpg.arte.tomDaRampa
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.abs

/** A gema do tier, para as placas e etiquetas: um losango facetado nas cores da pedra do tier. */
internal object Gema {
    private val PEQUENA = listOf(
        "..k..",
        ".k3k.",
        "k332k",
        ".k1k.",
        "..k..",
    )
    private val GRANDE = listOf(
        "...k...",
        "..k3k..",
        ".k332k.",
        "k33221k",
        ".k221k.",
        "..k1k..",
        "...k...",
    )

    fun desenhar(p: Pincel, x: Int, y: Int, tier: Tier, grande: Boolean = false) {
        val desenho = if (grande) GRANDE else PEQUENA
        val r = tier.rampa
        for ((yy, linha) in desenho.withIndex()) {
            for ((xx, c) in linha.withIndex()) {
                val cor = when (c) {
                    'k' -> Cor.misturar(Cor.rgb(r[0]), Paleta.PRETO, 0.45f)
                    '1' -> Cor.rgb(r[1])
                    '2' -> Cor.rgb(r[2])
                    '3' -> Cor.rgb(r[3])
                    else -> continue
                }
                p.ponto(x + xx, y + yy, cor)
            }
        }
        // Nos tiers 7 e 8, a gema brilha: uma estrelinha no canto de cima.
        if (tier.brilha) {
            val bx = x + desenho[0].length - 2
            val by = y
            p.ponto(bx, by, Paleta.BRANCO)
            p.ponto(bx - 1, by, Cor.rgb(r[3]))
            p.ponto(bx + 1, by, Cor.rgb(r[3]))
            p.ponto(bx, by - 1, Cor.rgb(r[3]))
            p.ponto(bx, by + 1, Cor.rgb(r[3]))
        }
    }
}

/**
 * Quem vende em cada cidade (nomes são sugestões). Cada vendedor é montado como o herói grande,
 * no mesmo tamanho dele, com roupas da terra dele: a curtidora do Bosque usa o gibão do
 * Rastreador; a capitã do porto, o tricórnio do Corsário; o mercador do deserto, o turbante do
 * Nômade.
 */
internal object Vendedores {
    fun aparencia(r: Regiao): Pair<Aparencia, Equipamento> {
        fun v(c: Conjunto) = Vestido(c)
        return when (r) {
            Regiao.VALE_DO_TRIGO -> Aparencia("Tetsu", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR) to Equipamento()
            Regiao.BOSQUE_DOS_SUSSURROS -> Aparencia("Hisa", TomDePele.CLARA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.TRANCA) to
                Equipamento(peito = v(Conjunto.RASTREADOR))
            Regiao.ESTRADA_REAL -> Aparencia("Bizen", TomDePele.ROSADA, CorDoCabelo.GRISALHO, penteado = Penteado.CHANEL) to
                Equipamento(peito = v(Conjunto.CAVALEIRO))
            Regiao.LAGOS_DE_NEVOA -> Aparencia("Tsumugi", TomDePele.DOURADA, CorDoCabelo.PRETO, genero = Genero.HEROINA, penteado = Penteado.COQUE) to
                Equipamento(peito = v(Conjunto.VIAJANTE))
            Regiao.MONTES_DE_FERRO -> Aparencia("Brom", TomDePele.BRONZE, CorDoCabelo.RUIVO) to
                Equipamento(peito = v(Conjunto.VANGUARDA))
            Regiao.COSTA_DAS_GAIVOTAS -> Aparencia("Isana", TomDePele.MORENA, CorDoCabelo.PRETO, genero = Genero.HEROINA, penteado = Penteado.LONGO) to
                Equipamento(cabeca = v(Conjunto.CORSARIO), peito = v(Conjunto.CORSARIO))
            Regiao.DESERTO_DE_AMBAR -> Aparencia("Zahir", TomDePele.ESCURA, CorDoCabelo.PRETO) to
                Equipamento(cabeca = v(Conjunto.NOMADE), peito = v(Conjunto.NOMADE))
            Regiao.TUNDRA_DE_CRISTAL -> Aparencia("Shimo", TomDePele.CLARA, CorDoCabelo.LOIRO, genero = Genero.HEROINA, penteado = Penteado.TRANCA) to
                Equipamento(peito = v(Conjunto.LOBO))
            Regiao.RUINAS_DE_AELORIA -> Aparencia("Elarin", TomDePele.CLARA, CorDoCabelo.GRISALHO, penteado = Penteado.LONGO) to
                Equipamento(peito = v(Conjunto.ARQUIMAGO))
            Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE, Regiao.REINO_DOS_MORTOS, Regiao.ALTAR_DOS_CEUS -> Aparencia("Ittetsu", TomDePele.ESCURA, CorDoCabelo.GRISALHO) to
                Equipamento(peito = v(Conjunto.OBSIDIANA))
        }
    }

    private val grandes = HashMap<Regiao, Sprite>()

    /** O vendedor no tamanho do herói grande (virado para a esquerda, como ele). */
    fun grande(r: Regiao): Sprite = grandes.getOrPut(r) {
        val (a, eq) = aparencia(r)
        Heroi.grande(a, eq)
    }

    /** O vendedor no tamanho do herói do mapa. */
    fun noMapa(r: Regiao): Sprite {
        val (a, eq) = aparencia(r)
        return Heroi.noMapa(a, eq)
    }
}

/**
 * As cores do interior de uma loja. Cada cidade tem as suas: reboco claro e piso de tábuas nas
 * vilas, blocos de pedra na capital e nas minas, arenito no deserto, pedra élfica nas ruínas e
 * basalto com o céu em brasa nas Terras de Cinza. Cada rampa vai do tom mais escuro ao mais claro.
 */
internal class TemaDaLoja(
    val parede: IntArray,
    val paredeDePedra: Boolean,
    val madeira: IntArray,
    val piso: IntArray,
    val pisoDeTabuas: Boolean,
    /** O tapete, as flâmulas e o pano do balcão. */
    val tecido: IntArray,
    /** O que se vê pela janela, de cima para baixo. */
    val ceu: List<Int>,
    val nuvem: Boolean,
) {
    companion object {
        private val CREME = intArrayOf(Paleta.PAREDE0, Paleta.PAREDE1, Paleta.PAREDE2, Paleta.PAREDE3)
        private val PEDRA = intArrayOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)
        private val ARENITO = intArrayOf(Paleta.TERRA0, Paleta.TERRA1, Paleta.TERRA2, Paleta.TERRA3)
        private val BASALTO = intArrayOf(Paleta.CONTORNO, Paleta.PEDRA0, Cor.misturar(Paleta.PEDRA0, Paleta.PEDRA1, 0.5f), Paleta.PEDRA1)
        private val ELFICA = intArrayOf(Paleta.VESTE0, Paleta.VESTE1, Paleta.VESTE2, Paleta.VESTE3)
        private val MADEIRA = intArrayOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3)
        private val MADEIRA_ESCURA = intArrayOf(
            Cor.misturar(Paleta.MADEIRA0, Paleta.CONTORNO, 0.5f), Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2,
        )
        private val VERMELHO = intArrayOf(Paleta.TELHA0, Paleta.TELHA1, Paleta.TELHA2, Paleta.TELHA3)
        private val VERDE = intArrayOf(Paleta.FOLHA0, Paleta.FOLHA1, Paleta.FOLHA2, Paleta.FOLHA3)
        private val AZUL = intArrayOf(Paleta.TUNICA0, Paleta.TUNICA1, Paleta.TUNICA2, Paleta.TUNICA3)
        private val CELESTE = intArrayOf(Paleta.AGUA0, Paleta.AGUA1, Paleta.AGUA2, Paleta.AGUA3)
        private val ROXO = intArrayOf(Paleta.ROXO0, Paleta.ROXO1, Paleta.ROXO2, Paleta.ROXO3)
        private val CARMIM = intArrayOf(Paleta.DEMONIO0, Paleta.DEMONIO1, Paleta.DEMONIO2, Paleta.DEMONIO3)
        private val DIA = listOf(Paleta.CEU0, Paleta.CEU1, Paleta.CEU2)
        private val NEVOA = listOf(Paleta.CEU1, Paleta.CEU2, Paleta.NUVEM)
        private val SOL_QUENTE = listOf(Paleta.CEU1, Paleta.CEU2, Paleta.OURO3)
        private val BRASA = listOf(Paleta.TELHA1, Paleta.TELHA3, Paleta.OURO2)

        fun da(r: Regiao): TemaDaLoja = when (r) {
            Regiao.VALE_DO_TRIGO -> TemaDaLoja(CREME, false, MADEIRA, MADEIRA, true, VERMELHO, DIA, true)
            Regiao.BOSQUE_DOS_SUSSURROS -> TemaDaLoja(CREME, false, MADEIRA_ESCURA, MADEIRA, true, VERDE, DIA, true)
            Regiao.ESTRADA_REAL -> TemaDaLoja(PEDRA, true, MADEIRA, CREME, false, AZUL, DIA, true)
            Regiao.LAGOS_DE_NEVOA -> TemaDaLoja(CREME, false, MADEIRA, PEDRA, false, CELESTE, NEVOA, false)
            Regiao.MONTES_DE_FERRO -> TemaDaLoja(PEDRA, true, MADEIRA_ESCURA, ARENITO, false, VERMELHO, BRASA, false)
            Regiao.COSTA_DAS_GAIVOTAS -> TemaDaLoja(CREME, false, MADEIRA, MADEIRA, true, AZUL, DIA, true)
            Regiao.DESERTO_DE_AMBAR -> TemaDaLoja(ARENITO, false, MADEIRA, CREME, false, CARMIM, SOL_QUENTE, false)
            Regiao.TUNDRA_DE_CRISTAL -> TemaDaLoja(ELFICA, false, MADEIRA_ESCURA, MADEIRA, true, CELESTE, NEVOA, true)
            Regiao.RUINAS_DE_AELORIA -> TemaDaLoja(ELFICA, true, MADEIRA, PEDRA, false, ROXO, DIA, true)
            Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE, Regiao.REINO_DOS_MORTOS, Regiao.ALTAR_DOS_CEUS ->
                TemaDaLoja(BASALTO, true, MADEIRA_ESCURA, PEDRA, false, VERMELHO, BRASA, false)
        }
    }
}

/**
 * O interior da loja, no estilo das casas do mapa: reboco (ou pedra) com a viga do teto, lambri de
 * tábuas, uma janela em arco com a luz entrando, uma prateleira com elmos, um suporte com armas de
 * verdade, o piso, o tapete onde o herói prova a peça e o balcão com o vendedor atrás. O vendedor,
 * os elmos e as armas estão no mesmo tamanho do herói grande; elmos e armas levam a gema do tier da
 * cidade. As cores mudam de cidade para cidade ([TemaDaLoja]).
 */
internal object Interior {
    /** Onde ficou o vendedor: o centro e o alto da cabeça, para a etiqueta com o nome. */
    class Lugar(val vendedorX: Int, val vendedorTopo: Int)

    /** Os tipos que ficam bem pendurados na parede: compridos e finos. */
    private val TIPOS_DA_PAREDE = listOf(TipoDeArma.ESPADA, TipoDeArma.MACHADO, TipoDeArma.ARCO, TipoDeArma.CETRO)

    private val DA_PAREDE: Map<TipoDeArma, List<Arma>> by lazy {
        TIPOS_DA_PAREDE.associateWith { t ->
            Arma.entries.filter { it.temTier && it.tipo == t && it.peca.sprite.altura <= 37 && it.peca.sprite.largura <= 12 }
        }
    }

    /**
     * Os elmos da prateleira: os de placas que se reconhecem de longe (o penacho do cavaleiro, a
     * coroa solar, o crânio de dragão, a galhada e os chifres de obsidiana) e que cabem nela.
     */
    private val ELMOS: List<Conjunto> by lazy {
        listOf(Conjunto.CAVALEIRO, Conjunto.SOLAR, Conjunto.DRAGONARIO, Conjunto.BOSQUE, Conjunto.OBSIDIANA)
            .filter { it.desenho.cabeca.sprite.largura <= 22 }
    }

    /** Quanto o vendedor aparece acima do balcão: a cabeça e o peito. */
    private const val BUSTO = 30

    // ---- As duas composições --------------------------------------------------------------

    /**
     * No celular (desenhado na metade da resolução): o vendedor atrás do balcão à esquerda, a janela
     * no meio, com a luz caindo entre os dois, e o herói à direita, no tapete.
     */
    fun celular(p: Pincel, w: Int, h: Int, loja: Loja, heroi: Sprite): Lugar {
        val t = TemaDaLoja.da(loja.regiao)
        val chaoY = h * 60 / 100
        val pesY = h - 5
        val xHeroi = w * 73 / 100
        val xVendedor = w * 25 / 100
        val yJanela = 12
        val alturaJanela = (chaoY * 30 / 100).coerceIn(14, 22)
        parede(p, w, chaoY, t)
        janela(p, w / 2, yJanela, 16, alturaJanela, t)
        prateleira(p, 6, w * 39 / 100, 30, t, elmos(loja, 2))
        suporteDeArmas(p, w * 62 / 100, w - 6, chaoY - 3, loja, t)
        piso(p, w, h, chaoY, t)
        luz(p, w / 2, yJanela + alturaJanela, 9, chaoY, h - 10, inclinacao = 0.12f)
        tapete(p, xHeroi, pesY + 3, 25, 10, t)
        val yBalcao = chaoY + 3
        val lugar = vendedorNoBalcao(p, xVendedor, yBalcao, 25, 21, loja, t)
        heroiNoTapete(p, heroi, xHeroi, pesY)
        return lugar
    }

    /**
     * No relógio: a mesma loja, mais estreita. O vendedor fica à esquerda, a janela entre os dois e
     * uma flâmula à direita; a prateleira só tem um elmo, para não bater no título.
     */
    fun relogio(p: Pincel, w: Int, pesY: Int, loja: Loja, heroi: Sprite): Lugar {
        val t = TemaDaLoja.da(loja.regiao)
        val chaoY = pesY - 8
        val h = pesY + 6
        val xHeroi = w * 66 / 100
        val xVendedor = w * 27 / 100
        val xJanela = (xVendedor + xHeroi) / 2 + 1
        val alturaJanela = 18
        val yJanela = chaoY - 22 - alturaJanela
        // O painel de baixo cobre o que passar de [h].
        parede(p, w, chaoY, t)
        janela(p, xJanela, yJanela, 12, alturaJanela, t)
        prateleira(p, xVendedor - 17, xVendedor + 15, chaoY - 35, t, elmos(loja, 1))
        flamula(p, w * 84 / 100, chaoY - 44, 8, 18, t, loja.tier)
        piso(p, w, h, chaoY, t)
        luz(p, xJanela, yJanela + alturaJanela, 7, chaoY, h, inclinacao = 0.1f)
        tapete(p, xHeroi, pesY + 3, 22, 8, t)
        val yBalcao = chaoY - 4
        val lugar = vendedorNoBalcao(p, xVendedor, yBalcao, 24, h - 1 - yBalcao, loja, t)
        heroiNoTapete(p, heroi, xHeroi, pesY)
        return lugar
    }

    // ---- As peças do cenário --------------------------------------------------------------

    /** A parede: reboco ou blocos em cima, lambri embaixo, a viga do teto e os esteios das pontas. */
    private fun parede(p: Pincel, w: Int, chaoY: Int, t: TemaDaLoja) {
        val yLambri = chaoY - maxOf(8, chaoY * 27 / 100)
        val c = t.parede
        for (yy in 0 until yLambri) {
            for (xx in 0 until w) {
                p.ponto(xx, yy, if (t.paredeDePedra) corDoBloco(xx, yy, c) else corDoReboco(xx, yy, c))
            }
        }
        // A sombra da viga no alto da parede, em pontilhado.
        for (xx in 0 until w) {
            p.ponto(xx, 4, Cor.misturar(p.ler(xx, 4), c[0], 0.35f))
            if ((xx + 1) % 2 == 0) p.ponto(xx, 5, Cor.misturar(p.ler(xx, 5), c[0], 0.25f))
        }
        lambri(p, w, yLambri, chaoY, t.madeira)
        val m = t.madeira
        // A viga do teto.
        for (xx in 0 until w) {
            val veio = ruidoF(xx / 3, 0, 71) > 0.8f
            p.ponto(xx, 0, m[2])
            p.ponto(xx, 1, if (veio) m[2] else m[1])
            p.ponto(xx, 2, m[1])
            p.ponto(xx, 3, m[0])
        }
        // Os esteios das pontas.
        for (x0 in listOf(0, w - 4)) {
            for (yy in 0 until chaoY) {
                p.ponto(x0, yy, m[0])
                p.ponto(x0 + 1, yy, m[2])
                p.ponto(x0 + 2, yy, if (ruidoF(x0, yy / 3, 73) > 0.85f) m[2] else m[1])
                p.ponto(x0 + 3, yy, m[0])
            }
        }
    }

    private fun corDoReboco(x: Int, y: Int, c: IntArray): Int {
        val n = ruidoF(x, y, 41)
        return when {
            n > 0.975f -> c[3]
            n < 0.02f -> Cor.misturar(c[2], c[1], 0.6f)
            // Manchas grandes e suaves, em pontilhado.
            ruidoF(x / 5, y / 4, 43) > 0.78f && limiarBayer(x, y) < 0.35f -> Cor.misturar(c[2], c[1], 0.45f)
            else -> c[2]
        }
    }

    private fun corDoBloco(x: Int, y: Int, c: IntArray): Int {
        val alturaBloco = 6
        val fila = y / alturaBloco
        val r = y % alturaBloco
        val pos = x + if (fila % 2 == 0) 0 else 7
        val col = pos % 14
        val bloco = pos / 14
        val base = if (ruido(bloco, fila, 47) % 3 == 0) Cor.misturar(c[2], c[1], 0.3f) else c[2]
        return when {
            r == alturaBloco - 1 || col == 13 -> c[1]
            r == 0 -> Cor.misturar(base, c[3], 0.6f)
            col == 12 || r == alturaBloco - 2 -> Cor.misturar(base, c[1], 0.35f)
            ruidoF(x, y, 49) > 0.96f -> Cor.misturar(base, c[1], 0.5f)
            else -> base
        }
    }

    /** Tábuas em pé na parte de baixo da parede, com o friso em cima e o rodapé. */
    private fun lambri(p: Pincel, w: Int, y0: Int, chaoY: Int, m: IntArray) {
        for (yy in y0 until chaoY) {
            for (xx in 0 until w) {
                val c = xx % 6
                val cor = when {
                    yy == y0 -> m[3]
                    yy == y0 + 1 -> m[2]
                    yy == y0 + 2 -> m[0]
                    yy >= chaoY - 2 -> m[0]
                    c == 0 -> m[0]
                    c == 1 -> m[3]
                    ruidoF(xx, yy / 3, 67) > 0.9f -> m[1]
                    else -> m[2]
                }
                p.ponto(xx, yy, cor)
            }
        }
    }

    /** Janela em arco: moldura de madeira, o céu em degradê, a travessa e o peitoril. */
    private fun janela(p: Pincel, cx: Int, y0: Int, largura: Int, altura: Int, t: TemaDaLoja) {
        val x0 = cx - largura / 2
        val m = t.madeira
        fun dentro(xx: Int, yy: Int, margem: Int): Boolean {
            val l = largura + 2 * margem
            val px = xx + margem
            val py = yy + margem
            if (px < 0 || py < 0 || px >= l || py >= altura + 2 * margem) return false
            val r = l / 2f
            if (py >= r) return true
            val dx = px + 0.5f - r
            val dy = py + 0.5f - r
            return dx * dx + dy * dy <= r * r
        }
        for (yy in -2 until altura + 2) {
            for (xx in -2 until largura + 2) {
                val cor = when {
                    dentro(xx, yy, 0) -> tomDaRampa(t.ceu, yy / (altura - 1f), xx, yy)
                    dentro(xx, yy, 1) -> if (yy < altura / 2 && xx < largura / 2) m[3] else m[2]
                    dentro(xx, yy, 2) -> m[0]
                    else -> continue
                }
                p.ponto(x0 + xx, y0 + yy, cor)
            }
        }
        // Uma nuvem passando, nos céus de dia.
        if (t.nuvem) {
            val ny = y0 + altura * 55 / 100
            p.linhaH(x0 + 1, ny, 5, Paleta.NUVEM)
            p.linhaH(x0 + 2, ny - 1, 3, Paleta.NUVEM)
            p.linhaH(x0 + largura - 6, ny + 3, 4, Paleta.NUVEM)
            p.linhaH(x0 + 1, ny + 1, 5, Paleta.NUVEM_SOMBRA)
        }
        // A travessa em cruz e o reflexo no vidro.
        p.linhaV(cx, y0 + 1, altura - 1, m[1])
        p.linhaH(x0, y0 + altura * 45 / 100, largura, m[1])
        for (i in 0 until 3) p.ponto(x0 + 2 + i, y0 + altura * 45 / 100 - 2 - i, Cor.comAlfa(Paleta.BRANCO, 200))
        // O peitoril.
        p.retangulo(x0 - 3, y0 + altura + 1, largura + 6, 2, m[3])
        p.linhaH(x0 - 3, y0 + altura + 3, largura + 6, m[0])
        p.linhaH(x0 - 2, y0 + altura + 4, largura + 4, Cor.comAlfa(Paleta.PRETO, 50))
    }

    /** A luz da janela: uma faixa clara que desce até o chão e acende uma mancha nele. */
    private fun luz(p: Pincel, cx: Int, y0: Int, largura: Int, chaoY: Int, yFim: Int, inclinacao: Float) {
        for (yy in y0 + 4 until yFim) {
            val d = yy - y0
            val centro = cx + (d * inclinacao).toInt()
            val meia = largura / 2 + d / 8
            val noChao = yy >= chaoY
            val forte = Cor.comAlfa(Paleta.BRANCO, if (noChao) 52 else 22)
            val fraca = Cor.comAlfa(Paleta.BRANCO, if (noChao) 26 else 12)
            p.linhaH(centro - meia, yy, 2 * meia + 1, fraca)
            p.linhaH(centro - meia / 2, yy, meia + 1, forte)
        }
    }

    private fun elmos(loja: Loja, quantos: Int): List<Sprite> {
        val r = loja.regiao.ordinal
        return (0 until quantos).map { i ->
            val c = ELMOS[(r + i * 2) % ELMOS.size]
            sozinha(c.desenho.cabeca.recolorida(loja.tier.trocas).sprite)
        }
    }

    /** Prateleira de [x0] a [x1], com a tábua em [y] e as [pecas] em cima. */
    private fun prateleira(p: Pincel, x0: Int, x1: Int, y: Int, t: TemaDaLoja, pecas: List<Sprite>) {
        val m = t.madeira
        val passo = (x1 - x0) / pecas.size
        for ((i, s) in pecas.withIndex()) {
            val cx = x0 + passo / 2 + i * passo
            p.elipseCheia(cx, y - 1, s.largura / 2 - 1, 1, Cor.comAlfa(Paleta.PRETO, 60))
            p.sprite(s, cx - s.largura / 2, y - s.altura + 1)
        }
        // Mãos-francesas embaixo da tábua e a sombra dela na parede.
        for (bx in listOf(x0 + 3, x1 - 5)) {
            p.retangulo(bx, y + 3, 2, 3, m[1])
            p.ponto(bx + 1, y + 6, m[1])
            p.ponto(bx + 2, y + 3, m[0])
        }
        p.retangulo(x0, y, x1 - x0, 3, m[2])
        p.linhaH(x0, y, x1 - x0, m[3])
        p.linhaH(x0, y + 3, x1 - x0, m[0])
        p.linhaH(x0 + 1, y + 4, x1 - x0 - 1, Cor.comAlfa(Paleta.PRETO, 55))
    }

    /**
     * Suporte de parede de [x0] a [x1] com 3 armas de tipos diferentes, com a gema do tier da loja.
     * Elas descem até [yFundo]; a travessa passa pela frente a um terço do alto, com uma cavilha em
     * cada arma.
     */
    private fun suporteDeArmas(p: Pincel, x0: Int, x1: Int, yFundo: Int, loja: Loja, t: TemaDaLoja) {
        val m = t.madeira
        val r = loja.regiao.ordinal
        val armas = (0 until 3).map { i ->
            val daParede = DA_PAREDE.getValue(TIPOS_DA_PAREDE[(r + i) % TIPOS_DA_PAREDE.size])
            sozinha(daParede[(r * 3 + i * 2) % daParede.size].peca.recolorida(loja.tier.trocas).sprite)
        }
        val alturaMax = armas.maxOf { it.altura }
        val yBarra = yFundo - alturaMax + alturaMax / 3
        val passo = (x1 - x0) / 3
        for ((i, arma) in armas.withIndex()) {
            val cx = x0 + passo / 2 + i * passo
            val y = yBarra - arma.altura / 3
            p.sprite(arma, cx - arma.largura / 2, y)
        }
        p.retangulo(x0 - 1, yBarra, x1 - x0 + 2, 2, m[2])
        p.linhaH(x0 - 1, yBarra, x1 - x0 + 2, m[3])
        p.linhaH(x0 - 1, yBarra + 2, x1 - x0 + 2, m[0])
        p.linhaH(x0, yBarra + 3, x1 - x0, Cor.comAlfa(Paleta.PRETO, 50))
        for (bx in listOf(x0 - 2, x1)) {
            p.retangulo(bx, yBarra - 1, 2, 5, m[0])
            p.ponto(bx, yBarra - 1, m[2])
        }
        for (i in 0 until 3) {
            val cx = x0 + passo / 2 + i * passo
            p.ponto(cx - 3, yBarra, m[1])
            p.ponto(cx + 3, yBarra, m[1])
        }
    }

    /** Flâmula pendurada num varão dourado, com a gema do tier no meio e a ponta em V. */
    private fun flamula(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, t: TemaDaLoja, tier: Tier) {
        val c = t.tecido
        for (yy in 1..altura) {
            val corte = yy - (altura - largura / 2)
            for (xx in 0 until largura) {
                if (corte > 0 && abs(xx - (largura - 1) / 2f) < corte) continue
                val cor = when {
                    xx == 0 -> c[2]
                    xx == largura - 1 -> c[0]
                    yy == 2 || yy == altura - largura / 2 - 1 -> Paleta.OURO1
                    else -> c[1]
                }
                p.ponto(x + xx, y + yy, cor)
            }
        }
        p.linhaH(x - 2, y, largura + 4, Paleta.OURO1)
        p.ponto(x - 2, y, Paleta.OURO2)
        p.ponto(x + largura + 1, y, Paleta.OURO2)
        Gema.desenhar(p, x + largura / 2 - 2, y + 5, tier)
    }

    /** O piso, de lajes ou de tábuas, em perspectiva: as fileiras crescem para a frente. */
    private fun piso(p: Pincel, w: Int, h: Int, chaoY: Int, t: TemaDaLoja) {
        val c = t.piso
        var y = chaoY
        var fila = 0
        var altura = 3
        while (y < h) {
            val larguraPeca = if (t.pisoDeTabuas) 34 + fila * 6 else 9 + fila * 3
            val deslocamento = ruido(fila, 3, 57) % larguraPeca
            for (yy in y until minOf(y + altura, h)) {
                for (xx in 0 until w) {
                    val pos = xx + deslocamento
                    val peca = pos / larguraPeca
                    val col = pos % larguraPeca
                    val base = if (ruido(peca, fila, 53) % 4 == 0) Cor.misturar(c[2], c[1], 0.35f) else c[2]
                    val cor = if (t.pisoDeTabuas) {
                        when {
                            yy == y + altura - 1 -> c[0]
                            col == 0 -> c[0]
                            yy == y -> Cor.misturar(base, c[3], 0.6f)
                            ruidoF(xx / 3, yy, 63) > 0.88f -> Cor.misturar(base, c[1], 0.55f)
                            else -> base
                        }
                    } else {
                        when {
                            yy == y || col == 0 -> c[0]
                            yy == y + 1 -> Cor.misturar(base, c[3], 0.55f)
                            col == larguraPeca - 1 -> Cor.misturar(base, c[1], 0.5f)
                            ruidoF(xx, yy, 59) > 0.95f -> Cor.misturar(base, c[1], 0.6f)
                            else -> base
                        }
                    }
                    p.ponto(xx, yy, cor)
                }
            }
            y += altura
            fila++
            altura++
        }
        // A sombra da parede no chão.
        p.retangulo(0, chaoY, w, 1, Cor.comAlfa(Paleta.PRETO, 90))
        p.retangulo(0, chaoY + 1, w, 2, Cor.comAlfa(Paleta.PRETO, 45))
    }

    /** O tapete, um trapézio com barra, friso dourado, um losango no meio e franjas nas pontas. */
    private fun tapete(p: Pincel, cx: Int, yBase: Int, meia: Int, altura: Int, t: TemaDaLoja) {
        val c = t.tecido
        val yTopo = yBase - altura + 1
        for (i in 0 until altura) {
            val y = yTopo + i
            val recuo = (altura - 1 - i) * 3 / altura
            val x0 = cx - meia + recuo
            val x1 = cx + meia - recuo
            for (x in x0..x1) {
                val borda = i == 0 || i == altura - 1 || x == x0 || x == x1
                val friso = !borda && (i == 2 || i == altura - 3 || x == x0 + 3 || x == x1 - 3)
                val nx = abs(x - cx) / (meia * 0.55f)
                val ny = abs(y - (yTopo + altura / 2f - 0.5f)) / (altura * 0.28f)
                val cor = when {
                    borda -> c[0]
                    friso -> if ((x + i) % 2 == 0) Paleta.OURO1 else Paleta.OURO2
                    nx + ny <= 0.45f -> c[3]
                    nx + ny <= 1f -> c[2]
                    else -> c[1]
                }
                p.ponto(x, y, cor)
            }
            // Franjas.
            if (i % 2 == 1) {
                p.ponto(x0 - 1, y, Paleta.PAREDE3)
                p.ponto(x1 + 1, y, Paleta.PAREDE3)
            }
        }
    }

    /**
     * O vendedor atrás do balcão: só a cabeça e o peito aparecem. O balcão tem o tampo mais largo,
     * almofadas na frente, um pano com a gema do tier e, em cima, o livro de contas e as moedas.
     */
    private fun vendedorNoBalcao(p: Pincel, cx: Int, yTopo: Int, meia: Int, altura: Int, loja: Loja, t: TemaDaLoja): Lugar {
        val vendedor = Vendedores.grande(loja.regiao)
        val xv = cx - Heroi.LARGURA / 2 - 2
        val yv = yTopo - BUSTO
        p.recortado(xv, yv, Heroi.LARGURA, BUSTO + 1) { p.sprite(vendedor, xv, yv, espelhar = true) }

        val m = t.madeira
        val x0 = cx - meia
        val x1 = cx + meia
        p.retangulo(x0 + 1, yTopo + altura, x1 - x0, 2, Cor.comAlfa(Paleta.PRETO, 70))
        // A frente, com almofadas.
        p.retangulo(x0, yTopo + 3, x1 - x0, altura - 3, m[1])
        val n = 3
        val vao = 2
        val larguraAlmofada = (x1 - x0 - 4 - (n - 1) * vao) / n
        val ya = yTopo + 6
        val alturaAlmofada = altura - 10
        for (i in 0 until n) {
            val xa = x0 + 2 + i * (larguraAlmofada + vao)
            p.retangulo(xa, ya, larguraAlmofada, alturaAlmofada, m[2])
            p.linhaH(xa, ya, larguraAlmofada, m[0])
            p.linhaV(xa, ya, alturaAlmofada, m[0])
            p.linhaH(xa + 1, ya + alturaAlmofada - 1, larguraAlmofada - 1, m[3])
            p.linhaV(xa + larguraAlmofada - 1, ya + 1, alturaAlmofada - 1, m[3])
        }
        p.retangulo(x0, yTopo + altura - 2, x1 - x0, 2, m[0])
        // O pano da loja na frente, com a gema do tier.
        val c = t.tecido
        val larguraPano = 11
        val xp = cx - larguraPano / 2
        val alturaPano = (altura - 6).coerceAtMost(14)
        for (yy in 0 until alturaPano) {
            val corte = yy - (alturaPano - 3)
            for (xx in 0 until larguraPano) {
                if (corte > 0 && abs(xx - (larguraPano - 1) / 2f) < corte * 1.6f) continue
                val cor = when {
                    xx == 0 -> c[2]
                    xx == larguraPano - 1 -> c[0]
                    yy == 1 -> Paleta.OURO1
                    else -> c[1]
                }
                p.ponto(xp + xx, yTopo + 3 + yy, cor)
            }
        }
        Gema.desenhar(p, cx - 2, yTopo + 6, loja.tier)
        // O tampo, mais largo que a frente.
        p.retangulo(x0 - 2, yTopo, x1 - x0 + 4, 3, m[2])
        p.linhaH(x0 - 2, yTopo, x1 - x0 + 4, Cor.misturar(m[3], Paleta.BRANCO, 0.25f))
        p.linhaH(x0 - 2, yTopo + 3, x1 - x0 + 4, m[0])
        // O livro de contas aberto e as moedas empilhadas.
        val xl = x0 + 2
        p.retangulo(xl, yTopo - 2, 9, 2, Paleta.PAREDE3)
        p.linhaV(xl + 4, yTopo - 2, 2, Paleta.PAREDE1)
        p.linhaH(xl + 1, yTopo - 1, 2, Paleta.PAREDE1)
        p.linhaH(xl + 6, yTopo - 1, 2, Paleta.PAREDE1)
        p.linhaH(xl, yTopo - 3, 9, Paleta.TELHA1)
        val xm = x1 - 7
        for (i in 0 until 3) {
            p.linhaH(xm, yTopo - 1 - i, 4, if (i == 2) Paleta.OURO3 else Paleta.OURO2)
            p.ponto(xm + 3, yTopo - 1 - i, Paleta.OURO1)
        }
        p.linhaH(xm + 4, yTopo - 1, 3, Paleta.OURO2)
        p.ponto(xm + 6, yTopo - 1, Paleta.OURO1)
        return Lugar(cx, yv)
    }

    /** O herói grande no tapete, com a sombra nos pés. */
    private fun heroiNoTapete(p: Pincel, heroi: Sprite, cx: Int, pesY: Int) {
        p.elipseCheia(cx, pesY, 13, 2, Cor.comAlfa(Paleta.PRETO, 90))
        p.sprite(heroi, cx - Heroi.LARGURA / 2 + 2, pesY + 2 - Heroi.ALTURA)
    }

    /** Um desenho sozinho, com o contorno colorido, cortado no tamanho do desenho. */
    private fun sozinha(sprite: Sprite): Sprite {
        val img = Imagem(sprite.largura + 4, sprite.altura + 4)
        Pincel(img).sprite(sprite, 2, 2)
        contornarColorido(img)
        var x0 = img.largura
        var y0 = img.altura
        var x1 = -1
        var y1 = -1
        for (yy in 0 until img.altura) {
            for (xx in 0 until img.largura) {
                if (Cor.alfa(img[xx, yy]) == 0) continue
                x0 = minOf(x0, xx)
                y0 = minOf(y0, yy)
                x1 = maxOf(x1, xx)
                y1 = maxOf(y1, yy)
            }
        }
        if (x1 < 0) return Sprite(1, 1, IntArray(1))
        val corte = Imagem(x1 - x0 + 1, y1 - y0 + 1)
        for (yy in y0..y1) for (xx in x0..x1) corte[xx - x0, yy - y0] = img[xx, yy]
        return Sprite.de(corte)
    }
}
