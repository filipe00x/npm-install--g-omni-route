package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.TelaLuta
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A sensação da luta: o golpe que para a luta um instante, o limite dessas paradas, os botões guardados,
 * os empurrões, os números somados, a morte, a vibração em fila e a tela desenhando tudo isso.
 */
class SensacaoTest {
    private val nada = Sprite(1, 1, IntArray(1))

    private fun mapa(chao: String, vararg objetos: Triple<TipoDeObjeto, Int, Int>): MapaRegiao {
        val lista = objetos.map { (tipo, c, l) -> ObjetoNoMapa(nada, c, l, tipo = tipo) }
        return MapaRegiao("Teste", "", Terreno.de(chao), lista, emptyList())
    }

    private val campoAberto = """
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,
    """

    private fun meio(t: Int) = t * TILE + TILE / 2f

    /** Um herói que não morre (os golpes dos monstros não o pegam), sem crítico. */
    private fun heroi(x: Float, y: Float, tipo: TipoDeArma = TipoDeArma.ESPADA, critico: Float = 0f, arma: Arma? = null) =
        Lutador("Teste", 5, tipo, vidaMax = 4000, magiaMax = 15, x = x, y = y, chanceDeCritico = critico, arma = arma)
            .also { it.invulneravel = 999f }

    private fun esperarOCongelamento(b: Batalha) {
        while (b.congelado > 0f || b.ultCarregando > 0f) b.passo(Batalha.PASSO)
    }

    /** Um golpe do herói colado no [alvo], até o contato; depois ele fica sem bater. */
    private fun bater(b: Batalha, alvo: Inimigo) {
        esperarOCongelamento(b)
        b.heroi.x = alvo.x - 12f
        b.heroi.y = alvo.y
        b.golpear()
    }

    @Test
    fun oGolpeParaALutaUmInstanteEOTerceiroParaMais() {
        val boneco = Inimigo(Especie.BONECO, meio(6), meio(3))
        val b = Batalha(mapa(campoAberto), heroi(meio(5), meio(3)), listOf(boneco))
        b.heroi.faltaAtaque = 99f
        assertTrue(b.heroi.ataque.cadencia >= Batalha.CADENCIA_RAPIDA, "a espada não é das armas rápidas")
        bater(b, boneco)
        assertEquals(1f / 30f, b.congelado, 1e-4f)
        // Parada, a luta não anda: nem o tempo, nem os monstros.
        val tempo = b.tempo
        val x = boneco.x
        b.passo(Batalha.PASSO)
        assertEquals(tempo, b.tempo)
        assertEquals(x, boneco.x)
        bater(b, boneco)
        assertEquals(1f / 30f, b.congelado, 1e-4f)
        // O 3º golpe do combo para 2 quadros e treme a tela 1 pixel.
        bater(b, boneco)
        assertEquals(2f / 30f, b.congelado, 1e-4f)
        assertEquals(1f, b.forcaDoTremor, 0.01f)
    }

    @Test
    fun asArmasRapidasSoParamNoTerceiroGolpe() {
        val boneco = Inimigo(Especie.BONECO, meio(6), meio(3))
        val b = Batalha(mapa(campoAberto), heroi(meio(5), meio(3), TipoDeArma.ADAGAS), listOf(boneco))
        b.heroi.faltaAtaque = 99f
        assertTrue(b.heroi.ataque.cadencia < Batalha.CADENCIA_RAPIDA)
        bater(b, boneco)
        assertEquals(0f, b.congelado)
        bater(b, boneco)
        assertEquals(0f, b.congelado)
        bater(b, boneco)
        assertEquals(2f / 30f, b.congelado, 1e-4f)
    }

    @Test
    fun aQuebraParaQuatroQuadrosETremeATela() {
        val boneco = Inimigo(Especie.BONECO, meio(6), meio(3))
        val b = Batalha(mapa(campoAberto), heroi(meio(5), meio(3)), listOf(boneco))
        b.heroi.faltaAtaque = 99f
        boneco.postura = 5f
        bater(b, boneco)
        assertTrue(boneco.quebrado)
        assertEquals(4f / 30f, b.congelado, 1e-4f)
        assertEquals(boneco, b.quemTreme)
        assertEquals(2f, b.forcaDoTremor, 0.01f)
        assertTrue(b.vibracoes.any { it.ms == Vibracao.QUEBRA.toques[0] })
    }

    /** Mesmo pedindo paradas o tempo todo, a luta nunca fica parada mais que 25% de uma janela de 2 s. */
    @Test
    fun aLutaNuncaFicaParadaMaisQueUmQuartoDoTempo() {
        val b = Batalha(mapa(campoAberto), heroi(meio(2), meio(3)), listOf(Inimigo(Especie.BONECO, meio(10), meio(3))))
        val parados = mutableListOf<Float>()
        var passos = 0
        while (b.relogio < 6f) {
            // 4 quadros a cada 0,2 s: sem o limite, seriam 67% do tempo parado.
            if (passos % 12 == 0) b.congelar(4)
            if (b.congelado > 0f) parados += b.relogio
            b.passo(Batalha.PASSO)
            passos++
        }
        assertTrue(parados.isNotEmpty())
        var inicio = 0f
        while (inicio + Batalha.JANELA_DO_CONGELAMENTO <= 6f) {
            val fim = inicio + Batalha.JANELA_DO_CONGELAMENTO
            val parado = parados.count { it >= inicio && it < fim } * Batalha.PASSO
            assertTrue(
                parado <= Batalha.PARADO_NA_JANELA * Batalha.JANELA_DO_CONGELAMENTO + 2 * Batalha.PASSO,
                "parada $parado s entre $inicio e $fim",
            )
            inicio += 0.1f
        }
    }

    /** A esquiva apertada no meio da parada não se perde: sai quando a luta volta. */
    @Test
    fun aEsquivaApertadaNaParadaSaiDepois() {
        val b = Batalha(mapa(campoAberto), heroi(meio(3), meio(3)), listOf(Inimigo(Especie.BONECO, meio(10), meio(3))))
        b.congelar(4)
        val x = b.heroi.x
        b.passo(Batalha.PASSO, Comando(1f, 0f, esquivar = true))
        assertEquals(x, b.heroi.x, "parado, nem a esquiva sai")
        esperarOCongelamento(b)
        b.passo(Batalha.PASSO)
        assertEquals(1, b.estatisticas.esquivas)
        assertTrue(b.heroi.x > x, "a esquiva foi para a direita, a direção guardada")
        // Apertada no começo de uma parada mais longa que o tempo do botão, ela se perde.
        val c = Batalha(mapa(campoAberto), heroi(meio(3), meio(3)), listOf(Inimigo(Especie.BONECO, meio(10), meio(3))))
        c.congelar(8)
        c.passo(Batalha.PASSO, Comando(1f, 0f, esquivar = true))
        esperarOCongelamento(c)
        c.passo(Batalha.PASSO)
        assertEquals(0, c.estatisticas.esquivas)
    }

    @Test
    fun osGolpesEmpurramOHeroiConformeOPeso() {
        for (e in Especie.entries) for (g in e.golpes) {
            val minimo = if (g.leve) Batalha.EMPURRAO_LEVE else Batalha.EMPURRAO_PESADO
            assertTrue(g.empurraOHeroi >= minimo, "${e.name}: o golpe ${g.nome} empurra pouco")
        }
        // A investida do javali joga o herói longe, e ele fica sem controle no empurrão.
        val javali = Inimigo(Especie.JAVALI, meio(3), meio(3))
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 40000, magiaMax = 15, x = meio(7), y = meio(3))
        val b = Batalha(mapa(campoAberto), heroi, listOf(javali))
        heroi.faltaAtaque = 99f
        val limite = 8f
        while (heroi.empurrado <= 0f) {
            assertTrue(b.tempo < limite, "o javali não acertou o herói em $limite s")
            b.passo(Batalha.PASSO)
        }
        val x = heroi.x
        val y = heroi.y
        // Contra o empurrão, andar não adianta: ele vai os 14 pixels inteiros em 0,12 s.
        var passos = 0
        while (heroi.empurrado > 0f) {
            b.passo(Batalha.PASSO, Comando(-(heroi.empurraoX), -(heroi.empurraoY)))
            passos++
        }
        assertTrue(passos * Batalha.PASSO <= Batalha.DURACAO_DO_EMPURRAO + 2 * Batalha.PASSO)
        assertEquals(Batalha.EMPURRAO_PESADO, distancia(x, y, heroi.x, heroi.y), 1f)
    }

    @Test
    fun osNumerosDoMesmoMonstroSeSomam() {
        val boneco = Inimigo(Especie.BONECO, meio(6), meio(3))
        val b = Batalha(mapa(campoAberto), heroi(meio(5), meio(3)), listOf(boneco))
        b.heroi.faltaAtaque = 99f
        bater(b, boneco)
        bater(b, boneco)
        val numeros = b.efeitos.filterIsInstance<Efeito.Numero>().filter { it.tipo == TipoDeNumero.DANO }
        assertEquals(1, numeros.size, "os dois golpes, em menos de 0,2 s, viram um número só")
        assertEquals(boneco.vidaMax - boneco.vida, numeros.single().valor)
        assertEquals("${numeros.single().valor}", numeros.single().texto)
    }

    @Test
    fun nuncaHaMaisQueSeisNumerosNaTela() {
        // A coluna solar da flamberga pega os 8 corvos em volta.
        val heroi = heroi(meio(6), meio(3), arma = Arma.FLAMBERGA_SOLAR)
        heroi.energia = Energia.MAXIMA
        val corvos = (0 until 8).map { Inimigo(Especie.CORVO, meio(4 + it % 4), meio(2 + it / 4 * 2)) }
        val b = Batalha(mapa(campoAberto), heroi, corvos)
        b.passo(Batalha.PASSO, Comando(ult = true))
        // A coluna abre do herói para fora: os corvos caem um atrás do outro.
        repeat(30) {
            esperarOCongelamento(b)
            b.passo(Batalha.PASSO)
            assertTrue(b.efeitos.count { it is Efeito.Numero } <= Batalha.MAXIMO_DE_NUMEROS)
        }
        assertTrue(corvos.count { !it.vivo } >= 7)
    }

    @Test
    fun aMorteViraFumacaEOUltimoParaALuta() {
        val corvos = listOf(Inimigo(Especie.CORVO, meio(6), meio(3)), Inimigo(Especie.CORVO, meio(11), meio(5)))
        val b = Batalha(mapa(campoAberto), heroi(meio(5), meio(3)), corvos)
        b.heroi.faltaAtaque = 99f
        corvos[0].vida = 1
        bater(b, corvos[0])
        val morte = b.efeitos.filterIsInstance<Efeito.Morte>().single()
        assertEquals(Efeito.Morte.duracaoDa(Papel.LACAIO), morte.duracao)
        assertEquals(0f, b.cameraLenta, "ainda há outro monstro")
        assertTrue(b.congelado < 4f / 30f - 1e-4f)
        // O último que cai para a luta 4 quadros e a deixa lenta.
        corvos[1].vida = 1
        bater(b, corvos[1])
        assertTrue(b.vitoria)
        assertEquals(4f / 30f, b.congelado, 1e-4f)
        assertEquals(Batalha.CAMERA_LENTA_DA_VITORIA, b.cameraLenta)
    }

    @Test
    fun aVidaBaixaVibraAoCruzarEDepoisAteTresVezes() {
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 1000, magiaMax = 15, x = meio(2), y = meio(3))
        val b = Batalha(mapa(campoAberto), heroi, listOf(Inimigo(Especie.BONECO, meio(12), meio(3))))
        val toques = mutableListOf<Pair<Float, Int>>()
        fun passar(segundos: Float) {
            val fim = b.relogio + segundos
            while (b.relogio < fim) {
                b.passo(Batalha.PASSO)
                while (true) {
                    val ms = b.tirarVibracao()
                    if (ms == 0) break
                    toques += b.relogio to ms
                }
            }
        }
        passar(0.5f)
        assertEquals(listOf(Vibracao.COMECO.toques[0]), toques.map { it.second }, "só o toque do começo")
        toques.clear()
        heroi.vida = 20
        passar(16f)
        assertEquals(9, toques.size, "três avisos de três toques: $toques")
        assertTrue(toques.all { it.second == Vibracao.VIDA_BAIXA.toques[0] })
        assertTrue(toques[3].first - toques[0].first >= 5f - 0.05f)
    }

    /** Numa luta inteira, com o piloto, dois toques de vibração nunca saem a menos de 120 ms. */
    @Test
    fun nuncaSaemDoisToquesAMenosDe120ms() {
        val heroi = heroiDePar(3, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = meio(3), y = meio(3))
        val monstros = listOf(
            Inimigo(Especie.JAVALI, meio(9), meio(2)),
            Inimigo(Especie.CORVO, meio(8), meio(5)),
            Inimigo(Especie.CORVO, meio(10), meio(4)),
            Inimigo(Especie.DIABRETE, meio(11), meio(3)),
        )
        val b = Batalha(mapa(campoAberto), heroi, monstros, zonaX = meio(6), zonaY = meio(3), semente = 5, podeFugir = false)
        val piloto = Piloto(perfil = PerfilDoPiloto.MEDIO, semente = 5)
        val toques = mutableListOf<Float>()
        while (!b.acabou && b.tempo < 120f) {
            b.passo(Batalha.PASSO, piloto.comando(b))
            while (true) {
                val ms = b.tirarVibracao()
                if (ms == 0) break
                toques += b.relogio
            }
        }
        assertTrue(toques.size >= 3, "a luta vibrou pouco: $toques")
        for (i in 1 until toques.size) {
            assertTrue(toques[i] - toques[i - 1] >= FilaDeVibracao.INTERVALO - 1e-3f, "toques colados: $toques")
        }
    }

    @Test
    fun aFilaDeVibracaoGuardaOMaisImportante() {
        val f = FilaDeVibracao()
        f.pedir(Vibracao.GOLPE_MEDIO, 0f)
        f.pedir(Vibracao.QUEBRA, 0f)
        assertEquals(listOf(Vibracao.QUEBRA.toques[0]), f.pendentes.map { it.ms }, "a quebra vale mais que o golpe")
        f.pedir(Vibracao.PERFEITA, 0f)
        assertEquals(1, f.pendentes.size, "a perfeita vale menos que a quebra")
        assertEquals(25, f.tirar(0f))
        f.pedir(Vibracao.ULT, 0.01f)
        assertEquals(0, f.tirar(0.05f), "cedo demais depois do último toque")
        assertEquals(30, f.tirar(0.12f))
        assertEquals(0, f.tirar(0.2f))
        assertEquals(60, f.tirar(0.24f))
    }

    @Test
    fun osMonstrosEsperamOComeco() {
        val javali = Inimigo(Especie.JAVALI, meio(4), meio(3))
        val b = Batalha(mapa(campoAberto), heroi(meio(6), meio(3)), listOf(javali))
        b.heroi.faltaAtaque = 99f
        assertEquals(Vibracao.COMECO.toques[0], b.tirarVibracao())
        while (b.tempo < Batalha.INICIO_DOS_ATAQUES - Batalha.PASSO) {
            b.passo(Batalha.PASSO)
            assertTrue(javali.golpe == null, "atacou antes de ${Batalha.INICIO_DOS_ATAQUES} s")
        }
        val limite = b.tempo + 3f
        while (javali.golpe == null) {
            assertTrue(b.tempo < limite)
            b.passo(Batalha.PASSO)
        }
    }

    /** A tela desenha cada efeito novo, no relógio e no celular, com e sem o tremor. */
    @Test
    fun aTelaDesenhaASensacao() {
        val heroi = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 1000, magiaMax = 15, x = meio(6), y = meio(3))
        heroi.energia = Energia.MAXIMA
        val monstros = listOf(
            Inimigo(Especie.JAVALI, meio(4), meio(3)),
            Inimigo(Especie.CORVO, meio(7), meio(2)),
            Inimigo(Especie.DIABRETE, meio(8), meio(4)),
            Inimigo(Especie.ESPANTALHO, meio(10), meio(3)),
            Inimigo(Especie.BONECO, meio(2), meio(5)),
        )
        val b = Batalha(mapa(campoAberto), heroi, monstros)
        val botao = HabilidadeNoBotao("Teste", Interface.ARMADURA)
        val telas = listOf(
            TelaLuta(b, Aparencia("Teste"), Equipamento(), "Espadachim", botao, botao, botao),
            TelaLuta(b, Aparencia("Teste"), Equipamento(), "Espadachim", botao, botao, botao, tremorDaTela = false),
        )
        val aparelhos = listOf(
            Aparelho.relogio(480),
            Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        )
        var viuMorte = false
        var viuACarga = false
        fun desenhar() {
            if (b.efeitos.any { it is Efeito.Morte }) viuMorte = true
            if (b.ultCarregando > 0f) viuACarga = true
            for (tela in telas) {
                tela.acompanhar(1f / 30)
                for (ap in aparelhos) {
                    tela.desenharMundo(Pincel(Imagem(ap.larguraEm(ap.escalaDaLuta), ap.alturaEm(ap.escalaDaLuta))), ap)
                    tela.desenhar(Pincel(Imagem(ap.largura, ap.altura), camada = true), ap)
                }
            }
        }
        // O começo: o "!" e a zona se abrindo.
        repeat(3) {
            b.passo(1f / 30)
            desenhar()
        }
        // A vida baixa, um golpe pesado no herói, um corvo que morre e a ult carregando.
        heroi.vida = 9
        heroi.apanhou = Batalha.PISCADA_DO_HEROI
        monstros[1].vida = 1
        heroi.faltaAtaque = 0f
        heroi.alvo = monstros[1]
        heroi.x = monstros[1].x - 12f
        heroi.y = monstros[1].y
        b.congelar(4, monstros[0])
        repeat(4) {
            b.passo(1f / 30)
            desenhar()
        }
        // A carga inteira e o que vem logo depois dela.
        b.passo(Batalha.PASSO, Comando(ult = true))
        repeat(((Batalha.CARGA_DA_ULT + 0.4f) * 30).toInt()) {
            b.passo(1f / 30)
            desenhar()
        }
        assertTrue(viuMorte, "o corvo morreu e virou fumaça")
        assertTrue(viuACarga, "a ult carregou")
    }
}
