package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.RuidoLiso
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.mundo.Clima
import io.github.filipe00x.rpg.mundo.Lume
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import kotlin.math.floor
import kotlin.math.sin

/** A luz do céu de uma região: a cor que cai em tudo, a da sombra, o sol que entra pelo alto e os raios entre as copas. */
internal class LuzDoCeu(
    ambiente: Int, sombra: Int, val forcaDaSombra: Float, sol: Int, val forcaDoSol: Float,
    /** A força dos raios que atravessam as copas ou as nuvens; 0, sem raios. */
    val raios: Float = 0f,
) {
    val ambiente = Cor.rgb(ambiente)
    val sombra = Cor.rgb(sombra)
    val sol = Cor.rgb(sol)

    companion object {
        private val VALE = LuzDoCeu(0xF6F6FC, 0x6A74B8, 0.62f, 0xFFDC98, 0.13f)
        private val BOSQUE = LuzDoCeu(0xD8E8E8, 0x406484, 0.7f, 0xF0F4A0, 0.06f, raios = 0.22f)
        private val ESTRADA = LuzDoCeu(0xFAF2E8, 0x7468A8, 0.62f, 0xFFC880, 0.15f)
        private val LAGOS = LuzDoCeu(0xE8F0F8, 0x6484A0, 0.42f, 0xE0F0F0, 0.05f, raios = 0.08f)
        private val MONTES = LuzDoCeu(0xF0F0F8, 0x646CA0, 0.66f, 0xFFE0B8, 0.1f)
        private val COSTA = LuzDoCeu(0xFCFCFF, 0x6890C8, 0.55f, 0xFFF0C0, 0.14f)
        private val DESERTO = LuzDoCeu(0xFCF2E0, 0x8C6898, 0.68f, 0xFFD078, 0.18f)
        private val TUNDRA = LuzDoCeu(0xE8F0FF, 0x6C90D0, 0.55f, 0xE0F0FF, 0.08f)
        private val AELORIA = LuzDoCeu(0xF0E8FC, 0x7868B8, 0.6f, 0xF8D0F8, 0.08f, raios = 0.18f)
        private val CINZA = LuzDoCeu(0xF0D8D0, 0x583C50, 0.6f, 0xFF7038, 0.1f)

        /** A hora dourada: a luz quente vem rente, e as sombras puxam para o roxo. */
        val ENTARDECER = LuzDoCeu(0xFFCC9E, 0x5C4098, 0.72f, 0xFFA048, 0.34f, raios = 0.2f)

        /** O sol acabou de se pôr: um azul-violeta fundo, e só o que tem luz própria brilha. */
        val CREPUSCULO = LuzDoCeu(0x68609A, 0x2C2460, 0.6f, 0x4030A0, 0.12f)

        /** A noite de lua. */
        val NOITE = LuzDoCeu(0x8E9CC8, 0x283468, 0.55f, 0x7898F0, 0.1f, raios = 0.05f)

        /** Entre duas horas, de 0 ([a]) a 1 ([b]). */
        fun entre(a: LuzDoCeu, b: LuzDoCeu, k: Float): LuzDoCeu {
            fun f(x: Float, y: Float) = x + (y - x) * k
            return LuzDoCeu(
                Cor.misturar(a.ambiente, b.ambiente, k) and 0xFFFFFF, Cor.misturar(a.sombra, b.sombra, k) and 0xFFFFFF, f(a.forcaDaSombra, b.forcaDaSombra),
                Cor.misturar(a.sol, b.sol, k) and 0xFFFFFF, f(a.forcaDoSol, b.forcaDoSol), f(a.raios, b.raios),
            )
        }

        fun de(b: Bioma): LuzDoCeu = when (b) {
            Bioma.BOSQUE -> BOSQUE
            Bioma.ESTRADA -> ESTRADA
            Bioma.LAGOS -> LAGOS
            Bioma.MONTES -> MONTES
            Bioma.COSTA -> COSTA
            Bioma.DESERTO -> DESERTO
            Bioma.TUNDRA -> TUNDRA
            Bioma.AELORIA -> AELORIA
            Bioma.CINZA -> CINZA
            else -> VALE
        }
    }
}

/**
 * A luz de um mapa, que serve à exploração, às lutas e às cenas: o céu com as nuvens que passam, as sombras de tudo o que
 * está de pé, o escuro dos lugares fechados e a névoa, com as lanternas e os fogos abrindo clareiras.
 */
internal class Iluminacao(private val mapa: MapaRegiao) {
    private val ceu = LuzDoCeu.de(mapa.terreno.bioma)

    /** O céu do último [comecar]: a sombra de quem anda tem a cor e a força da das árvores. */
    var ceuDeAgora: LuzDoCeu = ceu
        private set
    private var sombras: SombrasDoMapa? = null
    private var doQue: Any? = null

    /** As sombras do mapa: refeitas quando os objetos de passagem mudam (uma barreira que caiu). */
    private fun sombras(passageiros: List<ObjetoNoMapa>): SombrasDoMapa {
        val s = sombras
        if (s != null && doQue == passageiros) return s
        doQue = passageiros
        return SombrasDoMapa(mapa, passageiros).also { sombras = it }
    }

    /** A cor do véu: a da rocha, num lugar fechado; a da mata, lá fora; ou a que o mapa pedir (a névoa). */
    val corDoVeu: Int = run {
        val b = mapa.terreno.bioma
        mapa.ambientacao.corDaPenumbra ?: if (mapa.interior) b.topoDaParede else Cor.misturar(b.beira.chao[0], Paleta.PRETO, 0.35f)
    }

    /**
     * Começa a luz de um quadro: o céu, o véu ([penumbra], de 0 a 255), as nuvens e as sombras do mapa. As luzes dele
     * ([acender]) vêm depois.
     */
    fun comecar(
        luz: CamadaDeLuz, camera: Camera, largura: Int, altura: Int, t: Float, clima: Clima = mapa.ambientacao.clima,
        penumbra: Int = mapa.ambientacao.penumbra, corDoVeu: Int = this.corDoVeu,
        passageiros: List<ObjetoNoMapa> = emptyList(), vinheta: Float = if (mapa.interior) 0.34f else 0.2f,
        ceu: LuzDoCeu = this.ceu,
    ) {
        val fora = !mapa.interior
        ceuDeAgora = ceu
        luz.comecar(camera.esquerda, camera.topo, if (fora) ceu.ambiente else Paleta.BRANCO, penumbra / 255f, corDoVeu)
        val doChao = sombras(passageiros)
        if (fora) {
            nuvens(luz, clima, t, ceu)
            luz.escurecer(ceu.sombra) { x, y -> doChao.em(x, y) * ceu.forcaDaSombra }
            daMata(luz, camera, largura, altura, ceu)
            luz.sol(largura, altura, ceu.sol, ceu.forcaDoSol)
            if (ceu.raios > 0f) raios(luz, t, altura, camera, ceu)
        } else {
            luz.escurecer(SOMBRA_DE_DENTRO) { x, y -> doChao.em(x, y) * 0.62f }
        }
        veus(luz, clima, t)
        luz.vinheta(largura, altura, vinheta)
    }

    /** Quanto a sombra de um objeto do mapa já escurece o ponto ([x], [y]), de 0 a 1, na luz do último [comecar]. */
    fun naSombra(x: Int, y: Int): Float = sombras?.em(x, y) ?: 0f

    /** Fora do mapa, a mata vai ficando escura: dá para ver que ali não se passa, e o olho volta para dentro. */
    private fun daMata(luz: CamadaDeLuz, camera: Camera, largura: Int, altura: Int, ceu: LuzDoCeu) {
        val w = mapa.chao.largura
        val h = mapa.chao.altura
        if (Arredores.de(mapa, camera, largura, altura) == null) return
        luz.escurecer(ceu.sombra) { x, y -> (Arredores.distancia(x, y, w, h) / 80f).coerceAtMost(1f) * 0.72f }
    }

    /** As sombras das nuvens, que passam devagar pelo chão. */
    private fun nuvens(luz: CamadaDeLuz, clima: Clima, t: Float, ceu: LuzDoCeu) {
        val (corte, forca) = when (clima) {
            Clima.NUVENS -> 0.52f to 0.46f
            Clima.LIMPO, Clima.VENTO, Clima.GAIVOTAS -> 0.6f to 0.4f
            else -> return
        }
        val rapidez = if (clima == Clima.VENTO) 16f else 8f
        val ax = floor(-t * rapidez).toInt()
        val ay = floor(-t * rapidez * 0.35f).toInt()
        luz.escurecer(ceu.sombra) { x, y ->
            val f = (NUVEM[(x + ax) shr 2, (y + ay) * 5 shr 4] - corte) * 7f
            if (f <= 0f) 0f else if (f >= 1f) forca else f * f * (3f - 2f * f) * forca
        }
    }

    /** A luz que desce entre as copas: feixes oblíquos, que acendem e se apagam com o vento. */
    private fun raios(luz: CamadaDeLuz, t: Float, altura: Int, camera: Camera, ceu: LuzDoCeu) {
        val anda = floor(t * 1.6f).toInt()
        val troca = floor(t * 5f).toInt()
        luz.clarear(ceu.sol) { x, y ->
            // Atravessado ao feixe, as faixas são estreitas; ao longo dele, compridas.
            val u = (x * 13 - y * 8) shr 5
            val v = (x * 8 + y * 13) shr 7
            val f = (NUVEM[u + anda, v * 3 + (troca shr 3)] - 0.52f) * 5f
            if (f <= 0f) 0f else {
                val desce = 1f - (y - camera.topo) / (altura * 1.25f)
                (if (f > 1f) 1f else f) * ceu.raios * (0.35f + 0.65f * desce)
            }
        }
    }

    /** A névoa e a areia: o véu engrossa em bancos que andam. */
    private fun veus(luz: CamadaDeLuz, clima: Clima, t: Float) {
        when (clima) {
            Clima.NEVOA -> {
                val a = floor(-t * 7f).toInt()
                val b = floor(t * 3f).toInt()
                luz.engrossar { x, y ->
                    val f = (NUVEM[(x + a) shr 2, y * 5 shr 3] + NUVEM[(x + b) shr 3, (y shr 2) + 40] - 0.92f) * 1.5f
                    if (f <= 0f) 0f else minOf(0.34f, f * 0.42f)
                }
            }
            Clima.AREIA -> {
                val a = floor(-t * 62f).toInt()
                luz.engrossar { x, y -> ((NUVEM[(x + a) shr 3, y shr 1] - 0.5f) * 1.1f).coerceIn(0f, 0.3f) }
            }
            else -> Unit
        }
    }

    /** Acende os [lumes]: cada um treme no seu ritmo e abre o véu em volta. */
    fun acender(luz: CamadaDeLuz, lumes: List<Lume>, t: Float, penumbra: Int = mapa.ambientacao.penumbra) {
        val clarao = 0.2f + 0.24f * (penumbra / 160f).coerceAtMost(1f)
        for ((i, l) in lumes.withIndex()) {
            val r = l.raio + sin(t * 6f + i * 1.7f) * 0.9f + sin(t * 11f + i) * 0.5f
            val pisca = 1f + 0.05f * sin(t * 9f + i * 2.3f) + 0.03f * sin(t * 17f + i)
            luz.luz(l.x.toFloat(), l.y.toFloat(), r * 1.12f, if (l.cor == 0) Paleta.BRANCO else l.cor, 1f, if (l.cor == 0) 0f else clarao * pisca)
        }
    }

    companion object {
        /** Um céu de nuvens que se repete sem emenda. */
        private val NUVEM = RuidoLiso(128, 32, 907, 3)
        val SOMBRA_DE_DENTRO = Cor.rgb(0x3C3450)
    }
}
