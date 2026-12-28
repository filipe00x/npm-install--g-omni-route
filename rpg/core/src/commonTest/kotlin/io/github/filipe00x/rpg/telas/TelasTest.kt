package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Exploracao
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Desenha todas as telas em relógios e celulares de vários tamanhos. */
class TelasTest {
    private val relogios = listOf(Aparelho.relogio(480), Aparelho.relogio(438), Aparelho.relogio(396))
    private val celulares = listOf(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 2340, barraDeStatusPx = 80, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
        Aparelho.celular(1080, 2640, barraDeStatusPx = 63, barraDeGestosPx = 48),
    )

    private val aparencia = Aparencia("Teste")
    private val ficha = Ficha("Teste", nivel = 1, vida = 20, vidaMax = 20, magia = 10, magiaMax = 10)
    private val heroiNoMapa = HeroiNoMapa(11, 8, Heroi.noMapa(aparencia))

    private fun desenhar(ap: Aparelho, tela: (Pincel) -> Unit): Imagem {
        val img = Imagem(ap.largura, ap.altura)
        tela(Pincel(img))
        return img
    }

    /** No celular, nada pode ficar sem desenhar: nem um canto do campo fora do chão. */
    private fun assertTudoDesenhado(img: Imagem, oQue: String, ap: Aparelho) {
        val vazios = img.pixels.count { it ushr 24 != 0xFF }
        assertTrue(vazios == 0, "$oQue em ${ap.nome}: $vazios pixels sem desenho")
    }

    /**
     * A luta no terreno, jogada pelo piloto do começo à vitória, desenhada a cada meio segundo em todos os
     * aparelhos: com os avisos no chão, o fogo, os tiros, os números e a janela da vitória. No celular, o
     * painel de baixo cobre a faixa dele inteira.
     */
    @Test
    fun lutaEmTodosOsAparelhos() {
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 400, magiaMax = 15, x = 200f, y = 252f, recargaPeito = 12f)
        val monstros = listOf(
            Inimigo(Especie.JAVALI, 200f, 200f),
            Inimigo(Especie.DIABRETE, 264f, 312f),
            Inimigo(Especie.ESPANTALHO, 280f, 345.6f, dormindo = true),
        )
        val b = Batalha(ValeDoTrigo.mapa, heroi, monstros, zonaX = 236f, zonaY = 292f, semente = 3)
        val piloto = Piloto(listOf(Piloto.Ordem(0f, especie = Especie.JAVALI), Piloto.Ordem(4f, especie = Especie.ESPANTALHO)))
        val botao = HabilidadeNoBotao("Teste", Interface.ARMADURA)
        val tela = TelaLuta(b, aparencia, Equipamento(), "Espadachim", botao, botao, botao, botao)
        var passo = 0
        var depois = 0
        while (depois < 30 && b.tempo < 30f && !b.fugiu && b.heroi.vivo) {
            b.passo(1f / 30, piloto.comando(b))
            tela.acompanhar(1f / 30)
            if (b.vitoria) depois++
            if (passo++ % 15 != 0) continue
            for (ap in relogios + celulares) {
                val mundo = Imagem(ap.larguraEm(ap.escalaDaLuta), ap.alturaEm(ap.escalaDaLuta))
                tela.desenharMundo(Pincel(mundo), ap)
                val interfaceDaLuta = Imagem(ap.largura, ap.altura)
                tela.desenhar(Pincel(interfaceDaLuta, camada = true), ap)
                if (!ap.redondo) {
                    val y0 = ap.altura - ap.margemBase - PAINEL_DA_LUTA
                    // O mundo vai do alto da tela até o painel, sem faixa vazia.
                    val pretos = (0..ap.yNoMundo(y0, ap.escalaDaLuta)).sumOf { y -> (0 until mundo.largura).count { x -> mundo[x, y] == 0 } }
                    assertEquals(0, pretos, "o mundo da luta tem buracos em ${ap.nome}")
                    val vazios = (y0 until ap.altura).sumOf { y -> (0 until ap.largura).count { x -> interfaceDaLuta[x, y] ushr 24 != 0xFF } }
                    assertEquals(0, vazios, "o painel da luta tem buracos em ${ap.nome}")
                }
            }
        }
        // As duas camadas juntas saem do tamanho físico da tela.
        for (ap in relogios + celulares) {
            val img = tela.compor(ap)
            assertEquals(ap.larguraPx, img.largura)
            assertEquals(ap.alturaPx, img.altura)
        }
    }

    @Test
    fun criacao() {
        for (ap in relogios + celulares) for (c in CampoDaCriacao.entries) {
            val img = desenhar(ap) { TelaCriacao(aparencia, c).desenhar(it, ap) }
            if (!ap.redondo) assertTudoDesenhado(img, "Criação", ap)
        }
    }

    /**
     * O mapa com o herói andando livre, no meio da vila, nos cantos e na beira do mapa, com moradores e
     * bandos: o mundo cobre a tela inteira (a mata cerca o mapa) e a interface cabe por cima. A fala de
     * um morador aparece por cima do mapa.
     */
    @Test
    fun mapaLivreEDialogo() {
        val mapa = ValeDoTrigo.mapa
        val andar = Andar.de(Heroi.andandoNoMapa(aparencia))
        val lugares = listOf(mapa.inicio, 0 to 0, 59 to 43, 0 to 43, 59 to 0, 20 to 22)
        for ((c, l) in lugares) {
            val ex = Exploracao(mapa, Campo.de(mapa), c, l)
            ex.espalharBandos(Bandos.DO_VALE, mapa.niveisDasZonas, 0)
            repeat(20) { ex.atualizar(0.05f) }
            val tela = TelaExploracao(ex, andar) { andar }
            tela.ficha = ficha
            for (ap in relogios + celulares) {
                val mundo = Imagem(ap.larguraDoMundo, ap.alturaDoMundo)
                tela.desenharMundo(Pincel(mundo), ap)
                assertTudoDesenhado(mundo, "O mapa em $c, $l", ap)
                tela.desenhar(Pincel(Imagem(ap.largura, ap.altura), camada = true), ap)
            }
        }
        for (ap in relogios + celulares) {
            val fala = desenhar(ap) {
                TelaDialogo(ValeDoTrigo.mapa, heroiNoMapa, "Deusa", Personagens.RETRATO_DEUSA, "Olá.", "Prólogo").desenhar(it, ap)
            }
            if (!ap.redondo) assertTudoDesenhado(fala, "Diálogo", ap)
            // Sem a cena, a fala deixa o mapa aparecer em cima, e só a janela dela fica desenhada.
            val solta = Imagem(ap.largura, ap.altura)
            TelaDialogo(ValeDoTrigo.mapa, heroiNoMapa, "Vó Ume", null, "Oi.", "", semCena = true).desenhar(Pincel(solta, camada = true), ap)
            assertTrue(solta.pixels.any { it ushr 24 == 0 }, "A fala sem cena cobriu o mapa todo em ${ap.nome}")
            assertTrue(solta.pixels.any { it ushr 24 == 0xFF }, "A fala sem cena não desenhou nada em ${ap.nome}")
        }
    }

    /**
     * Todas as falas da história, com o retrato de quem fala (ou sem retrato), em cada luz e em cada
     * página, desenhadas em todos os aparelhos. No celular, a tela fica inteira desenhada.
     */
    @Test
    fun dialogosDaHistoria() {
        val heroina = Aparencia("Lia", genero = Genero.HEROINA)
        var n = 0
        for (cena in Historia.cenas) for (fala in cena.falas) {
            val luz = Luz.entries[n++ % Luz.entries.size]
            for (ap in relogios + celulares) {
                val primeira = TelaDialogo.daFala(ValeDoTrigo.mapa, heroiNoMapa, fala, heroina, cena.parte.titulo, luz = luz)
                val paginas = primeira.paginas(ap)
                // As escolhas aparecem uma vez cada, na ordem, no fim da fala.
                val opcoes = paginas.flatten().filter { it.opcao >= 0 }.map { it.opcao }
                assertEquals(fala.escolhas.indices.toList(), opcoes, "escolhas de ${cena.id} em ${ap.nome}")
                for (pg in paginas.indices) {
                    val tela = TelaDialogo.daFala(ValeDoTrigo.mapa, heroiNoMapa, fala, heroina, cena.parte.titulo, pagina = pg, luz = luz)
                    val img = desenhar(ap) { tela.desenhar(it, ap) }
                    if (!ap.redondo) assertTudoDesenhado(img, "Fala de ${cena.id}", ap)
                }
            }
        }
    }

    /** Toda habilidade e toda ult têm um símbolo, e os três botões de uma arma nunca se confundem. */
    @Test
    fun cadaHabilidadeTemOSeuIcone() {
        val nomes = mutableSetOf<String>()
        for (t in TipoDeArma.entries) for (h in Habilidades.daClasse(t)) {
            nomes += h.nome
            assertNotNull(IconesDasHabilidades.simboloDe(h), "Sem ícone: ${h.nome}")
        }
        for (a in Arma.entries) {
            val tres = listOf(Habilidades.daArma(a).simples, Habilidades.daArma(a).forte, Habilidades.ultDa(a))
            nomes += tres.map { it.nome }
            assertEquals(3, tres.map { assertNotNull(IconesDasHabilidades.simboloDe(it), "Sem ícone: ${it.nome}") }.toSet().size, "Ícones repetidos em ${a.nome}")
            for (h in tres) assertTrue(IconesDasHabilidades.de(h).largura <= 15, h.nome)
        }
        for (n in IconesDasHabilidades.comIconeProprio) assertTrue(n in nomes, "Ícone de uma habilidade que não existe: $n")
    }

    /**
     * A montagem para a luta: todas as abas de todas as classes, com a proficiência baixa (opções com
     * cadeado) e alta, com e sem peito, e a página da descrição no relógio.
     */
    @Test
    fun habilidadesEmTodosOsAparelhos() {
        for (tipo in TipoDeArma.entries) {
            val arma = Arma.entries.first { it.tipo == tipo && it != Arma.FORCADO }
            for (comPeito in listOf(true, false)) {
                val eq = Equipamento(
                    peito = if (comPeito) Vestido(Conjunto.CAVALEIRO, Tier.T4) else null,
                    arma = Empunhada(arma, Tier.T4),
                )
                for (prof in listOf(1, 10)) for (e in EspacoDaMontagem.entries) {
                    val tela0 = TelaHabilidades(aparencia, eq, prof, Montagem.DA_ARMA, e, 0)
                    for (i in if (tela0.opcoes.isEmpty()) listOf(0) else tela0.opcoes.indices) {
                        val tela = TelaHabilidades(aparencia, eq, prof, Montagem.DA_ARMA, e, i)
                        for (ap in celulares) {
                            assertTudoDesenhado(desenhar(ap) { tela.desenhar(it, ap) }, "Habilidades", ap)
                            assertTrue(tela.alturaDaCena(ap) >= 130, "A cena das habilidades ficou baixa demais em ${ap.nome}: ${tela.alturaDaCena(ap)}")
                        }
                        for (ap in relogios) {
                            desenhar(ap) { tela.desenhar(it, ap) }
                            desenhar(ap) { TelaHabilidades(aparencia, eq, prof, Montagem.DA_ARMA, e, i, detalhes = true).desenhar(it, ap) }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun habilidadesMostraOQueAProficienciaLibera() {
        val eq = Equipamento(arma = Empunhada(Arma.ESPADA_LONGA, Tier.T4))
        val m = Montagem.DA_ARMA
        // A da própria arma vem primeiro, sempre liberada, e é a que está em uso até o jogador escolher outra.
        val fortes = TelaHabilidades(aparencia, eq, 6, m, EspacoDaMontagem.FORTE, 0).opcoes
        assertEquals(Habilidades.daArma(Arma.ESPADA_LONGA).forte.nome, fortes.first().nome)
        assertEquals(listOf(true, true, true, false), fortes.map { it.liberada })
        assertEquals(listOf(true, false, false, false), fortes.map { it.emUso })
        val daClasse = Montagem(forte = Habilidades.fortes(TipoDeArma.ESPADA)[1])
        assertEquals(listOf(false, false, true, false), TelaHabilidades(aparencia, eq, 6, daClasse, EspacoDaMontagem.FORTE, 0).opcoes.map { it.emUso })
        // Se a proficiência ainda não libera a escolhida, vale a da arma.
        assertEquals(listOf(true, false, false, false), TelaHabilidades(aparencia, eq, 1, daClasse, EspacoDaMontagem.FORTE, 0).opcoes.map { it.emUso })
        // Sem peito, a aba do peito fica vazia; sem arma, a ult é a do forcado.
        assertTrue(TelaHabilidades(aparencia, eq, 6, m, EspacoDaMontagem.PEITO, 0).opcoes.isEmpty())
        val semArma = TelaHabilidades(aparencia, Equipamento(), 1, Montagem.DA_ARMA, EspacoDaMontagem.ULT, 0)
        assertEquals(Habilidades.ultDa(Arma.FORCADO).nome, semArma.opcoes.single().nome)
    }

    private val equipamento = Equipamento(
        peito = Vestido(Conjunto.CAVALEIRO, Tier.T4),
        pes = Vestido(Conjunto.BATEDOR, Tier.T2),
        arma = Empunhada(Arma.ESPADA_LONGA, Tier.T4),
    )

    private fun loja(
        secao: SecaoDaLoja, grupo: Int, selecionado: Int, detalhes: Boolean = false,
        regiao: Regiao = Regiao.MONTES_DE_FERRO, nivel: Int = 13, dom: Int = 0,
    ) = TelaLoja(Loja(regiao), aparencia, equipamento, nivel, ouro = 2400, secao, grupo, selecionado, detalhes, dom)

    @Test
    fun lojaEmTodosOsAparelhos() {
        for (ap in relogios + celulares) {
            for (s in SecaoDaLoja.entries) {
                // A peça de peito do cavaleiro já está vestida: a lista mostra "equipado".
                val img = desenhar(ap) { loja(s, 1, 1).desenhar(it, ap) }
                if (!ap.redondo) assertTudoDesenhado(img, "Loja", ap)
                if (ap.redondo) desenhar(ap) { loja(s, 1, 1, detalhes = true, nivel = 2).desenhar(it, ap) }
            }
        }
    }

    @Test
    fun lojaMostraTodasAsPecasDeTodasAsCidades() {
        val relogio = relogios[1]
        val celular = celulares[3]
        for (s in SecaoDaLoja.entries) {
            val grupos = if (s == SecaoDaLoja.ARMAS) 10 else 7
            for (g in 0 until grupos) {
                val total = loja(s, g, 0).itens.size
                assertEquals(if (s == SecaoDaLoja.ARMAS) 7 else 4, total)
                for (i in 0 until total) {
                    desenhar(relogio) { loja(s, g, i).desenhar(it, relogio) }
                    desenhar(relogio) { loja(s, g, i, detalhes = true).desenhar(it, relogio) }
                    desenhar(celular) { loja(s, g, i).desenhar(it, celular) }
                    // Nas armas, as quatro coisas que ela dá: uma página para cada no relógio e um botão no celular.
                    if (s == SecaoDaLoja.ARMAS) for (dom in 1 until TelaLoja.DONS_DA_ARMA) {
                        desenhar(relogio) { loja(s, g, i, detalhes = true, dom = dom).desenhar(it, relogio) }
                        assertTudoDesenhado(desenhar(celular) { loja(s, g, i, dom = dom).desenhar(it, celular) }, "Loja ($dom)", celular)
                    }
                }
            }
        }
        // Cada cidade tem o seu vendedor, o seu tier e as cores do seu interior.
        for (r in Regiao.COM_CIDADE) {
            assertTudoDesenhado(desenhar(celular) { loja(SecaoDaLoja.TECIDO, 3, 2, regiao = r).desenhar(it, celular) }, "Loja de ${r.cidade}", celular)
            for (ap in relogios) desenhar(ap) { loja(SecaoDaLoja.ARMAS, r.ordinal, 0, regiao = r).desenhar(it, ap) }
        }
    }

    /**
     * A apresentação de cada chefe, em todos os aparelhos e em vários instantes: no escuro, com o selo, na
     * silhueta, no clarão, no tranco, no letreiro (abrindo, aberto e, no relógio, fechando), na fala e no
     * fim. No celular, nada fica sem desenhar. O letreiro cabe (no Watch8, com o nome ampliado) e a fala
     * cabe na caixa, com o nome de herói mais largo.
     */
    @Test
    fun apresentacaoDosChefes() {
        val f = Fontes.normal
        val nomeLargo = ('A'..'Z').maxBy { f.glifo(it).largura } +
            ('a'..'z').maxBy { f.glifo(it).largura }.toString().repeat(Aparencia.MAXIMO_DO_NOME - 1)
        val tempos = listOf(0f, 0.3f, 0.7f, 1.06f, 1.2f, 1.5f, 2.4f, 2.85f, 3.15f, 3.6f, 4.5f, 9f)
        val erros = mutableListOf<String>()
        for (chefe in Chefe.entries) {
            for (ap in relogios + celulares) {
                for (t in tempos) {
                    val img = desenhar(ap) { p -> TelaDoChefe(chefe, aparencia, t).desenhar(p, ap) }
                    if (!ap.redondo) assertTudoDesenhado(img, "A apresentação de ${chefe.nome} em $t s", ap)
                }
                for (e in TelaDoChefe.problemasDoLetreiro(chefe, ap)) erros += "${chefe.nome} em ${ap.nome}: $e"
                for (g in Genero.entries) {
                    val fala = TelaDoChefe(chefe, Aparencia(nomeLargo, genero = g), 0f).fala
                    val linhas = TelaDoChefe.linhasDaFala(fala, ap)
                    val maximo = if (ap.redondo) TelaDoChefe.LINHAS_DA_FALA_NO_RELOGIO else TelaDoChefe.LINHAS_DA_FALA_NO_CELULAR
                    if (linhas > maximo) erros += "A fala de ${chefe.nome} (${g.name}) tem $linhas linhas em ${ap.nome}"
                }
            }
            for (ap in relogios.take(2)) {
                if (TelaDoChefe.fatorDoNome(chefe, ap) != 2) erros += "O nome de ${chefe.nome} não vai ampliado em ${ap.nome}"
            }
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
        // No celular comum, o chefe vai ampliado; no de 16:9, mais baixo, no tamanho normal.
        assertEquals(2, TelaDoChefe.zoomNoCelular(celulares[0]))
        assertEquals(1, TelaDoChefe.zoomNoCelular(celulares[2]))
    }

    /**
     * Quem troca de letreiro (o Leonel) mostra o de antes por um tempo, racha e troca, e o letreiro de
     * demônio ainda fica um segundo antes da fala, que espera por ele. Os outros não esperam nada.
     */
    @Test
    fun oLetreiroQueTrocaDaTempoDeLer() {
        val quemTroca = Chefe.entries.filter { it.antes != null }
        assertEquals(listOf(Chefe.LEONEL), quemTroca)
        assertTrue(TelaDoChefe.RACHA >= TelaDoChefe.INICIO_DO_LETREIRO + TelaDoChefe.ABRE_O_LETREIRO + 0.8f)
        for (chefe in Chefe.entries) {
            val tela = TelaDoChefe(chefe, aparencia, 0f)
            if (chefe.antes == null) {
                assertEquals(TelaDoChefe.INICIO_DA_FALA, tela.inicioDaFala, chefe.nome)
            } else {
                assertTrue(TelaDoChefe.QUEBRA > TelaDoChefe.RACHA)
                assertTrue(TelaDoChefe.QUEBRA + 1f <= tela.inicioDaFala - TelaDoChefe.FECHA_O_LETREIRO, chefe.nome)
            }
        }
        // O letreiro muda mesmo: antes e depois da troca, o desenho da faixa é outro.
        val ap = celulares[0]
        val antes = desenhar(ap) { p -> TelaDoChefe(Chefe.LEONEL, aparencia, 2.4f).desenhar(p, ap) }
        val depois = desenhar(ap) { p -> TelaDoChefe(Chefe.LEONEL, aparencia, 4.5f).desenhar(p, ap) }
        val diferentes = antes.pixels.indices.count { antes.pixels[it] != depois.pixels[it] }
        assertTrue(diferentes > antes.pixels.size / 4, "só $diferentes pixels mudaram na troca")
    }

    /** A apresentação termina com o aviso de tocar para lutar, e um toque antes disso pula para lá. */
    @Test
    fun apresentacaoTerminaNoToqueParaLutar() {
        for (chefe in Chefe.entries) {
            val fim = TelaDoChefe.duracao(chefe, aparencia)
            assertTrue(fim > TelaDoChefe.INICIO_DA_FALA && fim < 8f, "${chefe.nome}: $fim s")
            assertTrue(!TelaDoChefe(chefe, aparencia, fim - 0.05f).prontaParaLutar)
            assertTrue(TelaDoChefe(chefe, aparencia, fim).prontaParaLutar)
        }
    }
}
