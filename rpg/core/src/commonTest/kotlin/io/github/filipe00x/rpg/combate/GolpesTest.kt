package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.TelaLuta
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Os golpes dos monstros: as fichas, os golpes leves, o descanso e as marcas novas. */
class GolpesTest {
    private val campoAberto = MapaRegiao(
        "Teste", "",
        Terreno.de(
            """
            ,,,,,,,,,,,,
            ,,,,,,,,,,,,
            ,,,,,,,,,,,,
            ,,,,,,,,,,,,
            ,,,,,,,,,,,,
            """,
        ),
        emptyList(), emptyList(),
    )

    private fun meio(t: Int) = t * TILE + TILE / 2f

    private fun heroi(x: Float, y: Float) = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 400, magiaMax = 15, x = x, y = y)

    /**
     * No Vale, cada pote tem uma ficha: com dois javalis, dois corvos e um diabrete, nunca há mais de um golpe de
     * cada pote ao mesmo tempo, o pote sempre bate com quem segura a ficha e, no fim, todas voltam. Só quando
     * morrem todos os que usavam um pote é que a ficha dele passa para o pote leve.
     */
    @Test
    fun nuncaHaMaisAtacantesQueFichas() {
        val heroi = heroiDePar(4, TipoDeArma.ESPADA, LinhaDeArmadura.COURO, x = 18f * TILE, y = 30f * TILE)
        heroi.pocoes = 5
        val monstros = listOf(
            Inimigo(Especie.JAVALI, 16f * TILE, 28f * TILE, nivel = 4),
            Inimigo(Especie.JAVALI, 21f * TILE, 31f * TILE, nivel = 4),
            Inimigo(Especie.CORVO, 15f * TILE, 32f * TILE, nivel = 4),
            Inimigo(Especie.CORVO, 20f * TILE, 27f * TILE, nivel = 4),
            Inimigo(Especie.DIABRETE, 22f * TILE, 26f * TILE, nivel = 4),
        )
        val b = Batalha(
            ValeDoTrigo.mapa, heroi, monstros, zonaX = 18f * TILE, zonaY = 30f * TILE, semente = 5,
            podeFugir = false, ritmo = Ritmo.VALE,
        )
        val piloto = Piloto(perfil = PerfilDoPiloto.MEDIO, semente = 5)
        var esperaram = false
        fun alguemUsa(f: FichaDeAtaque) = b.inimigos.any { m -> m.vivo && m.especie.papel != Papel.LACAIO && m.especie.golpes.any { it.ficha == f } }
        while (!b.acabou && b.tempo < 120f) {
            b.passo(Batalha.PASSO, piloto.comando(b))
            for (f in FichaDeAtaque.entries) {
                val comFicha = b.inimigos.count { it.vivo && it.ficha == f }
                val emprestadas = if (f != FichaDeAtaque.LEVE) 0 else listOf(FichaDeAtaque.PESADA, FichaDeAtaque.TIRO).count { !alguemUsa(it) }
                assertTrue(comFicha <= Ritmo.VALE.fichas(f) + emprestadas, "$comFicha monstros com a ficha $f em ${b.tempo} s")
                assertEquals(comFicha, b.fichasEmUso(f), "o pote $f não bate em ${b.tempo} s")
            }
            for (m in b.inimigos) {
                val g = m.golpe ?: continue
                if (m.vivo && g.ficha != null) assertNotNull(m.ficha, "${m.especie} golpeia sem ficha")
            }
            // Dois javalis acordados e uma ficha pesada: um deles espera em volta.
            esperaram = esperaram || b.inimigos.count { it.vivo && it.especie == Especie.JAVALI && it.golpe == null } == 1 &&
                b.inimigos.any { it.especie == Especie.JAVALI && it.ficha == FichaDeAtaque.PESADA }
        }
        assertTrue(esperaram, "um javali devia ter esperado a vez")
        if (b.vitoria) for (f in FichaDeAtaque.entries) assertEquals(0, b.fichasEmUso(f), "a ficha $f não voltou")
    }

    /** O golpe leve não marca o chão: a pose avisa e, 0,2 s antes, brilha. O piloto perfeito lê a pose e esquiva. */
    @Test
    fun oGolpeLeveNaoMarcaOChaoMasBrilhaAntes() {
        val javali = Inimigo(Especie.JAVALI, meio(4), meio(2))
        val b = Batalha(campoAberto, heroi(meio(4) + 18f, meio(2)), listOf(javali))
        while (javali.estado != Estado.PREPARANDO) b.passo(Batalha.PASSO)
        assertEquals(GolpesDosMonstros.CHIFRADA, javali.golpe)
        assertNull(javali.aviso(), "o golpe leve não marca o chão")
        assertNotNull(javali.areaDoGolpe())
        assertFalse(javali.brilho)
        while (javali.faltaParaOGolpe > Inimigo.BRILHO) b.passo(Batalha.PASSO)
        assertTrue(javali.brilho, "nos últimos 0,2 s, o olho brilha")
        assertTrue(b.avisos.isEmpty())

        // O piloto perfeito esquiva a chifrada no último instante: é uma esquiva perfeita. (Sem magia, para ele não
        // sair do lugar com uma habilidade.)
        val outro = Inimigo(Especie.JAVALI, meio(4), meio(2))
        val c = Batalha(campoAberto, heroi(meio(4) + 18f, meio(2)).also { it.magia = 0 }, listOf(outro))
        val piloto = Piloto(listOf(Piloto.Ordem(0f)))
        while (outro.estado != Estado.DESCANSANDO && c.tempo < 3f) c.passo(Batalha.PASSO, piloto.comando(c))
        assertEquals(c.heroi.vidaMax, c.heroi.vida)
        assertEquals(1, c.estatisticas.perfeitas)
    }

    /**
     * Demônio não recebe luz santa, nem nos golpes: a explosão da bola de fogo, a marca e a onda do diabrete saem
     * marcadas como de demônio (a tela as pinta de brasa e fumaça, nunca de branco e dourado).
     */
    @Test
    fun oGolpeDoDemonioNaoTemLuzSanta() {
        assertTrue(Especie.DIABRETE.demonio)
        assertFalse(Efeito.Marca(Aviso.Circulo(0f, 0f, 9f, 1f)).demonio, "o que não é de demônio continua de luz")
        run {
            val especie = Especie.DIABRETE
            val m = Inimigo(especie, meio(4), meio(2))
            val h = Lutador("Teste", 5, TipoDeArma.ESPADA, vidaMax = 99999, magiaMax = 15, x = meio(4) + 40f, y = meio(2))
            val b = Batalha(campoAberto, h, listOf(m), podeFugir = false)
            val vistos = HashSet<Efeito>()
            while (b.tempo < 20f && vistos.size < 3) {
                b.passo(Batalha.PASSO)
                for (e in b.efeitos) {
                    if (e in vistos) continue
                    val doDemonio = when (e) {
                        is Efeito.Marca -> e.demonio
                        is Efeito.Onda -> e.demonio
                        is Efeito.Impacto -> e.demonio
                        else -> continue
                    }
                    vistos += e
                    assertTrue(doDemonio, "$especie: ${e::class.simpleName}")
                }
            }
            assertTrue(vistos.isNotEmpty(), "$especie não golpeou")
        }
    }

    /** No descanso depois do golpe (a gota de suor), o monstro leva 25% a mais. */
    @Test
    fun noDescansoOMonstroLevaMais() {
        val javali = Inimigo(Especie.JAVALI, meio(5), meio(2))
        val b = Batalha(campoAberto, heroi(meio(4), meio(2)), listOf(javali))
        // O javali descansa do golpe dele enquanto a espada sobe e desce.
        javali.golpe = Especie.JAVALI.golpes.first()
        javali.estado = Estado.DESCANSANDO
        b.golpear(Comando(alvo = javali))
        assertEquals(Estado.DESCANSANDO, javali.estado)
        val base = b.heroi.ataque.dano * (1f - javali.defesa) * Paridade.danoDoHeroi(Paridade.diferenca(javali.nivel, b.heroi.nivel))
        assertEquals(javali.vidaMax - (base * Batalha.DESCANSO).roundToInt(), javali.vida)
    }

    /** As formas novas: o leque, o anel, a parede com vão e o xadrez pegam onde devem. */
    @Test
    fun asMarcasNovasPegamOQueDevem() {
        val leque = Aviso.Leque(100f, 100f, 30f, 0f, (PI / 2).toFloat(), 1f)
        assertTrue(leque.dentro(120f, 100f))
        assertTrue(leque.dentro(115f, 108f))
        assertFalse(leque.dentro(80f, 100f), "atrás do leque não pega")
        assertFalse(leque.dentro(100f, 115f), "do lado, fora da abertura, não pega")
        assertFalse(leque.dentro(135f, 100f), "longe demais não pega")

        val anel = Aviso.Anel(100f, 100f, 20f, 40f, 1f)
        assertFalse(anel.dentro(100f, 100f), "bem perto do meio não pega")
        assertTrue(anel.dentro(130f, 100f))
        assertFalse(anel.dentro(150f, 100f), "longe não pega")

        val parede = Aviso.Parede(0f, 50f, 200f, 50f, 16f, vao = 30f, vaoEm = 0.5f, carga = 1f)
        assertTrue(parede.dentro(40f, 52f))
        assertFalse(parede.dentro(100f, 50f), "no vão não pega")
        assertFalse(parede.dentro(40f, 70f))

        val xadrez = Aviso.Xadrez(64f, 64f, 60f, 16f, pares = true, carga = 1f)
        assertTrue(xadrez.dentro(64f + 8f, 64f + 8f) != xadrez.dentro(64f + 24f, 64f + 8f), "as casas vizinhas se alternam")
    }

    /** A tela desenha todas as marcas, o brilho, a gota de suor, a fumaça e as setas de quem está longe, sem erro. */
    @Test
    fun aTelaDesenhaAsMarcasNovas() {
        val heroi = heroi(18f * TILE, 30f * TILE)
        val javali = Inimigo(Especie.JAVALI, 18f * TILE + 20f, 30f * TILE)
        val longe = Inimigo(Especie.CORVO, 18f * TILE + 130f, 30f * TILE - 100f)
        val b = Batalha(ValeDoTrigo.mapa, heroi, listOf(javali, longe), zonaRaio = 200f, podeFugir = false)
        val formas = listOf(
            Aviso.Leque(heroi.x, heroi.y, 30f, 0.5f, 1.5f, 0.5f, falta = 0.1f),
            Aviso.Anel(heroi.x, heroi.y, 16f, 36f, 0.7f),
            Aviso.Parede(heroi.x - 60f, heroi.y + 20f, heroi.x + 60f, heroi.y + 20f, 12f, 20f, 0.3f, 0.4f, soEfeito = true),
            Aviso.Xadrez(heroi.x, heroi.y, 50f, 16f, pares = false, carga = 0.6f),
        )
        for (a in formas) b.efeitos += Efeito.Marca(a)
        b.efeitos += Efeito.Fumaca(heroi.x, heroi.y)
        val botao = HabilidadeNoBotao("Teste", Interface.ARMADURA)
        val tela = TelaLuta(b, Aparencia("Teste"), Equipamento(), "Espadachim", botao, botao, botao)
        var viuBrilho = false
        var viuSuor = false
        repeat(120) {
            b.passo(1f / 30)
            viuBrilho = viuBrilho || javali.brilho
            viuSuor = viuSuor || javali.estado == Estado.DESCANSANDO
            for (ap in listOf(Aparelho.relogio(480), Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48))) {
                tela.desenharMundo(Pincel(Imagem(ap.larguraEm(ap.escalaDaLuta), ap.alturaEm(ap.escalaDaLuta))), ap)
                tela.desenhar(Pincel(Imagem(ap.largura, ap.altura), camada = true), ap)
            }
        }
        assertTrue(viuBrilho && viuSuor)
    }
}
