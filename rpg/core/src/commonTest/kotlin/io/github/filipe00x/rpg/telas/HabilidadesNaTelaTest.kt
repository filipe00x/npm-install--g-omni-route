package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.EspacoDeHabilidade
import io.github.filipe00x.rpg.combate.HabilidadeDeLuta
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** As 202 habilidades de luta na tela: cada uma se desenha do botão até o último pedaço sumir, e o nome dela cabe. */
class HabilidadesNaTelaTest {
    private val campo = MapaRegiao("Teste", "", Terreno.de((0 until 40).joinToString("\n") { ",".repeat(50) }), emptyList(), emptyList())
    private val x0 = 25 * TILE + TILE / 2f
    private val y0 = 20 * TILE + TILE / 2f
    private val botao = HabilidadeNoBotao("Teste", IconesDasHabilidades.PEITO)

    private val todas: List<Triple<Arma, HabilidadeDeLuta, Montagem>> =
        Arma.entries.flatMap { a -> Habilidades.daArma(a).let { listOf(it.simples, it.forte) }.map { Triple(a, it, Montagem.DA_ARMA) } } +
            TipoDeArma.entries.flatMap { t ->
                Habilidades.daClasse(t).map { Triple(Habilidades.armaBasica(t), it, if (it.espaco == EspacoDeHabilidade.SIMPLES) Montagem(simples = it) else Montagem(forte = it)) }
            }

    /** Um lado para cada um: o herói olha ora para a direita, ora para a esquerda. */
    private fun luta(arma: Arma, montagem: Montagem, lado: Int): Batalha {
        val h = Lutador("Teste", 10, arma.tipo, vidaMax = 1000, magiaMax = 50, x = x0, y = y0, simples = montagem.simples, forte = montagem.forte, arma = arma)
        val monstros = listOf(24f to 0f, 40f to 16f, 42f to -18f).map { (dx, dy) ->
            Inimigo(Especie.BONECO, x0 + dx * lado, y0 + dy * Aviso.ACHATAMENTO, nivel = 10).also { it.vida = 1_000_000 }
        }
        val b = Batalha(campo, h, monstros, semente = 5, podeFugir = false)
        for (m in b.inimigos) m.recargas.fill(999f)
        h.faltaAtaque = 99f
        return b
    }

    /** Metade no relógio e metade no celular, com a luz; nenhum quadro pode falhar nem deixar buraco no mundo. */
    @Test
    fun todasSeDesenhamDoBotaoAteOFim() {
        val aparelhos = listOf(Aparelho.relogio(480), Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48))
        val mundos = aparelhos.map { Imagem(it.larguraEm(it.escalaDaLuta), it.alturaEm(it.escalaDaLuta)) }
        val luzes = mundos.map { CamadaDeLuz(it.largura, it.altura) }
        val interfaces = aparelhos.map { Imagem(it.largura, it.altura) }
        val aparencia = Aparencia("Teste")
        for ((i, caso) in todas.withIndex()) {
            val (arma, hab, montagem) = caso
            val b = luta(arma, montagem, if (i % 2 == 0) 1 else -1)
            val forte = hab.espaco == EspacoDeHabilidade.FORTE
            val tela = TelaLuta(b, aparencia, Equipamento(arma = Empunhada(arma)), "Teste", botao, botao, botao, botao)
            val c = Comando(simples = !forte, forte = forte)
            var desde = -1
            for (quadro in 0 until 200) {
                val espera = b.pulinho > 0f || quadro < 12
                b.passo(QUADRO, if (espera || desde >= 0) Comando.NADA else c)
                tela.acompanhar(QUADRO)
                if (desde < 0 && b.habilidades.ultima != null) desde = quadro
                if (desde < 0) continue
                val n = quadro - desde
                if (n > 130) break
                // Os primeiros quadros, onde tudo nasce, um por um; depois, um sim e cinco não.
                if (n > 8 && n % 6 != 0) continue
                val k = (i / 2) % 2
                val ap = aparelhos[k]
                val p = Pincel(mundos[k])
                p.luz = luzes[k]
                mundos[k].pixels.fill(0)
                try {
                    tela.desenharMundo(p, ap)
                    interfaces[k].pixels.fill(0)
                    tela.desenhar(Pincel(interfaces[k], camada = true), ap)
                } catch (e: Exception) {
                    throw AssertionError("${hab.nome} (${arma.nome}) falhou $n quadros depois do botão, em ${ap.nome}", e)
                }
            }
            assertTrue(desde >= 0, "${hab.nome} (${arma.nome}) não saiu")
            assertEquals(hab.nome, b.habilidades.ultima?.habilidade?.nome)
        }
    }

    /** O nome aparece logo depois do botão, some sozinho e nunca passa da beira da tela, em nenhum aparelho. */
    @Test
    fun oNomeCabeNaTelaESome() {
        val icones = mapOf(false to IconesDasHabilidades.ESQUIVA, true to IconesDasHabilidades.PEITO)
        for ((arma, hab, montagem) in todas) {
            val b = luta(arma, montagem, 1)
            val forte = hab.espaco == EspacoDeHabilidade.FORTE
            val nome = NomeDaHabilidade(b) { CoresDaUlt.de(it) }
            repeat(60) { if (b.habilidades.ultima == null) b.passo(QUADRO, Comando(simples = !forte, forte = forte)) }
            var apareceu = 0
            repeat(45) {
                b.passo(QUADRO, Comando.NADA)
                for (largura in listOf(205, 216, 240)) {
                    val img = Imagem(largura + 1, 40)
                    nome.faixa(Pincel(img), 4, largura) { icones.getValue(it) }
                    assertTrue((0 until 40).all { y -> img[largura, y] == 0 }, "O nome ${hab.nome} passa da beira de uma tela de $largura")
                    if (largura == 216 && img.pixels.any { it != 0 }) apareceu++
                }
                val img = Imagem(160, 160)
                val caixa = nome.naCabeca(Pincel(img), 80, 60, 20, 140, 35, 90)
                if (caixa != null) {
                    assertTrue(caixa[0] >= 20 && caixa[0] + caixa[2] <= 142, "O nome ${hab.nome} não cabe no relógio: ${caixa.toList()}")
                }
            }
            assertTrue(apareceu in 20..38, "O nome ${hab.nome} ficou $apareceu quadros na tela")
        }
    }

    private companion object {
        const val QUADRO = 1f / 30
    }
}
