package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.TelaDialogo
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * As missões do Vale: cada uma é uma historinha com quem pede, o lugar e a volta. Confere os dados (quem
 * pede mora no mapa, o lugar se alcança a pé e fica fora da vila), os textos (cabem na tela do relógio) e a
 * ordem em que elas aparecem para a partida.
 */
class MissoesTest {
    private val missoes = Missoes.DO_VALE
    private val mapa = ValeDoTrigo.mapa
    private val campo = Campo.de(mapa)

    private val relogio44 = Aparelho.relogio(480)
    private val relogio40 = Aparelho.relogio(438)
    private val relogioPequeno = Aparelho.relogio(396)
    private val aparelhos = listOf(
        relogio44, relogio40, relogioPequeno,
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
    )

    /** O pior nome possível: com o máximo de letras e todas da largura da mais larga. */
    private val nomeMaisLargo: String = run {
        val fonte = Fontes.normal
        val maiuscula = ('A'..'Z').maxBy { fonte.glifo(it).largura }
        val minuscula = ('a'..'z').maxBy { fonte.glifo(it).largura }
        maiuscula + minuscula.toString().repeat(Aparencia.MAXIMO_DO_NOME - 1)
    }

    /** Todas as falas de uma missão, com onde estão. */
    private fun falasDe(m: Missao): List<Pair<String, Fala>> =
        m.pedido.map { "${m.id} (pedido)" to it } +
            listOfNotNull(m.lembrete).map { "${m.id} (lembrete)" to it } +
            m.chegada.map { "${m.id} (chegada)" to it } +
            m.fim.map { "${m.id} (fim)" to it }

    /** Cada texto das missões montado para o herói e para a heroína, com o nome mais largo. */
    private fun textosNaTela(): List<Pair<String, String>> = missoes.flatMap { m ->
        falasDe(m).flatMap { (onde, f) -> Genero.entries.map { g -> "$onde, ${f.quem.name}" to Texto.montar(f.texto, nomeMaisLargo, g) } }
    }

    private fun distancia(a: Missao, b: Missao): Float {
        val dc = a.coluna - b.coluna
        val dl = a.linha - b.linha
        return sqrt(dc * dc + dl * dl)
    }

    @Test
    fun cadaMissaoTemIdUnicoEUmaSoEPrincipal() {
        val ids = missoes.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "Ids repetidos: $ids")
        assertTrue(ids.all { it.startsWith("vale.") })
        val principal = missoes.single { it.principal }
        assertEquals(principal, Missoes.principal(Regiao.VALE_DO_TRIGO))
        // O chefe de área é a missão principal: no teto da região, pedida pelo Piaro.
        assertEquals(Regiao.VALE_DO_TRIGO.teto, principal.nivel)
        assertEquals(Personagem.PIARO, principal.quemPede)
        for (m in missoes) {
            assertTrue(m.nivel in Regiao.VALE_DO_TRIGO.niveis, "${m.id}: nível ${m.nivel}")
            assertTrue(m.nivelMinimo <= m.nivel, "${m.id}: aparece no ${m.nivelMinimo}, mas a luta é do ${m.nivel}")
            for (d in m.depoisDe) assertNotNull(Missoes.missao(d), "${m.id} espera $d, que não existe")
            assertEquals(m, Missoes.missao(m.id))
        }
    }

    @Test
    fun cadaMissaoContaUmaHistoria() {
        for (m in missoes) {
            assertTrue(m.chegada.isNotEmpty(), "${m.id}: sem a chegada ao lugar")
            // A principal não tem fim próprio: a cena da história continua dali.
            assertTrue(m.principal || m.fim.isNotEmpty(), "${m.id}: sem o fim")
            assertTrue(m.lugar.isNotBlank(), "${m.id}: sem o lugar")
            assertTrue(m.presente.ouro >= 0 && m.presente.pocoes >= 0)
            if (m.aviso) {
                assertTrue(m.pedido.isNotEmpty(), "${m.id}: o aviso do quadro precisa do texto")
                assertNull(m.lembrete, "${m.id}: o aviso não tem quem lembre")
            } else if (!m.principal) {
                assertTrue(m.pedido.isNotEmpty(), "${m.id}: sem o pedido")
                assertNotNull(m.lembrete, "${m.id}: sem o lembrete")
                assertEquals(m.quemPede, m.pedido.last().quem, "${m.id}: o pedido termina na boca de quem pede")
            }
        }
    }

    @Test
    fun quemPedeMoraNoMapa() {
        val moradores = mapa.moradores.map { it.quem }.toSet()
        for (m in missoes) {
            val quem = m.quemPede ?: continue
            assertTrue(quem in moradores, "${m.id}: ${quem.name} não anda pelo Vale")
        }
    }

    @Test
    fun oLugarDaMissaoSeAlcancaAPeEFicaForaDaVila() {
        for (m in missoes) {
            // O lugar fica no mapa da luta: o de fora (a partir da casa) ou a Toca (a partir da entrada).
            val noMapa = m.encontro.mapa
            val campoDoMapa = if (noMapa === mapa) campo else Campo.de(noMapa)
            val alcance = Rotas.alcancaveis(campoDoMapa, noMapa.inicio)
            val c = m.coluna.toInt()
            val l = m.linha.toInt()
            assertTrue(campoDoMapa.livre(c, l), "${m.id}: começa num tile ocupado ($c, $l) de ${noMapa.nome}")
            assertTrue(l * campoDoMapa.colunas + c in alcance, "${m.id}: ($c, $l) não se alcança a pé do início de ${noMapa.nome}")
            val zona = noMapa.zonaDe(c, l)
            assertTrue(zona == null || zona.niveis != null, "${m.id}: ($c, $l) fica dentro de ${zona?.nome}, onde não há luta")
        }
        // A do Fagulho é dentro da Toca, na câmara do ninho.
        assertSame(TocaDasBrasas.mapa, assertNotNull(Missoes.principal(Regiao.VALE_DO_TRIGO)).encontro.mapa)
        // Dois lugares do mesmo mapa não ficam colados: senão, uma chegada passa por cima da outra.
        for ((i, a) in missoes.withIndex()) for (b in missoes.drop(i + 1)) {
            if (a.encontro.mapa !== b.encontro.mapa) continue
            assertTrue(distancia(a, b) >= Missoes.RAIO_DA_CHEGADA, "${a.id} e ${b.id} estão a ${distancia(a, b)} tiles")
        }
    }

    @Test
    fun osTextosDasMissoesCabemNaTela() {
        val erros = buildList {
            for (m in missoes) for ((onde, f) in falasDe(m)) for (p in Texto.problemas(f.texto)) add("$onde: $p")
            val fonte = Fontes.normal
            for ((onde, texto) in textosNaTela()) {
                for (c in texto) if (!fonte.tem(c)) add("$onde: a fonte não tem '$c'")
                if ('{' in texto || '}' in texto || '|' in texto) add("$onde: sobrou uma marca: $texto")
                for (ap in listOf(relogio44, relogio40)) {
                    val n = TelaDialogo.paginas(ap, texto).size
                    if (n > 2) add("$onde: $n páginas em ${ap.nome}")
                }
                val n = TelaDialogo.paginas(relogioPequeno, texto).size
                if (n > 3) add("$onde: $n páginas em ${relogioPequeno.nome}")
                for (ap in aparelhos) {
                    val limite = TelaDialogo.larguraDoTexto(ap)
                    for (linha in TelaDialogo.paginas(ap, texto).flatten()) if (fonte.largura(linha) > limite) add("$onde em ${ap.nome}: \"$linha\"")
                }
            }
            for (ap in aparelhos) {
                for (e in Jogo.ESCOLHAS_DO_PEDIDO + Jogo.ESCOLHAS_DA_CHEGADA) if (!TelaDialogo.cabeAEscolha(ap, e)) add("Escolha em ${ap.nome}: $e")
                for (nome in listOf("Crônica", "Aviso")) if (!TelaDialogo.cabeONome(ap, nome)) add("Nome em ${ap.nome}: $nome")
            }
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
    }

    @Test
    fun oFalatorioCabeNaTelaEmTodoPeDaHistoria() {
        val erros = mutableListOf<String>()
        val estados = listOf<(Partida) -> Unit>(
            {},
            { it.marcos += listOf("missao.vale.javalis.aceita", "missao.vale.javalis", "missao.vale.javalis.entregue") },
            { it.marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe },
        )
        for (preparar in estados) {
            val p = Partida(Aparencia(nomeMaisLargo)).apply {
                passo = "vale"
                escolherClasse(TipoDeArma.ESPADA)
                preparar(this)
            }
            for (morador in mapa.moradores) for (vez in 0..5) {
                for (f in Falatorio.falas(morador.quem, p, vez)) {
                    for (g in Genero.entries) {
                        val texto = Texto.montar(f.texto, nomeMaisLargo, g)
                        val n = TelaDialogo.paginas(relogio40, texto).size
                        if (n > 2) erros += "${morador.quem.name} (vez $vez): $n páginas"
                    }
                }
            }
        }
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n"))
    }

    @Test
    fun asMissoesAparecemNaOrdemEOBalaoMostraOQueFalta() {
        val p = Partida(Aparencia("Bia")).apply {
            passo = "vale"
            escolherClasse(TipoDeArma.ESPADA)
        }
        val javalis = assertNotNull(Missoes.missao("vale.javalis"))
        val feno = assertNotNull(Missoes.missao("vale.feno"))
        assertEquals(EstadoDaMissao.DISPONIVEL, Missoes.estado(javalis, p))
        assertEquals(EstadoDaMissao.BLOQUEADA, Missoes.estado(feno, p), "O feno espera os javalis")
        assertEquals('!', Missoes.balao(Personagem.INABA, p))
        // A principal já vem aceita no jogo livre, mas a seta não a segue: o herói está longe do nível dela.
        assertEquals(EstadoDaMissao.ACEITA, Missoes.estado(assertNotNull(Missoes.principal(Regiao.VALE_DO_TRIGO)), p))
        assertNull(Missoes.seguida(p))
        p.marcos += javalis.marcoAceita
        assertEquals(EstadoDaMissao.ACEITA, Missoes.estado(javalis, p))
        assertEquals(javalis, Missoes.seguida(p))
        assertNull(Missoes.balao(Personagem.INABA, p), "Aceita, o Inaba só lembra")
        p.marcos += javalis.marco
        assertEquals(EstadoDaMissao.VENCIDA, Missoes.estado(javalis, p))
        assertEquals('?', Missoes.balao(Personagem.INABA, p))
        p.marcos += javalis.marcoEntregue
        assertEquals(EstadoDaMissao.ENTREGUE, Missoes.estado(javalis, p))
        assertEquals(EstadoDaMissao.DISPONIVEL, Missoes.estado(feno, p))
        assertEquals('!', Missoes.balao(Personagem.INABA, p), "Agora o Inaba pede o feno")
        // A missão seguida pelo jogador vale mais que a escolha da seta.
        p.seguida = feno.id
        assertEquals(feno, Missoes.seguida(p))
    }
}
