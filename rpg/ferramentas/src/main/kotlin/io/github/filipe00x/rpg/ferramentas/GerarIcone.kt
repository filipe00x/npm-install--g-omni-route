package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.gfx.Sprite
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/*
 * O ícone do app: o rosto do herói dos exemplos, de espada no ombro, ampliado sem suavizar. É a frente de
 * um ícone adaptativo (o fundo é a cor do painel do jogo, em app/src/main/res/values/colors.xml), em
 * todas as densidades do Android.
 */

/** As densidades do Android e quantos pixels cada dp vale nelas. */
private val DENSIDADES = listOf("mdpi" to 1.0, "hdpi" to 1.5, "xhdpi" to 2.0, "xxhdpi" to 3.0, "xxxhdpi" to 4.0)

/** A frente de um ícone adaptativo tem 108 dp; o que importa fica no círculo do meio, de 66 dp. */
private const val LADO_DP = 108
private const val DESENHO_DP = 64

/** O recorte do herói: a cabeça e os ombros, num quadrado deste lado (em pixels do desenho). */
private const val RECORTE = 24

fun gerarIcones(pastaRes: File) {
    val heroi = Heroi.grande(
        Aparencia("Caio", TomDePele.MORENA, CorDoCabelo.RUIVO, RoupaInicial.LENHADOR),
        Equipamento(),
    )
    val (x0, y0) = recorteDoRosto(heroi)
    for ((densidade, fator) in DENSIDADES) {
        val lado = (LADO_DP * fator).toInt()
        val k = maxOf(1, (DESENHO_DP * fator / RECORTE).toInt())
        val img = BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB)
        val inicioX = (lado - RECORTE * k) / 2
        val inicioY = (lado - RECORTE * k) / 2
        for (y in 0 until RECORTE * k) for (x in 0 until RECORTE * k) {
            val sx = x0 + x / k
            val sy = y0 + y / k
            if (sx !in 0 until heroi.largura || sy !in 0 until heroi.altura) continue
            val cor = heroi[sx, sy]
            if ((cor ushr 24) == 0) continue
            img.setRGB(inicioX + x, inicioY + y, cor)
        }
        val pasta = File(pastaRes, "mipmap-$densidade").apply { mkdirs() }
        val arquivo = File(pasta, "ic_launcher_frente.png")
        ImageIO.write(img, "png", arquivo)
        println("  ${arquivo.path} (${lado}×$lado, ${k}×)")
    }
}

/** O canto do recorte: um pouco acima do topo da cabeça, com a cabeça no meio. */
private fun recorteDoRosto(s: Sprite): Pair<Int, Int> {
    fun opaco(x: Int, y: Int) = (s[x, y] ushr 24) != 0
    val linhas = (0 until s.altura).filter { y -> (0 until s.largura).any { opaco(it, y) } }
    val topo = linhas.first()
    // O meio da cabeça: entre a primeira e a última coluna pintada nas 14 linhas abaixo do topo.
    val colunas = (topo until minOf(s.altura, topo + 14)).flatMap { y -> (0 until s.largura).filter { opaco(it, y) } }
    val meio = (colunas.min() + colunas.max() + 1) / 2
    return (meio - RECORTE / 2) to (topo - 2)
}
