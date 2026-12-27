package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.IconesDasHabilidades
import io.github.filipe00x.rpg.telas.TelaLuta
import java.awt.image.BufferedImage
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

/** Uma célula da folha: quantos pixels do mapa ela mostra, e quantos pixels da folha cada um vira. */
private const val LARGO = 112
private const val ALTO = 84
private const val VEZES = 3
private const val COLUNAS = 6
private const val LINHAS = 7

/**
 * `run --args="sequencia pasta [golpes|simples|forte|ult] ARMA…"`: a luta do celular quadro a quadro, de perto, com o
 * herói batendo em três monstros parados. É a folha para conferir cada animação: a pose, o rastro, o acerto e o que sobra.
 */
internal fun gerarSequencias(destino: File, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val quais = pedidos.filter { it in setOf("golpes", "simples", "forte", "ult") }.ifEmpty { listOf("golpes") }
    val inicial = "inicial" in pedidos
    val ap = Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48)
    for (nome in pedidos.filter { it.uppercase() == it }) for (qual in quais) {
        val arma = Arma.valueOf(nome)
        val tela = sequenciaDe(arma, inicial)
        val b = tela.batalha
        val h = b.heroi
        // Chega ao alcance e espera a câmera parar.
        val alvo = b.inimigos.first()
        var andou = 0
        while (andou < 150 && (abs(alvo.x - h.x) > h.ataque.alcance * 0.8f + alvo.raio && qual == "golpes" || b.relogio < 1f)) {
            val vai = abs(alvo.x - h.x) > h.ataque.alcance.coerceAtMost(76f) * 0.8f + alvo.raio
            passo(tela, Comando(dx = if (vai) 1f else 0f, alvo = alvo))
            andou++
        }
        // O 1º golpe da sequência começa agora.
        var espera = 0
        while (espera < 200 && qual == "golpes" && !(b.golpeDoHeroi?.posicao == 1 && b.golpeQuadro == 0)) {
            passo(tela, Comando(alvo = alvo))
            espera++
        }
        val total = if (qual == "golpes") (h.ataque.cadencia * 3 * 30f).roundToInt() + 6 else if (qual == "ult") 110 else 42
        val salto = ((total + COLUNAS * LINHAS - 1) / (COLUNAS * LINHAS)).coerceAtLeast(1)
        val folha = BufferedImage(COLUNAS * (LARGO * VEZES + 4), LINHAS * (ALTO * VEZES + 4), BufferedImage.TYPE_INT_RGB)
        val meioX = (h.x + alvo.x) / 2f
        val meioY = h.y - 14f
        for (i in 0 until COLUNAS * LINHAS) {
            val foto = tela.compor(ap)
            val (camX, camY) = tela.noMapa(ap, 0f, 0f)
            val cx = (meioX - camX) * ap.escalaDaLuta
            val cy = (meioY - camY) * ap.escalaDaLuta
            val e = ap.escalaDaLuta.toFloat() / VEZES
            for (y in 0 until ALTO * VEZES) for (x in 0 until LARGO * VEZES) {
                val fx = (cx + (x - LARGO * VEZES / 2) * e).toInt()
                val fy = (cy + (y - ALTO * VEZES / 2) * e).toInt()
                if (foto.dentro(fx, fy)) folha.setRGB(i % COLUNAS * (LARGO * VEZES + 4) + x, i / COLUNAS * (ALTO * VEZES + 4) + y, foto[fx, fy])
            }
            repeat(salto) { k ->
                val primeiro = i == 0 && k == 0
                passo(tela, Comando(alvo = alvo, simples = primeiro && qual == "simples", forte = primeiro && qual == "forte", ult = primeiro && qual == "ult"))
            }
        }
        salvar(folha, File(destino, "seq-$qual-${arma.name.lowercase()}.png"))
    }
}

private fun passo(tela: TelaLuta, c: Comando) {
    tela.batalha.passo(1f / 30f, c)
    tela.acompanhar(1f / 30f)
}

/** Um herói descansado, com a [arma], na frente de três bonecos de treino que não caem. */
private fun sequenciaDe(arma: Arma, inicial: Boolean): TelaLuta {
    val tipo = arma.tipo
    val eq = if (inicial) Equipamento(arma = Empunhada(arma)) else Equipamento.completo(conjuntoDa(tipo), Tier.T3, arma)
    val x = 30 * 16f
    val y = 25 * 16f + 8f
    // Quem atira fica longe, para o tiro aparecer no caminho.
    val d = if (AtaqueDaArma.de(arma).alcance >= 60f) 32f else 0f
    val h = Lutador("Teste", 28, tipo, vidaMax = 4000, magiaMax = 60, x = x, y = y, arma = arma)
    h.energia = Energia.MAXIMA
    val b = Batalha(
        ValeDoTrigo.mapa, h,
        listOf(Inimigo(Especie.BONECO, x + d + 44f, y, nivel = 60), Inimigo(Especie.BONECO, x + d + 58f, y - 20f, nivel = 60), Inimigo(Especie.BONECO, x + d + 56f, y + 18f, nivel = 60)),
        zonaX = x + d + 26f, zonaY = y, semente = 5,
    )
    val m = Montagem.inicial(tipo)
    val ult = Habilidades.ultDa(arma)
    return TelaLuta(
        b, Aparencia("Teste"), eq, tipo.classe,
        HabilidadeNoBotao(m.simples.nome, IconesDasHabilidades.de(m.simples)), HabilidadeNoBotao(m.forte.nome, IconesDasHabilidades.de(m.forte)),
        HabilidadeNoBotao(ult.nome, IconesDasHabilidades.de(ult)), HabilidadeNoBotao("", Interface.ARMADURA),
    )
}
