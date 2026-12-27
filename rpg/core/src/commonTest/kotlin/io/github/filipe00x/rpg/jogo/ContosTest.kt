package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.TelaDialogo
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * As missões, os bandos e a prosa de cada região depois do Vale, todas pelas mesmas regras: quem pede mora no
 * mapa, os lugares se alcançam a pé e ficam fora da cidade, a arena cabe no chão livre, e tudo o que se lê cabe
 * no relógio. Junta também os erros da região inteira numa mensagem só, para se acertar tudo de uma vez.
 */
class ContosTest {
    private val regioes = Regiao.entries.filter { it != Regiao.VALE_DO_TRIGO && Mapas.tem(it) }

    private val relogio44 = Aparelho.relogio(480)
    private val relogio40 = Aparelho.relogio(438)
    private val relogioPequeno = Aparelho.relogio(396)

    /** O pior nome possível: com o máximo de letras e todas da largura da mais larga. */
    private val nomeMaisLargo: String = run {
        val fonte = Fontes.normal
        val maiuscula = ('A'..'Z').maxBy { fonte.glifo(it).largura }
        val minuscula = ('a'..'z').maxBy { fonte.glifo(it).largura }
        maiuscula + minuscula.toString().repeat(Aparencia.MAXIMO_DO_NOME - 1)
    }

    private class Chao(val mapa: MapaRegiao) {
        val campo = Campo.de(mapa)
        val alcance = Rotas.alcancaveis(campo, mapa.inicio)
        fun alcanca(c: Int, l: Int) = l * campo.colunas + c in alcance
        fun perigoso(c: Int, l: Int) = mapa.zonaDe(c, l)?.niveis != null
    }

    private val chaos = HashMap<String, Chao>()

    private fun chao(id: String): Chao = chaos.getOrPut(id) { Chao(assertNotNull(Mapas.de(id), "Não há o mapa $id")) }

    private fun conferir(regra: MutableList<String>.() -> Unit) {
        val erros = buildList(regra)
        assertTrue(erros.isEmpty(), erros.distinct().joinToString("\n", prefix = "${erros.distinct().size} erro(s):\n"))
    }

    @Test
    fun cadaRegiaoTemMissoesEUmaPrincipal() = conferir {
        for (r in regioes) {
            val contos = Contos.da(r)
            val prefixo = Mapas.idDeFora(r) + "."
            val ids = contos.missoes.map { it.id }
            if (ids.size != ids.toSet().size) add("${r.nome}: ids repetidos em $ids")
            for (id in ids) if (!id.startsWith(prefixo)) add("$id não começa com $prefixo")
            val principais = contos.missoes.filter { it.principal }
            if (r.temCidade) {
                if (contos.missoes.size < 6) add("${r.nome} tem só ${contos.missoes.size} missões")
                if (principais.size != 1) add("${r.nome} tem ${principais.size} missões principais")
                if (principais.firstOrNull()?.nivel != r.teto) add("${r.nome}: a principal é no teto da região")
            }
            for (m in contos.missoes) {
                if (m.nivel !in r.niveis) add("${m.id}: nível ${m.nivel} fora de ${r.niveis}")
                if (m.nivelMinimo > m.nivel || m.nivelMinimo < r.niveis.first) add("${m.id}: aparece no ${m.nivelMinimo}, a luta é do ${m.nivel}")
                for (d in m.depoisDe) if (Missoes.missao(d) == null) add("${m.id} espera $d, que não existe")
                if (Missoes.missao(m.id) !== m) add("${m.id} não se acha pelo id")
                if (m.descricao.isBlank() || m.lugar.isBlank()) add("${m.id}: sem a descrição ou o lugar")
                if (m.chegada.isEmpty()) add("${m.id}: sem a chegada")
                if (m.fim.isEmpty() && !m.principal) add("${m.id}: sem o fim")
                if (m.aviso) {
                    if (m.pedido.isEmpty()) add("${m.id}: o aviso do quadro precisa do texto")
                    if (m.lembrete != null) add("${m.id}: o aviso não tem quem lembre")
                } else {
                    if (m.pedido.isEmpty() || m.lembrete == null) add("${m.id}: sem o pedido ou o lembrete")
                    if (m.pedido.lastOrNull()?.quem != m.quemPede) add("${m.id}: o pedido termina na boca de quem pede")
                }
            }
            // As missões vão até o fim da região: não sobra um buraco grande sem nada para fazer.
            val niveis = (listOf(r.niveis.first) + contos.missoes.map { it.nivel }).sorted()
            val passo = r.niveis.last - r.niveis.first
            if (r.temCidade) for ((a, b) in niveis.zipWithNext()) if (b - a > passo * 0.3f) add("${r.nome}: nenhuma missão entre os níveis $a e $b")
        }
    }

    @Test
    fun quemPedeMoraNaRegiao() = conferir {
        for (r in regioes) {
            val mapas = listOf(Mapas.daRegiao(r)) + Mapas.interiores(r)
            val gente = mapas.flatMap { m -> m.moradores.map { it.quem } + m.pontos.mapNotNull { it.quem } }.toSet()
            for (m in Contos.da(r).missoes) {
                val quem = m.quemPede ?: continue
                if (quem !in gente) add("${m.id}: ${quem.name} não mora em ${r.nome}")
            }
            // Todo mundo que mora ali tem o que dizer.
            for (quem in gente) if (Contos.da(r).prosas[quem]?.antes.isNullOrEmpty()) add("${quem.name} não tem prosa em ${r.nome}")
        }
    }

    @Test
    fun osLugaresSeAlcancamEFicamForaDaCidade() = conferir {
        for (r in regioes) for (m in Contos.da(r).missoes) {
            val ch = chao(m.mapa)
            val c = m.coluna.toInt()
            val l = m.linha.toInt()
            if (!ch.alcanca(c, l)) add("${m.id}: a luta em ($c, $l) não se alcança")
            if (!ch.perigoso(c, l)) add("${m.id}: a luta em ($c, $l) fica num lugar seguro")
            val e = m.encontro
            // O meio da zona e a maior parte dela têm de ser chão livre: senão, não há onde lutar.
            var livres = 0
            var total = 0
            for (dl in -2..2) for (dc in -3..3) {
                total++
                if (ch.campo.livre((e.zonaColuna + dc).toInt(), (e.zonaLinha + dl).toInt())) livres++
            }
            if (livres < total * 0.72f) add("${m.id}: só $livres de $total tiles livres em volta de (${e.zonaColuna}, ${e.zonaLinha})")
            for (mo in e.postos) {
                if (!ch.campo.livre(mo.coluna.toInt(), mo.linha.toInt())) add("${m.id}: ${mo.especie.nome} nasce num tile ocupado (${mo.coluna}, ${mo.linha})")
                val longe = sqrt((mo.coluna - m.coluna) * (mo.coluna - m.coluna) + (mo.linha - m.linha) * (mo.linha - m.linha))
                if (longe < 1.6f) add("${m.id}: ${mo.especie.nome} nasce em cima do herói (a $longe tiles)")
            }
            for ((i, p) in m.paradas.withIndex()) {
                val cp = chao(m.mapaDa(p))
                if (!cp.alcanca(p.coluna, p.linha)) add("${m.id}: a parada $i em (${p.coluna}, ${p.linha}) não se alcança")
                if (p.dica.isBlank() || p.falas.isEmpty()) add("${m.id}: a parada $i não diz nada")
            }
        }
    }

    /**
     * Dois lugares do mesmo mapa não ficam colados: senão, uma chegada passa por cima da outra. Só vale para
     * missões que podem estar abertas ao mesmo tempo (a que espera a outra vem depois), e, dentro de uma
     * missão, para um lugar e o seguinte.
     */
    @Test
    fun osLugaresNaoFicamColados() = conferir {
        class Lugar(val nome: String, val missao: Missao, val ordem: Int, val mapa: String, val x: Float, val y: Float)

        fun espera(m: Missao, outra: String): Boolean = outra in m.depoisDe || m.depoisDe.any { d -> Missoes.missao(d)?.let { espera(it, outra) } == true }
        for (r in regioes) {
            val lugares = Contos.da(r).missoes.flatMap { m ->
                m.paradas.mapIndexed { i, p -> Lugar("${m.id}, parada $i", m, i, m.mapaDa(p), p.coluna + 0.5f, p.linha + 0.5f) } +
                    Lugar(m.id, m, m.paradas.size, m.mapa, m.coluna, m.linha)
            }
            for ((i, a) in lugares.withIndex()) for (b in lugares.drop(i + 1)) {
                if (a.mapa != b.mapa) continue
                val juntos = if (a.missao === b.missao) b.ordem == a.ordem + 1 else !espera(a.missao, b.missao.id) && !espera(b.missao, a.missao.id)
                if (!juntos) continue
                val d = sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y))
                if (d < Missoes.RAIO_DA_CHEGADA) add("${a.nome} e ${b.nome} estão a $d tiles")
            }
        }
    }

    private fun falasDe(m: Missao): List<Pair<String, Fala>> =
        m.pedido.map { "${m.id} (pedido)" to it } +
            listOfNotNull(m.lembrete).map { "${m.id} (lembrete)" to it } +
            m.paradas.flatMapIndexed { i, p -> p.falas.map { "${m.id} (parada $i)" to it } } +
            m.chegada.map { "${m.id} (chegada)" to it } +
            m.fim.map { "${m.id} (fim)" to it }

    /** Os textos: as fontes têm todas as letras, as marcas fecham e cada fala cabe em duas páginas do relógio. */
    @Test
    fun osTextosCabemNaTela() = conferir {
        val fonte = Fontes.normal
        fun conferirTexto(onde: String, texto: String, paginasNoPequeno: Int = 3) {
            for (p in Texto.problemas(texto)) add("$onde: $p")
            for (g in Genero.entries) {
                val pronto = Texto.montar(texto, nomeMaisLargo, g)
                for (c in pronto) if (!fonte.tem(c)) add("$onde: a fonte não tem '$c'")
                if ('{' in pronto || '}' in pronto || '|' in pronto) add("$onde: sobrou uma marca: $pronto")
                for (ap in listOf(relogio44, relogio40)) {
                    val n = TelaDialogo.paginas(ap, pronto).size
                    if (n > 2) add("$onde: $n páginas em ${ap.nome} (${pronto.length} letras): $pronto")
                }
                val n = TelaDialogo.paginas(relogioPequeno, pronto).size
                if (n > paginasNoPequeno) add("$onde: $n páginas em ${relogioPequeno.nome} (${pronto.length} letras): $pronto")
                val limite = TelaDialogo.larguraDoTexto(relogioPequeno)
                for (linha in TelaDialogo.paginas(relogioPequeno, pronto).flatten()) if (fonte.largura(linha) > limite) add("$onde: \"$linha\" não cabe")
            }
        }
        for (r in regioes) {
            val contos = Contos.da(r)
            for (m in contos.missoes) {
                for ((onde, f) in falasDe(m)) conferirTexto(onde, f.texto)
                for (p in m.paradas) if (p.dica.length > 70) add("${m.id}: dica de ${p.dica.length} letras: ${p.dica}")
                if (m.descricao.length > 110) add("${m.id}: descrição de ${m.descricao.length} letras")
                if (m.nome.length > 28) add("${m.id}: nome de ${m.nome.length} letras")
            }
            for ((quem, prosa) in contos.prosas) for (texto in (prosa.antes + prosa.depois).flatten()) conferirTexto("prosa de ${quem.name}", texto)
            for (m in listOf(Mapas.daRegiao(r)) + Mapas.interiores(r)) for (pt in m.pontos) {
                if (pt.texto.isNotBlank()) conferirTexto("${m.id}, ${pt.id}", pt.texto)
                if (pt.fechado.isNotBlank()) conferirTexto("${m.id}, ${pt.id} (fechado)", pt.fechado)
            }
        }
        for (r in Mapas.TODOS) for (texto in listOfNotNull(r.aoEntrar, r.depoisDoChefe)) conferirTexto("ao entrar em ${r.id}", texto)
        for (p in Enredo.PASSOS) (p as? Passo.Livre)?.objetivo?.let { o ->
            if (o.aviso.isNotBlank()) conferirTexto("aviso de ${p.id}", o.aviso)
            if (o.dica.length > 80) add("${p.id}: dica de ${o.dica.length} letras")
        }
    }

    /** A história: cada passo acontece num chão livre, cada lugar se alcança, e as lutas são da faixa certa. */
    @Test
    fun aHistoriaPassaPorLugaresQueSeAlcancam() = conferir {
        Enredo.conferir()
        for (p in Enredo.PASSOS) when (p) {
            is Passo.Conversa -> p.mapa?.let { id ->
                if (!chao(id).alcanca(p.coluna, p.linha)) add("${p.id}: a cena em $id (${p.coluna}, ${p.linha}) não se alcança")
            }
            is Passo.Livre -> p.objetivo?.let { o ->
                if (!chao(o.mapa).alcanca(o.coluna, o.linha)) add("${p.id}: o lugar em ${o.mapa} (${o.coluna}, ${o.linha}) não se alcança")
            }
            is Passo.Luta -> {
                val e = p.encontro
                val ch = Chao(e.mapa)
                if (!ch.alcanca(e.heroiColuna.toInt(), e.heroiLinha.toInt())) add("${p.id}: a luta em ${e.mapa.id} não se alcança")
                for (mo in e.postos) if (!ch.campo.livre(mo.coluna.toInt(), mo.linha.toInt())) add("${p.id}: ${mo.especie.nome} nasce num tile ocupado")
            }
            is Passo.Classe -> Unit
        }
        // A história não volta de região, e cada região com mapa tem o seu jogo livre até o chefe.
        val ordem = Enredo.PASSOS.mapNotNull { p -> (p as? Passo.Livre)?.ate }
        val esperada = Regiao.entries.filter { Mapas.tem(it) && it.temCidade }.map { it.marcoDoChefe }
        assertEquals(esperada, ordem.filter { it in esperada }, "Cada chefe de área na ordem da jornada")
        // Nenhuma cena toca duas vezes.
        val trechos = Enredo.PASSOS.filterIsInstance<Passo.Conversa>().map { "${it.cena} ${it.de}" }
        if (trechos.size != trechos.toSet().size) add("Cenas repetidas: ${trechos.groupBy { it }.filter { it.value.size > 1 }.keys}")
        for (p in Enredo.PASSOS.filterIsInstance<Passo.Conversa>()) Historia.cena(p.cena)
    }
}
