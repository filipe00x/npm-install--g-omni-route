package io.github.filipe00x.rpg.ferramentas

import java.awt.image.BufferedImage
import java.awt.image.IndexColorModel
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageTypeSpecifier
import javax.imageio.metadata.IIOMetadataNode

/**
 * Grava um GIF animado que repete para sempre.
 *
 * Todos os quadros usam uma paleta só: as 255 cores mais usadas em todos eles (a arte tem poucas cores; as
 * outras, das misturas, vão para a mais parecida). Cada quadro depois do primeiro guarda só o retângulo que
 * mudou, com o que não mudou transparente, e isso deixa o arquivo bem menor.
 */
internal object Gif {
    private const val TRANSPARENTE = 255

    /**
     * [quadros] são os pixels (ARGB) de imagens de [largura]×[altura]; [centesimos] é quanto cada quadro
     * fica na tela, em centésimos de segundo.
     */
    fun gravar(quadros: List<IntArray>, largura: Int, altura: Int, centesimos: List<Int>, arquivo: File) {
        require(quadros.isNotEmpty() && quadros.size == centesimos.size)
        val paleta = paleta(quadros)
        val indice = HashMap<Int, Int>()
        paleta.forEachIndexed { i, c -> indice[c] = i }
        fun indiceDe(c: Int): Int = indice.getOrPut(c and 0xFFFFFF) { maisParecida(paleta, c) }

        val vermelho = ByteArray(256)
        val verde = ByteArray(256)
        val azul = ByteArray(256)
        for ((i, c) in paleta.withIndex()) {
            vermelho[i] = (c shr 16).toByte()
            verde[i] = (c shr 8).toByte()
            azul[i] = c.toByte()
        }
        val cores = IndexColorModel(8, 256, vermelho, verde, azul, TRANSPARENTE)

        val escritor = ImageIO.getImageWritersByFormatName("gif").next()
        arquivo.delete()
        ImageIO.createImageOutputStream(arquivo).use { saida ->
            escritor.output = saida
            escritor.prepareWriteSequence(metadadosDoArquivo(escritor, largura, altura, paleta))
            var anterior: ByteArray? = null
            for ((n, q) in quadros.withIndex()) {
                val atual = ByteArray(largura * altura) { indiceDe(q[it]).toByte() }
                // O retângulo que mudou desde o quadro anterior (o primeiro vai inteiro).
                var x0 = 0
                var y0 = 0
                var x1 = largura - 1
                var y1 = altura - 1
                if (anterior != null) {
                    x0 = largura
                    y0 = altura
                    x1 = -1
                    y1 = -1
                    for (y in 0 until altura) for (x in 0 until largura) {
                        val i = y * largura + x
                        if (atual[i] == anterior[i]) continue
                        if (x < x0) x0 = x
                        if (x > x1) x1 = x
                        if (y < y0) y0 = y
                        if (y > y1) y1 = y
                    }
                    // Nada mudou: um pixel transparente só para contar o tempo.
                    if (x1 < 0) {
                        x0 = 0
                        y0 = 0
                        x1 = 0
                        y1 = 0
                    }
                }
                val w = x1 - x0 + 1
                val h = y1 - y0 + 1
                val pedaco = ByteArray(w * h)
                for (y in 0 until h) for (x in 0 until w) {
                    val i = (y0 + y) * largura + x0 + x
                    val igual = anterior != null && atual[i] == anterior[i]
                    pedaco[y * w + x] = if (igual) TRANSPARENTE.toByte() else atual[i]
                }
                val img = BufferedImage(w, h, BufferedImage.TYPE_BYTE_INDEXED, cores)
                img.raster.setDataElements(0, 0, w, h, pedaco)
                val meta = escritor.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(img), null)
                val formato = meta.nativeMetadataFormatName
                val raiz = meta.getAsTree(formato) as IIOMetadataNode
                // Os quadros usam a paleta do arquivo todo, sem uma própria.
                for (i in raiz.length - 1 downTo 0) {
                    if (raiz.item(i).nodeName == "LocalColorTable") raiz.removeChild(raiz.item(i))
                }
                filho(raiz, "GraphicControlExtension").apply {
                    setAttribute("disposalMethod", "doNotDispose")
                    setAttribute("userInputFlag", "FALSE")
                    setAttribute("transparentColorFlag", "TRUE")
                    setAttribute("delayTime", centesimos[n].toString())
                    setAttribute("transparentColorIndex", TRANSPARENTE.toString())
                }
                filho(raiz, "ImageDescriptor").apply {
                    setAttribute("imageLeftPosition", x0.toString())
                    setAttribute("imageTopPosition", y0.toString())
                    setAttribute("imageWidth", w.toString())
                    setAttribute("imageHeight", h.toString())
                    setAttribute("interlaceFlag", "FALSE")
                }
                if (n == 0) {
                    // NETSCAPE2.0: repetir para sempre.
                    val repetir = IIOMetadataNode("ApplicationExtension")
                    repetir.setAttribute("applicationID", "NETSCAPE")
                    repetir.setAttribute("authenticationCode", "2.0")
                    repetir.userObject = byteArrayOf(1, 0, 0)
                    filho(raiz, "ApplicationExtensions").appendChild(repetir)
                }
                meta.setFromTree(formato, raiz)
                escritor.writeToSequence(IIOImage(img, null, meta), null)
                anterior = atual
            }
            escritor.endWriteSequence()
        }
        escritor.dispose()
    }

    /** O tamanho da tela do GIF e a paleta de todos os quadros. */
    private fun metadadosDoArquivo(escritor: javax.imageio.ImageWriter, largura: Int, altura: Int, paleta: List<Int>): javax.imageio.metadata.IIOMetadata {
        val meta = escritor.getDefaultStreamMetadata(null)
        val formato = meta.nativeMetadataFormatName
        val raiz = meta.getAsTree(formato) as IIOMetadataNode
        filho(raiz, "LogicalScreenDescriptor").apply {
            setAttribute("logicalScreenWidth", largura.toString())
            setAttribute("logicalScreenHeight", altura.toString())
            setAttribute("colorResolution", "8")
            setAttribute("pixelAspectRatio", "0")
        }
        val tabela = filho(raiz, "GlobalColorTable")
        while (tabela.hasChildNodes()) tabela.removeChild(tabela.firstChild)
        tabela.setAttribute("sizeOfGlobalColorTable", "256")
        tabela.setAttribute("backgroundColorIndex", "0")
        tabela.setAttribute("sortFlag", "FALSE")
        for (i in 0 until 256) {
            val c = paleta.getOrElse(i) { 0 }
            tabela.appendChild(
                IIOMetadataNode("ColorTableEntry").apply {
                    setAttribute("index", i.toString())
                    setAttribute("red", (c shr 16 and 0xFF).toString())
                    setAttribute("green", (c shr 8 and 0xFF).toString())
                    setAttribute("blue", (c and 0xFF).toString())
                },
            )
        }
        meta.setFromTree(formato, raiz)
        return meta
    }

    /** As 255 cores mais usadas em todos os quadros (sem o alfa). */
    private fun paleta(quadros: List<IntArray>): List<Int> {
        val contagem = HashMap<Int, Int>()
        for (q in quadros) for (c in q) contagem.merge(c and 0xFFFFFF, 1, Int::plus)
        return contagem.entries.sortedByDescending { it.value }.take(TRANSPARENTE).map { it.key }
    }

    private fun maisParecida(paleta: List<Int>, c: Int): Int {
        val r = c shr 16 and 0xFF
        val g = c shr 8 and 0xFF
        val b = c and 0xFF
        var melhor = 0
        var menor = Int.MAX_VALUE
        for ((i, p) in paleta.withIndex()) {
            val dr = r - (p shr 16 and 0xFF)
            val dg = g - (p shr 8 and 0xFF)
            val db = b - (p and 0xFF)
            // O olho vê mais diferença no verde, depois no vermelho.
            val d = 3 * dr * dr + 4 * dg * dg + 2 * db * db
            if (d < menor) {
                menor = d
                melhor = i
            }
        }
        return melhor
    }

    private fun filho(raiz: IIOMetadataNode, nome: String): IIOMetadataNode {
        for (i in 0 until raiz.length) {
            val n = raiz.item(i)
            if (n.nodeName.equals(nome, ignoreCase = true)) return n as IIOMetadataNode
        }
        return IIOMetadataNode(nome).also { raiz.appendChild(it) }
    }
}
