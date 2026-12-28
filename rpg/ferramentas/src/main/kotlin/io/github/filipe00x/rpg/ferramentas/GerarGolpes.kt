package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.jogo.BandoNoMapa
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.mundo.ValeDoTrigo

/** O nível do herói destas lutas, e quanto os monstros têm a mais: eles aguentam a ult e ainda sobram. */
private const val NIVEL = 28
private const val A_MAIS = 14

/** Uma armadura que combina com a classe de cada arma. */
internal fun conjuntoDa(t: TipoDeArma): Conjunto = when (t) {
    TipoDeArma.ESPADA -> Conjunto.CAVALEIRO
    TipoDeArma.LANCA -> Conjunto.VANGUARDA
    TipoDeArma.MACHADO -> Conjunto.DRAGONARIO
    TipoDeArma.MARTELO -> Conjunto.LUNAR
    TipoDeArma.ARCO -> Conjunto.RASTREADOR
    TipoDeArma.BESTA -> Conjunto.CORSARIO
    TipoDeArma.ADAGAS -> Conjunto.NOMADE
    TipoDeArma.CAJADO -> Conjunto.ARQUIMAGO
    TipoDeArma.CETRO -> Conjunto.SABIO
    TipoDeArma.GRIMORIO -> Conjunto.CREPUSCULO
}

/**
 * Uma luta de verdade com a [arma], do jeito que o jogador vê: ele chega perto, bate com ela, usa as duas habilidades
 * dela e, com a barra cheia, solta a ult. Quem joga é o [Piloto].
 */
internal fun lutaCom(arma: Arma) = CenaAnimada(
    "arma-${arma.name.lowercase().replace('_', '-')}", 8f,
    listOf(0.6f, 1.0f, 1.1f, 1.2f, 1.3f, 1.4f, 1.55f, 1.7f, 1.9f, 2.1f, 2.25f, 2.4f, 2.55f, 2.7f, 2.9f, 3.2f, 4.4f, 5.2f, 5.6f, 6.0f),
) { ap, partida ->
    val p = partida().apply {
        nivel = NIVEL
        equipamento = Equipamento.completo(conjuntoDa(arma.tipo), Tier.T3, arma)
        vida = vidaMax
        energia = Energia.MAXIMA
    }
    val j = noMapa(ap, p, ValeDoTrigo.ID, 30, 25)
    val ex = j.exploracaoAgora!!
    ex.bandos += BandoNoMapa(Bandos.DO_VALE.first { it.id == "ronda" }, NIVEL + A_MAIS, ex.heroi.coluna + 3, ex.heroi.linha, 1)
    var t = 0f
    while (!j.emLuta && t < 8f) {
        j.quadro()
        j.atualizar(1f / 30f)
        t += 1f / 30f
    }
    check(j.emLuta) { "A luta não começou: ${j.nomeDoModo}" }
    // A passagem de tela, que segura a luta até ela aparecer.
    repeat(36) {
        j.quadro()
        j.atualizar(1f / 30f)
    }
    j.autoLuta = mostrar(simplesEm = 0.9f, forteEm = 2f, ultEm = 4f)
    FilmeDoJogo(j)
}

/**
 * Joga como o [Piloto], mas com hora marcada: a habilidade simples aos [simplesEm] segundos, a forte aos [forteEm] e a
 * ult aos [ultEm], sempre no monstro mais perto.
 */
private fun mostrar(simplesEm: Float, forteEm: Float, ultEm: Float): (Batalha) -> Comando {
    val piloto = Piloto()
    var comecou = -1f
    // Quantos passos faz que ele apertou a ult: ela mira sozinha, e ele fica parado para a abertura e a cena aparecerem inteiras.
    var passos = 0
    var simples = false
    var forte = false
    return { b ->
        if (comecou < 0f) comecou = b.tempo
        if (passos > 0) passos++
        val h = b.heroi
        val alvo = b.inimigos.filter { it.vivo }.minByOrNull { (it.x - h.x) * (it.x - h.x) + (it.y - h.y) * (it.y - h.y) }
        val c = piloto.comando(b)
        val agora = b.tempo - comecou
        // Cada botão fica apertado até a habilidade sair.
        if (h.faltaSimples > 0f) simples = true
        if (h.faltaForte > 0f) forte = true
        when {
            passos in 1..75 -> Comando.NADA
            agora >= ultEm && h.energia >= Energia.MAXIMA -> Comando(ult = true).also { passos = 1 }
            agora >= forteEm && !forte -> Comando(c.dx, c.dy, alvo = alvo, forte = true)
            agora >= simplesEm && !simples -> Comando(c.dx, c.dy, alvo = alvo, simples = true)
            else -> Comando(c.dx, c.dy, c.esquivar, alvo = alvo)
        }
    }
}
