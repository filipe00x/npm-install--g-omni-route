package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.CorpoDaLuta
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * O herói da luta é o mesmo desenho do mapa, em movimento: do tamanho dos moradores, com poucas cores, trocando de desenho
 * poucas vezes por segundo, com os pés no chão.
 */
class HeroiDaLutaTest {
    private fun aparencia(i: Int) = Aparencia(
        "Teste", TomDePele.entries[i % TomDePele.entries.size], CorDoCabelo.entries[i % CorDoCabelo.entries.size],
        RoupaInicial.entries[i % RoupaInicial.entries.size], Genero.entries[i % 2], Penteado.entries[i % Penteado.entries.size],
    )

    /** O corpo de número [i]: a arma dele, com a roupa do começo ou com um dos conjuntos. */
    private fun corpo(i: Int): CorpoDaLuta {
        val arma = Arma.entries[i % Arma.entries.size]
        val tier = if (arma.temTier) Tier.entries[i % Tier.entries.size] else Tier.T1
        val eq = if (i % 4 == 0) Equipamento(arma = Empunhada(arma, tier)) else Equipamento.completo(Conjunto.entries[i % Conjunto.entries.size], tier, arma)
        return CorpoDaLuta(aparencia(i), eq)
    }

    private fun opacos(f: Figura) = f.sprite.let { s -> (0 until s.altura).sumOf { y -> (0 until s.largura).count { x -> s[x, y] ushr 24 != 0 } } }

    private fun iguais(a: Figura, b: Figura): Boolean {
        if (a === b) return true
        val s = a.sprite
        val r = b.sprite
        if (s.largura != r.largura || s.altura != r.altura || a.pesX != b.pesX || a.pesY != b.pesY) return false
        return (0 until s.altura).all { y -> (0 until s.largura).all { x -> s[x, y] == r[x, y] } }
    }

    @Test
    fun todaArmaSeDesenhaEmTodosOsGolpesEGestos() {
        for (i in Arma.entries.indices) {
            val arma = Arma.entries[i]
            val c = corpo(i)
            val a = AtaqueDaArma.de(arma)
            val poses = ArrayList<PoseDaLuta>()
            for (vez in 1..3) Movimentos.golpe(a, vez).let { m -> for (q in 0..m.quadros.toInt() step 2) poses += m.em(q.toFloat()) }
            for (g in GestoDaLuta.entries) Movimentos.gesto(g, a.familia).let { m -> for (q in intArrayOf(0, g.contato, g.quadros - 1)) poses += m.em(q.toFloat()) }
            for (pose in poses) for (esquerda in listOf(false, true)) {
                val f = c.figura(pose, esquerda)
                assertTrue(opacos(f) > 150, "$arma: sumiu em $pose")
                // No ar, com os pés erguidos, a linha do chão fica um pouco abaixo do desenho.
                assertTrue(f.pesY in 0 until f.sprite.altura + 10 && f.pesX in 0 until f.sprite.largura, "$arma: os pés fora do desenho em $pose")
            }
        }
    }

    @Test
    fun oHeroiTemOTamanhoEAsCoresDoBonecoDoMapa() {
        for (i in Arma.entries.indices) {
            val arma = Arma.entries[i]
            val c = corpo(i)
            val f = c.figura(Movimentos.guarda(AtaqueDaArma.de(arma).familia))
            val s = f.sprite
            // O corpo, sem a arma: as colunas em volta dos pés.
            val linhas = (0 until s.altura).filter { y -> (maxOf(0, f.pesX - 4)..minOf(s.largura - 1, f.pesX + 4)).any { x -> s[x, y] ushr 24 != 0 } }
            val alto = f.pesY - linhas.first() + 1
            assertTrue(alto in 19..25, "$arma: $alto pixels de altura em guarda (o boneco do mapa tem 22)")
            val cores = (0 until s.altura).flatMap { y -> (0 until s.largura).map { x -> s[x, y] } }.filter { it ushr 24 != 0 }.toSet()
            assertTrue(cores.size <= 64, "$arma: ${cores.size} cores, com a arma e o contorno")
        }
    }

    @Test
    fun cadaGolpeTemPoucosDesenhos() {
        for (arma in Arma.entries) {
            val c = CorpoDaLuta(Aparencia("Teste"), Equipamento(arma = Empunhada(arma)))
            val a = AtaqueDaArma.de(arma)
            var trocas = 0
            var quadros = 0
            for (vez in 1..3) {
                val m = Movimentos.golpe(a, vez)
                quadros += m.quadros.toInt()
                for (q in 1 until m.quadros.toInt()) if (!iguais(c.figura(m.em(q - 1f)), c.figura(m.em(q.toFloat())))) trocas++
            }
            val porSegundo = trocas * 30f / quadros
            assertTrue(porSegundo <= 16f, "$arma: $porSegundo desenhos por segundo nos golpes")
        }
    }

    @Test
    fun oDesenhoParadoNaoTreme() {
        val c = corpo(3)
        val f = c.arma!!.let { AtaqueDaArma.de(it).familia }
        val trocas = (1..60).count { !iguais(c.figura(Movimentos.parado(f, (it - 1) / 30f)), c.figura(Movimentos.parado(f, it / 30f))) }
        assertTrue(trocas in 1..6, "$trocas desenhos em 2 s parado")
    }

    // ---- No chão do mapa ----------------------------------------------------------------------

    private fun campo(solo: Solo) = MapaRegiao("Teste", "", Terreno(20, 20, Array(400) { solo }), emptyList(), emptyList())

    @Test
    fun aSombraFicaNosPesEAGramaSoNasceNaGrama() {
        val f = corpo(1).figura(Movimentos.guarda(AtaqueDaArma.de(Arma.entries[1]).familia))
        for (solo in listOf(Solo.GRAMA, Solo.CALCADA, Solo.AREIA)) {
            val mapa = campo(solo)
            val chao = NoChaoDoMapa(mapa)
            val img = Imagem(120, 120)
            img.preencher(Cor.rgb(0x4C9E44))
            val limpo = img.pixels.copyOf()
            val p = Pincel(img)
            chao.sombra(p, f, 60, 60, esquerda = false)
            val escuros = img.pixels.indices.filter { img.pixels[it] != limpo[it] }
            assertTrue(escuros.size > 40, "$solo: sem sombra")
            assertTrue(escuros.all { it / 120 in 55..72 && it % 120 in 45..90 }, "$solo: a sombra saiu dos pés")
            assertTrue(escuros.all { Cor.verde(img.pixels[it]) <= 0x9E }, "$solo: a sombra clareou o chão")
            val antes = img.pixels.copyOf()
            chao.grama(p, 60, 60)
            val fios = img.pixels.indices.count { img.pixels[it] != antes[it] }
            assertEquals(solo == Solo.GRAMA, fios > 0, "$solo: $fios pixels de grama")
        }
    }

    @Test
    fun quemPassaNaFrenteTapaOHeroiMasASilhuetaDeleAparece() {
        val x = 10 * TILE + 8f
        val y = 10 * TILE + 8f
        fun tela(comMonstro: Boolean): Imagem {
            val h = Lutador("Teste", 10, Arma.ESPADA_LONGA.tipo, vidaMax = 999, magiaMax = 50, x = x, y = y, arma = Arma.ESPADA_LONGA)
            // O outro fica longe, para a luta não acabar.
            val m = listOf(Inimigo(Especie.JAVALI, if (comMonstro) x + 2f else x + 60f, y + 6f))
            val b = Batalha(campo(Solo.CALCADA), h, m, semente = 3, podeFugir = false)
            val botao = HabilidadeNoBotao("Teste", Interface.HABILIDADE_SIMPLES)
            val t = TelaLuta(b, Aparencia("Teste"), Equipamento(arma = Empunhada(Arma.ESPADA_LONGA)), "Espadachim", botao, botao, botao)
            val ap = Aparelho.celular(1080, 2400)
            val img = Imagem(ap.larguraEm(ap.escalaDaLuta), ap.alturaEm(ap.escalaDaLuta))
            repeat(12) {
                t.acompanhar(1f / 30f)
                img.pixels.fill(0)
                t.desenharMundo(Pincel(img), ap)
            }
            return img
        }
        val azul = Cor.rgb(0x9CB4E8)
        // A silhueta é a cor dela por cima do javali: quanto mais azul que vermelho, mais dela há no pixel.
        fun azuis(img: Imagem) = img.pixels.count { abs(Cor.azul(it) - Cor.azul(azul)) < 90 && Cor.azul(it) > Cor.vermelho(it) + 18 && Cor.azul(it) > Cor.verde(it) }
        val sozinho = azuis(tela(false))
        val tapado = azuis(tela(true))
        assertTrue(tapado > sozinho + 30, "a silhueta não apareceu: $sozinho e $tapado")
    }

    @Test
    fun aMagiaSaiDaPontaDaArma() {
        // A distância da ponta do cajado até a mão muda com a pose, e não some nunca.
        val c = CorpoDaLuta(Aparencia("Teste"), Equipamento(arma = Empunhada(Arma.CAJADO_DO_SOL)))
        val m = Movimentos.golpe(AtaqueDaArma.de(Arma.CAJADO_DO_SOL), 1)
        for (q in 0..m.quadros.toInt()) {
            val pose = m.em(q.toFloat())
            val mao = c.maoEm(pose)
            val ponta = c.pontaEm(pose, 1f)
            val d = abs(mao.x - ponta.x) + abs(mao.y - ponta.y)
            assertTrue(d.toFloat().roundToInt() in 5..26, "quadro $q: a ponta está a $d pixels da mão")
        }
    }
}
