package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.jogo.Encontro
import io.github.filipe00x.rpg.jogo.Progressao
import io.github.filipe00x.rpg.mundo.MapaRegiao

/** As 4 peças da [linha] e a arma do [tipo], todas no tier de par do [nivel]. */
internal fun atributosDePar(nivel: Int, tipo: TipoDeArma, linha: LinhaDeArmadura): Atributos {
    val tier = Paridade.tier(nivel)
    var total = Forca.daArma(tipo, tier)
    for (e in listOf(Espaco.CABECA, Espaco.PEITO, Espaco.PES, Espaco.CAPA)) total += Forca.daArmadura(linha, e, tier)
    return total
}

/**
 * Um herói de teste no [nivel], com a arma do [tipo] e a armadura da [linha] no tier de par, montado com as
 * contas de [Progressao] como o jogo monta. Sem [montagem], usa as duas habilidades da própria arma ([arma], ou a
 * primeira do tipo).
 */
internal fun heroiDePar(
    nivel: Int,
    tipo: TipoDeArma,
    linha: LinhaDeArmadura,
    montagem: Montagem = Montagem.DA_ARMA,
    x: Float = 0f,
    y: Float = 0f,
    arma: Arma? = null,
): Lutador {
    val eq = atributosDePar(nivel, tipo, linha)
    val magiaMax = Progressao.magiaMaxima(nivel, eq)
    return Lutador(
        "Teste", nivel, tipo,
        vidaMax = Progressao.vidaMaxima(nivel, eq),
        magiaMax = magiaMax,
        x = x, y = y,
        simples = montagem.simples,
        forte = montagem.forte,
        forca = Progressao.forca(nivel, tipo, eq),
        defesa = Progressao.defesa(eq, nivel),
        resistencia = Progressao.resistencia(eq, nivel),
        chanceDeCritico = Progressao.critico(eq),
        velocidade = Progressao.velocidade(eq),
        recargaDaEsquiva = Progressao.recargaDaEsquiva(eq),
        arma = arma,
    ).also { it.magia = magiaMax / 2 }
}

/** Como uma luta de teste acabou. [dano] é a vida perdida em % da vida máxima (passa de 100 com as poções). */
internal class ResultadoDaLuta(
    val venceu: Boolean,
    val segundos: Float,
    val dano: Float,
    val pocoes: Int,
    val ults: Int,
    val esquivas: Int,
    val perfeitas: Int,
    val golpesLevados: Int,
)

/**
 * Joga uma luta inteira com o [Piloto] do [perfil], sem poder fugir, até alguém cair ou passar [maximo]
 * segundos. A mesma [semente] dá sempre a mesma luta.
 */
internal fun lutar(
    mapa: MapaRegiao,
    heroi: Lutador,
    monstros: List<Inimigo>,
    perfil: PerfilDoPiloto,
    semente: Int,
    zonaX: Float = heroi.x,
    zonaY: Float = heroi.y,
    maximo: Float = 400f,
    ritmo: Ritmo = Ritmo.VALE,
    escalaDosAvisos: Float = 1f,
): ResultadoDaLuta {
    val b = Batalha(
        mapa, heroi, monstros, zonaX, zonaY, semente = semente, podeFugir = false,
        ritmo = ritmo, escalaDosAvisos = escalaDosAvisos,
    )
    val piloto = Piloto(perfil = perfil, semente = semente)
    while (!b.acabou && b.tempo < maximo) b.passo(Batalha.PASSO, piloto.comando(b))
    val e = b.estatisticas
    return ResultadoDaLuta(
        venceu = b.vitoria,
        segundos = e.tempoReal,
        dano = e.danoRecebido * 100f / heroi.vidaMax,
        pocoes = e.pocoes,
        ults = e.ults,
        esquivas = e.esquivas,
        perfeitas = e.perfeitas,
        golpesLevados = e.golpesLevados,
    )
}

/** A luta de um [Encontro] pronto, com o herói onde o encontro manda. */
internal fun lutar(encontro: Encontro, heroi: Lutador, perfil: PerfilDoPiloto, semente: Int, maximo: Float = 400f): ResultadoDaLuta {
    heroi.x = encontro.heroiColuna * TILE
    heroi.y = encontro.heroiLinha * TILE
    return lutar(
        encontro.mapa, heroi, encontro.inimigos(), perfil, semente,
        zonaX = encontro.zonaColuna * TILE, zonaY = encontro.zonaLinha * TILE, maximo = maximo,
        ritmo = Ritmo.da(encontro.regiao),
    )
}

/** A mediana (a média dos dois do meio, se forem pares). */
internal fun mediana(valores: List<Float>): Float {
    if (valores.isEmpty()) return 0f
    val v = valores.sorted()
    val meio = v.size / 2
    return if (v.size % 2 == 1) v[meio] else (v[meio - 1] + v[meio]) / 2f
}

/** Um grupo de lutas iguais com sementes diferentes, resumido. */
internal class Resumo(val lutas: List<ResultadoDaLuta>) {
    val vitorias: Float get() = lutas.count { it.venceu } * 100f / lutas.size
    val segundos: Float get() = mediana(lutas.map { it.segundos })
    val maisLonga: Float get() = lutas.maxOf { it.segundos }
    val dano: Float get() = mediana(lutas.map { it.dano })
    val pocoes: Float get() = mediana(lutas.map { it.pocoes.toFloat() })
    val ults: Float get() = mediana(lutas.map { it.ults.toFloat() })
    val perfeitas: Float get() = mediana(lutas.map { it.perfeitas.toFloat() })
}

/** Quantas sementes cada perfil joga nos testes com limites: mais para o MÉDIO, que é o jogador de referência. */
internal fun sementesDo(perfil: PerfilDoPiloto): Int = if (perfil == PerfilDoPiloto.MEDIO) 16 else 6

/** Joga [sementes] lutas montadas por [luta] (que recebe a semente) e resume. */
internal fun varias(sementes: Int, luta: (Int) -> ResultadoDaLuta): Resumo = Resumo((1..sementes).map { luta(it * 7919 + 13) })
