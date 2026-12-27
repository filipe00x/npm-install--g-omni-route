package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** O balão em cima da cabeça, como nos jogos de 16 bits: o que a pessoa sente, sem uma palavra. */
enum class Balao(private val simbolo: String) {
    SUSTO(
        """
        ...rr...
        ...rr...
        ...rr...
        ...rr...
        ........
        ...rr...
        """,
    ),
    DUVIDA(
        """
        ..bbbb..
        .bb..bb.
        ....bb..
        ...bb...
        ........
        ...bb...
        """,
    ),
    PENSA(
        """
        ........
        ........
        ........
        kk.kk.kk
        kk.kk.kk
        ........
        """,
    ),
    NOTA(
        """
        ...kkkk.
        ...k..k.
        ...k..k.
        .kkk.kkk
        kkkkkkkk
        .kk..kk.
        """,
    ),
    CORACAO(
        """
        .rr..rr.
        rprrrrrr
        rrrrrrrr
        .rrrrrr.
        ..rrrr..
        ...rr...
        """,
    ),
    GOTA(
        """
        ...bb...
        ...bb...
        ..bbbb..
        .bbbbbb.
        .bcbbbb.
        ..bbbb..
        """,
    ),
    RAIVA(
        """
        ..r..r..
        .rr..rr.
        rr....rr
        rr....rr
        .rr..rr.
        ..r..r..
        """,
    ),
    ;

    /** O balão pronto: branco, com a ponta embaixo. A ponta fica na coluna do meio. */
    val sprite: Sprite by lazy {
        val desenho = Sprite.de(simbolo.trimIndent(), CORES)
        val img = Imagem(LARGURA, ALTURA)
        val p = Pincel(img)
        p.retangulo(1, 0, LARGURA - 2, ALTURA - 2, Paleta.PRETO)
        p.retangulo(0, 1, LARGURA, ALTURA - 4, Paleta.PRETO)
        p.retangulo(1, 1, LARGURA - 2, ALTURA - 4, Paleta.BRANCO)
        p.linhaH(2, ALTURA - 4, LARGURA - 4, SOMBRA)
        // A ponta que aponta para quem sente.
        p.retangulo(LARGURA / 2 - 2, ALTURA - 3, 4, 1, Paleta.PRETO)
        p.retangulo(LARGURA / 2 - 1, ALTURA - 3, 2, 1, Paleta.BRANCO)
        p.retangulo(LARGURA / 2 - 1, ALTURA - 2, 2, 1, Paleta.PRETO)
        p.sprite(desenho, 2, 2)
        Sprite.de(img)
    }

    /**
     * Desenha o balão com a ponta em ([x], [y]), [t] segundos depois de ele aparecer: cresce com uma mola, balança e
     * encolhe no fim. Devolve false quando ele já sumiu.
     */
    fun desenhar(p: Pincel, x: Int, y: Int, t: Float): Boolean {
        if (t >= DURACAO) return false
        val abre = if (t < 0.22f) Cinema.mola(t / 0.22f) else 1f - Cinema.acelera(Cinema.fase(t, DURACAO - 0.14f, DURACAO))
        val treme = if (this == SUSTO && t < 0.4f) ((t * 40f).toInt() % 2) else 0
        val s = sprite
        if (abre >= 0.97f && abre <= 1.03f) {
            p.sprite(s, x - LARGURA / 2 + treme, y - ALTURA)
            return true
        }
        val w = (LARGURA * abre).toInt()
        val h = (ALTURA * abre).toInt()
        if (w < 2 || h < 2) return true
        for (dy in 0 until h) for (dx in 0 until w) {
            val c = s[dx * LARGURA / w, dy * ALTURA / h]
            if (c ushr 24 != 0) p.ponto(x - w / 2 + dx, y - h + dy, c)
        }
        return true
    }

    companion object {
        const val LARGURA = 12
        const val ALTURA = 11
        const val DURACAO = 1.5f
        private val SOMBRA = Cor.rgb(0xC8CCE0)
        private val CORES = mapOf(
            'r' to Cor.rgb(0xD83030), 'p' to Cor.rgb(0xFFB0A8), 'b' to Cor.rgb(0x3078D8), 'c' to Cor.rgb(0xB8E4FF), 'k' to Cor.rgb(0x202438),
        )
    }
}
