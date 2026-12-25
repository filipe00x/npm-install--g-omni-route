package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.IconesDasHabilidades
import io.github.filipe00x.rpg.telas.TelaLuta

/**
 * A luta de exemplo dos prints e do GIF, no campo de trigo do sul do Vale do Trigo. O herói, Espadachim de
 * nível 3, enfrenta um javali na estrada, um diabrete na cerca e um espantalho possuído, parado no meio do
 * trigo como um espantalho qualquer.
 *
 * Quem joga é o [Piloto]: ele esquiva no último instante (a esquiva perfeita) e usa as habilidades na hora
 * certa. Para onde ele anda vem das [ORDENS]: espera o javali investir, entra no trigo para se esconder e
 * sai dele em emboscada. A luta é sempre a mesma (a semente da sorte é fixa), então os prints de cada
 * instante e o GIF mostram a mesma luta.
 */
internal object LutaDeExemplo {
    /** Passos por segundo da simulação. O GIF usa um de cada dois. */
    const val FPS = 30

    /** Até onde a luta pode ir; ela acaba antes, com a vitória. */
    const val DURACAO = 16f

    /** Segundos que o GIF continua depois da vitória, com as moedas voando. */
    const val DEPOIS_DA_VITORIA = 2f

    /** A energia que sobrou da luta anterior (ela não zera entre as lutas). */
    const val ENERGIA_INICIAL = 20

    /** O herói dos exemplos com a espada longa e o peito do cavaleiro. */
    val EQUIPAMENTO = Equipamento(
        peito = Vestido(Conjunto.CAVALEIRO, Tier.T2),
        pes = Vestido(Conjunto.BATEDOR, Tier.T1),
        arma = Empunhada(Arma.ESPADA_LONGA, Tier.T2),
    )

    private const val T = 16f

    private val ORDENS = listOf(
        // Parado na estrada: o javali raspa o casco e investe. A esquiva perfeita o deixa passar direto
        // para a pedra.
        Piloto.Ordem(0f),
        Piloto.Ordem(0.95f, especie = Especie.JAVALI),
        // Morto o javali, entra no trigo e espera, escondido.
        Piloto.Ordem(3.4f, 1f, 1.4f),
        Piloto.Ordem(4.25f),
        // Escondido, ataca quem chegar perto (emboscada) e depois vai atrás do espantalho.
        Piloto.Ordem(5.9f, especie = Especie.ESPANTALHO),
        Piloto.Ordem(8f, especie = Especie.DIABRETE),
    )

    fun batalha(): Batalha {
        val heroi = Lutador(
            "Caio", 5, TipoDeArma.ESPADA, vidaMax = 400, magiaMax = 15, x = 200f, y = 252f,
            recargaSimples = 6f, recargaForte = 10f, recargaPeito = 12f,
        )
        heroi.energia = ENERGIA_INICIAL
        val monstros = listOf(
            Inimigo(Especie.JAVALI, 12.5f * T, 12.5f * T),
            Inimigo(Especie.DIABRETE, 16.5f * T, 19.5f * T),
            Inimigo(Especie.ESPANTALHO, 17.5f * T, 21.6f * T, dormindo = true),
        )
        return Batalha(ValeDoTrigo.mapa, heroi, monstros, zonaX = 236f, zonaY = 292f, semente = 7)
    }

    /** A tela da luta, com as habilidades iniciais do Espadachim, a ult da espada longa e o peito do cavaleiro. */
    fun tela(b: Batalha, aparencia: Aparencia): TelaLuta {
        val tipo = TipoDeArma.ESPADA
        val montagem = Montagem.inicial(tipo)
        val ult = Habilidades.ultDa(Arma.ESPADA_LONGA)
        val peito = Efeitos.doConjunto(Conjunto.CAVALEIRO).peito
        return TelaLuta(
            b, aparencia, EQUIPAMENTO, tipo.classe,
            HabilidadeNoBotao(montagem.simples.nome, IconesDasHabilidades.de(montagem.simples)),
            HabilidadeNoBotao(montagem.forte.nome, IconesDasHabilidades.de(montagem.forte)),
            HabilidadeNoBotao(ult.nome, IconesDasHabilidades.de(ult)),
            HabilidadeNoBotao(peito.nome, Interface.ARMADURA),
        )
    }

    /**
     * Roda a luta desde o começo até [ate] segundos (ou até [DEPOIS_DA_VITORIA] s depois da vitória),
     * chamando [quadro] a cada passo, e devolve a tela do fim.
     */
    fun rodar(aparencia: Aparencia, ate: Float = DURACAO, quadro: (TelaLuta) -> Unit = {}): TelaLuta {
        val b = batalha()
        val piloto = Piloto(ORDENS)
        val tela = tela(b, aparencia)
        var fim = ate
        quadro(tela)
        while (b.tempo < fim - 1e-4f && !b.fugiu && b.heroi.vivo) {
            b.passo(1f / FPS, piloto.comando(b))
            tela.acompanhar(1f / FPS)
            if (b.vitoria) fim = minOf(fim, b.tempo + DEPOIS_DA_VITORIA)
            quadro(tela)
        }
        return tela
    }
}
