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
            e(TipoDeArma.ESPADA, v, "Os críticos soltam um raio de 60%, que pula para 2 inimigos perto, e o herói fica 10% mais rápido por 2 s.",
                s("Corte Faiscante", 5, "2 cortes de 80% de raio, e o segundo atordoa por 0,5 s. Cada corte que acerta dá 1 carga à espada, até 6."),
                f("Lâmina Trovejante", 14, "Gasta as cargas: um raio cai no alvo, com 150% mais 25% por carga, e pula para 2 inimigos perto, atordoando.")),
            e(TipoDeArma.ESPADA, n, "A maré sobe: cada golpe seguido no mesmo alvo causa 5% a mais, até 25%. No máximo, o golpe seguinte cura 5% da vida.",
                s("Corte da Maré", 5, "Corte de ida e volta: 90% na ida, que molha, e 90% na volta, que puxa o alvo. Num alvo já molhado, a volta é crítica."),
                f("Guarda da Maré", 12, "Por 2 s, desvia os golpes de frente. Depois, solta tudo numa onda de 100% mais 40% por golpe desviado, que empurra.")),
            e(TipoDeArma.ESPADA, h, "O sangramento vira geada: quem sangra fica 20% mais lento, e os críticos nele congelam por 0,5 s.",
                s("Talho de Geada", 5, "120% de gelo, sangramento e lentidão por 3 s. Se o alvo já estava lento, fica preso por 1 s."),
                f("Duelo Congelado", 14, "Crava a espada: o gelo prende todos em volta por 2 s. Cada golpe num inimigo preso é crítico e solta cacos de 40%.")),
            e(TipoDeArma.ESPADA, i, "Os críticos queimam, e os golpes num alvo que queima têm 15% a mais de chance de crítico.",
                s("Corte em Brasa", 5, "130% de fogo e queimadura. Num alvo que já queima, a brasa explode: 80% em volta, e a queimadura recomeça."),
                f("Dança das Chamas", 12, "Gira por 2 s com a espada em chamas: 70% por giro e queimadura em volta. Ao parar, solta uma onda de fogo de 150%.")),

            // Lanceiro
            e(TipoDeArma.LANCA, v, "O Salto cai como um raio: atordoa por 1 s onde pousa e solta raios de 60% em 2 inimigos perto.",
                s("Estocada Elétrica", 5, "150% de raio em linha. Da ponta, o raio pula para 2 inimigos perto, e cada salto tira 1 s da recarga da forte."),
                f("Relâmpago", 10, "Vira raio e cruza o campo sem poder ser atingido: 150% em todos no caminho, que ficam atordoados por 0,5 s.", movimento = true)),
            e(TipoDeArma.LANCA, n, "A lança alcança mais longe, e os golpes da ponta molham e empurram. Quem bate numa parede fica atordoado por 1 s.",
                s("Estocada da Onda", 5, "130% de água em linha, que molha e empurra. A onda volta 1 s depois, com 60%, e puxa quem foi empurrado."),
                f("Onda Montante", 14, "Uma onda sobe da lança e cruza o campo levando o herói na crista, sem ser atingido: 180% e lentidão na linha.", movimento = true)),
            e(TipoDeArma.LANCA, h, "As estocadas causam 25% a mais em inimigos lentos e atravessam os presos, acertando quem está atrás.",
                s("Estocada de Gelo", 5, "140% de gelo em linha. O primeiro inimigo fica preso por 1 s, e os outros da linha ficam lentos por 3 s."),
                f("Cerca de Gelo", 14, "Lanças de gelo cercam o herói por 4 s: quem chega perto leva 100% e fica preso. No fim, elas voam para fora, com 80%.")),
            e(TipoDeArma.LANCA, i, "Os inimigos que queimam recebem 20% a mais da lança, e as estocadas neles passam a queimadura para a linha toda.",
                s("Estocada Ardente", 5, "130% de fogo em linha, e todos da linha queimam. A ponta fica acesa: o próximo golpe normal causa 50% a mais."),
                f("Salto da Fornalha", 12, "Salta sem poder ser atingido e cai num círculo de brasa: 180% e queimadura. Quem fica no círculo queima mais forte.", movimento = true)),

            // Guerreiro
            e(TipoDeArma.MACHADO, v, "Cada inimigo que o machado atordoa solta um trovão de 60% em volta, que pode atordoar outros, em cadeia.",
                s("Golpe do Trovão", 5, "160% de raio de cima para baixo: o alvo fica atordoado por 0,5 s, e o trovão empurra os inimigos perto."),
                f("Fúria da Tempestade", 16, "Por 6 s, cada golpe solta um raio de 60% num inimigo perto, e o herói anda 20% mais rápido. Cada um que cai soma 1 s.")),
            e(TipoDeArma.MACHADO, n, "10% do dano dos golpes volta como vida. Com a vida cheia, o que sobra vira um escudo de água, até 15% da vida.",
                s("Puxão da Maré", 6, "140% em volta, e a água puxa os inimigos para a frente do herói e os molha. O próximo golpe neles causa 30% a mais."),
                f("Quebra-Mar", 14, "Bate o machado no chão: uma onda de 200% empurra todos e cura 10% da vida. 1 s depois, a onda volta e puxa todos.")),
            e(TipoDeArma.MACHADO, h, "Os inimigos presos ou lentos recebem 30% a mais, e quem cai congelado explode em cacos que deixam lentos os de perto.",
                s("Golpe de Inverno", 5, "170% de gelo, e o alvo fica lento por 3 s. Se ele já estava lento, congela por 1 s."),
                f("Couraça de Gelo", 16, "Por 8 s, recebe 30% menos dano, e quem bate de perto fica lento. No fim, a couraça estoura: 150% de gelo em volta.")),
            e(TipoDeArma.MACHADO, i, "Abaixo da metade da vida, os golpes queimam e causam 20% a mais, e as queimaduras curam o herói em 10% do dano.",
                s("Machado em Brasa", 5, "160% de fogo e queimadura forte. Se o alvo já queimava, a queimadura que faltava vira dano na hora."),
                f("Fúria Vulcânica", 16, "Por 6 s, cada golpe explode em fogo em volta, com 50%, o herói não é empurrado, e cada explosão cura 1% da vida.")),

            // Guardião
            e(TipoDeArma.MARTELO, v, "Cada bloqueio dá choque de 50% em quem atacou e guarda 1 carga no escudo, até 5.",
                s("Martelo do Trovão", 5, "140% de raio e atordoamento de 1 s. Gasta as cargas do escudo: mais 30% por carga, que salta para os inimigos perto."),
                f("Para-raios", 14, "Por 4 s, chama os inimigos para si e recebe 30% menos dano. Cada golpe que leva solta um raio de 100% em quem bateu.")),
            e(TipoDeArma.MARTELO, n, "Parado, com o escudo erguido, recupera 1% da vida por segundo, e cada bloqueio molha e empurra quem atacou.",
                s("Escudo de Espuma", 6, "Bate o escudo: uma onda de 100% na frente, que molha, empurra e deixa lento. Os tiros na onda voltam para quem atirou."),
                f("Bolha da Maré", 16, "Uma bolha protege o herói por 4 s e segura dano de até 30% da vida. Ao estourar, cura o que sobrou e empurra todos.")),
            e(TipoDeArma.MARTELO, h, "Quem acertar o escudo fica lento por 2 s. Quem acertar de novo, ainda lento, fica preso por 1 s.",
                s("Escudo Gélido", 6, "Bate com o escudo: 100% de gelo, e o alvo fica preso por 1 s. O escudo ganha uma camada de gelo que segura 1 golpe."),
                f("Muralha de Gelo", 14, "Ergue uma parede de gelo por 5 s: segura tiros e golpes e deixa lento quem bate. Quando quebra, os cacos causam 120%.")),
            e(TipoDeArma.MARTELO, i, "O escudo esquenta: quem acerta o herói de perto queima, e cada inimigo queimando perto dele causa 5% menos dano.",
                s("Martelada Ardente", 5, "150% de fogo e queimadura, e o chão fica em brasa por 3 s. Em cima da brasa, o herói recebe 15% menos dano."),
                f("Forja Viva", 14, "Por 5 s, recebe 40% menos dano e queima quem está em volta, com 40% por segundo. No fim, tudo explode: 150% de fogo.")),

            // Arqueiro
            e(TipoDeArma.ARCO, v, "As flechas críticas viram raio e pulam para 1 inimigo perto. Cada salto deixa o herói 10% mais rápido por 2 s.",
                s("Flecha Faísca", 4, "130% de raio, que pula para 2 inimigos perto. Se acertar os 2, volta ao primeiro e o atordoa por 0,5 s."),
                f("Céu Carregado", 14, "Atira para o alto: por 3 s, raios de 90% caem na área e atordoam por 0,3 s. As flechas que passam por ela viram raio.")),
            e(TipoDeArma.ARCO, n, "Escapar de um golpe com a esquiva recupera 2% da vida, e a flecha seguinte molha, empurra e deixa lento.",
                s("Flecha de Espuma", 5, "120% de água, que atravessa os inimigos, molha e deixa lentos. A cada inimigo atravessado, ela fica 20% mais forte."),
                f("Chuva da Maré", 12, "Flechas de água chovem numa área por 3 s: 60% por segundo e lentidão. A chuva puxa para o meio e cura 1% por inimigo.")),
            e(TipoDeArma.ARCO, h, "Os tiros em inimigos lentos são sempre críticos, e cada crítico deixa no chão um caco de gelo que prende quem pisa.",
                s("Flecha de Geada", 5, "120% de gelo e lentidão por 3 s. Ao acertar, a flecha se parte em 3 lascas de 40% que deixam lentos os de perto."),
                f("Flecha Glacial", 14, "Mira por 1 s e atira uma flecha de 250% que atravessa tudo e congela por 2 s. Num alvo já lento, causa 350%.")),
            e(TipoDeArma.ARCO, i, "As flechas acesas queimam o alvo e põem fogo no trigo, e as flechas que passam pelo fogo causam 20% a mais.",
                s("Flecha Acesa", 5, "130% de fogo e queimadura. Num alvo que já queima, a flecha explode: 70% em volta, e todos perto queimam."),
                f("Leque de Fogo", 12, "5 flechas de fogo em leque, com 90% cada, que deixam o chão em brasa. As flechas no mesmo alvo somam a queimadura.")),

            // Caçador
            e(TipoDeArma.BESTA, v, "Os alvos marcados dão choque: cada virote neles pula para 1 inimigo perto e passa a marca para ele.",
                s("Virote Elétrico", 5, "120% de raio e atordoamento de 0,5 s. Num alvo marcado, o raio pula para 3 inimigos perto e atordoa todos."),
                f("Armadilha de Raio", 12, "Uma armadilha de raio: quem pisa solta raios em volta por 3 s, com 80% por segundo, e todos atingidos ficam marcados.")),
            e(TipoDeArma.BESTA, n, "Os inimigos presos recebem 20% a mais, e os molhados ficam presos 1 s a mais nas armadilhas e nas redes.",
                s("Anzol", 6, "Um virote com anzol: 120%, molha e puxa o alvo para perto. Se ele estava marcado, fica preso por 1 s ao chegar."),
                f("Rede da Maré", 12, "Joga uma rede molhada numa área: prende todos por 2 s e deixa lentos por mais 3 s. O herói cura 3% por inimigo preso.")),
            e(TipoDeArma.BESTA, h, "As armadilhas congelam: quem pisa fica preso 1 s a mais, e o gelo se espalha e deixa lentos os inimigos perto.",
                s("Virote de Gelo", 5, "110% de gelo e lentidão por 3 s. Num alvo marcado, prende por 1 s, e o próximo virote nele é crítico."),
                f("Campo de Gelo", 14, "Congela o chão numa área por 5 s: os inimigos escorregam, ficam lentos e recebem 30% a mais. Quem sai dele fica preso.")),
            e(TipoDeArma.BESTA, i, "As armadilhas explodem em fogo, com 60% em volta e queimadura, e deixam o chão em brasa por 3 s.",
                s("Virote Incendiário", 5, "120% de fogo e queimadura, e o fogo pega no trigo. Um virote numa armadilha a explode na hora, com o dobro."),
                f("Minas de Brasa", 14, "Espalha 3 minas de fogo em volta: cada uma explode com 150% e deixa o chão em brasa. Uma explosão acende as outras.")),

            // Assassino
            e(TipoDeArma.ADAGAS, v, "Depois de sair das sombras, fica 30% mais rápido por 3 s, e os golpes nesse tempo atordoam por 0,3 s.",
                s("Estalo", 4, "Some num estalo e aparece do lado do alvo, com 2 golpes de 70% de raio. Se o alvo cair, a recarga zera."),
                f("Trovão Silencioso", 14, "Some por 2 s e volta com um raio no alvo: 300% e atordoamento de 1 s. Pelas costas, o raio pula para 2 inimigos perto.")),
            e(TipoDeArma.ADAGAS, n, "Quando um alvo envenenado cai, o veneno passa para os 2 inimigos mais perto, e o herói recupera 3% da vida.",
                s("Picada de Água-Viva", 5, "90% e veneno de água-viva por 4 s: o alvo fica lento, e cada golpe que ele dá no herói o fere de volta com 30%."),
                f("Névoa do Mar", 14, "Uma névoa salgada por 4 s: os inimigos perdem o herói, e cada golpe dele lá dentro é crítico e recupera 2% da vida.")),
            e(TipoDeArma.ADAGAS, h, "O primeiro golpe em cada inimigo o congela por 1 s, e os golpes pelas costas deixam lento.",
                s("Corte Frio", 5, "Um corte silencioso de 130% de gelo. Pelas costas, prende por 1 s e deixa um reflexo de gelo que distrai o alvo."),
                f("Estilhaçar", 14, "150% de gelo. Num alvo preso ou congelado, 300%, e os cacos causam 100% em volta e congelam quem já estava lento.")),
            e(TipoDeArma.ADAGAS, i, "Os críticos deixam uma brasa no alvo, que explode em 2 s com 60% em volta. As brasas no mesmo alvo se somam.",
                s("Facas Acesas", 4, "Arremessa 3 facas acesas em leque, com 60% de fogo e queimadura. Elas ficam no chão e explodem em 2 s, com 40%."),
                f("Cinza ao Vento", 14, "Vira cinza por 1,5 s e cruza os inimigos sem levar dano: cada um leva 120% de fogo e queima. O próximo golpe é crítico.", movimento = true)),

            // Mago Elemental
            e(TipoDeArma.CAJADO, v, "A Corrente Elétrica salta por 2 inimigos a mais, os raios atordoam por 0,5 s, e cada salto causa 10% a mais.",
                s("Centelha", 4, "130% de raio no alvo, que salta para 2 inimigos perto. Cada inimigo atordoado que ela acerta tira 1 s das recargas."),
                f("Olho da Tempestade", 16, "Abre uma tempestade por 4 s: a cada 0,5 s, um raio de 100% cai num inimigo. No centro, o herói fica 30% mais rápido.")),
            e(TipoDeArma.CAJADO, n, "Os inimigos molhados recebem 30% a mais de raio e de gelo, e o fogo neles vira vapor, que cega por 1 s.",
                s("Jato d'Água", 4, "120% de água em linha, que molha e empurra. Se empurrar o alvo contra outro inimigo, os dois ficam atordoados por 1 s."),
                f("Tromba d'Água", 14, "Uma tromba d'água gira numa área por 3 s, puxando para o meio, com 70% por segundo. No fim, joga todos para o alto.")),
            e(TipoDeArma.CAJADO, h, "As magias de gelo têm 25% de chance de congelar por 1 s, e os inimigos congelados recebem crítico de todas as magias.",
                s("Estaca de Gelo", 5, "Uma estaca sai do chão embaixo do alvo: 140% de gelo, e ele fica preso por 1 s. Ela fica 3 s no lugar e segura tiros."),
                f("Prisão de Cristal", 16, "Prende o alvo num cristal por 3 s. Quando quebra, os cacos causam 200% em volta, mais a metade do dano que ele levou.")),
            e(TipoDeArma.CAJADO, i, "As queimaduras das magias duram o dobro, e quem cai queimando explode com 60% de fogo em volta.",
                s("Língua de Fogo", 4, "150% de fogo numa linha curta, e queimadura. Cada inimigo que já queimava deixa a próxima Língua 20% mais forte."),
                f("Boca do Vulcão", 14, "Depois de 1 s, o chão explode numa área: 250% de fogo, joga os inimigos para cima, e a lava fica no chão por 3 s.")),

            // Clérigo
            e(TipoDeArma.CETRO, v, "As curas soltam um trovão de 60% em volta e deixam o herói 20% mais rápido por 3 s.",
                s("Raio Ligeiro", 4, "130% de raio, que pula para 1 inimigo perto. O herói anda 20% mais rápido por 2 s e recupera 2% da vida."),
                f("Tempestade Protetora", 14, "Por 5 s, raios giram em volta do herói: 60% por segundo em quem chega perto. Ele recebe 20% menos dano e não fica tonto.")),
            e(TipoDeArma.CETRO, n, "As curas voltam como a maré: mais 20% da cura em 4 s, e cada cura molha e empurra os inimigos perto.",
                s("Fonte da Maré", 5, "Uma fonte brota no chão por 4 s: cura 3% da vida por segundo a quem está nela e molha os inimigos que entram."),
                f("Maré Alta", 16, "Uma onda sai do herói: 150% de água em volta, empurra os inimigos e cura 25% da vida. 2 s depois, volta e cura mais 10%.")),
            e(TipoDeArma.CETRO, h, "As curas deixam um escudo de gelo de 10% da vida por 4 s. Quando ele quebra, os inimigos perto ficam lentos.",
                s("Lasca de Cristal", 4, "130% de gelo, e o alvo causa 15% menos dano por 4 s. A lasca volta ao herói como um escudo de 5% da vida."),
                f("Santuário de Gelo", 16, "Um círculo de gelo por 5 s: dentro, o herói recebe 40% menos dano e cura 2% por segundo, e os inimigos ficam lentos.")),
            e(TipoDeArma.CETRO, i, "Cada cura queima os inimigos perto com 50% de fogo, e cada inimigo queimando dá ao herói 1% da vida por segundo.",
                s("Brasa Viva", 5, "120% de fogo e queimadura, e o herói recupera 4% da vida. Se o alvo já queimava, recupera 8%."),
                f("Fogueira", 14, "Acende uma fogueira por 6 s: cura 2% por segundo perto dela e queima com 60% quem chega. No fim, explode com 150%.")),

            // Mago das Sombras
            e(TipoDeArma.GRIMORIO, v, "Os amaldiçoados dão choque: cada magia neles pula para 1 inimigo perto e passa a maldição para ele.",
                s("Raio Negro", 4, "120% de raio e de Trevas, que drena vida. Num alvo amaldiçoado, atordoa por 0,5 s e drena o dobro."),
                f("Nuvem Negra", 16, "Uma nuvem negra segue o alvo por 5 s: um raio de 70% por segundo, e ele não foge. Se ele cair, a nuvem passa a outro.")),
            e(TipoDeArma.GRIMORIO, n, "Os molhados devolvem o dobro de vida às magias que drenam, e as maldições neles duram 2 s a mais.",
                s("Afogar", 5, "100% de água, e o alvo causa 25% menos dano por 4 s. Se ele cair nesse tempo, o herói recupera 5% da vida."),
                f("Fundo do Mar", 16, "Puxa os inimigos de uma área para o fundo por 2 s: não atacam e perdem 60% por segundo. Voltam molhados e amaldiçoados.")),
            e(TipoDeArma.GRIMORIO, h, "As maldições esfriam: o amaldiçoado fica 20% mais lento e, se ficar preso, a maldição pula para o inimigo mais perto.",
                s("Toque Gélido", 4, "110% de gelo e de Trevas, que drena vida e deixa lento por 3 s. Num alvo já lento, ele fica preso por 1 s."),
                f("Inverno Negro", 16, "Uma nevasca negra numa área por 4 s: 50% por segundo e lentidão. Quem fica 2 s seguidos nela congela por 1 s.")),
            e(TipoDeArma.GRIMORIO, i, "As maldições queimam, e a queimadura de um amaldiçoado drena vida para o herói.",
                s("Chama Negra", 5, "120% de fogo e de Trevas, e uma queimadura que drena vida. Se o alvo cair queimando, a chama pula para o mais perto."),
                f("Cinzas Negras", 16, "Chove cinza quente numa área por 4 s: 60% por segundo e queimadura. Os inimigos erram 30% dos golpes e não veem o herói.")),
        ).associateBy { it.classe to it.dragao }
    }

    private fun e(classe: TipoDeArma, dragao: Dragao, bonus: String, simples: HabilidadeDaClasse, forte: HabilidadeDaClasse) =
        Especializacao(classe, dragao, bonus, simples, forte)

    private fun s(nome: String, recarga: Int, descricao: String) =
        HabilidadeDaClasse(nome, descricao, EspacoDeHabilidade.SIMPLES, PROFICIENCIA, recarga)

    private fun f(nome: String, recarga: Int, descricao: String, movimento: Boolean = false) =
        HabilidadeDaClasse(nome, descricao, EspacoDeHabilidade.FORTE, PROFICIENCIA, recarga, movimento)
}
