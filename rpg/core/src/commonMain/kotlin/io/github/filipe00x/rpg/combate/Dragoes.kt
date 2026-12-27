package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.CorDoDragao
import io.github.filipe00x.rpg.combate.Condicao.*
import io.github.filipe00x.rpg.combate.FormaDoAviso.*
import io.github.filipe00x.rpg.combate.MovimentoDaMarca.*
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * Os 4 Altos Dragões. Perderam a Guerra do Céu contra Paimon e juraram nunca mais lutar no mundo dos
 * homens, mas cada um pode dar o seu coração, o Coração do Dragão, a um mortal por ciclo, depois de
 * uma prova. [de] é o pedaço que entra no nome da classe com o dragão ("Espadachim da Tempestade"),
 * [testa] é o que a prova dele testa no herói e [arma], o visual que a bênção dele dá às armas.
 */
enum class Dragao(
    val nome: String,
    val titulo: String,
    val feminino: Boolean,
    val elemento: String,
    val de: String,
    val regiao: Regiao,
    val covil: String,
    val testa: String,
    val personagem: Personagem,
    val arma: CorDoDragao,
) {
    VOLTHERON(
        "Voltheron", "o Dragão da Tempestade", feminino = false, "Raio", "da Tempestade",
        Regiao.MONTES_DE_FERRO, "Pico da Tempestade", "A coragem", Personagem.VOLTHERON, CorDoDragao.TEMPESTADE,
    ),
    NERISSA(
        "Nerissa", "a Dragoa das Marés", feminino = true, "Água", "das Marés",
        Regiao.COSTA_DAS_GAIVOTAS, "Gruta das Marés", "A compaixão", Personagem.NERISSA, CorDoDragao.MARES,
    ),
    HJALMIRA(
        "Hjalmira", "a Dragoa do Gelo", feminino = true, "Gelo", "do Gelo",
        Regiao.TUNDRA_DE_CRISTAL, "Palácio de Gelo", "A verdade", Personagem.HJALMIRA, CorDoDragao.GELO,
    ),
    IGNAVAR(
        "Ignavar", "o Dragão do Fogo", feminino = false, "Fogo", "do Fogo",
        Regiao.TERRAS_DE_CINZA, "Coração do Vulcão", "A resistência", Personagem.IGNAVAR, CorDoDragao.FOGO,
    ),
}

/**
 * A prova de um dragão: um duelo, e o herói vai sozinho. Tem o mesmo jeito de uma luta com chefe (as
 * fases, os bônus, os golpes com as marcas no chão e o ponto fraco), mais a [regra] própria da prova.
 * A última fase é sempre o "Basta!": quando a vida do dragão chega a [ProvasDosDragoes.BASTA]%, ele
 * para e dá o coração. [nivel] é o nível mínimo da prova: o dragão mede a força pelo herói, e a prova
 * sobe junto quando o herói chega mais forte. Os números são *sugestão*, para acertar depois de jogar.
 */
class ProvaDoDragao(
    val dragao: Dragao,
    val nivel: Int,
    val sala: String,
    /** O que o terreno da sala muda na luta. */
    val terreno: String,
    /** A regra própria da prova: o que ela testa, na prática. */
    val regra: String,
    /** O padrão de ataque: como o dragão escolhe e encadeia os golpes. */
    val padrao: String,
    val fases: List<FaseDaLuta>,
    val bonus: List<BonusDeChefe>,
    val golpes: List<GolpeDeChefe>,
    val fraqueza: String,
) {
    /** Os golpes que o dragão usa na fase [f], contando da 1: os dela e os das fases antes. */
    fun golpesNaFase(f: Int): List<GolpeDeChefe> = if (!fases[f - 1].ataca) emptyList() else golpes.filter { it.fase <= f }
}

/**
 * As provas dos 4 Altos Dragões, na ordem das regiões. O herói escolhe um dragão antes do Castelo do
 * Eclipse e vence a prova dele; depois disso, os outros três o recusam. Ninguém morre: o dragão segura a
 * força ([DANO_MAXIMO]), para no [BASTA] e, se o herói cair, para a luta, e dá para tentar de novo sem
 * perder nada.
 */
object ProvasDosDragoes {
    /** A vida do dragão, em %, em que ele para a prova e diz "Basta!". */
    const val BASTA = 33

    /** O dragão segura a força: nenhum golpe tira mais do que isso da vida do herói, em %. */
    const val DANO_MAXIMO = 25

    val todas: List<ProvaDoDragao> by lazy { listOf(voltheron(), nerissa(), hjalmira(), ignavar()) }

    fun de(d: Dragao): ProvaDoDragao = todas.first { it.dragao == d }

    /**
     * Os golpes de [p] com uma marca, forma e movimento, que nenhum outro dragão nem chefe usa. O
     * círculo, a linha e o leque parados dos monstros comuns não contam.
     */
    fun soDele(p: ProvaDoDragao): List<GolpeDeChefe> {
        val outras = (todas.filter { it !== p }.flatMap { it.golpes } + LutasDeChefe.todas.flatMap { it.golpes })
            .map { it.forma to it.movimento }.toSet()
        return p.golpes.filter { g ->
            g.forma != NENHUMA && !(g.movimento == PARADA && g.forma in setOf(CIRCULO, LINHA, LEQUE)) &&
                (g.forma to g.movimento) !in outras
        }
    }

    // ---- Voltheron, o Dragão da Tempestade: a coragem ----------------------------------------

    private fun voltheron() = ProvaDoDragao(
        Dragao.VOLTHERON, nivel = 268, sala = "Pico da Tempestade",
        terreno = "O topo da montanha: um platô de pedra sem árvores, debaixo da tempestade. Três pedras de ferro saem do chão e chamam os raios: um raio marcado perto de uma pedra cai nela, e não no herói. A borda é um penhasco, e o vento empurra para lá.",
        regra = "Não fuja. Voltheron respeita quem não foge: longe dele por mais de 5 s, ele ruge \"COVARDE!\", e o próximo raio cai em cima do herói, mesmo perto de uma pedra de ferro. Sair da zona acaba a prova. Na primeira vez que a vida do herói acaba, ele grita \"LEVANTA!\", e o herói levanta com 25% da vida.",
        padrao = "Luta de perto, com as garras e a cauda, e deixa a tempestade cuidar de quem fica longe: os raios caem sempre longe dele. Nunca solta o sopro. Quando enche o peito, é só para assustar, e quem foge do sopro corre para a cauda.",
        fases = listOf(
            FaseDaLuta(100, "O Trovão", "Testa o herói com as garras e a cauda. A tempestade só ronca."),
            FaseDaLuta(66, "A Tempestade", "Abre as asas e chama a tempestade: os raios caem pelo platô inteiro, menos perto dele, e o vento sopra para a borda."),
            FaseDaLuta(BASTA, "Basta!", "Para, com o sopro preso na garganta, e dá o coração.", ataca = false),
        ),
        bonus = listOf(
            BonusDeChefe("Senhor do Céu", "Os raios nunca caem perto dele: quanto mais longe dele, mais raios."),
            BonusDeChefe("Asas Abertas", "Fica 20% mais rápido, e cada raio que cai perto do herói deixa Voltheron mais bravo: +10% de dano por 3 s.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Garra do Trovão", LEQUE, PARADA, 0.6f, 3, 9, "Um golpe de garra na frente dele, rápido como o trovão."),
            GolpeDeChefe("Chicote da Cauda", LEQUE, GIRA, 0.9f, 8, 12, "A cauda varre em volta dele, como um ponteiro. Ande no mesmo sentido que ela.", condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Sopro Contido", LEQUE, FINTA, 1.2f, 12, 14, "Enche o peito, e aparecem duas marcas: o leque enorme do sopro, na frente, e o da cauda, atrás. Ele nunca solta o sopro: só a marca da cauda enche e cai. Quem foge do sopro corre para a cauda."),
            GolpeDeChefe("Raio Saltador", LINHA, QUICA, 0.9f, 10, 12, "Um raio cai numa pedra de ferro e salta de pedra em pedra, riscando o chão entre elas. Quem é pego fica tonto por 0,5 s.", condicoes = listOf(ATORDOADO)),
            GolpeDeChefe("Chuva de Raios", CHUVA, CRESCE, 1.4f, 15, 16, "As nuvens baixam: os círculos crescem pelo platô, longe dele, e os raios caem todos juntos. Perto de uma pedra de ferro, o raio vai para a pedra.", fase = 2),
            GolpeDeChefe("Vendaval", METADE, ANDA, 1.4f, 14, 10, "Bate as asas: o vento varre o platô de um lado ao outro e empurra para a borda.", fase = 2, condicoes = listOf(EMPURRAO)),
        ),
        fraqueza = "A coragem: depois de cada Sopro Contido, ele fica 2 s de peito aberto. Quem ficou na frente dele, sem fugir do sopro, acerta com 50% a mais.",
    )

    // ---- Nerissa, a Dragoa das Marés: a compaixão ---------------------------------------------

    private fun nerissa() = ProvaDoDragao(
        Dragao.NERISSA, nivel = 354, sala = "Gruta das Marés",
        terreno = "Uma gruta do mar, com poças, pedras altas e a água funda no fundo, onde ela descansa. A maré sobe a luta inteira: a água deixa lento, e só as pedras altas ficam secas até o fim.",
        regra = "Salve os pescadores. Três pescadores estão presos nas redes, no fundo da gruta, e a maré sobe até um de cada vez, quando a vida dela chega a 85%, 65% e 45%. O herói tem 15 s para soltar o pescador: é só ficar 1 s do lado dele. Enquanto o herói solta um pescador, ela não ataca. Se a água cobre um pescador, ela mesma para a luta, salva o pescador e se cura 15%.",
        padrao = "Luta como a maré: vem, bate três vezes e volta para a água funda, onde descansa 3 s. Nunca ataca quem está salvando alguém.",
        fases = listOf(
            FaseDaLuta(100, "Maré Baixa", "A água só molha os pés. Ela ataca devagar, quase com pena."),
            FaseDaLuta(66, "A Maré Sobe", "A água sobe até a cintura, e as ondas ficam maiores."),
            FaseDaLuta(BASTA, "Basta...", "Para, olhando os pescadores a salvo, e dá o coração.", ataca = false),
        ),
        bonus = listOf(
            BonusDeChefe("Mãe das Águas", "Na água funda, recupera 1% da vida por segundo."),
            BonusDeChefe("Correnteza", "As poças viram correnteza: na água, o herói é puxado devagar para o fundo da gruta.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Barbatana", LEQUE, PARADA, 0.6f, 3, 8, "Um tapa de barbatana na frente dela."),
            GolpeDeChefe("Ressaca", METADE, VOLTA, 1.4f, 12, 12, "A onda cobre metade da gruta e volta pelo mesmo caminho. Cuidado na volta.", condicoes = listOf(EMPURRAO)),
            GolpeDeChefe("Bolhas de Espuma", TIROS, SEGUE, 0.8f, 8, 8, "Sopra bolhas que flutuam atrás do herói e estouram quando param. Quem é pego fica molhado e lento.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Sorvedouro", ANEL, GIRA, 1.0f, 12, 10, "A água gira num anel em volta dela, com um vão que gira junto. Ande com o vão. Quem é pego é puxado para perto dela.", condicoes = listOf(PUXAO)),
            GolpeDeChefe("Pérola da Maré", CIRCULO, QUICA, 0.9f, 10, 12, "Cospe uma pérola enorme, que rola pela gruta e quica nas paredes e nas pedras.", fase = 2),
            GolpeDeChefe("Maré Cheia", ZONA, CRESCE, 1.8f, 20, 18, "A água sobe das poças e cobre a gruta inteira. Só as pedras altas não pegam.", fase = 2),
        ),
        fraqueza = "As ondas: depois de três golpes, ela descansa 3 s na água funda, e é a hora de bater. E, a cada pescador que o herói salva, ela fica 3 s olhando, sem se defender, e leva 50% a mais.",
    )

    // ---- Hjalmira, a Dragoa do Gelo: a verdade ------------------------------------------------

    private fun hjalmira() = ProvaDoDragao(
        Dragao.HJALMIRA, nivel = 533, sala = "Palácio de Gelo",
        terreno = "Um salão de gelo com 6 espelhos altos, que seguram os tiros como pilares. O chão é liso: o herói escorrega um pouco quando para.",
        regra = "Ache a verdadeira. Em cada espelho mora um reflexo de Hjalmira, e ela ataca pelos reflexos: as marcas saem dos espelhos, nunca dela. Só a verdadeira tem sombra no chão. Bater num reflexo deixa o herói tonto por 0,5 s e racha o espelho.",
        padrao = "Fica longe, parada, e ataca pelos espelhos: cada golpe sai de um reflexo diferente. A cada 12 s, troca de lugar com um reflexo, e é preciso achar a sombra de novo.",
        fases = listOf(
            FaseDaLuta(100, "O Labirinto", "Dois reflexos acordam nos espelhos."),
            FaseDaLuta(66, "As Lembranças", "Os espelhos mostram lembranças congeladas, e os reflexos passam a 4."),
            FaseDaLuta(BASTA, "Basta.", "Para, e os reflexos somem um por um. Ela dá o coração.", ataca = false),
        ),
        bonus = listOf(
            BonusDeChefe("Sangue Frio", "Não fica lenta nem tonta: nada a apressa."),
            BonusDeChefe("Mil Reflexos", "Troca de lugar com um reflexo a cada 8 s, e não a cada 12.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Agulha de Gelo", LINHA, PARADA, 0.6f, 3, 8, "Uma agulha de gelo sai de um espelho, em linha reta. Nunca sai dela."),
            GolpeDeChefe("Sopro do Reflexo", LEQUE, CRESCE, 1.0f, 9, 14, "Um reflexo sopra o frio: o leque nasce pequeno, no espelho, e cresce. Quem é pego fica lento.", condicoes = listOf(LENTIDAO)),
            GolpeDeChefe("Geada", XADREZ, CRESCE, 1.3f, 14, 12, "O gelo cresce nos quadrados marcados, do meio para fora. Quem fica num deles fica preso por 1 s.", condicoes = listOf(PRESO)),
            GolpeDeChefe("Reflexos", NENHUMA, PARADA, 0f, 20, 0, "Acorda 2 reflexos nos espelhos: até 2 na fase 1 e 4 na fase 2."),
            GolpeDeChefe("Labirinto que Gira", PAREDE, GIRA, 1.4f, 16, 14, "Os espelhos giram em volta do salão como uma parede, com um vão. Ande junto com o vão.", fase = 2),
            GolpeDeChefe("Lembrança Congelada", ZONA, FINTA, 2.0f, 20, 20, "Duas lembranças aparecem no chão, cada uma com o seu abrigo. Só uma é verdade: a que enche. Corra para o abrigo dela.", fase = 2),
        ),
        fraqueza = "A sombra: acertar a verdadeira faz os reflexos piscarem por 2 s, e nesse tempo ela leva 50% a mais.",
    )

    // ---- Ignavar, o Dragão do Fogo: a resistência ---------------------------------------------

    private fun ignavar() = ProvaDoDragao(
        Dragao.IGNAVAR, nivel = 743, sala = "Coração do Vulcão",
        terreno = "Uma caverna no meio do vulcão, com rios de lava e pilares de basalto. A lava queima. Os pilares seguram os tiros, e cada golpe grande dele racha um deles.",
        regra = "Aguente. No coração do vulcão, as poções fervem: o herói não usa poção nesta prova. E a lava que os golpes dele deixam no chão não esfria: quanto mais a luta demora, menos chão sobra. Quando a vida dele chega a um terço, ele quase solta o fogo inteiro, uma vez, e para.",
        padrao = "Não voa: anda devagar, arrastando as asas queimadas, e cada passo treme a caverna. Não descansa nem recua: emenda um golpe no outro, e cada golpe grande deixa mais lava no chão.",
        fases = listOf(
            FaseDaLuta(100, "O Velho", "Luta devagar, quase cansado. Mas cada golpe pesa."),
            FaseDaLuta(66, "A Fúria", "Lembra da Guerra do Céu e acorda o vulcão: as pedras em brasa começam a cair do teto."),
            FaseDaLuta(BASTA, "Basta!", "Enche o peito, e a zona inteira acende, sem abrigo nenhum. No último instante, ele fecha a boca, para e dá o coração.", ataca = false),
        ),
        bonus = listOf(
            BonusDeChefe("Pele de Magma", "Não queima e não fica lento."),
            BonusDeChefe("Mil Anos de Raiva", "Ataca 20% mais rápido.", fase = 2),
        ),
        golpes = listOf(
            GolpeDeChefe("Garra em Brasa", LEQUE, PARADA, 0.6f, 3, 10, "Um golpe de garra em brasa na frente dele.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Pisada do Vulcão", RODA, FICA, 1.0f, 9, 12, "Pisa forte: o chão racha em volta dele, e a lava sobe pelas rachaduras e fica 4 s.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Rio de Lava", LINHA, CRESCE, 0.9f, 10, 14, "Abre uma fenda que cresce dele até a borda, e a lava corre por ela.", condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Bolas de Lava", TIROS, FICA, 0.9f, 8, 10, "Cospe bolas de lava que caem em volta e viram poças, que ficam até o fim da prova. Os pilares seguram."),
            GolpeDeChefe("O Vulcão Acorda", CHUVA, FECHA, 1.5f, 16, 16, "As pedras em brasa caem do teto, da borda para o meio: perto dele é o último lugar a cair.", fase = 2, condicoes = listOf(QUEIMADURA)),
            GolpeDeChefe("Asas Queimadas", CRUZ, PARADA, 1.1f, 12, 18, "Abre o que sobrou das asas: o fogo sai em cruz, para os quatro lados. Fique entre as faixas.", fase = 2, condicoes = listOf(QUEIMADURA)),
        ),
        fraqueza = "As costas: depois de cada Pisada do Vulcão, ele fica 2 s preso na rachadura que abriu, e leva 50% a mais pelas costas.",
    )
}
