package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.mundo.TipoLugar
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotaoDaLuta
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.Toque
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * O jogo inteiro, jogado por toques: o título, a criação, o prólogo com as três lutas e a escolha da
 * classe, e depois o vale (a vila, a loja, a estalagem, o treino, as missões e o menu). Joga em três
 * aparelhos: os dois relógios e um celular. As lutas são do [Piloto], o jogador automático.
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

    private fun lugar(t: TipoLugar) = ValeDoTrigo.mapa.lugares.indexOfFirst { it.tipo == t }

    /** Vai a um lugar do mapa: no relógio, a coroa e um toque na placa; no celular, o botão do lugar. */
    private fun Jogo.irPara(t: TipoLugar) {
        assertEquals("mapa", nomeDoModo)
        val i = lugar(t)
        if (ap.redondo) {
            girar(i - marcada)
            toque(Toque.Confirmar)
        } else {
            toque(Toque.Opcao(i))
        }
        var espera = 0f
        while (nomeDoModo == "mapa" && espera < 10f) {
            andar(0.5f)
            espera += 0.5f
        }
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
    fun oValeTemVilaLojaEstalagemTreinoMissoesEMenu() {
        for (ap in aparelhos) {
            val j = Jogo(ap)
            j.criar("Teo")
            j.jogarOPrologo(TipoDeArma.LANCA, recusar = false)
            val p = j.partida!!

            // A vila, a estalagem e a poção.
            p.ouro = 500
            p.pocoes = 2
            j.irPara(TipoLugar.VILA)
            assertEquals("vila", j.nomeDoModo)
            j.escolher("Estalagem")
            j.escolher("Comprar poção")
            assertEquals(3, p.pocoes)
            assertEquals(500 - Progressao.PRECO_DA_POCAO, p.ouro)
            p.vida = 1
            j.escolher("Descansar")
            assertEquals(p.vidaMax, p.vida)
            j.escolher("Voltar")
            assertEquals("vila", j.nomeDoModo)

            // A loja: a primeira lança da loja já está na mão; a segunda se compra e vai para a mão.
            j.escolher("Loja")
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
            assertEquals("vila", j.nomeDoModo)

            // O campo de treino: a segunda simples ainda está presa; com o uso da arma, ela libera.
            j.escolher("Campo de treino")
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
            assertEquals("vila", j.nomeDoModo)
            j.escolher("Sair da vila")
            assertEquals("mapa", j.nomeDoModo)

            // O quadro de missões: a primeira missão, ganha, paga o prêmio e fica marcada.
            j.irPara(TipoLugar.MISSOES)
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

            // A estrada do Bosque ainda está fechada.
            j.irPara(TipoLugar.SAIDA)
            assertEquals("estrada", j.nomeDoModo)
            j.escolher("Voltar")
            assertEquals("mapa", j.nomeDoModo)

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
            val p = Partida(io.github.filipe00x.rpg.arte.Aparencia("Bia"))
            p.passo = "vale"
            p.escolherClasse(TipoDeArma.ESPADA)
            val j = Jogo(ap, p.salvar())
            j.escolher("Continuar")
            j.irPara(TipoLugar.MISSOES)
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
        val p = Partida(io.github.filipe00x.rpg.arte.Aparencia("Rui"))
        p.passo = "vale"
        p.escolherClasse(TipoDeArma.ESPADA)
        p.ouro = 100
        p.pocoes = 0
        p.vida = 1
        val j = Jogo(ap, p.salvar())
        j.escolher("Continuar")
        j.irPara(TipoLugar.MISSOES)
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
        val q = Partida(io.github.filipe00x.rpg.arte.Aparencia("Rui"))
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
        val p = Partida(io.github.filipe00x.rpg.arte.Aparencia("Ana"))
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
        val p = Partida(io.github.filipe00x.rpg.arte.Aparencia("Ana"))
        assertEquals(1, p.nivel)
        assertEquals(100, Progressao.experienciaPara(1))
        assertEquals(listOf(2), p.ganharExperiencia(100))
        assertEquals(0, p.experiencia)
        assertEquals(listOf(3, 4), p.ganharExperiencia(Progressao.experienciaPara(2) + Progressao.experienciaPara(3)))
        assertEquals(p.vidaMax, p.vida)
        assertEquals(listOf(2), p.usarArma(TipoDeArma.LANCA, Progressao.usoPara(1)))
        assertEquals(2, p.proficiencia(TipoDeArma.LANCA))
    }
}
