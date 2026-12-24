package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Os monstros das regiões 1 a 4, em tamanho de luta e de mapa. Os de cada região se parecem com o lugar em que vivem:
 * no Bosque, o que a corrupção tomou da mata; na Estrada Real, armaduras sem ninguém dentro e os demônios que as
 * acordaram; nos Lagos, o que a água devolveu. Demônio tem chifre, couro escuro e brasa: nada de luz santa nele.
 */
object Monstros {

    // ---- Vale do Trigo ---------------------------------------------------------------------------------------

    private val COURO_DO_FAGULHO = rampa(0x3A0C14, 0x70181E, 0xA83028, 0xE06040)
    private val ASA_DO_FAGULHO = rampa(0x1C0A14, 0x3A1420, 0x5E2230, 0x84383C)
    private val CHIFRE_PRETO = rampa(0x120C14, 0x2A2028, 0x4A3C44, 0x7C6C70)
    private val PALHA = rampa(0x3A2410, 0x6E4A1C, 0xA87C34, 0xCCA85C)

    /** O Diabrete-Mor: o dobro de um diabrete, de barriga cheia e com um forcado roubado, em brasa. */
    val FAGULHO: Bicho by lazy {
        Bicho.feito(66, 60, 30) { g ->
            val sobe = if (g == Gesto.ANDANDO) 1.4f else 0f
            val y = 34f - sobe + if (g == Gesto.ARMANDO) 2f else if (g == Gesto.CANSADO) 5f else 0f
            val x = 30f + if (g == Gesto.ARMANDO) -2f else if (g == Gesto.GOLPE) 3f else 0f
            val bate = when (g) {
                Gesto.ANDANDO -> 0.1f
                Gesto.ARMANDO -> 1.15f
                Gesto.GOLPE -> 0.35f
                Gesto.CANSADO -> 0f
                else -> 0.85f
            }
            asa(x + 3f, y - 8f, 1f, bate, 21f, ASA_DO_FAGULHO.map { Cor.misturar(it, Paleta.PRETO, 0.25f) }, CHIFRE_PRETO[2])
            asa(x - 4f, y - 8f, -1f, bate, 26f, ASA_DO_FAGULHO, CHIFRE_PRETO[2])
            // O rabo de ponta farpada.
            membro(x - 6f, y + 6f, x - 14f, y + 12f, 3f, 2f, COURO_DO_FAGULHO)
            membro(x - 14f, y + 12f, x - 20f, y + 7f, 2f, 1.4f, COURO_DO_FAGULHO)
            placa(listOf(x - 23f to y + 8f, x - 20f to y + 2f, x - 17f to y + 7f), COURO_DO_FAGULHO, 0.9f)
            // As pernas de bode, encolhidas no ar.
            for ((dx, longe) in listOf(4f to true, -3f to false)) {
                val luz = if (longe) 0.35f else 0.6f
                membro(x + dx, y + 7f, x + dx - 2.5f, y + 14f, 5f, 3.4f, COURO_DO_FAGULHO, luz)
                membro(x + dx - 2.5f, y + 14f, x + dx + 1f, y + 20f, 3f, 2.2f, COURO_DO_FAGULHO, luz)
                membro(x + dx + 1f, y + 20f, x + dx + 3.4f, y + 21f, 2.4f, 1.6f, CHIFRE_PRETO, luz)
            }
            bola(x, y + 1f, 9.5f, 9f, COURO_DO_FAGULHO)
            bola(x + 2.6f, y + 3f, 6f, 6f, rampa(0x7A2A20, 0xB85034, 0xE88850, 0xFFB878))
            // O braço de longe.
            membro(x + 6f, y - 4f, x + 12f, y + 1f, 3.4f, 2.6f, COURO_DO_FAGULHO, 0.35f)
            // A cabeça: grande, de orelha rasgada, e o sorriso que não acaba.
            val cx = x + 5f
            val cy = y - 13f + if (g == Gesto.CANSADO) 3f else 0f
            chifre(cx - 4f, cy - 4f, cx - 12f, cy - 8f, cx - 8f, cy - 17f, 4.6f, CHIFRE_PRETO)
            chifre(cx + 4f, cy - 5f, cx + 12f, cy - 10f, cx + 7f, cy - 18f, 4.6f, CHIFRE_PRETO)
            placa(listOf(cx - 5f to cy - 1f, cx - 14f to cy - 4f, cx - 11f to cy, cx - 13f to cy + 2f, cx - 5f to cy + 3f), COURO_DO_FAGULHO, 0.6f)
            bola(cx, cy, 7.6f, 6.8f, COURO_DO_FAGULHO, 0.05f)
            // A coroa de palha queimada do Diabrete-Mor.
            for (k in 0..5) membro(cx - 5f + k * 2f, cy - 6f, cx - 5.6f + k * 2.2f, cy - 9f - (k % 2) * 1.6f, 1.6f, 1.1f, PALHA, 0.6f)
            linhaH((cx - 6f).toInt(), (cy - 6f).toInt(), 12, PALHA[1])
            olhosDeBrasa(cx.toInt() + 1, cy.toInt() - 2, fechados = g == Gesto.CANSADO, longe = 4)
            val aberta = if (g == Gesto.GOLPE || g == Gesto.ARMANDO) 3 else 1
            retangulo(cx.toInt() - 1, cy.toInt() + 2, 7, aberta, Cor.rgb(0x3A0810))
            for (k in 0..6 step 2) {
                ponto(cx.toInt() - 1 + k, cy.toInt() + 2, OSSO[3])
                if (aberta > 1) ponto(cx.toInt() + k, cy.toInt() + 1 + aberta, OSSO[2])
            }
            // O forcado em brasa.
            val (mx, my, giro) = when (g) {
                Gesto.ARMANDO -> Triple(x - 8f, y - 10f, -0.5f)
                Gesto.GOLPE -> Triple(x + 14f, y - 2f, 1.5f)
                Gesto.CANSADO -> Triple(x + 8f, y + 8f, 1.2f)
                else -> Triple(x + 9f, y + 1f, 0.35f)
            }
            membro(x - 6f, y - 4f, mx, my, 3.8f, 2.8f, COURO_DO_FAGULHO, 0.65f)
            forcadoEmBrasa(mx, my, giro)
            bola(mx, my, 2f, 2f, COURO_DO_FAGULHO, 0.15f)
        }
    }

    private fun Pincel.forcadoEmBrasa(x: Float, y: Float, giro: Float) {
        val ux = sin(giro)
        val uy = -cos(giro)
        membro(x - ux * 12f, y - uy * 12f, x + ux * 14f, y + uy * 14f, 1.8f, 1.8f, rampa(0x2E1C14, 0x5A3A24, 0x8A6038, 0xB88C58))
        for (k in -1..1) {
            val bx = x + ux * 14f - uy * k * 3.4f
            val by = y + uy * 14f + ux * k * 3.4f
            membro(bx, by, bx + ux * 6f, by + uy * 6f, 1.6f, 1f, BRASAS, 0.85f)
        }
        membro(x + ux * 14f - uy * -3.4f, y + uy * 14f + ux * -3.4f, x + ux * 14f - uy * 3.4f, y + uy * 14f + ux * 3.4f, 1.6f, 1.6f, BRASAS, 0.5f)
    }

    /** Dois olhos em brasa, o da frente maior. */
    private fun Pincel.olhosDeBrasa(x: Int, y: Int, fechados: Boolean = false, longe: Int = 3, cor: Int = BRASAS[3], centro: Int = Cor.rgb(0xFFE0A0)) {
        if (fechados) {
            linhaH(x - 1, y + 1, 2, BRASAS[1])
            linhaH(x - 1 + longe, y + 1, 2, BRASAS[1])
            return
        }
        retangulo(x - 1, y, 2, 2, cor)
        retangulo(x - 1 + longe, y, 2, 2, cor)
        ponto(x, y, centro)
        ponto(x + longe, y, centro)
    }

    private val CERDA = rampa(0x24140E, 0x4A2C1C, 0x7A4E30, 0xA87850)
    private val PORCO = Fera(CERDA, corpo = 9f, altura = 5.4f, peito = 6.6f, perna = 4.6f, grossa = 2.8f, pescoco = 4f, ergue = -0.6f, cabeca = 4.8f, focinho = 4.6f, rabo = 3f, olho = 0xF8D048, casco = CHIFRE_PRETO)

    /** O javali do Vale, com a crista de cerdas que levanta antes da investida. */
    val JAVALI: Bicho by lazy {
        Bicho.feito(48, 30, 21) { g ->
            fera(PORCO, g, 20f, 29f) { l, gesto ->
                val alto = if (gesto == Gesto.ARMANDO || gesto == Gesto.GOLPE) 4.6f else 2.8f
                for (k in 0..5) {
                    val px = l.corpoX + 7f - k * 2.6f
                    val py = l.corpoY - 4.6f + abs(k - 1.5f) * 0.5f
                    placa(listOf(px - 1.6f to py + 1.8f, px - 2.2f to py - alto + k * 0.3f, px + 1.4f to py + 1.4f), CERDA, 0.3f)
                }
                val hx = l.cabecaX
                val hy = l.cabecaY
                placa(listOf(hx - 2.4f to hy - 2.6f, hx - 3.4f to hy - 7f, hx + 0.8f to hy - 3.4f), CERDA, 0.72f)
                // As presas e o focinho de tomada.
                chifre(hx + 5f, hy + 2.4f, hx + 8f, hy + 1.6f, hx + 7.4f, hy - 2.4f, 2.6f, OSSO)
                chifre(hx + 2.4f, hy + 2.8f, hx + 5f, hy + 2.4f, hx + 4.8f, hy - 0.6f, 2.2f, OSSO)
                retangulo((hx + 7.4f).toInt(), hy.toInt() - 1, 2, 4, Cor.rgb(0xD08878))
                ponto((hx + 8.4f).toInt(), hy.toInt(), CERDA[0])
            }
        }
    }

    /** O corvo do Vale, com duas batidas de asa, o mergulho de asa fechada e a bicada. */
    val CORVO: Bicho by lazy {
        val pena = rampa(0x0E0E18, 0x20202E, 0x383A50, 0x646A88)
        val bico = rampa(0x7C4A10, 0xC07C1C, 0xF0B030, 0xF8DC80)
        Bicho.feito(36, 30, 17) { g ->
            val x = 16f
            val y = when (g) {
                Gesto.ANDANDO -> 15f
                Gesto.CANSADO -> 21f
                else -> 17f
            }
            // As pontas da asa: em cima, embaixo, ou coladas ao corpo no mergulho.
            fun umaAsa(longe: Boolean) {
                val luz = if (longe) 0.3f else 0.66f
                val d = if (longe) 3f else 0f
                val pontas = when (g) {
                    Gesto.PARADO, Gesto.DORMINDO -> listOf(-5f to -11f, -9f to -9f, -11f to -5f, -9f to -2f)
                    Gesto.ANDANDO -> listOf(-3f to 11f, -7f to 11f, -10f to 8f, -10f to 4f)
                    Gesto.ARMANDO -> listOf(0f to -14f, -4f to -14f, -8f to -11f, -9f to -7f)
                    Gesto.GOLPE -> listOf(-9f to -7f, -13f to -6f, -14f to -3f, -12f to -1f)
                    Gesto.CANSADO -> listOf(-7f to 3f, -10f to 4f, -12f to 5f, -11f to 2f)
                }
                val ombroX = x + 2f + d
                val ombroY = y - 1f
                for ((k, q) in pontas.withIndex()) membro(ombroX - k * 1.2f, ombroY, ombroX + q.first, ombroY + q.second, 3.6f, 1.6f, pena, luz - k * 0.06f)
            }
            umaAsa(longe = true)
            // O rabo em leque.
            for (k in -1..1) membro(x - 4f, y + 1f, x - 11f, y + 2.6f + k * 1.8f, 2.4f, 1.6f, pena, 0.45f + k * 0.12f)
            bola(x, y + 0.6f, 5.6f, 4.2f, pena)
            val hx = x + 6f + if (g == Gesto.GOLPE) 1.6f else 0f
            val hy = y - 3f + if (g == Gesto.GOLPE) 3.4f else if (g == Gesto.CANSADO) 1f else 0f
            bola(hx, hy, 3.8f, 3.6f, pena, 0.08f)
            // O bico, aberto para grasnar antes do mergulho.
            membro(hx + 3f, hy + 0.2f, hx + 7f, hy + if (g == Gesto.ARMANDO) -1f else 1.4f, 2.6f, 1.1f, bico, 0.8f)
            if (g == Gesto.ARMANDO) membro(hx + 2.6f, hy + 2f, hx + 6f, hy + 3.6f, 1.6f, 1f, bico, 0.5f)
            if (g == Gesto.CANSADO) ponto(hx.toInt() + 1, hy.toInt() - 1, pena[3]) else {
                retangulo(hx.toInt() + 1, hy.toInt() - 2, 2, 2, VERMELHO)
                ponto(hx.toInt() + 1, hy.toInt() - 2, Cor.rgb(0xFFC0B0))
            }
            // Os pés, com as garras para a frente no golpe.
            val garra = if (g == Gesto.GOLPE) 3f else 0f
            for (d in 0..1) membro(x + d * 2.4f, y + 4f, x + 1f + d * 2.4f + garra, y + 7.4f, 1f, 1f, bico, 0.6f)
            umaAsa(longe = false)
        }
    }

    /** O espantalho, o diabrete e o boneco de treino têm um desenho só: os gestos saem dele, dobrado. */
    val ESPANTALHO: Bicho by lazy {
        // Dormindo, ele é um espantalho qualquer: de olhos apagados.
        val f = Personagens.ESPANTALHO
        val apagar = mapOf(Cor.rgb(0xC070F8) to Cor.rgb(0x24140C), Cor.rgb(0xF0D8FF) to Cor.rgb(0x3A2A22))
        Bicho.dobrado(f, Figura(f.sprite.recolorir(apagar), f.pesX, f.pesY, f.olhaParaEsquerda))
    }
    val DIABRETE: Bicho by lazy { Bicho.deAsas(Personagens.DIABRETE_NA_LUTA, meio = 13, corpo = 5, ate = 19) }
    val BONECO: Bicho by lazy { Bicho.dobrado(Personagens.BONECO) }

    // ---- Bosque dos Sussurros --------------------------------------------------------------------------------

    private val CASCA_ESCURA = rampa(0x120C1C, 0x281C38, 0x443058, 0x6C5084)
    private val OSSO = rampa(0x6C6058, 0xA89C8C, 0xD8D0BC, 0xF8F4E4)
    private val PELO_SOMBRIO = rampa(0x14121E, 0x2C2A3E, 0x4A4664, 0x7A7698)
    private val LENHA = rampa(0x2A1A14, 0x4E3222, 0x7A5234, 0xA87C4C)
    private val VERDE_DA_MATA = rampa(0x14301C, 0x285030, 0x44803C, 0x80B850)
    private val ROXO_VIVO = Cor.rgb(0xC078F8)
    private val ROXO = Cor.rgb(0x8048B8)
    private val VERMELHO = Cor.rgb(0xFF4438)

    /**
     * Uma aranha de lado, [e] vezes o tamanho de base. As pernas dobram bem acima do corpo; as de perto deixam o rosto
     * livre, que vem por cima de tudo.
     */
    private fun Pincel.aranha(
        cx: Float, chao: Float, e: Float, g: Gesto, casca: List<Int>, ponta: Int,
        marca: Pincel.(Float, Float) -> Unit, rosto: Pincel.(Float, Float) -> Unit,
    ) {
        val desce = when (g) {
            Gesto.ARMANDO -> 0.6f
            Gesto.CANSADO -> 2.6f
            Gesto.GOLPE -> -0.8f
            Gesto.ANDANDO -> -0.5f
            else -> 0f
        } * e
        val x = cx + (if (g == Gesto.ARMANDO) -1.6f else if (g == Gesto.GOLPE) 2f else 0f) * e
        val y = chao - 5.4f * e + desce
        fun perna(k: Int, longe: Boolean) {
            val raiz = x + (0.8f + (k - 1.5f) * 1.3f) * e
            val abre = (if (longe) PERNAS_DE_LONGE else PERNAS_DE_PERTO)[k] * e
            val anda = if (g == Gesto.ANDANDO) (if ((k + (if (longe) 1 else 0)) % 2 == 0) 1.5f else -1.5f) * e else 0f
            var px = x + abre + anda
            var py = chao - if (longe) 1.5f * e else 0.4f
            var jx = raiz + (px - raiz) * 0.56f
            var jy = y - (if (longe) 4.6f else 6.4f - abs(k - 1.5f) * 0.5f) * e + desce * 0.5f
            if (k == 3 && g == Gesto.ARMANDO) {
                jx = x + (if (longe) 8.6f else 7f) * e
                jy = y - 4.6f * e
                px = x + (if (longe) 9.4f else 6.4f) * e
                py = y - 10.4f * e
            } else if (k == 3 && g == Gesto.GOLPE) {
                jx = x + 8.4f * e
                jy = y - (if (longe) 6f else 5f) * e
                px = x + (if (longe) 13f else 12.4f) * e
                py = y + (if (longe) 0.6f else 3f) * e
            }
            val luz = if (longe) 0.24f else 0.66f
            membro(raiz, y - 0.4f * e, jx, jy, 1.4f * e, 1.1f * e, casca, luz)
            membro(jx, jy, px, py, 1.1f * e, 0.7f * e, casca, luz)
            membro(px + (jx - px) * 0.2f, py + (jy - py) * 0.2f, px, py, 0.8f * e, 0.6f * e, listOf(ponta, ponta), 0.5f)
        }
        for (k in 0..3) perna(k, longe = true)
        bola(x - 5f * e, y - 1.8f * e, 5f * e, 4.2f * e, casca)
        marca(x - 5f * e, y - 1.8f * e)
        bola(x + 2.4f * e, y, 3.8f * e, 2.9f * e, casca, 0.08f)
        for (k in 0..3) perna(k, longe = false)
        rosto(x + 4.4f * e, y)
    }

    private val PERNAS_DE_PERTO = floatArrayOf(-10.4f, -5.4f, 1.8f, 10.2f)
    private val PERNAS_DE_LONGE = floatArrayOf(-8.2f, -2.6f, 5.6f, 8.4f)

    /** Uma aranha do tamanho de um gato, que desce das copas por um fio. */
    val ARANHICO: Bicho by lazy {
        Bicho.feito(36, 26, 16) { g ->
            aranha(
                16f, 24f, 1.25f, g, CASCA_ESCURA, OSSO[2],
                marca = { mx, my ->
                    ponto(mx.toInt() - 1, my.toInt() - 2, ROXO_VIVO)
                    retangulo(mx.toInt() - 1, my.toInt() - 1, 2, 2, ROXO_VIVO)
                    ponto(mx.toInt(), my.toInt() + 1, ROXO_VIVO)
                },
                rosto = { rx, ry ->
                    val cor = if (g == Gesto.CANSADO) Cor.rgb(0x8A2830) else VERMELHO
                    retangulo(rx.toInt() - 1, ry.toInt() - 1, 2, 2, cor)
                    ponto(rx.toInt() + 2, ry.toInt() - 1, cor)
                    ponto(rx.toInt() - 3, ry.toInt() - 2, cor)
                    ponto(rx.toInt(), ry.toInt() + 2, OSSO[3])
                    ponto(rx.toInt() + 2, ry.toInt() + 2, OSSO[3])
                    if (g == Gesto.GOLPE || g == Gesto.ARMANDO) {
                        ponto(rx.toInt(), ry.toInt() + 3, OSSO[2])
                        ponto(rx.toInt() + 2, ry.toInt() + 3, OSSO[2])
                    }
                },
            )
        }
    }

    private val LOBO = Fera(PELO_SOMBRIO, corpo = 8.4f, altura = 4.2f, peito = 4.8f, perna = 7.4f, rabo = 7.5f, focinho = 4f)

    /** O lobo que anda na frente da própria sombra. */
    val LOBO_SOMBRIO: Bicho by lazy {
        Bicho.feito(48, 28, 21) { g ->
            fera(LOBO, g, 20f, 27f) { l, gesto ->
                orelhas(l, PELO_SOMBRIO, deitadas = gesto == Gesto.ARMANDO || gesto == Gesto.CANSADO)
                // A juba eriçada, do pescoço ao lombo.
                val alto = if (gesto == Gesto.ARMANDO || gesto == Gesto.GOLPE) 4f else 2.6f
                for (k in 0..4) {
                    val px = l.corpoX + 7f - k * 2.8f
                    val py = l.corpoY - 3.6f + k * 0.35f - if (k == 0) 1.6f else 0f
                    placa(listOf(px - 1.8f to py + 1.6f, px - 2.4f to py - alto + k * 0.4f, px + 1.4f to py + 1.2f), PELO_SOMBRIO, 0.85f)
                }
            }
        }
    }

    private fun Pincel.orelhas(l: Lugares, pelo: List<Int>, deitadas: Boolean) {
        val hx = l.cabecaX
        val hy = l.cabecaY
        if (deitadas) {
            placa(listOf(hx - 0.5f to hy - 2.4f, hx - 5f to hy - 3.6f, hx - 2.6f to hy - 0.6f), pelo, 0.55f)
        } else {
            placa(listOf(hx + 0.8f to hy - 2.4f, hx + 1.8f to hy - 6.4f, hx + 3f to hy - 2f), pelo, 0.4f)
            placa(listOf(hx - 2.6f to hy - 1.8f, hx - 1.8f to hy - 7f, hx + 0.8f to hy - 2.4f), pelo, 0.8f)
        }
    }

    /** Um toco cortado que cansou de ser banco. Dormindo, é só um toco. */
    val TOCO_RAIVOSO: Bicho by lazy {
        Bicho.feito(48, 38, 23) { g ->
            val x = 23f + if (g == Gesto.ARMANDO) -2f else if (g == Gesto.GOLPE) 3f else 0f
            val alto = when (g) {
                Gesto.ARMANDO -> 15f
                Gesto.CANSADO -> 15.5f
                Gesto.ANDANDO -> 18.4f
                else -> 17.4f
            }
            val topo = 35f - alto
            val acordado = g != Gesto.DORMINDO
            // As raízes, que viraram pernas.
            for ((k, dx) in listOf(-9f, -4.5f, 4f, 9f).withIndex()) {
                val anda = if (g == Gesto.ANDANDO) (if (k % 2 == 0) 1.6f else -1.4f) else 0f
                membro(x + dx * 0.55f, 31f, x + dx + anda, 36f - if (g == Gesto.ANDANDO && k % 2 == 0) 1.6f else 0f, 4f, 2f, LENHA, 0.5f)
            }
            fun braco(lado: Float, longe: Boolean) {
                if (!acordado) return
                val ox = x + lado * 7f
                val oy = topo + 7f
                val (cx, cy) = when (g) {
                    Gesto.ARMANDO -> ox + lado * 5f to oy - 8f
                    Gesto.GOLPE -> ox + (if (lado > 0) 9f else -3f) to oy - if (lado > 0) 1f else 6f
                    Gesto.CANSADO -> ox + lado * 5f to oy + 6f
                    else -> ox + lado * 6f to oy - 2f
                }
                val (mx, my) = when (g) {
                    Gesto.ARMANDO -> cx + lado * 1f to cy - 7f
                    Gesto.GOLPE -> cx + 6f to cy + if (lado > 0) 2f else -2f
                    Gesto.CANSADO -> cx + lado * 2f to cy + 6f
                    else -> cx + lado * 4f to cy - 6f
                }
                val luz = if (longe) 0.34f else 0.6f
                membro(ox, oy, cx, cy, 3.4f, 2.6f, LENHA, luz)
                membro(cx, cy, mx, my, 2.6f, 1.6f, LENHA, luz)
                // Os dedos de graveto e as folhas que ficaram.
                for (k in -1..1) membro(mx, my, mx + k * 2.2f + (if (g == Gesto.GOLPE) 2.6f else 0f), my + if (g == Gesto.CANSADO) 3f else if (g == Gesto.GOLPE) k * 2f else -3f, 1.2f, 0.8f, LENHA, luz)
                bola(cx - lado, cy - 1.6f, 2f, 1.5f, VERDE_DA_MATA)
            }
            braco(1f, longe = true)
            placa(listOf(x - 8.5f to topo + 2f, x + 8.5f to topo + 2f, x + 10f to 33f, x - 10f to 33f), LENHA, 0.82f, 0.034f)
            for ((dx, h) in listOf(-6 to 8, -2 to 5, 5 to 9)) linhaV((x + dx).toInt(), (topo + 5f).toInt() + (dx and 3), h, LENHA[0])
            // O corte em cima, com os anéis.
            elipseCheia(x.toInt(), (topo + 2f).toInt(), 9, 3, Cor.rgb(0xD0A468))
            elipseCheia(x.toInt(), (topo + 2f).toInt(), 6, 2, Cor.rgb(0xA87840))
            elipseCheia(x.toInt(), (topo + 2f).toInt(), 3, 1, Cor.rgb(0xE0BC84))
            bola(x - 7.5f, topo + 5f, 3f, 2f, VERDE_DA_MATA)
            bola(x + 8f, 31f, 2.6f, 1.8f, VERDE_DA_MATA)
            if (acordado) {
                val oy = topo.toInt() + 9
                val ox = x.toInt() + 1
                // Duas frestas acesas, e a boca é uma rachadura com farpas.
                val seiva = Cor.rgb(if (g == Gesto.CANSADO) 0x9C7028 else 0xF8C838)
                retangulo(ox - 5, oy, 4, 3, LENHA[0])
                retangulo(ox + 2, oy, 4, 3, LENHA[0])
                linhaH(ox - 4, oy + 1, 3, seiva)
                linhaH(ox + 2, oy + 1, 3, seiva)
                ponto(ox - 5, oy - 1, LENHA[0])
                ponto(ox + 6, oy - 1, LENHA[0])
                val boca = if (g == Gesto.GOLPE || g == Gesto.ARMANDO) 5 else 3
                retangulo(ox - 5, oy + 5, 11, boca, LENHA[0])
                for (k in 0 until 11 step 2) ponto(ox - 5 + k, oy + 5, LENHA[3])
                for (k in 1 until 11 step 2) ponto(ox - 5 + k, oy + 4 + boca, LENHA[3])
            }
            braco(-1f, longe = false)
        }
    }

    /** Uma vagem de brejo com dentes de semente. Incha, vira a boca e cospe. */
    val VAGEM_CUSPIDEIRA: Bicho by lazy {
        val casca = rampa(0x1C3818, 0x346428, 0x5C9838, 0xA0CC58)
        val carne = rampa(0x5C1840, 0x982858, 0xD05080, 0xF090A8)
        Bicho.feito(40, 38, 17) { g ->
            val balanca = if (g == Gesto.ANDANDO) 1.6f else 0f
            // As raízes e as folhas do pé.
            for ((k, dx) in listOf(-7f, -3f, 3f, 7f).withIndex()) membro(17f, 32f, 17f + dx + if (k % 2 == 0) balanca else -balanca, 36f, 2.4f, 1.4f, casca, 0.4f)
            for ((dx, dy) in listOf(-11f to -3f, 11f to -2f, -8f to -7f)) {
                placa(listOf(17f to 33f, 17f + dx * 0.5f to 32f + dy, 17f + dx to 31f + dy * 0.4f, 17f + dx * 0.4f to 34.5f), casca, 0.8f)
            }
            val (hx, hy) = when (g) {
                Gesto.ARMANDO -> 14f to 15f
                Gesto.GOLPE -> 24f to 17f
                Gesto.CANSADO -> 22f to 25f
                else -> 18f + balanca to 15f
            }
            membro(17f, 33f, 13f, 25f, 3f, 2.6f, casca)
            membro(13f, 25f, hx - 4f, hy + 4f, 2.6f, 3f, casca)
            val gordo = if (g == Gesto.ARMANDO) 1.3f else 1f
            // A cabeça é uma vagem aberta: a casca por fora, a carne por dentro, os dentes na beira.
            bola(hx, hy, 9f * gordo, 7f * gordo, casca)
            val abre = when (g) {
                Gesto.GOLPE -> 5.4f
                Gesto.ARMANDO -> 1.6f
                Gesto.CANSADO -> 1f
                else -> 3f
            }
            val bx = hx + 5f * gordo
            bola(bx, hy, 3.6f, abre, carne, -0.1f)
            elipseCheia(bx.toInt() + 1, hy.toInt(), 1, (abre * 0.6f).toInt(), carne[0])
            for (k in 0..3) {
                val a = -1.1f + k * 0.74f
                ponto((bx + cos(a) * 3.6f).toInt(), (hy + sin(a) * abre).toInt(), OSSO[3])
                ponto((bx - cos(a) * 2.6f).toInt(), (hy + sin(a) * abre).toInt(), OSSO[3])
            }
            // As pintas, e os dois brotos que fazem de olho.
            for ((dx, dy) in listOf(-5 to -3, -2 to 3, -6 to 1)) ponto(hx.toInt() + dx, hy.toInt() + dy, casca[3])
            membro(hx - 1f, hy - 6f * gordo, hx - 2f, hy - 9.5f * gordo, 1.2f, 1.2f, casca)
            membro(hx + 3f, hy - 6f * gordo, hx + 4f, hy - 9f * gordo, 1.2f, 1.2f, casca)
            val olho = if (g == Gesto.CANSADO) casca[1] else Cor.rgb(0xF8E060)
            retangulo((hx - 3f).toInt(), (hy - 11f * gordo).toInt(), 2, 2, olho)
            retangulo((hx + 4f).toInt(), (hy - 10.5f * gordo).toInt(), 2, 2, olho)
        }
    }

    /** Um cogumelo de mau humor, cheio de mofo por dentro. */
    val BUFAMOFO: Bicho by lazy {
        val chapeu = rampa(0x3A1840, 0x6A2C64, 0x9C4C84, 0xD888B0)
        val pe = rampa(0x7C6A58, 0xB09C80, 0xDCCCA8, 0xF8F0D8)
        Bicho.feito(36, 32, 17) { g ->
            val (alto, largo) = when (g) {
                Gesto.ARMANDO -> 8.6f to 13f
                Gesto.GOLPE -> 5f to 14.4f
                Gesto.CANSADO -> 5.6f to 12f
                Gesto.ANDANDO -> 7.6f to 11.4f
                else -> 7f to 12f
            }
            val x = 17f + if (g == Gesto.GOLPE) 1.5f else 0f
            val base = 30f
            val topoDoPe = if (g == Gesto.CANSADO || g == Gesto.GOLPE) 19f else 17f
            val passo = if (g == Gesto.ANDANDO) 1.5f else 0f
            membro(x - 4f - passo, base - 1f, x - 2f - passo, base - 0.5f, 3f, 2.4f, pe, 0.35f)
            membro(x + 3f + passo, base - 1f, x + 5f + passo, base - 0.5f, 3f, 2.4f, pe, 0.35f)
            bola(x, (topoDoPe + base) / 2f, 6.4f, (base - topoDoPe) / 2f + 1.4f, pe)
            // O rosto, amassado embaixo do chapéu.
            val oy = topoDoPe.toInt() + 5
            if (g == Gesto.DORMINDO || g == Gesto.CANSADO) {
                linhaH(x.toInt() - 1, oy, 2, pe[0])
                linhaH(x.toInt() + 3, oy, 2, pe[0])
            } else {
                retangulo(x.toInt() - 1, oy - 1, 2, 2, Cor.rgb(0x2A1430))
                retangulo(x.toInt() + 3, oy - 1, 2, 2, Cor.rgb(0x2A1430))
                ponto(x.toInt() - 2, oy - 2, chapeu[0])
                ponto(x.toInt() + 5, oy - 2, chapeu[0])
            }
            if (g == Gesto.GOLPE) retangulo(x.toInt(), oy + 2, 3, 3, Cor.rgb(0x2A1430)) else linhaH(x.toInt(), oy + 3, 3, pe[0])
            // O chapéu, com a saia por baixo.
            elipseCheia(x.toInt(), topoDoPe.toInt() + 1, largo.toInt() - 1, 2, chapeu[0])
            esferaCortada(x, topoDoPe + 1f, largo, alto + 2f, chapeu)
            for ((dx, dy, lado) in listOf(Triple(-7, -5, 2), Triple(-1, -8, 3), Triple(5, -5, 2), Triple(-2, -3, 1), Triple(9, -2, 1), Triple(-10, -2, 1))) {
                retangulo(x.toInt() + dx, topoDoPe.toInt() + (dy * alto / 7f).toInt(), lado, if (lado > 2) 2 else lado, pe[3])
            }
        }
    }

    /** A metade de cima de uma bola, com a base reta em [base]. */
    private fun Pincel.esferaCortada(cx: Float, base: Float, rx: Float, ry: Float, cores: List<Int>, brilho: Float = 0f) {
        for (y in floor(base - ry).toInt()..floor(base).toInt()) for (x in floor(cx - rx).toInt()..floor(cx + rx).toInt() + 1) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - base) / ry
            val d = nx * nx + ny * ny
            if (d > 1f) continue
            val luz = -0.5f * nx - 0.6f * ny + 0.5f * sqrt(1f - d)
            ponto(x, y, tomDaRampa(cores, luz * 0.62f + 0.3f + brilho, x, y, pontilhado = false))
        }
    }

    private val PELO_DO_CERVO = rampa(0x221A20, 0x40303A, 0x664C52, 0x94746C)
    private val CERVO = Fera(
        PELO_DO_CERVO, corpo = 9.4f, altura = 5f, peito = 5.8f, perna = 13f, grossa = 2.4f, pescoco = 6f, ergue = 10f, cabeca = 3.8f,
        focinho = 4.2f, rabo = 3f, olho = 0xC078F8, casco = CHIFRE_PRETO,
    )

    /** O cervo que carrega o espinheiro inteiro na cabeça. */
    val CERVO_NEGRO: Bicho by lazy {
        Bicho.feito(58, 50, 24) { g ->
            fera(CERVO, g, 22f, 49f) { l, gesto ->
                val tomba = if (gesto == Gesto.ARMANDO || gesto == Gesto.GOLPE) 5f else 0f
                val hx = l.cabecaX
                val hy = l.cabecaY - 2.6f
                for ((lado, luz) in listOf(1f to 0.3f, -1f to 0.7f)) {
                    val r = CHIFRE_PRETO
                    val mx = hx + lado * 4f + tomba
                    val px = hx + lado * 8f + tomba * 1.8f
                    membro(hx + lado, hy, mx, hy - 6f + tomba * 0.4f, 2.2f, 1.8f, r, luz)
                    membro(mx, hy - 6f + tomba * 0.4f, px, hy - 13f + tomba, 1.8f, 1f, r, luz)
                    membro(mx, hy - 6f + tomba * 0.4f, mx - lado * 3f, hy - 11f + tomba * 0.6f, 1.4f, 0.9f, r, luz)
                    membro(mx + lado * 2f, hy - 9.4f + tomba * 0.7f, px + lado * 4f, hy - 9f + tomba, 1.4f, 0.9f, r, luz)
                    ponto(px.toInt(), (hy - 13f + tomba).toInt(), ROXO_VIVO)
                }
                placa(listOf(hx - 2f to hy + 1f, hx - 7f to hy - 1f, hx - 3f to hy + 3f), PELO_DO_CERVO, 0.7f)
                // O musgo e os espinhos no lombo.
                for (k in 0..3) placa(
                    listOf(l.corpoX - 8f + k * 4f to l.corpoY - 3.6f, l.corpoX - 7.4f + k * 4f to l.corpoY - 8f, l.corpoX - 5f + k * 4f to l.corpoY - 3.6f), CHIFRE_PRETO, 0.7f,
                )
            }
        }
    }

    /** A Tecelã de Sombras: seis olhos, oito agulhas, e o desenho roxo que ela copia em cada teia. */
    val TECELA: Bicho by lazy {
        val casca = rampa(0x0E0A16, 0x20162E, 0x382850, 0x5C4478)
        Bicho.feito(104, 64, 44) { g ->
            aranha(
                44f, 62f, 3.3f, g, casca, OSSO[2],
                marca = { mx, my ->
                    // A ampulheta partida, em fio roxo, e os riscos em volta dela.
                    val x = mx.toInt() - 1
                    val y = my.toInt()
                    for (k in 0..5) {
                        linhaH(x - 5 + k, y - 7 + k, 11 - 2 * k, if (k % 2 == 0) ROXO_VIVO else ROXO)
                        linhaH(x - k, y + 1 + k, 1 + 2 * k, if (k % 2 == 0) ROXO_VIVO else ROXO)
                    }
                    for (a in 0..6) {
                        val g0 = 2.2f + a * 0.52f
                        linha((mx + cos(g0) * 12f).toInt(), (my + sin(g0) * 10f).toInt(), (mx + cos(g0) * 14.6f).toInt(), (my + sin(g0) * 12f).toInt(), ROXO)
                    }
                },
                rosto = { rx, ry ->
                    val vivo = if (g == Gesto.CANSADO) Cor.rgb(0x802430) else VERMELHO
                    // As presas, cor de osso, e a boca entre elas.
                    val abre = if (g == Gesto.GOLPE) 4f else if (g == Gesto.ARMANDO) 2.4f else 0f
                    if (abre > 0f) bola(rx + 2f, ry + 6f, 4f, 3f, rampa(0x2A0814, 0x501020, 0x7C1C30))
                    chifre(rx + 5f, ry + 4f, rx + 11f + abre, ry + 6f, rx + 6f + abre * 1.2f, ry + 14f, 4f, OSSO)
                    chifre(rx - 2f, ry + 5f, rx + 1f - abre * 0.6f, ry + 9f, rx + 1f, ry + 15f, 4f, OSSO)
                    for ((dx, dy, r) in listOf(Triple(1, -4, 3), Triple(-6, -4, 3), Triple(6, -3, 2), Triple(-3, -8, 2), Triple(3, -8, 2), Triple(-10, -6, 2))) {
                        val x = rx.toInt() + dx
                        val y = ry.toInt() + dy
                        retangulo(x - 1, y - 1, r + 2, r + 2, casca[0])
                        retangulo(x, y, r, r, vivo)
                        ponto(x, y, Cor.rgb(0xFFC0B0))
                    }
                },
            )
        }
    }

    // ---- Estrada Real ----------------------------------------------------------------------------------------

    private val FERRUGEM = rampa(0x2A1614, 0x5C2C1C, 0x9C5028, 0xD08848)
    private val LATA = rampa(0x282C36, 0x505866, 0x8490A0, 0xC4CCD4)
    private val ACESO = Cor.rgb(0xFF9A38)

    /** Um elmo sem cabeça, que anda aos pulos e morde com a viseira. */
    val ELMO_SALTADOR: Bicho by lazy {
        Bicho.feito(30, 28, 14) { g ->
            val abre = when (g) {
                Gesto.GOLPE -> 5f
                Gesto.ARMANDO -> 1f
                Gesto.ANDANDO -> 2f
                else -> 0.6f
            }
            val y = if (g == Gesto.ARMANDO) 15f else if (g == Gesto.CANSADO) 16f else 13f
            // O penacho rasgado.
            membro(12f, y - 8f, 5f, y - 9f, 3.4f, 2f, rampa(0x4A1018, 0x84202A, 0xC03C38, 0xE87858))
            membro(5f, y - 9f, 2f, y - 5f, 2f, 1.2f, rampa(0x4A1018, 0x84202A, 0xC03C38, 0xE87858))
            // Lá dentro, só o escuro.
            retangulo(12, y.toInt() - 1, 12, 7 + abre.toInt(), Cor.rgb(0x0C080C))
            esferaCortada(14f, y + 2f, 9.6f, 11f, LATA)
            linhaV(15, y.toInt() - 8, 9, LATA[3])
            linhaH(5, y.toInt() + 2, 19, FERRUGEM[2])
            for ((mx, my) in listOf(8 to -4, 10 to -1, 18 to -5, 7 to 0)) ponto(mx, y.toInt() + my, FERRUGEM[2])
            // A queixada, com rebites que parecem dentes.
            placa(listOf(6f to y + 4f + abre, 24f to y + 4f + abre, 21f to y + 11f + abre * 0.7f, 9f to y + 11f + abre * 0.7f), LATA, 0.62f)
            for (k in 0..5) {
                ponto(9 + k * 3, y.toInt() + 3, OSSO[3])
                ponto(8 + k * 3, (y + 4f + abre).toInt(), OSSO[2])
            }
            if (g != Gesto.CANSADO) {
                ponto(16, y.toInt() + 3 + abre.toInt() / 2, ACESO)
                ponto(21, y.toInt() + 3 + abre.toInt() / 2, ACESO)
            }
        }
    }

    private val VAZIO = Aparencia(cabelo = CorDoCabelo.PRETO, pele = TomDePele.ESCURA, penteado = Penteado.ESPETADO)

    /** Os dois olhos de brasa no escuro do elmo, a [alto] pixels dos pés. */
    private fun Pincel.olhosNoElmo(pesX: Int, pesY: Int, g: Gesto, cor: Int = ACESO, alto: Int = 11) {
        if (g == Gesto.CANSADO || g == Gesto.DORMINDO) return
        ponto(pesX - 1, pesY - alto, cor)
        ponto(pesX + 3, pesY - alto, cor)
    }

    /** A armadura de cavaleiro que ninguém veste. */
    val ARMADURA_ERRANTE: Bicho by lazy {
        bichoComCorpoDeGente(
            VAZIO, Equipamento.completo(Conjunto.CAVALEIRO, Tier.T1, Arma.ESPADA_LONGA), tingir = banho(FERRUGEM, 0.62f),
        ) { x, y, g -> olhosNoElmo(x, y, g) }
    }

    /** Uma armadura de lata com uma besta que se arma sozinha. */
    val BESTEIRO_DE_LATA: Bicho by lazy {
        bichoComCorpoDeGente(
            VAZIO, Equipamento.completo(Conjunto.LUNAR, Tier.T1, Arma.BESTA_LEVE), angulos = listOf(60, 84, 92, 130), tingir = banho(LATA, 0.7f),
        ) { x, y, g ->
            olhosNoElmo(x, y, g)
            // Uma chapa de panela remendada no peito.
            ponto(x - 2, y - 4, FERRUGEM[2])
            ponto(x + 1, y - 3, FERRUGEM[3])
        }
    }

    private val COURO_DE_CARVAO = rampa(0x100A0E, 0x2A181C, 0x4A2A2C, 0x764440)
    private val CAO = Fera(COURO_DE_CARVAO, corpo = 9f, altura = 4.8f, peito = 5.8f, perna = 7.6f, grossa = 2.8f, focinho = 4.6f, cabeca = 4.2f, rabo = 8f, olho = 0xFFB040)

    /** Um cão demônio: couro de carvão rachado, com o fogo aparecendo por dentro. */
    val CAO_INFERNAL: Bicho by lazy {
        Bicho.feito(54, 34, 23, contorno = Cor.rgb(0x180808)) { g ->
            fera(CAO, g, 22f, 33f) { l, gesto ->
                val aceso = gesto != Gesto.CANSADO
                orelhas(l, COURO_DE_CARVAO, deitadas = true)
                chifre(l.cabecaX - 0.5f, l.cabecaY - 3f, l.cabecaX - 1f, l.cabecaY - 8f, l.cabecaX - 6f, l.cabecaY - 9f, 3f, CHIFRE_PRETO)
                chifre(l.cabecaX + 2f, l.cabecaY - 3f, l.cabecaX + 3f, l.cabecaY - 7f, l.cabecaX - 0.5f, l.cabecaY - 9.5f, 2.6f, CHIFRE_PRETO)
                // As rachaduras em brasa e a crina de fogo.
                for ((k, r) in listOf(-7f to -1f, -4f to 1f, -1f to -2f, 2f to 1f, 5f to -1f, 7f to 2f).withIndex()) {
                    val px = (l.corpoX + r.first).toInt()
                    val py = (l.corpoY + r.second).toInt()
                    ponto(px, py, BRASAS[if (aceso) 2 else 0])
                    ponto(px + 1, py + if (k % 2 == 0) 1 else -1, BRASAS[if (aceso) 3 else 1])
                }
                if (aceso) for (k in 0..4) {
                    labaredinha((l.corpoX + 7f - k * 3.2f).toInt(), (l.corpoY - 4f + k * 0.3f).toInt(), if (gesto == Gesto.ARMANDO || gesto == Gesto.GOLPE) 6 - k % 2 else 4 - k % 2, tomba = -2)
                }
                if (gesto == Gesto.GOLPE) for (k in 0..2) ponto((l.cabecaX + 7f + k).toInt(), (l.cabecaY + 2f).toInt(), BRASAS[3])
            }
        }
    }

    private val PEDRA_VIVA = rampa(0x22202C, 0x42404E, 0x6C6A78, 0xA2A0A8)
    private val PELE_DE_PEDRA = rampa(0x1A1622, 0x342E40, 0x544C60, 0x7C7484)

    /** A gárgula fingindo que é de pedra: agachada num bloco, de asas fechadas como um manto e sem olhos. */
    private fun Pincel.estatua(x: Float, chao: Float) {
        val bloco = rampa(0x3A3844, 0x5A5864, 0x84828C, 0xB4B2B8)
        placa(listOf(x - 11f to chao - 9f, x + 11f to chao - 9f, x + 11f to chao, x - 11f to chao), bloco, 0.72f)
        placa(listOf(x - 12.5f to chao - 11f, x + 12.5f to chao - 11f, x + 12.5f to chao - 8f, x - 12.5f to chao - 8f), bloco, 0.95f)
        linhaH((x - 8f).toInt(), (chao - 4f).toInt(), 6, bloco[0])
        ponto((x + 5f).toInt(), (chao - 6f).toInt(), bloco[0])
        ponto((x + 6f).toInt(), (chao - 5f).toInt(), bloco[0])
        val y = chao - 11f
        // As asas, fechadas nas costas, com os dedos marcados.
        placa(listOf(x - 3f to y - 19f, x - 10f to y - 13f, x - 11f to y - 2f, x - 6f to y + 1f, x - 1f to y - 8f), PEDRA_VIVA, 0.55f)
        linha((x - 4f).toInt(), (y - 17f).toInt(), (x - 9f).toInt(), (y - 3f).toInt(), PEDRA_VIVA[0])
        linha((x - 3f).toInt(), (y - 15f).toInt(), (x - 6f).toInt(), (y - 1f).toInt(), PEDRA_VIVA[0])
        // O corpo sentado, com as mãos nos joelhos.
        bola(x, y - 7f, 5.6f, 7f, PEDRA_VIVA)
        membro(x + 1f, y - 3f, x + 6f, y - 5f, 4.4f, 3.4f, PEDRA_VIVA, 0.6f)
        membro(x + 6f, y - 5f, x + 6f, y - 0.8f, 3f, 2.4f, PEDRA_VIVA, 0.5f)
        membro(x + 6f, y - 0.6f, x + 9f, y - 0.6f, 2f, 1.6f, PEDRA_VIVA, 0.7f)
        membro(x + 3f, y - 11f, x + 6f, y - 6f, 2.6f, 2f, PEDRA_VIVA, 0.75f)
        val hx = x + 4f
        val hy = y - 16f
        chifre(hx - 2f, hy - 2.6f, hx - 7f, hy - 4f, hx - 8f, hy - 9f, 3.2f, PEDRA_VIVA)
        chifre(hx + 1.6f, hy - 3f, hx + 0.6f, hy - 7f, hx - 2.4f, hy - 10f, 3f, PEDRA_VIVA)
        bola(hx, hy, 4.6f, 4.2f, PEDRA_VIVA, 0.05f)
        membro(hx + 2.6f, hy + 1f, hx + 6f, hy + 1.6f, 4f, 2.4f, PEDRA_VIVA, 0.62f)
        linhaH(hx.toInt() + 1, hy.toInt() - 1, 2, PEDRA_VIVA[0])
        // Um pouco de musgo: ela está ali faz tempo.
        for ((mx, my) in listOf(-9f to -10f, -8f to -10.6f, 9f to -10.6f, -3f to -20f, 1f to -11f)) ponto((x + mx).toInt(), (chao + my).toInt(), VERDE_DA_MATA[2])
    }

    /** A gárgula do muro: demônio com cara de enfeite. */
    val GARGULA: Bicho by lazy {
        Bicho.feito(56, 46, 26, contorno = Cor.rgb(0x100C16)) { g ->
            if (g == Gesto.DORMINDO) {
                estatua(26f, 44f)
                return@feito
            }
            val bate = when (g) {
                Gesto.ANDANDO -> 0f
                Gesto.ARMANDO -> 1.2f
                Gesto.GOLPE -> 0.7f
                Gesto.CANSADO -> -0.15f
                else -> 0.9f
            }
            val x = 26f + if (g == Gesto.GOLPE) 2f else 0f
            val y = 30f + if (g == Gesto.ANDANDO) -1.4f else if (g == Gesto.CANSADO) 4f else 0f
            asa(x + 2f, y - 6f, 1f, bate, 15f, PELE_DE_PEDRA.map { Cor.misturar(it, Paleta.PRETO, 0.3f) }, PEDRA_VIVA[1])
            asa(x - 3f, y - 6f, -1f, bate, 21f, PELE_DE_PEDRA, PEDRA_VIVA[2])
            membro(x - 4f, y + 5f, x - 11f, y + 8f, 2.4f, 1.6f, PEDRA_VIVA)
            membro(x - 11f, y + 8f, x - 14f, y + 4f, 1.6f, 1f, PEDRA_VIVA)
            // As garras, encolhidas; no mergulho, para a frente.
            val garra = if (g == Gesto.GOLPE) 6f else 0f
            for ((dx, luz) in listOf(3f to 0.3f, -1f to 0.6f)) {
                membro(x + dx, y + 4f, x + dx + 1f + garra * 0.6f, y + 9f, 4f, 2.6f, PEDRA_VIVA, luz)
                membro(x + dx + 1f + garra * 0.6f, y + 9f, x + dx + 4f + garra, y + 12f - garra * 0.4f, 2.4f, 1.4f, PEDRA_VIVA, luz)
                for (k in 0..1) ponto((x + dx + 5f + garra).toInt() + k, (y + 11f - garra * 0.4f).toInt() + k, OSSO[2])
            }
            bola(x, y, 6f, 6.6f, PEDRA_VIVA)
            membro(x + 4f, y - 3f, x + 8f + garra * 0.7f, y + 2f - garra * 0.3f, 2.6f, 1.8f, PEDRA_VIVA, 0.6f)
            val hx = x + 5f
            val hy = y - 9f + if (g == Gesto.CANSADO) 3f else 0f
            chifre(hx - 2f, hy - 2.6f, hx - 7f, hy - 4f, hx - 8f, hy - 10f, 3.2f, CHIFRE_PRETO)
            chifre(hx + 1.6f, hy - 3f, hx + 0.6f, hy - 8f, hx - 2.4f, hy - 11f, 3f, CHIFRE_PRETO)
            bola(hx, hy, 4.6f, 4.2f, PEDRA_VIVA, 0.05f)
            // O focinho de morcego e os dentes de baixo.
            membro(hx + 2.6f, hy + 1f, hx + 6f, hy + 1.6f, 4f, 2.4f, PEDRA_VIVA, 0.62f)
            if (g == Gesto.GOLPE || g == Gesto.ARMANDO) retangulo(hx.toInt() + 3, hy.toInt() + 3, 4, 2, Cor.rgb(0x5A1018))
            ponto(hx.toInt() + 3, hy.toInt() + 2, OSSO[3])
            ponto(hx.toInt() + 6, hy.toInt() + 2, OSSO[3])
            if (g == Gesto.CANSADO) linhaH(hx.toInt() + 1, hy.toInt() - 1, 2, PEDRA_VIVA[0]) else {
                ponto(hx.toInt() + 1, hy.toInt() - 1, VERMELHO)
                ponto(hx.toInt() + 2, hy.toInt() - 1, Cor.rgb(0xFF9080))
            }
        }
    }

    /** O cavaleiro que voltou da guerra sem ter voltado. Os chifres são dele; o elmo é que foi furado. */
    val CAVALEIRO_SOMBRIO: Bicho by lazy {
        val sombra = banho(rampa(0x0C0810, 0x241A2C, 0x40304C, 0x6C5478), 0.6f)
        bichoComCorpoDeGente(
            VAZIO, Equipamento.completo(Conjunto.OBSIDIANA, Tier.T1, Arma.ALABARDA), angulos = listOf(6, -48, 100, 138), tingir = sombra, contorno = Cor.rgb(0x0C0810),
        ) { x, y, g ->
            chifre(x - 5f, y - 17f, x - 10f, y - 19f, x - 9f, y - 25f, 3f, CHIFRE_PRETO)
            chifre(x + 6f, y - 17f, x + 11f, y - 19f, x + 10f, y - 25f, 3f, CHIFRE_PRETO)
            olhosNoElmo(x, y, g, VERMELHO)
            // O escudo de torre, na mão de trás.
            val sobe = if (g == Gesto.ARMANDO) 2 else 0
            placa(listOf(x - 13f to y - 13f - sobe, x - 5f to y - 14f - sobe, x - 5f to y - 2f - sobe, x - 9f to y + 0.5f - sobe, x - 13f to y - 3f - sobe), rampa(0x140E1C, 0x2A2038, 0x463656, 0x6A5680), 0.8f)
            // Três riscos de garra, em sangue seco: é o brasão de quem ele serve agora.
            for (k in 0..2) linha(x - 12 + k * 2, y - 11 - sobe + k, x - 10 + k * 2, y - 5 - sobe + k, Cor.rgb(0xA02434))
        }
    }

    /** O Barão de Ferrugem: uma armadura feita com um pedaço de cada um que não voltou, e uma coroa de garfos. */
    val BARAO: Bicho by lazy {
        val azul = rampa(0x1C2C48, 0x34507C, 0x5C80AC, 0x9CBCD8)
        val latao = rampa(0x4A2C10, 0x80541C, 0xB88834, 0xE4C068)
        val pano = rampa(0x2A0C14, 0x501620, 0x7C2430, 0xA84040)
        Bicho.feito(104, 74, 44) { g ->
            val desce = when (g) {
                Gesto.ARMANDO -> 2f
                Gesto.CANSADO -> 5f
                Gesto.ANDANDO -> -1f
                else -> 0f
            }
            val x = 44f + if (g == Gesto.ARMANDO) -3f else if (g == Gesto.GOLPE) 4f else 0f
            val y = 42f + desce
            // A capa em tiras.
            placa(listOf(x - 9f to y - 14f, x + 5f to y - 14f, x + 6f to 66f, x + 2f to 62f, x - 3f to 69f, x - 8f to 63f, x - 13f to 70f, x - 17f to 61f), pano, 0.7f, 0.018f)
            // Uma perna de cada dono.
            val passo = if (g == Gesto.ANDANDO) 3f else 0f
            for ((k, cores) in listOf(azul, FERRUGEM).withIndex()) {
                val dx = if (k == 0) 7f + passo * 0.6f else -5f - passo
                val luz = if (k == 0) 0.42f else 0.6f
                membro(x + dx * 0.8f, y + 8f, x + dx, 61f, 8f, 6.4f, cores, luz)
                bola(x + dx + 0.5f, y + 14f, 4f, 3.4f, if (k == 0) latao else LATA)
                membro(x + dx, 61f, x + dx + 0.5f, 69f, 6.4f, 7f, cores, luz)
                placa(listOf(x + dx - 4f to 68f, x + dx + 7f to 69f, x + dx + 8f to 72f, x + dx - 4f to 72f), cores, 0.7f)
            }
            // O braço de longe, de latão, com o punho fechado.
            membro(x + 11f, y - 8f, x + 16f, y + 2f, 6.4f, 5.4f, latao, 0.4f)
            bola(x + 16.5f, y + 4f, 3.8f, 3.6f, latao, -0.1f)
            // O peito: um tonel de chapas rebitadas.
            bola(x, y, 13f, 12.4f, FERRUGEM)
            placa(listOf(x - 6f to y - 11f, x + 5f to y - 11f, x + 6f to y - 1f, x to y + 4f, x - 6f to y), LATA, 0.85f)
            for (k in 0..3) {
                ponto((x - 5f + k * 3.2f).toInt(), (y - 9f).toInt(), LATA[0])
                ponto((x - 10f + k * 6.4f).toInt(), (y + 7f - abs(k - 1.5f)).toInt(), latao[3])
            }
            linhaH((x - 11f).toInt(), (y + 4f).toInt(), 23, FERRUGEM[0])
            linhaH((x - 11f).toInt(), (y + 5f).toInt(), 23, latao[1])
            // As ombreiras: uma de rei, uma de porteiro.
            bola(x + 11f, y - 9f, 6f, 5.4f, latao, -0.05f)
            // A cabeça: a viseira levantada, e ninguém lá dentro.
            val hx = x + 3f + if (g == Gesto.GOLPE) 2f else 0f
            val hy = y - 19f + if (g == Gesto.CANSADO) 3f else 0f
            bola(hx, hy, 8f, 8.4f, LATA)
            retangulo(hx.toInt() - 2, hy.toInt() - 2, 10, 7, Cor.rgb(0x0A060A))
            placa(listOf(hx - 4f to hy - 7f, hx + 8f to hy - 8f, hx + 10f to hy - 3.4f, hx - 2f to hy - 2.4f), LATA, 0.95f)
            for (k in 0..2) linhaV(hx.toInt() + k * 3, hy.toInt() - 7, 3, LATA[0])
            if (g != Gesto.CANSADO) {
                retangulo(hx.toInt(), hy.toInt(), 2, 2, ACESO)
                retangulo(hx.toInt() + 5, hy.toInt(), 2, 2, ACESO)
            } else {
                ponto(hx.toInt() + 1, hy.toInt() + 1, FERRUGEM[2])
                ponto(hx.toInt() + 6, hy.toInt() + 1, FERRUGEM[2])
            }
            placa(listOf(hx - 5f to hy + 4f, hx + 8f to hy + 4f, hx + 6f to hy + 9f, hx - 3f to hy + 9f), FERRUGEM, 0.7f)
            // A coroa: três garfos amarrados num aro, cada um torto para um lado.
            for (k in 0..2) {
                val gx = hx.toInt() - 7 + k * 7
                val torto = k - 1
                val alto = if (k == 1) 2 else 0
                linha(gx, hy.toInt() - 7, gx + torto, hy.toInt() - 11 - alto, LATA[2])
                linhaH(gx + torto - 2, hy.toInt() - 12 - alto, 5, LATA[2])
                for (d in listOf(-2, 0, 2)) linhaV(gx + torto + d, hy.toInt() - 16 - alto, 4, if (d < 0) LATA[3] else LATA[2])
            }
            linhaH((hx - 8f).toInt(), (hy - 7f).toInt(), 17, latao[2])
            linhaH((hx - 8f).toInt(), (hy - 6f).toInt(), 17, latao[1])
            // A espada, larga como uma porta, no braço de perto.
            val (mx, my, giro) = when (g) {
                Gesto.ARMANDO -> Triple(x - 14f, y - 14f, -0.55f)
                Gesto.GOLPE -> Triple(x + 15f, y + 4f, 1.75f)
                Gesto.CANSADO -> Triple(x + 2f, y + 12f, 2.3f)
                else -> Triple(x - 14f, y + 6f, -2.25f)
            }
            val ux = sin(giro)
            val uy = -cos(giro)
            fun na(ao: Float, lado: Float) = mx + ux * ao - uy * lado to my + uy * ao + ux * lado
            placa(listOf(na(4f, -3.6f), na(24f, -3f), na(29f, 0f), na(24f, 3f), na(4f, 3.6f)), LATA, 0.95f, 0.02f)
            linha(na(5f, 0f).first.toInt(), na(5f, 0f).second.toInt(), na(25f, 0f).first.toInt(), na(25f, 0f).second.toInt(), LATA[1])
            for (k in 0..4) na(8f + k * 4f, if (k % 2 == 0) 1.6f else -1.8f).let { ponto(it.first.toInt(), it.second.toInt(), FERRUGEM[2]) }
            membro(na(3f, -6f).first, na(3f, -6f).second, na(3f, 6f).first, na(3f, 6f).second, 2.4f, 2.4f, latao)
            membro(na(-5f, 0f).first, na(-5f, 0f).second, na(3f, 0f).first, na(3f, 0f).second, 2f, 2f, FERRUGEM)
            membro(x - 11f, y - 8f, mx, my, 7f, 5.4f, azul, 0.62f)
            bola(mx, my, 3.8f, 3.6f, LATA)
            bola(x - 11f, y - 10f, 7f, 6.4f, FERRUGEM, 0.08f)
            for (k in 0..2) ponto((x - 14f + k * 3f).toInt(), (y - 13f + k).toInt(), latao[3])
        }
    }

    // ---- Lagos de Névoa ----------------------------------------------------------------------------------------

    private val LODO = rampa(0x16363C, 0x286464, 0x4C9C8C, 0x94DCC0)
    private val PELE_AFOGADA = rampa(0x1E3440, 0x3C6068, 0x6C988E, 0xA8CCB4)
    private val ALGA = rampa(0x16301C, 0x2C5428, 0x4C7C34, 0x84AC4C)

    /** Água que aprendeu a morder. Dentro dela, o que sobrou do almoço. */
    val GOSMA: Bicho by lazy {
        Bicho.feito(34, 28, 16, contorno = Cor.rgb(0x10282C)) { g ->
            val (rx, ry) = when (g) {
                Gesto.ARMANDO -> 13f to 7f
                Gesto.GOLPE -> 9f to 17f
                Gesto.CANSADO -> 14f to 6f
                Gesto.ANDANDO -> 10.4f to 13f
                else -> 11.6f to 10.6f
            }
            val x = 16f + if (g == Gesto.GOLPE) 2f else 0f
            esferaCortada(x, 26f, rx, ry, LODO)
            elipseCheia(x.toInt(), 25, (rx - 1f).toInt(), 1, LODO[1])
            val meio = 26f - ry * 0.45f
            // A espinha de peixe lá dentro, e as bolhas.
            linhaH(x.toInt() - 6, meio.toInt() + 1, 7, LODO[3])
            for (k in 0..2) linhaV(x.toInt() - 5 + k * 2, meio.toInt(), 3, LODO[3])
            ponto((x - rx * 0.5f).toInt(), (26f - ry * 0.75f).toInt(), Paleta.BRANCO)
            ponto((x - rx * 0.5f).toInt() + 1, (26f - ry * 0.75f).toInt(), Paleta.BRANCO)
            ponto((x - rx * 0.6f).toInt(), (26f - ry * 0.6f).toInt(), LODO[3])
            val ox = (x + rx * 0.25f).toInt()
            val oy = (26f - ry * 0.62f).toInt()
            if (g == Gesto.CANSADO) {
                linhaH(ox - 1, oy, 2, LODO[0])
                linhaH(ox + 4, oy, 2, LODO[0])
            } else {
                retangulo(ox - 1, oy - 1, 2, 3, LODO[0])
                retangulo(ox + 4, oy - 1, 2, 3, LODO[0])
                ponto(ox - 1, oy - 1, Paleta.BRANCO)
                ponto(ox + 4, oy - 1, Paleta.BRANCO)
            }
            if (g == Gesto.GOLPE) elipseCheia(ox + 2, oy + 5, 2, 2, LODO[0]) else linhaH(ox + 1, oy + 3, 3, LODO[0])
            if (g == Gesto.ANDANDO || g == Gesto.GOLPE) for (k in 0..2) ponto((x - rx - 1f).toInt() + k * 9, 25, LODO[2])
        }
    }

    /** Um cágado velho, com o brejo crescendo no casco. Rola em cima de quem estiver na frente. */
    val CAGADO_MORDEDOR: Bicho by lazy {
        val casco = rampa(0x26301C, 0x46582C, 0x6E8440, 0xA4B468)
        val couro = rampa(0x2C3628, 0x4C5C3C, 0x788A58, 0xAEBC84)
        fun Pincel.placas(cx: Float, cy: Float, r: Float, giro: Float) {
            for (k in 0..5) {
                val a = giro + k * PI.toFloat() / 3f
                linha(cx.toInt(), cy.toInt(), (cx + cos(a) * r).toInt(), (cy + sin(a) * r * 0.86f).toInt(), casco[0])
                val b = a + PI.toFloat() / 6f
                ponto((cx + cos(b) * r * 0.6f).toInt(), (cy + sin(b) * r * 0.5f).toInt(), casco[3])
            }
        }
        Bicho.feito(48, 34, 22) { g ->
            when (g) {
                // Recolhido e rolando: só o casco.
                Gesto.GOLPE -> {
                    bola(22f, 19f, 13.4f, 12.4f, casco)
                    placas(22f, 19f, 12f, 0.4f)
                    for (k in 0..7) {
                        val a = k * PI.toFloat() / 4f + 0.2f
                        chifre(22f + cos(a) * 12f, 19f + sin(a) * 11f, 22f + cos(a + 0.12f) * 14f, 19f + sin(a + 0.12f) * 13f, 22f + cos(a + 0.3f) * 16f, 19f + sin(a + 0.3f) * 14f, 3.4f, OSSO)
                    }
                }
                // De barriga para cima, com as patas no ar.
                Gesto.CANSADO -> {
                    for (dx in listOf(-9f, -4f, 5f, 10f)) membro(22f + dx, 20f, 22f + dx * 1.25f, 13f, 4f, 3f, couro, 0.6f)
                    membro(34f, 24f, 40f, 27f, 5f, 4f, couro)
                    ponto(40, 26, casco[0])
                    ponto(41, 25, casco[0])
                    for (y in 20..31) {
                        val meia = (15f * sqrt(1f - ((y - 20f) / 12f) * ((y - 20f) / 12f))).toInt()
                        for (x in 22 - meia..22 + meia) ponto(x, y, tomDaRampa(casco, 0.7f - 0.05f * (y - 20) - 0.01f * (x - 10), x, y, pontilhado = false))
                    }
                    elipseCheia(22, 21, 13, 3, Cor.rgb(0xD8CC98))
                    for (k in -2..2) linhaV(22 + k * 5, 19, 5, Cor.rgb(0xA89860))
                }
                else -> {
                    val dentro = g == Gesto.ARMANDO
                    val passo = if (g == Gesto.ANDANDO) 2f else 0f
                    for ((k, dx) in listOf(11f, -7f, 7f, -11f).withIndex()) {
                        if (dentro) break
                        val anda = if (k % 2 == 0) passo else -passo
                        membro(22f + dx, 25f, 22f + dx * 1.12f + anda, 31f, 5f, 4.4f, couro, if (k < 2) 0.34f else 0.6f)
                        for (d in 0..1) ponto((23f + dx * 1.12f + anda).toInt() + d * 2, 32, OSSO[2])
                    }
                    val hx = if (dentro) 34f else 40f
                    val hy = if (dentro) 25f else 20f - if (g == Gesto.ANDANDO) 1f else 0f
                    if (!dentro) {
                        membro(10f, 27f, 4f, 30f, 3.4f, 1.4f, couro, 0.45f)
                        membro(32f, 24f, hx, hy, 6.4f, 6f, couro)
                    }
                    bola(hx, hy, 5f, 4.4f, couro, 0.05f)
                    // O bico de tesoura.
                    placa(listOf(hx + 3f to hy - 2.4f, hx + 8.4f to hy + 1.6f, hx + 3f to hy + 2f), OSSO, 0.7f)
                    placa(listOf(hx + 2.4f to hy + 2.4f, hx + 7f to hy + 3f, hx + 2.4f to hy + 4.4f), OSSO, 0.45f)
                    ponto(hx.toInt() + 1, hy.toInt() - 2, Cor.rgb(0xF8D048))
                    ponto(hx.toInt() + 2, hy.toInt() - 2, casco[0])
                    linhaH(hx.toInt(), hy.toInt() - 3, 4, couro[0])
                    esferaCortada(21f, 28f, 16f, 18f - if (dentro) 1f else 0f, casco)
                    linhaH(6, 28, 31, casco[0])
                    linhaH(7, 27, 29, casco[2])
                    for ((sx, sy) in listOf(12f to 18f, 20f to 12f, 28f to 16f)) chifre(sx, sy, sx - 0.6f, sy - 3f, sx - 2f, sy - 6f, 4f, OSSO)
                    for ((cx, cy) in listOf(13 to 22, 21 to 18, 29 to 22)) {
                        moldura(cx - 3, cy - 2, 7, 5, casco[1])
                        ponto(cx - 1, cy - 1, casco[3])
                    }
                    // A vitória-régia e o junco que nasceram nele.
                    elipseCheia(17, 11, 4, 1, ALGA[3])
                    ponto(18, 9, Cor.rgb(0xF0A8C8))
                    ponto(17, 9, Cor.rgb(0xF8D8E8))
                    linhaV(25, 6, 7, ALGA[2])
                }
            }
        }
    }

    /** A enguia que esqueceu onde acaba o lago: nada na névoa, com a cabeça fora dela. */
    val ENGUIA: Bicho by lazy {
        val pele = rampa(0x14202E, 0x26405A, 0x44708C, 0x84B4C0)
        val barriga = rampa(0x5C7C80, 0x8CB0A8, 0xBCD8C4, 0xE8F4DC)
        val barbatana = rampa(0x2C6878, 0x48A0A4, 0x84D4C4, 0xCCF4E0)
        Bicho.feito(66, 42, 26, contorno = Cor.rgb(0x0C141C)) { g ->
            // O corpo passa por estes pontos, do rabo à nuca.
            val v = if (g == Gesto.ANDANDO) 2.4f else 0f
            val pontos = when (g) {
                Gesto.ARMANDO -> listOf(5f to 33f, 13f to 37f, 23f to 35f, 27f to 27f, 21f to 18f, 24f to 10f)
                Gesto.GOLPE -> listOf(3f to 29f, 12f to 35f, 22f to 33f, 29f to 25f, 36f to 18f, 45f to 17f)
                Gesto.CANSADO -> listOf(4f to 36f, 13f to 37f, 22f to 35f, 28f to 31f, 33f to 30f, 39f to 33f)
                else -> listOf(4f to 31f - v, 12f to 36f + v * 0.4f, 23f to 35f - v * 0.6f, 31f to 28f, 28f + v * 0.5f to 18f, 32f + v * 0.5f to 10f - v * 0.4f)
            }
            val n = 48
            val meio = (0..n).map { curva(pontos, it / n.toFloat()) }
            fun raio(k: Int) = 1f + 3.4f * sin((k / n.toFloat()).coerceIn(0f, 1f) * 2.1f)
            // A barbatana comprida, do lado de fora da curva.
            for (k in 3..n - 3) {
                val (x, y) = meio[k]
                val (ax, ay) = meio[k - 2]
                val (bx, by) = meio[k + 2]
                val d = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay)).coerceAtLeast(0.01f)
                val nx = (by - ay) / d
                val ny = -(bx - ax) / d
                val alto = raio(k) + 2.4f + (k % 4) * 0.5f
                membro(x + nx * raio(k), y + ny * raio(k), x + nx * alto, y + ny * alto, 1.4f, 0.9f, barbatana, if (k % 4 < 2) 0.75f else 0.4f)
            }
            for (k in 0..n) {
                val (x, y) = meio[k]
                val r = raio(k)
                bola(x, y, r + 0.3f, r + 0.1f, pele)
            }
            // A barriga clara, do outro lado.
            for (k in 8..n) {
                val (x, y) = meio[k]
                val (ax, ay) = meio[k - 2]
                val d = sqrt((x - ax) * (x - ax) + (y - ay) * (y - ay)).coerceAtLeast(0.01f)
                ponto((x - (y - ay) / d * raio(k) * 0.62f).toInt(), (y + (x - ax) / d * raio(k) * 0.62f).toInt(), barriga[if (k % 3 == 0) 1 else 2])
                if (k % 7 == 3) ponto((x + (y - ay) / d * 1.2f).toInt(), (y - (x - ax) / d * 1.2f).toInt(), barbatana[3])
            }
            // A cabeça.
            val (nx, ny) = meio[n]
            val cheia = if (g == Gesto.ARMANDO) 1.8f else 0f
            val cx = nx + 3f
            val cy = ny + 0.5f
            placa(listOf(cx - 2f to cy - 3f, cx - 9f to cy - 7f, cx - 6f to cy - 2f, cx - 9f to cy + 1f, cx - 2f to cy + 2f), barbatana, 0.8f)
            bola(cx, cy, 5.4f + cheia, 4.8f + cheia, pele, 0.08f)
            if (g == Gesto.GOLPE) {
                membro(cx + 3f, cy - 2.4f, cx + 11f, cy - 5f, 4f, 2f, pele, 0.7f)
                membro(cx + 3f, cy + 2.6f, cx + 10f, cy + 5f, 3.4f, 2f, barriga, 0.5f)
                placa(listOf(cx + 3f to cy - 1f, cx + 9f to cy - 3f, cx + 8f to cy + 3.4f, cx + 3f to cy + 2f), rampa(0x3A0C1C, 0x7A2038, 0xB04058), 0.6f)
                for (k in 0..2) {
                    ponto(cx.toInt() + 5 + k * 2, cy.toInt() - 2 - k / 2, OSSO[3])
                    ponto(cx.toInt() + 5 + k * 2, cy.toInt() + 2 + k / 2, OSSO[3])
                }
            } else {
                membro(cx + 3f, cy + 0.4f, cx + 8f, cy + 1.2f, 5.4f, 3.4f, pele, 0.6f)
                linhaH(cx.toInt() + 3, cy.toInt() + 2, 6, pele[0])
                linhaH(cx.toInt() + 2, cy.toInt() + 3, 6, barriga[2])
                ponto(cx.toInt() + 5, cy.toInt() + 3, OSSO[3])
                ponto(cx.toInt() + 8, cy.toInt() + 3, OSSO[3])
            }
            if (g == Gesto.CANSADO) linhaH(cx.toInt(), cy.toInt() - 1, 3, pele[0]) else {
                retangulo(cx.toInt(), cy.toInt() - 3, 3, 3, pele[0])
                retangulo(cx.toInt() + 1, cy.toInt() - 3, 2, 2, Cor.rgb(0xF0FC90))
            }
            // Os bigodes.
            membro(cx + 6f, cy + 4f, cx + 5f, cy + 9f, 0.9f, 0.9f, barbatana)
            membro(cx + 9f, cy + 3f, cx + 11f, cy + 7f, 0.9f, 0.9f, barbatana)
        }
    }

    /** O ponto [t] (de 0 a 1) da curva macia que passa por todos os [pontos]. */
    private fun curva(pontos: List<Pair<Float, Float>>, t: Float): Pair<Float, Float> {
        val trechos = pontos.size - 1
        val i = (t * trechos).toInt().coerceIn(0, trechos - 1)
        val u = t * trechos - i
        fun p(k: Int) = pontos[k.coerceIn(0, trechos)]
        fun eixo(a: Float, b: Float, c: Float, d: Float) =
            0.5f * (2 * b + (c - a) * u + (2 * a - 5 * b + 4 * c - d) * u * u + (3 * b - a - 3 * c + d) * u * u * u)
        return eixo(p(i - 1).first, p(i).first, p(i + 1).first, p(i + 2).first) to eixo(p(i - 1).second, p(i).second, p(i + 1).second, p(i + 2).second)
    }

    /** O fogo-fátuo do brejo: uma chama fria em volta da caveira de quem a seguiu primeiro. */
    val FATUO: Bicho by lazy {
        val chama = rampa(0x245440, 0x489474, 0x90DCA8, 0xE0FCE0)
        Bicho.feito(36, 42, 17, contorno = Cor.rgb(0x16342C)) { g ->
            val (alto, meia) = when (g) {
                Gesto.ARMANDO -> 35f to 12f
                Gesto.GOLPE -> 26f to 14f
                Gesto.CANSADO -> 17f to 8f
                Gesto.ANDANDO -> 30f to 9.6f
                else -> 31f to 10f
            }
            val base = 38f
            val lado = if (g == Gesto.ANDANDO) -1f else 1f
            fun lingua(cx: Float, alto: Float, meia: Float, tomba: Float, apaga: Float) {
                for (y in (base - alto).toInt()..base.toInt()) {
                    val k = (base - y) / alto
                    // Gorda perto da base, que é redonda, e em ponta no alto.
                    val largo = meia * if (k < 0.26f) sqrt((1f - ((0.26f - k) / 0.26f).let { it * it }).coerceAtLeast(0f)) else cos((k - 0.26f) / 0.74f * PI.toFloat() / 2f)
                    val meio = cx + (tomba * k * k + sin(k * 6f) * 1.6f * k) * lado
                    for (x in (meio - largo).roundToInt()..(meio + largo).roundToInt()) {
                        val d = abs(x - meio) / (largo + 0.8f)
                        ponto(x, y, tomDaRampa(chama, 1.02f - d * 0.8f - k * 0.34f - apaga, x, y, pontilhado = false))
                    }
                }
            }
            lingua(17f - meia * 0.62f, alto * 0.62f, meia * 0.5f, -4f, 0.34f)
            lingua(17f + meia * 0.62f, alto * 0.72f, meia * 0.5f, 4f, 0.34f)
            lingua(17f, alto, meia * 0.86f, 2.4f, 0f)
            val sy = if (g == Gesto.CANSADO) 30 else 26
            val sx = 18
            // A caveira.
            bola(sx.toFloat(), sy.toFloat(), 5f, 4.6f, OSSO, 0.1f)
            retangulo(sx - 2, sy + 3, 6, 3, OSSO[2])
            for (d in 0..2) ponto(sx - 1 + d * 2, sy + 5, OSSO[0])
            retangulo(sx - 2, sy - 1, 2, 3, chama[0])
            retangulo(sx + 2, sy - 1, 2, 3, chama[0])
            ponto(sx + 1, sy + 2, chama[0])
            if (g != Gesto.CANSADO) {
                ponto(sx - 1, sy, chama[3])
                ponto(sx + 3, sy, chama[3])
            }
            if (g == Gesto.GOLPE || g == Gesto.ARMANDO) retangulo(sx - 1, sy + 5, 5, 2, chama[0])
            // As fagulhas que se soltam.
            for ((dx, dy) in listOf(-9 to 12, 10 to 18, -7 to 24)) ponto(17 + dx, (base - alto).toInt() + dy - if (g == Gesto.ANDANDO) 2 else 0, chama[2])
        }
    }

    /** O pescador que foi buscar a rede no fundo e voltou com ela. */
    val PESCADOR_AFOGADO: Bicho by lazy {
        bichoComCorpoDeGente(
            Aparencia(pele = TomDePele.CLARA, cabelo = CorDoCabelo.VERDE_MUSGO, penteado = Penteado.LONGO, roupa = RoupaInicial.LAVRADOR),
            Equipamento(arma = Empunhada(Arma.LANCA_DE_GUERRA)), angulos = listOf(4, -40, 96, 130), tingir = banho(PELE_AFOGADA, 0.58f), contorno = Cor.rgb(0x10201C),
        ) { x, y, g ->
            // As algas que pingam do chapéu e do ombro.
            for ((dx, dy, h) in listOf(Triple(-7, -15, 6), Triple(-5, -15, 4), Triple(7, -15, 5), Triple(-6, -7, 6), Triple(4, -7, 4))) {
                linhaV(x + dx, y + dy, h, ALGA[2])
                ponto(x + dx, y + dy + h, ALGA[3])
            }
            // A rede, pendurada no ombro de trás, com os pesos na barra.
            val corda = Cor.rgb(0xB4A880)
            val fundo = Cor.rgb(0x24342E)
            poligono(listOf(x - 6f to y - 10f, x - 11f to y - 8f, x - 15f to y - 1f, x - 13f to y + 1f, x - 7f to y - 0f, x - 5f to y - 5f)) { px, py ->
                if ((px + py) % 4 == 0 || (px - py + 400) % 4 == 0) corda else fundo
            }
            for (k in 0..2) ponto(x - 14 + k * 3, y + 1 - k / 2, Cor.rgb(0x8C98A4))
            if (g != Gesto.CANSADO && g != Gesto.DORMINDO) {
                ponto(x - 1, y - 11, Cor.rgb(0xE8FCA0))
                ponto(x + 3, y - 11, Cor.rgb(0xE8FCA0))
            }
        }
    }

    /** A Bruxa do Brejo: demônia de pele de sapo e chifres com alga, que mexe a sopa com quem não quis entrar nela. */
    val BRUXA: Bicho by lazy {
        val pele = rampa(0x0E2418, 0x1E4428, 0x3A6C38, 0x6C9C50)
        val saia = rampa(0x14180E, 0x2A3018, 0x465024, 0x6C7838)
        Bicho.feito(112, 92, 42, contorno = Cor.rgb(0x0A140C)) { g ->
            val desce = when (g) {
                Gesto.ARMANDO -> 2f
                Gesto.CANSADO -> 7f
                Gesto.ANDANDO -> -1.4f
                else -> 0f
            }
            val x = 42f + if (g == Gesto.ARMANDO) -3f else if (g == Gesto.GOLPE) 4f else 0f
            val y = 54f + desce
            // A saia de junco e lama, que anda como se a água a levasse.
            val onda = if (g == Gesto.ANDANDO) 2f else 0f
            placa(
                listOf(
                    x - 7f to y, x + 7f to y, x + 15f + onda to 82f, x + 19f - onda to 88f, x + 12f to 86f, x + 7f + onda to 90f, x + 1f to 86f,
                    x - 6f - onda to 90f, x - 11f to 86f, x - 18f + onda to 89f, x - 15f to 80f,
                ),
                saia, 0.8f, 0.014f,
            )
            for (k in 0..8) membro(x - 6f + k * 1.6f, y + 3f, x - 15f + k * 3.8f, 86f - (k % 3) * 3f, 1.2f, 1f, if (k % 2 == 0) ALGA else saia, 0.42f + (k % 3) * 0.12f)
            // Os ossinhos presos na barra.
            for ((dx, dy) in listOf(-9 to 76, -2 to 81, 6 to 77, 11 to 82)) {
                linhaH(x.toInt() + dx, dy, 4, OSSO[2])
                ponto(x.toInt() + dx, dy - 1, OSSO[2])
                ponto(x.toInt() + dx + 3, dy + 1, OSSO[2])
            }
            // O braço de longe, comprido demais.
            val alcanca = if (g == Gesto.GOLPE) 7f else 0f
            membro(x + 6f, y - 8f, x + 15f, y - 1f, 4f, 3f, pele, 0.36f)
            membro(x + 15f, y - 1f, x + 19f + alcanca, y - 9f, 3f, 2.2f, pele, 0.36f)
            for (k in -1..1) membro(x + 19f + alcanca, y - 9f, x + 23f + alcanca, y - 12f + k * 2.6f, 1.4f, 0.8f, OSSO, 0.7f)
            // As costas curvadas e o peito.
            bola(x - 3f, y - 7f, 11f, 10.4f, pele)
            for (k in 0..3) bola(x - 11f + k * 4.2f, y - 13f - (k % 2) * 2.4f, 1.7f, 1.5f, pele, 0.28f)
            // O cabelo de alga.
            val hx = x + 9f
            val hy = y - 19f + if (g == Gesto.CANSADO) 5f else 0f
            for (k in 0..7) membro(hx - 2f - k * 0.8f, hy - 5f + k * 0.8f, hx - 12f - (k % 3) * 2f + onda, hy + 8f + k * 2.2f, 2.2f, 1.2f, ALGA, 0.34f + (k % 3) * 0.16f)
            chifre(hx - 3f, hy - 5f, hx - 13f, hy - 9f, hx - 10f, hy - 20f, 5f, CHIFRE_PRETO)
            chifre(hx + 3f, hy - 6f, hx + 2f, hy - 15f, hx - 5f, hy - 21f, 4.6f, CHIFRE_PRETO)
            // A alga pendurada nos chifres.
            for ((dx, dy, h) in listOf(Triple(-12, -12, 8), Triple(-9, -10, 5), Triple(0, -13, 6))) linhaV((hx + dx).toInt(), (hy + dy).toInt(), h, ALGA[3])
            bola(hx, hy, 7.6f, 6.8f, pele, 0.05f)
            // O nariz de gancho e o queixo que quase o encontra.
            chifre(hx + 5f, hy - 1f, hx + 15f, hy, hx + 12.6f, hy + 6f, 5f, pele)
            membro(hx + 3f, hy + 6f, hx + 9f, hy + 8f, 4f, 2.4f, pele, 0.5f)
            val aberta = if (g == Gesto.GOLPE || g == Gesto.ARMANDO) 3 else 1
            retangulo(hx.toInt() + 2, hy.toInt() + 3, 7, aberta, Cor.rgb(0x2A0A14))
            for (k in 0..2) ponto(hx.toInt() + 2 + k * 3, hy.toInt() + 3, OSSO[3])
            if (g == Gesto.CANSADO) linhaH(hx.toInt() + 1, hy.toInt() - 1, 3, pele[0]) else {
                retangulo(hx.toInt() + 1, hy.toInt() - 3, 3, 3, Cor.rgb(0xF0E048))
                ponto(hx.toInt() + 3, hy.toInt() - 2, Cor.rgb(0x181008))
                retangulo(hx.toInt() + 6, hy.toInt() - 3, 2, 2, Cor.rgb(0xF0E048))
                linha(hx.toInt(), hy.toInt() - 5, hx.toInt() + 4, hy.toInt() - 4, pele[0])
            }
            // A concha de sopa, do tamanho de um remo, com o caldo ainda dentro.
            val (mx, my, giro) = when (g) {
                Gesto.ARMANDO -> Triple(x - 12f, y - 14f, -0.4f)
                Gesto.GOLPE -> Triple(x + 17f, y - 1f, 1.35f)
                Gesto.CANSADO -> Triple(x + 13f, y + 8f, 0.7f)
                else -> Triple(x - 13f, y + 4f, -0.3f)
            }
            val ux = sin(giro)
            val uy = -cos(giro)
            membro(mx - ux * 26f, my - uy * 26f, mx + ux * 24f, my + uy * 24f, 2.2f, 2.2f, LENHA)
            val bx = mx + ux * 27f
            val by = my + uy * 27f
            bola(bx, by, 5.4f, 4.8f, CHIFRE_PRETO, 0.1f)
            elipseCheia(bx.toInt(), by.toInt() - 2, 4, 1, Cor.rgb(0xA8E048))
            ponto(bx.toInt() - 1, by.toInt() - 4, Cor.rgb(0xD8F890))
            linhaV(bx.toInt() + 3, by.toInt() - 1, 6, Cor.rgb(0x88C038))
            membro(x - 7f, y - 9f, (x - 7f + mx) / 2f - 1f, (y - 9f + my) / 2f + 5f, 4.6f, 3.4f, pele, 0.62f)
            membro((x - 7f + mx) / 2f - 1f, (y - 9f + my) / 2f + 5f, mx, my, 3.4f, 2.8f, pele, 0.62f)
            bola(mx, my, 2.6f, 2.4f, pele, 0.12f)
        }
    }

    /** Todos os desta folha, com o nome, para as folhas de prova. */
    val TODOS: List<Pair<String, Bicho>> by lazy {
        listOf(
            "Javali" to JAVALI, "Corvo" to CORVO, "Espantalho" to ESPANTALHO, "Diabrete" to DIABRETE, "Boneco" to BONECO, "Fagulho" to FAGULHO,
            "Aranhiço" to ARANHICO, "Lobo sombrio" to LOBO_SOMBRIO, "Toco raivoso" to TOCO_RAIVOSO, "Vagem" to VAGEM_CUSPIDEIRA, "Bufamofo" to BUFAMOFO,
            "Cervo negro" to CERVO_NEGRO, "Tecelã" to TECELA,
            "Elmo saltador" to ELMO_SALTADOR, "Armadura errante" to ARMADURA_ERRANTE, "Besteiro de lata" to BESTEIRO_DE_LATA, "Cão infernal" to CAO_INFERNAL,
            "Gárgula" to GARGULA, "Cavaleiro sombrio" to CAVALEIRO_SOMBRIO, "Barão" to BARAO,
            "Gosma" to GOSMA, "Cágado" to CAGADO_MORDEDOR, "Enguia" to ENGUIA, "Fátuo" to FATUO, "Pescador afogado" to PESCADOR_AFOGADO, "Bruxa" to BRUXA,
        )
    }
}
