package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Personagem.AKARI
import io.github.filipe00x.rpg.historia.Personagem.AYAME
import io.github.filipe00x.rpg.historia.Personagem.FAGULHO
import io.github.filipe00x.rpg.historia.Personagem.HEROI
import io.github.filipe00x.rpg.historia.Personagem.INABA
import io.github.filipe00x.rpg.historia.Personagem.NARRADOR
import io.github.filipe00x.rpg.historia.Personagem.PIARO
import io.github.filipe00x.rpg.historia.Personagem.TETSU
import io.github.filipe00x.rpg.historia.Personagem.VO_UME
import io.github.filipe00x.rpg.historia.Personagem.YUTO
import io.github.filipe00x.rpg.historia.Roteiro
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas

/**
 * Uma missão: uma historinha com uma luta no fim. Quem pede ([quemPede]) conta o problema, o herói
 * aceita, vai a pé até o [lugar], e só lá a luta começa, depois de uma fala de chegada. Vencida, a missão
 * paga a experiência e o ouro (veja [Progressao.experienciaDaMissao]); depois, o herói volta a quem pediu,
 * ouve o fim da história e ganha um [presente]. As missões sem quem pede são avisos do quadro: o fim
 * aparece logo depois da luta.
 *
 * A [principal] é a do chefe da área: paga o dobro, levanta o teto de nível e continua a história. Ela já
 * começa aceita, assim que o jogo fica livre.
 *
 * Uma missão aparece para o herói depois das missões de [depoisDe] e a partir do [nivelMinimo]. Feita,
 * ela sai do quadro, e as próximas aparecem.
 */
class Missao(
    val id: String,
    val nome: String,
    val descricao: String,
    val encontro: Encontro,
    val principal: Boolean = false,
    val quemPede: Personagem? = null,
    val lugar: String = "",
    /** O pedido: quem pede conta a história. A última fala ganha as opções Aceitar e Agora não. */
    val pedido: List<Fala> = emptyList(),
    /** O que quem pede diz enquanto a missão está aceita. */
    val lembrete: Fala? = null,
    /** A chegada ao lugar, antes da luta. A última fala ganha as opções Lutar e Agora não. */
    val chegada: List<Fala> = emptyList(),
    /** O fim da história, na volta (ou logo depois da luta, nos avisos do quadro). */
    val fim: List<Fala> = emptyList(),
    val presente: Presente = Presente(),
    val depoisDe: List<String> = emptyList(),
    val nivelMinimo: Int = 1,
    /** Os lugares por onde a missão passa antes da luta, na ordem (seguir um rastro, juntar três coisas). */
    val paradas: List<Parada> = emptyList(),
    /**
     * Os monstros (pela ordem na luta) que esperam escondidos: no mapa, eles só aparecem quando o herói chega ao lugar.
     * Os outros ficam à vista de longe.
     */
    val tocaia: Set<Int> = emptySet(),
) {
    val nivel: Int get() = encontro.nivel ?: encontro.monstros.maxOf { it.especie.nivel }

    /** O marco que a missão deixa na partida quando é vencida. */
    val marco: String = "missao.$id"

    /** O marco de quando o herói aceita a missão. */
    val marcoAceita: String = "missao.$id.aceita"

    /** O marco de quando o herói volta e conta (ou, no aviso, de quando o fim já apareceu). */
    val marcoEntregue: String = "missao.$id.entregue"

    /** É um aviso do quadro: ninguém pede, e não há a volta. */
    val aviso: Boolean get() = quemPede == null && !principal

    /** O id do mapa em que a luta acontece. */
    val mapa: String get() = encontro.noMapa ?: Mapas.idDeFora(encontro.regiao)

    /** O id do mapa em que fica uma parada da missão. */
    fun mapaDa(parada: Parada): String = parada.noMapa ?: Mapas.idDeFora(encontro.regiao)

    /** O marco de quando o herói passou pela parada [i]. */
    fun marcoDaParada(i: Int): String = "missao.$id.parada.$i"

    /** A parada em que a missão está, pelos [marcos] da partida; null quando só falta a luta. */
    fun paradaDeAgora(marcos: Set<String>): Int? = paradas.indices.firstOrNull { marcoDaParada(it) !in marcos }

    /** Onde a luta começa, em tiles: chegar perto daqui dispara a chegada. */
    val coluna: Float get() = encontro.heroiColuna
    val linha: Float get() = encontro.heroiLinha

    /** A experiência que a missão paga a um herói do [nivelDoHeroi], na primeira vez. */
    fun experiencia(nivelDoHeroi: Int): Int = Progressao.experienciaDaMissao(nivelDoHeroi, nivel, principal)

    /** O ouro que a missão paga na primeira vez. */
    val ouro: Int get() = Progressao.ouroDaMissao(nivel, principal)
}

/**
 * Um lugar por onde a missão passa antes da luta: o tile ([coluna], [linha]), a [dica] que a seta mostra até
 * o herói chegar lá e as [falas] do que ele encontra. [noMapa] é o lugar fechado em que fica, se não for lá fora.
 */
class Parada(val coluna: Int, val linha: Int, val dica: String, val falas: List<Fala>, val noMapa: String? = null)

/** O que quem pediu dá na volta, além do prêmio da luta. */
class Presente(val ouro: Int = 0, val pocoes: Int = 0)

/** Em que pé está uma missão para a partida. */
enum class EstadoDaMissao {
    /** Ainda não apareceu: faltam outras missões ou nível. */
    BLOQUEADA,

    /** Quem pede está esperando o herói (o "!" em cima da cabeça), ou o aviso está no quadro. */
    DISPONIVEL,

    /** O herói aceitou e ainda não venceu a luta. */
    ACEITA,

    /** A luta foi vencida; falta voltar e contar (o "?" em cima de quem pediu). */
    VENCIDA,

    /** Acabou. */
    ENTREGUE,
}

/** As missões de cada região, e o que a partida já fez delas. */
object Missoes {
    /** Feita de novo, a missão paga esta parte do prêmio. */
    const val PARTE_DE_NOVO = 0.5f

    /** A tantos tiles de onde a luta começa, o herói chega ao lugar da missão. */
    const val RAIO_DA_CHEGADA = 2.5f

    /** Numa parada, ele chega quase em cima da pista. */
    const val RAIO_DA_PARADA = 1.6f

    /** O valor de [Partida.seguida] de quem escolheu seguir a história, e não uma missão. */
    const val HISTORIA = "historia"

    /** Na principal, o herói chega quando entra na clareira da toca. */
    const val RAIO_DA_CHEGADA_NA_PRINCIPAL = 3.5f

    private fun m(e: Especie, c: Float, l: Float, dormindo: Boolean = false) = Encontros.m(e, c, l, dormindo)

    /** As falas de uma parte da missão, escritas como nas cenas: `INABA diz "..."`. */
    private fun falas(roteiro: Roteiro.() -> Unit): List<Fala> = Roteiro().apply(roteiro).falas.toList()

    private fun fala(roteiro: Roteiro.() -> Unit): Fala = falas(roteiro).single()

    /** As missões do Vale do Trigo, do nível 3 ao 23, e a principal, no 30 (o teto do vale). */
    val DO_VALE: List<Missao> = listOf(
        Missao(
            "vale.javalis", "Javalis na estrada",
            "Dois javalis corrompidos fecham o cruzamento. Use as pedras e as cercas: quem bate fica tonto.",
            Encontro(
                "vale.javalis", "Javalis na estrada", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 15.5f, zonaColuna = 11.5f, zonaLinha = 14f,
                monstros = listOf(Encontros.m(Especie.JAVALI, 15.5f, 13.5f), Encontros.m(Especie.JAVALI, 8.5f, 14.5f)),
                nivel = 3, semente = 21,
            ),
            quemPede = INABA, lugar = "a estrada do sul",
            pedido = falas {
                INABA diz "{nome}! Graças à Deusa. Dois javalis de olho vermelho fecharam a estrada do sul."
                INABA diz "Eu ia levar trigo pro Piaro e voltei correndo. Com o trigo. E sem o chapéu. De novo."
                INABA diz "Tira eles de lá? É logo depois do cruzamento. Use as pedras: javali que bate fica tonto."
            },
            lembrete = fala { INABA diz "Os javalis estão na estrada do sul, logo depois do cruzamento. Cuidado com as presas!" },
            tocaia = setOf(0, 1),
            chegada = falas {
                NARRADOR diz "Terra revirada, cerca quebrada e um chapéu de palha pisoteado no meio da estrada."
                NARRADOR diz "Do mato, dois pares de olhos vermelhos. E um ronco de quem não gosta de visita."
            },
            fim = falas {
                INABA diz "Você conseguiu! E achou o meu chapéu? ...Pisoteado. Tudo bem, eu tenho outro. Tenho três."
                INABA diz "Toma, pela ajuda. E se um espantalho piscar pra você, já sabe: corre."
            },
            presente = Presente(ouro = 20),
        ),
        Missao(
            "vale.corvos", "Os corvos do Yuto",
            "Três corvos tomaram o campo de treino do Piaro e levaram a espada de pau do Yuto.",
            Encontro(
                "vale.corvos", "Os corvos do Yuto", Regiao.VALE_DO_TRIGO,
                heroiColuna = 8.5f, heroiLinha = 23.5f, zonaColuna = 6.5f, zonaLinha = 23.5f,
                monstros = listOf(m(Especie.CORVO, 5f, 22f), m(Especie.CORVO, 4.5f, 25f), m(Especie.CORVO, 7.5f, 26f)),
                nivel = 3, semente = 37,
            ),
            quemPede = YUTO, lugar = "o campo de treino do Piaro",
            pedido = falas {
                YUTO diz "{nome}! Os corvos roubaram a minha espada de pau! Eu fiz ela sozinho. Com a faca da vó."
                YUTO diz "Eu tava treinando no campo do Mestre Piaro. O Mestre só olhou e disse que corvo também treina."
                YUTO diz "Busca ela pra mim? O campo fica ao sul, do lado da cabana dele. Eu fico aqui. De guarda."
            },
            lembrete = fala { YUTO diz "O campo de treino fica ao sul, do lado da cabana do Mestre Piaro. Eu tô de guarda aqui!" },
            chegada = falas {
                NARRADOR diz "O boneco de palha do Piaro estava coberto de corvos. Um deles tinha uma espada de pau no bico."
            },
            fim = falas {
                YUTO diz "A minha espada! Tá toda bicada... Agora ela tem marca de batalha! Igual à sua!"
                YUTO diz "A vó mandou te dar isso, se você me ajudasse. Ela sabia que eu ia pedir. Ela sempre sabe."
            },
            presente = Presente(pocoes = 1),
        ),
        Missao(
            "vale.feno", "Feno roubado",
            "Diabretes roubam o feno do celeiro do Seu Inaba. E feno pega fogo.",
            Encontro(
                "vale.feno", "Feno roubado", Regiao.VALE_DO_TRIGO,
                heroiColuna = 42.5f, heroiLinha = 7.5f, zonaColuna = 45.5f, zonaLinha = 6f,
                monstros = listOf(m(Especie.DIABRETE, 47.5f, 4.5f), m(Especie.DIABRETE, 49.5f, 8.5f), m(Especie.CORVO, 44f, 2f)),
                nivel = 5, semente = 41,
            ),
            quemPede = INABA, lugar = "o celeiro da fazenda",
            pedido = falas {
                INABA diz "Lembra do feno que sumia? Descobri o ladrão. Os ladrões! Diabretes! Levam um fardo por noite."
                INABA diz "Eles se escondem atrás do celeiro, perto dos fardos. E eles cospem fogo. Perto do FENO."
                INABA diz "Vai lá antes que eles queimem a fazenda? O celeiro fica a leste, depois da ponte."
            },
            lembrete = fala { INABA diz "Os diabretes estão atrás do celeiro, a leste da ponte. Não deixa o fogo pegar no trigo!" },
            tocaia = setOf(0, 1),
            chegada = falas {
                NARRADOR diz "Atrás do celeiro, um fardo de feno andava sozinho. Embaixo dele, perninhas vermelhas."
            },
            fim = falas {
                INABA diz "O meu feno! Quer dizer, o que sobrou dele. Mas pra onde eles levavam tanto feno, hein?"
                HEROI diz "Pro sudeste. Pra Toca das Brasas."
                INABA diz "A toca do diabrete grande... Vou dormir com o forcado do lado da cama. Toma, pela ajuda."
            },
            presente = Presente(ouro = 30),
            depoisDe = listOf("vale.javalis"),
        ),
        Missao(
            "vale.espantalhos", "Espantalhos no trigal",
            "O Seu Inaba jura que os espantalhos do trigal grande se mexem. E chamam corvos.",
            Encontro(
                "vale.espantalhos", "Espantalhos no trigal", Regiao.VALE_DO_TRIGO,
                heroiColuna = 12.5f, heroiLinha = 21.5f, zonaColuna = 17f, zonaLinha = 21f,
                monstros = listOf(
                    Encontros.m(Especie.ESPANTALHO, 16.5f, 20.5f, dormindo = true),
                    Encontros.m(Especie.ESPANTALHO, 19.5f, 22.5f, dormindo = true),
                    Encontros.m(Especie.CORVO, 18f, 19f),
                ),
                nivel = 8, semente = 23,
            ),
            quemPede = INABA, lugar = "o trigal grande",
            pedido = falas {
                INABA diz "Ninguém acredita em mim. Mas você viu! Na noite do ataque, os espantalhos andaram!"
                INABA diz "Dois deles voltaram pro trigal grande e fingem que são espantalhos normais. Eu sei. Eu sinto."
                INABA diz "O trigal fica ao sul, perto da cabana do Piaro. Chegue devagar: eles só acordam de perto."
            },
            lembrete = fala { INABA diz "O trigal grande fica ao sul, depois da porteira. Espantalho que pisca, você bate!" },
            chegada = falas {
                NARRADOR diz "Dois espantalhos no meio do trigo. Parados. Parados demais. Um corvo pousou num deles e fugiu."
            },
            fim = falas {
                INABA diz "EU AVISEI! Eu avisei a vila inteira! Agora vão ter que me pedir desculpa. Um por um."
                INABA diz "Toma, que você merece. E pode contar pra todo mundo que o Inaba tinha razão. Duas vezes."
            },
            presente = Presente(ouro = 20, pocoes = 1),
            depoisDe = listOf("vale.feno"),
        ),
        Missao(
            "vale.pomar", "O pomar revirado",
            "Javalis comem as maçãs do pomar. Sem maçã, a Vó Ume não faz a torta.",
            Encontro(
                "vale.pomar", "O pomar revirado", Regiao.VALE_DO_TRIGO,
                heroiColuna = 30.5f, heroiLinha = 18.5f, zonaColuna = 35.5f, zonaLinha = 18.5f,
                monstros = listOf(m(Especie.JAVALI, 37.5f, 17.5f), m(Especie.JAVALI, 34.5f, 20.5f), m(Especie.CORVO, 39f, 15f)),
                nivel = 8, semente = 43,
            ),
            quemPede = VO_UME, lugar = "o pomar",
            pedido = falas {
                VO_UME diz "{nome}, quero fazer torta de maçã pra você. Mas o pomar virou chiqueiro."
                VO_UME diz "Javalis! Comendo as maçãs, quebrando os galhos. No meu tempo, javali tinha educação."
                VO_UME diz "O pomar fica a leste, depois da ponte, descendo da estrada. Leve a vassoura. Brincadeira. Leve a arma."
            },
            lembrete = fala { VO_UME diz "O pomar fica a leste, depois da ponte, descendo da estrada. Sem maçã, sem torta." },
            chegada = falas {
                NARRADOR diz "Maçã mordida pelo chão inteiro. E, entre as árvores, o ronco de quem comeu demais."
            },
            fim = falas {
                VO_UME diz "Que cheiro de maçã! Senta, que a torta sai num instante. Você está magr{o|a} demais pra herói."
                VO_UME diz "Leve duas fatias na mochila. Ninguém luta direito de barriga vazia. Nem o Julius lutava."
            },
            presente = Presente(pocoes = 2),
            depoisDe = listOf("vale.corvos"),
        ),
        Missao(
            "vale.moinho", "O moinho parado",
            "O moinho parou: tem bicho morando nas pás, e o moleiro não sai de casa.",
            Encontro(
                "vale.moinho", "O moinho parado", Regiao.VALE_DO_TRIGO,
                heroiColuna = 53.5f, heroiLinha = 9.5f, zonaColuna = 53f, zonaLinha = 6f,
                monstros = listOf(
                    m(Especie.CORVO, 51f, 3f),
                    m(Especie.CORVO, 55f, 2.5f),
                    m(Especie.DIABRETE, 56.5f, 6.5f),
                    m(Especie.ESPANTALHO, 50.5f, 8.5f, dormindo = true),
                ),
                nivel = 11, semente = 47,
            ),
            lugar = "o moinho",
            pedido = falas {
                NARRADOR diz "AVISO: O moinho parou. Tem bicho morando nas pás, e eu não saio de casa nem morto."
                NARRADOR diz "Quem espantar ganha pão de graça por um mês. Assinado: o moleiro, lá no nordeste do vale."
            },
            chegada = falas {
                NARRADOR diz "As pás do moinho estavam paradas e cheias de ninhos. Lá em cima, alguém riu com voz de brasa."
            },
            fim = falas {
                NARRADOR diz "Sem os ninhos, as pás voltaram a girar. Da janela, o moleiro acenou com um pão quente."
            },
            presente = Presente(ouro = 30, pocoes = 1),
            nivelMinimo = 8,
        ),
        Missao(
            "vale.lagoa", "A lagoa dos sapos",
            "A Akari precisa da erva-de-orvalho que nasce na beira da lagoa. Mas a beira tem dono.",
            Encontro(
                "vale.lagoa", "A lagoa dos sapos", Regiao.VALE_DO_TRIGO,
                heroiColuna = 47.5f, heroiLinha = 22.5f, zonaColuna = 49f, zonaLinha = 19.5f,
                monstros = listOf(
                    m(Especie.DIABRETE, 50.5f, 15.5f),
                    m(Especie.JAVALI, 52.5f, 21.5f),
                    m(Especie.CORVO, 48f, 17f),
                    m(Especie.CORVO, 51f, 22f),
                ),
                nivel = 11, semente = 53,
            ),
            quemPede = AKARI, lugar = "a lagoa dos sapos",
            pedido = falas {
                AKARI diz "{nome}, me ajuda? A Madre quer erva-de-orvalho pra fazer remédio. Só nasce na lagoa dos sapos."
                AKARI diz "Eu fui lá. Tinha um diabrete na outra margem jogando fogo em mim. Por cima da água!"
                AKARI diz "A lagoa fica a leste: atravesse a ponte e desça a estrada do meio. Eu rezo daqui. Forte."
            },
            lembrete = fala { AKARI diz "A lagoa fica a leste: atravesse a ponte e desça a estrada do meio. A erva tem flor azul!" },
            chegada = falas {
                NARRADOR diz "A erva-de-orvalho brilhava na margem. Do outro lado da água, uma risadinha e um estalo de fogo."
            },
            fim = falas {
                AKARI diz "Erva-de-orvalho! E nem está queimada. Bom, só um pouquinho. Obrigada, {nome}."
                AKARI diz "Com isso eu faço remédio pra vila toda. E estes dois são seus. Não precisa agradecer. Agradeça."
            },
            presente = Presente(pocoes = 2),
            nivelMinimo = 8,
        ),
        Missao(
            "vale.diabretes", "Diabretes no rio",
            "Diabretes atiram fogo da beira do rio. As árvores seguram as bolas de fogo.",
            Encontro(
                "vale.diabretes", "Diabretes no rio", Regiao.VALE_DO_TRIGO,
                heroiColuna = 20.5f, heroiLinha = 13.5f, zonaColuna = 20f, zonaLinha = 14f,
                monstros = listOf(
                    Encontros.m(Especie.DIABRETE, 22.5f, 17.5f),
                    Encontros.m(Especie.DIABRETE, 16.5f, 13.5f),
                    Encontros.m(Especie.CORVO, 22f, 11f),
                    Encontros.m(Especie.CORVO, 18f, 12f),
                ),
                nivel = 15, semente = 29,
            ),
            lugar = "a beira do rio",
            pedido = falas {
                NARRADOR diz "AVISO DA VILA: diabretes atiram fogo da beira do rio, perto da ponte. Ninguém busca água."
                NARRADOR diz "Quem foi buscar ontem voltou sem sobrancelha. Pede-se ajuda. E sobrancelha, se alguém tiver."
            },
            chegada = falas {
                NARRADOR diz "A beira do rio fumegava. Atrás das árvores, chifrinhos e o brilho de quem já ia atirar."
            },
            fim = falas {
                NARRADOR diz "Naquela tarde, o povo voltou a buscar água no rio. Todo mundo com sobrancelha."
            },
            presente = Presente(ouro = 40),
            nivelMinimo = 11,
        ),
        Missao(
            "vale.campos", "Os campos queimados",
            "Alguém acende o fogo de novo nos campos queimados, toda noite.",
            Encontro(
                "vale.campos", "Os campos queimados", Regiao.VALE_DO_TRIGO,
                heroiColuna = 12.5f, heroiLinha = 29.5f, zonaColuna = 17f, zonaLinha = 30f,
                monstros = listOf(m(Especie.DIABRETE, 20.5f, 28.5f), m(Especie.DIABRETE, 15.5f, 32.5f), m(Especie.ESPANTALHO, 20.5f, 32.5f)),
                nivel = 15, semente = 59,
            ),
            quemPede = PIARO, lugar = "os campos queimados",
            pedido = falas {
                PIARO diz "Os campos que queimaram no ataque ainda soltam fumaça. Fogo velho não dura tanto."
                PIARO diz "Alguém acende de novo, toda noite. Vá até lá e descubra quem. Ou o quê."
                PIARO diz "Ficam ao sul do trigal grande, descendo a estrada. E não pise na brasa, {nome}. Pise no diabrete."
            },
            lembrete = fala { PIARO diz "Os campos queimados ficam ao sul do trigal grande. Fogo que volta toda noite tem dono." },
            tocaia = setOf(0, 1, 2),
            chegada = falas {
                NARRADOR diz "No chão de cinza, alguém tinha riscado um desenho com carvão: um sol. Com dois chifres."
                NARRADOR diz "Do meio dos tocos saíram os desenhistas, com as mãos sujas de carvão. E de fogo."
            },
            fim = falas {
                PIARO diz "Um sol com chifres? ...Diabrete desenha qualquer coisa. Esquece isso."
                PIARO diz "Toma. Apostei com a Ume que você voltava inteir{o|a}. Ganhei. Metade é sua."
            },
            presente = Presente(ouro = 50),
            nivelMinimo = 11,
        ),
        Missao(
            "vale.memorial", "O memorial de Julius",
            "Alguma coisa anda revirando o cemitério, perto do memorial de Julius.",
            Encontro(
                "vale.memorial", "O memorial de Julius", Regiao.VALE_DO_TRIGO,
                heroiColuna = 10.5f, heroiLinha = 33.5f, zonaColuna = 6f, zonaLinha = 33.5f,
                monstros = listOf(
                    m(Especie.ESPANTALHO, 3.5f, 34.5f, dormindo = true),
                    m(Especie.ESPANTALHO, 6.5f, 30.5f, dormindo = true),
                    m(Especie.CORVO, 5f, 35.5f),
                    m(Especie.CORVO, 8f, 31f),
                ),
                nivel = 19, semente = 61,
            ),
            quemPede = AYAME, lugar = "o cemitério",
            pedido = falas {
                AYAME diz "{nome}, o coveiro diz que alguma coisa revira o cemitério à noite. Perto do memorial de Julius."
                AYAME diz "O seu tio-avô subiu aos céus para servir à Senhora. O memorial dele é sagrado."
                AYAME diz "O cemitério fica a sudoeste, depois da cabana do Piaro. Vá, e que a Deusa vigie você."
            },
            lembrete = fala { AYAME diz "O cemitério fica a sudoeste, depois da cabana do Piaro. A Deusa vigia você. Sempre." },
            chegada = falas {
                NARRADOR diz "No memorial de Julius havia flores frescas. Quem traz flores a um herói de 45 anos atrás?"
                NARRADOR diz "Entre as lápides, dois espantalhos que ninguém lembrava de ter posto ali viraram a cabeça."
            },
            fim = falas {
                AYAME diz "Flores no memorial? Todo Dia da Aurora aparecem flores lá. Nunca vi quem leva."
                AYAME diz "Leve esta água benta. A Senhora recompensa quem a serve, {nome}. Ela nunca esquece."
            },
            presente = Presente(pocoes = 2),
            nivelMinimo = 15,
        ),
        Missao(
            "vale.ronda", "A ronda do vale",
            "Patrulha completa pelo cruzamento: um pouco de cada monstro do vale, mais fortes.",
            Encontro(
                "vale.ronda", "A ronda do vale", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 12.5f, zonaColuna = 11f, zonaLinha = 12.5f,
                monstros = listOf(
                    Encontros.m(Especie.JAVALI, 15.5f, 13.5f),
                    Encontros.m(Especie.DIABRETE, 8.5f, 13.5f),
                    Encontros.m(Especie.ESPANTALHO, 6.5f, 11.5f, dormindo = true),
                    Encontros.m(Especie.CORVO, 13f, 9f),
                ),
                nivel = 23, semente = 31,
            ),
            quemPede = PIARO, lugar = "o cruzamento",
            pedido = falas {
                PIARO diz "Depois que o Fagulho fugiu, os monstros do vale ficaram sem dono. E bicho sem dono fica valente."
                PIARO diz "Eles vão tentar o cruzamento, na saída da vila. Todos juntos. Esteja lá antes deles."
                PIARO diz "Não precisa vencer rápido. Precisa vencer de pé."
            },
            lembrete = fala { PIARO diz "O cruzamento fica na saída da vila, ao sul da praça. Vença de pé." },
            tocaia = setOf(0, 1, 2, 3),
            chegada = falas {
                NARRADOR diz "No cruzamento, o vento parou. Do trigo, do rio e da estrada, vieram todos de uma vez."
            },
            fim = falas {
                PIARO diz "Javali, diabrete, espantalho e corvo, tudo junto. E você ainda está de pé. Hum."
                PIARO diz "Agora sim. Quando quiser, a Toca das Brasas está esperando. O Fagulho também."
            },
            presente = Presente(ouro = 60),
            depoisDe = listOf("vale.campos"),
            nivelMinimo = 19,
        ),
        Missao(
            "vale.pedreira", "A pedreira",
            "O Tetsu precisa do ferro da pedreira. Mas quem desce lá não volta.",
            Encontro(
                "vale.pedreira", "A pedreira", Regiao.VALE_DO_TRIGO,
                heroiColuna = 44.5f, heroiLinha = 34.5f, zonaColuna = 40f, zonaLinha = 37.5f,
                monstros = listOf(
                    m(Especie.JAVALI, 36.5f, 36.5f),
                    m(Especie.JAVALI, 41.5f, 38.5f),
                    m(Especie.DIABRETE, 35.5f, 40.5f),
                    m(Especie.DIABRETE, 43.5f, 40.5f),
                ),
                nivel = 23, semente = 67,
            ),
            quemPede = TETSU, lugar = "a pedreira",
            pedido = falas {
                TETSU diz "{nome}. P-preciso de ferro bom. O da pedreira. Pra forjar coisa melhor que essas da loja."
                TETSU diz "Mas desde o ataque, quem desce lá não volta. Tem javali do tamanho de carroça. E diabrete."
                TETSU diz "A pedreira fica no fim da estrada do meio, ao sul. Traz uns três pedaços? Ou dois."
            },
            lembrete = fala { TETSU diz "A pedreira fica no fim da estrada do meio, ao sul. O ferro é a pedra escura e pesada." },
            chegada = falas {
                NARRADOR diz "Pedra escura de ferro por todo lado. E, no meio dela, presas, chifres e cheiro de enxofre."
            },
            fim = falas {
                TETSU diz "F-ferro! Ferro bom! Com isso eu faço... uma coisa bonita. Pra loja. Não pra Akari. Pra loja."
                TETSU diz "Toma. É pouco, mas é honesto. Igual ferro bom."
            },
            presente = Presente(ouro = 80),
            nivelMinimo = 19,
        ),
        Missao(
            "vale.toca", "A Toca das Brasas",
            "O Fagulho, o Diabrete-Mor, lambe as feridas na Toca das Brasas. Vença-o para abrir a estrada.",
            // Dentro da toca, na câmara do ninho: o Fagulho sai da fenda, com dois diabretes do lado.
            Encontro(
                "vale.toca", "A Toca das Brasas", Regiao.VALE_DO_TRIGO,
                heroiColuna = TocaDasBrasas.HEROI_NA_ARENA.first, heroiLinha = TocaDasBrasas.HEROI_NA_ARENA.second,
                zonaColuna = TocaDasBrasas.CENTRO_DA_ARENA.first, zonaLinha = TocaDasBrasas.CENTRO_DA_ARENA.second,
                monstros = listOf(
                    m(Especie.FAGULHO, TocaDasBrasas.FENDA_DO_COVIL.first, TocaDasBrasas.FENDA_DO_COVIL.second),
                    m(Especie.DIABRETE, 12.5f, 6f),
                    m(Especie.DIABRETE, 18.5f, 6f),
                ),
                nivel = 30, podeFugir = false, semente = 71, noMapa = TocaDasBrasas.ID,
            ),
            principal = true, quemPede = PIARO, lugar = "a Toca das Brasas",
            tocaia = setOf(0),
            chegada = falas {
                NARRADOR diz "O chão da câmara estava quente como pedra de forno. Lá do fundo, da fenda, saiu uma risada fina."
                FAGULHO diz "Olha só! {O camponês|A camponesa} que brilha! Veio buscar o resto do fogo?"
            },
        ),
    )

    /** As missões da região. */
    fun da(r: Regiao): List<Missao> = when (r) {
        Regiao.VALE_DO_TRIGO -> DO_VALE
        else -> Contos.da(r).missoes
    }

    private val porId: Map<String, Missao> by lazy { Regiao.entries.flatMap { da(it) }.associateBy { it.id } }

    fun missao(id: String): Missao? = porId[id]

    /** A missão principal da região: a do chefe da área. */
    fun principal(r: Regiao): Missao? = da(r).firstOrNull { it.principal }

    /** Em que pé a missão [m] está na partida [p]. */
    fun estado(m: Missao, p: Partida): EstadoDaMissao = when {
        m.marcoEntregue in p.marcos -> EstadoDaMissao.ENTREGUE
        m.marco in p.marcos || (m.principal && m.encontro.regiao.marcoDoChefe in p.marcos) ->
            if (m.quemPede == null || m.principal) EstadoDaMissao.ENTREGUE else EstadoDaMissao.VENCIDA
        // A principal já começa aceita, assim que a história chega à vez dela.
        m.principal -> if (Enredo.esperaOChefe(p.passo, m.encontro.regiao)) EstadoDaMissao.ACEITA else EstadoDaMissao.BLOQUEADA
        m.marcoAceita in p.marcos -> EstadoDaMissao.ACEITA
        p.nivel >= m.nivelMinimo && m.depoisDe.all { id -> porId[id]?.let { estado(it, p) == EstadoDaMissao.ENTREGUE } ?: true } ->
            EstadoDaMissao.DISPONIVEL
        else -> EstadoDaMissao.BLOQUEADA
    }

    /** As missões da região da partida no estado [e]. */
    fun noEstado(p: Partida, e: EstadoDaMissao): List<Missao> = da(p.regiao).filter { estado(it, p) == e }

    /** O que [quem] tem para o herói, na ordem: uma missão para entregar, uma para pedir e uma em curso. */
    fun paraEntregar(quem: Personagem, p: Partida): Missao? =
        da(p.regiao).firstOrNull { it.quemPede == quem && estado(it, p) == EstadoDaMissao.VENCIDA }

    fun paraPedir(quem: Personagem, p: Partida): Missao? =
        da(p.regiao).firstOrNull { it.quemPede == quem && !it.principal && estado(it, p) == EstadoDaMissao.DISPONIVEL }

    fun emCurso(quem: Personagem, p: Partida): Missao? =
        da(p.regiao).firstOrNull { it.quemPede == quem && !it.principal && estado(it, p) == EstadoDaMissao.ACEITA }

    /** O balão em cima de quem tem missão: '?' para entregar, '!' para pedir. */
    fun balao(quem: Personagem, p: Partida): Char? = when {
        paraEntregar(quem, p) != null -> '?'
        paraPedir(quem, p) != null -> '!'
        else -> null
    }

    /** O nível a partir do qual a seta mostra a principal sozinha: 3/4 do caminho até o teto da região. */
    private fun pertoDoFim(r: Regiao): Int = r.niveis.first + (r.niveis.last - r.niveis.first) * 3 / 4

    /** A missão que o jogador escolheu seguir, se ela ainda tiver o que fazer. */
    private fun escolhida(p: Partida): Missao? {
        val ativos = setOf(EstadoDaMissao.DISPONIVEL, EstadoDaMissao.ACEITA, EstadoDaMissao.VENCIDA)
        return p.seguida?.let { porId[it] }?.takeIf { estado(it, p) in ativos }
    }

    /**
     * A missão que a seta acompanha: a escolhida, se ainda tiver o que fazer. Sem ela, a história vem antes, se
     * tiver aonde ir (e aqui não há missão: veja [Enredo.objetivo]); depois, uma missão para entregar, uma
     * aceita e, perto do teto de nível, a principal.
     */
    fun seguida(p: Partida): Missao? {
        escolhida(p)?.let { return it }
        if (Enredo.objetivo(p.passo) != null) return null
        val lista = da(p.regiao)
        lista.firstOrNull { !it.principal && estado(it, p) == EstadoDaMissao.VENCIDA }?.let { return it }
        lista.firstOrNull { !it.principal && estado(it, p) == EstadoDaMissao.ACEITA }?.let { return it }
        return lista.firstOrNull { it.principal && estado(it, p) == EstadoDaMissao.ACEITA && p.nivel >= pertoDoFim(p.regiao) }
    }
}
