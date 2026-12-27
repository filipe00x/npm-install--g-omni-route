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
import kotlin.math.atan2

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
 * Uma luta de verdade com a [arma], do jeito que o jogador vê: ele chega perto, bate com ela por alguns segundos e, com
 * a barra cheia, solta a ult dela. Quem joga é o [Piloto].
 */
internal fun lutaCom(arma: Arma) = CenaAnimada(
    "arma-${arma.name.lowercase().replace('_', '-')}", 8f,
    listOf(0.5f, 0.8f, 1.0f, 1.15f, 1.3f, 1.45f, 1.6f, 1.8f, 2.0f, 2.3f, 2.6f, 3.3f, 3.6f, 3.9f, 4.2f, 4.4f, 4.6f, 4.8f, 5.1f, 5.5f),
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
    j.autoLuta = mostrar(ultEm = 3f)
    FilmeDoJogo(j)
}

/** Joga como o [Piloto], sem habilidades, e aos [ultEm] segundos solta a ult no monstro mais perto. */
private fun mostrar(ultEm: Float): (Batalha) -> Comando {
    val piloto = Piloto()
    var comecou = -1f
    // Quantos passos faz que ele apertou a ult: primeiro mira no alvo, depois fica parado, para ela aparecer inteira.
    var passos = 0
    return { b ->
        if (comecou < 0f) comecou = b.tempo
        if (passos > 0) passos++
        val h = b.heroi
        val alvo = b.inimigos.filter { it.vivo }.minByOrNull { (it.x - h.x) * (it.x - h.x) + (it.y - h.y) * (it.y - h.y) }
        val c = piloto.comando(b)
        when {
            alvo != null && passos in 1..10 -> Comando(alvo = alvo, mira = atan2(alvo.y - h.y, alvo.x - h.x))
            passos in 1..60 -> Comando.NADA
            b.tempo - comecou >= ultEm && h.energia >= Energia.MAXIMA -> Comando(ult = true, alvo = alvo).also { passos = 1 }
            else -> Comando(c.dx, c.dy, c.esquivar, alvo = alvo)
        }
    }
}
