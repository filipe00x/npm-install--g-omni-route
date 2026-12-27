package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Pedras
import io.github.filipe00x.rpg.arte.Plantas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Textura
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao

/**
 * O que se vê além da borda de um mapa, quando a câmera passa dela. Lá fora, o mundo não acaba numa linha reta: o chão
 * continua como era na beira (a estrada e o rio também, por uns passos), e a mata se fecha por cima dele, com as copas da
 * primeira fileira entrando no mapa. Num lugar fechado é a rocha maciça; no Altar dos Céus, o céu.
 */
internal class Arredores private constructor(private val mapa: MapaRegiao, private val camera: Camera, private val largura: Int, private val altura: Int) {
    private val w = mapa.chao.largura
    private val h = mapa.chao.altura
    private val colunas = w / TILE
    private val linhas = h / TILE
    private val bioma = mapa.terreno.bioma

    /** Quantos pixels ([px], [py]) está fora do mapa; 0, dentro dele. */
    private fun longe(px: Int, py: Int): Int = distancia(px, py, w, h)

    /** O chão de fora: o de dentro, como num espelho, até uns passos da borda; daí em diante, as folhas caídas da mata. */
    fun chao(p: Pincel) {
        val x1 = camera.esquerda + largura
        val y1 = camera.topo + altura
        if (mapa.interior) {
            val cor = if (bioma.textura == Textura.NUVEM) bioma.abismo[1] else bioma.topoDaParede
            if (camera.topo < 0) p.retangulo(camera.esquerda, camera.topo, largura, -camera.topo, cor)
            if (y1 > h) p.retangulo(camera.esquerda, h, largura, y1 - h, cor)
            if (camera.esquerda < 0) p.retangulo(camera.esquerda, camera.topo, -camera.esquerda, altura, cor)
            if (x1 > w) p.retangulo(w, camera.topo, x1 - w, altura, cor)
            return
        }
        val folhas = chaoDaMata(bioma)
        for (py in camera.topo until y1) {
            val dentro = py in 0 until h
            val my = if (py < 0) -py - 1 else if (py >= h) 2 * h - 1 - py else py
            var px = camera.esquerda
            while (px < x1) {
                if (dentro && px >= 0 && px < w) {
                    px = w
                    continue
                }
                val mx = if (px < 0) -px - 1 else if (px >= w) 2 * w - 1 - px else px
                val fica = longe(px, py) <= O_CHAO_CONTINUA + ruido(px shr 2, py shr 2, 83).mod(9)
                val cor = if (fica && mx in 0 until w && my in 0 until h) p.ler(mx, my).let { if (it ushr 24 != 0) it else mapa.chao[mx, my] } else folhas[px.mod(LADO), py.mod(LADO)]
                p.ponto(px, py, cor)
                px++
            }
        }
    }

    /** As árvores de fora, em fileiras desencontradas, para a fila de quem está na frente: o desenho, a coluna e a linha do pé. */
    inline fun arvores(faz: (Sprite, Int, Int) -> Unit) {
        if (mapa.interior) return
        val arvore = Natureza.arvoreDe(bioma.beira.arvoredo)
        val c0 = camera.esquerda.floorDiv(TILE) - 2
        val c1 = (camera.esquerda + largura).floorDiv(TILE) + 2
        val l0 = camera.topo.floorDiv(TILE) - 1
        val l1 = (camera.topo + altura).floorDiv(TILE) + 3
        for (l in l0..l1) for (c in c0..c1) {
            if (c >= 0 && l >= 0 && c < colunas && l < linhas || (c + l).mod(2) != 0 || aberto(c, l)) continue
            val s = Plantas.variacao(arvore, c, l)
            val torto = ruido(c, l, 5)
            // Embaixo do mapa, a primeira fileira fica mais longe: só a ponta das copas entra nele.
            faz(s, c * TILE + TILE / 2 - s.largura / 2 + torto.mod(7) - 3, (l + 1) * TILE + (torto / 7).mod(7) - 3 + if (l >= linhas) ABAIXO else 0)
        }
    }

    /** Onde a estrada ou o rio continua para fora do mapa: por uns passos, nenhuma árvore fecha a passagem. */
    fun aberto(c: Int, l: Int): Boolean {
        val fora = maxOf(-c, c - colunas + 1, -l, l - linhas + 1)
        if (fora > PASSOS_ABERTOS) return false
        // A copa cobre até três tiles para cima do pé da árvore.
        for (dl in -2..0) for (dc in -1..1) if (mapa.terreno[c + dc, l + dl] in PASSAGENS) return true
        return false
    }

    companion object {
        /** Os arredores que [camera] mostra; null, se ela não passa da borda. */
        fun de(mapa: MapaRegiao, camera: Camera, largura: Int, altura: Int): Arredores? {
            val passa = camera.esquerda < 0 || camera.topo < 0 || camera.esquerda + largura > mapa.chao.largura || camera.topo + altura > mapa.chao.altura
            return if (passa) Arredores(mapa, camera, largura, altura) else null
        }

        /** Quantos pixels ([x], [y]) está fora de um mapa de [w]×[h] pixels; 0, dentro dele. */
        fun distancia(x: Int, y: Int, w: Int, h: Int): Int = maxOf(maxOf(-x, x - w + 1), maxOf(-y, y - h + 1), 0)

        /** Até onde o chão de dentro continua fora do mapa, em pixels, e por quantos tiles a passagem fica aberta. */
        private const val O_CHAO_CONTINUA = 62
        const val PASSOS_ABERTOS = 3

        /** Quantos pixels a mais as árvores de baixo se afastam. */
        const val ABAIXO = 20
        val PASSAGENS = setOf(Solo.CAMINHO, Solo.CALCADA, Solo.AGUA, Solo.MADEIRA)
        private const val LADO = 64

        /** O chão de folhas da mata de cada bioma, que se repete. */
        private val chaosDaMata = mutableMapOf<Bioma, Imagem>()

        private fun chaoDaMata(b: Bioma): Imagem = chaosDaMata.getOrPut(b) {
            val tons = b.beira.chao
            val img = Imagem(LADO, LADO)
            // Folhas caídas umas por cima das outras, com o escuro nos vãos.
            val folhas = Pedras(LADO, 5, 4, 31, .95f)
            for (yy in 0 until LADO) for (xx in 0 until LADO) {
                val sorte = folhas.sorte(xx, yy)
                val base = if (sorte < 0.5f) tons[0] else if (sorte < 0.88f) tons[1] else tons[2]
                img[xx, yy] = Cor.misturar(base, tons[0], if (folhas.beira(xx, yy) < 0.7f) 0.8f else 0.25f - folhas.luz(xx, yy) * 0.25f)
            }
            img
        }
    }
}
