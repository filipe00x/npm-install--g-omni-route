package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Expressao
import io.github.filipe00x.rpg.arte.Figurino
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Estado
import io.github.filipe00x.rpg.combate.FormaDaUlt
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.LutasDeChefe
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.combate.Paridade
import io.github.filipe00x.rpg.combate.Ritmo
import io.github.filipe00x.rpg.combate.anguloNoChao
import io.github.filipe00x.rpg.combate.distanciaNoChao
import io.github.filipe00x.rpg.gfx.Alvo
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Cena
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Posto
import io.github.filipe00x.rpg.historia.Texto
import io.github.filipe00x.rpg.itens.Efeitos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Item
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Morador
import io.github.filipe00x.rpg.mundo.Ponto
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TipoDePonto
import io.github.filipe00x.rpg.telas.Achado
import io.github.filipe00x.rpg.telas.AlvoDaMissao
import io.github.filipe00x.rpg.telas.Andar
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.BotaoDaLuta
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.Carimbo
import io.github.filipe00x.rpg.telas.CenaDeMenu
import io.github.filipe00x.rpg.telas.CenaViva
import io.github.filipe00x.rpg.telas.Chegada
import io.github.filipe00x.rpg.telas.Cinema
import io.github.filipe00x.rpg.telas.Comitiva
import io.github.filipe00x.rpg.telas.CoresDoLugar
import io.github.filipe00x.rpg.telas.Despertar
import io.github.filipe00x.rpg.telas.EspacoDaMontagem
import io.github.filipe00x.rpg.telas.Ficha
import io.github.filipe00x.rpg.telas.Fogo
import io.github.filipe00x.rpg.telas.HabilidadeNoBotao
import io.github.filipe00x.rpg.telas.HeroiNoMapa
import io.github.filipe00x.rpg.telas.IconesDasHabilidades
import io.github.filipe00x.rpg.telas.ItemDaLista
import io.github.filipe00x.rpg.telas.Lendas
import io.github.filipe00x.rpg.telas.Luz
import io.github.filipe00x.rpg.telas.Marcacoes
import io.github.filipe00x.rpg.telas.NivelNaTela
import io.github.filipe00x.rpg.telas.Palco
import io.github.filipe00x.rpg.telas.Passagem
import io.github.filipe00x.rpg.telas.Resultado
import io.github.filipe00x.rpg.telas.RitmoDaFala
import io.github.filipe00x.rpg.telas.SecaoDaLoja
import io.github.filipe00x.rpg.telas.Seguidor
import io.github.filipe00x.rpg.telas.TelaCriacao
import io.github.filipe00x.rpg.telas.TelaDaDerrota
import io.github.filipe00x.rpg.telas.TelaDaVitoria
import io.github.filipe00x.rpg.telas.TelaDialogo
import io.github.filipe00x.rpg.telas.TelaDoChefe
import io.github.filipe00x.rpg.telas.TelaDoDespertar
import io.github.filipe00x.rpg.telas.TelaDoTitulo
import io.github.filipe00x.rpg.telas.TelaExploracao
import io.github.filipe00x.rpg.telas.TelaHabilidades
import io.github.filipe00x.rpg.telas.TelaLista
import io.github.filipe00x.rpg.telas.TelaLoja
import io.github.filipe00x.rpg.telas.TelaLuta
import io.github.filipe00x.rpg.telas.TipoDePassagem
import io.github.filipe00x.rpg.telas.Tocaia
import io.github.filipe00x.rpg.telas.Toque
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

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
 * Um quadro pronto para a tela. Nos menus, só a [tela] (opaca), em [Aparelho.largura]×[Aparelho.altura],
 * ampliada [Aparelho.escala] vezes a partir de ([Aparelho.sobraX], [Aparelho.sobraY]). No mapa e na luta, também o
 * [mundo], ampliado [escalaDoMundo] vezes a partir do canto, com a tela transparente por cima. A escala do mundo
 * muda de uma tela para a outra: na luta do celular, a câmera chega mais perto. Entre o mundo e a tela vai a [luz],
 * ampliada macia: [CamadaDeLuz.vezes] multiplica as cores do mundo, e [CamadaDeLuz.mais] soma.
 */
class Quadro(val mundo: Imagem?, val tela: Imagem, val escalaDoMundo: Int, val luz: CamadaDeLuz? = null) {
    /** A cor do pixel ([x], [y]) da tela de verdade, com as camadas juntas, como o aparelho a mostra. */
    fun cor(ap: Aparelho, x: Int, y: Int): Int {
        val ix = (x - ap.sobraX).floorDiv(ap.escala)
        val iy = (y - ap.sobraY).floorDiv(ap.escala)
        val u = if (ix in 0 until ap.largura && iy in 0 until ap.altura) tela[ix, iy] else 0
        val mundo = mundo ?: return u or OPACO
        if (Cor.alfa(u) == 255) return u
        val m = mundo[min(x / escalaDoMundo, mundo.largura - 1), min(y / escalaDoMundo, mundo.altura - 1)] or OPACO
        val c = luz?.iluminar(m, (x + 0.5f) / escalaDoMundo, (y + 0.5f) / escalaDoMundo) ?: m
        return if (Cor.alfa(u) == 0) c else Cor.sobre(c, u)
    }

    private companion object {
        const val OPACO = 0xFF shl 24
    }
}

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

    /** A camada do mundo, uma por escala (a do mapa e, no celular, a da luta), e a do último quadro. */
    private val mundos = mutableMapOf<Int, Imagem>()
    private var escalaDoMundo = ap.escalaDoMundo
    private val mundo: Imagem get() = mundos.getOrPut(escalaDoMundo) { Imagem(ap.larguraEm(escalaDoMundo), ap.alturaEm(escalaDoMundo)) }

    /** Segundos de jogo desde o começo (anima as falas embaralhadas e dá a semente das lutas). */
    var tempo = 0f
        private set

    private var aviso: String? = null
    private var avisoFalta = 0f
    private var avisoTotal = 0f

    /** Segundos até o [aviso] aparecer: na entrada de uma caverna, ele espera a tela abrir. */
    private var avisoEspera = 0f

    /** O carimbo da missão que o [aviso] anuncia, no lugar da caixa de texto. */
    private var carimbo: Carimbo? = null

    /** A tela de antes, indo embora por cima da de agora. */
    private var passagem: Passagem? = null

    /** O último mapa que mostrou o nome grande dele: voltar de uma luta não anuncia o lugar de novo. */
    private var ultimoAnuncio: String? = null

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
        // Quem toca não espera a passagem de tela.
        passagem?.soltar()
        val x = xNaTela(xPx)
        val y = yNaTela(yPx)
        val chave = Alvo.em(alvos, x, y)?.chave
        val m = modo
        dedos[dedo] = Dedo(m, x, y, chave)
        m.apertar(dedo, x, y, xPx / m.escalaDoMundo, yPx / m.escalaDoMundo, chave)
    }

    fun arrastar(dedo: Int, xPx: Float, yPx: Float) {
        val d = dedos[dedo] ?: return
        val x = xNaTela(xPx)
        val y = yNaTela(yPx)
        if (abs(x - d.x0) > ARRASTO || abs(y - d.y0) > ARRASTO) d.arrastou = true
        val m = modo
        if (d.modo === m) m.arrastar(dedo, x, y, xPx / m.escalaDoMundo, yPx / m.escalaDoMundo)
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
        passagem?.soltar()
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
        if (avisoEspera > 0f) {
            avisoEspera -= dt
        } else if (aviso != null) {
            avisoFalta -= dt
            if (avisoFalta <= 0f) {
                aviso = null
                carimbo = null
            }
        }
        passagem?.let {
            it.andar(dt)
            if (it.acabou) passagem = null
        }
        // Coberta pela tela de antes, a nova espera.
        if (passagem?.segurando != true) modo.atualizar(dt)
    }

    /**
     * Troca a tela pela [nova] com uma passagem do [tipo]: o último quadro da de antes vai embora por cima dela. O
     * [titulo] e o [detalhe] são o nome da luta que começa.
     */
    private fun passar(tipo: TipoDePassagem, nova: Modo, titulo: String = "", detalhe: String = "", cores: IntArray? = null) {
        passagem = Passagem(tipo, foto(), cores ?: partida?.let { CoresDoLugar.de(it.regiao) } ?: CoresDoLugar.de(Regiao.VALE_DO_TRIGO), titulo, detalhe)
        modo = nova
    }

    /** O último quadro desenhado, com a interface por cima do mundo, nos pixels da interface. */
    private fun foto(): Imagem {
        val img = Imagem(ap.largura, ap.altura)
        val q = ultimoQuadro ?: return img
        for (y in 0 until img.altura) for (x in 0 until img.largura) {
            img[x, y] = q.cor(ap, ap.sobraX + x * ap.escala + ap.escala / 2, ap.sobraY + y * ap.escala + ap.escala / 2)
        }
        return img
    }

    /** O último quadro desenhado (as imagens dele são as que o próximo vai usar). */
    private var ultimoQuadro: Quadro? = null

    /** A luz de cada escala do mundo, do tamanho da imagem dele. */
    private val luzes = mutableMapOf<Int, CamadaDeLuz>()

    /** Desenha a tela de agora. As imagens são reaproveitadas de um quadro para o outro. */
    fun quadro(): Quadro {
        val m = modo
        val lista = mutableListOf<Alvo>()
        val temMundo = m.temMundo
        var imagemDoMundo: Imagem? = null
        var luz: CamadaDeLuz? = null
        if (temMundo) {
            escalaDoMundo = m.escalaDoMundo
            val mundo = mundo
            luz = luzes.getOrPut(escalaDoMundo) { CamadaDeLuz(mundo.largura, mundo.altura) }
            luz.comecar(0, 0)
            mundo.preencher(Paleta.PRETO)
            m.desenharMundo(Pincel(mundo).also { it.luz = luz })
            imagemDoMundo = mundo
            tela.preencher(0)
        } else {
            tela.preencher(Paleta.PRETO)
        }
        val p = Pincel(tela, camada = temMundo)
        p.alvos = lista
        // Com os pixels do mesmo tamanho, o que brilha por cima do mundo também o ilumina.
        if (escalaDoMundo == ap.escala) p.luz = luz
        m.desenhar(p)
        p.luz = null
        luz?.fechar()
        desenharAviso(p)
        passagem?.let {
            p.alvos = null
            it.desenhar(p)
        }
        alvos = lista
        alvosDe = m
        return Quadro(imagemDoMundo, tela, escalaDoMundo, luz).also { ultimoQuadro = it }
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

    /** Mostra o [texto] por um tempo (o bastante para ler), depois de [espera] segundos; o [comCarimbo] toma o lugar dele. */
    private fun avisar(texto: String, comCarimbo: Carimbo? = null, espera: Float = 0f) {
        aviso = texto
        carimbo = comCarimbo
        avisoEspera = espera
        avisoTotal = if (comCarimbo != null) Carimbo.DURACAO else max(DURACAO_DO_AVISO, 0.8f + texto.length * 0.055f)
        avisoFalta = avisoTotal
    }

    /** Se há um aviso na tela agora, por cima da etiqueta do que está perto. */
    private val avisando: Boolean get() = aviso != null && avisoEspera <= 0f

    private fun desenharAviso(p: Pincel) {
        val t = aviso ?: return
        if (!avisando) return
        val desde = avisoTotal - avisoFalta
        carimbo?.let {
            it.desenhar(p, ap, desde)
            return
        }
        val f = Fontes.normal
        // Duas linhas numa caixa larga; se não couber, três numa mais alta.
        var y = if (ap.redondo) ap.altura * 64 / 100 else ap.altura - ap.margemBase - 84
        var maxima = if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(y, y + 24) - 10 else ap.largura - 16
        var linhas = f.quebrar(t, maxima - 12)
        if (linhas.size > 2) {
            y -= if (ap.redondo) ap.altura * 5 / 100 else 10
            if (ap.redondo) maxima = 2 * ap.meiaLarguraNaFaixa(y, y + 34) - 10
            linhas = f.quebrar(t, maxima - 12).take(3)
        }
        val largura = min(maxima, linhas.maxOf { f.largura(it) } + 14)
        val altura = linhas.size * 10 + 6
        // A caixa se abre do meio, passa um pouco do tamanho e assenta.
        val abre = min(Cinema.mola(Cinema.fase(desde, 0f, 0.22f)), Cinema.fase(avisoFalta, 0f, 0.12f))
        val agora = (largura * abre).toInt()
        if (agora < 8) return
        Interface.janela(p, ap.centroX - agora / 2, y, agora, altura, destaque = true)
        if (abre < 0.98f) return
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
            andarDosCompanheiros.clear()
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

    /** O rosto de [quem] na fala: pisca e, enquanto as letras saem ([falando]), mexe a boca. O herói tem o rosto que o jogador fez. */
    private fun retratoDe(quem: Personagem?, falando: Boolean, onde: MapaRegiao, emChamas: Boolean = false): Sprite? {
        if (quem == null) return null
        val p = partida
        val expressao = Expressao.em(tempo, falando)
        if (quem == Personagem.HEROI) return p?.let { Retratos.doHeroi(it.aparencia, it.equipamento, onde, emChamas, expressao) }
        return Retratos.de(quem, expressao, p?.aparencia)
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
            modo = titulo(abertura = false)
            return
        }
        val passo = Enredo.passo(p.passo)
        if (passo is Passo.Livre && Enredo.continua(p.passo, p.marcos)) {
            avancarHistoria()
            return
        }
        // Do título e da criação, o eclipse abre o jogo; no meio da história, cada tela tem a sua passagem.
        val doTitulo = modo.nome == "titulo" || modo.nome == "criacao"
        if (doTitulo) ultimoAnuncio = null
        when (passo) {
            is Passo.Conversa -> passar(
                when {
                    doTitulo -> TipoDePassagem.ECLIPSE
                    passo.id in CENAS_EM_CHAMAS -> TipoDePassagem.BRASA
                    else -> TipoDePassagem.POEIRA
                },
                Conversa(passo),
            )
            is Passo.Luta -> {
                val chefe = passo.chefe
                if (chefe != null) passar(TipoDePassagem.ESTILHACO, Apresentacao(passo, chefe), cores = CORES_DO_CHEFE)
                else passarParaALuta(Luta(passo.encontro, missao = null, historia = true))
            }
            is Passo.Classe -> passar(TipoDePassagem.POEIRA, EscolhaDaClasse(p))
            is Passo.Livre -> passar(if (doTitulo) TipoDePassagem.ECLIPSE else TipoDePassagem.POEIRA, explorando())
        }
    }

    /** O golpe que corta a tela e mostra o nome da luta, com quantos monstros esperam e o nível deles. */
    private fun passarParaALuta(l: Luta, nome: String = l.encontro.nome) {
        val monstros = l.batalha.inimigos
        val nivel = monstros.maxOfOrNull { it.nivel } ?: 1
        val quantos = if (monstros.size == 1) "" else " · ${monstros.size} monstros"
        val perigo = NivelNaTela.de(nivel, l.heroi.nivel).let { it.caveira || it.nivel == Paleta.VIDA_INIMIGO }
        passar(TipoDePassagem.CORTE, l, nome, "Nível $nivel$quantos", if (perigo) CORES_DO_CHEFE else null)
    }

    /** O chefe da região: a tela se parte, e o nome dele bate no meio dela antes de a luta começar. */
    private fun passarParaOChefe(l: Luta) {
        val r = l.encontro.regiao
        val (nome, titulo) = r.nomeDoChefe
        val nivel = l.batalha.inimigos.maxOfOrNull { it.nivel } ?: r.teto
        vibrar(120)
        passar(TipoDePassagem.ESTILHACO, l, nome, if (titulo.isEmpty()) "Chefe da região · nível $nivel" else "$titulo · nível $nivel", CORES_DO_CHEFE)
    }

    private fun avancarHistoria() {
        val p = partida ?: return
        p.marcos += Enredo.passo(p.passo).marco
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

        /** Quantas vezes a camada do mundo desta tela é ampliada. */
        open val escalaDoMundo: Int get() = ap.escalaDoMundo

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
        /** A cena que desenha o menu, quando ele é um momento do jogo (o título, a vitória, a derrota). */
        montarCena: (() -> CenaDeMenu)? = null,
        private val montar: (Int) -> TelaLista,
        private val escolher: (Int) -> Unit,
    ) : Modo(nome) {
        private var guardada: TelaLista? = null
        private var selDaGuardada = -1

        /** Montada só na hora de desenhar: o título nasce antes do resto do jogo. */
        private val cena: CenaDeMenu? by lazy { montarCena?.invoke() }

        /** Segundos desde que a cena começou. */
        private var desde = 0f

        /** Vai direto para a hora em que as opções aparecem. Devolve false se elas já estavam na tela. */
        fun pularCena(): Boolean {
            val c = cena ?: return false
            if (desde >= c.pronta) return false
            desde = c.pronta
            return true
        }

        override fun atualizar(segundos: Float) {
            desde += segundos
        }

        fun tela(): TelaLista {
            val g = guardada
            if (g != null && selDaGuardada == sel) return g
            return montar(sel).also {
                guardada = it
                selDaGuardada = sel
            }
        }

        override fun desenhar(p: Pincel) {
            val c = cena
            if (c != null) c.desenhar(p, tela(), desde) else tela().desenhar(p, ap)
        }

        override fun tocar(chave: Any?) {
            // No meio da cena, um toque em qualquer lugar só mostra logo as opções; depois, um toque fora delas termina
            // o que ainda se mexe.
            if (pularCena()) return
            if (chave == null) cena?.let { desde = max(desde, it.fim) }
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
            pularCena()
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

    /** O título. A cena da abertura só passa quando o jogo abre: quem volta do menu já encontra as opções. */
    private fun titulo(abertura: Boolean = true): Modo {
        val salva = partida
        val opcoes = buildList {
            if (salva != null) add("Continuar")
            add("Novo jogo")
            add("Opções")
        }
        val cena = { TelaDoTitulo(ap, heroiGrande(), salva?.let { selosQuebrados(it) } ?: 0) }
        val menu = Menu("titulo", podeFechar = true, montarCena = cena, montar = { s ->
            TelaLista(
                TITULO_DO_JOGO,
                opcoes.map { o ->
                    when (o) {
                        "Continuar" -> ItemDaLista(o, Interface.SETA_DIREITA, "NV ${salva!!.nivel}", if (ap.redondo) ondeEsta(salva) else "${salva.aparencia.nome}, ${ondeEsta(salva)}.")
                        "Novo jogo" -> ItemDaLista(o, Interface.CASA, descricao = if (ap.redondo) "Do começo" else "Desde o começo, em Vila Aurora.")
                        else -> ItemDaLista(
                            o, Interface.ALERTA, if (vibracao) "VIBRA" else "SEM VIBRAR",
                            if (ap.redondo) "Vibração" else "Vibrar nos golpes e ao subir de nível.",
                        )
                    }
                },
                s,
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
        if (!abertura) menu.pularCena()
        return menu
    }

    /** Quantos dos doze selos do Rei Demônio já caíram: um por chefe da cadeia. */
    private fun selosQuebrados(p: Partida): Int = Enredo.PASSOS.asSequence()
        .filterIsInstance<Passo.Luta>()
        .filter { it.marco in p.marcos }
        .mapNotNull { it.chefe?.selo }
        .filter { it.posto != Posto.REI_DEMONIO }
        .distinct().count()

    private fun ondeEsta(p: Partida): String = when (val passo = Enredo.passo(p.passo)) {
        is Passo.Livre -> p.regiao.nome
        is Passo.Conversa -> Historia.cena(passo.cena).lugar.substringBefore(",").lowercase().let { "em: $it" }
        else -> "no prólogo"
    }

    private fun confirmarNovoJogo(): Modo = Menu("novo", aoVoltar = { modo = titulo(abertura = false) }, montar = { s ->
        TelaLista(
            "Novo jogo",
            listOf(
                ItemDaLista("Apagar e começar", Interface.CASA, descricao = "A partida salva vai embora."),
                ItemDaLista("Voltar", Interface.SETA_DIREITA),
            ),
            s, texto = "Começar de novo apaga a partida salva.", escuro = true,
        )
    }) { i ->
        modo = if (i == 0) Criacao() else titulo(abertura = false)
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
            modo = titulo(abertura = false)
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
        private val mapa = passo.mapa?.let { Mapas.de(it) } ?: Mapas.daRegiao(partida?.regiao ?: Regiao.VALE_DO_TRIGO)

        /** As letras que se escrevem. */
        private val ritmo = RitmoDaFala()

        /** O palco, com quem está em cena, a luz e a câmera. */
        val viva: CenaViva = run {
            val p = partida!!
            val palco = Palco(mapa, passo.coluna, passo.linha, Palco.de(andarDoHeroi()), Marcacoes.de(passo.id), cena.falas, passo.de, passo.ate) { quem ->
                Palco.deQuem(quem) ?: Elenco.de(quem)?.let { Palco.de(it, p.aparencia) }
            }
            palco.aoVibrar = ::vibrar
            // O nome da cena e o lugar abrem só a primeira parte dela: depois da luta, a conversa continua direto.
            val cores = if (passo.luz == Luz.CHAMAS || passo.luz == Luz.FEIXE) Fogo.CORES else CoresDoLugar.de(p.regiao)
            val titulo = if (passo.de == 0) Chegada(cena.titulo, cena.lugar, "", cores, CenaViva.ABERTURA) else null
            CenaViva(ap, palco, passo.luz, Enredo.capituloQueAbre(passo), titulo)
        }

        /** Se a primeira fala já começou (antes dela vêm o cartão do capítulo e a abertura). */
        var comecou = false
            private set

        val noDesvio: Boolean get() = retorno >= 0

        private fun tela(): TelaDialogo = TelaDialogo.daFala(
            mapa, heroi, cena.falas[indice], partida!!.aparencia, cena.parte.titulo,
            retrato = if (viva.palco.mostraRetrato(ap)) retratoDe(cena.falas[indice].quem, ritmo.falando, mapa, passo.luz == Luz.CHAMAS) else null,
            pagina = pagina, haMaisFalas = true, escolhida = escolhida, luz = passo.luz, quadro = (tempo * 6f).toInt(),
            semCena = true, ritmo = ritmo, abre = viva.abre,
        )

        /** Uma página nova: as letras recomeçam. Na primeira de uma fala, o palco também sabe quem fala. */
        private fun escrever(falaNova: Boolean) {
            val tela = tela()
            ritmo.pagina(cena.falas[indice].quem.name, tela.paginas(ap).getOrElse(pagina) { emptyList() }.filter { it.opcao < 0 }.map { it.texto })
            if (ritmo.grito) vibrar(40)
            if (falaNova) viva.palco.fala(indice + if (retorno >= 0) Palco.DESVIO else 0, cena.falas[indice], ritmo.grito)
        }

        override fun atualizar(segundos: Float) {
            viva.atualizar(segundos, escrevendo = comecou && !ritmo.completa)
            if (comecou) {
                ritmo.andar(segundos)
            } else if (viva.falando) {
                comecou = true
                escrever(falaNova = true)
            }
        }

        /** Se um toque agora acaba a conversa. */
        fun naUltimaFala(): Boolean =
            comecou && ritmo.completa && retorno < 0 && indice >= ate && pagina >= tela().paginas(ap).lastIndex

        /** Se um toque agora já passa da página. */
        fun pronta(): Boolean = comecou && ritmo.completa && (!naPaginaDasEscolhas() || naPergunta())

        /** A fala de agora e a cena dela. */
        val falaAtual: Fala get() = cena.falas[indice]
        val cenaAtual: String get() = cena.id

        /** Se a página de agora é a das escolhas, já na tela. */
        fun naPergunta(): Boolean = naPaginaDasEscolhas() && ritmo.depoisDoFim >= ESPERA_DAS_ESCOLHAS

        private fun naPaginaDasEscolhas(): Boolean =
            comecou && ritmo.completa && cena.falas[indice].escolhas.isNotEmpty() && pagina >= tela().paginas(ap).lastIndex

        override val temMundo: Boolean get() = viva.temMundo
        override val escalaDoMundo: Int get() = ap.escala

        override fun desenharMundo(p: Pincel) = viva.desenharMundo(p)

        override fun desenhar(p: Pincel) {
            viva.desenhar(p)
            tela().desenhar(p, ap)
        }

        override fun tocar(chave: Any?) {
            when {
                // Antes das falas, o toque pula o cartão do capítulo ou a abertura.
                viva.pular() -> Unit
                !comecou -> Unit
                // O primeiro toque escreve o resto da página; o seguinte passa dela.
                !ritmo.completa -> ritmo.completar()
                naPergunta() -> responder(if (chave is Toque.Opcao) chave.indice else escolhida)
                naPaginaDasEscolhas() -> Unit
                pagina < tela().paginas(ap).lastIndex -> {
                    pagina++
                    escrever(falaNova = false)
                }
                else -> proxima()
            }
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
            outraFala()
        }

        /** A fala [indice] começa do começo. */
        private fun outraFala() {
            pagina = 0
            escolhida = 0
            escrever(falaNova = true)
        }

        private fun proxima() {
            if (indice < ate) {
                indice++
                outraFala()
                return
            }
            if (retorno >= 0) {
                // O desvio acabou sem repetir a pergunta (a estátua de ouro): a história volta para ela.
                cena = Historia.cena(passo.cena)
                indice = retorno - 1
                ate = passo.ate
                retorno = -1
                outraFala()
                return
            }
            val p = partida ?: return
            passo.junta?.let { if (it !in p.companheiros) p.companheiros += it }
            // O jogo livre começa (ou continua) de onde a cena aconteceu, no mapa dela.
            p.levarPara(passo.mapa, passo.coluna, passo.linha)
            avancarHistoria()
        }
    }

    /**
     * A apresentação de um chefe da história, antes da luta: um toque pula para o fim dela, e o seguinte começa
     * a luta.
     */
    private inner class Apresentacao(val passo: Passo.Luta, val chefe: Chefe) : Modo("apresentacao") {
        private var t = 0f
        private fun tela() = TelaDoChefe(chefe, partida!!.aparencia, t)

        override fun desenhar(p: Pincel) = tela().desenhar(p, ap)

        override fun atualizar(segundos: Float) {
            t += segundos
        }

        override fun tocar(chave: Any?) {
            if (tela().prontaParaLutar) {
                passar(TipoDePassagem.CORTE, Luta(passo.encontro, missao = null, historia = true), cores = CORES_DO_CHEFE)
            } else {
                t = max(t, TelaDoChefe.duracao(chefe, partida!!.aparencia))
            }
        }

        override fun voltar(): Boolean {
            modo = pausa(this)
            return true
        }
    }

    // ---- A escolha da classe --------------------------------------------------------------------

    /**
     * O baú do Piaro: a cena do [Despertar], do baú fechado à arma na mão. O anel gira com a coroa, com o dedo
     * arrastando para os lados, com as setas ou com um toque numa arma. A classe só vale quando a cena acaba.
     */
    private inner class EscolhaDaClasse(val p: Partida) : Modo("classe") {
        val cena = Despertar(p.aparencia, p.equipamento)
        private val tela = TelaDoDespertar(ap, cena)
        private var xDoDedo = 0

        /** As classes, enquanto ainda dá para escolher. */
        val opcoes: List<String> get() = if (cena.momento == Despertar.Momento.DESPERTAR) emptyList() else cena.lendas.map { it.tipo.classe }

        override fun desenhar(p: Pincel) = tela.desenhar(p)

        override fun atualizar(segundos: Float) {
            cena.atualizar(segundos)
            for (ms in cena.tirarPulsos()) vibrar(ms)
        }

        override fun girar(passos: Int) = cena.girar(passos)

        override fun apertar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float, chave: Any?) {
            xDoDedo = x
        }

        override fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {
            val passos = (x - xDoDedo) / PASSO_DO_DEDO
            if (passos == 0) return
            xDoDedo += passos * PASSO_DO_DEDO
            cena.girar(passos)
        }

        override fun tocar(chave: Any?) {
            when {
                cena.pronto -> {
                    p.escolherClasse(cena.lenda.tipo)
                    salvar()
                    avancarHistoria()
                }
                cena.momento != Despertar.Momento.ESCOLHA -> if (cena.podePular) cena.pular()
                chave is Toque.Girar -> cena.girar(chave.passos)
                chave is Toque.Opcao -> cena.irPara(chave.indice)
                chave == Toque.Confirmar -> cena.escolher()
            }
        }

        override fun voltar(): Boolean {
            modo = pausa(this)
            return true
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
        override val escalaDoMundo: Int get() = ap.escalaDaLuta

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
            simples = montagem.simples,
            forte = montagem.forte,
            recargaPeito = ativa?.recarga?.toFloat() ?: 0f,
            pocoes = min(p.pocoes, Progressao.POCOES_POR_LUTA),
            forca = Progressao.forca(p.nivel, p.tipo, p.atributos),
            defesa = Progressao.defesa(p.atributos, p.nivel),
            curaDaPocao = Batalha.CURA_DA_POCAO * if (p.tem(Companheiro.BERTA)) 1.5f else 1f,
            resistencia = Progressao.resistencia(p.atributos, p.nivel),
            chanceDeCritico = Progressao.critico(p.atributos),
            velocidade = Progressao.velocidade(p.atributos),
            recargaDaEsquiva = Progressao.recargaDaEsquiva(p.atributos),
            // Sem arma, ele luta com o forcado do começo.
            arma = p.equipamento.arma?.arma ?: Arma.FORCADO,
        ).also {
            it.vida = p.vida.coerceIn(1, it.vidaMax)
            // A magia enche batendo; toda luta começa com pelo menos metade dela.
            it.magia = p.magia.coerceIn(it.magiaMax / 2, it.magiaMax)
            it.energia = p.energia
        }

        /** As poções que o herói trouxe para a luta. */
        val pocoesNoComeco = heroi.pocoes

        val batalha = Batalha(
            encontro.mapa, heroi, encontro.inimigos(),
            // A luta começa onde o herói está (sem ele, no lugar do encontro); a zona fica dentro do mapa.
            zonaX = inicio?.first ?: (encontro.zonaColuna * TILE),
            zonaY = inicio?.second ?: (encontro.zonaLinha * TILE),
            semente = encontro.semente + (tempo * 10f).toInt(),
            bonusDeOuro = if (p.tem(Companheiro.MOLL)) 1.25f else 1f,
            podeFugir = encontro.podeFugir && !historia,
            // As fichas e o tempo das marcas são os da região; no relógio, que é menor, as marcas duram mais.
            ritmo = Ritmo.da(encontro.regiao),
            escalaDosAvisos = if (ap.redondo) LutasDeChefe.AVISO_NO_RELOGIO else 1f,
        )

        private val ult = Habilidades.ultDa(p.equipamento.arma?.arma ?: Arma.FORCADO)
        val tela = TelaLuta(
            batalha, p.aparencia, p.equipamento, nomeDaClasse(p),
            HabilidadeNoBotao(heroi.simples.nome, IconesDasHabilidades.de(heroi.simples)),
            HabilidadeNoBotao(heroi.forte.nome, IconesDasHabilidades.de(heroi.forte)),
            HabilidadeNoBotao(ult.nome, IconesDasHabilidades.de(ult)),
            ativa?.let { HabilidadeNoBotao(it.nome, IconesDasHabilidades.PEITO) },
        )

        /** O ponto do mapa para onde o herói anda (o toque no chão). */
        private var destino: Pair<Float, Float>? = null

        /** A direção do direcional do celular, enquanto o polegar estiver nele. */
        private var direcao: Pair<Float, Float>? = null
        private var dedoDoDirecional = -1
        private var dedoNoChao = -1
        private val apertados = mutableSetOf<BotaoDaLuta>()
        private var alvoTocado: Inimigo? = null

        // A mira da ult, na carga (veja [atualizar]): o dedo que apertou a ult e arrasta a partir do botão (e se
        // ele já saiu do meio dele), o dedo que mira tocando no chão, a última mira, os passos da coroa e o
        // soltar e o cancelar pedidos.
        private var dedoDaUlt = -1
        private var saiuDoBotao = false
        private var noMeioDoBotao = false
        private var dedoDaMira = -1
        private var pontoDaMira: Pair<Float, Float>? = null
        private var miraDoBotao: Pair<Float, Float>? = null
        private var giro = 0
        private var soltarAUlt = false
        private var cancelarAUlt = false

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
                BotaoDaLuta.ULT -> {
                    apertados += BotaoDaLuta.ULT
                    dedoDaUlt = dedo
                    saiuDoBotao = false
                    noMeioDoBotao = true
                    miraDoBotao = null
                }
                is BotaoDaLuta -> apertados += chave
                is Inimigo -> {
                    alvoTocado = chave
                    destino = null
                }
                else -> if (batalha.ults.carregando) {
                    // Na carga da ult, o toque no chão mira nele (e, depois que ela sai, o dedo ainda vira os canais).
                    dedoDaMira = dedo
                    pontoDaMira = tela.noMapa(ap, xMundo, yMundo)
                } else {
                    dedoNoChao = dedo
                    destino = tela.noMapa(ap, xMundo, yMundo)
                }
            }
        }

        override fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {
            when (dedo) {
                dedoDoDirecional -> mirar(x, y)
                dedoNoChao -> destino = tela.noMapa(ap, xMundo, yMundo)
                dedoDaUlt -> mirarDoBotao(x, y)
                dedoDaMira -> pontoDaMira = tela.noMapa(ap, xMundo, yMundo)
            }
        }

        override fun soltar(dedo: Int) {
            if (dedo == dedoDoDirecional) {
                dedoDoDirecional = -1
                direcao = null
            }
            if (dedo == dedoNoChao) dedoNoChao = -1
            if (dedo == dedoDaUlt) {
                // Mirou arrastando: soltar fora do botão solta a ult já; de volta no meio dele, cancela. Um toque
                // só deixa a carga acabar sozinha, na mira de sempre.
                if (saiuDoBotao && batalha.ults.carregando) {
                    if (noMeioDoBotao) cancelarAUlt = true else soltarAUlt = true
                }
                dedoDaUlt = -1
                tela.miraDoDedo = null
            }
            if (dedo == dedoDaMira) {
                dedoDaMira = -1
                pontoDaMira = null
            }
        }

        /** O dedo da ult foi para ([x], [y]) da interface: a direção a partir do botão é a da mira, e a distância, o alcance. */
        private fun mirarDoBotao(x: Int, y: Int) {
            val (bx, by, raio) = TelaLuta.botaoDaUlt(ap)
            val dx = (x - bx).toFloat()
            val dy = (y - by).toFloat()
            val d = sqrt(dx * dx + dy * dy)
            noMeioDoBotao = d <= TelaLuta.meioDoBotao(raio)
            if (!noMeioDoBotao) {
                saiuDoBotao = true
                // Na tela, o chão é achatado: o arrasto para cima vale mais no chão.
                miraDoBotao = atan2(dy / Aviso.ACHATAMENTO, dx) to (d / TelaLuta.alavancaDaMira(ap)).coerceAtMost(1f)
            }
            if (saiuDoBotao) tela.miraDoDedo = x to y
        }

        /** A mira de agora para o comando: o dedo arrastado a partir do botão ou o dedo no chão. */
        private fun miraAgora(): Pair<Float, Float?>? {
            if (saiuDoBotao) miraDoBotao?.let { return it }
            val ponto = pontoDaMira ?: return null
            val ate = (batalha.ults.forma as? FormaDaUlt.NoPonto)?.ate
            val alcance = ate?.let { (distanciaNoChao(heroi.x, heroi.y, ponto.first, ponto.second) / it).coerceIn(0f, 1f) }
            return anguloNoChao(heroi.x, heroi.y, ponto.first, ponto.second) to alcance
        }

        private fun mirar(x: Int, y: Int) {
            val (cx, cy, _) = TelaLuta.direcional(ap)
            val dx = (x - cx).toFloat()
            val dy = (y - cy).toFloat()
            direcao = if (dx * dx + dy * dy < 16f) null else dx to dy
        }

        /** A coroa troca o alvo, girando em volta do herói. Na carga da ult, ela gira a mira; num canal, vira o canal. */
        override fun girar(passos: Int) {
            if (batalha.ults.carregando || batalha.ults.canalizando) {
                giro += passos
                return
            }
            val vivos = batalha.inimigos.filter { it.vivo && it.estado != Estado.DORMINDO }
                .sortedBy { atan2(it.y - heroi.y, it.x - heroi.x) }
            if (vivos.isEmpty()) return
            val atual = vivos.indexOf(batalha.alvo)
            alvoTocado = vivos[(atual + passos).mod(vivos.size)]
            destino = null
        }

        override fun voltar(): Boolean {
            // Na carga da ult, voltar cancela a ult (a energia volta); fora dela, pausa.
            if (batalha.ults.carregando) {
                cancelarAUlt = true
            } else if (!batalha.acabou) {
                modo = pausaDaLuta(this)
            }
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
                    // Enquanto o dedo mira (mesmo parado), a carga espera, até o máximo dela.
                    val mira = miraAgora()
                    Comando(
                        dx, dy,
                        esquivar = BotaoDaLuta.ESQUIVA in apertados,
                        simples = BotaoDaLuta.SIMPLES in apertados,
                        forte = BotaoDaLuta.FORTE in apertados,
                        ult = BotaoDaLuta.ULT in apertados || soltarAUlt,
                        peito = BotaoDaLuta.PEITO in apertados,
                        pocao = BotaoDaLuta.POCAO in apertados,
                        alvo = alvoTocado,
                        mira = mira?.first,
                        alcanceDaMira = mira?.second,
                        giro = giro,
                        cancelarUlt = cancelarAUlt,
                    )
                }
                apertados.clear()
                alvoTocado = null
                giro = 0
                soltarAUlt = false
                cancelarAUlt = false
                if (dedoDaUlt < 0) {
                    saiuDoBotao = false
                    miraDoBotao = null
                }
                passo(segundos, c)
            }
            // A luta pede os toques numa fila que já espaça um do outro: aqui eles só saem na hora.
            while (true) {
                val ms = batalha.tirarVibracao()
                if (ms == 0) break
                vibrar(ms)
            }
            if (batalha.acabou || desistiu) {
                // Na vitória, a janela já mostra o "+1 NV" (sem festa: no fim do jogo sobe ~2 níveis por luta).
                if (fim == 0f && batalha.vitoria) partida?.let { tela.niveisGanhos = niveisDaVitoria(this, it) }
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
                else -> modo = titulo(abertura = false)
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
    }) { i -> modo = if (i == 0) de else titulo(abertura = false) }

    /** O fim de uma luta: a vitória, a derrota ou a fuga. */
    private fun concluir(l: Luta) {
        val p = partida ?: return
        val h = l.heroi
        p.energia = h.energia
        // Só as poções bebidas saem da mochila (a luta leva no máximo [Progressao.POCOES_POR_LUTA]).
        p.pocoes = (p.pocoes - (l.pocoesNoComeco - h.pocoes)).coerceAtLeast(0)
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

    /**
     * A experiência que a vitória na luta [l] dá: cada monstro pelo peso dele (os chamados na luta não valem nada),
     * a missão (menos, se já foi feita) e a cena da história.
     */
    private fun experienciaDaVitoria(l: Luta, p: Partida): Int {
        var xp = l.batalha.inimigos.filter { it.peso > 0f }.sumOf { Progressao.experienciaDoMonstro(p.nivel, it.nivel, it.peso) }
        val m = l.missao
        if (m != null) {
            val fator = if (m.marco in p.marcos) Missoes.PARTE_DE_NOVO else 1f
            xp += (m.experiencia(p.nivel) * fator).roundToInt()
        }
        if (l.historia) {
            xp += (Enredo.passo(p.passo) as? Passo.Luta)?.experiencia ?: 0
            // Um chefe da história paga como uma missão principal.
            if (chefeDaHistoria(p) != null) xp += Progressao.experienciaDaMissao(p.nivel, l.encontro.nivel ?: p.nivel, principal = true)
        }
        return xp
    }

    /** O chefe do passo da história em que a partida está, se for uma luta com um deles. */
    private fun chefeDaHistoria(p: Partida): Chefe? = (Enredo.passo(p.passo) as? Passo.Luta)?.chefe

    /** Quantos níveis a vitória na luta [l] vai dar, sem mexer na partida (a principal levanta o teto antes). */
    private fun niveisDaVitoria(l: Luta, p: Partida): Int {
        val m = l.missao
        val teto = if (m != null && m.principal) Progressao.teto(p.marcos + m.marco + m.encontro.regiao.marcoDoChefe) else p.teto
        var nivel = p.nivel
        var resto = p.experiencia.toLong() + experienciaDaVitoria(l, p)
        while (nivel < teto && resto >= Progressao.experienciaPara(nivel)) {
            resto -= Progressao.experienciaPara(nivel)
            nivel++
        }
        return nivel - p.nivel
    }

    private fun vitoria(l: Luta) {
        val p = partida!!
        p.vida = max(1, l.heroi.vida)
        var xp = experienciaDaVitoria(l, p)
        var ouro = l.batalha.ouro
        val m = l.missao
        val tetoAntes = p.teto
        if (m != null) {
            val fator = if (m.marco in p.marcos) Missoes.PARTE_DE_NOVO else 1f
            ouro += (m.ouro * fator).roundToInt()
            p.marcos += m.marco
            // A missão principal é a do chefe da área: vencê-la levanta o teto antes da experiência entrar.
            if (m.principal) p.marcos += m.encontro.regiao.marcoDoChefe
        }
        // Um chefe da história paga como uma missão principal.
        if (l.historia && chefeDaHistoria(p) != null) ouro += Progressao.ouroDaMissao(l.encontro.nivel ?: p.nivel, principal = true)
        p.ouro += ouro
        val tipo = p.tipo
        val pontos = l.batalha.inimigos.sumOf { Progressao.usoPorMonstro(p.nivel, it.nivel) }
        val noTetoAntes = p.noTeto
        val nivelAntes = p.nivel
        val barraAntes = p.barraDeExperiencia
        val niveis = p.ganharExperiencia(xp)
        val proficiencias = p.usarArma(tipo, pontos)
        val avisos = mutableListOf<String>()
        if (p.teto > tetoAntes) avisos += "O teto de nível subiu para ${p.teto}."
        if (p.noTeto) avisos += avisoDoTeto(p)
        if (proficiencias.isNotEmpty()) avisos += "${tipo.classe}: proficiência ${proficiencias.last()}."
        if (p.tem(Companheiro.AKARI) && niveis.isEmpty() && p.vida < p.vidaMax) {
            val cura = min(p.vidaMax - p.vida, (p.vidaMax * 0.25f).roundToInt())
            p.vida += cura
            avisos += "A Akari cura ${Paridade.milhar(cura)} de vida."
        }
        val e = l.batalha.estatisticas
        val resultado = Resultado(
            nivelAntes, barraAntes, p.nivel, p.barraDeExperiencia, xp, ouro, p.ouro, noTetoAntes,
            e.perfeitas, e.maiorGolpe, e.tempoReal.roundToInt(), avisos,
        )
        salvar()
        // Subir de nível é leve: um toque curto no fim da luta, como em toda vitória.
        vibrar(40)
        val seguir = { if (l.historia) avancarHistoria() else irParaOMapa() }
        modo = Menu("vitoria", aoVoltar = seguir, montarCena = { TelaDaVitoria(ap, heroiGrande(), coresDaClasse(p), resultado) }, montar = { s ->
            TelaLista("Vitória!", listOf(ItemDaLista("Continuar")), s, texto = avisos.joinToString(" "))
        }) { seguir() }
    }

    /** As cores das cenas do herói: as da lenda da classe dele. Com o forcado, ainda sem classe, são as do ouro. */
    private fun coresDaClasse(p: Partida): IntArray =
        Lendas.da(if (p.equipamento.arma?.arma == Arma.FORCADO) TipoDeArma.ESPADA else p.tipo).cores

    /** O aviso de quem chegou ao teto de nível: só o chefe da área destrava os próximos níveis. */
    private fun avisoDoTeto(p: Partida): String {
        val e = p.etapa ?: return ""
        return "Nível ${p.teto} é o teto de ${e.nome}: vença ${e.chefe} para subir mais."
    }

    private fun derrota(l: Luta) {
        val p = partida!!
        if (l.historia) {
            // Na história, cair é tentar de novo, sem perder nada. Depois do prólogo, dá para voltar à cidade
            // e se preparar: a história espera no lugar de antes.
            p.curar()
            salvar()
            val retorno = Enredo.retorno(p.passo)
            modo = Menu("derrota", aoVoltar = { iniciarPasso() }, montarCena = { TelaDaDerrota(ap, heroiGrande()) }, montar = { s ->
                TelaLista(
                    "Você caiu",
                    listOfNotNull(
                        ItemDaLista("Tentar de novo", Interface.SETA_DIREITA),
                        retorno?.let { ItemDaLista("Voltar para a cidade", Interface.CASA, descricao = "Descanse, compre e volte mais forte.") },
                    ),
                    s, texto = "Levanta. Isso ainda é treino.",
                )
            }) { i ->
                if (i == 1 && retorno != null) {
                    p.passo = retorno.id
                    p.marcos -= retorno.marco
                    acordar(p)
                    salvar()
                }
                iniciarPasso()
            }
            return
        }
        val perda = p.ouro / 10
        p.ouro -= perda
        p.curar()
        acordar(p)
        salvar()
        modo = Menu("derrota", aoVoltar = { irParaOMapa() }, montarCena = { TelaDaDerrota(ap, heroiGrande(), perda) }, montar = { s ->
            TelaLista(
                "Você caiu", listOf(ItemDaLista("Continuar", Interface.SETA_DIREITA)), s,
                texto = if (p.regiao.temCidade) "Você acordou na estalagem." else "Você acordou perto da fogueira.",
            )
        }) { irParaOMapa() }
    }

    /** Quem cai acorda na estalagem da região, mesmo que tenha caído num lugar fechado. */
    private fun acordar(p: Partida) {
        val mapa = Mapas.daRegiao(p.regiao)
        mapa.ponto("estalagem")?.let { p.levarPara(mapa.id, it.pisoColuna, it.pisoLinha) }
    }

    /** Guarda na partida o tile livre mais perto de ([x], [y]), em pixels do [mapa]: é dali que o herói volta a andar. */
    private fun guardarPosicao(p: Partida, mapa: MapaRegiao, x: Float, y: Float) {
        val campo = campoDe(mapa)
        val (c, l) = Caminhos.perto(campo, Campo.tile(x), Campo.tile(y))
        p.levarPara(mapa.id, c, l)
    }

    /** O mapa em que o herói está: um lugar fechado (a Toca das Brasas) ou o de fora da região. */
    private fun mapaAtual(p: Partida): MapaRegiao = Mapas.de(p.idDoMapa) ?: Mapas.daRegiao(p.regiao)

    // ---- O mapa da região: o herói anda livre ---------------------------------------------------

    /** O mapa em que o herói anda, com os moradores e os bandos: fica o mesmo entre uma tela e outra. */
    private var exploracao: Exploracao? = null

    /** Os mapas por onde o herói já andou (o de fora e a Toca), pelo id: na volta, os bandos estão onde ficaram. */
    private val exploracoes = mutableMapOf<String, Exploracao>()

    /** Quantas vezes os bandos já se espalharam pelo mapa (cada descanso traz bandos novos). */
    private var vezDosBandos = 0

    /** A luta com um bando, e o bando: vencido, ele sai do mapa. */
    private var lutaDoBando: Pair<Luta, BandoNoMapa>? = null

    /** Quantas vezes o herói já conversou com cada um (as falas mudam a cada conversa). */
    private val conversasCom = mutableMapOf<Personagem, Int>()

    /** A luta de uma missão, e a missão: quem foge dela desarma a chegada até se afastar. */
    private var lutaDaMissao: Pair<Luta, Missao>? = null

    /** As missões em que o herói disse "Agora não" (ou fugiu): a chegada só volta quando ele se afasta. */
    private val desarmadas = mutableSetOf<String>()

    private fun exploracaoDe(p: Partida): Exploracao {
        val mapa = mapaAtual(p)
        exploracao?.let { if (it.mapa === mapa) return it }
        exploracoes[mapa.id]?.let { guardada ->
            if (guardada.mapa === mapa) {
                exploracao = guardada
                return guardada
            }
        }
        val campo = campoDe(mapa)
        val (c, l) = if (p.coluna >= 0 && p.linha >= 0 && campo.dentro(p.coluna, p.linha) && campo.livre(p.coluna, p.linha)) {
            p.coluna to p.linha
        } else {
            Caminhos.perto(campo, mapa.inicio.first, mapa.inicio.second)
        }
        val ex = Exploracao(mapa, campo, c, l)
        ex.espalharBandos(Bandos.da(p.regiao), mapa.niveisDasZonas, vezDosBandos)
        exploracao = ex
        exploracoes[mapa.id] = ex
        return ex
    }

    /** Espalha bandos novos pelo mapa (depois de um descanso ou de uma derrota). */
    private fun renovarBandos(p: Partida, ex: Exploracao) {
        vezDosBandos++
        ex.espalharBandos(Bandos.da(p.regiao), ex.mapa.niveisDasZonas, vezDosBandos)
    }

    /**
     * A tela do mapa, com o herói onde a partida diz que ele está. [entrando]: ele acabou de passar por uma
     * passagem (a boca da Toca): a tela clareia e o nome do lugar aparece.
     */
    private fun explorando(entrando: Boolean = false): Explorando {
        val p = partida!!
        val ex = exploracaoDe(p)
        ex.marcos = p.marcos.toSet()
        // Quem já anda com o herói não fica mais passeando pela vila; e há quem chegue e quem parta.
        val grupo = p.companheiros.map { it.personagem }
        for (m in ex.moradores) m.oculto = m.morador.quem in grupo || !m.morador.presente(p.marcos)
        // O lugar novo se anuncia; na primeira vez numa região, com a frase que abre o capítulo.
        val primeiraVez = !ex.mapa.interior && p.regiao.marcoDaChegada !in p.marcos
        val anuncio = if (!entrando && ex.mapa.id == ultimoAnuncio) null
        else Chegada(ex.mapa.nome, ex.mapa.niveis, if (primeiraVez) p.regiao.frase else "", CoresDoLugar.de(p.regiao))
        ultimoAnuncio = ex.mapa.id
        // A cidade em que ele já esteve entra na lista de viagens.
        if (!ex.mapa.interior) p.marcos += p.regiao.marcoDaChegada
        // Quem volta a um lugar já limpo encontra bandos novos.
        if (entrando && ex.bandos.size * 2 < ex.quantosBandos) renovarBandos(p, ex)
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
        // Depois da luta de uma missão: quem fugiu só ouve a chegada de novo depois de se afastar.
        lutaDaMissao?.let { (l, m) ->
            lutaDaMissao = null
            if (!l.batalha.vitoria && (l.desistiu || l.batalha.fugiu)) desarmadas += m.id
        }
        // O herói volta a andar de onde a partida diz (o fim da luta, a estalagem, o jogo salvo).
        val pc = p.coluna
        val pl = p.linha
        if (pc >= 0 && pl >= 0 && ex.campo.dentro(pc, pl) && (pc != ex.heroi.coluna || pl != ex.heroi.linha)) ex.porHeroi(pc, pl)
        if (entrando) ex.mostrarONome()
        // Nenhum bando emenda uma luta na outra: os de perto ficam um pouco distraídos.
        for (b in ex.bandos) if (abs(b.coluna - ex.heroi.coluna) + abs(b.linha - ex.heroi.linha) < DISTRAIDOS) b.distrair(3f)
        // Um aviso do quadro vencido agora conta o fim logo que o mapa volta.
        return Explorando(ex, entrando, anuncio).also { it.contarAvisos() }
    }

    /** Volta para o mapa; se a vitória acabou de terminar o jogo livre (o chefe da área), a história continua. */
    private fun irParaOMapa() {
        val p = partida
        if (p != null && Enredo.continua(p.passo, p.marcos)) {
            avancarHistoria()
            return
        }
        passar(TipoDePassagem.POEIRA, explorando())
    }

    /** Os baús que a partida já abriu (o marco de cada um é o id do ponto). */
    private fun abertos(p: Partida): Set<String> = p.marcos.filter { it.startsWith("bau.") }.toSet()

    // Os desenhos de quem anda no mapa, guardados até o equipamento (ou a aparência) mudar.
    private var andarGuardado: Andar? = null
    private val andarDosMoradores = mutableMapOf<Morador, Andar>()
    private val andarDosCompanheiros = mutableMapOf<Companheiro, Andar>()

    private fun andarDoHeroi(): Andar {
        val p = partida ?: return Andar.de(Heroi.andandoNoMapa(Aparencia()))
        conferirDesenhos(p)
        return andarGuardado ?: Andar.de(Heroi.andandoNoMapa(p.aparencia, p.equipamento)).also { andarGuardado = it }
    }

    /** Os companheiros da partida, em fila atrás do herói no mapa [ex]. */
    private fun comitiva(p: Partida, ex: Exploracao): Comitiva? {
        if (p.companheiros.isEmpty()) return null
        val gente = p.companheiros.mapNotNull { c ->
            val f = Elenco.de(c.personagem) ?: return@mapNotNull null
            val andar = andarDosCompanheiros.getOrPut(c) { Andar.de(f.andando(p.aparencia)) }
            Seguidor(c.personagem, andar)
        }
        return Comitiva(gente) { c, l -> ex.campo.livre(c, l) }
    }

    /** O desenho de um morador; os da família puxam a pele e o cabelo do herói. */
    private fun andarDo(m: MoradorNoMapa): Andar {
        partida?.let { conferirDesenhos(it) }
        return andarDosMoradores.getOrPut(m.morador) {
            val mo = m.morador
            val f = Elenco.de(mo.quem) ?: Figurino(mo.aparencia, mo.equipamento, mo.crianca, mo.peleDoHeroi, mo.cabeloDoHeroi)
            val passos = f.andando(partida?.aparencia)
            if (f.crianca) Andar.crianca(passos) else Andar.de(passos)
        }
    }

    /**
     * Uma fala no mapa: quem fala (com o [rosto], ou só o nome) e o texto, já com o nome do herói. Na última
     * fala de um pedido ou de uma chegada vêm as [escolhas] (Aceitar e Agora não, Lutar e Agora não).
     */
    private class FalaNoMapa(
        val quem: Personagem?,
        val falante: String,
        val rosto: Boolean,
        val texto: String,
        val escolhas: List<String> = emptyList(),
    )

    /**
     * O mapa da região, com o herói andando livre: tocar no chão anda; tocar num morador ou num ponto (a
     * porta da loja, o quadro, um baú) leva até ele e faz o que ele faz. As falas dos moradores e as placas
     * aparecem por cima do mapa, que continua vivo atrás. Um bando que encosta no herói começa uma luta
     * ali mesmo, depois do "!" e do clarão.
     *
     * As missões também vivem aqui. Quem tem um pedido mostra o "!" e conta a história; aceita, a missão
     * espera o herói no lugar dela, e chegar perto abre a fala da chegada, com Lutar e Agora não. Vencida,
     * quem pediu mostra o "?" e, na volta, conta o fim e dá um presente. A seta aponta para a missão seguida.
     */
    private inner class Explorando(val ex: Exploracao, entrando: Boolean, private val anuncio: Chegada?) : Modo("mapa") {
        override val temMundo = true
        private val p = partida!!
        val tela = TelaExploracao(ex, andarDoHeroi(), ::andarDo).also {
            it.coresDoLugar = CoresDoLugar.de(p.regiao)
            it.comitiva = comitiva(p, ex)
        }

        /** Segundos desde que o nome do lugar começou a aparecer. */
        private var tempoDoAnuncio = 0f

        // A conversa de agora: as falas, a de agora e a página dela, com quem ou com o quê, a escolha
        // marcada na pergunta e o que fazer quando ela acabar (com a escolha, ou -1 sem escolha).
        private var falas: List<FalaNoMapa> = emptyList()
        private var fala = 0
        private var pagina = 0
        private var escolhida = 0
        private var com: Interesse? = null
        private var aoTerminar: ((Int) -> Unit)? = null
        val conversando: Boolean get() = falas.isNotEmpty()

        /** As letras da fala de agora, que saem uma a uma; e o quanto a caixa já abriu (0 a 1). */
        private var ritmo = RitmoDaFala()
        private var caixa = 0f

        /** O clarão antes de uma luta (a emboscada de um bando, ou o "Lutar" de uma missão) e o que vem depois. */
        private var aoFimDoClarao: (() -> Unit)? = null
        private var tempoDoClarao = 0f
        private val noClarao: Boolean get() = aoFimDoClarao != null

        /**
         * A tela escurecendo: numa passagem para outro mapa (a boca da Toca, a estrada) ou na chegada a um lugar
         * da história. É o que acontece quando ela fica preta.
         */
        private var aoEscurecer: (() -> Unit)? = null
        private var tempoNoEscuro = 0f

        /** Segundos desde que o herói chegou por uma passagem: a tela clareia. */
        private var tempoDaEntrada = if (entrando) 0f else DURACAO_DA_PASSAGEM

        /** O baú que se abre, e o que dizer quando o que havia nele chegar na mão do herói. */
        private var achado: Achado? = null
        private var aoChegarOAchado: (() -> Unit)? = null

        /** No clarão, na passagem ou com um baú se abrindo, o herói não anda e os toques não valem. */
        private val travado: Boolean get() = noClarao || aoEscurecer != null || aoChegarOAchado != null

        private var dedoNoMapa = -1
        private var andava = ex.heroi.andando
        private var salvoEm = tempo
        private val alertados = mutableSetOf<BandoNoMapa>()

        // As missões, recontadas só quando a partida muda (um marco novo, um nível, a missão seguida).
        private var chaveDasMissoes: List<Any?>? = null
        private var aceitas: List<Missao> = emptyList()
        private var seguida: Missao? = null
        private var estadoDaSeguida: EstadoDaMissao? = null
        private var objetivo: Objetivo? = null
        private var baloes: Map<Personagem, Char> = emptyMap()

        /** Os balões de quem está dentro de um prédio, em cima da porta dele (pelo id do ponto). */
        private var baloesDasPortas: Map<String, Char> = emptyMap()

        /** O mapa em que está quem pediu a missão seguida: o de fora ou um prédio da cidade. */
        private var ondeEstaQuemPediu: String? = null

        /** Os monstros que esperam o herói no lugar de cada missão aceita deste mapa, pelo id dela. */
        private val tocaias = mutableMapOf<String, Tocaia>()

        /** Põe no mapa os monstros das missões em que só falta a luta, e tira os das outras. */
        private fun arrumarTocaias() {
            val aqui = aceitas.filter { it.mapa == ex.mapa.id && it.paradaDeAgora(p.marcos) == null }
            tocaias.keys.retainAll(aqui.map { it.id }.toSet())
            for (m in aqui) tocaias.getOrPut(m.id) { Tocaia(m) }
            tela.tocaias = tocaias.values
        }

        private fun conferirMissoes() {
            val chave = listOf(p.marcos.size, p.nivel, p.seguida, p.passo)
            if (chave == chaveDasMissoes) return
            chaveDasMissoes = chave
            aceitas = Missoes.noEstado(p, EstadoDaMissao.ACEITA)
            seguida = Missoes.seguida(p)
            estadoDaSeguida = seguida?.let { Missoes.estado(it, p) }
            objetivo = Enredo.objetivo(p.passo)
            arrumarTocaias()
            val gente = ex.moradores.filter { !it.oculto }.map { it.morador.quem } + ex.mapa.pontos.mapNotNull { it.quem }
            baloes = gente.mapNotNull { quem -> Missoes.balao(quem, p)?.let { quem to it } }.toMap()
            val grupo = p.companheiros.map { it.personagem }
            baloesDasPortas = ex.mapa.pontos.mapNotNull { pt ->
                val dentro = pt.destino?.takeIf { Mapas.paiDe(it) == ex.mapa.id && pt.aberta(p.marcos) } ?: return@mapNotNull null
                val sinais = Mapas.gente(dentro, p.marcos).filter { it !in grupo }.mapNotNull { Missoes.balao(it, p) }
                (if ('?' in sinais) '?' else sinais.firstOrNull())?.let { pt.id to it }
            }.toMap()
            ondeEstaQuemPediu = seguida?.quemPede?.let { Mapas.ondeEsta(it, p.regiao, p.marcos) }
        }

        /**
         * O alvo da seta no ponto ([x], [y]) do mapa [id], em tiles. Se o mapa é outro (dentro da Toca, lá fora, na
         * região vizinha), ela aponta para a passagem que leva para lá.
         */
        private fun alvoEm(id: String, x: Float, y: Float, nome: String, dica: String, lugar: Boolean = true): AlvoDaMissao? {
            if (id == ex.mapa.id) return AlvoDaMissao(x * TILE, y * TILE, nome, dica, lugar)
            val pt = passagemPara(id) ?: return null
            return AlvoDaMissao((pt.pisoColuna + 0.5f) * TILE, (pt.pisoLinha + 0.5f) * TILE, nome, dica, lugar = true)
        }

        /**
         * Para onde a seta aponta: o lugar da missão seguida (ou a parada em que ela está), quem pediu (o pedido e a
         * volta) ou o quadro. Sem missão seguida, o lugar em que a história continua.
         */
        private fun alvoDaMissao(): AlvoDaMissao? {
            val m = seguida ?: return objetivo?.let { o -> alvoEm(o.mapa, o.coluna + 0.5f, o.linha + 0.5f, o.nome, o.dica) }
            val e = estadoDaSeguida ?: return null
            if (e == EstadoDaMissao.ACEITA) {
                val parada = m.paradaDeAgora(p.marcos)?.let { m.paradas[it] }
                if (parada != null) return alvoEm(m.mapaDa(parada), parada.coluna + 0.5f, parada.linha + 0.5f, m.nome, parada.dica)
                return alvoEm(m.mapa, m.coluna, m.linha, m.nome, "Vá até ${m.lugar}.")
            }
            if (e != EstadoDaMissao.VENCIDA && e != EstadoDaMissao.DISPONIVEL) return null
            val quem = m.quemPede
            val fora = Mapas.idDeFora(m.encontro.regiao)
            val dica = when {
                quem == null -> "Leia o aviso no quadro da praça."
                e == EstadoDaMissao.VENCIDA -> "Volte e conte para ${quem.nome}."
                else -> "Fale com ${quem.nome}."
            }
            val onde = if (quem == null) fora else ondeEstaQuemPediu ?: fora
            if (onde != ex.mapa.id) return alvoEm(onde, 0f, 0f, m.nome, dica)
            val mo = ex.moradores.firstOrNull { it.morador.quem == quem && !it.oculto }
            if (mo != null) return AlvoDaMissao(mo.andarilho.x, mo.andarilho.y, m.nome, dica, lugar = false)
            val pt = (if (quem == null) ex.mapa.ponto("quadro") else ex.mapa.pontos.firstOrNull { it.quem == quem }) ?: return null
            return alvoEm(onde, pt.pisoColuna + 0.5f, pt.pisoLinha + 0.5f, m.nome, dica)
        }

        private fun telaDaFala(): TelaDialogo {
            val f = falas[fala]
            return TelaDialogo(
                ex.mapa, HeroiNoMapa(0, 0), f.falante, if (f.rosto) retratoDe(f.quem, ritmo.falando, ex.mapa) else null, f.texto, "", pagina,
                haMaisFalas = fala < falas.lastIndex, escolhas = f.escolhas, escolhida = escolhida, semCena = true,
                ritmo = ritmo, abre = caixa,
            )
        }

        /** Uma página nova: as letras recomeçam. */
        private fun escrever() {
            val f = falas[fala]
            ritmo.pagina(f.falante, telaDaFala().paginas(ap).getOrElse(pagina) { emptyList() }.filter { it.opcao < 0 }.map { it.texto })
            if (ritmo.grito) vibrar(40)
            surgirNaHora()
        }

        /** Se a página de agora é a das escolhas, mesmo que elas ainda não valham. */
        private fun naPaginaDasEscolhas(): Boolean =
            conversando && ritmo.completa && falas[fala].escolhas.isNotEmpty() && pagina >= telaDaFala().paginas(ap).lastIndex

        /** Se as escolhas já estão na tela, valendo. */
        fun naPergunta(): Boolean = naPaginaDasEscolhas() && ritmo.depoisDoFim >= ESPERA_DAS_ESCOLHAS

        /** Se um toque agora já passa da página. */
        fun pronta(): Boolean = !conversando || (ritmo.completa && (!naPaginaDasEscolhas() || naPergunta()))

        private fun preparar() {
            conferirMissoes()
            tela.ficha = ficha(p)
            // O baú que está se abrindo já conta como aberto na partida, mas a tampa ainda não saltou.
            tela.abertos = achado?.takeIf { !it.aberto }?.let { abertos(p) - it.bau.id } ?: abertos(p)
            tela.achado = achado
            tela.emboscada = if (noClarao) tempoDoClarao else -1f
            tela.escuro = escuro()
            tela.conversando = conversando
            tela.falante = if (conversando) falas[fala].quem else null
            tela.ritmoDaFala = ritmo
            tela.baloes = baloes
            tela.baloesDasPortas = baloesDasPortas
            tela.alvo = alvoDaMissao()
            tela.chegada = anuncio?.takeIf { tempoDoAnuncio < it.duracao && !conversando }?.let { it to tempoDoAnuncio }
            tela.etiquetaEscondida = avisando || achado != null
        }

        /** O quanto a tela está escura (0 a 1): escurece na passagem e clareia na chegada. */
        private fun escuro(): Float = if (aoEscurecer != null) {
            (tempoNoEscuro / DURACAO_DA_PASSAGEM).coerceIn(0f, 1f)
        } else {
            (1f - tempoDaEntrada / DURACAO_DA_PASSAGEM).coerceIn(0f, 1f)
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
            // Um toque enquanto o baú se abre vai direto para o achado.
            if (aoChegarOAchado != null) achado?.apressar()
            // Os botões valem quando o dedo sai (em tocar); o chão, já no toque.
            if (conversando || travado || chave != null) return
            dedoNoMapa = dedo
            val (c, l) = tela.tileEm(ap, xMundo, yMundo)
            ex.tocar(c, l)
        }

        override fun arrastar(dedo: Int, x: Int, y: Int, xMundo: Float, yMundo: Float) {
            if (dedo != dedoNoMapa || conversando || travado) return
            val (c, l) = tela.tileEm(ap, xMundo, yMundo)
            ex.seguirDedo(c, l)
        }

        override fun soltar(dedo: Int) {
            if (dedo == dedoNoMapa) dedoNoMapa = -1
        }

        override fun tocar(chave: Any?) {
            if (travado) return
            if (conversando) {
                when {
                    chave is Toque.Girar -> girar(chave.passos)
                    chave != Toque.Confirmar && chave !is Toque.Opcao -> Unit
                    // O primeiro toque escreve o resto da página; o seguinte passa dela.
                    !ritmo.completa -> ritmo.completar()
                    naPergunta() -> terminarConversa(if (chave is Toque.Opcao) chave.indice else escolhida)
                    naPaginaDasEscolhas() -> Unit
                    else -> avancar()
                }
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
            when {
                travado -> Unit
                conversando -> if (naPergunta()) escolhida = (escolhida + passos).mod(falas[fala].escolhas.size)
                else -> ex.girar(passos)
            }
        }

        override fun voltar(): Boolean {
            when {
                travado -> Unit
                conversando -> terminarConversa()
                else -> sair(menu())
            }
            return true
        }

        override fun atualizar(segundos: Float) {
            if (conversando) {
                caixa = (caixa + segundos / ABRE_A_CAIXA).coerceAtMost(1f)
                if (caixa >= 1f) ritmo.andar(segundos)
            }
            tela.atualizar(segundos)
            for (tocaia in tocaias.values) tocaia.atualizar(segundos)
            achado?.let { a ->
                a.atualizar(segundos)
                if (a.acabouDeAbrir()) vibrar(60)
                if (a.pronto) aoChegarOAchado?.let { diz ->
                    aoChegarOAchado = null
                    diz()
                }
                if (a.acabou) achado = null
            }
            // O anúncio espera a tela clarear.
            if (tempoDaEntrada >= DURACAO_DA_PASSAGEM * 0.6f) tempoDoAnuncio += segundos
            val depois = aoFimDoClarao
            if (depois != null) {
                tempoDoClarao += segundos
                ex.atualizar(segundos)
                if (tempoDoClarao >= TelaExploracao.DURACAO_DA_EMBOSCADA) depois()
                return
            }
            val noPreto = aoEscurecer
            if (noPreto != null) {
                tempoNoEscuro += segundos
                ex.atualizar(segundos)
                if (tempoNoEscuro >= DURACAO_DA_PASSAGEM) {
                    aoEscurecer = null
                    ex.pausado = false
                    noPreto()
                }
                return
            }
            if (tempoDaEntrada < DURACAO_DA_PASSAGEM) tempoDaEntrada += segundos
            when (val a = ex.atualizar(segundos)) {
                is Acontecimento.Chegou -> chegar(a.interesse)
                is Acontecimento.Emboscada -> emboscar(a.bando)
                null -> conferirChegada()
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

        /** O herói para e a tela escurece; no preto, acontece o [depois]. */
        private fun escurecer(depois: () -> Unit) {
            ex.heroi.parar()
            p.posicionar(ex.heroi.coluna, ex.heroi.linha)
            aoEscurecer = depois
            tempoNoEscuro = 0f
            ex.pausado = true
            vibrar(25)
        }

        /** Entra (ou sai) por uma passagem: no escuro, o herói vai para o outro mapa. Se ela está fechada, conta por quê. */
        private fun entrarPor(i: Interesse.DePonto) {
            val pt = i.ponto
            val destino = pt.destino
            if (destino == null || !pt.aberta(p.marcos)) {
                ler(i, pt.nome, pt.fechado.ifBlank { "O caminho está fechado." })
                return
            }
            escurecer { chegarAoMapa(destino, pt.destinoColuna, pt.destinoLinha) }
        }

        /** A tela está preta: o herói já está do outro lado, e o mapa novo clareia com o nome do lugar. */
        private fun chegarAoMapa(id: String, c: Int, l: Int) {
            p.levarPara(id, c, l)
            salvar()
            modo = explorando(entrando = true)
            Mapas.aoEntrar(id, p.marcos)?.let { avisar(it, espera = DURACAO_DA_PASSAGEM) }
        }

        /** No mapa de agora, a passagem no caminho do mapa [id]. */
        private fun passagemPara(id: String): Ponto? {
            val proximo = Mapas.rumo(ex.mapa.id, id) ?: return null
            return ex.mapa.pontos.firstOrNull { it.destino == proximo }
        }

        /** O clarão: a tela pisca branca duas vezes, as linhas de ação correm para o herói, e [depois] começa a luta. */
        private fun clarao(depois: () -> Unit) {
            aoFimDoClarao = depois
            tempoDoClarao = 0f
            ex.pausado = true
            vibrar(60)
        }

        private fun emboscar(b: BandoNoMapa) = clarao { lutarCom(b) }

        /** O clarão acabou: a luta começa ali mesmo, com o herói onde estava e o bando em volta. */
        private fun lutarCom(b: BandoNoMapa) {
            aoFimDoClarao = null
            ex.pausado = false
            val h = ex.heroi
            p.posicionar(h.coluna, h.linha)
            val e = b.bando.encontro(
                p.regiao, b.andarilho.x / TILE, b.andarilho.y / TILE, h.x / TILE, h.y / TILE, b.nivel,
                semente = vezDosBandos * 101 + ex.bandos.indexOf(b),
                noMapa = ex.mapa.id.takeIf { ex.mapa.interior },
            )
            val l = Luta(e, missao = null, historia = false, inicio = h.x to h.y)
            lutaDoBando = l to b
            salvar()
            passarParaALuta(l)
        }

        private fun chegar(i: Interesse) {
            p.posicionar(ex.heroi.coluna, ex.heroi.linha)
            when (i) {
                is Interesse.DeMorador -> conversarCom(i, i.morador.morador.quem)
                is Interesse.DePonto -> usar(i)
            }
        }

        /** Quem tem missão fala dela primeiro: a volta, depois o pedido, depois o lembrete. Senão, o dia a dia. */
        private fun conversarCom(i: Interesse, quem: Personagem) {
            Missoes.paraEntregar(quem, p)?.let { return entregar(i, it) }
            Missoes.paraPedir(quem, p)?.let { return pedir(i, it) }
            Missoes.emCurso(quem, p)?.lembrete?.let { return conversar(i, listOf(it)) }
            conversar(i, Falatorio.falas(quem, p, conversasCom[quem] ?: 0))
        }

        private fun montar(s: String) = Texto.montar(s, p.aparencia.nome, p.aparencia.genero)

        /** A fala da história no mapa; com [titulo], sem retrato e com o título no lugar do nome (o aviso). */
        private fun falaNoMapa(f: Fala, escolhas: List<String> = emptyList(), titulo: String? = null) = FalaNoMapa(
            f.quem, titulo ?: montar(f.quem.nome), rosto = titulo == null, montar(f.texto),
            escolhas.map { montar(it) },
        )

        private fun conversar(i: Interesse?, lista: List<Fala>) {
            abrirConversa(i, lista.map { falaNoMapa(it) })
        }

        /** Uma placa, o memorial, um baú: o texto, sem retrato. */
        private fun ler(i: Interesse, titulo: String, texto: String) {
            abrirConversa(i, listOf(FalaNoMapa(null, titulo, rosto = false, montar(texto))))
        }

        private fun abrirConversa(i: Interesse?, lista: List<FalaNoMapa>, aoTerminar: ((Int) -> Unit)? = null) {
            if (lista.isEmpty()) {
                ex.terminarConversa(i)
                aoTerminar?.invoke(-1)
                return
            }
            falas = lista
            fala = 0
            pagina = 0
            escolhida = 0
            com = i
            this.aoTerminar = aoTerminar
            ritmo = RitmoDaFala()
            caixa = 0f
            escrever()
            ex.pausado = true
            if (i is Interesse.DeMorador) i.morador.parado = true
        }

        private fun avancar() {
            if (pagina < telaDaFala().paginas(ap).lastIndex) {
                pagina++
                escrever()
                return
            }
            if (fala < falas.lastIndex) {
                fala++
                pagina = 0
                escolhida = 0
                escrever()
                return
            }
            terminarConversa()
        }

        /** Fecha a conversa; [escolha] é a opção tocada na pergunta (-1: sem pergunta, ou voltou). */
        private fun terminarConversa(escolha: Int = -1) {
            for (q in falas.mapNotNull { it.quem }.toSet()) conversasCom[q] = (conversasCom[q] ?: 0) + 1
            val i = com
            val depois = aoTerminar
            falas = emptyList()
            fala = 0
            pagina = 0
            escolhida = 0
            com = null
            aoTerminar = null
            ex.terminarConversa(i)
            depois?.invoke(escolha)
        }

        // ---- As missões ------------------------------------------------------------------------------

        /** Quem pede conta a história; a última fala pergunta: Aceitar ou Agora não. */
        private fun pedir(i: Interesse?, m: Missao, titulo: String? = null) {
            val lista = m.pedido.mapIndexed { k, f -> falaNoMapa(f, if (k == m.pedido.lastIndex) ESCOLHAS_DO_PEDIDO else emptyList(), titulo) }
            abrirConversa(i, lista) { escolha -> if (escolha == 0) aceitar(m) }
        }

        private fun aceitar(m: Missao) {
            p.marcos += m.marcoAceita
            p.seguida = m.id
            salvar()
            vibrar(40)
            avisar("Missão aceita: ${m.nome}.", Carimbo(cumprida = false, m.nome))
        }

        /** Na volta, quem pediu conta o fim e dá o presente (que entra logo, para não se perder). */
        private fun entregar(i: Interesse?, m: Missao) {
            val (ganhou, carimbo) = darPresente(m)
            abrirConversa(i, m.fim.map { falaNoMapa(it) }) { avisar(ganhou, carimbo) }
        }

        /** Marca a missão como entregue e dá o presente; devolve o aviso do que o herói ganhou, com o carimbo dele. */
        private fun darPresente(m: Missao): Pair<String, Carimbo> {
            p.marcos += m.marcoEntregue
            if (p.seguida == m.id) p.seguida = null
            val presente = m.presente
            p.ouro += presente.ouro
            val cabem = (Progressao.POCOES_MAXIMAS - p.pocoes).coerceAtLeast(0)
            val pocoes = min(presente.pocoes, cabem)
            p.pocoes += pocoes
            salvar()
            vibrar(40)
            val partes = buildList {
                if (presente.ouro > 0) add("${presente.ouro} de ouro")
                if (pocoes > 0) add(if (pocoes == 1) "uma poção" else "$pocoes poções")
            }
            val texto = "Missão concluída!" + if (partes.isEmpty()) "" else " Você ganhou ${partes.joinToString(" e ")}."
            return texto to Carimbo(cumprida = true, m.nome, presente.ouro, pocoes)
        }

        /** O aviso do quadro, lido de volta no mapa: Aceitar ou Agora não. */
        fun lerAviso(m: Missao) {
            pedir(ex.mapa.ponto("quadro")?.let { Interesse.DePonto(it) }, m, titulo = "Aviso")
        }

        /** Um aviso vencido e ainda não contado: o fim aparece logo depois da luta, com o presente. */
        fun contarAvisos() {
            val m = Missoes.da(p.regiao).firstOrNull { it.aviso && it.marco in p.marcos && it.marcoEntregue !in p.marcos } ?: return
            val (ganhou, carimbo) = darPresente(m)
            abrirConversa(null, m.fim.map { falaNoMapa(it) }) { avisar(ganhou, carimbo) }
        }

        /** Se o herói chegou perto do lugar de uma missão aceita: a fala da chegada abre ali mesmo. */
        private fun conferirChegada() {
            if (conversando || travado) return
            conferirMissoes()
            objetivo?.let { o ->
                if (o.mapa == ex.mapa.id && chegou(Missoes.HISTORIA, o.coluna + 0.5f, o.linha + 0.5f, o.raio)) {
                    chegarNaHistoria(o)
                    return
                }
            }
            for (m in aceitas) {
                val i = m.paradaDeAgora(p.marcos)
                if (i != null) {
                    // Antes da luta, a missão passa por outros lugares: um rastro, uma pista.
                    val parada = m.paradas[i]
                    if (m.mapaDa(parada) != ex.mapa.id || !chegou(m.id, parada.coluna + 0.5f, parada.linha + 0.5f, Missoes.RAIO_DA_PARADA)) continue
                    chegarNaParada(m, i)
                    return
                }
                // Só conta a missão cujo lugar fica neste mapa (a do Fagulho é dentro da Toca).
                val raio = if (m.principal) Missoes.RAIO_DA_CHEGADA_NA_PRINCIPAL else Missoes.RAIO_DA_CHEGADA
                if (m.mapa != ex.mapa.id) continue
                // Vindo pelo outro lado, quem o vê primeiro são os monstros.
                val visto = m.id !in desarmadas && tocaias[m.id]?.percebe(ex.heroi.x, ex.heroi.y, VISTO_PELOS_MONSTROS) == true
                if (!visto && !chegou(m.id, m.coluna, m.linha, raio)) continue
                chegarNaMissao(m)
                return
            }
        }

        /**
         * Se o herói está a menos de [raio] tiles de ([c], [l]). Depois do "Agora não" (ou de uma fuga), a chegada
         * [id] fica desarmada e só volta a valer quando ele se afasta.
         */
        private fun chegou(id: String, c: Float, l: Float, raio: Float): Boolean {
            val dc = ex.heroi.x / TILE - c
            val dl = ex.heroi.y / TILE - l
            val d2 = dc * dc + dl * dl
            if (id in desarmadas) {
                if (d2 > (raio + 2f) * (raio + 2f)) desarmadas -= id
                return false
            }
            return d2 <= raio * raio
        }

        /**
         * O lugar a que a história mandou ir: a tela escurece e a cena começa. Nos lugares perigosos, o jogo antes
         * conta o que dá para ver dali e pergunta: Entrar ou Agora não.
         */
        private fun chegarNaHistoria(o: Objetivo) {
            if (o.nivel == null) {
                escurecer { avancarHistoria() }
                return
            }
            ex.heroi.parar()
            p.posicionar(ex.heroi.coluna, ex.heroi.linha)
            vibrar(40)
            val texto = "${o.aviso} Nível recomendado: ${o.nivel}.".trim()
            abrirConversa(null, listOf(FalaNoMapa(Personagem.NARRADOR, Personagem.NARRADOR.nome, rosto = false, montar(texto), ESCOLHAS_DA_HISTORIA))) { escolha ->
                if (escolha == 0) escurecer { avancarHistoria() } else desarmadas += Missoes.HISTORIA
            }
        }

        /** A chegada a uma parada da missão: a cena conta o que ele acha ali, e a seta passa para o lugar seguinte. */
        private fun chegarNaParada(m: Missao, i: Int) {
            ex.heroi.parar()
            p.posicionar(ex.heroi.coluna, ex.heroi.linha)
            vibrar(40)
            abrirConversa(null, m.paradas[i].falas.map { falaNoMapa(it) }) {
                p.marcos += m.marcoDaParada(i)
                salvar()
            }
        }

        /** A missão que a crônica está contando na chegada. */
        private var chegando: Missao? = null

        /** Na última página da última fala da crônica, os escondidos da missão saltam para fora. */
        private fun surgirNaHora() {
            val m = chegando ?: return
            val hora = m.chegada.indexOfLast { it.quem == Personagem.NARRADOR }.coerceAtLeast(0)
            if (fala < hora || fala == hora && pagina < telaDaFala().paginas(ap).lastIndex) return
            if (tocaias[m.id]?.surgir() == true) vibrar(60)
        }

        /** A chegada ao lugar: o herói para, a cena conta o que ele vê e pergunta: Lutar ou Agora não. */
        private fun chegarNaMissao(m: Missao) {
            val h = ex.heroi
            h.parar()
            p.posicionar(h.coluna, h.linha)
            vibrar(40)
            tocaias[m.id]?.let {
                it.acordar()
                tela.enquadrar = it.enquadramento(ex.heroi.x, ex.heroi.y)
            }
            val lista = m.chegada.mapIndexed { k, f -> falaNoMapa(f, if (k == m.chegada.lastIndex) ESCOLHAS_DA_CHEGADA else emptyList()) }
            chegando = m
            abrirConversa(null, lista) { escolha ->
                chegando = null
                if (escolha == 0) {
                    clarao { lutarNaMissao(m) }
                } else {
                    desarmadas += m.id
                    tocaias[m.id]?.acalmar()
                    tela.enquadrar = null
                }
            }
        }

        /** O clarão acabou: a luta da missão começa no lugar dela. */
        private fun lutarNaMissao(m: Missao) {
            aoFimDoClarao = null
            ex.pausado = false
            val h = ex.heroi
            p.posicionar(h.coluna, h.linha)
            val l = Luta(m.encontro, m, historia = false)
            lutaDaMissao = l to m
            salvar()
            if (m.principal) passarParaOChefe(l) else passarParaALuta(l, m.nome)
        }

        private fun usar(i: Interesse.DePonto) {
            val pt = i.ponto
            when (pt.tipo) {
                TipoDePonto.CASA -> {
                    p.curar()
                    renovarBandos(p, ex)
                    salvar()
                    ler(i, pt.nome, pt.texto.ifBlank { "Você cochilou na sua cama, com o cheiro do ensopado da vó. Vida e magia cheias." })
                }
                TipoDePonto.LOJA -> sair(NaLoja(Loja(p.regiao)))
                TipoDePonto.ESTALAGEM -> sair(estalagem())
                TipoDePonto.TEMPLO, TipoDePonto.CONVERSA -> conversarCom(i, pt.quem ?: Personagem.AYAME)
                TipoDePonto.TREINO -> sair(Treino())
                TipoDePonto.QUADRO -> sair(quadroDeMissoes())
                TipoDePonto.PLACA, TipoDePonto.MEMORIAL -> ler(i, pt.nome, pt.texto)
                TipoDePonto.BAU -> abrirBau(i)
                TipoDePonto.SAIDA, TipoDePonto.TOCA, TipoDePonto.PASSAGEM -> entrarPor(i)
            }
        }

        private fun abrirBau(i: Interesse.DePonto) {
            val id = i.ponto.id
            if (id in p.marcos) {
                ler(i, "Baú", "Vazio. Alguém já passou por aqui antes: você.")
                return
            }
            val (ouro, pocoes) = PREMIOS_DOS_BAUS[id] ?: premioDoBau(i.ponto)
            p.marcos += id
            p.ouro += ouro
            val cabem = (Progressao.POCOES_MAXIMAS - p.pocoes).coerceAtLeast(0)
            val ganhou = min(pocoes, cabem)
            p.pocoes += ganhou
            salvar()
            vibrar(25)
            val partes = mutableListOf("$ouro de ouro")
            if (ganhou > 0) partes += if (ganhou == 1) "uma poção" else "$ganhou poções"
            val sobra = if (pocoes > ganhou) " A mochila não tem lugar para mais poções." else ""
            // A tampa treme, salta, e o texto só vem quando o achado está na mão do herói.
            achado = Achado(i.ponto, ouro, ganhou)
            ex.pausado = true
            aoChegarOAchado = {
                ler(i, "Baú", "Dentro do baú: ${partes.joinToString(" e ")}.$sobra")
                aoFecharOBau()
            }
        }

        /** Lido o texto, o achado entra na mochila, e o herói continua virado para quem joga. */
        private fun aoFecharOBau() {
            aoTerminar = {
                achado?.guardar()
                ex.heroi.direcao = Direcao.BAIXO
            }
        }

        /** O que há num baú das outras regiões: o ouro segue o nível dos monstros da área, com uma poção em cada dois. */
        private fun premioDoBau(pt: Ponto): Pair<Int, Int> {
            val nivel = ex.mapa.zonaDe(pt.pisoColuna, pt.pisoLinha)?.niveis?.last ?: p.regiao.niveis.first
            return Progressao.ouroDaMissao(nivel, principal = false) to pt.id.length % 2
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
        val falanteAgora: String? get() = falas.getOrNull(fala)?.falante
        val escolhasAgora: List<String> get() = falas.getOrNull(fala)?.escolhas ?: emptyList()

        fun alvoAgora(): AlvoDaMissao? {
            conferirMissoes()
            return alvoDaMissao()
        }

        fun baloesAgora(): Map<Personagem, Char> {
            conferirMissoes()
            return baloes
        }
    }

    // ---- A estalagem e o quadro de missões -------------------------------------------------------

    private fun estalagem(sel: Int = 0): Modo {
        val p = partida!!
        return Menu("estalagem", sel = sel, aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                if (p.regiao.temCidade) "Estalagem" else "Fogueira",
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

    /** Uma linha da lista de missões: a missão (null: a história), o item e o rótulo do botão do celular. */
    private class LinhaDeMissao(val missao: Missao?, val item: ItemDaLista, val botao: String)

    /**
     * As missões que ainda têm o que fazer, na ordem: a principal, as que esperam a volta, as em curso, os
     * pedidos dos moradores e os avisos. No quadro ([noQuadro]), o aviso se lê (Ler); o resto se segue.
     */
    private fun linhasDeMissoes(p: Partida, noQuadro: Boolean): List<LinhaDeMissao> {
        val todas = Missoes.da(p.regiao).map { it to Missoes.estado(it, p) }
        fun premio(m: Missao): String {
            val xp = if (p.noTeto) "sem XP (teto)" else "${m.experiencia(p.nivel)} XP"
            return "Prêmio: $xp e ${m.ouro} de ouro."
        }
        fun no(e: EstadoDaMissao, filtro: (Missao) -> Boolean) = todas.filter { (m, em) -> em == e && filtro(m) }.map { it.first }
        val linhas = mutableListOf<LinhaDeMissao>()
        Enredo.objetivo(p.passo)?.let { o ->
            val nivel = o.nivel?.let { "Recomendado: nível $it. " } ?: ""
            linhas += LinhaDeMissao(null, ItemDaLista(o.nome, Interface.ALERTA, "HISTÓRIA", nivel + o.dica), "Seguir")
        }
        for (m in no(EstadoDaMissao.ACEITA) { it.principal }) {
            val texto = "Recomendado: nível ${m.nivel}. ${premio(m)} ${m.descricao}"
            linhas += LinhaDeMissao(m, ItemDaLista(m.nome, Interface.ALERTA, "PRINCIPAL", texto), "Seguir")
        }
        for (m in no(EstadoDaMissao.VENCIDA) { true }) {
            val texto = "Volte e conte para ${m.quemPede?.nome}. Tem um presente esperando por você."
            linhas += LinhaDeMissao(m, ItemDaLista(m.nome, Interface.ENTREGA, "VOLTE", texto), "Seguir")
        }
        for (m in no(EstadoDaMissao.ACEITA) { !it.principal }) {
            val agora = m.paradaDeAgora(p.marcos)?.let { m.paradas[it].dica } ?: "Vá até ${m.lugar}."
            linhas += LinhaDeMissao(m, ItemDaLista(m.nome, Interface.SETA_DIREITA, "EM CURSO", "$agora ${premio(m)}"), "Seguir")
        }
        for (m in no(EstadoDaMissao.DISPONIVEL) { !it.aviso }) {
            val texto = "Fale com ${m.quemPede?.nome}. ${premio(m)} ${m.descricao}"
            linhas += LinhaDeMissao(m, ItemDaLista(m.nome, Interface.PEDIDO, "NV ${m.nivel}", texto), "Seguir")
        }
        for (m in no(EstadoDaMissao.DISPONIVEL) { it.aviso }) {
            val texto = "NV ${m.nivel}. ${premio(m)} ${m.descricao}"
            linhas += LinhaDeMissao(m, ItemDaLista(m.nome, Interface.ALERTA, "AVISO", texto), if (noQuadro) "Ler" else "Seguir")
        }
        return linhas
    }

    /**
     * O quadro de missões: o que a região pede agora. O aviso se lê ali (e se aceita no mapa); a missão de um
     * morador se segue (a seta leva até quem pede). Missão feita sai do quadro, e as próximas aparecem.
     */
    private fun quadroDeMissoes(): Modo {
        val p = partida!!
        val linhas = linhasDeMissoes(p, noQuadro = true)
        return Menu("missoes", tocarEscolhe = false, aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Quadro de missões",
                linhas.map { it.item } + ItemDaLista("Voltar", Interface.SETA_DIREITA, descricao = "Novos pedidos aparecem quando você ajuda o povo e sobe de nível."),
                s, texto = if (linhas.isEmpty()) "Nenhum pedido por agora. Volte mais tarde." else "",
                botao = linhas.getOrNull(s)?.botao ?: "Voltar", ouro = p.ouro,
            )
        }) { i -> escolherMissao(linhas.getOrNull(i), noQuadro = true) }
    }

    /** No menu: as missões em andamento, para escolher qual a seta segue. */
    private fun missoesDoMenu(): Modo {
        val p = partida!!
        val linhas = linhasDeMissoes(p, noQuadro = false)
        val seguida = Missoes.seguida(p)
        return Menu("missoes-menu", tocarEscolhe = false, aoVoltar = { modo = menu() }, montar = { s ->
            TelaLista(
                "Missões",
                linhas.map { it.item } + ItemDaLista("Voltar", Interface.SETA_DIREITA, descricao = "Voltar para o menu."),
                s,
                texto = (seguida?.nome ?: Enredo.objetivo(p.passo)?.nome)?.let { "A seta segue: $it." }
                    ?: "Nenhuma missão agora. Procure quem tem um pedido.",
                botao = if (s < linhas.size) "Seguir" else "Voltar", ouro = p.ouro,
            )
        }) { i ->
            val l = linhas.getOrNull(i)
            if (l == null) modo = menu() else escolherMissao(l, noQuadro = false)
        }
    }

    /** Escolheu uma missão da lista: o aviso do quadro abre no mapa; as outras passam a ser seguidas. */
    private fun escolherMissao(l: LinhaDeMissao?, noQuadro: Boolean) {
        val p = partida!!
        if (l == null) {
            irParaOMapa()
            return
        }
        val m = l.missao
        if (m == null) {
            p.seguida = Missoes.HISTORIA
            salvar()
            irParaOMapa()
            Enredo.objetivo(p.passo)?.let { avisar(it.dica) }
            return
        }
        if (noQuadro && m.aviso && Missoes.estado(m, p) == EstadoDaMissao.DISPONIVEL) {
            val e = explorando()
            modo = e
            e.lerAviso(m)
            return
        }
        p.seguida = m.id
        salvar()
        irParaOMapa()
        avisar("Seguindo: ${m.nome}.")
    }

    // ---- O menu, a mochila e o status ------------------------------------------------------------

    private fun menu(): Modo {
        val p = partida!!
        val cidades = destinosDaViagem(p)
        return Menu("menu", aoVoltar = { irParaOMapa() }, montar = { s ->
            TelaLista(
                "Menu",
                listOf(
                    ItemDaLista("Continuar", Interface.SETA_DIREITA),
                    ItemDaLista("Missões", Interface.PEDIDO, descricao = "Escolha a missão que a seta segue."),
                    ItemDaLista("Viajar", Interface.CASA, descricao = oQueFaltaParaViajar(p, cidades) ?: "A carroça da Dona Berta leva o grupo a outra cidade.", ativo = cidades.isNotEmpty()),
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
                1 -> modo = missoesDoMenu()
                2 -> if (cidades.isEmpty()) avisar(oQueFaltaParaViajar(p, cidades) ?: "Nenhum lugar para ir.") else modo = viagem(cidades)
                3 -> modo = mochila()
                4 -> modo = status()
                5 -> {
                    vibracao = !vibracao
                    p.vibracao = vibracao
                    salvar()
                    vibrar(40)
                }
                else -> modo = titulo(abertura = false)
            }
        }
    }

    /**
     * As cidades a que a carroça da Dona Berta leva: as que o herói já conhece, menos aquela em que ele está. Ela
     * espera lá fora, então não dá para viajar de dentro de um lugar fechado, nem do Reino dos Mortos.
     */
    private fun destinosDaViagem(p: Partida): List<Regiao> {
        if (!p.tem(Companheiro.BERTA) || p.mapa != null || p.regiao.numero > Regiao.CASTELO_DO_ECLIPSE.numero) return emptyList()
        return Regiao.COM_CIDADE.filter { it != p.regiao && it.marcoDaChegada in p.marcos }
    }

    /** Por que não dá para viajar agora; null se dá. */
    private fun oQueFaltaParaViajar(p: Partida, cidades: List<Regiao>): String? = when {
        cidades.isNotEmpty() -> null
        !p.tem(Companheiro.BERTA) -> "Só a pé, por enquanto: alguém com uma carroça ajudaria."
        p.mapa != null -> "A carroça ficou lá fora."
        else -> "A carroça não chega até aqui."
    }

    /** A viagem de carroça: escolhe a cidade, e o grupo chega à praça dela. */
    private fun viagem(cidades: List<Regiao>): Modo {
        val p = partida!!
        return Menu("viagem", aoVoltar = { modo = menu() }, montar = { s ->
            TelaLista(
                "Viajar",
                cidades.map { r -> ItemDaLista(r.cidade, Interface.CASA, "NV ${r.niveis.first}", "${r.nome}. ${r.faixa}.") } +
                    ItemDaLista("Voltar", Interface.SETA_DIREITA),
                s, texto = "A Dona Berta já está nas rédeas. Aonde vamos?", figura = heroiGrande(),
            )
        }) { i ->
            val r = cidades.getOrNull(i)
            if (r == null) {
                modo = menu()
            } else {
                val mapa = Mapas.daRegiao(r)
                val (c, l) = mapa.ponto("quadro")?.let { it.pisoColuna to it.pisoLinha } ?: mapa.inicio
                p.levarPara(mapa.id, c, l)
                salvar()
                modo = explorando(entrando = true)
                avisar("A carroça da Dona Berta parou na praça. Cheirava a sopa.")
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
        private var dom = 0
        private var guardada: TelaLoja? = null

        private fun tela() = guardada ?: TelaLoja(
            loja, p.aparencia, p.equipamento, p.nivel, p.ouro, secao, grupo, sel, detalhes, dom,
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
                    dom = 0
                }
                is Toque.Girar -> if (chave.grupo == 1) {
                    grupo = (grupo + chave.passos).mod(grupos())
                    sel = 0
                } else {
                    girar(chave.passos)
                    return
                }
                is Toque.Opcao -> sel = chave.indice
                is Toque.Valor -> if (chave.grupo == TelaLoja.GRUPO_DOS_DONS) dom = chave.indice
                Toque.Detalhes -> when {
                    !detalhes -> {
                        detalhes = true
                        dom = 0
                    }
                    tela().item is ItemDeArma && dom < TelaLoja.DONS_DA_ARMA - 1 -> dom++
                    else -> {
                        detalhes = false
                        dom = 0
                    }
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
            // No relógio a página fecha; no celular a fileira fica onde está, para comparar as armas.
            detalhes = false
            if (ap.redondo) dom = 0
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
            if (detalhes) {
                detalhes = false
                dom = 0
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
            // A primeira opção é a da própria arma; as da classe vêm depois.
            return when (espaco) {
                EspacoDaMontagem.SIMPLES -> Habilidades.simples(p.tipo).indexOf(m.simples) + 1
                EspacoDaMontagem.FORTE -> Habilidades.fortes(p.tipo).indexOf(m.forte) + 1
                else -> 0
            }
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
            val arma = p.equipamento.arma?.arma ?: Arma.FORCADO
            // [h] nula é a da própria arma, a primeira da lista.
            val (h, emUso) = when (espaco) {
                EspacoDaMontagem.SIMPLES -> Habilidades.simples(t).getOrNull(sel - 1) to m.simples
                EspacoDaMontagem.FORTE -> Habilidades.fortes(t).getOrNull(sel - 1) to m.forte
                EspacoDaMontagem.ULT -> {
                    avisar("A ult vem da arma: troque a arma para trocar.")
                    return
                }
                EspacoDaMontagem.PEITO -> {
                    avisar("A ativa vem da peça de peito.")
                    return
                }
            }
            when {
                h != null && h.proficiencia > prof -> avisar("Libera na proficiência ${h.proficiencia}.")
                h == emUso -> avisar("Já está na luta.")
                else -> {
                    val nova = if (espaco == EspacoDaMontagem.SIMPLES) Montagem(h, m.forte) else Montagem(m.simples, h)
                    p.montar(t, nova)
                    salvar()
                    val vai = if (espaco == EspacoDaMontagem.SIMPLES) nova.simplesCom(arma) else nova.forteCom(arma)
                    avisar("${vai.nome} vai para a luta.")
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
    val opcoes: List<String> get() = when (val m = modo) {
        is Menu -> m.tela().itens.map { it.texto }
        is EscolhaDaClasse -> m.opcoes
        else -> emptyList()
    }

    /** A opção marcada na lista de agora; -1 nas outras telas. */
    val marcada: Int get() = when (val m = modo) {
        is Menu -> m.sel
        is EscolhaDaClasse -> m.cena.sel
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

    /** No mapa, falando: quem fala (o nome na etiqueta) e as escolhas da fala de agora. */
    val falanteNoMapa: String? get() = (modo as? Explorando)?.falanteAgora
    val escolhasNoMapa: List<String> get() = (modo as? Explorando)?.escolhasAgora ?: emptyList()

    /** No mapa, se a fala de agora está na página das escolhas. */
    val perguntaNoMapa: Boolean get() = (modo as? Explorando)?.naPergunta() == true

    /** No mapa: anda até o tile ([c], [l]) (como tocar no chão). */
    fun andarAte(c: Int, l: Int) = (modo as? Explorando)?.ex?.andarAte(c, l) ?: error("Fora do mapa: ${modo.nome}")

    /** No mapa: para onde a seta da missão aponta, e quem tem um balão em cima (calculados agora). */
    internal val alvoNoMapa: AlvoDaMissao? get() = (modo as? Explorando)?.alvoAgora()
    internal val baloesNoMapa: Map<Personagem, Char> get() = (modo as? Explorando)?.baloesAgora() ?: emptyMap()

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

    /** Na luta: o mapa em que ela acontece (o de fora da região, ou a Toca). */
    internal val mapaDaLuta: MapaRegiao? get() = (modo as? Luta)?.encontro?.mapa

    /** Na conversa: a cena, a fala de agora e se ela está esperando a escolha. */
    internal val cenaAgora: String? get() = (modo as? Conversa)?.cenaAtual
    internal val falaAgora: Fala? get() = (modo as? Conversa)?.falaAtual
    internal val esperandoEscolha: Boolean get() = (modo as? Conversa)?.naPergunta() == true

    /** Na conversa (na história ou no mapa): a página de agora já se escreveu inteira, com as escolhas; o próximo toque passa dela. */
    val paginaPronta: Boolean get() = (modo as? Conversa)?.pronta() ?: (modo as? Explorando)?.pronta() ?: true

    /** Na conversa da história: a cena, com o palco e a câmera. */
    internal val cenaViva: CenaViva? get() = (modo as? Conversa)?.viva

    /** Na conversa: ainda no cartão do capítulo ou na abertura, antes da primeira letra. */
    val falaPorEscrever: Boolean get() = (modo as? Conversa)?.comecou == false

    /** Na conversa: na resposta de quem recusou, fora da cena principal. */
    val falaDoDesvio: Boolean get() = (modo as? Conversa)?.noDesvio == true

    /** Na conversa: se um toque agora acaba a cena (para os filmes da passagem de tela). */
    val naUltimaFala: Boolean get() = (modo as? Conversa)?.naUltimaFala() == true

    companion object {
        /** O nome do jogo, por enquanto a sugestão do plano. */
        const val TITULO_DO_JOGO = "Crônica dos Selos"

        /** Na escolha da classe, o anel anda uma arma a cada tantos pixels de dedo arrastado. */
        const val PASSO_DO_DEDO = 26

        /** Pixels lógicos que o dedo anda antes de o toque virar arrasto. */
        const val ARRASTO = 6

        /** O identificador do dedo de [tocar]. */
        const val TOQUE = 1000

        /** Quanto tempo o aviso fica na tela. */
        const val DURACAO_DO_AVISO = 2f

        /** A que distância (em pixels) os monstros de uma missão, à vista, percebem o herói. */
        const val VISTO_PELOS_MONSTROS = 34f

        /** As escolhas na última fala de um pedido e na chegada ao lugar da missão. */
        val ESCOLHAS_DO_PEDIDO = listOf("Aceitar", "Agora não")
        val ESCOLHAS_DA_CHEGADA = listOf("Lutar", "Agora não")

        /** As escolhas na porta de um lugar perigoso da história. */
        val ESCOLHAS_DA_HISTORIA = listOf("Entrar", "Agora não")

        /** Segundos entre a última letra e a hora em que as escolhas valem: um toque apressado não responde sem querer. */
        const val ESPERA_DAS_ESCOLHAS = 0.25f

        /** Segundos em que a caixa de uma conversa no mapa abre, antes da primeira letra. */
        const val ABRE_A_CAIXA = 0.16f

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
            "bau.toca" to (150 to 1),
        )

        /** Segundos da tela escurecendo numa passagem (a boca da Toca), e o mesmo clareando do outro lado. */
        const val DURACAO_DA_PASSAGEM = 0.45f

        /** Os passos da história em que a tela de antes queima: o ataque a Vila Aurora. */
        val CENAS_EM_CHAMAS = setOf("ataque", "rei")

        /** O vermelho dos chefes e das lutas perigosas demais. */
        val CORES_DO_CHEFE = intArrayOf(0x14040A, 0x5A0C1C, 0xB01C2C, 0xF85048, 0xFFE0D0).map { Cor.rgb(it) }.toIntArray()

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
        TipoDeArma.GRIMORIO -> "Maldições, dreno de vida e dano contínuo."
    }
}
