package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.combate.Condicao.*
import io.github.filipe00x.rpg.combate.FormaDoAviso.*
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem

/**
 * A forma da marca que o chefe desenha no chão antes de um golpe. Os monstros comuns só marcam
 * círculos e linhas. Os chefes têm também as formas grandes ([grande]), que cobrem boa parte da zona
 * da luta, como a chuva e a metade.
 */
enum class FormaDoAviso(val nome: String, val descricao: String, val grande: Boolean = false) {
    CIRCULO("Círculo", "Um círculo no chão. É só sair de dentro."),
    LINHA("Linha", "Uma faixa reta que sai do chefe. Saia para o lado."),
    LEQUE("Leque", "Um leque na frente do chefe. Vá para o lado ou para as costas dele."),
    RODA("Roda", "Uma roda grande em volta do próprio chefe. Fique longe dele."),
    CRUZ("Cruz", "Duas faixas que se cruzam no chefe. Fique entre elas."),
    LINHAS("Linhas", "Várias faixas que cruzam a zona de um lado ao outro. Fique entre elas.", grande = true),
    CHUVA("Chuva", "Vários círculos pela zona, que caem um depois do outro.", grande = true),
    METADE("Metade", "Metade da zona da luta. Corra para a outra metade.", grande = true),
    ZONA("Zona inteira", "A zona inteira, menos o abrigo que a luta mostra.", grande = true),
    COPIA("Cópia", "A mesma área da habilidade do herói que o chefe copiou."),
    NENHUMA("Sem marca", "Não machuca: chama ajudantes ou muda a luta."),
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
 * tempo, em segundos, a marca fica no chão antes do golpe sair, no celular; no relógio, ela dura
 * [LutasDeChefe.AVISO_NO_RELOGIO] vezes isso. [vezes] conta os golpes em sequência, cada um com a
 * sua marca. O chefe passa a usar o golpe na [fase] dita e continua com ele nas fases seguintes.
 */
class GolpeDeChefe(
    val nome: String,
    val forma: FormaDoAviso,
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

    // ---- Ira: a Fortaleza Escarlate -----------------------------------------------------------

    private fun leonel() = LutaDeChefe(
        Chefe.LEONEL, nivel = 13, sala = "Ala do Carniceiro",
        terreno = "Um salão de pedra com 4 pilares e ganchos de carne pendurados no teto. Os pilares " +
            "seguram os tiros e o gancho, e cada um aguenta 2 batidas da Corrida Cega antes de cair.",
        fases = listOf(
            FaseDaLuta(100, "O Carniceiro", "Luta com o cutelo e o gancho, como o Rhazor lutava. A armadura de cavaleiro ainda cobre metade do corpo."),
            FaseDaLuta(50, "O Prometido", "A máscara de javali fecha no rosto. Ele puxa a espada de cavaleiro com a mão que ainda é dele e fica 20% mais rápido."),
        ),
        bonus = listOf(
            BonusDeChefe("Braço que não Para", "Não é empurrado e não fica tonto com os golpes do herói. Só um pilar o derruba."),
            BonusDeChefe("O Cavaleiro Resiste", "A cada 20 s, o cavaleiro que ainda está lá dentro segura o braço: Leonel para por 2 s e leva 50% a mais.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Cutelada", LEQUE, 0.6f, 3, 10, "Um golpe largo de cutelo na frente dele.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Corrida Cega", LINHA, 1.0f, 8, 20, "Corre em linha reta e só para quando bate em alguma coisa. Se bater num pilar, fica tonto por 3 s."),
            GolpeDeChefe("Fisgada", LINHA, 0.8f, 10, 8, "Joga o gancho de carne preso na corrente e puxa quem pegar até a frente dele. Um pilar no caminho segura o gancho.", condicoes = listOf(PUXAO)),
            GolpeDeChefe("Chuva de Ganchos", CHUVA, 1.2f, 14, 12, "Corta as correntes do teto, e os ganchos de carne caem nos círculos marcados.", fase = 2),
            GolpeDeChefe("Berrante Tardio", RODA, 1.2f, 20, 10, "Toca o berrante. O som empurra todo mundo para longe, e 2 Cavaleiros Caídos levantam para responder ao chamado.", fase = 2, condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Espada do Prometido", LEQUE, 0.8f, 12, 10, "Corta 3 vezes com a espada de cavaleiro, cada corte com a sua marca.", fase = 2, vezes = 3),
        ),
        fraqueza = "Os pilares: a Corrida Cega que bate num pilar deixa Leonel tonto por 3 s. Fique com um pilar nas costas e saia da frente na hora.",
        ajudantes = "Cavaleiros Caídos, os Cavaleiros da Aurora que Karzog matou: 2 a cada Berrante Tardio, no máximo 4. Lentos e de escudo, caem com poucos golpes.",
        momento = MomentoDoCompanheiro(Personagem.AKARI, 2, "Ela chama Leonel pelo nome cada vez que o cavaleiro resiste, e a pausa dura 3 s em vez de 2."),
    )

    private fun skarna() = LutaDeChefe(
        Chefe.SKARNA, nivel = 14, sala = "Ala dos Duelos",
        terreno = "Um salão comprido e vazio, com as marcas dos duelos riscadas nas paredes. Não tem onde se esconder: é um duelo.",
        fases = listOf(
            FaseDaLuta(100, "A Duelista", "Luta com uma lâmina só e não larga o herói."),
            FaseDaLuta(50, "Sem Capa", "Joga a capa fora e luta com duas lâminas: fica 20% mais rápida, e a Estocada Rubra vem duas vezes seguidas."),
        ),
        bonus = listOf(
            BonusDeChefe("Rancor", "Marca o herói no começo da luta e só ataca ele. Nem a provocação do Kazan a tira do herói."),
            BonusDeChefe("Sangue Quente", "Cada golpe que acerta o herói a deixa 10% mais rápida, até 50%."),
        ),
        golpes = listOf(
            GolpeDeChefe("Estocada Rubra", LINHA, 0.5f, 2, 8, "Uma estocada longa e rápida com a lâmina fina.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Ciranda de Aço", CIRCULO, 0.6f, 9, 9, "Gira 3 vezes, e cada giro corta um círculo onde o herói está.", vezes = 3),
            GolpeDeChefe("Passo Vermelho", CIRCULO, 0.5f, 12, 12, "Some num rastro vermelho e aparece atrás do herói. O corte vem logo depois, marcado no chão."),
            GolpeDeChefe("Meia-Lua Rubra", METADE, 1.5f, 18, 25, "Passa a lâmina numa meia-lua que corta metade da zona inteira.", fase = 2),
            GolpeDeChefe("Círculo do Duelo", NENHUMA, 0f, 25, 0, "Risca no chão uma roda de sangue em volta dela e do herói. Por 10 s, ninguém entra nem sai: os companheiros ficam do lado de fora.", fase = 2),
        ),
        fraqueza = "A esquiva perfeita: zera o Sangue Quente e a deixa parada por 1 s. É a primeira lição do Piaro: o difícil é não apanhar.",
    )

    private fun karzog() = LutaDeChefe(
        Chefe.KARZOG, nivel = 15, sala = "Topo da Fortaleza",
        terreno = "O pátio no alto da fortaleza, com braseiros acesos e a vista dos Campos em guerra. Os braseiros seguram os tiros, e quem é empurrado contra um deles fica tonto.",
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
            GolpeDeChefe("Escudada", LEQUE, 0.6f, 3, 10, "Bate com o escudo na frente dele."),
            GolpeDeChefe("Montante Partido", CIRCULO, 1.0f, 7, 18, "Desce o montante quebrado num círculo na frente dele. Quem é pego fica atordoado por 0,5 s.", condicoes = listOf(ATORDOADO)),
            GolpeDeChefe("Paredão", LINHA, 1.0f, 10, 12, "Avança com o escudo na frente, numa faixa larga, e empurra tudo o que estiver no caminho.", condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Toque de Guerra", NENHUMA, 0f, 20, 0, "Bate o montante no escudo, e 3 Soldados Mortos levantam do chão."),
            GolpeDeChefe("Chuva de Brasas", CHUVA, 1.4f, 14, 15, "A juba de fogo solta brasas, que caem nos círculos marcados e deixam o chão queimando por 4 s.", fase = 2, condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Grito do Escudo", RODA, 1.2f, 12, 10, "O rosto de lava do escudo grita por socorro: uma roda em volta dele, que empurra e deixa lento.", fase = 3, condicoes = listOf(EMPURRAO, LENTIDAO)),
            GolpeDeChefe("Vila em Chamas", METADE, 1.8f, 16, 25, "Metade do pátio vira a vila em chamas que ninguém salvou. A cada vez, muda de lado.", fase = 3, condicoes = listOf(QUEIMADURA)),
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
        Chefe.BULGOR, nivel = 20, sala = "Ala do Lamaçal",
        terreno = "Um lamaçal dentro do castelo, com ilhas de terra seca. As poças rasas deixam todo mundo lento, e as touceiras de junco escondem como o trigo.",
        fases = listOf(
            FaseDaLuta(100, "A Fome", "Come tudo o que chega perto."),
            FaseDaLuta(50, "A Vila Afunda", "A vila das costas dele desaba na água. Mais leve, ele pula mais vezes, e o Engolir pede 12 toques para escapar."),
        ),
        bonus = listOf(
            BonusDeChefe("Barriga sem Fundo", "Tudo o que ele engole cura 5% da vida dele: girinos, sapos e o herói."),
            BonusDeChefe("Couro de Lodo", "Dentro da água, leva 30% menos dano."),
        ),
        golpes = listOf(
            GolpeDeChefe("Língua", LINHA, 0.7f, 5, 10, "A língua comprida sai em linha reta e puxa quem pegar até a boca.", condicoes = listOf(PUXAO)),
            GolpeDeChefe("Engolir", LEQUE, 1.0f, 12, 5, "Abre a boca enorme na frente dele. Quem é pego é engolido e perde 5% da vida por segundo até escapar: tocando rápido 8 vezes, ou quando alguém bate na barriga dele.", drena = true, condicoes = listOf(PRESO)),
            GolpeDeChefe("Barrigada", CIRCULO, 1.2f, 10, 22, "Pula alto e cai de barriga onde o herói estava. O chão treme, e quem está perto fica lento.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Arroto", METADE, 1.4f, 14, 12, "Um bafo verde e podre que cobre metade da zona e envenena.", fase = 2, condicoes = listOf(VENENO)),
            GolpeDeChefe("Girinos", NENHUMA, 0f, 20, 0, "Cospe 4 girinos na água. Em 15 s, eles viram sapos, e ele come os sapos para se curar.", fase = 2),
        ),
        fraqueza = "A terra seca: fora da água, ele perde o Couro de Lodo, e uma Barrigada na terra o deixa de barriga para cima por 2 s.",
        ajudantes = "Girinos: 4 de cada vez, a partir da fase 2. Caem com um golpe, mas, se ficarem 15 s na água, viram sapos.",
        momento = MomentoDoCompanheiro(
            Personagem.BERTA, 1,
            "Quando o herói é engolido, ela corre e bate na barriga do sapo com a frigideira: \"Cospe, sapo mal-educado!\" É o jeito mais rápido de escapar.",
        ),
    )

    private fun vessa() = LutaDeChefe(
        Chefe.VESSA, nivel = 20, sala = "Ala do Bosque Afogado",
        terreno = "Árvores mortas dentro da água rasa, com uma poça de sangue no meio. As árvores seguram os tiros e o fio vermelho.",
        fases = listOf(
            FaseDaLuta(100, "A Bruxa", "Rouba vida de longe, com um fio só."),
            FaseDaLuta(50, "O Capuz Abre", "O capuz de anéis abre: agora são dois fios de uma vez, e ela some na poça de sangue."),
        ),
        bonus = listOf(
            BonusDeChefe("Coração Roubado", "O coração no buraco do peito bate e a cura 1% da vida por segundo. Cada crítico do herói faz o coração falhar e para a cura por 4 s."),
            BonusDeChefe("Sede", "Toda a vida que ela rouba vira vida dela."),
        ),
        golpes = listOf(
            GolpeDeChefe("Fio Vermelho", LINHA, 0.8f, 9, 3, "Um fio de sangue liga a garra dela ao herói e rouba 3% da vida por segundo. Quebra atrás de uma árvore, ou quando o herói se afasta bastante.", drena = true),
            GolpeDeChefe("Mordida de Lampreia", LEQUE, 0.6f, 4, 12, "A boca de lampreia morde na frente dela.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Gomos", CHUVA, 1.0f, 11, 10, "Solta gomos de sanguessuga, que caem nos círculos marcados e ficam no chão por 5 s, mordendo quem pisa.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Transfusão", ZONA, 1.6f, 18, 15, "Puxa o sangue da zona inteira. Só atrás de uma árvore não pega.", fase = 2),
            GolpeDeChefe("Mergulho no Sangue", CIRCULO, 1.0f, 12, 18, "Afunda na poça de sangue e sai embaixo do herói.", fase = 2),
        ),
        fraqueza = "As árvores: atrás delas, o fio quebra e a Transfusão não pega. Cada fio quebrado a deixa tonta por 1 s.",
    )

    private fun vorag() = LutaDeChefe(
        Chefe.VORAG, nivel = 21, sala = "Cozinha Afundada",
        terreno = "A cozinha no alto do castelo, alagada até o joelho, com um caldeirão gigante no meio, que segura os tiros. A cada fase, a água sobe.",
        fases = listOf(
            FaseDaLuta(100, "O Cozinheiro", "Luta com a concha e o caldeirão, chorando enquanto come."),
            FaseDaLuta(66, "A Fome", "A água sobe até a cintura e deixa todo mundo mais lento, e as gavinhas acordam."),
            FaseDaLuta(33, "O Brejo", "Uma metade da cozinha afunda de cada vez."),
        ),
        bonus = listOf(
            BonusDeChefe("Nada Enche", "A cada 15 s, para e come o que tiver perto (pedaços da casa, musgo e os próprios ajudantes) e cura 4%. Um ajudante comido cura 8%."),
            BonusDeChefe("Pança de Ferro", "Não é empurrado e não fica tonto."),
        ),
        golpes = listOf(
            GolpeDeChefe("Conchada", LEQUE, 0.9f, 4, 15, "Bate com a concha de pau gigante na frente dele."),
            GolpeDeChefe("Caldeirão Fervendo", CHUVA, 1.3f, 12, 14, "Vira o caldeirão: o ensopado fervendo cai nos círculos marcados e deixa poças quentes por 4 s.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Banquete", NENHUMA, 0f, 20, 0, "Chama 4 Comilões, bocas do brejo com pernas, que correm atrás de comida."),
            GolpeDeChefe("Mordida da Fome", LINHA, 1.2f, 14, 25, "Avança de boca aberta em linha reta e cura o mesmo que tirar.", fase = 2),
            GolpeDeChefe("Gavinhas", CRUZ, 1.0f, 12, 14, "As gavinhas pretas, cheias de boquinhas, saem dele em cruz e agarram quem estiver no caminho.", fase = 2, condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("O Brejo Sobe", METADE, 2.0f, 20, 20, "Metade da cozinha vira água funda por 8 s. Quem fica lá é puxado para o fundo e cuspido na margem.", fase = 3),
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
        Chefe.KOBRIX, nivel = 26, sala = "Ala do Cartório",
        terreno = "Corredores estreitos entre pilhas de livros-caixa, que seguram os tiros.",
        fases = listOf(
            FaseDaLuta(100, "O Cobrador", "Anda nas pernas de pau e anota tudo."),
            FaseDaLuta(50, "Os Quatro Braços", "Quebra as pernas de pau e anda nos quatro braços, baixo e rápido. Agora ele penhora e fecha a conta."),
        ),
        bonus = listOf(
            BonusDeChefe("Conta Aberta", "Cada golpe que o herói leva vira uma dívida no livro: +10% no próximo golpe dele, até +50%. Ficar 6 s sem levar dano zera a conta."),
        ),
        golpes = listOf(
            GolpeDeChefe("Pisão", CIRCULO, 0.6f, 3, 9, "Pisa com a perna de pau onde o herói está."),
            GolpeDeChefe("Pena Vermelha", LINHA, 0.8f, 7, 10, "Risca uma linha de tinta vermelha no chão. Quem é pego fica marcado por 6 s, e cada dívida dele conta em dobro.", condicoes = listOf(MARCA)),
            GolpeDeChefe("Lanterna de Tinteiro", LEQUE, 0.7f, 6, 12, "Balança na frente dele a lanterna de fogo verde.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Cobrança", CRUZ, 1.0f, 11, 14, "Abre o livro-caixa e lê a conta em voz alta: duas faixas de letras vermelhas, em cruz."),
            GolpeDeChefe("Penhora", LINHA, 0.9f, 16, 6, "Joga a corrente do livro. Quem é pego tem a habilidade forte penhorada: o botão fica trancado por 8 s.", fase = 2, condicoes = listOf(TRANCADO)),
            GolpeDeChefe("Fechamento do Mês", ZONA, 2.0f, 22, 20, "Fecha o livro, e a zona inteira paga 4% por dívida anotada, até 20%. Atrás das pilhas de livros, não pega.", fase = 2),
        ),
        fraqueza = "Pagar em dia: 6 s sem levar dano zeram a conta. E, empurrado contra uma pilha de livros nas pernas de pau, ele cai e fica tonto por 2 s.",
        momento = MomentoDoCompanheiro(
            Personagem.MOLL, 1,
            "Uma vez em cada fase, ela rouba a pena dele: \"Assina aqui... ué, cadê a pena?\" Por 10 s, ele não anota dívida nenhuma.",
        ),
    )

    private fun midra() = LutaDeChefe(
        Chefe.MIDRA, nivel = 26, sala = "Ala da Casa da Moeda",
        terreno = "Fornalhas e bigornas entre montes de moedas. As bigornas seguram os tiros, e os montes de moedas escondem como o trigo.",
        fases = listOf(
            FaseDaLuta(100, "A Cunhadora", "Martela e cospe moedas."),
            FaseDaLuta(50, "A Boca Abre", "A moeda do corpo racha mais, a boca de dentes abre, e ela tenta cunhar o herói."),
        ),
        bonus = listOf(
            BonusDeChefe("Casco de Moedas", "Cada moeda no chão dá a ela 2% de defesa, até 30%."),
            BonusDeChefe("Baba de Ouro", "Por onde anda, deixa um rastro de ouro derretido, que queima por 3 s."),
        ),
        golpes = listOf(
            GolpeDeChefe("Martelo de Cunhar", CIRCULO, 0.9f, 5, 16, "Bate o martelo de cunhar onde o herói está, soltando faíscas."),
            GolpeDeChefe("Chuva de Moedas", CHUVA, 1.2f, 10, 8, "Cospe moedas em brasa para o alto. Elas caem nos círculos marcados e, por 6 s, quem pisa nelas gruda por 1 s. Depois, esfriam.", condicoes = listOf(PRESO)),
            GolpeDeChefe("Tenaz em Brasa", LEQUE, 0.7f, 7, 14, "Aperta na frente dela a tenaz com a moeda em brasa.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Cunhagem", CIRCULO, 1.5f, 15, 10, "Marca um círculo embaixo do herói. Quem fica nele vira moeda por 2 s, sem poder se mexer.", fase = 2, condicoes = listOf(PRESO)),
            GolpeDeChefe("Fornalha", RODA, 1.2f, 13, 18, "Abre a boca de dentes, e o calor da fornalha sai numa roda em volta dela.", fase = 2, condicoes = listOf(QUEIMADURA)),
        ),
        fraqueza = "As moedas frias: cada uma que o herói pega vale ouro e tira 2% da defesa dela. Ganância contra ganância.",
        momento = MomentoDoCompanheiro(
            Personagem.MOLL, 1,
            "Ela corre atrás das moedas frias (\"Isso aqui é meu, né?\") e tira 2 do chão a cada 10 s.",
        ),
    )

    private fun mamrak() = LutaDeChefe(
        Chefe.MAMRAK, nivel = 27, sala = "Cofre do Topo",
        terreno = "O cofre no alto da cidadela, com uma balança gigante e estátuas de ouro de gente de verdade. As estátuas seguram os tiros e são o abrigo do Leilão.",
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
            GolpeDeChefe("Troco", LINHA, 0.6f, 3, 8, "Joga o troco: 3 moedas em linha reta, de uma vez."),
            GolpeDeChefe("Balança", CIRCULO, 1.1f, 7, 18, "Pesa o herói: dois círculos no chão, um de cada prato. Só o mais escuro, o mais pesado, cai de verdade."),
            GolpeDeChefe("Toque de Ouro", LINHA, 0.9f, 9, 12, "Aponta o dedo: quem é pego fica dourado e lento. No terceiro toque, vira estátua por 2 s.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Estátuas", NENHUMA, 0f, 22, 0, "Acorda 2 Estátuas de Ouro, gente que ele transformou, para lutar por ele."),
            GolpeDeChefe("Bolsa Aberta", RODA, 1.0f, 12, 8, "Abre a bolsa e puxa para perto dele o herói e as moedas do chão.", fase = 2, condicoes = listOf(PUXAO)),
            GolpeDeChefe("Cara ou Coroa", METADE, 1.6f, 15, 25, "Joga a moeda para o alto. Se der cara, a metade da esquerda apanha; se der coroa, a da direita.", fase = 2),
            GolpeDeChefe("Leilão", ZONA, 2.0f, 22, 28, "\"Dou-lhe uma, dou-lhe duas...\" A cada batida do martelo, a marca enche um terço. No \"três\", a zona inteira apanha, menos atrás das estátuas.", fase = 3),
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
        Chefe.SERAPHEL, nivel = 32, sala = "Ala dos Espelhos",
        terreno = "Um salão cercado de espelhos altos, que seguram os tiros. No chão de vidro, só quem é de verdade tem sombra.",
        fases = listOf(
            FaseDaLuta(100, "O Espelho", "Copia o que vê o herói fazer."),
            FaseDaLuta(50, "O Salão", "O rosto de espelho racha mais, e ele se divide em cópias."),
        ),
        bonus = listOf(
            BonusDeChefe("Cópia Perfeita", "Copia a simples, a forte e a ult do herói, mas só depois de ver o herói usar cada uma nesta luta. A energia da ult dele enche como a do herói."),
            BonusDeChefe("Vaidade", "Cada crítico do herói racha o rosto dele, e ele para por 1,5 s para se olhar no espelho de mão."),
        ),
        golpes = listOf(
            GolpeDeChefe("Arma Espelhada", COPIA, 0.5f, 2, 8, "Ataca com uma cópia de vidro da arma do herói, como o ataque normal dele."),
            GolpeDeChefe("Reflexo da Simples", COPIA, 0.6f, 5, 10, "A simples do herói, copiada."),
            GolpeDeChefe("Reflexo da Forte", COPIA, 0.9f, 12, 16, "A forte do herói, copiada."),
            GolpeDeChefe("Reflexo da Ult", COPIA, 1.5f, 30, 28, "A ult da arma do herói, copiada, quando a energia dele enche."),
            GolpeDeChefe("Asas de Cacos", CHUVA, 1.0f, 9, 10, "Sacode as asas de cacos de espelho, e os cacos caem nos círculos marcados.", condicoes = listOf(SANGRAMENTO)),
            GolpeDeChefe("Salão dos Reflexos", NENHUMA, 0f, 25, 0, "Vira 3 iguais. As cópias não têm sombra, quebram com um golpe e repetem os golpes dele, com a metade do dano.", fase = 2),
        ),
        fraqueza = "Guardar as habilidades: o que ele não viu, ele não copia. E cada crítico o faz parar para se olhar.",
        ajudantes = "As cópias do Salão dos Reflexos: 2 de cada vez, a partir da fase 2.",
        momento = MomentoDoCompanheiro(
            Personagem.KAZAN, 2,
            "No Salão dos Reflexos, ele olha para o chão (\"O que tem sombra é o que apanha.\") e sempre vai no de verdade, que fica com a atenção presa nele.",
        ),
    )

    private fun varion() = LutaDeChefe(
        Chefe.VARION, nivel = 32, sala = "Pátio das Ordens",
        terreno = "Um pátio com estandartes da Aurora rasgados e colunas de obsidiana. As colunas seguram os tiros e a luz.",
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
            GolpeDeChefe("Corte Ordenado", LEQUE, 0.7f, 3, 12, "Um corte de espada na frente dele, sempre no mesmo ritmo."),
            GolpeDeChefe("Ordem de Avançar", LINHA, 1.0f, 9, 20, "Avança em linha reta sem desviar de nada. Atravessa os estandartes e só para nas colunas."),
            GolpeDeChefe("Fenda de Luz", LINHA, 1.2f, 11, 16, "A fenda do elmo solta um raio de luz fria em linha reta.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Luz Fria", CHUVA, 1.4f, 13, 14, "Levanta a espada, e raios de uma luz fria, sem cor nenhuma, caem nos círculos marcados.", fase = 2),
            GolpeDeChefe("Escudeiros sem Rosto", NENHUMA, 0f, 22, 0, "Chama 2 Escudeiros sem Rosto: armaduras vazias, com a mesma luz por dentro.", fase = 2),
        ),
        fraqueza = "As Ordens: quando ele para para ouvir, leva 50% a mais. E nada de Luz: o ataque normal e as outras habilidades machucam.",
        ajudantes = "Escudeiros sem Rosto: 2 de cada vez, a partir da fase 2. Armaduras vazias, com luz por dentro.",
        momento = MomentoDoCompanheiro(
            Personagem.AKARI, 1,
            "Na primeira vez que ela usa a luz contra ele, Varion se cura. Ela percebe na hora (\"Ele... gosta da luz?\") e passa a só cuidar do herói.",
        ),
    )

    private fun lucendra() = LutaDeChefe(
        Chefe.LUCENDRA, nivel = 33, sala = "Topo da Torre",
        terreno = "Um círculo de obsidiana acima das nuvens. A borda é o vazio: quem cai volta pelo vento, mas perde 10% da vida.",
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
            GolpeDeChefe("Raio de Obsidiana", LINHA, 0.9f, 5, 14, "Um raio de vidro negro sai das asas em linha reta."),
            GolpeDeChefe("Prece Invertida", CIRCULO, 1.1f, 8, 16, "Reza o rosário preto ao contrário: um círculo embaixo do herói, que amaldiçoa por 6 s.", condicoes = listOf(MALDICAO)),
            GolpeDeChefe("Ajoelhe", RODA, 1.0f, 10, 10, "Abre as seis asas: uma roda em volta dela. Quem é pego cai de joelhos por 1 s.", condicoes = listOf(ATORDOADO)),
            GolpeDeChefe("Vagalumes", NENHUMA, 0f, 25, 0, "Chama de volta os vagalumes dourados, até 5."),
            GolpeDeChefe("As Nuvens Abrem", METADE, 1.8f, 15, 26, "As nuvens abrem sobre metade da torre, e a luz do eclipse cai ali.", fase = 2),
            GolpeDeChefe("Vento das Asas", LINHA, 1.2f, 14, 10, "Bate as seis asas: uma faixa larga de vento, que empurra para a borda.", fase = 2, condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Eu Aceitei", ZONA, 2.2f, 22, 32, "A zona inteira apanha, menos embaixo das asas dela: o único lugar seguro é ao lado dela.", fase = 3),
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
        Chefe.DIABOLUS, nivel = 40, sala = "Sala do Trono",
        terreno = "Uma sala enorme sob a lua de sangue, com as espadas dos heróis antigos fincadas no chão. O trono faz sombra, e a sombra é o abrigo da Lua de Sangue.",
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
            GolpeDeChefe("Esgrima de Julius", LEQUE, 0.6f, 4, 10, "Três cortes rápidos da espada longa, cada um com a sua marca.", vezes = 3),
            GolpeDeChefe("Guarda Antiga", LEQUE, 1.0f, 9, 14, "Fica em guarda por 1 s, com a espada na frente. Quem ataca de frente nessa hora é aparado e leva o corte de volta."),
            GolpeDeChefe("Investida da Aurora", LINHA, 0.8f, 8, 18, "Avança em linha reta com a espada na frente, como o herói que ele foi."),
            GolpeDeChefe("Coroa de Raios", CRUZ, 1.2f, 10, 22, "Os raios da coroa disparam em cruz, a partir dele.", fase = 2, condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Canção de Ninar", RODA, 1.5f, 18, 0, "Cantarola a canção de ninar de Aurora. Quem está perto fica com sono, 50% mais lento por 4 s.", fase = 2, condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Reis Passados", LINHAS, 1.3f, 16, 16, "As espadas dos heróis antigos saem do chão e voam pela sala, em 4 linhas marcadas.", fase = 2),
            GolpeDeChefe("Lua de Sangue", ZONA, 2.0f, 20, 30, "A lua de sangue brilha forte e queima a sala inteira, menos a sombra do trono.", fase = 2),
        ),
        fraqueza = "A falha de herói: depois da Investida da Aurora, ele fica 1,5 s de costas, sem esquiva, como todo herói que avança demais.",
        momento = MomentoDoCompanheiro(
            Personagem.PIARO, 2,
            "Ele acerta a coroa com a lança que Julius guardou por 45 anos, e Diabolus fica tonto por 3 s: \"Você veio buscar, Piaro.\"",
        ),
    )
}
