package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * O que um objeto do mapa é. Como a luta acontece no próprio mapa, cada tipo diz o que faz nela:
 * se bloqueia os passos, se bloqueia os tiros (as bolas de fogo e as flechas), se esconde quem está
 * dentro e se pega fogo.
 */
enum class TipoDeObjeto(
    val nome: String,
    val bloqueiaPasso: Boolean,
    val bloqueiaTiro: Boolean,
    val esconde: Boolean = false,
    val queima: Boolean = false,
) {
    ARVORE("Árvore", bloqueiaPasso = true, bloqueiaTiro = true),
    PEDRA("Pedra", bloqueiaPasso = true, bloqueiaTiro = true),
    CASA("Casa", bloqueiaPasso = true, bloqueiaTiro = true),

    /** Os tiros passam por cima da cerca e do quadro de missões. */
    CERCA("Cerca", bloqueiaPasso = true, bloqueiaTiro = false),
    QUADRO("Quadro de missões", bloqueiaPasso = true, bloqueiaTiro = false),

    /** Dá para entrar no arbusto: ele esconde quem está dentro, até pegar fogo. */
    ARBUSTO("Arbusto", bloqueiaPasso = false, bloqueiaTiro = false, esconde = true, queima = true),

    /** A ponte deixa atravessar a água funda. */
    PONTE("Ponte", bloqueiaPasso = false, bloqueiaTiro = false),

    /** Só enfeite: não muda nada na luta. */
    ENFEITE("Enfeite", bloqueiaPasso = false, bloqueiaTiro = false),
}

/**
 * Objeto parado no mapa. [coluna] e [linha] são o canto superior esquerdo da área
 * que ele ocupa no chão; o desenho pode passar para cima (copa de árvore, telhado).
 */
class ObjetoNoMapa(
    val sprite: Sprite,
    val coluna: Int,
    val linha: Int,
    val larguraTiles: Int = 1,
    val alturaTiles: Int = 1,
    val tipo: TipoDeObjeto = TipoDeObjeto.ENFEITE,
    /** Desenhado embaixo de tudo, como parte do chão (a ponte). */
    val noChao: Boolean = false,
) {
    /** Linha do chão em pixels, usada para desenhar quem está mais na frente por último. */
    val baseY get() = (linha + alturaTiles) * TILE
    val x get() = coluna * TILE + (larguraTiles * TILE - sprite.largura) / 2
    val y get() = baseY - sprite.altura
}

enum class TipoLugar { VILA, MISSOES, SAIDA }

/** Ponto do mapa em que o jogador pode tocar para ir. */
class Lugar(
    val nome: String,
    /** Texto completo, para o celular. */
    val descricao: String,
    val tipo: TipoLugar,
    val coluna: Int,
    val linha: Int,
    /** Onde fica o marcador (em tiles); por padrão, logo acima do lugar. */
    val marcadorColuna: Int = coluna,
    val marcadorLinha: Int = linha - 1,
    /** Versão curta da descrição, para caber embaixo no relógio redondo. */
    val resumo: String = descricao,
)

class MapaRegiao(
    val nome: String,
    val niveis: String,
    val terreno: Terreno,
    val objetos: List<ObjetoNoMapa>,
    val lugares: List<Lugar>,
) {
    /** O chão é desenhado uma vez só e guardado. */
    val chao: Imagem by lazy { terreno.desenhar() }
}
