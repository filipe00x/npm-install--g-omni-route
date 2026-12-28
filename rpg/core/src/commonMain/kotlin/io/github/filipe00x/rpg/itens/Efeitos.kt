package io.github.filipe00x.rpg.itens

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto

/**
 * A habilidade que a peça de peito dá: ela ganha um botão próprio na luta, ao lado das 3 da
 * classe. Não gasta magia, só tem recarga, em segundos.
 */
class Ativa(val nome: String, val descricao: String, val recarga: Int)

/** Um efeito que vale sozinho enquanto a peça estiver vestida (ou a arma, na mão). */
class Passiva(val nome: String, val descricao: String)

/** O que cada conjunto faz: a habilidade do peito e as passivas da cabeça, dos pés e da capa. */
class EfeitosDoConjunto(val peito: Ativa, val cabeca: Passiva, val pes: Passiva, val capa: Passiva) {
    fun passiva(espaco: Espaco): Passiva? = when (espaco) {
        Espaco.CABECA -> cabeca
        Espaco.PES -> pes
        Espaco.CAPA -> capa
        else -> null
    }
}

/**
 * As habilidades do equipamento. As peças de uma mesma linha e tier têm os mesmos atributos (veja
 * [Forca]); o que faz cada uma valer a pena é o efeito dela. Os efeitos não mudam com o tier.
 */
object Efeitos {

    fun doConjunto(c: Conjunto): EfeitosDoConjunto = CONJUNTOS.getValue(c)

    /** O benefício da arma. O forcado não tem. */
    fun daArma(a: Arma): Passiva? = ARMAS[a]

    private fun ativa(nome: String, recarga: Int, descricao: String) = Ativa(nome, descricao, recarga)
    private fun p(nome: String, descricao: String) = Passiva(nome, descricao)

    private val CONJUNTOS: Map<Conjunto, EfeitosDoConjunto> by lazy { Conjunto.entries.associateWith { efeitos(it) } }

    private fun efeitos(c: Conjunto): EfeitosDoConjunto = when (c) {
        // ---- Placas -------------------------------------------------------------------------
        Conjunto.VANGUARDA -> EfeitosDoConjunto(
            ativa("Carga da Vanguarda", 16, "Avança em linha reta, empurra quem estiver no caminho e causa 100% em cada um."),
            p("Linha de Frente", "Com 3 ou mais inimigos perto, recebe 10% menos dano."),
            p("Passo Firme", "Não pode ser empurrado."),
            p("Estandarte", "+10% de ataque e de poder mágico nos primeiros 10 s de cada luta."),
        )
        Conjunto.CAVALEIRO -> EfeitosDoConjunto(
            ativa("Escudo de Honra", 20, "Um escudo absorve dano igual a 20% da vida máxima por 6 s. O que sobrar vira vida."),
            p("Coragem", "Os atordoamentos duram metade do tempo."),
            p("Postura de Aço", "Por 2 s depois de esquivar, recebe 20% menos dano."),
            p("Última Defesa", "Uma vez por luta, ao ficar com menos de 30% da vida, ganha um escudo de 20% da vida máxima."),
        )
        Conjunto.LUNAR -> EfeitosDoConjunto(
            ativa("Reflexo da Lua", 18, "Por 3 s, devolve os projéteis e as magias que acertariam o herói."),
            p("Prata Lunar", "+15% de dano contra demônios e mortos-vivos."),
            p("Rastro de Luar", "A esquiva deixa um rastro de luar que causa lentidão nos inimigos."),
            p("Véu da Noite", "Os projéteis causam 20% menos dano."),
        )
        Conjunto.SOLAR -> EfeitosDoConjunto(
            ativa("Clarão Solar", 22, "150% de Luz em volta e recupera 15% da vida. Demônios ficam atordoados por 1,5 s."),
            p("Coroa do Sol", "Os golpes têm 10% de chance de causar mais 50% de dano de Luz."),
            p("Passo Radiante", "Escapar de um golpe com a esquiva recupera 3% da vida."),
            p("Alvorecer", "Uma vez por luta, ao cair, o herói volta com 15% da vida."),
        )
        Conjunto.DRAGONARIO -> EfeitosDoConjunto(
            ativa("Rugido do Dragão", 24, "Os inimigos em volta fogem de medo por 2 s e causam 20% menos dano por 6 s."),
            p("Olhar do Dragão", "+20% de dano contra inimigos com medo ou atordoados."),
            p("Garras", "A esquiva rasga os inimigos por onde passa, com 60% de dano."),
            p("Asas Rasgadas", "A esquiva tem 1 carga a mais: dá para usar seis vezes seguidas."),
        )
        Conjunto.BOSQUE -> EfeitosDoConjunto(
            ativa("Raízes do Bosque", 22, "Raízes prendem os inimigos em volta por 2 s, e o herói recupera 3% da vida por segundo enquanto isso."),
            p("Galhada", "Quem acerta o herói de perto recebe de volta 15% do dano."),
            p("Enraizado", "Parado por 1 s, recupera 2% da vida por segundo."),
            p("Folhas Caídas", "Ao ser atingido, tem 10% de chance de recuperar 5% da vida."),
        )
        Conjunto.OBSIDIANA -> EfeitosDoConjunto(
            ativa("Erupção", 20, "O chão em volta vira lava por 4 s: 50% de fogo por segundo e queimadura em quem pisar."),
            p("Chifres de Obsidiana", "Imune a queimadura."),
            p("Brasas", "A esquiva deixa brasas no chão: 30% de fogo por segundo, por 2 s."),
            p("Coração de Magma", "Quem acerta o herói de perto tem 20% de chance de se queimar."),
        )

        // ---- Couro --------------------------------------------------------------------------
        Conjunto.BATEDOR -> EfeitosDoConjunto(
            ativa("Corrida do Batedor", 15, "+50% de velocidade por 4 s, e a esquiva fica pronta na hora."),
            p("Olhos de Falcão", "+8% de chance de crítico."),
            p("Pés Ligeiros", "+8% de velocidade, e o herói anda 20% mais rápido no mapa."),
            p("Franjas ao Vento", "Depois de esquivar, +20% de velocidade por 2 s."),
        )
        Conjunto.RASTREADOR -> EfeitosDoConjunto(
            ativa("Camuflagem", 18, "Parado, some por até 5 s e os monstros perdem o alvo. O primeiro golpe ao sair é crítico."),
            p("Faro", "+15% de dano contra inimigos com menos da metade da vida."),
            p("Passos Silenciosos", "O primeiro golpe de cada luta é sempre crítico."),
            p("Paciência", "A cada 5 s sem ser atingido, o próximo golpe causa 30% a mais."),
        )
        Conjunto.LOBO -> EfeitosDoConjunto(
            ativa("Uivo da Matilha", 25, "Chama um lobo sombrio que luta junto por 10 s. Cada mordida causa 60% e sangramento."),
            p("Instinto", "+10% de esquiva com menos da metade da vida."),
            p("Caça em Matilha", "+5% de velocidade para cada inimigo perto, até +15%."),
            p("Presas", "15% de chance de causar sangramento a cada golpe."),
        )
        Conjunto.SERPE -> EfeitosDoConjunto(
            ativa("Bote da Serpe", 15, "Dá um bote até o alvo, causa 150% e veneno forte por 6 s, e volta para onde estava."),
            p("Crista Venenosa", "Inimigos envenenados recebem 15% a mais de dano."),
            p("Salto da Serpe", "A esquiva vai 50% mais longe."),
            p("Membrana", "Recebe 15% menos dano de magias."),
        )
        Conjunto.CACADOR -> EfeitosDoConjunto(
            ativa("Arpão do Caçador", 16, "Uma corrente puxa o alvo até o herói (ou o herói até um chefe): 120% e lentidão por 3 s."),
            p("Matador de Feras", "+20% de dano contra chefes."),
            p("Pés no Chão", "Imune a lentidão."),
            p("Couro de Dragão", "Os golpes fortes, os que têm aviso vermelho, causam 15% menos dano."),
        )
        Conjunto.CORSARIO -> EfeitosDoConjunto(
            ativa("Bomba de Pólvora", 18, "Joga uma bomba que explode em 1 s: 180% de fogo em área e atordoa por 1 s."),
            p("Sorte do Corsário", "Os inimigos deixam 20% a mais de ouro."),
            p("Pernas do Mar", "A esquiva recarrega 30% mais rápido."),
            p("Pilhagem", "Derrotar um inimigo recupera 4% da vida e 4% da magia."),
        )
        Conjunto.NOMADE -> EfeitosDoConjunto(
            ativa("Miragem", 20, "Rola para trás e deixa uma miragem que atrai os inimigos por 3 s. Depois ela explode em areia: 100% e lentidão."),
            p("Calor do Deserto", "Recebe 20% menos dano de fogo."),
            p("Rastro de Areia", "Depois de esquivar, some por 1 s, e os monstros perdem o alvo."),
            p("Sombra das Dunas", "Recebe 10% menos dano enquanto anda."),
        )

        // ---- Tecido -------------------------------------------------------------------------
        Conjunto.ALQUIMISTA -> EfeitosDoConjunto(
            ativa("Frasco de Ácido", 16, "Joga um frasco: 120% em área, e o ácido tira 30% da defesa e da resistência por 6 s."),
            p("Óculos de Precisão", "Os efeitos negativos que o herói causa duram 30% a mais."),
            p("Bolso na Bota", "As poções recarregam 30% mais rápido."),
            p("Reação em Cadeia", "Os efeitos negativos que o herói causa têm 20% de chance de pular para outro inimigo perto."),
        )
        Conjunto.VIAJANTE -> EfeitosDoConjunto(
            ativa("Salto Arcano", 12, "Some e aparece no ponto escolhido, deixando uma explosão de 100% de dano mágico onde estava."),
            p("Foco Arcano", "As habilidades gastam 15% menos magia."),
            p("Passo Arcano", "A esquiva vira um teleporte curto, que atravessa os inimigos."),
            p("Escudo Arcano", "No começo de cada luta, ganha um escudo de 10% da vida máxima."),
        )
        Conjunto.SABIO -> EfeitosDoConjunto(
            ativa("Runa do Saber", 28, "Uma runa no chão por 6 s: dentro dela, as habilidades recarregam 2 vezes mais rápido e a magia volta 3% por segundo."),
            p("Sabedoria", "+15% de experiência."),
            p("Passos Contados", "Escapar de um golpe com a esquiva tira 1 s da recarga das habilidades."),
            p("Runas de Proteção", "A cada 8 s, tira um efeito negativo do herói."),
        )
        Conjunto.ORACULO -> EfeitosDoConjunto(
            ativa("Destino Desviado", 22, "Nos 8 s seguintes, os 2 próximos golpes que acertariam o herói erram."),
            p("Presságio", "Os avisos vermelhos aparecem 0,3 s mais cedo."),
            p("Leveza", "A esquiva deixa o herói intocável por 0,3 s a mais."),
            p("Graça Celeste", "As curas recebidas são 20% mais fortes."),
        )
        Conjunto.ARQUIMAGO -> EfeitosDoConjunto(
            ativa("Chuva de Estrelas", 20, "Por 3 s, caem 6 estrelas em volta do alvo, cada uma com 70% de dano mágico."),
            p("Alinhamento", "A cada 4 habilidades usadas, a próxima causa 50% a mais."),
            p("Poeira Estelar", "Depois de esquivar, a próxima habilidade causa 30% a mais."),
            p("Constelação", "+1% de poder mágico a cada segundo de luta, até +15%."),
        )
        Conjunto.CREPUSCULO -> EfeitosDoConjunto(
            ativa("Revoada de Corvos", 18, "Um bando de corvos voa em linha: 90% de Trevas e maldição por 6 s (o alvo causa 20% menos dano)."),
            p("Máscara da Praga", "Imune a veneno."),
            p("Passo do Crepúsculo", "Cada esquiva solta um corvo que causa 50% de Trevas no inimigo mais perto."),
            p("Penas de Corvo", "Quem acerta o herói tem 15% de chance de ser amaldiçoado por 5 s."),
        )
        Conjunto.MONGE -> EfeitosDoConjunto(
            ativa("Meditação", 25, "Parado por até 3 s, recebe 50% menos dano e recupera 8% da vida e da magia por segundo. Andar cancela."),
            p("Mente Tranquila", "Recupera 1% da magia por segundo."),
            p("Peregrino", "Recupera 1% da vida por segundo enquanto anda."),
            p("Paz Interior", "Imune a maldição e a medo."),
        )
    }

    private val ARMAS: Map<Arma, Passiva> by lazy { Arma.entries.mapNotNull { a -> beneficio(a)?.let { a to it } }.toMap() }

    private fun beneficio(a: Arma): Passiva? = when (a) {
        Arma.FORCADO -> null

        // Espadachim
        Arma.ESPADA_DA_VANGUARDA -> p("Revide", "+10% de chance de contra-atacar.")
        Arma.ESPADA_LONGA -> p("Lâmina Longa", "Os golpes alcançam 20% mais longe.")
        Arma.SABRE_CRESCENTE -> p("Corte Crescente", "A cada 4 golpes, solta uma onda de luar de 60% em linha.")
        Arma.FLAMBERGA_SOLAR -> p("Chama Solar", "Os golpes em demônios queimam com Luz por 3 s.")
        Arma.PRESA_DE_DRAGAO -> p("Presa", "Os sangramentos causam 50% a mais.")
        Arma.RAPIEIRA_DO_CORSARIO -> p("Estocada Rápida", "+10% de velocidade de ataque.")
        Arma.LAMINA_DE_OBSIDIANA -> p("Fio Vulcânico", "15% de chance de queimar o alvo.")

        // Lanceiro
        Arma.LANCA_DE_JAVALI -> p("Contra-carga", "Quem avança contra o herói recebe 100% e para na hora.")
        Arma.LANCA_DE_GUERRA -> p("Perfuração", "Ignora mais 10% da defesa do alvo.")
        Arma.GLAIVE_LUNAR -> p("Giro Lunar", "A cada 4 golpes, um giro de 70% em volta.")
        Arma.LANCA_DOS_RAIOS -> p("Descarga", "10% de chance de um raio atordoar o alvo por 1 s.")
        Arma.LANCA_DRAGAO -> p("Bafo de Dragão", "+15% de dano nas habilidades em linha.")
        Arma.TRIDENTE_DAS_MARES -> p("Maré", "20% de chance de causar lentidão.")
        Arma.ALABARDA -> p("Gancho", "+20% de dano contra inimigos atordoados ou presos.")

        // Guerreiro
        Arma.MACHADO_BARBADO -> p("Pancada", "+10% de chance de atordoar.")
        Arma.MACHADO_DE_BATALHA -> p("Fúria Crescente", "A Fúria chega a +55% de dano, em vez de +40%.")
        Arma.MACHADO_DAS_DUAS_LUAS -> p("Duas Lâminas", "O ataque normal também acerta um segundo inimigo perto.")
        Arma.MACHADO_DO_SOL -> p("Calor da Vitória", "Derrotar um inimigo recupera mais 5% da vida.")
        Arma.MACHADO_SERRILHADO -> p("Serrilha", "25% de chance de causar sangramento.")
        Arma.MACHADO_DE_OBSIDIANA -> p("Lâmina de Magma", "As habilidades em área queimam os inimigos.")
        Arma.MACHADO_DO_BOSQUE -> p("Seiva Viva", "Cada golpe que acerta recupera 1% da vida.")

        // Guardião
        Arma.MACA_E_BROQUEL -> p("Broquel", "+5% de chance de bloquear.")
        Arma.MARTELO_E_ESCUDO_PIPA -> p("Escudo Pipa", "Bloqueia também os projéteis que vêm de frente.")
        Arma.MARTELO_E_PAVES_LUNAR -> p("Pavês", "Parado, recebe 25% menos dano, em vez de 15%.")
        Arma.MALHO_E_ESCUDO_DO_SOL -> p("Escudo do Sol", "Cada bloqueio recupera 3% da vida.")
        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> p("Escamas Afiadas", "Cada bloqueio devolve 50% do dano a quem atacou.")
        Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> p("Peso da Obsidiana", "Os atordoamentos que o herói causa duram 0,5 s a mais.")
        Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> p("Casca Viva", "Os escudos que o herói ganha são 25% mais fortes.")

        // Arqueiro
        Arma.ARCO_DE_CACA -> p("Caçada", "+15% de dano contra monstros corrompidos.")
        Arma.ARCO_RECURVO -> p("Tiro Longo", "+15% de dano contra alvos longe.")
        Arma.ARCO_CRESCENTE -> p("Flecha da Lua", "A cada 5 flechas, uma atravessa todos os inimigos da linha.")
        Arma.ARCO_DOS_RAIOS -> p("Flecha de Raio", "15% de chance de um raio de 50% saltar para outro inimigo.")
        Arma.ARCO_DE_OSSO_DE_DRAGAO -> p("Osso de Dragão", "Os críticos causam 2,3 vezes o dano, em vez de 2.")
        Arma.ARCO_ELFICO -> p("Pontaria Élfica", "+10% de chance de crítico.")
        Arma.ARCO_DE_CHIFRE -> p("Chifrada", "As flechas empurram os inimigos que estão perto.")

        // Caçador
        Arma.BESTA_LEVE -> p("Recarga Rápida", "+15% de velocidade de ataque.")
        Arma.BESTA_DE_CACA -> p("Troféus", "Os inimigos deixam mais 10% de ouro e itens.")
        Arma.BESTA_DE_REPETICAO -> p("Rajada", "A cada 4 tiros, atira 2 virotes a mais.")
        Arma.BESTA_PESADA_DO_SOL -> p("Virote Solar", "Os virotes atravessam o primeiro inimigo.")
        Arma.BESTA_MANDIBULA -> p("Mandíbula", "As armadilhas causam 50% a mais e prendem por mais 1 s.")
        Arma.BESTA_DE_MAO_DO_CORSARIO -> p("Queima-roupa", "+25% de dano em inimigos perto.")
        Arma.BESTA_ARPAO -> p("Arpão", "A cada 5 tiros, o virote puxa o alvo até o herói.")

        // Assassino
        Arma.PUNHAL_E_FACAS -> p("Facas de Arremesso", "A cada 3 golpes, arremessa uma faca de 50% num inimigo longe.")
        Arma.ADAGAS_GEMEAS -> p("Gêmeas", "20% de chance de acertar duas vezes.")
        Arma.KRIS_LUNARES -> p("Veneno da Lua", "O veneno causa 30% a mais.")
        Arma.ADAGAS_DO_SOL -> p("Ponta de Luz", "+15% de dano contra demônios.")
        Arma.GARRAS_DE_DRAGAO -> p("Rasgo", "Os críticos causam sangramento forte.")
        Arma.PUNHAIS_DE_OBSIDIANA -> p("Estilhaços", "Os críticos estilhaçam: 40% nos inimigos em volta.")
        Arma.JAMBIYAS_DO_DESERTO -> p("Vento do Deserto", "+10% de velocidade.")

        // Mago Elemental
        Arma.CAJADO_DE_GALHO_VIVO -> p("Galho Vivo", "Cada habilidade usada recupera 2% da vida.")
        Arma.CAJADO_DOS_ELEMENTOS -> p("Elementos", "A chance de aplicar o efeito do elemento sobe de 20% para 30%.")
        Arma.CAJADO_DA_LUA -> p("Lua de Gelo", "As magias de gelo causam 20% a mais.")
        Arma.CAJADO_DO_SOL -> p("Sol Ardente", "As magias de fogo causam 20% a mais.")
        Arma.CAJADO_DO_DRAGAO -> p("Sopro do Dragão", "As magias em área ficam 25% maiores.")
        Arma.CAJADO_DE_CORAL -> p("Maré Mansa", "A magia volta 25% mais rápido.")
        Arma.CAJADO_DE_BRASA -> p("Brasa Eterna", "As queimaduras duram o dobro.")

        // Clérigo
        Arma.BORDAO_DO_PEREGRINO -> p("Bordão", "Os ataques normais recuperam 2% da vida.")
        Arma.CETRO_DO_SOL_NASCENTE -> p("Aurora", "A Luz causa 15% a mais de dano.")
        Arma.CETRO_DA_PEROLA -> p("Pérola", "Cada cura também recupera 5% da magia.")
        Arma.CETRO_DA_ESTRELA -> p("Estrela Guia", "+10% de chance de crítico com a Luz.")
        Arma.CETRO_DAS_ASAS -> p("Asas Protetoras", "Cada cura também dá um escudo de 5% da vida máxima.")
        Arma.LANTERNA_SAGRADA -> p("Luz da Lanterna", "Demônios perto do herói causam 10% menos dano.")
        Arma.CETRO_DO_LOTUS -> p("Lótus", "A cura por segundo do Clérigo sobe de 1% para 2%.")

        // Mago das Sombras
        Arma.LIVRO_DE_FIVELAS -> p("Fivelas", "As maldições duram 2 s a mais.")
        Arma.GRIMORIO_DO_OLHO -> p("Olho que Tudo Vê", "Inimigos amaldiçoados também ficam marcados (+10% de dano).")
        Arma.GRIMORIO_ACORRENTADO -> p("Correntes", "15% de chance de o dano de Trevas prender o alvo por 1 s.")
        Arma.GRIMORIO_DO_ECLIPSE -> p("Eclipse", "O dreno de vida sobe de 10% para 15%.")
        Arma.GRIMORIO_DE_ESCAMAS -> p("Escamas", "Recebe 10% menos dano enquanto houver um inimigo amaldiçoado.")
        Arma.GRIMORIO_DO_CORVO -> p("Corvo Faminto", "Derrotar um inimigo solta um corvo que causa 80% de Trevas em outro.")
        Arma.GRIMORIO_DE_RAIZES -> p("Raízes Negras", "A Praga também causa lentidão.")
    }
}
