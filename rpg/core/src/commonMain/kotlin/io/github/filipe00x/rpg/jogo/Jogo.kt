package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Estado
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.gfx.Alvo
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Cena
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Item
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.itens.ItemDeArmadura
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Morador
import io.github.filipe00x.rpg.mundo.TipoDePonto
import io.github.filipe00x.rpg.telas.Andar
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotaoDaLuta
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.EspacoDaMontagem
import io.github.filipe00x.rpg.telas.Ficha
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.HeroiNoMapa
import io.github.filipe00x.rpg.telas.IconesDasHabilidades
import io.github.filipe00x.rpg.telas.ItemDaLista
import io.github.filipe00x.rpg.telas.SecaoDaLoja
import io.github.filipe00x.rpg.telas.TelaCriacao
import io.github.filipe00x.rpg.telas.TelaDialogo
import io.github.filipe00x.rpg.telas.TelaExploracao
import io.github.filipe00x.rpg.telas.TelaHabilidades
import io.github.filipe00x.rpg.telas.TelaLista
import io.github.filipe00x.rpg.telas.TelaLoja
import io.github.filipe00x.rpg.telas.TelaLuta
import io.github.filipe00x.rpg.telas.Toque
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** O que o jogo pede à plataforma (veja [Jogo.tirarEventos]). */
sealed class Evento {
    /** Vibrar por [ms] milissegundos. */
    data class Vibrar(val ms: Int) : Evento()

    /** Abrir um campo de texto para o nome do herói; a resposta volta por [Jogo.definirNome]. */
    data class PedirNome(val atual: String, val maximo: Int) : Evento()

    /** Guardar a partida: o texto inteiro, num arquivo só. */
    data class Salvar(val texto: String) : Evento()
}

/**
 * Um quadro pronto para a tela. Fora da luta, só a [tela] (opaca), em [Aparelho.largura]×[Aparelho.altura],
 * ampliada [Aparelho.escala] vezes a partir de ([Aparelho.sobraX], [Aparelho.sobraY]). Na luta, também o
 * [mundo], ampliado [Aparelho.escalaDoMundo] vezes a partir do canto, com a tela transparente por cima.
 */
class Quadro(val mundo: Imagem?, val tela: Imagem)

/**
 * O jogo inteiro, de uma ponta à outra: o título, a criação do herói, a história, as lutas, o mapa, a vila
 * e o salvamento. A plataforma (o app do relógio ou do celular) só passa os toques, a coroa, o voltar e o
 * tempo, desenha o [quadro] e atende os [Evento]s. Tudo aqui é determinístico: os mesmos toques, no mesmo
 * tempo, dão sempre o mesmo jogo (é assim que os testes jogam o prólogo inteiro).
 *
 * [salvo] é o texto da última partida salva, se houver.
 */
class Jogo(val ap: Aparelho, salvo: String? = null) {
    /** A partida em andamento (ou a salva, antes de continuar). */
    var partida: Partida? = salvo?.let { Partida.carregar(it) }
        private set

    private var vibracao = partida?.vibracao ?: true
    private val eventos = mutableListOf<Evento>()
    private var alvos: List<Alvo> = emptyList()
    private var alvosDe: Modo? = null
    private val tela = Imagem(ap.largura, ap.altura)
    private val mundo: Imagem by lazy { Imagem(ap.larguraDoMundo, ap.alturaDoMundo) }

    /** Segundos de jogo desde o começo (anima as falas embaralhadas e dá a semente das lutas). */
    var tempo = 0f
        private set

    private var aviso: String? = null
    private var avisoFalta = 0f

    private var modo: Modo = titulo()

    /** O nome da tela de agora, para os testes e para a plataforma. */
    val nomeDoModo: String get() = modo.nome

    /** Se a tela de agora é uma luta (a plataforma pode manter a tela acesa). */
    val emLuta: Boolean get() = modo is Luta

    /** Os pedidos à plataforma desde a última vez. */
    fun tirarEventos(): List<Evento> {
        val e = eventos.toList()
        eventos.clear()
        return e
    }

    // ---- A entrada ------------------------------------------------------------------------------

    private class Dedo(val modo: Any, val x0: Int, val y0: Int, val chave: Any?) {
        var arrastou = false
    }

    private val dedos = mutableMapOf<Int, Dedo>()

    private fun xNaTela(xPx: Float) = kotlin.math.floor((xPx - ap.sobraX) / ap.escala).toInt()
    private fun yNaTela(yPx: Float) = kotlin.math.floor((yPx - ap.sobraY) / ap.escala).toInt()

    /** Um dedo encostou em ([xPx], [yPx]), em pixels reais da tela. */
    fun apertar(dedo: Int, xPx: Float, yPx: Float) {
        if (alvosDe !== modo) quadro()
        val x = xNaTela(xPx)
        val y = yNaTela(yPx)
        val chave = Alvo.em(alvos, x, y)?.chave
        val m = modo
        dedos[dedo] = Dedo(m, x, y, chave)
        m.apertar(dedo, x, y, xPx / ap.escalaDoMundo, yPx / ap.escalaDoMundo, chave)
    }

    fun arrastar(dedo: Int, xPx: Float, yPx: Float) {
        val d = dedos[dedo] ?: return
        val x = xNaTela(xPx)
        val y = yNaTela(yPx)
        if (abs(x - d.x0) > ARRASTO || abs(y - d.y0) > ARRASTO) d.arrastou = true
        if (d.modo === modo) modo.arrastar(dedo, x, y, xPx / ap.escalaDoMundo, yPx / ap.escalaDoMundo)
    }

    /** O dedo saiu. Se ele não arrastou, foi um toque. */
    fun soltar(dedo: Int, xPx: Float, yPx: Float) {
        val d = dedos.remove(dedo) ?: return
        if (d.modo !== modo) return
        modo.soltar(dedo)
        if (!d.arrastou && modo.tocaAoSoltar) modo.tocar(d.chave)
    }

    /** O sistema tirou os dedos (uma notificação, a tela apagou). */
    fun cancelar() {
        for (id in dedos.keys) modo.soltar(id)
        dedos.clear()
    }

    /** Um toque inteiro (apertar e soltar no mesmo ponto), para os testes e para quem só tem cliques. */
    fun tocar(xPx: Float, yPx: Float) {
        apertar(TOQUE, xPx, yPx)
        soltar(TOQUE, xPx, yPx)
    }

    /** A coroa (ou a bezel) girou [passos]: positivo no sentido do relógio. */
    fun girar(passos: Int) {
        if (passos != 0) modo.girar(passos)
    }

    /** O voltar do sistema (deslizar para a direita no relógio). Devolve false se o app deve fechar. */
    fun voltar(): Boolean = modo.voltar()

    /** A resposta ao [Evento.PedirNome]. */
    fun definirNome(nome: String) {
        (modo as? Criacao)?.definirNome(nome)
    }

    /** Anda o jogo [segundos] (a plataforma chama a cada quadro). */
    fun atualizar(segundos: Float) {
        val dt = segundos.coerceIn(0f, 0.25f)
        tempo += dt
        if (aviso != null) {
            avisoFalta -= dt
            if (avisoFalta <= 0f) aviso = null
        }
        modo.atualizar(dt)
    }

    /** Desenha a tela de agora. As imagens são reaproveitadas de um quadro para o outro. */
    fun quadro(): Quadro {
        val m = modo
        val lista = mutableListOf<Alvo>()
        var imagemDoMundo: Imagem? = null
        if (m.temMundo) {
            mundo.preencher(Paleta.PRETO)
            m.desenharMundo(Pincel(mundo))
            imagemDoMundo = mundo
            tela.preencher(0)
        } else {
            tela.preencher(Paleta.PRETO)
        }
        val p = Pincel(tela, camada = m.temMundo)
        p.alvos = lista
        m.desenhar(p)
        desenharAviso(p)
        alvos = lista
        alvosDe = m
        return Quadro(imagemDoMundo, tela)
    }

    /** Os pontos que se tocam no último quadro (para os testes acharem os botões). */
    fun alvos(): List<Alvo> {
        if (alvosDe !== modo) quadro()
        return alvos
    }

    /** Toca no primeiro alvo com a [chave] (para os testes), no meio dele. */
    fun tocarEm(chave: Any): Boolean {
        val a = alvos().lastOrNull { it.chave == chave } ?: return false
        tocar(ap.sobraX + (a.centroX + 0.5f) * ap.escala, ap.sobraY + (a.centroY + 0.5f) * ap.escala)
        return true
    }

    // ---- O aviso no pé da tela ------------------------------------------------------------------

    private fun avisar(texto: String) {
        aviso = texto
        avisoFalta = DURACAO_DO_AVISO
    }

    private fun desenharAviso(p: Pincel) {
        val t = aviso ?: return
        val f = Fontes.normal
        val y = if (ap.redondo) ap.altura * 64 / 100 else ap.altura - ap.margemBase - 72
        val maxima = if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(y, y + 24) - 10 else ap.largura - 16
        val linhas = f.quebrar(t, maxima - 12).take(2)
        val largura = min(maxima, linhas.maxOf { f.largura(it) } + 14)
        val altura = linhas.size * 10 + 6
        val x = ap.centroX - largura / 2
        Interface.janela(p, x, y, largura, altura, destaque = true)
        for ((i, l) in linhas.withIndex()) p.textoCentro(l, ap.centroX, y + 3 + i * 10, Paleta.TEXTO)
    }

    // ---- Salvar e vibrar ------------------------------------------------------------------------

    private fun salvar() {
        partida?.let { eventos += Evento.Salvar(it.salvar()) }
    }

    private fun vibrar(ms: Int) {
        if (vibracao) eventos += Evento.Vibrar(ms)
    }

    // ---- Os desenhos do herói, guardados até o equipamento mudar ----------------------------------

    private var chaveDosDesenhos: Pair<Aparencia, Any?>? = null
    private var desenhoNoMapa: Sprite? = null
    private var desenhoGrande: Sprite? = null

    private fun conferirDesenhos(p: Partida) {
        val chave = p.aparencia to p.equipamento
        if (chave != chaveDosDesenhos) {
            chaveDosDesenhos = chave
            desenhoNoMapa = null
            desenhoGrande = null
            andarGuardado = null
            andarDosMoradores.clear()
        }
    }

    private fun spriteNoMapa(): Sprite {
        val p = partida ?: return Heroi.noMapa(Aparencia())
        conferirDesenhos(p)
        return desenhoNoMapa ?: Heroi.noMapa(p.aparencia, p.equipamento).also { desenhoNoMapa = it }
    }

    private fun heroiGrande(): Sprite {
        val p = partida ?: return HEROI_DO_TITULO
        conferirDesenhos(p)
        return desenhoGrande ?: Heroi.grande(p.aparencia, p.equipamento).also { desenhoGrande = it }
    }

    private fun ficha(p: Partida) = Ficha(
        p.aparencia.nome, p.nivel, p.vida, p.vidaMax, p.magia, p.magiaMax, p.experiencia, p.experienciaProxima,
    )

    /** O nome da classe na luta: com o forcado, o herói ainda é um camponês. */
    private fun nomeDaClasse(p: Partida): String = when {
        p.equipamento.arma?.arma == Arma.FORCADO -> if (p.aparencia.genero == Genero.HEROINA) "Camponesa" else "Camponês"
        else -> p.classe
    }

    private val campos = mutableMapOf<MapaRegiao, Campo>()
    private fun campoDe(mapa: MapaRegiao) = campos.getOrPut(mapa) { Campo.de(mapa) }

    // ---- A história -----------------------------------------------------------------------------

    /** Começa (ou recomeça) o passo da história em que a partida está. */
    private fun iniciarPasso() {
        val p = partida ?: run {
            modo = titulo()
            return
        }
        modo = when (val passo = Enredo.passo(p.passo)) {
            is Passo.Conversa -> Conversa(passo)
            is Passo.Luta -> Luta(passo.encontro, missao = null, historia = true)
            is Passo.Classe -> escolhaDaClasse()
            is Passo.Livre -> explorando()
        }
    }

    private fun avancarHistoria() {
        val p = partida ?: return
        p.passo = Enredo.depois(p.passo).id
        salvar()
        iniciarPasso()
    }

    // ---- Os modos -------------------------------------------------------------------------------

    /** Uma tela do jogo, com o que ela faz com cada entrada. */
    private abstract inner class Modo(val nome: String) {
        /** Nas telas comuns, um toque vale quando o dedo sai; na luta, quando encosta. */
        open val tocaAoSoltar = true
        open val temMundo = false

        abstract fun desenhar(p: Pincel)
        open fun desenharMundo(p: Pincel) {}
        open fun tocar(chave: Any?) {}
        open fun girar(passos: Int) {}

        /** Devolve false quando não há para onde voltar (no título, o app fecha). */
        open fun voltar(): Boolean = true
        open fun atualizar(segundos: Float) {}
        open fun apertar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float, chave: Any?) {}
        open fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {}
        open fun soltar(dedo: Int) {}
    }

    /**
     * Uma [TelaLista]: o título, a vila, a estalagem, as missões, o baú das classes, o fim da luta, o
     * menu e a pausa. [montar] faz a tela para a opção marcada; [escolher] faz o que a opção pede.
     * Com [tocarEscolhe], um toque numa opção do celular já a escolhe; sem ele, o toque marca e o botão
     * escolhe. [aoVoltar] é o voltar do sistema (sem ele, no título, o app fecha).
     */
    private inner class Menu(
        nome: String,
        var sel: Int = 0,
        private val tocarEscolhe: Boolean = true,
        private val podeFechar: Boolean = false,
        private val aoVoltar: (() -> Unit)? = null,
        private val montar: (Int) -> TelaLista,
        private val escolher: (Int) -> Unit,
    ) : Modo(nome) {
        private var guardada: TelaLista? = null
        private var selDaGuardada = -1

        fun tela(): TelaLista {
            val g = guardada
            if (g != null && selDaGuardada == sel) return g
            return montar(sel).also {
                guardada = it
                selDaGuardada = sel
            }
        }

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun tocar(chave: Any?) {
            when (chave) {
                is Toque.Girar -> girar(chave.passos)
                Toque.Confirmar -> escolherA(sel)
                is Toque.Opcao -> if (tocarEscolhe || chave.indice == sel || ap.redondo) {
                    sel = chave.indice
                    escolherA(chave.indice)
                } else {
                    sel = chave.indice
                }
                else -> Unit
            }
        }

        private fun escolherA(i: Int) {
            if (i !in tela().itens.indices) return
            escolher(i)
            guardada = null
        }

        override fun girar(passos: Int) {
            val n = tela().itens.size
            if (n > 0) sel = (sel + passos).mod(n)
        }

        override fun voltar(): Boolean {
            val v = aoVoltar ?: return !podeFechar
            v()
            return true
        }
    }

    // ---- O título --------------------------------------------------------------------------------

    private fun titulo(): Modo {
        val salva = partida
        val opcoes = buildList {
            if (salva != null) add("Continuar")
            add("Novo jogo")
            add("Opções")
        }
        return Menu("titulo", podeFechar = true, montar = { s ->
            TelaLista(
                TITULO_DO_JOGO,
                opcoes.map { o ->
                    when (o) {
                        "Continuar" -> ItemDaLista(
                            o, Interface.SETA_DIREITA, "NV ${salva!!.nivel}",
                            "${salva.aparencia.nome}, ${ondeEsta(salva)}.",
                        )
                        "Novo jogo" -> ItemDaLista(o, Interface.CASA, descricao = "A história desde o começo, em Vila Aurora.")
                        else -> ItemDaLista(o, Interface.ALERTA, if (vibracao) "VIBRA" else "SEM VIBRAR", "Vibrar nos golpes fortes e ao subir de nível.")
                    }
                },
                s, figura = heroiGrande(),
            )
        }) { i ->
            when (opcoes[i]) {
                "Continuar" -> iniciarPasso()
                "Novo jogo" -> modo = if (salva != null) confirmarNovoJogo() else Criacao()
                else -> {
                    vibracao = !vibracao
                    partida?.let {
                        it.vibracao = vibracao
                        salvar()
                    }
                    vibrar(40)
                }
            }
        }
    }

    private fun ondeEsta(p: Partida): String = when (val passo = Enredo.passo(p.passo)) {
        is Passo.Livre -> p.regiao.nome
        is Passo.Conversa -> Historia.cena(passo.cena).lugar.substringBefore(",").lowercase().let { "em: $it" }
        else -> "no prólogo"
    }

    private fun confirmarNovoJogo(): Modo = Menu("novo", aoVoltar = { modo = titulo() }, montar = { s ->
        TelaLista(
            "Novo jogo",
            listOf(
                ItemDaLista("Apagar e começar", Interface.CASA, descricao = "A partida salva vai embora."),
                ItemDaLista("Voltar", Interface.SETA_DIREITA),
            ),
            s, texto = "Começar de novo apaga a partida salva.", escuro = true,
        )
    }) { i ->
        modo = if (i == 0) Criacao() else titulo()
    }

    // ---- A criação do herói ---------------------------------------------------------------------

    private inner class Criacao : Modo("criacao") {
        var aparencia = Aparencia()
        var campo = CampoDaCriacao.GENERO
        private var guardada: TelaCriacao? = null

        private fun tela() = guardada ?: TelaCriacao(aparencia, campo).also { guardada = it }

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun tocar(chave: Any?) {
            when (chave) {
                Toque.Nome -> {
                    campo = CampoDaCriacao.NOME
                    eventos += Evento.PedirNome(aparencia.nome, Aparencia.MAXIMO_DO_NOME)
                }
                is Toque.Aba -> campo = CampoDaCriacao.entries[chave.indice]
                is Toque.Girar -> {
                    val c = CampoDaCriacao.entries[chave.grupo]
                    campo = c
                    mudar(c, chave.passos)
                }
                is Toque.Valor -> {
                    val c = CampoDaCriacao.entries[chave.grupo]
                    campo = c
                    definir(c, chave.indice)
                }
                Toque.Confirmar -> comecar()
                else -> return
            }
            guardada = null
        }

        override fun girar(passos: Int) {
            if (campo == CampoDaCriacao.NOME) campo = CampoDaCriacao.GENERO
            mudar(campo, passos)
            guardada = null
        }

        override fun voltar(): Boolean {
            modo = titulo()
            return true
        }

        private fun mudar(c: CampoDaCriacao, passos: Int) {
            val a = aparencia
            val (atual, total) = when (c) {
                CampoDaCriacao.NOME -> return
                CampoDaCriacao.GENERO -> a.genero.ordinal to Genero.entries.size
                CampoDaCriacao.PELE -> a.pele.ordinal to TomDePele.entries.size
                CampoDaCriacao.CABELO -> a.cabelo.ordinal to CorDoCabelo.entries.size
                CampoDaCriacao.PENTEADO -> a.penteado.ordinal to Penteado.entries.size
                CampoDaCriacao.ROUPA -> a.roupa.ordinal to RoupaInicial.entries.size
            }
            definir(c, (atual + passos).mod(total))
        }

        private fun definir(c: CampoDaCriacao, i: Int) {
            val a = aparencia
            aparencia = when (c) {
                CampoDaCriacao.NOME -> a
                CampoDaCriacao.GENERO -> {
                    val g = Genero.entries[i]
                    // O nome que veio pronto acompanha: Herói vira Heroína.
                    val nome = if (a.nome == a.genero.nome) g.nome else a.nome
                    Aparencia(nome, a.pele, a.cabelo, a.roupa, g, a.penteado)
                }
                CampoDaCriacao.PELE -> Aparencia(a.nome, TomDePele.entries[i], a.cabelo, a.roupa, a.genero, a.penteado)
                CampoDaCriacao.CABELO -> Aparencia(a.nome, a.pele, CorDoCabelo.entries[i], a.roupa, a.genero, a.penteado)
                CampoDaCriacao.PENTEADO -> Aparencia(a.nome, a.pele, a.cabelo, a.roupa, a.genero, Penteado.entries[i])
                CampoDaCriacao.ROUPA -> Aparencia(a.nome, a.pele, a.cabelo, RoupaInicial.entries[i], a.genero, a.penteado)
            }
        }

        fun definirNome(nome: String) {
            val limpo = nome.trim().filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '\'' }
            if (limpo.isEmpty()) return
            val a = aparencia
            aparencia = Aparencia(limpo, a.pele, a.cabelo, a.roupa, a.genero, a.penteado)
            guardada = null
        }

        private fun comecar() {
            val p = Partida(aparencia)
            p.vibracao = vibracao
            partida = p
            salvar()
            iniciarPasso()
        }
    }

    // ---- Os diálogos ----------------------------------------------------------------------------

    private inner class Conversa(val passo: Passo.Conversa) : Modo("conversa:${passo.id}") {
        private var cena: Cena = Historia.cena(passo.cena)
        private var indice = passo.de
        private var ate = passo.ate
        private var pagina = 0
        private var escolhida = 0

        /** Durante um desvio (o "Recusar"), a fala da cena de antes por onde a conversa continua. */
        private var retorno = -1
        private val heroi = HeroiNoMapa(passo.coluna, passo.linha, spriteNoMapa())
        private val mapa = Encontros.mapaDa(partida?.regiao ?: io.github.filipe00x.rpg.mundo.Regiao.VALE_DO_TRIGO)

        private fun tela(): TelaDialogo = TelaDialogo.daFala(
            mapa, heroi, cena.falas[indice], partida!!.aparencia, cena.parte.titulo,
            pagina = pagina, haMaisFalas = true, escolhida = escolhida, luz = passo.luz, quadro = (tempo * 6f).toInt(),
        )

        /** A fala de agora e a cena dela. */
        val falaAtual: Fala get() = cena.falas[indice]
        val cenaAtual: String get() = cena.id

        /** Se a página de agora é a das escolhas. */
        fun naPergunta(): Boolean {
            if (cena.falas[indice].escolhas.isEmpty()) return false
            return pagina >= tela().paginas(ap).lastIndex
        }

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun tocar(chave: Any?) {
            if (naPergunta()) {
                responder(if (chave is Toque.Opcao) chave.indice else escolhida)
                return
            }
            if (pagina < tela().paginas(ap).lastIndex) pagina++ else proxima()
        }

        override fun girar(passos: Int) {
            if (!naPergunta()) return
            escolhida = (escolhida + passos).mod(cena.falas[indice].escolhas.size)
        }

        override fun voltar(): Boolean {
            modo = pausa(this)
            return true
        }

        private fun responder(i: Int) {
            val d = passo.desvio
            when {
                d != null && i == d.opcao -> {
                    if (retorno < 0) retorno = indice + 1
                    cena = Historia.cena(d.cena)
                    indice = 0
                    ate = cena.falas.lastIndex
                }
                retorno >= 0 -> {
                    cena = Historia.cena(passo.cena)
                    indice = retorno
                    ate = passo.ate
                    retorno = -1
                }
                else -> {
                    proxima()
                    return
                }
            }
            pagina = 0
            escolhida = 0
        }

        private fun proxima() {
            if (indice < ate) {
                indice++
                pagina = 0
                escolhida = 0
                return
            }
            val p = partida ?: return
            passo.junta?.let { if (it !in p.companheiros) p.companheiros += it }
            avancarHistoria()
        }
    }

    // ---- A escolha da classe --------------------------------------------------------------------

    private fun escolhaDaClasse(): Modo {
        val p = partida!!
        val tipos = TipoDeArma.entries
        val figuras = mutableMapOf<Int, Sprite>()
        fun armaDo(t: TipoDeArma) = Arma.entries.first { it.temTier && it.tipo == t }
        return Menu("classe", tocarEscolhe = false, aoVoltar = { modo = pausa(modo) }, montar = { s ->
            val t = tipos[s]
            TelaLista(
                "O baú do Piaro",
                tipos.map { ItemDaLista(it.classe, IconesDasHabilidades.daArma(it), armaDo(it).nome.uppercase(), Classes.resumo(it)) },
                s,
                figura = figuras.getOrPut(s) { Heroi.grande(p.aparencia, ItemDeArma(armaDo(t), Tier.T1).empunharEm(p.equipamento)) },
                botao = "Escolher",
            )
        }) { i ->
            p.escolherClasse(tipos[i])
            salvar()
            vibrar(60)
            avancarHistoria()
        }
    }

    // ---- A luta ---------------------------------------------------------------------------------

    /**
     * Uma luta. [inicio] é onde o herói começa, em pixels do mapa: na exploração, a luta começa onde ele
     * estava (sem ele, no lugar marcado no [encontro]).
     */
    private inner class Luta(
        val encontro: Encontro,
        val missao: Missao?,
        val historia: Boolean,
        val inicio: Pair<Float, Float>? = null,
    ) : Modo("luta:${encontro.id}") {
        override val tocaAoSoltar = false
        override val temMundo = true

        private val p = partida!!
        private val montagem = p.montagem()
        private val ativa = p.equipamento.peito?.let { Efeitos.doConjunto(it.conjunto).peito }

        val heroi = Lutador(
            nome = p.aparencia.nome,
            nivel = p.nivel,
            tipo = p.tipo,
            vidaMax = p.vidaMax,
            magiaMax = p.magiaMax,
            x = inicio?.first ?: (encontro.heroiColuna * TILE),
            y = inicio?.second ?: (encontro.heroiLinha * TILE),
            recargaSimples = montagem.simples.recarga.toFloat(),
            recargaForte = montagem.forte.recarga.toFloat(),
            recargaPeito = ativa?.recarga?.toFloat() ?: 0f,
            pocoes = p.pocoes,
            forca = Progressao.forca(p.nivel, p.tipo, p.atributos),
            defesa = Progressao.defesa(p.atributos),
            temForte = montagem.forte.proficiencia <= p.proficiencia(),
            curaDaPocao = if (p.tem(Companheiro.BERTA)) 0.6f else 0.4f,
        ).also {
            it.vida = p.vida.coerceIn(1, it.vidaMax)
            it.magia = p.magia.coerceIn(0, it.magiaMax)
            it.energia = p.energia
        }

        val batalha = Batalha(
            encontro.mapa, heroi, encontro.inimigos(),
            zonaX = encontro.zonaColuna * TILE, zonaY = encontro.zonaLinha * TILE,
            semente = encontro.semente + (tempo * 10f).toInt(),
            bonusDeOuro = if (p.tem(Companheiro.MOLL)) 1.25f else 1f,
            podeFugir = encontro.podeFugir && !historia,
        )

        private val ult = Habilidades.ultDa(p.equipamento.arma?.arma ?: Arma.FORCADO)
        val tela = TelaLuta(
            batalha, p.aparencia, p.equipamento, nomeDaClasse(p),
            HabilidadeNoBotao(montagem.simples.nome, IconesDasHabilidades.de(montagem.simples)),
            HabilidadeNoBotao(montagem.forte.nome, IconesDasHabilidades.de(montagem.forte)),
            HabilidadeNoBotao(ult.nome, IconesDasHabilidades.de(ult)),
            ativa?.let { HabilidadeNoBotao(it.nome, Interface.ARMADURA) },
        )

        /** O ponto do mapa para onde o herói anda (o toque no chão). */
        private var destino: Pair<Float, Float>? = null

        /** A direção do direcional do celular, enquanto o polegar estiver nele. */
        private var direcao: Pair<Float, Float>? = null
        private var dedoDoDirecional = -1
        private var dedoNoChao = -1
        private val apertados = mutableSetOf<BotaoDaLuta>()
        private var alvoTocado: Inimigo? = null
        private var vidaAntes = heroi.vida

        /** Segundos desde que a luta acabou (as moedas ainda voam antes da janela da vitória). */
        private var fim = 0f

        /** O jogador fugiu pela pausa. */
        var desistiu = false

        override fun desenharMundo(p: Pincel) = tela.desenharMundo(p, ap)
        override fun desenhar(p: Pincel) = tela.desenhar(p, ap)

        override fun apertar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float, chave: Any?) {
            if (batalha.acabou) return
            when (chave) {
                BotaoDaLuta.PAUSA -> modo = pausaDaLuta(this)
                BotaoDaLuta.DIRECIONAL -> {
                    dedoDoDirecional = dedo
                    destino = null
                    mirar(x, y)
                }
                is BotaoDaLuta -> apertados += chave
                is Inimigo -> {
                    alvoTocado = chave
                    destino = null
                }
                else -> {
                    dedoNoChao = dedo
                    destino = tela.noMapa(ap, xMundo, yMundo)
                }
            }
        }

        override fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {
            when (dedo) {
                dedoDoDirecional -> mirar(x, y)
                dedoNoChao -> destino = tela.noMapa(ap, xMundo, yMundo)
            }
        }

        override fun soltar(dedo: Int) {
            if (dedo == dedoDoDirecional) {
                dedoDoDirecional = -1
                direcao = null
            }
            if (dedo == dedoNoChao) dedoNoChao = -1
        }

        private fun mirar(x: Int, y: Int) {
            val (cx, cy, _) = TelaLuta.direcional(ap)
            val dx = (x - cx).toFloat()
            val dy = (y - cy).toFloat()
            direcao = if (dx * dx + dy * dy < 16f) null else dx to dy
        }

        /** A coroa troca o alvo, girando em volta do herói. */
        override fun girar(passos: Int) {
            val vivos = batalha.inimigos.filter { it.vivo && it.estado != Estado.DORMINDO }
                .sortedBy { atan2(it.y - heroi.y, it.x - heroi.x) }
            if (vivos.isEmpty()) return
            val atual = vivos.indexOf(batalha.alvo)
            alvoTocado = vivos[(atual + passos).mod(vivos.size)]
            destino = null
        }

        override fun voltar(): Boolean {
            if (!batalha.acabou) modo = pausaDaLuta(this)
            return true
        }

        /** Para a plataforma e os testes: anda a luta com um comando pronto. */
        fun passo(segundos: Float, c: Comando) {
            batalha.passo(segundos, c)
            tela.acompanhar(segundos)
        }

        override fun atualizar(segundos: Float) {
            if (!batalha.acabou || batalha.vitoria) {
                val (dx, dy) = direcaoAgora()
                val auto = autoLuta
                val c = if (batalha.acabou) {
                    Comando.NADA
                } else if (auto != null) {
                    auto(batalha)
                } else {
                    Comando(
                        dx, dy,
                        esquivar = BotaoDaLuta.ESQUIVA in apertados,
                        simples = BotaoDaLuta.SIMPLES in apertados,
                        forte = BotaoDaLuta.FORTE in apertados,
                        ult = BotaoDaLuta.ULT in apertados,
                        peito = BotaoDaLuta.PEITO in apertados,
                        pocao = BotaoDaLuta.POCAO in apertados,
                        alvo = alvoTocado,
                    )
                }
                apertados.clear()
                alvoTocado = null
                passo(segundos, c)
                val perdeu = vidaAntes - heroi.vida
                if (perdeu > 0 && perdeu >= max(2, heroi.vidaMax * 12 / 100)) vibrar(70)
                vidaAntes = heroi.vida
            }
            if (batalha.acabou || desistiu) {
                fim += segundos
                val espera = when {
                    desistiu || batalha.fugiu -> 0f
                    batalha.vitoria -> ESPERA_DA_VITORIA
                    else -> ESPERA_DA_DERROTA
                }
                if (fim >= espera) concluir(this)
            }
        }

        private fun direcaoAgora(): Pair<Float, Float> {
            direcao?.let { return it }
            val d = destino ?: return 0f to 0f
            val dx = d.first - heroi.x
            val dy = d.second - heroi.y
            if (dx * dx + dy * dy < 9f) {
                destino = null
                return 0f to 0f
            }
            return dx to dy
        }
    }

    private fun pausaDaLuta(l: Luta): Modo {
        val podeFugir = l.batalha.podeFugir
        val opcoes = buildList {
            add("Continuar")
            if (podeFugir) add("Fugir")
            add("Sair para o título")
        }
        return Menu("pausa", aoVoltar = { modo = l }, montar = { s ->
            TelaLista(
                "Pausa",
                opcoes.map {
                    when (it) {
                        "Continuar" -> ItemDaLista(it, Interface.SETA_DIREITA)
                        "Fugir" -> ItemDaLista(it, Interface.ESQUIVA, descricao = "Sai da luta sem a recompensa.")
                        else -> ItemDaLista(it, Interface.CASA, descricao = "O jogo salvou antes da luta.")
                    }
                },
                s, escuro = true,
            )
        }) { i ->
            when (opcoes[i]) {
                "Continuar" -> modo = l
                "Fugir" -> {
                    l.desistiu = true
                    concluir(l)
                }
                else -> modo = titulo()
            }
        }
    }

    /** A pausa fora da luta: continuar ou voltar ao título. */
    private fun pausa(de: Modo): Modo = Menu("pausa", aoVoltar = { modo = de }, montar = { s ->
        TelaLista(
            "Pausa",
            listOf(
                ItemDaLista("Continuar", Interface.SETA_DIREITA),
                ItemDaLista("Sair para o título", Interface.CASA, descricao = "O jogo já está salvo."),
            ),
            s, escuro = true,
        )
    }) { i -> modo = if (i == 0) de else titulo() }

    /** O fim de uma luta: a vitória, a derrota ou a fuga. */
    private fun concluir(l: Luta) {
        val p = partida ?: return
        val h = l.heroi
        p.energia = h.energia
        p.pocoes = h.pocoes
        p.magia = h.magia
        // Fora da história, o herói volta a andar de onde a luta terminou.
        if (!l.historia) guardarPosicao(p, l.encontro.mapa, h.x, h.y)
        when {
            l.batalha.vitoria -> vitoria(l)
            l.desistiu || l.batalha.fugiu -> {
                p.vida = max(1, h.vida)
                salvar()
                irParaOMapa()
                avisar("Você fugiu da luta.")
            }
            else -> derrota(l)
        }
    }

    private fun vitoria(l: Luta) {
        val p = partida!!
        p.vida = max(1, l.heroi.vida)
        val nivelAntes = p.nivel
        var xp = l.batalha.inimigos.sumOf { Progressao.experienciaDoMonstro(nivelAntes, it.nivel) }
        var ouro = l.batalha.ouro
        val m = l.missao
        val tetoAntes = p.teto
        if (m != null) {
            val fator = if (m.marco in p.marcos) Missoes.PARTE_DE_NOVO else 1f
            xp += (m.experiencia(nivelAntes) * fator).roundToInt()
            ouro += (m.ouro * fator).roundToInt()
            p.marcos += m.marco
            // A missão principal é a do chefe da área: vencê-la levanta o teto antes da experiência entrar.
            if (m.principal) p.marcos += m.encontro.regiao.marcoDoChefe
        }
        if (l.historia) xp += (Enredo.passo(p.passo) as? Passo.Luta)?.experiencia ?: 0
        p.ouro += ouro
        val tipo = p.tipo
        val pontos = l.batalha.inimigos.sumOf { Progressao.usoPorMonstro(p.nivel, it.nivel) }
        val noTetoAntes = p.noTeto
        val niveis = p.ganharExperiencia(xp)
        val proficiencias = p.usarArma(tipo, pontos)
        val partes = mutableListOf(if (noTetoAntes) "+$ouro de ouro." else "+$xp XP e +$ouro de ouro.")
        if (niveis.isNotEmpty()) partes += "Nível ${niveis.last()}!"
        if (p.teto > tetoAntes) partes += "O teto de nível subiu para ${p.teto}."
        if (p.noTeto) partes += avisoDoTeto(p)
        if (proficiencias.isNotEmpty()) partes += "${tipo.classe}: proficiência ${proficiencias.last()}."
        if (p.tem(Companheiro.AKARI) && niveis.isEmpty() && p.vida < p.vidaMax) {
            val cura = min(p.vidaMax - p.vida, (p.vidaMax * 0.25f).roundToInt())
            p.vida += cura
            partes += "A Akari cura $cura de vida."
        }
        salvar()
        if (niveis.isNotEmpty()) vibrar(150) else vibrar(40)
        val seguir = { if (l.historia) avancarHistoria() else irParaOMapa() }
        modo = Menu("vitoria", aoVoltar = seguir, montar = { s ->
            TelaLista(
                "Vitória!", listOf(ItemDaLista("Continuar", Interface.SETA_DIREITA)), s,
                texto = partes.joinToString(" "), figura = heroiGrande(), ouro = p.ouro,
            )
        }) { seguir() }
    }

    /** O aviso de quem chegou ao teto de nível: só o chefe da área destrava os próximos níveis. */
    private fun avisoDoTeto(p: Partida): String {
        val e = p.etapa ?: return ""
        return "Nível ${p.teto} é o teto de ${e.nome}: vença ${e.chefe} para subir mais."
    }

    private fun derrota(l: Luta) {
        val p = partida!!
        if (l.historia) {
            // Na história, cair é tentar de novo, sem perder nada.
            p.curar()
            salvar()
            modo = Menu("derrota", aoVoltar = { iniciarPasso() }, montar = { s ->
                TelaLista(
                    "Você caiu", listOf(ItemDaLista("Tentar de novo", Interface.SETA_DIREITA)), s,
                    texto = "Levanta. Quem cai e levanta ainda está no treino.", escuro = true,
                )
            }) { iniciarPasso() }
            return
        }
        val perda = p.ouro / 10
        p.ouro -= perda
        p.curar()
        val mapa = Encontros.mapaDa(p.regiao)
        mapa.ponto("estalagem")?.let { p.posicionar(it.pisoColuna, it.pisoLinha) }
        salvar()
        modo = Menu("derrota", aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Você caiu", listOf(ItemDaLista("Continuar", Interface.SETA_DIREITA)), s,
                texto = "Você acordou na estalagem de ${p.regiao.cidade}" + if (perda > 0) " e perdeu $perda de ouro." else ".",
                escuro = true,
            )
        }) { irParaOMapa() }
    }

    /** Guarda na partida o tile livre mais perto de ([x], [y]), em pixels do [mapa]: é dali que o herói volta a andar. */
    private fun guardarPosicao(p: Partida, mapa: MapaRegiao, x: Float, y: Float) {
        val campo = campoDe(mapa)
        val (c, l) = Caminhos.perto(campo, Campo.tile(x), Campo.tile(y))
        p.posicionar(c, l)
    }

    // ---- O mapa da região: o herói anda livre ---------------------------------------------------

    /** O mapa em que o herói anda, com os moradores e os bandos: fica o mesmo entre uma tela e outra. */
    private var exploracao: Exploracao? = null

    /** Quantas vezes os bandos já se espalharam pelo mapa (cada descanso traz bandos novos). */
    private var vezDosBandos = 0

    /** A luta com um bando, e o bando: vencido, ele sai do mapa. */
    private var lutaDoBando: Pair<Luta, BandoNoMapa>? = null

    /** Quantas vezes o herói já conversou com cada um (as falas mudam a cada conversa). */
    private val conversasCom = mutableMapOf<Personagem, Int>()

    private fun exploracaoDe(p: Partida): Exploracao {
        val mapa = Encontros.mapaDa(p.regiao)
        exploracao?.let { if (it.mapa === mapa) return it }
        val campo = campoDe(mapa)
        val (c, l) = if (p.coluna >= 0 && p.linha >= 0 && campo.dentro(p.coluna, p.linha) && campo.livre(p.coluna, p.linha)) {
            p.coluna to p.linha
        } else {
            Caminhos.perto(campo, mapa.inicio.first, mapa.inicio.second)
        }
        val ex = Exploracao(mapa, campo, c, l)
        ex.espalharBandos(Bandos.da(p.regiao), mapa.niveisDasZonas, vezDosBandos)
        exploracao = ex
        return ex
    }

    /** Espalha bandos novos pelo mapa (depois de um descanso ou de uma derrota). */
    private fun renovarBandos(p: Partida, ex: Exploracao) {
        vezDosBandos++
        ex.espalharBandos(Bandos.da(p.regiao), ex.mapa.niveisDasZonas, vezDosBandos)
    }

    /** A tela do mapa, com o herói onde a partida diz que ele está. */
    private fun explorando(): Modo {
        val p = partida!!
        val ex = exploracaoDe(p)
        // A Akari, quando já anda com o herói, não fica mais passeando pela vila.
        for (m in ex.moradores) m.oculto = m.morador.quem == Personagem.AKARI && Companheiro.AKARI in p.companheiros
        // Depois da luta com um bando: vencido, ele some; se o herói fugiu, ele volta para a toca; se o
        // herói caiu, ele acorda na estalagem e os bandos mudam de lugar.
        lutaDoBando?.let { (l, b) ->
            lutaDoBando = null
            when {
                l.batalha.vitoria -> ex.bandos.remove(b)
                l.desistiu || l.batalha.fugiu -> b.acalmar(10f)
                else -> renovarBandos(p, ex)
            }
        }
        // O herói volta a andar de onde a partida diz (o fim da luta, a estalagem, o jogo salvo).
        val pc = p.coluna
        val pl = p.linha
        if (pc >= 0 && pl >= 0 && ex.campo.dentro(pc, pl) && (pc != ex.heroi.coluna || pl != ex.heroi.linha)) ex.porHeroi(pc, pl)
        // Nenhum bando emenda uma luta na outra: os de perto ficam um pouco distraídos.
        for (b in ex.bandos) if (abs(b.coluna - ex.heroi.coluna) + abs(b.linha - ex.heroi.linha) < DISTRAIDOS) b.distrair(3f)
        return Explorando(ex)
    }

    private fun irParaOMapa() {
        modo = explorando()
    }

    /** Os baús que a partida já abriu (o marco de cada um é o id do ponto). */
    private fun abertos(p: Partida): Set<String> = p.marcos.filter { it.startsWith("bau.") }.toSet()

    // Os desenhos de quem anda no mapa, guardados até o equipamento (ou a aparência) mudar.
    private var andarGuardado: Andar? = null
    private val andarDosMoradores = mutableMapOf<Morador, Andar>()

    private fun andarDoHeroi(): Andar {
        val p = partida ?: return Andar.de(Heroi.andandoNoMapa(Aparencia()))
        conferirDesenhos(p)
        return andarGuardado ?: Andar.de(Heroi.andandoNoMapa(p.aparencia, p.equipamento)).also { andarGuardado = it }
    }

    /** O desenho de um morador; os da família puxam a pele e o cabelo do herói. */
    private fun andarDo(m: MoradorNoMapa): Andar {
        partida?.let { conferirDesenhos(it) }
        return andarDosMoradores.getOrPut(m.morador) {
            val mo = m.morador
            val h = partida?.aparencia
            val a = mo.aparencia
            val aparencia = Aparencia(
                a.nome,
                if (mo.peleDoHeroi && h != null) h.pele else a.pele,
                if (mo.cabeloDoHeroi && h != null) h.cabelo else a.cabelo,
                a.roupa, a.genero, a.penteado,
            )
            val passos = Heroi.andandoNoMapa(aparencia, mo.equipamento)
            if (mo.crianca) Andar.crianca(passos) else Andar.de(passos)
        }
    }

    /** Uma fala no mapa: quem fala (com o retrato, se houver) e o texto, já com o nome do herói. */
    private class FalaNoMapa(val quem: Personagem?, val falante: String, val retrato: Sprite?, val texto: String)

    /**
     * O mapa da região, com o herói andando livre: tocar no chão anda; tocar num morador ou num ponto (a
     * porta da loja, o quadro, um baú) leva até ele e faz o que ele faz. As falas dos moradores e as placas
     * aparecem por cima do mapa, que continua vivo atrás. Um bando que encosta no herói começa uma luta
     * ali mesmo, depois do "!" e do clarão.
     */
    private inner class Explorando(val ex: Exploracao) : Modo("mapa") {
        override val temMundo = true
        private val p = partida!!
        val tela = TelaExploracao(ex, andarDoHeroi(), ::andarDo)

        // A conversa de agora: as falas, a de agora e a página dela, e com quem ou com o quê.
        private var falas: List<FalaNoMapa> = emptyList()
        private var fala = 0
        private var pagina = 0
        private var com: Interesse? = null
        val conversando: Boolean get() = falas.isNotEmpty()

        private var emboscada: BandoNoMapa? = null
        private var tempoDaEmboscada = 0f
        private var dedoNoMapa = -1
        private var andava = ex.heroi.andando
        private var salvoEm = tempo
        private val alertados = mutableSetOf<BandoNoMapa>()

        private fun telaDaFala(): TelaDialogo {
            val f = falas[fala]
            return TelaDialogo(
                ex.mapa, HeroiNoMapa(0, 0), f.falante, f.retrato, f.texto, "", pagina,
                haMaisFalas = fala < falas.lastIndex, semCena = true,
            )
        }

        private fun preparar() {
            tela.ficha = ficha(p)
            tela.abertos = abertos(p)
            tela.emboscada = if (emboscada != null) tempoDaEmboscada else -1f
            tela.conversando = conversando
        }

        override fun desenharMundo(p: Pincel) {
            preparar()
            tela.desenharMundo(p, ap)
        }

        override fun desenhar(p: Pincel) {
            preparar()
            tela.desenhar(p, ap)
            if (conversando) telaDaFala().desenhar(p, ap)
        }

        override fun apertar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float, chave: Any?) {
            // Os botões valem quando o dedo sai (em tocar); o chão, já no toque.
            if (conversando || emboscada != null || chave != null) return
            dedoNoMapa = dedo
            val (c, l) = tela.tileEm(ap, xMundo, yMundo)
            ex.tocar(c, l)
        }

        override fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {
            if (dedo != dedoNoMapa || conversando || emboscada != null) return
            val (c, l) = tela.tileEm(ap, xMundo, yMundo)
            ex.seguirDedo(c, l)
        }

        override fun soltar(dedo: Int) {
            if (dedo == dedoNoMapa) dedoNoMapa = -1
        }

        override fun tocar(chave: Any?) {
            if (emboscada != null) return
            if (conversando) {
                if (chave == Toque.Confirmar || chave is Toque.Opcao) avancar()
                return
            }
            when (chave) {
                Toque.Confirmar -> ex.irAoFoco()
                Toque.Menu -> sair(menu())
                Toque.Mochila -> sair(mochila(voltarPara = { irParaOMapa() }))
                is Toque.Girar -> girar(chave.passos)
                else -> Unit
            }
        }

        override fun girar(passos: Int) {
            if (!conversando && emboscada == null) ex.girar(passos)
        }

        override fun voltar(): Boolean {
            when {
                emboscada != null -> Unit
                conversando -> terminarConversa()
                else -> sair(menu())
            }
            return true
        }

        override fun atualizar(segundos: Float) {
            val b = emboscada
            if (b != null) {
                tempoDaEmboscada += segundos
                ex.atualizar(segundos)
                if (tempoDaEmboscada >= TelaExploracao.DURACAO_DA_EMBOSCADA) lutarCom(b)
                return
            }
            when (val a = ex.atualizar(segundos)) {
                is Acontecimento.Chegou -> chegar(a.interesse)
                is Acontecimento.Emboscada -> emboscar(a.bando)
                null -> Unit
            }
            // O "!" de um bando que acabou de ver o herói vem com uma vibração curta.
            for (bando in ex.bandos) {
                if (bando.alerta >= 0f) {
                    if (alertados.add(bando)) vibrar(25)
                } else {
                    alertados.remove(bando)
                }
            }
            // Quando o herói para, a partida guarda onde (e salva de vez em quando).
            val anda = ex.heroi.andando
            if (andava && !anda) {
                p.posicionar(ex.heroi.coluna, ex.heroi.linha)
                if (tempo - salvoEm >= INTERVALO_DE_SALVAR) {
                    salvar()
                    salvoEm = tempo
                }
            }
            andava = anda
        }

        /** Sai do mapa para outra tela: o herói para no tile em que está, e a partida guarda isso. */
        private fun sair(m: Modo) {
            val h = ex.heroi
            ex.porHeroi(h.coluna, h.linha)
            p.posicionar(h.coluna, h.linha)
            salvar()
            modo = m
        }

        private fun emboscar(b: BandoNoMapa) {
            emboscada = b
            tempoDaEmboscada = 0f
            ex.pausado = true
            vibrar(60)
        }

        /** O clarão acabou: a luta começa ali mesmo, com o herói onde estava e o bando em volta. */
        private fun lutarCom(b: BandoNoMapa) {
            emboscada = null
            ex.pausado = false
            val h = ex.heroi
            p.posicionar(h.coluna, h.linha)
            val e = b.bando.encontro(
                p.regiao, b.andarilho.x / TILE, b.andarilho.y / TILE, h.x / TILE, h.y / TILE, b.nivel,
                semente = vezDosBandos * 101 + ex.bandos.indexOf(b),
            )
            val l = Luta(e, missao = null, historia = false, inicio = h.x to h.y)
            lutaDoBando = l to b
            salvar()
            modo = l
        }

        private fun chegar(i: Interesse) {
            p.posicionar(ex.heroi.coluna, ex.heroi.linha)
            when (i) {
                is Interesse.DeMorador -> {
                    val quem = i.morador.morador.quem
                    conversar(i, Falatorio.falas(quem, p, conversasCom[quem] ?: 0))
                }
                is Interesse.DePonto -> usar(i)
            }
        }

        private fun montar(s: String) = Texto.montar(s, p.aparencia.nome, p.aparencia.genero)

        private fun conversar(i: Interesse, lista: List<Fala>) {
            abrirConversa(i, lista.map { FalaNoMapa(it.quem, montar(it.quem.nome), Retratos.de(it.quem), montar(it.texto)) })
        }

        /** Uma placa, o memorial, um baú: o texto, sem retrato. */
        private fun ler(i: Interesse, titulo: String, texto: String) {
            abrirConversa(i, listOf(FalaNoMapa(null, titulo, null, montar(texto))))
        }

        private fun abrirConversa(i: Interesse, lista: List<FalaNoMapa>) {
            if (lista.isEmpty()) {
                ex.terminarConversa(i)
                return
            }
            falas = lista
            fala = 0
            pagina = 0
            com = i
            ex.pausado = true
            if (i is Interesse.DeMorador) i.morador.parado = true
        }

        private fun avancar() {
            if (pagina < telaDaFala().paginas(ap).lastIndex) {
                pagina++
                return
            }
            if (fala < falas.lastIndex) {
                fala++
                pagina = 0
                return
            }
            terminarConversa()
        }

        private fun terminarConversa() {
            for (q in falas.mapNotNull { it.quem }.toSet()) conversasCom[q] = (conversasCom[q] ?: 0) + 1
            val i = com
            falas = emptyList()
            fala = 0
            pagina = 0
            com = null
            ex.terminarConversa(i)
        }

        private fun usar(i: Interesse.DePonto) {
            val pt = i.ponto
            val chefeVencido = p.regiao.marcoDoChefe in p.marcos
            when (pt.tipo) {
                TipoDePonto.CASA -> {
                    p.curar()
                    renovarBandos(p, ex)
                    salvar()
                    ler(i, pt.nome, "Você cochilou na sua cama, com o cheiro do ensopado da vó. Vida e magia cheias.")
                }
                TipoDePonto.LOJA -> sair(NaLoja(Loja(p.regiao)))
                TipoDePonto.ESTALAGEM -> sair(estalagem())
                TipoDePonto.TEMPLO -> conversar(i, Falatorio.falas(Personagem.AYAME, p, conversasCom[Personagem.AYAME] ?: 0))
                TipoDePonto.TREINO -> sair(Treino())
                TipoDePonto.QUADRO -> sair(quadroDeMissoes())
                TipoDePonto.PLACA, TipoDePonto.MEMORIAL -> ler(i, pt.nome, pt.texto)
                TipoDePonto.BAU -> abrirBau(i)
                TipoDePonto.SAIDA -> ler(
                    i, pt.nome,
                    if (chefeVencido) {
                        "A estrada está livre, mas o Bosque ainda não ficou pronto: ele abre na próxima versão do jogo."
                    } else {
                        "Troncos queimados fecham a estrada. Só passa quem vencer a coisa que se esconde na Toca das Brasas."
                    },
                )
                TipoDePonto.TOCA -> ler(
                    i, pt.nome,
                    if (chefeVencido) {
                        "A toca está fria e vazia. Só ficou o cheiro de feno queimado."
                    } else {
                        "Um bafo quente sai da toca. Lá dentro, alguma coisa grande respira devagar."
                    },
                )
            }
        }

        private fun abrirBau(i: Interesse.DePonto) {
            val id = i.ponto.id
            if (id in p.marcos) {
                ler(i, "Baú", "Vazio. Alguém já passou por aqui antes: você.")
                return
            }
            val (ouro, pocoes) = PREMIOS_DOS_BAUS[id] ?: (30 to 0)
            p.marcos += id
            p.ouro += ouro
            val cabem = (Progressao.POCOES_MAXIMAS - p.pocoes).coerceAtLeast(0)
            val ganhou = min(pocoes, cabem)
            p.pocoes += ganhou
            salvar()
            vibrar(40)
            val partes = mutableListOf("$ouro de ouro")
            if (ganhou > 0) partes += if (ganhou == 1) "uma poção" else "$ganhou poções"
            val sobra = if (pocoes > ganhou) " A mochila não tem lugar para mais poções." else ""
            ler(i, "Baú", "Dentro do baú: ${partes.joinToString(" e ")}.$sobra")
        }

        /** Vai até o ponto [id] e usa (para os testes). */
        fun irAoPonto(id: String) {
            ex.ir(Interesse.DePonto(ex.mapa.ponto(id) ?: error("Sem o ponto $id")))
        }

        /** Vai até o morador e conversa (para os testes). */
        fun falarCom(quem: Personagem) {
            val m = ex.moradores.first { it.morador.quem == quem && !it.oculto }
            ex.ir(Interesse.DeMorador(m))
        }

        val falaAgora: String? get() = falas.getOrNull(fala)?.texto
    }

    // ---- A estalagem e o quadro de missões -------------------------------------------------------

    private fun estalagem(sel: Int = 0): Modo {
        val p = partida!!
        return Menu("estalagem", sel = sel, aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Estalagem",
                listOf(
                    ItemDaLista("Descansar", Interface.CORACAO, "GRÁTIS", "Vida e magia cheias."),
                    ItemDaLista(
                        "Comprar poção", Interface.POCAO, "${Progressao.PRECO_DA_POCAO} OURO",
                        "Cada poção cura ${if (p.tem(Companheiro.BERTA)) 60 else 40}% da vida.",
                        ativo = p.pocoes < Progressao.POCOES_MAXIMAS && p.ouro >= Progressao.PRECO_DA_POCAO,
                    ),
                    ItemDaLista("Voltar", Interface.SETA_DIREITA),
                ),
                s, texto = "Vida ${p.vida}/${p.vidaMax}. Poções: ${p.pocoes} de ${Progressao.POCOES_MAXIMAS}.", ouro = p.ouro,
            )
        }) { i ->
            when (i) {
                0 -> if (p.vida >= p.vidaMax && p.magia >= p.magiaMax) {
                    avisar("Você já está descansad${if (p.aparencia.genero == Genero.HEROINA) "a" else "o"}.")
                } else {
                    p.curar()
                    // Enquanto o herói dorme, os bandos mudam de lugar.
                    exploracao?.let { renovarBandos(p, it) }
                    salvar()
                    avisar("Vida e magia cheias.")
                }
                1 -> {
                    val erro = p.comprarPocao()
                    if (erro != null) {
                        avisar(erro)
                    } else {
                        salvar()
                        avisar("Mais uma poção na mochila.")
                    }
                }
                else -> irParaOMapa()
            }
        }
    }

    private fun quadroDeMissoes(): Modo {
        val p = partida!!
        val missoes = Missoes.da(p.regiao)
        return Menu("missoes", tocarEscolhe = false, aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Quadro de missões",
                missoes.map { m ->
                    val feita = m.marco in p.marcos
                    val fator = if (feita) Missoes.PARTE_DE_NOVO else 1f
                    val xp = if (p.noTeto) "sem XP (teto)" else "${(m.experiencia(p.nivel) * fator).roundToInt()} XP"
                    // O prêmio vem primeiro: no relógio, a descrição comprida pode não caber inteira.
                    val premio = (if (feita) "De novo: " else "Prêmio: ") + "$xp e ${(m.ouro * fator).roundToInt()} de ouro."
                    ItemDaLista(m.nome, Interface.ALERTA, "NV ${m.nivel}" + if (feita) " · FEITA" else "", "$premio ${m.descricao}")
                } + ItemDaLista("Voltar", Interface.SETA_DIREITA, descricao = "Voltar para o mapa."),
                s, botao = if (s < missoes.size) "Aceitar" else "Voltar", ouro = p.ouro,
            )
        }) { i ->
            if (i < missoes.size) modo = Luta(missoes[i].encontro, missoes[i], historia = false) else irParaOMapa()
        }
    }

    // ---- O menu, a mochila e o status ------------------------------------------------------------

    private fun menu(): Modo {
        val p = partida!!
        return Menu("menu", aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Menu",
                listOf(
                    ItemDaLista("Continuar", Interface.SETA_DIREITA),
                    ItemDaLista("Mochila", Interface.POCAO, descricao = "O equipamento e as peças guardadas."),
                    ItemDaLista("Status", Interface.CORACAO, descricao = "Nível, vida, classe e o grupo."),
                    ItemDaLista("Vibração", Interface.ALERTA, if (vibracao) "LIGADA" else "DESLIGADA"),
                    ItemDaLista("Sair para o título", Interface.CASA, descricao = "O jogo já está salvo."),
                ),
                s, figura = heroiGrande(), ouro = p.ouro,
            )
        }) { i ->
            when (i) {
                0 -> irParaOMapa()
                1 -> modo = mochila()
                2 -> modo = status()
                3 -> {
                    vibracao = !vibracao
                    p.vibracao = vibracao
                    salvar()
                    vibrar(40)
                }
                else -> modo = titulo()
            }
        }
    }

    private fun iconeDo(e: Espaco, item: Item?): Sprite = when (e) {
        Espaco.ARMA -> (item as? ItemDeArma)?.let { IconesDasHabilidades.daArma(it.arma.tipo) } ?: Interface.LANCA
        Espaco.CABECA -> Interface.CABECA
        Espaco.PEITO -> Interface.ARMADURA
        Espaco.PES -> Interface.PES
        Espaco.CAPA -> Interface.CAPA
    }

    /** A mochila; [voltarPara] é para onde o voltar leva (o menu, ou o mapa, quando ela abre de lá). */
    private fun mochila(sel: Int = 0, voltarPara: () -> Unit = { modo = menu() }): Modo {
        val p = partida!!
        return Menu("mochila", sel = sel, tocarEscolhe = false, aoVoltar = voltarPara, montar = { s ->
            val vestidos = Espaco.entries.map { e ->
                val item = p.equipadoNo(e)
                val nome = item?.nome ?: if (e == Espaco.ARMA) Arma.FORCADO.nome else "${e.nome}: nada"
                ItemDaLista(
                    nome, iconeDo(e, item), item?.tier?.nome ?: "",
                    when {
                        e == Espaco.ARMA -> "Na mão. A arma define a classe: ${p.classe}."
                        item != null -> "Vestido. Toque para guardar na mochila."
                        else -> "Nada vestido aqui."
                    },
                )
            }
            val guardados = p.mochila.map { item ->
                ItemDaLista(
                    item.nome, iconeDo(item.espaco, item), item.tier.nome,
                    p.impedimento(item) ?: "Na mochila. Toque para usar.", ativo = p.impedimento(item) == null,
                )
            }
            TelaLista(
                "Mochila", vestidos + guardados + ItemDaLista("Voltar", Interface.SETA_DIREITA), s,
                texto = "Poções: ${p.pocoes} de ${Progressao.POCOES_MAXIMAS}.", botao = "Usar", ouro = p.ouro,
            )
        }) { i ->
            val nVestidos = Espaco.entries.size
            when {
                i < nVestidos -> {
                    val e = Espaco.entries[i]
                    when {
                        e == Espaco.ARMA -> avisar("A arma não sai da mão: troque por outra.")
                        p.equipadoNo(e) == null -> avisar("Nada vestido aqui.")
                        else -> {
                            p.tirar(e)
                            salvar()
                        }
                    }
                }
                i < nVestidos + p.mochila.size -> {
                    val item = p.mochila[i - nVestidos]
                    val erro = p.impedimento(item)
                    if (erro != null) {
                        avisar(erro)
                    } else {
                        p.equipar(item)
                        salvar()
                        avisar("Agora com ${item.nome}.")
                    }
                }
                else -> voltarPara()
            }
        }
    }

    private fun status(): Modo {
        val p = partida!!
        return Menu("status", aoVoltar = { modo = menu() }, montar = { s ->
            val grupo = if (p.companheiros.isEmpty()) "Ninguém ainda" else p.companheiros.joinToString { it.personagem.nome }
            TelaLista(
                p.aparencia.nome,
                listOf(
                    ItemDaLista(
                        "Nível", Interface.ALERTA, "${p.nivel}",
                        "Experiência: ${p.experiencia} de ${p.experienciaProxima}. " +
                            if (p.noTeto) avisoDoTeto(p) else "Teto agora: nível ${p.teto}.",
                    ),
                    ItemDaLista("Vida", Interface.CORACAO, "${p.vida}/${p.vidaMax}", "Magia: ${p.magia} de ${p.magiaMax}."),
                    ItemDaLista(
                        nomeDaClasse(p), IconesDasHabilidades.daArma(p.tipo), "PROF. ${p.proficiencia()}",
                        "Uso: ${p.uso()} de ${Progressao.usoPara(p.proficiencia())} para a próxima proficiência.",
                    ),
                    ItemDaLista("Grupo", Interface.CASA, "${p.companheiros.size}", grupo + "."),
                    ItemDaLista("Voltar", Interface.SETA_DIREITA),
                ),
                s, figura = heroiGrande(), ouro = p.ouro,
            )
        }) { i -> if (i == 4) modo = menu() }
    }

    // ---- A loja ---------------------------------------------------------------------------------

    private inner class NaLoja(val loja: Loja) : Modo("loja") {
        private val p = partida!!
        private var secao = SecaoDaLoja.ARMAS
        private var grupo = p.tipo.ordinal
        private var sel = 0
        private var detalhes = false
        private var ult = false
        private var guardada: TelaLoja? = null

        private fun tela() = guardada ?: TelaLoja(
            loja, p.aparencia, p.equipamento, p.nivel, p.ouro, secao, grupo, sel, detalhes, ult,
        ).also { guardada = it }

        private fun grupos() =
            if (secao == SecaoDaLoja.ARMAS) TipoDeArma.entries.size else Conjunto.entries.count { it.linha == secao.linha }

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun tocar(chave: Any?) {
            when (chave) {
                is Toque.Aba -> {
                    secao = SecaoDaLoja.entries[chave.indice]
                    grupo = if (secao == SecaoDaLoja.ARMAS) p.tipo.ordinal else 0
                    sel = 0
                    detalhes = false
                    ult = false
                }
                is Toque.Girar -> if (chave.grupo == 1) {
                    grupo = (grupo + chave.passos).mod(grupos())
                    sel = 0
                } else {
                    girar(chave.passos)
                    return
                }
                is Toque.Opcao -> sel = chave.indice
                Toque.Detalhes -> if (ap.redondo) {
                    when {
                        !detalhes -> {
                            detalhes = true
                            ult = false
                        }
                        tela().item is ItemDeArma && !ult -> ult = true
                        else -> {
                            detalhes = false
                            ult = false
                        }
                    }
                } else {
                    ult = !ult
                }
                Toque.Confirmar -> comprar()
                else -> return
            }
            guardada = null
        }

        override fun girar(passos: Int) {
            val n = tela().itens.size
            sel += passos
            if (sel >= n) {
                grupo = (grupo + 1).mod(grupos())
                sel = 0
            } else if (sel < 0) {
                grupo = (grupo - 1).mod(grupos())
                sel = n - 1
            }
            detalhes = false
            ult = false
            guardada = null
        }

        private fun comprar() {
            val item = tela().item
            when {
                p.usa(item) -> avisar("Você já usa esta peça.")
                p.possui(item) -> {
                    val erro = p.impedimento(item)
                    if (erro != null) {
                        avisar(erro)
                    } else {
                        p.equipar(item)
                        salvar()
                        avisar("Tirou da mochila e vestiu.")
                    }
                }
                else -> {
                    val erro = p.comprar(item)
                    if (erro != null) {
                        avisar(erro)
                        vibrar(20)
                    } else {
                        salvar()
                        vibrar(40)
                        avisar("Comprou: ${item.nome}.")
                    }
                }
            }
        }

        override fun voltar(): Boolean {
            if (detalhes || ult) {
                detalhes = false
                ult = false
                guardada = null
            } else {
                irParaOMapa()
            }
            return true
        }
    }

    // ---- O campo de treino: a montagem da luta --------------------------------------------------

    private inner class Treino : Modo("treino") {
        private val p = partida!!
        private var espaco = EspacoDaMontagem.SIMPLES
        private var sel = emUso()
        private var detalhes = false
        private var guardada: TelaHabilidades? = null

        private fun tela() = guardada ?: TelaHabilidades(
            p.aparencia, p.equipamento, p.proficiencia(), p.montagem(), espaco, sel, detalhes,
        ).also { guardada = it }

        private fun emUso(): Int {
            val m = p.montagem()
            return when (espaco) {
                EspacoDaMontagem.SIMPLES -> Habilidades.simples(p.tipo).indexOf(m.simples)
                EspacoDaMontagem.FORTE -> Habilidades.fortes(p.tipo).indexOf(m.forte)
                else -> 0
            }.coerceAtLeast(0)
        }

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun tocar(chave: Any?) {
            when (chave) {
                is Toque.Aba -> {
                    espaco = EspacoDaMontagem.entries[chave.indice]
                    sel = emUso()
                    detalhes = false
                }
                is Toque.Opcao -> if (ap.redondo && chave.indice == sel) detalhes = !detalhes else sel = chave.indice
                is Toque.Girar -> {
                    girar(chave.passos)
                    return
                }
                Toque.Detalhes -> detalhes = !detalhes
                Toque.Confirmar -> usar()
                else -> return
            }
            guardada = null
        }

        override fun girar(passos: Int) {
            val n = tela().opcoes.size
            if (n > 0) sel = (sel + passos).mod(n)
            guardada = null
        }

        private fun usar() {
            val t = p.tipo
            val m = p.montagem()
            val prof = p.proficiencia()
            val h = when (espaco) {
                EspacoDaMontagem.SIMPLES -> Habilidades.simples(t).getOrNull(sel)
                EspacoDaMontagem.FORTE -> Habilidades.fortes(t).getOrNull(sel)
                EspacoDaMontagem.ULT -> {
                    avisar("A ult vem da arma: troque a arma para trocar.")
                    return
                }
                EspacoDaMontagem.PEITO -> {
                    avisar("A ativa vem da peça de peito.")
                    return
                }
            } ?: return
            when {
                h.proficiencia > prof -> avisar("Libera na proficiência ${h.proficiencia}.")
                h == m.simples || h == m.forte -> avisar("Já está na luta.")
                else -> {
                    val nova = if (espaco == EspacoDaMontagem.SIMPLES) Montagem(h, m.forte) else Montagem(m.simples, h)
                    p.montar(t, nova)
                    salvar()
                    avisar("${h.nome} vai para a luta.")
                }
            }
        }

        override fun voltar(): Boolean {
            if (detalhes) {
                detalhes = false
                guardada = null
            } else {
                irParaOMapa()
            }
            return true
        }
    }

    // ---- Para os testes e as ferramentas ----------------------------------------------------------

    /** A luta de agora, se houver (os testes jogam com ela). */
    internal val lutaAtual: Batalha? get() = (modo as? Luta)?.batalha

    /**
     * Um jogador automático para as lutas: quando existe, ele joga no lugar dos toques. Os testes jogam o
     * prólogo inteiro com ele e os prints chegam à vitória com ele; um dia pode virar o botão AUTO.
     */
    var autoLuta: ((Batalha) -> Comando)? = null

    /** Os textos das opções da lista de agora (vazio fora das listas). */
    val opcoes: List<String> get() = (modo as? Menu)?.tela()?.itens?.map { it.texto } ?: emptyList()

    /** A opção marcada na lista de agora; -1 nas outras telas. */
    val marcada: Int get() = when (val m = modo) {
        is Menu -> m.sel
        else -> -1
    }

    /** O mapa em que o herói anda, se a tela de agora for a do mapa. */
    val exploracaoAgora: Exploracao? get() = (modo as? Explorando)?.ex

    /** No mapa: anda até o ponto [id] e usa (como tocar nele). */
    fun irAoPonto(id: String) = (modo as? Explorando)?.irAoPonto(id) ?: error("Fora do mapa: ${modo.nome}")

    /** No mapa: anda até o morador e conversa (como tocar nele). */
    fun falarCom(quem: Personagem) = (modo as? Explorando)?.falarCom(quem) ?: error("Fora do mapa: ${modo.nome}")

    /** No mapa, falando com alguém ou lendo uma placa: o texto da fala de agora. */
    val falaNoMapa: String? get() = (modo as? Explorando)?.falaAgora

    /** O ponto da tela, em pixels reais, sobre o meio do tile ([c], [l]) do mapa; null fora do mapa. */
    fun pixelDoTile(c: Int, l: Int): Pair<Float, Float>? {
        val m = modo as? Explorando ?: return null
        val (xm, ym) = m.tela.noMundo(ap, c, l)
        val e = ap.escalaDoMundo
        return (xm + 0.5f) * e to (ym + 0.5f) * e
    }

    /** O texto da lista de agora (o resultado da luta, o aviso da estrada). */
    internal val textoDoMenu: String get() = (modo as? Menu)?.tela()?.texto ?: ""

    /** O aviso que está no pé da tela, se houver. */
    internal val avisoAgora: String? get() = aviso

    /** Na conversa: a cena, a fala de agora e se ela está esperando a escolha. */
    internal val cenaAgora: String? get() = (modo as? Conversa)?.cenaAtual
    internal val falaAgora: Fala? get() = (modo as? Conversa)?.falaAtual
    internal val esperandoEscolha: Boolean get() = (modo as? Conversa)?.naPergunta() == true

    companion object {
        /** O nome do jogo, por enquanto a sugestão do plano. */
        const val TITULO_DO_JOGO = "Crônica dos Selos"

        /** Pixels lógicos que o dedo anda antes de o toque virar arrasto. */
        const val ARRASTO = 6

        /** O identificador do dedo de [tocar]. */
        const val TOQUE = 1000

        /** Quanto tempo o aviso fica na tela. */
        const val DURACAO_DO_AVISO = 2f

        /** Segundos entre um salvamento e outro, enquanto o herói anda pelo mapa. */
        const val INTERVALO_DE_SALVAR = 8f

        /** Ao voltar de uma luta, os bandos a menos de tantos tiles ficam um pouco distraídos. */
        const val DISTRAIDOS = 8

        /** O ouro e as poções de cada baú do mapa (pelo id do ponto). */
        val PREMIOS_DOS_BAUS: Map<String, Pair<Int, Int>> = mapOf(
            "bau.celeiro" to (40 to 1),
            "bau.pomar" to (60 to 0),
            "bau.lagoa" to (25 to 2),
            "bau.cemiterio" to (120 to 0),
            "bau.pedreira" to (200 to 1),
        )

        /** Segundos de moedas voando, depois da vitória, antes da janela; e o mesmo na derrota. */
        const val ESPERA_DA_VITORIA = 1.6f
        const val ESPERA_DA_DERROTA = 1.2f

        private val HEROI_DO_TITULO: Sprite by lazy { Heroi.grande(Aparencia()) }
    }
}

/** Os caminhos no mapa da região, tile a tile. */
internal object Caminhos {
    private val VIZINHOS = listOf(0 to 1, 0 to -1, -1 to 0, 1 to 0)

    /** O tile livre mais perto de ([c], [l]) (ele mesmo, se estiver livre). */
    fun perto(campo: Campo, c: Int, l: Int): Pair<Int, Int> {
        val inicio = c.coerceIn(0, campo.colunas - 1) to l.coerceIn(0, campo.linhas - 1)
        val vistos = HashSet<Pair<Int, Int>>()
        val fila = ArrayDeque(listOf(inicio))
        while (fila.isNotEmpty()) {
            val t = fila.removeFirst()
            if (!vistos.add(t)) continue
            if (campo.livre(t.first, t.second)) return t
            for ((dc, dl) in VIZINHOS) {
                val v = t.first + dc to t.second + dl
                if (campo.dentro(v.first, v.second) && v !in vistos) fila += v
            }
        }
        return inicio
    }

    /** Os tiles do caminho mais curto de [de] até [para], sem o primeiro; vazio se não há caminho. */
    fun entre(campo: Campo, de: Pair<Int, Int>, para: Pair<Int, Int>): List<Pair<Int, Int>> {
        if (de == para) return emptyList()
        val veioDe = HashMap<Pair<Int, Int>, Pair<Int, Int>>()
        val fila = ArrayDeque(listOf(de))
        veioDe[de] = de
        while (fila.isNotEmpty()) {
            val t = fila.removeFirst()
            if (t == para) break
            for ((dc, dl) in VIZINHOS) {
                val v = t.first + dc to t.second + dl
                if (v in veioDe || !campo.livre(v.first, v.second)) continue
                veioDe[v] = t
                fila += v
            }
        }
        if (para !in veioDe) return emptyList()
        val caminho = mutableListOf<Pair<Int, Int>>()
        var t = para
        while (t != de) {
            caminho += t
            t = veioDe.getValue(t)
        }
        return caminho.reversed()
    }
}

/** O resumo de cada classe, como no plano. */
object Classes {
    fun resumo(t: TipoDeArma): String = when (t) {
        TipoDeArma.ESPADA -> "Equilibrado, rápido e mestre do contra-ataque."
        TipoDeArma.LANCA -> "Alcance longo e golpes que furam defesas."
        TipoDeArma.MACHADO -> "Dano bruto, e fica mais perigoso quando está ferido."
        TipoDeArma.MARTELO -> "O tanque: aguenta tudo e devolve."
        TipoDeArma.ARCO -> "Críticos fortes e dano a distância."
        TipoDeArma.BESTA -> "Marca a presa, arma armadilhas e acha mais tesouros."
        TipoDeArma.ADAGAS -> "Rápido, venenoso e letal no primeiro golpe."
        TipoDeArma.CAJADO -> "Fogo, gelo e raio, com dano em área."
        TipoDeArma.CETRO -> "Cura, protege e pune os demônios com a Luz."
        TipoDeArma.GRIMORIO -> "Maldições, dreno de vida e dano ao longo do tempo."
    }
}
