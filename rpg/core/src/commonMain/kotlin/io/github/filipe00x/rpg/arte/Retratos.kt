package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Regiao

/** O que o rosto faz num instante: os olhos fechados num piscar e a boca, que se mexe com as letras da fala. */
class Expressao(val fechados: Boolean = false, val boca: Boca = Boca.FECHADA) {
    internal val indice: Int get() = boca.ordinal * 2 + if (fechados) 1 else 0

    companion object {
        val PARADA = Expressao()
        internal const val QUANTAS = 6
        private const val PISCADA = 0.13f

        /** A boca de quem fala: nunca duas vezes seguidas o mesmo ritmo. */
        private val FALA = arrayOf(
            Boca.ABERTA, Boca.MEIA, Boca.ABERTA, Boca.FECHADA, Boca.MEIA, Boca.ABERTA, Boca.MEIA, Boca.FECHADA, Boca.ABERTA, Boca.FECHADA, Boca.MEIA,
        )

        /** O rosto no segundo [t]: pisca de tempos em tempos (às vezes duas vezes) e mexe a boca enquanto fala. */
        fun em(t: Float, falando: Boolean): Expressao {
            val volta = (t / 3.3f).toInt()
            val hora = t - volta * 3.3f - 1.1f - (volta * 7 % 5) * 0.32f
            val pisca = hora in 0f..PISCADA || (volta % 3 == 1 && hora in PISCADA * 2..PISCADA * 3)
            return Expressao(pisca, if (falando) FALA[(t * 10.5f).toInt() % FALA.size] else Boca.FECHADA)
        }
    }
}

/**
 * Os retratos 40×40 das caixas de diálogo, com o fundo do lugar onde o personagem mais aparece. Os principais foram
 * desenhados à mão (em [DesenhosDePersonagens], gerados por ferramentas/arte/retratos40.py); o resto do elenco e o herói
 * são montados por [Busto] com a pele, o cabelo e a roupa de cada um; os Arquidemônios saem do desenho de corpo inteiro.
 * Todos piscam e mexem a boca ([Expressao]).
 */
object Retratos {
    const val LADO = 40

    private val guardados = HashMap<Personagem, Array<Sprite?>>()

    /** O retrato de [quem], ou null se ele fala sem retrato: a Crônica, os sussurros, e o herói, que é [doHeroi]. */
    fun de(quem: Personagem, expressao: Expressao = Expressao.PARADA, heroi: Aparencia? = null): Sprite? {
        val figurino = Elenco.de(quem)
        // A família puxa o herói: aí o rosto muda com ele, e a gaveta também.
        if (figurino != null && heroi != null && tracos(quem) == null && (figurino.peleDoHeroi || figurino.cabeloDoHeroi)) return montado(quem, expressao, heroi)
        val gaveta = guardados.getOrPut(quem) { arrayOfNulls(Expressao.QUANTAS) }
        gaveta[expressao.indice]?.let { return it }
        return (desenhado(quem, expressao) ?: dosDemonios(quem, expressao) ?: montado(quem, expressao, heroi))?.also { gaveta[expressao.indice] = it }
    }

    /** Os personagens que têm retrato, na ordem do elenco. */
    val comRetrato: List<Personagem> get() = Personagem.entries.filter { de(it) != null }

    private fun montado(quem: Personagem, e: Expressao, heroi: Aparencia?): Sprite? {
        val f = Elenco.de(quem) ?: return null
        val s = Semblantes.de(quem) ?: return null
        return Busto(f.aoLadoDe(heroi), f.equipamento.peito, s, f.crianca, f.alma, e.fechados, e.boca).montar()
    }

    // ---- O herói ----------------------------------------------------------------------------------------------

    private var chaveDoHeroi: List<Any?> = emptyList()
    private val quadrosDoHeroi = arrayOfNulls<Sprite>(Expressao.QUANTAS)

    /** O rosto do herói, com a roupa e o que ele leva na cabeça agora, na [regiao] em que está. */
    fun doHeroi(a: Aparencia, eq: Equipamento, regiao: Regiao, expressao: Expressao = Expressao.PARADA): Sprite =
        doHeroi(a, eq, Semblantes.fundoDe(regiao), expressao)

    /** O mesmo, com o fundo do mapa em que ele está; [emChamas], com as brasas em volta. */
    fun doHeroi(a: Aparencia, eq: Equipamento, mapa: MapaRegiao, emChamas: Boolean, expressao: Expressao): Sprite =
        doHeroi(a, eq, Semblantes.fundoDe(mapa, emChamas), expressao)

    private fun doHeroi(a: Aparencia, eq: Equipamento, fundo: Fundo, expressao: Expressao): Sprite {
        val chave = listOf(
            a.pele, a.cabelo, a.roupa, a.genero, a.penteado, eq.peito?.conjunto, eq.peito?.tier, eq.cabeca?.conjunto, eq.cabeca?.tier, fundo,
        )
        if (chave != chaveDoHeroi) {
            chaveDoHeroi = chave
            quadrosDoHeroi.fill(null)
        }
        return quadrosDoHeroi[expressao.indice] ?: Busto(
            a, eq.peito, Semblantes.doHeroi(fundo), fechados = expressao.fechados, boca = expressao.boca, chapeu = eq.cabeca,
        ).montar().also { quadrosDoHeroi[expressao.indice] = it }
    }

    // ---- Os desenhados à mão ----------------------------------------------------------------------------------

    /**
     * Onde ficam os olhos e a boca de um retrato desenhado: a primeira coluna de cada olho, a primeira e a última linha
     * deles, e os pontos que a boca muda ao falar (coluna, linha e cor, três a três; a cor [PELE] copia a pele de baixo).
     */
    private class Tracos(val olhos: IntArray, val topo: Int, val base: Int, val meia: IntArray, val aberta: IntArray, val largura: Int = 3)

    private const val PELE = -1
    private const val ESCURO = 0x3A1218
    private const val LINGUA = 0xB84850
    private const val DENTES = 0xF4ECE4
    private const val CILIO = 0x140E1C

    private fun faixa(y: Int, xs: IntRange, cor: Int): IntArray = xs.flatMap { listOf(it, y, cor) }.toIntArray()

    private fun tracos(quem: Personagem): Tracos? = when (quem) {
        Personagem.PIARO -> Tracos(
            intArrayOf(15, 22), 17, 17, faixa(25, 18..22, 0x2A1210), faixa(25, 18..22, 0x2A1210) + faixa(26, 18..22, 0x2A1210) + faixa(26, 19..21, 0x8A3A34),
        )
        Personagem.AKARI -> Tracos(
            intArrayOf(16, 22), 17, 19, faixa(25, 19..21, ESCURO) + faixa(26, 19..21, 0xC05060),
            faixa(24, 18..22, ESCURO) + faixa(24, 19..21, DENTES) + faixa(25, 18..22, ESCURO) + faixa(25, 19..21, LINGUA) + faixa(26, 19..21, 0xC05060),
        )
        Personagem.KAZAN -> Tracos(
            intArrayOf(15, 22), 17, 18, faixa(24, 18..22, 0x1C0A0C), faixa(24, 18..22, DENTES) + faixa(25, 18..22, 0x1C0A0C) + faixa(26, 19..21, 0x6A3428),
        )
        Personagem.BERTA -> Tracos(intArrayOf(), 0, 0, faixa(25, 18..22, 0x6A1820) + faixa(26, 18..22, PELE), faixa(26, 18..22, 0x6A1820) + faixa(26, 19..21, 0xD86070) + faixa(27, 19..21, 0x6A1820))
        Personagem.MOLL -> Tracos(
            intArrayOf(16), 17, 19, faixa(25, 19..20, ESCURO), faixa(25, 18..21, ESCURO) + faixa(26, 19..20, LINGUA),
        )
        Personagem.VO_UME -> Tracos(
            intArrayOf(16, 23), 18, 19, faixa(24, 19..21, ESCURO) + faixa(25, 19..21, 0xA85868), faixa(24, 19..21, ESCURO) + faixa(25, 19..21, ESCURO) + faixa(26, 19..21, 0xA85868), largura = 2,
        )
        Personagem.YUTO -> Tracos(
            intArrayOf(15, 22), 18, 20, faixa(26, 18..22, 0x7A2430), faixa(26, 18..22, 0x7A2430) + faixa(26, 19..21, 0xE06070) + faixa(27, 19..21, 0x7A2430),
        )
        Personagem.LOURENCO -> Tracos(
            intArrayOf(16, 22), 17, 19, faixa(24, 18..21, PELE) + faixa(25, 18..21, 0x5A1C24) + faixa(26, 18..21, PELE),
            faixa(24, 18..21, 0x5A1C24) + faixa(25, 18..21, 0x5A1C24) + faixa(25, 19..20, 0xB84850) + faixa(26, 18..21, 0x5A1C24) + faixa(27, 19..20, 0x7A3A34),
        )
        Personagem.LEONEL -> Tracos(
            intArrayOf(15, 22), 17, 18, faixa(24, 18..21, ESCURO), faixa(24, 18..21, ESCURO) + faixa(25, 18..21, ESCURO) + faixa(25, 19..20, LINGUA) + faixa(26, 19..20, 0x9A4A4C),
        )
        Personagem.PAIMON -> Tracos(
            intArrayOf(16, 22), 17, 19, faixa(24, 19..21, 0x7A1C34) + faixa(25, 19..21, 0xD85070), faixa(24, 18..22, 0xC84868) + faixa(24, 19..21, 0x5A1428) + faixa(25, 19..21, 0x5A1428) + faixa(26, 19..21, 0xD85070),
        )
        Personagem.DIABOLUS -> Tracos(
            intArrayOf(15, 22), 17, 18, faixa(26, 18..22, 0x120812), faixa(26, 18..22, 0x120812) + faixa(27, 18..22, 0x120812) + faixa(27, 19..21, 0x5A1424),
        )
        Personagem.JULIUS -> Tracos(
            intArrayOf(15, 22), 17, 18, faixa(25, 18..22, 0x0E2A2E), faixa(25, 18..22, 0x0E2A2E) + faixa(26, 19..21, 0x0E2A2E),
        )
        else -> null
    }

    private fun original(quem: Personagem): Sprite? = when (quem) {
        Personagem.PAIMON -> Personagens.RETRATO_DEUSA
        Personagem.PIARO -> DesenhosDePersonagens.RETRATO_PIARO.sprite
        Personagem.AKARI -> DesenhosDePersonagens.RETRATO_CLARA.sprite
        Personagem.KAZAN -> DesenhosDePersonagens.RETRATO_DARIO.sprite
        Personagem.MOLL -> DesenhosDePersonagens.RETRATO_BIA.sprite
        Personagem.BERTA -> DesenhosDePersonagens.RETRATO_FARTURA.sprite
        Personagem.VO_UME -> DesenhosDePersonagens.RETRATO_VO_CIDA.sprite
        Personagem.DIABOLUS -> DesenhosDePersonagens.RETRATO_DIABOLUS.sprite
        Personagem.LOURENCO -> DesenhosDePersonagens.RETRATO_ANSELMO.sprite
        Personagem.JULIUS -> DesenhosDePersonagens.RETRATO_ELIAN.sprite
        Personagem.YUTO -> DesenhosDePersonagens.RETRATO_TITO.sprite
        Personagem.LEONEL -> DesenhosDePersonagens.RETRATO_LEONEL.sprite
        else -> null
    }

    private fun desenhado(quem: Personagem, e: Expressao): Sprite? {
        val base = original(quem) ?: return null
        val t = tracos(quem) ?: return base
        if (e.indice == 0) return base
        val img = Imagem(base.largura, base.altura)
        base.pixels.copyInto(img.pixels)
        if (e.fechados) for (x0 in t.olhos) for (x in x0 until x0 + t.largura) {
            // A pálpebra tem a cor da pele logo abaixo do olho.
            val pele = img[x, t.base + 1]
            for (y in t.topo until t.base) img[x, y] = pele
            img[x, t.base] = Cor.rgb(CILIO)
        }
        val boca = when (e.boca) {
            Boca.FECHADA -> return Sprite.de(img)
            Boca.MEIA -> t.meia
            Boca.ABERTA -> t.aberta
        }
        for (i in boca.indices step 3) {
            val (x, y, cor) = Triple(boca[i], boca[i + 1], boca[i + 2])
            img[x, y] = if (cor == PELE) base[x, y + if (y < 25) -2 else 3] else Cor.rgb(cor)
        }
        return Sprite.de(img)
    }

    // ---- Os demônios e o carvalho -----------------------------------------------------------------------------

    private fun dosDemonios(quem: Personagem, e: Expressao): Sprite? = when (quem) {
        Personagem.KARZOG -> doCorpoInteiro(Chefe.KARZOG, e)
        Personagem.VORAG -> doCorpoInteiro(Chefe.VORAG, e)
        Personagem.MAMRAK -> doCorpoInteiro(Chefe.MAMRAK, e)
        Personagem.LUCENDRA -> doCorpoInteiro(Chefe.LUCENDRA, e)
        Personagem.FAGULHO -> BustoDoDiabrete.montar(e)
        Personagem.CARVALHA -> daArvore(e)
        else -> null
    }

    /** A cabeça do desenho de corpo inteiro, na frente de um fundo de brasas. */
    private fun doCorpoInteiro(chefe: Chefe, e: Expressao): Sprite {
        val peca = FigurasDosChefes.de(chefe)
        val olhos = FigurasDosChefes.olhos(chefe)
        val xs = olhos.indices.filter { it % 2 == 0 }.map { olhos[it] }
        val ys = olhos.indices.filter { it % 2 == 1 }.map { olhos[it] }
        val x0 = (xs.min() + xs.max() + 1) / 2 - LADO / 2
        val y0 = (ys.min() + ys.max() + 1) / 2 - 17
        val img = Busto.fundo(Fundo.BRASAS)
        val s = peca.sprite
        for (y in 0 until LADO) for (x in 0 until LADO) {
            val sx = x + x0 - peca.x
            val sy = y + y0 - peca.y
            if (sx !in 0 until s.largura || sy !in 0 until s.altura) continue
            val c = s[sx, sy]
            if (c ushr 24 != 0) img[x, y] = c
        }
        // Os olhos deles são brasa: ao piscar, apagam; a cada sílaba, acendem, e a brasa clareia o rosto em volta.
        if (e.fechados) {
            for (i in olhos.indices step 2) img[olhos[i] - x0, olhos[i + 1] - y0] = Cor.rgb(CILIO)
        } else if (e.boca != Boca.FECHADA) {
            val raio = if (e.boca == Boca.ABERTA) 3 else 2
            val acesos = olhos.indices.step(2).map { olhos[it] - x0 to olhos[it + 1] - y0 }
            for (y in 0 until LADO) for (x in 0 until LADO) {
                val d = acesos.minOf { (ex, ey) -> (x - ex) * (x - ex) + (y - ey) * (y - ey) }
                if (d == 0) img[x, y] = Cor.rgb(if (e.boca == Boca.ABERTA) 0xFFE0A0 else 0xFFB060)
                else if (d <= raio * raio) img[x, y] = Cor.misturar(img[x, y], Cor.rgb(0xF04018), 0.5f - 0.14f * d / raio)
            }
        }
        return Sprite.de(img)
    }

    /** O rosto da Vovó Carvalha, no meio da casca. */
    private fun daArvore(e: Expressao): Sprite {
        val s = Marcos.carvalha(e.boca != Boca.FECHADA, e.fechados)
        val img = Busto.fundo(Fundo.MATA)
        for (y in 0 until LADO) for (x in 0 until LADO) {
            val c = s[x + 36, y + 66]
            if (c ushr 24 == 0xFF) img[x, y] = c
        }
        return Sprite.de(img)
    }
}
