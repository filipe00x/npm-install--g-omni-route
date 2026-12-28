package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Simbolo
import io.github.filipe00x.rpg.arte.Simbolo.*
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.EspacoDeHabilidade
import io.github.filipe00x.rpg.combate.Habilidade
import io.github.filipe00x.rpg.combate.HabilidadeDaArma
import io.github.filipe00x.rpg.combate.HabilidadeDaClasse
import io.github.filipe00x.rpg.combate.HabilidadeDeLuta
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Ult
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * O ícone de cada habilidade e de cada ult, nos botões e nas listas: um [Simbolo] do que ela faz, com as cores do elemento
 * dela (as físicas usam as da arma ou as da classe). Trocar de arma troca os três botões da luta. As habilidades sem símbolo
 * (as da bênção dos dragões) usam o desenho do espaço: um corte para as simples, uma explosão dourada para as fortes.
 */
object IconesDasHabilidades {
    private val SIMBOLOS: Map<String, Simbolo> by lazy {
        mapOf(
            // Espadachim.
            "Corte em Cruz" to CRUZADO, "Avanço da Vanguarda" to ESCUDO_AVANCA, "Talho Largo" to CORTE,
            "Onda de Aço" to ONDA_DE_CORTE, "Crescente" to ONDA_DE_CORTE, "Passo do Luar" to SUMICO,
            "Raio da Manhã" to RAIOS_DE_LUZ, "Espada do Meio-Dia" to ESPADA_QUE_CAI, "Dentada" to MORDIDA,
            "Boca do Dragão" to DRAGAO, "Três Estocadas" to TRES_ESTOCADAS, "Finta do Corsário" to RECUO, "Corte em Brasa" to CORTE,
            "Fio de Magma" to FENDA, "Corte Duplo" to DOIS_CORTES, "Investida" to AVANCO, "Talho" to CORTE, "Guarda Alta" to GUARDA,
            "Corte Giratório" to GIRO, "Golpe Preciso" to CRUZADO, "Riposta" to GUARDA, "Corte do Horizonte" to GIRO,
            "Lua Cheia" to LUA, "Coluna Solar" to SOL, "Mordida do Dragão" to GARRA, "Dança das Lâminas" to DOIS_CORTES,
            "Corte Vulcânico" to ERUPCAO,
            // Lanceiro.
            "Garfada" to FORCADO, "Monte de Feno" to FARDO, "Chifrada" to ESTOCADA, "Bote do Caçador" to AVANCO,
            "Fileira" to ESTOCADA, "Chuva de Lanças" to CHUVA, "Meia-Volta" to GIRO, "Disco da Lua" to DISCO, "Faísca" to RAIO,
            "Para-Raios" to PARA_RAIOS, "Língua de Fogo" to SOPRO, "Cauda do Dragão" to CAUDA, "Três Jatos" to TRES_ESTOCADAS,
            "Poça Viva" to POCA, "Gancho" to GANCHO, "Telhado Abaixo" to SALTO, "Estocada" to ESTOCADA, "Salto" to SALTO,
            "Perfurar Fileira" to TRES_ESTOCADAS, "Muralha de Lanças" to MURALHA, "Quebra-Guarda" to ESCUDO_BATE,
            "Varredura" to GIRO, "Revirar o Feno" to GIRO, "Carga do Javali" to ESCUDO_AVANCA, "Lança Celeste" to JATO,
            "Roda da Lua" to LUA, "Lança do Trovão" to NUVEM, "Mergulho do Dragão" to DRAGAO, "Maremoto" to ONDA,
            "Ceifa Tripla" to GARRA,
            // Guerreiro.
            "Puxão de Lenha" to GANCHO, "Racha-Tora" to TORA, "Golpe Cruzado" to CRUZADO, "Turbilhão" to GIRO, "Lua Nova" to LUA,
            "Eclipse de Aço" to ECLIPSE, "Alvorecer" to NASCENTE, "Disco Solar" to DISCO, "Serra" to SERRA, "Rasga-Couro" to GARRA,
            "Lasca de Vulcão" to BOLA, "Chão em Brasa" to CHAO_EM_BRASA, "Poda" to FOLHA, "Toco Espinhoso" to ESPINHO,
            "Golpe Brutal" to PANCADA, "Racha-Crânio" to SALTO, "Sede de Sangue" to GARRA, "Rodopio" to GIRO,
            "Corte Baixo" to CORTE, "Grito de Guerra" to GRITO, "Golpe do Lenhador" to MACHADO, "Fúria Imortal" to CAVEIRA,
            "Duas Luas" to TRES_LUAS, "Fúria do Sol" to SOL, "Retalhar" to DOIS_CORTES, "Fenda de Magma" to FENDA,
            "Ira do Bosque" to RAIZ,
            // Guardião.
            "Broquelada" to ESCUDO_BATE, "Maça Rodopiante" to GIRO, "Bate-Estaca" to PANCADA, "Parede de Aço" to ESCUDO,
            "Reflexo da Lua" to LUA, "Maré Cheia" to ONDA, "Toque do Gongo" to GONGO, "Carro do Sol" to SOL,
            "Escama Solta" to ESCAMA, "Rugido de Escamas" to GRITO, "Martelo em Brasa" to PANCADA, "Erupção" to ERUPCAO,
            "Raiz Viva" to RAIZ, "Broto da Vida" to BROTO, "Golpe de Escudo" to ESCUDO_BATE, "Carga de Escudo" to ESCUDO_AVANCA,
            "Martelada" to PANCADA, "Fortaleza" to FORTALEZA, "Eco do Escudo" to GONGO, "Terremoto" to FENDA,
            "Tempestade de Maça" to TUFAO, "Bastião" to FORTALEZA, "Muralha de Prata" to ESCUDO, "Sol Invicto" to NASCENTE,
            "Espelho de Escamas" to ESCUDO, "Queda Vulcânica" to COMETA, "Casca de Carvalho" to FOLHA,
            // Arqueiro.
            "Tiro no Pé" to FLECHA, "Revoada" to CHUVA, "Flecha Rasante" to FLECHA, "Salto e Tiro" to RECUO,
            "Flecha de Luar" to FLECHA, "Três Luas" to TRES_LUAS, "Flecha Elétrica" to FLECHA, "Nuvem Carregada" to NUVEM,
            "Flecha em Chamas" to FLECHA_ACESA, "Flecha-Dragão" to DRAGAO, "Flecha Guia" to RICOCHETE,
            "Círculo de Estrelas" to ESTRELAS, "Tiro de Topada" to FLECHA, "Toque de Debandada" to BERRANTE,
            "Tiro Certeiro" to FLECHA, "Salto para Trás" to RECUO, "Flecha Envenenada" to GOTA, "Chuva de Flechas" to CHUVA,
            "Tiro Triplo" to VIROTES, "Tiro Mirado" to ALVO, "Abate" to VIROTES, "Tiro Distante" to ALVO, "Leque de Luar" to LEQUE,
            "Flecha Trovejante" to RAIO, "Mira do Dragão" to ALVO, "Flecha Estelar" to ESTRELA, "Estouro da Manada" to FENDA,
            // Caçador.
            "Tiro Duplo" to DOIS_VIROTES, "Cambalhota" to RECUO, "Virote Farpado" to VIROTE, "Armadilha de Dentes" to ARMADILHA,
            "Rajada Curta" to VIROTES, "Varrer o Campo" to LEQUE, "Virote de Luz" to JATO, "Clarão" to CLARAO,
            "Mordida de Ferro" to VIROTE, "Três Bocas" to ARMADILHA, "Tiro à Queima-Roupa" to POLVORA, "Três Bombinhas" to BOMBA,
            "Fisgada" to GANCHO, "Rede de Pesca" to REDE, "Marca do Caçador" to ALVO, "Armadilha de Ferro" to ARMADILHA,
            "Virote Explosivo" to BOMBA, "Rolamento com Rede" to REDE, "Tiro na Fraqueza" to VIROTE, "Campo Minado" to MINA,
            "Tiro Relâmpago" to VIROTES, "Caçada Final" to ALVO, "Saraivada" to CHUVA, "Sol a Pino" to SOL, "Bocarra" to MORDIDA,
            "Barril Explosivo" to BARRIL, "Grande Pescaria" to ARPAO,
            // Assassino.
            "Faca Ligeira" to FACA, "Roda de Facas" to RODA_DE_FACAS, "Tesoura" to CRUZADO, "Passo Duplo" to SUMICO,
            "Ferroada" to ESTOCADA, "Névoa da Kris" to NEVOA, "Risco de Sol" to AVANCO, "Roda de Luz" to GIRO, "Arranhão" to GARRA,
            "Bote do Dragão" to SALTO, "Lasca Quente" to LASCA, "Rastro de Brasas" to CHAO_EM_BRASA, "Areia nos Olhos" to SOPRO,
            "Dança do Siroco" to SUMICO, "Golpe Furtivo" to FACA, "Passo Sombrio" to SUMICO, "Lâmina Venenosa" to GOTA,
            "Sombra" to SOMBRA, "Leque de Facas" to LEQUE, "Executar" to CAVEIRA, "Tempestade de Facas" to TUFAO,
            "Mil Cortes" to GARRA, "Picada Lunar" to GOTA, "Lâminas da Aurora" to NASCENTE, "Frenesi do Dragão" to DRAGAO,
            "Estouro de Obsidiana" to CLARAO, "Tempestade de Areia" to TUFAO,
            // Mago Elemental.
            "Espinho" to ESPINHO, "Roseira" to ROSA, "Três Centelhas" to TRES_BOLAS, "Prisma" to PRISMA, "Estilhaço Frio" to LASCA,
            "Granizo" to GRANIZO, "Sol Rolante" to SOL, "Anel de Fogo" to ANEL, "Cuspida" to BOLA, "Asa de Fogo" to ASA,
            "Bolha" to BOLHA, "Onda do Recife" to ONDA, "Fagulhas" to BOLA, "Três Cometas" to COMETAS, "Bola de Fogo" to BOLA,
            "Teleporte" to SUMICO, "Lança de Gelo" to LASCA, "Muralha de Fogo" to CHAO_EM_BRASA, "Corrente Elétrica" to RAIO,
            "Nevasca" to FLOCO, "Bosque de Espinhos" to RAIZ, "Tríade Elemental" to CIRCULO, "Inverno Eterno" to FLOCO,
            "Supernova" to CLARAO, "Labareda do Dragão" to DRAGAO, "Redemoinho" to POCA, "Meteoro" to COMETA,
            // Clérigo.
            "Batida de Luz" to PANCADA, "Pouso do Peregrino" to CIRCULO, "Primeiro Raio" to JATO, "Aurora" to NASCENTE,
            "Gota de Pérola" to GOTA, "Concha" to CONCHA, "Estrelinhas" to ESTRELA, "Constelação" to ESTRELAS,
            "Penas de Luz" to PENA, "Bater de Asas" to ASA, "Facho" to FACHO, "Luz que Não Apaga" to CIRCULO, "Pétalas" to Simbolo.PETALAS,
            "Lótus Aberta" to LOTUS, "Luz Sagrada" to CLARAO, "Cura" to CURA, "Prece" to CIRCULO, "Passo de Luz" to SUMICO,
            "Lança de Luz" to JATO, "Julgamento" to ESPADA_QUE_CAI, "Trilha de Luz" to ESTRELAS, "Raiar do Sol" to SOL,
            "Pérola Guardiã" to BOLHA, "Estrela Cadente" to COMETA, "Voo Sagrado" to CLARAO, "Farol Sagrado" to LANTERNA,
            "Milagre" to CURA,
            // Mago das Sombras.
            "Folha Cortante" to PAGINA, "Fivelada" to FIVELA, "Piscadela" to JATO, "Cem Olhos" to OLHOS, "Elo" to ELO,
            "Bola e Corrente" to BOLA_DE_FERRO, "Sombra Breve" to BOLA, "Lua Negra" to LUA, "Cuspe de Sombra" to BOLA,
            "Cauda de Sombra" to CAUDA, "Bicada" to CORVO, "Voo Rasante" to ASA, "Raiz Faminta" to RAIZ, "Muda Sombria" to PLANTA,
            "Toque Sombrio" to MAO, "Praga" to NEVOA, "Maldição da Fraqueza" to CAVEIRA, "Forma de Névoa" to SUMICO,
            "Seta Sombria" to BOLA, "Medo" to SOMBRA, "Página Proibida" to LIVRO, "Olhar Maldito" to OLHO,
            "Correntes Infernais" to GANCHO, "Abismo" to ECLIPSE, "Couraça Sombria" to ESCAMA, "Nuvem de Corvos" to CORVOS,
            "Jardim Sombrio" to ROSA,
        )
    }

    private val ARMA_DA_ULT: Map<String, Arma> by lazy { Arma.entries.associateBy { Habilidades.ultDa(it).nome } }
    private val CLASSE_DA_HABILIDADE: Map<String, TipoDeArma> by lazy {
        TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome to t } }.toMap()
    }

    /** A bota de asa do botão da esquiva e a couraça do botão da habilidade do peito. */
    val ESQUIVA: Sprite get() = Simbolo.BOTA.pintado(CoresDaUlt.LUA)
    val PEITO: Sprite get() = Simbolo.COURACA.pintado(CoresDaUlt.FISICO)

    /** As setas que sobem: o benefício que a arma dá sem apertar nada. */
    val BENEFICIO: Sprite get() = Simbolo.MELHORA.pintado(CoresDaUlt.NATUREZA)

    /** Os nomes das habilidades e das ults que têm símbolo próprio. */
    val comIconeProprio: Set<String> get() = SIMBOLOS.keys

    internal fun simboloDe(h: Habilidade): Simbolo? = SIMBOLOS[h.nome]

    fun de(h: Habilidade): Sprite = simboloDe(h)?.pintado(cores(h)) ?: when (h) {
        is HabilidadeDeLuta -> if (h.espaco == EspacoDeHabilidade.SIMPLES) Interface.HABILIDADE_SIMPLES else Interface.HABILIDADE_FORTE
        is Ult -> Interface.ULT
    }

    private fun cores(h: Habilidade): IntArray = when (h) {
        is HabilidadeDaArma -> CoresDaUlt.daUlt(h.arma, h.coreografia.elemento)
        is HabilidadeDaClasse -> h.coreografia.elemento.let { e ->
            CLASSE_DA_HABILIDADE[h.nome]?.takeIf { e == Elemento.FISICO }?.let { Lendas.da(it).cores } ?: CoresDaUlt.de(e)
        }
        is Ult -> ARMA_DA_ULT[h.nome]?.let { CoresDaUlt.daUlt(it, h.elemento) } ?: CoresDaUlt.de(h.elemento)
    }

    /** O ícone do tipo de arma, que é também o da classe. */
    fun daArma(t: TipoDeArma): Sprite = when (t) {
        TipoDeArma.ESPADA -> Interface.ESPADA
        TipoDeArma.LANCA -> Interface.LANCA
        TipoDeArma.MACHADO -> Interface.MACHADO
        TipoDeArma.MARTELO -> Interface.ESCUDO
        TipoDeArma.ARCO -> Interface.ARCO
        TipoDeArma.BESTA -> Interface.BESTA
        TipoDeArma.ADAGAS -> Interface.ADAGAS
        TipoDeArma.CAJADO -> Interface.CAJADO
        TipoDeArma.CETRO -> Interface.CETRO
        TipoDeArma.GRIMORIO -> Interface.GRIMORIO
    }
}
