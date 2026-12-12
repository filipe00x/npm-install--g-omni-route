package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import kotlin.test.Test
import kotlin.test.assertEquals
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

    private fun arena(comArmadura: Boolean = true, energia: Float = 0.4f): TelaArena {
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
            simples = BotaoDeHabilidade("A", Interface.CORTE_DUPLO, 4),
            forte = BotaoDeHabilidade("B", Interface.INVESTIDA, 8, falta = 0.5f),
            ult = BotaoDaUlt("C", Interface.CORTE_DO_HORIZONTE, energia),
            esquiva = BotaoDeHabilidade("Esquiva", Interface.ESQUIVA, 3, falta = 1f),
            pocoes = 3,
            armadura = if (comArmadura) BotaoDeHabilidade("Escudo de Honra", Interface.ARMADURA, 20, falta = 7f) else null,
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
    fun osIconesPropriosSaoDeHabilidadesQueExistem() {
        val nomes = TipoDeArma.entries.flatMap { t -> Habilidades.daClasse(t).map { it.nome } } +
            Arma.entries.map { Habilidades.ultDa(it).nome }
        for (n in IconesDasHabilidades.comIconeProprio) assertTrue(n in nomes, "Ícone de uma habilidade que não existe: $n")
    }

    @Test
    fun arenaCobreATelaInteira() {
        for (comArmadura in listOf(true, false)) {
            for (energia in listOf(0f, 0.4f, 1f)) {
                val tela = arena(comArmadura, energia)
                for (ap in relogios + celulares) assertTudoDesenhado(desenhar(ap) { tela.desenhar(it, ap) }, "Arena", ap)
            }
        }
    }

    /**
     * A montagem para a luta: todas as abas de todas as classes, com a proficiência baixa (opções com
     * cadeado) e alta, com e sem peito, e a página da descrição no relógio.
     */
    @Test
    fun habilidadesEmTodosOsAparelhos() {
        for (tipo in TipoDeArma.entries) {
            val arma = Arma.entries.first { it.tipo == tipo && it != Arma.FORCADO }
            for (comPeito in listOf(true, false)) {
                val eq = Equipamento(
                    peito = if (comPeito) Vestido(Conjunto.CAVALEIRO, Tier.T4) else null,
                    arma = Empunhada(arma, Tier.T4),
                )
                for (prof in listOf(1, 10)) for (e in EspacoDaMontagem.entries) {
                    val tela0 = TelaHabilidades(aparencia, eq, prof, Montagem.inicial(tipo), e, 0)
                    for (i in if (tela0.opcoes.isEmpty()) listOf(0) else tela0.opcoes.indices) {
                        val tela = TelaHabilidades(aparencia, eq, prof, Montagem.inicial(tipo), e, i)
                        for (ap in celulares) assertTudoDesenhado(desenhar(ap) { tela.desenhar(it, ap) }, "Habilidades", ap)
                        for (ap in relogios) {
                            desenhar(ap) { tela.desenhar(it, ap) }
                            desenhar(ap) { TelaHabilidades(aparencia, eq, prof, Montagem.inicial(tipo), e, i, detalhes = true).desenhar(it, ap) }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun habilidadesMostraOQueAProficienciaLibera() {
        val eq = Equipamento(arma = Empunhada(Arma.ESPADA_LONGA, Tier.T4))
        val m = Montagem.inicial(TipoDeArma.ESPADA)
        val fortes = TelaHabilidades(aparencia, eq, 6, m, EspacoDaMontagem.FORTE, 0).opcoes
        assertEquals(listOf(true, true, false), fortes.map { it.liberada })
        assertEquals(listOf(true, false, false), fortes.map { it.emUso })
        // Sem peito, a aba do peito fica vazia; sem arma, a ult é a do forcado.
        assertTrue(TelaHabilidades(aparencia, eq, 6, m, EspacoDaMontagem.PEITO, 0).opcoes.isEmpty())
        val semArma = TelaHabilidades(aparencia, Equipamento(), 1, Montagem.inicial(TipoDeArma.LANCA), EspacoDaMontagem.ULT, 0)
        assertEquals(Habilidades.ultDa(Arma.FORCADO).nome, semArma.opcoes.single().nome)
    }

    private val equipamento = Equipamento(
        peito = Vestido(Conjunto.CAVALEIRO, Tier.T4),
        pes = Vestido(Conjunto.BATEDOR, Tier.T2),
        arma = Empunhada(Arma.ESPADA_LONGA, Tier.T4),
    )

    private fun loja(
        secao: SecaoDaLoja, grupo: Int, selecionado: Int, detalhes: Boolean = false,
        regiao: Regiao = Regiao.MONTES_DE_FERRO, nivel: Int = 13, ult: Boolean = false,
    ) = TelaLoja(Loja(regiao), aparencia, equipamento, nivel, ouro = 2400, secao, grupo, selecionado, detalhes, ult)

    @Test
    fun lojaEmTodosOsAparelhos() {
        for (ap in relogios + celulares) {
            for (s in SecaoDaLoja.entries) {
                // A peça de peito do cavaleiro já está vestida: a lista mostra "equipado".
                val img = desenhar(ap) { loja(s, 1, 1).desenhar(it, ap) }
                if (!ap.redondo) assertTudoDesenhado(img, "Loja", ap)
                if (ap.redondo) desenhar(ap) { loja(s, 1, 1, detalhes = true, nivel = 2).desenhar(it, ap) }
            }
        }
    }

    @Test
    fun lojaMostraTodasAsPecasDeTodasAsCidades() {
        val relogio = relogios[1]
        val celular = celulares[3]
        for (s in SecaoDaLoja.entries) {
            val grupos = if (s == SecaoDaLoja.ARMAS) 10 else 7
            for (g in 0 until grupos) {
                val total = loja(s, g, 0).itens.size
                assertEquals(if (s == SecaoDaLoja.ARMAS) 7 else 4, total)
                for (i in 0 until total) {
                    desenhar(relogio) { loja(s, g, i).desenhar(it, relogio) }
                    desenhar(relogio) { loja(s, g, i, detalhes = true).desenhar(it, relogio) }
                    desenhar(celular) { loja(s, g, i).desenhar(it, celular) }
                    // Nas armas, a ult: a página dela no relógio e ela em cima no celular.
                    if (s == SecaoDaLoja.ARMAS) {
                        desenhar(relogio) { loja(s, g, i, detalhes = true, ult = true).desenhar(it, relogio) }
                        assertTudoDesenhado(desenhar(celular) { loja(s, g, i, ult = true).desenhar(it, celular) }, "Loja (ult)", celular)
                    }
                }
            }
        }
        // Cada cidade tem o seu vendedor, o seu tier e as cores do seu interior.
        for (r in Regiao.entries) {
            assertTudoDesenhado(desenhar(celular) { loja(SecaoDaLoja.TECIDO, 3, 2, regiao = r).desenhar(it, celular) }, "Loja de ${r.cidade}", celular)
            for (ap in relogios) desenhar(ap) { loja(SecaoDaLoja.ARMAS, r.ordinal, 0, regiao = r).desenhar(it, ap) }
        }
    }
}
