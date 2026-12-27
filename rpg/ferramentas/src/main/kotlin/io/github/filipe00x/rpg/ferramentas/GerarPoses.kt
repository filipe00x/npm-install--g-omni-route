package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.CorpoDaLuta
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Movimentos
import java.awt.image.BufferedImage
import java.io.File

/** Uma imagem do jogo ampliada, com um fundo de grama. */
private fun ampliada(img: Imagem, vezes: Int): BufferedImage {
    val b = BufferedImage(img.largura * vezes, img.altura * vezes, BufferedImage.TYPE_INT_ARGB)
    for (y in 0 until b.height) for (x in 0 until b.width) b.setRGB(x, y, img[x / vezes, y / vezes])
    return b
}

/** O herói de exemplo de cada tipo de arma: metade com elmo, metade com o cabelo à mostra. */
private fun exemplo(i: Int, t: TipoDeArma, inicial: Boolean): Pair<Aparencia, Equipamento> {
    val aparencia = Aparencia(
        "Teste", genero = if (i % 2 == 0) Genero.HEROI else Genero.HEROINA,
        penteado = if (i % 2 == 0) Penteado.ESPETADO else Penteado.RABO, cabelo = CorDoCabelo.entries[i % 8],
        roupa = RoupaInicial.entries[i % 3],
    )
    val arma = Arma.entries.filter { it.tipo == t }.let { it[(i * 2 + 1) % it.size] }
    if (inicial) return aparencia to Equipamento(arma = Empunhada(arma, Tier.T1))
    return aparencia to Equipamento.completo(conjuntoDa(t), Tier.T4, arma)
}

/** `run --args="poses pasta [nome da arma…]"`: o herói da luta em cada movimento, quadro a quadro, para conferir. */
internal fun gerarPoses(destino: File, armas: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val grama = Cor.rgb(0x4C9E44)
    val escolhidas = if (armas.isEmpty()) TipoDeArma.entries.map { t -> Arma.entries.first { it.tipo == t && it != Arma.FORCADO } } + Arma.FORCADO else armas.map { Arma.valueOf(it) }
    for ((i, arma) in escolhidas.withIndex()) {
        val inicial = i % 2 == 0
        val (aparencia, base) = exemplo(i, arma.tipo, inicial)
        val eq = Equipamento(base.cabeca, base.peito, base.pes, base.capa, Empunhada(arma, if (inicial) Tier.T1 else Tier.T4))
        val corpo = CorpoDaLuta(aparencia, eq)
        val a = AtaqueDaArma.de(arma)
        val f = a.familia
        val linhas = ArrayList<List<PoseDaLuta>>()
        for (n in 1..3) {
            val m = Movimentos.golpe(a, n)
            val fim = m.quadros.toInt()
            // Todos os quadros do começo e, depois do golpe, um sim e um não.
            linhas += ((0..7) + (9..fim step 2)).take(13).map { m.em(it.toFloat()) }
        }
        linhas += List(8) { Movimentos.correndo(f, it * 0.785f, false) } + List(4) { Movimentos.correndo(f, it * 1.57f, true) }
        linhas += List(8) { Movimentos.esquivando(f, it / 7f, false) } + List(4) { Movimentos.apanhando(f, it / 3f) }
        linhas += List(3) { Movimentos.parado(f, it * 0.35f) } + List(4) { Movimentos.bebendo(f, it / 4f) } + List(3) { Movimentos.vitoria(f, it * 0.2f) } + List(3) { Movimentos.caindo(f, 0.4f + it * 0.3f) }
        val img = Imagem(56 * 13, 56 * linhas.size).also { it.preencher(grama) }
        val p = Pincel(img)
        for ((l, poses) in linhas.withIndex()) for ((c, pose) in poses.withIndex()) {
            corpo.figura(pose).desenhar(p, 56 * c + 24 + pose.avanca.toInt(), 56 * l + 46 - pose.pulo.toInt(), false)
        }
        salvar(ampliada(img, 3), File(destino, "mov-${arma.name.lowercase()}.png"))
        // Os gestos das habilidades: um por linha, em 13 instantes; o do contato fica numa casa mais clara.
        for ((parte, gestos) in GestoDaLuta.entries.chunked(11).withIndex()) {
            val folha = Imagem(56 * 13, 56 * gestos.size).also { it.preencher(grama) }
            val q = Pincel(folha)
            for ((l, gesto) in gestos.withIndex()) {
                val m = Movimentos.gesto(gesto, f)
                val quadros = ((0..gesto.contato + 3) + (gesto.contato + 5..gesto.quadros step 2)).let { todos -> if (todos.size <= 13) todos else List(13) { todos[it * (todos.size - 1) / 12] } }
                for ((c, quadro) in quadros.withIndex()) {
                    if (quadro == gesto.contato) q.retangulo(56 * c, 56 * l, 56, 56, Cor.rgb(0x78C468))
                    val pose = m.em(quadro.toFloat())
                    corpo.figura(pose).desenhar(q, 56 * c + 24 + pose.avanca.toInt(), 56 * l + 46 - pose.pulo.toInt(), false)
                }
                q.texto(gesto.name.replace('_', ' '), 2, 56 * l + 1, Paleta.BRANCO, Fontes.mini)
            }
            salvar(ampliada(folha, 3), File(destino, "ges-${arma.name.lowercase()}-$parte.png"))
        }
    }
}
