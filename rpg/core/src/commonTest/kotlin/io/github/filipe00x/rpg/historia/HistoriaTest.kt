package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Boca
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Expressao
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.TelaDialogo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Confere que todas as falas da história cabem na tela e que o texto só usa o que a fonte desenha. */
class HistoriaTest {
    /** Os seis rostos de cada retrato: a boca fechada, no meio e aberta, com os olhos abertos e fechados. */
    private val EXPRESSOES = listOf(false, true).flatMap { olhos -> Boca.entries.map { Expressao(olhos, it) } }

    private val relogio44 = Aparelho.relogio(480)
    private val relogio40 = Aparelho.relogio(438)
    private val relogioPequeno = Aparelho.relogio(396)
    private val celulares = listOf(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
    )
    private val aparelhos = listOf(relogio44, relogio40, relogioPequeno) + celulares

    /** O pior nome possível: com o máximo de letras e todas da largura da mais larga. */
    private val nomeMaisLargo: String = run {
        val fonte = Fontes.normal
        val maiuscula = ('A'..'Z').maxBy { fonte.glifo(it).largura }
        val minuscula = ('a'..'z').maxBy { fonte.glifo(it).largura }
        maiuscula + minuscula.toString().repeat(Aparencia.MAXIMO_DO_NOME - 1)
    }

    /**
     * Cada texto que aparece na tela, para o herói e para a heroína, com o nome mais largo. O
     * [quadro] muda as letras das palavras embaralhadas.
     */
    private fun textosNaTela(quadro: Int = 0): List<Pair<String, String>> = Historia.cenas.flatMap { cena ->
        cena.falas.flatMap { fala ->
            Genero.entries.flatMap { g ->
                val onde = "${cena.id} (${fala.quem.name}, ${g.name})"
                listOf(onde to Texto.montar(fala.texto, nomeMaisLargo, g, quadro)) +
                    fala.escolhas.map { onde to Texto.montar(it, nomeMaisLargo, g, quadro) }
            }
        }
    }

    @Test
    fun asMarcasDoTextoEstaoCertas() {
        val erros = Historia.cenas.flatMap { cena ->
            cena.falas.flatMap { f -> (listOf(f.texto) + f.escolhas).flatMap { Texto.problemas(it) }.map { "${cena.id}: $it" } }
        } + Personagem.entries.flatMap { p -> Texto.problemas(p.nome).map { "${p.name}: $it" } }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
        // Depois de montado, nenhum texto fica com chaves.
        val sobrou = textosNaTela().filter { (_, t) -> '{' in t || '}' in t || '|' in t }
        assertTrue(sobrou.isEmpty(), sobrou.joinToString("\n"))
    }

    @Test
    fun soUsaLetrasQueAFonteDesenha() {
        val fonte = Fontes.normal
        val faltando = buildList {
            for (quadro in Texto.RUIDO.indices) {
                for ((onde, texto) in textosNaTela(quadro)) for (c in texto) if (!fonte.tem(c)) add("$onde: '$c'")
            }
            for (p in Personagem.entries) for (c in p.nome) if (c !in "{}" && !fonte.tem(c)) add("${p.name}: '$c'")
            for (parte in Parte.entries) for (c in parte.titulo + (parte.abertura ?: "")) if (!fonte.tem(c)) add("${parte.name}: '$c'")
            for (c in Texto.RUIDO) if (!fonte.tem(c)) add("ruído: '$c'")
        }.distinct()
        assertTrue(faltando.isEmpty(), "Letras que a fonte não tem:\n" + faltando.joinToString("\n"))
    }

    /** No pulso, ninguém lê três páginas seguidas: cada fala ocupa no máximo duas no Watch8. */
    @Test
    fun cadaFalaCabeEmDuasPaginasNoRelogio() {
        val longas = buildList {
            for ((onde, texto) in textosNaTela()) {
                for (ap in listOf(relogio44, relogio40)) {
                    val n = TelaDialogo.paginas(ap, texto).size
                    if (n > 2) add("$onde: $n páginas em ${ap.nome}")
                }
                val n = TelaDialogo.paginas(relogioPequeno, texto).size
                if (n > 3) add("$onde: $n páginas em ${relogioPequeno.nome}")
            }
        }
        assertTrue(longas.isEmpty(), longas.joinToString("\n"))
    }

    @Test
    fun nenhumaPalavraPassaDaLinha() {
        val fonte = Fontes.normal
        val largas = buildList {
            for ((onde, texto) in textosNaTela()) {
                for (ap in aparelhos) {
                    val limite = TelaDialogo.larguraDoTexto(ap)
                    for (linha in TelaDialogo.paginas(ap, texto).flatten()) {
                        if (fonte.largura(linha) > limite) add("$onde em ${ap.nome}: \"$linha\"")
                    }
                }
            }
        }
        assertTrue(largas.isEmpty(), largas.joinToString("\n"))
    }

    @Test
    fun osNomesEAsEscolhasCabem() {
        val erros = buildList {
            for (ap in aparelhos) {
                for (p in Personagem.entries) {
                    val nome = Texto.montar(p.nome, nomeMaisLargo, Genero.HEROI)
                    if (!TelaDialogo.cabeONome(ap, nome)) add("Nome de ${p.name} em ${ap.nome}: $nome")
                }
                for (cena in Historia.cenas) for (f in cena.falas) for (e in f.escolhas) {
                    if (!TelaDialogo.cabeAEscolha(ap, e)) add("Escolha de ${cena.id} em ${ap.nome}: $e")
                }
            }
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
    }

    @Test
    fun cadaCenaTemNomeUnicoETodoPersonagemFala() {
        val ids = Historia.cenas.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "Ids repetidos: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}")
        assertTrue(Historia.cenas.all { it.falas.isNotEmpty() })
        val quemFala = Historia.falas.map { it.quem }.toSet()
        val calados = Personagem.entries.filter { it !in quemFala }
        assertTrue(calados.isEmpty(), "Personagens sem fala: $calados")
        for (parte in Parte.entries) assertTrue(Historia.daParte(parte).isNotEmpty(), "Parte sem cenas: $parte")
    }

    /** Quem fala muito tem retrato: todo personagem com 8 falas ou mais, menos o herói e a Crônica. */
    @Test
    fun quemFalaMuitoTemRetrato() {
        val falas = Historia.falas.groupingBy { it.quem }.eachCount()
        val semRetrato = falas.filter { (quem, n) -> n >= 8 && quem != Personagem.HEROI && quem != Personagem.NARRADOR && Retratos.de(quem) == null }
        assertTrue(semRetrato.isEmpty(), "Falam muito e não têm retrato: ${semRetrato.keys}")
        assertTrue(Retratos.de(Personagem.HEROI) == null, "O retrato do herói depende da criação e do equipamento: é o doHeroi")
        // Quem mora numa cidade ou anda com o herói também mostra o rosto.
        val semRosto = Elenco.todos.filter { Retratos.de(it) == null }
        assertTrue(semRosto.isEmpty(), "Aparecem no jogo e não têm retrato: $semRosto")
        for (quem in Retratos.comRetrato) for (e in EXPRESSOES) conferir(Retratos.de(quem, e)!!, "$quem")
    }

    /** O rosto de quem fala se mexe: a boca abre (a dos demônios de elmo não se vê: os olhos é que acendem), e os olhos piscam. */
    @Test
    fun osRetratosPiscamEFalam() {
        for (quem in Retratos.comRetrato) {
            val parado = Retratos.de(quem)!!.pixels
            fun mudou(e: Expressao) = Retratos.de(quem, e)!!.pixels.indices.count { Retratos.de(quem, e)!!.pixels[it] != parado[it] }
            assertTrue(mudou(Expressao(boca = Boca.ABERTA)) in 2..220, "a boca de $quem: ${mudou(Expressao(boca = Boca.ABERTA))} pontos")
            // A Berta ri de olhos fechados: ela já pisca parada.
            if (quem != Personagem.BERTA) assertTrue(mudou(Expressao(fechados = true)) in 2..220, "os olhos de $quem: ${mudou(Expressao(fechados = true))} pontos")
        }
    }

    /** O retrato do herói vale para qualquer criação e qualquer equipamento. */
    @Test
    fun oHeroiTemRetratoDeQualquerJeito() {
        for (g in Genero.entries) for (penteado in Penteado.entries) for (roupa in RoupaInicial.entries) {
            val a = Aparencia("Caio", TomDePele.MORENA, CorDoCabelo.RUIVO, roupa, g, penteado)
            for (e in EXPRESSOES) conferir(Retratos.doHeroi(a, Equipamento.INICIAL, Regiao.VALE_DO_TRIGO, e), "$g $penteado $roupa")
        }
        for (g in Genero.entries) for (c in Conjunto.entries) for (tier in listOf(Tier.T1, Tier.T8)) {
            val a = Aparencia("Lia", TomDePele.CLARA, CorDoCabelo.LOIRO, RoupaInicial.ANDARILHO, g, Penteado.LONGO)
            conferir(Retratos.doHeroi(a, Equipamento.completo(c, tier, Arma.LANCA_DE_GUERRA), Regiao.VALE_DO_TRIGO), "$g com $c $tier")
        }
    }

    private fun conferir(r: Sprite, quem: String) {
        assertEquals(Retratos.LADO, r.largura, "largura do retrato de $quem")
        assertEquals(Retratos.LADO, r.altura, "altura do retrato de $quem")
        // O retrato tem fundo: nenhum ponto transparente.
        assertTrue(r.pixels.all { it ushr 24 == 0xFF }, "o retrato de $quem tem buracos")
    }

    @Test
    fun aHistoriaVaiDoPrologoAoEpilogo() {
        val historia = listOf(Parte.PROLOGO, Parte.ATO_I, Parte.ATO_II, Parte.ATO_III, Parte.ATO_IV, Parte.FINAL, Parte.EPILOGO)
        assertTrue(historia.all { it.abertura != null }, "Toda parte da história abre com uma frase da Crônica")
        assertEquals("prologo.acorda", Historia.cenas.first().id)
        assertEquals("prologo.partida", Historia.daParte(Parte.PROLOGO).last().id)
        assertEquals("epilogo.festa", Historia.daParte(Parte.EPILOGO).last().id)
        // As partes aparecem na ordem do jogo.
        val ordem = Historia.cenas.map { it.parte.ordinal }
        assertEquals(ordem.sorted(), ordem)
    }

    @Test
    fun asEscolhasDaHistoria() {
        fun escolhas(id: String) = Historia.cena(id).falas.flatMap { it.escolhas }
        assertEquals(listOf("Aceitar", "Recusar"), escolhas("prologo.bencao"))
        assertEquals(listOf("Aceitar", "Recusar"), escolhas("prologo.recusa"))
        assertEquals(listOf("Aceitar o ouro", "Recusar"), escolhas("ato2.mamrak"))
        assertEquals(listOf("Não", "NÃO"), escolhas("final.oferta"))
    }

    /** O teste das falas usa o pior nome que cabe na criação; um nome maior é cortado. */
    @Test
    fun oNomeDoHeroiTemNoMaximoDezLetras() {
        assertEquals("Bartolomeu", Aparencia("  Bartolomeuzinho ").nome)
        assertEquals(Aparencia.MAXIMO_DO_NOME, nomeMaisLargo.length)
        assertEquals("Lia", Aparencia("Lia").nome)
    }

    @Test
    fun oTextoTrocaONomeEOGenero() {
        assertEquals("Acorda, Lia!", Texto.montar("Acorda, {nome}!", "Lia", Genero.HEROINA))
        assertEquals("camponês", Texto.montar("{camponês|camponesa}", "Caio", Genero.HEROI))
        assertEquals("camponesa", Texto.montar("{camponês|camponesa}", "Lia", Genero.HEROINA))
        assertEquals("Minha nova rainha.", Texto.montar("{Meu novo rei|Minha nova rainha}.", "Lia", Genero.HEROINA))
        // A palavra embaralhada guarda a primeira e a última letra, troca o meio e treme com o quadro.
        val a = Texto.montar("A {~Deusa} olha.", "Caio", Genero.HEROI, quadro = 0)
        val b = Texto.montar("A {~Deusa} olha.", "Caio", Genero.HEROI, quadro = 1)
        val palavra = a.split(' ')[1]
        assertEquals('D', palavra.first())
        assertEquals('a', palavra.last())
        assertTrue(palavra.drop(1).dropLast(1).all { it in Texto.RUIDO })
        assertTrue(a != b)
        // Marcas erradas são apontadas.
        assertTrue(Texto.problemas("{nme}").isNotEmpty())
        assertTrue(Texto.problemas("{a|b|c}").isNotEmpty())
        assertTrue(Texto.problemas("sem fechar {nome").isNotEmpty())
        assertTrue(Texto.problemas("Tudo certo, {nome}. {Bem-vindo|Bem-vinda}!").isEmpty())
    }

    /**
     * Os chefes da apresentação antes da luta: as marcas das falas, as letras que as fontes desenham (o
     * posto vai na fonte pequena, em maiúsculas), os nomes iguais aos do elenco e os doze selos.
     */
    @Test
    fun chefes() {
        val erros = buildList {
            for (c in Chefe.entries) {
                for (e in Texto.problemas(c.fala)) add("${c.name}: $e")
                for (g in Genero.entries) {
                    val fala = Texto.montar(c.fala, nomeMaisLargo, g)
                    if ('{' in fala || '}' in fala || '|' in fala) add("${c.name} (${g.name}): sobrou marca em \"$fala\"")
                    for (ch in fala) if (!Fontes.normal.tem(ch)) add("${c.name}: a fonte não tem '$ch'")
                }
                val antes = c.antes
                val nomes = c.nome.uppercase() + c.titulo + (if (antes == null) "" else antes.nome.uppercase() + antes.titulo)
                for (ch in nomes) if (!Fontes.normal.tem(ch)) add("${c.name}: a fonte não tem '$ch'")
                for (ch in c.nomeDoPosto.uppercase() + (antes?.posto?.uppercase() ?: "")) {
                    if (!Fontes.mini.tem(ch)) add("${c.name}: a fonte pequena não tem '$ch'")
                }
                // Quem é do elenco (o Leonel) tem, no letreiro de antes da troca, o nome que tem na história.
                val doElenco = Personagem.entries.find { it.name == c.name }
                val nomeDeGente = antes?.nome ?: c.nome
                if (doElenco != null && doElenco.nome != nomeDeGente) add("${c.name}: no elenco é ${doElenco.nome}")
            }
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
        // Os selos: o Leonel luta pelo do Rhazor, que ele herdou. São 8 Altos Demônios, 4 Arquidemônios e o Rei.
        val selos = Chefe.entries.map { it.selo }.distinct()
        assertEquals(Chefe.RHAZOR, Chefe.LEONEL.selo)
        assertEquals(Chefe.entries.size - 1, selos.size)
        assertEquals(8, selos.count { it.posto == Posto.ALTO_DEMONIO })
        assertEquals(4, selos.count { it.posto == Posto.ARQUIDEMONIO })
        assertEquals(1, selos.count { it.posto == Posto.REI_DEMONIO })
        for (p in Pecado.entries) assertEquals(3, selos.count { it.pecado == p }, p.nome)
        for (c in Chefe.entries) assertEquals(c.selo.pecado, c.pecado, c.name)
        assertEquals("Alta Demônia da Ganância", Chefe.MIDRA.nomeDoPosto)
        assertEquals("Arquidemônia da Soberba", Chefe.LUCENDRA.nomeDoPosto)
    }
}
