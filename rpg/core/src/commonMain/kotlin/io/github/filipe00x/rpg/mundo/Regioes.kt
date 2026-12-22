package io.github.filipe00x.rpg.mundo

/**
 * As 10 regiões comuns, na ordem da jornada, com a faixa de nível, a cidade e o chefe de cada uma. O
 * chefe é a missão principal da região: o nível do herói para no [teto] da região até ele cair (veja
 * [io.github.filipe00x.rpg.jogo.Progressao.teto]). Os chefes são os da história (docs/HISTORIA.md); os
 * nomes das cidades, menos a Vila Aurora, são sugestões.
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
    ;

    /** O nível mais alto da região: o herói para nele até vencer o [chefe]. */
    val teto: Int get() = niveis.last

    /** O marco que a vitória sobre o [chefe] deixa na partida. */
    val marcoDoChefe: String get() = "chefe." + name.lowercase()

    /** "Nível 1 a 10", para o canto do mapa. */
    val faixa: String get() = "Nível ${niveis.first} a ${niveis.last}"

    /** A região seguinte na jornada (a última não tem). */
    val seguinte: Regiao? get() = entries.getOrNull(ordinal + 1)
}
