package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.arte.ruidoF
import io.github.filipe00x.rpg.combate.AnelDoGolpe
import io.github.filipe00x.rpg.combate.Aparo
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Corda
import io.github.filipe00x.rpg.combate.Cravada
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Esquiva
import io.github.filipe00x.rpg.combate.Estado
import io.github.filipe00x.rpg.combate.Execucao
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.Incendio
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.JeitoDaPancada
import io.github.filipe00x.rpg.combate.Municao
import io.github.filipe00x.rpg.combate.Pancada
import io.github.filipe00x.rpg.combate.Paridade
import io.github.filipe00x.rpg.combate.Particulas
import io.github.filipe00x.rpg.combate.TipoDeNumero
import io.github.filipe00x.rpg.combate.TipoDeParticula
import io.github.filipe00x.rpg.combate.TipoDeTiro
import io.github.filipe00x.rpg.combate.Tiro
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fonte
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.jogo.Quadro
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Uma habilidade num botão da luta: o nome e o ícone. */
class HabilidadeNoBotao(val nome: String, val icone: Sprite)

/**
 * Onde ficam os botões da luta no relógio, no arco de baixo: a simples e a forte à esquerda, a esquiva no
 * meio, a ult e a do peito à direita. A poção, pequena, sobe para a ponta de baixo da barra de vida; sem
 * armadura no peito, ela fica no lugar dele. Em pixels da interface; [raio] é o do botão comum.
 */
internal class BotoesDoRelogio(ap: Aparelho) {
    private val r = ap.largura / 2
    private val cx = ap.centroX
    private val cy = ap.centroY
    private val raioDoArco = r * 78 / 100
    val raio = (r * 0.165f).roundToInt()

    private fun posicao(angulo: Float, raio: Int = raioDoArco): Pair<Int, Int> {
        val a = angulo * 0.017453292f
        return (cx + cos(a) * raio).roundToInt() to (cy + sin(a) * raio).roundToInt()
    }

    val simples = posicao(150f)
    val forte = posicao(120f)
    val esquiva = posicao(90f)
    val ult = posicao(60f)
    val peito = posicao(30f)
    val pocao = posicao(172f, r * 84 / 100)

    /** A poção é menor que os outros botões. */
    val raioDaPocao = raio - 5
}

/** Altura do painel de baixo na luta do celular: a ficha e os controles. */
internal const val PAINEL_DA_LUTA = 158

/**
 * A luta no terreno. Não existe uma tela de batalha separada: os monstros andam no mapa da região e a
 * luta começa ali mesmo, com a câmera afastada para mostrar o terreno em volta.
 *
 * A tela tem duas camadas. O **mundo** tem o mapa, a zona da luta, os avisos no chão, o fogo, os monstros, o
 * herói e os efeitos ([desenharMundo]), na escala da luta ([Aparelho.escalaDaLuta]): no celular, a câmera chega
 * bem mais perto que no mapa. A **interface** ([desenhar]), transparente, vai por cima, na escala de sempre: as
 * barras dos monstros, os números, a vida, a magia, o combo e os botões.
 *
 * A câmera fica parada, com a zona da luta inteira na tela (veja [centroDaZona]): ninguém sai dela.
 *
 * O herói anda com o direcional (no relógio, tocando no chão) e ataca sozinho o monstro mais perto, ou o
 * que o jogador tocar. Os botões usam a simples, a forte, a ult (com a barra de energia na borda), a
 * esquiva (com 5 cargas), a habilidade do peito ([peito], só com uma armadura no peito) e a poção.
 */
class TelaLuta(
    val batalha: Batalha,
    val aparencia: Aparencia,
    val equipamento: Equipamento,
    val classe: String,
    val simples: HabilidadeNoBotao,
    val forte: HabilidadeNoBotao,
    val ult: HabilidadeNoBotao,
    val peito: HabilidadeNoBotao? = null,
    /** O ponto do mapa que fica no meio da câmera no começo: o herói, normalmente. */
    focoX: Float = batalha.heroi.x,
    focoY: Float = batalha.heroi.y,
    /** A tela treme nos golpes fortes (o jogador pode desligar nas opções). */
    var tremorDaTela: Boolean = true,
) {
    /**
     * O ponto do mapa no meio da câmera no começo. Em [ABERTURA_DA_ZONA] s, ela vai dali até mostrar a zona
     * inteira, no lugar dela na tela (veja [centroDaZona]), e para: a luta toda cabe na tela.
     */
    val focoX = focoX
    val focoY = focoY

    /** Quantos níveis a vitória dá: o jogo conta ao fim da luta, e a janela da vitória mostra "+1 NV". */
    var niveisGanhos = 0

    /** Anda a tela [segundos]: o tremor, a direção em que o herói anda e as barras de vida que escorrem. */
    fun acompanhar(segundos: Float) {
        val dx = h.x - antesX
        val dy = h.y - antesY
        if (dx * dx + dy * dy > 0.01f) {
            andouX = dx
            andouY = dy
        }
        antesX = h.x
        antesY = h.y
        // O tremor: uma direção sorteada a cada quadro, com a sorte da tela (a da luta não muda).
        val forca = if (tremorDaTela) batalha.forcaDoTremor else 0f
        if (forca >= 0.5f) {
            val a = sorteDaTela.nextFloat() * 2f * PI.toFloat()
            tremorX = (cos(a) * forca).roundToInt()
            tremorY = (sin(a) * forca).roundToInt()
        } else {
            tremorX = 0
            tremorY = 0
        }
        lutador.acompanhar(segundos)
        // O chão responde a cada passo: poeira, folhinhas, pegadas.
        if (h.vivo) passos.andou(h, h.x, h.y, if (abs(dx) > abs(dy)) (if (dx < 0f) Direcao.ESQUERDA else Direcao.DIREITA) else if (dy < 0f) Direcao.CIMA else Direcao.BAIXO, t)
        for (m in batalha.inimigos) if (m.vivo && !m.especie.voa) passos.andou(m, m.x, m.y, if (m.esquerda) Direcao.ESQUERDA else Direcao.DIREITA, t)
        corpoNaTela.passar(segundos)
        val u = batalha.ults
        if (u.comecouEm != aberturaDe) {
            aberturaDe = u.comecouEm
            abertura.comecar()
        }
        // Quem mira precisa ver o chão: a faixa sai na hora.
        if (u.carregando && u.mirou) abertura.sair(batalha.relogio - u.comecouEm)
        vidaDoHeroi.passo(fracao(h.vida, h.vidaMax), segundos)
        val alvo = batalha.alvo
        if (alvo !== alvoDaBarra) {
            alvoDaBarra = alvo
            vidaDoAlvo.zerar()
        }
        if (alvo != null) vidaDoAlvo.passo(fracao(alvo.vida, alvo.vidaMax), segundos)
    }

    private val sorteDaTela = Random(7)
    private var tremorX = 0
    private var tremorY = 0

    /** Onde o herói estava no quadro de antes e o último passo dele (o polegar do direcional vai junto). */
    private var antesX = h.x
    private var antesY = h.y
    private var andouX = 0f
    private var andouY = 0f

    /**
     * A vida que uma barra mostra: quando cai, o pedaço perdido fica branco [ESPERA_DA_VIDA] s e escorre em
     * [ESCORRE] s até a vida de verdade.
     */
    private class VidaQueEscorre {
        var mostrada = -1f
            private set
        private var ultima = -1f
        private var espera = 0f
        private var rapidez = 0f

        fun zerar() {
            mostrada = -1f
            ultima = -1f
        }

        fun passo(atual: Float, dt: Float) {
            if (mostrada < 0f || atual >= mostrada) {
                mostrada = atual
                ultima = atual
                return
            }
            // Outro golpe: o branco espera de novo.
            if (atual < ultima) {
                espera = ESPERA_DA_VIDA
                rapidez = 0f
            }
            ultima = atual
            if (espera > 0f) {
                espera -= dt
                return
            }
            if (rapidez == 0f) rapidez = (mostrada - atual) / ESCORRE
            mostrada = maxOf(atual, mostrada - rapidez * dt)
        }
    }

    /** A vista do quadro que está sendo desenhado (o escurecido de fora da arena usa a câmera dela). */
    private var vistaDeAgora: Vista? = null

    private val vidaDoHeroi = VidaQueEscorre()
    private val vidaDoAlvo = VidaQueEscorre()
    private var alvoDaBarra: Inimigo? = null

    private val h get() = batalha.heroi

    /** O herói em movimento: a pose de cada instante, com o corpo, a mão e a arma de verdade. */
    private val lutador = HeroiNaLuta(batalha, aparencia, equipamento)

    /** O que prende cada um ao chão: as sombras, a grama na frente das botas, as pegadas e a poeira dos passos. */
    private val noChao = NoChaoDoMapa(batalha.mapa)
    private val passos = PassosNoChao(batalha.mapa)

    /** O golpe normal quadro a quadro: o que acende na arma, os rastros, os tiros e os efeitos das armas. */
    private val golpesNaTela = GolpesNaTela(batalha, lutador, noChao)

    /** A ult quadro a quadro: a carga, a forma no chão, o disparo, o que fica depois e os reforços. */
    private val ultsNaTela = UltsNaTela(batalha) { m -> Bichos.de(m.especie).altura }

    /** O nome da habilidade que acabou de sair. */
    private val nomeDaHabilidade = NomeDaHabilidade(batalha) { ultsNaTela.tons(it) }

    /** A abertura da ult: a faixa com o herói gigante e o nome do golpe, na interface. */
    private val abertura = AberturaDaUlt(aparencia, equipamento, batalha.ults.ult, ultsNaTela.cores)
    private var aberturaDe = -1f

    /**
     * No celular, o dedo que mira a ult, arrastado a partir do botão dela (na interface), ou null. Na volta ao
     * botão, a mira vira "cancelar".
     */
    var miraDoDedo: Pair<Int, Int>? = null
    private val t get() = batalha.tempo

    /** O mapa também vive durante a luta: o vento nas copas, a água, os fogos. */
    private val vida = VidaDoMapa(batalha.mapa)
    private val iluminacao = Iluminacao(batalha.mapa)

    // ---- A vista: onde o mapa aparece e a câmera ------------------------------------------------

    /** A área da camada do mundo em que o mapa aparece, a partir do canto de cima à esquerda, e a câmera dela. */
    private class Vista(val largura: Int, val altura: Int, val camera: Camera, private val ap: Aparelho) {
        /** Do mapa para a camada do mundo. */
        fun xNoMundo(mx: Float) = mx.roundToInt() - camera.esquerda
        fun yNoMundo(my: Float) = my.roundToInt() - camera.topo

        /** Da camada do mundo para a interface. */
        fun xNaTela(xm: Int) = ap.xNaTela(xm, ap.escalaDaLuta)
        fun yNaTela(ym: Int) = ap.yNaTela(ym, ap.escalaDaLuta)
    }

    /** Onde começa o painel de baixo do celular, na interface. */
    private fun yDoPainel(ap: Aparelho) = ap.altura - ap.margemBase - PAINEL_DA_LUTA

    private fun vista(ap: Aparelho): Vista {
        val largura = ap.larguraEm(ap.escalaDaLuta)
        // No celular, o painel tapa o pé da tela: o mapa só vai até ele.
        val altura = if (ap.redondo) ap.alturaEm(ap.escalaDaLuta) else ap.yNoMundo(yDoPainel(ap), ap.escalaDaLuta) + 1
        // A câmera fica parada, com o centro da zona no lugar dele na tela. No começo, ela vem de onde estava no
        // mapa (com o herói no meio; no relógio, um pouco acima, por causa dos botões).
        val (cx, cy) = centroDaZona(ap)
        val esquerdaDaZona = batalha.zonaX - cx + escorregao(cx)
        val topoDaZona = batalha.zonaY - cy - subidaPeloChefe(ap, cy)
        val esquerdaDoComeco = focoX - largura / 2f
        val topoDoComeco = focoY - (if (ap.redondo) altura * 44 / 100 else altura / 2)
        val f = (batalha.relogio / ABERTURA_DA_ZONA).coerceIn(0f, 1f)
        val k = 1f - (1f - f) * (1f - f)
        var esquerda = (esquerdaDoComeco + (esquerdaDaZona - esquerdaDoComeco) * k).roundToInt()
        var topo = (topoDoComeco + (topoDaZona - topoDoComeco) * k).roundToInt()
        // O tremor e o chute da câmera (nada disso, se o jogador desligou o tremor).
        if (tremorDaTela) {
            esquerda += tremorX - batalha.chuteX.roundToInt()
            topo += tremorY - batalha.chuteY.roundToInt()
        }
        return Vista(largura, altura, Camera(esquerda, topo), ap)
    }

    private var escorrega = 0f
    private var escorregaEm = 0f

    /**
     * Com a câmera perto (no celular), quem chega na beira da zona encosta na beira da tela: a câmera escorrega para o
     * lado dele, só o que falta para o herói e o alvo aparecerem inteiros, e volta sozinha. Na ult, ela vai com o herói,
     * um pouco adiante dele, para a cena caber inteira. [cx] é metade da largura da vista.
     */
    private fun escorregao(cx: Float): Float {
        if (ultsNaTela.seguraACamera) return escorrega.also { escorregaEm = batalha.relogio }
        val alvo = batalha.alvo?.takeIf { it.vivo }?.x ?: h.x
        val esquerda = minOf(h.x, alvo) - batalha.zonaX - FOLGA_DO_LADO
        val direita = maxOf(h.x, alvo) - batalha.zonaX + FOLGA_DO_LADO
        val de = direita - cx
        val ate = esquerda + cx
        val adiante = ultsNaTela.adiante
        val falta = when {
            adiante != null -> (h.x - batalha.zonaX + adiante).coerceIn(-NA_CENA_DA_ULT, NA_CENA_DA_ULT)
            de > ate -> (de + ate) / 2f
            else -> 0f.coerceIn(de, ate)
        }
        val passou = (batalha.relogio - escorregaEm).coerceIn(0f, 0.1f)
        escorregaEm = batalha.relogio
        escorrega += (falta - escorrega) * (passou * 6f).coerceAtMost(1f)
        return escorrega
    }

    private var subida = 0f
    private var subidaEm = 0f

    /**
     * Um chefe alto, lá em cima na zona, ficaria com a cabeça embaixo da caixa do alvo (e, no celular, da contagem):
     * a câmera sobe devagar, só o que falta para ele aparecer, e desce quando ele desce. [cy] é onde o centro da zona
     * fica sem isso.
     */
    private fun subidaPeloChefe(ap: Aparelho, cy: Float): Float {
        if (ultsNaTela.seguraACamera) return subida.also { subidaEm = batalha.relogio }
        val fimDoAlvo = if (ap.redondo) FIM_DO_ALVO_NO_RELOGIO else ap.margemTopo + Aparelho.TOPO_DA_LUTA
        val livre = ap.yNoMundo(fimDoAlvo, ap.escalaDaLuta).toFloat()
        var falta = 0f
        for (m in batalha.inimigos) {
            val alto = Bichos.de(m.especie).altura
            if (!m.vivo || alto <= CABECA) continue
            falta = maxOf(falta, livre - (cy + m.y - m.altura - alto - batalha.zonaY))
        }
        // A cena da ult sobe bem mais que o herói: com ele no alto da zona, a câmera sobe também.
        if (ultsNaTela.adiante != null) falta = maxOf(falta, (batalha.zonaY - h.y) * 0.5f)
        val passou = (batalha.relogio - subidaEm).coerceIn(0f, 0.1f)
        subidaEm = batalha.relogio
        subida += (falta.coerceAtMost(SUBIDA_MAXIMA) - subida) * (passou * 4f).coerceAtMost(1f)
        return subida
    }

    /**
     * As duas camadas juntas, no tamanho físico da tela ([Aparelho.larguraPx]×[Aparelho.alturaPx]): o
     * mundo ampliado [Aparelho.escalaDaLuta] vezes e, por cima, a interface ampliada [Aparelho.escala]
     * vezes. É o que a plataforma mostra.
     */
    fun compor(ap: Aparelho): Imagem {
        val em = ap.escalaDaLuta
        val mundo = Imagem(ap.larguraEm(em), ap.alturaEm(em))
        val luz = CamadaDeLuz(mundo.largura, mundo.altura)
        desenharMundo(Pincel(mundo).also { it.luz = luz }, ap)
        luz.fechar()
        val interfaceDaLuta = Imagem(ap.largura, ap.altura)
        desenhar(Pincel(interfaceDaLuta, camada = true), ap)
        val q = Quadro(mundo, interfaceDaLuta, em, luz)
        val saida = Imagem(ap.larguraPx, ap.alturaPx)
        for (y in 0 until ap.alturaPx) for (x in 0 until ap.larguraPx) saida[x, y] = q.cor(ap, x, y)
        return saida
    }

    // ---- O mundo --------------------------------------------------------------------------------

    /**
     * Desenha a camada do mundo com a câmera de agora (o mapa, a zona, os avisos, quem luta e os efeitos), numa imagem
     * do tamanho da tela na escala da luta ([Aparelho.escalaDaLuta]).
     */
    fun desenharMundo(p: Pincel, ap: Aparelho) {
        val v = vista(ap)
        vistaDeAgora = v
        ultsNaTela.olhar(v.camera.esquerda, v.camera.topo, v.largura, v.altura)
        val impacto = if (tremorDaTela) ultsNaTela.quadroDeImpacto() else null
        ultsNaTela.passouOQuadro()
        p.luz?.let { if (impacto == null) iluminar(it, v) else it.comecar(v.camera.esquerda, v.camera.topo) }
        if (impacto != null) {
            p.recortado(0, 0, v.largura, v.altura) { quadroDeImpacto(p, v, impacto.first, impacto.second) }
            return
        }
        VistaDoMapa.desenhar(
            p, batalha.mapa, 0, 0, v.largura, v.altura, v.camera, heroi = null,
            noChao = { q -> chao(q) }, atores = atores(p), porCima = { q -> porCima(q) },
            trocar = { o -> vida.aoVento(o, t) },
            tempo = t, arredores = true,
        )
        ultsNaTela.rachadura()?.let { (y, d) -> rachar(p, v, v.yNoMundo(y), d) }
        // O clarão da ult: a vista inteira pisca na cor dela (mais fraco sem o tremor).
        p.recortado(0, 0, v.largura, v.altura) { ultsNaTela.clarao(p, 0, 0, v.largura, v.altura, suave = !tremorDaTela) }
        // A ult carregando: o mundo escurece e para; por cima do escuro, a forma da ult no chão, as marcas de
        // perigo, quem vai ser pego (piscando) e o herói aceso na cor dela.
        if (batalha.ults.carregando) {
            p.recortado(0, 0, v.largura, v.altura) {
                val (hx, hy, altura) = ondeEstaOHeroi()
                ultsNaTela.escurecer(p, 0, 0, v.largura, v.altura, v.xNoMundo(hx), v.yNoMundo(hy - altura) - 10)
                p.deslocado(-v.camera.esquerda, -v.camera.topo) { cargaDaUlt(p) }
            }
        }
    }

    /** Por cima do escuro da carga, nas coordenadas do mapa. */
    private fun cargaDaUlt(p: Pincel) {
        val (hx, hy, altura) = ondeEstaOHeroi()
        val x = hx.roundToInt()
        val y = (hy - altura).roundToInt()
        p.brilhando(BRILHO_DA_INVOCACAO) { ultsNaTela.invocarAtras(p, x, y) }
        ultsNaTela.previa(p)
        for (a in batalha.avisos) bordaDoAviso(p, a)
        val pisca = (batalha.relogio * 15f).toInt() % 2 == 0
        for (m in batalha.ults.pegos.sortedBy { it.y }) {
            if (!m.vivo) continue
            if (pisca) contorno(p, figuraDo(m), m.x.roundToInt(), (m.y - m.altura).roundToInt() - Bichos.saltinho(m), m.esquerda, Paleta.BRANCO)
            monstro(p, m, solto = true)
        }
        ultsNaTela.atrasDoHeroi(p, x, y)
        val pose = lutador.pose()
        contorno(p, lutador.figura(pose), lutador.xDo(pose, x), lutador.yDo(pose, y), h.esquerda, ultsNaTela.cores[if (pisca) 4 else 3])
        heroi(p, solto = true)
        ultsNaTela.naFrenteDoHeroi(p, x, y)
        p.brilhando(BRILHO_DA_INVOCACAO) { ultsNaTela.invocarNaFrente(p, x, y) }
    }

    /**
     * O quadro de impacto: na pancada principal da ult, a tela vira duas cores por um instante, com as linhas que saem dela
     * e quem luta em silhueta. [qual] 1: figuras pretas no claro; 2: figuras acesas no escuro.
     */
    private fun quadroDeImpacto(p: Pincel, v: Vista, qual: Int, e: ImpactoDaUlt) {
        val cs = ultsNaTela.cores
        val fundo = if (qual == 1) Cor.misturar(cs[4], Paleta.BRANCO, 0.5f) else Cor.misturar(cs[0], Paleta.PRETO, 0.5f)
        val figura = if (qual == 1) Cor.misturar(cs[0], Paleta.PRETO, 0.6f) else cs[4]
        p.retangulo(0, 0, v.largura, v.altura, fundo)
        val meio = if (e.comprimento > 0f) e.comprimento * 0.5f else 0f
        val x = v.xNoMundo(e.x + cos(e.angulo) * meio)
        val y = v.yNoMundo(e.y - 8f + sin(e.angulo) * meio * Aviso.ACHATAMENTO)
        Cinema.linhasDeAcao(p, x, y, v.largura, v.altura, qual + 4, 1f, if (qual == 1) cs[1] else cs[3])
        val raio = if (e.comprimento > 0f) 44f else e.raio * (if (qual == 1) 1.5f else 1.15f)
        Gigantes.estrelao(p, x.toFloat(), y.toFloat(), raio, 13, qual * 0.4f, if (qual == 1) Paleta.BRANCO else cs[4], if (qual == 1) cs[3] else cs[2])
        p.deslocado(-v.camera.esquerda, -v.camera.topo) {
            for (m in batalha.inimigos.sortedBy { it.y }) {
                if (m.vivo) figuraDo(m).desenhar(p, m.x.roundToInt(), (m.y - m.altura).roundToInt() - Bichos.saltinho(m), m.esquerda, figura)
            }
            val (hx, hy, altura) = ondeEstaOHeroi()
            val pose = lutador.pose()
            lutador.figura(pose).desenhar(p, lutador.xDo(pose, hx.roundToInt()), lutador.yDo(pose, (hy - altura).roundToInt()), h.esquerda, figura)
        }
    }

    /** O corte que atravessa a tela: tudo acima da linha [y] escorrega [d] pixels para um lado, e tudo abaixo, para o outro. */
    private fun rachar(p: Pincel, v: Vista, y: Int, d: Int) {
        val img = p.alvo
        val largura = min(v.largura, img.largura)
        val linha = IntArray(largura)
        for (yy in 0 until min(v.altura, img.altura)) {
            val vai = if (yy < y) d else -d
            for (x in 0 until largura) linha[x] = img[(x - vai).coerceIn(0, largura - 1), yy]
            for (x in 0 until largura) img[x, yy] = linha[x]
        }
    }

    /** O contorno de 1 pixel de [f] na [cor]: a figura pintada nos 4 vizinhos, para ir embaixo da de verdade. */
    private fun contorno(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean, cor: Int) {
        f.desenhar(p, x - 1, y, esquerda, cor)
        f.desenhar(p, x + 1, y, esquerda, cor)
        f.desenhar(p, x, y - 1, esquerda, cor)
        f.desenhar(p, x, y + 1, esquerda, cor)
    }

    /** O que fica rente ao chão, embaixo de todo mundo. */
    private fun chao(p: Pincel) {
        val campo = batalha.campo
        val fogo = campo.fogo
        for (l in 0 until campo.linhas) for (c in 0 until campo.colunas) {
            when {
                fogo.queimado(c, l) -> cinza(p, c, l)
                fogo.queimando(c, l) -> brasa(p, c, l, fogo.aceso(c, l))
            }
        }
        zona(p)
        passos.noChao(p, t)
        lutador.poeira(p, noChao::poeiraDe)
        p.brilhando(if (h.ataque.acende) BRILHO_DOS_GOLPES else 0f) { golpesNaTela.chao(p) }
        p.brilhando(BRILHO_DOS_GOLPES) { ultsNaTela.chao(p) }
        // Os anéis abrem rente ao chão: quem está em pé fica na frente deles.
        for (e in batalha.efeitos) if (noRasDoChao(e)) p.brilhando(luzDo(e)) { if (e is Efeito.Onda) onda(p, e) else golpesNaTela.efeito(p, e) }
        for (a in batalha.avisos) aviso(p, a)
        batalha.alvo?.let { m -> if (m.estado != Estado.DORMINDO) anelDoAlvo(p, m) }
        sombras(p)
    }

    /** O trigo e o arbusto queimados viram cinza, com brasas que se apagam aos poucos. */
    private fun cinza(p: Pincel, c: Int, l: Int) {
        val x0 = c * TILE
        val y0 = l * TILE
        // O arbusto queimado vira um toco preto; o trigo, um chão de cinza.
        for (yy in 0 until TILE) for (xx in 0 until TILE) {
            val r = ruido(x0 + xx, y0 + yy, 7) % 100
            val cor = when {
                r < 45 -> CINZA[0]
                r < 80 -> CINZA[1]
                r < 96 -> CINZA[2]
                else -> CINZA[3]
            }
            p.ponto(x0 + xx, y0 + yy, cor)
        }
        // Brasas: piscam devagar.
        for (i in 0 until 3) {
            val bx = x0 + 2 + ruido(c, l, 11 + i) % (TILE - 4)
            val by = y0 + 2 + ruido(c, l, 21 + i) % (TILE - 4)
            val aceso = sin(t * 3f + i * 2.1f + c) > 0.2f
            if (aceso) p.ponto(bx, by, if (i == 0) BRASA_CLARA else BRASA)
        }
    }

    /** O chão embaixo das chamas: o trigo escurece e brilha laranja. */
    private fun brasa(p: Pincel, c: Int, l: Int, aceso: Float) {
        val x0 = c * TILE
        val y0 = l * TILE
        val forca = (aceso / Incendio.DURACAO).coerceIn(0f, 1f)
        p.filtrar(x0, y0, TILE, TILE) { cor, xx, yy ->
            val q = ruidoF(xx, yy, 5)
            val escurece = 0.25f + 0.55f * forca
            val base = Cor.misturar(cor, CINZA[0], (escurece + q * 0.15f).coerceAtMost(0.9f))
            if (q > 0.82f) Cor.misturar(base, BRASA, 0.7f) else base
        }
    }

    /**
     * A zona agora: o centro e o raio. No começo, ela se abre do herói para fora em [ABERTURA_DA_ZONA] s, junto
     * com a câmera.
     */
    private fun zonaAberta(): Triple<Float, Float, Float> {
        val abre = (batalha.relogio / ABERTURA_DA_ZONA).coerceIn(0f, 1f)
        return Triple(h.x + (batalha.zonaX - h.x) * abre, h.y + (batalha.zonaY - h.y) * abre, batalha.zonaRaio * abre)
    }

    /**
     * A zona da luta: o anel tracejado no chão, sempre à vista. Com o herói a até [AVISO_DA_BORDA] pixels da
     * borda, o trecho mais perto dele (±[TRECHO_DA_BORDA]) fica vermelho e pisca a 4 Hz: dali não passa.
     */
    private fun zona(p: Pincel) {
        val (cx, cy, r) = zonaAberta()
        if (r < 2f) return
        val relogio = batalha.relogio
        val perto = r >= batalha.zonaRaio && batalha.zonaRaio - batalha.distanciaNaZona(h.x, h.y) <= AVISO_DA_BORDA
        val doHeroi = atan2((h.y - cy) / Aviso.ACHATAMENTO, h.x - cx)
        val vermelho = perto && (relogio * 8f).toInt() % 2 == 0
        val cor = Cor.comAlfa(Paleta.TEXTO, 120)
        val passos = (2f * PI.toFloat() * r).toInt()
        for (i in 0 until passos) {
            val a = i.toFloat() / passos * 2f * PI.toFloat()
            // Traços de 6 px, com 4 de vão, que andam devagar.
            if (((i + (relogio * 8f).toInt()) % 10) >= 6) continue
            val x = (cx + cos(a) * r).roundToInt()
            val y = (cy + sin(a) * r * Aviso.ACHATAMENTO).roundToInt()
            val diferenca = abs(((a - doHeroi) % DUAS_PI + DUAS_PI + PI.toFloat()) % DUAS_PI - PI.toFloat())
            p.ponto(x, y, if (vermelho && diferenca <= TRECHO_DA_BORDA) VERMELHO_VIVO else cor)
            p.ponto(x, y + 1, Cor.comAlfa(Paleta.PRETO, 90))
        }
    }

    /**
     * A luz deste quadro: a do mapa, com as lanternas dele; fora da zona, o mundo escurece aos poucos ("fora da arena"), e os
     * tiros e os fogos acendem o chão em volta. As sombras de quem luta são do chão ([sombras]): na luz, elas escureceriam
     * também as botas de quem pisa nelas.
     */
    private fun iluminar(l: CamadaDeLuz, v: Vista) {
        iluminacao.comecar(l, v.camera, v.largura, v.altura, t, vinheta = 0.12f)
        val (hx, hy, altura) = ondeEstaOHeroi()
        val (cx, cy, r) = zonaAberta()
        if (r >= 2f) {
            val w = 1f / r
            val h = 1f / (r * Aviso.ACHATAMENTO)
            l.escurecer(FORA_DA_ARENA) { x, y ->
                val nx = (x - cx) * w
                val ny = (y - cy) * h
                val d = nx * nx + ny * ny
                if (d <= 1f) 0f else minOf(1f, (d - 1f) * 1.7f) * ESCURO_DE_FORA
            }
        }
        iluminacao.acender(l, batalha.mapa.ambientacao.lumes, t)
        // O herói e quem ele enfrenta sempre se veem, mesmo na caverna mais escura.
        if (batalha.mapa.ambientacao.penumbra > 0) {
            l.luz(hx, hy - altura - 10f, 62f, Paleta.BRANCO, 0.9f, 0f)
            for (m in batalha.inimigos) if (m.vivo) l.luz(m.x, m.y - m.altura - 8f, 30f + m.raio, Paleta.BRANCO, 0.55f, 0f)
        }
        // A câmera lenta da esquiva perfeita deixa o mundo azulado.
        if (batalha.azul > 0f) {
            val forca = (batalha.azul / Batalha.DURACAO_DA_LENTIDAO).coerceIn(0f, 1f) * 0.34f
            l.escurecer(Paleta.PRETO) { _, _ -> forca }
            l.clarear(LENTO) { _, _ -> forca }
        }
        val fogo = batalha.campo.fogo
        for ((c, lin) in fogo.focos) l.luz(c * TILE + 8f, lin * TILE + 6f, 30f, BRASA, 0.8f, 0.3f * (fogo.aceso(c, lin) / Incendio.DURACAO).coerceIn(0.3f, 1f))
        // A ult manda na luz enquanto o golpe dela está no ar.
        ultsNaTela.iluminar(l)
    }

    /**
     * Uma marca no chão. Vermelha a que machuca; roxa a que só prende ou deixa lento. O fundo é fraco, a parte
     * que já encheu é mais forte e a borda é clara. Nos últimos 0,2 s a borda pisca branco a cada 2 quadros:
     * é a janela da esquiva perfeita.
     */
    private fun aviso(p: Pincel, a: Aviso) {
        val fundo = if (a.soEfeito) ROXO else VERMELHO
        val vivo = if (a.soEfeito) ROXO_VIVO else VERMELHO_VIVO
        val borda = if (a.falta <= Esquiva.JANELA_PERFEITA && (t * 30f).toInt() % 2 == 0) Paleta.BRANCO else vivo
        when (a) {
            is Aviso.Circulo -> {
                val cx = a.cx.roundToInt()
                val cy = a.cy.roundToInt()
                val rx = a.raio.roundToInt()
                val ry = a.raioY.roundToInt()
                p.elipseCheia(cx, cy, rx, ry, Cor.comAlfa(fundo, 60))
                val gx = (a.raio * a.carga).roundToInt()
                val gy = (a.raioY * a.carga).roundToInt()
                if (gx > 0 && gy > 0) p.elipseCheia(cx, cy, gx, gy, Cor.comAlfa(fundo, 80))
                anel(p, cx, cy, rx, ry, borda)
                if (gx > 2 && gy > 1) anel(p, cx, cy, gx, gy, Cor.comAlfa(vivo, 150))
            }
            is Aviso.Linha -> faixa(p, a, fundo, vivo, borda)
            // O leque e o anel enchem de dentro para fora; a parede, do começo para o fim; o xadrez, aos poucos.
            is Aviso.Leque -> {
                val r = a.raio * a.carga
                area(p, a, fundo, borda) { x, y ->
                    val dx = x - a.cx
                    val dy = (y - a.cy) / Aviso.ACHATAMENTO
                    dx * dx + dy * dy <= r * r
                }
            }
            is Aviso.Anel -> {
                val r = a.raioDentro + (a.raio - a.raioDentro) * a.carga
                area(p, a, fundo, borda) { x, y ->
                    val dx = x - a.cx
                    val dy = (y - a.cy) / Aviso.ACHATAMENTO
                    dx * dx + dy * dy <= r * r
                }
            }
            is Aviso.Parede -> {
                val vx = a.x1 - a.x0
                val vy = a.y1 - a.y0
                val comp2 = (vx * vx + vy * vy).coerceAtLeast(1f)
                area(p, a, fundo, borda) { x, y -> ((x - a.x0) * vx + (y - a.y0) * vy) / comp2 <= a.carga }
            }
            is Aviso.Xadrez -> area(p, a, fundo, borda) { x, y -> limiarBayer(x.toInt(), y.toInt()) < a.carga }
        }
    }

    /** O retângulo em volta da marca, em pixels do mapa: esquerda, topo, direita e baixo. */
    private fun caixa(a: Aviso): FloatArray = when (a) {
        is Aviso.Circulo -> floatArrayOf(a.cx - a.raio, a.cy - a.raioY, a.cx + a.raio, a.cy + a.raioY)
        is Aviso.Linha -> caixaDaFaixa(a.x0, a.y0, a.x1, a.y1, a.largura)
        is Aviso.Parede -> caixaDaFaixa(a.x0, a.y0, a.x1, a.y1, a.largura)
        is Aviso.Leque -> floatArrayOf(a.cx - a.raio, a.cy - a.raio * Aviso.ACHATAMENTO, a.cx + a.raio, a.cy + a.raio * Aviso.ACHATAMENTO)
        is Aviso.Anel -> floatArrayOf(a.cx - a.raio, a.cy - a.raio * Aviso.ACHATAMENTO, a.cx + a.raio, a.cy + a.raio * Aviso.ACHATAMENTO)
        is Aviso.Xadrez -> floatArrayOf(a.cx - a.raio, a.cy - a.raio * Aviso.ACHATAMENTO, a.cx + a.raio, a.cy + a.raio * Aviso.ACHATAMENTO)
    }

    private fun caixaDaFaixa(x0: Float, y0: Float, x1: Float, y1: Float, largura: Float) =
        floatArrayOf(minOf(x0, x1) - largura, minOf(y0, y1) - largura, maxOf(x0, x1) + largura, maxOf(y0, y1) + largura)

    /**
     * Pinta uma marca de qualquer forma, pixel a pixel: o fundo fraco, a parte [cheia] mais forte e a borda.
     * Sem [fundo], só a borda (a marca do golpe que acabou de sair).
     */
    private inline fun area(p: Pincel, a: Aviso, fundo: Int?, borda: Int, cheia: (Float, Float) -> Boolean) {
        val c = caixa(a)
        for (yy in floor(c[1]).toInt() - 1..ceil(c[3]).toInt() + 1) {
            for (xx in floor(c[0]).toInt() - 1..ceil(c[2]).toInt() + 1) {
                val px = xx + 0.5f
                val py = yy + 0.5f
                if (!a.dentro(px, py)) continue
                val naBorda = !a.dentro(px - 1f, py) || !a.dentro(px + 1f, py) || !a.dentro(px, py - 1f) || !a.dentro(px, py + 1f)
                when {
                    naBorda -> p.ponto(xx, yy, borda)
                    fundo == null -> Unit
                    cheia(px, py) -> p.ponto(xx, yy, Cor.comAlfa(fundo, 120))
                    else -> p.ponto(xx, yy, Cor.comAlfa(fundo, 55))
                }
            }
        }
    }

    /** A marca do golpe que acabou de sair: a borda brilha clara um instante e some. */
    private fun marcaDoGolpe(p: Pincel, e: Efeito.Marca) {
        val cor = Cor.comAlfa(if (e.demonio) BRASA else BRILHO_DA_MARCA, (255 * (1f - e.fracao)).toInt().coerceIn(0, 255))
        val a = e.aviso
        if (a is Aviso.Circulo) {
            anel(p, a.cx.roundToInt(), a.cy.roundToInt(), a.raio.roundToInt(), a.raioY.roundToInt(), cor)
        } else {
            area(p, a, null, cor) { _, _ -> false }
        }
    }

    /** Anel elíptico de 1 pixel. */
    private fun anel(p: Pincel, cx: Int, cy: Int, rx: Int, ry: Int, cor: Int, tracejado: Boolean = false) {
        if (rx <= 0 || ry <= 0) return
        for (yy in cy - ry - 1..cy + ry + 1) {
            for (xx in cx - rx - 1..cx + rx + 1) {
                val nx = (xx - cx).toFloat() / rx
                val ny = (yy - cy).toFloat() / ry
                val d = sqrt(nx * nx + ny * ny)
                val passo = 1f / minOf(rx, ry)
                if (d > 1f + passo * 0.5f || d < 1f - passo * 0.9f) continue
                if (tracejado) {
                    val ang = atan2(ny, nx) * 57.29578f + 180f + t * 40f
                    if ((ang / 30f).toInt() % 2 == 1) continue
                }
                p.ponto(xx, yy, cor)
            }
        }
    }

    private fun faixa(p: Pincel, a: Aviso.Linha, fundo: Int, vivo: Int, cor: Int) {
        val vx = a.x1 - a.x0
        val vy = a.y1 - a.y0
        val comp = sqrt(vx * vx + vy * vy).coerceAtLeast(1f)
        val ux = vx / comp
        val uy = vy / comp
        val meia = a.largura / 2f
        val margem = a.largura.toInt() + 1
        val x0 = minOf(a.x0, a.x1).toInt() - margem
        val y0 = minOf(a.y0, a.y1).toInt() - margem
        val x1 = maxOf(a.x0, a.x1).toInt() + margem
        val y1 = maxOf(a.y0, a.y1).toInt() + margem
        for (yy in y0..y1) {
            for (xx in x0..x1) {
                val px = xx + 0.5f - a.x0
                val py = yy + 0.5f - a.y0
                val ao = px * ux + py * uy
                val lado = -px * uy + py * ux
                if (ao < 0f || ao > comp || abs(lado) > meia) continue
                // A linha é cortada na borda da zona.
                if (batalha.distanciaNaZona(xx + 0.5f, yy + 0.5f) > batalha.zonaRaio) continue
                val borda = abs(lado) > meia - 1f || ao > comp - 1f
                // Setas que correm para a frente, mostrando a direção do ataque.
                val seta = ((ao - abs(lado) * 0.8f - t * 60f) % 14f + 14f) % 14f < 2f
                val pixel = when {
                    borda -> cor
                    ao < comp * a.carga -> if (seta) Cor.comAlfa(vivo, 170) else Cor.comAlfa(fundo, 120)
                    else -> if (seta) Cor.comAlfa(fundo, 110) else Cor.comAlfa(fundo, 55)
                }
                p.ponto(xx, yy, pixel)
            }
        }
    }

    /** Anel tracejado dourado no chão, embaixo do alvo, girando devagar. */
    private fun anelDoAlvo(p: Pincel, m: Inimigo) {
        val rx = (m.raio + 5f).roundToInt()
        val ry = (rx * Aviso.ACHATAMENTO).roundToInt()
        val x = m.x.roundToInt()
        val y = m.y.roundToInt()
        anel(p, x, y + 1, rx, ry, Cor.comAlfa(Paleta.PRETO, 140), tracejado = true)
        anel(p, x, y, rx, ry, Paleta.DESTAQUE, tracejado = true)
    }

    /** As sombras de quem luta, com a silhueta da pose e a inclinação das sombras das árvores; quem voa só faz uma mancha. */
    private fun sombras(p: Pincel) {
        val escuro = iluminacao::naSombra
        for (m in batalha.inimigos) {
            if (!m.vivo) continue
            val x = m.x.roundToInt()
            val y = m.y.roundToInt()
            val alto = (m.altura + GolpesNaTela.revirada(m)).roundToInt() + Bichos.saltinho(m)
            // Ao apanhar, a sombra fica mais larga por 1 quadro: ele foi esmagado.
            val base = Bichos.sombra(m.especie, 0f).first + if (noPrimeiroQuadroDoGolpe(m)) 1.5f else 0.5f
            if (m.especie.voa) noChao.contato(p, x + 0.5f, y + 0.4f, maxOf(4f, base - alto / 6f), 0.36f)
            else noChao.sombra(p, figuraDo(m), x, y, m.esquerda, alto, base, jaEscuro = escuro)
        }
        for (tiro in batalha.tiros) {
            if (tiro.tipo == TipoDeTiro.BOLA_DE_FOGO) noChao.contato(p, tiro.x, tiro.y, 3.5f, 0.3f)
        }
        val (hx, hy, altura) = ondeEstaOHeroi()
        val pose = lutador.pose()
        noChao.sombra(
            p, lutador.figura(pose), lutador.xDo(pose, hx.roundToInt()), hy.roundToInt(), h.esquerda, (altura + pose.pulo).roundToInt(),
            silhueta = !h.escondido && !batalha.ults.sumido, jaEscuro = escuro,
        )
    }

    /** Tudo o que fica em pé no mapa e entra na fila de quem está mais na frente. */
    private fun atores(p: Pincel): List<Ator> = buildList {
        val fogo = batalha.campo.fogo
        for ((c, l) in fogo.focos) add(Ator((l + 1) * TILE - 1) { chamas(p, c, l, fogo.aceso(c, l)) })
        // O rastro da esquiva: duas cópias do herói, de 2 e 4 quadros atrás.
        for (quadros in 2..4 step 2) {
            val idade = quadros * QUADRO
            val e = h.rastro.minByOrNull { abs(it.idade - idade) } ?: continue
            if (abs(e.idade - idade) > QUADRO) continue
            add(Ator(e.y.roundToInt() - 1) { eco(p, e.x, e.y, e.esquerda, quadros) })
        }
        // Cada um na sua vez, do fundo para a frente; no empate, o herói passa na frente do monstro.
        for (m in batalha.inimigos) if (m.vivo) add(Ator(m.y.roundToInt()) { monstro(p, m) })
        add(Ator(h.y.roundToInt()) { heroi(p) })
    }

    /** As chamas de um tile: três línguas de fogo que tremem, crescem no começo e baixam no fim. */
    private fun chamas(p: Pincel, c: Int, l: Int, aceso: Float) {
        val forca = when {
            aceso < 0.4f -> aceso / 0.4f
            aceso > Incendio.DURACAO - 0.8f -> ((Incendio.DURACAO - aceso) / 0.8f).coerceAtLeast(0f)
            else -> 1f
        }
        val base = (l + 1) * TILE - 2
        for (i in 0 until 3) {
            val x = c * TILE + 3 + i * 5 + ruido(c, l, 31 + i) % 3 - 1
            val y = base - (ruido(c, l, 41 + i) % 5)
            val treme = sin(t * (11f + i * 3f) + c * 1.7f + l * 2.3f)
            val altura = ((5f + ruido(c, l, 51 + i) % 4) * forca * (0.85f + 0.15f * treme)).roundToInt()
            if (altura < 2) continue
            lingua(p, x, y, altura, (treme * 1.2f).roundToInt())
        }
        // Fumaça subindo, em fiapos.
        if (forca > 0.5f) {
            val sobe = (t * 14f + ruido(c, l, 61) % 20) % 20f
            val fx = c * TILE + 8 + (sin(t * 2f + c) * 2f).roundToInt()
            val fy = base - 12 - sobe.roundToInt()
            p.ponto(fx, fy, Cor.comAlfa(FUMACA, (110 * (1f - sobe / 20f)).toInt()))
            p.ponto(fx + 1, fy - 1, Cor.comAlfa(FUMACA, (80 * (1f - sobe / 20f)).toInt()))
        }
    }

    /** Uma língua de fogo de [altura] pixels, com a ponta puxada [vento] pixels para o lado. */
    private fun lingua(p: Pincel, x: Int, y: Int, altura: Int, vento: Int) {
        for (j in 0 until altura) {
            val f = j.toFloat() / altura
            val meia = when {
                f < 0.35f -> 2
                f < 0.7f -> 1
                else -> 0
            }
            val dx = (vento * f * f).roundToInt()
            val cor = when {
                f < 0.25f -> FOGO[0]
                f < 0.55f -> FOGO[1]
                f < 0.85f -> FOGO[2]
                else -> FOGO[3]
            }
            p.linhaH(x - meia + dx, y - j, 2 * meia + 1, cor)
            // O miolo, mais claro.
            if (f in 0.15f..0.6f) p.ponto(x + dx, y - j, FOGO[3])
        }
        p.ponto(x - 2, y + 1, Cor.comAlfa(FOGO[0], 160))
        p.ponto(x + 2, y + 1, Cor.comAlfa(FOGO[0], 160))
    }

    /** Uma cópia da arrancada: a silhueta do herói rolando, azulada e fraca, cada vez mais apagada. */
    private fun eco(p: Pincel, x: Float, y: Float, esquerda: Boolean, quadros: Int) {
        val pose = lutador.pose()
        lutador.figura(pose).desenhar(p, x.roundToInt(), lutador.yDo(pose, y.roundToInt()), esquerda, Cor.comAlfa(ECO, if (quadros <= 2) 90 else 50))
    }

    /**
     * Onde o herói aparece: x e y no chão e a altura. No pulinho do começo (veja [Batalha.pulinho]), ele vai pelo
     * ar de onde estava até o lugar dele.
     */
    private fun ondeEstaOHeroi(): Triple<Float, Float, Float> {
        val falta = batalha.pulinho
        if (falta <= 0f) return Triple(h.x, h.y, batalha.ults.alturaDoHeroi)
        val f = 1f - falta / Batalha.PULINHO
        val x = batalha.pulinhoDeX + (h.x - batalha.pulinhoDeX) * f
        val y = batalha.pulinhoDeY + (h.y - batalha.pulinhoDeY) * f
        return Triple(x, y, sin(f * PI.toFloat()) * ALTURA_DO_PULINHO)
    }

    /** O herói, na vez dele: o rastro da arma e o que passa na frente das botas vão junto. [solto], sem o chão (na carga da ult). */
    private fun heroi(p: Pincel, solto: Boolean = false) {
        val (hx, hy, altura) = ondeEstaOHeroi()
        val x = hx.roundToInt()
        var y = (hy - altura).roundToInt()
        // Com menos de 10% da vida, ele ofega: sobe e desce 1 pixel.
        if (h.vivo && h.vida < h.vidaMax * OFEGA && sin(batalha.relogio * 9f) > 0f) y -= 1
        val g = batalha.golpeDoHeroi
        val pose = lutador.pose()
        val figura = lutador.figura(pose)
        val esquerda = h.esquerda
        val fx = lutador.xDo(pose, x)
        val fy = lutador.yDo(pose, y)
        // Só a magia e os elementos têm luz própria; o aço, não.
        val luzDoRastro = if (h.ataque.acende) BRILHO_DO_RASTRO else 0f
        // A parte da volta que passa por trás dele.
        if (g != null) p.brilhando(luzDoRastro) { lutador.rastro(p, x, y, atras = true) }
        val esconderijo = escondido()
        // Apanhando, 1 quadro branco, e depois o corpo pisca avermelhado; curado, uma luz verde passa por ele. Escondido,
        // fica apagado, só com o contorno claro.
        val tinta = if (h.apanhou > Batalha.PISCADA_DO_HEROI - QUADRO) Paleta.BRANCO else null
        if (esconderijo != null || batalha.ults.sumido) {
            furtivo(p, figura, fx, fy, esquerda)
        } else {
            figura.desenhar(p, fx, fy, esquerda, tinta)
            if (tinta == null && h.curou > 0f) figura.desenhar(p, fx, fy, esquerda, Cor.comAlfa(Paleta.VIDA, 120))
            if (h.apanhou > 0f && tinta == null && (t * 30f).toInt() % 4 < 2) figura.desenhar(p, fx, fy, esquerda, Cor.comAlfa(APANHOU, 120))
        }
        if (g != null) p.brilhando(luzDoRastro) { lutador.rastro(p, x, y, atras = false) }
        lutador.frasco(p, pose, x, y)
        if (g != null && batalha.golpeQuadro >= 0) p.brilhando(if (h.ataque.acende) BRILHO_DOS_GOLPES else 0f) { golpesNaTela.naMao(p, g, pose, x, y) }
        batalha.habilidades.atual?.let { a ->
            val e = a.coreografia.elemento
            p.brilhando(Pedacos.luzDe(e) * 0.5f) { lutador.rastroDaHabilidade(p, a, x, y, ultsNaTela.tons(e)) }
            ultsNaTela.naArma(p, a, lutador.fonte(a, pose, x, y))
        }
        when (esconderijo) {
            Solo.TRIGO -> trigoNaFrente(p, x, y)
            null -> if (!solto && altura + pose.pulo < 1f) pes(p, fx, hy.roundToInt(), 7)
            else -> arbustoNaFrente(p, x, y)
        }
        if (h.escudo > 0) anel(p, x, y - 10, 11, 13, Cor.comAlfa(ESCUDO, 150 + (40 * sin(t * 8f)).toInt()))
        if (h.queimando > 0f) labaredas(p, x, y - 6, 2)
        // A ult carregando: a arma pisca.
        if (batalha.ultCarregando > 0f && (batalha.relogio * 20f).toInt() % 2 == 0) {
            val (bx, by) = lutador.ponta(pose, x, y)
            brilho(p, bx, by)
        }
        if (!solto) corpoNaTela.lembrar(p, figura, fx, fy, esquerda)
    }

    /** O que o chão põe na frente dos pés de quem está em ([x], [y]): os fios de grama, o trigo ou a água rasa. */
    private fun pes(p: Pincel, x: Int, y: Int, meia: Int) {
        when {
            passos.noMato(x.toFloat(), y.toFloat()) -> passos.matoNaFrente(p, x, y, t, meia + 1)
            passos.naAgua(x.toFloat(), y.toFloat()) -> passos.aguaNaFrente(p, x, y, t, meia - 2)
            else -> noChao.grama(p, x, y, meia)
        }
    }

    /** O herói coberto por alguém: a silhueta dele. */
    private val corpoNaTela = CorpoNaTela()

    /** Onde o herói está escondido: no trigo ([Solo.TRIGO]), num arbusto ([Solo.GRAMA]) ou em lugar nenhum (null). */
    private fun escondido(): Solo? {
        if (!h.escondido) return null
        val c = Campo.tile(h.x)
        val l = Campo.tile(h.y)
        return if (batalha.campo.objeto(c, l) == TipoDeObjeto.ARBUSTO) Solo.GRAMA else Solo.TRIGO
    }

    /**
     * O herói escondido: o corpo apagado, meio transparente, e o contorno claro, para o jogador não perder
     * de vista onde ele está (os monstros perdem).
     */
    private fun furtivo(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean) {
        val s = f.sprite
        val x0 = f.esquerdaEm(x, esquerda)
        val y0 = y - f.pesY
        val espelhar = esquerda != f.olhaParaEsquerda
        fun cor(sx: Int, sy: Int): Int {
            if (sx !in 0 until s.largura || sy !in 0 until s.altura) return 0
            return s[if (espelhar) s.largura - 1 - sx else sx, sy]
        }
        val brilho = Cor.comAlfa(FURTIVO, 200 + (40 * sin(t * 5f)).roundToInt())
        for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
            val c = cor(sx, sy)
            if (c ushr 24 == 0) continue
            val borda = cor(sx - 1, sy) ushr 24 == 0 || cor(sx + 1, sy) ushr 24 == 0 ||
                cor(sx, sy - 1) ushr 24 == 0 || cor(sx, sy + 1) ushr 24 == 0
            p.ponto(x0 + sx, y0 + sy, if (borda) brilho else Cor.comAlfa(Cor.misturar(c, SOMBRA_FURTIVA, 0.5f), 170))
        }
    }

    /** Espigas de trigo na frente das pernas de quem está escondido no trigo. */
    private fun trigoNaFrente(p: Pincel, x: Int, y: Int) {
        for (i in -8..8) {
            val alto = 7 + (ruido(i, 3, 9) % 4)
            val balanco = (sin(t * 2.5f + i * 0.7f) * 1.2f).roundToInt()
            for (j in 0 until alto) {
                val cor = when {
                    j < 2 -> Paleta.TRIGO0
                    j < alto - 3 -> if ((i + j) % 3 == 0) Paleta.TRIGO2 else Paleta.TRIGO1
                    else -> if (j == alto - 1) Paleta.TRIGO3 else Paleta.TRIGO2
                }
                val dx = if (j > alto / 2) balanco else 0
                if (abs(i) == 8 && j > 3) continue
                p.ponto(x + i + dx, y + 1 - j, cor)
            }
        }
    }

    /** Folhas do arbusto na frente de quem está escondido nele. */
    private fun arbustoNaFrente(p: Pincel, x: Int, y: Int) {
        for (yy in -9..1) for (xx in -9..9) {
            val nx = xx / 9.5f
            val ny = (yy + 4) / 6f
            if (nx * nx + ny * ny > 1f) continue
            val q = ruidoF(xx + x, yy + y, 13)
            val cor = when {
                q < 0.25f -> Paleta.FOLHA1
                q < 0.7f -> Paleta.FOLHA2
                q < 0.92f -> Paleta.FOLHA3
                else -> Paleta.FOLHA4
            }
            p.ponto(x + xx, y + yy, cor)
        }
    }

    /** Labaredas pequenas sobre quem está pegando fogo. */
    private fun labaredas(p: Pincel, x: Int, y: Int, quantas: Int) {
        for (i in 0 until quantas) {
            val dx = (i * 2 - quantas + 1) * 3
            val alto = 4 + (sin(t * 14f + i * 2f) * 1.5f).roundToInt()
            lingua(p, x + dx, y, alto, 0)
        }
    }

    private fun monstro(p: Pincel, m: Inimigo, solto: Boolean = false) {
        val f = figuraDo(m)
        val alto = Bichos.de(m.especie).altura
        var x = m.x.roundToInt()
        // A revirada do forcado joga o monstro para cima (a sombra fica no chão).
        var y = (m.y - m.altura - GolpesNaTela.revirada(m)).roundToInt() - Bichos.saltinho(m)
        if (m.especie.voa) y += (sin(t * 6f + m.x * 0.1f) * 1.2f).roundToInt()
        val frente = if (m.esquerda) -1 else 1
        val g = m.golpe
        when (m.estado) {
            // O preparo: o golpe leve recua 1 pixel; quem corre raspa o chão; quem salta agacha.
            Estado.PREPARANDO -> when {
                g == null -> Unit
                g.leve -> x -= frente
                g.execucao == Execucao.SALTO -> y += 1
                g.execucao == Execucao.AREA || (g.execucao == Execucao.CORRIDA && !m.especie.voa) ->
                    x += if ((m.tempo * 18f).toInt() % 2 == 0) 1 else -1
                else -> Unit
            }
            // O golpe vai 2 pixels para a frente; no descanso, ele arria.
            Estado.ATACANDO -> x += frente * 2
            Estado.DESCANSANDO -> y += 1
            else -> Unit
        }
        // Quem perde o golpe que preparava encolhe um instante.
        if (m.encolhido > 0f) y += 1
        // Esmagar e esticar: ao apanhar, desce 1 pixel no 1º quadro; no começo do preparo, sobe 1; no pouso
        // do salto, desce 1 por 2 quadros.
        if (noPrimeiroQuadroDoGolpe(m)) y += 1
        if (m.estado == Estado.PREPARANDO && m.tempo < QUADRO) y -= 1
        if (m.estado == Estado.DESCANSANDO && g?.execucao == Execucao.SALTO && m.tempo < 2 * QUADRO) y += 1
        // No congelamento, quem apanhou treme 1 pixel para os lados.
        if (batalha.congelado > 0f && m === batalha.quemTreme) x += if ((batalha.relogio * 30f).toInt() % 2 == 0) 1 else -1
        // Depois do branco, o tranco: 2 pixels para trás, voltando.
        if (m.tranco > 0f && m.piscando <= 0f) {
            val k = m.tranco / Batalha.TRANCO
            x += (m.trancoX * 2f * k).roundToInt()
            y += (m.trancoY * k).roundToInt()
        }
        if (m.especie.jeito == Especie.JAVALI && m.estado == Estado.ATACANDO) poeira(p, m, x, y)
        // A quebra de postura pisca de laranja; o golpe, de branco; o crítico, de branco e depois amarelo.
        val tinta = when {
            m.quebrou > Batalha.PISCADA_DA_QUEBRA - 2 * QUADRO -> FOGO[1]
            m.piscando > 0f && m.piscadaCritica && m.piscando <= QUADRO -> Paleta.DESTAQUE
            m.piscando > 0f -> Paleta.BRANCO
            // O frio pisca de azul; congelado, ele fica azul-gelo.
            m.esfriou > 0f -> GELO
            m.congelado > 0f && (t * 10f).toInt() % 4 != 0 -> Cor.comAlfa(GELO, 200)
            else -> null
        }
        if (tinta == null && m.quebrou > 0f && (t * 15f).toInt() % 2 == 0) contorno(p, f, x, y, m.esquerda, FOGO[1])
        val acordado = m.estado != Estado.DORMINDO
        if (acordado) Bichos.porBaixo(p, m.especie, x, m.y.roundToInt(), t)
        if (tinta == null) Bichos.aro(p, f, x, y, m.esquerda, batalha.mapa.ambientacao.penumbra)
        f.desenhar(p, x, y, m.esquerda, tinta)
        if (acordado && tinta == null) Bichos.porCima(p, m.especie, x, y, m.esquerda, t, m.nivel)
        if (!solto && !m.especie.voa && m.altura + GolpesNaTela.revirada(m) < 1f && Bichos.saltinho(m) == 0) pes(p, x, m.y.roundToInt(), Bichos.sombra(m.especie, 0f).first + 1)
        // O brilho de aviso do golpe leve, no olho; a gota de suor do descanso, a hora de punir.
        if (m.brilho) brilho(p, x + frente * 4, y - alto + 3, m.especie.demonio)
        if (m.estado == Estado.DESCANSANDO) suor(p, x - frente * 5, y - alto - 2)
        // O grito de quem chama ajuda.
        if (m.estado == Estado.PREPARANDO && g?.execucao == Execucao.OUTRA && g.ficha == null && g.alcance > 100f) grito(p, x, y - alto - 4)
        // Quem atira junta o tiro na mão (ou na boca, ou na concha) antes de soltar.
        if (m.estado == Estado.PREPARANDO && g?.execucao == Execucao.TIRO) carga(p, m, x, y)
        if (m.queimando > 0f) labaredas(p, x, y - alto / 2, 3)
        if (m.queimaDaArma > 0f && m.queimando <= 0f) labaredas(p, x, y - alto / 2, 2)
        if (m.encharcado > 0f) gotas(p, x, y - alto - 2)
        golpesNaTela.estados(p, m, alto, x, y)
        ultsNaTela.estados(p, m, x, y, alto)
        // No começo da luta, um "!" em cima de cada monstro acordado.
        if (t < EXCLAMACAO && acordado) exclamacao(p, x, y - alto - 5)
    }

    /** Se o monstro está no 1º quadro da piscada do golpe (é quando ele esmaga). */
    private fun noPrimeiroQuadroDoGolpe(m: Inimigo): Boolean {
        if (m.piscando <= 0f) return false
        val total = if (m.piscadaCritica) Batalha.PISCADA_DO_CRITICO else Batalha.PISCADA_DO_GOLPE
        return m.piscando > total - QUADRO
    }

    /** Um "!" amarelo de contorno preto: 1 pixel de largura, 3 de corpo e o ponto embaixo. */
    private fun exclamacao(p: Pincel, x: Int, y: Int) {
        p.retangulo(x - 1, y - 5, 3, 7, Paleta.PRETO)
        p.linhaV(x, y - 4, 3, Paleta.DESTAQUE)
        p.ponto(x, y, Paleta.DESTAQUE)
        p.ponto(x, y - 1, Paleta.PRETO)
    }

    /** A estrelinha de 3×3 pixels: o golpe leve vai sair. Branca; no [demonio], de brasa (nada de luz santa nele). */
    private fun brilho(p: Pincel, x: Int, y: Int, demonio: Boolean = false) {
        val borda = if (demonio) BRASA else BRILHO_DA_MARCA
        p.ponto(x, y - 1, borda)
        p.ponto(x - 1, y, borda)
        p.ponto(x + 1, y, borda)
        p.ponto(x, y + 1, borda)
        p.ponto(x, y, if (demonio) BRASA_CLARA else Paleta.BRANCO)
    }

    /** A gota de suor de 3×3 pixels de quem descansa depois do golpe. */
    private fun suor(p: Pincel, x: Int, y: Int) {
        p.ponto(x, y - 1, Paleta.AGUA3)
        p.retangulo(x - 1, y, 3, 2, Paleta.AGUA3)
        p.ponto(x - 1, y, Paleta.BRANCO)
        p.ponto(x, y + 2, Paleta.AGUA2)
    }

    /** Três risquinhos roxos em cima da cabeça: o monstro grita, chamando ajuda. */
    private fun grito(p: Pincel, x: Int, y: Int) {
        if ((t * 8f).toInt() % 2 == 1) return
        p.linhaV(x, y - 3, 3, ROXO_VIVO)
        p.ponto(x - 3, y - 1, ROXO_VIVO)
        p.ponto(x - 4, y - 2, ROXO_VIVO)
        p.ponto(x + 3, y - 1, ROXO_VIVO)
        p.ponto(x + 4, y - 2, ROXO_VIVO)
    }

    private fun figuraDo(m: Inimigo): Figura = Bichos.figura(m, t)

    /** O tiro que [m] está armando, com os pés dele em ([x], [y]). */
    private fun carga(p: Pincel, m: Inimigo, x: Int, y: Int) {
        val k = m.cargaDoGolpe
        val (longe, alto) = Bichos.boca(m.especie)
        val bx = x + if (m.esquerda) -longe else longe
        val by = y - alto
        if (m.especie.municao != Municao.FOGO) {
            Municoes.carga(p, m.especie.municao, bx, by, k, t)
            return
        }
        // O fogo cresce na mão do diabrete; o do Fagulho, na ponta do forcado, cresce mais.
        val r = (1 + k * 2.5f * m.especie.porte * m.especie.porte).roundToInt()
        p.circuloCheio(bx, by, r + 1, Cor.comAlfa(FOGO[1], 120))
        p.circuloCheio(bx, by, r, FOGO[2])
        if (r > 2) p.circuloCheio(bx, by, r - 2, FOGO[3]) else p.ponto(bx, by, FOGO[3])
    }

    /** A poeira que quem investe levanta na corrida. */
    private fun poeira(p: Pincel, m: Inimigo, x: Int, y: Int) {
        val atras = if (m.esquerda) 1 else -1
        for (i in 0 until 4) {
            val d = 10 + i * 5 + ((t * 30f).toInt() + i) % 3
            val r = 1 + i / 2
            p.circuloCheio(x + atras * d, y - 1 - (i % 2), r, Cor.comAlfa(POEIRA, 170 - i * 35))
        }
    }

    private fun gotas(p: Pincel, x: Int, y: Int) {
        for (i in 0 until 2) {
            val cai = ((t * 20f + i * 7f) % 8f).toInt()
            p.ponto(x - 3 + i * 6, y + cai, Paleta.AGUA3)
            p.ponto(x - 3 + i * 6, y + cai + 1, Paleta.AGUA2)
        }
    }

    /** Tiros, golpes, ondas, impactos, moedas e as estrelas de quem está tonto, por cima de tudo. */
    private fun porCima(p: Pincel) {
        // Primeiro, o herói que alguém tapou: a silhueta dele, chapada e fraca, por cima de quem está na frente.
        corpoNaTela.porCima(p, mostra = h.vivo)
        passos.porCima(p, t)
        p.brilhando(BRILHO_DOS_GOLPES) {
            for (tiro in batalha.tiros) if (tiro.golpe == null && !tiro.doHeroi) tiro(p, tiro)
        }
        for (tiro in batalha.tiros) if (tiro.golpe != null || tiro.doHeroi) {
            p.brilhando(if (tiro.golpe?.ataque?.acende != false) BRILHO_DOS_TIROS else 0f) { tiro(p, tiro) }
        }
        batalha.golpeDoHeroi?.let { golpesNaTela.rastro(p, it) }
        for (e in batalha.efeitos) {
            if (noRasDoChao(e)) continue
            p.brilhando(luzDo(e)) { when (e) {
                is Efeito.Corte -> corte(p, e)
                is Efeito.Impacto -> impacto(p, e)
                is Efeito.Penas -> penas(p, e)
                is Efeito.Moeda -> moeda(p, e)
                is Efeito.Marca -> marcaDoGolpe(p, e)
                is Efeito.Fumaca -> fumaca(p, e)
                is Efeito.Puf -> puf(p, e)
                is Efeito.Morte -> Mortes.desenhar(p, e)
                is Efeito.Numero -> Unit
                else -> if (!golpesNaTela.efeito(p, e)) ultsNaTela.efeito(p, e)
            } }
        }
        p.brilhando(BRILHO_DOS_GOLPES) { ultsNaTela.porCima(p) }
        for (m in batalha.inimigos) if (m.vivo && m.estado == Estado.TONTO) estrelas(p, m)
        // As marcas de perigo ficam sempre à vista: a borda delas vai por cima dos efeitos.
        for (a in batalha.avisos) bordaDoAviso(p, a)
    }

    private fun noRasDoChao(e: Efeito) = e is Efeito.Onda || e is AnelDoGolpe

    /** Quanto um efeito ilumina em volta: a magia, o fogo e o crítico, sim; o aço, a terra, as penas e a fumaça, não. */
    private fun luzDo(e: Efeito): Float = when (e) {
        is Efeito.Penas, is Efeito.Moeda, is Efeito.Fumaca, is Efeito.Puf, is Efeito.Morte, is Aparo, is Cravada, is Corda -> 0f
        is Pancada -> if (e.jeito == JeitoDaPancada.MAGIA || e.critico) BRILHO_DO_RASTRO else 0f
        is AnelDoGolpe -> if (h.ataque.acende) BRILHO_DO_RASTRO else 0f
        is Particulas -> if (e.tipo in COM_LUZ) BRILHO_DOS_GOLPES else 0f
        else -> BRILHO_DOS_GOLPES
    }

    /** Só a borda da marca, por cima dos efeitos (a marca inteira fica no chão, embaixo de todos). */
    private fun bordaDoAviso(p: Pincel, a: Aviso) {
        val vivo = if (a.soEfeito) ROXO_VIVO else VERMELHO_VIVO
        val borda = if (a.falta <= Esquiva.JANELA_PERFEITA && (t * 30f).toInt() % 2 == 0) Paleta.BRANCO else vivo
        if (a is Aviso.Circulo) {
            anel(p, a.cx.roundToInt(), a.cy.roundToInt(), a.raio.roundToInt(), a.raioY.roundToInt(), borda)
        } else {
            area(p, a, null, borda) { _, _ -> false }
        }
    }

    private fun tiro(p: Pincel, tiro: Tiro) {
        when (tiro.tipo) {
            TipoDeTiro.BOLA_DE_FOGO ->
                if (tiro.municao == Municao.FOGO) {
                    bolaDeFogo(p, tiro.x, tiro.y - 10f, tiro.dx, tiro.dy)
                } else {
                    Municoes.voando(p, tiro.municao, tiro.x, tiro.y - 10f, tiro.dx, tiro.dy, t)
                }
            // A bola de fogo que o pavês lunar devolveu, virada magia.
            TipoDeTiro.MAGIA -> {
                val x = tiro.x.roundToInt()
                val y = (tiro.y - 9f).roundToInt()
                p.circuloCheio(x, y, 3, Cor.comAlfa(Paleta.MAGIA, 110))
                p.circuloCheio(x, y, 2, Paleta.MAGIA)
                p.ponto(x, y, Paleta.BRANCO)
            }
            else -> golpesNaTela.tiro(p, tiro)
        }
    }

    private fun bolaDeFogo(p: Pincel, bx: Float, by: Float, dx: Float, dy: Float) {
        val rastro = listOf(4f to 2.6f, 7f to 2.1f, 10f to 1.6f, 13f to 1.1f)
        for ((i, par) in rastro.withIndex()) {
            val (dist, raio) = par
            val cor = if (i < 2) Cor.comAlfa(FOGO[1], 200 - i * 40) else Cor.comAlfa(FOGO[0], 150 - i * 30)
            p.elipseCheia((bx - dx * dist).roundToInt(), (by - dy * dist).roundToInt(), raio.roundToInt(), raio.roundToInt(), cor)
        }
        val x = bx.roundToInt()
        val y = by.roundToInt()
        p.circuloCheio(x, y, 5, Cor.comAlfa(FOGO[1], 70))
        p.circuloCheio(x, y, 3, FOGO[0])
        p.circuloCheio(x, y, 2, FOGO[2])
        p.retangulo(x - 1, y - 1, 2, 2, FOGO[3])
        p.ponto((bx - dx * 9 + dy * 4).roundToInt(), (by - dy * 9 - dx * 4).roundToInt(), FOGO[2])
        p.ponto((bx - dx * 12 - dy * 3).roundToInt(), (by - dy * 12 + dx * 3).roundToInt(), FOGO[1])
    }

    /** O rastro da arma: um crescente branco e dourado na frente do herói. */
    private fun corte(p: Pincel, e: Efeito.Corte) {
        val cx = e.x.roundToInt()
        val cy = e.y.roundToInt()
        val externo = if (e.forte) 14f else 11f
        val interno = externo - if (e.forte) 6f else 4f
        val varre = e.fracao
        val lado = if (e.esquerda) -1 else 1
        for (yy in cy - 15..cy + 15) {
            for (xx in cx - 15..cx + 15) {
                val dx = (xx + 0.5f - cx) * lado
                val dy = yy + 0.5f - cy
                val r = sqrt(dx * dx + dy * dy)
                val ang = atan2(dy, dx) * 57.29578f
                // O arco varre de cima para baixo: só aparece até onde o golpe já chegou.
                if (ang < -80f || ang > -80f + 150f * (0.35f + varre)) continue
                val tt = (ang + 80f) / 150f
                val grossura = (externo - interno) * sin(tt.coerceIn(0f, 1f) * PI.toFloat())
                if (r > externo || r < externo - grossura) continue
                val perto = (externo - r) / grossura.coerceAtLeast(0.01f)
                val some = varre > 0.6f && limiarBayer(xx, yy) < (varre - 0.6f) * 2.5f
                if (some) continue
                val cor = when {
                    perto < 0.35f -> Paleta.BRANCO
                    perto < 0.7f -> Cor.comAlfa(Paleta.OURO3, 220)
                    else -> Cor.comAlfa(Paleta.OURO2, 150)
                }
                p.ponto(xx, yy, cor)
            }
        }
    }

    /** A onda de uma habilidade de área: um anel que cresce e some. */
    private fun onda(p: Pincel, e: Efeito.Onda) {
        val f = e.fracao
        val r = (e.raio * (0.3f + 0.7f * f)).roundToInt()
        val ry = (r * Aviso.ACHATAMENTO).roundToInt()
        val alfa = (230 * (1f - f)).toInt()
        val cor = when {
            e.demonio -> BRASA
            e.ult -> Paleta.ENERGIA_CLARA
            else -> Paleta.OURO3
        }
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        anel(p, x, y, r, ry, Cor.comAlfa(cor, alfa))
        val dentro = when {
            e.demonio -> FUMACA_VERMELHA
            e.ult -> Paleta.ENERGIA
            else -> Paleta.OURO2
        }
        if (r > 3) anel(p, x, y, r - 1, ry - 1, Cor.comAlfa(dentro, alfa / 2))
        if (e.ult && f < 0.5f) {
            p.elipseCheia(x, y, r, ry, Cor.comAlfa(Paleta.ENERGIA, (90 * (1f - f * 2f)).toInt()))
        }
    }

    /** Um tiro batendo numa árvore, uma explosão de fogo ou um monstro batendo numa pedra. */
    private fun impacto(p: Pincel, e: Efeito.Impacto) {
        val f = e.fracao
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        val municao = e.municao
        if (municao != null && municao != Municao.FOGO) {
            Municoes.estouro(p, municao, x, y, f)
            return
        }
        val raio = (2f + f * 6f).roundToInt()
        val alfa = (255 * (1f - f)).toInt()
        if (e.fogo) {
            p.circuloCheio(x, y, raio, Cor.comAlfa(FOGO[0], alfa / 2))
            p.circuloCheio(x, y, (raio * 0.6f).roundToInt(), Cor.comAlfa(FOGO[2], alfa))
        }
        // Faíscas em estrela (as do demônio são de brasa e fumaça: nada de luz santa nele).
        for (i in 0 until 8) {
            val a = i * PI.toFloat() / 4f + 0.3f
            val d = 2f + f * 8f
            val cor = when {
                e.demonio -> if (i % 2 == 0) BRASA else FUMACA_VERMELHA
                e.fogo -> FOGO[if (i % 2 == 0) 2 else 3]
                i % 2 == 0 -> Paleta.BRANCO
                else -> Paleta.OURO3
            }
            p.ponto((x + cos(a) * d).roundToInt(), (y + sin(a) * d * 0.8f).roundToInt(), Cor.comAlfa(cor, alfa))
        }
        if (!e.fogo && f < 0.4f) {
            p.retangulo(x - 1, y - 1, 3, 3, if (e.demonio) BRASA_CLARA else Paleta.BRANCO)
        }
    }

    private fun penas(p: Pincel, e: Efeito.Penas) {
        for (i in 0 until 5) {
            val a = i * 1.3f
            val d = 3f + e.fracao * 10f
            val x = (e.x + cos(a) * d).roundToInt()
            val y = (e.y + sin(a) * d * 0.6f + e.fracao * 6f).roundToInt()
            p.ponto(x, y, Cor.comAlfa(PENA, (255 * (1f - e.fracao)).toInt()))
            p.ponto(x + 1, y, Cor.comAlfa(PENA_CLARA, (200 * (1f - e.fracao)).toInt()))
        }
    }

    /** As moedas pulam do monstro e voam até o herói. */
    private fun moeda(p: Pincel, e: Efeito.Moeda) {
        val f = e.fracao
        for (i in 0 until minOf(3, 1 + e.valor / 4)) {
            val atraso = i * 0.12f
            val g = ((f - atraso) / (1f - atraso)).coerceIn(0f, 1f)
            val sobe = if (g < 0.4f) sin(g / 0.4f * PI.toFloat()) * 10f else 0f
            val voa = ((g - 0.4f) / 0.6f).coerceIn(0f, 1f)
            val x0 = e.x + (i - 1) * 5f
            val x = (x0 + (h.x - x0) * voa * voa).roundToInt()
            val y = (e.y - sobe + (h.y - 12f - e.y) * voa * voa).roundToInt()
            if (g >= 1f) continue
            p.circuloCheio(x, y, 2, Paleta.OURO1)
            p.ponto(x, y - 1, Paleta.OURO3)
            p.ponto(x - 1, y, Paleta.OURO2)
            p.ponto(x + 2, y + 1, Paleta.OURO0)
        }
    }

    /** A fumaça preta e vermelho-escura do diabrete que some ou aparece. */
    private fun fumaca(p: Pincel, e: Efeito.Fumaca) {
        val f = e.fracao
        val alfa = (200 * (1f - f)).toInt()
        for (i in 0 until 4) {
            val a = i * 1.7f + 0.4f
            val d = 2f + f * 7f
            val x = (e.x + cos(a) * d).roundToInt()
            val y = (e.y - 6f + sin(a) * d * 0.6f - f * 5f).roundToInt()
            p.circuloCheio(x, y, 2 + (f * 2f).toInt(), Cor.comAlfa(if (i % 2 == 0) FUMACA_ESCURA else FUMACA_VERMELHA, alfa))
        }
    }

    /** O puf do tiro que passou da borda da zona: 4 pontinhos que se abrem até 2 pixels e somem. */
    private fun puf(p: Pincel, e: Efeito.Puf) {
        val f = e.fracao
        val d = 1 + (f * 2f).toInt().coerceAtMost(1)
        val cor = Cor.comAlfa(FUMACA_CLARA, (230 * (1f - f)).toInt())
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        if (f < 0.35f) p.ponto(x, y, cor)
        p.ponto(x - d, y, cor)
        p.ponto(x + d, y, cor)
        p.ponto(x, y - d, cor)
        p.ponto(x, y + d, cor)
    }

    /**
     * Três estrelinhas girando em volta da cabeça de quem está tonto. No demônio são brasas: estrelas douradas em
     * volta da cabeça dele seriam uma auréola.
     */
    private fun estrelas(p: Pincel, m: Inimigo) {
        val cx = m.x.roundToInt()
        val cy = (m.y - m.altura).roundToInt() - Bichos.de(m.especie).altura - 3
        val demonio = m.especie.demonio
        for (i in 0 until 3) {
            val a = t * 5f + i * 2f * PI.toFloat() / 3f
            val x = (cx + cos(a) * 7f).roundToInt()
            val y = (cy + sin(a) * 2.5f).roundToInt()
            val cor = when {
                demonio -> if (i == 0) BRASA_CLARA else BRASA
                i == 0 -> Paleta.BRANCO
                else -> Paleta.OURO2
            }
            val braco = if (demonio) FUMACA_VERMELHA else Paleta.OURO3
            p.ponto(x, y, cor)
            p.ponto(x - 1, y, braco)
            p.ponto(x + 1, y, braco)
            p.ponto(x, y - 1, braco)
            p.ponto(x, y + 1, braco)
        }
    }

    // ---- A interface ------------------------------------------------------------------------------

    /** Desenha a interface, transparente, por cima do mundo (use um [Pincel] com camada). */
    fun desenhar(p: Pincel, ap: Aparelho) {
        if (ap.redondo) relogio(p, ap) else celular(p, ap)
        if (aberturaNaTela()) abertura.desenhar(p, ap, batalha.relogio - batalha.ults.comecouEm, h.esquerda, if (ap.redondo) ap.altura else yDoPainel(ap))
    }

    private fun aberturaNaTela(): Boolean = batalha.ults.let { it.carregando && abertura.naTela(batalha.relogio - it.comecouEm) }

    /**
     * O ponto do mapa embaixo do ponto ([xMundo], [yMundo]) da camada do mundo (um toque no chão, que a
     * plataforma passa para os pixels do mundo dividindo por [Aparelho.escalaDaLuta]).
     */
    fun noMapa(ap: Aparelho, xMundo: Float, yMundo: Float): Pair<Float, Float> {
        val v = vista(ap)
        return (xMundo + v.camera.esquerda) to (yMundo + v.camera.topo)
    }

    /** As barras de vida dos monstros e os números que sobem, convertidos do mundo para a interface. */
    private fun sobreOMundo(p: Pincel, ap: Aparelho, v: Vista, x0: Int, y0: Int, largura: Int, altura: Int) {
        // Cada monstro vivo se toca: ele vira o alvo.
        for (m in batalha.inimigos) {
            if (!m.vivo) continue
            val b = Bichos.de(m.especie)
            val xm = v.xNoMundo(m.x) - if (m.esquerda) b.frente else b.atras
            val ym = v.yNoMundo(m.y - m.altura) - b.altura
            val ax = v.xNaTela(xm)
            val ay = v.yNaTela(ym)
            val bx = v.xNaTela(xm + b.atras + b.frente + 1)
            val by = v.yNaTela(ym + b.altura + 1)
            if (by < y0 || ay > y0 + altura) continue
            p.alvo(ax - 2, ay - 2, bx - ax + 4, by - ay + 4, m)
        }
        p.recortado(x0, y0, largura, altura) {
            val alvo = batalha.alvo
            val heroi = caixaDoHeroi(v)
            for (m in batalha.inimigos) {
                if (!m.vivo || m.estado == Estado.DORMINDO) continue
                // Só o alvo, quem apanhou há pouco e quem está quebrado têm barra: as dos outros tapavam o herói.
                if (m !== alvo && batalha.relogio - m.apanhouEm > BARRA_DEPOIS_DO_GOLPE && !m.quebrado) continue
                val x = v.xNaTela(v.xNoMundo(m.x))
                var topo = v.yNaTela(v.yNoMundo(m.y - m.altura) - Bichos.de(m.especie).altura) - (if (ap.redondo) 3 else 4)
                // Colada na cabeça; se ali ela cairia em cima do herói, vai para baixo dos pés do dono.
                if (x + 8 > heroi[0] && x - 8 < heroi[0] + heroi[2] && topo + 4 > heroi[1] && topo - 1 < heroi[1] + heroi[3]) {
                    topo = v.yNaTela(v.yNoMundo(m.y)) + 3
                }
                if (ap.redondo) barrinhaDoMonstro(p, m, x, topo) else barraDoMonstro(p, m, x, topo, m === alvo)
            }
            numerosEAvisos(p, ap, v, x0, y0, largura, altura, heroi)
        }
        setasDeFora(p, ap, v, x0, y0, largura, altura)
    }

    /**
     * Os números e as palavras. O número nasce acima da cabeça de quem levou e sobe abrindo para fora, para o lado
     * contrário ao do herói; os golpes seguidos no mesmo monstro viram um número só, que cresce. Nenhum fica em
     * cima do herói nem da arma (a caixa dele entra primeiro entre os ocupados), e os que se encostam não se
     * tapam: o mais novo fica onde nasceu e empurra os mais velhos para cima. No relógio, o dano comum vem em
     * letra pequena; a grande fica para o crítico. As palavras (PERFEITA!, QUEBROU!, TONTO!...) saem uma por
     * vez, no alto da zona, longe do herói.
     */
    private fun numerosEAvisos(p: Pincel, ap: Aparelho, v: Vista, x0: Int, y0: Int, largura: Int, altura: Int, heroi: IntArray) {
        val hx = ondeEstaOHeroi().first
        val ocupados = mutableListOf(heroi)
        if (ap.redondo) {
            val pe = heroi[1] - 1
            val meia = ap.meiaLarguraNaFaixa(pe - 14, pe) - 4
            val teto = abaixoDoAlvo(ap)
            nomeDaHabilidade.naCabeca(p, heroi[0] + heroi[2] / 2, pe, ap.centroX - meia, ap.centroX + meia, teto, heroi[1] + heroi[3] + 1)
                ?.let { ocupados += it }
        }
        val numeros = batalha.efeitos.filterIsInstance<Efeito.Numero>()
        // Um aviso por vez: entre os que acabaram de sair, o mais importante; senão, o mais novo. Ele vai primeiro,
        // no alto da zona, e os números desviam dele.
        val avisos = numeros.filter { ehAviso(it) }
        val novos = avisos.filter { it.idade < AVISO_NOVO }
        val aviso = if (novos.isNotEmpty()) {
            novos.maxWithOrNull(compareBy<Efeito.Numero>({ prioridadeDoAviso(it) }, { -it.idade }))
        } else {
            avisos.minByOrNull { it.idade }
        }
        if (aviso != null) {
            val fonte = fonteDo(aviso, ap)
            val topoDaZona = v.yNaTela(v.yNoMundo(batalha.zonaY - batalha.zonaRaio * Aviso.ACHATAMENTO))
            var y = (topoDaZona + fonte.alturaMaiuscula + 6).coerceIn(y0 + 24, y0 + altura / 3) - aviso.subiu.roundToInt() / 2
            val meia = fonte.largura(aviso.texto) / 2 + 2
            // O nome da habilidade já está no lugar dele: o aviso fica logo acima ou, se ali não couber, logo abaixo.
            ocupados.drop(1).firstOrNull { o ->
                x0 + largura / 2 - meia < o[0] + o[2] && o[0] < x0 + largura / 2 + meia && y - 2 < o[1] + o[3] && o[1] < y + fonte.alturaMaiuscula + 2
            }?.let { o ->
                val acima = o[1] - fonte.alturaMaiuscula - 2
                y = if (acima >= abaixoDoAlvo(ap)) acima else o[1] + o[3] + 2
            }
            ocupados += intArrayOf(x0 + largura / 2 - meia, y - 2, 2 * meia, fonte.alturaMaiuscula + 4)
            numero(p, aviso, x0 + largura / 2, y, fonte)
        }
        for (e in numeros.filter { !ehAviso(it) }.sortedBy { it.idade }) {
            val fonte = fonteDo(e, ap)
            // A caixa do texto, com o contorno e 1 pixel de folga.
            val larguraDaCaixa = fonte.largura(e.texto) + 2
            val alturaDaCaixa = fonte.alturaMaiuscula + 3
            // Nasce acima da cabeça do dono (o monstro) ou do herói, e abre para fora.
            val dono = e.dono as? Inimigo
            val lado = when {
                dono != null -> if (dono.x >= hx) 1 else -1
                else -> if (h.esquerda) 1 else -1
            }
            val cabeca = if (dono != null) {
                v.yNaTela(v.yNoMundo(dono.y - dono.altura) - Bichos.de(dono.especie).altura - 2)
            } else {
                v.yNaTela(v.yNoMundo(e.y))
            }
            val x = v.xNaTela(v.xNoMundo(e.x)) + lado * (e.subiu * ABRE_O_NUMERO).roundToInt()
            val esquerda = x - larguraDaCaixa / 2
            var topo = cabeca - alturaDaCaixa - e.subiu.roundToInt()
            for (tentativa in 0 until 8) {
                val bate = ocupados.firstOrNull { o ->
                    esquerda < o[0] + o[2] && o[0] < esquerda + larguraDaCaixa && topo < o[1] + o[3] && o[1] < topo + alturaDaCaixa
                } ?: break
                topo = bate[1] - alturaDaCaixa
            }
            ocupados += intArrayOf(esquerda, topo, larguraDaCaixa, alturaDaCaixa)
            numero(p, e, x, topo + 1, fonte)
        }
    }

    /** No relógio, a primeira linha livre embaixo da caixa do alvo de agora. */
    private fun abaixoDoAlvo(ap: Aparelho): Int {
        val (nome, alvo) = nomeDoAlvo()
        if (alvo == null || !ap.redondo) return 0
        return caixaDoAlvo(ap, nome.uppercase(), NivelNaTela.de(alvo.nivel, h.nivel).largura(Fontes.mini, "NV")).y + ALTURA_DA_CAIXA_DO_ALVO + 2
    }

    /** A caixa do herói na interface (o corpo e o alcance da arma dos dois lados): x, y, largura e altura. */
    private fun caixaDoHeroi(v: Vista): IntArray {
        val (hx, hy, ha) = ondeEstaOHeroi()
        val esquerda = v.xNaTela(v.xNoMundo(hx - ALCANCE_NA_CAIXA))
        val direita = v.xNaTela(v.xNoMundo(hx + ALCANCE_NA_CAIXA))
        val topo = v.yNaTela(v.yNoMundo(hy - ha) - HeroiNaLuta.ALTURA - 3)
        val pe = v.yNaTela(v.yNoMundo(hy - ha)) + 2
        return intArrayOf(esquerda, topo, direita - esquerda, pe - topo)
    }

    /** As palavras que saem uma por vez no alto da zona (o "!" e o "0" ficam em cima do dono). */
    private fun ehAviso(e: Efeito.Numero) =
        e.texto.length > 1 && (e.tipo == TipoDeNumero.AVISO || e.tipo == TipoDeNumero.QUEBROU || e.tipo == TipoDeNumero.PERFEITA)

    private fun prioridadeDoAviso(e: Efeito.Numero) = when (e.tipo) {
        TipoDeNumero.PERFEITA -> 2
        TipoDeNumero.QUEBROU -> 1
        else -> 0
    }

    /** Quem está fora da tela ganha uma setinha vermelha na borda, apontando para ele. */
    private fun setasDeFora(p: Pincel, ap: Aparelho, v: Vista, x0: Int, y0: Int, largura: Int, altura: Int) {
        if (batalha.vitoria) return
        val cx = if (ap.redondo) ap.centroX else x0 + largura / 2
        val cy = if (ap.redondo) ap.centroY else y0 + altura / 2
        for (m in batalha.inimigos) {
            if (!m.vivo || m.estado == Estado.DORMINDO) continue
            val dx = (v.xNaTela(v.xNoMundo(m.x)) - cx).toFloat()
            val dy = (v.yNaTela(v.yNoMundo(m.y - m.altura)) - cy).toFloat()
            val d = sqrt(dx * dx + dy * dy)
            if (d < 1f) continue
            val ux = dx / d
            val uy = dy / d
            // A seta fica na borda: no círculo do relógio ou no retângulo do celular, um pouco para dentro.
            val limite = if (ap.redondo) {
                (ap.largura / 2 - 12).toFloat()
            } else {
                val kx = if (abs(ux) > 0.001f) (largura / 2 - 7) / abs(ux) else Float.MAX_VALUE
                val ky = if (abs(uy) > 0.001f) (altura / 2 - 7) / abs(uy) else Float.MAX_VALUE
                minOf(kx, ky)
            }
            if (d <= limite + 6f) continue
            seta(p, (cx + ux * limite).roundToInt(), (cy + uy * limite).roundToInt(), ux, uy)
        }
    }

    /** Um triângulo vermelho de contorno escuro, com a ponta na direção ([ux], [uy]). */
    private fun seta(p: Pincel, x: Int, y: Int, ux: Float, uy: Float) {
        val px = floatArrayOf(x + ux * 4f, x - ux * 2f - uy * 3.5f, x - ux * 2f + uy * 3.5f)
        val py = floatArrayOf(y + uy * 4f, y - uy * 2f + ux * 3.5f, y - uy * 2f - ux * 3.5f)
        fun dentro(qx: Float, qy: Float): Boolean {
            var positivo = false
            var negativo = false
            for (i in 0 until 3) {
                val j = (i + 1) % 3
                val c = (px[j] - px[i]) * (qy - py[i]) - (py[j] - py[i]) * (qx - px[i])
                if (c > 0f) positivo = true
                if (c < 0f) negativo = true
            }
            return !(positivo && negativo)
        }
        for (yy in y - 6..y + 6) for (xx in x - 6..x + 6) {
            val qx = xx + 0.5f
            val qy = yy + 0.5f
            if (dentro(qx, qy)) {
                p.ponto(xx, yy, Paleta.VIDA_INIMIGO)
            } else if (dentro(qx + 1f, qy) || dentro(qx - 1f, qy) || dentro(qx, qy + 1f) || dentro(qx, qy - 1f)) {
                p.ponto(xx, yy, Paleta.PRETO)
            }
        }
    }

    private fun barraDoMonstro(p: Pincel, m: Inimigo, cx: Int, y: Int, alvo: Boolean) {
        val largura = 14
        val x = cx - largura / 2
        p.retangulo(x - 1, y - 1, largura + 2, 5, Paleta.PRETO)
        p.retangulo(x, y, largura, 2, Paleta.BARRA_VAZIA)
        val cheio = (largura * m.vida.coerceIn(0, m.vidaMax)) / m.vidaMax
        p.linhaH(x, y, cheio, Paleta.VIDA_INIMIGO)
        p.linhaH(x, y + 1, cheio, Paleta.VIDA_INIMIGO_ESCURA)
        posturaDoMonstro(p, m, x, y + 2, largura)
        // Imune a controle (a elite e o chefe): um escudinho cinza ao lado da barra.
        if (m.imuneAControle > 0f && m.estado != Estado.TONTO) escudinho(p, x + largura + 2, y - 1)
        if (alvo) {
            val seta = Interface.SETA_BAIXO
            p.sprite(seta, cx - seta.largura / 2, y - seta.altura - 2 + ((t * 4f).toInt() % 2))
        }
    }

    /**
     * No relógio, a barrinha colada na cabeça: 12 pixels, 1 de vida e 1 de postura, com o contorno escuro (a barra
     * grande do celular tapava o herói). O alvo já tem o anel no chão.
     */
    private fun barrinhaDoMonstro(p: Pincel, m: Inimigo, cx: Int, y: Int) {
        val largura = 12
        val x = cx - largura / 2
        p.retangulo(x - 1, y - 1, largura + 2, 4, Cor.comAlfa(Paleta.PRETO, 210))
        p.linhaH(x, y, largura, Paleta.BARRA_VAZIA)
        p.linhaH(x, y, (largura * m.vida.coerceIn(0, m.vidaMax)) / m.vidaMax, Paleta.VIDA_INIMIGO)
        posturaDoMonstro(p, m, x, y + 1, largura)
    }

    /** A postura, 1 pixel embaixo da vida: amarela; laranja abaixo de 30%; quebrada, pisca. */
    private fun posturaDoMonstro(p: Pincel, m: Inimigo, x: Int, y: Int, largura: Int) {
        p.linhaH(x, y, largura, POSTURA_VAZIA)
        if (m.quebrado) {
            if ((t * 8f).toInt() % 2 == 0) p.linhaH(x, y, largura, FOGO[1])
            return
        }
        val fracao = (m.postura / m.posturaMax).coerceIn(0f, 1f)
        val cheio = ceil(largura * fracao).toInt()
        p.linhaH(x, y, cheio, if (fracao < 0.3f) FOGO[1] else POSTURA)
    }

    /** O escudinho cinza de quem está imune a controle: 3 pixels de largura, com a ponta embaixo. */
    private fun escudinho(p: Pincel, x: Int, y: Int) {
        p.retangulo(x - 1, y - 1, 5, 5, Paleta.PRETO)
        p.ponto(x + 1, y + 4, Paleta.PRETO)
        p.retangulo(x, y, 3, 3, ESCUDINHO)
        p.ponto(x + 1, y + 3, ESCUDINHO)
        p.ponto(x, y, Paleta.BRANCO)
    }

    /** No relógio, o número comum é pequeno e só o crítico é grande; as palavras são sempre pequenas. */
    private fun fonteDo(e: Efeito.Numero, ap: Aparelho) = when {
        e.tipo == TipoDeNumero.AVISO || e.tipo == TipoDeNumero.QUEBROU || e.tipo == TipoDeNumero.PERFEITA -> Fontes.mini
        ap.redondo && e.tipo != TipoDeNumero.CRITICO -> Fontes.mini
        else -> Fontes.normal
    }

    /** Um número (ou palavra) com a linha de cima das maiúsculas em [y]. */
    private fun numero(p: Pincel, e: Efeito.Numero, x: Int, y: Int, fonte: Fonte) {
        val cor = when (e.tipo) {
            TipoDeNumero.DANO -> Paleta.BRANCO
            TipoDeNumero.CRITICO -> Paleta.DESTAQUE
            TipoDeNumero.NO_HEROI -> Paleta.VIDA_INIMIGO
            TipoDeNumero.FOGO -> FOGO[2]
            TipoDeNumero.CURA -> Paleta.VIDA
            TipoDeNumero.OURO -> Paleta.OURO2
            TipoDeNumero.AVISO -> Paleta.OURO3
            TipoDeNumero.QUEBROU -> FOGO[1]
            TipoDeNumero.PERFEITA -> CIANO
            TipoDeNumero.SANGRAMENTO -> SANGUE
            TipoDeNumero.VENENO -> VENENO
        }
        // No fim, o número some.
        val alfa = if (e.fracao < 0.7f) 255 else (255 * (1f - (e.fracao - 0.7f) / 0.3f)).toInt()
        val tx = x - fonte.largura(e.texto) / 2
        val ty = y - fonte.topoMaiuscula
        // O crítico tem 1 pixel a mais de contorno no 1º quadro, e o número que cresce (somou mais um golpe), por 2.
        val cresceu = batalha.relogio - e.cresceu < 2 * QUADRO
        val contorno = if ((e.tipo == TipoDeNumero.CRITICO && e.idade < QUADRO) || cresceu) 2 else 1
        for (dy in -contorno..contorno) for (dx in -contorno..contorno) {
            if (dx != 0 || dy != 0) p.texto(e.texto, tx + dx, ty + dy, Cor.comAlfa(Paleta.PRETO, alfa), fonte)
        }
        p.texto(e.texto, tx, ty, Cor.comAlfa(cor, alfa), fonte)
    }

    private fun fracao(valor: Int, maximo: Int) = if (maximo <= 0) 0f else (valor.toFloat() / maximo).coerceIn(0f, 1f)

    /** O nome do alvo, o nível e a vida dele. */
    private fun nomeDoAlvo(): Pair<String, Inimigo?> {
        val m = batalha.alvo ?: return "" to null
        return m.especie.nome to m
    }

    // ---- Relógio ----------------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val v = vista(ap)
        val r = ap.largura / 2
        val cx = ap.centroX
        val cy = ap.centroY
        sobreOMundo(p, ap, v, 0, 0, ap.largura, ap.altura)

        // Vida (esquerda) e magia (direita) na borda da tela, enchendo de baixo para cima. A vida perdida fica
        // branca e escorre; com pouca vida, o arco fica vermelho e pisca, e a borda da tela também.
        val rExt = r - 3
        val rInt = r - 5
        val vida = fracao(h.vida, h.vidaMax)
        val (cheia, escura) = coresDaVida()
        Componentes.arco(p, cx, cy, rInt, rExt, 160f, 250f, vida, cheia, escura)
        escorreNoArco(p, cx, cy, rInt, rExt, 160f, 250f, vida, vidaDoHeroi.mostrada)
        Componentes.arco(p, cx, cy, rInt, rExt, 20f, -70f, fracao(h.magia, h.magiaMax), Paleta.MAGIA, Paleta.MAGIA_ESCURA)
        if (bordaDaVidaBaixa()) {
            val cor = Cor.comAlfa(VERMELHO, 210)
            for (dy in -r..r) {
                val fora = sqrt((r * r - dy * dy).toFloat()).toInt()
                val dentro = (r - BORDA_DA_VIDA_BAIXA).let { ri -> if (abs(dy) >= ri) 0 else sqrt((ri * ri - dy * dy).toFloat()).toInt() }
                if (fora <= dentro) continue
                p.linhaH(cx - fora, cy + dy, fora - dentro, cor)
                p.linhaH(cx + dentro, cy + dy, fora - dentro, cor)
            }
        }

        // O alvo no alto, em letra pequena para tapar pouco do terreno: o nome, o nível e a vida. A caixa sobe
        // o mais que pode e nunca desce até a zona da luta (veja [caixaDoAlvo]). Na ult, o nome dela toma o lugar.
        val (nome, alvo) = nomeDoAlvo()
        if (ultsNaTela.nomeAparece()) {
            if (!aberturaNaTela()) nomeDaUltNoRelogio(p, ap)
        } else if (alvo != null) {
            val m = Fontes.mini
            val n = NivelNaTela.de(alvo.nivel, h.nivel)
            val larguraDoNivel = n.largura(m, "NV")
            val c = caixaDoAlvo(ap, nome.uppercase(), larguraDoNivel)
            Interface.janela(p, c.x, c.y, c.largura, ALTURA_DA_CAIXA_DO_ALVO)
            val xNome = cx - (m.largura(c.nome) + 4 + larguraDoNivel) / 2
            p.texto(c.nome, xNome, c.y + 3, Paleta.TEXTO, m)
            n.desenhar(p, xNome + m.largura(c.nome) + 4, c.y + 3, m, "NV", m.topoMaiuscula)
            Interface.barra(p, c.x + 4, c.y + 9, c.largura - 8, alvo.vida, alvo.vidaMax, Paleta.VIDA_INIMIGO, Paleta.VIDA_INIMIGO_ESCURA)
            escorreNaBarra(p, c.x + 4, c.y + 9, c.largura - 8, alvo.vida, alvo.vidaMax, vidaDoAlvo.mostrada)
        }

        // O combo, à direita, por dentro do arco da magia, longe das palavras que sobem do herói.
        if (!batalha.vitoria) combo(p, cx + r * 86 / 100, cy - r * 22 / 100, alinharDireita = true)

        // Botões no arco de baixo (veja [BotoesDoRelogio]); a ult tem a barra de energia na borda.
        val b = BotoesDoRelogio(ap)
        val raioBotao = b.raio
        val (sx, sy) = b.simples
        botao(p, sx, sy, raioBotao, simples.icone, h.faltaSimples, h.recargaSimples)
        p.alvoRedondo(sx, sy, raioBotao + 2, BotaoDaLuta.SIMPLES)
        val (fx, fy) = b.forte
        botao(p, fx, fy, raioBotao, forte.icone, h.faltaForte, h.recargaForte)
        p.alvoRedondo(fx, fy, raioBotao + 2, BotaoDaLuta.FORTE)
        val (ex, ey) = b.esquiva
        esquiva(p, ex, ey, raioBotao + 2)
        p.alvoRedondo(ex, ey, raioBotao + 4, BotaoDaLuta.ESQUIVA)
        val (ux, uy) = b.ult
        Interface.botaoDaUlt(p, ux, uy, raioBotao + 1, ult.icone, h.energia.toFloat() / Energia.MAXIMA)
        p.alvoRedondo(ux, uy, raioBotao + 3, BotaoDaLuta.ULT)
        miraNoBotao(p, ap, ux, uy, raioBotao + 3)
        val pt = peito
        if (pt != null) {
            val (ax, ay) = b.peito
            botao(p, ax, ay, raioBotao, pt.icone, h.faltaPeito, h.recargaPeito)
            p.alvoRedondo(ax, ay, raioBotao + 2, BotaoDaLuta.PEITO)
        }
        if (pt != null) {
            val (px, py) = b.pocao
            Interface.botaoRedondo(p, px, py, b.raioDaPocao, Interface.POCAO, contador = h.pocoes)
            p.alvoRedondo(px, py, b.raioDaPocao + 2, BotaoDaLuta.POCAO)
        } else {
            val (px, py) = b.peito
            Interface.botaoRedondo(p, px, py, raioBotao - 3, Interface.POCAO, contador = h.pocoes)
            p.alvoRedondo(px, py, raioBotao, BotaoDaLuta.POCAO)
        }
        if (batalha.vitoria) {
            val largura = larguraDaVitoria()
            vitoria(p, cx, ap.altura - ap.ultimaLinhaComMeiaLargura(largura / 2 + 3))
        }
    }

    /**
     * O nome da ult no alto do relógio, como a caixa do alvo: o mais alto que a largura deixa e, se der, sem
     * descer até a zona da luta (grande se couber, senão menor).
     */
    private fun nomeDaUltNoRelogio(p: Pincel, ap: Aparelho) {
        val nome = batalha.ults.ult.nome
        val (_, cyDaZona) = centroDaZona(ap)
        val topoDaZona = ((cyDaZona - Batalha.ZONA * Aviso.ACHATAMENTO) * ap.escalaDoMundo - ap.sobraY) / ap.escala
        val largura = ap.largura - 24
        for (maximo in 2 downTo 1) {
            val corte = Cinema.corteQueCabe(nome, largura, maximo)
            val alto = Cinema.alturaDoLetreiro(corte.fator)
            val topo = ap.altura - ap.ultimaLinhaComMeiaLargura(Cinema.larguraDoLetreiro(nome, corte) / 2 + 2) + 2
            if (topo + alto + 2 <= topoDaZona || maximo == 1) {
                ultsNaTela.nome(p, ap.centroX, topo, largura, maximo)
                return
            }
        }
    }

    private fun botao(p: Pincel, cx: Int, cy: Int, raio: Int, icone: Sprite, falta: Float, recarga: Float) {
        val fracao = if (recarga <= 0f) 0f else (falta / recarga).coerceIn(0f, 1f)
        Interface.botaoRedondo(p, cx, cy, raio, icone, fracao, ceil(falta).toInt())
    }

    /**
     * A esquiva, com as cargas num arco por cima do botão: cheias, douradas; a que está voltando enche aos poucos
     * e, quando chega, pisca branca.
     */
    private fun esquiva(p: Pincel, cx: Int, cy: Int, raio: Int) {
        val e = h.esquiva
        val semCarga = e.cargas == 0
        val volta = if (e.falta > 0f) 1f - e.falta / e.recarga else 0f
        Interface.botaoRedondo(p, cx, cy, raio, IconesDasHabilidades.ESQUIVA, if (semCarga) 1f - volta else 0f, ceil(e.falta).toInt(), destaque = true)
        val longe = raio + 4f
        val passo = ESPACO_DAS_CARGAS / longe
        val acabouDeVoltar = e.falta > 0f && e.recarga - e.falta < BRILHO_DA_CARGA
        for (i in 0 until Esquiva.CARGAS) {
            val a = (i - (Esquiva.CARGAS - 1) / 2f) * passo
            val x = (cx + sin(a) * longe).roundToInt()
            val y = (cy - cos(a) * longe).roundToInt()
            p.retangulo(x - 2, y - 1, 5, 3, Paleta.PRETO)
            p.retangulo(x - 1, y - 2, 3, 5, Paleta.PRETO)
            val cor = when {
                i == e.cargas - 1 && acabouDeVoltar -> Paleta.BRANCO
                i < e.cargas -> Paleta.DESTAQUE
                i == e.cargas -> Cor.misturar(Paleta.BARRA_VAZIA, Paleta.DESTAQUE, volta * 0.7f)
                else -> Paleta.BARRA_VAZIA
            }
            p.linhaH(x - 1, y, 3, cor)
            p.linhaV(x, y - 1, 3, cor)
        }
    }

    /** O combo: quantos golpes seguidos sem apanhar e o bônus de dano. Só aparece a partir de 3. */
    private fun combo(p: Pincel, x: Int, y: Int, alinharDireita: Boolean) {
        val golpes = h.combo.golpes
        if (golpes < 3) return
        val numero = "$golpes"
        val f = Fontes.normal
        val img = Imagem(f.largura(numero) + 2, f.altura + 2)
        val q = Pincel(img)
        q.texto(numero, 1, 1, Paleta.DESTAQUE)
        // O número é desenhado em dobro, com contorno.
        val largura = img.largura * 2
        val x0 = if (alinharDireita) x - largura else x
        val ty = y - f.topoMaiuscula * 2
        for (dy in -1..1) for (dx in -1..1) {
            if (dx == 0 && dy == 0) continue
            val sombra = Imagem(img.largura, img.altura)
            for (i in img.pixels.indices) if (img.pixels[i] ushr 24 != 0) sombra.pixels[i] = Paleta.PRETO
            p.ampliada(sombra, x0 + dx, ty + dy, 2)
        }
        p.ampliada(img, x0, ty, 2)
        val m = Fontes.mini
        val rotulo = "GOLPES"
        val bonus = (h.combo.bonusDeDano * 100).roundToInt()
        val ry = ty + (f.topoMaiuscula + f.alturaMaiuscula) * 2 + 3
        val rx = if (alinharDireita) x - m.largura(rotulo) else x
        Componentes.textoComContorno(p, rotulo, rx, ry, Paleta.TEXTO, m)
        if (bonus > 0) {
            val b = "+$bonus%"
            Componentes.textoComContorno(p, b, if (alinharDireita) x - m.largura(b) else x, ry + m.altura + 2, Paleta.DESTAQUE, m)
        }
    }

    /** As cores da vida do herói: verdes, ou vermelhas piscando 2 vezes por segundo com menos de 25%. */
    private fun coresDaVida(): Pair<Int, Int> {
        if (!vidaBaixa()) return Paleta.VIDA to Paleta.VIDA_ESCURA
        val aceso = (batalha.relogio * 4f).toInt() % 2 == 0
        return if (aceso) VERMELHO_VIVO to VERMELHO else VERMELHO to VERMELHO_ESCURO
    }

    private fun vidaBaixa() = h.vivo && !batalha.acabou && h.vida < h.vidaMax * Batalha.VIDA_BAIXA

    /** A borda vermelha da vida baixa, acesa meio segundo a cada segundo. */
    private fun bordaDaVidaBaixa() = vidaBaixa() && (batalha.relogio * 2f).toInt() % 2 == 0

    /** O pedaço de vida perdido há pouco, em branco, numa barra de [Interface.barra]. */
    private fun escorreNaBarra(p: Pincel, x: Int, y: Int, largura: Int, valor: Int, maximo: Int, mostrada: Float) {
        if (maximo <= 0 || mostrada < 0f) return
        val cheio = largura - 2
        val atual = cheio * valor.coerceIn(0, maximo) / maximo
        val ate = (cheio * mostrada).roundToInt().coerceAtMost(cheio)
        if (ate > atual) p.retangulo(x + 1 + atual, y + 1, ate - atual, 3, Paleta.BRANCO)
    }

    /** O pedaço de vida perdido há pouco, em branco, no arco de [Componentes.arco] (de [de] até [ate]). */
    private fun escorreNoArco(
        p: Pincel, cx: Int, cy: Int, raioInterno: Int, raioExterno: Int, inicio: Float, fim: Float, de: Float, ate: Float,
    ) {
        if (ate <= de) return
        val vao = abs(fim - inicio)
        val sentido = if (fim >= inicio) 1f else -1f
        for (y in cy - raioExterno - 1..cy + raioExterno) {
            for (x in cx - raioExterno - 1..cx + raioExterno) {
                val dx = x + 0.5f - cx
                val dy = y + 0.5f - cy
                val r = sqrt(dx * dx + dy * dy)
                if (r < raioInterno || r >= raioExterno + 1) continue
                var rel = ((atan2(dy, dx) * 57.29578f - inicio) * sentido) % 360f
                if (rel < 0f) rel += 360f
                if (rel > vao) continue
                val t = rel / vao
                if (t > de && t <= ate) p.ponto(x, y, Paleta.BRANCO)
            }
        }
    }

    private fun textoDoOuro() = "+${Paridade.milhar(batalha.ouro)} ouro"

    private fun textoDoNivel() = if (niveisGanhos > 0) " +$niveisGanhos NV" else ""

    private fun larguraDaVitoria() =
        maxOf(Fontes.normal.largura("VITÓRIA!"), Fontes.normal.largura(textoDoOuro() + textoDoNivel())) + 16

    /** A janela da vitória: o ouro e, se a luta sobe o herói de nível, um "+1 NV" dourado ao lado, sem festa. */
    private fun vitoria(p: Pincel, cx: Int, y: Int) {
        val titulo = "VITÓRIA!"
        val ouro = textoDoOuro()
        val nivel = textoDoNivel()
        val largura = larguraDaVitoria()
        Interface.janela(p, cx - largura / 2, y, largura, 26, destaque = true)
        p.textoCentro(titulo, cx, y + 2, Paleta.DESTAQUE)
        val f = Fontes.normal
        val x = cx - f.largura(ouro + nivel) / 2
        p.texto(ouro, x, y + 13, Paleta.TEXTO)
        if (nivel.isNotEmpty()) p.texto(nivel, x + f.largura(ouro) + f.espacamento, y + 13, Paleta.OURO2)
    }

    // ---- Celular ----------------------------------------------------------------------------------

    private fun celular(p: Pincel, ap: Aparelho) {
        val v = vista(ap)
        val w = ap.largura
        val topo = ap.margemTopo
        val baseY = ap.altura - ap.margemBase
        val yPainel = yDoPainel(ap)
        sobreOMundo(p, ap, v, 0, topo, w, yPainel - topo)

        // O alvo no canto de cima, quantos monstros ainda há e a pausa.
        val (nome, alvo) = nomeDoAlvo()
        val fonte = Fontes.normal
        val m = Fontes.mini
        val nomeDaUlt = aberturaNaTela() || ultsNaTela.nome(p, w / 2, topo + 10, w - 44, 2)
        if (alvo != null && !nomeDaUlt) {
            val n = NivelNaTela.de(alvo.nivel, h.nivel)
            val larguraAlvo = maxOf(92, fonte.largura(nome) + n.largura(fonte, "Nv ") + 16)
            Interface.janela(p, 5, topo + 5, larguraAlvo, 23)
            p.texto(nome, 10, topo + 7, Paleta.TEXTO)
            n.desenhar(p, 10 + fonte.largura(nome) + 4, topo + 7, fonte, "Nv ", fonte.topoMaiuscula)
            Interface.barra(p, 10, topo + 19, larguraAlvo - 10, alvo.vida, alvo.vidaMax, Paleta.VIDA_INIMIGO, Paleta.VIDA_INIMIGO_ESCURA)
            escorreNaBarra(p, 10, topo + 19, larguraAlvo - 10, alvo.vida, alvo.vidaMax, vidaDoAlvo.mostrada)
        }
        val vivos = batalha.inimigos.count { it.vivo }
        if (vivos > 0 && !nomeDaUlt) {
            val restantes = if (vivos == 1) "1 MONSTRO" else "$vivos MONSTROS"
            // Embaixo da pausa: do outro lado, ela descia até a arena.
            val larguraDeles = m.largura(restantes)
            p.retangulo(w - 12 - larguraDeles, topo + 27, larguraDeles + 6, m.altura + 4, Cor.comAlfa(Paleta.PRETO, 150))
            p.texto(restantes, w - 9 - larguraDeles, topo + 29, Paleta.TEXTO, m)
        }
        Interface.botaoRedondo(p, w - 15, topo + 15, 9, Interface.PAUSA)
        p.alvoRedondo(w - 15, topo + 15, 13, BotaoDaLuta.PAUSA)
        if (!batalha.vitoria) combo(p, w - 8, topo + 46, alinharDireita = true)
        if (!nomeDaUlt) nomeDaHabilidade.faixa(p, topo + 40, w) { if (it) forte.icone else simples.icone }
        if (batalha.vitoria) vitoria(p, w / 2, topo + (yPainel - topo) / 3)

        // O painel de baixo: a ficha do herói.
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val y = yPainel + 5
        Interface.janela(p, 6, y, w - 12, 28)
        p.texto(h.nome, 12, y + 3, Paleta.TEXTO)
        p.texto("Nv ${h.nivel}", 12 + fonte.largura(h.nome) + 5, y + 3, Paleta.DESTAQUE)
        p.texto(classe, w - 12 - fonte.largura(classe), y + 3, Paleta.TEXTO_APAGADO)
        val yBarras = y + 17
        val (cheia, escura) = coresDaVida()
        // Os números vêm com ponto de milhar; com números longos (no fim do jogo), as barras encolhem.
        val textoDaVida = "${Paridade.milhar(h.vida)}/${Paridade.milhar(h.vidaMax)}"
        val textoDaMagia = "${h.magia}/${h.magiaMax}"
        val fixo = m.largura("HP") + m.largura("MP") + m.largura(textoDaVida) + m.largura(textoDaMagia) + 18
        val sobra = (w - 24 - fixo).coerceAtLeast(40)
        val barraDaVida = minOf(56, sobra * 56 / 100)
        val barraDaMagia = minOf(44, sobra - barraDaVida)
        var usado = Componentes.medidor(p, 12, yBarras, "HP", barraDaVida, h.vida, h.vidaMax, cheia, escura, mostrarNumero = false)
        usado += 2 + p.texto(textoDaVida, 12 + usado + 2, yBarras, Paleta.TEXTO, m)
        escorreNaBarra(p, 12 + m.largura("HP") + 2, yBarras, barraDaVida, h.vida, h.vidaMax, vidaDoHeroi.mostrada)
        // Com pouca vida, a borda do mundo pisca de vermelho.
        if (bordaDaVidaBaixa()) {
            val cor = Cor.comAlfa(VERMELHO, 210)
            val b = BORDA_DA_VIDA_BAIXA
            val alto = yPainel - topo
            p.retangulo(0, topo, w, b, cor)
            p.retangulo(0, yPainel - b, w, b, cor)
            p.retangulo(0, topo + b, b, alto - 2 * b, cor)
            p.retangulo(w - b, topo + b, b, alto - 2 * b, cor)
        }
        Componentes.medidor(p, 12 + usado + 10, yBarras, "MP", barraDaMagia, h.magia, h.magiaMax, Paleta.MAGIA, Paleta.MAGIA_ESCURA)

        // Os controles no pé da tela, onde os polegares ficam. À direita, a esquiva grande e, em volta
        // dela, a simples, a forte e a ult, maior, no alto do arco. A do peito fica embaixo e a poção,
        // perto do direcional.
        val ex = w - 38
        val ey = baseY - 3 - 53
        // O direcional se toca primeiro: os botões, por cima, ganham dele.
        val (dx, dy, dr) = direcional(ap)
        p.alvoRedondo(dx, dy, dr + 10, BotaoDaLuta.DIRECIONAL)
        esquiva(p, ex, ey, 20)
        p.alvoRedondo(ex, ey, 22, BotaoDaLuta.ESQUIVA)
        fun emVolta(angulo: Float, distancia: Int): Pair<Int, Int> {
            val a = angulo * 0.017453292f
            return (ex + cos(a) * distancia).roundToInt() to (ey + sin(a) * distancia).roundToInt()
        }
        val (sx, sy) = emVolta(180f, 45)
        botao(p, sx, sy, 16, simples.icone, h.faltaSimples, h.recargaSimples)
        p.alvoRedondo(sx, sy, 18, BotaoDaLuta.SIMPLES)
        val (fx, fy) = emVolta(228f, 45)
        botao(p, fx, fy, 16, forte.icone, h.faltaForte, h.recargaForte)
        p.alvoRedondo(fx, fy, 18, BotaoDaLuta.FORTE)
        val (ux, uy, ur) = botaoDaUlt(ap)
        Interface.botaoDaUlt(p, ux, uy, ur - 2, ult.icone, h.energia.toFloat() / Energia.MAXIMA)
        p.alvoRedondo(ux, uy, ur, BotaoDaLuta.ULT)
        miraNoBotao(p, ap, ux, uy, ur)
        peito?.let { pt ->
            val (ax, ay) = emVolta(132f, 48)
            botao(p, ax, ay, 16, pt.icone, h.faltaPeito, h.recargaPeito)
            p.alvoRedondo(ax, ay, 18, BotaoDaLuta.PEITO)
        }
        Interface.botaoRedondo(p, ex - 78, ey + 36, 11, Interface.POCAO, contador = h.pocoes)
        p.alvoRedondo(ex - 78, ey + 36, 14, BotaoDaLuta.POCAO)
        p.texto("ESQUIVA", ex - m.largura("ESQUIVA") / 2, ey + 24, Paleta.TEXTO_APAGADO, m)
        desenharDirecional(p, dx, dy)
    }

    /**
     * A mira da ult arrastada a partir do botão: uma alavanca do botão até o dedo, na cor da ult. Com o dedo de
     * volta no meio do botão, um X vermelho: soltar ali cancela.
     */
    private fun miraNoBotao(p: Pincel, ap: Aparelho, ux: Int, uy: Int, raio: Int) {
        val dedo = miraDoDedo ?: return
        if (!batalha.ults.carregando) return
        val cores = ultsNaTela.cores
        var dx = (dedo.first - ux).toFloat()
        var dy = (dedo.second - uy).toFloat()
        val d = sqrt(dx * dx + dy * dy)
        if (d <= meioDoBotao(raio)) {
            p.circuloCheio(ux, uy, raio - 2, Cor.comAlfa(VERMELHO_ESCURO, 200))
            val braco = raio / 3
            for (i in -braco..braco) {
                p.retangulo(ux + i - 1, uy + i - 1, 3, 3, VERMELHO_VIVO)
                p.retangulo(ux + i - 1, uy - i - 1, 3, 3, VERMELHO_VIVO)
            }
            return
        }
        val alavanca = alavancaDaMira(ap)
        if (d > alavanca) {
            dx *= alavanca / d
            dy *= alavanca / d
        }
        // O botão fica perto da beira: a ponta da alavanca não sai da tela.
        val kx = (ux + dx.roundToInt()).coerceIn(7, ap.largura - 8)
        val ky = (uy + dy.roundToInt()).coerceIn(7, ap.altura - 8)
        p.linha(ux, uy + 1, kx, ky + 1, Cor.comAlfa(Paleta.PRETO, 160))
        p.linha(ux, uy, kx, ky, cores[4])
        p.circuloCheio(kx, ky + 1, 7, Cor.comAlfa(Paleta.PRETO, 160))
        p.circuloCheio(kx, ky, 6, cores[3])
        p.circuloCheio(kx - 1, ky - 1, 3, cores[4])
    }

    /** O direcional: uma base redonda e o botão do polegar puxado para onde o herói anda. */
    private fun desenharDirecional(p: Pincel, cx: Int, cy: Int) {
        val r = RAIO_DO_DIRECIONAL
        p.circuloCheio(cx, cy, r + 1, Paleta.PRETO)
        p.circuloCheio(cx, cy, r, Paleta.JANELA_BORDA_INTERNA)
        p.circuloCheio(cx, cy, r - 2, Paleta.JANELA_FUNDO_CLARO)
        p.circuloCheio(cx, cy, r - 12, Cor.misturar(Paleta.JANELA_FUNDO_CLARO, Paleta.JANELA_FUNDO, 0.5f))
        for (i in 0 until 3) {
            p.linhaH(cx - i, cy - r + 5 + i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaH(cx - i, cy + r - 5 - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaV(cx - r + 5 + i, cy - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
            p.linhaV(cx + r - 5 - i, cy - i, 2 * i + 1, Paleta.TEXTO_APAGADO)
        }
        // O polegar vai para onde o herói anda (parado, fica no meio).
        val (dx, dy) = if (h.andando || h.arrancada > 0f) direcaoDoHeroi() else (0f to 0f)
        val kx = cx + (dx * 10f).roundToInt()
        val ky = cy + (dy * 10f).roundToInt()
        p.circuloCheio(kx, ky + 1, 13, Paleta.PRETO)
        p.circuloCheio(kx, ky, 12, Paleta.JANELA_BORDA)
        p.circuloCheio(kx, ky, 11, Cor.misturar(Paleta.JANELA_BORDA, Paleta.TEXTO_APAGADO, 0.45f))
        p.circuloCheio(kx - 2, ky - 2, 6, Cor.misturar(Paleta.JANELA_BORDA, Paleta.BRANCO, 0.4f))
    }

    /** Para onde o herói está indo, pelo último passo, ou o lado para que olha. */
    private fun direcaoDoHeroi(): Pair<Float, Float> {
        val n = sqrt(andouX * andouX + andouY * andouY)
        if (n > 0.01f) return andouX / n to andouY / n
        return (if (h.esquerda) -1f else 1f) to 0f
    }

    companion object {
        /** O raio do direcional do celular. */
        const val RAIO_DO_DIRECIONAL = 32

        /**
         * A alavanca da mira da ult vai até tantos pixels do botão (com o dedo ali, a mira chega no alcance todo): o
         * bastante para caber entre o botão e a beira da tela.
         */
        fun alavancaDaMira(ap: Aparelho) = if (ap.redondo) 24f else 30f

        /** O meio do botão da ult de [raio]: o dedo que volta para ele, depois de mirar, cancela. */
        fun meioDoBotao(raio: Int) = raio * 0.45f

        /**
         * O meio do botão da ult e o raio do toque dele, na interface: no relógio, no arco de baixo (veja
         * [BotoesDoRelogio]); no celular, no alto do arco da esquiva.
         */
        fun botaoDaUlt(ap: Aparelho): Triple<Int, Int, Int> {
            if (ap.redondo) {
                val b = BotoesDoRelogio(ap)
                return Triple(b.ult.first, b.ult.second, b.raio + 3)
            }
            val ex = ap.largura - 38
            val ey = ap.altura - ap.margemBase - 3 - 53
            val a = 278f * 0.017453292f
            return Triple((ex + cos(a) * 47).roundToInt(), (ey + sin(a) * 47).roundToInt(), 20)
        }

        /** No celular: o meio do direcional e o raio dele, na interface. */
        fun direcional(ap: Aparelho): Triple<Int, Int, Int> {
            val baseY = ap.altura - ap.margemBase
            val ey = baseY - 3 - 53
            return Triple(50, ey - 8, RAIO_DO_DIRECIONAL)
        }

        // ---- Onde a zona da luta fica na tela ----------------------------------------------------

        /**
         * O centro da zona da luta na camada do mundo de [ap], na escala da luta ([Aparelho.escalaDaLuta]). No
         * relógio, [ACIMA_DO_MEIO] do raio da tela acima do meio, por causa dos botões de baixo; no celular, no meio
         * da área da luta, entre o alvo, no alto, e o painel.
         */
        fun centroDaZona(ap: Aparelho): Pair<Float, Float> {
            val em = ap.escalaDaLuta.toFloat()
            val meio = ap.larguraPx / 2f / em
            if (ap.redondo) return meio to meio * (1f - ACIMA_DO_MEIO)
            fun noMundo(y: Int) = (ap.sobraY + y * ap.escala) / em
            val topo = noMundo(ap.margemTopo + Aparelho.TOPO_DA_LUTA)
            val painel = noMundo(ap.altura - ap.margemBase - PAINEL_DA_LUTA)
            // O que sobra em volta da zona e das cabeças de quem está no alto dela vai metade para cada lado.
            val zona = Batalha.ZONA * Aviso.ACHATAMENTO
            return meio to topo + CABECA + zona + (painel - topo - CABECA - 2f * zona) / 2f
        }

        /** Onde a caixa do alvo acaba no relógio, na interface, e o máximo que a câmera sobe por um chefe alto. */
        private const val FIM_DO_ALVO_NO_RELOGIO = 19
        private const val SUBIDA_MAXIMA = 26f

        /** No relógio, o centro da zona fica esta parte do raio da tela acima do meio. */
        const val ACIMA_DO_MEIO = 0.1f

        /** A cabeça de quem luta, acima dos pés, em pixels do mundo: ela também tem de caber na tela. */
        const val CABECA = 24f

        /** Quem está na beira da zona aparece com tanto espaço dos lados, em pixels do mundo (veja [escorregao]). */
        private const val FOLGA_DO_LADO = 17f

        /** O mais longe que a câmera vai para o lado na cena da ult, em pixels do mundo. */
        private const val NA_CENA_DA_ULT = 46f

        /** A caixa do alvo no alto do relógio, na interface, com o nome que coube nela. */
        internal class CaixaDoAlvo(val x: Int, val y: Int, val largura: Int, val nome: String)

        /** A altura da caixa do alvo do relógio, sem o contorno preto (1 pixel em volta). */
        internal const val ALTURA_DA_CAIXA_DO_ALVO = 16

        /**
         * A caixa do alvo no alto do relógio: o mais alto que a largura dela deixa, sem descer até a zona da luta
         * (o contorno de baixo fica acima do anel). Se o [nome] inteiro não couber, fica a primeira palavra; se nem
         * ela couber, ela é cortada.
         */
        internal fun caixaDoAlvo(ap: Aparelho, nome: String, nivel: String): CaixaDoAlvo =
            caixaDoAlvo(ap, nome, Fontes.mini.largura(nivel))

        /** A [caixaDoAlvo] com o nível de [larguraDoNivel] pixels (a caveira não é texto). */
        internal fun caixaDoAlvo(ap: Aparelho, nome: String, larguraDoNivel: Int): CaixaDoAlvo {
            val m = Fontes.mini
            val (_, cy) = centroDaZona(ap)
            val topoDaZona = ((cy - Batalha.ZONA * Aviso.ACHATAMENTO) * ap.escalaDoMundo - ap.sobraY) / ap.escala
            var texto = nome
            while (true) {
                val largura = m.largura(texto) + 4 + larguraDoNivel + 12
                val y = ap.altura - ap.ultimaLinhaComMeiaLargura(largura / 2 + 3)
                if (y + ALTURA_DA_CAIXA_DO_ALVO + 1 <= topoDaZona || texto.length <= 1) {
                    return CaixaDoAlvo(ap.centroX - largura / 2, y, largura, texto)
                }
                val espaco = texto.indexOf(' ')
                texto = if (espaco > 0) texto.substring(0, espaco) else texto.dropLast(1)
            }
        }

        /** Um quadro da animação (as piscadas e os esmagamentos contam em quadros de 1/30 s). */
        private const val QUADRO = 1f / 30f

        /** Segundos que a barrinha de vida fica em quem apanhou (o alvo e quem está quebrado têm sempre). */
        const val BARRA_DEPOIS_DO_GOLPE = 2.5f

        /** A caixa do herói vai até tantos pixels do mapa para cada lado dele: o corpo e o golpe da arma. */
        private const val ALCANCE_NA_CAIXA = 14f

        /** Quanto o número abre para o lado, por pixel que sobe. */
        private const val ABRE_O_NUMERO = 0.8f

        /** Segundos em que um aviso ainda é novo: um mais importante que saia junto toma o lugar dele. */
        private const val AVISO_NOVO = 0.35f

        /** As partículas do golpe que têm luz própria. */
        private val COM_LUZ = setOf(
            TipoDeParticula.BRASAS, TipoDeParticula.FLOCO, TipoDeParticula.LUZ, TipoDeParticula.DRENO, TipoDeParticula.CURA,
        )

        /** A vida perdida fica branca este tempo na barra e depois escorre em [ESCORRE] s. */
        private const val ESPERA_DA_VIDA = 0.2f
        private const val ESCORRE = 0.4f

        /**
         * No começo da luta: a câmera desliza até a zona e o anel se abre em [ABERTURA_DA_ZONA] s; o "!" fica
         * [EXCLAMACAO] s.
         */
        private const val ABERTURA_DA_ZONA = 0.3f
        private const val EXCLAMACAO = 0.5f

        /** Pixels entre uma carga da esquiva e a outra, no arco por cima do botão. */
        private const val ESPACO_DAS_CARGAS = 6.4f

        /** Segundos que a carga que acabou de voltar fica branca. */
        private const val BRILHO_DA_CARGA = 0.12f

        /** O herói a até [AVISO_DA_BORDA] pixels da borda: o trecho do anel a ±[TRECHO_DA_BORDA] dele pisca de vermelho. */
        private const val AVISO_DA_BORDA = 10f
        private const val TRECHO_DA_BORDA = 25f * PI.toFloat() / 180f
        private const val DUAS_PI = 2f * PI.toFloat()

        /** Fora da arena, metade dos pixels do chão leva esta parte de preto. */
        private const val ESCURO_DE_FORA = 0.35f

        /** A altura do pulinho do herói no começo, em pixels. */
        private const val ALTURA_DO_PULINHO = 8f

        /** Abaixo desta parte da vida, o herói ofega. */
        private const val OFEGA = 0.1f

        /** A largura, em pixels da interface, da borda vermelha da vida baixa. */
        private const val BORDA_DA_VIDA_BAIXA = 2

        private val VERMELHO = Cor.rgb(0xE8283A)
        private val VERMELHO_VIVO = Cor.rgb(0xFF5A4A)
        private val VERMELHO_ESCURO = Cor.rgb(0x7A1420)
        private val ROXO = Cor.rgb(0xA070E0)
        private val ROXO_VIVO = Cor.rgb(0xD0A8FF)
        private val CIANO = Cor.rgb(0x6EF0F8)
        private val SANGUE = Cor.rgb(0xD83848)
        private val VENENO = Cor.rgb(0x78D858)
        private val GELO = Cor.rgb(0xB4ECFA)
        private val FUMACA_CLARA = Cor.rgb(0x8A8490)
        private val BRILHO_DA_MARCA = Cor.rgb(0xFFF4E0)

        /** A barra de postura: amarela, com o fundo escuro; o escudinho cinza da imunidade a controle. */
        private val POSTURA = Cor.rgb(0xF0C434)
        private val POSTURA_VAZIA = Cor.rgb(0x3A3222)
        private val ESCUDINHO = Cor.rgb(0x9AA0A8)
        private val FUMACA_ESCURA = Cor.rgb(0x18141A)
        private val FUMACA_VERMELHA = Cor.rgb(0x4A1418)
        private val LENTO = Cor.rgb(0x3A4A7A)
        private val FORA_DA_ARENA = Cor.rgb(0x1C1A34)

        /** Quanto os golpes, os tiros e as magias iluminam em volta deles. */
        private const val BRILHO_DOS_GOLPES = 0.7f

        /** A coisa gigante que a ult chama, atrás do herói, no escuro da carga. */
        private const val BRILHO_DA_INVOCACAO = 0.4f

        /** O rastro da lâmina e o estouro do acerto são claros e grandes: iluminam menos, para não virarem uma mancha branca. */
        private const val BRILHO_DO_RASTRO = 0.28f
        private const val BRILHO_DOS_TIROS = 0.42f
        private val FURTIVO = Cor.rgb(0xD8F4FF)
        private val SOMBRA_FURTIVA = Cor.rgb(0x1C2A30)
        private val ECO = Cor.rgb(0x9AD8FF)
        private val APANHOU = Cor.rgb(0xFF4040)
        private val ESCUDO = Cor.rgb(0xA8E0FF)
        private val POEIRA = Cor.rgb(0xC8B48A)
        private val FUMACA = Cor.rgb(0x5A5460)
        private val PENA = Cor.rgb(0x1E1927)
        private val PENA_CLARA = Cor.rgb(0x46466A)
        private val BRASA = Cor.rgb(0xE8601C)
        private val BRASA_CLARA = Cor.rgb(0xFFB040)
        private val CINZA = listOf(Cor.rgb(0x2A2420), Cor.rgb(0x3A322C), Cor.rgb(0x52463C), Cor.rgb(0x6E6258))
        private val FOGO = listOf(Cor.rgb(0xC8301C), Cor.rgb(0xF2701E), Cor.rgb(0xFFB838), Cor.rgb(0xFFF2A8))
    }
}

/**
 * O nível do monstro na tela, na cor da diferença de poder para o herói (dL, veja [Paridade.diferenca]): cinza bem
 * abaixo dele, verde abaixo, branco perto, amarelo acima e vermelho bem acima. Com 6 pontos ou mais acima, uma
 * caveira de 5 × 5 toma o lugar do número. Assim o jogador não precisa saber quantos níveis são "3 abaixo".
 */
internal class NivelNaTela(val nivel: Int, val cor: Int, val caveira: Boolean) {
    /** A largura do [prefixo] e do número (ou da caveira) na [fonte]. */
    fun largura(fonte: Fonte, prefixo: String): Int =
        fonte.largura(prefixo) + fonte.espacamento + if (caveira) CAVEIRA.size else fonte.largura("$nivel")

    /** Desenha o [prefixo] e o número (ou a caveira, no meio da altura das maiúsculas) a partir de ([x], [y]). */
    fun desenhar(p: Pincel, x: Int, y: Int, fonte: Fonte, prefixo: String, topo: Int) {
        p.texto(prefixo, x, y, cor, fonte)
        val xn = x + fonte.largura(prefixo) + fonte.espacamento
        if (!caveira) {
            p.texto("$nivel", xn, y, cor, fonte)
            return
        }
        val yc = y + topo + (fonte.alturaMaiuscula - CAVEIRA.size) / 2
        for ((l, linha) in CAVEIRA.withIndex()) for ((c, ch) in linha.withIndex()) if (ch == '#') p.ponto(xn + c, yc + l, cor)
    }

    companion object {
        fun de(nivelDoMonstro: Int, nivelDoHeroi: Int): NivelNaTela {
            val dL = Paridade.diferenca(nivelDoMonstro, nivelDoHeroi)
            return NivelNaTela(nivelDoMonstro, corDoNivel(dL), dL >= CAVEIRA_A_PARTIR)
        }

        /** A cor do nível pela diferença de poder [dL]. */
        fun corDoNivel(dL: Float): Int = when {
            dL <= -6f -> Paleta.PEDRA2
            dL <= -2f -> Paleta.GRAMA4
            dL < 2f -> Paleta.BRANCO
            dL < 4f -> Paleta.DESTAQUE
            else -> Cor.rgb(0xFF5A4A)
        }

        /** Com tantos pontos de poder acima do herói, ou mais, o número vira caveira. */
        const val CAVEIRA_A_PARTIR = 6f

        private val CAVEIRA = listOf(".###.", "#####", "#.#.#", ".###.", ".#.#.")
    }
}
