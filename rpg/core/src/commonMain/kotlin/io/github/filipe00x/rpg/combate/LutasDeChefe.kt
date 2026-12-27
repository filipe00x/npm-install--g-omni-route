package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.combate.Condicao.*
import io.github.filipe00x.rpg.combate.FormaDoAviso.*
import io.github.filipe00x.rpg.combate.MovimentoDaMarca.*
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem

/**
 * A forma da marca que o chefe desenha no chão antes de um golpe. Os monstros comuns só marcam
 * círculos e linhas. Os chefes têm também as formas grandes ([grande]), que cobrem boa parte da zona
 * da luta, como a chuva e a metade. [plural] diz se o nome está no plural, para o nome da marca com o
 * movimento ("Tiros que quicam").
 */
enum class FormaDoAviso(val nome: String, val descricao: String, val grande: Boolean = false, val plural: Boolean = false) {
    CIRCULO("Círculo", "Um círculo no chão. É só sair de dentro."),
    LINHA("Linha", "Uma faixa reta, quase sempre saindo do chefe. Saia para o lado."),
    LEQUE("Leque", "Um leque na frente do chefe. Vá para o lado ou para as costas dele."),
    RODA("Roda", "Uma roda em volta do próprio chefe. Fique longe dele."),
    ANEL("Anel", "Um anel em volta do chefe. Bem perto dele e longe dele, não pega."),
    CRUZ("Cruz", "Duas faixas que se cruzam no chefe. Fique entre elas."),
    TIROS("Tiros", "Vários tiros pequenos que saem do chefe. Pilares, árvores e pedras seguram.", plural = true),
    FIO("Fio", "Um fio liga o chefe ao herói. Um obstáculo no meio, ou a distância, quebra o fio."),
    LINHAS("Linhas", "Várias faixas que cruzam a zona de um lado ao outro. Fique entre elas.", grande = true, plural = true),
    CHUVA("Chuva", "Vários círculos espalhados pela zona.", grande = true),
    XADREZ("Xadrez", "O chão em quadrados, como um tabuleiro. Só os quadrados marcados caem.", grande = true),
    PAREDE("Parede", "Uma parede que atravessa a zona de um lado ao outro. Ache o vão.", grande = true),
    METADE("Metade", "Metade da zona da luta. Corra para a outra metade.", grande = true),
    ZONA("Zona inteira", "A zona inteira, menos o abrigo que a luta mostra.", grande = true),
    COPIA("Cópia", "A mesma área da habilidade do herói que o chefe copiou."),
    NENHUMA("Sem marca", "Não machuca: chama ajudantes ou muda a luta."),
}

/**
 * Como a marca se mexe depois de aparecer. A forma diz onde o golpe pega; o movimento, como essa área
 * anda até o golpe sair. Junto com a forma, dá o nome da marca: "Linha que gira", "Chuva em ordem".
 */
enum class MovimentoDaMarca(
    val nome: String,
    val descricao: String,
    private val singular: String,
    private val plural: String = singular,
) {
    PARADA("Parada", "A marca aparece e o golpe sai ali mesmo.", ""),
    SEGUE("Segue o herói", "A marca anda atrás do herói e só para pouco antes do golpe. Quando ela parar, saia de baixo.", " que segue o herói", " que seguem o herói"),
    ANDA("Anda", "A marca, ou o abrigo dela, atravessa a zona de um lado ao outro. Saia do caminho ou passe pelo vão.", " que anda", " que andam"),
    GIRA("Gira", "A marca gira em volta do chefe, como um ponteiro. Ande no mesmo sentido que ela.", " que gira", " que giram"),
    CRESCE("Cresce", "A marca nasce pequena e cresce até o tamanho todo. Saia antes que ela chegue.", " que cresce", " que crescem"),
    FECHA("Fecha", "A marca vem da borda e fecha para o meio. Fique onde ela não chega.", " que fecha", " que fecham"),
    QUICA("Quica", "Bate nas paredes e nos obstáculos e muda de direção.", " que quica", " que quicam"),
    VOLTA("Vai e volta", "Vai até o fim e volta para o chefe pelo mesmo caminho. Cuidado na volta.", " que vai e volta", " que vão e voltam"),
    EM_ORDEM("Em ordem", "Várias marcas com números, que caem uma depois da outra. Vá para a que já caiu.", " em ordem"),
    FICA("Fica", "Depois do golpe, a área continua machucando por alguns segundos.", " que fica", " que ficam"),
    FINTA("Finta", "Aparecem duas marcas, mas só a que enche cai de verdade. A outra é de mentira.", " com finta"),
    ;

    /** As marcas que andam depois de aparecer: o herói precisa de tempo para ler o caminho. */
    val seMexe: Boolean get() = this == ANDA || this == GIRA || this == CRESCE || this == FECHA || this == QUICA || this == VOLTA

    /** O que vem depois do nome da [forma] no nome da marca: " que gira", " que giram" ou nada. */
    fun depoisDe(forma: FormaDoAviso): String = if (forma.plural) plural else singular
}

/**
 * O que um golpe de chefe deixa no herói, além do dano. Cada uma vai ter o seu ícone na luta, e o
 * tempo de cada uma está no golpe que a causa.
 */
enum class Condicao(val nome: String, val descricao: String) {
    SANGRAMENTO("Sangramento", "Perde um pouco de vida a cada segundo, por 4 s."),
    VENENO("Veneno", "Perde um pouco de vida a cada segundo, por 6 s."),
    QUEIMADURA("Queimadura", "Perde um pouco de vida a cada segundo, por 3 s."),
    LENTIDAO("Lentidão", "Anda mais devagar."),
    ATORDOADO("Atordoado", "Não anda nem ataca por um instante."),
    PRESO("Preso", "Não sai do lugar por um instante."),
    MARCA("Marca", "O chefe acha o herói mesmo escondido, e alguns golpes pesam mais nele."),
    MALDICAO("Maldição", "As curas curam a metade."),
    TRANCADO("Trancado", "Uma habilidade do herói fica sem poder ser usada."),
    EMPURRAO("Empurrão", "Vai para longe. Contra uma parede ou um pilar, fica tonto."),
    PUXAO("Puxão", "É puxado até a frente do chefe."),
}

/**
 * Um golpe de chefe. [dano] é a parte da vida máxima do herói, em %, que um acerto tira, com o herói
 * no nível do castelo; num golpe que [drena], é por segundo, até o herói escapar. [aviso] é quanto
 * tempo, em segundos, a marca fica no chão antes do golpe sair, no celular: nas marcas que se mexem,
 * antes de começar a se mexer; nas que seguem o herói, depois que param. No relógio, ela dura
 * [LutasDeChefe.AVISO_NO_RELOGIO] vezes isso. [vezes] conta os golpes em sequência, cada um com a
 * sua marca. O chefe passa a usar o golpe na [fase] dita e continua com ele nas fases seguintes.
 */
class GolpeDeChefe(
    val nome: String,
    val forma: FormaDoAviso,
    val movimento: MovimentoDaMarca,
    val aviso: Float,
    val recarga: Int,
    val dano: Int,
    val descricao: String,
    val fase: Int = 1,
    val vezes: Int = 1,
    val drena: Boolean = false,
    val condicoes: List<Condicao> = emptyList(),
) {
    /** Quanto o golpe tira de uma vez, somando os golpes em sequência. O que drena não entra. */
    val danoTotal: Int get() = if (drena) 0 else dano * vezes

    /** O nome da marca, com o movimento: "Linha que gira", "Chuva em ordem", "Leque". */
    val marca: String get() = forma.nome + movimento.depoisDe(forma)
}

/** Um bônus do chefe: vale a luta inteira, a partir da [fase] dita. */
class BonusDeChefe(val nome: String, val descricao: String, val fase: Int = 1)

/**
 * Uma fase da luta, que começa quando a vida do chefe cai até [vida]% (a primeira começa em 100).
 * Numa fase que não [ataca], o chefe para de lutar.
 */
class FaseDaLuta(val vida: Int, val nome: String, val descricao: String, val ataca: Boolean = true)

/** O que um companheiro faz de especial nesta luta, a partir da [fase] dita. */
class MomentoDoCompanheiro(val quem: Personagem, val fase: Int, val descricao: String)

/**
 * A luta com um chefe: onde ela acontece, as fases, os bônus, os golpes, o ponto fraco, os ajudantes
 * e o momento de um companheiro. Os números são *sugestão*, para acertar depois de jogar.
 */
class LutaDeChefe(
    val chefe: Chefe,
    val nivel: Int,
    val sala: String,
    /** O que o terreno da sala muda na luta. */
    val terreno: String,
    /** O padrão de ataque: como o chefe escolhe e encadeia os golpes. */
    val padrao: String,
    val fases: List<FaseDaLuta>,
    val bonus: List<BonusDeChefe>,
    val golpes: List<GolpeDeChefe>,
    val fraqueza: String,
    val ajudantes: String? = null,
    val momento: MomentoDoCompanheiro? = null,
) {
    /** Os golpes que o chefe usa na fase [f], contando da 1: os dela e os das fases antes. */
    fun golpesNaFase(f: Int): List<GolpeDeChefe> = if (!fases[f - 1].ataca) emptyList() else golpes.filter { it.fase <= f }

    /** Os bônus que valem na fase [f]. */
    fun bonusNaFase(f: Int): List<BonusDeChefe> = bonus.filter { it.fase <= f }
}

/**
 * As lutas com os chefes, na ordem dos castelos. Os Altos Demônios têm 2 fases; os Arquidemônios e o
 * Rei, 3. Cada chefe tem um ponto fraco que o terreno ou o jeito de lutar deixa ver. O Rhazor não tem
 * luta: no fim do Ato I, o Leonel já o matou e luta no lugar dele, com os golpes do Carniceiro.
 */
object LutasDeChefe {
    /** No relógio, as marcas no chão duram 25% a mais, porque a tela é pequena. */
    const val AVISO_NO_RELOGIO = 1.25f

    val todas: List<LutaDeChefe> by lazy {
        listOf(
            leonel(), skarna(), karzog(),
            bulgor(), vessa(), vorag(),
            kobrix(), midra(), mamrak(),
            seraphel(), varion(), lucendra(),
            diabolus(),
        )
    }

    /** A luta com o chefe, ou null para o Rhazor. */
    fun de(c: Chefe): LutaDeChefe? = todas.firstOrNull { it.chefe == c }

    /** Os golpes de [l] com uma marca, forma e movimento, que nenhum outro chefe usa. */
    fun soDele(l: LutaDeChefe): List<GolpeDeChefe> = l.golpes.filter { g ->
        g.forma != NENHUMA && todas.none { o -> o !== l && o.golpes.any { it.forma == g.forma && it.movimento == g.movimento } }
    }

    // ---- Ira: a Fortaleza Escarlate -----------------------------------------------------------

    private fun leonel() = LutaDeChefe(
        Chefe.LEONEL, nivel = 282, sala = "Ala do Carniceiro",
        terreno = "Um salão de pedra com 4 pilares e ganchos de carne pendurados no teto. Os pilares " +
            "seguram os tiros e o gancho, e cada um aguenta 2 batidas da Corrida Cega antes de cair.",
        padrao = "Avança sempre, sem parar. De longe, joga o gancho; de perto, corta; e, se o herói se esconde atrás de um pilar, corre contra ele. Quando o herói foge para longe, gira a corrente.",
        fases = listOf(
            FaseDaLuta(100, "O Carniceiro", "Luta com o cutelo e o gancho, como o Rhazor lutava. A armadura de cavaleiro ainda cobre metade do corpo."),
            FaseDaLuta(50, "O Prometido", "A máscara de javali fecha no rosto. Ele puxa a espada de cavaleiro com a mão que ainda é dele e fica 20% mais rápido."),
        ),
        bonus = listOf(
            BonusDeChefe("Braço que não Para", "Não é empurrado e não fica tonto com os golpes do herói. Só um pilar o derruba."),
            BonusDeChefe("O Cavaleiro Resiste", "A cada 20 s, o cavaleiro que ainda está lá dentro segura o braço: Leonel para por 2 s e leva 50% a mais.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Cutelada", LEQUE, PARADA, 0.6f, 3, 10, "Um golpe largo de cutelo na frente dele.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Corrida Cega", LINHA, PARADA, 1.0f, 8, 20, "Corre em linha reta e só para quando bate em alguma coisa. Se bater num pilar, fica tonto por 3 s."),
            GolpeDeChefe("Fisgada", LINHA, VOLTA, 0.8f, 10, 8, "Joga o gancho de carne preso na corrente. O gancho vai até o fim da linha e volta, puxando quem pegar até a frente dele. Um pilar no caminho segura o gancho.", condicoes = listOf(PUXAO)),
            GolpeDeChefe("Corrente do Açougue", LINHA, GIRA, 1.0f, 12, 14, "Gira o gancho na corrente em volta dele, e a corrente varre a sala como um ponteiro. Atrás de um pilar, não pega."),
            GolpeDeChefe("Chuva de Ganchos", CHUVA, EM_ORDEM, 1.2f, 14, 12, "Corta as correntes do teto, uma de cada vez: os ganchos de carne caem nos círculos, na ordem dos números.", fase = 2),
            GolpeDeChefe("Berrante Tardio", ANEL, CRESCE, 1.2f, 20, 10, "Toca o berrante: o som sai num anel que cresce até a borda da sala e empurra quem pega. Fique bem perto dele ou atravesse o anel com a esquiva. Depois, 2 Cavaleiros Caídos levantam para responder ao chamado.", fase = 2, condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Espada do Prometido", LEQUE, PARADA, 0.8f, 12, 10, "Corta 3 vezes com a espada de cavaleiro, cada corte com a sua marca.", fase = 2, vezes = 3),
        ),
        fraqueza = "Os pilares: a Corrida Cega que bate num pilar deixa Leonel tonto por 3 s. Fique com um pilar nas costas e saia da frente na hora.",
        ajudantes = "Cavaleiros Caídos, os Cavaleiros da Aurora que Karzog matou: 2 a cada Berrante Tardio, no máximo 4. Lentos e de escudo, caem com poucos golpes.",
        momento = MomentoDoCompanheiro(Personagem.AKARI, 2, "Ela chama Leonel pelo nome cada vez que o cavaleiro resiste, e a pausa dura 3 s em vez de 2."),
    )

    private fun skarna() = LutaDeChefe(
        Chefe.SKARNA, nivel = 292, sala = "Ala dos Duelos",
        terreno = "Um salão comprido e vazio, com as marcas dos duelos riscadas nas paredes. Não tem onde se esconder: é um duelo.",
        padrao = "Duelo de verdade: ataca em sequências curtas e rápidas. Golpe que acerta puxa outro logo depois; quando o herói esquiva, ela recua um passo e tenta uma finta.",
        fases = listOf(
            FaseDaLuta(100, "A Duelista", "Luta com uma lâmina só e não larga o herói."),
            FaseDaLuta(50, "Sem Capa", "Joga a capa fora e luta com duas lâminas: fica 20% mais rápida, e a Estocada Rubra vem duas vezes seguidas."),
        ),
        bonus = listOf(
            BonusDeChefe("Rancor", "Marca o herói no começo da luta e só ataca ele. Nem a provocação do Kazan a tira do herói."),
            BonusDeChefe("Sangue Quente", "Cada golpe que acerta o herói a deixa 10% mais rápida, até 50%."),
        ),
        golpes = listOf(
            GolpeDeChefe("Estocada Rubra", LINHA, PARADA, 0.5f, 2, 8, "Uma estocada longa e rápida com a lâmina fina.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Finta Rubra", LINHA, FINTA, 1.0f, 7, 12, "Mostra duas estocadas, uma de cada lado do herói. Só a marca que enche de vermelho é de verdade."),
            GolpeDeChefe("Ciranda de Aço", RODA, SEGUE, 0.6f, 9, 9, "Gira como um pião e anda atrás do herói: a roda em volta dela corta 3 vezes, uma a cada parada.", vezes = 3),
            GolpeDeChefe("Passo Vermelho", CIRCULO, PARADA, 0.5f, 12, 12, "Some num rastro vermelho e aparece atrás do herói. O corte vem logo depois, marcado no chão."),
            GolpeDeChefe("Meia-Lua Rubra", METADE, GIRA, 1.5f, 18, 24, "Passa a lâmina numa meia-lua que cobre metade da zona e gira meia volta em volta dela. Ande no mesmo sentido da lâmina, sempre na metade livre.", fase = 2),
            GolpeDeChefe("Círculo do Duelo", NENHUMA, PARADA, 0f, 25, 0, "Risca no chão uma roda de sangue em volta dela e do herói. Por 10 s, ninguém entra nem sai: os companheiros ficam do lado de fora.", fase = 2),
        ),
        fraqueza = "A esquiva perfeita: zera o Sangue Quente e a deixa parada por 1 s. É a primeira lição do Piaro: o difícil é não apanhar.",
    )

    private fun karzog() = LutaDeChefe(
        Chefe.KARZOG, nivel = 312, sala = "Topo da Fortaleza",
        terreno = "O pátio no alto da fortaleza, com braseiros acesos e a vista dos Campos em guerra. Os braseiros seguram os tiros, e quem é empurrado contra um deles fica tonto.",
        padrao = "Uma muralha: anda devagar, sempre virado para o herói, e só ataca de perto. Fecha o caminho com a parede de escudos, empurra o herói contra os braseiros e deixa os mortos e o fogo fazerem o resto.",
        fases = listOf(
            FaseDaLuta(100, "O Capitão", "Luta de escudo e montante, como quando era o escudo do grupo de Julius, e chama os mortos."),
            FaseDaLuta(66, "A Guerra", "A juba de fogo cresce, e as brasas começam a cair."),
            FaseDaLuta(33, "A Vila", "A lembrança toma o pátio. O escudo racha e passa a segurar só 25% do dano."),
        ),
        bonus = listOf(
            BonusDeChefe("Escudo que Chora", "O escudo grudado no braço, com o rosto de lava que chora, segura 50% do dano que vem pela frente. Pelas costas, nada."),
            BonusDeChefe("Guerra sem Fim", "Os Soldados Mortos que caem levantam de novo depois de 12 s."),
        ),
        golpes = listOf(
            GolpeDeChefe("Escudada", LEQUE, PARADA, 0.6f, 3, 10, "Bate com o escudo na frente dele."),
            GolpeDeChefe("Montante Partido", CIRCULO, PARADA, 1.0f, 7, 18, "Desce o montante quebrado num círculo na frente dele. Quem é pego fica atordoado por 0,5 s.", condicoes = listOf(ATORDOADO)),
            GolpeDeChefe("Paredão", PAREDE, ANDA, 1.2f, 12, 12, "Ergue o escudo e chama os mortos para a fileira: uma parede de escudos atravessa o pátio de um lado ao outro, com um vão. Quem não acha o vão é empurrado até a borda.", condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Toque de Guerra", NENHUMA, PARADA, 0f, 20, 0, "Bate o montante no escudo, e 3 Soldados Mortos levantam do chão."),
            GolpeDeChefe("Chuva de Brasas", CHUVA, FICA, 1.4f, 14, 15, "A juba de fogo solta brasas, que caem nos círculos marcados e deixam o chão queimando por 4 s.", fase = 2, condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Grito do Escudo", RODA, PARADA, 1.2f, 12, 10, "O rosto de lava do escudo grita por socorro: uma roda em volta dele, que empurra e deixa lento.", fase = 3, condicoes = listOf(EMPURRAO, LENTIDAO)),
            GolpeDeChefe("Vila em Chamas", METADE, FICA, 1.8f, 16, 25, "Metade do pátio vira a vila em chamas que ninguém salvou e continua queimando por 5 s. A cada vez, muda de lado.", fase = 3, condicoes = listOf(QUEIMADURA)),
        ),
        fraqueza = "As costas: o escudo só protege a frente. Quando o Kazan chama a atenção dele, Karzog dá as costas para o herói.",
        ajudantes = "Soldados Mortos dos Campos Escarlates: 3 a cada Toque de Guerra, no máximo 6. São fracos, mas levantam de novo enquanto Karzog estiver de pé.",
        momento = MomentoDoCompanheiro(
            Personagem.KAZAN, 2,
            "Karzog oferece a ele a força da raiva: \"Deixa ela crescer, garoto.\" Kazan larga o machado no chão, de propósito, e fica 5 s parado. Depois o pega de volta e passa a causar 20% a mais até o fim da luta.",
        ),
    )

    // ---- Gula: o Castelo Afundado -------------------------------------------------------------

    private fun bulgor() = LutaDeChefe(
        Chefe.BULGOR, nivel = 397, sala = "Ala do Lamaçal",
        terreno = "Um lamaçal dentro do castelo, com ilhas de terra seca. As poças rasas deixam todo mundo lento, e as touceiras de junco escondem como o trigo.",
        padrao = "Emboscada: fica parado dentro da água, esperando. Usa a língua em quem fica longe e engole quem chega perto. Quando o herói foge para a terra seca, pula atrás dele.",
        fases = listOf(
            FaseDaLuta(100, "A Fome", "Come tudo o que chega perto."),
            FaseDaLuta(50, "A Vila Afunda", "A vila das costas dele desaba na água. Mais leve, ele pula mais vezes, e o Engolir pede 12 toques para escapar."),
        ),
        bonus = listOf(
            BonusDeChefe("Barriga sem Fundo", "Tudo o que ele engole cura 5% da vida dele: girinos, sapos e o herói."),
            BonusDeChefe("Couro de Lodo", "Dentro da água, leva 30% menos dano."),
        ),
        golpes = listOf(
            GolpeDeChefe("Língua", LINHA, PARADA, 0.7f, 5, 10, "A língua comprida sai em linha reta e puxa quem pegar até a boca.", condicoes = listOf(PUXAO)),
            GolpeDeChefe("Engolir", LEQUE, PARADA, 1.0f, 12, 5, "Abre a boca enorme na frente dele. Quem é pego é engolido e perde 5% da vida por segundo até escapar: tocando rápido 8 vezes, ou quando alguém bate na barriga dele.", drena = true, condicoes = listOf(PRESO)),
            GolpeDeChefe("Barrigada", CIRCULO, SEGUE, 0.8f, 10, 22, "Pula alto, e a sombra dele segue o herói pelo chão. Quando a sombra para, ele cai de barriga ali. O chão treme, e quem está perto fica lento.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Arroto", LEQUE, FICA, 1.0f, 14, 12, "Arrota na frente dele um bafo verde e podre, que fica no ar por 5 s e envenena quem passa.", fase = 2, condicoes = listOf(VENENO)),
            GolpeDeChefe("Girinos", CHUVA, PARADA, 1.2f, 20, 8, "Cospe 4 girinos para o alto, que caem nos círculos marcados. Os que ficam 15 s na água viram sapos, e ele come os sapos para se curar.", fase = 2),
        ),
        fraqueza = "A terra seca: fora da água, ele perde o Couro de Lodo, e uma Barrigada na terra o deixa de barriga para cima por 2 s.",
        ajudantes = "Girinos: 4 de cada vez, a partir da fase 2. Caem com um golpe, mas, se ficarem 15 s na água, viram sapos.",
        momento = MomentoDoCompanheiro(
            Personagem.BERTA, 1,
            "Quando o herói é engolido, ela corre e bate na barriga do sapo com a frigideira: \"Cospe, sapo mal-educado!\" É o jeito mais rápido de escapar.",
        ),
    )

    private fun vessa() = LutaDeChefe(
        Chefe.VESSA, nivel = 397, sala = "Ala do Bosque Afogado",
        terreno = "Árvores mortas dentro da água rasa, com uma poça de sangue no meio. As árvores seguram os tiros e o fio vermelho.",
        padrao = "Foge e drena: luta de longe, liga o fio e espalha os gomos pelo caminho. Quando o herói chega perto, afunda na poça de sangue e sobe longe dele.",
        fases = listOf(
            FaseDaLuta(100, "A Bruxa", "Rouba vida de longe, com um fio só."),
            FaseDaLuta(50, "O Capuz Abre", "O capuz de anéis abre: agora são dois fios de uma vez, e ela some na poça de sangue."),
        ),
        bonus = listOf(
            BonusDeChefe("Coração Roubado", "O coração no buraco do peito bate e a cura 1% da vida por segundo. Cada crítico do herói faz o coração falhar e para a cura por 4 s."),
            BonusDeChefe("Sede", "Toda a vida que ela rouba vira vida dela."),
        ),
        golpes = listOf(
            GolpeDeChefe("Fio Vermelho", FIO, PARADA, 0.8f, 9, 3, "Um fio de sangue liga a garra dela ao herói e rouba 3% da vida por segundo. Quebra atrás de uma árvore, ou quando o herói se afasta bastante.", drena = true),
            GolpeDeChefe("Mordida de Lampreia", LEQUE, PARADA, 0.6f, 4, 12, "A boca de lampreia morde na frente dela.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Gomos", CIRCULO, FICA, 1.0f, 11, 10, "Solta 3 gomos de sanguessuga perto do herói. Eles ficam no chão por 6 s, mordendo quem pisa.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Transfusão", ZONA, PARADA, 1.6f, 18, 15, "Puxa o sangue da zona inteira. Só atrás de uma árvore não pega.", fase = 2),
            GolpeDeChefe("Mergulho no Sangue", CIRCULO, EM_ORDEM, 0.9f, 12, 10, "Afunda na poça de sangue e sobe 3 vezes perto do herói, na ordem dos números.", fase = 2, vezes = 3),
        ),
        fraqueza = "As árvores: atrás delas, o fio quebra e a Transfusão não pega. Cada fio quebrado a deixa tonta por 1 s.",
    )

    private fun vorag() = LutaDeChefe(
        Chefe.VORAG, nivel = 419, sala = "Cozinha Afundada",
        terreno = "A cozinha no alto do castelo, alagada até o joelho, com um caldeirão gigante no meio, que segura os tiros. A cada fase, a água sobe.",
        padrao = "Não sai do caldeirão, no meio da cozinha: tudo sai dele para fora, e quem chega perto apanha da concha. A cada 15 s, para para comer, e a boca da barriga fica aberta.",
        fases = listOf(
            FaseDaLuta(100, "O Cozinheiro", "Luta com a concha e o caldeirão, chorando enquanto come."),
            FaseDaLuta(66, "A Fome", "A água sobe até a cintura e deixa todo mundo mais lento, e as gavinhas acordam."),
            FaseDaLuta(33, "O Brejo", "A água sobe da borda para o meio, e a cozinha seca encolhe até a ilha do caldeirão."),
        ),
        bonus = listOf(
            BonusDeChefe("Nada Enche", "A cada 15 s, para e come o que tiver perto (pedaços da casa, musgo e os próprios ajudantes) e cura 4%. Um ajudante comido cura 8%."),
            BonusDeChefe("Pança de Ferro", "Não é empurrado e não fica tonto."),
        ),
        golpes = listOf(
            GolpeDeChefe("Conchada", LEQUE, PARADA, 0.9f, 4, 15, "Bate com a concha de pau gigante na frente dele."),
            GolpeDeChefe("Caldeirão Fervendo", CHUVA, FICA, 1.3f, 12, 14, "Vira o caldeirão: o ensopado fervendo cai nos círculos marcados e deixa poças quentes por 4 s.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Banquete", NENHUMA, PARADA, 0f, 20, 0, "Chama 4 Comilões, bocas do brejo com pernas, que correm atrás de comida."),
            GolpeDeChefe("Mordida da Fome", LINHA, PARADA, 1.2f, 14, 25, "Avança de boca aberta em linha reta e cura o mesmo que tirar.", fase = 2),
            GolpeDeChefe("Gavinhas", CRUZ, CRESCE, 1.0f, 12, 14, "As gavinhas pretas, cheias de boquinhas, saem dele em cruz e crescem até a borda, agarrando quem estiver no caminho.", fase = 2, condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("O Brejo Sobe", ZONA, FECHA, 2.0f, 20, 20, "A água funda sobe da borda para o meio. Só a ilha em volta do caldeirão fica seca; quem fica na água é puxado para o fundo e cuspido na margem.", fase = 3),
        ),
        fraqueza = "A boca da barriga: quando ele para para comer, ela fica aberta, e os golpes ali causam 50% a mais. E os Comilões derrubados longe dele não viram comida.",
        ajudantes = "Comilões: 4 a cada Banquete. Mordem pouco, mas, se chegarem perto dele, viram comida.",
        momento = MomentoDoCompanheiro(
            Personagem.BERTA, 3,
            "Antes da fase 3, ela serve a ele o ensopado de quando tinha seis anos. Vorag para de comer, chora e fica parado por 6 s, e o Nada Enche acaba até o fim da luta.",
        ),
    )

    // ---- Ganância: a Cidadela de Ouro ---------------------------------------------------------

    private fun kobrix() = LutaDeChefe(
        Chefe.KOBRIX, nivel = 512, sala = "Ala do Cartório",
        terreno = "Corredores estreitos entre pilhas de livros-caixa, que seguram os tiros.",
        padrao = "Cobra com juros: quanto mais dívida o herói tem, mais forte vem o próximo golpe. Risca o chão, carimba em volta dele e lê a conta linha por linha; quando a dívida está alta, fecha o livro.",
        fases = listOf(
            FaseDaLuta(100, "O Cobrador", "Anda nas pernas de pau e anota tudo."),
            FaseDaLuta(50, "Os Quatro Braços", "Quebra as pernas de pau e anda nos quatro braços, baixo e rápido. Agora ele penhora e fecha a conta."),
        ),
        bonus = listOf(
            BonusDeChefe("Conta Aberta", "Cada golpe que o herói leva vira uma dívida no livro: +10% no próximo golpe dele, até +50%. Ficar 6 s sem levar dano zera a conta."),
        ),
        golpes = listOf(
            GolpeDeChefe("Pisão", CIRCULO, PARADA, 0.6f, 3, 9, "Pisa com a perna de pau onde o herói está."),
            GolpeDeChefe("Pena Vermelha", LINHA, FICA, 0.8f, 7, 10, "Risca no chão uma linha de tinta vermelha, que fica molhada por 5 s. Quem é pego, ou pisa nela, fica marcado por 6 s, e cada dívida dele conta em dobro.", condicoes = listOf(MARCA)),
            GolpeDeChefe("Lanterna de Tinteiro", LEQUE, VOLTA, 0.8f, 6, 12, "Balança a lanterna de fogo verde na frente dele, para um lado e de volta para o outro.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Cobrança", LINHAS, EM_ORDEM, 1.1f, 11, 14, "Abre o livro-caixa e lê a conta em voz alta: as linhas de letras vermelhas atravessam o corredor uma de cada vez, na ordem dos números."),
            GolpeDeChefe("Penhora", LEQUE, EM_ORDEM, 0.9f, 16, 6, "Os quatro braços carimbam em volta dele, um lado de cada vez, na ordem dos números. Quem é carimbado tem a habilidade forte penhorada: o botão fica trancado por 8 s.", fase = 2, vezes = 4, condicoes = listOf(TRANCADO)),
            GolpeDeChefe("Fechamento do Mês", PAREDE, FECHA, 2.0f, 22, 20, "Fecha o livro: as duas capas vêm dos lados como duas paredes e cobram 4% por dívida anotada, até 20%. Só o vão do meio, onde as capas não se encostam, não pega.", fase = 2),
        ),
        fraqueza = "Pagar em dia: 6 s sem levar dano zeram a conta. E, empurrado contra uma pilha de livros nas pernas de pau, ele cai e fica tonto por 2 s.",
        momento = MomentoDoCompanheiro(
            Personagem.MOLL, 1,
            "Uma vez em cada fase, ela rouba a pena dele: \"Assina aqui... ué, cadê a pena?\" Por 10 s, ele não anota dívida nenhuma.",
        ),
    )

    private fun midra() = LutaDeChefe(
        Chefe.MIDRA, nivel = 512, sala = "Ala da Casa da Moeda",
        terreno = "Fornalhas e bigornas entre montes de moedas. As bigornas seguram os tiros, e os montes de moedas escondem como o trigo.",
        padrao = "Martela no ritmo da forja: um, dois, três, e de novo. Cada golpe deixa mais moedas no chão, e cada moeda a deixa mais dura: quanto mais a luta demora, mais cheia de moedas fica a sala.",
        fases = listOf(
            FaseDaLuta(100, "A Cunhadora", "Martela e cospe moedas."),
            FaseDaLuta(50, "A Boca Abre", "A moeda do corpo racha mais, a boca de dentes abre, e ela tenta cunhar o herói."),
        ),
        bonus = listOf(
            BonusDeChefe("Casco de Moedas", "Cada moeda no chão dá a ela 2% de defesa, até 30%."),
            BonusDeChefe("Baba de Ouro", "Por onde anda, deixa um rastro de ouro derretido, que queima por 3 s."),
        ),
        golpes = listOf(
            GolpeDeChefe("Martelo de Cunhar", CIRCULO, PARADA, 0.9f, 5, 16, "Bate o martelo de cunhar onde o herói está, soltando faíscas."),
            GolpeDeChefe("Moeda Quente", TIROS, QUICA, 0.9f, 10, 8, "Cospe 5 moedas em brasa, que quicam nas paredes e nas bigornas até esfriar. Onde param, ficam no chão."),
            GolpeDeChefe("Tenaz em Brasa", LINHA, VOLTA, 0.8f, 7, 14, "Estica a tenaz em linha reta, com a moeda em brasa na ponta, e a puxa de volta.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Cunhagem", XADREZ, EM_ORDEM, 1.4f, 15, 12, "O chão vira uma forma de cunhar: os quadrados com 1 descem como prensas, e os com 2 logo depois. Quem é pego vira moeda por 2 s, sem poder se mexer.", fase = 2, condicoes = listOf(PRESO)),
            GolpeDeChefe("Fornalha", RODA, CRESCE, 1.2f, 13, 18, "Abre a boca de dentes, e o calor da fornalha sai numa roda que cresce até a metade da sala.", fase = 2, condicoes = listOf(QUEIMADURA)),
        ),
        fraqueza = "As moedas frias: cada uma que o herói pega vale ouro e tira 2% da defesa dela. Ganância contra ganância.",
        momento = MomentoDoCompanheiro(
            Personagem.MOLL, 1,
            "Ela corre atrás das moedas frias (\"Isso aqui é meu, né?\") e tira 2 do chão a cada 10 s.",
        ),
    )

    private fun mamrak() = LutaDeChefe(
        Chefe.MAMRAK, nivel = 536, sala = "Cofre do Topo",
        terreno = "O cofre no alto da cidadela, com uma balança gigante e estátuas de ouro de gente de verdade. As estátuas seguram os tiros e são o abrigo do Leilão.",
        padrao = "Não luta de perto: paga para os outros lutarem. Fica longe, atrás das estátuas, joga com a sorte do herói e, quando perde, aposta mais alto.",
        fases = listOf(
            FaseDaLuta(100, "O Nobre", "Luta de longe, com as seis mãos."),
            FaseDaLuta(
                66, "A Oferta",
                "Para a luta e oferece 10 mil moedas para o herói ir embora. Um baú aparece no meio do cofre: tocar nele é aceitar, e o herói vira estátua de ouro, num fim de brincadeira (\"Tudo tem preço.\"). Para recusar, é só voltar a lutar.",
            ),
            FaseDaLuta(33, "O Leilão", "A máscara de ouro racha, e ele põe o cofre inteiro em leilão."),
        ),
        bonus = listOf(
            BonusDeChefe("Tudo Tem Preço", "Uma vez em cada fase, quando apanha muito, paga para não apanhar: ergue um escudo de moedas que segura 10% da vida dele."),
            BonusDeChefe("Mãos de Ladrão", "A cada 15 s, uma das seis mãos rouba o combo do herói, e o dano a mais do combo volta a zero."),
        ),
        golpes = listOf(
            GolpeDeChefe("Troco", TIROS, PARADA, 0.6f, 3, 8, "Joga o troco: 3 moedas em leque, de uma vez."),
            GolpeDeChefe("Balança", CIRCULO, FINTA, 1.1f, 7, 18, "Pesa o herói: um círculo embaixo de cada prato da balança. Só o do prato mais pesado, o que enche, cai de verdade."),
            GolpeDeChefe("Toque de Ouro", LINHA, SEGUE, 0.9f, 9, 12, "Aponta o dedo, que segue o herói por 1 s e para: o toque sai em linha reta. Quem é pego fica dourado e lento; no terceiro toque, vira estátua por 2 s.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Estátuas", NENHUMA, PARADA, 0f, 22, 0, "Acorda 2 Estátuas de Ouro, gente que ele transformou, para lutar por ele."),
            GolpeDeChefe("Bolsa Aberta", ANEL, FECHA, 1.0f, 12, 8, "Abre a bolsa: um anel de moedas vem da borda e fecha até ele, puxando o herói e as moedas do chão. Fique bem perto dele ou atravesse o anel com a esquiva.", fase = 2, condicoes = listOf(PUXAO)),
            GolpeDeChefe("Cara ou Coroa", METADE, FINTA, 1.6f, 15, 25, "Joga a moeda para o alto e marca as duas metades da zona. Quando a moeda cai, só a metade dela, cara ou coroa, enche e apanha.", fase = 2),
            GolpeDeChefe("Leilão", ZONA, PARADA, 2.0f, 22, 28, "\"Dou-lhe uma, dou-lhe duas...\" A cada batida do martelo, a marca enche um terço. No \"três\", a zona inteira apanha, menos atrás das estátuas.", fase = 3),
        ),
        fraqueza = "As estátuas: cada Estátua de Ouro derrubada volta a ser gente por um instante e foge, e Mamrak perde 5% da vida junto.",
        ajudantes = "Estátuas de Ouro: 2 de cada vez, lentas e duras. Derrubadas, voltam a ser gente e fogem.",
        momento = MomentoDoCompanheiro(
            Personagem.MOLL, 2,
            "Na Oferta, ela descobre que ele é o Zenji da Casa do Beco (\"...Zenji? O da casa?\"). Ela rouba a chave do cofre de uma das mãos dele, e o Tudo Tem Preço acaba até o fim da luta.",
        ),
    )

    // ---- Soberba: a Torre de Obsidiana --------------------------------------------------------

    private fun seraphel() = LutaDeChefe(
        Chefe.SERAPHEL, nivel = 637, sala = "Ala dos Espelhos",
        terreno = "Um salão cercado de espelhos altos, que seguram os tiros. No chão de vidro, só quem é de verdade tem sombra.",
        padrao = "Espelha o herói: fica do outro lado da sala, sempre na mesma distância, e responde a cada habilidade com a mesma, logo depois. Quem ataca sem pensar apanha do próprio golpe.",
        fases = listOf(
            FaseDaLuta(100, "O Espelho", "Copia o que vê o herói fazer."),
            FaseDaLuta(50, "O Salão", "O rosto de espelho racha mais, e ele se divide em cópias."),
        ),
        bonus = listOf(
            BonusDeChefe("Cópia Perfeita", "Copia a simples, a forte e a ult do herói, mas só depois de ver o herói usar cada uma nesta luta. A energia da ult dele enche como a do herói."),
            BonusDeChefe("Vaidade", "Cada crítico do herói racha o rosto dele, e ele para por 1,5 s para se olhar no espelho de mão."),
        ),
        golpes = listOf(
            GolpeDeChefe("Arma Espelhada", COPIA, PARADA, 0.5f, 2, 8, "Ataca com uma cópia de vidro da arma do herói, como o ataque normal dele."),
            GolpeDeChefe("Reflexo da Simples", COPIA, PARADA, 0.6f, 5, 10, "A simples do herói, copiada."),
            GolpeDeChefe("Reflexo da Forte", COPIA, PARADA, 0.9f, 12, 16, "A forte do herói, copiada."),
            GolpeDeChefe("Reflexo da Ult", COPIA, PARADA, 1.5f, 30, 28, "A ult da arma do herói, copiada, quando a energia dele enche."),
            GolpeDeChefe("Asas de Cacos", TIROS, VOLTA, 0.9f, 9, 10, "Sacode as asas: os cacos de espelho voam longe e voltam para as asas pelo mesmo caminho.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Reflexo Partido", LINHAS, QUICA, 1.2f, 14, 14, "Os espelhos da sala jogam de um para o outro o reflexo partido do rosto dele: 3 faixas que quicam de espelho em espelho.", fase = 2),
            GolpeDeChefe("Salão dos Reflexos", NENHUMA, PARADA, 0f, 25, 0, "Vira 3 iguais. As cópias não têm sombra, quebram com um golpe e repetem os golpes dele, com a metade do dano.", fase = 2),
        ),
        fraqueza = "Guardar as habilidades: o que ele não viu, ele não copia. E cada crítico o faz parar para se olhar.",
        ajudantes = "As cópias do Salão dos Reflexos: 2 de cada vez, a partir da fase 2.",
        momento = MomentoDoCompanheiro(
            Personagem.KAZAN, 2,
            "No Salão dos Reflexos, ele olha para o chão (\"O que tem sombra é o que apanha.\") e sempre vai no de verdade, que fica com a atenção presa nele.",
        ),
    )

    private fun varion() = LutaDeChefe(
        Chefe.VARION, nivel = 637, sala = "Pátio das Ordens",
        terreno = "Um pátio com estandartes da Aurora rasgados e colunas de obsidiana. As colunas seguram os tiros e a luz.",
        padrao = "Sempre a mesma ordem: corte, corte, avançar, fenda, e de novo. Quem decora a ordem sabe o que vem. Na fase 2, a Luz Fria entra no fim da ordem.",
        fases = listOf(
            FaseDaLuta(100, "O Cavaleiro", "Luta em ordem, golpe a golpe, sempre no mesmo ritmo."),
            FaseDaLuta(50, "A Luz Vaza", "A armadura racha mais, e a luz fria vaza pelos cristais dos ombros."),
        ),
        bonus = listOf(
            BonusDeChefe("Feito de Luz", "As habilidades de Luz curam Varion, em vez de machucar."),
            BonusDeChefe("Não Sente Dor", "Não sofre sangramento, veneno nem queimadura."),
            BonusDeChefe("Ordens", "A cada 30 s, para por 2 s com a cabeça inclinada, como quem ouve alguém. Nesse tempo, leva 50% a mais."),
        ),
        golpes = listOf(
            GolpeDeChefe("Corte Ordenado", LEQUE, PARADA, 0.7f, 3, 12, "Um corte de espada na frente dele, sempre no mesmo ritmo."),
            GolpeDeChefe("Ordem de Avançar", LINHA, EM_ORDEM, 1.0f, 9, 12, "Avança duas vezes em L, como o cavalo no tabuleiro: as duas faixas têm números. Atravessa os estandartes e só para nas colunas.", vezes = 2),
            GolpeDeChefe("Fenda de Luz", LINHA, ANDA, 1.2f, 11, 16, "A fenda do elmo abre, e uma faixa de luz fria anda pelo pátio, de uma borda à outra. Atrás de uma coluna, não pega.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Luz Fria", XADREZ, PARADA, 1.4f, 13, 14, "O pátio vira um tabuleiro, e a luz fria, sem cor nenhuma, cai em todas as casas de uma cor. Fique nas da outra.", fase = 2),
            GolpeDeChefe("Escudeiros sem Rosto", NENHUMA, PARADA, 0f, 22, 0, "Chama 2 Escudeiros sem Rosto: armaduras vazias, com a mesma luz por dentro.", fase = 2),
        ),
        fraqueza = "As Ordens: quando ele para para ouvir, leva 50% a mais. E nada de Luz: o ataque normal e as outras habilidades machucam.",
        ajudantes = "Escudeiros sem Rosto: 2 de cada vez, a partir da fase 2. Armaduras vazias, com luz por dentro.",
        momento = MomentoDoCompanheiro(
            Personagem.AKARI, 1,
            "Na primeira vez que ela usa a luz contra ele, Varion se cura. Ela percebe na hora (\"Ele... gosta da luz?\") e passa a só cuidar do herói.",
        ),
    )

    private fun lucendra() = LutaDeChefe(
        Chefe.LUCENDRA, nivel = 663, sala = "Topo da Torre",
        terreno = "Um círculo de obsidiana acima das nuvens. A borda é o vazio: quem cai volta pelo vento, mas perde 10% da vida.",
        padrao = "Fica no meio da torre, no ar, e luta de longe: espirais de vidro negro, preces embaixo do herói e o vento empurrando para a borda. Perto dela, quase nada pega.",
        fases = listOf(
            FaseDaLuta(100, "A Sacerdotisa", "Reza e atira do alto, sem pressa."),
            FaseDaLuta(66, "O Céu Abre", "As nuvens abrem, e o vento das asas sopra para a borda."),
            FaseDaLuta(33, "A Véspera", "Ela lembra da noite em que aceitou, e a torre inteira escurece."),
        ),
        bonus = listOf(
            BonusDeChefe("Ouvidos da Deusa", "Ela conhece as orações da Akari palavra por palavra: cada cura da Akari no herói cura Lucendra também."),
            BonusDeChefe("Olhos da Deusa", "Vagalumes dourados voam em volta dela, e cada um tira 10% do dano que ela leva, até 5. Um golpe derruba um vagalume."),
        ),
        golpes = listOf(
            GolpeDeChefe("Espiral de Obsidiana", TIROS, GIRA, 0.9f, 5, 10, "As seis asas soltam cacos de vidro negro numa espiral, que gira em volta dela."),
            GolpeDeChefe("Prece Invertida", CIRCULO, CRESCE, 1.1f, 8, 16, "Reza o rosário preto ao contrário: um círculo nasce embaixo do herói e cresce a cada conta. Quem é pego fica amaldiçoado por 6 s.", condicoes = listOf(MALDICAO)),
            GolpeDeChefe("Ajoelhe", ANEL, PARADA, 1.0f, 10, 10, "Abre as seis asas: um anel de sombra em volta dela. Bem perto dela, não pega. Quem é pego cai de joelhos por 1 s.", condicoes = listOf(ATORDOADO)),
            GolpeDeChefe("Vagalumes", NENHUMA, PARADA, 0f, 25, 0, "Chama de volta os vagalumes dourados, até 5."),
            GolpeDeChefe("As Nuvens Abrem", LINHAS, ANDA, 1.6f, 15, 20, "As nuvens abrem em faixas, e a luz do eclipse anda pela torre de uma borda à outra. Fique no vão entre as faixas.", fase = 2),
            GolpeDeChefe("Vento das Asas", METADE, PARADA, 1.4f, 14, 10, "Bate as seis asas: o vento varre metade da torre e empurra para a borda.", fase = 2, condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Eu Aceitei", ZONA, PARADA, 2.2f, 22, 32, "A zona inteira apanha, menos embaixo das asas dela: o único lugar seguro é ao lado dela.", fase = 3),
        ),
        fraqueza = "Os vagalumes: derrubados, deixam de protegê-la. E, na fase 3, o lugar mais seguro é bem perto dela.",
        ajudantes = "Vagalumes dourados, os olhos da Deusa: até 5. Não atacam; só protegem.",
        momento = MomentoDoCompanheiro(
            Personagem.AKARI, 3,
            "Ela ouve Lucendra rezar as orações dela, palavra por palavra. Na fase 3, para de usar as orações da Igreja e reza com as próprias palavras: as curas dela voltam a ser só do herói, e o Ouvidos da Deusa acaba.",
        ),
    )

    // ---- O Rei: o Castelo do Eclipse ----------------------------------------------------------

    private fun diabolus() = LutaDeChefe(
        Chefe.DIABOLUS, nivel = 825, sala = "Sala do Trono",
        terreno = "Uma sala enorme sob a lua de sangue, com as espadas dos heróis antigos fincadas no chão. O trono faz sombra, e a sombra é o abrigo da Lua de Sangue.",
        padrao = "Luta como o herói que foi: lê o herói, esquiva das habilidades fortes e pune quem ataca sem pensar. Na fase 2, cada golpe da espada abre caminho para um da coroa.",
        fases = listOf(
            FaseDaLuta(100, "Julius", "Luta como o espadachim que foi, só com a espada."),
            FaseDaLuta(60, "A Coroa", "Entre uma fase e a outra, cantarola a canção de ninar de Aurora. Depois, luta com o poder da coroa."),
            FaseDaLuta(15, "Antes que Ela Venha", "Para de se defender: \"Rápido. Antes que ela venha.\"", ataca = false),
        ),
        bonus = listOf(
            BonusDeChefe("O Herói que Foi", "Tem a esquiva do herói, com 2 cargas que voltam em 6 s, e a usa para escapar das habilidades fortes."),
            BonusDeChefe("A Mão que Hesita", "Uma vez na luta, o golpe que derrubaria o herói para no ar (\"Ainda não.\"), e o herói fica com 1 de vida."),
            BonusDeChefe("Proteção da Coroa", "Os efeitos ruins duram a metade nele.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Esgrima de Julius", LEQUE, SEGUE, 0.6f, 4, 10, "Três cortes rápidos da espada longa. Entre um e outro, ele vira para onde o herói está, e cada corte tem a sua marca.", vezes = 3),
            GolpeDeChefe("Guarda Antiga", LEQUE, PARADA, 1.0f, 9, 14, "Fica em guarda por 1 s, com a espada na frente. Quem ataca de frente nessa hora é aparado e leva o corte de volta."),
            GolpeDeChefe("Investida da Aurora", LINHA, PARADA, 0.8f, 8, 18, "Avança em linha reta com a espada na frente, como o herói que ele foi."),
            GolpeDeChefe("Coroa de Raios", CRUZ, GIRA, 1.2f, 10, 22, "Os raios da coroa disparam em cruz, a partir dele, e giram um quarto de volta. Ande junto com o vão entre eles.", fase = 2, condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Canção de Ninar", RODA, PARADA, 1.5f, 18, 0, "Cantarola a canção de ninar de Aurora. Quem está perto fica com sono, 50% mais lento por 4 s.", fase = 2, condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Reis Passados", LINHAS, VOLTA, 1.3f, 16, 16, "As espadas dos heróis antigos saem do chão, atravessam a sala em 4 linhas marcadas e voltam para o lugar delas.", fase = 2),
            GolpeDeChefe("Lua de Sangue", ZONA, ANDA, 2.0f, 20, 30, "A lua de sangue atravessa o céu e queima a sala inteira. Só a sombra do trono não pega, e a sombra anda pelo chão junto com a lua.", fase = 2),
        ),
        fraqueza = "A falha de herói: depois da Investida da Aurora, ele fica 1,5 s de costas, sem esquiva, como todo herói que avança demais.",
        momento = MomentoDoCompanheiro(
            Personagem.PIARO, 2,
            "Ele acerta a coroa com a lança que Julius guardou por 45 anos, e Diabolus fica tonto por 3 s: \"Você veio buscar, Piaro.\"",
        ),
    )
}
