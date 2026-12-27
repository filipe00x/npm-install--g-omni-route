package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.gfx.Cor

/** O que fica solto no ar em volta de cada lenda. */
enum class Poeira { CENTELHAS, BRASAS, LASCAS, LUARES, FOLHAS, SEMENTES, LAMINAS, RAIOS, PLUMAS, SOMBRAS }

/**
 * A lenda de uma classe, na cena do Despertar: quem o herói pode vir a ser se pegar aquela arma. O [eco] é o que
 * a arma lembra de quem a usou antes; a [resposta] é o que ela faz quando o herói a escolhe. As [cores] vão da
 * mais escura à mais clara e pintam o céu, as letras e a luz.
 */
class Lenda(
    val tipo: TipoDeArma,
    val eco: String,
    val resposta: String,
    val poeira: Poeira,
    val traje: Equipamento,
    cores: List<Int>,
) {
    val cores: IntArray = cores.map { Cor.rgb(it) }.toIntArray()

    /** A arma do baú: a primeira do tipo, de tier 1. */
    val arma: Arma = Arma.entries.first { it.temTier && it.tipo == tipo }

    /** O começo dos nomes compridos ("Mago das"), que vai pequeno em cima; vazio nos outros. */
    val prefixo: String get() = tipo.classe.substringBeforeLast(' ', "")

    /** A palavra grande do letreiro. */
    val palavra: String get() = tipo.classe.substringAfterLast(' ')
}

object Lendas {
    /** O traje da lenda: o conjunto inteiro no tier 8 e a arma lendária. Sem [elmo], o cabelo do herói aparece. */
    private fun traje(conjunto: Conjunto, arma: Arma, elmo: Boolean = true): Equipamento {
        val v = Vestido(conjunto, Tier.T8)
        return Equipamento(cabeca = if (elmo) v else null, peito = v, pes = v, capa = v, arma = Empunhada(arma, Tier.T8))
    }

    /** As dez lendas, na ordem de [TipoDeArma]. */
    val TODAS: List<Lenda> by lazy {
        TipoDeArma.entries.map { t ->
            when (t) {
                TipoDeArma.ESPADA -> Lenda(
                    t, "A espada de quem ia na frente.", "A lâmina ainda sabe o caminho.",
                    Poeira.CENTELHAS, traje(Conjunto.SOLAR, Arma.FLAMBERGA_SOLAR, elmo = false),
                    listOf(0x120A04, 0x442A08, 0x96641A, 0xECB43C, 0xFFF0B0),
                )
                TipoDeArma.LANCA -> Lenda(
                    t, "A lança de quem segurou a ponte sem ajuda.", "A haste treme. Ela não quer recuar.",
                    Poeira.BRASAS, traje(Conjunto.DRAGONARIO, Arma.LANCA_DRAGAO),
                    listOf(0x14040A, 0x460C1C, 0x96202E, 0xEC5048, 0xFFC8A8),
                )
                TipoDeArma.MACHADO -> Lenda(
                    t, "O machado de quem rachava lenha e exércitos.", "Ele pesa bem menos do que devia.",
                    Poeira.LASCAS, traje(Conjunto.OBSIDIANA, Arma.MACHADO_DE_OBSIDIANA, elmo = false),
                    listOf(0x140604, 0x48200A, 0xA4480C, 0xFC8C24, 0xFFE09C),
                )
                TipoDeArma.MARTELO -> Lenda(
                    t, "O escudo de quem ficava por último.", "O escudo se põe na frente por conta própria.",
                    Poeira.LUARES, traje(Conjunto.CAVALEIRO, Arma.MARTELO_E_PAVES_LUNAR),
                    listOf(0x060A18, 0x14285A, 0x2C58A4, 0x70A4F0, 0xE0F0FF),
                )
                TipoDeArma.ARCO -> Lenda(
                    t, "O arco de quem nunca errou duas vezes.", "A corda canta antes de ser puxada.",
                    Poeira.FOLHAS, traje(Conjunto.BOSQUE, Arma.ARCO_ELFICO),
                    listOf(0x04100A, 0x0E3A22, 0x1E7A44, 0x60D070, 0xDCFFBC),
                )
                TipoDeArma.BESTA -> Lenda(
                    t, "A besta de quem sabia esperar.", "O gatilho se arma em silêncio.",
                    Poeira.SEMENTES, traje(Conjunto.CACADOR, Arma.BESTA_MANDIBULA),
                    listOf(0x0C0C04, 0x323410, 0x6E7018, 0xC8C440, 0xFAF8B0),
                )
                TipoDeArma.ADAGAS -> Lenda(
                    t, "As adagas de quem contava cada saída.", "Elas já sabem onde fica a porta.",
                    Poeira.LAMINAS, traje(Conjunto.LOBO, Arma.KRIS_LUNARES),
                    listOf(0x120414, 0x3E0C44, 0x862084, 0xE458CC, 0xFFCCF4),
                )
                TipoDeArma.CAJADO -> Lenda(
                    t, "O cajado de quem discutia com o trovão.", "Longe dali, um trovão responde.",
                    Poeira.RAIOS, traje(Conjunto.ARQUIMAGO, Arma.CAJADO_DOS_ELEMENTOS),
                    listOf(0x040E18, 0x0C3A50, 0x147C9C, 0x44D8F0, 0xDCFFFF),
                )
                TipoDeArma.CETRO -> Lenda(
                    t, "O cetro de quem rezava por todos.", "Por um instante, mais alguém reza.",
                    Poeira.PLUMAS, traje(Conjunto.ORACULO, Arma.CETRO_DA_ESTRELA),
                    listOf(0x0E0C14, 0x403A54, 0x8C84A8, 0xE4D8EC, 0xFFFDF4),
                )
                TipoDeArma.GRIMORIO -> Lenda(
                    t, "O livro de quem leu até a última página.", "Ele abre na última página. Está em branco.",
                    Poeira.SOMBRAS, traje(Conjunto.CREPUSCULO, Arma.GRIMORIO_DO_OLHO),
                    listOf(0x0A0418, 0x2A1056, 0x5628A8, 0xA070F4, 0xECD8FF),
                )
            }
        }
    }

    fun da(t: TipoDeArma): Lenda = TODAS[t.ordinal]
}
