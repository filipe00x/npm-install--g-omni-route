package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** A luz da cena atrás da caixa de texto. */
enum class Luz {
    DIA,
    ENTARDECER,
    NOITE,

    /** Fim de tarde, com o feixe de luz da Deusa descendo sobre o herói. */
    FEIXE,

    /** Noite de incêndio: as casas e o trigo em chamas. */
    CHAMAS,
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
    /** O ritmo da fala: as letras já escritas, quem acabou de chegar, o grito. Null, tudo escrito e parado. */
    val ritmo: RitmoDaFala? = null,
    /** O quanto a caixa já se abriu, de 0 a 1. */
    val abre: Float = 1f,
    /** As luzes atrás do retrato de quem não é gente (do escuro ao claro): o ouro da Deusa, a brasa dos demônios. */
    val aura: IntArray? = null,
) {
    /** Uma linha da caixa: um pedaço do texto ou uma das escolhas ([opcao] ≥ 0). */
    class Linha(val texto: String, val opcao: Int = -1)

    /** Um toque em qualquer lugar avança ([Toque.Confirmar]); nas escolhas, cada linha é uma [Toque.Opcao]. */
    fun desenhar(p: Pincel, ap: Aparelho) {
        p.alvo(0, 0, ap.largura, ap.altura, Toque.Confirmar)
        if (abre <= 0.02f) return
        if (ap.redondo) relogio(p, ap) else celular(p, ap)
    }

    // ---- O que se mexe ---------------------------------------------------------------------------------------

    /** O tranco do grito, que sacode a caixa e o retrato. */
    private fun sacode(): Pair<Int, Int> =
        if (ritmo == null || !ritmo.grito) 0 to 0 else Cinema.tranco(ritmo.t, 0.05f, 0.35f, 3f)

    /** O retrato pula um pixel enquanto a fala se escreve. */
    private fun quica(): Int = if (ritmo != null && !ritmo.completa && (ritmo.t * 8f).toInt() % 2 == 0) 1 else 0

    /** De 0 a 1 (e um pouco além, com a mola): o quanto o retrato de quem acabou de falar já entrou. */
    private fun entrada(): Float = if (ritmo == null) 1f else Cinema.mola(Cinema.fase(ritmo.doFalante, 0f, 0.3f))

    /** As luzes que giram atrás do retrato, em volta de ([cx], [cy]). */
    private fun luzes(p: Pincel, cx: Int, cy: Int, lado: Int) {
        val cores = aura ?: return
        if (ritmo == null) return
        val k = Cinema.suave(Cinema.fase(ritmo.doFalante, 0.05f, 0.5f))
        val raio = lado * 0.95f * k
        if (raio < 4f) return
        val t = ritmo.doFalante
        for (y in (cy - raio).toInt()..(cy + raio).toInt()) for (x in (cx - raio).toInt()..(cx + raio).toInt()) {
            val dx = x + 0.5f - cx
            val dy = y + 0.5f - cy
            val d = sqrt(dx * dx + dy * dy)
            if (d >= raio) continue
            val a = atan2(dy, dx)
            val v = (0.5f + 0.5f * sin(a * 9f + t * 0.9f)) * 0.7f + (0.5f + 0.5f * sin(a * 5f - t * 0.6f)) * 0.45f
            val f = (1f - d / raio) * 1.5f
            if (v * f < Cinema.limiar(x, y) * 0.75f) continue
            p.ponto(x, y, Cor.comAlfa(cores[if (v > 0.8f) 4 else if (v > 0.5f) 3 else 2], (215f * f.coerceAtMost(1f)).toInt()))
        }
    }

    /**
     * As [ate] primeiras letras de [texto]: a que acabou de sair vem dourada, e a palavra gritada treme em outra cor.
     * Devolve quantas letras o texto tem.
     */
    private fun escrever(p: Pincel, texto: String, x: Int, y: Int, ate: Int) {
        val r = ritmo
        if (r == null || (r.completa && !r.grito)) {
            p.texto(texto, x, y, Paleta.TEXTO)
            return
        }
        val f = Fontes.normal
        var cx = x
        var i = 0
        for (palavra in texto.split(' ')) {
            val grita = r.grito && RitmoDaFala.gritada(palavra)
            for (c in palavra) {
                if (i >= ate) return
                val nova = !r.completa && i == ate - 1
                val treme = if (grita && ((r.t * 24f).toInt() + i) % 3 == 0) (if (i % 2 == 0) 1 else -1) else 0
                p.texto(c.toString(), cx, y + treme, if (nova) Paleta.DESTAQUE else if (grita) GRITO else Paleta.TEXTO)
                cx += f.glifo(c).largura + f.espacamento
                i++
            }
            cx += f.glifo(' ').largura + f.espacamento
            i++
        }
    }

    /** As páginas desta fala no aparelho, já com as escolhas: elas ficam na página do fim da pergunta, se couberem. */
    fun paginas(ap: Aparelho): List<List<Linha>> {
        val porPagina = linhasPorPagina(ap)
        val opcoes = escolhas.mapIndexed { i, e -> Linha(e, i) }
        val juntas = opcoes.size < porPagina
        val doTexto = Paginas.de(texto, larguraDoTexto(ap), porPagina, noFim = if (juntas) opcoes.size else 0).map { pg -> pg.map { Linha(it) } }
        return when {
            opcoes.isEmpty() -> doTexto
            juntas -> doTexto.dropLast(1) + listOf(doTexto.last() + opcoes)
            else -> doTexto + opcoes.chunked(porPagina)
        }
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
            Luz.NOITE, Luz.CHAMAS -> Efeitos.noite(p, x, y, largura, altura)
        }
        if (luz != Luz.FEIXE) return
        val pesX = x + heroi.pesX - cam.esquerda
        val pesY = y + heroi.pesY - cam.topo
        p.recortado(x, y, largura, altura) {
            Efeitos.feixeDeLuz(p, pesX, topoDoFeixe, pesY, 22)
            p.deslocado(x - cam.esquerda, y - cam.topo) { VistaDoMapa.desenharHeroi(p, heroi) }
        }
    }

    /**
     * A caixa de texto com as linhas da página e, nas escolhas, a seta na escolhida. No relógio ela [cresce] do meio
     * ao abrir, ainda sem as letras; no celular é o painel inteiro que sobe.
     */
    private fun caixa(
        p: Pincel, x: Int, y: Int, largura: Int, linhas: List<Linha>, porPagina: Int, nome: String?, continua: Boolean, cresce: Boolean,
    ): Int {
        val altura = Componentes.alturaDaCaixa(porPagina, comNome = nome != null)
        if (abre < 1f && cresce) {
            val h = maxOf(6, (altura * Cinema.suave(abre)).roundToInt())
            Interface.janela(p, x, y + (altura - h) / 2, largura, h)
            return altura
        }
        Interface.janela(p, x, y, largura, altura)
        val seta = Interface.SETA_DIREITA
        val prontas = ritmo?.completa ?: true
        var falta = ritmo?.letras ?: Int.MAX_VALUE
        for ((i, linha) in linhas.take(porPagina).withIndex()) {
            val ly = y + 3 + i * Componentes.LINHA + (if (nome != null) 2 else 0)
            if (linha.opcao < 0) {
                if (falta > 0) escrever(p, linha.texto, x + 6, ly, falta)
                falta -= linha.texto.length
            } else if (prontas) {
                // As escolhas chegam depois da última letra, uma de cada vez.
                val k = ritmo?.let { Cinema.suave(Cinema.fase(it.depoisDoFim, 0.04f + 0.08f * linha.opcao, 0.2f + 0.08f * linha.opcao)) } ?: 1f
                if (k <= 0f) continue
                val lx = x + 6 + ((1f - k) * 14f).roundToInt()
                val marcada = linha.opcao == escolhida
                p.alvo(x + 2, ly - 1, largura - 4, Componentes.LINHA, Toque.Opcao(linha.opcao))
                if (marcada) {
                    val bate = if (ritmo != null && (ritmo.t * 3f).toInt() % 2 == 0) 1 else 0
                    p.sprite(seta, lx + bate, ly + Fontes.normal.topoMaiuscula + (Fontes.normal.alturaMaiuscula - seta.altura) / 2)
                }
                p.texto(linha.texto, lx + seta.largura + 3, ly, if (marcada) Paleta.DESTAQUE else Paleta.TEXTO)
            }
        }
        if (nome != null) etiqueta(p, x + 6, y - Componentes.SOBE_DA_ETIQUETA, nome)
        if (continua && prontas) {
            val bate = if (ritmo != null && (ritmo.depoisDoFim * 2.6f).toInt() % 2 == 1) 1 else 0
            Componentes.setaDeContinuar(p, x, y, largura, altura, bate)
        }
        return altura
    }

    /** A etiqueta do nome, que se abre do meio quando quem fala muda. */
    private fun etiqueta(p: Pincel, x: Int, y: Int, nome: String) {
        val k = if (ritmo == null) 1f else Cinema.suave(Cinema.fase(ritmo.doFalante, 0f, 0.16f))
        if (k >= 1f) {
            Componentes.etiqueta(p, x, y, nome)
            return
        }
        val largura = Fontes.normal.largura(nome) + 10
        val w = maxOf(6, (largura * k).roundToInt())
        Interface.janela(p, x + (largura - w) / 2, y, w, 13, destaque = true)
    }

    private fun relogio(p: Pincel, ap: Aparelho) {
        val porPagina = linhasPorPagina(ap)
        // Retrato no alto; o herói logo abaixo; e a caixa de texto na faixa mais larga do círculo.
        val rosto = retrato?.let { noRelogio(ap, it) }
        val lado = (rosto?.largura ?: 0) + 6
        val alto = (rosto?.altura ?: 0) + 6
        val yRetrato = yDoRetratoNoRelogio(ap, lado)
        val yCaixa = yDaCaixaNoRelogio(ap)
        val larguraCaixa = larguraDaCaixa(ap)
        val xCaixa = ap.centroX - larguraCaixa / 2

        if (!semCena) cena(p, 0, 0, ap.largura, ap.altura, heroiNaTelaY = yCaixa - 4, topoDoFeixe = if (rosto != null) yRetrato + alto else 0)
        val (tx, ty) = sacode()
        p.deslocado(tx, ty) {
            if (rosto != null && abre >= 1f) {
                // O retrato desce do alto da tela, passa um pouco do lugar e volta.
                val dy = ((entrada() - 1f) * (yRetrato + alto)).roundToInt() - quica()
                luzes(p, ap.centroX, yRetrato + alto / 2, lado)
                Componentes.retrato(p, ap.centroX - lado / 2, yRetrato + dy, rosto)
            }
            val todas = paginas(ap)
            val atual = todas.getOrElse(pagina) { emptyList() }
            val continua = pagina < todas.lastIndex || (haMaisFalas && escolhas.isEmpty())
            caixa(p, xCaixa, yCaixa, larguraCaixa, atual, porPagina, nome = falante, continua = continua, cresce = true)
        }
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val yPainel = yDoPainel(ap)
        if (!semCena) {
            p.retangulo(0, 0, w, ap.margemTopo, Paleta.PRETO)
            cena(p, 0, ap.margemTopo, w, yPainel - ap.margemTopo, heroiNaTelaY = (yPainel - ap.margemTopo) * 62 / 100)
        }
        val (tx, ty) = sacode()
        // O painel sobe do pé da tela.
        p.deslocado(tx, ty + ((1f - Cinema.suave(abre)) * (ap.altura - yPainel)).roundToInt()) { painel(p, ap, yPainel) }
    }

    private fun painel(p: Pincel, ap: Aparelho, yPainel: Int) {
        val w = ap.largura
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel + 4)
        var y = yPainel + 6
        val lado = if (retrato != null) retrato.largura + 6 else 0
        if (retrato != null) {
            p.recortado(0, 0, w, ap.altura) {
                luzes(p, 6 + lado / 2, y + lado / 2, lado)
                val dx = ((entrada() - 1f) * (lado + 10)).roundToInt()
                Componentes.retrato(p, 6 + dx, y - quica(), retrato)
            }
        }
        val chega = if (ritmo == null) 0 else ((1f - Cinema.suave(Cinema.fase(ritmo.doFalante, 0.05f, 0.3f))) * 40f).roundToInt()
        val xNome = if (retrato != null) 6 + lado + 8 else 8
        p.texto(falante, xNome + chega, y + 8, Paleta.DESTAQUE)
        p.texto(capitulo, xNome, y + 21, Paleta.TEXTO_APAGADO)
        y += maxOf(lado, ALTURA_DO_CABECALHO) + 6

        val porPagina = linhasPorPagina(ap)
        val todas = paginas(ap)
        val atual = todas.getOrElse(pagina) { emptyList() }
        val continua = pagina < todas.lastIndex || (haMaisFalas && escolhas.isEmpty())
        val altura = caixa(p, 6, y, larguraDaCaixa(ap), atual, porPagina, nome = null, continua = continua, cresce = false)
        y += altura + 5
        if (ritmo != null && !ritmo.completa) return
        val aviso = if (escolhas.isNotEmpty() && pagina == todas.lastIndex) "Toque numa escolha" else "Toque para continuar"
        p.textoCentro(aviso, w / 2, y, Paleta.TEXTO_APAGADO)
    }

    companion object {
        private const val LINHAS_NO_RELOGIO = 4
        private const val LINHAS_NO_CELULAR = 5

        /** No celular, a faixa do retrato e do nome, mesmo de quem não tem retrato. */
        private const val ALTURA_DO_CABECALHO = 46

        /** A cor da palavra gritada. */
        private val GRITO = Cor.rgb(0xFF9068)

        /** No celular, onde começa o painel da conversa: só o que ele precisa, e o resto da tela é a cena. */
        fun yDoPainel(ap: Aparelho): Int {
            val conteudo = 6 + ALTURA_DO_CABECALHO + 6 + Componentes.alturaDaCaixa(LINHAS_NO_CELULAR, comNome = false) + 5 + Fontes.normal.altura
            return ap.altura - ap.margemBase - conteudo - 4
        }

        /** No relógio, o alto da moldura do retrato, de [lado] pixels: o mais em cima que ela cabe no círculo. */
        internal fun yDoRetratoNoRelogio(ap: Aparelho, lado: Int = Retratos.LADO + 6): Int = ap.altura - ap.ultimaLinhaComMeiaLargura(lado / 2 + 1)

        /**
         * No relógio, quantas linhas do retrato cabem entre o alto da tela e a cabeça do herói. No menor, o retrato
         * inteiro taparia o herói e quem está do lado dele: fica só a faixa do rosto.
         */
        internal fun alturaDoRetratoNoRelogio(ap: Aparelho): Int =
            (yDoHeroi(ap) - Palco.ALTURA_DE_GENTE + 3 - yDoRetratoNoRelogio(ap) - 6).coerceIn(20, Retratos.LADO)

        /** A faixa do rosto do retrato [r], quando ele não cabe inteiro: perde mais do peito que do cabelo. */
        private fun noRelogio(ap: Aparelho, r: Sprite): Sprite {
            val altura = minOf(r.altura, alturaDoRetratoNoRelogio(ap))
            if (altura == r.altura) return r
            val topo = (r.altura - altura) * 2 / 5
            return Sprite(r.largura, altura, r.pixels.copyOfRange(topo * r.largura, (topo + altura) * r.largura))
        }

        /** Até onde a cena aparece durante uma fala: o alto da caixa (com a etiqueta do nome), no relógio, ou do painel. */
        internal fun fimDaCena(ap: Aparelho): Int = if (ap.redondo) yDaCaixaNoRelogio(ap) - Componentes.SOBE_DA_ETIQUETA else yDoPainel(ap)

        /** O pé do herói na tela durante uma fala: em cima da caixa, no relógio; no meio da cena, no celular. */
        fun yDoHeroi(ap: Aparelho): Int =
            if (ap.redondo) yDaCaixaNoRelogio(ap) - 4 else ap.margemTopo + (yDoPainel(ap) - ap.margemTopo) * 62 / 100

        /** As luzes atrás do retrato de [quem]: o ouro da Deusa, a brasa dos demônios, o frio dos mortos. */
        fun auraDe(quem: Personagem): IntArray? = when (quem) {
            Personagem.PAIMON -> AURA_DE_OURO
            in DEMONIOS -> AURA_DE_BRASA
            in DRAGOES -> AURA_DO_CEU
            else -> null
        }

        private val DEMONIOS = setOf(
            Personagem.DIABOLUS, Personagem.FAGULHO, Personagem.KARZOG, Personagem.VORAG, Personagem.MAMRAK, Personagem.LUCENDRA,
            Personagem.GRILHAO, Personagem.SOMBRA,
        )
        private val DRAGOES = setOf(Personagem.VOLTHERON, Personagem.NERISSA, Personagem.HJALMIRA, Personagem.IGNAVAR)

        private val AURA_DE_OURO = intArrayOf(Cor.rgb(0x5C3C10), Cor.rgb(0x9C6C1C), Cor.rgb(0xE0A840), Cor.rgb(0xFFD878), Cor.rgb(0xFFF8D8))
        private val AURA_DE_BRASA = intArrayOf(Cor.rgb(0x200408), Cor.rgb(0x5C0C14), Cor.rgb(0x9C1C1C), Cor.rgb(0xD84020), Cor.rgb(0xF88838))
        private val AURA_DO_CEU = intArrayOf(Cor.rgb(0x0C1838), Cor.rgb(0x1C3C74), Cor.rgb(0x3C78C0), Cor.rgb(0x78C0F0), Cor.rgb(0xE8FCFF))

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
        fun paginas(ap: Aparelho, texto: String): List<List<String>> = Paginas.de(texto, larguraDoTexto(ap), linhasPorPagina(ap))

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
            ritmo: RitmoDaFala? = null, abre: Float = 1f,
        ): TelaDialogo {
            fun montar(s: String) = Texto.montar(s, aparencia.nome, aparencia.genero, quadro)
            return TelaDialogo(
                mapa, heroi, montar(fala.quem.nome), retrato, montar(fala.texto), capitulo, pagina,
                haMaisFalas, fala.escolhas.map(::montar), escolhida, luz, semCena, ritmo, abre, auraDe(fala.quem),
            )
        }
    }
}
