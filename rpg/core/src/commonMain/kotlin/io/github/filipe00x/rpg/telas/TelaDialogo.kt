package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.mundo.MapaRegiao

/** A luz da cena atrás da caixa de texto. */
enum class Luz {
    DIA,
    ENTARDECER,
    NOITE,

    /** Fim de tarde, com o feixe de luz da Deusa descendo sobre o herói. */
    FEIXE,
}

/**
 * Fala de um personagem sobre o mapa. [texto] já vem pronto, com o nome do herói no lugar das
 * marcas (veja [daFala]). Se houver [escolhas], elas aparecem na caixa depois do texto, com a seta
 * na [escolhida]: na última página, se couberem, ou numa página só delas. Sem [retrato], a caixa fica
 * sozinha e o mapa aparece mais.
 */
class TelaDialogo(
    val mapa: MapaRegiao,
    val heroi: HeroiNoMapa,
    val falante: String,
    val retrato: Sprite?,
    val texto: String,
    val capitulo: String,
    val pagina: Int = 0,
    /** Se há mais falas depois desta (mostra a seta de "continua" na última página). */
    val haMaisFalas: Boolean = true,
    val escolhas: List<String> = emptyList(),
    val escolhida: Int = 0,
    val luz: Luz = Luz.FEIXE,
    /**
     * Sem a cena do mapa atrás: só o retrato e a caixa, por cima do mapa que já está na tela (a conversa
     * com um morador, no meio da exploração). A tela fica transparente onde não há caixa.
     */
    val semCena: Boolean = false,
) {
    /** Uma linha da caixa: um pedaço do texto ou uma das escolhas ([opcao] ≥ 0). */
    class Linha(val texto: String, val opcao: Int = -1)

    /** Um toque em qualquer lugar avança ([Toque.Confirmar]); nas escolhas, cada linha é uma [Toque.Opcao]. */
    fun desenhar(p: Pincel, ap: Aparelho) {
        p.alvo(0, 0, ap.largura, ap.altura, Toque.Confirmar)
        if (ap.redondo) relogio(p, ap) else celular(p, ap)
    }

    /** As páginas desta fala no aparelho, já com as escolhas. */
    fun paginas(ap: Aparelho): List<List<Linha>> {
        val porPagina = linhasPorPagina(ap)
        val todas = paginas(ap, texto).map { pg -> pg.map { Linha(it) } }.toMutableList()
        if (escolhas.isEmpty()) return todas
        val opcoes = escolhas.mapIndexed { i, e -> Linha(e, i) }
        val ultima = todas.last()
        if (ultima.size + opcoes.size <= porPagina) todas[todas.lastIndex] = ultima + opcoes
        else todas += opcoes.chunked(porPagina)
        return todas
    }

    /**
     * O mapa com a luz da cena. Na de dia, de entardecer e de noite, o herói é desenhado no mapa e
     * a luz cai sobre tudo. Com o feixe, o herói é desenhado por último, com as cores normais: é ele
     * que está iluminado.
     */
    private fun cena(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, heroiNaTelaY: Int, topoDoFeixe: Int = y) {
        val cam = Camera.focada(mapa, heroi.pesX, heroi.pesY, largura, altura, largura / 2, heroiNaTelaY)
        VistaDoMapa.desenhar(p, mapa, x, y, largura, altura, cam, heroi = if (luz == Luz.FEIXE) null else heroi)
        when (luz) {
            Luz.DIA -> Unit
            Luz.ENTARDECER, Luz.FEIXE -> Efeitos.entardecer(p, x, y, largura, altura)
            Luz.NOITE -> Efeitos.noite(p, x, y, largura, altura)
        }
        if (luz != Luz.FEIXE) return
        val pesX = x + heroi.pesX - cam.esquerda
        val pesY = y + heroi.pesY - cam.topo
        p.recortado(x, y, largura, altura) {
            Efeitos.feixeDeLuz(p, pesX, topoDoFeixe, pesY, 22)
            p.deslocado(x - cam.esquerda, y - cam.topo) { VistaDoMapa.desenharHeroi(p, heroi) }
        }
    }

    /** A caixa de texto com as linhas da página e, nas escolhas, a seta na escolhida. */
    private fun caixa(p: Pincel, x: Int, y: Int, largura: Int, linhas: List<Linha>, porPagina: Int, nome: String?, continua: Boolean): Int {
        val altura = Componentes.alturaDaCaixa(porPagina, comNome = nome != null)
        Interface.janela(p, x, y, largura, altura)
        val seta = Interface.SETA_DIREITA
        for ((i, linha) in linhas.take(porPagina).withIndex()) {
            val ly = y + 3 + i * Componentes.LINHA + (if (nome != null) 2 else 0)
            if (linha.opcao < 0) {
                p.texto(linha.texto, x + 6, ly, Paleta.TEXTO)
            } else {
                val marcada = linha.opcao == escolhida
                p.alvo(x + 2, ly - 1, largura - 4, Componentes.LINHA, Toque.Opcao(linha.opcao))
                if (marcada) p.sprite(seta, x + 6, ly + Fontes.normal.topoMaiuscula + (Fontes.normal.alturaMaiuscula - seta.altura) / 2)
                p.texto(linha.texto, x + 6 + seta.largura + 3, ly, if (marcada) Paleta.DESTAQUE else Paleta.TEXTO)
            }
        }
        if (nome != null) Componentes.etiqueta(p, x + 6, y - 7, nome)
        if (continua) {
            val baixo = Interface.SETA_BAIXO
            p.sprite(baixo, x + largura - baixo.largura - 6, y + altura - baixo.altura - 4)
        }
        return altura
    }

    private fun relogio(p: Pincel, ap: Aparelho) {
        val porPagina = linhasPorPagina(ap)
        // Retrato no alto; o herói logo abaixo; e a caixa de texto na faixa mais larga do círculo.
        val lado = (retrato?.largura ?: 0) + 6
        val yRetrato = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(lado / 2 + 1) + 1
        val yCaixa = yDaCaixaNoRelogio(ap)
        val larguraCaixa = larguraDaCaixa(ap)
        val xCaixa = ap.centroX - larguraCaixa / 2

        if (!semCena) cena(p, 0, 0, ap.largura, ap.altura, heroiNaTelaY = yCaixa - 4, topoDoFeixe = if (retrato != null) yRetrato + lado else 0)
        if (retrato != null) Componentes.retrato(p, ap.centroX - lado / 2, yRetrato, retrato)

        val todas = paginas(ap)
        val atual = todas.getOrElse(pagina) { emptyList() }
        val continua = pagina < todas.lastIndex || (haMaisFalas && escolhas.isEmpty())
        caixa(p, xCaixa, yCaixa, larguraCaixa, atual, porPagina, nome = falante, continua = continua)
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val alturaDaCena = ap.alturaDaCenaNoCelular
        if (!semCena) {
            p.retangulo(0, 0, w, topo, Paleta.PRETO)
            cena(p, 0, topo, w, alturaDaCena, heroiNaTelaY = alturaDaCena * 62 / 100)
        }

        val yPainel = topo + alturaDaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 7

        val lado = if (retrato != null) retrato.largura + 6 else 0
        if (retrato != null) Componentes.retrato(p, 6, y, retrato)
        val xNome = if (retrato != null) 6 + lado + 8 else 8
        p.texto(falante, xNome, y + 8, Paleta.DESTAQUE)
        p.texto(capitulo, xNome, y + 21, Paleta.TEXTO_APAGADO)
        y += maxOf(lado, 34) + 12

        val porPagina = linhasPorPagina(ap)
        val todas = paginas(ap)
        val atual = todas.getOrElse(pagina) { emptyList() }
        val continua = pagina < todas.lastIndex || (haMaisFalas && escolhas.isEmpty())
        val altura = caixa(p, 6, y, larguraDaCaixa(ap), atual, porPagina, nome = null, continua = continua)
        y += altura + 8
        val aviso = if (escolhas.isNotEmpty() && pagina == todas.lastIndex) "Toque numa escolha" else "Toque para continuar"
        p.textoCentro(aviso, w / 2, y, Paleta.TEXTO_APAGADO)
    }

    companion object {
        private const val LINHAS_NO_RELOGIO = 4
        private const val LINHAS_NO_CELULAR = 5

        fun linhasPorPagina(ap: Aparelho) = if (ap.redondo) LINHAS_NO_RELOGIO else LINHAS_NO_CELULAR

        private fun yDaCaixaNoRelogio(ap: Aparelho) = ap.centroY - 6

        /** A largura da caixa de texto: no relógio, a da faixa mais larga do círculo. */
        fun larguraDaCaixa(ap: Aparelho): Int {
            if (!ap.redondo) return ap.largura - 12
            val y = yDaCaixaNoRelogio(ap)
            val altura = Componentes.alturaDaCaixa(LINHAS_NO_RELOGIO)
            return 2 * (ap.meiaLarguraNaFaixa(y, y + altura - 1) - 1)
        }

        /** A largura que o texto tem dentro da caixa. */
        fun larguraDoTexto(ap: Aparelho) = larguraDaCaixa(ap) - 12

        /** As páginas de [texto] no aparelho, sem as escolhas. */
        fun paginas(ap: Aparelho, texto: String): List<List<String>> =
            Fontes.normal.quebrar(texto, larguraDoTexto(ap)).chunked(linhasPorPagina(ap))

        /** Se a etiqueta com o nome de quem fala cabe em cima da caixa. */
        fun cabeONome(ap: Aparelho, nome: String) = Fontes.normal.largura(nome) + 10 <= larguraDaCaixa(ap) - 12

        /** Se uma escolha cabe numa linha da caixa, com a seta na frente. */
        fun cabeAEscolha(ap: Aparelho, escolha: String) =
            Interface.SETA_DIREITA.largura + 3 + Fontes.normal.largura(escolha) <= larguraDoTexto(ap)

        /**
         * A tela de uma fala da história, com o nome e o gênero do herói já trocados no texto e o
         * retrato de quem fala ([Retratos]). [quadro] faz tremer as palavras embaralhadas do Rei Demônio.
         */
        fun daFala(
            mapa: MapaRegiao, heroi: HeroiNoMapa, fala: Fala, aparencia: Aparencia, capitulo: String,
            retrato: Sprite? = Retratos.de(fala.quem), pagina: Int = 0, haMaisFalas: Boolean = true,
            escolhida: Int = 0, luz: Luz = Luz.DIA, quadro: Int = 0, semCena: Boolean = false,
        ): TelaDialogo {
            fun montar(s: String) = Texto.montar(s, aparencia.nome, aparencia.genero, quadro)
            return TelaDialogo(
                mapa, heroi, montar(fala.quem.nome), retrato, montar(fala.texto), capitulo, pagina,
                haMaisFalas, fala.escolhas.map(::montar), escolhida, luz, semCena,
            )
        }
    }
}
