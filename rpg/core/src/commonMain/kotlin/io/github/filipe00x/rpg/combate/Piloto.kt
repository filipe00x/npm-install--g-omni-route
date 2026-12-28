package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TILE
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Como o [Piloto] joga. O PERFEITO nunca erra; os outros imitam quem ainda está aprendendo e servem para
 * medir a luta: quanto demoram para ver um golpe novo ([reacao]), quantos deixam passar ([erra]), se
 * esquivam cedo demais ([esquivaCedo]), quanto usam as habilidades e com quanta vida bebem a poção.
 */
enum class PerfilDoPiloto(
    /** Segundos entre um golpe aparecer e o piloto poder reagir a ele. */
    val reacao: Float,
    /** A chance de não ver um golpe novo (e levar). */
    val erra: Float,
    /** A chance de ver um golpe leve, o que não marca o chão. */
    val veGolpeLeve: Float,
    /** A chance de usar uma habilidade quando ela serve. */
    val usaHabilidade: Float,
    /** Bebe a poção com menos que esta porcentagem da vida. */
    val pocaoCom: Int,
    /** A chance de esquivar logo que vê o golpe, fora da janela da esquiva perfeita. */
    val esquivaCedo: Float,
) {
    PERFEITO(0f, 0f, 1f, 1f, 35, 0f),
    BOM(0.2f, 0.08f, 0.6f, 0.9f, 35, 0.15f),
    MEDIO(0.3f, 0.18f, 0.3f, 0.7f, 30, 0.25f),
    INICIANTE(0.45f, 0.35f, 0f, 0.4f, 25, 0.4f),

    /**
     * Só ataca: vai no monstro mais perto e deixa o golpe automático trabalhar. Não esquiva, não usa as
     * habilidades nem a ult, não sai do fogo e não bebe. Prova que a luta não se joga sozinha.
     */
    PARADO(0f, 1f, 0f, 0f, 0, 0f),
}

/**
 * Um jogador automático. O [perfil] PERFEITO esquiva no último instante de dentro dos golpes marcados no
 * chão (a esquiva perfeita) e sai do fogo. Usa a ult e a forte quando elas pegam mais de um monstro, e a
 * simples sempre que dá. Quando não tem como esquivar, usa o escudo do peito. Com pouca vida, bebe a poção.
 * Para onde ele anda e quem ele persegue vem do [roteiro]; sem roteiro, ele mesmo escolhe o alvo.
 *
 * Ele grava a luta de exemplo (os prints e o GIF) e joga nos testes de equilíbrio: jogando bem, dá para
 * ganhar? E jogando mal? A [semente] sorteia os erros dos perfis que erram.
 */
class Piloto(
    private val roteiro: List<Ordem> = emptyList(),
    val perfil: PerfilDoPiloto = PerfilDoPiloto.PERFEITO,
    semente: Int = 1,
) {

    /**
     * A partir de [inicio] segundos de luta, andar na direção ([dx], [dy]) ou perseguir o monstro vivo mais
     * perto da [especie]. Sem direção nem espécie, ele fica parado e ataca quem chegar perto.
     */
    class Ordem(val inicio: Float, val dx: Float = 0f, val dy: Float = 0f, val especie: Especie? = null)

    /** Um golpe que vem: a área dele, quanto falta, de quem é (o monstro ou o tiro) e se é leve (sem marca). */
    private class Golpe(val aviso: Aviso, val falta: Float, val dono: Any, val leve: Boolean)

    /** O que o piloto decidiu, uma vez só, sobre um golpe que viu. */
    private class Ameaca(val visto: Float, val erra: Boolean, val cedo: Boolean) {
        var ativa = true
    }

    private val sorte = Random(semente)
    private val ameacas = HashMap<Any, Ameaca>()

    /** Até quando ele deixa de pensar em cada habilidade, depois de hesitar uma vez. */
    private var hesitaSimples = 0f
    private var hesitaForte = 0f
    private var hesitaUlt = 0f

    /** O que fazer agora. */
    fun comando(b: Batalha): Comando {
        val h = b.heroi
        val ordem = roteiro.lastOrNull { it.inicio <= b.tempo + 1e-4f }
        val alvo = if (roteiro.isEmpty()) {
            mira(b)
        } else {
            ordem?.especie?.let { e ->
                b.inimigos.filter { it.vivo && it.especie == e }.minByOrNull { distancia(h.x, h.y, it.x, it.y) }
            }
        }
        if (perfil == PerfilDoPiloto.PARADO) return Comando(ordem?.dx ?: 0f, ordem?.dy ?: 0f, alvo = alvo)
        val golpes = golpes(b)
        lembrar(b, golpes)
        val fuga = fuga(b, golpes)
        if (fuga != null) return Comando(fuga.first, fuga.second, esquivar = true, alvo = alvo)

        var dx = ordem?.dx ?: 0f
        var dy = ordem?.dy ?: 0f
        saidaDoFogo(b)?.let {
            dx = it.first
            dy = it.second
        }
        // Com arma de longe, quem já sabe jogar não deixa os de perto colarem: dá uns passos para trás.
        if (dx == 0f && dy == 0f && perfil != PerfilDoPiloto.INICIANTE) {
            afastar(b)?.let {
                dx = it.first
                dy = it.second
            }
        }
        if ((perfil != PerfilDoPiloto.PERFEITO || h.esquiva.cargas == 0) && entraEmGolpe(b, golpes, dx, dy, alvo)) {
            // Espera o golpe sair dando um passo para trás (parado, a Batalha o levaria até o alvo).
            val m = alvo ?: b.alvo
            dx = if (m != null) h.x - m.x else -dx
            dy = if (m != null) h.y - m.y else -dy
        }

        // Quem joga sem errar, com a esquiva gasta, sai andando de dentro do golpe.
        if (perfil == PerfilDoPiloto.PERFEITO && h.esquiva.cargas == 0) {
            saiAndando(b, golpes)?.let {
                dx = it.first
                dy = it.second
            }
        }

        val ult = h.ultPronta && b.ults.valeAPena() && decide(b, Botao.ULT)
        // Juntando força para um golpe, ele fica parado: andar cancela.
        if (b.habilidades.atual?.preparando == true) {
            dx = 0f
            dy = 0f
        }
        // Também não se joga em cima de um golpe que está para sair.
        val calma = perfil != PerfilDoPiloto.PERFEITO || golpes.none { g -> g.falta <= PRESSENTE && pegaria(b, g, alvo ?: b.alvo) }
        val forte = !ult && calma && b.habilidades.valeAPena(forte = true) && decide(b, Botao.FORTE)
        val simples = !ult && calma && !forte && b.habilidades.valeAPena(forte = false) && decide(b, Botao.SIMPLES)
        val peito = h.recargaPeito > 0f && h.faltaPeito <= 0f && h.escudo == 0 && h.esquiva.cargas == 0 && ameacado(b, golpes)
        val pocao = h.pocoes > 0 && h.vida * 100 < h.vidaMax * perfil.pocaoCom
        return Comando(dx, dy, simples = simples, forte = forte, ult = ult, peito = peito, pocao = pocao, alvo = alvo)
    }

    private enum class Botao { SIMPLES, FORTE, ULT }

    /**
     * Se ele usa a habilidade agora. Quem não usa sempre hesita: na primeira vez que ela serve, sorteia;
     * se não usou, só pensa nela de novo depois de [HESITACAO] s.
     */
    private fun decide(b: Batalha, botao: Botao): Boolean {
        if (perfil.usaHabilidade >= 1f) return true
        val ate = when (botao) {
            Botao.SIMPLES -> hesitaSimples
            Botao.FORTE -> hesitaForte
            Botao.ULT -> hesitaUlt
        }
        if (b.tempo < ate) return false
        if (sorte.nextFloat() < perfil.usaHabilidade) return true
        when (botao) {
            Botao.SIMPLES -> hesitaSimples = b.tempo + HESITACAO
            Botao.FORTE -> hesitaForte = b.tempo + HESITACAO
            Botao.ULT -> hesitaUlt = b.tempo + HESITACAO
        }
        return false
    }

    /**
     * Quem ele ataca sem roteiro. O BOM vai primeiro em quem ataca de longe; os outros, no mais perto
     * (contando os que dormem: a luta só acaba com todos no chão).
     */
    private fun mira(b: Batalha): Inimigo? {
        val h = b.heroi
        if (perfil == PerfilDoPiloto.BOM) {
            b.inimigos.filter { it.vivo && it.estado != Estado.DORMINDO && deLonge(it.especie) }
                .minByOrNull { distancia(h.x, h.y, it.x, it.y) }
                ?.let { return it }
        }
        return b.inimigos.filter { it.vivo }.minByOrNull { distancia(h.x, h.y, it.x, it.y) }
    }

    /** Se algum golpe que ele viu está para acertar o herói. */
    private fun ameacado(b: Batalha, golpes: List<Golpe>) = golpes.any { g ->
        g.falta <= ESPERA * 2 && g.aviso.dentro(b.heroi.x, b.heroi.y) && viu(b, g)
    }

    /** Os golpes que vêm (os marcados no chão e os leves, pela pose) e quanto falta para cada um sair. */
    private fun golpes(b: Batalha): List<Golpe> = buildList {
        for (m in b.inimigos) m.areaDoGolpe()?.let { add(Golpe(it, m.faltaParaOGolpe, m, m.golpe?.leve == true)) }
        for (t in b.tiros) t.aviso()?.let { add(Golpe(it, t.faltaParaCair, t, leve = false)) }
        if (perfil != PerfilDoPiloto.PERFEITO) return@buildList
        // Quem joga sem errar também lê o que já vem para cima dele: quem corre e o tiro no caminho até a marca.
        val h = b.heroi
        for (m in b.inimigos) {
            val g = m.golpe ?: continue
            if (!m.vivo || m.acertou || m.estado != Estado.ATACANDO || g.execucao != Execucao.CORRIDA) continue
            add(Golpe(m.area(g, 1f, 0f), distancia(m.x, m.y, h.x, h.y) / g.velocidade, m, g.leve))
        }
        for (t in b.tiros) {
            if (t.aviso() == null) continue
            add(Golpe(Aviso.Linha(t.x, t.y, t.paraX, t.paraY, LARGO_DO_TIRO, 1f), distancia(t.x, t.y, h.x, h.y) / t.velocidade, t, leve = false))
        }
    }

    /** Sorteia uma vez o que fazer com cada golpe novo e esquece os que já saíram. */
    private fun lembrar(b: Batalha, golpes: List<Golpe>) {
        for (a in ameacas.values) a.ativa = false
        for (g in golpes) {
            val a = ameacas[g.dono]
            if (a != null) {
                a.ativa = true
                continue
            }
            // O golpe leve não marca o chão: só quem lê a pose do monstro vê que ele vem.
            val naoVe = g.leve && perfil.veGolpeLeve < 1f && sorte.nextFloat() >= perfil.veGolpeLeve
            val erra = naoVe || (perfil.erra > 0f && sorte.nextFloat() < perfil.erra)
            val cedo = perfil.esquivaCedo > 0f && sorte.nextFloat() < perfil.esquivaCedo
            ameacas[g.dono] = Ameaca(b.tempo, erra, cedo)
        }
        ameacas.entries.removeAll { !it.value.ativa }
    }

    /** Se ele já viu o golpe (passou o tempo de reação) e não o deixou passar. */
    private fun viu(b: Batalha, g: Golpe): Boolean {
        val a = ameacas[g.dono] ?: return false
        return !a.erra && b.tempo - a.visto >= perfil.reacao - 1e-4f
    }

    /** A direção da esquiva, se é a hora: o herói está num golpe que ele viu e que sai em [ESPERA] s ou menos. */
    private fun fuga(b: Batalha, golpes: List<Golpe>): Pair<Float, Float>? {
        val h = b.heroi
        if (h.arrancada > 0f || h.esquiva.cargas == 0) return null
        val golpe = golpes.firstOrNull { g ->
            val cedo = ameacas[g.dono]?.cedo == true
            (g.falta <= ESPERA || cedo) && g.aviso.dentro(h.x, h.y) && viu(b, g)
        } ?: return null
        // A saída mais curta da área; se ali tem parede, fogo ou outra área, tenta os lados.
        val (sx, sy) = saida(golpe.aviso, h)
        // O MÉDIO e o INICIANTE não procuram a melhor saída: sorteiam uma das que servem.
        val sorteia = perfil == PerfilDoPiloto.MEDIO || perfil == PerfilDoPiloto.INICIANTE
        val boas = if (sorteia) ArrayList<Pair<Float, Float>>() else null
        for (giro in GIROS) {
            val c = cos(giro)
            val s = sin(giro)
            val dx = sx * c - sy * s
            val dy = sx * s + sy * c
            val x = h.x + dx * Esquiva.DISTANCIA
            val y = h.y + dy * Esquiva.DISTANCIA
            if (!b.campo.podePisar(x, y) || b.campo.fogo.queimando(Campo.tile(x), Campo.tile(y))) continue
            if (golpes.any { it.aviso.dentro(x, y) }) continue
            if (boas == null) return dx to dy
            boas += dx to dy
        }
        if (!boas.isNullOrEmpty()) return boas[sorte.nextInt(boas.size)]
        return sx to sy
    }

    /**
     * Se o passo de agora leva o herói para dentro de um golpe que ele viu e de que está fora. Quem esquivou
     * cedo não volta para a área antes do golpe sair.
     */
    private fun entraEmGolpe(b: Batalha, golpes: List<Golpe>, dx: Float, dy: Float, alvo: Inimigo?): Boolean {
        val h = b.heroi
        var mx = dx
        var my = dy
        if (mx == 0f && my == 0f && alvo != null) {
            mx = alvo.x - h.x
            my = alvo.y - h.y
        }
        val n = sqrt(mx * mx + my * my)
        if (n < 0.01f) return false
        val x = h.x + mx / n * OLHA_A_FRENTE
        val y = h.y + my / n * OLHA_A_FRENTE
        return golpes.any { g -> viu(b, g) && !g.aviso.dentro(h.x, h.y) && g.aviso.dentro(x, y) }
    }

    /** Dentro de um golpe que está para sair, a direção da saída mais curta em que dá para pisar. */
    private fun saiAndando(b: Batalha, golpes: List<Golpe>): Pair<Float, Float>? {
        val h = b.heroi
        val golpe = golpes.filter { it.aviso.dentro(h.x, h.y) }.minByOrNull { it.falta } ?: return null
        val (sx, sy) = saida(golpe.aviso, h)
        for (giro in GIROS) {
            val c = cos(giro)
            val s = sin(giro)
            val dx = sx * c - sy * s
            val dy = sx * s + sy * c
            if (b.campo.podePisar(h.x + dx * PASSO_PARA_TRAS, h.y + dy * PASSO_PARA_TRAS)) return dx to dy
        }
        return null
    }

    /** Se [g] pega o herói onde ele está ou no caminho até [m] (as habilidades de perto escorregam até o alvo). */
    private fun pegaria(b: Batalha, g: Golpe, m: Inimigo?): Boolean {
        val h = b.heroi
        if (g.aviso.dentro(h.x, h.y)) return true
        if (m == null) return false
        val d = distancia(h.x, h.y, m.x, m.y)
        if (d < 1f || d > DE_LONGE) return false
        for (i in 1..4) if (g.aviso.dentro(h.x + (m.x - h.x) * i / 5f, h.y + (m.y - h.y) * i / 5f)) return true
        return false
    }

    /**
     * Com arma de longe (o arco, a besta, os cajados), a direção para longe dos monstros de perto que estão a
     * menos de [PERTO_DEMAIS] px, se ali dá para pisar e ainda é a zona; senão, os lados. Null se ninguém está
     * perto ou se não há para onde ir.
     */
    private fun afastar(b: Batalha): Pair<Float, Float>? {
        val h = b.heroi
        if (h.ataque.alcance < DE_LONGE) return null
        var fx = 0f
        var fy = 0f
        for (m in b.inimigos) {
            if (!m.vivo || m.estado == Estado.DORMINDO || deLonge(m.especie)) continue
            val d = distancia(h.x, h.y, m.x, m.y)
            if (d >= PERTO_DEMAIS || d < 0.01f) continue
            val peso = (PERTO_DEMAIS - d) / PERTO_DEMAIS
            fx += (h.x - m.x) / d * peso
            fy += (h.y - m.y) / d * peso
        }
        val n = sqrt(fx * fx + fy * fy)
        if (n < 0.01f) return null
        for (giro in GIROS) {
            val c = cos(giro)
            val s = sin(giro)
            val dx = (fx * c - fy * s) / n
            val dy = (fx * s + fy * c) / n
            val x = h.x + dx * PASSO_PARA_TRAS
            val y = h.y + dy * PASSO_PARA_TRAS
            if (!b.campo.podePisar(x, y) || b.distanciaNaZona(x, y) > b.zonaRaio - PASSO_PARA_TRAS) continue
            return dx to dy
        }
        return null
    }

    /** Pisando no fogo: a direção do tile vizinho mais perto que não queima. */
    private fun saidaDoFogo(b: Batalha): Pair<Float, Float>? {
        val h = b.heroi
        val col = Campo.tile(h.x)
        val lin = Campo.tile(h.y)
        if (!b.campo.fogo.queimando(col, lin)) return null
        var melhor: Pair<Float, Float>? = null
        var menor = Float.MAX_VALUE
        for (l in lin - 1..lin + 1) for (c in col - 1..col + 1) {
            if (!b.campo.livre(c, l) || b.campo.fogo.queimando(c, l)) continue
            val x = (c + 0.5f) * TILE
            val y = (l + 0.5f) * TILE
            val d = distancia(h.x, h.y, x, y)
            if (d < menor) {
                menor = d
                melhor = (x - h.x) to (y - h.y)
            }
        }
        return melhor
    }

    /** A direção mais curta para sair da área. */
    private fun saida(aviso: Aviso, h: Lutador): Pair<Float, Float> {
        val frente = if (h.esquerda) -1f else 1f
        return when (aviso) {
            is Aviso.Circulo -> direcao(h.x - aviso.cx, h.y - aviso.cy, frente, 0f)
            is Aviso.Linha -> lado(h, aviso.x0, aviso.y0, aviso.x1, aviso.y1)
            is Aviso.Parede -> lado(h, aviso.x0, aviso.y0, aviso.x1, aviso.y1)
            // Do leque, sai pelo lado mais perto da borda: o giro para fora da abertura.
            is Aviso.Leque -> {
                val a = atan2((h.y - aviso.cy) / Aviso.ACHATAMENTO, h.x - aviso.cx)
                val gira = if (diferencaDeAngulo(a, aviso.direcao) >= 0f) 1f else -1f
                val fora = aviso.direcao + gira * (aviso.abertura / 2f + 0.6f)
                cos(fora) to sin(fora) * Aviso.ACHATAMENTO
            }
            // Do anel, sai para o lado da borda mais perto: para dentro ou para fora.
            is Aviso.Anel -> {
                val d = distancia(h.x, h.y, aviso.cx, aviso.cy)
                val (ux, uy) = direcao(h.x - aviso.cx, h.y - aviso.cy, frente, 0f)
                if (d - aviso.raioDentro < aviso.raio - d) -ux to -uy else ux to uy
            }
            is Aviso.Xadrez -> direcao(h.x - aviso.cx, h.y - aviso.cy, frente, 0f)
        }
    }

    /** A perpendicular da faixa de ([x0], [y0]) até ([x1], [y1]), para o lado em que o herói já está. */
    private fun lado(h: Lutador, x0: Float, y0: Float, x1: Float, y1: Float): Pair<Float, Float> {
        val (lx, ly) = direcao(x1 - x0, y1 - y0, 1f, 0f)
        val lado = (h.x - x0) * -ly + (h.y - y0) * lx
        return if (lado >= 0f) -ly to lx else ly to -lx
    }

    private fun direcao(dx: Float, dy: Float, padraoX: Float, padraoY: Float): Pair<Float, Float> {
        val n = sqrt(dx * dx + dy * dy)
        return if (n < 0.01f) padraoX to padraoY else (dx / n) to (dy / n)
    }

    companion object {
        /** Ele esquiva quando faltam até tantos segundos para o golpe: dentro da janela da esquiva perfeita. */
        const val ESPERA = 0.15f

        /** O PERFEITO não começa uma habilidade quando um golpe que o pegaria sai em até tantos segundos. */
        private const val PRESSENTE = 0.35f

        /** A largura do caminho de um tiro, para quem desvia dele no ar. */
        private const val LARGO_DO_TIRO = 16f

        /** O PERFEITO bebe a poção com menos que esta porcentagem da vida. */
        const val POCAO_COM = 35

        /** Segundos que quem hesita leva para pensar de novo numa habilidade. */
        const val HESITACAO = 1f

        /** A partir deste alcance, a arma é de longe: o piloto não deixa os de perto colarem (veja [afastar]). */
        private const val DE_LONGE = 60f

        /** Os monstros de perto a menos que isto fazem quem tem arma de longe recuar. */
        private const val PERTO_DEMAIS = 40f

        /** Quanto ele olha para trás antes de recuar: ali tem de dar para pisar, dentro da zona. */
        private const val PASSO_PARA_TRAS = 12f

        /** Quantos pixels à frente ele olha antes de andar para dentro de uma área marcada. */
        private const val OLHA_A_FRENTE = 6f

        /** Os giros tentados a partir da saída mais curta, em radianos: reto, os lados e para trás. */
        private val GIROS = listOf(0f, 0.6f, -0.6f, 1.2f, -1.2f, 1.9f, -1.9f, 3.14159f)

        /** Quem ataca de longe: o BOM vai neles primeiro. */
        private fun deLonge(e: Especie) = e.papel == Papel.ATIRADOR || e.papel == Papel.CONJURADOR
    }
}
