package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.test.Test
import kotlin.test.assertTrue

/** Desenha todas as telas em relógios e celulares de vários tamanhos. */
class TelasTest {
    private val relogios = listOf(Aparelho.relogio(480), Aparelho.relogio(438), Aparelho.relogio(396))
    private val celulares = listOf(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48),
        Aparelho.celular(1080, 2340, barraDeStatusPx = 80, barraDeGestosPx = 48),
        Aparelho.celular(1080, 1920, barraDeStatusPx = 63),
        Aparelho.celular(1440, 3200, barraDeStatusPx = 110, barraDeGestosPx = 60),
        Aparelho.celular(720, 1600, barraDeStatusPx = 40, barraDeGestosPx = 30),
        Aparelho.celular(1080, 2640, barraDeStatusPx = 63, barraDeGestosPx = 48),
    )

    private val aparencia = Aparencia("Teste")
    private val ficha = Ficha("Teste", nivel = 1, vida = 20, vidaMax = 20, magia = 10, magiaMax = 10)
    private val heroiNoMapa = HeroiNoMapa(11, 8, Heroi.noMapa(aparencia))

    private fun desenhar(ap: Aparelho, tela: (Pincel) -> Unit): Imagem {
        val img = Imagem(ap.largura, ap.altura)
        tela(Pincel(img))
        return img
    }

    /** No celular, nada pode ficar sem desenhar: nem um canto da arena fora do chão. */
    private fun assertTudoDesenhado(img: Imagem, oQue: String, ap: Aparelho) {
        val vazios = img.pixels.count { it ushr 24 != 0xFF }
        assertTrue(vazios == 0, "$oQue em ${ap.nome}: $vazios pixels sem desenho")
    }

    private fun arena(): TelaArena {
        fun diabrete(x: Int, y: Int) = MonstroNaArena(
            "Diabrete", 2, Personagens.DIABRETE, Personagens.PES_DIABRETE_X, Personagens.PES_DIABRETE_Y, x, y, 10, 22,
        )
        val cena = CenaDaArena(
            chao = ValeDoTrigo.arena,
            heroi = Heroi.naArena(aparencia),
            heroiX = 133, heroiY = 178,
            monstros = listOf(diabrete(163, 166), diabrete(101, 158)),
            alvo = 0,
            avisos = listOf(Aviso.Circulo(135, 182, 21, 12, 0.5f), Aviso.Linha(40, 40, 120, 90, 10, 0.3f)),
            projeteis = listOf(Projetil(120f, 149f, 28f, 34f)),
            danos = listOf(NumeroDeDano(178, 128, "12"), NumeroDeDano(90, 130, "30", critico = true)),
            golpeando = true,
            // Foco perto da borda: a câmera tem de parar no fim do chão.
            focoX = 10, focoY = 300,
        )
        return TelaArena(
            cena, ficha, "Espadachim",
            listOf(
                BotaoDeHabilidade("A", Interface.CORTE_DUPLO, 4),
                BotaoDeHabilidade("B", Interface.GUARDA_ALTA, 12, falta = 6f),
                BotaoDeHabilidade("C", Interface.INVESTIDA, 8, falta = 0.5f),
            ),
            BotaoDeHabilidade("Esquiva", Interface.ESQUIVA, 3, falta = 1f),
            pocoes = 3,
        )
    }

    @Test
    fun criacao() {
        for (ap in relogios + celulares) for (c in CampoDaCriacao.entries) {
            val img = desenhar(ap) { TelaCriacao(aparencia, c).desenhar(it, ap) }
            if (!ap.redondo) assertTudoDesenhado(img, "Criação", ap)
        }
    }

    @Test
    fun mapaEDialogo() {
        for (ap in relogios + celulares) {
            val mapa = desenhar(ap) { TelaMapa(ValeDoTrigo.mapa, heroiNoMapa, ficha, selecionado = 1).desenhar(it, ap) }
            val fala = desenhar(ap) {
                TelaDialogo(ValeDoTrigo.mapa, heroiNoMapa, "Deusa", Personagens.RETRATO_DEUSA, "Olá.", "Prólogo").desenhar(it, ap)
            }
            if (!ap.redondo) {
                assertTudoDesenhado(mapa, "Mapa", ap)
                assertTudoDesenhado(fala, "Diálogo", ap)
            }
        }
    }

    @Test
    fun arenaCobreATelaInteira() {
        val tela = arena()
        for (ap in relogios + celulares) assertTudoDesenhado(desenhar(ap) { tela.desenhar(it, ap) }, "Arena", ap)
    }
}
