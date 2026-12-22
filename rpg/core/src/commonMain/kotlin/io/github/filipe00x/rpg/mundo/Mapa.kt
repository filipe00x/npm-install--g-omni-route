package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Personagem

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

    /**
     * O fardo de feno segura quem anda e os tiros, e pega fogo. Na arena do Fagulho, os fardos que os
     * diabretes roubaram da fazenda servem de abrigo até queimarem.
     */
    FENO("Fardo de feno", bloqueiaPasso = true, bloqueiaTiro = true, queima = true),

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

/** O que o herói faz num [Ponto] do mapa; [acao] é o verbo do botão. */
enum class TipoDePonto(val acao: String) {
    CASA("Descansar"),
    LOJA("Comprar"),
    ESTALAGEM("Entrar"),
    TEMPLO("Entrar"),
    TREINO("Treinar"),
    QUADRO("Ver missões"),
    PLACA("Ler"),
    MEMORIAL("Ler"),
    BAU("Abrir"),
    SAIDA("Seguir"),
    TOCA("Entrar"),

    /** A saída de um lugar fechado (a caverna) de volta para fora. */
    PASSAGEM("Sair"),
}

/**
 * Um ponto do mapa em que o herói faz alguma coisa: entrar na loja, ler uma placa, abrir um baú.
 * ([coluna], [linha]) é o canto de cima à esquerda do objeto e [largura]×[altura] o tamanho dele, onde o
 * toque vale; ([pisoColuna], [pisoLinha]) é o tile em que o herói para, de frente para o objeto.
 */
class Ponto(
    val id: String,
    val nome: String,
    val tipo: TipoDePonto,
    val coluna: Int,
    val linha: Int,
    val pisoColuna: Int,
    val pisoLinha: Int,
    /** O texto das placas e do memorial. */
    val texto: String = "",
    val largura: Int = 1,
    val altura: Int = 1,
    /**
     * Para onde o ponto leva (a entrada e a saída de uma caverna): o id do mapa ([MapaRegiao.id]) e o
     * tile em que o herói aparece lá.
     */
    val destino: String? = null,
    val destinoColuna: Int = 0,
    val destinoLinha: Int = 0,
) {
    fun contem(c: Int, l: Int) = c in coluna until coluna + largura && l in linha until linha + altura
}

/**
 * Uma área com nome no mapa (a vila, a fazenda, o cemitério): o nome aparece quando o herói entra nela.
 * [niveis] é a faixa de nível dos monstros que andam nela; sem ela, não aparece monstro (a vila).
 */
class Zona(
    val nome: String,
    val coluna: Int,
    val linha: Int,
    val largura: Int,
    val altura: Int,
    val niveis: IntRange? = null,
) {
    fun contem(c: Int, l: Int) = c in coluna until coluna + largura && l in linha until linha + altura
}

/**
 * Um morador que anda pelo mapa: quem é ([quem], para as falas), como é desenhado e por onde anda, até
 * [raio] tiles de casa, em ([coluna], [linha]). Os da família ([peleDoHeroi], [cabeloDoHeroi]) puxam a
 * pele e o cabelo do herói.
 */
class Morador(
    val quem: Personagem,
    val aparencia: Aparencia,
    val equipamento: Equipamento,
    val coluna: Int,
    val linha: Int,
    val raio: Int,
    val peleDoHeroi: Boolean = false,
    val cabeloDoHeroi: Boolean = false,
    /** Criança: o desenho é mais baixo. */
    val crianca: Boolean = false,
    /** Tiles por segundo. */
    val velocidade: Float = 1.5f,
)

/**
 * O que se mexe sozinho no mapa, só para dar vida: a fumaça das chaminés, as pás dos moinhos, as galinhas
 * e as brasas. As posições da fumaça e dos moinhos são em pixels do mapa; as áreas, em tiles.
 */
class Ambientacao(
    val fumacas: List<Pair<Int, Int>> = emptyList(),
    val moinhos: List<Pair<Int, Int>> = emptyList(),
    val galinhas: List<Zona> = emptyList(),
    val brasas: List<Zona> = emptyList(),
)

class MapaRegiao(
    val nome: String,
    val niveis: String,
    val terreno: Terreno,
    val objetos: List<ObjetoNoMapa>,
    val lugares: List<Lugar>,
    val pontos: List<Ponto> = emptyList(),
    val moradores: List<Morador> = emptyList(),
    val zonas: List<Zona> = emptyList(),
    val ambientacao: Ambientacao = Ambientacao(),
    /** Onde o herói aparece quando chega ao mapa pela primeira vez. */
    val inicio: Pair<Int, Int> = 0 to 0,
    /**
     * Um lugar fechado (a caverna): fora do mapa há rocha em vez de mata, e não venta. O mapa de
     * fora, a que ele pertence, é o da região ([Regiao]).
     */
    val interior: Boolean = false,
    /** O nome curto, para a partida salva saber em que mapa o herói está ("vale", "toca"). */
    val id: String = nome.lowercase(),
) {
    /** O chão é desenhado uma vez só e guardado. */
    val chao: Imagem by lazy { terreno.desenhar() }

    /** O nome da área do tile ([c], [l]): a primeira zona que o contém, ou o nome da região. */
    fun zonaEm(c: Int, l: Int): String = zonas.firstOrNull { it.contem(c, l) }?.nome ?: nome

    fun ponto(id: String): Ponto? = pontos.firstOrNull { it.id == id }

    /** A zona do tile ([c], [l]), ou null fora de todas. */
    fun zonaDe(c: Int, l: Int): Zona? = zonas.firstOrNull { it.contem(c, l) }

    /** A faixa de nível dos monstros de cada área (só as que têm monstros). */
    val niveisDasZonas: Map<String, IntRange> by lazy {
        zonas.mapNotNull { z -> z.niveis?.let { z.nome to it } }.toMap()
    }
}
