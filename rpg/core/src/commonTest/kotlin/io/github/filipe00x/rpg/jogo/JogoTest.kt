package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotaoDaLuta
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.Toque
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * O jogo inteiro, jogado por toques: o título, a criação, o prólogo com as três lutas e a escolha da
 * classe, e depois o vale, andando livre pelo mapa (a loja, a estalagem, o treino, as missões, os baús,
 * os moradores, os bandos e o menu). Joga em três aparelhos: os dois relógios e um celular. As lutas são
 * do [Piloto], o jogador automático.
 */
class JogoTest {
    private val aparelhos = listOf(
        Aparelho.relogio(480),
        Aparelho.relogio(438),
        Aparelho.celular(1080, 2400, barraDeStatusPx = 120, barraDeGestosPx = 60),
    )

    private val dt = 1f / 30f

    // ---- Os ajudantes ---------------------------------------------------------------------------

    /** Anda o jogo, desenhando um quadro a cada tanto (como a tela faria, mas mais barato). */
    private fun Jogo.andar(segundos: Float, desenharACada: Int = 6) {
        var n = 0
        var t = 0f
        while (t < segundos) {
            atualizar(dt)
            if (n++ % desenharACada == 0) quadro()
            t += dt
        }
    }

    private fun Jogo.toque(chave: Any) {
        assertTrue(tocarEm(chave), "Sem o alvo $chave na tela $nomeDoModo (${ap.nome})")
        andar(0.1f)
    }

    /** Escolhe a opção da lista pelo texto, como o jogador faria: gira até ela e confirma. */
    private fun Jogo.escolher(texto: String) {
        val i = opcoes.indexOf(texto)
        assertTrue(i >= 0, "Sem a opção \"$texto\" em $nomeDoModo: $opcoes")
        girar(i - marcada)
        assertEquals(i, marcada, "A coroa não chegou em \"$texto\"")
        if (!tocarEm(Toque.Confirmar)) assertTrue(tocarEm(Toque.Opcao(i)), "Sem como tocar em \"$texto\"")
        andar(0.1f)
    }

    /** O jogador automático: o [Piloto] esquiva e ataca; sem alvo, ele persegue o monstro mais perto. */
    private fun piloto(): (Batalha) -> Comando {
        val piloto = Piloto()
        return { b ->
            val c = piloto.comando(b)
            val h = b.heroi
            val alvo = c.alvo ?: b.inimigos.filter { it.vivo }.minByOrNull { (it.x - h.x) * (it.x - h.x) + (it.y - h.y) * (it.y - h.y) }
            Comando(c.dx, c.dy, c.esquivar, c.simples, c.forte, c.ult, c.peito, c.pocao, alvo)
        }
    }

    /** Joga a luta de agora até o fim com o piloto. */
    private fun Jogo.lutar(maximo: Float = 240f) {
        assertTrue(emLuta, "Não está numa luta: $nomeDoModo")
        autoLuta = piloto()
        var t = 0f
        while (emLuta && t < maximo) {
            andar(1f)
            t += 1f
        }
        autoLuta = null
        assertFalse(emLuta, "A luta não acabou em $maximo s (${ap.nome})")
    }

    private fun Jogo.salvo(): String? = tirarEventos().filterIsInstance<Evento.Salvar>().lastOrNull()?.texto

    /** Cria o herói: o nome pelo teclado, a heroína pela coroa, a pele por um toque na amostra. */
    private fun Jogo.criar(nome: String) {
        escolher("Novo jogo")
        assertEquals("criacao", nomeDoModo)
        toque(Toque.Nome)
        val pedido = tirarEventos().filterIsInstance<Evento.PedirNome>().single()
        assertEquals("Herói", pedido.atual)
        definirNome(nome)
        girar(1)
        toque(Toque.Valor(CampoDaCriacao.PELE.ordinal, 2))
        toque(Toque.Confirmar)
    }

    /** Joga a história até o vale livre. [recusar]: recusa a bênção uma vez antes de aceitar. */
    private fun Jogo.jogarOPrologo(classe: TipoDeArma, recusar: Boolean): List<String> {
        val vistas = mutableListOf<String>()
        var recusou = false
        var voltas = 0
        while (nomeDoModo != "mapa") {
            if (voltas++ > 600) fail("Preso em $nomeDoModo (${ap.nome})")
            if (vistas.lastOrNull() != nomeDoModo) vistas += nomeDoModo
            when {
                nomeDoModo.startsWith("conversa") -> when {
                    !esperandoEscolha -> toque(Toque.Confirmar)
                    recusar && !recusou && cenaAgora == "prologo.bencao" -> {
                        toque(Toque.Opcao(1))
                        recusou = true
                        assertEquals("prologo.recusa", cenaAgora)
                    }
                    else -> toque(Toque.Opcao(0))
                }
                nomeDoModo.startsWith("luta") -> {
                    lutar()
                    assertEquals("vitoria", nomeDoModo, textoDoMenu)
                    escolher("Continuar")
                }
                nomeDoModo == "classe" -> escolher(classe.classe)
                else -> fail("Tela fora do prólogo: $nomeDoModo")
            }
        }
        if (recusar) assertTrue(recusou)
        return vistas
    }

    /**
     * Vai a pé até o ponto [id] do mapa, como se o jogador tocasse nele, e espera chegar: a tela troca (a
     * loja, a estalagem) ou aparece a fala (uma placa, um baú). Tira os bandos do caminho antes.
     */
    private fun Jogo.irAo(id: String, maximo: Float = 40f) {
        assertEquals("mapa", nomeDoModo)
        assertNull(falaNoMapa)
        assertNotNull(exploracaoAgora).bandos.clear()
        irAoPonto(id)
        var espera = 0f
        while (nomeDoModo == "mapa" && falaNoMapa == null && espera < maximo) {
            andar(0.25f)
            espera += 0.25f
        }
        assertTrue(nomeDoModo != "mapa" || falaNoMapa != null, "Não chegou em $id (${ap.nome})")
    }

    /** Lê a fala do mapa até o fim, tocando para passar. Devolve os textos que apareceram. */
    private fun Jogo.lerAteOFim(): List<String> {
        val textos = mutableListOf<String>()
        var voltas = 0
        while (true) {
            val f = falaNoMapa ?: break
            if (voltas++ > 40) fail("A fala não acaba: $f")
            if (textos.lastOrNull() != f) textos += f
            toque(Toque.Confirmar)
        }
        return textos
    }

    /** Uma partida já no vale livre, no [nivel], aberta pelo "Continuar" do título. */
    private fun noVale(ap: Aparelho, nivel: Int = 1, preparar: (Partida) -> Unit = {}): Jogo {
        val p = Partida(Aparencia("Bia"))
        p.passo = "vale"
        p.escolherClasse(TipoDeArma.ESPADA)
        repeat(nivel - 1) { if (p.nivel < nivel) p.ganharExperiencia(Progressao.experienciaPara(p.nivel) - p.experiencia) }
        assertEquals(nivel, p.nivel)
        preparar(p)
        val j = Jogo(ap, p.salvar())
        j.escolher("Continuar")
        assertEquals("mapa", j.nomeDoModo)
        return j
    }

    // ---- Os testes ------------------------------------------------------------------------------

    @Test
    fun oRoteiroDoPrologoBateComAsFalas() {
        Enredo.conferir()
        assertEquals("acorda", Enredo.PRIMEIRO)
        assertEquals("vale", Enredo.PASSOS.last().id)
        assertEquals("vale", Enredo.depois("vale").id)
        assertEquals(Enredo.PRIMEIRO, Enredo.passo("passo que não existe").id)
    }

    @Test
    fun oPrologoInteiroSeJogaPorToquesEmCadaAparelho() {
        val classes = listOf(TipoDeArma.ESPADA, TipoDeArma.ARCO, TipoDeArma.CAJADO)
        for ((ap, classe) in aparelhos.zip(classes)) {
            val j = Jogo(ap)
            assertEquals("titulo", j.nomeDoModo)
            assertEquals(listOf("Novo jogo", "Opções"), j.opcoes)
            j.criar("Lia")
            val p = assertNotNull(j.partida)
            assertEquals("Lia", p.aparencia.nome)
            assertEquals("Heroína", p.aparencia.genero.nome)

            val telas = j.jogarOPrologo(classe, recusar = ap.redondo)
            for (t in listOf("conversa:acorda", "luta:treino", "classe", "luta:javali", "conversa:bencao", "conversa:partida")) {
                assertTrue(t in telas, "Faltou a tela $t (${ap.nome}): $telas")
            }
            assertEquals("vale", p.passo)
            assertEquals(classe, p.tipo)
            assertEquals(Progressao.PROFICIENCIA_DA_PRIMEIRA_CLASSE, p.proficiencia(classe))
            assertTrue(Companheiro.AKARI in p.companheiros, "A Akari entra no grupo na partida")
            assertTrue(p.nivel >= 2, "As três lutas do prólogo valem ao menos um nível (${p.nivel})")
            assertTrue(p.ouro > 0)

            // O salvamento automático: a última partida salva continua de onde parou.
            val texto = assertNotNull(j.salvo())
            val outra = Jogo(ap, texto)
            assertEquals(listOf("Continuar", "Novo jogo", "Opções"), outra.opcoes)
            outra.escolher("Continuar")
            assertEquals("mapa", outra.nomeDoModo)
            assertEquals(p.nivel, outra.partida!!.nivel)
            assertEquals(p.ouro, outra.partida!!.ouro)
            assertEquals(p.tipo, outra.partida!!.tipo)
        }
    }

    @Test
    fun oValeTemLojaEstalagemTreinoMissoesEMenu() {
        for (ap in aparelhos) {
            val j = Jogo(ap)
            j.criar("Teo")
            j.jogarOPrologo(TipoDeArma.LANCA, recusar = false)
            val p = j.partida!!

            // A estalagem e a poção.
            p.ouro = 500
            p.pocoes = 2
            j.irAo("estalagem")
            assertEquals("estalagem", j.nomeDoModo)
            j.escolher("Comprar poção")
            assertEquals(3, p.pocoes)
            assertEquals(500 - Progressao.PRECO_DA_POCAO, p.ouro)
            p.vida = 1
            j.escolher("Descansar")
            assertEquals(p.vidaMax, p.vida)
            j.escolher("Voltar")
            assertEquals("mapa", j.nomeDoModo)

            // A forja do Tetsu: a primeira lança da loja já está na mão; a segunda se compra e vai para a mão.
            j.irAo("forja")
            assertEquals("loja", j.nomeDoModo)
            val antes = p.equipamento.arma!!.arma
            j.toque(Toque.Confirmar)
            assertEquals("Você já usa esta peça.", j.avisoAgora)
            j.girar(1)
            val ouroAntes = p.ouro
            j.toque(Toque.Confirmar)
            assertTrue(p.ouro < ouroAntes, "A compra não cobrou: ${j.avisoAgora}")
            assertTrue(p.equipamento.arma!!.arma != antes)
            assertTrue(p.mochila.isNotEmpty(), "A lança velha vai para a mochila")
            // A armadura: a aba das placas e a compra da primeira peça (o elmo).
            j.toque(Toque.Aba(1))
            val ouroDoElmo = p.ouro
            j.toque(Toque.Confirmar)
            assertTrue(p.ouro < ouroDoElmo, "Não comprou o elmo: ${j.avisoAgora}")
            assertNotNull(p.equipamento.cabeca)
            assertTrue(j.voltar())
            assertEquals("mapa", j.nomeDoModo)

            // A cabana do Piaro: a segunda simples ainda está presa; com o uso da arma, ela libera.
            j.irAo("cabana")
            assertEquals("treino", j.nomeDoModo)
            val segunda = Habilidades.simples(p.tipo)[1]
            assertTrue(segunda.proficiencia > p.proficiencia())
            j.girar(1)
            j.toque(Toque.Confirmar)
            assertEquals("Libera na proficiência ${segunda.proficiencia}.", j.avisoAgora)
            p.usarArma(p.tipo, (p.proficiencia() until segunda.proficiencia).sumOf { Progressao.usoPara(it) })
            assertEquals(segunda.proficiencia, p.proficiencia())
            j.toque(Toque.Confirmar)
            assertEquals(segunda, p.montagem().simples, j.avisoAgora ?: "")
            assertTrue(j.voltar())
            assertEquals("mapa", j.nomeDoModo)

            // O quadro de missões: a primeira missão, ganha, paga o prêmio e fica marcada.
            j.irAo("quadro")
            assertEquals("missoes", j.nomeDoModo)
            val missao = Missoes.DO_VALE.first()
            val nivelAntes = p.nivel
            val xpAntes = p.experiencia + (1 until p.nivel).sumOf { Progressao.experienciaPara(it) }
            val ouroDaMissao = p.ouro
            j.escolher(missao.nome)
            j.lutar()
            assertEquals("vitoria", j.nomeDoModo, j.textoDoMenu)
            assertTrue("missao.${missao.id}" in p.marcos)
            assertTrue(p.ouro >= ouroDaMissao + missao.ouro)
            val xpDepois = p.experiencia + (1 until p.nivel).sumOf { Progressao.experienciaPara(it) }
            assertTrue(xpDepois >= xpAntes + missao.experiencia(nivelAntes))
            j.escolher("Continuar")
            assertEquals("mapa", j.nomeDoModo)

            // A estrada do Bosque ainda está fechada: chegando lá, o herói lê o porquê.
            j.irAo("saida")
            assertEquals("mapa", j.nomeDoModo)
            assertTrue("Toca das Brasas" in j.lerAteOFim().joinToString(" "))
            assertNull(j.falaNoMapa)

            // O menu: o status, a vibração e a saída para o título.
            assertTrue(j.voltar())
            assertEquals("menu", j.nomeDoModo)
            j.escolher("Status")
            assertEquals("status", j.nomeDoModo)
            assertTrue(j.voltar())
            j.escolher("Mochila")
            assertEquals("mochila", j.nomeDoModo)
            assertTrue(j.voltar())
            j.escolher("Vibração")
            assertFalse(p.vibracao)
            j.escolher("Vibração")
            assertTrue(p.vibracao)
            j.escolher("Sair para o título")
            assertEquals("titulo", j.nomeDoModo)
            assertFalse(j.voltar(), "No título, o voltar fecha o app")
        }
    }

    @Test
    fun naLutaOsToquesMiramEAtacamEAPausaFoge() {
        for (ap in aparelhos) {
            val p = Partida(Aparencia("Bia"))
            p.passo = "vale"
            p.escolherClasse(TipoDeArma.ESPADA)
            val j = Jogo(ap, p.salvar())
            j.escolher("Continuar")
            j.irAo("quadro")
            j.escolher(Missoes.DO_VALE.first().nome)
            assertTrue(j.emLuta)
            val b = assertNotNull(j.lutaAtual)

            // Os botões existem e respondem ao toque.
            val chaves = j.alvos().map { it.chave }
            for (botao in listOf(BotaoDaLuta.SIMPLES, BotaoDaLuta.FORTE, BotaoDaLuta.ULT, BotaoDaLuta.ESQUIVA, BotaoDaLuta.POCAO)) {
                assertTrue(botao in chaves, "Sem o botão $botao (${ap.nome})")
            }
            if (!ap.redondo) assertTrue(BotaoDaLuta.DIRECIONAL in chaves && BotaoDaLuta.PAUSA in chaves)

            // A coroa troca o alvo entre os monstros acordados.
            j.girar(1)
            j.andar(0.1f)
            val primeiro = b.heroi.alvo
            assertNotNull(primeiro)
            j.girar(1)
            j.andar(0.1f)
            assertTrue(b.heroi.alvo !== primeiro, "A coroa não trocou o alvo")

            // Tocar num monstro que aparece na tela o marca como alvo.
            val monstro = j.alvos().map { it.chave }.filterIsInstance<Inimigo>().firstOrNull { it !== b.heroi.alvo }
            if (monstro != null) {
                j.toque(monstro)
                assertTrue(b.heroi.alvo === monstro)
            }

            // A esquiva gasta uma carga.
            val cargas = b.heroi.esquiva.cargas
            j.toque(BotaoDaLuta.ESQUIVA)
            assertTrue(b.heroi.esquiva.cargas < cargas || b.heroi.arrancada > 0f, "A esquiva não saiu (${ap.nome})")

            // O voltar abre a pausa; dela se foge de uma missão.
            assertTrue(j.voltar())
            assertEquals("pausa", j.nomeDoModo)
            assertEquals(listOf("Continuar", "Fugir", "Sair para o título"), j.opcoes)
            j.escolher("Fugir")
            assertEquals("mapa", j.nomeDoModo)
            assertEquals("Você fugiu da luta.", j.avisoAgora)
            assertFalse("missao.${Missoes.DO_VALE.first().id}" in p.marcos)
        }
    }

    @Test
    fun aDerrotaNaMissaoCustaOuroENaHistoriaRecomeca() {
        val ap = aparelhos.last()
        val p = Partida(Aparencia("Rui"))
        p.passo = "vale"
        p.escolherClasse(TipoDeArma.ESPADA)
        p.ouro = 100
        p.pocoes = 0
        p.vida = 1
        val j = Jogo(ap, p.salvar())
        j.escolher("Continuar")
        j.irAo("quadro")
        j.escolher(Missoes.DO_VALE.last().nome)
        assertTrue(j.emLuta)
        j.autoLuta = { Comando.NADA }
        var t = 0f
        while (j.emLuta && t < 300f) {
            j.andar(1f)
            t += 1f
        }
        assertEquals("derrota", j.nomeDoModo)
        val partida = j.partida!!
        assertEquals(90, partida.ouro)
        assertEquals(partida.vidaMax, partida.vida)
        j.escolher("Continuar")
        assertEquals("mapa", j.nomeDoModo)

        // Na história, cair só recomeça a luta.
        val q = Partida(Aparencia("Rui"))
        q.passo = "javali.luta"
        q.pocoes = 0
        q.vida = 1
        val k = Jogo(ap, q.salvar())
        k.escolher("Continuar")
        assertEquals("luta:javali", k.nomeDoModo)
        k.autoLuta = { Comando.NADA }
        t = 0f
        while (k.emLuta && t < 300f) {
            k.andar(1f)
            t += 1f
        }
        assertEquals("derrota", k.nomeDoModo)
        k.escolher("Tentar de novo")
        assertEquals("luta:javali", k.nomeDoModo)
        assertEquals("javali.luta", k.partida!!.passo)
    }

    @Test
    fun oSalvamentoGuardaTudo() {
        val p = Partida(Aparencia("Ana"))
        p.escolherClasse(TipoDeArma.CETRO)
        p.ganharExperiencia(500)
        p.usarArma(TipoDeArma.CETRO, 30)
        p.ouro = 321
        p.pocoes = 4
        p.passo = "vale"
        p.marcos += "missao.vale.javalis"
        p.companheiros += Companheiro.AKARI
        p.vibracao = false
        val q = assertNotNull(Partida.carregar(p.salvar()))
        assertEquals(p.salvar(), q.salvar())
        assertEquals(p.nivel, q.nivel)
        assertEquals(p.proficiencia(TipoDeArma.CETRO), q.proficiencia(TipoDeArma.CETRO))
        assertEquals(p.uso(TipoDeArma.CETRO), q.uso(TipoDeArma.CETRO))
        assertEquals(listOf(Companheiro.AKARI), q.companheiros)
        assertFalse(q.vibracao)
        assertEquals(null, Partida.carregar("lixo"))
    }

    @Test
    fun aExperienciaSobeOsNiveisEAProficiencia() {
        val p = Partida(Aparencia("Ana"))
        assertEquals(1, p.nivel)
        assertEquals(100, Progressao.experienciaPara(1))
        assertEquals(listOf(2), p.ganharExperiencia(100))
        assertEquals(0, p.experiencia)
        assertEquals(listOf(3, 4), p.ganharExperiencia(Progressao.experienciaPara(2) + Progressao.experienciaPara(3)))
        assertEquals(p.vidaMax, p.vida)
        assertEquals(listOf(2), p.usarArma(TipoDeArma.LANCA, Progressao.usoPara(1)))
        assertEquals(2, p.proficiencia(TipoDeArma.LANCA))
    }

    // ---- O mapa livre ---------------------------------------------------------------------------

    /** Um toque no chão leva o herói até lá; arrastar o dedo faz ele ir atrás. */
    @Test
    fun oHeroiAndaAteOndeODedoTocaNaTela() {
        for (ap in aparelhos) {
            val j = noVale(ap)
            val ex = assertNotNull(j.exploracaoAgora)
            ex.bandos.clear()
            for (m in ex.moradores) m.oculto = true
            j.andar(0.2f)
            val h = ex.heroi
            // Os tiles livres logo acima do herói, sem ponto (que levaria à porta dele).
            fun livresPerto(): List<Pair<Int, Int>> = (-3..-1).flatMap { dl -> (-2..2).map { dc -> h.coluna + dc to h.linha + dl } }
                .filter { (c, l) -> ex.campo.dentro(c, l) && ex.livreParaOHeroi(c, l) && ex.mapa.pontos.none { it.contem(c, l) } }
                .filter { (c, l) -> Rotas.entre(ex.campo, h.coluna to h.linha, c to l, ex::livreParaOHeroi).isNotEmpty() }
            val alvo = livresPerto().firstOrNull() ?: fail("Sem chão livre perto de ${h.coluna}, ${h.linha}")
            val (x, y) = assertNotNull(j.pixelDoTile(alvo.first, alvo.second))
            j.tocar(x, y)
            j.andar(3f)
            assertEquals(alvo, h.coluna to h.linha, "O toque em $alvo não levou o herói (${ap.nome})")
            assertEquals("mapa", j.nomeDoModo)

            // O arrasto: o herói vai atrás do dedo, até onde ele parou.
            val (a, b) = livresPerto().let { it.first() to it.last() }
            val (x1, y1) = assertNotNull(j.pixelDoTile(a.first, a.second))
            j.apertar(7, x1, y1)
            j.andar(0.2f)
            val (x2, y2) = assertNotNull(j.pixelDoTile(b.first, b.second))
            j.arrastar(7, x2, y2)
            j.andar(3f)
            j.soltar(7, x2, y2)
            assertEquals(b, h.coluna to h.linha, "O arrasto até $b não levou o herói (${ap.nome})")
        }
    }

    /** Tocar num morador leva o herói até o lado dele; a fala aparece por cima do mapa e muda na volta. */
    @Test
    fun osMoradoresConversamPorCimaDoMapa() {
        for (ap in aparelhos) {
            val j = noVale(ap)
            val ex = assertNotNull(j.exploracaoAgora)
            ex.bandos.clear()
            j.falarCom(Personagem.VO_UME)
            var t = 0f
            while (j.falaNoMapa == null && t < 20f) {
                j.andar(0.25f)
                t += 0.25f
            }
            assertEquals("mapa", j.nomeDoModo, "A conversa é no próprio mapa")
            val vo = ex.moradores.first { it.morador.quem == Personagem.VO_UME }
            assertEquals(1, abs(vo.coluna - ex.heroi.coluna) + abs(vo.linha - ex.heroi.linha), "O herói fala do lado dela")
            val primeira = j.lerAteOFim()
            assertTrue(primeira.isNotEmpty(), "A Vó Ume não disse nada (${ap.nome})")
            assertTrue(primeira.none { "{" in it }, "Marca sem trocar: $primeira")
            // Na segunda conversa, ela diz outra coisa.
            j.falarCom(Personagem.VO_UME)
            t = 0f
            while (j.falaNoMapa == null && t < 20f) {
                j.andar(0.25f)
                t += 0.25f
            }
            val segunda = j.lerAteOFim()
            assertTrue(segunda.isNotEmpty() && segunda != primeira, "A fala não mudou: $segunda")
            // O voltar encerra uma conversa no meio.
            j.falarCom(Personagem.TETSU)
            t = 0f
            while (j.falaNoMapa == null && t < 20f) {
                j.andar(0.25f)
                t += 0.25f
            }
            assertNotNull(j.falaNoMapa)
            assertTrue(j.voltar())
            assertNull(j.falaNoMapa)
            assertEquals("mapa", j.nomeDoModo)
        }
    }

    /** Cada baú dá o prêmio uma vez só; a cama da casa cura. */
    @Test
    fun oBauDaOPremioUmaVezSoEACamaCura() {
        val j = noVale(aparelhos.last()) {
            it.ouro = 0
            it.pocoes = 0
        }
        val p = assertNotNull(j.partida)
        val (ouro, pocoes) = Jogo.PREMIOS_DOS_BAUS.getValue("bau.celeiro")
        j.irAo("bau.celeiro")
        assertTrue("$ouro de ouro" in assertNotNull(j.falaNoMapa))
        j.lerAteOFim()
        assertEquals(ouro, p.ouro)
        assertEquals(pocoes, p.pocoes)
        assertTrue("bau.celeiro" in p.marcos)
        // Aberto, ele fica vazio.
        j.irAo("bau.celeiro")
        assertTrue(assertNotNull(j.falaNoMapa).startsWith("Vazio"))
        j.lerAteOFim()
        assertEquals(ouro, p.ouro)
        // A cama da Vó Ume cura de graça.
        p.vida = 1
        j.irAo("casa")
        assertTrue("Vida e magia cheias" in assertNotNull(j.falaNoMapa))
        assertEquals(p.vidaMax, p.vida)
        j.lerAteOFim()
        assertEquals("mapa", j.nomeDoModo)
    }

    /** O bando que vê o herói corre até ele, e a luta começa ali mesmo; vencido, ele some do mapa. */
    @Test
    fun oBandoQueEncostaComecaALutaAliMesmoEVencidoSomeDoMapa() {
        for (ap in aparelhos) {
            val j = noVale(ap, nivel = 4)
            val ex = assertNotNull(j.exploracaoAgora)
            ex.bandos.clear()
            val (hc, hl) = Caminhos.perto(ex.campo, 20, 22)
            ex.porHeroi(hc, hl)
            val (bc, bl) = Caminhos.perto(ex.campo, hc - 3, hl)
            val bando = BandoNoMapa(Bandos.DO_VALE.first { it.id == "javalis" }, 1, bc, bl, semente = 3)
            ex.bandos += bando
            var t = 0f
            var viuOAlerta = false
            while (j.nomeDoModo == "mapa" && t < 8f) {
                j.andar(0.1f, desenharACada = 1)
                if (bando.alerta >= 0f) viuOAlerta = true
                t += 0.1f
            }
            assertTrue(viuOAlerta)
            assertEquals("luta:bando.javalis", j.nomeDoModo, "O bando não começou a luta (${ap.nome})")
            j.lutar()
            assertEquals("vitoria", j.nomeDoModo, j.textoDoMenu)
            j.escolher("Continuar")
            assertEquals("mapa", j.nomeDoModo)
            val depois = assertNotNull(j.exploracaoAgora)
            assertTrue(depois === ex, "O mapa é o mesmo de antes da luta")
            assertFalse(bando in depois.bandos, "O bando vencido sai do mapa")
            // O herói volta a andar de onde a luta acabou, perto de onde ela começou.
            val h = depois.heroi
            assertTrue(abs(h.coluna - hc) + abs(h.linha - hl) <= 12, "O herói voltou longe: ${h.coluna}, ${h.linha}")
        }
    }

    /** Fugir de um bando faz ele voltar para a toca, sem emendar outra luta na saída. */
    @Test
    fun fugirDoBandoDeixaEleQuietoUmTempo() {
        val ap = aparelhos.last()
        val j = noVale(ap, nivel = 3)
        val ex = assertNotNull(j.exploracaoAgora)
        ex.bandos.clear()
        val (hc, hl) = Caminhos.perto(ex.campo, 20, 22)
        ex.porHeroi(hc, hl)
        val (bc, bl) = Caminhos.perto(ex.campo, hc - 2, hl)
        val bando = BandoNoMapa(Bandos.DO_VALE.first { it.id == "corvos" }, 1, bc, bl, semente = 8)
        ex.bandos += bando
        var t = 0f
        while (j.nomeDoModo == "mapa" && t < 8f) {
            j.andar(0.1f)
            t += 0.1f
        }
        assertTrue(j.emLuta)
        assertTrue(j.voltar())
        j.escolher("Fugir")
        assertEquals("mapa", j.nomeDoModo)
        assertTrue(bando in ex.bandos, "Quem foge não vence o bando")
        assertTrue(bando.calma > 0f)
        j.andar(2f)
        assertEquals("mapa", j.nomeDoModo, "O bando emendou outra luta")
    }

    /** O mapa guarda onde o herói parou: o jogo salvo volta dali. */
    @Test
    fun oJogoSalvoVoltaDeOndeOHeroiParou() {
        val ap = aparelhos.first()
        val j = noVale(ap)
        val ex = assertNotNull(j.exploracaoAgora)
        ex.bandos.clear()
        val destino = Caminhos.perto(ex.campo, 11, 16)
        ex.andarAte(destino.first, destino.second)
        j.andar(6f)
        val p = assertNotNull(j.partida)
        assertEquals(destino, p.coluna to p.linha)
        // Abrir o menu salva.
        assertTrue(j.voltar())
        assertEquals("menu", j.nomeDoModo)
        val texto = assertNotNull(j.salvo())
        val outra = Jogo(ap, texto)
        outra.escolher("Continuar")
        val h = assertNotNull(outra.exploracaoAgora).heroi
        assertEquals(destino, h.coluna to h.linha)
        // E o menu volta para o mapa, no mesmo lugar.
        j.escolher("Continuar")
        assertEquals("mapa", j.nomeDoModo)
        assertEquals(destino, ex.heroi.coluna to ex.heroi.linha)
    }
}
