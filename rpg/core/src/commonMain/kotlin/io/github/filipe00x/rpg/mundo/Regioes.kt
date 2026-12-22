package io.github.filipe00x.rpg.mundo

/**
 * As etapas da jornada, na ordem: as 10 regiões comuns e as três áreas do fim (o Castelo do Eclipse, o Reino
 * dos Mortos e o Altar dos Céus), com a faixa de nível, a cidade e o chefe de cada uma. O chefe é a missão
 * principal da região: o nível do herói para no [teto] da região até ele cair (veja
 * [io.github.filipe00x.rpg.jogo.Progressao.teto]). Os chefes são os da história (docs/HISTORIA.md); os nomes
 * das cidades, menos a Vila Aurora, são sugestões.
 *
 * As áreas do fim não têm cidade nem loja: a [cidade] delas é só o lugar onde o herói descansa, ao lado de uma
 * fogueira (veja [temCidade]).
 */
enum class Regiao(val numero: Int, val nome: String, val niveis: IntRange, val cidade: String, val chefe: String) {
    VALE_DO_TRIGO(1, "Vale do Trigo", 1..30, "Vila Aurora", "Fagulho, o Diabrete-Mor"),
    BOSQUE_DOS_SUSSURROS(2, "Bosque dos Sussurros", 30..75, "Aldeia do Musgo", "a Tecelã de Sombras"),
    ESTRADA_REAL(3, "Estrada Real", 75..135, "Valcoroa", "o Barão de Ferrugem"),
    LAGOS_DE_NEVOA(4, "Lagos de Névoa", 135..200, "Brumal", "a Bruxa do Brejo"),
    MONTES_DE_FERRO(5, "Montes de Ferro", 200..270, "Forja Funda", "Rachapedra, o ogro demoníaco"),
    COSTA_DAS_GAIVOTAS(6, "Costa das Gaivotas", 270..355, "Porto Gaivota", "o Capitão Lodo"),
    DESERTO_DE_AMBAR(7, "Deserto de Âmbar", 355..440, "Oásis Dourado", "o Rei Escaravelho"),
    TUNDRA_DE_CRISTAL(8, "Tundra de Cristal", 440..535, "Vila Geada", "o Uivo Branco"),
    RUINAS_DE_AELORIA(9, "Ruínas de Aeloria", 535..635, "Refúgio de Aeloria", "o Bibliotecário Oco"),
    TERRAS_DE_CINZA(10, "Terras de Cinza", 635..745, "Forte da Cinza", "a Fornalha Viva"),
    CASTELO_DO_ECLIPSE(11, "Castelo do Eclipse", 745..825, "Acampamento do Abismo", "Diabolus"),
    REINO_DOS_MORTOS(12, "Reino dos Mortos", 825..910, "Margem do Rio", "o Rei que Você Seria"),
    ALTAR_DOS_CEUS(13, "Altar dos Céus", 910..1000, "Alto da Escada", "Paimon"),
    ;

    /** O nível mais alto da região: o herói para nele até vencer o [chefe]. */
    val teto: Int get() = niveis.last

    /** O marco que a vitória sobre o [chefe] deixa na partida. */
    val marcoDoChefe: String get() = "chefe." + name.lowercase()

    /** O marco de quem já pisou na região: a cidade dela entra na lista de viagens. */
    val marcoDaChegada: String get() = "chegada." + name.lowercase()

    /** "Nível 1 a 10", para o canto do mapa. */
    val faixa: String get() = "Nível ${niveis.first} a ${niveis.last}"

    /** A região seguinte na jornada (a última não tem). */
    val seguinte: Regiao? get() = entries.getOrNull(ordinal + 1)

    /** O nome do [chefe] em letras grandes, sem o artigo, e o título dele, se houver: "FAGULHO" e "o Diabrete-Mor". */
    val nomeDoChefe: Pair<String, String>
        get() {
            val nome = chefe.substringBefore(',').removePrefix("o ").removePrefix("a ").uppercase()
            return nome to chefe.substringAfter(',', "").trim()
        }

    /** A frase da *Crônica dos Selos*, do Frei Lourenço, que abre o capítulo da região. */
    val frase: String
        get() = when (this) {
            VALE_DO_TRIGO -> "Toda guerra começa longe de um trigal."
            BOSQUE_DOS_SUSSURROS -> "A mata ouve. E conta para alguém."
            ESTRADA_REAL -> "Estrada reta é estrada de exército."
            LAGOS_DE_NEVOA -> "A água guarda o que a terra esquece."
            MONTES_DE_FERRO -> "O ferro lembra de cada mão."
            COSTA_DAS_GAIVOTAS -> "O farol não chama. Ele avisa."
            DESERTO_DE_AMBAR -> "Nenhum ouro mata a sede."
            TUNDRA_DE_CRISTAL -> "O gelo não mente. Só demora."
            RUINAS_DE_AELORIA -> "Uma palavra trocada derruba um reino."
            TERRAS_DE_CINZA -> "Quem ergue o muro cai com ele."
            CASTELO_DO_ECLIPSE -> "Doze trancas. Quem ficou do lado de dentro?"
            REINO_DOS_MORTOS -> "Os mortos não mentem. Não precisam."
            ALTAR_DOS_CEUS -> "Ninguém voltou de lá para contar."
        }

    /** Se a região tem cidade, com loja e estalagem. As áreas do fim têm só uma fogueira. */
    val temCidade: Boolean get() = numero <= 10

    companion object {
        /** As 10 regiões com cidade. */
        val COM_CIDADE: List<Regiao> get() = entries.filter { it.temCidade }
    }
}
