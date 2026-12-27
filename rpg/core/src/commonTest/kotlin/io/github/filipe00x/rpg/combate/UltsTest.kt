package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** As ults têm forma, tamanho e direção: só pegam quem está dentro da forma, e nenhuma passa de 150 px. */
class UltsTest {
    private val campo = MapaRegiao("Teste", "", Terreno.de((0 until 40).joinToString("\n") { ",".repeat(50) }), emptyList(), emptyList())
    private val x0 = 25 * TILE + TILE / 2f
    private val y0 = 20 * TILE + TILE / 2f

    /**
     * Um boneco a ([gx], [gy]) do herói, medidos no chão (a vertical fica achatada, como a zona). Ele aguenta
     * a ult inteira: os canais que seguem o alvo não pulam para outro no meio do teste.
     */
    private fun boneco(gx: Float, gy: Float) = Inimigo(Especie.BONECO, x0 + gx, y0 + gy * Aviso.ACHATAMENTO).also { it.vida = AGUENTA }

    private fun heroi(arma: Arma) =
        Lutador("Teste", 10, arma.tipo, vidaMax = 99999, magiaMax = 50, x = x0, y = y0, arma = arma).also { it.energia = Energia.MAXIMA }

    /** Ninguém ataca: os bonecos não giram o cajado e o herói não dá golpes normais. */
    private fun quietos(b: Batalha) {
        for (m in b.inimigos) m.recargas.fill(999f)
        b.heroi.faltaAtaque = 99f
    }

    /** Se a ult fez alguma coisa no boneco: dano ou um estado que só ela deixa. */
    private fun pegou(m: Inimigo) = m.vida < AGUENTA || m.fraco > 0f || m.olhado > 0f || m.cego > 0f || m.marcado > 0f

    /** Os bonecos de cada ult, em pixels do chão a partir do herói: os de dentro da forma (o 1º é o alvo) e os de fora. */
    private class Caso(val dentro: List<Pair<Float, Float>>, val fora: List<Pair<Float, Float>>, val mira: Float? = null)

    private fun noAngulo(graus: Float, d: Float): Pair<Float, Float> {
        val a = graus * PI.toFloat() / 180f
        return cos(a) * d to sin(a) * d
    }

    private fun caso(arma: Arma): Caso {
        val u = Habilidades.ultDa(arma)
        val atras = -40f to 0f
        return when (val f = u.forma) {
            is FormaDaUlt.NoHeroi -> Caso(listOf(f.raio * 0.5f to 0f), listOf(f.raio + 30f to 0f, 0f to -(f.raio + 30f), -(f.raio + 30f) to 0f))
            // O voo vai para onde o jogador mirar, até o fim do alcance.
            is FormaDaUlt.NoPonto -> if (u.mira == Mira.FRENTE) {
                Caso(listOf(f.ate to 0f), listOf(atras), mira = 0f)
            } else {
                val ponto = minOf(f.ate, 60f)
                Caso(listOf(ponto to 0f), listOf(atras, ponto to f.raio + 40f))
            }
            is FormaDaUlt.Cone -> Caso(listOf(f.raio * 0.6f to 0f), listOf(atras, f.raio + 30f to 0f, noAngulo(f.abertura / 2f + 30f, f.raio * 0.6f)))
            is FormaDaUlt.Linha -> Caso(listOf(f.comprimento * 0.6f to 0f), listOf(atras, f.comprimento * 0.5f to f.largura / 2f + 30f))
            is FormaDaUlt.Investida -> Caso(listOf(f.comprimento * 0.5f to 0f), listOf(atras, f.comprimento * 0.5f to f.largura / 2f + 30f))
            is FormaDaUlt.Alvo -> {
                val alvo = (if (f.salta > 0f) 40f else 60f) to 0f
                // As que pegam mais de um: os vizinhos do alvo, a corrente e o estouro em volta dele.
                val segundo = when (arma) {
                    Arma.BESTA_LEVE -> 60f to 28f
                    Arma.PUNHAIS_DE_OBSIDIANA -> 60f to 24f
                    Arma.ARCO_DOS_RAIOS -> 60f to 50f
                    else -> null
                }
                Caso(listOfNotNull(alvo, segundo), listOf(atras) + if (segundo == null) listOf(60f to 50f) else emptyList())
            }
            FormaDaUlt.Reforco -> Caso(emptyList(), listOf(atras))
        }
    }

    /** O reforço que cada ult sem área deixa no herói. */
    private fun reforco(arma: Arma): Reforco? = when (arma) {
        Arma.ESPADA_DA_VANGUARDA -> Reforco.RIPOSTA
        Arma.MACHADO_DE_BATALHA -> Reforco.FURIA_IMORTAL
        Arma.MACHADO_DO_SOL -> Reforco.FURIA_DO_SOL
        Arma.MARTELO_E_ESCUDO_PIPA -> Reforco.BASTIAO
        Arma.MARTELO_E_PAVES_LUNAR -> Reforco.MURALHA
        Arma.MALHO_E_ESCUDO_DO_SOL -> Reforco.SOL_INVICTO
        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> Reforco.ESPELHO
        Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> Reforco.CASCA
        Arma.ARCO_DE_OSSO_DE_DRAGAO -> Reforco.MIRA_DO_DRAGAO
        Arma.GARRAS_DE_DRAGAO -> Reforco.FRENESI
        Arma.BORDAO_DO_PEREGRINO -> Reforco.TRILHA
        Arma.CETRO_DO_LOTUS -> Reforco.MILAGRE
        Arma.GRIMORIO_DE_ESCAMAS -> Reforco.COURACA
        else -> null
    }

    /** Começa a ult da [arma] na batalha [b], mirando no [alvo]; devolve se a carga começou. */
    private fun comecar(b: Batalha, alvo: Inimigo?): Boolean {
        quietos(b)
        b.passo(Batalha.PASSO, Comando(ult = true, alvo = alvo))
        return b.ults.carregando
    }

    private fun esperar(b: Batalha, segundos: Float, aCada: () -> Unit = {}) {
        var t = 0f
        while (t < segundos) {
            quietos(b)
            b.passo(Batalha.PASSO)
            t += Batalha.PASSO
            aCada()
        }
    }

    @Test
    fun cadaUltPegaSoQuemEstaDentroDaForma() {
        val erros = mutableListOf<String>()
        for (arma in Arma.entries) {
            val c = caso(arma)
            val dentro = c.dentro.map { boneco(it.first, it.second) }
            val fora = c.fora.map { boneco(it.first, it.second) }
            // Um boneco com o corpo a 155 px, bem na frente: nenhuma ult chega nele.
            val longe = boneco(155f + Especie.BONECO.raio, 0f)
            val b = Batalha(campo, heroi(arma), dentro + fora + longe, zonaRaio = 200f)
            if (!comecar(b, dentro.firstOrNull())) {
                erros += "${arma.name}: a ult não começou"
                continue
            }
            if (c.mira != null) b.passo(Batalha.PASSO, Comando(mira = c.mira, alcanceDaMira = 1f))
            val pegos = mutableSetOf<Inimigo>()
            esperar(b, 12f) { for (m in b.inimigos) if (pegou(m)) pegos += m }
            for ((i, m) in dentro.withIndex()) if (m !in pegos) erros += "${arma.name}: o boneco em ${c.dentro[i]} está dentro e não foi pego"
            for ((i, m) in fora.withIndex()) if (m in pegos) erros += "${arma.name}: o boneco em ${c.fora[i]} está fora e foi pego"
            if (longe in pegos) erros += "${arma.name}: pegou o boneco a 155 px"
        }
        assertTrue(erros.isEmpty(), erros.joinToString("\n"))
    }

    @Test
    fun asUltsSemAreaDeixamUmReforco() {
        for (arma in Arma.entries) {
            val r = reforco(arma) ?: continue
            assertEquals(FormaDaUlt.Reforco, Habilidades.ultDa(arma).forma, arma.name)
            val b = Batalha(campo, heroi(arma), listOf(boneco(-40f, 0f)), zonaRaio = 200f)
            assertTrue(comecar(b, null), "${arma.name}: a ult não começou")
            while (b.ults.carregando) b.passo(Batalha.PASSO)
            b.passo(Batalha.PASSO)
            assertTrue(b.ults.tem(r), "${arma.name}: sem o reforço $r")
        }
        // Os de escudo enchem o escudo.
        val b = Batalha(campo, heroi(Arma.MARTELO_E_PAVES_LUNAR), listOf(boneco(-40f, 0f)), zonaRaio = 200f)
        comecar(b, null)
        esperar(b, Batalha.CARGA_DA_ULT + 0.5f)
        assertEquals((b.heroi.vidaMax * 0.5f).roundToInt(), b.heroi.escudo)
    }

    @Test
    fun nenhumaUltPassaDoMaisLonge() {
        for (arma in Arma.entries) {
            val f = Habilidades.ultDa(arma).forma
            assertTrue(f.alcance <= FormaDaUlt.MAIS_LONGE, "${arma.name}: alcance ${f.alcance}")
            when (f) {
                is FormaDaUlt.NoHeroi -> assertTrue(f.raio <= 56f, arma.name)
                is FormaDaUlt.NoPonto -> assertTrue(f.raio <= 48f, arma.name)
                is FormaDaUlt.Cone -> assertTrue(f.raio <= 110f, arma.name)
                is FormaDaUlt.Linha -> assertTrue(f.comprimento <= 150f && f.largura <= 16f, arma.name)
                is FormaDaUlt.Investida -> assertTrue(f.comprimento <= 110f, arma.name)
                is FormaDaUlt.Alvo -> assertTrue(f.ate <= 120f && f.salta <= 60f, arma.name)
                FormaDaUlt.Reforco -> Unit
            }
        }
    }

    /** Na carga, o arrasto (o ângulo) e a coroa (15° por passo) viram a linha para o outro boneco. */
    @Test
    fun aMiraViraALinha() {
        for (girando in listOf(false, true)) {
            val direita = boneco(60f, 0f)
            val baixo = boneco(0f, 60f)
            val b = Batalha(campo, heroi(Arma.LANCA_DE_GUERRA), listOf(direita, baixo), zonaRaio = 200f)
            assertTrue(comecar(b, direita))
            assertEquals(listOf(direita), b.ults.pegos, "a linha começa no alvo")
            b.passo(Batalha.PASSO, if (girando) Comando(giro = 6) else Comando(mira = PI.toFloat() / 2f))
            assertEquals(listOf(baixo), b.ults.pegos, "a mira virou para baixo")
            assertTrue(b.ults.carregando, "mirando, a carga espera")
            esperar(b, 3f)
            assertTrue(baixo.vida < AGUENTA)
            assertEquals(AGUENTA, direita.vida)
        }
    }

    /** As de ponto miram no alvo; tocar em outro monstro na carga troca o alvo. */
    @Test
    fun tocarNumMonstroTrocaOAlvo() {
        val perto = boneco(50f, 0f)
        val outro = boneco(0f, -60f)
        val b = Batalha(campo, heroi(Arma.CETRO_DA_ESTRELA), listOf(perto, outro), zonaRaio = 200f)
        assertTrue(comecar(b, perto))
        b.passo(Batalha.PASSO, Comando(alvo = outro))
        assertEquals(listOf(outro), b.ults.pegos)
        esperar(b, 3f)
        assertTrue(outro.vida < AGUENTA)
        assertEquals(AGUENTA, perto.vida)
    }

    /** A carga dura 0,5 s; mirando, pode ir até 1,5 s, nunca mais. Tocar a ult de novo solta na hora. */
    @Test
    fun aCargaTemLimiteEOSegundoToqueSolta() {
        val b = Batalha(campo, heroi(Arma.ESPADA_LONGA), listOf(boneco(30f, 0f)), zonaRaio = 200f)
        assertTrue(comecar(b, b.inimigos[0]))
        var parado = 0f
        while (b.ults.carregando) {
            b.passo(Batalha.PASSO, Comando(mira = 0.1f * (parado * 10f).toInt()))
            parado += Batalha.PASSO
        }
        assertTrue(parado <= Batalha.CARGA_MAXIMA + 0.02f, "a carga durou $parado s")
        assertTrue(parado > Batalha.CARGA_DA_ULT, "mirando, a carga esperou ($parado s)")

        val b2 = Batalha(campo, heroi(Arma.ESPADA_LONGA), listOf(boneco(30f, 0f)), zonaRaio = 200f)
        assertTrue(comecar(b2, b2.inimigos[0]))
        b2.passo(Batalha.PASSO, Comando(ult = true))
        assertFalse(b2.ults.carregando, "o segundo toque solta na hora")
    }

    /** Voltar o dedo ao botão cancela: nada sai e a energia volta. */
    @Test
    fun cancelarDevolveAEnergia() {
        val m = boneco(30f, 0f)
        val b = Batalha(campo, heroi(Arma.ESPADA_LONGA), listOf(m), zonaRaio = 200f)
        assertTrue(comecar(b, m))
        assertEquals(0, b.heroi.energia)
        b.passo(Batalha.PASSO, Comando(cancelarUlt = true))
        assertFalse(b.ults.carregando)
        assertEquals(Energia.MAXIMA, b.heroi.energia)
        assertEquals(0, b.estatisticas.ults)
        esperar(b, 1f)
        assertEquals(AGUENTA, m.vida)
    }

    /** As de alvo não começam sem um monstro ao alcance: a energia fica guardada. */
    @Test
    fun asDeAlvoEsperamUmMonstroAoAlcance() {
        val b = Batalha(campo, heroi(Arma.MACHADO_BARBADO), listOf(boneco(120f, 0f)), zonaRaio = 200f)
        assertFalse(comecar(b, b.inimigos[0]))
        assertEquals(Energia.MAXIMA, b.heroi.energia)
        assertTrue(b.efeitos.any { it is Efeito.Numero && it.texto == "LONGE" })
    }

    /** A fúria imortal segura o herói com 1 de vida; o milagre o levanta com metade. */
    @Test
    fun aFuriaEOMilagreSeguramOHeroi() {
        for (arma in listOf(Arma.MACHADO_DE_BATALHA, Arma.CETRO_DO_LOTUS)) {
            val javali = Inimigo(Especie.JAVALI, x0 + 30f, y0)
            val h = Lutador("Teste", 1, arma.tipo, vidaMax = 400, magiaMax = 15, x = x0, y = y0, arma = arma)
            h.energia = Energia.MAXIMA
            val b = Batalha(campo, h, listOf(javali), zonaRaio = 200f)
            b.passo(Batalha.PASSO, Comando(ult = true))
            while (b.ults.carregando) b.passo(Batalha.PASSO)
            h.vida = 3
            h.invulneravel = 0f
            var t = 0f
            while (b.estatisticas.golpesLevados == 0 && t < 10f) {
                h.faltaAtaque = 99f
                h.invulneravel = 0f
                b.passo(Batalha.PASSO)
                t += Batalha.PASSO
            }
            assertTrue(b.estatisticas.golpesLevados > 0, "${arma.name}: o javali não bateu")
            assertTrue(h.vivo, "${arma.name}: o herói caiu")
            if (arma == Arma.MACHADO_DE_BATALHA) assertEquals(1, h.vida) else assertEquals(h.vidaMax / 2, h.vida)
        }
    }

    private companion object {
        const val AGUENTA = 1_000_000
    }

    /** A arma da ult: a do herói ou, sem ela, a básica da classe. */
    @Test
    fun semArmaAUltEDaArmaBasicaDaClasse() {
        val h = Lutador("Teste", 1, TipoDeArma.ARCO, vidaMax = 400, magiaMax = 15, x = x0, y = y0)
        val b = Batalha(campo, h, listOf(boneco(40f, 0f)), zonaRaio = 200f)
        assertEquals(Arma.ARCO_DE_CACA, b.ults.arma)
    }
}
