package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A luta no terreno, de ponta a ponta: o herói, os monstros, os tiros e o terreno juntos. */
class BatalhaTest {
    private val nada = Sprite(1, 1, IntArray(1))

    /** Um mapa pequeno, com o chão em texto e os objetos por (tipo, coluna, linha). */
    private fun mapa(chao: String, vararg objetos: Triple<TipoDeObjeto, Int, Int>): MapaRegiao {
        val lista = objetos.map { (tipo, c, l) -> ObjetoNoMapa(nada, c, l, tipo = tipo) }
        return MapaRegiao("Teste", "", Terreno.de(chao), lista, emptyList())
    }

    private val campoAberto = """
        ,,,,,,,,,,,,
        ,,,,,,,,,,,,
        ,,,,,,,,,,,,
        ,,,,,,,,,,,,
        ,,,,,,,,,,,,
    """

    /** O centro do tile, em pixels. */
    private fun meio(t: Int) = t * TILE + TILE / 2f

    private fun heroi(x: Float, y: Float) = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 400, magiaMax = 15, x = x, y = y)

    /** Avança a luta em passos curtos até a [condicao] valer (falha se passar de [limite] segundos). */
    private fun passarAte(b: Batalha, limite: Float = 5f, condicao: () -> Boolean) {
        val fim = b.tempo + limite
        while (!condicao()) {
            assertTrue(b.tempo < fim, "a condição não aconteceu em $limite s")
            b.passo(Batalha.PASSO)
        }
    }

    @Test
    fun aEsquivaPerfeitaDeixaOMundoLentoEOProximoGolpeCritico() {
        val javali = Inimigo(Especie.JAVALI, meio(2), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(7), meio(2)), listOf(javali))
        // O javali marca a investida no chão, em linha reta até o herói; ele espera o último instante.
        passarAte(b) { javali.estado == Estado.PREPARANDO && javali.faltaParaOGolpe <= 0.15f }
        assertTrue(javali.aviso()!!.dentro(b.heroi.x, b.heroi.y))
        val antes = b.heroi.energia
        b.passo(Batalha.PASSO, Comando(0f, 1f, esquivar = true))
        assertTrue(b.lento > 0f, "a esquiva perfeita deixa o mundo lento")
        assertTrue(b.heroi.critico, "e o próximo golpe é crítico")
        // O segundo de luta que fechou neste passo também pode dar o ponto dele.
        assertTrue(b.heroi.energia - antes in Esquiva.ENERGIA_PERFEITA..Esquiva.ENERGIA_PERFEITA + Energia.POR_SEGUNDO)
        assertTrue(b.efeitos.any { it is Efeito.Numero && it.texto == "PERFEITA!" })
        // A investida passa direto por onde ele estava.
        passarAte(b) { javali.estado == Estado.DESCANSANDO }
        assertEquals(b.heroi.vidaMax, b.heroi.vida)
    }

    /** Com 5 esquivas dá para ir e voltar dentro da mesma área; a energia do desvio só vem na primeira. */
    @Test
    fun oMesmoGolpeSoDaAEnergiaDoDesvioUmaVez() {
        val javali = Inimigo(Especie.JAVALI, meio(2), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(7), meio(2)), listOf(javali))
        passarAte(b) { javali.estado == Estado.PREPARANDO }
        assertTrue(javali.faltaParaOGolpe > Esquiva.JANELA_PERFEITA)
        val antes = b.heroi.energia
        var esquivas = 0
        // Para a frente e para trás, sem sair da linha da investida.
        while (esquivas < 3 && javali.faltaParaOGolpe > Esquiva.JANELA_PERFEITA) {
            if (b.heroi.arrancada <= 0f && javali.aviso()!!.dentro(b.heroi.x, b.heroi.y)) {
                b.passo(Batalha.PASSO, Comando(if (esquivas % 2 == 0) -1f else 1f, 0f, esquivar = true))
                esquivas++
            } else {
                b.passo(Batalha.PASSO)
            }
        }
        assertTrue(esquivas >= 2, "só esquivou $esquivas vez(es)")
        assertTrue(b.heroi.energia - antes in Energia.POR_DESVIO..Energia.POR_DESVIO + 2 * Energia.POR_SEGUNDO, "ganhou ${b.heroi.energia - antes}")
    }

    /** A barra da ult enche sozinha com o tempo, mesmo sem acertar nada. */
    @Test
    fun aBarraDaUltEncheComOTempoDeLuta() {
        val longe = Inimigo(Especie.JAVALI, meio(2), meio(2), dormindo = true)
        val b = Batalha(mapa(campoAberto), heroi(meio(7), meio(2)), listOf(longe))
        while (b.tempo < 10f) b.passo(Batalha.PASSO, Comando(1f, 0f))
        assertTrue(b.heroi.energia >= 9 * Energia.POR_SEGUNDO, "em 10 s: ${b.heroi.energia}")
    }

    @Test
    fun oJavaliQueInvesteNumaPedraFicaTonto() {
        val javali = Inimigo(Especie.JAVALI, meio(3), meio(2))
        val b = Batalha(mapa(campoAberto, Triple(TipoDeObjeto.PEDRA, 10, 2)), heroi(meio(7), meio(2)), listOf(javali))
        // A linha da investida vai além do herói, até a pedra; ele sai da frente e o javali bate nela.
        passarAte(b) { javali.estado == Estado.PREPARANDO && javali.faltaParaOGolpe <= 0.15f }
        b.passo(Batalha.PASSO, Comando(0f, 1f, esquivar = true))
        passarAte(b) { javali.estado == Estado.TONTO }
        assertEquals(Especie.JAVALI.vida - (javali.vidaMax * Batalha.DANO_DA_BATIDA).roundToInt(), javali.vida)
        assertTrue(b.efeitos.any { it is Efeito.Impacto && !it.fogo })
    }

    @Test
    fun aBolaDeFogoParaNaArvore() {
        val mapa = mapa(
            """
            ,,,,,,,,,,
            ,,,,,,,,,,
            ,,,,,,,,,,
            """,
            Triple(TipoDeObjeto.ARVORE, 5, 1),
        )
        val b = Batalha(mapa, heroi(meio(8), meio(1)), listOf(Inimigo(Especie.DIABRETE, meio(2), meio(1))))
        // Sem a espera do começo: o diabrete atira de onde está, atrás da árvore.
        b.tempo = Batalha.INICIO_DOS_ATAQUES
        passarAte(b) { b.tiros.isNotEmpty() }
        assertNull(b.tiros.single().aviso(), "atrás da árvore, a bola nem marca o chão")
        passarAte(b) { b.tiros.isEmpty() }
        assertEquals(b.heroi.vidaMax, b.heroi.vida)
        assertTrue(b.efeitos.any { it is Efeito.Impacto && it.fogo }, "a bola estoura na árvore")
    }

    @Test
    fun aBolaDeFogoQueCaiNoTrigoPoeFogo() {
        val mapa = mapa(
            """
            ,,,,,wwww
            ,,,,,wwww
            ,,,,,wwww
            """,
        )
        val b = Batalha(mapa, heroi(meio(7), meio(1)), listOf(Inimigo(Especie.DIABRETE, meio(1), meio(1))))
        passarAte(b) { b.tiros.isNotEmpty() }
        val bola = b.tiros.single()
        val coluna = Campo.tile(bola.paraX)
        val linha = Campo.tile(bola.paraY)
        passarAte(b) { b.tiros.isEmpty() }
        assertTrue(b.campo.fogo.queimando(coluna, linha), "o trigo pega fogo onde a bola caiu")
    }

    @Test
    fun quemSaiDoTrigoEmEmboscadaBateMaisForte() {
        val mapa = mapa(
            """
            wwwwww
            wwwwww
            wwwwww
            """,
        )
        val espantalho = Inimigo(Especie.ESPANTALHO, meio(3), meio(1), dormindo = true)
        val b = Batalha(mapa, heroi(meio(2), meio(1)), listOf(espantalho))
        b.passo(2f)
        assertTrue(b.heroi.escondido)
        assertEquals(Estado.DORMINDO, espantalho.estado, "com o herói escondido, o espantalho não acorda")
        b.golpear(Comando(alvo = espantalho))
        val dano = (b.heroi.ataque.dano * (1f + Emboscada.BONUS) * (1f - Especie.ESPANTALHO.defesa)).roundToInt()
        assertEquals(Especie.ESPANTALHO.vida - dano, espantalho.vida)
        assertTrue(b.efeitos.any { it is Efeito.Numero && it.texto == "EMBOSCADA!" })
        assertFalse(b.heroi.escondido, "atacar revela onde ele está")
    }

    @Test
    fun aUltComAEnergiaCheiaVenceELargaAsMoedas() {
        // A coluna solar da flamberga: um círculo de 44 px em volta do herói.
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 400, magiaMax = 15, x = meio(6), y = meio(2), arma = Arma.FLAMBERGA_SOLAR)
        heroi.energia = Energia.MAXIMA
        val corvos = listOf(Inimigo(Especie.CORVO, meio(5), meio(1)), Inimigo(Especie.CORVO, meio(7), meio(3)))
        val b = Batalha(mapa(campoAberto), heroi, corvos)
        b.passo(Batalha.PASSO, Comando(ult = true))
        // A ult carrega um instante, com o mundo parado, e depois sai.
        assertTrue(b.ultCarregando > 0f)
        assertFalse(b.vitoria)
        passarAte(b, 1f) { b.vitoria }
        assertEquals(0, heroi.energia)
        assertEquals(2 * ((Especie.CORVO.nivel * 3 + 1) * Papel.LACAIO.peso).roundToInt(), b.ouro)
        assertEquals(2, b.efeitos.count { it is Efeito.Moeda })
    }

    @Test
    fun aBordaDaZonaSeguraOHeroi() {
        val b = Batalha(mapa(campoAberto), heroi(meio(2), meio(2)), listOf(Inimigo(Especie.CORVO, meio(10), meio(2))), zonaRaio = 40f)
        // Andando para a direita, ele para na borda e fica nela: fugir é só pela pausa.
        var maisLonge = 0f
        while (b.tempo < 3f && !b.acabou) {
            b.passo(Batalha.PASSO, Comando(1f, 0f))
            val longe = b.distanciaNaZona(b.heroi.x, b.heroi.y)
            assertTrue(longe <= b.zonaRaio, "o herói saiu da zona: $longe")
            maisLonge = maxOf(maisLonge, longe)
        }
        assertFalse(b.fugiu)
        assertTrue(maisLonge > b.zonaRaio - 3f, "chegou à borda: $maisLonge")
    }

    /**
     * Jogando bem, dá para ganhar a luta do campo de trigo (a dos prints): o javali, o diabrete e o
     * espantalho, que chama os corvos. O piloto esquiva no último instante e usa as habilidades na hora.
     */
    @Test
    fun oPilotoVenceALutaDoCampoDeTrigo() {
        val heroi = heroiDePar(3, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = 200f, y = 252f)
        heroi.energia = 20
        val monstros = listOf(
            Inimigo(Especie.JAVALI, 200f, 200f),
            Inimigo(Especie.DIABRETE, 264f, 312f),
            Inimigo(Especie.ESPANTALHO, 280f, 345.6f, dormindo = true),
        )
        val b = Batalha(ValeDoTrigo.mapa, heroi, monstros, zonaX = 236f, zonaY = 292f, semente = 7, podeFugir = false)
        val piloto = Piloto(
            listOf(
                Piloto.Ordem(0f),
                Piloto.Ordem(0.95f, especie = Especie.JAVALI),
                Piloto.Ordem(3.4f, 1f, 1.4f),
                Piloto.Ordem(4.25f),
                Piloto.Ordem(5.9f, especie = Especie.ESPANTALHO),
                Piloto.Ordem(8f, especie = Especie.DIABRETE),
            ),
        )
        var perfeitas = 0
        val vistos = HashSet<Efeito>()
        var queimou = false
        var atirou = false
        var chamou = false
        while (!b.acabou && b.tempo < 120f) {
            b.passo(1f / 30, piloto.comando(b))
            queimou = queimou || monstros.last().estado == Estado.FUGINDO
            chamou = chamou || (monstros.last().estado == Estado.PREPARANDO && monstros.last().golpe == GolpesDosMonstros.CHAMAR_CORVOS)
            atirou = atirou || b.tiros.any { it.tipo == TipoDeTiro.BOLA_DE_FOGO }
            perfeitas += b.efeitos.count { it is Efeito.Numero && it.texto == "PERFEITA!" && vistos.add(it) }
        }
        assertTrue(b.vitoria, "o piloto perdeu: vida ${heroi.vida}, fugiu ${b.fugiu}, em ${b.tempo} s")
        assertTrue(perfeitas >= 3, "só $perfeitas esquivas perfeitas")
        // O espantalho acorda e chama os corvos (o herói pode cortar o grito batendo nele), a não ser que o fogo do
        // trigo o pegue antes, dormindo.
        val espantalho = monstros.last()
        assertTrue(chamou || b.inimigos.any { it.especie == Especie.CORVO } || espantalho.queimando > 0f || queimou, "o espantalho não fez nada")
        // O diabrete atira (o fogo no trigo tem o teste dele).
        assertTrue(atirou, "o diabrete não atirou")
    }
}
