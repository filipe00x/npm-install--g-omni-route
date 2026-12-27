package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.combate.diferencaDeAngulo
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotaoDaLuta
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.TelaLuta
import io.github.filipe00x.rpg.telas.Toque
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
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
        esperarAsOpcoes()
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
        val qual = nomeDoModo
        var t = 0f
        while (emLuta && t < maximo) {
            andar(1f)
            t += 1f
        }
        autoLuta = null
        assertFalse(emLuta, "A $qual não acabou em $maximo s (${ap.nome}): ${lutaAtual?.let { comoEsta(it) }}")
    }

    /** Como a luta está, para o teste dizer onde ela parou. */
    private fun comoEsta(b: Batalha): String {
        val h = b.heroi
        val monstros = b.inimigos.filter { it.vivo }.joinToString { "${it.especie.nome} ${it.vida}/${it.vidaMax} em (${it.x.toInt()}, ${it.y.toInt()})" }
        return "o herói com ${h.vida}/${h.vidaMax} em (${h.x.toInt()}, ${h.y.toInt()}); vivos: $monstros"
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

    /**
     * A escolha da classe, como um jogador faria: espera o baú abrir, gira o anel até a arma, confirma e vê a
     * cena até o fim. Na metade das vezes o anel vai pelo toque na arma vizinha em vez da coroa.
     */
    private fun Jogo.despertar(classe: TipoDeArma) {
        assertTrue(opcoes.contains(classe.classe), "Sem ${classe.classe} no baú: $opcoes")
        andar(4f)
        // Toques seguidos na seta, com o anel ainda girando, andam uma arma cada um.
        val primeira = marcada
        repeat(3) { toque(Toque.Girar(1)) }
        assertEquals((primeira + 3) % opcoes.size, marcada, "Três toques na seta andam três armas (${ap.nome})")
        var voltas = 0
        while (opcoes[marcada] != classe.classe) {
            if (voltas++ > opcoes.size) fail("O anel não chega em ${classe.classe}: parou em ${opcoes[marcada]} (${ap.nome})")
            andar(0.6f)
            if (marcada % 2 == 0) toque(Toque.Girar(1)) else toque(Toque.Opcao((marcada + 1) % opcoes.size))
        }
        toque(Toque.Confirmar)
        assertEquals("classe", nomeDoModo)
        assertTrue(opcoes.isEmpty(), "A arma já desce para a mão do herói: não dá mais para trocar")
        andar(4.2f)
        toque(Toque.Confirmar)
        assertTrue(nomeDoModo.startsWith("conversa"), "O Piaro comenta a escolha depois da cena: $nomeDoModo")
    }

    /** Joga a história até o vale livre. [recusar]: recusa a bênção uma vez antes de aceitar. */
    private fun Jogo.jogarOPrologo(classe: TipoDeArma, recusar: Boolean): List<String> {
        val vistas = mutableListOf<String>()
        var recusou = false
        var voltas = 0
        while (nomeDoModo != "mapa") {
            if (voltas++ > 600) fail("Preso em $nomeDoModo (${ap.nome})")
            if (vistas.lastOrNull() != nomeDoModo) vistas += nomeDoModo
            lerAPagina()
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
                nomeDoModo == "classe" -> despertar(classe)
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
            lerAPagina()
            toque(Toque.Confirmar)
        }
        return textos
    }

    /** Espera a fala aparecer por cima do mapa (o herói ainda está andando até quem fala). */
    private fun Jogo.esperarFala(maximo: Float = 20f) {
        var t = 0f
        while (falaNoMapa == null && t < maximo) {
            andar(0.25f)
            t += 0.25f
        }
        assertNotNull(falaNoMapa, "A fala não apareceu em $maximo s (${ap.nome})")
    }

    /** Lê a fala do mapa até a página das escolhas, sem responder. Devolve os textos que apareceram. */
    private fun Jogo.lerAtePergunta(): List<String> {
        val textos = mutableListOf<String>()
        var voltas = 0
        while (true) {
            val f = falaNoMapa ?: fail("A conversa acabou sem pergunta: $textos")
            if (textos.lastOrNull() != f) textos += f
            lerAPagina()
            if (perguntaNoMapa) return textos
            if (voltas++ > 40) fail("A fala não chega na pergunta: $f")
            toque(Toque.Confirmar)
        }
    }

    /** Responde a pergunta do mapa tocando na opção [i]. */
    private fun Jogo.responder(i: Int) {
        assertTrue(perguntaNoMapa, "Não há pergunta no mapa (${ap.nome})")
        toque(Toque.Opcao(i))
    }

    /** A distância, em tiles, do herói até onde a luta da missão começa. */
    private fun distanciaDaMissao(ex: Exploracao, m: Missao): Float {
        val dc = ex.heroi.x / TILE - m.coluna
        val dl = ex.heroi.y / TILE - m.linha
        return sqrt(dc * dc + dl * dl)
    }

    /**
     * Vai a pé até a passagem para o mapa [destino] (a boca da Toca, a saída dela), entra e espera a tela
     * clarear do outro lado.
     */
    private fun Jogo.atravessar(destino: String, maximo: Float = 60f) {
        val ex = assertNotNull(exploracaoAgora)
        ex.bandos.clear()
        val pt = assertNotNull(ex.mapa.pontos.firstOrNull { it.destino == destino }, "Sem passagem para $destino em ${ex.mapa.nome}")
        irAoPonto(pt.id)
        var t = 0f
        while (exploracaoAgora?.mapa?.id != destino && t < maximo) {
            andar(0.25f)
            t += 0.25f
        }
        assertEquals(destino, exploracaoAgora?.mapa?.id, "Não passou para $destino em $maximo s (${ap.nome})")
        andar(0.5f)
        assertNotNull(exploracaoAgora).bandos.clear()
    }

    /** Põe o herói no lugar da missão [id] (já aceita) e espera a chegada: a cena e a pergunta, Lutar ou Agora não. */
    private fun Jogo.chegarNaMissao(id: String): List<String> {
        val m = assertNotNull(Missoes.missao(id))
        // O lugar pode ficar em outro mapa (o Fagulho espera dentro da Toca): entra primeiro.
        if (m.encontro.mapa !== assertNotNull(exploracaoAgora).mapa) atravessar(m.encontro.mapa.id)
        val ex = assertNotNull(exploracaoAgora)
        ex.bandos.clear()
        val (c, l) = Caminhos.perto(ex.campo, m.coluna.toInt(), m.linha.toInt())
        ex.porHeroi(c, l)
        esperarFala(3f)
        val textos = lerAtePergunta()
        assertEquals(Jogo.ESCOLHAS_DA_CHEGADA, escolhasNoMapa)
        return textos
    }

    /** Chega ao lugar da missão [id], escolhe Lutar e espera o clarão: a luta da missão começa. */
    private fun Jogo.lutarNaMissao(id: String) {
        chegarNaMissao(id)
        responder(0)
        andar(1f)
        assertEquals("luta:$id", nomeDoModo, "A luta da missão não começou (${ap.nome})")
    }

    /** Toca para passar as conversas da história até voltar ao mapa. Devolve as telas que apareceram. */
    private fun Jogo.passarAsConversas(): List<String> {
        val telas = mutableListOf<String>()
        var voltas = 0
        while (nomeDoModo.startsWith("conversa")) {
            if (voltas++ > 80) fail("Preso em $nomeDoModo")
            if (telas.lastOrNull() != nomeDoModo) telas += nomeDoModo
            lerAPagina()
            toque(Toque.Confirmar)
        }
        return telas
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
        // A manhã depois da bênção abre o jogo livre no vale, que dura até o chefe; depois, a Toca e a partida.
        val passos = Enredo.PASSOS.map { it.id }
        assertEquals(listOf("bencao", "manha", "vale", "toca", "partida", "bosque"), passos.subList(passos.indexOf("bencao"), passos.indexOf("bosque") + 1))
        assertEquals("fim", passos.last())
        assertEquals("fim", Enredo.depois("fim").id)
        assertEquals(Enredo.PRIMEIRO, Enredo.passo("passo que não existe").id)
        val chefe = Regiao.VALE_DO_TRIGO.marcoDoChefe
        assertFalse(Enredo.continua("vale", emptySet()))
        assertTrue(Enredo.continua("vale", setOf(chefe)))
        // A ida até a Vovó Carvalha não espera um marco: quem a termina é a chegada do herói.
        assertFalse(Enredo.continua("bosque", setOf(chefe)))
        // As partidas antigas paravam na estrada, logo depois do Vale: agora a viagem continua no Bosque.
        assertEquals("bosque", Enredo.ajustar("estrada", setOf(chefe)))
        // Quem salvou na partida antiga (logo depois da bênção) volta para a manhã seguinte.
        assertEquals("manha", Enredo.ajustar("partida", emptySet()))
        assertEquals("partida", Enredo.ajustar("partida", setOf(chefe)))
        assertEquals("vale", Enredo.ajustar("vale", emptySet()))
        // Quem terminou a história que havia segue dali quando chega uma região nova; quem viu tudo fica no fim.
        val ateAFogueira = passos.subList(0, passos.indexOf("fogueira.akari") + 1).map { Enredo.passo(it).marco }.toSet()
        assertEquals("valcoroa", Enredo.ajustar("fim", ateAFogueira))
        assertEquals("fim", Enredo.ajustar("fim", passos.filter { it != "fim" }.map { Enredo.passo(it).marco }.toSet()))
        assertEquals("fim", Enredo.ajustar("fim", emptySet()))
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
            for (t in listOf("conversa:acorda", "luta:treino", "classe", "luta:javali", "conversa:bencao", "conversa:manha")) {
                assertTrue(t in telas, "Faltou a tela $t (${ap.nome}): $telas")
            }
            assertFalse("conversa:partida" in telas, "A partida só vem depois do chefe do vale")
            assertEquals("vale", p.passo)
            assertEquals(classe, p.tipo)
            assertEquals(Progressao.PROFICIENCIA_DA_PRIMEIRA_CLASSE, p.proficiencia(classe))
            assertFalse(Companheiro.AKARI in p.companheiros, "A Akari só entra no grupo na partida")
            // O jogo livre começa na praça, onde a manhã seguinte aconteceu.
            val h = assertNotNull(j.exploracaoAgora).heroi
            assertEquals(11 to 6, h.coluna to h.linha)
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

            // A cabana do Piaro: a da própria arma já vem em uso; a segunda da classe ainda está presa e, com o uso, libera.
            j.irAo("cabana")
            assertEquals("treino", j.nomeDoModo)
            j.toque(Toque.Confirmar)
            assertEquals("Já está na luta.", j.avisoAgora)
            val segunda = Habilidades.simples(p.tipo)[1]
            assertTrue(segunda.proficiencia > p.proficiencia())
            j.girar(2)
            j.toque(Toque.Confirmar)
            assertEquals("Libera na proficiência ${segunda.proficiencia}.", j.avisoAgora)
            p.usarArma(p.tipo, (p.proficiencia() until segunda.proficiencia).sumOf { Progressao.usoPara(it) })
            assertEquals(segunda.proficiencia, p.proficiencia())
            j.toque(Toque.Confirmar)
            assertEquals(segunda, p.montagem().simples, j.avisoAgora ?: "")
            assertTrue(j.voltar())
            assertEquals("mapa", j.nomeDoModo)

            // O quadro de missões: o que o vale pede agora. Seguir uma missão leva a seta até quem pede.
            j.irAo("quadro")
            assertEquals("missoes", j.nomeDoModo)
            val principal = assertNotNull(Missoes.principal(Regiao.VALE_DO_TRIGO))
            assertEquals(principal.nome, j.opcoes.first(), "A principal vem no alto do quadro")
            val javalis = assertNotNull(Missoes.missao("vale.javalis"))
            j.escolher(javalis.nome)
            assertEquals("mapa", j.nomeDoModo, "Seguir uma missão volta para o mapa")
            assertEquals(javalis.id, p.seguida)
            assertEquals("Fale com Seu Inaba.", assertNotNull(j.alvoNoMapa).dica)

            // A missão: aceita com o Seu Inaba, vencida na estrada do sul, paga o prêmio e fica marcada.
            p.marcos += javalis.marcoAceita
            val nivelAntes = p.nivel
            val xpAntes = p.experiencia + (1 until p.nivel).sumOf { Progressao.experienciaPara(it) }
            val ouroDaMissao = p.ouro
            j.lutarNaMissao(javalis.id)
            j.lutar()
            assertEquals("vitoria", j.nomeDoModo, j.textoDoMenu)
            assertTrue(javalis.marco in p.marcos)
            assertTrue(p.ouro >= ouroDaMissao + javalis.ouro)
            val xpDepois = p.experiencia + (1 until p.nivel).sumOf { Progressao.experienciaPara(it) }
            assertTrue(xpDepois >= xpAntes + javalis.experiencia(nivelAntes))
            j.escolher("Continuar")
            assertEquals("mapa", j.nomeDoModo)
            assertEquals(EstadoDaMissao.VENCIDA, Missoes.estado(javalis, p))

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
            val j = noVale(ap) { it.marcos += "missao.vale.javalis.aceita" }
            val p = assertNotNull(j.partida)
            j.lutarNaMissao("vale.javalis")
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
            assertFalse("missao.vale.javalis" in p.marcos)
            // Quem fugiu não ouve a chegada de novo ali mesmo: só depois de se afastar.
            j.andar(1.5f)
            assertNull(j.falaNoMapa, "A chegada voltou logo depois da fuga (${ap.nome})")
        }
    }

    /**
     * A mira da ult: arrastar a partir do botão vira a mira e soltar fora do botão solta a ult na hora; voltar ao
     * meio do botão e soltar cancela (a energia volta). No relógio, a coroa gira a mira e o voltar cancela.
     */
    @Test
    fun aUltMiraArrastandoDoBotaoEPelaCoroaECancela() {
        for (ap in aparelhos) {
            val j = noVale(ap) {
                it.marcos += "missao.vale.javalis.aceita"
                it.equipamento = ItemDeArma(Arma.ESPADA_LONGA, Tier.T1).empunharEm(it.equipamento)
            }
            j.lutarNaMissao("vale.javalis")
            val b = assertNotNull(j.lutaAtual)
            j.andar(0.5f)
            val (bx, by, _) = TelaLuta.botaoDaUlt(ap)
            fun px(x: Float) = ap.sobraX + (x + 0.5f) * ap.escala
            fun py(y: Float) = ap.sobraY + (y + 0.5f) * ap.escala
            val alavanca = TelaLuta.alavancaDaMira(ap)

            // Arrasta para a esquerda (para longe dos monstros, à direita) e solta fora: sai na hora, para lá.
            b.heroi.energia = Energia.MAXIMA
            j.apertar(9, px(bx.toFloat()), py(by.toFloat()))
            j.andar(0.04f, 1)
            assertTrue(b.ults.carregando, "A ult não começou a carregar (${ap.nome})")
            j.arrastar(9, px(bx - alavanca * 0.8f), py(by.toFloat()))
            j.andar(0.04f, 1)
            assertTrue(abs(diferencaDeAngulo(b.ults.angulo, PI.toFloat())) < 0.4f, "A mira não seguiu o dedo: ${b.ults.angulo} (${ap.nome})")
            assertTrue(b.ults.carregando, "Mirando, a carga ainda espera (${ap.nome})")
            j.soltar(9, px(bx - alavanca * 0.8f), py(by.toFloat()))
            j.andar(0.04f, 1)
            assertFalse(b.ults.carregando, "Soltar fora do botão não soltou a ult (${ap.nome})")
            assertEquals(0, b.heroi.energia)
            j.andar(1f)

            // Arrasta para fora e volta ao meio do botão: soltar ali cancela, e a energia volta inteira.
            b.heroi.energia = Energia.MAXIMA
            j.apertar(9, px(bx.toFloat()), py(by.toFloat()))
            j.andar(0.04f, 1)
            assertTrue(b.ults.carregando)
            j.arrastar(9, px(bx + alavanca * 0.6f), py(by - alavanca * 0.3f))
            j.andar(0.04f, 1)
            j.arrastar(9, px(bx.toFloat()), py(by.toFloat()))
            j.andar(0.04f, 1)
            j.soltar(9, px(bx.toFloat()), py(by.toFloat()))
            j.andar(0.04f, 1)
            assertFalse(b.ults.carregando, "Voltar ao botão não cancelou (${ap.nome})")
            assertEquals(Energia.MAXIMA, b.heroi.energia, "Cancelada, a ult devolve a energia (${ap.nome})")

            if (ap.redondo) {
                // A coroa gira a mira de 15 em 15° e o voltar cancela, sem pausar.
                j.toque(BotaoDaLuta.ULT)
                assertTrue(b.ults.carregando)
                val antes = b.ults.angulo
                j.girar(1)
                j.andar(0.04f, 1)
                assertTrue(abs(diferencaDeAngulo(b.ults.angulo, antes)) > 0.1f, "A coroa não girou a mira (${ap.nome})")
                assertTrue(j.voltar())
                j.andar(0.04f, 1)
                assertFalse(b.ults.carregando, "O voltar não cancelou a ult (${ap.nome})")
                assertEquals(Energia.MAXIMA, b.heroi.energia)
                assertTrue(j.nomeDoModo.startsWith("luta"), "O voltar na carga não pausa (${ap.nome})")
            }
        }
    }

    @Test
    fun aDerrotaNaMissaoCustaOuroENaHistoriaRecomeca() {
        val ap = aparelhos.last()
        val j = noVale(ap) {
            it.ouro = 100
            it.pocoes = 0
            it.vida = 1
        }
        j.lutarNaMissao(assertNotNull(Missoes.principal(Regiao.VALE_DO_TRIGO)).id)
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
        // A luta foi dentro da Toca, mas quem cai acorda na estalagem da vila.
        assertNull(partida.mapa)
        val estalagem = assertNotNull(ValeDoTrigo.mapa.ponto("estalagem"))
        val ex = assertNotNull(j.exploracaoAgora)
        assertEquals(ValeDoTrigo.ID, ex.mapa.id)
        assertEquals(estalagem.pisoColuna to estalagem.pisoLinha, ex.heroi.coluna to ex.heroi.linha)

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
    fun aMissaoDoYutoVaiDoPedidoAoPresente() {
        for (ap in aparelhos) {
            // Os javalis do Seu Inaba já foram entregues: o Yuto tem o "!" dos corvos.
            val j = noVale(ap) { it.marcos += listOf("missao.vale.javalis.aceita", "missao.vale.javalis", "missao.vale.javalis.entregue") }
            val p = assertNotNull(j.partida)
            val corvos = assertNotNull(Missoes.missao("vale.corvos"))
            assertEquals('!', j.baloesNoMapa[Personagem.YUTO], "Sem o \"!\" do Yuto (${ap.nome})")

            // O pedido: o Yuto conta a história e pergunta. "Aceitar" põe a seta no lugar.
            j.falarCom(Personagem.YUTO)
            j.esperarFala()
            val pedido = j.lerAtePergunta()
            assertTrue(pedido.size >= corvos.pedido.size, "O pedido pulou falas: $pedido")
            assertEquals(Jogo.ESCOLHAS_DO_PEDIDO, j.escolhasNoMapa)
            j.responder(0)
            j.andar(0.2f)
            assertNull(j.falaNoMapa)
            assertTrue(corvos.marcoAceita in p.marcos)
            assertEquals(corvos.id, p.seguida)
            assertEquals("Missão aceita: ${corvos.nome}.", j.avisoAgora)
            val alvo = assertNotNull(j.alvoNoMapa)
            assertTrue(alvo.lugar, "A seta tem que apontar o lugar, não o Yuto")
            assertEquals(corvos.nome, alvo.missao)
            assertNull(j.baloesNoMapa[Personagem.YUTO], "Aceita, o Yuto fica sem balão")

            // A chegada: "Agora não" deixa o herói andar. Ali mesmo, ela não volta.
            val chegada = j.chegarNaMissao(corvos.id)
            assertTrue(chegada.size >= corvos.chegada.size, "A chegada pulou falas: $chegada")
            j.responder(1)
            j.andar(1.5f)
            assertNull(j.falaNoMapa, "A chegada voltou logo depois do Agora não (${ap.nome})")
            assertEquals("mapa", j.nomeDoModo)

            // Longe e de volta, a chegada aparece de novo; "Lutar" abre a luta ali.
            val ex = assertNotNull(j.exploracaoAgora)
            val (c, l) = Caminhos.perto(ex.campo, 12, 9)
            ex.porHeroi(c, l)
            j.andar(0.5f)
            assertTrue(distanciaDaMissao(ex, corvos) > Missoes.RAIO_DA_CHEGADA + 2f)
            j.lutarNaMissao(corvos.id)
            j.lutar()
            assertEquals("vitoria", j.nomeDoModo, j.textoDoMenu)
            j.escolher("Continuar")
            assertEquals(EstadoDaMissao.VENCIDA, Missoes.estado(corvos, p))
            assertEquals('?', j.baloesNoMapa[Personagem.YUTO], "Sem o \"?\" do Yuto depois da luta (${ap.nome})")
            val volta = assertNotNull(j.alvoNoMapa)
            assertEquals(corvos.nome, volta.missao)
            assertFalse(volta.lugar, "Vencida, a seta volta para o Yuto")

            // A volta: o Yuto conta o fim e dá o presente.
            val pocoes = p.pocoes
            val ouro = p.ouro
            j.falarCom(Personagem.YUTO)
            j.esperarFala()
            j.lerAteOFim()
            assertTrue(corvos.marcoEntregue in p.marcos)
            assertEquals(min(pocoes + corvos.presente.pocoes, Progressao.POCOES_MAXIMAS), p.pocoes)
            assertEquals(ouro + corvos.presente.ouro, p.ouro)
            assertTrue(j.avisoAgora.orEmpty().startsWith("Missão concluída!"), "Sem o aviso do presente: ${j.avisoAgora}")
            assertNull(p.seguida)
            // A próxima história: a Vó Ume pede o pomar.
            assertEquals('!', j.baloesNoMapa[Personagem.VO_UME], "Sem o \"!\" da Vó Ume (${ap.nome})")
        }
    }

    @Test
    fun oAvisoDoQuadroSeLeNaPracaESeFechaNaVolta() {
        val ap = aparelhos.first()
        val j = noVale(ap, nivel = 8)
        val p = assertNotNull(j.partida)
        val moinho = Missoes.DO_VALE.first { it.aviso && it.nivelMinimo <= 8 }
        j.irAo("quadro")
        assertEquals("missoes", j.nomeDoModo)
        j.escolher(moinho.nome)
        // "Ler" volta ao mapa e abre o aviso, que termina na pergunta.
        assertEquals("mapa", j.nomeDoModo)
        j.esperarFala(2f)
        assertEquals("Aviso", j.falanteNoMapa)
        j.lerAtePergunta()
        assertEquals(Jogo.ESCOLHAS_DO_PEDIDO, j.escolhasNoMapa)
        j.responder(0)
        j.andar(0.2f)
        assertTrue(moinho.marcoAceita in p.marcos)
        assertEquals(moinho.id, p.seguida)
        // Vencida a luta, o fim aparece logo ali, e o presente vem junto.
        j.lutarNaMissao(moinho.id)
        j.lutar()
        assertEquals("vitoria", j.nomeDoModo, j.textoDoMenu)
        j.escolher("Continuar")
        j.esperarFala(2f)
        j.lerAteOFim()
        assertTrue(moinho.marcoEntregue in p.marcos)
        assertEquals(EstadoDaMissao.ENTREGUE, Missoes.estado(moinho, p))
        assertTrue(j.avisoAgora.orEmpty().startsWith("Missão concluída!"), "Sem o aviso do presente: ${j.avisoAgora}")
    }

    @Test
    fun aPartidaDaEscalaAntigaConverteONivel() {
        // As partidas de antes iam até o nível 100 e não tinham a linha da escala.
        fun antiga(nivel: Int, marcos: List<String> = emptyList()): Partida {
            val p = Partida(Aparencia("Ana"))
            p.nivel = nivel
            p.experiencia = 40
            p.marcos += marcos
            return assertNotNull(Partida.carregar(p.salvar().lines().filterNot { it.startsWith("escala=") }.joinToString("\n")))
        }
        assertEquals(1, antiga(1).nivel)
        assertEquals(15, antiga(6).nivel)
        assertEquals(0, antiga(6).experiencia)
        // Na escala antiga a vida era 10 vezes menor: a partida abre de vida cheia.
        assertEquals(antiga(6).vidaMax, antiga(6).vida)
        // Quem parou no teto antigo do vale (10) fica no teto novo (30); com o chefe vencido, passa dele.
        assertEquals(30, antiga(10).nivel)
        assertEquals(32, antiga(10, listOf(Regiao.VALE_DO_TRIGO.marcoDoChefe)).nivel)
        // Uma partida nova não converte nada.
        val nova = Partida(Aparencia("Ana")).also { it.nivel = 20 }
        assertEquals(20, assertNotNull(Partida.carregar(nova.salvar())).nivel)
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
        p.seguida = "vale.corvos"
        p.companheiros += Companheiro.AKARI
        p.vibracao = false
        val q = assertNotNull(Partida.carregar(p.salvar()))
        assertEquals("vale.corvos", q.seguida)
        assertEquals(p.salvar(), q.salvar())
        assertEquals(p.nivel, q.nivel)
        assertEquals(p.proficiencia(TipoDeArma.CETRO), q.proficiencia(TipoDeArma.CETRO))
        assertEquals(p.uso(TipoDeArma.CETRO), q.uso(TipoDeArma.CETRO))
        assertEquals(listOf(Companheiro.AKARI), q.companheiros)
        assertFalse(q.vibracao)
        assertEquals(null, Partida.carregar("lixo"))
        // Uma missão seguida que não existe mais é esquecida; a partida antiga, salva na partida, volta à manhã.
        val antiga = p.salvar().replace("seguida=vale.corvos", "seguida=vale.sumida").replace("passo=vale", "passo=partida")
        val r = assertNotNull(Partida.carregar(antiga))
        assertNull(r.seguida)
        assertEquals("manha", r.passo)
    }

    @Test
    fun aExperienciaSobeOsNiveisEAProficiencia() {
        val p = Partida(Aparencia("Ana"))
        assertEquals(1, p.nivel)
        assertEquals(46, Progressao.experienciaPara(1))
        assertEquals(listOf(2), p.ganharExperiencia(46))
        assertEquals(0, p.experiencia)
        assertEquals(listOf(3, 4), p.ganharExperiencia(Progressao.experienciaPara(2) + Progressao.experienciaPara(3)))
        assertEquals(p.vidaMax, p.vida)
        assertEquals(listOf(2), p.usarArma(TipoDeArma.LANCA, Progressao.usoPara(1)))
        assertEquals(2, p.proficiencia(TipoDeArma.LANCA))
    }

    // ---- O mapa livre ---------------------------------------------------------------------------

    /** Enquanto a tela de antes ainda cobre a nova, o toque já vale na nova: quem tem pressa não espera a passagem. */
    @Test
    fun oToqueNaPassagemDeTelaJaValeNaNova() {
        val j = Jogo(Aparelho.relogio(480), Partida(Aparencia("Rui")).apply { passo = "vale"; posicionar(9, 9) }.salvar())
        j.esperarAsOpcoes()
        assertTrue(j.tocarEm(Toque.Confirmar))
        assertEquals("mapa", j.nomeDoModo)
        val h = j.exploracaoAgora!!.heroi
        val antes = h.x to h.y
        // Parada: a tela do título ainda cobre o mapa.
        j.atualizar(1f / 30f)
        assertEquals(antes, h.x to h.y)
        // Um toque no chão, dois passos abaixo do meio da tela.
        j.tocar(240f, 300f)
        j.andar(0.8f)
        assertTrue(antes != (h.x to h.y), "o toque se perdeu na passagem de tela")
    }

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

    /** A boca da Toca leva para dentro da caverna, a saída traz de volta, e o jogo salvo lá dentro volta lá. */
    @Test
    fun aTocaDasBrasasSeEntraESeSai() {
        for (ap in listOf(aparelhos.first(), aparelhos.last())) {
            val j = noVale(ap)
            j.atravessar(TocaDasBrasas.ID)
            val ex = assertNotNull(j.exploracaoAgora)
            assertEquals(TocaDasBrasas.ENTRADA, ex.heroi.coluna to ex.heroi.linha)
            assertEquals(TocaDasBrasas.ID, assertNotNull(j.partida).mapa)
            assertEquals("Túnel da Toca", ex.zona)
            assertEquals("Lá no fundo, alguma coisa grande respira devagar.", j.avisoAgora)
            // Dentro, os bandos nascem de novo (o atravessar tirou os de antes); só os de fogo, e nunca no ninho.
            ex.espalharBandos(Bandos.da(Regiao.VALE_DO_TRIGO), ex.mapa.niveisDasZonas, 3)
            for (b in ex.bandos) {
                assertTrue("Túnel da Toca" in b.bando.zonas, "${b.bando.id} não anda na Toca")
                assertEquals("Túnel da Toca", ex.mapa.zonaEm(b.casaColuna, b.casaLinha))
            }
            ex.bandos.clear()

            // O jogo salvo dentro da Toca volta dentro da Toca.
            assertTrue(j.voltar())
            assertEquals("menu", j.nomeDoModo)
            val texto = assertNotNull(j.salvo())
            assertTrue("mapa=toca" in texto)
            val outra = Jogo(ap, texto)
            outra.escolher("Continuar")
            val dentro = assertNotNull(outra.exploracaoAgora)
            assertEquals(TocaDasBrasas.ID, dentro.mapa.id)
            assertEquals(TocaDasBrasas.ENTRADA, dentro.heroi.coluna to dentro.heroi.linha)
            j.escolher("Continuar")

            // A saída leva de volta ao vale, um passo à frente da boca.
            j.atravessar(ValeDoTrigo.ID)
            val fora = assertNotNull(j.exploracaoAgora)
            assertEquals(TocaDasBrasas.SAIDA_NO_VALE, fora.heroi.coluna to fora.heroi.linha)
            assertNull(assertNotNull(j.partida).mapa)
            assertFalse("mapa=" in assertNotNull(j.partida).salvar())
        }
    }

    /** O Fagulho espera na câmara do ninho: lá fora, a seta aponta a boca da Toca; dentro, a chegada abre a luta. */
    @Test
    fun oFagulhoEsperaNaCamaraDoNinho() {
        val ap = aparelhos.first()
        val principal = assertNotNull(Missoes.principal(Regiao.VALE_DO_TRIGO))
        val j = noVale(ap) { it.seguida = principal.id }
        val ex = assertNotNull(j.exploracaoAgora)
        ex.bandos.clear()
        // Lá fora, a seta da missão principal (seguida no quadro) aponta para a boca da Toca.
        val boca = assertNotNull(ValeDoTrigo.mapa.ponto("toca"))
        val alvo = assertNotNull(j.alvoNoMapa)
        assertEquals(principal.nome, alvo.missao)
        assertEquals((boca.pisoColuna + 0.5f) * TILE, alvo.x)
        assertEquals((boca.pisoLinha + 0.5f) * TILE, alvo.y)
        // Parado na boca, do lado de fora, a chegada não abre: o lugar é lá dentro.
        ex.porHeroi(TocaDasBrasas.SAIDA_NO_VALE.first, TocaDasBrasas.SAIDA_NO_VALE.second)
        j.andar(1f)
        assertNull(j.falaNoMapa)

        // Dentro, a seta aponta para o lugar da luta, e chegar perto abre a cena, com Lutar.
        j.atravessar(TocaDasBrasas.ID)
        val dentro = assertNotNull(j.alvoNoMapa)
        assertTrue(dentro.lugar)
        assertEquals(principal.coluna * TILE, dentro.x)
        assertEquals(principal.linha * TILE, dentro.y)
        val textos = j.chegarNaMissao(principal.id)
        assertTrue(textos.any { "fenda" in it }, "A cena da chegada não fala da câmara: $textos")
        j.responder(0)
        j.andar(1f)
        assertEquals("luta:${principal.id}", j.nomeDoModo)
        assertSame(TocaDasBrasas.mapa, j.mapaDaLuta)
    }
}
