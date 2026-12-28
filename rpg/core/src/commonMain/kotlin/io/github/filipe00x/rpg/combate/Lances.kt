package io.github.filipe00x.rpg.combate

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Os lances: com que a ult e as habilidades são feitas. [Lances] junta as peças (a onda, a faixa, a queda, a zona,
 * o tiro, o salto, a corrida, a armadilha) e o que elas fazem nos monstros e no herói. As peças andam todas em
 * [UltsDoHeroi] e a tela as desenha do mesmo jeito; o que muda de uma para a outra é o elemento, a escala do dano
 * e o tamanho do impacto: [LancesDaUlt] bate forte e pisca a vista, [LancesDaHabilidade] é do dia a dia.
 */

/** As peças e os efeitos de um golpe especial do herói, no [elemento] dele. */
internal abstract class Lances(val u: UltsDoHeroi, val elemento: Elemento) {
    val b: Batalha get() = u.batalha
    val h: Lutador get() = u.heroi

    /** O nome do que está saindo: aparece no reforço que não tem nome próprio. */
    abstract val nome: String

    /** O monstro da mira, se ela tem um. */
    abstract val alvo: Inimigo?

    /** Os impactos grandes (a ult e as fortes) espalham mais; os pequenos ficam no lugar. */
    protected open val grande: Boolean get() = true

    /** Como a tela mostra o herói ganhando um reforço. */
    protected open val aura: Visual get() = Visual.AURA

    /** O impacto pisca a vista inteira (só o da ult). */
    protected open val pisca: Boolean get() = true

    /** Qual golpe da sequência está saindo, e quantos ela tem. */
    protected open val vez: Int get() = 0
    protected open val vezes: Int get() = 1

    /** O nome do reforço sobe em cima do herói (nas habilidades, o nome delas já aparece). */
    protected open val anuncia: Boolean get() = true

    /** O dano bruto de 1%, já com a força do herói. */
    abstract val umPorCento: Float

    /** Uma pancada de [pct]% em [m]. Devolve o dano que entrou. */
    abstract fun bater(m: Inimigo, pct: Float, elemento: Elemento = this.elemento): Int

    // ---- As peças -----------------------------------------------------------------------------------

    fun impacto(
        x: Float,
        y: Float,
        raio: Float,
        visual: Visual,
        forte: Boolean = grande,
        angulo: Float = 0f,
        abertura: Float = VOLTA,
        comprimento: Float = 0f,
        largura: Float = 0f,
        velocidade: Float = 0f,
        elemento: Elemento = this.elemento,
    ) {
        b.efeitos += ImpactoDaUlt(x, y, raio, elemento, visual, forte, angulo, abertura, comprimento, largura, velocidade, pisca, vez, vezes)
    }

    /** O impacto miúdo de um golpe que acerta (cada flecha, cada corte da dança, cada mordida). */
    fun impactoMiudo(m: Inimigo, raio: Float, visual: Visual) = impacto(m.x, m.y, raio, visual, forte = false)

    /** Uma onda que abre de ([x], [y]) e pega quem ela alcança. Com [resto], ela deixa a marca no chão. */
    fun onda(
        x: Float,
        y: Float,
        raio: Float,
        visual: Visual,
        angulo: Float = 0f,
        abertura: Float = VOLTA,
        duracao: Float = 0.22f,
        elemento: Elemento = this.elemento,
        forte: Boolean = grande,
        resto: Float = RESTO,
        aoPegar: (Inimigo) -> Unit,
    ) {
        u.juntar(OndaDaUlt(x, y, raio, angulo, abertura, visual, elemento, duracao, aoPegar))
        if (resto > 0f) b.efeitos += RestoDaUlt(x, y, raio, elemento, visual, angulo, abertura, duracao = resto)
        impacto(x, y, raio, visual, forte, angulo, abertura, elemento = elemento)
    }

    /** Uma faixa reta que corre de ([x], [y]) no [angulo] até a borda da zona, no máximo. */
    fun faixa(
        x: Float,
        y: Float,
        angulo: Float,
        comprimento: Float,
        largura: Float,
        velocidade: Float,
        visual: Visual,
        paraNoPrimeiro: Boolean = false,
        volta: Boolean = false,
        fica: Float = 0f,
        elemento: Elemento = this.elemento,
        aoPegar: (Inimigo, Float) -> Unit,
    ) {
        val ate = min(comprimento, u.ateABorda(x, y, angulo))
        if (ate < 4f) return
        if (paraNoPrimeiro) {
            u.juntar(
                FaixaDaUlt(x, y, angulo, ate, largura, velocidade, true, volta, visual, elemento, fica) { m, ao ->
                    impacto(m.x, m.y, if (grande) 18f else 12f, visual, elemento = elemento)
                    aoPegar(m, ao)
                },
            )
            return
        }
        u.juntar(FaixaDaUlt(x, y, angulo, ate, largura, velocidade, false, volta, visual, elemento, fica, aoPegar))
        impacto(
            x, y, 0f, visual, angulo = angulo, comprimento = ate, largura = max(largura, 8f), velocidade = velocidade, elemento = elemento,
        )
    }

    fun queda(x: Float, y: Float, raio: Float, atraso: Float, visual: Visual, deX: Float = x, deY: Float = y, elemento: Elemento = this.elemento, aoCair: () -> Unit) {
        u.juntar(QuedaDaUlt(x, y, raio, atraso, visual, elemento, deX, deY, aoCair))
    }

    fun zona(
        x: Float,
        y: Float,
        raio: Float,
        duracao: Float,
        tique: Float,
        visual: Visual,
        noHeroi: Boolean = false,
        angulo: Float = 0f,
        comprimento: Float = 0f,
        impacto: Boolean = false,
        elemento: Elemento = this.elemento,
        aoAcabar: ((ZonaDaUlt) -> Unit)? = null,
        canaliza: Boolean = noHeroi && visual != Visual.SUPERNOVA,
        aoTique: (ZonaDaUlt) -> Unit,
    ) {
        u.juntar(ZonaDaUlt(x, y, raio, duracao, tique, visual, elemento, noHeroi, angulo, comprimento, aoAcabar, canaliza, aoTique))
        if (impacto) impacto(x, y, raio, visual, elemento = elemento)
    }

    /** Quem está dentro da zona [z] agora. */
    fun dentro(z: ZonaDaUlt): List<Inimigo> = u.vivos().filter { z.dentro(u, it) }

    /** Um tiro que segue [m] (ou vai até ([paraX], [paraY])). Sem [deX], ele sai da mão do herói. */
    fun projetil(
        m: Inimigo?,
        visual: Visual,
        velocidade: Float,
        paraX: Float = 0f,
        paraY: Float = 0f,
        deX: Float = h.x + if (h.esquerda) -6f else 6f,
        deY: Float = h.y - 10f,
        elemento: Elemento = this.elemento,
        aoChegar: (Inimigo?) -> Unit,
    ) {
        u.juntar(
            ProjetilDaUlt(deX, deY, m, paraX, paraY, velocidade, visual, elemento) { o ->
                if (o != null) impacto(o.x, o.y, 12f, visual, forte = false, elemento = elemento)
                aoChegar(o)
            },
        )
    }

    fun golpes(m: Inimigo, vezes: Int, intervalo: Float, visual: Visual, prende: Boolean = true, aoGolpe: (Inimigo, Int) -> Unit) {
        if (prende) h.esquerda = m.x < h.x
        // O golpe único (a machadada) estoura grande; os seguidos, cada um um pouco.
        u.juntar(
            GolpesDaUlt(m, vezes, intervalo, visual, elemento, prende) { o, i ->
                if (vezes == 1) impacto(o.x, o.y, 26f, visual) else impactoMiudo(o, 14f, visual)
                aoGolpe(o, i)
            },
        )
    }

    fun salto(x: Float, y: Float, duracao: Float, altura: Float, visual: Visual, aoPousar: () -> Unit) {
        val (px, py) = b.lugarSeguro(x, y) ?: (h.x to h.y)
        if (abs(px - h.x) > 0.5f) h.esquerda = px < h.x
        u.juntar(SaltoDaUlt(h.x, h.y, px, py, duracao, altura, visual, elemento, aoPousar))
    }

    fun corrida(angulo: Float, comprimento: Float, largura: Float, velocidade: Float, visual: Visual, aoPassar: (Inimigo) -> Unit) {
        if (visual != Visual.RECUO) h.esquerda = cos(angulo) < 0f
        val ate = min(comprimento, u.ateABorda(h.x, h.y, angulo) - 2f)
        if (ate < 2f) return
        u.juntar(CorridaDaUlt(h.x, h.y, angulo, ate, largura, velocidade, visual, elemento, aoPassar))
        if (visual != Visual.RECUO) {
            impacto(h.x, h.y, 0f, visual, angulo = angulo, comprimento = ate, largura = max(largura, 12f), velocidade = velocidade)
        }
    }

    fun cadeia(
        maximo: Int,
        intervalo: Float,
        teleporta: Boolean,
        visual: Visual,
        proximo: (Int, Inimigo?) -> Inimigo?,
        aoSaltar: (Inimigo, Int) -> Unit,
    ) {
        if (maximo <= 0) return
        if (teleporta) h.invulneravel = max(h.invulneravel, maximo * intervalo + 0.2f)
        u.juntar(
            CadeiaDaUlt(maximo, intervalo, teleporta, visual, elemento, h.x, h.y - 10f, proximo) { m, i ->
                impactoMiudo(m, 14f, visual)
                aoSaltar(m, i)
            },
        )
    }

    /** Um canal de [abertura] graus que segue o alvo (ou a mira do jogador) enquanto dura. */
    fun canal(
        angulo: Float,
        abertura: Float,
        raio: Float,
        duracao: Float,
        tique: Float,
        passo: Float,
        visual: Visual,
        aoTique: (CanalDaUlt) -> Unit,
    ) {
        u.juntar(CanalDaUlt(angulo, abertura, raio, duracao, tique, passo, visual, elemento, alvo ?: b.alvo, aoTique))
        impacto(h.x, h.y, raio, visual, angulo = angulo, abertura = abertura * GRAU)
    }

    /** Quem está no leque do canal [c] agora. */
    fun dentro(c: CanalDaUlt): List<Inimigo> = u.vivos().filter { u.naOnda(it, h.x, h.y, c.raio, c.angulo, c.abertura * GRAU) }

    fun marca(m: Inimigo, duracao: Float, visual: Visual, aoAcabar: (() -> Unit)? = null) {
        u.juntar(MarcaNoMonstro(m, duracao, visual, elemento, aoAcabar))
        if (visual != Visual.CRAVADO) impacto(m.x, m.y, 18f, visual)
    }

    fun depois(segundos: Float, acao: () -> Unit) {
        if (segundos <= 0f) acao() else u.juntar(AgendaDaUlt(segundos, acao))
    }

    /**
     * De perto: salta até o [alvo], se ele está a até [salta] px; senão, bate em quem estiver na frente. Encostado
     * nele, a [acao] sai na hora.
     */
    fun perto(salta: Float, acao: (Inimigo) -> Unit) {
        val m = alvo?.takeIf { it.vivo && distanciaNoChao(h.x, h.y, it.x, it.y) <= salta + it.raio }
            ?: u.vivos().filter { u.naOnda(it, h.x, h.y, 24f, u.frente(), 120f * GRAU) }.minByOrNull { distanciaNoChao(h.x, h.y, it.x, it.y) }
            ?: return
        val d = distanciaNoChao(h.x, h.y, m.x, m.y)
        if (d <= m.raio + 14f) {
            acao(m)
            return
        }
        val a = anguloNoChao(h.x, h.y, m.x, m.y)
        val chega = m.raio + 9f
        salto(m.x - cos(a) * chega, m.y - sin(a) * chega * Aviso.ACHATAMENTO, 0.14f + d / 500f, 8f, Visual.SALTO) {
            if (m.vivo) acao(m)
        }
    }

    // ---- O que fazem nos monstros ---------------------------------------------------------------------

    fun empurrar(m: Inimigo, deX: Float, deY: Float, distancia: Float, dano: Int) {
        if (m.vivo) b.empurrar(m, deX, deY, distancia, dano)
    }

    /** Empurra [m] [distancia] px no [angulo] (no chão). */
    fun empurrarPara(m: Inimigo, angulo: Float, distancia: Float, dano: Int) {
        empurrar(m, m.x - cos(angulo) * 10f, m.y - sin(angulo) * 10f * Aviso.ACHATAMENTO, distancia, dano)
    }

    fun puxar(m: Inimigo, x: Float, y: Float, distancia: Float) = b.golpes.puxar(m, x, y, distancia)

    fun atordoar(m: Inimigo, segundos: Float, aviso: String = "TONTO!") {
        if (m.vivo) b.atordoar(m, b.golpes.controle(m, segundos), aviso)
    }

    fun congelar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.congelar(m, segundos)
    }

    fun esfriar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.esfriar(m, segundos)
    }

    /**
     * Uma ferida que dura: [pct] por segundo, por [segundos] (a mordida, o retalho, o veneno da kris, a lava). Com
     * [contagio], a cada 2 s ela passa a 1 vizinho a até 30 px.
     */
    fun ferida(m: Inimigo, pct: Float, segundos: Float, tipo: TipoDeNumero, contagio: Boolean = false) {
        if (!m.vivo) return
        m.feridaPorSegundo = max(m.feridaPorSegundo, pct * umPorCento)
        m.ferida = max(m.ferida, segundos)
        m.tipoDaFerida = tipo
        if (contagio) m.contagio = UltsDoHeroi.CONTAGIO
    }

    // ---- O que fazem no herói ---------------------------------------------------------------------------

    fun drenar(dano: Int, parte: Float) {
        if (dano > 0) curarVida(max(1, (dano * parte).roundToInt()))
    }

    fun curar(parte: Float) = curarVida(max(1, (h.vidaMax * parte).roundToInt()))

    fun curarVida(quanto: Int) {
        val cura = min(h.vidaMax - h.vida, quanto)
        if (cura <= 0) return
        h.vida += cura
        h.curou = Batalha.PISCADA_DA_CURA
    }

    fun escudo(parte: Float, segundos: Float) {
        h.escudo = max(h.escudo, (h.vidaMax * parte).roundToInt())
        h.duracaoDoEscudo = max(h.duracaoDoEscudo, segundos)
    }

    /** Acende o reforço [r] no herói por [segundos]: o nome sobe e a aura estoura em volta dele. */
    fun reforcar(r: Reforco, segundos: Float) {
        u.acender(r, segundos)
        if (anuncia) b.numero(h.x, h.y - 30f, UltsDoHeroi.NOMES_DOS_REFORCOS[r] ?: nome.uppercase(), TipoDeNumero.AVISO)
        if (r != Reforco.SUMIDO && r != Reforco.SOMBRA && r != Reforco.NEVOA) impacto(h.x, h.y, UltsDoHeroi.RAIO_DA_AURA, aura)
    }

    companion object {
        const val VOLTA = (2.0 * PI).toFloat()
        const val GRAU = (PI / 180.0).toFloat()
    }
}

/** Os lances da ult da arma: na escala da ult, com o impacto que pisca a vista. */
internal class LancesDaUlt(u: UltsDoHeroi) : Lances(u, u.ult.elemento) {
    override val nome get() = u.ult.nome
    override val alvo get() = u.alvo

    /** A primeira pancada da ult para a luta um instante; as outras, não. */
    var parou = false

    override val umPorCento: Float get() = UltsDoHeroi.POR_CENTO * h.forca

    /**
     * Uma pancada da ult em [m]: [pct] da escala da ult (100% = 2,5 golpes padrão do herói, vezes o fator da vida
     * dos monstros no nível do herói, para a ult continuar varrendo os lacaios), no [elemento]. A Luz bate 25% a
     * mais em demônios e mortos-vivos. A primeira pancada para a luta um instante.
     */
    override fun bater(m: Inimigo, pct: Float, elemento: Elemento): Int {
        if (!m.vivo) return 0
        val luz = elemento == Elemento.LUZ && (m.especie.demonio || m.especie.mortoVivo)
        val bruto = pct * umPorCento * NivelDoMonstro.fatorDaVida(h.nivel) * (if (luz) 1f + GolpesDoHeroi.LUZ else 1f)
        val dano = b.danoNoMonstro(m, bruto)
        val forte = pct >= 150f
        b.ferir(m, dano, critico = forte)
        b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, elemento, forte)
        b.estatisticas.danoDaUlt += dano
        if (!parou && forte) {
            parou = true
            b.congelar(4, m)
        }
        if (m.vivo) b.danoDePostura(m, Postura.DA_ULT * min(1f, pct / 300f))
        return dano
    }

    /** As faixas em leque da arma (veja [UltsDoHeroi.faixas]), saindo do herói em volta do [angulo]. */
    fun leque(angulo: Float, velocidade: Float, visual: Visual, aoPegar: (Inimigo) -> Unit) {
        val fx = u.faixas ?: return
        for (k in fx.angulos) faixa(h.x, h.y, angulo + k, fx.comprimento, fx.largura, velocidade, visual) { m, _ -> aoPegar(m) }
    }

    /** As de perto: saltam até o alvo na distância da forma da ult. */
    fun perto(acao: (Inimigo) -> Unit) = perto((u.forma as? FormaDaUlt.Alvo)?.salta ?: 0f, acao)
}
