package io.github.filipe00x.rpg.mundo

/**
 * As 10 regiões comuns, na ordem da jornada, com a faixa de nível e a cidade de cada uma. Os nomes
 * das regiões vêm do plano; os das cidades, menos a Vila Aurora, são sugestões.
 */
enum class Regiao(val numero: Int, val nome: String, val niveis: IntRange, val cidade: String) {
    VALE_DO_TRIGO(1, "Vale do Trigo", 1..4, "Vila Aurora"),
    BOSQUE_DOS_SUSSURROS(2, "Bosque dos Sussurros", 3..7, "Aldeia do Musgo"),
    ESTRADA_REAL(3, "Estrada Real", 6..10, "Valcoroa"),
    LAGOS_DE_NEVOA(4, "Lagos de Névoa", 9..13, "Brumal"),
    MONTES_DE_FERRO(5, "Montes de Ferro", 12..16, "Forja Funda"),
    COSTA_DAS_GAIVOTAS(6, "Costa das Gaivotas", 15..19, "Porto Gaivota"),
    DESERTO_DE_AMBAR(7, "Deserto de Âmbar", 18..23, "Oásis Dourado"),
    TUNDRA_DE_CRISTAL(8, "Tundra de Cristal", 22..27, "Vila Geada"),
    RUINAS_DE_AELORIA(9, "Ruínas de Aeloria", 26..31, "Refúgio de Aeloria"),
    TERRAS_DE_CINZA(10, "Terras de Cinza", 30..35, "Forte da Cinza"),
}
