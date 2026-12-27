package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Toque
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * A jornada inteira, jogada por um robô que faz o que o jogo pede: segue a seta de um mapa para o outro, a pé, lê as
 * cenas, chega aos lugares e vence as lutas (os monstros já começam quase caídos: aqui o que se testa é o caminho,
 * não a dificuldade). Se uma estrada, uma porta ou uma cena se quebrar no meio da história, é aqui que aparece.
 */
class JornadaTest {
    private val ap = Aparelho.relogio(480)
    private val dt = 1f / 30f

    private fun Jogo.andar(segundos: Float) {
        var t = 0f
        while (t < segundos) {
            atualizar(dt)
            t += dt
        }
    }

    private fun Jogo.onde(): String = "$nomeDoModo, passo ${partida?.passo}, ${exploracaoAgora?.let { "${it.mapa.id} ${it.heroi.coluna},${it.heroi.linha}" }}"

    private fun Jogo.toque(chave: Any) {
        quadro()
        assertTrue(tocarEm(chave), "Sem o alvo $chave: ${onde()}")
        andar(0.1f)
    }

    private fun Jogo.escolher(texto: String) {
        esperarAsOpcoes()
        val i = opcoes.indexOf(texto)
        assertTrue(i >= 0, "Sem a opção \"$texto\" em ${onde()}: $opcoes")
        girar(i - marcada)
        quadro()
        if (!tocarEm(Toque.Confirmar)) assertTrue(tocarEm(Toque.Opcao(i)), "Sem como tocar em \"$texto\"")
        andar(0.1f)
    }

    /** O robô persegue o monstro mais perto; todos começam com um fio de vida, e o herói não cai. */
    private fun Jogo.vencer() {
        val piloto = Piloto()
        autoLuta = { b: Batalha ->
            val c = piloto.comando(b)
            val h = b.heroi
            for (m in b.inimigos) if (m.vivo && m.vida > 1) m.vida = 1
            h.vida = h.vidaMax
            val alvo = c.alvo ?: b.inimigos.filter { it.vivo }.minByOrNull { (it.x - h.x) * (it.x - h.x) + (it.y - h.y) * (it.y - h.y) }
            Comando(c.dx, c.dy, c.esquivar, c.simples, c.forte, c.ult, c.peito, c.pocao, alvo)
        }
        var t = 0f
        while (emLuta && t < 120f) {
            andar(0.5f)
            t += 0.5f
        }
        autoLuta = null
        assertFalse(emLuta, "A luta não acaba: ${onde()}")
        assertEquals("vitoria", nomeDoModo, textoDoMenu)
        escolher("Continuar")
    }

    /** Lê o que estiver escrito por cima do mapa e responde a primeira opção (Entrar, Lutar, Aceitar). */
    private fun Jogo.lerNoMapa() {
        var voltas = 0
        while (nomeDoModo == "mapa" && falaNoMapa != null) {
            if (voltas++ > 60) fail("A fala não acaba: $falaNoMapa")
            lerAPagina()
            if (perguntaNoMapa) toque(Toque.Opcao(0)) else toque(Toque.Confirmar)
        }
    }

    /** Anda até a ponta da seta; se ela for uma passagem, atravessa. */
    private fun Jogo.seguirASeta() {
        val ex = assertNotNull(exploracaoAgora)
        ex.bandos.clear()
        val alvo = assertNotNull(alvoNoMapa, "Sem seta para seguir: ${onde()}")
        val c = (alvo.x / TILE).toInt()
        val l = (alvo.y / TILE).toInt()
        val passagem = ex.mapa.pontos.firstOrNull { it.destino != null && it.pisoColuna == c && it.pisoLinha == l }
        if (passagem != null) irAoPonto(passagem.id) else ex.andarAte(c, l)
        val mapa = ex.mapa.id
        val passo = partida!!.passo
        var t = 0f
        while (t < 90f) {
            andar(0.25f)
            t += 0.25f
            if (nomeDoModo != "mapa" || falaNoMapa != null || partida!!.passo != passo) return
            if (exploracaoAgora!!.mapa.id != mapa) {
                andar(1f)
                return
            }
        }
        fail("O robô não chega em $c,$l (${alvo.missao}): ${onde()}")
    }

    /** Joga até a história chegar ao passo [ate], ou até não haver mais o que seguir. Devolve os passos por onde passou. */
    private fun Jogo.jogar(ate: String): List<String> {
        val p = partida!!
        val vistos = mutableListOf<String>()
        var voltas = 0
        while (p.passo != ate) {
            if (vistos.lastOrNull() != p.passo) {
                vistos += p.passo
                voltas = 0
            }
            if (voltas++ > 400) fail("Preso: ${onde()}")
            lerAPagina()
            when {
                nomeDoModo.startsWith("conversa") -> if (esperandoEscolha) toque(Toque.Opcao(0)) else toque(Toque.Confirmar)
                nomeDoModo.startsWith("apresentacao") -> {
                    andar(8f)
                    toque(Toque.Confirmar)
                }
                emLuta -> vencer()
                nomeDoModo == "mapa" && falaNoMapa != null -> lerNoMapa()
                nomeDoModo == "mapa" -> {
                    // No jogo livre até o chefe, o robô segue logo a missão principal.
                    val esperado = (Enredo.passo(p.passo) as? Passo.Livre)?.ate
                    if (esperado != null) {
                        val r = Regiao.entries.first { it.marcoDoChefe == esperado }
                        p.nivel = maxOf(p.nivel, r.teto)
                        p.seguida = assertNotNull(Missoes.principal(r)).id
                    }
                    seguirASeta()
                }
                nomeDoModo == "vitoria" -> escolher("Continuar")
                else -> fail("Tela inesperada: ${onde()}")
            }
        }
        return vistos
    }

    private fun partidaNo(passo: String): Partida = Partida(Aparencia("Bia")).apply {
        escolherClasse(TipoDeArma.ESPADA)
        nivel = 30
        this.passo = passo
        marcos += Regiao.VALE_DO_TRIGO.marcoDoChefe
        regiao = Regiao.VALE_DO_TRIGO
    }

    @Test
    fun aHistoriaInteiraSeJogaDoValeAteOFim() {
        val j = Jogo(ap, partidaNo("partida").salvar())
        j.escolher("Continuar")
        val vistos = j.jogar(ate = "fim")
        val esperados = Enredo.PASSOS.map { it.id }.let { it.subList(it.indexOf("partida"), it.lastIndex) }
        assertEquals(esperados, vistos, "Nenhum passo da história se pula")
        val p = j.partida!!
        for (r in Regiao.entries) if (Mapas.tem(r) && r.temCidade) {
            assertTrue(r.marcoDoChefe in p.marcos, "O chefe de ${r.nome} não caiu")
            assertTrue(r.marcoDaChegada in p.marcos, "A chegada em ${r.nome} não ficou guardada")
        }
        // Depois do fim, o jogo continua livre, e a partida salva volta para o mesmo lugar.
        assertTrue(j.nomeDoModo == "mapa" || j.nomeDoModo.startsWith("conversa"), j.onde())
        val outra = Jogo(ap, p.salvar())
        outra.escolher("Continuar")
        assertEquals("mapa", outra.nomeDoModo)
        assertEquals(p.idDoMapa, assertNotNull(outra.exploracaoAgora).mapa.id)
    }

    /** Aceita a missão [m] como se tivesse falado com quem pede, passa pelas paradas e vence a luta dela. */
    private fun Jogo.fazer(m: Missao) {
        val p = partida!!
        p.marcos += m.marcoAceita
        p.seguida = m.id
        p.nivel = maxOf(p.nivel, m.nivel)
        var voltas = 0
        while (m.marco !in p.marcos) {
            if (voltas++ > 60) fail("${m.id} não acaba: ${onde()}")
            when {
                emLuta -> vencer()
                nomeDoModo == "mapa" && falaNoMapa != null -> lerNoMapa()
                nomeDoModo == "mapa" -> seguirASeta()
                nomeDoModo == "vitoria" -> escolher("Continuar")
                else -> fail("Tela inesperada na missão ${m.id}: ${onde()}")
            }
        }
        for (i in m.paradas.indices) assertTrue(m.marcoDaParada(i) in p.marcos, "${m.id}: a parada $i ficou para trás")
        while (nomeDoModo == "mapa" && falaNoMapa != null) lerNoMapa()
    }

    /** Cada missão de cada região se faz a pé, na ordem, com as paradas, seguindo só a seta. */
    @Test
    fun cadaMissaoSeFazSeguindoASeta() {
        for (r in Regiao.entries) {
            if (r == Regiao.VALE_DO_TRIGO || !Mapas.tem(r) || !r.temCidade) continue
            val livre = Enredo.PASSOS.first { (it as? Passo.Livre)?.ate == r.marcoDoChefe }
            val j = Jogo(ap, partidaNo(livre.id).apply {
                nivel = r.niveis.first
                levarPara(Mapas.idDeFora(r), Mapas.daRegiao(r).inicio.first, Mapas.daRegiao(r).inicio.second)
                for (x in Regiao.entries) if (x.ordinal < r.ordinal) marcos += x.marcoDoChefe
                for (passo in Enredo.PASSOS) if (passo.id == livre.id) break else marcos += passo.marco
            }.salvar())
            j.escolher("Continuar")
            assertEquals("mapa", j.nomeDoModo)
            for (m in Contos.da(r).missoes) if (!m.principal) j.fazer(m)
            assertNull(j.falaNoMapa)
            // Com todas vencidas, quem pediu espera com o "?".
            val p = j.partida!!
            val m = Contos.da(r).missoes.first { !it.principal && !it.aviso }
            assertEquals('?', Missoes.balao(m.quemPede!!, p))
        }
    }
}
