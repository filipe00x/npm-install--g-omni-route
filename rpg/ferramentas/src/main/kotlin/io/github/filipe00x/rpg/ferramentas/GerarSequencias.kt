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
import io.github.filipe00x.rpg.combate.EspacoDeHabilidade
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.HabilidadeDaClasse
import io.github.filipe00x.rpg.combate.HabilidadeDeLuta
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

/** Os instantes da folha da ult na tela inteira: na carga, desde o toque; depois, desde o disparo. */
private val NA_CARGA = listOf(0.07f, 0.2f, 0.45f, 0.7f, 0.9f, 1.05f, 1.2f)
private val NO_DISPARO = listOf(0.034f, 0.07f, 0.1f, 0.17f, 0.25f, 0.35f, 0.5f, 0.7f, 1f, 1.4f, 2f)

/**
 * `run --args="ults pasta ARMA… [relogio] [3,7]"`: a ult na tela inteira do aparelho, do toque ao que sobra no chão, um
 * quadro em cada instante de [NA_CARGA] e de [NO_DISPARO].
 */
internal fun gerarUlts(destino: File, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val relogio = "relogio" in pedidos
    val ap = if (relogio) Aparelho.relogio(480) else Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48)
    val divide = if (relogio) 1.5f else 3.5f
    // `3,7,8`: também estes quadros da folha, no tamanho de verdade.
    val inteiros = pedidos.filter { it.first().isDigit() }.flatMap { p -> p.split(',').map { it.toInt() } }.toSet()
    val armas = pedidos.filter { it.uppercase() == it && it.first().isLetter() }.map { Arma.valueOf(it) }.ifEmpty { Arma.entries.toList() }
    for (arma in armas) {
        val tela = sequenciaDe(arma, false)
        val b = tela.batalha
        val alvo = b.inimigos.first()
        repeat(40) { passo(tela, Comando(dx = if (abs(alvo.x - b.heroi.x) > b.heroi.ataque.alcance.coerceAtMost(60f) * 0.8f + alvo.raio) 1f else 0f, alvo = alvo)) }
        val w = (ap.larguraPx / divide).toInt()
        val h = if (relogio) (ap.alturaPx / divide).toInt() else (1580 / divide).toInt()
        val total = NA_CARGA.size + NO_DISPARO.size
        val colunas = 6
        val folha = BufferedImage(colunas * (w + 4), (total + colunas - 1) / colunas * (h + 4), BufferedImage.TYPE_INT_RGB)
        fun fotografar(i: Int) {
            val foto = tela.compor(ap)
            if (inteiros.contains(i)) {
                val inteira = BufferedImage(foto.largura, foto.altura, BufferedImage.TYPE_INT_RGB)
                inteira.setRGB(0, 0, foto.largura, foto.altura, foto.pixels, 0, foto.largura)
                salvar(inteira, File(destino, "ult-${arma.name.lowercase()}-${"%02d".format(i)}${if (relogio) "-relogio" else ""}.png"))
            }
            for (y in 0 until h) for (x in 0 until w) {
                folha.setRGB(i % colunas * (w + 4) + x, i / colunas * (h + 4) + y, foto[((x + 0.5f) * divide).toInt(), ((y + 0.5f) * divide).toInt()])
            }
        }
        // Se a luta está parada num acerto, a ult espera ela voltar.
        var espera = 0
        do passo(tela, Comando(ult = true)) while (b.ultCarregando <= 0f && espera++ < 20)
        val comecou = b.relogio
        var i = 0
        while (b.ultCarregando > 0f && i < NA_CARGA.size) {
            if (b.relogio - comecou >= NA_CARGA[i] - 0.018f) fotografar(i++)
            passo(tela, Comando.NADA)
        }
        while (b.ultCarregando > 0f) passo(tela, Comando.NADA)
        i = NA_CARGA.size
        var t = 0f
        while (i < total && t < 3f) {
            if (t >= NO_DISPARO[i - NA_CARGA.size] - 0.034f) fotografar(i++)
            passo(tela, Comando.NADA)
            t += 1f / 30f
        }
        salvar(folha, File(destino, "ult-${arma.name.lowercase()}${if (relogio) "-relogio" else ""}.png"))
    }
}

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

/** Os quadros da luta (1/30 s) que entram na fila de cada habilidade, contados do toque no botão. */
private val NA_FILA = listOf(3, 5, 7, 9, 11, 13, 16, 20, 25, 31, 40, 55)

/** O pedaço do mapa de cada célula das filas. */
private const val FILA_LARGA = 100
private const val FILA_ALTA = 80

/**
 * `run --args="habilidades pasta [classe] ARMA…"`: as duas habilidades de cada arma (com `classe`, as seis da classe
 * dela), uma fila para cada uma, nos quadros de [NA_FILA]: `hab-<arma>.png`.
 */
internal fun gerarHabilidadesNaLuta(destino: File, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val ap = Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48)
    val vezes = 2
    val armas = pedidos.filter { it.uppercase() == it }.map { Arma.valueOf(it) }.ifEmpty { Arma.entries.toList() }
    for (arma in armas) {
        val quais: List<HabilidadeDeLuta> = if ("classe" in pedidos) Habilidades.daClasse(arma.tipo) else Habilidades.daArma(arma).let { listOf(it.simples, it.forte) }
        val folha = BufferedImage(NA_FILA.size * (FILA_LARGA * vezes + 4), quais.size * (FILA_ALTA * vezes + 4), BufferedImage.TYPE_INT_RGB)
        for ((n, hab) in quais.withIndex()) {
            // De longe, se ela alcança; senão, com os bonecos colados no herói.
            val fila = filaDaHabilidade(ap, arma, hab, vezes, colado = false) ?: filaDaHabilidade(ap, arma, hab, vezes, colado = true)
            if (fila == null) println("  ${arma.name}: ${hab.nome} não saiu") else folha.createGraphics().run {
                drawImage(fila, 0, n * (FILA_ALTA * vezes + 4), null)
                dispose()
            }
        }
        salvar(folha, File(destino, "hab-${if ("classe" in pedidos) "classe-" else ""}${arma.name.lowercase()}.png"))
    }
}

/** Os quadros de [NA_FILA] de uma habilidade, lado a lado; null se ela não saiu (o alvo longe demais). */
private fun filaDaHabilidade(ap: Aparelho, arma: Arma, hab: HabilidadeDeLuta, vezes: Int, colado: Boolean): BufferedImage? {
    val fila = BufferedImage(NA_FILA.size * (FILA_LARGA * vezes + 4), FILA_ALTA * vezes, BufferedImage.TYPE_INT_RGB)
    val simples = hab.espaco == EspacoDeHabilidade.SIMPLES
    val tela = sequenciaDe(arma, false, if (hab !is HabilidadeDaClasse) Montagem.DA_ARMA else if (simples) Montagem(simples = hab) else Montagem(forte = hab))
    val b = tela.batalha
    val h = b.heroi
    val alvo = b.inimigos.first()
    for (m in b.inimigos) m.amansar()
    h.vida = h.vidaMax / 2
    val perto = (if (colado) 14f else h.ataque.alcance.coerceAtMost(60f) * 0.8f) + alvo.raio
    repeat(36) { passo(tela, Comando(dx = if (abs(alvo.x - h.x) > perto) 1f else 0f, alvo = alvo)) }
    // Espera o golpe normal acabar, para a fila só ter a habilidade.
    var espera = 0
    while (b.golpeDoHeroi != null && espera < 40) passo(tela, Comando(dx = if (espera++ % 2 == 0) -0.01f else 0.01f, alvo = alvo))
    val meioX = (h.x + alvo.x) / 2f + 4f
    val meioY = h.y - 12f
    var i = 0
    for (q in 1..NA_FILA.last()) {
        passo(tela, Comando(alvo = alvo, simples = simples && q <= 2, forte = !simples && q <= 2))
        if (q == 3 && (if (simples) h.faltaSimples else h.faltaForte) <= 0f) return null
        if (q != NA_FILA[i]) continue
        val foto = tela.compor(ap)
        val (camX, camY) = tela.noMapa(ap, 0f, 0f)
        val e = ap.escalaDaLuta.toFloat() / vezes
        for (y in 0 until FILA_ALTA * vezes) for (x in 0 until FILA_LARGA * vezes) {
            val fx = ((meioX - camX) * ap.escalaDaLuta + (x - FILA_LARGA * vezes / 2) * e).toInt()
            val fy = ((meioY - camY) * ap.escalaDaLuta + (y - FILA_ALTA * vezes / 2) * e).toInt()
            if (foto.dentro(fx, fy)) fila.setRGB(i * (FILA_LARGA * vezes + 4) + x, y, foto[fx, fy])
        }
        i++
    }
    return fila
}

private fun passo(tela: TelaLuta, c: Comando) {
    tela.batalha.passo(1f / 30f, c)
    tela.acompanhar(1f / 30f)
}

/** Um herói descansado, com a [arma], na frente de três bonecos de treino que não caem. */
private fun sequenciaDe(arma: Arma, inicial: Boolean, montagem: Montagem = Montagem.DA_ARMA): TelaLuta {
    val tipo = arma.tipo
    val eq = if (inicial) Equipamento(arma = Empunhada(arma)) else Equipamento.completo(conjuntoDa(tipo), Tier.T3, arma)
    val x = 30 * 16f
    val y = 25 * 16f + 8f
    // Quem atira fica longe, para o tiro aparecer no caminho.
    val d = if (AtaqueDaArma.de(arma).alcance >= 60f) 32f else 0f
    val h = Lutador("Teste", 28, tipo, vidaMax = 4000, magiaMax = 60, x = x, y = y, simples = montagem.simples, forte = montagem.forte, arma = arma)
    h.energia = Energia.MAXIMA
    val b = Batalha(
        ValeDoTrigo.mapa, h,
        listOf(Inimigo(Especie.BONECO, x + d + 44f, y, nivel = 60), Inimigo(Especie.BONECO, x + d + 58f, y - 20f, nivel = 60), Inimigo(Especie.BONECO, x + d + 56f, y + 18f, nivel = 60)),
        zonaX = x + d + 26f, zonaY = y, semente = 5,
    )
    val ult = Habilidades.ultDa(arma)
    return TelaLuta(
        b, Aparencia("Teste"), eq, tipo.classe,
        HabilidadeNoBotao(h.simples.nome, IconesDasHabilidades.de(h.simples)), HabilidadeNoBotao(h.forte.nome, IconesDasHabilidades.de(h.forte)),
        HabilidadeNoBotao(ult.nome, IconesDasHabilidades.de(ult)), HabilidadeNoBotao("", IconesDasHabilidades.PEITO),
    )
}
