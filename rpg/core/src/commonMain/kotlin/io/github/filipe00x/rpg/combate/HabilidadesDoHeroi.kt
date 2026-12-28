package io.github.filipe00x.rpg.combate

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * As habilidades na luta. Cada uma tem uma [Coreografia]: os gestos que o corpo faz e o que acontece em cada contato.
 * [HabilidadesDoHeroi] cuida do botão (o alcance, a magia, a recarga), do relógio do gesto e da mira;
 * [LancesDaHabilidade] é a caixa de ferramentas com que os efeitos são escritos (veja HabilidadesDasArmas.kt e
 * EfeitosDasClasses.kt).
 */

/** Para que uma habilidade serve: é por aqui que o [Piloto] sabe quando vale a pena usar. */
internal enum class Uso {
    /** Num monstro. */
    ALVO,

    /** Em vários de uma vez. */
    GRUPO,

    /** Para recuperar vida. */
    CURA,

    /** Para aguentar o que vem. */
    DEFESA,
}

/**
 * Uma habilidade em movimento: os [gestos], um depois do outro, e o [efeito], chamado em cada contato (o número do
 * contato conta por todos os gestos, a partir de 0).
 */
internal class Coreografia(
    val elemento: Elemento,
    val gestos: List<GestoDaLuta>,
    /** Até onde ela pega, no chão, medido até o corpo do alvo; 0 nas que saem no próprio herói e não pedem alvo. */
    val alcance: Float,
    val uso: Uso = Uso.ALVO,
    /** Quantos px o herói escorrega até o alvo enquanto arma o golpe. */
    val avanca: Float = 0f,
    /** Segundos parado, juntando força, antes do primeiro gesto (andar cancela). */
    val preparo: Float = 0f,
    val efeito: LancesDaHabilidade.(Int) -> Unit,
) {
    /** Quantos golpes ela tem, em todos os gestos. */
    val contatos: Int = gestos.sumOf { it.contatos.size }
}

/** Uma habilidade que está saindo agora. */
internal class HabilidadeEmCurso(val habilidade: HabilidadeDeLuta, val forte: Boolean, val custo: Int, var alvo: Inimigo?, var angulo: Float) {
    val coreografia: Coreografia = habilidade.coreografia

    /** Qual dos gestos está saindo, e há quantos segundos. */
    var gesto = 0
        internal set
    var noGesto = 0f
        internal set

    /** Segundos que faltam do preparo. */
    var preparo = coreografia.preparo
        internal set

    /** Quantos contatos já saíram (em todos os gestos), e quantos no gesto de agora. */
    var contatos = 0
        internal set
    internal var contatosNoGesto = 0
    internal var andou = 0f

    val gestoAgora: GestoDaLuta get() = coreografia.gestos[gesto]
    val preparando: Boolean get() = preparo > 0f

    /** Todos os golpes já saíram: o que falta é só a pose do fim, e outra coisa já pode começar. */
    val livre: Boolean get() = gesto == coreografia.gestos.lastIndex && contatosNoGesto >= gestoAgora.contatos.size

    // O que é decidido uma vez só, na primeira pancada, e vale para a habilidade inteira.
    internal val pegos = mutableSetOf<Inimigo>()
    internal var critico: Boolean? = null
    internal var bonus = 1f
    internal var parou = false
}

/** Os dois botões de habilidade do herói. */
internal class HabilidadesDoHeroi(private val b: Batalha) {
    private val h get() = b.heroi
    private val u get() = b.ults

    var atual: HabilidadeEmCurso? = null
        private set

    /** A última que saiu, e quando, no relógio da luta: a tela mostra o nome dela. */
    var ultima: HabilidadeEmCurso? = null
        private set
    var saiuEm = -9f
        private set

    /** O passo do herói enquanto ela sai. */
    val passoDoHeroi: Float get() = if (atual == null) 1f else ANDANDO

    private fun da(forte: Boolean) = if (forte) h.forte else h.simples
    private fun custo(forte: Boolean) = if (forte) Batalha.CUSTO_FORTE else Batalha.CUSTO_SIMPLES
    private fun recarregando(forte: Boolean) = (if (forte) h.faltaForte else h.faltaSimples) > 0f

    private fun recarregar(forte: Boolean, segundos: Float) {
        if (forte) h.faltaForte = segundos else h.faltaSimples = segundos
    }

    private fun alcanca(c: Coreografia, m: Inimigo) = distanciaNoChao(h.x, h.y, m.x, m.y) <= c.alcance + c.avanca + m.raio

    /** Em quem ela vai: o alvo do herói, se ele está ao alcance; senão, o mais perto que esteja. */
    private fun escolherAlvo(c: Coreografia): Inimigo? = b.alvo?.takeIf { alcanca(c, it) }
        ?: u.vivos().filter { alcanca(c, it) }.minByOrNull { distanciaNoChao(h.x, h.y, it.x, it.y) }

    /**
     * O botão foi apertado: a habilidade começa, se der. Sem ninguém ao alcance ou sem magia, ela não sai e não gasta
     * nada; com [avisa], o motivo sobe em cima do herói. Devolve se começou.
     */
    fun comecar(forte: Boolean, c: Comando, avisa: Boolean): Boolean {
        if (b.vitoria || recarregando(forte) || h.arrancada > 0f || u.ocupado || u.canalizando) return false
        if (atual?.livre == false) return false
        val s = da(forte)
        val co = s.coreografia
        val alvo = if (co.alcance > 0f) escolherAlvo(co) else b.alvo
        if (co.alcance > 0f && alvo == null) {
            if (avisa) b.numero(h.x, h.y - 30f, "LONGE", TipoDeNumero.AVISO)
            return false
        }
        if (h.magia < custo(forte)) {
            if (avisa) b.numero(h.x, h.y - 30f, "SEM MAGIA", TipoDeNumero.AVISO)
            return false
        }
        b.golpes.cancelar()
        h.magia -= custo(forte)
        recarregar(forte, s.recarga.toFloat())
        val a = HabilidadeEmCurso(s, forte, custo(forte), alvo.takeIf { co.alcance > 0f }, 0f)
        a.angulo = mira(a, c)
        atual = a
        ultima = a
        saiuEm = b.relogio
        olhar(a)
        b.registrar("habilidade ${s.nome}")
        return true
    }

    /** A direção de agora: o alvo; sem ele, para onde o herói anda; parado, para a frente. */
    private fun mira(a: HabilidadeEmCurso, c: Comando): Float {
        val m = a.alvo
        return when {
            m != null -> anguloNoChao(h.x, h.y, m.x, m.y)
            c.dx != 0f || c.dy != 0f -> atan2(c.dy / Aviso.ACHATAMENTO, c.dx)
            else -> u.frente()
        }
    }

    private fun olhar(a: HabilidadeEmCurso) {
        if (a.coreografia.alcance > 0f) h.esquerda = cos(a.angulo) < 0f
    }

    /** Anda o gesto [dt] s; em cada contato, o efeito sai. */
    fun passo(dt: Float, c: Comando) {
        val a = atual ?: return
        // Presa numa parte dela (o salto, a corrida, a troca de lugar), o corpo segue essa parte e o gesto espera.
        if (u.ocupado) return
        if (a.preparo > 0f) {
            if (c.dx != 0f || c.dy != 0f) {
                cancelar()
                return
            }
            a.preparo = max(0f, a.preparo - dt)
            mirarDeNovo(a, c)
            return
        }
        val g = a.gestoAgora
        // Quem pousou de um salto já bateu no chão: o gesto do salto acaba ali.
        if (g == GestoDaLuta.SALTO && a.contatosNoGesto > 0) {
            seguir(a)
            return
        }
        a.noGesto += dt
        val falta = g.contatos.getOrNull(a.contatosNoGesto)
        if (falta != null) {
            mirarDeNovo(a, c)
            escorregar(a, dt, falta)
            if (a.noGesto * QUADROS < falta - SOBRA) return
            a.contatosNoGesto++
            val i = a.contatos++
            val lances = LancesDaHabilidade(u, a, a.alvo?.takeIf { it.vivo }, a.angulo, fuga(a, c))
            a.coreografia.efeito(lances, i)
            // Usar uma habilidade revela onde ele está, como um golpe.
            if (!a.habilidade.movimento && a.coreografia.alcance > 0f) {
                h.revelado = Batalha.REVELADO
                h.escondidoHa = 0f
                u.apagar(Reforco.SOMBRA)
            }
            return
        }
        val ultimo = a.gesto == a.coreografia.gestos.lastIndex
        if (a.noGesto * QUADROS >= if (ultimo) g.quadros.toFloat() else g.contatos.last() + EMENDA) seguir(a)
    }

    /** O próximo gesto ou, no último, o fim. */
    private fun seguir(a: HabilidadeEmCurso) {
        if (a.gesto == a.coreografia.gestos.lastIndex) {
            atual = null
            return
        }
        a.gesto++
        a.noGesto = 0f
        a.contatosNoGesto = 0
        a.andou = 0f
    }

    /** O alvo caiu ou fugiu do alcance: vai no mais perto. A mira segue quem está nela até a hora do contato. */
    private fun mirarDeNovo(a: HabilidadeEmCurso, c: Comando) {
        if (a.coreografia.alcance <= 0f) return
        if (a.alvo?.vivo != true) a.alvo = escolherAlvo(a.coreografia)
        if (a.alvo != null || a.contatos == 0) a.angulo = mira(a, c)
        olhar(a)
    }

    /** As de perto escorregam até o alvo antes do contato, e param encostadas no corpo dele, sem entrar nele. */
    private fun escorregar(a: HabilidadeEmCurso, dt: Float, contato: Int) {
        val c = a.coreografia
        val m = a.alvo ?: return
        if (c.avanca <= 0f || a.andou >= c.avanca) return
        val falta = min(distanciaNoChao(h.x, h.y, m.x, m.y) - m.raio - ENCOSTADO, b.noCorpo(m, m.x, m.y) - b.corpo(m))
        val passo = min(min(falta, c.avanca - a.andou), c.avanca * QUADROS / max(3, contato) * dt * 1.4f)
        if (passo <= 0f) return
        a.andou += passo
        b.moverNaZona(cos(a.angulo) * passo, sin(a.angulo) * passo * Aviso.ACHATAMENTO)
    }

    /** Para onde o herói foge (o salto para trás, a cambalhota): para onde anda ou, parado, para longe do alvo. */
    private fun fuga(a: HabilidadeEmCurso, c: Comando): Float {
        if (c.dx != 0f || c.dy != 0f) return atan2(c.dy / Aviso.ACHATAMENTO, c.dx)
        val m = a.alvo ?: b.alvo ?: return u.frente() + PI.toFloat()
        return anguloNoChao(m.x, m.y, h.x, h.y)
    }

    /** A esquiva, a poção ou a ult interrompem: se nenhum golpe saiu ainda, a magia e a recarga voltam. */
    fun cancelar() {
        val a = atual ?: return
        atual = null
        if (a.contatos > 0) return
        h.magia = min(h.magiaMax, h.magia + a.custo)
        recarregar(a.forte, 0f)
        if (ultima === a) saiuEm = -9f
    }

    /** Se apertar agora serve para alguma coisa (para o [Piloto]). */
    fun valeAPena(forte: Boolean): Boolean {
        if (recarregando(forte) || h.magia < custo(forte) || atual != null || u.ocupado || u.canalizando) return false
        val co = da(forte).coreografia
        return when (co.uso) {
            Uso.CURA -> h.vida < h.vidaMax * 0.6f
            Uso.DEFESA -> u.vivos().any { it.estado != Estado.DORMINDO && distanciaNoChao(h.x, h.y, it.x, it.y) <= 50f + it.raio }
            Uso.ALVO -> escolherAlvo(co)?.takeIf { it.estado != Estado.DORMINDO } != null
            Uso.GRUPO -> {
                val m = escolherAlvo(co)
                val acordados = u.vivos().filter { it.estado != Estado.DORMINDO }
                m != null && m in acordados && acordados.count { distanciaNoChao(m.x, m.y, it.x, it.y) <= 45f } >= min(2, acordados.size)
            }
        }
    }

    companion object {
        /** Os gestos contam em quadros de 1/30 s. */
        const val QUADROS = 30f
        private const val SOBRA = 0.001f

        /** Um gesto que tem outro atrás acaba tantos quadros depois do último contato. */
        const val EMENDA = 4f

        /** O passo do herói enquanto uma habilidade sai. */
        const val ANDANDO = 0.55f

        /** A distância, do corpo do alvo, em que o escorregão para. */
        const val ENCOSTADO = 9f
    }
}

/**
 * Os lances de uma habilidade: a mesma caixa da ult, na escala do dia a dia. 100% é um golpe e meio do herói. O [alvo] e
 * o [angulo] são os do contato; ([px], [py]) é o ponto da mira.
 */
internal class LancesDaHabilidade(
    u: UltsDoHeroi,
    val curso: HabilidadeEmCurso,
    override val alvo: Inimigo?,
    /** A direção do golpe, no chão, em radianos. */
    val angulo: Float,
    /** Para onde o herói se afasta. */
    val fuga: Float,
) : Lances(u, curso.coreografia.elemento) {
    override val nome get() = curso.habilidade.nome
    override val grande get() = curso.forte
    override val pisca get() = false
    override val aura get() = Visual.VIGOR
    override val anuncia get() = false
    override val vez get() = max(0, curso.contatos - 1)
    override val vezes get() = curso.coreografia.contatos
    override val umPorCento: Float get() = POR_CENTO * h.forca * (1f + h.combo.bonusDeDano)

    private val ate = min(curso.coreografia.alcance, max(8f, u.ateABorda(h.x, h.y, angulo) - 6f))
    val px: Float = alvo?.x ?: (h.x + cos(angulo) * ate)
    val py: Float = alvo?.y ?: (h.y + sin(angulo) * ate * Aviso.ACHATAMENTO)

    // ---- A pancada ------------------------------------------------------------------------------------

    /**
     * Uma pancada de [pct]% em [m]. O crítico e a emboscada são sorteados na primeira e valem para a habilidade
     * inteira; a primeira também para a luta um instante. A Luz bate 25% a mais em demônios e mortos-vivos, e o raio, em
     * quem está encharcado.
     */
    override fun bater(m: Inimigo, pct: Float, elemento: Elemento): Int = bater(m, pct, elemento, certo = false)

    /** A mesma, sempre crítica quando [certo]: aí os [pct]% já são os do crítico. */
    fun bater(m: Inimigo, pct: Float, elemento: Elemento = this.elemento, certo: Boolean): Int {
        if (!m.vivo) return 0
        // O sorteio vem primeiro, para gastar o crítico guardado mesmo quando este golpe já é certo.
        val sorteado = sorte(m)
        val critico = certo || sorteado
        var bruto = pct * umPorCento * curso.bonus
        if (elemento == Elemento.LUZ && (m.especie.demonio || m.especie.mortoVivo)) bruto *= 1f + GolpesDoHeroi.LUZ
        if (elemento == Elemento.RAIO && m.encharcado > 0f) bruto *= 1.25f
        if (critico && !certo) bruto *= b.multiplicadorDoCritico()
        val dano = b.danoNoMonstro(m, bruto)
        b.ferir(m, dano, critico)
        // Os tiques das zonas são muitos e fracos: o número basta.
        if (pct >= MIUDO) acerto(m, elemento, pct, critico)
        if (!curso.parou && pct >= MIUDO) {
            curso.parou = true
            b.congelar(if (curso.forte && pct >= 150f) 3 else 2, m)
            if (curso.forte) {
                b.tremer(1.6f, 0.14f)
                b.fila.pedir(h.ataque.familia.vibracao, b.relogio)
            }
        }
        if (m.vivo) b.danoDePostura(m, Postura.DA_HABILIDADE * min(1f, pct / 100f))
        if (curso.pegos.size < Energia.ALVOS_DA_HABILIDADE && curso.pegos.add(m)) b.ganharEnergia(Energia.POR_HABILIDADE)
        return dano
    }

    /** O crítico (da sorte, da esquiva perfeita ou da emboscada), decidido uma vez por uso. */
    private fun sorte(m: Inimigo): Boolean {
        curso.critico?.let { return it }
        val a = h.ataque
        val chance = h.chanceDeCritico + if (a.tem(Propriedade.DRAGAO)) GolpesDoHeroi.CRITICO_DO_DRAGAO else 0f
        val sorteado = chance > 0f && b.sorte.nextFloat() < chance
        val emboscada = h.escondido
        val critico = h.critico || sorteado || (emboscada && m.estado != Estado.DORMINDO) || u.tiroCritico
        h.critico = false
        curso.bonus = u.maisDanoNoTiro
        if (emboscada) {
            curso.bonus *= 1f + Emboscada.BONUS
            b.numero(h.x, h.y - 28f, "EMBOSCADA!", TipoDeNumero.AVISO)
        }
        curso.critico = critico
        return critico
    }

    /** O estouro no corpo de quem apanhou: o da arma, nas físicas; o do elemento, nas outras. */
    private fun acerto(m: Inimigo, elemento: Elemento, pct: Float, critico: Boolean) {
        val y = m.y - 9f * m.especie.porte - m.altura
        if (elemento == Elemento.FISICO) {
            val a = h.ataque
            val forca = (if (pct >= 120f) 1.4f else 1f) + if (critico) 0.25f else 0f
            b.efeitos += Pancada(m.x, y, atan2(m.y - h.y, m.x - h.x), a.jeito, a.cor1, a.cor2, forca, 1 + curso.contatos % 3, critico)
        } else {
            b.efeitos += AcertoDaUlt(m.x, y, elemento, grande = false)
        }
    }

    // ---- As formas do golpe -----------------------------------------------------------------------------

    /** O alvo, se ele ainda está ao alcance do braço; senão, o mais perto que esteja. */
    private fun aoLado(): Inimigo? {
        val braco = curso.coreografia.alcance + 16f
        fun perto(m: Inimigo) = m.vivo && distanciaNoChao(h.x, h.y, m.x, m.y) <= braco + m.raio
        return alvo?.takeIf { perto(it) } ?: u.vivos().filter { perto(it) }.minByOrNull { distanciaNoChao(h.x, h.y, it.x, it.y) }
    }

    /** Um golpe só no alvo, com o desenho [visual] nele. */
    fun no(pct: Float, visual: Visual, raio: Float = 15f, certo: Boolean = false, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        val m = aoLado() ?: return
        impacto(m.x, m.y, raio, visual, forte = false, angulo = angulo)
        aoPegar(m, bater(m, pct, certo = certo))
    }

    /** Um leque de [graus] na frente do herói. */
    fun leque(pct: Float, raio: Float, graus: Float, visual: Visual, duracao: Float = 0.1f, elemento: Elemento = this.elemento, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        onda(h.x, h.y, raio, visual, angulo, graus * GRAU, duracao, elemento, resto = 0f) { m -> aoPegar(m, bater(m, pct, elemento)) }
    }

    /** Uma roda em volta do herói, ou de ([x], [y]). */
    fun roda(
        pct: Float,
        raio: Float,
        visual: Visual,
        x: Float = h.x,
        y: Float = h.y,
        duracao: Float = 0.16f,
        elemento: Elemento = this.elemento,
        forte: Boolean = grande,
        aoPegar: (Inimigo, Int) -> Unit = NADA,
    ) = onda(x, y, raio, visual, angulo, VOLTA, duracao, elemento, forte, resto = 0f) { m -> aoPegar(m, bater(m, pct, elemento)) }

    /** Uma linha reta que sai do herói, a [desvio] graus da mira. Com [para], ela acaba no primeiro que pega. */
    fun linha(
        pct: Float,
        comprimento: Float,
        largura: Float,
        velocidade: Float,
        visual: Visual,
        desvio: Float = 0f,
        para: Boolean = false,
        volta: Boolean = false,
        fica: Float = 0f,
        elemento: Elemento = this.elemento,
        aoPegar: (Inimigo, Int) -> Unit = NADA,
    ) = faixa(h.x, h.y, angulo + desvio * GRAU, comprimento, largura, velocidade, visual, para, volta, fica, elemento) { m, _ ->
        aoPegar(m, bater(m, pct, elemento))
    }

    /** Um tiro que segue [m]. */
    fun tiro(pct: Float, visual: Visual, velocidade: Float, m: Inimigo? = alvo, elemento: Elemento = this.elemento, certo: Boolean = false, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        projetil(m, visual, velocidade, px, py - 6f, elemento = elemento) { o -> if (o != null) aoPegar(o, bater(o, pct, elemento, certo)) }
    }

    /** Uma coisa que cai em ([x], [y]) daqui a [atraso] s e estoura num círculo de [raio]. Com [daMao], ela vem voando do herói. */
    fun cai(
        pct: Float,
        x: Float,
        y: Float,
        raio: Float,
        atraso: Float,
        visual: Visual,
        estouro: Visual,
        daMao: Boolean = false,
        forte: Boolean = false,
        elemento: Elemento = this.elemento,
        aoPegar: (Inimigo, Int) -> Unit = NADA,
    ) = queda(x, y, raio, atraso, visual, if (daMao) h.x else x, if (daMao) h.y - 10f else y, elemento) {
        roda(pct, raio, estouro, x, y, 0.12f, elemento, forte, aoPegar)
    }

    /** [quantas] coisas que caem, uma a cada [cada] s, em cima dos monstros perto da mira e em volta deles. */
    fun chuva(
        quantas: Int,
        pct: Float,
        raio: Float,
        visual: Visual,
        estouro: Visual,
        cada: Float = 0.1f,
        atraso: Float = 0.3f,
        espalha: Float = 28f,
        elemento: Elemento = this.elemento,
        aoPegar: (Inimigo, Int) -> Unit = NADA,
    ) {
        for (i in 0 until quantas) depois(i * cada) {
            val (x, y) = lugar(i, espalha)
            cai(pct, x, y, raio, atraso, visual, estouro, elemento = elemento, aoPegar = aoPegar)
        }
    }

    /** Onde cai a coisa de número [i]: primeiro em cima de cada monstro perto da mira, depois em volta. */
    fun lugar(i: Int, espalha: Float): Pair<Float, Float> {
        val perto = porPerto(60f)
        if (perto.isNotEmpty() && i < perto.size * 2) {
            val m = perto[i % perto.size]
            return m.x + (b.sorte.nextFloat() - 0.5f) * 5f to m.y + (b.sorte.nextFloat() - 0.5f) * 4f
        }
        val a = b.sorte.nextFloat() * VOLTA
        val r = espalha * (0.35f + 0.65f * b.sorte.nextFloat())
        val cx = perto.firstOrNull()?.x ?: px
        val cy = perto.firstOrNull()?.y ?: py
        return cx + cos(a) * r to cy + sin(a) * r * Aviso.ACHATAMENTO
    }

    /** Os monstros a até [ate] px da mira, do mais perto ao mais longe. */
    fun porPerto(ate: Float): List<Inimigo> =
        u.vivos().filter { distanciaNoChao(px, py, it.x, it.y) <= ate + it.raio }.sortedBy { distanciaNoChao(px, py, it.x, it.y) }

    /** [quantos] alvos para dividir os tiros: o da mira, os mais perto dele e, se faltar, os mesmos de novo. */
    fun repartidos(quantos: Int, ate: Float = 70f): List<Inimigo> {
        val perto = porPerto(ate)
        return if (perto.isEmpty()) emptyList() else List(quantos) { perto[it % perto.size] }
    }

    /** O raio (ou o que for) que pula do alvo [m] para até [quantos] vizinhos, com [pct]% em cada um. */
    fun pula(m: Inimigo, quantos: Int, pct: Float, visual: Visual, ate: Float = 45f, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        val feitos = mutableSetOf(m)
        cadeia(quantos + 1, 0.09f, false, visual, { i, ultimo ->
            if (i == 0) m else u.vivos().filter { it !in feitos && ultimo != null && distanciaNoChao(ultimo.x, ultimo.y, it.x, it.y) <= ate + it.raio }
                .minByOrNull { distanciaNoChao(ultimo!!.x, ultimo.y, it.x, it.y) }?.also { feitos += it }
        }) { o, i -> if (i > 0) aoPegar(o, bater(o, pct)) }
    }

    /** O herói pula para se afastar [distancia] px, intocável. */
    fun recuar(distancia: Float, direcao: Float = fuga) = corrida(direcao, distancia, 8f, 270f, Visual.RECUO) { }

    /** O herói corre até o alvo (e [alem] px depois dele) e pega quem estiver no caminho. */
    fun avancar(pct: Float, ate: Float, largura: Float, visual: Visual, velocidade: Float = 320f, alem: Float = 12f, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        val m = alvo
        val d = if (m != null) min(ate, distanciaNoChao(h.x, h.y, m.x, m.y) + alem) else ate
        corrida(angulo, d, largura, velocidade, visual) { o -> aoPegar(o, bater(o, pct)) }
    }

    /** O herói salta em cima do alvo; no pouso, o golpe. */
    fun saltarNoAlvo(altura: Float = 20f, visual: Visual = Visual.PULO, aoPousar: () -> Unit) {
        val m = alvo
        val d = distanciaNoChao(h.x, h.y, px, py)
        val chega = max(0f, d - (m?.raio ?: 0f) - 10f)
        salto(h.x + cos(angulo) * chega, h.y + sin(angulo) * chega * Aviso.ACHATAMENTO, 0.24f + d / 420f, altura, visual, aoPousar)
    }

    /** O herói some e aparece ao lado de até [maximo] monstros, um a cada [intervalo] s. */
    fun trocarDeLugar(maximo: Int, intervalo: Float, pct: Float, ate: Float, certo: Boolean = false, aoPegar: (Inimigo, Int) -> Unit = NADA) {
        val feitos = mutableSetOf<Inimigo>()
        cadeia(maximo, intervalo, true, Visual.SUMICO, { i, ultimo ->
            val deX = ultimo?.x ?: h.x
            val deY = ultimo?.y ?: h.y
            val todos = u.vivos().filter { distanciaNoChao(deX, deY, it.x, it.y) <= ate + it.raio }
            val m = if (i == 0) alvo?.takeIf { it.vivo } ?: todos.minByOrNull { distanciaNoChao(deX, deY, it.x, it.y) }
            else todos.filter { it !in feitos }.minByOrNull { distanciaNoChao(deX, deY, it.x, it.y) }
                // Todos já levaram o deles: a dança volta em quem ainda está de pé.
                ?: todos.filter { it !== ultimo }.ifEmpty { todos }.firstOrNull()
            m?.also { feitos += it }
        }) { m, _ -> aoPegar(m, bater(m, pct, certo = certo)) }
    }

    /** O herói some e aparece em ([x], [y]), ou no lugar livre mais perto. */
    fun aparecer(x: Float, y: Float) {
        val (nx, ny) = b.lugarSeguro(x, y) ?: return
        impacto(h.x, h.y, 14f, Visual.SUMICO, forte = false)
        h.rastro += Eco(h.x, h.y, h.esquerda)
        h.x = nx
        h.y = ny
        h.invulneravel = max(h.invulneravel, 0.25f)
        impacto(nx, ny, 14f, Visual.SUMICO, forte = false)
    }

    /** Uma armadilha em ([x], [y]): espera [espera] s por quem pisar. */
    fun armar(x: Float, y: Float, raio: Float, espera: Float, visual: Visual, aoPisar: (Float, Float) -> Unit) {
        val (ax, ay) = b.lugarSeguro(x, y) ?: return
        u.juntar(ArmadilhaDaUlt(ax, ay, raio, 0.3f, espera, visual, elemento, h.x, h.y - 6f) { aoPisar(it.x, it.y) })
    }

    /** O ponto a [distancia] px do herói, a [desvio] graus da mira. */
    fun adiante(distancia: Float, desvio: Float = 0f): Pair<Float, Float> {
        val a = angulo + desvio * GRAU
        val d = min(distancia, max(4f, u.ateABorda(h.x, h.y, a) - 6f))
        return h.x + cos(a) * d to h.y + sin(a) * d * Aviso.ACHATAMENTO
    }

    // ---- O que ela deixa nos monstros ---------------------------------------------------------------------

    fun queimar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.queimar(m, segundos)
    }

    fun prender(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.prender(m, segundos)
    }

    fun cegar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.cegar(m, segundos)
    }

    /** O monstro leva [mais] a mais de dano (0,2: 20%). */
    fun marcar(m: Inimigo, segundos: Float, mais: Float) {
        if (m.vivo) b.golpes.marcar(m, segundos, mais)
    }

    fun sangrar(m: Inimigo) {
        if (m.vivo) b.golpes.sangrar(m)
    }

    fun envenenar(m: Inimigo) {
        if (m.vivo) b.golpes.envenenar(m)
    }

    fun encharcar(m: Inimigo) {
        if (m.vivo) b.golpes.encharcar(m)
    }

    /** O monstro bate [quanto] mais fraco (0,2: 20%). */
    fun enfraquecer(m: Inimigo, segundos: Float, quanto: Float) {
        if (!m.vivo) return
        m.fraco = max(m.fraco, segundos)
        m.fraqueza = max(m.fraqueza, quanto)
    }

    /** A defesa do monstro cai [Batalha.DESPROTEGIDO] pontos. */
    fun desproteger(m: Inimigo, segundos: Float) {
        if (m.vivo) m.desprotegido = max(m.desprotegido, segundos)
    }

    /** O monstro foge do herói; a elite e o chefe não têm medo, mas perdem o passo. */
    fun assustar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.assustar(m, segundos)
    }

    companion object {
        /** O dano de 1%, antes da força do herói: 100% é um golpe e meio. */
        const val POR_CENTO = 1.5f * 60f / 100f

        /** Abaixo disto, a pancada é um tique: não estoura nem para a luta. */
        const val MIUDO = 40f
        private const val GRAU = (PI / 180.0).toFloat()
        val NADA: (Inimigo, Int) -> Unit = { _, _ -> }
    }
}
