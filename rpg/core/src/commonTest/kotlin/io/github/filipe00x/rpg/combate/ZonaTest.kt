package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Encontro
import io.github.filipe00x.rpg.jogo.Encontros
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotoesDoRelogio
import io.github.filipe00x.rpg.telas.PAINEL_DA_LUTA
import io.github.filipe00x.rpg.telas.TelaLuta
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A zona da luta cabe na tela (o adendo F): ela tem o mesmo raio em todo aparelho, a câmera mostra ela inteira,
 * longe dos botões e do alvo, e nada passa da borda dela: nem quem luta, nem os tiros, nem as marcas.
 */
class ZonaTest {
    private val relogios = listOf(Aparelho.relogio(396), Aparelho.relogio(438), Aparelho.relogio(450), Aparelho.relogio(480))
    private val celulares = listOf(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 2340, barraDeStatusPx = 80, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
        Aparelho.celular(1080, 2640, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 120, barraDeGestosPx = 60),
    )

    /** Os pontos da borda da zona, na imagem do mundo, de grau em grau. */
    private fun bordaDaZona(ap: Aparelho): List<Pair<Float, Float>> {
        val (cx, cy) = TelaLuta.centroDaZona(ap)
        return (0 until 360).map { g ->
            val a = g * PI.toFloat() / 180f
            (cx + cos(a) * Batalha.ZONA) to (cy + sin(a) * Batalha.ZONA * Aviso.ACHATAMENTO)
        }
    }

    @Test
    fun aZonaEAMesmaEmTodoAparelho() {
        assertEquals(72f, Batalha.ZONA)
        // No relógio de 44 mm, o centro fica 10% do raio acima do meio: y = 108 no mundo de 240.
        assertEquals(120f to 108f, TelaLuta.centroDaZona(Aparelho.relogio(480)))
        assertEquals(98.55f, TelaLuta.centroDaZona(Aparelho.relogio(438)).second, 0.01f)
    }

    @Test
    fun noRelogioAZonaComACabecaCabeNoCirculoLongeDosBotoesEDoAlvo() {
        for (ap in relogios) {
            // Da interface para o mundo do relógio.
            val s = ap.escala.toFloat() / ap.escalaDoMundo
            val meio = ap.larguraPx / 2f / ap.escalaDoMundo
            // O círculo à vista, sem a borda da vida e da magia (6 pixels da interface).
            val visivel = (ap.largura / 2f - 6f) * s
            val b = BotoesDoRelogio(ap)
            // Cada botão, com a área do toque (um pouco maior que o desenho).
            val botoes = listOf(
                Triple(b.simples, b.raio + 2, "simples"),
                Triple(b.forte, b.raio + 2, "forte"),
                Triple(b.esquiva, b.raio + 4, "esquiva"),
                Triple(b.ult, b.raio + 3, "ult"),
                Triple(b.peito, b.raio + 2, "peito"),
                Triple(b.pocao, b.raioDaPocao + 2, "poção"),
            )
            // As 2 cargas da esquiva, em cima dela: 3 × 5 pixels cada uma.
            val cargas = listOf(-4, 4).map { dx -> b.esquiva.first + dx to b.esquiva.second - (b.raio + 2) - 4 }
            for ((x, y) in bordaDaZona(ap)) {
                for ((px, py) in listOf(x to y, x to y - TelaLuta.CABECA)) {
                    val d = sqrt((px - meio) * (px - meio) + (py - meio) * (py - meio))
                    assertTrue(d <= visivel, "$ap: a zona sai do círculo em ($px, $py)")
                    // Na linha da interface, dentro da parte que aparece, longe da borda das barras.
                    val meiaLargura = ap.meiaLarguraVisivel((py / s).toInt()) - 6
                    assertTrue(abs(px / s - ap.largura / 2f) <= meiaLargura, "$ap: a zona sai da linha em ($px, $py)")
                }
                for ((centro, raio, nome) in botoes) {
                    val bx = (centro.first + 0.5f) * s
                    val by = (centro.second + 0.5f) * s
                    val d = sqrt((x - bx) * (x - bx) + (y - by) * (y - by))
                    assertTrue(d > raio * s, "$ap: a zona toca no botão $nome em ($x, $y)")
                }
                for ((cx, cy) in cargas) {
                    val fora = x < (cx - 2) * s || x > (cx + 2) * s || y < (cy - 3) * s || y > (cy + 3) * s
                    assertTrue(fora, "$ap: a zona toca nas cargas da esquiva em ($x, $y)")
                }
            }
            // O alvo no alto: com o nome mais comprido, a caixa (e o contorno dela) fica acima da zona.
            val topoDaZona = TelaLuta.centroDaZona(ap).second - Batalha.ZONA * Aviso.ACHATAMENTO
            for (e in Especie.entries) for (nivel in listOf(1, 30, 355, 1000)) {
                val c = TelaLuta.caixaDoAlvo(ap, e.nome.uppercase(), "NV$nivel")
                val baixo = (c.y + TelaLuta.ALTURA_DA_CAIXA_DO_ALVO + 1) * s
                assertTrue(baixo < topoDaZona, "$ap: a caixa de ${c.nome} NV$nivel desce até a zona ($baixo)")
                assertTrue(c.y >= 1, "$ap: a caixa do alvo sai da tela")
            }
        }
        // Nos relógios de 40 e 44 mm, o nome curto e o nível de 4 dígitos cabem inteiros.
        for (ap in listOf(Aparelho.relogio(438), Aparelho.relogio(480))) {
            assertEquals("ESPANTALHO", TelaLuta.caixaDoAlvo(ap, "ESPANTALHO POSSUÍDO", "NV1000").nome)
        }
    }

    @Test
    fun noCelularAZonaComACabecaFicaEntreOAlvoEOPainel() {
        for (ap in celulares) {
            val em = ap.escalaDaLuta
            val topo = ap.yNoMundo(ap.margemTopo + Aparelho.TOPO_DA_LUTA, em)
            val painel = ap.yNoMundo(ap.altura - ap.margemBase - PAINEL_DA_LUTA, em)
            for ((x, y) in bordaDaZona(ap)) {
                assertTrue(x in 2f..ap.larguraPx / em - 2f, "$ap: a zona sai pelos lados em x = $x")
                assertTrue(y < painel - 1f, "$ap: a zona entra no painel em y = $y")
                assertTrue(y - TelaLuta.CABECA > topo, "$ap: a cabeça passa do alvo em y = $y")
            }
            // A luta fica bem maior que o mapa, e nunca menor que a interface dos celulares comuns.
            assertTrue(em > ap.escalaDoMundo, "$ap: a câmera da luta não chega perto")
            assertTrue(2f * Batalha.ZONA * em >= ap.larguraPx * 0.75f, "$ap: a zona enche pouco a largura da tela")
        }
        // No celular de 1080 × 2400, 7 vezes: a zona de 144 pixels vai quase de lado a lado.
        assertEquals(7, Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48).escalaDaLuta)
    }

    @Test
    fun pertoDaBordaDoMapaEDaAguaAZonaAchaUmLugarLivre() {
        val campo = Campo.de(ValeDoTrigo.mapa)
        val largura = campo.colunas * TILE
        val altura = campo.linhas * TILE
        val inicios = listOf(
            // Nos cantos do mapa (o de cima, à esquerda, é a vila: a luta fica na beira dela) e nas bordas.
            4f to 200f, largura - 4f to 4f, 4f to altura - 4f, largura - 4f to altura - 4f,
            480f to 4f, 480f to altura - 4f, 4f to 352f, largura - 4f to 352f,
            // Na beira do rio, da lagoa e do lago de baixo.
            23.5f * TILE to 14.5f * TILE, 45.5f * TILE to 18.5f * TILE, 48.5f * TILE to 15.5f * TILE,
            52.5f * TILE to 18.5f * TILE, 29.5f * TILE to 40.5f * TILE, 15.5f * TILE to 9.5f * TILE,
        )
        for ((x, y) in inicios) {
            val (cx, cy) = Batalha.centroDaZona(campo, x, y, Batalha.ZONA)
            val bloqueado = Batalha.bloqueio(campo, cx, cy, Batalha.ZONA)
            assertTrue(bloqueado <= Batalha.BLOQUEIO_MAXIMO, "em ($x, $y), a zona ficou ${bloqueado * 100}% bloqueada")
            assertTrue(cx - Batalha.ZONA >= 0f && cx + Batalha.ZONA <= largura, "em ($x, $y), a zona sai do mapa")
            assertTrue(cy - Batalha.ZONA * Aviso.ACHATAMENTO >= 0f && cy + Batalha.ZONA * Aviso.ACHATAMENTO <= altura)
        }
    }

    @Test
    fun oHeroiNaBordaPulaParaDentroEQuemEstaForaEntraAndando() {
        val campo = Campo.de(ValeDoTrigo.mapa)
        val heroi = heroiDePar(3, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = 36f * TILE, y = 18f * TILE)
        // A luta quer a zona 66 px à direita do herói: ele fica perto da borda.
        val javali = Inimigo(Especie.JAVALI, 36f * TILE + 220f, 18f * TILE)
        val b = Batalha(ValeDoTrigo.mapa, heroi, listOf(javali), zonaX = 36f * TILE + 66f, zonaY = 18f * TILE)
        assertTrue(Batalha.bloqueio(campo, b.zonaX, b.zonaY, b.zonaRaio) <= Batalha.BLOQUEIO_MAXIMO)
        assertTrue(b.pulinho > 0f, "o herói perto da borda dá um pulinho")
        assertTrue(b.distanciaNaZona(heroi.x, heroi.y) <= b.zonaRaio - Batalha.PERTO_DA_BORDA)
        // O javali, de fora, começa logo fora da borda e entra andando, sem atacar.
        assertTrue(javali.entrando > 0f)
        assertTrue(b.distanciaNaZona(javali.x, javali.y) > b.zonaRaio)
        while (javali.entrando > 0f) {
            b.passo(Batalha.PASSO)
            assertTrue(javali.estado != Estado.PREPARANDO && javali.estado != Estado.ATACANDO, "não ataca antes de entrar")
        }
        assertTrue(b.tempo in 0.45f..0.55f, "entrou em 0,5 s")
        assertTrue(b.distanciaNaZona(javali.x, javali.y) <= b.zonaRaio - Batalha.BORDA_DOS_MONSTROS)
    }

    /** O meio de cada bando do Vale, em tiles (como no relatório de balanço). */
    private val lugarDoBando = mapOf(
        "corvos" to (36f to 18f),
        "javalis" to (36f to 18f),
        "trigal" to (18f to 21f),
        "fogo" to (18f to 30f),
        "ronda" to (38f to 37f),
    )

    /** As lutas do Vale: os bandos, as missões e as da história. */
    private fun encontros(): List<Pair<Encontro, Int>> = buildList {
        for (e in listOf(Encontros.TREINO, Encontros.JAVALI, Encontros.ATAQUE)) add(e to e.monstros.maxOf { it.especie.nivel })
        for (b in Bandos.DO_VALE) {
            val (c, l) = lugarDoBando[b.id] ?: (36f to 18f)
            val nivel = maxOf(b.nivelMinimo, b.monstros.maxOf { it.especie.nivel })
            add(b.encontro(Regiao.VALE_DO_TRIGO, c, l, c - 4f, l, nivel, 1) to nivel)
        }
        for (m in Missoes.DO_VALE) add(m.encontro to m.nivel)
    }

    /**
     * O herói esquiva na borda da zona, para fora e pelos lados, em volta de todas as lutas do Vale: a borda o segura,
     * mas nunca dentro de uma casa, de uma cerca ou da água, de onde ele não sairia andando.
     */
    @Test
    fun aEsquivaNaBordaNaoPrendeOHeroi() {
        var esquivas = 0
        for ((encontro, nivel) in encontros()) for (g in 0 until 360 step 20) {
            val a = g * PI.toFloat() / 180f
            for (giro in floatArrayOf(0f, 1.2f, -1.2f)) {
                val heroi = heroiDePar(nivel, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = encontro.heroiColuna * TILE, y = encontro.heroiLinha * TILE)
                val b = Batalha(encontro.mapa, heroi, encontro.inimigos(), encontro.zonaColuna * TILE, encontro.zonaLinha * TILE)
                while (b.pulinho > 0f) b.passo(Batalha.PASSO)
                val x = b.zonaX + cos(a) * (b.zonaRaio - 6f)
                val y = b.zonaY + sin(a) * (b.zonaRaio - 6f) * Aviso.ACHATAMENTO
                if (!b.campo.podePisar(x, y)) continue
                heroi.x = x
                heroi.y = y
                esquivas++
                b.passo(Batalha.PASSO, Comando(cos(a + giro), sin(a + giro), esquivar = true))
                repeat(20) {
                    b.passo(Batalha.PASSO)
                    assertTrue(b.distanciaNaZona(heroi.x, heroi.y) <= b.zonaRaio, "${encontro.id}: a $g°, o herói saiu da zona")
                    assertTrue(b.campo.podePisar(heroi.x, heroi.y), "${encontro.id}: a $g°, a esquiva prendeu o herói em (${heroi.x}, ${heroi.y})")
                }
            }
        }
        assertTrue(esquivas > 400, "só $esquivas esquivas")
    }

    /**
     * 200 lutas do Piloto, com todos os perfis: a cada passo, o herói fica na zona, e os monstros (depois de
     * entrar), os tiros e as marcas ficam dentro dela, com até [Batalha.ALEM_DA_BORDA] pixels de folga. As marcas
     * redondas contam pelo centro; as linhas, pelas duas pontas.
     */
    @Test
    fun emDuzentasLutasNadaPassaDaBorda() {
        val armas = listOf(
            TipoDeArma.ESPADA to LinhaDeArmadura.COURO,
            TipoDeArma.ARCO to LinhaDeArmadura.COURO,
            TipoDeArma.MARTELO to LinhaDeArmadura.PLACAS,
            TipoDeArma.CAJADO to LinhaDeArmadura.TECIDO,
        )
        var lutas = 0
        var passos = 0
        val lista = encontros()
        var i = 0
        while (lutas < 200) {
            val (encontro, nivel) = lista[i % lista.size]
            val perfil = PerfilDoPiloto.entries[(i / lista.size) % PerfilDoPiloto.entries.size]
            val (tipo, linha) = armas[(i / 3) % armas.size]
            val semente = i * 7919 + 13
            i++
            val heroi = heroiDePar(nivel, tipo, linha, x = encontro.heroiColuna * TILE, y = encontro.heroiLinha * TILE)
            val b = Batalha(
                encontro.mapa, heroi, encontro.inimigos(), encontro.zonaColuna * TILE, encontro.zonaLinha * TILE,
                semente = semente, podeFugir = false, ritmo = Ritmo.da(encontro.regiao),
            )
            val piloto = Piloto(perfil = perfil, semente = semente)
            val limite = b.zonaRaio + Batalha.ALEM_DA_BORDA
            fun dentro(x: Float, y: Float, o: String) =
                assertTrue(b.distanciaNaZona(x, y) <= limite, "${encontro.id} ($perfil, $tipo, semente $semente): $o fora da zona em ($x, $y), t = ${b.tempo}")
            while (!b.acabou && b.tempo < 240f) {
                b.passo(Batalha.PASSO, piloto.comando(b))
                passos++
                assertTrue(b.distanciaNaZona(heroi.x, heroi.y) <= b.zonaRaio, "${encontro.id}: o herói saiu da zona")
                assertTrue(b.campo.podePisar(heroi.x, heroi.y), "${encontro.id} ($perfil, $tipo, semente $semente): o herói ficou preso em (${heroi.x}, ${heroi.y})")
                for (m in b.inimigos) if (m.vivo && m.entrando <= 0f) dentro(m.x, m.y, m.especie.name)
                for (t in b.tiros) dentro(t.x, t.y, "tiro ${t.tipo}")
                for (a in b.avisos) {
                    when (a) {
                        is Aviso.Circulo -> dentro(a.cx, a.cy, "marca redonda")
                        is Aviso.Linha -> {
                            dentro(a.x0, a.y0, "começo da linha")
                            dentro(a.x1, a.y1, "fim da linha")
                        }
                        is Aviso.Leque -> dentro(a.cx, a.cy, "leque")
                        is Aviso.Anel -> dentro(a.cx, a.cy, "anel")
                        is Aviso.Parede -> {
                            dentro(a.x0, a.y0, "começo da parede")
                            dentro(a.x1, a.y1, "fim da parede")
                        }
                        is Aviso.Xadrez -> dentro(a.cx, a.cy, "xadrez")
                    }
                }
            }
            lutas++
        }
        assertTrue(passos > 10_000, "as lutas andaram: $passos passos")
    }
}
