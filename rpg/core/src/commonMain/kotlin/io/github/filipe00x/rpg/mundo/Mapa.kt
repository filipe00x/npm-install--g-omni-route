package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.ChaoPintado
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Plantas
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

    /** A lava e o vazio são do chão, e não objetos: seguram quem anda, e os tiros passam por cima. */
    LAVA("Lava", bloqueiaPasso = true, bloqueiaTiro = false),
    VAZIO("Vazio", bloqueiaPasso = true, bloqueiaTiro = false),

    /** Só enfeite: não muda nada na luta. */
    ENFEITE("Enfeite", bloqueiaPasso = false, bloqueiaTiro = false),
}

/**
 * Objeto parado no mapa. [coluna] e [linha] são o canto superior esquerdo da área
 * que ele ocupa no chão; o desenho pode passar para cima (copa de árvore, telhado).
 */
class ObjetoNoMapa(
    sprite: Sprite,
    val coluna: Int,
    val linha: Int,
    val larguraTiles: Int = 1,
    val alturaTiles: Int = 1,
    val tipo: TipoDeObjeto = TipoDeObjeto.ENFEITE,
    /** Desenhado embaixo de tudo, como parte do chão (a ponte). */
    val noChao: Boolean = false,
) {
    /** O desenho dele. Das árvores, das moitas e das pedras há mais de um: o lugar escolhe. */
    val sprite: Sprite = Plantas.variacao(sprite, coluna, linha)

    /** Linha do chão em pixels, usada para desenhar quem está mais na frente por último. */
    val baseY get() = (linha + alturaTiles) * TILE
    val x get() = coluna * TILE + (larguraTiles * TILE - sprite.largura) / 2
    val y get() = baseY - sprite.altura
}

/**
 * Um objeto que a história põe no mapa ou tira dele: a teia que fecha a estrada até a Tecelã cair, a barraca que
 * só aparece depois. Está lá do marco [desde] ao marco [ate]. Só segura o herói no mapa: uma luta nunca
 * acontece em cima dele.
 */
class Passageiro(val objeto: ObjetoNoMapa, val desde: String? = null, val ate: String? = null) {
    fun presente(marcos: Set<String>): Boolean = (desde == null || desde in marcos) && (ate == null || ate !in marcos)

    /** Se ele segura quem passa pelo tile ([c], [l]). */
    fun segura(c: Int, l: Int): Boolean = objeto.tipo.bloqueiaPasso &&
        c in objeto.coluna until objeto.coluna + objeto.larguraTiles && l in objeto.linha until objeto.linha + objeto.alturaTiles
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

    /** Alguém que não anda pelo mapa (a Vovó Carvalha, quem cuida do templo): veja [Ponto.quem]. */
    CONVERSA("Falar"),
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
    /** O marco que abre a passagem (o chefe da área vencido, por exemplo); null: sempre aberta. */
    val exige: String? = null,
    /** O que o herói lê quando a passagem ainda está fechada. */
    val fechado: String = "",
    /** Com quem se fala aqui: quem cuida do templo, ou alguém que não sai do lugar. */
    val quem: Personagem? = null,
) {
    fun contem(c: Int, l: Int) = c in coluna until coluna + largura && l in linha until linha + altura

    /** Se a passagem está aberta para quem tem estes [marcos]. */
    fun aberta(marcos: Set<String>): Boolean = exige == null || exige in marcos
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
    /** O marco que faz o morador aparecer (o filho que volta para casa); null: está ali desde o começo. */
    val desde: String? = null,
    /** O marco que faz o morador ir embora; null: fica para sempre. */
    val ate: String? = null,
) {
    /** Se ele está no mapa para quem tem estes [marcos]. */
    fun presente(marcos: Set<String>): Boolean = (desde == null || desde in marcos) && (ate == null || ate !in marcos)

    companion object {
        /** Alguém da história, com a cara e a roupa que ele tem no [Elenco]. */
        fun doElenco(
            quem: Personagem, coluna: Int, linha: Int, raio: Int = 2, velocidade: Float? = null, desde: String? = null, ate: String? = null,
        ): Morador {
            val f = requireNotNull(Elenco.de(quem)) { "$quem não tem figurino" }
            return Morador(
                quem, f.aparencia, f.equipamento, coluna, linha, raio, f.peleDoHeroi, f.cabeloDoHeroi, f.crianca,
                velocidade ?: if (f.crianca) 2.4f else 1.3f, desde, ate,
            )
        }
    }
}

/** O tempo que faz no mapa: o que cai, voa ou passa por cima dele o dia inteiro. */
enum class Clima {
    LIMPO,

    /** Folhas caindo devagar e vaga-lumes dourados: o Bosque dos Sussurros. */
    VAGALUMES,

    /** Sombras de nuvens passando pelo chão e folhas de outono: a Estrada Real. */
    NUVENS,

    /** Faixas de névoa baixa: os Lagos. */
    NEVOA,

    /** Flocos raros e vento de montanha: os Montes de Ferro. */
    VENTO,

    /** Gaivotas passando e o ar salgado: a Costa. */
    GAIVOTAS,

    /** Areia soprada rente ao chão: o Deserto. */
    AREIA,

    /** Neve caindo: a Tundra. */
    NEVE,

    /** Letras de luz e pétalas subindo: as Ruínas de Aeloria. */
    RUNAS,

    /** Cinza caindo e brasas subindo: as Terras de Cinza. */
    CINZAS,

    /** Almas azuis subindo devagar: o Reino dos Mortos. */
    ALMAS,

    /** Penas de luz caindo: o Altar dos Céus. */
    PENAS,

    /** Pó parado no ar: as cavernas, as minas e as tumbas. */
    POEIRA,
}

/**
 * Um fogo que a história acende: o pé dele, em pixels do mapa, e o tamanho da chama. Queima do marco [desde] ao
 * marco [ate], com uma coluna de fumaça que se vê de longe.
 */
class Incendio(val x: Int, val y: Int, val tamanho: Float, private val desde: String?, private val ate: String?) {
    /** Se ele está aceso para quem tem estes [marcos]. */
    fun aceso(marcos: Set<String>): Boolean = (desde == null || desde in marcos) && (ate == null || ate !in marcos)
}

/** A luz de uma tocha, um lampião ou um cristal: o meio dela, em pixels do mapa, a cor e o raio. */
class Lume(val x: Int, val y: Int, val cor: Int, val raio: Int = 22)

/**
 * O que se mexe sozinho no mapa, só para dar vida: a fumaça das chaminés, as pás dos moinhos, as galinhas,
 * as brasas, as luzes que tremem e o [clima]. As posições da fumaça e dos moinhos são em pixels do mapa; as
 * áreas, em tiles.
 */
class Ambientacao(
    val fumacas: List<Pair<Int, Int>> = emptyList(),
    val moinhos: List<Pair<Int, Int>> = emptyList(),
    val galinhas: List<Zona> = emptyList(),
    val brasas: List<Zona> = emptyList(),
    val lumes: List<Lume> = emptyList(),
    val clima: Clima = Clima.LIMPO,
    /** O quanto o lugar é escuro (0 a 255): as minas e os castelos. As [lumes] abrem clareiras nele. */
    val penumbra: Int = 0,
    /** A cor do escuro, se não for a da rocha ou a da mata do lugar (a névoa dos Lagos é clara). */
    val corDaPenumbra: Int? = null,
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
    /** O que a história põe no mapa ou tira dele. */
    val passageiros: List<Passageiro> = emptyList(),
    /** O que a história incendeia. */
    val incendios: List<Incendio> = emptyList(),
) {
    /** O chão desenhado. Ele pesa uns 8 MB, então só os últimos mapas usados ficam guardados (veja [Chaos]). */
    val chao: ChaoPintado get() = Chaos.de(this)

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

/**
 * O chão desenhado dos últimos mapas usados. O jogo tem dezenas de mapas, e o relógio tem pouca memória: ficam
 * guardados o mapa de agora e o de antes (entrar e sair de uma caverna não redesenha nada); os outros se
 * desenham de novo quando o herói volta.
 */
private object Chaos {
    private const val GUARDADOS = 2
    private val ultimos = ArrayDeque<Pair<MapaRegiao, ChaoPintado>>()

    fun de(m: MapaRegiao): ChaoPintado {
        ultimos.firstOrNull()?.let { (mapa, chao) -> if (mapa === m) return chao }
        val achado = ultimos.firstOrNull { it.first === m }
        if (achado != null) ultimos.remove(achado)
        val par = achado ?: (m to m.terreno.desenhar())
        ultimos.addFirst(par)
        while (ultimos.size > GUARDADOS) ultimos.removeLast()
        return par.second
    }
}
