// Gerado por ferramentas/arte/exportar.py. Não edite à mão: mude o desenho lá e rode o script de novo.

package io.github.filipe00x.rpg.arte

/** As 3 linhas de armadura. Qualquer classe pode vestir qualquer linha. */
enum class LinhaDeArmadura(val nome: String) {
    PLACAS("Placas"),
    COURO("Couro"),
    TECIDO("Tecido"),
}

/**
 * Os conjuntos de armadura, 7 por linha. Cada um tem cabeça, peito, botas e capa, vendidas em
 * separado, do tier 1 ao 8. O desenho não muda com o tier: só a cor da gema de cada peça.
 */
enum class Conjunto(
    val nome: String,
    val linha: LinhaDeArmadura,
    val nomeDaCabeca: String,
    val nomeDoPeito: String,
    val nomeDasBotas: String,
    val nomeDaCapa: String,
) {
    VANGUARDA(
        "Vanguarda", LinhaDeArmadura.PLACAS,
        "Chapéu de guerra com cota", "Brigantina da vanguarda", "Botas com grevas", "Meia-capa da vanguarda",
    ),
    CAVALEIRO(
        "Cavaleiro", LinhaDeArmadura.PLACAS,
        "Elmo com penacho", "Armadura do cavaleiro", "Escarpes de aço", "Capa vermelha",
    ),
    LUNAR(
        "Guarda Lunar", LinhaDeArmadura.PLACAS,
        "Celada da lua", "Couraça lunar", "Escarpes de prata", "Capa da noite",
    ),
    SOLAR(
        "Paladino Solar", LinhaDeArmadura.PLACAS,
        "Elmo da coroa solar", "Couraça do sol", "Escarpes de ouro", "Manto do alvorecer",
    ),
    DRAGONARIO(
        "Dragonário", LinhaDeArmadura.PLACAS,
        "Crânio de dragão", "Couraça de escamas", "Garras de dragão", "Asas rasgadas",
    ),
    BOSQUE(
        "Cavaleiro do Bosque", LinhaDeArmadura.PLACAS,
        "Elmo da galhada", "Couraça de folhas de bronze", "Grevas de raiz", "Manto de folhas",
    ),
    OBSIDIANA(
        "Guardião de Obsidiana", LinhaDeArmadura.PLACAS,
        "Elmo de chifres de obsidiana", "Couraça de obsidiana", "Escarpes de obsidiana", "Capa de cinzas",
    ),
    BATEDOR(
        "Batedor", LinhaDeArmadura.COURO,
        "Bandana de penas", "Gibão com bandoleira", "Faixas de caminhada", "Capa curta de franjas",
    ),
    RASTREADOR(
        "Rastreador", LinhaDeArmadura.COURO,
        "Capuz do rastreador", "Gibão de placas de couro", "Botas dobradas", "Capa verde",
    ),
    LOBO(
        "Lobo Sombrio", LinhaDeArmadura.COURO,
        "Capuz de lobo", "Manto de pele de lobo", "Botas de pele", "Pele do lobo sombrio",
    ),
    SERPE(
        "Serpe Alada", LinhaDeArmadura.COURO,
        "Gorro de crista", "Gibão de escamas de serpe", "Botas altas de fivela", "Capa de membrana",
    ),
    CACADOR(
        "Caçador de Dragões", LinhaDeArmadura.COURO,
        "Capuz com chifres", "Casaco de escamas de dragão", "Botas com garras", "Capa de escamas",
    ),
    CORSARIO(
        "Corsário", LinhaDeArmadura.COURO,
        "Tricórnio do corsário", "Casaco de capitão", "Botas de cano dobrado", "Capa do capitão",
    ),
    NOMADE(
        "Nômade das Dunas", LinhaDeArmadura.COURO,
        "Turbante com véu", "Mantos do deserto", "Botas enfaixadas", "Capa das dunas",
    ),
    ALQUIMISTA(
        "Alquimista", LinhaDeArmadura.TECIDO,
        "Cartola com óculos", "Casaco com avental", "Botas de fivela", "Capa de couro do alquimista",
    ),
    VIAJANTE(
        "Viajante Arcano", LinhaDeArmadura.TECIDO,
        "Chapéu de viajante", "Casaco anil", "Botas de viagem", "Capa de viagem",
    ),
    SABIO(
        "Sábio", LinhaDeArmadura.TECIDO,
        "Chapéu do sábio", "Manto roxo", "Sapatos de bico", "Capa das runas",
    ),
    ORACULO(
        "Oráculo Celeste", LinhaDeArmadura.TECIDO,
        "Véu do oráculo", "Túnica celeste", "Sandálias de ouro", "Manto do céu",
    ),
    ARQUIMAGO(
        "Arquimago Estelar", LinhaDeArmadura.TECIDO,
        "Coroa de estrelas", "Manto estelar", "Sapatilhas estelares", "Capa das constelações",
    ),
    CREPUSCULO(
        "Vigia do Crepúsculo", LinhaDeArmadura.TECIDO,
        "Capuz do corvo", "Manto do crepúsculo", "Sapatos de prata", "Capa de penas de corvo",
    ),
    MONGE(
        "Monge Peregrino", LinhaDeArmadura.TECIDO,
        "Chapéu de palha", "Túnica açafrão", "Sandálias de palha", "Manto de retalhos",
    ),
    ;

    internal val desenho: PecasDoConjunto
        get() = when (this) {
            VANGUARDA -> DesenhosDasArmaduras.VANGUARDA
            CAVALEIRO -> DesenhosDasArmaduras.CAVALEIRO
            LUNAR -> DesenhosDasArmaduras.LUNAR
            SOLAR -> DesenhosDasArmaduras.SOLAR
            DRAGONARIO -> DesenhosDasArmaduras.DRAGONARIO
            BOSQUE -> DesenhosDasArmaduras.BOSQUE
            OBSIDIANA -> DesenhosDasArmaduras.OBSIDIANA
            BATEDOR -> DesenhosDasArmaduras.BATEDOR
            RASTREADOR -> DesenhosDasArmaduras.RASTREADOR
            LOBO -> DesenhosDasArmaduras.LOBO
            SERPE -> DesenhosDasArmaduras.SERPE
            CACADOR -> DesenhosDasArmaduras.CACADOR
            CORSARIO -> DesenhosDasArmaduras.CORSARIO
            NOMADE -> DesenhosDasArmaduras.NOMADE
            ALQUIMISTA -> DesenhosDasArmaduras.ALQUIMISTA
            VIAJANTE -> DesenhosDasArmaduras.VIAJANTE
            SABIO -> DesenhosDasArmaduras.SABIO
            ORACULO -> DesenhosDasArmaduras.ORACULO
            ARQUIMAGO -> DesenhosDasArmaduras.ARQUIMAGO
            CREPUSCULO -> DesenhosDasArmaduras.CREPUSCULO
            MONGE -> DesenhosDasArmaduras.MONGE
        }

    internal val mapa: PecasDoMapa
        get() = when (this) {
            VANGUARDA -> DesenhosDoMapa.VANGUARDA
            CAVALEIRO -> DesenhosDoMapa.CAVALEIRO
            LUNAR -> DesenhosDoMapa.LUNAR
            SOLAR -> DesenhosDoMapa.SOLAR
            DRAGONARIO -> DesenhosDoMapa.DRAGONARIO
            BOSQUE -> DesenhosDoMapa.BOSQUE
            OBSIDIANA -> DesenhosDoMapa.OBSIDIANA
            BATEDOR -> DesenhosDoMapa.BATEDOR
            RASTREADOR -> DesenhosDoMapa.RASTREADOR
            LOBO -> DesenhosDoMapa.LOBO
            SERPE -> DesenhosDoMapa.SERPE
            CACADOR -> DesenhosDoMapa.CACADOR
            CORSARIO -> DesenhosDoMapa.CORSARIO
            NOMADE -> DesenhosDoMapa.NOMADE
            ALQUIMISTA -> DesenhosDoMapa.ALQUIMISTA
            VIAJANTE -> DesenhosDoMapa.VIAJANTE
            SABIO -> DesenhosDoMapa.SABIO
            ORACULO -> DesenhosDoMapa.ORACULO
            ARQUIMAGO -> DesenhosDoMapa.ARQUIMAGO
            CREPUSCULO -> DesenhosDoMapa.CREPUSCULO
            MONGE -> DesenhosDoMapa.MONGE
        }
}

/** Os 10 tipos de arma. A arma equipada define a classe do herói. */
enum class TipoDeArma(val nome: String, val classe: String) {
    ESPADA("Espada", "Espadachim"),
    LANCA("Lança", "Lanceiro"),
    MACHADO("Machado", "Guerreiro"),
    MARTELO("Martelo e escudo", "Guardião"),
    ARCO("Arco", "Arqueiro"),
    BESTA("Besta", "Caçador"),
    ADAGAS("Adagas", "Assassino"),
    CAJADO("Cajado", "Mago Elemental"),
    CETRO("Cetro", "Clérigo"),
    GRIMORIO("Grimório", "Mago das Sombras"),
    ;

    /** A arma nas costas (ou na cintura) do herói do mapa: o desenho é o mesmo para o tipo todo. */
    internal val mapa: ArmaDoMapa
        get() = when (this) {
            ESPADA -> DesenhosDoMapa.ESPADA
            LANCA -> DesenhosDoMapa.LANCA
            MACHADO -> DesenhosDoMapa.MACHADO
            MARTELO -> DesenhosDoMapa.MARTELO
            ARCO -> DesenhosDoMapa.ARCO
            BESTA -> DesenhosDoMapa.BESTA
            ADAGAS -> DesenhosDoMapa.ADAGAS
            CAJADO -> DesenhosDoMapa.CAJADO
            CETRO -> DesenhosDoMapa.CETRO
            GRIMORIO -> DesenhosDoMapa.GRIMORIO
        }
}

/**
 * As armas: o forcado do começo e 7 de cada tipo, do tier 1 ao 8. Como nas armaduras, o desenho não
 * muda com o tier, só a cor da gema; o forcado não tem gema nem tier.
 */
enum class Arma(val nome: String, val tipo: TipoDeArma) {
    FORCADO("Forcado", TipoDeArma.LANCA),
    ESPADA_DA_VANGUARDA("Espada da vanguarda", TipoDeArma.ESPADA),
    ESPADA_LONGA("Espada longa", TipoDeArma.ESPADA),
    SABRE_CRESCENTE("Sabre crescente", TipoDeArma.ESPADA),
    FLAMBERGA_SOLAR("Flamberga solar", TipoDeArma.ESPADA),
    PRESA_DE_DRAGAO("Presa de dragão", TipoDeArma.ESPADA),
    RAPIEIRA_DO_CORSARIO("Rapieira do corsário", TipoDeArma.ESPADA),
    LAMINA_DE_OBSIDIANA("Lâmina de obsidiana", TipoDeArma.ESPADA),
    LANCA_DE_JAVALI("Lança de javali", TipoDeArma.LANCA),
    LANCA_DE_GUERRA("Lança de guerra", TipoDeArma.LANCA),
    GLAIVE_LUNAR("Glaive lunar", TipoDeArma.LANCA),
    LANCA_DOS_RAIOS("Lança dos raios", TipoDeArma.LANCA),
    LANCA_DRAGAO("Lança-dragão", TipoDeArma.LANCA),
    TRIDENTE_DAS_MARES("Tridente das marés", TipoDeArma.LANCA),
    ALABARDA("Alabarda", TipoDeArma.LANCA),
    MACHADO_BARBADO("Machado barbado", TipoDeArma.MACHADO),
    MACHADO_DE_BATALHA("Machado de batalha", TipoDeArma.MACHADO),
    MACHADO_DAS_DUAS_LUAS("Machado das duas luas", TipoDeArma.MACHADO),
    MACHADO_DO_SOL("Machado do sol", TipoDeArma.MACHADO),
    MACHADO_SERRILHADO("Machado serrilhado", TipoDeArma.MACHADO),
    MACHADO_DE_OBSIDIANA("Machado de obsidiana", TipoDeArma.MACHADO),
    MACHADO_DO_BOSQUE("Machado do bosque", TipoDeArma.MACHADO),
    MACA_E_BROQUEL("Maça e broquel", TipoDeArma.MARTELO),
    MARTELO_E_ESCUDO_PIPA("Martelo e escudo pipa", TipoDeArma.MARTELO),
    MARTELO_E_PAVES_LUNAR("Martelo e pavês lunar", TipoDeArma.MARTELO),
    MALHO_E_ESCUDO_DO_SOL("Malho e escudo do sol", TipoDeArma.MARTELO),
    MARTELO_E_ESCUDO_DE_ESCAMAS("Martelo e escudo de escamas", TipoDeArma.MARTELO),
    MALHO_E_ESCUDO_DE_OBSIDIANA("Malho e escudo de obsidiana", TipoDeArma.MARTELO),
    MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA("Martelo de raiz e escudo de casca", TipoDeArma.MARTELO),
    ARCO_DE_CACA("Arco de caça", TipoDeArma.ARCO),
    ARCO_RECURVO("Arco recurvo", TipoDeArma.ARCO),
    ARCO_CRESCENTE("Arco crescente", TipoDeArma.ARCO),
    ARCO_DOS_RAIOS("Arco dos raios", TipoDeArma.ARCO),
    ARCO_DE_OSSO_DE_DRAGAO("Arco de osso de dragão", TipoDeArma.ARCO),
    ARCO_ELFICO("Arco élfico", TipoDeArma.ARCO),
    ARCO_DE_CHIFRE("Arco de chifre", TipoDeArma.ARCO),
    BESTA_LEVE("Besta leve", TipoDeArma.BESTA),
    BESTA_DE_CACA("Besta de caça", TipoDeArma.BESTA),
    BESTA_DE_REPETICAO("Besta de repetição", TipoDeArma.BESTA),
    BESTA_PESADA_DO_SOL("Besta pesada do sol", TipoDeArma.BESTA),
    BESTA_MANDIBULA("Besta mandíbula", TipoDeArma.BESTA),
    BESTA_DE_MAO_DO_CORSARIO("Besta de mão do corsário", TipoDeArma.BESTA),
    BESTA_ARPAO("Besta-arpão", TipoDeArma.BESTA),
    PUNHAL_E_FACAS("Punhal e facas", TipoDeArma.ADAGAS),
    ADAGAS_GEMEAS("Adagas gêmeas", TipoDeArma.ADAGAS),
    KRIS_LUNARES("Kris lunares", TipoDeArma.ADAGAS),
    ADAGAS_DO_SOL("Adagas do sol", TipoDeArma.ADAGAS),
    GARRAS_DE_DRAGAO("Garras de dragão", TipoDeArma.ADAGAS),
    PUNHAIS_DE_OBSIDIANA("Punhais de obsidiana", TipoDeArma.ADAGAS),
    JAMBIYAS_DO_DESERTO("Jambiyas do deserto", TipoDeArma.ADAGAS),
    CAJADO_DE_GALHO_VIVO("Cajado de galho vivo", TipoDeArma.CAJADO),
    CAJADO_DOS_ELEMENTOS("Cajado dos elementos", TipoDeArma.CAJADO),
    CAJADO_DA_LUA("Cajado da lua", TipoDeArma.CAJADO),
    CAJADO_DO_SOL("Cajado do sol", TipoDeArma.CAJADO),
    CAJADO_DO_DRAGAO("Cajado do dragão", TipoDeArma.CAJADO),
    CAJADO_DE_CORAL("Cajado de coral", TipoDeArma.CAJADO),
    CAJADO_DE_BRASA("Cajado de brasa", TipoDeArma.CAJADO),
    BORDAO_DO_PEREGRINO("Bordão do peregrino", TipoDeArma.CETRO),
    CETRO_DO_SOL_NASCENTE("Cetro do sol nascente", TipoDeArma.CETRO),
    CETRO_DA_PEROLA("Cetro da pérola", TipoDeArma.CETRO),
    CETRO_DA_ESTRELA("Cetro da estrela", TipoDeArma.CETRO),
    CETRO_DAS_ASAS("Cetro das asas", TipoDeArma.CETRO),
    LANTERNA_SAGRADA("Lanterna sagrada", TipoDeArma.CETRO),
    CETRO_DO_LOTUS("Cetro do lótus", TipoDeArma.CETRO),
    LIVRO_DE_FIVELAS("Livro de fivelas", TipoDeArma.GRIMORIO),
    GRIMORIO_DO_OLHO("Grimório do olho", TipoDeArma.GRIMORIO),
    GRIMORIO_ACORRENTADO("Grimório acorrentado", TipoDeArma.GRIMORIO),
    GRIMORIO_DO_ECLIPSE("Grimório do eclipse", TipoDeArma.GRIMORIO),
    GRIMORIO_DE_ESCAMAS("Grimório de escamas", TipoDeArma.GRIMORIO),
    GRIMORIO_DO_CORVO("Grimório do corvo", TipoDeArma.GRIMORIO),
    GRIMORIO_DE_RAIZES("Grimório de raízes", TipoDeArma.GRIMORIO),
    ;

    /** O forcado é a arma do camponês: não tem tier nem gema. */
    val temTier: Boolean get() = this != FORCADO

    internal val peca: Peca
        get() = when (this) {
            FORCADO -> DesenhosDasArmas.FORCADO
            ESPADA_DA_VANGUARDA -> DesenhosDasArmas.ESPADA_DA_VANGUARDA
            ESPADA_LONGA -> DesenhosDasArmas.ESPADA_LONGA
            SABRE_CRESCENTE -> DesenhosDasArmas.SABRE_CRESCENTE
            FLAMBERGA_SOLAR -> DesenhosDasArmas.FLAMBERGA_SOLAR
            PRESA_DE_DRAGAO -> DesenhosDasArmas.PRESA_DE_DRAGAO
            RAPIEIRA_DO_CORSARIO -> DesenhosDasArmas.RAPIEIRA_DO_CORSARIO
            LAMINA_DE_OBSIDIANA -> DesenhosDasArmas.LAMINA_DE_OBSIDIANA
            LANCA_DE_JAVALI -> DesenhosDasArmas.LANCA_DE_JAVALI
            LANCA_DE_GUERRA -> DesenhosDasArmas.LANCA_DE_GUERRA
            GLAIVE_LUNAR -> DesenhosDasArmas.GLAIVE_LUNAR
            LANCA_DOS_RAIOS -> DesenhosDasArmas.LANCA_DOS_RAIOS
            LANCA_DRAGAO -> DesenhosDasArmas.LANCA_DRAGAO
            TRIDENTE_DAS_MARES -> DesenhosDasArmas.TRIDENTE_DAS_MARES
            ALABARDA -> DesenhosDasArmas.ALABARDA
            MACHADO_BARBADO -> DesenhosDasArmas.MACHADO_BARBADO
            MACHADO_DE_BATALHA -> DesenhosDasArmas.MACHADO_DE_BATALHA
            MACHADO_DAS_DUAS_LUAS -> DesenhosDasArmas.MACHADO_DAS_DUAS_LUAS
            MACHADO_DO_SOL -> DesenhosDasArmas.MACHADO_DO_SOL
            MACHADO_SERRILHADO -> DesenhosDasArmas.MACHADO_SERRILHADO
            MACHADO_DE_OBSIDIANA -> DesenhosDasArmas.MACHADO_DE_OBSIDIANA
            MACHADO_DO_BOSQUE -> DesenhosDasArmas.MACHADO_DO_BOSQUE
            MACA_E_BROQUEL -> DesenhosDasArmas.MACA_E_BROQUEL
            MARTELO_E_ESCUDO_PIPA -> DesenhosDasArmas.MARTELO_E_ESCUDO_PIPA
            MARTELO_E_PAVES_LUNAR -> DesenhosDasArmas.MARTELO_E_PAVES_LUNAR
            MALHO_E_ESCUDO_DO_SOL -> DesenhosDasArmas.MALHO_E_ESCUDO_DO_SOL
            MARTELO_E_ESCUDO_DE_ESCAMAS -> DesenhosDasArmas.MARTELO_E_ESCUDO_DE_ESCAMAS
            MALHO_E_ESCUDO_DE_OBSIDIANA -> DesenhosDasArmas.MALHO_E_ESCUDO_DE_OBSIDIANA
            MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> DesenhosDasArmas.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA
            ARCO_DE_CACA -> DesenhosDasArmas.ARCO_DE_CACA
            ARCO_RECURVO -> DesenhosDasArmas.ARCO_RECURVO
            ARCO_CRESCENTE -> DesenhosDasArmas.ARCO_CRESCENTE
            ARCO_DOS_RAIOS -> DesenhosDasArmas.ARCO_DOS_RAIOS
            ARCO_DE_OSSO_DE_DRAGAO -> DesenhosDasArmas.ARCO_DE_OSSO_DE_DRAGAO
            ARCO_ELFICO -> DesenhosDasArmas.ARCO_ELFICO
            ARCO_DE_CHIFRE -> DesenhosDasArmas.ARCO_DE_CHIFRE
            BESTA_LEVE -> DesenhosDasArmas.BESTA_LEVE
            BESTA_DE_CACA -> DesenhosDasArmas.BESTA_DE_CACA
            BESTA_DE_REPETICAO -> DesenhosDasArmas.BESTA_DE_REPETICAO
            BESTA_PESADA_DO_SOL -> DesenhosDasArmas.BESTA_PESADA_DO_SOL
            BESTA_MANDIBULA -> DesenhosDasArmas.BESTA_MANDIBULA
            BESTA_DE_MAO_DO_CORSARIO -> DesenhosDasArmas.BESTA_DE_MAO_DO_CORSARIO
            BESTA_ARPAO -> DesenhosDasArmas.BESTA_ARPAO
            PUNHAL_E_FACAS -> DesenhosDasArmas.PUNHAL_E_FACAS
            ADAGAS_GEMEAS -> DesenhosDasArmas.ADAGAS_GEMEAS
            KRIS_LUNARES -> DesenhosDasArmas.KRIS_LUNARES
            ADAGAS_DO_SOL -> DesenhosDasArmas.ADAGAS_DO_SOL
            GARRAS_DE_DRAGAO -> DesenhosDasArmas.GARRAS_DE_DRAGAO
            PUNHAIS_DE_OBSIDIANA -> DesenhosDasArmas.PUNHAIS_DE_OBSIDIANA
            JAMBIYAS_DO_DESERTO -> DesenhosDasArmas.JAMBIYAS_DO_DESERTO
            CAJADO_DE_GALHO_VIVO -> DesenhosDasArmas.CAJADO_DE_GALHO_VIVO
            CAJADO_DOS_ELEMENTOS -> DesenhosDasArmas.CAJADO_DOS_ELEMENTOS
            CAJADO_DA_LUA -> DesenhosDasArmas.CAJADO_DA_LUA
            CAJADO_DO_SOL -> DesenhosDasArmas.CAJADO_DO_SOL
            CAJADO_DO_DRAGAO -> DesenhosDasArmas.CAJADO_DO_DRAGAO
            CAJADO_DE_CORAL -> DesenhosDasArmas.CAJADO_DE_CORAL
            CAJADO_DE_BRASA -> DesenhosDasArmas.CAJADO_DE_BRASA
            BORDAO_DO_PEREGRINO -> DesenhosDasArmas.BORDAO_DO_PEREGRINO
            CETRO_DO_SOL_NASCENTE -> DesenhosDasArmas.CETRO_DO_SOL_NASCENTE
            CETRO_DA_PEROLA -> DesenhosDasArmas.CETRO_DA_PEROLA
            CETRO_DA_ESTRELA -> DesenhosDasArmas.CETRO_DA_ESTRELA
            CETRO_DAS_ASAS -> DesenhosDasArmas.CETRO_DAS_ASAS
            LANTERNA_SAGRADA -> DesenhosDasArmas.LANTERNA_SAGRADA
            CETRO_DO_LOTUS -> DesenhosDasArmas.CETRO_DO_LOTUS
            LIVRO_DE_FIVELAS -> DesenhosDasArmas.LIVRO_DE_FIVELAS
            GRIMORIO_DO_OLHO -> DesenhosDasArmas.GRIMORIO_DO_OLHO
            GRIMORIO_ACORRENTADO -> DesenhosDasArmas.GRIMORIO_ACORRENTADO
            GRIMORIO_DO_ECLIPSE -> DesenhosDasArmas.GRIMORIO_DO_ECLIPSE
            GRIMORIO_DE_ESCAMAS -> DesenhosDasArmas.GRIMORIO_DE_ESCAMAS
            GRIMORIO_DO_CORVO -> DesenhosDasArmas.GRIMORIO_DO_CORVO
            GRIMORIO_DE_RAIZES -> DesenhosDasArmas.GRIMORIO_DE_RAIZES
        }
}
