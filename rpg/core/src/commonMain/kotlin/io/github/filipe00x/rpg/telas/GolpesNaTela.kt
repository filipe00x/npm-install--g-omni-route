package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.ArmaNaMao
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Pose
import io.github.filipe00x.rpg.arte.PosesDoGolpe
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.combate.AnelDoGolpe
import io.github.filipe00x.rpg.combate.Aparo
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.CorDoRastro
import io.github.filipe00x.rpg.combate.Corda
import io.github.filipe00x.rpg.combate.Cravada
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Especial
import io.github.filipe00x.rpg.combate.EstrelaCadente
import io.github.filipe00x.rpg.combate.Faisca
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.Feixe
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GolpeDoHeroi
import io.github.filipe00x.rpg.combate.GolpesDoHeroi
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Particulas
import io.github.filipe00x.rpg.combate.Propriedade
import io.github.filipe00x.rpg.combate.RaioDoChoque
import io.github.filipe00x.rpg.combate.Terceiro
import io.github.filipe00x.rpg.combate.TipoDeParticula
import io.github.filipe00x.rpg.combate.TipoDeTiro
import io.github.filipe00x.rpg.combate.Tiro
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** O herói num quadro do golpe: a figura, a pose, quantos pixels o corpo sobe (o pulo do tremor) e se vira de lado (o giro). */
internal class QuadroDoHeroi(val figura: Figura, val pose: Pose, val corpo: Int, val vira: Boolean, val semArma: Boolean = false)

/**
 * O golpe normal do herói na tela, quadro a quadro, para cada família de arma: a pose (o preparo, o golpe, a
 * volta), o que vai na mão (a corda do arco, a gema acesa, o livro aberto, o clarão da besta), o rastro da
 * arma, os tiros, os efeitos do acerto, as marcas no chão e os estados que as armas deixam nos monstros.
 * O 3º golpe é sempre maior: rastro mais grosso, clarão e onda de choque no alvo.
 */
internal class GolpesNaTela(private val batalha: Batalha, private val corpo: () -> Figura, private val arma: ArmaNaMao?) {
    private val poses = HashMap<Pose, Figura>()
    private val h get() = batalha.heroi

    private fun figura(p: Pose): Figura = poses.getOrPut(p) { PosesDoGolpe.figura(corpo(), arma, p) }

    private fun quadro(p: Pose, corpo: Int = 0, vira: Boolean = false) = QuadroDoHeroi(figura(p), p, corpo, vira)

    // ---- A pose de cada quadro ---------------------------------------------------------------

    /** O herói no quadro de agora do golpe [g]; null quando ele já voltou para a guarda. */
    fun quadroDoHeroi(g: GolpeDoHeroi): QuadroDoHeroi? {
        val q = g.quadro
        val c = g.contato
        val a = g.ataque
        val t = g.terceiro
        // O machado das duas luas voando: a mão fica vazia.
        if (batalha.tiros.any { it.golpe === g && it.tipo == TipoDeTiro.MACHADO }) {
            return QuadroDoHeroi(corpo(), Pose(), 0, false, semArma = true)
        }
        return when (a.familia) {
            FamiliaDeArma.FORCADO, FamiliaDeArma.LANCA -> when {
                a.forma == FormaDoAtaque.ARCO || (t && a.terceiro == Terceiro.CEIFA) -> varrer(q, c, t)
                t && a.terceiro == Terceiro.REVIRADA -> when {
                    q < c - 1 -> quadro(Pose(90, avanco = -3))
                    q == c - 1 -> quadro(Pose(70, avanco = 3))
                    q <= c + 3 -> quadro(Pose(40, avanco = 3, sobe = 2))
                    q <= c + 6 -> quadro(Pose(20, avanco = 1, sobe = 1))
                    else -> null
                }
                else -> estocar(q, c, if (a.familia == FamiliaDeArma.LANCA) 4 else 3, t)
            }
            FamiliaDeArma.ESPADA -> when {
                a.forma == FormaDoAtaque.LINHA -> estocar(q, c, 3, t)
                t && a.terceiro == Terceiro.GIRO -> when {
                    q < 2 -> quadro(Pose(-90, avanco = -1), corpo = -1)
                    q < c -> quadro(Pose(90, avanco = 1), vira = q % 2 == 1)
                    q == c -> quadro(Pose(110, avanco = 2))
                    q <= c + 3 -> quadro(Pose(135, avanco = 1))
                    else -> null
                }
                else -> varrer(q, c, t)
            }
            FamiliaDeArma.MACHADO -> when {
                t && a.terceiro == Terceiro.RODOPIO -> when {
                    q < 3 -> quadro(Pose(-90, avanco = -2, sobe = 1), corpo = -1)
                    q <= 8 -> quadro(Pose(90, avanco = 1), vira = (q - 3) / 2 % 2 == 1)
                    q <= 11 -> quadro(Pose(130, avanco = 1))
                    else -> null
                }
                else -> when {
                    q < c - 1 -> quadro(Pose(5, avanco = -2, sobe = 6))
                    q == c - 1 -> quadro(Pose(70, sobe = 3))
                    q == c -> quadro(Pose(140, avanco = 2))
                    q <= c + 4 -> quadro(Pose(160, avanco = 1))
                    q <= c + 6 -> quadro(Pose(100))
                    q <= c + 8 -> quadro(Pose(45))
                    else -> null
                }
            }
            FamiliaDeArma.MARTELO -> if (t && a.terceiro == Terceiro.TREMOR) {
                when {
                    q < c -> quadro(Pose(0, avanco = -1, sobe = 6, outraAvanco = 1), corpo = min(4, q + 1))
                    q == c -> quadro(Pose(170, avanco = 3, outraAvanco = 1))
                    q <= c + 6 -> quadro(Pose(165, avanco = 2, outraAvanco = 1))
                    q <= c + 9 -> quadro(Pose(90, outraAvanco = 1))
                    else -> null
                }
            } else {
                when {
                    q < c - 1 -> quadro(Pose(5, avanco = -1, sobe = 6, outraAvanco = 1))
                    q == c - 1 -> quadro(Pose(70, sobe = 3, outraAvanco = 1))
                    q == c -> quadro(Pose(160, avanco = 3, outraAvanco = 1))
                    q <= c + 6 -> quadro(Pose(160, avanco = 2, outraAvanco = 1))
                    q <= c + 9 -> quadro(Pose(90, outraAvanco = 1))
                    else -> null
                }
            }
            FamiliaDeArma.ADAGAS -> if (t && a.terceiro == Terceiro.ATRAVESSAR) {
                when {
                    q < c - 1 -> quadro(Pose(90, avanco = 2, outra = 90, outraAvanco = 2))
                    q == c - 1 -> quadro(Pose(-45, outra = 45))
                    q == c -> quadro(Pose(135, avanco = 3, outra = 120, outraAvanco = 3))
                    q <= c + 3 -> quadro(Pose(120, avanco = 1, outra = 90, outraAvanco = 1))
                    else -> null
                }
            } else {
                when {
                    q < c - 1 -> quadro(Pose(-45, avanco = -1, outra = 45))
                    q == c - 1 -> quadro(Pose(110, avanco = 2, outra = 70, outraAvanco = 2))
                    q == c -> quadro(Pose(135, avanco = 3, outra = 110, outraAvanco = 2))
                    q <= c + 3 -> quadro(Pose(120, avanco = 1, outra = 90, outraAvanco = 1))
                    else -> null
                }
            }
            FamiliaDeArma.ARCO -> when {
                q < c -> quadro(Pose(0, avanco = 1, corda = false))
                q <= c + 1 -> quadro(Pose(0, avanco = 1, corda = false))
                q <= c + 4 -> quadro(Pose(0, avanco = 1))
                else -> null
            }
            FamiliaDeArma.BESTA -> when {
                q < c -> quadro(Pose(90, sobe = 1))
                q == c -> quadro(Pose(90, sobe = 1, avanco = 1))
                q <= c + 2 -> quadro(Pose(90, avanco = -2))
                else -> quadro(Pose(90))
            }
            FamiliaDeArma.CAJADO -> when {
                a.forma == FormaDoAtaque.SOPRO -> when {
                    q < c -> quadro(Pose(0, avanco = 1))
                    q <= c + 8 -> quadro(Pose(70, avanco = 2))
                    q <= c + 11 -> quadro(Pose(35, avanco = 1))
                    else -> null
                }
                q < c -> quadro(Pose(0, avanco = 1, sobe = if (t) 1 else 0))
                q == c -> quadro(Pose(50, avanco = 2))
                q <= c + 3 -> quadro(Pose(30, avanco = 1))
                else -> null
            }
            FamiliaDeArma.CETRO -> when {
                q < c -> quadro(Pose(20, sobe = 2))
                q == c -> quadro(Pose(70, avanco = 2))
                q <= c + 3 -> quadro(Pose(45, avanco = 1))
                else -> null
            }
            FamiliaDeArma.GRIMORIO -> when {
                q < c -> quadro(Pose(0, avanco = 2))
                q == c -> quadro(Pose(0, avanco = 3))
                q <= c + 3 -> quadro(Pose(0, avanco = 2))
                else -> null
            }
        }
    }

    /** As armas de corte: a lâmina vai para trás, varre a frente e passa (o 3º, mais forte). */
    private fun varrer(q: Int, c: Int, t: Boolean): QuadroDoHeroi? = when {
        q < c - 1 -> quadro(Pose(if (t) 15 else 25, avanco = -1, sobe = if (t) 6 else 5))
        q == c - 1 -> quadro(Pose(95, avanco = 2, sobe = 2))
        q == c -> quadro(Pose(125, avanco = 2))
        q <= c + 3 -> quadro(Pose(150, avanco = 1))
        q <= c + 5 -> quadro(Pose(70))
        else -> null
    }

    /** As de estocada: o cabo recua [recuo] px, a ponta vai, e a arma volta 1 px por quadro. */
    private fun estocar(q: Int, c: Int, recuo: Int, t: Boolean): QuadroDoHeroi? {
        val vai = if (t) 5 else 4
        return when {
            q < c - 1 -> quadro(Pose(90, avanco = -recuo))
            q == c - 1 -> quadro(Pose(90, avanco = vai - 1))
            q == c -> quadro(Pose(90, avanco = vai))
            q <= c + vai -> quadro(Pose(90, avanco = max(0, vai - (q - c))))
            q <= c + vai + 2 -> quadro(Pose(45))
            else -> null
        }
    }

    // ---- O que vai na mão --------------------------------------------------------------------

    /**
     * O que vai por cima do herói no quadro [qh] do golpe [g], com os pés em ([x], [y]): a corda puxada e a
     * flecha, o clarão da besta e a corda voltando, a gema que acende, o brilho do cetro, o livro aberto e o
     * brilho na ponta da lâmina no fim do preparo.
     */
    fun naMao(p: Pincel, g: GolpeDoHeroi, qh: QuadroDoHeroi, x: Int, y: Int, esquerda: Boolean) {
        if (qh.semArma) return
        val s = if (esquerda) -1 else 1
        val pose = qh.pose
        val mx = x + s * (PosesDoGolpe.MAO_X + pose.avanco)
        val my = y - qh.corpo + PosesDoGolpe.MAO_Y - pose.sobe
        val q = g.quadro
        val c = g.contato
        val a = g.ataque
        val pisca = (batalha.relogio * 30f).toInt() % 2 == 0
        when (a.familia) {
            FamiliaDeArma.ARCO -> {
                // A corda do arco: puxada no preparo, tremendo depois de soltar.
                val topo = my - 6
                val baixo = my + 5
                val cx = mx - s * 3
                when {
                    q < c -> {
                        val puxa = min(if (g.terceiro) 4 else 3, q + 1)
                        val px = cx - s * puxa
                        p.linha(cx, topo, px, my, CORDA)
                        p.linha(px, my, cx, baixo, CORDA)
                        // A flecha na corda, com a ponta na cor da arma (a carregada pisca).
                        val ponta = mx + s * if (g.terceiro) 4 else 2
                        p.linha(px, my, ponta - s, my, Paleta.MADEIRA2)
                        p.ponto(ponta, my, if (g.terceiro && pisca) Paleta.BRANCO else a.cor1)
                        p.ponto(px, my - 1, Paleta.BRANCO)
                    }
                    q <= c + 1 -> {
                        val treme = if (q == c) -s else s
                        p.linha(cx, topo, cx + treme, my, CORDA)
                        p.linha(cx + treme, my, cx, baixo, CORDA)
                        // A corda estala: um clarão na frente do arco (no 3º, maior).
                        if (q == c) {
                            EfeitosDeGolpe.clarao(p, mx + s * 3, my, if (g.terceiro) 5 else 3, a.cor1, 0.2f)
                            EfeitosDeGolpe.estouro(p, mx + s * 3, my, if (g.terceiro) 9f else 6f, a.cor1, 0.3f, 6, q)
                        }
                    }
                }
            }
            FamiliaDeArma.BESTA -> {
                // O clarão na boca e a corda voltando em 3 passos (o tempo da recarga).
                val boca = mx + s * 6
                if (q == c) {
                    p.retangulo(boca - 1, my - 2, 3, 3, Cor.comAlfa(a.cor1, 220))
                    p.ponto(boca, my - 1, Paleta.BRANCO)
                    p.ponto(boca + s * 2, my - 1, Cor.comAlfa(Paleta.BRANCO, 180))
                }
                if (q > c + 2) {
                    val passo = min(3, (q - c - 3) * 3 / max(1, g.quadros - c - 3))
                    val cx = mx + s * (3 - passo)
                    p.linhaV(cx, my - 4, 7, CORDA)
                }
            }
            FamiliaDeArma.CAJADO -> {
                // A gema acende de 1 a 3 px (no orbe grande, até 4); o dragão, em vermelho.
                val ang = pose.angulo * 0.017453292f
                val gx = mx + (s * 9 * sin(ang)).roundToInt()
                val gy = my - (9 * cos(ang)).roundToInt()
                val cor = corDoElemento(g)
                if (q < c) {
                    val r = min(if (g.terceiro) 4 else 3, 1 + q)
                    p.circuloCheio(gx, gy, r + 1, Cor.comAlfa(cor, 90))
                    p.circuloCheio(gx, gy, r, Cor.comAlfa(cor, 200))
                    p.ponto(gx, gy, Paleta.BRANCO)
                } else if (q == c) {
                    EfeitosDeGolpe.clarao(p, gx, gy, if (g.terceiro) 5 else 3, cor, 0f)
                }
                if (a.forma == FormaDoAtaque.SOPRO && q >= c && q <= c + 8) sopro(p, gx, gy, g)
            }
            FamiliaDeArma.CETRO -> if (q <= c) {
                val ang = pose.angulo * 0.017453292f
                val tx = mx + (s * 6 * sin(ang)).roundToInt()
                val ty = my - (6 * cos(ang)).roundToInt()
                p.circuloCheio(tx, ty, 2, Cor.comAlfa(a.cor1, if (q == c) 230 else 120 + 40 * q))
                EfeitosDeGolpe.faisca(p, tx, ty, a.cor2, mais = true, tamanho = if (q == c) 3 else 1)
            }
            FamiliaDeArma.GRIMORIO -> if (q <= c + 1) {
                // O livro abre: duas páginas claras e uma que pisca; no contato, um brilho roxo.
                val bx = mx + s * 2
                val by = my - 2
                p.retangulo(bx - 3, by - 4, 3, 4, PAGINA)
                p.retangulo(bx + 1, by - 4, 3, 4, PAGINA)
                p.linhaV(bx, by - 4, 4, Paleta.ROXO1)
                if (pisca) p.linhaH(bx + if (s > 0) 1 else -3, by - 3, 3, a.cor1)
                if (q == c) EfeitosDeGolpe.clarao(p, bx, by - 2, 4, a.cor1, 0.2f)
            }
            else -> {
                // As lâminas brilham na ponta no fim do preparo.
                if (q == c - 2 || (c <= 2 && q == 0)) {
                    val comprimento = arma?.maoY ?: 8
                    val ang = pose.angulo * 0.017453292f
                    val tx = mx + (s * comprimento * sin(ang)).roundToInt()
                    val ty = my - (comprimento * cos(ang)).roundToInt()
                    EfeitosDeGolpe.faisca(p, tx, ty, Paleta.BRANCO, mais = true, tamanho = if (g.terceiro) 2 else 1)
                }
            }
        }
    }

    /** O sopro do cajado do dragão: chamas num leque de 40° até 40 px, saindo da gema. */
    private fun sopro(p: Pincel, gx: Int, gy: Int, g: GolpeDoHeroi) {
        val f = ((g.idade * 30f - g.contato) / 9f).coerceIn(0f, 1f)
        val ang = g.angulo
        for (i in 0 until 14) {
            val k = (i + (batalha.relogio * 30f).toInt()) % 14
            val d = 4f + k * 2.6f
            val lado = (ruido(i, g.posicao, 9) % 100 / 100f - 0.5f) * 0.7f * (d / 40f)
            val a = ang + lado
            val px = (gx + cos(a) * d).roundToInt()
            val py = (gy + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO).roundToInt()
            val cor = when {
                k < 4 -> Paleta.BRANCO
                k < 8 -> CorDoRastro.AMARELO
                k < 11 -> CorDoRastro.LARANJA
                else -> CorDoRastro.VERMELHO
            }
            val alfa = (230 * (1f - f * 0.5f) * (1f - k / 16f)).toInt()
            p.circuloCheio(px, py, if (k in 4..10) 1 else 0, Cor.comAlfa(cor, alfa))
        }
    }

    // ---- O rastro ----------------------------------------------------------------------------

    /**
     * O rastro do golpe de perto, por cima de todos: o arco do corte (que afina e escurece depois do contato), a
     * linha da estocada com os riscos de velocidade, o risco da pancada e a poeira, o X das adagas. No 3º golpe,
     * mais grosso, com clarão e onda de choque no alvo.
     */
    fun rastro(p: Pincel, g: GolpeDoHeroi, x: Int, y: Int, corpo: Int, esquerda: Boolean) {
        val q = g.quadro
        val c = g.contato
        val a = g.ataque
        val t = g.terceiro
        val s = if (esquerda) -1 else 1
        val cx = x
        val cy = y - 9 - corpo
        val grosso = if (t) 2 else 0
        // A espessura e a força do rastro: cheio no quadro antes do contato e no contato, depois afina.
        fun espessura(base: Int): Int = when (q - c) {
            -1, 0 -> base + grosso
            1 -> base - 1 + grosso
            2 -> max(1, base - 2 + grosso)
            else -> 0
        }
        fun alfa(): Int = when (q - c) {
            -1, 0 -> 255
            1 -> 200
            else -> 140
        }
        when (a.forma) {
            FormaDoAtaque.ARCO, FormaDoAtaque.SOPRO -> if (a.forma == FormaDoAtaque.ARCO) arcoDoCorte(p, g, cx, cy, s, ::espessura, ::alfa)
            FormaDoAtaque.LINHA -> {
                if (t && (a.terceiro == Terceiro.GIRO || a.terceiro == Terceiro.CEIFA)) {
                    arcoDoCorte(p, g, cx, cy, s, ::espessura, ::alfa)
                } else {
                    val e = espessura(3)
                    if (e > 0) {
                        val alcance = if (t && a.terceiro == Terceiro.ESTOCADA_LONGA) a.alcanceDoTerceiro else a.alcance
                        val pontas = if (t && a.terceiro == Terceiro.TRES_PONTAS) listOf(-0.17f, 0f, 0.17f) else listOf(0f)
                        for (d in pontas) {
                            val ang = g.angulo + d
                            val x0 = cx + s * 4f
                            val y0 = cy.toFloat() + 2f
                            EfeitosDeGolpe.rastroEmLinha(
                                p, x0, y0, x0 + cos(ang) * alcance, y0 + sin(ang) * alcance * EfeitosDeGolpe.ACHATAMENTO,
                                e, a.cor1, a.cor2, alfa(), riscos = if (q <= c) 3 else 0,
                            )
                        }
                    }
                }
            }
            FormaDoAtaque.CIRCULO -> {
                // A pancada: o risco do martelo descendo, o clarão no chão e a onda pequena.
                val centroX = (h.x + cos(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA).roundToInt()
                val centroY = (h.y + sin(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA).roundToInt()
                if (q == c - 1) {
                    EfeitosDeGolpe.rastroEmArco(
                        p, cx + s * 4, cy - 2, 12f, if (s > 0) -2.4f else -0.74f, if (s > 0) 0.3f else -3.44f,
                        3 + grosso, a.cor1, a.cor2, achatado = false,
                    )
                }
                if (q in c..c + 3 && !(t && a.terceiro == Terceiro.TREMOR)) {
                    val f = (q - c) / 3f
                    EfeitosDeGolpe.clarao(p, centroX, centroY - 2, 5, a.cor1, f)
                    EfeitosDeGolpe.ondaDeChoque(p, centroX, centroY, a.largura, a.cor1, f)
                }
                if (t && a.terceiro == Terceiro.TREMOR && q in c..c + 2) {
                    EfeitosDeGolpe.clarao(p, h.x.roundToInt(), h.y.roundToInt() - 3, 8, a.cor1, (q - c) / 2f)
                }
            }
            else -> Unit
        }
        if (a.familia == FamiliaDeArma.ADAGAS) {
            // Os dois cortes em X (no atravessar, maiores, no alvo).
            val e = espessura(2)
            if (e > 0) {
                val (bx, by, tam) = if (t && a.terceiro == Terceiro.ATRAVESSAR) {
                    Triple(g.alvoX.roundToInt(), g.alvoY.roundToInt() - 10, 8)
                } else {
                    Triple(cx + s * 9, cy, 6)
                }
                EfeitosDeGolpe.rastroEmLinha(p, bx - s * tam.toFloat(), by - tam.toFloat(), bx + s * tam.toFloat(), by + tam.toFloat(), e, a.cor1, a.cor2, alfa())
                EfeitosDeGolpe.rastroEmLinha(p, bx - s * tam.toFloat(), by + tam.toFloat(), bx + s * tam.toFloat(), by - tam.toFloat(), e, a.cor2, a.cor1, alfa())
            }
        }
        // O 3º golpe de perto pega: clarão e onda de choque no alvo.
        if (t && !a.aDistancia && g.pegou > 0 && q in c..c + 3) {
            val f = (q - c) / 4f
            val ax = g.alvoX.roundToInt()
            val ay = g.alvoY.roundToInt()
            EfeitosDeGolpe.clarao(p, ax, ay - 9, 7, a.cor1, f)
            EfeitosDeGolpe.ondaDeChoque(p, ax, ay, 14f, a.cor1, f)
            EfeitosDeGolpe.estilhacos(p, ax, ay - 9, 6, 10f, a.cor2, f, g.posicao * 31 + ax, gravidade = 3f)
        }
    }

    /** O arco do corte: a varrida (o giro e o rodopio dão a volta inteira). */
    private fun arcoDoCorte(p: Pincel, g: GolpeDoHeroi, cx: Int, cy: Int, s: Int, espessura: (Int) -> Int, alfa: () -> Int) {
        val q = g.quadro
        val c = g.contato
        val a = g.ataque
        val t = g.terceiro
        val dir = s.toFloat()
        when {
            t && a.terceiro == Terceiro.GIRO -> {
                // Um quarto da volta por quadro (Q3 a Q6), e a volta inteira no contato.
                val quartos = (q - 1).coerceIn(0, 4)
                if (q in 2..c) {
                    EfeitosDeGolpe.rastroEmArco(
                        p, cx, cy, 22f, g.angulo, g.angulo + dir * quartos * PI.toFloat() / 2f, if (q == c) 6 else 5,
                        a.cor1, a.cor2, miolo = 50,
                    )
                } else if (q in c + 1..c + 2) {
                    EfeitosDeGolpe.rastroEmArco(p, cx, cy, 22f, g.angulo, g.angulo + dir * 2f * PI.toFloat(), 5 - 2 * (q - c), a.cor1, a.cor2, alfa = 160)
                }
            }
            t && a.terceiro == Terceiro.RODOPIO -> if (q in 3..10) {
                // Duas voltas em 6 quadros: um meio arco que gira 120° por quadro.
                val ini = g.angulo + dir * (q - 3) * 2.09f
                EfeitosDeGolpe.rastroEmArco(
                    p, cx, cy, 24f, ini, ini + dir * PI.toFloat(), if (q <= 8) 6 else 3, a.cor1, a.cor2,
                    alfa = if (q <= 8) 255 else 150, miolo = if (q <= 8) 50 else 0,
                )
            }
            else -> {
                val e = espessura(4)
                if (e <= 0) return
                val raio = if (t && a.terceiro == Terceiro.CEIFA) 30f else a.alcance
                val abertura = (if (t && a.terceiro == Terceiro.CEIFA) 180f else a.angulo) * PI.toFloat() / 180f
                val meia = abertura / 2f
                // Para quem olha para a direita, o corte desce no sentido do relógio; para a esquerda, ao contrário.
                val de = g.angulo - dir * meia
                val ate = g.angulo + dir * meia
                EfeitosDeGolpe.rastroEmArco(p, cx, cy, raio, de, ate, e, a.cor1, a.cor2, alfa(), miolo = if (q - c in -1..0) 60 else 0)
            }
        }
    }

    // ---- Os tiros ----------------------------------------------------------------------------

    /** Os tiros do herói: a flecha, o virote, o orbe, a mão de sombra, os corvinhos, a meia-lua, a faca e o machado. */
    fun tiro(p: Pincel, t: Tiro) {
        val g = t.golpe
        val cor1 = g?.ataque?.cor1 ?: CorDoRastro.BRANCO
        val cor2 = g?.ataque?.cor2 ?: CorDoRastro.BRANCO
        val grande = g?.terceiro == true
        val x = t.x
        val y = t.y - 9f
        val dx = t.dx
        val dy = t.dy
        val ix = x.roundToInt()
        val iy = y.roundToInt()
        when (t.tipo) {
            TipoDeTiro.FLECHA -> {
                // A flecha: haste de 6 px (a carregada, 8, com a ponta acesa), penas claras e um rastro fino.
                val comp = if (grande) 8f else 6f
                val rastro = if (grande) 16f else 9f
                EfeitosDeGolpe.rastroEmLinha(p, x - dx * (comp + rastro), y - dy * (comp + rastro), x - dx * comp, y - dy * comp, if (grande) 2 else 1, cor2, cor2, if (grande) 200 else 120)
                p.linha((x - dx * comp).roundToInt(), (y - dy * comp).roundToInt(), ix, iy, Paleta.MADEIRA2)
                val penaX = (x - dx * comp).roundToInt()
                val penaY = (y - dy * comp).roundToInt()
                p.ponto(penaX - (dy * 1.2f).roundToInt(), penaY + (dx * 1.2f).roundToInt(), Paleta.BRANCO)
                p.ponto(penaX + (dy * 1.2f).roundToInt(), penaY - (dx * 1.2f).roundToInt(), Paleta.BRANCO)
                if (grande) p.circuloCheio(ix, iy, 2, Cor.comAlfa(cor1, 120))
                p.ponto(ix, iy, cor1)
                p.ponto((x + dx).roundToInt(), (y + dy).roundToInt(), if (grande) Paleta.BRANCO else Cor.comAlfa(cor1, 200))
            }
            TipoDeTiro.VIROTE -> {
                // O virote: curto e grosso (o pesado, mais comprido, com brilho), com rastro.
                val comp = if (grande) 7f else 5f
                EfeitosDeGolpe.rastroEmLinha(p, x - dx * (comp + 14f), y - dy * (comp + 14f), x - dx * comp, y - dy * comp, if (grande) 3 else 2, cor2, cor1, if (grande) 210 else 140)
                for (k in 0..1) {
                    val ox = (-dy * k).roundToInt()
                    val oy = (dx * k).roundToInt()
                    p.linha((x - dx * comp).roundToInt() + ox, (y - dy * comp).roundToInt() + oy, ix + ox, iy + oy, Paleta.MADEIRA1)
                }
                if (grande) p.circuloCheio(ix, iy, 2, Cor.comAlfa(cor1, 140))
                p.ponto(ix, iy, Paleta.PEDRA3)
                p.ponto((x + dx).roundToInt(), (y + dy).roundToInt(), Paleta.BRANCO)
            }
            TipoDeTiro.ORBE -> {
                // O orbe: miolo branco, corpo na cor, um halo e 4 pontos de rastro; o grande tem faíscas em volta.
                val cor = corDoElemento(g)
                val r = if (grande) 3 else 2
                for (k in 1..4) {
                    val px = (x - dx * 3.5f * k).roundToInt()
                    val py = (y - dy * 3.5f * k + sin(t.andou / 5f + k) * 1.5f).roundToInt()
                    p.circuloCheio(px, py, if (k == 1 && grande) 1 else 0, Cor.comAlfa(if (k % 2 == 0) cor2 else cor, 220 - k * 45))
                }
                p.circuloCheio(ix, iy, r + 2, Cor.comAlfa(cor, 60))
                p.circuloCheio(ix, iy, r + 1, Cor.comAlfa(cor, 110))
                p.circuloCheio(ix, iy, r, cor)
                p.circuloCheio(ix, iy, r - 1, Cor.misturar(cor, Paleta.BRANCO, 0.6f))
                p.ponto(ix - 1, iy - 1, Paleta.BRANCO)
                if (grande) {
                    for (k in 0 until 3) {
                        val a = batalha.relogio * 12f + k * 2.094f
                        EfeitosDeGolpe.faisca(p, (x + cos(a) * 6f).roundToInt(), (y + sin(a) * 4f).roundToInt(), cor, mais = k % 2 == 0, tamanho = 1)
                    }
                }
            }
            TipoDeTiro.MAO, TipoDeTiro.CORVINHO -> {
                // O S: a mão (ou o corvinho) vai de um lado para o outro do caminho.
                val lado = t.curva * sin(t.andou / 9f) * 4f
                val mx = (x - dy * lado).roundToInt()
                val my = (y + dx * lado).roundToInt()
                if (t.tipo == TipoDeTiro.MAO) mao(p, mx, my, dx, dy, cor1) else corvinho(p, mx, my, dx)
                p.ponto((mx - dx * 4f).roundToInt(), (my - dy * 4f).roundToInt(), Cor.comAlfa(cor1, 120))
            }
            TipoDeTiro.MEIA_LUA -> {
                val ang = atan2(dy, dx)
                EfeitosDeGolpe.rastroEmArco(p, (x - dx * 4f).roundToInt(), iy, 6f, ang - 1.1f, ang + 1.1f, 2, cor1, cor2, achatado = false)
                EfeitosDeGolpe.rastroEmLinha(p, x - dx * 12f, y - dy * 12f, x - dx * 3f, y - dy * 3f, 1, cor2, cor2, 120)
            }
            TipoDeTiro.FACA -> {
                p.linha((x - dx * 4f).roundToInt(), (y - dy * 4f).roundToInt(), ix, iy, Paleta.PEDRA3)
                p.ponto((x - dx * 4f).roundToInt(), (y - dy * 4f).roundToInt(), Paleta.MADEIRA1)
                p.ponto(ix, iy, Paleta.BRANCO)
            }
            TipoDeTiro.MACHADO -> {
                // O machado girando: 4 posições, uma a cada 2 quadros.
                val giro = ((batalha.relogio * 15f).toInt() % 4) * PI.toFloat() / 2f
                for (k in 0..1) {
                    val a = giro + k * PI.toFloat()
                    val ex = (cos(a) * 4f).roundToInt()
                    val ey = (sin(a) * 4f).roundToInt()
                    p.linha(ix, iy, ix + ex, iy + ey, if (k == 0) Paleta.MADEIRA1 else Paleta.PEDRA2)
                }
                p.circuloCheio(ix + (cos(giro) * 4f).roundToInt(), iy + (sin(giro) * 4f).roundToInt(), 1, Paleta.PEDRA3)
                EfeitosDeGolpe.rastroEmArco(p, ix, iy, 6f, giro, giro + 2f, 1, cor1, cor2, alfa = 150, achatado = false)
            }
            TipoDeTiro.MAGIA, TipoDeTiro.BOLA_DE_FOGO -> Unit
        }
    }

    /** A mão de sombra: a palma de 5 × 5, roxo-escuro com borda clara, 3 dedos para a frente e fiapos atrás. */
    private fun mao(p: Pincel, x: Int, y: Int, dx: Float, dy: Float, cor: Int) {
        for (k in 1..4) {
            val fx = (x - dx * 3f * k + sin(batalha.relogio * 20f + k) * 1.2f).roundToInt()
            val fy = (y - dy * 3f * k + cos(batalha.relogio * 20f + k) * 1.2f).roundToInt()
            p.ponto(fx, fy, Cor.comAlfa(if (k % 2 == 0) Paleta.ROXO1 else Paleta.ROXO0, 220 - k * 45))
        }
        p.circuloCheio(x, y, 4, Cor.comAlfa(cor, 60))
        p.retangulo(x - 2, y - 2, 5, 5, Paleta.ROXO0)
        p.retangulo(x - 1, y - 1, 3, 3, Paleta.ROXO1)
        for (k in -1..1) {
            for (d in 3..4) {
                val ox = (-dy * k * 1.6f + dx * d).roundToInt()
                val oy = (dx * k * 1.6f + dy * d).roundToInt()
                p.ponto(x + ox, y + oy, if (d == 4) Paleta.ROXO2 else Paleta.ROXO0)
            }
        }
        p.ponto(x, y, cor)
        p.ponto(x - 1, y - 1, Paleta.ROXO3)
    }

    /** O corvinho do grimório do corvo: o corpo preto e as asas batendo. */
    private fun corvinho(p: Pincel, x: Int, y: Int, dx: Float) {
        val asa = if ((batalha.relogio * 20f).toInt() % 2 == 0) -1 else 1
        p.linhaH(x - 1, y, 3, Paleta.PRETO)
        p.ponto(x - 2, y + asa, Paleta.PRETO)
        p.ponto(x + 2, y + asa, Paleta.PRETO)
        p.ponto(x + if (dx >= 0f) 2 else -2, y - 1, CorDoRastro.AZUL)
    }

    // ---- Os efeitos --------------------------------------------------------------------------

    /** Desenha os efeitos do golpe do herói. Devolve false se o efeito não é um deles. */
    fun efeito(p: Pincel, e: Efeito): Boolean {
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        when (e) {
            is Faisca -> {
                // O estouro em volta, a faísca no meio e, no grande (o 3º, o crítico), o clarão.
                if (e.grande && e.idade < 2f / 30f) EfeitosDeGolpe.clarao(p, x, y, 6, e.cor, e.fracao)
                EfeitosDeGolpe.estouro(p, x, y, if (e.grande) 13f else 9f, e.cor, e.fracao, if (e.grande) 10 else 6, x * 3 + y)
                EfeitosDeGolpe.faisca(p, x, y, e.cor, e.cruz, if (e.grande) 3 else 2)
            }
            is Particulas -> particulas(p, e, x, y)
            is AnelDoGolpe -> if (e.selo) selo(p, e, x, y) else EfeitosDeGolpe.ondaDeChoque(p, x, y, e.raio, e.cor, e.fracao)
            is Feixe -> {
                // O feixe vai na hora; no 2º quadro, some do herói para o alvo.
                val f = if (e.idade < 1f / 30f) 0f else 0.6f
                val x0 = e.x + (e.paraX - e.x) * f
                val y0 = e.y + (e.paraY - e.y) * f
                p.linha(x0.roundToInt(), y0.roundToInt() + 1, e.paraX.roundToInt(), e.paraY.roundToInt() + 1, Cor.comAlfa(Paleta.PRETO, 150))
                p.linha(x0.roundToInt(), y0.roundToInt() - 1, e.paraX.roundToInt(), e.paraY.roundToInt() - 1, Cor.comAlfa(e.cor1, 200))
                p.linha(x0.roundToInt(), y0.roundToInt(), e.paraX.roundToInt(), e.paraY.roundToInt(), Paleta.BRANCO)
                EfeitosDeGolpe.faisca(p, e.paraX.roundToInt(), e.paraY.roundToInt(), e.cor2, mais = true, tamanho = 2)
            }
            is RaioDoChoque -> Cinema.relampago(p, x, y, e.paraX.roundToInt(), e.paraY.roundToInt(), x * 7 + y, CorDoRastro.AMARELO)
            is Corda -> {
                val meioX = (e.x + e.paraX) / 2f
                val meioY = (e.y + e.paraY) / 2f + 3f * (1f - e.fracao)
                p.linha(x, y, meioX.roundToInt(), meioY.roundToInt(), CORDA)
                p.linha(meioX.roundToInt(), meioY.roundToInt(), e.paraX.roundToInt(), e.paraY.roundToInt(), CORDA)
            }
            is EstrelaCadente -> {
                val cai = (e.fracao / 0.6f).coerceIn(0f, 1f)
                if (cai < 1f) {
                    val sy = y - 34 + (cai * 26f).roundToInt()
                    EfeitosDeGolpe.rastroEmLinha(p, e.x - 6f, sy - 10f, e.x, sy.toFloat(), 2, CorDoRastro.AMARELO, Paleta.BRANCO, 200)
                    EfeitosDeGolpe.faisca(p, x, sy, CorDoRastro.AMARELO, mais = true, tamanho = 2)
                } else {
                    val f = (e.fracao - 0.6f) / 0.4f
                    EfeitosDeGolpe.clarao(p, x, y - 8, 6, CorDoRastro.AMARELO, f)
                    EfeitosDeGolpe.ondaDeChoque(p, x, y, e.raio, CorDoRastro.AMARELO, f)
                    EfeitosDeGolpe.estilhacos(p, x, y - 8, 6, 12f, CorDoRastro.AMARELO, f, x + y)
                }
            }
            is Cravada -> {
                val nx = e.noX.roundToInt()
                val ny = e.noY.roundToInt()
                p.linha((e.noX - e.dx * 4f).roundToInt(), (e.noY - e.dy * 4f).roundToInt(), nx, ny, Paleta.MADEIRA2)
                p.ponto((e.noX - e.dx * 4f).roundToInt(), (e.noY - e.dy * 4f).roundToInt(), Paleta.BRANCO)
                p.ponto(nx, ny, e.cor)
            }
            is Aparo -> {
                // O escudo segura: um arco claro na frente e uma faísca.
                val s = if (e.x < h.x) -1 else 1
                EfeitosDeGolpe.rastroEmArco(p, x - s * 3, y, 6f, if (s > 0) -1.2f else PI.toFloat() + 1.2f, if (s > 0) 1.2f else PI.toFloat() - 1.2f, 2, Paleta.BRANCO, CorDoRastro.PRATA, achatado = false)
                EfeitosDeGolpe.faisca(p, x + s * 3, y, CorDoRastro.PRATA, mais = false, tamanho = 2)
            }
            else -> return false
        }
        return true
    }

    private fun particulas(p: Pincel, e: Particulas, x: Int, y: Int) {
        val f = e.fracao
        val semente = x * 13 + y * 7
        when (e.tipo) {
            TipoDeParticula.PALHA -> EfeitosDeGolpe.estilhacos(p, x, y, 3, 7f, Paleta.TRIGO3, f, semente, e.angulo, 1.2f, gravidade = 3f)
            TipoDeParticula.LASCAS -> EfeitosDeGolpe.estilhacos(p, x, y, 2, 7f, Paleta.PEDRA2, f, semente, e.angulo, 1.4f, gravidade = 4f, tamanho = 2)
            TipoDeParticula.POEIRA -> EfeitosDeGolpe.poeira(p, x, y, 12f, Paleta.TERRA2, f, semente)
            TipoDeParticula.BRASAS -> EfeitosDeGolpe.brasas(p, x, y, 2, 9f, f, semente)
            TipoDeParticula.FLOCO -> {
                val fy = y + (f * 5f).roundToInt()
                EfeitosDeGolpe.faisca(p, x + 3, fy, CorDoRastro.AZUL_GELO, mais = (f * 6f).toInt() % 2 == 0, tamanho = 1)
            }
            TipoDeParticula.GOTA_VERMELHA, TipoDeParticula.GOTA_AZUL -> {
                val cor = if (e.tipo == TipoDeParticula.GOTA_VERMELHA) CorDoRastro.VERMELHO else CorDoRastro.AZUL
                val gy = y + (f * f * 7f).roundToInt()
                p.ponto(x + 2, gy, cor)
                p.ponto(x + 2, gy - 1, Cor.comAlfa(cor, 140))
            }
            TipoDeParticula.BOLHA -> {
                val by = y - (f * 6f).roundToInt()
                val bx = x + (sin(f * 9f) * 1.5f).roundToInt()
                p.ponto(bx - 1, by, CorDoRastro.VERDE)
                p.ponto(bx + 1, by, CorDoRastro.VERDE)
                p.ponto(bx, by - 1, CorDoRastro.VERDE)
                p.ponto(bx, by + 1, CorDoRastro.VERDE)
                p.ponto(bx, by, Cor.comAlfa(CorDoRastro.VERDE_CLARO, 120))
            }
            TipoDeParticula.LUZ -> EfeitosDeGolpe.faisca(p, x, y, e.cor, mais = true, tamanho = 2)
            TipoDeParticula.DRENO, TipoDeParticula.CURA -> {
                // Pontos de luz que voam do alvo até o herói.
                val quantos = if (e.tipo == TipoDeParticula.CURA) 3 else 1
                for (k in 0 until quantos) {
                    val fk = (f * 1.2f - k * 0.1f).coerceIn(0f, 1f)
                    val px = e.x + (h.x - e.x) * fk + sin(fk * 6f + k) * 3f
                    val py = e.y + (h.y - 12f - e.y) * fk - sin(fk * PI.toFloat()) * 8f
                    p.ponto(px.roundToInt(), py.roundToInt(), if (e.tipo == TipoDeParticula.CURA) Paleta.BRANCO else e.cor)
                    p.ponto(px.roundToInt(), py.roundToInt() + 1, Cor.comAlfa(e.cor, 150))
                }
            }
            TipoDeParticula.AREIA -> {
                EfeitosDeGolpe.estilhacos(p, x, y - 4, 10, 14f, CorDoRastro.AREIA, f, semente, gravidade = 2f)
                EfeitosDeGolpe.poeira(p, x, y, 12f, CorDoRastro.AREIA, f, semente)
            }
            TipoDeParticula.RACHADURA -> {
                val alfa = (255 * (1f - f)).toInt()
                p.linha(x - 2, y - 2, x, y, Cor.comAlfa(Paleta.PRETO, alfa))
                p.linha(x, y, x - 1, y + 2, Cor.comAlfa(Paleta.PRETO, alfa))
                p.ponto(x + 1, y - 1, Cor.comAlfa(CorDoRastro.VERMELHO, alfa))
            }
        }
    }

    /** O selo do cetro: o círculo se desenha no chão em 3 quadros e fecha, com 4 marcas por dentro. */
    private fun selo(p: Pincel, e: AnelDoGolpe, x: Int, y: Int) {
        val desenha = (e.idade / (3f / 30f)).coerceIn(0f, 1f)
        val alfa = (255 * (1f - ((e.fracao - 0.5f) * 2f).coerceIn(0f, 1f))).toInt()
        val volta = desenha * 2f * PI.toFloat()
        EfeitosDeGolpe.rastroEmArco(p, x, y, e.raio, -PI.toFloat() / 2f, -PI.toFloat() / 2f + volta, 2, e.cor, Paleta.BRANCO, alfa)
        if (desenha >= 1f) {
            for (k in 0 until 4) {
                val a = k * PI.toFloat() / 2f + e.idade * 3f
                p.ponto((x + cos(a) * e.raio * 0.55f).roundToInt(), (y + sin(a) * e.raio * 0.55f * EfeitosDeGolpe.ACHATAMENTO).roundToInt(), Cor.comAlfa(e.cor, alfa))
            }
        }
    }

    // ---- O chão e os estados -----------------------------------------------------------------

    /** As fendas que queimam e o chão em brasa, rente ao chão (embaixo das marcas dos monstros). */
    fun chao(p: Pincel) {
        for (c in batalha.chaoDoHeroi) {
            val alfa = (230 * (1f - c.fracao * c.fracao)).toInt()
            if (c.circulo) {
                val n = (c.raio * c.raio * 0.5f).toInt()
                for (i in 0 until n) {
                    val a = ruido(i, c.x0.toInt(), 3) % 628 / 100f
                    val d = sqrt(ruido(i, c.y0.toInt(), 4) % 1000 / 1000f) * c.raio
                    val px = (c.x0 + cos(a) * d).roundToInt()
                    val py = (c.y0 + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO).roundToInt()
                    val vivo = (i + (batalha.relogio * 12f).toInt()) % 5 == 0
                    p.ponto(px, py, Cor.comAlfa(if (vivo) CorDoRastro.AMARELO else if (i % 2 == 0) CorDoRastro.LARANJA else CorDoRastro.VERMELHO_ESCURO, alfa))
                }
            } else {
                // A fenda: uma linha escura com o fundo em brasa, que pisca.
                val vx = c.x1 - c.x0
                val vy = c.y1 - c.y0
                val comp = sqrt(vx * vx + vy * vy).coerceAtLeast(1f)
                val passos = comp.toInt()
                for (i in 0..passos) {
                    val f = i.toFloat() / passos
                    val zig = (ruido(i / 3, c.x0.toInt(), 5) % 3 - 1).toFloat()
                    val px = (c.x0 + vx * f - vy / comp * zig).roundToInt()
                    val py = (c.y0 + vy * f + vx / comp * zig).roundToInt()
                    p.ponto(px, py, Cor.comAlfa(Paleta.PRETO, alfa))
                    val brilho = (i + (batalha.relogio * 20f).toInt()) % 4 == 0
                    p.ponto(px, py - 1, Cor.comAlfa(if (brilho) CorDoRastro.AMARELO else CorDoRastro.LARANJA, alfa))
                }
            }
        }
    }

    /**
     * O que as armas deixam no monstro, desenhado em volta de um corpo de [alto] pixels com os pés em ([x], [y]): as raízes no pé
     * (preso), os 2 pontos cinza girando (cego), o sinal roxo (marcado) e as rachaduras.
     */
    fun estados(p: Pincel, m: Inimigo, alto: Int, x: Int, y: Int) {
        val topo = y - alto
        if (m.preso > 0f && !m.especie.voa) {
            for (k in -1..1 step 2) {
                val rx = x + k * 4
                p.linhaV(rx, y - 3, 4, Paleta.FOLHA1)
                p.ponto(rx + k, y - 3, Paleta.FOLHA2)
                p.ponto(rx - k, y - 1, Paleta.MADEIRA1)
                p.ponto(rx, y - 4, Paleta.FOLHA3)
            }
        }
        if (m.cego > 0f) {
            for (k in 0..1) {
                val a = batalha.relogio * 8f + k * PI.toFloat()
                p.ponto((x + cos(a) * 4f).roundToInt(), (topo - 2 + sin(a) * 1.5f).roundToInt(), Paleta.PEDRA3)
            }
        }
        if (m.marcado > 0f) {
            val sx = x
            val sy = topo - 5
            p.retangulo(sx - 1, sy - 1, 3, 3, Paleta.ROXO1)
            p.ponto(sx, sy, if ((batalha.relogio * 4f).toInt() % 2 == 0) Paleta.ROXO3 else Paleta.BRANCO)
            p.ponto(sx - 2, sy, Cor.comAlfa(Paleta.ROXO2, 160))
            p.ponto(sx + 2, sy, Cor.comAlfa(Paleta.ROXO2, 160))
        }
        for (k in 0 until m.rachaduras) {
            val rx = x + (k - 1) * 4
            val ry = topo + 4 + k * 3
            p.ponto(rx, ry, Paleta.PRETO)
            p.ponto(rx + 1, ry + 1, Paleta.PRETO)
            p.ponto(rx, ry + 2, Cor.comAlfa(CorDoRastro.VERMELHO, 200))
        }
    }

    /** A cor do orbe e da gema: a do elemento no cajado dos elementos, vermelha no do dragão, a da arma nos outros. */
    private fun corDoElemento(g: GolpeDoHeroi?): Int = when (g?.elemento) {
        Propriedade.QUEIMAR -> CorDoRastro.LARANJA
        Propriedade.FRIO -> CorDoRastro.AZUL_GELO
        Propriedade.CHOQUE -> CorDoRastro.AMARELO
        else -> if (g?.ataque?.tem(Especial.CORVINHOS) == true) CorDoRastro.AZUL else g?.ataque?.cor1 ?: CorDoRastro.BRANCO
    }

    companion object {
        private val CORDA = Cor.rgb(0xE6DABC)
        private val PAGINA = Cor.rgb(0xF4ECD6)

        /** Quanto o monstro sobe na revirada do forcado, no meio do voo. */
        const val ALTURA_DA_REVIRADA = 6f

        /** A altura de agora do monstro revirado (sobe e cai em [GolpesDoHeroi.REVIRADA] s). */
        fun revirada(m: Inimigo): Float {
            if (m.revirado <= 0f) return 0f
            val f = 1f - m.revirado / GolpesDoHeroi.REVIRADA
            return sin(f * PI.toFloat()) * ALTURA_DA_REVIRADA
        }
    }
}
