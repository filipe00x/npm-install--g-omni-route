package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Interface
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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A postura dos monstros: a quebra, a volta da barra, as interrupções, a firmeza, os empurrões e o tonto. */
class PosturaTest {
    private val nada = Sprite(1, 1, IntArray(1))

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

    private fun meio(t: Int) = t * TILE + TILE / 2f

    /** Um herói que não morre e não perde o combo (os golpes dos monstros não o pegam). */
    private fun heroi(x: Float, y: Float, tipo: TipoDeArma = TipoDeArma.ESPADA, forca: Float = 1f) =
        Lutador("Teste", 5, tipo, vidaMax = 4000, magiaMax = 15, x = x, y = y, forca = forca).also { it.invulneravel = 999f }

    /** Avança até a [condicao] valer, andando até o [perto] quando ele fica longe (falha depois de [limite] s). */
    private fun passarAte(b: Batalha, limite: Float = 5f, perto: Inimigo? = null, condicao: () -> Boolean) {
        val fim = b.tempo + limite
        while (!condicao()) {
            assertTrue(b.tempo < fim, "a condição não aconteceu em $limite s")
            val h = b.heroi
            val c = if (perto != null && distancia(h.x, h.y, perto.x, perto.y) > 14f) {
                val d = distancia(h.x, h.y, perto.x, perto.y)
                Comando((perto.x - h.x) / d, (perto.y - h.y) / d)
            } else {
                Comando.NADA
            }
            b.passo(Batalha.PASSO, c)
        }
    }

    /** Espera o congelamento do golpe de antes passar (nele, ninguém se mexe nem bate). */
    private fun esperarOCongelamento(b: Batalha) {
        while (b.congelado > 0f) b.passo(Batalha.PASSO)
    }

    /**
     * Um golpe só, que não é o 3º do combo; depois o herói fica sem bater. Com [alvo], o herói chega colado
     * nele antes (o golpe empurra os monstros leves um pouco).
     */
    private fun bater(b: Batalha, alvo: Inimigo? = null) {
        esperarOCongelamento(b)
        if (alvo != null) {
            b.heroi.x = alvo.x - 12f
            b.heroi.y = alvo.y
        }
        b.heroi.combo.levouDano()
        b.golpear()
    }

    @Test
    fun aTabelaDaPostura() {
        assertEquals(1f, Postura.quebra(Papel.LACAIO))
        assertEquals(1.5f, Postura.quebra(Papel.COMUM))
        assertEquals(2.5f, Postura.quebra(Papel.BRUTO))
        assertEquals(3f, Postura.quebra(Papel.CHEFE))
        assertEquals(16f, Postura.daArma(TipoDeArma.MARTELO))
        assertEquals(6f, Postura.daArma(TipoDeArma.ADAGAS))
        // O lacaio perde o golpe sempre; o comum, abaixo da metade; o bruto, nunca.
        assertTrue(Postura.interrompe(Papel.LACAIO, 9f, 10f))
        assertFalse(Postura.interrompe(Papel.COMUM, 30f, 60f))
        assertTrue(Postura.interrompe(Papel.COMUM, 29f, 60f))
        assertFalse(Postura.interrompe(Papel.BRUTO, 1f, 120f))
        // O empurrão do 3º golpe: os fracos vão sempre, o bruto só quebrado (16 px), o chefe nunca.
        assertEquals(24f, Postura.empurrao(Papel.COMUM, 24f, quebrado = false))
        assertEquals(0f, Postura.empurrao(Papel.BRUTO, 24f, quebrado = false))
        assertEquals(16f, Postura.empurrao(Papel.ELITE, 24f, quebrado = true))
        assertEquals(0f, Postura.empurrao(Papel.CHEFE, 24f, quebrado = true))
        // O controle na elite e no chefe dura metade, e depois eles ficam imunes.
        assertEquals(1.5f, Postura.controle(Papel.ELITE, 3f))
        assertEquals(3f, Postura.controle(Papel.COMUM, 3f))
        assertEquals(4f, Postura.imuneDepoisDoControle(Papel.ELITE))
        assertEquals(6f, Postura.imuneDepoisDoControle(Papel.CHEFE))
        assertEquals(0f, Postura.imuneDepoisDoControle(Papel.BRUTO))
    }

    @Test
    fun aPosturaQuebraAtordoaEOMonstroLevaMais() {
        val boneco = Inimigo(Especie.BONECO, meio(5), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(4), meio(2)), listOf(boneco))
        // O boneco é comum (60 de postura): a espada gasta 10, e o 3º golpe do combo, 20.
        passarAte(b, 10f, perto = boneco) { boneco.quebrado }
        assertEquals(Estado.TONTO, boneco.estado)
        assertTrue(boneco.tonto > 1.4f && boneco.tonto <= Postura.quebra(Papel.COMUM))
        assertEquals(0f, boneco.postura)
        assertTrue(boneco.quebrou > 0f, "pisca de laranja")
        assertTrue(b.efeitos.any { it is Efeito.Numero && it.texto == "QUEBROU!" && it.tipo == TipoDeNumero.QUEBROU })
        assertEquals(1, b.estatisticas.quebras)
        // Quebrado, ele leva 30% a mais.
        val normal = b.danoNoMonstro(Inimigo(Especie.BONECO, 0f, 0f), 100f)
        assertTrue(abs(b.danoNoMonstro(boneco, 100f) - (normal * 1.3f).roundToInt()) <= 1)
        // Os golpes de agora não mexem na barra; acabou a quebra, ela volta cheia.
        passarAte(b, 2f, perto = boneco) { boneco.estado != Estado.TONTO }
        assertFalse(boneco.quebrado)
        assertEquals(boneco.posturaMax, boneco.postura)
    }

    @Test
    fun aPosturaVoltaSozinhaDepoisDeTresSegundos() {
        // Longe do alcance do giro, e os dois dentro da zona.
        val boneco = Inimigo(Especie.BONECO, meio(7), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(4), meio(2)), listOf(boneco))
        boneco.postura = 30f
        b.passo(2.9f)
        assertEquals(30f, boneco.postura)
        // Depois de 3 s sem apanhar, enche 25% da barra (15 de 60) por segundo.
        b.passo(1.1f)
        assertEquals(45f, boneco.postura, 0.6f)
        b.passo(2f)
        assertEquals(boneco.posturaMax, boneco.postura)
    }

    @Test
    fun oLacaioPerdeOGolpeQuandoApanha() {
        val corvo = Inimigo(Especie.CORVO, meio(7), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(4), meio(2), TipoDeArma.ADAGAS), listOf(corvo))
        b.heroi.faltaAtaque = 99f
        passarAte(b) { corvo.estado == Estado.PREPARANDO }
        // O herói chega colado e bate uma vez: as adagas gastam 6 dos 10 de postura do corvo (a pura, 10% a mais).
        b.heroi.x = corvo.x - 8f
        b.heroi.y = corvo.y
        bater(b)
        assertEquals(10f - 6f * b.heroi.ataque.fatorDePostura, corvo.postura, 1e-3f)
        assertFalse(corvo.quebrado)
        assertTrue(corvo.estado != Estado.PREPARANDO && corvo.golpe == null, "perdeu o golpe")
        assertTrue(corvo.encolhido > 0f, "e encolheu")
        assertNull(corvo.ficha)
        assertEquals(0, b.fichasEmUso(FichaDeAtaque.LEVE))
        assertEquals(1, b.estatisticas.interrupcoes)
    }

    @Test
    fun oComumSoPerdeOGolpeAbaixoDaMetadeEDepoisDeDuasVezesFicaFirme() {
        val boneco = Inimigo(Especie.BONECO, meio(5), meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(4), meio(2)), listOf(boneco))
        b.heroi.faltaAtaque = 99f
        passarAte(b) { boneco.estado == Estado.PREPARANDO }
        // Com a postura acima da metade, o golpe não para o giro do cajado.
        bater(b, boneco)
        assertEquals(60f - 10f * b.heroi.ataque.fatorDePostura, boneco.postura, 1e-3f)
        assertEquals(Estado.PREPARANDO, boneco.estado)
        // Abaixo da metade, para.
        boneco.postura = 35f
        bater(b, boneco)
        assertEquals(Estado.ANDANDO, boneco.estado)
        assertNull(boneco.golpe)
        // De novo: segunda interrupção.
        passarAte(b) { boneco.estado == Estado.PREPARANDO }
        assertFalse(boneco.firme)
        boneco.postura = 35f
        bater(b, boneco)
        assertEquals(Estado.ANDANDO, boneco.estado)
        // Interrompido duas vezes, o próximo preparo é firme: o golpe não o para.
        passarAte(b) { boneco.estado == Estado.PREPARANDO }
        assertTrue(boneco.firme)
        boneco.postura = 35f
        bater(b, boneco)
        assertEquals(Estado.PREPARANDO, boneco.estado)
        assertEquals(2, b.estatisticas.interrupcoes)
        // O giro sai; o preparo seguinte já não é firme.
        passarAte(b) { boneco.estado == Estado.ATACANDO }
        passarAte(b) { boneco.estado == Estado.PREPARANDO }
        assertFalse(boneco.firme)
    }

    @Test
    fun oBrutoSoEEmpurradoQuandoQuebra() {
        // Fora do corpo do herói (22 px no bruto): ali, só o golpe o tira do lugar.
        val javali = Inimigo(Especie.JAVALI, meio(5) + 7f, meio(2))
        val b = Batalha(mapa(campoAberto), heroi(meio(4), meio(2)), listOf(javali))
        b.heroi.faltaAtaque = 99f

        /** Três golpes seguidos: o 3º é o do combo. Devolve quanto o javali andou com o 3º. */
        fun combo(): Float {
            b.heroi.combo.levouDano()
            repeat(2) {
                esperarOCongelamento(b)
                b.golpear()
            }
            esperarOCongelamento(b)
            val x = javali.x
            val y = javali.y
            b.golpear()
            esperarOCongelamento(b)
            return distancia(x, y, javali.x, javali.y)
        }
        // Firme: o 3º golpe não o tira do lugar (a postura cai 10 + 10 + 20, 10% a mais com a arma pura).
        assertTrue(combo() < 4f)
        assertEquals(120f - 40f * b.heroi.ataque.fatorDePostura, javali.postura, 1e-3f)
        // Quebrado pelo 3º golpe, ele vai 16 px.
        javali.postura = 35f
        val andou = combo()
        assertTrue(javali.quebrado)
        assertEquals(Postura.EMPURRAO_QUEBRADO, andou, 1.5f)
    }

    /** O 3º golpe contra a pedra não prende o mesmo monstro mais de uma vez em 6 s. */
    @Test
    fun oTerceiroGolpeContraAPedraNaoPrendeOMesmoMonstroDeNovo() {
        val muro = (0..4).map { Triple(TipoDeObjeto.PEDRA, 8, it) }.toTypedArray()
        val boneco = Inimigo(Especie.BONECO, meio(7), meio(2))
        // Um herói fraco, para a luta durar: cada golpe tira 1.
        val b = Batalha(mapa(campoAberto, *muro), heroi(meio(6), meio(2), forca = 0.05f), listOf(boneco))
        val tontos = mutableListOf<Float>()
        var impactos = 0
        while (b.tempo < 20f) {
            b.passo(Batalha.PASSO)
            for (e in b.efeitos) {
                if (e.idade > Batalha.PASSO * 1.5f) continue
                if (e is Efeito.Numero && e.texto == "TONTO!") tontos += b.tempo
                if (e is Efeito.Impacto) impactos++
            }
        }
        assertTrue(boneco.vivo)
        assertTrue(impactos >= 8, "o 3º golpe joga o boneco na pedra a cada combo ($impactos)")
        assertTrue(tontos.size >= 2, "fica tonto de novo depois do intervalo ($tontos)")
        for (i in 1 until tontos.size) {
            assertTrue(tontos[i] - tontos[i - 1] >= Postura.SEM_TONTO, "tonto de novo cedo demais: $tontos")
        }
    }

    /** O javali que bate na pedra por conta própria fica 3 s tonto mesmo logo depois de outro tonto, e perde metade da postura. */
    @Test
    fun oJavaliNaPedraAindaFicaTresSegundosTonto() {
        val javali = Inimigo(Especie.JAVALI, meio(3), meio(2))
        val b = Batalha(mapa(campoAberto, Triple(TipoDeObjeto.PEDRA, 10, 2)), heroi(meio(7), meio(2)), listOf(javali))
        b.heroi.faltaAtaque = 99f
        javali.semTonto = 5f
        passarAte(b) { javali.estado == Estado.PREPARANDO && javali.faltaParaOGolpe <= 0.15f }
        b.passo(Batalha.PASSO, Comando(0f, 1f, esquivar = true))
        passarAte(b) { javali.estado == Estado.TONTO }
        assertEquals(Especie.JAVALI.tontoAoBater, javali.tonto)
        assertEquals(3f, javali.tonto)
        assertEquals(javali.posturaMax / 2f, javali.postura)
    }

    @Test
    fun aTelaDesenhaAPostura() {
        val heroi = heroi(meio(4), meio(2))
        val quebrado = Inimigo(Especie.ESPANTALHO, meio(5), meio(2))
        val baixo = Inimigo(Especie.JAVALI, meio(3), meio(3))
        val imune = Inimigo(Especie.DIABRETE, meio(5), meio(1))
        val encolhido = Inimigo(Especie.CORVO, meio(3), meio(1))
        val b = Batalha(mapa(campoAberto), heroi, listOf(quebrado, baixo, imune, encolhido))
        b.heroi.faltaAtaque = 99f
        quebrado.quebrado = true
        quebrado.quebrou = 0.1f
        quebrado.estado = Estado.TONTO
        quebrado.tonto = 3f
        baixo.postura = 20f
        imune.imuneAControle = 3f
        encolhido.encolhido = 0.15f
        val botao = HabilidadeNoBotao("Teste", Interface.ARMADURA)
        val tela = TelaLuta(b, Aparencia("Teste"), Equipamento(), "Espadachim", botao, botao, botao)
        repeat(6) {
            b.passo(1f / 30)
            for (ap in listOf(Aparelho.relogio(480), Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48))) {
                tela.desenharMundo(Pincel(Imagem(ap.larguraEm(ap.escalaDaLuta), ap.alturaEm(ap.escalaDaLuta))), ap)
                tela.desenhar(Pincel(Imagem(ap.largura, ap.altura), camada = true), ap)
            }
        }
        assertTrue(quebrado.quebrado)
    }
}
