package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HeroiTest {
    private fun opacos(s: Sprite) = s.pixels.count { it ushr 24 != 0 }
    private val marcadora = DesenhosDoHeroi.GEMA_MARCADORA.map { Cor.rgb(it) }.toSet()

    @Test
    fun heroiGrandeTemOTamanhoDoDesenho() {
        val s = Heroi.grande(Aparencia())
        assertEquals(Heroi.LARGURA, s.largura)
        assertEquals(Heroi.ALTURA, s.altura)
        assertTrue(opacos(s) > 500, "o herói saiu quase vazio")
    }

    @Test
    fun catalogoTem21ConjuntosE70ArmasDeClasse() {
        assertEquals(21, Conjunto.entries.size)
        for (l in LinhaDeArmadura.entries) assertEquals(7, Conjunto.entries.count { it.linha == l }, l.nome)
        for (t in TipoDeArma.entries) assertEquals(7, Arma.entries.count { it.tipo == t && it.temTier }, t.nome)
        assertEquals(71, Arma.entries.size)
    }

    /** O exportador já trocou o tronco com os pés das roupas iniciais, e o tronco sumia com botas. */
    @Test
    fun troncoFicaAcimaDosPes() {
        for (r in RoupaInicial.entries) assertTrue(r.tronco.y < r.pes.y, "${r.nome}: o tronco está abaixo dos pés")
        for (c in Conjunto.entries) {
            assertTrue(c.desenho.tronco.y < c.desenho.pesSimples.y, "${c.nome}: o tronco está abaixo dos pés")
        }
    }

    @Test
    fun botasSoMudamOsPes() {
        val botas = Vestido(Conjunto.CAVALEIRO, Tier.T2)
        // O contorno pode mudar 1 pixel acima das botas; acima disso, nada muda.
        val ate = Conjunto.CAVALEIRO.desenho.botas.y - 1
        for (r in RoupaInicial.entries) {
            val sem = Heroi.grande(Aparencia(roupa = r))
            val com = Heroi.grande(Aparencia(roupa = r), Equipamento(pes = botas))
            for (y in 0 until ate) for (x in 0 until Heroi.LARGURA) {
                assertEquals(sem[x, y], com[x, y], "${r.nome}: as botas mudaram o pixel ($x, $y)")
            }
        }
    }

    @Test
    fun peleECabeloTrocamTodasAsCoresPadrao() {
        val padrao = (DesenhosDoHeroi.PELE_PADRAO + DesenhosDoHeroi.CABELO_PADRAO).map { Cor.rgb(it) }.toSet()
        for (pt in Penteado.entries) {
            val s = Heroi.grande(Aparencia(pele = TomDePele.ESCURA, cabelo = CorDoCabelo.LOIRO, penteado = pt))
            assertTrue(s.pixels.none { it in padrao }, "${pt.nome}: sobrou cor de pele ou de cabelo padrão")
            assertTrue(s.pixels.any { it in TomDePele.ESCURA.rampa.map(Cor::rgb) }, "a pele escolhida não aparece")
            assertTrue(s.pixels.any { it in CorDoCabelo.LOIRO.rampa.map(Cor::rgb) }, "${pt.nome}: o cabelo escolhido não aparece")
        }
    }

    @Test
    fun generoEPenteadoMudamODesenho() {
        val desenhos = Genero.entries.flatMap { g ->
            Penteado.entries.map { pt -> Heroi.grande(Aparencia(genero = g, penteado = pt)).pixels.toList() }
        }
        assertEquals(desenhos.size, desenhos.toSet().size, "há gêneros ou penteados com o mesmo desenho")
    }

    @Test
    fun todaPecaETodaArmaComTierTemGema() {
        for (c in Conjunto.entries) {
            val d = c.desenho
            for ((nome, peca) in listOf("cabeça" to d.cabeca, "peito" to d.tronco, "botas" to d.botas, "capa" to d.capa)) {
                assertNotNull(peca.gema, "${c.nome}: $nome sem gema")
            }
        }
        for (a in Arma.entries) {
            if (a.temTier) assertNotNull(a.peca.gema, "${a.nome} sem gema") else assertNull(a.peca.gema, "${a.nome} com gema")
        }
    }

    @Test
    fun cadaTierPintaAGemaComAsSuasCores() {
        for (c in Conjunto.entries) {
            val desenhos = Tier.entries.map { t -> Heroi.grande(Aparencia(), Equipamento.completo(c, t)) }
            for ((t, s) in Tier.entries.zip(desenhos)) {
                assertTrue(s.pixels.none { it in marcadora }, "${c.nome} ${t.nome}: sobrou cor da gema marcadora")
                assertTrue(s.pixels.any { it == Cor.rgb(t.rampa[2]) }, "${c.nome} ${t.nome}: a gema não tem a cor do tier")
            }
            assertEquals(Tier.entries.size, desenhos.map { it.pixels.toList() }.toSet().size, "${c.nome}: há tiers iguais")
        }
    }

    @Test
    fun soOsTiers7e8Brilham() {
        val branco = Cor.rgb(0xFFFFFF)
        fun brancos(t: Tier) = Heroi.grande(Aparencia(), Equipamento.completo(Conjunto.CAVALEIRO, t, Arma.ESPADA_LONGA))
            .pixels.count { it == branco }
        val semBrilho = brancos(Tier.T6)
        assertEquals(semBrilho, brancos(Tier.T1), "um tier baixo brilhou")
        assertTrue(brancos(Tier.T7) > semBrilho, "o T7 não brilhou")
        assertTrue(brancos(Tier.T8) > brancos(Tier.T7), "o T8 não brilhou mais que o T7")
    }

    @Test
    fun cadaArmaApareceNoDesenho() {
        val semArma = Heroi.grande(Aparencia()).pixels.toList()
        val desenhos = Arma.entries.map { a ->
            Heroi.grande(Aparencia(), Equipamento(arma = Empunhada(a, Tier.T3))).pixels.toList().also {
                assertNotEquals(semArma, it, a.nome)
            }
        }
        assertEquals(desenhos.size, desenhos.toSet().size, "há armas com o mesmo desenho")
    }

    @Test
    fun heroiDoMapaMudaComARoupaEComOPeito() {
        val desenhos = RoupaInicial.entries.map { Heroi.noMapa(Aparencia(roupa = it)).pixels.toList() } +
            listOf(Conjunto.CAVALEIRO, Conjunto.RASTREADOR).map { Heroi.noMapa(Aparencia(), Equipamento(peito = Vestido(it))).pixels.toList() }
        assertEquals(desenhos.size, desenhos.toSet().size)
    }

    @Test
    fun cadaPecaDeCadaConjuntoMudaOHeroiDoMapa() {
        val base = Heroi.noMapa(Aparencia(), Equipamento()).pixels.toList()
        for (c in Conjunto.entries) {
            val v = Vestido(c)
            for ((parte, eq) in listOf(
                "cabeça" to Equipamento(cabeca = v), "peito" to Equipamento(peito = v),
                "botas" to Equipamento(pes = v), "capa" to Equipamento(capa = v),
            )) {
                assertNotEquals(base, Heroi.noMapa(Aparencia(), eq).pixels.toList(), "${c.nome}: $parte")
            }
        }
        val completos = Conjunto.entries.map { Heroi.noMapa(Aparencia(), Equipamento.completo(it)).pixels.toList() }
        assertEquals(completos.size, completos.toSet().size, "há conjuntos iguais no mapa")
    }

    @Test
    fun heroiDoMapaMostraPenteadoGeneroEArma() {
        val penteados = Penteado.entries.map { Heroi.noMapa(Aparencia(penteado = it)).pixels.toList() }
        assertEquals(penteados.size, penteados.toSet().size, "há penteados iguais no mapa")
        assertNotEquals(
            Heroi.noMapa(Aparencia()).pixels.toList(),
            Heroi.noMapa(Aparencia(genero = Genero.HEROINA)).pixels.toList(),
        )
        val armas = TipoDeArma.entries.map { t ->
            Heroi.noMapa(Aparencia(), Equipamento(arma = Empunhada(Arma.entries.first { it.tipo == t && it.temTier }))).pixels.toList()
        } + listOf(Heroi.noMapa(Aparencia()).pixels.toList())
        assertEquals(armas.size, armas.toSet().size, "há armas iguais no mapa")
    }

    @Test
    fun capaceteEscondeOCabeloDoMapa() {
        // Com o elmo fechado do Cavaleiro, o penteado só aparece abaixo da cabeça (o longo, nos ombros).
        val elmo = Equipamento(cabeca = Vestido(Conjunto.CAVALEIRO))
        assertEquals(
            Heroi.noMapa(Aparencia(penteado = Penteado.ESPETADO), elmo).pixels.toList(),
            Heroi.noMapa(Aparencia(penteado = Penteado.COQUE), elmo).pixels.toList(),
        )
        assertNotEquals(
            Heroi.noMapa(Aparencia(penteado = Penteado.ESPETADO), elmo).pixels.toList(),
            Heroi.noMapa(Aparencia(penteado = Penteado.LONGO), elmo).pixels.toList(),
        )
    }
}
