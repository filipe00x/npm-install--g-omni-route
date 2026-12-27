package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * Como alguém da história se parece e se veste. É daqui que saem o morador do mapa, quem entra em cena nas conversas
 * da história e o rosto de quem não tem um retrato só seu.
 */
class Figurino(
    val aparencia: Aparencia,
    val equipamento: Equipamento = Equipamento(),
    /** Criança: o desenho é mais baixo. */
    val crianca: Boolean = false,
    /** A família do herói puxa a pele e o cabelo dele. */
    val peleDoHeroi: Boolean = false,
    val cabeloDoHeroi: Boolean = false,
    /** Quem já morreu aparece como alma, azulada. */
    val alma: Boolean = false,
) {
    /** A barba, o que vai na cabeça e as cores da roupa, tirados do retrato. */
    internal var tracos: Tracos? = null

    /** Os passos de quem anda no mapa ao lado deste [heroi]. */
    fun andando(heroi: Aparencia? = null): Passos = Heroi.andandoNoMapa(aoLadoDe(heroi), equipamento, tracos)

    /** A aparência ao lado deste [heroi]. */
    fun aoLadoDe(heroi: Aparencia?): Aparencia {
        if (heroi == null || (!peleDoHeroi && !cabeloDoHeroi)) return aparencia
        val a = aparencia
        return Aparencia(
            a.nome, if (peleDoHeroi) heroi.pele else a.pele, if (cabeloDoHeroi) heroi.cabelo else a.cabelo, a.roupa, a.genero, a.penteado,
        )
    }
}

/** O figurino de cada pessoa da história. Quem não tem corpo de gente (a Deusa, os demônios, os dragões, o carvalho) fica de fora. */
object Elenco {
    private val guardados = HashMap<Personagem, Figurino?>()

    fun de(quem: Personagem): Figurino? = guardados.getOrPut(quem) { montar(quem)?.also { it.tracos = Tracos.de(quem) } }

    /** Todos os que têm figurino, na ordem do elenco. */
    val todos: List<Personagem> get() = Personagem.entries.filter { de(it) != null }

    /** Quem vende na loja da região. */
    fun vendedor(r: Regiao): Personagem = when (r) {
        Regiao.VALE_DO_TRIGO -> Personagem.TETSU
        Regiao.BOSQUE_DOS_SUSSURROS -> Personagem.HISA
        Regiao.ESTRADA_REAL -> Personagem.BIZEN
        Regiao.LAGOS_DE_NEVOA -> Personagem.TSUMUGI
        Regiao.MONTES_DE_FERRO -> Personagem.BROM
        Regiao.COSTA_DAS_GAIVOTAS -> Personagem.ISANA
        Regiao.DESERTO_DE_AMBAR -> Personagem.ZAHIR
        Regiao.TUNDRA_DE_CRISTAL -> Personagem.SHIMO
        Regiao.RUINAS_DE_AELORIA -> Personagem.ELARIN
        Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE, Regiao.REINO_DOS_MORTOS, Regiao.ALTAR_DOS_CEUS -> Personagem.ITTETSU
    }

    private fun v(c: Conjunto) = Vestido(c)

    private fun homem(
        nome: String, pele: TomDePele, cabelo: CorDoCabelo, roupa: RoupaInicial = RoupaInicial.LAVRADOR, penteado: Penteado = Penteado.ESPETADO,
    ) = Aparencia(nome, pele, cabelo, roupa, Genero.HEROI, penteado)

    private fun mulher(
        nome: String, pele: TomDePele, cabelo: CorDoCabelo, roupa: RoupaInicial = RoupaInicial.LAVRADOR, penteado: Penteado = Penteado.LONGO,
    ) = Aparencia(nome, pele, cabelo, roupa, Genero.HEROINA, penteado)

    private fun montar(quem: Personagem): Figurino? = when (quem) {
        // Vila Aurora
        Personagem.VO_UME -> Figurino(
            mulher("Ume", TomDePele.DOURADA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR, Penteado.COQUE), peleDoHeroi = true,
        )
        Personagem.YUTO -> Figurino(
            homem("Yuto", TomDePele.DOURADA, CorDoCabelo.CASTANHO, RoupaInicial.LENHADOR), crianca = true, peleDoHeroi = true, cabeloDoHeroi = true,
        )
        Personagem.PIARO -> Figurino(
            homem("Piaro", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.ANDARILHO, Penteado.CHANEL),
            Equipamento(arma = Empunhada(Arma.CAJADO_DE_GALHO_VIVO)),
        )
        Personagem.AYAME -> Figurino(
            mulher("Ayame", TomDePele.CLARA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO), Equipamento(peito = v(Conjunto.ORACULO)),
        )
        Personagem.TETSU -> Figurino(
            homem("Tetsu", TomDePele.ESCURA, CorDoCabelo.PRETO, RoupaInicial.LENHADOR),
            Equipamento(arma = Empunhada(Arma.MARTELO_E_ESCUDO_PIPA)),
        )
        Personagem.INABA -> Figurino(homem("Inaba", TomDePele.BRONZE, CorDoCabelo.GRISALHO))

        // Os Quatro Fiéis
        Personagem.AKARI -> Figurino(
            mulher("Akari", TomDePele.ROSADA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Penteado.LONGO), Equipamento(peito = v(Conjunto.MONGE)),
        )
        Personagem.KAZAN -> Figurino(
            homem("Kazan", TomDePele.ESCURA, CorDoCabelo.PRETO, RoupaInicial.LENHADOR),
            Equipamento(peito = v(Conjunto.BATEDOR), pes = v(Conjunto.BATEDOR), arma = Empunhada(Arma.MACHADO_BARBADO)),
        )
        Personagem.BERTA -> Figurino(
            mulher("Berta", TomDePele.BRONZE, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR, Penteado.COQUE),
            Equipamento(arma = Empunhada(Arma.MACA_E_BROQUEL)),
        )
        Personagem.MOLL -> Figurino(
            mulher("Moll", TomDePele.MORENA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Penteado.CHANEL),
            Equipamento(peito = v(Conjunto.CORSARIO), pes = v(Conjunto.CORSARIO), arma = Empunhada(Arma.PUNHAL_E_FACAS)),
        )

        // Valcoroa
        Personagem.LEONEL -> Figurino(
            homem("Leonel", TomDePele.CLARA, CorDoCabelo.LOIRO, penteado = Penteado.LONGO),
            Equipamento(peito = v(Conjunto.SOLAR), pes = v(Conjunto.SOLAR), capa = v(Conjunto.SOLAR), arma = Empunhada(Arma.ESPADA_LONGA)),
        )
        Personagem.LOURENCO -> Figurino(
            homem("Lourenço", TomDePele.ROSADA, CorDoCabelo.CASTANHO, RoupaInicial.ANDARILHO), Equipamento(peito = v(Conjunto.MONGE)),
        )
        Personagem.ENSO -> Figurino(
            homem("Enso", TomDePele.CLARA, CorDoCabelo.GRISALHO, penteado = Penteado.LONGO),
            Equipamento(peito = v(Conjunto.ORACULO), pes = v(Conjunto.ORACULO), capa = v(Conjunto.ORACULO)),
        )
        Personagem.RAIKA -> Figurino(
            mulher("Raika", TomDePele.MORENA, CorDoCabelo.RUIVO, RoupaInicial.LENHADOR, Penteado.TRANCA),
            Equipamento(peito = v(Conjunto.CACADOR), pes = v(Conjunto.CACADOR)),
        )
        Personagem.HIDEMARO -> Figurino(
            homem("Hidemaro", TomDePele.ROSADA, CorDoCabelo.GRISALHO, penteado = Penteado.LONGO),
            Equipamento(peito = v(Conjunto.SABIO), pes = v(Conjunto.CAVALEIRO), capa = v(Conjunto.CAVALEIRO)),
        )
        Personagem.BIZEN -> Figurino(
            homem("Bizen", TomDePele.ROSADA, CorDoCabelo.GRISALHO, penteado = Penteado.CHANEL), Equipamento(peito = v(Conjunto.CAVALEIRO)),
        )
        Personagem.DAIGO -> Figurino(
            homem("Daigo", TomDePele.BRONZE, CorDoCabelo.CASTANHO),
            Equipamento(v(Conjunto.VANGUARDA), v(Conjunto.VANGUARDA), v(Conjunto.VANGUARDA), arma = Empunhada(Arma.LANCA_DE_GUERRA)),
        )
        Personagem.NORI -> Figurino(mulher("Nori", TomDePele.MORENA, CorDoCabelo.CASTANHO, RoupaInicial.LENHADOR, Penteado.TRANCA))
        Personagem.KIKU -> Figurino(mulher("Kiku", TomDePele.DOURADA, CorDoCabelo.PRETO, penteado = Penteado.RABO))
        Personagem.JUN -> Figurino(
            homem("Jun", TomDePele.CLARA, CorDoCabelo.CASTANHO, RoupaInicial.ANDARILHO), Equipamento(arma = Empunhada(Arma.ESPADA_DA_VANGUARDA)),
        )
        Personagem.TITA -> Figurino(
            mulher("Tita", TomDePele.BRONZE, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Penteado.CHANEL), crianca = true,
        )

        // O povo das outras cidades
        Personagem.HISA -> Figurino(
            mulher("Hisa", TomDePele.CLARA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Penteado.TRANCA), Equipamento(peito = v(Conjunto.RASTREADOR)),
        )
        Personagem.KODA -> Figurino(homem("Koda", TomDePele.MORENA, CorDoCabelo.CASTANHO, RoupaInicial.LENHADOR))
        Personagem.SHIHO -> Figurino(mulher("Shiho", TomDePele.DOURADA, CorDoCabelo.GRISALHO, penteado = Penteado.COQUE))
        Personagem.MIO -> Figurino(mulher("Mio", TomDePele.CLARA, CorDoCabelo.PRETO, penteado = Penteado.CHANEL), crianca = true)
        Personagem.RIKU -> Figurino(homem("Riku", TomDePele.CLARA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO), crianca = true)
        Personagem.TSUMUGI -> Figurino(
            mulher("Tsumugi", TomDePele.DOURADA, CorDoCabelo.PRETO, penteado = Penteado.COQUE), Equipamento(peito = v(Conjunto.VIAJANTE)),
        )
        Personagem.SABA -> Figurino(homem("Saba", TomDePele.BRONZE, CorDoCabelo.GRISALHO, RoupaInicial.ANDARILHO))
        Personagem.NAGI -> Figurino(
            mulher("Nagi", TomDePele.BRONZE, CorDoCabelo.AZUL_NOITE, RoupaInicial.ANDARILHO, Penteado.RABO), Equipamento(pes = v(Conjunto.CORSARIO)),
        )
        Personagem.GORO -> Figurino(homem("Goro", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR))
        Personagem.SUMI -> Figurino(mulher("Sumi", TomDePele.ROSADA, CorDoCabelo.PRETO, penteado = Penteado.TRANCA), crianca = true)
        Personagem.BROM -> Figurino(homem("Brom", TomDePele.BRONZE, CorDoCabelo.RUIVO), Equipamento(peito = v(Conjunto.VANGUARDA)))
        Personagem.GRUM -> Figurino(
            homem("Grum", TomDePele.ROSADA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR, Penteado.LONGO), Equipamento(peito = v(Conjunto.BATEDOR)),
        )
        Personagem.ISANA -> Figurino(
            mulher("Isana", TomDePele.MORENA, CorDoCabelo.PRETO), Equipamento(cabeca = v(Conjunto.CORSARIO), peito = v(Conjunto.CORSARIO)),
        )
        Personagem.TERUO -> Figurino(homem("Teruo", TomDePele.DOURADA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR, Penteado.CHANEL))
        Personagem.ZAHIR -> Figurino(
            homem("Zahir", TomDePele.ESCURA, CorDoCabelo.PRETO), Equipamento(cabeca = v(Conjunto.NOMADE), peito = v(Conjunto.NOMADE)),
        )
        Personagem.SHIMO -> Figurino(mulher("Shimo", TomDePele.CLARA, CorDoCabelo.LOIRO, penteado = Penteado.TRANCA), Equipamento(peito = v(Conjunto.LOBO)))
        Personagem.ELARIN -> Figurino(
            homem("Elarin", TomDePele.CLARA, CorDoCabelo.GRISALHO, penteado = Penteado.LONGO), Equipamento(peito = v(Conjunto.ARQUIMAGO)),
        )
        Personagem.ITTETSU -> Figurino(homem("Ittetsu", TomDePele.ESCURA, CorDoCabelo.GRISALHO), Equipamento(peito = v(Conjunto.OBSIDIANA)))
        Personagem.TOMOE -> Figurino(
            mulher("Tomoe", TomDePele.MORENA, CorDoCabelo.GRISALHO, penteado = Penteado.RABO),
            Equipamento(peito = v(Conjunto.VANGUARDA), pes = v(Conjunto.VANGUARDA), capa = v(Conjunto.VANGUARDA), arma = Empunhada(Arma.LANCA_DE_GUERRA)),
        )

        // O Reino dos Mortos
        Personagem.ROKUMON -> Figurino(
            homem("Rokumon", TomDePele.CLARA, CorDoCabelo.GRISALHO, RoupaInicial.ANDARILHO, Penteado.LONGO),
            Equipamento(cabeca = v(Conjunto.CREPUSCULO), peito = v(Conjunto.CREPUSCULO), arma = Empunhada(Arma.BORDAO_DO_PEREGRINO)),
        )
        Personagem.JULIUS -> Figurino(
            homem("Julius", TomDePele.DOURADA, CorDoCabelo.CASTANHO, RoupaInicial.ANDARILHO),
            Equipamento(peito = v(Conjunto.CAVALEIRO), arma = Empunhada(Arma.ESPADA_LONGA)), alma = true,
        )
        Personagem.MAMORU -> Figurino(
            homem("Mamoru", TomDePele.MORENA, CorDoCabelo.PRETO), Equipamento(peito = v(Conjunto.CAVALEIRO), pes = v(Conjunto.CAVALEIRO)), alma = true,
        )
        Personagem.KOJI -> Figurino(homem("Koji", TomDePele.DOURADA, CorDoCabelo.CASTANHO, RoupaInicial.LENHADOR), alma = true)
        Personagem.ZENJI -> Figurino(
            homem("Zenji", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.ANDARILHO, Penteado.RABO), Equipamento(peito = v(Conjunto.BATEDOR)), alma = true,
        )
        Personagem.RURI -> Figurino(mulher("Ruri", TomDePele.CLARA, CorDoCabelo.PRETO, penteado = Penteado.LONGO), Equipamento(peito = v(Conjunto.ORACULO)), alma = true)

        else -> null
    }
}
