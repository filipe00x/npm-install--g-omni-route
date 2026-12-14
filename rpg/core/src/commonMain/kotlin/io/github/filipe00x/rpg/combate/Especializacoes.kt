package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TipoDeArma

/**
 * O Coração do Dragão: o que o dragão dá ao herói depois da prova. É um segundo coração, que a coroa
 * não alcança. Na luta, ele põe o elemento do dragão nos golpes ([nosGolpes]) e na ult ([naUlt]), dá
 * um [poder] que vale a luta inteira e muda o visual das armas ([naArma]). [noFim] é como o mundo muda
 * no epílogo com esse dragão.
 */
class CoracaoDoDragao(
    val dragao: Dragao,
    val nome: String,
    val nosGolpes: String,
    val poder: String,
    val naUlt: String,
    val naArma: String,
    val noFim: String,
)

/**
 * A classe com o dragão: a versão avançada de uma classe, depois da bênção. Vale para as 10 classes,
 * porque o herói troca de classe quando troca de arma. Dá o elemento do dragão nos golpes, mais um
 * bônus da classe e 2 habilidades novas, uma simples e uma forte, que a proficiência 10 libera e que
 * entram nas opções da montagem.
 */
class Especializacao(
    val classe: TipoDeArma,
    val dragao: Dragao,
    val bonus: String,
    val simples: HabilidadeDaClasse,
    val forte: HabilidadeDaClasse,
) {
    /**
     * O nome da classe nova: "Espadachim da Tempestade". O Mago Elemental vira só "Mago", porque o
     * dragão escolhe o elemento dele, e o Mago das Sombras vira "Bruxo", para o nome não ficar comprido.
     */
    val nome: String
        get() = when (classe) {
            TipoDeArma.CAJADO -> "Mago ${dragao.de}"
            TipoDeArma.GRIMORIO -> "Bruxo ${dragao.de}"
            else -> "${classe.classe} ${dragao.de}"
        }
}

/** O coração de cada um dos 4 dragões. */
object CoracoesDosDragoes {
    fun de(d: Dragao): CoracaoDoDragao = TODOS.getValue(d)

    val todos: List<CoracaoDoDragao> get() = Dragao.entries.map { de(it) }

    private val TODOS: Map<Dragao, CoracaoDoDragao> by lazy {
        mapOf(
            Dragao.VOLTHERON to CoracaoDoDragao(
                Dragao.VOLTHERON, "Coração da Tempestade",
                nosGolpes = "Os golpes dão choque: a cada 5 golpes que acertam, um raio pula do alvo para até 2 inimigos perto, com 50%.",
                poder = "Bate mais alto que qualquer coroa: uma vez por luta, quando a vida cai abaixo de 25%, um trovão sai do herói, com 200% em volta, e ele fica 3 s sem levar dano.",
                naUlt = "A ult vira raio e atordoa por 1 s quem ela acertar.",
                naArma = "O metal fica branco como as escamas dele, com veias de raio douradas. A empunhadura ganha escamas de ouro, como a coroa, e faíscas pulam em volta.",
                noFim = "As chuvas lavam os Campos Escarlates, e anões e humanos fazem as pazes. Os ventos levam os barcos.",
            ),
            Dragao.NERISSA to CoracaoDoDragao(
                Dragao.NERISSA, "Coração das Marés",
                nosGolpes = "Os golpes molham: os inimigos molhados ficam 15% mais lentos, e 5% do dano volta como vida.",
                poder = "Sabe esperar a maré: depois de 3 s sem levar dano, o herói recupera 1% da vida por segundo.",
                naUlt = "A ult vira água: empurra os inimigos e cura o herói em 10% da vida.",
                naArma = "O metal fica azul-cobalto, com a borda branca e brilho de pérola, como ela. A empunhadura ganha escamas azul-escuras, e bolhas sobem em volta.",
                noFim = "A névoa dos lagos se abre pela primeira vez em séculos, e os pescadores de Brumal veem o fundo, com o templo afogado.",
            ),
            Dragao.HJALMIRA to CoracaoDoDragao(
                Dragao.HJALMIRA, "Coração do Gelo",
                nosGolpes = "Os golpes esfriam: o quarto golpe seguido no mesmo alvo o congela por 1 s. Num chefe, deixa lento.",
                poder = "Não esquece nada: as marcas dos golpes dos inimigos ficam 20% mais tempo no chão para o herói.",
                naUlt = "A ult vira gelo e deixa os inimigos presos por 1,5 s.",
                naArma = "O metal fica branco-azulado como o gelo, com a borda de cristal. A empunhadura ganha escamas claras, e flocos de neve giram em volta.",
                noFim = "O gelo derrete as lembranças, e o mundo lembra de cada herói esquecido. As estátuas são dos heróis, não dos reis.",
            ),
            Dragao.IGNAVAR to CoracaoDoDragao(
                Dragao.IGNAVAR, "Coração do Fogo",
                nosGolpes = "Os golpes queimam: o alvo perde mais 30% do dano em 3 s.",
                poder = "Aguenta o pior: o herói recebe 15% menos dano, e as queimaduras não pegam nele.",
                naUlt = "A ult vira fogo e deixa o chão em brasa por 3 s.",
                naArma = "O metal fica negro como a obsidiana, com rachaduras de lava acesas. A empunhadura ganha escamas cor de carvão, e brasas sobem em volta.",
                noFim = "As forjas do mundo se acendem de novo, e as Terras de Cinza florescem: cinza vira adubo.",
            ),
        )
    }
}

/** As 40 classes com o dragão: cada uma das 10 classes com cada um dos 4 dragões. */
object Especializacoes {
    /** A proficiência que libera as 2 habilidades novas. */
    const val PROFICIENCIA = 10

    fun de(classe: TipoDeArma, dragao: Dragao): Especializacao = TODAS.getValue(classe to dragao)

    /** Todas, na ordem das classes e, em cada classe, na ordem dos dragões. */
    val todas: List<Especializacao>
        get() = TipoDeArma.entries.flatMap { t -> Dragao.entries.map { d -> de(t, d) } }

    private val TODAS: Map<Pair<TipoDeArma, Dragao>, Especializacao> by lazy {
        val v = Dragao.VOLTHERON
        val n = Dragao.NERISSA
        val h = Dragao.HJALMIRA
        val i = Dragao.IGNAVAR
        listOf(
            // Espadachim
            e(TipoDeArma.ESPADA, v, "Os críticos soltam um raio, que pula para 1 inimigo perto, com 60%.",
                s("Corte Faiscante", 5, "Um corte de 130% de raio, que atordoa por 0,5 s."),
                f("Lâmina Trovejante", 14, "Ergue a espada e chama um raio: os 3 golpes seguintes causam 150% de raio e pulam para 2 inimigos perto.")),
            e(TipoDeArma.ESPADA, n, "Cada golpe seguido no mesmo alvo causa 5% a mais que o anterior, até 25% a mais.",
                s("Corte da Maré", 5, "Um corte de ida e volta, com 90% na ida e 90% na volta. O da volta empurra."),
                f("Guarda da Maré", 12, "Por 2 s, desvia os golpes de frente como a água, e cada um volta numa onda de 120% que empurra.")),
            e(TipoDeArma.ESPADA, h, "O sangramento vira geada: o alvo que sangra fica também 20% mais lento.",
                s("Talho de Geada", 5, "120% de gelo e lentidão por 3 s."),
                f("Duelo Congelado", 14, "Crava a espada no chão: o gelo prende os inimigos em volta por 2 s, e o próximo golpe em cada um é crítico.")),
            e(TipoDeArma.ESPADA, i, "Os críticos queimam por 3 s.",
                s("Corte em Brasa", 5, "110% de fogo e queimadura."),
                f("Dança das Chamas", 12, "Gira com a espada em chamas por 2 s, com 70% de fogo por giro em volta, e deixa o chão em brasa por 3 s.")),

            // Lanceiro
            e(TipoDeArma.LANCA, v, "O Salto cai como um raio: quem estiver onde ele pousa fica atordoado por 1 s.",
                s("Estocada Elétrica", 5, "150% de raio em linha reta, que pula para 2 inimigos perto do último."),
                f("Relâmpago", 10, "Vira um raio e atravessa o campo em linha reta, sem poder ser atingido, com 150% em todos no caminho.", movimento = true)),
            e(TipoDeArma.LANCA, n, "A lança alcança ainda mais longe, e os golpes de longe empurram.",
                s("Estocada da Onda", 5, "130% de água em linha, e os inimigos da linha são empurrados."),
                f("Onda Montante", 14, "Uma onda sobe da ponta da lança e atravessa o campo: 180% e lentidão em todos na linha.")),
            e(TipoDeArma.LANCA, h, "Os inimigos lentos recebem 25% a mais das estocadas.",
                s("Estocada de Gelo", 5, "140% de gelo em linha reta, e o primeiro inimigo fica preso por 1 s."),
                f("Cerca de Gelo", 14, "Por 3 s, lanças de gelo saem do chão em volta do herói: quem chegar perto leva 100% e fica lento.")),
            e(TipoDeArma.LANCA, i, "Os inimigos que queimam recebem 20% a mais da lança.",
                s("Estocada Ardente", 5, "130% de fogo em linha, e todos da linha queimam."),
                f("Salto da Fornalha", 12, "Salta até um ponto do campo, sem poder ser atingido no ar, e cai abrindo um círculo de brasa: 180% e queimadura.", movimento = true)),

            // Guerreiro
            e(TipoDeArma.MACHADO, v, "Cada inimigo que o machado atordoa solta um trovão em volta, com 60% de raio.",
                s("Golpe do Trovão", 5, "160% de raio de cima para baixo, e o trovão empurra os inimigos perto."),
                f("Fúria da Tempestade", 16, "Por 6 s, cada golpe solta um raio de 60% num inimigo perto, e o herói anda 20% mais rápido.")),
            e(TipoDeArma.MACHADO, n, "10% do dano dos golpes volta como vida.",
                s("Puxão da Maré", 6, "140% em volta, e a água puxa os inimigos perto para a frente do herói."),
                f("Quebra-Mar", 14, "Bate o machado no chão: uma onda sai em volta, com 200%, empurra todos e cura 10% da vida.")),
            e(TipoDeArma.MACHADO, h, "Os inimigos presos ou lentos recebem 30% a mais dos golpes.",
                s("Golpe de Inverno", 5, "170% de gelo, e o alvo fica lento por 3 s."),
                f("Couraça de Gelo", 16, "Por 8 s, recebe 30% menos dano, e quem acertar o herói de perto fica lento.")),
            e(TipoDeArma.MACHADO, i, "Abaixo da metade da vida, os golpes queimam.",
                s("Machado em Brasa", 5, "160% de fogo e queimadura forte."),
                f("Fúria Vulcânica", 16, "Por 6 s, cada golpe explode em fogo em volta, com 50%, e o herói não é empurrado.")),

            // Guardião
            e(TipoDeArma.MARTELO, v, "Cada bloqueio dá choque em quem atacou, com 50% de raio.",
                s("Martelo do Trovão", 5, "140% de raio, que atordoa por 1 s."),
                f("Para-raios", 14, "Por 4 s, chama todos os inimigos para o herói, e cada golpe que ele leva solta um raio de 100% em quem bateu.")),
            e(TipoDeArma.MARTELO, n, "Parado, com o escudo erguido, recupera 1% da vida por segundo.",
                s("Escudo de Espuma", 6, "Bate o escudo: uma onda de 100% na frente, que empurra e deixa lento."),
                f("Bolha da Maré", 16, "Uma bolha de água protege o herói por 4 s e absorve dano igual a 30% da vida máxima. Quando estoura, cura o que sobrou.")),
            e(TipoDeArma.MARTELO, h, "Quem acertar o escudo fica lento por 2 s.",
                s("Escudo Gélido", 6, "Bate com o escudo: 100% de gelo, e o alvo fica preso por 1 s."),
                f("Muralha de Gelo", 14, "Levanta uma parede de gelo na frente por 5 s: ela segura os tiros e os golpes, e quem bater nela fica lento.")),
            e(TipoDeArma.MARTELO, i, "O escudo esquenta: quem acertar o herói de perto queima.",
                s("Martelada Ardente", 5, "150% de fogo e queimadura, e o chão fica em brasa por 2 s."),
                f("Forja Viva", 14, "Por 5 s, recebe 40% menos dano, e o calor queima os inimigos em volta, com 40% por segundo.")),

            // Arqueiro
            e(TipoDeArma.ARCO, v, "As flechas críticas viram raio e pulam para 1 inimigo perto.",
                s("Flecha Faísca", 4, "130% de raio, que pula para 2 inimigos perto."),
                f("Céu Carregado", 14, "Atira para o alto: por 3 s, raios caem nos inimigos de uma área, com 90% cada.")),
            e(TipoDeArma.ARCO, n, "Cada esquiva recupera 2% da vida.",
                s("Flecha de Espuma", 5, "120% de água, que atravessa os inimigos e deixa lento."),
                f("Chuva da Maré", 12, "Flechas de água caem numa área por 3 s: 60% por segundo e lentidão, e o herói recupera 1% da vida por inimigo atingido.")),
            e(TipoDeArma.ARCO, h, "Os tiros em inimigos lentos são sempre críticos.",
                s("Flecha de Geada", 5, "120% de gelo e lentidão por 3 s."),
                f("Flecha Glacial", 14, "Mira por 1 s e atira uma flecha de 250%, que congela o alvo por 2 s.")),
            e(TipoDeArma.ARCO, i, "As flechas acesas queimam o alvo e põem fogo no trigo.",
                s("Flecha Acesa", 5, "130% de fogo e queimadura."),
                f("Leque de Fogo", 12, "5 flechas de fogo em leque, com 90% cada, que deixam o chão em brasa.")),

            // Caçador
            e(TipoDeArma.BESTA, v, "Os alvos marcados dão choque: cada virote neles pula para 1 inimigo perto.",
                s("Virote Elétrico", 5, "120% de raio, e o alvo fica atordoado por 0,5 s."),
                f("Armadilha de Raio", 12, "Uma armadilha que, quando pisada, solta raios em volta por 3 s: 80% por segundo e atordoamento.")),
            e(TipoDeArma.BESTA, n, "Os inimigos presos recebem 20% a mais.",
                s("Anzol", 6, "Um virote com anzol: 120%, e puxa o alvo para perto."),
                f("Rede da Maré", 12, "Joga uma rede molhada numa área: prende todos por 2 s e deixa lentos por mais 3 s.")),
            e(TipoDeArma.BESTA, h, "As armadilhas congelam: quem pisa fica preso 1 s a mais.",
                s("Virote de Gelo", 5, "110% de gelo e lentidão por 3 s. Num alvo marcado, prende por 1 s."),
                f("Campo de Gelo", 14, "Congela o chão numa área por 5 s: os inimigos ficam lentos e recebem 30% a mais dos virotes.")),
            e(TipoDeArma.BESTA, i, "As armadilhas explodem em fogo, com 60% em volta e queimadura.",
                s("Virote Incendiário", 5, "120% de fogo e queimadura, e o fogo pega no trigo."),
                f("Minas de Brasa", 14, "Espalha 3 minas de fogo em volta: cada uma explode com 150% e deixa o chão em brasa.")),

            // Assassino
            e(TipoDeArma.ADAGAS, v, "Depois de sair das sombras, fica 30% mais rápido por 3 s.",
                s("Estalo", 4, "Some num estalo e aparece do lado do alvo, com 2 golpes de 70% de raio."),
                f("Trovão Silencioso", 14, "Some por 2 s e, quando volta, um raio cai no alvo: 300%, e ele fica atordoado por 1 s.")),
            e(TipoDeArma.ADAGAS, n, "Quando um alvo envenenado cai, o veneno passa para o inimigo mais perto.",
                s("Picada de Água-Viva", 5, "90% e um veneno que deixa lento por 4 s."),
                f("Névoa do Mar", 14, "Uma névoa salgada cobre o herói por 3 s: os inimigos perdem o alvo, e cada golpe dentro dela recupera 2% da vida.")),
            e(TipoDeArma.ADAGAS, h, "O primeiro golpe da luta congela o alvo por 1 s.",
                s("Corte Frio", 5, "Um corte silencioso de 130% de gelo. Pelas costas, prende o alvo por 1 s."),
                f("Estilhaçar", 14, "150% de gelo. Num alvo preso ou congelado, 300%, e os cacos acertam em volta.")),
            e(TipoDeArma.ADAGAS, i, "Os críticos deixam uma brasa no alvo, que explode em 2 s, com 60%.",
                s("Facas Acesas", 4, "Arremessa 3 facas em chamas em leque, com 60% de fogo cada."),
                f("Cinza ao Vento", 14, "Vira cinza por 1,5 s, atravessa os inimigos e reaparece do outro lado: cada inimigo atravessado queima, com 120%.", movimento = true)),

            // Mago Elemental
            e(TipoDeArma.CAJADO, v, "A Corrente Elétrica salta por 2 inimigos a mais, e os raios atordoam por 0,5 s.",
                s("Centelha", 4, "130% de raio no alvo, que salta para 1 inimigo perto."),
                f("Olho da Tempestade", 16, "Abre uma tempestade numa área por 4 s: a cada 0,5 s, um raio cai num inimigo, com 100%.")),
            e(TipoDeArma.CAJADO, n, "Os inimigos molhados recebem 30% a mais de raio e de gelo.",
                s("Jato d'Água", 4, "120% de água em linha, que empurra e molha."),
                f("Tromba d'Água", 14, "Uma coluna de água gira numa área por 3 s, puxando para o meio, com 70% por segundo.")),
            e(TipoDeArma.CAJADO, h, "As magias de gelo têm 25% de chance de congelar por 1 s.",
                s("Estaca de Gelo", 5, "Uma estaca sai do chão embaixo do alvo: 140% de gelo, e ele fica preso por 1 s."),
                f("Prisão de Cristal", 16, "Prende o alvo num cristal por 3 s. Quando o cristal quebra, os cacos causam 200% em volta.")),
            e(TipoDeArma.CAJADO, i, "As queimaduras das magias duram o dobro.",
                s("Língua de Fogo", 4, "150% de fogo numa linha curta, e queimadura."),
                f("Boca do Vulcão", 14, "Depois de 1 s, o chão explode numa área: 250% de fogo, e a lava fica no chão por 3 s.")),

            // Clérigo
            e(TipoDeArma.CETRO, v, "As curas soltam um trovão em volta, com 60% de raio.",
                s("Raio Ligeiro", 4, "130% de raio no alvo, e o herói anda 20% mais rápido por 2 s."),
                f("Tempestade Protetora", 14, "Por 5 s, raios giram em volta do herói: 60% de raio por segundo em quem chegar perto, e ele recebe 20% menos dano.")),
            e(TipoDeArma.CETRO, n, "As curas continuam como a maré que volta: mais 20% da cura em 4 s.",
                s("Fonte da Maré", 5, "Uma fonte brota no chão por 4 s e cura 3% da vida por segundo a quem estiver nela."),
                f("Maré Alta", 16, "Uma onda sai do herói: 150% de água em volta, empurra os inimigos e cura 25% da vida.")),
            e(TipoDeArma.CETRO, h, "As curas deixam um escudo de gelo de 10% da vida por 4 s.",
                s("Lasca de Cristal", 4, "130% de gelo, e o alvo causa 15% menos dano por 4 s."),
                f("Santuário de Gelo", 16, "Um círculo de gelo no chão por 5 s: dentro dele, o herói recebe 40% menos dano, e os inimigos ficam lentos.")),
            e(TipoDeArma.CETRO, i, "Cada cura queima os inimigos perto, com 50% de fogo.",
                s("Brasa Viva", 5, "120% de fogo, e o herói recupera 4% da vida."),
                f("Fogueira", 14, "Acende uma fogueira por 6 s: cura 2% da vida por segundo a quem estiver perto e queima com 60% os inimigos que chegam.")),

            // Mago das Sombras
            e(TipoDeArma.GRIMORIO, v, "Os alvos amaldiçoados dão choque: cada magia neles pula para 1 inimigo perto.",
                s("Raio Negro", 4, "120% de raio e de Trevas, que drena vida."),
                f("Nuvem Negra", 16, "Uma nuvem de tempestade segue o alvo por 5 s: um raio por segundo, com 70%, e ele não pode fugir.")),
            e(TipoDeArma.GRIMORIO, n, "Os inimigos molhados devolvem o dobro de vida às magias que drenam.",
                s("Afogar", 5, "100% de água, e o alvo causa 25% menos dano por 4 s."),
                f("Fundo do Mar", 16, "Puxa os inimigos de uma área para o fundo por 2 s: eles não atacam e perdem 60% de água por segundo.")),
            e(TipoDeArma.GRIMORIO, h, "As maldições congelam: o alvo amaldiçoado fica 20% mais lento.",
                s("Toque Gélido", 4, "110% de gelo e de Trevas, e o alvo fica lento por 3 s."),
                f("Inverno Negro", 16, "Uma nevasca escura numa área por 4 s: 50% por segundo e lentidão, e os inimigos dentro dela recebem 20% a mais.")),
            e(TipoDeArma.GRIMORIO, i, "As maldições queimam: os alvos amaldiçoados ficam com queimadura.",
                s("Chama Negra", 5, "120% de fogo e de Trevas, e a queimadura drena vida."),
                f("Cinzas Negras", 16, "Uma chuva de cinza quente numa área por 4 s: 60% por segundo e queimadura, e os inimigos nela erram 30% dos golpes.")),
        ).associateBy { it.classe to it.dragao }
    }

    private fun e(classe: TipoDeArma, dragao: Dragao, bonus: String, simples: HabilidadeDaClasse, forte: HabilidadeDaClasse) =
        Especializacao(classe, dragao, bonus, simples, forte)

    private fun s(nome: String, recarga: Int, descricao: String) =
        HabilidadeDaClasse(nome, descricao, EspacoDeHabilidade.SIMPLES, PROFICIENCIA, recarga)

    private fun f(nome: String, recarga: Int, descricao: String, movimento: Boolean = false) =
        HabilidadeDaClasse(nome, descricao, EspacoDeHabilidade.FORTE, PROFICIENCIA, recarga, movimento)
}
