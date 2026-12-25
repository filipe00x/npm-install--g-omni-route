package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.PerfilDoPiloto
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.jogo.BandoNoMapa
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Enredo
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.jogo.Passo
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Toque
import kotlin.math.abs
import kotlin.math.hypot

/**
 * O jogo jogado sozinho até uma luta: o herói anda, lê o que aparecer, responde "Lutar" e luta como o [Piloto]. O
 * jogador de verdade pensa um pouco antes de cada toque, e ele também.
 */
private class FilmeAteALuta(private val j: Jogo) : Filme {
    override val jogo get() = j
    private var pensando = 0f

    init {
        val piloto = Piloto(perfil = PerfilDoPiloto.MEDIO)
        j.autoLuta = { b -> piloto.comando(b) }
    }

    override fun andar(segundos: Float) {
        j.quadro()
        if (j.falaNoMapa != null) {
            pensando += segundos
            if (pensando > LEITURA) {
                pensando = 0f
                if (!(j.perguntaNoMapa && j.tocarEm(Toque.Opcao(0)))) j.tocarEm(Toque.Confirmar)
            }
        } else {
            pensando = 0f
        }
        j.atualizar(segundos)
    }

    override fun quadro(real: Boolean): Imagem = junto(j.quadro(), j.ap, real)

    private companion object {
        const val LEITURA = 1.6f
    }
}

/** Uma arma de cada tier, para o herói destas cenas não ir de forcado a uma luta de nível 100. */
private fun Partida.prontoPara(nivel: Int): Partida = apply {
    this.nivel = nivel
    val tier = Tier.entries.last { Forca.nivelMinimo(it) <= nivel }
    equipamento = Equipamento.completo(conjuntoDa(Arma.ESPADA_LONGA.tipo), tier, Arma.ESPADA_LONGA)
    vida = vidaMax
}

/**
 * `missao:bosque.lobos`: o herói chega andando ao lugar de uma missão aceita, com as paradas dela já feitas, vê os
 * monstros, lê a chegada e luta.
 */
internal fun chegadaDaMissao(id: String): CenaAnimada {
    val m = Missoes.missao(id) ?: error("Não existe a missão $id")
    val regiao = m.encontro.regiao
    return CenaAnimada("missao-${id.replace('.', '-')}", 16f, List(35) { 0.45f * (it + 1) }) { ap, partida ->
        val p = partida().prontoPara(m.encontro.nivel ?: regiao.niveis.first)
        p.marcos += m.marcoAceita
        for (i in m.paradas.indices) p.marcos += m.marcoDaParada(i)
        p.passo = if (m.principal) Enredo.PASSOS.first { it is Passo.Livre && it.ate == regiao.marcoDoChefe }.id else "fim"
        val (c, l) = longeDaLuta(m.mapa, m.coluna, m.linha, m.encontro.zonaColuna, m.encontro.zonaLinha)
        val j = noMapa(ap, p, m.mapa, c, l, espera = 1.5f)
        j.exploracaoAgora!!.andarAte(m.coluna.toInt(), m.linha.toInt())
        FilmeAteALuta(j)
    }
}

/** `bando:bosque.lobos`: um bando do mapa vê o herói, corre atrás dele e a luta começa. */
internal fun encontroComBando(id: String): CenaAnimada {
    val (regiao, bando) = Regiao.entries.firstNotNullOfOrNull { r -> Bandos.da(r).firstOrNull { it.id == id }?.let { r to it } } ?: error("Não existe o bando $id")
    return CenaAnimada("bando-${id.replace('.', '-')}", 14f, List(30) { 0.45f * (it + 1) }) { ap, partida ->
        val (mapa, zona) = Mapas.TODOS.filter { it.regiao == regiao }.firstNotNullOf { r -> r.mapa.zonas.firstOrNull { it.nome in bando.zonas }?.let { r.mapa to it } }
        val campo = Campo.de(mapa)
        val livres = (zona.linha until zona.linha + zona.altura).flatMap { l -> (zona.coluna until zona.coluna + zona.largura).map { c -> c to l } }
            .filter { (c, l) -> (0..5).all { campo.livre(c + it, l) } }
        val meioC = zona.coluna + zona.largura / 2
        val meioL = zona.linha + zona.altura / 2
        val (c, l) = livres.minByOrNull { (c, l) -> abs(c - meioC) + abs(l - meioL) } ?: error("A zona ${zona.nome} não tem lugar para o bando $id")
        val nivel = maxOf(bando.nivelMinimo, zona.niveis?.first ?: regiao.niveis.first)
        val j = noMapa(ap, partida().prontoPara(nivel).apply { passo = "fim" }, mapa.id, c, l, espera = 1.5f)
        val ex = j.exploracaoAgora!!
        ex.bandos += BandoNoMapa(bando, nivel, c + 5, l, 1)
        FilmeAteALuta(j)
    }
}

/** Um lugar livre a uns seis tiles da luta, do lado de onde o herói vem: ele olha para os monstros enquanto chega. */
private fun longeDaLuta(id: String, coluna: Float, linha: Float, zonaColuna: Float, zonaLinha: Float): Pair<Int, Int> {
    val mapa = Mapas.TODOS.first { it.id == id }.mapa
    val campo = Campo.de(mapa)
    val dc = coluna - zonaColuna
    val dl = linha - zonaLinha
    val tamanho = hypot(dc, dl).coerceAtLeast(0.1f)
    val alvoC = coluna + dc / tamanho * 6f
    val alvoL = linha + dl / tamanho * 6f
    return (0 until mapa.terreno.linhas).flatMap { l -> (0 until mapa.terreno.colunas).map { c -> c to l } }
        .filter { (c, l) -> campo.livre(c, l) && campo.linhaDeTiro(c * 16f + 8f, l * 16f + 8f, coluna * 16f, linha * 16f) == null }
        .minByOrNull { (c, l) -> hypot(c + 0.5f - alvoC, l + 0.5f - alvoL) } ?: (coluna.toInt() to linha.toInt())
}
